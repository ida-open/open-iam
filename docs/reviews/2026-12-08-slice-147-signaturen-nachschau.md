# Review-Report: slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus — 2026-12-08

**Review-Art:** Code, Nachschau

**Gegenstand:** `6aaaa16ae8c6b1874e31f418259cbb90884b36da..a4350a4f510fcfada738f7bb2534d02ea9c99818`

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** GPT-6 · **Datum:** 2026-12-08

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

- Slice-147 §3, [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md), SPEC-532
  Nr. 3, 5 und 8, SPEC-121 Nr. 4.
- `AGENTS.md` (Hard Rules).
- Voriger Code-Review F-1 bis F-5 auf `6aaaa16a`.
- Frühere Gegenprobe `${'}' + "abc"}` des Laufverantwortlichen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6 | MEDIUM | Geschweifte Klammern in einem Blockkommentar entscheiden über das vermeintliche Ende einer Template-Einfügung. So scheitert eine erlaubte Quelle, während eine Einfügung mit Anführungszeichen ableitbar bleibt. | SPEC-532 Nr. 3 a und Nr. 5 | `tools/repo/ports/signaturtext.awk` · `else if (!templateChar && c == "{") interpolation++` | Ja, Probe A | Blockkommentar beeinflusst die Klammerzählung in Template-Einfügungen |
| F-7 | MEDIUM | Der festgelegte Input für SIG-08 `p/Rand.kt` wird durch eine abweichende Annotation und die Ergänzung weiterer Deklarationen ersetzt. Das Soll enthält ebenfalls Zusatzzeilen, sodass der Check das vorgeschriebene Paar aus unverändertem `Rand.kt` und exaktem Stand nicht belegt. | SPEC-532 Nr. 8 | `tools/repo/ports/signaturprobe.sh` · `@[Marker OtherMarker]`, `class LineBreaks {` | Ja, Abgleich mit den zwei wortgetreuen Blöcken zu SIG-08 | Verpflichtender Fixture-Text durch erweitertes Soll ersetzt |
| F-8 | MEDIUM | Bei fehlender Datei `signaturprobe.sh` endet der Check mit Exit 1. Der Aufruf der Selbstprobe erreicht den ERR-Handler in diesem Fall nicht. | SPEC-532 Nr. 5 und SPEC-121 Nr. 4 | `tools/repo/ports/port-signaturen.sh` · `source "$here/signaturprobe.sh"` | Ja, Probe B | Fehler beim Aufbau der Selbstprobe wird als Drift gemeldet |

### Reproduktion

A. In einer Kopie der geprüften AWK-Datei jede Zeile als eigene Kotlin-Datei an
`LC_ALL=C awk -f signaturtext.awk` übergeben, der Dateipfad kommt auf stdin.

```kotlin
val validComment = "${/* { */ 1}"
val invalidQuote = "${/* } */ "abc"}"
```

Die erste Zeile liefert Exit 2 mit der Meldung über Anführungszeichen in der Template-Einfügung.
Die zweite liefert Exit 0 und erscheint im Stand. In beiden Fällen liegt die erste Klammer im Kommentar.
Das jeweilige Ende der Einfügung ist die Klammer nach `1` bzw. nach `"abc"`.

B. In einer isolierten Archivkopie `signaturprobe.sh` vorübergehend umbenennen und
`bash tools/repo/ports/port-signaturen.sh check` aufrufen. Das unveränderte Rezept liefert Exit 1.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 | Der Stand enthält `{}` in der Folgezeile nach öffentlicher Funktion und Getter. Die private Funktion mit umgebrochener Klammer samt Rumpf entfällt. |
| F-2 und Gegenprobe des Laufverantwortlichen | `${'{'}` und `${'}'}` bleiben im Stand. `${'}' + "abc"}` liefert Exit 2. |
| F-3 | `val raw = """A""""` liefert Exit 0 und bleibt bytegleich in der Ausgabe. |
| F-4 | `@[Marker OtherMarker]` vor einer privaten Funktion entfällt zusammen mit der Deklaration. |
| F-5 | Ein vorgeschaltetes ausführbares `cp` mit Exit 1 führt zu Exit 2 und der Meldung über den fehlgeschlagenen Aufbau. F-8 betrifft einen anderen Einstieg in die Selbstprobe. |
| Unveränderter Stand | `make port-signaturen-check` mit den gepinnten Quellen und den unveränderten Rezeptzeilen lieferte in einer Archivkopie Exit 0. Der feste Review-Arbeitsbaum blieb sauber. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Blockkommentar beeinflusst die Klammerzählung in Template-Einfügungen
· Verpflichtender Fixture-Text durch erweitertes Soll ersetzt
· Fehler beim Aufbau der Selbstprobe wird als Drift gemeldet

## Verdikt

**Integrationsblockierend:** ja. Die früheren Repros sind korrigiert, drei Befunde bleiben am geprüften Stand offen.

**Übergabe:** Implementer erhält F-6 bis F-8. Die Nachschau umfasst das Signatur-Gate.
