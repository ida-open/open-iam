# Die ersten drei Dateien führen das Soll und die erlaubten Driving-Kennungen. Die übrigen sind die aktuellen Berichte der beiden Testkit-Linien.
function fehler(text) {
    print "contract-test: Katalog: " text > "/dev/stderr"
    rot = 1
}

function kennung(text) {
    return text ~ /^[A-Za-z0-9._-]+$/
}

function sollEintrag(verzeichnis,    i, n, pflicht) {
    if (($1 != "blf-testing" && $1 != "open-iam-testing") || !kennung($2) || !kennung($3) ||
        NF != (verzeichnis == "module" ? 4 : 3) || $2 in sollLinie) {
        fehler("ungültiger Soll-Eintrag " FILENAME ":" FNR)
        return
    }
    sollLinie[$2] = $1
    sollName[$2] = $3
    sollVerzeichnis[$2] = verzeichnis
    sollAnzahl[verzeichnis, $1]++
    if (verzeichnis != "module") return
    n = split($4, pflicht, " ")
    if (!n) fehler($3 " ohne Pflichtfall")
    for (i = 1; i <= n; i++) {
        if (!kennung(pflicht[i]) || ($2 SUBSEP pflicht[i]) in sollPflicht) {
            fehler($3 " mit ungültigem oder doppeltem Pflichtfall " pflicht[i])
        } else sollPflicht[$2, pflicht[i]] = 1
    }
}

function istEintrag(linie, verzeichnis, id, faelle, weitere,    n, i, teile, identitaet, fall, label, adapter, anzahl, j) {
    label = linie "/" verzeichnis " " id
    if (!kennung(id)) fehler("ungültige portId in " label)
    if (++registriert[linie, verzeichnis, id] > 1) fehler(label " ist doppelt registriert")
    eintrag++
    if (id in sollLinie) {
        if (sollLinie[id] != linie || sollVerzeichnis[id] != verzeichnis) {
            fehler(label " gehört nach " sollLinie[id] "/" sollVerzeichnis[id] " (" sollName[id] ")")
        } else istKatalog[id]++
    } else fehler(label " hat keine Kennung im Soll")
    anzahl = split(weitere, adapter, " ")
    for (j = 1; j <= anzahl; j++) {
        if (!kennung(adapter[j])) fehler(label " mit ungültiger Adapterkennung")
    }
    n = split(faelle, teile, " ")
    if (n == 0) fehler(label " ohne Fall" (id in sollName ? " (" sollName[id] ")" : ""))
    for (i = 1; i <= n; i++) {
        if (split(teile[i], identitaet, "/") != 3 ||
            !kennung(identitaet[1]) || !kennung(identitaet[2]) || !kennung(identitaet[3])) {
            fehler(label " mit ungültiger Fallidentität " teile[i])
            continue
        }
        fall = identitaet[2]
        if (++fixtureImEintrag[eintrag, fall] > 1) fehler(label " führt Fixture " fall " mehrfach")
        if (identitaet[1] != id) fehler(label " führt den Fall " fall " eines anderen Ports " identitaet[1])
        if (++zugeordnet[linie, teile[i]] > 1) fehler(label " führt den Fall " fall " mehrfach")
        for (j = 1; j <= anzahl; j++) {
            if (++zugeordnet[linie, id "/" fall "/" adapter[j]] > 1) fehler(label " führt den Lauf für " adapter[j] " mehrfach")
        }
        if (verzeichnis == "module") {
            if (!((id SUBSEP fall) in sollPflicht)) fehler(label " führt unbekannten Pflichtfall " fall)
            if (++istPflicht[id, fall] > 1) fehler(label " führt Pflichtfall " fall " mehrfach")
        }
    }
}

BEGIN { FS = "\t" }
FILENAME == ARGV[1] || FILENAME == ARGV[2] || FILENAME == ARGV[3] {
    if ($0 !~ /^#/ && NF) {
        verzeichnis = FILENAME == ARGV[1] ? "driven" : (FILENAME == ARGV[2] ? "module" : "driving")
        sollEintrag(verzeichnis)
    }
    next
}
FNR == 1 {
    linie = FILENAME == ARGV[4] ? "blf-testing" : "open-iam-testing"
}
$0 == "],\"kataloge\":[" {
    if (++abschnitte[linie] > 1) fehler(linie " führt das Register mehrfach")
    next
}
/^\{"katalog":/ && abschnitte[linie] == 1 {
    if ($0 !~ /^\{"katalog":"(driven|driving|module)","portId":"[^"]*","faelle":"[^"]*"(,"weitereAdapter":"[^"]+")?\},?$/) {
        fehler(linie " mit ungültiger Registrierungszeile " FNR)
    } else {
        split($0, feld, "\"")
        istEintrag(linie, feld[4], feld[8], feld[12], feld[14] == "weitereAdapter" ? feld[16] : "")
    }
    next
}
/^\{"ruleId":/ && !abschnitte[linie] {
    split($0, feld, "\"")
    if (feld[6] != "portId" || feld[10] != "modul" || !kennung(feld[4]) || !kennung(feld[8]) || !kennung(feld[12])) {
        fehler(linie " mit ungültiger Fallzeile " FNR)
    } else befunde[linie, feld[8] "/" feld[4] "/" feld[12]]++
}
END {
    if (sollAnzahl["driven", "blf-testing"] != 28 || sollAnzahl["driven", "open-iam-testing"] != 3 ||
        sollAnzahl["module", "blf-testing"] != 6 || sollAnzahl["module", "open-iam-testing"]) {
        fehler("Soll-Register widersprechen dem Umfang der geschlossenen Listen")
    }
    if (!abschnitte["blf-testing"]) fehler("Register von blf-testing fehlt")
    if (!abschnitte["open-iam-testing"]) fehler("Register von open-iam-testing fehlt")
    for (id in sollLinie) {
        if (sollVerzeichnis[id] != "driving" && !istKatalog[id]) fehler(sollLinie[id] "/" sollVerzeichnis[id] " " id " fehlt (" sollName[id] ")")
    }
    for (key in sollPflicht) {
        split(key, feld, SUBSEP)
        if (!istPflicht[key]) fehler(sollLinie[feld[1]] "/module " feld[1] " ohne Pflichtfall " feld[2])
    }
    for (key in zugeordnet) {
        split(key, feld, SUBSEP)
        if (zugeordnet[key] != befunde[key]) fehler(feld[1] " Fall " feld[2] " weicht vom Fallbericht ab")
    }
    for (key in befunde) {
        split(key, feld, SUBSEP)
        if (!(key in zugeordnet)) fehler(feld[1] " Fall " feld[2] " ohne Registrierung")
    }
    if (rot) exit 2
}
