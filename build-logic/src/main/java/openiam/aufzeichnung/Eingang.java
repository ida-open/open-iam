package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import openiam.aufzeichnung.Anlass.Ursache;

/**
 * Der Eingang einer Testklasse als Liste von Angaben mit Werten. Er steht für sich: Ob er noch gilt, sagt der Vergleich
 * mit der Gegenwart, ohne die Aufzeichnung oder den Stand, aus denen er kam. Eine Angabe ist Art und Gegenstand; der
 * Wert {@code -} heißt, dass es den Gegenstand nicht gab.
 */
final class Eingang {
    private static final String TAB = "\t";
    private static final String LAUF = "Ort erst im Lauf bekannt";
    private static final String VERSCHIEDEN = "Inhalt je Gruppe verschieden";
    /** Der Inhalt folgt aus Eingängen, die schon zählen; welche, nennt die Liste erzeugter Dateien. */
    private static final String ERZEUGT = "erzeugt";
    private static final String ANDERS = "gelesener Inhalt nicht mehr da";
    private static final String OHNE = "erzeugt ohne aufgezeichneten Eingang ";
    private static final String FREMD = "unbekannte Art der Aufzeichnung ";
    /** Kennzeichnet, was allein ein früherer bestandener Lauf benutzte. */
    private static final String FRUEHER = "FRUEHER" + TAB;
    private static final Set<String> SCHWANKEND = Set.of("METHODE", "AUFBAU", "METADATEN", "RESSOURCE", "AUSSEN",
        "VARIABLE", "UMGEBUNG", "BIBLIOTHEK", "ARCHIV", "EINRICHTUNG");
    /**
     * Angaben der JVM, die die Vorgabe nicht nennt, weil eine andere Angabe sie bestimmt: Name als Muster, dann welche.
     * Jede weitere, die weder hier noch in der Vorgabe steht, lässt die Testklasse fahren.
     */
    private static final Map<String, String> BESTIMMT = Map.of(
        "Systemeigenschaft java\\.(class\\.version|home|runtime\\.(name|version)|specification\\.(name|vendor|version"
            + "|maintenance\\.version)|vendor(\\.(url(\\.bug)?|version))?|version(\\.date)?"
            + "|vm\\.(name|info|vendor|version|specification\\.(name|vendor|version)))", "JDK",
        "Systemeigenschaft (jdk\\.debug|sun\\.(boot\\.library\\.path|io\\.unicode\\.encoding|java\\.launcher))", "JDK",
        "Systemeigenschaft (sun\\.(arch\\.data\\.model|cpu\\.endian)|(file|line|path)\\.separator)",
            "Betriebssystem und Architektur",
        "Systemeigenschaft ((native|stdin|stdout|stderr|sun\\.jnu|file)\\.encoding|user\\.(language|country|variant|script))",
            "JDK und Variablen LANG und LC_*",
        "Systemeigenschaft java\\.library\\.path", "JDK und Variablen LD_*",
        "Systemeigenschaft org\\.gradle\\.(internal\\.worker\\.tmpdir|native)", "Gradle",
        "Systemeigenschaft os\\.version", "keine: Die Version des Betriebssystemkerns zählt nicht",
        "Argument -Xshare:off", "keine: Es gehört zur Aufzeichnung");
    /** Setzt jede Shell je Aufruf anders; zählt allein, wenn der Testprozess sie beim Namen las. */
    private static final Set<String> SHELL = Set.of("PWD", "OLDPWD", "SHLVL", "_");

    /** Angabe, dann Wert. */
    final Map<String, String> angaben;

    Eingang(Map<String, String> angaben) {
        this.angaben = new TreeMap<>(angaben);
    }

    /** Prüfsumme über alles, was zählt; die Dateien des Build-Rahmens dienen allein dazu, eine Ursache zu nennen. */
    String summe() {
        StringBuilder text = new StringBuilder();
        angaben.forEach((angabe, wert) -> {
            if (!angabe.startsWith("RAHMEN" + TAB)) {
                text.append(angabe).append(TAB).append(wert).append('\n');
            }
        });
        return Text.summe(text.toString());
    }

