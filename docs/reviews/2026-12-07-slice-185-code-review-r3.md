# Review-Report: slice-185, dritte Code-Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-2, F-6 und F-10 sowie zur Integration.

**Gegenstand:** `slice-185`, Stand `41d20b12f3b7d5667b2fe39648597610d5b4145c`.
Korrektur `e4fa1cc00804941a355bea4ae43894f9fc0dfab1` gegenüber `1caa7c01`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-185` §3 und zweite Code-Nachschau.
- [SPEC-481](../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse) Nr. 1–3 und
  [SPEC-222](../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).

---

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-2 | Erledigt. `AUQ-SC-02` liest die exakten Ausgangszähler für Mandant A, Mandant B und Installation. Alle bleiben bei verweigerter Abfrage gleich, auch mit gültigem Cursor oder einem Cursor aus B oder der Installation. Zugelassenes Lesen erhöht den Zähler von A. Die Gegenprobe liest B vor der Policy und liefert weiter `ACCESS_DENIED`. Ein vorhandener Fremdlesen-Defekt färbt neben SC-01 jetzt auch SC-02. |
| F-6 | Erledigt. `AVR-SC-02` vergleicht den vollständigen verbliebenen Ketteninhalt und die gesamte Liste der unveränderten Prüfpunkte. Deren Wertgleichheit umfasst Kennung des Kopfereignisses, Hashes, Sequenz und Signatur. Die neue Gegenprobe entfernt zusätzlich den älteren Prüfpunkt bei unverändert korrekter Kürzung der Ereigniskette. |
| F-10 und Integration | Erledigt. Die Planzeilen nennen die tatsächliche Grenze im Archiv sowie das letzte Ereignis beim gelöschten Mandanten. Der integrierte Sensor führt Audit- und Aussteller-Ports sowie Archiv und Rückführung. Die Testregistrierung und der Vergleich der exakten roten Fallkennungen bleiben erhalten. |
| Vorheriger Lauf | Das gesicherte JUnit-XML der Audit-Gegenproben aus dem R2-Lauf auf JDK 21 enthält 44 erfolgreiche Tests. Der integrierte R3-Lauf ist ein eigener Nachweis. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-2, F-6 und F-10 sind erledigt.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
