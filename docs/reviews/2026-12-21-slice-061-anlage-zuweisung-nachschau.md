# Review-Report: slice-061, Anlage und Zuweisung — Nachschau

**Review-Art:** Code, gezielte Nachschau der Befunde A-1 bis A-4.

**Gegenstand:** `99dae004c..0f31153b2`, fester Commit `0f31153b25691666e2d37f4d97ef3208bb88180b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — er zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [Teilreview Anlage und Zuweisung](2026-12-21-slice-061-anlage-zuweisung-code-review.md), A-1 bis A-4.
- SPEC-402 Nr. 7, SPEC-441 Nr. 4 g), SPEC-309 Nr. 3 k), SPEC-253 Nr. 10 c), PERS-CT-29, AGENTS.md §3.7.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md).
- Tatsächliche vorhandene Laufberichte `/tmp/061-insert-review-r8.log` und `/tmp/061-insert-review-docs-r9.log`.

## Findings der Nachschau

| Befund | Ausgang | Nachgeprüfter Beleg |
|---|---|---|
| A-1 | geschlossen | `KontoTest.kt`, der reguläre Fall „mit VERIFIED entsteht das Konto mit der Relation account_of, vorher nicht“ behält die Fach-, Versions-, Relations- und Paar-Orakel. Er prüft zusätzlich den tatsächlich gespeicherten VERIFIED-Auftrag samt dessen erwarteten Ursachen. In einer nachfolgenden Transaktion liest er die gebundene Standmenge für `$id` und jede angelegte Eigenschaft und vergleicht sie mit den Auftragsursachen. |
| A-2 | geschlossen | `ProzessHerkunftSpeicherTest.kt`, reguläre Speicherkomposition: Die bisherigen CONTINUE-Schritte, der tatsächliche APPLIED-Speicherzustand und der vollständige Prüfer von slice-545 bleiben erhalten. Die weitere reguläre, gebundene Transaktion bereitet die bereits vorhandene Zuweisung vor und wendet sie mit NO_EFFECT an. Danach liest der Fall die Standmenge in einer neuen Transaktion, beobachtet die zusätzliche reguläre Ursache und die unveränderte Zuweisung, Relation, Revision und Auditwirkung sowie weiter genau eine Meldung. Die tatsächliche Prozessinstanz erreicht DONE und hält genau eine Zuweisung. |
| A-3 | geschlossen | `StandCauseStoreContract.creation` prüft die weitere reguläre Anlage mit eigenem Objektschlüssel in abgebrochener Transaktion. Vor Abbruch sind Objekt und beide Erstträger tatsächlich lesbar. Danach fehlen Objekt und beide Erstträger im regulären Portzugriff. Derselbe Vertragsfall läuft in der echten gebundenen Memory- und PostgreSQL-Vertragskomposition. |
| A-4 | geschlossen | Die beiden KDocs in `AssignmentGateTest.kt` nennen jetzt ausdrücklich Standvereinigung bei NO_EFFECT ohne zusätzliche Fachwirkung bzw. Revisionserhöhung. Der Text stimmt mit dem tatsächlichen Verhalten überein. |

## Negativbefunde

- Kein neuer fachlicher Befund in den geprüften Korrekturen. Produktquellen in diesem gezielten Diff bleiben gleich.
- R8 Zeilen 781–784 und 797–804 weisen tatsächliche PASS-Läufe der vier betroffenen Unit-Einheiten an beiden JDKs aus.
  Ihre Hashes stimmen exakt mit den im geprüften Commit gespeicherten Stempeln überein. Zeile 1569 meldet 596 PASS
  und 0 FAIL. Der eingecheckte Memory-Bericht nennt PERS-CT-29 als PASS mit tatsächlichem Teilvermerk für Update
  und die zugeordneten Folgeslices.
- Die tatsächlich aufgerufene PostgreSQL-Basisprüfung desselben gemeinsamen Vertrags ist grün (R8 Zeilen
  1628–1632). Der tatsächliche Integrationshash `5669c15dbf214b255f81733ad2ec5390e3b5e447eea9c275d2947a86ebd87d1a`
  stimmt mit dem im Commit eingetragenen Stempel überein. Die DDL-Prüfung wurde vom passenden PASS-Stempel übernommen.
- R8 Zeile 2395 meldet die tatsächlich generierte Matrix mit 3021 Fällen und 0 Formbefunden. Zeilen 2504–2505
  melden je 3531 geprüfte Formen und 0 Befunde an beiden JDKs. Die Formfreigabe liegt im gesonderten Bericht.
- R8 meldete anschließend drei reine Umbruchbefunde in zwei früheren Nachschauberichten. Die drei tatsächlich
  korrigierten Zeilen liegen auf `0f31153b2` innerhalb der Grenze. Der separate R9-Dokumentationslauf meldet
  3360 geprüfte Dateien und 0 Befunde. Die Nachschau war lesend. Keine eigenen Sensorläufe oder Produktänderungen.

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

**Merge-blockierend:** nein, alle vier Befunde der gezielten Nachschau sind geschlossen. Die vollständige
Lieferung von slice-061 einschließlich Update, der noch ausstehenden Festlegung und der regulären Closure hat
ihren eigenen Prüfweg. Der bereits normierte Anlage- und Zuweisungsbauabschnitt ist bestätigt.
