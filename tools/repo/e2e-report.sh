#!/usr/bin/env bash
# e2e-report.sh — das Berichts-Target `make e2e-report` (SPEC-088, SPEC-089, SPEC-283 Nr. 3 und 4, SPEC-121 Nr. 4;
# ADR-0102 Nr. 1 c), ADR-0111 Nr. 1 f), ADR-0110 Nr. 3). Faehrt keinen Fall.
# Aufruf: e2e-report.sh [--wurzel <verz>]
# Gelesen wird ab <verz>, ohne --wurzel ab der Wurzel dieses Repositorys:
#   spec/lastenheft.md                      Zeilen: jede Ueberschrift LH-FA-<NN>
#   spec/specification.md                   Ausnahmen: letzte Spalte der Zeilen LH-FA-<NN> im Abschnitt SPEC-280
#   build/spec-abdeckung/faelle.tsv         Fallliste von make spec-abdeckung: Szenario und Anforderung je Fall
#   tools/repo/e2e-report/laeufe.tsv        erwartete Laeufe: Komposition, Target, Gradle-Task
#   build/e2e/<Komposition>/<Task>/         lauf.tsv und junit/*.xml je Lauf (tools/repo/e2e-lauf.sh)
#   HEAD von git in <verz>; der Arbeitsbaum ist ohne Aenderungen gegen HEAD (git status, build/ und stempel/
#   ausgenommen; die Stempel sind kein Eingang, und die Stichprobe von make test darf sie neu schreiben), und die
#   Fallliste ist nicht aelter als der Commit HEAD. So gelten Lastenheft, Spezifikation, Liste und Tags fuer HEAD.
# Geschrieben wird build/e2e-report/ mit matrix.md, bericht.json (functionCoverage) und berichte/<Komposition>-<Task>.json
# (ein Objekt je JUnit-Zeile); bei Exit 2 vor dem Schreiben nichts, ein vorhandenes build/e2e-report/ bleibt dann stehen.
# Fall der Fallliste: Art E2E. Szenario ist jede Kennung des Falls, die weder mit SPEC- noch mit LH- beginnt;
# Anforderung jede LH-FA-<NN>. Ein Fall einer anderen Art mit LH-FA-<NN> steht unter "andere Stufen" und ist kein
# Szenario. Eine JUnit-Zeile gehoert zum Fall mit dem letzten Teil von classname als Klasse und dem Namen ohne
# abschliessende Parameterklammer und Index als Fall; ein Fall mit mehreren Zeilen hat das schlechteste Ergebnis
# (ERROR, FAIL, SKIPPED, PASS). Ein Szenario besteht in einer Komposition, wenn jeder Fall mit ihm dort PASS ist.
# Ausnahme einer Zeile: "—" mit einer der Klassen Gate, Lieferung, Prozess, Dokumentation in Klammern, oder
# "ausgenommen" allein bei LH-FA-26 und LH-FA-27 (Kopplung: LH-QA-21 nennt diese zwei).
# Zusage: Exit 2 vor dem Schreiben: fehlende Eingabe, ein Arbeitsbaum mit Aenderungen, eine Fallliste aelter als HEAD,
# kein Abschnitt SPEC-280 oder keine Zeile darin, ein erwarteter
# Lauf ohne lauf.tsv, ohne Zeile exit, mit anderem Commit als HEAD, mit sauber ungleich ja, mit Feldern, die nicht zur
# Liste passen, ohne JUnit-Zeile oder mit Exit ungleich 0 ohne Zeile ausser PASS, eine Komposition ausser embedded und
# distributed, ein unlesbarer JUnit-Bericht, ein scheiterndes Werkzeug. Sonst schreibt der Lauf und endet mit Exit 2
# bei einem Befund `fehler` (JUnit-Zeile error), Exit 1 bei einem anderen Befund, sonst 0. Befunde auf stdout als
# `befund <grund>: <gegenstand>`: fehlend, nicht-bestanden, fehler, nicht-ausgefuehrt, ohne-szenario, doppelt,
# ohne-klasse, ausnahme-unzulaessig, zeile-fehlt. fehlend und zeile-fehlt liest der Lauf aus dem geschriebenen
# bericht.json gegen das Lastenheft.
# Grenze: Die Fallliste ist an HEAD nur ueber ihre Zeit gebunden; eine Fallliste, die nach dem Commit aus einem
# geaenderten und danach zurueckgesetzten Baum entstand, erkennt der Lauf nicht. Kein Lauf distributed, keine
# Paritaet, kein componentCoverage und kein Abgleich der Spalte von SPEC-280 gegen die Kataloge;
# harness/sensors/e2e-report.md nennt die Traeger.
# Kopplung: Feldnamen von lauf.tsv in tools/repo/e2e-lauf.sh, Spalten der Fallliste in tools/repo/spec-abdeckung.sh,
# Beispiele und Mutationen in tools/repo/e2e-report-selbsttest.sh.
set -euo pipefail
export LC_ALL=C

