plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-api"))
    api(project(":open-iam-domain"))
    api(project(":blf-api"))
    api(project(":blf-model"))
    api(project(":blf-testing"))
    implementation(project(":open-iam-identity"))
}
