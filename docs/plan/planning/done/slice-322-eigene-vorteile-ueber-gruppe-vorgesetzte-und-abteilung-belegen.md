# Slice slice-322: Eigene Vorteile über Gruppe, Vorgesetzte und Abteilung belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 2, 3 und 4 · SPEC-348 Nr. 5

**Verantwortlich:** Claude (Zweig `slice-322`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Am produktiven Objektbefehl und an `createRelation`, `deleteRelation` und `delete` hält PostgreSQL das
Kriterium [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ in den
Teilen, die [Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
[Slice 321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md) ohne Fall lassen:
Gruppenmitgliedschaft, Vorgesetztenverhältnis, Abteilungsattribut, die Änderung über einen zweiten Principal und
zugunsten einer verantworteten Dienstidentität; dazu gelingt dieselbe Änderung für eine andere Person.

Slice 291 hält das Kriterium für die Relation eines Wegs am Objektbefehl; sein zulässiger Fall nutzt ein Modell ohne
Recht, nicht eine andere Person (Verifikation V-8). Slice 321 bindet die Relationsbefehle und das Löschen an dieselbe
Prüfung und hält das Kriterium dort für die Relation eines Wegs; dieser Slice belegt die übrigen Quellen an allen vier
Befehlen. Das Abteilungsattribut ändert allein der Objektbefehl; an den Relationsbefehlen und am Löschen wirken die
Relationsquellen Gruppe und Vorgesetzte sowie Relationen zu einem zweiten Principal und zu einer Dienstidentität. Das
Objekt, das diese Relationen im Modell des Durchstichs trägt, ist nicht teilnehmerpflichtig; `delete` erreicht an ihm
die Rechteprüfung (§6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Relation eines Wegs und Anlegen zu eigenen Gunsten — Slice 291 hält beide am Objektbefehl, Slice 321 die Relation
  eines Wegs an `createRelation`, `deleteRelation` und `delete`.
- Bindung der Relationsbefehle und des Löschens an die Rechteprüfung — Slice 321 baut sie; dieser Slice ändert den
  Objektpfad nur nach §3.
- Löschen teilnehmerpflichtiger Typen — `delete` weist sie bei aktivem Modell mit `POLICY_UNAVAILABLE` ab; Träger ist
  die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) mit Trigger.
- Gruppen- und Organisationsbefehle der IAM-Module — `wave-005-iam`, dieselbe Roadmap-Zeile mit Trigger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Das Modell des Durchstichs leitet Rechte aus Gruppenmitgliedschaft, Vorgesetztenverhältnis und Abteilungsattribut
      ab. Je Quelle werden der Gewinn eines Rechts und der Wegfall eines Verbots des Handelnden ohne
      Zustandsänderung abgewiesen und auditiert: am Objektbefehl für alle drei Quellen, für Gruppe und Vorgesetzte
      zusätzlich der Gewinn an `createRelation` und der Wegfall an `deleteRelation` und an `delete` des Objekts, das
      die Relation trägt.
- [x] Dieselbe Änderung für eine andere Person gelingt je Quelle und Befehl aus Punkt 1 unter demselben Modell mit
      Objekt bzw. Relation, Outbox und Audit `EXECUTED`, bei Objektbefehl und Relationsbefehlen mit Aufträgen. Der Fall
      wird rot, wenn die Prüfung jede rechtewirksame Änderung abweist.
- [x] Eine Änderung über einen zweiten Principal derselben Person und eine zugunsten einer vom Handelnden
      verantworteten Dienstidentität werden ohne Zustandsänderung abgewiesen und auditiert: der Gewinn eines Rechts am
      Objektbefehl und an `createRelation`, der Wegfall eines Verbots an `deleteRelation` und an `delete` des
      Objekts, das die Relation trägt.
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
| `MutationRightsModel` | update | Je Quelle eine Regel als Erlaubnis oder als Verbot; Schreib- und Relationsregeln der neuen Prüftypen; Regelpaket mit berechneten Attributen über die geänderten Relationen und `x_department` |
| `MutationRightsFixture` | update | Prüftypen Gruppe und Unterstellung; Identitäten des Aufbaus; zweite Principals; Befehle und Bestand über Typ und Sicherheitskontext |
| `MutationRightsSourcesPostgresTest` | neu | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ |
| `MutationRightsPostgresTest` | update | `Holdings.objects` statt `probes` (Bestand über Typ und Kennung) |
| `harness/sensors/durchstich.md` | update | Absatz zur Probe rechtewirksamer Befehle nennt die neuen Fälle |

Code im Objektpfad ändert der Slice nur, wenn ein Fall eine Lücke zeigt; dann nennt §3 sie vor dem Diff.

Gelesen wurden: SPEC-384 Nr. 1 und 2, SPEC-385 Nr. 5, SPEC-386 Nr. 1 bis 5, SPEC-346 Nr. 1 a), SPEC-348 Nr. 5, Nr. 7 a)
und Nr. 9, [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 1 bis 3, §3 und §7 von
[Slice 321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md).

**Abgleich vor dem Code** (Stand `be01da063`). Objektbefehl, `createRelation`, `deleteRelation` und `delete` laufen
bei gebundener Prüfung über `plannedMutation`, Sperrwahl und `RightsChangeGuard.check` (Slice 321). `P` bestimmt
`RecordPrincipalIdentity.identitiesOfActors` aus den Personen nach SPEC-348 Nr. 5: Die Person einer Dienstidentität ist
das Ziel von `identity_responsible` (`RecordIdentityDirectory.personIds`), zur Person gehören die Dienstidentitäten mit
dieser Relation (`members`). Eine Identität trägt mehrere Principals (SPEC-346 Nr. 1 a)). `identity_manager` und
`identity_unit` sind verwaltet; Objekt- und Relationsports weisen ihre Änderung ab (SPEC-348 Nr. 9). Der Durchstich
modelliert das Vorgesetztenverhältnis darum über Prüfrelationen; das Abteilungsattribut ist `x_department` der
Identität (Erweiterung der Referenzanwendung), gelesen als `subject.x_department` (SPEC-386 Nr. 4 b)).

