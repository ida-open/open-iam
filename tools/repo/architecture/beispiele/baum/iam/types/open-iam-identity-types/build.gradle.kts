plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    implementation(project(":blf-persistence-postgresql"))
}
