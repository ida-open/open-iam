package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class EinrichtungTest {
    @Test
    void fall() throws Exception {
        Einrichtung.starten();
        Werk.zwei();
    }
}
