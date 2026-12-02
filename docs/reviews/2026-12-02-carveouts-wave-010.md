# Review-Report: Carveouts und Folge-Slices zum dritten Closure-Punkt von wave-010-durchstich — 2026-12-02

**Review-Art:** Plan-Review (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Drei Review-Arten), geprüft gegen
`v7.0.0` · `regelwerk/modul-07-carveouts.md` §Ziel-Form: Carveout und §Werkzeug-Wahl,
`v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice, die Welle `wave-010-durchstich` §3 Nr. 3, die
Roadmap (Nächste Wellen) und die Hard Rules in `AGENTS.md` §3. Nicht gegen eine DoD.

**Gegenstand:** Commits `0b978a9` (`slice-051`, `slice-052`, `slice-053` neu in `open/`; Planänderung an `slice-006`)
und `1689b88` (`CO-002` bis `CO-005`, Index `docs/plan/carveouts/README.md`), geschrieben von einem Planner auf w3.
Geprüft im Arbeitsbaum `open-iam-review-co`, Zweig `review-co`, Stand `1689b88`. Nicht Gegenstand: der angekündigte
Carveout mit `slice-054` und die Spec-Lücken, die w1 gesondert schreibt.

**Skill:** `.harness/skills/reviewer.md` @ Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-02 · Rechner
open-iam-w2.

**Vorbehalt:** w2 hat `slice-043` aus derselben Welle gebaut und `slice-044` verifiziert (Bericht
`2026-12-01-slice-044-verifikation.md`, Quelle von V-7 in `CO-005`). An Carveouts und Folge-Slices war w2 nicht
beteiligt. Die Zuordnungen des Planners sind hier nicht übernommen, sondern gegen §7 der Slices und die Berichte neu
gelesen.

**Zur Spalte „Vorschlag“:** Der Skill verbietet Lösungsvorschläge. Die Zeile nennt deshalb, welche Entscheidung fehlt
und welche Rolle sie trifft, nicht den Wortlaut.

**Eingangs-Kontext:**

- `git show 0b978a9 1689b88`; `docs/plan/carveouts/` samt `done/CO-001-*`; `slice-048` und `slice-006` in `open/`
- §3 und §7 von `slice-039` bis `slice-044` in `done/`; die Reviews, Nachschauen und Verifikationen dieser Slices vom
  2026-12-01 unter `docs/reviews/`
- `wave-010-durchstich` (§3 bis §6); `docs/plan/planning/in-progress/roadmap.md` (Nächste Wellen, Meilensteine)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e); `SPEC-095` b) und c),
  `SPEC-441` Nr. 3, `SPEC-446` Nr. 2 und 3
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Proposed)
- Code-Stellen, die die Carveouts als Geltungs-Konfiguration nennen (`OrderProcessor.kt`, `OrderStateMachine.kt`,
  `DesiredStateRecorder.kt`, `Basiskomposition.kt`, `KeycloakTarget.kt`, `Persistence.kt`, `PostgresStores.kt`,
  `PostgresUnitOfWork.kt`, `ObjectComponent.kt`, `durchstich.sql`, `realm-openiam-ziel.json`, `repo.mk`)
- Vorlagen `v7.0.0` · `templates/docs/plan/carveouts/` und `templates/docs/plan/planning/slice.template.md`
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

F-1 MEDIUM | quelle: `wave-010-durchstich` §3 Nr. 3; `v7.0.0` · `regelwerk/modul-07-carveouts.md` | verifizierbar: nein
klasse: Übergebene Abweichung ohne Ausgang

- Pfad: §7 von `slice-039`, `slice-041`, `slice-042` · „Offene Abweichungen zwischen Spezifikation und Code — hier
  nicht entschieden, übergeben an den Closure-Trigger“, jeweils Punkt 1 (die Liste „benannt statt gebaut“).
- Befund: Die Carveouts nehmen aus diesen Listen allein `slice-041` §3 Nr. 6, einen Teil von Nr. 9 und einen Teil von
  Nr. 10 auf. Mehrere Punkte sind gebaut und weichen ab, statt zu fehlen, und haben in beiden Commits keinen Ausgang:
  `slice-039` Nr. 13 (UUID-Form statt `SPEC-494`) und Nr. 14 (`CauseSet` ohne `origins`); `slice-041` §3 Nr. 1
  (Sollzustand `ACTIVE`), Nr. 3 (externe Kennung als Paar auch für Identitäten), Nr. 8 (`QUARANTINED` mit
  `SCOPE_VIOLATION` nach verlorener Antwort), Nr. 10 (Werte als Text gegen `SPEC-470` Nr. 4, `get` mit Sperre),
  Nr. 13 (kein Auftrag ohne Abgleichswert gegen `SPEC-340` Nr. 7 d)), Nr. 14 (Gleichheit von `TargetGrant` gegen
  `SPEC-452` Nr. 2 e)), Nr. 15 (Lease nicht verlängert, Gruppengröße 50); `slice-042` (`CommandRejected`, Felder der
  Befehle in `blf-model` statt nach `SPEC-457`, `RoleAssignmentChanged.v1` ohne `validFrom` gegen `SPEC-465` Nr. 4,
  Übernahme ohne `EXCLUSIVE`, `END_ASSIGNMENT` ohne Sperre der Identität); `slice-041` Punkt 9 (`WRITE_BUDGET`, F-10).
- Szenario: Die Welle schließt mit `CO-002` bis `CO-005` und den Spec-Änderungen von w1. `wave-002-ports` und
  `wave-003-persistenz` bauen nach `wave-010-durchstich` §5 auf dem auf, was der Durchstich gezeigt hat, und übernehmen
  etwa das Ereignis ohne `validFrom` oder die Abweisung nach einer verlorenen Antwort als Stand, den niemand
  entschieden hat. Der dritte Closure-Punkt gilt dann als erfüllt, ohne es zu sein.
- Vorschlag: Ob der angekündigte Carveout mit `slice-054` diese Punkte trägt, sagt kein Artefakt. Je Punkt entscheidet
  der Planner bzw. Architect einen der drei Ausgänge aus §3 Nr. 3, vor der Closure der Welle.

F-2 MEDIUM | quelle: `wave-010-durchstich` §3 Nr. 3; Kein Pfeil ohne benennbares Artefakt (Modul 8) | verifizierbar:
nein
klasse: Zuordnung der übergebenen Punkte ohne Artefakt

- Pfad: `docs/plan/carveouts/README.md` · „Sie nehmen Abweichungen des Codes von der Spezifikation aus, die allein
  Review und Verifikation fangen.“; `slice-053` §1 · „Übrige Punkte aus „benannt statt gebaut“ von `slice-039` […] —
  übriger Umfang von `wave-003-persistenz`.“
- Befund: Keine Datei hält fest, welcher übergebene Punkt welchen Ausgang hat und nach welchem Maß ein Punkt als
  „Abweichung“ gilt, die einen der drei Ausgänge braucht, oder als „nicht gebaut“, den eine spätere Welle trägt. Eine
  Zeile der Roadmap ist keiner der drei Ausgänge aus §3 Nr. 3. Dass `slice-053` §1 einen Teil der Liste von
  `slice-039` (Nr. 2, 3, 6, 7, 8) an `wave-003-persistenz` gibt, ist eine Abgrenzung dieses Slice, keine Entscheidung
  der Welle; Nr. 4, 5 und 9 bis 12 nennt keine Stelle. Die Zuordnung dieses Reports steht unten (§Zuordnung).
- Szenario: Planner (Code), w1 (Spec) und der Carveout mit `slice-054` arbeiten getrennt. Die Closure kann nicht
  zeigen, dass „jede“ Abweichung entschieden ist; Doppelungen und Lücken zwischen den drei Teilen fallen erst auf, wenn
  ein späterer Slice auf einen Punkt stößt. Die Häufung `BEO-ALL/auslassung-ohne-benennung` (6×) wiederholt sich dann
  auf Ebene der Welle.
- Vorschlag: Planner legt das Maß und die Zuordnung je übergebenem Punkt als Artefakt der Closure fest (etwa im
  Entwurf von `wave-010-durchstich-results.md`); die Closure prüft dagegen.

F-3 MEDIUM | quelle: `SPEC-446` Nr. 2, `SPEC-401` Nr. 3;
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 2 | verifizierbar: ja
(`grep "CREATE TABLE" durchstich.sql`)
klasse: Carveout deckt dieselbe Abweichung nur an einer Stelle

- Pfad: `docs/plan/carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md` · „`iam_identity_lifecycle`
  steht im Schema der Referenzanwendung statt in einer Schemaressource von `open-iam-identity`“.
- Befund: Dieselbe Abweichung trifft drei weitere Tabellen von IAM-Modulen in
  `referenzanwendung/src/main/resources/schema/durchstich.sql`: `iam_target_pair`, `iam_provisioning_order`
  (`open-iam-provisioning`, `slice-041` §3 Nr. 10 „Schemaressource des Moduls“) und `iam_role_assignment`
  (`open-iam-access`). `CO-004` und `slice-053` nennen allein `iam_identity_lifecycle`. Ebenso nimmt `CO-004` den
  fehlenden `CommandLedger` allein für `ObjectComponent` aus; die Prozessbefehle aus `slice-042` laufen nach dessen §3
  („`SPEC-401` … kein `CommandLedger`“) ebenfalls ohne ihn und stehen in keinem Geltungsbereich.
- Szenario: `slice-053` liefert seine DoD, der Trigger von `CO-004` ist eingetreten, der Carveout wandert nach
  `done/`. Drei Tabellen bleiben im Schema der Anwendung und die Prozessbefehle ohne Ledger, und kein aktiver Carveout
  sagt das noch.
- Vorschlag: Planner entscheidet, ob Geltungsbereich, Trigger und DoD die übrigen Stellen aufnehmen oder ob sie einen
  eigenen Ausgang bekommen.

F-4 MEDIUM | quelle: `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (≤ 3 Liefer-Punkte);
`v7.0.0` · `regelwerk/modul-07-carveouts.md` (Folge-Slice) | verifizierbar: nein
klasse: Lieferung im Ziel ohne DoD-Zeile

