plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    testImplementation(project(":blf-engine"))
    testImplementation(project(":blf-security"))
}
