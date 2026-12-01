package io.github.pt9912.openiam.build.architecture

/**
 * Die Regeln des Gates ueber Rollen (SPEC-279 Nr. 3), Matrix (SPEC-061, SPEC-107, SPEC-110) und SPEC-076. Jede Funktion
 * liefert die Regel-ID eines Verstosses oder null.
 */
class Regeln(private val konfiguration: Konfiguration) {
    /** Die ueber erlaubte Projektkanten erreichbaren Module je Modul. */
    private val erreichbar: Map<String, Set<String>> = konfiguration.kanten.keys.associateWith { start ->
        val gesehen = mutableSetOf<String>()
        val offen = ArrayDeque(konfiguration.kanten[start].orEmpty())
        while (offen.isNotEmpty()) {
            val m = offen.removeFirst()
            if (gesehen.add(m)) offen += konfiguration.kanten[m].orEmpty()
        }
        gesehen
    }

    /** Darf `von` die Projektkante zu `nach` deklarieren? */
    fun projektkanteErlaubt(von: ModulRolle, nach: ModulRolle): Boolean =
        von.rolle == Rolle.KOMPOSITION || nach.modul in konfiguration.kanten[von.modul].orEmpty()

    /** Darf eine Klasse in `von` eine Klasse in `nach` kennen? Gilt fuer Bytecode und Importe. */
    fun klassenkanteErlaubt(von: Endpunkt, nach: Endpunkt): Boolean = when {
        von.modul.rolle == Rolle.KOMPOSITION -> true
        von.modul.modul == nach.modul.modul -> von.wirksam == nach.wirksam
        nach.modul.modul !in erreichbar[von.modul.modul].orEmpty() -> false
        nach.paketRolle != null -> false
        von.paketRolle != null -> nach.modul.art != Art.KEINE
        else -> true
    }

    /** Regel-ID einer verbotenen Projektkante im Modulgraph, auch nach SPEC-061 und SPEC-076. */
    fun regelDerKante(von: Endpunkt, nach: Endpunkt): String {
        val quelle = von.wirksam
        val ziel = nach.wirksam
        return when {
            nach.modul.modul == "blf-policy" && von.modul.modul != "blf-policy" && von.modul.rolle != Rolle.WERKZEUG ->
                "SPEC-076.f"
            von.modul.modul == "open-iam-access" && nach.modul.modul == "open-iam-governance" -> "SPEC-076.e"
            von.modul.rolle == Rolle.DEKLARATION -> "SPEC-076.d"
            von.modul.modul == "open-iam-domain" && nach.modul.modul != "open-iam-domain" -> "SPEC-076.g"
            quelle.hexagon && ziel.adapter -> "HEX-01"
            quelle == Rolle.KERN && (ziel == Rolle.ANWENDUNG || ziel == Rolle.DEKLARATION) -> "HEX-05"
            quelle == Rolle.DRIVING -> "HEX-03"
            quelle == Rolle.DRIVEN -> "HEX-04"
            quelle.hexagon && von.modul.art != Art.KEINE -> "HEX-01"
            else -> "SPEC-061"
        }
    }

    /**
     * Die HEX-Regel, die eine Klassenkante verletzt, nach den Rollen beider Enden (SPEC-279 Nr. 3); null, wenn keine
     * HEX-Regel greift. Einziger Weg zu einer Regel-ID fuer Befunde von a-check und fuer Klassenkanten im Bytecode
     * ausserhalb der Typmodule; die Kanten der Matrix und von SPEC-076 meldet der Modulgraph, SPEC-076 d) fuer Klassen
     * eines Typmoduls dazu der Bytecode.
     */
    fun hexRegelDerKante(von: Endpunkt, nach: Endpunkt): String? {
        if (von.modul.rolle == Rolle.KOMPOSITION) return null
        val quelle = von.wirksam
        val ziel = nach.wirksam
        val zielIstAnwendungsfall = ziel.hexagon && nach.modul.art == Art.KEINE
        return when {
            quelle.hexagon && ziel.adapter -> "HEX-01"
            quelle == Rolle.KERN && (ziel == Rolle.ANWENDUNG || ziel == Rolle.DEKLARATION) -> "HEX-05"
            quelle.hexagon && von.modul.art != Art.KEINE && zielIstAnwendungsfall -> "HEX-01"
            quelle == Rolle.DRIVING && ziel.adapter -> "HEX-03"
            quelle == Rolle.DRIVING && von.paketRolle != null && zielIstAnwendungsfall -> "HEX-03"
            quelle == Rolle.DRIVEN && (ziel.adapter || zielIstAnwendungsfall) -> "HEX-04"
            else -> null
        }
    }

    /** Regel-ID, wenn Technik `technik` im Endpunkt `ort` nicht stehen darf (Modulgraph). */
    fun regelDerTechnik(ort: Endpunkt, technik: Technik): String? {
        if (ort.modul.rolle == Rolle.KOMPOSITION || ort.modul.modul in technik.besitzer) return null
        val imAdapterVerboten = technik.besitzer.isNotEmpty() || technik.nirgends
        return when (ort.wirksam) {
            Rolle.KERN, Rolle.ANWENDUNG -> "HEX-02"
            Rolle.DEKLARATION -> "SPEC-076.d"
            Rolle.DRIVING -> if (imAdapterVerboten) "HEX-03" else null
            Rolle.DRIVEN -> if (imAdapterVerboten) "HEX-04" else null
            Rolle.WERKZEUG, Rolle.OHNE -> if (imAdapterVerboten) "SPEC-061" else null
            Rolle.KOMPOSITION -> null
        }
    }

    /** Wie regelDerTechnik, aber allein HEX-Regeln (a-check und Bytecode). */
    fun hexRegelDerTechnik(ort: Endpunkt, technik: Technik): String? =
        regelDerTechnik(ort, technik)?.takeIf { it.startsWith("HEX-") }

    companion object {
        /** Die Zyklen eines gerichteten Graphen als stark zusammenhaengende Komponenten (Tarjan), sortiert. */
        fun zyklen(graph: Map<String, Set<String>>): List<List<String>> {
            var zaehler = 0
            val index = mutableMapOf<String, Int>()
            val tief = mutableMapOf<String, Int>()
            val stapel = ArrayDeque<String>()
            val auf = mutableSetOf<String>()
            val ergebnis = mutableListOf<List<String>>()
            fun besuche(v: String) {
                index[v] = zaehler
                tief[v] = zaehler
                zaehler++
                stapel.addLast(v)
                auf += v
                for (w in graph[v].orEmpty().sorted()) {
                    if (w !in index) {
                        besuche(w)
                        tief[v] = minOf(tief.getValue(v), tief.getValue(w))
                    } else if (w in auf) tief[v] = minOf(tief.getValue(v), index.getValue(w))
                }
                if (tief[v] == index[v]) {
                    val komponente = mutableListOf<String>()
                    do {
                        val w = stapel.removeLast()
                        auf -= w
                        komponente += w
                    } while (w != v)
                    if (komponente.size > 1 || v in graph[v].orEmpty()) ergebnis += komponente.sorted()
                }
            }
            graph.keys.sorted().forEach { if (it !in index) besuche(it) }
            return ergebnis.sortedBy { it.first() }
        }
    }
}
