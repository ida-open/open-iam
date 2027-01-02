package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Die Ablage der Einträge eines Ziels, {@code <ablage>/<ziel>/<Testklasse>/}, außerhalb des Arbeitsbaums und je Rechner
 * und Benutzer. Alle Arbeitsbäume teilen sie: Der Dateiname nennt den Eingang, deshalb verdrängt kein Stand den eines
 * anderen. Wer sie öffnet, hält bis zum Schließen die Sperre des Ziels.
 */
final class Eintraege implements AutoCloseable {
    /**
     * Je Testklasse und Zustand; der älteste fällt weg. Daneben bleibt der jüngste eines Laufs mit allen Testklassen:
     * Allein er zeigt, was eine Testklasse nur nach ihren Vorgängerinnen ausführt.
     */
    static final int JE_KLASSE = 8;
    /** Feld der Startzeit in {@code /proc/<pid>/stat}, gezählt nach dem Namen des Programms. */
    private static final int STARTZEIT = 19;

    private final String ziel;
    private final Path ort;
    /** Je übersetztem Stand eine gepackte Datei, neben den Einträgen des Ziels. */
    private final Path staende;
    private final Map<String, Stand> gelesen = new TreeMap<>();
    private final FileChannel kanal;
    private final FileLock sperre;
    /** Testklasse, dann ihre lesbaren Einträge, die neuesten zuerst. */
    final Map<String, List<Eintrag>> jeKlasse = new TreeMap<>();
    /** Testklasse, dann warum einer ihrer Einträge nicht gilt. */
    final Map<String, String> beschaedigt = new TreeMap<>();

    private Eintraege(String ziel, Path ort, FileChannel kanal, FileLock sperre) {
        this.ziel = ziel;
        this.ort = ort;
        this.staende = ort.resolveSibling(ort.getFileName() + ".staende");
        this.kanal = kanal;
        this.sperre = sperre;
    }

