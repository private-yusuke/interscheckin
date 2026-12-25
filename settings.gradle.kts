pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { setUrl("https://jitpack.io") }
    }
}
rootProject.name = "Interscheckin"
include(":app")
include(":library:fusedlocationktx")
include(":library:foursquare-client")
include(":library:repositories")
include(":library:viewmodel")
include(":watchapp")
