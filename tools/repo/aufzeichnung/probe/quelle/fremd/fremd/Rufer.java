package fremd;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Steht für eine fremde Bibliothek, die ein Programm einmal je JVM startet und seine Ausgabe behält. */
public final class Rufer {
    private static String ausgabe;

    private Rufer() {
    }

    public static synchronized String ausgabe() throws IOException {
        if (ausgabe == null) {
            Process prozess = new ProcessBuilder(System.getProperty("probe.rufer").split(" ")).start();
            ausgabe = new String(prozess.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
        return ausgabe;
    }
}
