plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-api"))
    api(project(":blf-api"))
    implementation(project(":open-iam-domain"))
    testImplementation(testFixtures(project(":blf-testing")))
}
