plugins {
    id("modularhub.kotlin.library")
    alias(libs.plugins.ksp)
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.dagger)
    implementation(libs.javax.inject)
    ksp(libs.hilt.compiler)

    testImplementation(projects.core.testing)
}
