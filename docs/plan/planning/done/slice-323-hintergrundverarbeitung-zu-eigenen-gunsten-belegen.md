# Slice slice-323: Hintergrundverarbeitung zu eigenen Gunsten belegen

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
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 4 f) und Nr. 8 · SPEC-401 Nr. 3 · SPEC-402 · SPEC-309 Nr. 3 h)

**Verantwortlich:** Claude (Zweig `slice-323`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** PostgreSQL hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary
(Hintergrundverarbeitung)“, soweit ein Prozessbefehl heute einen Handler hat: Neuberechnung und ein Prozess, der eine
Rolle zuweist, laufen für eine auslösende Person unter einem Modell ohne Erlaubnis dafür. Zugunsten einer anderen Person
wirken beide, zugunsten der auslösenden wird die Änderung abgewiesen und auditiert, auch über mehrere
Verarbeitungsschritte. Den Prozess, „der eine Beziehung anlegt“, belegt der Slice nicht; das ist eine Abweichung (§6).

[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) bindet den
Objektbefehl und das Rückschreiben, nicht den Weg über Prozess und mehrere Schritte.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zuweisungsschranke und Entzug am Prozessbefehl —
  [Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) bindet sie;
  dieser Slice nutzt sie.
- Urheber über Relationspfade und andere Auslöser als `ObjectChanged.v2` —
  [Slice 061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md).
- Entscheiden auf dem Stand des Ereignisses —
  [Slice 057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
- Prozessbefehl auf eine Beziehung des Objektmodells (`CREATE_RELATION`) — die Objektkomponente bindet für Prozesse
  keinen Relationsbefehl, und eine Zuweisung zählt nach
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 1. nicht als Beziehung. Abweichung mit
  Träger in §6.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein freigegebenes Regelpaket mit berechnetem Attribut und ein Prozess, der eine Rolle zuweist, laufen am
      produktiven Einstieg zugunsten einer anderen Person: Wert und Zuweisung stehen mit Aufträgen, Outbox und Audit.
      Den Prozess, der eine Beziehung des Objektmodells anlegt, belegt der Slice nicht (Abweichung, §6).
- [x] Zugunsten der auslösenden Person werden Rückschreiben und Prozessbefehl abgewiesen und auditiert, ohne Wert und
      Zuweisung, mit mindestens zwei Verarbeitungsschritten zwischen Auslöser und Wirkung; den Prozessbefehl weist die
      Zuweisungsschranke nach SPEC-309 Nr. 3 h) ab.
- [x] Eine Gegenprobe, die die Urheber an einem der Schritte verliert, macht den Fall rot; sie steht mit Ergebnis in §3.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die Closure legt einen Slice in `open/` an, der Relationsbefehle eines Prozesses nach SPEC-401 Nr. 3 b) und ihre
      Prüfung nach SPEC-386 Nr. 4 d) führt; §6 nennt ihn danach.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `MutationRightsModel` | update | Modell der Hintergrundverarbeitung (`background`) und Regelpaket `backgroundRules` mit zwei berechneten Attributen, Entscheidungsregel und Prozess |
| `MutationRightsFixture` | update | `prepareBackground`: Prozessrolle, Principal der anderen Person, zwei Prüfobjekte, Aktivierung; Befehl auf die aktuelle Version, Prozessschritte, Zuweisungen, Relationen und Instanzen; Teilnehmer `reported` für die Meldung an den Sollzustand |
| `MutationRightsBackgroundPostgresTest` | neu | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ |
| `harness/sensors/durchstich.md` | update | Absatz zu `make durchstich` nennt die neuen Fälle; die Zeile in `harness/README.md` §Sensors nennt sie mit „Rechteprüfung“, ihre Zelle steht an der Grenze von 200 Zeichen |

Code im Hauptquelltext ändert der Slice nur, wenn ein Fall eine Lücke zeigt; dann nennt §3 sie vor dem Diff.

