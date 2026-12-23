# ADR-0164: Ergebnis eigener Schreibungen auf der Ereignisgrundlage festhalten

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein in zwei Punkten: in Nr. 2
die Regel, nach der O nur um Eigenänderungen ergänzt wird, die dort dieselbe typisierte Wirkung ergeben, und in Nr. 7
das Ausbleiben jeder Wirkung, auch einer Folgeinstanz, wenn allein O nicht mehr bestimmbar ist. Alles Übrige gilt
fort, auch das Verbot, Attributwerte in der Instanz zu speichern.

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0135](0135-positionsnachweis-je-objektversion.md)

**Schärft:** [SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a), h) und i),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7,
[SPEC-454](../../../spec/specification.md#spec-454--prozess-port) Nr. 3 c) und Nr. 11,
SPEC-123 (Auswahl eines Prozessschritts),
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
4. **Berechnete Attribute.** Kein Kandidat berechnet eines selbst. O behält den Wert der Ereignisversion, solange die
   eigenen Schreibungen dessen Eingänge auf O nicht ändern; sonst ist das Attribut auf O offen. Auf eine Neuberechnung
   aus der eigenen Schreibung oder aus einer Aktivierung wartet der Schritt. Damit gelten Prüfung und Urheber der
   Neuberechnung unverändert.
5. **Offene Position.** Offen ist auch, was von einer inzwischen gelöschten, getilgten oder pseudonymisierten Eingabe
   abhängt oder was eine Activity schrieb. Dann wirkt N, wenn es ein Recht oder eine Beziehung beendet oder niemand
   Hinzugekommenes betroffen sein kann.
6. **Im Zweifel entziehen.** Andernfalls wirkt der Entzug, wenn O bei irgendeinem Wert der offenen Position zu ihm
   führt. Das gilt für `END_ASSIGNMENT` und `DELETE_RELATION`, deren Ziel feststeht, mit eigenem Grund im Audit und
   einer Folgeinstanz auf dem aktuellen Stand. Ist kein Entzug möglich, endet die Instanz sichtbar mit `FAILED`
   (`PROVENANCE_MISSING`).
7. **Bestand.** Instanzen, die begannen, bevor der Kern Einträge schrieb, behalten bis zu ihrem Ende die bisherige
   Regel.
8. **Gemeinsamer Lesestand.** O und N lesen Relationen, Zielobjekte und Urheber in einem Schritt nur einmal.

## Prüfung gegen das Zielbild

Maßstab ist [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): Das Ergebnis hängt nicht davon ab,
wann verarbeitet wird. X ist die Identität von U.

| Fall | Ergebnis |
|---|---|
| Wert auf O und N gleich, gleicher oder anderer Weg, mit oder ohne Änderung durch N | O trägt den neuen Wert; wer nur für O eine Angabe machte, zählt als Urheber |
| Wert auf O und N verschieden, kopiert, Literal oder gerechnet | O trägt den eigenen Wert, auch in einer Kopie der Position |
| O erreicht den Schritt nicht | O bleibt unverändert; die Urheber seines Wegs zählen |
| Leser liest ein Attribut, das aus der Position berechnet wird, Position auf O wie beim Ereignis | Wert der Ereignisversion, auch für Eingänge über eine Relation; die Urheber der Einträge zählen mit |
| Wie zuvor, Position auf O geändert | auf O offen, siehe unten |
| Neuer Regelstand nach dem Auslöser | O behält den Wert der Ereignisversion oder ist offen; N wartet auf die Neuberechnung mit deren Prüfung und Urhebern |
| Eingabe gelöscht, getilgt oder pseudonymisiert, Schreibung einer Activity | auf O offen, siehe unten |
| Rolle aus dem Ereignisstand, die der aktuelle Stand nicht mehr ergibt | bleibt möglich, wenn eine hinzugekommene Identität die Wahl auf O lenkt (ADR-0098 Nr. 3); so wäre es auch bei sofortiger Verarbeitung |
| Pseudonymisierte Attribute | weder Wert noch Form im Eintrag |
| Mehrere Schreibungen | Einträge in Commit-Reihenfolge; der letzte bestimmt den Wert, alle Urheber zählen |
| Wiederholung und Rollback | Eine Wiederholung schreibt keinen Eintrag; nach einem Rollback entsteht er neu |
| Folgeinstanz | beginnt mit leerer Liste; Schreibungen der Elterninstanz sind für sie fremd |

**Urheber, vollständig.** Jeder Wert, den ein Kandidat verwendet, hat einen Träger, der alle nennt, die zu ihm
beitrugen: die Position selbst, bei einem berechneten Attribut samt Eingängen, Aufträgen und Aktivierung, wie die
Neuberechnung sie vereinigt. Hinzu kommt auf O, was in keinem Träger steht: die Urheber der Einträge. Weil niemand
selbst rechnet, entsteht kein Wert ohne Träger. Ein Mehr an Urhebern trifft allein, wer zur gelesenen Position
wirklich beigetragen hat; die Ausnahmen für eine von zwei Personen unterschriebene Aktivierung gelten weiter.

**Warum im Zweifel entziehen.** Sonst könnte die betroffene Person den Entzug selbst abwenden: Sie ändert eine eigene
Angabe und löscht ein Objekt, aus dem der Wert folgte. Beides kann ihr das Berechtigungsmodell erlauben. Eine zu
Unrecht beendete Zuweisung trifft in der Regel die Person, die nach dem Auslöser selbst etwas geändert hat; nennt der
Prozess je nach Weg verschiedene Personen, kann sie eine andere davon treffen. Die Folgeinstanz stellt sie wieder her,
soweit der aktuelle Stand sie ergibt und die Person nicht selbst als Urheber zählt; sonst hilft eine neue Zuweisung.
Ein Dritter, der das gelesene Objekt löschen darf, kann einen solchen Entzug auslösen; das Audit nennt deshalb den
Grund. Hebt der Entzug ein Verbot zu Gunsten eines Urhebers auf, weist die Prüfung auf eigene Vorteile ihn ab.

**Grenzen.** Mit `FAILED` endet eine Instanz weiter, wenn O offen ist, eine hinzugekommene Identität betroffen sein
kann und als nächster Befehl kein Entzug mit feststehendem Ziel möglich ist. Es entsteht kein Recht. Was danach käme,
unterbleibt, auch ein Entzug hinter einem anderen Befehl und eine Einschränkung durch `UPDATE_OBJECT`; das entspricht
dem Ausgang bei einem abgewiesenen eigenen Vorteil. Die Folgeinstanz beginnt auf dem aktuellen Stand neu. Bei mehreren
möglichen Entzügen wirkt der erste, dessen Ziel besteht. Für die bestehende Zusage zum Zeitpunkt der Verarbeitung
braucht der Entzug im Zweifel eine Ergänzung des Lastenhefts; ohne sie wird diese ADR nicht angenommen.

## Verglichene Alternativen

| Wahl | Dafür | Dagegen |
|---|---|---|
| **Herkunft und Urheber, im Zweifel entziehen** (gewählt) | kein Recht zu Unrecht, kein abwendbarer Entzug; keine Wertkopie, keine zweite Berechnung | neue Spalte; einzelne Entzüge ohne Grund; Halt, wo nur Vergaben in Frage kommen |
| Wie zuvor, im Zweifel anhalten | niemand verliert ein berechtigtes Recht | die betroffene Person kann den Halt herbeiführen und behält ihr Recht |
| O und N berechnen Attribute selbst | seltener offen | Urheber von Aktivierung und offener Neuberechnung fehlen, ihre Prüfung wird umgangen; für Eingänge über Relationen kennt niemand den Stand beim Ereignis |
| Wert und Urheber speichern | auch nach Löschen einer Eingabe bestimmt | Kopien personenbezogener Werte mit eigenem Weg für Löschen, Tilgen und Aufbewahrung; bei pseudonymisierten Attributen ausgeschlossen. Folgt sie der Löschung, bleibt derselbe Rest |
| Kennzeichen, gleicher Wert genügt | einfach | U erhält Rechte aus der eigenen Angabe, ohne zu zählen |
| Kennzeichen, gleicher Weg verlangt | einfach | O behält überholte Werte und vergibt daraus Rollen |
| O nach jedem eigenen Schritt auf N setzen | kein Nachweis nötig | die Änderung der betroffenen Person wird Teil von O; sie kann den eigenen Entzug abwenden |
| Am heutigen Stand nachrechnen | kein neues Feld | falsches Ergebnis nach jeder Änderung an Relationen |

## Konsequenzen

- Die Prozessinstanz erhält ein optionales Feld und eine Spalte; bestehende Installationen brauchen ein Upgrade. Ob
  `blf-api` bricht, entscheidet der API-Vergleich nach
  [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Der Feldbeleg der Versionshistorie bleibt unverändert.
- Der konstruktive Nachweis nach SPEC-401 Nr. 4 j) schließt Bildung und Verwendung der Einträge ein.
- Ein Schritt kann auf eine Neuberechnung warten. Bei einer Aktivierung mit vielen Objekten dauert das, bis das Objekt
  des Prozesses an der Reihe ist.
- Das Audit erhält den Grund `REVOKED_IN_DOUBT`. Die Anwenderdokumentation nennt den Entzug im Zweifel und dass ein
  einschränkendes `UPDATE_OBJECT` davon ausgenommen ist.
- Gebaut werden kann in Schritten: gemeinsamer Lesestand; Feld, Spalte und Upgrade, noch ohne Liste an neuen
  Instanzen; Einträge samt leerer Liste ab der Anlage, offener Position und Entzug im Zweifel; berechnete Attribute
  und Warten. Bis zum letzten Schritt liest O berechnete Attribute wie bisher. Zugesagt ist die Entscheidung erst mit
  ihm.

## Fitness Function

| Prüfung | Beobachtung und rote Mutation | Make-Target |
|---|---|---|
| Nur O liest die Angabe von U, gleicher Wert auf N; später wirkt O | U erhält keine Rolle. Rot ohne Urheber im Eintrag | `make test`, `make e2e-embedded` |
| Wie zuvor; der Leser liest allein ein daraus berechnetes Attribut, Neuberechnung offen bzw. fertig, ein- und zweistufig | U erhält keine Rolle. Rot, wenn nur die Urheber des berechneten Attributs zählen | `make test`, `make e2e-embedded` |
| Gleicher Wert auf verschiedenen Wegen; später wirkt O | keine Rolle aus dem alten Wert. Rot, wenn der gleiche Weg verlangt wird | `make test`, `make e2e-embedded` |
| P setzt vorher denselben Wert, N ändert nichts | wie zuvor. Rot, wenn `NO_EFFECT` keinen Eintrag schreibt | `make test` |
| Kopie, Literal, `max` und Pfadwert mit abweichendem Wert auf O, danach `END_ASSIGNMENT` nach eigener Änderung von U | Die Zuweisung endet. Rot, wenn O den alten Wert, den von N oder den heutigen Pfadwert trägt oder hält | `make test`, `make e2e-embedded` |
| Berechnetes Attribut mit Eingang über eine Relation; Position auf O wie beim Ereignis; U ändert das verbundene Objekt | Die Zuweisung endet mit dem Wert der Ereignisversion. Rot, wenn O den heutigen Wert liest | `make test`, `make e2e-embedded` |
| Wie zuvor, Position auf O geändert | Die Zuweisung endet mit `REVOKED_IN_DOUBT`, eine Folgeinstanz entsteht. Rot, wenn O den alten Wert behält oder die Instanz hält | `make test`, `make e2e-embedded` |
| Nach dem Auslöser aktivierter Stand gibt U eine Rolle; U zählt als auslösend bzw. ist nach zwei Unterschriften ausgenommen; Aktivierungsauftrag offen, Auftrag offen, fertig, in Quarantäne | Offen: Der Schritt wartet ohne Versuch. Danach erhält U die Rolle nicht bzw. im ausgenommenen Fall. Rot, wenn er vorher wählt oder die `causes` des Auftrags fehlen | `make test`, `make e2e-embedded` |
| Zweiter Schritt kopiert die Position | Die Kopie trägt den Wert und die Urheber von O. Rot, wenn sie offen ist oder den Wert von N trägt | `make test` |
| O erreicht den Schritt nicht | O unverändert. Rot, wenn der Wert von N übernommen wird | `make test` |
| Eingabe gelöscht, getilgt, pseudonymisiert; Auswertung scheitert; Schreibung einer Activity | offen: Ein Entzug auf N wirkt; ist niemand Hinzugekommenes betroffen, wirkt N; sonst wirkt ein möglicher Entzug von O; sonst `FAILED` mit Folgeinstanz. Je Ausgang rot, wenn ein anderer eintritt | `make test`, `make e2e-embedded` |
| Möglicher Entzug hinter einem Warteschritt; zwei mögliche Entzüge, einer ohne bestehendes Ziel; Ziel aus der offenen Position; `UPDATE_OBJECT` | Weg zum Warteschritt; der mit bestehendem Ziel; `FAILED`; `FAILED`. Je Ausgang rot, wenn ein anderer eintritt | `make test` |
| Entzug im Zweifel hebt ein Verbot zu Gunsten eines Urhebers auf | `FAILED`, keine Wirkung. Rot, wenn die Prüfung entfällt | `make test` |
| Pseudonymisiertes Attribut, abweichender Wert | weder Wert noch Form im Eintrag. Rot, wenn eines darin steht | `make test` |
| Zielobjekt wird zwischen den Auswertungen von O und N geändert | beide verwenden denselben Wert und dieselben Urheber. Rot, wenn die zweite neu liest | `make test`, `make integration-test` |
| Instanz ohne Liste; Zwischenstand mit Spalte ohne Einträge | folgt der bisherigen Regel; dort entsteht keine Liste. Rot, wenn eine leere Liste unterstellt oder angelegt wird | `make test` |
| Speichervertrag und Upgrade | Einträge, leere Liste und ihr Fehlen kommen unverändert zurück. Rot, wenn Fehlen und Leere zusammenfallen | `make contract-test`, `make integration-test` |
| Instanzabfrage | nennt `originalState` nicht. Rot, wenn die ganze Instanz ausgegeben wird | `make test` |
| Konstruktiver Nachweis | Einträge entstehen allein im Kern aus den Auswertungen derselben Transaktion. Rot, wenn ein weiterer Ort sie bildet | `make process-proof-check` |

## Belege

[belege/0164](belege/0164/README.md): Rechenmodell der bisherigen Regel und der gewählten, je mit Anhalten und mit
Entzug im Zweifel. Es belegt die Regel, nicht den Code.

## Re-Evaluierungs-Trigger

- Ein Audit-Ereignis `PROCESS_STEP_SELECTION` trägt `REVOKED_IN_DOUBT`, und die Zuweisung wird danach von Hand wieder
  angelegt: Dann ist zu prüfen, ob der Entzug zu oft ohne Grund wirkt.
- Ein solches Ereignis trägt `PROVENANCE_MISSING` an einer Instanz mit `originalState`: Dann ist der Halt neu zu prüfen.
- Relationen erhalten eine lesbare Historie.
- Eine Schnittstelle soll `originalState` ausgeben.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | — |
