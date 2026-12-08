# Slice slice-171: Szenarien der Driving Ports ohne Träger und `OWN-ADAPTER-02`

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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-025` · `SPEC-456` · `SPEC-336` · `SPEC-357` · `SPEC-403` · `SPEC-102` ·
`SPEC-279` · `SPEC-238` · `SPEC-443` · `SPEC-300` · `SPEC-348` · `SPEC-302`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-171`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Driving Ports `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort` und
`UndeterminedValuePort` führen Contract-Szenarien im Testkit `blf-testing`, die gegen ein Testdouble laufen und unter
Mutation rot werden; und die Orakel von `OWN-ADAPTER-02` (`SPEC-299` Nr. 5) stehen: Ein Double für
`BusinessLogicRuntime` besteht alle Szenarien vertragskonform und fällt mit eingespielter Abweichung des Ergebnisses im
betroffenen Szenario. Das Testprojekt mit nur veröffentlichten Artefakten, das `SPEC-299` Nr. 5 dafür nennt, ist
benannt statt gebaut (§3).

`SPEC-299` Nr. 2 b) verlangt die Szenarien je Driving Port, und die Abschnitte `SPEC-025`, `SPEC-336`, `SPEC-357` und
`SPEC-403` nennen keine; `slice-140` baut die Szenarien der übrigen Driving Ports (`BackgroundWorkPort`,
`RecalculationJobPort`, `FrameworkLifecycle`) und führt diese vier als „benannt statt gebaut, kein Träger“. Der
Slice leitet die Szenarien aus Wirkung und Fehlern des jeweiligen Abschnitts ab, nach dem Muster von `slice-140`
(Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port, Katalog der Verletzungen je Zusage); Kennungen, die die
Spezifikation nicht festlegt, wählt der Plan und nennt sie als Lücke (Träger: `slice-173`, G-7).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `REG-E2E-017` (`analyzeDependencies`) — braucht die Regelsprache, `wave-004-kern`; der Port liefert sie erst mit
  der Umsetzung.
- `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1) — `slice-152`, weil `ISO-09` die Mandantenverwaltung aufruft.
- Umsetzung der vier Ports in `blf-engine`, `blf-catalog`, `blf-security` — `wave-004-kern`.
- Szenarien von `BackgroundWorkPort`, `RecalculationJobPort` und `FrameworkLifecycle` — `slice-140`.
- Das Testprojekt von `OWN-ADAPTER-02` mit nur veröffentlichten Artefakten als Abhängigkeit — braucht einen eigenen
  Aufbau außerhalb von `blf-testing` und das Inventar, das `OWN-ADAPTER-03` prüft; Träger `slice-147` (§3).
- Die Formen, die `slice-173` an den Architect gibt (`OperatorBinding`, `UndeterminedPreview`, `ValidationResult`):
  der Slice fragt sie nicht ab, wo die Spezifikation sie nicht nennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Port ein Satz Szenarien mit Fixture-Kennung und `portId`, im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine, die es färbt;
      Kopplungen über den Aufbau sind erlaubt und im KDoc von `DrivingViolationTest` geführt; sechs Szenarien haben
      keine eigene Verletzung: `ALW-SC-02`, `-09`,
      `OBP-SC-07`, `-09`, `UVP-SC-04`, `-05`); ein Teil, den die Szenarien nicht prüfen, steht als Teil-Vermerk.
- [x] Orakel von `OWN-ADAPTER-02`: Das Testdouble von `BusinessLogicRuntime` besteht vertragskonform alle Szenarien,
      und jede eingespielte Abweichung des Ergebnisses färbt das betroffene Szenario rot; das Testprojekt mit nur
      veröffentlichten Artefakten ist benannt statt gebaut (§3, Träger `slice-147`).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/testing/blf-testing/src/main` | neu | Fixture-Schnittstellen und Szenarien der vier Ports: `RuntimeFixture`, `RuntimeSupport`, `RuntimeScenarios`, `RuntimeReadScenarios`, `AllowlistScenarios`, `OperatorBindingScenarios`, `UndeterminedValueScenarios`, `UndeterminedConfirmScenarios` |
