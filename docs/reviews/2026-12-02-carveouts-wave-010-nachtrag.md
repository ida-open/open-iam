# Review-Report: Carveouts zu wave-010-durchstich, Nachtrag — 2026-12-02

**Review-Art:** Plan-Review, Folgelauf zu `2026-12-02-carveouts-wave-010.md` (gleiche Kriterien: `v7.0.0` ·
`regelwerk/modul-07-carveouts.md`, `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice,
`wave-010-durchstich` §3 Nr. 3, `AGENTS.md` §3). Nicht gegen eine DoD. Ein eigener Report statt eines Anhangs: Der
Skill verlangt je Lauf einen Report, Folgeläufe als neue Datei; der erste Report liegt unverändert.

**Gegenstand:** `eb4e06e` (`CO-006`, `slice-054`), `9a1d088` (`CO-004` erweitert, `CO-007`, `slice-055`,
`slice-056`; Änderungen an `slice-048` und `slice-052`), `2bd3585` (Einarbeitung der Befunde des ersten Reports),
`b94b7fa` (`slice-058`, Träger von `CO-002` für `manage-users`);
herangezogen `cb50d6b` (Spec-Lücken an
`spec/specification.md`) und `54acaaf` ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
`Accepted`). Arbeitsbaum `open-iam-review-co`, Zweig `review-co`, Stand `b94b7fa`. `cb50d6b` ist kein Spec-Review;
geprüft sind dort allein Decken-Regel und Zuordnung zu den übergebenen Punkten.

**Skill:** `.harness/skills/reviewer.md` @ Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-02 · Rechner
open-iam-w2.

**Vorbehalt:** wie im ersten Report (w2 hat `slice-043` gebaut und `slice-044` verifiziert). Der Vorschlag von w3 zum
Maß „nicht gebaut“ gegen „Abweichung“ ist hier geprüft, nicht übernommen.

**Eingangs-Kontext:** die Commits oben; `CO-002` bis `CO-007`; `slice-048`, `slice-051` bis `slice-056` in `open/`;
§3 und §7 von `slice-039` bis `slice-044`; Nachschau, Review und Verifikation von `slice-041`, Review von `slice-042`,
Verifikation von `slice-039`; `SPEC-137` Nr. 8 und 11, `SPEC-267` Nr. 7 und 11, `SPEC-441` Nr. 3;
[ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md),
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md); Code-Anker der neuen
Geltungs-Konfigurationen.

---

## Nachtrag: CO-006, slice-054 und cb50d6b

### Ausgang der Befunde aus dem ersten Report (Stand `b94b7fa`)

Je Befund: **geschlossen** (der Ausgang trägt), **akzeptiert** (begründet stehen gelassen, Begründung trägt) oder
**offen**.

| F | Ausgang | Beleg |
|---|---|---|
| F-1 | offen, zum Teil getragen | `WRITE_BUDGET` → `CO-006`; `SecretValue` → `CO-007`; Form von `governance`, `transition` und Audit-Hash → `CO-004` Teil 4; Prozessbefehle ohne Ledger → `CO-004` Teil 1. Rest: Restliste unten |
| F-2 | offen | Maß vorgeschlagen, nicht als Artefakt; Bewertung F-16 |
| F-3 | geschlossen | `CO-004` Geltungsbereich und Teile 1 und 3, `slice-053` Ziel, DoD und §3 nennen alle vier Tabellen und `ASSIGN_ROLE`, `END_ASSIGNMENT` |
| F-4 | geschlossen | `b94b7fa`: `slice-058` trägt `CO-002` für `manage-users`, die Ergänzung an `slice-006` ist zurückgenommen. `slice-058` ist schneidbar: drei Liefer-Punkte, eine Schicht (Realm-Datei und zwei Durchstich-Tests), Abgrenzung mit Begründung, Rückführungen benannt. Trigger Nr. 2 von `CO-002` (Rollen nach `SPEC-095` b) ohne `manage-users`, beide Targets grün) deckt sich mit DoD 1 und 3; DoD 1 ist mit `SPEC-095` c) strenger, DoD 2 prüft die Einrichtung im Lauf |
| F-5 | geschlossen im Szenario, offen in der Größe | `CO-004` löst je Teil auf, `slice-053` §4 spaltet eine blockierte Zusage ab; das Szenario (ein Teil hält alle auf) trägt nicht mehr. Der Slice berührt jetzt `blf-security`, `blf-engine`, `blf-process`, den Adapter, drei IAM-Module und die Komposition — mehr als zwei Schichten nach Modul 5, ohne Begründung |
| F-6 | geschlossen | `CO-002` Trigger Nr. 2 und Verifikation, `slice-006` §1 nennen beide Targets |
| F-7 | geschlossen | `slice-048` DoD: V-2 und V-5 „rot unter Mutation“ |
| F-8 | geschlossen | `CO-005` Trigger und `slice-051` DoD: alle Ausgänge über Fälle, der ganze Weg allein `VERIFIED` |
| F-9 | geschlossen | `CO-004`, `slice-053`: „§7, Liste Nr. 1“; `CO-002`: `bindings[current.targetId]` und `KEYCLOAK_SECRET` |
| F-10 | geschlossen | Roadmap nennt `slice-052` bei `wave-002-ports` und `slice-053` bei `wave-003-persistenz`, Zeile im Drift-Log |
| F-11 | offen; Begründung trägt nicht | siehe unten |
| F-12 | offen | verschärft durch F-21 |
| F-13 | geschlossen | `slice-048` §1 nennt `CO-002`; `slice-006` Bezug nennt [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) |
| F-14 | geschlossen | `SPEC-441` Nr. 3 e); `slice-052` DoD und §6 folgen |

**Zu F-11.** Die Begründung lautet: Die Code-Stellen tragen schon eine KDoc-Zeile „Grenze:“, und eine Kennung am Code
ließe Stempel neu fahren. Modul 7 verlangt, dass die Ausnahme sichtbar ist; eine Zeile „Grenze:“, die die Abweichung
nennt, leistet das auch ohne Kennung (`AGENTS.md` §3.7, Klasse Grenze). Sie steht aber nur an einem Teil der Stellen:
`ObjectComponent.kt` (`CommandLedger`), `AssignmentGate.kt` (`assignmentRevision`), `DesiredStateRecorder.kt`
(Lebenszyklus). Ohne Zeile, die die jeweilige Abweichung nennt, sind `OrderProcessor.kt` (Bindung ohne Mandant,
kein Audit, Zielvorgabe nach Abweisung; `CO-002`, `CO-005`, `CO-006`), `Audit.kt`, `ChainedAuditWriter.kt`,
`CanonicalJson.kt` (`CO-004` Teil 4) und `Secrets.kt` (`CO-007`). `KeycloakTarget.kt` beschreibt den übergebenen
`SSLContext` als Prüfweg, nicht als Abweichung (`CO-006`), und die Zeile „Grenze“ in `Persistence.kt` meint die Grenze
einer Abfrage, nicht die Signatur (`CO-003`). Das Stempel-Argument nennt Kosten eines Laufs, keinen Grund gegen die
Sichtbarkeit: Nach [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) fährt eine geänderte Einheit
einmal. Ausgang: offen, LOW unverändert, für die Stellen ohne Zeile.

### Findings

#### Außerhalb des Gegenstands, Zuständigkeit w1

F-15 HIGH | quelle: Decken-Regel (`AGENTS.md` §3.4; Skill HIGH; `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form:
Spezifikation) | verifizierbar: ja (`grep -n Durchstich spec/specification.md`)
klasse: Spec-Historie nennt den Anlass umschrieben

