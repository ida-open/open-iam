package openiam.aufzeichnung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import openiam.aufzeichnung.Anlass.Ursache;
import openiam.aufzeichnung.Eintrag.Zustand;

/**
 * Entscheidet je Testklasse eines Ziels, ob sie fährt oder ihr gespeichertes Ergebnis gilt, und schreibt nach dem Lauf
 * die Einträge. Gespeichert wird zwischen den Schritten allein im Arbeitsverzeichnis des Laufs:
 *
 * <ul>
 * <li>{@code auswahl.tsv}: je Testklasse {@code gelaufen} oder {@code uebernommen}, Lauf und Commit des übernommenen
 * Ergebnisses, erwartete Dauer und die Gründe
 * <li>{@code laufen} und {@code uebernehmen}: die Namen, für Build und Skript
 * <li>{@code zusammen}: je rote Testklasse mit Vorgängerinnen eine Zeile, diese in ihrer Folge und zuletzt sie selbst;
 * sie gehören so in eine Gruppe
 * <li>{@code zustand}: ob Übernahme und Aufzeichnung an sind, sonst warum nicht
 * </ul>
 */
final class Auswahl {
    /** {@code AUSWAHL} gilt allein mit Freigabe; {@code VOLL} ist die Gegenprobe zu den Einträgen. */
    enum Modus { AUSWAHL, FREIGABELAUF, VOLL, AUS }

    /** Eine Zeile von {@code auswahl.tsv}. */
    private static final class Wahl {
        boolean uebernommen;
        String lauf = "-";
        String commit = "-";
        long dauer = -1;
        final List<Ursache> gruende = new ArrayList<>();
    }

    private static final String TAB = "\t";

    private final String ziel;
    private final Path arbeit;
    private final Path wurzel;
    private final Gegenwart jetzt;
    private final boolean mitVorgaengern;
    private final Map<String, Wahl> wahl = new TreeMap<>();
    private boolean an;
    private boolean voll;
    private String warum = "-";

    Auswahl(String ziel, Path arbeit, Path wurzel, Gegenwart jetzt, boolean mitVorgaengern) {
        this.mitVorgaengern = mitVorgaengern;
        this.ziel = ziel;
        this.arbeit = arbeit;
        this.wurzel = wurzel;
        this.jetzt = jetzt;
    }

    // --- Vor dem Lauf -----------------------------------------------------------------------------------------------

    /** {@code hindernis} sagt, warum die Freigabe nicht gilt, oder ist null. */
    void waehlen(Modus modus, String hindernis, Path ausnahmen, Eintraege eintraege) throws IOException {
        an = modus == Modus.FREIGABELAUF || modus == Modus.AUSWAHL && hindernis == null;
        voll = modus == Modus.VOLL;
        warum = an ? "-" : modus == Modus.VOLL ? "voller Lauf" : modus == Modus.AUS ? "im Aufruf abgeschaltet" : hindernis;
        List<String> bestand = Files.readAllLines(arbeit.resolve("bestand"));
        if (bestand.isEmpty() || new TreeSet<>(bestand).size() != bestand.size()) {
            throw new Befund("der Bestand der Testklassen ist leer oder nennt eine doppelt");
        }
        Map<String, List<Ursache>> ausgenommen = ausnahmen(ausnahmen);
        abgebrochene(bestand, ausgenommen, eintraege);
        for (String klasse : bestand) {
            Wahl w = new Wahl();
            wahl.put(klasse, w);
            eintraege.zu(klasse).stream().filter(e -> e.zustand() == Zustand.PASS).findFirst()
                .ifPresent(e -> w.dauer = e.dauer());
            if (an) {
                waehlen(klasse, w, ausgenommen.getOrDefault(klasse, List.of()), eintraege);
            }
        }
        List<String> zusammen = new ArrayList<>();
        if (an && mitVorgaengern) {
            for (String klasse : bestand) {
                vorgaenger(klasse, eintraege, zusammen);
            }
        }
        Text.schreiben(arbeit.resolve("zusammen"), zusammen);
        Text.schreiben(arbeit.resolve("stand-vorher"), jetzt.stand.zeilen());
        schreiben();
    }

