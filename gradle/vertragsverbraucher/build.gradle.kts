import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.verification.DependencyVerificationMode

plugins {
    id("org.jetbrains.kotlin.jvm")
}

val testkit = providers.gradleProperty("openiamVertragTestkit").get()
val versionOfTestkit = providers.gradleProperty("openiamVertragVersion").get()
val javaVersion = providers.gradleProperty("openiamVertragJvm").get().toInt()
val artifactGroup = "io.github.pt9912.openiam"
val artifactNames = providers.gradleProperty("openiamVertragArtefakte").get().split(",").toSet()
val pinnedJavaHomes = providers.gradleProperty("org.gradle.java.installations.paths").get()
    .split(",").map { File(it).canonicalFile }.toSet()

kotlin {
    jvmToolchain(javaVersion)
}

dependencies {
    testImplementation("$artifactGroup:$testkit:$versionOfTestkit")
    if (testkit == "open-iam-testing") {
        testImplementation("$artifactGroup:blf-testing:$versionOfTestkit")
    }
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    val result = layout.projectDirectory.file("ergebnisse").asFile
    systemProperty("openiam.vertragsverbraucher.ergebnisse", result.absolutePath)
    systemProperty("openiam.vertragsverbraucher.jdk", javaVersion)
    outputs.upToDateWhen { false }
    doFirst {
        result.delete()
        val javaHome = javaLauncher.get().metadata.installationPath.asFile.canonicalFile
        check(javaHome in pinnedJavaHomes) { "Die Verbraucher-JDK steht außerhalb der gepinnten Pfade: $javaHome" }
        systemProperty("openiam.vertragsverbraucher.javaHome", javaHome.path)
        check(gradle.startParameter.isOffline)
        check(gradle.startParameter.dependencyVerificationMode == DependencyVerificationMode.STRICT)
        val artifacts = configurations.testRuntimeClasspath.get().incoming.artifacts.artifacts
        val fromRepository = artifacts.map { artifact ->
            val owner = artifact.id.componentIdentifier
            check(owner is ModuleComponentIdentifier && artifact.file.extension == "jar") {
                "Der Verbraucher lädt ein Klassenverzeichnis oder eine Projektabhängigkeit: $artifact"
            }
            owner
        }.filter { it.group == artifactGroup }
        check(fromRepository.all { it.version == versionOfTestkit })
        check(fromRepository.map { it.module }.toSet() == artifactNames) { fromRepository }
    }
}
