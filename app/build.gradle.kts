plugins {
    id("karafs.android.app")
    kotlin("kapt")
}

android {
    namespace  = "ir.miare.androidcodechallenge"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.navigation.compose)

    implementation(projects.core.data.local)
    implementation(projects.core.data.remote)
    implementation(projects.core.designsystem)
    implementation(projects.core.database)
    implementation(projects.core.di)
    implementation(projects.core.tooling.extension)

    implementation(projects.feature.today.impl)

    kapt(libs.dagger.compiler)
    kapt(libs.androidx.room.compiler)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

