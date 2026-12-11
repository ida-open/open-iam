plugins {
    id("openiam.library")
    id("openiam.integration")
}

dependencies {
    api(project(":open-iam-api"))
    testImplementation(project(":blf-testing"))
    integrationImplementation(project(":open-iam-testing"))
}