Gelesen wurden: SPEC-386 Nr. 2 bis 4 f), g), Nr. 8 b) bis e) und Nr. 9 a), b); SPEC-401 Nr. 1 bis 3; SPEC-402 Nr. 1
bis 3; SPEC-309 Nr. 3 h); [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 1 bis 6; §3 und §7 der
Slices 291, 300, 321 und 322.

**Abgleich vor dem Code** (Stand `e3fd19785`). Ein Prozess führt allein die Befehle aus, deren Handler angebunden sind:
`ASSIGN_ROLE` und `END_ASSIGNMENT` der Zuweisungsschranke
([Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md)). `CREATE_RELATION` aus SPEC-401
Nr. 1 hat keinen Handler. Die Beziehung, die der Prozess anlegt, ist darum die Relation `role_assignment` der
Zuweisung. Den Prozessbefehl zugunsten der auslösenden Person weist die Zuweisungsschranke mit `OWN_ADVANTAGE_REJECTED`
ab (SPEC-309 Nr. 3 h), [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 3). Das Rückschreiben prüft
`RecalculationRunner` über `RecalculationRightCheck` mit dem gebundenen Guard. Der Prozess startet im Commit des
Ereignisses (`OutboxEventWriter` mit `ProcessStarter`), auch des Ereignisses eines Rückschreibens. `EVALUATE_RULE` liest
das auslösende Objekt im gespeicherten Stand (`ProcessStepEvaluation`).

Ein Rückschreiben kann erst zugunsten der auslösenden Person wirken, wenn der Befehl es nicht konnte (SPEC-386 Nr. 4 f),
Nr. 9 a)); sonst weist schon der Befehl ab. Hier erhält die auslösende Person die Berechtigung erst nach ihrem Befehl,
durch eine Zuweisung: „Eine Zuweisung … weist diese Prüfung nicht ab; was über berechnete Werte daraus folgt, prüft
die Berechnung“ (Nr. 4 f)).

**Befund beim ersten Lauf.** Mit dem `DesiredStateRecorder` der Komposition scheitert jede Zuweisung der registrierten
Rolle: Er liest `permissions` als Text, die Rolle führt eine Liste (`ClassCastException`, gescheiterter Versuch, Instanz
bleibt `RUNNING`). Die Fixture bindet darum wie `ProzessRechteFixture` einen Teilnehmer, der die gemeldeten Identitäten
festhält (`reported`). Träger der Lücke:
[slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md) („Der produktive Sollzustands-Recorder
verwendet den typisierten Wert“). Hauptquelltext ändert dieser Slice nicht.

**Aufbau** (`prepareBackground`, je Fall eine Mandanten-Fixture):

1. Modell `background`: Steuerung, Lesen und Ändern von Identitäten ohne Berechtigung, dazu die Regel `team`:
   `object.read` am Prüftyp mit Berechtigung `probe:team`, Weg `rights_probe_identity` vorwärts, Bedingung
   `resource.summary` gleich `berichte`. Keine Regel erlaubt Rückschreiben oder Zuweisung; die Verarbeitung fragt die
   Policy nicht (SPEC-401 Nr. 2).
2. Regelpaket `background`: `x_display_name` der Identität aus `x_department` (Schritt 1), `summary` des Prüftyps aus
   `x_display_name` über `rights_probe_identity` (Schritt 2), Entscheidung `in_team` bei `x_display_name` gleich
   `berichte`, Prozess `team_nach_berechnung` auf `ObjectChanged.v2` `UPDATED` der Identität mit `ASSIGN_ROLE` der
   Rolle `team` (`probe:team`, ohne Genehmigung).
3. Prüfobjekte `X` mit `rights_probe_identity` auf `A` und `Y` auf `O`; Principal `operator-andere` auf `O`. `A`
   (`operator`) und `O` tragen `probe:team` anfangs nicht.

**Fälle je Liefer-Punkt** (`MutationRightsBackgroundPostgresTest`, `make durchstich`; die Erwartung folgt SPEC-386
Nr. 4, Nr. 8 und Nr. 9 und SPEC-309 Nr. 3 h), nicht der Ausgabe). Die Fälle legen die Reihenfolge der Worker fest:
Prozessschritte, Neuberechnung, Prozessschritte, Neuberechnung.

