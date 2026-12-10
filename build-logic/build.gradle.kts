plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.kotlin.gradle.plugin)
    // Messung und Auswertung der Abdeckung (ADR-0099): openiam.abdeckung.Abdeckung und openiam.stempel.
    implementation(libs.jacoco.core)
}
