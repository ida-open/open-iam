package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class InnenTest {
    @Nested
    class Innen {
        @Test
        void fall() {
            Schalter.pruefen("InnenTest");
        }
    }

    static class EigeneTest {
        @Test
        void fall() {
            Schalter.pruefen("EigeneTest");
        }
    }
}
