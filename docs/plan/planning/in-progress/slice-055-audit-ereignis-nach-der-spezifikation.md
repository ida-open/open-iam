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

Löst [CO-004](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) Teil 4 für den gebauten Umfang
auf: `governance` samt `transition`, Rückgabe aus `blf_audit`, `content` für die Felder von `AuditEventDraft`. Was Teil 4
nicht trägt (Ereignis der Installation, übrige Felder von `AuditEvent`), steht dort als Rest mit Träger.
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

- [x] `AuditEventDraft.governance` trägt die Struktur nach `SPEC-314` Nr. 4 b) und c), geschachtelte Werte
      eingeschlossen; `PostgresAuditLog` speichert sie so, dass jedes Feld unverändert zurückkommt (`SPEC-441` Nr. 7);
      Fall mit geschachteltem Wert, Zeilenumbruch und `=` im Wert.
- [x] `AssignmentGate` setzt `transition` nach `SPEC-314` Nr. 4 b), auch bei einer Abweisung; `GanzerWegTest`
      unterscheidet Zuweisung und Entzug daran statt an `objectRef.version`; `AssignmentGateTest` hält `transition` und
      `validFrom` unter `make test`. Der flache Body von `RoleAssignmentChanged.v1` trägt `validFrom` in der Form nach
      `SPEC-268`; die Hüllform nach `SPEC-465` Nr. 1 und 2 (`payload`, `aggregateVersion`, `occurredAt`) liegt bei
      [`slice-071`](../open/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) (§1 und §2 dort).
- [x] `ChainedAuditWriter.content` und die kanonische Form folgen `SPEC-123` Manipulationserkennung a) (1) bis (3) für
      die Felder, die `AuditEventDraft` trägt: kein Schlüssel ohne Wert, auch verschachtelt, `occurredAt` nach
      `SPEC-268`, Maskierung nach RFC 8785; `drift` trägt `count` als Zahl und `found` als Wahrheitswert (`SPEC-123` g));
      Fall mit festem Testvektor, rot unter Mutation. Ein Ereignis der
      Installation (`installationId` statt `tenantId`) und die übrigen Felder von `AuditEvent` sind nicht Gegenstand
      (§3 Benannt statt gebaut, mit Träger).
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
  `SPEC-268`) ist nicht gebaut. Gebaut ist allein `validFrom` in der Form nach `SPEC-268` im flachen Body, den
  `AssignmentGate` schon führt; `SPEC-465` Nr. 4 setzt es in `payload`, und `occurredAt` steht im flachen Body als
  `Instant.toString()` neben dieser Form. Träger der Hüllform samt Zeitform:
  [`slice-071`](../open/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) (§1 und §2, eigener Punkt).
- Ein Ereignis der Installation (`installationId` statt `tenantId`, `SPEC-123` Manipulationserkennung a) (1)):
  `AuditEventDraft` führt `tenantId` als Pflicht, die Kettenwurzel ist der Hash der Mandantenkennung
  (`ChainedAuditWriter.content`, `Audit.kt`). Träger: Zeile `wave-003-persistenz` der Roadmap (`installationId` und
  Kettenwurzel der Installation), Trigger: Start des ersten Slice, der ein Ereignis der Installation schreibt;
  [`slice-136`](../open/slice-136-audit-und-aussteller-ports.md) ändert den Entwurf nicht.
- Die übrigen Felder von `AuditEvent` nach `SPEC-123` (etwa `decisionId`, `evaluations`, `lifecycle`,
  `chainMaintenance`): `AuditEventDraft` führt sie nicht; `slice-135` baut auf diesem Entwurf auf und trägt sie nicht.
  Träger: Zeile `wave-003-persistenz` der Roadmap (Audit-Kette), Trigger: Start des Slice, der ein solches Feld
  schreibt.