- Pfad: `spec/specification.md` · Historie-Zeile vom 2026-12-02 · „Abweichungen des ersten Durchstichs entschieden“.
- Befund: Die Zeile nennt als Anlass die Welle `wave-010-durchstich`, umschrieben statt mit Kennung. Das Doku-Gate fängt
  nur die Kennungsform. Die Spezifikation führt keine Welle und keinen Slice, auch nicht in der Historie; den Anlass
  hält die Seite des Slices bzw. der Welle fest.
- Szenario: Die Historie ist Protokoll und wird später nicht geändert. Sie zeigt dauerhaft auf eine Zeitschicht, die
  archiviert wird, und begründet Festlegungen der Technik mit einem Lauf statt mit ihrem Inhalt — dieselbe Kante, die
  das Gate für `wave-*` und `slice-*` sperrt.
- Vorschlag: w1 entscheidet den Wortlaut der eigenen, noch frischen Zeile ohne Anlass; die Aufzählung der Stellen
  bleibt.

#### Zum Gegenstand

F-16 MEDIUM | quelle: `wave-010-durchstich` §3 Nr. 3; `v7.0.0` · `regelwerk/modul-07-carveouts.md` (Folge-Slice mit
ID, Werkzeug-Wahl Frage 1) | verifizierbar: nein
klasse: Maß für „nicht gebaut“ an der Liste statt am Code