skript="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
wurzel="$(cd "$skript/../.." && pwd)"
while [ $# -gt 0 ]; do
	case "$1" in
	--wurzel)
		[ $# -ge 2 ] || { echo "e2e-report: --wurzel ohne Wert" >&2; exit 2; }
		wurzel="$(cd "$2" && pwd)" || { echo "e2e-report: $2 ist kein Verzeichnis" >&2; exit 2; }
		shift 2
		;;
	*) echo "e2e-report: unbekannte Option $1" >&2; exit 2 ;;
	esac
done

arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
die() { echo "e2e-report: $*" >&2; exit 2; }

cd "$wurzel"
lastenheft=spec/lastenheft.md
spezifikation=spec/specification.md
faelle=build/spec-abdeckung/faelle.tsv
liste=tools/repo/e2e-report/laeufe.tsv
for f in "$lastenheft" "$spezifikation" "$liste"; do
	[ -f "$f" ] || die "$f fehlt"
done
[ -f "$faelle" ] && [ -s "$faelle" ] || die "$faelle fehlt — make spec-abdeckung"
kopf="$(git rev-parse HEAD 2>/dev/null)" || die "kein Commit in $wurzel"
stand="$(git status --porcelain -- . ':(exclude)stempel')" || die "git status scheitert"
[ -z "$stand" ] || die "der Arbeitsbaum hat Aenderungen gegen HEAD $kopf — erst committen"
zeit="$(git log -1 --format=%ct)" || die "die Zeit von HEAD ist nicht lesbar"
[ "$(date -r "$faelle" +%s)" -ge "$zeit" ] || die "$faelle ist aelter als HEAD — make spec-abdeckung"

# Zeilen und Ausnahmen: `A id` je Ueberschrift des Lastenhefts, `R id zelle` je Zeile des Abschnitts SPEC-280.
awk '/^#+[ \t]+LH-FA-[0-9]+([ \t]|$)/ { id = $0; sub(/^#+[ \t]+/, "", id); sub(/[ \t].*$/, "", id); print "A\t" id }' \
	"$lastenheft" | sort -u >"$arbeit/zeilen" || die "das Lesen des Lastenhefts scheitert"
[ -s "$arbeit/zeilen" ] || die "$lastenheft nennt keine LH-FA"
awk '
	/^### SPEC-280([ \t]|$)/ { drin = 1; gefunden = 1; next }
	drin && /^##/ { exit }
	drin && /^\|[ \t]*\[LH-FA-[0-9]+\]/ {
		z = $0
		id = z; sub(/^\|[ \t]*\[/, "", id); sub(/\].*$/, "", id)
		sub(/[ \t]*\|?[ \t]*$/, "", z)
		n = split(z, c, "|")
		zelle = c[n]; sub(/^[ \t]+/, "", zelle)
		printf "R\t%s\t%s\n", id, zelle
	}
	END { if (!gefunden) exit 3 }
' "$spezifikation" >"$arbeit/ausnahmen" || die "$spezifikation hat keinen Abschnitt SPEC-280"
[ -s "$arbeit/ausnahmen" ] || die "der Abschnitt SPEC-280 hat keine Zeile LH-FA"

