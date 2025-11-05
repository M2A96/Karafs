plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
}

android {
    namespace = "ir.miare.androidcodechallenge.core.data.local"
}

dependencies {
    api(libs.datastore.preferences)
    implementation(projects.core.di)
    testImplementation(libs.junit)
}