# Review-Report: SPEC-440 — Doppelte Nennung in einem Aufruf

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-770-doppeltes-objekt.patch` (SHA-256 `dffc80d4…`) gegen `0ead0c0c4`; Bau in slice-770
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Patch und Begründung mit Planwortlaut für slice-770 und slice-705.
- SPEC-440 Nr. 1, 2, 5 und 6 a) bis c), SPEC-388 Nr. 1 a) und b), SPEC-401 Nr. 1 d), SPEC-359 (Anwenden eines Laufs),
  SPEC-461 Nr. 3.
- Code: `EngineObjectWriter.kt`, `ObjectRelationWriter.kt` · `plan`.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist
allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Text weist auch das Entfernen und Anlegen derselben Relation ab. Das ist an zwei Stellen ein regulärer Fall mit festgelegtem Ergebnis: `REPLACE_RELATION` auf dasselbe Ziel ergibt `NO_EFFECT`, und bei `update` bleibt eine Relation bestehen, die `addRelations` und `removeRelations` beide nennen. „auch als Teil eines `update`“ lässt außerdem offen, ob eine doppelte Angabe innerhalb eines einzigen `update` oder `create` gemeint ist; die kommt vom Aufrufer der Schnittstelle und wäre ein Programmfehler statt eines Ergebnisses. | SPEC-401 Nr. 1 d); SPEC-440 Nr. 2 e) | SPEC-440 Nr. 6 b); Planwortlaut zu slice-705 | ja, Fälle unten | Neue Regel gegen bestehende Einzelregel |
| F-2 | LOW | Die Grenze nennt allein, dass `relationId` und Tripel dieselbe Relation treffen. Auch ob eine `relationId` ein gelöschtes Objekt als Ende hat, zeigt erst das Lesen. | SPEC-440 Nr. 1, `RelationDeletion` | SPEC-440 Nr. 6 b) | ja, am Text | Grenze unvollständig benannt |

### F-1: Wortlaut

`RelationRemoval` besteht nach Nr. 6 a) gerade für die Befehle eines Prozesses. Ein `REPLACE_RELATION` wird so zu zwei
Änderungen, einer Entfernung und einer Anlage. Nennt es als bisheriges Ziel das neue, träfe ihn die Abweisung.

Von „Eine **doppelte Nennung** liegt vor“ bis „SPEC-388 Nr. 1 b)).“ ersetzen:

> Eine **doppelte Nennung** liegt vor, wenn zwei Änderungen eines Aufrufs dasselbe Objekt ändern oder löschen, wenn zwei
> dieselbe Relation anlegen oder zwei dieselbe entfernen, auch wenn eine davon ein `update` ist, oder wenn eine Änderung
> ein Objekt löscht, das eine andere als Ende einer Relation nennt. Keine doppelte Nennung ist es, wenn ein Aufruf
> dieselbe Relation entfernt und anlegt, in einem `update` oder in zwei Änderungen: Es gilt Nr. 2 e), für den Befehl
> eines Prozesses SPEC-401 Nr. 1 d). Nennt eine einzelne Änderung dieselbe Relation mehrfach in `relations`,
> `addRelations` oder `removeRelations`, zählt sie einmal. Der Aufrufer fasst zusammen, was zu einem Objekt gehört; eine
> Reihenfolge innerhalb des Aufrufs hat keine Bedeutung, und die Prüfung sieht jedes Objekt und jede Relation einmal
> (SPEC-388 Nr. 1 b)).

Das einmalige Zählen entspricht dem heutigen Verhalten bei `addRelations` (`distinct` in `ObjectRelationWriter.plan`).

*Planwortlaut zu slice-705*, „entfernt und zugleich angelegt, sobald beides ausdrückbar ist“ aus der Zelle streichen und
als eigene Zelle führen:

> dieselbe Relation entfernt und angelegt, als `REPLACE_RELATION` auf dasselbe Ziel und in einem `update`: Sie bleibt
> mit Kennung, Version und Ruhen, kein Ereignis; rot unter „als doppelte Nennung abgewiesen“.

### F-2: Wortlaut

Den Satz „Ob eine `relationId` und ein Tripel dieselbe Relation nennen, zeigt erst das Lesen; …“ ersetzen:

> Ob eine `relationId` eine schon genannte Relation oder eine mit einem gelöschten Ende trifft, zeigt erst das Lesen;
> dann endet der Aufruf ebenso, vor dem ersten Schreiben.

## Antworten auf die Fragen

- **SPEC-388 Nr. 1 b):** kein Widerspruch. Der Guard weist eine mehrfach genannte Kennung schon mit derselben Ausnahme
  ab; die neue Regel zieht das vor.
- **SPEC-441 und SPEC-461:** kein Widerspruch. Sperrfolge und Validierungen bleiben unberührt.
- **Prozessbefehle:** Objektbefehle nennen genau ein Objekt. Betroffen ist allein `REPLACE_RELATION` (F-1).
- **Quellenlauf:** nicht betroffen. Er schreibt jede Identität in einer eigenen Transaktion; Vorgesetzte folgen danach,
  mit je einer Relation pro Identität.
- **Löschen eines Objekts mit genannter Relation:** kein regulärer Aufrufer gefunden. Ausgehende Relationen entfernt das
  Löschen selbst, die ausgenommenen eingehenden die Wirkung von `removing`.
- **„zeigt es erst das Lesen“:** richtig und nötig; ergänzt nach F-2. Der Abbruch vor dem ersten Schreiben genügt.
- **ADR:** keine nötig.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- Abweisen statt Zusammenfassen ist für Objekte richtig: Ein `ObjectUpdate` trägt Werte und Relationen schon gemeinsam.
- Der übrige Absatz ist nur neu umbrochen; der Patch lässt sich anwenden, d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Neue Regel gegen bestehende Einzelregel; Grenze unvollständig benannt.

## Verdikt

**Nicht frei** wegen F-1. Mit dem Wortlaut zu F-1 eingesetzt ist der Patch frei, ohne weitere Nachschau. F-2 blockiert
nicht.

## Übergabe

F-1 und F-2 an den Verfasser, die Zelle zu slice-705 an den Planner.
