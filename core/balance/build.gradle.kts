plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

// Headless-харнес (JVM). Запуск з кореня репозиторію, щоб знаходились assets/:
//   ./gradlew :core:balance:run --args="--level test_01 --dump"
kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

application {
    mainClass.set("com.territory.core.balance.MainKt")
}

tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

tasks.test {
    systemProperty("territory.root", rootDir.absolutePath)
}

dependencies {
    implementation(project(":core:sim"))
    implementation(project(":core:model"))
    testImplementation(libs.junit)
}
