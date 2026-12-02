#!/usr/bin/env bash
# Probe zu ADR-0075: d-check (Modul structure, max-open-tasks mit Marke) ueber Kopien des eingecheckten Baums
# (git archive HEAD). Aufruf: bash lauf.sh (aus diesem Verzeichnis); braucht git, python3 und das abgelegte d-check
# (make dcheck-fetch; Standard .harness/state/bin/d-check, sonst DCHECK=<Pfad>), kein Docker, kein Netz. Schreibt
# <name>.out (stdout), <name>.err (stderr) und <name>.exit neben dieses Skript sowie version.txt, offene-haken.txt und
# zeit.txt. Die .d-check.yml des Repositories und alle Dateien im Baum bleiben unberuehrt: jede Aenderung betrifft nur
# eine Kopie unter mktemp; die Konfiguration einer Probe liegt als .d-check.probe.yml in der Kopie und wird mit
# --config gewaehlt.
set -euo pipefail
here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
root="$(git -C "$here" rev-parse --show-toplevel)"
D="${DCHECK:-$root/.harness/state/bin/d-check}"
arbeit="$(mktemp -d)"
trap 'rm -rf "$arbeit"' EXIT
DONE=docs/plan/planning/done
S25="$DONE/slice-025-sicht-verlinkung.md"

# lauf <name> <kopie>: d-check mit der Konfiguration der Probe; ohne Eintrag in .d-check.probe.yml die des Repos
lauf() {
	set +e
	(cd "$arbeit/$2" && "$D" --config .d-check.probe.yml .) >"$here/$1.out" 2>"$here/$1.err"
	echo $? >"$here/$1.exit"
	set -e
}

# eintraege <name>: der structure-Eintrag der Probe, wie ihn .d-check.yml tragen soll bzw. als Variante
eintrag() {
	case "$1" in
	soll) cat <<'YML'
  - files: "docs/plan/planning/done/slice-*.md"
    section: "## 2. Definition of Done"
    max-open-tasks: 0
    open-tasks-require-marker: "Gegenstand"
    open-tasks-require-marker-section: '^#{1,3} [0-9]+\. Closure-Notiz'
    hint: "Offene Haken der DoD setzen oder in der Closure-Notiz die Zeile **Gegenstand:** schreiben"
YML
		;;
	ohne-marke) cat <<'YML'
  - files: "docs/plan/planning/done/slice-*.md"
    section: "## 2. Definition of Done"
    max-open-tasks: 0
YML
		;;
	marke-fett) cat <<'YML'
  - files: "docs/plan/planning/done/slice-*.md"
    section: "## 2. Definition of Done"
    max-open-tasks: 0
    open-tasks-require-marker: "**Gegenstand:**"
    open-tasks-require-marker-section: '^#{1,3} [0-9]+\. Closure-Notiz'
YML
		;;
	rekursiv-ohne-ausnahme) cat <<'YML'
  - files: "docs/plan/planning/done/**/slice-*.md"
    section-pattern: '^#{2,3} [0-9]+\. Definition of Done'
    sections: each
    max-open-tasks: 0
    open-tasks-require-marker: "Gegenstand"
    open-tasks-require-marker-section: '^#{1,3} [0-9]+\. Closure-Notiz'
YML
		;;
	rekursiv-mit-ausnahme) cat <<'YML'
  - files: "docs/plan/planning/done/**/slice-*.md"
    section-pattern: '^#{2,3} [0-9]+\. Definition of Done'
    sections: each
    max-open-tasks: 0
    open-tasks-require-marker: "Gegenstand"
    open-tasks-require-marker-section: '^#{1,3} [0-9]+\. Closure-Notiz'
    exempt-paths: ["docs/plan/planning/done/altbestand/**", "docs/plan/planning/done/wave-*/**"]
YML
		;;
	esac
}

# kopie <name> <eintrag|->: eine Kopie des Baums; die Konfiguration der Probe ist die des Repos, mit dem Eintrag hinter
# dem bestehenden Eintrag von structure (am Kommentar vor linelength)
kopie() {
	mkdir "$arbeit/$1"
	git -C "$root" archive HEAD | tar -x -C "$arbeit/$1"
	python3 -I - "$arbeit/$1/.d-check.yml" "$arbeit/$1/.d-check.probe.yml" "$2" "$arbeit/eintrag-$1" <<'PY'
import sys
quelle, ziel, name, blk = sys.argv[1:5]
t = open(quelle).read()
if name != '-':
    anker = '          cell-max-chars: 200\n# linelength'
    assert t.count(anker) == 1
    t = t.replace(anker, '          cell-max-chars: 200\n' + open(blk).read() + '# linelength')
open(ziel, 'w').write(t)
PY
}
neu() { # neu <name> <eintrag|->
	[ "$2" = - ] || eintrag "$2" >"$arbeit/eintrag-$1"
	kopie "$1" "$2"
}
# plan <kopie> <datei> <von>: legt <datei> unter done/ in der Kopie an, als Abwandlung von <von> (stdin -> stdout)
# Dazu ein Report unter docs/reviews, dessen Name die Nummer 099 nennt: die Review-Zusage der Vorlage soll das Modul reviews
# nicht als Befund melden, damit nur die Befunde von structure und spans uebrig bleiben.
abwandeln() { # abwandeln <kopie> <neue-datei> <sed-ausdruck...>
	local k="$1" f="$2"
	shift 2
	sed "$@" "$arbeit/$k/$S25" >"$arbeit/$k/$DONE/$f"
	printf '# Probe-Report slice-099\n' >"$arbeit/$k/docs/reviews/2026-12-02-slice-099.md"
}

