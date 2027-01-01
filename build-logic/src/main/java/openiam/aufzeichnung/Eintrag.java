package openiam.aufzeichnung;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Ein gespeichertes Ergebnis einer Testklasse mit dem Eingang, zu dem es gehört, dem Lauf und dem Commit, die es
 * beobachteten, der Prüfsumme des übersetzten Stands dieses Laufs ({@link Eintraege#stand}), den Fällen und Beigaben,
 * etwa einem Bericht, den die Testklasse schrieb. {@code alle}: In dem Lauf fuhr jede Testklasse des Ziels. Als Text
 * eine Zeile je Angabe, zuletzt die Prüfsumme; gespeichert gepackt.
 */
record Eintrag(String ziel, String klasse, Zustand zustand, String grund, String lauf, String commit, long zeit,
    long dauer, Map<String, String> faelle, Map<String, byte[]> beigaben, Vorlauf vorlauf, String stand, boolean alle,
    Eingang eingang) {

    /**
     * Die Testklassen, die in einem roten Lauf in derselben Gruppe vor dieser liefen, in ihrer Folge, und die
     * Prüfsumme des Arbeitsbaums. Ohne Vorgängerin leer.
     */
    record Vorlauf(List<String> klassen, String baum) {
        static final Vorlauf KEINER = new Vorlauf(List.of(), "-");
    }

    /** Allein {@code PASS} ist ein Ergebnis zum Übernehmen; die übrigen sagen, warum es keines gibt. */
    enum Zustand { PASS, ROT, WECHSELND, UEBERSPRUNGEN, UNGUELTIG }

    static final String FORMAT = "3";

    String dateiname() {
        return zustand.name().toLowerCase(java.util.Locale.ROOT) + "-" + eingang.summe() + ".gz";
    }

    byte[] packen() throws IOException {
        StringBuilder text = new StringBuilder("format\t" + FORMAT + "\n");
        text.append("ziel\t").append(ziel).append("\nklasse\t").append(klasse).append("\nzustand\t").append(zustand)
            .append("\ngrund\t").append(Text.einzeilig(grund)).append("\nlauf\t").append(lauf).append("\ncommit\t")
            .append(commit).append("\nzeit\t").append(zeit).append("\ndauer\t").append(dauer)
            .append("\nvorlauf\t").append(String.join(",", vorlauf.klassen())).append("\nbaum\t").append(vorlauf.baum())
            .append("\nstand\t").append(stand).append("\nalle\t").append(alle).append('\n');
        faelle.forEach((name, ergebnis) -> text.append("fall\t").append(name).append('\t').append(ergebnis).append('\n'));
        beigaben.forEach((name, inhalt) -> text.append("beigabe\t").append(name).append('\t')
            .append(Base64.getEncoder().encodeToString(inhalt)).append('\n'));
        eingang.angaben.forEach((angabe, wert) -> text.append("e\t").append(angabe).append('\t').append(wert).append('\n'));
        String summe = Text.summe(text.toString());
        text.append("summe\t").append(summe).append('\n');
        ByteArrayOutputStream ziel = new ByteArrayOutputStream();
        try (GZIPOutputStream gepackt = new GZIPOutputStream(ziel)) {
            gepackt.write(text.toString().getBytes(StandardCharsets.UTF_8));
        }
        return ziel.toByteArray();
    }

    /** Liest einen Eintrag; ein {@link Befund} nennt, warum er nicht gilt. */
    static Eintrag auspacken(byte[] bytes, String ziel, String klasse) {
        String text;
        try (GZIPInputStream ein = new GZIPInputStream(new ByteArrayInputStream(bytes))) {
            text = new String(ein.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new Befund("nicht lesbar");
        }
        int ende = text.lastIndexOf("summe\t");
        if (!text.startsWith("format\t")) {
            throw new Befund("kein Eintrag");
        }
        if (!text.startsWith("format\t" + FORMAT + "\n")) {
            throw new Befund("fremdes Format");
        }
        if (ende < 0 || !text.substring(ende).equals("summe\t" + Text.summe(text.substring(0, ende)) + "\n")) {
            throw new Befund("falsche Prüfsumme");
        }
        Map<String, String> kopf = new TreeMap<>();
        Map<String, String> faelle = new TreeMap<>();
        Map<String, byte[]> beigaben = new TreeMap<>();
        Map<String, String> angaben = new TreeMap<>();
        for (String zeile : text.substring(0, ende).split("\n")) {
            int erster = zeile.indexOf('\t');
            int letzter = zeile.lastIndexOf('\t');
            String art = erster < 0 ? zeile : zeile.substring(0, erster);
            String wert = zeile.substring(letzter + 1);
            switch (art) {
                case "fall" -> faelle.put(zeile.substring(erster + 1, letzter), wert);
                case "beigabe" -> beigaben.put(zeile.substring(erster + 1, letzter), Base64.getDecoder().decode(wert));
                case "e" -> angaben.put(zeile.substring(erster + 1, letzter), wert);
                default -> kopf.put(art, zeile.substring(erster + 1));
            }
        }
        if (!ziel.equals(kopf.get("ziel")) || !klasse.equals(kopf.get("klasse"))) {
            throw new Befund("gehört zu einer anderen Testklasse");
        }
        return new Eintrag(ziel, klasse, Zustand.valueOf(kopf.get("zustand")), kopf.get("grund"), kopf.get("lauf"),
            kopf.get("commit"), Long.parseLong(kopf.get("zeit")), Long.parseLong(kopf.get("dauer")), faelle, beigaben,
            new Vorlauf(kopf.get("vorlauf").isEmpty() ? List.of() : List.of(kopf.get("vorlauf").split(",")),
                kopf.get("baum")), kopf.get("stand"), kopf.get("alle").equals("true"), new Eingang(angaben));
    }
}
