package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

/** Eine weitere JVM lädt aus einem fremden Archiv und liest Umgebung und Dateien, die diese nicht liest. */
class KindUmfeldTest {
    @Test
    void fall() throws Exception {
        Kind.starten("umfeld", 0);
    }
}
