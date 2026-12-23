# ADR-0164: Ergebnis eigener Schreibungen auf der Ereignisgrundlage festhalten

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein in zwei Punkten: in Nr. 2
die Regel, nach der O nur um Eigenänderungen ergänzt wird, die dort dieselbe typisierte Wirkung ergeben, und in Nr. 7
das Ausbleiben jeder Wirkung, wenn allein O nicht mehr bestimmbar ist. Alles Übrige gilt fort, auch das Verbot,
Attributwerte in der Instanz zu speichern.

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0135](0135-positionsnachweis-je-objektversion.md)

**Schärft:** [SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a), h) und i),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7,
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

Wir wählen **die festgehaltene Herkunft des Ergebnisses von O**: Jeder eigene Schreibschritt hält an der Instanz fest,
woraus sich sein Wert auf O ergab und wessen Angaben O dafür las. Ein späterer Schritt gewinnt den Wert daraus zurück.

1. **Eintrag.** `originalState` führt je `UPDATE_OBJECT` und Attribut, das O oder N nennt, einen Eintrag, auch wenn am
   Objekt nichts geändert wurde. Ob O und N denselben Weg nahmen, spielt keine Rolle.
2. **Herkunft statt Wert.** Der Eintrag nennt die Objektversion, in der die Position diesen Wert trägt. Gibt es keine,
   nennt er die damals gelesenen Eingaben, und der Kern wertet denselben Ausdruck auf ihnen erneut aus. Die Instanz
   speichert weiterhin keinen Attributwert; Löschung und Tilgung wirken an den Eingaben selbst.
3. **Urheber.** Der Eintrag nennt die Urheber aller Lesungen von O. Sie gehen in alles ein, was O aus der Position
   ableitet, über jede Stufe. Für N ändert sich nichts.
4. **Berechnete Attribute.** Hängt eines von einer selbst geschriebenen Position ab, berechnen O und N es im Schritt
   selbst, jeder mit seinen Werten. Kein Kandidat wartet auf die Neuberechnung.
5. **Offene Position.** Ist eine Eingabe inzwischen gelöscht, getilgt oder pseudonymisiert oder schrieb eine Activity,
   ist die Position auf O offen. Dann wirkt N, wenn es ein Recht oder eine Beziehung beendet oder niemand
   hinzugekommen ist. Sonst endet die Instanz sichtbar mit `FAILED` (`PROVENANCE_MISSING`).
6. **Bestand.** Instanzen, die vor der Einführung begannen, behalten bis zu ihrem Ende die bisherige Regel.
7. **Gemeinsamer Lesestand.** O und N lesen Relationen, Zielobjekte und Urheber in einem Schritt nur einmal.

## Prüfung gegen das Zielbild

Maßstab ist [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): Das Ergebnis hängt nicht davon ab,
wann verarbeitet wird. X ist die Identität von U.

| Fall | Ergebnis |
|---|---|
| Wert auf O und N gleich, gleicher oder anderer Weg, mit oder ohne Änderung durch N | O trägt den neuen Wert; wer nur für O eine Angabe machte, zählt als Urheber |
| Wert auf O und N verschieden, kopiert, Literal oder gerechnet | O trägt den eigenen Wert, auch in einer Kopie der Position |
| O erreicht den Schritt nicht | O bleibt unverändert; die Urheber seines Wegs zählen |
| Leser liest ein Attribut, das aus der Position berechnet wird | Wert und Urheber stimmen vor wie nach der Neuberechnung |
| Eingabe gelöscht, getilgt oder pseudonymisiert | offen, siehe Rest |
| Rolle aus dem Ereignisstand, die der aktuelle Stand nicht mehr ergibt | bleibt möglich, wenn eine hinzugekommene Identität die Wahl auf O lenkt (ADR-0098 Nr. 3); so wäre es auch bei sofortiger Verarbeitung |
| Pseudonymisierte Attribute | weder Wert noch Form im Eintrag |
| Mehrere Schreibungen | Einträge in Commit-Reihenfolge; der letzte bestimmt den Wert, alle Urheber zählen |
| Wiederholung und Rollback | Eine Wiederholung schreibt keinen Eintrag; nach einem Rollback entsteht er neu |
| Folgeinstanz | beginnt mit leerer Liste; Schreibungen der Elterninstanz sind für sie fremd |

**Entzug bei offener Position.** N entzieht dann, was der aktuelle Stand nicht mehr trägt. Das trifft Personen, die
ohnehin nach N behandelt würden, und solche, die ihre Angabe nach dem Auslöser selbst geändert haben. Hebt der Entzug
ein Verbot zu Gunsten eines Urhebers auf, weist die Prüfung auf eigene Vorteile ihn ab.

**Rest.** Ein fälliger Entzug bleibt aus, bis jemand die Instanz behandelt, wenn alles zugleich zutrifft: O und N
ergaben Verschiedenes, der Wert von O steht in keiner Version, eine seiner Eingaben ist seither gelöscht, getilgt oder
pseudonymisiert oder eine Activity schrieb ihn, die betroffene Person hat nachträglich selbst etwas geändert, und der
aktuelle Stand entzieht nicht. Ein Recht entsteht dabei nie. Das Lastenheft nimmt diesen Fall nicht aus; ob es das
soll, entscheidet der Betreiber.

## Verglichene Alternativen