    // --- Bilden -----------------------------------------------------------------------------------------------------

    /** Der Eingang der Testklasse aus einer gültigen Aufzeichnung, mit den Werten der Gegenwart. */
    static Eingang bilden(Aufzeichnung aufzeichnung, String klasse, Gegenwart jetzt, Path wurzel) throws IOException {
        Aufzeichnung.Inhalt inhalt = aufzeichnung.inhalte.get(klasse);
        Map<String, String> a = new TreeMap<>();
        inhalt.methoden.forEach((k, methoden) ->
            methoden.forEach(m -> a.put("METHODE" + TAB + k + TAB + m, jetzt.methode(k, m))));
        for (String k : inhalt.benutzt) {
            a.put("AUFBAU" + TAB + k, jetzt.aufbau(k));
            if (aufzeichnung.metadaten) {
                a.put("METADATEN" + TAB + k, jetzt.stand.metadaten.getOrDefault(k, "-"));
            }
        }
        for (String name : inhalt.ressourcen) {
            a.put("RESSOURCE" + TAB + name, jetzt.ressource(name));
            String andere = name.endsWith("/") ? name.substring(0, name.length() - 1) : name + "/";
            a.put("RESSOURCE" + TAB + andere, jetzt.ressource(andere));
        }
        inhalt.dateien.forEach(d -> a.put("DATEI" + TAB + d, "gelesen"));
        // Die Prüfsummen der Aufzeichnung tragen den Schlüssel neben ihrer Ablage.
        Geheimnis sonde = inhalt.aussen.isEmpty() ? null : Geheimnis.lesen(aufzeichnung.ort.toAbsolutePath().getParent());
        inhalt.aussen.forEach((n, gelesen) -> {
            String wert = aussen(n, jetzt, wurzel);
            // Hat die Testklasse einen anderen Inhalt gelesen, als nach dem Lauf da ist, belegt ihr PASS ihn nicht.
            a.put("AUSSEN" + TAB + n, unbekannt(wert) || wert.equals(ERZEUGT) || gelesen.equals(Set.of(aussen(n, sonde, jetzt, wurzel))) ? wert : ANDERS);
        });
        if (inhalt.kindFehlt) {
            a.put("KIND" + TAB + "weitere JVM", "fehlt");
        }
        gemeinsam(a, aufzeichnung.ort.resolve(aufzeichnung.klassen.get(klasse)).resolve("gemeinsam.tsv"), jetzt, wurzel);
        for (String n : inhalt.aussen.keySet()) {
            String fehlt = a.get("AUSSEN" + TAB + n).equals(ERZEUGT) ? jetzt.laufort.fehlt(pfad(n), a) : null;
            if (fehlt != null) {
                a.put("AUSSEN" + TAB + n, OHNE + fehlt);
            }
        }
        return new Eingang(a);
    }

    /**
     * Der Inhalt einer Datei, die kein Stand nennt; {@code genannt} ist Art und Pfad. Die Art bestimmt wie in der Sonde,
     * was vom Inhalt zählt. Steht im Pfad ein Ersatz für einen Wert des Laufs, den er nicht vorher nannte, ist der Ort
     * nicht bekannt. Nennt der Lauf mehrere Orte, zählt der Inhalt, wenn er an allen derselbe ist.
     */
    private static String aussen(String genannt, Gegenwart jetzt, Path wurzel) {
        return aussen(genannt, jetzt.geheimnis, jetzt, wurzel);
    }

