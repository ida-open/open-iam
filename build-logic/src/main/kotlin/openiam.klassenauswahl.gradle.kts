// Auswahl je Testklasse an einem Test-Task (ADR-0249). Ein Build-Skript wendet das Plugin allein an, wenn
// OPENIAM_KLASSENAUSWAHL gesetzt ist. Umgebung, alle Angaben Pflicht:
//   OPENIAM_KLASSENAUSWAHL             Arbeitsverzeichnis des Laufs
//   OPENIAM_KLASSENAUSWAHL_TASK        Name des Test-Tasks
//   OPENIAM_KLASSENAUSWAHL_EINTRAEGE   Ablage der Eintraege, deren Schluessel die Werte der Vorgabe bedeckt
//   OPENIAM_KLASSENAUSWAHL_WECHSELND   Liste der Werte, die je Lauf anders sind
// Task klassenauswahlVorgabe uebersetzt, was der Test-Task faehrt, und schreibt in das Arbeitsverzeichnis klassenpfad,
// testklassen, werkzeug und vorgabe; er faehrt keinen Fall. Der Test-Task laesst jede Testklasse aus, die
// <Arbeitsverzeichnis>/uebernehmen nennt, und faehrt jede andere, auch eine unbekannte.
// java.io.tmpdir der Testprozesse ist je Aufruf von Gradle ein neues leeres Verzeichnis im Arbeitsverzeichnis: Die Sonde
// zaehlt Dateien darin nicht, und keine stammt aus einem frueheren Lauf oder einem anderen Programm.
// Kopplung: tools/repo/klassenauswahl.sh ruft beide und liest die Dateien.
import java.nio.file.Files
import java.util.concurrent.Callable
import openiam.aufzeichnung.Vorgabe

fun angabe(name: String): String = providers.environmentVariable("OPENIAM_KLASSENAUSWAHL$name").orNull
    ?: throw GradleException("OPENIAM_KLASSENAUSWAHL$name fehlt")

val arbeit = file(angabe(""))
val eintraege = file(angabe("_EINTRAEGE"))
val wechselnd = file(angabe("_WECHSELND"))
val katalog = the<VersionCatalogsExtension>().named("libs")
val umbau = configurations.detachedConfiguration(
    *listOf("asm", "asm-commons").map { dependencies.create(katalog.findLibrary(it).get().get()) }.toTypedArray(),
)
val klassen = rootDir.resolve("build-logic/build/classes/java/main")
val wurzel = rootDir
val lauf = tasks.named<Test>(angabe("_TASK"))

tasks.register("klassenauswahlVorgabe") {
    // Ein mit map abgeleiteter Wert zieht den Test-Task selbst nach; hier zaehlt allein, was seinen Klassenpfad baut.
    dependsOn(Callable { lauf.get().classpath }, Callable { lauf.get().testClassesDirs })
    outputs.upToDateWhen { false }
    doLast {
        val task = lauf.get()
        val jdk = task.javaLauncher.get().metadata
        arbeit.mkdirs()
        arbeit.resolve("klassenpfad").writeText(task.classpath.files.joinToString(File.pathSeparator) { it.path })
        arbeit.resolve("testklassen").writeText(
            task.testClassesDirs.files.filter { it.isDirectory }.joinToString(File.pathSeparator) { it.path },
        )
        val werkzeug = (listOf(klassen) + umbau.files).joinToString(File.pathSeparator) { it.path }
        arbeit.resolve("werkzeug").writeText("java\t${jdk.installationPath.asFile.path}\nklassenpfad\t$werkzeug\n")
        // Der Agent der Aufzeichnung und sein Schalter aendern kein Ergebnis; ohne sie faehrt der volle Lauf.
        val argumente = task.allJvmArgs.filterNot { it.startsWith("-javaagent:") && "aufzeichnung-agent" in it }
            .filterNot { it == "-Xshare:off" }
        Vorgabe.schreiben(
            arbeit.resolve("vorgabe").toPath(), eintraege.toPath(), wurzel.toPath(), wechselnd.toPath(),
            mapOf(
                "JDK" to "${jdk.vendor} ${jdk.javaRuntimeVersion} ${jdk.jvmVersion}",
                "Gradle" to gradle.gradleVersion,
            ),
            argumente, task.environment.mapValues { it.value.toString() },
        )
    }
}

lauf.configure {
    systemProperty("java.io.tmpdir", Files.createTempDirectory(arbeit.toPath(), "temp").toString())
    val liste = arbeit.resolve("uebernehmen")
    val bestand = arbeit.resolve("bestand")
    val uebernommen = if (liste.isFile) liste.readLines().toSet() else emptySet()
    val bekannt = if (bestand.isFile) bestand.readLines().toSet() else emptySet()
    // Die Auswahl liest daraus, was in derselben Gruppe vor einer roten Testklasse lief.
    val reihenfolge = arbeit.resolve("reihenfolge")
    val gruppe = name
    fun testklasse(name: String) = generateSequence(name) { it.substringBeforeLast('$', "").ifEmpty { null } }
        .firstOrNull { it in bekannt }
    addTestListener(object : TestListener {
        private val gesehen = mutableSetOf<String>()

        override fun beforeSuite(suite: TestDescriptor) {
            val klasse = suite.className?.let(::testklasse) ?: return
            if (gesehen.add(klasse)) reihenfolge.appendText("$gruppe\t$klasse\n")
        }

        override fun afterSuite(suite: TestDescriptor, result: TestResult) = Unit
        override fun beforeTest(testDescriptor: TestDescriptor) = Unit
        override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) = Unit
    })
    exclude { element ->
        // Eine innere Testklasse gehoert zu der Testklasse, die sie umgibt, wenn sie nicht selbst im Bestand steht.
        val name = element.relativePath.pathString.removeSuffix(".class").replace('/', '.')
        !element.isDirectory && testklasse(name) in uebernommen
    }
}
