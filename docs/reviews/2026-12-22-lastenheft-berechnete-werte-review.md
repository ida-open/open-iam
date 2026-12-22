# Review-Report: Lastenheft 0.115.0 (Entwurf), berechnete Werte anderer Objekte — 2026-12-22

**Review-Art:** Spec-Review eines Entwurfs vor der Entscheidung des Operators. Der Text ist nicht freigegeben und nicht
übernommen.

**Gegenstand:** `f2b.patch` (Fassung vom 2026-12-22, 12:48 Uhr) auf einem Export von `0e79ced38`; passt ohne Konflikt.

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

- Report `2026-12-22-lastenheft-loeschumfang-nachschau.md` mit N-3, N-4, N-5 und N-7
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) und l),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- Zum Verständnis, nicht als Maßstab: `SPEC-004`, `SPEC-239` Nr. 2, `SPEC-340` Nr. 7, `SPEC-403`

---

## Ausgang der früheren Findings

| Finding | Ausgang |
|---|---|
| N-3 | teilweise geschlossen: Der Fall „Sperre vor der Neuberechnung“ ist gedeckt. Offen ist die Sperre, nachdem kein Auftrag mit einem neuen Wert entstanden ist, siehe B-1. |
| N-4 | teilweise geschlossen: Der abgewiesene Wert ist geregelt. „endgültig gescheitert“ ist nicht bestimmt, siehe B-2. |
| N-5 | geschlossen: Die Grenze steht in der Regel, im Nachweis und in der Bestätigung. |
| N-7 | geschlossen: Der Nachweis nimmt nur aus, was nach [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) noch bleiben darf. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| B-1 | HIGH | Entsteht kein Auftrag mit einem neuen Wert, entfällt der alte auch aus dem letzten erfolgreichen Auftrag, sobald kein Entzug aussteht. Eine spätere Sperre kann ihn aber brauchen. Das widerspricht der Zusage im selben Absatz, dass jeder Entzug an einem anderen Objekt ausführbar bleibt. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | `f2b.patch` · „und ein Auftrag mit dem neuen Wert erfolgreich ist oder keiner“ | nein — Lesen | Zwei Lesarten einer Löschregel mit Verlust eines Entzugs |
| B-2 | MEDIUM | Wann eine Neuberechnung „endgültig“ gescheitert ist, bestimmt das Lastenheft nirgends. Wartet sie nach erschöpften Wiederholungen auf eine Entscheidung, bleibt der alte Wert nach dieser Lesart ohne Frist stehen. | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `f2b.patch` · „oder scheitert die Neuberechnung endgültig“ | nein — Lesen | Löschung hängt an einem Schritt, der ausbleiben kann |
| B-3 | MEDIUM | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) kennt „unbestimmt“ nur nach einer Abweisung durch h). Der neue Auslöser steht allein in [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); wie der Zustand nach einem Scheitern endet, sagt keine Stelle. Auch hat er keinen Lauf im Kriterium. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) | `f2b.patch` · „und das Attribut gilt als unbestimmt“ | nein — Lesen | Zusage ohne Prüfform |
| B-4 | LOW | Im vierten Lauf ist nur der Zustand von X genannt. Y rechnet mit dem unbestimmten Wert von X; was dann bei Y gilt, bleibt offen. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) | `f2b.patch` · „im vierten gilt das Attribut von X als unbestimmt“ | nein — Lesen | Unvollständiges Kriterium |
| B-5 | INFO | Die Prüfung auf eigene Vorteile vergleicht mit dem bisherigen Wert. Ist er entfernt, muss die Spezifikation festlegen, womit sie vergleicht; sicher ist, jeden neuen Wert als möglichen Vorteil zu behandeln. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) | `f2b.patch` · „entfällt der bisherige Wert dennoch“ | nein — Lesen | Festlegung für die Spezifikation |

### Szenario zu B-1

