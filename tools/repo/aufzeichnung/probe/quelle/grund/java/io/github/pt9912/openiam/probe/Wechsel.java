package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;

/** Arbeit mit Werten, die erst der Lauf vergibt: Ordner, Projektname, Nummer, Geheimnis und Kennung eines Containers. */
final class Wechsel {
    private Wechsel() {
    }

    static void starten() throws Exception {
        Path lauf = Path.of(System.getProperty("probe.lauf"));
        String projekt = System.getProperty("probe.projekt");
        System.setProperty("probe.innen", lauf + "/innen");
        Files.readString(lauf.resolve("datei"));
        Files.readString(lauf.resolve("cid"));
        System.getenv("PROBE_GEHEIM");
        new ProcessBuilder(System.getProperty("probe.werkzeuge") + "/docker", "run", "--label", "probe=" + projekt,
            "--cidfile", lauf + "/cid", "-v", System.getProperty("probe.innen") + ":/x",
            "-p", projekt + "-iam-" + System.getProperty("probe.nummer") + "-g2").start().waitFor();
        Kind.starten("wechsel", 0);
    }
}
