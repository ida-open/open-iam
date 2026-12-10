# Slice slice-300: Prozesszuweisung und Entzug geschützt ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-309` Nr. 3 · `SPEC-314` Nr. 1 und 4 · `SPEC-341` Nr. 9 · `SPEC-348` Nr. 5 und 7 ·
`SPEC-382` Nr. 5 f) · `SPEC-386` Nr. 6–8 · `SPEC-401` Nr. 1 und 3–4 · `SPEC-451` Nr. 6.

**Verantwortlich:** Claude (Zweig `slice-300`).

**Autor:** Codex (Planner, Entwurf). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die bestehende Zuweisungsschranke nutzt IAM-Schutz und Rechtevergleich für Zuweisen und Beenden
einer Rolle über die produktiven Prozessbefehle.

**Abgrenzung**

- Der belegte Referenzpfad nutzt sofortige, unbefristete `RULE`-Zuweisungen an aktive Personen für Rollen
  ohne Genehmigungspflicht. Die Referenzinstallation bindet keine Governance-Antrags- oder Kampagnenwege.
  Anwendbare Funktionstrennung bleibt gemäß SPEC-314 Nr. 1 wirksam.
- Der erste Writer mit Gültigkeitsende, dessen `RoleAssignmentChanged.v1.validTo?`-Nachweis (CO-008 R-44)
  und direkte IAM-Schreibports folgen in W5. Die breite Ablösung von `GrantPolicy` trägt
  [Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `ASSIGN_ROLE` nutzt die vorhandene Zuweisungsschranke mit tatsächlichem Lifecycle, Rollenart,
      Genehmigungspflicht, Sperr- und Urheberregeln. Der produktive Fall trennt zulässige Zuweisung
      von einer abgewiesenen Zuweisung an einen auslösenden Akteur.
- [ ] `END_ASSIGNMENT` bindet den Rechtezähler und prüft die vorgesehene Änderung mit den tatsächlichen
      Identitäten und Rollenzuweisungen. Entfällt durch den Entzug ein eigenes Verbot, schreibt allein
      die Abweisung ihr Audit. Beendet wird nur eine lebende `RULE`-Zuweisung desselben Pakets.
- [ ] PostgreSQL belegt für zulässige Zuweisung, Entzug, Wiederholung und Rollback die erwarteten Änderungen
      an Zuweisung, Relation, `assignmentRevision`, Outbox, Audit und Sollzustandsauftrag. Ein lokal
      eingebundener echter Zielpfad bestätigt Zuweisung und Entzug in Keycloak. Die integrierte
      Umstellung des produktiven Modells folgt in Slice 073.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. Neues Verzeichnis
      `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Bei Abschluss steht der Ausgang in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-access` `AssignmentGate`, neu `AssignmentPeople` | Update / neu | Schranke nach SPEC-309 Nr. 3 a) bis e), h) und Nr. 5 an den Prozessbefehlen. |
| `open-iam-api` `IdentityDirectory` | Update | Lesende Operation `assignee`: Art, Zustand mit Grund, `everActive`, wirksame Verantwortliche (SPEC-341 Nr. 1 a)). |
| `open-iam-identity` `RecordIdentityDirectory` | Update | Umsetzung von `assignee`; wirksam nach SPEC-338 Nr. 3. |
| `blf-policy` `ModelRightsChangeGuard`, neu `AssignmentEndComparison` | Update / neu | Der Guard prüft `PROCESSING` mit beendeter Zuweisung nach SPEC-386 Nr. 7 b). |
| `blf-process` `ProcessKernel` | Update | `OWN_ADVANTAGE_REJECTED` und `CAUSES_MISSING` führen die Instanz ohne Wiederholung nach `FAILED` (SPEC-401 Nr. 3 e) (3), SPEC-402 Nr. 8). |
| `open-iam-provisioning` Testdouble `FakeDirectory` | Update | Folge der neuen Operation des Vertrags. |
| Referenzkomposition `Basiskomposition` | Update | Bindet Verzeichnis, `assignmentRevision`, Personenvergleich und Guard an die Schranke. |
| PostgreSQL-Durchstich, neu `ProzessRechteFixture`, `ProzessRechtePostgresTest` | neu / Update | Die Liefer-Punkte aus §2 am produktiven Einstieg mit aktivem Modell. |

