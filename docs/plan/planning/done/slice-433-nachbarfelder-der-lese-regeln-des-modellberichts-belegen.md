# Slice slice-433: Nachbarfelder der Lese-Regeln des Modellberichts belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice schließt die Klasse, die
[slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md) an der Matrix
des Modellberichts nach `SPEC-387` hinterlässt; die Welle trägt diesen Bericht.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (4), der Satz „jede andere liest allein das Feld, an dem sie steht“.

**Verantwortlich:** Claude (Zweig `slice-433`).

**Autor:** Claude (Planner, Closure von slice-411). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede lesende Prüfung eines Lese-Regel-Falls aus `SPEC-387` Nr. 9 b) (4) hat einen Fall im Stand „mit Wert,
liest, und frei“: Das gelesene Feld hat einen Wert, die Prüfung läuft und meldet ihren Verstoß, während ein Nachbarfeld
desselben Eintrags, das sie nicht liest, einen Verstoß trägt. Das gilt für die Regeln (`ModelRuleReadingTest`) und für
den Prüffall (`ModelCaseReadingTest`), vollständig je Eintrag und je Feld, das ein Verweis liest.

Herkunft: Review und Verifikation von
[slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md), F-5 und V-1.
Drei
Mutationen überleben `:blf-policy:test`: `identityId` eines Principals prüft die Identität nur mit Wert von `issuer`
(N4), `call` eines Prüffalls nur mit Wert von `caseId` (N6), `assignedTo` einer Rolle nur mit Wert von `permissions`
(M4). Ursache ist der Zustandsraum, nicht die einzelne Zelle: Die vier Stände von `assertReadings` stellen nie eine
lesende Prüfung neben einen Verstoß an einem Nachbarfeld, das sie nicht lesen soll; jede Abhängigkeit der lesenden
Prüfung von einem Nachbarfeld bleibt unsichtbar. Der Code liefert nach der Lesung den Bericht, den (4) verlangt; es
fehlt der Fall, nicht das Verhalten.

Zuerst schreibt der Implementer den fünften Stand in den Zustandsraum von §3 (Stand, Erwartung, Gilt für) und je Zelle
das Nachbarfeld, dann erst entstehen die Fälle, sonst hält ein Fall eine Lesart fest, die niemand gewählt hat. Zeigt
ein Fall, dass der Code (4) verletzt, ändert der Slice den Code; sonst bleibt `src/main` unberührt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung der Zellen R01 bis R36, C01 bis C27 und D01 bis D04 aus slice-411: Der fünfte Stand ergänzt die
  vier Stände, er ersetzt keinen, und jede bestehende Zelle gilt weiter.
- Kein Fall zum dritten Schlüssel der Ordnung nach Nr. 10 c) (`code`): Die Stelle liegt in den Seeds des Testkits
  außerhalb von `blf-policy` und ist in slice-411 als Grenze benannt.
- Keine Änderung des Wortlauts „den Teilen daneben nicht“ in (4) und in der Nutzerdoku: Er ist enger als der Code,
  aber kein Verstoß, und ein Fall des fünften Standes hängt nicht an ihm.
- Kein Werkzeug für Mutationsproben (etwa PIT): Ein solches Gate braucht eine ADR und die Entscheidung des Menschen
  (`BEO-ALL/tragende-stelle-ohne-fall`); der Slice belegt mit eigenen Mutationen im Wegwerfbaum.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Zustandsraum und Satztabelle: §3 trägt vor dem ersten Fall den fünften Stand „mit Wert, liest, und frei“ und je
      Lese-Regel aus (4) mit lesender Prüfung die Zelle mit ihrem Nachbarfeld, vollständig je Eintrag und je Feld, das
      ein Verweis liest; die Satztabelle führt jeden Satz von (4) mit Zelle und Fall oder Ausnahme mit Grund.
- [x] Fälle zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): `assertReadings` führt den
      fünften Stand für Regeln und Prüffall; je Zelle ein Fall, der unter der Mutation „die lesende Prüfung hängt vom
      Nachbarfeld ab“ rot wird (N4, N6 und M4 eingeschlossen), in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/test/` (`ModelReadings`) | update | fünfter Stand in `assertReadings` |
| `blf/core/blf-policy/src/test/` (`ModelNeighbors`) | neu | Nachbarfelder je Eintrag und der Aufbau mit einem Nachbarn |
| `blf/core/blf-policy/src/test/` (`ModelRuleReadingTest`, `ModelCaseReadingTest`) | update | je Zelle der Nachbarfall |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelCaseReader`) | update, falls ein Fall (4) verletzt zeigt | Leser folgt dem Satz |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

