# Review-Report: Lastenheft 0.114.0, Löschumfang in Aufträgen, Nachschau — 2026-12-22

**Review-Art:** Nachschau zum Review vom selben Tag, dazu Prüfung dreier noch nicht übernommener Bausteine.

**Gegenstand:** Delta `31748d4b9..de9f0934d` in `spec/lastenheft.md`; Bausteine `f2b-f3.patch`, `f2a-f3.patch` und
`f3.patch`, je auf einem Export von `de9f0934d` angewendet (alle drei passen ohne Konflikt). Zweigstand vor der
Übernahme.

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

- Report `2026-12-22-lastenheft-loeschumfang-review.md` mit F-1 bis F-6
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Glossar
- Zum Verständnis, nicht als Maßstab: `SPEC-137` Nr. 11, `SPEC-239` Nr. 2, `SPEC-450`
- `AGENTS.md` (Hard Rules)

Der Operator hat zu F-2 und F-3 nicht entschieden. Dieser Report prüft Texte und nimmt keine Entscheidung vorweg.

---

## Ausgang der Findings des ersten Laufs

| Finding | Ausgang |
|---|---|
| F-1 | überwiegend geschlossen: Verworfen werden allein Aufträge zu O, ein offener Auftrag zu einem anderen Objekt besteht weiter. Offen ist der Rest in N-1. |
| F-2 | offen, wartet auf den Operator |
| F-3 | offen, wartet auf den Operator; der Text dazu ist in den Bausteinen |
| F-4 | geschlossen: „abgeschlossen“ ist bestimmt und passt zu [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und m) |
| F-5 | geschlossen |
| F-6 | Hinweis, keine Änderung erwartet |

## Findings

| ID | Teil | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| N-1 | Delta | MEDIUM | Die Kennung behalten nur ein bestehender Auftrag und ein jüngerer, der dessen Entzug „fortführt“. Kein Satz trägt den Auftrag, der erst nach dem Löschen entsteht oder nach einem Verwerfen neu gestellt wird; für ihn gilt die Entfernung „in Aufträgen jedes Zustands“. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) und p), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) g) | `spec/lastenheft.md` · „ebenso ein jüngerer Auftrag, der einen ausstehenden Entzug fortführt“ | nein — Lesen | Zwei Lesarten einer Löschregel mit Verlust eines Entzugs |
| N-2 | Delta | LOW | Ein Auftrag in Quarantäne endet nur durch eine manuelle Entscheidung; so lange bleibt die Angabe ohne Frist. Die Bestätigung des Datenschutzbeauftragten nennt diesen Rest nicht: „diese Ausnahme“ meint die Korrelationskennung. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) | `spec/lastenheft.md` · „die diese Ausnahme und die Kennungen der Principals“ | nein — Lesen | Verbleib ohne benannte Bestätigung |
| N-3 | F-2 B | HIGH | Der erfolgreiche Auftrag des anderen Objekts verliert den berechneten Wert sofort, die Neuberechnung folgt später. Ein Entzug in dieser Zeit kann den Wert brauchen, um Zurückzunehmendes zu bestimmen oder ein Feld mitzusenden, das das Ziel nicht liefert. Ein überholter Auftrag verliert ihn ebenfalls, bevor der jüngere ausgeführt ist. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) | `f2b-f3.patch` · „aus deren Aufträgen, aus einem nicht abgeschlossenen, sobald er“ | nein — Lesen | Zwei Lesarten einer Löschregel mit Verlust eines Entzugs |
| N-4 | F-2 B | MEDIUM | „der geltende Wert wird neu berechnet“ gilt nicht immer: Das Zurückschreiben kann abgewiesen werden, dann gilt der Wert als unbestimmt. Ob der alte Wert dabei verschwindet, sagt der Text nicht, und der Nachweis beginnt erst „nach dem Abschluss der Neuberechnung“. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) | `f2b-f3.patch` · „und der geltende Wert wird neu berechnet“ | nein — Lesen | Löschung hängt an einem Schritt, der ausbleiben kann |
| N-5 | F-2 A und B | MEDIUM | Beide Fassungen regeln allein berechnete Attribute. Ein Prozess kann einen Wert von O in ein gewöhnliches Attribut eines anderen Objekts schreiben; der Nachweis „ohne Treffer“ nimmt das nicht aus. | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `f2a-f3.patch`, `f2b-f3.patch` · „Werte berechneter Attribute anderer Objekte“ | nein — Lesen | Nachweis weiter als die Zusage |
| N-6 | F-2 A | MEDIUM | Der Nachweis nimmt frühere Versionen und Aufträge aus, nicht den geltenden Stand vor dem Abschluss der Neuberechnung. Ein Scan direkt nach dem Löschen wird rot, obwohl das System den Text erfüllt. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | `f2a-f3.patch` · „ausgenommen berechnete Werte in früheren Versionen und Aufträgen anderer Objekte“ | nein — Lesen | Nachweis weiter als die Zusage |
| N-7 | F-2 B | LOW | Der Nachweis nimmt alle nicht abgeschlossenen Aufträge anderer Objekte aus. Das Delta nimmt nur aus, was ein solcher Auftrag noch braucht; eine unnötig behaltene Kennung fällt damit nicht mehr auf. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `f2b-f3.patch` · „ausgenommen nicht abgeschlossene Aufträge zu anderen Objekten“ | nein — Lesen | Nachweis enger als die Zusage |
| N-8 | F-3 | LOW | „ausgenommen das Audit“ lässt sich so lesen, als dürfe das Audit die externe Kennung des Kontos nennen. Audit-Ereignisse tragen keine Klartext-Personendaten. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) | `f3.patch` · „oder ihr Konto, ausgenommen das Audit“ | nein — Lesen | Ausnahme weiter als gemeint |

