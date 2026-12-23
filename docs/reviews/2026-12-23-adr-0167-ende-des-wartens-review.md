# Review-Report: ADR-0167, Ende des Wartens bei fremder Änderung — 2026-12-23

**Review-Art:** Design — geprüft gegen Lastenheft, Spezifikation und angenommene ADRs (Modul 10 §Drei Review-Arten).

**Gegenstand:** Zweig `plan-start`, Commit `5e6162e5c`: vorgeschlagene ADR mit Entwurf für die Spezifikation, Index.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

**Eingangs-Kontext:**

- [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) in der Fassung 0.118.0, im Folgenden
  „Buchstabe g“
- SPEC-004, SPEC-124, SPEC-166, SPEC-340 Nr. 7, SPEC-386 Nr. 6 und Nr. 9, SPEC-401 Nr. 4, SPEC-404, SPEC-454

Die Abläufe sind am Text hergeleitet, nicht ausgeführt; Code gibt es dazu noch nicht.

---

## Ergebnis

Die Richtung stimmt, und ein neues Recht entsteht nicht. Die Zusage, dass die Person ihren Entzug nicht über die Frist
hinaus aufhält, gilt aber noch nicht: Zwei Wege führen daran vorbei (F-1, F-2).

## Findings

| ID | Kategorie | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-1 | HIGH | Die Aufgabe des Vermerks wartet auf Zwischenwerte. Hält U einen Zwischenwert in Berechnung, ohne dass er sich ändert, entsteht kein Beitrag am Vermerk, und die Ausnahme greift nie | [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) „Kontext“; SPEC-386 Nr. 9 a), „Grenze“ und (3) | Entscheidung Nr. 1; Entwurf zu SPEC-401 | Aufschub ohne Beitrag am Vermerk |
| F-2 | HIGH | Ist die Aufgabe fertig und K weiter unbestimmt, wartet der Schritt nicht. Dass N dann keinen Befehl ergibt und kein Versuch zählt, sagt der Entwurf allein für das Fristende. Sonst verbraucht der Schritt seine Versuche und endet mit `FAILED`; die Rolle bleibt | [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) „Verglichene Alternativen“, vierte Zeile; SPEC-340 Nr. 7 a) | Entscheidung Nr. 4; Entwurf zu SPEC-401 und SPEC-124 | Regel gilt nur für einen von zwei Ausgängen |
| F-3 | MEDIUM | Die Frist zählt `stepDeferrals`, nicht die Zeit seit Beginn des Wartens auf den Vermerk. Nach einem langen Ausfall oder langem Warten auf gewöhnliche Aufträge ist sie schon abgelaufen; dann genügt eine einzige fremde Änderung bis zum nächsten Durchlauf | Entscheidung Nr. 1 und Nr. 3 | Entwurf zu SPEC-124 | Frist beginnt vor ihrem Anlass |
| F-4 | MEDIUM | Der Entwurf für SPEC-401 Nr. 4 h) enthält fünf der Pflichtfälle nicht, die nur in der Fitness Function stehen | [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) „Fitness Function“ | Entwurf zu SPEC-401 Nr. 4 h) | Neue Zusage ohne Pflichtfall in der Spezifikation |
| F-5 | MEDIUM | Die Lesart von Buchstabe g stützt sich auf das Aufhalten der Feststellung. Davon steht dort nichts. Der Wortlaut trägt die Entscheidung aus einem anderen Grund, beim Schreiben desselben Werts nur knapp | Buchstabe g | „Prüfung gegen das Lastenheft“ | Begründung trifft den Wortlaut nicht |
| F-6 | LOW | Ob der Schritt wartet, zeigt sich erst nach dem Lesen; den Rechtezähler erhöht eine Transaktion aber als erste Anweisung. Der Entwurf nennt den nötigen Neubeginn nicht | SPEC-386 Nr. 6 | Entwurf zu SPEC-386 Nr. 6 | Sperrfolge nicht genannt |

### Ablauf zu F-1

K wird aus `s` und dem Zwischenwert M berechnet, M ist „ja“, solange X über 0 liegt. Der Prozess beendet eine Rolle von
U, wenn K „nein“ ergibt. U darf X ändern.