| Liefer-Punkt | Fall | Rot unter |
|---|---|---|
| 1 | `A` setzt `x_department` von `O` auf `berichte`. Die Instanz aus dem Ereignis des Befehls endet ohne Zuweisung. Schritt 1 schreibt `x_display_name` von `O` zurück, die Instanz aus dessen Ereignis weist `O` die Rolle zu (Zuweisung, Relation, Audit `EXECUTED`). Schritt 2 schreibt `summary` von `Y` ohne Vermerk zurück. Je Schritt neue Aufträge bzw. Outbox; das Ereignis jedes Rückschreibens trägt `operator` | Prüfung weist jedes Rückschreiben bzw. jede Zuweisung mit Vorteil für irgendwen ab |
| 2 | `A` setzt das eigene `x_department`. Schritt 1 schreibt zurück (`A` trägt `probe:team` nicht). Der Prozessbefehl aus dem Ereignis des Rückschreibens wird abgewiesen: Instanz `FAILED`, Audit `REJECTED` mit `OWN_ADVANTAGE_REJECTED`, keine Zuweisung und keine Relation | Urheber gehen am Rückschreiben oder an der Instanz verloren; Schranke ohne h) |
| 2 | Danach ändert `O` die Identität von `A`, und die Instanz aus diesem Ereignis weist `A` die Rolle zu (Urheber `O`). Schritt 2 für `X` mit den Urhebern `A` wird abgewiesen: `summary` unbestimmt, Vermerk, Audit `REJECTED` mit `OWN_ADVANTAGE_REJECTED`, Auftrag `COMPLETED` | Urheber gehen am Rückschreiben oder am Auftrag verloren; Abweisung schreibt den Wert |
| 3 | Gegenprobe: Das Rückschreiben verliert die Urheber (Mutation in der Wegwerfkopie); Ergebnis in der Mutationstabelle unten | — |

**Mutationstabelle** (Wegwerfkopie auf `347238b85`, gefilterter Durchstich `MutationRightsBackgroundPostgresTest`, je
Zeile ein Lauf; „F1“, „F2“ sind die beiden Fälle, die Zeile ist die erste rote Zusicherung). „Fremd“ ersetzt die
Handelnden durch einen fremden Akteur, „leer“ streicht sie.

| Mutation | Ort | Ergebnis |
|---|---|---|
| Ereignis des Rückschreibens ohne Handelnde (leer) | `ObjectWriteBack.write` | rot: F1 und F2 am Ausgang des ersten Schritts |
| Ereignis des Rückschreibens mit fremdem Akteur | `ObjectWriteBack.write` | rot: F1 und F2, `operator` fehlt im Ereignis |
| dasselbe, ohne die Zusicherung auf die Handelnden des Ereignisses (Gegenprobe Punkt 3) | `ObjectWriteBack.write` | rot: F1 am Ereignis des zweiten Schritts, F2 an der Zuweisung für `A` |
| Instanz ohne Handelnde (leer) | `ProcessKernel.accept` | rot: F1 und F2 am Befehl |
| Instanz mit fremdem Akteur | `ProcessKernel.accept` | rot: F2 an der Zuweisung für `A` |
| Schranke ohne h) | `AssignmentGate.assign` | rot: F2 an der Zuweisung für `A` |
| Schranke weist jede Zuweisung ab | `AssignmentGate.assign` | rot: F1 an der Zuweisung für `O`, F2 an der für `A` |
| Abweisung schreibt den berechneten Wert ohne Vermerk | `RecalculationRightCheck` | rot: F2 am Wert von `summary` |
| Prüfung lässt kein Rückschreiben eines relevanten Attributs zu | `RecalculationRightCheck` | rot: F1 und F2 am Ausgang des ersten Schritts |
| Urheber des Schritts ohne Handelnde des Auftrags (leer) | `RecalculationRightCheck` | rot: F1 und F2 am Ausgang des ersten Schritts |
| Urheber des Schritts mit fremdem Akteur statt denen des Auftrags | `RecalculationRightCheck` | grün, redundant getragen: Die Urheber der gelesenen Eingabe tragen `operator` schon; rot in `MutationRightsPostgresTest` (Erstbestimmung aus der Anlage) |
| Urheber des Schritts ohne die der Eingaben | `RecalculationRightCheck` | grün, redundant getragen: Der Auftrag trägt `operator` schon; rot in `MutationRightsPostgresTest` (Urheber der gelesenen Kante und des Endobjekts) |
| Urheber des Schritts allein fremd, ohne Zusicherung auf die Handelnden der Ereignisse | `RecalculationRightCheck` | rot: F2 an der Zuweisung für `A` |
| Guard erhält allein im zweiten Schritt (Typ `rights_probe`) einen fremden Akteur statt der Urheber (M1 des Code-Reviews) | `RecalculationRightCheck` | rot: F1 am Ereignis des zweiten Rückschreibens, F2 am Wert von `summary` |