- Pfad: `docs/plan/planning/open/slice-006-rechtebegrenzung-in-den-zielen.md` · „ihr Umstellen ist die erste
  Erprobung, mit `make durchstich-keycloak` grün“; `CO-002` Auflösungs-Trigger Nr. 2 · „Träger ist `slice-006`“.
- Befund: Die Planänderung bringt eine Lieferung in den Slice — geänderte Datei
  `referenzanwendung/keycloak/realm-openiam-ziel.json` und ein grüner Lauf —, die weder in der DoD noch in der
  Plan-Tabelle §3 steht (dort allein `spec/`, `docs/plan/adr/`, Belege, `docs/user/`). Gezählt nach Modul 5 ist das
  ein vierter Liefer-Punkt neben drei bestehenden. DoD Punkt 1 ist erfüllt, sobald der Punkt in §1 einen Ausgang hat,
  auch „weiter offen in einem Folge-Slice“. Der Slice ist ohne Welle, sein Start verlangt Testumgebungen „der
  betroffenen Ziele“ (darunter Anbieter-Ziele ohne Compose), und seine Rückführung zerlegt „je Zielfamilie“.
- Szenario: `slice-006` schließt nach seiner DoD, der Keycloak-Punkt bekommt den Ausgang „Folge-Slice“, die
  Realm-Datei trägt weiter `manage-users`. Oder Keycloak wandert per Rückführung in einen neuen Slice. In beiden Fällen
  hat Nr. 2 des Triggers von `CO-002` keinen Träger mehr, und der Carveout ist nach Modul 7 de facto permanent.
