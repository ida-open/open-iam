// Eigener Build des Pruefers von make solid-check (tools/repo/solid-check.sh): Detekt und Konsist laufen hier, getrennt
// vom Build der Artefakte. Versionen aus dem Katalog der Wurzel, Pruefsummen in gradle/verification-metadata.xml dieses
// Builds (make build-checksums).
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../../../../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "solid-pruefer"
include("detekt")
