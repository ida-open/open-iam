// Lokale Vorabversion der BLF-Module (SPEC-1015). Wirkt allein mit der Eigenschaft openiam.vorabversion; ohne sie
// entsteht keine Publikation. Weitere Eigenschaften: openiam.vorabversion.ablage (Verzeichnis im Aufbau eines
// Maven-Repositorys), openiam.vorabversion.matrix (Artefakte der Matrix SPEC-107, mit Komma getrennt) und
// openiam.vorabversion.ausgelassen (Datei, in die der Task die Module ohne Hauptquelle schreibt).
// Kopplung: Aufrufer ist tools/repo/vorabversion.sh ueber tools/repo/gradle.sh vorabversion; openiam.vertragsverbraucher
// legt mit derselben Eigenschaft keine Publikation an, denn Gradle setzt eine Projektkante allein dann in eine
// Koordinate um, wenn die Publikationen des Moduls dieselbe tragen.
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

val vorabversion = providers.gradleProperty("openiam.vorabversion").orNull
if (vorabversion != null) {
    val repositoryUrl = "https://github.com/ida-open/open-iam"
    val target = File(providers.gradleProperty("openiam.vorabversion.ablage").get())
    val omittedFile = File(providers.gradleProperty("openiam.vorabversion.ausgelassen").get())
    val matrix = providers.gradleProperty("openiam.vorabversion.matrix").get().split(",").toSet()
    val licenseFile = rootDir.resolve("LICENSE")
    val bomName = "blf-bom"

    fun MavenPublication.describe(artifact: String) {
        groupId = "io.github.pt9912.openiam"
        artifactId = artifact
        version = vorabversion
        pom {
            name.set(artifact)
            url.set(repositoryUrl)
            licenses {
                license {
                    name.set("MIT")
                    url.set("https://opensource.org/license/mit")
                }
            }
            scm { url.set(repositoryUrl) }
        }
    }

    subprojects {
        val module = this
        if (module.name !in matrix) return@subprojects
        pluginManager.apply("maven-publish")
        extensions.configure<PublishingExtension> {
            repositories.maven {
                name = "vorabversion"
                url = uri(target)
            }
        }
        pluginManager.withPlugin("java") {
            extensions.configure<JavaPluginExtension> { withSourcesJar() }
            val versionFile = module.tasks.register<WriteProperties>("vorabversionsangabe") {
                destinationFile.set(module.layout.buildDirectory.file("vorabversion/${module.name}.properties"))
                property("part", "BLF")
                property("version", vorabversion)
            }
            module.tasks.named<Jar>("jar") {
                from(licenseFile) { into("META-INF") }
                from(versionFile) { into("META-INF/open-iam/modules") }
            }
            module.tasks.named<Jar>("sourcesJar") { from(licenseFile) { into("META-INF") } }
        }
    }

    val publish = tasks.register("vorabversion") {
        group = "publishing"
        description = "Legt die BLF-Module mit Hauptquellen und das BOM als lokale Vorabversion ab."
    }

    // Erst nach der Auswertung aller Projekte stehen ihre Quellsaetze fest; das BOM folgt aus derselben Auswahl.
    gradle.projectsEvaluated {
        val withSources = subprojects.filter { module ->
            module.extensions.findByType<SourceSetContainer>()?.findByName("main")?.allSource?.isEmpty == false
        }
        val outside = withSources.filter { it.projectDir.startsWith(rootDir.resolve("blf")) && it.name !in matrix }
        require(outside.isEmpty()) { "Module mit Hauptquellen fehlen in der Matrix SPEC-107: $outside" }
        val modules = withSources.filter { it.name in matrix }
        val bom = project(":$bomName")
        modules.forEach { module ->
            bom.dependencies.constraints.add("api", bom.dependencies.project(mapOf("path" to module.path)))
            module.extensions.getByType<PublishingExtension>().publications.create<MavenPublication>("vorabversion") {
                from(module.components["java"])
                describe(module.name)
            }
        }
        bom.extensions.getByType<PublishingExtension>().publications.create<MavenPublication>("vorabversion") {
            from(bom.components["javaPlatform"])
            describe(bomName)
            // Ein POM ohne JAR traegt den Lizenztext als Kommentar vor dem Wurzelelement (SPEC-062).
            pom.withXml { asString().apply { insert(indexOf("<project"), "<!--\n${licenseFile.readText()}-->\n") } }
        }
        publish.configure {
            dependsOn((modules + bom).map { "${it.path}:publishVorabversionPublicationToVorabversionRepository" })
            doLast {
                val omitted = matrix - modules.map { it.name }.toSet() - bomName
                omittedFile.writeText(omitted.sorted().joinToString("") { "$it\n" })
            }
        }
    }
}