- Pfad: Vorschlag von w3: „Nicht gebaut ist, was §3 der Slices als „benannt statt gebaut“ führt und eine spätere Welle
  trägt; das ist keine Abweichung.“
- Befund: Das Maß trägt F-2 nur zur Hälfte. Die Listen „benannt statt gebaut“ führen beides: Fehlendes und Gebautes,
  das anders handelt, etwa `slice-041` §3 Nr. 14 (Vergleich nach Gleichheit von `TargetGrant`), `slice-042` F-5 (c)
  (`RoleAssignmentChanged.v1` ohne `validFrom`), `slice-039` Nr. 13 (UUID-Form). Nach dem ersten Satz fielen sie als
  „nicht gebaut“ aus dem dritten Closure-Punkt, nach dem zweiten Satz sind sie Abweichungen. Tragfähig ist das Maß, wenn
  es je Punkt am Code entscheidet (gibt es eine Stelle, die anders handelt als die Spec?), nicht am Ort der Nennung,
  und wenn „eine spätere Welle“ die Welle nennt, deren Zeile in der Roadmap den Punkt inhaltlich führt. Ein
  Sammel-Carveout braucht nach Modul 7 je Punkt einen Trigger und einen Folge-Slice mit Kennung; eine Welle ist keiner,
  und Slices entstehen nach der Roadmap erst bei ihrer Eröffnung. Mit rund zwanzig Punkten über dieselben Module ist
  zudem Frage 1 der Werkzeug-Wahl (Cluster) zu beantworten, bevor der Sammel-Carveout entsteht.
- Szenario: Der Sammel-Carveout übernimmt „nicht gebaut“ wörtlich aus §3, `RoleAssignmentChanged.v1` ohne `validFrom`
  geht als Auslassung durch, und `wave-002-ports` legt den Inhalt der Domain Events (Teil ihres Start-Triggers) auf
  den abweichenden Stand fest.
- Vorschlag: Planner schreibt das Maß in der Fassung „je Punkt am Code“ in den Sammel-Carveout bzw. die Closure;
  Architect beantwortet Frage 1. Die Restliste unten ist nach diesem Maß sortiert.

F-17 LOW | quelle: `v7.0.0` · `regelwerk/modul-07-carveouts.md` (punktuelle Ausnahme) | verifizierbar: nein
klasse: Carveout bündelt Gegenstände mit getrennter Auflösung

- Pfad: `CO-004` · Titel „Persistenzweg ohne CommandLedger, RecordViolation, Schemaressource und Audit-Form“, zwei
  Folge-Slices.
- Befund: `slice-055` startet vor dem Signaturstand von `wave-002-ports`, `slice-053` erst in `wave-003-persistenz`.
  Der Trigger verlangt beide. Liegt die Audit-Form nach `slice-055` richtig, führt der Index sie weiter als aktive
  Ausnahme, mindestens eine Welle lang; der Geltungsbereich umfasst sieben Module.
- Ausgang: geschlossen mit `2bd3585` — vier Teile mit je eigenem Trigger, Auflösung je Teil in der Geschichte.

F-18 MEDIUM | quelle: `v7.0.0` · `regelwerk/modul-07-carveouts.md` (Trigger ernst erreichbar, Folge-Slice);
[ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) | verifizierbar: nein
klasse: Start des Folge-Slice hängt an einer Entscheidung ohne Träger

