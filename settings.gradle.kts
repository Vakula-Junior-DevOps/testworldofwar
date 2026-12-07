pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Territory"

// Модулі — строго за ARCHITECTURE.md §2.
include(":app")

include(":core:model")
include(":core:sim")
include(":core:ai")
include(":core:mapgen")
include(":core:balance")

include(":data")

include(":feature:match")
include(":feature:campaign")
include(":feature:progression")
include(":feature:wardrobe")
include(":feature:shop")
include(":feature:pass")

include(":ui:design")

// Інструменти збірки (не частина гри).
include(":tools:detekt-rules")
