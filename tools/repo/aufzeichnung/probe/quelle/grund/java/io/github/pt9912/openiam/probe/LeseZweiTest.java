package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class LeseZweiTest {
    @Test
    void fall() throws Exception {
        Lesen.tun(System.getProperty("probe.leseZwei", "nichts"));
    }
}
