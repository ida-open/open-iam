#!/usr/bin/env bash
# e2e-report-selbsttest.sh — das Gate `make e2e-report-selbsttest`: die Gegenproben von make e2e-report an gestellten
# Laeufen (ADR-0102 Fitness Function „Abdeckungsmatrix“; LH-QA-21, SPEC-283 Nr. 4, SPEC-089).
# Aufruf: e2e-report-selbsttest.sh         (Satz fixtures-e2e-report-selbsttest: Beispiele und Mutationen)
#         e2e-report-selbsttest.sh liste   (allein der Listenabgleich am Klon; Exit 0, 1 bei einem fehlenden Target
#                                           oder Task, 2 ohne eine der drei Dateien)
# Aufbau: Je Beispiel aus tools/repo/e2e-report/beispiele.sh ein gestellter Baum in einem Wegwerfverzeichnis (git ohne
# Konfiguration des Rechners, jeder Commit auf 2001 datiert); die Aenderungen eines Beispiels werden committet, ausser
# es ruft `aenderungen`. tools/repo/e2e-report.sh laeuft darin mit --wurzel. Die Beispiele des Laufnachweises fahren
# tools/repo/e2e-lauf.sh in einem eigenen gestellten Repository. Gelesen wird allein der gestellte Baum; kein Docker,
# kein Netz, kein Gradle.
# Kopplung: repo.mk ruft `liste` in jedem Lauf vor dem Satz, ungestempelt; der Satz wird mit passendem Stempel
# uebernommen (SPEC-513 Anm. 6 Nr. 3 und 10). Er liest darum weder repo.mk noch laeufe.tsv noch eine Build-Datei des Klons.
# Zusage: Exit 0 genau dann, wenn
#   - jedes Beispiel mit seinem Exit endet, die Zeilen `befund …` auf stdout genau die Menge seines Solls sind, jede
#     genannte Zeile in Ausgabe bzw. Matrix steht, bei Exit 2 ohne `geschrieben` kein
#     build/e2e-report/ entsteht und mit Exit 0 oder 1 oder `geschrieben` matrix.md, bericht.json und je Lauf ein
#     Bericht entstehen;
#   - im Beispiel voll Matrix, bericht.json und der Bericht von taskB gleich ihrem Soll sind und ein zweiter Lauf sie
#     byte-gleich schreibt;
#   - der Listenabgleich (Funktion listenabgleich) an gestellten Baeumen sein Soll trifft: vollstaendig Exit 0,
#     Target fehlt und Task fehlt je Exit 1, je Datei fehlt oder nicht lesbar Exit 2, mit seiner Zeile;
#   - die drei Aufrufe mit fehlerhafter Option mit Exit 2 und ihrer Zeile enden;
#   - die Beispiele des Laufnachweises (Funktion laufnachweis) ihr Soll treffen;
#   - jede Mutation der Liste MUTATIONEN den Text des Werkzeugs aendert und mindestens ein Beispiel rot macht, die
#     Mutation zeile-erste-fehlt im Basisbaum genau den Befund `zeile-fehlt` fuer LH-FA-01 ergibt, und jede Mutation
#     der Liste MUTATIONEN_LAUF den Text von e2e-lauf.sh aendert und den Laufnachweis rot macht.
# `liste` haelt jedes Target aus tools/repo/e2e-report/laeufe.tsv gegen repo.mk und jeden Task gegen
# referenzanwendung/build.gradle.kts.
# Exit 1 sonst. Exit 2 bei einem Abbruch vor dem Ende des Laufs, etwa einem gescheiterten Aufbau oder einer Mutation,
# deren Muster im Werkzeug nicht steht.
set -euo pipefail
export LC_ALL=C

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"

# listenabgleich <wurzel>: jedes Target der Liste der Laeufe steht in repo.mk, jeder Task in der Build-Datei der
# Referenzanwendung. Exit 0, 1 bei einem fehlenden Eintrag, 2 ohne eine der Dateien.
listenabgleich() {
	local wurzel="$1" komposition target task datei rot=0
	for datei in tools/repo/e2e-report/laeufe.tsv repo.mk referenzanwendung/build.gradle.kts; do
		[ -r "$wurzel/$datei" ] || { echo "e2e-report-selbsttest: $datei fehlt" >&2; return 2; }
	done
	while IFS=$'\t' read -r komposition target task; do
		case "$komposition" in '#'* | '') continue ;; esac
		grep -q "^$target:" "$wurzel/repo.mk" ||
			{ echo "e2e-report-selbsttest: Target $target der Liste steht nicht in repo.mk"; rot=1; }
		grep -qF "\"$task\"" "$wurzel/referenzanwendung/build.gradle.kts" ||
			{ echo "e2e-report-selbsttest: Task $task der Liste steht nicht in referenzanwendung/build.gradle.kts"; rot=1; }
	done <"$wurzel/tools/repo/e2e-report/laeufe.tsv"
	return "$rot"
}

case "$#:${1:-}" in
0:) ;;
1:liste)
	rc=0
	listenabgleich "$root" || rc=$?
	[ "$rc" -ne 0 ] || echo "e2e-report-selbsttest: Liste der Laeufe PASS"
	exit "$rc"
	;;
*) echo "Aufruf: e2e-report-selbsttest.sh [liste]" >&2; exit 2 ;;
esac

WERKZEUG="$root/tools/repo/e2e-report.sh"
WEG="$(mktemp -d)"
ende=0
trap 'rc=$?; rm -rf "$WEG"; [ "$ende" -eq 1 ] && exit "$rc"; echo "e2e-report-selbsttest: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_PREFIX GIT_OBJECT_DIRECTORY GIT_ALTERNATE_OBJECT_DIRECTORIES
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null GIT_CONFIG_NOSYSTEM=1
# Jeder Commit der gestellten Baeume ist auf 2001 datiert; eine Fallliste von heute ist damit nicht aelter als HEAD.
export GIT_AUTHOR_DATE='2001-01-01T00:00:00+0000' GIT_COMMITTER_DATE='2001-01-01T00:00:00+0000'

# Mutationen des Werkzeugs: je Zeile `<Name>|<sed-Ausdruck>`; jede muss mindestens ein Beispiel rot machen.
MUTATIONEN='failure-uebersehen|s/if (st != "ERROR") st = "FAIL"/st = st/
skipped-uebersehen|s/if (st == "PASS") st = "SKIPPED"/st = st/
error-uebersehen|s/{ st = "ERROR" }/{ st = st }/
schlechtestes-ergebnis-uebersehen|s/else if (rang\[\$6\] > rang\[res\[r\]\]) res\[r\] = \$6/else res[r] = res[r]/
parameterklammer-bleibt|s/fa = \$5; sub(/fa = $5; 0 \&\& sub(/
klasse-mit-paket|s/kl = \$4; sub(/kl = $4; 0 \&\& sub(/
entitaet-bleibt|/gsub(\/&amp;\//d
doppelt-uebersehen|s/else if (gesehen\[g\] != \$3) befund/else if (0) befund/
ohne-szenario-uebersehen|s/if (m == 0) befund("ohne-szenario"/if (0) befund("ohne-szenario"/
nicht-ausgefuehrt-uebersehen|s/if (!((komp\[q\], ef\[i\]) in erg_fall)) befund/if (0) befund/
fehlt-als-bestanden|s/: "fehlt"$/: "PASS"/
klasse-beliebig|s/if (k == "Gate" || k == "Lieferung"/if (1 || k == "Gate" || k == "Lieferung"/
ausgenommen-ueberall|s/if (\$2 == "LH-FA-26" || \$2 == "LH-FA-27")/if (1)/
andere-stufe-als-szenario|s/if (\$6 == "E2E") {/if ($6 == "E2E" || $6 == "Unit") {/
abschnitt-ohne-ende|s/drin \&\& \/\^##\/ { exit }/drin \&\& 0 { exit }/
fehlend-uebersehen|s/"B\\tfehlend/"X\\tfehlend/
commit-ungeprueft|s/\[ "\$(feld commit)" = "\$kopf" \] ||/true ||/
sauber-ungeprueft|s/\[ "\$(feld sauber)" = ja \] ||/true ||/
exit-ungeprueft|s/code="\$(feld exit)" ||/code="$(feld exit)" || code=0 ||/
exit-ohne-rot-ungeprueft|s/if \[ "\$code" != 0 \] \&\& !/if false \&\& !/
junit-leer-ungeprueft|s/\[ -s "\$arbeit\/junit" \] || die/true || die/
lauf-fehlt-ungeprueft|s/\[ -f "\$ablage\/lauf.tsv" \] || die "Lauf/true || die "Lauf/
komposition-beliebig|s/embedded | distributed) ;;/*) ;;/
liste-ungeprueft|s/\[ "\$(feld lauf)" = "\$task" \] \&\& \[ "\$(feld target)" = "\$target" \] \&\&/true ||/
suite-ungeprueft|s/if (fehler || !suite) exit 3/if (fehler) exit 3/
fehler-ohne-exit-2|s/"\$arbeit\/befunde" || exit 2$/"$arbeit\/befunde" || exit 1/
befund-ohne-exit|s/\[ "\$befunde" -eq 0 \] || exit 1/true/
faelle-ungeprueft|s/\[ -f "\$faelle" \] \&\& \[ -s "\$faelle" \] || die/true || die/
abschnitt-ungeprueft|s/END { if (!gefunden) exit 3 }/END { }/
zeile-erste-fehlt|s/for (i = 1; i <= na; i++) {$/for (i = 2; i <= na; i++) {/
feld-pflicht-weg|s/feld "\$f" >\/dev\/null || die/true || die/
feld-ohne-toolversion|s/runId commit artifactDigest sauber toolVersion; do/runId commit artifactDigest sauber; do/
feld-doppelt-ok|s/exit (n == 1 ? 0 : 3)/exit (n >= 1 ? 0 : 3)/
spez-fehlt-ok|s/for f in "\$lastenheft" "\$spezifikation" "\$liste"; do/for f in "$lastenheft" "$liste"; do/
lh-ohne-fa-ok|s/\[ -s "\$arbeit\/zeilen" \] || die/true || die/
ausnahmen-leer-ok|s/\[ -s "\$arbeit\/ausnahmen" \] || die/true || die/
exit-rot-nur-fail|s/\$6 != "PASS" { f = 1 }/$6 == "FAIL" { f = 1 }/
skipped-vor-fail|s/rang\["SKIPPED"\] = 2; rang\["FAIL"\] = 3/rang["SKIPPED"] = 3; rang["FAIL"] = 2/
error-hinter-fail|s/rang\["FAIL"\] = 3; rang\["ERROR"\] = 4/rang["FAIL"] = 4; rang["ERROR"] = 3/
faelle-leer-ok|s/\[ -f "\$faelle" \] \&\& \[ -s "\$faelle" \] || die/[ -f "$faelle" ] || die/
faelle-alt-ok|s/+%s)" -ge "\$zeit" \] || die/+%s)" -ge 0 ] || die/
kein-commit-ok|s/kopf="\$(git rev-parse HEAD 2>\/dev\/null)" || die/kopf="$(git rev-parse HEAD 2>\/dev\/null)" || kopf=x || die/
aenderungen-ungeprueft|s/\[ -z "\$stand" \] || die/true || die/
liste-leer-ok|s/\[ -s "\$arbeit\/liste" \] || die/true || die/
task-leer-ok|s/\[ -n "\$task" \] \&\& \[ -z "\$rest" \]/[ -z "$rest" ]/
spalte-zu-viel-ok|s/\[ -n "\$task" \] \&\& \[ -z "\$rest" \]/[ -n "$task" ]/
lauf-name-ungeprueft|s/\[ "\$(feld lauf)" = "\$task" \] \&\& //
runtime-ungeprueft|s/ \&\& \[ "\$(feld runtime)" = "\$komposition" \]//
name-ungeprueft|s/if (nm == "" || kl == "") { fehler = 1; exit }/if (0) { fehler = 1; exit }/
stempel-geprueft|s/ -- \. .:(exclude)stempel.)"/)"/
fehlt-rang-null|s/rang\["fehlt"\] = 5/rang["fehlt"] = 0/
fehlt-unter-error|s/rang\["fehlt"\] = 5/rang["fehlt"] = 3.5/
szenario-letzter-fall|s/|| rang\[e\] > rang\[sz\[komp\[q\], s\]\]) sz/|| 1) sz/
ausgenommen-nur-26|s/if (\$2 == "LH-FA-26" || \$2 == "LH-FA-27")/if ($2 == "LH-FA-26")/
ausgenommen-nur-27|s/if (\$2 == "LH-FA-26" || \$2 == "LH-FA-27")/if ($2 == "LH-FA-27")/
klasse-ohne-gate|s/if (k == "Gate" || /if (/
klasse-ohne-lieferung|s/ || k == "Lieferung"//
klasse-ohne-prozess|s/ || k == "Prozess"//
klasse-ohne-dokumentation|s/ || k == "Dokumentation"//
lh-als-szenario|s/else if (\$7 !~ \/\^(SPEC|LH)-\/) { if (!((fall, \$7) in fs))/else if ($7 !~ \/^SPEC-\/) { if (!((fall, $7) in fs))/
spec-als-szenario|s/else if (\$7 !~ \/\^(SPEC|LH)-\/) { if (!((fall, \$7) in fs))/else if ($7 !~ \/^LH-\/) { if (!((fall, $7) in fs))/
pipe-ungeschuetzt|s/g = \$2; gsub(\/\\|\/, "\\\\|", g);/g = $2;/'

# Mutationen von tools/repo/e2e-lauf.sh: je Zeile `<Name>|<sed-Ausdruck>`; jede muss die Beispiele des Laufnachweises
# rot machen.
MUTATIONEN_LAUF='sauber-vertauscht|s/\[ -z "\$status" \] || sauber=nein/[ -n "$status" ] || sauber=nein/
sauber-immer-ja|s/\[ -z "\$status" \] || sauber=nein/true/
sauber-immer-nein|s/^\tsauber=ja$/\tsauber=nein/
commit-nicht-head|s/rev-parse HEAD)"/rev-parse HEAD^{tree})"/
digest-fest|s/"\$commit" "\$digest" "\$sauber"/"$commit" 0 "$sauber"/
digest-ohne-praefix|s/artifactDigest\\tsha256:%s/artifactDigest\\t%s/
toolversion-fest|s/"\$werkzeug" >>/gradle >>/
exit-zeile-fehlt|s/^printf .exit\\t%s\\n. "\$code" >>/true >>/
exit-fest|s/^printf .exit\\t%s\\n. "\$code"/printf "exit\\t0\\n"/
alte-berichte-bleiben|s/rm -rf "\$ablage" "\$junit"/rm -rf "$ablage"/
alte-ablage-bleibt|s/rm -rf "\$ablage" "\$junit"/rm -rf "$junit"/
kopie-fehlt|s/-exec cp {} "\$ablage\/junit\/" \\;/-print/
ende-ohne-beginn|s/\[ -f "\$ablage\/lauf.tsv" \] || die/true || die/
stempel-geprueft-lauf|s/ -- \. .:(exclude)stempel.)"/)"/'

# Helfer der Beispiele.
datei() { mkdir -p "$(dirname "$1")"; cat >"$1"; }
soll() { printf '%s\n' "$1" >"$SOLL/exit"; }
geschrieben() { : >"$SOLL/geschrieben"; }
befund() { printf '%s\n' "$1" >>"$SOLL/befunde"; }
zeile() { printf '%s\n' "$1" >>"$SOLL/zeilen"; }
matrix() { printf '%s\n' "$1" >>"$SOLL/matrix"; }
voll() { cat >"$SOLL/voll"; }
aenderungen() { : >"$SOLL/aenderungen"; }
# festschreiben: committet die Aenderungen eines Beispiels (ohne `aenderungen`) und setzt den Commit der Laufnachweise,
# die auf den alten HEAD zeigen, auf den neuen.
festschreiben() {
	local alt neu
	[ -d .git ] && [ ! -e "$SOLL/aenderungen" ] || return 0
	[ -n "$(git status --porcelain)" ] || return 0
	alt="$(git rev-parse HEAD)"
	git add -A
	git -c user.name=probe -c user.email=probe@example.invalid commit -q -m beispiel
	neu="$(git rev-parse HEAD)"
	[ -d build/e2e ] || return 0
	find build/e2e -name lauf.tsv -type f -exec sed -i "s/^commit\t$alt\$/commit\t$neu/" {} +
}
# lauf <komposition> <target> <task>: Laufnachweis mit Exit 0 auf HEAD.
lauf() {
	mkdir -p "build/e2e/$1/$3/junit"
	printf 'lauf\t%s\ntarget\t%s\nruntime\t%s\nrunId\tlauf-%s\ncommit\t%s\nartifactDigest\tsha256:d1\nsauber\tja\n' \
		"$3" "$2" "$1" "$3" "$(git rev-parse HEAD)" >"build/e2e/$1/$3/lauf.tsv"
	printf 'toolVersion\tgradle-9\nexit\t0\n' >>"build/e2e/$1/$3/lauf.tsv"
}
# junit <task> <klasse> <name|STATUS>… [<komposition>]: ein JUnit-Bericht der Klasse, ersetzt den vorhandenen.
junit() {
	local task="$1" klasse="$2" komp=embedded a n s
	shift 2
	case "${*: -1}" in *'|'*) ;; *) komp="${*: -1}"; set -- "${@:1:$#-1}" ;; esac
	{
		printf '<?xml version="1.0" encoding="UTF-8"?>\n<testsuite name="%s" tests="%d">\n' "$klasse" "$#"
		for a in "$@"; do
			n="${a%|*}" s="${a##*|}"
			case "$s" in
			PASS) printf '  <testcase name="%s" classname="%s" time="0.25"/>\n' "$n" "$klasse" ;;
			FAIL) printf '  <testcase name="%s" classname="%s" time="0.25">\n    <failure message="x">x</failure>\n  </testcase>\n' "$n" "$klasse" ;;
			ERROR) printf '  <testcase name="%s" classname="%s" time="0.25">\n    <error message="x">x</error>\n  </testcase>\n' "$n" "$klasse" ;;
			SKIPPED) printf '  <testcase name="%s" classname="%s" time="0.25">\n    <skipped/>\n  </testcase>\n' "$n" "$klasse" ;;
			esac
		done
		printf '</testsuite>\n'
	} >"build/e2e/$komp/$task/junit/TEST-$klasse.xml"
}

# basis: der Basisbaum im aktuellen Verzeichnis.
basis() {
	git init -q --template= .
	datei spec/lastenheft.md <<-'MD'
		# Lastenheft

		#### LH-FA-01 — Eins

		#### LH-FA-02 — Zwei

		#### LH-FA-03 — Drei

		#### LH-FA-26 — Bibliotheken

		#### LH-QA-01 — Qualität
	MD
	datei spec/specification.md <<-'MD'
		# Spezifikation

		### SPEC-280 — Rückverfolgbarkeit

		| Kennung | Umsetzende Abschnitte | Nachweis | Referenzanwendung (SPEC-283) |
		|---|---|---|---|
		| [LH-FA-01](lastenheft.md#lh-fa-01--eins) | SPEC-001 | `make test` | E2E-001 (SPEC-085) → `status` |
		| [LH-FA-02](lastenheft.md#lh-fa-02--zwei) | SPEC-001 | `make test` | E2E-002 (SPEC-085) → `status` |
		| [LH-FA-03](lastenheft.md#lh-fa-03--drei) | SPEC-001 | `make gates` | — (Gate) |
		| [LH-FA-26](lastenheft.md#lh-fa-26--bibliotheken) | SPEC-001 | — | ausgenommen nach LH-QA-21: LIB-E2E-001 |
		| [LH-QA-01](lastenheft.md#lh-qa-01--qualität) | SPEC-001 | `make test` | — |

		### SPEC-281 — Danach

		| [LH-FA-02](lastenheft.md#lh-fa-02--zwei) | x | y | ausgenommen |
	MD
	datei tools/repo/e2e-report/laeufe.tsv <<-'TSV'
		# Laeufe
		embedded	e2e-a	taskA
		embedded	e2e-b	taskB
	TSV
	printf 'build/\n' >.gitignore
	git add -A
	git -c user.name=probe -c user.email=probe@example.invalid commit -q -m basis
	mkdir -p build/spec-abdeckung
	{
		printf 'Datei\tKlasse\tFall\tQuellsatz\tArt\tKennung\tKriterium\tFreitext\tErgebnis\n'
		printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\teins\tdurchstich\tE2E\tLH-FA-01\t-\t-\tnicht bewertet\n'
		printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\teins\tdurchstich\tE2E\tE2E-001\t-\t-\tnicht bewertet\n'
		printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\teins\tdurchstich\tE2E\tSPEC-001\t-\tNr. 1\tnicht bewertet\n'
		printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\teins\tdurchstich\tE2E\tLH-QA-01\t-\t-\tnicht bewertet\n'
		printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\tdrei\tdurchstich\tE2E\tE2E-003\t-\t-\tnicht bewertet\n'
		printf 'b/src/durchstich/p/BetaTest.kt\tBetaTest\tzwei\tdurchstich\tE2E\tLH-FA-02\tHappy\t-\tnicht bewertet\n'
		printf 'b/src/durchstich/p/BetaTest.kt\tBetaTest\tzwei\tdurchstich\tE2E\tE2E-002\t-\t-\tnicht bewertet\n'
		printf 'u/src/test/p/UnitTest.kt\tUnitTest\tu\ttest\tUnit\tLH-FA-02\tNegative\t-\tPASS\n'
		printf 'u/src/test/p/UnitTest.kt\tUnitTest\tu\ttest\tUnit\tPOL-E2E-019\t-\tVertragsfall OWN-ADAPTER-04\tPASS\n'
		printf -- '-\t-\t-\t-\tContract\tK-CT-01\t-\tport-k memory\tPASS\n'
	} >build/spec-abdeckung/faelle.tsv
	lauf embedded e2e-a taskA
	lauf embedded e2e-b taskB
	junit taskA p.AlphaTest 'eins()|PASS' 'drei()|PASS'
	printf '%s\n' '<?xml version="1.0" encoding="UTF-8"?>' '<testsuite name="p.BetaTest" tests="2">' \
		'  <testcase name="zwei(Path)[1]" classname="p.BetaTest" time="1.5"/>' \
		'  <testcase name="zwei(Path)[2]" classname="p.BetaTest" time="0.002">' '  </testcase>' '</testsuite>' \
		>build/e2e/embedded/taskB/junit/TEST-p.BetaTest.xml
}

# pruefe <werkzeug> <beispiel> <still>: baut den Baum, faehrt das Werkzeug und vergleicht; Exit 0 bei Gleichheit.
pruefe() {
	local werkzeug="$1" name="$2" still="$3" dir out rc=0 fehl=0 ist kopf z aus
	dir="$WEG/b/$name"
	rm -rf "$dir"
	mkdir -p "$dir/baum" "$dir/soll"
	SOLL="$dir/soll"
	: >"$SOLL/befunde"
	(cd "$dir/baum" && basis && "b_$name" && festschreiben) >/dev/null 2>&1 || return 3
	SOLL_EXIT="$(cat "$SOLL/exit" 2>/dev/null || true)"
	[ -n "$SOLL_EXIT" ] || return 3
	kopf="$(git -C "$dir/baum" rev-parse HEAD 2>/dev/null || true)"
	out="$dir/ausgabe"
	(cd "$dir/baum" && bash "$werkzeug" --wurzel .) >"$out" 2>&1 || rc=$?
	melde() { fehl=1; [ "$still" = 1 ] || echo "e2e-report-selbsttest: $name: $*"; }
	[ "$rc" = "$SOLL_EXIT" ] || melde "Exit $rc, Soll $SOLL_EXIT"
	aus="$dir/baum/build/e2e-report"
	if [ "$SOLL_EXIT" = 2 ] && [ ! -e "$SOLL/geschrieben" ]; then
		[ ! -e "$aus" ] || melde "build/e2e-report trotz Exit 2"
	else
		for z in matrix.md bericht.json berichte/embedded-taskA.json berichte/embedded-taskB.json; do
			[ -s "$aus/$z" ] || melde "$z fehlt"
		done
	fi
	ist="$(grep -E '^befund ' "$out" | sort || true)"
	[ "$ist" = "$(sort "$SOLL/befunde")" ] || melde "Befunde weichen ab:$(printf '\n%s' "$ist")"
	if [ -f "$SOLL/zeilen" ]; then
		while IFS= read -r z; do grep -qF -- "$z" "$out" || melde "fehlt in der Ausgabe: $z"; done <"$SOLL/zeilen"
	fi
	if [ -f "$SOLL/matrix" ]; then
		while IFS= read -r z; do grep -qxF -- "$z" "$aus/matrix.md" 2>/dev/null || melde "fehlt in der Matrix: $z"; done \
			<"$SOLL/matrix"
	fi
	if [ -f "$SOLL/voll" ]; then
		sed -i "s/@KOPF@/$kopf/" "$SOLL/voll" "$SOLL/bericht.json" "$SOLL/embedded-taskB.json"
		cmp -s "$SOLL/voll" "$aus/matrix.md" ||
			melde "Matrix weicht ab:$(diff "$SOLL/voll" "$aus/matrix.md" | head -n 20 | sed 's/^/  /')"
		cmp -s "$SOLL/bericht.json" "$aus/bericht.json" ||
			melde "bericht.json weicht ab:$(diff "$SOLL/bericht.json" "$aus/bericht.json" | head -n 20 | sed 's/^/  /')"
		cmp -s "$SOLL/embedded-taskB.json" "$aus/berichte/embedded-taskB.json" ||
			melde "Bericht taskB weicht ab:$(diff "$SOLL/embedded-taskB.json" "$aus/berichte/embedded-taskB.json" |
				head -n 20 | sed 's/^/  /')"
		cp -R "$aus" "$dir/erster"
		(cd "$dir/baum" && bash "$werkzeug" --wurzel .) >/dev/null 2>&1 || true
		diff -r "$dir/erster" "$aus" >/dev/null || melde "zweiter Lauf nicht byte-gleich"
	fi
	[ "$still" = 1 ] || [ "$fehl" -eq 1 ] || echo "e2e-report-selbsttest: $name ok"
	return "$fehl"
}

# shellcheck source=tools/repo/e2e-report/beispiele.sh
. "$root/tools/repo/e2e-report/beispiele.sh"
beispiele="$(declare -F | awk '$3 ~ /^b_/ { print substr($3, 3) }')"
[ -n "$beispiele" ] || { echo "e2e-report-selbsttest: keine Beispiele" >&2; exit 2; }

rot=0
for b in $beispiele; do
	rc=0
	pruefe "$WERKZEUG" "$b" 0 || rc=$?
	[ "$rc" -le 1 ] || exit 2
	[ "$rc" -eq 0 ] || rot=1
done

# liste_baum <Wurzel> <Target in repo.mk> <Task in der Build-Datei>: ein gestellter Baum mit der Liste e2e-a/taskA und
# e2e-b/taskB.
liste_baum() {
	local d="$1"
	datei "$d/tools/repo/e2e-report/laeufe.tsv" <<<$'# Laeufe\nembedded\te2e-a\ttaskA\nembedded\te2e-b\ttaskB'
	datei "$d/repo.mk" <<<$'e2e-a: ## a\n'"$2: ## b"
	datei "$d/referenzanwendung/build.gradle.kts" <<<$'register("taskA")\nregister("'"$3\")"
}

# liste_ist <Name> <Wurzel> <Exit> [<Zeile>]: Exit und Ausgabe des Listenabgleichs gegen das Soll.
liste_ist() {
	local rc=0 out
	out="$(listenabgleich "$2" 2>&1)" || rc=$?
	if [ "$rc" = "$3" ] && [ "$out" = "${4:-}" ]; then
		echo "e2e-report-selbsttest: Listenabgleich $1 ok"
	else
		echo "e2e-report-selbsttest: Listenabgleich $1: Exit $rc, Soll $3 mit \"${4:-}\", ist \"$out\""
		rot=1
	fi
}

# liste_fall <Name> <Target in repo.mk> <Task in der Build-Datei> <Exit> [<Zeile>]
liste_fall() {
	liste_baum "$WEG/liste-$1" "$2" "$3"
	liste_ist "$1" "$WEG/liste-$1" "$4" "${5:-}"
}

# liste_datei_fall <Nummer> <Datei>: der vollstaendige Baum ohne die Datei und mit der Datei ohne Leserecht.
liste_datei_fall() {
	liste_baum "$WEG/liste-datei-$1" e2e-b taskB
	chmod 000 "$WEG/liste-datei-$1/$2"
	liste_ist "$2 nicht lesbar" "$WEG/liste-datei-$1" 2 "e2e-report-selbsttest: $2 fehlt"
	rm -f "$WEG/liste-datei-$1/$2"
	liste_ist "$2 fehlt" "$WEG/liste-datei-$1" 2 "e2e-report-selbsttest: $2 fehlt"
}
liste_fall vollstaendig e2e-b taskB 0
liste_fall target-fehlt e2e-c taskB 1 "e2e-report-selbsttest: Target e2e-b der Liste steht nicht in repo.mk"
liste_fall task-fehlt e2e-b taskC 1 \
	"e2e-report-selbsttest: Task taskB der Liste steht nicht in referenzanwendung/build.gradle.kts"
liste_datei_fall 1 tools/repo/e2e-report/laeufe.tsv
liste_datei_fall 2 repo.mk
liste_datei_fall 3 referenzanwendung/build.gradle.kts

anzahl=0
while IFS='|' read -r name ausdruck; do
	[ -n "$name" ] || continue
	anzahl=$((anzahl + 1))
	mutant="$WEG/mutant-$name.sh"
	sed -e "$ausdruck" "$WERKZEUG" >"$mutant"
	if cmp -s "$mutant" "$WERKZEUG"; then
		echo "e2e-report-selbsttest: Mutation $name greift nicht, ihr Muster steht nicht im Werkzeug" >&2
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
		echo "e2e-report-selbsttest: Mutation $name rot in $gefangen"
	else
		echo "e2e-report-selbsttest: Mutation $name macht kein Beispiel rot"
		rot=1
	fi
	if [ "$name" = zeile-erste-fehlt ]; then
		pruefe "$mutant" voll 1 || true
		befunde="$(grep -E '^befund ' "$WEG/b/voll/ausgabe" || true)"
		if [ "$befunde" != 'befund zeile-fehlt: LH-FA-01' ]; then
			echo "e2e-report-selbsttest: Mutation $name ergibt nicht genau zeile-fehlt fuer LH-FA-01:$(printf '\n%s' "$befunde")"
			rot=1
		fi
	fi
done <<<"$MUTATIONEN"

# Aufruf: --wurzel ohne Wert, mit einem Pfad ohne Verzeichnis und eine unbekannte Option enden mit Exit 2 und der
# genannten Zeile.
for aufruf in '--wurzel|--wurzel ohne Wert' "--wurzel $WEG/nicht-da|ist kein Verzeichnis" '--andere|unbekannte Option'; do
	rc=0
	read -r -a argumente <<<"${aufruf%%|*}"
	out="$(bash "$WERKZEUG" "${argumente[@]}" 2>&1)" || rc=$?
	if [ "$rc" != 2 ] || ! grep -qF -- "${aufruf#*|}" <<<"$out"; then
		echo "e2e-report-selbsttest: Aufruf ${aufruf%%|*}: Exit $rc, Soll 2 mit ${aufruf#*|}"
		rot=1
	fi
done

# laufnachweis <skript> <still>: die Beispiele von tools/repo/e2e-lauf.sh in einem gestellten git-Repository mit dem
# Skript, tools/harness/working-tree-hash.sh und einem Gradle-Wrapper; Exit 0, wenn jedes sein Soll trifft.
#   sauber: beginn auf einem Stand ohne Aenderungen schreibt lauf.tsv genau mit HEAD, `sha256:` vor der Ausgabe von
#     working-tree-hash.sh, sauber ja und der Distribution des Wrappers, entfernt die Ablage und die JUnit-Berichte
#     eines frueheren Laufs; ende kopiert genau die neuen Berichte und haengt `exit 3` an.
#   stempel: ein geaenderter committeter Stempel ergibt sauber ja.
#   geaendert, neu: eine geaenderte und eine nicht verfolgte Datei ergeben je sauber nein und den Hash dieses Stands.
#   ohne_beginn: ende in einer Ablage ohne lauf.tsv endet mit Exit 2 und legt keine an.
laufnachweis() {
	local skript="$1" still="$2" d fehl=0 rc soll f
	d="$WEG/lauf"
	rm -rf "$d"
	mkdir -p "$d/tools/repo" "$d/tools/harness" "$d/gradle/wrapper"
	melde_lauf() { fehl=1; [ "$still" = 1 ] || echo "e2e-report-selbsttest: Laufnachweis: $*"; }
	(
		cd "$d"
		git init -q --template= .
		cp "$skript" tools/repo/e2e-lauf.sh
		cp "$root/tools/harness/working-tree-hash.sh" tools/harness/working-tree-hash.sh
		printf 'distributionUrl=https\\://example.invalid/distributions/gradle-9.9.3-bin.zip\n' \
			>gradle/wrapper/gradle-wrapper.properties
		printf 'build/\nreferenzanwendung/build/\n' >.gitignore
		printf 'eins\n' >README
		mkdir -p stempel
		printf 'hash 1\n' >stempel/test-a
		git add -A
		git -c user.name=probe -c user.email=probe@example.invalid commit -q -m basis
	) >/dev/null 2>&1 || return 3
	# soll_lauf <runId> <sauber>: das Soll von lauf.tsv nach beginn auf dem aktuellen Stand.
	soll_lauf() {
		printf 'lauf\ttA\ntarget\te2e-a\nruntime\tembedded\nrunId\t%s\ncommit\t%s\nartifactDigest\tsha256:%s\n' "$1" \
			"$(git -C "$d" rev-parse HEAD)" "$(cd "$d" && bash tools/harness/working-tree-hash.sh)"
		printf 'sauber\t%s\ntoolVersion\tgradle-9.9.3-bin\n' "$2"
	}
	beginn() { (cd "$d" && bash tools/repo/e2e-lauf.sh beginn embedded e2e-a tA "$1") >/dev/null 2>&1; }
	ablage="$d/build/e2e/embedded/tA"
	ergebnisse="$d/referenzanwendung/build/test-results/tA"

	# sauber
	mkdir -p "$ablage/junit" "$ergebnisse"
	printf 'alt\n' >"$ablage/junit/TEST-uralt.xml"
	printf 'alt\n' >"$ergebnisse/TEST-alt.xml"
	rc=0; beginn r1 || rc=$?
	[ "$rc" = 0 ] || melde_lauf "sauber: beginn Exit $rc"
	soll="$(soll_lauf r1 ja)"
	[ "$(cat "$ablage/lauf.tsv" 2>/dev/null)" = "$soll" ] ||
		melde_lauf "sauber: lauf.tsv weicht ab:$(printf '\n%s' "$(cat "$ablage/lauf.tsv" 2>/dev/null)")"
	[ ! -e "$ergebnisse" ] || melde_lauf "sauber: die JUnit-Berichte des frueheren Laufs bleiben"
	[ -d "$ablage/junit" ] && [ -z "$(ls -A "$ablage/junit")" ] || melde_lauf "sauber: junit/ ist nicht leer"
	mkdir -p "$ergebnisse"
	printf '<testsuite/>\n' >"$ergebnisse/TEST-neu.xml"
	rc=0; (cd "$d" && bash tools/repo/e2e-lauf.sh ende embedded tA 3) >/dev/null 2>&1 || rc=$?
	[ "$rc" = 0 ] || melde_lauf "sauber: ende Exit $rc"
	[ "$(cat "$ablage/lauf.tsv")" = "$soll"$'\n'"exit	3" ] || melde_lauf "sauber: nach ende fehlt genau die Zeile exit 3"
	[ "$(ls -A "$ablage/junit")" = TEST-neu.xml ] && cmp -s "$ablage/junit/TEST-neu.xml" "$ergebnisse/TEST-neu.xml" ||
		melde_lauf "sauber: junit/ hat nicht genau den neuen Bericht"

	# stempel: ein committeter Stempel, neu geschrieben, laesst den Stand ohne Aenderungen
	printf 'hash 2\n' >"$d/stempel/test-a"
	rc=0; beginn r-stempel || rc=$?
	soll="$(soll_lauf r-stempel ja)"
	[ "$rc" = 0 ] && [ "$(cat "$ablage/lauf.tsv" 2>/dev/null)" = "$soll" ] ||
		melde_lauf "stempel: Exit $rc, lauf.tsv:$(printf '\n%s' "$(cat "$ablage/lauf.tsv" 2>/dev/null)")"
	git -C "$d" checkout -q -- stempel

	# geaendert, neu
	for f in geaendert neu; do
		if [ "$f" = geaendert ]; then printf 'zwei\n' >>"$d/README"; else printf 'x\n' >"$d/NEU"; fi
		rc=0; beginn "r-$f" || rc=$?
		soll="$(soll_lauf "r-$f" nein)"
		[ "$rc" = 0 ] && [ "$(cat "$ablage/lauf.tsv" 2>/dev/null)" = "$soll" ] ||
			melde_lauf "$f: Exit $rc, lauf.tsv:$(printf '\n%s' "$(cat "$ablage/lauf.tsv" 2>/dev/null)")"
		git -C "$d" checkout -q -- README
	done

	# ohne_beginn: die Ablage steht, lauf.tsv fehlt
	rm -f "$ablage/lauf.tsv"
	rc=0; (cd "$d" && bash tools/repo/e2e-lauf.sh ende embedded tA 0) >/dev/null 2>&1 || rc=$?
	[ "$rc" = 2 ] && [ ! -e "$ablage/lauf.tsv" ] || melde_lauf "ohne_beginn: Exit $rc"

	[ "$still" = 1 ] || [ "$fehl" -eq 1 ] || echo "e2e-report-selbsttest: Laufnachweis ok"
	return "$fehl"
}

rc=0
laufnachweis "$root/tools/repo/e2e-lauf.sh" 0 || rc=$?
[ "$rc" -le 1 ] || exit 2
[ "$rc" -eq 0 ] || rot=1
while IFS='|' read -r name ausdruck; do
	[ -n "$name" ] || continue
	anzahl=$((anzahl + 1))
	mutant="$WEG/mutant-lauf-$name.sh"
	sed -e "$ausdruck" "$root/tools/repo/e2e-lauf.sh" >"$mutant"
	if cmp -s "$mutant" "$root/tools/repo/e2e-lauf.sh"; then
		echo "e2e-report-selbsttest: Mutation $name greift nicht, ihr Muster steht nicht in e2e-lauf.sh" >&2
		exit 2
	fi
	rc=0
	laufnachweis "$mutant" 1 || rc=$?
	[ "$rc" -le 1 ] || exit 2
	if [ "$rc" -eq 1 ]; then
		echo "e2e-report-selbsttest: Mutation $name rot im Laufnachweis"
	else
		echo "e2e-report-selbsttest: Mutation $name macht den Laufnachweis nicht rot"
		rot=1
	fi
done <<<"$MUTATIONEN_LAUF"

ende=1
if [ "$rot" -eq 0 ]; then
	echo "e2e-report-selbsttest: PASS; $(printf '%s\n' $beispiele | wc -l) Beispiele, $anzahl Mutationen"
	exit 0
fi
echo "e2e-report-selbsttest: FAIL"
exit 1
