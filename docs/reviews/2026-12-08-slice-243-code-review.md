# Review-Report: slice-243 — 2026-12-08

**Review-Art:** Code und Plan gegen Spezifikation, Entscheidungen und Konventionen.

**Gegenstand:** `slice-243` · `c0651af6..42a6293230120ea3336a138b7c22dc45cf195c5d`

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** Codex · **Datum:** 2026-12-08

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

- `slice-243` und Plan-Commit `cffe7ef7`, die Übergabe aus `slice-173` sowie die früheren Runtime-/UVP-Reviews.
- Lastenheft zur
  [Framework-Initialisierung](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  zum [Regelkatalog](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  und zu [Port-Contracts](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `SPEC-456`, `SPEC-403`, `SPEC-238`, `SPEC-428`, `SPEC-126`, `SPEC-443`, `SPEC-463`, `SPEC-123` und `SPEC-299`.
  Architektursicht `ARC-023` und `ARC-082`, Entscheidungen zur Komposition und zur Wiederholung von Commands.
- `AGENTS.md` §§3 und 6, Reviewer-Berichte zu `slice-173` und `slice-198`.
- Statische Prüfung des festen Arbeitsbaums. Die Ausführung der JDK-Matrix und der Durchstiche läuft getrennt.

---

## Findings

Die Spalten folgen `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form und dem Reviewer-Skill §Output-Schema.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue `BLR-SC-08`-Reihe erwartet bei einer unbekannten ID den Schemaversions- bzw. Nichtexistenzcode mit `full()`, obwohl `mayReadType` für die Fixture lediglich `ANY_OF_TYPE` zusagt. Das Double gibt schon einem allein für die einzelne unbekannte ID berechtigten Aufrufer `OBJECT_NOT_FOUND`, und derselbe Fehler bleibt in der neuen Testreihe grün. | `SPEC-126` Existenzaussagen, `SPEC-456` Nr. 1 und `RuntimeFixture.principal` | `RuntimeScenarios.kt` · `Lookup(reader, missing, wrongVersion` und `MemoryRuntime.kt` · `private fun mayRead` | ja — `make contract-test` mit einem gezielt auf Einzelobjekte beschränkten Leserecht | Pflichtfall widerspricht der Zusage |
| F-2 | MEDIUM | `UVP-SC-08` übernimmt die Bestätigung zunächst mit `confirmer` ohne `calculated.value.read`, wiederholt aber denselben Befehl mit `context` aus `all(...)` und zusätzlicher Leseaktion. Ein Adapter kann bei der Wiederholung zusätzlich diese Aktion verlangen und beide Aufrufe bestehen, obwohl die Berechtigungsfragen des Erstaufrufs erneut zu prüfen sind. | `SPEC-403` Nr. 2 und 4, `SPEC-443` Nr. 4 | `UndeterminedConfirmScenarios.kt` · `port.confirm(context, low, "a", digest, "cmd-1")` | ja — `make contract-test` mit einem Gegenadapter, der allein im Replay-Zweig die zusätzliche Aktion fordert | Prüfumfang kleiner als die Zusage |
| F-3 | MEDIUM | Bei berechtigter Auswertung eines vorhandenen Objekts mit `rulePackageVersion="a/b"` weist das Double ein bisher unbekanntes Paket bereits mit `RULE_SNAPSHOT_UNAVAILABLE` ab. `BLR-SC-04` prüft die fehlerhafte Versionsform ausschließlich an einem vorhandenen Paket, sodass der geforderte `SCHEMA_VALIDATION_FAILED` bei unbekanntem Paket unbeobachtet bleibt. | `SPEC-456` Nr. 3, `SPEC-463` Nr. 1 a) | `MemoryRuntime.kt` · `val pack = packagesOf(tenantId)[request.packageId]` und `RuntimeScenarios.kt` · `for (version in listOf("", "a/b"` | ja — `make contract-test` mit berechtigter Auswertung und beiden Versionsformen für dasselbe unbekannte Paket | Wächter-Rand |
| F-4 | MEDIUM | Der Plan übergibt den produktiven UVP-Initialisierungs- und Mandantenschutz, unabhängige Policy-Leserechte und den Bestätigungsakteur an W004. Die Zielzeile trägt für den Port nur den kanonischen `previewDigest`, sodass die spätere Welle die übrigen benannten Prüfungen aus ihrer Planung nicht übernehmen kann. | Schritt 24 des Implementer-Commands, `SPEC-403` Nr. 2 und 4, `SPEC-123` | `slice-243` §3 · `Auslöser ist die Ausführung der Bestätigungs- und Auditpfade`; Roadmap · `Auslöser: produktive Vorschau von` | nein — Textabgleich zwischen dem auslösenden Plan und der Roadmap-Zeile | Trigger nennt Slice, der ihn nicht trägt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| BLF-Testkit · `RuntimeScenarios`, `RuntimeReadScenarios` | Für READY vor Kontextprüfung, Adressform vor Index, Regel- und Wirkungsfolge und das isolierte Rejection-Orakel von `BLR-SC-06` geprüft, ohne weiteren Befund. |
| BLF-Testkit · `UndeterminedValueScenarios`, `UndeterminedConfirmScenarios` | UUID-Vergleich beider Hälften, Attributfolge, Cursor-Grenzformen, gefilterte Restseiten und getrennte Preview-/Confirm-Aktionen im Erstaufruf geprüft, ohne weiteren Befund. |
| BLF-Testkit · Gegenadapter und Katalog | Das Delta der privaten Trace-Zerlegung behält Ausgänge und gezielte Defekte. Das Rejection-Gegenbeispiel ändert den nicht simulierenden Ergebnispfad; seine tatsächliche Treffermenge bleibt Teil der separaten Laufprüfung. |
| Produkt- und Portmodule | Geprüft, ohne Befund. Der Review-Diff enthält Testkit-Code und Dokumentation. |
| Entwicklerdokumentation und Harness | Die Sensorzeile hält die Zuordnung zu den neuen Fallfamilien. Die Dokumente markieren die produktive Auditgrenze; der Übergang in die Roadmap ist F-4. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Pflichtfall widerspricht der Zusage · Prüfumfang kleiner als die Zusage ·
Wächter-Rand · Trigger nennt Slice, der ihn nicht trägt

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-3 betreffen die fachlichen Orakel und ihre Gegenproben. F-4 verlangt den
konkreten Träger im Planungsteil vor der Closure.

**Übergabe:** F-1 bis F-3 gehen an den Implementer. F-4 geht an den Planner. Ein gezielter unabhängiger Nachlauf
prüft die Korrekturen am neuen festen Stand. Die DoD-Verifikation erfolgt in einem eigenen Lauf.
