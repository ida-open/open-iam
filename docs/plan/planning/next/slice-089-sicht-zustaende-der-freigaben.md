# Slice slice-089-sicht-zustaende-der-freigaben: Zustände der Freigaben in der Sicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung).

**Berührte Spec-Stellen:** `SPEC-308` Nr. 2 · `SPEC-423` · `SPEC-408` · `SPEC-356` · `SPEC-346` Nr. 5 · `ARC-075` ·
`ARC-109` · `ARC-096` · `ARC-093` · `ARC-089`

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-089.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustände der Vorgänge, die eine zweite Person freigibt: Änderung des Rollenkatalogs,
Änderung eines Zugriffsangebots, Änderung von Abbildung und Erstübernahme eines Ziels, Änderung einer führenden Quelle
und Anforderung der Zuordnung eines Principals; die Verweise nennen die Abschnitte, die sie festlegen.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke; die Sicht führt für diesen Gegenstand kein Diagramm.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet; wo die Spezifikation etwas offen lässt, steht das
  als Lücke im Plan und führt zu einem eigenen Slice, nicht in das Diagramm.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen — Gegenstand von `slice-077-sicht-verlinkung-der-kennungen`; die
  Prosa unter den neuen Diagrammen folgt der dort gesetzten Form.
- Zustandsmaschinen und Abläufe, die dieser Slice nicht nennt — sie stehen im Abgleich von
  `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` und tragen je einen eigenen Slice.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Rollen und Angebote.** Zustandsdiagramme der Änderung eines Rollenkatalogs (`ARC-075`, `SPEC-308` Nr. 2) und
  eines Zugriffsangebots (`ARC-109`, `SPEC-423`) mit den Übergängen der Spezifikation.
- [ ] **Abbildung und Quelle.** Zustandsdiagramme der Freigabe von Abbildung und Erstübernahme (`ARC-096`, `SPEC-408`)
  und der Änderung einer Quelle (`ARC-093`, `SPEC-356`).
- [ ] **Zuordnung.** Ein Zustandsdiagramm der Anforderung zur Zuordnung eines Principals (`ARC-089`, `SPEC-346` Nr. 5)
  mit den Zuständen `OPEN`, `APPLIED`, `REJECTED`, `WITHDRAWN`, `EXPIRED` und `LAPSED`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/architecture.md` | update | Zustandsdiagramme der Freigaben samt Verweisen auf die Abschnitte |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-077-sicht-verlinkung-der-kennungen` liegt in `done/`, weil die Prosa unter
den neuen Diagrammen die Abschnitte verlinkt; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log
der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Abschnitt der Spezifikation trägt mehr Zustände, als ein
  Lauf prüfen kann; der Diff ist nicht in *einer* Review-Sitzung prüfbar. Der Schnitt dann je Zustandsmaschine.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich zu einem Zustand oder Übergang;
  die Auflösung braucht eine Änderung an `spec/specification.md`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Diagramme veralten, wenn sich Zustände oder Abläufe in der Spezifikation ändern. — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Kein Treffer auf den Gegenstand dieses Slice (die Titel der offenen
Beobachtungen sind gesichtet).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
