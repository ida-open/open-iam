#!/usr/bin/env bash
# spec-abdeckung.sh — das Werkzeug `make spec-abdeckung` (SPEC-545 Anm. 12, SPEC-121 Nr. 4; ADR-0111, ADR-0113, ADR-0114).
# Aufruf: spec-abdeckung.sh [--wurzel <verz>]
# Gelesen wird ab <verz>, ohne --wurzel ab der Wurzel dieses Repositorys:
#   spec/lastenheft.md, spec/specification.md       Kennungen, Gliederung, Festlegungen eines Werkzeugs (§7)
#   build/stempel/abdeckung/herkunft                Ergebnis je Einheit test-<Projekt>-jdk<z> des letzten make test
#   build/reports/contract-test/herkunft            Module der Vertragsfaelle; je Modul <modul>/contract-test.json
#   build/stempel/einheiten                        Registrierte Integrationskennungen des letzten make test
#   stempel/integration-*                          Form und Eingangsbindung des Integrationsstempels
#   *.kt und *.java unter einem Verzeichnis src/    verfolgte und neue, nicht ignorierte Dateien (git ls-files)
# Geschrieben werden build/spec-abdeckung/faelle.tsv (Fallliste, Nr. 3 a)) und docs/developer/spec-abdeckung.md
# (Matrix, Nr. 3 b)), beide ohne Datum, Rechner und Commit. Fehler vor der Ablage lassen beide Dateien unverändert.
# Der Linkbefund belässt eine vorhandene Matrix unverändert und hält ihre Ausgabe an.
# Tag (Nr. 1): eine Zeile eines KDoc (`/** … */`), die nach `/**` bzw. `*` und Leerraum mit `@spec` beginnt; das KDoc
# steht unmittelbar vor einer Klasse oder einem Fall, dazwischen allein Annotationen. Erstes Wort die Kennung, nach
# `LH-FA-<NN>` ein Wort Happy, Boundary oder Negative als Kriterium, der Rest Freitext. Ein Tag der Klasse gilt fuer
# jeden ihrer Faelle; eine Kennung, die Klasse und Fall beide tragen, zaehlt einmal, mit Freitext des Falls.
# Fall und Klasse eines Falls liefert die Erkennung von make umzugsbilanz (SPEC-544 Anm. 11 Nr. 2).
# Art (Nr. 2): src/test Unit, src/integration Integration, src/durchstich E2E; ein anderer Quellsatz und ein Fall der
# Art Unit eines Projekts ohne Zeile in der Herkunft zaehlen nicht und stehen als Hinweis. Ergebnis Unit: das der
# Einheit, bei PASS fuer einen Fall mit @Disabled (am Fall oder an der Klasse) `nicht gelaufen`; Integration und E2E
# `nicht bewertet`.
# Matrix (Nr. 3 b)): die Tabelle hat eine Zeile je Kennung, die ein Fall oder ein Bericht nennt, bei LH-FA-<NN> je
# Kriterium; Ohne Nachweis fuehrt jede SPEC-<NNN> ausser denen der Tabelle in §7, jedes LH-FA-<NN> je Kriterium und
# jedes LH-QA-<NN>, das kein Fall nennt.
# Zusage: Exit 0 ohne Befund, auch mit Festlegungen ohne Nachweis. Exit 1 mit Befund: `ohne-kennung` (`@spec` ohne
# Wort), `ohne-ziel` (kein gebundener Fall oder Klasse), `nicht-definiert` (Kennung fehlt) oder
# `stelle-nicht-definiert` (Stelle oder Bereich nach Nr. 1 c) fehlt); ebenso Berichtskennungen und Matrixziele.
# Exit 2 vor Exit 1: fehlende Spec-Datei, fehlende
# Herkunft, fehlender oder unlesbarer Vertragsbericht oder scheiterndes Werkzeug. Befunde auf stdout als
# `pfad:zeile: grund: kennung`, beim Stellenbefund gefolgt von der Stelle. Hinweise und Summe beginnen mit
# `spec-abdeckung:`.
# Grenze (Nr. 6): Der Lauf prueft die Existenz der Stelle. Das Review haelt ihren Wortlaut gegen den Test.
# Kopplung: die Erkennung ERKENNUNG in tools/repo/umzugsbilanz.sh (gelesen zwischen `read -r -d '' ERKENNUNG <<'AWK'`
# und `AWK`; SPEC_ABDECKUNG_UMZUGSBILANZ nennt eine andere Datei), die Zeilenform der Herkunft und des Berichts in
# tools/repo/stempel.sh, der Aufbau des Integrationsstempels in harness/sensors/stempel-check.md, die Beispiele und
# Mutationen in tools/repo/spec-abdeckung-selbsttest.sh.
set -euo pipefail
export LC_ALL=C

skriptdatei="$(readlink -f "${BASH_SOURCE[0]}")" || { echo "spec-abdeckung: Werkzeugpfad ist unlesbar" >&2; exit 2; }
skript="${skriptdatei%/*}"
werkzeugwurzel="$(cd "$skript/../.." && pwd -P)"
wurzel="$werkzeugwurzel"
while [ $# -gt 0 ]; do
	case "$1" in
	--wurzel)
		[ $# -ge 2 ] || { echo "spec-abdeckung: --wurzel ohne Wert" >&2; exit 2; }
		wurzel="$(cd "$2" && pwd -P)" || { echo "spec-abdeckung: $2 ist kein Verzeichnis" >&2; exit 2; }
		shift 2
		;;
	*) echo "spec-abdeckung: unbekannte Option $1" >&2; exit 2 ;;
	esac
done
umzugsbilanz="${SPEC_ABDECKUNG_UMZUGSBILANZ:-$skript/umzugsbilanz.sh}"

arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
die() { echo "spec-abdeckung: $*" >&2; exit 2; }

hashdaten="${SPEC_ABDECKUNG_FIXTURE_HASHES:-}"
if [ "$wurzel" = "$werkzeugwurzel" ] && [ -n "$hashdaten" ]; then
	die "Fixture-Hashdaten gelten nur ausserhalb des Werkzeugbaums"
fi

# Der echte Hashleser gehoert zum eigenen Werkzeugbaum. Gestellte Baeume bekommen Hashausgaben als Eingabedateien.
integrationshash_lesen() {
	local kennung="$1" datei
	if [ "$wurzel" = "$werkzeugwurzel" ]; then
		bash "$skript/stempel.sh" integration-hash "$kennung"
		return
	fi
	[ -n "$hashdaten" ] || die "Hashpruefung ausserhalb des Werkzeugbaums braucht explizite Fixture-Hashdaten"
	datei="$hashdaten/$kennung"
	[ -f "$datei" ] && [ -r "$datei" ] && cat "$datei"
}

cd "$wurzel"
lastenheft=spec/lastenheft.md
spezifikation=spec/specification.md
herkunft=build/stempel/abdeckung/herkunft
vertrag=build/reports/contract-test
for f in "$lastenheft" "$spezifikation"; do
	[ -f "$f" ] && [ -r "$f" ] || die "$f fehlt"
done
[ -f "$herkunft" ] && [ -s "$herkunft" ] || die "$herkunft fehlt — make test"
[ -f "$vertrag/herkunft" ] && [ -s "$vertrag/herkunft" ] || die "$vertrag/herkunft fehlt — make test"

