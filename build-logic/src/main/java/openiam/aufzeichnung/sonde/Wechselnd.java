package openiam.aufzeichnung.sonde;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Die Werte einer Einheit, die je Lauf anders sind. Je Zeile der Liste, durch Tabulator getrennt: Name, Regel, Muster,
 * Ersatz und Grund.
 *
 * <ul>
 * <li>{@code teil}: Im Wert der Variable, Eigenschaft oder Zuweisung {@code Name} steht der Ersatz für jeden Treffer des
 * Musters. {@code *} nennt jeden Wert, jeden Pfad und jedes Argument; {@code Datei <Pfad>} nennt den Inhalt einer Datei,
 * mit dem Pfad, den die Aufzeichnung zeigt.
 * <li>{@code wert}: Der ganze Wert der Variable oder Eigenschaft {@code Name} folgt dem Muster; wo er vorkommt, auch in
 * anderen Werten, steht der Ersatz. Die Konfiguration einer weiteren JVM nennt ihn lesbar, ein Geheimnis steht deshalb
 * unter {@code teil}.
 * <li>{@code verzeichnis}: wie {@code wert}; eine Datei darin zählt mit ihrem Inhalt und dem Pfad hinter dem Ersatz.
 * <li>{@code gesetzt}: Statt des Werts von {@code Name} steht der Ersatz; ein leerer Wert bleibt leer. Das Muster ist
 * {@code -}.
 * <li>{@code pfade}: Der Wert von {@code Name} ist eine Liste von Pfaden, getrennt durch Doppelpunkt oder Komma. Für
 * einen Pfad außerhalb des Arbeitsbaums steht der Ersatz mit dem Namen der Datei. Das Muster ist {@code -}.
 * </ul>
 *
 * Ein Name, der ein Geheimnis benennt, steht nicht unter {@code wert}; {@code make aufzeichnung-werte-check} hält das in
 * {@code make gates}.
 *
 * Was das Muster nicht trifft, zählt mit seinem rohen Wert. Ein Muster, das leeren oder beliebigen Text trifft, ist
 * ungültig.
 */
public final class Wechselnd {
    private static final List<String> BELIEBIG = List.of("", "x", "1", "jdbc:x://rechner/Name_1?a=b", "Ä ß/#: %\n");
    private static final Pattern ERSATZ = Pattern.compile("<[a-z][a-z0-9-]*>");
    private static final int FELDER = 5;
    private static final List<String> REGELN = List.of("teil", "wert", "verzeichnis", "gesetzt", "pfade");
    /** Regeln ohne Muster. */
    private static final List<String> OHNE_MUSTER = List.of("gesetzt", "pfade");
    private static final Pattern GEHEIM =
        Pattern.compile("PASSWOR[DT]|PASSWD|KENNWORT|SECRET|GEHEIM|TOKEN|CREDENTIAL|KEY|SCHLUESSEL");
    private static final Pattern EINTRAG = Pattern.compile("[^:,]+");

    private record Regel(String name, String art, Pattern muster, String ersatz) {
    }

    /** Ein Wert dieses Laufs, den eine Regel {@code wert} oder {@code verzeichnis} ersetzt. */
    private record Fund(String wert, String ersatz, boolean verzeichnis) {
    }

    private final List<Regel> regeln = new ArrayList<>();
    private final String wurzel;
    private volatile List<Fund> funde = List.of();

    private Wechselnd(Path wurzel) {
        this.wurzel = wurzel.toString();
    }

    /** Prüft jede genannte Liste. Exit 2 nennt Liste, Zeile und Grund. */
    public static void main(String[] listen) throws IOException {
        for (String liste : listen) {
            try {
                lesen(Path.of(liste), Path.of("/"));
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
                System.exit(2);
            }
        }
    }

    /**
     * Liest die Liste; ohne Liste ist allein der Name des Compose-Projekts der Integration wechselnd. {@code wurzel} ist
     * der Arbeitsbaum.
     */
    public static Wechselnd lesen(Path liste, Path wurzel) throws IOException {
        Wechselnd wechselnd = new Wechselnd(wurzel);
        if (liste == null) {
            wechselnd.regeln.add(new Regel("openiam.integration.composeProjekt", "wert", Pattern.compile("(?s).+"),
                "<compose-projekt>"));
            return wechselnd;
        }
        Map<String, Integer> gesehen = new TreeMap<>();
        int nummer = 0;
        for (String zeile : Files.readAllLines(liste)) {
            nummer++;
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String stelle = liste.getFileName() + ":" + nummer + ": ";
            String[] feld = zeile.split("\t", -1);
            if (feld.length != FELDER || feld[0].isBlank() || feld[4].isBlank()) {
                throw new IllegalArgumentException(stelle + "erwartet Name, Regel, Muster, Ersatz und Grund");
            }
            if (!REGELN.contains(feld[1])) {
                throw new IllegalArgumentException(stelle + "unbekannte Regel '" + feld[1] + "'");
            }
            if (!feld[1].equals("teil") && (feld[0].equals("*") || feld[0].startsWith("Datei "))) {
                throw new IllegalArgumentException(stelle + "die Regel " + feld[1] + " braucht einen Namen");
            }
            if (feld[1].equals("wert") && geheim(feld[0])) {
                throw new IllegalArgumentException(stelle + feld[0] + " benennt ein Geheimnis; die Regel wert nennt den Wert"
                    + " einer weiteren JVM lesbar");
            }
            if (!ERSATZ.matcher(feld[3]).matches()) {
                throw new IllegalArgumentException(stelle + "der Ersatz '" + feld[3] + "' hat nicht die Form <name>");
            }
            if (gesehen.put(feld[0] + "\t" + feld[1] + "\t" + feld[2], nummer) != null) {
                throw new IllegalArgumentException(stelle + "doppelte Zeile");
            }
            boolean ohne = OHNE_MUSTER.contains(feld[1]);
            if (ohne && !feld[2].equals("-")) {
                throw new IllegalArgumentException(stelle + "die Regel " + feld[1] + " hat als Muster allein -");
            }
            wechselnd.regeln.add(new Regel(feld[0], feld[1], ohne ? null : muster(feld[2], stelle), feld[3]));
        }
        return wechselnd;
    }

