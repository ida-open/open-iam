package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Was vor einem Lauf feststeht: der übersetzte Stand, die Vorgabe des Testprozesses, die Fassung von Sonde und
 * Auswertung und, allein zur Nachschau nach einem Lauf, seine Aufrufe zur Einrichtung.
 */
final class Gegenwart {
    static final String REGELN = "Regeln und Skripte";
    final Stand stand;
    final Vorgabe vorgabe;
    final Geheimnis geheimnis;
    final String fassung;
    /** Die Aufrufe zur Einrichtung aus der Aufzeichnung dieses Laufs, oder null vor dem Lauf. */
    final Set<String> einrichtung;
    final boolean diensteFuerAlle;
    /** Die Orte des Laufs und die erzeugten Dateien; ohne Angabe gibt es keine. */
    Laufort laufort = Laufort.KEINER;
    private final Map<String, String> aufbau = new TreeMap<>();

    Gegenwart(Stand stand, Vorgabe vorgabe, Geheimnis geheimnis, String fassung, boolean diensteFuerAlle,
        Set<String> einrichtung) {
        this.stand = stand;
        this.vorgabe = vorgabe;
        this.geheimnis = geheimnis;
        this.fassung = fassung;
        this.diensteFuerAlle = diensteFuerAlle;
        this.einrichtung = einrichtung;
    }

    /** Ein früherer Stand; allein Methoden, Aufbau, Metadaten und Ressourcen lassen sich aus ihm lesen. */
    static Gegenwart damals(Stand stand) {
        return new Gegenwart(stand, null, null, null, false, null);
    }

    /**
     * Die Prüfsummen von Sonde, Auswertung, den Listen einmaliger Arbeit und der Liste erzeugter Dateien. Die Auswertung
     * sind alle Einträge des eigenen Klassenpfads außer der Sonde, auch die Bibliothek, mit der sie Klassen umbaut.
     * {@code Regeln und Skripte} fasst jede Datei aus {@code entscheidend} zusammen.
     */
    static Map<String, String> teile(Regelsatz regeln, List<Path> entscheidend) throws IOException {
        StringBuilder einmalig = new StringBuilder();
        for (Path liste : regeln.einmalig()) {
            einmalig.append(liste.getFileName()).append(' ').append(Text.summe(Files.readAllBytes(liste))).append('\n');
        }
        StringBuilder sonde = new StringBuilder();
        StringBuilder auswertung = new StringBuilder();
        for (String eintrag : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) {
            Path ort = Path.of(eintrag);
            if (Files.isRegularFile(ort)) {
                auswertung.append(ort.getFileName()).append(' ').append(Text.summe(Files.readAllBytes(ort))).append('\n');
                continue;
            }
            Path eigene = ort.resolve("openiam/aufzeichnung");
            if (!Files.isDirectory(eigene)) {
                throw new Befund("die Klassen der Auswertung liegen nicht als Dateien vor");
            }
            try (Stream<Path> alle = Files.walk(eigene)) {
                for (Path datei : alle.filter(Files::isRegularFile).sorted().toList()) {
                    Path name = eigene.relativize(datei);
                    (name.startsWith("sonde") ? sonde : auswertung).append(name).append(' ')
                        .append(Text.summe(Files.readAllBytes(datei))).append('\n');
                }
            }
        }
        return Map.of("Sonde", Text.summe(sonde.toString()), "Auswertung", Text.summe(auswertung.toString()),
            "Liste einmaliger Arbeit", Text.summe(einmalig.toString()),
            "Liste erzeugter Dateien", regeln.erzeugt() == null ? "-" : Text.summe(Files.readAllBytes(regeln.erzeugt())),
            REGELN, entscheidend(regeln, entscheidend));
    }

    private static String entscheidend(Regelsatz regeln, List<Path> dateien) throws IOException {
        for (Path liste : regeln.dateien()) {
            if (!dateien.contains(liste)) {
                throw new Befund("dateien nennt " + liste.getFileName() + " nicht");
            }
        }
        StringBuilder text = new StringBuilder();
        for (Path eintrag : dateien) {
            try (Stream<Path> alle = Files.walk(eintrag)) {
                for (Path datei : alle.filter(Files::isRegularFile).sorted().toList()) {
                    text.append(eintrag.getFileName()).append('/').append(eintrag.relativize(datei)).append(' ')
                        .append(Text.summe(Files.readAllBytes(datei))).append('\n');
                }
            }
        }
        return Text.summe(text.toString());
    }

