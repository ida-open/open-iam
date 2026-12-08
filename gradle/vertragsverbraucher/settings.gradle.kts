pluginManagement {
    val kotlinVersion = providers.gradleProperty("openiamVertragKotlin").get()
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
            forRepository {
                maven(providers.gradleProperty("openiamVertragRepository").get()) {
                    metadataSources {
                        mavenPom()
                        ignoreGradleMetadataRedirection()
                    }
                }
            }
            filter { includeGroup("io.github.pt9912.openiam") }
        }
        mavenCentral()
    }
}

rootProject.name = "eigener-adapter"