### Ist-Messung am Start (Schritt 12)

Gegenstand sind die Testquellen von `blf-policy` zu den Lese-Regeln (`git ls-files blf/core/blf-policy/src/test`, `.kt`
und `.java`): `ModelReadings.kt` (60 Zeilen, `assertReadings` mit vier Ständen), `ModelRuleReadingTest.kt` (405 Zeilen,
17 Fälle, davon 10 `assertReadings`-Fälle mit 33 `Reading`), `ModelCaseReadingTest.kt` (325 Zeilen, 10 Fälle, davon 9
`assertReadings`-Fälle mit 27 `Reading`). `ModelDuplicateReadingTest.kt` (D01 bis D04) belegt die Doppel in dem Stand
„Doppel und weiterer Verstoß“ und bleibt unberührt; `ModelFixture.kt` bleibt unberührt. Kein Fall entfällt oder zieht
um; eine Tabelle `Fall → Ziel` entfällt. `src/main` bleibt unberührt, wenn kein Fall (4) verletzt zeigt (§1).

### Zustandsraum: der fünfte Stand

Zu den vier Ständen aus slice-411 kommt ein fünfter. Er ist je `Reading` ein Fall je Nachbarfeld:

| Stand | Erwartung | Gilt für |
|---|---|---|
| mit Wert, liest, und frei | der Verstoß der lesenden Prüfung und der Verstoß am Nachbarfeld, geordnet nach Nr. 10 c), einen gleichen einmal | (4) zweiter Punkt: „jede andere läuft, auch an demselben Objekt und an jedem Eintrag derselben Liste“ und „jede andere liest allein das Feld, an dem sie steht“ |

Aufbau: der Stand „mit Wert, liest“ jeder Zelle, in den ein Nachbar den Wert eines Felds nimmt (`ModelNeighbors.kt`:
ein Wert der falschen Art oder ein unbekannter Wert, je Feld einer; ein Feld, das ein Verstoß trifft, hat keinen Wert).
Erwartung aus (4), nicht aus dem Ist: Ein Nachbar ist ein Feld, das (4) für die Prüfung nicht nennt. Hängt der Bericht
vom Nachbarn ab, ist er kein Nachbar, sondern ein gelesenes Feld, und steht in Spalte „liest“.

**Nachbarn je Eintrag** (jedes Feld des Eintrags, das die Prüfung nicht liest):

| Eintrag | Nachbarfelder |
|---|---|
| Regel (`rules[1]`) | `effect`, `actions`, `resource`, `attributes`, `condition`, `permission`, `path`, `relationTypes`, `target`, `process`, ein unbekanntes Feld; dazu eine zweite Regel mit Verstoß |
| `target` | `typeId`, `path`, `condition`, ein unbekanntes Feld |
| Schritt hinter dem geprüften | ein Schritt mit unbekannter Richtung hinter dem Schritt der Prüfung |
| Teil `args[1]` der Bedingung | eine unzulässige Funktion neben dem geprüften Knoten |
| geschütztes Attribut | `typeId`, `attributeId`, `onDenied`, ein unbekanntes Feld |
| `principals[i]` | `issuer`, `principalId`, `principalType`, `identityId`, `systemRoles`, ein unbekanntes Feld |
| `roles[i]` | `roleId`, `permissions`, `owners`, `assignedTo`, ein unbekanntes Feld |
| `identities[i]` | `identityId`, `kind`, `active`, `attributes`, ein unbekanntes Feld |
| `objects[i]` | `typeId`, `objectId`, `attributes`, `undetermined`, ein unbekanntes Feld |
| `relations[i]` | `relationTypeId`, `sourceId`, `targetId`, `dormant`, ein unbekanntes Feld |
| `request.resource` | `kind`, `typeId`, `objectId`, `proposed`, `proposedRelations`, ein unbekanntes Feld |
| `request` | `principal`, `process` (mit der Bedingung über beide Felder an `request`), `action`, `resource`, `attributeId`, `relationTypeId` und `targetRef` zusammen, ein unbekanntes Feld |
| `proposedRelations[i]` | `relationTypeId`, `targetId`, ein unbekanntes Feld |
| Prüffall | `caseId`, `state`, `call`, `request`, `expected`, ein unbekanntes Feld; dazu ein zweiter Prüffall mit Verstoß |
| Liste, in der die Prüfung am Eintrag steht | ein weiterer Eintrag derselben Liste mit Verstoß (`actions`, `attributes`, `relationTypes`, `undetermined`, `assignedTo`, `proposedRelations`, `roles`, `principals`, `objects`, `relations`) |