# Laeufe: `L komposition target task runId commit digest werkzeug exit`, `J komposition task fqcn name status ms datei`.
awk -F '\t' '!/^#/ && NF' "$liste" >"$arbeit/liste" || die "$liste ist unlesbar"
[ -s "$arbeit/liste" ] || die "$liste nennt keinen Lauf"
: >"$arbeit/laeufe"
while IFS=$'\t' read -r komposition target task rest; do
	[ -n "$task" ] && [ -z "$rest" ] || die "$liste: Zeile ohne Komposition, Target und Task"
	case "$komposition" in
	embedded | distributed) ;;
	*) die "$liste: Komposition $komposition ist weder embedded noch distributed" ;;
	esac
	ablage="build/e2e/$komposition/$task"
	[ -f "$ablage/lauf.tsv" ] || die "Lauf $task ($komposition) fehlt — make $target"
	feld() { awk -F '\t' -v f="$1" '$1 == f { print $2; n++ } END { exit (n == 1 ? 0 : 3) }' "$ablage/lauf.tsv"; }
	for f in lauf target runtime runId commit artifactDigest sauber toolVersion; do
		feld "$f" >/dev/null || die "$ablage/lauf.tsv: Feld $f fehlt oder steht doppelt"
	done
	code="$(feld exit)" || die "Lauf $task ($komposition) ist abgebrochen: lauf.tsv ohne exit"
	[ "$(feld lauf)" = "$task" ] && [ "$(feld target)" = "$target" ] && [ "$(feld runtime)" = "$komposition" ] ||
		die "$ablage/lauf.tsv passt nicht zu $liste"
	[ "$(feld commit)" = "$kopf" ] || die "Lauf $task ($komposition) gehoert zu Commit $(feld commit), HEAD ist $kopf"
	[ "$(feld sauber)" = ja ] || die "Lauf $task ($komposition) lief auf einem Stand mit Aenderungen"
	printf 'L\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\n' "$komposition" "$target" "$task" "$(feld runId)" "$(feld commit)" \
		"$(feld artifactDigest)" "$(feld toolVersion)" "$code" >>"$arbeit/laeufe"
	: >"$arbeit/junit"
	if [ -d "$ablage/junit" ]; then
		find "$ablage/junit" -maxdepth 1 -name '*.xml' -type f | sort >"$arbeit/xml" || die "die JUnit-Liste scheitert"
		while IFS= read -r x; do
			awk -v k="$komposition" -v t="$task" -v d="$x" '
				function ent(s) {
					gsub(/&lt;/, "<", s); gsub(/&gt;/, ">", s); gsub(/&quot;/, "\"", s); gsub(/&apos;/, "\047", s)
					gsub(/&amp;/, "\\&", s)
					return s
				}
				function attr(s, n,   r) {
					if (!match(s, "[ \t]" n "=\"[^\"]*\"")) return ""
					r = substr(s, RSTART + length(n) + 3, RLENGTH - length(n) - 4)
					return ent(r)
				}
				function aus() {
					printf "J\t%s\t%s\t%s\t%s\t%s\t%d\t%s\n", k, t, kl, nm, st, int(zt * 1000 + 0.5), d
					offen = 0
				}
				/<testsuite[ \t>]/ { suite = 1 }
				/^[ \t]*<testcase[ \t]/ {
					if (offen) aus()
					nm = attr($0, "name"); kl = attr($0, "classname"); zt = attr($0, "time") + 0; st = "PASS"
					if (nm == "" || kl == "") { fehler = 1; exit }
					offen = 1
					if ($0 ~ /\/>[ \t]*$/) aus()
					next
				}
				offen && /^[ \t]*<error[ \t>\/]/ { st = "ERROR" }
				offen && /^[ \t]*<failure[ \t>\/]/ { if (st != "ERROR") st = "FAIL" }
				offen && /^[ \t]*<skipped[ \t>\/]/ { if (st == "PASS") st = "SKIPPED" }
				offen && /<\/testcase>/ { aus() }
				END { if (fehler || !suite) exit 3; if (offen) aus() }
			' "$x" >>"$arbeit/junit" || die "$x ist kein lesbarer JUnit-Bericht"
		done <"$arbeit/xml"
	fi
	[ -s "$arbeit/junit" ] || die "Lauf $task ($komposition) hat keine JUnit-Zeile"
	if [ "$code" != 0 ] && ! awk -F '\t' '$6 != "PASS" { f = 1 } END { exit !f }' "$arbeit/junit"; then
		die "Lauf $task ($komposition) endete mit Exit $code ohne roten Fall"
	fi
	cat "$arbeit/junit" >>"$arbeit/laeufe" || die "die Ablage der JUnit-Zeilen scheitert"
