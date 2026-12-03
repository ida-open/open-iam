# Slice slice-096: Anwenderdoku: eigene Policy, Teilweise ausgeführt und refint

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** — (Anwenderdoku; gelesen, nicht geändert: `SPEC-144` Nr. 8 a))

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-096`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Drei Stellen der Anwenderdoku sagen, was Spezifikation und Beleg tragen. X-1: Die Anleitung
`docs/user/autorisierung-einrichten.md` nennt nicht, dass die Verarbeitung mit eigener Policy auslösenden Personen
Rechte geben kann ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), g)). N-L-3: „vergibt
er in keinem Ziel neue Rechte“ in `docs/user/ziele-und-quellen.md`, Abschnitt „Teilweise ausgeführt“, liest sich als
Wirkung über Aufträge anderer Ziele; gemeint ist jede Zielart. N-M-10: `docs/user/betrieb-rechte-im-ziel.md`
verlangt das Overlay `refint` auf „jeder Datenbank“, der Beleg misst eine zweite Datenbank nicht.

Befunde: Verifikation `slice-017` V-3 (X-1 des Reviews zu `slice-017`); Verifikation `slice-031` N-L-3 und N-M-10
der Nachschau zu `slice-031`. Ausgang je Befund: eine Zeile in der Closure-Notiz dieses Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Fassung der Spezifikation zu `refint` und zur zweiten Datenbank (`SPEC-144` Nr. 8 a)) — der Beleg und
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) führen die zweite Datenbank als nicht
  gemessen; die Anleitung folgt dem Beleg, die Spezifikation bleibt unberührt.
- Eine Messung mit zwei Datenbanken — ein anderer Vorgang mit Testinstanz; sie würde die Zusage erst tragen.
- Die Abschnitte von `betrieb-rechte-im-ziel.md`, die `slice-100` (Schritt 3) und `slice-006` (Betreiberpflichten)
  ändern — eigene Gegenstände.
- Die übrigen Zeilen der Abschnitte „Was dann fehlt“ und „Teilweise ausgeführt“ — nur die genannten Sätze.

## 2. Definition of Done

- [x] X-1: `autorisierung-einrichten.md` nennt an der Stelle „Was dann fehlt“ der eigenen Policy, dass die Rechte
      der auslösenden Personen von der Policy abhängen, und was der Betreiber dazu prüft; der Satz „bei den
      Änderungen eines Principals, für Rechte wie für Konten und Zuordnungen“ trägt die Aussage nach
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), g).
- [x] N-L-3: „Teilweise ausgeführt“ sagt je Zielart, dass der Auftrag in diesem Ziel keine neuen Rechte vergibt,
      wenn ein Entzug scheitert, und nichts über Aufträge anderer Ziele.
- [x] N-M-10: Schritt 2 zu `refint` nennt, dass der Beleg nur Gruppen derselben Datenbank misst; für Gruppen in
      einer anderen Datenbank steht „nicht gemessen“, und die Prüfschritte sagen, was der Betreiber selbst prüft.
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
| `docs/user/autorisierung-einrichten.md` | update | X-1: Rechte auslösender Personen bei eigener Policy |
| `docs/user/ziele-und-quellen.md` | update | N-L-3: Wortlaut von „Teilweise ausgeführt“ |
| `docs/user/betrieb-rechte-im-ziel.md` | update | N-M-10: Schritt 2 zu `refint`, Prüfschritt |

Geändert wurden allein diese drei Dateien. Tragende Stellen: X-1 folgt
`SPEC-386` (Kopf: mit eigener Umsetzung entfällt die Prüfung der Rechte) und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); N-L-3 `SPEC-137` Nr. 11 e) („bei jedem
Ziel“); N-M-10 `SPEC-144` Nr. 8 a) (Pflicht gilt für Verweise aus jeder Datenbank, unverändert) und der Beleg zu
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (eine Datenbank gemessen).

Nach dem Review (F-1, F-2, F-3) trägt X-1 zusätzlich `SPEC-348` Nr. 11 a), d), f) („gleich welche Umsetzung“: keine
Rolle, kein Konto, keine Zuordnung, Abweisung bei einem geschützten Merkmal mit `FOUR_EYES_VIOLATION`). Die
Voraussetzung, dass eine eigene Policy Rechte aus Werten und Beziehungen ableitet, steht in der Anleitung als Bedingung
(„ableiten kann“) und nicht als Aussage über das Framework:
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) nennt Rechte aus Rollen, Beziehungen und
Bedingungen (b)) als Festlegung der ausgelieferten Umsetzung; für eine
eigene sagt das Lastenheft dazu nichts. Die Datei `autorisierung-einrichten.md` ist damit auch in „Was weiter gilt“
geändert.

## 4. Trigger

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert eine der drei Dateien (beobachtbar: `grep`
der Dateinamen über `docs/plan/planning/in-progress/`); `slice-100` und `slice-006` liegen in `open/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Aussage der Anleitung braucht die Antwort der Spezifikation (etwa zu X-1,
  welche Rechte eine eigene Policy vergeben darf) — der Punkt geht an einen Spec-Slice.
- `in-progress` → `open` (blockiert): `slice-100` ändert dieselbe Datei `betrieb-rechte-im-ziel.md` im selben
  Abschnitt — der spätere liest den Stand des früheren.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Anleitung sagt mehr, als die Spezifikation trägt (`BEO-ALL/aussage-ueber-den-messumfang-hinaus`) —
  **Ausgang:** bei Closure; jede neue Aussage nennt ihre Fundstelle in der Spezifikation oder im Beleg.
