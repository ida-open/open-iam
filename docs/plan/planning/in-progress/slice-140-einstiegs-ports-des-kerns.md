# Slice slice-140: Einstiegs-Ports des Kerns: `BusinessLogicRuntime`, `FrameworkLifecycle`, Katalog, Neuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung);
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Scope);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-033` · `SPEC-025` · `SPEC-428` · `SPEC-336` · `SPEC-489` · `SPEC-357` · `SPEC-403` ·
`SPEC-440` · `SPEC-486` · `SPEC-279`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-140

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Driving Ports, über die Anwendung und Adapter den Kern aufrufen, stehen nach der Spezifikation: neu
`BusinessLogicRuntime`, `FrameworkLifecycle` mit `InitializationParticipant`, `AllowlistPort`, `RecalculationJobPort`,
`OperatorBindingPort` und `UndeterminedValuePort`; `ObjectCommandPort`, `ObjectQueryPort` und `RuleCatalogPort` sind
gegen `SPEC-440` bzw. `SPEC-041` gelesen. `BackgroundWorkPort` stimmt bei der Planung mit `SPEC-486` überein (Menge der
Arbeiten und Signatur) und bleibt. Die Contract-Szenarien der Driving Ports stehen, soweit ihr Abschnitt sie nennt
(`SPEC-486` Nr. 4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung der Ports in `blf-engine`, `blf-catalog`, `blf-security` — `wave-004-kern`.
- `SchemaQueryPort` — `slice-145`, weil er an Typregistratur und Snapshot hängt.
- Remote-Transport und REST-Adapter — Komposition, `wave-007-kompositionen`.
- `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1) — `slice-142`, weil `ISO-09` die Mandantenverwaltung und die Liste der
  Mandanten aufruft; die Szenarien dieses Slice laufen ohne sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die sechs neuen Ports stehen mit den Typen ihrer Signaturen (`BusinessLogicRuntime` mit den Typen aus
      `SPEC-025` und `SPEC-456`); `InitializationParticipant` ist benannt statt gebaut (§3, G-1); die vier vorhandenen
      Ports sind gegen die Spezifikation abgeglichen, jede Abweichung behoben oder benannt.
- [x] Die Contract-Szenarien nach `SPEC-486` Nr. 4 (kein Fälliges, Gruppe mit Rest, zwei gleichzeitige Aufrufe,
      gesperrter Mandant, fremde Arbeit, `ALL_TENANTS`) und die Szenarien der übrigen Ports dieses Slice, soweit ihr
      Abschnitt sie nennt, laufen im Gerüst von `slice-134` gegen ein Double, rot unter Mutation.