    private static String aussen(String genannt, Geheimnis schluessel, Gegenwart jetzt, Path wurzel) {
        String art = genannt.substring(0, genannt.indexOf(' '));
        if (jetzt.laufort.erzeugt(pfad(genannt))) {
            return ERZEUGT;
        }
        Set<String> inhalte = new TreeSet<>();
        for (String kandidat : jetzt.laufort.orte(pfad(genannt))) {
            Path ort = jetzt.ort(kandidat, wurzel);
            if (ort.toString().contains("<")) {
                return LAUF;
            }
            inhalte.add(switch (art) {
                case "Datei", "Programm" -> schluessel.inhalt(ort, text -> jetzt.laufort.zaehlt(pfad(genannt), text));
                case "Archiv" -> schluessel.archiv(ort);
                case "Klassenpfad" -> schluessel.archiv(ort, true);
                case "Abfrage", "Größe", "Ort" ->
                    schluessel.antwort(art, ort, text -> jetzt.laufort.genannt(pfad(genannt), text, wurzel));
                default -> FREMD + art;
            });
        }
        return inhalte.size() == 1 ? inhalte.iterator().next() : VERSCHIEDEN;
    }

    private static String pfad(String genannt) {
        return genannt.substring(genannt.indexOf(' ') + 1);
    }

    /** Ob der Wert einer Datei sagt, dass ihr Inhalt nicht feststeht; eine solche Testklasse fährt immer. */
    private static boolean unbekannt(String wert) {
        return wert.equals(LAUF) || wert.equals(VERSCHIEDEN) || wert.equals(ANDERS) || wert.startsWith(OHNE)
            || wert.startsWith(FREMD);
    }

    /**
     * Ergänzt, was frühere bestandene Läufe der Testklasse selbst benutzten und dieser nicht, mit den Werten der
     * Gegenwart. Arbeit im Hintergrund erreicht nicht in jedem Lauf dieselben Methoden, und einem Lauf mit Auswahl fehlt,
     * was die übernommenen Testklassen zum gemeinsamen Eingang beitrugen. Übernommenes eines früheren
     * Eintrags zählt nicht weiter; so endet die Angabe mit dem Eintrag, der sie beobachtet hat.
     */
    Eingang vereinigen(List<Eingang> fruehere, Gegenwart jetzt, Path wurzel) {
        Map<String, String> a = new TreeMap<>(angaben);
        for (Eingang frueher : fruehere) {
            for (String angabe : frueher.angaben.keySet()) {
                String[] teil = angabe.split(TAB, -1);
                if (!SCHWANKEND.contains(teil[0]) || angaben.containsKey(angabe)) {
                    continue;
                }
                String wert = wert(teil, jetzt, wurzel);
                // Eine gelöschte Methode erreicht kein Lauf mehr.
                if (!teil[0].equals("METHODE") || !wert.equals("-")) {
                    a.put(FRUEHER + angabe, wert);
                }
            }
        }
        return new Eingang(a);
    }

    /** Wie viele Methoden allein ein früherer Lauf erreichte. */
    long fruehereMethoden() {
        return angaben.keySet().stream().filter(k -> k.startsWith(FRUEHER + "METHODE" + TAB)).count();
    }

