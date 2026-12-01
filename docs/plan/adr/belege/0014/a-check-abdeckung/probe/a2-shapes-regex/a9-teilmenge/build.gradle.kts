plugins {
    id("openiam.library")
}

dependencies {
    implementation(project(":blf-rules"))
    api(project(":blf-api"))
}