- Pfad: `CO-007` · „Voraussetzung des Starts ist
  [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) samt der Ergänzung zur Quelle auf `Accepted`“;
  `slice-056` §4 Start.
- Befund: Die „Ergänzung zur Quelle“ trägt kein Artefakt: kein Slice, kein Entwurf, keine Rolle.
  [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) steht im Start-Trigger von `wave-002-ports` und
  wird dort angenommen, ob mit oder ohne Ergänzung; danach braucht die Ergänzung eine Folge-ADR.
- Szenario: `wave-002-ports` nimmt [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) ohne Ergänzung an.
  `slice-056` startet nie, `CO-007` ist nach Modul 7 de facto permanent.
- Vorschlag: Architect benennt den Träger der Ergänzung und ihre Lage vor der Annahme.

F-19 MEDIUM | quelle: `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (Schnitt nach Lieferwert,
höchstens zwei Schichten); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | verifizierbar: nein
klasse: Folge-Slice bündelt Carveout-Inhalt statt Lieferwert

- Pfad: `slice-054` §2 (drei Liefer-Punkte), §3 (Connector, Provisionierung, Komposition und Tests), §4 erste
  Rückführung („einen eigenen Baustein in `blf-security`“).
- Befund: Drei Liefer-Punkte, aber drei Schichten und drei unabhängige Gegenstände. Der Entzug allein (N-3) bricht
  heute [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p): Ein verlangtes Deaktivieren ohne
  Rollenentzug endet ohne Aufruf, das Konto bleibt aktiv. Er braucht allein `OrderProcessor.kt`. Der Trust-Manager
  (N-2) kann nach der eigenen Rückführung einen Baustein in `blf-security` verlangen.
- Szenario: N-2 löst die Rückführung aus, der Slice geht nach `next/`, und die Korrektur eines Austritts, die ohne
  Vorbedingung lieferbar wäre, wartet mit; `CO-006` bleibt für alle drei aktiv.
- Vorschlag: Planner prüft den Schnitt; dieselbe Frage wie F-5.

F-20 LOW | quelle: `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang | verifizierbar:
nein
klasse: Start-Trigger als Wettlauf statt als Bedingung

- Pfad: `slice-055` §4 · „die Änderung an `Audit.kt` landet vor dem Signaturstand von `wave-002-ports`“.
- Befund: Der Halbsatz ist keine beobachtbare Startbedingung, sondern eine Reihenfolge. `slice-055` und
  `wave-002-ports` werden mit derselben Closure frei; nichts ordnet sie. Gewinnt die Welle, geht der Slice nach §4 nach
  `open/`, und `CO-004` hat für die Audit-Form keinen lieferbaren Träger. Wie `slice-053` berührt der Slice mehr als
  zwei Schichten (`blf-api`, `blf-security`/`blf-model`, Adapter, `open-iam-access`, Test der Referenzanwendung).