### Szenarien

**N-1:** Identität I verlässt die Einheit O, die im Ziel eine Gruppe ist. Die Ableitung des Auftrags ist verzögert, was
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) g) zulässt. O wird vorher
gelöscht. Der Auftrag, der I aus der Gruppe nimmt, entsteht danach; einen älteren, den er fortführt, gibt es nicht.
Dasselbe gilt nach einem Restore, wenn erst die erneut angewendete Löschung die Beziehung entfernt, und wenn ein
gescheiterter Entzug verworfen und nach [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d) neu gestellt
wird. Liest ein Connector die Mitgliedschaften im Ziel und vergleicht sie, braucht er die Kennung nicht; das Lastenheft
darf sie dem, der sie braucht, nicht nehmen.

**N-3:** X trägt in einem Pflichtfeld einen Wert, der aus O berechnet ist. Das Ziel lässt ein Konto nur als Ganzes
ersetzen und liefert dieses Feld beim Lesen nicht. O wird gelöscht, der letzte erfolgreiche Auftrag zu X verliert den
Wert. Vor der Neuberechnung kommt X unter die Sicherheitssperre. Der Entzug kann das Feld nicht mitsenden und scheitert
oder leert es.

N-1 und N-3 gehören zur Klasse von F-1. Deshalb verlangt dieser Report eine Regel für alle Fälle statt einer weiteren
Einzelkorrektur.

## Formulierungsvorschläge

**N-1 und N-2, für das Delta.** In [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
ersetzt dieser Satz den Teil ab „was er dafür vom gelöschten Objekt braucht“ bis „auch dort“:

> „Braucht ein Entzug an einem anderen Objekt eine Angabe des gelöschten, etwa die externe Kennung einer Gruppe, hält
> das System sie allein in den Aufträgen, die ihn ausführen sollen, gleich ob sie vor oder nach dem Löschen entstehen
> oder neu gestellt sind ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d)). Sie entfällt, sobald der
> Entzug ausgeführt oder nicht mehr verlangt ist.“

In „Löschen nach Restore“ und im Nachweis von
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) heißt die Ausnahme dann „ausgenommen,
was ein ausstehender Entzug an einem anderen Objekt noch braucht“. Das Kriterium „Auftrag zu einem anderen Objekt“
erhält einen dritten Lauf: „in einem dritten entsteht der Auftrag erst nach dem Löschen“. Die Bestätigung des
Datenschutzbeauftragten nennt zusätzlich „die bis zum Ausführen eines Entzugs verbleibenden Angaben
([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung))“.

**N-3 und N-4, für Variante B:**

> „Entfernt werden auch Werte berechneter Attribute anderer Objekte
> ([LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)), in die ein
> Attribut des gelöschten Objekts eingegangen ist, auch über mehrere Berechnungen: aus deren früheren Versionen, auch
> aus der, die die Neuberechnung nach dem Löschen ablöst, und aus deren Aufträgen, dort erst, wenn kein ausstehender
> Entzug den Wert braucht und ein Auftrag mit dem neuen Wert erfolgreich ist oder keiner entsteht. Die Versionen selbst
> bleiben, und der geltende Wert wird neu berechnet; wird das Zurückschreiben abgewiesen oder scheitert die
> Neuberechnung endgültig, entfällt der bisherige Wert dennoch, und das Attribut gilt als unbestimmt
> ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l)). Die externe Kennung des anderen Objekts
> bleibt, auch wenn sie so berechnet ist.“

