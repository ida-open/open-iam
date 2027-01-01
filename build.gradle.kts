// Das Wurzelprojekt traegt keine Quellen; es fuehrt die Stempel der Test-Tasks.
plugins {
    id("openiam.stempel")
    id("openiam.vertragsverbraucher")
    id("openiam.vorabversion")
}

// Die Strukturprüfung erhält die tatsächlichen Main-Quellen, Klassenausgaben und Übersetzungspfade.
val processProofModules = listOf("blf-api", "blf-model", "blf-catalog", "blf-process", "blf-engine",
    "blf-persistence-postgresql", "referenzanwendung", "blf-rules", "blf-policy")
tasks.register("prozessStrukturEingang") {
    dependsOn(processProofModules.map { ":$it:classes" })
    outputs.upToDateWhen { false }
    doLast {
        val lines = mutableListOf<String>()
        for (name in processProofModules) {
            val main = project(":$name").extensions.getByType<SourceSetContainer>().getByName("main")
            val classes = main.output.classesDirs.files.filter { it.isDirectory }.map { it.absolutePath }.sorted()
            check(classes.isNotEmpty()) { "Keine Main-Klassen: $name" }
            lines += (listOf("module", name) + classes).joinToString("\t")
            main.allJava.files.filter { it.isFile }.sortedBy { it.path }.forEach { lines += "source\t${it.absolutePath}" }
            main.compileClasspath.files.filter { it.exists() }.sortedBy { it.path }.forEach { lines += "classpath\t${it.absolutePath}" }
        }
        val output = layout.buildDirectory.file("process-proof-input.tsv").get().asFile
        output.parentFile.mkdirs()
        output.writeText(lines.joinToString("\n", postfix = "\n"))
    }
}