F-21 LOW | quelle: `AGENTS.md` §6 (parallele Läufe); `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Werkzeug-Wahl |
verifizierbar: ja (`git grep -l` der Dateien in §3 der Slices)
klasse: Wellenlose Folge-Slices ohne Reihenfolge in denselben Dateien

- Pfad: §4 Start von `slice-048`, `slice-051`, `slice-054`, `slice-055`, `slice-056` · „Die Closure von
  `wave-010-durchstich` liegt vor“.
- Befund: Fünf wellenlose Slices werden mit demselben Ereignis frei. `OrderProcessor.kt` ändern `slice-048`, `slice-051`
  und `slice-054`; `KeycloakTarget.kt` `slice-048`, `slice-054`, `slice-056`; die Basiskomposition vier davon. Keine
  Datei nennt eine Reihenfolge. Parallele Läufe nach `AGENTS.md` §6 schneiden sich in denselben Zweigen von
  `OrderProcessor`; drei Carveouts (`CO-002`, `CO-005`, `CO-006`) haben dieselbe Datei im Geltungsbereich (F-12).

F-22 INFO | quelle: `SPEC-267` Nr. 7 und 11, `SPEC-137` Nr. 11 a) und e) | verifizierbar: nein
klasse: Spec-Lücke als Abweichung umgeordnet

- Pfad: `CO-006` Begründung N-2 und N-3; `slice-041` §7, Liste Nr. 6 und 7 („Spec-Lücke“).
- Befund: Die Closure von `slice-041` führte N-2 und N-3 als Spec-Lücken; `CO-006` führt sie als Abweichungen. Die
  Spezifikation trägt das: `SPEC-267` Nr. 7 nennt die Prüfung nicht abschaltbar, Nr. 11 a) lässt dem Anwender drei
  Parameter, und `SPEC-137` Nr. 11 a) legt die Zielvorgabe nach einer Abweisung fest. Die Umordnung steht allein in
  `CO-006`; für die Zuordnung der Closure ist sie hier festgehalten.

F-23 INFO | quelle: [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md)
(Proposed) | verifizierbar: nein
klasse: Proposed-ADR macht Code bei Annahme abweichend

- Pfad: `slice-042` §7 Punkt 2 (F-1), `slice-044` Punkt 1 (F-4).
- Befund: [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) ist der Ausgang
  der Spec-Lücke zur Serialisierung. Der Code wertet beim Befehl nicht unter Sperre neu aus; mit der Annahme wird das
  eine Abweichung ohne Carveout (Restliste R-23).

### Prüfung CO-006 und slice-054

| Kriterium | Ergebnis |
|---|---|
| Form nach Modul 7 und Vorlage | sechs Pflichtfelder, Begründung, Trigger, Geltungs-Konfiguration, Verifikation (mit beiden Durchstich-Targets), Geschichte; Index-Zeile stimmt mit der Datei überein; ohne Befund außer F-11 (kein Verweis an der Stelle, wie `CO-002` bis `CO-005`) |
| Trigger | beobachtbar am Code (`SSLContext`, Zielvorgabe nach Abweisung, keine feste Kopie); deckt sich mit der DoD von `slice-054`, je Punkt „rot unter Mutation“ bzw. Fall; ohne Befund |
| Folge-Slice schneidbar | drei Liefer-Punkte, aber drei Schichten und gebündelte Gegenstände (F-19); Ziel, Abgrenzung mit Begründung, Rückführungen, Risiko mit Ausgang „bei Closure“ vorhanden |
| Doppelungen gegen `CO-002` | keine: `CO-002` nimmt Bindung je Mandant, `service-account-` und Weiterleitung aus (`DesiredStateRecorder`, `KeycloakTarget.create`, `followRedirects`), `CO-006` Konstruktor von `KeycloakTarget`, den Zweig mit `forbidden` und `ProvisioningLimits`; `slice-054` §1 schließt den Gegenstand von `slice-048` aus |
| Zitate | N-2 und N-3 (Nachschau `slice-041`), F-10 (Review `slice-041`) und „§7, Liste Nr. 6, 7 und 9“ treffen; Code-Anker `sslContext: SSLContext = SSLContext.getDefault()`, `DifferenceKind.REVOKE`, `WRITE_BUDGET` (`5 + 30`), `private val tls: SSLContext` in beiden Tests gefunden |
| `CO-007`, `slice-056` | Form und Zitate ohne Befund (F-6 und F-8 des Reviews von `slice-041`, Liste Nr. 5; `sealed interface SecretValue`, `KEYCLOAK_SECRET`); Start F-18 |
| `CO-004` erweitert, `slice-055` | Zitate treffen (`slice-039` F-10, `slice-042` V-1/V-2, `slice-044` V-1/V-2/F-2); Anker `val governance: Map<String, String>`, `setString(20`, `governance = mapOf`, `appendString` gefunden; F-17 (mit `2bd3585` geschlossen), F-20 |

### Was cb50d6b von der Zuordnung schließt

| Punkt aus §7 | Ausgang nach `cb50d6b` |
|---|---|
| `slice-039` F-10 kanonischer Inhalt | Spec (`SPEC-123` a) (1) bis (4), `SPEC-249`); Code weicht ab → `CO-004`/`slice-055` |
| `slice-040` F-7 Auslöse-Maßstab | Spec ([LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 2); Code ohne Relationspfade, das steht in §3 von `slice-040` als nicht gebaut (Träger `wave-004-kern`) |
| `slice-041` Punkt 4 Ort des Auftrags-Workers | Spec (`SPEC-119` Nr. 3); `ProvisioningWorker` liegt in `adapter.driving`, ohne Abweichung |
| `slice-041` Punkt 5 `SecretProvider` | nicht in der Spec (Architekturwahl); → `CO-007`/`slice-056` |
| `slice-041` Punkte 6, 7 (N-2, N-3) | keine Spec-Lücke (F-22); → `CO-006`/`slice-054` |
| `slice-042` Punkte 3, 4, 5 | Spec (`SPEC-401` Nr. 3 `decisionId?`, `SPEC-348` Nr. 11 `actor`); der Code führt beides schon |
| `slice-042` Punkt 6, `slice-044` V-1/V-2 | Spec (`SPEC-314` Nr. 4 b) `transition`, `SPEC-441` Nr. 7); Code weicht ab → `CO-004`/`slice-055` |
| `slice-042` Punkt 2, `slice-044` Punkt 1 | [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) (Proposed); F-23 |
| `slice-040` F-5, `slice-052` §6 | Spec (`SPEC-441` Nr. 3 e)); `CO-003`/`slice-052` (F-14 erledigt) |

### Restliste: gebaut, weicht ab, ohne Ausgang

Nach dem Maß aus F-16 (je Punkt am Code). Spec-Stelle wie in der Quelle genannt; „Träger“ ist eine Welle, deren
Roadmap-Zeile den Gegenstand inhaltlich führt — kein Folge-Slice im Sinn von Modul 7.

| R | Quelle | Befund | Code-Stelle | Spec-Stelle | Art | Träger erkennbar |
|---|---|---|---|---|---|---|
| R-1 | `slice-039` §7 Nr. 13 | Verifikation `slice-039` V-1, V-2 | `blf-engine` · `ObjectComponent.kt` `checkForm`, KDoc „Grenze: ohne die Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH`“ | `SPEC-494` | Abweichung | — |
| R-2 | Verifikation `slice-039`, Nachtrag (INFO) | — | `durchstich.sql` Spalte `correlation_id` `text` ohne Länge | `SPEC-042` h) | Abweichung | `wave-003-persistenz` (Schemadatei) |
| R-3 | `slice-039` §7 Nr. 14 | — (§3) | `blf-api` · `Persistence.kt` `class CauseSet` | `SPEC-402` Nr. 1, 2 | Abweichung | `wave-002-ports` (Typdeklarationen) |
| R-4 | `slice-041` §3 Nr. 1 | — (§3) | `open-iam-provisioning` · `DesiredStateRecorder.kt` (Sollzustand `ACTIVE`) | `SPEC-341` Nr. 1 a), `SPEC-225` Nr. 2, 3 | Abweichung | `wave-005-iam` |
| R-5 | `slice-041` §3 Nr. 3 | — (§3) | `open-iam-provisioning`, Tabelle `iam_target_pair` (Paar auch für Identitäten, ohne `everManaged`) | `SPEC-451` Nr. 4, `SPEC-253` Nr. 10 | Abweichung | `wave-005-iam` |
| R-6 | `slice-041` §3 Nr. 8 | — (§3) | `OrderProcessor.kt` (verlorene Anlage → `QUARANTINED` mit `SCOPE_VIOLATION`) | `SPEC-365` | Abweichung | `wave-005-iam` |
| R-7 | `slice-041` §3 Nr. 10 | — (§3) | `blf-persistence-postgresql` · `PostgresStores.kt` (Werte als Text, Zeit in ms, JSON als Text; `get` mit Sperre) | `SPEC-470` Nr. 4, `SPEC-446` Nr. 3 d) | Abweichung | `wave-003-persistenz` |
| R-8 | `slice-041` §3 Nr. 13 | Nachschau `slice-041` (Liste ergänzt) | `open-iam-provisioning` (kein Auftrag ohne Abgleichswert) | `SPEC-340` Nr. 7 d) | Abweichung | — |
| R-9 | `slice-041` §3 Nr. 14 | Review `slice-041` F-1 (Rest) | `OrderProcessor.kt` · `it !in ref.mapping.positiveList` | `SPEC-452` Nr. 2 e) | Abweichung | — |
| R-10 | `slice-041` §3 Nr. 15 | Review `slice-041` F-10 (Rest) | `OrderProcessor.kt`, `ProvisioningLimits` (Lease ohne Verlängerung; Gruppengröße 50) | `SPEC-119` Nr. 3 | Abweichung; Gruppengröße Spec-Lücke | — (`CO-006` trägt allein das Budget) |
| R-12 | `slice-042` §3, nach Review | Review `slice-042` F-5 (a) | `blf-api` · `Process.kt` `class CommandRejected` | `SPEC-401` Nr. 3 | Abweichung | `wave-002-ports` |
| R-13 | ebenso | F-5 (b) | `blf-model` · `RulePackage.kt` `val COMMANDS` | `SPEC-457` | Abweichung | `wave-002-ports` |
| R-14 | ebenso | F-5 (c) | `open-iam-access` · `AssignmentGate.kt` `ROLE_ASSIGNMENT_CHANGED` ohne `validFrom` | `SPEC-465` Nr. 4 | Abweichung (Ereignisvertrag) | `wave-002-ports` (Inhalt der Domain Events im Start-Trigger) |
| R-15 | ebenso | F-5 (d) | `blf-process` · `ProcessKernel.kt` `records.find(tx, tenantId, TABLE, due)` ohne `EXCLUSIVE` | `SPEC-454` Nr. 11 | Abweichung | `wave-004-kern` |
| R-16 | ebenso; §3 zu Nr. 3 a) | F-5 (e) | `AssignmentGate.kt` (`END_ASSIGNMENT` ohne Sperre der Identität; Sperre statt `assignmentRevision`) | `SPEC-309` Nr. 3 a) | Abweichung | `wave-005-iam` |
| R-17 | `slice-042` §3 | — (§3) | `ProcessKernel.kt` und Tabellen (Zeit in ms, Kennungen und `UUID` als Text) | `SPEC-454` Nr. 11, `SPEC-268` | Abweichung | `wave-003-persistenz` |
| R-18 | `slice-042` §3 „Fortgeschrieben nach dem Code“ | — | `blf-process` (`StepEvaluation` ohne `correlationId`) | in der Quelle ohne Stelle | zu klären | — |
| R-19 | `slice-040` §3 zu `SPEC-460`, `SPEC-461` | — (§3) | `blf-rules` · `RuleChecker.kt` (`RULE_PACKAGE_REJECTED` für Gültiges außerhalb der Teilmenge) | `SPEC-460`, `SPEC-461` Nr. 1, 3 bis 5 | Abweichung (weist Zulässiges ab) | `wave-004-kern` |
| R-20 | `slice-040` §3 zu `SPEC-041` i) | — (§3) | `blf-catalog` · `RulePackageCatalog.kt` (Laden scheitert ohne Ereignis) | `SPEC-041` i) | Abweichung | `wave-004-kern` |
| R-21 | `slice-040` §3 zu `SPEC-486` | — (§3) | `blf-engine` (andere Arbeit `SCHEMA_VALIDATION_FAILED`) | `SPEC-486` | Abweichung | `wave-002-ports` |
| R-22 | `slice-040` §3 „Fortgeschrieben nach dem Code“ | — | `blf-catalog` (`activate` unbekannter Stand → `RULE_PACKAGE_INTEGRITY_FAILED`) | `SPEC-041` e) | Spec-Lücke | — |
| R-23 | `slice-042` Punkt 2, `slice-044` Punkt 1 | Review `slice-042` F-1, `slice-044` F-4 | `blf-process` (kein Neuauswerten unter Sperre) | `SPEC-462` Nr. 2 c) | Abweichung ab Annahme von [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) | — |