**Matrix der Zellen** (Zellen und Namen wie in slice-411; Spalte „liest“ nennt die Felder des Eintrags und der gelesenen
Einträge, die kein Nachbar sind, mit dem Satz aus (4), der sie nennt):

| Zelle | liest (kein Nachbar) |
|---|---|
| R01 | `resource` (Aktionen lesen `resource`) |
| R02, R03 | `resource`, `actions` (`attributes` liest beide); Einträge von `attributes` liegen unter dem Feld (Ausnahme 1) |
| R02b | `resource` (Einträge lesen allein `resource`); ein weiterer Eintrag von `attributes` als Nachbar |
| R04, R05 | `resource`, `actions` (`relationTypes` liest beide) |
| R06 | `resource`; ein weiterer Eintrag von `relationTypes` als Nachbar |
| R07, R08 | `resource`, `actions`; unter `target` kein Nachbar (Ausnahme 1) |
| R09 bis R11 | `resource`, `actions`, `effect` (fehlendes `target`) |
| R12, R13 | `resource`, `effect` und der Inhalt von `target` (`typeId`, `path`, `condition`: Leere); `actions` ist Nachbar |
| R14, R15 | `relationTypes`, `resource`, `actions` (`relationTypes` liest es) und `target.typeId` selbst; `path` und `condition` unter `target` sind Nachbarn |
| R16 | wie R14 und `target.typeId` (ohne `typeId` beginnt der Weg am Typ aus `relationTypes` und `resource`); Schritt dahinter als Nachbar, Schritt selbst Ausnahme 2 |
| R17 | `target.typeId`; Regel und `path` sind Nachbarn |
| R18 | wie R14 und `target.typeId` |
| R19 | `resource`; Schritt dahinter als Nachbar, Schritt selbst Ausnahme 2 |
| R20 | `resource`; der Knoten daneben als Nachbar |
| R21 | `resource` und alle Schritte davor; Schritt dahinter als Nachbar |
| R22 | alle Schritte (das Ende bei `identity` liest alle) |
| R23 bis R29 | `resource`, `actions`, `permission`, `path`, `condition`, `target` (`process` liest sie) und über `target` `effect` und `relationTypes`; unter `process` kein Nachbar (Ausnahme 1) |
| R30 | `resource` (Quelle der Argumente); der Knoten daneben als Nachbar; ein Verstoß der Form am Knoten selbst nimmt ihm den Typ und ist kein Nachbar |
| R31 | `resource` (Quelle des obersten Knotens) |
| R32 | `typeId`, `attributeId` |
| C01 bis C04, C09, C10 | `typeId` und `objectId` jedes Eintrags von `objects`, `identityId` jedes Eintrags von `identities`; `relationTypeId` des Endes bzw. der Anfrage; `kind` und `typeId` der Ressource, wo (4) sie nennt |
| C05, C06 | `identityId` jedes Eintrags von `identities` |
| C07, C08 | `typeId`, `objectId` bzw. `relationTypeId`, `sourceId`, `targetId` beider Einträge |
| C11 bis C13 | `typeId`; bei `undetermined` auch `attributes` |
| C14 bis C18 | `kind` (und bei `objectId` `typeId`, bei `action` `attributeId`, `relationTypeId`) |
| C19 bis C22, C25 | `typeId` der Ressource (und `kind`, wo (4) es nennt) |
| C23, C24 | `relationTypeId` der Anfrage bzw. der vorgeschlagenen Beziehung |
| C26, C27 | `kind`, `attributeId`, `relationTypeId` (`action` liest alle drei), `typeId` |
| K01, K02 (neu) | `call.time` und `call.permissions` lesen allein ihr Feld: kein gelesenes Feld, jeder Nachbar des Prüffalls |

