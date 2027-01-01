package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class UmgebungTest {
    @Test
    void fall() throws Exception {
        System.getenv("PROBE_GELESEN");
    }
}
