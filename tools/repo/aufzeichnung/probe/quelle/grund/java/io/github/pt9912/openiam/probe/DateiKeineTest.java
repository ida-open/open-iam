package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiKeineTest {
    @Test
    void fall() throws Exception {
        java.nio.file.Path temporaer = java.nio.file.Files.createTempFile("probe", "");
        java.nio.file.Files.writeString(temporaer, "x");
        java.nio.file.Files.delete(temporaer);
        new java.util.jar.JarFile(System.getProperty("probe.cache")).close();
        java.nio.file.Files.readAllBytes(java.nio.file.Path.of("build/ausgabe"));
        // Liegt im Cache der Archive, aber nicht auf dem Klassenpfad.
        java.nio.file.Files.readAllBytes(java.nio.file.Path.of("../.cache-gradle/daneben"));
    }
}
