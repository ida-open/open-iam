plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-identity"))
    api(project(":open-iam-api"))
    api(project(":blf-api"))
}
