package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Listet das Paket der Probeklassen in ihrem Klassenverzeichnis auf. */
class ListeKlassenTest {
    @Test
    void fall() throws Exception {
        Path ort = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        Files.list(ort.resolve(getClass().getPackageName().replace('.', '/'))).close();
    }
}
