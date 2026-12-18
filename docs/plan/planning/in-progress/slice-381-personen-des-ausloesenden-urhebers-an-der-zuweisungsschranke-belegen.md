# Slice slice-381: Personen des auslösenden Urhebers an der Zuweisungsschranke belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary
(Hintergrundverarbeitung)“ · [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-309 Nr. 3 h) · SPEC-348 Nr. 5, Nr. 6 und Nr. 7

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-381`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Fälle halten beide Glieder von SPEC-309 Nr. 3 h) auf der Seite des auslösenden Urhebers: Die Identität gehört
„weder beim Stand des Auslösens noch heute“ zur Person eines für sie auslösenden Urhebers. Heute hält das allein die
Form von `RecordPrincipalIdentity.belongsTo`: Es vereinigt die beim Auslösen festgehaltene Person (`actor.personId`,
Person von `actor.identityId`) mit der heutigen über die Principal-Zuordnung. Die Gegenprobe G2 der Verifikation von
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) (Vergleich allein mit der
festgehaltenen Person) bleibt in allen Fällen der Schranke grün; `AssignmentGateTest` ersetzt `AssignmentPeople` durch
eine Attrappe, und `open-iam-identity` hat keinen Fall zu `belongsTo`. Die festgehaltene Person hält G1 nur über einen
Fall von `PrincipalIdentityDurchstichTest`, nicht über die Schranke.

Herkunft: Verifikation von [slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md),
V-2 und Auflage A-2 (Code-Review F-5).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Person der zugewiesenen Identität beim Stand des Auslösens —
  [slice-355](../open/slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md); dort fehlt
  ein
  Träger in der Spezifikation, hier nicht.
- Herkunft des Kandidaten bei einem frischen Prozessbefehl —
  [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md).
- `REQUEST` aus einer Anfrage mit `requester.causes` — die Schranke des Prozesses führt diesen Weg nicht; er gehört zum
  Antragsweg in `wave-005-iam`.
- Änderung der Schranke oder von `belongsTo` — Hauptcode ändert der Slice nur, wenn ein Fall eine Abweichung von
  SPEC-309 Nr. 3 h) zeigt; dann nennt §3 sie vor dem Diff.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Fälle zu `RecordPrincipalIdentity.belongsTo` in `open-iam-identity` (`make test`) über den Zustandsraum der
      Personen des Urhebers gegen die heutige Person der Identität: festgehaltene Person beim Auslösen {gleich,
      andere} × heutige Person über die Principal-Zuordnung {gleich, andere, keine Zuordnung, Zuordnung in einem
      anderen Mandanten}, alle Paare; die Erwartung ist „gehört dazu“ genau dann, wenn ein Glied gleich ist. Die
      Mutationen G1 und G2 der Verifikation von slice-323 und ein fest gesetzter Mandant machen je einen Fall rot
      (Ergebnis in §3).
- [x] Ein Fall im PostgreSQL-Durchstich: Die Principal-Zuordnung des auslösenden Urhebers wechselt zwischen Auslösen und
      Schritt zur Person der Identität, die beim Auslösen eine andere war; das Zuweisen des Prozesses endet mit
      `OWN_ADVANTAGE_REJECTED`, Instanz `FAILED`, Audit `REJECTED`, keine Zuweisung. Der Fall nutzt den Aufbau einer
      vorhandenen Klasse ohne eigene Datenbank.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.


| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `TriggeringPeopleTest` in `open-iam-identity` | neu | Liefer-Punkt 1 nach SPEC-309 Nr. 3 h) und SPEC-348 Nr. 5 |
| `IdentityWelt` in `open-iam-identity` | update | ein zweiter Mandant für die Spalte „Zuordnung in einem anderen Mandanten“: `open`, Parameter `tenantId` an `tx`, `identity`, `service`, `responsible` und `link`, Vorgabe der bisherige Mandant |
| `ProzessRechtePostgresTest` | update | Liefer-Punkt 2 |
| `ProzessRechteFixture` | update | `relinkOperator`: Zeile der Zuordnung und Zähler direkt im Speicher; die Kennung der Zeile wird gehalten |
| `harness/sensors/durchstich.md` | update | Fall des Durchstichs |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | aus `make gates`: `open-iam-identity` und `referenzanwendung`; Messdateien von `blf-engine` und `blf-testing` nach dem Merge (unten) |

**Abgleich mit dem Ist-Stand (Implementer, 2026-12-18):** `RecordPrincipalIdentity.belongsTo` vereinigt die Personen
des Urhebers aus `PrincipalMembership.people` — `actor.personId`, heutige Person von `actor.identityId`, Person der
heutigen Zuordnung des Principals im Mandanten des Aufrufs (`formerPersonId` einer Zeile ohne Identität, sonst die
heutige Person ihrer Identität) — und schneidet sie mit `previousPersonId` und der heutigen Person der Identität.
`AssignmentPeople.linked` in `open-iam-access` ruft es mit `previousPersonId` leer; das ist die Form der Fälle.
Abweichend von §1 hat `open-iam-identity` seit dem Plan einen Fall zu `belongsTo`: `SamePersonTest` „die Zugehörigkeit
zum Betroffenen gilt über heutige und frühere Person“ prüft die Seite der Identität (heutige und festgehaltene Person),
nicht die Glieder des Urhebers. Die Lücke aus §1 besteht damit weiter. Die Rückführungen aus §4 treten nicht ein: Die
Zuordnung lässt sich in `ProzessRechteFixture` ohne eigene Datenbank wechseln, wie `AccessReadDurchstichTest` es tut.
Die Spalte „Zuordnung in einem anderen Mandanten“ steht in beiden Richtungen, damit jeder fest gesetzte Mandant einen
Fall rot färbt. Gelesen wurden SPEC-309 Nr. 3 e) und h), SPEC-348 Nr. 4 bis Nr. 7 und Nr. 11, SPEC-346 Nr. 10.

**Zustandsraum der Urheber-Seite** — Identität `T` (`PERSON`), Urheber `u` mit `ActorRecord(u, identityId = E,
personId = E)`; Erwartung nach SPEC-309 Nr. 3 h) mit SPEC-348 Nr. 5 und Nr. 6: „gehört dazu“ genau dann, wenn ein
Glied die Person `T` ist. Fall `TriggeringPeopleTest` „die Identität gehört zum Urheber genau dann, wenn die
festgehaltene oder die heutige Person ihre ist“, je Zeile eine Assertion mit der Zelle als Meldung.

| festgehalten (`E`) | heutige Zuordnung von `u` | Aufruf in | erwartet |
|---|---|---|---|
| gleich (`E = T`) | Dienstidentität mit Verantwortlicher `T` | `t-1` | ja |
| gleich | andere Person | `t-1` | ja |
| gleich | keine | `t-1` | ja |
| gleich | in `t-2` auf eine Identität mit der Kennung `T` | `t-1` | ja |
| gleich | in `t-1` auf eine Identität mit der Kennung `T` | `t-2` | ja |
| andere | Dienstidentität mit Verantwortlicher `T` | `t-1` | ja |
| andere | andere Person | `t-1` | nein |
| andere | keine | `t-1` | nein |
| andere | in `t-2` auf eine Identität mit der Kennung `T` | `t-1` | nein |
| andere | in `t-1` auf eine Identität mit der Kennung `T` | `t-2` | nein |

Fall „jedes Glied der Personen des Urhebers trägt die Zugehörigkeit allein“: allein `personId` (Identität heute einer
anderen Person), allein die heutige Person von `identityId` (Verantwortliche seit dem Auslösen gewechselt), allein
`personId` einer Zeile ohne Identität (SPEC-348 Nr. 5), keines.

Durchstich: `ProzessRechtePostgresTest` „die Verarbeitung weist keine Rolle zu, wenn der Urheber nach dem Ausloesen der
Identitaet zugeordnet ist“ — `operator` (zugeordnet `own`) legt `other` in `berichte` an, wird vor dem Schritt `other`
zugeordnet; erwartet `OWN_ADVANTAGE_REJECTED`, Instanz `FAILED` nach einem Versuch, Audit `REJECTED`, keine Zuweisung,
Relation, Ereignis, Meldung und `assignmentRevision`.

Mutationen in einer Wegwerfkopie des committeten Stands, engster Lauf `:open-iam-identity:test --tests
TriggeringPeopleTest`, an `RecordPrincipalIdentity`: G1 Personen des Urhebers in `belongsTo` allein aus der heutigen
Zuordnung; G2 allein aus `personId` und `identityId`; M1 `actor.personId` fällt weg; M2 die Person von
`actor.identityId` fällt weg; M3 `formerPersonId` fällt weg; M4 fest gesetzter Mandant `t-1` in `belongsTo`; M5 fest
gesetzter Mandant `t-2`; M6 die heutige Person der Identität fällt weg; M7 `previousPersonId` fällt weg (erwartet
grün im neuen Test, rot in `SamePersonTest`).

**Ergebnis der Mutationen** (Implementer, 2026-12-18; Wegwerfkopie aus `git archive` von `498dfb0ea`, engster Lauf
`:open-iam-identity:test --tests TriggeringPeopleTest --tests SamePersonTest`, JDK 21, offline, 6 GB): Jede Mutation
ersetzt den Rumpf von `belongsTo` durch die ausgeschriebene Menge (`setOfNotNull` der Glieder); die Kontrolle M0 mit
allen Gliedern bleibt in beiden Klassen grün (11 Fälle). Die Spalten nennen die Zellen, die von der Erwartung abwichen.

| Mutation | Matrix (`Zelle`) | Glieder (`Zeile`) | `SamePersonTest` |
|---|---|---|---|
| G1 allein heutige Zuordnung | `SAME × OTHER`, `SAME × NONE`, `SAME × LINK_IN_T2`, `SAME × LINK_IN_T1` falsch | `personId`, `identityId` falsch | rot (Zugehörigkeit) |
| G2 allein festgehalten | `OTHER × SAME` falsch | `Zeile ohne Identität` falsch | rot (Zugehörigkeit) |
| M1 ohne `actor.personId` | grün | `personId` falsch | rot (Zugehörigkeit) |
| M2 ohne Person von `actor.identityId` | grün | `identityId` falsch | grün |
| M3 ohne `formerPersonId` | grün | `Zeile ohne Identität` falsch | grün |
| M4 Mandant fest `t-1` | `SAME × LINK_IN_T1`, `OTHER × LINK_IN_T1` `ScopeViolation` | grün | grün |
| M5 Mandant fest `t-2` | jede Zelle außer `LINK_IN_T1` `ScopeViolation` | jede Zeile `ScopeViolation` | rot (`ScopeViolation`) |
| M6 ohne heutige Person der Identität | jede Zelle `false` | jede Zeile `false` | rot (Zugehörigkeit) |
| M7 ohne `previousPersonId` | grün | grün | rot (Zugehörigkeit) |

Ein fest gesetzter Mandant färbt die Zellen rot, deren Mandant des Aufrufs ein anderer ist, und zwar mit
`ScopeViolation` aus der Prüfung des Geltungsraums der Doubles, nicht mit einer falschen Antwort: Die Doubles lassen
keinen Zugriff außerhalb des Mandanten der Transaktion zu. M7 liegt auf der Seite der Identität (SPEC-348 Nr. 6,
festgehaltene Person des Betroffenen); die Schranke ruft `belongsTo` ohne sie, ihren Weg trägt
[slice-355](../open/slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md). Der Fall im
Durchstich ist weder gelaufen noch mutiert: E2E-Läufe fährt die Closure. Ob der Fall unter G2 rot wird oder die
Rechteprüfung nach SPEC-386 den Schritt mit demselben Code abweist, ist nicht beobachtet; den Glied-Wechsel selbst
halten die Unit-Fälle oben. Die Dauer des Falls (§6) misst der E2E-Lauf an der Closure; der Diff ändert Dateien unter
`referenzanwendung/` und ist damit Auslöser.

**Merge von `main` (`dfc5a82af`, Implementer, 2026-12-18):** Konflikt allein in den Importen von
`ProzessRechteFixture`. `RecordPrincipalIdentity` ist zwischen dem Stand der Mutationen und dem Merge unverändert. Nach
dem Merge endete `make coverage-check` mit `fremde-kennung`: Die eingecheckten Messdateien von `test-blf-engine-jdk21`
und `test-blf-testing-jdk21` führen für `RecalculationPreparation` eine andere Klassen-Kennung als die übersetzte
Klasse, die in jedem Arbeitsbaum dieses Stands bytegleich ist, auch nach frischer Übersetzung von `blf-engine`. Der
Lauf hat die beiden Stempel gelöscht; `make gates` fuhr die Einheiten (`PASS`) und schrieb Stempel und Messdateien neu.
Die Stempel blieben gleich, die Messdateien tragen die Kennung der übersetzten Klasse.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Principal-Zuordnung lässt sich im Durchstich nicht ohne
  eigenen Aufbau wechseln; dann trägt ein eigener Slice den Durchstich-Fall, und dieser behält Liefer-Punkt 1.
- `in-progress` → `open` (blockiert): Die Fälle zeigen, dass `belongsTo` ein Glied von h) anders liest als die
  Spezifikation, und die Lesart ist offen; dann entscheidet der Architect zuerst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, die Mutationen sind rot, `make gates` und `make e2e-embedded` sind grün, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Jeder Fall im Durchstich verlängert ihn; die E2E-Targets nähern sich Trigger T3 von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)
  (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`). Der Plan nennt die Dauer des Falls mit Stand.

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

