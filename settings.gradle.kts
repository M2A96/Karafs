pluginManagement {
    includeBuild("build-logic")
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
    @Suppress("UnstableApiUsage")
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AndroidCodeChallenge"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "AndroidCodeChallenge"
include(":app")

val rootDirectories = listOf(
    "core",
    "feature",
)
rootDirectories
    .map { File(rootDir, it) }
    .flatMap { findModules(it, 3) }
    .onEach {
        include(it)
    }

fun findModules(directory: File, depth: Int): List<String> =
    directory.walk()
        .maxDepth(depth)
        .filter { it.isDirectory && File(it, "build.gradle.kts.kts.kts").exists() }
        .map { it.toRelativeString(directory.parentFile).replace(File.separator, ":") }
        .toList()
