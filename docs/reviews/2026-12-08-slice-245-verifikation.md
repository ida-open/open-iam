# Verifikationsbericht · slice-245 — 2026-12-08

**Review-Art:** Verifikation von DoD und Spec mit Plan-vs.-Artefakt-Abgleich.

**Gegenstand:** `slice-245` auf `504f8be84692552b468ffa4591fd448538f25f6c`.
Results-Übernahme auf `37f2c43e6f45971213157af53d15ea671166b5fe`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-245` §§1–7 und `wave-002-ports` §3. Carveout-Audit nach
  `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Carveout-Audit-Slice.
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung). Anker für die Restbedingungen sind
  SPEC-357 Nr. 2 a), SPEC-440 Nr. 6, SPEC-443, SPEC-446 Nr. 2 und 3 g), SPEC-123 sowie SPEC-462 Nr. 2 c).
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) sowie
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) für die Gate-Bindung.

## Ausgeführte Sensoren und ausgewertete Belege

- `make gates` endete auf `54c80466` mit Exit 0 nach 58 Sekunden. Der Marker `gates-passed.head`
  nennt exakt diese Revision. 42 von 44 Stempeln wurden übernommen. Die Stichproben waren
  `test-blf-api-jdk21` und `test-blf-persistence-postgresql-jdk21`. Die Vertragsberichte nennen
  556 PASS-Fälle und 0 FAIL. `stempel-check` bestätigt die Stempel.
- Auf `504f8be8` bestand `make docs-check` mit 1.916 Dateien und 0 Befunden. Der Diff seit
  `54c80466` beschränkt sich auf §2 und §3 des Folgeplans `slice-249` zum installationsweiten Claim.
  Die drei Durchstiche der Welle gehören zum Wellenlauf.

- Der eigenständige Bestandsabgleich erfasste drei aktive und fünf aufgelöste Carveouts. Die drei aktiven
  Einzeldokumente, die Registerzeilen und die Audit-Tabelle stimmen in Bestand und Datum überein.
- Der Startstand von M2 liegt mit `slice-147` auf `main` bei `11b9f643`. Die 77 übrigen Einträge
  der Welle liegen in `done/`. Der Audit hält diesen Stand und den Audit-Ausgangspunkt fest.

- Eine unabhängige Kopie des Prüfstands belegte die Paarung: Die flache Ergebnisnotiz ohne
  Roadmap-Eintrag meldete `wave-unregistered` (Make-Exit 2). Mit Ergebniszeile bestand
  `make docs-check` mit Exit 0, während der zugehörige Wellenplan am offenen Ort lag.
  Im tatsächlichen Inhalts-Commit `37f2c43e` stehen Audit-Block und zugehörige Roadmap-Zeile zusammen.
  Der Block stimmt nach Relativierung des verlinkten ADR-Pfads bytegenau mit dem geprüften Auditbeleg
  überein. Beide Lifecycle-Dateien befinden sich auf dieser Revision an ihrem offenen Ort.

## Abgleich der Audit-DoD

| Lieferpunkt | Beleg |
|---|---|
| Aktives Register, Prüfdatum | CO-002, CO-004 und CO-008 stehen jeweils mit Prüftermin 2026-12-08 im Index und in den Einzelnachweisen. |
| Vollständig aufgelöste Ausnahmen | Jeder aktive Carveout hat mindestens einen offenen Trigger. Alle fünf bereits aufgelösten Carveouts sind in `done/` registriert. |
| Weitergeltung älterer Ausnahmen | Die Anlage in `wave-010-durchstich` und die bestätigte Weitergeltung in `wave-001-geruest-und-gates` sind geschichtlich belegt. Der dritte Audit einschließlich der Anlagewelle bestätigt die Weitergeltung ausdrücklich und nennt die erreichbaren Restbedingungen. |
| Audit-Block und Übergabe | Der geprüfte Block enthält M2-Stand, Audit-Ausgangspunkt, Datum, Ausgänge und Träger. Der Inhalts-Commit der Wellen-Closure übernimmt ihn in die flache Results-Datei und registriert diese in der Roadmap, bevor der reine Move der Welle folgt. |
| Lerneintrag und Register | §7 trennt vorhandene Deklaration von belegter Laufzeitwirkung. Das Register enthält den Befund zum Ledger-Start von `slice-053`, die drei Risiken behalten einen benannten Ausgang. |

## Plausibilität der Restbedingungen

- CO-002 §3 verlangt die getrennte Belegung der Referenz, Arbeitsidentität und des Ortes bei der Übernahme.
  `slice-249` trägt die Belegung einschließlich Basiskomposition und den Claim in der Installation nach
  SPEC-446 Nr. 3 a) ohne Mandantenkennung. `slice-250` trägt die wirksame
  Bindung des Zielpfads und des Tokenabrufs an die Gegenstelle. Die beiden Teilauflösungen aus `slice-048`
  und `slice-058` sind mit ihren vorhandenen Nachweisen benannt.
- CO-004 Teil 1 verlangt den Ledger mit den aufrufenden Prozess- und Objektpfaden. Der Signaturstand enthält
  `CommandStore` und `RecordViolation`. Die Ledger-Deklaration folgt im W003-Slice. Der Scope von
  Persistenzverletzung und Schemaressourcen steht bei `slice-053`. `slice-055` belegt Audit-Teil 4.
  Die Korrektur des Trägers trennt den bereits belegten Schlüssel in derselben oder einer früheren Transaktion
  vom erlaubten Konflikt konkurrierender Neuanlagen. Der Mandantenfilter im Writer zeigt die produktive
  offene Grenze von 4b. W003 trägt kanonisches Schreiben
  und Lesen, W004 die nachgelagerte Prüfung mit `AuditVerifier`.
- CO-008 unterscheidet in R-23 die bereits angenommene Entscheidung und den ausstehenden
  Spezifikationsnachzug. `slice-057` ist anschließend der Laufzeitträger. R-30 ordnet den
  Auftragsnachweis am Double und den ausstehenden Aufruf der echten Keycloak-Instanz getrennt zu.
  Die W006-Roadmap führt beide Ausgänge, `PRIVILEGE_EXCEEDED` außerhalb und `MAPPING_VIOLATION`
  innerhalb der Positivliste. Die Einzelträger und Auslöser von R-31b, R-36, R-37, R-38, R-39, R-40
  und R-44 sind in den offenen Slices und den Zeilen W003 bis W006 auflösbar.

## Befunde und Übergabe

**Verdikt:** Die Audit-Ausgänge, die verbleibenden Träger und der Belegblock sind fachlich bestätigt.
Der präzisierte Konflikt- und Startpfad aus der Nacharbeit erfüllt den Lieferumfang. Die Results-Übernahme
samt Roadmap-Eintrag ist auf `37f2c43e` vor beiden Moves belegt. Es gibt keinen blockierenden Befund.

Der Planner kann den separaten Lifecycle-Move von `slice-245` vollziehen. Der Wellen-Move folgt
nach den weiteren Wellen-Abnahmekriterien.
