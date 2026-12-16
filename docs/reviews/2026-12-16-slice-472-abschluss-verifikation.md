# Verifikation zu Slice 472 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-472`, veröffentlichte Anspruchsbasis `bb0563d7afb3a2fe25b77ffe5707f6e76f760fd5`,
technischer Prüfstand `f6975797653a352e49e5696d78337890e2445a44`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Slice 472 §1–3 und §5–7, Welle 011 §3 und §5.
  `SPEC-007`, `SPEC-043`, `SPEC-164`, `SPEC-166`, `SPEC-174`, `SPEC-213`,
  `SPEC-542` Anm. 10 Nr. 6 und 7 und `SPEC-545` Anm. 12.
- Neuberechnung und sichere Ressourcengrenzen.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
- Stempel, Abdeckung, Kennungen und Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Eingabebytes.** Der reguläre Evaluator erhält das vorbereitete Pfadbild mit dem
  Standardbudget. Das Quellobjekt hat keine Attributwerte. Bei vier und 1.048.576
  Eingabebytes erhält der Fachwert dieselbe erwartete Form. 1.048.577 meldet
  `EVALUATION_BUDGET_EXCEEDED` mit dem Grenznamen `maxInputBytes`.
- **Default-Lease.** Die Fixture bindet den echten Runner ohne Lease- und Versuchsparameter.
  Der erste Claim läuft exakt 300 Sekunden nach seiner Übernahme ab. Der zweite Runner erhält
  unmittelbar davor keinen Claim und übernimmt denselben Auftrag punktgenau am Termin mit
  erhöhter Lease-Version. Er schließt ihn ab. Der alte Worker verwirft seinen Ausgang.
- **Versuche und Backoff.** Die gezählten Versuche 1 bis 7 halten `PENDING`, einen
  abgelaufenen Claim und den erwarteten Folgetermin. Der Lauf prüft jeweils den ausbleibenden
  Claim unmittelbar davor und verarbeitet zum Termin erneut. Der achte Versuch endet in
  `QUARANTINED`; ein weiterer fälliger Aufruf verarbeitet den Job nicht. Das separate
  Backoff-Orakel prüft Basis, Verdopplung, Jitter-Band und Deckel. Feste Jitterwerte
  bestätigen zusätzlich 1.800 ms für den ersten Backoff und den Deckel von 300 Sekunden.
- **Lease-CAS.** Der Testport erfasst Lease-Version und Zielzustand beim abgewiesenen Claim,
  Abschluss und Rückstellen nach Fehler. Beim abgewiesenen Abschluss sind die vorgemerkte
  Objektversion und zusätzliche Outbox-Zeile am Port sichtbar. Nach dem verworfenen Ausgang
  stimmen Jobstand, Objektbestand, Historie, Outbox und Berechnungsstand mit den jeweiligen
  Ausgangswerten überein. Der Auditbestand bleibt gleich. Der produktive Auditaufruf folgt
  dem erfolgreichen Abschluss.
- **Unit-Läufe, Sensoren und Matrix.** Beide JDKs führen die vorgesehenen Fälle regulär aus.
  Sensorindex und Beschreibung nennen Eingabebytegrenze, Lease und Backoff. Die Matrix
  verankert die beiden Festlegungen mit bestandenen Unit-Fällen und null Formbefunden.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **Slice-E2E.** Der Nettodiff umfasst Engine-Unit-Quellen sowie Planungs-, Sensor-, Matrix-
  und Stempeldateien. Keiner dieser Pfade gehört zur geschlossenen Auslöserliste in
  `SPEC-542` Anm. 10 Nr. 7. Die Closure hält diesen Diffabgleich in §7 fest.
- **Berichte und Closure.** Reviewer und Verifier prüfen getrennt. §7 verankert beide
  Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge. Die drei Paarungen prüft
  die Wellen-Closure.

Die Byteprobe verwendet ein vorbereitetes Pfadbild. Vorgelagerte Byteermittlung, physische
PostgreSQL-Gleichzeitigkeit, der eigene Quarantänegrund und Zielantworten mit `Retry-After`
gehören zu ihren eigenen Nachweisen. Die vier Review-Befunde sind im technischen Stand
abgearbeitet. Der Plan unterscheidet den unveränderten Auditbestand von zurückgenommenen
Wirkungen und ordnet den CAS-Testport seinem tatsächlichen Test zu.

