// Stempel je Pruefeinheit (ADR-0070). Wirkt allein, wenn tools/repo/gradle.sh test die Eigenschaft
// openiam.stempel.lauf setzt, ein Verzeichnis ausserhalb des Arbeitsbaums; ohne sie fahren die Test-Tasks wie sonst.
// Am Wurzelprojekt: Task stempelPlan ruft tools/repo/stempel.sh plan. An jedem Projekt mit Plugin java: Task
// stempelHuelle schreibt <lauf>/huelle/<projekt>; jeder Test-Task `test` und `testJdk<n>` haengt an stempelPlan, faehrt
// nur, wenn der Plan ihn nicht uebernimmt, und laeuft in einem leeren Verzeichnis unter <lauf>/arbeit/.
// Jeder Test-Task erhaelt OPENIAM_CONTRACT_BERICHT = <arbeit>/bericht; ContractGateTest von blf-testing und
// open-iam-testing schreibt dort den Bericht von make contract-test, stempel.sh abschluss legt ihn neben den Stempel.
// Abdeckung (ADR-0099): Unter make test misst der Agent von JaCoCo allein am Task `test`, dem Test-Task auf dem
// Uebersetzungsziel; der Agent jedes anderen Test-Tasks ist aus. Nach dem Lauf wandelt openiam.abdeckung.Abdeckung die
// Ausfuehrungsdaten in <arbeit>/abdeckung.txt. stempelHuelle schreibt <lauf>/abdeckung-module/<projekt> (Name,
// Projektverzeichnis und Klassenverzeichnisse des Quellsatzes main). Der Task abdeckungWerkzeug am Wurzelprojekt
// schreibt <lauf>/abdeckung-werkzeug (JDK,
// Klassenpfad der Auswertung, Agent); ohne make test loest er allein seine Konfiguration auf (gradle.sh fetch, checksums).
// Kopplung: Zeilenform von Huelle und Plan in tools/repo/stempel.sh (Funktion plan), Pfad des Berichts, der Textform
// und der Listen in stempel.sh (Funktion abschluss).
import org.gradle.api.artifacts.component.ProjectComponentIdentifier
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.plugins.JacocoTaskExtension

val lauf: File? = providers.gradleProperty("openiam.stempel.lauf").orNull?.let(::File)

val katalog = the<VersionCatalogsExtension>().named("libs")
val jacocoVersion = katalog.findVersion("jacoco").get().requiredVersion

if (project == rootProject) {
    val werkzeug = configurations.create("abdeckungWerkzeug") {
        isCanBeConsumed = false
        isCanBeResolved = true
    }
    dependencies.addProvider(werkzeug.name, katalog.findLibrary("jacoco-core").get())
    dependencies.addProvider(werkzeug.name, katalog.findLibrary("jacoco-agent").get())
    val ziel = lauf?.resolve("abdeckung-werkzeug")
    val abdeckungWerkzeug = tasks.register("abdeckungWerkzeug") {
        outputs.upToDateWhen { false }
        doLast {
            val dateien = werkzeug.resolve().sortedBy { it.name }
            val agent = dateien.single { it.name == "org.jacoco.agent-$jacocoVersion.jar" }
            val programm = File(openiam.abdeckung.Abdeckung::class.java.protectionDomain.codeSource.location.toURI())
            val klassenpfad = listOf(programm) + dateien.filter { it != agent }
            if (ziel != null) {
                ziel.parentFile.mkdirs()
                ziel.writeText(
                    "java\t${System.getProperty("java.home")}\n" +
                        "klassenpfad\t${klassenpfad.joinToString(File.pathSeparator) { it.path }}\n" +
                        "agent\t${agent.path}\n",
                )
            }
        }
    }
    if (lauf != null) {
        tasks.register<Exec>("stempelPlan") {
            dependsOn(abdeckungWerkzeug)
            workingDir = rootDir
            commandLine("bash", rootDir.resolve("tools/repo/stempel.sh").path, "plan", lauf.path)
        }
    }
}

