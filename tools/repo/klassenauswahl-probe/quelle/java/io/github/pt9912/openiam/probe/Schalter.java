package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;

/** Ein Zustand, den die Aufzeichnung nicht sieht: ob es eine Datei gibt. */
final class Schalter {
    private Schalter() {
    }

    static void pruefen(String klasse) {
        if (Files.exists(Path.of(System.getProperty("probe.schalter"), klasse))) {
            throw new IllegalStateException("Schalter gesetzt");
        }
    }
}
