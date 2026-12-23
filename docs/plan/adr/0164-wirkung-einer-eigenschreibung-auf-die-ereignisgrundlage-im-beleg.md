# ADR-0164: Wirkung einer Eigenschreibung auf die Ereignisgrundlage im Beleg

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0135](0135-positionsnachweis-je-objektversion.md). Die ADR ergänzt beide und löst keine ab: ADR-0098 Nr. 1 und 2
verlangt den Nachweis der Wirkung auf O bereits, legt aber nicht fest, wie er nach dem Schritt erhalten bleibt.

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a), h) und i),
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 f),
[SPEC-994](../../../spec/specification.md#spec-994--bestätigen-von-ständen-mit-unbekannten-urhebern) Nr. 3.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein Prozessschritt wählt zwischen zwei Grundlagen: O ist die Ereignisversion mit den eigenen Änderungen der Instanz, N
der aktuelle, gesperrte Stand. Eine eigene Änderung gehört nur dann zu O, wenn sie dort dasselbe bewirkt hätte. Heute
ermittelt das jeder spätere Schritt neu, indem er den früheren Schritt noch einmal auswertet.

Das gelingt nicht immer, denn die Auswertung hängt auch von Daten ab, deren damaliger Stand fehlt:

- Relationen haben keine Historie, und mit einem gelöschten Zielobjekt entfällt auch seine Historie.
- Ein früherer berechneter Wert kann getilgt, ein Schlüssel für den Gleichheitsvergleich vernichtet sein.

Zwei Folgen, am Beispiel des Felds `max(Pfadwert, source)` mit `source` 3 auf O und 5 auf N:

| Zeitpunkt | Pfadwert | O | N | Aussage |
|---|---|---|---|---|
| beim Schritt | 1 | 3 | 5, geschrieben | die Schreibung gilt nicht auf O |
| später | 5 | 5 | 5 | die erneute Auswertung nennt sie fälschlich eine O-Wirkung |

Im zweiten Fall steht ein fremd verursachter Wert in O. Verzichtet man auf die erneute Auswertung, fehlt der Beleg, und
die Instanz endet mit `FAILED`. Ein späterer Entzug derselben Instanz unterbleibt dann.

## Entscheidung

Wir wählen **das festgehaltene Ergebnis**: Der Schritt speichert beim Schreiben je Feld, ob die Schreibung auch auf O
gilt.

1. **Angabe.** Jeder Feldbeleg eines neuen `apply` nach der Standwahl trägt `effectOnOriginal` mit `SAME` oder
   `DIFFERENT`. `SAME` verlangt auf O denselben Weg, dieselben verwendeten Regelresultate, dasselbe Objekt und
   denselben typisierten Wert. Beide Kandidaten liegen in dieser Transaktion ohnehin ausgewertet vor.
   - a) **Zusammenlaufende Zweige.** Ergibt O denselben Wert über einen anderen Zweig, ist die Angabe `DIFFERENT`, und O
     verliert diese eigene Schreibung. Das ist gewollt. ADR-0098 Nr. 2 verlangt, dass die maßgeblichen Bedingungen der
     Schreibung in O gelten; als maßgeblich gelten hier die Zweige und Regelresultate, unter denen sie tatsächlich
     geschah.
   - b) **Grund.** Mit demselben Weg und denselben Regelresultaten werten O und N für die Schreibung dieselben
     Regeln und Ausdrücke aus und lesen dieselben Stände. Kein Urheber, dessen Angabe allein O gelesen hat, bleibt so
     ungenannt.
2. **Verwendung.** Spätere Schritte derselben Instanz bilden O allein nach dieser Angabe. Sie werten den früheren
   Schritt nicht erneut aus.
3. **Urheber.** Die Angabe entscheidet nur über den Wert in O. Gelesene Positionen, Entscheidungen, Wege und Urheber
   bleiben wie bisher gespeichert und gezählt.
