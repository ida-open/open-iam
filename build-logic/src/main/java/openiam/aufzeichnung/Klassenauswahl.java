package openiam.aufzeichnung;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import openiam.aufzeichnung.sonde.Wechselnd;

/**
 * Einstieg der Auswahl je Testklasse. Aufruf: ein Befehl, dann Angaben {@code name=wert}; {@code -} steht für keinen
 * Wert, {@code :} trennt mehrere Pfade. {@code compose} nennt die Compose-Dateien und die Skripte, die Dienste starten.
 * {@code dateien} nennt jede Datei und jedes Verzeichnis, die über den Vergleich entscheiden.
 * Kopplung: tools/repo/klassenauswahl.sh.
 *
 * <ul>
 * <li>{@code waehlen}: vor dem Lauf, mit {@code modus} und {@code freigabe}
 * <li>{@code nachschau}: nach einem Lauf mit Aufzeichnung, mit {@code aufzeichnungen}
 * <li>{@code abschliessen}: nach dem Abbau, mit {@code aufzeichnungen}, {@code ergebnisse}, {@code beigaben},
 * {@code lauf}, {@code commit}, {@code dienst} und {@code abbau}
 * <li>{@code reihenfolge}: hält drei {@code aufzeichnungen} gegeneinander ({@link Reihenfolge}), auf Wunsch mit
 * {@code allein}, je Testklasse {@code <Testklasse>=<Aufzeichnung>}; Exit 1 bei einer ungeklärten Abweichung
 * <li>{@code freigeben}: schreibt die Freigabe aus {@code belege}, mit {@code commit}
 * </ul>
 *
 * Exit 0, wenn die Ausgabe steht und nach {@code abschliessen} das Ziel bestanden hat; 1, wenn es nicht bestanden hat;
 * 2 mit Meldung bei jedem anderen Fehler, dann ist nichts übernommen.
 */
public final class Klassenauswahl {
    private static final Set<String> NAMEN = Set.of("ziel", "wurzel", "arbeit", "eintraege", "regelsatz", "compose",
        "schemata", "modus", "freigabe", "aufzeichnungen", "ergebnisse", "beigaben", "lauf", "commit", "dienst", "abbau",
        "belege", "allein", "dateien");

    private final Map<String, String> angaben = new TreeMap<>();

    private Klassenauswahl(String[] args) {
        for (String arg : Arrays.copyOfRange(args, 1, args.length)) {
            int gleich = arg.indexOf('=');
            if (gleich < 0 || !NAMEN.contains(arg.substring(0, gleich))
                || angaben.put(arg.substring(0, gleich), arg.substring(gleich + 1)) != null) {
                throw new Befund("unbekannte oder doppelte Angabe '" + arg + "'");
            }
        }
    }

    public static void main(String[] args) {
        int exit = 0;
        try {
            if (args.length == 0) {
                throw new Befund("Aufruf: waehlen | nachschau | abschliessen | reihenfolge | freigeben name=wert ...");
            }
            StringBuilder bericht = new StringBuilder();
            exit = new Klassenauswahl(args).ausfuehren(args[0], bericht) ? 0 : 1;
            System.out.print(bericht);
        } catch (IOException | RuntimeException e) {
            System.err.println("Klassenauswahl: " + (e instanceof Befund ? e.getMessage() : e.toString()));
            exit = 2;
        }
        System.exit(exit);
    }

