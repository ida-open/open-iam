# Review-Report: slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus — 2026-12-08

**Review-Art:** Code, Nachschau

**Gegenstand:** Signaturprüfer in `7174bae116916e434192f2ee4e6920c7b5da9e86..b116ad97b0d3fa26e4b90a8a23c6e9aaa31e21d0`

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
- Vorige Nachschau F-6a und F-8 auf `7174bae1`.

## Findings

Keine Findings im geprüften Signaturprüfer-Delta.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-6a | Die mit Kotlin 2.4.21 bestätigte mehrzeilige Template-Einfügung mit verschachteltem Blockkommentar liefert Exit 0. Die Ausgabe nach dem Kopf ist bytegleich zur Eingabe einschließlich der LF innerhalb des Literals. |
| F-6a, negative Gegenprobe | Ein Anführungszeichen in der Einfügung nach dem Ende des mehrzeiligen Kommentars wird in Zeile 3 mit Exit 2 gemeldet. Ein unvollständiges gewöhnliches Literal außerhalb einer Einfügung scheitert weiterhin mit Exit 2. |
| Verwandter Lexerfall | Ein mehrzeiliger Raw-String als Parameterstandardwert, mit Leerzeile und Einrückung im Literal sowie Rumpföffnung in der Folgezeile, stimmt mit dem separat formulierten Soll bytegenau überein. |
| F-8 | Das Originalrezept liefert bei vorübergehend fehlender `signaturprobe.sh` Exit 2 und die Meldung über die fehlende oder unlesbare Selbstprobe. Ein injizierter `cp`-Fehler im Probenaufbau liefert weiterhin Exit 2. |
| Unveränderter Stand | `make port-signaturen-check` mit allen 84 Hauptquelldateien und unveränderten Rezeptzeilen lieferte in einer Archivkopie Exit 0. Der feste Review-Arbeitsbaum blieb sauber. |

### Beleg für F-6a

```kotlin
val validMultiline = "${/* {
  /* } { */
} */ 1}"
```

Der Scanner lief in der Archivkopie mit `LC_ALL=C awk -f signaturtext.awk`, der Pfad zur Kotlin-Datei kam auf stdin.
Für die negative Gegenprobe wurde `1` durch `"abc"` ersetzt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Integrationsblockierend:** nein. F-6a und F-8 sind auf `b116ad97` behoben.

**Übergabe:** Der Bericht deckt den Signaturprüfer ab. Die Prüfung des Katalogs und des Maven-Verbrauchers liegt
außerhalb dieser Nachschau.