4. **Bestand.** Ein Beleg ohne Angabe wird nicht ergänzt. Der Kern prüft ihn nach demselben Maßstab. Teile ohne
   Relationspfad wertet er erneut aus. Teile mit Relationspfad gelten nur bei gleichen direkt gelesenen Werten und
   gleichen gelesenen Regelresultaten; der heutige Pfadwert zählt nicht. Bleibt die Wirkung offen, fehlt der Beleg, und
   es gilt der Fehlerausgang nach ADR-0098 Nr. 7.
5. **Sichtbarkeit.** Die Angabe bleibt im Kern. Keine Schnittstelle, kein Audit-Ereignis und keine Telemetrie gibt sie
   aus, auch nicht die Vorschau beim Bestätigen unbekannter Urheber.

## Prüfung gegen das Zielbild

| Fall | Ergebnis |
|---|---|
| Pseudonymisierte Attribute | Die Angabe sagt in einem Bit, ob ein Schritt auf O und N dasselbe bewirkt hätte. Beruht er auf einem Gleichheitsvergleich, kann sie dessen Ausgang auf der nicht gewählten Seite andeuten, auch nachdem der Schlüssel vernichtet ist. Den Ausgang der gewählten Seite nennt schon `ruleState`. Sie nennt weder Wert noch Form. Deshalb gilt Nr. 5; den Rest nehmen wir hin |
| Schema-Upgrade | Nicht nötig. Der Beleg ist ein Dokument in der vorhandenen Spalte `provenance` der Historie. Ältere Belege bleiben lesbar. Schreibt während eines Versionswechsels noch eine ältere Instanz, entsteht ein Beleg ohne Angabe, und Nr. 4 gilt |
| Replay | Eine Wiederholung liefert das gespeicherte Ergebnis ohne neue Standwahl und schreibt keinen Beleg. Nach einem Rollback bildet der neue Versuch die Angabe neu |
| Folgeinstanz | Schreibungen der Elterninstanz sind für sie fremd oder schon Teil ihrer Ereignisversion. Sie liest deren Angabe nicht |
| Löschen und Tilgen | Die Angabe entfällt mit der Version. Wird ein früherer berechneter Wert getilgt, bleibt sie gültig, weil niemand ihn erneut lesen muss |
| Mehrere Schreibungen derselben Position | Jede zählt für sich in Commit-Reihenfolge. `SAME`, dann `DIFFERENT`: O behält den ersten Wert. `DIFFERENT`, dann `SAME`: O trägt den zweiten |
| Mehrere Felder in einem `UPDATE_OBJECT` | Je Feld ein Eintrag; ein Feld kann `SAME` und das andere `DIFFERENT` tragen. Ein Feld ohne heutigen Wert berührt die übrigen nicht mehr |
| Kein allein auf N entstandener Wert in O | `SAME` setzt voraus, dass O den Wert auf demselben Weg aus seinen eigenen Eingaben selbst ergibt. Ein Literal aus einem nur auf N erreichten Schritt bleibt `DIFFERENT` |
| Zusammenlaufende Zweige | `DIFFERENT`. O behält an der Position seinen bisherigen Stand. Ein unzulässiges Recht entsteht daraus nicht, denn die Urheber der Schreibung stehen an der Position; wirkt O wegen einer hinzugekommenen Identität ohne den Entzug, holt ihn die Folgeinstanz nach (SPEC-401 Nr. 4 f)) |
| Entfernung | Kommt nicht vor: Ein Prozessbefehl entfernt keinen Wert (SPEC-401 Nr. 1 e) (1)) |
| Feld, das am gesperrten Objekt nichts ändert | Es ist keine wirksame Eigenänderung und bekommt wie bisher keinen Eintrag, auch neben einem geänderten Feld. O bleibt an dieser Position unverändert, selbst wenn das Feld dort etwas geändert hätte |
| Urheber der damaligen Lesungen | Sie zählen weiter. Der Schreibschritt vereinigt seine Urheber, auch die über Relationen gelesenen, in die Urhebermenge der geschriebenen Position. Jede spätere Lesung nimmt diese Menge im neuesten Stand, für O und N und bei `SAME` wie `DIFFERENT`. Fehlt sie im Bestand, gilt `unknown`. Liest ein späterer Schritt die Position nicht, trägt diese ADR dazu nichts bei |
| Lesung, die nur O hatte | Kann bei `SAME` nicht vorkommen. Ein anderer Zweig, eine nur auf O ausgewertete Regel und ein abweichendes Regelresultat ergeben `DIFFERENT`. Dieselbe Regel und derselbe Ausdruck lesen auf O und N dieselben Stände, auch in `if` und `coalesce`, weil jedes Argument ausgewertet wird (SPEC-460 Nr. 10 b)). Die Werte können sich unterscheiden, die Urhebermenge kommt für beide aus dem neuesten Stand. Für den Bestand gilt dasselbe |

