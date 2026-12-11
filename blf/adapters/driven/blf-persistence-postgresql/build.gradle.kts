plugins {
    id("openiam.library")
}

dependencies {
    api(project(":blf-api"))
    implementation(project(":blf-model"))
    implementation(libs.snakeyaml.engine)
    runtimeOnly(libs.postgresql)
}

sourceSets.test { resources.srcDir("src/integration/fixtures") }

tasks.register<JavaExec>("ddlAbleitung") {
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("io.github.pt9912.openiam.blf.persistence.postgresql.DdlFixtureQuellen")
    val ausgabe = providers.gradleProperty("openiam.ddl.ausgabe")
    doFirst { args(ausgabe.get()) }
}