    /**
     * Was allein {@code andere} bestandene Läufe der Testklasse selbst benutzten und sich seit dem Lauf dieses Eintrags
     * geändert hat; {@code damals} ist dessen übersetzter Stand. Ob es vom Wert in einem anderen Eintrag abweicht,
     * zählt nicht: Der kann aus einem anderen Zweig stammen. Den früheren Wert einer Datei außerhalb des Arbeitsbaums
     * kennt kein Stand; sie zählt als geändert.
     */
    List<Ursache> seither(List<Eingang> andere, Gegenwart damals, Gegenwart jetzt, Path wurzel) {
        List<Ursache> ursachen = new ArrayList<>();
        Set<String> gesehen = new TreeSet<>();
        for (Eingang anderer : andere) {
            for (String angabe : anderer.angaben.keySet()) {
                String[] teil = angabe.split(TAB, -1);
                if (!SCHWANKEND.contains(teil[0]) || angaben.containsKey(angabe) || angaben.containsKey(FRUEHER + angabe)
                    || !gesehen.add(angabe)) {
                    continue;
                }
                String genannt = teil[1].replace('/', '.');
                switch (teil[0]) {
                    case "METHODE" -> melden(ursachen, Grund.METHODE, genannt + "." + teil[2],
                        damals.methode(teil[1], teil[2]), jetzt.methode(teil[1], teil[2]), "-");
                    case "AUFBAU" -> melden(ursachen, Grund.AUFBAU, genannt, damals.aufbau(teil[1]), jetzt.aufbau(teil[1]), "-");
                    case "METADATEN" -> melden(ursachen, Grund.AUFBAU, genannt + ": kotlin.Metadata",
                        damals.stand.metadaten.getOrDefault(teil[1], "-"),
                        jetzt.stand.metadaten.getOrDefault(teil[1], "-"), "-");
                    case "RESSOURCE" -> melden(ursachen, Grund.RESSOURCE, teil[1], damals.ressource(teil[1]),
                        jetzt.ressource(teil[1]), jetzt.quelle(teil[1]));
                    case "AUSSEN" -> melden(ursachen, Grund.RESSOURCE, teil[1], "unbekannt",
                        aussen(teil[1], jetzt, wurzel).equals(ERZEUGT) ? "unbekannt" : "jetzt", "-");
                    case "BIBLIOTHEK" -> melden(ursachen, Grund.BIBLIOTHEK, teil[1], damals.bibliothek(teil[1]),
                        jetzt.bibliothek(teil[1]), rahmen(jetzt));
                    // Den früheren Wert kennt kein Stand; er stammt aus dem anderen Eintrag.
                    case "VARIABLE" -> melden(ursachen, Grund.UMGEBUNG, teil[1], anderer.angaben.get(angabe),
                        variable(teil[1], jetzt), rahmen(jetzt));
                    case "ARCHIV" -> melden(ursachen, Grund.BIBLIOTHEK, teil[1], anderer.angaben.get(angabe),
                        jetzt.geheimnis.archiv(jetzt.ort(teil[1], wurzel)), rahmen(jetzt));
                    // Die Einrichtung vergleicht die Nachschau; die ganze Umgebung steht je Variable da.
                    case "EINRICHTUNG", "UMGEBUNG" -> { }
                    default -> throw new Befund("keine schwankende Angabe " + teil[0]);
                }
            }
        }
        return ursachen;
    }

    private static String wert(String[] teil, Gegenwart jetzt, Path wurzel) {
        return switch (teil[0]) {
            case "METHODE" -> jetzt.methode(teil[1], teil[2]);
            case "AUFBAU" -> jetzt.aufbau(teil[1]);
            case "METADATEN" -> jetzt.stand.metadaten.getOrDefault(teil[1], "-");
            case "AUSSEN" -> aussen(teil[1], jetzt, wurzel);
            case "RESSOURCE" -> jetzt.ressource(teil[1]);
            case "VARIABLE" -> variable(teil[1], jetzt);
            case "BIBLIOTHEK" -> jetzt.bibliothek(teil[1]);
            case "ARCHIV" -> jetzt.geheimnis.archiv(jetzt.ort(teil[1], wurzel));
            case "UMGEBUNG" -> "gelesen";
            case "EINRICHTUNG" -> "aufgerufen";
            default -> throw new Befund("keine schwankende Angabe " + teil[0]);
        };
    }

    /** Ohne Aufzeichnung ist der ganze Stand der Eingang. */
    static Eingang ganz(Gegenwart jetzt) {
        Map<String, String> a = new TreeMap<>();
        a.put("STAND" + TAB + "ganz", standsumme(jetzt));
        vorgabe(a, jetzt);
        return new Eingang(a);
    }

    private static String standsumme(Gegenwart jetzt) {
        return Text.summe(String.join("\n", jetzt.stand.zeilen()));
    }