**Satztabelle:** Jeder Satz von (4) behält seine Zelle aus slice-411; der fünfte Stand deckt die ersten beiden Sätze
2 je Zelle der Matrix.

| Satz von (4) | Zelle | Ausnahme |
|---|---|---|
| „jede andere läuft, auch an demselben Objekt und an jedem Eintrag derselben Liste“ | je Zelle der Matrix, Stand „mit Wert, liest, und frei“ | keine |
| „jede andere liest allein das Feld, an dem sie steht, und die Felder darunter“ | je Zelle der Matrix, Stand „mit Wert, liest, und frei“ | Nachbarn unter einem Feld, das nicht stehen darf (Ausnahme 1); Ansatz des eigenen Schritts (Ausnahme 2) |
| „was eine Prüfung über ihr Feld hinaus liest, nennen die folgenden Punkte“ | Spalte „liest“ der Matrix je Zelle | ein Nachbar der Spalte ist kein Fall, sondern der Stand „ohne Wert, liest“ |

**Ausnahmen, benannt statt gebaut** (kein Fall, weil (4) die Folge nicht trägt):

1. Unter einem Feld, das an seiner Stelle nicht stehen darf (`target`, `attributes`, `relationTypes` bei einer Aktion,
   die sie nicht zulässt; `process` einer Regel, die `SPEC-384` Nr. 2 g) nicht entspricht), wird nichts geprüft; ein
   Nachbar unter diesem Feld ist kein Nachbar, sondern entfällt nach (4) erster Punkt.
2. **Abweichung (Träger: [slice-452](../open/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md)):**
   Der Ansatz eines Schritts
   (`path[i].relation`) liest im Code den ganzen Schritt, also `direction`, `repeat` und jedes unbekannte Feld
   desselben Schritts (`ModelRelations.path`, `step.checked`); (4) nennt für ihn den Typ am Beginn des Wegs und die
   Schritte davor. Lesart A: nur der Typ am Beginn und die Schritte davor (der Code liest zu viel). Lesart B: auch
   `direction` des eigenen Schritts, weil der Ansatz an ihr hängt, ohne `repeat` und unbekannte Felder. Der Architect
   entscheidet; dieser Slice nicht. Kein Fall für ein Nachbarfeld im selben Schritt; die Schritte dahinter sind
   Nachbarn. Geprüft sind die offenen Slices, die `blf-policy` oder das Modell berühren (slice-364 bis slice-378,
   slice-415, slice-422) und die Architect-Slices 434 bis 451: keiner trägt `SPEC-387` Nr. 9 b) (4), und slice-448
   (API, Persistenz, Archiv) ist es nicht. Der Slice führt `SPEC-387` Nr. 9 b) unter „Berührte Spec-Stellen“.
3. In den gelesenen Einträgen (`objects`, `identities`) sind die Felder Nachbarn, die der Verweis nicht liest
   (`attributes`, `undetermined`, ein unbekanntes Feld bzw. `kind`, `active`, `attributes`); `typeId`, `objectId` und
   `identityId` sind gelesen. Ein Eintrag der gelesenen Liste ohne Wert dort nimmt die Zelle als Ursache.

**Stand 6: zwei Nachbarn zugleich.** Eine Prüfung, die am Wert eines Nachbarn hängt, dessen Feld keine Zelle liest
(`permission` an `effect`, `principalType` an `issuer`), fällt nur auf, wenn beide Felder zugleich einen Verstoß tragen.
Dafür legt `assertReadings` zu jedem Paar von Nachbarn derselben Zelle den Stand „mit Wert, liest, und frei“ mit beiden
an; erwartet ist die geordnete Vereinigung. Ausgenommen sind Paare, deren Pfad ineinander liegt, und `typeId` der
Ressource mit `proposed`: (4) nennt in der Anfrage `proposed`, `attributeId` und `relationTypeId` als Leser von
`typeId`. `proposedRelations` und `objectId` sind keine Ausnahme, weil (4) sie dort nicht nennt und die Paare mit dem
Code übereinstimmen.

