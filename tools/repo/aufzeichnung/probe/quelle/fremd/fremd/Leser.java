package fremd;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Steht für eine fremde Bibliothek, die selbst eine Datei öffnet. */
public final class Leser {
    private Leser() {
    }

    public static void lesen(String pfad) throws IOException {
        Files.newBufferedReader(Path.of(pfad)).close();
    }

    public static void felder(String klasse, ClassLoader lader) throws ClassNotFoundException {
        Class.forName(klasse, false, lader).getDeclaredFields();
    }
}
