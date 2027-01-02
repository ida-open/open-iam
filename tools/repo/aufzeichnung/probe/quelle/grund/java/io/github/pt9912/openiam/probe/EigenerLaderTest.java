package io.github.pt9912.openiam.probe;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Lädt eine Klasse im Paket der Projekte, die auf keinem Klassenpfad steht. */
class EigenerLaderTest {
    @Test
    void fall() throws Exception {
        URL ort = Path.of(System.getProperty("probe.lader")).toUri().toURL();
        try (URLClassLoader lader = new URLClassLoader(new URL[] {ort}, null)) {
            lader.loadClass("io.github.pt9912.openiam.probe.Ausserhalb").getMethod("wert").invoke(null);
        }
    }
}