## Messung und Laufbelege

- Der reguläre Lauf `make coverage-check spec-abdeckung` auf
  `6cdb958751315c4c42a14cb4e7fc856fb7a5713d` endete um 15:22:58 MEZ mit Exit 0.
  Die archivierten JUnit-Suiten belegen je JDK fünf Budget- und 30 Neuberechnungsfälle
  ohne Fehler, Fehlschläge oder Auslassungen.
- Auf dem offiziellen Quellstand laufen die Unit-Einheiten von `blf-engine`, `blf-policy`,
  `blf-testing` und `referenzanwendung` auf beiden JDKs tatsächlich und melden jeweils
  `PASS`. Der Kandidat enthält die acht Unit-Stempel und vier zugehörige Messdateien.
  Die vier Messdateien führen die Eingabekennung ihrer JDK-21-Stempel. Die Testquellen sind bytegleich.
- Das Coverage-Gate bestätigt 3.028/3.191 gedeckte Unit-Zeilen und 2.082/2.540 Zweige
  für `blf-engine` bei 90 % Untergrenze.
- Die offiziellen Vorher-/Nachher-Dateien sind bytegleich mit den Git-Matrixständen auf
  `bb0563d7a` und `f69757976`. Ein unabhängiger Zeilenvergleich des Blocks *Ohne Nachweis*
  bestätigt 500 vor und 498 nach dem Lauf. Genau `SPEC-174` und `SPEC-213` sind
  abgegangen. Es gibt keine Zugänge. Die offizielle Fallliste führt einen Fall für
  `SPEC-174` und vier Fälle für `SPEC-213`, jeweils `Unit` und `PASS`. Die Matrix nennt
  2.359 gekennzeichnete Fälle und null Formbefunde.
- Das Vollgate lief am 16. Dezember von 15:23:51 bis 15:28:12 MEZ auf dem sauberen Stand
  `f69757976` und endete mit Exit 0. Das Doku-Gate prüfte 2.807 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `40d90bf059424830541ae88691ee5a45c65b9395f5a1fd88eee8b37c89fcc452`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Die drei Integrationsstempel und die zwei
  DDL-Stempel sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `f69757976`. Der Diff ergänzt vier Unit-Varianten mit
abweichenden erwarteten Werten. Testdaten, Fixtures und reguläre Fälle entsprechen dem
technischen Stand. `make test` endete um 15:30:11 MEZ mit dem erwarteten Exit 2.
Die archivierten XML-Suiten belegen je JDK genau vier gezielte
`org.opentest4j.AssertionFailedError` und dieselben 35 regulären Fälle der beiden Suiten als
bestanden. Beide JDKs melden dort null Laufzeitfehler und null Auslassungen.

- **Diagnose der Eingabebytegrenze.** Beim regulären Überschreitungsfall erwartet die Probe
  `maxValueBytes`. Der Evaluator meldet `maxInputBytes`. Beide XML-Stacks zeigen den
  Probenaufruf in Zeile 55 von `RelationEvaluationBudgetTest`.
- **Erste Lease.** Die Probe erwartet 10:04:59 UTC. Der Claim hält das reguläre Ende um
  10:05:00 UTC. Das Orakel steht in Zeile 332 von `RecalculationTest`.
- **Versuchsende.** Der Vergleich in Zeile 451 von `RecalculationTest` erwartet neun und liest
  acht gezählte Versuche.
- **Abschluss-CAS.** Der Vergleich in Zeile 571 von `RecalculationTest` erwartet beim
  Abschluss Version 2 und liest Version 1. Die protokollierten Versionen der ebenfalls
  abgewiesenen Übernahme und Rückstellung stimmen überein.

## Verdikt

**Verdikt.** Die technische DoD und beide Unit-Zuordnungen sind bestätigt.
Der unabhängige Code-Review prüfte denselben technischen Stand. Die Closure verankert die beiden
Berichte, den Lerneintrag, die Risikoausgänge, den Pfadabgleich und das Vollgate auf dem Liefercommit.
Die Pflichtlaufbindung folgt
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
