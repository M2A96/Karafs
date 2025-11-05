plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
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