- [x] Kein Aufrufer ist nachzuziehen (§3, keine Signaturänderung); `make durchstich` grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` | neu | sechs Dateien: Runtime (`BusinessLogicRuntime` mit den Typen aus `SPEC-025`, `SPEC-456`, `SPEC-461` Nr. 5), Lifecycle (`FrameworkLifecycle`, `InitializationFailed`), Allowlist, Neuberechnungsaufträge, Betreiberbindung, unbestimmte Werte; `ErrorCode` um die Codes der sechs Ports ergänzt, `BlfException` wird `open` |
| `blf/ports/blf-api/src/test` | neu | Fälle der Typen mit Form oder Verbergen: Grenzen von `restoreId`, `toString` der Vorschau |
| `blf/testing/blf-testing/src/main` | neu | Szenarien von `BackgroundWorkPort`, `RecalculationJobPort` und `FrameworkLifecycle` mit je einer Fixture-Schnittstelle |
| `blf/testing/blf-testing/src/test` | neu | Testdoubles (`memory/`), eigener Katalog `EntryDefect`, Einstieg `EntryMemoryContracts`, `EntryViolationTest`; `ContractGateTest` nimmt die Ports in Bericht und Liste der Kennungen auf (zwei Stellen) |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die neuen Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |
| Aufrufer in Kern und `referenzanwendung` | keine Änderung | die drei vorhandenen Ports behalten ihre Signatur (siehe Abgleich); es gibt keinen Aufrufer nachzuziehen |
| `blf-model`, `blf-engine`, `blf-catalog`, `blf-security` | keine Änderung | Umsetzung der Ports ist `wave-004-kern` (§1) |

**Gemessen vor dem Code (Bestand und Spezifikation):** `blf-api` führt keinen der sechs neuen Ports; `AllowlistEntry`
liegt in `Rules.kt`, `RuleVersion` und `RecalculationStatus` in `Persistence.kt`, `Actor` in `Audit.kt`, `Durability` in
`Messaging.kt`, `ObjectPage` fehlt. Die geschlossene Liste (`SPEC-279` Nr. 1) nennt alle neun Ports; `.a-check.yml`
bindet ihre Deklaration an `blf-api`.

**Abgleich der vier vorhandenen Ports gegen die Spezifikation** (jede Abweichung behoben oder benannt; die Deklaration
bleibt, weil `blf-engine` sie umsetzt und die Umsetzung weiterer Operationen `wave-004-kern` ist, ein Default-Rumpf
wäre ein Ersatz des Pflichtvertrags):

| Port | Ergebnis |
|---|---|
| `BackgroundWorkPort` | stimmt mit `SPEC-486` überein: zwölf Arbeiten, `WorkScope` mit den drei Armen, `WorkResult { processed, more }`, ohne Sicherheitskontext; keine Änderung |
| `RuleCatalogPort` | stimmt mit `SPEC-041` g) und `SPEC-463` Nr. 7 überein (`submit`, `activate`; `author?` und `approver?`); keine Änderung |
| `ObjectCommandPort` | weicht ab (benannt, Träger siehe unten): `delete`, `createRelation`, `deleteRelation` fehlen; `ObjectCreation` ohne `schemaVersion?` und `relations[]`, `ObjectUpdate` ohne `schemaVersion?`, `addRelations[]`, `removeRelations[]`; `ObjectDeletion`, `RelationCreation`, `RelationDeletion`, `RelationWriteResult` fehlen; `ObjectWriteResult` ohne `schemaVersion`, `relations[]`, `decisions[]` |
| `ObjectQueryPort` | weicht ab (benannt): `list`, `getRelation`, `listRelations` fehlen, `RelationQuery` und `RelationPage` fehlen; `ObjectPage` entsteht in diesem Slice für `findByAttribute` |
| `ObjectInstance` (`SPEC-001`) | weicht ab (benannt): Feld `objectId` statt `id`, ohne `tenantId` und `schemaVersion` |

**Gebaut — Ports und Typen der Signaturen:**

| Port | Spezifikation | Typen |
|---|---|---|
| `BusinessLogicRuntime` | `SPEC-025`, `SPEC-456`, `SPEC-461` Nr. 5, `SPEC-029` | `ValidationRequest` und `-Result`, `EvaluationRequest` und `-Result`, `DecisionTrace`, `Effect`, `DependencyRequest` und `DependencyGraph`, `AttributeQuery`, `ObjectPage` |
| `FrameworkLifecycle` | `SPEC-428` Nr. 1 | `InitializationRequest`, `RestoreNotice`, `DeliveryReturn`, `BrokerConsumers`, `InitializationReport`, `ShutdownReport`, `LifecycleState`, `InitializationFailed` |
| `AllowlistPort` | `SPEC-336` Nr. 1 | `AllowlistState` (`AllowlistEntry` liegt vor) |
| `RecalculationJobPort` | `SPEC-489` | `RecalculationJobFilter`, `-View`, `-Page` |
| `OperatorBindingPort` | `SPEC-357` Nr. 1 | `OperatorBinding` samt `Endpoint` und `SingleHolder` |
| `UndeterminedValuePort` | `SPEC-403` Nr. 1 | `UndeterminedPage`, `UndeterminedPreview` |

**Gebaut — Szenarien (Fixture-Kennung, `portId`):** Die Szenarien laufen gegen ein Testdouble in `blf-testing/src/test`
(die DoD legt das fest; `SPEC-102` nennt keine, Lücke G-7). Eine Verletzung je Zusage in eigenem Katalog `EntryDefect`
(Vorbild `PolicyDefect`, `PseudonymDefect`), je Fall mindestens eine Verletzung, die ihn und nur die Fälle rot färbt,
die dieselbe Zusage prüfen.

| `portId` | Szenarien | Quelle |
|---|---|---|
| `background-work` | `BGW-SC-01` kein Fälliges, `-02` Gruppe mit Rest (Grenze: genau die Gruppengröße, eine mehr), `-03` zwei Aufrufe auf dieselbe Gruppe, der zweite während der erste sie hält (Haltepunkt der Fixture), `-04` gesperrter Mandant: je geführter Arbeit ruht sie oder läuft weiter nach `SPEC-301` Nr. 6 a), `-05` fremde Arbeit und fremder Geltungsraum, `-06` `ALL_TENANTS` mit gesperrtem und gelöschtem Mandanten, `-07` Ausfall eines Mandanten (`SPEC-486` Nr. 1 b)), `-08` vor `READY`, `-09` unbekannter und gelöschter Mandant; je Umsetzung über `ownedWork` der Fixture, `BackgroundWorkOwnershipTest` fährt sie für `blf-engine`, `blf-process` und `blf-security` | `SPEC-486` Nr. 1, 3 und 4 |
| `recalculation-job` | `RJP-SC-01` Seiten und Reihenfolge, `-02` `limit` (Ränder), `-03` Filter zugleich, `-04` nicht lesbare Aufträge und `restrictedToReadable`, `-05` Berechtigung vor Zustand, `-06` fremde und unbekannte Kennung, `-07` Zustand, `-08` `commandId` (Wiederholung, Konflikt, Unabhängigkeit), `-09` Form der `commandId`, `-10` vor `READY`, `-11` gesperrter und gelöschter Mandant | `SPEC-489` Nr. 1 bis 4; `E2E-038`, `SEC-93`, `SEC-100` am Port |
| `framework-lifecycle` | `FLC-SC-01` vor `initialize`, `-02` Bericht und `READY`, `-03` andere Anfrage nach `READY`, `-04` Fehler und erneuter Aufruf, `-05` `shutdown` mit offener Arbeit, `-06` `shutdown` ohne offene Arbeit, `-07` Aufruf während `INITIALIZING`, `-08` Bericht nennt `restoreId` und Verbraucher | `SPEC-428` Nr. 2, 4, 5, 7; `E2E-028` am Port |

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- `InitializationParticipant`: `SPEC-428` Nr. 1 nennt den Vertrag mit vier Aufgaben in Prosa und, für den OIDC-Adapter,
  `issuerKeyPolicies()` und `issuerKeyPoliciesRecorded()`, ohne Operation, Parameter und Rückgabe; der Typ wird nicht
  deklariert (Lücke G-1). Die erste Zeile der DoD gilt ohne ihn.
- `InitializationReport.auditVerification`: sein Typ `ChainVerification` (`SPEC-482` Nr. 4) gehört zum Audit-Port
  (Lücke G-2, Träger `slice-136`).
- Szenarien von `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort` und `UndeterminedValuePort`:
  `SPEC-299` Nr. 2 b) verlangt sie je Driving Port, und `OWN-ADAPTER-02` nennt die von `BusinessLogicRuntime`; die
  Abschnitte `SPEC-025`, `SPEC-336`, `SPEC-357`, `SPEC-403` führen keine. Träger: `slice-171` (die Szenarien dieser vier
  Ports einschließlich `OWN-ADAPTER-02`); `REG-E2E-017` (`analyzeDependencies`) braucht die Regelsprache
  (`wave-004-kern`).
- Fehler nach `SPEC-489` Nr. 4 `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und `PERSISTENCE_UNAVAILABLE`: ohne Fall,
  Teil-Vermerk von `RJP-SC-nn`; sie brauchen die Fehlerinjektion der Policy und der Datenhaltung (`wave-004-kern`).
