# Review-Report: `exceptions` und Schlüsselliste von `architecture-check`, Nachschau — 2026-12-31

**Review-Art:** einzige Nachschau zu `2026-12-31-a-check-ausnahmen-spec-review`

**Gegenstand:** Commit `64eef64b0` auf Zweig `a-check-0-29-1`: SPEC-080 und SPEC-082

**Skill:** `.harness/skills/reviewer.md`, Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Er nennt Kennungen statt Adressen; ein
> Zitat aus dem geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f),
[ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md), der erste Report.

---

## Findings

Keine.

## Stand der Befunde

| Befund | Stand |
|---|---|
| F-1 | im Text aufgenommen: SPEC-082 verlangt Exit 2 auch in einer eingerückten Konfiguration und in einem Flow-Mapping. Den Bau prüft das Code-Review. |
| F-2 | im Text aufgenommen: „Der Lauf verlangt je Form die Meldung der Prüfung, die sie belegt.“ Den Bau prüft das Code-Review. |
| F-3 | behoben: SPEC-080 weist die Werte der zugelassenen Schlüssel mit `exclude`, `composition_root` und `languages` dem Review zu, ebenso einen anderen Schlüssel unterhalb der obersten Ebene. |
| F-4 | unverändert, INFO: Den Nachzug des Wortlauts führt die vorgeschlagene ADR zu den Regel-Kennungen. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Neuer Halbsatz in SPEC-082 | geprüft, ohne Befund: Beide Formen nimmt a-check an, das belegte die erste Runde. Er deckt sich mit SPEC-080, das jeden Schlüssel außerhalb der Liste abweist. |
| Decken-Regel | geprüft, ohne Befund: Der Text nennt weder ADR noch Slice. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. Der Text ist abgeschlossen. Skript und Schlüsselprobe sind nicht Gegenstand dieses Reports.

**Übergabe:** an den Implementer; das Code-Review folgt getrennt.
