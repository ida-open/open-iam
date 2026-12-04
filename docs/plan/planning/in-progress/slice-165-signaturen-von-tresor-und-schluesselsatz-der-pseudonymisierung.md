# Slice slice-165: Signaturen von Tresor und Schlüsselsatz der Pseudonymisierung nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-236` · `SPEC-241` · `SPEC-500` · `SPEC-299`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-165

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `PseudonymVault` und `PseudonymKeyProvider` in `blf-api`, ihre Testdoubles und ihre Fälle (`VLT-CT`,
`PKP-CT`) folgen der Festlegung der Spezifikation für die Lücken G-2 und G-3 aus `slice-138`: Parameter und Rückgabe
von `find`, `get`, `insert`, `addRef`, `release`, `reseal` und `eraseTenant`, die Form der Abweisung eines doppelten
`insert`, das Verhalten für einen unbekannten Eintrag, `activeKeyId` ohne aktiven Schlüssel und `keyState` für einen
unbekannten Schlüssel. Die Signaturen stehen heute in der versionierten `blf-api`, gewählt und nicht festgelegt; sie
sind vor dem Ablegen des Signaturstands (`slice-147`) an die Festlegung zu binden.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Kennungen und Typen der Rückführung, der Läufe und der Ablage (`grantId`, `runId`, `cursor`, `markId`,
  `payload`) — `slice-166`; eine eigene Familie von Ports mit eigener Festlegung.
- Tresor und Schlüsselsatz im Persistenzadapter — `wave-003-persistenz`; hier Deklaration, Double und Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Signaturen von `PseudonymVault` und `PseudonymKeyProvider` entsprechen der Festlegung der Spezifikation zu G-2
      und G-3; jede Form aus `slice-138`, die davon abweicht, ist nachgezogen, jede, die übereinstimmt, ist belegt
      (Kennung der Stelle im Bericht).
- [x] `VLT-CT` und `PKP-CT` führen je festgelegtes Verhalten (doppeltes `insert`, unbekannter Eintrag, `activeKeyId`
      ohne aktiven Schlüssel, `keyState` für einen unbekannten Schlüssel) einen Fall, der gegen ein vertragskonformes
      Testdouble grün und gegen eines mit Verletzung rot ist (Katalog `PseudonymDefect`); die Fälle, die bisher jede
      Ausnahme bzw. jedes Ergebnis hinnehmen, prüfen die festgelegte Form.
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
| `blf/ports/blf-api/src/main` (`PseudonymVault.kt`, `PseudonymKeys.kt`) | update | `eraseTenant` nimmt `limit` und nennt die Zahl; `keyState` liefert nie `null`; Abweisung, unbekannter Eintrag und Ausnahmen stehen im KDoc |
| `blf/testing/blf-testing/src/main` (`PseudonymVaultContract.kt`, `PseudonymKeyContract.kt`) | update | `VLT-CT-06` und `PKP-CT-05` neu; `VLT-CT-02`, `ISO-04`, `PKP-CT-02`, `ISO-01` prüfen die festgelegte Form statt „jede Ausnahme“ |
| `blf/testing/blf-testing/src/test` (`MemoryPseudonymVault.kt`, `MemoryKeyProviders.kt`, `PseudonymDefect.kt`, `PseudonymViolationTest.kt`, `PseudonymContracts.kt`) | update | Doubles folgen der Festlegung; Katalog `PseudonymDefect`: je Festlegung ein Einbau, der den Fall rot färbt; Fixture-Liste |
| `docs/user/eigenen-adapter-schreiben.md` | update | öffentlicher Vertrag für Adapter-Autoren: Form von `insert`, `addRef`, `release`, `reseal`, `eraseTenant`, `activeKeyId`, `keyState` |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gemessen vor dem Code:** `PseudonymVault.eraseTenant(tx, tenantId)` ohne `limit` und ohne Ergebnis, `keyState` mit
Rückgabe `PseudonymKeyState?`; `insert`, `addRef`, `reseal`, `release` stimmen der Form nach (Parameter, Rückgabe
`Unit`; `find` und `get` `VaultEntry?`) mit `SPEC-236` Nr. 8 überein. Das Double lässt `addRef` und `reseal` für einen
unbekannten Eintrag still zurückkehren und weist ein doppeltes `insert` mit `IllegalStateException` ab; kein Aufrufer
von `eraseTenant` und `keyState` außerhalb von `blf-testing` (`grep`).

