# Review-Report: slice-816, dritte Vorab-Nachschau — 2026-12-30

**Review-Art:** Statische Nachschau zum verbliebenen Teil von F-2.

**Gegenstand:** Git-Baum `7ef8ebf290f1d8f84c4d5694c2e1c2efac7db025` gegenüber
`75091b98fb921b19921650fefa826c26b37cd62e` auf Basis von `631cce261` auf main.
Gelesen in einer eigenen Archivkopie des neuen Stands.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- F-2 der zweiten Vorab-Nachschau zu slice-816, Plan §3 A,
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 2,
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) im Entwurf und SPEC-542 Anm. 10 Nr. 6
  b).
- ID-Dateien der Shell und der Kotlin-Fixtures, vorläufige Beobachtung, abschließender Messabgleich,
  Erfolgsveröffentlichung und zugehöriger Testfall in `startprobe.py`.
- Vorgelegtes Protokoll `816-startprobe5.log`. Keine eigenen Testläufe.

## Nachschau

| ID | Ausgang | Beleg |
|---|---|---|
| F-2 | geschlossen | Bei laufendem Docker-Aufruf toleriert die Beobachtung zunächst unvollständige ID-Dateien. Der endgültige Aufruf `generator_ids(complete=True)` in `check_samples` verwirft den Lauf bei einer leeren, formal ungültigen oder doppelt auftretenden ID. Die Prüfung verlangt für jede eindeutige ID einen Messwert und liegt vor `publish`. Der Archivanteil war in der vorherigen Nachschau geschlossen. |

## Findings

Keine offenen Findings zum Prüfgegenstand.

## Grenzen des Nachweises

`test_incomplete_ids` legt jeweils neben zwei gültigen ID-Dateien eine leere Datei, eine gekürzte ID
oder eine doppelte ID vor. Er prüft beide Modi der Hilfsfunktion direkt. Die Auswahl des strikten Modus
in `check_samples` ist durch Lesen der Aufrufstelle belegt. Ein Auslassen des Arguments an dieser Stelle
würde den direkten Test der Hilfsfunktion grün lassen.

Das vorgelegte Protokoll meldet 14 erfolgreiche Fälle und nennt einen anderen HEAD als den geprüften Stand.
Es allein belegt keine Identität der ausgeführten Dateien mit dem Archivstand.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/belege/0241/` | Endgültige Auswertung der ID-Dateien, Messwerte und Reihenfolge der Freigabe geprüft, ohne weiteren Befund |
| `tools/repo/` und `referenzanwendung/src/durchstich/` | Übergabe der Pfade für die Generator-ID-Dateien geprüft, ohne weiteren Befund |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen. „Wirksame Grenzen ungeprüft“ ist im geprüften Umfang geschlossen.

## Verdikt

**Merge-blockierend:** nein für F-2. Die Nachschau trifft keine Aussage zur Verifikation, zu weiteren
Laufbelegen oder zur Annahme der ADR.
