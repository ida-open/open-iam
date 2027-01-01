package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DienstTest {
    @Test
    void fall() throws Exception {
        java.util.ServiceLoader.load(Dienst.class).iterator().next().name();
    }
}
