# Slice slice-051: Provisionierung schreibt ihr Audit

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-451` · `SPEC-452`

**Verantwortlich:** w3 (Zweig slice-051)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Ausgang eines Provisionierungsauftrags auf dem Weg steht als Audit-Ereignis in der Kette des Mandanten
([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) c)), und der Nachweis eines Auftrags führt allein
Zuordnungen der Positivliste.

Löst [CO-005](../../carveouts/CO-005-provisionierung-ohne-audit.md) auf. Befunde: Verifikation von `slice-044` V-7,
Verifikation von `slice-041` V-1; [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-9.
Dazu N-M-8 der Nachschau zu `slice-031` (Rest von H-4 des Reviews zu `slice-015`): `SPEC-123` g) bindet die Meldung
`ACCOUNT_MISSING` an eine Identität, und ein verschwundenes Konto kann zu einem Quellobjekt ohne Identität gehören.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Manuelle Entscheidung über einen quarantänierten Auftrag, Neustellen, Änderung der Abbildung, Erstübernahme und Drift
  (`SPEC-123` e) bis g), soweit manuell) — der Weg hat dafür keine Operation; `wave-005-iam` baut
  `open-iam-provisioning` vollständig.
- Die Umsetzung der Meldung `ACCOUNT_MISSING` für ein Quellobjekt ohne Identität im Code — sie gehört zum Drift
  (`SPEC-123` e) bis g)) und liegt bei `wave-005-iam`; dieser Slice legt nur den Satz in der Spezifikation fest.
- Feldmenge und Form des Hashes eines Audit-Ereignisses — ein anderer Vorgang: Die Spezifikation legt sie fest, dieser
  Slice schreibt in der Form, die dort gilt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Jeder Ausgang, den der Code kennt — `VERIFIED`, `PERMANENT_FAILURE`, `QUARANTINED` und das Verwerfen als
      überholt —, schreibt atomar mit der Zustandsänderung genau ein Ereignis nach `SPEC-123`, ohne Zugangsdaten,
      Attributwerte und Zielantworttexte. Jeden Ausgang belegt ein Fall der Provisionierung, rot unter Mutation; der
      ganze Weg erreicht allein `VERIFIED`, und `make durchstich-ganzer-weg` prüft dessen Ereignisse für Zuweisung und
      Entzug in der nachgerechneten Kette.
- [ ] `verification.assignments` führt allein gelesene Zuordnungen innerhalb der Positivliste (`SPEC-451` Nr. 3); Fall
      mit einer Rolle außerhalb im Ziel. Ob eine Zuordnung zur Positivliste gehört, entscheiden die Vergleichsregeln des
      Ziels (`SPEC-452` Nr. 2 e)), nicht die Gleichheit von `TargetGrant`, auch vor dem Aufruf.
- [ ] `SPEC-123` g) nennt, was die Meldung `ACCOUNT_MISSING` für ein Quellobjekt ohne Identität trägt (N-M-8); eigener,
      reviewter Commit an `spec/`. Die Umsetzung im Code gehört zum Drift und liegt bei `wave-005-iam`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-provisioning` (`OrderWriter` neu; `OrderProcessor`, `DesiredStateRecorder`) | neu / update | Jeder Schreibweg eines Auftrags geht durch `OrderWriter`: Compare-and-Set, Begleitwirkung, dann das Ereignis in derselben Transaktion. Der Nachweis filtert die gelesenen Zuordnungen nach der Positivliste |
