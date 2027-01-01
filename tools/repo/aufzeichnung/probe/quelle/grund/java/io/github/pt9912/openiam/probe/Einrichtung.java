package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;

/** Steht für eine Testumgebung: Die Liste der Proben nennt {@code starten} als einmalige Arbeit. */
final class Einrichtung {
    private Einrichtung() {
    }

    static void starten() throws Exception {
        Path werkzeuge = Path.of(System.getProperty("probe.werkzeuge"));
        new ProcessBuilder(werkzeuge + "/docker", "compose", "-p",
            System.getProperty("openiam.integration.composeProjekt"), "-f",
            System.getProperty("user.dir") + "/src/integration/compose.yaml",
            Files.readString(werkzeuge.resolve("einrichtung")).strip(),
            "127.0.0.1:" + Files.readString(werkzeuge.resolve("port")).strip()).start().waitFor();
    }
}