**Berührte Module für `wave-011`:** `blf-process`, `open-iam-api` und der Guard in `blf-policy`. Nicht berührt sind
`open-iam-domain`, `blf-catalog` und `blf-model`.

Die Schutzprüfung hält die Sperrfolge nach SPEC-386 Nr. 6 und die Probe die realen Lesebindungen der
Slices 298 und 299. Der Rechtevergleich für Entzug nutzt die Delta-Sicht des produktiven Guards aus
Slice 291. Der Scope der Kandidatenprüfung nach SPEC-401 Nr. 4 bleibt bei Slice 057. Für einen
Befehlsfall aus `ObjectChanged.v2`, der darunter fällt, braucht der gemeinsame Nachweis dessen
produktiv gebundene Kandidatenwahl. Eine isolierte Rollenprobe kann den vorhandenen unterstützten
Prozesspfad außerhalb dieses Profils nutzen.

**Weg des Zuweisens** (`ASSIGN_ROLE`, SPEC-309 Nr. 3). Der Kern hält den Rechtezähler geteilt. Die Schranke nimmt den
Zähler der Zuordnungen (SPEC-348 Nr. 7) und erhöht danach die `assignmentRevision` der Identität und ihrer Person
(a)). Dann prüft sie in dieser Reihenfolge: Mandant führt die Identität (`OBJECT_NOT_FOUND`), Zustand und
Verantwortliche (b), `IDENTITY_NOT_ASSIGNABLE`), Rolle (`OBJECT_NOT_FOUND`), `identityKinds` (c),
`IDENTITY_KIND_NOT_ALLOWED`), `approvalRequired` (d), `ROLE_APPROVAL_REQUIRED`) und eine bestehende Zuweisung (e)).
Bei bestehender Zuweisung gilt zuerst h), danach `NO_EFFECT`. Auslösend ist jeder Urhebereintrag ohne `onlyBy`
`ACTIVATION` oder `TARGET_CHANGE` (SPEC-402 Nr. 9 g)). Seine Person nach SPEC-348 Nr. 5 vergleicht die Schranke mit
der Identität (`OWN_ADVANTAGE_REJECTED`). Ohne `everActive` entsteht `SCHEDULED` ohne Relation, sonst `ACTIVE` mit
Relation. Ein `CauseSet` mit `unknown` ist `CAUSES_MISSING`.

**Weg des Beendens** (`END_ASSIGNMENT`, SPEC-309 Nr. 5). Der Kern hält den Rechtezähler mit `ADVANCE`. Mit gebundenem
Guard öffnet die Schranke ihn, danach erhöht sie die `assignmentRevision`. Sie sucht die lebende `RULE`-Zuweisung
desselben Pakets, sonst `NO_EFFECT`. Der Guard prüft `PROCESSING` mit den auslösenden Urhebereinträgen als `actors`
(ohne `onlyBy` `ACTIVATION` oder `TARGET_CHANGE`, wie beim Zuweisen) und der beendeten Zuweisung in `assignments`;
`planned` und alle übrigen Deltas bleiben leer. Eine Abweisung ist
`CommandRejected` mit dem Code des Guards und dem Ereignis `REJECTED`, `transition` `END`. Die Fachwirkung entsteht
erst nach `Allow`.

**Lückentabelle.** Stand vor dem Code: `AssignmentGate` prüft allein Identität, Rolle und `approvalRequired`.
`ModelRightsChangeGuard` weist jede Zuweisungsänderung mit `POLICY_UNAVAILABLE` ab. Der Kern wiederholt
`OWN_ADVANTAGE_REJECTED` nach `retryPolicy`.

