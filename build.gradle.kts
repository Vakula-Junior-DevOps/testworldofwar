// Кореневий build-файл. Плагіни оголошуються тут з `apply false`,
// вмикаються у модулях. Версії — у gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
}

// Модулі, які ЗОБОВ'ЯЗАНІ бути kotlin("jvm"), а не Android (ARCHITECTURE.md §2, CLAUDE.md правило 1).
val pureKotlinModules = setOf(
    ":core:model",
    ":core:sim",
    ":core:ai",
    ":core:mapgen",
    ":core:balance",
)

// Групи артефактів, яким не місце в класпасі чистих модулів.
val forbiddenGroupPrefixes = listOf("androidx.", "com.android.", "com.google.android.")

subprojects {
    // ktlint + detekt — на кожен модуль.
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "dev.detekt")

    configure<dev.detekt.gradle.extensions.DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    }

    if (path in pureKotlinModules) {
        val modulePath = path

        // 1. Тип модуля: Android-плагін у чистому модулі — помилка конфігурації.
        listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
            pluginManager.withPlugin(androidPlugin) {
                throw GradleException(
                    "$modulePath must be a kotlin(\"jvm\") module, not Android ($androidPlugin). See ARCHITECTURE.md §2.",
                )
            }
        }
        afterEvaluate {
            if (!pluginManager.hasPlugin("org.jetbrains.kotlin.jvm")) {
                throw GradleException("$modulePath must apply kotlin(\"jvm\"). See ARCHITECTURE.md §2.")
            }
        }

        // 2. Класпас: жодних androidx/com.android, навіть транзитивно.
        pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
            val components = configurations.named("runtimeClasspath").flatMap { classpath ->
                classpath.incoming.artifacts.resolvedArtifacts.map { artifacts ->
                    artifacts.map { it.id.componentIdentifier.displayName }.sorted()
                }
            }
            val verify = tasks.register("verifyNoAndroidDependencies") {
                group = "verification"
                description = "Fails if $modulePath has any Android artifact on its runtime classpath."
                inputs.property("components", components)
                // Локальні копії: doLast не може посилатися на об'єкти скрипта (configuration cache).
                val prefixes = forbiddenGroupPrefixes.toList()
                doLast {
                    val all = components.get()
                    val offenders = all.filter { id -> prefixes.any { id.startsWith(it) } }
                    if (offenders.isNotEmpty()) {
                        throw GradleException("$modulePath depends on Android artifacts: $offenders")
                    }
                    println("$modulePath: ${all.size} runtime artifacts, none from Android.")
                }
            }
            tasks.named("check") { dependsOn(verify) }
        }
    }
}
