# ADR-0167: Entzug bei unbestimmtem Attribut nach fremder Änderung

**Status:** Accepted, teils abgelöst durch
[ADR-0212](0212-weiterlaufen-bei-unbestimmtem-attribut.md) (Nr. 1 dritter Punkt, allein bei belegter
Änderung am auslösenden Objekt und noch ausstehendem Entzug)

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), allein in zwei
Punkten. In Nr. 4 der Satz „Auf eine Neuberechnung aus der eigenen Schreibung oder aus einer Aktivierung wartet der
Schritt, außer sie steht in Quarantäne oder überschreitet die Grenze ihrer Prüfung.“: Das Warten auf die Aufgabe eines
Vermerks bekommt eine Frist. Unter „Weitere Grenzen“ die Aussage, eine Änderung nahe am Auslöser und eine Änderung über
Relationen lasse sich nicht feststellen: Sie gilt nicht, soweit Nr. 3 sie belegt.
Außerdem [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein für den Fall, dass N ein
unbestimmtes Attribut liest und O einen Entzug ergibt oder dort im Zweifel einer in Betracht kommt: in Nr. 3, dass O bei
einer Abweichung nur wirkt, wenn eine hinzugekommene Identität betroffen ist, und in Nr. 5 der Satz „Ein anderer Fehler
verwendet den regulären Fehlerweg.“ Alles Übrige beider ADRs gilt fort.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f), g), h) und l),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) — teilweise abgelöst, siehe
`Supersedes`,
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) — ebenso,
[ADR-0166](0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a) und h),
[SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
SPEC-340 Nr. 3 d) und Nr. 7 a), SPEC-462 Nr. 3 und Nr. 4, SPEC-454 Nr. 11, SPEC-441 Nr. 4 f), SPEC-456 Nr. 5

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

O ist der Stand des auslösenden Ereignisses mit den eigenen Schreibungen des Prozesses, N der aktuelle Stand. Ein
Prozess soll eine Rolle von U beenden, wenn das berechnete Attribut K „nein“ ergibt. Trägt K einen Vermerk, ist es auf N
unbestimmt. U darf eine andere Angabe ändern, die in K eingeht. Damit kann U den Entzug auf zwei Wegen abwenden:

1. **Mit einer einzigen Änderung.** U ändert die Angabe nach dem Auslöser so, dass K ihr nützte. Die Berechnung weist
   den Vorteil ab, und K bleibt unbestimmt. Der Schritt liest K auf N, scheitert, verbraucht seine Versuche und endet
   mit `FAILED`. Die Rolle bleibt. Gewartet wird dabei nicht.
2. **Durch laufendes Ändern.** Hat der Prozess selbst einen Eingang von K geschrieben, wartet er auf die Aufgabe des
   Vermerks. Jede Änderung an K, oder an einer Quelle eines Zwischenwerts, hält sie auf.

**Der erste Weg ist eine Lücke der geltenden Regeln**, nicht erst des Wartens.
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) will genau diesen Entzug sichern,
sagt aber nicht, was gilt, wenn N ein unbestimmtes Attribut liest. Die Spezifikation zählt es als gescheiterten Versuch.
Der Weg steht auch offen, wenn der Prozess selbst nichts geschrieben hat.

## Entscheidung

Wir wählen **eine Regel für das unbestimmte Attribut; das Warten ist nur der Versuch, vorher ein genaues Ergebnis zu
bekommen**.

1. **Entscheiden ohne N.** Liest N ein unbestimmtes Attribut, ergibt N keinen Befehl. Dann entscheidet O:
   - Trägt O das Attribut nach ADR-0164 Nr. 4 aus der Ereignisversion und ist der nächste Befehl von O ein Entzug, wirkt
     er.
   - Haben die eigenen Schreibungen Eingänge des Attributs geändert und steht nach dem Auslöser eine fremde Änderung an
     seinen Quellen fest, ist es auf O offen. Kommt ein Entzug in Betracht, wirkt er im Zweifel nach ADR-0164 Nr. 6,
     sonst endet die Instanz mit `FAILED` und Folgeinstanz, wie dort.
   - In jedem anderen Fall bleibt es beim gescheiterten Versuch. Eine Zuweisung oder andere Änderung entsteht aus dieser
     Regel nie.

   Das gilt gleich, ob noch eine Aufgabe läuft, die Berechnung abgewiesen wurde oder das Warten endete. Entzug heißt
   `END_ASSIGNMENT` oder `DELETE_RELATION`.
