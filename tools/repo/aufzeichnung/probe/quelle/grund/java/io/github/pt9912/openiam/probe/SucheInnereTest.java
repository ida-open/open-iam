package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class SucheInnereTest {
    @Test
    void fall() throws Exception {
        SucheAussen.class.getDeclaredClasses()[0].getDeclaredFields();
    }
}
