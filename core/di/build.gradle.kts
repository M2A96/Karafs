plugins {
    id("miare.android.library")
    id("miare.anvil.library")
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ir.miare.androidcodechallenge.core.di"
}
dependencies {
    api(libs.dagger)
    implementation(libs.androidx.lifecycle.viewmodel)
    testImplementation(libs.junit)
}