2. **Vorher warten, mit Frist.** Worauf der Schritt wartet, ändert sich nicht. Auf die Aufgabe eines Vermerks wartet er
   aber höchstens acht Durchläufe, wenn eine fremde Änderung feststeht. Gezählt wird ab Beginn dieses Wartens in einem
   eigenen Zähler. Nach acht Durchläufen erreicht das Backoff seine Höchstwartezeit, ohne vorherige Störung nach rund
   achteinhalb Minuten. Danach gilt Nr. 1. Er wartet weiter ohne Höchstzahl,
   - solange keine fremde Änderung feststeht,
   - solange ein gewöhnlicher Auftrag aus der eigenen Schreibung oder der Aktivierung aussteht,
   - solange der letzte Durchlauf der Aufgabe oder eines Auftrags, auf den sie wartet, mit `POLICY_UNAVAILABLE` endete.
3. **Fremde Änderung feststellen.** Die Belege aus ADR-0164 gelten weiter. Dazu kommt der Stand des Rechtezählers. Die
   Instanz hält ihn bei ihrer Anlage fest und zu jeder eigenen Schreibung die geänderte Stelle mit ihrem Stand. Eine
   Änderung ist fremd und nach dem Auslöser geschehen, wenn ihr Stand höher ist als der bei der Anlage und keine eigene
   Schreibung in Stelle **und** Stand übereinstimmt. Gelesen wird sie aus einem Beitrag am Vermerk oder aus dem offenen
   Eintrag einer Quelle, auch der eines Zwischenwerts. Der Eintrag eines berechneten Attributs selbst zählt nicht, denn
   er trägt den Stand des Zurückschreibens; es zählen allein seine Beiträge. Auch das Schreiben desselben Werts ist eine
   Änderung (`sameValue`, siehe „Entschiedene Frage“).
4. **Regelschritt.** Liest schon ein `EVALUATE_RULE` das unbestimmte Attribut, gelten Nr. 1 bis 3 dort ebenso. Führt O
   zu einem Entzug, hält der Schritt das Regelergebnis dieses Wegs fest, und der Prozess läuft dorthin weiter. Im
   Zweifel gab es keine Auswertung mit Ergebnis; das festgehaltene Ergebnis nennt dann keine `decisionId`. Der Befehl
   danach wählt neu und entscheidet nach dem dann geltenden Stand.
5. **Eigene Vorteile.** Beim Entzug im Zweifel zählen die Urheber von O, von N, aller Beiträge des Vermerks und jeder
   Änderung, die als fremd festgestellt ist, gleich aus welchem Beleg. Beendet er ein Verbot zu Gunsten eines von ihnen,
   weist die Prüfung ihn ab, und nichts wirkt. Steht der Wert auf O fest, zählen die Urheber von O. Dazu gehört
   auch, wer das Attribut unbestimmt gemacht hat, denn O liest die Urhebermenge im neuesten Stand.

**Prüfung gegen das Lastenheft.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) regelt den
Fall: Wird „nach dem Auslöser außerhalb der Verarbeitung etwas geändert oder gelöscht, das sie berücksichtigt“, und
lässt sich deshalb nicht mehr feststellen, „was sie ohne diese Änderung ergeben hätte“, darf sie entziehen, wenn ein
Entzug als nächste Wirkung in Betracht kommt. So liegt es hier: Die Quelle trägt nach der fremden Änderung einen anderen
Wert, und K wird nur noch mit ihm berechnet. Wie K ohne sie ausgefallen wäre, zeigt auch längeres Warten nicht. Das
Warten ist deshalb nicht geschuldet; es vermeidet unnötige Entzüge. Trägt O den Wert der Ereignisversion, ist nichts
zweifelhaft: Der Entzug ist das Ergebnis der sofortigen Verarbeitung. War K schon vor dem Auslöser unbestimmt und ändert
danach niemand etwas, greift der Satz nicht, und es bleibt beim bisherigen Ausgang.

