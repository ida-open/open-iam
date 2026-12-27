# Slice slice-807: Fremde Installation in der Audit-Kette abweisen und belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 g) (2), Nr. 7 und `PERS-CT-18` · `SPEC-440` Nr. 6 d) · `SPEC-352` Nr. 1 ·
`SPEC-354` · `SPEC-123` a) (1) · `SPEC-222` Nr. 4 e) — gelesen, nicht geändert.

**Verantwortlich:** Codex (main)

**Autor:** Claude (Planner). **Datum:** 2026-12-26.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Ereignis mit der Kennung einer anderen Installation gelangt nicht in die Audit-Kette der Installation.
Fälle an jeder Stelle, die das prüft, und der gemeinsame Vertrag aller Adapter belegen es.

**Anlass:** Die Spezifikation sagte an drei Stellen nicht eindeutig, dass die Kennung die der eigenen Installation
sein muss. Der Text ist seit dem 2026-12-26 klargestellt
([Review](../../../reviews/2026-12-25-audit-kette-der-installation-spec-review.md)); er gehört nicht zum Diff dieses
Slice.

**Ist, geprüft auf `902cd12e0`:**

- Der Produktcode hält die Festlegung schon: `ChainedAuditWriter` und `PostgresAuditLog` vergleichen mit der
  konfigurierten Kennung und werfen `ScopeViolation`, `PostgresAuditLog` nach `seal` und vor dem Schreiben. Die
  Prüfoperation meldet ein lesbares Ereignis mit fremder Kennung als `CHAIN_BROKEN`.
- Der Kern hat dazu allein einen Fall in `AuditKopplungCoreTest` der Referenzanwendung; er prüft die Ausnahme, nicht
  die Meldung. Für `PostgresAuditLog`, für die Prüfoperation und in `PERS-CT-18` fehlt der Fall.
- `MemoryAuditLog`, das Double des Vertrags, kennt keine Installation. Es prüft allein, ob eine Kennung da ist, und
  nimmt eine fremde an.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Produktcode — er hält die Festlegung.
- Kein geänderter Leseweg der Prüfung —
  [slice-808](../in-progress/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md), er baut auf dem
  Vertrag und dem
  Double aus diesem Slice auf.
- Keine Fälle zu einem Ereignis mit Mandant und Installation oder ohne beides — `AuditEventDraft` weist es schon beim
  Bau ab, `AuditEventDraftTest` belegt das.

## 2. Definition of Done

### Liefer-Punkte

- [x] **Schreibwege und Prüfoperation:** K1, K2 und A1.
- [x] **Vertrag und Double:** V1 und D1; `PERS-CT-18` trägt die vier `append` mit fremdem Ereignis aus `SPEC-441`, und
      `MemoryAuditLog` weist wie `PostgresAuditLog` ab.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `blf-testing` ist Eingang der
      Integrationseinheiten, ihre Stempel werden ungültig; V1 läuft dort gegen PostgreSQL.