## Verglichene Alternativen

| Wahl | Dafür | Dagegen |
|---|---|---|
| **Ergebnis je Feld festhalten** (gewählt) | unabhängig von jeder späteren Änderung; kein Wert im Beleg; keine zweite Auswertung | neues Feld im Port und im gespeicherten Beleg; Bestand bleibt eingeschränkt |
| `SAME` auch über einen anderen Zweig, wenn der Wert gleich ist | O behält mehr eigene Schreibungen | O kann den Wert einer Angabe verdanken, die N nie las; ihr Urheber fehlt an der Position und könnte daraus eine Rolle gewinnen ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)) |
| Wie zuvor, aber nur, wenn alle Urheber der Lesungen von O an der Position stehen | schließt diese Lücke | zusätzlicher Vergleich von Urhebermengen, auch mit `unknown`; für den Bestand nicht nachholbar; Gewinn nur bei zusammenlaufenden Zweigen |
| Wie zuvor, und die Urheber von O zusätzlich an der Position führen | schließt sie ebenfalls | die Position nennt Personen, deren Angaben die Schreibung nicht bewirkten; spätere Befehle werden dadurch zu Unrecht abgewiesen |
| Pfadlesungen im Beleg | nennt, wovon der Wert abhing | Verweise genügen nicht: Kanten haben keine Historie, und gelöschte Ziele sind nicht mehr lesbar |
| Kopie der gelesenen Pfadwerte im Beleg | erneute Auswertung bliebe möglich | dupliziert Werte fremder Objekte, die deren Löschung und Pseudonymisierung unterlaufen; ADR-0098 schließt Wertkopien in der Instanz, SPEC-441 im Beleg aus |
| Auswertung je Feld statt je Schritt im Port | ein nicht auswertbares Feld stört die übrigen nicht | löst den geänderten Pfad nicht; der Port müsste für alle Umsetzungen erweitert werden |
| Scheitern hinnehmen | kein neues Feld | ein geänderter Pfad beendet Instanzen dauerhaft, auch vor einem Entzug, obwohl beim Schritt alles bekannt war |
| Am heutigen Pfad auswerten | kein neues Feld, weniger Abbrüche | kann einen fremd verursachten Wert als O-Wirkung ausweisen (Tabelle im Kontext) |

## Konsequenzen

- Der Datentyp des Feldbelegs in `blf-api` wächst um eine optionale Angabe. Ob das ein API-Bruch ist, entscheidet der
  konkrete API-Vergleich nach
  [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); die bisherige Form ohne
  Angabe bleibt für den Bestand bildbar.
- Handler geben den Feldbeleg unverändert weiter und brauchen keine Kenntnis der Angabe.
- Der konstruktive Nachweis nach SPEC-401 Nr. 4 j) schließt die neue Angabe und ihren Schreibweg ein (Fitness
  Function).
- Auch die Prüfung des Bestands folgt dem Maßstab aus Nr. 1: gleicher Weg und gleiche Regelresultate.
- Laufende Instanzen mit älteren Belegen können weiterhin nach Nr. 4 scheitern. Das endet mit ihnen.

## Fitness Function

