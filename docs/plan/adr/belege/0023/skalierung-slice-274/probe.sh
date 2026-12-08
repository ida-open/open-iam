#!/usr/bin/env bash
# Zusage: Die feste Probe bindet Nanosekunden, Mehrfachbelegung, Nachlauf und Eingabefehler.
set -euo pipefail
export LC_ALL=C

skript="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
arbeit="$(mktemp -d)"
trap 'rm -rf -- "$arbeit"' EXIT

awk -v d="$arbeit" '
function t(ns,    wert) {
    wert = 999999995 + ns
    return sprintf("%010d%09d", 1796752656 + int(wert / 1000000000), wert % 1000000000)
}
function key(r) { return "A-lauf1-r" r }
function tx(r, replikat, art, an, er, ende, zu,    r1, r2, k1, k2, cb, rb, re, ok, mod, ce) {
    ok = art != "ROLLBACK"
    mod = art == "SCHREIBEN" ? "SHARED" : ""
    r1 = art == "SCHREIBEN" ? t(er + 1) : 0
    r2 = art == "SCHREIBEN" ? t(er + 2) : 0
    k1 = art == "SCHREIBEN" ? t(er + 3) : 0
    k2 = art == "SCHREIBEN" ? t(er + 4) : 0
    cb = ok ? t(ende - 2) : 0
    ce = ok ? t(ende) : 0
    rb = ok ? 0 : t(er)
    re = ok ? 0 : t(ende)
    if (!ok) art = "SONSTIGE"
    printf "%s,A,1,%d,%d,%s,%s,%s,%s,%s,%s,%s,%s,%d,%s,%s,%s,%s,%s\n", \
        key(r),r,replikat,art,t(an),t(er),k1,k2,cb,ce,t(zu),ok,mod,r1,r2,rb,re > d "/rechte"
}
BEGIN {
    pruef = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
    print "profil\tpaar\treplikate\tauftraege\tdauer_ns\tdigest\turteil\trechte_seriell_ns\tkette_seriell_ns" \
        "\tinnen_mittel_ns\taussen_mittel_ns\tinnen_p50_ns\tlade_p50_ns\trestbestand\tmehrfach_uebernommen" > d "/laeufe"
    for (r = 1; r <= 2; r++) {
        printf "A\t1\t%d\t2\t%d\t%s\tPASS\t0\t0\t0\t0\t0\t0\t0\t0\n", r, r == 1 ? 21 : 22, pruef > d "/laeufe"
        print "LAUF " key(r) > d "/protokoll"
        print "  PRUEFUNG status=PASS restbestand=0 mehrfach_uebernommen=0 digest=" pruef \
            " kettenglieder=3 revision_nach=1 rechte_delta=0 befunde=[]" > d "/protokoll"
    }
    print "lauf,profil,paar,replikate,replikat,art,angefordert,erhalten,kopf_angefragt,kopf_erhalten," \
        "commit_beginn,commit_ende,geschlossen,festgeschrieben,rechte_modus,rechte_angefragt,rechte_erhalten," \
        "rollback_beginn,rollback_ende" > d "/rechte"
    tx(1,1,"UEBERNAHME",0,1,3,4)
    tx(1,1,"SCHREIBEN",4,5,11,12)
    tx(1,1,"ROLLBACK",12,12,13,13)
    tx(1,1,"SCHREIBEN",14,15,21,22)
    tx(2,1,"SCHREIBEN",0,1,10,16)
    tx(2,1,"SONSTIGE",1,2,6,7)
    tx(2,2,"SCHREIBEN",4,5,22,23)
    print "lauf,profil,paar,replikate,replikat,paket,version,beginn,ende,status" > d "/katalog"
    for (r = 1; r <= 2; r++)
        for (i = 1; i <= 2 + r; i++)
            printf "%s,A,1,%d,%d,anzeigename,1.0.0,%s,%s,LOADED\n", key(r),r,(i > 2 ? r : 1),t(5),t(12) > d "/katalog"
}' </dev/null

marken() {
    awk -v variante=probe -v fenster="$arbeit/fenster" -f "$skript/marken.awk" \
        "$arbeit/laeufe" "$arbeit/protokoll" "$1" "$arbeit/katalog"
}
fehlerfall() {
    local bezeichnung="$1" meldung="$2" rc=0
    marken "$arbeit/verfaelscht" > "$arbeit/ausgabe" 2> "$arbeit/fehler" || rc=$?
    [[ "$rc" == 2 && "$(cat "$arbeit/fehler")" == *"$meldung"* ]]
    printf 'PASS %s, erwarteter Exit %s\n' "$bezeichnung" "$rc"
}

marken "$arbeit/rechte" > "$arbeit/ereignisse"
sort -k1,1 -k2,2n "$arbeit/ereignisse" > "$arbeit/sortiert"
awk -f "$skript/intervalle.awk" "$arbeit/fenster" "$arbeit/sortiert" > "$arbeit/ist"
{
    printf 'paar\treplikate\treplikat\twand_ns\tschreib_commits\tvorlauf_ns\tnachlauf_ns\t'
    printf 'beschaffung_ns\trueckgabe_ns\tuebernahme_ns\tsonstige_ns\tabbruch_ns\trechte_warten_ns\t'
    printf 'kette_warten_ns\tjdbc_commit_ns\tschreiben_ns\tueberlappung_ns\trest_ns\tkatalog_aufrufe\tkatalog_summe_ns\n'
    printf '%s\n' '1 1 1 21 2 0 0 3 2 2 0 1 2 2 4 4 0 1 3 21' \
        '1 2 1 22 1 0 12 1 0 0 0 0 0 0 2 1 6 0 2 14' \
        '1 2 2 22 1 4 0 1 0 0 0 0 1 1 2 13 0 0 2 14' | tr ' ' '\t'
} > "$arbeit/soll"
diff -u "$arbeit/soll" "$arbeit/ist"
printf 'PASS Nanosekunden an der Sekundengrenze, Überlappung, Rest und Rückgabe im Nachlauf\n'

awk -F, -v OFS=, 'NR == 3 { $17 = 0 } { print }' "$arbeit/rechte" > "$arbeit/verfaelscht"
fehlerfall 'fehlender Verbindungsmarker' 'Fehlende oder ungültige Zeitmarke'
awk -F, -v OFS=, '{ print }
    NR == 2 { $1 = "A-lauf2-r1"; $3 = 2; print }' "$arbeit/rechte" > "$arbeit/verfaelscht"
fehlerfall 'zusätzliches A-Paar' 'Unbekannter A-Lauf'

rc=0
bash "$skript/auswerten.sh" "$arbeit/rechte" "$arbeit/katalog" > "$arbeit/ausgabe" 2> "$arbeit/fehler" || rc=$?
[[ "$rc" == 2 && ! -s "$arbeit/ausgabe" && "$(cat "$arbeit/fehler")" == *"CSV-Prüfsumme weicht ab"* ]]
printf 'PASS abweichende Primärdaten, erwarteter Exit %s\n' "$rc"
