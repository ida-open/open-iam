package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiKanalTest {
    @Test
    void fall() throws Exception {
        java.nio.file.Files.readString(java.nio.file.Path.of("dateien/kanal"));
    }
}
