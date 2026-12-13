#!/usr/bin/env bash
# umzugsbilanz.sh — das Gate `make umzugsbilanz` (SPEC-544 Anm. 11, SPEC-121 Nr. 4, SPEC-081; ADR-0109).
# Aufruf: umzugsbilanz.sh [--bericht <verz>]
#         umzugsbilanz.sh --gruende      (die geschlossene Menge der Gruende, je Zeile `<grund> <exit>`)
# Geprueft wird das git-Repository des Arbeitsverzeichnisses, ab seiner Wurzel; der Bericht liegt ohne --bericht unter
# build/reports/umzugsbilanz/ dieser Wurzel, ein relativer Pfad von --bericht gilt ab dem Arbeitsverzeichnis.
# Basis (Nr. 1): Referenz refs/heads/main, ohne sie refs/remotes/origin/main, ohne Abruf. Ist HEAD Vorfahr der Referenz
# oder gleich ihr, ist die Basis HEAD^1, sonst git merge-base HEAD <Referenz>. HEAD ohne Eltern-Commit in einem nicht
# flachen Klon: nichts zu pruefen, Exit 0 mit Hinweis. Verglichen wird mit dem Arbeitsbaum (git grep --untracked:
# verfolgte und neue, nicht ignorierte Dateien).
# Fall und Ort (Nr. 2): Methode mit @Test, @TestFactory oder @ParameterizedTest (auch voll qualifiziert) in *.kt oder
# *.java unter einem Verzeichnis src/; Kennung einfacher Name der innersten umgebenden Klasse und Methodenname ohne
# Backticks, Ort <projekt>/src/<satz> vor und nach dem ersten Pfadsegment src. Gelesen werden die Dateien, die eine
# dieser Annotationen oder @Nested tragen; Kommentare, Zeichenketten samt Vorlagen und Zeichenliterale zaehlen nicht.
# Eine Methode ohne Fall-Annotation kennt das Gate allein aus diesen Dateien.
# Tabelle (Nr. 3): Zeilen unter `### Fall → Ziel` in §3 (`## 3`) eines Plans docs/plan/planning/**/slice-*.md, der sich
# zwischen Basis und Arbeitsbaum aendert, Kopfzeile genau `| Fall | Ziel | Rest gehalten von |`; umzaeunte Bloecke
# zaehlen nicht. Eine Zeile wird allein geprueft, wenn ihre Zelle Fall eine bilanzpflichtige Kennung nennt.
# Angaben einer Zelle sind `Klasse` „Methode“ und Markdown-Links; ein Link loest relativ zum Plan auf, ohne Anker.
# Zusage: Exit 0 ohne Befund und ohne ungueltigen Aufbau; Exit 1 mit Befund; Exit 2 bei ungueltigem Aufbau (Gruende mit
# Exit 2 unten), einem scheiternden Werkzeug oder einer abweichenden Selbstprobe. Eine unlesbare Stelle im Quelltext
# nennt der Lauf neben den Befunden der Bilanz; ohne Basis oder mit abweichender Selbstprobe endet er vor der Bilanz.
# Bericht (Nr. 6): je Befund eine Zeile `pfad: fall: grund`, darunter eingerueckt die Erlaeuterung; Hinweise und die
# Summe beginnen mit `umzugsbilanz:`. Unter <bericht> umzugsbilanz.json (gate, status, referenz, basis, befunde[] mit
# ruleId, modul, ergebnis, exceptionId, datei, zeile, fall, meldung; hinweise[]; bilanz[] je bilanzpflichtigem Paar)
# und umzugsbilanz.xml (JUnit, je Paar ein testcase, je Befund des Aufbaus ein error).
# Kopplung: tools/repo/umzugsbilanz-fixtures.sh liest --gruende und haelt jeden Grund gegen seine Beispiele;
# tools/repo/spec-abdeckung.sh liest das Programm ERKENNUNG aus dieser Datei, zwischen seiner Kopfzeile und `AWK`.
set -euo pipefail
export LC_ALL=C

# Die geschlossene Menge der Gruende (SPEC-121 Nr. 1) mit ihrem Exit.
GRUENDE="ohne-zeile 1
ziel-leer 1
ziel-form 1
ziel-mehrdeutig 1
testmethode-fehlt 1
testmethode-ohne-annotation 1
traeger-fehlt 1
traeger-abgeschlossen 1
traeger-nennt-nicht 1
traeger-selbst 1
adr-fehlt 1
rest-leer 1
rest-verboten 1
rest-entfall 1
rest-unaufgeloest 1
keine-referenz 2
kein-vorfahr 2
flacher-klon 2
methode-unerkannt 2
klasse-unerkannt 2
nested 2
selbstprobe 2"

if [ "${1-}" = --gruende ]; then
	printf '%s\n' "$GRUENDE"
	exit 0
fi

