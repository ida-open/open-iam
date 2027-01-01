package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiRafTest {
    @Test
    void fall() throws Exception {
        new java.io.RandomAccessFile("dateien/raf", "r").close();
    }
}
