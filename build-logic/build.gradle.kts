plugins {
    `kotlin-dsl`
}

group = "com.modularhub.buildlogic"

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.compose.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "modularhub.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidComposeLibrary") {
            id = "modularhub.android.library.compose"
            implementationClass = "AndroidComposeLibraryConventionPlugin"
        }
        register("kotlinLibrary") {
            id = "modularhub.kotlin.library"
            implementationClass = "KotlinLibraryConventionPlugin"
        }
    }
}
