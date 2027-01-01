package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

/** Ruft die Hilfe selbst, bevor die Initialisierung von {@link Gemerkt} sie ruft. */
class GemerktEinsTest {
    @Test
    void fall() throws Exception {
        GemerktHilfe.rechnen();
        Gemerkt.wert();
    }
}