„Redundant getragen“ heißt: Der Mutant verhält sich anders, aber Auftrag und offene Eingaben führen hier beide
`operator`, und die Vereinigung nach SPEC-386 Nr. 8 b) hält ihn.

**Lesart im zweiten Fall.** Der Prozess aus der Änderung von `O` weist `A` die Rolle zu, obwohl `x_display_name` von
`A` aus der eigenen, zuvor abgewiesenen Kette stammt; abgewiesen wird erst das Rückschreiben von `summary`. Das folgt
SPEC-402 Nr. 9 i) („weist je nach Zeitpunkt der Verarbeitung ab, nie zusätzlich zu Gunsten“) und SPEC-401 Nr. 4
(Urheber des Ereignisses und relevanter Fremdänderungen danach). Die Rolle allein gibt `A` kein Recht, die Bedingung der
Regel `team` hängt am abgewiesenen Wert.

**Laufzeit.** `make durchstich` auf `41b00b6e0`: 434 Fälle grün in 787 s (Gradle 12 min 36 s); vor dem Slice 432 Fälle
in 715 s (auf `8056821e4`, Verifikation von slice-322). Die Klasse `MutationRightsBackgroundPostgresTest` dauert im
JUnit-XML 8,96 s: die Fälle 1,37 s und 1,68 s, Aufbau und Abbau der Klasse 5,91 s (eigene abgeleitete Datenbank in
`@BeforeAll`, eigene Archiv-PostgreSQL per Compose). Die drei Durchstiche liegen damit bei etwa 940 s von 1200 s
([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) T3; Keycloak 79 s, ganzer Weg 76 s, beide ohne Stand;
die Läufe mit Stand stehen in §7). Das schreibt `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` fort. Datenbank
und Archiv mit einer anderen Klasse zu teilen, betrifft alle Klassen mit eigenem Aufbau und gehört in einen eigenen
Slice; dieser baut den Aufbau nicht um.

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- `CREATE_RELATION` als Prozessbefehl: SPEC-401 Nr. 1 nennt ihn, die Objektkomponente bindet keinen Handler. Die
  Zusage der Beziehung bleibt offen; Abweichung mit Träger in §6.
- Meldung an den Sollzustand über den `DesiredStateRecorder`: Träger
  [slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md), §6.
- Konto oder Zuordnung im Ziel als Vorteil (SPEC-404): Der Durchstich führt kein Ziel.