1. Der Prozess schreibt `s`. Am Vermerk von K steht noch der abgelöste Beitrag von U an `s`;
   die Stelle X führt er nicht.
2. U schreibt X laufend, abwechselnd 1 und 2. Jede Änderung legt einen Auftrag für M an, M bleibt „ja“.
3. Läuft die Aufgabe des Vermerks, während ein solcher Auftrag oder ein offener Eintrag ohne Aufträge besteht, geht sie
   nach SPEC-386 Nr. 9 a) (3) zurück nach `PENDING`.
4. X ändert M nicht, also ist die Änderung nach der „Grenze“ in SPEC-386 Nr. 9 a) kein Beitrag. Kein Beitrag ist jünger
   als `deferralRevision`, und der Schritt wartet weiter.

U muss bei jedem Lauf der Aufgabe einen offenen Auftrag treffen. Das gelingt nicht sicher, wird aber mit vielen
Schreibungen oder bei Zustellung über einen Broker wahrscheinlich. Eine zeitliche Schranke gibt es nicht.

**Richtung:** Geht die Aufgabe wegen eines Zwischenwerts zurück nach `PENDING`, hält sie die höchste `revision` der
Einträge fest, die ihn offen halten; auch diese zählt als jüngere fremde Änderung. Ein Blick des Schritts auf die gerade
offenen Einträge genügt nicht, denn sie können bei seinem Durchlauf schon erledigt sein. Pflichtfall: U ändert vor
jedem Lauf X, M bleibt gleich; rot, wenn allein Beiträge am Vermerk zählen.

### Ablauf zu F-2

1. K trägt einen Vermerk, der Schritt wartet. U ändert eine Angabe, die in K eingeht, so, dass K ihr nützte.
2. Die Berechnung weist den Vorteil ab: Der Beitrag von U ist `rejected`, K bleibt unbestimmt, die Aufgabe ist
   `COMPLETED`.
3. Der nächste Durchlauf hat nichts mehr abzuwarten. N liest das unbestimmte K, und die Auswertung scheitert mit
   `EVALUATION_BASIS_DORMANT`. Das zählt als Versuch, setzt `stepDeferrals` auf 0 und entfernt `deferralRevision`.
4. Nach der Höchstzahl der Versuche endet die Instanz mit `FAILED`. Die Rolle bleibt, mit einer einzigen Änderung.

Schreibt U zwischendurch wieder, beginnt außerdem die Frist jedes Mal neu.

**Richtung:** Nr. 4 gilt immer, wenn K unbestimmt ist und eine fremde Änderung feststeht, nicht allein am Fristende.
N ergibt dann keinen Befehl, es zählt kein Versuch, und O entscheidet nach (5). Pflichtfall: Vermerk mit abgewiesenem
Beitrag von U, keine Aufgabe offen; rot, wenn der Schritt Versuche verbraucht.

### Zu F-4: fehlende Pflichtfälle

- Eine Änderung nach Beginn des Wartens, die Aufgabe wird vor der Frist fertig: Das berechnete Ergebnis wirkt.
- Eine Änderung allein vor Beginn des Wartens: Der Schritt wartet weiter.
- Als nächster Befehl kommt allein eine Zuweisung in Betracht: `FAILED`, keine Rolle.
- Eine Angabe, deren Änderung den Rechtezähler nicht erhöht, zählt als jünger.
- `deferralRevision` fehlt im Bestand: Der nächste wartende Durchlauf setzt es, Fehlen ist nicht 0.

Zu jedem gehört die rote Mutation, die die Fitness Function schon nennt.

## Antworten auf die Fragen

**1. Umgehung.**

| Weg | Ergebnis |
|---|---|
| Änderung kurz vor dem Warten | hält nicht auf: Sie zählt nicht, aber ihre Neuberechnung wird fertig; jede weitere zählt |
| Neustart der Anwendung | hält nicht auf: Feld und Zähler stehen an der Instanz |
| Neuer Schritt, Wegwechsel, Folgeinstanz | je Schritt eine neue Frist; ihre Zahl ist durch Definition und Rückwechselgrenze begrenzt |
| Gescheiterter Versuch zwischen zwei Wartezeiten | führt vorbei (F-2) |
| Quelle ohne Beitrag am Vermerk | führt vorbei (F-1) |
| Schreiben desselben pseudonymisierten Werts | hält nicht auf: Der Beitrag entsteht sofort und zählt |