**Festlegung gegen Form (Beleg je Stelle, `SPEC-236` Nr. 8):** a) Typen: Stand gleich (`token` Text, `mac` und `sealed`
Bytes, `refCount` `Long`). b) `find`, `get`: `VaultEntry?`, gleich. c) `insert`: `StoreViolation`
`UNIQUENESS_VIOLATED` mit `typeId` und `attributeId`: **Abweichung**, Double und Fall nachgezogen. d) `addRef`, `reseal`
für Unbekanntes: Ausnahme: **Abweichung** im Double. e) `release`: Erfolg ohne Wirkung, gleich im Double, im Fall neu.
f) `reseal` und Eindeutigkeit: Fall neu. g) `eraseTenant(…, limit): Int`: **Abweichung** der Signatur. h) `activeKeyId`
Ausnahme, `keyState` nie `null`: **Abweichung** der Signatur (`PseudonymKeyState`), Fälle neu.

**Fälle und die Mutation, die sie rot färbt (`PseudonymDefect`):**

| Festlegung | Fall | Einbau |
|---|---|---|
| c) Form der Abweisung | `VLT-CT-02`, `ISO-04` | `VAULT_DUPLICATE_WRONG_CODE`, `VAULT_DUPLICATE_WITHOUT_CONTEXT`, bestehende `VAULT_DUPLICATE_SILENT` |
| d) `addRef`/`reseal` unbekannt | `VLT-CT-06` | `VAULT_ADDREF_UNKNOWN_SILENT`, `VAULT_RESEAL_UNKNOWN_SILENT`, Meldung: `VAULT_FAILURE_MESSAGE_LEAKS_SEALED` |
| e) `release` unbekannt | `VLT-CT-06` | `VAULT_RELEASE_UNKNOWN_THROWS`, `VAULT_RELEASE_IGNORES_ATTRIBUTE` |
| b) `find`/`get` für Unbekanntes und Fremdes (anderer Mandant, anderer Attributkontext) liefern `null` | `VLT-CT-06` (zusammen mit weiteren Fällen), `ISO-01`, `ISO-06`; `ISO-02` fährt `find` nur mit dem Kontext von B und hält `expectNotFound` (G-165-5) | `VAULT_GET_THROWS_FOR_UNKNOWN`, `VAULT_GET_PLACEHOLDER_FOR_UNKNOWN`, `VAULT_FIND_THROWS_FOR_UNKNOWN`, `VAULT_READ_THROWS_FOR_FOREIGN` |
| f) `reseal` auf fremden Suchschlüssel; mit behaltenem eigenem Suchschlüssel (`SPEC-241` Nr. 2 b)) | `VLT-CT-06`; `VLT-CT-04` | `VAULT_RESEAL_ACCEPTS_FOREIGN_LOOKUP`; `VAULT_RESEAL_REJECTS_OWN_LOOKUP` |
| g) `limit` (Rand: gleich, darüber, leer) | `VLT-CT-06`, `VLT-CT-05` | `VAULT_ERASE_IGNORES_LIMIT`, `VAULT_ERASE_COUNT_IS_LIMIT`, `VAULT_ERASE_ONE_OVER_LIMIT`, `VAULT_ERASE_ONE_UNDER_LIMIT` |
| h) `activeKeyId` ohne aktiven | `PKP-CT-05` | `ACTIVE_KEY_IGNORES_REVOCATION`, `ACTIVE_KEY_IGNORES_RETIREMENT`, `ACTIVE_KEY_IGNORES_DESTRUCTION`, `ACTIVE_KEY_EMPTY_WHEN_NONE` |
| h) `keyState` unbekannt/fremd/vernichtet | `PKP-CT-05`, `PKP-CT-02`, `ISO-01` | `KEY_STATE_UNKNOWN_EMPTY`, `KEY_STATE_DESTROYED_THROWS`, bestehende `KEY_STATE_IGNORES_TENANT` |

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- `eraseTenant` mit `limit` 0 oder negativ: `SPEC-236` Nr. 8 g) nennt ihn nicht; kein Fall, kein Verbot im Double
  (Lücke G-165-1, Träger `slice-169`).
