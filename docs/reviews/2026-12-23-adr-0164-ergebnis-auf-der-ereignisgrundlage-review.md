# Review-Report: ADR-0164, neuer Ansatz — 2026-12-23

**Review-Art:** Design — geprüft gegen Lastenheft, Spezifikation und angenommene ADRs (Modul 10 §Drei Review-Arten).

**Gegenstand:** Zweig `spec-beleg`, Commit `1718a7efe`, Basis `8e8e14c2b`: vorgeschlagene ADR, Rechenmodell, Index und
Spezifikationsentwurf. Volles Review; der erste Report mit F-1 bis F-6 gilt den verworfenen Fassungen.

**Skill:** `.harness/skills/reviewer.md` @ Version 15 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

**Eingangs-Kontext:**

- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md); die Vorschläge 0162 und 0163 und der
  Entwurf auf `spec-vermerk`, je auf ihrem Zweig
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), im Folgenden „Buchstabe g“
- SPEC-004, SPEC-124, SPEC-401, SPEC-402, SPEC-440, SPEC-441, SPEC-454, SPEC-457, SPEC-460, SPEC-462

Die Abläufe sind am Text hergeleitet. Ausgeführt ist allein das Rechenmodell; Produkttests liefen nicht.

---

## Ergebnis

Der Ansatz trägt: Für direkt gelesene Positionen sind F-4, F-5 und „N ändert nichts“ in beide Richtungen geschlossen.
Zwei Befunde halten die Vorlage auf: Über ein berechnetes Attribut geht der Urheber wieder verloren (F-7), und der Halt
lässt eine Person den eigenen Entzug abwenden (F-8).

## Findings

| ID | Kategorie | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-7 | HIGH | Liest O ein berechnetes Attribut, das von einer selbst geschriebenen Position abhängt, zählen die Urheber aus deren Eintrag nicht. U erhält eine Rolle aus der eigenen Angabe | Buchstabe g; SPEC-402 Nr. 7 d) | SPEC-401 Nr. 4 a) (3) und (5); ADR Nr. 3 und 5 | Urheber einer übernommenen Wirkung fehlen (wie F-4) |
| F-8 | HIGH | Eine offene Position beendet die Instanz mit `FAILED`, sobald die betroffene Person selbst etwas geändert hat. Damit wendet sie einen Entzug ab, der bei sofortiger Verarbeitung eintritt | Buchstabe g; SPEC-401 Nr. 4 h), erster Gegenfall | SPEC-401 Nr. 4 a) (4) und (5); ADR Nr. 4 und „Spürbare Einschränkung“ | Entzug hängt vom Zeitpunkt ab |
| F-9 | MEDIUM | Kopiert ein Schritt eine Position, die O selbst über eine Fundstelle trägt, wird die Kopie offen, obwohl nichts gerechnet wurde. Die ADR nennt den Halt nur für gerechnete Werte | ADR „Spürbare Einschränkung“ | SPEC-401 Nr. 4 a) (2) | Benannte Grenze ist zu eng |
| F-10 | MEDIUM | Für `UPDATE_OBJECT` aus einer Activity ist nichts Passendes festgelegt: „Beide Kandidaten sind dafür schon ausgewertet“ trifft dort nicht zu, und die Bestandsregel kennt nur Befehle der Definition | SPEC-401 Nr. 3 b) und 4 | SPEC-401 Nr. 4 a) (1) und (6) | Zusage ohne Fall |
| F-11 | LOW | Nachzug unvollständig: `originalState[].causes` fehlt in der Liste der Träger (SPEC-402, Punkt „Felder“); der Index nennt die Teilablösung nicht; SPEC-454 Nr. 11 sagt nicht, wann die Spalte entsteht | SPEC-402, SPEC-454 Nr. 11, ADR-Index | wie genannt | Unvollständiger Nachzug |

### Ablauf zu F-7

X ist die Identität von U. `k` ist berechnet: `k = "voll"`, wenn `c = "ja"`, sonst „leer“. Der Prozess:

- R0 liest `h`. Bei „links“ folgt R1, sonst gleich S. Auf R1 folgt ebenfalls S, ohne `BRANCH` auf R1.
- R1 trifft zu, wenn `b = "x"`. S schreibt `c = if(coalesce(result(R1), true), "ja", "nein")`.
- Danach liest R2 `h2`. Bei „frei“ vergibt der Prozess eine Rolle an X, wenn `k = "voll"`. Sonst liest er `g` und
  endet.

1. U setzt `b = "x"`. T löst aus; `h = "links"`, `h2 = "frei"`, `c = "nein"`. P setzt `h = "rechts"`.
2. S: O und N ergeben „ja“, N wirkt. Der Eintrag zu `c` nennt U. Am Objekt steht U nicht bei `c`.
3. Die Neuberechnung läuft durch. `k` wird „voll“ und erhält die Urheber des Auftrags und von `c`, also T und P.
4. P setzt `h2 = "gesperrt"`, U setzt `g`. U ist hinzugekommen, also wirkt O.
5. O hat an `c` denselben Wert wie das Objekt und übernimmt `k = "voll"` nach (5). Gelesen wird `k`, nicht `c`. `k` hat
   keinen Eintrag, und die Urheber aus dem Eintrag zu `c` zählen nur, wenn O `c` liest. U fehlt und erhält die Rolle.

Auch der Wegwechsel hilft nicht: Er führt O über R1 noch einmal zu S. Dort ändert sich nichts, es entsteht kein
Ereignis und keine Neuberechnung, und U kommt nicht an `k`.

### Ablauf zu F-8

X ist die Identität von U und trägt die Rolle. S schreibt `c = max(Pfadwert, s)`. Danach gilt: Bei `g = "ausnahme"`
schreibt der Prozess eine Notiz an X, sonst beendet er bei `c >= 3` die Zuweisung.

1. Beim Auslöser ist `s = 3`, `g = "normal"`, der Pfadwert 1. P setzt `s = 5`. S schreibt 5; O ergibt 3, ohne
   Fundstelle.
2. U setzt `g = "ausnahme"`, bevor `END_ASSIGNMENT` ausgeführt ist.
3. N führt zur Notiz an X. O liest `g = "normal"` und dann das offene `c`. U ist hinzugekommen: `FAILED`.
4. Die gewöhnliche Instanz zum Ereignis von U findet „ausnahme“ vor und entzieht nichts. Die Rolle bleibt, bis jemand
   eingreift.

Bei sofortiger Verarbeitung endet die Zuweisung. Dass der Halt sichtbar ist, ändert daran nichts.

**Zweite Form, ohne Rechnung in S:** Der Entzug hängt an einem berechneten Attribut `k` aus `c`, und die Neuberechnung
steht noch aus. O ist nach (5) offen, und die Instanz endet ohne Wiederholung (SPEC-401 Nr. 4 g)). Wenig später wäre der
Wert da. Hier entscheidet allein, wie schnell der Worker war. Auch das nennt die ADR nicht als Einschränkung.

