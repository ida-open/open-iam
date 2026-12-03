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

- [x] Abgleich: Eine Tabelle in der Closure-Notiz ordnet jede der zwölf Klassen einem vorhandenen Namen unter
      `docs/plan/planning/observations/BEO-ALL/` zu oder markiert sie als neu, je mit Begründung.
- [x] Register: Je Klasse liegt `evidence/slice-016.md` — im vorhandenen oder im neuen Verzeichnis `BEO-ALL/<slug>/`
      (mit `observation.md` und `state.md`, Stand `offen`); Zeilen „Vorgang“ und „Fund“ nennen die Findings des
      Reviews mit Kennung.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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

**Stand zum Trigger:** Die Bedingung in Klammern konnte nie eintreten: Jeder Plan in `in-progress/` trägt die
Vorlagenzeile zum Register in seiner DoD (acht von acht, Review F-2). Der Start ist erfolgt; der Wortlaut bleibt
stehen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Abgleich zeigt, dass Klassen zusammenfallen und der Zuschnitt der Namen eine
  Entscheidung braucht — der Punkt geht an den Menschen.
- `in-progress` → `open` (blockiert): Der Bericht zu `slice-016` ist nicht mehr lesbar — das Archiv von
  `wave-009-spec-review` fehlt.

## 5. Closure-Trigger

DoD vollständig, die zwölf Klassen sind im Register zu finden (`ls` der Verzeichnisse mit `evidence/slice-016.md`),
Review-Report und Closure-Notiz liegen vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Zwei Namen für dieselbe Klasse zählen getrennt — **Ausgang:** entfallen; der Abgleich der Klassen 1 bis 12 der Liste
  in §3 schließt es ein, die Begründungstabelle steht in §7.
- Der Eintrag erreicht 3× und wartet auf einen Ausgang — **Ausgang:** weiter offen; die nächste Closure liest ihn
  (Träger: der Lese-Schritt der nächsten Closure; Stand: keine der zwölf Klassen hat 3×).

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr. Bau, Review und diese Closure liefen als
Subagenten derselben Maschine (w2) in getrennten Kontexten; kein unabhängiger Mensch hat gebaut, gelesen oder geprüft.
**Verifikation = Review, gleiche Maschine, anderer Kontext:** Für diesen Slice gibt es keine eigene Verifikation; die
DoD verlangt keine. Das Review las Register und Plan vollständig gegen die Verifikation und den Bericht zu `slice-016`
([Report](../../../reviews/2026-12-03-slice-095.md)). Die Änderungen dieser Closure (Plan §4, §6, §7, ein Satz im Beleg
`abschliessende-liste-unvollstaendig`, drei weitere Klassen im Register) hat kein Review nachgelesen.

- **Ergebnis:** Zwölf Verzeichnisse unter `docs/plan/planning/observations/BEO-ALL/`, je `observation.md`, `state.md`
  (`offen`) und `evidence/slice-016.md`. Das Register führt damit alle fünfzehn Klassen des Reviews zu `slice-016`. Kein
  Produktcode, keine Spec-Datei, keine ADR im Diff; Durchstiche entfallen. Review: 0 HIGH, 0 MEDIUM, 0 LOW, 5 INFO.
  `make gates` fuhr die Closure im eigenen Arbeitsbaum auf dem Stand des Inhalts-Commits: Exit 0, ohne Pipe gelesen.
- **Was hat funktioniert:** Der Abgleich gegen die vorhandenen Namen schnitt keine Klasse mit einer vorhandenen
  zusammen; das Review las jeden Fund gegen die Verifikation und den Bericht (16 Findings, keiner erfunden) und
  prüfte zusätzlich drei Nähen, die der Plan nicht nennt.
- **Was ging anders als geplant:**
  - F-1: §6 verwies auf „Punkte 1 und 2“; jetzt auf die Klassen 1 bis 12 der Liste in §3, Ausgang des Risikos gesetzt.
  - F-2: Der Start-Trigger in §4 konnte nie eintreten (jeder Plan trägt die Vorlagenzeile); §4 vermerkt den Stand,
    Vergangenes ist unberührt.
  - F-3: kein Handlungsbedarf; das Paar steht in der Begründungstabelle unten.
  - F-4: Der Satz „Die Verifikation las die Auflösung der LOW nicht nach“ nennt jetzt den Stand: Der Auflösungsstand der
    LOW ist nicht belegt, die Zeile von `SPEC-280` führt `ARCH-NEG-01` bis `-12` und `-14` bis `-22`, `ARCH-NEG-13`
    fehlt weiter (gelesen gegen `spec/specification.md`). Kein Link brach.
  - F-5: Die Zeile „Quelle“ ist zulässig: 62 von 351 Belegen führen sie, darunter `zusage-ohne-prueffall`; die Form legt
    die Zeilen nicht fest. Sie bleibt, weil sie die Fundstelle als auflösbaren Link trägt.
  - **Offen geblieben:** Die Aussagen der Belege hängen am Review; kein Gate liest sie.
