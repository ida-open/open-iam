# ADR-0208: Ein Prozess läuft mit den ursprünglichen Angaben weiter, wenn eine spätere Änderung ihn scheitern lässt

**Status:** Accepted, teils abgelöst durch
[ADR-0212](0212-weiterlaufen-bei-unbestimmtem-attribut.md) (Nr. 1 und Text zu k) (1), allein für
`EVALUATION_BASIS_DORMANT`)

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein in zwei Punkten und allein
unter den Voraussetzungen aus Nr. 1: in Nr. 3, dass bei einer Abweichung N wirkt, wenn keine hinzugekommene Identität
betroffen ist, und in Nr. 5 die Sätze zu einem anderen Fehler und zur endgültigen Abweisung von O. Außerdem
[ADR-0046](0046-urheber-und-prozessbefehle.md) allein in der Konsequenz, dass nach einer abgewiesenen Wirkung eine
spätere Einschränkung unterbleibt, soweit Nr. 1 gilt. Alles Übrige gilt fort.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
[ADR-0046](0046-urheber-und-prozessbefehle.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
[ADR-0167](0167-ende-des-wartens-bei-fremder-aenderung.md) — bleiben, werden ergänzt

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 e) (3), Nr. 4 d), e) und
neu k), [SPEC-123](../../../spec/specification.md#spec-123--audit-ereignis),
[SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 9 b),
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 3
und Nr. 4, [ARC-004](../../../spec/architecture.md#arc-004)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

O ist der Stand des auslösenden Ereignisses mit den eigenen Schreibungen des Prozesses, N der aktuelle Stand. Weichen
sie ab, wirkt in der Regel N.

**Die Lücke:** Ein Prozess soll erst eine Angabe übernehmen oder eine neue Rolle zuweisen und danach eine Rolle von U
beenden. U ändert nach dem Auslöser die Angabe, und der erste Schritt scheitert. Die Instanz endet mit `FAILED`, und U
behält die Rolle. Auf O wird heute allein zurückgegriffen, wenn N an einem eigenen Vorteil scheitert.

Für die Zuweisung an U braucht es nicht einmal einen unzulässigen Wert: Sobald U die Angabe schreibt, auch mit demselben
Wert, zählt U als Urheber. Die Zuweisung wird als eigener Vorteil abgewiesen, und die Instanz endet sofort.

Der Operator hat am 2026-12-23 dem Ausarbeiten dieser Richtung zugestimmt, nicht dem Inhalt: Der Prozess soll mit den
ursprünglichen Angaben weiterlaufen, damit ein späterer Entzug nicht ausbleibt.

**Herleitung.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nennt als auslösend, „wer etwas
ändert, von dem Inhalt oder Weg einer späteren Wirkung abhängen“, und verlangt, dass niemand durch eine Verarbeitung für
sich selbst ein Recht gewinnt. Den Eintritt einer späteren Einschränkung nimmt es nur für den Fall aus, dass sich nach
einer Änderung „nicht mehr feststellen“ lässt, was sich ohne sie ergeben hätte. Hier lässt es sich feststellen: Welcher
Entzug folgt, steht auf O fest. [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) trägt das
Weiterlaufen also, sagt es aber nicht zu.
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) entscheidet den Fall nicht.
Deshalb Frage 1.

## Entscheidung

Wir wählen: **Steht noch ein Entzug aus, geht der Prozess nach einem solchen Scheitern mit den Angaben beim Auslöser
weiter und lässt aus, was nicht entzieht. Ältere Werte schreibt er dabei nie.**

### 1. Voraussetzungen

**Ein Entzug steht aus:** Der fällige oder ein späterer Schritt auf dem Weg von O ist `END_ASSIGNMENT`,
`DELETE_RELATION` oder `REPLACE_RELATION`. Dazu kommt einer dieser Fälle:

- **N scheitert, und O ist ein anderer Kandidat.** Dann gilt O.
- **O ist schon gewählt, weicht von N ab, und sein Befehl wird abgewiesen.** So liegt es, wenn die Änderung U neu ins
  Spiel bringt.
- **Der Befehl wird endgültig als eigener Vorteil abgewiesen,** auch wenn O und N gleich sind.

O und N unterscheiden sich allein durch fremde Änderungen am auslösenden Objekt; einen weiteren Beleg der Ursache
verlangt die Regel nicht. Beim eigenen Vorteil genügt die Abweisung selbst: Der Speicher hält fest, wer eine Angabe
geschrieben hat, aber nicht, ob das vor oder nach dem Auslöser war. Die Zuweisung unterbleibt in jedem Fall.

| Fall | Weiter | Grund |
|---|---|---|
| Wert vergeben, ungültig nach Schema, geschützt; Ziel fehlt oder hat den falschen Typ; Validierung verletzt | ja, wenn O und N verschieden sind | Fehler der Angaben |
| Angabe entfernt oder nicht auswertbar | ja, auch in einem Regelschritt | der einfachste Weg, den Entzug abzuwenden |
| Zuweisung oder Anfrage unzulässig, etwa Funktionstrennung | ja, wenn O und N verschieden sind | Fehler der Angaben |
| Eigener Vorteil | ja, nachdem auch der bestehende Rückgriff auf O nicht wirkt | siehe oben |
| Ausfall von Policy, Pseudonymisierung oder Datenhaltung, Zeitgrenze, Versionskonflikt | nein | wie bisher wiederholt |
| Prüfung oder Port für diesen Befehl nicht eingerichtet (`PORT_NOT_CONFIGURED`) | nein | liegt an der Einrichtung, nicht an der Änderung |
| Urheber oder Herkunft unbekannt | nein | wie bisher |

### 2. Was dann geschieht

| Befehl | Wirkung |
|---|---|
| `END_ASSIGNMENT`, `DELETE_RELATION` | wirkt nach O, wenn die Prüfung ihn zulässt |
| `REPLACE_RELATION` | wirkt nach O, solange die bisherige Beziehung besteht; sonst ausgelassen. Weist die Prüfung ihn ab, wird er ausgelassen, wenn danach noch ein Entzug aussteht |
| `UPDATE_OBJECT`, `CREATE_OBJECT`, `CREATE_RELATION`, `ASSIGN_ROLE`, `REQUEST_ASSIGNMENT` | ausgelassen |

Ausgelassen heißt: Nach dem Scheitern wird der Befehl nicht weiter geprüft und nicht ausgeführt, und der Prozess geht
weiter. Er bewirkt nichts; deshalb hält auch ein eigener Vorteil oder ein unzulässiger ursprünglicher Wert den Entzug
nicht auf. `REPLACE_RELATION` wirkt immer ganz oder gar nicht: Entfernen und Anlegen werden gemeinsam geprüft und in
einer Transaktion geschrieben.

**Liest ein späterer Schritt ein ausgelassenes Feld des auslösenden Objekts,** gilt für ihn wieder O nach dieser
Tabelle. Der gespeicherte Wert ist dort der, den der Prozess ersetzen sollte. So tritt ein Entzug ein, der von dem Feld
abhängt, und aus dem alten Wert entsteht keine Rolle. Hat jemand das Feld seither geändert, gilt die gewöhnliche Wahl.

Führt O auf einen anderen Weg, wechselt der Schritt den Weg nach SPEC-401 Nr. 4 e). Wirkt O später allein wegen der
damit entstandenen Sperre des N-Zweigs, gilt die Tabelle dort ebenso.

