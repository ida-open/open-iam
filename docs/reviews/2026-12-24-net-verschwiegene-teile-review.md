# Review-Report: Verschwiegene Teile einer Gruppe — 2026-12-24

**Review-Art:** Design — Spec-Entwurf und Bewertung, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Teil 2 des Entwurfs zu zwei Folgefragen von Open NET mit Spezifikationspatch, Nutzerfrage und
Antworttext, gelesen gegen `main` `fe269085a`. Teil 1 (SR Linux, superuser) ist durch neue Messungen überholt und nicht
Gegenstand; er wird getrennt bewertet.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i),
[LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a),
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), SPEC-675 Nr.
6, SPEC-677 Nr. 2 e), SPEC-678 Nr. 1, SPEC-682,
[ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md),
[ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md), `AGENTS.md` §3.5.

**Belege:** Der Patch lässt sich auf eine Kopie von `fe269085a` anwenden, d-check meldet dort 0 Befunde. Kein Test
gefahren, keine Mutation erprobt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| G-1 | HIGH | Teil 2 braucht eine kurze Folge-ADR. [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) legt fest, dass eine andere Operation „nur dann mit `WRITE_LOCKED`“ endet, „wenn sie die Teile ändert“. [ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md) löst diesen Satz nicht ab und nennt für misslungenes Lesen vor Entzug und `DELETE` allein `RETRYABLE`. Der Patch gibt dort `WRITE_LOCKED`. Szenario: Wer slice-663 nach den geltenden ADRs baut, lässt den Entzug wiederholen, die Spezifikation verlangt Anhalten und Sicherheitsmeldung. | `AGENTS.md` §3.5 | Entwurf Abschnitt 2 „ADR: keine neue“; SPEC-678 Nr. 1 | ja, im Text | Abweichung von einer ADR ohne Ablösung |
| G-2 | MEDIUM | Lehnt das Ziel das Lesen der Teile dauerhaft ab, gelten zwei Ergebnisse zugleich: „misslingt das Lesen, ist es `RETRYABLE`“ und der neue Absatz mit `WRITE_LOCKED`. Szenario: Das Ziel antwortet auf das Lesen der Gruppe mit „nicht erlaubt“; der Connector meldet vor einem Entzug `RETRYABLE`, bis die Versuche erschöpft sind. Die Meldung `PROTECTIVE_MEASURE_BLOCKED` für die Teile bleibt so lange aus. | SPEC-677 Nr. 2 e), SPEC-678 Nr. 1 | Satz zu `unguardedClasses` | ja, im Test | Zwei Regeln für einen Fall |
| G-3 | MEDIUM | Der Vorrang zu „Belegtes Leserecht“ fehlt. Dort steht „Ein gezieltes Entfernen sendet er wie unten“, darunter „das übrige sendet er auch dann“, je mit `CONNECTOR_PERMANENT_FAILURE`. Szenario: Klasse in `unguardedClasses`, das Ziel verschweigt p9 und eines von zwei zu entfernenden Mitgliedern. Nach dem einen Absatz geht das sichtbare hinaus, nach dem anderen nichts. | SPEC-678 Nr. 1, `PTC-CT-17`, `PTC-CT-36` (i) | „Teile und Leserecht“ | ja, im Test | Zwei Regeln für einen Fall |
| G-4 | MEDIUM | Die Nutzerfrage sagt „bei manchen Geräten auch das Entziehen“. Das ist zu wenig: `read` ist ohne Beleg immer `UNREADABLE`, die Ressource damit mehrdeutig, und jeder Entzug an ihr steht still. Es fehlen die Folge auf Dauer und dass „Nein“ dem Lastenheft widerspricht. Szenario: Der Nutzer sagt Ja und erwartet, dass Entzüge meist weiterlaufen. | SPEC-675 Nr. 6 Rang 1, [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | Entwurf Abschnitt 4 und 5 | nein | Restrisiko unvollständig vorgelegt |
| G-5 | LOW | `PTC-CT-14` (c) nennt für `read` und `list` kein Ergebnis; `RETRYABLE` und `REJECTED` gibt es dort nicht. | SPEC-678 Nr. 1, Ergebnisformen | `PTC-CT-14` (c) | ja, im Test | Ergebnis nicht festgelegt |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **G-1: neue ADR,** nächste freie Nummer, Titel „Ohne belegte Teile sendet der Connector nichts“:

  > **Supersedes:** [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md), allein der Satz „jede andere
  > Operation weist der Connector nur dann mit `WRITE_LOCKED` ab, wenn sie die Teile ändert“ und der gleiche Gedanke
  > unter „Und ein Connector, der die Teile vorher nicht bestimmen kann?“, soweit er vor dem Schreiben die Teile zu
  > lesen hat. [ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md), allein im Wortlaut zu SPEC-678 Nr. 1 die
  > Worte „misslingt das Lesen, ist es `RETRYABLE`“, soweit das Leserecht fehlt oder nicht belegt ist. Alles Übrige gilt
  > fort.
  >
  > **Entscheidung:** Die Teile einer Ressource sind nur bestimmt, wenn das Konto jede Angabe lesen darf, aus der sie
  > folgen, auch an einem anderen Objekt. Hat der Connector sie zu bestimmen und fehlt das, sendet er nichts und nennt
  > `WRITE_LOCKED`, auch vor einem Entzug und einem `DELETE`.
  >
  > **Alternativen:** (A) `RETRYABLE` auch bei fehlendem Recht: wiederholt ohne Aussicht, die Sicherheitsmeldung kommt
  > spät. (B) Entzug trotzdem senden: kann einen fremden Bereich treffen;
  > [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt vor jedem
  > Schreibaufruf die Prüfung des Umfangs. (C) `CONNECTOR_PERMANENT_FAILURE`: Die Bibliothek erkennt nicht, dass es an
  > den Teilen liegt. (D) `WRITE_LOCKED`, gewählt.
  >
  > **Fitness Function:** `PTC-CT-14` (a) bis (d), `PRV-CT-141` in `make contract-test`.
  >
  > **Re-Evaluierungs-Trigger:** Eine Fachdomäne meldet, dass Entzüge deshalb wiederholt stillstehen.

  Die Verweise sind für `docs/plan/adr/` anzupassen.

  Im Index erhalten [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) und
  [ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md) „teils abgelöst durch“ mit der neuen Nummer.

- **G-2: SPEC-678 Nr. 1,** statt „misslingt das Lesen, ist es `RETRYABLE` mit `CONNECTOR_RETRYABLE`, je ohne
  schreibenden Zielaufruf.“:

  > misslingt das Lesen vorübergehend, ist es `RETRYABLE` mit `CONNECTOR_RETRYABLE`; verweigert das Ziel es mangels
  > Leserecht oder fehlt der Beleg, gilt „Teile und Leserecht“. Je ohne schreibenden Zielaufruf.

  Im Absatz „Teile und Leserecht“ statt „sendet er ohne den Beleg keinen“:

  > sendet er ohne den Beleg, auch wenn das Ziel das Lesen mangels Recht abweist, keinen

  In `PTC-CT-14` als weiterer Lauf nach (c) in der Fallspalte: „(d) das Ziel weist das Lesen der Gruppe mangels Recht
  ab“; im Orakel „(a), (b), (d)“ statt „(a), (b)“.

- **G-3: SPEC-678 Nr. 1,** am Ende von „Teile und Leserecht“:

  > Diese Regel geht dem Ergebnis nach „Belegtes Leserecht“ und dem Entfernen des übrigen vor: Fehlen beide Belege, ist
  > das Ergebnis `WRITE_LOCKED`, und nichts wird gesendet. Wo der Connector die Teile nicht zu bestimmen hat, bleibt es
  > bei jenen Regeln.

  In `PTC-CT-14` (a), Fallspalte, nach „auch `REMOVE_MEMBER` und `DELETE`“: „, einmal auch mit einem verschwiegenen von
  zwei zu entfernenden Mitgliedern“.

- **G-4:** Fassung der Nutzerfrage unten. In der Antwort an Open NET, Punkt 2, nach „auch für einen Entzug und ein
  `DELETE`.“:

  > An jeder anderen Klasse hält schon das Lesen davor den Auftrag an, denn `read` ist dann `UNREADABLE`. Auch ein
  > Entzug läuft an einer solchen Ressource also nicht; er bleibt offen und wird gemeldet. Ist das Recht wieder da, gibt
  > eine Person ihn frei.

- **G-5: `PTC-CT-14`,** Orakel zu (c), am Anfang:

  > (c): `read` und die Seite von `list` sind `UNREADABLE`, auch mit `CONNECTOR_RETRYABLE`, die Operationen `RETRYABLE`
  > oder `REJECTED` ohne schreibenden Zielaufruf, soweit der Connector davor und danach abfragt;

## Nutzerfrage (endgültige Fassung)

**Anforderung (Lastenheft):** keine Änderung.

**Technik:** Eine Regel im Gerät hängt an einer Gruppe, und das Gerät verschweigt uns, dass die Gruppe auch einen
fremden Bereich betrifft. Soll unser System dann an dieser Regel nichts schreiben und das melden?

- **Ja (Empfehlung):** Es ändert nichts in einem fremden Bereich, ohne es zu wissen. Der Preis:
  - Kann unser Konto die Gruppe nicht ganz lesen, steht für alle Regeln an dieser Gruppe alles still, auch das
    Entziehen. **Der Zugang bleibt so lange offen;** das wird gemeldet.
  - Ist das Recht wieder da, läuft es nicht von selbst weiter. Eine berechtigte Person gibt jeden angehaltenen Auftrag
    frei.
  - Kommt das Recht nie, müssen zwei Personen die Bindung stilllegen, und jemand entfernt die Zugänge am Gerät selbst.
  - Für IAM-Ziele gilt das noch nicht; das klärt slice-730.
- **Nein:** Weniger Stillstand. Eine neue Regel könnte aber unbemerkt in einem fremden Bereich Zugang öffnen, und ein
  Entzug könnte dort stören. Dafür müssten wir das Lastenheft ändern: Es verlangt, nicht sicher Bestimmbares abzuweisen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Sachliche Richtung von Teil 2 | geprüft, ohne Befund: [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt die Prüfung des Umfangs vor jedem Schreibaufruf und weist nicht sicher Bestimmbares ab; [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) Nr. 4 und 5 sagen dasselbe |
| Anhalten statt Wiederholen beim Entzug | geprüft, vertretbar: Ohne Recht hilft Wiederholen nicht, und nach erschöpften Versuchen stünde der Auftrag ohnehin in `QUARANTINED`. SPEC-677 Nr. 2 e) meldet ihn sofort, der Entzug bleibt geschuldet; kein Widerspruch zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) |
| Häufigkeit am Connector | geprüft: Die Bibliothek liest vorher und bekommt schon `UNREADABLE`. Der Fall im Connector entsteht nur, wenn das Recht dazwischen wegfällt |
| Klassen außerhalb von `unguardedClasses` | geprüft, ohne Befund: keine neue Lesepflicht; `written = true` bleibt ohne Lesen |
| `FIELD_NOT_MANAGED` vor `WRITE_LOCKED` | geprüft, ohne Befund: Ein gezeigter fremder Teil steht fest, auch ohne Beleg für den Rest |
| `PRV-CT-141` | geprüft, ohne Befund: Der Zusatz prüft Zustand, Code, Meldung und den geschuldeten Entzug |
| Mutationen | jede trifft den genannten Teil; für G-2 und G-3 kommen hinzu „Abweisung mangels Recht gilt als `RETRYABLE`“ und „sichtbares Mitglied trotzdem entfernt“, beide rot in `PTC-CT-14` |
| Antworttext, Punkt 2 | stimmt bis auf G-4. „Wir haben das in SPEC-678 klargestellt“ gilt erst nach dem Einbau; der Entwurf sagt das |
| Decken-Regel, Historie-Zeile | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abweichung von einer ADR ohne Ablösung · Zwei Regeln für einen Fall · Restrisiko
unvollständig vorgelegt · Ergebnis nicht festgelegt

„Restrisiko unvollständig vorgelegt“ tritt erneut auf. Die Fassung oben beantwortet alle vier Punkte: was offen bleibt,
wer handeln muss, was auf Dauer gilt und wofür die Regel nicht gilt.

## Verdikt

**Blockiert durch G-1,** bis die kurze Folge-ADR vorliegt. Der Inhalt der Regel ist richtig und muss dafür nicht
geändert werden. G-2, G-3 und G-5 im selben Zug, G-4 vor der Vorlage an den Nutzer.

Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.

## Nachschau (2026-12-24)

**Gegenstand:** eingearbeitete Fassung gegen `main` `5b98748bf`: Entwurf der Folge-ADR mit der Nummer 0226 samt Index,
Spezifikationspatch, Nutzerfrage und Antworttext. Beide Patches passen, d-check meldet in einer Wegwerfkopie 0 Befunde.

| Punkt | Ergebnis |
|---|---|
| G-1 bis G-5 | eingearbeitet wie verlangt, auch der Lauf (d) und der Vorrang |
| Historie-Zeile | stimmt mit dem Absatz „Teile und Leserecht“ überein; „auch keinen Entzug“ gilt dort, wo der Connector die Teile zu bestimmen hat, und so steht es da |
| Absatz unter der Entscheidung | stimmt: außer für `iam`, `RETRYABLE` und der Vorrang von `FIELD_NOT_MANAGED` entsprechen SPEC-678 Nr. 1 |
| Kontext, Mutationen, Trigger | ohne Befund; kein Widerspruch zu [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) und [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) |
| Konsequenzen | N-1 |
| Nutzerfrage, Antworttext | vollständig; ein Satz nach N-1 genauer |

**N-1, MEDIUM, nicht blockierend — Zusage weiter als die Regel.** „Kein Schreibaufruf wirkt in einem fremden Bereich,
den das Ziel verschwiegen hat“ stimmt nicht ohne Einschränkung.
[ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md) nimmt für Entzüge an Klassen in `unguardedClasses` hin,
dass ein fremder Teil nach dem Lesen hinzukommt, und
[ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md), dass ein Recht zwischen zwei Abfragen entzogen und
zurückgegeben wird. Szenario: Wer sich auf den Satz stützt, hält das Fenster für geschlossen; nach der Annahme lässt er
sich nur mit einer weiteren ADR berichtigen. Wortlaut für die ADR, „Positiv“:

> Positiv: Der Connector sendet nichts, solange nicht belegt ist, welche Teile er trifft. Das kleine Fenster zwischen
> Lesen und Schreiben an Klassen in `unguardedClasses` ([ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md))
> und die Grenze des Belegs ([ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md)) bleiben.

In der Nutzerfrage statt „Es ändert nichts in einem fremden Bereich, ohne es zu wissen.“:

> Unser System schreibt nichts, solange es nicht sicher weiß, welche Bereiche es trifft.

**Verdikt der Nachschau: nicht mehr blockiert.** N-1 vor der Annahme übernehmen; eine weitere Nachschau ist nicht nötig.
Der Abschnitt „Verdikt“ darüber gilt für die Fassung davor.
