package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class RessourceTest {
    @Test
    void fall() throws Exception {
        getClass().getResource("/daten.txt").openStream().close();
    }
}