### 3. Beispiel: Versetzung

Die Personalstelle ändert die Abteilung von U. Der Prozess weist U die neue Rolle zu und beendet danach die alte.

| Was U nach dem Auslöser tut | Schritt 1, neue Rolle | Schritt 2, alte Rolle |
|---|---|---|
| Abteilung auf einen gültigen anderen Wert | O ist gewählt, weil U hinzukam; eigener Vorteil; ausgelassen | endet |
| Abteilung erneut mit demselben Wert | O und N gleich; eigener Vorteil; ausgelassen | endet |
| Abteilung auf einen Wert ohne gültige Rolle | wie erste Zeile | endet |
| Abteilung entfernt | N nicht auswertbar; ausgelassen | endet |
| Ein Dritter statt U ändert sie, und N scheitert | ausgelassen | endet |
| Ein Dritter ändert sie auf einen gültigen Wert | N wirkt wie bisher, U erhält die Rolle zur neuen Abteilung | endet |

Kam U hinzu, entsteht wie bisher eine Folgeinstanz zu Us Änderung. U ist dort auslösend und erhält auch dort keine
Rolle.

### 4. Wer als auslösend zählt

Für einen Entzug nach O zählen die Urheber von O **und** von N. Sonst könnte U N absichtlich scheitern lassen, um ein
für U günstiges O zu bekommen. Der bestehende Rückgriff nach SPEC-401 Nr. 4 d) geht vor und bleibt unverändert.

### 5. Zählung, Wiederholung, gleichzeitige Änderungen

- **Sofort, ohne eigenen Versuch:** in derselben Transaktion, unter derselben Objektsperre, unabhängig von
  `retryPolicy`.
- **Scheitert auch der Entzug nach O,** zählt ein Versuch mit dem Fehler von N, und der nächste Durchlauf wählt neu.
  Fällt dabei die Policy oder Pseudonymisierung aus, zählt kein Versuch.