- Lesart zu `SPEC-123` a) (3): `auditId` und die Kennungen in `governance` sind Zeichenketten aus `UUID.toString()`
  (Kleinbuchstaben); eine sofort `ACTIVE` gesetzte Zuweisung bekommt ein Ereignis `CREATE`.
- Lesart zu `SPEC-123` a) (2): Leere Objekte und leere Listen in `before` und `after` entfallen auf jeder Tiefe samt
  Schlüssel (`AuditJson`), auch `permissions` oder `owners` einer Rolle; `SPEC-314` Nr. 4 c) sagt nicht, ob diese Felder
  optional sind. Weicht die Prüfoperation (`SPEC-123` a) (4)) ab, entsteht ein Hashfehler an unverändertem Ereignis.
  Träger: Zeile `wave-004-kern` der Roadmap, Trigger: Start des Slice, der `AuditVerifier` umsetzt.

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
  kanonische Form — **Ausgang:** entfallen. Die Maskierung folgt RFC 8785 (`CanonicalJsonTest`, `SecurityTest`; der
  Review rechnete beide Vektoren mit `jq -cjS` nach); `SPEC-255` Nr. 2 hat keinen Nutzer von `CanonicalJson` im Repo
  (Review F-8), die geteilte Schreibfunktion braucht keine zweite Form. Die Grenzen (Zahlen über 2^53, einzelne
  Surrogate) bleiben in §3 benannt, Träger die Zeile `wave-004-kern` der Roadmap.
- Kein Fall liest `occurred_at`, `governance` oder `drift` aus einer Spalte von PostgreSQL unter `make test`
  (Testumgebung, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); `PostgresAuditLogTest`
  liest die gebundenen Parameter, `KetteMitDriftTest` unter `make durchstich` die Spalten. Auflösungs-Trigger: ein
  Adapter-Test mit Testumgebung unter `make test` — **Ausgang:** weiter offen; Träger: Zeile `wave-003-persistenz` der
  Roadmap, Trigger: Start der Testumgebung mit PostgreSQL unter `make test` (Verifikation V-7).
- `Jcs` (Paketdateien) und `CanonicalJson` schreiben RFC 8785 getrennt, mit je eigener Maskierung; Auflösungs-Trigger:
  ein dritter Nutzer oder eine Änderung der Maskierung in einem von beiden — **Ausgang:** weiter offen; Träger: Zeile
  `wave-004-kern` der Roadmap (Review F-11), Trigger wie genannt.
- `DurchstichTest` und `NeuberechnungTest` rechnen die Kette aus `drift`, nicht aus `governance` nach; in ihren Ketten
  steht kein Ereignis der Governance. Auflösungs-Trigger: das erste Ereignis der Governance in einer dieser Ketten —
  **Ausgang:** weiter offen; Träger: Zeile `wave-005-iam` der Roadmap, Trigger wie genannt (Review F-11).
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten, behoben: `transition` und `validFrom` des `AssignmentGate` hielt unter `make test` kein Fall
  (Review F-7); `AssignmentGateTest` hält sie jetzt, die Mutationen stehen in §7.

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

- **Was hat funktioniert:** `AuditEventDraft` führt `governance` nach `SPEC-314` Nr. 4 b) und c) mit `transition` (auch
  bei einer Abweisung) und `drift` mit `count` als Zahl und `found` als Wahrheitswert; `PostgresAuditLog` speichert beide
  als kanonisches JSON, `ChainedAuditWriter.content` und `CanonicalJson` folgen `SPEC-123` Manipulationserkennung a)
  (1) bis (3), `GanzerWegTest` unterscheidet Zuweisung und Entzug an `transition`. Review
  (`docs/reviews/2026-12-03-slice-055.md`: 0 HIGH, 3 MEDIUM, 3 LOW, 5 INFO) und Verifikation
  (`docs/reviews/2026-12-03-slice-055-verifikation.md`: 0 HIGH, 4 MEDIUM, 3 LOW, 3 INFO) rechneten nach, statt dem
  Bauer zu glauben: der Review fuhr zehn Mutationen (neun rot, M7 äquivalent) und rechnete beide festen Vektoren mit
  `jq -cjS` und `sha256sum` unabhängig nach; das fand die Auslassung leerer Felder nur an der Oberfläche (F-1) und eine
  Sicherung ohne Fall (F-7). Die Verifikation hielt DoD, Plan und Code gegeneinander (V-9: alle 26 Felder von
  `Governance`, `transition` immer, Rest ohne Wert fehlt samt Schlüssel).