| `blf/testing/blf-testing/src/test` | neu | Testdoubles (`memory/MemoryRuntime`, `MemoryAllowlist`, `MemoryOperatorBindings`, `MemoryUndeterminedValues`), Katalog `memory/DrivingDefect`, Einstieg `DrivingMemoryContracts`, Prüfung der Verletzungen `DrivingViolationTest`; `ContractGateTest` nimmt die Ports in Bericht und Liste der Kennungen auf (zwei Stellen) |
| `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die vier Ports |
| `harness/README.md` | update | Zeile von `make contract-test` bleibt (nennt keine Ports); der Absatz „Nicht behauptet“ nennt, was die Szenarien der vier Ports ungeprüft lassen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |
| `blf-api`, `spec/` | keine Änderung | die Signaturen der vier Ports bleiben; der Diff ändert keine Stelle der Spezifikation |

**Gemessen vor dem Code:** Der Slice liegt in `in-progress/` (Anspruch auf `main`), `slice-140` in `done/`; `slice-163`
und `slice-177` in `in-progress/` ändern in `blf-testing` die Dateien ihrer Ports und mit diesem Slice allein
`ContractGateTest.kt` (die Liste der Kennungen). `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort` und
`UndeterminedValuePort` liegen in `blf-api` mit den Typen aus `slice-140`; `blf-testing` führt für sie keine Datei.
`ErrorCode` kennt `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED` nicht
(Lücke G-171-7). `slice-147` (in `open/`) nennt `OWN-ADAPTER-02` in seinem Ziel; dieser Slice geht ihm voraus.

**Gebaut — Szenarien (Fixture-Kennung, `portId`):** Die Szenarien laufen gegen ein Testdouble in `blf-testing/src/test`
(wie `slice-140`; `SPEC-102` nennt keine, Lücke G-7). Eine Verletzung je Zusage im Katalog `DrivingDefect`, je Szenario
mindestens eine, die es und nur die Szenarien färbt, die dieselbe Zusage prüfen oder deren Aufbau die Operation ruft
(`DrivingViolationTest` hält die Mengengleichheit je Verletzung). Die Szenarien stehen im Bericht mit Teil-Vermerk, was
sie nicht prüfen.

| `portId` | Szenarien | Quelle |
|---|---|---|
| `business-logic-runtime` | `BLR-SC-01` vor `READY`, `-02` ohne `tenantId` im Kontext, `-03` `evaluate` im aktiven Stand (Trace, Wirkungen, `ruleId`), `-04` genannter Stand (aktiv, früher aktiviert, nie aktiv), `-05` `schemaVersion`, `-06` Simulation (`change` ohne `simulate`, Abweisungen, `persisted`, kein Schreiben), `-07` `validate` (Schema, Eindeutigkeit nicht geprüft, Regeln der aktiven Stände, Entfernen), `-08` Berechtigung und Existenz (auch anderer Mandant), `-09` `analyzeDependencies` (Auswahl, Ordnung, `writes`, Fehler), `-10` keine Operation schreibt, `-11` Gleichheitsauswahl (Mandant, Lesbarkeit, Ordnung, Seiten, Cursor), `-12` Prüfreihenfolge und Eingabe der Gleichheitsauswahl (`limit`, Cursor, Typ, `addressUse`, Typ- und Attributrecht) | `SPEC-025`, `SPEC-456` Nr. 1 bis 4 und 7, `SPEC-238` Nr. 3 c), `SPEC-300` Nr. 2 a), `SPEC-042` c) |
| `allowlist` | `ALW-SC-01` vor `READY`, `-02` vollständige Liste und `version`, `-03` gleiche Liste (auch umgeordnet, leer gegen leer), `-04` Vergleich je Feld, `-05` Ereignis (Urheber, Gegenstand, drei Mengen), `-06` ungültige Liste (doppelte `keyId`, Schlüssel unter zwei Principals oder mit und ohne, Kodierung), `-07` was die Prüfung offen lässt, `-08` Mandant unbekannt, gesperrt, gelöscht, `-09` Geltungsräume getrennt, `-10` Scheitern der Transaktion | `SPEC-336` Nr. 1 bis 3 und 5, `SPEC-302` |
| `operator-binding` | `OBP-SC-01` Übernahme und Ereignis (ohne Pfade, Adressen, Namen von Secrets), `-02` Vergleich je Feld, `-03` Form der `bindingId` (1, 64, 0 und 65 Zeichen, Zeichenmenge, doppelt), `-04` Quelle und Ziel (`location`, `targetId`, Endpunkt, Verweise), `-05` Wert in einem Mandanten (`SecretRef`, `workloadIdentity`, `location`, Verweis; Meldung, abgewiesene Übergabe, Freigabe), `-06` vollständige Liste, `-07` Ziel nur über seine `bindingId` entfernen (Weglassen, Ersatz, Quelle), `-08` Kennung ohne Stand, `-09` Mandanten getrennt, `-10` Scheitern der Transaktion | `SPEC-357` Nr. 1 bis 4 |
| `undetermined-value` | `UVP-SC-01` `list` (Ordnung, Seiten, Cursor), `-02` `limit` (Ränder, Voreinstellung) und Form des Cursors, `-03` Lesbarkeit (Berechtigung und Policy, `restrictedToReadable`, Cursor), `-04` `preview` ohne Schreiben, `-05` `previewDigest` an seinen vier Eingaben, `-06` Abweisungen der Vorschau, `-07` Pflichtangaben und Form der `commandId`, `-08` Bestätigung, Wiederholung, `COMMAND_ID_CONFLICT`, `-09` Reihenfolge der Abweisungen, `-10` Urheber (`FOUR_EYES_VIOLATION`), `-11` geänderter Wert | `SPEC-403` Nr. 1 bis 4, `SPEC-443` Nr. 1 bis 4, `SPEC-288` |

**Gebaut — Fixture-Mittel (`SPEC-299` Nr. 2 d)):** je Port eine Fixture-Schnittstelle für den Zustand, den der Port
nicht herstellt (Initialisierung, Mandantenzustand, Objekte, Regelpakete, Vermerke, Principals mit Rechten,
übernommener Stand, erfasste Ereignisse, Ausfall der Transaktion). Der Typ der Welt von `BusinessLogicRuntime`
(`RuntimeWorld`) und die Bedingungen der Regeln (`RuleCondition`) legt das Testkit fest; die Fixture des Aufrufers
bildet sie in seiner Regelsprache.

**Grenzen mit Fall:** `limit` von `list` und `findByAttribute` (1, 1000, 0, 1001, -1, ohne Angabe: 100 und 1 Treffer);
`bindingId` (1, 64, 0 und 65 Zeichen); `commandId` (128 und 129 Zeichen, 0, Zeichenmenge); Seiten (genau `limit`
Einträge ohne `nextCursor`, `limit` 1); Versionen einer Allowlist (nächste `version`, gleiche Liste, leere gegen
leere).

**Kriterien des Bezugs gegen den Weg (Schritt 13):**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Boundary (eigener Adapter)
und Negative (Verletzung der Semantik blockiert): je Zusage eine Verletzung im Katalog, die den Fall rot färbt —
gehalten; die Prüfung „Port nur über ein internes Paket“ und der ABI-Vergleich sind `make api-compatibility-check`
(`wave-008-release`) — ungehaltenes Verbot dieses Slice.
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
Negative (Kern importiert IAM- oder Adapter-Klassen): `make architecture-check` über `blf-testing`, das keine
IAM-Abhängigkeit trägt — gehalten durch das Gate, nicht durch einen Fall.

**Mutationsprobe (Wegwerf-Kopie des Arbeitsstands, fünf Eingriffe; vier rot gesehen, einer nicht):**

| Eingriff | Erwartung | Beobachtet |
|---|---|---|
| Double: `AL_VERSION_NOT_INCREMENTED` unwirksam (die `version` steigt immer) | die Verletzung färbt kein Szenario | `DrivingViolationTest` rot für `AL_VERSION_NOT_INCREMENTED` |
| Szenario `ALW-SC-03`: Prüfung von `changed` und `version` der gleichen Liste entfernt | `AL_EQUAL_LIST_CHANGES` und `AL_COMPARE_ORDER_SENSITIVE` verlieren ein Szenario | **nicht rot**: die Ereigniszahl im selben Szenario hält die Zusage des Ereignisses; `changed` und `version` hält `AL_EQUAL_LIST_REPORTS_CHANGED` (eigene Verletzung, nach dem Review) |
| Szenario `UVP-SC-10`: Fall „unbekannter Urheber“ entfernt | `UV_CAUSE_UNKNOWN_ALLOWED` wird nicht mehr gefärbt | `DrivingViolationTest` rot für `UV_CAUSE_UNKNOWN_ALLOWED` |
| Szenario `OBP-SC-02`: Variante `settings` entfernt | `OB_COMPARE_IGNORES_SETTINGS` wird nicht mehr gefärbt | `DrivingViolationTest` rot für `OB_COMPARE_IGNORES_SETTINGS` |
| Szenario `BLR-SC-11`: der nicht lesbare Treffer hinter dem letzten lesbaren entfernt | `RT_FIND_CURSOR_FOR_HIDDEN` wird nicht mehr gefärbt | `DrivingViolationTest` rot für `RT_FIND_CURSOR_FOR_HIDDEN` |

**Mutationsprobe der Fälle des Nachtrags zum Review (Wegwerf-Kopie, je Fall entfernt, je einmal rot gesehen):**

| Fall | Beobachtet |
|---|---|
| Paket gleicher Kennung in Mandant B in `world()` | `DrivingViolationTest` rot für `RT_PACKAGES_ACROSS_TENANTS` |
| Zweite Richtung der Verweise (A hält `referenceSecretRef`, B bindet `secretRef`) in `OBP-SC-05` | rot für `OB_CLAIM_REFERENCE_NOT_HELD` |
| `commandId` in einem anderen Mandanten und mit anderem `issuer` in `UVP-SC-08` | rot für `UV_CONFIRM_COMMAND_IGNORES_TENANT` und `-_ISSUER` |
| Konflikt allein im Digest in `UVP-SC-08` | rot für `UV_CONFIRM_CONFLICT_IGNORES_DIGEST` |
| Urheber mit gleicher `principalId`, anderem `issuer` in `UVP-SC-10` | rot für `UV_CAUSE_COMPARES_PRINCIPAL_ID_ONLY` |

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- Das Testprojekt von `OWN-ADAPTER-02` (`SPEC-299` Nr. 5): ein Projekt, das nur veröffentlichte Artefakte (`blf-api`,
  `blf-testing`) als Abhängigkeit trägt und einen Adapter für `BusinessLogicRuntime` gegen die Szenarien fährt, einmal
  konform, einmal mit Abweichung. Es braucht ein eigenes Gradle-Projekt mit veröffentlichten Koordinaten und das
  Inventar, das `OWN-ADAPTER-03` prüft; beides gehört zum Prüfaufbau von `slice-147`, das `OWN-ADAPTER-01`, `-02`,
  `-04` und `-05` führt (Träger: `slice-147`). **Trigger:** `slice-147` beginnt; die Fixture `RuntimeFixture` und die
  Szenarien `BLR-SC-nn` liegen dann vor, das Testprojekt bindet sie. Die Rückführung `in-progress` → `next` aus §4
  (eigener Aufbau) wird dafür nicht gebraucht: Der Slice bleibt mit den Orakeln.
- Die Wirkung der Allowlist auf die Aktivierung (`SPEC-336` Nr. 4 und Nr. 5, `RULE_PACKAGE_NOT_APPROVED`), die Kennung
  des Ereignisses der Installation, `INSTALLATION_CONFIGURATION_INVALID` (Auslöser nicht genannt), der Compare-and-Set
  bei gleichzeitigen Übergaben und die Eignung eines Schlüssels je `algorithm`: Teil-Vermerk von `ALW-SC-nn`; die
  ersten beiden brauchen `RuleCatalogPort` und die Umsetzung (`wave-004-kern`).
- Die Folgen der Entfernung eines Ziels (`SPEC-357` Nr. 4 a) bis i)), der Hinweis nach `SPEC-501` Nr. 10,
  `singleHolder` (Nr. 7), die Form von `location` je `adapterType`, die Angaben einer Quelle über das Netz,
  gleichzeitige Übernahmen desselben Werts, der Neubeginn der Läufe nach einem Fehler: Teil-Vermerk von `OBP-SC-nn`;
  die Folgen brauchen `open-iam-provisioning` und `blf-security` (`wave-004-kern`).
- `OWN_ADVANTAGE_REJECTED`, die Bedingung nach `SPEC-348` Nr. 2 (`IDENTITY_CONTEXT_MISSING`), die Person und der
  gebundene Urheber von `FOUR_EYES_VIOLATION`, die Audit-Ereignisse der Abweisungen, die Folgen (Nr. 5) und der Restore
  (Nr. 6): Teil-Vermerk von `UVP-SC-nn`; sie brauchen die Engine und die Identitätsverwaltung (`wave-004-kern`).
- Die Keine-Aussage-Regel von `validate` und `evaluate` (`SPEC-456` Nr. 6), Pseudonyme (`SPEC-238` Nr. 3 a), e)),
  `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE`, `affectedObjects` mit berechneten
  Attributen anderer Objekte, die Regelauswahl je Typ (`SPEC-456` Nr. 3; die Fixture führt einen Typ), die Ableitung
  der Lesezugriffe aus Ausdrücken (`REG-E2E-017`) und die Eindeutigkeit der `decisionId`: Teil-Vermerk von `BLR-SC-nn`;
  sie brauchen die Regelsprache, die Policy und die Datenhaltung (`wave-004-kern`).
- `ISO-08` und `ISO-09`: `slice-152` (§1). Die Umsetzung der vier Ports: `wave-004-kern`.

**Spec-Lücken (nicht erfunden; gewählte Form). Träger je Lücke: Architect-Frage, Träger offen, Trigger: seine
Antwort; `slice-173` führt G-171-1 bis G-171-8 nicht (sein §3 führt G-3 bis G-14):**

- G-171-1 `SPEC-336`: Wert der ersten `version` (vor der ersten Übernahme ist der Stand leer, ohne Zahl); die Szenarien
  prüfen allein, dass die nächste `version` um 1 steigt. Der Code des Fehlers bei scheiternder Transaktion (Nr. 5:
  „meldet den Fehler“) ist nicht festgelegt (`PERSISTENCE_UNAVAILABLE` steht in der Fehlerliste von Nr. 1); das Szenario
  verlangt allein eine Abweisung ohne Zustandsänderung.
  `INSTALLATION_CONFIGURATION_INVALID` hat in Nr. 1 keinen Auslöser. Die Kodierung des Schlüssels je `algorithm`
  (Länge, `SubjectPublicKeyInfo`) prüft kein Szenario; die Beispiele sind 32 Byte lang.
- G-171-2 `SPEC-357`: Der Code des Fehlers bei scheiternder Transaktion (Nr. 3) ist nicht genannt; das Szenario verlangt
  eine Ausnahme. Die Menge der `adapterType` und die Form von `location` je Typ („CSV-Adapter: absoluter Dateipfad“)
  sind offen; die Beispiele nennen `csv` und `contract-target`. Welche Quelle „über das Netz“ liegt, ist an keinem
  `adapterType` festgelegt; die Szenarien prüfen `endpoints` und `secretRefs` einer Quelle nicht. Ob das Ereignis
  `removed` eine Kennung ohne Stand nennt, ist offen; das Szenario prüft es nicht. Das Verhältnis von `tenantId` der
  Bindung zu dem der Übergabe (schon G-6) prüft kein Szenario.
- G-171-3 `SPEC-403`: Die Spezifikation führt keine Fehlerliste des Ports (`NOT_INITIALIZED`, Mandantenzustand): kein
  Szenario. Die Kodierung von `previewDigest` ist nicht genannt (G-9); „fehlt“ ist im typisierten API der leere Wert
  (Lesart, `UVP-SC-07`). Die Ordnung von `attributeId` (Zeichenfolge) und von `objectId` (hier die vorzeichenlose Folge
  der Bytes nach `SPEC-441` Nr. 4 e), wie bei `RecalculationJobPort`) steht nicht in Nr. 2 a); die Szenarien nutzen
  ASCII-Namen. Ob `confirm` neben `calculated.value.confirm` auch `calculated.value.read` verlangt, sagt Nr. 2 nicht
  ausdrücklich („je am Objekt mit `attributeId`“); die Szenarien gewähren beide und prüfen es nicht. Die „Person“ eines
  Urhebers (Nr. 4) hat am Port keine Form; die Szenarien prüfen den Principal und `unknown`.
- G-171-4 `SPEC-456`: Die Elemente von `matchedRuleIds` und `effects` sind ungeordnet genannt; die Szenarien vergleichen
  als Menge. Der Pfad und der Code eines Eintrags von `schemaViolations` sind nicht festgelegt (G-10); die Szenarien
  prüfen allein `valid` und dass ein Eintrag besteht. Der Inhalt von `decisions` bei `validate` ist nicht genannt; kein
  Szenario. Die Ordnung der Prüfung von `UNSUPPORTED_CONTRACT_VERSION` gegen `OBJECT_NOT_FOUND` und `ACCESS_DENIED` ist
  nicht festgelegt; kein Szenario verlangt eine Reihenfolge.
- G-171-5 `SPEC-102`/`SPEC-299` Nr. 6: Kennungen `business-logic-runtime` und `BLR-SC-nn`, `allowlist` und `ALW-SC-nn`,
  `operator-binding` und `OBP-SC-nn`, `undetermined-value` und `UVP-SC-nn` sind gewählt (Fortsetzung von G-7;
  Vorschlag: Zeilen in `SPEC-299` Nr. 6).
- G-171-6 `SPEC-299` Nr. 5, `OWN-ADAPTER-02`: „Abweichung des Ergebnisses“ nennt nicht, welches Ergebnis; die Orakel
  prüfen jede Verletzung des Katalogs `RT_*`. Das Testprojekt hat keinen Ort (§3, benannt).
- G-171-7 `ErrorCode` führt `TENANT_CONTEXT_AMBIGUOUS` (`SPEC-300` Nr. 2 a)), `QUERY_ATTRIBUTE_NOT_INDEXED` und
  `PSEUDONYM_QUERY_UNSUPPORTED` (`SPEC-238` Nr. 3) nicht; ein Adapter kann sie nicht werfen, die Szenarien prüfen sie
  nicht. Keine Architect-Frage: die Codes
  stehen in `SPEC-302`, `SPEC-292` und `SPEC-238` Nr. 3, der Eintrag fehlt in `Errors.kt`. Träger: `slice-196`
  (ErrorCode-Einträge).
- G-171-8 Lesarten, die die Orakel nicht setzen (Orakel auf den Wortlaut beschränkt): `SPEC-357` Nr. 3 nennt die
  Reihenfolge der Liste nicht (`SPEC-336` Nr. 2 tut es): `OBP-SC-02` ordnet nicht um. `SPEC-456` Nr. 3 b) legt
  `rejections` allein für `simulate` fest: `BLR-SC-06` prüft sie ohne `simulate` nicht. Ob ein leerer oder nie
  genannter Stand `RULE_SNAPSHOT_UNAVAILABLE` oder `SCHEMA_VALIDATION_FAILED` ist, bleibt offen: `BLR-SC-04` nennt
  `3` und `0`, nicht `""`. Der Cursor `<objectId>/` ohne `attributeId` ist nicht ausdrücklich ungültig: `UVP-SC-02`
  nennt ihn nicht. Den Urheber des Ereignisses `CALCULATION_CONFIRMATION` nennt `SPEC-403` Nr. 4 nicht:
  `ConfirmationRecord` trägt ihn nicht.

**Gelesen wurden (nicht geändert):** `SPEC-025`, `SPEC-042` c), `SPEC-102`, `SPEC-238` Nr. 3, `SPEC-279` Nr. 1,
`SPEC-288`, `SPEC-299`, `SPEC-300` Nr. 2, `SPEC-302`, `SPEC-336`, `SPEC-348` Nr. 2, `SPEC-357`, `SPEC-403`, `SPEC-441`
Nr. 4 e), `SPEC-443` Nr. 1 bis 4, `SPEC-456`, `SPEC-461` Nr. 3. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-140` liegt in `done/` (Gerüst und Vorbild der Szenarien der übrigen
Driving Ports), und kein Slice, der dieselben Dateien in `blf-testing` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus: `make contract-test` führt dann jeden Driving Port der Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Beispiel-Adapter `OWN-ADAPTER-02` braucht einen
  eigenen Aufbau (Testprojekt mit veröffentlichten Artefakten) und wächst über die Szenarien hinaus; er trennt sich
  dann als eigener Slice.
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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil vier Ports und der Beispiel-Adapter zusammenkommen —
  **Ausgang:** eingetreten; das Testprojekt von `OWN-ADAPTER-02` ist abgetrennt und liegt bei `slice-147`.
- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung — **Ausgang:**
  eingetreten; die Lücken G-171-1 bis G-171-8 stehen in §3, kein Szenario setzt sie als Wahrheit.
- G-171-1 bis G-171-6 und G-171-8 (erste `version`, Code bei scheiternder Transaktion, Fehlerliste von
  `UndeterminedValuePort`, Ordnung von `matchedRuleIds` und `effects`, `portId` und Kennungen, „Abweichung des
  Ergebnisses“, offene Lesarten) — **Ausgang:** weiter offen; Träger: `slice-198` (Architect-Entscheid, danach Fälle);
  Trigger: Start von `slice-198`.
- G-171-7: Die Einträge `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED`
  fehlen in `ErrorCode` — **Ausgang:** weiter offen; Träger: `slice-196` (ErrorCode-Einträge); Trigger: Start von
  `slice-196`.
- Das Testprojekt von `OWN-ADAPTER-02` braucht veröffentlichte Artefakte und das Inventar von `OWN-ADAPTER-03` —
  **Ausgang:** weiter offen; Träger: `slice-147`; Trigger: Start von `slice-147`.
- Teile, die die Szenarien nicht prüfen (Allowlist-Wirkung auf die Aktivierung, Folgen der Zielentfernung,
  `OWN_ADVANTAGE_REJECTED`, Bedingung nach `SPEC-348` Nr. 2, Keine-Aussage-Regel, Pseudonyme, `REG-E2E-017`,
  Regelauswahl je Typ) — **Ausgang:** weiter offen; Träger: `wave-004-kern`; Trigger: Start des Slice der Umsetzung.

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

