package io.github.pt9912.openiam.probe;

import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;

/** Öffnet ein Archiv des Klassenpfads selbst. */
class ArchivSelbstTest {
    @Test
    void fall() throws Exception {
        new ZipFile(System.getProperty("probe.cache")).close();
    }
}
