// Quellsatz `integration` eines Adapters oder Connectors (SPEC-542 Anm. 10 Nr. 2): Kotlin unter src/integration/kotlin,
// Ressourcen unter src/integration/resources und src/integration/fixtures; die Fixtures sieht auch der Quellsatz test
// (DDL nach Nr. 8). Task integrationTest faehrt die Faelle auf der JDK des Uebersetzungsziels; jvmMatrixTest uebersetzt
// den Quellsatz, faehrt ihn aber nicht.
// Stufengrenze: Nach der Auswertung aller Projekte folgt das Plugin je Projekt mit diesem Plugin den erklaerten
// Projektkanten von integrationCompileClasspath und integrationRuntimeClasspath und weiter denen der runtimeElements
// jedes erreichten Projekts. Erreicht es :referenzanwendung, ein Projekt unter blf/core/ oder iam/application/ oder ein
// Projekt unter blf/adapters/ oder iam/adapters/ ausser dem eigenen, endet die Konfiguration mit Fehler, der jedes
// Projekt mit jeder dieser Kanten nennt. Die Huelle nennt die Projekte der aufgeloesten Klassenpfade.
// Unter make test (Eigenschaft openiam.stempel.lauf) schreibt Task integrationHuelle <lauf>/integration/<Kennung>:
// Zeile `projekt <pfad> <verzeichnis>` des eigenen Projekts, je Projekt der beiden Klassenpfade `nutzt <verzeichnis>`
// und je Quellverzeichnis ausserhalb des Projektverzeichnisses `aussen <pfad>`. Kennung integration-<projekt>-jdk<z>,
// <z> aus gradle/jvm-targets.properties (Eintrag des Projekts, sonst default).
// Kopplung: tools/repo/stempel.sh liest die Huelle (Funktion integration_einheiten), tools/repo/gradle.sh integration setzt
// openiam.integration.composeProjekt und openiam.integration.bericht, die der Task als Systemeigenschaften
// openiam.integration.composeProjekt, openiam.integration.composeDatei und openiam.integration.bericht weitergibt.
// Mit OPENIAM_AUFZEICHNUNG=1 in der Umgebung haengt openiam.aufzeichnung den Agenten der Aufzeichnung an den Task.
// Mit OPENIAM_KLASSENAUSWAHL in der Umgebung laesst openiam.klassenauswahl uebernommene Testklassen am Task aus.
import java.util.Properties
import org.gradle.api.artifacts.component.ProjectComponentIdentifier

plugins {
    java
}

val quellsaetze = the<SourceSetContainer>()
val hauptsatz = quellsaetze.getByName("main")
val quellsatz = quellsaetze.create("integration") {
    compileClasspath += hauptsatz.output
    runtimeClasspath += hauptsatz.output
    resources.srcDir("src/integration/fixtures")
}
quellsaetze.getByName("test").resources.srcDir("src/integration/fixtures")
configurations.getByName("integrationImplementation").extendsFrom(configurations.getByName("implementation"))
configurations.getByName("integrationRuntimeOnly").extendsFrom(configurations.getByName("runtimeOnly"))
pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
    val katalog = extensions.findByType<VersionCatalogsExtension>()?.find("libs")?.orElse(null)
    if (katalog != null) {
        dependencies.add("integrationImplementation", dependencies.platform(katalog.findLibrary("junit-bom").get().get()))
        dependencies.add("integrationImplementation", katalog.findLibrary("junit-jupiter").get().get())
        dependencies.add("integrationRuntimeOnly", katalog.findLibrary("junit-platform-launcher").get().get())
    }
}

val ziele = Properties().apply { rootProject.file("gradle/jvm-targets.properties").inputStream().use(::load) }
val zielJdk = ziele.getProperty(project.name, ziele.getProperty("default")).trim()
val kennung = "integration-${project.name}-jdk$zielJdk"

tasks.register<Test>("integrationTest") {
    group = "verification"
    description = "Faehrt den Quellsatz integration gegen die Testumgebung aus src/integration/compose.yaml."
    testClassesDirs = quellsatz.output.classesDirs
    classpath = quellsatz.runtimeClasspath
    useJUnitPlatform()
    // Ausdruecklich genannt, sonst setzt Gradle den Wert erst beim Start und die Vorgabe der Auswahl kennt ihn nicht.
    maxHeapSize = "512m"
    outputs.upToDateWhen { false }
    systemProperty("openiam.integration.kennung", kennung)
    systemProperty("openiam.integration.composeDatei", file("src/integration/compose.yaml").path)
    providers.gradleProperty("openiam.integration.composeProjekt").orNull
        ?.let { systemProperty("openiam.integration.composeProjekt", it) }
    providers.gradleProperty("openiam.integration.bericht").orNull
        ?.let { systemProperty("openiam.integration.bericht", it) }
}
tasks.matching { it.name == "jvmMatrixTest" }.configureEach { dependsOn(quellsatz.classesTaskName) }
if (providers.environmentVariable("OPENIAM_AUFZEICHNUNG").orNull == "1") {
    apply(plugin = "openiam.aufzeichnung")
}
if (providers.environmentVariable("OPENIAM_KLASSENAUSWAHL").isPresent) {
    apply(plugin = "openiam.klassenauswahl")
}