## Entschiedene Frage

**Entschieden am 2026-12-23 durch den Operator: ja.** Erneutes Speichern desselben pseudonymisierten Werts zählt als
fremde Änderung. Vorgelegt war:

Zählt es als fremde Änderung, wenn jemand ein pseudonymisiertes Attribut erneut mit demselben Wert beschreibt? Der Text
„etwas geändert“ trägt das nur knapp. Dafür spricht, dass dabei neue Gleichheitsformen entstehen, mit denen neu
berechnet wird. **Empfehlung: ja**; so ist diese Fassung geschrieben. Bei „nein“ entfallen der letzte Satz von Nr. 3,
der Satz zu `sameValue` im Entwurf und die zugehörige Prüfung. Alles andere gilt unverändert. Dann bleibt hingenommen,
dass jemand den Entzug hinauszögert, solange er denselben Wert an der Quelle eines Zwischenwerts laufend neu schreibt.

## Verglichene Alternativen

| Wahl | Dafür | Dagegen |
|---|---|---|
| **Eine Regel für das unbestimmte Attribut, vorher Warten mit Frist** (gewählt) | Schließt beide Wege; nach einer einzelnen Änderung wirkt meist das berechnete Ergebnis | Ein Dritter kann einen Entzug auslösen; drei weitere Felder an der Instanz |
| Nur das Warten begrenzen | Kleinere Änderung | Eine einzige abgewiesene Änderung verhindert den Entzug weiter |
| Gar nicht warten, bei fremder Änderung sofort entziehen | Einfach, keine Frist | Jede harmlose Änderung löst einen Entzug aus, auch wenn die Berechnung gleich fertig wäre |
| Unverändert lassen | Kein Bau | Die betroffene Person wendet den eigenen Entzug mit einer Änderung ab |
| Nach der Frist ohne Entzug enden | Niemand verliert ein berechtigtes Recht | Die betroffene Person wendet den Entzug ab |
| Nur auf Aufgaben der eigenen Schreibung warten | Keine Frist | Begrenzt das Warten, lässt aber den ersten Weg offen |
| Unbestimmt heißt immer Entzug, ohne Beleg einer fremden Änderung | Keine Felder, kein Nachweis | Das Lastenheft erlaubt es nicht: Es setzt eine Änderung nach dem Auslöser voraus |

## Konsequenzen

- Die Prozessinstanz erhält drei optionale Felder und Spalten. Sie gehören in dasselbe Upgrade wie `originalState`.
  Fehlen sie im Bestand, gelten allein die Belege aus ADR-0164.
- Niemand erhöht den Rechtezähler zusätzlich, und keine Sperrfolge ändert sich: Jede Anlage und jede eigene Schreibung
  hält ihn schon als erste Sperre und liest nur seinen Stand.
- Die Regel gilt auch für Prozesse ohne eigene Schreibung.
- Gebaut werden kann sie erst mit offenen Positionen, Entzug im Zweifel und berechneten Attributen auf O; die Frist erst
  mit dem Warten auf die Aufgabe des Vermerks. Bis dahin entsteht kein Recht, aber der Entzug kann ausbleiben.
- Die Spezifikation ist mit der Annahme nachgezogen.

**Hingenommene Bedrohungen.**

