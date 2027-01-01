package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class KindTest {
    @Test
    void fall() throws Exception {
        new ProcessBuilder(System.getProperty("java.home") + "/bin/java", "-cp",
            System.getProperty("java.class.path"), "io.github.pt9912.openiam.probe.Kind").start();
    }
}