### Ablauf zu F-9

S1 schreibt `c` als Literal: O „nein“, N „ja“. S2 schreibt `d = c`. O ergibt „nein“. `d` trägt am Objekt „ja“; die
gelesene Position `c` trägt in der Version ihres Eintrags ebenfalls „ja“, denn dort steht der Wert von N. S2 enthält
kein Literal. Trug `d` nicht zufällig schon „nein“, ist es offen, obwohl die Fundstelle von `c` den Wert nennt.

## Antworten

1. **F-4, F-5, „N ändert nichts“:** Geschlossen für direkte Lesungen.
   - Relationspfade: geschlossen; der gemeinsame Lesestand behebt auch F-6. Eine spätere Änderung berührt den Eintrag
     nicht.
   - Mehrfaches Schreiben: geschlossen. Der letzte Eintrag bestimmt den Wert, alle Urheber zählen; ein späteres Literal
     schließt eine offene Position.
   - Berechnete Attribute: nicht geschlossen (F-7). Für den Wert selbst ist die Regel sicher.
   - Entzüge: kein stiller Ausfall mehr, aber F-8.
   - Bestand: geschlossen. Ohne vollständigen Nachweis entsteht aus O kein Recht; F-8 gilt auch dort.
2. **Rechenmodell:** Nachgefahren mit Python in einer Kopie: gleiche Summen, die Falltabelle stimmt Zeile für Zeile. Die
   Regel ist für den abgedeckten Teil richtig abgebildet. Eigene Gegenprobe: Zählt das Modell die Urheber des Eintrags
   nicht, meldet es 544 Fehler der Art „Recht aus eigener Angabe von U“; genau das geschieht bei F-7. Drei Grenzen:
   - Maßstab ist O selbst. Das Modell zeigt, dass die Fassung O richtig nachbildet, nicht, dass O das Richtige ist.
   - Halt zählt nicht als Fehler, auch wenn dabei ein Entzug ausbleibt. „0 Fehler“ sagt deshalb nichts zu F-8.
   - „0 Halt“ für den gespeicherten Wert gilt ohne berechnete Attribute und Pseudonyme. Mit ihnen hält auch er.
3. **Fundstelle:** Kein Befund.
   - Löschen und Tilgen: Die Stelle fehlt oder trägt „unbestimmt“, die Position wird offen. Alte Versionen entfallen
     nur mit dem Objekt oder dem Mandanten.
   - Pseudonyme und Schlüsselwechsel: Verglichen wird allein innerhalb derselben Position. Ohne 0163 gelten zwei
     Formen unter verschiedenen Schlüsseln als verschieden; das führt zu „offen“, nie zu einem falschen Wert.
   - Restore: Instanz und Versionen stammen aus derselben Sicherung; danach angewendete Löschungen wirken wie oben.
   - Verbot von Klartext und Pseudonym: nicht verletzt. Bei solchen Attributen nennt der Eintrag nur Versionen, kein
     Literal, und nichts gibt ihn aus. Der Satz der Prüfungstabelle, die Fundstelle könne das Literal andeuten,
     passt nicht zu Nr. 2 der Entscheidung.
4. **„Offen“ und `FAILED`:** siehe „Bewertung der Wahl A/B“.
5. **Ereignisstand:** Folgt aus Nr. 3 der abgelösten ADR und widerspricht Buchstabe g nicht. Die Rolle entstünde bei
   sofortiger Verarbeitung ebenso; die spätere Änderung von U lenkt nur die Wahl zurück auf dieses Ergebnis. Trug eine
   Angabe von U zum Ereignisstand bei, zählt U, sobald F-7 behoben ist. Entzieht die Definition auf dem aktuellen Stand,
   holt die Folgeinstanz das nach.
6. **Teilablösung:** Zulässig und im Repo üblich (0122, 0125, 0161). Bei der Annahme bekommt die abgelöste ADR
   im Status und im Index den Zusatz „teils abgelöst“. Spalte ohne Vorgabewert und ohne Nachtrag ist richtig; es fehlt
   der Satz, dass sie vor dem ersten Schritt des neuen Kerns besteht (F-11).
7. **Verträglichkeit:**
   - 0162: 0164 trägt ohne sie. F-7 besteht allein nach 0164 und darf nicht auf 0162 warten.
   - 0163: vereinbar. Textkonflikte beim Zusammenführen in SPEC-457 Nr. 5 a) und im Index; beide Aussagen gelten
     nebeneinander. Mit 0162 kollidieren allein Index und Historie.
   - `spec-vermerk`: kein Textkonflikt, kein Widerspruch. Ein Vermerk hält `k` „unbestimmt“; O übernimmt das wie N.

## Bewertung der Wahl A/B

A hält an, B speichert den Wert an der Instanz.

- **Das Lastenheft legt das Ergebnis fest, nicht den Weg.** Buchstabe g sagt, das Ergebnis hänge nicht davon ab, wann
  verarbeitet wird. Ausgenommen ist, ob „zu Lasten der betroffenen Person“ abgewiesen wird; hier bleibt ihr ein Recht.
  Die Anforderung zu Prozessen nennt keinen Halt als zulässigen Ausgang eines fälligen Entzugs.
- **A in der vorgelegten Form ist nicht frei wählbar.** Sie braucht zuerst eine geänderte Zusage im Lastenheft. Der
  Satz steht im Zusammenhang der dort aufgezählten Ausnahmen; liest der Operator ihn enger, gehört das ausdrücklich ins
  Lastenheft, denn die geltende Spezifikation folgt der weiten Lesart (SPEC-401 Nr. 4 h)).
- **B ist mit dem Lastenheft vereinbar, aber nicht vorgeschrieben.** Es braucht eigene Regeln für Löschen, Tilgen und
  Pseudonyme und löst zusätzlich das Verbot der Wertkopie in der abgelösten ADR ab.
- **B allein schließt F-8 nicht.** Die zweite Form mit dem berechneten Attribut bleibt.

Dem Operator bleibt also nicht „anhalten oder speichern“, sondern: das Lastenheft ändern oder einen Weg wählen, auf dem
der Entzug eintritt.

## Hinweise für den Bau

1. Liest S2 eine offene Position, braucht auch sein Eintrag eine Angabe: ohne Fundstelle, mit den bis dahin bekannten
   Urhebern. Ein Fall dafür fehlt.
2. Bei `NO_EFFECT` nennt `version` eine Version, die jemand anderes geschrieben hat. Nicht als eigene Version auswerten.
3. Schreibt ein älterer Programmstand die Instanz, darf `original_state` nicht verloren gehen; sonst gilt die
   Bestandsregel für neue Schritte.