| Bedrohung | Warum hingenommen | Neu zu prüfen, wenn |
|---|---|---|
| Ein Dritter darf eine Quelle von K ändern. Er hält die Berechnung auf oder löst eine Abweisung aus und bewirkt so bei U einen Entzug, den das berechnete Ergebnis nicht ergäbe. | Er muss die Angabe ändern dürfen und gewinnt dadurch kein Recht; Änderung und Entzug mit Grund stehen im Audit. ADR-0164 nimmt denselben Preis schon hin | der erste Trigger unten eintritt |
| Eine Quelle eines Zwischenwerts wird laufend geändert, der Zwischenwert bleibt gleich, und kein Durchlauf trifft einen offenen Eintrag. Belegt ist die Änderung dann erst über die Objektversion, wenn sie mehr als eine Stunde nach dem Auslöser liegt; der Entzug verzögert sich so lange. Bei einer Änderung allein an Relationen fehlt auch dieser Beleg. | Verlangt viele Schreibungen, die alle im Audit stehen, und bei Relationen, dass jeder Durchlauf den offenen Eintrag verfehlt. Ein eigener Beleg je Zwischenwert wäre ein weiteres Feld an jedem Auftrag | Relationen eine lesbare Historie erhalten |
| Eine einzige Änderung zwischen Auslöser und Anlage der Instanz wendet den Entzug ab, wenn sie ein verbundenes Objekt trifft und der Prozess selbst einen Eingang von K schreibt. Der Zähler belegt sie nicht, und die Belege aus ADR-0164 verlangen dort eine Stunde Abstand. | Zeit liegt dazwischen nur mit einem Messaging-Adapter; ohne ihn entsteht die Instanz in der Transaktion der Änderung. Am auslösenden Objekt ist der Beleg genau. Es entsteht kein Recht, und das Ende mit `FAILED` steht im Audit | ein Ereignis den Stand des Rechtezählers seiner Änderung trägt |
| Eine Änderung, die den Rechtezähler nicht erhöht, trägt denselben Stand wie die vorige und ist über ihn nicht immer belegt. | Es bleiben die Belege aus ADR-0164. Wo der Zähler nicht steigt, liest keine Policy und kein Ziel den Wert, also wird dort auch kein Vorteil abgewiesen | wie oben |

Eine Folgeinstanz stellt ein Recht nur wieder her, wenn K inzwischen bestimmt ist und die Person nicht selbst als
Urheber zählt. Sonst hilft eine neue Zuweisung.

## Entwurf für die Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

**SPEC-124, Felder nach `stepDeferrals`: `blockWaits?`, `startRevision?`,
`ownWrites[]? { site: ContributionSite, revision }`:**

> `startRevision` ist der Stand des Rechtezählers (SPEC-386 Nr. 6) in der Transaktion, die die Instanz anlegt.
> `ownWrites` nennt je Stelle (SPEC-386 Nr. 9 a) (1)), die ein Befehl der Instanz ändert, auch aus einer Activity, auch
> mit `sameValue` und auch eine Relation, die das Löschen eines Objekts entfernt, die Stelle mit dem Stand seiner
> Transaktion, im selben Commit; ein neu angelegtes Objekt nennt sein Bestehen und jedes nicht berechnete Attribut
> seines Typs. Eine neue Instanz beginnt mit leerer Liste. Fehlt eines der Felder im Bestand, gilt der Beleg aus der
> `revision` nach SPEC-401 Nr. 4 a) (5) nicht; niemand ergänzt sie. `blockWaits` zählt die Durchläufe des laufenden
> Schritts, die auf die Aufgabe eines Vermerks warteten. Allein ein neuer Schritt setzt es auf 0, ein gezählter Versuch
> und ein anderer Grund für eine Wiederholung nicht; fehlt es, gilt 0. Der Durchlauf, der dieses Warten nach SPEC-401
> Nr. 4 a) (4) beendet, erzeugt den Logeintrag mit `code` gleich `RECALCULATION_PENDING`, zählt aber nicht in
> `blf.process.step.deferred`.

**SPEC-401 Nr. 4 a) (4) „Warten“, am Ende:**

