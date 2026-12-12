plugins {
    id("openiam.library")
    id("java-test-fixtures")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    testImplementation(project(":blf-catalog"))
    testImplementation(project(":blf-engine"))
    testImplementation(project(":blf-policy"))
    testImplementation(project(":blf-process"))
    testImplementation(project(":blf-security"))
    testFixturesImplementation(libs.snakeyaml.engine)
}

// Die Test-Fixtures (gebundene Doubles, ADR-0108 Nr. 5) gehören nicht zum veröffentlichten Vertragsartefakt.
(components["java"] as AdhocComponentWithVariants).apply {
    withVariantsFromConfiguration(configurations["testFixturesApiElements"]) { skip() }
    withVariantsFromConfiguration(configurations["testFixturesRuntimeElements"]) { skip() }
}