**Ergebnis.** `TriggeringPeopleTest` hält beide Glieder von `SPEC-309` Nr. 3 h) auf der Seite des auslösenden
Urhebers: die Matrix festgehaltene Person {gleich, andere} × heutige Zuordnung {gleich, andere, keine, anderer Mandant
in beiden Richtungen} und je Glied der Personen des Urhebers einen Fall. G1, G2 und ein fest gesetzter Mandant färben
Fälle rot (§3). Im PostgreSQL-Durchstich endet das Zuweisen nach einem Wechsel der Principal-Zuordnung des Urhebers
zur Person der Identität mit `OWN_ADVANTAGE_REJECTED`. Hauptcode ist unverändert; `belongsTo` liest h) wie die
Spezifikation, die Rückführungen aus §4 sind nicht eingetreten.

**Belege.** Code-Review: [Report](../../../reviews/2026-12-18-slice-381-code.md) in `5ebbd3fb0`, nicht
merge-blockierend (F-1, F-2 INFO). Verifikation: [Bericht](../../../reviews/2026-12-18-slice-381-verifikation.md) in
`0cccc6ec8`, Liefer-Punkte 1 und 3 erfüllt, 2 erfüllt bis auf den Lauf der Closure (F-1 LOW, F-2, F-3 INFO).

