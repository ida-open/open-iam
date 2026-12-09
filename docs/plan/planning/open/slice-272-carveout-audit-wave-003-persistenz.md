# Slice slice-272: Carveout-Audit vor Abschluss der Persistenzwelle

**Lifecycle:** Das Verzeichnis zeigt den Zustand dieses Slice. Ein reines `git mv` wechselt ihn.
Maßgeblich ist das Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Audit-Kennung:** `slice-CO-AUDIT-wave-003-persistenz`.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).

**Berührte Spec-Stellen:** —.

**Verantwortlich:** Codex (Zweig slice-272).

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

Jeder zum Wellenabschluss aktive Carveout erhält eine Prüfung gegen den gemeinsamen Hauptstand.
Für verbleibende Teilbedingungen nennt der Index den Auslöser, den Träger und den geprüften Beleg.
Der Audit-Block wird in die Ergebnisdatei der Welle übernommen. Die produktive Umsetzung offener Teilbedingungen
bleibt bei den ausgewiesenen Trägern.

## 2. Definition of Done

- [ ] Jeder weiterhin aktive Carveout trägt im Feld `Letzte Prüfung:` das Datum der tatsächlich ausgeführten
  Prüfung.
- [ ] Jeder Carveout mit eingetretenem vollständigem Auflösungs-Trigger liegt per reinem Move in `done/`.
- [ ] Jeder seit mehr als zwei Wellen aktive Carveout ist mit belegtem Grund bestätigt oder in eine entschiedene ADR
  überführt.
- [ ] Der Audit-Block der Wellen-Ergebnisdatei trägt Datum, Hauptstand, Einzelbelege und Ausgänge.
- [ ] `make gates` ist grün.
- [ ] Unabhängiger Review und Verifikation sind belegt.
- [ ] Der Carveout-Index führt die verbliebenen Trigger und Träger.
- [ ] Closure-Notiz, Steering-Loop-Eintrag, Registersichtung und Risikoausgänge liegen vor.
- [ ] Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/carveouts/` | prüfen, aktualisieren, ggf. reiner Move | Alle aktiven Ausnahmen am gemeinsamen Stand abgleichen. |
| Roadmap und betroffene Folgepläne | nachziehen | Restbedingungen am beobachtbaren Auslöser verankern. |
| Audit-Bericht und Wellen-Ergebnisnotiz | ergänzen | Ausgang, Nachweis und unabhängigen Review je Ausnahme dokumentieren. |
| Beobachtungs-Register | prüfen, bei Befund ergänzen | Den Trigger-Abgleich nach den vorhandenen Kategorien belegen. |

Die Vorprüfung ordnet CO-002 den Gegenstellen-Nachweis in Slice 250 zu. Bei CO-004 stehen die Speicherbelege
und die spätere Prüfanwendung getrennt. CO-008 R-44 trennt `ObjectChanged.v2.schemaVersion` im Kern von
`RoleAssignmentChanged.v1.validTo?` beim ersten tatsächlichen Schreiber der Zuweisungsgültigkeit. Die Prüfung
umfasst den gesamten beim Abschluss aktiven Bestand. Der Planner ermittelt die fälligen
Ausnahmen, der Architect entscheidet über eine mögliche dauerhafte Übernahme in eine ADR, und der
Implementer trägt die belegten Ausgänge ein und führt fällige Moves aus.

## 4. Trigger

Die übrigen Wellen-Slices einschließlich `slice-049`, `slice-270` und `slice-271` liegen in `done/`.
Die produktiven Prüfberichte und die Messentscheidung zu den ADR-Triggern liegen auf `main`.

- `in-progress` → `next`, wenn ein Resttrigger vor seiner Entscheidung einen eigenen Träger braucht.
- `in-progress` → `open`, solange die erforderliche Entscheidung zu einer permanenten Ausnahme aussteht.

## 5. Closure-Trigger

Der geprüfte Block `Carveout-Audit` liegt mit den Ausgängen in `done/wave-003-persistenz-results.md`.
Der tatsächlich aktive Gesamtbestand und alle geänderten Zustände sind belegt. `make gates`, Review
und Verifikation liegen vor. Danach folgt der reine Slice-Move vor dem reinen Wellen-Move.

## 6. Risiken und offene Punkte

- CO-002 führt einen abgeschlossenen Teiltrigger als künftige Aufgabe. Index und Ausgang gegen den
  produktiven Beleg und den verbleibenden Träger prüfen. **Ausgang:** offen bis zum Audit.
- CO-004 verwechselt gespeicherte Audit-Feldgruppen mit der Anwendung des Kettenprüfers. Beide Auslöser mit
  eigenen Belegen prüfen. **Ausgang:** offen bis zum Audit.
- CO-008 R-44 nennt im Wellenplan nur einen bedingten Schreiber. Den ersten tatsächlichen Schreibpfad
  und seinen Nachweisort festhalten. **Ausgang:** offen bis zum Audit.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*`.

**Vorgelagert — offene Beobachtungen sichten.** `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt`
trägt die Abgleichfrage zu CO-008 R-44.

**Modus Greenfield** gemäß `harness/conventions.md`. Konventionen und Lifecycle sind verkörpert. Der Vorgang
erweitert den bestehenden Planungsbestand. Das Evidenzrisiko liegt in der Verwechslung eines Teilbelegs mit dem
Auflösungs-Trigger. Der Abgleich ist mit den vorhandenen Laufbelegen auf einem Hauptstand möglich.
