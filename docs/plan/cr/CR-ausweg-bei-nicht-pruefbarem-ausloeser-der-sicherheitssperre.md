# CR — Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.108.0; Berichtigung nach Review in 0.108.1 (§7)  
**Geänderte Anforderungen:**
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e),
[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) (ab 0.108.1),
[LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e); keine neue Kennung  
**Entscheidung des Auftraggebers (2026-12-17):** angenommen.  
**Änderungsart:** Änderung bestehender Zusagen

## 1. Ausgangssituation und Motivation

Nach [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) gilt seit Lastenheft
0.106.0: „Lässt sich die Angabe nicht prüfen, wird das Aufheben abgewiesen.“ Das Kriterium „Negative (Auslöser nicht
prüfbar)“ aus 0.107.1 weist dann auch den Wechsel des Grundes nach `LEFT` ab. Einen anderen Weg nennt keine Stelle.

Eine angewendete Sicherheitssperre mit nicht prüfbarer Angabe bleibt damit dauerhaft: Die Identität bleibt `DISABLED`
mit `SECURITY_HOLD`, der fällige Austritt, den nach
[LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c) der Security Officer unter
den Bedingungen des Aufhebens vornimmt, ist verwehrt, und keine Löschfrist beginnt (Review vom 2026-12-17 zur Umsetzung
der Operator-Entscheidungen, Befund F-3). Ein Grund für eine nicht prüfbare Angabe ist der Wechsel des Schlüssels, mit
dem sie gebildet ist; das Lastenheft bindet die Wiedererkennung nur, „solange der Mandant besteht“, und sagt nichts über
den Wechsel.

## 2. Ziel und Abgrenzung

Eine angewendete Sicherheitssperre bleibt aufhebbar, ohne dass die Vier-Augen-Regel entfällt: Lässt sich der Auslöser
nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf. Ein Wechsel des Schlüssels macht
eine bestehende Angabe nicht unprüfbar. Nicht Gegenstand: Wie ein früherer Schlüssel erhalten und mit dem Mandanten
vernichtet wird, Befehlsform, Zustimmung und Dauer einer offenen ersten Zustimmung (Sache der Spezifikation); die
Abweisung durch einen Security Officer allein bleibt.

## 3. Beantragte Lastenheftänderungen

### Schlüsselwechsel

**Beschreibung:** An [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) wird
nach „… an der das Framework sie beim Aufheben wiedererkennt, solange der Mandant besteht.“ eingefügt:

> Ein Wechsel eines Schlüssels, mit dem eine solche Angabe gebildet ist, macht sie nicht unprüfbar.

### Gemeinsames Aufheben

**Beschreibung:** In [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) wird
„Lässt sich die Angabe nicht prüfen, wird das Aufheben abgewiesen.“ ersetzt durch:

> Lässt sich die Angabe nicht prüfen, wird das Aufheben durch einen Security Officer allein abgewiesen; die Sperre
> heben dann zwei Security Officer gemeinsam auf, die verschiedene Personen sind
> ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)) und von denen jeder die
> übrigen Bedingungen des Aufhebens nach
> [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) erfüllt. Aufgehoben ist sie erst, wenn
> beide zugestimmt haben; jede Zustimmung ist eine entscheidende Handlung
> ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)), und das Aufheben steht mit
> beiden Principals im Audit. Das gilt auch für den Wechsel nach `LEFT`, auch beim fälligen Austritt
> ([LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)). Ob einer der beiden der
> Auslöser ist, prüft das Framework dann nicht. Haben im Mandanten keine zwei Personen außer der der gesperrten
> Identität die Systemrolle, bleibt die Sperre, bis die Anwendung einer weiteren Person die Systemrolle zuteilt
> ([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)).

**Akzeptanzkriterien** in
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore):

In „Negative (Auslöser nicht prüfbar)“ wird „Wenn: B die Sperre aufheben“ zu „Wenn: B allein die Sperre aufheben“. Neu:

- **Boundary (gemeinsames Aufheben):** Gegeben: Der Fall von „Negative (Auslöser nicht prüfbar)“; C ist Security
  Officer einer anderen Person als B und K, und eine gesperrte Identität L mit ebenso nicht prüfbarer Angabe hat einen
  fälligen Austritt ([LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)). Wenn:
  B dem Aufheben der Sperre von K zustimmt, danach C, und beide dem Wechsel von L nach `LEFT` zustimmen. Dann: ist K
  nach der Zustimmung von B weiter `DISABLED` mit `SECURITY_HOLD` und nach der von C `ACTIVE`, L ist `DISABLED` mit
  `LEFT`, und ihre Löschfrist beginnt; beide Vorgänge stehen mit B und C im Audit.
- **Negative (gemeinsames Aufheben durch dieselbe Person):** Gegeben: Der Fall von „Negative (Auslöser nicht
  prüfbar)“; B2 ist ein weiterer Principal der Person von B mit der Rolle Security Officer. Wenn: B zweimal zustimmt,
  oder B und B2 dem Aufheben oder dem Wechsel nach `LEFT` zustimmen. Dann: wird jeweils die zweite Zustimmung abgelehnt
  und ist auditiert; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die allein
  Principals vergleicht, lässt den Nachweis fehlschlagen.
