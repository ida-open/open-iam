// Aufzeichnung des Eingangs je Testklasse: haengt den Agenten aus openiam.aufzeichnung an den Task integrationTest.
// openiam.integration wendet das Plugin allein mit OPENIAM_AUFZEICHNUNG=1 an. OPENIAM_AUFZEICHNUNG_ABLAGE nennt das
// Verzeichnis des Laufs; fehlt es, scheitert die Konfiguration.
// Zwei Archive: aufzeichnungAgent (Einstieg und Listener, auf dem Klassenpfad der Tests) und aufzeichnungKern (Sonde,
// beim obersten Klassenlader). Beide entstehen aus den uebersetzten Klassen von build-logic, nicht aus dem Archiv, das
// Gradle fuer Build-Skripte umschreibt.
// Kopplung: tools/repo/integration-test.sh liest <ablage>/werkzeug (Zeilen java und klassenpfad) und
// <ablage>/klassenpfad; tools/repo/aufzeichnung-probe.sh baut dieselben Archive.
import java.util.Properties

val ablage = file(
    providers.environmentVariable("OPENIAM_AUFZEICHNUNG_ABLAGE").orNull
        ?: throw GradleException("OPENIAM_AUFZEICHNUNG ohne OPENIAM_AUFZEICHNUNG_ABLAGE"),
)
val katalog = the<VersionCatalogsExtension>().named("libs")
val umbau = configurations.detachedConfiguration(
    *listOf("asm", "asm-commons").map { dependencies.create(katalog.findLibrary(it).get().get()) }.toTypedArray(),
)
val klassen = rootDir.resolve("build-logic/build/classes/java/main")
val sonde = "openiam/aufzeichnung/sonde"

val agent = tasks.register<Jar>("aufzeichnungAgent") {
    archiveBaseName = "aufzeichnung-agent"
    archiveVersion = ""
    destinationDirectory = layout.buildDirectory.dir("aufzeichnung")
    from(klassen) { include("$sonde/Start*.class", "$sonde/Beobachter*.class") }
    from(resources.text.fromString("openiam.aufzeichnung.sonde.Beobachter\n")) {
        into("META-INF/services")
        rename { "org.junit.platform.launcher.TestExecutionListener" }
    }
    manifest.attributes("Premain-Class" to "openiam.aufzeichnung.sonde.Start", "Can-Retransform-Classes" to "true")
}
val kern = tasks.register<Jar>("aufzeichnungKern") {
    archiveBaseName = "aufzeichnung-kern"
    archiveVersion = ""
    destinationDirectory = layout.buildDirectory.dir("aufzeichnung")
    from(klassen) {
        include("$sonde/*.class")
        exclude("$sonde/Start*.class", "$sonde/Beobachter*.class")
    }
}

tasks.named<Test>("integrationTest") {
    dependsOn(agent, kern)
    val agentDatei = agent.flatMap { it.archiveFile }
    val kernDatei = kern.flatMap { it.archiveFile }
    val konfiguration = ablage.resolve("konfiguration")
    val wurzel = rootDir
    val einmalig = rootDir.resolve("tools/repo/aufzeichnung/einmalig.tsv")
    jvmArgumentProviders.add(CommandLineArgumentProvider {
        listOf("-Xshare:off", "-javaagent:${agentDatei.get().asFile.path}=${konfiguration.path}")
    })
    val starter = javaLauncher
    doFirst {
        val pfad = classpath.files.joinToString(File.pathSeparator) { it.path }
        val werkzeug = (listOf(klassen) + umbau.files).joinToString(File.pathSeparator) { it.path }
        ablage.mkdirs()
        Properties().apply {
            setProperty("kern", kernDatei.get().asFile.path)
            setProperty("werkzeug", werkzeug)
            setProperty("ablage", ablage.path)
            setProperty("wurzel", wurzel.path)
            setProperty("einmalig", einmalig.path)
            setProperty("klassenpfad", pfad)
        }.let { inhalt -> konfiguration.writer().use { inhalt.store(it, null) } }
        ablage.resolve("klassenpfad").writeText(pfad)
        val java = starter.orNull?.metadata?.installationPath?.asFile?.path ?: System.getProperty("java.home")
        ablage.resolve("werkzeug").writeText("java\t$java\nklassenpfad\t$werkzeug\n")
    }
}
