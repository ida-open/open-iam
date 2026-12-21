plugins {
    id("openiam.library")
    id("java-test-fixtures")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    implementation(project(":open-iam-api"))
}

dependencies {
    testFixturesImplementation(project(":blf-engine"))
}

dependencies {
    testFixturesImplementation(libs.snakeyaml.engine)
}

val manifestSources = rootProject.layout.projectDirectory.dir("blf/core/blf-engine/src/main/java")
tasks.withType<Test>().configureEach {
    inputs.dir(manifestSources).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("openiam.manifest.sources", manifestSources.asFile.absolutePath)
}
