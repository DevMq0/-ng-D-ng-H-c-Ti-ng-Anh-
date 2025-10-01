pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            plugin("android-application", "com.android.application").version("8.1.0")
            plugin("google-services", "com.google.gms.google-services").version("4.4.0")
        }
    }
}

rootProject.name = "AppHocTiengAnh"
include(":app")
