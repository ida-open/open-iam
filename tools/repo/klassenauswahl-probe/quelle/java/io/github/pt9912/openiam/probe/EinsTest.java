package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class EinsTest {
    @Test
    void fall() throws Exception {
        Schalter.pruefen("EinsTest");
        if (Hilfe.eins() == 0) {
            throw new IllegalStateException();
        }
    }
}