# Ergebnis je Einheit: `H kennung ergebnis`.
awk -F '\t' 'NF >= 4 && $1 ~ /^test-/ { printf "H\t%s\t%s\n", $1, $4 }' "$herkunft" >"$arbeit/eingang" ||
	die "die Herkunft ist unlesbar"
# Vertragsfaelle: `C ruleId portId modul ergebnis pfad zeile`, je Modul aus der Herkunft der Vertragsfaelle.
: >"$arbeit/vertraege"
while read -r modul _; do
	[ -n "$modul" ] || continue
	bericht="$vertrag/$modul/contract-test.json"
	[ -f "$bericht" ] && [ -s "$bericht" ] || die "$bericht fehlt — make test"
	awk -v b="$bericht" '
		function feld(n,   r) {
			if (!match($0, "\"" n "\":\"[^\"]*\"")) return ""
			r = substr($0, RSTART + length(n) + 4, RLENGTH - length(n) - 5)
			return r
		}
		NR == 1 {
			if ($0 !~ /^\{"gate":"contract-test","status":"(PASS|FAIL|ERROR)","befunde":\[$/) {
				print "kopf" > "/dev/stderr"; exit 3
			}
			next
		}
		$0 == "]}" && !geschlossen && !komma { geschlossen = 1; next }
		$0 == "],\"kataloge\":[" && !geschlossen && !katalogabschnitt && !komma { katalogabschnitt = 1; next }
		/^\{"katalog":.*\},?$/ && !geschlossen && katalogabschnitt && (katalogzeilen == 0 || komma) {
			katalogzeilen++; komma = ($0 ~ /,$/)
			faelle = split(feld("faelle"), liste, " ")
			for (i = 1; i <= faelle; i++) {
				if (split(liste[i], fall, "/") == 3)
					printf "K\t%s\t%s\t%s\t%s\t%s\t%d\t%s\n", fall[2], fall[1], fall[3], feld("weitereAdapter"), b, NR, feld("portId")
			}
			next
		}
		/^\{"ruleId":/ && !geschlossen && !katalogabschnitt && (n == 0 || komma) {
			r = feld("ruleId"); p = feld("portId"); m = feld("modul"); e = feld("ergebnis")
			if (r == "" || p == "" || e !~ /^(PASS|FAIL)$/ || $0 !~ /\},?$/) {
				print "zeile " NR > "/dev/stderr"; exit 3
			}
			printf "C\t%s\t%s\t%s\t%s\t%s\t%d\n", r, p, m, e, b, NR
			n++; komma = ($0 ~ /,$/); next
		}
		{ print "zeile " NR > "/dev/stderr"; exit 3 }
		END { if (n == 0 || !geschlossen) exit 3 }
	' "$bericht" >>"$arbeit/vertraege" 2>"$arbeit/fehler" || die "$bericht ist unlesbar ($(head -n 1 "$arbeit/fehler"))"
done <"$vertrag/herkunft"

# Die Anmeldung liegt im Kataloganhang. Erst nach den Katalogen beider Berichte ist ihre Zuordnung eindeutig.
read -r -d '' ADAPTERLAEUFE <<'AWK' || true
BEGIN { FS = OFS = "\t" }
function registriere(paar, modul) {
	if (soll[paar, modul]++) ungueltig(paar)
}
function ungueltig(paar) {
	fehler[paar, $6, $7] = 1
	gesperrt[paar] = 1
}
phase == "katalog" && $1 == "K" {
	paar = $3 SUBSEP $2
	if ($5 != "") mehrere[paar] = 1
	if (paar in bericht || $3 != $8) ungueltig(paar)
	if (!(paar in bericht)) { bericht[paar] = $6; zeile[paar] = $7 }
	registriere(paar, $4)
	anzahl = split($5, adapter, " ")
	for (i = 1; i <= anzahl; i++) registriere(paar, adapter[i])
	next
}
phase == "lauf" && $1 == "C" {
	paar = $3 SUBSEP $2
	if (!(paar in mehrere)) {
		if (portkennung[$3, $2]++) print "B", $6, $7, "vertrag-kennung-doppelt", $2, "portId=" $3
		else {
			print
			if ($5 == "PASS") print "CV", $2, $3, 1
		}
		next
	}
	if (paar in gesperrt) next
	if ($6 != bericht[paar] || !((paar, $4) in soll) || ist[paar, $4]++) {
		print "B", $6, $7, "vertrag-kennung-doppelt", $2, "portId=" $3
		next
	}
	print
	if ($5 != "PASS") unvollstaendig[paar] = 1
}
END {
	for (k in fehler) {
		split(k, teile, SUBSEP)
		if ((teile[1], teile[2]) in mehrere)
			print "B", teile[3], teile[4], "vertrag-registrierung-ungueltig", teile[2], "portId=" teile[1]
	}
	for (k in soll) {
		split(k, teile, SUBSEP)
		paar = teile[1] SUBSEP teile[2]
		if (!(paar in mehrere) || paar in gesperrt || ist[k]) continue
		unvollstaendig[paar] = 1
		print "B", bericht[paar], zeile[paar], "vertrag-lauf-fehlt", teile[2], "portId=" teile[1] " modul=" teile[3]
	}
	for (paar in mehrere) {
		if (paar in gesperrt) continue
		split(paar, teile, SUBSEP)
		print "CV", teile[2], teile[1], (paar in unvollstaendig ? 0 : 1)
	}
}
AWK
awk "$ADAPTERLAEUFE" phase=katalog "$arbeit/vertraege" phase=lauf "$arbeit/vertraege" >"$arbeit/adapterlaeufe" ||
	die "die Zuordnung der Vertragslaeufe scheitert"

# Integrationsstatus beziehen sich auf die registrierten Einheiten im ausgewerteten Baum.
einheiten=build/stempel/einheiten
[ -f "$einheiten" ] && [ -r "$einheiten" ] || die "$einheiten fehlt oder ist unlesbar — make test"
awk '
	/^[[:space:]]*integration(-|[[:space:]]|$)/ {
		if ($0 !~ /^integration-[A-Za-z0-9._-]+-jdk[0-9]+$/ || gesehen[$0]++) {
			printf "%s Zeile %d: formwidrige oder doppelte Integrationskennung\n", FILENAME, FNR > "/dev/stderr"
			exit 2
		}
		print
	}
' "$einheiten" >"$arbeit/integration-einheiten" || die "$einheiten ist nicht auswertbar"
sort "$arbeit/integration-einheiten" >"$arbeit/integration-sortiert" || die "Sortieren der Integrationskennungen scheitert"
: >"$arbeit/integration-zeilen"
while IFS= read -r kennung; do
	stempel="stempel/$kennung"
	status="nicht bewertet"
	if [ -L "$stempel" ] || { [ -e "$stempel" ] && [ ! -f "$stempel" ]; }; then
		grund="Stempelform ungültig"
	elif [ ! -e "$stempel" ]; then
		grund="Stempel fehlt"
	else
		[ -r "$stempel" ] || die "$stempel ist unlesbar"
		stempelhash="$(awk -v kennung="$kennung" '
			NR == 1 && $0 == "format 1" { format = 1 }
			NR == 2 && $0 == "einheit " kennung { einheit = 1 }
			NR == 3 && $0 ~ /^hash [0-9a-f]+$/ && length($0) == 69 { hash = substr($0, 6) }
			NR == 4 && $0 == "ergebnis PASS" { ergebnis = 1 }
			END { if (NR == 4 && format && einheit && hash != "" && ergebnis) print hash }
		' "$stempel")" || die "$stempel ist unlesbar"
		[ "$(tail -c 1 -- "$stempel" | wc -l)" -eq 1 ] || stempelhash=""
		if [ -z "$stempelhash" ]; then
			grund="Stempelform ungültig"
		else
			integrationshash_lesen "$kennung" >"$arbeit/integration-hash" ||
				die "Hashaufruf fuer $kennung gescheitert"
			eingangshash="$(awk '
				END {
					if (NR != 1 || !($0 ~ /^nicht-stempelbar \(.+\)$/ || ($0 ~ /^[0-9a-f]+$/ && length($0) == 64)))
						exit 2
					print
				}
			' "$arbeit/integration-hash")" || die "Ausgabe des Hashaufrufs fuer $kennung ist ungueltig"
			if [[ "$eingangshash" == "nicht-stempelbar ("* ]]; then
				grund="Einheit nicht stempelbar"
			elif [ "$stempelhash" != "$eingangshash" ]; then
				grund="Eingangshash weicht ab"
			else
				status="Einheit PASS"
				grund="[Stempel](../../$stempel)"
			fi
		fi
	fi
	printf 'I\t%s\t%s\t%s\n' "$kennung" "$status" "$grund" >>"$arbeit/integration-zeilen" ||
		die "die Integrationszeilen sind nicht ablegbar"
done <"$arbeit/integration-sortiert"

# Definitionen: `L id` (Lastenheft), `V id` (Verfeinerung), `S id`, `K id` (Katalog), `W id` (§7).
# Linkkandidat: Q Kennung Datei Anker Definitionszeile Form (Ueberschrift oder Tabelle); J Kennung Anker Zeile.
# Berichtsbereiche: E Praefix Breite Untergrenze Obergrenze Datei Anker Zeile; U Elternkennung Untergrenze
# Obergrenze Datei Anker Zeile.
# Gliederung: `P id abschnitt [anm]` bindet die Kennung an die Zeile ihrer Ueberschrift oder an eine Tabellenzelle.
# `G abschnitt anm nummer buchstabe` fuehrt die vorhandenen Marker; der jeweils gelesene Marker steht zuletzt.
read -r -d '' DEFINITIONEN <<'AWK' || true
function anker(s) {
	sub(/^#{1,6}([ \t]+|$)/, "", s); sub(/[ \t]+$/, "", s)
	s = tolower(s)
	gsub(/[^[:alnum:] \t_-]/, "", s)
	gsub(/[ \t]/, "-", s)
	return s
}
function zelle(s) {
	sub(/^[ \t]+/, "", s)
	sub(/[ \t]*\|.*$/, "", s)
	sub(/[ \t]+$/, "", s)
	if (s ~ /^`[^`]*`$/) s = substr(s, 2, length(s) - 2)
	return s
}
function link(id, form) { printf "Q\t%s\t%s\t%s\t%d\t%s\n", id, FILENAME, abschnittanker, FNR, form }
function grenzen(s, g,   n) {
	n = split(s, g, /–/)
	if (n == 1) g[2] = g[1]
	return n <= 2 && g[1] ~ /^[0-9]+$/ && g[2] ~ /^[0-9]+$/
}
function vertragstabelle(s,   spalten, g, p, b, ziel, id) {
	gsub(/\\./, "?", s)
	split(s, spalten, /\|/)
	if (stamm == "bereiche-der-vertragskennungen") {
		p = zelle(spalten[1]); b = zelle(spalten[2])
		if (p ~ /^[A-Z][A-Z0-9]*(-[A-Z0-9]+)*$/ && b ~ /^[1-9][0-9]*$/ && grenzen(zelle(spalten[3]), g) &&
			length(g[1]) == b && length(g[2]) == b)
			printf "E\t%s\t%s\t%s\t%s\t%s\t%s\t%d\n", p, b, g[1], g[2], FILENAME, abschnittanker, FNR
	} else if (stamm == "kanonische-matrixziele") {
		id = zelle(spalten[2])
		ziel = zelle(spalten[1])
		if (id !~ /^[A-Z][A-Z0-9]*(-[A-Z0-9]+)*-[0-9]+(\.[1-9][0-9]*)?$/) return
		if (match(ziel, /\]\(#[^()]+\)$/)) ziel = substr(ziel, RSTART + 3, RLENGTH - 4)
		else ziel = (ziel == "" ? "-" : ziel)
		printf "J\t%s\t%s\t%d\n", id, ziel, FNR
	} else if (teilspalte && grenzen(zelle(spalten[teilspalte]), g) &&
		g[1] ~ /^[1-9][0-9]*$/ && g[2] ~ /^[1-9][0-9]*$/) {
		id = zelle(spalten[1])
		if (id ~ /^[A-Z][A-Z0-9]*(-[A-Z0-9]+)*-[0-9]+$/)
			printf "U\t%s\t%s\t%s\t%s\t%s\t%d\n", id, g[1], g[2], FILENAME, abschnittanker, FNR
	}
}
function tabellenbindung(id, s,   spalten, anzahl, i, anm) {
	gsub(/\\./, "?", s)
	anzahl = split(s, spalten, /\|/)
	for (i = 2; i <= anzahl; i++) {
		anm = spalten[i]
		sub(/^[ \t]+/, "", anm); sub(/[ \t]+$/, "", anm)
		anm = zelle(anm)
		if (anm ~ /^Anm[.][ \t]+[1-9][0-9]*$/) {
			sub(/^Anm[.][ \t]+/, "", anm)
			printf "P\t%s\t%s\t%s\n", id, abschnitt, anm
		}
	}
}
function gliederungsmarke(b) { printf "G\t%s\t%s\t%s\t%s\n", abschnitt, anmerkung, nummer, b }
FNR == 1 { zaun = ""; werkzeug = 0; abschnitt = 0; anmerkung = nummer = "" }
# Nur die Oeffnung liest einen Listenmarker. Die Schliessmarke steht auf ihrer eingerueckten Zeile.
{
	zaunzeile = $0
	if (zaun == "") sub(/^[ \t]*([-+*]|[0-9]{1,9}[.)])[ \t]+/, "", zaunzeile)
}
match(zaunzeile, /^[ \t]*(```+|~~~+)/) {
	marke = substr(zaunzeile, 1, RLENGTH); rest = substr(zaunzeile, RLENGTH + 1)
	sub(/^[ \t]*/, "", marke)
	if (zaun == "") zaun = marke
	else if (index(marke, zaun) == 1 && rest ~ /^[ \t]*$/) zaun = ""
	next
}
zaun != "" { next }
/^#{1,6}([ \t]|$)/ {
	stamm = anker($0); abschnittanker = stamm
	if (stamm != "") {
		if (stamm in ankerzahl) abschnittanker = stamm "-" ankerzahl[stamm]
		ankerzahl[stamm]++
	}
}
datei == "L" && /^#{1,6}[ \t]+LH-(FA|QA|RB)-[0-9]+([ \t]|$)/ {
	id = $0; sub(/^#{1,6}[ \t]+/, "", id); sub(/[ \t].*$/, "", id)
	printf "L\t%s\n", id
	link(id, "U")
	next
}
datei != "S" { next }
/^#{1,6}([ \t]|$)/ {
	abschnitt = FNR; anmerkung = nummer = ""; teilspalte = 0
	if ($0 ~ /^## /) werkzeug = ($0 ~ /^## 7\. Festlegungen der Harness-Werkzeuge/) ? 1 : 0
}
{ tabelle = match($0, /^[ \t]*\|[ \t]*/); if (tabelle) zellen = substr($0, RLENGTH + 1) }
!tabelle { teilspalte = 0 }
werkzeug == 2 && !tabelle { werkzeug = 0 }
werkzeug == 1 && tabelle { werkzeug = 2 }
/^#{1,6}[ \t]+SPEC-[0-9]+([ \t]|$)/ {
	id = $0; sub(/^#{1,6}[ \t]+/, "", id); sub(/[ \t].*$/, "", id)
	printf "S\t%s\n", id
	printf "P\t%s\t%s\n", id, abschnitt
	link(id, "U")
	next
}
/^#{1,6}[ \t]+LH-FA-[0-9]+\.[a-z]([ \t]|$)/ {
	id = $0; sub(/^#{1,6}[ \t]+/, "", id); sub(/[ \t].*$/, "", id)
	printf "V\t%s\n", id
	link(id, "U")
	next
}
tabelle {
	spaltenzahl = split(zellen, spalte, /\|/)
	for (i = 1; i <= spaltenzahl; i++)
		if (zelle(spalte[i]) == "Vertragsteilnummern nach Anm. 12 Nr. 2 b)") teilspalte = i
	vertragstabelle(zellen)
	id = zelle(zellen)
	if (id ~ /^SPEC-[0-9]+$/) {
		printf "S\t%s\n", id
		if (werkzeug == 2) printf "W\t%s\n", id
		tabellenbindung(id, zellen)
		link(id, "T")
	} else if (id !~ /^LH-/ && id ~ /^[A-Z][A-Z0-9]*(-[A-Z0-9]+)*-[0-9]+$/) {
		printf "K\t%s\n", id
		link(id, "T")
	}
	next
}
match($0, /^Anm[.][ \t]+[1-9][0-9]*:/) {
	anmerkung = substr($0, 1, RLENGTH - 1); sub(/^Anm[.][ \t]+/, "", anmerkung)
	nummer = ""; gliederungsmarke("")
	next
}
match($0, /^[1-9][0-9]*[.][ \t]+/) {
	nummer = substr($0, 1, index($0, ".") - 1); gliederungsmarke("")
	next
}
match($0, /^[ \t]*[-+*][ \t]+(\([a-z]\)|[a-z]\))([ \t]|$)/) {
	gliederungsmarke(substr($0, index($0, ")") - 1, 1))
}
AWK
{
	LC_ALL=C.UTF-8 awk -v datei=L "$DEFINITIONEN" "$lastenheft"
	LC_ALL=C.UTF-8 awk -v datei=S "$DEFINITIONEN" "$spezifikation"
} >"$arbeit/definitionen" || die "das Lesen der Spezifikation scheitert"
cat "$arbeit/definitionen" "$arbeit/adapterlaeufe" >>"$arbeit/eingang" || die "die Ablage der Eingaenge scheitert"