done <"$arbeit/liste"

{
	cat "$arbeit/zeilen" "$arbeit/ausnahmen"
	awk -F '\t' 'NR > 1 && NF >= 9 { printf "F\t%s\n", $0 }' "$faelle"
	cat "$arbeit/laeufe"
} >"$arbeit/eingang" || die "die Zusammenstellung scheitert"
mkdir -p "$arbeit/aus/berichte" || die "die Ablage ist nicht anlegbar"

# Zusammenfuehrung: schreibt bericht.json, berichte/*.json, den Kopf der Matrix und `B grund gegenstand`.
read -r -d '' ZUSAMMEN <<'AWK' || true
BEGIN { FS = "\t"; rang["PASS"] = 1; rang["SKIPPED"] = 2; rang["FAIL"] = 3; rang["ERROR"] = 4; rang["fehlt"] = 5 }
function js(s) {
	gsub(/\\/, "\\\\", s); gsub(/"/, "\\\"", s); gsub(/\t/, "\\t", s); gsub(/\r/, "\\r", s)
	return "\"" s "\""
}
function befund(g, s) { printf "B\t%s\t%s\n", g, s }
function liste(a, n,   i, r) { r = ""; for (i = 1; i <= n; i++) r = r (i > 1 ? ", " : "") a[i]; return r }
function sortiert(a, n,   i, j, t) {
	for (i = 2; i <= n; i++) { t = a[i]; for (j = i - 1; j >= 1 && a[j] > t; j--) a[j + 1] = a[j]; a[j + 1] = t }
}
$1 == "A" { na++; zeile[na] = $2; next }
$1 == "R" {
	z = $3
	if (z ~ /^—/) {
		k = ""
		if (match(z, /\([^)]*\)/)) k = substr(z, RSTART + 1, RLENGTH - 2)
		if (k == "Gate" || k == "Lieferung" || k == "Prozess" || k == "Dokumentation") klasse[$2] = k
		else befund("ohne-klasse", $2)
	} else if (z ~ /^ausgenommen/) {
		if ($2 == "LH-FA-26" || $2 == "LH-FA-27") klasse[$2] = "ausgenommen"
		else befund("ausnahme-unzulaessig", $2)
	}
	next
}
$1 == "F" {
	fall = $2 SUBSEP $3 SUBSEP $4
	if ($6 == "E2E") {
		if (!(fall in e2e)) { e2e[fall] = 1; ne++; ef[ne] = fall; ed[ne] = $2; ek[ne] = $3; ec[ne] = $4 }
		jf = $3 SUBSEP $4
		if (!((jf, fall) in jfh)) { jfh[jf, fall] = 1; jn[jf]++; jl[jf, jn[jf]] = fall }
		if ($7 ~ /^LH-FA-[0-9]+$/) { if (!(($7, fall) in fr)) { fr[$7, fall] = 1; rn[$7]++; rl[$7, rn[$7]] = fall } }
		else if ($7 !~ /^(SPEC|LH)-/) { if (!((fall, $7) in fs)) { fs[fall, $7] = 1; sn[fall]++; sl[fall, sn[fall]] = $7 } }
	} else if ($2 != "-") {
		art[fall] = $6; erg[fall] = $10; okl[fall] = $3; ofa[fall] = $4
		if ($7 ~ /^LH-FA-[0-9]+$/) { if (!(($7, fall) in ar)) { ar[$7, fall] = 1; an[$7]++; al[$7, an[$7]] = fall } }
		else if ($7 !~ /^(SPEC|LH)-/) { okn[fall]++; okt[fall, okn[fall]] = $7 ($9 == "-" ? "" : " " $9) }
	}
	next
}
$1 == "L" {
	nl++; lk[nl] = $2; la[nl] = $3; lt[nl] = $4; lr[nl] = $5; lc[nl] = $6; ldg[nl] = $7; lw[nl] = $8; le[nl] = $9
	if (!($2 in hatk)) { hatk[$2] = 1; nk++; komp[nk] = $2 }
	commit = $6; digest = $7
	next
}
$1 == "J" {
	nj++; jk[nj] = $2; jt[nj] = $3; jc[nj] = $4; jm[nj] = $5; js_[nj] = $6; jd[nj] = $7; jx[nj] = $8
	kl = $4; sub(/^.*\./, "", kl)
	fa = $5; sub(/\([^()]*\)(\[[0-9]+\])*$/, "", fa)
	jkl[nj] = kl; jfa[nj] = fa
	g = $2 SUBSEP $4 SUBSEP $5
	if (!(g in gesehen)) gesehen[g] = $3
	else if (gesehen[g] != $3) befund("doppelt", $2 " " $4 " \"" $5 "\" " gesehen[g] " " $3)
	r = $2 SUBSEP kl SUBSEP fa
	if (!(r in res)) { nr++; rk[nr] = $2; rkl[nr] = kl; rfa[nr] = fa; rt[nr] = $3; res[r] = $6 }
	else if (rang[$6] > rang[res[r]]) res[r] = $6
	next
}
END {
	# Ergebnis je Fall der Fallliste und Komposition; Szenarien je Fall.
	for (i = 1; i <= nr; i++) {
		r = rk[i] SUBSEP rkl[i] SUBSEP rfa[i]
		wo = rk[i] " " rt[i] " " rkl[i] " \"" rfa[i] "\""
		if (res[r] == "ERROR") befund("fehler", wo " ERROR")
		else if (res[r] != "PASS") befund("nicht-bestanden", wo " " res[r])
		jf = rkl[i] SUBSEP rfa[i]
		m = 0
		for (j = 1; j <= jn[jf]; j++) {
			fall = jl[jf, j]
			erg_fall[rk[i], fall] = res[r]
			m += sn[fall]
		}
		if (m == 0) befund("ohne-szenario", wo)
	}
	for (i = 1; i <= ne; i++) for (q = 1; q <= nk; q++) {
		if (!((komp[q], ef[i]) in erg_fall)) befund("nicht-ausgefuehrt", komp[q] " " ed[i] " " ek[i] " \"" ec[i] "\"")
		for (j = 1; j <= sn[ef[i]]; j++) {
			s = sl[ef[i], j]
			e = ((komp[q], ef[i]) in erg_fall) ? erg_fall[komp[q], ef[i]] : "fehlt"
			if (!((komp[q], s) in sz) || rang[e] > rang[sz[komp[q], s]]) sz[komp[q], s] = e
		}
	}
	# bericht.json: eine Zeile je Anforderung.
	b = "bericht.json"
	printf "{\n  \"schemaVersion\": 1,\n  \"commit\": %s,\n  \"artifactDigest\": %s,\n", js(commit), js(digest) > b
	printf "  \"runtimes\": [" > b
	for (q = 1; q <= nk; q++) printf "%s%s", (q > 1 ? ", " : ""), js(komp[q]) > b
	printf "],\n  \"functionCoverage\": {\n" > b
	for (i = 1; i <= na; i++) {
		id = zeile[i]
		printf "    %s: {", js(id) > b
		if (id in klasse) {
			if (klasse[id] == "ausgenommen") printf "\"nachweis\": \"ausgenommen\"" > b
			else printf "\"nachweis\": \"—\", \"klasse\": %s", js(klasse[id]) > b
		} else for (q = 1; q <= nk; q++) {
			delete ok; n = 0; delete rot; nrot = 0; delete hat
			for (j = 1; j <= rn[id]; j++) {
				fall = rl[id, j]
				for (h = 1; h <= sn[fall]; h++) {
					s = sl[fall, h]
					if (s in hat) continue
					hat[s] = 1
					if (sz[komp[q], s] == "PASS") ok[++n] = s
					else rot[++nrot] = s " (" sz[komp[q], s] ")"
				}
			}
			sortiert(ok, n); sortiert(rot, nrot)
			printf "%s%s: [", (q > 1 ? ", " : ""), js(komp[q]) > b
			for (h = 1; h <= n; h++) printf "%s%s", (h > 1 ? ", " : ""), js(ok[h]) > b
			printf "]" > b
			zelle[id, q] = (n > 0 ? liste(ok, n) : "fehlend") (nrot > 0 ? "; " liste(rot, nrot) : "")
		}
		printf "}%s\n", (i < na ? "," : "") > b
	}
	printf "  }\n}\n" > b
	close(b)
	# Berichte je Lauf nach SPEC-089.
	for (l = 1; l <= nl; l++) {
		f = "berichte/" lk[l] "-" lt[l] ".json"
		printf "[\n" > f
		erst = 1
		for (i = 1; i <= nj; i++) {
			if (jk[i] != lk[l] || jt[i] != lt[l]) continue
			jf = jkl[i] SUBSEP jfa[i]
			delete hat; delete sc; n = 0
			for (j = 1; j <= jn[jf]; j++) for (h = 1; h <= sn[jl[jf, j]]; h++) {
				s = sl[jl[jf, j], h]
				if (!(s in hat)) { hat[s] = 1; sc[++n] = s }
			}
			sortiert(sc, n)
			printf "%s  {\"schemaVersion\": 1, \"runId\": %s, \"commit\": %s, \"artifactDigest\": %s, ", (erst ? "" : ",\n"),
				js(lr[l]), js(lc[l]), js(ldg[l]) > f
			printf "\"scenarioId\": [" > f
			for (h = 1; h <= n; h++) printf "%s%s", (h > 1 ? ", " : ""), js(sc[h]) > f
			printf "], \"runtime\": %s, \"status\": %s, \"durationMs\": %d, \"evidenceRefs\": [%s], ", js(lk[l]),
				js(js_[i]), jd[i], js(jx[i]) > f
			printf "\"toolVersion\": %s, \"class\": %s, \"case\": %s}", js(lw[l]), js(jc[i]), js(jm[i]) > f
			erst = 0
		}
		printf "\n]\n" > f
		close(f)
	}
	# Kopf der Matrix.
	m = "matrix-kopf.md"
	print "# E2E-Abdeckung je Komposition" > m
	print "" > m
	print "Erzeugt von `make e2e-report` (`SPEC-283` Nr. 4) aus der Fallliste von `make spec-abdeckung` und den Läufen" > m
	print "der E2E-Targets; nicht von Hand ändern. Commit `" commit "`, Stand `" digest "`." > m
	print "Eine Zelle nennt die bestandenen Szenarien der Anforderung in der Komposition, „fehlend“ heißt: keines." > m
	print "„andere Stufen“ nennt Fälle außerhalb der E2E mit der Anforderung; sie zählen nicht als Szenario." > m
	print "" > m
	print "## Matrix" > m
	print "" > m
	kz = "| Anforderung |"; tz = "|---|"
	for (q = 1; q <= nk; q++) { kz = kz " " komp[q] " |"; tz = tz "---|" }
	print kz " andere Stufen |" > m
	print tz "---|" > m
	for (i = 1; i <= na; i++) {
		id = zeile[i]
		z = "| " id " |"
		for (q = 1; q <= nk; q++) {
			if (!(id in klasse)) z = z " " zelle[id, q] " |"
			else if (klasse[id] == "ausgenommen") z = z " ausgenommen |"
			else z = z " — (" klasse[id] ") |"
		}
		delete hat; delete an_; n = 0
		for (j = 1; j <= an[id]; j++) {
			fall = al[id, j]
			if (okn[fall] == 0) t = okl[fall] " \"" ofa[fall] "\""
			else { t = ""; for (h = 1; h <= okn[fall]; h++) t = t (h > 1 ? ", " : "") okt[fall, h] }
			t = t " (" art[fall] ", " erg[fall] ")"
			if (!(t in hat)) { hat[t] = 1; an_[++n] = t }
		}
		sortiert(an_, n)
		print z " " (n > 0 ? liste(an_, n) : "—") " |" > m
	}
	print "" > m
	print "## Läufe" > m
	print "" > m
	print "| Komposition | Target | Lauf | runId | Exit | JUnit-Zeilen |" > m
	print "|---|---|---|---|---|---|" > m
	for (l = 1; l <= nl; l++) {
		c = 0
		for (i = 1; i <= nj; i++) if (jk[i] == lk[l] && jt[i] == lt[l]) c++
		print "| " lk[l] " | " la[l] " | " lt[l] " | " lr[l] " | " le[l] " | " c " |" > m
	}
	close(m)
}
AWK
(cd "$arbeit/aus" && awk "$ZUSAMMEN" "$arbeit/eingang") >"$arbeit/befunde.roh" || die "die Zusammenfuehrung scheitert"

