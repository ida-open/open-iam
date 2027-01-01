package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Die geschlossene Liste der Werte, die je Lauf anders sind. Je Zeile, durch Tabulator getrennt: Name einer Variablen,
 * Systemeigenschaft oder eines Arguments, Regel und Grund. Regeln:
 *
 * <ul>
 * <li>{@code gesetzt}: es zählt, ob der Name einen Wert hat
 * <li>{@code adresse}: Rechner und Port einer Adresse zählen nicht
 * <li>{@code pfade}: je Eintrag einer Liste der Pfad unter der Wurzel, sonst der Name der Datei
 * <li>{@code nichts}: der Name zählt nicht
 * </ul>
 *
 * Form, Grund und verwaiste Namen prüft auch tools/repo/aufzeichnung/listen-pruefen.sh in {@code make gates}.
 */
final class Werteliste {
    private static final List<String> REGELN = List.of("gesetzt", "adresse", "pfade", "nichts");
    private static final Pattern ADRESSE = Pattern.compile("//[^/?#]*");

    private final Map<String, String> regeln = new TreeMap<>();

    private Werteliste() {
    }

    static Werteliste lesen(Path liste) throws IOException {
        Werteliste werte = new Werteliste();
        int nummer = 0;
        for (String zeile : Files.readAllLines(liste)) {
            nummer++;
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] feld = zeile.split("\t", -1);
            if (feld.length != 3 || feld[0].isBlank() || feld[2].isBlank() || !REGELN.contains(feld[1])) {
                throw new Befund(liste.getFileName() + ":" + nummer + ": erwartet Name, Regel und Grund");
            }
            if (werte.regeln.put(feld[0], feld[1]) != null) {
                throw new Befund(liste.getFileName() + ":" + nummer + ": " + feld[0] + " steht doppelt");
            }
        }
        return werte;
    }

    /** Der Wert, der zählt, oder null, wenn der Name nicht zählt. */
    String anwenden(String name, String wert, Path wurzel) {
        String ort = wurzel.toString();
        return switch (regeln.getOrDefault(name, "")) {
            case "nichts" -> null;
            case "gesetzt" -> wert.isEmpty() ? "leer" : "gesetzt";
            case "adresse" -> ADRESSE.matcher(wert).replaceFirst("//<adresse>");
            case "pfade" -> {
                List<String> teile = new ArrayList<>();
                for (String teil : wert.split("[:,]", -1)) {
                    teile.add(teil.startsWith(ort + "/") ? teil.substring(ort.length() + 1)
                        : teil.substring(teil.lastIndexOf('/') + 1));
                }
                yield String.join(":", teile);
            }
            default -> wert.replace(ort, "<wurzel>");
        };
    }
}
