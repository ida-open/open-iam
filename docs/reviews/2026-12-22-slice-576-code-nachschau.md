# Review-Report: slice-576, Nachschau — 2026-12-22

**Review-Art:** Code, mit dem Diff der Spezifikation; Nachschau zu F-1 und F-2.

**Gegenstand:** `bc68d4b8d..0ea64a8a7`, Zweig `slice-576`

**Skill:** `.harness/skills/reviewer.md` Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- [Code-Review vom 2026-12-22](2026-12-22-slice-576-code-review.md), F-1 und F-2; Nachtrag der Übergabe
- Plan slice-576, Zellen 2a und 3a, Reihenfolge der Läufe an der Closure
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `SPEC-513` Anm. 6 Nr. 3, 5 und 9 in der
  [Spezifikation](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
- `AGENTS.md` §3.6 bis §3.8, §4

---

## Ausgang der Findings

| Finding | Ausgang |
|---|---|
| F-1 (MEDIUM) | geschlossen: Regel und Code nennen dieselben Eingänge; mit der Zeile aus dem ersten Review fahren beide Sätze, enden mit Exit 2 und verlieren ihren Stempel |
| F-1, Klasse im Bestand | geschlossen: `fixtures-solid-check` führt `gradle.properties` ebenso; ein dritter Satz, der `gradlew` startet, existiert nicht |
| F-2 (LOW) | geschlossen im Plan: Er nennt den Stand der Matrix und die Folge `make integration-test`, dann `make spec-abdeckung`, beides vor dem Merge. Die Läufe selbst stehen bis zur Closure aus |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Der Lauf von `fixtures-solid-check` öffnet über Konsist auch Kotlin-Dateien außerhalb seiner Eingänge, etwa die Beispiele von `architecture-check`; ausgewertet werden allein die Pfade der Prüfliste. Das bestand vor dem Slice, und `SPEC-513` Anm. 6 Nr. 9 benennt die Abhängigkeit von einer Projektquelle als Grenze. | `SPEC-513` Anm. 6 Nr. 9 | `tools/repo/solid/pruefer/src/main/java/solid/Suppression.java` · „`scopeFromFiles(pfade)`“ | ja — `strace` unten | Eingang eines Fixture-Satzes fehlt |

## Fehlt noch ein Eingang des Gradle-Starts?

Nein. `strace` auf alle Dateizugriffe, auch auf fehlende Dateien, in einem Klon:

| Kandidat | Ergebnis |
|---|---|
| Wrapper: `gradlew`, JAR, Prüfsumme, `gradle-wrapper.properties` | gelesen, Eingang über `gradlew` und `gradle/wrapper/` |
| `gradle/jvm-targets.properties`, `tools/repo/tool-pins.txt` | gelesen, Eingang |
| `gradle-daemon-jvm.properties` | in der Wurzel nicht gesucht; Gradle nimmt sie aus dem geöffneten Build. Der gestellte Build entsteht im Lauf, der des Prüfers liegt mit `tools/repo/solid/pruefer/` im Eingang |
| `settings.gradle.kts`, `build.gradle.kts` der Wurzel | in `integration-probe.sh` nicht gelesen; bei beiden Sätzen öffnet `gradle.sh` mit `-p` einen anderen Build. Die Begründung der Regel trägt |
| Variablen der Umgebung | `gradle.sh` entfernt die in Nr. 5 genannten JVM-Optionen und setzt `JAVA_HOME` und `GRADLE_USER_HOME` selbst; übrige Variablen nennt Nr. 9 als Grenze |

## Proben

In Klonen von `0ea64a8a7`.

| Probe | Ausgang |
|---|---|
| Fünf Sätze im frischen Klon (drei neue, `solid`, `coverage`) | je Exit 0, `uebernommen PASS`; die Hashes passen |
| `integration-probe.sh`, `solid-fixtures.sh` unter `strace` | je Exit 0 |
| `systemProp.org.gradle.java.home=/nicht/da`, beide Sätze | je gefahren, Exit 2, Stempel gelöscht |

Zellen 2a und 3a, `stempel-probe.sh` gegen Mutationen von `SATZ_EINGANG`; intakt Exit 0, 1206 Prüfungen:

| Mutation | Zelle | Ausgang |
|---|---|---|
| `gradle.properties` fehlt bei `fixtures-solid-check` | 2a | Exit 1, 3 rot, genau an dieser Datei |
| `gradle.properties` fehlt bei `fixtures-integration-probe` | 2a | Exit 1, 3 rot, genau an dieser Datei |
| `gradle/wrapper` fehlt bei `fixtures-integration-probe` | 2a | Exit 1, 3 rot, genau an dieser Datei |
| `build.gradle.kts` zusätzlich bei `fixtures-integration-probe` | 3a | Exit 1, 3 rot, genau an dieser Datei |
| `gradle.properties` zusätzlich bei `fixtures-coverage-check` | 3a | Exit 1, 3 rot, genau an dieser Datei |

Die dritte und vierte Mutation sind eigene; der Plan nennt sie nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md`, Anm. 6 Nr. 3, 5, 9 und Historie | geprüft, ohne Befund: Die Herleitung folgt aus [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b) und dem Verhalten des Wrappers; Decken-Regel eingehalten |
| Suche nach zweiten Stellen: `fixtures-solid-check`, `gradle.properties` in Spezifikation, `harness/`, `docs/developer/`, `tools/repo/` | geprüft, ohne Widerspruch |
| `tools/repo/stempel.sh`, `tools/repo/stempel-probe.sh`, `tools/repo/solid-fixtures.sh` | geprüft, ohne Befund: Sollmenge der Probe steht unabhängig von `SATZ_EINGANG` |
| `harness/sensors/integration-test.md`, `harness/sensors/solid-check.md` | geprüft, ohne Befund: Eingänge wie in der Spezifikation |
| Messbericht | geprüft, ohne Befund: Er nennt, dass „Gefahren“ für den Stand vor den neuen Fällen gilt |
| `stempel/` (`AGENTS.md` §3.8) | geprüft, ohne Befund: Commit `0ea64a8a7` ändert allein Stempel |

## Nicht geprüft

- `make gates`, `make integration-test`, E2E; die Gate-Läufe des Nachtrags nur nach dessen Aussage.
- Ob eine fehlerhafte Kotlin-Datei außerhalb der Prüfliste `solid-fixtures.sh` rot macht (N-1).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Eingang eines Fixture-Satzes fehlt

## Verdikt

**Merge-blockierend:** nein. Die Verifikation kann beginnen.

**Übergabe:** an den Verifier; N-1 ohne erwartete Aktion. Vor dem Merge stehen die Pflichtläufe und die neu erzeugte
Matrix nach dem Plan aus. Der Report ersetzt keine Verifikation.
