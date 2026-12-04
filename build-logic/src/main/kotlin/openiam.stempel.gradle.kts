// Stempel je Pruefeinheit (ADR-0070). Wirkt allein, wenn tools/repo/gradle.sh test die Eigenschaft
// openiam.stempel.lauf setzt, ein Verzeichnis ausserhalb des Arbeitsbaums; ohne sie fahren die Test-Tasks wie sonst.
// Am Wurzelprojekt: Task stempelPlan ruft tools/repo/stempel.sh plan. An jedem Projekt mit Plugin java: Task
// stempelHuelle schreibt <lauf>/huelle/<projekt>; jeder Test-Task `test` und `testJdk<n>` haengt an stempelPlan, faehrt
// nur, wenn der Plan ihn nicht uebernimmt, und laeuft in einem leeren Verzeichnis unter <lauf>/arbeit/.
// Jeder Test-Task erhaelt OPENIAM_CONTRACT_BERICHT = <arbeit>/bericht; ContractGateTest von blf-testing und
// open-iam-testing schreibt dort den Bericht von make contract-test, stempel.sh abschluss legt ihn neben den Stempel.
// Kopplung: Zeilenform von Huelle und Plan in tools/repo/stempel.sh (Funktion plan), Pfad des Berichts in
// stempel.sh (Funktion abschluss).
import org.gradle.api.artifacts.component.ProjectComponentIdentifier

val lauf: File? = providers.gradleProperty("openiam.stempel.lauf").orNull?.let(::File)

if (lauf != null && project == rootProject) {
    tasks.register<Exec>("stempelPlan") {
        workingDir = rootDir
        commandLine("bash", rootDir.resolve("tools/repo/stempel.sh").path, "plan", lauf.path)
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
            }
        }
        rootProject.tasks.named("stempelPlan") { dependsOn(huelle) }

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