- **Negative (Schlüsselwechsel):** Gegeben: Der Fall von „Negative (Aufheben durch den Auslöser nach dem Restore)“;
  nach dem Schreiben des Eintrags und vor dem Restore wird der Schlüssel gewechselt, mit dem die Angabe zum Auslöser
  gebildet ist. Wenn: nach dem Restore A die Sperre aufheben will und danach B allein. Dann: wird das Aufheben durch A
  abgelehnt und ist auditiert, und B hebt die Sperre allein auf; K ist danach `ACTIVE`. Gegenprobe: Eine Umsetzung, die
  mit dem Wechsel den früheren Schlüssel aufgibt, lässt den Nachweis fehlschlagen.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Unter `SECURITY_HOLD` „das Aufheben bleibt dem Principal, der sie ausgelöst hat, und seiner Person verwehrt ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e))“ ergänzen um „; lässt sich der Auslöser nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ |
| [LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | Pflichtfall „dabei das abgewiesene Aufheben der Sperre durch ihren Auslöser und bei nicht prüfbarer Angabe zum Auslöser“ wird zu „dabei das abgewiesene Aufheben der Sperre durch ihren Auslöser und durch einen Security Officer allein bei nicht prüfbarer Angabe zum Auslöser, das gemeinsame Aufheben durch zwei Security Officer verschiedener Personen“ |
| Abschnitt 6 des Lastenhefts (Glossar) | Eintrag „Vier-Augen-Regel“: „eine Sicherheitssperre hebt nicht der Principal auf, der sie ausgelöst hat ([LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität))“ ergänzen um „; lässt sich ihr Auslöser nach einem Restore nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ |

[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis k),
[LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) und
[LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c) gelten unverändert: Jeder der
beiden erfüllt die Bedingungen eines einzelnen Aufhebens außer der nicht prüfbaren; j) nennt das Aufheben bereits als
entscheidende Handlung, k) verlangt für zwei Handelnde, die verschieden sein müssen, verschiedene Personen, und c)
verweist auf die bestehenden Bedingungen. [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) gilt
unverändert: Mit dem Mandanten werden seine Einträge entfernt, und eine Sperre, die ein Schlüssel noch tragen müsste,
gibt es danach nicht. Ein Änderungsauftrag entsteht daraus nicht.

## 5. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag ändert Zusagen, die der
Antrag [CR — Auslöser der Sicherheitssperre im
Einschränkungsprotokoll](CR-ausloeser-der-sicherheitssperre-im-einschraenkungsprotokoll.md) angelegt hat, und das
Kriterium aus dessen Nachtrag; er setzt dessen Annahme voraus (Lastenheft 0.106.0 und 0.107.1) und beantwortet die
dort in §7 offen gelassene Frage.

## 6. Entscheidungen

Der Auftraggeber hat am 2026-12-17 entschieden:

1. Ein alter Schlüssel des Mandanten, mit dem eine Angabe im Protokoll gebildet ist, bleibt erhalten, solange ein
   Eintrag ihn braucht; vernichtet wird er nur mit dem Mandanten, dann entfällt die Sperre ohnehin. Ins Lastenheft geht
   allein die Zusage, dass ein Schlüsselwechsel eine bestehende Angabe nicht unprüfbar macht; das Wie legt die
   Spezifikation fest.
2. Lässt sich die Angabe nicht prüfen, kann die Sperre nur gemeinsam durch zwei verschiedene Security Officer
   aufgehoben werden, die verschiedenen Personen gehören. Beide müssen zustimmen, und der Vorgang steht im Audit.

**Auslegung bei der Einarbeitung** (keine Entscheidung des Auftraggebers, sondern ihre Folge im Wortlaut des
Lastenhefts):

- Der Ausweg gilt auch für den Wechsel nach `LEFT`, auch beim fälligen Austritt: Er steht nach
  [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) unter den Bedingungen des Aufhebens, und
  ohne ihn bliebe der Austritt blockiert, den Befund F-3 nennt.
- Jeder der beiden erfüllt die übrigen Bedingungen eines einzelnen Aufhebens: Systemrolle und Erlaubnis der Policy
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i)), die Bedingung nach j) und
  der Ausschluss der eigenen Person nach k).
- Ob einer der beiden der Auslöser ist, lässt sich gerade nicht prüfen; der Satz dazu benennt diese Grenze. Die
  Vier-Augen-Regel wahrt die zweite Person.
- Fehlt im Mandanten eine zweite Person, die die Bedingungen erfüllt, bleibt die Sperre, bis zwei es tun; das folgt
  dem Muster der Freigabe nach
  [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h).
