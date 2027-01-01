# Review-Report: slice-838, Plan und Spezifikationsentwurf, mit Zusatz zu slice-834 — 2027-01-01

**Review-Art:** Plan-Review und Review an der Spezifikation

**Gegenstand:** Entwurf zu slice-838 (nicht lesbare Zeile in Provisionierung, Zuweisung und Rollenneuberechnung) und
Satz zu `SPEC-041` e) mit Zelle FN-11 für slice-834; Stand `921b67e1e`

**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:** Entwurf, Plan, `SPEC-041`, `SPEC-119`, `SPEC-125`, `SPEC-225`, `SPEC-315`, `SPEC-365` Nr. 3,
`SPEC-402` Nr. 8, `SPEC-486`, `SPEC-531`, `SPEC-674`, `SPEC-675` Nr. 7, `SPEC-677`, `SPEC-679`, `SPEC-680`, `SPEC-988`,
`SPEC-989`, `SPEC-998`, `SPEC-999`; [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-41`](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
[`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
[`LH-FA-62`](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung);
[ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md),
[ADR-0182](../plan/adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md),
[ADR-0187](../plan/adr/0187-werte-eines-auftrags-je-versuch.md),
[ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md),
[ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md),
[ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md),
[ADR-0209](../plan/adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md),
[ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md). Gelesen, kein Test und kein Gate gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Personenbezogene Werte bleiben in der nicht lesbaren Zeile, wo kein Vorgang sie verwirft. Buchstabe e) erfasst allein Vorgänge, die jeden **offenen** Auftrag verwerfen; c) lässt die Zeile sonst unverändert. Offen sind: (1) abgeschlossene Aufträge des gelöschten Objekts: `discardUnreadable` setzte `VERIFIED` auf `DISCARDED`, sie müssen ihren Zustand aber behalten; (2) Ressource mit weiteren Bedarfen: `SPEC-679` Nr. 4 b) leert ältere Aufträge bei jeder neuen `desiredVersion`, c) nimmt die Zeile aus; (3) getilgte berechnete Werte in Aufträgen anderer Objekte (`SPEC-999` Nr. 2): Scheitert `erased` an der Zeile, scheitert nach `SPEC-998` Nr. 6 die ganze Transaktion | [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Löschumfang: Aufträge jedes Zustands; abgeschlossene behalten ihren Zustand), [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `SPEC-119` Nr. 3 „Nicht lesbarer Auftrag“ c) und e), `SPEC-125` e), `SPEC-674` Nr. 3 | ja: je Fall eine nicht lesbare Zeile mit synthetischem Wert, danach Suche | Löschung |
| F-2 | HIGH | Die Freigabe nach einem Restore ist für eine nicht lesbare Zeile in `HELD` nicht geregelt. `SPEC-989` Nr. 3 d) liest `subjectPersonIds` des Auftrags, e) stellt alle Aufträge in einer Transaktion auf `PENDING`. Entweder scheitert die Freigabe des ganzen Mandanten an einer Zeile, oder die Zeile wird übergangen. Dann fehlt `retainedHold` am Paar, und ein danach entstehender jüngerer Auftrag geht nach a) mit den erlaubenden Operationen vorbei, auch wenn die freigebende Person selbst betroffen ist | [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h) (Aufträge zur eigenen Person bleiben zurückgehalten, bis eine andere Person freigibt) | `SPEC-119` Nr. 3 a) und f); `SPEC-989` Nr. 3 fehlt im Entwurf | ja: eigene Person, nicht lesbare Zeile in `HELD`, Freigabe, danach Änderung des Sollzustands | Freigabe |
| F-3 | MEDIUM | Der Vorbeigang beendet den alten Worker nicht. Eine normale Übernahme erhöht `leaseVersion`; hier bleibt sie gleich. Kehrt der angehaltene Worker des alten Auftrags danach zurück, gilt seine Lease nach `SPEC-365` Nr. 3 a) noch als gültig: Er überschreibt eine inzwischen vom jüngeren eingetragene gelieferte Kennung, und nach der Heilung gelingt auch sein Compare-and-Set. Einen schreibenden Zielaufruf sendet er nicht, weil die Prüfung davor den überholten Auftrag erkennt | `SPEC-119` Nr. 3 (Fencing), `SPEC-365` Nr. 3 a) | `SPEC-119` Nr. 3 „Nicht lesbarer Auftrag“ a) | ja: Worker 1 nach `CREATE` angehalten, Lease abgelaufen, Zeile unlesbar, jüngerer legt an, Worker 1 kehrt zurück | Reihenfolge |
| F-4 | MEDIUM | Ob ein Auftrag „anlegend“ ist, steht im Inhalt. `SPEC-225` Nr. 3 erzeugt ohne Konto, ohne Nachweis und ohne offenen anlegenden Auftrag keinen Auftrag für `DISABLED` oder `DELETED`. Gilt die nicht lesbare Zeile dort nicht als anlegend, entsteht bei einer Sperre kein jüngerer Auftrag, der alte ist nicht überholt und legt nach der Heilung ein aktives Konto an. f) sagt allein „mit seinem gespeicherten Zustand“ | `SPEC-225` Nr. 3, eigene Zusage in d) | `SPEC-119` Nr. 3 „Nicht lesbarer Auftrag“ f) | ja: Anlage in `PENDING` nicht lesbar, `SECURITY_HOLD`, Heilung | Reihenfolge |
| F-5 | MEDIUM | `BGW-SC-10` und `SPEC-315` Nr. 5 e) widersprechen sich bei `ASSIGNMENT_DUE`: Das Szenario verlangt für die erste, nicht lesbare Einheit keine Wirkung und `WorkResult(2, false)`; ein Ende mit lesbaren Spalten wirkt aber und zählt in `processed`. Eine richtige Umsetzung kann so rot sein | `SPEC-315` Nr. 5 e) | `SPEC-531` Nr. 4, NP-1, NP-6 | ja, am Szenario | Prüfform |
| F-6 | MEDIUM | Stilllegen mit Rest: e) nennt es als Ende der Zeile, `SPEC-675` Nr. 7 f) (2) weist es aber ab, solange ein Auftrag in `IN_PROGRESS` steht, und f) zählt den gespeicherten Zustand. Nach einem Absturz bleibt eine nicht lesbare Zeile für immer `IN_PROGRESS`, weil niemand sie übernimmt. Die Bindung ist dann nicht stilllegbar, der Bereich bleibt belegt. Dasselbe trifft die Übernahme, dort als hingenommen benannt | [ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) (Stilllegen auch mit unausführbarem Rest) | `SPEC-119` Nr. 3 „Nicht lesbarer Auftrag“ e) und f) | ja: NP-10 mit `IN_PROGRESS` und abgelaufener Lease | Zählung |
| F-7 | MEDIUM | Das Ende einer lesbaren Zuweisung kann an einer **anderen**, nicht lesbaren Zuweisung derselben Identität scheitern, weil c) den Sollzustand aus den übrigen berechnet. Diese andere Zeile trägt keine fällige Einheit; es gilt also `SPEC-486` Nr. 1 b), und der Lauf des Mandanten scheitert bei jedem Aufruf. Der Entwurf regelt allein die fällige Zeile und nennt den Rest nicht unter „Hingenommen“ | [`LH-FA-41`](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) b) | `SPEC-315` Nr. 5 e), `SPEC-531` Nr. 1 | ja | Zuweisung |
| F-8 | LOW | `discardUnreadable` „leert seinen Inhalt“, `SPEC-125` e) (2) behält aber `causes`, `subjectVersion`, `carriedFields`, Codes und Zeitpunkte als Nachweis. Die Operation hat zudem keinen Weg für die `causes` des Vorgangs | `SPEC-125` e) (2) | `SPEC-674` Nr. 3 | nein | Löschung |
| F-9 | LOW | `PRV-CT-229` (8) steht in keiner Zelle; NP-4 deckt die Arbeit, nicht den Port | Plan §3 | Zellen, Satztabelle | nein | Nachweis |
| F-10 | LOW | Satz zu `SPEC-041` e): „Keine ist ein Ausfall … und eine ungültige Form …“ ist schwer zu lesen. Die Umsetzungsangabe „jede `BlfException`“ erfasst auch eine mit `PERSISTENCE_UNAVAILABLE`, die der Satz ausnimmt; FN-11 c) prüft allein `TransactionFailed` | `SPEC-041` e), h) | slice-834, FN-11 | ja | Audit |

