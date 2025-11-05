plugins {
    id("karafs.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ir.miare.androidcodechallenge.feature.list.api"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}