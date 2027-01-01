package kotlin.gestellt;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Steht für Kotlin oder das JDK, das eine Datei in einer statischen Initialisierung liest. */
public final class Merker {
    private static final String WERT;

    static {
        try {
            WERT = Files.readString(Path.of(System.getProperty("probe.merker")));
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Merker() {
    }

    public static String wert() {
        return WERT;
    }
}
