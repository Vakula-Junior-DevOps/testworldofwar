plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.territory.feature.match"
    compileSdk =
        libs.versions.compileSdk
            .get()
            .toInt()

    defaultConfig {
        minSdk =
            libs.versions.minSdk
                .get()
                .toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

tasks.withType<Test>().configureEach {
    systemProperty("territory.root", rootDir.absolutePath)
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:sim"))
    implementation(project(":core:ai"))
    implementation(project(":data"))
    implementation(project(":ui:design"))
    testImplementation(libs.junit)
}
