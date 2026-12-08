# Review-Report: slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus — 2026-12-08

**Review-Art:** Code, Nachschau

**Gegenstand:** `a4350a4f510fcfada738f7bb2534d02ea9c99818..7174bae116916e434192f2ee4e6920c7b5da9e86`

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
- Vorige Nachschau F-6 bis F-8 auf `a4350a4f`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6a | MEDIUM | Ein verschachtelter Blockkommentar in einer Template-Einfügung kann sich über mehrere Zeilen erstrecken. Die Ableitung bricht bei einer gewöhnlichen Kotlin-Zeichenkette bereits an der ersten Zeilengrenze ab. | SPEC-532 Nr. 3 a/b und Nr. 5 | `tools/repo/ports/signaturtext.awk` · `if (mode == "string" \|\| mode == "char") fail` | Ja, Probe A | Ableitung unterbricht mehrzeilige Template-Einfügung |
| F-8 | MEDIUM | Eine fehlende Selbstproben-Datei führt trotz des verlegten `source` weiterhin zu Exit 1. Der ERR-Handler erzeugt beim fehlgeschlagenen Laden keine Meldung der Selbstprobe. | SPEC-532 Nr. 5 und SPEC-121 Nr. 4 | `tools/repo/ports/port-signaturen.sh` · `source "$here/signaturprobe.sh"` | Ja, Probe B | Fehler beim Aufbau der Selbstprobe wird als Drift gemeldet |

### Reproduktion

A. Die folgende Datei kompiliert mit der gepinnten Kotlin-Version 2.4.21. Liest
`LC_ALL=C awk -f signaturtext.awk` ihren Pfad von stdin, liefert es Exit 2 mit
`nicht abgeschlossenes Literal` in Zeile 1.

```kotlin
val validMultiline = "${/* {
  /* } { */
} */ 1}"
```

B. In einer isolierten Archivkopie `signaturprobe.sh` vorübergehend umbenennen und
`bash tools/repo/ports/port-signaturen.sh check` aufrufen. Das Rezept liefert Exit 1.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-6, einzeilige Reproduktionen | `${/* { /* } { */ } { */ 1}` liefert Exit 0. `${/* } /* } */ */ "abc"}` liefert Exit 2 am Anführungszeichen in der Einfügung. |
| F-6, Zeilenkommentar in Raw-String | Die Klammer nach `//` beeinflusst die Tiefe der Einfügung nicht. Die nachfolgende echte Klammer schließt die Einfügung. |
| F-7 | Ein Bytevergleich mit den zwei aus SPEC-532 extrahierten Blöcken bestätigte `Rand.kt` und sein Soll. Die Zusatzfälle folgen separat unter `Lexik-Rand`. |
| Unveränderter Stand | `make port-signaturen-check` mit allen 84 Hauptquelldateien und unveränderten Rezeptzeilen lieferte in der Archivkopie Exit 0. Der feste Review-Arbeitsbaum blieb sauber. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ableitung unterbricht mehrzeilige Template-Einfügung
· Fehler beim Aufbau der Selbstprobe wird als Drift gemeldet

## Verdikt

**Integrationsblockierend:** ja. F-7 und die einzeiligen F-6-Fälle sind korrigiert.
Die vollständige Behandlung mehrzeiliger Einfügungen und die Exit-Klassifizierung bei fehlender Selbstproben-Datei
bleiben offen.

**Übergabe:** Implementer erhält F-6a und F-8. Die Nachschau umfasst das Signatur-Gate.