    static Eintraege oeffnen(Path ablage, String ziel) throws IOException {
        if (!ziel.matches("[A-Za-z0-9][A-Za-z0-9._-]*")) {
            throw new Befund("Ziel '" + ziel + "' ist kein Name");
        }
        Path ort = ablage.resolve(ziel);
        Files.createDirectories(ort, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
        if (!Files.isDirectory(ort, LinkOption.NOFOLLOW_LINKS)) {
            throw new Befund("die Ablage von " + ziel + " ist kein Verzeichnis");
        }
        FileChannel kanal = FileChannel.open(ablage.resolve(ziel + ".sperre"), StandardOpenOption.CREATE,
            StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
        Eintraege eintraege = new Eintraege(ziel, ort, kanal, kanal.lock());
        eintraege.lesen();
        return eintraege;
    }

    private void lesen() throws IOException {
        for (Path ordner : liste(ort)) {
            String klasse = ordner.getFileName().toString();
            if (!Files.isDirectory(ordner, LinkOption.NOFOLLOW_LINKS)) {
                beschaedigt.put(klasse, "symbolischer Link oder keine Ablage");
                continue;
            }
            List<Eintrag> gelesen = new ArrayList<>();
            for (Path datei : liste(ordner)) {
                String name = datei.getFileName().toString();
                if (name.startsWith(".")) {
                    continue;
                }
                try {
                    if (!Files.isRegularFile(datei, LinkOption.NOFOLLOW_LINKS)) {
                        throw new Befund("symbolischer Link oder keine Datei");
                    }
                    Eintrag eintrag = Eintrag.auspacken(Files.readAllBytes(datei), ziel, klasse);
                    if (!eintrag.dateiname().equals(name)) {
                        throw new Befund("der Name nennt einen anderen Eingang");
                    }
                    gelesen.add(eintrag);
                } catch (IOException | RuntimeException e) {
                    beschaedigt.put(klasse, "Eintrag " + (e instanceof Befund ? e.getMessage() : "nicht lesbar"));
                }
            }
            gelesen.sort(Comparator.comparingLong(Eintrag::zeit).reversed());
            jeKlasse.put(klasse, gelesen);
        }
    }

    private static List<Path> liste(Path ordner) throws IOException {
        try (Stream<Path> alle = Files.list(ordner)) {
            return alle.sorted().toList();
        }
    }

    Set<String> klassen() {
        Set<String> alle = new TreeSet<>(jeKlasse.keySet());
        alle.addAll(beschaedigt.keySet());
        return alle;
    }

    List<Eintrag> zu(String klasse) {
        return jeKlasse.getOrDefault(klasse, List.of());
    }

    /** Legt den übersetzten Stand eines Laufs einmal ab; seine Prüfsumme nennt ihn. */
    String standAblegen(Collection<String> zeilen) throws IOException {
        String text = String.join("\n", zeilen);
        String summe = Text.summe(text);
        Files.createDirectories(staende, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
        Path datei = staende.resolve(summe + ".gz");
        if (stand(summe) == null) {
            Path entwurf = Files.createTempFile(staende, ".", ".neu");
            try (GZIPOutputStream aus = new GZIPOutputStream(Files.newOutputStream(entwurf))) {
                aus.write(text.getBytes(StandardCharsets.UTF_8));
            }
            Files.move(entwurf, datei, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            gelesen.remove(summe);
        }
        return summe;
    }

    /** Der abgelegte Stand, oder null, wenn er fehlt oder seine Prüfsumme nicht stimmt. */
    Stand stand(String summe) throws IOException {
        if (!gelesen.containsKey(summe)) {
            gelesen.put(summe, standLesen(summe));
        }
        return gelesen.get(summe);
    }

    private Stand standLesen(String summe) throws IOException {
        Path datei = staende.resolve(summe + ".gz");
        if (!Files.isRegularFile(datei, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }
        try (GZIPInputStream ein = new GZIPInputStream(Files.newInputStream(datei))) {
            String text = new String(ein.readAllBytes(), StandardCharsets.UTF_8);
            return Text.summe(text).equals(summe) ? Stand.lesen(List.of(text.split("\n")), datei.getFileName().toString())
                : null;
        } catch (IOException e) {
            return null;
        }
    }

    /** Löscht jeden Stand, auf den kein Eintrag mehr zeigt. */
    void aufraeumen() throws IOException {
        Set<String> gebraucht = new TreeSet<>();
        jeKlasse.values().forEach(alle -> alle.forEach(e -> gebraucht.add(e.stand() + ".gz")));
        if (Files.isDirectory(staende, LinkOption.NOFOLLOW_LINKS)) {
            for (Path datei : liste(staende)) {
                if (!gebraucht.contains(datei.getFileName().toString())) {
                    Files.delete(datei);
                }
            }
        }
    }

    /** Ersetzt jeden Eintrag desselben Eingangs und Zustands; beschädigte Dateien der Testklasse fallen weg. */
    void schreiben(Eintrag eintrag) throws IOException {
        Path ordner = ort.resolve(eintrag.klasse());
        if (Files.isSymbolicLink(ordner)) {
            Files.delete(ordner);
        }
        Files.createDirectories(ordner);
        if (beschaedigt.remove(eintrag.klasse()) != null) {
            Set<String> gueltig = new TreeSet<>(zu(eintrag.klasse()).stream().map(Eintrag::dateiname).toList());
            for (Path datei : liste(ordner)) {
                if (!gueltig.contains(datei.getFileName().toString())) {
                    Files.delete(datei);
                }
            }
        }
        Path entwurf = Files.createTempFile(ordner, ".", ".neu");
        Files.write(entwurf, eintrag.packen());
        Files.move(entwurf, ordner.resolve(eintrag.dateiname()), StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING);
        List<Eintrag> alle = new ArrayList<>(zu(eintrag.klasse()));
        alle.removeIf(e -> e.dateiname().equals(eintrag.dateiname()));
        alle.add(0, eintrag);
        jeKlasse.put(eintrag.klasse(), alle);
        List<Eintrag> gleiche = alle.stream().filter(e -> e.zustand() == eintrag.zustand()).toList();
        Eintrag ganzer = gleiche.stream().filter(Eintrag::alle).findFirst().orElse(null);
        for (Eintrag alter : gleiche.subList(Math.min(JE_KLASSE, gleiche.size()), gleiche.size())) {
            if (alter != ganzer) {
                loeschen(alter);
            }
        }
    }

    void loeschen(Eintrag eintrag) {
        try {
            Files.deleteIfExists(ort.resolve(eintrag.klasse()).resolve(eintrag.dateiname()));
        } catch (IOException e) {
            throw new Befund("ein Eintrag von " + eintrag.klasse() + " ist nicht löschbar");
        }
        List<Eintrag> uebrige = new ArrayList<>(zu(eintrag.klasse()));
        uebrige.remove(eintrag);
        jeKlasse.put(eintrag.klasse(), uebrige);
    }

    /** Löscht jeden bestandenen Eintrag der Testklasse, gleich zu welchem Eingang. */
    void verwerfen(String klasse) {
        List.copyOf(zu(klasse)).stream().filter(e -> e.zustand() == Eintrag.Zustand.PASS).forEach(this::loeschen);
    }

    /** Ein Lauf, der begann und kein Ende vermerkte; {@code klassen} ist leer, wenn er jede Testklasse des Ziels fuhr. */
    record Offen(Path datei, Set<String> klassen) {
        boolean nennt(String klasse) {
            return klassen.isEmpty() || klassen.contains(klasse);
        }
    }

    /**
     * Die Vermerke unter {@code <ziel>.offen}, deren Prozess nicht mehr läuft. Ein nicht lesbarer Vermerk nennt jede
     * Testklasse. Einen Vermerk eines laufenden Prozesses entfernt dieser selbst.
     */
    List<Offen> offene() throws IOException {
        Path ordner = ort.resolveSibling(ort.getFileName() + ".offen");
        List<Offen> offene = new ArrayList<>();
        if (!Files.isDirectory(ordner, LinkOption.NOFOLLOW_LINKS)) {
            return offene;
        }
        for (Path datei : liste(ordner)) {
            if (datei.getFileName().toString().startsWith(".")) {
                continue;
            }
            List<String> zeilen;
            try {
                zeilen = Files.readAllLines(datei);
            } catch (java.nio.file.NoSuchFileException e) {
                continue;
            } catch (IOException e) {
                zeilen = List.of();
            }
            if (!zeilen.isEmpty() && laeuft(zeilen.get(0).split(" "))) {
                continue;
            }
            Set<String> klassen = new TreeSet<>(zeilen.subList(Math.min(1, zeilen.size()), zeilen.size()));
            offene.add(new Offen(datei, klassen.contains("*") ? Set.of() : klassen));
        }
        return offene;
    }

    /** Ob der Prozess mit Nummer, Startzeit und Kennung des Rechnerstarts noch läuft. */
    private static boolean laeuft(String[] prozess) {
        try {
            String stat = Files.readString(Path.of("/proc", prozess[0], "stat"));
            String[] feld = stat.substring(stat.lastIndexOf(')') + 2).split(" ");
            return prozess.length == 3 && feld[STARTZEIT].equals(prozess[1])
                && Files.readString(Path.of("/proc/sys/kernel/random/boot_id")).strip().equals(prozess[2]);
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    /** Löscht jeden Eintrag des Ziels. */
    void leeren() throws IOException {
        for (Path ordner : liste(ort)) {
            if (Files.isDirectory(ordner, LinkOption.NOFOLLOW_LINKS)) {
                for (Path datei : liste(ordner)) {
                    Files.delete(datei);
                }
            }
            Files.delete(ordner);
        }
        jeKlasse.clear();
        beschaedigt.clear();
        aufraeumen();
    }

    @Override
    public void close() throws IOException {
        sperre.release();
        kanal.close();
    }
}
