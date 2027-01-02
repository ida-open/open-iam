package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiStromlisteTest {
    @Test
    void fall() throws Exception {
        java.nio.file.Files.list(java.nio.file.Path.of("dateien/stromliste")).close();
    }
}