# 0. Version des abgelegten d-check und Bestand der offenen Kaestchen
{
	"$D" --print-mk | grep -E '^DCHECK_(IMAGE|DIGEST) ' || true
	grep -E '^DCHECK_(IMAGE|DIGEST) \?=' "$root/d-check.mk"
} >"$here/version.txt"
{
	echo "# offene Kaestchen ('- [ ]' am Zeilenanfang) je Plan unter done/, ohne Unterverzeichnisse"
	for f in "$root/$DONE"/slice-*.md; do
		echo "$(basename "$f") $(grep -c '^- \[ \]' "$f")"
	done
	echo "# Plaene unter done/ in Unterverzeichnissen (Kurzfassungen; Volltext im ZIP, nicht gelesen)"
	find "$root/$DONE" -mindepth 2 -name 'slice-*.md' | wc -l
} >"$here/offene-haken.txt"

# 1. Bestand: Konfiguration des Repos, mit dem Eintrag, ohne Marke, mit der Marke in Fettschrift, rekursive Varianten
neu repo-alt -;                     lauf repo-alt repo-alt
neu repo-neu soll;                  lauf repo-neu repo-neu
neu repo-ohne-marke ohne-marke;     lauf repo-ohne-marke repo-ohne-marke
neu repo-marke-fett marke-fett;     lauf repo-marke-fett repo-marke-fett
neu repo-rekursiv-ohne rekursiv-ohne-ausnahme; lauf repo-rekursiv-ohne repo-rekursiv-ohne
neu repo-rekursiv-mit rekursiv-mit-ausnahme;   lauf repo-rekursiv-mit repo-rekursiv-mit

# 2. Rot: ein gelieferter Plan in done/ (Kopie von slice-025) mit offenem Kaestchen und ohne Marke in der Closure-Notiz
GEG='^- \*\*Gegenstand:\*\*'
neu rot-ohne-zeile soll
abwandeln rot-ohne-zeile slice-099-probe.md "/$GEG/{N;d}"
lauf rot-ohne-zeile rot-ohne-zeile
neu rot-ohne-fett soll
abwandeln rot-ohne-fett slice-099-probe.md "s/$GEG/- Gegenstand:/"
lauf rot-ohne-fett rot-ohne-fett
neu rot-prosa soll
abwandeln rot-prosa slice-099-probe.md "/$GEG/{N;c\\
- Der Gegenstand liegt bei slice-076.
}"
lauf rot-prosa rot-prosa
# die Marke steht in einem anderen Abschnitt als der Closure-Notiz (§6 statt §7)
neu rot-falscher-abschnitt soll
abwandeln rot-falscher-abschnitt slice-099-probe.md \
	"/$GEG/d;s/^## 6\. .*/&\n\n- **Gegenstand:** entfallen: Probe./"
lauf rot-falscher-abschnitt rot-falscher-abschnitt
# die Ueberschrift der Definition of Done heisst anders
neu rot-ueberschrift soll
abwandeln rot-ueberschrift slice-099-probe.md "s/^## 2\. Definition of Done/## 2. DoD/"
lauf rot-ueberschrift rot-ueberschrift
# die Kurzfassung eines archivierten Plans liegt flach in done/ (ohne Abschnitt)
neu rot-kurzfassung soll
printf '# slice-098 — Kurzfassung\n\n> **ARCHIVIERT** — Volltext: archive.zip\n' >"$arbeit/rot-kurzfassung/$DONE/slice-098-kurz.md"
lauf rot-kurzfassung rot-kurzfassung

