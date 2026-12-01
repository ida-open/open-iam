plugins {
    id("openiam.library")
}

val ziel = ":blf-persistence-postgresql"

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":blf-rules"))
    implementation(project(ziel))
}