## Korrekturvorschläge

- **F-1**, in e) ergänzen: „Entfernt ein Vorgang Angaben aus Aufträgen, ohne sie zu verwerfen (abgeschlossene Aufträge
  nach SPEC-125 e), SPEC-679 Nr. 4 b), SPEC-999 Nr. 2), leert er beim nicht lesbaren Auftrag den ganzen Inhalt, der
  solche Angaben tragen kann; Zustand, Kennungen und Zeitpunkte bleiben. Ein so geleerter offener Auftrag ist danach
  `DISCARDED`, wenn ein jüngerer besteht, sonst leitet dieselbe Transaktion den Sollzustand neu ab.“ In c) „unverändert“
  durch „außer nach e)“ einschränken. Die Operation am Port braucht dafür eine Form ohne Zustandswechsel. Was ein
  ausstehender Entzug nach [`LH-FA-02`](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) noch
  braucht, muss die neue Ableitung tragen; das prüft der Architect.
- **F-2**, neuer Satz in `SPEC-989` Nr. 3 und `SPEC-677` Nr. 6 d): „Ein nicht lesbarer Auftrag in `HELD` bleibt `HELD`
  und hindert die Freigabe der übrigen nicht. Ob er die eigene Person betrifft, entscheidet das Subjekt des Paars; ist
  das nicht feststellbar, gilt er als solcher. Sein Paar erhält dann `retainedHold`.“ Dazu ein Teilfall in
  `PRV-CT-229`. Die Abfrage nach [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
  i) nennt ihn ohne Operationen.