- Die Anleitung zu X-1 nennt die Rechte der auslösenden Personen anders als `SPEC-126` — **Ausgang:** bei Closure.
- Grenze (F-4): „scheitert einer“ in „Teilweise ausgeführt“ ist enger als `SPEC-137` Nr. 11 e) („abgewiesen, offen
  oder von unbekanntem Ausgang“); der Satz davor trägt den offenen Fall. **Ausgang:** hingenommen als benannte Grenze,
  Wortlaut vor dem Diff; Trigger: eine Seite der Anwenderdoku fasst die Ausgänge eines Entzugs neu.
- Grenze (F-5): `SPEC-144` Nr. 8 b) sagt für jede Datenbank, was `refint` leistet; der Beleg misst eine. **Ausgang:**
  weiter offen; Träger ist die Zeile `wave-006-adapter` der Roadmap (Messung mit zwei Datenbanken an einer
  Testinstanz); Trigger: ein Betreiber meldet das Verhalten von `refint` mit zwei Datenbanken, oder eine Testinstanz
  mit zwei Datenbanken steht bereit.

## 7. Closure-Notiz

**Vorbehalt:** Bau, Review und diese Closure liefen als Subagenten derselben Maschine (w2) in getrennten Kontexten;
kein unabhängiger Mensch hat gebaut, gelesen oder geprüft. **Verifikation = Review, gleiche Maschine, anderer
Kontext:** Die DoD verlangt keine eigene Verifikation; das Review las Text, Spezifikation und Beleg
([Report](../../../reviews/2026-12-03-slice-096.md)). Die Änderungen dieser Closure (Anleitung zu F-1 und F-3, Plan §3,
§6, §7, Register) hat kein Review nachgelesen.

- **Ergebnis:** Drei Stellen der Anwenderdoku tragen, was Spezifikation und Beleg sagen; Review: 0 HIGH, 0 MEDIUM,
  2 LOW, 4 INFO. Kein Produktcode, keine Spec-Datei im Diff; Durchstiche entfallen. `make gates` fuhr die Closure im
  eigenen Arbeitsbaum: Exit 0, ohne Pipe gelesen.
- **Was hat funktioniert:** Das Review las jede neue Aussage gegen ihre Fundstelle und fand die zwei Wortlaut-Punkte,
  die §6 (Risiko 1) vorhersagte.
- **Was ging anders als geplant:** F-1 und F-3 sind in `autorisierung-einrichten.md` eingearbeitet: Der Satz sagt, dass
  das Framework die Änderung eines geschützten Merkmals bei jeder Policy abweist und nicht prüft, ob die Policy aus
  anderen Werten und Beziehungen Rechte macht; „Was weiter gilt“ nennt den Gegenstand des Ausschlusses (keine Rolle,
  kein Konto, keine Zuordnung). F-2: Plan §3 nennt die Fundstelle; die Voraussetzung steht als Bedingung. F-6: nichts
  zu tun, die Hashes sind die des Arbeitsbaums.
- **Ausgang je Befund:**
  - X-1 (V-3 zu `slice-017`): behoben; die Anleitung nennt die Rechte auslösender Personen bei eigener Policy.
  - N-L-3 (`slice-031`): behoben; „in diesem Ziel“, „bei jeder Zielart“.
  - N-M-10 (`slice-031`): Anleitung behoben; die Spezifikations-Seite (`SPEC-144` Nr. 8 b)) bleibt weiter offen, Träger
    siehe F-5.
  - F-1, F-2, F-3: behoben (oben). F-4: benannte Grenze, §6. F-5: weiter offen, Träger Roadmap `wave-006-adapter`.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Eine Anwenderseite, die sagt, was das
  Framework nicht prüft, liest die Bedingungen der tragenden Stelle („gleich welche Umsetzung“) gegen den Satz, bevor
  sie ihn schreibt. **Benannte Spec-Lücke:** `SPEC-144` Nr. 8 b) sagt „jede Datenbank“, der Beleg misst eine (F-5).
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-096.md`, kein Zähler gesetzt:
  - `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle` (F-1, F-3; mit `slice-023` zweites Auftreten)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-5; Träger jetzt benannt)
  Nicht gezählt: F-2 (Plan-Fundstelle, ein Einzelfall), F-4 (vorbestehender Wortlaut, INFO), F-6. Keine Klasse erreicht
  mit diesem Slice 3× neu; beide stehen unter 3× bzw. sind verkörpert.
- **Folge-Slices:** keine neuen; Träger der Messung mit zwei Datenbanken ist die Zeile `wave-006-adapter` der Roadmap.
  **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig.
- **Risiken aus §6:** (1) Anleitung sagt mehr als die Spezifikation trägt: **eingetreten** (F-1), im Slice behoben.
  (2) Abweichung von `SPEC-126`: **entfallen**; `SPEC-126` nennt auslösende Personen nicht (Review, Prüffrage 1).
  (3) Grenze F-4: **hingenommen**, benannte Grenze. (4) Grenze F-5: **weiter offen**, Träger Roadmap
  `wave-006-adapter`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/aussage-ueber-den-messumfang-hinaus` und
`BEO-ALL/uebergebener-befund-ohne-traeger` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