- **Erst beim Schreiben erkannt:** Belegt eine andere Transaktion den Wert zwischen Prüfung und Schreiben, zählt ein
  Versuch. Der nächste Durchlauf erkennt es in der Prüfung.
- **Die spätere Änderung geht nicht verloren.** Sie ist gespeichert und hat ihr eigenes Ereignis. Passt es zum Auslöser
  des Prozesses, beginnt damit eine eigene Instanz.

### 6. Was sichtbar ist

- **Das Audit** nennt am Schritt das Weiterlaufen, den Fehlercode, beide Objektversionen und ob etwas ausgelassen wurde.
  Es nennt keine Werte und kein Attribut. Ein eigener Vorteil steht dort zusätzlich als Abweisung
  ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)).
- **Die Instanz** endet regulär. Wer nachtragen soll, was ausgelassen wurde, findet es im Audit, nicht am Status.

## Fragen an den Operator

Beantwortet am 2026-12-23: Frage 1 „Ja“, Frage 2 „Ja“; das ausgelassene Feld ist zur Kenntnis genommen.

### Frage 1 — Anforderung: Soll das Lastenheft es zusagen?

> Heute sagt das Lastenheft nicht, was geschieht, wenn eine spätere Änderung einen Prozess scheitern lässt. Soll dort
> stehen, dass ein Entzug dadurch nicht ausbleibt?

- **Ja (Empfehlung):** Die Zusage ist prüfbar und fällt bei einem späteren Umbau auf.
- **Nein:** Der Bau bleibt gleich und ist zulässig. Er ist dann eine technische Festlegung, die ohne Sie änderbar ist.

Satz für [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), nach „Der Entzug und dieses Ende sind
mit ihrem Grund auditiert.“:

> Scheitert eine Regel oder ein Befehl der Verarbeitung allein, weil nach dem Auslöser eine Angabe des auslösenden
> Objekts geändert, erneut gesetzt oder entfernt wurde, hält das einen späteren Entzug einer Rolle oder Beziehung nicht
> auf: Die Verarbeitung läuft dann mit den Angaben beim Auslöser weiter und lässt aus, was nicht entzieht. Eine
> Beziehung legt sie dabei allein an Stelle einer bestehenden an. Das ist mit seinem Grund auditiert. Nicht zugesagt ist
> es, wenn der Entzug von etwas Ausgelassenem abhängt, wenn ihn eigener Programmcode der Anwendung ausführt oder
> solcher davor scheitert, wenn er selbst auch mit den Angaben beim Auslöser unzulässig ist, wenn ein anderes Ereignis
> als die Änderung dieses Objekts die Verarbeitung ausgelöst hat und wenn das auslösende Objekt gelöscht ist.

Akzeptanzkriterium:

> **Boundary (Scheitern durch spätere Änderung):** Gegeben: Ein Prozess, der eine Angabe eines Objekts in ein
> eindeutiges Attribut übernimmt und danach eine Rolle einer Person beendet, und ein zweiter, der ihr vor dem Beenden
> eine andere Rolle nach dieser Angabe zuweist. Wenn: sie die Angabe nach dem Auslöser so ändert, dass der erste Schritt
> scheitert, in weiteren Läufen erneut mit demselben Wert setzt und entfernt. Dann: endet die Rolle in jedem Lauf, die
> andere erhält sie nicht, ein seither von Hand geänderter Wert bleibt, und das Audit nennt den Grund.

### Frage 2 — Anforderung: Soll die alte Rolle auch enden, wenn der Prozess die neue nicht vergeben darf?

> Eine Person wird versetzt. Der Prozess soll ihr die neue Rolle geben und danach die alte beenden. Hat sie eine
> Angabe, nach der sich die neue Rolle richtet, irgendwann selbst gesetzt, darf der Prozess ihr die neue Rolle nicht
> geben. Heute bricht er dann ab, und sie behält die alte.

- **Ja (Empfehlung):** Die alte Rolle endet. Niemand hält sie fest, indem er die eigene Angabe noch einmal speichert.
  Nachteil: Auch wer nichts abwenden wollte, steht ohne beide Rollen da, bis jemand die neue von Hand vergibt. Der
  Prozess gilt als beendet; der Hinweis steht nur im Audit.
- **Nein:** Der Prozess bricht ab wie heute. Wer die Angabe selbst setzen darf, kann den Entzug so weiter abwenden.

**Bei „Nein“ ändert sich der Text so:** Der dritte Fall in Nr. 1 und in k) (1) entfällt; die Zeile „Eigener Vorteil“ in
Nr. 1 gilt allein, wenn O und N verschieden sind. Die zweite Zeile in Nr. 3 kommt unter „Hingenommen“ und entfällt in
R9. Im Satz und im Kriterium für das Lastenheft entfällt das erneute Setzen, in SPEC-123 „und bei gleichen Kandidaten“.