| Liefer-Punkt | Fehlender Fall | Rot unter |
|---|---|---|
| 1 | `AssignmentGateTest`: Identität in `DISABLED` mit `LEFT` und in `DELETED` sowie Dienstidentität ohne wirksame Verantwortliche ergeben `IDENTITY_NOT_ASSIGNABLE`. `DISABLED` mit anderem Grund und `PLANNED` sind zuweisbar | Wegfall der Zustandsprüfung |
| 1 | `AssignmentGateTest`: fehlende Art in `identityKinds` ergibt `IDENTITY_KIND_NOT_ALLOWED` vor `ROLE_APPROVAL_REQUIRED` | Wegfall oder Tausch der Prüfung |
| 1 | `AssignmentGateTest`: Identität der Person eines auslösenden Urhebers ergibt `OWN_ADVANTAGE_REJECTED`, auch bei bestehender Zuweisung. `onlyBy` `ACTIVATION` zählt nicht | Wegfall von h); h) nach `NO_EFFECT` |
| 1 | `AssignmentGateTest`: `everActive` falsch ergibt `SCHEDULED` ohne Relation | konstanter Zustand `ACTIVE` |
| 1 | `AssignmentGateTest`: `assignmentRevision` von Identität und Person in jeder Wirkung und vor dem ersten Lesen | Wegfall der Erhöhung |
| 2 | `AssignmentEndComparisonTest`: Wegfall eines von einem Verbot genannten Namens ist Vorteil. Bleibt er über eine andere Zuweisung erhalten, ist es keiner, ebenso bei einer Identität außerhalb `P` | Vergleich ohne verbleibende Zuweisungen; Vergleich ohne Verbot |
| 2 | `AssignmentGateTest`: Abweisung des Guards hinterlässt weder Zuweisung noch Relation, Ereignis, Audit der Wirkung oder Auftrag | Schreiben vor der Prüfung |
| 2 | `ProcessKernelTest`: `OWN_ADVANTAGE_REJECTED` führt nach `FAILED` ohne Wiederholung mit Ereignis | Abweisung als Versuch gezählt |
| 1–3 | PostgreSQL: zulässige Zuweisung an eine fremde Identität, Abweisung an die Identität des auslösenden Principals; Entzug einer fremden Zuweisung; abgewiesener Entzug eines eigenen Verbots. Je Fall Zuweisung, Relation, `assignmentRevision`, Outbox, Audit und Auftrag | Schranke ohne h) bzw. Guard ungebunden |
| 3 | PostgreSQL: Derselbe Schritt läuft mit derselben `commandId` erneut und liefert das erste Ergebnis ohne zweite Wirkung, auch ohne Erhöhung der `assignmentRevision`; ein scheiternder Mitschreiber rollt die ganze Wirkung zurück | Ledger umgangen; Teilwirkung |

Keycloak: `make durchstich-ganzer-weg` führt Zuweisung und Entzug über die geänderte Schranke bis zum Ziel. Die
Referenzinstallation dort bindet kein aktives Modell; den Guard belegt der PostgreSQL-Durchstich.

**Gegen die Kriterien im Bezug:**
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „die Verarbeitung weist keiner Identität
dieser Personen eine Rolle zu“ und h) „niemand entzieht … wenn damit ein Verbot gegen sie nicht mehr zutrifft“ halten
die Fälle oben. „Negative (eigene Vorteile)“ hält dieser Slice allein für Zuweisen und Beenden im Prozess.
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Boundary“ und
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) hält der Fall zur Wiederholung.
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation): Verzeichnis, Personenvergleich und Guard
lesen allein den Mandanten der Transaktion; einen eigenen Fall über die Mandantengrenze baut dieser Slice nicht.
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) „Negative (Mandant)“ gilt dem
Rollenkatalog und hat hier keinen Fall.

**Benannt statt gebaut** — je Punkt mit Träger:

- Funktionstrennung und Ausnahmen (SPEC-309 Nr. 3 g), j)): Der Katalog liest `segregationRules` nicht, im
  Referenzpfad gibt es keine anwendbare Regel.
  [Slice 233](../open/slice-233-vertragsfaelle-ausfuehrung-lebenszyklus-funktionstrennung-und-nachweise.md).
- Gültigkeit, Höchstdauer und die Felder `validFrom?`, `validTo?` (Nr. 3 f)): `wave-005-iam`, erster Schreiber der
  Zuweisungsgültigkeit (§1).
- Beginn einer `SCHEDULED`-Zuweisung mit der ersten Aktivierung (SPEC-339 Nr. 6 b)): `wave-005-iam`, Zeile zu
  `IdentityLifecyclePort`.
