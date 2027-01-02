package io.github.pt9912.openiam.probe;

/** Die Probe entfernt {@link WegZiel} aus einem übersetzten Baum; dann sucht die JVM die Klasse hier vergeblich. */
final class WegInit {
    static boolean da;

    static {
        try {
            new WegZiel();
            da = true;
        } catch (NoClassDefFoundError e) {
            da = false;
        }
    }

    private WegInit() {
    }
}
