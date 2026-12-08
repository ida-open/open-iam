# Slice slice-274: Skalierungslücke im Neuberechnungspfad eingrenzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt.
Er wechselt nur durch `git mv` zwischen `open/`, `next/`, `in-progress/` und `done/` (Baseline-Modul 5).

**Welle:** ohne Welle.

**Bezug:** [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Scope) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-203` Nr. 2 · `SPEC-190` · `SPEC-386` Nr. 6 · `SPEC-463`.

**Verantwortlich:** Codex (Zweig slice-274).

**Autor:** Codex (Architect-Entwurf). **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Die bereits erhobenen Marker des produktiven Neuberechnungspfads von Bestand A quantifizieren die
zusätzlichen Zeitanteile neben den beobachteten Rechte- und Kettenkopf-Intervallen. Der Bericht weist aus,
welche Anteile die vorhandenen Marker trennen und welche offen bleiben.

**Ausgangslage.** Slice-049 misst fünf Paare mit je 10.000 Aufträgen. Die Laufmediane sind 63,205504 s
bei einem und 41,223919 s bei zwei Replikaten. Der Quotient 1,533224 unterschreitet 1,6. A nutzt
die Legacy-Basiskomposition ohne aktives Policy-Modell. Der produktive A-Schreibpfad nimmt den Rechtezähler
mit `SHARED`, der Zähler bleibt unverändert (Δ0). Bei zwei Replikaten betragen die mediansierten Anteile
der Aufruf-Warteintervalle am Rechtezähler und am Audit-Kettenkopf 1,94 % und 3,08 % der
Schreibtransaktionszeit. Aufrufbeginn bis Rückkehr liefert das Warteintervall einschließlich Datenbankumlauf.
Vom Erhalt der Sperre bis zum Commit-Ende misst der Primärbericht getrennt die Haltezeit.

Der Betreiber bestätigte am 2026-12-08, [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) und
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) beizubehalten und die Leistungslücke
weiter zu
untersuchen. Für diese Messung ist kein leistungsbezogener Re-Evaluierungs-Trigger aus den beiden ADRs belegt.
Alle Zielwerte gelten weiter. Bestand B nutzt das aktive Folgemodell mit `ADVANCE` und wird in Slice-049
getrennt ohne Zielwert gemessen.

**Ausdrücklich außerhalb des Slice:**

- Produktive Änderungen an Worker, Queue, Policy, Transaktionen, Vorrat und Audit-Kette. Die Diagnose liefert
  Entscheidungsgrundlagen aus dem bereits gelaufenen Pfad.
- Zusätzliche Messung, Profilvarianten oder Instrumentierung. Die eingefrorenen Rohdaten begrenzen die Aussage.
- API- und Release-Gates der Leistungsmessung. Deren Abnahme bleibt Teil von `wave-008-release`.

## 2. Definition of Done

- [x] Die Auswertung verarbeitet die zehn gültigen A-Läufe des verifizierten Slice-049-Belegs mit dem
      dokumentierten Schema. Die festen Gegenproben in §3 sind einmal beobachtet. Rohdaten, Mess-Commit,
      Berichtsfassung und Auswertung sind reproduzierbar verbunden.
- [x] Ein prüfbarer Beleg unter [ADR-0023-Belege](../../adr/belege/0023/README.md) nennt je Paar die
      Zeitzerlegung und die Replikatverteilung, weist Überlappungen und Rest aus, und benennt die
      belegte Eingrenzung oder die verbleibende Messlücke. Die ursprüngliche Abnahme bleibt nachvollziehbar.
- [x] `make gates` ist grün.
- [x] Unabhängiger Review und unabhängige Verifikation unter `docs/reviews/`, mit geprüftem Commit.
- [x] Doku aktualisiert, soweit ein öffentlicher Vertrag oder seine Bedienung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [x] Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan vor Code

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Belegverzeichnis | Neu | Kleine netzlose Auswertung, synthetische Gegenprobe und Bericht |
| Belegindex | Update | Verweis auf Bericht und ursprünglichen Lauf nach MR-001 |
| Veröffentlichter Primärbeleg aus Slice-049 | Lesen | A-Laufstatistik, Rohmarken, Verifikation und Betreiberentscheid |

**Messgrundlage.** Eingabe ist das vollständig veröffentlichte, unveränderliche Slice-049-Archiv oder ein
veröffentlichter A-Auszug daraus. Das Manifest des Auszugs nennt den Ursprungsbeleg und Mess-Commit, die zehn
A-Läufe sowie die Dateien für Rohmarken, Bericht, Verifikation und Betreiberentscheid mit ihren SHA-256-Werten.
Vor der Auswertung werden Identität und Prüfsummen geprüft. Ausgaben aus einem aktiven Lauf sind keine Eingabe.
Übernimm aus dem Primärbeleg Aufträge, Artefakte und Vorratseinstellungen sowie die tatsächlich gelaufenen JDK-,
PostgreSQL-, Gradle- und Container-Pins. Messumgebung und Fremdlast-Bewertung folgen dem unabhängigen Bericht.
Profil
und Laufkennung grenzen die fünf A-Paare von B und der Vorprobe ab. Die Offline-Auswertung nutzt Bash und
POSIX awk aus dem vorhandenen Inventar. Vor Differenzen Epochenzeitstempel in Sekunden und Nanosekunden
zerlegen oder exakt auf ganzzahlige relative Zeit umstellen. Die vollen 19-stelligen Epochenwerte überschreiten
die exakte Ganzzahlauflösung gewöhnlicher awk-Zahlen.

**Zeitrechnung.** `Laufmessung` bildet die Wandzeit vom kleinsten `angefordert` bis zum letzten erfolgreichen
Schreib-Commit des Laufs. Alle Replikate erhalten dieses gemeinsame Fenster. Je Replikat belegt Vorlauf die
Zeit bis zu seiner ersten Anforderung. Die Mitte beginnt mit dieser Anforderung und endet am letzten
erfolgreichen Schreib-Commit dieses Replikats. Der Nachlauf reicht von dort bis zum Ende des gemeinsamen
Fensters. Alle Intervalle sind halboffen. Alle Klassen von Verbindungsintervallen werden ausschließlich
innerhalb der Mitte gebildet. Liegt `geschlossen` des letzten Schreib-Commits hinter dessen `commit_ende`,
fällt die Zeit ab `commit_ende` ausschließlich in den Nachlauf, soweit sie noch im gemeinsamen Fenster liegt.

Erfolgreiche Schreibtransaktionen ab `erhalten` bis `commit_ende` aufteilen in Aufruf-Warteintervalle
am Rechtezähler und Kettenkopf, JDBC-Commit (`commit_beginn` bis `commit_ende`) und übrige Schreibzeit.
Davon disjunkt die Verbindungsbeschaffung (`angefordert` bis `erhalten`), Rückgabe, Lease-Übernahmen
(`UEBERNAHME`), sonstige erfolgreiche Transaktionen und abgebrochene Transaktionen ausweisen, sowie Zeit
ohne beobachteten Verbindungsaufruf. Ist die Zuordnung innerhalb eines Replikats mehrdeutig, Überlappung als
eigene Zeit ausweisen und den Rest aus der Intervallvereinigung bilden. Der Katalogpfad wird aus seinen
vorhandenen Marken separat berichtet. Er kann dieselbe Zeit belegen und geht daher nicht erneut in die Summe ein.

**Vergleich und Grenze.** Je A-Paar Wandzeit und Replikatverteilung nebeneinanderstellen.
Für die Zeitklassen Replikatzeit und Replikatzeit pro bestätigtem Schreib-Commit angeben, je Konfiguration
Median und Spannweite und für die Paare die Richtung ihrer Differenz. Nur eine in sämtlichen gültigen
Paaren gleichgerichtete Differenz als wiederkehrendes Signal beschreiben. Die Summe von Replikatzeiten
ist Kapazitätszeit, die sich über Replikate überlappt. Sie ist weder die Wandzeit noch der kritische Pfad.
Die gemessenen SQL-Aufrufintervalle enthalten Umläufe zum Server. JDBC-Commit misst keine isolierte
WAL-Synchronisation. `angefordert` bis `erhalten` erfasst die Verbindungsbeschaffung am Aufrufer. Darin
können Pool-Wartezeit, Validierung und JDBC-Aufwand liegen. Die Marker trennen diese Anteile nicht. Der Rest
außerhalb der beobachteten Aufrufe unterscheidet CPU, Scheduling, Polling oder unmarkierte Arbeit nicht. Ein
stabiler
Anteil grenzt die weitere Untersuchung ein. Kausalität und erreichbarer Speedup bleiben offen. Fehlt ein
stabiler Anteil, schließt ein begründetes negatives Ergebnis die Diagnose ab.

**Falsifizierer.** Reproduziere zuerst alle A-Laufzeiten aus dem Primärbeleg und prüfe dessen bestätigte
Ergebnisgleichheit, 10.000 Schreib-Commits je Lauf, keinen Restbestand oder doppelte wirksame Änderung und
`SHARED` mit Δ0. Ein falsch zugeordnetes zusätzliches Paar oder ein fehlender Verbindungsmarker muss die
Auswertung für den Lauf abweisen. Eine synthetische Probe mit überlappenden Intervallen und
Zeitstempeln jenseits der exakten awk-Ganzzahlauflösung muss Überlappung einmal zählen und die erwarteten
Nanosekunden liefern. Liegt der letzte Schreib-Commit eines Replikats vor seinem `geschlossen` und dem
letzten Commit des Laufs, weist die Probe diese Zeit ausschließlich im Nachlauf aus. Jede disjunkte
Replikatzerlegung muss das ursprüngliche Fenster auf die Nanosekunde schließen. Die unabhängige Verifikation
rechnet A-Paar 1 aus den Rohmarken nach, prüft die übrigen Paar-Orakel und führt die Gegenprobe auf festem Stand
aus.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice-049 liegt in `done/`. Sein unabhängiger A-Nachweis, der
Betreiberentscheid und die vollständigen Rohdaten der zehn A-Läufe liegen als Primärbeleg nach §3 vor.

**Rückführungen:**

- `in-progress` → `next`: Die Diagnose erfordert eine neue Messreihe, Profilierung oder Instrumentierung.
  Diese Arbeit erhält einen eigenen Zuschnitt mit vorher festgelegtem Vergleich und Messbeeinflussung.
- `in-progress` → `open`: Eine unverzichtbare Eingabe oder ihre Zuordnung zum Primärbericht fehlt.
  Der Rückführungshinweis nennt Quelle und fehlenden Beleg.

## 5. Closure-Trigger

Der reproduzierbare Bericht mit bestandenen Gegenproben liegt im Belegverzeichnis und der unabhängige
Review sowie die Verifikation nennen den geprüften Stand. Die grüne DoD und der Lerneintrag stehen in §7.

## 6. Risiken und offene Punkte

- Verbindungsintervalle und Katalogmessung überlappen. §3 legt die prüfbare Interpretation fest.
  **Ausgang:** eingetreten. Die Katalogzeit bleibt in ihrer eigenen Auswertung außerhalb der disjunkten Summe.
- Die Restzeit lässt sich mit vorhandenen Markern fachlich nicht weiter zuordnen oder die Paar-Differenzen
  wechseln die Richtung. Der Bericht trägt die begrenzte Aussage.
  **Ausgang:** weiter offen für einzelne SQL- und Serveranteile. Die vorhandenen Kategorien begrenzen die Aussage.

## 7. Closure-Notiz

- **Was hat funktioniert.** Alle zehn A-Laufzeiten und 15 Replikatfenster stimmen bis auf die Nanosekunde.
  Die Falsifizierer halten Überlappung, Nachlauf, Markerpflicht, Laufbezug und den Primärbeleg.
  [Messbericht](../../adr/belege/0023/messbericht-slice-274.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-274-verifikation.md).
- **Was ging anders als geplant.** Die vorhandenen Marker trennen die übrige Schreibzeit und die
  sonstigen Transaktionen. Einzelne SQL-Aufrufe und Wartearten bleiben in diesen Klassen offen.
- **Steering-Loop-Eintrag.** Bei der Zerlegung konkurrierender Zeitfenster die lokale Endgrenze und
  die Überlappungen separat halten. Ein Fenster mit Rückgabe nach dem letzten Commit ist der feste Gegenfall.
- **Beobachtungs-Register.** `BEO-ALL/aussage-ueber-den-messumfang-hinaus`.
- **Folge-Slices.** `slice-275` ergänzt Lauf- und Sperrmarken an den produktiven Aufrufen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`). Die
Offline-Auswertung übernimmt den bestehenden Belegpfad sowie seine Werkzeug- und Sensor-Konventionen.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/aussage-ueber-den-messumfang-hinaus`,
`BEO-ALL/messung-unter-fremdlast` und `BEO-ALL/beleg-und-gelaufener-stand-getrennt` binden §3.
Die Auswertung wird nach der Messung auf festem Stand nachprüfbar.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
