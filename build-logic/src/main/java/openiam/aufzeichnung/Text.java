package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collection;
import java.util.HexFormat;

/** Prüfsummen und Zeilen der Ablage: UTF-8, Felder durch Tabulator getrennt, je Zeile ein Zeilenende. */
final class Text {
    private Text() {
    }

    static String summe(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static String summe(String text) {
        return summe(text.getBytes(StandardCharsets.UTF_8));
    }

    static String einzeilig(String text) {
        return text.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    static void schreiben(Path datei, Collection<String> zeilen) throws IOException {
        StringBuilder text = new StringBuilder();
        zeilen.forEach(z -> text.append(z).append('\n'));
        Files.write(datei, text.toString().getBytes(StandardCharsets.UTF_8));
    }
}
