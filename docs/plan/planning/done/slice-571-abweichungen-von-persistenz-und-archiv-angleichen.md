# Slice slice-571: Abweichungen zwischen Fällen und Festlegungen von Persistenz und Archiv angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 e), g) und h), Nr. 4 a), c) und d), Nr. 5, Nr. 6, Nr. 7 und Zeilen
`PERS-CT-11`, `PERS-CT-12`, `PERS-CT-13`, `PERS-CT-18`, `PERS-CT-21` · `SPEC-256` Nr. 1 a), Nr. 3 und Nr. 7 ·
`SPEC-446` Nr. 3 h) und i) · `SPEC-401` Nr. 3 c) · `SPEC-445` · `SPEC-388` Nr. 7 e).

**Verantwortlich:** Claude (Implementer), Zweig slice-571.

**Autor:** Claude (Planner, Schnitt aus
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)).
**Datum:** 2026-12-19, Plan auf den Stand vom 2026-12-22 gebracht.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Nummern **1, 3, 5 bis 8, 16, 17 und 19 bis 21** der Liste in §1 von
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
(Festlegungen F50, F52, F54 bis F57 und F65 bis F69 in
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3), geschnitten bei der
Einsortierung am 2026-12-19 (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 448c). Frage, Lesarten und
Festlegung stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Hauptcode und Fälle der PostgreSQL-Persistenz, der Testkit-Verträge `PERS-CT-11`, `-12`, `-13`, `-18` und
`-21` samt Double und der Fälle zu den Wechseln der Sperre stimmen mit den Festlegungen der elf Nummern überein; je
Nummer trägt der Fall den Tag der festgelegten Stelle, oder er bleibt ohne Tag, wo die Festlegung es nennt (Nr. 19 nach
F67).

**Mitgenommene Testkorrektur:** drei Fälle in `ReadableEqualityFormsTest` (`blf-security`), Finding F-1 des
Code-Reviews. Sie ließen dem Aufruf von `keys` 1 ms bzw. 5 ms echter Zeit und wurden unter Last rot; das färbt sonst
`make test` und `make gates` jedes Slices. Es ändern sich allein Budgets und Schritte der gestellten Uhr, kein
Hauptcode und keine Zusage der Fälle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Nummern —
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  (Nr. 2, 4, 13, 14, 15, 18) und [slice-570](../done/slice-570-abweichungen-von-blf-security-angleichen.md) (Nr. 9 bis
  12).
- Der Abbruchzustand nach `RecordViolation` im gebundenen Double —
  [slice-557](../done/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md); er ändert dieselben
  Dateien (`MemoryDatabase.kt`, `PostgresUnitOfWork.kt`, `PostgresUnitOfWorkTest.kt`) und läuft davor (§4).
- Der Hauptcode von `blf-process` — er erfüllt Nr. 21 schon, und
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) ändert das Modul.
- Der Tresor (`PostgresPseudonymVault`, `MemoryPseudonymVault`) — beide weisen `limit` unter 1 schon ab, und
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) ändert sie.
- Keine Fälle über die hinaus, die die Festlegung je Nummer nennt, und keine Änderung der Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Persistenz: Hauptcode und Fälle von `blf-persistence-postgresql` stimmen für Nr. 1, 3, 5 bis 8, 16, 17 und 19 mit
      F50, F52, F54 bis F57, F65, F66 und F67 überein; Nr. 19 mit Fall über den registrierten Pfad beider Bindungen und
      Gegenfall im zweiten Mandanten, der Fall auf der Altform bleibt ohne Tag.
- [x] Verträge und Kern: `PERS-CT-11` prüft zwei gleichzeitige `insert` desselben Mandantensatzes gegen Adapter und
      Double (Nr. 17, F66); die Fälle zu `due` tragen `PERS-CT-12` nach `SPEC-441` Nr. 6 (Nr. 20, F68); ein Fall belegt
      das Ende erschöpfter Wechsel der Sperre mit `CONFLICT` ohne Wirkung als gescheiterten Versuch (Nr. 21, F69), das
      ist der vorhandene Fall in `ProcessKernelTest` nach §3. `PERS-CT-13`, `PERS-CT-18` und `PERS-CT-21` prüfen Nr. 8,
      1 und 6 gegen Adapter und Double. Eine Mutation je geänderter Reaktion wird in einem eigenen Arbeitsbaum rot
      gesehen (`AGENTS.md` §6).
