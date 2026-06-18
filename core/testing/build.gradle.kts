plugins {
    id("modularhub.kotlin.library")
}

dependencies {
    api(projects.core.model)
    api(projects.domain)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
