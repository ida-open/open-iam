# Zusage: Jede Nanosekunde des gemeinsamen Fensters erscheint je Replikat in genau einer Klasse.
BEGIN {
    FS = OFS = "\t"
    n = split("vorlauf nachlauf beschaffung rueckgabe uebernahme sonstige abbruch rechte_warten kette_warten" \
        " jdbc_commit schreiben ueberlappung rest", klassen, " ")
    for (i = 1; i <= n; i++) index_klasse[klassen[i]] = i
    printf "paar\treplikate\treplikat\twand_ns\tschreib_commits"
    for (i = 1; i <= n; i++) printf "\t%s_ns", klassen[i]
    print "\tkatalog_aufrufe\tkatalog_summe_ns"
}

function fehler(text) {
    print FILENAME ":" FNR ": " text > "/dev/stderr"
    abbruch = 1
    exit 2
}

function anteil(zeit,    links, rechts, i) {
    links = vorher < mitte_an[aktuell] ? mitte_an[aktuell] : vorher
    rechts = zeit > mitte_aus[aktuell] ? mitte_aus[aktuell] : zeit
    if (links >= rechts) return
    if (offen == 0) i = index_klasse["rest"]
    else if (offen > 1) i = index_klasse["ueberlappung"]
    else for (i = 1; i <= n && !aktiv[i]; i++) {}
    summe[i] += rechts - links
}

function ausgeben(    i, wand, gesamt) {
    if (!aktuell) return
    if (offen) fehler("Nicht geschlossene Intervalle " aktuell)
    anteil(mitte_aus[aktuell])
    summe[index_klasse["vorlauf"]] = mitte_an[aktuell] - start[aktuell]
    summe[index_klasse["nachlauf"]] = ende[aktuell] - mitte_aus[aktuell]
    wand = ende[aktuell] - start[aktuell]
    for (i = 1; i <= n; i++) gesamt += summe[i]
    if (gesamt != wand) fehler("Summe schließt das Fenster nicht " aktuell)
    printf "%d\t%d\t%d\t%.0f\t%d", paar[aktuell], replikate[aktuell], replika[aktuell], wand, commits[aktuell]
    for (i = 1; i <= n; i++) {
        printf "\t%.0f", summe[i]
        delete summe[i]
        delete aktiv[i]
    }
    printf "\t%d\t%.0f\n", katalog[aktuell], ladedauer[aktuell]
    ausgegeben++
}

NR == FNR {
    if (NF != 11 || $1 in start || $5 > $7 || $7 > $8 || $8 > $6) fehler("Ungültiges Replikatfenster")
    start[$1] = $5 + 0
    ende[$1] = $6 + 0
    mitte_an[$1] = $7 + 0
    mitte_aus[$1] = $8 + 0
    paar[$1] = $2
    replikate[$1] = $3
    replika[$1] = $4
    commits[$1] = $9
    katalog[$1] = $10
    ladedauer[$1] = $11
    fenster++
    next
}
{
    if (NF != 4 || !($1 in start) || !($3 in index_klasse) || ($4 != 1 && $4 != -1))
        fehler("Ungültiges Intervallereignis")
    if ($1 != aktuell) {
        ausgeben()
        if (gesehen[$1]++) fehler("Ereignisse stehen in mehreren Blöcken " $1)
        aktuell = $1
        vorher = mitte_an[aktuell]
    }
    zeit = $2 + 0
    if (zeit < vorher) fehler("Ereignisse stehen außerhalb der Reihenfolge " aktuell)
    anteil(zeit)
    klasse = index_klasse[$3]
    aktiv[klasse] += $4
    offen += $4
    if (aktiv[klasse] < 0) fehler("Intervallende ohne Anfang " aktuell)
    vorher = zeit
}
END {
    if (abbruch) exit 2
    ausgeben()
    if (!fenster || ausgegeben != fenster) fehler("Replikatfenster fehlt")
}
