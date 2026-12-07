plugins {
    id("openiam.library")
}

dependencies {
    testImplementation(project(":blf-model"))
}

require(sourceSets.main.get().allSource.isEmpty) {
    "blf-model-tests: Hauptquellsatz muss leer sein"
}

val internesTestprojekt = path
rootProject.allprojects {
    val verbraucher = path
    configurations.configureEach {
        val konfiguration = name
        dependencies.withType<ProjectDependency>().all {
            require(path != internesTestprojekt) {
                "$internesTestprojekt darf keine Projektabhängigkeit sein ($verbraucher / $konfiguration)"
            }
        }
    }
}