- Mehrnutzer- und Service-Account-Rechte (Nr. 8): Sie hängen an der wirksamen Abbildung der Ziele und an `account`;
  die Schranke liest beides nicht. Träger: `wave-005-iam`, Angleichung von `ProvisioningTarget` und `TargetMapping`.
- Person der Identität beim Stand des Auslösens (h)): Verglichen wird die Person, die der Urhebereintrag trägt, und die
  heutige. Die frühere Person der Identität liest die Schranke nicht. Angehalten, siehe F-3 unten.
- `responsibility.lost` (SPEC-338 Nr. 3): Der Datensatz führt das Feld nicht; wirksam heißt hier vorhanden, `ACTIVE`
  und ohne fälligen Austritt. Träger: `wave-005-iam`, Zeile zu den Operationen von `IdentityDirectory`.
- `onlyBy` `OWN_ASSIGNMENT` zählt in h) als auslösend; die Ausnahme braucht den Antragsweg.
  [Slice 325](../open/slice-325-zusammenwirken-selbst-beantragter-rollen-belegen.md).
- `END_ASSIGNMENT` mit `unknown` (SPEC-402 Nr. 8: unterbleibt bei einer Berechtigung, die ein Verbot nennt, oder bei
  neuem Bedarf nach SPEC-404): Angehalten, siehe F-2 unten.
- Die Kandidatenwahl nach SPEC-401 Nr. 4 beim Prozessbefehl:
  [Slice 057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).

**Beobachtete Mutationen.** Je Zeile eine Änderung im Wegwerfbaum open-iam-mut-300 neben dem Repo auf `795b4816b`.
Gefahren wurde der engste Sensor, danach wurde zurückgesetzt; der Baum ist entfernt. M12 lief mit der Testdatei aus
`fbecb4c64`.

| Nr. | Änderung am geprüften Code | Sensor | Ergebnis |
|---|---|---|---|
| M1 | `assignable` liefert immer wahr | `AssignmentGateTest` | rot, 1 Fall |
| M2 | Prüfung von `identityKinds` entfernt | `AssignmentGateTest` | rot, 2 Fälle |
| M3 | `identityKinds` nach `approvalRequired` | `AssignmentGateTest` | rot, 1 Fall |
| M4 | Prüfung h) entfernt | `AssignmentGateTest` | rot, 2 Fälle |
| M5 | h) nach der Rückgabe ohne Wirkung | `AssignmentGateTest` | rot, 1 Fall |
| M6 | Zustand immer `ACTIVE` | `AssignmentGateTest` | rot, 2 Fälle |
| M7 | `assignmentRevision` nicht erhöht | `AssignmentGateTest` | rot, 2 Fälle |
| M8 | jedes `onlyBy` nimmt vom Vergleich aus | `AssignmentGateTest` | rot, 1 Fall |
| M9 | `unknown` nicht abgewiesen | `AssignmentGateTest` | rot, 1 Fall |
| M10 | Ergebnis der Rechteprüfung ersetzt durch `Allow` | `AssignmentGateTest` | rot, 2 Fälle |
| M11 | Vergleich ohne beendete Zuweisung | `AssignmentEndComparisonTest` | rot, 3 Fälle |
| M12 | Zeitpunkte vor `at` zählen mit | `AssignmentEndComparisonTest` | rot, 1 Fall |
| M13 | keine Abweisung ohne Wiederholung | `ProcessKernelTest` | rot, 1 Fall |
| P1 | Komposition bindet keine Rechteprüfung an die Schranke | `ProzessRechtePostgresTest` | rot, Entzug |
| P2 | Personenvergleich liefert immer falsch | `ProzessRechtePostgresTest` | rot, Zuweisung |
| P3 | Guard weist beim Beenden nie ab | `ProzessRechtePostgresTest` | rot, Entzug |
| P4 | keine Abweisung ohne Wiederholung | `ProzessRechtePostgresTest` | rot, Zuweisung und Entzug |

Die Auswahl der Verbote im Guard (`prohibited` auf `rule.prohibited`) belegt die zweite Runde unten (F-8).

**Befunde des Code-Reviews** (Report vom 2026-12-10 zu slice-300). Plan der zweiten Runde, vor dem Code:

