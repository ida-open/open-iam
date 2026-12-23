# ADR-0208: Ein Prozess läuft mit den ursprünglichen Angaben weiter, wenn eine spätere Änderung ihn scheitern lässt

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein in zwei Punkten und allein
unter den Voraussetzungen aus Nr. 1: in Nr. 3, dass bei einer Abweichung N wirkt, wenn keine hinzugekommene Identität
betroffen ist, und in Nr. 5 der Satz „Ein anderer Fehler verwendet den regulären Fehlerweg.“ Alles Übrige gilt fort.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
[ADR-0167](0167-ende-des-wartens-bei-fremder-aenderung.md) — bleiben, werden ergänzt

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 d), e) und neu j),
[SPEC-123](../../../spec/specification.md#spec-123--audit-ereignis),
[SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 9 b),
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 3
und Nr. 4

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

O ist der Stand des auslösenden Ereignisses mit den eigenen Schreibungen des Prozesses, N der aktuelle Stand. Weichen
sie ab, wirkt in der Regel N.

**Die Lücke:** Ein Prozess soll erst eine Angabe übernehmen und danach eine Rolle von U beenden. U ändert die Angabe
nach dem Auslöser so, dass der erste Schritt auf N scheitert. Die Instanz verbraucht ihre Versuche und endet mit
`FAILED`. U behält die Rolle. Auf O wird heute allein zurückgegriffen, wenn N an einem eigenen Vorteil scheitert.

Der Operator hat am 2026-12-23 dem Ausarbeiten dieser Richtung zugestimmt, nicht dem Inhalt: Der Prozess soll mit den
ursprünglichen Angaben weiterlaufen, damit ein späterer Entzug nicht ausbleibt.

**Herleitung.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nennt als auslösend, „wer etwas
ändert, von dem Inhalt oder Weg einer späteren Wirkung abhängen“, und verlangt, dass niemand durch eine Verarbeitung für
sich selbst ein Recht gewinnt. Den Eintritt einer späteren Einschränkung nimmt es nur für den Fall aus, dass sich nach
einer Änderung „nicht mehr feststellen“ lässt, was sich ohne sie ergeben hätte. Hier lässt es sich feststellen: O liegt
vor und ist ausführbar. [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) trägt den Rückgriff
also, sagt ihn aber nicht zu. [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
entscheidet den Fall nicht. Deshalb Frage 1.

## Entscheidung

Wir wählen **den Rückgriff auf O, wenn allein N scheitert und ein Entzug auf dem Spiel steht; er überschreibt nichts
Neueres und vergibt nichts**.

### 1. Voraussetzungen

Alle müssen erfüllt sein, sonst bleibt es beim gescheiterten Versuch:

- **Die Änderung ist die Ursache.** N und O unterscheiden sich, N scheitert, und O besteht dieselben Prüfungen. Einen
  weiteren Beleg braucht es nicht: O und N unterscheiden sich allein durch fremde Änderungen am auslösenden Objekt.
- **Es ist ein Fehler der Angaben,** kein Ausfall (Tabelle unten).
- **Ein Entzug steht aus.** Der fällige oder ein späterer Schritt auf dem Weg von O ist `END_ASSIGNMENT`,
  `DELETE_RELATION` oder `REPLACE_RELATION`.
- **O ist bestimmt.** Liest O eine offene Position, gilt weiter ADR-0164.

| Fall auf N | Rückgriff | Schritt scheitert weiter, wenn |
|---|---|---|
| Wert inzwischen vergeben | ja | auch der Wert von O vergeben ist, etwa weil ein anderes Objekt ihn nahm und die Angabe gleich blieb |
| Wert ungültig nach Schema | ja | auch der Wert von O ungültig ist, etwa nach einer Schemaänderung |
| Geschützt (`MutationGuard`) | ja | der Schutz das Attribut unabhängig vom Wert betrifft; dann weist er auch O ab |
| Verknüpfung unzulässig, Zielobjekt fehlt oder hat den falschen Typ | ja | auch das ursprüngliche Ziel fehlt oder nicht passt |
| Validierung verletzt | ja | auch O sie verletzt, etwa wegen eines verbundenen Objekts |
| **Ergänzt:** Angabe entfernt oder nicht auswertbar | ja, auch in einem Regelschritt | auch O nicht auswertbar ist |
| **Ergänzt:** Zuweisung oder Anfrage unzulässig, etwa Funktionstrennung | ja, der Schritt wird ausgelassen | auch O unzulässig ist |
| Eigener Vorteil | wie bisher nach SPEC-401 Nr. 4 d) | wie bisher |
| Policy, Pseudonymisierung oder Datenhaltung ausgefallen, Zeitgrenze, Konflikt | nein | wie bisher wiederholt |
| Urheber oder Herkunft unbekannt | nein | wie bisher `FAILED` |

Die beiden ergänzten Fälle gehören dazu: Eine Angabe zu löschen ist sonst der einfachste Weg, den Entzug abzuwenden.

### 2. Was der Rückgriff bewirkt

| Befehl von O | Wirkung |
|---|---|
| `END_ASSIGNMENT`, `DELETE_RELATION` | wirkt |
| `UPDATE_OBJECT` | wirkt; ein Attribut, das jemand nach dem Auslöser geändert hat, behält seinen neueren Wert |
| `REPLACE_RELATION` | wirkt, solange die bisherige Beziehung besteht; sonst ausgelassen |
| `CREATE_OBJECT` | wirkt; es entsteht ein neues Objekt, nichts wird überschrieben |
| `CREATE_RELATION`, `ASSIGN_ROLE`, `REQUEST_ASSIGNMENT` | ausgelassen |

Ausgelassen heißt: O wird geprüft, aber nicht ausgeführt, und der Prozess geht weiter. Ob jemand eine Beziehung oder
Rolle inzwischen bewusst entfernt hat, lässt sich nicht feststellen; der Rückgriff stellt sie deshalb nie her.

Führt O auf einen anderen Weg, wechselt der Schritt den Weg nach SPEC-401 Nr. 4 e). Wirkt O später allein wegen der
damit entstandenen Sperre des N-Zweigs, gilt die Tabelle dort ebenso.

