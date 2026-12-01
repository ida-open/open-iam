plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":blf-rules"))
    implementation("com.mysql:mysql-connector-j:9.1.0")
}
