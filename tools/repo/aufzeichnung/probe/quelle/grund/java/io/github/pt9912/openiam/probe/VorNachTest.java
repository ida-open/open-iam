package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class VorNachTest {
    @BeforeAll
    static void vor() {
        Werk.vorAlle();
    }

    @AfterAll
    static void nach() {
        Werk.nachAlle();
    }

    @Nested
    class Innen {
        @Test
        void fall() {
            Werk.innen();
        }
    }
}
