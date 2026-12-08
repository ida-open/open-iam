# Verifikation · slice-274 · 2026-12-08

**Rolle** Verifier · **Veröffentlichter Prüfstand** `569074ef6a58376111a62cb3672d58ec32597a86` · **Nachschau
Berichtseinstieg** `e625154988f07678f6b0dc26d2d8f90f3bf81e6e`

**Verdikt** Die Offline-Diagnose erfüllt ihre Lieferpunkte. Der LOW-Befund des Reviews ist im redaktionellen
Nachtrag behoben. Die Messdaten grenzen Zeitabschnitte ein. Eine Ursache einzelner SQL-Wartezeiten oder ein
erreichbarer Speedup ist daraus nicht belegt.

Geprüft im unabhängigen, sauberen Leseklon gegen
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) , SPEC-190/203 Nr. 2,
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) /0045, die Lieferpunkte des
Slice-Plans und den unabhängigen R1-Review. Das Git-Delta zum Korrekturcommit enthält ausschließlich den ersten
Absatz in `docs/plan/adr/belege/0023/messbericht-slice-274.md` . Er definiert die übrige Schreibzeit als gesamte
schreibende Transaktion abzüglich beider Lock-Anforderungsintervalle und des JDBC-Commits.

## Rohdaten und Zeitrechnung

Der einmalige Vergleich verarbeitet die zehn A-Läufe des veröffentlichten Slice-049-Belegs auf Mess-Commit
`3cb76851d3a09796959bdbd6c755f7273ccefb67` . Alle sechs Einträge in `quellen.sha256` sind bestätigt. Die entpackten
Kopien beider Primär-CSV stimmen mit dem Primärmanifest überein. Die unabhängige Reproduktion aus dem getrennten
Klon in `/tmp/open-iam-slice-274-beleg.DhLklR` ergibt bytegleiche `auswertung.tsv` , `vergleich.tsv` und `probe.txt`
.

Eine eigene ganzzahlige Python-Auswertung liest Paar 1 aus den veröffentlichten CSV, ordnet die halboffenen
Intervalle mit separat summierter Katalogzeit zu und vergleicht jedes Feld dreier Replikatzeilen. Alle Werte stimmen
nanosekundengenau überein.

| Konfiguration | Gemeinsame Wandzeit in ns | Erfasste Schreib-Commits | Übrige Schreibzeit in ns |
|---|---:|---:|---:|
| 1 Replikat | 60.779.621.046 | 10.000 | 13.478.589.891 |
| 2 Replikate, Replikat 1 | 41.223.918.863 | 4.992 | 11.906.266.595 |
| 2 Replikate, Replikat 2 | 41.223.918.863 | 5.008 | 11.946.547.716 |

Auch alle 15 veröffentlichten Replikatzeilen schließen exakt zu ihrer Wandzeit. Aus den je Lauf und Commit
normierten Replikatsummen ergeben sich 1,416 → 2,385 ms übrige Schreibzeit und 2,216 → 2,682 ms sonstige
Transaktionen als jeweilige Mediane. Beide Zeitklassen steigen in allen fünf gepaarten Vergleichen. Die
Paketladeintervalle können diese Zeit belegen und stehen außerhalb der disjunkten Summe. Rohrechnung
`/tmp/open-iam-verify-274-evidence.IQ4t4o/independent.txt` .

## Gegenproben und Gates

- Die feste positive Fixture geht bei 5 ns über die Sekundengrenze. Das Ein-Replikat-Fenster von 21 ns enthält einen
  Rollback, 1 ns unbelegte Zeit und eine letzte Rückgabe außerhalb des Fensters. In der Zwei-Replikat-Fassung
  beträgt die Wandzeit 22 ns. Das erste Replikat weist 6 ns Überlappung und 12 ns Nachlauf aus, die spätere Rückgabe
  ist dort enthalten. Das zweite Replikat beginnt 4 ns nach der ersten Anforderung. Die separat berechneten
  Katalogintervalle verändern die Wandzeitsumme nicht.
- Ein entfernter erforderlicher Sperrmarker und ein zusätzliches A-Paar scheitern in der Markenprüfung mit Exit 2.
  Die Eingabe mit veränderten CSV-Bytes scheitert bereits an der Prüfsummengrenze mit Exit 2 und ohne akzeptierte
  Auswertung. Der unabhängige Wiederaufruf in der Lesekopie reproduzierte alle vier Probezeilen bytegleich.
- `make gates` endete auf `569074ef` mit Exit 0. Architektur und SOLID meldeten 0 Befunde, der Vertragssensor 556
  PASS und 0 FAIL, die Stempel-Selbstprobe 254 erwartete Ergebnisse. 42 von 44 Einheiten wurden übernommen. Rohlog
  und Exitdatei `/tmp/open-iam-slice-274-gates-569074ef.log` und `/tmp/open-iam-slice-274-gates-569074ef.exit` . Der
  gesamte Slice-Diff liegt unter `docs/` . Damit greift keine Durchstichpflicht nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

Die Betreiberentscheidung aus Slice 049 hält beide ADRs und den Schwellenwert 1,600 bei. Die zusätzliche Diagnose
ändert weder die gemessene Quote 1,533224 noch diese Bewertung. Die verbleibende Messlücke betrifft die einzelnen
Operationen innerhalb der Schreib- und sonstigen Transaktionszeit. Zur Closure bleiben Ablage, Lerneintrag,
Registersichtung und Risikoausgänge.
