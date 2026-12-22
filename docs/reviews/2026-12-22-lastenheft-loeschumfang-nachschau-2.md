# Review-Report: Lastenheft 0.114.0, Löschumfang in Aufträgen, zweite Nachschau — 2026-12-22

**Review-Art:** letzte Gegenlesung, beschränkt auf N-1, N-2, N-8 und neue Widersprüche.

**Gegenstand:** Delta `de9f0934d..f6d9da06d` in `spec/lastenheft.md`; Baustein `f3.patch`, auf einen Export von
`f6d9da06d` angewendet (passt ohne Konflikt). Die Bausteine zu berechneten Werten sind nicht Gegenstand.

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

- Report `2026-12-22-lastenheft-loeschumfang-nachschau.md` mit N-1 bis N-8
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

---

## Ausgang der Findings

| Finding | Ausgang |
|---|---|
| N-1 | geschlossen. Die Abweichung vom Vorschlag ist berechtigt: Dessen Wortlaut ließ keinen Ort für die Kennung, solange der ausführende Auftrag nicht besteht. |
| N-2 | geschlossen: Die Bestätigung des Datenschutzbeauftragten nennt die bis zum Ausführen eines Entzugs verbleibenden Angaben. |
| N-8 | geschlossen in `f3.patch`: Ausgenommen sind allein Audit-Ereignisse mit internen Kennungen, passend zu [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e). |

## Die Regel in den vier Läufen

| Lauf | Wo die Kennung steht | Trägt |
|---|---|---|
| Offener Auftrag beim Löschen | allein im offenen Auftrag; der erfolgreiche verliert sie | ja |
| Erneut angewendete Löschung nach einem Restore | wie im ersten Lauf | ja |
| Auftrag entsteht erst nach dem Löschen | bis dahin im vorhandenen erfolgreichen Auftrag, danach allein im neuen | ja |
| Verworfen und neu gestellt | bis zum Neustellen im verworfenen Auftrag, danach allein im neuen | ja |

Prüfbar ist die Regel über die Mitgliedschaft im Ziel und den Inhalt der Aufträge zu I, vor und nach dem Entzug.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NN-1 | INFO | Führt kein Auftrag zum anderen Objekt die Kennung, etwa bei einem übernommenen Konto mit schon vorhandener Mitgliedschaft, nennt der Text keinen Ort für sie. Die Pflicht zum Entzug bleibt. Wie das System sie dann erfüllt, kann die Spezifikation festlegen; der Vertrag muss dafür nicht geändert werden. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) | `spec/lastenheft.md` · „in einem schon vorhandenen, auch einem abgeschlossenen“ | nein — Lesen | Randfall für die Spezifikation |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Delta gegen [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p), „Löschumfang“, „Löschen nach Restore“ und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | geprüft, ohne Widerspruch |
| `f3.patch` gegen [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) bis e), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | geprüft, ohne Widerspruch |
| Decken-Regel, Historie-Zeile, Zeilenlänge | geprüft, ohne Befund |
| Gates | `make docs-check-host` für diesen Report; sonst keine |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Randfall für die Spezifikation

## Verdikt

**Merge-blockierend:** nein, weder das Delta noch `f3.patch`. Ob `f3.patch` übernommen wird, entscheidet der Operator
mit F-3; F-2 bleibt davon unberührt offen.

**Übergabe:** NN-1 geht als Hinweis an den Verfasser der Spezifikation. Dieser Report ist ein Lauf-Beleg und ersetzt
keine Verifikation.