- Vorschlag: Planner entscheidet, ob die Umstellung eine DoD-Zeile in `slice-006` wird (dann mit Prüfung, ob der
  Slice noch passt) oder einen eigenen Slice bekommt, auf den `CO-002` zeigt.

F-5 MEDIUM | quelle: `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (höchstens zwei
Schichten, Schnitt nach Lieferwert) | verifizierbar: nein
klasse: Folge-Slice bündelt Carveout-Inhalt statt Lieferwert

- Pfad: `docs/plan/planning/open/slice-053-commandledger-verletzungen-und-schemaressource.md` §3 · Zeilen
  `blf-security` / `blf-engine`, `blf-persistence-postgresql`, `open-iam-identity`, Schema der Referenzanwendung.
- Befund: Der Slice hat drei Liefer-Punkte, berührt aber Kern (`blf-security`, `blf-engine`), Adapter
  (`blf-persistence-postgresql`), ein IAM-Modul und die Komposition — mehr als zwei Schichten. Die drei Punkte haben
  verschiedene Vorbedingungen: Der `CommandLedger` braucht nach `CO-004` die Deklaration aus `wave-002-ports`
  (Rückführung in §4 genannt), `RecordViolation` allein den Adapter, die Schemaressource die Ableitung nach
  `SPEC-256`. Zusammen hält sie allein, dass sie in `CO-004` stehen.
- Szenario: Der Ledger stößt beim Start auf die fehlende Deklaration, der Slice geht nach §4 zurück nach `next/`.
  `RecordViolation` und die Schemaressource, die ohne ihn lieferbar wären, warten mit, und der Trigger von `CO-004`
  (alle drei Zusagen) bleibt für alle drei offen.
- Vorschlag: Planner prüft den Schnitt gegen Modul 5 vor der Eröffnung von `wave-003-persistenz`.

F-6 LOW | quelle: [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
(Proposed) | verifizierbar: ja (`grep realm-openiam-ziel`, `repo.mk` Zeile `durchstich-ganzer-weg`)
klasse: Trigger prüft weniger Targets als die Änderung berührt

- Pfad: `CO-002` Auflösungs-Trigger Nr. 2 · „und `make durchstich-keycloak` läuft damit grün“; ebenso `slice-006` §1.
- Befund: `make durchstich-ganzer-weg` ruft dasselbe Skript mit derselben `compose-keycloak.yaml` und Realm-Datei
  auf. Trigger und Slice nennen allein `make durchstich-keycloak`. Nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) belegt ein Slice, der
  `referenzanwendung/` ändert, jeden betroffenen Target-Lauf in seiner DoD; `slice-006` hat dafür keine Zeile.
- Vorschlag: Planner nimmt bei der Entscheidung zu F-4 beide Targets auf.

F-7 LOW | quelle: `v7.0.0` · `regelwerk/modul-07-carveouts.md` (Trigger ohne Rückfrage beurteilbar) | verifizierbar:
nein
klasse: Trigger des Carveouts und DoD des Folge-Slice verschieden streng

- Pfad: `CO-002` Trigger Nr. 1 · „mit je einem Fall zu V-2, V-3 und V-5, der unter Mutation rot wird“; `slice-048`
  DoD · „durch Test belegt“ (V-2, V-5).
- Befund: `slice-048` verlangt „rot unter Mutation“ allein für V-3. Liegt `slice-048` nach seiner DoD in `done/`, ist
  Nr. 1 des Triggers für V-2 und V-5 nicht beobachtet, und der Carveout-Audit muss nachfragen.
- Vorschlag: Planner gleicht Trigger und DoD an.

F-8 LOW | quelle: `v7.0.0` · `regelwerk/modul-07-carveouts.md` (Trigger ohne Rückfrage beurteilbar) | verifizierbar:
nein
klasse: Trigger des Carveouts und DoD des Folge-Slice verschieden streng

- Pfad: `CO-005` Auflösungs-Trigger · „`make durchstich-ganzer-weg` prüft je Ausgang des Wegs ein Ereignis der
  Provisionierung“; `slice-051` DoD · „Jeder Ausgang, den der Weg kennt — `VERIFIED`, `PERMANENT_FAILURE`,
  `QUARANTINED` und das Verwerfen als überholt“.
- Befund: Der ganze Weg erreicht allein `VERIFIED` (Zuweisung und Entzug). Nach der einen Lesart prüft
  `GanzerWegTest` nur diese Ereignisse, nach der anderen müsste der Weg alle vier Ausgänge erzeugen. Welche gilt, sagt
  weder Trigger noch DoD.
- Vorschlag: Planner legt fest, welche Ausgänge der ganze Weg und welche die Fälle der Provisionierung belegen.

F-9 LOW | quelle: Maintainability (Fundstelle zitiert) | verifizierbar: ja
klasse: Befund-Fundstelle falsch zitiert

- Pfad: `CO-004` · „`slice-039` §3 Nr. 1“ (als Link auf den Slice); `slice-053` §1 · „`slice-039` §3 Nr. 1“;
  `CO-002` Geltungs-Konfiguration · „`OrderProcessor.kt` | Zugang zum Ziel | dieselbe `SecretRef` in jedem Mandanten“.
- Befund: §3 von `slice-039` führt „benannt statt gebaut“ als Fließtext ohne Nummern; Nr. 1 steht in §7, Liste der
  offenen Abweichungen. In `OrderProcessor.kt` steht weder „Zugang zum Ziel“ noch `SecretRef`; die Stelle ist
  `bindings[current.targetId]`, die `SecretRef` steht in `Basiskomposition.kt` (`KEYCLOAK_SECRET`).

F-10 LOW | quelle: Roadmap §Nächste Wellen („Welle-Dateien und Slices entstehen erst bei der Eröffnung einer Welle“);
`v7.0.0` · `regelwerk/modul-06-roadmap.md` | verifizierbar: nein
klasse: Start-Trigger hängt an einer Aufnahme, die niemand auslöst

- Pfad: `slice-052` §4 · „`wave-002-ports` ist eröffnet und führt diesen Slice in ihrer Slice-Liste“; ebenso
  `slice-053` für `wave-003-persistenz`; Kopf beider · „**Welle:** ohne Welle“.
- Befund: Beide Slices gehören nach §1 zum Umfang einer Welle, tragen aber keine, und ihr Start setzt voraus, dass die
  Welle sie bei der Eröffnung aufnimmt. Die Roadmap nennt sie in „Wichtigste Slices“ nicht. Inhaltlich passen sie:
  `wave-002-ports` führt die Port-Deklarationen von `blf-api`, `wave-003-persistenz` den Adapter und `blf-security`.
- Szenario: Wer `wave-002-ports` aus der Roadmap eröffnet, baut die Signaturen in einem eigenen Slice und übersieht
  `slice-052`; der Start-Trigger tritt nie ein, `CO-003` bleibt aktiv bis zum Carveout-Audit.

F-11 LOW | quelle: `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Ziel-Form (CO-Kennung sichtbar, sonst stille
Senkung) | verifizierbar: ja
klasse: Ausnahme ohne sichtbaren Verweis an der Stelle

