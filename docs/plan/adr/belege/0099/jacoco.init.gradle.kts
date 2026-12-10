allprojects {
    plugins.withId("java") {
        apply(plugin = "jacoco")
        tasks.withType<Test>().matching { it.name == "test" }.configureEach { finalizedBy("jacocoTestReport") }
        tasks.withType<JacocoReport>().configureEach {
            reports { xml.required.set(true); html.required.set(false); csv.required.set(false) }
        }
    }
}
