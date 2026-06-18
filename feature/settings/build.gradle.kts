plugins {
    id("modularhub.android.library.compose")
}

android {
    namespace = "com.modularhub.feature.settings"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(libs.androidx.navigation.compose)
}