- Engine-Anteile von `E2E-028`, `E2E-029`, `E2E-038`, `E2E-050`, `E2E-051`, `E2E-052`, `SEC-70`, `SEC-93` bis `SEC-101`:
  Auslösung der Neuberechnung, Audit-Ereignisse, Restore, Broker; sie hängen an der Umsetzung (`wave-004-kern`).
  Die Szenarien tragen Teil-Vermerke.
- `ISO-08` und `ISO-09`: `slice-142` (§1).
- Die Umsetzung aller Ports: `wave-004-kern`.
- Die Abweichungen von `ObjectCommandPort`, `ObjectQueryPort` und `ObjectInstance` (Abgleich oben): Träger:
  `slice-170` (vor `slice-147`), der die fehlenden Operationen und Typen nach `SPEC-440` Nr. 1 und `SPEC-001`
  deklariert; `slice-147` legt sonst den Teilstand des Signaturstands ab.

**Spec-Lücken (nicht erfunden; gewählte Form; Träger-Vorschlag nur bei G-1, G-2, G-7, G-8, die übrigen in §7):**

- G-1 `InitializationParticipant` (Operationen und Typen). Vorschlag: Änderung von `SPEC-428` Nr. 1 durch den Architect,
  danach `slice-172`, der den Typ deklariert; Module und Adapter, die an der
  Initialisierung teilnehmen (`SPEC-428` Nr. 1), brauchen ihn.
