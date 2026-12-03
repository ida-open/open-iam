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

- [ ] X-1: `autorisierung-einrichten.md` nennt an der Stelle „Was dann fehlt“ der eigenen Policy, dass die Rechte
      der auslösenden Personen von der Policy abhängen, und was der Betreiber dazu prüft; der Satz „bei den
      Änderungen eines Principals, für Rechte wie für Konten und Zuordnungen“ trägt die Aussage nach
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), g).
- [ ] N-L-3: „Teilweise ausgeführt“ sagt je Zielart, dass der Auftrag in diesem Ziel keine neuen Rechte vergibt,
      wenn ein Entzug scheitert, und nichts über Aufträge anderer Ziele.
- [ ] N-M-10: Schritt 2 zu `refint` nennt, dass der Beleg nur Gruppen derselben Datenbank misst; für Gruppen in
      einer anderen Datenbank steht „nicht gemessen“, und die Prüfschritte sagen, was der Betreiber selbst prüft.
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
| `docs/user/autorisierung-einrichten.md` | update | X-1: Rechte auslösender Personen bei eigener Policy |
| `docs/user/ziele-und-quellen.md` | update | N-L-3: Wortlaut von „Teilweise ausgeführt“ |
| `docs/user/betrieb-rechte-im-ziel.md` | update | N-M-10: Schritt 2 zu `refint`, Prüfschritt |

Geändert wurden allein diese drei Dateien. Tragende Stellen: X-1 folgt
`SPEC-386` (Kopf: mit eigener Umsetzung entfällt die Prüfung der Rechte) und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); N-L-3 `SPEC-137` Nr. 11 e) („bei jedem
Ziel“); N-M-10 `SPEC-144` Nr. 8 a) (Pflicht gilt für Verweise aus jeder Datenbank, unverändert) und der Beleg zu
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (eine Datenbank gemessen).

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

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/aussage-ueber-den-messumfang-hinaus` und
`BEO-ALL/uebergebener-befund-ohne-traeger` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
