plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-api"))
    testImplementation(project(":blf-testing"))
}
