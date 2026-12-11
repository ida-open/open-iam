# Verifikation: slice-387 — 2026-12-11

**Gegenstand:** slice-387 (wave-012-teststufen), Zweig `slice-387`, HEAD `2d984ce30`, Basis `f23d4a069` auf `main`.
**Prüfgrundlage:** DoD des Plans, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b), Nr. 2
und §Übergang, `SPEC-542` Anm. 10 Nr. 5, Nr. 9 und Nr. 10,
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), F-1 und F-2 aus
[`2026-12-11-slice-387-review.md`](2026-12-11-slice-387-review.md).
**Umfang (Festlegung):** die Vertragsfälle der zehn Ports; die Systemfälle trägt slice-397.
**Rolle:** Verifier · **Modell:** claude-opus-5-5.

Die Durchstiche fährt die Verifikation nicht und verlangt keinen Beleg
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); sie laufen an der Closure.

## Selbst gefahrene Sensoren

- `make gates` (MemoryMax 12G) auf `2d984ce30`: Exit 0. `stempel-probe` 311 Fälle, `integration-probe` 214 Fälle, je
  0 abweichend; `contract-test` 556 PASS; `stempel-check`: „Selbstprobe und Stempel gueltig“, keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel genannt (§Übergang von
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)).
- `make integration-test` (MemoryMax 8G): Exit 0; `integration-blf-persistence-postgresql-jdk21` übernommen `PASS`,
  Stichprobe `ddl-blf-persistence-postgresql` `PASS`, 4 Einheiten.
- `make docs-check` mit diesem Bericht: 0 Befunde. Arbeitsbaum nach allen Läufen bis auf diesen Bericht unverändert.

## Entscheidung „Teilweise umgestellte Adapter“

- **`stempel.sh check` — richtig.** `adapter_zeile` liest beide Zeilen getrennt (Anker am Zeilenanfang, „Umgestellte“
  trifft „Teilweise umgestellte“ nicht). Rot sind: Projekt mit Quellsatz in keiner Zeile, in beiden, Name einer der
  beiden Zeilen ohne Quellsatz, fehlende Zeile bei vorhandenem Quellsatz; grün ist ein Projekt allein unter
  „Teilweise“. Je Fall eine Probe in `integration-probe.sh`, alle grün im Gate-Lauf; die Mutation „liest nur
  Umgestellte Adapter“ macht laut §3 sieben Proben rot. Auf dem echten Stand steht `blf-archive-postgresql` unter
  „Umgestellte“, `blf-persistence-postgresql` allein unter „Teilweise“, und `stempel-check` ist grün.
- **Texte unter `.claude/` — richtig.** `planner.md`, `verifier.md` und `commands/implement-slice.md` beschränken die
  Ausnahme ausdrücklich auf „Umgestellte Adapter“; ein Projekt unter „Teilweise“ zählt nicht.
  `SPEC-542` Anm. 10 Nr. 9 sagt dasselbe („die Ausnahme von den Durchstich-Targets unten gilt für ihn nicht“).
- **Gegen [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) §Übergang:** kein Widerspruch. Die Zeile
  präzisiert; für den Adapter gilt „Jeder andere Slice mit Code“ samt Nr. 4 a) für die schon vorhandene Einheit, also
  strenger, nicht weiter.

## Review-Befunde

- **F-1 behoben** (`1e90288ae`): Persistenz unter „Teilweise umgestellte Adapter“, kein Eintrag unter „Umgestellte
  Adapter“; ein Diff in der Persistenz fährt die Durchstiche weiter. slice-397 verschiebt sie und trägt das in der DoD.
- **F-2 behoben:** §1 („Die JDBC-Klassen der zehn Ports aus §3 trägt ab hier die Integrationseinheit“) und die zweite
  DoD-Zeile („JDBC-Klassen der zehn Ports aus §3“) nennen nur die zehn Ports; `record-store`, `unit-of-work` und
  `policy-data-source` bleiben bei slice-397, dort in §1 ausdrücklich.
- F-3 ist mitbehoben; F-4 trägt slice-397.

## DoD

- **Vertragsfälle — erfüllt.** `src/integration/ports` nennt die zehn Ports; der Vergleich mit dem Fake-Lauf läuft in
  der Einheit (gültiger Stempel, `PASS`); im Quellsatz `durchstich` bleibt von den zehn allein `recalculation-store`
  auf dem additiven Referenzschema, laut §1 und „Benannt statt gebaut“ bei slice-397; §3 nennt je Fall Quelle und Ziel.
- **Teilweise umgestellt — erfüllt bis auf §7.** Stempel gültig, Zeile und Historie da, `stempel-check` hält beide
  Zeilen. Die Nennung der JDBC-Klassen in §7 ist Sache der Closure.
- **`make gates` grün — erfüllt**, siehe oben; Durchstiche und Aggregat an der Closure.
- **Review — erfüllt**, der Report liegt vor.
- **Übrige Closure-Pflichten — offen**, Sache der Closure.

Abgleich mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“: Keine DoD-Zeile sagt Systemfälle, Migrations-DDL, die
drei übrigen Ports oder einen Eintrag unter „Umgestellte Adapter“ zu. Kein Befund.

## Befunde

Keine blockierenden.

- **LOW** — `wave-012-teststufen` §5: „Ab der Closure von `slice-387` trägt die Integrationseinheit die JDBC-Klassen
  der Persistenz, die [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und Nr. 8 ausnimmt“
  ist nicht auf die zehn Ports beschränkt, anders als §1 und §2 des Plans.
- **LOW** — Plan §3 „Bau“: „`spec/specification.md`: Zeile „Umgestellte Adapter“ und Historie“ ist ein Rest vor F-1.

## Verdikt

**Bestätigt.** Kein DoD-Punkt ohne Beleg, kein Widerspruch zu
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md), `SPEC-542` Anm. 10 oder dem Lastenheft, F-1 und F-2
behoben, `make gates` grün.

**An die Closure:** die drei Durchstich-Targets und `make integration-test` auf dem Stand, der nach `main` geht, Exit 0
mit Commit und Dauer in §7; danach `make stempel-check` ohne genannte Integrations- oder Generator-Einheit. §7 nennt
die JDBC-Klassen der zehn Ports mit der Integrationseinheit als Träger (DoD Zeile 2), die Finding-Klassen des Reviews
und je Risiko aus §6 einen Ausgang (offen ist „Ein Fall flackert unter der Last“).