- [x] Tags: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5).
- [x] `make gates` grün; die Stempel sind committet. `make stempel-check` nennt keine Integrations- oder
      Generator-Einheit ohne gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a));
      der Diff ändert Integrationsfälle, und die Closure fährt `make integration-test` für die Einheiten, deren Stempel
      fehlen; der Diff ändert mit `RegistryStoreTestTypes.kt` einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und die
      Closure fährt alle E2E-Targets nach Nr. 1 dort. Ändert der Diff den Start oder die Verdrahtung der Komposition,
      fährt der Implementer `make e2e-embedded` einmal zusätzlich vor dem Review; nach §3 ist das nicht der Fall.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Kürzel: **P** = `blf/adapters/driven/blf-persistence-postgresql/src/main/`, **PT** =
`blf/adapters/driven/blf-persistence-postgresql/src/test/`, **PI** =
`blf/adapters/driven/blf-persistence-postgresql/src/integration/`, **V** = `blf/testing/blf-testing/src/main/`, **D** =
`blf/testing/blf-testing/src/testFixtures/` (Double).

| Datei / Komponente | Änderungs-Art | Nummern |
|---|---|---|
| P `PostgresAuditLog.kt`; D `MemoryRegistryAndAudit.kt` (`MemoryAuditLog.append`) | update | Nr. 1: `ScopeViolation` nach `seal`, vor dem Schreiben, im Adapter und im Double |
| P `PostgresConnectionPool.kt` | KDoc | Nr. 3 und die Randformen von Nr. 17 sind erfüllt; das KDoc nennt die Festlegung statt der offenen Frage |
| P `PostgresRecalculationInputs.kt` (`eraseTenant`); D `MemoryCounterAndCommandStore.kt`, `MemoryObjectAndRelationStores.kt`, `MemoryRecalculationStoreInputs.kt`, `MemoryRecordStore.kt`, `MemoryStores.kt` | update | Nr. 5: Prüfung von `limit`; alle übrigen Operationen prüften schon |
| P `PostgresRegisteredObjectStore.kt`, `RegisteredObjectValues.kt`; D `MemoryObjectAndRelationStores.kt` (`pageByValue`), `MemoryPersistence.kt` | update | Nr. 6: Die drei Programmfehler aus `SPEC-441` Nr. 4 a) (3) sind eine Ausnahme statt einer leeren Seite; ein Klartext in einem anderen Datentyp trifft bei einem Attribut ohne `TOKENIZED` weiter nichts; das Double erhält die Attribute mit `TOKENIZED` bei der Erzeugung |
| P `PersistenceSettings.kt` | update | Nr. 16: `InitializationFailed` mit `parameter` |
| P `PostgresUnitOfWork.kt`, `PostgresStores.kt` (`TenantRegistry.insert`), `PostgresCounterStore.kt`, `PostgresRecalculationStore.kt`, `PostgresRecalculationInputs.kt`, `PostgresCommandStore.kt`; D `MemoryRegistryAndAudit.kt` (`MemoryTenantRegistry.insert`) | update | Nr. 17: `23505` ist allein an den fünf Operationen `CONFLICT`; die Operation stuft ihn ein, `classify` führt ihn nicht mehr |
| PT `PostgresAuditLogTest`, `PostgresConnectionPoolTest`, `RecordErasureTest`, `BindTest`, `PostgresSchemaTest`, `PersistenceSettingsTest`, `PostgresVaultSetupTest`, `PostgresUnitOfWorkTest`, `PostgresAbortedTransactionTest`, `PostgresOutboxWriteTest`, `PostgresRegisteredObjectStoreTest`, `PostgresRecalculationInputsTest`; neu `PostgresErasureLimitTest` für jede löschende Operation aus Nr. 5 | update | Fälle, KDocs und Tags je Zelle unten |
| V `AuditChainStoreContract.kt` (`scopeIsChecked`), `ObjectStoreRules.kt`, `StoreContractData.kt`, `OutboxStoreRules.kt`, `TenantRegistryContract.kt`, `RecalculationStoreContract.kt`; Aufzählung `Defect` | update | `PERS-CT-18`, `-21`, `-13`, `-11`, `-12` |
| `blf/testing/blf-testing/src/test/` (`ContractViolationTest`, `MemoryDoublesTest`; neu `MemoryErasureLimitTest`) | update | je neuem `Defect` eine Zeile; Fälle zu Nr. 6 und 19 am Double, zu Nr. 5 in der neuen Klasse |
| PT `DdlFixtureQuellen.kt`, PI `fixtures/ddl/` | update | Nr. 6: `contract_object` in `registryStoreTypes` führt das Attribut `token` mit `TOKENIZED`; neu erzeugt mit `make integration-ddl-schreiben-blf-persistence-postgresql`. Der Lauf schreibt jede Vorlage neu, deren Ableitung `registryStoreTypes` oder `standCauseTypes` liest: `referenzschema`, `urhebervertrag`, `upgrade-vorher`, `berechnungsstand-vorher`, `prozessaktivierung-vorher`, `urheberstaende-vorher` und `urhebervertrag-vorher`. Der Altstand ist dort das Fehlen von Modul- und Adaptertabellen, nicht ein älterer Testtyp. Unter `altformen/` und an den Migrationspaaren ändert sich nichts. Es ändert sich allein das Testschema; kein Produktschema, kein Upgrade |
| `referenzanwendung/src/test/` (`RegistryStoreTestTypes.kt`) | update | Nr. 6: dasselbe Attribut mit `TOKENIZED` wie in `registryStoreTypes`; `DdlFixtureCoreTest` hält beide gleich |
| PI `PersistenzVertragsfaelleTest.kt`, `ObjektUndRelationsspeicherIntegrationTest.kt` | update | Nr. 6 und 19; der Fall auf der Altform bleibt ohne Tag, sein KDoc nennt `slice-448` nicht mehr als Träger |
| `blf/core/blf-process/src/test/` (`ProcessKernelTest`) | read | Nr. 21, vorhandener Fall |
| `blf/core/blf-security/src/test/` (`ReadableEqualityFormsTest`) | update | Mitgenommene Testkorrektur nach §1: Budgets und Schritte der gestellten Uhr in drei Fällen mal 1000; die echte Wartezeit reicht bis `POLICY_MAX_DURATION`. Probe: `keys` antwortet nach 20 ms |
| `harness/sensors/integration-test.md`, `harness/sensors/contract-test.md`, `harness/sensors/test.md`, Zeilen in `harness/README.md` | update, falls der Text die neuen Fälle betrifft | `AGENTS.md` §4 |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` und `make integration-test` schreiben (`AGENTS.md` §3.8) |

**Nr. 21, vorhandener Fall.** `ProcessKernelTest`, „nach transactionAttempts Wechseln der Sperre endet der Schritt als
Konflikt mit gezaehltem Versuch“: `TRANSACTION_MAX_ATTEMPTS` + 1 Aufrufe, kein Handleraufruf, Ergebnis `RETRY`, ein
gezählter Versuch; Tag `SPEC-401 Nr. 3 c)`. `ProcessKernel.applyWithRights` wirft dort `TransactionFailed(CONFLICT)`.
Der Slice ändert daran nichts und fährt allein die Mutationen der Zelle 21 in einer Wegwerfkopie. Grenze: Ein Ende mit
`UNAVAILABLE` hat am Schritt dasselbe Ergebnis wie eines mit `CONFLICT`; dass `applyWithRights` `CONFLICT` wirft, hält
das Review.

### Matrix

Teststufen: **U** = Unit (`make test`), **V** = Vertrag gegen das Double (`make test`, `make contract-test`),
**I** = derselbe Vertrag oder Fall gegen PostgreSQL (`make integration-test-blf-persistence-postgresql`). „vorhanden“
heißt: Der Fall steht und bekommt allein Tag oder KDoc.

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| 1a | `append` in `TENANT(A)`, `seal` liefert ein Ereignis von B | `ScopeViolation`; `seal` einmal gerufen; kein Ereignis; beide Köpfe unverändert; Meldung ohne A, B und Installation | V, I; U in `PostgresAuditLogTest` | Prüfung nach `seal` entfernt; Mandant in der Meldung |
| 1b | dasselbe, `seal` liefert ein Ereignis der Installation | wie 1a | V, I | Prüfung vergleicht allein vorhandene `tenantId` |
| 1c | `append` in `INSTALLATION`, `seal` liefert ein Ereignis von A | wie 1a | V, I | Prüfung gilt allein für `TENANT` |
| 1d | `seal` liefert das Ereignis der eigenen Kette, je Geltungsraum | gespeichert, Kopf fortgeschrieben | V, I (vorhanden) | jede Prüfung wirft |
| 3a | Rollback bei der Rückgabe wirft | Verbindung geschlossen, nicht wieder verliehen | U (vorhanden) | Fehler des Rollbacks ignoriert |
| 3b | Prüfung vor dem Verleihen wirft | Verbindung geschlossen, neue verliehen | U (vorhanden) | Ausnahme als bestanden gewertet |
| 5a | `eraseTenant` mit 0 und mit −1 an `ObjectStore`, `RelationStore`, `StandCauseStore`, `CounterStore`, `OutboxStore`, `RecalculationStore`, `CommandStore`, `RecordStore` und Tresor (dieser vorhanden) | `IllegalArgumentException`, kein Zugriff, Bestand unverändert | U am Adapter (keine Anweisung) und am Double | Prüfung an `RecalculationStore.eraseTenant` entfernt |
| 5b | `removeForms`, `purgeSent`, `purge` mit 0 und mit −1 | wie 5a | U am Adapter und am Double | Prüfung bei `purge` entfernt |
| 5c | jede Operation aus 5a und 5b mit `limit` 1 | entfernt höchstens einen Datensatz | U am Adapter und am Double, wo kein Vertragsfall mit `limit` 1 steht | Prüfung verlangt mehr als 1 |
| 6a | `COLUMN`, Attribut mit `TOKENIZED`, Form des Objekts | Objekt gefunden | V, I | Vergleich mit dem Klartext |
| 6b | `COLUMN`, Attribut mit `TOKENIZED`, Klartext | Ausnahme ohne Fehlercode vor dem Zugriff | V, I; U ohne Anweisung | Klartext angenommen, leere Seite |
| 6c | `COLUMN`, Attribut mit `TOKENIZED`, unbestimmter Wert | wie 6b | V, I; U ohne Anweisung | unbestimmter Wert ausgefiltert |
| 6d | `COLUMN`, Attribut ohne `TOKENIZED`, Form | wie 6b | V, I; U ohne Anweisung | Form ausgefiltert |
| 6e | `COLUMN`, Attribut ohne `TOKENIZED`: Klartext im Datentyp; unbestimmter Wert | gefunden; Ausnahme wie 6b | V, I (Klartext vorhanden) | unbestimmter Wert allein bei `TOKENIZED` abgewiesen |
| 6f | `FORM_TABLE`: unbestimmter Wert; Wert, der keine Form nennt | Ausnahme wie 6b; leere Seite | V, I | unbestimmter Wert trifft nichts; jeder Wert ohne Form ist eine Ausnahme |
| 6g | `COLUMN` mit einem passenden und danach einem unpassenden Wert | Ausnahme wie 6b | U am Adapter und am Double | Prüfung endet nach dem ersten Wert |
| 6h | nicht geführtes Attribut: unbestimmter Wert bei `COLUMN` und `FORM_TABLE`, Form bei `COLUMN`; Klartext bei `COLUMN` | Ausnahme wie 6b; leere Seite | U am Adapter | Attributsuche vor der Prüfung; allein der unbestimmte Wert geprüft |
| 7a | Ergänzung ohne Tabelle (leere Wahl) | `IllegalArgumentException`, keine Datei | U (vorhanden) | leere Wahl angenommen |
| 7b | Ergänzung mit unbekannter Tabelle des Grundschemas; Modulressource mit einer Grundtabelle (`outbox`) | wie 7a | U | unbekannte Tabelle übergangen; Grundtabelle des Moduls angenommen |
| 7c | jede Tabelle einer Ergänzung gegen dieselbe Tabelle der vollen Datei | gleich mit allen Spalten und Constraints | U | ein Constraint in der Ergänzung weggelassen |
| 8a | `occurredAt`, `handledAt`, `sentAt`, je mit Nanosekundenanteil 1 und 999 999 999, gelesen über `unsent`, `unhandled` und `trace`, soweit die Operation den Zeitpunkt führt | auf die Nanosekunde gleich | V, I | Adapter ohne den Rest unter einer Mikrosekunde; `Defect`, der auf Mikrosekunden kürzt |
| 16a | je Einstellung ein Wert unter der Untergrenze (`connections` 0, −1; `connectionWait` und `connectionMaxLifetime` 0 und negativ) | `InitializationFailed`, `INSTALLATION_CONFIGURATION_INVALID`, `parameter` mit dem Namen der Einstellung; keine Verbindung geöffnet | U | `IllegalArgumentException`; Name der falschen Einstellung |
| 16b | je Einstellung der kleinste gültige Wert | gültig | U (vorhanden) | Grenze um eins verschoben |
| 16c | Text der Anlage des Tresors: Bezeichner `A`, mit `"; drop`, mit 64 Zeichen, je für beide Rollen und das Quellschema; gleiche Rollen; Quellschema `blf_vault` | `IllegalArgumentException`, kein Text | U | Bezeichnerprüfung entfernt; Vergleich der Rollen entfernt; Quellschema `blf_vault` angenommen |
| 16d | gültige Bezeichner mit 1 und 63 Zeichen, verschiedene Rollen | Text entsteht | U | Höchstlänge 62 |
| 17a | `40001`, `40P01`, `55P03` an einer beliebigen Operation | `CONFLICT`, Ursache mit SQL-Zustand | U (vorhanden) | ein Zustand aus der Menge genommen |
| 17b | `23505` an `TenantRegistry.insert`, beim Anlegen eines Zählers, an `RecalculationStore.insert`, `insertActivation` und `CommandStore.put` | `CONFLICT` | U je Operation | `23505` dort `UNAVAILABLE` |
| 17c | `23505` an einer anderen Operation ohne Übersetzung; anderer SQL-Zustand; Fehler ohne SQL-Zustand | `UNAVAILABLE` | U | jeder `23505` ist `CONFLICT` |
| 17d | nach dem Senden des Commits: `40001`; `23505`; Verbindungsfehler | `CONFLICT`; `OUTCOME_UNKNOWN`; `OUTCOME_UNKNOWN` | U | `23505` beim Commit ist `CONFLICT` |
| 17e | Operation nach einem Fehler in derselben Transaktion | erreicht die Datenhaltung nicht | U (vorhanden) | Abbruchzustand nicht gesetzt |
| 17f | Vorrat: Höchstzahl offener Verbindungen; zweite Rückgabe derselben Leihe; Öffnen des Ersatzes scheitert; Öffnen bei der Initialisierung scheitert; Leihe nach dem Schließen; Rückgabe nach dem Schließen; Unterbrechung des Wartenden; Abbruch der Sitzung scheitert | je der Ausgang aus `SPEC-441` Nr. 2 h) (4) | U (vorhanden, je Randform ein Fall) | je Randform eine, darunter: Unterbrechung gelöscht; Platz nach gescheitertem Öffnen belegt; zweite Rückgabe wirkt |
| 17g | zwei Transaktionen lesen denselben, nicht geführten Mandantensatz mit `find` (`NONE`) und legen ihn an | die zweite endet nach dem Commit der ersten mit `CONFLICT`, ihr Satz ist nicht gespeichert | V, I | `23505` an `blf_tenant` ist `UNAVAILABLE`; `Defect`: das zweite `insert` überschreibt |
| 17h | Lesegang der Policy endet beim Lesen mit `23505`; mit `55P03` | `POLICY_UNAVAILABLE`, Transaktion schreibt danach fest; Abbruch der Transaktion | U | `23505` bricht ab; `55P03` bricht nicht ab |
| 19a | zweite Relation mit derselben `relationId` in A, registrierter Pfad | `UNIQUENESS_VIOLATED` mit `relationTypeId` | U am Double; I (vorhanden in `PersistenzVertragsfaelleTest`) | Übersetzung entfernt |
| 19b | dieselbe `relationId` in B | gelingt | U am Double; I | Eindeutigkeit ohne `tenant_id` |
| 20a | `due`: `PENDING` mit `nextRunAt` vor, gleich, nach `now`; `IN_PROGRESS` mit `leaseUntil` vor, gleich, nach `now`; `COMPLETED`; `QUARANTINED`; fälliger in B; ohne und mit `limit` 2 | allein die fälligen von A in der Ordnung, mit `limit` 2 die ersten beiden | V, I | `<` statt `≤` bei `nextRunAt`; ebenso bei `leaseUntil`; Mandantenfilter entfernt |
| 20b | zwei mit gleichem `nextRunAt`; ein von einer anderen Transaktion gesperrter; zweites `due` nach eigenen Änderungen | Ordnung nach `jobId` vorzeichenlos; der gesperrte fehlt ohne Warten; eigene geänderte fehlen | V, I (vorhanden) | vorhandene `DUE_*` in `Defect` |
| 21 | Sperre wechselt bei jedem Versuch des Prozessschritts | `CONFLICT` ohne Wirkung, ein Versuch nach `retryPolicy` | U (vorhanden, `ProcessKernelTest`) | Ende als `OUTCOME_UNKNOWN`; Ende ohne gezählten Versuch; Grenze um eins verschoben; Schleife ohne Grenze (mit Zeitgrenze des Falls) |

