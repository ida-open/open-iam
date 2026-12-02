#!/usr/bin/env bash
# Auszaehlung zu ADR-0076 (Geltungsbereich Hauptquellen): rechnet aus den Rohdaten, ohne Werkzeuglauf.
# Aufruf aus der Wurzel: bash docs/plan/adr/belege/0076/haupt-auszaehlung.sh > docs/plan/adr/belege/0076/haupt-auszaehlung.txt
# Eingang: ../0014/solid-messung/befunde-tdswire-linie-leicht.txt (Zeile `pfad:zeile:Regel`, Standardwerte, 1113 Zeilen),
# haupt-werte.txt (Detekt ueber die Dateien mit /src/main/ unter blf/ und iam/, niedrige Schwellen, Konfiguration
# haupt-werte.yml, mit dem Wert in der Meldung; MaxLineLength 120 gehoert zur selben Konfiguration), die Proben der ADR
# (nest3, cond3, ifc4, objekt11-ignorePrivate-*, largeclass300 und 350) und werte-longparameterlist.txt.
set -euo pipefail
d="$(cd "${BASH_SOURCE[0]%/*}" && pwd)"
m="$d/../0014/solid-messung"
roh="$m/befunde-tdswire-linie-leicht.txt"
H='^(blf|iam)/.*/src/main/'
echo "# Klassen der Rohdaten (Pfad nach Messbericht): Test = /src/test/, /src/durchstich/, /testing/, Name auf Test.kt"
awk -F: '{p=$1; if (p ~ /\/src\/test\// || p ~ /\/src\/durchstich\// || p ~ /\/testing\// || p ~ /Test(Base)?\.kt$/) c="Test"
  else if (p ~ /\/src\/messung\//) c="Messwerkzeug"; else if (p ~ /^referenzanwendung\/src\/main\//) c="Referenzanwendung main"
  else c="Haupt (blf/ und iam/, src/main)"; print c}' "$roh" | sort | uniq -c
echo "# Haupt je Regel (Standardwerte, Rohdaten)"
grep -E "$H" "$roh" | awk -F: '{print $NF}' | sort | uniq -c | sort -rn
echo "# SOLID-nah (Cognitive, Cyclomatic, LongMethod, ComplexCondition, TooManyFunctions) nach Klasse"
for k in "$H" '^referenzanwendung/src/messung/' '/src/(test|durchstich)/'; do
  echo "$k: $(grep -E "$k" "$roh" | awk -F: '$NF ~ /^(CognitiveComplexMethod|CyclomaticComplexMethod|LongMethod|ComplexCondition|TooManyFunctions)$/' | wc -l)"
done
echo "# MaxLineLength Haupt: Befunde, Dateien (haupt-werte.txt, Baum des Laufs)"
grep -E "$H" "$d/haupt-werte.txt" | grep -c ': MaxLineLength' || true
grep -E "$H" "$d/haupt-werte.txt" | grep ': MaxLineLength' | cut -d: -f1 | sort -u | wc -l
grep -E "$H" "$d/haupt-werte.txt" | grep ': MaxLineLength' | cut -d: -f1 | sort | uniq -c | sort -rn | head -6 | sed -E 's#[^ ]*/##'
echo "# MaxLineLength Messwerkzeug (Rohdaten)"
grep -E '^referenzanwendung/src/messung/' "$roh" | awk -F: '$NF=="MaxLineLength"' | wc -l
echo "# Werte je Regel in Haupt: Anzahl Funde ueber der Schwelle (haupt-werte.txt, Wert aus der Meldung)"
wert() { grep -E "$H" "$d/haupt-werte.txt" | grep ": $1 " | sed -E "$2" | grep -E '^[0-9]+$' || true; }
ueber() { awk -v t="$1" '$1>t' | wc -l; }
for t in 10 11 14 15 16; do echo "CyclomaticComplexMethod > $t: $(wert CyclomaticComplexMethod 's/.*complexity: ([0-9]+)\).*/\1/' | ueber $t)"; done
for t in 15 16 17 19; do echo "CognitiveComplexMethod > $t: $(wert CognitiveComplexMethod 's/.*complexity: ([0-9]+)\).*/\1/' | ueber $t)"; done
for t in 40 44 45 50 60; do echo "LongMethod > $t: $(wert LongMethod 's/.*too long \(([0-9]+)\).*/\1/' | ueber $t)"; done
for t in 10 11 12; do echo "TooManyFunctions je Klasse > $t (private gezaehlt): $(grep -E "$H" "$d/haupt-werte.txt" | grep ": TooManyFunctions " | grep "| Class '" | sed -E "s/.*with '([0-9]+)' functions.*/\1/" | ueber $t)"; done
for t in 11; do echo "TooManyFunctions je Objekt > $t (private gezaehlt): $(grep -E "$H" "$d/haupt-werte.txt" | grep ": TooManyFunctions " | grep "| Object '" | sed -E "s/.*with '([0-9]+)' functions.*/\1/" | ueber $t)"; done
for t in 2 3 4; do echo "ReturnCount > $t: $(wert ReturnCount 's/.*has ([0-9]+) return.*/\1/' | ueber $t)"; done
echo "# Proben (Haupt)"
for p in nest3 nest4 cond3 cond4 ifc4 ifc5 largeclass300 largeclass350 objekt11-ignorePrivate-true objekt11-ignorePrivate-false; do
  echo "$p: $(grep -cE "$H" "$d/$p.txt" || true)"; done
echo "# Parameter (Funktion: LongParameterList mit Typaufloesung, Messbericht; Konstruktor: Konsist-Messung, KTOR)"
grep -E "$H" "$m/werte-longparameterlist.txt" | awk -F: '$3=="function" && $4>6 {n++; print "Funktion > 6: " $1 ":" $2 " (" $4 ")"} END {print "Funktionen > 6 in Haupt: " n+0}' | sed -E 's#[^ ]*/##'
grep '^KTOR|' "$m/konsist-messung.txt" | grep -E "\|(ObjectComponent|RecalculationRunner|ProcessKernel|RulePackageCatalog)$" | awk -F'|' '$2>9 {n++; print "Konstruktor > 9: " $4 " (" $2 ")"} END {print "Konstruktoren > 9 in Haupt (Dienstklassen): " n+0}'
