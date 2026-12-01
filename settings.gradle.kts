pluginManagement {
    repositories {
        google()
        // Google-hosted Maven Central mirror; repo.maven.apache.org intermittently rate-limits (HTTP 429).
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Google-hosted Maven Central mirror; repo.maven.apache.org intermittently rate-limits (HTTP 429).
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "CitiMobile"
include(":app")