R-11 (Prozessbefehle ohne `CommandLedger`) und R-24 (drei weitere Tabellen in `durchstich.sql`) trägt seit `2bd3585`
`CO-004` mit den Teilen 1 und 3 (`slice-053`); die Nummern bleiben frei.

**Nicht gebaut, ohne benannte Welle:** `slice-039` §7 Nr. 12 (Log der Ablehnungen, Verifikation `slice-039` V-2,
`SPEC-123` e), `SPEC-128`). Die übrigen Punkte „nicht gebaut“ der Listen haben eine Welle, deren Roadmap-Zeile sie
inhaltlich führt (`slice-039` Nr. 2 bis 11; Relationspfade aus `slice-040` → `wave-004-kern`).

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/carveouts/` (`CO-006`, `CO-007`, Diff an `CO-004`, Index) | geprüft; Befunde F-17, F-18, F-21, F-22; Index und Dateien stimmen in Titel, Folge-Slice, Trigger, Prüfdatum |
| `docs/plan/planning/open/` (`slice-054` bis `slice-056`, Diffs an `slice-048`, `slice-052`) | geprüft; Befunde F-19, F-20, F-21; Kopf, §1 bis §8 nach Vorlage |
| `spec/specification.md` (`cb50d6b`), allein Decken-Regel und Zuordnung | F-15; sonst keine ADR, kein Slice, keine Welle, kein Commit-Hash |
| Doppelungen zwischen `CO-002` bis `CO-007` | keine |
| Referenz-Richtung: Carveouts und Slices zeigen auf `LH-*`, `SPEC-*`, ADRs und seitwärts auf Träger | ohne Befund |
| Commit-Nachrichten `eb4e06e`, `9a1d088`: `LH-*`/`ADR-*`, keine `SPEC-*` oder `ARC-*` | ohne Befund |
| `AGENTS.md` §3.3, §3.5, §3.6, §3.7 (kein `git mv`, keine Accepted-ADR berührt, kein Gate gelockert, Zustandsfelder ohne Chronik) | ohne Befund |
| `docs/plan/carveouts/`, `slice-006`, `slice-048`, `slice-051`, `slice-053`, `slice-055`, `slice-058`, Roadmap (`2bd3585`, `b94b7fa`) | geprüft gegen F-3 bis F-14; Ausgänge in der Tabelle oben |
| `make docs-check` auf `b94b7fa` plus diesem Report | Exit 0, 0 Befunde |

### Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 (F-15, außerhalb des Gegenstands, w1) |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Spec-Historie nennt den Anlass umschrieben · Maß für „nicht gebaut“ an der Liste statt
am Code · Carveout bündelt Gegenstände mit getrennter Auflösung · Start des Folge-Slice hängt an einer Entscheidung
ohne Träger · Folge-Slice bündelt Carveout-Inhalt statt Lieferwert · Start-Trigger als Wettlauf statt als Bedingung ·
Wellenlose Folge-Slices ohne Reihenfolge in denselben Dateien · Spec-Lücke als Abweichung umgeordnet · Proposed-ADR
macht Code bei Annahme abweichend

### Verdikt

**Ein HIGH, außerhalb des Gegenstands:** die Historie-Zeile von `cb50d6b` (F-15), vor der Closure der Welle von w1 zu
entscheiden. `CO-006`, `CO-007` und die Erweiterung von `CO-004` sind der Form nach vollständig, zitieren richtig und
doppeln nichts.

**Aus dem ersten Report** sind mit `2bd3585` und `b94b7fa` F-3, F-4, F-6 bis F-10, F-13 und F-14 geschlossen, F-5 im
Szenario. Offen bleiben F-1 (Restliste), F-2, F-5 in der Größe, F-11 (die Begründung trägt nur für drei Stellen) und
F-12.

**Von F-1 erledigt:** `WRITE_BUDGET`, `SecretValue`, Form von `governance` samt `transition`, Audit-Hash, Prozessbefehle
ohne Ledger und die drei weiteren Tabellen. **Ohne Ausgang bleiben R-1 bis R-10 und R-12 bis R-23** sowie `slice-039`
Nr. 12. Das Maß von w3 trägt F-2, wenn es je Punkt am Code entscheidet und der Sammel-Carveout je Punkt einen
Folge-Slice mit Kennung nennt (F-16). Vor der Closure offen: F-15, F-2, F-16, F-18, F-19.