| Befund | Vorgehen | Fall und Gegenfall | Rot unter |
|---|---|---|---|
| F-1 | Das Beenden reicht dem Guard allein die auslösenden Einträge; Zuweisen und Beenden teilen den Filter nach SPEC-386 Nr. 3 und SPEC-402 Nr. 9 e) und g). Dieselbe Befundklasse (Ausnahme der Spezifikation im zweiten Pfad ohne Träger) trat im Code-Review von [Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) als F-1 auf; dies ist ihr zweites Auftreten. | `AssignmentGateTest`: Einträge mit `ACTIVATION` und `TARGET_CHANGE` fehlen in `actors`; ein Eintrag ohne `onlyBy` und einer mit `OWN_ASSIGNMENT` bleiben | Beenden reicht alle Einträge |
| F-2 | Angehalten, nicht gebaut; Konfliktpfad an den Architect (Gründe unten). | — | — |
| F-3 | Angehalten, nicht gebaut; Konfliktpfad an den Architect (Gründe unten). | — | — |
| F-4 | `endsAssignmentsOnly` verlangt zusätzlich leere `identityMembership`, kein `excludedRequestId` und keine `accessException`; damit stimmt das KDoc. | PostgreSQL `ProzessRechtePostgresTest`, Guard direkt im Kontext `PROCESSING`: Beenden allein ergibt `Allow`; mit Relationsdelta, Objekt, Rolle, Vermerk, neuer Zuweisung, `identityMembership`, `excludedRequestId` oder `accessException` je `POLICY_UNAVAILABLE` | Bedingung `relations.isEmpty()` entfernt (Mutation des Reviews); Bedingung zu `identityMembership` entfernt |
| F-5 | Der Fall zur Wiederholung setzt dieselbe Instanz auf den Befehlsschritt zurück; der Schritt läuft mit derselben `commandId` erneut. Die Probe hält dafür die Instanzen nach dem Befehl in einem Zeitgeberschritt, sodass die Ablage nicht mit dem Ende der Instanz entfällt. | Zuweisen und Beenden: gleiche Zuweisungen, Ereignisse, Audits, Meldungen und `assignmentRevision` | Ablage beim Ausführen nicht gelesen |
| F-6 | Das KDoc des PostgreSQL-Tests nennt je Fall, was er prüft; der Entzugsfall prüft zusätzlich Meldung und `assignmentRevision`. | — | — |
| F-7 | Die Zeile zu Regeln über `role_assignment` entfällt: SPEC-384 Nr. 2 c) lässt `role_assignment` in keiner Regel zu, Nr. 3 weist ein solches Paket ab. Keine Lücke. | — | — |
| F-8 | Zweite Modellvariante der Probe: Das Verbot nennt einen anderen Namen, eine Erlaubnis nennt `reports.read`. | PostgreSQL: Das Beenden der eigenen Zuweisung läuft durch | Filter `prohibited` entfernt |
| F-10 | `docs/user/regelpakete.md` nennt, dass `OWN_ADVANTAGE_REJECTED` und `CAUSES_MISSING` die Instanz ohne Wiederholung nach `FAILED` führen. | — | — |

**Beobachtete Mutationen der zweiten Runde.** Wegwerfbaum open-iam-mut-300 neben dem Repo auf `ba86a9163`. Je Zeile
lief der engste Sensor, danach wurde zurückgesetzt; der Baum ist entfernt.

| Nr. | Befund | Änderung am geprüften Code | Sensor | Ergebnis |
|---|---|---|---|---|
| F1 | F-1 | Beenden reicht alle Urhebereinträge an den Guard | `AssignmentGateTest` | rot, 1 Fall |
| F4a | F-4 | Bedingung `planned.relations.isEmpty()` entfernt (Mutation des Reviews) | `ProzessRechtePostgresTest` | rot, Ausnahme im Kontext `PROCESSING` |
| F4b | F-4 | Bedingung zu `identityMembership.identities` entfernt | `ProzessRechtePostgresTest` | rot, ebenso |
| F4c | F-4 | Bedingung zu `excludedRequestId` entfernt | `ProzessRechtePostgresTest` | rot, ebenso |
| F4d | F-4 | Bedingung zu `accessException` entfernt | `ProzessRechtePostgresTest` | rot, ebenso |
| F5 | F-5 | Kern liest die Ablage eines Befehls nicht (`replay` immer leer) | `ProzessRechtePostgresTest` | rot, Wiederholung: `assignmentRevision` 2 statt 1 |
| F8 | F-8 | Filter `prohibited` entfernt, jede Regel mit `permission` zählt als Verbot | `ProzessRechtePostgresTest` | rot, Erlaubnis: Zuweisung bleibt `ACTIVE` |

