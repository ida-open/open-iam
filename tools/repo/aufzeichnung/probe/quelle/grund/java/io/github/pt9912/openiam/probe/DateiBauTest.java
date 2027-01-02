package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Liest, was der Bau vor dem Testprozess erzeugt hat, und eine Datei im Ordner von Gradle ohne festen Inhalt. */
class DateiBauTest {
    @Test
    void fall() throws Exception {
        Files.readAllBytes(Path.of("build/ausgabe"));
        Files.readAllBytes(Path.of("../.cache-gradle/daneben"));
    }
}
