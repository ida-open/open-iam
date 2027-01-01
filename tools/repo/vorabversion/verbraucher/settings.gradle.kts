// Verbraucher mit Gradle ausserhalb des Checkouts: io.github.pt9912.openiam kommt allein aus der Ablage.
// Kopplung: tools/repo/vorabversion-probe.sh kopiert dieses Verzeichnis und nennt die Eigenschaften.
pluginManagement {
    val kotlinVersion = providers.gradleProperty("kotlinVersion").get()
    resolutionStrategy.eachPlugin {
        if (requested.id.id == "org.jetbrains.kotlin.jvm") {
            useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
        }
    }
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        exclusiveContent {
            forRepository { maven(uri(providers.gradleProperty("ablage").get())) }
            filter { includeGroup("io.github.pt9912.openiam") }
        }
        exclusiveContent {
            forRepository { maven(uri(rootDir.resolve("ordnung"))) }
            filter { includeGroup("probe.ordnung") }
        }
        mavenCentral()
    }
}

rootProject.name = "vorabversion-verbraucher"
include("anwendung", "alle", "testkit")
