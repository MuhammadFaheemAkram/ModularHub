plugins {
    id("modularhub.android.library.compose")
}

android {
    namespace = "com.modularhub.feature.home"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(libs.androidx.navigation.compose)
}
