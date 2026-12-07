plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

// Чистий Kotlin/JVM: data-класи, enum'и, конфіги (ARCHITECTURE.md §2).
kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}

// Тести читають справжні assets/config/*.json і assets/levels/*.json з кореня репозиторію.
tasks.test {
    systemProperty("territory.root", rootDir.absolutePath)
}