Offen und nicht beim Implementer: F-9 (Zeitpunkte erst ab `at` in `AssignmentEndComparison`) entscheidet der Architect,
F-11 (Sollzustandsauftrag im Durchstich durch eine Liste ersetzt) der Verifier.

**F-2, angehalten.** SPEC-402 Nr. 8 verlangt zwei Bedingungen für ein `END_ASSIGNMENT` mit `unknown`. Keine ist
spec-treu baubar:

- Verbotener Name: Die Schranke kennt die Verbote nur über den Guard. `RightsChangeGuard` (SPEC-388 Nr. 1) hat keine
  Operation, die sie nennt, und die Schranke kann einen Urheber `unknown` nicht übergeben. Ohne Port-Änderung gibt es
  keinen Weg. Mit eigener Policy (Keycloak-Komposition, `rights` ungebunden) legt die Spezifikation nicht fest, welche
  Verbote zählen.
- Neuer Bedarf nach SPEC-404: Es gibt keinen Träger; im Bestand ist SPEC-404 nicht umgesetzt (kein
  `DerivedEffectGuard`).

Offen ist auch der Ausgang „unterbleibt“: `FAILED` mit `CAUSES_MISSING` oder `NO_EFFECT`. Der Stand bleibt wie
gebaut: Ein Beenden mit `unknown` läuft. Zur Entscheidung an den Architect.

**F-3, angehalten.** h) verlangt die Person der Identität beim Stand des Auslösens. Für Identitäten der Art `PERSON`
ist sie die Identität selbst. Für eine Dienstidentität ist sie das Ziel von `identity_responsible`, und das hält keine
Datenquelle fest:

- Die Relation hat keine Historie.
- `ProcessCommandContext`, `CauseSet` und die Instanzzeile tragen keine Person des Subjekts; nur ein `ActorRecord`
  trägt seine eigene `personId`.
- `subjectPersonIds` gibt es nur an Provisionierungsaufträgen.
- Das Audit `RESPONSIBLE_CHANGE` ist keine Lesequelle einer Prüfung.

Baubar wäre das erst mit einem neuen Feld an der Instanz, etwa Personen des Subjekts beim Anlegen. Das ist eine
Festlegung der Spezifikation. Zur Entscheidung an den Architect.

**Gelesen wurden:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h) mit „Negative
(eigene Vorteile)“, [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), SPEC-308 Nr. 1,
SPEC-309 Nr. 2 bis 5 und Nr. 8, SPEC-311 Nr. 3, SPEC-338 Nr. 3, SPEC-386 Nr. 6 und Nr. 7, SPEC-401 Nr. 3 e) und
Nr. 9 b), SPEC-402 Nr. 8 und Nr. 9, SPEC-451 Nr. 6, dazu Slice 291 als Vorbild.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Welle 004 ist eröffnet.
[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
[Slice 299](../done/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md) liegen
in `done/`. Die Prozesshandler `ASSIGN_ROLE` und `END_ASSIGNMENT` stehen in der Referenzkomposition
zur Verfügung. Der PostgreSQL-Aufbau kann die geprüften Rechte- und Urheberquellen binden.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Entzug fordert einen Rechtevertrag außerhalb
  des Guards aus Slice 291.
- `in-progress` → `open` (blockiert — Carveout?): Guard, Rollenquellen oder vorgesehenes Prozessprofil fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die beiden geschützten Prozessbefehle sind auf `main` integriert. Die Durchstiche und `make gates`
bestehen. §7 verankert unabhängigen Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Entzug könnte vor der Rechteprüfung Folgen bei einem Ziel auslösen. **Ausgang:** bei Closure.
- Eine bereits festgeschriebene Prozesswirkung könnte beim Wiederanlauf erneut auftreten.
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
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** [Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
(ein Beleg). Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
