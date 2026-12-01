plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":blf-rules"))
    implementation(project(":blf-persistence-postgresql"))
}
