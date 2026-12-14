# Nachverifikation für slice-422 · 2026-12-14

**Rolle** Verifier, Codex (GPT-6), im getrennten Arbeitsbaum nach `v7.0.0` ·
`regelwerk/modul-11-verification.md`.

**Stand** Prüfbereich `231397cb5..e2b338b67`, Merge-Basis mit `main` ist `1c42bd929`. Eingang sind V-1 aus
Verifikationsbericht `8d70bb411` und die Laufbelege des Implementers aus `nachschau-fix` und `verifier-fix`.

**Urteil** V-1 ist behoben. Die Inventarisierung aus der ersten DoD-Zeile ist vollständig. Die Scope-Grenzen
und die fachlichen Ergebnisse des Erstberichts gelten fort.

## Abgleich der Korrektur

Der Diff verschiebt genau eine unveränderte Tabellenzeile innerhalb des Slice-Plans. §3 führt
`AuditStoredGroupsTest.kt` einmal mit sieben Fällen in der sechs-spaltigen Dateitabelle. §7 führt dieselbe
Datei in der vier-spaltigen Tabelle mit den zwei isolierten Abweisungen durch den Mandanten-Supplement-Codec.
Das entspricht der Grenze aus N-1 und der Begründung der fehlenden Tags.

Ich habe die Fallannotationen je Datei gezählt, die eindeutigen Fälle der unabhängig erzeugten Fallliste
abgezogen und den Rest mit §7 verglichen. Jede Datei stimmt mit dem Inventar überein. Alle getaggten Fälle
tragen laut Fallliste `PASS` aus den Testeinheiten.

| Gegenstand | Fälle im Quellstand | Fälle mit Tag | Fälle ohne Tag laut §7 |
|---|---:|---:|---:|
| Beide Module | 422 | 376 | 46 |
| `AuditStoredGroupsTest.kt` | 7 | 5 | 2 |

## Fortgeltung der Belege

- `make gates -j2` ist mit Exit 0 auf `231397cb5` belegt. Die acht archivierten Belegdateien entsprechen ihren
  SHA-256-Summen. Der einzige Unterschied bis `e2b338b67` ist die Position der Zeile im Slice-Plan. Der
  eigenständige Doku-Check auf dem Korrekturstand ist grün. Der volle Gate-Lauf bleibt mit seinem Laufkopf
  `231397cb5` ausgewiesen.
- Die eingecheckte Matrix ist bytegleich mit dem archivierten Exemplar und die Fallliste aus dem ersten
  Verifikationslauf bytegleich mit dem zugehörigen Implementer-Beleg. Die Tag-Quellen, Werkzeuge, Spezifikationen
  und Teststempel sind identisch. Die Matrix enthält weiterhin 26 Unit-Nachweise zu SPEC-123.
- `make stempel-check` ist im Nachverifikations-Arbeitsbaum grün. Die Laufmetadaten wurden aus dem verifizierten
  Lauf übernommen. `make -o` nahm den bereits belegten Testlauf und die Fixture-Targets von der Wiederholung
  aus. Die Integrations- und Generatorstempel wurden vom Stempel-Sensor am neuen Stand geprüft. Es gibt keinen
  E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

Die Nachverifikation meldet keinen weiteren Befund. Für die Closure bleiben die im Erstbericht genannten
Pflichten zu Lerneintrag, Beobachtungs-Register, Risikoausgängen und Gate-Bezug zum Hauptzweig.
