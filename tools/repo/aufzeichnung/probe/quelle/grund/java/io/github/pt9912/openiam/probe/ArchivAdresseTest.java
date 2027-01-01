package io.github.pt9912.openiam.probe;

import java.net.URI;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Liest einen Eintrag eines fremden Archivs über seine Adresse. */
class ArchivAdresseTest {
    @Test
    void fall() throws Exception {
        URI archiv = Path.of(System.getProperty("probe.cache")).toUri();
        URI.create("jar:" + archiv + "!/fremd/text").toURL().openStream().close();
    }
}