Das Kriterium „berechneter Wert“ erhält dazu: „in einem dritten Lauf wird das Zurückschreiben abgewiesen“ mit dem
Ergebnis „auch der geltende Stand enthält den Wert nicht“, und „vor der Neuberechnung wird X gesperrt“ mit dem Ergebnis
„die Sperre ist im Ziel wirksam“.

**N-5, für beide Varianten, falls so gewollt:** „Nicht erfasst sind Werte, die eine Person oder ein Prozess in ein nicht
berechnetes Attribut eines anderen Objekts geschrieben hat.“ Der Nachweis in
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nimmt sie aus. Ob diese Grenze gelten
soll, entscheidet der Operator mit F-2.

**N-6, für Variante A:** im Nachweis vor „ohne Treffer“ einfügen: „im geltenden Stand anderer Objekte nach dem Abschluss
der Neuberechnung“. In [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): „Den geltenden
Wert erneuert die Neuberechnung, soweit sie nicht abgewiesen wird
([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l))“.

**N-7, für Variante B:** „ausgenommen, was ein ausstehender Entzug an einem anderen Objekt noch braucht, berechnete
Werte bis zum Ende ihrer Frist nach [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
externe Kennungen anderer Objekte“.

**N-8, für F-3:** „ausgenommen Audit-Ereignisse, die allein interne Kennungen tragen“.

## Prüfung der Bausteine gegen das Lastenheft

| Stelle | B mit F-3 | A mit F-3 | F-3 allein |
|---|---|---|---|
| [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | kein Widerspruch; die auslösende Version bleibt, weil Versionen bestehen | kein Widerspruch | nicht berührt |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) | Widerspruch zu p), N-3 | kein Widerspruch | nicht berührt |
| [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | kein Widerspruch; Regeln sehen pseudonymisierte Werte nie im Klartext | kein Widerspruch | nicht berührt |
| [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) | kein Widerspruch | kein Widerspruch | kein Widerspruch |
| [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | N-5, N-7 | N-5, N-6 | kein Widerspruch, F-2 bleibt offen |
| Prüfbar | ja, mit Kriterium und Gegenprobe; N-4 fehlt als Fall | ja, mit Kriterium und Gegenprobe | ja, beide Läufe decken offene und vollzogene Zuordnungen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bestimmung von „abgeschlossen“ gegen [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d), l), m), [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) | geprüft, ohne Befund |
| Kriterien „Löschumfang“ und „Auftrag zu einem anderen Objekt“, soweit nicht N-1 | geprüft, ohne Befund |
| Decken-Regel, Historie-Zeile, Zeilenlänge in Delta und Bausteinen | geprüft, ohne Befund |
| Gates | `make docs-check-host` für diesen Report; sonst keine |

## Summary

| Kategorie | Delta | B mit F-3 | A mit F-3 | F-3 allein |
|---|---|---|---|---|
| HIGH | 0 | 1 | 0 | 0 |
| MEDIUM | 1 | 2 | 2 | 0 |
| LOW | 1 | 2 | 1 | 1 |
| INFO | 0 | 0 | 0 | 0 |

N-5 zählt bei A und B, N-8 in allen drei Bausteinen. Die Bausteine setzen auf dem Delta auf; N-1 und N-2 gelten dort mit
und sind nicht erneut gezählt.

**Finding-Klassen dieses Laufs:** Zwei Lesarten einer Löschregel mit Verlust eines Entzugs · Nachweis weiter als die
Zusage · Nachweis enger als die Zusage · Löschung hängt an einem Schritt, der ausbleiben kann · Verbleib ohne benannte
Bestätigung · Ausnahme weiter als gemeint

## Verdikt

**Merge-blockierend:** je Teil.

- **Delta:** ja, allein N-1. Wird der Satz wie vorgeschlagen übernommen, ist keine weitere Nachschau nötig.
- **Variante B mit F-3:** ja, N-3 und N-4; N-5 braucht den Operator.
- **Variante A mit F-3:** ja, N-6; N-5 braucht den Operator. Beides sind kurze Ergänzungen.
- **F-3 allein:** nein. Der Baustein trägt für sich; N-8 ist eine Wortkorrektur. Er entscheidet F-2 nicht mit.

**Übergabe:** Findings gehen an den Verfasser, N-5 mit F-2 an den Operator. Dieser Report ist ein Lauf-Beleg und ersetzt
keine Verifikation.
