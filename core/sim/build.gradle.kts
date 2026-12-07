plugins {
    alias(libs.plugins.kotlin.jvm)
    jacoco
}

// Детермінована симуляція. Чистий Kotlin/JVM (CLAUDE.md правила 1–2, ARCHITECTURE.md §2–3).
kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

dependencies {
    api(project(":core:model"))
    testImplementation(libs.junit)
    // Правило детермінізму: Float/Double, Random, HashMap/HashSet, системний час (DoD Фази 1).
    detektPlugins(project(":tools:detekt-rules"))
}

detekt {
    config.from(rootProject.files("config/detekt/determinism.yml"))
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

// DoD Фази 1: покриття core/sim > 80% по рядках. Менше — збірка падає.
tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.test)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestReport, tasks.jacocoTestCoverageVerification)
}