| `open-iam-provisioning` (`Revocations`) | update | Entzugsvorgabe und abgewiesene Entzüge vergleichen Zuordnungen über `sameGrant` des Ziels |
| `open-iam-api` (`ProvisioningTarget`) | update | `sameGrant` (durch `SPEC-450` Nr. 1 gedeckt) mit Voreinstellung nach `TargetGrant` |
| `open-iam-connector-keycloak` (`KeycloakTarget`, `UserGrants` in `Grants.kt`) | update | `sameGrant` nach den Regeln, nach denen der Connector selbst vergleicht |
| Basiskomposition der Referenzanwendung | update | `AuditWriter` an `DesiredStateRecorder` und `OrderProcessor` |
| Tests der Provisionierung (`AuditTest` neu; `Doubles`, `ProvisioningFixture` und die Aufrufer der Konstruktoren) | neu / update | Fälle je Ausgang, zum Nachweis und zur Atomarität |
| Test des Connectors (`KeycloakTargetVergleichTest`) | neu | Vergleichsregeln des Ziels |
| `GanzerWegTest` | update | Ereignis je Auftrag in der nachgerechneten Kette |
| `stempel/` | update | Stempel allein aus dem Lauf der Einheit (`AGENTS.md` §3.8), eigener Commit |
| `harness/README.md` §Sensors | update | Die Zeile von `make durchstich-ganzer-weg` nennt die Ereignisse der Aufträge |

`spec/`, Lastenheft und ADRs ändert dieser Lauf nicht. Der dritte Liefer-Punkt der DoD (Satz zu `ACCOUNT_MISSING`) ist
durch die Spezifikation erfüllt (`SPEC-123` g) trägt ihn), kein Code nötig.

**Gelesen wurden** (ohne Änderung): `SPEC-138` Nr. 7 (Vergleichsregeln), `SPEC-450` (Port und Typen), `SPEC-119` Nr. 3,
`SPEC-139`, `SPEC-225` Nr. 3, `SPEC-402`, `SPEC-382` Nr. 4, `SPEC-441` Nr. 7.

Ansatz:

- Handelnder und Entscheidungen des Architects (bindend): `actor { issuer = "system", principalId =
  "provisioning-worker" }` (`SPEC-123` e1) für jedes Ereignis der Provisionierung ohne manuelle Entscheidung, auch das
  Verwerfen als überholt in der Transaktion der Änderung; `lastErrorCode` steht nicht im Ereignis; der Port wird nicht
  gefragt.
- `OrderWriter.write` schreibt den Auftrag per Compare-and-Set und erzeugt bei einem Zustandswechsel nach `VERIFIED`,
  `QUARANTINED` oder `DISCARDED` genau ein Ereignis nach dem Schreiben und der Begleitwirkung (Anfügen als letzter
  Schritt, `SPEC-123` Manipulationserkennung b)): `PROVISIONING_RESULT` mit `VERIFIED`; `QUARANTINED` mit
  `RETRIES_EXHAUSTED`, `VERIFICATION_MISMATCH` oder `MATCH_AMBIGUOUS` als `QUARANTINED`, jeder andere Grund als
  `PERMANENT_FAILURE` (`SPEC-123` d): allein der `reasonCode`); `PROVISIONING_DECISION` mit `DISCARDED` und
  `SUPERSEDED`. Scheitert der Compare-and-Set, entsteht kein Ereignis; scheitert das Anfügen, bleibt der Übergang
  ungeschrieben.
- `correlationId`: die des Auftrags; beim Verwerfen in der Transaktion der Änderung die der Änderung („die Ursache
  steht in `correlationId`“, `SPEC-123` e1).
- Der Nachweis (`Verification.assignments`) führt allein Zuordnungen, die die Positivliste nach
  `ProvisioningTarget.sameGrant` nennt; dieselbe Entscheidung trifft die Prüfung vor dem Aufruf (`forbidden`).

### Fälle je Zusage (jeder wird unter dem Bruch rot)