**2. Neues Recht.** Keines gefunden. Liest N das Attribut, wirkt höchstens ein Entzug. Liest N es nicht, gilt
unverändert die Regel aus
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md).
Beendet der Entzug ein Verbot, zählen die Urheber aller Beiträge in der Prüfung auf
eigene Vorteile.

**3. Teilablösung.** Sie betrifft nur den genannten Satz. Einen Widerspruch zum Rest von
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
oder zu [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) und
[ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) habe ich nicht
gefunden. Zu den Pflichtfällen siehe F-4.

**4. Preis und Aufwand.** Der zu weite Entzug bei nicht erreichbarer Policy ist nicht nötig. Endete der letzte Durchlauf
der Aufgabe mit `POLICY_UNAVAILABLE`, kann der Schritt weiter warten, wie er bei `POLICY_LIMIT_EXCEEDED` schon den
letzten Durchlauf betrachtet. Eine neue Lücke entsteht nicht, solange U den Ausfall nicht selbst herbeiführt: Jede
weitere Änderung legt eine neue Aufgabe ohne einen solchen Durchlauf an. Das ist eine Empfehlung, kein Finding.
Feld, Spalte, Upgrade und Erhöhung des Rechtezählers sind verhältnismäßig. Ohne Feld blieben die Belege nach SPEC-401
Nr. 4 a) (5); sie erkennen fremde Änderungen an verbundenen Objekten in der ersten Stunde nach dem Auslöser nicht und
bei manchen Regeln über Relationen nie. Ohne Erhöhung ließe sich eine Änderung mit gleichem Zählerstand nicht einordnen.

**5. Lesart.** Der Wortlaut in 0.118.0 trägt die Entscheidung, sobald ein anderer Wert geschrieben wurde: Nach dem
Auslöser wurde etwas geändert, das die Verarbeitung berücksichtigt, und was sie ohne diese Änderung ergeben hätte, lässt
sich nicht mehr feststellen, auch nicht durch längeres Warten. Dann darf sie entziehen. So sollte die ADR es begründen.
Beim Schreiben desselben Werts ist zweifelhaft, ob „etwas geändert“ ist. Diese Lesart muss die ADR dem Operator
ausdrücklich nennen; will er sie nicht tragen, braucht es dafür einen Satz im Lastenheft.

## Negativbefunde

- Backoff und Frist geprüft: neunter Durchlauf, nach rund achteinhalb Minuten, stimmt mit SPEC-166.
- „Die Instanz schreibt nicht, während sie wartet“ geprüft: Eine eigene Schreibung trägt auch bei später Verarbeitung
  die `revision` ihrer Transaktion und zählt nicht als jünger.
- Achtens in SPEC-401 Nr. 4 h) bleibt mit dem Entwurf gültig.
- Decken-Regel geprüft: Der Entwurf nennt weder ADR noch Slice.

## Zusammenfassung

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

## Verdikt

**Vorlagereif:** nein, wegen F-1 und F-2: Die ADR verspricht dem Operator eine Grenze, die beide Wege aufheben. F-3 bis
F-5 gehören in dieselbe Korrektur, halten die Vorlage allein aber nicht auf.

**Übergabe:** alle Findings an den Verfasser (Architect). Dieser Report ersetzt keine Verifikation.

---

# Nachschau zur Neufassung `7c2eabffa` — 2026-12-23

Einmalige Nachschau durch den Reviewer. Gegenstand sind die neu gefasste ADR und ihr Entwurf für die Spezifikation. Die
Abläufe sind am Text hergeleitet, nicht ausgeführt.

## Frühere Findings