| Prüfung | Beobachtung und rote Mutation | Make-Target |
|---|---|---|
| Tabelle aus dem Kontext | O behält seinen Stand. Rot, wenn der spätere Schritt neu auswertet | `make test` |
| Gleiche Wirkung, danach Pfad geändert bzw. Ziel gelöscht | O trägt die Schreibung. Rot, wenn die Angabe nicht gespeichert wird | `make test`, `make e2e-embedded` |
| Zwei Felder, eines `SAME`, eines `DIFFERENT`; danach eines nicht mehr auswertbar | O übernimmt genau das erste. Rot, wenn eine Angabe für alle Felder gilt | `make test` |
| Zwei Zweige laufen vor dem Schreibschritt zusammen, gleicher Wert auf O und N | `DIFFERENT`, O behält seinen Stand. Rot, wenn allein Ziel und Wert verglichen werden | `make test` |
| Urheber bei zusammenlaufenden Zweigen: Nur O wertet eine Regel über eine Angabe von U aus, das Feld liest ihr `result`, N ergibt ohne sie denselben Wert; ein späterer Schritt wirkt auf O und vergäbe U eine Rolle, wenn die Position den Wert trägt | U erhält die Rolle nicht. Rot, wenn `SAME` trotz abweichendem Weg oder trotz `NOT_EVALUATED` auf N steht | `make test`, `make e2e-embedded` |
| Derselbe Weg, ein `result` im Feld weicht ab, gleicher Wert | `DIFFERENT`. Rot, wenn die Regelresultate nicht verglichen werden | `make test` |
| Bestand ohne Angabe, zusammenlaufende Zweige, ohne und mit Relationspfad | Die Schreibung wirkt nicht auf O. Rot, wenn allein der Wert verglichen wird | `make test` |
| Literal in einem Schritt, den nur N erreicht | `DIFFERENT`, O behält seinen Stand. Rot, wenn das Erreichen nicht geprüft wird | `make test` |
| Zwei Felder, eines ändert auf N nichts, auf O aber schon | Eintrag allein für das andere; O bleibt an der ersten Position unverändert. Rot, wenn O den Feldwert übernimmt | `make test` |
| Dieselbe Position zweimal, in beiden Reihenfolgen | wie in der Prüfungstabelle. Rot, wenn allein die letzte Angabe zählt | `make test` |
| O wirkt, auch nach dem Rückgriff von N auf O | alle Einträge `SAME`. Rot, wenn die Angabe von N übernommen wird | `make test` |
| Urheber einer Pfadlesung bei `SAME` | P änderte das Zielobjekt; ein späterer Schritt liest die geschriebene Position, und P zählt auf O. Rot, wenn `SAME` die Urhebermenge der Position übergeht | `make test` |
| Bestand ohne Angabe, abweichende direkte Lesung neben einem Pfad | `PROVENANCE_MISSING`, keine Wirkung. Rot, wenn die fehlende Angabe als `SAME` gilt | `make test` |
| Bestand ohne Angabe, Feld mit Pfad und `result`, gleiche direkte Lesungen, nachweislich verschiedenes Regelresultat | Die Schreibung wirkt nicht auf O. Rot, wenn allein die direkten Lesungen verglichen werden | `make test` |
| Konstruktiver Nachweis nach SPEC-401 Nr. 4 j) | Die Angabe entsteht allein im Kern aus den geprüften Grundlagen von O und dem gewählten Kandidaten derselben Transaktion und erreicht den Schreiber unverändert. Die Sollform hält Bildungsort und Übergabe. Rot, wenn ein weiterer Ort sie bildet oder der Handler sie ändert | `make process-proof-check`, `make test`, `make e2e-embedded` |
| Speichervertrag | `SAME`, `DIFFERENT` und fehlende Angabe kommen unverändert zurück. Rot, wenn das Lesen eine fehlende ergänzt | `make contract-test`, `make integration-test` |
| Vorschau beim Bestätigen | nennt die Angabe nicht. Rot, wenn der ganze Beleg ausgegeben wird | `make test` |
| `END_ASSIGNMENT` nach geändertem Pfad | Die Zuweisung endet, die Instanz läuft zu Ende. Rot, wenn die Angabe beim Lesen verworfen wird | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

- Ein Prozessschritt schreibt an einem anderen Objekt als dem auslösenden, und spätere Schritte sollen das in O sehen.
- Relationen erhalten eine lesbare Historie.
- Eine Schnittstelle soll die Angabe ausgeben.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | — |
