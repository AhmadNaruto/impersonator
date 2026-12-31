pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "impersonator"

include(":impersonator-bctls", ":impersonator-okhttp")
project(":impersonator-bctls").projectDir = file("bctls")
project(":impersonator-okhttp").projectDir = file("okhttp")