**Aufbau.**

1. Neue Prüftypen im Durchstich: Gruppe `rights_group` mit `rights_group_owns` auf ein Objekt des Prüftyps und
   `rights_group_member` auf eine Identität; Unterstellung `rights_report` mit `rights_report_employee` und
   `rights_report_manager` auf je eine Identität. Beide mit `name` und berechnetem `summary`.
2. Je Quelle ein Modell mit genau einer Regel `source`, als Erlaubnis oder als Verbot, sonst ohne Wege und Bedingungen
   über Identitäten (§6, erstes Risiko):
   - Gruppe: `object.read` am Prüftyp, `permission`, Weg `rights_group_owns` rückwärts, `rights_group_member` vorwärts
     (Mitglieder einer Gruppe, die Eigentümerin des Objekts ist).
   - Vorgesetzte: `object.update` an `identity`, `permission`, Weg `rights_report_employee` rückwärts,
     `rights_report_manager` vorwärts (Vorgesetzte einer Identität).
   - Abteilung: `object.read` am Prüftyp, `permission`, Bedingung `subject.x_department` gleich `review` (Erlaubnis)
     bzw. `gesperrt` (Verbot).
   Dazu Schreib-, Lösch- und Relationsregeln ohne `permission` an Gruppe und Unterstellung (Ziel `ANY`) und bei der
   Abteilung `object.update` und `attribute.write` an `identity`.
3. Ein zweites Regelpaket bestimmt `summary` der Gruppe aus `x_given_name` über `rights_group_member`, `summary` der
   Unterstellung über `rights_report_manager` und `x_display_name` der Identität aus `x_department`; so belegen die
   zulässigen Änderungen an Objektbefehl und Relationsbefehlen einen Auftrag.