| ID | Ergebnis | Begründung |
|---|---|---|
| F-1 | behoben, Rest vertretbar | Der offene Eintrag an der Quelle des Zwischenwerts belegt die Änderung. Um die Aufgabe des Vermerks aufzuhalten, muss bei jedem ihrer Läufe ein Auftrag für den Zwischenwert offen sein, und solange er offen ist, besteht auch der Eintrag. U müsste also jeden Lauf der Aufgabe treffen und zugleich jeden Durchlauf des Schritts verfehlen. Ein praktikabler Weg, den Entzug dauerhaft zu verhindern, ist das nicht, auch nicht über Relationen |
| F-2 | behoben | Punkt (7) gilt mit und ohne Warten. Ein Weg am Beleg vorbei steht in F-8 |
| F-3 | behoben | `blockWaits` zählt allein dieses Warten und beginnt nach einem Versuch nicht neu |
| F-4 | behoben | Die Fälle stehen im Entwurf; zu ergänzen sind die aus F-7 bis F-9 |
| F-5 | behoben | Die Begründung folgt jetzt dem Wortlaut; das Schreiben desselben Werts ist als Frage herausgestellt |
| F-6 | entfallen | Der Rechtezähler wird nicht mehr zusätzlich erhöht |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-7 | HIGH | Der offene Eintrag eines Zwischenwerts trägt die `revision` des Zurückschreibens, nicht die der Änderung dahinter. Eine eigene Schreibung oder eine Änderung vor dem Auslöser gilt so als fremd und danach geschehen; es wird im Zweifel entzogen, obwohl niemand etwas geändert hat | SPEC-386 Nr. 8 e); [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 5; Buchstabe g | Entwurf zu SPEC-401 Nr. 4 a) (5) | Beleg ordnet eine Änderung falsch zu |
| F-8 | HIGH | `ownRevisions` nennt auch Stände, die eine eigene Transaktion nur gelesen und nicht erhöht hat. Denselben Stand trägt dann die fremde Änderung davor, und sie gilt als eigene | SPEC-386 Nr. 6 | Entwurf zu SPEC-124 und SPEC-401 Nr. 4 a) (5) | Beleg ordnet eine Änderung falsch zu |
| F-9 | HIGH | Belegt allein ein offener Eintrag die fremde Änderung, fehlen deren Urheber in der Prüfung auf eigene Vorteile. Beendet der Entzug ein Verbot gegen sie, gewinnen sie ein Recht | Buchstabe g; Entscheidung Nr. 5 | Entwurf zu SPEC-401 Nr. 4 a) (7) | Urheber einer Wirkung fehlen |
| F-10 | HIGH | O wirkt jetzt auch, ohne dass eine hinzugekommene Identität betroffen ist, und ein Fehler von N nimmt nicht mehr den regulären Fehlerweg. Das ändert [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 3 und Nr. 5; `Supersedes` nennt sie nicht | AGENTS.md §3.5 | Kopf der ADR | Teilablösung unvollständig |
| F-11 | LOW | Hält `EVALUATE_RULE` im Zweifel ein Regelresultat fest, gab es keine Auswertung mit bestimmtem Ergebnis. Was `decisionId` und Beleg dann nennen, fehlt. Unter den anzugleichenden Stellen fehlt SPEC-340 Nr. 7 a) | SPEC-462 Nr. 3; SPEC-441 Nr. 4 f) | Entwurf zu Punkt (7) | Nachzug unvollständig |

F-7 und F-8 sind dieselbe Klasse. Die Korrektur muss deshalb jede Herkunft einer `revision` abdecken: Beitrag am
Vermerk, offener Eintrag einer nicht berechneten Eingabe, offener Eintrag eines Zwischenwerts, je bei erhöhender und bei
geteilter Sperre.

### Ablauf zu F-7

1. Der Prozess schreibt `s` mit Stand 11; `ownRevisions` nennt die Anlage mit 10 und die Schreibung mit 11.
2. Die Neuberechnung ändert daraus den Zwischenwert M und erhöht den Zähler auf 12. Der offene Eintrag zu M trägt 12,
   in seinen `contributions` steht `s` mit 11.
3. Der Auftrag für K geht in `QUARANTINED`; der Eintrag zu M bleibt damit offen, und der Schritt wartet nicht.
4. 12 ist höher als 10 und steht nicht in der Liste, also gilt eine fremde Änderung als festgestellt. Ist K unbestimmt,
   endet die Rolle im Zweifel.

**Richtung:** Bei einem Eintrag mit `contributions` zählen allein diese, nicht seine eigene `revision`.

### Ablauf zu F-8