    /**
     * Ein Lauf ohne vermerktes Ende kann rot gewesen sein: Das bestandene Ergebnis seiner Testklassen gilt nicht mehr, und
     * sie fahren. Der Vermerk fällt weg, wenn nichts Bestandenes mehr da ist, das er entwertet.
     */
    private static void abgebrochene(List<String> bestand, Map<String, List<Ursache>> gruende, Eintraege eintraege)
        throws IOException {
        for (Eintraege.Offen offen : eintraege.offene()) {
            Set<String> klassen = new TreeSet<>(bestand);
            klassen.addAll(eintraege.klassen());
            klassen.removeIf(k -> !offen.nennt(k));
            for (String klasse : klassen) {
                eintraege.verwerfen(klasse);
                gruende.computeIfAbsent(klasse, k -> new ArrayList<>()).add(new Ursache(Grund.NICHT_BESTANDEN,
                    "ein Lauf endete ohne Urteil je Testklasse", "-"));
            }
            Files.deleteIfExists(offen.datei());
        }
    }

    /** Die roten Einträge, deren Fehler an diesem Stand noch offen ist. */
    private List<Eintrag> offen(String klasse, Eintraege eintraege) {
        String baum = jetzt.geheimnis.summe(wurzel.toString());
        return eintraege.zu(klasse).stream().filter(e -> e.zustand() == Zustand.ROT
            && (e.vorlauf().baum().equals(baum) || e.eingang().unterschied(jetzt, wurzel).isEmpty())).toList();
    }

    private void vorgaenger(String klasse, Eintraege eintraege, List<String> zusammen) {
        for (Eintrag rot : offen(klasse, eintraege)) {
            List<String> vorher = rot.vorlauf().klassen().stream().filter(wahl::containsKey).toList();
            if (vorher.isEmpty()) {
                continue;
            }
            fahren(klasse, new Ursache(Grund.NICHT_BESTANDEN, "rot in Lauf " + rot.lauf(), "-"));
            vorher.forEach(v -> fahren(v, new Ursache(Anlass.VORGAENGER, "lief vor " + klasse + " in Lauf "
                + rot.lauf(), "-")));
            zusammen.add(String.join(TAB, vorher) + TAB + klasse);
        }
    }

    private void fahren(String klasse, Ursache ursache) {
        Wahl w = wahl.get(klasse);
        w.uebernommen = false;
        w.lauf = "-";
        w.commit = "-";
        if (!w.gruende.contains(ursache)) {
            w.gruende.add(ursache);
        }
    }

    private void waehlen(String klasse, Wahl w, List<Ursache> ausgenommen, Eintraege eintraege) throws IOException {
        w.gruende.addAll(ausgenommen);
        if (eintraege.beschaedigt.containsKey(klasse)) {
            w.gruende.add(new Ursache(Grund.UNGUELTIG, eintraege.beschaedigt.get(klasse), "-"));
        }
        List<Eintrag> alle = eintraege.zu(klasse);
        if (alle.isEmpty() && w.gruende.isEmpty()) {
            w.gruende.add(new Ursache(Grund.NEU, "kein Eintrag", "-"));
        }
        if (alle.isEmpty()) {
            return;
        }
        // Der nächste Eintrag erklärt, warum die Testklasse fährt: zuerst einer mit gleichem eigenen Eingang, dann der mit
        // den wenigsten Unterschieden.
        Eintrag nah = null;
        boolean gleich = false;
        List<Ursache> unterschiede = null;
        for (Eintrag eintrag : alle) {
            List<Ursache> u = unterschied(eintrag, eintraege);
            if (u.isEmpty() && eintrag.zustand() == Zustand.WECHSELND) {
                w.gruende.add(new Ursache(Anlass.WECHSELND, "zuletzt in Lauf " + eintrag.lauf(), "-"));
            }
            boolean eigener = u.isEmpty() || eintrag.eingang().unterschied(jetzt, wurzel).isEmpty();
            if (eintrag.zustand() == Zustand.PASS && (unterschiede == null || eigener && !gleich
                || eigener == gleich && u.size() < unterschiede.size())) {
                nah = eintrag;
                gleich = eigener;
                unterschiede = u;
            }
        }
        Eintrag letzter = alle.get(0);
        boolean passt = unterschiede != null && unterschiede.isEmpty();
        // Ein späteres Ergebnis zu einem anderen Eingang, etwa aus einem zweiten Arbeitsbaum, sagt über diesen nichts.
        switch (passt && !letzter.eingang().unterschied(jetzt, wurzel).isEmpty() ? Zustand.PASS : letzter.zustand()) {
            case ROT, UEBERSPRUNGEN -> w.gruende.add(new Ursache(Grund.NICHT_BESTANDEN,
                letzter.zustand().name().toLowerCase(Locale.ROOT) + " in Lauf " + letzter.lauf(), "-"));
            case UNGUELTIG -> w.gruende.add(new Ursache(Grund.UNGUELTIG, letzter.grund(), "-"));
            // Ohne Ergebnis zum Übernehmen sagt der Unterschied zum wechselnden Eintrag, was sich geändert hat.
            case WECHSELND -> unterschiede = nah == null ? letzter.eingang().unterschied(jetzt, wurzel) : unterschiede;
            case PASS -> { }
        }
        if (unterschiede != null) {
            w.gruende.addAll(unterschiede);
        }
        if (w.gruende.isEmpty()) {
            if (nah == null) {
                throw new Befund(klasse + " hat kein Ergebnis zum Übernehmen und keinen Grund zu fahren");
            }
            uebernehmen(klasse, w, nah);
        }
    }