| Zusage | Fall (`AuditTest`, wo nicht anders genannt) |
|---|---|
| `VERIFIED`: ein Ereignis je Auftrag | Zuweisung und Entzug: zwei Aufträge, zwei Ereignisse, ganzes Ereignis gleich dem erwarteten, eigene Kennungen; `GanzerWegTest` (Kette in PostgreSQL nachgerechnet) |
| Kein Ereignis ohne Ausgang | Ausfall des Ziels: `RETRYABLE`, keine Ereignisse |
| `PERMANENT_FAILURE` mit `reasonCode`, ohne `lastErrorCode` | Zuordnung außerhalb der Positivliste: Auftrag trägt `CONNECTOR_PERMANENT_FAILURE`, Ereignis trägt `PRIVILEGE_EXCEEDED` |
| `QUARANTINED` (`RETRIES_EXHAUSTED`, `VERIFICATION_MISMATCH`, `MATCH_AMBIGUOUS`) | je ein Fall; bei `RETRIES_EXHAUSTED` hinterlassen die acht zurückgerollten Versuche nach `VERIFIED` kein Ereignis |
| Verwerfen als überholt, drei Wege | in der Transaktion der Änderung (mit dem Ereignis eines anderen Principals davor; beide Handelnde, `correlationId` der Änderung); nach dem Lesen (`settleSuperseded`); bei der Übernahme (`claim`) |
| Atomar mit der Zustandsänderung | Anfügen scheitert bei `VERIFIED`: Auftrag offen, kein Konto; bei Quarantäne: Ausnahme verlässt `runDue`, Auftrag ohne Ausgang |
| Kein Ereignis ohne geschriebenen Übergang | Lease von anderem Worker übernommen, Schreiben von `VERIFIED` scheitert: kein Ereignis |
| Ohne Zugangsdaten, Attributwerte, Zielantworttexte | Alle Fälle vergleichen das ganze Ereignis (`governance` leer, `reasonCode` allein der Code des Auftrags) |
| `reasonCode` aus der Menge nach `SPEC-139`, sonst `OPERATION_REJECTED` | Fehler ohne Code, mit Antworttext und je einer der Codes der dauerhaften Fehler (je ein Fall, `PERMANENT_FAILURE`) |
| Entzugsvorgabe und abgewiesene Entzüge nach `sameGrant` | `VIEWER` neben verbotener Zuordnung bleibt in der Vorgabe (`AuditTest`); Entzug in anderer Schreibweise gilt als abgewiesen (`RejectedRevocationsTest`, `RevocationsTest`) |
| Nachweis allein innerhalb der Positivliste (`SPEC-451` Nr. 3) | Konto mit der Rolle `fremd` im Ziel: Nachweis trägt allein `viewer` |
| Vergleichsregeln des Ziels (`SPEC-452` Nr. 2 e)), auch vor dem Aufruf | Ziel mit Vergleich ohne Groß-/Kleinschreibung, Vorgabe `VIEWER` bei Positivliste `viewer`: Auftrag nicht `PRIVILEGE_EXCEEDED`, Nachweis trägt `VIEWER`; `KeycloakTargetVergleichTest`: die Regeln des Connectors |

### Mutationen (je Zusage mindestens eine; Lauf in einer Wegwerfkopie des committeten Stands)

Jede Mutation lief allein in einem eigenen Arbeitsbaum auf dem committeten Stand, eine je Lauf, danach
zurückgesetzt. M1 bis M21 liefen vor dem Rebase auf `0b68aad0` (Vorgänger auf dem Hauptzweig `5404746`; bis
`0b68aad0` ändern sich im Code allein `KeycloakTarget.kt` und `KeycloakTargetRevocationTest.kt`). Aufgerufen wurde
`:open-iam-provisioning:test` bzw. `:open-iam-connector-keycloak:test` ohne Netz, D1 mit `make
durchstich-ganzer-weg`. „Rot“ nennt die verschiedenen roten Fälle (alle in `AuditTest`, wo nicht anders genannt).

