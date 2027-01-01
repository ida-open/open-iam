package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class LazyZweiTest {
    @Test
    void fall() throws Exception {
        LazyObjekt.INSTANCE.getWert();
        MitCompanion.Companion.getWert();
        LazyDateiKt.getDateiWert();
        Farbe.valueOf("ROT");
        java.util.EnumSet.allOf(Farbe.class);
    }
}
