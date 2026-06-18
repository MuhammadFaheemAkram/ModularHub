plugins {
    id("modularhub.android.library.compose")
}

android {
    namespace = "com.modularhub.feature.settings"
}

dependencies {
    implementation(projects.core.datastore)
    implementation(projects.core.designsystem)
    implementation(projects.domain)
    implementation(libs.androidx.navigation.compose)

    testImplementation(projects.core.testing)
}
