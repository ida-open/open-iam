import java.security.MessageDigest
import java.util.Properties
import org.gradle.api.artifacts.verification.DependencyVerificationMode
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import org.gradle.api.publish.tasks.GenerateModuleMetadata
import org.w3c.dom.Element

val probeGroup = "io.github.pt9912.openiam"
val probeVersion = "0-vertrag"
val blf = listOf("blf-api", "blf-model", "blf-provisioning-api", "blf-testing")
val iam = blf + listOf("open-iam-api", "open-iam-domain", "open-iam-testing")
val consumers = mapOf("blf-testing" to blf, "open-iam-testing" to iam)
val repositoryDirectory = layout.buildDirectory.dir("vertragsrepository")
val plan = providers.gradleProperty("openiam.stempel.lauf").orNull?.let { File(it, "plan") }
val sourceRoot = rootDir
// Neben der Publikation der lokalen Vorabversion (openiam.vorabversion) legt kein Modul die Publikation vertrag an.
val vorabversion = providers.gradleProperty("openiam.vorabversion").isPresent
val jdkPaths = providers.systemProperty("org.gradle.java.installations.paths")
val kotlinVersion = the<VersionCatalogsExtension>().named("libs").findVersion("kotlin").get().requiredVersion
val jvmTargets = Properties().apply { sourceRoot.resolve("gradle/jvm-targets.properties").inputStream().use(::load) }

fun runs(testPath: String): Boolean = plan?.readLines()?.none { line ->
    val parts = line.split('\t')
    parts.size > 3 && parts[1] == testPath && parts[3] == "uebernommen"
} ?: true

val cleanRepository = tasks.register("vertragsrepositoryVorbereiten") {
    val target = repositoryDirectory
    if (plan != null) dependsOn("stempelPlan")
    onlyIf("mindestens eine Testkit-Einheit fährt") {
        consumers.keys.any { name ->
            subprojects.first { it.name == name }.tasks.withType<Test>().any { runs(it.path) }
        }
    }
    doLast { target.get().asFile.deleteRecursively() }
}

subprojects {
    if (vorabversion || name !in iam) return@subprojects
    val producer = this
    pluginManager.withPlugin("java") {
        pluginManager.apply("maven-publish")
        extensions.configure<PublishingExtension>("publishing") {
            publications.create<MavenPublication>("vertrag") {
                groupId = probeGroup
                version = probeVersion
                from(producer.components["java"])
                pom.withXml {
                    val dependencies = asElement().getElementsByTagName("dependency")
                    for (i in 0 until dependencies.length) {
                        val dependency = dependencies.item(i) as Element
                        if (dependency.getElementsByTagName("groupId").item(0).textContent == probeGroup) {
                            dependency.getElementsByTagName("version").item(0).textContent = probeVersion
                        }
                    }
                }
            }
            repositories.maven {
                name = "vertrag"
                url = uri(repositoryDirectory)
            }
        }
        tasks.withType<GenerateModuleMetadata>().configureEach {
            if (name == "generateMetadataFileForVertragPublication") enabled = false
        }
        tasks.withType<PublishToMavenRepository>().configureEach {
            if (name == "publishVertragPublicationToVertragRepository") {
                dependsOn(cleanRepository)
                onlyIf("ein Verbraucher dieses Artefakts fährt") {
                    consumers.any { (name, artifacts) ->
                        producer.name in artifacts && rootProject.project(":$name").tasks.withType<Test>().any {
                            runs(it.path)
                        }
                    }
                }
            }
        }
    }

    val artifacts = consumers[name] ?: return@subprojects
    val kit = name
    val target = jvmTargets.getProperty(kit, jvmTargets.getProperty("default")).toInt()
    val jdks = jvmTargets.getProperty("supported").split(",").map { it.trim().toInt() }.filter { it >= target }
    for (jdk in jdks) {
        val testName = if (jdk == target) "test" else "testJdk$jdk"
        val testPath = ":$kit:$testName"
        val directory = layout.buildDirectory.dir("vertragsverbraucher/$jdk")
        val evidence = directory.map { it.file("ergebnisse") }
        val preparation = tasks.register<Sync>("vertragsverbraucherVorbereitenJdk$jdk") {
            if (plan != null) dependsOn(":stempelPlan")
            dependsOn(artifacts.map { ":$it:publishVertragPublicationToVertragRepository" })
            onlyIf("die Testkit-Einheit fährt") { runs(testPath) }
            outputs.upToDateWhen { false }
            into(directory)
            from(sourceRoot.resolve("gradle/vertragsverbraucher"))
            from(sourceRoot.resolve("gradle.properties"))
            from(sourceRoot.resolve("gradle/libs.versions.toml")) { into("gradle") }
            from(projectDir.resolve("verbraucher").resolve("src")) { into("src") }
            doLast {
                val properties = destinationDir.resolve("gradle.properties")
                val toolchains = Properties().apply { properties.inputStream().use(::load) }
                toolchains.setProperty("org.gradle.java.installations.paths", jdkPaths.get())
                properties.outputStream().use { toolchains.store(it, null) }
                val built = repositoryDirectory.get().asFile
                val metadata = sourceRoot.resolve("gradle/verification-metadata.xml").readText()
                val entries = artifacts.joinToString("\n") { artifact ->
                    val files = listOf("pom", "jar").joinToString("\n") { suffix ->
                        val file = built.resolve("io/github/pt9912/openiam/$artifact/$probeVersion/$artifact-$probeVersion.$suffix")
                        val sha256 = MessageDigest.getInstance("SHA-256").digest(file.readBytes())
                            .joinToString("") { "%02x".format(it) }
                        """         <artifact name="${file.name}"><sha256 value="$sha256"/></artifact>"""
                    }
                    """      <component group="$probeGroup" name="$artifact" version="$probeVersion">""" +
                        "\n$files\n      </component>"
                }
                destinationDir.resolve("gradle/verification-metadata.xml")
                    .writeText(metadata.replace("   </components>", "$entries\n   </components>"))
            }
        }
        val execute = tasks.register<GradleBuild>("vertragsverbraucherJdk$jdk") {
            dependsOn(preparation)
            onlyIf("die Testkit-Einheit fährt") { runs(testPath) }
            dir = directory.get().asFile
            buildName = "$kit-vertragsverbraucher-jdk$jdk"
            tasks = listOf("test")
            startParameter.isOffline = true
            startParameter.dependencyVerificationMode = DependencyVerificationMode.STRICT
            startParameter.projectProperties = mapOf(
                "openiamVertragJvm" to jdk.toString(),
                "openiamVertragTestkit" to kit,
                "openiamVertragVersion" to probeVersion,
                "openiamVertragRepository" to repositoryDirectory.get().asFile.absolutePath,
                "openiamVertragArtefakte" to artifacts.joinToString(","),
                "openiamVertragKotlin" to kotlinVersion,
                "kotlin.compiler.execution.strategy" to "in-process",
            )
        }
        pluginManager.withPlugin("openiam.library") {
            tasks.named<Test>(testName) {
                dependsOn(execute)
                doFirst { systemProperty("openiam.vertragsverbraucher.ergebnisse", evidence.get().asFile.absolutePath) }
            }
        }
    }
}
