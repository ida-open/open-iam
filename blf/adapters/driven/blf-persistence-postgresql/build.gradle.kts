plugins {
    id("openiam.library")
    id("openiam.integration")
}

dependencies {
    api(project(":blf-api"))
    implementation(project(":blf-model"))
    implementation(libs.snakeyaml.engine)
    runtimeOnly(libs.postgresql)
    integrationImplementation(project(":blf-testing"))
}

sourceSets.named("integration") {
    compileClasspath += sourceSets.test.get().output
    runtimeClasspath += sourceSets.test.get().output
}

tasks.register<JavaExec>("ddlAbleitung") {
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("io.github.pt9912.openiam.blf.persistence.postgresql.DdlFixtureQuellen")
    val ausgabe = providers.gradleProperty("openiam.ddl.ausgabe")
    doFirst { args(ausgabe.get()) }
}