1. Die Instanz entsteht bei Stand 10 und schreibt `s` mit Stand 11, einem Eingang von K. K wird auf O „nein“.
2. U ändert x mit Stand 12; die Berechnung weist den Vorteil ab, und K bleibt unbestimmt.
3. Der nächste Schritt schreibt eine Notiz, die für keine Berechtigung zählt. Er sperrt den Zähler geteilt und hält 12
   fest.
4. Der Beitrag von U trägt 12, gilt also als eigen. Liegt x an einem verbundenen Objekt, fehlt in der ersten Stunde auch
   der andere Beleg: Der Versuch scheitert, am Ende steht `FAILED`, und die Rolle bleibt.

**Richtung:** Die Liste nennt je eigener Schreibung Stelle und Stand; eigen ist allein, was in beidem übereinstimmt.
Das trennt auch eine eigene Relation von einer fremden.

### Ablauf zu F-9

1. V trägt eine Rolle mit einem Verbot, das V trifft. Der Prozess beendet sie, wenn K „nein“ ergibt.
2. V schreibt laufend X, die Quelle des Zwischenwerts M; M bleibt gleich. Am Vermerk von K entsteht kein Beitrag.
3. Nach der Frist belegt der offene Eintrag zu X die fremde Änderung, und die Rolle endet im Zweifel. Damit entfällt
   das Verbot.
4. Geprüft wird mit den Urhebern von O, N und den Beiträgen des Vermerks. V ist nicht darunter.

**Richtung:** Für d) und für hinzugekommene Identitäten zählen die Urheber jeder Änderung, die nach (5) als fremd
festgestellt ist, gleich aus welchem Beleg.

## Antworten auf die Fragen

1. **F-1, Rest:** vertretbar, siehe oben. Zur dritten hingenommenen Bedrohung: Zwischen Auslöser und Anlage liegt nur
   mit einem Messaging-Adapter Zeit; ohne ihn entsteht die Instanz in derselben Transaktion. Mit ihm kann eine einzige
   Änderung in diesem Fenster den Entzug abwenden, wenn sie ein verbundenes Objekt trifft und der Prozess selbst einen
   Eingang von K schreibt. Das ist eng und hinnehmbar, die ADR sollte diese Folge aber so benennen.
2. **`ownRevisions`:** Activities und Wiederanlauf sind in Ordnung. Befehle einer Activity gehören zur Transaktion des
   Schritts, und eine Wiederholung mit gleicher `commandId` wirkt nicht neu. Falsch zugeordnet wird nach F-7 und F-8.
3. **`EVALUATE_RULE`:** kein Widerspruch in der Sache. O rechnet mit einem bestimmten Wert oder entzieht nur im Zweifel;
   aus dem unbestimmten Wert entsteht weiter nichts Gewährendes. Offen ist allein F-11.
4. **Kein neues Recht:** bis auf F-9. Der falsche Entzug durch Dritte ist begrenzt: Trägt O den Wert der
   Ereignisversion, ist der Entzug das Ergebnis der sofortigen Verarbeitung; im Zweifel geht das Warten voraus, soweit
   eine Aufgabe zu einer eigenen Schreibung aussteht.
5. **Teilablösung:** gegenüber
   [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) eng und richtig,
   gegenüber [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) unvollständig (F-10).
   Dass F-2 schon eine Lücke der geltenden Regeln ist, trifft zu. In der Liste der Slices fehlen
   slice-627, der das Warten auf die Aufgabe des Vermerks baut (W1 bis W3), und slice-617, der die Instanz bei
   Anlage und Schreibung ergänzt.
6. **Pflichtfälle:** Jede Entscheidung hat einen Fall mit roter Mutation. Hinzu kommen F-7 in elftens (eigene Schreibung
   über einen Zwischenwert; rot, wenn die `revision` des Eintrags zählt), F-8 in neuntens (eigene Schreibung ohne
   Erhöhung nach der Änderung von U; rot, wenn allein der Stand verglichen wird) und F-9 in zwölftens (Beleg allein über
   einen offenen Eintrag; rot, wenn nur Beiträge des Vermerks zählen).

## Verdikt der Nachschau

