plugins {
    id("miare.android.library")
}
android {
    namespace = "ir.miare.androidcodechallenge.core.tooling.extension"
}
dependencies {
    api(libs.bundles.coroutines)
}
