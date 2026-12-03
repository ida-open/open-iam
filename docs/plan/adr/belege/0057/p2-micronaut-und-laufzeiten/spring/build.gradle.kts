plugins {
  id("org.jetbrains.kotlin.jvm")
  application
}
repositories { mavenCentral() }
val boot = providers.gradleProperty("spring").get()
val kotlinVersion = providers.gradleProperty("kotlin").get()
dependencies {
  implementation("org.jetbrains.kotlin:kotlin-stdlib") { version { strictly(kotlinVersion) } }
  implementation(platform("org.springframework.boot:spring-boot-dependencies:$boot"))
  implementation("org.springframework.boot:spring-boot-starter")
}
application { mainClass = "probe.AppKt" }
