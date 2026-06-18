plugins {
    id("modularhub.android.library.compose")
}

android {
    namespace = "com.modularhub.feature.bookmarks"
}

dependencies {
    implementation(projects.core.database)
    implementation(projects.core.designsystem)
    implementation(projects.domain)
    implementation(libs.androidx.navigation.compose)

    testImplementation(projects.core.testing)
}
