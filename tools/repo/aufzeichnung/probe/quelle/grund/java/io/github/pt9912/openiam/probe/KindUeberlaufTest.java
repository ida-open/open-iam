package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class KindUeberlaufTest {
    @Test
    void fall() throws Exception {
        Kind.starten("ueberlauf", 0);
    }
}
