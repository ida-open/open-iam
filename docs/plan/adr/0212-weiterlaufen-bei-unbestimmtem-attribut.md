# ADR-0212: Ein Prozess läuft auch weiter, wenn eine spätere Änderung ein berechnetes Attribut unbestimmt macht

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0167](0167-ende-des-wartens-bei-fremder-aenderung.md), allein in Nr. 1 dritter Punkt und allein
unter den Voraussetzungen aus Nr. 1: Es bleibt dann nicht beim gescheiterten Versuch, und eine Beziehung kann an Stelle
einer bestehenden entstehen. Außerdem [ADR-0208](0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md), allein in
Nr. 1 und im Text zu k) (1): Die Fehler, nach denen O gilt, werden um die beiden Fälle aus Nr. 1 erweitert, und in
beiden gilt nicht, dass ein weiterer Beleg der Ursache entbehrlich ist, sobald sie an einem berechneten Attribut hängt.
Alles Übrige gilt fort.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[ADR-0167](0167-ende-des-wartens-bei-fremder-aenderung.md) und
[ADR-0208](0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) — bleibt

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a) (7), h) und k),
[SPEC-123](../../../spec/specification.md#spec-123--audit-ereignis), SPEC-340 Nr. 3 d) und Nr. 7 a)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

O ist der Stand des auslösenden Ereignisses mit den eigenen Schreibungen des Prozesses, N der aktuelle Stand. K ist ein
berechnetes Attribut. Es ist unbestimmt, wenn seine Berechnung nicht wirken durfte oder wenn sie mit und ohne ruhende
Beziehungen Verschiedenes ergibt.

**Die Lücke:** Ein Prozess liest K, soll U danach eine neue Rolle zuweisen und die alte beenden. U ändert nach dem
Auslöser eine Angabe, die K liest, und K wird unbestimmt. Die Instanz endet nach ihren Versuchen mit `FAILED`, und U
behält die alte Rolle. Zwei Regeln greifen knapp daneben:

- ADR-0167 lässt den Entzug nur zu, wenn er der **nächste** Befehl ist.
- ADR-0208 lässt den Prozess weiterlaufen, nennt aber nur `EVALUATION_ERROR` und `EVALUATION_BUDGET_EXCEEDED`. Hier
  lautet der Fehler `EVALUATION_BASIS_DORMANT`.

Dieselbe Lücke besteht ohne K: Liest eine Regel eine ruhende Beziehung unmittelbar, kann Us Änderung bewirken, dass sie
mit und ohne diese Beziehung verschieden entscheidet. Auch das meldet `EVALUATION_BASIS_DORMANT`.

**Herleitung.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt den späteren Entzug zu,
wenn „eine Regel oder ein Befehl der Verarbeitung allein“ scheitert, „weil nach dem Auslöser eine Angabe des auslösenden
Objekts geändert, erneut gesetzt oder entfernt wurde“. Keine der dort genannten Ausnahmen betrifft unbestimmte
Attribute. Die Zusage gilt also schon; es fehlt ihre technische Festlegung. Das Lastenheft ändert sich nicht. Liegt die
Ursache woanders, sagt es nichts zu.

**Wahl des Operators:** Er hat am 2026-12-23 entschieden, dass der Prozess sofort weiterläuft und nicht erst nach
verbrauchten Versuchen.

## Entscheidung

Wir wählen: **Hat jemand nach dem Auslöser eine Angabe des auslösenden Objekts geändert, die in das unbestimmte
Attribut eingeht, läuft der Prozess nach ADR-0208 weiter. Ohne einen solchen Beleg bleibt es beim gescheiterten
Versuch.**

### 1. Voraussetzungen

Wie bisher muss auf dem Weg von O ein Entzug ausstehen. Dazu kommt einer dieser Fälle:

- **N liest ein unbestimmtes Attribut.** O trägt jedes dieser Attribute bestimmt aus der Ereignisversion, und für jedes
  ist eine fremde Änderung an einer eingehenden Angabe des auslösenden Objekts belegt. Fremd heißt: nicht von diesem
  Prozess. Als Beleg zählt, was SPEC-401 Nr. 4 a) (5) schon heute zählt, eingeschränkt auf Attribute dieses
  Objekts. Auch das erneute Setzen desselben Werts zählt, soweit es dort belegt ist.
