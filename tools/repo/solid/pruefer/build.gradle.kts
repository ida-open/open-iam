// Werkzeuge von make solid-check (SPEC-077, SPEC-111; ADR-0014): Task suppression faehrt solid.Suppression (Konsist),
// Task :detekt:detekt faehrt Detekt; pruefen faehrt beide, mit --parallel gleichzeitig.
// Eigenschaften, gesetzt von tools/repo/gradle.sh solid: solid.wurzel (Wurzel des Repositorys), solid.liste (Datei mit je
// Zeile einem Kotlin-Pfad relativ zur Wurzel), solid.zeitliste (die Pfade aus solid.liste in der Zone von SOLID-ZEIT-01),
// solid.konfig (Detekt-Konfiguration), solid.bericht (Verzeichnis, in das detekt.xml, suppression.txt und wartezeit.txt
// kommen).
// Kopplung: tools/repo/solid-check.sh liest beide Dateien; Task aufloesen holt, was pruefen braucht (gradle.sh fetch).
plugins {
    java
}

dependencies {
    implementation(libs.konsist)
    // Syntaxbaum von Konsist: Konsist fuehrt den Compiler nur zur Laufzeit; uebersetzt wird gegen dieselbe Version.
    compileOnly(libs.kotlin.compiler.embeddable)
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
}

val wurzel = providers.gradleProperty("solid.wurzel")
val liste = providers.gradleProperty("solid.liste")
val zeitliste = providers.gradleProperty("solid.zeitliste")
val bericht = providers.gradleProperty("solid.bericht")

val suppression = tasks.register<JavaExec>("suppression") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "solid.Suppression"
    workingDir(wurzel)
    outputs.upToDateWhen { false }
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(
            wurzel.get(), liste.get(), "${bericht.get()}/suppression.txt", zeitliste.get(),
            "${bericht.get()}/wartezeit.txt",
        )
    })
}

tasks.register("pruefen") {
    dependsOn(suppression, ":detekt:detekt")
}

tasks.register("aufloesen") {
    dependsOn(tasks.named("classes"), ":detekt:aufloesen")
    val dateien = configurations.runtimeClasspath
    doLast { dateien.get().files }
}
