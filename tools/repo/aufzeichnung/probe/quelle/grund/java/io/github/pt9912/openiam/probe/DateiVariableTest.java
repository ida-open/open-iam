package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiVariableTest {
    @Test
    void fall() throws Exception {
        java.nio.file.Files.readAllBytes(java.nio.file.Path.of(System.getenv("PROBE_DATEI")));
    }
}
