// Task detekt: Detekt (Konfiguration solid.konfig) ueber die Kotlin-Pfade aus solid.liste, Bericht
// <solid.bericht>/detekt.xml. Ein eigenes Projekt, damit Detekt und Konsist mit --parallel gleichzeitig laufen; das Plugin
// java gibt der Aufloesung die Attribute der JVM.
plugins {
    java
}

val werkzeug = configurations.create("werkzeug")

dependencies {
    werkzeug(libs.detekt.cli)
}

val wurzel = providers.gradleProperty("solid.wurzel")
val liste = providers.gradleProperty("solid.liste")
val konfig = providers.gradleProperty("solid.konfig")
val bericht = providers.gradleProperty("solid.bericht")

tasks.register<JavaExec>("detekt") {
    classpath = werkzeug
    mainClass = "dev.detekt.cli.Main"
    workingDir(wurzel)
    outputs.upToDateWhen { false }
    // Die Eingaben stehen in einer Argumentdatei, die Detekt (JCommander) als @<datei> liest: Zeile 1 `--input`, Zeile 2
    // die absoluten Kotlin-Pfade, mit ':' verbunden. Ihre Laenge haengt an keiner Grenze der Befehlszeile. JCommander
    // trennt jede Zeile an Leerraum und laesst Zeilen weg, die mit '#' beginnen; die Zeile beginnt mit '/'. Die Teile
    // hinter einer Trennung nimmt Detekt ohne Fehler als Hauptparameter freeCompilerArgs, die Eingabe fehlt dann still.
    // Dass kein Pfad geteilt wird, haelt allein tools/repo/solid-check.sh: Es weist Pfade mit ':' oder Leerraum und eine
    // Wurzel mit ':' oder Leerraum vor dem Start ab.
    val eingaben = temporaryDir.resolve("eingaben.txt")
    doFirst {
        val basis = wurzel.get()
        eingaben.writeText("--input\n" + File(liste.get()).readLines().joinToString(":") { "$basis/$it" } + "\n")
    }
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(
            "@$eingaben",
            "--config", konfig.get(),
            "--base-path", wurzel.get(),
            "--fail-on-severity", "Never",
            "--report", "checkstyle:${bericht.get()}/detekt.xml",
        )
    })
}

tasks.register("aufloesen") {
    val dateien = werkzeug
    doLast { dateien.files }
}
