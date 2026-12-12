plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-api"))
    api(project(":blf-api"))
    testImplementation(testFixtures(project(":blf-testing")))
}