**Gegen die Kriterien im Bezug.** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary
(Hintergrundverarbeitung)“: Regelpaket mit berechnetem Attribut und aktives Modell ohne Erlaubnis für die Verarbeitung
(Aufbau 1); zugunsten einer anderen Person wirken Rückschreiben und Zuweisung (Punkt 1); zugunsten der auslösenden
Person werden Rückschreiben (SPEC-386 Nr. 9 a)) und Prozessbefehl (SPEC-309 Nr. 3 h) über die Zuweisung) abgewiesen und
auditiert, zwei Verarbeitungsschritte nach dem Auslöser (Punkt 2). Offen bleibt der Prozess, „der eine Beziehung
anlegt“: Eine Zuweisung zählt nach b) 1. nicht als Beziehung, und ein Prozessbefehl auf eine Beziehung des
Objektmodells hat keinen Handler (§6).
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse): Der Prozess startet aus dem
Ereignis des Rückschreibens.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slices 291 und 300 liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Prozess braucht eine Activity, die keine registrierte
  ausführt; dann wartet der Slice auf
  [Slice 297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- `in-progress` → `open` (blockiert): Die Urheber gehen zwischen zwei Schritten verloren, und die Spezifikation legt
  den Träger nicht fest; dann entscheidet der Architect zuerst.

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

- Die Reihenfolge der Worker im Durchstich ist nicht erzwungen; ein Fall, der nur in einer Reihenfolge läuft, belegt
  die Zwischenschritte nicht.
  Stand: Beide Fälle legen die Reihenfolge fest (Prozessschritte, Neuberechnung, Prozessschritte, Neuberechnung) und
  belegen den Zwischenschritt: Die Instanz aus dem Ereignis des Befehls endet ohne Zuweisung (`COMPLETED`), bevor der
  erste Schritt zurückschreibt; die Zuweisung bzw. Abweisung kommt aus der Instanz des Rückschreibens. Andere
  Reihenfolgen belegen die Fälle nicht.
  — **Ausgang:** entfallen: Die Fälle legen die Reihenfolge fest und belegen den Zwischenschritt; eine andere
  Reihenfolge sagt die DoD nicht zu, und die Boundary hängt an keiner bestimmten.
- **Abweichung:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary
  (Hintergrundverarbeitung)“ verlangt einen Prozess, „der eine Beziehung anlegt“. SPEC-401 Nr. 3 b) sagt: „Die
  Objektkomponente stellt die Objekt- und Relationsbefehle“; angebunden sind allein `ASSIGN_ROLE` und `END_ASSIGNMENT`,
  ein Regelpaket mit `CREATE_RELATION` weist schon das Lesen ab („kein Befehl dieses Wegs“). Die Abweisung eines solchen
  Befehls mit den Urhebern der Instanz (SPEC-386 Nr. 4 d)) ist darum nicht belegt; belegt ist SPEC-309 Nr. 3 h) über die
  Zuweisung, die nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 1. keine Beziehung
  ist. — **Ausgang:** eingetreten, Folge-Slice
  [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md).
- Der `DesiredStateRecorder` liest `permissions` der registrierten Rolle als Text und lässt jede Zuweisung über einen
  Prozess scheitern; die Fixture bindet einen eigenen Teilnehmer. Träger:
  [slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md). — **Ausgang:** eingetreten, Folge-Slice
  [slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md) (Liefer-Punkt „Der produktive
  Sollzustands-Recorder verwendet den typisierten Wert“).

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

- **Was hat funktioniert:** Der Abgleich vor dem Code traf: Rückschreiben und Prozessbefehl laufen über die Prüfung aus
  slice-291 und die Zuweisungsschranke aus slice-300, und der Slice ändert keinen Hauptcode. Die festgelegte Reihenfolge
  der Worker hielt die Zwischenschritte sichtbar; die Mutationstabelle in §3 färbt je die erwartete Menge, M1 des
  Code-Reviews schloss die Lücke am zweiten Schritt.
- **Was ging anders als geplant:** Der Prozess, „der eine Beziehung anlegt“, war nicht belegbar: `CREATE_RELATION` hat
  keinen Handler, und die DoD sagte ihn zunächst zu (F-1); der Träger stand bis zu dieser Closure ohne Kennung da (N-1).
  Mit dem `DesiredStateRecorder` der Komposition scheitert jede Prozess-Zuweisung der Rolle (`ClassCastException`);
  die Fixture ersetzt ihn, und KDoc wie Sensor-Beschreibung nannten den Weg zunächst produktiv (F-2). Die Laufzeit
  rechnete zuerst den Aufbau der Klasse nicht mit (F-3) und nannte danach Werte ohne Stand (N-2, V-1). In den Fällen
  fallen die Personen des Urhebers beim Auslösen und heute zusammen; ein Glied von h) bleibt so ohne Fall (F-5, V-2).
- **Doku-Update:** Kein öffentlicher Vertrag berührt. `harness/sensors/durchstich.md` beschreibt die Fälle und in
  §Grenze den ersetzten Teilnehmer und den fehlenden Relationsbefehl; die Zeile in `harness/README.md` trägt weiter
  (F-7).