### Zur Kenntnis

- **Ausgelassenes Feld:** Sollte der gescheiterte Schritt ein Feld schreiben, bleibt es, wie es ist; jemand muss es von
  Hand nachtragen, und das zeigt allein das Audit. Den ursprünglichen Wert einzutragen, könnte einer anderen Person aus
  einer überholten Angabe ein Recht geben (Alternative D).
- **Ersetzte Beziehung:** Ersetzt der Schritt eine bestehende Beziehung, entsteht die zum ursprünglichen Ziel. Auch aus
  ihr kann eine andere Person ein Recht bekommen. Wer den Schritt scheitern ließ oder den Prozess auslöste, gewinnt nie.
- **Grenze:** Belegt jemand den benötigten Wert über ein **anderes** Objekt, bleibt der Entzug weiter aus. Alle Grenzen
  stehen unter „Hingenommen“.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Unverändert lassen | Kein Bau | Wer die Angabe ändern darf, wendet den eigenen Entzug ab |
| B — Erst weiterlaufen, wenn alle Versuche verbraucht sind | N bekommt mehr Gelegenheit | Der Entzug verzögert sich um alle Wiederholungen; die Folge hängt an `retryPolicy` |
| **C — Gescheiterten Schritt auslassen, wenn er nicht selbst entzieht (gewählt)** | Schreibt nie einen älteren Wert, braucht keinen Vergleich mit neueren Werten | Ausgelassenes muss jemand nachtragen; hängt der Entzug über ein anderes Objekt davon ab, kann er ausbleiben |
| D — Ursprünglichen Wert eintragen, neuere Werte schonen | Spätere Schritte finden den Wert überall | Dritte können aus einer überholten Angabe ein Recht bekommen; braucht je Attribut einen Vergleich mit neueren Werten, an anderen Objekten über Zeitpunkte und damit abweichende Uhren |
| E — O ohne Einschränkung ausführen, wie beim bestehenden Rückgriff | Kleinster Bau | Überschreibt neuere Werte und stellt entfernte Rollen und Beziehungen wieder her |
| F — Direkt zum Entzug springen | Entzug sicher | Übergeht Warteschritte und Bedingungen der Definition; der Prozess tut, was niemand freigegeben hat |
| G — Jeden gescheiterten Schritt auslassen, auch ohne spätere Änderung | Schließt auch die Belegung über ein anderes Objekt | Ein Fehler in Definition oder Daten nähme Personen die alte Rolle, ohne dass jemand eingegriffen hat |

## Konsequenzen

- **Positiv:** Weder ein vergebener, ungültiger, geschützter, entfernter noch ein selbst gesetzter Wert hält einen
  Entzug auf, soweit der Entzug selbst zulässig ist.
- **Negativ:** Es kann fehlen, was der Prozess schreiben oder vergeben sollte. Bisher fehlte es auch, dazu der Entzug.
- **Negativ:** Eine Instanz, die bisher mit `FAILED` auffiel, endet nun regulär. Der Hinweis steht im Audit.
- **Bestand:** Laufende Instanzen folgen der Regel ab dem nächsten Schritt. Ohne belegte Ereignisgrundlage gilt weiter
  SPEC-401 Nr. 4 g). Eine Instanz ohne `originalState` hält ein ausgelassenes Feld nicht fest; dort gilt für spätere
  Schritte die gewöhnliche Wahl.
- **Speicher und Schema:** Keine neue Tabelle oder Spalte. Die JSON-Listen `branchReturns` und `originalState` der
  Prozessinstanz bekommen je Eintrag ein optionales Feld. Das Audit bekommt einen Wert für `basisReason` und zwei
  optionale Felder; sie stehen nur bei Werten in den kanonischen Bytes, bestehende Prüfsummen bleiben gleich. Eine
  ältere Programmversion kennt die neuen Angaben nicht.
- **Aufwand:** klein bis mittel. `blf-api` (Audit), `blf-process` (Wahl, Regelschritt, Weg von O, Kennzeichen),
  `blf-engine` (bisherige Beziehung prüfen), Speicherung und Audit-Kette, Tests. Das ist eine Schätzung.
- **Voraussetzung:** Eindeutigkeit und Validierung werden im Prozessbefehl schon vor dem Schreiben geprüft. Bis dahin
  greifen diese beiden Fälle nicht.

**Hingenommen:**