val wurzel = rootDir
val eigenesVerz = projectDir.relativeTo(wurzel).invariantSeparatorsPath
val eigenerPfad = path
val verzeichnisse = rootProject.allprojects.associate { it.path to it.projectDir.relativeTo(wurzel).invariantSeparatorsPath }

/** Die Projekte beider Klassenpfade des Quellsatzes, als Pfad. */
fun kanten(): List<String> = listOf("integrationCompileClasspath", "integrationRuntimeClasspath")
    .flatMap { configurations.getByName(it).incoming.resolutionResult.allComponents }
    .map { it.id }.filterIsInstance<ProjectComponentIdentifier>()
    .filter { it.build.buildPath == ":" }.map { it.projectPath }.distinct().sorted()

/**
 * Die Projekte, die die Klassenpfade des Quellsatzes erreichen, aus den erklärten Kanten nach der Auswertung: die
 * Projektkanten beider Klassenpfade, dann je erreichtes Projekt die Projektkanten seiner `runtimeElements`.
 */
fun erreicht(): List<String> {
    fun projektkanten(konfiguration: Configuration?) =
        konfiguration?.allDependencies?.withType<ProjectDependency>()?.map { it.path }.orEmpty()
    val offen = ArrayDeque(listOf("integrationCompileClasspath", "integrationRuntimeClasspath")
        .flatMap { projektkanten(configurations.getByName(it)) })
    val gesehen = sortedSetOf<String>()
    while (offen.isNotEmpty()) {
        val kante = offen.removeFirst()
        if (gesehen.add(kante)) {
            offen += projektkanten(rootProject.project(kante).configurations.findByName("runtimeElements"))
        }
    }
    return gesehen.toList()
}

/** Die verbotenen Kanten des Quellsatzes, je mit Grund. */
fun verstoesse(): List<String> = erreicht().mapNotNull { kante ->
    val verz = verzeichnisse.getValue(kante)
    when {
        kante == eigenerPfad -> null
        kante == ":referenzanwendung" -> "$kante (Komposition)"
        verz.startsWith("blf/core/") || verz.startsWith("iam/application/") -> "$kante (Core)"
        verz.startsWith("blf/adapters/") || verz.startsWith("iam/adapters/") -> "$kante (zweiter Adapter)"
        else -> null
    }
}

/** Die Pruefungen aller Projekte mit diesem Plugin; ein Lauf nach der Auswertung meldet alle Befunde zusammen. */
class Pruefliste {
    val pruefungen = mutableListOf<() -> List<String>>()
}

val pruefliste = gradle.extensions.extraProperties.let { extra ->
    if (!extra.has("openiam.integration.pruefliste")) {
        val neu = Pruefliste()
        extra.set("openiam.integration.pruefliste", neu)
        gradle.projectsEvaluated {
            val befunde = neu.pruefungen.flatMap { it() }
            if (befunde.isNotEmpty()) {
                throw GradleException("Quellsatz integration mit verbotener Kante (SPEC-542 Anm. 10 Nr. 2):\n" +
                    befunde.joinToString("\n"))
            }
        }
    }
    extra.get("openiam.integration.pruefliste") as Pruefliste
}
pruefliste.pruefungen += { verstoesse().map { "$eigenerPfad -> $it" } }

val lauf: File? = providers.gradleProperty("openiam.stempel.lauf").orNull?.let(::File)
if (lauf != null) {
    val ziel = lauf.resolve("integration/$kennung")
    val projektVerz = projectDir
    val quellen = quellsaetze
    val huelle = tasks.register("integrationHuelle") {
        outputs.upToDateWhen { false }
        doLast {
            val zeilen = mutableListOf("projekt\t$eigenerPfad\t$eigenesVerz")
            quellen.flatMap { it.allSource.srcDirs + it.resources.srcDirs }
                .filterNot { it.canonicalFile.startsWith(projektVerz.canonicalFile) }
                .distinct().forEach { zeilen += "aussen\t${it.path}" }
            kanten().forEach { zeilen += "nutzt\t${verzeichnisse.getValue(it)}" }
            ziel.parentFile.mkdirs()
            ziel.writeText(zeilen.joinToString("\n", postfix = "\n"))
        }
    }
    tasks.matching { it.name == "jvmMatrixTest" }.configureEach { dependsOn(huelle) }
}
