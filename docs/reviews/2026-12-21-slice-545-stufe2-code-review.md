# Review-Report: slice-545 · Modulübergreifende Positionsbeobachtung — 2026-12-21

**Review-Art:** Code, Abgleich des zweiten Herkunftsbausteins gegen Plan, Entscheidung und Konventionen.

**Gegenstand:** slice-545, Diff `f9f32d4c2..98c9b90e0`, Produktstand `98c9b90e0`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6.2-sol · **Datum:** 2026-12-21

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

- `slice-545` §3, zweiter Baustein der unabhängigen Herkunftsprüfung, Planstand `f9f32d4c2`.
- [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) in freigegebener Fassung R2,
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) und
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-457 Nr. 5 c), d),
  SPEC-063, SPEC-079, SPEC-532, ARC-004 und ARC-087.
- `AGENTS.md` §3–4, Harness-Konventionen,
  [voriger Code-Review](2026-12-21-slice-545-positionsbeobachtung-code-review.md) und
  [R2-Nachschau](2026-12-21-slice-545-adr-0139-nachschau.md).

---

## Findings

**P-1 (LOW).** Drei neue Kotlin-Hauptquellzeilen überschreiten die Review-Grenze von 120 Zeichen.
Die Längen betragen 130, 123 und 125 Zeichen.

- Quelle: Reviewer-Skill §Klassifikation, LOW · Kotlin-Zeile über 120 Zeichen.
  [ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md)
  steht auf Proposed.
- Pfad: `ProcessStepEvaluation.kt` · `inputs, rule?.map(subject::positionRead)`;
  `ProcessCandidateObservation.kt` · `if (declared == null || observed == null` und
  `read.attributeId != Expr.Attr.ID && read.typeId == subject.instance.typeId`.
- Verifizierbar: nein, Review am Textstand.
- Klasse: Kotlin-Zeile über 120 Zeichen.

## Prüfergebnis

- Der additive Vertrag erhält die bestehende SAM-Schnittstelle und die bisherigen Eingangs-/Ergebnisformen.
  Die neuen zusätzlichen Listen und Feldzuordnungen sind abgelöste, unveränderliche Kopien. Die reale Engine
  verwendet weiterhin die gemeinsame Auswertungsoperation des ersten Bausteins mit unveränderten Auswertungsregeln.
- Der tatsächlich gebundene Aufruf des Prozesskerns führt entweder die ergänzende oder die bisherige Operation
  genau einmal aus. Das reguläre Resultat wird unverändert weitergereicht. Die lokale Belegdiagnose vergleicht
  die zum Schritt gehörenden Regel- und Feldformen und die technischen Positionsbezüge einschließlich Versionen.
- Die Kandidatenaggregation trennt die Beobachtung je Aufruf. Sie erfasst fehlende Beobachtungsfähigkeit und
  Auswertungen außerhalb des Direktprofils, einschließlich des Falls ohne ausgeführten Aufruf. Die bisherigen
  Herkunftseingänge und fachlichen Entscheidungen verwenden das reguläre Ergebnis. Die Diagnose bleibt lokal.
- Die drei neuen Testsuiten verwenden unabhängige neutrale Sollbezüge. Das Testkit bindet die tatsächliche Engine
  an die vom Kandidatenpfad verwendete Produktionsoperation. Die Prozess-Unit prüft die tatsächliche Aggregation
  bis zur bisherigen Lesemenge und getrennte Kandidaten. Der reine Diagnosevertrag hat Form- und Snapshotfälle.

## Beobachtete Laufbelege

Die regulären XML-Berichte bestätigen in `ProcessCandidateObservationTest`, `StandwahlObservationTest` und
`ProcessCandidateObservationBindingTest` auf beiden JDKs jeweils 6, 5 und 5 Fälle ohne Fehler, Skip oder Fehlschlag.
Die vier PASS-Hashes der Prozess- und Testkit-Einheiten im geprüften Commit stimmen mit dem Abschluss von
`make test` überein. `make spec-abdeckung` meldet 2884 gekennzeichnete Fälle, 592 Festlegungen ohne Beleg und null
Befunde. Die neuen Testbindungen stehen in Sensorindex und Beschreibung. Die Port-Signaturdatei enthält allein
die beiden additiven Vertragstypen, ihre neuen Signaturen und Snapshotfelder. Bestehende Signaturzeilen bleiben
erhalten. Die getrennte Release-ABI-Prüfung bleibt geschuldet.

Die aktuelle Matrix führt die drei von der API-Änderung betroffenen Integrationseinheiten als nicht bewertet,
weil ihre Eingangshashes abweichen. Die reguläre Integration und gültige Stempel sind vor Closure erforderlich.
Das aktuelle Gesamtgate hat zum Prüfzeitpunkt einen Zeilenlängenbefund des Plantexts gemeldet. Die Korrektur
läuft beim Implementer. Die neutrale Gegenprobe und das abschließende Gesamtgate gehören ebenfalls zur noch
ausstehenden Verifier-Übergabe. Der Review hat keine eigenen Tests ausgeführt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` · additive Kandidatenform | geprüft, ohne Befund |
| `blf/core/blf-engine` · Engine-Bindung | geprüft, ohne weiteren Befund |
| `blf/core/blf-process` · Aufrufoperation und Kandidatenaggregation | geprüft, ohne weiteren Befund |
| `blf/testing/blf-testing/src/test` und Prozess-/Engine-Units | geprüft, ohne Befund |
| `tools/repo/ports/signaturstand.txt` | geprüft, ohne Befund |
| `harness/`, Matrix und Stempelzuordnung | geprüft, ohne neuen Befund zum reviewed Codecommit |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Kotlin-Zeile über 120 Zeichen.

## Nachschau

P-1 ist auf `f46e9dbac` geschlossen. Der gezielte Diff gegen `98c9b90e0` enthält ausschließlich Zeilenumbrüche
in den drei genannten Kotlin-Zeilen und im zu langen Plansatz. Der neue Quelltextdiff enthält keine
neue oder geänderte Hauptquellzeile über 120 Zeichen. `git diff --check` ist ohne Befund. Die fachlichen
Auswertungsschritte und die Beurteilung des Code-Reviews gelten für den formkorrigierten Stand weiter.
Die zuvor gelesenen Laufbelege beziehen sich auf den Produktstand vor der Formatkorrektur. Die erneuerte
vollständige Prüfung auf dem finalen Stand bleibt beim Implementer und Verifier.

## Verdikt

**Merge-blockierend:** nein für den Code-Review des zweiten Bausteins. P-1 ist geschlossen. Die geltende Abnahme
des Slice ist weiterhin an den vollständigen Nachweis aus dem offenen F-1 gebunden.

**Übergabe:** Der Implementer beendet die regulären Prüfungen und den neutralen Gegenbeleg. Der Verifier
prüft anschließend gegen die geltenden Anforderungen.
Die vollständige Herkunftskette und der bisherige E2E-Träger bleiben Gegenstände des laufenden Slice.
