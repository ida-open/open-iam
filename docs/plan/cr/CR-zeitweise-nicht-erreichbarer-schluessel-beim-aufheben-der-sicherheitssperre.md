# CR — Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.109.0; Berichtigung nach Review in 0.109.1 (§7)  
**Geänderte Anforderungen:**
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e),
[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e); keine neue Kennung  
**Entscheidung des Auftraggebers (2026-12-17):** angenommen.  
**Änderungsart:** Änderung bestehender Zusagen

## 1. Ausgangssituation und Motivation

Nach [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) in Lastenheft 0.108.1
heben zwei Security Officer verschiedener Personen eine angewendete Sicherheitssperre gemeinsam auf, wenn sich die
Angabe zum Auslöser nicht prüfen lässt; ob einer der beiden der Auslöser ist, prüft das Framework dann nicht. Das
Kriterium „Negative (Auslöser nicht prüfbar)“ nennt als Grund „ihre Form ungültig oder ihr Schlüssel nicht verfügbar“,
ohne zu unterscheiden, ob der Schlüssel endgültig fehlt oder nur zeitweise nicht erreichbar ist.

Der Antrag [CR — Ausweg bei nicht prüfbarem Auslöser der
Sicherheitssperre](CR-ausweg-bei-nicht-pruefbarem-ausloeser-der-sicherheitssperre.md) hat in §6 als Auslegung
festgehalten, dass der Wortlaut auch den zeitweisen Ausfall deckt, etwa des Ports, der den Schlüssel liefert, und das
Risiko benannt: Fällt er aus, kann der Auslöser selbst einer der beiden gemeinsam Aufhebenden sein, obwohl er mit
erreichbarem Schlüssel abgewiesen worden wäre. Weil ein früherer Schlüssel nach Entscheidung 1 jenes Antrags erhalten
bleibt, ist der zeitweise Ausfall der häufigste Grund einer nicht prüfbaren Angabe. Der Antrag schlug dem Operator die
engere Lesart vor.

## 2. Ziel und Abgrenzung

Ein nur zeitweise nicht erreichbarer Schlüssel öffnet den Ausweg nicht: Das Aufheben wird abgewiesen, ohne
Zustandsänderung, und kann wiederholt werden; das System bleibt geschlossen. Der Ausweg mit zwei Security Officern
verschiedener Personen gilt allein, wenn die Angabe ungültig ist oder ihr Schlüssel endgültig fehlt. Beide Fälle sind
im Lastenheft prüfbar unterschieden. Nicht Gegenstand: wie das Framework die Erreichbarkeit der Schlüsselverwaltung
und das Fehlen eines Schlüssels feststellt, die Fehlerkennung und ihre Abbildung auf die Schnittstelle (Sache der
Spezifikation); eine Frist, nach der ein zeitweiser Ausfall als endgültig gilt (ausgeschlossen, §6).

## 3. Beantragte Lastenheftänderungen

### Unterscheidung in e)

**Beschreibung:** In [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) wird
„Lässt sich die Angabe nicht prüfen, wird das Aufheben durch einen Security Officer allein abgewiesen;“ ersetzt durch:

> Ist die Form der Angabe ungültig oder fehlt ihr Schlüssel endgültig, wird das Aufheben durch einen Security Officer
> allein abgewiesen;

und nach „… die Systemrolle teilt die Anwendung zu
([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)).“ eingefügt:

> Endgültig fehlt der Schlüssel, wenn die Schlüsselverwaltung erreichbar ist und ihn nicht mehr führt, obwohl er nach
> b) erhalten bleibt; zeitweise nicht erreichbar ist er, wenn die Schlüsselverwaltung nicht erreichbar ist. Ist er
> zeitweise nicht erreichbar, wird das Aufheben abgewiesen, durch einen Security Officer allein wie durch die Zustimmung
> zweier, ohne Zustandsänderung, auditiert und mit einer Fehlerkennung, nach der der Aufruf wiederholt werden darf; ist
> die Schlüsselverwaltung wieder erreichbar, gilt die Regel für eine prüfbare Angabe, und solange sie es nicht ist,
> bleibt die Sperre. Wie das Framework die Fälle feststellt, legt die Spezifikation fest.

**Akzeptanzkriterien** in
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore):

In „Negative (Auslöser nicht prüfbar)“ wird „lässt sich nach dem Restore nicht prüfen, weil ihre Form ungültig oder ihr
Schlüssel nicht verfügbar ist“ zu „lässt sich nach dem Restore nicht prüfen, in einem Fall, weil ihre Form ungültig
ist, im anderen, weil ihr Schlüssel endgültig fehlt: Die Schlüsselverwaltung ist erreichbar und führt ihn nicht mehr“.
In „Boundary (gemeinsames Aufheben)“ wird „eine gesperrte Identität L mit ebenso nicht prüfbarer Angabe“ zu „eine
gesperrte Identität L, deren Angabe ebenso ungültig ist oder deren Schlüssel ebenso endgültig fehlt“. Die übrigen
Kriterien zum Ausweg gehen vom Fall von „Negative (Auslöser nicht prüfbar)“ aus und zeigen damit auf beide Fälle. Neu:

