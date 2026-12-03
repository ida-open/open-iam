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

**Berührte Spec-Stellen:** `SPEC-312` Nr. 2 · `SPEC-314` Nr. 4 a) · `SPEC-359` Nr. 7 a) · `SPEC-363` Nr. 8 ·
`SPEC-361` Nr. 2 · `SPEC-125` h) · `SPEC-308` Nr. 3 d) · `SPEC-224` Nr. 3 (die drei letzten nur mit einem
Pflichtfall; `SPEC-361` Nr. 2 mit einer Klarstellung) · `IDN-E2E-015` · `IDN-E2E-051` · `IDN-E2E-052` · `QUE-E2E-051`
· `QUE-E2E-052` · `BES-E2E-051` · `BES-E2E-052` · `GOV-E2E-051` bis `GOV-E2E-053` · `ARC-109` · `ARC-111`

**Verantwortlich:** w2 (Claude Code), Zweig slice-094

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zu jedem der zehn MEDIUM, der beiden LOW und der beiden INFO des Reviews zu `slice-014`, die kein Slice
trägt, steht eine Antwort: eine Fassung in der Spezifikation, ein Pflichtfall, „weiter offen, Träger
Operator-Entscheidung“ (eine Lesart-Frage mit Kennung und Trigger) oder die Feststellung, dass der Befund entfällt.
M-3 ist ein Widerspruch zu [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten): Für
eine Kampagne mit einer Dienstidentität als Prüfendem verlangt das Lastenheft eine
Zugriffsverweigerungs-Fehlerkennung, `SPEC-312` Nr. 2 a) und `IDN-E2E-015` lieferten `CAMPAIGN_INVALID`. Nach der
Konfliktregel gilt das Lastenheft; die Spezifikation wird angeglichen.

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
  wäre eine neue Zusage über das Lastenheft hinaus; der Slice schreibt für beide höchstens den Ausgang „weiter
  offen, Träger Operator-Entscheidung“ (Lesart-Frage) oder „entfällt“, nie die Funktion.
- H-1 bis H-4 des Reviews — behoben oder getragen (H-4 von `slice-009`).
- Die ungelesenen Teile des Gebiets (V-5 der Verifikation) — sie stehen bei der Entscheidung des Menschen E4 der
  Inventur `docs/reviews/2026-12-03-nacharbeit-inventur.md`, nicht bei diesem Slice.

## 2. Definition of Done

- [x] Punkt 1, Festlegungen: M-1 (Austritt bei abgewiesenem Datensatz, `SPEC-359` Nr. 7 a)), M-2 (Maskierung des
      Namens, `SPEC-363` Nr. 8) und M-3 (`SPEC-312` Nr. 2 d) und `IDN-E2E-015` gleich
      [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)) haben je eine Fassung; L-2
      (Reihenfolge der Buchstaben in `SPEC-312` Nr. 2) bekommt Fassung oder Ausgang „entfällt“. Beleg: `SPEC-359` Nr. 7
      a) (1), `SPEC-363` Nr. 8, `SPEC-312` Nr. 2 d) und `SPEC-314` Nr. 4 a), Buchstaben a) bis d) in Dateifolge.
- [x] Punkt 2, Pflichtfälle: M-4 bis M-9 haben je einen Pflichtfall (Lesen von Bericht, Export und Kampagnenbericht;
      Maskierung des Bestandsberichts; Zurückhalten bei nicht bestimmbarem Vorteil; Löschen der Begründungen;
      Freigabe gleichzeitig mit Zuweisung; Befehle bei fälligem Austritt), jeder mit Verweis auf die Anforderung des
      Kriteriums. Beleg: `GOV-E2E-051` (M-4), `BES-E2E-052` (M-5), `QUE-E2E-052` (M-6), `GOV-E2E-052` (M-7),
      `GOV-E2E-053` (M-8), `IDN-E2E-051` (M-9); dazu `QUE-E2E-051` (M-1), `BES-E2E-051` (M-2) und `IDN-E2E-052`
      (Vorrang zu M-3).
- [ ] Punkt 3, übrige Befunde: M-10, I-1, I-2 und L-1 haben je einen Ausgang (Fassung · weiter offen, Träger
      Operator-Entscheidung · entfällt) mit Begründung in der Closure-Notiz. Beleg: die Zeilen „Ausgang je Befund“ in
      §7, sobald die Closure-Notiz sie trägt (jetzt Entwurf, daher nicht gehakt).
