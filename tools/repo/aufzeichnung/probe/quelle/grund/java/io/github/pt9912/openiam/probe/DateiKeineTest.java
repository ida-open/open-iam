package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiKeineTest {
    @Test
    void fall() throws Exception {
        java.nio.file.Path temporaer = java.nio.file.Files.createTempFile("probe", "");
        java.nio.file.Files.writeString(temporaer, "x");
        java.nio.file.Files.delete(temporaer);
        new java.util.jar.JarFile(System.getProperty("probe.cache")).close();
        // Was der Test selbst unter build/ schreibt, ist Ergebnis; ob über einen Strom oder einen Kanal.
        java.nio.file.Files.writeString(java.nio.file.Path.of("build/kanal"), "x");
        java.nio.file.Files.readAllBytes(java.nio.file.Path.of("build/kanal"));
        new java.io.FileOutputStream("build/strom").close();
        new java.io.FileInputStream("build/strom").close();
        // Liegt im Cache der Archive, dessen Pfad die Prüfsumme nennt, aber nicht auf dem Klassenpfad.
        java.nio.file.Files.readAllBytes(java.nio.file.Path.of("../.cache-gradle/caches/modules-2/files-2.1/daneben"));
    }
}
