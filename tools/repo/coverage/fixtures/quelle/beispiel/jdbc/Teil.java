package beispiel.jdbc;

/** Gleichnamige Klasse in einem anderen Paket mit einem JaCoCo-Zweigpaar. */
public final class Teil {
    private Teil() {
    }

    public static int auswahl(boolean links) {
        return links ? 1 : 2;
    }
}
