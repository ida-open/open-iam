# Review-Report: slice-259 — Ausgangswert des Neuberechnungsvermerks — 2026-12-08

**Review-Art:** Code gegen Slice-Plan, Entscheidungen und Konventionen.

**Gegenstand:** Isoliert gelesener Korrekturdiff `18da1e4e..ef76672c`, auf Basis des
Hauptzweigstands `308a5234`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-259` und die Nachschau zur gemeinsamen Integration.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), SPEC-001, SPEC-235 Nr. 3,
  SPEC-386 Nr. 9, SPEC-387 Nr. 5, SPEC-441 Nr. 6 d),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und `AGENTS.md` §§3–6.

---

## Findings

Keine Befunde im Korrekturdiff.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `PostgresRecalculationData.kt` · Ausgangswert | Geprüft, ohne Befund. Der Codec schreibt einen pseudonymisierten Wert als JSON-Objekt mit genau einem Feld für die Form. Gleichlautender Text bleibt ein JSON-String. Boolesche und ganzzahlige Werte behalten ihre Form, ein fehlender Ausgangswert bleibt SQL-NULL. |
| `PostgresRecalculationData.kt` · Abweisung und Offenlegung | Geprüft, ohne Befund. Der letzte bestimmte Wert in SPEC-386 Nr. 9 ist vom aktuell unbestimmten Attributwert getrennt. Der Adapter weist `UndeterminedValue` vor der Ausführung der Schreibanweisung ab. Die Meldungen bei unzulässigen Typen und Formen sind inhaltsfrei. SPEC-387 Nr. 5 regelt die öffentliche Policy-Antwort, deren Pfad von dieser Änderung unberührt bleibt. |
| Adapter-Zeitreste | Geprüft, ohne Befund. Outbox und Neuberechnung verwenden dieselbe Paketkonstante mit 1.000 Nanosekunden je Mikrosekunde. |
| `PostgresRecalculationDurchstichTest.kt` | Geprüft, ohne Befund. Der Datenbankfall vergleicht nach getrennten Schreibtransaktionen die vollständige Rückgabe für Pseudonymform und gleichlautenden Text. Nach der Abweisung prüft er dieselbe festgeschriebene Zeile samt Version. Die Prüfung beobachtet den Port und die gespeicherte Wirkung über seinen Lesepfad. |

`git diff --check` lieferte keinen Befund. Der physische JSON-Text wurde anhand des Codecs gelesen. Die
Laufbelege bleiben beim Implementer und Verifier.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier prüft den PostgreSQL-Laufbeleg der korrigierten Fassung.
