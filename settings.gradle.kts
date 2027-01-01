pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "open-iam"

// Ein Gradle-Projekt je Artefakt der Modulmatrizen (SPEC-107, SPEC-110); der Projektname ist die artifactId.
// Das Verzeichnis zeigt die Hauptrolle im Hexagon, bei Kern und Anwendungsschicht auch Port-Modul und Domain-Modell
// (SPEC-279 Nr. 2), und traegt den Namen des Artefakts.
// Ein neues Artefakt ist hier eine Zeile und ein Verzeichnis mit build.gradle.kts.
fun artifacts(directory: String, vararg names: String) = names.forEach { name ->
    include(name)
    project(":$name").projectDir = file("$directory/$name")
}

artifacts(
    "blf/domain",
    "blf-model",
)
artifacts(
    "blf/ports",
    "blf-api",
    "blf-provisioning-api",
)

artifacts(
    "blf/core",
    "blf-rules",
    "blf-engine",
    "blf-process",
    "blf-catalog",
    "blf-security",
    "blf-policy",
)
artifacts(
    "blf/adapters/driving",
    "blf-security-oidc",
    "blf-spring-boot-starter",
    "blf-micronaut",
)
artifacts(
    "blf/adapters/driven",
    "blf-persistence-postgresql",
    "blf-archive-postgresql",
    "blf-messaging-kafka",
    "blf-messaging-nats",
    "blf-process-temporal",
    "blf-observability-otel",
)
artifacts(
    "blf/testing",
    "blf-testing",
)

// Internes Testprojekt mit den Modellspezifikationstests.
include("blf-model-tests")
project(":blf-model-tests").projectDir = file("blf/testing/blf-model-tests")
artifacts(
    "blf/bom",
    "blf-bom",
)
artifacts(
    "iam/ports",
    "open-iam-api",
)
artifacts(
    "iam/domain",
    "open-iam-domain",
)
artifacts(
    "iam/application",
    "open-iam-identity",
    "open-iam-access",
    "open-iam-governance",
    "open-iam-provisioning",
)
artifacts(
    "iam/types",
    "open-iam-identity-types",
    "open-iam-access-types",
    "open-iam-provisioning-types",
)
artifacts(
    "iam/adapters/driven/connectors",
    "open-iam-connector-keycloak",
    "open-iam-connector-scim",
    "open-iam-connector-ldap",
    "open-iam-connector-active-directory",
    "open-iam-connector-aws-iam",
    "open-iam-connector-aws-identity-center",
    "open-iam-connector-kubernetes",
    "open-iam-connector-vault",
    "open-iam-connector-azure",
    "open-iam-connector-google",
    "open-iam-connector-jdbc",
    "open-iam-connector-successfactors",
)
artifacts(
    "iam/adapters/driven/sources",
    "open-iam-source-csv",
    "open-iam-source-successfactors",
)
artifacts(
    "iam/testing",
    "open-iam-testing",
)
artifacts(
    "iam/bom",
    "open-iam-bom",
)

// Referenzanwendung (SPEC-283): kein Artefakt der Matrizen und nicht im BOM.
include("referenzanwendung")