- `insert` mit `refCount` 0 oder negativ: Nr. 2 entfernt Einträge bei 0, Nr. 8 c) legt „mit seinem `refCount`“ an; kein
  Fall (Lücke G-165-3, Träger `slice-169`).
- `activeKeyId` bei mehreren möglichen aktiven Schlüsseln desselben Zwecks: Die Wahl bestimmt die Aktivierung hinter
  dem Port, `SPEC-236` Nr. 3 sagt „genau ein Schlüssel“; kein Fall (Lücke G-165-4, Träger `slice-169`).
- `get`, `find` und die Änderungen mit einem `AttributeContext`, dessen `tenantId` vom Mandanten des Aufrufs abweicht:
  `SPEC-441` Nr. 2 g) (3) nennt `AttributeContext` nicht; die Fälle `ISO-01`, `ISO-02` und `ISO-06` nehmen dafür „kein
  Ergebnis oder Ausnahme“ hin, nicht `null` (Lücke G-165-5, Träger `slice-169`).
  Gelesen vor der Closure: `SPEC-441` Nr. 2 g) (3) entscheidet es nicht;
  Nr. 2 g) (1) nennt „jeden Speicher dieses Abschnitts und den `RecordStore`“, Nr. 1 führt `PseudonymVault` getrennt
  von „allen Ports dieses Abschnitts“, die Beispiele sind `CommandKey`, `CommandRecord` und Datensätze, und
  `SPEC-236` Nr. 8 schweigt. Dieselbe Hinnahme hat `ISO-03` für `addRef`, `release` und `reseal` auf ein Token nur in B
  unter dem eigenen Mandanten (Verifikation V-4); die Form legt `SPEC-236` Nr. 8 d) und e) fest, ihr Träger ist
  `slice-169`.
- „Die Meldung trägt kein Schlüsselmaterial“ am Schlüsselsatz: Das Material ist hinter dem Port nicht lesbar; geprüft
  ist allein die Meldung des Tresors (Klartext ist dort nicht vorhanden, geprüft sind Siegelung und `mac`).
- Tresor und Schlüsselsatz im Persistenzadapter: `wave-003-persistenz`.

