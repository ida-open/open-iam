plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    implementation(project(":blf-model"))
    implementation(libs.snakeyaml.engine)
    runtimeOnly(libs.postgresql)
}