| Nr. | Mutation (Stelle) | Zusage | Rot |
|---|---|---|---|
| D1 | wie M1, in der Kette gegen PostgreSQL | `VERIFIED` in der nachgerechneten Kette | `GanzerWegTest` |
| M1 | `OrderWriter`: `VERIFIED` schreibt kein Ereignis | `VERIFIED`, ein Ereignis | Fall `VERIFIED`; Anfügen scheitert bei `VERIFIED` |
| M2 | Ausgang einer Quarantäne immer `QUARANTINED` | `PERMANENT_FAILURE` | Zuordnung außerhalb der Positivliste |
| M3 | `MATCH_AMBIGUOUS` zählt nicht zu `QUARANTINED` | `QUARANTINED` | zwei Treffer |
| M3b | `PRIVILEGE_EXCEEDED` zählt zu den Gründen von `QUARANTINED` | `PERMANENT_FAILURE` | Zuordnung außerhalb der Positivliste |
| M4 | `DISCARDED` schreibt kein Ereignis | Verwerfen, drei Wege | Änderung, nach dem Lesen, Übernahme |
| M4b | `DISCARDED` als `PROVISIONING_RESULT` | Aktion des Verwerfens | Änderung, nach dem Lesen, Übernahme |
| M5 | Handelnder `system` / `bootstrap` | Handelnder der Provisionierung | jeder Fall, der ein Ereignis vergleicht |
| M6 | `reasonCode` des Ereignisses ist `lastErrorCode` | `lastErrorCode` nicht im Ereignis | Zuordnung außerhalb der Positivliste |
| M7 | Ereignis trägt `externalId` in `governance` | keine Werte im Ereignis | jeder Fall, der ein Ereignis vergleicht |
| M8 | Ereignis auch bei gescheitertem Compare-and-Set | kein Ereignis ohne Übergang | Lease übernommen |
| M9 | Ausnahme des Anfügens verschluckt | atomar mit dem Übergang | Anfügen scheitert bei `VERIFIED`, bei Quarantäne |
| M10 | Übernahme verwirft per Compare-and-Set ohne `OrderWriter` | Verwerfen bei der Übernahme | Übernahme eines überholten Auftrags |
| M12 | Verwerfen in der Änderung ohne `correlationId` der Änderung | Ursache in `correlationId` | Änderung mit Ereignis eines anderen Principals |
| M13 | `Verification.assignments` ungefiltert | Nachweis allein Positivliste | Rolle `fremd` im Ziel |
| M14 | Nachweis nach Gleichheit von `TargetGrant` gefiltert | Vergleichsregeln des Ziels | Vergleichsregeln des Ziels |
| M15 | Prüfung vor dem Aufruf nach Gleichheit von `TargetGrant` | Vergleichsregeln, vor dem Aufruf | Vergleichsregeln des Ziels |
| M16 | `UserGrants.sameGrant` nach Gleichheit | Regeln des Connectors | `KeycloakTargetVergleichTest` (Rollennamen) |
| M17 | `UserGrants.sameGrant` ohne Groß-/Kleinschreibung auch bei Gruppen | Pfad einer Gruppe genau | `KeycloakTargetVergleichTest` (Pfad) |
| M18 | Voreinstellung von `sameGrant` vergleicht allein den Namen | Voreinstellung genau | Ziel ohne eigene Vergleichsregel |
| M20 | `RETRIES_EXHAUSTED` zählt nicht zu den Gründen von `QUARANTINED` | `QUARANTINED` | erschöpfte Wiederholungen |
| M21 | `VERIFICATION_MISMATCH` zählt nicht zu den Gründen von `QUARANTINED` | `QUARANTINED` | `VERIFICATION_MISMATCH` |
| M22 | `OrderWriter`: kein `OPERATION_REJECTED` ohne `reasonCode` | Fehler ohne Code | ohne Code, Antworttext |
| M23 | `OrderProcessor`: Entzugsvorgabe nach Gleichheit statt `sameGrant` | Vorgabe nach `sameGrant` | `VIEWER` neben verbotener Zuordnung |
| M24 | `Revocations.outstanding`: Gleichheit statt `sameGrant` | abgewiesene Entzüge nach `sameGrant` | `RevocationsTest`, `RejectedRevocationsTest` |
| M25 | `OrderProcessor`: `outstanding` mit Gleichheit | Verdrahtung von `sameGrant` | `RejectedRevocationsTest` |
| M26 | `OrderWriter`: `reasonCode` ohne Prüfung gegen die Menge | Antworttext nie im Ereignis | Antworttext |
| M27 | `TARGET_DEFINITION_MISSING` fehlt in der Menge | `reasonCode` der Menge | `TARGET_DEFINITION_MISSING` |
| M28 | `OrderWriter`: `SCOPE_VIOLATION` fehlt in der Menge | `reasonCode` der Menge | `SCOPE_VIOLATION` |
| M29 | `OrderWriter`: `INSUFFICIENT_RIGHTS` fehlt in der Menge | `reasonCode` der Menge | `INSUFFICIENT_RIGHTS` |
| M30 | `OrderWriter`: `CREDENTIALS_INVALID` fehlt in der Menge | `reasonCode` der Menge | `CREDENTIALS_INVALID` |
| M31 | `OrderWriter`: `OPERATION_UNSUPPORTED` fehlt in der Menge | `reasonCode` der Menge | `OPERATION_UNSUPPORTED` |
| M32 | `OrderWriter`: `TRANSPORT_NOT_SECURED` fehlt in der Menge | `reasonCode` der Menge | `TRANSPORT_NOT_SECURED` |
| M33 | `OrderWriter`: `BINDING_VIOLATION` fehlt in der Menge | `reasonCode` der Menge | `BINDING_VIOLATION` |
| M34 | `OrderWriter`: `MAPPING_VIOLATION` fehlt in der Menge | `reasonCode` der Menge | `MAPPING_VIOLATION` |