- **Review:** [Code](../../../reviews/2026-12-11-slice-323-code.md) auf `f5692c1e3` (MEDIUM 2, LOW 1, INFO 4),
  Merge-blockierend: ja (F-1, F-2). [Nachschau](../../../reviews/2026-12-11-slice-323-nachschau.md) auf `5bbd34224`
  (MEDIUM 1, INFO 1), Merge-blockierend: ja (N-1); N-1 schloss `2f7c12ad8` mit der DoD-Zeile zum Slice für die
  Relationsbefehle. Finding-Klassen: Zusage der Boundary über einen Ersatzweg belegt, Lücke ohne bestehenden Träger ·
  Ersetzter Teilnehmer im Belegtext als produktiver Weg beschrieben · Laufzeit eines neuen Durchstich-Falls ohne
  Klassenaufbau gerechnet · Grüne Mutante als gleichwertig statt redundant getragen bezeichnet · Teilbedingungen eines
  genutzten Wächters ohne eigenen Fall · Lesart einer Spec-Stelle im Fall festgehalten, ohne Nennung in §3 · Messwert
  im Plan ohne Stand.
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-323-verifikation.md) auf `95faf2692`
  (LOW 3, INFO 1); DoD erfüllt, Merge-blockierend: nein; Auflagen A-1 bis A-5, erfüllt mit dieser Closure (unten).
  Finding-Klassen: Messwert im Plan ohne Stand · Teilbedingungen eines genutzten Wächters ohne eigenen Fall ·
  Vorbedingung eines Falls als Erwartung festgehalten · Benannte Lücke ohne genannten Träger.
- **Belege mit Commit:** Auf `95faf2692` liefen `make gates` (Exit 0) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) `make durchstich` (Exit 0,
  434 Fälle, 733 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 68 s) und `make durchstich-ganzer-weg` (Exit 0,
  1 Fall, 59 s), je ohne Fehlschlag (Verifikation, Eigene Läufe). Die drei Durchstiche dauern zusammen 860 s von den
  1200 s aus Trigger T3 von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md); vor dem Slice auf
  `8056821e4` waren es 836 s. Die Mutationen in §3 (`347238b85`) und die Läufe auf `95faf2692` liegen auf dem Zweig
  `slice-323`; er wird ohne Rebase nach `main` übernommen, damit lösen die Beleg-Commits auf `main` auf. Die
  Closure-Commits ändern allein Dokumente unter `docs/` und, was `make gates` schreibt, `stempel/`. `make gates` auf
  `main` nach dem Merge (A-5) ist der Schritt des Merges, nicht dieser Notiz.
- **Auflagen der Verifikation:**
  - A-1: Laufzeiten mit Commit oben; der Vergleichswert in §3 nennt `8056821e4`. Register:
    `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` fortgeschrieben.
  - A-2: Träger für die heutige Person des auslösenden Urhebers in h) ist
    [slice-381](../in-progress/slice-381-personen-des-ausloesenden-urhebers-an-der-zuweisungsschranke-belegen.md), mit
    dem
    Fall „die Principal-Zuordnung des Urhebers wechselt zwischen Auslösen und Schritt zur Person der Identität; das
    Zuweisen endet mit `OWN_ADVANTAGE_REJECTED`“ und Fällen über alle Paare der Glieder. Nicht in
    [slice-355](../open/slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md): Dessen
    Gegenstand ist die Person der zugewiesenen Identität beim Auslösen, er wartet auf eine Festlegung der
    Spezifikation und auf `wave-005-iam`, und seine DoD trägt schon drei Liefer-Punkte.
  - A-3: [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) führt die
    Relations-
    und Objektbefehle eines Prozesses nach SPEC-401 Nr. 3 b) und ihre Prüfung nach SPEC-386 Nr. 4 d); §6 nennt ihn.
    Die Objektbefehle stehen im selben Satz von Nr. 3 b), haben ebenfalls keinen Handler und kommen darum mit.
  - A-4: Träger von „Konto oder Zuordnung im Ziel als Vorteil (SPEC-404)“ aus „Benannt statt gebaut“ ist
    `DerivedEffectGuard` in der Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md#nächste-wellen), dort
    mit slice-324 und slice-325.
  - A-5: Jedes Risiko aus §6 trägt seinen Ausgang; die Finding-Klassen stehen oben.