4. Die Prüfung, ob ein auf O erreichbarer Befehl eine hinzugekommene Identität betrifft, läuft über die ganze restliche
   Definition. Ein Fall mit einem Befehl hinter einem Warteschritt gehört dazu.
5. Der Fall zu F-7 braucht eine abgeschlossene Neuberechnung und einen Leser, der nur `k` liest.

## Schnitt von slice-617

Der vorhandene Plan beschreibt noch das Kennzeichen im Feldbeleg und passt nicht mehr. Seine eigene Rückführung sagt:
Bei einer Schemaänderung geht der Speicherteil voraus. Sinnvoll sind vier Slices in dieser Reihenfolge:

| Slice | Inhalt | Warum einzeln |
|---|---|---|
| A | Gemeinsamer Lesestand beider Kandidaten | unabhängig von der Spalte, behebt F-6 allein |
| B | Feld, Spalte, Upgrade, Vertragsfall | ändert kein Verhalten; Schema und Port in einem Zug |
| C | Einträge bilden und für direkte Positionen verwenden, samt Urhebern, `NO_EFFECT` und mehrfachem Schreiben; berechnete Attribute und Bestand gelten bis D als offen | schließt F-4 und F-5; der Zwischenstand vergibt nichts zu Unrecht |
| D | Berechnete Attribute, Nachweis für den Bestand, Activity, Entzug nach der Entscheidung zu F-8 | hängt an F-7, F-8 und F-10 |

C und D fahren je `make e2e-embedded`; der konstruktive Nachweis gehört zu C.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zu viele Urheber an N | geprüft, ohne Befund: Der Eintrag zählt nur auf O |
| N ohne den nur auf O gelesenen Urheber | geprüft, ohne Befund: Der Wert von N hängt nicht an dessen Angabe |
| Folgeinstanz ohne Einträge | geprüft, ohne Befund: Sie beginnt auf dem gesperrten Stand |
| O erreicht den Schritt nicht oder nennt ein anderes Objekt | geprüft, ohne Befund |
| Nicht ausgeführter Befehl auf dem Weg von O vor S | geprüft, ohne Befund: Ein Wegwechsel führt ihn aus, bevor O später wirkt |
| Referenz-Richtung der Spezifikation | geprüft, ohne Befund: Sie nennt weder ADR noch Slice |

## Verdikt

**Merge-blockierend:** ja, wegen F-7 und F-8. **Vorlagereif:** nein. HIGH 2, MEDIUM 2, LOW 1, INFO 0.

**Finding-Klasse:** F-7 ist die Klasse von F-4 in einer neuen Stelle. Die Korrektur muss jede Größe abdecken, die O aus
einer selbst geschriebenen Position ableitet, nicht nur die Position selbst.

**Übergabe:** F-7 bis F-11 an den Architect, die Wahl zu F-8 danach an den Operator, der Schnitt an den Planner. Der
Report ersetzt keine Verifikation.

## Nachtrag: Nachschau an `2af38c0ae`

**Gegenstand:** Diff `5cedc8ba5..2af38c0ae` (ADR, Spezifikation, ADR-Index, `belege/0164`). **Datum:** 2026-12-23.
Blockierend ist hier nur ein konkreter Ablauf, der jemandem zu Unrecht ein Recht gibt oder schlechter ausgeht als die
bisherige Regel auf `main`. Gelesen sind Diff, ADR, Modell und die genannten Stellen der Spezifikation; das Modell lief
erneut. Produkttests liefen nicht.

### Ausgang der früheren Findings

| ID | Ausgang |
|---|---|
| F-7 | Der beschriebene Ablauf ist geschlossen: Liest O `k`, zählen auch die Urheber aus dem Eintrag zu `c`. Dieselbe Klasse bleibt an anderer Stelle offen, siehe F-12 |
| F-8 | geschlossen für kopierte, gerechnete und berechnete Werte, auch bei ausstehender Neuberechnung. Offen bleibt der Rest, siehe F-14 |
| F-9 | geschlossen: Instanzen ohne Liste behalten die bisherige Regel |
| F-10 | geschlossen: Eine von einer Activity geschriebene Position ist offen |
| F-11 | geschlossen. Im Index steht zwischen den Verweisen auf 0098 („Supersedes teils“) und 0135 ein Komma; ob 0135 mitgemeint ist, bleibt unklar |

### Neue Findings

| ID | Schwere | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-12 | HIGH | Berechnet ein Kandidat ein Attribut selbst, zählen nur die Urheber seiner Eingänge. Wer allein am gespeicherten Attribut oder an der offenen Neuberechnung steht, entfällt, vor allem wer das Regelpaket aktiviert hat | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-386 Nr. 8 b), SPEC-402 Nr. 9 b) | SPEC-401 Nr. 4 a) (4), SPEC-402 Nr. 7 e) | Urheber gehen bei abgeleiteten Werten verloren (wie F-4 und F-7) |
| F-13 | HIGH | O berechnet das Attribut mit dem heutigen Wert eines über eine Relation gelesenen Objekts. Bisher trug O den Wert der Ereignisversion. Die betroffene Person kann so den eigenen Entzug abwenden | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | SPEC-401 Nr. 4 a) (4), SPEC-457 Nr. 5 a) | O nimmt heutige Werte auf |
| F-14 | HIGH bei A, entfällt bei B | Die betroffene Person kann den Rest allein und gezielt herbeiführen und behält damit ihr Recht | SPEC-125 b), SPEC-383, SPEC-386 Nr. 4 | SPEC-401 Nr. 4 a) (5), ADR „Rest“ | Eigener Entzug abwendbar |
| F-15 | MEDIUM | Legt schon der zweite Bauschritt leere Listen an, ohne Einträge zu schreiben, verliert O nach dem dritten Schritt die Schreibungen dieser Instanzen | SPEC-401 Nr. 4 a) (6) | ADR „Konsequenzen“, Bauschritte | Zwischenstand |
| F-16 | LOW | „Rest“ verlangt, dass O und N Verschiedenes ergaben. Bei einer Activity ist die Position immer offen; dort genügt eine eigene Änderung der Person | SPEC-401 Nr. 4 a) (5) | ADR „Rest“ | Beschreibung zu eng |

#### Ablauf zu F-12

X ist die Identität von U. `k` wird aus `c` berechnet. Das Regelpaket zu `k` unterschreiben U und V; V hat keine
zugeordnete Identität. Deshalb entsteht keine Ausnahme nach SPEC-402 Nr. 9 b), und U zählt als auslösend.

1. T löst den Prozess aus. S schreibt `c = "ja"`. `k` ist nach der alten Regel „leer“.
2. Der neue Stand wird aktiviert. Nach ihm ergibt `c = "ja"` den Wert `k = "voll"`.
3. Ein späterer Schritt gibt X eine Rolle, wenn `k = "voll"`.