- **Negative (Schlüssel zeitweise nicht erreichbar):** Gegeben: Der Fall von „Happy Path (Auslöser der Sperre)“; C ist
  Security Officer einer anderen Person als B und K; nach dem Restore ist die Schlüsselverwaltung nicht erreichbar, die
  den Schlüssel der Angabe zum Auslöser führt. Wenn: B allein die Sperre aufheben oder durch einen Wechsel des Grundes
  nach `LEFT` ersetzen will, und B und danach C dem Aufheben und dem Wechsel nach `LEFT` zustimmen. Dann: wird jeder
  Versuch und jede Zustimmung ohne Zustandsänderung mit einer eindeutigen Fehlerkennung abgewiesen, nach der der
  Aufruf wiederholt werden darf, und ist auditiert; keine Zustimmung bleibt erfasst, und K bleibt `DISABLED` mit dem
  Grund `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die einen zeitweisen Ausfall wie einen endgültig fehlenden
  Schlüssel behandelt, lässt den Nachweis fehlschlagen.
- **Boundary (Schlüssel wieder erreichbar):** Gegeben: Der Fall von „Negative (Schlüssel zeitweise nicht
  erreichbar)“; A trägt die Rolle Security Officer. Wenn: die Schlüsselverwaltung wieder erreichbar ist, A die Sperre
  aufheben will und danach B allein. Dann: wird das Aufheben durch A abgelehnt und ist auditiert, und B hebt die Sperre
  allein auf; K ist danach `ACTIVE`.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Unter `SECURITY_HOLD` wird „lässt sich der Auslöser nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf, und ob einer von ihnen der Auslöser ist, bleibt dann ungeprüft ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ zu „ist die Angabe zum Auslöser ungültig oder fehlt ihr Schlüssel endgültig, heben zwei Security Officer verschiedener Personen sie gemeinsam auf, und ob einer von ihnen der Auslöser ist, bleibt dann ungeprüft; ist der Schlüssel nur zeitweise nicht erreichbar, wird das Aufheben abgewiesen und kann wiederholt werden ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ |
| [LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | Pflichtfall „durch einen Security Officer allein bei nicht prüfbarer Angabe zum Auslöser, das gemeinsame Aufheben durch zwei Security Officer verschiedener Personen,“ wird zu „durch einen Security Officer allein bei ungültiger Angabe zum Auslöser oder endgültig fehlendem Schlüssel, das gemeinsame Aufheben durch zwei Security Officer verschiedener Personen, das abgewiesene Aufheben bei zeitweise nicht erreichbarem Schlüssel und das Aufheben nach dessen Rückkehr,“ |
| Abschnitt 6 des Lastenhefts (Glossar) | Eintrag „Vier-Augen-Regel“: „lässt sich ihr Auslöser nach einem Restore nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ wird zu „ist die Angabe zu ihrem Auslöser nach einem Restore ungültig oder fehlt ihr Schlüssel endgültig, heben zwei Security Officer verschiedener Personen sie gemeinsam auf, und ob einer von ihnen der Auslöser ist, bleibt dann ungeprüft; bei einem nur zeitweise nicht erreichbaren Schlüssel wird das Aufheben bis zu seiner Rückkehr abgewiesen ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ — damit ist auch der Befund N-1 der Nachschau vom 2026-12-17 zum Antrag „Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre“ nachgezogen |

[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) gilt unverändert: Die
Zustimmung zum gemeinsamen Aufheben bleibt eine entscheidende Handlung, und eine abgewiesene Zustimmung ist wie jede
abgewiesene entscheidende Handlung auditiert.
[LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c) gilt unverändert: Der
fällige Austritt steht unter den Bedingungen des Aufhebens und wartet bei einem zeitweisen Ausfall wie das Aufheben.
Ein Änderungsauftrag entsteht daraus nicht.

## 5. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag ändert Zusagen, die der
Antrag [CR — Ausweg bei nicht prüfbarem Auslöser der
Sicherheitssperre](CR-ausweg-bei-nicht-pruefbarem-ausloeser-der-sicherheitssperre.md) angelegt hat (Lastenheft 0.108.0
und 0.108.1), und entscheidet dessen Auslegung A-2 in §6.

## 6. Entscheidungen

Der Auftraggeber hat am 2026-12-17 entschieden:

1. Ist der Schlüssel, mit dem die Angabe zum Auslöser gebildet ist, nur zeitweise nicht erreichbar, etwa bei einem
   Ausfall des Ports, der ihn liefert, wird das Aufheben abgewiesen und kann wiederholt werden. Das System bleibt dabei
   geschlossen; der Ausweg mit zwei Security Officern greift nicht.
2. Der Ausweg mit zwei Security Officern verschiedener Personen gilt allein, wenn die Angabe ungültig ist oder der
   Schlüssel endgültig fehlt.

**Auslegung bei der Einarbeitung** (keine Entscheidung des Auftraggebers, sondern ihre Folge im Wortlaut des
Lastenhefts):

- „Endgültig fehlt“ heißt: Die Schlüsselverwaltung antwortet und führt den Schlüssel nicht, obwohl er nach
  [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) erhalten bleibt.
  „Zeitweise nicht erreichbar“ heißt: Die Schlüsselverwaltung antwortet nicht. Die Unterscheidung hängt an der Antwort
  der Schlüsselverwaltung, nicht an einer Dauer; beide Fälle lassen sich deshalb im Test gezielt herstellen.
- Eine Frist, nach der ein Ausfall als endgültig gilt, gibt es nicht: Sie würde den Ausweg nach ihrem Ablauf für den
  Auslöser wieder öffnen. Bleibt die Schlüsselverwaltung nicht erreichbar, bleibt die Sperre; das folgt dem Muster der
  fehlenden zweiten Person in e).
- Abgewiesen wird während des Ausfalls auch die erste Zustimmung, nicht erst die zweite; eine erfasste erste
  Zustimmung bliebe sonst über den Ausfall hinaus offen, ohne dass ihr Fall feststeht.

## 7. Berichtigung nach Review (Lastenheft 0.109.1)

Das Review vom 2026-12-17 zu diesem Antrag fand in e) einen Verweis auf das Stratum darunter (F-1), für den Satz
„solange sie es nicht ist, bleibt die Sperre“ keine Prüfform über die Zeit (F-2) und in „Boundary (gemeinsames
Aufheben)“ eine Alternative ohne Lauf je Fall (F-5). Die Berichtigung ändert die Entscheidung nicht.

Geänderter Wortlaut in [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e):
„Wie das Framework die Fälle feststellt, legt die Spezifikation fest.“ entfällt, und „und solange sie es nicht ist,
bleibt die Sperre.“ wird zu:

> und solange sie es nicht ist, bleibt die Sperre: Weder Zeitablauf noch die Zahl der Versuche machen aus dem Ausfall
> ein endgültiges Fehlen.

„Boundary (gemeinsames Aufheben)“ beginnt jetzt: „Gegeben: Je ein Lauf für jeden der beiden Fälle von „Negative
(Auslöser nicht prüfbar)“, einmal mit ungültiger Form der Angabe und einmal mit endgültig fehlendem Schlüssel; … eine
gesperrte Identität L, deren Angabe im selben Fall nicht prüfbar ist, …“, und „Dann:“ gilt „in jedem Lauf“. Neu:

> - **Negative (Ausfall ohne Frist):** Gegeben: Der Fall von „Negative (Schlüssel zeitweise nicht erreichbar)“ mit
>   steuerbarer Uhr; die Schlüsselverwaltung bleibt nicht erreichbar. Wenn: B allein und B und C gemeinsam das Aufheben
>   und den Wechsel nach `LEFT` mindestens 100-mal versuchen, während die Uhr über mindestens 400 Tage fortschreitet.
>   Dann: wird jeder Versuch und jede Zustimmung wie dort ohne Zustandsänderung mit der Fehlerkennung abgewiesen, nach
>   der der Aufruf wiederholt werden darf, und ist auditiert; keine Zustimmung bleibt erfasst, und K bleibt `DISABLED`
>   mit dem Grund `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die einen Ausfall nach einer Frist oder nach einer Zahl
>   gescheiterter Anfragen als endgültig fehlenden Schlüssel behandelt, lässt den Nachweis fehlschlagen.

Die Sätze, die 0.109.0 und 0.109.1 in e) einführen, sind danach je durch ein Kriterium gedeckt: Abweisung eines
Security Officers allein bei ungültiger Form und bei endgültig fehlendem Schlüssel sowie die Bedeutung von „endgültig
fehlt“ durch „Negative (Auslöser nicht prüfbar)“ mit beiden Fällen; das gemeinsame Aufheben je Fall durch „Boundary
(gemeinsames Aufheben)“; die wiederholbare Abweisung bei einem Ausfall, auch der Zustimmungen, durch „Negative
(Schlüssel zeitweise nicht erreichbar)“; die Rückkehr zur Regel für eine prüfbare Angabe durch „Boundary (Schlüssel
wieder erreichbar)“; das Bleiben der Sperre ohne Frist und ohne Zählgrenze durch „Negative (Ausfall ohne Frist)“.
