package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class DateiScannerTest {
    @Test
    void fall() throws Exception {
        new java.util.Scanner(new java.io.File("dateien/scanner")).close();
    }
}
