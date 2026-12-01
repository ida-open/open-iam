// Referenzanwendung (SPEC-283): kein veroeffentlichtes Artefakt, kein Eintrag im BOM. Sie bildet die Komposition und
// traegt die Durchstich-Tests gegen die Dienste aus compose.yaml: PostgreSQL (`make durchstich`), dazu Keycloak fuer die
// Tests mit dem Tag `keycloak` (`make durchstich-keycloak`). `make test` uebersetzt sie und fuehrt keinen aus.
plugins {
    id("openiam.library")
}

dependencies {
    implementation(project(":blf-api"))
    implementation(project(":blf-model"))
    implementation(project(":blf-engine"))
    implementation(project(":blf-security"))
    implementation(project(":blf-policy"))
    implementation(project(":blf-catalog"))
    implementation(project(":blf-process"))
    implementation(project(":blf-persistence-postgresql"))
    implementation(project(":open-iam-identity"))
    implementation(project(":open-iam-domain"))
    implementation(project(":open-iam-api"))
    implementation(project(":open-iam-provisioning"))
    implementation(project(":open-iam-access"))
    implementation(project(":open-iam-connector-keycloak"))
}

val durchstich: SourceSet = sourceSets.create("durchstich") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations[durchstich.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[durchstich.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())
configurations[durchstich.implementationConfigurationName].extendsFrom(configurations.implementation.get())
configurations[durchstich.runtimeOnlyConfigurationName].extendsFrom(configurations.runtimeOnly.get())

tasks.register<Test>("durchstichTest") {
    group = "verification"
    description = "Durchstich gegen PostgreSQL; die Adresse nennt -Popeniam.durchstich.jdbcUrl."
    testClassesDirs = durchstich.output.classesDirs
    classpath = durchstich.runtimeClasspath
    useJUnitPlatform { excludeTags("keycloak") }
    val jdbcUrl = providers.gradleProperty("openiam.durchstich.jdbcUrl").orElse("")
    inputs.property("jdbcUrl", jdbcUrl)
    systemProperty("openiam.durchstich.jdbcUrl", jdbcUrl.get())
}

// Kopplung: tools/repo/durchstich-keycloak.sh nennt Adressen, Zertifikat, Geheimnis und das Compose-Projekt, dessen
// Keycloak der Test anhaelt.
tasks.register<Test>("keycloakTest") {
    group = "verification"
    description = "Provisionierung gegen PostgreSQL und Keycloak; Adressen und Compose-Projekt nennen -Popeniam.*."
    testClassesDirs = durchstich.output.classesDirs
    classpath = durchstich.runtimeClasspath
    useJUnitPlatform { includeTags("keycloak") }
    val names = listOf(
        "openiam.durchstich.jdbcUrl", "openiam.keycloak.url", "openiam.keycloak.caFile", "openiam.keycloak.composeProject",
        "openiam.keycloak.composeFiles",
    )
    for (name in names) {
        val value = providers.gradleProperty(name).orElse("")
        inputs.property(name, value)
        systemProperty(name, value.get())
    }
    // Das Geheimnis ist keine Eingabe der Task: es reist allein ueber die Umgebung bis in die Test-JVM.
    environment("OPENIAM_KEYCLOAK_CLIENT_SECRET", providers.environmentVariable("OPENIAM_KEYCLOAK_CLIENT_SECRET").orElse("").get())
}

// `make test` uebersetzt den Durchstich-Test mit, ohne ihn auszufuehren.
tasks.named("jvmMatrixTest") {
    dependsOn(durchstich.classesTaskName)
}
