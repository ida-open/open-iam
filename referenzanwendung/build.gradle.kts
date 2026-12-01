// Referenzanwendung (SPEC-283): kein veroeffentlichtes Artefakt, kein Eintrag im BOM. Sie bildet die Komposition und
// traegt den Durchstich-Test, der gegen PostgreSQL aus compose.yaml laeuft (`make durchstich`); `make test` fuehrt ihn
// nicht aus.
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
    implementation(project(":blf-persistence-postgresql"))
    implementation(project(":open-iam-identity"))
    implementation(project(":open-iam-domain"))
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
    useJUnitPlatform()
    val jdbcUrl = providers.gradleProperty("openiam.durchstich.jdbcUrl").orElse("")
    inputs.property("jdbcUrl", jdbcUrl)
    systemProperty("openiam.durchstich.jdbcUrl", jdbcUrl.get())
}

// `make test` uebersetzt den Durchstich-Test mit, ohne ihn auszufuehren.
tasks.named("jvmMatrixTest") {
    dependsOn(durchstich.classesTaskName)
}
