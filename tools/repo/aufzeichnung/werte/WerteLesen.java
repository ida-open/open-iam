import java.nio.file.Path;
import openiam.aufzeichnung.sonde.Wechselnd;

/** Liest jede genannte Liste wechselnder Werte, wie die Sonde sie liest; Exit 2 mit der ersten ungültigen Zeile. */
final class WerteLesen {
    private WerteLesen() {
    }

    public static void main(String[] listen) throws Exception {
        try {
            for (String liste : listen) {
                Wechselnd.lesen(Path.of(liste));
            }
        } catch (IllegalArgumentException e) {
            System.err.println("listen-pruefen: " + e.getMessage());
            System.exit(2);
        }
    }
}
