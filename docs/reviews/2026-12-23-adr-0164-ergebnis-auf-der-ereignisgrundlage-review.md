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
