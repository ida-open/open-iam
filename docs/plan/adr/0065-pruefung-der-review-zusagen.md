# ADR-0065: Prüfung der Review-Zusagen als Teil des Doku-Gates

**Status:** Proposed

**Datum:** 2026-11-30

**Autor:** Claude Code

**Bezug:** [ADR-0033](0033-zeilenlaenge-der-dokumente-als-gate.md)

**Schärft:** [`SPEC-504`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Ein abgeschlossener Plan sagt in seiner Definition of Done ein Review zu; ob ein Bericht vorliegt, prüfte nur, wer
die Closure schrieb. Die Konfiguration von d-check führt dafür das Modul `reviews`, abgeschaltet und mit dem Trigger,
es zu aktivieren, sobald jeder Plan mit Review-Zeile seinen Bericht hat. Der Trigger war eingetreten und blieb bei der
ersten Closure einer Review-Welle unbeachtet.

## Entscheidung

Wir wählen **das Modul `reviews` als Teil von `make docs-check`**, ohne den Schlüssel `match: name`: Ein Bericht
wird einem Plan über dessen Nummer zugeordnet. Was geprüft wird, legt `SPEC-504` fest.

## Verglichene Alternativen

Regeln dieser Sektion: **mindestens drei Optionen mit Pro/Contra** — „nichts
tun" ist eine davon. Eine ADR ohne Alternativen ist ein Postulat, kein
Entscheidungsprotokoll, und im Review nicht verteidigbar (Baseline-Regelwerk
`modul-04-adrs.md` §Ziel-Form: ADR (MADR)).

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun | kein zusätzliches Rot | eine Review-Zusage ohne Bericht fällt nicht auf; der Trigger bliebe liegen |
| B — Zuordnung über den Dateinamen des Plans (`match: name`) | eindeutig auch bei gleichen Nummern | Berichte dieses Repos nennen die Nummer, nicht den Namen; jeder vorhandene Bericht wäre rot |
| **C — Zuordnung über die Nummer** | passt zur Benennung der Berichte; ohne Umbenennen des Bestands | ein Bericht mit fremder Nummer im Namen kann einen Plan mit decken |

## Konsequenzen

- Positiv: Ein abgeschlossener Plan ohne Bericht färbt das Gate rot.
- Negativ: Ein ohne eigene Arbeit geschlossener Plan braucht ebenfalls einen Bericht, der seine Nummer nennt; dafür
  nennt der Bericht, der seinen Gegenstand geprüft hat, beide Nummern.
- Folgepflicht: Berichte nennen die Nummern aller Pläne, deren Gegenstand sie geprüft haben.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| d-check, Modul `reviews` | jeder abgeschlossene Plan mit Review-Zusage hat einen Bericht | `make docs-check` |

## Re-Evaluierungs-Trigger

Regeln dieser Sektion: **jede ADR trägt einen Trigger** — eine beobachtbare
Bedingung — oder ausdrücklich *permanent*. Ohne Trigger gilt die Entscheidung
unbefristet weiter, auch wenn ihre Voraussetzung weg ist (Baseline-Regelwerk
`modul-04-adrs.md` §Kernidee (Modul 4)).

Erneut prüfen, wenn zwei Pläne dieselbe Nummer tragen oder d-check die Zuordnung der Berichte ändert.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-30 | Proposed | — |
