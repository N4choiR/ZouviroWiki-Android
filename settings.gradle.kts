
pluginManagement {
    repositories {
        maven {
            url = uri("https://maven.aliyun.com/repository/google")
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }

    resolutionStrategy {
        eachPlugin {
            if (
                requested.id.id == "com.android.application" ||
                requested.id.id == "com.android.library"
            ) {
                useModule("com.android.tools.build:gradle:${requested.version}")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        maven {
            url = uri("https://maven.aliyun.com/repository/google")
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "ZouviroWiki"

include(":apps:cs2")

include(":core:common")
include(":core:database")
include(":core:navigation")
include(":core:theme")
include(":core:ui")

include(":games:cs2")


include(":apps:dota2")
include(":games:dota2")