| Was offen bleibt | Warum | Neu zu prüfen, wenn |
|---|---|---|
| Eine Änderung an einem **anderen** Objekt lässt N und O gleich scheitern, etwa weil es den Wert belegt | Für andere Objekte gibt es keinen Stand beim Auslöser; Alternative G nähme Rollen auch ohne Eingriff | der Fall gemeldet wird |
| Ein Entzug, dessen Bedingung oder Ziel über ein anderes Objekt oder ein berechnetes Attribut aus Ausgelassenem folgt, kann ausbleiben; ebenso kann dort ein späterer Schritt nach dem gespeicherten Wert wirken | Dort lesen O und N denselben gespeicherten Stand oder es gilt die Regel für offene Positionen | ein solcher Prozess gemeldet wird |
| Wartet der Prozess auf ein Ereignis, das erst der ausgelassene Schritt erzeugt hätte, läuft die Frist ab, und der Entzug bleibt aus | Warteschritte zu überspringen änderte den freigegebenen Ablauf | ein solcher Prozess gemeldet wird |
| Eine Einschränkung allein durch ein geschriebenes Feld (`UPDATE_OBJECT`) zählt nicht als ausstehender Entzug; der Prozess scheitert dann wie heute | Ob ein Wert einschränkt, hängt vom aktiven Modell ab | ein solcher Prozess gemeldet wird |
| Eine Beziehung, deren Ersatz auf O unzulässig ist oder der störenden Person nützt, bleibt bestehen; ein späterer Entzug tritt trotzdem ein | Ohne zulässiges neues Ziel gibt es keinen Ersatz | der Fall gemeldet wird |
| Eine Person kann die alte Rolle verlieren und die neue nicht erhalten, auch wenn sie die eigene Angabe schon vor dem Auslöser gesetzt hat | Der Speicher unterscheidet das nicht; einen eigenen Vorteil gäbe es in keinem Fall | die Urhebermenge den Zeitpunkt trägt |
| Wäre der erste Schritt auch ohne die Änderung gescheitert, tritt der Entzug nach einer Änderung trotzdem ein | O wird nicht geprüft, damit niemand den Entzug über O aufhält; der Entzug steht so in der freigegebenen Definition | der Fall gemeldet wird |
| Ein Entzug allein in einer Activity zählt nicht als ausstehend; scheitert eine Activity vor dem Entzug, bleibt er aus | Der Kern kennt ihren Inhalt nicht | eine Activity ihre Befehlsarten deklariert |
| Prozesse mit einem anderen Auslöser als `ObjectChanged.v2` folgen der Regel nicht | Sie haben keine Ereignisgrundlage | ein weiterer Auslöser eine erhält |
| Bei einem Prozess mit Verzweigung kann eine Person den Wechsel zwischen den Wegen durch laufende Änderungen wiederholen | Jede Runde braucht eine neue Änderung, und jede steht im Audit; besteht schon heute | der erste Trigger unten eintritt |

## Fitness Function

U ist die Person, deren Rolle der Prozess am Ende beendet. „Weiter“ heißt: Der Schritt ist erledigt, kein Versuch
gezählt, die Rolle endet genau einmal.