Die Spalte „Rot“ nennt die roten Fälle, keine Zahl: Ein Fall läuft je JDK und verschiedene Läufe zählen anders (die
Verifikation zählte etwa für M5 elf). M1 bis M21 liefen auf dem Stand vor dem Rebase (Vorgänger auf dem Hauptzweig
`5404746`), M22 bis M27 auf `2a4c0f21`, M28 bis M34 auf dem Stand des Commits zu den weiteren Codes. M11 gab es
nicht, M19 war ein verworfener Rahmenlauf ohne Aussage. M25 war vor dem Fall zu abgewiesenen Entzügen in anderer
Schreibweise grün und ist seither rot.

### Benannt statt gebaut

- Der dritte Liefer-Punkt der DoD (Meldung `ACCOUNT_MISSING` ohne Identität): erfüllt durch die Spezifikation
  (`SPEC-123` g)), kein Code.
- `sameGrant` im Port: durch die Spezifikation gedeckt (`SPEC-450` Nr. 1, `SPEC-138` Nr. 7); die Voreinstellung nach
  `TargetGrant` ist Sache der Umsetzung.
- `PROVISIONING_DECISION` mit `DISCARDED` und `SOURCE_OBJECT_DELETED` bzw. `TARGET_REMOVED` (`SPEC-123` e)): Grenze,
  Träger die Roadmap-Zeile `wave-005-iam` (die Übergänge kommen mit dem Löschen von Quellobjekt und Ziel).
- Das `CauseSet` der Änderung steht in keinem Feld des Ereignisses; `SPEC-123` e1 nennt es als Fundort der Ursache
  (entschieden: kein neues Feld in `AuditEventDraft`).
- `correlationId` beim Verwerfen durch den Worker: die des Auftrags (entschieden).
- `GanzerWegTest` belegt gegen PostgreSQL allein `VERIFIED`; Quarantäne und Verwerfen belegt `RecordingAuditWriter`,
  dessen Rücknahme bei Rollback das Double festlegt (Grenze, Träger die Roadmap-Zeile `wave-005-iam`).
## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md`
in `done/`), und `slice-048` liegt in `done/`; beide ändern `OrderProcessor.kt` und die Basiskomposition.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Ereignis verlangt eine Änderung an `AuditWriter` oder
  einer anderen Deklaration in `blf-api`; die gehört dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation nennt für ein Ereignis der Provisionierung keinen
  Handelnden, den ein Worker ohne Principal setzen kann.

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

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Grenze: `GanzerWegTest` belegt gegen PostgreSQL allein `VERIFIED` (siehe „Benannt statt gebaut“) — **Ausgang:** bei
  Closure.
- Grenze: `SOURCE_OBJECT_DELETED` und `TARGET_REMOVED` beim Verwerfen fehlen; Träger die Roadmap-Zeile `wave-005-iam` —
  **Ausgang:** bei Closure.
- Grenze: Der Auftrag speichert einen fremden `reasonCode` eines Connectors unverändert (`lastReasonCode`); allein das
  Ereignis begrenzt ihn auf die Menge nach `SPEC-139` — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
