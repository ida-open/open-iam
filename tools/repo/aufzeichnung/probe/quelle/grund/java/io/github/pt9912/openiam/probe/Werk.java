package io.github.pt9912.openiam.probe;

/** Methoden, an denen die Proben ablesen, zu welcher Testklasse ein Aufruf zählt. */
final class Werk {
    private Werk() {
    }

    static int eins() {
        return 1;
    }

    static int zwei() {
        return 2;
    }

    static void wirft() {
        werfer();
        eins();
    }

    static void werfer() {
        throw new IllegalStateException("gewollt");
    }

    static void imFaden() {
    }

    static void spaet() {
    }

    static void vorAlle() {
    }

    static void nachAlle() {
    }

    static void innen() {
    }

    static void teil() {
    }

    static void nurBenannt() {
    }

    static void danach() {
    }

    static void einmalig() {
    }
}