| Fall | Aufbau | Erwartung | Rote Mutation | Target |
|---|---|---|---|---|
| R1 | `UPDATE_OBJECT` übernimmt eine Angabe; U ändert sie auf einen vergebenen Wert; je gewöhnliches, stabiles und rückführbares Attribut | weiter, Feld unverändert, `REJECTED_FALLBACK` mit `omitted`, nichts im Tresor | kein Weiterlaufen; Wert von O geschrieben | `make test`, `make e2e-embedded` |
| R2 | wie R1, je ungültig nach Schema, vom Wächter abgewiesen, Validierung verletzt | weiter | allein Eindeutigkeit löst aus | `make test` |
| R3 | `REPLACE_RELATION`; U nennt als Ziel ein fehlendes Objekt und eines falschen Typs | weiter, Beziehung zum ursprünglichen Ziel; besteht die bisherige nicht mehr, ausgelassen | die Beziehung entsteht auch ohne bisherige | `make test` |
| R4 | U entfernt die Angabe; einmal liest sie der Befehl, einmal ein Regelschritt davor | weiter | nur Abweisungen der Vorbereitung lösen aus; Regelschritt ausgenommen | `make test`, `make e2e-embedded` |
| R5 | (a) Angabe unverändert, ein anderes Objekt nahm den Wert; (b) O und N verschieden, beide unzulässig | (a) gescheiterter Versuch, danach `FAILED`; (b) weiter | (a) jedes Scheitern löst aus; (b) O wird vor dem Auslassen geprüft | `make test` |
| R6 | R1 ohne entziehenden Schritt auf dem Weg von O; ebenso Versetzung ohne zweiten Schritt | gescheiterter Versuch bzw. sofort `FAILED` | Bedingung „Entzug steht aus“ fehlt | `make test` |
| R7 | wie R1, ein Dritter hat das Zielfeld nach dem Auslöser von Hand geändert, am auslösenden und an einem anderen Objekt | der Wert von Hand bleibt | O wird geschrieben | `make test` |
| R8 | `ASSIGN_ROLE`, `REQUEST_ASSIGNMENT`, `CREATE_RELATION`, `CREATE_OBJECT` scheitern auf N, O ist zulässig | nichts vergeben oder angelegt, `omitted`, weiter | O wird ausgeführt | `make test` |
| R9 | Versetzung nach Nr. 3, je Zeile der Tabelle; zweiter Fall: `REPLACE_RELATION` nützt U auf O und ist der letzte Entzug | nach Nr. 3; zweiter Fall: keine Wirkung, Abweisung auditiert, Versuch mit dem Fehler von N | nur ein gewähltes N löst aus; gleiche Kandidaten ausgenommen; die Prüfung eines auszulassenden Befehls entscheidet; nur die Urheber von O zählen | `make test`, erste drei Zeilen auch `make e2e-embedded` |
| R10 | N scheitert mit `POLICY_UNAVAILABLE`, `PSEUDONYMIZATION_UNAVAILABLE`, `CAUSES_MISSING`, `PORT_NOT_CONFIGURED`, `OBJECT_VERSION_CONFLICT`; O und N verschieden | bisheriger Ausgang | jeder Fehler löst aus | `make test` |
| R11 | O führt auf den anderen Zweig, dort `ASSIGN_ROLE` und dann der Entzug | Wegwechsel, nichts vergeben, Rolle endet; auch nach Neustart zwischen den Schritten | das Kennzeichen am Rückwechsel fehlt oder geht verloren | `make test`, `make integration-test` |
| R12 | Zweite Transaktion belegt den Wert zwischen Prüfung und Schreiben von N | ein gezählter Versuch ohne Teilzustand, im nächsten Durchlauf weiter | Auslassen in der abgebrochenen Transaktion | `make integration-test` |
| R13 | Die spätere Änderung hat ein eigenes passendes Ereignis; einmal kam U hinzu, einmal ein Dritter | eigene Instanz; Folgeinstanz allein, wenn eine betroffene Identität hinzukam | Auslassen legt immer oder nie eine Folgeinstanz an | `make test` |
| R14 | Audit-Kette mit Ereignissen vor und nach der Erweiterung | alte Prüfsummen gleich; kein Wert und kein Attribut in den neuen | neue Felder stehen immer in den Bytes | `make contract-test` |
| R15 | R1 durch einen Dritten; danach liest eine Regel das ausgelassene Feld: (a) der Entzug tritt allein beim Wert von O ein; (b) davor steht eine Zuweisung an eine weitere Person nach dem Feld; (c) wie (a), aber jemand hat das Feld nach dem Auslassen von Hand geändert; (d) wie (b), und ein für das Feld über eine Beziehung gelesenes Objekt ist gelöscht | (a) Rolle endet; (b) keine Zuweisung nach dem alten Wert, Rolle endet; (c) die gewöhnliche Wahl gilt; (d) keine Zuweisung nach dem alten Wert | das Kennzeichen am Eintrag fehlt oder überlebt den Neustart nicht; es gilt trotz späterer Änderung; bei (d) wirkt N | `make test`, `make integration-test` |

## Entwurf der Spezifikation

Maßgeblich wird der Text erst mit der Annahme. Bis dahin ändert sich die Spezifikation nicht.

**SPEC-401 Nr. 3 e) (3),** erster Satz:

> Wirkt der Befehl zu Gunsten (SPEC-386 Nr. 9 b)), geht die Instanz ohne Wiederholung nach `FAILED`, außer nach Nr. 4
> k).

**SPEC-401 Nr. 4 d),** „Andere Fehler und die endgültige Abweisung von O folgen Nr. 3 e).“ wird:

> Andere Fehler und die endgültige Abweisung von O folgen k) und, wenn dessen Voraussetzungen fehlen, Nr. 3 e).

**SPEC-401 Nr. 4, neuer Buchstabe k):**