### 3. Wer als auslösend zählt

Für die Prüfung auf eigene Vorteile und an jeder Wirkung zählen die Urheber von O **und** von N. Sonst könnte U N
absichtlich scheitern lassen, um ein für U günstiges O zu bekommen.

Der Vorrang des eigenen Vorteils in der Vorbereitung bleibt: Nützt N dem Urheber und scheitert zugleich an
Eindeutigkeit oder Validierung, gilt der bestehende Rückgriff nach SPEC-401 Nr. 4 d), nicht dieser.

### 4. Zählung, Wiederholung, gleichzeitige Änderungen

- **Sofort, ohne eigenen Versuch:** Der Rückgriff geschieht in derselben Transaktion, unter derselben Objektsperre. Er
  hängt nicht an `retryPolicy`.
- **Scheitert auch O,** zählt ein Versuch mit dem Fehler von N, und der nächste Durchlauf wählt neu. So gelingt N noch,
  wenn das Hindernis verschwindet. Fällt bei O die Policy oder Pseudonymisierung aus, zählt kein Versuch.
- **Erst beim Schreiben erkannt:** Belegt eine andere Transaktion den Wert zwischen Prüfung und Schreiben, zählt ein
  Versuch. Der nächste Durchlauf erkennt es in der Prüfung und greift dann zurück.
- **Die spätere Änderung geht nicht verloren.** Sie hat ihr eigenes Ereignis. Passt es zum Auslöser des Prozesses,
  beginnt damit eine eigene Instanz. Scheitert auch die, ist der Fehler dort sichtbar. Eine Folgeinstanz entsteht nicht.