> Auf die Aufgabe eines Vermerks wartet der Schritt nicht länger, wenn `blockWaits` (SPEC-124) die Zahl der
> Wiederholungen erreicht hat, nach der das Backoff vor dem Jitter die Höchstwartezeit erreicht (SPEC-166: 8), und nach
> (5) eine fremde Änderung an einer Quelle des Attributs festgestellt ist. Das gilt nicht, solange für das Attribut ein
> gewöhnlicher Auftrag aus der eigenen Schreibung oder der Aktivierung aussteht oder der letzte Durchlauf der Aufgabe
> oder eines Auftrags, auf den sie wartet, mit `POLICY_UNAVAILABLE` endete.

**SPEC-401 Nr. 4 a) (5), „Festgestellt“, am Ende:**

> Festgestellt ist sie auch durch eine Änderung, deren `revision` höher ist als `startRevision` und deren Stelle und
> `revision` nicht gemeinsam in einem Eintrag von `ownWrites` stehen (SPEC-124), auch mit `sameValue`. Solche Änderungen
> sind die Beiträge am Vermerk des Attributs und die offenen Einträge (SPEC-386 Nr. 8 e)) seiner Eingaben in jeder
> Stufe: Hat ein Eintrag `contributions`, zählen allein diese; nennt er eine nicht berechnete Eingabe, zählt er selbst;
> der Eintrag der Anlage zählt für jede Stelle, für die er steht. Der Eintrag eines berechneten Attributs ohne
> `contributions` (Bestand) belegt nichts.

**SPEC-401 Nr. 4 a), neuer Punkt (7):**

> **Unbestimmtes Attribut:** Liest N ein Attribut mit `UndeterminedValue` und ist nach (4) nicht zu warten, ergibt N
> keinen Befehl; c) und der erste Punkt der Ausgänge in (5) gelten dann nicht. Ist das Attribut nach (4) auf O offen,
> gelten der zweite und dritte Punkt der Ausgänge in (5). Für d) zählen dabei auch die `causes` aller Beiträge des
> Vermerks und die jeder Änderung und Aktivierung, die nach (5) als fremd festgestellt ist, gleich aus welchem Beleg:
> die des Beitrags, des Eintrags, der Fremdversion oder der Aktivierung, beim Unterschied der Quellmengen die
> Urhebermenge des Attributs; SPEC-402 Nr. 9 bleibt unberührt. Trägt O es aus der Ereignisversion und ist der nächste
> Befehl von O `END_ASSIGNMENT` oder `DELETE_RELATION`, wirkt O nach d) bis f) mit den Urhebern von O. Beides ist kein
> gescheiterter Versuch. Sonst scheitert der Versuch nach SPEC-340 Nr. 3 d). Als hinzugekommen zählen auch die
> Identitäten aus den `causes` jeder so festgestellten Änderung. Für einen `EVALUATE_RULE` unter `ObjectChanged.v2`, der
> das Attribut liest, gelten (4), (5) und dieser Punkt ebenso: Führt O von dort als nächsten Befehl zu einem Entzug,
> auch im Zweifel, hält der Schritt das Regelresultat dieses Wegs mit dessen Urhebern fest. Trägt O das Attribut aus der
> Ereignisversion, nennt es die `decisionId` und den Beleg der Auswertung auf O. Im Zweifel fehlt `decisionId`, denn
> keine Auswertung hatte ein Ergebnis; ein Decision Trace mit Ergebnis entsteht nicht, Feld- und Wegbelege (SPEC-441 Nr.
> 4 f)) nennen `NOT_EVALUATED`, und das Audit nennt `REVOKED_IN_DOUBT` mit Schritt und Versionen (SPEC-123). Ein so
> festgehaltenes Resultat ist keine fehlende Herkunft nach g) und keine Grundlage der nächsten Wahl: Der folgende
> `APPLY_COMMAND` wertet die Regel für beide Kandidaten neu aus. Die `decisionId` einer Wirkung danach folgt SPEC-462
> Nr. 4 wie ohne ausgeführten `EVALUATE_RULE`.

