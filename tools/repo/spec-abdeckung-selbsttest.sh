#!/usr/bin/env bash
# spec-abdeckung-selbsttest.sh — das Gate `make spec-abdeckung-selbsttest` (SPEC-545 Anm. 12 Nr. 5; ADR-0114).
# Aufruf: spec-abdeckung-selbsttest.sh
# Aufbau: Je Beispiel aus tools/repo/spec-abdeckung/beispiele.sh ein gestellter Baum in einem Wegwerfverzeichnis (git
# ohne Commit, ohne Konfiguration des Rechners); tools/repo/spec-abdeckung.sh liest den Baum mit --wurzel.
# Kopplung: tools/repo/stempel.sh satz fixtures-spec-abdeckung-selbsttest fuehrt das Skript und stempelt seinen Erfolg.
# Zusage: Exit 0 genau dann, wenn
#   - jedes Beispiel mit seinem Exit endet, seine Fallliste ohne Kopf gleich seinem Soll ist (ohne Vertragsfaelle, wo
#     das Beispiel sie nicht nennt), die Befundzeilen auf stdout genau die Menge seines Solls sind, jede genannte Zeile
#     in Ausgabe bzw. Matrix steht und jede ausgeschlossene fehlt, bei Exit 2 weder Fallliste noch Matrix entsteht;
#   - beim beanstandeten Linkziel bleibt der Soll-Stand der Matrix erhalten, auch wenn sie fehlt;
#   - ein zweiter Lauf des Beispiels voll Fallliste und Matrix byte-gleich schreibt;
#   - jede Mutation der Liste MUTATIONEN den Text des Werkzeugs aendert und mindestens ein Beispiel rot macht.
# Exit 1 sonst. Exit 2 bei einem Abbruch vor dem Ende des Laufs, etwa einem gescheiterten Aufbau oder einer Mutation,
# deren Muster im Werkzeug nicht steht.
set -euo pipefail
export LC_ALL=C

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
WERKZEUG="$root/tools/repo/spec-abdeckung.sh"
export SPEC_ABDECKUNG_UMZUGSBILANZ="$root/tools/repo/umzugsbilanz.sh"
WEG="$(mktemp -d)"
ende=0
trap 'rc=$?; rm -rf "$WEG"; [ "$ende" -eq 1 ] && exit "$rc"; echo "spec-abdeckung-selbsttest: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

git_umgebung="$(git rev-parse --local-env-vars)"
while IFS= read -r name; do
	unset "$name"
done <<<"$git_umgebung"
unset GIT_DEFAULT_HASH GIT_DEFAULT_REF_FORMAT
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null GIT_CONFIG_NOSYSTEM=1

