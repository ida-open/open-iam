package io.github.pt9912.openiam.probe;

/** Die Liste der Proben nennt den Konstruktor als einmalige Arbeit und {@code aufbau} als benannten Abschnitt. */
final class Benannt {
    Benannt() {
        Werk.einmalig();
    }

    static void aufbau(boolean werfen) {
        Werk.teil();
        Werk.nurBenannt();
        if (werfen) {
            throw new IllegalStateException("gewollt");
        }
    }
}
