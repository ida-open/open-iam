package io.github.pt9912.openiam.probe;

/** Behält den Wert, den der erste Aufruf berechnet; die Liste der Proben nennt {@code rechnen} als Initialisierung. */
final class Behalten {
    private static int wert;

    private Behalten() {
    }

    static int wert() {
        if (wert == 0) {
            wert = rechnen();
        }
        return wert;
    }

    private static int rechnen() {
        return BehaltenHilfe.rechnen();
    }
}