    private boolean ausfuehren(String befehl, StringBuilder bericht) throws IOException {
        if (befehl.equals("reihenfolge")) {
            List<Aufzeichnung> laeufe = new ArrayList<>();
            for (Path ort : pfade("aufzeichnungen")) {
                laeufe.add(Aufzeichnung.lesen(ort));
            }
            Map<String, Aufzeichnung> allein = new TreeMap<>();
            for (String teil : angaben.containsKey("allein") ? angabe("allein").split(File.pathSeparator) : new String[0]) {
                int gleich = teil.indexOf('=');
                if (gleich < 1) {
                    throw new Befund("allein nennt je Testklasse <Testklasse>=<Aufzeichnung>");
                }
                allein.put(teil.substring(0, gleich), Aufzeichnung.lesen(Path.of(teil.substring(gleich + 1)).toAbsolutePath()));
            }
            return Reihenfolge.vergleichen(laeufe, allein, bericht);
        }
        Regelsatz regeln = Regelsatz.lesen(pfad("regelsatz"));
        Map<String, String> teile = Gegenwart.teile(regeln, pfade("dateien"));
        String ziel = angabe("ziel");
        if (befehl.equals("freigeben")) {
            Freigabe.schreiben(pfad("freigabe"), ziel, angabe("commit"), teile, regeln.grenzeZeit(), pfad("belege"));
            return true;
        }
        Path arbeit = pfad("arbeit");
        Path wurzel = pfad("wurzel").toRealPath();
        Path ablage = pfad("eintraege");
        List<Path> klassenpfad = new ArrayList<>();
        for (String eintrag : Files.readString(arbeit.resolve("klassenpfad")).strip().split(File.pathSeparator)) {
            klassenpfad.add(Path.of(eintrag));
        }
        Stand stand = Stand.bilden(wurzel, klassenpfad, pfade("compose"), pfade("schemata"));
        List<Aufzeichnung> aufzeichnungen = new ArrayList<>();
        Set<String> einrichtung = null;
        if (!befehl.equals("waehlen")) {
            einrichtung = new TreeSet<>();
            for (Path ort : pfade("aufzeichnungen")) {
                Aufzeichnung a = Aufzeichnung.lesen(ort);
                aufzeichnungen.add(a);
                umgebungGanz(stand, a);
                for (String[] feld : a.gemeinsam) {
                    if (feld[0].equals("EINRICHTUNG")) {
                        einrichtung.add(feld[1] + "\t" + feld[2]);
                    }
                }
            }
        }
        Gegenwart jetzt = new Gegenwart(stand, Vorgabe.lesen(arbeit.resolve("vorgabe")), Geheimnis.lesen(ablage),
            Gegenwart.fassung(teile), regeln.diensteFuerAlle(), einrichtung);
        jetzt.laufort = Laufort.lesen(arbeit.resolve("orte"), regeln.erzeugt(), Wechselnd.lesen(regeln.wechselnd(), wurzel));
        Auswahl auswahl = new Auswahl(ziel, arbeit, wurzel, jetzt, regeln.vorgaenger());
        try (Eintraege eintraege = Eintraege.oeffnen(ablage, ziel)) {
            switch (befehl) {
                case "waehlen" -> {
                    auswahl.waehlen(modus(), Freigabe.hindernis(pfad("freigabe"), ziel, teile, regeln.grenzeZeit()),
                        regeln.ausnahmen(), eintraege);
                    auswahl.berichten(null, bericht);
                }
                case "nachschau" -> auswahl.nachschau(aufzeichnungen, eintraege);
                case "abschliessen" -> {
                    return auswahl.abschliessen(new Auswahl.Lauf(angabe("lauf"), angabe("commit"), angabe("dienst"),
                        angabe("abbau"), pfade("ergebnisse"), angabe("beigaben").equals("-") ? null : pfad("beigaben")),
                        aufzeichnungen, eintraege, bericht);
                }
                default -> throw new Befund("unbekannter Befehl " + befehl);
            }
        }
        return true;
    }

    /** Die Auswahl kennt jede Datei, die nach der Aufzeichnung die Dienste bestimmt; sonst bliebe ihre Änderung unbemerkt. */
    private static void umgebungGanz(Stand stand, Aufzeichnung aufzeichnung) {
        if (aufzeichnung.stand == null) {
            return;
        }
        Set<String> fehlt = dateien(aufzeichnung.stand);
        fehlt.removeAll(dateien(stand));
        if (!fehlt.isEmpty()) {
            throw new Befund("compose nennt nicht, was nach der Aufzeichnung die Dienste bestimmt: " + String.join(", ", fehlt));
        }
    }

    private static Set<String> dateien(Stand stand) {
        Set<String> dateien = new TreeSet<>();
        stand.dienste.keySet().forEach(d -> dateien.add(d.substring(0, d.indexOf('\t'))));
        return dateien;
    }

    private Auswahl.Modus modus() {
        return switch (angabe("modus")) {
            case "auswahl" -> Auswahl.Modus.AUSWAHL;
            case "freigabelauf" -> Auswahl.Modus.FREIGABELAUF;
            case "voll" -> Auswahl.Modus.VOLL;
            case "aus" -> Auswahl.Modus.AUS;
            default -> throw new Befund("modus ist auswahl, freigabelauf, voll oder aus");
        };
    }

    private String angabe(String name) {
        String wert = angaben.get(name);
        if (wert == null || wert.isBlank() || wert.contains("\n") || wert.contains("\t")) {
            throw new Befund("Angabe " + name + " fehlt");
        }
        return wert;
    }

    private Path pfad(String name) {
        return Path.of(angabe(name)).toAbsolutePath();
    }

    private List<Path> pfade(String name) {
        String wert = angabe(name);
        return wert.equals("-") ? List.of()
            : Arrays.stream(wert.split(File.pathSeparator)).map(p -> Path.of(p).toAbsolutePath()).toList();
    }
}
