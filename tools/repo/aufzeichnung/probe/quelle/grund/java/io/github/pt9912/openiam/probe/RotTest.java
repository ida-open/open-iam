package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class RotTest {
    @Test
    void fall() throws Exception {
        if (new java.io.File(System.getProperty("probe.werkzeuge"), "rot").exists()) {
            throw new IllegalStateException("gewollt rot");
        }
    }
}
