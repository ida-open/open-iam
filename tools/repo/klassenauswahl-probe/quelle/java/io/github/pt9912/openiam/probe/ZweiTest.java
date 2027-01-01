package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class ZweiTest {
    @Test
    void fall() throws Exception {
        Schalter.pruefen("ZweiTest");
        if (Hilfe.zwei() == 0) {
            throw new IllegalStateException();
        }
    }
}