- **Eine Entscheidung fällt auf N mit und ohne ruhende Beziehungen verschieden aus, auf O nicht,** und N liest dabei
  kein unbestimmtes Attribut. O und N müssen sich dabei in einer gelesenen Angabe des auslösenden Objekts unterscheiden.
  Bei einem berechneten Attribut genügt der Unterschied allein nicht, denn er kann von einem anderen Objekt oder einer
  Aktivierung kommen; dort ist derselbe Beleg nötig wie im ersten Fall.

| Ursache | Ausgang |
|---|---|
| Fremde Änderung an einer eingehenden Angabe des auslösenden Objekts | weiter |
| Allein eine Beziehung ruht seit dem Auslöser | gescheiterter Versuch |
| Allein ein anderes Objekt wurde geändert, das K über eine Beziehung liest | gescheiterter Versuch |
| Allein eine neue oder geänderte Regel wurde aktiviert | gescheiterter Versuch |
| K war schon beim Auslöser unbestimmt | gescheiterter Versuch |
| K ist auf O offen, weil auch der Prozess einen Eingang geschrieben hat | wie bisher nach ADR-0164 und ADR-0167 |
| Die Instanz führt keine Liste ihrer eigenen Schreibungen, und die Ursache hängt an einem berechneten Attribut | gescheiterter Versuch, wie bisher |

**Warum hier ein Beleg nötig ist:** K wird gespeichert. O nimmt es aus der Ereignisversion, N aus der aktuellen. K kann
deshalb verschieden sein, ohne dass jemand das auslösende Objekt geändert hat.

### 2. Vorrang und Wirkung

1. Gewartet wird wie bisher, wenn der Prozess selbst einen Eingang von K geschrieben hat.
2. Ist der nächste Befehl von O `END_ASSIGNMENT` oder `DELETE_RELATION`, wirkt er weiter nach ADR-0167, gleich aus
   welcher Ursache.
3. Sonst gilt unter Nr. 1 das Weiterlaufen: Was nicht entzieht, wird ausgelassen; ein Entzug kann auch hinter einer
   Activity oder `EMIT_EVENT` stehen; `REPLACE_RELATION` wirkt, solange die bisherige Beziehung besteht. In einem
   Regelschritt wird das Ergebnis von O festgehalten.
4. Sonst scheitert der Versuch.

### 3. Wer als auslösend zählt

Beim Weiterlaufen zählen die Urheber von O **und** von N. Zu N gehören bei einem unbestimmten Attribut auch die Urheber
aller Beiträge seines Vermerks und jeder als fremd festgestellten Änderung und Aktivierung. So gewinnt niemand, der K
unbestimmt macht. Für den unmittelbaren Entzug nach ADR-0167 bleiben es die Urheber von O; dort steht auch, wer K
unbestimmt gemacht hat, weil O die Urhebermenge aus dem neuesten Stand nimmt.

### 4. Was im Audit steht

- **Weiterlaufen:** `REJECTED_FALLBACK` mit `rejectedCode = EVALUATION_BASIS_DORMANT`, auch bei hinzugekommener
  Identität.
- **Unmittelbarer Entzug nach ADR-0167:** wie bisher `UNDETERMINED_ATTRIBUTE` oder `ADDED_IDENTITY`.

Beide Gründe treffen nie denselben Schritt: Nr. 2 entscheidet, welcher Weg gilt. `REVOKED_IN_DOUBT` gehört zu offenen
Positionen, die das Weiterlaufen ausschließt. Einen neuen Grund, Fehlercode oder eine neue Aktion gibt es nicht; die
abschließende Liste von `basisReason` bleibt.

## Zur Annahme durch den Operator

Beantwortet am 2026-12-23: angenommen mit „sofort“. Vorgelegt war:

Das Lastenheft sagt seit 0.129.0 zu, dass eine spätere Änderung am auslösenden Objekt einen Entzug nicht aufhält. Ein
Fall ist technisch noch offen: Die Änderung macht einen berechneten Wert unbestimmt. Diese Entscheidung schließt ihn.
Eine andere Antwort brauchte eine Ausnahme im Lastenheft.

**Was dann geschieht:** Der Prozess läuft mit den Angaben weiter, die beim Auslöser galten. Er beendet die alte Rolle
und lässt aus, was nichts entzieht.

Was damit in Kauf genommen wird:

