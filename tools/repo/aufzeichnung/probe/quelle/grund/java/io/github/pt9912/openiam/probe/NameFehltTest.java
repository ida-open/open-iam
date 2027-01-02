package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class NameFehltTest {
    @Test
    void fall() throws Exception {
        try {
            Class.forName("io.github.pt9912.openiam.probe.Spaeter");
        } catch (ClassNotFoundException e) {
            return;
        }
    }
}
