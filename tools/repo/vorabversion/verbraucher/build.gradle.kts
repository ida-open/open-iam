// anwendung nennt allein, was eine Anwendung verdrahtet, testkit allein das Testkit: Alles Uebrige kommt transitiv.
// alle nennt jedes abgelegte Modul. Keine Abhaengigkeit ausser dem BOM nennt eine Version.
plugins {
    id("org.jetbrains.kotlin.jvm") apply false
}

val openiam = "io.github.pt9912.openiam"
val declared = mapOf(
    "anwendung" to listOf("blf-policy", "blf-persistence-postgresql"),
    "alle" to providers.gradleProperty("module").get().split(","),
    "testkit" to listOf("blf-testing"),
)

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    extensions.configure<JavaPluginExtension> { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
    dependencies.add("implementation", dependencies.platform("$openiam:blf-bom:${providers.gradleProperty("blfVersion").get()}"))
    declared.getValue(name).forEach { dependencies.add("implementation", "$openiam:$it") }
    val classpath = the<SourceSetContainer>()["main"].runtimeClasspath
    val output = layout.projectDirectory.file("klassenpfad.txt").asFile
    tasks.register("klassenpfad") {
        inputs.files(classpath)
        doLast { output.writeText(classpath.files.filter { it.exists() }.joinToString(File.pathSeparator)) }
    }
}

// Je Zeile von ordnung/paare zwei Versionen, die hoehere zuletzt (SPEC-1015 Nr. 3).
tasks.register("ordnung") {
    val pairs = rootDir.resolve("ordnung/paare").readLines().map { it.split(" ") }
    val chosen = pairs.map { (lower, higher) ->
        val both = configurations.detachedConfiguration(
            dependencies.create("probe.ordnung:x:$lower"), dependencies.create("probe.ordnung:x:$higher"),
        )
        Triple(lower, higher, both.incoming.resolutionResult.rootComponent)
    }
    doLast {
        for ((lower, higher, root) in chosen) {
            val versions = root.get().dependencies.map { (it as ResolvedDependencyResult).selected.moduleVersion!!.version }.toSet()
            check(versions == setOf(higher)) { "Gradle ordnet $higher nicht ueber $lower: $versions" }
        }
    }
}