if (lauf != null && project != rootProject) {
    pluginManager.withPlugin("java") {
        val wurzel = rootDir
        val projektName = project.name
        val projektPfad = project.path
        val projektVerz = projectDir
        // Verzeichnis jedes Projekts relativ zur Wurzel; settings.gradle.kts setzt es vor der Auswertung.
        val verzeichnisse = rootProject.allprojects.associate { it.path to it.projectDir.relativeTo(wurzel).invariantSeparatorsPath }
        val sourceSets = the<SourceSetContainer>()
        // Die Huelle nennen die aufgeloesten Klassenpfade der Uebersetzung und des Test-Tasks.
        val klassenpfade = listOf("compileClasspath", "testCompileClasspath", "testRuntimeClasspath")
            .map { configurations.getByName(it).incoming.resolutionResult }
        val einheiten = tasks.withType<Test>().matching { Regex("test|testJdk[0-9]+").matches(it.name) }
        val ziel = lauf.resolve("huelle/$projektName")
        val modulZiel = lauf.resolve("abdeckung-module/$projektName")

        val huelle = tasks.register("stempelHuelle") {
            outputs.upToDateWhen { false }
            doLast {
                val zeilen = mutableListOf("projekt\t$projektPfad\t${verzeichnisse.getValue(projektPfad)}")
                sourceSets.flatMap { it.allSource.srcDirs }
                    .filterNot { it.canonicalFile.startsWith(projektVerz.canonicalFile) }
                    .forEach { zeilen += "aussen\t${it.path}" }
                klassenpfade.flatMap { it.allComponents }.map { it.id }
                    .filterIsInstance<ProjectComponentIdentifier>()
                    .filter { it.build.buildPath == ":" }
                    .map { it.projectPath }.plus(projektPfad).distinct().sorted()
                    .forEach { zeilen += "nutzt\t$it" }
                if (!sourceSets.getByName("test").allSource.isEmpty) {
                    einheiten.forEach {
                        val jdk = checkNotNull(it.systemProperties["openiam.jvm.test"]) { "${it.path}: openiam.jvm.test fehlt" }
                        zeilen += "einheit\ttest-$projektName-jdk$jdk\t${it.path}"
                    }
                }
                ziel.parentFile.mkdirs()
                ziel.writeText(zeilen.joinToString("\n", postfix = "\n"))
                val klassen = sourceSets.getByName("main").output.classesDirs.files
                    .map { it.relativeTo(wurzel).invariantSeparatorsPath }
                modulZiel.parentFile.mkdirs()
                val modul = listOf(projektName, verzeichnisse.getValue(projektPfad)) + klassen
                modulZiel.writeText(modul.joinToString("\t", postfix = "\n"))
            }
        }
        rootProject.tasks.named("stempelPlan") { dependsOn(huelle) }

        apply(plugin = "jacoco")
        extensions.configure<JacocoPluginExtension> { toolVersion = jacocoVersion }
        tasks.withType<Test>().configureEach {
            val gemessen = name == "test"
            val arbeit = lauf.resolve("arbeit/$projektName-$name")
            extensions.configure<JacocoTaskExtension> {
                isEnabled = gemessen
                destinationFile = arbeit.resolve("abdeckung.exec")
                includes = listOf("io.github.pt9912.openiam.*")
            }
            if (gemessen) {
                val testKlassen = testClassesDirs
                doLast {
                    openiam.abdeckung.Abdeckung.umwandeln(
                        arbeit.resolve("abdeckung.exec").toPath(),
                        arbeit.resolve("abdeckung.txt").toPath(),
                        testKlassen.files.map { it.toPath() },
                    )
                }
            }
        }

        val plan = lauf.resolve("plan")
        einheiten.configureEach {
            val taskPfad = path
            val arbeit = lauf.resolve("arbeit/$projektName-$name")
            dependsOn(":stempelPlan")
            onlyIf("der Plan uebernimmt das Ergebnis nicht") {
                plan.readLines().map { it.split('\t') }.none { it.size > 3 && it[1] == taskPfad && it[3] == "uebernommen" }
            }
            doFirst {
                arbeit.deleteRecursively()
                arbeit.mkdirs()
                workingDir = arbeit
                environment("OPENIAM_CONTRACT_BERICHT", arbeit.resolve("bericht").path)
            }
        }
    }
}

// Abdeckung der Tests mit Testumgebung (make durchstich-abdeckung): Allein mit der Eigenschaft
// openiam.durchstich.abdeckung, ein Verzeichnis, und ohne openiam.stempel.lauf misst der Agent von JaCoCo an den Tasks
// durchstichTest, keycloakTest und ganzerWegTest (E2E) und integrationTest (Integrationseinheit); jeder andere
// Test-Task faehrt ohne Agent. Ein gemessener Task gilt nie als aktuell und schreibt nach dem
// Lauf <verzeichnis>/<projekt>-<task>.txt, die Klassenzeilen ohne die Testklassen des Tasks; ohne Ausfuehrungsdaten
// schreibt er nichts. Kopplung: tools/repo/durchstich-abdeckung.sh setzt den Kopf davor und wertet aus.
val durchstichAbdeckung: File? = providers.gradleProperty("openiam.durchstich.abdeckung").orNull?.let(::File)
val durchstichTasks = setOf("durchstichTest", "keycloakTest", "ganzerWegTest", "integrationTest")

if (durchstichAbdeckung != null && lauf == null && project != rootProject) {
    pluginManager.withPlugin("java") {
        val projektName = project.name
        apply(plugin = "jacoco")
        extensions.configure<JacocoPluginExtension> { toolVersion = jacocoVersion }
        tasks.withType<Test>().configureEach {
            val gemessen = name in durchstichTasks
            val exec = durchstichAbdeckung.resolve("$projektName-$name.exec")
            val text = durchstichAbdeckung.resolve("$projektName-$name.txt")
            extensions.configure<JacocoTaskExtension> {
                isEnabled = gemessen
                destinationFile = exec
                includes = listOf("io.github.pt9912.openiam.*")
            }
            if (gemessen) {
                outputs.upToDateWhen { false }
                doFirst {
                    exec.delete()
                    text.delete()
                }
                // Kopplung: referenzanwendung/build.gradle.kts und openiam.integration setzen testClassesDirs dieser
                // Tasks auf die Quellsaetze durchstich und integration; gelesen wird der Wert im Lauf.
                doLast {
                    val testKlassen = (this as Test).testClassesDirs.files.map { it.toPath() }
                    if (exec.isFile) {
                        openiam.abdeckung.Abdeckung.umwandeln(exec.toPath(), text.toPath(), testKlassen)
                    }
                }
            }
        }
    }
}