Auf `main` liest der Schritt das gespeicherte `k`. Nach der Neuberechnung steht U an dieser Position, und die Zuweisung
wird mit `OWN_ADVANTAGE_REJECTED` abgewiesen. Vor der Neuberechnung ist `k` noch „leer“. Neu berechnen O und N `k`
selbst nach dem aktiven Stand, in beiden Fällen „voll“, und tragen nur die Urheber von `c`, also T. **U erhält die
Rolle.** Steht die Neuberechnung noch aus, umgeht der Schritt außerdem ihre Prüfung, die den Wert unbestimmt gemacht
hätte. Das Modell zeigt das nicht: Es zählt die Urheber am gespeicherten `k` mit, die Spezifikation nicht.

#### Ablauf zu F-13

X ist die Identität von U, Y ein Objekt, das U ändern darf. `k = "entziehen"`, wenn `c = "ja"` und `Y.x = "hoch"`.

1. Beim Auslöser gilt `c = "ja"`, `Y.x = "hoch"`, also `k = "entziehen"`. S schreibt `c = "ja"`; der Eintrag entsteht
   auch ohne Änderung.
2. U setzt `Y.x = "niedrig"`. Die Neuberechnung schreibt `k = "nichts"`, mit U als Urheber.
3. Ein späterer Schritt beendet die Zuweisung von X, wenn `k = "entziehen"`.

Auf `main` ist U hinzugekommen, O wirkt mit `k` aus der Ereignisversion, und die Zuweisung endet. Neu berechnet auch O
`k` mit dem heutigen `Y.x`. O und N ergeben beide keinen Entzug. **U behält die Rolle durch die eigene Änderung.** Im
Modell hängt `k` nur an direkten Attributen; der Fall kommt dort nicht vor.

### Antworten auf die Fragen

**1. F-7, F-8 und Entzug bei anderen.** F-7 und F-8 sind in den beschriebenen Abläufen geschlossen. „N wirkt, wenn es
entzieht“ gibt niemandem ein neues Mittel gegen andere: N entzieht nur, was der aktuelle Stand ergibt, und jede fremde
Änderung löst ohnehin eine eigene Instanz aus, die auf diesem Stand beginnt. Hebt der Entzug ein Verbot zu Gunsten eines
Urhebers auf, weist die Prüfung ihn ab.

**2. Eigenes Auswerten.** O und N verwenden dieselbe Regelfassung, den aktiven Stand, und denselben Lesestand. Die
Grenzen für den Aufwand gelten. Berechnete Attribute sind nie pseudonymisiert, und ein bereits unbestimmter Wert bleibt
unbestimmt. Nicht gewahrt ist die Prüfung der Neuberechnung (F-12). Unbekannte Urheber gehen nicht verloren, soweit
dieselbe Änderung auch einen Eingang schreibt; `slice-582` berührt die Festlegung sonst nicht.

**3. Kann die Person den Rest selbst herbeiführen? Ja.** Löschen verlangt `object.delete` und dass keine Beziehung mehr
auf das Objekt zeigt; diese entfernt `relation.delete`. Beides kann das Berechtigungsmodell der Person für eigene
Objekte erlauben. Die Prüfung auf eigene Vorteile hält sie nicht auf: Sie fragt nach einem gewonnenen Recht oder einem
entfallenen Verbot, und ein behaltenes Recht ist keines von beiden. Auch die Fremdänderung, durch die O und N
auseinandergehen, kann von der Person selbst stammen, denn fremd heißt nur „nicht von dieser Instanz“. Bei einer
Activity braucht sie nicht einmal das Löschen (F-16).

**4. Die 1.948 Läufe.** Mit A nicht hinnehmbar. Dass `main` in 1.900 davon nur zufällig richtig entzieht, hilft nicht:
Die Person kann den schlechteren Ausgang gezielt wählen. Mit B entfallen alle 1.948.

**5. Eine ADR, vier Bauschritte.** Das trägt. Die Zwischenstände sind nach den Regeln nicht schlechter als `main`, wenn
die Liste erst mit dem Schritt beginnt, der Einträge schreibt (F-15). Bis zum vierten Schritt liest O berechnete
Attribute wie bisher aus der Ereignisversion; F-7 entsteht dabei nicht.

### Empfehlung: B, im Zweifel entziehen

B heißt hier: Ist O offen und könnte O je nach Wert der offenen Position entziehen, wirkt der Entzug; sonst bleibt es
beim Halt. Ich habe das an den 25.888 Halten des Modells nachgerechnet, in einer Wegwerfkopie:

| | A, anhalten | B, im Zweifel entziehen |
|---|---|---|
| Fälliger Entzug bleibt aus | 5.872 | 0 |
| davon schlechter als `main` | 1.948 | 0 |
| Entzug, den die sofortige Verarbeitung nicht ergäbe | 0 | 2.148, in 2.132 davon entzieht auch `main` |
| Halt | 25.888 | 17.868 |

- Bei A entscheidet die betroffene Person, ob sie ihr Recht behält. Bei B kann sie durch Löschen nichts gewinnen.
- Der Fehler von B trifft nur Personen, die selbst nachträglich etwas geändert haben, und lässt sich durch eine neue
  Zuweisung beheben. Ein Dritter, der das gelesene Objekt löschen darf, kann ihn dann allerdings auslösen; der Entzug
  braucht deshalb einen eigenen Grund im Audit.
- B gilt nur für `END_ASSIGNMENT` und `DELETE_RELATION`, deren Ziel ohne die offene Position feststeht. Ein
  `UPDATE_OBJECT`, das etwas einschränkt, endet weiter mit `FAILED`. Das gehört in ADR und Anwenderdokumentation.

**Der vorgeschlagene Satz für das Lastenheft** passt nicht zu B, und auch für A rate ich ab:

- „Niemand gewinnt daraus ein Recht“ stimmt wörtlich, verdeckt aber die Folge: Die Person behält ein Recht, das ihr
  entzogen werden müsste, und kann das selbst herbeiführen.
- Die bestehenden Ausnahmen in Buchstabe g gehen nur zu Lasten der betroffenen Person. Dieser Satz wäre die erste zu
  ihren Gunsten.

Auch B braucht einen Satz, denn das Ergebnis hängt dann ebenfalls vom Zeitpunkt ab. Sinngemäß: Nicht zugesagt ist, dass
ein Recht bestehen bleibt, wenn eine für die Entscheidung nötige Angabe inzwischen fehlt und die betroffene Person
danach selbst etwas geändert hat; im Zweifel wird entzogen. Über den Satz entscheidet der Betreiber.

### Hinweise für den Bau

