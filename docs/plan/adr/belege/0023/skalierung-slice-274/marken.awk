# Kopplung: marken.awk liest Lauf-TSV, Protokoll, Rechte- und Katalog-CSV in dieser Reihenfolge.
BEGIN {
    OFS = "\t"
    proben = variante == "probe"
    paare = proben ? 1 : 5
    jobs = proben ? 2 : 10000
    tsv = "profil\tpaar\treplikate\tauftraege\tdauer_ns\tdigest\turteil\trechte_seriell_ns\tkette_seriell_ns" \
        "\tinnen_mittel_ns\taussen_mittel_ns\tinnen_p50_ns\tlade_p50_ns\trestbestand\tmehrfach_uebernommen"
    rechte = "lauf,profil,paar,replikate,replikat,art,angefordert,erhalten,kopf_angefragt,kopf_erhalten," \
        "commit_beginn,commit_ende,geschlossen,festgeschrieben,rechte_modus,rechte_angefragt,rechte_erhalten," \
        "rollback_beginn,rollback_ende"
    katalog = "lauf,profil,paar,replikate,replikat,paket,version,beginn,ende,status"
}

function fehler(text) {
    print FILENAME ":" FNR ": " text > "/dev/stderr"
    abbruch = 1
    exit 2
}

function erwarte(bedingung, text) {
    if (!bedingung) fehler(text)
}

function name(paar, replikate) {
    return "A-lauf" paar "-r" replikate
}

function ganz(wert) {
    return wert ~ /^(0|[1-9][0-9]*)$/
}

function verbindung(lauf, profil, paar, replikate, replika) {
    erwarte(profil == "A" && lauf in soll_dauer, "Unbekannter A-Lauf " lauf)
    erwarte(lauf == name(paar, replikate) && replika ~ /^[12]$/ && replika <= replikate, "Falsche Zuordnung " lauf)
    return lauf "-" replika
}

# Zusage: Differenzen entstehen aus exakten Sekunden- und Nanosekundenteilen.
function zeitmarke(wert, lauf,    sekunden, nanos, relativ) {
    erwarte(length(wert) == 19 && ganz(wert), "Fehlende oder ungültige Zeitmarke in " lauf)
    sekunden = substr(wert, 1, 10) + 0
    nanos = substr(wert, 11) + 0
    if (!(lauf in epoch_s)) {
        epoch_s[lauf] = sekunden
        epoch_ns[lauf] = nanos
    }
    relativ = (sekunden - epoch_s[lauf]) * 1000000000 + nanos - epoch_ns[lauf]
    erwarte(relativ > -4503599627370496 && relativ < 4503599627370496, "Zeitmarke außerhalb der Genauigkeit")
    return relativ
}

function intervall(key, begin, ende, klasse) {
    erwarte(begin <= ende, "Verkehrte Intervallgrenzen " key "/" klasse)
    if (begin == ende) return
    printf "%s\t%.0f\t%s\t1\n%s\t%.0f\t%s\t-1\n", key, begin, klasse, key, ende, klasse
}

function schreiben(key, lauf, leihe, commit,    rechte_an, rechte_er, kopf_an, kopf_er, commit_an) {
    erwarte($15 == "SHARED", "A-Schreib-Commit ohne SHARED " key)
    rechte_an = zeitmarke($16, lauf)
    rechte_er = zeitmarke($17, lauf)
    kopf_an = zeitmarke($9, lauf)
    kopf_er = zeitmarke($10, lauf)
    commit_an = zeitmarke($11, lauf)
    intervall(key, leihe, rechte_an, "schreiben")
    intervall(key, rechte_an, rechte_er, "rechte_warten")
    intervall(key, rechte_er, kopf_an, "schreiben")
    intervall(key, kopf_an, kopf_er, "kette_warten")
    intervall(key, kopf_er, commit_an, "schreiben")
    intervall(key, commit_an, commit, "jdbc_commit")
    if (!(key in letzter_commit) || commit > letzter_commit[key]) letzter_commit[key] = commit
    if (!(lauf in lauf_ende) || commit > lauf_ende[lauf]) lauf_ende[lauf] = commit
    commits[key]++
}

function ausleihe(key, lauf,    start, leihe, commit, commit_an, rollback_an, rollback, ende) {
    start = zeitmarke($7, lauf)
    leihe = zeitmarke($8, lauf)
    ende = zeitmarke($13, lauf)
    erwarte(start <= leihe && leihe <= ende, "Verkehrte Ausleihgrenzen " key)
    if (!(key in erster_abruf) || start < erster_abruf[key]) erster_abruf[key] = start
    if (!(lauf in lauf_start) || start < lauf_start[lauf]) lauf_start[lauf] = start
    intervall(key, start, leihe, "beschaffung")
    if ($14 == "1") {
        commit_an = zeitmarke($11, lauf)
        commit = zeitmarke($12, lauf)
        erwarte(leihe <= commit_an && commit_an <= commit && commit <= ende && $18 == "0" && $19 == "0",
            "Verkehrte Commitgrenzen " key)
        if ($6 == "SCHREIBEN") schreiben(key, lauf, leihe, commit)
        else intervall(key, leihe, commit, $6 == "UEBERNAHME" ? "uebernahme" : "sonstige")
        intervall(key, commit, ende, "rueckgabe")
    } else {
        erwarte($14 == "0" && $19 != "0", "Abschluss ohne beendeten Commit oder Rollback " key)
        rollback_an = zeitmarke($18, lauf)
        rollback = zeitmarke($19, lauf)
        erwarte(leihe <= rollback_an && rollback_an <= rollback && rollback <= ende, "Verkehrte Rollbackgrenzen " key)
        intervall(key, leihe, rollback, "abbruch")
        intervall(key, rollback, ende, "rueckgabe")
    }
}

