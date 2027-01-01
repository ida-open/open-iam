package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** JUnit räumt den Ordner nach dem Fall auf und listet ihn dafür. */
class LeseOrdnerTest {
    @Test
    void fall(@TempDir Path ordner) throws Exception {
        Files.createDirectory(ordner.resolve("innen"));
    }
}
