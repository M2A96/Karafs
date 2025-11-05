import java.util.Properties

plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
}
val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        load(localPropertiesFile.inputStream())
    }
}
val apiKey = localProperties.getProperty("API_KEY") ?: "API KEY Not Found!" // Default if not found

android {
    buildFeatures.buildConfig = true
    namespace = "ir.miare.androidcodechallenge.core.data.remote"
    defaultConfig {
        buildConfigField("String", "API_KEY", "\"$apiKey\"")
    }
}

dependencies {
    api(libs.bundles.remote.builder)
    implementation(libs.bundles.coroutines)
    implementation(projects.core.data.local)
    implementation(projects.core.di)
}