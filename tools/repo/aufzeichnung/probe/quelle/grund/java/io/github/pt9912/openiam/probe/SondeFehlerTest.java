package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class SondeFehlerTest {
    @Test
    void fall() throws Exception {
        // Ein Name mit einem Zeichen, das kein Pfad haben darf: java.io.File nimmt ihn, java.nio.file.Path nicht.
        new java.io.File("dateien/./\0x").list();
    }
}
