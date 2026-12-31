# Review-Report: slice-572 — Planergänzung §3 B — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Architekturentscheidungen und die in slice-304 und slice-562
ergänzten Wege. Unabhängige statische Prüfung in getrennten Wegwerfarchiven.

**Gegenstand:** Einzige geänderte Datei
`slice-572` im Verzeichnis `docs/plan/planning/in-progress/`.
Das Delta `slice-572-plan.patch` ergänzt §3 B und ersetzt die Matrixzeilen K3 und K4 (+20, −2).
SHA-256 des Deltas `3dee463153406bbe21d7666bdddf082da258bac8578161fa848484953ed6a640`.

- Gemeinsame Basis auf `main` ist `b49f5dfac05f5b1c9ceee053295b0602675ff3d7`. Bis zum Eingang
  änderte Teil A im Plan allein §3 A. Die weiteren Änderungen auf dem Zweig betreffen
  `ModuleWriteUnitOfWork.kt`, `ModuleWriteUnitOfWorkTest.kt`, `harness/README.md` und
  `harness/sensors/test.md`. Sie gehören nicht zum geprüften Delta.
- Der Eingangsplan hat den Git-Blob `343f12539dd8b5919d7ea8fde913d0de9fd2d2f3`.
  Der im Archiv angewandte Patch ergibt `e33272ee70c55d9b72fa6cf4df664737994eb7b4`.
  Beide Dateien stimmen byteweise mit den vorgelegten Fassungen überein.
- Verträge und Code auf `main` bei `c8ce827acc454c443c651e0718aaf5cb318e6c62`.
  Die Prüfhilfe `Abgleich.md` diente zum Auffinden der Wege. Maßgeblich sind die archivierten Quellen.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

- slice-572 §§1 bis 4, 6 und 8, Pläne von slice-771 und slice-562, Abgrenzung zu slice-510 und
  slice-522, offene Berührungen der Sicht in slice-534, slice-656 und slice-813.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). ARC-008, ARC-009, ARC-064, ARC-103.