- Eine neue Rolle entfällt sofort, auch wenn sich der Wert kurz darauf wieder bestimmen ließe. Jemand muss sie dann von
  Hand vergeben; der Hinweis steht nur im Audit. Das trifft auch eine Person, deren Angabe ein Dritter berechtigt
  geändert hat.
- Soll der Prozess eine Beziehung umstellen, geht sie auf das Ziel, das beim Auslöser galt, auch wenn sich dieses Ziel
  aus dem inzwischen unbestimmten Wert ergab.

**Die Wahl:** sofort weiterlaufen oder erst, wenn alle Versuche verbraucht sind?

- **Sofort (Empfehlung):** Der Entzug verzögert sich nicht, und der Prozess verhält sich wie bei jeder anderen Störung
  dieser Art nach ADR-0208.
- **Erst nach allen Versuchen (Alternative D):** Wird der Wert vorher wieder bestimmt, entfällt nichts. Bis dahin
  bleibt die alte Rolle bestehen. Bleibt der Wert unbestimmt, treten beide Folgen trotzdem ein. Der Entwurf wäre dafür
  zu ändern.

**Zur Kenntnis:** Wurde der Wert aus einem anderen Grund unbestimmt, etwa durch eine Änderung an einem anderen Objekt,
bleibt es beim Scheitern. Das Lastenheft sagt dort nichts zu.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Weiterlaufen allein bei belegter Änderung am auslösenden Objekt (gewählt)** | Entspricht der Zusage; nutzt vorhandene Belege | Eine Ursache an einem anderen Objekt hält den Entzug weiter auf |
| B — Weiterlaufen bei jeder Ursache | Kein Beleg nötig, mehr Entzüge treten ein | Lässt Befehle aus und beendet die Instanz regulär, obwohl niemand das Objekt geändert hat; geht über die Zusage hinaus |
| C — Unverändert lassen | Kein Bau | Widerspricht dem Lastenheft |
| D — Erst weiterlaufen, wenn alle Versuche verbraucht sind | Wird K vorher bestimmt, wirkt der Prozess vollständig | Der Entzug verzögert sich um alle Wiederholungen; gleiche Störung, anderer Ablauf als in ADR-0208 |
| E — Suche nach dem nächsten Entzug in ADR-0167 über Activity und andere Befehle ausdehnen | Eine Regel weniger | Überspringt Schritte der freigegebenen Definition |

## Konsequenzen

- **Positiv:** Auch ein unbestimmter Wert hält einen Entzug nicht auf, wenn eine Änderung am auslösenden Objekt belegt
  ist.
- **Negativ:** Eine Zuweisung kann ausfallen, die ein späterer Versuch noch bewirkt hätte.
- **Bestand:** Laufende Instanzen folgen der Regel ab dem nächsten Schritt, solche ohne Liste der eigenen Schreibungen
  beim unbestimmten Attribut nicht.
- **Speicher und Schema:** unverändert.
- **Aufwand:** klein, zusätzlich zu
  [ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0167](0167-ende-des-wartens-bei-fremder-aenderung.md) und
  [ADR-0208](0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md), deren Bau vorausgesetzt ist, samt der
  Feststellung fremder Änderungen aus dem Rechtezähler. Das ist eine Schätzung.

**Hingenommen:**

| Was offen bleibt | Warum | Neu zu prüfen, wenn |
|---|---|---|
| Wird K allein durch ein anderes Objekt, eine Beziehung oder eine Aktivierung unbestimmt, bleibt ein Entzug aus, der nicht der nächste Befehl ist. Auch eine Beziehung des auslösenden Objekts zählt nicht als Angabe | Nicht zugesagt; für Beziehungen gibt es keinen Stand beim Auslöser | ein solcher Fall gemeldet wird |
| Treffen eine Änderung am auslösenden Objekt und eine andere Ursache zusammen, läuft der Prozess weiter, auch wenn K ohne die Änderung ebenso unbestimmt wäre | Welche Ursache den Ausschlag gab, lässt sich nicht feststellen; sonst hielte jede zweite Ursache den Entzug auf | der Fall gemeldet wird |
| In den übrigen Fällen aus [ADR-0208](0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) läuft der Prozess auch weiter, wenn O und N sich allein in einem berechneten Attribut unterscheiden, das ein anderes Objekt oder eine Aktivierung geändert hat. Eine Zuweisung kann dann ausfallen, obwohl niemand das auslösende Objekt geändert hat | Es entsteht kein Recht, und der Entzug steht in der freigegebenen Definition; ein verlangter Beleg hielte zugesagte Entzüge auf, wo er fehlt | der Fall gemeldet wird |