> **Weiterlaufen nach einem Scheitern:** Ein Entzug ist in diesem Buchstaben ein `APPLY_COMMAND` mit `END_ASSIGNMENT`,
> `DELETE_RELATION` oder `REPLACE_RELATION`.
> - (1) **Voraussetzungen:** Der fällige oder ein von ihm auf dem Weg von O erreichbarer Schritt ist ein Entzug; ein
>   `BRANCH` nach einem noch nicht ausgeführten `EVALUATE_RULE` nimmt dafür beide Ziele, und ein Schritt hinter einem
>   Warteschritt, `EMIT_EVENT` oder `INVOKE_ACTIVITY` zählt. O liest keine offene Position (a) (5)). Außerdem gilt einer
>   dieser Fälle:
>   - N ist nach c) gewählt und seine Vorbereitung weist mit `CommandRejected` ab, oder die Auswertung von N scheitert
>     mit `EVALUATION_ERROR` oder `EVALUATION_BUDGET_EXCEEDED`, die von O nicht. Dann verwendet der Schritt O nach (2).
>     `OWN_ADVANTAGE_REJECTED` folgt zuerst d).
>   - O ist nach c) oder d) gewählt und weicht nach c) von N ab, und die Vorbereitung von O weist mit `CommandRejected`
>     ab. Dann wird der Befehl nach (2) ausgelassen, wenn er auslassbar ist.
>   - Die Vorbereitung weist O bei gleichen Kandidaten mit `OWN_ADVANTAGE_REJECTED` ab. Dann gilt dasselbe.
>
>   Ausgenommen sind `CAUSES_MISSING`, `PORT_NOT_CONFIGURED`, `OBJECT_VERSION_CONFLICT`, fehlende Herkunft (g)) und
>   jeder Fehler, der nach Nr. 3 e) (3) keinen Versuch zählt.
> - (2) **Wirkung:** Auslassbar ist jeder Befehl außer `END_ASSIGNMENT` und `DELETE_RELATION`, wenn danach auf dem Weg
>   von O noch ein Entzug erreichbar ist. Verwendet der Schritt O, wirken `END_ASSIGNMENT` und `DELETE_RELATION` nach
>   bestandener Vorbereitung. `REPLACE_RELATION` wirkt ebenso, wenn die Relation zu `previousTargetId` besteht; besteht
>   sie nicht, wird der Befehl ausgelassen. Weist seine Vorbereitung ihn ab, wird er ausgelassen, wenn er auslassbar
>   ist, sonst gilt (6). `UPDATE_OBJECT`, `CREATE_OBJECT`, `CREATE_RELATION`, `ASSIGN_ROLE` und `REQUEST_ASSIGNMENT`
>   werden ohne Vorbereitung von O ausgelassen. Ausgelassen heißt: Der Befehl wird nicht angewandt, und der Schritt
>   endet mit `NO_EFFECT`. Bei `UPDATE_OBJECT` nennt der Eintrag nach a) (1), was O ergab, mit `omitted` und den
>   Urhebern von N in `adoptedCauses`.
> - (3) **Urheber:** In der Vorbereitung und an der Wirkung von O gelten die von O und die von N. Scheiterte die
>   Auswertung von N, sind die von N die des Ereignisses und jeder Fremdänderung nach der Ereignisversion an einer
>   Position, die der Schritt oder der Weg zu ihm nennt.
> - (4) **Regelschritt:** Unter `ObjectChanged.v2` gilt dieser Buchstabe auch für einen `EVALUATE_RULE`, dessen
>   Auswertung auf N so scheitert oder auf N eine Position nach (5) liest. Er hält das Regelresultat von O mit der
>   `decisionId` seiner Auswertung und den Urhebern nach (3) fest. Der folgende `APPLY_COMMAND` wählt neu.
> - (5) **Ausgelassene Position:** Liest N für den Befehl oder den Weg zu ihm unmittelbar am auslösenden Objekt eine
>   Position, deren letzter Eintrag in `originalState` `omitted` trägt, und nennt seither keine Fremdversion sie, wirkt
>   N nicht. Wählt nicht schon c) O, verwendet der Schritt O nach (2). Das gilt auch, wenn kein Entzug mehr aussteht;
>   die dort auszulassenden Befehle werden auch dann ausgelassen. Liest O dabei eine offene Position, gilt a) (5) ohne
>   dessen ersten Punkt.
> - (6) **Zählung:** Weiterlaufen ist kein gescheiterter Versuch. Scheitert auch O und ist der Befehl nicht auslassbar,
>   gilt der Fehler von N nach Nr. 3 e), ohne einen solchen der von O; scheitert O mit einem Fehler, der keinen Versuch
>   zählt, gilt dieser. Eine Abweisung von O mit `OWN_ADVANTAGE_REJECTED` erfasst zusätzlich ihr Ereignis, beim
>   Auslassen im Commit des Schritts, und beendet die Instanz nicht, wenn der Befehl ausgelassen wird oder N mit einem
>   anderen Fehler scheiterte. Meldet erst `apply` den Fehler, gilt Nr. 3 e).
> - (7) **Wegwechsel und Folgeinstanz:** Führt O auf einen anderen Weg, entfällt die Vorbereitung, es gilt e), und der
>   Rückwechsel trägt `afterRejection`. Wirkt O an einem späteren Schritt allein wegen dieser Sperre, gelten (2) und
>   (3). Eine Folgeinstanz entsteht allein nach f), auch wenn der Befehl von O ausgelassen wird.