    /**
     * Warum {@code eintrag} nicht gilt. Passt sein Eingang, zählt auch, was ein anderer bestandener Lauf der
     * Testklasse zusätzlich erreichte und sich seit dem Lauf dieses Eintrags geändert hat.
     */
    private List<Ursache> unterschied(Eintrag eintrag, Eintraege eintraege) throws IOException {
        List<Ursache> u = eintrag.eingang().unterschied(jetzt, wurzel);
        if (!u.isEmpty() || eintrag.zustand() != Zustand.PASS) {
            return u;
        }
        Stand damals = eintraege.stand(eintrag.stand());
        if (damals == null) {
            return List.of(new Ursache(Grund.UNGUELTIG, "der übersetzte Stand von Lauf " + eintrag.lauf() + " fehlt", "-"));
        }
        return eintrag.eingang().seither(eintraege.zu(eintrag.klasse()).stream()
            .filter(e -> e != eintrag && e.zustand() == Zustand.PASS).map(Eintrag::eingang).toList(),
            Gegenwart.damals(damals), jetzt, wurzel);
    }

    private void uebernehmen(String klasse, Wahl w, Eintrag eintrag) throws IOException {
        if (eintrag.faelle().isEmpty() || eintrag.faelle().values().stream().anyMatch(f -> !f.equals("PASS"))) {
            throw new Befund(klasse + ": ein Eintrag PASS ohne lauter bestandene Fälle");
        }
        w.uebernommen = true;
        w.lauf = eintrag.lauf();
        w.commit = eintrag.commit();
        w.dauer = eintrag.dauer();
        Path ordner = arbeit.resolve("uebernommen").resolve(klasse);
        Files.createDirectories(ordner);
        for (Map.Entry<String, byte[]> beigabe : eintrag.beigaben().entrySet()) {
            Files.write(ordner.resolve(beigabe.getKey()), beigabe.getValue());
        }
        List<String> faelle = new ArrayList<>();
        eintrag.faelle().forEach((name, ergebnis) -> faelle.add(name + TAB + ergebnis));
        Text.schreiben(ordner.resolve("faelle.tsv"), faelle);
    }

