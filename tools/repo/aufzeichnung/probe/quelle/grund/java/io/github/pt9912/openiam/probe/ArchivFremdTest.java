package io.github.pt9912.openiam.probe;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Lädt eine fremde Klasse aus einem Archiv außerhalb des Klassenpfads. */
class ArchivFremdTest {
    @Test
    void fall() throws Exception {
        URL ort = Path.of(System.getProperty("probe.aussen"), "selbst-1.0.jar").toUri().toURL();
        try (URLClassLoader lader = new URLClassLoader(new URL[] {ort}, null)) {
            lader.loadClass("fremd.Leser");
        }
    }
}
