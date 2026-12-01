plugins {
    id("openiam.library")
}

// implementation(project(":blf-persistence-postgresql"))
dependencies {
    api(project(":blf-api"))   // Port-Modul
    api(
        project(":blf-model")
    )
    /* Kommentar */ implementation(project(":blf-rules"))
}