1. Scheitert die eigene Berechnung im Schritt, etwa weil die Regel selbst fehlerhaft ist, fehlt ein Ausgang. Die ADR
   verlangt den Entzug auch bei einer Neuberechnung in Quarantäne; das gelingt nur, wenn die Berechnung im Schritt
   gelingt.
2. Ein Eintrag mit berechnetem Wert nennt seinen Regelstand. Ist dieser Stand später nicht mehr lesbar, sollte die
   Position offen sein; (5) nennt den Fall nicht.
3. Fälle zu F-12 und F-13 gehören in die Fitness Function und ins Modell: Regelpaket vom Begünstigten unterschrieben,
   und `k` mit einem Eingang über eine Relation.
4. Der Plan von `slice-617` beschreibt noch das Kennzeichen im Feldbeleg und braucht einen neuen Schnitt.

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Modell | erneut gelaufen: Alle Summen der README, 5.160.960 Läufe, 9.760 und 1.948 bestätigt |
| Entzug durch N gegen Dritte | geprüft, ohne Befund |
| Pseudonymisierte Werte im Eintrag | geprüft, ohne Befund |
| Folgeinstanz mit leerer Liste | geprüft, ohne Befund |
| Referenz-Richtung der Spezifikation | geprüft, ohne Befund |

### Verdikt der Nachschau

**Merge-blockierend:** ja, wegen F-12 und F-13, dazu F-14, solange A gilt. **Vorlagereif:** nein. HIGH 3, MEDIUM 1,
LOW 1, INFO 0.

**Finding-Klasse:** F-12 ist nach F-4 und F-7 das dritte Finding derselben Klasse. Verlangt ist die vollständige
Abdeckung: Für jeden Wert, den ein Kandidat selbst berechnet, zählen die Urheber aller Quellen, also der Eingänge, der
Einträge, der gespeicherten Position, der offenen Neuberechnung und der Aktivierung des verwendeten Stands.

**Übergabe:** F-12 bis F-16 an den Architect, die Wahl zwischen A und B mit dem Satz zum Lastenheft an den Betreiber.

## Zweiter Nachtrag: Nachschau an `6be70d639`

**Gegenstand:** Diff `44a0acb94..6be70d639` (ADR, Spezifikation, ADR-Index, `belege/0164`). **Datum:** 2026-12-23.
Blockierend ist nur ein konkreter Ablauf mit Recht zu Unrecht, gezieltem Missbrauch oder einem klar schlechteren Ausgang
als auf `main` im gewöhnlichen Betrieb. Das Modell lief erneut, dazu eigene Auszählungen in einer Wegwerfkopie.
Produkttests liefen nicht.

### Ausgang von F-12 bis F-16

| ID | Ausgang |
|---|---|
| F-12 | geschlossen: Kein Kandidat berechnet selbst, und der Schritt wartet auf den Aktivierungsauftrag. Zum Verhältnis zu ADR 0165 siehe Antwort 1 |
| F-13 | geschlossen: O trägt den Wert der Ereignisversion, sonst ist das Attribut offen |
| F-14 | für den nächsten Befehl geschlossen durch Fassung B; für spätere Befehle siehe F-18 |
| F-15 | geschlossen: Die Liste entsteht erst mit dem Bauschritt, der Einträge schreibt |
| F-16 | geschlossen: Die ADR beschreibt den Halt jetzt vollständig |

### Neue Findings

| ID | Schwere | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-17 | HIGH | Der Entzug im Zweifel trifft auch jemanden, wenn seit dem auslösenden Ereignis niemand etwas geändert hat. Eine berechtigte Rolle endet, die auf `main` bestehen bleibt | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-401 Nr. 4 d), SPEC-309 Nr. 3 h) | SPEC-401 Nr. 4 a) (5), erster und zweiter Punkt; ADR, Fitness Function | Entzug ohne Zweifel am Sachverhalt |
| F-18 | MEDIUM | Nach `FAILED` entfällt ein späterer Entzug. Die Folgeinstanz holt ihn nur nach, wenn der heutige Stand ihn noch ergibt | SPEC-386 Nr. 9 b), SPEC-401 Nr. 4 f) | SPEC-401 Nr. 4 a) (5), dritter Punkt; ADR „Grenzen“ | Eigener Entzug abwendbar (wie F-8 und F-14) |
| F-19 | MEDIUM | Überschreitet die Prüfung der Neuberechnung dauerhaft ihre Grenze, bleibt der Auftrag ohne Höchstzahl in `PENDING`. Der Schritt wartet dann unbegrenzt, auch vor einem Entzug | SPEC-382 Nr. 7, SPEC-386 Nr. 9 a) (3) | SPEC-401 Nr. 4 a) (4) | Warten ohne Ende |

#### Ablauf zu F-17

Regelpaket: `k` ist „ja“, wenn `c` und `m` „ja“ sind. Der Prozess kopiert `s` nach `c`. Danach gilt: Bei `k = ja` endet
Rolle A, sonst weist er bei `g = ja` Rolle A zu.

1. X hat früher `s = ja` selbst gepflegt und trägt Rolle A aus einem früheren Lauf desselben Pakets. `c` und `m` sind
   „nein“, also auch `k`; `g` ist „ja“.
2. Die Personalstelle löst den Prozess aus. Danach ändert niemand mehr etwas.
3. Der Prozess setzt `c = ja`. Die Neuberechnung ergibt wieder `k = nein`, denn `m` ist „nein“.
4. Der Schritt liest `k`. Auf O ist es offen, weil `c` jetzt anders ist als in der Ereignisversion.
5. N ergibt „Rolle A zuweisen“. Die Zuweisung wird abgewiesen, weil X über `s` als auslösende Person zählt. Punkt 1
   verlangt eine erfolgreiche Vorbereitung und entfällt.
6. Bei `k = ja` würde O entziehen. Also gilt der Entzug im Zweifel, und Rolle A endet.

Auf `main` wird die Zuweisung ebenfalls abgewiesen, aber die bestehende Rolle bleibt. Auch die sofortige Verarbeitung
entzieht nicht. Eine neue Zuweisung durch denselben Prozess scheitert wieder an der Angabe von X.

**Zahlen aus dem Modell** für Entzüge im Zweifel, die sofort nicht einträten:

| Läufe | Anzahl | davon entzieht `main` nicht |
|---|---|---|
| X hat nach dem Ereignis nichts geändert, keine Aktivierung | 8.040 | 3.908 |
| davon: Niemand hat etwas geändert | 676 | 272 |

**Zweiter Weg, nicht im Modell:** Die Schreibung des Prozesses trägt die Urheber aller gelesenen Stände (SPEC-402 Nr. 7
c) (3)). Ihr Ereignis gibt sie an den Auftrag weiter, und dessen Version von `k` gilt nicht als eigene. X zählt dadurch
als hinzugekommen, obwohl X zuletzt vor dem Ereignis etwas geändert hat.