### 5. Was sichtbar ist

- **Wer die Angabe geändert hat,** erfährt nichts Zusätzliches: Seine Änderung ist gespeichert und bleibt.
- **Das Audit** nennt am Schritt den Rückgriff, den Fehlercode von N, beide Objektversionen und ob etwas ausgelassen
  wurde oder ein neuerer Wert stehen blieb. Es nennt keine Werte und kein Attribut. Wer es lesen darf, erkennt am Code
  `UNIQUENESS_VIOLATED`, dass ein Wert vergeben war; das zeigt heute schon das Log.
- **Scheitern N und O,** gilt der bisherige Ausgang. Weist die Prüfung O wegen eines eigenen Vorteils ab, wird auch
  das auditiert ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)).

## Fragen an den Operator

### Frage 1 — Anforderung: Soll das Lastenheft es zusagen?

> Heute sagt das Lastenheft nicht, was geschieht, wenn eine spätere Änderung einen Prozess scheitern lässt. Soll dort
> stehen, dass ein Entzug dadurch nicht ausbleibt?

- **Ja (Empfehlung):** Die Zusage ist prüfbar und fällt bei einem späteren Umbau auf.
- **Nein:** Der Bau bleibt gleich und ist zulässig. Er ist dann eine technische Festlegung, die ohne Sie änderbar ist.

Satz für [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), nach „Der Entzug und dieses Ende sind
mit ihrem Grund auditiert.“:

> Scheitert eine Regel oder ein Befehl der Verarbeitung allein, weil nach dem Auslöser eine Angabe des auslösenden
> Objekts geändert oder entfernt wurde, hält das einen späteren Entzug nicht auf: Die Verarbeitung läuft dann mit den
> Angaben beim Auslöser weiter, soweit diese zulässig sind. Dabei überschreibt sie keinen seither geänderten Wert,
> vergibt keine Rolle und legt eine Beziehung allein an Stelle einer bestehenden an. Das ist mit seinem Grund auditiert.
> Nicht zugesagt ist es für eigene Activities der Anwendung und wenn das auslösende Objekt gelöscht ist. Weichen die
> Uhren der Instanzen ab, ist nahe dem Auslöser nicht zugesagt, dass ein seither geänderter Wert erkannt wird.

Akzeptanzkriterium:

> **Boundary (Scheitern durch spätere Änderung):** Gegeben: Ein Prozess, der eine Angabe eines Objekts in ein
> eindeutiges Attribut übernimmt und danach eine Rolle einer Person beendet. Wenn: sie die Angabe nach dem Auslöser auf
> einen schon vergebenen Wert ändert, in einem zweiten Lauf entfernt. Dann: endet die Rolle in beiden Läufen, ein
> seither von Hand geänderter Wert bleibt, und das Audit nennt den Grund.

### Frage 2 — Technik: Darf dabei ein älterer Wert geschrieben werden?

> Ein Prozess übernimmt eine Abteilung und beendet danach eine Rolle. Nach dem Auslöser wird die Abteilung auf einen
> ungültigen Wert geändert. Der Prozess trägt dann die ursprüngliche ein. Aus ihr kann eine **andere** Person ein Recht
> bekommen, so wie es bei sofortiger Verarbeitung auch gewesen wäre. Ist das in Ordnung?

- **Ja (Empfehlung):** Der Entzug tritt ein. Wer die Änderung vornahm oder den Prozess auslöste, gewinnt nichts. Ein von
  Hand geändertes Zielfeld bleibt unberührt.
- **Nein:** Der Prozess scheitert dann an einem solchen Feld wie heute. Jemand kann den Entzug weiter abwenden, wenn ein
  früherer Schritt ein Feld schreibt, aus dem Rechte folgen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Unverändert lassen | Kein Bau | Wer die Angabe ändern darf, wendet den eigenen Entzug ab |
