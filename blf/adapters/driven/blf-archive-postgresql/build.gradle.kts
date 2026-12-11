plugins {
    id("openiam.library")
    id("openiam.integration")
}

dependencies {
    api(project(":blf-api"))
    implementation(project(":blf-model"))
    runtimeOnly(libs.postgresql)
    integrationImplementation(project(":blf-testing"))
}
