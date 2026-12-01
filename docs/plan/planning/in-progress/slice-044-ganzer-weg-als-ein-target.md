# Slice slice-044: Der ganze Weg der Referenzanwendung als ein Target

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Berührte Spec-Stellen:** `SPEC-225` · `SPEC-451`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-044`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein `make`-Target fährt auf einem frischen Klon den ganzen Weg der Welle gegen PostgreSQL und Keycloak:
Identität anlegen, Regel, Rolle, provisionieren, entziehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Funktion in Kern und IAM-Modulen — die Teile liefern `slice-040`, `slice-041` und `slice-042`; dieser Slice verbindet
  sie in der Komposition. Korrekturen an der Naht zwischen Zuweisungsschranke und Provisionierung gehören hierher;
  was darüber hinausgeht, ist eine Rückführung (§4).
- Skalierungsmessung — `slice-043`; das Target wartet nicht auf sie.
- Entscheidung über die Abweichungen zwischen Code und Spezifikation — ein anderer Vorgang; sie trägt der dritte
  Closure-Punkt der Welle. Dieser Slice benennt nur, was der ganze Weg zusätzlich zeigt.
- Weitere Kompositionen und Parität — `wave-007-kompositionen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein `make`-Target startet PostgreSQL und Keycloak aus Docker Compose mit per Digest gepinnten Images und fährt
      auf einem frischen Klon: Identität anlegen, auf die die Regel zutrifft; berechneten Wert zurückgeschrieben finden;
      Rolle über den Prozess zugewiesen; Recht in Keycloak zurückgelesen; Identität so ändern, dass die Regel nicht
      mehr zutrifft; Zuweisung beendet; Recht in Keycloak entfernt, zurückgelesen
      ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
      [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Komposition der Referenzanwendung | unverändert | Die Bindung besteht schon: `Basiskomposition` gibt der Schranke `desiredState` aus `open-iam-provisioning`, wenn der Aufrufer keinen anderen Teilnehmer nennt (`SPEC-451` Nr. 6); der Weg nennt keinen |
| `tools/repo/durchstich-keycloak.sh`, `tools/repo/gradle.sh` | update | Dasselbe Skript startet PostgreSQL und Keycloak aus den vorhandenen Compose-Dateien; ein Argument wählt den Aufruf von `gradle.sh` (`keycloak` wie bisher oder `ganzer-weg`). Kein neues Image, kein neuer Pin |
| `referenzanwendung/build.gradle.kts` | update | Task `ganzerWegTest` im Quellsatz `durchstich` mit Tag `ganzer-weg`; `durchstichTest` schließt den Tag aus |
| `repo.mk`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Target `durchstich-ganzer-weg` (Werkzeug, kein Gate) mit seiner Zeile; die Zeile von `make durchstich` nennt die Aufträge der Provisionierung (V-7 aus `slice-041`) |
| Test des ganzen Wegs (`GanzerWegTest`) | neu | Abfolge nach dem Ziel, gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope) |

Ansatz:

- Der Weg nutzt die Compose-Dateien und Skripte aus `slice-039` und `slice-041`; ein neuer Pin entsteht nur, wenn ein
  Image hinzukommt.
- Jeder Worker des Wegs (Prozess, Neuberechnung, Provisionierung) läuft im Prozess der Anwendung; das Target wartet auf
  beobachtbare Zustände (Instanz `COMPLETED`, Auftrag `VERIFIED`), nicht auf feste Zeiten.

Plan des Laufs (Schritt 4, vor dem Code; Ist-Zustand gegen den Plan gemessen auf `0da78c0`):

1. **Echte Schranke statt Double.** Die Zuweisung entsteht allein über den Prozess `rolle_bei_anlage` des Pakets
   `anzeigename` 1.1.0 und die Zuweisungsschranke aus `open-iam-access`, der Entzug über `rolle_bei_aenderung`; der
   Test setzt weder Relation noch Zuweisung und ruft `desiredState.changed` nicht selbst. Das Double in
   `KeycloakDurchstichTest` bleibt: Es prüft Wiederholung und Ausfall des Ziels, die der ganze Weg nicht trägt.
2. **Rolle als Datensatz mit `approval_required = false`.** Wie in `slice-042` eine benannte Grenze zu
   [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f): Vorlage und Freigabe der
   Rolle durch eine zweite Person baut die Welle nicht, die Referenzanwendung legt die Rolle per SQL an. Das Double aus
   `slice-041` setzte das Kennzeichen nicht; die echte Schranke weist eine solche Rolle fail-closed ab (F-8/V-6 aus
   `slice-042`).
3. **Abfolge und Warten.** Mandant, Rolle, Paket 1.1.0 aktiv; Identität der Abteilung `berichte` anlegen → Aufträge
   der Neuberechnung `COMPLETED`, `display_name` zurückgeschrieben → Instanzen `COMPLETED`, Zuweisung `ACTIVE` mit
   Herkunft `RULE` → jüngster Auftrag der Provisionierung `VERIFIED` → Realm-Rolle `viewer` in Keycloak über eigene
   Aufrufe der Admin-API zurückgelesen; Abteilung ändern → Zuweisung `ENDED`/`REVOKED` → jüngster Auftrag `VERIFIED` →
   `viewer` entfernt, zurückgelesen, das Konto bleibt. Jedes Warten fragt den Zustand im Takt ab und endet an einer
   Frist mit dem gelesenen Zustand in der Meldung; keine feste Wartezeit ersetzt einen Zustand.
