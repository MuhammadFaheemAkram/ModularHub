plugins {
    id("modularhub.android.library.compose")
}

android {
    namespace = "com.modularhub.feature.articles"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.core.designsystem)
    implementation(projects.core.network)
    implementation(projects.domain)
    implementation(libs.androidx.navigation.compose)

    testImplementation(projects.core.testing)
}
