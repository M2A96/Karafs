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
    
    // Testing dependencies
    testImplementation(libs.junit)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.androidx.room.runtime)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.room.runtime)
}
