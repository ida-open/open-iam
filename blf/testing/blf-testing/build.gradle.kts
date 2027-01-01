plugins {
    id("openiam.library")
    id("java-test-fixtures")
}

dependencies {
    api(project(":blf-api"))
    api(project(":blf-model"))
    api(project(":blf-provisioning-api"))
    testImplementation(project(":blf-catalog"))
    testImplementation(project(":blf-engine"))
    testImplementation(project(":blf-policy"))
    testImplementation(project(":blf-process"))
    testImplementation(project(":blf-security"))
    testImplementation(libs.kotlin.compiler.embeddable)
    testFixturesImplementation(libs.snakeyaml.engine)
}

// Die Test-Fixtures (gebundene Doubles, ADR-0108 Nr. 5) gehören nicht zum veröffentlichten Vertragsartefakt.
(components["java"] as AdhocComponentWithVariants).apply {
    withVariantsFromConfiguration(configurations["testFixturesApiElements"]) { skip() }
    withVariantsFromConfiguration(configurations["testFixturesRuntimeElements"]) { skip() }
}

// Der JDK-Strukturtest liest den tatsächlichen Java-Hauptquellsatz in seinem eigenen Arbeitsverzeichnis.
val manifestSources = rootProject.layout.projectDirectory.dir("blf/core/blf-engine/src/main/java")
tasks.withType<Test>().configureEach {
    inputs.dir(manifestSources).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("openiam.manifest.sources", manifestSources.asFile.absolutePath)
}

// Die beiden Einzelschreiberregeln lesen die tatsächlich gebundenen Hauptquellsätze (ADR-0155, SPEC-082).
// Dasselbe Manifest liest der Prüfer der Typmodule für die Module unter iam/types (SPEC-253 Nr. 1).
fun writerInputLines(group: String, module: String, directory: File, kind: String, sourceSet: SourceDirectorySet?): List<String> {
    val sources = checkNotNull(sourceSet) { "Hauptquellsatz fehlt: $module/$kind" }
    val roots = sources.srcDirs.map(File::getAbsoluteFile).sortedBy { it.path }
    val files = sources.files.map(File::getAbsoluteFile).sortedBy { it.path }
    val lines = mutableListOf(listOf(group, "set", module, directory.absolutePath, kind).joinToString("\t"))
    roots.forEach { root -> lines += listOf(group, "root", module, kind, root.path).joinToString("\t") }
    files.forEach { file ->
        val root = roots.filter { file.toPath().startsWith(it.toPath()) }.maxByOrNull { it.toPath().nameCount }
            ?: error("Quelle liegt außerhalb der ermittelten Wurzeln: $module/$kind")
        lines += listOf(group, "file", module, kind, root.path, file.path).joinToString("\t")
    }
    return lines
}

val writerFixtureRoot = layout.buildDirectory.dir("writer-fitness-fixtures").get().asFile
val writerFixtureCatalog = layout.projectDirectory.file("src/test/resources/writer-fitness-cases.tsv")
val writerFixtureModules = listOf("open-iam-access", "open-iam-identity", "open-iam-governance", "empty")
val writerFixtureInputs = writerFixtureModules.flatMap { module ->
    val projectDir = writerFixtureRoot.resolve(module)
    listOf("kotlin", "java", "resources").map { kind ->
        val source = objects.sourceDirectorySet("writerFixture${module}${kind}", "Hauptquellen $module/$kind")
        source.srcDir(projectDir.resolve("src/main/$kind"))
        if (module == "open-iam-access" && kind == "kotlin") source.srcDir(projectDir.resolve("additional/kotlin"))
        Triple(module, kind, source)
    }
}
val writerFixtureTest = objects.sourceDirectorySet("writerFixtureTest", "Ausgenommener Testquellsatz")
    .srcDir(writerFixtureRoot.resolve("open-iam-access/src/test/kotlin"))
val writerFitnessInput = layout.buildDirectory.file("writer-fitness-input.tsv")
val writerFitnessManifest = tasks.register("writerFitnessManifest") {
    inputs.file(writerFixtureCatalog)
    outputs.dir(writerFixtureRoot)
    outputs.file(writerFitnessInput)
    outputs.upToDateWhen { false }
    doLast {
        writerFixtureRoot.deleteRecursively()
        for (row in writerFixtureCatalog.asFile.readLines()) {
            val (path, body) = row.split('\t', limit = 2)
            writerFixtureRoot.resolve(path).apply {
                parentFile.mkdirs()
                writeText(body.replace("\\n", "\n") + "\n")
            }
        }
        val lines = mutableListOf<String>()
        for (module in rootProject.subprojects.sortedBy { it.path }) {
            val main = module.extensions.findByType<SourceSetContainer>()?.findByName("main")
            if (main == null) {
                check(module.plugins.hasPlugin("java-platform")) { "Main-Quellsatz fehlt: ${module.path}" }
                continue
            }
            val kotlinSources = module.extensions.getByType<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension>()
                .sourceSets.getByName("main").kotlin
            for ((kind, source) in listOf("kotlin" to kotlinSources, "java" to main.java, "resources" to main.resources)) {
                lines += writerInputLines("main", module.name, module.projectDir, kind, source)
            }
        }
        writerFixtureInputs.forEach { (module, kind, source) ->
            lines += writerInputLines("fixture", module, writerFixtureRoot.resolve(module), kind, source)
        }
        lines += writerInputLines("excluded", "open-iam-access", writerFixtureRoot.resolve("open-iam-access"), "kotlin", writerFixtureTest)
        val failure = runCatching { writerInputLines("fixture", "empty", writerFixtureRoot.resolve("empty"), "resources", null) }
        lines += "discovery-failure\t${failure.isFailure}"
        writerFitnessInput.get().asFile.apply { parentFile.mkdirs(); writeText(lines.joinToString("\n", postfix = "\n")) }
    }
}

val writerFitness = tasks.register<Test>("writerFitness") {
    group = "verification"
    dependsOn(writerFitnessManifest, tasks.named("testClasses"))
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    filter.includeTestsMatching("io.github.pt9912.openiam.blf.testing.architecture.WriterFitnessTest")
    filter.includeTestsMatching("io.github.pt9912.openiam.blf.testing.architecture.TypeModule*Test")
    inputs.file(writerFitnessInput)
    systemProperty("openiam.writerFitness.input", writerFitnessInput.get().asFile.absolutePath)
    systemProperty("openiam.typeModules.directory", rootProject.layout.projectDirectory.dir("iam/types").asFile.absolutePath)
    systemProperty("junit.jupiter.execution.timeout.default", "2m")
    outputs.upToDateWhen { false }
}
tasks.matching { it.name == "jvmMatrixTest" }.configureEach { dependsOn(writerFitness) }
tasks.withType<Test>().matching { it.name == "test" || it.name.startsWith("testJdk") }.configureEach {
    filter.excludeTestsMatching("io.github.pt9912.openiam.blf.testing.architecture.WriterFitnessTest")
    filter.excludeTestsMatching("io.github.pt9912.openiam.blf.testing.architecture.TypeModule*Test")
}
