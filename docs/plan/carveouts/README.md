# Carveouts — open-iam

Aktive Carveouts mit Auflösungs-Trigger. Aufgelöste Carveouts wandern nach
`done/` (reiner `git mv`).
Derivativ: Quelle der Wahrheit sind die Carveout-Dateien; bei jedem neuen oder aufgelösten Carveout mitziehen.

## Aktive Carveouts

(keine)

## Aufgelöste Carveouts

| ID | Titel | Gate | aufgelöst durch |
|---|---|---|---|
| [CO-001](done/CO-001-architecture-fixtures-ausserhalb-der-gates.md) | architecture-fixtures außerhalb von `make gates` | `architecture-fixtures` | `slice-047`: Beispiele in einem Lauf wieder in `GATE_CHECKS`; Trigger vollständig eingetreten mit `slice-047` in `done/` |

## Konventionen

- Jeder aktive Carveout braucht: Trigger, Folge-Slice, letzten Prüf-Termin.
- Bei Welle-Closure: Carveout-Audit zwingend — welche gültig, welche aufgelöst?
- Siehe Baseline-Regelwerk `modul-07-carveouts.md`.