4. Der Aufbau legt neben dem Handelnden `A` die andere Person `O`, die unterstellte Identität `E` und die
   Dienstidentität `S` an (Art `SERVICE`, `identity_responsible` auf `A`); alle mit `x_department` `gesperrt`. `A`, `O`
   und `S` tragen die Berechtigung der Regel, sodass die Änderung für `O` `O` ein Recht gibt bzw. ein Verbot nimmt.
   Principals: `operator` und `operator-zweit` auf `A`, `operator-dienst` auf `S`. Der Aufbau gilt für jede Fixture,
   auch die Fälle aus `MutationRightsPostgresTest`: Dort trägt die zweite Identität dieselbe Berechtigung, sodass ihre
   zulässigen Fälle eine Änderung zugunsten einer berechtigten anderen Person belegen.

**Fälle je Liefer-Punkt** (`MutationRightsSourcesPostgresTest`, `make durchstich`; die Erwartung folgt SPEC-386 Nr. 4
und Nr. 5, nicht der Ausgabe):

| Liefer-Punkt | Fall | Rot unter |
|---|---|---|
| 1 | Gruppe: Objektbefehl fügt `A` als Mitglied hinzu bzw. entfernt es (Erlaubnis bzw. Verbot), `createRelation` der Mitgliedschaft (Erlaubnis), `deleteRelation` der Mitgliedschaft und `delete` der Gruppe (Verbot); je `OWN_ADVANTAGE_REJECTED`, Bestand, Zähler, Aufträge, Outbox und Aufzeichnung unverändert, Audit `REJECTED` | Prüfung des zweiten Wegschritts entfällt; Verbot wird nicht verglichen |
| 1 | Vorgesetzte: dieselben fünf Fälle mit `A` als Vorgesetzter von `E` | wie oben |
| 1 | Abteilung: Objektbefehl ändert `x_department` von `A` auf `review` (Erlaubnis) bzw. `frei` (Verbot) | geänderte `subject.*` am Handelnden zählen nicht (Nr. 4 b)) |
| 2 | Dieselben zwölf Änderungen mit `O` statt `A` gelingen: Bestand geändert, Zähler erhöht, Outbox, Aufzeichnung, Audit `EXECUTED`, an Objektbefehl und Relationsbefehlen neue Aufträge | Prüfung weist jede rechtewirksame Änderung ab; `P` umfasst jede Identität |
| 3 | Gruppe und Vorgesetzte über `operator-dienst` (Principal der Dienstidentität derselben Person) zugunsten von `A`: Objektbefehl und `createRelation` (Erlaubnis), `deleteRelation` und `delete` (Verbot); Abteilung: Objektbefehl mit Erlaubnis und mit Verbot; je abgewiesen wie in Punkt 1 | Person einer Dienstidentität ohne `identity_responsible` |
| 3 | dieselben zehn über `operator-zweit` (zweiter Principal derselben Identität) zugunsten von `A` | Zuordnung des zweiten Principals fehlt (P2) |
| 3 | dieselben zehn über `operator` zugunsten von `S`; an der Abteilung ändert sich `subject.x_department` der Dienstidentität (Nr. 4 b) mit `i` gleich `S`) | Dienstidentität fehlt unter den Identitäten der Person; geänderte `subject.*` zählen nicht (Abteilung) |

Je Fall eine eigene Mandanten-Fixture; die abgewiesenen Löschfälle verlangen `OWN_ADVANTAGE_REJECTED`, nicht irgendeine
Abweisung (§6, zweites Risiko).

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- Vorgesetzte über `identity_manager` und Zugehörigkeit über `identity_unit`: ändern allein die Organisationsbefehle
  (SPEC-348 Nr. 9); Träger ist die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) mit Trigger (§1).
- Sollzustand (Konto oder Zuordnung, SPEC-404) als Vorteil: nicht Teil des Kriteriums „Negative (eigene Vorteile)“,
  das Recht und Verbot nennt; der Durchstich führt kein Ziel.

