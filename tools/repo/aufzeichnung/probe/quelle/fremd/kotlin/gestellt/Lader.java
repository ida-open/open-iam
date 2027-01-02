package kotlin.gestellt;

/** Steht für eine Bibliothek im Paket von Kotlin, die eine Klasse unmittelbar über den Klassenlader holt. */
public final class Lader {
    private Lader() {
    }

    public static Class<?> laden(String klasse, ClassLoader lader) throws ClassNotFoundException {
        return lader.loadClass(klasse);
    }
}
