// Referenzanwendung (SPEC-283): kein veroeffentlichtes Artefakt, kein Eintrag im BOM. Sie bildet die Komposition und
// traegt im Quellsatz durchstich die E2E gegen die Dienste aus compose.yaml: PostgreSQL (`make e2e-embedded`), dazu
// Keycloak fuer die Tests mit den Tags `keycloak` und `ganzer-weg` (`make keycloak-e2e-embedded`, je Tag ein Lauf).
// `make test` uebersetzt sie und fuehrt keinen aus.
plugins {
    id("openiam.library")
}

// DdlFixtureCoreTest liest die Snapshots aus DdlFixtureQuellen in der Testausgabe der Persistenz.
evaluationDependsOn(":blf-persistence-postgresql")
evaluationDependsOn(":blf-archive-postgresql")
val persistenzTests = project(":blf-persistence-postgresql").the<SourceSetContainer>().named("test").get().output

val archivTests = project(":blf-archive-postgresql").the<SourceSetContainer>().named("test").get().output

dependencies {
    implementation(project(":blf-api"))
    implementation(libs.snakeyaml.engine)
    implementation(project(":blf-model"))
    implementation(project(":blf-engine"))
    implementation(project(":blf-security"))
    implementation(project(":blf-policy"))
    implementation(project(":blf-catalog"))
    implementation(project(":blf-process"))
    implementation(project(":blf-persistence-postgresql"))
    implementation(project(":blf-archive-postgresql"))
    implementation(project(":open-iam-identity"))
    implementation(project(":open-iam-domain"))
    implementation(project(":open-iam-api"))
    implementation(project(":open-iam-provisioning"))
    implementation(project(":open-iam-access"))
    implementation(project(":open-iam-connector-keycloak"))
    implementation(project(":open-iam-identity-types"))
    testImplementation(project(":open-iam-access-types"))
    testImplementation(project(":open-iam-governance"))
    testImplementation(project(":open-iam-provisioning-types"))
    testImplementation(persistenzTests)
    testImplementation(archivTests)
    testImplementation(testFixtures(project(":blf-testing")))
}

tasks.register<JavaExec>("referenzschema") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("io.github.pt9912.openiam.referenzanwendung.Referenzschema")
    val path = providers.gradleProperty("openiam.schema.ausgabe")
    val profile = providers.gradleProperty("openiam.schema.profil").orElse("legacy")
    doFirst { args(path.get(), profile.get()) }
}

tasks.register<Sync>("auditVerifikationKlassenpfad") {
    into(layout.buildDirectory.dir("audit-chain-verify/lib"))
    from(tasks.named<Jar>("jar"))
    from(configurations.runtimeClasspath)
}

// DdlFixtureCoreTest, DurchstichAltformTest und AuditKopplungCoreTest lesen die Fixtures der Persistenz als
// Testressourcen unter persistenz/, DurchstichAltformTest die Modulressourcen durchstich-record.yaml und
// durchstich-record-values.yaml des Quellsatzes durchstich unter durchstich/ und die Schemaressourcen unter
// durchstich/schema/, darunter die historische Standträgerinventur für StandCauseUpgradePlanTest.
// AuditKopplungCoreTest liest die Signaturvektoren des Core unter kern/.
tasks.named<Copy>("processTestResources") {
    from(rootProject.layout.projectDirectory.dir("tests/e2e")) { into("e2e") }
    val fixtures = "blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures"
    from(rootProject.layout.projectDirectory.dir(fixtures)) { into("persistenz") }
    val signatures = "blf/core/blf-security/src/test/resources/audit-checkpoint-signatures.tsv"
    from(rootProject.layout.projectDirectory.file(signatures)) { into("kern") }
    val modulSchemas = "src/durchstich/resources/META-INF/open-iam/schema"
    from(layout.projectDirectory.dir(modulSchemas)) {
        include("durchstich-record.yaml", "durchstich-record-values.yaml")
        into("durchstich")
    }
    from(layout.projectDirectory.dir("src/durchstich/resources/schema")) {
        include("recalculation-job-legacy.sql", "registry-text-v2.yaml", "stand-cause-legacy-layouts.yaml")
        into("durchstich/schema")
    }
}

// Der Quellsatz durchstich sieht die Ausgabe von test: Testtypen wie RegistryStoreTestTypes liegen allein unter
// src/test.
val durchstich: SourceSet = sourceSets.create("durchstich") {
    compileClasspath += sourceSets.main.get().output + sourceSets.test.get().output
    runtimeClasspath += sourceSets.main.get().output + sourceSets.test.get().output
}

dependencies.add(durchstich.implementationConfigurationName, project(":blf-testing"))

