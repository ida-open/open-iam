# Review-Report: ADR-0191, Entzug ohne lebenden Bedarf aufgeben — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0191](../plan/adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md) in `4fef53e28` auf dem Zweig
`plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands. Der Nachtrag zu
[ADR-0190](../plan/adr/0190-form-eines-entziehenden-bedarfs.md) ist in `a60e31164` gelesen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Löschumfang“,
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
- SPEC-675 Nr. 5 f), Nr. 6 und Nr. 7; SPEC-676 Nr. 3; SPEC-677 Nr. 1 bis 5 und Nr. 7; SPEC-679; SPEC-682
- [ADR-0173](../plan/adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
  [ADR-0182](../plan/adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md),
  [ADR-0190](../plan/adr/0190-form-eines-entziehenden-bedarfs.md)
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Nach einem Wechsel des Zugangs sieht ein aufgegebener Entzug wie ein erledigter aus. Ablauf: a ist unter Zugang 1 bestätigt, der Zugang wechselt auf 2, dort ist a unsichtbar. Der letzte Bedarf entfällt, der Entzug wird gesendet, das Ziel weist ihn ab, `QUARANTINED`. `DISCARD`. Der nächste Bestandslauf unter Zugang 2 zeigt a nicht: `inSync` wird wahr, obwohl a im Ziel steht. Zweite Folge: Mit dem Stand ist auch die Angabe weg, dass a aus Zugang 1 stammt. Nennt danach eine neue Schutzmaßnahme a, greift die Regel zum Wechsel des Zugangs nicht mehr, und der Notfallentzug wird `VERIFIED`, ohne gesendet zu sein | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f); SPEC-677 Nr. 4; Punkt 5 der ADR | Entwurf zu SPEC-677 Nr. 7 a), SPEC-675 Nr. 5 f), SPEC-679 Nr. 3 | ja, am Text | Entzug nach Zugangswechsel vorzeitig bestätigt |
| F-2 | MEDIUM, blockiert | Das Kennzeichen endet zu spät. Ablauf: a aufgegeben, ein Bestandslauf zeigt die Ressource vollständig und ohne a, `inSync` wahr. Später fügt jemand c von Hand ein, der `DriftHandler` antwortet `REPORT_ONLY`. Ein neuer Bedarf mit b entsteht: c wird ohne Vorlage entfernt. Die Begründung der akzeptierten Grenze, c sei von a nicht zu unterscheiden, trägt hier nicht, denn a war nachweislich weg | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h); [ADR-0173](../plan/adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) | Entwurf zu SPEC-677 Nr. 7 a) | ja, am Text | Abweichung ohne Vorlage geändert |
| F-3 | MEDIUM, blockiert | „Für `iam` gilt dieser Absatz nicht“ steht am Ende von SPEC-677 Nr. 5, und Nr. 5 ist ein einziger Absatz. Wörtlich gelesen verliert `iam` damit `decide` samt `RESUME`, Berechtigung, Audit und dem Satz zur Schreibsperre. SPEC-674 bildet `ORDER_DECISION` aber auch für `iam` ab | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) | Entwurf zu SPEC-677 Nr. 5 | ja, am Text | Geltung für `iam` |
| F-4 | MEDIUM, blockiert | Die Frage an den Operator verschweigt zweierlei. Erstens sagt das Lastenheft das Verwerfen ausdrücklich nur für gelöschte Objekte; die Übertragung ist eine Lesart. Zweitens kann nach dem Aufgeben ein neuer Bedarf von Hand Eingefügtes ohne Rückfrage entfernen. Die Spezifikation kennzeichnet die Lesart nicht, anders als an vergleichbaren Stellen | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Löschumfang“; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), h) | „Frage an den Operator“ | ja, am Text | Lesart nicht vorgelegt |
| F-5 | MEDIUM, blockiert nicht | Ein verworfener Entzug einer lebenden Schutzmaßnahme kann ohne Meldung liegen bleiben. Nach `DISCARD` besteht kein Auftrag; einen neuen gibt es erst, wenn ein Lesen x zeigt oder die Sollversion steigt. Einen Bestandslauf beginnt allein die Fachdomäne. Die Lesesicht zeigt `inSync` falsch, aber keinen Grund, und niemand wird benachrichtigt. Das gilt schon nach der geltenden Spezifikation; diese ADR stützt sich jedoch darauf | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), letzter Satz | Entwurf zu SPEC-677 Nr. 5 | ja, am Text | Schutzmaßnahme ohne Meldung |
| F-6 | LOW | Drei Ungenauigkeiten. (1) Die Tabelle „Was eine Bindung sonst offen hält“ lässt zurückgehaltene Entfernungen sowie Konflikt- und Erweiterungssperre aus. (2) Zeile mit m gegen x: Nach dem Entfall von m ist ein noch geschuldetes x weiter zu entfernen; stilllegbar ist die Bindung erst nach dessen Auftrag oder Verwerfen. (3) Der Zusatz zu SPEC-679 Nr. 4 f) steht seit `a60e31164` wortgleich auch in [ADR-0190](../plan/adr/0190-form-eines-entziehenden-bedarfs.md); die zweite Übernahme würde ihn verdoppeln | Text der ADR | „Kontext“, „Geprüfte Abläufe“, Entwurf zu SPEC-679 Nr. 4 f) | ja | Genauigkeit |

## Wortlaut

**Zu F-1 und F-2.** SPEC-677 Nr. 7 a), statt des zweiten Einschubs („Einen aufgegebenen Inhalt führt …“):

> Einen aufgegebenen Inhalt führt die Bibliothek nicht mehr, auch nicht als verlangt. Sie kennzeichnet die Ressource und
> hält dabei ohne Namen und Werte die Zugangskennungen fest, aus denen der letzte bestätigte Stand und jeder seither
> gesendete Aufruf zu einem solchen Inhalt stammen. Zeigt ein Lesen ihn, ist er eine Abweichung nach c). Ein Lesen
> **zählt** für das Kennzeichen, wenn es nach der Entscheidung begann, eindeutig ist, kein Aufruf ungeklärt ist und
> keine andere als seine eigene Zugangskennung festgehalten ist; eine unbekannte gilt als andere. Das Kennzeichen endet
> mit dem ersten zählenden Lesen, das den Sollzustand vollständig und ohne Abweichung zeigt. Entsteht vorher ein Bedarf
> ohne `protective`, ist jeder Inhalt des verwalteten Umfangs zu entfernen, den ein eindeutiger Vorab-Abgleich zeigt und
> der neue Sollzustand nicht verlangt; mit dem ersten zählenden endet das Kennzeichen. Solange eine andere
> Zugangskennung festgehalten ist, gilt für den Entzug einer Schutzmaßnahme, deren Inhalt das Lesen nicht zeigt, die
> Regel in Nr. 4 zum Wechsel des Zugangs.

SPEC-675 Nr. 5 f), statt des Einschubs:

> Es ist falsch, solange die Ressource das Kennzeichen eines aufgegebenen Entzugs trägt (SPEC-677 Nr. 7 a)).

SPEC-679 Nr. 3, statt „, ohne Namen und Werte“ am Ende des Einschubs:

> mit den dort genannten Zugangskennungen, ohne Namen und Werte

Punkt 5 und die zweite akzeptierte Grenze der ADR folgen dem: Ohne Vorlage entfernt wird von Hand Eingefügtes allein,
solange kein zählendes Lesen den Sollzustand gezeigt hat.

Zusätzlich in `PRV-CT-158`:

> **Zugangswechsel:** a unter Zugang 1 bestätigt, Zugang 2 sieht a nicht, Entzug abgewiesen, `DISCARD`; Bestandslauf
> unter Zugang 2 ohne a: `inSync` bleibt falsch. Neue Schutzmaßnahme gegen a: ein Aufruf, erst nach `APPLIED` und Lesen
> `VERIFIED`. Bestandslauf unter Zugang 1 ohne a: `inSync` wahr. **Danach von Hand:** a aufgegeben, ein zählendes Lesen
> ohne Abweichung, c von Hand eingefügt, neuer Bedarf mit b: c bleibt und wird dem `DriftHandler` vorgelegt.

Rote Mutationen dazu: „ein Lesen unter anderem Zugang beendet das Kennzeichen“, „das Kennzeichen führt keine
Zugangskennung“, „das Kennzeichen endet allein mit einem neuen Bedarf“, je `PRV-CT-158`.

**Zu F-3.** SPEC-677 Nr. 5, statt „Für `iam` gilt dieser Absatz nicht.“:

> Für `iam` gelten die Sätze dieser Nummer zum Aufgeben nicht; `decide` und der Satz zum unbekannten Ausgang gelten
> auch dort.

**Zu F-4.** Frage an den Operator, nach „… als erledigter Entzug gezeigt.“:

> Das Lastenheft sagt ausdrücklich nur für gelöschte Objekte, dass eine berechtigte Person einen ausstehenden Entzug
> verwerfen darf. Für bestehende sagt es nichts dazu; mit einem Ja bestätigst du, dass es dort ebenso gilt. Braucht
> später doch wieder jemand den Zugang, entfernt das System darin alles, was dann nicht verlangt ist, ohne Rückfrage
> auch von Hand Eingetragenes. Das gilt nicht mehr, sobald eine Prüfung den Zugang ohne Rest gezeigt hat.

SPEC-677 Nr. 5, am Ende (Linkziele hier auf den Bericht bezogen, in der Spezifikation `lastenheft.md#…`):

> Lesart zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und
> [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): Das Verwerfen beendet
> einen ausstehenden Entzug auch bei bestehendem Quellobjekt, wenn kein Bedarf die Ressource mehr verlangt.

**Zu F-5.** SPEC-677 Nr. 5, nach „bei `ABSENT` also nichts.“:

> Bleibt ein solcher Entzug nach der Entscheidung ohne offenen Auftrag, ist die Schutzmaßnahme
> `PROTECTIVE_MEASURE_BLOCKED`, je `desiredVersion` einmal gemeldet.

In `PRV-CT-158` beim Teilfall m gegen x nach „x geschuldet,“: „eine Meldung `PROTECTIVE_MEASURE_BLOCKED`,“; Mutation:
„Verwerfen neben lebender Schutzmaßnahme ohne Meldung“.

**Zu F-6.** (1) Zeile ergänzen: „zurückgehaltene Entfernung, Konflikt- oder Erweiterungssperre | nach SPEC-676 | nein“.
(2) „Stilllegen erst nach dem Entfall von `m` und, wenn x dann noch geschuldet ist, nach dessen Auftrag oder Verwerfen“.
(3) Vor dem Einschub: „soweit der Zusatz dort nicht schon steht“.

## Antworten

1. **Lastenheft.** Es trägt die Entscheidung als Lesart, sagt sie aber nicht.
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) erlaubt manuelle
   Entscheidungen, die keine Schutzgrenze umgehen, und kein Satz verbietet das Verwerfen bei bestehendem Quellobjekt.
   Welche Folge es dort für den Entzug hat, steht nirgends. Eine Änderung des Lastenhefts ist nicht nötig; der Operator
   muss die Lesart aber kennen und bestätigen (F-4).
