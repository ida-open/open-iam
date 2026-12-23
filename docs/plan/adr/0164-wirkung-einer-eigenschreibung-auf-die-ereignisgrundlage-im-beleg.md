# ADR-0164: Ergebnis eigener Schreibungen auf der Ereignisgrundlage festhalten

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein in Nr. 2 die Regel, nach der
O nur um Eigenänderungen ergänzt wird, die dort dieselbe typisierte Wirkung ergeben. Alles Übrige gilt fort, auch das
Verbot, Attributwerte in der Instanz zu speichern.

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0135](0135-positionsnachweis-je-objektversion.md)

**Schärft:** [SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a), h) und i),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 d),
[SPEC-454](../../../spec/specification.md#spec-454--prozess-port) Nr. 11,
[SPEC-456](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) Nr. 5 a),
SPEC-457 Nr. 5 a).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein Prozessschritt wählt zwischen zwei Grundlagen: O ist die Ereignisversion mit den eigenen Änderungen der Instanz, N
der aktuelle, gesperrte Stand. Wirkte ein früherer Schritt auf N, muss ein späterer wissen, was derselbe Schritt auf O
ergeben hätte. Heute rechnet er das nach und übernimmt die Änderung oder lässt sie weg. Beides reicht nicht:

| Fall | Ablauf | Folge |
|---|---|---|
| Übernehmen ohne Urheber | O kommt über eine Angabe von U zum selben Wert wie N; N hat sie nie gelesen | U erhält aus der eigenen Angabe eine Rolle und zählt nicht als Urheber |
| Weglassen | O und N schreiben „nein“ auf verschiedenen Wegen; O behält „ja“ | aus dem überholten „ja“ entsteht eine Rolle, die kein Stand ergibt |
| Kein Eintrag | P setzt vorher selbst „nein“, der Schritt ändert auf N nichts | wie beim Weglassen |
| Anderer Wert | O ergibt 3, N schreibt 5; O behält den Wert davor | O trägt einen Wert, den der Schritt auf O ersetzt hätte |
| Nachrechnen | eine Relation, ein Zielobjekt oder ein Schlüssel hat sich seither geändert | falsches Ergebnis oder `FAILED`, auch vor einem Entzug |

Ein einzelnes Kennzeichen „gleich oder verschieden“ kann das nicht tragen: Es nennt weder den Wert, den O hatte, noch
wessen Angaben zu ihm führten.

## Entscheidung

Wir wählen **das festgehaltene Ergebnis von O**: Jeder eigene Schreibschritt hält an der Instanz fest, wo der Wert
steht, den er auf O ergab, und wessen Angaben O dafür las.

1. **Eintrag.** `originalState` führt je `UPDATE_OBJECT` und Attribut, das O oder N nennt, einen Eintrag, auch wenn am
   Objekt nichts geändert wurde. Ob O und N denselben Weg nahmen, spielt keine Rolle.
2. **Fundstelle statt Wert.** Der Eintrag verweist auf eine Objektversion oder ein Literal der Definition mit genau
   diesem Wert. Bei pseudonymisierten Attributen gelten nur Versionen derselben Position. Die Instanz speichert
   weiterhin keinen Attributwert, und Löschung und Tilgung wirken an der Fundstelle selbst.
3. **Urheber.** Der Eintrag nennt die Urheber aller Lesungen von O. Sie zählen, sobald ein späterer Schritt die Position
   auf O liest. Für N ändert sich nichts.
4. **Offene Position.** Steht der Wert nirgends, etwa nach einer Berechnung, ist er auf O offen. N darf dann nur wirken,
   wenn die Wahl nicht auf O fallen kann. Sonst endet die Instanz sichtbar mit `FAILED` (`PROVENANCE_MISSING`).
5. **Berechnete Attribute.** Hängt eines von einer selbst geschriebenen Position ab, übernimmt O den aktuellen Wert nur
   bei gleichen Eingaben und abgeschlossener Neuberechnung. Sonst ist es offen.
6. **Bestand.** Ein früherer Schritt ohne Eintrag zählt auf O nur, wenn sein Beleg gleichen Weg, gleiche
   Regelresultate und gleiche Wirkung nachweist. Sonst sind seine Positionen offen.
7. **Gemeinsamer Lesestand.** O und N lesen Relationen, Zielobjekte und Urheber in einem Schritt nur einmal.

## Prüfung gegen das Zielbild

Die vollständige Falltabelle steht unter [belege/0164](belege/0164/README.md). Kurzform, X ist die Identität von U:

| Weg | Wert O/N | N ändert | O danach | Urheber beim Lesen von O | Leser vergibt | Leser entzieht |
|---|---|---|---|---|---|---|
| gleich | gleich | ja | neuer Wert | Position, Lesungen von O | nur ohne U als Urheber | wirkt |
| gleich | gleich | nein | neuer Wert, aus der bestehenden Version | ebenso | ebenso | wirkt |
| anderer | gleich | ja oder nein | neuer Wert | ebenso, auch nur von O Gelesenes | ebenso | wirkt |
| beliebig | anderer, Fundstelle vorhanden | ja oder nein | Wert von O | ebenso | ebenso | wirkt |
| beliebig | anderer, keine Fundstelle | ja oder nein | offen | — | nie aus O | N wirkt, wenn keine hinzugekommene Identität betroffen sein kann, sonst `FAILED` |
| O erreicht den Schritt nicht | — | ja oder nein | unverändert | ebenso, samt Weg von O | nur ohne U als Urheber | wirkt |

Ob O selbst etwas ändert, ist unerheblich: Bleibt der Wert gleich, zeigt die Fundstelle auf ihn. Lesungen, die nur N
hatte, stehen wie bisher an der geschriebenen Position und zählen mit.

| Weiterer Fall | Ergebnis |
|---|---|
| Rolle aus dem Ereignisstand, die der aktuelle Stand nicht mehr ergibt | Bleibt möglich, wenn eine hinzugekommene Identität die Wahl auf O lenkt. Das ist die Regel aus ADR-0098 Nr. 3: Das Ergebnis ist dasselbe wie bei sofortiger Verarbeitung, und U zählt, wenn eine Angabe von U dazu beitrug |
| Pseudonymisierte Attribute | Kein Wert und keine Form im Eintrag. Die Fundstelle kann andeuten, welches Literal O ergab; sie bleibt deshalb im Kern. Den Rest nehmen wir hin |
| Löschen und Tilgen | Die Fundstelle verschwindet mit; die Position ist dann offen |
| Mehrere Schreibungen | Einträge in Commit-Reihenfolge; der letzte bestimmt den Wert, alle Urheber zählen |
| Wiederholung und Rollback | Eine Wiederholung schreibt keinen Eintrag; nach einem Rollback entsteht er neu |
| Folgeinstanz | Beginnt ohne Einträge; Schreibungen der Elterninstanz sind für sie fremd |
| Schema | Eine zusätzliche Spalte ohne Vorgabewert an der Prozessinstanz; ältere Zeilen bleiben lesbar |

**Spürbare Einschränkung.** `FAILED` bleibt in einem Fall: Der Schritt hat gerechnet, O und N ergaben Verschiedenes, ein
späterer Schritt liest den Wert, und betroffen ist eine Person, die selbst nachträglich etwas geändert hat. Dann
entsteht kein Recht, aber auch ein Entzug bleibt aus, bis jemand die Instanz behandelt.

## Verglichene Alternativen

| Wahl | Dafür | Dagegen |
|---|---|---|
| **Fundstelle und Urheber** (gewählt) | trägt beide Richtungen; keine Wertkopie | neue Spalte; Halt bei gerechneten, abweichenden Werten |
| Wert und Urheber speichern | kein Halt außer bei pseudonymisierten Attributen | Kopien personenbezogener Werte in der Instanz, mit eigenem Weg für Löschen, Tilgen und Pseudonymisieren; widerspricht ADR-0098 Nr. 2 |
| Kennzeichen, gleicher Wert genügt | einfach | U erhält Rechte aus der eigenen Angabe, ohne zu zählen |
| Kennzeichen, gleicher Weg verlangt | einfach | O behält überholte Werte und vergibt daraus Rollen |
| O darf bei Abweichung nur entziehen | keine Rolle aus überholten Werten | O entscheidet weiter mit dem falschen Wert, und ein fälliger Entzug bleibt still aus; im Modell der häufigste Fehler |
| O nach jedem eigenen Schritt auf N setzen | kein Nachweis nötig | die Änderung der Person, die später betroffen ist, wird Teil von O; sie kann den eigenen Entzug abwenden, was ADR-0098 ausschließt |
| Am heutigen Stand nachrechnen | kein neues Feld | falsches Ergebnis nach jeder Änderung an Relationen |

## Konsequenzen

- Die Prozessinstanz erhält ein optionales Feld und eine Spalte; bestehende Installationen brauchen ein Upgrade. Ob
  `blf-api` bricht, entscheidet der API-Vergleich nach
  [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Der Feldbeleg der Versionshistorie bleibt unverändert.
- Der konstruktive Nachweis nach SPEC-401 Nr. 4 j) schließt Bildung und Verwendung der Einträge ein.
- Laufende Instanzen mit älteren Schritten können häufiger halten als bisher: Wo O heute stillschweigend den alten Wert
  behält, ist die Position künftig offen. Das endet mit ihnen.

## Fitness Function

| Prüfung | Beobachtung und rote Mutation | Make-Target |
|---|---|---|
| Nur O liest die Angabe von U, gleicher Wert auf N; später wirkt O | U erhält keine Rolle. Rot ohne Urheber im Eintrag | `make test`, `make e2e-embedded` |
| Gleicher Wert auf verschiedenen Wegen; später wirkt O | keine Rolle aus dem alten Wert. Rot, wenn der gleiche Weg verlangt wird | `make test`, `make e2e-embedded` |
| P setzt vorher denselben Wert, N ändert nichts | wie zuvor. Rot, wenn `NO_EFFECT` keinen Eintrag schreibt | `make test` |
| Kopie, Literal, `max` mit abweichendem Wert auf O | O trägt den eigenen Wert. Rot, wenn O den alten oder den Wert von N trägt | `make test` |
| O erreicht den Schritt nicht | O unverändert. Rot, wenn der Wert von N übernommen wird | `make test` |
| Gerechneter, abweichender Wert; keine hinzugekommene Identität | N wirkt. Rot, wenn die Instanz hält | `make test` |
| Wie zuvor, mit hinzugekommener Identität, je vergebend und entziehend | `FAILED`, keine Wirkung. Rot, wenn N oder der alte Wert wirkt | `make test` |
| Pseudonymisiertes Attribut, abweichender Wert | keine Fundstelle in einem anderen Attribut oder Literal. Rot, wenn eine entsteht | `make test` |
| Berechnetes Attribut aus der geschriebenen Position; Neuberechnung offen bzw. fertig, Eingaben gleich bzw. verschieden | Wert nur bei fertig und gleich. Rot, wenn O den Wert der Ereignisversion behält | `make test` |
| Fundstelle gelöscht oder getilgt | offen. Rot, wenn ein anderer Wert gilt | `make test` |
| Relation nach dem Schritt geändert, danach `END_ASSIGNMENT` | Die Zuweisung endet. Rot, wenn neu ausgewertet wird | `make e2e-embedded` |
| Zielobjekt wird zwischen den Auswertungen von O und N geändert | beide verwenden denselben Wert und dieselben Urheber. Rot, wenn die zweite neu liest | `make test`, `make integration-test` |
| Bestand: anderer Weg, anderes Regelresultat, `NO_EFFECT`, fehlender Command-Eintrag | jeweils offen. Rot, wenn O den alten Wert behält | `make test` |
| Bestand mit vollständigem Nachweis | O trägt den Wert. Rot, wenn jeder Bestand offen ist | `make test` |
| Speichervertrag und Upgrade | Einträge und ihr Fehlen kommen unverändert zurück. Rot, wenn eine leere Liste entsteht | `make contract-test`, `make integration-test` |
| Instanzabfrage | nennt `originalState` nicht. Rot, wenn die ganze Instanz ausgegeben wird | `make test` |
| Konstruktiver Nachweis | Einträge entstehen allein im Kern aus den Auswertungen derselben Transaktion. Rot, wenn ein weiterer Ort sie bildet | `make process-proof-check` |

## Belege

[belege/0164](belege/0164/README.md): Rechenmodell der vier Fassungen mit Falltabelle. Es belegt die Regel, nicht den
Code.

## Re-Evaluierungs-Trigger

- Ein Audit-Ereignis `PROCESS_STEP_SELECTION` mit `PROVENANCE_MISSING` betrifft eine Instanz, deren Schritte alle einen
  Eintrag haben: Dann ist die Wahl zwischen Halt und gespeichertem Wert neu zu prüfen.
- Relationen erhalten eine lesbare Historie.
- Eine Schnittstelle soll `originalState` ausgeben.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | — |
