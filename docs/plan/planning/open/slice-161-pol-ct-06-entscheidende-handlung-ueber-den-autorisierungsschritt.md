# Slice slice-161: `POL-CT-06`: entscheidende Handlung über den Autorisierungsschritt mit Zuordnung der Identität

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` (Zeile der [Roadmap](../in-progress/roadmap.md), noch nicht eröffnet; sie trägt
`open-iam-identity` und `open-iam-governance`).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (j bis l);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) (Scope: Zuordnung);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 2 und Nr. 8 (`POL-CT-06`) · `SPEC-346` Nr. 3 · `SPEC-348` Nr. 2 · `SPEC-500`

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Fall `POL-CT-06` (`SPEC-382` Nr. 8) läuft im Gerüst von `slice-134` über den Autorisierungsschritt mit der
ausgelieferten Umsetzung, allen Erlaubnissen und drei Principals — ohne zugeordnete Identität, mit Art `SERVICE`, mit
`active` falsch: Das Ergebnis ist `IDENTITY_CONTEXT_MISSING` bzw. `ACCESS_DENIED`, die Handlung ändert nichts, und die
Abweisung steht im Audit der Handlung mit `REJECTED`. `ContractGateTest` führt `POL-CT-06` als Soll.

**Herkunft:** [`slice-137`](../done/wave-002-ports/slice-137-policy-ports-und-systemrollen.md), §3 „Benannt statt
gebaut“
(`POL-CT-06`); Review F-2, Verifikation V-1 und V-2.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Prüfung der nicht aktiven Identität im Schritt, die Systemrollen und die vorbehaltenen Aktionen — `slice-160`; der
  Fall hier setzt sie voraus.
- Die Zuordnung der Principals (`SPEC-346`) und die entscheidenden Handlungen selbst (`SPEC-348` Nr. 1) — Slices von
  `wave-005-iam`; dieser Slice fährt den Fall an einer vorhandenen entscheidenden Handlung und baut keine eigene.
- Eine abgeschwächte Fassung des Falls vor der Zuordnung — sie liefe unter der Kennung `POL-CT-06` und sagte mehr zu,
  als sie hält (Review `slice-137`, Verdikt).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `POL-CT-06` läuft grün gegen den Schritt mit der Zuordnung der Identität und der Bedingung entscheidender
      Handlungen (`SPEC-348` Nr. 2) und rot gegen eine Umsetzung, die einen der drei Principals durchlässt;
      `ContractGateTest` führt die Kennung als Soll.
- [ ] Die Abweisung erscheint im Audit der Handlung mit `REJECTED`, und die Handlung ändert keinen Zustand (kein Objekt,
      keine Relation, kein Ereignis).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing` (`PolicyContract`) | update | `POL-CT-06` mit Aufbau und Orakel nach `SPEC-382` Nr. 8, ohne Abschwächung |
| `blf-testing` (`ContractGateTest`, `PolicyDefect`) | update | Soll-Liste mit `POL-CT-06`; Verletzung, unter der der Fall rot wird |
| Test der gewählten entscheidenden Handlung | update | der Schritt gegen die Zuordnung aus `open-iam-identity` |

- Das Maven-Verbraucherbeispiel für `OWN-ADAPTER-04` übernimmt `POL-CT-06` in seine Soll-Fallliste, sobald es die
  echte Schritt-Fixture der entscheidenden Handlung aufrufen kann. Das Beispiel prüft den zusätzlichen Positivfall
  und behält die gezielte Verletzung für `POL-CT-05`.
- Welche entscheidende Handlung den Fall trägt, wählt der Bau aus `SPEC-348` Nr. 1; die Wahl steht in §3 der
  Plan-Fortschreibung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-160`](../done/wave-003-persistenz/slice-160-autorisierungsschritt-identitaet-systemrollen-und-vorbehaltene-aktionen.md)
liegt in `done/`,
`resolve` setzt `Caller.identity` aus der Zuordnung nach `SPEC-346` Nr. 3, und mindestens eine entscheidende Handlung
aus `SPEC-348` Nr. 1 ruft die Bedingung nach Nr. 2.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Handlung, die den Fall trägt, ist nicht gebaut und müsste
  hier entstehen; sie geht in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-382` Nr. 8 ändert `POL-CT-06` in Aufbau oder Orakel.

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

- Der Fall prüft, was `slice-160` im Schritt hält, ein zweites Mal; fällt er unter der Mutation des Schrittes nicht rot,
  hat er keinen eigenen Beobachter (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** bei Closure.
- Der Aufbau des Falls braucht ein Audit der Handlung und die Zuordnung zugleich und ist nicht herstellbar, wenn eine
  der beiden im Gerüst fehlt (`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar`) — **Ausgang:** bei Closure.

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
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ gelesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird. `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (verkörpert): der Aufbau des Falls wird vor
dem Bau gegen die Spezifikation hergestellt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
