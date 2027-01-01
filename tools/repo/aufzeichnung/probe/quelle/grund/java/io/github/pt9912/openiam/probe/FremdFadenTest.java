package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class FremdFadenTest {
    @Test
    void fall() throws Exception {
        // Der Testfaden ruft die Methode zuerst; der alte Faden ruft sie danach.
        Werk.spaet();
        Langlebig.abwarten();
    }
}
