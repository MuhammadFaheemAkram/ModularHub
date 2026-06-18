plugins {
    id("modularhub.android.library")
}

android {
    namespace = "com.modularhub.core.datastore"
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.core)
}