- [x] `make gates` grün. Beleg: Lauf im Worktree nach dem letzten Spec-Stand, Exit 0.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: `docs/user/zugriffe-verwalten.md`, Abschnitt
      zum Anlegen einer Kampagne.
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
| `spec/specification.md` (`SPEC-359`, `SPEC-363`, `SPEC-312`, `SPEC-314`) | update | Punkt 1: M-1, M-2, M-3, L-2 |
| `spec/specification.md` (Pflichtfall-Reihen) | update | Punkt 2: M-4 bis M-9 in `IDN-`, `GOV-`, `BES-`, `QUE-E2E` |
| `spec/specification.md`, `spec/architecture.md` | update | Punkt 3: L-1 (Diagramm), Sequenztext zu M-3, Zuordnungstabelle der Pflichtfälle |
| `docs/user/zugriffe-verwalten.md` | update | M-3: Fehlerkennung beim Anlegen einer Kampagne |
| `docs/plan/planning/in-progress/roadmap.md` | update | Punkt 3: Drift-Zeile zu `LF-094-1` bis `LF-094-4` mit Trigger |

## 4. Trigger

**Start** (`next` → `in-progress`): Der Mensch hat M-3 nicht zum Change Request an
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) gemacht (beobachtbar: keine
offene Änderung an `spec/lastenheft.md` zu
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) und keine Rückfrage dazu offen),
und `slice-076` liegt nicht in `in-progress/`, weil es dieselben Abschnitte (`SPEC-224`, `SPEC-308`, `SPEC-311`,
`SPEC-312`, `SPEC-363`) verlinkt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehr als drei Liefer-Punkte werden nötig, etwa weil M-10 oder I-2 eine neue
  Zusage verlangt — der Punkt wird eine Lesart-Frage mit Kennung und Trigger (Ausgang
  „weiter offen, Träger Operator-Entscheidung“) oder ein eigener Slice nach `open/`, wenn die Antwort des Menschen
  Arbeit verlangt.
- `in-progress` → `open` (blockiert): Der Mensch will M-3 über das Lastenheft lösen — Punkt 1 wartet auf den Change
  Request.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

**Lesarten** (dem Lastenheft am nächsten; die Spezifikation trägt sie als „Lesart der Spezifikation“ oder als
Festlegung, nichts darüber hinaus):

- **M-3:** Die „eindeutige Zugriffsverweigerungs-Fehlerkennung“ von
  [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) ist `ACCESS_DENIED`, die
  Fehlerkennung, die dieselbe Anforderung für jede andere Handlung des Principals mit Dienstidentität nennt.
  **Vorrang** (Review F-1, F-12; das Lastenheft ordnet die Prüfungen nicht): Eingaben (`CAMPAIGN_INVALID`), dann die
  Selbstbenennung (`SELF_APPOINTMENT_REJECTED`), dann die Dienstidentität (`ACCESS_DENIED`), dann die Erlaubnis der
  Policy. Die verantwortete Dienstidentität ist nach
  [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) c) dieselbe Person wie der
  Anlegende; die Selbstbenennung ist die speziellere Abweisung und hatte den Code schon vor dieser Änderung
  (`SPEC-348` Nr. 10, `SEC-50`). `IDN-E2E-052` legt die Reihenfolge fest.
- **M-1:** [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c)
  nennt als Ausnahme von der Abweisung allein die Validierungsregel; jede andere Abweisung (Wert, Pflichtattribut,
  `@Unique`, Austritt vor Eintritt, Verweis, Konflikt) wendet kein Austrittsdatum an. Die Stelle steht in `SPEC-359`
  Nr. 7 a), nicht in `SPEC-461` Nr. 3 d), auf die der Befund nur zeigt. **Folge** (Review I-1), als akzeptiertes
  Negativ benannt: Das Austrittsdatum in einem aus anderem Grund abgewiesenen Datensatz bleibt ohne Wirkung und ist
  allein als `REJECTED` mit seinem Grund im Bericht sichtbar; die Identität bleibt aktiv, bis ein Datensatz zulässig
  ist. Grund: Das Lastenheft nennt allein die Validierungsregel, und eine weitere Ausnahme wäre eine Änderung des
  Lastenhefts. Re-Evaluierungs-Trigger: ein Betreiber meldet eine Identität, die wegen eines abgewiesenen Datensatzes
  nicht austrat; dann steht die Frage an den Operator, ob die Ausnahme weiter reichen soll.
- **M-2** (Review F-2, F-9): Die Spezifikation folgt dem Wortlaut von
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e):
  Kontoname und Distinguished Name stehen im Klartext, auch beim Lesen ohne Leserecht; maskiert sind die übrigen
  Felder aus pseudonymisierten Attributen und der Abgleichswert. Die Gegenlesart steht allein in `LF-094-1`.