Der Anzeigename von X enthält den Namen der gelöschten Abteilung O. Das Ziel lässt ein Konto nur als Ganzes ersetzen,
verlangt dieses Feld und liefert es beim Lesen nicht. Das Zurückschreiben des neuen Werts wird abgewiesen, ein neuer
Auftrag entsteht nicht, und der alte Wert verschwindet aus dem letzten erfolgreichen Auftrag. Eine Woche später wird X
gesperrt. Das System kann das Feld nicht mitsenden, das Ziel weist die Ersetzung ab, und das Konto bleibt aktiv.

Die Ausnahmen in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) lösen das nicht. „Ein Feld, dessen
verlangten Inhalt das System nicht bestimmen kann“ betrifft das Entfernen dieses Felds, nicht die Sperre des Kontos. Die
Ausnahme für ein Ziel, das den Entzug abweist, macht das Scheitern allenfalls zulässig, die Sperre aber nicht wirksam.

Der vierte Lauf des Kriteriums findet das nicht, weil X darin nach der Abweisung nicht mehr gesperrt wird. Es ist
dieselbe Klasse wie F-1, N-1 und N-3. Der Vorschlag regelt deshalb den Zustand im Ziel statt eines weiteren Einzelfalls.

## Antworten auf die Prüffragen

| Frage | Ergebnis |
|---|---|
| Ist „unbestimmt“ nach endgültigem Scheitern nötig? | Ja, wenn der alte Wert verschwinden soll. Ohne neuen Wert bliebe sonst der alte stehen oder ein leerer Wert, den Regeln als Aussage lesen. |
| Ist es verträglich? | Mit [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ja, sobald l) den Fall nennt. Mit Entzügen in Zielen mit Pflichtfeld erst nach B-1. |
| Grenze bei nicht berechneten Attributen | Klar. Prüfbar mit synthetischen Daten, deren Herkunft der Test kennt. Ein eigener Lauf ist nicht nötig, weil sie nichts zusagt. |
| Regel, Läufe, Gegenproben, Nachweis | Läufe eins bis drei und beide Gegenproben sind eindeutig. Lauf vier braucht B-1 und B-4, ein fünfter Lauf deckt B-2 und B-3. |
| Kürzbar | Ja, siehe Vorschlag. |

## Formulierungsvorschlag

**[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)**, ersetzt den neuen Text ab „Entfernt
werden auch“:

> „Entfernt werden auch Werte berechneter Attribute anderer Objekte
> ([LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)), in die ein
> Attribut des gelöschten Objekts allein über Berechnungen eingegangen ist, auch über mehrere. Der geltende Wert wird
> neu berechnet; gelingt das nicht, weil das Zurückschreiben abgewiesen wird oder die Wiederholungen erschöpft sind,
> entfällt er, und das Attribut gilt als unbestimmt ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
> l)). Aus früheren Versionen, die selbst bestehen bleiben, entfällt der Wert spätestens damit. Aus Aufträgen entfällt
> er, sobald das Zielsystem ihn nicht mehr führt oder kein Entzug dort ihn brauchen kann. Es bleiben die externe Kennung
> des anderen Objekts, auch wenn sie so berechnet ist, und Werte in nicht berechneten Attributen anderer Objekte, auch
> in deren Versionen und Aufträgen.“

**[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l)**, ein Satz nach dem ersten:

> „Dasselbe gilt für einen Wert, den das Löschen eines anderen Objekts entfernt hat, ohne dass eine Neuberechnung gelang
> ([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)); eine spätere gelungene Neuberechnung
> beendet das ebenso wie die Bestätigung.“

**Kriterium „Löschumfang, berechneter Wert“:**

- Der vierte Lauf lautet: „in einem vierten wird das Zurückschreiben zu X abgewiesen und X danach gesperrt; in einem
  fünften scheitert die Neuberechnung zu X, bis ihre Wiederholungen erschöpft sind“.
- Das Ergebnis lautet: „im vierten und fünften gelten die Attribute von X und Y als unbestimmt, und den Wert trägt
  allein der letzte erfolgreiche Auftrag je Konto, solange das Ziel ihn führt; die Sperre ist auch im vierten im Ziel
  wirksam“. Die Aussage „kein Auftrag von X oder Y enthält den Wert“ gilt dann für die ersten drei Läufe.
