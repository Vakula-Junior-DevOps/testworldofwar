plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Власні правила detekt (інструмент збірки, не частина гри).
kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

dependencies {
    compileOnly(libs.detekt.api)
    testImplementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
    testImplementation(libs.junit)
}
