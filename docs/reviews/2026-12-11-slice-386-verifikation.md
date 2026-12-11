# Verifikation: slice-386 — 2026-12-11

**Gegenstand:** slice-386 (wave-012-teststufen), Zweig `slice-386`, HEAD `4d352bd20`, Basis `787d29d97` auf `main`.
**Prüfgrundlage:** DoD des Plans, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 8 und
§Übergang, `SPEC-542` Anm. 10 Nr. 8 bis 10,
[LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), Befund F-1 aus
[`2026-12-11-slice-386-review.md`](2026-12-11-slice-386-review.md).
**Umfang (Festlegung):** Grundschema und Referenzschema; die Migrations-DDL sind nicht Gegenstand.
**Rolle:** Verifier · **Modell:** claude-opus-5-5.

Die Durchstiche fährt die Verifikation nicht und verlangt keinen Beleg
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); sie laufen an der Closure.

## Selbst gefahrene Sensoren

- `make gates` (MemoryMax 12G) auf `4d352bd20`: Exit 0. `stempel-probe` 311 Fälle, `integration-probe` 207 Fälle, je
  0 abweichend; `contract-test` 556 PASS; Stempel von `test-blf-persistence-postgresql-jdk21`/`-jdk25` passen zum
  Eingang samt `DdlFixtureTest` nach F-1 und werden übernommen.
- `make stempel-check`: gültig; nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel (§Übergang von
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)).
- `make integration-test` (MemoryMax 8G): Exit 0; `ddl-blf-persistence-postgresql` übernommen `PASS` vor den
  Integrationseinheiten, Stichprobe `integration-blf-archive-postgresql-jdk21` `PASS`.
- `make docs-check` mit diesem Bericht: 0 Befunde. Arbeitsbaum nach allen Läufen bis auf diesen Bericht unverändert.

## Review-Befund F-1

**Behoben** (`b72e517a8`): `DdlFixtureTest` hält die Menge der Verzeichnisse mit `schema.yaml` unter `ddl/` gegen die
Schlüssel von `ableitungen`, in beide Richtungen; das KDoc sagt das. Die Mutation „Paar `fremd/` ohne Eintrag“ wird
laut Plan rot. `SPEC-542` Anm. 10 Nr. 8 a) trägt den Satz „ein Paar ohne Ableitung ist rot“; F-2 und F-3 sind mit
der Historie-Zeile und dem Satz zu den Modulkopien ebenfalls aufgenommen.

## DoD

- **Fixture und Ableitung — erfüllt.** Zwei Paare unter `src/integration/fixtures/ddl/` (`grundschema`,
  `referenzschema` samt Modulkopien); `DdlFixtureTest` leitet aus dem Snapshot mit `PostgresSchema.derive` ab,
  byte-gleich mit Gegenprobe; Abhängigkeiten nur `blf-api` und `blf-model` des Adapters, kein Core, kein Docker.
  Rotwerden bei Byte und Feld durch die Mutationen im Plan belegt.
- **Generator-Einheit — erfüllt.** `ddl-blf-persistence-postgresql` gestempelt und gültig, fährt im Aggregat vor den
  Integrationseinheiten; Eingänge je Paar, Compose-Datei mit Digest, Skripte, Hash-Funktion; Proben von Abweichung
  (Exit 1 je Paar) und Übernahme in `make stempel-probe` grün.
- **Schreibtarget — erfüllt.** `make integration-ddl-schreiben-blf-persistence-postgresql` außerhalb von `make gates`;
  Zeilen in `harness/README.md` §Sensors und `harness/sensors/integration-test.md` nachgezogen.
- **`make gates` grün — erfüllt**, siehe oben; Durchstiche und Aggregat an der Closure.
- **Review — erfüllt**, der Report liegt vor.
- **Übrige Closure-Pflichten — offen**, Sache der Closure.

Abgleich mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“: Keine DoD-Zeile sagt Fälle der Integration, einen
Generator in `make gates`, einen Pin-Wechsel oder einen Lauf gegen den Core zu. Kein Befund.

Gegen [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 8 und `SPEC-542` Anm. 10: Die Gegenprobe der
Generator-Einheit verlangt jetzt Ungleichheit statt Exit 1 (Nr. 10); Nr. 8 b) der ADR („abweichend ist Exit 1“)
betrifft den Vergleich und gilt unverändert, die Probe „Abweichung im zweiten Paar: Exit 1“ hält ihn. Kein Widerspruch.

## Befunde

Keine blockierenden.

## Verdikt

**Bestätigt.** Kein DoD-Punkt ohne Beleg, kein Widerspruch zu
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 8, `SPEC-542` Anm. 10 oder dem Lastenheft, F-1
behoben, `make gates` grün.

**An die Closure:** die drei Durchstich-Targets und `make integration-test` auf dem Stand, der nach `main` geht, Exit 0
mit Commit und Dauer in §7; danach `make stempel-check` ohne genannte Integrations- oder Generator-Einheit. In §7 die
Finding-Klassen des Reviews und je Risiko aus §6 ein Ausgang (Byte-Stabilität des Generators ist durch das zweimalige
Schreiben belegt).
