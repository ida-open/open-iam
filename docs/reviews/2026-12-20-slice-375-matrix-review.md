# Code-Review slice-375 — Matrix der registrierten Adapterläufe

**Gegenstand:** Matrixänderung `e0e1ff7b5` im isolierten Checkout von slice-375. **Review-Art:** Code. **Skill:**
`.harness/skills/reviewer.md` Version 12. **Modell:** GPT-6. **Datum:** 2026-12-20.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [ADR-0134](../plan/adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md),
  [SPEC-545](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 2 b), 3 b), 4 und 5.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md), SPEC-299 Nr. 2 c), Plan von slice-375 und
  Änderungen am Abdeckungswerkzeug, seinen Beispielen und seinem Sensor.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| M-1 | MEDIUM | Ein lesbarer Bericht nennt im Katalog einen Fall mit zwei Adaptern, enthält jedoch nur Ergebnisse eines anderen Falls. Beide fehlenden Läufe erscheinen als Befunde, aber die vom Bericht genannte Kennung fehlt ganz in der Matrixtabelle. Nr. 3 b) verlangt ihre Zeile mit null Beiträgen. | SPEC-545 Anm. 12 Nr. 3 b), [ADR-0134](../plan/adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md) Nr. 2 | `tools/repo/spec-abdeckung.sh` · „if (!(schl in sk))“ | ja, isolierte Probe unten | Eintrag ohne ausgeführte Instanz geht in der Zusammenfassung verloren |
| M-2 | MEDIUM | Der Berichtsleser ersetzt ein fehlendes Feld `modul` intern durch das Zeichen `-`. Ist genau diese nach der Kennungsform zulässige Umsetzung registriert, zählt ein Ergebnis ohne Umsetzungsangabe als ihr PASS. Der Lauf erfüllt den geforderten Einzelnachweis nicht. | SPEC-545 Anm. 12 Nr. 2 b) und 4, [ADR-0134](../plan/adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md) Nr. 1 | `tools/repo/spec-abdeckung.sh` · `(m == "" ? "-" : m)` | ja, isolierte Probe unten | Fehlenden Wert mit gültiger Kennung gleichgesetzt |

### Beobachtete Gegenproben

- **M-1.** Anmeldung `port-a/K-CT-01/memory` mit zusätzlichem Adapter `modell`. Einziges Ergebnis ist
  `K-CT-02/port-z/memory PASS`. Exit 1, beide erwarteten Befunde an der Katalogzeile und korrekte Fallliste. Der
  Vergleich der Matrix scheiterte ausschließlich an der fehlenden Zeile `K-CT-01` mit Contract 0.
- **M-2.** Anmeldung `port-a/K-CT-01/memory` mit zusätzlichem Adapter `-`. Zwei Ergebniszeilen desselben Falls mit
  PASS, die erste für `memory`, in der zweiten fehlt das Feld `modul`. Beobachtet wurden Exit 0, eine Fallzeile mit
  `port-a -` und Contract 1. Es gab keinen Lauf mit der ausdrücklich genannten Adapterkennung `-`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/spec-abdeckung/` | Der Diff enthält Fälle für beide Ausführungsreihenfolgen, FAIL jeder Umsetzung, fremden Bericht, Mehrfachregistrierung, falsche Portzuordnung und einen einzeln fehlenden Adapter. Kein weiterer Befund beim Abgleich mit den entsprechenden Sollausgängen. |
| `harness/` | Index und Sensor nennen die gemeinsame Zählung und die Zuordnungsfehler. |

## Summary

HIGH 0 · MEDIUM 2 · LOW 0 · INFO 0.

**Finding-Klassen:** Eintrag ohne ausgeführte Instanz geht in der Zusammenfassung verloren · Fehlenden Wert mit
gültiger Kennung gleichgesetzt.

## Verdikt

**Merge-blockierend:** ja. Beide Befunde betreffen den neu vereinbarten Vertrag. **Übergabe:** Implementer. Zwei
kleine gestellte Berichte wurden mit dem Produktionsleser und den vorhandenen Fixture-Hilfen ausgeführt. Es lief kein
vollständiges Gate in diesem Review.

