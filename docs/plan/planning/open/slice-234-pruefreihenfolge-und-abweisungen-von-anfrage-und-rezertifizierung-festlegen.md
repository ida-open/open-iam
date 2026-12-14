# Slice slice-234: Prüfreihenfolge und Abweisungen von Anfrage und Rezertifizierung festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` als vorgelagerte Festlegung: Sie geht den betroffenen
Arbeiten der Welle voraus (Zeile der [Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-310` Nr. 3 bis 5 · `SPEC-312` Nr. 2 bis 3

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation beantwortet die aus `slice-199` übernommenen offenen Fragen zu Prüfreihenfolgen
und Abweisungen der beiden Ports. Sie ordnet die Antwort einem Verbraucher und späteren Fällen zu.

**Herkunft:** `slice-199` §3 („Benannt statt gebaut“ und Architect-Fragen).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Testkit, Fehlercodes und Produktionsimplementierung gehören zu den aufnehmenden Szenario-Slices
  und zum produktiven Träger in `wave-005-iam`.
- Frage 5 ist über `SPEC-312` Nr. 6 entscheidbar: Die Rolle mit `recertification.approve` allein erhält
  die Kampagnensicht über `get`, ohne Positionen und Bericht. Frage 8 folgt den geltenden Versionsregeln
  für `expectedVersion` und `OBJECT_VERSION_CONFLICT` (`SPEC-126` und Code-Katalog `SPEC-009`).
  Diese beiden Fragen brauchen keine neue Festlegung.
- Die kampagnenbezogene Fixture aus Frage 1 ist für `slice-199` freigegeben und bleibt Teil seiner Lieferung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Fachlich geprüfte Festlegungen in `SPEC-310` und `SPEC-312` entscheiden Fragen 2, 3, 4, 6 und 7.
      Je Entscheidung ist im Plan der spätere Verbraucher oder Szenarioträger eindeutig zugeordnet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei geändertem öffentlichem Vertrag oder geänderter Sensorbindung.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [Spezifikation](../../../../spec/specification.md) | update | Prüfprioritäten, beobachtbare Fehlerform und Grenzen der Wiederverwendung einer Zustimmung |
| Slice-Pläne der betroffenen Verbraucher | update bei Bedarf | nachfolgende Fälle und belegbare Trigger der Festlegung zuordnen |

- Frage 2: Rang der Bestimmung für die offene Stufe bzw. der Benennung in `reviewers` gegenüber
  Version, Zustand und Bedingungen. Status und Fallwirkung je Port prüfen.
- Frage 3 und 4: Vorrang Eingabeprüfung oder Existenz bei `submit` und Reihenfolge bei `withdraw`.
- Frage 6: Reihenfolgen bei `create` und `start` sowie Fehlercode bei einem Start ab `deadline`.
- Frage 7: Rang der Abweisung bei `REJECT` ohne `reason`. Die Regel früherer Zustimmender gilt gemäß
  `SPEC-310` Nr. 4 c) für weitere Zustimmungen und ist geklärt. Das Lastenheft führt den Vertragsrahmen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-199` liegt in `done/` und die Architect-Zuständigkeit für die benannten
Fragen ist eingetragen. Der Auftrag setzt weder den Start von `wave-005-iam` noch Slice 147 voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die abnehmbaren Ergebnisse brauchen getrennte fachliche
  Träger.
- `in-progress` → `open` (blockiert): Ein vorausgesetzter fachlicher Entscheid oder ein benanntes Mittel fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, unabhängiger Review und Verifikation liegen vor, `make gates` ist grün,
und die Closure-Notiz enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Festlegung erweitert oder verengt eine Zusage des Lastenhefts — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` betrifft die Herkunft der Fragen.
`BEO-ALL/uebergebener-befund-ohne-traeger` betrifft die Zuordnung der Antworten zu Abnahmefällen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
