pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal {
            content { includeGroup("com.github.raghavsatyadev.AppKit") }
        }
        google()
        mavenCentral()
        maven("https://jitpack.io") {
            content {
                includeGroup("com.github.philburk")
                includeGroup("com.github.racra")
                includeGroup("com.github.raghavsatyadev.AppKit")
            }
        }
    }
    versionCatalogs {
        create("appkit") {
            from("com.github.raghavsatyadev.AppKit:catalog:0.2.11")
        }
    }
}

rootProject.name = "OpenPlayer"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":composeApp")
include(":androidCMP")
include(":desktopCMP")
include(":baselineprofile")