configurations[durchstich.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[durchstich.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())
configurations[durchstich.implementationConfigurationName].extendsFrom(configurations.implementation.get())
configurations[durchstich.runtimeOnlyConfigurationName].extendsFrom(configurations.runtimeOnly.get())
dependencies.add(durchstich.compileOnlyConfigurationName, libs.junit.platform.launcher.get())

// Unter make e2e-embedded übersetzt der Gradle-Aufruf des Schemas auch alles für durchstichTest. Er endet vor dem Start
// der Testprozesse. Kopplung: tools/repo/durchstich.sh setzt die Variable, die Speichergrenze steht in embedded.py.
if (providers.environmentVariable("OPENIAM_EMBEDDED_PROJECT").isPresent) {
    tasks.named("referenzschema") { dependsOn(durchstich.classesTaskName, "auditVerifikationKlassenpfad") }
}

// Die beiden Hilfen verwenden die Testplattform des Quellsatzes. Die Discovery startet keine Tests.
val embeddedRun = providers.environmentVariable("OPENIAM_EMBEDDED_RUN").orNull
val embeddedForks = if (embeddedRun == null) 1 else file("$embeddedRun/groups").readText().trim().toInt()
fun embeddedCheck(name: String, phase: String) = tasks.register<JavaExec>(name) {
    classpath = durchstich.runtimeClasspath
    mainClass.set("io.github.pt9912.openiam.referenzanwendung.EmbeddedInventoryKt")
    args(phase, embeddedRun.orEmpty(), embeddedForks, layout.buildDirectory.dir("test-results/durchstichTest").get().asFile)
    doFirst { args(durchstich.output.classesDirs.files.filter { it.isDirectory }) }
}

val discoverEmbedded = embeddedCheck("embeddedTestauswahl", "discover")
val checkEmbedded = embeddedCheck("embeddedErgebnisse", "verify")

tasks.register<Test>("durchstichTest") {
    if (embeddedRun != null) {
        require(embeddedForks in 1..2)
        dependsOn(discoverEmbedded)
        maxParallelForks = embeddedForks
        systemProperty("openiam.embedded.run", embeddedRun)
        systemProperty("junit.jupiter.tempdir.factory.default",
            "io.github.pt9912.openiam.referenzanwendung.EmbeddedTempDirectory")
        systemProperty("java.io.tmpdir", "$embeddedRun/jvm")
        finalizedBy(checkEmbedded)
    }
    dependsOn("auditVerifikationKlassenpfad")
    val auditClasspath = layout.buildDirectory.dir("audit-chain-verify/lib").get().asFile.path + "/*"
    systemProperty("openiam.audit.verify.classpath", auditClasspath)
    group = "verification"
    description = "E2E gegen PostgreSQL (make e2e-embedded); die Adresse nennt -Popeniam.durchstich.jdbcUrl."
    testClassesDirs = durchstich.output.classesDirs
    classpath = durchstich.runtimeClasspath
    useJUnitPlatform { excludeTags("keycloak", "ganzer-weg") }
    val jdbcUrl = providers.gradleProperty("openiam.durchstich.jdbcUrl").orElse("")
    inputs.property("jdbcUrl", jdbcUrl)
    systemProperty("openiam.durchstich.jdbcUrl", jdbcUrl.get())
    doFirst { systemProperty("openiam.durchstich.childClasspath", classpath.asPath) }
}

// Kopplung: tools/repo/durchstich-keycloak.sh nennt Adressen, Zertifikat, Geheimnis und das Compose-Projekt, dessen
// Keycloak der Test anhaelt; dieselben Eingaben bekommt ganzerWegTest.
val keycloakTests = mapOf(
    "keycloakTest" to ("keycloak" to "Provisionierung gegen PostgreSQL und Keycloak; Adressen und Compose-Projekt nennen -Popeniam.*."),
    "ganzerWegTest" to ("ganzer-weg" to "Ganzer Weg der Referenzanwendung gegen PostgreSQL und Keycloak; Adressen nennen -Popeniam.*."),
)
for ((taskName, spec) in keycloakTests) tasks.register<Test>(taskName) {
    group = "verification"
    description = spec.second
    testClassesDirs = durchstich.output.classesDirs
    classpath = durchstich.runtimeClasspath
    useJUnitPlatform { includeTags(spec.first) }
    val names = listOf(
        "openiam.durchstich.jdbcUrl", "openiam.keycloak.url", "openiam.keycloak.caFile", "openiam.keycloak.secretFile",
        "openiam.keycloak.composeProject", "openiam.keycloak.composeFiles",
    )
    for (name in names) {
        val value = providers.gradleProperty(name).orElse("")
        inputs.property(name, value)
        systemProperty(name, value.get())
    }
    // Das Geheimnis ist keine Eingabe der Task: es reist allein ueber die Umgebung bis in die Test-JVM.
    environment("OPENIAM_KEYCLOAK_CLIENT_SECRET", providers.environmentVariable("OPENIAM_KEYCLOAK_CLIENT_SECRET").orElse("").get())
}

// Quellsatz der Skalierungsmessung (`make skalierungsmessung`): Replikat und Steuerung als eigene Prozesse ueber
// die Basiskomposition. messungKlassenpfad legt ihren Klassenpfad als JAR-Dateien ab; tools/repo/skalierungsmessung.sh
// bindet das Verzeichnis in die Container ein.
val messung: SourceSet = sourceSets.create("messung") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations[messung.implementationConfigurationName].extendsFrom(configurations.implementation.get())
configurations[messung.runtimeOnlyConfigurationName].extendsFrom(configurations.runtimeOnly.get())

val messungJar = tasks.register<Jar>("messungJar") {
    archiveFileName.set("referenzanwendung-messung.jar")
    destinationDirectory.set(layout.buildDirectory.dir("messung-jar"))
    from(messung.output)
    from(sourceSets.main.get().output)
}

tasks.register<Sync>("messungKlassenpfad") {
    group = "build"
    description = "Klassenpfad der Skalierungsmessung als JAR-Dateien unter build/messung/lib."
    into(layout.buildDirectory.dir("messung/lib"))
    from(messungJar)
    from(messung.runtimeClasspath.filter { it.isFile && it.name.endsWith(".jar") })
}

// Nur der Statusdienst der Mess-PKI braucht blf-testing. Die A- und B-Worker verwenden ihren eigenen Klassenpfad.
val messhilfe = sourceSets.create("messhilfe") {
    compileClasspath += messung.output + sourceSets.main.get().output
    runtimeClasspath += messung.output + sourceSets.main.get().output
}
configurations[messhilfe.implementationConfigurationName].extendsFrom(configurations.implementation.get())
dependencies { add(messhilfe.implementationConfigurationName, project(":blf-testing")) }

val messhilfeJar = tasks.register<Jar>("messhilfeJar") {
    archiveFileName.set("referenzanwendung-messhilfe.jar")
    destinationDirectory.set(layout.buildDirectory.dir("messhilfe-jar"))
    from(messhilfe.output)
}
val messhilfeKlassenpfad = tasks.register<Sync>("messhilfeKlassenpfad") {
    into(layout.buildDirectory.dir("messhilfe/lib"))
    from(messhilfeJar)
    from(messhilfe.runtimeClasspath.filter { it.isFile && it.name.endsWith(".jar") })
}
tasks.named("messungKlassenpfad") { dependsOn(messhilfeKlassenpfad) }

// `make test` uebersetzt den Durchstich-Test und die Messung mit, ohne einen davon auszufuehren.
tasks.named("jvmMatrixTest") {
    dependsOn(durchstich.classesTaskName, messung.classesTaskName, messhilfe.classesTaskName)
}

// Der Manifest-Strukturtest liest die Klassen des aufgelösten produktiven Hauptquellsatzes.
val manifestRuntimeClasspath = sourceSets.main.get().runtimeClasspath
tasks.withType<Test>().configureEach {
    inputs.files(manifestRuntimeClasspath).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("openiam.manifest.runtimeClasspath", manifestRuntimeClasspath.asPath)
}

// SPEC-513 Anm. 6 Nr. 3 nimmt die Spezifikation vom Stempel aus. Der Abgleich läuft in jeder JVM-Matrix.
val eventTableTest = "io.github.pt9912.openiam.referenzanwendung.FrameworkEventTableTest"
val eventSpecification = rootProject.layout.projectDirectory.file("spec/specification.md")
val unitNames = tasks.withType<Test>().names.filter { it.matches(Regex("test|testJdk[0-9]+")) }
unitNames.forEach { unit ->
    val stamped = tasks.named<Test>(unit) { filter.excludeTestsMatching(eventTableTest) }
    val comparison = tasks.register<Test>("eventTable" + unit.replaceFirstChar { it.uppercase() }) {
        group = "verification"
        dependsOn(tasks.named("testClasses"))
        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath
        javaLauncher.set(stamped.get().javaLauncher)
        systemProperty("openiam.jvm.test", stamped.get().systemProperties.getValue("openiam.jvm.test")!!)
        filter.includeTestsMatching(eventTableTest)
        inputs.file(eventSpecification)
        doFirst {
            check(eventSpecification.asFile in inputs.files) { "spec/specification.md fehlt als Eingang von $name" }
        }
        systemProperty("openiam.eventSpecification", eventSpecification.asFile.absolutePath)
        systemProperty("junit.jupiter.execution.timeout.default", "2m")
    }
    tasks.named("jvmMatrixTest") { dependsOn(comparison) }
}