# Quelltext: `pfad SOH zeile SOH inhalt` je Zeile jeder Datei unter src/.
git ls-files -z -c -o --exclude-standard -- '*.kt' '*.java' >"$arbeit/liste" 2>"$arbeit/fehler" ||
	die "git ls-files scheitert: $(head -n 1 "$arbeit/fehler")"
tr '\000' '\n' <"$arbeit/liste" | awk '/(^|\/)src\//' | tr '\n' '\000' >"$arbeit/quellen" ||
	die "die Liste der Quellen scheitert"
: >"$arbeit/dump" || die "die Ablage der Quellen scheitert"
if [ -s "$arbeit/quellen" ]; then
	xargs -0 awk '{ printf "%s\001%d\001%s\n", FILENAME, FNR, $0 }' <"$arbeit/quellen" >"$arbeit/dump" ||
		die "das Lesen der Quellen scheitert"
fi

# Faelle und Klassen aus der Erkennung von umzugsbilanz: `X F klasse methode ort pfad zeile`, `A pfad zeile grund`.
[ -f "$umzugsbilanz" ] || die "$umzugsbilanz fehlt"
ERKENNUNG="$(awk '/^read -r -d .. ERKENNUNG <<.AWK. \|\| true$/ { p = 1; next } p && /^AWK$/ { exit } p' "$umzugsbilanz")" ||
	die "$umzugsbilanz ist unlesbar"