**Gegen die Kriterien im Bezug.** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative
(eigene Vorteile)“: Gewinn eines Rechts und Wegfall eines Verbots je Quelle (Punkt 1), für die eigene Identität und eine
verantwortete Dienstidentität, auch über einen zweiten Principal (Punkt 3), dieselbe Änderung für eine andere Person
(Punkt 2). Das Anlegen eines neuen Objekts mit ihm als Eigentümer, das ihm an Bestehendem kein Recht gibt, hält Slice
291 (§1). „Negative (Anlegen zu eigenen Gunsten)“ bleibt bei Slice 291 und `wave-005-iam` (§1).

**Mutationen** (Wegwerfkopie auf `a5004d883`, `make durchstich` mit Filter auf `MutationRightsSourcesPostgresTest`,
36 Fälle; M0 ohne Mutation: 0 rot). Je Bedingung der tragenden Stellen, die die Fälle halten sollen:

| # | Stelle | Mutation | Ergebnis | rot durch |
|---|---|---|---|---|
| M1 | `MutationModelComparison.compareRule` | Vergleich ohne Objekt nur bei `was != will` oder neu angelegter Identität, nicht bei geändertem `i` (Nr. 4 b)) | rot (2) | beide Abteilungsfälle des Handelnden |
| M2 | `advantage`, Verbot | Verbot zählt nie als Vorteil | rot (13) | jeder Wegfall eines Verbots aus Punkt 1 und 3 |
| M3 | `advantage`, Erlaubnis | Erlaubnis zählt nie als Vorteil | rot (11) | jeder Gewinn eines Rechts aus Punkt 1 und 3 |
| M4 | `changedPathRoots` | allein der erste Schritt eines Wegs wird verglichen | rot (17) | Objektbefehl und Relationsbefehle an Gruppe und Unterstellung, Punkt 1 und 3 |
| M5 | `changedPathRoots` | kein Rückweg über die vorangehenden Schritte | rot (17) | wie M4 |
| M6 | `RecordIdentityDirectory.personIds` | Person einer Dienstidentität ist sie selbst | rot (8) | alle Fälle über den Principal der Dienstidentität und zugunsten der Dienstidentität |
| M7 | `RecordIdentityDirectory.members` | Dienstidentitäten fehlen unter den Identitäten der Person | rot (4) | die Fälle zugunsten der Dienstidentität |
| M8 | `ModelRightsChangeGuard.compare` | jede Änderung mit Objekt oder Relation im Delta wird abgewiesen | rot (12) | jeder Fall der anderen Person (Punkt 2) |
| P1 | `ModelRightsChangeGuard.subjects` | jede Identität mit Zuweisung, die das Delta als Relationsziel oder geändertes Objekt nennt, zählt zu `P` | rot (12, Lauf des Code-Reviews auf `3b0f25478`) | genau die Fälle der anderen Person (Punkt 2): `P` umfasst nicht jede Identität |

Nach dem Code-Review kamen 18 Fälle dazu (Liefer-Punkt 3 an Vorgesetzten und Abteilung). Wegwerfkopie auf `e938e374b`,
derselbe Filter, 54 Fälle; M0 ohne Mutation: 0 rot:

| # | Stelle | Mutation | Ergebnis | rot durch |
|---|---|---|---|---|
| M1 | wie oben | wie oben | rot (8) | jeder abgewiesene Abteilungsfall, auch mit `i` gleich `S` und über beide zweiten Principals |
| M6 | wie oben | wie oben | rot (20) | alle Fälle über `operator-dienst` und zugunsten von `S`, an allen drei Quellen |
| M7 | wie oben | wie oben | rot (10) | alle Fälle zugunsten von `S`, an allen drei Quellen |
| P2 | `MutationRightsFixture.seed` | ohne die Zuordnung von `operator-zweit` | rot (10) | alle Fälle über `operator-zweit`: ohne Identität hat der Principal keine Person, und die Änderung gelingt |

