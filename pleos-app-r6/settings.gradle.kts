pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }
rootProject.name = "ChargeGuardian-Pleos-Lab"
include(":app", ":core")
project(":core").projectDir = file("../mobile-android-v1.0/core")