**Lesart-Fragen** (ohne Änderung des Lastenhefts nicht zu entscheiden; die Spezifikation nimmt keine vorweg):

- `LF-094-1` (M-2): Soll ein Kontoname oder Distinguished Name, den die Abbildung aus einem pseudonymisierten Attribut
  füllt, maskiert sein, auch beim Lesen ohne Leserecht an diesem Attribut (Gegenlesart zur wörtlichen Ausnahme;
  Datenschutz nach [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute))?
  Die Spezifikation hat den Klartext (`SPEC-363` Nr. 8, `BES-E2E-051`, `BES-E2E-052`).
- `LF-094-2` (I-1): Gehören Zugriffe aus Zugriffsangeboten zu „neue Zuweisungen und Verlängerungen“ in
  [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b)? Die Spezifikation sagt
  nichts; die Zugriffsschranke prüft es nicht.
- `LF-094-3` (M-10): Soll es einen Widerruf einer Ausnahme der Funktionstrennung geben? Heute nicht
  (`SPEC-311` Nr. 4 c)); das wäre eine neue Zusage.
- `LF-094-4` (I-2): Soll es einen Abbruch eines Laufs einer führenden Quelle geben? Heute allein die Sperre des
  Mandanten (`SPEC-359` Nr. 8); das wäre eine neue Zusage.

**Ausgang je Frage:** weiter offen, Träger Operator-Entscheidung (Lesart-Frage `LF-094-n`, Trigger: die Antwort des
Operators; bei abweichender Lesart folgt ein Slice der Lastenheft-Änderung ab `slice-134`). Die Drift-Zeile der
Roadmap trägt die Kennungen mit dem Trigger.

**Risiken des Slice:**

- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure. Stand
  nach dem Review: Die Fassung zu M-3 hat den Vorrang gegen `SPEC-348` Nr. 10 geöffnet (F-1), nachgezogen in
  `SPEC-312` Nr. 2 d), `SPEC-314` Nr. 4 a), der Sicht und `IDN-E2E-052`. Davor:
  Die Fassung zu M-3 ändert den Code im Audit (`reasonCode` `ACCESS_DENIED`), die zu M-1 setzt „Austritt“ gegen
  `HELD_BACK` und `EXIT_APPLIED`; beides ist in den neuen Fällen geprüft, das Review liest sie gegen.
- Die Stellen überschneiden sich mit `slice-009` (`SPEC-224`, `SPEC-361`), `slice-060` und `slice-089` (`SPEC-308`)
  sowie `slice-062` (`SPEC-461`) — **Ausgang:** bei Closure; läuft einer davon, liest der spätere den Stand des
  früheren.
- Die Fälle tragen Nummern ab 051 je Präfix (`GOV-E2E-051`, `IDN-E2E-051`, `QUE-E2E-051`, `BES-E2E-051`): Das ist
  der Nummernblock 051 bis 055, den dieser Lauf neben anderen parallelen Läufen führt, kein Sprung in der Zählung;
  die Lücke zu 043 bzw. 017 ist gewollt (Review I-2) — **Ausgang:** entfallen, mit dieser Erklärung.
- Die Umordnung der Buchstaben in `SPEC-312` Nr. 2 (L-2) bricht Verweise „Nr. 2 b)“ — **Ausgang:** entfallen; die
  Buchstaben bleiben, allein ihre Reihenfolge im Text wechselte, und `make docs-check-host` ist grün.

## 7. Closure-Notiz

- **Ausgang je Befund (Entwurf, gilt mit der Closure):** M-1 Fassung (`SPEC-359` Nr. 7 a), `QUE-E2E-051`) · M-2
  Fassung nach dem Wortlaut (`SPEC-363` Nr. 8, `BES-E2E-051`); Gegenlesart `LF-094-1` · M-3 Fassung (`SPEC-312` Nr. 2
  d), `SPEC-314` Nr. 4 a), `IDN-E2E-015`, `IDN-E2E-052`) · M-4 `GOV-E2E-051` · M-5 `BES-E2E-052` · M-6 `QUE-E2E-052`
  · M-7 `GOV-E2E-052` · M-8 `GOV-E2E-053` · M-9 `IDN-E2E-051` · M-10 Lesart-Frage `LF-094-3`: keine zugesagte
  Eigenschaft verlangt einen Widerruf, er wäre eine neue Zusage · I-1 Lesart-Frage `LF-094-2`: das Lastenheft nennt
  Zugriffe nicht · I-2 Lesart-Frage `LF-094-4`: wie M-10 · L-1 Fassung (Diagramm zum Lebenszyklus nennt `ARC-109` und
  `ARC-111`) · L-2 Fassung (Buchstaben in der Folge a) bis d)).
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
