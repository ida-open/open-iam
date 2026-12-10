package beispiel;

import beispiel.a.Gedeckt;
import beispiel.b.Teil;

/** Der Testlauf der Beispiele; seine Klasse gilt als Testklasse und fällt aus der Messdatei. */
public final class Lauf {
    private Lauf() {
    }

    public static void main(String[] args) {
        if (Gedeckt.eins() + Gedeckt.zwei() + Teil.gelaufen() != 4) {
            throw new IllegalStateException("Beispiel");
        }
    }
}
