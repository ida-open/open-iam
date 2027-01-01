package openiam.aufzeichnung;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Hält drei volle Läufe eines Stands gegeneinander, zwei in gleicher und einen in umgekehrter Reihenfolge: Jede
 * Testklasse führt in allen dieselben Methoden aus.
 *
 * <p>Erklärt ist eine Abweichung, wenn die Methode schon zwischen den beiden gleichen Läufen bei dieser Testklasse
 * schwankt. Lief sie in dem Lauf, in dem sie hier fehlt, stattdessen bei einer anderen Testklasse derselben JVM, ist
 * sie einmalige Arbeit und gehört in deren Liste; das Schwanken erklärt sie dann nicht.
 *
 * <p>Erklärt ist auch eine Methode, die allein nach Vorgängerinnen läuft, etwa weil diese Daten in einer gemeinsamen
 * Datenbank hinterlassen: Sie lief bei der Testklasse in einem der drei Läufe und fehlt in einem Lauf, in dem die
 * Testklasse ohne Vorgängerin fuhr. Sie wandert nicht und ist deshalb keine einmalige Arbeit.
 */
final class Reihenfolge {
    private final List<Aufzeichnung> laeufe;
    /** Testklasse und Methode, dann ob sie allein schwankt. */
    private final Map<String, Boolean> abweichungen = new TreeMap<>();
    /** Die Abweichungen, bei denen die Methode zu einer anderen Testklasse wandert. */
    private final Set<String> wandernd = new TreeSet<>();

    private Reihenfolge(List<Aufzeichnung> laeufe) {
        this.laeufe = laeufe;
    }

    /**
     * Ob jede Abweichung erklärt ist; der Bericht nennt jede mit Testklasse und Methode. {@code allein}: je Testklasse
     * ein Lauf desselben Stands, in dem sie ohne Vorgängerin fuhr. Fehlt er einer ungeklärten Abweichung, nennt der
     * Bericht die Testklasse.
     */
    static boolean vergleichen(List<Aufzeichnung> laeufe, Map<String, Aufzeichnung> allein, StringBuilder bericht) {
        if (laeufe.size() != 3) {
            throw new Befund("der Vergleich braucht zwei Läufe in gleicher und einen in umgekehrter Reihenfolge");
        }
        for (Aufzeichnung a : Stream.concat(laeufe.stream(), allein.values().stream()).toList()) {
            if (a.beschaedigt != null || !a.ungueltig.isEmpty()
                || !a.inhalte.keySet().equals(laeufe.get(0).inhalte.keySet())) {
                throw new Befund("eine Aufzeichnung ist ungültig oder nennt andere Testklassen: "
                    + (a.beschaedigt != null ? a.beschaedigt : a.ungueltig.toString()));
            }
        }
        allein.forEach((klasse, a) -> {
            if (!a.inhalte.containsKey(klasse)) {
                throw new Befund("der Lauf ohne Vorgängerin nennt " + klasse + " nicht");
            }
        });
        Reihenfolge vergleich = new Reihenfolge(laeufe);
        vergleich.paar(0, 1, true);
        vergleich.paar(0, 2, false);
        vergleich.paar(1, 2, false);
        long offen = 0;
        Set<String> zuFahren = new TreeSet<>();
        for (Map.Entry<String, Boolean> abweichung : vergleich.abweichungen.entrySet()) {
            String stelle = abweichung.getKey();
            String klasse = stelle.substring(0, stelle.indexOf(' '));
            boolean nachAnderen = !vergleich.wandernd.contains(stelle) && allein.containsKey(klasse)
                && !methoden(allein.get(klasse), klasse).contains(stelle.substring(klasse.length() + 1));
            bericht.append(abweichung.getValue() ? "  schwankt   " : nachAnderen ? "  nach anderen " : "  ungeklaert ")
                .append(stelle).append('\n');
            if (!abweichung.getValue() && !nachAnderen) {
                offen++;
                if (!vergleich.wandernd.contains(stelle) && !allein.containsKey(klasse)) {
                    zuFahren.add(klasse);
                }
            }
        }
        zuFahren.forEach(klasse -> bericht.append("  ohne Vorgaengerin zu fahren: ").append(klasse).append('\n'));
        bericht.append("Reihenfolge: ").append(vergleich.abweichungen.size()).append(" Abweichungen, ").append(offen)
            .append(" ungeklärt\n");
        return offen == 0;
    }

    private void paar(int eins, int zwei, boolean gleicheFolge) {
        for (String klasse : laeufe.get(0).inhalte.keySet()) {
            Set<String> hier = methoden(laeufe.get(eins), klasse);
            Set<String> dort = methoden(laeufe.get(zwei), klasse);
            for (String methode : ohne(hier, dort)) {
                eintragen(klasse, methode, gleicheFolge, laeufe.get(eins), laeufe.get(zwei));
            }
            for (String methode : ohne(dort, hier)) {
                eintragen(klasse, methode, gleicheFolge, laeufe.get(zwei), laeufe.get(eins));
            }
        }
    }

    /** {@code mit} führte die Methode bei der Testklasse aus, {@code ohne} nicht. */
    private void eintragen(String klasse, String methode, boolean gleicheFolge, Aufzeichnung mit, Aufzeichnung ohne) {
        String jvm = ohne.klassen.get(klasse);
        boolean gewandert = ohne.klassen.entrySet().stream().anyMatch(k -> k.getValue().equals(jvm)
            && !k.getKey().equals(klasse) && methoden(ohne, k.getKey()).contains(methode)
            && !methoden(mit, k.getKey()).contains(methode));
        if (gewandert) {
            wandernd.add(klasse + " " + methode);
        }
        abweichungen.merge(klasse + " " + methode, gleicheFolge && !gewandert, (bisher, neu) -> !gewandert && bisher);
    }

    private static Set<String> methoden(Aufzeichnung lauf, String klasse) {
        Set<String> namen = new TreeSet<>();
        lauf.inhalte.get(klasse).methoden.forEach((k, alle) -> alle.forEach(m -> namen.add(k.replace('/', '.') + "." + m)));
        return namen;
    }

    private static Set<String> ohne(Set<String> alle, Set<String> andere) {
        Set<String> rest = new TreeSet<>(alle);
        rest.removeAll(andere);
        return rest;
    }
}
