# Slice slice-485: Strengen Modus der Abdeckung der Festlegungen entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** SPEC-545.

**Verantwortlich:** Claude · Zweig `slice-485`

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

- [x] Eine Folge-ADR oder eine bestätigende Fortschreibung nach
      [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
      ist `Accepted` und beantwortet die drei
      Fragen aus §1 mit Alternativen und Fitness Function.
- [x] Die Spezifikation (SPEC-545) zieht nach, soweit die Entscheidung sie ändert; ein Bau-Slice liegt als Datei vor,
      falls ein Gate entsteht.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [x] `make gates` grün.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) | neu | Folge-ADR zum strengen Modus, `Accepted` |
| [ADR-Index](../../adr/README.md) | update | Zeile der neuen ADR; [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) und [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) teils abgelöst |
| [slice-495](../open/slice-495-pruefziel-fuer-aktualitaet-und-form-der-abdeckungsmatrix.md) | neu | Bau-Slice des Prüfziels |
| Register `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` | update | Stand zeigt auf den Bau-Slice |
| [slice-490](../done/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md), [slice-491](../in-progress/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md), [slice-492](../open/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md) | update | §1 und DoD: sechs Klassen mit Trägerform nach Nr. 4 der ADR; ein Slice nimmt an, Target und Stelle stehen mit Kennung, eine zurückgezogene Stelle nennt den Status |
| [Spezifikation](../../../../spec/specification.md) | keine Änderung | Siehe unten |

**Abgleich vor dem Text — Spezifikation.** Die Entscheidung ändert `SPEC-545` erst mit dem Prüfziel. Gelesen gegen
den Wortlaut von Anm. 12: Nr. 4 („einen strengen Modus gibt es nicht“) bleibt wahr (Nr. 3 der ADR); Nr. 4 bekommt
den Befund `matrix-veraltet` und das Target, Nr. 5 die Beispiele des Prüfmodus, Nr. 6 verliert „kein Gate hält sie
gleich mit dem Quelltext“, die Tabelle in §7 bekommt das Target. Jede dieser Stellen nennt das Target, das es vor dem
Bau nicht gibt (`AGENTS.md` §4). Der Nachzug steht deshalb in der DoD von slice-495, im selben Commit wie das Target.
Die Klassen nach Nr. 4 der ADR führt die Matrix nicht; sie berühren den Werkzeugvertrag nicht.

**Abgleich vor dem Text — Klassen.** Nr. 4 der ADR legt eine geschlossene Menge fest. Gehalten gegen eine
Stichprobe aus *Ohne Nachweis* (von jeder sechsten `SPEC`-Kennung die 25 mit eigener Überschrift): Begriffe
mit gebautem Code (`SPEC-003`) sind Test,
Abnahme und Abgrenzung (`SPEC-058`, `SPEC-090`) und der Abgleich mit einer Norm (`SPEC-251`) sind Verfahren,
Szenarien der Adapter-E2E ohne gebauten Adapter (`SPEC-322`) sind Produkt, Prüfungen eines Gates (`SPEC-076`) sind
Gate. Keine Position der Stichprobe fiel aus der Menge; außerhalb der Stichprobe steht die zurückgezogene `SPEC-297`
unter *Ohne Nachweis* (Klasse Zurückgezogen). Die vollständige Zuordnung tragen die Zuordnungs-Slices.

**Bestandsmessung** (Stand `3744d2605`, eigener Arbeitsbaum): `make test` Exit 0; danach
`bash tools/repo/spec-abdeckung.sh` Exit 0 in rund 6 s, „2383 Faelle mit Kennung, 488 Festlegungen ohne Nachweis,
0 Befunde“, kein Hinweis, die eingecheckte Matrix byte-gleich (`git status` ohne Änderung).

## 4. Trigger

**Start** (`next` → `in-progress`): `wave-015-restabdeckung` ist eröffnet.

- `in-progress` → `next`: Die Entscheidung braucht eine Messung, die kein Lauf des Repos liefert.
- `in-progress` → `open`: Ein laufender Slice ändert `tools/repo/spec-abdeckung.sh` oder SPEC-545.

## 5. Closure-Trigger

Die ADR ist angenommen, die DoD bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Gate über dem Bestand mit 488 Positionen ohne Nachweis wäre sofort rot. — **Ausgang:** in §7. Die
  Entscheidung macht *Ohne Nachweis* zu keinem Befund (Nr. 3 von
  [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)); das Prüfziel ist auf dem
  gemessenen Bestand grün.
- Die Messung gilt für `3744d2605`. Bis zum Bau des Prüfziels kann ein Merge die Matrix veralten oder einen
  Formbefund bringen. — **Ausgang:** in §7. Nr. 6 der ADR und §2 von slice-495 verlangen die Messung erneut vor
  dem Einhängen.
