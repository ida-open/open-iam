allprojects {
    plugins.withId("java") {
        apply(plugin = "jacoco")
        val sets = extensions.getByType<SourceSetContainer>()
        tasks.register<JacocoReport>("jacocoAggregated") {
            executionData(fileTree("<scratchpad>/cov/exec") { include("*.exec") })
            sourceDirectories.from(sets.getByName("main").allSource.srcDirs)
            classDirectories.from(sets.getByName("main").output)
            reports {
                xml.required.set(true); html.required.set(false); csv.required.set(false)
                xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/aggregated/report.xml"))
            }
        }
    }
}
