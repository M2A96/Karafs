plugins {
    id("karafs.android.library")
}
android {
    namespace = "ir.miare.androidcodechallenge.core.tooling.extension"
}
dependencies {
    api(libs.bundles.coroutines)
    api(projects.core.data.local)
    api(libs.bundles.remote.builder)
}
