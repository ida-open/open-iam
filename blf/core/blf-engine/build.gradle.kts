plugins {
    id("openiam.library")
}

dependencies {
    testImplementation(project(":blf-testing"))
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":blf-rules"))
}
