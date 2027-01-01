package openiam.aufzeichnung;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Auswertung der Aufzeichnung ohne Testlauf. Aufrufe:
 *
 * <ul>
 * <li>{@code stand <wurzel> <klassenpfad-datei> <compose[:...]|-> <aus> [<schema>...]}: der Stand eines übersetzten Baums
 * <li>{@code abschliessen <ablage> <wurzel> <compose[:...]|-> <einmalig> <lauf> <commit> <sauber|geaendert>
 * <PASS|FAIL>}: bildet den Stand und schreibt den Kopf; {@code compose} nennt auch Skripte, die Dienste starten
 * <li>{@code vorschau <aufzeichnung> <stand-vorher> <stand-nachher> <neue aufzeichnung|-> <ausnahmen> <planung> <ziel>}
 * </ul>
 *
 * Exit 0 nach geschriebener Ausgabe, sonst 2 mit Meldung. Kopplung: tools/repo/integration-test.sh ruft die letzten
 * beiden.
 */
public final class Hauptprogramm {
    private Hauptprogramm() {
    }

    public static void main(String[] args) {
        try {
            if (args.length >= 5 && args[0].equals("stand")) {
                Path wurzel = Path.of(args[1]);
                List<Path> schemata = Arrays.stream(args, 5, args.length).map(Path::of).toList();
                Stand stand = Stand.bilden(wurzel, klassenpfad(Path.of(args[2])), pfade(args[3]), schemata);
                Text.schreiben(Path.of(args[4]), stand.zeilen());
            } else if (args.length == 9 && args[0].equals("abschliessen")) {
                Path ablage = Path.of(args[1]);
                Stand stand = Stand.bilden(Path.of(args[2]), klassenpfad(ablage.resolve("klassenpfad")), pfade(args[3]),
                    List.of());
                Aufzeichnung.abschliessen(ablage, stand, Path.of(args[2]), Path.of(args[4]), args[5], args[6], args[7], args[8]);
            } else if (args.length == 8 && args[0].equals("vorschau")) {
                Aufzeichnung alt = Aufzeichnung.lesen(Path.of(args[1]));
                Path zweite = pfad(args[4]);
                Aufzeichnung neu = zweite == null ? null : Aufzeichnung.lesen(zweite);
                if (neu != null && neu.beschaedigt != null) {
                    throw new Befund(zweite + ": " + neu.beschaedigt);
                }
                if (neu == null && alt.klassen.isEmpty()) {
                    throw new Befund(alt.ort + ": " + alt.beschaedigt);
                }
                Stand vorher = alt.beschaedigt == null ? Stand.lesen(Path.of(args[2])) : null;
                Vorschau vorschau = new Vorschau(alt, vorher, Stand.lesen(Path.of(args[3])), neu);
                vorschau.ausnahmenLesen(Path.of(args[5]), Path.of(args[6]));
                vorschau.rechnen();
                StringBuilder aus = new StringBuilder();
                vorschau.schreiben(Path.of(args[7]), aus);
                System.out.print(aus);
            } else {
                throw new Befund("Aufruf: stand | abschliessen | vorschau ...");
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Aufzeichnung: " + (e instanceof Befund ? e.getMessage() : e.toString()));
            System.exit(2);
        }
    }

    private static Path pfad(String argument) {
        return argument.equals("-") ? null : Path.of(argument);
    }

    private static List<Path> pfade(String argument) {
        return argument.equals("-") ? List.of() : Arrays.stream(argument.split(File.pathSeparator)).map(Path::of).toList();
    }

    /** Eine Datei mit dem Klassenpfad in einer Zeile. */
    private static List<Path> klassenpfad(Path datei) throws IOException {
        return pfade(Files.readString(datei).strip());
    }
}
