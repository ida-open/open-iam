plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-api"))
    implementation(project(":open-iam-access"))
    implementation(testFixtures(project(":blf-testing")))
}
