plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
}

android {
    namespace = "ir.miare.androidcodechallenge.core.domain"
}

dependencies {
    api(projects.core.repository)
    implementation(projects.core.di)
    implementation(projects.core.data.local)
}