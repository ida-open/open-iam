package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import openiam.aufzeichnung.sonde.Wechselnd;

/**
 * Was die Auswahl über Dateien im Verzeichnis eines Laufs weiß.
 *
 * <p>{@code orte} schreibt das Laufskript vor der Auswahl, je Zeile Ersatz und Wert, durch Tabulator getrennt, etwa
 * {@code <lauf>} und das angelegte Verzeichnis. Ein Ersatz darf mehrfach stehen, etwa je Gruppe. Was das Skript dort
 * ablegt, zählt mit seinem Inhalt, und die Liste wechselnder Werte sagt wie in der Sonde, was davon zählt.
 *
 * <p>Die Liste erzeugter Dateien nennt, was ein gestartetes Programm erst während des Tests schreibt. Je Zeile, durch
 * Tabulator getrennt: Pfad wie in der Aufzeichnung, Image des Programms ({@code <Compose-Datei> <Dienst>}), Aufruf und
 * Quelle seiner Eingabe ({@code <Klasse>.<Methode>} oder {@code Ressource <Name>}), Grund. Der Inhalt zählt nicht, wenn
 * die Aufzeichnung der Testklasse Image mit Digest, Aufruf und Quelle nennt: Diese zählen dann selbst.
 */
record Laufort(Map<String, List<String>> werte, Map<String, String[]> erzeugte, Wechselnd wechselnd) {
    static final Laufort KEINER = new Laufort(Map.of(), Map.of(), null);
    private static final int FELDER = 5;
    private static final String TAB = "\t";

    static Laufort lesen(Path orte, Path erzeugt, Wechselnd wechselnd) throws IOException {
        Map<String, List<String>> werte = new TreeMap<>();
        for (String zeile : Files.isRegularFile(orte) ? Files.readAllLines(orte) : List.<String>of()) {
            String[] feld = zeile.split(TAB, -1);
            if (feld.length != 2 || !feld[0].matches("<[a-z][a-z0-9-]*>") || feld[1].isEmpty()) {
                throw new Befund("orte: erwartet Ersatz und Wert in '" + zeile + "'");
            }
            werte.computeIfAbsent(feld[0], k -> new ArrayList<>()).add(feld[1]);
        }
        Map<String, String[]> erzeugte = new TreeMap<>();
        for (String zeile : erzeugt == null ? List.<String>of() : Files.readAllLines(erzeugt)) {
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] feld = zeile.split(TAB, -1);
            if (feld.length != FELDER || List.of(feld).stream().anyMatch(String::isBlank)
                || erzeugte.put(feld[0], feld) != null) {
                throw new Befund(erzeugt.getFileName() + ": ungültige oder doppelte Zeile '" + zeile + "'");
            }
        }
        return new Laufort(werte, erzeugte, wechselnd);
    }

    /** Die Pfade, die der genannte in diesem Lauf haben kann; ein unbekannter Ersatz bleibt darin stehen. */
    List<String> orte(String genannt) {
        List<String> pfade = List.of(genannt);
        for (Map.Entry<String, List<String>> ersatz : werte.entrySet()) {
            pfade = pfade.stream().flatMap(p -> !p.contains(ersatz.getKey()) ? java.util.stream.Stream.of(p)
                : ersatz.getValue().stream().map(w -> p.replace(ersatz.getKey(), w))).toList();
        }
        return pfade;
    }

    String zaehlt(String genannt, String text) {
        return wechselnd == null ? text : wechselnd.inhalt("Datei " + genannt, text);
    }

    /** Eine Antwort über den Pfad, mit dem Ersatz statt der Werte dieses Laufs und dieses Arbeitsbaums. */
    String genannt(String pfad, String antwort, java.nio.file.Path wurzel) {
        String text = antwort;
        for (Map.Entry<String, List<String>> ersatz : werte.entrySet()) {
            for (String wert : ersatz.getValue()) {
                text = text.replace(wert, ersatz.getKey());
            }
        }
        text = wechselnd == null ? text : wechselnd.anwenden("Datei " + pfad, text);
        return text.replace(System.getProperty("java.home"), "<jdk>").replace(wurzel.toString(), "<wurzel>")
            .replace(System.getProperty("user.home"), "<home>");
    }

    boolean erzeugt(String genannt) {
        return erzeugte.containsKey(genannt);
    }

    /** Welchen Eingang der erzeugten Datei {@code angaben} nicht nennt, oder null. */
    String fehlt(String genannt, Map<String, String> angaben) {
        String[] feld = erzeugte.get(genannt);
        String image = angaben.getOrDefault("DIENST" + TAB + feld[1].replaceFirst(" ", TAB) + TAB + "Image", "-");
        if (!image.matches(".*@sha256:[0-9a-f]{64}")) {
            return "Image " + feld[1];
        }
        for (String eingang : List.of(feld[2], feld[3])) {
            if (eingang.startsWith("Ressource ")) {
                String name = "RESSOURCE" + TAB + eingang.substring("Ressource ".length());
                if (angaben.getOrDefault(name, "-").equals("-")) {
                    return eingang;
                }
                continue;
            }
            int punkt = eingang.lastIndexOf('.');
            String methode = "METHODE" + TAB + eingang.substring(0, Math.max(0, punkt)).replace('.', '/') + TAB
                + eingang.substring(punkt + 1) + "(";
            if (angaben.keySet().stream().noneMatch(a -> a.startsWith(methode))) {
                return eingang;
            }
        }
        return null;
    }
}