**Gelesen wurden** `SPEC-236` Nr. 1 bis 8, `SPEC-237` Nr. 4, `SPEC-500` (`VLT-CT-06`), `SPEC-241` Nr. 2 b),
`SPEC-441` Nr. 2 g) (3), Nr. 4 c) und d).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` legt die Lücken G-2 und G-3 von `slice-138` fest
(Architect hat sie geschlossen), `slice-138` liegt in `done/`, und kein Slice, der dieselbe Datei in `blf-api` ändert,
liegt in `in-progress/`. Der Slice geht `slice-147` voraus: der Signaturstand legt keine Form ab, die die
Spezifikation noch nicht trägt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als die zwei Ports ändern ihre Signatur; der Rest geht
  in einen eigenen Slice nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Die Festlegung der Spezifikation wird vor dem Start wieder geändert
  oder ist nicht eindeutig.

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

- Die Festlegung weicht in einer Operation von der Form aus `slice-138` ab, und ein Adapter oder Double außerhalb von
  `blf-testing` hat sie schon übernommen — **Ausgang:** entfallen: Die Formen wichen ab (`eraseTenant` mit `limit`,
  `keyState` ohne `null`, Abweisung des doppelten `insert`, Ausnahme für Unbekanntes), aber kein Aufrufer und kein
  Double außerhalb von `blf-testing` hat eine Form übernommen (Review und Verifikation haben gesucht; `make gates`
  übersetzt alle Artefakte).
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten: `reseal` mit behaltenem Suchschlüssel (Review F-2) und `find`/`get` für Unbekanntes
  (F-5), behoben vor der Closure mit Fall und Einbau im Katalog; `ISO-03` und `ISO-01`, `-02`, `-06` für den
  Kontext mit fremdem `tenantId` halten weiter „jede Ausnahme“ bzw. „kein Ergebnis oder Ausnahme“ hin und gehen an
  `slice-169`; Beleg `evidence/slice-165.md`.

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Das Review fand kein HIGH, zwei MEDIUM (F-1, F-2), ein LOW und zwei INFO, die Verifikation kein HIGH und kein
  MEDIUM (vier LOW, ein INFO); zwei Mutationen der Verifikation außerhalb des Katalogs (`addRef` für Unbekanntes
  still, `keyState` ohne `destroyedAt`) färbten Fälle rot. Beleg auf dem Stand mit `origin/main` (`4b4efe91`):
  `make gates` Exit 0 auf `e24b4a18` (`contract-test`: 160 Fälle `PASS`, 0 `FAIL`; Stempel von dem Lauf); die
  Durchstiche `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf `abc68e9c`,
  dem Stand mit allen Dateien außer dieser Closure, die allein Markdown unter `docs/` ändert. Die Kommentar-Änderung
  von V-2 (`6cf8fa14`) ändert keinen Code; die Durchstiche laufen deshalb für sie nicht gesondert, `make gates` lief
  nach ihr neu. Der Beleg gilt für den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Der Plan führte als Lücke, was die Spezifikation trägt (G-165-2 „eigener
  Suchschlüssel“ — `SPEC-241` Nr. 2 b), F-2; „ruhend und vernichtet“ bei `activeKeyId`, F-4), und die Fälle `ISO-01`,
  `-02`, `-06` nahmen für Fremdes „Ausnahme oder kein Ergebnis“ hin, wo `SPEC-236` Nr. 8 b) `null` festlegt (F-1);
  die Plan-Tabelle nannte `ISO-02` bei Einbauten, die ihn nicht färben (V-3), und das KDoc von `expectNone` den
  früheren Stand (V-2). Behoben in der Closure: V-2 (Kommentar), V-3 (Plan-Tabelle). V-1 gelesen: `SPEC-441` Nr. 2 g)
  (3) entscheidet den `AttributeContext` des Tresors nicht (siehe §3, G-165-5), es bleibt eine Lücke, kein Fall der
  Spezifikation. Berichte: [Review](../../../reviews/2026-12-03-slice-165-review.md),
  [Verifikation](../../../reviews/2026-12-03-slice-165-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Eine Lücke gehört in
  „Benannt statt gebaut“ erst, nachdem der Plan die Stelle gelesen hat, die sie scheinbar entscheidet, und das Ergebnis
  der Lesung steht dabei (entschieden: Fall; nicht entschieden: Lücke mit Träger, dessen Kennung die Lücke annimmt);
  und ein Fall, der „kein Ergebnis oder Ausnahme“ hinnimmt, wo die Spezifikation eine Form festlegt, prüft die
  Festlegung nicht. Benannte Spec-Lücken dieses Slice: G-165-1, G-165-3, G-165-4, G-165-5, Träger `slice-169`. Es wurde
  nichts verkörpert, deshalb steht kein Feld `liegt in`. Zwei Klassen dieses Laufs haben noch keinen Eintrag im
  Register („Lücke benannt, die die Spezifikation entscheidet“: F-2, F-4, V-1; „Fall nimmt hin, was die Spezifikation
  festlegt“: F-1, V-4); die Closure hat kein Verzeichnis angelegt, die Frage nach der Aufnahme liegt beim Menschen.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-165.md` in
  `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-5, V-4), `BEO-ALL/dod-sagt-ungebautes-zu` (F-5, V-1),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-3, V-2) und `BEO-ALL/plan-tabelle-neben-dem-code` (V-3); kein
  Eintrag neu angelegt, alle stehen schon auf `verkörpert`.
- **Folge-Slices:** `slice-169` (Lücken von Tresor und Schlüsselsatz: Architect-Entscheid, danach Fälle) in
  `wave-002-ports` vor `slice-147`, in `open/`; er trägt G-165-1, G-165-3, G-165-4, G-165-5 und die Hinnahme von
  `ISO-03` (V-4). `slice-166`, `slice-167` und `slice-147` tragen keine davon (geprüft).
- **Risiken aus §6:** je ein Ausgang, siehe dort (entfallen · eingetreten).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert):
die DoD sagt nur zu, was die Festlegung trägt; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Festlegung ein
Fall mit Einbau im Katalog; `BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste
aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
