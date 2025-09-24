plugins {
    id("miare.android.library")
    id("miare.anvil.library")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.msh91.arcyto.details.impl"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.di)
    implementation(projects.core.data.local)
    implementation(projects.core.data.remote)
    implementation(projects.core.tooling.extension)

    api(projects.feature.list.api)

    implementation(libs.bundles.coroutines)
    implementation(libs.bundles.remote.provider)
    implementation(libs.coil.compose)
    implementation(libs.navigation.compose)
}