Die Löschfälle bleiben unter M4 und M5 grün: Das Löschen entfernt mit dem Träger auch die Relation des ersten Schritts
(`rights_group_owns`, `rights_report_employee`), deren Vergleich unverändert ist; die übrigen Fälle derselben Quelle
zeigen M4 und M5 rot. Unter M7 bleiben die Fälle über den Principal der Dienstidentität grün: Dessen Person ist `A`,
und `A` ist ohne die Dienstidentität in `P`. Die Fälle über `operator-zweit` färbt keine Mutation der Prüfung allein:
Der zweite Principal führt zur Identität `A` wie `operator`; rot werden sie, wenn seine Zuordnung fehlt (P2). Sie
belegen die Zuordnung mehrerer Principals zu einer Identität (SPEC-346 Nr. 1 a)) am Befehl.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 291 und Slice 321 liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Fall zeigt eine Lücke im Objektpfad, deren Behebung
  über die Fälle hinausgeht; dann trägt ein eigener Slice den Code.
- `in-progress` → `open` (blockiert): Die Principal-Sicht liefert keine zweite Zuordnung zu derselben Person im
  Mandanten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte sind belegt, `make gates` und `make durchstich` sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall mit mehreren Quellen im selben Modell ist grün, weil eine andere Quelle das Recht schon gibt; jeder Fall
  braucht ein Modell, in dem allein seine Quelle wirkt. — **Ausgang:** entfallen: Je Fall aktiviert `activateSource`
  ein Modell mit genau einer Regel mit Berechtigung; die Mutation W1 der Verifikation färbt jeden abgewiesenen Fall.
- Ein Löschfall ist grün, weil der Typ des Objekts teilnehmerpflichtig ist und `delete` ihn vor der Rechteprüfung mit
  `POLICY_UNAVAILABLE` abweist; der Fall verlangt die Abweisung der Rechteprüfung, nicht irgendeine. — **Ausgang:**
  entfallen: `assertRejected` verlangt `OWN_ADVANTAGE_REJECTED`, und Gruppe und Unterstellung sind nicht
  teilnehmerpflichtig.
- Ohne Fall bleibt die Dienstidentität, deren Verantwortung nicht wirksam ist; ihre Person ist trotzdem das Ziel von
  `identity_responsible` (SPEC-348 Nr. 5). Ein Fall braucht einen Lebenszyklus-Übergang der verantwortlichen Identität
  und ein Recht, das die Dienstidentität ohne wirksame Verantwortung gewinnen kann. Die Zuweisungsschranke verlangt
  für ihre Zuweisungen eine wirksame Verantwortung (`DirectoryAssignee.responsibleEffective`); der Fall braucht also
  eine Regel ohne Berechtigung, und die liegt außerhalb des Aufbaus dieses Slice. Träger: die Closure legt einen Slice
  in `open/` an (Code-Review F-1). — **Ausgang:** weiter offen, Träger
  [slice-370](../in-progress/slice-370-person-einer-dienstidentitaet-ohne-wirksame-verantwortung-belegen.md).
- Ohne Fall bleibt eine zweite Identität der Art `PERSON` desselben Menschen. Das Framework erkennt sie nicht als
  dieselbe Person; [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) nimmt das unter Konsequenzen hin, mit
  Erneut-prüfen-Bedingung „eine Person über zwei Principals, die das Framework nicht als dieselbe erkennt, sich ein
  Recht verschafft“. Ein Fall hielte das Ist einer hingenommenen Schwäche fest, keine Zusage. Träger: die Closure legt
  einen Slice in `open/` an, der die Bedingung der ADR beobachtbar macht (Code-Review F-1). — **Ausgang:** entfallen
  als Slice-Risiko — Bedrohung, akzeptiert in [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md); kein Slice
  (§7).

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