**Verlangt ist die ganze Klasse:**

- Der Entzug im Zweifel setzt eine relevante fremde Änderung oder Aktivierung nach dem Ereignis voraus. Fehlt sie, ist N
  das Ergebnis der sofortigen Verarbeitung, und eine Abweisung von N bleibt eine Abweisung.
- Die Neuberechnung aus einer eigenen Schreibung zählt dafür und für „hinzugekommen“ nicht als fremd. Es zählen allein
  Urheber, die aus Fremdversionen nach dem Ereignis stammen.
- Ein Fall in der Fitness Function und im Modell belegt beides.

Die Bedingung darf nicht enger sein. Verlangt man stattdessen eine hinzugekommene betroffene Person, bleiben im Modell
6.108 fällige Entzüge aus. In allen diesen Läufen hat nach dem Ereignis jemand etwas geändert; die vorgeschlagene
Bedingung verliert deshalb keinen davon.

### Antworten auf die Fragen des zweiten Nachtrags

1. **F-12 und ADR 0165:** Für Attribute, in die eine Position mit Eintrag eingeht, wartet der Schritt auf den
   Aktivierungsauftrag. Dieser trägt seine Urheber auch dann in die Position ein, wenn ein anderer Auftrag die Regel
   zuerst gerechnet hat und er nur bestätigt. Für andere Attribute bleibt die Lücke aus F-1 zu 0165 wie auf `main`.
   0164 ist bis zu deren Behebung also nicht schlechter als `main`.
2. **Grenze 1:** Ja, die Person kann den Halt herbeiführen, wenn sie eine vom Schritt gelesene Angabe ändern darf und
   der Prozess zuvor einen Eingang desselben berechneten Attributs geschrieben hat.
   - Das geht etwas über SPEC-386 Nr. 9 b) hinaus: Dort muss der Befehl ihr einen Vorteil bringen, hier genügt, dass er
     sie betrifft, etwa ein harmloses `UPDATE_OBJECT` vor dem Entzug.
   - Die Folgeinstanz holt den Entzug nach, wenn er von fremden Angaben abhängt. Ein zweites Mal gelingt der Halt mit
     demselben Mittel nicht, denn dort zählt die Person bereits als auslösend.
   - Er entfällt, wenn sie die Angabe geändert hat, von der er abhängt, oder wenn die Folgeinstanz vorher an einer
     Zuweisung an sie scheitert. Das Zweite gilt heute schon.
   - Ich stufe das nicht als blockierend ein: Der Weg braucht mehrere Bedingungen zugleich, und der Halt steht im Audit.
     Der Betreiber muss ihn aber kennen und annehmen.
3. **Warten:** Fremde Änderungen halten den Schritt nicht auf; er wartet nur auf Aufträge aus eigener Schreibung und
   Aktivierung. Ein gegenseitiges Warten sehe ich nicht: Der wartende Schritt hält keine Sperre, und die Neuberechnung
   wartet nicht auf Prozesse. Offen ist F-19; dort sollte der Schritt den Auftrag wie einen in Quarantäne behandeln.
4. **Gezielter Entzug:** Ja, in engen Grenzen. Wer eine gelesene Angabe ändern oder das gelesene Objekt löschen darf,
   kann bei einem laufenden Prozess dieser Form einen Entzug auslösen, den `main` nicht vornähme. Das ist der Preis
   von B und gehört in die Entscheidung. Ganz ohne solche Änderung darf er nicht eintreten (F-17).
5. **Halt im gewöhnlichen Betrieb:** Die rund 13 % sind keine Häufigkeit, denn das Modell zählt jede Kombination gleich.
   Durchgespielt ist „Boundary (Wechsel durch Prozess)“ aus Buchstabe g:
   - Der Prozess liest die Abteilung oder ein berechnetes Attribut und schreibt vorher nichts: kein Eintrag, kein
     Warten, kein Halt.
   - Er schreibt vorher einen Eingang des Attributs, und alle Angaben stammen von der Personalstelle: Er wartet auf die
     Neuberechnung, dann wirkt N. Kein Halt.
   - Wie zuvor, aber eine gelesene Angabe hat die Person früher selbst gepflegt: F-17 oder `FAILED`.
   - Beim Eintritt lautet das Ereignis auf Anlage; die Standwahl gilt dort nicht.

   Betroffen sind also nur Prozesse, die einen Eingang schreiben und danach das berechnete Attribut lesen. Selbst
   gepflegte Angaben sind dabei aber gewöhnlich. Nach der Behebung von F-17 bleibt der Halt auf Läufe beschränkt, in
   denen nach dem Ereignis jemand etwas geändert hat.

### Bewertung des Satzes für das Lastenheft

Die Richtung stimmt, der Wortlaut noch nicht:

- **Zu eng:** „eine Person, die von der Verarbeitung betroffen sein kann, … selbst etwas geändert hat“. Die Regel
  entzieht auch, wenn nur ein Dritter etwas geändert hat (7.364 Läufe im Modell).
- **Unklar:** „nicht mehr feststellen lässt“ passt zum gelöschten Objekt, aber kaum zu einem Wert, den es nie gab, weil
  der Prozess selbst den Eingang geschrieben hat.
- **Widerspruch:** Der Satz davor in Buchstabe g sagt zu, das Ergebnis hänge „außer im unten nicht zugesagten Fall“
  nicht vom Zeitpunkt ab. Mit einem weiteren Fall muss dort „außer in den unten nicht zugesagten Fällen“ stehen.
- **Grenze 1** deckt er nicht. Dort bleibt ein Recht bestehen, statt zu entfallen; das braucht einen eigenen Satz.

Vorschlag, gültig nach der Behebung von F-17:

> Nicht zugesagt ist ferner, dass ein Recht oder eine Beziehung bestehen bleibt, wenn nach dem Auslöser einer
> Verarbeitung jemand etwas geändert hat und sich deshalb nicht feststellen lässt, was sie ohne diese Änderung ergeben
> hätte; kommt danach ein Entzug in Betracht, wird entzogen. Der Entzug und sein Grund sind auditiert. Kommt als
> nächste Wirkung kein Entzug in Betracht, darf die Verarbeitung enden; nicht zugesagt ist dann, dass eine spätere
> Einschränkung derselben Verarbeitung eintritt. Auch dieses Ende ist auditiert.

### Negativbefunde des zweiten Nachtrags

| Bereich | Ergebnis |
|---|---|
| Modell | erneut gelaufen: 7.464.960 Läufe, alle Tabellen der README bestätigt |
| Recht zu Unrecht durch O oder N | geprüft, ohne Befund |
| Gegenseitiges Warten | geprüft, ohne Befund |
| Referenz-Richtung der Spezifikation | geprüft, ohne Befund |

### Verdikt des zweiten Nachtrags

