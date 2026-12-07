plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Чистий Kotlin/JVM. Ніяких android.*/androidx.* (CLAUDE.md правило 1, ARCHITECTURE.md §2).
kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

dependencies {
    implementation(project(":core:sim"))
    testImplementation(libs.junit)
}