    /**
     * Was jeden Eintrag verfallen lässt. Eine andere Regel oder ein anderer Ersatz zeigt sich je Angabe des Eingangs,
     * deshalb zählt {@code Regeln und Skripte} allein für die Freigabe.
     */
    static String fassung(Map<String, String> teile) {
        Map<String, String> zaehlt = new TreeMap<>(teile);
        zaehlt.remove(REGELN);
        return Text.summe(String.join("\n", zaehlt.values()));
    }

    /**
     * Ob die Ressource für jede Testklasse zählt. Ein Diensteintrag tut es nach dem Regelsatz; sonst zählt er wie jede
     * Ressource für die Testklassen, die ihn lasen oder vergeblich suchten.
     */
    boolean fuerAlle(String ressource) {
        return diensteFuerAlle && ressource.startsWith("META-INF/services/") && !ressource.endsWith("/")
            || ressource.equals("junit-platform.properties") || ressource.startsWith("(erzeugt) ");
    }

    Map<String, String> fuerAlle() {
        Map<String, String> werte = new TreeMap<>();
        stand.ressourcen.forEach((name, datei) -> {
            if (fuerAlle(name)) {
                werte.put(name, datei.summe());
            }
        });
        return werte;
    }

    String methode(String klasse, String methode) {
        Stand.Methode rumpf = stand.methoden.getOrDefault(klasse, Map.of()).get(methode);
        return rumpf == null ? "-" : rumpf.summe();
    }

    String aufbau(String klasse) {
        return aufbau.computeIfAbsent(klasse, k -> {
            Set<String> angaben = stand.aufbau.get(k);
            return angaben == null ? "-" : Text.summe(String.join("\n", new TreeSet<>(angaben)));
        });
    }

    String ressource(String name) {
        Stand.Datei datei = stand.ressourcen.get(name);
        if (datei == null && name.endsWith(".class")) {
            return stand.klassendateien.getOrDefault(name.substring(0, name.length() - ".class".length()), "-");
        }
        return datei == null ? "-" : datei.summe();
    }

    /** Quelldatei der Ressource am jetzigen Stand, oder {@code -}. */
    String quelle(String name) {
        Stand.Datei datei = stand.ressourcen.get(name);
        return datei == null ? "-" : datei.pfad();
    }

    /** Name und Prüfsumme des Archivs, das unabhängig von seiner Version so heißt, oder {@code -}. */
    String bibliothek(String ohneVersion) {
        List<String> treffer = stand.bibliotheken.entrySet().stream()
            .filter(b -> Stand.ohneVersion(b.getKey()).equals(ohneVersion))
            .map(b -> b.getKey() + " " + b.getValue().summe()).sorted().toList();
        return treffer.isEmpty() ? "-" : String.join(",", treffer);
    }

    /** Je Archiv ohne seine Version die Prüfsummen seiner Klassennamen; es kann jede Suche anders beantworten. */
    Map<String, String> archive() {
        Map<String, String> namen = new TreeMap<>();
        stand.bibliotheken.forEach((name, archiv) ->
            namen.merge(Stand.ohneVersion(name), archiv.klassen(), (a, b) -> a + "," + b));
        return namen;
    }

    /** Die Klassen der Projekte außerhalb ihres Pakets; wer eine vergeblich suchte, ist nicht aufgezeichnet. */
    Map<String, String> fremdklassen() {
        Map<String, String> namen = new TreeMap<>();
        stand.ressourcen.keySet().stream().filter(n -> n.endsWith(".class")).forEach(n -> namen.put(n, "vorhanden"));
        return namen;
    }

    Path ort(String genannt, Path wurzel) {
        return Path.of(genannt.replace("<home>", System.getProperty("user.home")).replace("<wurzel>", wurzel.toString())
            .replace("<jdk>", System.getProperty("java.home")));
    }
}
