# Review-Report: slice-545 · Positionsbeobachtung — 2026-12-21

**Review-Art:** Code, Prüfung des ersten Bausteins des zusätzlichen Herkunftsnachweises.

**Gegenstand:** slice-545, Diff `8d582f191..12d1bcc30`, Produktstand `12d1bcc30`.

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

- `slice-545` §3, Erweiterung zur Positionsbeobachtung auf `8d582f191`, und
  Architect-Auftrag zur tatsächlichen direkten Lesung.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  SPEC-457 Nr. 5, SPEC-460 Nr. 10–11, SPEC-043 und SPEC-401 Nr. 1 e) (4)–(5).
- `AGENTS.md` §3–4, Harness-Konventionen, Architektur §Verträge zwischen den Modulen,
  [Invariantenprüfung vom 21.12.](2026-12-21-slice-545-invariantenpruefung.md) und frühere Berichte zu Positionsbelegen.

---

## Findings

Keine neuen Codebefunde im geprüften Zusatzbaustein.

## Prüfergebnis

- Der interne Sammler erfasst den direkten fachlichen Mapzugriff nach der vorhandenen Schrittzählung. Der Wert
  wird einmal gelesen. Objektkennung, technische Eingangsgrößenberechnung und der bestehende Relationspfad
  verwenden ihre bisherigen Auswertungen. Der gemeinsame rekursive Auswerter behält die Behandlung von Werten und
  Fehlern, die Reihenfolge der Argumente und die Budgets. Ohne Beobachtung wird kein lokaler Sammler angelegt.
- Der reguläre und der beobachtete Kandidatenaufruf delegieren an denselben Pfad. Die zusätzliche Positionsmenge
  erhält den Bezug zum Kandidaten und dessen Positionsversion. Die bestehende deklarative Abhängigkeitsermittlung
  bleibt als separate Vergleichsgrundlage erhalten. Jede Regel und jedes Befehlsfeld erhält seine eigene Menge.
  Die zusätzlichen Listen und die Feldzuordnung sind unveränderliche Kopien. Es gibt keine Änderung öffentlicher
  Portsignaturen, von Persistenz, Audit oder Schutzentscheidung.
- Die neutralen Tests halten unabhängige Sollwerte und fachliche Positionsfolgen gegen beide Aufrufvarianten.
  Die Funktionsmenge wird gegen `RulePackageReader.OPERATIONS` abgeglichen. Die gebundene Prozessauswertung
  prüft getrennte Regel- und Feldmengen, Positionsversionswahl und fehlende Werte. Gleiche fachliche Wert- und
  Fehlerausgänge, Schrittzählung, Sonderwerte und unveränderliche Kopien sind geprüft.

## Beobachtete Laufbelege

Die regulären XML-Berichte für `EvaluatorPositionObservationTest` und `ProcessPositionObservationTest` nennen
auf beiden JDKs jeweils fünf Fälle ohne Fehler, Auslassung oder Fehlschlag. Die beiden Engine-PASS-Hashes des
geprüften Commits entsprechen dem Abschlussprotokoll des physischen `make test`-Laufs. `make spec-abdeckung`
meldete 2868 Fälle mit Kennung, 592 Festlegungen ohne Beleg und null Befunde. Die neuen Testbindungen stehen in
Sensorindex und Sensorbeschreibung. Gesamtgate und Gegenbeleg des Beobachters liegen zum Zeitpunkt dieser
statischen Prüfung noch beim Implementer. Der Review hat keine eigenen Tests ausgeführt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main` · Auswerter und Kandidatenaufruf | geprüft, ohne Befund |
| `blf/core/blf-engine/src/test` · neutrale Beobachtungsfälle | geprüft, ohne Befund |
| `harness/` und `docs/developer/spec-abdeckung.md` | geprüft, ohne Befund |
| `stempel/` · Engine-PASS-Hashes und Zuordnung der Testberichte | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein für den geprüften Beobachtungsbaustein. Für die Slice-Closure gilt der offene F-1 aus
dem bisherigen Verifikationsbericht. Die neue Positionsbeobachtung liefert einen begrenzten Zusatzbeleg.

**Übergabe:** Implementer schließt Gesamtgate und neutralen Gegenbeleg ab. Der Verifier prüft anschließend
den Baustein gegen die geltenden Anforderungen und vorhandenen Laufbelege. Der vollständige Herkunftsnachweis
und die bisherige Abnahmepflicht bleiben Gegenstände des laufenden Slice.