- Die zweite Gegenprobe heißt: „eine, die den Wert vor einer Sperre aus dem letzten erfolgreichen Auftrag entfernt“.

Der Nachweis in [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und die Bestätigung
des Datenschutzbeauftragten passen ohne Änderung dazu. Die Historie-Zeile nennt statt „wenn kein Entzug sie mehr
braucht“ den neuen Zeitpunkt.

## Folgen für den Operator

**Was sich mit 0.115.0 ändert:**

- Wird eine Abteilung oder Person gelöscht, verschwinden ihre Angaben auch dort, wo das System sie in andere Datensätze
  eingerechnet hat, etwa in einem Anzeigenamen.
- In der Historie der anderen Datensätze fehlt dieser Wert danach. Dass es die Version gab, bleibt sichtbar.
- Gelingt die neue Berechnung nicht, ist der Wert „unbestimmt“. Bis das behoben ist, entstehen daraus keine neuen Rechte
  oder Konten, und Verbote, die ihn lesen, greifen. Nach dem Löschen eines Objekts, das in viele Werte eingeht, kann das
  viele Personen zugleich treffen.
- Nicht entfernt wird, was jemand von Hand oder ein Prozess in ein gewöhnliches Feld eines anderen Datensatzes
  übernommen hat, und die Kennung des anderen Kontos im Zielsystem.

**Zu entscheiden ist mit B-1:** Soll der alte Wert in einem Auftrag bleiben, solange das Zielsystem ihn selbst noch
führt? Die Empfehlung ist ja. Sonst kann eine Sperre scheitern, und der Wert steht im Zielsystem ohnehin noch. Der
Preis: Er kann in diesem einen Auftrag lange bleiben, wenn niemand den unbestimmten Wert behebt.

**Aufwand, getrennt von der Empfehlung.** Den gebauten Code habe ich nicht geprüft; betroffen sind nach dem Text:

- Herkunft: Zu jedem berechneten Wert, auch in früheren Versionen, muss feststellbar sein, aus welchen Objekten er
  stammt. Das ist der größte Teil, auch für Werte, die vor der Einführung entstanden sind.
- Löschen und Wiederanwenden nach einem Restore greifen auf Versionen und Aufträge anderer Objekte zu.
- Die Vermerke zu unbestimmten Werten und die zuletzt bestätigten Werte der Aufträge brauchen eine Regel zum Entfernen.
- Spezifikation, Datenmodell, Tests mit einem Ziel, das nur ganze Konten ersetzt, und der Scanner sind nachzuziehen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zusagen aus 0.114.0 zu Aufträgen, Kennungen und Kontozuordnungen | geprüft, unverändert |
| [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) (Validierungsregeln halten kein Zurückschreiben auf), [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | geprüft, ohne Widerspruch |
| Nachweis und Bestätigung in [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | geprüft, ohne Befund |
| Decken-Regel, Version im Kopf, Historie-Zeile, Zeilenlänge | geprüft, ohne Befund |
| Gates | keine im Haupt-Checkout; das Doku-Werkzeug lief für diesen Report in einer Wegwerfkopie |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zwei Lesarten einer Löschregel mit Verlust eines Entzugs · Löschung hängt an einem
Schritt, der ausbleiben kann · Zusage ohne Prüfform · Unvollständiges Kriterium · Festlegung für die Spezifikation

## Verdikt

**Merge-blockierend:** ja, B-1 bis B-3. Der Formulierungsvorschlag schließt B-1 bis B-4. Die Richtung des Entwurfs
trägt; ob die Änderung kommt und wie B-1 entschieden wird, liegt beim Operator.

**Übergabe:** B-1 geht mit der Empfehlung an den Operator, B-2 bis B-4 an den Verfasser, B-5 an den Verfasser der
Spezifikation. Dieser Report ist ein Lauf-Beleg und ersetzt keine Verifikation.