## Fitness Function

U ist die Person, deren alte Rolle der Prozess am Ende beendet. „Weiter“ heißt: Der Schritt ist erledigt, kein Versuch
gezählt, die Rolle endet genau einmal. Wo nichts anderes steht, liest der Weg K, und O ergibt erst `ASSIGN_ROLE`, dann
den Entzug.

| Fall | Aufbau | Erwartung | Rote Mutation | Target |
|---|---|---|---|---|
| U1 | (a) U ändert eine eingehende Angabe, K wird unbestimmt; je am Befehl und am Regelschritt; (b) K liest eine pseudonymisierte Angabe und wird nach dem Auslöser durch ein anderes Objekt unbestimmt; U setzt die Angabe erneut mit demselben Wert | je weiter, keine neue Rolle, `REJECTED_FALLBACK` mit `EVALUATION_BASIS_DORMANT`; `omitted` am Befehl, nicht am Regelschritt | (a) der Fehlercode fehlt in k); `ASSIGN_ROLE` wirkt nach O; Regelschritt ausgenommen; (b) eine Änderung mit `sameValue` zählt nicht | `make test`, `make e2e-embedded` |
| U2 | wie U1, der einzige Entzug steht hinter `INVOKE_ACTIVITY`, eigener Lauf hinter `EMIT_EVENT` | weiter, die Activity läuft bzw. das Ereignis entsteht einmal | Suche endet an Activity oder `EMIT_EVENT`; der Schritt wird übersprungen | `make test` |
| U3 | wie U1 ohne Entzug auf dem Weg von O | gescheiterter Versuch, danach `FAILED` | Bedingung „Entzug steht aus“ fehlt | `make test` |
| U4 | K wird allein dadurch unbestimmt, dass eine gelesene Beziehung nach dem Auslöser ruht; am Objekt ändert niemand etwas, eigener Lauf: nur eine Angabe, die K nicht liest | gescheiterter Versuch | k) gilt bei jeder Ursache; jede Änderung am Objekt zählt | `make test` |
| U5 | K liest eine Angabe eines anderen Objekts, U ändert allein diese | gescheiterter Versuch | Beleg an einem anderen Objekt zählt | `make test` |
| U6 | U ändert eine eingehende Angabe, und zugleich ruht eine gelesene Beziehung | weiter | jede zweite Ursache schließt k) aus | `make test` |
| U7 | (a) K schon beim Auslöser unbestimmt; (b) allein die Regel von K neu aktiviert; (c) Instanz ohne `originalState`; (d) zwei unbestimmte Attribute, Beleg nur für eines | je gescheiterter Versuch | (a) unbestimmt gilt auf O als „nein“; (b) Aktivierung zählt als Beleg; (c) fehlende Liste gilt als leer; (d) ein Beleg genügt für alle | `make test` |
| U8 | Eine Regel liest unmittelbar eine ruhende Beziehung und eine Angabe. (a) U ändert die Angabe, nun entscheiden beide Sichten verschieden, auf O gleich; (b) niemand ändert etwas, die Beziehung ruht seit dem Auslöser, und beide Sichten entscheiden verschieden; (c) die Regel liest ein berechnetes Attribut und die ruhende Beziehung; allein ein anderes Objekt ändert sich, das Attribut bekommt einen anderen bestimmten Wert, und nun entscheiden beide Sichten verschieden | (a) weiter; (b) und (c) gescheiterter Versuch | (a) allein unbestimmte Attribute zählen; (b) O wird nicht auf seine Auswertbarkeit geprüft; (c) jeder Unterschied an einem berechneten Attribut zählt | `make test` |
| U9 | `REPLACE_RELATION` ist nächster und letzter Entzug: (a) die bisherige Beziehung besteht; (b) der Ersatz nützte auf O der Person V, die K unbestimmt gemacht hat, eigener Lauf: die neben einer belegten Änderung die Regel von K aktiviert hat; dabei nennt allein die Aktivierung V, weder ein Beitrag am Vermerk noch die Urhebermenge von K | (a) Beziehung zum ursprünglichen Ziel, Urheber von O und N; (b) keine Wirkung, Abweisung auditiert, ein Versuch mit `EVALUATION_BASIS_DORMANT` | (b) nur die Urheber von O ohne den neuesten Stand zählen; die Beiträge des Vermerks fehlen; die Urheber der Aktivierung fehlen | `make test` |
| U10 | Nächster Befehl von O ist `END_ASSIGNMENT`; Ursache wie U1 und wie U5 | die Rolle endet je nach ADR-0167, Audit `UNDETERMINED_ATTRIBUTE`, bei hinzugekommener U `ADDED_IDENTITY` | k) geht a) (7) vor; `REJECTED_FALLBACK` verdrängt den Grund | `make test` |

