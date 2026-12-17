pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://chaquo.com/maven")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google { content { excludeGroup("dev.nancy.wepower") } }
        mavenCentral { content { excludeGroup("dev.nancy.wepower") } }
        val apiRepository = providers.gradleProperty("wepowerPythonApiRepo")
            .orElse(System.getenv("WEPOWER_PYTHON_API_REPO") ?: "")
        if (apiRepository.isPresent && apiRepository.get().isNotBlank()) {
            maven {
                name = "WePowerPythonApi"
                url = uri(apiRepository.get())
                content { includeGroup("dev.nancy.wepower") }
            }
        }
    }
    versionCatalogs {
        create("libs") { from(files("../../gradle/libs.versions.toml")) }
    }
}

rootProject.name = "wepower-python-runtime"
include(":runtime")
