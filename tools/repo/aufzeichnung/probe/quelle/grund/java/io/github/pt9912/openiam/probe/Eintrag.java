package io.github.pt9912.openiam.probe;

/** Trägt sich bei der Initialisierung in {@link Verzeichnis} ein; die Liste der Proben nennt sie deshalb. */
final class Eintrag {
    static {
        Verzeichnis.wert = 5;
    }

    private Eintrag() {
    }

    static void ausloesen() {
    }
}