## Entwurf der Spezifikation

Maßgeblich wird der Text erst mit der Annahme. Bis dahin ändert sich die Spezifikation nicht.

**SPEC-401 Nr. 4 a) (7),** „Sonst scheitert der Versuch nach SPEC-340 Nr. 3 d).“ wird:

> Sonst gilt k), wenn dessen Voraussetzungen vorliegen; andernfalls scheitert der Versuch nach SPEC-340 Nr. 3 d).

und „Der nächste Befehl zählt in diesem Punkt überall auch hinter Warteschritten“ bleibt; k) bestimmt für sich, welcher
Entzug aussteht.

**SPEC-401 Nr. 4 k) (1),** nach dem ersten Fall zwei weitere:

> - N liest ein unbestimmtes Attribut, nach a) (4) ist nicht zu warten, und a) (7) ergibt keinen Entzug. O trägt jedes
>   unbestimmte Attribut, das N liest, bestimmt aus der Ereignisversion, und für jedes ist nach a) (5) eine fremde
>   Änderung an einem eingehenden Attribut des auslösenden Objekts festgestellt; das Eingehen zählt in jeder Stufe. Eine
>   Änderung an einem anderen Objekt, an einer Relation oder an einem Ruheeintrag und eine Aktivierung genügen dafür
>   nicht, schließen den Fall neben einer solchen Änderung aber nicht aus. Dann verwendet der Schritt O nach (2). Der
>   Fall gilt nicht für eine Instanz ohne `originalState` (a) (6)).
> - N liest kein unbestimmtes Attribut, seine Auswertung endet nach SPEC-340 Nr. 3 d) (4) mit
>   `EVALUATION_BASIS_DORMANT`, die von O nicht, und O und N tragen an mindestens einer gelesenen Position des
>   auslösenden Objekts verschiedene typisierte Werte. Ein berechnetes Attribut zählt dafür nur, wenn nach a) (5) eine
>   fremde Änderung an einem eingehenden Attribut des auslösenden Objekts festgestellt ist; ohne `originalState` zählt
>   es nicht. Dann verwendet der Schritt O nach (2).

**SPEC-401 Nr. 4 k) (3),** am Ende:

> Bei einem unbestimmten Attribut kommen die in a) (7) genannten `causes` hinzu: die aller Beiträge des Vermerks und
> jeder als fremd festgestellten Änderung und Aktivierung.

**SPEC-401 Nr. 4 k) (4),** erster Satz:

> Unter `ObjectChanged.v2` gilt dieser Buchstabe auch für einen `EVALUATE_RULE`, für den auf N einer der Fälle nach (1)
> zu einer gescheiterten Auswertung oder einem unbestimmten Attribut vorliegt oder der auf N eine Position nach (5)
> liest.

**SPEC-401 Nr. 4 k) (6),** nach „gilt der Fehler von N nach Nr. 3 e)“:

> , bei einem unbestimmten Attribut `EVALUATION_BASIS_DORMANT`

**SPEC-401 Nr. 4 h):** „Fünfzehn weitere Fälle betreffen k)“ wird „Neunzehn weitere Fälle betreffen k)“; am Ende:

> Sechzehntens liest der Weg ein berechnetes Attribut `k`, und U ändert nach dem Auslöser eine Angabe, die `k` liest,
> sodass `k` unbestimmt wird; O ergibt erst eine Zuweisung an U, dann den Entzug: weiter, keine neue Rolle, je am Befehl
> und an einem `EVALUATE_RULE`; das Audit nennt `REJECTED_FALLBACK` mit `EVALUATION_BASIS_DORMANT`. Dasselbe gilt, wenn
> der einzige Entzug hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT` steht und wenn zugleich eine gelesene Beziehung ruht,
> ebenso, wenn `k` durch ein anderes Objekt unbestimmt wird und U eine eingehende pseudonymisierte Angabe erneut mit
> demselben Wert setzt; ohne Entzug auf dem Weg von O ist es ein gescheiterter Versuch. Siebzehntens wird `k`
> unbestimmt, ohne dass jemand eine eingehende Angabe des auslösenden Objekts geändert hat: allein durch eine ruhende
> Beziehung, durch ein anderes Objekt, durch eine Aktivierung oder schon vor dem Auslöser. Jeder Fall ist ein
> gescheiterter Versuch, wenn der nächste Befehl kein Entzug ist, ebenso eine Instanz ohne `originalState` und ein
> zweites unbestimmtes Attribut ohne Beleg. Achtzehntens liest eine Regel eine ruhende Beziehung und eine Angabe
> unmittelbar: Entscheiden beide Sichten erst durch Us Änderung der Angabe verschieden, weiter; ruht die Beziehung erst
> seit dem Auslöser und hat niemand die Angabe geändert, gescheiterter Versuch; ebenso, wenn die Regel statt der Angabe
> ein berechnetes Attribut liest, das allein durch ein anderes Objekt oder eine Aktivierung einen anderen bestimmten
> Wert erhielt. Neunzehntens ist `REPLACE_RELATION` der nächste und letzte Entzug: Er wirkt zum ursprünglichen Ziel;
> nützte er V, die `k` unbestimmt gemacht oder dessen Regel aktiviert hat, wirkt nichts, die Abweisung ist auditiert,
> und ein Versuch zählt mit `EVALUATION_BASIS_DORMANT`.

**SPEC-123,** `processSelection`: „allen weiteren Gründen außer `REVOKED_IN_DOUBT` geht er vor.“ bleibt; danach:

> Beim Weiterlaufen nach SPEC-401 Nr. 4 k) steht er nicht.

und nach „`rejectedCode` steht allein dabei und nennt den Fehlercode von N“:

> , bei einem unbestimmten Attribut `EVALUATION_BASIS_DORMANT`

**SPEC-340 Nr. 3 d),** „Ein Entzug nach dem Stand des Ereignisses oder im Zweifel ist kein Schrittfehler.“ wird:

> Ein Entzug nach dem Stand des Ereignisses oder im Zweifel ist kein Schrittfehler, ebenso wenig das Weiterlaufen nach
> SPEC-401 Nr. 4 k), auch wenn eine Entscheidung ohne unbestimmtes Attribut nach (4) endet.

**SPEC-340 Nr. 7 a),** „Ob ein Prozessschritt trotzdem entzieht, bestimmt SPEC-401 Nr. 4 a) (7).“ wird:

> Ob ein Prozessschritt trotzdem entzieht oder weiterläuft, bestimmt SPEC-401 Nr. 4 a) (7) und k).

SPEC-462 Nr. 3 und Nr. 4 bleiben: Sie verweisen für das unbestimmte Attribut auf a) (7) und für die gescheiterte
Auswertung auf k). SPEC-401 Nr. 4 a) (6) bleibt, weil Instanzen ohne `originalState` ausgenommen sind.

## Re-Evaluierungs-Trigger

- Nach einem `REJECTED_FALLBACK` mit `rejectedCode = EVALUATION_BASIS_DORMANT` und `omitted` vergibt jemand die
  ausgelassene Rolle von Hand; beides steht im Audit. Dann ist Alternative D neu abzuwägen.
- Relationen erhalten eine lesbare Historie; dann lässt sich auch eine Ursache an einer Beziehung belegen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | — |
| 2026-12-23 | Nach Review überarbeitet: Beleg auch bei bestimmtem berechnetem Attribut, Urheber einer Aktivierung, Vorlage statt Frage, Fälle U1 (b) und U8 (c) | Review-Report 2026-12-23 zu ADR-0212; der Verweis verfällt mit seinem Ziel |
| 2026-12-23 | Nach der Nachschau ergänzt: Grenze bei berechneten Attributen, Tabelle in Nr. 1, U9 (b) | derselbe Report, Abschnitt „Nachschau“ |
| 2026-12-23 | Accepted durch den Operator mit „sofort“ | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0212`.
