# Slice slice-242: Unbekannte Cursor am AuditChainStore abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 7 a) und Nr. 9 · `SPEC-481` Nr. 3

**Verantwortlich:** Codex (Zweig `slice-242`)

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Audit-Kettenspeicher-Fixture erkennt einen unbekannten Cursor als neutrale Abweisung. Eine gültige
Kettenposition liest weiter ab dem folgenden Satz.

**Übernimmt:** `G-10` aus `slice-187`. `SPEC-441` Nr. 7 a) bindet den unbekannten Cursor an
`AuditCursorNotFound`. `SPEC-481` Nr. 3 bildet die Ausnahme hinter der Zugangsprüfung auf
`SCHEMA_VALIDATION_FAILED` ab. Entscheid `318755f4`.
[Spec-Nachreview](../../../reviews/2026-12-07-slice-187-spec-review-g10-r2.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Signatur, Ergebnis der Audit-Verifikation und fachliche Audit-Felder gehören zu `slice-187`.
- Die produktive Abbildung der Speicher-Ausnahme am Audit-Driving-Port gehört zu `wave-004-kern`, wo der Leser entsteht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `PERS-CT-16` prüft für eine vorhandene Kette in `audit-chain-store` den unbekannten Cursor und Schritte nach
      einem gültigen Cursor. Der gezielte Mutant, der den unbekannten Cursor als Kettenanfang behandelt, färbt den Fall.
- [x] Der Port deklariert die neutrale Speicher-Ausnahme und ihre KDoc. Die Doku nennt die Bindung des Vertragsfalls.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. Wenn keine Beobachtung angefallen ist, steht das
      in §7. Die Anzahl folgt aus den Belegen im Register.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure getragen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` · `Audit.kt` | update | `AuditCursorNotFound` und der Speichervertrag nach SPEC-441 Nr. 7 a) |
| `blf-testing` · Audit-Kettenspeicher-Fälle und Speicher-Double | update | SPEC-441 Nr. 9, `PERS-CT-16` und Gegenprobe |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | beobachtbare Cursor-Grenze in `make contract-test` |
| `stempel/` | update | schreibt der Lauf der betroffenen Einheit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Entscheid zu `G-10` auf `main`. `slice-187` liegt in `done/`, da beide
`Audit.kt` und die Testdokumentation pflegen. `slice-242` geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vertragsfall verlangt eine zweite Portfamilie.
- `in-progress` → `open` (blockiert — Carveout?): Der Speichervertrag zu `after` ändert sich.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, unabhängige Prüfung und grüne Laufbelege liegen vor, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Adapter setzt eine unbekannte Position mit dem Anfang der Kette gleich — **Ausgang:** entfallen
  für das Vertragsdouble, dessen Gegenprobe mit `PERS-CT-16` scheitert. `wave-003-persistenz` prüft
  den produktiven Persistenzadapter beim Bau von `AuditChainStore`.
- Die Umwandlung hinter der Driving-Berechtigungsprüfung bleibt ohne produktiven Leser unbeobachtbar
  — **Ausgang:** weiter offen bis zur produktiven Audit-Abfrage in `wave-004-kern`. Dort belegt der
  Driving-Fall die neutrale Abbildung hinter der Autorisierung nach `SPEC-481` Nr. 3.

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

- **Was hat funktioniert:** `PERS-CT-16` liest ab einem vorhandenen Archivcursor weiter. Er beobachtet dieselbe
  neutrale Ausnahme für einen entfernten, unbekannten und einer fremden Kette zugehörigen Cursor. Der gezielte
  Gegenadapter setzt den fehlenden Cursor dem Kettenanfang gleich und färbt den Fall.
- **Was ging anders als geplant:** Die Audit-Dokumentation wurde nach den Änderungen aus `slice-187` ergänzt.
- **Nachweis:** `make gates` und die drei Durchstiche endeten auf `cc290c57` mit Exit 0.
  [Review](../../../reviews/2026-12-08-slice-242-code-review.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-242-verifikation.md).
- **Steering-Loop-Eintrag:** Ein einzelner negativer Cursorfall kann verschiedene Abweisungsursachen nicht
  vergleichen. Das Orakel liest die drei neutralen Antworten in derselben Kette und kontrolliert danach ihren Stand.
- **Beobachtungs-Register:** Keine neue Beobachtung. Die im Plan benannte Grenze steht bei den Folgearbeiten.
- **Folge-Slices:** `wave-003-persistenz` trägt `PERS-CT-16` beim produktiven Speicheradapter.
  `wave-004-kern` trägt die Abbildung der Ausnahme nach der Zugangsprüfung beim Bau von `AuditQueryPort`.
- **Risiken aus §6:** Das Vertragsdouble hält die Cursorgrenze. Die Roadmap trägt die beiden produktiven Prüfungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` trägt die abgegrenzte Lücke.
`BEO-ALL/pflichtfall-widerspricht-der-zusage` trägt die Prüfung des Orakels gegen den Speichervertrag.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