**SPEC-401 Nr. 4 h), neuntens bis zwölftens (aus „Acht weitere Fälle“ wird „Zwölf weitere Fälle“):**

> Neuntens endet bei „nein“ von `k` eine Rolle von U, und U ändert nach dem Auslöser eine andere Angabe, die `k` liest,
> so, dass `k` U nützte; die Berechnung weist das ab, und keine Aufgabe steht aus. Hat der Prozess nichts geschrieben,
> endet die Rolle aus dem Wert der Ereignisversion; hat er einen Eingang von `k` geschrieben, endet sie im Zweifel; je
> ohne gescheiterten Versuch, je mit und ohne vorangehenden `EVALUATE_RULE`. Kommt als nächster Befehl allein eine
> Zuweisung in Betracht, entsteht keine Rolle. Dasselbe Ergebnis folgt, wenn U ein verbundenes Objekt innerhalb einer
> Stunde nach dem Auslöser ändert und der Prozess danach eine Notiz schreibt, die den Rechtezähler nicht erhöht: Us
> Änderung und die Notiz tragen denselben Stand, und die Rolle endet im Zweifel. Lag Us Änderung vor dem Auslöser und
> ändert danach niemand etwas, entsteht kein Entzug im Zweifel.
> Zehntens ist der Aufbau wie in achtens, und vor jedem Durchlauf ändert jemand eine andere Angabe, die `k` liest:
> einmal U, einmal ein Dritter V, einmal U mit demselben pseudonymisierten Wert, einmal U die Quelle eines
> Zwischenwerts, der gleich bleibt, während deren Eintrag offen ist. Im neunten wartenden Durchlauf endet die Rolle von
> U mit `REVOKED_IN_DOUBT`, vorher nicht, und V erhält nichts. War `stepDeferrals` zu Beginn schon hoch, wartet der
> Schritt ebenso acht Durchläufe.
> Elftens wird die Aufgabe nach einer einzelnen Änderung vor dem Ende der Frist fertig: Das berechnete Ergebnis wirkt.
> Steht die Aufgabe aus und ändert nach dem Auslöser niemand etwas, wartet der Schritt auch nach dem neunten Durchlauf;
> ebenso, wenn jemand etwas geändert hat und ihr letzter Durchlauf danach mit `POLICY_UNAVAILABLE` endete. Die eigene
> Schreibung zählt nie als fremd, auch an einer Relation. Das gilt auch über einen Zwischenwert: Der Prozess schreibt
> `s`, daraus ändert sich der Zwischenwert, und der Auftrag für `k` steht in `QUARANTINED`; der offene Eintrag des
> Zwischenwerts trägt einen höheren Stand als die Schreibung. Niemand sonst ändert etwas: Es entsteht kein Entzug im
> Zweifel.
> Zwölftens beendet der Entzug im Zweifel ein Verbot zu Gunsten von V, der geändert hat: Die Prüfung weist ihn ab,
> `FAILED`, keine Wirkung. Ebenso, wenn V allein die Quelle eines Zwischenwerts geändert hat, der gleich blieb, und nur
> deren offener Eintrag die Änderung belegt. Fehlen `startRevision` und `ownWrites`, gilt ein Beitrag nicht allein wegen
> seiner `revision` als fremd. Im Zweifel festgehaltene Ergebnisse eines `EVALUATE_RULE` nennen keine `decisionId`.
> Die Prüfung weist auch ab, wenn der Wert auf O feststeht: Der Prozess hat nichts geschrieben, `k` ist beim Ereignis
> „nein“, ein Dritter bringt `k` danach auf „ja“, und eine Änderung von V macht `k` unbestimmt. O ergibt den Entzug, er
> beendete das Verbot gegen V, und V steht in der Urhebermenge von `k` im neuesten Stand: `FAILED`, keine Wirkung.

