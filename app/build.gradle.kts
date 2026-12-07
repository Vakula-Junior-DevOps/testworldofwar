plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.territory"
    compileSdk =
        libs.versions.compileSdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "com.territory"
        minSdk =
            libs.versions.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "0.0.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    // Конфіги й рівні живуть у корені репозиторію (assets/), спільні з харнесом core:balance.
    sourceSets {
        getByName("main") {
            assets.directories.add(rootProject.file("assets").path)
        }
    }
}

kotlin {
    jvmToolchain(
        libs.versions.jvmToolchain
            .get()
            .toInt(),
    )
}

dependencies {
    // Залежності тільки вниз: app → feature/* → core/*, data (ARCHITECTURE.md §2).
    implementation(project(":core:model"))
    implementation(project(":data"))
    implementation(project(":ui:design"))
    implementation(project(":feature:match"))
    implementation(project(":feature:campaign"))
    implementation(project(":feature:progression"))
    implementation(project(":feature:wardrobe"))
    implementation(project(":feature:shop"))
    implementation(project(":feature:pass"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)

    testImplementation(libs.junit)
}