4. **Worker im Prozess der Anwendung.** `RecalculationWorker` und `ProcessWorker` der Komposition laufen gestartet;
   `ProvisioningWorker` hat keine eigene Zeitsteuerung (seine Grenze), der Test ruft `runOnce` in einem eigenen Faden
   derselben JVM im Takt. Alle drei laufen während des ganzen Wegs nebeneinander.
5. **Kette am Ende.** Die Audit-Kette des Mandanten wird nachgerechnet (`SPEC-249`): Wurzel, Anschluss, jeder Hash
   einschließlich `governance`, Sequenz lückenlos und Kopf; dazu je ein Ereignis `ROLE_ASSIGNMENT_CHANGE` `EXECUTED`
   für Zuweisung und Entzug mit Identität und Rolle in `governance`.
6. **Target.** `make durchstich-ganzer-weg` ruft `tools/repo/durchstich-keycloak.sh ganzer-weg`; Projektname,
   Ports, Zertifikat und Geheimnis je Lauf wie bei `make durchstich-keycloak`. `gradle.sh ganzer-weg` fährt
   `:referenzanwendung:ganzerWegTest`, offline wie `keycloak`.
7. **Tests-Zeile:** bindet an [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Auftrag in der
   Transaktion der Schranke, `VERIFIED` erst nach dem Zurücklesen, Entzug) und an den Scope von
   [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e).
8. **Mutationen vor Handoff**, je in einer Wegwerfkopie des committeten Stands: (a) die Rolle mit
   `approval_required = true` → rot beim Warten auf die Zuweisung; (b) `ProvisioningTarget.apply` schreibt nicht →
   rot beim Warten auf `VERIFIED` bzw. beim Zurücklesen; (c) `END_ASSIGNMENT` meldet die Änderung nicht an
   `DesiredStateParticipant` → das Recht bleibt, rot.

Benannt statt gebaut, vor dem ersten Code bekannt:

- Das Target ist kein Gate; ob es oder ein anderes Durchstich-Target in `make gates` kommt, entscheidet der Operator
  bei der Closure der Welle (V-4 aus `slice-041`, F-6/V-5 aus `slice-042`).
- [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) nur im Scope: Der Weg
  ist ein Joiner und ein Entzug, kein Fall der Messmethode darüber hinaus (Leaver, Drift, Fremdbestand, Rechtegrenze,
  Gegenprobe gegen einen entfernten Runner).
- Ein Mandant, ein Replikat, eine Identität; die Serialisierung der Instanzen je auslösendem Objekt (F-1 aus
  `slice-042`) prüft der Weg nicht.
- Was der ganze Weg zusätzlich zeigt, benennt §3 nach dem Code; entschieden wird es nicht hier (§1).

Fortgeschrieben nach dem Code — was der ganze Weg zusätzlich zeigt (benannt, nicht entschieden, §1):

- Die Naht Schranke ↔ Provisionierung brauchte keine Verdrahtung: Die Bindung bestand (Tabelle oben), und der Weg lief
  im ersten Lauf. Kein Teil verhielt sich anders als in seinen Tests; keine Rückführung nach §4.
- Das Rückschreiben der Neuberechnung startet eine weitere Instanz `rolle_bei_aenderung` (`ObjectChanged.v2`
  `UPDATED`, Handelnder `recalculation`), die zuweisen will und mit `NO_EFFECT` endet: drei Instanzen für zwei
  Mutationen. Die Tests der Teile zeigen das nicht, `ProzessTest` fährt keinen Worker der Neuberechnung. Es vergrößert
  die Fläche der Spec-Lücke F-1 aus `slice-042` (Instanzen je auslösendem Objekt nicht serialisiert): Läuft diese
  Instanz nach einer späteren, die entzieht, weist sie wieder zu. Der Weg wartet zwischen den Mutationen, das Target
  bricht daran nicht.
- Kein Audit-Ereignis der Provisionierung in der Kette (`PROVISIONING_RESULT` nach `SPEC-123`): Die Kette des Wegs
  führt Paket, Anlage, Rückschreiben, Zuweisung, Änderung und Entzug, keinen Auftrag. Benannt schon in `slice-041` §3
  Nr. 9; der ganze Weg bestätigt es.
- Die Änderung der Abteilung erreicht die Provisionierung allein über die Schranke: `open-iam-provisioning` ist nicht
  als `MutationParticipant` gebunden (`SPEC-451` Nr. 6). Benannt in `slice-041` §3 Nr. 13; auf dem Weg ohne Wirkung,
  weil die Abbildung kein Attribut außer dem Abgleichsmerkmal führt.
- Nach dem Entzug bleibt das Konto in Keycloak aktiv, ohne Realm-Rolle — wie `SPEC-452` Nr. 2 f) („ein verwaltetes Konto
  bleibt“); keine Abweichung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-040`, `slice-041` und `slice-042` liegen in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Die Naht zwischen Schranke und Provisionierung braucht mehr als Verdrahtung; die Korrektur
  wird ein eigener Slice davor.
- Zurück nach `open` (aus `in-progress`): Ein Teil verhält sich im ganzen Weg anders als in seinen eigenen Tests, und
  die Korrektur liegt außerhalb der Naht.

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

- Die Annahmen der Tests von `slice-041` über `DesiredStateParticipant` und die Relation `role_assignment` weichen von
  der Schranke aus `slice-042` ab — **Ausgang:** bei Closure.
- Drei Worker hintereinander machen das Target zeitabhängig und unzuverlässig — **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer über die der Teile hinaus; die tragen ihre Risiken in
`slice-040` bis `slice-042`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
