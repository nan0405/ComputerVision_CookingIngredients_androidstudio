// file: settings.gradle.kts (ĐÃ SỬA LỖI CÚ PHÁP)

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
        // SỬA LỖI CÚ PHÁP KTS: Thay vì 'maven { url ... }'
        maven(url = "https://jitpack.io") // Dòng này là BẮT BUỘC cho MPAndroidChart
    }
}

rootProject.name = "recipe"
include(":app")