- SPEC-025 (vier Operationen), SPEC-256 Nr. 1, SPEC-386 Nr. 6, SPEC-428 Nr. 7 und 8 a),
  SPEC-441 Nr. 2 i) und 4 g), SPEC-446 Nr. 1 und 2. Suchausdrücke u. a. `ModuleUseStore`,
  `Modulbindung`, `schreibfähige Transaktion`, `StandCauseStore`, `analyzeDependencies`,
  `findByAttribute`, `NOT_INITIALIZED`.
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1 bis 3 und 6,
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md). Für die unveränderten
  Prüfstufen und Nachweise [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- Vorbefunde aus den Planreviews von slice-572 vom 25. und 30. Dezember und den Reviews von
  slice-304, slice-562, slice-771 und slice-772. AGENTS.md §§3 bis 6, `harness/README.md`,
  `.claude/agents/reviewer.md` und `.claude/commands/implement-slice.md` §Läufe und Speicher.

---

## Findings

Keine Findings am geprüften Delta.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/in-progress/` | geprüft, ohne Befund. K3 trägt die Bindung beider Kompositionen, K4 den Ausschluss bei der Bereitstellung. Austragen und Messung behalten ihre Lieferpunkte. §4 bleibt unverändert. |
| `docs/plan/planning/done/` | geprüft, ohne Befund. Die Herkunft aus slice-771 erfasst auch ältere Layouts. Die isolierte Ergänzung aus slice-562 ändert diesen Nachweis nicht. |
| `docs/plan/planning/open/` | geprüft, ohne Befund. Die Sperre neuer Aufrufe nach erkanntem Verlust bleibt bei K3. Abschaltfrist, Übergang nach CLOSED und neuer Versuch bleiben bei slice-522. |
| `spec/` | geprüft, ohne Befund. Die Operationsmenge stimmt in beiden Richtungen mit SPEC-025 überein. SPEC-386 ordnet den Modulschutz vor dem Rechtezähler an. SPEC-446 weist die Urhebermengen dem Adapter zu. |
| `docs/plan/adr/` | geprüft, ohne Befund. K4 erfasst je betroffenem Namen aus Ausgangs- oder Zielstand laufende Bindung, fortdauernden Transaktionsschutz, Werkzeugbelegung und freien Bestand. Das umfasst auch gemeinsame und frühere Layouts. |
| `blf/core/blf-engine/` | geprüft, ohne Befund. `RuleRuntime.read` prüft die Freigabe für validate und evaluate. `AttributeSelection` und `DependencyAnalysis` prüfen sie für findByAttribute und analyzeDependencies. `RuleRuntime.record`, `AttributeSelection.record` und `ObjectTransactions.reject` führen das jeweilige Audit in einer eigenen Transaktion aus. |
| `referenzanwendung/src/main/` | geprüft, ohne Befund. `RuntimeBinding` delegiert an den veröffentlichten Port der Basiskomposition. `BlfModelComposition` gibt den Port direkt aus. §3 B umfasst initialize und attach. Nach erkanntem Verlust gilt NOT_INITIALIZED für die vier Folgeaufrufe an beiden bereits ausgegebenen Ports. |
| `referenzanwendung/src/durchstich/` | geprüft, ohne Befund. `RuntimeContractPostgresTest.kt` zeigt die vier Inaktivitätsprüfungen, `RuntimePostgresTest.kt` eine auditpflichtige Abfrage. K3 ergänzt in `ModuleWritePostgresTest.kt` den früheren Fehlerzeitpunkt zwischen Lesung und Audit. |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` | geprüft, ohne Befund. `PostgresModuleInventory.kt` ordnet Modulressourcen und Layouts zu. Eine Spaltenänderung an einer Modultabelle bleibt erfasst, ebenso ein reiner Zuordnungswechsel. Der Ausschluss muss vor wartenden Tabellensperren und DDL greifen, auch bei Veröffentlichung über `ModuleOriginProof`. |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | geprüft, ohne Befund. `fixtures/ddl/urheberbestaetigung/up.sql` ergänzt nur confirmed_by und confirmed_from an blf_stand_cause. `StandCauseUpgradeIntegrationTest.kt` führt den isolierten Schritt aus. |
| `tools/repo/` | geprüft, ohne Befund. `stand-cause-confirmation-upgrade.sh` erzeugt das DDL aus der Grundschematabelle, die `Referenzschema.kt` ohne Modulressource auswählt. |
| `docs/referenzanwendung/` | geprüft, ohne Befund. `registry-text-upgrade.md` verlangt den Stopp aller Schreiber. Die lokale exklusive Tabellensperre in `PostgresStandCauseConfirmationUpgrade.install` bleibt bestehen. |

**K3.** Eine reguläre schreibfähige UnitOfWork bleibt auch beim Lesen geschützt. Ein ausschließlich
lesender Snapshot nach K9 muss den Verlust nicht entdecken. Bei Verlust zwischen Lesung und
protokollpflichtiger Folgetransaktion scheitert deren Schutz vor dem Rechtezähler. Die Transaktion
meldet `UNAVAILABLE`, `ObjectTransactions.attempts` übersetzt das am Port in `PERSISTENCE_UNAVAILABLE`.
Ein Ereignis bleibt aus. Erst weitere Aufrufe nach erkanntem Verlust erhalten `NOT_INITIALIZED`.
Der Mutationsfall zum verspäteten Schutz erfordert die Beobachtung der Reihenfolge zusätzlich zum
fehlenden Ereignis, denn auch ein später Rollback kann den Bestand unverändert lassen.

**K4.** Für das generierte DDL von `stand-cause-confirmation-upgrade` ist die Menge betroffener
Artefakte leer. Daher entfällt dort ein eigener Belegungsfall samt Ausschlussmutation.
`stand-cause-upgrade` bleibt ein eigener Prüfweg. Fehlende Herkunft einer Modultabelle belegt
keine leere Menge. Bei geänderten Tabellen oder Zuordnungen erfasst die Mutation jeden ausgelassenen
Namen beider Stände. Die freie Gegenprobe und die gemeinsame Veröffentlichung bleiben verlangt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein, bezogen auf das geprüfte Plandelta.

**Übergabe:** An die Koordination. Keine Freigabe von B. Am geprüften Hauptzweigstand liegt
slice-699 in Bearbeitung. Übergabe, Integration und erneuter Pfadabgleich folgen weiterhin §4.
Keine Änderung eines Lieferzweigs, keine Gates, Tests, Mutations- oder Integrationsläufe.
Der Bericht bewertet den Plan. Die Verifikation der Lieferung bleibt offen.