Als Nachbar gilt auch ein Eintrag einer Liste des Eintrags mit eigenem Verstoß (`actions`, `path`, `systemRoles`,
`permissions`, `owners`, `assignedTo`, `undetermined`, `call.permissions`): ein Wert der falschen Art am Eintrag `[0]`.
Ausgenommen sind Listen, die an dieser Stelle nur bei einem Wert eines anderen Felds stehen dürfen (`attributes` und
`relationTypes` einer Regel, `proposedRelations` der Ressource: ein Verstoß am Eintrag liegt dort an der Liste).

**Mutationsliste** (Wegwerfbaum `open-iam-s433-mut`, ein Klon des committeten Stands; je Probe `:blf-policy:test` über
`ModelRuleReadingTest` und `ModelCaseReadingTest`, die Probe danach verworfen). Rot heißt: mindestens ein Fall der
Klassen rot.

| Probe | Änderung am Leser | Ergebnis | roter Fall |
|---|---|---|---|
| N4 | `identityId` eines Principals nur mit Wert von `issuer` geprüft | rot | `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage` |
| N6 | `call` nur mit Wert von `caseId` | rot | `call liest kein anderes Feld des Pruefalls` |
| M4 | `assignedTo` einer Rolle nur mit Wert von `permissions` | rot | `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage` (Nachbar `permissions`) |
| Rb | `path` einer Regel nur mit Wert von `effect` | rot | `Weg und Quelle der Regel lesen resource` u. a. |
| Ra | `permission` einer Regel nur mit Wert von `effect` | rot (nur mit Stand 6; mit dem fünften Stand allein grün) | sechs Fälle, u. a. `Weg und Quelle der Regel lesen resource` |
| Ca | `objectId` eines Objekts nur mit Wert von `typeId` | rot | `Werte eines Objekts lesen typeId und attributes` u. a. |
| Cc | dasselbe in anderer Schreibweise | rot | wie Ca |
| Cb | `systemRoles` je Eintrag nur mit Wert von `principalType` (Filter hinter der Listenprüfung) | grün mit Stand 6 allein: der Nachbar `systemRoles` war ein Wert falscher Art, der Eintragsverstoß fehlte als Nachbar | kein Fall |
| CbF1 | unbekannte Systemrolle eines Eintrags von `systemRoles` nur mit Wert von `principalType` | rot, nachdem die Einträge der Listen Nachbarn sind | `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage` |
| Cb3 | Eintrag von `call.permissions` nur mit Wert von `time` | rot | `call liest kein anderes Feld des Pruefalls` |
| Cb4 | Eintrag von `permissions` einer Rolle nur mit Wert von `roleId` | rot | `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage` |
| Cb5 | Eintrag von `assignedTo` nur mit Wert von `permissions` | rot | `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage` |
| Cb2 | `principalType` nur mit Wert von `issuer` | rot (nur mit Stand 6) | `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage` |

Offen bleibt, was keine Zelle, kein Paar und kein Listeneintrag zeigt: eine Prüfung, die an drei Feldern zugleich hängt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-411 liegt in `done/`, und kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Zellen mit Nachbarfeld in §3 sind mehr, als ein Lauf mit Mutationen belegt;
  dann trennt der Planner Regeln und Prüffall.
- `in-progress` → `open` (blockiert): Ein Fall zeigt eine Abhängigkeit, die (4) nicht nennt und deren Lesart der
  Architect über (4) hinaus festlegen muss.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der fünfte Stand kann Verstöße zeigen, die der Code verschweigt (die Klasse von N-1 in slice-411); dann ändert der
  Slice
  `ModelPackageReader` oder `ModelCaseReader`, und §3 nennt jede solche Änderung vor dem Code.
- Die Zahl der Fälle wächst mit jedem Eintrag und jedem gelesenen Feld; die Komplexitätsschwelle von `solid-check` kann
  Helfer in `ModelReadings` verlangen.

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

- **Stand der Closure:** Kopf von Implementer und Nacharbeit `848318617`; `main` steht auf `15931fc72` und ist der
  Merge-Base des Zweigs. Review F-1 bis F-6 und Verifikation (erfüllt mit Auflagen A-1 bis A-3, vom Implementer
  erledigt) sind unten mit Ausgang geführt; die Closure ändert keine Testquelle und kein `src/main`.
