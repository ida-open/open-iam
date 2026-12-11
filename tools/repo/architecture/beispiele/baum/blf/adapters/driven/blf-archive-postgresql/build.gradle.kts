plugins {
    id("openiam.library")
    id("openiam.integration")
}

dependencies {
    integrationImplementation(project(":blf-engine"))
}
