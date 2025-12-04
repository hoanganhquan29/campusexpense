pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        } // Dấu '}' đóng khối google đã được thêm vào đây
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Thêm JitPack để lấy thư viện
        maven { url = uri("https://www.jitpack.io") } // Cú pháp Kotlin DSL chuẩn cho maven
    }
}

rootProject.name = "CEM1"
include(":app")
// BỎ DẤU '}' THỪA Ở CUỐI NẾU CÓ. File settings.gradle.kts không cần dấu '}' đóng file.