    private static void vorgabe(Map<String, String> a, Gegenwart jetzt) {
        a.put("FASSUNG" + TAB + "Sonde und Auswertung", jetzt.fassung);
        a.put("REGEL" + TAB + "Geltung der Diensteinträge", regel(jetzt));
        jetzt.vorgabe.jvm.forEach((name, wert) -> a.put("JVM" + TAB + name, wert));
        jetzt.vorgabe.variablen.forEach((name, v) -> {
            if (v.muster()) {
                a.put("VARIABLE" + TAB + name, v.wert());
            }
        });
    }

    private static String regel(Gegenwart jetzt) {
        return jetzt.diensteFuerAlle ? "alle" : "benutzt";
    }

    private static void gemeinsam(Map<String, String> a, Path datei, Gegenwart jetzt, Path wurzel) throws IOException {
        vorgabe(a, jetzt);
        jetzt.fuerAlle().forEach((name, wert) -> a.put("FUERALLE" + TAB + name, wert));
        jetzt.stand.schema.forEach((name, tabellen) ->
            tabellen.forEach((tabelle, wert) -> a.put("SCHEMA" + TAB + name + TAB + tabelle, wert)));
        a.put("KLASSENPFAD" + TAB + "Reihenfolge", String.join("|", jetzt.stand.klassenpfad));
        jetzt.archive().forEach((name, wert) -> a.put("ARCHIVNAMEN" + TAB + name, wert));
        jetzt.fremdklassen().forEach((name, wert) -> a.put("FREMDKLASSE" + TAB + name, wert));
        jetzt.stand.dienste.forEach((name, wert) -> {
            a.put("DIENST" + TAB + name, wert);
            String[] teil = name.split(TAB, -1);
            if (teil[1].equals(Stand.UMGEBUNG)) {
                variable(a, teil[2], jetzt);
            }
        });
        jetzt.stand.rahmen.forEach((name, wert) -> a.put("RAHMEN" + TAB + name, wert));
        boolean ganz = false;
        for (String zeile : Files.readAllLines(datei)) {
            String[] feld = zeile.split(TAB, -1);
            switch (feld[0]) {
                case "BIBLIOTHEK" -> {
                    if (feld[2].equals("geladen")) {
                        String name = Stand.ohneVersion(feld[1]);
                        a.put("BIBLIOTHEK" + TAB + name, jetzt.bibliothek(name));
                    } else if (!feld[2].endsWith("temporaer")) {
                        // Ein Archiv neben dem Klassenpfad steht mit Ort und Summe da; der Ort genügt zum Nachrechnen.
                        int ende = feld[2].lastIndexOf(' ');
                        String ort = ende < 0 ? feld[2] : feld[2].substring(0, ende);
                        a.put("ARCHIV" + TAB + ort, jetzt.geheimnis.archiv(jetzt.ort(ort, wurzel)));
                    }
                }
                case "VARIABLE" -> {
                    switch (feld[3]) {
                        case "gelesen", "muster" -> variable(a, feld[1], jetzt);
                        // Niemand las sie, und weder JDK noch C-Bibliothek noch ein Dienst kennt den Namen.
                        case "frei" -> { }
                        default -> a.put("FREMD" + TAB + "Variable " + feld[1] + ": " + feld[3], "aufgezeichnet");
                    }
                }
                case "UMGEBUNG" -> {
                    // Den Wert in einer weiteren JVM setzt der Testcode; er zählt mit dessen Methode.
                    if (!feld[1].startsWith("weitere JVM ")) {
                        throw new Befund("gemeinsam.tsv: unbekannte Angabe UMGEBUNG " + feld[1]);
                    }
                }
                case "EINRICHTUNG" -> a.put(String.join(TAB, feld[0], feld[1], feld[2]), "aufgerufen");
                case "umgebung" -> ganz = feld[1].equals("ganz");
                case "JVM" -> {
                    if (!jetzt.vorgabe.jvm.containsKey(feld[1]) && BESTIMMT.keySet().stream().noneMatch(feld[1]::matches)) {
                        a.put("FREMD" + TAB + feld[1], "aufgezeichnet");
                    }
                }
                // metadaten: schaltet METADATEN je benutzter Klasse; fehler: macht die Aufzeichnung ungültig;
                // schluessel: nennt den Schlüssel der Prüfsummen, keinen Eingang.
                case "metadaten", "fehler", "schluessel" -> { }
                default -> a.put("FREMD" + TAB + feld[0], "aufgezeichnet");
            }
        }
        if (ganz) {
            a.put("UMGEBUNG" + TAB + "ganz", "gelesen");
            jetzt.vorgabe.variablen.keySet().stream().filter(n -> !SHELL.contains(n)).forEach(n -> variable(a, n, jetzt));
        }
    }

