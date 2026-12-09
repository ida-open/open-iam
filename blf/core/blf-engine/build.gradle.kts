plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":blf-rules"))
    testImplementation(project(":blf-testing"))
    testImplementation(project(":blf-security"))
}
