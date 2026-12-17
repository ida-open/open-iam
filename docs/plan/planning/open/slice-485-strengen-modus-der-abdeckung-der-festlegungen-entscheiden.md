# Slice slice-485: Strengen Modus der Abdeckung der Festlegungen entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-015-restabdeckung` (Zeile der [Roadmap](../in-progress/roadmap.md), noch nicht eröffnet).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** SPEC-545.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Architect entscheidet den strengen Modus von `make spec-abdeckung`, den der erste
Re-Evaluierungs-Trigger von
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) verlangt: Die Slices für das
Nachtaggen sind seit der Closure von `wave-011-testabdeckung` alle in `done/`. Zu entscheiden ist, ob die Matrix oder
ihre Formprüfung ein Gate wird, welche Festlegungen dafür eine eigene Klasse brauchen
(`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`) und wie ein Gate erkennt, dass die eingecheckte Matrix nach
einem Merge veraltet ist (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`, 6×). Ergebnis ist eine Folge-ADR oder
die begründete Bestätigung von
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) mit neuem Trigger.
Gewogen wird dabei Alternative F3 (Mutationsproben als Beleg der Tags): `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`
erreichte in der Welle 33 Belege, und die Prosa-Regel allein hielt die Klasse nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Zuordnung einzelner Positionen unter „Ohne Nachweis“ — die Zuordnung folgt der Entscheidung und gehört in
  eigene Fall-Slices von `wave-015-restabdeckung`.
- Kein Bau der Prüfung — ein Gate braucht erst die Entscheidung (`AGENTS.md` §3.6); der Bau ist ein Implementer-Slice.

## 2. Definition of Done

- [ ] Eine Folge-ADR oder eine bestätigende Fortschreibung nach
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
      ist `Accepted` und beantwortet die drei
      Fragen aus §1 mit Alternativen und Fitness Function.
- [ ] Die Spezifikation (SPEC-545) zieht nach, soweit die Entscheidung sie ändert; ein Bau-Slice liegt als Datei vor,
      falls ein Gate entsteht.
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
| `docs/plan/adr/` | neu | Folge-ADR zum strengen Modus |
| [Spezifikation](../../../../spec/specification.md) | update | SPEC-545, falls die Entscheidung den Werkzeugvertrag ändert |

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-015-restabdeckung` ist eröffnet.

- `in-progress` → `next`: Die Entscheidung braucht eine Messung, die kein Lauf des Repos liefert.
- `in-progress` → `open`: Ein laufender Slice ändert `tools/repo/spec-abdeckung.sh` oder SPEC-545.

## 5. Closure-Trigger

Die ADR ist angenommen, die DoD bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Gate über dem Bestand mit 488 Positionen ohne Nachweis wäre sofort rot. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist eine Entscheidung über ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