    private static void variable(Map<String, String> a, String name, Gegenwart jetzt) {
        a.put("VARIABLE" + TAB + name, variable(name, jetzt));
    }

    private static String variable(String name, Gegenwart jetzt) {
        Vorgabe.Variable v = jetzt.vorgabe.variablen.get(name);
        return v == null ? "-" : v.wert();
    }

    /** Ob dieser Lauf oder ein früherer bestandener die Angabe beobachtet hat. */
    private boolean nennt(String angabe) {
        return angaben.containsKey(angabe) || angaben.containsKey(FRUEHER + angabe);
    }

    // --- Vergleichen ------------------------------------------------------------------------------------------------

    /** Warum der Eingang nicht mehr gilt, je Gegenstand ein Grund; leer, wenn er gilt. */
    List<Ursache> unterschied(Gegenwart jetzt, Path wurzel) {
        List<Ursache> ursachen = new ArrayList<>();
        Set<String> schemata = schemaUnterschied(jetzt, ursachen);
        angaben.forEach((genannt, wert) -> {
            String angabe = genannt.startsWith(FRUEHER) ? genannt.substring(FRUEHER.length()) : genannt;
            String[] teil = angabe.split(TAB, -1);
            String gegenstand = teil[1];
            switch (teil[0]) {
                case "METHODE" -> melden(ursachen, Grund.METHODE, gegenstand.replace('/', '.') + "." + teil[2], wert,
                    jetzt.methode(gegenstand, teil[2]), "-");
                case "AUFBAU" -> melden(ursachen, Grund.AUFBAU, gegenstand.replace('/', '.'), wert,
                    jetzt.aufbau(gegenstand), "-");
                case "METADATEN" -> {
                    if (jetzt.aufbau(gegenstand).equals(angaben.getOrDefault("AUFBAU" + TAB + gegenstand,
                        angaben.get(FRUEHER + "AUFBAU" + TAB + gegenstand)))) {
                        melden(ursachen, Grund.AUFBAU, gegenstand.replace('/', '.') + ": kotlin.Metadata", wert,
                            jetzt.stand.metadaten.getOrDefault(gegenstand, "-"), "-");
                    }
                }
                case "RESSOURCE" -> {
                    if (!schemata.contains(gegenstand) && !jetzt.fuerAlle(gegenstand)) {
                        melden(ursachen, Grund.RESSOURCE, gegenstand, wert, jetzt.ressource(gegenstand),
                            jetzt.quelle(gegenstand));
                    }
                }
                case "DATEI" -> ursachen.add(new Ursache(Grund.DATEI, "liest " + gegenstand, gegenstand));
                case "KIND" -> ursachen.add(new Ursache(Grund.KIND_UNVOLLSTAENDIG,
                    "Trefferdatei einer weiteren JVM fehlt", "-"));
                case "FREMD" -> ursachen.add(new Ursache(Grund.UNGUELTIG,
                    gegenstand + ": aufgezeichnet, aber ohne Vergleich", "-"));
                case "STAND" -> melden(ursachen, Grund.METHODE, "übersetzter Stand", wert, standsumme(jetzt), "-");
                case "FASSUNG" -> melden(ursachen, Grund.UNGUELTIG, gegenstand, wert, jetzt.fassung, "-");
                case "BIBLIOTHEK" -> {
                    String neu = jetzt.bibliothek(gegenstand);
                    if (!neu.equals(wert)) {
                        ursachen.add(new Ursache(Grund.BIBLIOTHEK, namen(wert) + " -> " + namen(neu), rahmen(jetzt)));
                    }
                }
                case "ARCHIV" -> melden(ursachen, Grund.BIBLIOTHEK, gegenstand, wert,
                    jetzt.geheimnis.archiv(jetzt.ort(gegenstand, wurzel)), rahmen(jetzt));
                case "REGEL" -> melden(ursachen, Grund.UNGUELTIG, gegenstand, wert, regel(jetzt), "-");
                case "KLASSENPFAD" -> {
                    List<String> alt = List.of(wert.split("\\|"));
                    List<String> neu = jetzt.stand.klassenpfad;
                    if (!alt.stream().filter(neu::contains).toList().equals(neu.stream().filter(alt::contains).toList())) {
                        ursachen.add(new Ursache(Grund.JVM, "Reihenfolge des Klassenpfads", rahmen(jetzt)));
                    }
                }
                case "VARIABLE" ->
                    melden(ursachen, Grund.UMGEBUNG, gegenstand, wert, variable(gegenstand, jetzt), rahmen(jetzt));
                case "AUSSEN" -> {
                    if (unbekannt(wert)) {
                        ursachen.add(new Ursache(Grund.UNGUELTIG, gegenstand + ": " + wert, "-"));
                    } else {
                        melden(ursachen, Grund.RESSOURCE, gegenstand, wert, aussen(gegenstand, jetzt, wurzel), "-");
                    }
                }
                // Mengen vergleicht menge() in beide Richtungen; der Rahmen nennt allein die Ursache.
                case "FUERALLE", "ARCHIVNAMEN", "FREMDKLASSE", "SCHEMA", "DIENST", "JVM", "EINRICHTUNG", "RAHMEN", "UMGEBUNG" -> { }
                default -> throw new Befund("nicht zuzuordnender Unterschied " + angabe.replace('\t', ' '));
            }
        });
        if (!angaben.containsKey("STAND" + TAB + "ganz")) {
            menge("FUERALLE", jetzt.fuerAlle(), (name, alt, neu) -> {
                if (!schemata.contains(name)) {
                    melden(ursachen, Grund.RESSOURCE, name, alt, neu, jetzt.quelle(name));
                }
            });
            menge("ARCHIVNAMEN", jetzt.archive(), (name, alt, neu) ->
                melden(ursachen, Grund.BIBLIOTHEK, name + ": Klassennamen", alt, neu, rahmen(jetzt)));
            menge("FREMDKLASSE", jetzt.fremdklassen(), (name, alt, neu) ->
                melden(ursachen, Grund.RESSOURCE, name, alt, neu, jetzt.quelle(name)));
            menge("DIENST", jetzt.stand.dienste, (name, alt, neu) -> {
                String[] teil = name.split(TAB, -1);
                melden(ursachen, Grund.DIENST, teil[1] + " " + teil[2], alt, neu, teil[0]);
            });
        }
        menge("JVM", jetzt.vorgabe.jvm, (name, alt, neu) -> melden(ursachen, Grund.JVM, name, alt, neu, rahmen(jetzt)));
        boolean ganz = nennt("UMGEBUNG" + TAB + "ganz");
        jetzt.vorgabe.variablen.forEach((name, v) -> {
            if (!nennt("VARIABLE" + TAB + name) && (v.muster() || ganz && !SHELL.contains(name))) {
                melden(ursachen, Grund.UMGEBUNG, name, "-", v.wert(), rahmen(jetzt));
            }
        });
        einrichtung(jetzt, ursachen);
        return ursachen;
    }

