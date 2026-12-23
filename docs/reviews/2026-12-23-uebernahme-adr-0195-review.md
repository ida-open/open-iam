# Review-Report: Übernahme von ADR-0195 — 2026-12-23

**Review-Art:** Design — Übernahme gegen die angenommene Entscheidung.

**Gegenstand:** `cebcb6205` auf dem Zweig `plan-start`, dazu die Korrekturen in `b8f8bb98d`. Stand der ADR vor der
Annahme: `ed8c3a2c3`. Die Spezifikation ist aus `cebcb6205` gelesen, nicht aus dem Arbeitsbaum.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
  [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md),
  [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)
- Reviews `dae59b37d` (W-1 bis W-5) und `4647def69` (F-1 bis F-8)
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), h), i)
- SPEC-428 Nr. 1, SPEC-675 Nr. 3 und 5, SPEC-677 Nr. 2, 7 und 8, SPEC-678, SPEC-681, SPEC-682

**Vorgehen:** Ein Skript hat jeden zitierten Absatz des Entwurfs in der Spezifikation gesucht und die Zeile
`PRV-CT-167` bytegleich verglichen. Einfügestellen, übrige Änderungen und beide Diffs sind von Hand gelesen. Ausgeführt
ist kein Fall.

---

## Findings

Keine.

## Negativbefunde

- **Wortgleich:** Alle Absätze, das Feld, der Typ `ClassOperations`, die Fehlercodes und `PRV-CT-167` stehen wie im
  Entwurf an den genannten Stellen. Das Skript meldete allein den Satz zu SPEC-675 Nr. 5 a), den der Entwurf mit „[…]“
  kürzt; er stimmt.
- **W-1 bis W-5** aus dem Review der ADR sind enthalten, ebenso die Korrektur in `PRV-CT-167` aus `ed8c3a2c3`: `UPDATE`
  läuft an einer anderen Ressource von k1 und wartet an der mit dem offenen Entzug.
- **ADR:** geändert sind Status, der Hinweis zur Übernahme und die Geschichte; der Index zeigt `Accepted`.
- **Ergänzungen des Architects:** Rückverfolgbarkeit zu
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) bis `PRV-CT-167` und die Zeile
  der Historie sind richtig. Eine Zeile zu
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) ist nicht nötig.
- **Mit [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md):** Fehlt `PTC-CT-14`, `-21`, `-22`, `-23` oder
  `-24`, gilt die Operation nach SPEC-678 als nicht nachgewiesen und steht damit in der Liste. `PRV-CT-160` und
  `PRV-CT-162` bleiben richtig: Freigabe gelingt, `CREATE` geht ohne Aufruf nach `QUARANTINED`, `adopt` mit
  nachgewiesenem `UPDATE` läuft.
- **Mit [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md):** `releaseOwnership` greift
  nicht auf das Ziel zu und braucht keine Operation. Die Übernahme danach folgt der Regel aus W-5.
- **`b8f8bb98d`:** F-1 und F-3 bis F-8 sind wörtlich übernommen, F-2 ist wie verlangt offen und in der
  Commit-Nachricht genannt. Der Commit berührt keinen Satz, den `cebcb6205` ändert, außer der Zeile zur
  Rückverfolgbarkeit; dort stehen beide Änderungen.
- **Decken-Regel:** kein Verweis auf ADR oder Slice in den neuen Zeilen der Spezifikation.
- **Zusammenführung:** `cebcb6205` lässt sich ohne Konflikt mit `main` (`ea94b71be`) zusammenführen. Mit kommt
  `8cddc8709`, ein Review-Report.

## Verdikt

`cebcb6205` kann nach `main`.