**DoD.** Die Liefer-Punkte stützen sich auf die Verifikation, Liefer-Punkt 2 zusätzlich auf den E2E-Lauf unten. `main`
ist in `25c829446` und `003867760` in den Zweig gemergt. Danach `make test` Exit 0, `make spec-abdeckung` Exit 0 ohne
Befund (Matrix unverändert gegen `d6416f158`, kein Commit nötig), `make coverage-check` ohne `fremde-kennung`. `make
stempel-check` nannte `integration-open-iam-connector-keycloak-jdk21` ohne gültigen Stempel; `make contract-test` und
`make integration-test` `PASS`, Stempel in `055dc8028`. Danach nennt `make stempel-check` keine Integrations- oder
Generator-Einheit ohne gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
`make gates` Exit 0 auf `003867760` mit den Stempeln aus `055dc8028` und auf dem Stand dieser Notiz.

**E2E an der Closure** (`SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7: der Diff ändert Dateien unter
`referenzanwendung/src/durchstich/`, damit laufen alle E2E-Targets nach Nr. 1;
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), nacheinander auf `055dc8028`,
dem Stand nach dem letzten Merge von `main`:

| Target | Exit | Dauer | Fälle |
|---|---|---|---|
| `make e2e-embedded` | 0 | 311 s | 180, keiner rot; `durchstichTest` 255 s; `ProzessRechtePostgresTest` 6 Fälle in 14,9 s, der neue Fall 1,0 s |
| `make keycloak-e2e-embedded` | 0 | 164 s | 12 im Lauf `keycloak`, 1 im Lauf `ganzer-weg`, keiner rot |

Der Laufnachweis von `ganzer-weg` trägt `sauber nein`: Während des Laufs war allein diese Plan-Datei geändert, eine
Markdown-Datei unter `docs/` (Ausnahme nach Nr. 6). Seit `055dc8028` ändert sich bis zu dieser Notiz keine Datei
außerhalb der Ausnahme.

**Ausgang je Befund.**

- Code-Review F-1 und Verifikation F-2 (Durchstich-Fall unter G2 nicht beobachtet; das Orakel trennt h) nicht von
  einer Rechteprüfung nach `SPEC-386` Nr. 3 mit demselben Code): ohne weiteren Lauf geschlossen. Das Review belegt am
  Code, dass beim Zuweisen allein h) über `triggeredBy` mit diesem Code abweist (`RightsChangeGuard` öffnet die
  Schranke allein beim Beenden); die Glieder halten die Unit-Fälle mit gesehener G2 (§3, Verifikation). Eine Mutation
  im Durchstich wäre ein zweiter E2E-Lauf für dieselbe Aussage. Gezählt unten.
- Code-Review F-2 (Stempel gelöscht statt Stichprobe): ohne Handlung, der committete Stand stammt aus dem Lauf der
  Einheiten; nach dem zweiten Merge meldet `make coverage-check` keine `fremde-kennung`. Gezählt unten.
- Verifikation F-1 (Kopf nennt `SPEC-348` Nr. 6 und Nr. 11): behoben, der Kopf nennt Nr. 5, Nr. 6 und Nr. 7; Nr. 11
  steht unter „Gelesen wurden“.
- Verifikation F-3 (Merge von `main` nötig): erledigt mit den Merges oben, Stempel und Gates danach.

**Risiken aus §6.**

1. Dauer des Durchstichs: *weiter offen* im Register. Der neue Fall kostet 1,0 s; die beiden Targets brauchen
   zusammen 475 s gegen 1200 s aus T3 von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md). Träger
   bleibt `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.

**Lerneintrag.**

- *Benannte Lücke im Schnitt eines Durchstich-Falls, Regel-Kandidat:* Ein Fall, dessen erwarteter Fehlercode aus zwei
  Prüfungen kommen kann, belegt die Prüfung des Plans erst, wenn der Plan nennt, welche ihn trägt und warum die andere
  am Aufbau nicht greift; sonst bleibt der Fall grün, wenn die gemeinte Prüfung fehlt. Hier trug das Review die
  Begründung nach. Gezählt in `BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht`, neu, offen.
- *Beobachtung an `main`:* Der Merge von slice-551 nach `main` (`b0470eeec`) behielt mit dem Merge-Treiber den Stempel
  von `integration-open-iam-connector-keycloak-jdk21` aus slice-543, der nicht zum Eingang nach slice-551 passt; die
  nächste Closure fährt die Einheit. `AGENTS.md` §3.8 nennt den Konflikt harmlos, die Kosten trägt der nächste Slice.
  Gezählt in `BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel`, neu, offen.

**Beobachtungs-Register.** `evidence/slice-381.md` angelegt in:

- `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (Verifikation F-1), verkörpert;
- `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (Risiko 1), offen, 4 Belege;
- `BEO-ALL/commit-loescht-stempel-seiner-einheiten` (Code-Review F-2), offen, 2 Belege;
- `BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht` (Code-Review F-1, Verifikation F-2), neu, 1 Beleg;
- `BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel` (Stempel nach dem Merge), neu, 1 Beleg.

Kein Eintrag erreicht mit diesem Slice genau 3×.

**Folge-Slices.** Keiner. Die Träger aus §1 bestehen: slice-355 (Person der Identität beim Auslösen), der Antragsweg
in `wave-005-iam`.

**Was ging anders als geplant:** `open-iam-identity` hatte beim Start schon einen Fall zu `belongsTo` (§3, Abgleich);
die Lücke auf der Seite des Urhebers bestand weiter. Nach dem ersten Merge waren Messdateien zweier Einheiten
nachzuziehen (§3, Merge von `main`). An der Closure liefen beide E2E-Targets, nicht allein `make e2e-embedded` aus §5,
weil Nr. 6 b) alle verlangt.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt in den Tests von
`open-iam-identity` und im Durchstich der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten;
`BEO-ALL/tragende-stelle-ohne-fall` liegt der Herkunft nach nahe.

Alle berührten Sub-Areas GF.