- Nicht prüfbar ist die Angabe auch, wenn ihr Schlüssel nur zeitweise nicht verfügbar ist, etwa bei einem Ausfall des
  Ports, der ihn liefert. Das Kriterium „Negative (Auslöser nicht prüfbar)“ nennt „ihr Schlüssel nicht verfügbar“ ohne
  Unterschied, und der Wortlaut der Entscheidung deckt den Fall. Weil ein früherer Schlüssel nach Entscheidung 1
  erhalten bleibt, ist dieser Fall der häufigste Grund einer nicht prüfbaren Angabe. **Risiko:** Fällt der Port aus,
  kann der Auslöser selbst einer der beiden gemeinsam Aufhebenden sein, obwohl er mit verfügbarem Schlüssel abgewiesen
  worden wäre; die Vier-Augen-Regel trägt dann allein die zweite Person.

**Vorschlag an den Operator (offen, nicht im Lastenheft):** die engere Lesart. Ein nur zeitweise nicht verfügbarer
Schlüssel führt zur Abweisung mit Wiederholung (fail-closed), und der Ausweg nach
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) gilt allein bei ungültiger
Form oder einem Schlüssel, der endgültig fehlt. Nimmt der Operator sie an, braucht es einen Change Request: e) und
„Negative (Auslöser nicht prüfbar)“ unterscheiden dann beide Fälle, und der zeitweise Ausfall bekommt ein eigenes
Kriterium. Bis dahin gilt der Wortlaut von 0.108.1 mit dem Risiko oben.

**Entschieden (2026-12-17):** Der Operator hat die engere Lesart angenommen. Die Auslegung zum zeitweise nicht
verfügbaren Schlüssel (Review A-2) ist durch den Antrag [CR — Zeitweise nicht erreichbarer Schlüssel beim Aufheben der
Sicherheitssperre](CR-zeitweise-nicht-erreichbarer-schluessel-beim-aufheben-der-sicherheitssperre.md) entschieden
(Lastenheft 0.109.0); Auslegung und Risiko oben gelten für den Wortlaut bis 0.108.1.

## 7. Berichtigung nach Review (Lastenheft 0.108.1)

Das Review vom 2026-12-17 zu diesem Antrag fand für die Bedingungen jeder Zustimmung keine Prüfform (A-1) und drei
Stellen im Wortlaut (A-4, A-6, A-7). Die Berichtigung ändert die Entscheidung nicht. Neu unter den Akzeptanzkriterien
von [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore):

> - **Negative (Bedingungen jeder Zustimmung):** Gegeben: Der Fall von „Negative (Auslöser nicht prüfbar)“; je einer
>   anderen Person als B gehören D1 ohne die Systemrolle `security-officer`, D2 als Security Officer ohne Erlaubnis der
>   Policy für das Aufheben, D3 als Security Officer, der die Bedingung nach
>   [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) nicht erfüllt, etwa mit
>   fälligem Austritt, und D4 als Security Officer der Person von K. Wenn: nach der Zustimmung von B jeder von ihnen dem
>   Aufheben der Sperre oder dem Wechsel nach `LEFT` zustimmt, und in einem zweiten Fall D2 als erster und danach B.
>   Dann: wird jede Zustimmung von D1 bis D4 abgelehnt und ist auditiert; K bleibt `DISABLED` mit dem Grund
>   `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die die Bedingungen nur bei der ersten Zustimmung prüft, lässt den
>   Nachweis fehlschlagen.

Geänderter Wortlaut:

| Referenz | Änderung |
| --- | --- |
| [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | „Haben im Mandanten keine zwei Personen außer der der gesperrten Identität die Systemrolle, bleibt die Sperre, bis die Anwendung einer weiteren Person die Systemrolle zuteilt ([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)).“ wird zu „Erfüllen im Mandanten keine zwei Personen außer der der gesperrten Identität diese Bedingungen, bleibt die Sperre, bis zwei es tun; die Systemrolle teilt die Anwendung zu ([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)).“ |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) | nach „das Aufheben einer Sicherheitssperre (auch durch den Wechsel nach `LEFT`)“ eingefügt: „und die Zustimmung zu ihrem gemeinsamen Aufheben ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ |
| [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | „heben zwei Security Officer verschiedener Personen sie gemeinsam auf ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ wird zu „heben zwei Security Officer verschiedener Personen sie gemeinsam auf, und ob einer von ihnen der Auslöser ist, bleibt dann ungeprüft ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e))“ |

Die Sätze von b) und e) sind danach je durch ein Kriterium gedeckt: Schlüsselwechsel durch „Negative
(Schlüsselwechsel)“; Abweisung eines Security Officers allein durch „Negative (Auslöser nicht prüfbar)“; verschiedene
Personen durch „Negative (gemeinsames Aufheben durch dieselbe Person)“; die Bedingungen jeder Zustimmung, auch der
Ausschluss der Person von K, und das Bleiben der Sperre ohne zweite geeignete Person durch „Negative (Bedingungen jeder
Zustimmung)“; Aufheben erst nach beiden Zustimmungen, Audit mit beiden und `LEFT` beim fälligen Austritt durch
„Boundary (gemeinsames Aufheben)“. Der Satz „Ob einer der beiden der Auslöser ist, prüft das Framework dann nicht“
nennt eine Grenze und sagt kein Verhalten zu; er hat kein eigenes Kriterium.