- Die Klassen nach Nr. 4 der ADR passen nicht zu den Zuordnungs-Slices, die mindestens Test, Produkt, Spec-Lücke und
  Gate erwarten; Verfahren kommt hinzu. — **Ausgang:** eingetreten im Review (F-1): Die Slices kannten nur Slices
  als annehmende Träger, und slice-491/slice-492 verlangten für zurückgezogene Stellen einen Status. Behoben in
  diesem Slice: Nr. 4 der ADR führt die Klasse Zurückgezogen und je Klasse die Trägerform; §1 und DoD von
  slice-490 bis slice-492 sind nachgezogen.
- Der parallele Architect-Lauf von slice-489 legt eine ADR mit der Nummer davor an; Index und Nummern können beim
  Merge kollidieren. — **Ausgang:** in §7.
- Das Prüfziel verlangt von jedem Slice, der Tags, Lastenheft oder Spezifikation ändert, die Neuerzeugung der Matrix;
  das kann als Reibung wieder in Frage stehen. Die ADR nimmt es als Negativ an und nennt den Trigger zur Laufzeit.
  — **Ausgang:** in §7.

## 7. Closure-Notiz

**Ergebnis:** [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) ist `Accepted` und
löst [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 4,
[ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4 (letzter Satz) und
[ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 4 teils ab. Ein Prüfziel hält die
eingecheckte Matrix byte-gleich zum Erzeuger und weist Formbefunde ab; „Ohne Nachweis“ bleibt Hinweis, einen strengen
Modus über den 488 Positionen gibt es nicht. Sechs Klassen mit Trägerform ordnen die Positionen; Mutationsproben als
Beleg der Tags (F3) sind verworfen. Den Bau trägt
[slice-495](../open/slice-495-pruefziel-fuer-aktualitaet-und-form-der-abdeckungsmatrix.md), die Zuordnung tragen
slice-490 bis slice-492.

**Belege:** [Review mit Nachschau](../../../reviews/2026-12-17-slice-485-review.md) (Nachschau auf `a2b296ff8`:
0 HIGH, 0 MEDIUM offen) · [Verifikation](../../../reviews/2026-12-17-slice-485-verifikation.md) auf `c66e50d71`
(nicht blockierend; V-1 in der Closure behoben) · `make gates` auf dem Stand für `main`, Commit in der Closure-Meldung.
Der Diff ändert nur Dokumente unter `docs/`, also keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7; E2E-Läufe entfallen.
`bash tools/repo/stempel.sh check` nennt keine Einheit ohne gültigen Stempel.

**Risiken:**

- Gate über rotem Bestand — **entfallen:** Nr. 3 der ADR macht „Ohne Nachweis“ zu keinem Befund; der Bestand auf
  `3744d2605` ist grün (2.383 Fälle, 488 ohne Nachweis, 0 Befunde).
- Messung veraltet bis zum Bau — **eingetreten als Folgepflicht:** Träger
  [slice-495](../open/slice-495-pruefziel-fuer-aktualitaet-und-form-der-abdeckungsmatrix.md) §2 misst vor dem
  Einhängen neu.
- Klassen passen nicht zu den Zuordnungs-Slices — **eingetreten**, im Slice behoben (siehe §6).
- Nummernkollision mit slice-489 — **entfallen:** slice-489 führt
  [ADR-0116](../../adr/README.md), diese ADR ist 0117; die Index-Zeilen stehen in Nummernfolge.
- Reibung durch Neuerzeugung der Matrix — **weiter offen:** Die ADR nimmt sie als Negativ an; der Trigger zur
  Laufzeit von `make gates` in der ADR ist ihr Wächter. Kein Registereintrag, weil der Trigger der Träger ist.

**Steering-Loop:** Neuer Sensor, benannt und noch nicht gebaut: das Prüfziel für Aktualität und Form der Matrix
(Träger slice-495). Es schließt die Klasse `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (6×), die keine
Prosa-Regel hielt. Mutationsproben als Wächter der Tags sind verworfen, weil eine Mutation keine Kennung trägt; die
Klasse `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` bleibt beim Review, und der Trigger „Tag-Befund nach der Closure
des setzenden Slice“ in der ADR entscheidet neu.

**Register:** neue Belege in `BEO-ALL/abschliessende-liste-unvollstaendig` (F-1),
`BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-1) und `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing` (F-4, V-2);
alle drei sind schon verkörpert, kein neuer Eintrag über der Schwelle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Der Gegenstand ist eine Entscheidung über ein Werkzeug der Entwicklung; er
berührt keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
