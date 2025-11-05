import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "ir.miare.androidcodechallenge.buildlogic"

// Configure the build-logic plugins to target JDK 17
// This matches the JDK used to build the project, and is not related to what is running on device.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.android.tools.common)
    compileOnly(libs.anvil.gradle.plugin)
    compileOnly(libs.kotlin.compose.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "karafs.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("anvilLibrary") {
            id = "karafs.anvil.library"
            implementationClass = "AnvilLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "karafs.android.app"
            implementationClass = "AndroidAppConventionPlugin"
        }
        register("androidRoom") {
            id = "karafs.android.room"
            implementationClass = "AndroidRoomConventionPlugin"
        }
    }
}