Mit der Annahme sind angeglichen: in SPEC-401 Nr. 4 a) (4) die Grenze zu Bestandsversionen einer Activity, in
SPEC-124 den Satz „am Schritt ändert sich dadurch nichts“ und die nun optionale `decisionId` in `results`, in SPEC-340
Nr. 3 d) und Nr. 7 a) und in SPEC-462 Nr. 3 den Verweis auf Punkt (7), in SPEC-401 Nr. 4 c) und d) den Vorrang von
Punkt (7) und in SPEC-454 die Spalten der Prozessinstanz. Der Index nennt ADR-0098 und ADR-0164 als teils abgelöst.

## Fitness Function

Die Fälle stehen vollständig im Entwurf zu SPEC-401 Nr. 4 h).

| Tooling | Rot, wenn | Make-Target |
|---|---|---|
| Neuntens: eine einzige abgewiesene Änderung | der Schritt Versuche verbraucht; die Regel nur nach dem Warten gilt; `EVALUATE_RULE` ausgenommen ist; O eine Rolle vergibt; eine Änderung vor dem Auslöser genügt; allein der Stand ohne die Stelle verglichen wird | `make test`, `make e2e-embedded` |
| Zehntens: Person verzögert den eigenen Entzug | der Schritt weiter wartet, früher entscheidet oder ohne Entzug endet; `sameValue` nicht zählt; allein Beiträge am Vermerk zählen; die Frist an `stepDeferrals` hängt oder nach einem Versuch neu beginnt | `make test`, `make e2e-embedded` |
| Zehntens: Dritter löst einen fremden Entzug aus | verlangt wird, dass U selbst geändert hat, oder der Grund im Audit fehlt | `make test`, `make e2e-embedded` |
| Elftens: genaues Ergebnis, keine fremde Änderung, Ausfall der Policy | die erste Änderung das Warten beendet; die Frist allein genügt; `POLICY_UNAVAILABLE` übergangen wird; eine eigene Schreibung als fremd zählt; der Stand des Eintrags eines Zwischenwerts statt seiner Beiträge zählt | `make test` |
| Zwölftens: Verbot; Bestand ohne Felder; Regelschritt im Zweifel | die Urheber der Beiträge fehlen; nur Beiträge des Vermerks zählen und nicht der offene Eintrag; ein fehlendes Feld als Stand 0 gilt; eine `decisionId` ohne Auswertung entsteht; O die Urheber von `k` aus der Ereignisversion statt aus dem neuesten Stand nimmt | `make test` |
| Speichervertrag und Upgrade | Felder oder ihr Fehlen nicht unverändert zurückkommen | `make contract-test`, `make integration-test` |

## Re-Evaluierungs-Trigger

- Ein Audit-Ereignis `PROCESS_STEP_SELECTION` trägt `REVOKED_IN_DOUBT`, und die Zuweisung wird danach von Hand wieder
  angelegt. Gibt es zu Instanz und Schritt den Logeintrag `RECALCULATION_PENDING`, ist die Frist zu prüfen, sonst die
  Regel zur abgewiesenen Berechnung.
- Die Werte des Backoffs in SPEC-166 ändern sich; an ihnen hängt die Frist.
- Das Lastenheft regelt neu, wann eine Verarbeitung im Zweifel entziehen darf.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | F-3 im [Review](../../reviews/2026-12-23-plan-start-gleicher-wert-warten-wiederholung-review.md); der Verweis verfällt mit seinem Ziel |
| 2026-12-23 | Neu gefasst: eine Regel für das unbestimmte Attribut, das Warten nur als Versuch davor | [Review](../../reviews/2026-12-23-adr-0167-ende-des-wartens-review.md); der Verweis verfällt mit seinem Ziel |
| 2026-12-23 | Nach der Nachschau: Beleg aus Stelle und Stand, Urheber jeder fremden Änderung, Teilablösung von ADR-0098 | derselbe Bericht, Nachschau F-7 bis F-11 |
| 2026-12-23 | Accepted durch den Operator, mit der Lesart, dass erneutes Speichern desselben pseudonymisierten Werts als Änderung zählt | „Entschiedene Frage“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