    /** Der Name des Produkts Keycloak benennt kein Geheimnis. */
    private static boolean geheim(String name) {
        return GEHEIM.matcher(name.toUpperCase(java.util.Locale.ROOT).replace("KEYCLOAK", "")).find();
    }

    private static Pattern muster(String text, String stelle) {
        Pattern muster;
        try {
            muster = Pattern.compile(text);
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException(stelle + "das Muster ist ungültig");
        }
        if (muster.matcher("").find() || BELIEBIG.stream().filter(b -> muster.matcher(b).matches()).count() > 1) {
            throw new IllegalArgumentException(stelle + "das Muster trifft beliebigen Text");
        }
        return muster;
    }

    /** Merkt die heutigen Werte der Namen mit {@code wert} und {@code verzeichnis}; frühere gelten weiter. */
    public void merken(UnaryOperator<String> eigenschaft, UnaryOperator<String> umgebung) {
        for (Regel regel : regeln) {
            if (regel.art().equals("wert") || regel.art().equals("verzeichnis")) {
                for (String wert : new String[] {eigenschaft.apply(regel.name()), umgebung.apply(regel.name())}) {
                    if (wert != null && regel.muster().matcher(wert).matches()) {
                        merken(wert, regel.ersatz(), regel.art().equals("verzeichnis"));
                    }
                }
            }
        }
    }

    private void merken(String wert, String ersatz, boolean verzeichnis) {
        Fund fund = new Fund(verzeichnis && wert.endsWith("/") && wert.length() > 1
            ? wert.substring(0, wert.length() - 1) : wert, ersatz, verzeichnis);
        if (funde.contains(fund)) {
            return;
        }
        synchronized (this) {
            List<Fund> neu = new ArrayList<>(funde);
            if (!neu.contains(fund)) {
                neu.add(fund);
                // Der längste zuerst: Ein Wert kann Teil eines anderen sein.
                neu.sort(Comparator.comparing((Fund f) -> -f.wert().length()).thenComparing(Fund::wert)
                    .thenComparing(Fund::ersatz));
                funde = List.copyOf(neu);
            }
        }
    }

    /** Der Wert von {@code name}, wie er zählt; {@code name} ist leer, wenn der Text keinen hat. */
    public String anwenden(String name, String wert) {
        String ergebnis = wert;
        for (Regel regel : regeln) {
            if (regel.name().equals(name)) {
                ergebnis = switch (regel.art()) {
                    case "teil" -> ersetzen(regel, ergebnis);
                    case "gesetzt" -> ergebnis.isEmpty() ? "" : regel.ersatz();
                    case "pfade" -> pfade(regel, ergebnis);
                    default -> ergebnis;
                };
            }
        }
        for (Fund fund : funde) {
            ergebnis = ergebnis.replace(fund.wert(), fund.ersatz());
        }
        for (Regel regel : regeln) {
            if (regel.name().equals("*")) {
                ergebnis = ersetzen(regel, ergebnis);
            }
        }
        return ergebnis;
    }

    /** Der Inhalt einer Datei, wie er zählt; allein Regeln mit genau diesem Namen wirken auf ihn. */
    String inhalt(String name, String text) {
        String ergebnis = text;
        for (Regel regel : regeln) {
            if (regel.name().equals(name)) {
                ergebnis = ersetzen(regel, ergebnis);
            }
        }
        return ergebnis;
    }

    private String pfade(Regel regel, String wert) {
        return EINTRAG.matcher(wert).replaceAll(treffer -> {
            String pfad = treffer.group();
            boolean fremd = pfad.startsWith("/") && !pfad.equals(wurzel) && !pfad.startsWith(wurzel + "/");
            return Matcher.quoteReplacement(fremd ? regel.ersatz() + pfad.substring(pfad.lastIndexOf('/')) : pfad);
        });
    }

    private static String ersetzen(Regel regel, String wert) {
        return regel.muster().matcher(wert).replaceAll(Matcher.quoteReplacement(regel.ersatz()));
    }

    /** Ob {@code pfad} in einem Verzeichnis dieses Laufs liegt, dessen Dateien zählen. */
    boolean imVerzeichnis(String pfad) {
        for (Fund fund : funde) {
            if (fund.verzeichnis() && pfad.startsWith(fund.wert())
                && (pfad.length() == fund.wert().length() || pfad.charAt(fund.wert().length()) == '/')) {
                return true;
            }
        }
        return false;
    }

    /** Für die Konfiguration einer weiteren JVM: die Werte dieser. */
    Map<String, String> weitergeben() {
        Map<String, String> angaben = new TreeMap<>();
        int nummer = 0;
        for (Fund fund : funde) {
            angaben.put("wechselnd." + nummer++, (fund.verzeichnis() ? "v" : "w") + fund.ersatz() + fund.wert());
        }
        return angaben;
    }

    void uebernehmen(String angabe) {
        int ende = angabe.indexOf('>') + 1;
        merken(angabe.substring(ende), angabe.substring(1, ende), angabe.charAt(0) == 'v');
    }
}