**SPEC-401 Nr. 4 e),** am Ende:

> Ein Rückwechsel nach k) hält das am Eintrag des Branch fest.

**SPEC-123,** `processSelection` (abschließende Liste von `basisReason` und Felder):

> `basisReason` um `REJECTED_FALLBACK`; `rejectedCode?`, `omitted?`.
>
> `REJECTED_FALLBACK` mit `candidate = O` nennt das Weiterlaufen nach SPEC-401 Nr. 4 k), auch an einem `EVALUATE_RULE`
> und bei gleichen Kandidaten; es geht `ADDED_IDENTITY`, `OWN_ADVANTAGE_FALLBACK`, `RETURN_LIMIT` und `BRANCH_CHANGE`
> vor. `rejectedCode` steht allein dabei und nennt den Fehlercode von N, bei schon gewähltem O den von O; er fehlt bei
> Nr. 4 k) (5). `omitted` steht mit `true`, wenn der Befehl ausgelassen wurde, auch bei `RETURN_LIMIT` nach Nr. 4 k)
> (7), und fehlt sonst. Ein Ereignis `REJECTED` von N entsteht beim Weiterlaufen nicht.

**SPEC-124,** `branchReturns[]` und `originalState[]`:

> `branchReturns[] { branchId, fromTarget, throughObjectVersion, afterRejection? }`; `afterRejection` steht mit `true`,
> wenn der Rückwechsel nach SPEC-401 Nr. 4 k) entstand, und fehlt sonst.
>
> `originalState[]` um `omitted?`; es steht mit `true`, wenn der Befehl nach SPEC-401 Nr. 4 k) ausgelassen wurde, und
> fehlt sonst. `adoptedCauses` steht auch dann.

und der Satz „Die endgültige Abweisung eines Befehls wegen eigener Vorteile führt ohne Wiederholung nach `FAILED`“:

> Die endgültige Abweisung eines Befehls wegen eigener Vorteile führt ohne Wiederholung nach `FAILED` (SPEC-386 Nr. 9
> b), SPEC-401 Nr. 4 d)), außer nach SPEC-401 Nr. 4 k).

**SPEC-386 Nr. 9 b),** am Ende:

> Unter der Standwahl gilt das erst, wenn auch die Ereignisgrundlage nicht wirkt (SPEC-401 Nr. 4 d)). Lässt der Schritt
> den Befehl nach SPEC-401 Nr. 4 k) aus, läuft die Instanz weiter.

**SPEC-462 Nr. 3 und Nr. 4,** je am Ende des Satzes zur Standwahl:

> Scheitert allein die Auswertung am gesperrten Stand oder liest sie ein ausgelassenes Feld, gilt SPEC-401 Nr. 4 k).

**Sicht,** Zustände der Prozessinstanz, Übergang `RUNNING --> FAILED`:

> Policy erschöpft, Timeout oder Befehl zu Gunsten eines Urhebers ohne späteren Entzug

SPEC-440 Nr. 5 bleibt: Er ordnet die Prüfungen am Port; welcher Kandidat danach wirkt, legt SPEC-401 fest. Einen neuen
Fehlercode oder eine neue Aktion gibt es nicht. Die Fälle R1 bis R15 kommen mit der Annahme als Gegenfälle in SPEC-401.

## Re-Evaluierungs-Trigger

- Zu einer Instanz stehen im Audit mehr als drei `PROCESS_STEP_SELECTION` mit `REJECTED_FALLBACK` am selben Schritt.
- Nach einem `REJECTED_FALLBACK` mit `omitted` vergibt jemand die ausgelassene Rolle oder Beziehung von Hand; beides
  steht im Audit.
- Relationen erhalten eine lesbare Historie; dann lässt sich feststellen, ob eine Beziehung bewusst entfernt wurde.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | Auftrag des Operators zum Ausarbeiten, siehe Kontext |
| 2026-12-23 | Nach Review überarbeitet: Auslassen statt älteren Wert schreiben; eigener Vorteil und ausgelassene Felder einbezogen | Review-Report 2026-12-23 zu ADR-0208; der Verweis verfällt mit seinem Ziel |
| 2026-12-23 | Nach der Nachschau ergänzt: Frage 2 zum eigenen Vorteil, offene Position in k) (5), Folgestellen | derselbe Report, Abschnitt „Nachschau“ |
| 2026-12-23 | Accepted durch den Operator, Frage 1 und Frage 2 mit „Ja“ | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0208`.