bericht=""
while [ $# -gt 0 ]; do
	case "$1" in
	--bericht)
		[ $# -ge 2 ] || { echo "umzugsbilanz: --bericht ohne Wert" >&2; exit 2; }
		bericht="$2"
		case "$bericht" in /*) ;; *) bericht="$PWD/$bericht" ;; esac
		shift 2
		;;
	*) echo "umzugsbilanz: unbekannte Option $1" >&2; exit 2 ;;
	esac
done

arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT

die() {
	echo "umzugsbilanz: $*" >&2
	if [ -n "$bericht" ] && mkdir -p "$bericht" 2>/dev/null; then
		printf '{"gate":"umzugsbilanz","status":"ERROR","befunde":[],"hinweise":[],"bilanz":[]}\n' \
			>"$bericht/umzugsbilanz.json"
	fi
	exit 2
}

# g: git mit festen Werten fuer die Schalter, die die Ausgabe von grep und diff formen.
g() {
	git -c grep.column=false -c grep.lineNumber=false -c grep.fullName=false -c color.ui=never "$@"
}

wurzel="$(git rev-parse --show-toplevel 2>/dev/null)" || die "kein git-Arbeitsbaum"
cd "$wurzel"
[ -n "$bericht" ] || bericht="$wurzel/build/reports/umzugsbilanz"

FALLMUSTER='@([A-Za-z_][A-Za-z0-9_]*[.])*(Test|TestFactory|ParameterizedTest|Nested)([^A-Za-z0-9_]|$)'
QUELLEN=(':(glob)**/src/**/*.kt' ':(glob)**/src/**/*.java')

# Erkennung: liest `pfad SOH zeile SOH inhalt` (git grep -z -n, NUL durch SOH ersetzt) und schreibt je Fall
# `<stand> F klasse methode ort pfad zeile`, je weiterer Methode `<stand> M klasse methode` und je unlesbarer Stelle
# `A pfad zeile grund`, durch Tabulator getrennt.
read -r -d '' ERKENNUNG <<'AWK' || true
BEGIN {
	FS = "\001"
	TOK = "`[^`]*`|@[A-Za-z_][A-Za-z0-9_.]*|::[A-Za-z_][A-Za-z0-9_]*|[.][A-Za-z_][A-Za-z0-9_]*|[A-Za-z_][A-Za-z0-9_]*|[{}()<>:]"
	RE_CODE = "//|/[*]|\"\"\"|\"|'|`"
	RE_T = RE_CODE "|[{}]"
	RE_KOMM = "/[*]|[*]/"
	RE_S_KT = "\\\\.|\"|[$][{]"
	RE_S_JAVA = "\\\\.|\""
	RE_R_KT = "\"\"\"|[$][{]"
	RE_R_JAVA = "\\\\.|\"\"\""
	RE_CHAR = "^'(\\\\u[0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f]|\\\\.|[^\\\\'][^\\\\']?[^\\\\']?[^\\\\']?)'"
	datei = ""
}
function anfang(p,   q, i, rest, j) {
	datei = p; kotlin = (p ~ /[.]kt$/)
	q = "/" p; i = index(q, "/src/")
	rest = substr(q, i + 5); j = index(rest, "/")
	ort = (i > 1 ? substr(q, 2, i - 2) "/" : "") "src/" (j > 0 ? substr(rest, 1, j - 1) : "")
	n = 0; kommentar = 0; tiefe = 0; klammer = 0; k = 0; wartName = 0; wartKlasse = ""; wk = 0
	funState = 0; funGen = 0; fn = ""; offen = 0; letzt = ""
}
function ende() { if (offen) aufbau(oz, "methode-unerkannt"); offen = 0 }
function aufbau(z, grund) { printf "A\t%s\t%s\t%s\n", datei, z, grund }
function methode(name,   c) {
	c = (k > 0 ? kn[k] : "")
	if (offen) {
		if (c == "") aufbau(oz, "klasse-unerkannt")
		else printf "%s\tF\t%s\t%s\t%s\t%s\t%s\n", stand, c, name, ort, datei, oz
		offen = 0
	} else if (c != "") printf "%s\tM\t%s\t%s\n", stand, c, name
}
function schliessen() { if (offen && klammer == ok) { aufbau(oz, "methode-unerkannt"); offen = 0 } }
function saeubern(s,   out, m, i, re) {
	out = ""
	while (s != "") {
		if (kommentar > 0) {
			if (!match(s, RE_KOMM)) break
			m = substr(s, RSTART, 2); s = substr(s, RSTART + 2)
			if (m == "*/") kommentar--
			else if (kotlin) kommentar++
			if (kommentar == 0) out = out " "
			continue
		}
		if (n > 0 && ctx[n] == "S") {
			if (!match(s, kotlin ? RE_S_KT : RE_S_JAVA)) { s = ""; break }
			m = substr(s, RSTART, RLENGTH); s = substr(s, RSTART + RLENGTH)
			if (m == "\"") n--
			else if (m == "${") { ctx[++n] = "T"; tb[n] = 0 }
			continue
		}
		if (n > 0 && ctx[n] == "R") {
			if (!match(s, kotlin ? RE_R_KT : RE_R_JAVA)) { s = ""; break }
			m = substr(s, RSTART, RLENGTH); s = substr(s, RSTART + RLENGTH)
			if (m == "\"\"\"") { while (substr(s, 1, 1) == "\"") s = substr(s, 2); n-- }
			else if (m == "${") { ctx[++n] = "T"; tb[n] = 0 }
			continue
		}
		re = (n == 0 ? RE_CODE : RE_T)
		if (!match(s, re)) { if (n == 0) out = out s; s = ""; break }
		if (n == 0) out = out substr(s, 1, RSTART - 1)
		m = substr(s, RSTART, RLENGTH); s = substr(s, RSTART + RLENGTH)
		if (m == "//") { s = ""; break }
		if (m == "/*") { kommentar = 1; continue }
		if (m == "\"\"\"") { if (n == 0) out = out "\"\""; ctx[++n] = "R"; continue }
		if (m == "\"") { if (n == 0) out = out "\"\""; ctx[++n] = "S"; continue }
		if (m == "'") {
			if (match("'" s, RE_CHAR)) { s = substr("'" s, RLENGTH + 1); if (n == 0) out = out "''" }
			else if (n == 0) out = out "'"
			continue
		}
		if (m == "`") {
			i = index(s, "`")
			if (i == 0) { if (n == 0) out = out "`" s; s = ""; break }
			if (n == 0) out = out "`" substr(s, 1, i)
			s = substr(s, i + 1)
			continue
		}
		if (m == "{") { tb[n]++; continue }
		if (tb[n] > 0) tb[n]--
		else n--
	}
	return out
}
function zeilenende(   j) { for (j = 1; j <= n; j++) if (ctx[j] == "S") { n = j - 1; break } }
function tok(t,   c, a) {
	c = substr(t, 1, 1)
	if (wartName) {
		wartName = 0
		if (c ~ /[A-Za-z_]/ || c == "`") { wartKlasse = t; gsub(/`/, "", wartKlasse); wk = klammer; letzt = ""; return }
		if (t == "{" || t == ":") { wartKlasse = "*"; wk = klammer }
	}
	if (t == "{") {
		schliessen()
		tiefe++
		if (wartKlasse != "" && klammer == wk) {
			k++; kn[k] = (wartKlasse == "*" ? (k > 1 ? kn[k - 1] : "") : wartKlasse); kt[k] = tiefe
		}
		wartKlasse = ""; funState = 0; letzt = ""
		return
	}
	if (t == "}") {
		schliessen()
		tiefe--
		while (k > 0 && kt[k] > tiefe) k--
		wartKlasse = ""; funState = 0; letzt = ""
		return
	}
	if (t == "(") {
		if (funState == 2) methode(fn)
		else if (!kotlin && funState == 0 && letzt != "" && klammer == 0 && k > 0 && kt[k] == tiefe) methode(letzt)
		funState = 0; klammer++; letzt = ""
		return
	}
	if (t == ")") { if (klammer > 0) klammer--; letzt = ""; return }
	if (t == "<") { if (funState == 1) funGen++; letzt = ""; return }
	if (t == ">") { if (funState == 1 && funGen > 0) funGen--; letzt = ""; return }
	if (c == ":") { letzt = ""; return }
	if (c == "@") {
		a = substr(t, 2); sub(/.*[.]/, "", a)
		if (a == "Test" || a == "TestFactory" || a == "ParameterizedTest") {
			if (!offen) { offen = 1; oz = zeile; ok = klammer }
		} else if (a == "Nested") aufbau(zeile, "nested")
		letzt = ""
		return
	}
	if (c == ".") { if (funState == 2) fn = substr(t, 2); letzt = ""; return }
	if (c == "`") {
		if (funState == 1 && funGen == 0) { fn = substr(t, 2, length(t) - 2); funState = 2 }
		letzt = ""
		return
	}
	if (funState == 1) {
		if (funGen > 0) return
		if (t == "interface") { funState = 0; wartName = 1; return }
		fn = t; funState = 2
		return
	}
	if (kotlin) {
		if (t == "fun") { funState = 1; funGen = 0; wartKlasse = ""; letzt = ""; return }
		if (t == "class" || t == "interface" || t == "object") { schliessen(); wartName = 1; letzt = ""; return }
		if (t == "val" || t == "var") { schliessen(); if (klammer == wk) wartKlasse = ""; letzt = ""; return }
	} else if (t == "class" || t == "interface" || t == "enum" || t == "record") {
		schliessen(); wartName = 1; letzt = ""
		return
	}
	letzt = t
}
{
	p = $1
	if (praefix != "" && substr(p, 1, length(praefix)) == praefix) p = substr(p, length(praefix) + 1)
	if (p != datei) { if (datei != "") ende(); anfang(p) }
	zeile = $2
	rest = saeubern(substr($0, length($1) + length($2) + 3))
	while (match(rest, TOK)) { t = substr(rest, RSTART, RLENGTH); rest = substr(rest, RSTART + RLENGTH); tok(t) }
	zeilenende()
}
END { if (datei != "") ende() }
AWK

# faelle <stand> <rev oder leer fuer den Arbeitsbaum> <ausgabe>: die Erkennung ueber alle Dateien des Stands, die eine
# Fall-Annotation oder @Nested tragen.
faelle() {
	local stand="$1" rev="$2" aus="$3" rc=0 praefix="" liste p
	local -a dateien=() schalter=(--untracked) revs=()
	if [ -n "$rev" ]; then
		schalter=()
		revs=("$rev")
		praefix="$rev:"
	fi
	# git grep endet bei einem unlesbaren Objekt mit Exit 1 wie ohne Treffer; jede Zeile auf stderr ist ein Abbruch.
	g grep "${schalter[@]}" -l -z -I -E "$FALLMUSTER" "${revs[@]}" -- "${QUELLEN[@]}" >"$arbeit/liste-$stand" \
		2>"$arbeit/fehler-$stand" || rc=$?
	if [ "$rc" -gt 1 ] || [ -s "$arbeit/fehler-$stand" ]; then
		die "git grep scheitert beim Suchen der Faelle ($stand, Exit $rc): $(head -n 1 "$arbeit/fehler-$stand")"
	fi
	while IFS= read -r -d '' p; do
		dateien+=("${p#"$praefix"}")
	done <"$arbeit/liste-$stand"
	: >"$aus"
	[ "${#dateien[@]}" -gt 0 ] || return 0
	liste="$arbeit/inhalt-$stand"
	rc=0
	GIT_LITERAL_PATHSPECS=1 g grep "${schalter[@]}" -z -n -I -e '' "${revs[@]}" -- "${dateien[@]}" >"$liste" \
		2>"$arbeit/fehler-$stand" || rc=$?
	if [ "$rc" -ne 0 ] || [ -s "$arbeit/fehler-$stand" ]; then
		die "git grep scheitert beim Lesen der Faelle ($stand, Exit $rc): $(head -n 1 "$arbeit/fehler-$stand")"
	fi
	tr '\000' '\001' <"$liste" >"$liste.soh" || die "tr scheitert ($stand)"
	awk -v stand="$stand" -v praefix="$praefix" "$ERKENNUNG" "$liste.soh" >"$aus" || die "die Erkennung scheitert ($stand)"
}

# Selbstprobe (Nr. 7): eingebettete Quelltexte mit bekannter Fallmenge und bekannten unlesbaren Stellen.
selbstprobe() {
	local d="$arbeit/selbstprobe" ist soll
	mkdir -p "$d/m/src/test/kotlin" "$d/m/src/test/java"
	cat >"$d/m/src/test/kotlin/Probe.kt" <<'KT'
package probe

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest

/* Kommentar mit @Test fun kommentiert() { /* verschachtelt */ } */
class ProbeTest {
    private val text = "kein Fall: @Test fun zeichenkette() { ${mapOf("k" to "}")["k"]} }"
    private val roh = """
        @Test fun rohtext() {
    """"
    private val zeichen = '{'

    @Test
    fun einfach() {
        val typ = ProbeTest::class
    }

    @ParameterizedTest(name = "{0} }")
    @org.junit.jupiter.params.provider.ValueSource(ints = [1, 2])
    fun `mit Leerzeichen, it's ok`(
        wert: Int,
    ) {
    }

    @org.junit.jupiter.api.TestFactory
    internal fun <T : Comparable<T>> fabrik(): List<T> = emptyList()

    fun helfer() {
        val o = object : Runnable { override fun run() {} }
    }

    class Innen {
        @Test fun innen() {}
    }

    companion object {
        @JvmStatic
        fun quelle() = listOf(1)
    }
}
KT
	cat >"$d/m/src/test/java/Probe.java" <<'JAVA'
package probe;

class JavaProbe {
    private static final char KLAMMER = '}';
    // @Test void kommentiert() {}

    @Test
    public void einfach() throws Exception {
        String s = "@Test void zeichen() {";
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void parameter(int wert) {}

    @TestFactory
    java.util.stream.Stream<DynamicTest> fabrik() { return null; }

    void helfer() {}
}
JAVA
	cat >"$d/m/src/test/kotlin/Fehler.kt" <<'KT'
class FehlerTest {
    @Test
    val keineMethode = 1

    @Nested
    inner class Innen {
        @Test fun x() {}
    }
}

@Test
fun ohneKlasse() {}
KT
	cat >"$d/m/src/test/kotlin/Konstruktor.kt" <<'KT'
class DTest(@TempDir val dir: Path, var n: Int = 0) {
    @Test fun d1() {}
}

class ETest {
    fun e1() {}

    inner class Sub(val x: Int) {
        @Test fun e1() {}
    }
}
KT
	: >"$d/dump"
	for p in m/src/test/kotlin/Fehler.kt m/src/test/kotlin/Konstruktor.kt m/src/test/kotlin/Probe.kt \
		m/src/test/java/Probe.java; do
		awk -v p="$p" '{ printf "%s\001%d\001%s\n", p, NR, $0 }' "$d/$p" >>"$d/dump"
	done
	ist="$(awk -v stand=S -v praefix="" "$ERKENNUNG" "$d/dump" | sort)" || die "die Erkennung scheitert in der Selbstprobe"
	soll="$(sort <<'SOLL'
A	m/src/test/kotlin/Fehler.kt	2	methode-unerkannt
A	m/src/test/kotlin/Fehler.kt	5	nested
A	m/src/test/kotlin/Fehler.kt	11	klasse-unerkannt
S	F	Innen	x	m/src/test	m/src/test/kotlin/Fehler.kt	7
S	F	DTest	d1	m/src/test	m/src/test/kotlin/Konstruktor.kt	2
S	M	ETest	e1
S	F	Sub	e1	m/src/test	m/src/test/kotlin/Konstruktor.kt	9
S	F	ProbeTest	einfach	m/src/test	m/src/test/kotlin/Probe.kt	14
S	F	ProbeTest	mit Leerzeichen, it's ok	m/src/test	m/src/test/kotlin/Probe.kt	19
S	F	ProbeTest	fabrik	m/src/test	m/src/test/kotlin/Probe.kt	26
S	F	Innen	innen	m/src/test	m/src/test/kotlin/Probe.kt	34
S	M	ProbeTest	helfer
S	M	ProbeTest	run
S	M	ProbeTest	quelle
S	F	JavaProbe	einfach	m/src/test	m/src/test/java/Probe.java	7
S	F	JavaProbe	parameter	m/src/test	m/src/test/java/Probe.java	12
S	F	JavaProbe	fabrik	m/src/test	m/src/test/java/Probe.java	16
S	M	JavaProbe	helfer
SOLL
)"
	if [ "$ist" != "$soll" ]; then
		echo "umzugsbilanz: Selbstprobe weicht ab:" >&2
		diff <(printf '%s\n' "$soll") <(printf '%s\n' "$ist") | sed 's/^/  /' >&2 || true
		return 1
	fi
}

ergebnis="$arbeit/ergebnis"
: >"$ergebnis"
# aufbau <pfad> <zeile> <grund> <erlaeuterung>: ein Befund des Aufbaus (Exit 2).
aufbau() { printf 'A\t%s\t%s\t%s\t%s\n' "$1" "$2" "$3" "$4" >>"$ergebnis"; }
hinweis() { printf 'H\t-\t-\t-\t%s\n' "$1" >>"$ergebnis"; }

if ! selbstprobe; then
	aufbau - - selbstprobe "die Erkennung findet in den eingebetteten Quelltexten nicht die bekannte Fallmenge"
fi

referenz="" basis="" herkunft=""
if git rev-parse -q --verify 'refs/heads/main^{commit}' >/dev/null; then
	referenz=main
elif git rev-parse -q --verify 'refs/remotes/origin/main^{commit}' >/dev/null; then
	referenz=origin/main
fi
flach="$(git rev-parse --is-shallow-repository)" || die "git rev-parse scheitert"
# Ein git ohne --is-shallow-repository gibt die Option woertlich aus; jede Antwort ausser true und false ist Exit 2.
case "$flach" in
true | false) ;;
*) die "git rev-parse --is-shallow-repository antwortet nicht mit true oder false: $flach" ;;
esac
if ! grep -q '^A' "$ergebnis"; then
	if [ -z "$referenz" ]; then
		aufbau - - keine-referenz "weder main noch origin/main vorhanden"
	elif ! git rev-parse -q --verify 'HEAD^{commit}' >/dev/null; then
		aufbau - - kein-vorfahr "HEAD hat keinen Commit"
	elif git merge-base --is-ancestor HEAD "$referenz"; then
		if basis="$(git rev-parse -q --verify 'HEAD^1^{commit}')"; then
			herkunft="HEAD^1, HEAD liegt auf $referenz"
		elif [ "$flach" = true ]; then
			aufbau - - flacher-klon "flacher Klon, HEAD ohne Vorgaenger"
		else
			hinweis "HEAD hat keinen Vorgaenger, nichts zu pruefen"
		fi
	elif basis="$(git merge-base HEAD "$referenz")"; then
		herkunft="git merge-base HEAD $referenz"
	elif [ "$flach" = true ]; then
		aufbau - - flacher-klon "flacher Klon ohne gemeinsamen Vorfahren von HEAD und $referenz"
	else
		aufbau - - kein-vorfahr "HEAD und $referenz haben keinen gemeinsamen Vorfahren"
	fi