| Wahl | Dafür | Dagegen |
|---|---|---|
| **Herkunft und Urheber, Wert neu auswerten** (gewählt) | richtig in beide Richtungen; keine Wertkopie | neue Spalte; Auswertung auf gespeicherten Eingaben; der Rest oben |
| Nur Fundstelle des Werts, sonst Halt | einfacher | wer eine eigene Angabe ändert, wendet den eigenen Entzug ab, sobald gerechnet wurde oder eine Neuberechnung aussteht |
| Wert und Urheber speichern | auch nach Löschen einer Eingabe bestimmt | Kopien personenbezogener Werte mit eigenem Weg für Löschen, Tilgen und Aufbewahrung; bei pseudonymisierten Attributen ausgeschlossen. Folgt sie der Löschung, bleibt derselbe Rest |
| Kennzeichen, gleicher Wert genügt | einfach | U erhält Rechte aus der eigenen Angabe, ohne zu zählen |
| Kennzeichen, gleicher Weg verlangt | einfach | O behält überholte Werte und vergibt daraus Rollen |
| O nach jedem eigenen Schritt auf N setzen | kein Nachweis nötig | die Änderung der betroffenen Person wird Teil von O; sie kann den eigenen Entzug abwenden |
| Am heutigen Stand nachrechnen | kein neues Feld | falsches Ergebnis nach jeder Änderung an Relationen |
| Schritt wiederholen, bis die Neuberechnung fertig ist | keine eigene Berechnung | eine Neuberechnung in Quarantäne endet nie; der Wert am Objekt gehört zu N, nicht zu O |

## Konsequenzen

- Die Prozessinstanz erhält ein optionales Feld und eine Spalte; bestehende Installationen brauchen ein Upgrade. Ob
  `blf-api` bricht, entscheidet der API-Vergleich nach
  [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Der Feldbeleg der Versionshistorie bleibt unverändert.
- Der konstruktive Nachweis nach SPEC-401 Nr. 4 j) schließt Bildung und Verwendung der Einträge ein.
- Berechnete Attribute wertet ein Prozessschritt in diesen Fällen selbst aus; das zählt gegen seine Grenzen.
- Gebaut werden kann in Schritten: gemeinsamer Lesestand; Feld, Spalte und Upgrade; Einträge mit offener Position;
  berechnete Attribute. Jeder Zwischenstand behält für das noch Fehlende die bisherige Regel. Zugesagt ist die
  Entscheidung erst mit dem letzten.

## Fitness Function

| Prüfung | Beobachtung und rote Mutation | Make-Target |
|---|---|---|
| Nur O liest die Angabe von U, gleicher Wert auf N; später wirkt O | U erhält keine Rolle. Rot ohne Urheber im Eintrag | `make test`, `make e2e-embedded` |
| Wie zuvor; der Leser liest allein ein daraus berechnetes Attribut, Neuberechnung offen bzw. fertig, ein- und zweistufig | U erhält keine Rolle. Rot, wenn nur die Urheber des berechneten Attributs zählen | `make test`, `make e2e-embedded` |
| Gleicher Wert auf verschiedenen Wegen; später wirkt O | keine Rolle aus dem alten Wert. Rot, wenn der gleiche Weg verlangt wird | `make test`, `make e2e-embedded` |
| P setzt vorher denselben Wert, N ändert nichts | wie zuvor. Rot, wenn `NO_EFFECT` keinen Eintrag schreibt | `make test` |
| Kopie, Literal, `max` und Pfadwert mit abweichendem Wert auf O, danach `END_ASSIGNMENT` nach eigener Änderung von U | Die Zuweisung endet. Rot, wenn O den alten Wert, den von N oder den heutigen Pfadwert trägt oder hält | `make test`, `make e2e-embedded` |
| Entzug hängt am berechneten Attribut, Neuberechnung offen, fertig und in Quarantäne | Die Zuweisung endet. Rot, wenn der gespeicherte Wert zählt | `make test`, `make e2e-embedded` |
| Zweiter Schritt kopiert die Position | Die Kopie trägt den Wert und die Urheber von O. Rot, wenn sie offen ist oder den Wert von N trägt | `make test` |
| O erreicht den Schritt nicht | O unverändert. Rot, wenn der Wert von N übernommen wird | `make test` |
| Eingabe gelöscht, getilgt, pseudonymisiert; Schreibung einer Activity | offen: Ein Entzug auf N wirkt; ohne hinzugekommene Identität wirkt N; sonst `FAILED` ohne Wirkung. Je Ausgang rot, wenn ein anderer eintritt | `make test` |
| Pseudonymisiertes Attribut, abweichender Wert | weder Wert noch Form im Eintrag. Rot, wenn eines darin steht | `make test` |
| Zielobjekt wird zwischen den Auswertungen von O und N geändert | beide verwenden denselben Wert und dieselben Urheber. Rot, wenn die zweite neu liest | `make test`, `make integration-test` |
| Instanz ohne Liste | folgt der bisherigen Regel. Rot, wenn ihr eine leere Liste unterstellt wird | `make test` |
| Speichervertrag und Upgrade | Einträge, leere Liste und ihr Fehlen kommen unverändert zurück. Rot, wenn Fehlen und Leere zusammenfallen | `make contract-test`, `make integration-test` |
| Instanzabfrage | nennt `originalState` nicht. Rot, wenn die ganze Instanz ausgegeben wird | `make test` |
| Konstruktiver Nachweis | Einträge entstehen allein im Kern aus den Auswertungen derselben Transaktion. Rot, wenn ein weiterer Ort sie bildet | `make process-proof-check` |

## Belege

[belege/0164](belege/0164/README.md): Rechenmodell der bisherigen Regel, der Fassung mit Halt und der gewählten. Es
belegt die Regel, nicht den Code.

## Re-Evaluierungs-Trigger

- Ein Audit-Ereignis `PROCESS_STEP_SELECTION` mit `PROVENANCE_MISSING` betrifft eine Instanz mit `originalState`: Dann
  ist der Umgang mit dem Rest neu zu prüfen.
- Relationen erhalten eine lesbare Historie.
- Eine Schnittstelle soll `originalState` ausgeben.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | — |
