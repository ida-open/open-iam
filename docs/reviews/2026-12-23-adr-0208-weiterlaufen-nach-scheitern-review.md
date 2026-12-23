# Review-Report: ADR-0208, Weiterlaufen nach einem Scheitern am geänderten Stand — 2026-12-23

**Review-Art:** Design — vorgeschlagene Entscheidung mit Entwurf für Lastenheft und Spezifikation, vor der Vorlage.

**Gegenstand:** [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) (`Proposed`) in
`f1fb713a3` auf dem Zweig `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- SPEC-123, SPEC-124, SPEC-386 Nr. 9 b), SPEC-401 Nr. 3 und Nr. 4, SPEC-440 Nr. 5, SPEC-462 Nr. 3 und Nr. 4, SPEC-683
- slice-616, slice-617, slice-650, slice-696 (je Ziel und Abgrenzung)
- Code: `ProcessCommandStep`, `Wegwechsel`, `ObjectProcessObjectCommands`, `ObjectProcessRelationCommands`,
  `AssignmentGate`, `ObjectVersionProvenanceStore`

**Vorgehen:** Text und Code sind gelesen, die Angriffswege daran hergeleitet. Tests sind nicht gefahren.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Der Entzug lässt sich weiter abwenden, wenn ein Schritt auf O der störenden Person nützt. Nr. 3 zählt die Urheber von O und N, und O muss die Vorbereitung auch dann bestehen, wenn der Befehl danach ausgelassen wird. Beispiel: Die Personalstelle versetzt U; der Prozess weist U die neue Rolle zu und beendet dann die alte. U lässt N scheitern. O nennt U als Empfänger, U zählt als Urheber, die Vorbereitung weist mit `OWN_ADVANTAGE_REJECTED` ab, die Instanz endet in `FAILED`, U behält die alte Rolle. R9 schreibt das fest; unter „Hingenommen“ fehlt es. Ebenso, wenn U zusätzlich den alten Wert durch ein anderes Objekt belegt | Zweck und Nr. 1 bis Nr. 3 der Entscheidung; `AssignmentGate` (`triggeredBy`) | Entwurf j) (1), (2), (6); R5, R9 | ja, Fall wie R9 mit folgendem Entzug | Schutz greift im Hauptfall nicht |
| F-2 | HIGH, blockiert | Frage 2 stellt eine Wahl, die es so nicht gibt. „Nein“ heißt dort, der Prozess scheitere wie heute. Es gibt einen dritten Weg: das Feld auslassen und weiterlaufen. Das Contra zu Alternative C trägt für das auslösende Objekt nur zum Teil, weil der Eintrag nach SPEC-401 Nr. 4 a) (1) das Ergebnis von O festhält. Außerdem fehlt, dass der ältere Wert auch dann geschrieben wird, wenn jemand die Angabe bewusst entfernt oder geändert hat, und dass auch ein angelegtes Objekt oder eine ersetzte Beziehung Dritten Rechte geben kann | Frage 2, Alternative C | Fragen an den Operator | nein, Review | Entscheidungsgrundlage |
| F-3 | MEDIUM | SPEC-401 Nr. 4 j) gibt es schon: den Nachweis der historischen Schutzwirkung. Zwei angenommene Entscheidungen und SPEC-005 verweisen darauf. Der neue Buchstabe muss k) heißen | SPEC-401 Nr. 4 | `Schärft`, Entwurf durchgehend | ja, Suche | Kennung doppelt |
| F-4 | MEDIUM | Eine Einschränkung allein durch `UPDATE_OBJECT`, etwa ein Feld, aus dem Rechte folgen, zählt nicht als ausstehender Entzug. Die Grenze fehlt unter „Hingenommen“ und in Frage 1 | Nr. 1 der Entscheidung | Hingenommen; Lastenheft-Satz | nein, Review | Grenze nicht genannt |
| F-5 | MEDIUM | An anderen Objekten vergleicht der Entwurf Zeitpunkte ohne Abstand. SPEC-401 Nr. 4 a) (5) benutzt für dieselbe Frage `DERIVATION_CLOCK_MARGIN`. Mit dem Abstand überschreibt der Rückgriff bei Uhren innerhalb davon nichts Neueres. Entfällt, wenn Frage 2 mit „auslassen“ beantwortet wird | SPEC-683 | Entwurf j) (2) | ja, R7 mit Zeit nahe am Auslöser | Vergleich uneinheitlich |
| F-6 | LOW | Die Tabelle nimmt den Konflikt aus, der Entwurf nicht: `OBJECT_VERSION_CONFLICT` ist eine Abweisung und zählt einen Versuch, löste also den Rückgriff aus | Nr. 1, Tabelle | Entwurf j) (1) | ja | Tabelle und Entwurf |
| F-7 | LOW | „Activities“ kommt im Lastenheft nicht vor und ist ein Begriff der Technik | Lastenheft-Satz | Frage 1 | ja, Suche | Technik im Lastenheft |

F-3 bis F-7 blockieren nicht, sollten aber in derselben Überarbeitung behoben werden.

## Wortlaut

Die Texte gehen von der Empfehlung „auslassen“ zu Frage 2 aus. Wo die andere Antwort etwas ändert, steht es dabei.

### F-1 und F-6

**Buchstabe k) (1),** der letzte Satz „O besteht die Vorbereitung …“ wird:

> Ein entziehender Befehl von O besteht die Vorbereitung; bei einem Wegwechsel entfällt sie. Ausgenommen ist auch
> `OBJECT_VERSION_CONFLICT`.

**Buchstabe k) (2):**

> **Wirkung:** `END_ASSIGNMENT` und `DELETE_RELATION` wirken. `REPLACE_RELATION` wirkt, wenn die Relation zu
> `previousTargetId` besteht; besteht sie nicht, wird der Befehl ausgelassen. Weist seine Vorbereitung ihn ab, wird er
> ausgelassen, wenn danach auf dem Weg von O noch ein Schritt nach (1) erreichbar ist, sonst gilt (6). `UPDATE_OBJECT`,
> `CREATE_OBJECT`, `CREATE_RELATION`, `ASSIGN_ROLE` und `REQUEST_ASSIGNMENT` werden ohne Vorbereitung ausgelassen, wenn
> danach ein Schritt nach (1) erreichbar ist. Ausgelassen heißt: Der Befehl wird nicht angewandt, und der Schritt endet
> mit `NO_EFFECT`. Bei `UPDATE_OBJECT` nennt der Eintrag nach a) (1), was O ergab.

Lautet die Antwort auf Frage 2 „eintragen“, bleiben `UPDATE_OBJECT` und `CREATE_OBJECT` bei der Fassung des Entwurfs
mit dem Zusatz:

> Weist die Vorbereitung `UPDATE_OBJECT` oder `CREATE_OBJECT` ab, auch mit `OWN_ADVANTAGE_REJECTED`, wird der Befehl
> ausgelassen. Das gilt nicht für einen Fehler, der keinen Versuch zählt.

**Buchstabe k) (6),** der Satz zu `OWN_ADVANTAGE_REJECTED` wird:

> Eine Abweisung von O mit `OWN_ADVANTAGE_REJECTED` erfasst zusätzlich ihr Ereignis und beendet die Instanz nicht, auch
> wenn der Befehl danach ausgelassen wird.

**SPEC-386 Nr. 9 b),** am Ende:

> Unter der Standwahl gilt das erst, wenn auch die Ereignisgrundlage nicht wirkt (SPEC-401 Nr. 4 d)). Lässt der Schritt
> den Befehl nach SPEC-401 Nr. 4 k) aus, läuft die Instanz weiter.

**Nr. 2 der Entscheidung,** der Absatz „Ausgelassen heißt …“ wird:

> Ausgelassen heißt: Der Befehl wird weder geprüft noch ausgeführt, und der Prozess geht weiter. Er bewirkt nichts;
> deshalb hält auch ein eigener Vorteil oder ein unzulässiger ursprünglicher Wert den Entzug nicht auf.

**Fälle:**

> R5: Angabe unverändert, ein anderes Objekt nahm den Wert: gescheiterter Versuch, danach `FAILED`. Sind O und N
> verschieden und beide unzulässig, wird ein nicht entziehender Schritt ausgelassen, und die Rolle endet.
>
> R9: Der Schritt weist U auf O eine Rolle zu, danach endet eine andere Rolle von U; U lässt N scheitern. Erwartung:
> nichts vergeben, `OMITTED`, die alte Rolle endet. Zweiter Fall: `REPLACE_RELATION` nützt U auf O und ist der letzte
> Entzug. Erwartung: keine Wirkung, Abweisung auditiert, Versuch mit dem Fehler von N. Rote Mutation: Die Vorbereitung
> eines ausgelassenen Befehls entscheidet; nur die Urheber von O zählen.

**Hingenommen,** neue Zeile:

> Eine Beziehung, deren Ersatz auf O unzulässig ist oder der störenden Person nützt, bleibt bestehen; ein späterer
> Entzug tritt trotzdem ein · Ohne zulässiges neues Ziel gibt es keinen Ersatz · der Fall gemeldet wird

### F-2

**Frage 2 — Technik: Was geschieht mit einem Feld, das der gescheiterte Schritt schreiben sollte?**

> Ein Prozess übernimmt eine Abteilung in ein anderes Feld und beendet danach eine Rolle. Nach dem Auslöser wird die
> Abteilung geändert oder entfernt, und der Schritt scheitert. Die Rolle endet in beiden Fällen. Was soll mit dem Feld
> geschehen?
>
> - **Auslassen (Empfehlung):** Das Feld bleibt, wie es ist, und es entsteht kein neues Objekt. Niemand bekommt aus
>   einer überholten Angabe ein Recht. Nachteil: Das Feld muss jemand von Hand nachtragen, und hängt der spätere Entzug
>   gerade von diesem Feld ab, kann er ausbleiben.
> - **Ursprünglichen Wert eintragen:** Auch ein Entzug, der von dem Feld abhängt, tritt ein. Nachteil: Eine andere
>   Person kann aus dem älteren Wert ein Recht bekommen, auch wenn jemand die Abteilung inzwischen bewusst geändert oder
>   entfernt hat. Es bleibt, bis jemand das Feld berichtigt.
>
> In beiden Fällen gilt: Ersetzt der Schritt eine bestehende Beziehung, entsteht die zum ursprünglichen Ziel. Auch aus
> ihr kann eine andere Person ein Recht bekommen. Wer den Schritt scheitern ließ oder den Prozess auslöste, gewinnt nie.

**Alternative C** wird:

> C — Gescheiterten Schritt auslassen, wenn er nicht selbst entzieht · Schreibt nie einen älteren Wert, braucht keinen
> Vergleich mit neueren Werten · Hängt der spätere Entzug von dem ausgelassenen Wert ab, kann er ausbleiben

**Hingenommen,** neue Zeile bei „auslassen“:

> Ein Entzug, dessen Bedingung oder Ziel aus einem ausgelassenen Feld folgt, kann ausbleiben · Spätere Schritte lesen
> das Feld, wie es gespeichert ist · ein solcher Prozess gemeldet wird

### F-3

Buchstabe j) heißt überall k): in `Schärft`, in der Überschrift des neuen Buchstabens, in SPEC-401 Nr. 4 d) und e) und
in den Texten zu SPEC-123, SPEC-124 und SPEC-462.

### F-4

**Hingenommen,** neue Zeile:

> Eine Einschränkung allein durch ein geschriebenes Feld zählt nicht als ausstehender Entzug; der Prozess scheitert dann
> wie heute · Ob ein Wert einschränkt, hängt vom aktiven Modell ab · ein solcher Prozess gemeldet wird

### F-5, allein bei „eintragen“

> an einem anderen die einer Fremdversion, deren `objectEvent.occurredAt` nicht um mehr als `DERIVATION_CLOCK_MARGIN`
> (SPEC-683) vor `triggerOccurredAt` liegt. Fremd ist sie nicht, wenn ein Eintrag von `ownWrites` sie nennt.

Die Zeile zu den Uhren unter „Hingenommen“ lautet dann:

> Ein Wert an einem anderen Objekt, der bis zu einer Stunde vor dem Auslöser geändert wurde, bleibt stehen · Nur so wird
> bei abweichenden Uhren nichts Neueres überschrieben · ein Ereignis den Stand des Rechtezählers trägt

### F-4 und F-7: Lastenheft-Satz und Kriterium

> Scheitert eine Regel oder ein Befehl der Verarbeitung allein, weil nach dem Auslöser eine Angabe des auslösenden
> Objekts geändert oder entfernt wurde, hält das einen späteren Entzug einer Rolle oder Beziehung nicht auf: Die
> Verarbeitung läuft dann mit den Angaben beim Auslöser weiter und lässt aus, was nicht entzieht. Eine Beziehung legt
> sie dabei allein an Stelle einer bestehenden an. Das ist mit seinem Grund auditiert. Nicht zugesagt ist es, wenn der
> Entzug von etwas Ausgelassenem abhängt, wenn ihn eigener Programmcode der Anwendung ausführt, wenn er selbst auch mit
> den Angaben beim Auslöser unzulässig ist und wenn das auslösende Objekt gelöscht ist.

Bei „eintragen“ heißt es statt „und lässt aus, was nicht entzieht“:

> , überschreibt keinen seither geänderten Wert, vergibt keine Rolle und lässt aus, was auch mit ihnen unzulässig ist

> **Boundary (Scheitern durch spätere Änderung):** Gegeben: Ein Prozess, der eine Angabe eines Objekts in ein
> eindeutiges Attribut übernimmt und danach eine Rolle einer Person beendet, und ein zweiter, der ihr vor dem Beenden
> eine andere Rolle nach dieser Angabe zuweist. Wenn: sie die Angabe nach dem Auslöser so ändert, dass der erste Schritt
> scheitert, in einem weiteren Lauf entfernt. Dann: endet die Rolle in jedem Lauf, die andere erhält sie nicht, ein
> seither von Hand geänderter Wert bleibt, und das Audit nennt den Grund.

## Antworten

1. **Rechte:** Einen Gewinn für die auslösende oder störende Person habe ich nicht gefunden: Die Urheber von O und N
   zählen gemeinsam. Eine dritte Person kann gewinnen, auch gegen eine bewusste spätere Änderung (F-2). Abwenden lässt
   sich der Entzug noch (F-1). Wiederholte Änderungen helfen ohne Verzweigung nicht, weil der Schritt sofort erledigt
   ist; mit Verzweigung braucht jede Runde eine neue Änderung, das ist genannt.
2. **Neuere Werte, am Code:**
   - Andere Objekte: ja. `ObjectVersionProvenanceStore.read` liest jeden Typ und jedes Objekt und liefert je Version
     Zeitpunkt, geänderte Attribute und Prozessherkunft. Bei Altversionen fehlen Angaben; der Entwurf behandelt das
     richtig als neuer. `ProcessCommandContext` trägt den Zeitpunkt des Auslösers nicht; bei „eintragen“ muss er
     hinzukommen.
   - `ASSIGN_ROLE`: ja. `prepare` nimmt Sperren und prüft, `apply` schreibt; ohne `apply` bleibt nichts zurück.
   - `REQUEST_ASSIGNMENT`: noch nicht prüfbar. Es gibt keinen Handler, slice-616 baut ihn. Mit dem Wortlaut zu F-1
     braucht der Rückgriff bei beiden keine Vorbereitung.
3. **Bestand:** Die teilweise Ablösung von
   [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 3 und Nr. 5 ist richtig benannt;
   deren Nr. 9 bleibt, weil keine neuen Rückkehrziele entstehen. Mit
   [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und slice-617
   passt der Eintrag „was O ergab“ auch bei ausgelassenem Feld. Die Vorrangregel für Eindeutigkeit und Validierung
   bleibt; Schema und Wächter prüft der Code schon heute vor dem eigenen Vorteil, dort gilt der neue Rückgriff mit
   beiden Urhebermengen. SPEC-440 Nr. 5 bleibt unberührt. SPEC-386 Nr. 9 b) braucht den Zusatz aus F-1.
4. **Einfachheit:** Die sieben Fälle sind eine Regel mit Beispielen; der Entwurf fasst sie schon in einem Satz. Das
   Auslassen ist nötig. Entbehrlich ist der Schutz neuerer Werte samt `KEPT_NEWER`, Uhrenvergleich und dem größten
   Teil des Aufwands, wenn der Schritt nur entzieht und sonst auslässt. Der Preis steht in Frage 2.
5. **Lastenheft:** Der Satz ist eine Anforderung und prüfbar. „Activities“ ist Technik (F-7); die Uhren nennt das
   Lastenheft an anderer Stelle ebenso, sie entfallen bei „auslassen“. Das Kriterium braucht den Fall aus F-1.
6. **Fragen:** Frage 1 ist richtig gestellt. Frage 2 ist zu ersetzen. Kennen muss der Operator zusätzlich die Grenzen
   aus F-1, F-2 und F-4.

## Negativbefunde

- Der Rückgriff in derselben Transaktion ist mit dem Code vereinbar; `ProcessCommandStep` bereitet O nach einem eigenen
  Vorteil schon heute so vor.
- Ausfall, Zeitgrenze und fehlende Herkunft lösen keinen Rückgriff aus; `EVALUATION_BUDGET_EXCEEDED` ist eine
  deterministische Grenze und gehört zu den Fehlern der Angaben.
- Die offene Position bleibt bei der bestehenden Regel; ein Widerspruch entsteht nicht.
- Alternativen, Trigger und Fälle mit roter Mutation sind vorhanden. Der Entwurf für die Spezifikation nennt keine
  Entscheidung und keinen Slice.
- Nach der Annahme ist in slice-696 der Ausschluss „offene Frage an den Operator“ nachzuziehen.

## Verdikt

**Nicht vorlagereif.** F-1 und F-2 sind vorher zu beheben; der Wortlaut liegt bei. Die Richtung trägt.

---

## Nachschau zu `2014c60db` und `3f1172037` — 2026-12-23

Gelesen ist das Delta der ADR, dazu SPEC-124, SPEC-401 Nr. 4 a) und h), SPEC-402 Nr. 7,
[ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md), die Pläne slice-617, slice-650 und slice-696 und der
betroffene Code. Tests sind nicht gefahren.

### Stand der Befunde

| ID | Stand |
|---|---|
| F-1 | erledigt. Die Prüfung eines auszulassenden Befehls entscheidet nicht mehr, auch wenn O schon gewählt war; Nr. 3 und R9 belegen die Versetzung |
| F-2 | erledigt. „Auslassen“ ist die Entscheidung, die Alternativen sind richtig gegenübergestellt |
| F-3, F-4, F-6, F-7 | erledigt |
| F-5 | entfallen, es gibt keinen Vergleich mit neueren Werten mehr |

Die Abweichungen vom vorgeschlagenen Wortlaut sind begründet: Buchstabe k) (1) deckt zusätzlich das schon gewählte O ab,
ohne das die häufigste Zeile der Versetzung offen bliebe. Das Lastenheft nennt zusätzlich das erneute Setzen und den
anderen Auslöser; beides ist richtig.

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Der Operator erfährt nicht, dass der Entzug auch **ohne** spätere Änderung ohne Ersatz eintritt, wenn die neue Rolle als eigener Vorteil abgewiesen wird. Sein Auftrag nennt allein die spätere Änderung. Heute behält die Person dann die alte Rolle. Der Satz unter Frage 2 nennt die Folge, nicht diesen Anlass | Nr. 1, dritter Fall | Fragen an den Operator | nein, Review | Entscheidungsgrundlage |
| N-2 | MEDIUM | Zwei Regeln widersprechen sich, wenn ein ausgelassenes Feld auf O offen ist, etwa weil ein darüber gelesenes Objekt gelöscht wurde: k) (5) sagt, N wirke nicht; a) (5) lässt N unter seinen Bedingungen wirken. Dann könnte eine Zuweisung an eine dritte Person nach dem alten Feldwert entstehen | SPEC-401 Nr. 4 a) (5) | Entwurf k) (5) | ja, R15 (b) mit gelöschtem Objekt | Regeln überlappen |
| N-3 | LOW | Zwei Folgestellen fehlen: SPEC-462 Nr. 3 und Nr. 4 verweisen nur für die gescheiterte Auswertung auf k), nicht für ein ausgelassenes Feld; der Zustandsautomat der Prozessinstanz in der Sicht führt jeden Befehl zu Gunsten nach `FAILED` | Entwurf k) (4), (5) | Entwurf zu SPEC-462; `spec/architecture.md` | nein, Review | Folgestelle |

Keiner blockiert. N-1 gehört trotzdem vor die Vorlage, weil er die Frage selbst betrifft; der Text ist fertig.

### Wortlaut

**N-1,** neue Frage nach Frage 1:

> **Frage 2: Soll die alte Rolle auch enden, wenn der Prozess die neue nicht vergeben darf?**
>
> Eine Person wird versetzt. Der Prozess soll ihr die neue Rolle geben und danach die alte beenden. Hat sie eine
> Angabe, nach der sich die neue Rolle richtet, irgendwann selbst gesetzt, darf der Prozess ihr die neue Rolle nicht
> geben. Heute bricht er dann ab, und sie behält die alte.
>
> - **Ja (Empfehlung):** Die alte Rolle endet. Niemand hält sie fest, indem er die eigene Angabe noch einmal speichert.
>   Nachteil: Auch wer nichts abwenden wollte, steht ohne beide Rollen da, bis jemand die neue von Hand vergibt. Der
>   Prozess gilt als beendet; der Hinweis steht nur im Audit.
> - **Nein:** Der Prozess bricht ab wie heute. Wer die Angabe selbst setzen darf, kann den Entzug so weiter abwenden.

Lautet die Antwort „Nein“, entfallen der dritte Fall in Nr. 1 und in k) (1), und die zweite Zeile in Nr. 3 kommt unter
„Hingenommen“.

**N-2,** am Ende von k) (5):

> Liest O dabei eine offene Position, gilt a) (5) ohne dessen ersten Punkt.

**N-3,** SPEC-462 Nr. 3 und Nr. 4:

> Scheitert allein die Auswertung am gesperrten Stand oder liest sie ein ausgelassenes Feld, gilt SPEC-401 Nr. 4 k).

Sicht, Übergang `RUNNING --> FAILED`:

> Policy erschöpft, Timeout oder Befehl zu Gunsten eines Urhebers ohne späteren Entzug

### Antworten

1. **Lesart des Architects: richtig.** Nach SPEC-402 Nr. 7 b) vereinigt auch ein gleicher Wert die Urheber der
   Position, und nach d) zählt der neueste Stand für beide Kandidaten. `EngineObjectWriter` tut das über
   `unitePositions`. U kann den Entzug heute also durch erneutes Speichern abwenden, wenn der Prozess U davor eine Rolle
   zuweist. Zeitpunkte trägt die Menge nicht; der Fall ohne spätere Änderung lässt sich nicht abtrennen.
2. **Neue Wege zu einem Recht:** Aus der ersten und zweiten Ergänzung keine, denn ausgelassene Befehle bewirken nichts,
   und jeder Entzug wird weiter darauf geprüft, ob er ein Verbot aufhebt. Die dritte schließt einen Weg, weil aus dem
   alten Feldwert keine Rolle entsteht; offen bleibt der Randfall N-2. `REPLACE_RELATION` kann einer dritten Person ein
   Recht geben; das ist genannt.
3. **[ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md):** Die Ablösung betrifft allein die Konsequenz zur
   unterbliebenen Einschränkung und ist richtig benannt.
4. **slice-650:** passt. P20 bis P20 b belegen den bestehenden Rückgriff, der vorgeht; nichts ist jetzt anders zu bauen.
5. **[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und slice-617:**
   passt. `omitted` ist ein optionales Feld; das Lesen der Einträge in `OriginalState` weist unbekannte Felder ab und
   wird erst mit dem Bau dieser Entscheidung erweitert. Jetzt ist nichts anders zu bauen.
6. **slice-696:** Nach der Annahme gelten B3 und D2a mit `FAILED` allein ohne folgenden Entzug auf dem Weg von O.
7. **Was der Operator entscheiden muss:** Frage 1 und die neue Frage aus N-1. Die bisherige Frage 2 zum Feld ist
   richtig und verständlich, aber zweitrangig: Die Empfehlung schreibt nichts und vergibt nichts. Sie kann als ein Satz
   zur Kenntnis stehen. Zu nennen ist außerdem, dass ein über ein anderes Objekt belegter Wert den Entzug weiter
   aufhält. Alle übrigen Grenzen können in der ADR bleiben.

### Verdikt der Nachschau

**Vorlagereif**, mit N-1 und N-2 vor der Vorlage eingearbeitet. Eine weitere Nachschau ist dafür nicht nötig.

---

## Übernahme `60e12da5d` und `69fcdfb47` — 2026-12-23

Verglichen gegen den Entwurf in `c871ee6f1`, satzweise und ohne Zeilenumbrüche; die übrigen Stellen sind am Diff
gelesen. Tests sind nicht gefahren.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Ü-1 | LOW | Die zweite Antwort des Operators hat keinen eigenen Gegenfall: Der neunte Fall nennt allein Änderungen von U **nach** dem Auslöser. Der Fall mit demselben Wert fährt denselben Weg, belegt aber nicht, dass eine frühere Angabe allein genügt | Frage 2, Buchstabe k) (1) dritter Fall | SPEC-401 Nr. 4 h), Neuntens | ja, Fall ohne spätere Änderung | Beleg fehlt |

Er blockiert nicht. **Wortlaut,** im neunten Fall nach „… und U erhält keine neue;“:

> ebenso, wenn U die Abteilung allein vor dem Auslöser selbst gesetzt hat und danach niemand etwas ändert;

### Antworten

1. **Wortlaut:** Satz, Kriterium und alle Sätze zu SPEC-401, SPEC-386 und SPEC-462 stehen wörtlich. Die vier
   Abweichungen sind in Ordnung: SPEC-123 und SPEC-124 fügen die Felder in Schema und Text ein, ohne den Inhalt zu
   ändern; die fünfzehn Fälle in Nr. 4 h) entsprechen R1 bis R15; `POL-E2E-064` deckt das Kriterium mit beiden
   Prozessen und allen drei Läufen ab. Die Kennung ist frei gewesen, die Rückverfolgung nennt sie. Einen Widerspruch zu
   anderen Festlegungen habe ich nicht gefunden. Die Spezifikation nennt keine Entscheidung und keinen Slice.
2. **Statusvermerke: zulässig.** Sie ändern an
   [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) und
   [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) allein den Status, nicht den Inhalt.
   Die Ablösung selbst steht in der neuen ADR unter `Supersedes`. Die Form ist im Repo üblich, der Index stimmt überein.
3. **Zweite Antwort: verträglich.**
   [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) verlangt allein, dass die neue Rolle nicht
   entsteht; das bleibt. Dass der Prozess danach abbricht oder die alte Rolle bleibt, sagt das Lastenheft nirgends,
   auch nicht in [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse). Zwingend fehlt dort
   nichts. Ohne Satz im Lastenheft ist dieses Verhalten eine technische Festlegung und ohne Änderung des Lastenhefts
   anpassbar; so wurde es dem Operator vorgelegt.
4. **Überschrift „Anforderung“ in der ADR: unschädlich.** Sie bestimmt nicht, wo die Festlegung steht. Der Satz für das
   Lastenheft steht allein unter Frage 1, und die Änderung bei „Nein“ nennt es nur wegen des erneuten Setzens. Die ADR
   ist angenommen und bleibt, wie sie ist.

### Verdikt der Übernahme

**In Ordnung.** Ü-1 kann mit der nächsten Änderung an SPEC-401 kommen.
