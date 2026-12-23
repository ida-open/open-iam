# Review-Report: Lastenheft 0.115.0 (Entwurf), berechnete Werte anderer Objekte, Nachschau — 2026-12-22

**Review-Art:** Nachschau eines Entwurfs vor der Entscheidung des Operators.

**Gegenstand:** `spec/lastenheft.md` im Delta `0e79ced38..0654b9af3` (Fassung „Ja“: der Wert bleibt für spätere Entzüge)
und der Baustein `b1-nein.patch` darauf (Fassung „Nein“: er bleibt nur für ausstehende). Der Baustein passt ohne
Konflikt.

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

- Report `2026-12-22-lastenheft-berechnete-werte-review.md` mit B-1 bis B-5
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (auch in der Fassung 0.114.0),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

Der Operator hat weder über B-1 noch über die Änderung entschieden. Dieser Report nimmt beides nicht vorweg.

---

## Ausgang der früheren Findings

| Finding | Ausgang |
|---|---|
| B-1 | geschlossen in „Ja“. Der Maßstab des Verfassers ist besser als der vorgeschlagene: Was das System zuletzt erfolgreich geschrieben hat, weiß es selbst; was das Ziel gerade führt, müsste es erst lesen. In „Nein“ ist das Scheitern offen benannt, mit C-1 und C-2. |
| B-2 | geschlossen: Die Gründe für das Ausbleiben sind abschließend genannt. |
| B-3 | geschlossen: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) nennt Auslöser und Ende, der fünfte Lauf prüft es. |
| B-4 | geschlossen: Der Zustand von Y folgt aus „eine Eingabe unbestimmt ist“ und steht im Kriterium. |
| B-5 | Hinweis an die Spezifikation, unverändert |

## Findings