    /**
     * Was die Einrichtung dieses Laufs aufruft und die des Eintrags nicht. Ein Aufruf, der fehlt, ist keine Ursache: Ihn
     * kann eine Testklasse auslösen, die in diesem Lauf nicht fuhr. Ein geänderter Aufruf ist auch ein neuer.
     */
    private void einrichtung(Gegenwart jetzt, List<Ursache> ursachen) {
        String art = "EINRICHTUNG" + TAB;
        if (jetzt.einrichtung == null || angaben.keySet().stream().noneMatch(k -> k.startsWith(art))) {
            return;
        }
        jetzt.einrichtung.stream().filter(k -> !nennt(art + k)).sorted().forEach(name -> {
            String[] teil = name.split(TAB, -1);
            melden(ursachen, Grund.EINRICHTUNG, teil[1], "-", "aufgerufen", teil[0]);
        });
    }

    /** Je Tabelle eine Ursache; die Rückgabe nennt die Dateien, deren Änderung damit benannt ist. */
    private Set<String> schemaUnterschied(Gegenwart jetzt, List<Ursache> ursachen) {
        Map<String, Map<String, String>> alt = new TreeMap<>();
        angaben.forEach((angabe, wert) -> {
            if (angabe.startsWith("SCHEMA" + TAB)) {
                String[] teil = angabe.split(TAB, -1);
                alt.computeIfAbsent(teil[1], k -> new TreeMap<>()).put(teil[2], wert);
            }
        });
        Set<String> benannt = new TreeSet<>();
        alt.forEach((datei, tabellen) -> {
            Map<String, String> neu = jetzt.stand.schema.get(datei);
            if (neu == null || neu.equals(tabellen)) {
                return;
            }
            benannt.add(datei);
            Set<String> namen = new TreeSet<>(tabellen.keySet());
            namen.addAll(neu.keySet());
            namen.forEach(t -> melden(ursachen, Grund.SCHEMA, "Tabelle " + t, tabellen.getOrDefault(t, "-"),
                neu.getOrDefault(t, "-"), jetzt.quelle(datei)));
        });
        return benannt;
    }

