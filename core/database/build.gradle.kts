plugins {
    id("karafs.android.library")
    id("karafs.anvil.library")
    kotlin("kapt")

}
android {
    namespace = "ir.m2a96.gitlab.karafs.core.database"
}

dependencies {
    implementation(projects.core.di)
    kapt(libs.androidx.room.compiler)
    implementation(libs.androidx.room.runtime)
}
