plugins {
  id("org.jetbrains.kotlin.jvm")
  id("com.google.devtools.ksp")
  application
}
repositories { mavenCentral() }
val mn = providers.gradleProperty("micronaut").get()
val kotlinVersion = providers.gradleProperty("kotlin").get()
dependencies {
  implementation("org.jetbrains.kotlin:kotlin-stdlib") { version { strictly(kotlinVersion) } }
  ksp("io.micronaut:micronaut-inject-kotlin:$mn")
  implementation("io.micronaut:micronaut-inject:$mn")
  implementation("io.micronaut:micronaut-runtime:$mn")
  implementation("io.micronaut:micronaut-http-server-netty:$mn")
  implementation("io.micronaut:micronaut-jackson-databind:$mn")
  runtimeOnly("org.slf4j:slf4j-simple:2.0.17")
}
application { mainClass = "probe.AppKt" }
