# Slice slice-095: Finding-Klassen aus dem Review zu slice-016 im Register

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) (Gebiet des
Reviews zu `slice-016`: Lieferung und Nachweis).

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-095`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die zwölf Finding-Klassen des Reviews zu `slice-016`, die das Beobachtungs-Register nicht führt, stehen
dort — als eigenes Verzeichnis oder als weitere Datei einer vorhandenen Beobachtung, nach Abgleich mit den
vorhandenen Namen. Heute stehen drei von fünfzehn Klassen im Register; die übrigen beginnen bei einem
Wiederauftreten wieder bei null.

Befunde: Verifikation `slice-016` V-2. Die zwölf Klassen: Abschließende Liste unvollständig · Prüfumfang eines Gates
kleiner als die Zusage · Pflichtgate ohne Stufe · Pflichtfall widerspricht der Zusage · Randfall einer Schwelle ohne
Ergebnis · Freigabeweg an der Ausnahme vorbei · Genehmigung ohne prüfbaren Nachweis · Zugesagte Grenze ohne Träger
im Datensatz · Eingabe eines Gates ohne Integritätsprüfung · Geprüftes und Veröffentlichtes nicht gebunden · Zusage
ohne Mechanik · Gate-Ergebnis in Zusage und Entscheidung verschieden. Ausgang je Klasse: ein Eintrag im Register.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Klassen aus der Verifikation zu `slice-003` (Z-08 der Inventur
  `docs/reviews/2026-12-03-nacharbeit-inventur.md`) — ein anderer Vorgang mit eigenem
  Beleg `evidence/slice-003.md`; decken sich Namen, legt der zuerst laufende das Verzeichnis an, der zweite ergänzt.
- Das Zuweisen eines Ausgangs (`verkörpert`, `geplant`, `gestrichen`) bei Erreichen von 3× — das ist der
  Lese-Schritt der Welle- bzw. Slice-Closure; hier wird gezählt, nicht entschieden.
- Eine Regel im Reviewer-Leitfaden zu einer Klasse — sie entsteht aus dem Auslöser ab 3×, nicht aus diesem Slice.
- Die Befunde selbst (H-1 bis H-14 des Reviews) — behoben oder von `slice-031` getragen.

## 2. Definition of Done

- [ ] Abgleich: Eine Tabelle in der Closure-Notiz ordnet jede der zwölf Klassen einem vorhandenen Namen unter
      `docs/plan/planning/observations/BEO-ALL/` zu oder markiert sie als neu, je mit Begründung.
- [ ] Register: Je Klasse liegt `evidence/slice-016.md` — im vorhandenen oder im neuen Verzeichnis `BEO-ALL/<slug>/`
      (mit `observation.md` und `state.md`, Stand `offen`); Zeilen „Vorgang“ und „Fund“ nennen die Findings des
      Reviews mit Kennung.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `BEO-ALL/<slug>/` für die zwölf Slugs unten | neu | je Klasse: `observation.md`, `state.md` |
| `BEO-ALL/<slug>/evidence/slice-016.md` | neu | Beleg je Klasse, ein Vorgang zählt einmal |

Die zwölf Klassen sind alle neu; keine deckt sich mit einem vorhandenen Namen. Die Verzeichnisse unter `BEO-ALL/`:

1. `abschliessende-liste-unvollstaendig`
2. `pruefumfang-kleiner-als-die-zusage`
3. `pflichtgate-ohne-stufe`
4. `pflichtfall-widerspricht-der-zusage`
5. `randfall-einer-schwelle-ohne-ergebnis`
6. `freigabeweg-an-der-ausnahme-vorbei`
7. `genehmigung-ohne-pruefbaren-nachweis`
8. `grenze-ohne-traeger-im-datensatz`
9. `eingabe-eines-gates-ohne-integritaetspruefung`
10. `geprueftes-und-veroeffentlichtes-nicht-gebunden`
11. `zusage-ohne-mechanik`
12. `gate-ergebnis-in-zusage-und-entscheidung-verschieden`

Gelesen wurden: Verifikation `slice-016` (V-2, P9), der Bericht des Reviews zu `slice-016` aus dem Archiv von
`wave-009-spec-review` und die vorhandenen Verzeichnisse unter `BEO-ALL/`.

## 4. Trigger

**Start** (`next` → `in-progress`): Keine Closure eines anderen Slice schreibt gerade in
`docs/plan/planning/observations/BEO-ALL/` (beobachtbar: kein Slice in `in-progress/` nennt das Register in seiner
DoD), damit Namen und Zähler nicht während des Abgleichs wechseln.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Abgleich zeigt, dass Klassen zusammenfallen und der Zuschnitt der Namen eine
  Entscheidung braucht — der Punkt geht an den Menschen.
- `in-progress` → `open` (blockiert): Der Bericht zu `slice-016` ist nicht mehr lesbar — das Archiv von
  `wave-009-spec-review` fehlt.

## 5. Closure-Trigger

DoD vollständig, die zwölf Klassen sind im Register zu finden (`ls` der Verzeichnisse mit `evidence/slice-016.md`),
Review-Report und Closure-Notiz liegen vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Zwei Namen für dieselbe Klasse zählen getrennt — **Ausgang:** bei Closure; der Abgleich der Punkte 1 und 2
  schließt es ein.
- Der Eintrag erreicht 3× und wartet auf einen Ausgang — **Ausgang:** weiter offen; die nächste Closure liest ihn.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` (Vorgang `slice-016` liegt) und
`BEO-ALL/regel-verweist-auf-fehlende-zuordnung` gehören zu den drei vorhandenen Klassen; der Slice berührt sie
nicht.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
