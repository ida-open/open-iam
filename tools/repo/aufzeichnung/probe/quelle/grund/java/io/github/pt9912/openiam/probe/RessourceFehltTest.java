package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class RessourceFehltTest {
    @Test
    void fall() throws Exception {
        if (RessourceFehltTest.class.getResource("/probe/spaeter.txt") != null) {
            Werk.eins();
        }
    }
}