    private interface Ziel {
        void melden(String name, String alt, String neu);
    }

    private void menge(String art, Map<String, String> neu, Ziel ziel) {
        Set<String> namen = new TreeSet<>(neu.keySet());
        angaben.keySet().stream().filter(k -> k.startsWith(art + TAB)).forEach(k -> namen.add(k.substring(art.length() + 1)));
        for (String name : namen) {
            ziel.melden(name, angaben.getOrDefault(art + TAB + name, "-"), neu.getOrDefault(name, "-"));
        }
    }

    private static void melden(List<Ursache> ursachen, Grund grund, String gegenstand, String alt, String neu,
        String datei) {
        if (!alt.equals(neu)) {
            Ursache ursache = new Ursache(grund, gegenstand
                + (alt.equals("-") ? " neu" : neu.equals("-") ? " entfallen" : " geändert"), datei);
            if (!ursachen.contains(ursache)) {
                ursachen.add(ursache);
            }
        }
    }

    private static String namen(String bibliotheken) {
        return bibliotheken.equals("-") ? "fehlt" : bibliotheken.replaceAll(" [0-9a-f]{64}", "");
    }

    /** Die geänderten Dateien des Build-Rahmens; aus einer von ihnen kommt ein anderer gemeinsamer Wert. */
    private String rahmen(Gegenwart jetzt) {
        List<String> dateien = new ArrayList<>();
        menge("RAHMEN", jetzt.stand.rahmen, (name, alt, neu) -> {
            if (!alt.equals(neu)) {
                dateien.add(name);
            }
        });
        return dateien.isEmpty() ? "(Aufruf; keine Datei des Build-Rahmens geändert)" : String.join(",", dateien);
    }
}