- **Gegenstand und Ergebnis:** `assertReadings` führt zu den vier Ständen aus slice-411 den fünften („mit Wert, liest,
  und frei“, je Nachbar) und einen sechsten (je Paar von Nachbarn). `ModelNeighbors` führt die Nachbarfelder je Eintrag;
  Einträge der Listen (`actions`, `path`, `systemRoles`, `permissions`, `owners`, `assignedTo`, `undetermined`,
  `call.permissions`) zählen als Nachbar. 35 `reading`-Aufrufe in `ModelRuleReadingTest` und 33 in
  `ModelCaseReadingTest` tragen `Near.`-Nachbarn; der Fall `call liest kein anderes Feld des Pruefalls` belegt N6.
  Der Diff trägt vier Testdateien in `blf-policy`, die Matrix (`SPEC-387` 45 auf 46), Stempel und Pläne; kein
  `src/main`, keine Spezifikation, kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, also kein E2E. Kein Fall zeigte (4)
  durch den Code verletzt: Der Code liefert nach der Lesung den Bericht, den (4) verlangt; es fehlte der Fall.
- **Mutationsproben** (Wegwerfkopie, Verifikation, `:blf-policy:test` über beide Klassen): N4, N6, M4, Ra, Rb, Ca, Cb2,
  Cb3 und CbF1 rot, jeweils mit dem Fall aus der Tabelle in §3. Der Reviewer fuhr N6, Ra, Cb und die Ausnahmemenge nach;
  Cb überlebte dort und ist mit den Listeneinträgen als Nachbar (CbF1, Cb3 bis Cb5) rot.
- **Zahlen:** `make umzugsbilanz`: Fälle 2309 gegen 2310, bilanzpflichtig 0, keine Befunde. `make spec-abdeckung`:
  1244 Fälle mit Kennung, 0 Befunde, `docs/developer/spec-abdeckung.md` byte-gleich zur committeten.
- **Review:** [Review](../../../reviews/2026-12-14-slice-433-review.md), 0 HIGH, 2 MEDIUM, 2 LOW, 2 INFO,
  merge-blockierend durch F-1 und F-2, alle geschlossen. F-1 (MEDIUM, Probe Cb als „gleichwertig“ geführt, war es
  nicht): Listeneinträge
  als Nachbarn, Proben CbF1 und Cb3 bis Cb5 rot. F-2 (MEDIUM, Abweichung ohne Träger-Zeile): Der Plan nennt ehrlich
  „kein Träger“, die Closure legt den Slice an (unten). F-3 (LOW, `readByResource` weiter als die Spec): nur `proposed`.
  F-4 (LOW, Stand-Zählung im KDoc), F-5 (INFO, Zahl bei Ra: sechs statt acht Fälle) und F-6 (INFO, doppelter Satz im
  Plan) im Slice geschlossen.
- **Finding-Klassen des Reviews:** Mutationsprobe als gleichwertig geführt, obwohl überlebend · Abweichung ohne
  Träger-Zeile · Ausnahme weiter als die Spec · Stand-Zählung im KDoc stimmt nicht mit der Schleife.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-433-verifikation.md), Verdikt erfüllt mit Auflagen.
  Alle neun Farben der Mutationsliste unabhängig bestätigt. A-1 (verwaister KDoc-Einzeiler in `ModelNeighbors.kt`),
  A-2 (Sperre „kein Nachbarfeld“ in `assertReadings` nie wahr) und A-3 (Satztabelle ein Absatz) sind vom Implementer
  erledigt (`c44eca31f`, Stempel `848318617`). V-1 (Stempel `integration-open-iam-connector-keycloak-jdk21` von
  `make stempel-check` genannt) ist Vorbestand auf `main`, gleiche Ausgabe dort; der Diff berührt weder Connector noch
  Stempel der Einheit. Diese Closure schreibt ihn nicht und fährt keinen Integrationstest; die Behandlung liegt bei der
  Zusammenführung auf `main`.
- **Abweichung und Folge-Slice:** Der Ansatz eines Schritts (`path[i].relation`) liest im Code den ganzen eigenen
  Schritt (`direction`, `repeat`, unbekannte Felder); `SPEC-387` Nr. 9 b) (4) nennt den Typ am Wegbeginn und die
  Schritte davor. Kein offener Architect-Slice (440, 442, 443, 444, 446, 448, 450) trägt die Stelle; die Closure legt
  [slice-452](../open/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md) an (Lesarten A und B als Frage an
  den Architect, keine entschieden) und führt ihn in `wave-004-kern` §4. Ausnahme 2 in §3 nennt ihn als Träger.
