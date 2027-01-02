package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Prüfsummen von Werten, die ein Geheimnis sein können, mit einem Schlüssel je Ablage der Einträge. Der Schlüssel liegt
 * als {@code .schluessel} darin, lesbar allein für den Besitzer; keine Ausgabe nennt ihn.
 */
final class Geheimnis {
    private static final int LAENGE = 32;
    private static final String PROJEKT = "io/github/pt9912/openiam/";
    private final Mac pruefung;

    private Geheimnis(Mac pruefung) {
        this.pruefung = pruefung;
    }

    static Geheimnis lesen(Path eintraege) throws IOException {
        Path datei = eintraege.resolve(".schluessel");
        if (!Files.exists(datei, LinkOption.NOFOLLOW_LINKS)) {
            Files.createDirectories(eintraege, PosixFilePermissions.asFileAttribute(
                PosixFilePermissions.fromString("rwx------")));
            byte[] neu = new byte[LAENGE];
            new SecureRandom().nextBytes(neu);
            Path entwurf = Files.createTempFile(eintraege, ".schluessel-", "");
            try {
                Files.writeString(entwurf, HexFormat.of().formatHex(neu));
                // Ein Verweis entsteht ganz oder gar nicht, auch wenn zwei Läufe zugleich beginnen.
                Files.createLink(datei, entwurf);
            } catch (FileAlreadyExistsException e) {
                // Der andere Lauf war schneller; sein Schlüssel gilt.
            } finally {
                Files.delete(entwurf);
            }
        }
        if (!Files.isRegularFile(datei, LinkOption.NOFOLLOW_LINKS)
            || !PosixFilePermissions.toString(Files.getPosixFilePermissions(datei)).endsWith("------")) {
            throw new Befund(".schluessel der Einträge ist keine Datei, die allein ihr Besitzer liest");
        }
        try {
            byte[] schluessel = HexFormat.of().parseHex(Files.readString(datei).strip());
            if (schluessel.length != LAENGE) {
                throw new Befund(".schluessel der Einträge hat nicht die erwartete Länge");
            }
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(schluessel, "HmacSHA256"));
            return new Geheimnis(mac);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new Befund(".schluessel der Einträge ist nicht lesbar");
        }
    }

    /** {@code -} ohne Wert. */
    String summe(String wert) {
        return wert == null ? "-" : summe(wert.getBytes(StandardCharsets.UTF_8));
    }

    private synchronized String summe(byte[] wert) {
        return HexFormat.of().formatHex(pruefung.doFinal(wert));
    }

    /** Sortiert und in einer Zeile, wie die Sonde Namen und Einträge zusammenfasst. */
    private String liste(Stream<String> angaben) {
        return summe(Text.einzeilig(String.join("\n", angaben.sorted().toList())));
    }

    /** Der Inhalt einer Datei, die Namen eines Verzeichnisses, oder {@code -}, wenn beides nicht lesbar ist. */
    String inhalt(Path pfad) {
        return inhalt(pfad, UnaryOperator.identity());
    }

    /** {@code zaehlt} macht aus dem Text einer Datei, je Byte ein Zeichen, was davon zählt. */
    String inhalt(Path pfad, UnaryOperator<String> zaehlt) {
        try {
            if (Files.isDirectory(pfad)) {
                try (Stream<Path> namen = Files.list(pfad)) {
                    return liste(namen.map(p -> p.getFileName().toString()));
                }
            }
            return Files.isRegularFile(pfad) ? summe(zaehlt.apply(new String(Files.readAllBytes(pfad),
                StandardCharsets.ISO_8859_1)).getBytes(StandardCharsets.ISO_8859_1)) : "-";
        } catch (IOException e) {
            return "-";
        }
    }

    /**
     * Was eine Frage nach dem Pfad erfährt, gebildet wie in der Sonde: {@code Ort} den wirklichen Pfad, sonst ob es ihn
     * gibt, was er ist und wohin er verweist, bei {@code Größe} auch wie groß. {@code genannt} ersetzt die Werte, die je
     * Lauf oder Arbeitsbaum anders sind.
     */
    String antwort(String art, Path pfad, UnaryOperator<String> genannt) {
        String antwort;
        try {
            if (art.equals("Ort")) {
                antwort = pfad.toRealPath().toString();
            } else {
                antwort = (Files.isSymbolicLink(pfad) ? "Verweis auf " + Files.readSymbolicLink(pfad) + "\n" : "")
                    + (Files.isDirectory(pfad) ? "Verzeichnis" : !Files.exists(pfad) ? "fehlt"
                        : (Files.isExecutable(pfad) ? "ausführbare Datei" : "Datei")
                            + (art.equals("Größe") ? " " + Files.size(pfad) : ""));
            }
        } catch (IOException e) {
            antwort = "fehlt";
        }
        return summe(Text.einzeilig(genannt.apply(antwort)));
    }

    /** Die Einträge eines Archivs ohne Zeiten und Reihenfolge, oder jede Datei eines Verzeichnisses mit Klassen. */
    String archiv(Path ort) {
        return archiv(ort, false);
    }

    /** {@code ohneKlassen} lässt die Klassen der Projekte weg; sie zählen je Methode. */
    String archiv(Path ort, boolean ohneKlassen) {
        if (Files.isRegularFile(ort)) {
            try (ZipFile archiv = new ZipFile(ort.toFile())) {
                List<String> eintraege = new ArrayList<>();
                for (ZipEntry eintrag : Collections.list(archiv.entries())) {
                    if (ohneKlassen && eintrag.getName().startsWith(PROJEKT) && eintrag.getName().endsWith(".class")) {
                        continue;
                    }
                    eintraege.add(eintrag.getName() + "\t" + summe(archiv.getInputStream(eintrag).readAllBytes()));
                }
                return liste(eintraege.stream());
            } catch (IOException e) {
                return inhalt(ort);
            }
        }
        if (!Files.isDirectory(ort)) {
            return "-";
        }
        try (Stream<Path> alle = Files.walk(ort)) {
            StringBuilder text = new StringBuilder();
            for (Path datei : alle.filter(Files::isRegularFile).sorted().toList()) {
                text.append(ort.relativize(datei)).append(' ').append(summe(Files.readAllBytes(datei))).append('\n');
            }
            return summe(text.toString());
        } catch (IOException e) {
            return "-";
        }
    }
}
