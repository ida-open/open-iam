package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Die Freigabe der Übernahme, je Ziel eine Zeile: Ziel, Commit, Prüfsummen von Sonde, Auswertung, den Listen einmaliger
 * Arbeit und der Liste erzeugter Dateien, Zeit mit Übernahme in Prozent der vollen Läufe, Anteil nicht bestimmbarer Gründe in Prozent.
 */
final class Freigabe {
    private static final int FELDER = 8;
    static final double GRENZE_ANTEIL = 2;
    private static final int GEFAHREN = 3;
    private static final List<String> TEILE = List.of("Sonde", "Auswertung", "Liste einmaliger Arbeit",
        "Liste erzeugter Dateien");

    private Freigabe() {
    }

    /** Warum die Freigabe nicht gilt, oder null. */
    static String hindernis(Path datei, String ziel, Map<String, String> teile, double grenzeZeit) throws IOException {
        if (!Files.isRegularFile(datei)) {
            return "keine Freigabedatei";
        }
        for (String zeile : Files.readAllLines(datei)) {
            String[] feld = zeile.split("\t", -1);
            if (!feld[0].equals(ziel)) {
                continue;
            }
            if (feld.length != FELDER || !feld[1].matches("[0-9a-f]{40}")) {
                return "die Zeile der Freigabe ist unvollständig";
            }
            for (int i = 0; i < TEILE.size(); i++) {
                if (!feld[2 + i].equals(teile.get(TEILE.get(i)))) {
                    return TEILE.get(i) + " geändert seit der Freigabe";
                }
            }
            return zahl(feld[6]) <= grenzeZeit && zahl(feld[7]) <= GRENZE_ANTEIL ? null
                : "die Messwerte der Freigabe liegen über den Grenzen";
        }
        return "keine Freigabe für " + ziel;
    }

    private static double zahl(String text) {
        try {
            double wert = Double.parseDouble(text);
            return wert >= 0 ? wert : Double.POSITIVE_INFINITY;
        } catch (NumberFormatException e) {
            return Double.POSITIVE_INFINITY;
        }
    }

    /**
     * Schreibt die Freigabe aus den Belegen der Freigabeläufe, oder keine. Zeilen der Belege:
     * {@code reihenfolge <gleich|Abweichung>}, {@code fehler <Name> <Kennung> <rot voll> <rot mit Übernahme>} mit durch
     * Komma getrennten Testklassen, {@code zeit <Änderung> <ms voll> <ms mit Übernahme> <gefahren|gerechnet>} und
     * {@code anteil <ms nicht bestimmbar> <ms voll>}.
     */
    static void schreiben(Path datei, String ziel, String commit, Map<String, String> teile, double grenzeZeit,
        Path belege) throws IOException {
        if (!commit.matches("[0-9a-f]{40}")) {
            throw new Befund("Commit '" + commit + "' ist keine volle Kennung");
        }
        List<String> mangel = new ArrayList<>();
        Set<String> arten = new TreeSet<>();
        String reihenfolge = "fehlt";
        long voll = 0;
        long mit = 0;
        int gefahren = 0;
        double anteil = Double.POSITIVE_INFINITY;
        for (String zeile : Files.readAllLines(belege)) {
            String[] feld = zeile.split("\t", -1);
            switch (feld[0] + " " + feld.length) {
                case "reihenfolge 2" -> reihenfolge = feld[1];
                case "fehler 5" -> {
                    Set<String> erwartet = namen(feld[3]);
                    if (erwartet.isEmpty()) {
                        mangel.add(feld[1] + " macht im vollen Lauf keine Klasse rot");
                    } else {
                        arten.add(feld[2]);
                    }
                    erwartet.removeAll(namen(feld[4]));
                    erwartet.forEach(k -> mangel.add(feld[1] + ": " + k + " ist mit Übernahme nicht rot"));
                }
                case "zeit 5" -> {
                    voll += Long.parseLong(feld[2]);
                    mit += Long.parseLong(feld[3]);
                    gefahren += feld[4].equals("gefahren") ? 1 : 0;
                }
                case "anteil 3" -> anteil = 100.0 * Long.parseLong(feld[1]) / Math.max(1, Long.parseLong(feld[2]));
                default -> throw new Befund(belege.getFileName() + ": unbekannte Zeile " + zeile);
            }
        }
        if (!reihenfolge.equals("gleich")) {
            mangel.add("umgekehrte Reihenfolge: " + reihenfolge);
        }
        Arrays.stream(Grund.values()).filter(g -> !g.unbestimmt && !arten.contains(g.kennung))
            .forEach(g -> mangel.add("kein eingebauter Fehler für " + g.kennung));
        double zeit = voll == 0 ? Double.POSITIVE_INFINITY : 100.0 * mit / voll;
        if (!Double.isInfinite(grenzeZeit) && (zeit > grenzeZeit || gefahren < GEFAHREN)) {
            mangel.add("Zeit mit Übernahme " + prozent(zeit) + " % aus " + gefahren + " gefahrenen Änderungen");
        }
        if (anteil > GRENZE_ANTEIL) {
            mangel.add("nicht bestimmbare Gründe brauchen " + prozent(anteil) + " % der Klassenzeit");
        }
        if (!mangel.isEmpty()) {
            throw new Befund("keine Freigabe für " + ziel + ":\n  " + String.join("\n  ", mangel));
        }
        Map<String, String> zeilen = new TreeMap<>();
        List<String> kopf = new ArrayList<>();
        if (Files.exists(datei)) {
            for (String zeile : Files.readAllLines(datei)) {
                if (zeile.isBlank() || zeile.startsWith("#")) {
                    kopf.add(zeile);
                } else {
                    zeilen.put(zeile.split("\t", -1)[0], zeile);
                }
            }
        }
        List<String> neu = new ArrayList<>(List.of(ziel, commit));
        TEILE.forEach(t -> neu.add(teile.get(t)));
        neu.add(prozent(zeit));
        neu.add(prozent(anteil));
        zeilen.put(ziel, String.join("\t", neu));
        kopf.addAll(zeilen.values());
        Text.schreiben(datei, kopf);
    }

    /** Aufgerundet, damit ein Wert über der Grenze nicht als Grenzwert dasteht. */
    static String prozent(double wert) {
        return Double.isInfinite(wert) ? "unbekannt" : String.valueOf(Math.ceil(wert * 10) / 10);
    }

    private static Set<String> namen(String liste) {
        Set<String> namen = new TreeSet<>(Arrays.asList(liste.split(",")));
        namen.removeAll(Set.of("", "-"));
        return namen;
    }
}
