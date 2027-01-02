package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiStromTest {
    @Test
    void fall() throws Exception {
        new java.io.FileInputStream("dateien/strom").close();
    }
}