Lesende Operationen mit `limit` gehören nicht zu Zelle 5 (F54). `BindTest` bleibt ohne Tag (F55, F65); sein KDoc
verliert den Satz „steht offen“. Die Altform der Speicher ohne registrierte Typen ist keine Bindung (F67) und bekommt
keine Zelle.

### Satztabelle

| Satz | Träger |
|---|---|
| `SPEC-441` Nr. 7 mit Nr. 2 g) (2), `PERS-CT-18`: Ereignis aus `seal` gehört zur Kette | Zellen 1a bis 1d |
| `SPEC-441` Nr. 2 h) (2): „Scheitert das Zurückrollen …“, „wirft die Prüfung …“ | Zellen 3a, 3b |
| dieselbe Stelle: Leihe je Transaktion, Frist, Höchstalter | Ausnahme: nicht Gegenstand der elf Nummern; vorhandene Fälle in `PostgresConnectionPoolTest` |
| `SPEC-441` Nr. 4 d) „ist `limit` größer als 0; 0 und ein negativer Wert sind ein Programmfehler …“, `SPEC-446` Nr. 3 i) | Zellen 5a bis 5c |
| `SPEC-441` Nr. 4 a) (3): `COLUMN` nimmt Objektwerte; `FORM_TABLE` vergleicht mit dem Text der Form | Zelle 6e; vorhandene Fälle zu `FORM_TABLE` in `PERS-CT-21` |
| dieselbe Stelle: „Ein Wert, der bei `FORM_TABLE` keine Form nennt, trifft nichts“ | Zelle 6f |
| dieselbe Stelle: Formen bei `TOKENIZED`, `PERS-CT-21` | Zelle 6a |
| dieselbe Stelle: die drei Programmfehler „vor jedem Zugriff“ | Zellen 6b bis 6h |
| `SPEC-256` Nr. 1 a) Schemaergänzung | Zellen 7a bis 7c |
| `SPEC-441` Nr. 5, `PERS-CT-13`: Zeitpunkte auf die Nanosekunde | Zelle 8a |
| `SPEC-441` Nr. 2 h) (1): ungültige Einstellung | Zellen 16a, 16b |
| `SPEC-256` Nr. 7: Bezeichner, Rollen, Quellschema | Zellen 16c, 16d |
| `SPEC-441` Nr. 2 h) (4), jeder Satz | Zelle 17f |
| `SPEC-441` Nr. 2 h) (5) und d) | Zellen 17a bis 17e |
| `SPEC-441` Nr. 2 h) (5): Die Wiederholung endet etwa mit `TENANT_ALREADY_EXISTS` | Ausnahme: Ergebnis des Anwendungsfalls, nicht des Speichers; der Slice ändert dort nichts |
| `SPEC-388` Nr. 7 e): Fehler beim Lesen, der kein `CONFLICT` ist | Zelle 17h |
| `PERS-CT-11`: gleichzeitiges Anlegen | Zelle 17g; die übrigen Teile der Zeile stehen |
| `SPEC-441` Nr. 4 c) doppelte `relationId`, `SPEC-256` Nr. 3 | Zellen 19a, 19b |
| `SPEC-441` Nr. 6 `due`, `PERS-CT-12` | Zellen 20a, 20b |
| `SPEC-441` Nr. 2 e), `SPEC-445`, `SPEC-401` Nr. 3 c) | Zelle 21 |
| DoD: Altform ohne Tag (Nr. 19) | Review; `make spec-abdeckung` führt den Fall nicht |
| DoD: je Nummer der Tag der festgelegten Stelle | `make spec-abdeckung`, Review gegen die Matrix |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PostgresUnitOfWorkTest` „Konflikte und gleichzeitiges Anlegen desselben Schluessels sind CONFLICT, anderes UNAVAILABLE“ | `PostgresUnitOfWorkTest` „Serialisierung, Deadlock und Sperrzeitgrenze sind CONFLICT, anderes auch 23505 UNAVAILABLE“ | `PostgresAbortedTransactionTest` „eine Eindeutigkeitsverletzung beim Anlegen eines gelesenen Schlüssels ist CONFLICT“ (das `23505` der fünf Operationen) |
| `PersistenceSettingsTest` „die Meldung nennt den Wert, der ungueltig ist“ | `PersistenceSettingsTest` „die Untergrenzen sind gueltig, ein Wert darunter ist INSTALLATION_CONFIGURATION_INVALID“ | Ziel hält alles |
| `PostgresAuditLogTest` „ein Entwurf eines anderen Mandanten führt zu keinem Ereignis-Insert“ | `PostgresAuditLogTest` „das Ereignis einer fremden Kette ist ein Fehler des Geltungsraums ohne Schreibauftrag“ | Ziel hält alles |

### Überschneidungen

Stand 2026-12-22, Pläne in `in-progress/` und slice-582:

| Slice | Gemeinsam | Folge |
|---|---|---|
| [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) | `blf-process`, hier allein lesend | keine; beide laufen nebeneinander |
| [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) | `PersistenzVertragsfaelleTest`, `PostgresRegisteredObjectStoreTest` und die Suche über `TOKENIZED` (Nr. 6) | Reihenfolge nach §4 |
| [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) | keine Datei | keine |
| [slice-075](../in-progress/slice-075-test-fuer-logik-im-typmodul.md) | Modul `blf-testing`, andere Dateien | keine |
| [slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), noch in `open/` | Vertrag des `RecalculationStore` mit seinem Double, `Defect`, DDL-Fixtures der Persistenz | dieser Slice geht vor; slice-582 startet nach dessen Closure und zieht dort nach |

Mit jedem Slice gemeinsam sind `docs/developer/spec-abdeckung.md`, `stempel/` und die Zeilen in `harness/README.md`; wer
später nach `main` geht, erzeugt Matrix und Stempel nach dem Merge neu.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-557](../done/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md) liegt in `done/`; die
Bedingung ist erfüllt. Kein Slice in `in-progress/` ändert zur selben Zeit eine Datei der Tabelle in §3; Matrix, Stempel
und Zeilen der Sensoren zählen nicht.
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) berührt
`PersistenzVertragsfaelleTest` und `PostgresRegisteredObjectStoreTest` erst in seinem Produktabschnitt: Dieser Slice
läuft davor und liegt in `done/`, bevor jener beginnt. Hat der Produktabschnitt schon begonnen, startet dieser Slice
nach dem Merge von `slice-317`. Ort der Prüfung: die Pläne in `in-progress/` und der Zweig von `slice-317`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md)
beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Nr. 6 verlangt über `pageByValue` hinaus eine Änderung am Port oder an
  einem Aufrufer; sie geht in einen eigenen Slice danach, und dieser Slice behält die übrigen Nummern.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des
  Lastenhefts verlangt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der elf Nummern hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist grün,
die Integrationsstempel sind gültig, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Festlegungen ändern das Ist des Hauptcodes (etwa F50, F52, F55); dann ändern sich die Stempel der Einheit des
  Moduls, jeder Einheit, die es im Klassenpfad nennt, und die drei Integrationsstempel (aus
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  §6). — **Ausgang:** eingetreten und erledigt: Die Stempel sind nach `make test` und `make integration-test` neu
  geschrieben und committet; `make stempel-check` nennt keine offene Einheit.

- Nr. 17 nimmt `23505` aus der allgemeinen Einstufung. Ein Speicher, der heute über sie `CONFLICT` erhält und nicht zu
  den fünf Operationen gehört, endet danach mit `UNAVAILABLE`; `classify` nutzen auch `PostgresPseudonymVault` und
  `PostgresPolicyBudget` (Soll dazu: Zelle 17h). Der Implementer geht jeden Aufrufer durch und nennt das Ergebnis im
  Bericht. — **Ausgang:** entfallen: Review und Verifikation haben jede einfügende Anweisung und jeden Aufrufer von
  `classify` gelesen; kein Speicher außerhalb der fünf Operationen verlässt sich auf `CONFLICT`. Den Lesegang der Policy
  hält Zelle 17h.
- Nr. 6: Ein Aufrufer von `pageByValue` verlässt sich auf die leere Seite bei einem unpassenden Wert. Der Implementer
  prüft jeden Aufrufer; die vorhandenen Fälle zur Suche nach Attributwerten bleiben grün. —
  **Ausgang:** entfallen: Im Hauptcode ruft kein Anwendungsfall `pageByValue` auf (Verifikation).
- Nr. 6: Das neue Attribut mit `TOKENIZED` ändert Schemavorlagen der Integration, die denselben Typ nutzen. —
  **Ausgang:** eingetreten und erledigt: Sieben Vorlagen sind neu erzeugt, je eine Spalte `a_token` und ein Index; die
  Integrationseinheiten sind grün.

Fragen an den Architect: keine. Alle elf Festlegungen stehen in der Spezifikation.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Alle elf Nummern sind angeglichen. Die
  [Verifikation](../../../reviews/2026-12-22-slice-571-verifikation.md) bestätigt jede Zelle aus §3 und hat 13 eigene
  Mutationen gefahren, alle rot. Das [Code-Review](../../../reviews/2026-12-22-slice-571-code-review.md) blockiert
  nicht; F-1 ist mit `5cb81191c` behoben, F-2 mit `b422ffadc`.
- **Was ging anders als geplant:** Nr. 6 reichte weiter als der Review-Vorschlag: Auch eine Form an einem nicht
  geführten Attribut ist jetzt ein Programmfehler (Zelle 6h). Drei Fälle in `ReadableEqualityFormsTest` kamen als
  Testkorrektur dazu, weil sie unter Last rot wurden. In §3 fehlten `MemoryPersistence.kt` und `harness/sensors/test.md`
  (Verifikation V-1); beide sind nachgetragen.
- **Steering-Loop-Eintrag (geschärfte Regel):** Stellt ein Fall die Uhr und läuft zugleich Code in echter Zeit, darf die
  verbleibende echte Frist nicht den Ausgang bestimmen. In den drei Fällen blieben 1 ms bzw. 5 ms; eine
  verspätete Antwort endete mit `POLICY_UNAVAILABLE`.
  liegt in: `.harness/skills/reviewer.md` §Prüfungen im Plan- und Code-Review · seit slice-571
- **Beobachtungs-Register (`../observations/`):** neuer Beleg in
  [`BEO-ALL/flackernder-fall-unter-last`](../observations/BEO-ALL/flackernder-fall-unter-last/evidence/slice-571.md) und
  [`BEO-ALL/plan-tabelle-neben-dem-code`](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-571.md);
  neue Beobachtung
  [`BEO-ALL/double-und-adapter-weichen-an-randform-ab`](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/observation.md)
  (F-2).
- **Folge-Slices:** keine neuen.
  [slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) wartet
  nicht
  länger auf diesen Slice;
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) wartet
  noch auf slice-448.
- **Risiken aus §6:** zwei eingetreten und erledigt, zwei entfallen; die Ausgänge stehen dort.

**Laufbelege.** `make gates` war auf `8ae070750` grün. Danach kam `main` (`f627ddc1b`, `b1089a473`) mit Änderungen
allein an Spezifikation, Plänen und Berichten dazu; auf dem Merge-Stand `fab655800` endeten `make spec-abdeckung` (0
Befunde, Matrix unverändert) und `make stempel-check` (keine offene Einheit) mit Exit 0. Der Zweig geht ohne Rebase und
ohne Squash nach `main`; `make gates` läuft dort nach dem Merge erneut.

**E2E an der Slice-Closure.** Auslöser nach `SPEC-542` Anm. 10 Nr. 7 ist `RegistryStoreTestTypes.kt`. Beide Targets
liefen nacheinander; die drei Laufnachweise nennen denselben Commit, `sauber` ja und Exit 0
([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

| Target in Laufreihenfolge | Commit | Exit | Fälle, alle bestanden |
|---|---|---:|---|
| `make e2e-embedded` | `fab655800` | 0 | `durchstichTest` 213 |
| `make keycloak-e2e-embedded` | `fab655800` | 0 | `keycloakTest` 14, `ganzerWegTest` 1 |

Die drei Paarungen prüft die Closure von [wave-004-kern](../wave-004-kern.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