**Merge-blockierend:** ja, allein wegen F-17. **Vorlagereif:** nein; nach dessen Behebung ja. HIGH 1, MEDIUM 2, LOW 0,
INFO 0.

**Übergabe:** F-17 bis F-19 an den Architect. An den Betreiber gehen nach der Behebung zwei Entscheidungen samt Satz: ob
im Zweifel entzogen wird, auch nach der Änderung eines Dritten, und ob nach dem Halt ein späterer Entzug fehlen darf.

## Dritter Nachtrag: Nachschau an `4f3395842`

**Gegenstand:** Diff `35a3803dd..4f3395842` (ADR, Spezifikation, `belege/0164`) und der Satz für das Lastenheft aus dem
Bericht des Architects. **Datum:** 2026-12-23. Das Modell lief erneut, dazu eine eigene Gegenprobe in einer
Wegwerfkopie. Produkttests liefen nicht.

### Ausgang von F-17 bis F-19

| ID | Ausgang |
|---|---|
| F-17 | geschlossen: Ohne fremde Änderung sind O und N gleich, und die bestehende Rolle bleibt wie auf `main`. Beide Wege stehen in der Fitness Function. Die Formulierung öffnet aber F-20 |
| F-18 | geschlossen: Die ADR nennt die Grenze, wer sie herbeiführen kann und wann die Folgeinstanz nicht hilft |
| F-19 | geschlossen: Auf einen Auftrag mit `POLICY_LIMIT_EXCEEDED` wartet der Schritt nicht, dessen Urheber zählen |

### Findings des dritten Nachtrags

| ID | Schwere | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-20 | HIGH, mit einem Satz behebbar | Nach dem Wortlaut zählt nicht als hinzugekommen, wer eine Angabe geändert hat, die der Prozess selbst in den Eingang übernahm. Die Person wendet so ihren Entzug ab | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-401 Nr. 4 b) | SPEC-401 Nr. 4 a) (5), erster Absatz, letzter Satz | Eigener Entzug abwendbar (wie F-8, F-14) |
| F-21 | LOW | Die ADR nennt als nicht feststellbar nur Regeln über Relationen. Der Zeitabstand von einer Stunde fehlt dort, ebenso die neue Verwendung in der Zeile von SPEC-683 | SPEC-401 Nr. 4 a) (5), SPEC-683 | ADR „Weitere Grenzen“ | Unvollständiger Nachzug |

#### Ablauf zu F-20

Regelpaket: Der Prozess kopiert `s` nach `c`; `k` ist „ja“, wenn `c` und `m` „ja“ sind.
Bei `k = ja` endet Rolle A von U.

1. Beim Ereignis sind `s`, `c`, `m` und `k` „ja“. Die sofortige Verarbeitung entzieht Rolle A.
2. U ändert `s` auf „nein“, bevor der Prozess schreibt. Er übernimmt „nein“ nach `c`, und `k` wird „nein“.
3. O trägt weiter `c = ja` und damit `k = ja` aus der Ereignisversion, führt also zum Entzug. N führt zu nichts.
4. Hinzugekommen sind nach (5) „allein“ die Urheber fremder Änderungen an den Eingängen von `k`. Der
   `dependencyGraph` nennt `c` und `m`, nicht `s`. `c` hat der Prozess selbst geschrieben.
5. U gilt damit nicht als hinzugekommen, N wirkt, und U behält Rolle A. `main` entzieht.

Buchstabe b) und das Modell zählen U dagegen mit. In einer Gegenprobe mit 115.200 Läufen, in denen U statt P vor dem
Schreiben ändert, fehlt nach dem engen Wortlaut der Entzug in 528 Läufen; in 264 davon entzieht `main`. Nach der Lesart
des Modells fehlt keiner.

**Verlangt:** ein Zusatz nach diesem Satz, sinngemäß: „Zu den Änderungen an den Eingängen gehören auch fremde
Änderungen, die nach b) über eine eigene Schreibung in einen Eingang gelangten, samt denen, die deren Weg bestimmten.“
Dazu der Ablauf als Fall in der Fitness Function.

### Antworten auf die Fragen des dritten Nachtrags

1. **Fehlende Urheber:** nur im Fall F-20. Für die Prüfung auf eigene Vorteile fehlt niemand; dort zählen weiter alle
   Urheber der gelesenen Stände.
2. **F-18 und F-19** sind richtig eingearbeitet.
3. **Restfälle:**
   - **Stunde:** hergeleitet. SPEC-683 begrenzt damit die Abweichung der Uhren, und der Betreiber muss sie einhalten.
     Gezielt nutzbar ist sie nicht: Eine Änderung mit späterem Zeitpunkt gilt immer als fremd. Die Stunde betrifft nur
     Zeitpunkte davor, also Änderungen kurz vor dem Ereignis oder von einer nachgehenden Uhr. Dann gilt das Verhalten
     von `main`.
   - **Anzahl, Pfad allein zu `$id`, unbekannte Quellmenge:** ebenfalls wie `main`, nicht schlechter.
   - **Activity:** nicht blockierend. `main` weist `INVOKE_ACTIVITY` in Regelpaketen als nicht unterstützt ab, es gibt
     also keinen Prozess, der dort durchläuft. Auch die bisherige Regel verlangt für die Schreibung einen Feldbeleg, den
     eine Activity nicht liefert, und endet sonst mit `PROVENANCE_MISSING`. Die neue Regel hält seltener an: Lesen
     Parameter und Weg nur das auslösende Objekt, ist eine fremde Änderung immer feststellbar.
4. **Satz für das Lastenheft:** siehe unten.

### Der Satz für das Lastenheft

Der Satz ist sachlich richtig und widerspricht mit „außer in den unten nicht zugesagten Fällen“ dem Rest von Buchstabe g
nicht. Drei Punkte:

- „jemand anderes als sie selbst“ ist missverständlich. Gemeint ist die Verarbeitung; gelesen werden kann die betroffene
  Person, deren eigene Änderung gerade zählen soll.
- Das Löschen fehlt.
- Nicht gedeckt ist der überholte Wert aus Antwort 3. Das ist richtig so: Der Fall besteht schon auf `main`, und eine
  Ausnahme im Vertrag ließe auch Rechte aus überholten Werten zu. Er bleibt eine in der ADR benannte Abweichung.

Einfachere Fassung ohne Verlust:

> Wird nach dem Auslöser außerhalb der Verarbeitung etwas geändert oder gelöscht, das sie berücksichtigt, lässt sich
> manchmal nicht mehr feststellen, was sie ohne diese Änderung ergeben hätte. Nicht zugesagt ist dann, dass ein Recht
> oder eine Beziehung, die sie beenden darf, bestehen bleibt: Kommt als nächste Wirkung ein Entzug in Betracht, darf sie
> entziehen. Kommt keiner in Betracht, darf sie ohne weitere Wirkung enden, ebenso, wenn sich nicht feststellen lässt,
> ob es eine solche Änderung gab. Nicht zugesagt ist dann, dass eine spätere Einschränkung derselben Verarbeitung
> eintritt.
> Der Entzug und dieses Ende sind mit ihrem Grund auditiert.