# Pruefung des Ausgangs: jede Anforderung des Lastenhefts hat eine Zeile in functionCoverage; eine Zeile ohne Ausnahme
# hat in jeder Komposition mindestens ein bestandenes Szenario.
awk -F '\t' '
	FILENAME ~ /zeilen$/ { soll[$2] = 1; next }
	/^  "runtimes": \[/ {
		s = $0; sub(/^[^[]*\[/, "", s); sub(/\].*$/, "", s); gsub(/[" ]/, "", s); nk = split(s, komp, ",")
		next
	}
	/^    "LH-FA-[0-9]+": \{/ {
		id = $0; sub(/^    "/, "", id); sub(/".*$/, "", id)
		ist[id] = 1
		if ($0 ~ /"nachweis": /) next
		for (q = 1; q <= nk; q++) {
			if (!match($0, "\"" komp[q] "\": \\[[^]]*\\]") || substr($0, RSTART, RLENGTH) ~ /\[\]$/)
				printf "B\tfehlend\t%s %s\n", id, komp[q]
		}
	}
	END { for (id in soll) if (!(id in ist)) printf "B\tzeile-fehlt\t%s\n", id }
' "$arbeit/zeilen" "$arbeit/aus/bericht.json" >>"$arbeit/befunde.roh" || die "die Pruefung des Berichts scheitert"

awk -F '\t' '$1 == "B" { printf "%s\t%s\n", $2, $3 }' "$arbeit/befunde.roh" | sort -u >"$arbeit/befunde" ||
	die "die Befundliste scheitert"
{
	cat "$arbeit/aus/matrix-kopf.md"
	printf '\n## Befunde\n\n'
	if [ -s "$arbeit/befunde" ]; then
		printf '| Befund | Gegenstand |\n|---|---|\n'
		awk -F '\t' '{ g = $2; gsub(/\|/, "\\|", g); printf "| %s | %s |\n", $1, g }' "$arbeit/befunde"
	else
		printf 'Keine.\n'
	fi
} >"$arbeit/aus/matrix.md" || die "die Matrix scheitert"
rm -f "$arbeit/aus/matrix-kopf.md"

mkdir -p build || die "build/ ist nicht anlegbar"
rm -rf build/e2e-report || die "build/e2e-report ist nicht leerbar"
cp -R "$arbeit/aus" build/e2e-report || die "build/e2e-report ist nicht ablegbar"

awk -F '\t' '{ printf "befund %s: %s\n", $1, $2 }' "$arbeit/befunde" || die "die Ausgabe scheitert"
anzahl="$(wc -l <"$arbeit/zeilen")" || die "die Summe scheitert"
fehlend="$(awk -F '\t' '$1 == "fehlend" { print $2 }' "$arbeit/befunde" | awk '{ print $1 }' | sort -u | wc -l)" ||
	die "die Summe scheitert"
befunde="$(wc -l <"$arbeit/befunde")" || die "die Summe scheitert"
echo "e2e-report: $((anzahl)) Anforderungen, $((fehlend)) ohne bestandenes Szenario, $((befunde)) Befunde;" \
	"Matrix build/e2e-report/matrix.md"
! awk -F '\t' '$1 == "fehler" { f = 1 } END { exit !f }' "$arbeit/befunde" || exit 2
[ "$befunde" -eq 0 ] || exit 1
