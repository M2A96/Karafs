plugins {
    id("miare.android.library")
    id("miare.anvil.library")
}

android {
    namespace = "ir.miare.androidcodechallenge.core.data.local"
}

dependencies {
    api(libs.datastore.preferences)
    implementation(projects.core.di)
    testImplementation(libs.junit)
}