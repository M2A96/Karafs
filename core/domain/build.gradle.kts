plugins {
    id("miare.android.library")
    id("miare.anvil.library")
}

android {
    namespace = "ir.miare.androidcodechallenge.core.domain"
}

dependencies {
    api(projects.core.repository)
    implementation(projects.core.di)
    implementation(projects.core.data.local)
}