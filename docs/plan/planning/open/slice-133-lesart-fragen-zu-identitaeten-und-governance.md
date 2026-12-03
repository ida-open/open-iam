# Slice slice-133: Lesart-Fragen zu Identitäten und Governance

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen).

**Berührte Spec-Stellen:** `SPEC-363` Nr. 8 · `SPEC-338` · `SPEC-424` Nr. 2 · `SPEC-311` Nr. 4 c) · `SPEC-359` Nr. 8

**Verantwortlich:** —

**Autor:** Claude Code (Architect). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar.

**Ziel:** Vier Fragen, die das Lastenheft nicht beantwortet und die die Spezifikation nicht ohne Lastenheft-Änderung
entscheidet, tragen eine Antwort des Menschen: bestätigt die Lesart der Spezifikation, oder ein Change Request an das
Lastenheft mit Version-Bump.

Die Fragen kommen aus dem Review zu `slice-014` (Befunde M-2, M-10, I-1, I-2). Sie stehen hier gemeinsam, weil jede
dieselbe Entscheidung verlangt (Lastenheft ändern oder die Lesart bestätigen) und keine für sich einen Slice trägt.

- **LF-094-1** (M-2):
  [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
  e) nimmt Kontonamen von der Maskierung aus und verlangt sie für Werte, die die Abbildung aus pseudonymisierten
  Attributen füllt. Lesart der Spezifikation: Ein Kontoname, den die Abbildung aus einem pseudonymisierten Attribut
  füllt, ist maskiert. Die Gegenlesart: Der Kontoname steht immer im Klartext.
- **LF-094-2** (I-1): [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) weist
  „neue Zuweisungen und Verlängerungen“ einer Dienstidentität ohne wirksame Verantwortliche ab. Ob ein neuer Zugriff aus
  einem Zugriffsangebot dazugehört, sagt das Lastenheft nicht; die Zugriffsschranke prüft es heute nicht.
- **LF-094-3** (M-10): Eine Ausnahme der Funktionstrennung lässt sich bis zu ihrem Ende (höchstens 90 Tage) nicht
  widerrufen ([LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c) nennt das Ende, keinen
  Widerruf). Ob es einen Widerruf geben soll, ist eine neue Zusage.
- **LF-094-4** (I-2): Einen Lauf einer führenden Quelle bricht allein die Sperre des Mandanten ab
  ([LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) nennt keinen
  Abbruch). Ob es einen Abbruch geben soll, ist eine neue Zusage.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Bau eines Widerrufs oder eines Abbruchs — beides wäre Code zu einer Zusage, die das Lastenheft nicht trägt;
  erst die Antwort zu `LF-094-3` und `LF-094-4` macht daraus einen Slice.
- Eine Änderung des Lastenhefts ohne die Antwort des Menschen — sie wäre ein Change Request mit Version-Bump und
  seine Entscheidung.

## 2. Definition of Done

- [ ] Je `LF-094-1` bis `LF-094-4` steht die Antwort des Menschen fest: Lesart bestätigt oder Change Request am
      Lastenheft; bei einem Change Request folgt die Spezifikation in einer eigenen, reviewten Änderung.
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | update (nur nach Antwort) | Change Request mit Version-Bump |
| `spec/specification.md` | update | Lesart bestätigt: Satz der Spezifikation bleibt; sonst Angleichung |

## 4. Trigger

**Start** (`open` → `next`): Der Mensch hat zu mindestens einer der vier Fragen geantwortet oder legt eine Änderung
des Lastenhefts vor.

**Rückführungen:**

- `in-progress` → `open`: Eine Antwort fehlt, die der nächste Schritt braucht.

## 5. Closure-Trigger

DoD vollständig, und je Frage steht die Antwort in der Closure-Notiz.

## 6. Risiken und offene Punkte

- Eine Lesart der Spezifikation gilt ohne Antwort weiter und wird zur stillen Zusage. — **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`.

**Vorgelagert — offene Beobachtungen sichten:** keine, die diesen Gegenstand treffen.

Alle berührten Sub-Areas GF.