- **Was hat funktioniert:** Der Abgleich vor dem Code traf: Objektbefehl, Relationsbefehle und Löschen laufen über
  dieselbe Prüfung aus slice-291 und slice-321, und kein Fall zeigte eine Lücke im Objektpfad; der Slice ändert keinen
  Hauptcode. Je Quelle ein Modell mit genau einer Regel mit Berechtigung hielt die Fälle unabhängig. Die Mutationen des
  Implementers (M1 bis M8, P1, P2 in §3) und die eigenen der Verifikation (W1 bis W3) färben je genau die erwartete
  Menge.
- **Was ging anders als geplant:** Liefer-Punkt 3 lag zunächst allein an der Gruppe; Vorgesetzte und Abteilung, die
  nicht wirksame Verantwortung und die zweite `PERSON` standen weder in Fällen noch im Plan (F-1). Die 18 Fälle an
  Vorgesetzten und Abteilung kamen in `e938e374b` dazu, die beiden übrigen Punkte in §6. Eintrag 4 führte dort eine
  Bedrohung, die [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) schon hinnimmt, als Slice-Risiko (V-3).
  Die nachgezogene Sensor-Beschreibung sagte mehr als die Fälle (V-2).
- **Doku-Update:** Kein öffentlicher Vertrag berührt. `harness/sensors/durchstich.md` beschreibt die Fälle; diese
  Closure zieht den Absatz auf sie: Am Objektbefehl nennt er über die zweiten Principals und zugunsten der
  Dienstidentität allein den Gewinn eines Rechts, und der Umbruch ist zusammengezogen (Auflage A-3).
- **Review:** [Code](../../../reviews/2026-12-11-slice-322-code.md) auf `3b0f25478` (INFO 3), Merge-blockierend: nein.
  Finding-Klassen: Lesart eines Kriteriums nur an einer Quelle belegt · Rot-Bedingung eines Falls nicht benannt ·
  Beleg-Commit nur auf dem Zweig.
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-322-verifikation.md) auf `8056821e4` (MEDIUM 1,
  LOW 1, INFO 4); DoD erfüllt, Merge-blockierend: nein; Auflagen A-1 bis A-6. Die 18 Fälle aus `e938e374b` hat kein
  Reviewer gesehen; ihre Durchsicht ist dieser Bericht, Abschnitt „Fälle aus `e938e374b` mit Review-Blick“, mit W1 bis
  W3 (Auflage A-5). Finding-Klassen: Bedrohung als Slice-Risiko geführt · Beschreibung sagt mehr als die Fälle ·
  Lesart nur in Teilen belegt.
- **Belege mit Commit:** Auf `8056821e4` liefen `make gates` (Exit 0) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) `make durchstich` (Exit 0,
  432 Fälle, 715 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 65 s) und `make durchstich-ganzer-weg` (Exit 0,
  1 Fall, 56 s), je ohne Fehlschlag (Verifikation, Eigene Läufe). Die drei Durchstiche dauern zusammen 836 s, unter den
  20 Minuten aus Trigger T3 von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md). Die
  Mutationsbelege in §3 (`a5004d883`, `e938e374b`) und die Läufe auf `8056821e4` liegen auf dem Zweig `slice-322`; er
  wird ohne Rebase nach `main` übernommen, damit lösen alle Beleg-Commits auf `main` auf (Auflage A-4 erfüllt). Die
  Closure-Commits ändern allein Dokumente unter `docs/`, `harness/sensors/durchstich.md` und, was `make gates`
  schreibt, `stempel/`.
