# Review-Report: slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus — 2026-12-08

**Review-Art:** Code gegen Slice-Plan, Architekturgrenzen, ADRs und Konventionen.

**Gegenstand:** Katalogteil von `slice-147`, Diff `7174bae1..1b8433fa`, geprüfter Stand
`1b8433fa93f576d84d66ac52a9653f1dd276311e`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad,
existiert im Ziel-Repo ggf. nicht) -->
**Modell:** GPT-6 · **Datum:** 2026-12-08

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

- `slice-147` §1 und §3, `SPEC-279` Nr. 1, `SPEC-299` Nr. 1 b), 2, 5 und 6, `SPEC-388` Nr. 1 f), `SPEC-304` Nr. 1,
  `SPEC-081`, `SPEC-121` Nr. 4 und `SPEC-513` Anm. 6.
- [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), `ARC-044` und `ARC-048`.
- [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) und
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) sowie `AGENTS.md`
  §§3 und 6.
- Vorherige Berichte zu `slice-191`, `slice-202`, `slice-215`, `slice-226` und `slice-227`.

---

## Findings

Die Spalten folgen dem Output-Schema des Reviewer-Skills (`v7.0.0` · `regelwerk/modul-10-review-harness.md`
§Ziel-Form: Reviewer-Skill).

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Fehlt der echte `Clock`-Eintrag im Berichtskatalog, scheitert die JUnit-Fixture-Gleichheit. Der Testabschluss stoppt den regulären Gate-Aufruf vor der Katalogprüfung und der vorgeschriebene Exit `2` mit `Clock` bleibt aus. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-299 Nr. 1 b), 2 und 5, Slice-Plan §3 | `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt` · `catalogs("driven", MemoryContracts.portEntries)` und `assertEquals(expectedFixtures + MemoryEngineContracts.expectedFixtures + expectedModuleFixtures, byPort)` | ja — die unten beschriebene Mutation und `make contract-test` im dafür vorgesehenen Arbeitsbaum | Katalogfehler endet vor dem zuständigen Gate |

Die konkrete Mutation für F-1 liegt in `ContractGateTest.kt` am Ausdruck
`catalogs("driven", MemoryContracts.portEntries)`.
`MemoryContracts.portEntries.filterNot { it.first == ClockContract.PORT_ID }` entfernt allein die Registrierung für
den echten Bericht. Die übrigen Runner und ihre Fachorakel bleiben erhalten. Die erwartete Fixture-Map enthält
weiterhin `clock` mit `CLK-CT-01`. Nach der statischen Befundkette beendet der fehlgeschlagene Test die
Make-Voraussetzung `test` und setzt `laufstatus` auf `1`. Ein direkter Aufruf des Gate-Lesers endet bei diesem
Status ebenfalls vor AWK. GNU Make und das Gate-Skript liefern dabei jeweils ihren eigenen Prozessstatus. Der
GNU-Make-Status allein belegt den fachlichen Exit `2` des Gate-Skripts nicht.

Eine Entfernung in `MemoryContracts.portEntries` kann außerdem schon in `ContractViolationTest` bei
`MemoryContracts.ports.getValue(it.portId)` scheitern. Im IAM lässt sich derselbe Befund durch Entfernen von
`GateCatalog("driven", IdentitySourceContract.PORT_ID, source())` aus `MemoryContracts.catalogs()` prüfen. Die
Fixture-Gleichheit scheitert auch bei doppelten echten Katalogen. Für Modulverträge existiert zusätzlich eine
Prüfung gegen `PolicyMemoryContracts.modules`, deren Map-Erzeugung doppelte Kennungen abweist. Die Proben in
`contract-test-probe.sh` verändern die bereits geschriebenen Ist-Berichte bei einem gestellten erfolgreichen
`laufstatus`. Sie decken den Leser und seine Diagnosen ab. Der Plan §3 verlangt zusätzlich einen Mutationsbeleg aus
der Runner-Registrierung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/ports/driven.tsv` und `module.tsv` · unabhängige Sollmengen | geprüft, ohne Befund. Die 26 BLF- und drei IAM-Driven-Ports stimmen mit SPEC-279 und SPEC-299 überein. Die sechs Modulverträge führen je `ISO-01` und bei `CalculatedValuePreview` zusätzlich `CVP-CT-01`. |
| Beide Testkit-Verzeichnisse · Rohbericht, Fachorakel und Map-Reduktion | Der Writer gewinnt den beobachteten Katalog aus den Listen der tatsächlichen Runner. Leere und doppelte Registrierungen bleiben bis zum Writer sichtbar. Fall- und Verletzungsorakel bestehen im Diff fort. Auswertung im regulären Testpfad siehe F-1. |
| `tools/repo/ports/katalogpruefung.awk` · ausgegebene Registrierungen | geprüft, ohne Befund im Format des Writers. Der Leser vergleicht Linie, Verzeichnis, Kennung, Fallbesitz, Eindeutigkeit und Pflichtfallmengen. Für IAM erlaubt die reine Kategorie-Mutation der `identity-source`-Registrierung von `driven` zu `driving` den Weg bis zum Leser, weil dieselben Fixtures laufen. |
| `tools/repo/contract-test-probe.sh` · `OWN-ADAPTER-05` und weitere Katalogfehler | Alle 29 Driven-Sollkennungen werden einzeln aus den gestellten Ist-Registern entfernt. Jede Probe hält den Exit des Skripts gegen die konkrete fehlende Kennung und den Portnamen. Die Mutation der wirklichen Registrierung bleibt gemäß F-1 offen. |
| `tools/repo/contract-test.sh`, `tools/repo/stempel.sh` und `repo.mk` · Herkunft und Stempel | geprüft, ohne weiteren Befund. Der Leser hält Laufstatus, Herkunft und Belegzuordnung vor dem Sollabgleich. Das Diff führt keinen zweiten Lauf, keinen Stempel-Writer und keinen zusätzlichen Maven-Pfad ein. |

Der Reviewer hat im festgeschriebenen Arbeitsbaum keine Tests ausgeführt. Die vom Implementer gemeldeten 72
bestandenen Leserproben sind dessen Laufbeleg. Der echte Testlauf desselben Stands ist getrennt beauftragt.
Maven-Verbraucher und die Signaturableitung liegen außerhalb dieses Code-Diffs.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Katalogfehler endet vor dem zuständigen Gate

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft das verlangte Ergebnis im regulären Aufruf.

**Übergabe:** F-1 an den Implementer. Die Verifikation der korrigierten Registrierung und ihres tatsächlichen
Exit-Codes erfolgt in einem eigenen Lauf.