| ID | Fassung | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| C-1 | Nein | MEDIUM | Die neue Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nennt jeden „nach dem Löschen eines anderen Objekts entfernten Wert“. Sie ist weder auf berechnete Werte noch auf später entstehende Entzüge begrenzt. Entfernt eine Umsetzung die Kennung einer Gruppe zu früh, kann sie sich darauf berufen; das schwächt die Zusage aus 0.114.0. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | `b1-nein.patch` · „ein Entzug, dem ein nach“ | nein — Lesen | Ausnahme weiter als gemeint |
| C-2 | Nein | MEDIUM | Das Kriterium lässt die Sperre in Z1 auch im dritten Lauf scheitern. Dort ist die Neuberechnung noch nicht beendet, der geltende Wert also noch vorhanden, und die Abbildung liefert ihn. Nach der Regel fehlt dem Entzug nichts, die Sperre muss gelingen. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) | `b1-nein.patch` · „gelingt im dritten oder vierten die Sperre in Z1 nicht“ | nein — Lesen | Kriterium schwächer als die Regel |
| C-3 | beide | LOW | „spätestens damit“ bezieht sich dem Wortlaut nach auf die gescheiterte Neuberechnung. Gemeint ist auch die gelungene. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/lastenheft.md` · „entfällt der Wert spätestens damit“ | nein — Lesen | Unklarer Bezug |

**Szenario zu C-1:** I ist aus der Gruppe O zu nehmen, O wird gelöscht, und die Umsetzung entfernt die Kennung sofort
aus allen Aufträgen. Der Entzug scheitert, I bleibt Mitglied. Das Kriterium aus 0.114.0 verbietet das, die Ausnahme in
p) erlaubt es.

**Szenario zu C-2:** O wird gelöscht, die Neuberechnung steht aus, X wird wegen eines Vorfalls gesperrt. Die Umsetzung
sieht nur in den Aufträgen nach, findet den Wert nicht und lässt die Sperre in Z1 scheitern. Der Nachweis bleibt grün.

## Prüfung

| Frage | „Ja“ | „Nein“ |
|---|---|---|
| Regel eindeutig | ja, bis auf C-3 | ja, bis auf C-1 und C-3 |
| Fünf Läufe mit Z1 und Z2 prüfbar | ja; Z1 zeigt den Bedarf, Z2 die Grenze, und jede Gegenprobe trifft einen eigenen Fehler | ja, bis auf C-2 |
| Zusage aus 0.114.0 zu ausstehenden Entzügen | unverändert; der Zusatz gilt allein für berechnete Werte | in [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) unverändert, in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) durch C-1 geschwächt |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | kein Widerspruch | C-1, sonst kein Widerspruch |
| Trägt für sich | ja | ja, nach C-1 und C-2 |

Im dritten Lauf von „Ja“ entfällt der alte Wert auch dann zu Recht, wenn die Sperre ihn zuletzt geschrieben hat: Nach
der gelungenen Neuberechnung liefert die Abbildung den neuen Wert, und jeder Entzug ist ohne den alten ausführbar.

## Formulierungsvorschläge

**Kürzere Regel für „Ja“**, gleiche Zusage, in zwei Absätzen statt einem; ersetzt den Text ab „Entfernt werden auch“ und
behebt C-3:

> „Entfernt werden auch Werte berechneter Attribute anderer Objekte
> ([LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)), in die ein
> Attribut des gelöschten Objekts allein über Berechnungen, auch mehrere, eingegangen ist. Der geltende Wert wird neu
> berechnet. Gelingt das nicht, weil das Zurückschreiben abgewiesen wird, eine Eingabe unbestimmt ist oder die
> Wiederholungen erschöpft sind, entfällt er, und das Attribut gilt als unbestimmt
> ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l)). Aus früheren Versionen, die selbst bestehen
> bleiben, entfällt der Wert spätestens mit dem Ende der Neuberechnung.“

> „In Aufträgen zu anderen Objekten bleibt eine Angabe des gelöschten, etwa die externe Kennung einer Gruppe oder ein
> solcher berechneter Wert, nur, soweit und solange ein ausstehender Entzug sie braucht, weil auch Abbildung und Lesen
> im Ziel sie nicht ersetzen. Ein berechneter Wert bleibt ebenso für einen später möglichen Entzug, solange das System
> ihn im Ziel zuletzt erfolgreich geschrieben und seither weder ersetzt noch entfernt hat. Nicht entfernt werden die
> externe Kennung des anderen Objekts, auch wenn sie so berechnet ist, und Werte in nicht berechneten Attributen anderer
> Objekte, auch in deren Versionen und Aufträgen.“

**Für „Nein“** entfällt darin der Satz „Ein berechneter Wert bleibt ebenso …“; an seine Stelle tritt:

> „Nicht zugesagt ist, dass ein später entstehender Entzug, etwa eine Sicherheitssperre, gelingt, wenn ihm ein so
> entfernter berechneter Wert fehlt; er gilt nie als erfolgreich und wird gemeldet.“

**C-1**, in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p):

> „ein erst später entstehender Entzug, dem ein nach
> [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) entfernter berechneter Wert fehlt,“

**C-2**, im Kriterium von „Nein“:

> „ebenso jede Sperre in Z2 und die im dritten Lauf in Z1; […] gelingt im vierten die Sperre in Z1 nicht, gilt ihr
> Auftrag nicht als erfolgreich und ist gemeldet.“

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umbrochene Absätze in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | geprüft, kein Wortlaut verloren |
| Decken-Regel, Version im Kopf, Historie-Zeile beider Fassungen, Zeilenlänge | geprüft, ohne Befund |
| Gates | `make docs-check-host` für diesen Report; sonst keine |

## Summary

| Kategorie | „Ja“ | „Nein“ |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 0 | 2 |
| LOW | 1 | 1 |
| INFO | 0 | 0 |

C-3 ist in beiden Fassungen gezählt.

**Finding-Klassen dieses Laufs:** Ausnahme weiter als gemeint · Kriterium schwächer als die Regel · Unklarer Bezug

## Verdikt

**Merge-blockierend:**

- **„Ja“:** nein. C-3 und die Kürzung sind Wortkorrekturen.
- **„Nein“:** ja, C-1 und C-2. Mit den beiden Formulierungen oben trägt die Fassung, eine weitere Nachschau ist dann
  nicht nötig.

**Übergabe:** Die Findings gehen an den Verfasser, die Wahl zwischen „Ja“ und „Nein“ und die Freigabe der Änderung an
den Operator. Dieser Report ist ein Lauf-Beleg und ersetzt keine Verifikation.
