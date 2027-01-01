plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.kotlin.gradle.plugin)
    // Messung und Auswertung der Abdeckung (ADR-0099): openiam.abdeckung.Abdeckung und openiam.stempel.
    implementation(libs.jacoco.core)
    // Aufzeichnung des Eingangs je Testklasse: openiam.aufzeichnung und ihr Listener.
    implementation(libs.asm)
    implementation(libs.asm.commons)
    compileOnly(platform(libs.junit.bom))
    compileOnly(libs.junit.platform.launcher)
}
