# Slice slice-011-review-leitfaden-spec: Reviewer-Leitfaden für die Prüfung der Spec

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-009-spec-review.

**Bezug:** —

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Reviewer-Leitfaden regelt die Prüfung bestehender Spec-Dokumente, sodass jeder Review-Slice der Welle
gleich prüft und gleich endet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/` — Gegenstand der Review-Slices.
- Änderungen an `AGENTS.md` und am Regelwerk — die Regeln gelten für Reviews der Spec, nicht für jede Arbeit.
- Änderungen an den bestehenden Prüfregeln für Code — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Leitfaden nennt als Eingang eines Spec-Reviews ein Gebiet aus Anforderungen samt zugeordneten Stellen statt
      eines Diffs und die drei Prüffragen (Widerspruch zwischen den Dokumenten, mehr versprochen als belegt, im
      Lastenheft keine Zusage), als neue Version des Leitfadens.
- [x] Der Leitfaden nennt das Ende: ein Review je Gebiet, HIGH behoben, MEDIUM behoben oder begründet verschoben,
      Nachschau allein der behobenen Stellen, Befunde außerhalb des Gebiets an den zuständigen Slice.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`, falls eine Korrektur ein dort beschriebenes Verhalten berührt.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.harness/skills/reviewer.md` | update | neue Version mit Eingang, Prüffragen und Ende eines Spec-Reviews |
| `docs/plan/planning/` (wave-009, slice-012 bis slice-017) | update | Korrektur der Pläne aus dem Review: Ablage der Nachschau, verschobene MEDIUM, kein Teilen im laufenden Slice |
| `harness/conventions.md`, `harness/conventions/MR-005-spec-review.md` | neu / update | Adaption für die vierte Review-Art |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle ist gestartet (Trigger der Welle erfüllt).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Leitfaden braucht mehr als die beiden Punkte aus §2.
- `in-progress` → `open` (blockiert — Carveout?): Die neue Version verlangt eine Änderung außerhalb des Leitfadens,
  die nicht
  freigegeben ist.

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

- Der Leitfaden hat den Status `Accepted`; die neue Version braucht die Freigabe des Nutzers. — **Ausgang:** entfallen:
  Die Freigabe liegt vor (2026-11-29).
- Das Regelwerk kennt Reviews von Plan, Entwurf und Code, nicht von Bestandsdokumenten; die Prüfung
  weicht davon ab und ist im Leitfaden als solche zu benennen. — **Ausgang:**
  entfallen: Leitfaden und `MR-005` nennen die Abweichung.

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

- **Was hat funktioniert:** Die Reviewer-Rolle fand in 44 Zeilen zwei HIGH, darunter ungeprüfte Teile der Spec. Ein
  Review und eine Nachschau reichten; `docs/user/` ist nicht berührt.
- **Was ging anders als geplant:** Drei Befunde hatten ihre Ursache in den Plänen; slice-012 bis slice-017 und die
  Welle wurden geändert. `MR-005` kam hinzu. Den Befund N-1 der Nachschau hat nach der Korrektur kein Reviewer
  geprüft; die Verifikation hat die Mehrdeutigkeit am Text als behoben gelesen. `MR-005` hat kein Review gesehen. Nach
  der Verifikation ist im Leitfaden eine überlange Zeile umbrochen.
- **Freigaben des Nutzers (2026-11-29 und 2026-11-30):** neue Version des Leitfadens, Änderungen an den Plänen von
  slice-012 bis slice-017 und an der Welle, `MR-005`.
- **Steering-Loop-Eintrag:** Reviewer-Leitfaden ergänzt um die Prüfung bestehender Spec-Dokumente. Benannte
  Spec-Lücke: `SPEC-280` ordnet der Sicht keine Stelle und 29 Abschnitten der Spezifikation keine Kennung zu;
  slice-017 prüft sie.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/ausnahme-ohne-rang-hebt-pruefkriterium-auf` und
  `BEO-ALL/regel-verweist-auf-fehlende-zuordnung` neu angelegt, je mit `evidence/slice-011.md` (je 1×).
- **Folge-Slices:** keine.
- **Risiken aus §6:** beide entfallen.
- **Offen:** aus den Berichten die LOW F-10 und N-2 bis N-5. Der Leitfaden nimmt den Gegenstand eines offenen Slice
  außerhalb der Welle auch bei still ausfallender Schutzwirkung aus; das Baseline-Regelwerk nimmt allein per ADR
  Angenommenes aus. Ein HIGH außerhalb eines Gebiets kann an einen Slice ohne Welle gehen, während die Welle kein
  offenes HIGH zulässt. `MR-005` und der Abschnitt des Leitfadens enden gemeinsam mit der Entscheidung der
  Welle-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