- G-2 `ChainVerification` im Bericht: `slice-136` deklariert `AuditVerifier` mit dem Typ, nennt aber
  `InitializationReport.auditVerification` nicht. Die Zeile steht in `slice-136`; der Bericht trägt das Feld danach.
- G-3 `RestoreNotice.lastKnownSequences`: Elementform nicht genannt (gewählt: `Map<String, Long>`, Schlüssel
  `tenantId`).
- G-4 `InitializationReport`: Elementtypen von `unreachable[]` (gewählt `List<String>`, Namen der Ports), `value` und
  `defaultValue` von `tlsDeviations` und `scope` (gewählt `String`), `pendingArchiveEntries` (gewählt `Long`);
  `Endpoint.port` (gewählt `Int`) und `ShutdownReport.unfinished` (gewählt `Int`) nennt die Spezifikation ohne Typ.
- G-5 `InitializationFailed.code`: die Codes `…_CONFIGURATION_INVALID` nennt `SPEC-428` Nr. 3 a) offen; `ErrorCode`
  führt die Codes, die der Abschnitt namentlich nennt.
- G-6 `OperatorBinding`: Elementtypen von `technicalAccounts[]` und `workloadIdentity` (gewählt `String`), Verhältnis
  von `apply(tenantId, …)` zu `OperatorBinding.tenantId` (Abweisung bei Abweichung ohne Code), Elementform von
  `secretRefs` (gewählt: `SecretRef` aus `Secrets.kt`).
- G-7 `SPEC-102` und `SPEC-299` Nr. 2 b) legen keine Kennung (`portId`, Fixture-Kennung) der Szenarien der Driving Ports
  fest: gewählt `background-work` und `BGW-SC-nn`, `recalculation-job` und `RJP-SC-nn`, `framework-lifecycle` und
  `FLC-SC-nn`. Vorschlag: Zeilen in `SPEC-299` Nr. 6.
