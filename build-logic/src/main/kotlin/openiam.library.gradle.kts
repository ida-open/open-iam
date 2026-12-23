// Gemeinsame Konfiguration jedes JAR-Artefakts. Kopplung: gradle/jvm-targets.properties nennt Uebersetzungsziel und
// Test-JDKs; die Task jvmMatrixTest ist der Einstieg von `make test`.
import java.util.Properties

plugins {
    `java-library`
    id("org.jetbrains.kotlin.jvm")
    id("openiam.stempel")
}

group = "io.github.pt9912.openiam"

val libs = the<VersionCatalogsExtension>().named("libs")
val jvmTargets = Properties().apply {
    rootProject.file("gradle/jvm-targets.properties").inputStream().use(::load)
}
// Jeder andere Schluessel nennt ein JAR-Artefakt; die BOM-Artefakte werden nicht uebersetzt.
val unknownKeys = jvmTargets.stringPropertyNames() - setOf("supported", "default") -
    rootProject.subprojects.map { it.name }.filterNot { it.endsWith("-bom") }.toSet()
require(unknownKeys.isEmpty()) { "gradle/jvm-targets.properties: unbekannte Schluessel $unknownKeys" }
val supported = jvmTargets.getProperty("supported").split(",").map { it.trim().toInt() }
val compileJdk = jvmTargets.getProperty(project.name, jvmTargets.getProperty("default")).trim().toInt()
require(compileJdk in supported) { "$path: Uebersetzungsziel $compileJdk steht nicht in supported=$supported" }

kotlin {
    jvmToolchain(compileJdk)
}

// Die Hauptquellen uebersetzt der Build ganz, ohne Zustand einer frueheren Uebersetzung (SPEC-537 Anm. 8 Nr. 1); fuer
// Kotlin setzt es kotlin.incremental in gradle.properties. Gradle zaehlt options.isIncremental nicht zu den Eingaengen;
// als inputs.property uebersetzt eine Aenderung der Einstellung ein vorhandenes build/ neu.
tasks.compileJava {
    options.isIncremental = false
    inputs.property("openiam.inkrementell", options.isIncremental)
}

dependencies {
    testImplementation(platform(libs.findLibrary("junit-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

// Gradle haelt keinen Test-Task fuer aktuell. Unter `make test` uebernimmt ein Test-Task mit passendem Stempel sein
// Ergebnis aus stempel/ statt zu fahren (openiam.stempel, ADR-0070); jeder andere faehrt.
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    outputs.upToDateWhen { false }
}

// Vorgabe gegen Haenger der Unit-Stufe (ADR-0106 Nr. 2): Ein Warten ohne Frist in den Testquellen endet spaetestens
// hier. Kopplung: gilt fuer test und jeden testJdk<N>.
val unitTimeout = "junit.jupiter.execution.timeout.default" to "2m"

tasks.test {
    systemProperty("openiam.jvm.test", compileJdk)
    systemProperty(unitTimeout.first, unitTimeout.second)
}

val furtherJdks = supported.filter { it > compileJdk }.map { version ->
    tasks.register<Test>("testJdk$version") {
        group = "verification"
        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath
        javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(version)) })
        systemProperty("openiam.jvm.test", version)
        systemProperty(unitTimeout.first, unitTimeout.second)
    }
}

tasks.register("jvmMatrixTest") {
    group = "verification"
    description = "Uebersetzt Haupt- und Testquellen und testet auf jeder JDK ab dem Uebersetzungsziel."
    dependsOn(tasks.named("classes"), tasks.named("testClasses"), tasks.test, furtherJdks)
}
