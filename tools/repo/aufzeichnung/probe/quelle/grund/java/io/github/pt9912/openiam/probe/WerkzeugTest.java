package io.github.pt9912.openiam.probe;

import org.junit.jupiter.api.Test;

class WerkzeugTest {
    @Test
    void fall() throws Exception {
        for (String programm : new String[] {"docker", "keytool"}) {
            Process p = new ProcessBuilder(System.getProperty("probe.werkzeuge") + "/" + programm, "a", "b").start();
            String aus = new String(p.getInputStream().readAllBytes());
            if (p.waitFor() != 0 || !aus.equals(programm + " a b\n")) {
                throw new IllegalStateException(aus);
            }
        }
    }
}
