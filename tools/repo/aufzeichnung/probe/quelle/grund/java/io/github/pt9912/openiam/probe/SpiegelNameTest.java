package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class SpiegelNameTest {
    @Test
    void fall() throws Exception {
        Class.forName("io.github.pt9912.openiam.probe.Gespiegelt").getDeclaredFields();
    }
}