- G-8 `RecalculationJobPort`: Form des Cursors (gewählt `String`); `RecalculationStatus` führt `DISCARDED` nicht
  (`SPEC-004` a)); `Persistence.kt` gehört `slice-135`: Sicht und Filter können `DISCARDED` nicht nennen,
  `RECALCULATION_JOB_STATE_INVALID` „auch ein verworfener“ ist ohne Fall (Teil-Vermerk). `DISCARDED` steht
  im Plan von `slice-150` (Neuberechnungsspeicher).
- G-9 `UndeterminedPreview.previewDigest`: Kodierung nicht genannt (gewählt `String`); `blockVersion` (gewählt `Long`);
  `value` ist nullbar (Lesart von `SPEC-461` Nr. 2: fehlt `value`, ist das Attribut nicht gesetzt).
- G-10 `ValidationResult.schemaViolations[].code`: Menge der Codes nicht genannt (gewählt `String`).
- G-12 `WorkResult.more` im gesperrten Mandanten (`SPEC-486` Nr. 1 nennt allein `processed` 0): das Szenario prüft
  `more` dort nicht (echte Lücke). Welche Arbeit ruht, legt `SPEC-301` Nr. 6 a) fest: Neuberechnung samt Nachholen und
  Aktivierung, Prozesse und Läufe der Pseudonymisierung ruhen; Zustellung bestätigter Ereignisse, Entfernen
  abgelaufener Zeilen und abgelaufener erwarteter Ereignisse laufen weiter. `EVENT_PROCESSING` und `AUDIT_CHECKPOINT`
  nennt der Absatz nicht; `BGW-SC-04` prüft sie nicht. Ungeprüft bleibt auch `SPEC-301` Nr. 7 b) (für einen Mandanten
  mit `erasureStartedAt` keine Zustellung): Das Szenario legt `DELETION_PENDING` ohne `erasureStartedAt` an und verlangt
  dort die Zustellung. Der Teil-Vermerk von `BGW-SC-04` nennt beides.
- G-13 Form von `RestoreNotice.restoreId` (`SPEC-428` Nr. 6): Die Spezifikation nennt keinen Code für eine ungültige
  Angabe; der Typ weist sie mit `IllegalArgumentException` ab, die Komposition sieht den Fehler vor `initialize`.
- G-14 Art der Ausnahme bei `INITIALIZATION_STATE_INVALID` (`SPEC-428` Nr. 5): gewählt `BlfException` ohne Änderung von
  `state` (nicht `InitializationFailed`, das Nr. 4 den Schritten zuordnet); `FLC-SC-03`, `-05`, `-07` prüfen `state`.

**Grenzen mit Fall:** Gruppengröße (genau eine Gruppe, eine mehr; eine weniger und eine mehr bearbeitet), `limit`
(1, 1000, 0, 1001, -1, ohne Angabe), `commandId` (1, 128, 0 und 129 Zeichen, Zeichenmenge), `restoreId` (1, 64, 0 und
65 Zeichen, Zeichenmenge). Je Grenze trägt `EntryDefect` die Verletzung am Rand; für `restoreId` fährt der Lauf die
Mutation des Ausdrucks (Bericht). Zweiter Aussteller und zweiter Mandant: `RJP-SC-08` (`commandId` je
`(issuer, principalId)` und Mandant unabhängig), `RJP-SC-06` (Auftrag eines anderen Mandanten, gleiche Objektkennung),
`BGW-SC-02` (Einheit des Mandanten B bleibt).

**Rollen der Fabrikmittel (Aufbau der Fälle, `SPEC-299` Nr. 2 d)):** je Driving Port ein `...Fixture` für den Zustand,
den der Port nicht herstellt (fällige Arbeit, Mandanten, Aufträge, Principals, Ausfall, Initialisierungsfehler).

