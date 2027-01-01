package openiam.aufzeichnung;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Hält drei volle Läufe eines Stands gegeneinander, zwei in gleicher und einen in umgekehrter Reihenfolge: Jede
 * Testklasse führt in allen dieselben Methoden aus.
 *
 * <p>Erklärt ist eine Abweichung, wenn die Methode schon zwischen den beiden gleichen Läufen bei dieser Testklasse
 * schwankt. Lief sie in dem Lauf, in dem sie hier fehlt, stattdessen bei einer anderen Testklasse derselben JVM, ist
 * sie einmalige Arbeit und gehört in deren Liste; das Schwanken erklärt sie dann nicht.
 */
final class Reihenfolge {
    private final List<Aufzeichnung> laeufe;
    /** Testklasse und Methode, dann ob sie allein schwankt. */
    private final Map<String, Boolean> abweichungen = new TreeMap<>();

    private Reihenfolge(List<Aufzeichnung> laeufe) {
        this.laeufe = laeufe;
    }

    /** Ob jede Abweichung erklärt ist; der Bericht nennt jede mit Testklasse und Methode. */
    static boolean vergleichen(List<Aufzeichnung> laeufe, StringBuilder bericht) {
        if (laeufe.size() != 3) {
            throw new Befund("der Vergleich braucht zwei Läufe in gleicher und einen in umgekehrter Reihenfolge");
        }
        for (Aufzeichnung a : laeufe) {
            if (a.beschaedigt != null || !a.ungueltig.isEmpty()
                || !a.inhalte.keySet().equals(laeufe.get(0).inhalte.keySet())) {
                throw new Befund("eine Aufzeichnung ist ungültig oder nennt andere Testklassen: "
                    + (a.beschaedigt != null ? a.beschaedigt : a.ungueltig.toString()));
            }
        }
        Reihenfolge vergleich = new Reihenfolge(laeufe);
        vergleich.paar(0, 1, true);
        vergleich.paar(0, 2, false);
        vergleich.paar(1, 2, false);
        vergleich.abweichungen.forEach((stelle, schwankt) ->
            bericht.append(schwankt ? "  schwankt   " : "  ungeklaert ").append(stelle).append('\n'));
        long offen = vergleich.abweichungen.values().stream().filter(schwankt -> !schwankt).count();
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
