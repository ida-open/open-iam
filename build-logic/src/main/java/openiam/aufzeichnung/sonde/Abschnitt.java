package openiam.aufzeichnung.sonde;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Was in einem Abschnitt lief: Methoden als Nummern der {@link Sonde}, dazu geladene Klassen, gesuchte Namen, Ressourcen,
 * Dateien und weitere JVMs. Ein Teil trägt die Methoden, die innerhalb einer benannten Methode liefen.
 */
final class Abschnitt {
    private static final int MINDESTGROESSE = 1 << 17;

    /** Je Nummer 1, sobald die Methode lief; {@link Sonde#treffer} liest dieses Feld als schnellen Weg. */
    final byte[] treffer = new byte[Math.max(MINDESTGROESSE, 2 * Sonde.anzahl())];
    /** Die Nummern hinter dem Ende von {@link #treffer}. */
    final Set<Integer> weitere = ConcurrentHashMap.newKeySet();
    final Map<String, Abschnitt> teile = new ConcurrentHashMap<>();
    final Set<String> geladen = ConcurrentHashMap.newKeySet();
    final Set<String> namen = ConcurrentHashMap.newKeySet();
    final Set<String> ressourcen = ConcurrentHashMap.newKeySet();
    final Set<String> dateien = ConcurrentHashMap.newKeySet();
    /** Dateien und Programme, die mit ihrem Inhalt zählen, als Angabe der {@link Sonde}, je mit der Zeit des Lesens. */
    final Map<String, Long> aussen = new ConcurrentHashMap<>();
    final Set<String> kinder = ConcurrentHashMap.newKeySet();

    /** Der Teil mit diesem Namen, ohne Namen der Abschnitt selbst. */
    Abschnitt teil(String name) {
        return name == null ? this : teile.computeIfAbsent(name, n -> new Abschnitt());
    }

    /** Wahr, wenn die Methode in diesem Abschnitt noch nicht verzeichnet war. */
    boolean methode(int nummer) {
        if (nummer >= treffer.length) {
            return weitere.add(nummer);
        }
        boolean neu = treffer[nummer] == 0;
        treffer[nummer] = 1;
        return neu;
    }
}