- **Risiken aus §6, Ausgang:** (1) Der fünfte Stand zeigt Verstöße, die der Code verschweigt:
  entfallen, kein Fall zeigte (4) im Code verletzt, `src/main` blieb unberührt; die Lücke, die sich zeigte (Cb), lag
  im Fall, nicht im Code. Die
  Abweichung zum Ansatz eines Schritts ist eine Lesart-Frage und steht bei slice-452. (2) Die Komplexitätsschwelle von
  `solid-check` verlangt Helfer: entfallen, die Helfer in `ModelNeighbors` genügten, `make solid-check` ist grün.
- **Was hat funktioniert:** Die Mutationsliste in §3 mit erwarteter Farbe vor dem Lauf; der Verifier fuhr alle neun
  Proben unabhängig und fand dieselben Farben. Der Stand 6 (je Paar von Nachbarn) trug Ra und Cb2, die der fünfte Stand
  allein nicht fängt.
- **Was ging anders als geplant:** (a) Die Probe Cb stand im Plan als „grün, gleichwertig“ und überlebte zu Recht nicht
  als Gleichwertigkeit: Ein Nachbar „Wert falscher Art“ ersetzt den Verstoß am Eintrag einer Liste nicht; erst der
  Reviewer fuhr sie nach. (b) Der Träger der Abweichung zum Ansatz eines Schritts wurde erst im Review gesucht; der Plan
  nannte slice-448, der die Zeile nicht führt. (c) Die Zahl bei Ra (acht statt sechs Fälle) stammte aus einer anderen
  Fassung der Änderung.
- **Doku-Update:** keiner. Der Diff ändert Testquellen, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
  Validator: n/a (interne Wartung der Testfälle).
- **Folge-Slices dieser Closure:** [slice-452](../open/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md)
  (Architect, `open/`).
- **Steering-Loop-Eintrag (Lerneintrag):** Benannte Spec-Lücke: Der Ansatz eines Schritts nach `SPEC-387` Nr. 9 b) (4)
  liest im Code mehr als der Satz nennt; Träger slice-452. Keine neue Regel: Die Beobachtung „überlebende Mutation als
  gleichwertig geführt“ ist die Klasse von `BEO-ALL/tragende-stelle-ohne-fall` (Evidence `slice-433.md`); die Prosa-Form
  ist dort ausgeschöpft, ein weiterer Satz wäre dieselbe Forderung noch einmal. Benannt, ohne Träger außer dem Plan: Ein
  Nachbar „Wert der falschen Art“ stellt den Verstoß an einem Eintrag einer Liste nicht nach; der Zustandsraum der
  Nachbarn führt die Einträge der Listen gesondert (§3, Stand 5). Kein Datum als Trigger; die Wellen-Closure liest den
  Eintrag.
- **Beobachtungs-Register:** Evidence `slice-433.md` in `BEO-ALL/tragende-stelle-ohne-fall` und
  `BEO-ALL/spec-luecke-ohne-traeger`. Keine neue Beobachtung.
- **Die drei Paarungen (Anker · Folge-Slice · Register):** Anker: Review und Verifikation oben (Pfade
  `docs/reviews/2026-12-14-slice-433-review.md` und `docs/reviews/2026-12-14-slice-433-verifikation.md`); Folge-Slice:
  slice-452; Register: die zwei Evidence-Dateien. Die Prüfung gehört der Wellen-Closure; der Punkt der DoD bleibt offen.
- **Belege:** `make gates` Exit 0 am Kopf der Closure (unten im Bericht des Planners); Läufe der Verifikation:
  `make stempel-check`, `make umzugsbilanz`, `bash tools/repo/spec-abdeckung.sh`, Mutationsproben (oben),
  `make docs-check-host` Exit 0.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert) — Matrix aller Stände vor dem ersten Fall, jetzt mit
dem Stand „mit Wert, liest, und frei“; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jede lesende Prüfung einzeln
mutieren.

Alle berührten Sub-Areas GF.
