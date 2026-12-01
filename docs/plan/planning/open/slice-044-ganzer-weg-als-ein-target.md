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
| Komposition der Referenzanwendung | update | `open-iam-provisioning` als `DesiredStateParticipant` an die Schranke aus `slice-042` gebunden (`SPEC-451` Nr. 6) |
| Compose-Datei und Skript des Targets | neu / update | PostgreSQL und Keycloak gemeinsam, Images per Digest |
| `repo.mk`, `harness/README.md` | update | Target mit seiner Zeile |
| Test des ganzen Wegs | neu | Abfolge nach dem Ziel, gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) |

Ansatz:

- Der Weg nutzt die Compose-Dateien und Skripte aus `slice-039` und `slice-041`; ein neuer Pin entsteht nur, wenn ein
  Image hinzukommt.
- Jeder Worker des Wegs (Prozess, Neuberechnung, Provisionierung) läuft im Prozess der Anwendung; das Target wartet auf
  beobachtbare Zustände (Instanz `COMPLETED`, Auftrag `VERIFIED`), nicht auf feste Zeiten.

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