| B — Erst zurückgreifen, wenn alle Versuche verbraucht sind | N bekommt mehr Gelegenheit | Der Entzug verzögert sich um alle Wiederholungen; die Folge hängt an `retryPolicy`; der letzte Versuch braucht eine Sonderbehandlung |
| C — Gescheiterten Schritt immer auslassen | Schreibt nie einen älteren Wert | Spätere Schritte lesen, was der Schritt schreiben sollte; der Entzug kann daran erneut ausbleiben |
| D — O ohne Einschränkung ausführen, wie beim eigenen Vorteil | Kleinster Bau | Überschreibt neuere Werte und stellt entfernte Rollen und Beziehungen wieder her |
| E — Direkt zum Entzug springen | Entzug sicher | Übergeht Warteschritte und Bedingungen der Definition; der Prozess tut, was niemand freigegeben hat |
| **F — O mit Schutz des Neueren (gewählt)** | Schließt die Lücke, ohne etwas zu vergeben | Ein Schritt kann teilweise wirken oder ausgelassen sein; das muss man im Audit lesen |

## Konsequenzen

- **Positiv:** Weder ein vergebener noch ein ungültiger, geschützter oder entfernter Wert hält einen Entzug auf, soweit
  O ausführbar ist.
- **Negativ:** Bei einem Rückgriff kann eine Rolle oder Beziehung fehlen, die der Prozess vergeben sollte. Bisher fehlte
  sie auch, dazu fehlte der Entzug.
- **Bestand:** Laufende Instanzen folgen der Regel ab dem nächsten Schritt. Ohne belegte Ereignisgrundlage gilt weiter
  SPEC-401 Nr. 4 g).
- **Speicher und Schema:** Keine neue Tabelle oder Spalte. `branchReturns` liegt schon als JSON-Liste in der
  Prozessinstanz und bekommt je Eintrag ein optionales Feld. Das Audit bekommt einen Wert für `basisReason` und zwei
  optionale Felder; sie stehen nur bei Werten in den kanonischen Bytes, bestehende Prüfsummen bleiben gleich. Eine
  ältere Programmversion kennt die neuen Angaben nicht.
- **Aufwand:** mittel. `blf-api` (Audit, Kennzeichen der Vorbereitung), `blf-process` (Wahl, Regelschritt, Weg von O),
  `blf-engine` (Attribute mit neuerem Stand auslassen, bisherige Beziehung prüfen), `open-iam-access` (Vorbereitung ohne
  Anwenden), Speicherung und Audit-Kette, Tests. Am größten ist der Teil mit den neueren Werten an anderen Objekten.
- **Voraussetzung:** Eindeutigkeit und Validierung werden im Prozessbefehl schon vor dem Schreiben geprüft. Bis dahin
  greifen diese beiden Fälle nicht.

**Hingenommen:**

| Was offen bleibt | Warum | Neu zu prüfen, wenn |
|---|---|---|
| Eine Änderung an einem **verbundenen** Objekt lässt N und O gleich scheitern | Für verbundene Objekte gibt es keinen Stand beim Auslöser; ein eigener Nachweis wäre ein weiterer Speicher | Relationen eine lesbare Historie erhalten |
| Ein Entzug allein in einer Activity zählt nicht als ausstehend | Der Kern kennt ihren Inhalt nicht | eine Activity ihre Befehlsarten deklariert |
| Wer die Angabe laufend ändert, kann bei einem Prozess mit Verzweigung den Wechsel zwischen den Wegen wiederholen | Jede Runde braucht eine neue Änderung, und jede steht im Audit; besteht schon beim eigenen Vorteil | der erste Trigger unten eintritt |
| Bei abweichenden Uhren gilt eine Änderung an einem anderen Objekt nahe am Auslöser falsch als älter oder neuer | Am auslösenden Objekt entscheidet die Version genau; sonst bleibt ein älterer Wert stehen oder wird ein neuerer überschrieben; ein Recht für die auslösenden Personen entsteht auch dann nicht | ein Ereignis den Stand des Rechtezählers trägt |
| Beim bestehenden Rückgriff wegen eines eigenen Vorteils gilt der Schutz neuerer Werte nicht | Unverändert nach ADR-0098; nicht Gegenstand dieser Frage | jemand den Fall meldet |

