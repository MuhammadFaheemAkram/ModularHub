plugins {
    id("modularhub.android.library.compose")
}

android {
    namespace = "com.modularhub.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