- **F-3**, in a): „Mit dem Beginn des jüngeren erhöht dieselbe Transaktion `leaseVersion` des nicht lesbaren und beendet
  seine Lease wie eine Übernahme.“ Der Inhalt bleibt dabei unberührt. `SPEC-486` Nr. 1 d) und NP-3 entsprechend.
- **F-4**, in f): „Kommt es auf seinen Inhalt an, gilt er als anlegend.“ Teilfall in `PRV-CT-229` oder NP-9.
- **F-5**, in `SPEC-531` Nr. 4: „Bei `ASSIGNMENT_DUE` ist die nicht lesbare Einheit ein Beginn; ein Ende folgt
  SPEC-315 Nr. 5 e).“
- **F-6**, in f): „In `IN_PROGRESS` zählt er nach Ablauf seiner Lease wie in `RECONCILING`.“ Für die Übernahme bleibt
  die Sperre damit wie hingenommen. Mit dem Stilllegen wird `endedAt` gesetzt, sonst beginnt die Frist des offenen
  Aufrufs nie.
- **F-7:** entweder lesbare Spalten (Rolle, `state`, `validTo`) auch für die übrigen Zuweisungen nutzen oder die Grenze
  unter „Hingenommen“ nennen und an slice-508 geben.
- **F-8:** „leert dieselben Angaben wie SPEC-125 e) bzw. SPEC-679 Nr. 4 b)“.
- **F-10:** „Keine Abweisung sind ein Ausfall der Datenhaltung (…) und eine ungültige Form der Angaben von
  `activate`.“ FN-11 c) auch mit einer `BlfException` mit `PERSISTENCE_UNAVAILABLE`.

F-1 und F-2 blockieren den Text für `main`. F-3 bis F-10 blockieren nicht; sie passen in denselben Durchgang.

## Negativbefunde

- **Ganzer Sollzustand:** Trifft zu. Bei `iam` setzt ihn allein der jüngste Auftrag (`SPEC-225` Nr. 3 a)). Bei anderen
  Fachdomänen folgt der Unterschied aus dem gelesenen Istzustand, und ein fehlender einschränkender Auftrag entsteht
  nach `SPEC-677` Nr. 1 f). Das gilt auch, wenn der jüngere Auftrag erweitert.
