package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiListeTest {
    @Test
    void fall() throws Exception {
        new java.io.File("dateien/liste").list();
    }
}
