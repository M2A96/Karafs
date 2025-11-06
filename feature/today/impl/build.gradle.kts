plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ir.miare.androidcodechallenge.feature.favourite.impl"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.di)
    implementation(projects.core.database)
    implementation(projects.core.data.local)
    implementation(projects.core.data.remote)
    implementation(projects.core.tooling.extension)

    implementation(projects.core.domain)
    api(projects.feature.today.api)


    implementation(libs.bundles.coroutines)
    implementation(libs.bundles.remote.provider)
    implementation(libs.coil.compose)
    implementation(libs.navigation.compose)
}