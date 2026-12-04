# Review-Report: slice-170 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen; Frage: Bauen wir es
richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-170 auf Zweigspitze `bdbbdc52` (`origin/slice-170`, Merge von `origin/main` auf `b652bb4c`);
Review-Report `2026-12-04-slice-170-review`, Nacharbeit `2a2ef8cc` (Mandant im `ObjectInstance`), Plan nach dem Review
im selben Commit.

**Skill:** keiner (Verifier-Rolle) · Gleiche Maschine, anderer Kontext (frischer Verifier-Lauf; Worktree
`open-iam-slice-170` gelesen und gefahren, Mutationen in einer Wegwerfkopie des committeten Stands).
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-170`, `SPEC-440`,
> [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-170 (§1 bis §3, §6, §8), die Lücken G-1 bis G-7, die Träger-Vorschläge zu `ObjectComponent` und
  `ObjectWriter`, die Frage zu `OBJECT_REFERENCED` und `RELATION_INVALID` in `slice-149`
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- Spezifikation auf `origin/main` (nach `git fetch` gelesen): `SPEC-440` Nr. 1 bis 6, `SPEC-001`, `SPEC-441` Nr. 2 g)
  (3) und Nr. 4, `SPEC-383` Nr. 3, `SPEC-299` Nr. 1, 2, 6
- Review-Report `2026-12-04-slice-170-review`
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers:**

- `make gates` im Worktree auf `bdbbdc52`: Exit 0 (der erste Lauf endete mit `Terminated`, ein Abbruch von außen im
  Stand von `repo.mk: test`, kein Befund am Code; der Wiederholungslauf war grün). `contract-test`: 247 Fälle PASS,
  0 FAIL (`blf-testing` 247, `open-iam-testing` 0); `stempel-check` gültig; danach Arbeitsbaum sauber, der Lauf schrieb
  keinen Stempel um.
- Die Änderung berührt Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine
  Markdown-Datei sind. Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 a), auf `bdbbdc52` gefahren: `make durchstich` Exit 0 (`ObjektUndRelationsspeicherTest` 11, `ProzessTest` 12,
  `NeuberechnungTest` 11, `OutboxUndNeuberechnungsspeicherTest` 8, `PersistenzSignaturenTest` 8, `DurchstichTest` 7,
  `ProvisionierungsspeicherTest` 6, `KetteMitDriftTest` 1; 0 Fehler, 0 Übersprünge), `make durchstich-keycloak` Exit 0
  (13 Tests), `make durchstich-ganzer-weg` Exit 0 (1 Test).
- Mutationsproben in einer Wegwerfkopie (`git worktree` auf `bdbbdc52`, je ein Eingriff, danach zurückgesetzt und die
  Kopie entfernt): sechs von sechs Eingriffen färben einen Test rot (Tabelle unten).
- `make docs-check-host` auf den Stand mit diesem Report: siehe Verdikt. Konfliktmarker (`<<<<<<<`) außerhalb von
  `.harness/baseline`: kein Treffer. `@Suppress`, `@SuppressWarnings`, `noqa` in den Zeilen des Diffs: kein Treffer.
- Belegstand: `bdbbdc52` liegt nicht auf `main`; `origin/main` steht inzwischen auf `e64f784a`, zwölf Commits vor dem
  Zweig. Ein Probe-Merge (`git merge-tree`) meldet keinen Konflikt, und die neuen Dateien auf `main` nennen
  `ObjectInstance` oder `objectId` in keiner hinzugefügten Zeile; ein Gate-Lauf auf dem Merge-Stand fehlt.

| Eingriff (Wegwerfkopie) | Ergebnis |
|---|---|
| `listRelations` im Double ohne Mandantengrenze (`candidates` liest alle Mandanten, ohne Verletzung) | `ContractGateTest` und `ObjectPortViolationTest` rot |
| Katalogeintrag `QRY_CURSOR_MUST_EXIST` im Double nicht verbaut | `ObjectPortViolationTest` rot (der Eintrag), dazu `ContractGateTest` |
| Prüfung des Mandanten im Datensatz im Double (`checkInstance`) entfernt | `ObjectStoreRecordTenantTest` rot |
| `PostgresObjectStore.insert` ohne Prüfung des Mandanten im Datensatz | `ObjektUndRelationsspeicherTest` (Datensatz mit Mandant B) rot |
| `PostgresObjectStore.update` ohne Prüfung des Mandanten im Datensatz | `ObjektUndRelationsspeicherTest` (Datensatz mit Mandant B) rot |
| `schema_version` im `insert` als `''` statt `instance.schemaVersion` geschrieben | `ObjektUndRelationsspeicherTest` (Zeile trägt Mandant und `schemaVersion`) rot |

---

## Findings

Keine Verletzung der DoD-Punkte 1 bis 4 und keine HIGH. Ein MEDIUM an der Tragweite des Pflichtfalls für andere
Adapter, ein LOW an der Zeilenlänge, vier INFO.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Pflichtfall „Datensatz mit fremdem Mandanten“ (`OSR-CT-01`) liegt unter eigener `portId` `object-store-record-tenant` neben dem Einstieg von `object-store`. Ein Adapter, der allein die Fälle von `object-store` fährt (die Liste der Anwenderdokumentation und `SPEC-299` Nr. 6 nennen nur diese `portId`), besteht auch, wenn er `instance.tenantId` ignoriert; die vorhandenen Fälle der Objektspeicher legen jetzt Datensätze mit dem Mandanten ihres Arguments an und halten die Abweichung nicht. Gehalten ist die Zusage nur durch das Double (`ObjectStoreRecordTenantTest`) und den Durchstich gegen `blf-persistence-postgresql`. Eine `portId` ohne Port der geschlossenen Liste ist nach `SPEC-299` Nr. 1 b) ein Fehler des Prüfaufbaus; das Gate führt sie dennoch ohne Fehler (247 Fälle PASS). Die bestehenden Fälle sind dadurch nicht ausgehöhlt (vorher trug `ObjectInstance` keinen Mandanten), die neue Pflicht ist aber nicht an den Einstieg des Ports gebunden. | `SPEC-441` Nr. 2 g) (3); `SPEC-299` Nr. 1 b), Nr. 2 d) („je Port dieselbe Menge Fälle“), Nr. 6; Plan §3 „Mandant im Datensatz“ („die Liste von `object-store` bleibt“) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ObjectStoreRecordTenantContract.kt` · `const val PORT_ID = "object-store-record-tenant"` | ja — ein Adapter-Double, das `instance.tenantId` ignoriert, besteht `ObjectStoreContract.run` | Pflichtfall außerhalb des Einstiegs seines Ports |
| V-2 | LOW | Eine hinzugefügte Kotlin-Zeile hat 122 Zeichen; der Review nennt keine über 120. `make gates` sieht sie nicht. | Auftrag (Zeilen ≤ 120); `AGENTS.md` §6 Schritt 6 | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ObjectStoreIsolation.kt` · `oracle(find(B, onlyB) == contractObjectWith(onlyB, 1, "nur B", "b-6", B)) { "B trägt nicht mehr den Stand von B" }` | ja — `awk 'length>120'` auf Zeile 190 | Zeile über der Grenze |
| V-3 | INFO | Die Nacharbeit zu F-2 (Mandantenprüfung in `PostgresObjectStore.insert`/`update`, im Double, Fall `OSR-CT-01`, Anpassung der Objektspeicher-Fälle) ist nicht von einem zweiten Review-Lauf gelesen. Dieser Report liest sie als Ersatz (Abschnitt „Nacharbeit“) und ersetzt kein Review. | `AGENTS.md` §6 (Schritt 8, Rollenwechsel) | Plan · `**Mandant im Datensatz (`SPEC-441` Nr. 2 g) (3)):**` | nein | Nacharbeit zu einem MEDIUM ohne zweiten Lauf |
| V-4 | INFO | Drei Träger stehen im Plan als „Vorschlag an den Planner“ oder „neu anzulegen“, und kein Slice in `open/` oder `next/` führt sie: Umsetzung von `delete`, `list` und Relationen in `ObjectComponent` (die Zeile `wave-004-kern` der Roadmap nennt sie nicht), Anwendungsfälle des führenden Moduls über `ObjectWriter` mit der Version des Snapshots (heute `NO_CATALOG_VERSION` = `''`, Abweichung von `SPEC-001`/`SPEC-256` Nr. 2), und die Zeile der Frage `OBJECT_REFERENCED`/`RELATION_INVALID` (steht in `slice-149` §7, Eintrag vorhanden). Der Plan benennt es ehrlich; die Closure braucht die Paarung Anker · Folge-Slice · Register, also zwei anzulegende Slices. Die KDoc von `ObjectComponent` nennt keinen Träger mehr („nicht umgesetzt … Kein Szenario läuft gegen die Komponente“) und sagt damit nichts, was die Roadmap nicht hält. | `modul-05-planning-harness.md` (Paarungen); DoD Punkt 9 | Plan · `Träger-Vorschlag an den Planner: neuer Slice` | nein — Zuständigkeit Planner | Träger-Vorschlag ohne Slice |
| V-5 | INFO | Lücke nicht geführt: Ein `cursor` in Form einer Kennung, die nichts nennt, wird angenommen (`OQP-SC-02` und `-06` färben mit `QRY_CURSOR_MUST_EXIST` rot). `SPEC-440` Nr. 4 b) und `SPEC-441` Nr. 4 e) nennen als Abweisung die Form; die Lesart ist plausibel, steht aber nicht in der Liste G-1 bis G-7 und nicht im Plan. Schon im Review (F-7) genannt, in der Nacharbeit nicht aufgenommen. | `SPEC-440` Nr. 3 (`list`: `SCHEMA_VALIDATION_FAILED` für `cursor`); Plan §3 „Spec-Lücken“ | Plan · `- G-7 Kennungen der Szenarien` | nein | Lesart ohne Lücken-Eintrag |
| V-6 | INFO | Die neue Fixture-Kennung `OSR-CT-01` und die `portId` `object-store-record-tenant` stehen weder in `SPEC-299` Nr. 6 noch in `SPEC-441` Nr. 9 (die Zeile `PERS-CT-19` nennt `CommandStore`, nicht `ObjectStore`); wie G-7 der Szenarien-Kennungen, aber nicht unter G-7 geführt. | `SPEC-299` Nr. 6; `SPEC-441` Nr. 9 | Plan · `Fall `OSR-CT-01` in` | nein | Kennung ohne Zeile in der Spezifikation |

## Nacharbeit (Reviewer-Ersatz)

Gelesen am Quelltext und mit Läufen, nicht als Review:

| Stelle | Ergebnis |
|---|---|
| `PostgresObjectStore.insert` und `update` | Der Vergleich `instance.tenantId != tenantId` steht nach `tx.jdbc(tenantId)` und vor jedem Statement; `jdbc` prüft allein den Geltungsraum und gibt die Verbindung, es liest und schreibt nichts (`SPEC-441` Nr. 2 g) (2)). Beide Zweige in `TENANT(A)` und `INSTALLATION` führt der Fall im Durchstich; die Mutationen an `insert` und an `update` färben ihn je rot. Der Satz ist `ScopeViolation` ohne Kennung. |
| Double (`MemoryObjectStore.checkInstance`) | Prüfung vor dem Schreiben in `insert` und `update`, Verletzung `ARGUMENT_TENANT_IGNORED` des Speichers; die Mutation färbt `ObjectStoreRecordTenantTest` rot, der Test hält `failures` auf genau `OSR-CT-01` und `errors` leer. |
| `OSR-CT-01` | Prüft `insert` und `update` je in `TENANT(A)` und `INSTALLATION`, dass nichts gespeichert wird (`find` in A und B) und das Objekt in A unverändert bleibt (Version, Historie); die Meldung nennt `B` nicht. Der Fall deckt die Zusage nach `SPEC-441` Nr. 2 g) (3) („auch in `INSTALLATION`“). |
| Anpassung der Objektspeicher-Fälle | `contractObjectWith(..., tenantId = A)` als Vorgabe, B-Datensätze tragen `tenantId = B`; an keiner Stelle wurde eine Zusicherung gelockert (die Orakel vergleichen weiter ganze Datensätze). Gelockert ist nichts, gebunden ist die Pflicht für andere Adapter aber nicht (V-1). |
| Andere Adapter | Pflicht nach Spezifikation für jeden Speicher mit Mandant im Argument; im Repo trägt sie `blf-persistence-postgresql` (Mutation belegt) und das Double, ein dritter Adapter wird durch `ObjectStoreContract.run` nicht gezwungen (V-1). |

## Befunde des Reviews (F-1 bis F-8)

| Befund | Stand | Beleg |
|---|---|---|
| F-1 (MEDIUM, `UnsupportedOperationException` mit Träger ohne Gegenstück) | im Plan ehrlich benannt, Träger fehlt weiter | Plan §3 nennt die Zeile `wave-004-kern` als nicht tragend und schlägt einen Slice vor; die KDoc von `ObjectComponent` nennt keinen Träger mehr und grenzt ab; `ObjectComponentSpecTest` hält `state.writes` leer. Slice nicht angelegt (V-4). |
| F-2 (MEDIUM, Mandant im Datensatz) | behoben, Lücke für andere Adapter bleibt | Abschnitt „Nacharbeit“; V-1. |
| F-3 (MEDIUM, Plan nach dem Code) | ehrlich benannt (kein Rewrite) | Plan §3 „Vermerk zur Reihenfolge“ sagt, dass der Abschnitt nach dem Code entstand; der Lerneintrag steht in §6; der Text darunter ist unverändert. |
| F-4 (MEDIUM, `NO_CATALOG_VERSION`) | als „Benannte Abweichung von `SPEC-001` und `SPEC-256` Nr. 2“ benannt, Träger fehlt | Plan §3; KDoc von `Accounts` nennt den Wert; `NO_CATALOG_VERSION` bleibt `''` (V-4). |
| F-5 (INFO, Risiko `ObjectPage`) | behoben | Plan §6: „entfallen“ mit Verweis. |
| F-6 (INFO, DoD-Vorbehalt) | behoben | DoD Punkt 1 nennt [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und den Stand des Belegs; Punkt 2 zählt die ausgenommenen Codes auf und verweist auf §3. |
| F-7 (INFO, Lücken bewertet) | übernommen, eine Lesart fehlt | V-5; Träger der Frage zu `OBJECT_REFERENCED` steht in `slice-149` §7. |
| F-8 (INFO, `schema_version ''` in Durchstichen) | wie F-4 | Plan §3 nennt die fünf Stellen. |

## DoD Punkt für Punkt

Kästchen setzt dieser Report nicht; „erfüllt“ heißt: am Code belegt.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1. Ports und `ObjectInstance` führen die Liste von §1; Aufrufer nachgezogen; drei Durchstiche grün | erfüllt | `Objects.kt`: `delete`, `createRelation`, `deleteRelation`, `list`, `getRelation`, `listRelations`; `ObjectCreation`/`ObjectUpdate` mit `schemaVersion?`, `relations`/`addRelations`/`removeRelations`; `ObjectDeletion`, `RelationCreation`, `RelationDeletion`, `RelationWriteResult`, `RelationQuery`, `RelationPage`; `ObjectWriteResult` mit `schemaVersion`, `relations`, `decisions`; `ObjectInstance { tenantId, id, typeId, schemaVersion, version, properties }` gleich `SPEC-001`; `ErrorCode` um `OBJECT_REFERENCED`, `RELATION_INVALID`. Alle Module übersetzen (`make gates`), Durchstiche grün auf `bdbbdc52` (siehe Läufe). |
| 2. Fälle der neuen Operationen grün gegen konformes Double, rot gegen Verletzung | erfüllt | `OCP-SC-01` bis `-16`, `OQP-SC-01` bis `-07`; `ObjectPortViolationTest` vergleicht Mengen gleich je Eintrag des Katalogs (`ContractGateTest` 247 PASS); Mutationen (Tabelle) färben rot. Die Ausnahme im Wortlaut deckt sich mit §3 „Benannt statt gebaut“. |
| 3. `make gates` grün | erfüllt | Exit 0 auf `bdbbdc52` (nicht auf dem Stand von `origin/main` `e64f784a`). |
| 4. Doku-Update | erfüllt | `docs/user/eigenen-adapter-schreiben.md` nennt die Operationen beider Ports; `docs/developer/bauen-und-testen.md` und `harness/README.md` führen die Ports in der Zeile von `make contract-test`, ohne Zahl aus dem Bestand; die Liste der `portId` in der Anwenderdokumentation nennt `object-store-record-tenant` nicht (V-1). |
| 5. Review durchgeführt, Report liegt vor | erfüllt | `2026-12-04-slice-170-review` (0 HIGH, 4 MEDIUM, 4 INFO); Nacharbeit ohne zweiten Lauf (V-3). |
| 6. Closure-Notiz mit Steering-Loop-Lerneintrag | offen | §7 steht auf „offen bis zur Closure“. |
| 7. Beobachtungs-Register fortgeschrieben | offen | kein Eintrag unter `docs/plan/planning/observations/` im Diff. |
| 8. Risiken aus §6 mit Ausgang | offen | das Risiko `ObjectPage` steht auf „entfallen“; das Risiko der Aufrufer steht auf „bei Closure“ (gemessen: Bau und Gates grün); der Lerneintrag steht dort als Risiko-Spiegel. |
| 9. Paarungen (Anker · Folge-Slice · Register) | offen | Folge-Slices für `ObjectComponent` und `ObjectWriter` nicht angelegt (V-4). |

## Plan gegen Code

| Plan §3 | Code |
|---|---|
| `blf-api` (`Objects.kt`, `Errors.kt`) | stimmt. |
| `blf-engine` (`ObjectComponent`, `Evaluator`, `RecalculationScheduler`); neue Operationen enden mit `UnsupportedOperationException`; `schemaVersion` aus dem Snapshot, fremde mit `UNSUPPORTED_CONTRACT_VERSION` | stimmt; `create` und `update` weisen Relationen im Command nach der Prüfung der Form, vor jedem Schreiben ab (`ObjectComponentSpecTest`). |
| `PostgresStores.kt`: Spalte `schema_version`, Mandantenprüfung in `insert` und `update` | stimmt; Mutationen belegen die Fälle. |
| Referenzanwendung, IAM-Module (mechanisch, `NO_CATALOG_VERSION`) | stimmt; `Accounts` trägt den Wert und die KDoc nennt ihn. |
| `blf-testing`: acht Dateien Szenarien, Fixture und Support, `ObjectStoreRecordTenantContract`, Nachzug der Verträge | stimmt. |
| Testdouble, Katalog, `ObjectPortViolationTest`, `ContractGateTest`, `ObjectStoreRecordTenantTest` | stimmt. |
| `harness/README.md`, `docs/developer/bauen-und-testen.md`, `docs/user/eigenen-adapter-schreiben.md` | stimmt. |
| Nicht im Plan, aber im Diff | nichts außer dem Review-Report; der Diff ändert keine Datei unter `spec/`. |
| „Ausdrücklich NICHT“ (`ObjectStore`/`RelationStore`-Fälle, `SchemaQueryPort`, Umsetzung im Kern, Verträge der Komponente, REST) | nichts davon im Diff; die Änderungen an `ObjectStore`-Fällen sind der Nachzug von `ObjectInstance` und der eine Fall `OSR-CT-01`. |
| „Benannt statt gebaut“ | die DoD sagt nichts davon zu (Punkt 2 nennt die Ausnahme); G-1 bis G-6 stehen ohne Fall, wie der Plan sagt. |
| Plan-nach-Code | im Plan benannt (F-3), kein Rewrite; der Plan nennt die Reihenfolge ehrlich. |

## Spezifikation gegen Code

`SPEC-440` Nr. 1 (Signaturen und Typen), Nr. 2 a) bis g) (Versionen, Relationen, `schemaVersion`), Nr. 3 (Codes,
soweit der Port sie allein beantwortet), Nr. 4 b) und c) (Auflisten nach Kennung, `listRelations` nach `relationId`,
nicht lesbares Ende), Nr. 6 (nicht Gegenstand); `SPEC-001` (Felder des `ObjectInstance`); `SPEC-441` Nr. 2 g) (3)
(Mandant im Argument, auch in `INSTALLATION`, `ScopeViolation` ohne Kennung vor jedem Zugriff) und Nr. 4 e) (Ordnung
nach der vorzeichenlosen Folge); `SPEC-383` Nr. 3 (Fälle des Löschens und der Relationen); `SPEC-299` Nr. 2 d) und
Nr. 6: Szenarien, Double,
Adapter und KDoc stimmen mit den Stellen überein; Abweichungen sind `SPEC-001`/`SPEC-256` Nr. 2 (`schemaVersion` leer
bei `account`, benannt, V-4) und die Bindung des Pflichtfalls an den Einstieg des Ports (V-1, V-6).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund — in den hinzugefügten Kotlin-Zeilen kein Konjunktiv über eine verworfene Alternative, kein Verweis auf Review-Befund, Slice oder Welle; die KDoc von `ObjectComponent` und `Accounts` sagt den Zustand. |
| Suppression (`AGENTS.md` §3.2) | geprüft, ohne Befund. |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund — `make gates` ändert nach dem Lauf keine Datei unter `stempel/`; `make stempel-check` Exit 0; der Nacharbeits-Commit enthält keinen Stempel. |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund — die Zeile von `make contract-test` in `harness/README.md` nennt keine Zahl aus dem Bestand; die Zahlen dieses Reports stammen aus den hier gefahrenen Läufen. |
| Konfliktmarker | geprüft, ohne Befund — kein `<<<<<<<` außerhalb von `.harness/baseline`. |
| Decken-Regel (`AGENTS.md` §3.4) | geprüft, ohne Befund — keine Commit-Nachricht des Zweigs gegenüber `origin/main` nennt eine `SPEC-*`- oder `ARC-*`-Kennung; der Diff ändert keine Spec-Datei. |
| Zeilenlänge | Befund V-2 (eine Zeile mit 122 Zeichen); sonst keine hinzugefügte Kotlin- oder SQL-Zeile über 120. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Pflichtfall außerhalb des Einstiegs seines Ports · Zeile über der Grenze · Nacharbeit
zu einem MEDIUM ohne zweiten Lauf · Träger-Vorschlag ohne Slice · Lesart ohne Lücken-Eintrag · Kennung ohne Zeile in
der Spezifikation

## Verdikt

**Merge-blockierend:** nein für Code und Plan — DoD Punkte 1 bis 5 sind am Code belegt, `make gates` und die drei
Durchstiche sind auf `bdbbdc52` grün, sechs Mutationen werden gefangen. V-1 braucht vor der Closure einen Träger (Zeile
in `SPEC-441` Nr. 9 oder `SPEC-299` Nr. 6 durch den Architect, oder der Fall wandert in die Liste von `object-store`);
V-2 behebt eine Zeile. Die Punkte 6 bis 9 der DoD sind Closure-Pflichten und stehen aus, sie sind keine Verletzung;
zwei Folge-Slices (V-4) sind dafür anzulegen. Der Beleg gilt für `bdbbdc52`; vor dem Merge in den Hauptzweig bringt der
Lauf `origin/main` (jetzt `e64f784a`) in den Zweig und fährt `make gates` neu (`AGENTS.md` §6, Belege mit Commit).

**Übergabe:** an den Planner (V-4, V-5, V-6, zwei anzulegende Slices); V-1 und V-6 an den Architect (Zeile in der
Spezifikation oder Einstieg des Ports); V-2 an den Implementer. Die Closure-Notiz nennt die Klassen aus Review und
Verifikation. Dieser Report ist ein Lauf-Beleg und setzt kein Kästchen der DoD.
