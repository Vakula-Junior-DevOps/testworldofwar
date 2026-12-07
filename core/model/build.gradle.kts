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
    testImplementation(libs.junit)
}
