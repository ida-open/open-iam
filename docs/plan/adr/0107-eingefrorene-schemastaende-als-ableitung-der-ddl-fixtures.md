# ADR-0107: Eingefrorene Schemastände als Ableitung der DDL-Fixtures

**Status:** Accepted

**Datum:** 2026-12-12

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0102](0102-teststufen-unit-integration-e2e.md), allein in Nr. 8 a): für ein Paar oder
Migrationspaar, dessen neutrales Schema einen früheren Stand trägt, den der Adapter nicht mehr ableitet. Alles Übrige
von ADR-0102 gilt fort, darunter Nr. 8 a) für jedes andere Paar und Nr. 8 b) für jedes Paar.

**Bezug:**
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) — teilweise abgelöst, siehe `Supersedes`

**Schärft:** [`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 10 Nr. 8 a)).
Diese ADR ändert keine Spec-Datei; die Schärfung landet nach ihrer Annahme.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 8 a) hält das neutrale Schema neben einem DDL der Integration
so: Ein Unit-Test leitet es aus den Testtypen mit dem Adapter ab und vergleicht es byte-gleich mit dem eingecheckten.
Die Entscheidung kennt nur den heutigen Stand des Adapters. Ein Upgrade-Fall der Integration braucht aber auch den
Stand **vor** einer Änderung: eine Tabelle in einer früheren Form oder ein Schema ohne eine später hinzugekommene
Tabelle. Den leitet der heutige Adapter nicht ab; `deriveExtension` weist eine Modulressource mit Adaptertabelle ab.

Drei Paare der Persistenz `blf-persistence-postgresql` tragen einen solchen Stand:

- `auftrag-historisch`: die Tabelle `blf_recalculation_job` als Ausschnitt aus einer Kopie von
  `registry-text-v2.yaml` unter `ddl/auftrag-historisch/quelle/`; Quelle ist die Ressource des Durchstichs der
  Referenzanwendung, ein früher ausgelieferter Stand des Registry-Schemas.
- `auftrag-praezision` (Migrationspaar): Ausgang ist `auftrag-historisch` ohne die Spalten der Reste unter einer
  Mikrosekunde, Ziel `auftrag-historisch`.
- `berechnungsstand-vorher`: das abgeleitete Referenzschema ohne die Tabelle `blf_recalculation_stand`.

Gehalten sind sie heute so: `DurchstichAltformTest` hält die Kopie Byte für Byte gegen die Quelle, der Test der
DDL-Fixtures jedes Paar gegen seine Ableitung, die Generator-Einheit nach Nr. 8 b) jedes DDL. Nr. 8 a) deckt das
nicht: Der Gegenstand der Prüfung ist für das erste und zweite Paar eine Kopie, nicht die Ableitung des Adapters, und
für das zweite und dritte ein textuell verkürzter Stand.

Annahmen: Ein früherer Stand ändert sich nicht mehr; der heutige Stand derselben Tabelle ist über ein eigenes Paar mit
Ableitung des Adapters gehalten (`auftrag-aktuell`, `berechnungsstand`, `referenzschema`).

## Entscheidung

Wir wählen **C — eingefrorener Stand mit gekoppelter Quelle und benannten Schritten**:

1. **Ableitung eines früheren Stands:** Für ein Paar oder Migrationspaar, dessen neutrales Schema einen Stand trägt,
   den der Adapter nicht mehr ableitet, gilt als Ableitung nach ADR-0102 Nr. 8 a) eine der beiden Quellen:
   - a) eine **eingefrorene Kopie** bei den Fixtures des Paars, die ein Unit-Test in `make test` byte-gleich gegen
     ihre Quelle im Repo hält; die Ableitung liest allein die Kopie;
   - b) die **Ableitung des Adapters** nach Nr. 8 a).
2. **Benannte Schritte:** Auf die Quelle nach Nr. 1 dürfen allein diese Schritte wirken, je eine benannte Funktion der
   Ableitung: Ausschnitt einer Tabelle, Entfernen einer Tabelle, Entfernen benannter Spalten. Das Ergebnis vergleicht
   der Test der DDL-Fixtures byte-gleich mit dem eingecheckten neutralen Schema wie jedes andere Paar; ein Paar ohne
   Ableitung bleibt rot.
3. **Heutiger Stand daneben:** Jede Tabelle, deren früherer Stand nach Nr. 1 gehalten ist, hat ihren heutigen Stand in
   einem Paar mit Ableitung des Adapters.
4. **Generator unverändert:** ADR-0102 Nr. 8 b) gilt für diese Paare wie für jedes andere.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Fall bleibt im Durchstich als E2E | Keine neue Form; Nr. 8 a) bleibt wörtlich | Ein Fall der Stufe Integration bliebe falsch eingestuft und hielte den Adapter an der Komposition; die Umstellung der Persistenz wäre nicht vollständig |
| B — Adapter liefert frühere Stände als Ressource aus | Fällt unter die Ressourcen-Form von Nr. 8 a) | Testbestand ginge mit dem Hauptcode aus; jede künftige Änderung einer Tabelle zöge eine weitere ausgelieferte Altform nach sich |
| **C — eingefrorene Kopie mit Kopplung und benannten Schritten** | Hält jeden früheren Stand an einer Quelle im Repo und jeden heutigen am Adapter; kein Hauptcode; die Prüfungen bestehen schon | Für den früheren Stand prüft a) den Adapter nicht mehr; die Kopplung hängt an der Quelle im Durchstich |
| D — Ableitung mit Versionsstand im Adapter | Jeder Stand aus Code | Der Adapter trüge seine eigene Geschichte als Logik; Aufwand ohne Nutzer außerhalb der Tests |

## Konsequenzen

- Positiv: Die drei Paare sind durch eine Entscheidung gedeckt; ein Upgrade-Fall der Persistenz kann in der
  Integration liegen, ohne Komposition und ohne ausgelieferte Altform.
- Negativ: Für einen früheren Stand hält a) nicht den Code des Adapters. Tragbar, weil sich ein früherer Stand nicht
  mehr ändert und der heutige über sein eigenes Paar am Adapter hängt (Nr. 3).
- Negativ: Entfällt die Quelle im Durchstich, verliert die Kopie ihre Kopplung (Trigger unten).
- Folgepflicht: Nach Annahme nimmt `SPEC-542` Anm. 10 Nr. 8 a) die Form als dritte auf, mit Historienzeile.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| `DdlFixtureTest` (Persistenz) | Jedes Paar und Migrationspaar hat eine Ableitung und gleicht ihr Byte für Byte, darunter die drei Paare | `make test` |
| `DurchstichAltformTest` (Referenzanwendung) | Jede ganze Kopie, darunter `ddl/auftrag-historisch/quelle/registry-text-v2.yaml`, gleicht ihrer Quelle | `make test` |
| `DdlFixtureCoreTest` (Referenzanwendung) | Die Quelle von `berechnungsstand-vorher`, das Referenzschema, gleicht dem Core | `make test` |
| Generator-Einheit `ddl-blf-persistence-postgresql` | Jedes DDL gleicht der Erzeugung aus seinem neutralen Schema | `make integration-test` |
| Review | Ein Schritt auf einer Quelle nach Nr. 1 ist einer der drei aus Nr. 2 | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Quelle einer eingefrorenen Kopie entfällt, etwa die Ressource `registry-text-v2.yaml` des Durchstichs mit der
  vollständigen Umstellung — dann ist die Kopie selbst die Quelle, und ihre Kopplung ist neu zu entscheiden;
- ein Paar einen Schritt außer den drei aus Nr. 2 braucht;
- ein zweiter Adapter einen früheren Stand nach Nr. 1 hält;
- [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 8 abgelöst oder `Deprecated` wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-12 | Proposed | — |
| 2026-12-12 | Accepted durch den Menschen | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
