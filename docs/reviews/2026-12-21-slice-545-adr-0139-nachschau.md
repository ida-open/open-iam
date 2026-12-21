# Review-Report: slice-545 – Nachschau ADR-0139 R2 – 2026-12-21

**Review-Art:** Design-/Spec-Review, gezielte Nachschau zu F-1 und F-2.

**Gegenstand:** R2 des gemeinsamen Entwurfs zu
[ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und SPEC-457 sowie des Bauumfangs
auf Basis `8d582f191`. Prüfobjekte (SHA-256):

- Spec-Patch: `29f04cba9ac9e48eec280d31a442dc7ca98bae4953695968e601305c8b5b0e28`.
- ADR-Entwurf: `aa0ed3b2fd4c415a6b9e5613a3ddd84c8e54ffcf8e89c7b244c3ce6a5647b440`.
- Bauumfang: `fe61a617f9709dcb3c5894269b0c6d25e06ce3004150b81eec2d0acfba0ac500`.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6.2-sol (Codex) · **Datum:** 2026-12-21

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

**Eingangs-Kontext:**

- [Erstbericht](2026-12-21-slice-545-adr-0139-review.md), die dort geprüfte Fassung und R2.
- SPEC-107, SPEC-457 Nr. 5, SPEC-532 Nr. 1, `.a-check.yml`,
  Gradle-Konfiguration der Module `blf-engine`, `blf-process` und `blf-testing`.
- `ProcessStandwahl.kt`, `ProcessStepEvaluationTest.kt` und die bestehende modulare Bindung auf `8d582f191`.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 3,
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md).

## Findings

### F-1 des Erstberichts · Beobachtung am modular gebundenen Einstieg ohne Prüfform · geschlossen

R2 legt dieselbe produktiv verwendete Kernoperation für den tatsächlichen einmaligen Kandidatenaufruf
und die lokale Diagnose fest. `blf-testing` besitzt nachweislich bereits die Testprojektkanten auf
`blf-engine` und `blf-process`. Die vorhandenen Fixtures `EngineWorld` und `PackageCatalog` sowie
`ProcessStepEvaluationTest` zeigen die reale Engine-Bindung. Der neue Testträger führt die gemeinsame
Operation mit dieser Bindung aus und erhält den Diagnosebefund unmittelbar aus dem Aufruf.

Der ergänzende interne Prozesskernfall prüft die tatsächliche Nutzung dieser Operation durch die
Kandidatenberechnung sowie die vollständige Übernahme bis zur Kandidaten-Lesemenge. Er kann den
internen Kandidatenbefund innerhalb seines Moduls beobachten. Dazu sind keine neue Build-Kante,
keine selbständige Objektauflösung, keine eigene Transaktion und kein Driving Port erforderlich.

### F-2 des Erstberichts · Signaturstand als Kompatibilitätsnachweis · geschlossen

Die Konsequenzen und Fitness Function von [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md)
unterscheiden nun den Review des additiven
Schnittstellendiffs, den aktuellen Signaturstand nach SPEC-532 und die bestehende Release-ABI-Prüfung.
Die Zusage der Kompatibilität zum freigegebenen Stand bleibt nach SPEC-063 und SPEC-079 geschuldet.

### Ergänzende Präzisierung · geprüft

R2 verlangt die exakt zugehörigen Regel- bzw. Feldlisten, einschließlich leerer Listen, sowie die einmalige
Nennung jeder Position und einen abgelösten, unveränderlichen Snapshot der Feldzuordnung und Listen.
Die Formprüfung bindet die Erwartung an den tatsächlich ausgewerteten Schritt. Zusätzliche leere Felder
und wiederholte Beobachtungseinträge sind als abweichende Diagnosedaten prüfbar.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und SPEC-457 | Gezielt bezüglich F-1 und F-2 sowie der Listen-/Feldform geprüft, ohne offenen Befund. |
| Build- und Modulgrenze | Testträger im bestehenden erlaubten Modulzuschnitt; keine neue Abhängigkeitskante. |
| [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) | Geltende Abnahme, bisherige Schutzentscheidung und Bestandsbehandlung bleiben gültig. |
| Spec- und Indexpatch | `git apply --check --whitespace=error-all` auf vorhandenem Zweigstand erfolgreich. |

## Summary

| Offene Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Beide Klassen des Erstberichts sind gezielt nachgeprüft.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 des Design-/Spec-Reviews zu
[ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) sind geschlossen.

**Übergabe:** Der gemeinsam geprüfte begrenzte Entwurf ist aus Sicht des Reviews zur Vorlage an den Operator
bereit. Die neue Prüfform belegt nach ihrer Implementierung die tatsächliche Aufrufoperation über die
Modulgrenze und deren Verwendung bis zur direkten Kandidaten-Lesemenge. Die vollständige historische
Herkunftskette, die Schutzgarantie am festgeschriebenen Rollenbestand und F-1 der Slice-Verifikation
bleiben offen. Die Nachschau war statisch; kein Test ausgeführt und kein Projektbestand verändert.