[ -n "$ERKENNUNG" ] || die "die Erkennung fehlt in $umzugsbilanz"
awk -v stand=X -v praefix="" "$ERKENNUNG" "$arbeit/dump" | awk -F '\t' '$1 == "X" && $2 == "F" || $1 == "A"' \
	>>"$arbeit/eingang" || die "die Erkennung scheitert"

# Tags: `T pfad K klasse zeile kennung kriterium freitext`, `T pfad C fallzeile zeile …`, `D pfad K|C klasse|zeile`
# fuer @Disabled, `B pfad zeile grund kennung` fuer ohne-kennung und ohne-ziel.
read -r -d '' TAGS <<'AWK' || true
BEGIN { FS = "\001" }
function trim(s) { sub(/^[ \t]+/, "", s); sub(/[ \t]+$/, "", s); return s }
function anfang(p) {
	datei = p; java = (p ~ /[.]java$/); imK = 0; imC = 0; kn = 0; offen = 0; aTest = 0; aDis = 0; klammer = 0
}
function befund(z, grund, k) { printf "B\t%s\t%s\t%s\t%s\n", datei, z, grund, (k == "" ? "-" : k) }
function verwaist(   i) {
	for (i = 1; i <= kn; i++) if (kk[i] != "") befund(kz[i], "ohne-ziel", kk[i])
	offen = 0; kn = 0
}
function kdoc(s, z,   w, n, k, r, krit) {
	s = trim(s)
	if (substr(s, 1, 3) == "/**") s = substr(s, 4)
	else if (substr(s, 1, 1) == "*" && substr(s, 1, 2) != "*/") s = substr(s, 2)
	sub(/\*\/.*$/, "", s)
	s = trim(s)
	if (s !~ /^@spec([ \t]|$)/) return
	r = trim(substr(s, 6))
	n = split(r, w, /[ \t]+/)
	kn++; kz[kn] = z
	if (n == 0 || w[1] == "") { kk[kn] = ""; befund(z, "ohne-kennung", ""); return }
	k = w[1]; krit = "-"
	r = trim(substr(r, length(k) + 1))
	if (k ~ /^LH-FA-[0-9]+$/ && (w[2] == "Happy" || w[2] == "Boundary" || w[2] == "Negative")) {
		krit = w[2]; r = trim(substr(r, length(krit) + 1))
	}
	gsub(/[ \t]+/, " ", r)
	kk[kn] = k; kr[kn] = krit; kf[kn] = (r == "" ? "-" : r)
}
function annotationen(s,   name, rest, i, c, t) {
	while (match(s, /^@[A-Za-z_][A-Za-z0-9_.:]*/)) {
		name = substr(s, 2, RLENGTH - 1); s = substr(s, RLENGTH + 1)
		sub(/^.*[.:]/, "", name)
		if ((name == "Test" || name == "TestFactory" || name == "ParameterizedTest") && aTest == 0) aTest = zeile
		if (name == "Disabled") aDis = 1
		if (substr(s, 1, 1) == "(") {
			t = 0
			for (i = 1; i <= length(s); i++) {
				c = substr(s, i, 1)
				if (c == "(") t++
				else if (c == ")") { t--; if (t == 0) break }
			}
			if (t > 0) { klammer = t; return "" }
			s = substr(s, i + 1)
		}
		s = trim(s)
	}
	return s
}
function deklaration(d,   name, i, fall) {
	name = ""
	gsub(/(^|[^A-Za-z0-9_])fun[ \t]+`[^`]*`/, " fun f", d)
	if (match(d, /(^|[^A-Za-z0-9_])(class|interface|object|enum|record)[ \t]+`?[A-Za-z_][A-Za-z0-9_]*/)) {
		name = substr(d, RSTART, RLENGTH); sub(/^.*[ \t]`?/, "", name)
	}
	fall = (name == "" && aTest > 0 && (java ? d ~ /\(/ : d ~ /(^|[^A-Za-z0-9_])fun[ \t]/))
	if (fall && aDis) printf "D\t%s\tC\t%s\n", datei, aTest
	if (name != "" && aDis) printf "D\t%s\tK\t%s\n", datei, name
	if (offen) {
		if (name != "") {
			for (i = 1; i <= kn; i++) if (kk[i] != "")
				printf "T\t%s\tK\t%s\t%s\t%s\t%s\t%s\n", datei, name, kz[i], kk[i], kr[i], kf[i]
			offen = 0; kn = 0
		} else if (fall) {
			for (i = 1; i <= kn; i++) if (kk[i] != "")
				printf "T\t%s\tC\t%s\t%s\t%s\t%s\t%s\n", datei, aTest, kz[i], kk[i], kr[i], kf[i]
			offen = 0; kn = 0
		} else verwaist()
	}
	aTest = 0; aDis = 0
}
{
	if ($1 != datei) { if (datei != "" && offen) verwaist(); anfang($1) }
	zeile = $2
	t = substr($0, length($1) + length($2) + 3)
	s = trim(t)
	if (imK) {
		kdoc(s, zeile)
		if (index(s, "*/")) { imK = 0; offen = (kn > 0) }
		next
	}
	if (imC) { if (index(s, "*/")) imC = 0; next }
	if (klammer > 0) {
		for (i = 1; i <= length(s) && klammer > 0; i++) {
			c = substr(s, i, 1)
			if (c == "(") klammer++
			else if (c == ")") klammer--
		}
		if (klammer > 0) next
		s = trim(substr(s, i))
		if (s == "") next
	}
	if (substr(s, 1, 3) == "/**" && substr(s, 1, 4) != "/**/") {
		if (offen) verwaist()
		kn = 0; delete kk; aTest = 0; aDis = 0
		kdoc(s, zeile)
		if (index(substr(s, 4), "*/")) offen = (kn > 0)
		else imK = 1
		next
	}
	if (s == "") { if (offen) verwaist(); next }
	if (substr(s, 1, 2) == "/*") { if (offen) verwaist(); imC = !index(substr(s, 3), "*/"); next }
	if (substr(s, 1, 2) == "//") { if (offen) verwaist(); next }
	if (substr(s, 1, 1) == "@") {
		s = annotationen(s)
		if (s == "") next
	}
	deklaration(s)
}
END { if (datei != "" && offen) verwaist() }
AWK
awk "$TAGS" "$arbeit/dump" >>"$arbeit/eingang" || die "das Lesen der Tags scheitert"

# Zusammenfuehrung: `R <Zeile der Fallliste>`, `B …` fuer jeden Befund, `I <Hinweis>`.
read -r -d '' ZUSAMMEN <<'AWK' || true
BEGIN { FS = OFS = "\t" }
$1 == "L" || $1 == "V" || $1 == "S" { def[$2] = 1; next }
$1 == "K" { def[$2] = katalog[$2] = 1; next }
$1 == "E" {
	k = $2 SUBSEP (++bereichzahl[$2])
	breite[k] = $3; minimum[k] = $4; maximum[k] = $5; bereichziel[k] = $6 OFS $7 OFS $8
	next
}
$1 == "U" {
	k = $2 SUBSEP (++teilzahl[$2])
	teilminimum[k] = $3; teilmaximum[k] = $4; teilziel[k] = $5 OFS $6 OFS $7
	next
}
$1 == "P" && NF == 3 { ueberschrift[$2] = $3; next }
$1 == "P" { tabellenabschnitt[$2, $4] = $3; next }
$1 == "G" { glieder[$2, $3, $4, $5] = 1; next }
$1 == "H" { n = $2; sub(/^test-/, "", n); sub(/-jdk[0-9a-z]+$/, "", n); einheit[n] = $3; next }
$1 == "C" {
	if (!vertragskennung($2)) print "B", $6, $7, "vertrag-kennung-nicht-definiert", $2, "portId=" $3
	else print "R", "-", "-", "-", "-", "Contract", $2, "-", $3 " " ($4 == "" ? "-" : $4), $5
	next
}
$1 == "CV" { if (vertragskennung($2)) print; next }
$1 == "X" { nf++; fp[nf] = $6; fk[nf] = $3; fm[nf] = $4; fo[nf] = $5; fz[nf] = $7; next }
$1 == "A" { aufbau[$2] = aufbau[$2] " Zeile " $3 " (" $4 ")"; next }
$1 == "D" { aus[$2 SUBSEP $3 SUBSEP $4] = 1; next }
$1 == "B" { print; befunde++; next }
$1 == "T" {
	if (!gueltig($6)) { print "B", $2, $5, "nicht-definiert", $6; befunde++; next }
	fehlt = ($6 ~ /^SPEC-[0-9]+$/ ? fehlende_stelle($6, $8) : "")
	if (fehlt != "") { print "B", $2, $5, "stelle-nicht-definiert", $6 " " fehlt; befunde++; next }
	schl = $2 SUBSEP $3 SUBSEP $4
	tn[schl]++; tk[schl, tn[schl]] = $6; tr[schl, tn[schl]] = $7; tf[schl, tn[schl]] = $8
	getaggt[$2] = 1
	next
}
# Definiert ist allein, was DEFINITIONEN als L, V, S oder K liefert; die Form der Kennung haelt DEFINITIONEN.
function gueltig(k) { return (k in def) }

# Der Vergleich bleibt auch fuer Dezimalzahlen ausserhalb des exakten awk-Zahlenbereichs ein Textvergleich.
function kleiner(a, b) { return length(a) != length(b) ? length(a) < length(b) : ("n" a) < ("n" b) }
function im_bereich(n, a, b) {
	sub(/^0+/, "", n); sub(/^0+/, "", a); sub(/^0+/, "", b)
	return !kleiner(n, a) && !kleiner(b, n)
}
function vertragskennung(id,   stamm, n, k, i, gefunden) {
	if (match(id, /\.[1-9][0-9]*$/)) {
		stamm = substr(id, 1, RSTART - 1); n = substr(id, RSTART + 1)
		for (i = 1; i <= teilzahl[stamm]; i++) {
			k = stamm SUBSEP i
			if (im_bereich(n, teilminimum[k], teilmaximum[k])) {
				print "Q", id, teilziel[k], "T"
				gefunden = 1
			}
		}
		return gefunden
	}
	stamm = id
	if (sub(/-[0-9]+$/, "", stamm)) {
		n = substr(id, length(stamm) + 2)
		for (i = 1; i <= bereichzahl[stamm]; i++) {
			k = stamm SUBSEP i
			if (length(n) == breite[k] && im_bereich(n, minimum[k], maximum[k])) {
				print "Q", id, bereichziel[k], "T"
				gefunden = 1
			}
		}
	}
	return gefunden || (id in katalog)
}
# Die Wortgrenze liest Buchstaben und Zahlen in der UTF-8-Locale dieses Programms.
function markenende(s) { return s !~ /^[[:alnum:]_]/ }
function anfangszahl(s) {
	if (!match(s, /^[1-9][0-9]*/) || !markenende(substr(s, RLENGTH + 1))) return ""
	return substr(s, 1, RLENGTH)
}
function nummertext(n) { return (n != "" ? "Nr. " n : "") }
function stelltext(n, b) { return nummertext(n) (n != "" && b != "" ? " " : "") (b != "" ? b ")" : "") }
# Ein Glied erhaelt den Nummernkontext links und gibt seinen Kontext samt unverbrauchtem Rest zurueck.
function lies_stelle(s, vor, g,   n, b, text, explizit, ende, rest) {
	rest = s
	explizit = (substr(s, 1, 4) == "Nr. ")
	if (explizit) {
		n = anfangszahl(substr(s, 5))
		if (n == "") return 0
		rest = substr(s, 5 + length(n))
	} else if (vor != "") {
		n = anfangszahl(s)
		ende = substr(s, length(n) + 1)
		if (n != "" && ende !~ /^\.[0-9]/) rest = ende
		else n = ""
	}
	sub(/^ +/, "", rest)
	if (rest ~ /^[a-z][)]/ && markenende(substr(rest, 3))) {
		b = substr(rest, 1, 1)
		rest = substr(rest, 3)
	}
	if (n == "" && b == "") return 0
	text = (explizit ? "Nr. " : "") n (n != "" && b != "" ? " " : "") (b != "" ? b ")" : "")
	g["nr"] = (n != "" ? n : vor); g["buchstabe"] = b; g["text"] = text; g["rest"] = rest
	return 1
}
# Dezimalzahlen bleiben Textschluessel. Der Nachfolger traegt auch jenseits der exakt darstellbaren awk-Zahlen.
function naechste_nummer(n,   endung, i) {
	while (n ~ /9$/) { sub(/9$/, "", n); endung = endung "0" }
	if (n == "") return "1" endung
	i = length(n)
	return substr(n, 1, i - 1) (substr(n, i, 1) + 1) endung
}
function hat_bereich(k, von, bis,   vn, bn, vb, bb, alphabet, i, ende, n) {
	vn = von["nr"]; bn = bis["nr"]; vb = von["buchstabe"]; bb = bis["buchstabe"]
	if (vb != "" || bb != "") {
		if (vb == "" || bb == "" || ("n" vn) != ("n" bn)) return 0
		alphabet = "abcdefghijklmnopqrstuvwxyz"
		i = index(alphabet, vb); ende = index(alphabet, bb)
		if (i > ende) return 0
		for (; i <= ende; i++) if (!((k SUBSEP vn SUBSEP substr(alphabet, i, 1)) in glieder)) return 0
		return 1
	}
	if (length(vn) > length(bn) || (length(vn) == length(bn) && ("n" vn) > ("n" bn))) return 0
	for (n = vn; ; n = naechste_nummer(n)) {
		if (!((k SUBSEP n SUBSEP "") in glieder)) return 0
		if (("n" n) == ("n" bn)) return 1
	}
}
function fehlendes_glied(k, g) {
	if (g["nr"] != "" && !((k SUBSEP g["nr"] SUBSEP "") in glieder)) return nummertext(g["nr"])
	if (g["buchstabe"] != "" && !((k SUBSEP g["nr"] SUBSEP g["buchstabe"]) in glieder))
		return stelltext(g["nr"], g["buchstabe"])
	return ""
}
function folgerest(rest) {
	sub(/^( *\([0-9]+\))*/, "", rest)
	sub(/^ +/, "", rest)
	return rest
}
function fehlende_stelle(id, s,   anm, abschnitt, kontext, vorsatz, links, rechts, rest, trenner, glied) {
	if (substr(s, 1, 5) == "Anm. ") anm = anfangszahl(substr(s, 6))
	abschnitt = (id in ueberschrift ? ueberschrift[id] : tabellenabschnitt[id, anm])
	kontext = abschnitt SUBSEP anm
	if (anm != "") {
		s = substr(s, 6 + length(anm)); sub(/^ +/, "", s)
		rest = folgerest(s)
		if (match(rest, /^bis +/) && lies_stelle(substr(rest, RLENGTH + 1), "", rechts))
			return "Anm. " anm " bis " rechts["text"]
		if (!((kontext SUBSEP "" SUBSEP "") in glieder)) return "Anm. " anm
		vorsatz = "Anm. " anm " "
		if (sub(/^(, *|und +)/, "", rest)) s = rest
	}
	if (!lies_stelle(s, "", links)) return ""
	while (1) {
		rest = folgerest(links["rest"])
		trenner = ""
		if (match(rest, /^(, *|und +|bis +)/)) {
			trenner = substr(rest, 1, RLENGTH)
			if (!lies_stelle(substr(rest, RLENGTH + 1), links["nr"], rechts)) trenner = ""
		}
		if (trenner ~ /^bis /) {
			if (!hat_bereich(kontext, links, rechts))
				return vorsatz stelltext(links["nr"], links["buchstabe"]) " bis " rechts["text"]
		} else {
			glied = fehlendes_glied(kontext, links)
			if (glied != "") return vorsatz glied
		}
		if (trenner == "") return ""
		links["nr"] = rechts["nr"]; links["buchstabe"] = rechts["buchstabe"]; links["rest"] = rechts["rest"]
	}
}
function sammeln(schl,   i, d) {
	for (i = 1; i <= tn[schl]; i++) {
		d = tk[schl, i] SUBSEP tr[schl, i]
		if (d in hat) continue
		hat[d] = 1; m++; mk[m] = tk[schl, i]; mr[m] = tr[schl, i]; mf[m] = tf[schl, i]
	}
	benutzt[schl] = 1
}
END {
	for (i = 1; i <= nf; i++) {
		delete hat; m = 0
		sammeln(fp[i] SUBSEP "C" SUBSEP fz[i])
		sammeln(fp[i] SUBSEP "K" SUBSEP fk[i])
		if (m == 0) continue
		satz = fo[i]; sub(/^.*\/src\//, "", satz); sub(/^src\//, "", satz)
		projekt = fo[i]; sub(/\/?src\/[^\/]*$/, "", projekt); sub(/^.*\//, "", projekt)
		art = (satz == "test" ? "Unit" : satz == "integration" ? "Integration" : satz == "durchstich" ? "E2E" : "")
		wo = fp[i] ": " fk[i] " \"" fm[i] "\""
		if (art == "") { print "I", wo ": Quellsatz " satz " hat keine Art, der Tag zaehlt nicht"; continue }
		if (art == "Unit") {
			if (!(projekt in einheit)) {
				print "I", wo ": Projekt " projekt " hat keine Zeile in der Herkunft, der Tag zaehlt nicht"
				continue
			}
			erg = einheit[projekt]
			if (erg == "PASS" && ((fp[i] SUBSEP "C" SUBSEP fz[i]) in aus || (fp[i] SUBSEP "K" SUBSEP fk[i]) in aus))
				erg = "nicht gelaufen"
		} else erg = "nicht bewertet"
		for (j = 1; j <= m; j++) print "R", fp[i], fk[i], fm[i], satz, art, mk[j], mr[j], mf[j], erg
	}
	for (schl in tn) if (!(schl in benutzt)) {
		split(schl, s, SUBSEP)
		if (s[2] == "K") print "I", s[1] ": Klasse " s[3] " traegt einen Tag und hat keinen erkannten Fall"
		else print "I", s[1] ":" s[3] ": der Fall ist nicht erkannt, sein Tag zaehlt nicht"
	}
	for (p in aufbau) if (p in getaggt) print "I", p ": Stellen ohne Erkennung:" aufbau[p]
}
AWK
LC_ALL=C.UTF-8 awk "$ZUSAMMEN" "$arbeit/eingang" >"$arbeit/zusammen" || die "die Zusammenfuehrung scheitert"

mkdir -p build/spec-abdeckung docs/developer || die "die Ablage ist nicht anlegbar"
{
	printf 'Datei\tKlasse\tFall\tQuellsatz\tArt\tKennung\tKriterium\tFreitext\tErgebnis\n'
	awk -F '\t' '$1 == "R" { sub(/^R\t/, ""); print }' "$arbeit/zusammen" | sort
} >"$arbeit/faelle.tsv" || die "die Fallliste scheitert"
awk -F '\t' '$1 == "B" { printf "%s\t%s\t%s\t%s\t%s\n", $2, $3, $4, $5, $6 }' "$arbeit/zusammen" | sort -t "$(printf '\t')" \
	-k1,1 -k2,2n -k3,3 -k4,4 >"$arbeit/befunde" || die "die Befundliste scheitert"

# Matrix, Schritt 1: Zeilen und Bloecke als sortierbare Saetze.
read -r -d '' ZEILEN <<'AWK' || true
BEGIN { FS = OFS = "\t" }
FILENAME ~ /definitionen$/ {
	if ($1 == "S") spec[$2] = 1
	else if ($1 == "W") wz[$2] = 1
	else if ($1 == "L" && $2 !~ /^LH-RB-/) lh[$2] = 1
	next
}
FILENAME ~ /zusammen$/ {
	if ($1 == "CV") {
		schl = festlegung($2, "-")
		innen[schl] = 1
		n[schl, "Contract"] += $4
	}
	next
}
FILENAME ~ /befunde$/ { print "Y", $1, $2, $3, $4, $5; next }
FNR == 1 { next }
{
	schl = festlegung($6, $7)
	if ($5 == "Unit" || $5 == "Contract") {
		innen[schl] = 1
		if ($9 != "PASS") print "N", $5, $1, $2, $3, $6, $9
		else if ($5 == "Unit") n[schl, $5]++
	} else n[schl, $5]++
}
function festlegung(kennung, kriterium,   schluessel) {
	schluessel = kennung (kriterium == "-" ? "" : " " kriterium)
	sk[schluessel] = 1; sid[schluessel] = kennung; skr[schluessel] = kriterium
	genannt[kennung] = 1; genanntK[kennung, kriterium] = 1
	return schluessel
}
END {
	for (s in sk) printf "Z\t%s\t%s\t%s\t%d\t%d\t%d\t%d\t%d\n", s, sid[s], skr[s], n[s, "Unit"], n[s, "Contract"],
		n[s, "Integration"], n[s, "E2E"], (s in innen)
	for (f in spec) if (!(f in genannt)) print (f in wz ? "W" : "O"), f, "-"
	for (f in lh) {
		if (f !~ /^LH-FA-/) { if (!(f in genannt)) print "O", f, "-"; continue }
		if (!((f, "Happy") in genanntK)) print "O", f, "Happy"
		if (!((f, "Boundary") in genanntK)) print "O", f, "Boundary"
		if (!((f, "Negative") in genanntK)) print "O", f, "Negative"
	}
}
AWK
awk "$ZEILEN" "$arbeit/definitionen" "$arbeit/zusammen" "$arbeit/faelle.tsv" "$arbeit/befunde" | sort >"$arbeit/zeilen" ||
	die "die Matrix scheitert"

# Matrixziele: Ziele in derselben Ueberschrift sind eins; eine eigene Spec-Ueberschrift hat Vorrang vor Tabellen.
read -r -d '' LINKS <<'AWK' || true
BEGIN { FS = OFS = "\t" }
FILENAME ~ /zeilen$/ {
	if ($1 == "Z") ausgabe[$3] = 1
	if ($1 == "O" || $1 == "W") ausgabe[$2] = 1
	if ($1 == "Y") {
		id = $5; sub(/ .*/, "", id)
		if (id in definierte) ausgabe[id] = 1
	}
	next
}
$1 == "Q" {
	definierte[$2] = 1
	if ($6 == "U") ueberschrift[$2] = 1
	ort = $3 SUBSEP $4
	if (!(($2, $6, ort) in zeile)) {
		orte[$2, $6, ++anzahl[$2, $6]] = ort
		zeile[$2, $6, ort] = $5
	}
	next
}
$1 == "J" {
	if (++kanonisch[$2] == 1) { ziel[$2] = $3; zuordnung[$2] = $4 }
	zieltext[$2] = zieltext[$2] (kanonisch[$2] > 1 ? ", " : "") "#" $3
}
END {
	for (id in ausgabe) {
		typ = (id in ueberschrift ? "U" : "T")
		n = anzahl[id, typ]; ort = orte[id, typ, 1]
		if (n > 1 || (id in kanonisch)) {
			ort = "spec/specification.md" SUBSEP ziel[id]
			if (kanonisch[id] != 1 || !((id, typ, ort) in zeile)) ort = ""
		}
		split(ort, teile, SUBSEP)
		if (teile[2] != "") { print "Q", id, teile[1], teile[2]; continue }
		erlaubt = ""
		for (i = 1; i <= n; i++) {
			split(orte[id, typ, i], teile, SUBSEP)
			erlaubt = erlaubt (i > 1 ? ", " : "") "#" teile[2]
		}
		z = (id in zuordnung ? zuordnung[id] : zeile[id, typ, orte[id, typ, 1]])
		print "B", "spec/specification.md", z, "matrix-linkziel-ungueltig", id,
			"Ziel: " (id in zieltext ? zieltext[id] : "-") "; zulässig: " erlaubt
	}
}
AWK
awk "$LINKS" "$arbeit/definitionen" "$arbeit/zusammen" "$arbeit/zeilen" | sort >"$arbeit/links" ||
	die "die Matrixziele scheitern"
awk -F '\t' '$1 == "B" { sub(/^B\t/, ""); print }' "$arbeit/links" >"$arbeit/linkbefunde" ||
	die "die Befundliste der Matrixziele scheitert"

# Matrix, Schritt 2: Markdown.
read -r -d '' MATRIX <<'AWK' || true
BEGIN { FS = "\t" }
FILENAME ~ /links$/ { if ($1 == "Q") link[$2] = "../../" $3 "#" $4; next }
function zelle(s) { gsub(/\|/, "\\|", s); return s }
function kennung(k) {
	if (k in link) return "[" k "](" link[k] ")"
	return "`" k "`"
}
function befundkennung(s,   id) {
	if (s == "-") return "-"
	id = s; sub(/ .*/, "", id)
	if (id in link) return kennung(id) (s == id ? "" : " " zelle(substr(s, length(id) + 2)))
	return "`" zelle(s) "`"
}
{ z[$1, ++zn[$1]] = $0 }
function block(t, titel, kopf, trenn,   i, f) {
	printf "\n## %s\n\n", titel
	if (zn[t] == 0) { print "Keine."; return }
	print kopf; print trenn
	for (i = 1; i <= zn[t]; i++) {
		split(z[t, i], f, "\t")
		if (t == "O" || t == "W") printf "| %s |\n", kennung(f[2]) (f[3] == "-" ? "" : " " f[3])
		else if (t == "A") printf "| %s | %d | %d |\n", kennung(f[3]) (f[4] == "-" ? "" : " " f[4]), f[7], f[8]
		else if (t == "N") printf "| %s | %s | %s | %s | %s | %s |\n", f[2], zelle(f[3]), zelle(f[4]), zelle(f[5]),
			kennung(f[6]), f[7]
		else if (t == "Y") printf "| %s | %s | %s | %s |\n", zelle(f[2]), f[3], f[4],
			befundkennung(f[5]) (f[6] == "" ? "" : " " zelle(f[6]))
	}
}
END {
	print "# Abdeckung der Festlegungen"
	print ""
	print "Erzeugt von `make spec-abdeckung` nach `SPEC-545` Anm. 12; nicht von Hand ändern. Zu lesen gegen"
	print "[`spec/lastenheft.md`](../../spec/lastenheft.md) und [`spec/specification.md`](../../spec/specification.md)."
	print "Unit und Contract zählen bestandene Fälle, Integration und E2E getaggte Fälle ohne Ergebnis. Ob ein Fall die"
	print "Festlegung prüft, die sein Tag nennt, sagt die Matrix nicht."
	print ""
	print "## Festlegungen mit Fällen"
	print ""
	if (zn["Z"] == 0) print "Keine."
	else {
		print "| Festlegung | Unit | Contract | Integration | E2E |"
		print "|---|---|---|---|---|"
		for (i = 1; i <= zn["Z"]; i++) {
			split(z["Z", i], f, "\t")
			printf "| %s | %d | %d | %d | %d |\n", kennung(f[3]) (f[4] == "-" ? "" : " " f[4]), f[5], f[6], f[7], f[8]
			if (f[9] == 0) z["A", ++zn["A"]] = z["Z", i]
		}
	}
	block("O", "Ohne Nachweis", "| Festlegung |", "|---|")
	block("A", "Allein außerhalb von `make test`", "| Festlegung | Integration | E2E |", "|---|---|---|")
	print "\n## Integrationsnachweis je Einheit\n"
	print "Der Status gilt je Einheit. Das fallgenaue E2E-Ergebnis steht im Laufbericht von `make e2e-report`."
	print ""
	print "| Integrationseinheit | Status | Beleg oder Hinweis |"
	print "|---|---|---|"
	for (i = 1; i <= zn["I"]; i++) {
		split(z["I", i], f, "\t")
		printf "| `%s` | %s | %s |\n", f[2], f[3], f[4]
	}
	block("W", "Festlegungen eines Werkzeugs", "| Festlegung |", "|---|")
	block("N", "Getaggt, nicht bestanden", "| Art | Datei | Klasse | Fall | Kennung | Ergebnis |",
		"|---|---|---|---|---|---|")
	block("Y", "Befunde", "| Datei | Zeile | Befund | Kennung |", "|---|---|---|---|")
}
AWK
fallliste=build/spec-abdeckung/faelle.tsv
matrix=docs/developer/spec-abdeckung.md
matrixausgabe="Matrix $matrix"
if [ -s "$arbeit/linkbefunde" ]; then
	matrixausgabe="Matrixausgabe wegen Linkbefund ausgesetzt"
else
	awk "$MATRIX" "$arbeit/links" "$arbeit/zeilen" "$arbeit/integration-zeilen" >"$arbeit/matrix.md" ||
		die "die Matrix scheitert"
	[ ! -d "$matrix" ] || die "$matrix ist ein Verzeichnis"
fi
[ ! -d "$fallliste" ] || die "$fallliste ist ein Verzeichnis"
mv "$arbeit/faelle.tsv" "$fallliste" || die "die Fallliste ist nicht ablegbar"
if [ -f "$arbeit/matrix.md" ]; then
	mv "$arbeit/matrix.md" "$matrix" || die "die Matrix ist nicht ablegbar"
fi

awk -F '\t' '$1 == "I" { print "spec-abdeckung: Hinweis: " $2 }' "$arbeit/zusammen" | sort || die "die Ausgabe scheitert"
sort -t "$(printf '\t')" -k1,1 -k2,2n -k3,3 -k4,4 "$arbeit/befunde" "$arbeit/linkbefunde" >"$arbeit/befunde-alle" ||
	die "die Befundliste scheitert"
awk -F '\t' '{ printf "%s:%s: %s: %s%s\n", $1, $2, $3, $4, ($5 == "" ? "" : " " $5) }' "$arbeit/befunde-alle" ||
	die "die Ausgabe scheitert"
faelle="$(awk -F '\t' 'NR > 1 && $1 != "-" { print $1 "\t" $2 "\t" $3 }' "$fallliste" | sort -u |
	wc -l)" || die "die Summe scheitert"
ohne="$(awk -F '\t' '$1 == "O"' "$arbeit/zeilen" | wc -l)" || die "die Summe scheitert"
befunde="$(wc -l <"$arbeit/befunde-alle")" || die "die Summe scheitert"
echo "spec-abdeckung: $((faelle)) Faelle mit Kennung, $((ohne)) Festlegungen ohne Nachweis, $((befunde)) Befunde;" \
	"$matrixausgabe, Fallliste build/spec-abdeckung/faelle.tsv"
[ "$befunde" -eq 0 ] || exit 1
