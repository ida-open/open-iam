# Slice slice-142: IAM-Use-Case-Ports von Identität, Mandant, Zuordnung und Quellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung);
[LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries);
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen);
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte);
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Scope);
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md), [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-301` · `SPEC-341` · `SPEC-224` · `SPEC-349` · `SPEC-347` · `SPEC-366` · `SPEC-362` ·
`SPEC-104` · `SPEC-279` · `SPEC-304` · `SPEC-299` · `SPEC-358` · `SPEC-357`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-142`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Driving Ports und Verträge des Moduls `open-iam-identity` stehen in `open-iam-api`:
`TenantAdministrationPort`, `IdentityPort`, `OrganisationPort`, `DormancyPort`, `IdentityLifecyclePort`,
`PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort`, die Verträge `IdentityLifecycleParticipant`,
`IdentityRemovalParticipant` und `DurableMarkLedger`, dazu der Driven Port `IdentitySource` mit `SourceRequest`,
`SourceSnapshot`, `SourceRecord` und den vier Fehlercodes `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`,
`SOURCE_LIMIT_EXCEEDED`, `SOURCE_COLUMN_MISSING` in `ErrorCode` (`SPEC-358` Nr. 1); das vorhandene `IdentityDirectory`
ist gegen `SPEC-341` Nr. 1 a)
gelesen. Java-Aufrufer nutzen sie ohne Kotlin-spezifische Annahmen (`SPEC-104`, Fall `JAV-01`). Die Vertragsfälle
`ISO-08` und `ISO-09` (`SPEC-304` Nr. 1, `SPEC-299` Nr. 2 b)) für Driving Adapter liegen in
[`slice-152`](../in-progress/slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md): Sie brauchen `open-iam-testing`
([`slice-148`](../done/slice-148-testkit-modul-der-iam-ports.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in `open-iam-identity` und Typartefakte — `wave-005-iam` bzw. `slice-144`; Quell-Adapter, die
  `IdentitySource`
  umsetzen — `wave-006-adapter`.
- Die Vertragsfälle `SRC-CT-01` bis `-05` und das Double von `IdentitySource` —
  [`slice-152`](../in-progress/slice-152-iam-vertragsfaelle-tgt-ref-src-ct-und-doubles.md); hier allein Deklaration.
- Ports von Zugriff, Governance und Provisionierung — `slice-143`.
- Contract-Szenarien einer Komposition (REST und In-Process, `SPEC-102`) — `wave-007-kompositionen`.
- `ISO-08` und `ISO-09` samt Einstieg und Doubles — `slice-152` (nach `slice-148` und diesem Slice); ein Driving
  Adapter, der sie besteht (REST-Adapter, OIDC-Adapter) — `wave-006-adapter` bzw. `wave-007-kompositionen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Ports und Verträge stehen mit den Typen ihrer Signaturen in `open-iam-api`, darunter `IdentitySource` mit
      seinen Typen und die vier `SOURCE_*`-Codes in `ErrorCode` von `blf-api`; `IdentityDirectory` ist gegen
      `SPEC-341` Nr. 1 a) gelesen, die fehlenden Operationen stehen in §3 mit Träger (die Datei bleibt unverändert).
- [x] Port-Namen ohne Operationen oder Typen in der Spezifikation (Prüfung beim Lesen, Kandidat `DurableMarkLedger` mit
      `record` und `closed` in `SPEC-362` Nr. 5 a)) sind im Bericht als Spec-Lücke benannt, nichts erfunden.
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
| `open-iam-api` (`TenantAdministration.kt`, `Identities.kt`, `Organisation.kt`, `IdentityLifecyclePort.kt`, `Dormancy.kt`, `PrincipalLinks.kt`, `PrincipalBootstrap.kt`, `SourcePort.kt`, `IamPage.kt`) | neu | die Driving Ports (`TenantAdministrationPort`, `IdentityPort`, `OrganisationPort`, `IdentityLifecyclePort`, `DormancyPort`, `PrincipalLinkPort`, `PrincipalBootstrapPort`, `SourcePort`) und ihre Typen nach `SPEC-301`, `SPEC-341` Nr. 1, `SPEC-224`, `SPEC-337`, `SPEC-338`, `SPEC-339`, `SPEC-340`, `SPEC-346`, `SPEC-347`, `SPEC-349`, `SPEC-356` bis `SPEC-362`, `SPEC-366` |
| `open-iam-api` (`IdentityParticipants.kt`, `IdentitySource.kt`) | neu | `IdentityLifecycleParticipant`, `IdentityRemovalParticipant`, `DurableMarkLedger`; `IdentitySource` mit `SourceRequest`, `SourceSnapshot`, `SourceRecord` nach `SPEC-358` Nr. 1 |
| `blf-api` (`Errors.kt`, `PermittedTenants.kt`, `Context.kt`, `src/test`) | update, neu | die vier `SOURCE_*`-Codes und die neun Codes der Eingabeprüfung in `ErrorCode` (`SPEC-358`, `SPEC-302`, `SPEC-345`, `SPEC-120`, `SPEC-350`, `SPEC-368`), der Test von `ErrorCode` hält sie in der Menge; `PermittedTenants` nach `SPEC-301` Nr. 3 c); `TenantId` ist eine finale Klasse mit Wertgleichheit statt einer Value Class (`SPEC-104`, `SPEC-300` Nr. 2 b)), ihr Quelltext bleibt, alle Module übersetzen neu |
| `open-iam-api` (`src/test/java`: `JavaCallersTest.java`) | neu | ein Java-Aufrufer ruft jede Operation der Driving Ports und von `OperatorBindingPort` über einen aufzeichnenden Proxy, mit `new TenantId` und `PermittedTenants.Only`; die Menge der Aufrufe gleicht der Menge der Operationen (Fall `JAV-01`, `SPEC-104`); dazu keine Voreinstellung und `SourcePort` ohne eigene Operation, Teile 7, 6, 3; die Stempel der Prüfeinheit `test-open-iam-api` entstehen allein im Lauf (`AGENTS.md` §3.8) |
| `.a-check.yml` (Zeile `constructs`) | update | die acht Driving Ports tragen ihren Namen in der Regel, die Port-Deklarationen außerhalb von `open-iam-api` meldet (`SPEC-279` Nr. 4, `HEX-05`); ein Teil trifft sie über den Namensanfang (`SPEC-441` Nr. 10 a)); Probe: `interface SourcePortConfigurationX` in `open-iam-identity` ergibt `construct-leak` |
| `open-iam-api` (`IdentityDirectory.kt`) | keine Änderung | abgeglichen gegen `SPEC-341` Nr. 1 a), Tabelle unten |
| `open-iam-domain`, `open-iam-identity`, `open-iam-provisioning`, `referenzanwendung` | keine Änderung | `open-iam-api` darf `open-iam-domain` nicht lesen (`.a-check.yml`), die Typen der Ports stehen deshalb in `open-iam-api`; ohne Signaturänderung an `IdentityDirectory` fällt der Nachzug der Aufrufer weg, und die Umsetzung der neuen Ports ist nach §1 `wave-005-iam` |
| `blf-testing`, `open-iam-testing` | keine Änderung | `ISO-08` und `ISO-09` haben keinen Ort: `open-iam-testing` besteht nicht (`slice-148` liegt in `open/`), `blf-testing` darf `open-iam-api` nicht lesen ([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)); Träger und Trigger unten |

**Gemessen vor dem Code:**

| Gegenstand | Befund | Folge |
|---|---|---|
| Vorbedingung der Fälle (§4) | `slice-148` liegt in `open/`, das Modul `open-iam-testing` besteht nicht in `settings.gradle.kts`; `slice-141` hat denselben Befund gegen `blf-testing` gemessen | DoD-Punkt 3 (`ISO-08`, `ISO-09`) ist nicht erfüllbar; der Lauf baut ihn nicht und legt das Modul nicht an, denn das ist der Gegenstand von `slice-148` |
| `IdentityDirectory` gegen `SPEC-341` Nr. 1 a) | vorhanden: Zustand mit Grund (`lifecycle`), Person der Identität (`personIds`); es fehlen Art, `everActive`, `exitDue`, wirksame Vorgesetzte, wirksame Verantwortliche, Identitäten derselben Person, Ruheeinträge | Jede neue abstrakte Operation zwingt `RecordIdentityDirectory` und `FakeDirectory` zu Verhalten; die Umsetzung ist nach §1 `wave-005-iam`. Der Lauf ergänzt keine Operation und nennt die fehlenden unten |
| Größe der Ports (`SPEC-181`: 11 Funktionen je Interface) | `SourcePort` führt 16 Operationen | Teile `SourcePortConfiguration`, `SourcePortRuns`, `SourcePortLinks`; der Port erweitert allein sie (Muster nach `SPEC-441` Nr. 10, Name des Teils beginnt mit dem Namen des Ports) |
| `open-iam-api` aus Java | `TenantId` war eine Value Class; ihr Konstruktor ist aus Java nicht aufrufbar | die Spezifikation legt jetzt eine finale Klasse fest (`SPEC-104`, Fall `JAV-01`); der Lauf setzt sie um und fährt `make test` über alle Module |

**Benannt statt gebaut** (je Punkt Träger und Trigger; Ausgang „weiter offen“, §6):

- `ISO-08`, `ISO-09` samt Einstieg und Doubles für IAM-Driving-Adapter — Träger: `slice-152`; Trigger: `slice-148`
  liegt in `done/`.
- Operationen von `IdentityDirectory`: Art, `everActive`, `exitDue`, wirksame Vorgesetzte, wirksame Verantwortliche,
  Identitäten derselben Person, Ruheeinträge — Träger: `wave-005-iam` mit der Umsetzung in `open-iam-identity`;
  Trigger: Start des ersten Slice dieser Welle, der `open-iam-access` oder `open-iam-governance` an den Vertrag bindet.
- Verträge `DormancyRecorder`, `AssignmentRevision` (`SPEC-341` Nr. 1 d) und e)), `PrincipalIdentity`
  (Nr. 1 h)), `MatchAttributeDirectory` (`SPEC-366` Nr. 1 b)): nicht im Ziel von §1 — Träger: `slice-143` bzw. die
  Ports des Kerns in `blf-api`; Trigger: der Slice, der den Vertrag ein erstes Mal ruft.
- Die Prüfung der Portliste von `SPEC-279` Nr. 1 gegen die Fälle (Exit `2`) — Träger: `slice-147`; die Namen der
  Driving Ports und die Teile von `SourcePort` stehen dagegen in der Zeile `constructs` der `.a-check.yml` (ein
  Beispiel der Regel `ARCH-NEG-17` deckt sie; kein neuer Fall, die Regel ist unverändert).
- Die wirksame Konfiguration einer Quelle ist über keine Operation lesbar — offen, der Operator entscheidet; Träger:
  die Entscheidung des Operators, danach `SPEC-366` Nr. 10; Trigger: seine Antwort.

**Spec-Lücken:** Die Lücken dieses Slice schließt die Spezifikation in `SPEC-301` Nr. 8, `SPEC-341` Nr. 10,
`SPEC-349` Nr. 7 und `SPEC-366` Nr. 10; der Bau folgt ihnen. Zwei Stellen bleiben als Bau-Setzung benannt, im KDoc als
„Grenze“ markiert:

- `IdentityLifecyclePort`: `SPEC-224` Nr. 3 und `SPEC-228` Anm. 1 nennen „Befehle des Ports“ und die Felder der
  REST-Anfrage und -Antwort, nicht die Operationen `execute` und `get` und nicht die Typen `LifecycleCommand` und
  `IdentityLifecycleView`; der Bau setzt sie nach der REST-Schnittstelle. Träger: der Planner legt einen Slice in
  `open/` an oder schließt die Zeile in der Spezifikation vor der Closure.
- `OrganisationPort.createUnit` bis `moveUnit` und `IdentityPort` liefern `UnitWriteResult` und `IdentityWriteResult`
  nach `SPEC-341` Nr. 10 a); die Wirkung einer Wiederholung mit derselben `commandId` ist Sache der Umsetzung.

- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht im Bericht als benannte Spec-Lücke und wird nicht erfunden.

**Entscheidungen dieses Laufs:**

- Die neun Fehlercodes, die die KDocs der Ports nennen, stehen in `ErrorCode` (`SPEC-302`, `SPEC-345`, `SPEC-120`,
  `SPEC-350`, `SPEC-368`) und im `ErrorCodeTest`; `requestedBy` und `decidedBy` der Anforderung sind `ActorRecord`
  (`SPEC-346` Nr. 5).
- `JavaCallersTest` hält zusätzlich, dass keine Operation der Driving Ports eine Voreinstellung trägt (auch
  `permitted` der Liste der Mandanten nicht, `SPEC-301` Nr. 8) und dass `SourcePort` keine Operation selbst deklariert
  und seine Teile (7, 6, 3) jede Operation genau einmal tragen (`SPEC-441` Nr. 10 b)).
- Kennungen, die das Framework vergibt, sind `UUID`; `openingId` und `markId` sind Text (`SPEC-341` Nr. 10).

- Die Driving Ports nehmen `SecurityContext` als ersten Parameter, ohne Voreinstellung der Parameter (Java-Aufrufer);
  `PrincipalBootstrapPort` nimmt keinen (`SPEC-347` Nr. 1) und `TenantId`, wie `OperatorBindingPort`.
- Ein Wert, den die Spezifikation als ungültig abweist, bleibt im Typ ausdrückbar (`tenantId`, `transition`, `reason`
  als `String`), damit die Umsetzung ihn mit dem Fehlercode abweist und nicht der Konstruktor mit einer Ausnahme.
- Datumsfelder sind `LocalDate` (Kalendertag, `SPEC-224` Nr. 1), Zeitpunkte `Instant`.

**Gelesen wurden (nicht geändert):** `SPEC-337`, `SPEC-338`, `SPEC-339`, `SPEC-340`, `SPEC-346`, `SPEC-356`, `SPEC-359`,
`SPEC-360`, `SPEC-361`, `SPEC-300`, `SPEC-314`, `SPEC-288`, `SPEC-110`, `SPEC-107`, `SPEC-302`, `SPEC-345`, `SPEC-350`,
`SPEC-368`, `SPEC-411`. Der Diff ändert keine Stelle der
Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`) und `slice-072`
ebenso (er ändert `open-iam-api`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in
`in-progress/`.

**Vorbedingung von `IdentitySource`:**
[`slice-140`](../done/slice-140-einstiegs-ports-des-kerns.md)
liegt in `done/`:
`IdentitySource.open` nimmt `OperatorBinding` (`SPEC-358` Nr. 1, `SPEC-357` Nr. 1),
den Typ von `OperatorBindingPort`.
Bis
dahin steht der Slice ohne diesen Punkt; die übrigen Ports und Verträge laufen davon unberührt.

**Vorbedingung der Fälle:** [`slice-148`](../done/slice-148-testkit-modul-der-iam-ports.md) liegt in `done/`:
Die Fälle der IAM-Ports und ihre Doubles liegen in `open-iam-testing`, nicht in `blf-testing`
([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)).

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
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** eingetreten; der Slice ist um `ISO-08` und `ISO-09`
  gekürzt, sie liegen bei `slice-152`.
- `SourceRecord.defect` ist ein Wahrheitswert; `IdentitySource.open` wirft eine `BlfException` mit einem der vier
  `SOURCE_*`-Codes, auch beim Durchlauf von `records()`, und liefert nie einen Teilinhalt (`SPEC-358` Nr. 1): Der Bau
  hält das in KDoc und `ErrorCode`, der Fall folgt in `slice-152` — **Ausgang:** weiter offen; Träger: `slice-152`;
  Trigger: Start von `slice-152`.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten; der Architect hat die Lücken in `SPEC-301` Nr. 8, `SPEC-341` Nr. 10,
  `SPEC-349` Nr. 7 und `SPEC-366` Nr. 10 geschlossen, zwei Stellen bleiben (nächste Zeilen).
- `IdentityLifecyclePort` (`execute`, `get`, `LifecycleCommand`, `IdentityLifecycleView`) ist Bau-Setzung; die
  Spezifikation nennt sie nicht — **Ausgang:** weiter offen; Träger: Architect (Zeile in der Spezifikation) oder ein
  Slice in `open/` des Planners; Trigger: Start der Umsetzung des Ports in `open-iam-identity`.
- Die wirksame Konfiguration einer Quelle ist über keine Operation lesbar — **Ausgang:** weiter offen; Träger:
  Entscheidung des Operators, danach `SPEC-366` Nr. 10; Trigger: seine Antwort.
- Die sieben fehlenden Lesungen von `IdentityDirectory`, `DormancyRecorder`, `AssignmentRevision`,
  `PrincipalIdentity`, `MatchAttributeDirectory` — **Ausgang:** weiter offen; Träger: `wave-005-iam` bzw. `slice-143`
  und `slice-166` (Halbsatz der Roadmap beim Planner); Trigger: Start des ersten Slice, der den Vertrag ruft.
- Die Lesart-Fragen `LF-123-1` und `LF-094-1` bis `-4` (Operator) berühren Stellen dieser Ports; eine abweichende
  Antwort ändert einen Port — **Ausgang:** weiter offen; Träger: Operator; Trigger: seine Antwort.
- Die Zeile `blf-testing` in §3 ist so zu lesen, dass sie `open-iam-testing` meint
  ([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)); ein Fall in `blf-testing` oder eine Kante von
  dort auf `open-iam-api` weist `make architecture-check` ab — **Ausgang:** eingetreten; das Modul entsteht mit
  `slice-148`, die Fälle mit `slice-152`.
- Mengen und Zählungen der Berichtstypen (`EXIT_PENDING`, `locks` an `TenantView`) haben in diesem Slice keinen Fall
  (Verifikation V-9) — **Ausgang:** weiter offen; Träger: die Umsetzung mit `QUE-E2E-053` bzw. `TEN-E2E-010`;
  Trigger: Start des Slice der Umsetzung.
- Die Namen einzelner Ports in `constructs` hält allein die Regel `ARCH-NEG-17` als Gruppe (Verifikation V-10) —
  **Ausgang:** weiter offen; Träger: `slice-147`; Trigger: Start von `slice-147`.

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

Gegenstand: `ISO-08` und `ISO-09` gehen an `slice-152`, die Umsetzung der Ports an `wave-005-iam`, die Quell-Adapter an
`wave-006-adapter`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. Der Architect schloss die Spec-Lücken nach dem Bau (Ports nach
  `SPEC-301`, `SPEC-341`, `SPEC-349`, `SPEC-366`, `TenantId` als finale Klasse); der Fall `JAV-01` hält die
  Aufrufbarkeit aus Java mit einem Proxy und Gegenproben. `make contract-test` führt 210 Fälle PASS. Beleg: Die drei
  Durchstich-Targets enden auf `main` (ac035252) mit Exit 0; seither änderten sich allein `JavaCallersTest.java`, Doku
  und Stempel, kein Code des Durchstichs. Die Verifikation fuhr 16 Mutationen, 12 waren rot; die zwei überlebenden
  Fälle (`TenantId`-Gleichheit, Überladungen im Abgleich) haben jetzt eigene Fälle und sind rot gesehen.
- **Was ging anders als geplant:** Der Plan sagte `ISO-08` und `ISO-09` zu; `open-iam-testing` besteht erst mit
  `slice-148`, die DoD ist gekürzt, die Fälle liegen bei `slice-152`. Der Review fand neun Fehlercodes in KDocs ohne
  `ErrorCode`, `Actor` statt `ActorRecord` und geratene Stellen ohne Grenze; die Verifikation fand eine DoD-Zeile zu
  `IdentityDirectory`, die mehr sagte als gebaut. Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-142-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-142-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Slice, dessen
  Fälle ein Modul brauchen, das ein anderer Slice erst anlegt, nennt diesen Slice als Start-Bedingung der Fälle und
  trägt die Fälle in einem Folge-Slice, nicht in der eigenen DoD; und eine DoD-Zeile, die eine Datei „abgleicht“, nennt,
  was sich an ihr ändert, sonst steht sie auf dem Gebauten. Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (Review F-1, Verifikation V-1, V-4)
  und `BEO-ALL/tragende-stelle-ohne-fall` (Verifikation V-7, V-8) traten wieder auf; die Funde stehen als Datei unter
  `evidence/`.
- **Folge-Slices:** `slice-152` (Fälle `ISO-08`, `ISO-09`, `SRC-CT`); die übrigen Punkte stehen mit Träger und Trigger
  in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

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