**Vorlagereif:** nein, noch nicht, wegen F-7 bis F-10. Der Ansatz trägt und bleibt. Zu ändern sind der Vergleich in
SPEC-401 Nr. 4 a) (5) samt Form von `ownRevisions`, die Urheber in Punkt (7), der Kopf der ADR und drei Pflichtfälle.
Folgt die Korrektur den genannten Richtungen, genügt ein Fix-Nachweis des Verfassers ohne weitere Nachschau.

---

# Fix-Nachweis des Verfassers — 2026-12-23

Vom Architect, am Text der ADR; ausgeführt ist nichts.

| ID | Behebung | Stelle | Pflichtfall und rote Mutation |
|---|---|---|---|
| F-7 | Hat ein offener Eintrag `contributions`, zählen allein diese. Der Eintrag eines berechneten Attributs ohne sie belegt nichts | Entscheidung Nr. 3; Entwurf zu SPEC-401 Nr. 4 a) (5) | elftens; rot, wenn der Stand des Eintrags zählt |
| F-8 | `startRevision` und `ownWrites` mit Stelle und Stand ersetzen `ownRevisions`; eigen ist allein, was in beidem übereinstimmt | Entscheidung Nr. 3; Entwurf zu SPEC-124 | neuntens; rot, wenn allein der Stand verglichen wird |
| F-9 | Beim Entzug im Zweifel zählen die Urheber jeder als fremd festgestellten Änderung, gleich aus welchem Beleg, auch als hinzugekommen | Entscheidung Nr. 5; Entwurf zu Punkt (7) | zwölftens; rot, wenn nur Beiträge des Vermerks zählen |
| F-10 | `Supersedes` nennt Nr. 3 und Nr. 5 von [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), allein für ein auf N unbestimmtes Attribut mit Entzug aus O; Index nachgezogen | Kopf der ADR; Index | keiner nötig |
| F-11 | Steht der Wert auf O fest, gilt die `decisionId` der Auswertung auf O. Im Zweifel fehlt sie, die Belege nennen `NOT_EVALUATED`, das Audit den Grund. SPEC-340 Nr. 7 a) steht unter den Stellen | Entscheidung Nr. 4; Entwurf zu Punkt (7) | zwölftens; rot, wenn eine `decisionId` ohne Auswertung entsteht |

Die dritte hingenommene Bedrohung nennt jetzt die Folge: Eine einzige Änderung zwischen Auslöser und Anlage kann den
Entzug abwenden, allein mit Messaging-Adapter, an einem verbundenen Objekt und bei eigener Schreibung eines Eingangs.

**Auslegung zu F-9:** Steht der Wert auf O fest, zählen für die Prüfung weiter allein die Urheber von O. Der Entzug
tritt dann auch ohne die fremde Änderung ein.

---

# Nachtrag des Reviewers zur Auslegung zu F-9 (`e88bd9821`) — 2026-12-23

Die Regel hält, ihre Begründung nicht: Hat ein Dritter K auf „ja“ gebracht, träte der Entzug ohne Vs Änderung nicht ein;
V gewinnt trotzdem nichts, weil die Berechnung, die K wegen V unbestimmt setzt, V in die Urhebermenge von K aufnimmt
(SPEC-004 j)), O diese Menge im neuesten Stand liest (SPEC-402 Nr. 7 d)) und die Prüfung den Entzug deshalb abweist.
**Vorlagereif:** ja; den Begründungssatz in Entscheidung Nr. 5 vor der Annahme entsprechend ersetzen.

---

# Fix-Nachweis des Verfassers zum Nachtrag — 2026-12-23

Der Begründungssatz in Entscheidung Nr. 5 ist ersetzt: Wer das Attribut unbestimmt gemacht hat, gehört zu den Urhebern
von O, denn O liest die Urhebermenge im neuesten Stand. Er ersetzt auch die „Auslegung zu F-9“ im vorigen Nachweis. Der
Ablauf steht als weiterer Fall in zwölftens; rot, wenn O die Urheber aus der Ereignisversion nimmt.

---

# Gegenlesen der Eintragung `6d3e92e79` und `5f6f7a991` — 2026-12-23

