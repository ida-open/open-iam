pluginManagement {
  val kotlinVersion = settings.providers.gradleProperty("kotlin").get()
  val kspVersion = settings.providers.gradleProperty("ksp").get()
  repositories { gradlePluginPortal(); mavenCentral() }
  resolutionStrategy {
    eachPlugin {
      if (requested.id.id == "org.jetbrains.kotlin.jvm") useVersion(kotlinVersion)
      if (requested.id.id == "com.google.devtools.ksp") useModule("com.google.devtools.ksp:symbol-processing-gradle-plugin:$kspVersion")
    }
  }
}
rootProject.name = "probe"
