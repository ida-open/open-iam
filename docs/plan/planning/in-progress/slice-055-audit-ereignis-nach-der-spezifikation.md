# Slice slice-055: Audit-Ereignis nach der Spezifikation: governance, transition und kanonischer Inhalt

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
(Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

**Berührte Spec-Stellen:** `SPEC-314` · `SPEC-441` · `SPEC-123` · `SPEC-249` · `SPEC-268` · `SPEC-465`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-055`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Audit-Ereignis führt `governance` in der Struktur von `SPEC-314` Nr. 4 b) und c) samt `transition`, die
Kette gibt es verlustfrei zurück (`SPEC-441` Nr. 7), und `eventHash` geht über den kanonischen Inhalt nach `SPEC-123`
Manipulationserkennung a) (1) bis (3). Der Slice gehört zum Umfang von `wave-002-ports`, weil er `AuditEventDraft` in
`blf-api` ändert; die Roadmap führt ihn dort. Er berührt `blf-api`, `blf-security`, `blf-model`, den Adapter und
`open-iam-access`, weil Form, Speicherung und Hash eines Ereignisses nur zusammen nachrechenbar sind: Wer allein die
Form ändert, bricht die Nachrechnung der Kette.

Vorarbeit durch [`slice-125`](../done/slice-125-eigentumsnachweis-bei-vorhandenem-account.md): Das Feld
`drift` von `AuditEventDraft` (Typ `Map<String, String>`), seine Aufnahme in den kanonischen Inhalt nur dort, wo es
nicht leer ist, die Spalte `drift` von `blf_audit` und die vier Leser der Kette (`DurchstichTest`, `NeuberechnungTest`,
`GanzerWegTest`, `Pruefung.kt`) stehen dort schon. Offen für diesen Slice: der Typ von `count` (Zahl) und `found`
(Wahrheitswert) nach `SPEC-123` g) gegen die Zeichenketten der Map; Merge-Pfad für `AuditEventDraft` und
`ChainedAuditWriter.content`.

Löst [CO-004](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) mit seinem Teil 4 auf.
Befunde: Verifikation von `slice-042` V-1 und V-2, Verifikation von `slice-044` V-1 und V-2, Review von `slice-044` F-2,
Review von `slice-039` F-10.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `AuditChainStore.records` als Operation und die Prüfoperation (`SPEC-222`) — Umfang von `wave-002-ports` und
  `wave-003-persistenz`; hier allein die Speicherform, die sie voraussetzen.
- Werte von `approver`, `before` und `after` — sie entstehen erst mit Genehmigung und Rezertifizierung (`wave-005-iam`);
  hier trägt der Typ sie, der Weg füllt sie nicht.
- Umrechnen bestehender Ketten — außerhalb der Testinstanzen gibt es keine.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `AuditEventDraft.governance` trägt die Struktur nach `SPEC-314` Nr. 4 b) und c), geschachtelte Werte
      eingeschlossen; `PostgresAuditLog` speichert sie so, dass jedes Feld unverändert zurückkommt (`SPEC-441` Nr. 7);
      Fall mit geschachteltem Wert, Zeilenumbruch und `=` im Wert.
- [ ] `AssignmentGate` setzt `transition` nach `SPEC-314` Nr. 4 b), auch bei einer Abweisung; `GanzerWegTest`
      unterscheidet Zuweisung und Entzug daran statt an `objectRef.version`; `AssignmentGateTest` hält `transition` und
      `validFrom` unter `make test`. Der flache Body von `RoleAssignmentChanged.v1` trägt `validFrom` in der Form nach
      `SPEC-268`; die Hüllform nach `SPEC-465` Nr. 1 und 2 (`payload`, `aggregateVersion`, `occurredAt`) liegt bei
      [`slice-071`](../open/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) (§3 Benannt statt gebaut).
- [ ] `ChainedAuditWriter.content` und die kanonische Form folgen `SPEC-123` Manipulationserkennung a) (1) bis (3) für
      die Felder, die `AuditEventDraft` trägt: kein Schlüssel ohne Wert, auch verschachtelt, `occurredAt` nach
      `SPEC-268`, Maskierung nach RFC 8785; Fall mit festem Testvektor, rot unter Mutation. Ein Ereignis der
      Installation (`installationId` statt `tenantId`) und die übrigen Felder von `AuditEvent` sind nicht Gegenstand
      (§3 Benannt statt gebaut, mit Träger).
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
| `blf-api` (`Audit.kt`) | update | `Governance` (Struktur nach `SPEC-314` Nr. 4 b), `Approver`) und `Drift` (`count` Zahl, `found` Wahrheitswert) statt `Map<String, String>`; beide optional im `AuditEventDraft` |
| `blf-model` (`AuditJson`, neu) | neu | JSON-Form von `governance` und `drift`: fehlender Wert fehlt samt Schlüssel, Zeitpunkt nach `SPEC-268`, Lesen aus der Spalte |
| `blf-model` (`CanonicalJson`) | update | Maskierung nach RFC 8785 (`\b \t \n \f \r` statt `\u00xx`) |
| `blf-security` (`ChainedAuditWriter`) | update | kanonischer Inhalt nach `SPEC-123` Manipulationserkennung a) (1) bis (3): kein `null`, `occurredAt` nach `SPEC-268` |
| `blf-persistence-postgresql` (`PostgresAuditLog`, `build.gradle.kts`) | update | Spalten `governance` und `drift` als kanonisches JSON statt `Schlüssel=Wert`; `occurred_at` in der Form des Hashes (`SPEC-268`, Millisekunden); Kante zu `blf-model` |
| `open-iam-access` (`AssignmentGate`) | update | `transition` (`CREATE`, `END` mit `endReason`), auch bei Abweisung; `validFrom` im Ereignis `RoleAssignmentChanged.v1` |
| `open-iam-provisioning` (`OrderWriter`) | update | `Drift` statt Map |
| `referenzanwendung` (`GanzerWegTest`, `ProzessTest`, `DurchstichTest`, `NeuberechnungTest`, `KetteMitDriftTest`, `messung/Pruefung.kt`; `Kette.kt` entfällt) | update | die Leser der Kette lesen die Spalten über `AuditJson`; `GanzerWegTest` unterscheidet Zuweisung und Entzug an `transition` |
| Tests `CanonicalJsonTest`, `AuditJsonTest`, `SecurityTest`, `PostgresAuditLogTest`, `KontoEigentumTest` | update bzw. neu | feste Vektoren, Round-Trip, Maskierung, Auslassung auch verschachtelt, `occurred_at` |
| `open-iam-access` (`AssignmentGateTest`, neu unter `src/test`) | neu | `transition` und `validFrom` von Zuweisen, Abweisen und Beenden unter `make test`, gegen Speicher im Arbeitsspeicher |

**Gelesen wurden** (nicht geändert): `SPEC-463` Nr. 3 (`Jcs`, RFC 8785 für Paketdateien), `SPEC-255` Nr. 2,
`SPEC-222` Nr. 4 und 5, `SPEC-481`, `PackageJson.kt`, `SPEC-315` Nr. 3 und 4, `SPEC-465` Nr. 1 und 4. `Jcs` und
`CanonicalJson` führen die Maskierung je für sich (§6).

**Benannt statt gebaut:**

- Die Felder von `governance` außer `transition`, `identityId`, `roleId`, `assignmentId` und `endReason` setzt kein Weg;
  der Typ trägt sie (siehe §1).
- `fromState` und `toState` setzt `AssignmentGate` nicht; `SPEC-314` Nr. 4 b) führt beide als optional.
- Eine ganze Zahl über 2^53 hat in `CanonicalJson` keine Form nach RFC 8785 (Doppelwert); es schreibt jede `Long` als
  ganze Dezimalzahl und prüft die Grenze nicht.
- Einzelne Surrogate in Zeichenketten weist `CanonicalJson` nicht ab (RFC 8785 verlangt Wohlgeformtheit); die Paketdatei
  weist sie ab (`SPEC-463` Nr. 2).
- Die Hüllform der Outbox-Nachricht nach `SPEC-465` Nr. 1 und 2 (`payload`, `aggregateVersion`, `occurredAt` nach
  `SPEC-268`) ist nicht Gegenstand; `AssignmentGate` schreibt `validFrom` in der Form nach `SPEC-268` in den flachen
  Body, den es schon führt, daneben `occurredAt` als `Instant.toString()`. Träger:
  [`slice-071`](../open/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) (`EventWriter`).
- Ein Ereignis der Installation (`installationId` statt `tenantId`, `SPEC-123` Manipulationserkennung a) (1)):
  `AuditEventDraft` führt `tenantId` als Pflicht, die Kettenwurzel ist der Hash der Mandantenkennung. Träger:
  [`slice-136`](../open/slice-136-audit-und-aussteller-ports.md) (Audit- und Aussteller-Ports).
- Die übrigen Felder von `AuditEvent` nach `SPEC-123` (etwa `decisionId`, `evaluations`, `lifecycle`,
  `chainMaintenance`): `AuditEventDraft` führt sie nicht; `slice-135` baut auf diesem Entwurf auf und trägt sie nicht.
  Träger: Zeile `wave-003-persistenz` der Roadmap (Audit-Kette), Trigger: Start des Slice, der ein solches Feld
  schreibt.
- Lesart zu `SPEC-123` a) (3): `auditId` und die Kennungen in `governance` sind Zeichenketten aus `UUID.toString()`
  (Kleinbuchstaben); eine sofort `ACTIVE` gesetzte Zuweisung bekommt ein Ereignis `CREATE`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-002-ports` ist eröffnet und führt diesen Slice in ihrer Slice-Liste; die
Änderung an `Audit.kt` gehört zu deren Signaturstand.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die verlustfreie Speicherform verlangt eine Änderung am
  Schema des Audits über `blf_audit` hinaus; die gehört dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): Ein anderer Slice von `wave-002-ports` legt `AuditEventDraft` anders
  fest, als dieser Slice ihn braucht.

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

- `CanonicalJson` dient auch der Form nach `SPEC-255` Nr. 2; weicht die von RFC 8785 ab, braucht das Audit eine eigene
  kanonische Form — **Ausgang:** bei Closure.
- Kein Fall liest `occurred_at`, `governance` oder `drift` aus einer Spalte von PostgreSQL unter `make test`
  (Testumgebung, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); `PostgresAuditLogTest`
  liest die gebundenen Parameter, `KetteMitDriftTest` unter `make durchstich` die Spalten. Auflösungs-Trigger: ein
  Adapter-Test mit Testumgebung unter `make test` — **Ausgang:** bei Closure.
- `Jcs` (Paketdateien) und `CanonicalJson` schreiben RFC 8785 getrennt, mit je eigener Maskierung; Auflösungs-Trigger:
  ein dritter Nutzer oder eine Änderung der Maskierung in einem von beiden — **Ausgang:** bei Closure.
- `DurchstichTest` und `NeuberechnungTest` rechnen die Kette aus `drift`, nicht aus `governance` nach; in ihren Ketten
  steht kein Ereignis der Governance. Auflösungs-Trigger: das erste Ereignis der Governance in einer dieser Ketten —
  **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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
