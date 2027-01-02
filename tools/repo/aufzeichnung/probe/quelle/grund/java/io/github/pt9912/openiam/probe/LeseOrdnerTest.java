package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** JUnit räumt den Ordner nach dem Fall auf und listet ihn dafür, samt einer Datei, die ein Programm anlegte. */
class LeseOrdnerTest {
    @Test
    void fall(@TempDir Path ordner) throws Exception {
        Path innen = Files.createDirectory(ordner.resolve("innen"));
        new ProcessBuilder("touch", innen + "/datei").start().waitFor();
    }
}