- Pfad: `CO-002` bis `CO-005`, Geltungs-Konfiguration · „Kein Gate führt die Ausnahme; die Stellen tragen keinen
  Verweis auf diesen Carveout.“
- Befund: Ohne Gate ist die Code-Stelle der einzige Ort, an dem ein späterer Lauf die Ausnahme sehen kann; dort fehlt
  die Kennung (`CO-001` trug sie in `repo.mk`). Ein Kommentar mit der Kennung ist nach `AGENTS.md` §3.7 ein
  Rang-Zeiger. Ein Review an `OrderProcessor.kt` oder `Persistence.kt` findet die Abweichung neu, ohne den Carveout.

F-12 INFO | quelle: `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Werkzeug-Wahl, Frage 1 | verifizierbar: nein
klasse: Werkzeug-Wahl nicht dokumentiert

- Pfad: `docs/plan/carveouts/README.md` · Tabelle „Aktive Carveouts“.
- Befund: Vier Carveouts, ein fünfter angekündigt, `CO-002` und `CO-005` mit `OrderProcessor.kt` im selben
  Geltungsbereich, dazu die Punkte aus F-1. Die Frage „Cluster im selben Geltungsbereich?“ beantwortet kein Artefakt.
  Eine BF-Markierung passt nicht (hier führt die Spec, nicht der Code); die Antwort gehört trotzdem dazu, bevor weitere
  Carveouts entstehen. An den Architect.

F-13 INFO | quelle: Maintainability | verifizierbar: nein
klasse: Querverweis einseitig

- Pfad: `slice-048` §1; `slice-006` Kopf · „**Bezug:**“.
- Befund: `slice-051` bis `slice-053` und `slice-006` nennen ihren Carveout („Löst … auf“ bzw. Link), `slice-048`
  nicht. `slice-006` nimmt mit der Planänderung die Messmethode von
  [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) auf, der Bezug nennt sie
  nicht.

F-14 INFO | quelle: `SPEC-441` Nr. 3 | verifizierbar: nein
klasse: Bekannte Spec-Lücke als Risiko des Slice

- Pfad: `slice-052` §6 · „Die Spezifikation sagt nicht ausdrücklich, was `list` ohne `state` liefert“.
- Befund: Das ist heute eine Spec-Lücke, und `CO-003` stützt seine Begründung auf das feste Auslassen von `DELETED`.
  Sie gehört zu den Spec-Lücken, die w1 für den dritten Closure-Punkt schreibt, nicht in den Ausgang „bei Closure“.

## Zuordnung der übergebenen Punkte

Gelesen aus §7 der Slices; „—“ heißt: kein Ausgang in den geprüften Commits.

| Quelle | Punkt | Ausgang |
|---|---|---|
| `slice-039` | Nr. 1 `CommandLedger`; F-13 | `CO-004` |
| `slice-039` | Nr. 2, 3, 6, 7, 8 (nicht gebaut) | `slice-053` §1: Umfang `wave-003-persistenz` (Abgrenzung, F-2) |
| `slice-039` | Nr. 4, 5, 9 bis 12 (nicht gebaut) | — (F-2) |
| `slice-039` | Nr. 13, 14 (gebaut, abweichend) | — (F-1) |
| `slice-039` | F-10 kanonischer Inhalt | Spec-Lücke, w1 |
| `slice-040` | Punkt 1, Liste §3 | — (F-1, F-2) |
| `slice-040` | Punkt 2: F-5; F-8, V-1 | `CO-003`; `CO-004` |
| `slice-040` | Punkt 3: F-7 | Spec-Lücke, w1 (Annahme) |
| `slice-040` | Punkt 4: N-2 | `CO-004` |
| `slice-041` | Punkt 1, §3 Nr. 1 bis 19 | Nr. 6 `CO-002`, Nr. 9 (Audit) `CO-005`, Nr. 10 (`find`) `CO-003`; übrige — (F-1, F-3) |
| `slice-041` | Punkt 2: V-1; V-2, V-3, V-5 | `CO-005`; `CO-002` |
| `slice-041` | Punkt 3: F-6 | `CO-003` |
| `slice-041` | Punkte 4 bis 7 | Spec-Lücken, w1 |
| `slice-041` | Punkt 8: `manage-users` (F-7, V-8) | `CO-002` über `slice-006` (F-4) |
| `slice-041` | Punkt 9: `WRITE_BUDGET` (F-10) | — (F-1) |
| `slice-042` | Punkt 1, Liste §3 | — (F-1, F-3) |
| `slice-042` | Punkte 2 bis 5 | Spec-Lücken, w1 |
| `slice-042` | Punkt 6: Form von `governance` (V-2) | — |
| `slice-043` | Übergaben 1 bis 4 | vierter Closure-Punkt; Spec-Änderung `4a70ca2` liegt; nicht Gegenstand |
| `slice-044` | Punkt 1: F-4 | Spec-Lücke `slice-042` F-1, w1 |
| `slice-044` | Punkt 2: V-7 | `CO-005` |
| `slice-044` | Punkte 3, 4: F-5, F-6 | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Proposed) |
| `slice-044` | Punkt 5: F-2 | Träger `wave-003-persistenz` aus `slice-042` V-1 (vorhanden) |

Doppelungen: keine. Kein Punkt steht in zwei Carveouts; `slice-048` schließt `manage-users` aus und verweist auf
`slice-006`.

## Prüfpunkte des Auftrags

| Nr. | Frage | Ergebnis |
|---|---|---|
| 1 | Form nach Modul 7 und Vorlage | Sechs Pflichtfelder, Begründung, Trigger, Geltungs-Konfiguration, Verifikation und Geschichte in allen vier; Zustand über das Verzeichnis, `done/` trägt allein `CO-001`. Index und Dateien stimmen in Titel, Folge-Slice, Trigger und Prüfdatum überein. „Betroffenes Gate: keines“ ist begründet und im Index erklärt. Befunde F-7, F-8, F-9, F-11, F-12 |
| 2 | Vollständigkeit und Treue | Jede Befund-Kennung, die die Carveouts nennen, steht mit passendem Inhalt im genannten Bericht (V-1, V-2, V-3, V-5, V-8 Verifikation `slice-041`; F-6, F-7 Review `slice-041`; F-5, F-8, V-1, N-2 zu `slice-040`; F-13 Review `slice-039`; V-7 Verifikation `slice-044`). Falsch zitiert ist allein die Stelle in `slice-039` (F-9). Lücken F-1 bis F-3, keine Doppelung |
| 3 | Folge-Slices nach Modul 5, Wellen | `slice-051` (2 Liefer-Punkte, zwei Schichten) und `slice-052` (2 Liefer-Punkte) schneidbar; Ziel, Abgrenzung mit Begründung, Trigger mit Rückführungen, Risiko mit Ausgang „bei Closure“ in allen drei. `slice-053` zu breit (F-5). Wellen-Trigger passen inhaltlich; Aufnahme nicht gesichert (F-10). `slice-051` ist wellenlos nach Modul 6 und wird von jeder Welle-Closure gelesen; keine Waise |
| 4 | Planänderung `slice-006` | DoD weiter drei Punkte, die neue Lieferung steht außerhalb (F-4). Die Umstellung auf die Rollen nach `SPEC-095` b) passt zu [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Pflichtkonfiguration in der Testinstanz); dessen Gegenprobe mit Überschussrechten braucht später eine zweite Identität, der Trigger schließt sie nicht aus. Zu [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) F-6 |
| 5 | Referenz-Richtung, d-check, §3.7 | siehe Negativbefunde |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/carveouts/` (vier neue Dateien, Index) | geprüft; Befunde F-3, F-7 bis F-9, F-11, F-12; Pflichtfelder vollständig |
| `docs/plan/planning/open/` (`slice-051` bis `slice-053`, Diff an `slice-006`) | geprüft; Befunde F-4, F-5, F-6, F-8, F-10, F-13, F-14; Kopf, §1 bis §8 nach Vorlage |
| `spec/` | von beiden Commits nicht berührt; keine Spec nennt einen Carveout oder Slice (Decken-Regel ohne Befund) |
| Referenz-Richtung: Carveouts und Slices zeigen auf [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), `SPEC-*`, ADRs und seitwärts auf ihre Träger | geprüft, ohne Befund |
| Bedrohung an einer Grenze (Modul 4): `CO-002` hält einen Bruch der Mandantentrennung ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) offen | Ausgang „offen“ mit `slice-048` in `open/`; ohne Befund |
| Code-Anker der Geltungs-Konfiguration (`ProvisioningTargetBinding`, `followRedirects(HttpClient.Redirect.NEVER)`, `val index: String`, `fun list(tx: Transaction)`, `state <> 'DELETED'`, `CONFLICT_STATES`, KDoc „Grenze: ohne `CommandLedger`“, `CREATE TABLE IF NOT EXISTS iam_identity_lifecycle`, `manage-users`) | im Code gefunden; Ausnahme F-9 |
| `AGENTS.md` §3.7: `Status`- und `Letzte Prüfung`-Felder nennen den Zustand; Geschichte trägt allein „Angelegt“ | geprüft, ohne Befund |
| `AGENTS.md` §3.3: kein `git mv` in den Commits | geprüft, ohne Befund |
| Commit-Nachrichten: je eine `LH-*`-Kennung, keine `SPEC-*` oder `ARC-*` | geprüft, ohne Befund |
| `AGENTS.md` §3.5, §3.6: keine ADR berührt, kein Gate gelockert | geprüft, ohne Befund |
| `make docs-check` auf `1689b88` plus diesem Report | Exit 0, 0 Befunde |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 6 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Übergebene Abweichung ohne Ausgang · Zuordnung der übergebenen Punkte ohne
Artefakt · Carveout deckt dieselbe Abweichung nur an einer Stelle · Lieferung im Ziel ohne DoD-Zeile · Folge-Slice
bündelt Carveout-Inhalt statt Lieferwert · Trigger prüft weniger Targets als die Änderung berührt · Trigger des
Carveouts und DoD des Folge-Slice verschieden streng · Befund-Fundstelle falsch zitiert · Start-Trigger hängt an einer
Aufnahme, die niemand auslöst · Ausnahme ohne sichtbaren Verweis an der Stelle · Werkzeug-Wahl nicht dokumentiert ·
Querverweis einseitig · Bekannte Spec-Lücke als Risiko des Slice

## Verdikt

**Kein HIGH. Die vier Carveouts sind der Form nach vollständig, ihre Befund-Kennungen treffen bis auf eine Fundstelle,
und keine Abweichung steht doppelt.** Für den dritten Closure-Punkt von `wave-010-durchstich` reichen sie mit den
Spec-Lücken von w1 nicht: Gebaute Abweichungen aus den übergebenen Listen haben keinen Ausgang (F-1), und kein
Artefakt hält die Zuordnung fest (F-2).

**Vor der Closure der Welle zu entscheiden:** F-1 bis F-4. F-3 und F-4 betreffen die Auflösbarkeit von `CO-004` und
`CO-002`; ohne sie kann einer der beiden aufgelöst gelten, ohne es zu sein, oder keinen Träger mehr haben. F-5 vor der
Eröffnung von `wave-003-persistenz`. F-6 bis F-14 bleiben im Bericht und gehen an den Planner.
