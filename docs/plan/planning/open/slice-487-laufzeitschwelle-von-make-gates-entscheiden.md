# Slice slice-487: Laufzeitschwellen von `make gates` und `architecture-check` entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) ·
[ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md).

**Berührte Spec-Stellen:** SPEC-513.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Architect entscheidet über den Re-Evaluierungs-Trigger von
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), dass `make gates` mit gültigen Stempeln im
Mittel einer Welle länger als 60 s braucht. Der Trigger trat an der Closure von `wave-012-teststufen` ein (132 s bis
147 s) und blieb in `wave-011-testabdeckung` eingetreten: Die Vergleichsläufe in §1 von
[slice-464](../done/wave-011-testabdeckung/slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md) dauerten
405 s und 438 s. Zu
entscheiden ist eine neue Schwelle oder eine andere Messgröße, und ob die Messung nach
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Anteil hat.

**Zweiter Gegenstand, Grenze von `make architecture-check`:** Der Re-Evaluierungs-Trigger von
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) (länger als 3 s) ist eingetreten;
[ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) lässt ihn offen und schlägt eine eigene
Folge-ADR nach einer Messung auf ruhigem Rechner vor. Alle Läufe bisher liefen unter Fremdlast (Median 5,6 s mit der
alten, 6,5 s mit der neuen Konfiguration; Verifikation von slice-604: 6,8 bis 7,8 s). Der Operator wählt zwischen
einer schnelleren Mustersuche in a-check und einer neuen Grenze. Der Punkt liegt hier, weil beide Entscheidungen
denselben ruhigen Rechner und dieselbe Messung je Teilschritt brauchen. Übernommen aus
[slice-604](../in-progress/slice-604-schalter-von-a-check-uebernehmen.md) (Verifikation, V-1).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine schnellere Mustersuche in a-check — sie ist ein Auftrag an a-check und folgt der Entscheidung.
- Keine Beschleunigung der Gates — sie folgt der Entscheidung als eigener Slice.
- Kein Wegfall eines Gates — eine Lockerung braucht eine ADR (`AGENTS.md` §3.6) mit eigenem Gegenstand.

## 2. Definition of Done

- [ ] Die Laufzeit von `make gates` mit gültigen Stempeln ist auf drei Ständen je Teilschritt gemessen; der Beleg
      liegt unter `docs/plan/adr/belege/`.
- [ ] Eine Folge-ADR setzt die Schwelle oder Messgröße neu und ist `Accepted`.
- [ ] `make architecture-check` ist auf ruhigem Rechner gemessen, der Beleg liegt daneben. Eine eigene Folge-ADR zu
      [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) setzt die Grenze neu oder hält 3 s mit
      einem Auftrag an a-check und ist `Accepted`.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` | neu | je eine Folge-ADR zur Laufzeitschwelle von `make gates` und zur Grenze von `architecture-check` |
| `docs/plan/adr/belege/` | neu | Messung je Teilschritt; für `architecture-check` mit `docs/plan/adr/belege/0074/lauf.sh` (`zeit`) |

## 4. Trigger

**Start** (`next` → `in-progress`): Der Rechner hat Speicher für einen Messlauf ohne Fremdlast, und
slice-604 liegt in `done/` (erfüllt): Seine Schalter ändern die Dauer von `architecture-check`.

- `in-progress` → `next`: Die Teilschritte lassen sich nicht getrennt messen.
- `in-progress` → `open`: Ein anderer Lauf ändert die Gate-Kette in `repo.mk` oder `harness/mk/`.

## 5. Closure-Trigger

Die Entscheidung ist angenommen, die DoD bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Eine Messung unter Fremdlast verzerrt die Schwelle (`BEO-ALL/messung-unter-fremdlast`). **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist eine Entscheidung über ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