- **Offener Aufruf und abgelaufene Lease:** Der Aufruf steht an der Ressource, nicht im Auftrag. Ein Entzug läuft nach
  `SPEC-677` Nr. 3 e), eine Erweiterung wartet die Frist ab; `endedAt` ist bestimmt, sobald ein anderer Auftrag beginnt.
- **Zwei Replikate:** Liest eines die Zeile und das andere nicht, hält die gespeicherte Lease beide auseinander, und die
  Prüfung vor dem Senden erkennt den überholten Auftrag.
- **Gleiche `desiredVersion`:** Bei `iam` ausgeschlossen, das Tripel ist eindeutig (`SPEC-451` Nr. 2).
- **Löschauftrag nach Reaktivierung:** Entspricht dem bestehenden Ausgang bei `QUARANTINED`. Hat der Löschaufruf schon
  gewirkt, findet der jüngere Auftrag das Konto nicht mehr und legt es nach `SPEC-450` Nr. 2 g) neu an.
- **Ende trotz nicht lesbarer Urheber:** Deckt sich mit
  [`LH-FA-41`](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) b) und `SPEC-402` Nr. 8.
- **`SPEC-680`:** Kein Widerspruch für Fachdomänen außer `iam`; eine Zeile in `HELD` wird in jedem Arbeitslauf erneut
  geprüft. Für `iam` gilt F-2. **`SPEC-365` Nr. 3:** Der Nachweis steht am Paar, nicht im Auftrag; offen ist F-3.
- **Ausdehnung auf die vier Arbeiten:** Gerechtfertigt, jede kann im selben Mandanten einen Entzug tragen. Die
  ausgenommenen Arbeiten tragen keinen oder haben je Mandant eine Einheit.
- **Kennungen:** `PRV-CT-229`, `BGW-SC-10` und `SPEC-1017` sind auf `main` und in den zwölf zuletzt geänderten Zweigen
  frei.
- **Keine ADR:** Zutreffend. Keine gelesene ADR legt Rückgabeform oder Zahl der Operationen von `OrderStore` fest;
  [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) und
  [ADR-0209](../plan/adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) (Übernahme) sind durch b) gewahrt. F-6
  berührt [ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) und ist ohne neue ADR zu
  beheben.
- **Referenz-Richtung:** Der Entwurf nennt in der Spezifikation weder ADR noch Slice.
- **`SPEC-041`-Satz:** Richtig und mit
  [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) vereinbar; FN-11
  prüft beide Richtungen.

## Verdikt

**Nicht bestanden** wegen F-1 und F-2; der Satz zu `SPEC-041` und FN-11 sind bestanden (F-10 redaktionell). Die
Grundrichtung des Entwurfs trägt. Eine Nachschau allein zu F-1 und F-2 genügt.

## Nachschau (2027-01-01)

Geprüft gegen `55c02e04c`: die Behebung von F-1 und F-2, die neuen Sätze zu F-3, F-4 und F-10 und was durch die
Korrektur neu entstanden ist. Gelesen, kein Test und kein Gate gefahren.

