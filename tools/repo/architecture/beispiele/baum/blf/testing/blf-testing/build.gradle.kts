plugins {
    id("openiam.library")
    id("java-test-fixtures")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":open-iam-api"))
}