2. **Lebender Notfallentzug.** Er kann in keiner Kombination aufgegeben werden:

   | Angenommen | Ergebnis |
   |---|---|
   | allein 0191 | Nein. SPEC-677 Nr. 5 nimmt ihn aus, mit und ohne gelöschtes Quellobjekt; `KEEP` neben `ABSENT` ist weiter `OPERATION_NOT_RELEASED` |
   | allein 0190, Stand `4fef53e28` | Ja: SPEC-679 Nr. 4 e) galt dann auch neben einer lebenden Maßnahme, und das Verwerfen gab alles auf |
   | allein 0190, Stand `a60e31164` | Nein. Der Zusatz steht in beiden Stellen und genügt |
   | beide | Nein, in jeder Reihenfolge; nur die doppelte Übernahme ist zu vermeiden (F-6 (3)) |

3. **Name nicht gespeichert.** Das ist richtig, denn er kann eine Person nennen. Buchstabe l) von
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ist nicht berührt, weil `iam`
   ausgenommen ist; Maßstab ist h). Solange a noch stehen kann, ist das Entfernen ohne Rückfrage vertretbar: Es wirkt
   einschränkend, nur im verwalteten Umfang, und
   [ADR-0182](../plan/adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md) hat dieselbe Regel schon. Danach ist
   es das nicht mehr (F-2). Der Operator muss die Folge kennen (F-4).
4. **Verworfener Entzug eines lebenden Notfallentzugs.** Er geht nicht verloren: Er bleibt geschuldet, die Ressource
   steht mit `openOnly` in der Liste, und die Bindung ist nicht stilllegbar. Benachrichtigt wird aber niemand, und ohne
   einen Bestandslauf der Fachdomäne geschieht nichts (F-5).
5. **Audit und Lesesicht.** Das Audit nennt Person, Auftrag und Ressource dauerhaft. Nach dem Stilllegen liest niemand
   mehr, `inSync` bleibt also falsch. Davor kann es nach einem Zugangswechsel zu Unrecht wahr werden (F-1). Wird später
   auch das Quellobjekt gelöscht, entfällt die Ressource aus der Lesesicht, und allein das Audit bleibt; das entspricht
   der geltenden Regel. `iam` ist in der Sache unverändert, der Satz dazu trifft aber zu viel (F-3).
6. **Kleinste Lösung.** Ja. Das vorhandene `DISCARD` mit einem Kennzeichen genügt; mit F-1 trägt es zusätzlich
   Zugangskennungen, die der Bestand schon führt. Fälle und Mutationen sind mit Fake-Connector ausführbar. `PRV-CT-158`
   ist frei.

## Negativbefunde

- Ungeklärter Aufruf: Schreibsperre und Aufrufkontext bleiben, die Bindung ist bis zur Klärung nicht stilllegbar.
- Vorab aufgeben geht nicht: Bei lebendem Bedarf bleibt der Entzug geschuldet, und mit dessen Entfall entsteht ein neuer
  Auftrag.
- `ABSENT` und `REMOVE`: Weder das Löschen einer lebenden Maßnahme noch die Behandlung nach `REMOVE` endet mit
  `DISCARD`.
- Die Situationssperre zählt im Entwurf nicht als offen; das deckt sich mit SPEC-677 Nr. 2 d).
- Der Entwurf nennt in den Spec-Straten weder ADR noch Slice noch Welle.
- `REMOVAL_ABANDONED` ist ein Wert von `transition: Text?` und braucht keine neue Aktion.

## Verdikt

**Noch nicht vorlagereif.** Der Ansatz trägt und ist die kleinste Lösung. Vor der Vorlage sind F-1 bis F-4 zu
übernehmen, alle mit fertigem Wortlaut. F-5 empfehle ich gleich mitzunehmen; F-6 geht an den Verfasser.
