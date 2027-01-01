package openiam.aufzeichnung;

import java.util.ArrayList;
import java.util.List;

/**
 * Ein Grund, aus dem eine Testklasse fährt: die Gründe der Vorschau und {@code WECHSELND}, der erst mit gespeicherten
 * Ergebnissen entsteht. Die Liste ist geschlossen; einen Auffanggrund gibt es nicht.
 */
record Anlass(String kennung, boolean unbestimmt, String satz) {
    static final Anlass WECHSELND = new Anlass("WECHSELND", true,
        "Bei gleichem Eingang gab es PASS und Fehlschlag; das Ergebnis hängt an etwas, das die Aufzeichnung nicht zeigt.");

    static Anlass von(Grund grund) {
        return new Anlass(grund.kennung, grund.unbestimmt, grund.satz);
    }

    static List<Anlass> alle() {
        List<Anlass> alle = new ArrayList<>();
        for (Grund grund : Grund.values()) {
            alle.add(von(grund));
        }
        alle.add(WECHSELND);
        return alle;
    }

    /** Der Grund mit dieser Kennung, oder null. */
    static Anlass zu(String kennung) {
        return alle().stream().filter(a -> a.kennung().equals(kennung)).findFirst().orElse(null);
    }

    /** Ein Grund mit dem geänderten Gegenstand und der Datei, aus der die Änderung kommt, sonst {@code -}. */
    record Ursache(Anlass anlass, String gegenstand, String datei) {
        Ursache {
            if (anlass == null || gegenstand == null || gegenstand.isBlank() || datei == null || datei.isBlank()) {
                throw new Befund("Grund ohne Gegenstand");
            }
        }

        Ursache(Grund grund, String gegenstand, String datei) {
            this(Anlass.von(grund), gegenstand, datei);
        }
    }
}