# 3. Gruen: Marke in Fettschrift mit Doppelpunkt ausserhalb; alle Kaestchen gesetzt ohne Marke; offene Haken im Zitat
#    und im Zaun (die der Modul-Zaehler nicht liest, Grenze der ADR); der Haken mit Stern als Listenmarke (rot, nicht gruen)
neu gruen-marke-doppelpunkt-aussen soll
abwandeln gruen-marke-doppelpunkt-aussen slice-099-probe.md 's/^- \*\*Gegenstand:\*\*/- **Gegenstand**:/'
lauf gruen-marke-doppelpunkt-aussen gruen-marke-doppelpunkt-aussen
neu gruen-marke-ohne-listenpunkt soll
abwandeln gruen-marke-ohne-listenpunkt slice-099-probe.md 's/^- \*\*Gegenstand:\*\*/**Gegenstand:**/'
lauf gruen-marke-ohne-listenpunkt gruen-marke-ohne-listenpunkt
neu gruen-alle-gesetzt soll
abwandeln gruen-alle-gesetzt slice-099-probe.md "/$GEG/d;s/^- \[ \]/- [x]/"
lauf gruen-alle-gesetzt gruen-alle-gesetzt
neu gruen-zitat soll
abwandeln gruen-zitat slice-099-probe.md "/$GEG/d;s/^- \[ \]/> - [ ]/"
lauf gruen-zitat gruen-zitat
neu gruen-zaun soll
abwandeln gruen-zaun slice-099-probe.md \
	"/$GEG/d;s/^- \[ \]/- [x]/;s/^## 2\. Definition of Done/&\n\n\`\`\`text\n- [ ] im Zaun\n\`\`\`/"
lauf gruen-zaun gruen-zaun
neu rot-stern soll
abwandeln rot-stern slice-099-probe.md "/$GEG/d;s/^- \[ \]/* [ ]/"
lauf rot-stern rot-stern

# 4. Blindheit: ein vergessener Schluss-Zaun vor den Kaestchen (Marke fehlt); Modul spans meldet ihn, structure nicht
neu blind-zaun soll
abwandeln blind-zaun slice-099-probe.md "/$GEG/d;s/^## 2\. Definition of Done/&\n\n\`\`\`text\nein Zaun ohne Ende/"
lauf blind-zaun blind-zaun

# 5. Bestand der archivierten Plaene: je ZIP unter done/, je Plan (planning/done/**/slice-*.md im Archiv) die offenen
#    und gesetzten Kaestchen der DoD (Zeilen "- [ ]" und "- [x]" am Zeilenanfang), ob eine fette Zeile Gegenstand (mit oder ohne Listenpunkt)
#    steht, und ob das einzige offene Kaestchen das der drei Paarungen ist. Die Archive werden nur gelesen; das Gate
#    liest sie nicht.
python3 -I - "$root/$DONE" >"$here/archive-haken.txt" <<'PY'
import glob, re, sys, zipfile
wurzel = sys.argv[1]
print("# archiv plan offen gesetzt gegenstand nur-paarungen")
summe = [0, 0, 0, 0, 0]
for z in sorted(glob.glob(wurzel + "/**/archive.zip", recursive=True)):
    arch = z[len(wurzel) + 1:].split("/")[0]
    zf = zipfile.ZipFile(z)
    for n in sorted(zf.namelist()):
        if not re.search(r"planning/done/.*/slice-[^/]*\.md$", n):
            continue
        t = zf.read(n).decode()
        offen = re.findall(r"^- \[ \] (.*)", t, re.M)
        gesetzt = len(re.findall(r"^- \[[xX]\] ", t, re.M))
        geg = 1 if re.search(r"^(- )?\*\*Gegenstand:\*\*", t, re.M) else 0
        nur = 1 if offen and all(o.startswith("Die drei Paarungen") for o in offen) else 0
        print(arch, n.rsplit("/", 1)[1][:9], len(offen), gesetzt, geg, nur)
        summe[0] += 1
        summe[1] += 1 if offen else 0
        summe[2] += geg
        summe[3] += nur
        summe[4] += 1 if offen and not geg else 0
print("# Plaene", summe[0], "mit offenem Kaestchen", summe[1], "mit Zeile Gegenstand", summe[2],
      "nur Paarungen offen", summe[3], "offen ohne Zeile Gegenstand", summe[4])
PY

# 6. Zeit: Wandzeit eines Laufs ueber den Baum, Konfiguration des Repos und mit Eintrag, zwoelf Laeufe je Fall
{
	echo "# Sekunden je Lauf von d-check ueber den Baum, repo-alt und repo-neu abwechselnd, zwoelf Laeufe je Fall"
	for _ in $(seq 12); do
		for fall in repo-alt repo-neu; do
			a=$(date +%s.%N)
			(cd "$arbeit/$fall" && "$D" --config .d-check.probe.yml . >/dev/null 2>&1) || true
			b=$(date +%s.%N)
			echo "$fall $(python3 -I -c "print(round($b - $a, 2))")"
		done
	done
} >"$here/zeit.txt"
