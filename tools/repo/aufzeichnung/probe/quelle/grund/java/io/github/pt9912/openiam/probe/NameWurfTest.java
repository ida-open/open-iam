package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class NameWurfTest {
    @Test
    void fall() throws Exception {
        try {
            Benannt.aufbau(true);
        } catch (IllegalStateException e) {
            Werk.zwei();
        }
    }
}
