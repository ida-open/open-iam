# Review-Report: slice-648 — dritte Nachschau vom 2026-12-30

**Review-Art:** Unabhängige Nachschau von F-7 und F-8 am Korrekturdiff

**Gegenstand:** slice-648, Basis `fd878a861` auf `main`, eigener Archivabzug einschließlich
„Erreichbare Entzüge beim Zusammenlauf einmalig bestimmen“ und „Bestätigte Stempel und
Abdeckungsmatrix zur einmaligen Auswahl übernehmen“.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Erstbericht, erste und zweite Nachschau, Übergabe zur dritten Korrektur, slice-648 Abschnitte 1 bis 3,
  O18 a) aus slice-641, Z7, Z8, Z16 und Z17.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-401 Nr. 4 a) (5) und e), SPEC-462 Nr. 1
  bis 3.
  Die ergänzende Suche zu `BRANCH` und `EVALUATE_RULE` umfasst die Zulässigkeit von Sprüngen
  in `RulePackage.checkJumps` und fehlende Ergebnisse auf einzelnen Wegen.
- `AGENTS.md`, `.claude/agents/reviewer.md`, `.claude/commands/implement-slice.md` und `harness/README.md`.

## Ausgang der bisherigen Befunde

| ID | Ausgang | Nachschau |
|---|---|---|
| F-7 | geschlossen | `OpenRevocations.extend` vereinigt die eingehenden Bedingungen beim topologischen Besuch. Die Auswahl der Ziele benötigt keinen erneuten Durchlauf der Prozesswege. `ProcessStandwahl.chooseOpen` verwendet denselben Iterator für Prüfung und Auswahl. |
| F-8 | geschlossen | Das Klassen-KDoc in `ProcessStepReadCausesTest.kt` grenzt die offene Position auf den tatsächlich geprüften Kandidaten ein. |
| F-2 | ursprünglicher Gegenfall weiter geschlossen, weitere Variante in F-9 | Bei getrennten Wegen kann schon die Vorauswahl der ausgehenden Kanten das Ergebnis eines fremden Wegs verwenden. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-9 | HIGH | Ein zutreffendes Regelresultat auf einem getrennten Weg sperrt die geschuldete Alternative `otherwise` an einer Verzweigung ohne eigenes Resultat. Dadurch geht der erreichbare Entzug verloren und die betroffene Instanz scheitert. | SPEC-462 Nr. 3, SPEC-401 Nr. 4 a) (5) und e) | `OpenRoutes.kt` · `setOf(if (results[step.on]?.matched == true) step.then else step.otherwise)` und `OpenRevocations.kt` · `for (target in destinations)` | nein, die Gegenprobe zu F-2 hat einen Zusammenlauf vor der Verzweigung | Wegwechsel ohne passende Regelresultate |

### Begründung und Belege

**F-9.** Konkreter Aufbau in `ProcessRevocationTest` mit der vorhandenen Hilfsfunktion `startOpen`.

```kotlin
conditions = mapOf("frage" to equal("label", "6"))
val id = startOpen(
    branch("frage", "zusatz", "wahl"),
    rule("zusatz", "behalten"),
    branch("zusatz", "halt", "entzug", "wahl"),
    end, keep, count = 2,
)
```

`RulePackage.checkJumps` lässt den Bezug auf die in der Definition frühere Regel `zusatz` zu.
Auf N ist `frage` wahr. Die stets zutreffende Regel `zusatz` führt zu `behalten` mit Betroffenheit.
Auf O ist `frage` offen. `then` erreicht `zusatz` und direkt `behalten`, `otherwise` führt direkt
zu `wahl`. Kein Weg über `zusatz` erreicht `wahl`. Damit fehlt bei `wahl` das Ergebnis der Regel.
Nach SPEC-462 Nr. 3 führt `otherwise` zum Entzug. Erwartet sind die Auswahl dieses Wegs und
anschließend das Ende der Zuordnung mit `REVOKED_IN_DOUBT`.

`OpenRoutes.visit` wertet `zusatz` zuerst aus. An `wahl` fehlt ein Zusammenlauf, der `zusatz`
in `unknown` aufnehmen würde. Die Auswahl liest das globale positive Ergebnis und reicht allein
`halt` an `extend` weiter. Dort ist der Schnitt aus den möglichen Belegungen von `wahl` und
den zutreffenden Belegungen von `zusatz` leer. `entzug` fehlt schon in `destinations`.
Die Auswahl findet folglich kein Entzugsziel. Der Fehlerpfad endet mit `FAILED` und
`PROVENANCE_MISSING`. Diese Herleitung beruht auf dem Kontrollfluss im Archivabzug.
Der Gegenfall ist in den ausgewerteten Läufen nicht enthalten.

Die wiederkehrende Klasse verlangt Abdeckung der Verzweigungen mit und ohne ausgeführte
Bezugsregel sowohl an Zusammenläufen als auch auf getrennten Wegen bis zur Wirkung.

**F-7.** Die drei neuen Fälle materialisieren die Auswahl nach sechs Zusammenläufen vor
bestätigter Schreibung, Meldung oder widersprüchlicher Entscheidung. Das Entscheidungsdiagramm
bindet die erreichten Schritte an die mögliche Belegung und die bereits bestätigten Wirkungen
an den gelaufenen Anfang. Die Nachschau bestätigt den Wegfall der wiederholten Graphbesuche.
Die Größe eines Entscheidungsdiagramms hängt weiterhin von den Bedingungen und ihrer Reihenfolge ab.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process` · Zusammenläufe, Wirkungen, Belegungen und Auswahl außerhalb F-9 | geprüft, ohne Befund |
| `blf/testing/blf-testing` · Klassenaussage und Kandidatenaufruf | geprüft, ohne Befund |
| `docs/plan/planning` · Z16 b) | geprüft, ohne Befund |
| `docs/developer` · Abdeckungsmatrix | geprüft, ohne Befund |
| `harness` und `harness/sensors` · Bindung der neuen Fälle | geprüft, ohne Befund |
| `stempel` · Zuordnung zum Korrekturlauf | geprüft, ohne Befund |

Die JUnit-Berichte zeigen drei rote Fälle vor der Korrektur und 33 grüne danach.
Die separate Probe enthält 14 rote Mutationen, 33 grüne Kontrollfälle und einen grünen Vergleich
mit der Wahrheitstafel für drei Variablen. Das Protokoll des Implementers vom 30. Dezember,
11.32 bis 11.48 Uhr MEZ, belegt `make -k test contract-test integration-test spec-abdeckung stempel-check gates`
mit Exit 0. Die Matrix meldet keine Befunde, alle 23 Module erreichen die Untergrenze.
`git diff --check` gegen die Basis blieb leer. Die Nachschau wertete die vorhandenen Testläufe aus.
Die vollständigen E2E-Läufe gehören zur Closure.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wegwechsel ohne passende Regelresultate

## Verdikt

**Merge-blockierend:** ja, F-9.

**Übergabe:** Der konkrete Gegenfall liegt dem Implementer und der Koordination vor.
Die wiederkehrende Klasse geht an die Closure. Der Bericht enthält kein Urteil zur DoD.