- [x] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Tests unter `referenzanwendung/`): Die Closure
      fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ChainedAuditWriterTest.kt` (`blf-security`) | update | K1 |
| `AuditPruefoperationTest.kt` (`blf-testing`) | update | K2; der Aufbau `forge` in `AuditPruefBestand.kt` zieht Hash und Kopf nach |
| `PostgresAuditLogTest.kt` | update | A1, weitere Zeile im Fall „das Ereignis einer fremden Kette …“ |
| `AuditChainStoreContract.kt`, `AuditLogContract.kt` (`blf-testing`) | update | V1; `seal` nimmt die Kennung der Installation als Parameter |
| `MemoryRegistryAndAudit.kt` | update | `MemoryAuditLog` bekommt `installationId: String? = null` und vergleicht damit; ohne Kennung endet `append` in `INSTALLATION` mit `INSTALLATION_CONFIGURATION_INVALID`, beides wie `PostgresAuditLog` |
| `Defect.kt`, `ContractViolationTest.kt` | update | D1, neuer Defekt `APPEND_FOREIGN_INSTALLATION` |
| Aufbauten in `blf-testing`: `MemoryPersistence.kt`, `MemoryDrivingAudit.kt`, `AuditPruefBestand.kt`, `SatzWelt.kt` | update | übergeben ihre Kennung; `SatzWelt` die seines Parameters `installation`, nicht die Voreinstellung |
| Aufbauten in `referenzanwendung/src/test/`: `RestoreStartReihenfolgeTest.kt`; `SperrfolgeAmPortTest.kt`, `ProzessHerkunftSpeicherTest.kt`, `ProvisioningModuleStartTest.kt`, `AccountExemptionArchiveStartTest.kt`, soweit nötig | update | der erste schreibt `AUDIT_RESTORE` in die Kette der Installation; bei den übrigen zeigt der Lauf, ob sie es tun |
| `harness/README.md`, `harness/sensors/contract-test.md` | update | der Satz zu `PERS-CT-18` nennt auch das Ereignis einer anderen Installation |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | schreibt der Lauf |

Ein Double, das ohne Kennung jede annimmt, ersparte die geänderten Aufbauten. Es wiche aber von `PostgresAuditLog` ab
und scheidet deshalb aus.

**Ist-Abgleich** · Alle Dateien der Tabelle sind geändert, darunter alle fünf Aufbauten der Referenzanwendung.
Die neun Aufbauten übergeben ihre Kennung. In `SatzWelt` erhalten Log und Writer denselben Parameter `installation`.
Die Satztabelle gilt für den gebauten Stand. Der Leseweg bleibt Gegenstand von slice-808.

**Matrix.** „Fremd“ heißt: gültige Form nach `SPEC-354`, aber nicht die konfigurierte Kennung.

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| K1 | `ChainedAuditWriter` in `INSTALLATION`, Liste aus einem eigenen und einem fremden Ereignis | `ScopeViolation`, die Meldung nennt keine Kennung, kein `append` am Port | Unit | `validate` prüft allein, ob eine Kennung da ist |
| K2 | Prüfung der Installation: fremde Kennung am letzten Glied, Hash und Kopf nachgezogen | genau `CHAIN_BROKEN` mit seiner `auditId` | Unit | `belongsToChain` prüft allein, ob eine Kennung da ist |
| A1 | `PostgresAuditLog.append` in `INSTALLATION`, `seal` liefert ein fremdes Ereignis | `seal` läuft einmal, `ScopeViolation` ohne beide Kennungen in der Meldung; allein `lockHead`, kein Eintrag, keine Fortschreibung des Kopfs | Unit | der Vergleich prüft allein, ob eine Kennung da ist |
| V1 | `PERS-CT-18`: `append` in `INSTALLATION`, `seal` liefert ein Ereignis einer anderen Installation | ein `seal`, `ScopeViolation` ohne beide Installationskennungen und A oder B; Ketten und Köpfe von A, B und Installation unverändert | Vertrag: Double in `make contract-test`, PostgreSQL in der Integration | die Mutation von A1 im Adapter, rot in der Integration |
| D1 | Double mit `APPEND_FOREIGN_INSTALLATION`: prüft allein, ob eine Kennung da ist | `PERS-CT-18` ist rot | Unit, `ContractViolationTest` | V1 fehlt im Vertrag |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Schreibwege und Prüfoperation | K1, K2, A1 |
| DoD Vertrag und Double | V1, D1 |
| `SPEC-441` Nr. 7: In `INSTALLATION` trägt das Ereignis die `installationId` der eigenen Installation; sonst `ScopeViolation` nach `seal` und vor dem Schreiben | A1, V1 |
| ebenda: kein `tenantId` in `INSTALLATION`; in `TENANT(t)` `tenantId` t und keine `installationId` | bestehende drei Paare in `PERS-CT-18` |
| `SPEC-441` Nr. 2 g) (2): Die Meldung nennt keine Kennung einer Installation | K1, A1, V1 |
| `SPEC-440` Nr. 6 d): `append` prüft jedes Ereignis der Liste vor dem ersten Anfügen | K1 |
| `PERS-CT-18`: vier `append` mit fremdem Ereignis | V1 und die bestehenden drei |
| `SPEC-222` Nr. 4 e): lesbares Ereignis mit fremder Kennung ist `CHAIN_BROKEN` mit seiner `auditId` | K2 an der Prüfoperation; dass der Leseweg eine fremde Zeile liefert: Ausnahme, [slice-808](../in-progress/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md) |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, Security-Negativtest: eingefügter Eintrag gemeldet | K2 für die geänderte Kennung, `make test`; die übrigen Teile haben ihre Fälle |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, übrige Zeilen | Ausnahme: Der Slice ändert keinen Hauptcode |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), Fitness Function: `PERS-CT` je Persistenzadapter | V1, `make contract-test` und die Integration der Persistenz |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), Fitness Function, übrige Zeilen | Ausnahme: kein Driving Port, kein neuer Import |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Stand der Freigabe:** Der Nutzer hat nach Angabe des Koordinators am 2026-12-26 den Text der Spezifikation
angenommen. Der Nutzer hat den Bau als nächsten Slice der Welle am 2026-12-27 freigegeben.

**Planreview:** Der vierte Fall V1 vergleicht den Speicher von A, B und der Installation vor und nach dem Aufruf.
Der Prüftext schließt beide Installationskennungen aus. K2 ruft allein die Prüfung der Installation auf.
Das Review hat alle neun Aufbauten gefunden; der Sensor steht auch in der Portübersicht.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau freigegeben, und das Planreview ist bestanden und
eingearbeitet. Kein Slice in `in-progress/` ändert `MemoryPersistence.kt` oder `ChainedAuditWriterTest.kt` (Ort: §3
der Pläne dort).

**Berührungen:**

- [slice-808](../in-progress/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md) startet nach
  diesem Slice.
- [slice-745](../open/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) schreibt
  Ereignisse in die Kette der
  Installation und ändert `MemoryPersistence.kt` und `MemoryIssuerAudit.kt`;
  [slice-637](../open/slice-637-portablen-zugang-zu-vermerken-verlangen.md) ändert `MemoryPersistence.kt`,
  [slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
  `ChainedAuditWriterTest.kt`,
  [slice-608](../open/slice-608-rollen-und-zugriffsangebote-in-der-basiskomposition-registrieren.md)
  `ProzessHerkunftSpeicherTest.kt`. Nicht nebeneinander; eine Reihenfolge ist nicht nötig. Wer später kommt, übergibt
  seinen Aufbauten die Kennung.
- [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  führt in Nr. 1 noch drei `append` mit fremdem Ereignis; nach `PERS-CT-18` sind es vier.
- [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) und
  [slice-806](../open/slice-806-decideforauthorization-in-process-proof-check-halten.md) teilen keine Datei.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Double mit seinen Aufbauten geht mit V1 und D1 zuerst; K1, K2 und A1 folgen.
- `in-progress` → `open` (blockiert): Ein Fall ist am unveränderten Produktcode rot. Dann hält der Code die Festlegung
  nicht, und der Slice braucht einen neuen Umfang.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Aufbau schreibt mit einer anderen Kennung in die Kette der Installation, als sein `ChainedAuditWriter` führt;
  der Fall wird rot, ohne dass der Produktcode falsch ist. — **Ausgang:** entfallen. Die neun Aufbauten
  übergeben ihre jeweilige Kennung.
  Die Tests mit dem angepassten Double liefen grün.
- K1 liegt dicht am Fall in `AuditKopplungCoreTest`. K1 bleibt, weil er die Meldung und den ausbleibenden Aufruf am
  Port prüft. — **Ausgang:** eingetreten. Beide Fälle prüfen die Abweisung. K1 prüft zusätzlich
  die Meldung auf beide Kennungen und prüft die leere Liste der Aufrufe am Port.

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

**2026-12-27** · [Review](../../../reviews/2026-12-27-slice-807.md) ohne Befund und
[Verifikation](../../../reviews/2026-12-27-slice-807-verifikation.md) aller fünf Zellen.
Eine Betreiber-Validierung entfällt. Der Slice erweitert die Prüfungen und das Testdouble für das bereits
zugesagte Verhalten. Der Ablauf für den Betreiber bleibt gleich.

**Läufe** · Nach dem roten Vertragslauf am bisherigen Double bestanden die Tests mit der eigenen Kennung.
`make spec-abdeckung` erzeugte die Matrix. `make integration-test` prüfte V1 auch an PostgreSQL.
Auf `c517bbd53` endete `make stempel-check` mit Exit 0 und gültigen Stempeln für Integration und Generatoren.
Auf demselben Stand auf `main` endete `make gates` mit Exit 0.

| Stand | Target in Laufreihenfolge | Exit |
|---|---|---|
| `c517bbd53` | `make e2e-embedded` | 0 |
| `c517bbd53` | `make keycloak-e2e-embedded` | 0 |
| `c517bbd53` | `make e2e-report` für die gesonderte Szenariomatrix | 2 |

Die Verifikation nennt wie bei slice-809 die offenen Zuordnungen der Szenariomatrix und zwei als unausgeführt
geführte Fälle zur Auftragssperrfolge. Die vollständige Matrix gehört zu wave-007, die Release-Abnahme zu wave-008.

**Rote Gegenproben** · Auf Basis von `869cd9e1e` ließ die reine Anwesenheitsprüfung bei K1 und A1 die Ausnahme
ausbleiben. K2 meldete `OK` trotz fremder Kennung. V1 meldete am so geänderten PostgreSQL-Adapter
`FAIL` für `PERS-CT-18`. Ohne das vierte Paar fand D1 am fehlerhaften Double keine Vertragsverletzung.

**Lerneintrag** · Für die Prüfung der Zugehörigkeit müssen Aufruf und Ereignis auch einmal dieselbe Art
des Geltungsraums und verschiedene Kennungen haben. Die drei übrigen Paare lassen eine Prüfung allein auf
Anwesenheit der Installationskennung passieren.
[Beleg](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-807.md) zu
`BEO-ALL/double-und-adapter-weichen-an-randform-ab`. Alle neun Erzeuger standen schon im Plan.
Für `BEO-ALL/indirekter-erzeuger-verletzt-neue-vorbedingung` trat kein weiterer Fall auf.
Die Prüfung der drei Paarungen steht bei der Wellen-Closure an.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Testkit, Tests und eine
Sensor-Beschreibung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-26, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (genau
dieser Fall: Das Double nimmt an, was der Adapter abweist; V1 und D1 schließen ihn) und
`BEO-ALL/indirekter-erzeuger-verletzt-neue-vorbedingung` (die Aufbauten in §3).

Alle berührten Sub-Areas GF.
