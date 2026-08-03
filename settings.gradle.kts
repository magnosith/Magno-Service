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
        google()
        mavenCentral()
    }
}

rootProject.name = "Magno Service"

include(":composeApp")

include(":core:common")
include(":core:designsystem")
include(":core:data")
include(":core:export")

include(":feature:settings")
include(":feature:cliente")
include(":feature:recibo")
include(":feature:orcamento")
include(":feature:laudo")