fi

# Tabellen: je Zeile `Z plan zeile fall ziel rest`.
read -r -d '' TABELLEN <<'AWK' || true
function trim(s) { sub(/^[ \t]+/, "", s); sub(/[ \t]+$/, "", s); return s }
FNR == 1 { in3 = 0; fz = 0; zaun = 0; tab = 0 }
{ l = $0; sub(/[ \t\r]+$/, "", l) }
l ~ /^(```|~~~)/ { zaun = !zaun; tab = 0; next }
zaun { next }
l ~ /^## / { in3 = (l ~ /^## 3([.]|[ ]|$)/); fz = 0; tab = 0; next }
l ~ /^#/ { fz = (in3 && l == "### Fall → Ziel"); tab = 0; next }
fz && l ~ /^[|]/ {
	if (tab == 0) { tab = (l == "| Fall | Ziel | Rest gehalten von |") ? 1 : -1; next }
	if (tab == 1) { tab = (l ~ /^[|][ :-]*-[ :-]*[|][ :-]*-[ :-]*[|][ :-]*-[ :-]*[|]$/) ? 2 : -1; next }
	if (tab == 2) {
		z = l; sub(/^[|]/, "", z); sub(/[|]$/, "", z)
		if (split(z, c, "|") == 3) printf "Z\t%s\t%d\t%s\t%s\t%s\n", FILENAME, FNR, trim(c[1]), trim(c[2]), trim(c[3])
	}
	next
}
{ tab = 0 }
AWK

# Bewertung: liest Faelle beider Staende und die Zeilen der Tabellen; schreibt je bilanzpflichtigem Paar
# `P fall ort art pfad zeile ergebnis`, je Befund `B pfad zeile fall grund erlaeuterung`, je Hinweis `H pfad zeile fall
# text`.
read -r -d '' BEWERTUNG <<'AWK' || true
BEGIN { FS = "\t"; ADR = "^docs/plan/adr/[0-9][0-9][0-9][0-9]-[^/]*[.]md$"
	PLAN = "^docs/plan/planning/(open|next|in-progress|done)/(.*/)?slice-[^/]*[.]md$" }
function fallform(kl, me) { return "`" kl "` „" me "“" }
function trim(s) { sub(/^[ \t]+/, "", s); sub(/[ \t]+$/, "", s); return s }
function norm(p,   a, n, i, st, m, o) {
	n = split(p, a, "/"); m = 0
	for (i = 1; i <= n; i++) {
		if (a[i] == "" || a[i] == ".") continue
		if (a[i] == "..") { if (m == 0) return ""; m--; continue }
		st[++m] = a[i]
	}
	o = ""
	for (i = 1; i <= m; i++) o = o (i > 1 ? "/" : "") st[i]
	return o
}
function existiert(f,   x, r) { r = (getline x < f); close(f); return r >= 0 }
function nennt(f, fall,   x, in3, r) {
	in3 = 0; r = 0
	while ((getline x < f) > 0) {
		if (x ~ /^## /) in3 = (x ~ /^## 3([.]|[ ]|$)/)
		else if (in3 && index(x, fall) > 0) { r = 1; break }
	}
	close(f)
	return r
}
# angaben <text>: zaehlt die Angaben (Fall-Form und Markdown-Link) und legt sie in at, av, ak, am ab.
function angaben(s,   n, i, j, a, b, rest, r2, kl) {
	n = 0
	while (1) {
		i = index(s, "`"); j = index(s, "[")
		if (i == 0 && j == 0) break
		if (j > 0 && (i == 0 || j < i)) {
			rest = substr(s, j + 1); a = index(rest, "](")
			if (a == 0) { s = rest; continue }
			b = index(substr(rest, a + 2), ")")
			if (b == 0) { s = rest; continue }
			n++; at[n] = "link"; av[n] = substr(rest, a + 2, b - 1)
			s = substr(rest, a + 2 + b)
			continue
		}
		rest = substr(s, i + 1); a = index(rest, "`")
		if (a == 0) break
		kl = substr(rest, 1, a - 1); rest = substr(rest, a + 1)
		if (substr(rest, 1, length(" „")) == " „") {
			r2 = substr(rest, length(" „") + 1); b = index(r2, "“")
			if (b > 0) {
				n++; at[n] = "fall"; ak[n] = kl; am[n] = substr(r2, 1, b - 1)
				s = substr(r2, b + length("“"))
				continue
			}
		}
		s = rest
	}
	return n
}
# pruefe <nr> <plan> <fall>: loest Angabe nr relativ zum Plan auf; setzt art (methode, traeger, entfall, leer), grund
# und text. Der Plan der Zeile selbst ist kein Traeger.
function pruefe(x, plan, fall,   t, r, dir) {
	dir = plan; sub(/\/[^\/]*$/, "", dir)
	grund = ""; text = ""; art = ""
	if (at[x] == "fall") {
		art = "methode"; text = fallform(ak[x], am[x])
		if ((ak[x] SUBSEP am[x]) in wk) return
		grund = ((ak[x] SUBSEP am[x]) in wm) ? "testmethode-ohne-annotation" : "testmethode-fehlt"
		return
	}
	t = av[x]; sub(/#.*/, "", t); r = (t ~ /^[A-Za-z][A-Za-z0-9+.-]*:/ ? "" : norm(dir "/" t)); text = r
	if (r ~ ADR) { art = "entfall"; if (!existiert(r)) grund = "adr-fehlt"; return }
	if (r ~ PLAN) {
		art = "traeger"
		if (r == norm(plan)) grund = "traeger-selbst"
		else if (!existiert(r)) grund = "traeger-fehlt"
		else if (r ~ /^docs\/plan\/planning\/done\//) grund = "traeger-abgeschlossen"
		else if (!nennt(r, fall)) grund = "traeger-nennt-nicht"
		return
	}
	text = (r == "" ? t : r); grund = "ziel-form"
}
function verboten(r,   x) {
	x = r; gsub("Ä", "ä", x); x = tolower(x); gsub(/[ \t]+/, " ", x)
	return index(x, "hält keiner") > 0 || x ~ /kein fall([^a-z]|$)/
}
function befund(p, z, fall, g, e) { printf "B\t%s\t%s\t%s\t%s\t%s\n", p, z, fall, g, e; nb++ }
function zeile(i, fall,   p, n, r, teile, m, j, zart, ziel, e) {
	p = zp[i]; ziel = zz[i]; r = zr[i]; zart = ""
	n = angaben(ziel)
	if (n == 0) befund(p, zl[i], fall, ziel == "" ? "ziel-leer" : "ziel-form", ziel == "" ? "Zelle Ziel ist leer" : "keine Angabe: " ziel)
	else if (n > 1) befund(p, zl[i], fall, "ziel-mehrdeutig", n " Angaben, erwartet genau eine")
	else {
		pruefe(1, p, fall); zart = art
		if (grund != "") befund(p, zl[i], fall, grund, text)
	}
	if (zart == "entfall") printf "H\t%s\t%s\t%s\tGegenstand entfaellt (%s)\n", p, zl[i], fall, text
	if (r == "") { befund(p, zl[i], fall, "rest-leer", "Zelle Rest gehalten von ist leer"); return }
	if (verboten(r)) { befund(p, zl[i], fall, "rest-verboten", r); return }
	if (zart == "entfall") { if (r != "—") befund(p, zl[i], fall, "rest-entfall", "nach einer Entscheidung ist der Rest —, nicht " r); return }
	if (r == "—") { befund(p, zl[i], fall, "rest-entfall", "— steht allein nach einer Entscheidung im Ziel"); return }
	if (r == "Ziel hält alles") { printf "H\t%s\t%s\t%s\tZiel haelt alles\n", p, zl[i], fall; return }
	m = split(r, teile, "·")
	for (j = 1; j <= m; j++) {
		e = trim(teile[j])
		if (e == "") { befund(p, zl[i], fall, "rest-unaufgeloest", "leere Angabe"); continue }
		n = angaben(e)
		if (n != 1) { befund(p, zl[i], fall, "rest-unaufgeloest", (n == 0 ? "keine Angabe: " : "mehr als eine Angabe: ") e); continue }
		pruefe(1, p, fall)
		if (art == "entfall") befund(p, zl[i], fall, "rest-unaufgeloest", "eine Entscheidung ist keine Angabe des Rests: " text)
		else if (grund != "") befund(p, zl[i], fall, "rest-unaufgeloest", grund ": " text)
	}
}
$1 == "B" && $2 == "F" { bf[$3 SUBSEP $4 SUBSEP $5] = $6 SUBSEP $7; next }
$1 == "W" && $2 == "F" { wf[$3 SUBSEP $4 SUBSEP $5] = 1; wk[$3 SUBSEP $4] = 1; wo[$3 SUBSEP $4] = wo[$3 SUBSEP $4] "\n" $5; next }
$1 == "W" && $2 == "M" { wm[$3 SUBSEP $4] = 1; next }
$1 == "Z" { nz++; zp[nz] = $2; zl[nz] = $3; zf[nz] = $4; zz[nz] = $5; zr[nz] = $6; zeilen[$4] = zeilen[$4] " " nz; next }
END {
	for (key in bf) {
		if (key in wf) continue
		split(key, s, SUBSEP); split(bf[key], q, SUBSEP)
		fall = fallform(s[1], s[2]); kurz = s[1] SUBSEP s[2]
		nach = ""; no = split(wo[kurz], orte, "\n")
		for (j = 2; j <= no; j++) if (!((kurz SUBSEP orte[j]) in bf)) nach = nach (nach == "" ? "" : ", ") orte[j]
		art = (nach == "" ? "Wegfall aus " s[3] : "Wechsel des Quellsatzes von " s[3] " nach " nach)
		pn++; pf[pn] = fall; po[pn] = s[3]; pa[pn] = art; pp[pn] = q[1]; pz[pn] = q[2]
		faelle[fall] = 1
	}
	for (fall in faelle) {
		vor = nb
		if (zeilen[fall] == "") {
			for (j = 1; j <= pn; j++) if (pf[j] == fall) befund(pp[j], pz[j], fall, "ohne-zeile", pa[j])
		} else {
			m = split(trim(zeilen[fall]), nr, " ")
			for (j = 1; j <= m; j++) zeile(nr[j], fall)
		}
		rot[fall] = (nb > vor)
	}
	for (j = 1; j <= pn; j++) printf "P\t%s\t%s\t%s\t%s\t%s\t%s\n", pf[j], po[j], pa[j], pp[j], pz[j], rot[pf[j]] ? "FAIL" : "PASS"
	# Hinweise auch fuer Zeilen ohne bilanzpflichtige Kennung (Nr. 4: jede Zeile).
	for (i = 1; i <= nz; i++) {
		if (zf[i] in faelle) continue
		if (zr[i] == "Ziel hält alles") printf "H\t%s\t%s\t%s\tZiel haelt alles\n", zp[i], zl[i], zf[i]
		if (angaben(zz[i]) == 1) {
			pruefe(1, zp[i], zf[i])
			if (art == "entfall") printf "H\t%s\t%s\t%s\tGegenstand entfaellt (%s)\n", zp[i], zl[i], zf[i], text
		}
	}
}
AWK

nbasis=0 nbaum=0
if [ -n "$basis" ]; then
	faelle B "$basis" "$arbeit/basis"
	faelle W "" "$arbeit/baum"
	awk -F '\t' '$1 == "A" { printf "A\t%s\t%s\t%s\tZeile %s\n", $2, $3, $4, $3 }' "$arbeit/basis" "$arbeit/baum" \
		>>"$ergebnis" || die "das Lesen der Befunde des Aufbaus scheitert"
	nbasis="$(grep -c '^B	F' "$arbeit/basis" || true)"
	nbaum="$(grep -c '^W	F' "$arbeit/baum" || true)"
	g diff --no-ext-diff --no-relative --no-renames --name-only -z "$basis" -- docs/plan/planning >"$arbeit/diff" ||
		die "git diff scheitert"
	git ls-files -o --exclude-standard -z -- docs/plan/planning >>"$arbeit/diff" || die "git ls-files scheitert"
	plaene=()
	while IFS= read -r -d '' p; do
		case "${p##*/}" in slice-*.md) [ -f "$p" ] && plaene+=("$p") ;; esac
	done <"$arbeit/diff"
	: >"$arbeit/zeilen"
	if [ "${#plaene[@]}" -gt 0 ]; then
		awk "$TABELLEN" "${plaene[@]}" >"$arbeit/zeilen" || die "das Lesen der Tabellen scheitert"
	fi
	awk -F '\t' '$1 != "A"' "$arbeit/basis" "$arbeit/baum" "$arbeit/zeilen" >"$arbeit/eingang" ||
		die "das Zusammenfuehren scheitert"
	awk "$BEWERTUNG" "$arbeit/eingang" >>"$ergebnis" || die "die Bewertung scheitert"
fi

# Ausgabe, Bericht und Exit.
mkdir -p "$bericht" || die "$bericht laesst sich nicht anlegen"
read -r -d '' AUSGABE <<'AWK' || true
BEGIN { FS = "\t" }
function js(s) { gsub(/\\/, "\\\\", s); gsub(/"/, "\\\"", s); gsub(/\t/, "\\t", s); return "\"" s "\"" }
function xs(s) { gsub(/&/, "\\&amp;", s); gsub(/</, "\\&lt;", s); gsub(/>/, "\\&gt;", s); gsub(/"/, "\\&quot;", s); return s }
function zahl(z) { return z ~ /^[0-9]+$/ ? z : "null" }
$1 == "A" { na++; a[na] = $0 }
$1 == "B" { nb++; b[nb] = $0 }
$1 == "H" { nh++; h[nh] = $0 }
$1 == "P" { np++; pp[np] = $0 }
END {
	status = (na > 0 ? "ERROR" : (nb > 0 ? "FAIL" : "PASS"))
	for (i = 1; i <= na; i++) { split(a[i], f, FS); printf "%s: -: %s\n  %s\n", f[2], f[4], f[5] }
	for (i = 1; i <= nb; i++) { split(b[i], f, FS); printf "%s: %s: %s\n  %s\n", f[2], f[4], f[5], f[6] }
	for (i = 1; i <= nh; i++) {
		split(h[i], f, FS)
		if (f[2] == "-") printf "umzugsbilanz: Hinweis: %s\n", f[5]
		else printf "umzugsbilanz: Hinweis: %s: %s: %s\n", f[2], f[4], f[5]
	}
	printf "umzugsbilanz: %s; Referenz %s, Basis %s (%s); Faelle der Basis %d, des Arbeitsbaums %d; bilanzpflichtig %d, Befunde %d, Befunde des Aufbaus %d, Hinweise %d\n", status, referenz == "" ? "-" : referenz, basis == "" ? "-" : basis, herkunft == "" ? "-" : herkunft, nbasis, nbaum, np, nb, na, nh
	j = bericht "/umzugsbilanz.json"
	printf "{\"gate\":\"umzugsbilanz\",\"status\":\"%s\",\"referenz\":%s,\"basis\":%s,\"befunde\":[", status, referenz == "" ? "null" : js(referenz), basis == "" ? "null" : js(basis) > j
	t = ""
	for (i = 1; i <= na; i++) {
		split(a[i], f, FS)
		printf "%s{\"ruleId\":%s,\"modul\":%s,\"ergebnis\":\"FAIL\",\"exceptionId\":null,\"datei\":%s,\"zeile\":%s,\"fall\":null,\"meldung\":%s}", t, js(f[4]), js(f[2]), js(f[2]), zahl(f[3]), js(f[5]) > j
		t = ","
	}
	for (i = 1; i <= nb; i++) {
		split(b[i], f, FS)
		printf "%s{\"ruleId\":%s,\"modul\":%s,\"ergebnis\":\"FAIL\",\"exceptionId\":null,\"datei\":%s,\"zeile\":%s,\"fall\":%s,\"meldung\":%s}", t, js(f[5]), js(f[2]), js(f[2]), zahl(f[3]), js(f[4]), js(f[6]) > j
		t = ","
	}
	printf "],\"hinweise\":[" > j
	t = ""
	for (i = 1; i <= nh; i++) {
		split(h[i], f, FS)
		printf "%s{\"datei\":%s,\"zeile\":%s,\"fall\":%s,\"meldung\":%s}", t, f[2] == "-" ? "null" : js(f[2]), zahl(f[3]), f[4] == "-" ? "null" : js(f[4]), js(f[5]) > j
		t = ","
	}
	printf "],\"bilanz\":[" > j
	t = ""
	for (i = 1; i <= np; i++) {
		split(pp[i], f, FS)
		printf "%s{\"fall\":%s,\"ort\":%s,\"art\":%s,\"datei\":%s,\"zeile\":%s,\"ergebnis\":\"%s\"}", t, js(f[2]), js(f[3]), js(f[4]), js(f[5]), zahl(f[6]), f[7] > j
		t = ","
	}
	printf "]}\n" > j
	x = bericht "/umzugsbilanz.xml"
	fehler = 0
	for (i = 1; i <= np; i++) { split(pp[i], f, FS); if (f[7] == "FAIL") fehler++ }
	printf "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<testsuite name=\"umzugsbilanz\" tests=\"%d\" failures=\"%d\" errors=\"%d\">\n", (np + na > 0 ? np + na : 1), fehler, na > x
	for (i = 1; i <= np; i++) {
		split(pp[i], f, FS)
		printf "  <testcase classname=\"%s\" name=\"%s\">", xs(f[3]), xs(f[2]) > x
		if (f[7] == "FAIL") {
			m = ""
			for (q = 1; q <= nb; q++) { split(b[q], e, FS); if (e[4] == f[2]) m = m (m == "" ? "" : "; ") e[2] ": " e[5] " (" e[6] ")" }
			printf "<failure message=\"%s\"/>", xs(m) > x
		}
		printf "</testcase>\n" > x
	}
	for (i = 1; i <= na; i++) {
		split(a[i], f, FS)
		printf "  <testcase classname=\"%s\" name=\"%s\"><error message=\"%s\"/></testcase>\n", xs(f[2]), xs(f[4]), xs(f[5]) > x
	}
	if (np + na == 0) printf "  <testcase classname=\"umzugsbilanz\" name=\"umzugsbilanz\"></testcase>\n" > x
	printf "</testsuite>\n" > x
	exit (na > 0 ? 2 : (nb > 0 ? 1 : 0))
}
AWK
sort -t "$(printf '\t')" -k1,1 -k2,2 -k3,3n -k4 "$ergebnis" >"$arbeit/sortiert" || die "sort scheitert"
rc=0
awk -v bericht="$bericht" -v referenz="$referenz" -v basis="$basis" -v herkunft="$herkunft" -v nbasis="$nbasis" \
	-v nbaum="$nbaum" "$AUSGABE" "$arbeit/sortiert" || rc=$?
case "$rc" in 0 | 1 | 2) exit "$rc" ;; *) die "die Ausgabe scheitert (Exit $rc)" ;; esac