# Mutationen des Werkzeugs: je Zeile `<Name>|<sed-Ausdruck>`; jede muss mindestens ein Beispiel rot machen.
MUTATIONEN='klassen-tag-fehlt|/sammeln(fp\[i\] SUBSEP "K" SUBSEP fk\[i\])/d
fall-tag-fehlt|/sammeln(fp\[i\] SUBSEP "C" SUBSEP fz\[i\])/d
doppelte-kennung|/if (d in hat) continue/d
kriterium-nach-jeder-kennung|s/if (k ~ \/^LH-FA-\[0-9\]+\$\/ \&\& (w\[2\]/if ((w[2]/
disabled-uebersehen|/if (name == "Disabled") aDis = 1/d
integration-als-unit|s/satz == "integration" ? "Integration"/satz == "integration" ? "Unit"/
durchstich-ohne-art|s/satz == "durchstich" ? "E2E" : ""/satz == "durchstich" ? "" : ""/
anderer-quellsatz-als-unit|s/satz == "durchstich" ? "E2E" : ""/satz == "durchstich" ? "E2E" : "Unit"/
projekt-ohne-herkunft-zaehlt|s/if (!(projekt in einheit)) {/if (0) {/
ergebnis-der-einheit-uebersehen|s/einheit\[n\] = \$3/einheit[n] = "PASS"/
nicht-bestanden-zaehlt|s/if (\$9 != "PASS") print "N"/if (0) print "N"/
vertragsergebnis-uebersehen|s/r, p, m, e, b, NR$/r, p, m, "PASS", b, NR/
befund-ohne-exit|s/\[ "\$befunde" -eq 0 \] || exit 1/true/
herkunft-ungeprueft|s/^\[ -f "\$herkunft" \] \&\& \[ -s "\$herkunft" \] || die/true || die/
bericht-ungeprueft|s/\[ -f "\$bericht" \] \&\& \[ -s "\$bericht" \] || die "\$bericht fehlt/true || die "$bericht fehlt/
kopf-ungeprueft|s/if (\$0 !~ .*"gate":"contract-test".*) {/if (0) {/
fremdes-fallfeld-akzeptiert|s/,"befunde":/,"[^"]+":/
offenes-katalogkomma-akzeptiert|s/ \&\& !komma { geschlossen/ { geschlossen/
bericht-error-als-unlesbar|s/(PASS|FAIL|ERROR)/(PASS|FAIL)/
code-span-als-katalog-uebersehen|/if (s ~ \/^`\[^`\]\*`\$\/) s = substr(s, 2, length(s) - 2)/d
tabelle-nur-am-zeilenanfang|s/tabelle = match(\$0, \/\^\[ \\t\]\*/tabelle = match($0, \/^/
tabelle-ohne-tabulator|s/tabelle = match(\$0, \/\^\[ \\t\]\*/tabelle = match($0, \/^ */
zitat-als-tabelle|s/tabelle = match(\$0, \/\^\[ \\t\]\*/tabelle = match($0, \/^[ \\t>]*/
zaun-uebersehen|/^zaun != "" { next }$/d
nummerierter-listenmarker-uebersehen|s/|\[0-9\]{1,9}\[.)\]//
aufzaehlungsmarker-uebersehen|s/\[-+\*\]|//
listenmarker-ohne-abstand|s/\[.)\])\[ \\t\]+/[.)])[ \\t]*/
listenmarker-ohne-zifferngrenze|s/\[0-9\]{1,9}/[0-9]+/
listenmarker-am-zaunende|s/if (zaun == "") sub(/sub(/
zaunende-mit-text|s/ \&\& rest ~ \/\^\[ \\t\]\*\$\///
fremder-zaun-schliesst|s/index(marke, zaun) == 1/length(marke) >= length(zaun)/
kuerzerer-zaun-schliesst|s/index(marke, zaun) == 1/substr(marke, 1, 1) == substr(zaun, 1, 1)/
werkzeug-als-ohne-nachweis|/if (werkzeug == 2) printf "W/d
lh-rb-als-festlegung|s/\$1 == "L" \&\& \$2 !~ \/^LH-RB-\//$1 == "L"/
katalog-uebersehen|s/printf "K\\t%s\\n", id$/id = id/
verfeinerung-uebersehen|s/printf "V\\t%s\\n", id/id = id/
umlaut-im-anker|s/s = tolower(s)/gsub(\/Ö\/, "O", s); &/
lastenheft-link-fehlt|s/if (k in link) return/if (k in link \&\& k !~ \/^LH-\/) return/
nicht-definiert-ohne-befund|s/if (!gueltig(\$6))/if (0)/
ohne-kennung-ohne-befund|s/befund(z, "ohne-kennung", ""); return/return/
leerzeile-vor-ziel|s/if (s == "") { if (offen) verwaist(); next }/if (s == "") next/
blockkommentar-als-kdoc|s/if (substr(s, 1, 3) == "\/\*\*" \&\& substr(s, 1, 4) != "\/\*\*\/")/if (substr(s, 1, 2) == "\/*")/
spec-mitten-in-der-zeile|s/if (s !~ \/^@spec(\[ \\t\]|\$)\/) return/if (s !~ \/@spec([ \\t]|$)\/) return/
annotation-bricht-ab|s/if (substr(s, 1, 1) == "@") {/if (0) {/
mehrzeilige-annotation|s/if (t > 0) { klammer = t; return "" }/if (t > 0) return ""/
freitext-fehlt|s/kf\[kn\] = (r == "" ? "-" : r)/kf[kn] = "-"/
allein-aussen-fehlt|s/if (f\[9\] == 0) z\["A"/if (0) z["A"/
ohne-nachweis-als-ganzes|s/if (f !~ \/^LH-FA-\/) {/if (1) {/
ohne-nachweis-ohne-kriterium|s/kennung(f\[2\]) (f\[3\] == "-" ? "" : " " f\[3\])/kennung(f[2])/
katalog-immer-gueltig|s/function gueltig(k) { return (k in def) }/function gueltig(k) { return 1 }/
lastenheft-uebersehen|s/printf "L\\t%s\\n", id/id = id/
lh-ueberschrift-der-spezifikation|s/^datei == "L" \&\& //
tabelle-des-lastenhefts-als-katalog|/^datei != "S" { next }$/d
spec-ueberschrift-uebersehen|/^\tprintf "S\\t%s\\n", id$/d
spec-tabellenzeile-uebersehen|/^\t\tprintf "S\\t%s\\n", id$/d
lh-in-tabelle-als-katalog|s/else if (id !~ \/^LH-\/ \&\& /else if (/
fallname-als-klasse|/gsub(\/(^|\[^A-Za-z0-9_\])fun\[ \\t\]+`/d
schlusszeile-verworfen|s/^\t\tif (klammer > 0) next$/\t\tnext/
quellenliste-ohne-exit-2|s/>"\$arbeit\/quellen" ||$/>"$arbeit\/quellen" || true ||/
bericht-ohne-eintrag|s/END { if (n == 0 || !geschlossen) exit 3 }/END { if (!geschlossen) exit 3 }/
stelle-ohne-nummernpruefung|/return nummertext(g\["nr"\])$/d
stelle-ohne-buchstabenpruefung|/^\tif (g\["buchstabe"\] != ""/,+1d
buchstabe-ohne-nummernkontext|s/glieder\[\$2, \$3, \$4, \$5\] = 1;/& buchstaben[$2, $3, $5] = 1;/;s/(k SUBSEP g\["nr"\] SUBSEP g\["buchstabe"\]) in glieder/(k SUBSEP g["buchstabe"]) in buchstaben/
folge-nur-erste-stelle|s/if (match(rest, \/\^(, \*|und +|bis +)\/))/if (0)/
nummer-im-zaun|/^zaun != "" { next }$/i zaun != "" \&\& /^[1-9][0-9]*[.][ \\t]+/ { nummer = substr($0, 1, index($0, ".") - 1); gliederungsmarke("") }
stelle-aus-nachbarabschnitt|s/abschnitt = FNR; anmerkung = nummer = ""/anmerkung = nummer = ""/
kennung-ohne-stelle-meldet-befund|s/if (!lies_stelle(s, "", links)) return ""/if (!lies_stelle(s, "", links) \&\& anm == "") return "Nr. 0"/
tote-kennung-meldet-stelle|s/"nicht-definiert", \$6; befunde++; next/"nicht-definiert", $6; befunde++; if ($8 !~ \/^Nr[.] \/) next/
numerischer-zusatz-bricht-stellenfolge|/sub(\/\^( \*\\(.*rest)$/d
tabellenbindung-ohnedieselbe-anmerkung|s/tabellenabschnitt\[\$2, \$4\]/tabellenabschnitt[$2]/;s/tabellenabschnitt\[id, anm\]/tabellenabschnitt[id]/
nummernbereich-absteigend|/if (length(vn) > length(bn)/s/return 0$/return 1/
buchstabenbereich-absteigend|s/if (i > ende) return 0/if (i > ende) return 1/
buchstabenbereich-ohne-nummernkontext|s/ || ("n" vn) != ("n" bn)//
nummernbereich-nur-grenzen|s/if (!((k SUBSEP n SUBSEP "") in glieder))/if ((("n" n) == ("n" vn) || ("n" n) == ("n" bn)) \&\& !((k SUBSEP n SUBSEP "") in glieder))/
buchstabenbereich-nur-grenzen|s/if (!((k SUBSEP vn SUBSEP substr(alphabet, i, 1))/if ((i == index(alphabet, vb) || i == ende) \&\& !((k SUBSEP vn SUBSEP substr(alphabet, i, 1))/
stelle-mit-befund-zaehlt|s/"stelle-nicht-definiert", \$6 " " fehlt; befunde++; next/"stelle-nicht-definiert", $6 " " fehlt; befunde++/
zahl-nur-alte-satzzeichen|s/!markenende(substr(s, RLENGTH + 1))/substr(s, RLENGTH + 1) !~ \/^([ .,;:]|$)\//
buchstabe-nur-alte-satzzeichen|s/markenende(substr(rest, 3))/substr(rest, 3) ~ \/^([ .,;:]|$)\//
zahl-ignoriert-wortgrenze|s/ || !markenende(substr(s, RLENGTH + 1))//
buchstabe-ignoriert-wortgrenze|s/ \&\& markenende(substr(rest, 3))//
wortgrenze-ohne-utf8|s/^LC_ALL=C\.UTF-8 awk "\$ZUSAMMEN"/LC_ALL=C awk "$ZUSAMMEN"/
anmerkung-ohne-komma|s@sub(/\^(, \*|und +)/, "", rest)@sub(/^und +/, "", rest)@
anmerkung-ohne-und|s@sub(/\^(, \*|und +)/, "", rest)@sub(/^(, *)/, "", rest)@
anmerkungsbereich-als-freitext|/if (match(rest, \/^bis +\/) \&\& lies_stelle/,+1d
unterpunkt-ohne-null|/sub(\/\^( \*\\(.*rest)$/s/\[0-9\]+/[1-9][0-9]*/
vertragsbereich-ohne-breite|s/length(n) == breite\[k\] \&\& //
vertragsbereich-offene-untergrenze|s/im_bereich(n, minimum\[k\], maximum\[k\])/im_bereich(n, minimum[k], maximum[k]) \&\& ("n" n) != ("n" minimum[k])/
vertragsbereich-offene-obergrenze|s/im_bereich(n, minimum\[k\], maximum\[k\])/im_bereich(n, minimum[k], maximum[k]) \&\& ("n" n) != ("n" maximum[k])/
vertragsbereich-ohne-obergrenze|s/im_bereich(n, minimum\[k\], maximum\[k\])/!kleiner(n, minimum[k])/
teilnummer-ohne-menge|s/im_bereich(n, teilminimum\[k\], teilmaximum\[k\])/1/
paar-ungeprueft|s/if (portkennung\[\$3, \$2\]++)/if (0)/
adapter-leeres-modul-als-bindestrich|s/r, p, m, e, b, NR$/r, p, (m == "" ? "-" : m), e, b, NR/
adapter-ohne-ergebnis-verdeckt|s/schl = festlegung(\$2, "-")/schl = $2/
adapter-bericht-ungeprueft|s/\$6 != bericht\[paar\] || //
adapter-ergebnis-ungeprueft|/if (\$5 != "PASS") unvollstaendig\[paar\] = 1/d
adapter-fehlt-zaehlt|/^[[:space:]]*unvollstaendig\[paar\] = 1$/d
adapter-wiederholung-zulaessig|s/ || ist\[paar, \$4\]++/ || (ist[paar, $4]++ < 0)/
adapter-falscher-port-zulaessig|s/ || \$3 != \$8//
adapter-mehrfach-zulaessig|s/if (soll\[paar, modul\]++)/if (soll[paar, modul]++ < 0)/
paar-nur-kennung|s/portkennung\[\$3, \$2\]/portkennung[$2]/
reine-tag-zeile-ohne-link|s/kennung(f\[3\]) (f\[4\]/f[3] (f[4]/g
ohne-nachweis-ohne-link|s/kennung(f\[2\]) (f\[3\]/f[2] (f[3]/
erste-definition-als-linkziel|s/if (n > 1 || (id in kanonisch))/if (0)/
erste-zuordnung-als-linkziel|s/kanonisch\[id\] != 1/kanonisch[id] < 1/
fachfremdes-linkziel|s/ || !((id, typ, ort) in zeile)//
satzzeichen-im-anker|s/\[\^\[:alnum:\] \\t_-\]/[^[:alnum:] \\t_→-]/
zu-viele-hashes-als-ueberschrift|s/\^#{1,6}/^#+/g
matrix-mit-linkbefund|s/if \[ -s "\$arbeit\/linkbefunde" \]; then/if false; then/
integrationsregister-ohne-formpruefung|s/\$0 !~ \/\^integration-.*\$\/ || gesehen\[\$0\]++/gesehen[$0]++/
integrationsregister-ohne-doppelpruefung|s/ || gesehen\[\$0\]++//
integrationsstempel-als-symlink|s/\[ -L "\$stempel" \] || //
integrationsstempel-ohne-kennung|s/NR == 2 \&\& \$0 == "einheit " kennung/NR == 2/
integrationsstempel-ohne-ergebnis|s/NR == 4 \&\& \$0 == "ergebnis PASS"/NR == 4/
integrationsstempel-ohne-format|s/NR == 1 \&\& \$0 == "format 1"/NR == 1/
integrationsstempel-mit-pruefsumme|s/^\(\t\t. \)"\$stempel")" ||/\1<(grep -v ^messdatei "$stempel"))" ||/
integrationsstempel-ohne-letztes-lf|/tail -c 1 -- "\$stempel"/d
integrationshash-als-stempel-uebernommen|s/elif \[ "\$stempelhash" != "\$eingangshash" \]; then/elif false; then/
integrationshash-mit-zusatzzeile|s/NR != 1 || !(/!(/
integrationsfall-als-pass|s/} else erg = "nicht bewertet"/} else erg = "PASS"/
zelle-ohne-maskierung|s/function zelle(s) { gsub(\/\\|\/, "\\\\|", s); return s }/function zelle(s) { return s }/'

# Helfer der Beispiele.
datei() { mkdir -p "$(dirname "$1")"; cat >"$1"; }
soll() { printf '%s\n' "$1" >"$SOLL/exit"; }
faelle() { tr ';' '\t' >"$SOLL/faelle"; }
mit_vertrag() { : >"$SOLL/vertrag"; }
befund() { printf '%s\n' "$1" >>"$SOLL/befunde"; }
zeile() { printf '%s\n' "$1" >>"$SOLL/zeilen"; }
nicht_zeile() { printf '%s\n' "$1" >>"$SOLL/nicht_zeilen"; }
matrix() { printf '%s\n' "$1" >>"$SOLL/matrix"; }
nicht_matrix() { printf '%s\n' "$1" >>"$SOLL/nicht"; }
voll() { cat >"$SOLL/voll"; }
integrationszeilen() { cat >"$SOLL/integrationszeilen"; }
matrix_unveraendert() {
	datei docs/developer/spec-abdeckung.md <"$1"
	cp "$1" "$SOLL/matrix-alt"
}
ohne_matrix() { : >"$SOLL/ohne-matrix"; }

# basis: der Basisbaum im aktuellen Verzeichnis.
basis() {
	git init -q --template= .
	datei spec/lastenheft.md <<-'MD'
		# Lastenheft

		#### LH-FA-01 — Öffentliche API: Kern, Teil (A) und Cloud- und Ziel

		#### LH-FA-02 — Zweite Anforderung

		#### LH-QA-01 — Qualität

		#### LH-RB-01 — Rand

		| ID | Zeile |
		|---|---|
		| LAS-01 | Tabellenzeile im Lastenheft |
	MD
	datei spec/specification.md <<-'MD'
		# Spezifikation

		## 1. Algorithmen

		### LH-FA-01.a — Verfeinerung Eins

		### LH-FA-03 — Überschrift in der Spezifikation

		### SPEC-001 — Eins

		1. Nummerierte Stelle der Festlegung

		| ID | Ablauf |
		|---|---|
		| `REG-E2E-016` | Szenario |
		| SEC-01 | Prüffall |
		| K-CT-01 | Vertragsfall eins |
		| K-CT-02 | Vertragsfall zwei |
		| LH-FA-77 | Anforderung in einer Tabelle |
		| `SPEC-002` | Tabellenzeile |

		```text
		### SPEC-998 — im Zaun
		| `SPEC-997` | im Zaun |
		```

		## 7. Festlegungen der Harness-Werkzeuge

		| ID | Werkzeug | Prüfkriterium |
		|---|---|---|
		| `SPEC-003` | `make a` | eins |
		| `SPEC-004` | `make b` | zwei |

		### SPEC-005 — Fünf

		| `SPEC-006` | nach der ersten Tabelle |
	MD
	mkdir -p build/stempel/abdeckung build/reports/contract-test/k
	: >build/stempel/einheiten
	printf 'test-a-jdk21\tuebernommen\th1\tPASS\tstempel/test-a-jdk21.abdeckung\n' >build/stempel/abdeckung/herkunft
	printf 'test-f-jdk21\tgelaufen\th2\tFAIL\tstempel/test-f-jdk21.abdeckung\n' >>build/stempel/abdeckung/herkunft
	printf 'test-g-jdk25\tgelaufen\th3\tPASS\tstempel/test-g-jdk25.abdeckung\n' >>build/stempel/abdeckung/herkunft
	printf 'k test-k-jdk21 uebernommen h4 PASS\n' >build/reports/contract-test/herkunft
	datei build/reports/contract-test/k/contract-test.json <<-'JSON'
		{"gate":"contract-test","status":"FAIL","befunde":[
		{"ruleId":"K-CT-01","portId":"port-k","modul":"memory","ergebnis":"PASS","art":"PASS","teil":null,"exceptionId":null},
		{"ruleId":"K-CT-02","portId":"port-k","modul":"memory","ergebnis":"FAIL","art":"FAIL","teil":null,"exceptionId":null}
		]}
	JSON
	printf 'build/\n' >.gitignore
}

# pruefe <werkzeug> <beispiel> <still>: baut den Baum, faehrt das Werkzeug und vergleicht; Exit 0 bei Gleichheit.
pruefe() {
	local werkzeug="$1" name="$2" still="$3" dir out rc=0 fehl=0 ist
	dir="$WEG/b/$name"
	rm -rf "$dir"
	mkdir -p "$dir/baum" "$dir/soll"
	SOLL="$dir/soll"
	: >"$SOLL/befunde"
	(cd "$dir/baum" && basis && "b_$name") || return 3
	SOLL_EXIT="$(cat "$SOLL/exit" 2>/dev/null || true)"
	[ -n "$SOLL_EXIT" ] || return 3
	MIT_VERTRAG=0
	[ ! -e "$SOLL/vertrag" ] || MIT_VERTRAG=1
	[ -s "$SOLL/faelle" ] || : >"$SOLL/faelle"
	out="$dir/ausgabe"
	local pfad="$PATH" hashdaten=""
	[ ! -d "$SOLL/bin" ] || pfad="$SOLL/bin:$PATH"
	[ ! -d "$SOLL/hashdaten" ] || hashdaten="$SOLL/hashdaten"
	(cd "$dir/baum" && PATH="$pfad" SPEC_ABDECKUNG_FIXTURE_HASHES="$hashdaten" bash "$werkzeug" --wurzel .) >"$out" 2>&1 ||
		rc=$?
	melde() { fehl=1; [ "$still" = 1 ] || echo "spec-abdeckung-selbsttest: $name: $*"; }
	[ "$rc" = "$SOLL_EXIT" ] || melde "Exit $rc, Soll $SOLL_EXIT"
	local tsv="$dir/baum/build/spec-abdeckung/faelle.tsv" md="$dir/baum/docs/developer/spec-abdeckung.md"
	if [ "$SOLL_EXIT" = 2 ]; then
		if [ -f "$SOLL/falllistenverzeichnis" ]; then
			[ -d "$tsv" ] && [ ! -e "$tsv/faelle.tsv" ] || melde "Falllisten-Verzeichnis hat sich geändert"
			cmp -s "$SOLL/matrix-alt" "$md" || melde "vorhandene Matrix hat sich geändert"
		elif [ -f "$SOLL/fallliste-alt" ]; then
			cmp -s "$SOLL/fallliste-alt" "$tsv" || melde "vorhandene Fallliste hat sich geändert"
			cmp -s "$SOLL/matrix-alt" "$md" || melde "vorhandene Matrix hat sich geändert"
		else
			[ ! -e "$tsv" ] && [ ! -e "$md" ] || melde "Fallliste oder Matrix trotz Exit 2"
		fi
	else
		if [ -f "$tsv" ]; then
			ist="$(awk -F '\t' -v v="$MIT_VERTRAG" 'NR > 1 && (v == 1 || $5 != "Contract")' "$tsv")"
			[ "$ist" = "$(cat "$SOLL/faelle")" ] || melde "Fallliste weicht ab:$(printf '\n%s' "$ist")"
		else
			melde "keine Fallliste"
		fi
		if [ -f "$SOLL/ohne-matrix" ]; then
			[ ! -e "$md" ] || melde "Matrix trotz Linkbefund"
		elif [ -f "$SOLL/matrix-alt" ]; then
			cmp -s "$SOLL/matrix-alt" "$md" || melde "vorhandene Matrix hat sich geändert"
		else
			[ -f "$md" ] || melde "keine Matrix"
		fi
	fi
	ist="$(grep -E '^[^ ]+:[0-9]+: [a-z-]+: ' "$out" | sort || true)"
	[ "$ist" = "$(sort "$SOLL/befunde")" ] || melde "Befunde weichen ab:$(printf '\n%s' "$ist")"
	local z
	if [ -f "$SOLL/zeilen" ]; then
		while IFS= read -r z; do grep -qF -- "$z" "$out" || melde "fehlt in der Ausgabe: $z"; done <"$SOLL/zeilen"
	fi
	if [ -f "$SOLL/nicht_zeilen" ]; then
		while IFS= read -r z; do ! grep -qF -- "$z" "$out" || melde "steht in der Ausgabe: $z"; done \
			<"$SOLL/nicht_zeilen"
	fi
	if [ -f "$SOLL/matrix" ]; then
		while IFS= read -r z; do grep -qxF -- "$z" "$md" 2>/dev/null || melde "fehlt in der Matrix: $z"; done \
			<"$SOLL/matrix"
	fi
	if [ -f "$SOLL/nicht" ]; then
		while IFS= read -r z; do ! grep -qxF -- "$z" "$md" 2>/dev/null || melde "steht in der Matrix: $z"; done \
			<"$SOLL/nicht"
	fi
	if [ -f "$SOLL/voll" ]; then
		cmp -s "$SOLL/voll" "$md" || melde "Matrix weicht ab:$(diff "$SOLL/voll" "$md" | head -n 20 | sed 's/^/  /')"
		cp "$tsv" "$dir/tsv1" 2>/dev/null && cp "$md" "$dir/md1" 2>/dev/null || true
		(cd "$dir/baum" && PATH="$pfad" SPEC_ABDECKUNG_FIXTURE_HASHES="$hashdaten" bash "$werkzeug" --wurzel .) \
			>/dev/null 2>&1 || true
		cmp -s "$tsv" "$dir/tsv1" && cmp -s "$md" "$dir/md1" || melde "zweiter Lauf nicht byte-gleich"
	fi
	if [ -f "$SOLL/integrationszeilen" ] && [ -f "$md" ]; then
		ist="$(awk '/^## Integrationsnachweis je Einheit$/ { p = 1; next } p && /^## / { exit } p && /^\| `/ { print }' "$md")"
		[ "$ist" = "$(cat "$SOLL/integrationszeilen")" ] || melde "Integrationszeilen weichen ab: $ist"
	fi
	[ "$still" = 1 ] || [ "$fehl" -eq 1 ] || echo "spec-abdeckung-selbsttest: $name ok"
	return "$fehl"
}

# shellcheck source=tools/repo/spec-abdeckung/beispiele.sh
. "$root/tools/repo/spec-abdeckung/beispiele.sh"
beispiele="$(declare -F | awk '$3 ~ /^b_/ { print substr($3, 3) }')"
[ -n "$beispiele" ] || { echo "spec-abdeckung-selbsttest: keine Beispiele" >&2; exit 2; }

rot=0
for b in $beispiele; do
	rc=0
	pruefe "$WERKZEUG" "$b" 0 || rc=$?
	[ "$rc" -le 1 ] || exit 2
	[ "$rc" -eq 0 ] || rot=1
done

anzahl=0
while IFS='|' read -r name ausdruck; do
	[ -n "$name" ] || continue
	anzahl=$((anzahl + 1))
	mutant="$WEG/mutant-$name.sh"
	sed -e "$ausdruck" "$WERKZEUG" >"$mutant"
	if cmp -s "$mutant" "$WERKZEUG"; then
		echo "spec-abdeckung-selbsttest: Mutation $name greift nicht, ihr Muster steht nicht im Werkzeug" >&2
		exit 2
	fi
	gefangen=""
	for b in $beispiele; do
		rc=0
		pruefe "$mutant" "$b" 1 || rc=$?
		[ "$rc" -le 1 ] || exit 2
		if [ "$rc" -eq 1 ]; then gefangen="$b"; break; fi
	done
	if [ -n "$gefangen" ]; then
		echo "spec-abdeckung-selbsttest: Mutation $name rot in $gefangen"
	else
		echo "spec-abdeckung-selbsttest: Mutation $name macht kein Beispiel rot"
		rot=1
	fi
done <<<"$MUTATIONEN"

ende=1
if [ "$rot" -eq 0 ]; then
	echo "spec-abdeckung-selbsttest: PASS; $(printf '%s\n' $beispiele | wc -l) Beispiele, $anzahl Mutationen"
	exit 0
fi
echo "spec-abdeckung-selbsttest: FAIL"
exit 1
