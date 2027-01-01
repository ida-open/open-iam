package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class FadenTest {
    @Test
    void fall() throws Exception {
        Thread faden = new Thread(Werk::imFaden);
        faden.start();
        faden.join();
    }
}