    /** Form, offenen Slice und bekannte Testklasse prüft tools/repo/aufzeichnung/listen-pruefen.sh. */
    private static Map<String, List<Ursache>> ausnahmen(Path liste) throws IOException {
        Map<String, List<Ursache>> ausnahmen = new TreeMap<>();
        for (String zeile : Files.readAllLines(liste)) {
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] feld = zeile.split(TAB, -1);
            Anlass anlass = feld.length == 4 ? Anlass.zu(feld[1]) : null;
            if (anlass == null || !anlass.unbestimmt()) {
                throw new Befund(liste.getFileName() + ": ungültige Zeile '" + zeile + "'");
            }
            ausnahmen.computeIfAbsent(feld[0], k -> new ArrayList<>())
                .add(new Ursache(anlass, "Ausnahme: " + feld[2] + " (" + feld[3] + ")", "-"));
        }
        return ausnahmen;
    }

    // --- Nach dem Lauf ----------------------------------------------------------------------------------------------

    /**
     * Hält die Einrichtung dieses Laufs gegen die übernommenen Ergebnisse. Was nicht mehr passt, steht danach in
     * {@code nachlauf} und fährt noch; die Datei ist leer, wenn nichts offen ist.
     */
    void nachschau(List<Aufzeichnung> aufzeichnungen, Eintraege eintraege) throws IOException {
        lesen();
        Set<String> nachlauf = new TreeSet<>();
        String ungueltig = ungueltig(aufzeichnungen);
        for (Map.Entry<String, Wahl> stelle : wahl.entrySet()) {
            Wahl w = stelle.getValue();
            if (!w.uebernommen) {
                continue;
            }
            List<Ursache> u = new ArrayList<>();
            if (ungueltig != null) {
                u.add(new Ursache(Grund.UNGUELTIG, "Einrichtung nicht prüfbar: " + ungueltig, "-"));
            } else {
                Eintrag genommen = eintraege.zu(stelle.getKey()).stream()
                    .filter(e -> e.zustand() == Zustand.PASS && e.lauf().equals(w.lauf)).findFirst().orElse(null);
                if (genommen == null) {
                    u.add(new Ursache(Grund.NEU, "der Eintrag entfiel während des Laufs", "-"));
                } else {
                    u.addAll(genommen.eingang().unterschied(jetzt, wurzel));
                }
            }
            if (!u.isEmpty()) {
                u.forEach(ursache -> fahren(stelle.getKey(), ursache));
                nachlauf.add(stelle.getKey());
            }
        }
        Text.schreiben(arbeit.resolve("nachlauf"), nachlauf);
        schreiben();
    }

    private static String ungueltig(List<Aufzeichnung> aufzeichnungen) {
        for (Aufzeichnung a : aufzeichnungen) {
            if (a.beschaedigt != null) {
                return a.beschaedigt;
            }
        }
        return aufzeichnungen.isEmpty() ? "keine Aufzeichnung" : null;
    }

    /** Was das Skript über den Lauf weiß; {@code dienst} nennt den ausgefallenen Dienst, {@code abbau} den Fehler. */
    record Lauf(String id, String commit, String dienst, String abbau, List<Path> ergebnisse, Path beigaben) {
    }

    /** Ob jede Testklasse des Bestands bestanden hat, übersprungen oder übernommen ist. */
    boolean abschliessen(Lauf lauf, List<Aufzeichnung> aufzeichnungen, Eintraege eintraege, StringBuilder bericht)
        throws IOException {
        lesen();
        Ergebnisse ergebnisse = Ergebnisse.lesen(lauf.ergebnisse(), wahl.keySet());
        boolean gut = true;
        for (String klasse : ergebnisse.faelle.keySet()) {
            Wahl w = wahl.get(klasse);
            if (w == null) {
                throw new Befund(klasse + " lief, steht aber nicht im Bestand");
            }
            if (w.uebernommen) {
                throw new Befund(klasse + " lief, obwohl ihr Ergebnis übernommen ist");
            }
        }
        for (Map.Entry<String, Wahl> stelle : wahl.entrySet()) {
            String klasse = stelle.getKey();
            if (!stelle.getValue().uebernommen && !ergebnisse.faelle.containsKey(klasse)) {
                bericht.append("  ").append(klasse).append(": kein Ergebnis\n");
                eintraege.verwerfen(klasse);
                gut = false;
            } else if (!stelle.getValue().uebernommen) {
                gut &= !ergebnisse.gesamt(klasse).equals("FAIL");
            }
        }
        if (!lauf.dienst().equals("-")) {
            bericht.append("  Ausfall der Testumgebung: ").append(lauf.dienst())
                .append("; kein Eintrag und kein Vermerk\n");
        } else if (voll) {
            gut &= gegenprobe(ergebnisse, eintraege, bericht);
        } else if (an) {
            eintragen(lauf, ergebnisse, aufzeichnungen, eintraege, bericht);
        }
        List<String> rote = ergebnisse.faelle.keySet().stream().filter(k -> ergebnisse.gesamt(k).equals("FAIL")).toList();
        boolean ausfall = !lauf.dienst().equals("-");
        if (!an || voll || ausfall) {
            // Ohne Aufzeichnung dieses Laufs gilt das frühere PASS einer nicht bestandenen Testklasse nicht mehr.
            for (String klasse : ergebnisse.faelle.keySet()) {
                if (!ergebnisse.gesamt(klasse).equals("PASS")) {
                    eintraege.verwerfen(klasse);
                }
            }
            if (mitVorgaengern && !ausfall) {
                festhalten(lauf, rote, ergebnisse, eintraege);
            }
        }
        boolean stumm = wahl.entrySet().stream().anyMatch(w -> !w.getValue().uebernommen
            && !ergebnisse.faelle.containsKey(w.getKey()));
        if (mitVorgaengern && (stumm || ausfall && !rote.isEmpty())) {
            // Ohne roten Eintrag nennt nichts die Vorgängerinnen: Jede gefahrene Testklasse fährt wieder.
            ergebnisse.faelle.keySet().forEach(eintraege::verwerfen);
        }
        Text.schreiben(arbeit.resolve("rot"), rote);
        berichten(ergebnisse, bericht);
        return gut;
    }

    /** Hält je roter Testklasse eines Laufs ohne Aufzeichnung ihre Vorgängerinnen fest; ihr Eingang ist der ganze Stand. */
    private void festhalten(Lauf lauf, List<String> rote, Ergebnisse ergebnisse, Eintraege eintraege) throws IOException {
        if (rote.isEmpty()) {
            return;
        }
        String stand = eintraege.standAblegen(jetzt.stand.zeilen());
        for (String klasse : rote) {
            eintraege.schreiben(new Eintrag(ziel, klasse, Zustand.ROT, "-", lauf.id(), lauf.commit(),
                System.currentTimeMillis(), ergebnisse.dauer.get(klasse), ergebnisse.faelle.get(klasse), Map.of(),
                new Eintrag.Vorlauf(vorher(klasse, ergebnisse), jetzt.geheimnis.summe(wurzel.toString())), stand, false,
                Eingang.ganz(jetzt)));
        }
        eintraege.aufraeumen();
    }

    private void eintragen(Lauf lauf, Ergebnisse ergebnisse, List<Aufzeichnung> aufzeichnungen, Eintraege eintraege,
        StringBuilder bericht) throws IOException {
        if (!Files.readAllLines(arbeit.resolve("stand-vorher")).equals(List.copyOf(jetzt.stand.zeilen()))) {
            throw new Befund("der Stand änderte sich während des Laufs; kein Eintrag");
        }
        Map<String, Aufzeichnung> zu = new TreeMap<>();
        for (Aufzeichnung a : aufzeichnungen) {
            for (String klasse : a.klassen.keySet()) {
                if (zu.put(klasse, a) != null) {
                    throw new Befund(klasse + " steht in zwei Aufzeichnungen");
                }
            }
        }
        long zeit = System.currentTimeMillis();
        String stand = eintraege.standAblegen(jetzt.stand.zeilen());
        boolean alle = ergebnisse.faelle.keySet().containsAll(wahl.keySet());
        for (Map.Entry<String, Map<String, String>> gelaufen : ergebnisse.faelle.entrySet()) {
            String klasse = gelaufen.getKey();
            Aufzeichnung a = zu.get(klasse);
            String mangel = a == null ? "keine Aufzeichnung" : a.beschaedigt != null ? a.beschaedigt
                : a.ungueltig.get(klasse);
            Eingang eingang = mangel == null ? Eingang.bilden(a, klasse, jetzt, wurzel) : Eingang.ganz(jetzt);
            String gesamt = ergebnisse.gesamt(klasse);
            Zustand zustand = switch (gesamt) {
                case "FAIL" -> Zustand.ROT;
                case "SKIP" -> Zustand.UEBERSPRUNGEN;
                default -> mangel == null ? Zustand.PASS : Zustand.UNGUELTIG;
            };
            if (zustand == Zustand.PASS && !lauf.abbau().equals("-")) {
                bericht.append("  ").append(klasse).append(": kein Eintrag, Abbau gescheitert: ").append(lauf.abbau())
                    .append('\n');
                continue;
            }
            List<Eintrag> gleiche = new ArrayList<>();
            for (Eintrag alter : eintraege.zu(klasse)) {
                if (alter.eingang().unterschied(jetzt, wurzel).isEmpty()) {
                    gleiche.add(alter);
                }
            }
            List<String> vorher = vorher(klasse, ergebnisse);
            List<Eintrag> schulden = mitVorgaengern ? offen(klasse, eintraege) : List.of();
            boolean mitAllen = schulden.stream().allMatch(e -> e.vorlauf().klassen().stream()
                .filter(wahl::containsKey).allMatch(vorher::contains));
            // Eine geänderte Vorgängerin erklärt, warum dieselbe Klasse jetzt besteht.
            boolean erklaert = schulden.stream().flatMap(e -> e.vorlauf().klassen().stream()).filter(wahl::containsKey)
                .flatMap(v -> wahl.get(v).gruende.stream()).anyMatch(u -> !u.anlass().unbestimmt()
                    && !u.anlass().equals(Anlass.VORGAENGER));
            if (zustand == Zustand.PASS && !mitAllen) {
                bericht.append("  ").append(klasse)
                    .append(": kein Eintrag, sie bestand ohne ihre Vorgängerinnen aus dem roten Lauf\n");
                continue;
            }
            boolean wechselnd = gleiche.stream().anyMatch(e -> e.zustand() == Zustand.WECHSELND);
            boolean rot = gleiche.stream().anyMatch(e -> e.zustand() == Zustand.ROT) && !erklaert;
            if (zustand != Zustand.PASS) {
                for (Eintrag alter : gleiche) {
                    if (alter.zustand() == Zustand.PASS) {
                        eintraege.loeschen(alter);
                    }
                }
            }
            // Der Eingang eines roten Laufs endet am Fehlschlag; erst der bestandene zeigt ihn ganz.
            if (gesamt.equals("PASS") && (wechselnd || rot)) {
                zustand = Zustand.WECHSELND;
                bericht.append("  ").append(klasse).append(": WECHSELND. ").append(Anlass.WECHSELND.satz()).append('\n');
            }
            // Der neue Eintrag nennt den ganzen Eingang und die Vorgängerinnen; der rote gilt danach nicht mehr für sich.
            Set<String> vorgaengerinnen = new LinkedHashSet<>(vorher);
            if (gesamt.equals("PASS")) {
                gleiche.stream().filter(e -> e.zustand() == Zustand.ROT).forEach(eintraege::loeschen);
            }
            schulden.forEach(e -> vorgaengerinnen.addAll(e.vorlauf().klassen()));
            schulden.forEach(eintraege::loeschen);
            Eintrag.Vorlauf vorlauf = zustand == Zustand.ROT && mitVorgaengern ? new Eintrag.Vorlauf(
                List.copyOf(vorgaengerinnen), jetzt.geheimnis.summe(wurzel.toString())) : Eintrag.Vorlauf.KEINER;
            if (zustand == Zustand.PASS) {
                eingang = eingang.vereinigen(eintraege.zu(klasse).stream().filter(e -> e.zustand() == Zustand.PASS)
                    .map(Eintrag::eingang).toList(), jetzt, wurzel);
                long frueher = eingang.fruehereMethoden();
                if (frueher > 0) {
                    bericht.append("  ").append(klasse).append(": ").append(frueher)
                        .append(" Methoden erreichte allein ein früherer bestandener Lauf; sie zählen weiter\n");
                }
            }
            String summe = eingang.summe();
            Zustand ende = zustand;
            // Derselbe Eingang ersetzt den früheren Eintrag; was dessen Lauf zeigte, steht auch in diesem.
            boolean ganz = alle || gleiche.stream().anyMatch(e -> e.alle() && e.zustand() == ende
                && e.eingang().summe().equals(summe));
            eintraege.schreiben(new Eintrag(ziel, klasse, zustand, mangel == null ? "-" : mangel, lauf.id(),
                lauf.commit(), zeit, ergebnisse.dauer.get(klasse), gelaufen.getValue(), beigaben(lauf, klasse), vorlauf,
                stand, ganz, eingang));
        }
        eintraege.aufraeumen();
    }

    /**
     * Die Testklassen, die in derselben Gruppe vor dieser liefen, nach {@code gruppen}, sonst nach {@code reihenfolge}
     * (Gruppe, Testklasse, in der Folge des Laufs). {@code gruppen} entsteht aus den Ereignissen der Testprozesse; der
     * Build kennt allein den Task, und zwei Testprozesse eines Tasks sind zwei Gruppen. Nennt die Datei die Testklasse
     * nicht, gilt jede gelaufene als Vorgängerin.
     */
    private List<String> vorher(String klasse, Ergebnisse ergebnisse) throws IOException {
        Path gruppiert = arbeit.resolve("gruppen");
        Path datei = Files.isRegularFile(gruppiert) ? gruppiert : arbeit.resolve("reihenfolge");
        Map<String, Set<String>> gruppen = new TreeMap<>();
        for (String zeile : Files.isRegularFile(datei) ? Files.readAllLines(datei) : List.<String>of()) {
            String[] feld = zeile.split(TAB, -1);
            Set<String> gruppe = gruppen.computeIfAbsent(feld[0], k -> new LinkedHashSet<>());
            if (feld[1].equals(klasse)) {
                return List.copyOf(gruppe);
            }
            gruppe.add(feld[1]);
        }
        return ergebnisse.faelle.keySet().stream().filter(k -> !k.equals(klasse)).toList();
    }

    private static Map<String, byte[]> beigaben(Lauf lauf, String klasse) throws IOException {
        Map<String, byte[]> beigaben = new TreeMap<>();
        Path ordner = lauf.beigaben() == null ? null : lauf.beigaben().resolve(klasse);
        if (ordner != null && Files.isDirectory(ordner)) {
            try (var alle = Files.list(ordner)) {
                for (Path datei : alle.sorted().toList()) {
                    beigaben.put(datei.getFileName().toString(), Files.readAllBytes(datei));
                }
            }
        }
        return beigaben;
    }

    /** Ein roter Lauf ohne Übernahme widerlegt jeden Eintrag mit gleichem Eingang und damit alle des Ziels. */
    private boolean gegenprobe(Ergebnisse ergebnisse, Eintraege eintraege, StringBuilder bericht) throws IOException {
        boolean widerspruch = false;
        for (String klasse : ergebnisse.faelle.keySet()) {
            if (ergebnisse.gesamt(klasse).equals("PASS")) {
                continue;
            }
            for (Eintrag eintrag : eintraege.zu(klasse)) {
                if (eintrag.zustand() == Zustand.PASS && unterschied(eintrag, eintraege).isEmpty()) {
                    bericht.append("  WIDERSPRUCH ").append(klasse).append(": ").append(ergebnisse.gesamt(klasse))
                        .append(", der Eintrag aus Lauf ").append(eintrag.lauf()).append(" am Commit ")
                        .append(eintrag.commit()).append(" sagt PASS\n");
                    widerspruch = true;
                }
            }
        }
        if (widerspruch) {
            eintraege.leeren();
            bericht.append("  Alle Einträge von ").append(ziel).append(" sind gelöscht.\n");
        }
        return !widerspruch;
    }

    // --- Ablage und Bericht -----------------------------------------------------------------------------------------

    private void schreiben() throws IOException {
        List<String> zeilen = new ArrayList<>();
        wahl.forEach((klasse, w) -> {
            zeilen.add(String.join(TAB, "klasse", klasse, w.uebernommen ? "uebernommen" : "gelaufen", w.lauf, w.commit,
                String.valueOf(w.dauer)));
            w.gruende.forEach(u -> zeilen.add(String.join(TAB, "grund", klasse, u.anlass().kennung(),
                Text.einzeilig(u.gegenstand()), Text.einzeilig(u.datei()))));
        });
        Text.schreiben(arbeit.resolve("auswahl.tsv"), zeilen);
        Text.schreiben(arbeit.resolve("laufen"), namen(false));
        Text.schreiben(arbeit.resolve("uebernehmen"), namen(true));
        Text.schreiben(arbeit.resolve("zustand"), List.of("uebernahme" + TAB + (an ? "an" : "aus"),
            "voll" + TAB + (voll ? "ja" : "nein"), "warum" + TAB + warum));
    }

    private List<String> namen(boolean uebernommen) {
        return wahl.entrySet().stream().filter(w -> w.getValue().uebernommen == uebernommen).map(Map.Entry::getKey)
            .toList();
    }

    private void lesen() throws IOException {
        for (String zeile : Files.readAllLines(arbeit.resolve("auswahl.tsv"))) {
            String[] feld = zeile.split(TAB, -1);
            Wahl w = wahl.computeIfAbsent(feld[1], k -> new Wahl());
            if (feld[0].equals("klasse")) {
                w.uebernommen = feld[2].equals("uebernommen");
                w.lauf = feld[3];
                w.commit = feld[4];
                w.dauer = Long.parseLong(feld[5]);
            } else {
                w.gruende.add(new Ursache(Anlass.zu(feld[2]), feld[3], feld[4]));
            }
        }
        for (String zeile : Files.readAllLines(arbeit.resolve("zustand"))) {
            String[] feld = zeile.split(TAB, 2);
            switch (feld[0]) {
                case "uebernahme" -> an = feld[1].equals("an");
                case "voll" -> voll = feld[1].equals("ja");
                case "warum" -> warum = feld[1];
                default -> throw new Befund("zustand: unbekannte Angabe " + feld[0]);
            }
        }
    }

    /** Je Testklasse Art und Gründe, danach Summen je Grund; {@code ergebnisse} ist vor dem Lauf null. */
    void berichten(Ergebnisse ergebnisse, StringBuilder aus) {
        if (!an) {
            aus.append("Übernahme aus: ").append(warum).append("; ").append(wahl.size()).append(" Testklassen fahren\n");
            return;
        }
        Map<String, Set<String>> jeGrund = new TreeMap<>();
        Set<String> unbestimmt = new TreeSet<>();
        long gesamt = 0;
        for (Map.Entry<String, Wahl> stelle : wahl.entrySet()) {
            String klasse = stelle.getKey();
            Wahl w = stelle.getValue();
            gesamt += dauer(klasse, ergebnisse);
            if (w.uebernommen) {
                aus.append("  uebernommen ").append(klasse).append(" aus Lauf ").append(w.lauf).append(", Commit ")
                    .append(w.commit).append('\n');
                continue;
            }
            aus.append("  gelaufen    ").append(klasse).append(ergebnisse == null ? "" : " " + (ergebnisse.faelle
                .containsKey(klasse) ? ergebnisse.gesamt(klasse) : "ohne Ergebnis")).append('\n');
            w.gruende.stream().sorted(Comparator.comparing(u -> u.anlass().kennung())).distinct().forEach(u -> {
                aus.append("    ").append(u.anlass().kennung()).append(' ').append(u.gegenstand())
                    .append(u.datei().equals("-") ? "" : " [" + u.datei() + "]").append('\n');
                jeGrund.computeIfAbsent(u.anlass().kennung(), k -> new TreeSet<>()).add(klasse);
            });
            // Kein Ergebnis zum Übernehmen ist kein Mangel der Aufzeichnung und zählt nicht zum Anteil.
            if (w.gruende.stream().allMatch(u -> u.anlass().unbestimmt()) && w.gruende.stream()
                .anyMatch(u -> !Set.of("NEU", "NICHT-BESTANDEN").contains(u.anlass().kennung())
                    || u.gegenstand().startsWith("Ausnahme: "))) {
                unbestimmt.add(klasse);
            }
        }
        aus.append(ziel).append(": ").append(namen(false).size()).append(" gelaufen, ").append(namen(true).size())
            .append(" uebernommen\n");
        jeGrund.forEach((kennung, klassen) -> {
            String satz = Anlass.zu(kennung).satz();
            aus.append("  ").append(kennung).append(": ").append(klassen.size()).append(" Testklassen, ")
                .append(klassen.stream().mapToLong(k -> dauer(k, ergebnisse)).sum()).append(" ms")
                .append(satz.isEmpty() ? "" : ". " + satz).append('\n');
        });
        long offen = unbestimmt.stream().mapToLong(k -> dauer(k, ergebnisse)).sum();
        aus.append("  nicht bestimmbar: ").append(offen).append(" von ").append(gesamt).append(" ms\n");
        double anteil = gesamt == 0 ? 0 : 100.0 * offen / gesamt;
        if (anteil > Freigabe.GRENZE_ANTEIL) {
            aus.append("  BEFUND: ").append(Freigabe.prozent(anteil))
                .append(" % der Klassenzeit allein aus nicht bestimmbarem Eingang, Grenze 2 %: ")
                .append(String.join(", ", unbestimmt)).append('\n');
        }
    }

    private long dauer(String klasse, Ergebnisse ergebnisse) {
        long gemessen = ergebnisse == null ? -1 : ergebnisse.dauer.getOrDefault(klasse, -1L);
        return Math.max(0, gemessen >= 0 ? gemessen : wahl.get(klasse).dauer);
    }
}