Durch den Reviewer, am Text. Die fünf Absätze des Entwurfs stehen bis auf Zeilenumbrüche wortgleich in der
Spezifikation (verglichen). Gelesen sind die zusätzlich geänderten Sätze, die Verweise, die Statuszeilen und der Index.

| ID | Kategorie | Befund | Stelle | Wortlaut |
|---|---|---|---|---|
| F-12 | MEDIUM | Punkt (6) nimmt Instanzen ohne `originalState` nur von (1) bis (5) aus. Wörtlich gilt (7) für sie, und O könnte nach einer eigenen Schreibung aus einem überholten Wert entziehen. Gewollt ist nach der ADR vom Beleg, Nr. 7, die bisherige Regel | SPEC-401 Nr. 4 a) (6) | „und (1) bis (5) und (7) gelten für sie nicht; liest N ein unbestimmtes Attribut, scheitert der Versuch nach SPEC-340 Nr. 3 d).“ |
| F-13 | LOW | „Führt O dort zu keinem Entzug, ist das ein gescheiterter Versuch“ widerspricht (7): Ist das Attribut auf O offen und kommt kein Entzug in Betracht, endet die Instanz sofort nach g), ohne gezählten Versuch | SPEC-401 Nr. 4 a) (4), „Grenze“ | „Liest N das Attribut dann unbestimmt, gilt (7). Scheitert der Versuch danach, endet die Instanz mit erschöpften Versuchen sichtbar mit `FAILED`, ohne dass ein Recht entsteht, und ein Entzug bleibt aus.“ |
| F-14 | LOW | Die Statuszeile von [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) nennt jetzt eine von drei Teilablösungen und wirkt dadurch vollständig | Kopf der ADR | „Accepted, teils abgelöst durch [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) (Nr. 6, Eindeutigkeit der Folgeinstanz), [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (Nr. 2 und Nr. 7) und [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) (Nr. 3 und Nr. 5, allein bei einem unbestimmten Attribut auf N und einem Entzug aus O)“, mit Links |

Die übrigen geänderten Sätze und Verweise stimmen mit der ADR und untereinander überein. In beiden abgelösten ADRs ist
allein die Statuszeile geändert, eng auf die abgelösten Punkte. Dass ältere Teilablösungen nur im Index stehen, ist
zulässig: Die Kante trägt `Supersedes` der neuen ADR, und der Index nennt alle drei.

**Merge-reif:** ja. F-12 gehört vor den Bau von Punkt (7), am besten noch in diesen Merge; eine weitere Nachschau
braucht keiner der drei Wortlaute.

---

# Fix-Nachweis des Verfassers zum Gegenlesen — 2026-12-23

| ID | Ausgang |
|---|---|
| F-12 | Wortlaut in SPEC-401 Nr. 4 a) (6) übernommen, `bc2332c02` |
| F-13 | Wortlaut in SPEC-401 Nr. 4 a) (4) „Grenze“ übernommen, `bc2332c02` |
| F-14 | Statuszeile von [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) nennt alle drei Teilablösungen mit Links, im Commit dieses Nachweises |

---

# Gegenlesen von `fad2044b5` und `c487c26a6` — 2026-12-23

Durch den Reviewer, am Text. Gelesen sind die geänderten Sätze in SPEC-123 und SPEC-401 Nr. 4, dazu SPEC-401 Nr. 4 a)
(4) bis (6) und c) bis h), SPEC-462, die ADRs und der Plan slice-651.

**1. `UNDETERMINED_ATTRIBUTE` ist eine technische Festlegung, keine neue Entscheidung.**
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 8 verlangt den Grund im Audit und
überlässt der Spezifikation die Feldform. Die Wahl selbst hat
[ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) entschieden.

- Kein vorhandener Wert passt: `FOREIGN_CHANGE` steht für eine Wahl zwischen zwei Befehlen, hier ergibt N keinen.
  `OWN_ADVANTAGE_FALLBACK` verlangt eine Abweisung von N, `RETURN_LIMIT` einen gesperrten N-Zweig, `REVOKED_IN_DOUBT`
  ein offenes Attribut auf O.
- Der Vorrang ist eindeutig: `REVOKED_IN_DOUBT`, dann `ADDED_IDENTITY` bei betroffener hinzugekommener Identität, dann
  `UNDETERMINED_ATTRIBUTE`, dann die übrigen. `PROVENANCE_MISSING` steht allein mit `REJECTED` und ohne Kandidat und
  trifft damit nie zusammen.
