# Review-Report: slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus — 2026-12-08

**Review-Art:** Code

**Gegenstand:** Slice-147 · Signaturprüfer · `88c2c7fa..6aaaa16ae8c6b1874e31f418259cbb90884b36da`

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

- Slice-147 §3 (Signaturstand).
- SPEC-532 Nr. 2–8, SPEC-121 Nr. 4 und
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).
- `AGENTS.md` (Hard Rules).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Beginnt die öffnende Rumpfklammer in der nächsten Zeile, trägt der Stand den ganzen Funktions- oder Getter-Rumpf. Bei einer privaten Funktion verbleibt der Rumpf ohne Deklaration. | SPEC-532 Nr. 3 c/d | `tools/repo/ports/signaturtext.awk` · `start = blockStart(code, i, hidden)`, `if (!joinNext) emit(joined, joinedMarks)` | Ja, Probe A | Blockrumpf mit umgebrochener Öffnung bleibt im Signaturstand |
| F-2 | MEDIUM | Eine öffnende Klammer in einem Char-Literal einer Template-Einfügung erhöht deren Verschachtelung. Die Abschlussquote des äußeren Strings löst einen Ableitungsfehler aus. | SPEC-532 Nr. 3 a und Nr. 5 | `tools/repo/ports/signaturtext.awk` · `if (c == "{") interpolation++` | Ja, Probe B | Char-Literal beeinflusst die Klammerzählung in Template-Einfügungen |
| F-3 | MEDIUM | Ein Kotlin-Raw-String mit einem abschließenden Anführungszeichen wird mit Exit 2 verworfen. Die ersten drei von vier Anführungszeichen beenden den Raw-String, das vierte beginnt fälschlich ein weiteres Literal. | SPEC-532 Nr. 3 a und Nr. 5 | `tools/repo/ports/signaturtext.awk` · `mode == "raw" && three ==` | Ja, Probe C | Schlussquote im Raw-String beendet ein Literal vorzeitig |
| F-4 | MEDIUM | Eine gruppierte Annotation vor einer privaten Deklaration bleibt allein im Stand. Eine Änderung der Annotation an dieser privaten Funktion erzeugt Drift. | SPEC-532 Nr. 3 b/c und Nr. 5 | `tools/repo/ports/signaturtext.awk` · `function annotationEnd`, `/^@[[:alnum:]_.:]+/` | Ja, Probe D | Gruppierte Annotation einer privaten Deklaration bleibt sichtbar |
| F-5 | MEDIUM | Scheitert der Kopiervorgang der Selbstprobe mit Exit 1, meldet der Check Exit 1 ohne Diff. Dieser Exit ist einer Abweichung des Stands vorbehalten. | SPEC-532 Nr. 5 und SPEC-121 Nr. 4 | `tools/repo/ports/signaturprobe.sh` · `cp -R "$vorher" "$probe"`, `tools/repo/ports/port-signaturen.sh` · `selbstprobe` | Ja, Probe E | Fehler beim Aufbau der Selbstprobe wird als Drift gemeldet |

### Reproduktion

Die Quellproben A–D nutzen die bytegleiche AWK-Datei aus dem geprüften Commit in einem
Wegwerfverzeichnis. Eine `Probe.kt` mit dem jeweiligen Text wird dort über
`printf '%s\n' 'modul blf-api' Probe.kt | LC_ALL=C awk -f signaturtext.awk` gelesen.

A. Die Ableitung enthält `return 42`, `return 31` und `return field`.

```kotlin
package p

class Port {
    fun publicCall(): Int
    {
        return 42
    }
    private fun hidden(): Int
    {
        return 31
    }
    var mode: Int = 0
        get()
        {
            return field
        }
        private set
}
```

B. `val message = "${'{'}"` ergibt Exit 2 und `Anführungszeichen in einer Template-Einfügung`.

C. `val raw = """A""""` ergibt Exit 2 und `nicht abgeschlossenes Literal`.

D. Die private Deklaration entfällt. Ihre Annotation bleibt als `@[Marker OtherMarker]` stehen.

```kotlin
package p

@Target(AnnotationTarget.FUNCTION)
annotation class Marker
@Target(AnnotationTarget.FUNCTION)
annotation class OtherMarker

@[Marker OtherMarker]
private fun hidden() {}
```

E. In einer Kopie der Quellen und Werkzeuge des geprüften Commits ein ausführbares Skript
`cp` mit `exit 1` vor den übrigen `PATH` stellen. Das Check-Rezept
`bash tools/repo/ports/port-signaturen.sh check` endet mit Exit 1. Mit unverändertem `PATH` endet es mit Exit 0.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Dateiauswahl und Reihenfolge | Die geordneten Dateipfade des committeten Stands stimmen mit den 51 BLF- und 33 IAM-Kotlin-Hauptquellen überein. |
| Erststand und Schreiben | Im isolierten Archiv mit den unveränderten Make-Rezepten bestand `make port-signaturen-check`. Anschließendes Schreiben erzeugte einen bytegleichen Stand. SIG-07 prüft eine fehlgeschlagene Ableitung gegen die alten Bytes. |
| Canonical Fixture und Pflichtfälle | SIG-01 bis SIG-08 verwenden die produktiven Funktionen. Eine isolierte Kopfzeilenmutation von `format 1` auf `format 0` löste SIG-01 und Rezept-Exit 2 aus. |
| Abgrenzung der Sichtbarkeit | Der Stand erhält den privaten Primärkonstruktor von `CauseSet` sowie die Deklarationen als `fun interface`. |
| Sensorbindung | Das Target ist in `GATE_CHECKS` und in §Sensors eingetragen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Blockrumpf mit umgebrochener Öffnung bleibt im Signaturstand
· Char-Literal beeinflusst die Klammerzählung in Template-Einfügungen
· Schlussquote im Raw-String beendet ein Literal vorzeitig
· Gruppierte Annotation einer privaten Deklaration bleibt sichtbar
· Fehler beim Aufbau der Selbstprobe wird als Drift gemeldet

## Verdikt

**Integrationsblockierend:** ja. Fünf reproduzierte Verstöße gegen SPEC-532.

**Übergabe:** Implementer erhält die Befunde, der Verifier den Folgestand. Der Lauf prüfte den Teilstand
des Signaturprüfers. Der feste Review-Arbeitsbaum blieb unverändert. Die Laufproben erfolgten ausschließlich
in `/tmp`.
