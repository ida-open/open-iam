# Slice slice-094: Spec-Lücken aus dem Review der Identitäten und Governance

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt).

**Berührte Spec-Stellen:** `SPEC-312` Nr. 2 a) · `SPEC-363` Nr. 8 · `SPEC-461` Nr. 3 d) · `SPEC-361` Nr. 2 ·
`SPEC-125` h) · `SPEC-308` Nr. 3 d) · `SPEC-224` Nr. 3 · `SPEC-311` Nr. 4 c) · `IDN-E2E-015` · `ARC-109` · `ARC-111`

**Verantwortlich:** w2 (Claude Code), Zweig slice-094

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zu jedem der zehn MEDIUM, der beiden LOW und der beiden INFO des Reviews zu `slice-014`, die kein Slice
trägt, steht eine Antwort: eine Fassung in der Spezifikation, ein Pflichtfall, ein eigener Slice in `open/` oder die
Feststellung, dass der Befund entfällt. M-3 ist ein Widerspruch zu
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten): Für eine Kampagne mit einer
Dienstidentität als Prüfendem verlangt das Lastenheft eine Zugriffsverweigerungs-Fehlerkennung, `SPEC-312` Nr. 2 a)
und `IDN-E2E-015` liefern `CAMPAIGN_INVALID`. Nach der Konfliktregel gilt das Lastenheft; die Spezifikation wird
angeglichen.

Befunde: Verifikation `slice-014` V-6 mit M-1 bis M-10, L-1, L-2, I-1 und I-2 des Reviews zu `slice-014` (Bericht im
Archiv von `wave-009-spec-review`: `unzip -p docs/plan/planning/done/wave-009-spec-review/archive.zip
docs/reviews/2026-11-30-slice-014.md`). Ausgang je Befund: eine Zeile in der Closure-Notiz dieses Slice. Der
Zuschnitt nach Lieferwert: Punkt 1 die Festlegungen, Punkt 2 die Pflichtfälle, Punkt 3 die Befunde, die eine neue
Zusage berühren oder keine Fassung brauchen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung von [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) zu M-3 — das
  wäre ein Change Request mit Version-Bump und die Entscheidung des Menschen. Will der Mensch das Lastenheft ändern,
  entfällt dieser Teil von Punkt 1 und geht zurück an ihn; ohne Gegenwort gleicht die Spezifikation an.
- Der Bau eines Widerrufs der Ausnahme der Funktionstrennung (M-10) und eines Abbruchs eines Laufs (I-2) — beides
  wäre eine neue Zusage über das Lastenheft hinaus; der Slice schreibt für beide höchstens den Ausgang „eigener
  Slice in `open/`“ oder „entfällt“, nie die Funktion.
- H-1 bis H-4 des Reviews — behoben oder getragen (H-4 von `slice-009`).
- Die ungelesenen Teile des Gebiets (V-5 der Verifikation) — sie stehen bei der Entscheidung des Menschen E4 der
  Inventur `docs/reviews/2026-12-03-nacharbeit-inventur.md`, nicht bei diesem Slice.

## 2. Definition of Done

- [ ] Punkt 1, Festlegungen: M-1 (Austritt bei abgewiesenem Datensatz, `SPEC-461` Nr. 3 d)), M-2 (Maskierung des
      Namens, `SPEC-363` Nr. 8) und M-3 (`SPEC-312` Nr. 2 a) und `IDN-E2E-015` gleich
      [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)) haben je eine Fassung; L-2
      (Reihenfolge der Buchstaben in `SPEC-312` Nr. 2) bekommt Fassung oder Ausgang „entfällt“.
- [ ] Punkt 2, Pflichtfälle: M-4 bis M-9 haben je einen Pflichtfall (Lesen von Bericht, Export und Kampagnenbericht;
      Maskierung des Bestandsberichts; Zurückhalten bei nicht bestimmbarem Vorteil; Löschen der Begründungen;
      Freigabe gleichzeitig mit Zuweisung; Befehle bei fälligem Austritt), jeder mit Verweis auf die Anforderung des
      Kriteriums.
- [ ] Punkt 3, übrige Befunde: M-10, I-1, I-2 und L-1 haben je einen Ausgang (Fassung · eigener Slice in `open/` ·
      entfällt) mit Begründung in der Closure-Notiz.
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
| `spec/specification.md` (`SPEC-461`, `SPEC-363`, `SPEC-312`) | update | Punkt 1: M-1, M-2, M-3, L-2 |
| `spec/specification.md` (Pflichtfall-Reihen) | update | Punkt 2: M-4 bis M-9 in `IDN-`, `GOV-`, `BES-`, `QUE-E2E` |
| `spec/specification.md`, `spec/architecture.md` | update | Punkt 3: soweit ein Befund eine Fassung bekommt |
| `docs/plan/planning/open/` | neu | Punkt 3: ein Slice je Befund mit Ausgang „eigener Slice“ |

## 4. Trigger

**Start** (`next` → `in-progress`): Der Mensch hat M-3 nicht zum Change Request an
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) gemacht (beobachtbar: keine
offene Änderung an `spec/lastenheft.md` zu
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) und keine Rückfrage dazu offen),
und `slice-076` liegt nicht in `in-progress/`, weil es dieselben Abschnitte (`SPEC-224`, `SPEC-308`, `SPEC-311`,
`SPEC-312`, `SPEC-363`) verlinkt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehr als drei Liefer-Punkte werden nötig, etwa weil M-10 oder I-2 eine neue
  Zusage verlangt — der Punkt geht als eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Der Mensch will M-3 über das Lastenheft lösen — Punkt 1 wartet auf den Change
  Request.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure.
- Die Stellen überschneiden sich mit `slice-009` (`SPEC-224`, `SPEC-361`), `slice-060` und `slice-089` (`SPEC-308`)
  sowie `slice-062` (`SPEC-461`) — **Ausgang:** bei Closure; läuft einer davon, liest der spätere den Stand des
  früheren.
- Die Umordnung der Buchstaben in `SPEC-312` Nr. 2 (L-2) bricht Verweise „Nr. 2 b)“ — **Ausgang:** bei Closure;
  `make docs-check` und eine Suche nach den Verweisen vorher.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