- **Notizen mit Ausgang:**
  - F-1: behoben für Vorgesetzte und Abteilung (18 Fälle in `e938e374b`); die nicht wirksame Verantwortung ist weiter
    offen mit Träger
    [slice-370](../in-progress/slice-370-person-einer-dienstidentitaet-ohne-wirksame-verantwortung-belegen.md), die
    zweite
    `PERSON` entfällt als Slice-Risiko (V-3).
  - F-2: behoben; §3 nennt die Rot-Bedingung als P2, die Verifikation bestätigt sie (W3).
  - F-3: erfüllt durch die Übernahme ohne Rebase (Auflage A-4).
  - V-1: Hinweis; ohne Fall bleibt die Dienstidentität als Begünstigte über einen zweiten Principal, durch
    Zusammensetzung gedeckt (`P` entsteht je Person, W3 färbt Principal-Auflösung und Mitgliedschaft getrennt).
    Register: `BEO-ALL/auslassung-ohne-benennung`.
  - V-2: behoben in dieser Closure (Auflage A-3).
  - V-3: Ausgang „entfallen als Slice-Risiko — Bedrohung, akzeptiert in
    [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)“ (Auflage A-2). Kein Slice: Das Lastenheft sagt keine
    Erkennung zweier `PERSON` desselben Menschen zu. Soll sie zugesagt werden, braucht es einen Change Request am
    Lastenheft.
  - H-1: bleibt; die Fallnamen sind holprig, sagen aber nichts Falsches. Ohne Register-Eintrag.
  - H-2: Hinweis; Träger ist Trigger T3 von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md), Register
    `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.
  - H-3: außerhalb dieses Slice; Register `BEO-ALL/gestellter-lauf-meldet-wie-ein-befund`.
- **Steering-Loop-Eintrag (gezählt, nicht verkörpert):** Eine Bedrohung, die eine angenommene ADR mit Grenze und
  Erneut-prüfen-Bedingung hinnimmt, steht nicht unter §6 als Risiko mit Folge-Slice; der Plan nennt den Ausgang der
  ADR. Auslöser: `BEO-ALL/bedrohung-als-slice-risiko-gefuehrt` (slice-322 — 1×). Die Regel steht im Baseline-Regelwerk
  `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; ein Träger im Repo entsteht erst mit dem dritten Auftreten.
- **Beobachtungs-Register:** `BEO-ALL/auslassung-ohne-benennung`
  ([F-1, V-1](../observations/BEO-ALL/auslassung-ohne-benennung/evidence/slice-322.md); verkörpert) ·
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt`
  ([F-3](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/evidence/slice-322.md); verkörpert) ·
  `BEO-ALL/target-zeile-hinter-dem-inhalt`
  ([V-2](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-322.md); verkörpert) · neu
  `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt`
  ([F-2](../observations/BEO-ALL/rot-bedingung-eines-falls-nicht-benannt/evidence/slice-322.md); 1×) · neu
  `BEO-ALL/bedrohung-als-slice-risiko-gefuehrt`
  ([V-3](../observations/BEO-ALL/bedrohung-als-slice-risiko-gefuehrt/evidence/slice-322.md); 1×) · neu
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`
  ([H-2](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-322.md); 1×) · neu
  `BEO-ALL/gestellter-lauf-meldet-wie-ein-befund`
  ([H-3](../observations/BEO-ALL/gestellter-lauf-meldet-wie-ein-befund/evidence/slice-322.md); 1×). Ohne
  Register-Eintrag: H-1. Lese-Schritt: Mit diesem Slice erreicht keine Beobachtung neu 3×; die drei vorhandenen lagen
  schon über der Schwelle und sind verkörpert. `BEO-ALL/target-zeile-hinter-dem-inhalt` trat an der
  Sensor-Beschreibung von `make durchstich` nach ihrer Schärfung mit slice-321 erneut auf, diesmal mit einer
  Beschreibung, die mehr sagt als die Fälle; das liest die Closure von [wave-004-kern](../wave-004-kern.md).
- **Folge-Slices:**
  [slice-370](../in-progress/slice-370-person-einer-dienstidentitaet-ohne-wirksame-verantwortung-belegen.md) (Person
  einer
  Dienstidentität ohne wirksame Verantwortung, [wave-004-kern](../wave-004-kern.md)).
- **Risiken aus §6:** vier; zwei entfallen, eines weiter offen mit Träger slice-370, eines entfallen als Slice-Risiko
  mit Ausgang in [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md), siehe §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt im Durchstich der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.
