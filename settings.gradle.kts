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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "NothingNiagaraLauncher"
include(":app")
include(":core:designsystem")
include(":core:data")
include(":feature:home")
include(":feature:drawer")
include(":feature:notifications")
include(":feature:gemini")
include(":feature:settings")