FNR == 1 { datei++ }
datei == 1 {
    if (FNR == 1) {
        erwarte($0 == tsv, "Unerwarteter TSV-Kopf")
        next
    }
    anzahl = split($0, feld, "\t")
    if (feld[1] == "B") next
    erwarte(anzahl == 15 && feld[1] == "A" && ganz(feld[2]) && feld[2] >= 1 && feld[2] <= paare &&
        feld[3] ~ /^[12]$/, "Unerwartetes A-Paar oder Replikat")
    lauf = name(feld[2], feld[3])
    erwarte(!(lauf in soll_dauer) && feld[4] == jobs && ganz(feld[5]) && feld[5] > 0 &&
        length(feld[6]) == 64 && feld[6] !~ /[^0-9a-f]/ && feld[7] == "PASS" &&
        feld[8] == "0" && feld[14] == "0" && feld[15] == "0", "Ungültiges A-Lauforakel " lauf)
    if (digest == "") digest = feld[6]
    erwarte(feld[6] == digest, "Abweichender Ergebnisdigest " lauf)
    soll_dauer[lauf] = feld[5] + 0
    next
}
datei == 2 {
    if ($0 ~ /^LAUF /) lauf = $2
    if ($0 ~ /^[[:space:]]*PRUEFUNG / && lauf ~ /^A-/) {
        erwarte(lauf in soll_dauer && !oracle[lauf] && $0 ~ / status=PASS / && $0 ~ / restbestand=0 / &&
            $0 ~ / mehrfach_uebernommen=0 / && index($0, " digest=" digest " ") &&
            $0 ~ / rechte_delta=0 befunde=\[\]$/, "A-Protokollorakel widerspricht den Laufdaten " lauf)
        oracle[lauf] = 1
    }
    next
}
datei == 3 || datei == 4 {
    if (FNR == 1) {
        erwarte($0 == (datei == 3 ? rechte : katalog), "Unerwarteter CSV-Kopf")
        FS = ","
        next
    }
    if ($2 == "B") next
    erwarte(NF == (datei == 3 ? 19 : 10), "Unerwartete CSV-Spaltenzahl")
    lauf = $1
    key = verbindung(lauf, $2, $3, $4, $5)
    if (datei == 3) {
        erwarte($6 ~ /^(SONSTIGE|UEBERNAHME|SCHREIBEN)$/, "Unbekannte Verbindungsart " key)
        ausleihe(key, lauf)
    } else {
        erwarte($6 == "anzeigename" && $7 == "1.0.0" && $10 == "LOADED", "Unerwartete Katalogprüfung " key)
        start = zeitmarke($8, lauf)
        ende = zeitmarke($9, lauf)
        erwarte(start <= ende, "Verkehrte Kataloggrenzen " key)
        laden[key]++
        ladedauer[key] += ende - start
    }
    next
}

END {
    if (abbruch) exit 2
    erwarte(datei == 4, "Unvollständiger Eingabesatz")
    for (paar = 1; paar <= paare; paar++) {
        for (anzahl = 1; anzahl <= 2; anzahl++) {
            lauf = name(paar, anzahl)
            erwarte(lauf in soll_dauer && oracle[lauf] && lauf in lauf_start && lauf in lauf_ende &&
                lauf_ende[lauf] - lauf_start[lauf] == soll_dauer[lauf], "A-Laufzeit oder Orakel fehlt " lauf)
            schreibsumme = ladesumme = 0
            for (rep = 1; rep <= anzahl; rep++) {
                key = lauf "-" rep
                erwarte(key in erster_abruf && key in letzter_commit && laden[key] > 0, "Replikatmarke fehlt " key)
                schreibsumme += commits[key]
                ladesumme += laden[key]
                printf "%s\t%d\t%d\t%d\t%.0f\t%.0f\t%.0f\t%.0f\t%d\t%d\t%.0f\n", key, paar, anzahl, rep, \
                    lauf_start[lauf], lauf_ende[lauf], erster_abruf[key], letzter_commit[key], commits[key], \
                    laden[key], ladedauer[key] > fenster
            }
            erwarte(schreibsumme == jobs && ladesumme == jobs + anzahl, "Unerwartete Commit- oder Ladezahl " lauf)
        }
    }
}