- **Abgleich (DoD 1):** Alle zwölf Klassen sind neu. Je Paar ein Satz, warum verschieden:

  - `abschliessende-liste-unvollstaendig` gegen `abgleich-ohne-vollstaendigkeit`: dort die Suchform eines
    Plan-Abgleichs, hier eine Aufzählung in Spezifikation oder Sicht, die ein Mitglied nicht nennt.
  - `pruefumfang-kleiner-als-die-zusage` gegen `aussage-ueber-den-messumfang-hinaus`: dort reicht die Aussage eines
    Messberichts über den Aufbau hinaus, hier legt die Spezifikation ein Gate zu eng fest.
  - `randfall-einer-schwelle-ohne-ergebnis` gegen `randwert-ohne-fall`: dort hat ein Randwert keinen Test, hier legt
    die Spezifikation für einen Fall außerhalb der Eingangsgröße kein Ergebnis fest.
  - `zusage-ohne-mechanik` gegen `zugesagte-handlung-ohne-port`: dort fehlt Port oder Signatur einer Handlung, hier
    fehlt, woran ein zugesagter Fehlerfall entsteht.
  - `grenze-ohne-traeger-im-datensatz` gegen `zugesagte-grenze-als-verstellbarer-default`: dort steht die Grenze als
    Parameter mit Default, hier hat sie kein Feld im Datensatz.
  - Grenzfall `pruefumfang-kleiner-als-die-zusage` gegen `waechter-zusage-gilt-am-rand-nicht` (H-14): dort ist die
    Erkennungsform im Code eines Wächters zu eng (Name, Muster), hier das Prüfprogramm der Spezifikation; ein
    Wiederauftreten kann an zwei Stellen zählen, eine Zusammenlegung ist nicht geboten.

  Die übrigen sieben Klassen (`pflichtgate-ohne-stufe`, `pflichtfall-widerspricht-der-zusage`,
  `freigabeweg-an-der-ausnahme-vorbei`, `genehmigung-ohne-pruefbaren-nachweis`,
  `eingabe-eines-gates-ohne-integritaetspruefung`, `geprueftes-und-veroeffentlichtes-nicht-gebunden`,
  `gate-ergebnis-in-zusage-und-entscheidung-verschieden`) haben kein Paar mit gleichem Gegenstand; das Review prüfte
  `pflichtfall-widerspricht-der-zusage` gegen `gate-ergebnis-in-zusage-und-entscheidung-verschieden` (Fall gegen
  Zusage, ADR gegen Zusage) und `genehmigung-ohne-pruefbaren-nachweis` gegen `zusage-ohne-mechanik` (Verfahren der
  Genehmigung, nicht Auslöser eines Fehlerfalls).
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-095.md); keine Verifikation (siehe Vorbehalt).
- **DoD-Zeilen:** Jedes Häkchen trägt den Report, den Lauf von `make gates`, die Verzeichnisse im Register oder diese
  Notiz. Doku-Update: kein öffentlicher Vertrag berührt. Gegen `dod-sagt-ungebautes-zu` geprüft: Keine Zeile sagt zu,
  was §1 ausschließt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Ein Trigger eines Plans wird beim
  Schreiben gegen die Vorlage gelesen, die ihn erfüllen oder verhindern kann (F-2), und ein Verweis auf eine Nummer
  nennt die Liste, die er meint (F-1). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`. **Benannte
  Spec-Lücke:** keine.
- **Beobachtungs-Register (`../observations/`):** Die zwölf Klassen sind das Ergebnis des Slice, je eine Datei
  `evidence/slice-016.md`, kein Zähler gesetzt, keine hat 3× (jede steht bei 1×), alle `offen`. Aus dem Review fielen
  drei weitere Klassen an, je eine Datei `evidence/slice-095.md`, bei 1× und `offen`:
  - `BEO-ALL/verweis-auf-nummer-ohne-anker` (neu; F-1)
  - `BEO-ALL/trigger-nicht-beobachtbar` (neu; F-2)
  - `BEO-ALL/beleg-nennt-handlung-statt-stand` (neu; F-4)
  Nicht gezählt: F-3 (Grenzfall ohne Befund), F-5 (zulässige Form).
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice: keiner,
  leer erfüllt; (c) Register: die fünfzehn Verzeichnisse liegen unter `BEO-ALL/`, jedes mit seiner Datei
  `evidence/slice-016.md` bzw. `evidence/slice-095.md`.
- **Folge-Slices:** keine. **Carveouts:** keiner; kein Gate ist rot.
- **Validation:** nicht nötig; kein Code, kein Wert für End-Nutzer.
- **Risiken aus §6:** (1) Zwei Namen für dieselbe Klasse zählen getrennt: **entfallen**; der Abgleich oben fand kein
  zusammenfallendes Paar, der Grenzfall `pruefumfang-kleiner-als-die-zusage` zu `waechter-zusage-gilt-am-rand-nicht`
  steht in der Tabelle. (2) Ein Eintrag erreicht 3× und wartet auf einen Ausgang: **weiter offen**; Träger ist der
  Lese-Schritt der nächsten Closure, Stand: keine der zwölf Klassen hat 3×. Eingetreten ist keines; die Rückführungen
  aus §4 sind nicht eingetreten.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` (Vorgang `slice-016` liegt) und
`BEO-ALL/regel-verweist-auf-fehlende-zuordnung` gehören zu den drei vorhandenen Klassen; der Slice berührt sie
nicht.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
