pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // libadb-android, the core's ADB client for recording runs (macro-forge docs/recording.md): JitPack only
        maven("https://jitpack.io") {
            content { includeGroupByRegex("com\\.github\\.MuntashirAkon.*") }
        }
    }
}
rootProject.name = "another-macro"
include(":app")
// the macro core (generic; see core/)
include(":core")
project(":core").projectDir = file("../core/android/core")
