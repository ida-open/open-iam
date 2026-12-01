plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    runtimeOnly(libs.postgresql)
}