- **Was ging anders als geplant:** (1) Die DoD sagte mehr zu als der Plan baut: Zeile 3 den Spec-Absatz ganz, obwohl
  Ereignis der Installation und die übrigen Felder von `AuditEvent` fehlen (F-2); Zeile 2 berief sich auf `SPEC-465`
  Nr. 4, dessen Hüllform §3 ausschließt (F-3); `CO-004` Teil 4 war weiter als gebaut (V-4). Eingeschränkt vor der
  Closure, der Rest mit Träger (siehe Risiken und Folge-Slices). (2) Zwei Träger trugen nicht: `slice-136` kennt weder
  `installationId` noch `AuditEventDraft` (V-2), und `slice-055` und `slice-071` wiesen einander Inhalt und Hüllform
  von `RoleAssignmentChanged.v1` zu (V-3, Kreisverweis). `slice-136` hat drei Liefer-Punkte und nimmt keinen vierten;
  die Zusage steht jetzt als Halbsatz der Zeile `wave-003-persistenz` der Roadmap, die Hüllform als dritter Punkt in
  `slice-071`, der Rest von `CO-008` R-14 als R-14b. (3) F-1 wurde eingearbeitet: leere Objekte und Listen entfallen auf
  jeder Tiefe; diese Lesart stand in keinem Plan (V-5) und steht jetzt in §3, Träger die Prüfoperation. (4) Der Typ von
  `drift` war gebaut, stand aber in keiner DoD-Zeile (V-6); Zeile 3 nennt ihn jetzt, und die Nachzüge in der Zeile
  `wave-005-iam` der Roadmap, in `slice-125` §7 und in der Evidenz zu `slice-125` stehen als datierter Zusatz, die
  eingefrorene Closure-Notiz von `slice-125` ist nicht umgeschrieben. (5) Der Beleg des Bauers nannte `c757df88`, einen
  Commit ohne Platz auf dem Hauptzweig (V-1); die Verifikation fuhr neu.