### Negativbefunde des dritten Nachtrags

| Bereich | Ergebnis |
|---|---|
| Modell | erneut gelaufen: 9.953.280 Läufe, alle Tabellen der README bestätigt |
| Gewöhnlicher Wechsel ohne fremde Änderung | geprüft, ohne Befund |
| Referenz-Richtung der Spezifikation | geprüft, ohne Befund |

### Verdikt des dritten Nachtrags

**Merge-blockierend:** ja, allein wegen F-20. **Vorlagereif:** ja, sobald der Zusatz und der Prüffall stehen. Eine
weitere volle Nachschau ist nicht nötig, der Abgleich dieses einen Satzes genügt. HIGH 1, MEDIUM 0, LOW 1, INFO 0.

**Übergabe:** F-20 und F-21 an den Architect, der Satz und die beiden Entscheidungen aus dem zweiten Nachtrag an den
Betreiber.

## Vierter Nachtrag: Abgleich an `21992a7fb`

**Gegenstand:** Diff `d92dd5d36..21992a7fb`, allein zu F-20 und F-21. **Datum:** 2026-12-23. Das Modell lief erneut;
Produkttests liefen nicht.

| ID | Ausgang |
|---|---|
| F-20 | geschlossen: Der Zusatz zählt fremde Änderungen mit, die der Prozess selbst in einen Eingang übernahm, samt Weg und bei `NO_EFFECT`. Der Prüffall nennt den Ablauf und die rote Mutation |
| F-21 | geschlossen: ADR und Zeile von SPEC-683 nennen die Stunde |

**Modell:** U ändert jetzt auch vor dem Schreiben. `B` rechnet nach dem neuen Wortlaut und hat keinen Fehler. Die
Gegenprobe `eng` lässt den Zusatz weg; dort wendet U in 4.288 Läufen den eigenen Entzug ab. Ohne den Satz wird das
Modell also rot.

**Vorher Bestätigtes:** unberührt. Alte Angaben von U zählen weiter nicht als hinzugekommen, denn der Zusatz spricht nur
von fremden Änderungen; ohne fremde Änderung zweifelt und hält `B` in keinem Lauf (F-17). Für direkt gelesene
Positionen sagt der Zusatz dasselbe wie Buchstabe b).

| ID | Schwere | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-22 | MEDIUM, nicht blockierend | Bei `NO_EFFECT` entsteht keine Version. Wessen Änderung N dabei las, steht dann nirgends: Der Eintrag in `originalState` führt nur die Urheber von O. Der Zusatz verlangt die Angabe aber für die Wahl | SPEC-124, SPEC-401 Nr. 4 a) (3) und (5) | SPEC-124, Feld `originalState` | Angabe ohne Träger |

F-22 blockiert nicht: Die Regel ist eindeutig, und der zweite Prüffall wird rot, wenn die Angabe fehlt. Der Träger
gehört vor den Bauschritt, der die Einträge schreibt.

**Verdikt:** nicht merge-blockierend. **Vorlagereif:** ja, mit dem Satz und den beiden Entscheidungen aus dem dritten
Nachtrag. HIGH 0, MEDIUM 1, LOW 0, INFO 0. **Übergabe:** F-22 an den Architect, die Vorlage an den Betreiber.

## Fünfter Nachtrag: Einarbeitung an `d18c40787`

**Gegenstand:** Änderungen seit `141c8ae73`: `af0deb01a`, `b14aa90e8`, `3eb954474`, `d18c40787` und die von Hand
zusammengeführten Stellen in `ba189f52b`. **Datum:** 2026-12-23. Am Text geprüft; Tests liefen nicht.

| Punkt | Ergebnis |
|---|---|
| Lastenheft 0.118.0 | Beide Sätze stehen wörtlich wie in den Endfassungen an der richtigen Stelle. Sonst geändert: „in den unten nicht zugesagten Fällen“, Kopf und Historie. Kein Verweis auf ADR oder Slice |
| F-22, `adoptedCauses` | geschlossen. Bei `NO_EFFECT` nennt der Eintrag die Urheber, bei einer Wirkung der Feldbeleg. Es zählen nur fremde Änderungen nach dem Ereignis, F-17 bleibt also geschlossen |
| Löschumfang | passt: dieselbe Form und Lebensdauer wie `causes` im selben Eintrag, kein Wert, keine Ausgabe |
| Warten auf eine Neuberechnung | richtig: kein Versuch, wachsende Wartezeit. Auf einen Auftrag in `QUARANTINED` oder mit `POLICY_LIMIT_EXCEEDED` wartet der Schritt nicht. Zur Sichtbarkeit F-23 |
| `PSEUDONYMIZATION_UNAVAILABLE` auf O | verträglich mit beiden ADRs: Ein Ausfall ist behebbar, also Wiederholung. Ein vernichteter Schlüssel ergibt `EVALUATION_ERROR`, die Position ist dann offen. Der Schritt wartet also nicht auf einen Schlüssel, der nie wiederkommt |
| SPEC-402 Nr. 7, Klarstellung | passt zu Satz A und ändert die Aufzählung in e) und f) nicht |
| `SEC-53` (n) bis (p) | passen zu Satz A. (n) entspricht Zelle R3 von slice-566, (p) dem Vereinigen der Urheber konsumierter Ereignisse im Code |

| ID | Schwere | Befund | Quelle | Stelle | Klasse |
|---|---|---|---|---|---|
| F-23 | LOW | Endet die Neuberechnung immer wieder mit `POLICY_UNAVAILABLE`, bleibt ihr Auftrag ohne Höchstzahl `PENDING`, und der Schritt wartet ebenso lange. Sichtbar ist das nur an `blf.recalculation.pending`, für das kein Alarm festgelegt ist. Die Instanzabfrage nennt weder `stepDeferrals` noch den Grund | SPEC-004 h), SPEC-124, SPEC-491 | SPEC-124, „Das Warten auf eine Neuberechnung ist kein Fehler“ | Dauerhaftes Warten ohne eigenes Signal |

F-23 blockiert nicht: Das Warten endet mit der Störung der Policy, und kein Recht entsteht. Ein Folge-Slice kann für
`blf.recalculation.pending` einen Alarm festlegen oder `stepDeferrals` in der Instanzabfrage zeigen.

**Verdikt:** nicht merge-blockierend, darf auf `main`. HIGH 0, MEDIUM 0, LOW 1, INFO 0. **Übergabe:** F-23 an den
Architect.