## Fitness Function

U ist die Person, deren Rolle der Prozess am Ende beendet. „Weiter“ heißt: Der Schritt ist erledigt, kein Versuch
gezählt, die Rolle endet genau einmal.

| Fall | Aufbau | Erwartung | Rote Mutation | Target |
|---|---|---|---|---|
| R1 | U ändert die Angabe auf einen vergebenen Wert; je gewöhnliches, stabiles und rückführbares Attribut | weiter mit dem Wert von O, `REJECTED_FALLBACK`, von N bleibt nichts, auch nicht im Tresor | kein Rückgriff | `make test`, `make e2e-embedded` |
| R2 | wie R1, je ungültig nach Schema, vom Wächter allein bei diesem Wert abgewiesen, Validierung verletzt | weiter | allein Eindeutigkeit löst den Rückgriff aus | `make test` |
| R3 | U nennt als Ziel ein fehlendes Objekt und eines falschen Typs; `REPLACE_RELATION` | weiter, Beziehung zum ursprünglichen Ziel; besteht die bisherige nicht mehr, ausgelassen | die Beziehung entsteht auch ohne bisherige | `make test` |
| R4 | U entfernt die Angabe; einmal liest sie der Befehl, einmal ein Regelschritt davor | weiter | nur Abweisungen der Vorbereitung lösen aus; Regelschritt ausgenommen | `make test`, `make e2e-embedded` |
| R5 | Angabe unverändert, ein anderes Objekt nahm den Wert; außerdem O und N verschieden, beide unzulässig | gescheiterter Versuch mit dem Fehler von N, danach `FAILED` | O gilt ohne Prüfung; Fehler von O gemeldet | `make test` |
| R6 | R1 ohne entziehenden Schritt auf dem Weg von O | gescheiterter Versuch | Bedingung „Entzug steht aus“ fehlt | `make test` |
| R7 | wie R1 mit zwei Attributen; eines hat ein Dritter nach dem Auslöser von Hand geändert, am auslösenden und an einem anderen Objekt; Gegenprobe: vor dem Auslöser geändert | der neuere Wert bleibt, das andere wird geschrieben, `KEPT_NEWER`; Gegenprobe: beide geschrieben | O überschreibt alles; jede Änderung gilt als neuer | `make test`, `make e2e-embedded` |
| R8 | `ASSIGN_ROLE`, `REQUEST_ASSIGNMENT`, `CREATE_RELATION` scheitern auf N, O ist zulässig | nichts vergeben, `OMITTED`, weiter | O wird ausgeführt | `make test` |
| R9 | O nützt U, U lässt N scheitern | keine Wirkung, Abweisung von O auditiert, Versuch mit dem Fehler von N | nur Urheber von O zählen; Abweisung von O fehlt im Audit; O beendet die Instanz sofort | `make test` |
| R10 | N scheitert mit `POLICY_UNAVAILABLE`, `PSEUDONYMIZATION_UNAVAILABLE`, `CAUSES_MISSING`; O zulässig | bisheriger Ausgang, kein Rückgriff | jeder Fehler löst aus | `make test` |
| R11 | O führt auf den anderen Zweig, dort `ASSIGN_ROLE` und dann der Entzug | Wegwechsel, nichts vergeben, Rolle endet; auch nach Neustart zwischen den Schritten | das Kennzeichen am Rückwechsel fehlt oder geht verloren | `make test`, `make integration-test` |
| R12 | Zweite Transaktion belegt den Wert zwischen Prüfung und Schreiben von N | ein gezählter Versuch ohne Teilzustand, im nächsten Durchlauf weiter | Rückgriff in der abgebrochenen Transaktion | `make integration-test` |
| R13 | Die spätere Änderung hat ein eigenes passendes Ereignis | eigene Instanz, keine Folgeinstanz | Rückgriff legt eine Folgeinstanz an | `make test` |
| R14 | Audit-Kette mit Ereignissen vor und nach der Erweiterung | alte Prüfsummen gleich; kein Wert und kein Attribut in den neuen | neue Felder stehen immer in den Bytes | `make contract-test` |

## Entwurf der Spezifikation

Maßgeblich wird der Text erst mit der Annahme. Bis dahin ändert sich die Spezifikation nicht.

**SPEC-401 Nr. 4 d),** „Andere Fehler und die endgültige Abweisung von O folgen Nr. 3 e).“ wird:

> Andere Fehler folgen j) und, wenn dessen Voraussetzungen fehlen, Nr. 3 e); die endgültige Abweisung von O nach einer
> Abweisung von N mit `OWN_ADVANTAGE_REJECTED` folgt Nr. 3 e).

**SPEC-401 Nr. 4, neuer Buchstabe j):**

> **Weiterlaufen nach einem Scheitern von N:** Scheitert N und nicht O, verwendet der Schritt unter den
> Voraussetzungen nach (1) O.
> - (1) **Voraussetzungen:** N ist nach c) gewählt und seine Vorbereitung weist mit `CommandRejected` ab, oder die
>   Auswertung von N scheitert mit `EVALUATION_ERROR` oder `EVALUATION_BUDGET_EXCEEDED`, die von O nicht. Ausgenommen
>   sind `OWN_ADVANTAGE_REJECTED` (d)), `CAUSES_MISSING`, fehlende Herkunft (g)) und jeder Fehler, der nach Nr. 3 e) (3)
>   keinen Versuch zählt. O liest keine offene Position (a) (5)). Der fällige oder ein von ihm auf dem Weg von O
>   erreichbarer Schritt ist ein `APPLY_COMMAND` mit `END_ASSIGNMENT`, `DELETE_RELATION` oder `REPLACE_RELATION`; ein
>   `BRANCH` nach einem noch nicht ausgeführten `EVALUATE_RULE` nimmt dafür beide Ziele, und ein Schritt hinter einem
>   Warteschritt, `EMIT_EVENT` oder `INVOKE_ACTIVITY` zählt. O besteht die Vorbereitung mit den Feldern nach (2); bei
>   einem Wegwechsel entfällt sie.
> - (2) **Wirkung:** `END_ASSIGNMENT`, `DELETE_RELATION` und `CREATE_OBJECT` wirken. `UPDATE_OBJECT` wirkt ohne die
>   Attribute, deren Wert neuer ist: am auslösenden Objekt die, die eine Fremdversion nach der Ereignisversion nennt, an
>   einem anderen die einer Fremdversion, deren `objectEvent.occurredAt` nicht vor `triggerOccurredAt` liegt. Fehlt der
>   Beleg, gilt der gespeicherte Wert als neuer. Bleibt kein Attribut, endet der Befehl mit `NO_EFFECT`. Der Eintrag
>   nach a) (1) nennt auch für diese Attribute, was O ergab. `REPLACE_RELATION` wirkt, wenn die Relation zu
>   `previousTargetId` besteht. Sonst und bei `CREATE_RELATION`, `ASSIGN_ROLE` und `REQUEST_ASSIGNMENT` wird der Befehl
>   nach bestandener Vorbereitung nicht angewandt; der Schritt endet mit `NO_EFFECT`.
> - (3) **Urheber:** In der Vorbereitung, an der Wirkung und im Eintrag nach a) (1) gelten die von O und die von N.
>   Scheiterte die Auswertung von N, sind die von N die des Ereignisses und jeder Fremdänderung nach der
>   Ereignisversion an einer Position, die der Schritt oder der Weg zu ihm nennt.
> - (4) **Regelschritt:** Unter `ObjectChanged.v2` gilt dieser Buchstabe auch für einen `EVALUATE_RULE`, dessen
>   Auswertung auf N so scheitert. Er hält das Regelresultat von O mit der `decisionId` seiner Auswertung und den
>   Urhebern nach (3) fest. Der folgende `APPLY_COMMAND` wählt neu.
> - (5) **Wegwechsel:** Führt O auf einen anderen Weg, gilt e), und der Rückwechsel trägt `afterRejection`. Wirkt O an
>   einem späteren Schritt allein wegen dieser Sperre, gelten (2) und (3).
> - (6) **Zählung:** Der Rückgriff ist kein gescheiterter Versuch. Scheitert auch O, gilt der Fehler von N nach Nr. 3
>   e); scheitert O mit einem Fehler, der keinen Versuch zählt, gilt dieser. Eine Abweisung von O mit
>   `OWN_ADVANTAGE_REJECTED` erfasst zusätzlich ihr Ereignis und beendet die Instanz nicht. Meldet erst `apply` den
>   Fehler, gilt Nr. 3 e). Eine Folgeinstanz entsteht aus diesem Buchstaben nicht.

