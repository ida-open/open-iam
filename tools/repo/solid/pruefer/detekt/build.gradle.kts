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
    // Detekt trennt Eingaben mit ':'; tools/repo/solid-check.sh weist Pfade mit ':' vorher ab.
    argumentProviders.add(CommandLineArgumentProvider {
        val basis = wurzel.get()
        listOf(
            "--input", File(liste.get()).readLines().joinToString(":") { "$basis/$it" },
            "--config", konfig.get(),
            "--base-path", basis,
            "--fail-on-severity", "Never",
            "--report", "checkstyle:${bericht.get()}/detekt.xml",
        )
    })
}

tasks.register("aufloesen") {
    val dateien = werkzeug
    doLast { dateien.files }
}