- **Belege der Closure:** Die Durchstiche `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  liefen auf dem Hauptzweig-Commit `48157c18` je mit Exit 0, `make gates` ebenfalls (Verifikation von w3, Hauptbaum,
  V-1; ich habe die Durchstiche nicht neu gefahren, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 b)). Seit `48157c18` änderte sich auf `origin/main` keine Nicht-Markdown-Datei
  (`git diff --name-only 48157c18 origin/main`, ohne `.md`: leer); der Beleg gilt damit für den Stand dieser Closure.
  Die Mutation der Zusagen am `AssignmentGate`, die die Verifikation nicht fuhr (V-4, F-7), fuhr ich in einer
  Wegwerfkopie von `origin/main` `d3438292` (Code gleich `48157c18`), eine je Lauf mit `make test`: `Governance(CREATE, …)`
  der Abweisung als `END` — rot, `AssignmentGateTest` (Abweisung nennt `CREATE`); `validFrom` des Ereignisses `now` statt
  Beginn der Zuweisung — rot, `AssignmentGateTest` (Beenden, „nicht das Ende, der Beginn“); `Change(…, CREATE)` bei
  `assign` als `END` — rot, `AssignmentGateTest` (Zuweisen und Beenden). `make gates`: im Closure-Arbeitsbaum mit dem
  Inhalt dieser Closure Exit 0 (siehe unten).
- **Vorbehalte:** Der Review ist „gleiche Maschine, anderer Kontext“ (Modul 8: w1, Subagent). Die Verifikation lief
  auf w3, einer anderen Maschine als der Bauer. Die Closure-Notiz liest kein Reviewer der eigenen Notiz (der Planner
  schrieb sie). **Nacharbeit nach der Verifikation hat niemand nachgelesen:** die Änderungen dieser Closure an §1 bis
  §3 und §6 dieses Plans (DoD Zeile 3 mit `drift`, Träger, Lesart), an `slice-071` (dritter Punkt), `CO-004` (Teil 4b),
  `CO-008` (R-14, R-14b), der Roadmap und `slice-125` §7 — sie sind Zusagen, die erst der Slice mit Code löst. Der Review
  las `358aad7e`, die Verifikation `d55af845`.
- **Zweitleser der Spec-Commits** (`implement-slice.md` Schritt 21): keiner; der Diff des Slice ändert weder die
  Spezifikation noch die Sicht (Review, Negativbefund „Decken-Regel“), und diese Closure ändert sie nicht.
- **Doku-Update:** nein. Kein Dokument unter `docs/user`, `docs/developer` oder `harness/` nennt die Form von `governance`
  oder `drift` (`grep`: kein Treffer); die Spezifikation führt sie (`SPEC-123`, `SPEC-314`), und der Slice ändert sie
  nicht.
- **Benannt statt gebaut (`dod-sagt-ungebautes-zu`):** Ich las jede DoD-Zeile gegen „Benannt statt gebaut“ und §1. Zwei
  Zeilen sagten zu, was dort steht: Zeile 3 (Ereignis der Installation, übrige Felder von `AuditEvent`) und Zeile 2
  (Hüllform von `RoleAssignmentChanged.v1`); beide sind eingeschränkt oder tragen den Rest mit Träger (§3). Nicht gebaut
  und nicht zugesagt: `fromState` und `toState`, Felder von `governance` außer den fünf, die ein Weg setzt, Zahlen über
  2^53 und einzelne Surrogate in `CanonicalJson`, Umrechnen bestehender Ketten.
- **Lesarten und Spec-Lücken** (Review F-9, Spec-Lücken 1 bis 6 des Auftrags): `auditId` und die Kennungen in `governance`
  sind `UUID.toString()` (Kleinbuchstaben); eine sofort `ACTIVE` gesetzte Zuweisung bekommt ein Ereignis `CREATE`; leere
  Objekte und Listen in `before` und `after` entfallen auf jeder Tiefe. Keine verengt oder erweitert einen Satz des
  Lastenhefts, es sind Lücken der Spezifikation; die Frage an den Operator entfällt, die Lesarten stehen in §3 und
  tragen ihren Träger (Prüfoperation, Zeile `wave-004-kern`).
- **CO-004:** Teil 4 aufgelöst für die Felder von `AuditEventDraft`; Teil 4b (Installation, übrige Felder von
  `AuditEvent`) trägt die Zeile `wave-003-persistenz` der Roadmap. Der Carveout bleibt aktiv (Teile 1 bis 3: `slice-053`);
  die Verifikationskästchen zu `slice-055` und Mutationen stehen in seiner Datei, Geschichte nachgezogen. **CO-008:** R-14
  aufgelöst für `validFrom`, Rest als R-14b (Träger `slice-071`).
- **Steering-Loop-Eintrag:** Eine geschärfte Regel (Planner-Griff, kein Sensor), eine benannte Spec-Lücke; sechs Fälle
  tragen vorhandene, verkörperte Klassen, die Zahl der Belege steht dahinter:
  1. **Geschärfte Regel (Klasse `uebergebener-befund-ohne-traeger`, schon verkörpert):** Ein Satz „Träger: `slice-N`“
     trägt die Zusage erst, wenn §1, §2 oder §3 von `slice-N` das Feld nennt. Beim Benennen eines Trägers `git grep` des
     Feldes in `docs/plan/planning/` und im Träger lesen; zwei Slices, die einander einen Gegenstand zuweisen, sind ein
     Kreis, kein Träger (`slice-055` und `slice-071`, `slice-136`). Hat der Träger keinen Platz (≤ 3 Liefer-Punkte), geht
     der Halbsatz in die Roadmap-Zeile der Welle mit Trigger. Kein Sensor; Träger der Regel bleiben Review und
     Verifikation, die Prüffrage bleibt Handgriff des Planners beim Schnitt.
  2. **Benannte Spec-Lücke:** `SPEC-314` Nr. 4 c) sagt nicht, welche Felder von `before` und `after` optional sind
     (`permissions`, `owners`, `approvers`); `SPEC-123` a) (2) streicht allein „optionale“. Der Code streicht jedes leere
     Objekt und jede leere Liste auf jeder Tiefe; weicht die Prüfoperation ab, entsteht ein Hashfehler an unverändertem
     Ereignis. Die Lücke ist benannt, nicht geschlossen; Träger: Zeile `wave-004-kern` der Roadmap (Trigger: Start des
     Slice, der `AuditVerifier` umsetzt), dort wird sie in der Spezifikation geschlossen oder trägt eine Kennung.
  Fälle je Klasse (Evidenz `evidence/slice-055.md`): `BEO-ALL/tragende-stelle-ohne-fall` (F-7; 42 Belege),
  `BEO-ALL/dod-sagt-ungebautes-zu` (F-2, F-3, V-4; 18), `BEO-ALL/uebergebener-befund-ohne-traeger` (V-2, V-3, V-7; 32),
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-1; 9), `BEO-ALL/auslassung-ohne-benennung` (F-1, V-5; 13),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-4, F-6; 12). Alle sechs stehen auf `verkörpert`; die Schwelle von
  drei ist lange überschritten, es ist kein Ausgang zu vergeben und kein Lese-Schritt fällig.
- **Beobachtungs-Register (`../observations/`):** sechs Dateien `evidence/slice-055.md`, je eine in den genannten
  Klassen; keine neue Klasse. `BEO-ALL/abweichung-gedeckt-von-proposed-adr` trifft nicht zu: [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)
  steht auf `Accepted`, keine Abweichung hängt an einer `Proposed`-ADR. Die Evidenz zu `slice-125`
  (`uebergebener-befund-ohne-traeger`) trägt einen datierten Zusatz: Vorarbeit und Träger des Typs von `drift` stehen in
  §1 und §3, nicht in §6.
- **Die drei Paarungen:** (a) *Anker*: kein Eintrag trägt `liegt in`, nichts ist verkörpert, die Prüfung ist leer; (b)
  *Folge-Slice*: `slice-071` (Hüllform, dritter Punkt) und `slice-053` (`CO-004` Teile 1 bis 3); die Träger der „weiter
  offen“-Ausgänge sind Zeilen der Roadmap (`wave-003-persistenz`, `wave-004-kern`, `wave-005-iam`, Wortlaut geprüft);
  (c) *Register*: alle sechs `BEO-ALL/…` existieren als Verzeichnis, jedes trägt ein nicht leeres `evidence/`. Das
  Kästchen steht nach [ADR-0075](../../adr/0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md) Nr. 5 gesetzt;
  die Welle-Closure prüft die Paarungen in der Sache.
- **Folge-Slices:** keiner neu angelegt; kein „weiter offen“ ohne Träger. `slice-071` (open) trägt die Hüllform,
  `slice-136` bleibt unverändert, `CO-004` Teil 4b und die Lesart tragen Zeilen der Roadmap.
- **Risiken aus §6:** siehe dort, Ausgang gesetzt (eines entfallen, drei weiter offen mit Träger, eines eingetreten und
  behoben).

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