Gegenstand: Das Testprojekt von `OWN-ADAPTER-02` geht an `slice-147`, die `ErrorCode`-Einträge an `slice-196`, die
Lücken G-171-1 bis -6 und -8 an `slice-198` (Freigabeschlüssel und Bindungen) und `slice-243` (Laufzeit und
unbestimmte Werte). Die Umsetzung der vier Ports trägt `wave-004-kern`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 384 Fälle PASS
  (`blf-testing` 330, `open-iam-testing` 54); `DrivingViolationTest` prüft je Verletzung die Menge der roten Szenarien
  als Gleichheit, jede Verletzung ist eingespielt, jedes Szenario ist gedeckt (703 Tests). Die Verifikation fuhr fünf
  Mutationen wie erwartet. Beleg: Die drei Durchstich-Targets enden auf `main` (627a663f, Vorfahre des Closure-Stands;
  seither änderten sich allein Testkits, Doku und Stempel) mit Exit 0; `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Das Testprojekt von `OWN-ADAPTER-02` ließ sich nicht im Lauf bauen, es hängt an
  veröffentlichten Artefakten; der Plan hatte die Abtrennung vorab benannt. Der Review fand sieben Lesarten, die als
  Orakel im Code standen (Reihenfolge einer Liste, leere `rejections` ohne `simulate`, ein gewählter Fehlercode),
  und Fälle ohne Gegenbeispiel (`confirm` mit Mandant und `issuer` im Schlüssel, Regelpaket in Mandant B); die
  Verifikation fand einen Teil-Vermerk in `harness/README.md`, den der Bericht nicht trug. Alles Code-Mögliche ist
  behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-171-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-171-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Orakel prüft
  nur, was der Wortlaut der Spezifikation sagt; jede Reihenfolge, jeder Code und jede leere Antwort, die der Bau
  wählt, steht als Frage an den Architect, nicht als Prüfung. Und eine Aussage im Dokument über den Bericht
  (`Teil-Vermerk mit …`) hat einen Test, der sie gegen den Bericht hält. Es wurde nichts verkörpert, deshalb steht kein
  Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1, F-3, F-4) und
  `BEO-ALL/dod-sagt-ungebautes-zu` (Verifikation V-2) traten wieder auf; die Funde stehen als Datei unter
  `evidence/`.
- **Folge-Slices:** `slice-147`, `slice-196`, `slice-198`, `slice-243`.
  Die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu`
(verkörpert): die DoD sagt nur zu, was die Abschnitte tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je
Zusage ein Fall mit Einbau im Katalog; `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (offen): die Liste der Szenarien
je Driving Port wird gegen die Fälle gelesen; `BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die
geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