**SPEC-401 Nr. 4 e),** am Ende:

> Ein Rückwechsel nach j) hält das am Eintrag des Branch fest.

**SPEC-123,** `processSelection` (abschließende Liste von `basisReason` und Felder):

> `basisReason` um `REJECTED_FALLBACK`; `rejectedCode?`, `sparing[]?: OMITTED | KEPT_NEWER`.
>
> `REJECTED_FALLBACK` mit `candidate = O` nennt die Wahl von O nach SPEC-401 Nr. 4 j), auch an einem `EVALUATE_RULE`.
> `rejectedCode` steht genau dabei und nennt den Fehlercode von N. `sparing` steht, wenn der Befehl nicht angewandt
> wurde (`OMITTED`) oder ein neuerer Wert stehen blieb (`KEPT_NEWER`), auch bei `RETURN_LIMIT` nach Nr. 4 j) (5). Ein
> Ereignis `REJECTED` von N entsteht beim Rückgriff nicht.

**SPEC-124,** `branchReturns[]`:

> `branchReturns[] { branchId, fromTarget, throughObjectVersion, afterRejection? }`; `afterRejection` steht mit `true`,
> wenn der Rückwechsel nach SPEC-401 Nr. 4 j) entstand, und fehlt sonst.

**SPEC-386 Nr. 9 b),** am Ende:

> Unter der Standwahl gilt das erst, wenn auch die Ereignisgrundlage nicht wirkt (SPEC-401 Nr. 4 d)).

**SPEC-462 Nr. 3 und Nr. 4,** je am Ende des Satzes zur Standwahl:

> Scheitert allein die Auswertung am gesperrten Stand, gilt SPEC-401 Nr. 4 j).

SPEC-440 Nr. 5 bleibt: Er ordnet die Prüfungen am Port; welcher Kandidat danach wirkt, legt SPEC-401 fest. Einen neuen
Fehlercode oder eine neue Aktion gibt es nicht. Die Fälle R1 bis R14 kommen mit der Annahme als Gegenfälle in SPEC-401.

## Re-Evaluierungs-Trigger

- Zu einer Instanz stehen im Audit mehr als drei `PROCESS_STEP_SELECTION` mit `REJECTED_FALLBACK` am selben Schritt.
- Nach einem `REJECTED_FALLBACK` mit `OMITTED` vergibt jemand die ausgelassene Rolle oder Beziehung von Hand; beides
  steht im Audit.
- Relationen erhalten eine lesbare Historie; dann lässt sich feststellen, ob eine Beziehung bewusst entfernt wurde.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | Auftrag des Operators zum Ausarbeiten, siehe Kontext |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0208`.