- **Notizen mit Ausgang:**
  - F-1, N-1: behoben in DoD und §1 (`2685e5d44`, `2f7c12ad8`); die Abweichung trägt
    [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md).
  - F-2: behoben (`2685e5d44`); die Ersetzung des `DesiredStateRecorder` trägt
    [slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md) („Der produktive Sollzustands-Recorder
    verwendet den typisierten Wert“).
  - F-3, N-2, V-1: behoben in §3 und oben (A-1).
  - F-4: behoben; die beiden Mutanten heißen „redundant getragen“ und sind in `MutationRightsPostgresTest` rot. Ohne
    Register-Eintrag: Wortwahl, keine fehlende Prüfung.
  - F-5, V-2: weiter offen mit Träger
    [slice-381](../in-progress/slice-381-personen-des-ausloesenden-urhebers-an-der-zuweisungsschranke-belegen.md).
  - F-6: behoben mit dem Absatz „Lesart im zweiten Fall“ in §3. V-3: bleibt als Zusicherung; ändert
    [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) die Wahl der Kandidaten so, dass
    die
    Zuweisung an `A` abgewiesen wird, stellt der Aufbau die Rolle anders her.
  - F-7: Hinweis, ohne Befund.
  - V-4: Träger genannt (A-4).
- **Steering-Loop-Eintrag (gezählt, nicht verkörpert):** Nutzt ein Slice einen Wächter als Orakel, dessen Bedingung
  aus mehreren Gliedern besteht (Zeitpunkte, Personen, Mandant), nennt der Plan, welche Glieder seine Fälle trennen;
  fallen Glieder zusammen, bekommen sie einen Träger. Sonst bleibt eine Mutation an einem Glied in allen Fällen grün
  (G2). Auslöser: `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert im Reviewer-Skill); ihr zweiter Zielort, die
  Mutation jedes Teils einer Bedingung, ist geplant und wird mit der Closure von
  [wave-004-kern](../wave-004-kern.md) geschrieben, die dieses Auftreten mitliest. Benannte Lücke zwischen
  Spezifikation und Code: SPEC-401 Nr. 3 b) gibt der Objektkomponente die Objekt- und Relationsbefehle, gebunden ist
  keiner; Träger slice-380.
- **Beobachtungs-Register:** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`
  ([F-3, V-1](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-323.md); 2×) ·
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt`
  ([N-2, V-1](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/evidence/slice-323.md); verkörpert) ·
  `BEO-ALL/kommentar-beschreibt-nicht-den-code`
  ([F-2](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-323.md); verkörpert) ·
  `BEO-ALL/tragende-stelle-ohne-fall`
  ([F-5, V-2](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-323.md); verkörpert) ·
  `BEO-ALL/lesart-ohne-kennzeichnung-im-text`
  ([F-6, V-3](../observations/BEO-ALL/lesart-ohne-kennzeichnung-im-text/evidence/slice-323.md); verkörpert) ·
  `BEO-ALL/spec-luecke-ohne-traeger`
  ([N-1](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-323.md); verkörpert) ·
  `BEO-ALL/dod-sagt-ungebautes-zu`
  ([F-1](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-323.md); verkörpert) ·
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger`
  ([V-4](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-323.md); verkörpert). Keine neue
  Beobachtung. Ohne Register-Eintrag: F-4, F-7. Lese-Schritt: Mit diesem Slice erreicht keine Beobachtung neu 3×;
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` steht bei 2×, die übrigen lagen schon über der Schwelle und
  sind verkörpert.
- **Folge-Slices:**
  [slice-380](../done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) (Objekt- und
  Relationsbefehle
  eines Prozesses) und
  [slice-381](../in-progress/slice-381-personen-des-ausloesenden-urhebers-an-der-zuweisungsschranke-belegen.md)
  (Personen des
  auslösenden Urhebers an der Zuweisungsschranke), beide in [wave-004-kern](../wave-004-kern.md).
- **Risiken aus §6:** drei; eines entfallen, zwei eingetreten mit Folge-Slice slice-380 bzw. slice-246, siehe §6.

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

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten, darunter
[Verhalten erst im ganzen Weg](../observations/BEO-ALL/verhalten-erst-im-ganzen-weg/state.md).

Alle berührten Sub-Areas GF.