- Leser der geschlossenen Liste sind SPEC-123, `AuditProcessSelection.kt` und der Signaturstand der Ports. slice-651
  führt die beiden letzten in §3, dazu die Anwenderdokumentation. Weitere Aufzählungen gibt es nicht.

**2. Der nächste Befehl hinter Warteschritten folgt aus der Zusage.**
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) spricht von der nächsten Wirkung; ein
Warteschritt ist keine. Kein Widerspruch zu (4) bis (6): (4) entscheidet vorher über das Warten auf die Berechnung, (5)
zählt wörtlich ebenso, und (6) nimmt Bestandsinstanzen aus. Kein Widerspruch zu SPEC-462 und
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 4: Der Commit setzt allein den Weg
fest, der Warteschritt läuft mit seinem Zeitlimit, und kein Ereignis wird vorweggenommen. Ein `BRANCH` liest allein
Regelresultate, der Weg auf O hängt also nicht vom Ausgang des Wartens ab.

**3. Neuntens deckt beides, V3 und V10 im Kern auch.** Die Lücken stehen in F-15 und F-16.

| ID | Kategorie | Befund | Stelle | Wortlaut |
|---|---|---|---|---|
| F-15 | LOW | Die Trägertabelle ordnet die beiden neuen Teile von neuntens keiner Zelle zu | slice-651 §1, erste Zeile „neuntens“ | Teil: „neuntens: nichts geschrieben, Entzug aus der Ereignisversion, mit und ohne `EVALUATE_RULE`, auch hinter einem Warteschritt; Grund im Audit; dazu allein eine Zuweisung“. Träger: „dieser Slice, V1 bis V4, V10“ |
| F-16 | LOW | V3 belegt den Warteschritt sicher nur am fälligen Befehl: Ob die weitere Regel `k` liest, sagt die Zelle nicht. Dann bliebe ein Bau grün, der am `EVALUATE_RULE` den Entzug hinter dem Warteschritt nicht sieht. Auch der Vorrang vor `BRANCH_CHANGE` hat keine Mutation | slice-651 §3, V3 | Klasse: „N führte wegen der Änderung eines nicht betroffenen Dritten zu einem anderen Zweig, dann wird `k` unbestimmt; O führt über `BRANCH`, eine weitere Regel, die ebenfalls `k` liest, und einen Warteschritt zum Entzug“. Erwartung, Zusatz: „; das Audit des Wegwechsels nennt `UNDETERMINED_ATTRIBUTE` und `branchStepId`“. Mutation, Zusatz: „; am `EVALUATE_RULE` beendet er sie; `BRANCH_CHANGE` verdrängt den Grund“ |
| F-17 | LOW | Offen lässt der Satz, was bei einer Activity oder einem `EMIT_EVENT` vor dem Entzug gilt. Beide sind selbst Wirkungen; „nächste Wirkung“ ist dann nicht der Entzug | SPEC-401 Nr. 4 a) (7) | nach „wie beim Entzug im Zweifel“: „, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`“ |

F-15 bis F-17 blockieren nicht. F-17 legt fest, was der Text bei enger Lesart schon sagt; er gilt für (5) ebenso.

**Merge-reif:** ja. Kein Widerspruch zu ADR oder Lastenheft, kein Verstoß gegen die Decken-Regel, und jede neue
Zusage hat ihre Prüfform. Eine weitere Nachschau braucht keiner der Wortlaute.

---

# Fix-Nachweis des Planners zu F-15 bis F-17 — 2026-12-23

| ID | Ausgang |
|---|---|
| F-15 | Teil und Träger wortgleich in der Trägertabelle, §1 von slice-651, `304c66062` |
| F-16 | Klasse, Erwartung und Mutation wortgleich in V3, §3 von slice-651, `304c66062` |
| F-17 | Wortlaut in SPEC-401 Nr. 4 a) (7) übernommen, `0fddd2ca7`; die Historie nennt ihn. Über den Wortlaut hinaus ergänzt: Zelle V4 von slice-651 prüft ihn, `304c66062` |
