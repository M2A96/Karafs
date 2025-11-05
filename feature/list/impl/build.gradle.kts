plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ir.miare.androidcodechallenge.feature.list.impl"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.di)
    implementation(projects.core.data.local)
    implementation(projects.core.data.remote)
    implementation(projects.core.domain)
    implementation(projects.core.tooling.extension)

    implementation(projects.feature.favourite.api)
    api(projects.feature.list.api)

    implementation(libs.bundles.coroutines)
    implementation(libs.bundles.remote.provider)
    implementation(libs.coil.compose)
    implementation(libs.navigation.compose)
}