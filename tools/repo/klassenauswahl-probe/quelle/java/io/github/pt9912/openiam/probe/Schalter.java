package io.github.pt9912.openiam.probe;

/**
 * Ein Zustand, den die Aufzeichnung nicht sieht: ob {@code probe.gesetzt} die Testklasse nennt. Die Liste wechselnder
 * Werte ersetzt diese Eigenschaft.
 */
final class Schalter {
    private Schalter() {
    }

    static void pruefen(String klasse) {
        if (System.getProperty("probe.gesetzt", "").contains("," + klasse + ",")) {
            throw new IllegalStateException("Schalter gesetzt");
        }
    }
}