| ID | Ausgang |
|---|---|
| F-1 | behoben: `SPEC-119` Nr. 3 f) erreicht abgeschlossene Aufträge, Ressourcen mit weiterem Bedarf und getilgte berechnete Werte; `PRV-CT-229` (7), (9), (10) belegen es |
| F-2 | behoben: h), `SPEC-989` Nr. 2 und Nr. 3, `SPEC-677` Nr. 6 d); `PRV-CT-229` (11) |
| F-3, F-4 | behoben, kein Widerspruch zu `SPEC-225` Nr. 3, `SPEC-365` Nr. 3 a) |
| F-5, F-6, F-8, F-9, F-10 | behoben |
| F-7 | behoben für lesbare Rolle, `state` und `validTo`; der Ersatz für die übrigen Fälle ist N-1 |

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Ist Rolle, `state` oder `validTo` einer anderen Zuweisung nicht lesbar, „zählt der Datensatz nicht“. Weil die Zielvorgabe die vollständige Menge nennt, entzieht der nächste Auftrag das Recht einer wirksamen Zuweisung, ausgelöst durch eine fremde Änderung und ohne Entscheidung. Verlangen zwei Rollen dieselbe Gruppe und endet die lesbare, entfällt die Mitgliedschaft. Derselbe Buchstabe lässt zugleich das eigene Ende dieser Zeile warten: Die Relation besteht dann weiter, das Recht im Ziel nicht | [`LH-FA-41`](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) b) und „Boundary (zweite Rolle)“ | `SPEC-315` Nr. 5 e), NP-16 b) | ja: NP-16 b) mit gemeinsamer Gruppe | Zuweisung |
| N-2 | LOW | Die Freigabe stellt eine nicht lesbare Zeile auf `PENDING`, ohne den Inhalt zu ändern; nach der Heilung steht `held` noch darin, obwohl es mit der Freigabe entfällt | `SPEC-989` Nr. 3 e) | ebenda | ja | Freigabe |

**Ersatztext zu N-1**, statt „ist eine dieser Angaben nicht lesbar, zählt der Datensatz nicht. So hält er kein Ende und
keine Sperre auf, und kein Recht kommt durch ihn hinzu.“:

> Ist eine dieser Angaben nicht lesbar und sagt keine lesbare, dass die Zuweisung bzw. der Zugriff nicht wirkt, zählt
> der Datensatz, solange seine Relation besteht; sie nennt Rolle bzw. Beziehungsart und Zielobjekt. Er erhält allein,
> was die jüngste Zielvorgabe des Paars schon trägt, und fügt ihr nichts hinzu. So hält er kein Ende und keine Sperre
> auf, kein Recht kommt durch ihn hinzu, und kein wirksames entfällt. Er ist nach SPEC-486 Nr. 1 d) (2) gemeldet.

NP-16 b) lautet dann: Ende und Sperre wirken, das Recht der anderen bleibt, auch bei gemeinsamer Gruppe; nach einer
Sperre und ihrem Aufheben kommt es ohne lesbare Angaben nicht neu hinzu. Rote Mutationen: Zeile zählt nicht; Zeile fügt
ein Recht hinzu. Der Punkt unter „Hingenommen“ ändert sich zu: Ein Recht mit nicht lesbarem Ende kann bis zur Heilung
über seine Frist bestehen, gemeldet. Das gilt für die Zeile selbst ohnehin schon.

**Zu N-2:** „`held` entfällt, wenn der Auftrag wieder lesbar ist“ genügt.

**Negativbefunde der Nachschau:**

- **Ersatzauftrag nach dem Leeren:** Er entsteht allein zu einem fortbestehenden Objekt, beim Löschen des Quellobjekts
  also nicht. Für ein ausgetretenes oder gesperrtes Objekt trägt er dessen heutigen Sollzustand und legt kein Konto an
  (`SPEC-225` Nr. 3).
- **Kein Entzug geht durch das Leeren verloren:** Was zu entziehen ist, folgt aus der Positivliste und dem gelesenen
  Istzustand, nicht aus früheren Aufträgen (`SPEC-119` Nr. 3 f), Neustellen; `SPEC-450` Nr. 2 c)).
- **[`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten):** Aufträge tragen
  pseudonymisierte Werte als Form; das Leeren entfernt auch sie. Die Freigabe der Tresoreinträge hängt an den Versionen
  des Objekts, nicht am Auftrag.
- **Zeile zu einer anderen Person nach `PENDING`:** Richtig und näher an
  [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h) als der Vorschlag aus F-2:
  Die Freigabe gilt allen zurückgehaltenen Aufträgen außer denen zur eigenen Person.

**Verdikt der Nachschau:** Baubar, sobald der Satz zu N-1 ersetzt ist. N-2 ist redaktionell. Eine weitere Runde ist
nicht nötig.
