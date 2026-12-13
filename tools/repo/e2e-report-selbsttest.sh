#!/usr/bin/env bash
# e2e-report-selbsttest.sh — das Gate `make e2e-report-selbsttest`: die Gegenproben von make e2e-report an gestellten
# Laeufen (ADR-0102 Fitness Function „Abdeckungsmatrix“; LH-QA-21, SPEC-283 Nr. 4, SPEC-089).
# Aufruf: e2e-report-selbsttest.sh
# Aufbau: Je Beispiel aus tools/repo/e2e-report/beispiele.sh ein gestellter Baum in einem Wegwerfverzeichnis (git mit
# einem Commit, ohne Konfiguration des Rechners); tools/repo/e2e-report.sh laeuft darin mit --wurzel. Gelesen wird
# allein der gestellte Baum; kein Docker, kein Netz, kein Gradle, kein Stempel.
# Zusage: Exit 0 genau dann, wenn
#   - jedes Beispiel mit seinem Exit endet, die Zeilen `befund …` auf stdout genau die Menge seines Solls sind, jede
#     genannte Zeile in Ausgabe bzw. Matrix steht, bei Exit 2 ohne `geschrieben` kein
#     build/e2e-report/ entsteht und mit Exit 0 oder 1 oder `geschrieben` matrix.md, bericht.json und je Lauf ein
#     Bericht entstehen;
#   - im Beispiel voll Matrix, bericht.json und der Bericht von taskB gleich ihrem Soll sind und ein zweiter Lauf sie
#     byte-gleich schreibt;
#   - jedes Target der Liste tools/repo/e2e-report/laeufe.tsv in repo.mk steht und jeder Task in
#     referenzanwendung/build.gradle.kts;
#   - jede Mutation der Liste MUTATIONEN den Text des Werkzeugs aendert und mindestens ein Beispiel rot macht, und die
#     Mutation zeile-erste-fehlt im Basisbaum genau den Befund `zeile-fehlt` fuer LH-FA-01 ergibt.
# Exit 1 sonst. Exit 2 bei einem Abbruch vor dem Ende des Laufs, etwa einem gescheiterten Aufbau oder einer Mutation,
# deren Muster im Werkzeug nicht steht.
set -euo pipefail
export LC_ALL=C

root="$(cd "${BASH_SOURCE[0]%/*}/../.." && pwd)"
WERKZEUG="$root/tools/repo/e2e-report.sh"
WEG="$(mktemp -d)"
ende=0
trap 'rc=$?; rm -rf "$WEG"; [ "$ende" -eq 1 ] && exit "$rc"; echo "e2e-report-selbsttest: Aufbau gescheitert (Exit $rc)" >&2; exit 2' EXIT

unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE GIT_PREFIX GIT_OBJECT_DIRECTORY GIT_ALTERNATE_OBJECT_DIRECTORIES
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null GIT_CONFIG_NOSYSTEM=1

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
zeile-erste-fehlt|s/for (i = 1; i <= na; i++) {$/for (i = 2; i <= na; i++) {/'

# Helfer der Beispiele.
datei() { mkdir -p "$(dirname "$1")"; cat >"$1"; }
soll() { printf '%s\n' "$1" >"$SOLL/exit"; }
geschrieben() { : >"$SOLL/geschrieben"; }
befund() { printf '%s\n' "$1" >>"$SOLL/befunde"; }
zeile() { printf '%s\n' "$1" >>"$SOLL/zeilen"; }
matrix() { printf '%s\n' "$1" >>"$SOLL/matrix"; }
voll() { cat >"$SOLL/voll"; }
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
	(cd "$dir/baum" && basis && "b_$name") >/dev/null 2>&1 || return 3
	SOLL_EXIT="$(cat "$SOLL/exit" 2>/dev/null || true)"
	[ -n "$SOLL_EXIT" ] || return 3
	kopf="$(git -C "$dir/baum" rev-parse HEAD)"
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

# Kopplung der Liste der Laeufe an repo.mk und die Tasks der Referenzanwendung.
while IFS=$'\t' read -r komposition target task; do
	case "$komposition" in '#'* | '') continue ;; esac
	grep -q "^$target:" "$root/repo.mk" ||
		{ echo "e2e-report-selbsttest: Target $target der Liste steht nicht in repo.mk"; rot=1; }
	grep -qF "\"$task\"" "$root/referenzanwendung/build.gradle.kts" ||
		{ echo "e2e-report-selbsttest: Task $task der Liste steht nicht in referenzanwendung/build.gradle.kts"; rot=1; }
done <"$root/tools/repo/e2e-report/laeufe.tsv"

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

ende=1
if [ "$rot" -eq 0 ]; then
	echo "e2e-report-selbsttest: PASS; $(printf '%s\n' $beispiele | wc -l) Beispiele, $anzahl Mutationen"
	exit 0
fi
echo "e2e-report-selbsttest: FAIL"
exit 1
