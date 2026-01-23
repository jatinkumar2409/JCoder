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

rootProject.name = "JCoder"
include(":app")
include(":feed:feed_ui")
include(":feed:feed_data")
include(":feed:feed_domain")
include(":auth:auth_ui")
include(":auth:auth_domain")
include(":auth:auth_data")
include(":search:search_ui")
include(":search:search_data")
include(":search:search_domain")
include(":account:account_ui")
include(":account:account_data")
include(":account:account_domain")
include(":core:utils")
include(":core:network")
include(":core:composables")
include(":settings:settings_ui")
include(":settings:settings_module")
include(":settings:settings_data")
include(":post:post_ui")
include(":post:post_domain")
include(":post:post_data")
include(":saved:saved_ui")
include(":saved:saved_data")
include(":saved:saved_domain")
include(":updates:updates_ui")
include(":updates:updates_domain")
include(":updates:updates_data")
include(":singlePost:singlePost_ui")
include(":singlePost:singlePost_data")
include(":singlePost:singlePost_domain")
include(":reports:reports_ui")
include(":reports:reports_domain")
include(":reports:reports_data")
