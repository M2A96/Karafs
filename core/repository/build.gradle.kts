plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
    alias(libs.plugins.kotlin.serialization)

}
android {
    namespace = "ir.miare.androidcodechallenge.core.repository"
}

dependencies {
    implementation(projects.core.di)
    implementation(projects.core.tooling.extension)
    implementation(projects.core.data.local)
    implementation(libs.kotlinx.serialization.json)
}