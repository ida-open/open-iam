package fremd;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Steht für eine fremde Bibliothek, die eine Datei einmal je JVM liest und ihren Inhalt behält. */
public final class Merker {
    private static final String WERT = lesen();

    private Merker() {
    }

    public static String wert() {
        return WERT;
    }

    private static String lesen() {
        try {
            return Files.readString(Path.of(System.getProperty("probe.merker")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
