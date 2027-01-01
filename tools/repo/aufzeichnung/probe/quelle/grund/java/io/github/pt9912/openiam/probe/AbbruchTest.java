package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class AbbruchTest {
    @Test
    void fall() throws Exception {
        try {
            Werk.wirft();
        } catch (IllegalStateException e) {
            return;
        }
    }
}
