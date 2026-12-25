// Task auftragsmessung fuer tools/repo/auftragsmessung.sh: startet AuftragsdurchsatzMessung aus dem Quellsatz durchstich
// der Referenzanwendung. Der Build der Artefakte kennt den Task nicht. Das Skript gilt auch im
// eingebundenen Build build-logic; der fuehrt die Referenzanwendung nicht.
if (gradle.parent == null) gradle.projectsEvaluated {
    val anwendung = rootProject.project(":referenzanwendung")
    val durchstich = anwendung.extensions.getByType(SourceSetContainer::class.java).getByName("durchstich")
    anwendung.tasks.register("auftragsmessung", JavaExec::class.java) {
        classpath = durchstich.runtimeClasspath
        mainClass.set("io.github.pt9912.openiam.referenzanwendung.AuftragsdurchsatzMessung")
        environment("OPENIAM_DURCHSTICH_JDBC_URL", System.getenv("OPENIAM_DURCHSTICH_JDBC_URL"))
        systemProperty("openiam.durchstich.jdbcUrl", System.getenv("OPENIAM_DURCHSTICH_JDBC_URL"))
    }
}
