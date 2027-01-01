package probe;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import openiam.aufzeichnung.Vorgabe;

/** Schreibt die Vorgabe wie der Build: {@code <ziel> <eintraege> <wurzel> <regeln> <jdk> <argument>...}. */
public final class Vorgaben {
    private Vorgaben() {
    }

    public static void main(String[] a) throws Exception {
        Vorgabe.schreiben(Path.of(a[0]), Path.of(a[1]), Path.of(a[2]), Path.of(a[3]), Map.of("JDK", a[4]),
            Arrays.asList(a).subList(5, a.length), System.getenv());
    }
}
