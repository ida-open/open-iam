# Slice 787 · Nachweis für V-1

`/tmp/verification787.md` nennt den fehlenden Rotbeleg in O19 als einzigen Befund. Der Fall „ein tokenisierter Wert
ohne Eintrag ist vorhanden und sich selbst gleich“ in `ProcessOriginalPseudonymTest.kt` prüft der Reihe nach `eq`,
`ne`, `exists` und `isNull`. Die Probe zum Selbstvergleich erreicht nur den ersten Durchlauf. Hier bleiben die
beiden Gleichheitsoperationen unverändert.

## Aufbau

- Geprüfter Quellstand ist die Basis `5a043f04a` auf `main` mit den Änderungen des Zweigs `slice-787` bis
  „JVM-Sollformen und Laufbelege für die korrigierten Vergleiche nachziehen“
  (`34920cfa6e7605dc47d9f475a4db5f36ffca85fa`).
- In der Wegwerfkopie `/tmp/787-revred` wurde `Evaluator.evaluatedCall` für zwei getrennte Läufe jeweils aus dem
  unveränderten Stand aufgebaut. Bei genau einer Operation ersetzt die Probe den Argumentwert durch `null`, wenn
  der Operand `ProtectedEquality.Calculated` und sein Modus `TOKENIZED` ist. Gespeicherte Token und die jeweils
  andere Operation bleiben unberührt.
- Die Testklasse ist unverändert. `make test` lief mit einem nur in der Kopie gesetzten Filter in
  `tools/repo/gradle.sh` auf `:blf-testing:test` und `ProcessOriginalPseudonymTest`. Die beiden Patches enthalten
  auch diesen Filter. Jede Probe lief mit eigener Gradle-Ablage der Wegwerfkopie und mit gemeinsamer
  Speicherbuchung, 4 GiB und 300 % CPU in einem eigenen systemd-Scope.
- Die regulären Läufe beider JDKs bestätigen den vollständigen unmutierten Test einschließlich O19. Je zehn Tests
  liefen fehlerfrei. Die JUnit-Berichte stehen unter `/tmp/787-O19-green-test.xml` und
  `/tmp/787-O19-green-testJdk25.xml`. Der zugehörige vollständige Lauf steht in `/tmp/787-reviewgate.log`. Zwischen
  ihm und `34920cfa6` ändern sich nur Planumbruch, Matrix, JVM-Sollformen und Stempel.

## Ergebnisse

Beide Mutationen treffen in O19 die Prüfung `assertEquals("COMPLETED", advance().status, op)` in Zeile 164. Der
Operator in der Fehlermeldung belegt die erreichte Iteration.

| Geänderte Operation | Beobachtung | Diff, Lauf und JUnit-Bericht |
|---|---|---|
| `exists` | `exists ==> expected: <COMPLETED> but was: <RUNNING>` | `/tmp/787-O19-exists.patch`, `/tmp/787-O19-exists.log`, `/tmp/787-O19-exists.xml` |
| `isNull` | `isNull ==> expected: <COMPLETED> but was: <RUNNING>` | `/tmp/787-O19-isNull.patch`, `/tmp/787-O19-isNull.log`, `/tmp/787-O19-isNull.xml` |

Je Lauf melden die JUnit-Berichte zehn ausgeführte Tests ohne Überspringen, genau einen Assertion-Fehler und keine
sonstigen Fehler. Der Gradle-Test schlägt jeweils wegen O19 fehl, `make test` endet mit Exit 2. Die Patches
unterscheiden sich fachlich nur beim Operator. Damit sind die beiden unabhängigen Rotbelege für „fehlende Form gilt
als fehlender Wert“ vorhanden. Die Wegwerfkopie ist wieder auf ihrem unveränderten Stand. Aus ihr wurde kein
Stempel übernommen. Der Slice-Arbeitsbaum blieb unverändert.
