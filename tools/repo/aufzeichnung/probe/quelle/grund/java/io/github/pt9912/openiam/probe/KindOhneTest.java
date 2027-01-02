package io.github.pt9912.openiam.probe;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Entfernt die Trefferdatei der zuletzt gestarteten JVM, so wie ein Lauf sie verlieren kann. */
class KindOhneTest {
    @Test
    void fall() throws Exception {
        Kind.starten("regulaer", 0);
        try (Stream<Path> alle = Files.walk(Path.of(System.getProperty("probe.ablage")))) {
            Path letzte = alle.filter(p -> p.toString().endsWith(".treffer"))
                .max(Comparator.comparing(p -> p.toFile().lastModified())).orElse(null);
            if (letzte != null) {
                Files.delete(letzte);
            }
        }
    }
}
