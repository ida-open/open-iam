# Review-Report: Lastenheft 0.114.0, Löschumfang in Aufträgen, dritte Nachschau — 2026-12-22

**Review-Art:** Nachtrag zur zweiten Nachschau, beschränkt auf die neu gefasste Regel zu Entzügen an anderen Objekten.

**Gegenstand:** Delta `f6d9da06d..0ab4f2066` in `spec/lastenheft.md`; Baustein `f3.patch` in der Fassung vom 2026-12-22,
12:48 Uhr, auf einen Export von `0ab4f2066` angewendet (passt ohne Konflikt).

**Skill:** `.harness/skills/reviewer.md` Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Report `2026-12-22-lastenheft-loeschumfang-nachschau-2.md` mit NN-1
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Glossar „Provisionierungsauftrag“

---

## Prüfung

| Frage | Ergebnis |
|---|---|
| Regel eindeutig | ja. Zugesagt sind das Ergebnis (jeder Entzug bleibt ausführbar) und die Grenze (eine Angabe bleibt nur, soweit und solange ein ausstehender Entzug sie braucht). Den Speicherort legt die Spezifikation fest. |
| Kein Auftrag trägt die Kennung | gedeckt: Das Kriterium verlangt den Entzug „je mit oder ohne deren externe Kennung“. NN-1 ist damit geschlossen. |
| Kriterium prüfbar | ja, in allen vier Läufen: Mitgliedschaft und Gruppe im Ziel, kein verworfener Auftrag zu I durch das Löschen, nach dem Entzug keine Kennung in Aufträgen zu I. |
| Entscheidung des Operators | unverändert: Entfernen aus Aufträgen jedes Zustands, regulär und nach einem Restore; interne Kennungen, Status und Zeitpunkte bleiben; verworfen werden allein nicht abgeschlossene Aufträge zum gelöschten Objekt. |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) | kein Widerspruch; neu gestellte Aufträge sind genannt und als vierter Lauf geprüft |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | kein Widerspruch; der Verweis auf p) lässt dessen Ausnahmen gelten, das Löschen fügt keine hinzu |
| [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | kein Widerspruch; Vorgabe, Scanner-Ausnahme und Bestätigung nennen denselben ausstehenden Entzug |
| `f3.patch` | trägt; sein Inhalt zu Kontozuordnungen ist unverändert, die Historie-Zeile führt den neuen Wortlaut |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NNN-1 | INFO | Ob ein Entzug die Kennung „braucht“, hängt vom Weg des Connectors ab. Während der Entzug aussteht, ist die Grenze deshalb erst prüfbar, wenn die Spezifikation je Weg festlegt, welcher Auftrag die Kennung trägt. Nach dem Entzug ist sie ohne diese Festlegung prüfbar. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/lastenheft.md` · „nur, soweit der ausstehende Entzug sie braucht“ | nein — Lesen | Festlegung für die Spezifikation |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, Historie-Zeile, Zeilenlänge in Delta und Baustein | geprüft, ohne Befund |
| Gates | `make docs-check-host` für diesen Report; sonst keine |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Festlegung für die Spezifikation

## Verdikt

**Merge-blockierend:** nein, weder das Delta noch `f3.patch`. Über F-2 und F-3 entscheidet weiter der Operator.

**Übergabe:** NNN-1 geht als Hinweis an den Verfasser der Spezifikation. Dieser Report ist ein Lauf-Beleg und ersetzt
keine Verifikation.