**Gelesen wurden (nicht geändert):** `SPEC-001`, `SPEC-004`, `SPEC-025`, `SPEC-029`, `SPEC-033`, `SPEC-041`, `SPEC-102`,
`SPEC-279` Nr. 1, `SPEC-288`, `SPEC-299`, `SPEC-300` Nr. 2 und 3, `SPEC-301` Nr. 6 und 7, `SPEC-336`, `SPEC-357`,
`SPEC-358` Nr. 1, `SPEC-403`, `SPEC-428`, `SPEC-440` Nr. 1 bis 4, `SPEC-443` Nr. 1 bis 5, `SPEC-456`, `SPEC-461` Nr. 5,
`SPEC-482` Nr. 4, `SPEC-486`, `SPEC-489`. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), und kein Slice, der
dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** entfallen; der Slice blieb bei drei Liefer-Punkten,
  und die Klasse führt die Abweisung `POLICY_CHANGE_CHECK_EFFORT` einer Änderung großer Reichweite, die dieser
  Slice nicht berührt (die Zeile verwechselte sie mit der Größe des Slice); kein Auftreten, keine Datei im Register.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten; benannt sind G-1 bis G-10, G-12 bis G-14 (§3) und V-4 der Verifikation, mit
  Träger `slice-172` (G-1), `slice-136` (G-2), `slice-150` (G-8) und `slice-173` (alle übrigen).
- `SPEC-102` nennt keine Szenarien je Driving Port; ob die Szenarien gegen ein Referenz-Double der Umsetzung laufen
  oder erst mit ihr, ist nicht festgelegt — der Architect entscheidet vor dem Code, sonst Spec-Lücke — **Ausgang:**
  eingetreten; der Architect hat vor dem Code nichts entschieden, die Szenarien laufen gegen ein Double in
  `blf-testing/src/test` (DoD), die Kennungen sind Lücke G-7 (Träger `slice-173`); die Szenarien der vier Ports ohne
  Abschnitt-Szenarien trägt `slice-171`.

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

- **Gegenstand:** geliefert, wie §2 ihn nennt (Zeilen 1 bis 6); benannt statt gebaut und im Plan §3 geführt, ohne dass
  eine DoD-Zeile sie zusagt, sind `InitializationParticipant` (`slice-172`), die Objekt-Ports (`slice-170`), die
  Szenarien von `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort`, `UndeterminedValuePort` und
  `OWN-ADAPTER-02` (`slice-171`), `InitializationReport.auditVerification` (`slice-136`), `DISCARDED` in
  `RecalculationStatus` (`slice-150`) und die Lücken G-3 bis G-7, G-9, G-10, G-12 bis G-14 samt V-4 (`slice-173`).
  Die Haken stehen für den gelieferten Teil, nicht für diese Posten.
- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Das Review fand kein HIGH, zehn MEDIUM und fünf INFO, die Verifikation kein HIGH, ein MEDIUM, vier LOW und zwei
  INFO; vier Mutationen des Doubles (zwei davon die des Reviews, damals unentdeckt) und drei des `restoreId`-Ausdrucks
  färbten Fälle rot, `BGW-SC-03` blieb in fünf Läufen von `EntryViolationTest` unter Last grün. Beleg auf dem
  Merge-Stand mit `origin/main` (`2f044750`): `make gates` Exit 0 auf `a0c3f6ae` (`contract-test`: 197 Fälle `PASS`, 0
  `FAIL`; `solid-check` und `d-check` ohne Befund; Stempel des Laufs in `7f633399`); `make durchstich`, `make
  durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf `7f633399`, dem Stand mit allen Dateien außer
  dieser Closure, die allein Markdown unter `docs/` ändert. Der Umbruch der Kotlin-Zeile (V-3) und der Text des
  Teil-Vermerks von `BGW-SC-04` (V-5) ändern kein Verhalten; die Durchstiche liefen einmal auf dem Merge-Stand, der
  beide trägt. Der Beleg gilt für den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Der Plan führte fünf Träger als „Vorschlag für den Planner“, und kein Slice trug
  sie (V-1; Review F-4, F-6, F-7); die Closure legt `slice-170` bis `slice-173` an und nimmt je eine Zeile in
  `slice-136` (G-2) und `slice-150` (G-8) auf. Behoben in der Closure: V-2 (Überschrift der Lücken sagt, wo ein Träger
  steht), V-3 (Umbruch), V-5 (Teil-Vermerk von `BGW-SC-04` nennt das Ruhen von `EVENT_PROCESSING` und
  `AUDIT_CHECKPOINT` und `SPEC-301` Nr. 7 b) als ungeprüft; im Plan und im Text des Testkits), V-7 (Läufe auf dem
  Merge-Stand). Als Frage an den Architect, nicht als Fall: V-4 und V-6 (Träger `slice-173`). Berichte:
  [Review](../../../reviews/2026-12-04-slice-140-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-140-verifikation.md). Die Nummern `slice-170` bis `slice-173`
  stammen aus dem Block, den die Roadmap am 2026-12-03 für Slices der Lastenheft-Änderung ab `slice-170` vorsah; deren
  Nummern beginnen nun bei `slice-174` (Drift-Log).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Ein Punkt, den der
  Plan als „benannt statt gebaut“ führt, nennt in §3 einen Träger mit Kennung — oder „neu anzulegen“ mit Gegenstand und
  Start-Trigger, und die Closure legt ihn an, bevor die Verifikation schließt; „Vorschlag für den Planner“ ist kein
  Träger. Und der Teil-Vermerk eines Szenarios nennt jede Stelle seines Abschnitts, die es nicht prüft (beim Lesen des
  Absatzes Satz für Satz, auch `SPEC-301` Nr. 7 b) neben Nr. 6 a)). Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`. Klassen dieses Laufs ohne Eintrag im Register („Überschrift sagt mehr als die Liste“: V-2; „Teil-Vermerk
  nennt nicht alle ungeprüften Stellen“: V-5; „Lückenliste enthält Lesarten, die die Spezifikation trägt“: F-13;
  „Fehlerfälle eines neuen Ports ohne Fall und ohne Vermerk“: F-9; „Textform nennt Werte“: F-15; „Zusage der
  Spezifikation als ‚nennt keine‘ geführt“: F-4): Die Closure hat kein Verzeichnis angelegt, die Frage nach der
  Aufnahme liegt beim Menschen.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-140.md` in
  `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-3, F-9, V-6), `BEO-ALL/dod-sagt-ungebautes-zu` (F-5, F-12),
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-4, F-6, F-7, V-1), `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (V-3),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-8), `BEO-ALL/plan-tabelle-neben-dem-code` (F-11),
  `BEO-ALL/flackernder-fall-unter-last` (F-1), `BEO-ALL/randwert-ohne-fall` (F-10) und
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-7); kein Eintrag neu angelegt, `BEO-ALL/flackernder-fall-unter-last`
  steht auf `offen`, die übrigen auf `verkörpert`.
- **Folge-Slices:** In `wave-002-ports`, alle vor `slice-147`, in `open/`: `slice-170` (fehlende Operationen und Typen
  von `ObjectCommandPort`, `ObjectQueryPort` und `ObjectInstance`), `slice-171` (Szenarien der Driving Ports ohne
  Träger, `OWN-ADAPTER-02`), `slice-172` (`InitializationParticipant`; Start: Architect ändert `SPEC-428` Nr. 1) und
  `slice-173` (Lücken der Einstiegs-Ports: Architect-Entscheid, danach Fälle; Start: die Spezifikation schließt die
  Lücken). Zeilen in bestehenden Slices: `slice-136` (G-2) und `slice-150` (G-8). Geprüft: `slice-147`, `slice-149` und
  `slice-142` tragen keine der Lücken.
- **Risiken aus §6:** je ein Ausgang, siehe dort (entfallen · eingetreten · eingetreten).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
