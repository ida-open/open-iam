package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class LeseEinsTest {
    @Test
    void fall() throws Exception {
        Lesen.tun(System.getProperty("probe.leseEins", "nichts"));
    }
}
