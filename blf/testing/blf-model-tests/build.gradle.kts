plugins {
    id("openiam.library")
}

dependencies {
    testImplementation(project(":blf-model"))
}

require(sourceSets.main.get().allSource.isEmpty) {
    "blf-model-tests: Hauptquellsatz muss leer sein"
}
