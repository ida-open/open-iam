# CR — Auslöser der Sicherheitssperre im Einschränkungsprotokoll

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.106.0; Nachtrag der Prüfform nach Review in 0.107.1 (§7)  
**Geänderte Anforderungen:**
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e),
[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität); keine neue Kennung  
**Entscheidung des Auftraggebers (2026-12-17):** angenommen.  
**Änderungsart:** Änderung bestehender Zusagen  

## 1. Ausgangssituation und Motivation

Ein Eintrag des Einschränkungsprotokolls nennt nach
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) „Mandant, Kennung des
Objekts, Art der Einschränkung, Zeitpunkt und gegebenenfalls der codierte Grund; keine Personendaten“. Einen Auslöser
nennt er nicht, und d) lässt beim Anwenden „die Bedingungen des ursprünglichen Übergangs als erfüllt“ gelten.

[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) verlangt unter `SECURITY_HOLD`: Die Sperre
wird nur durch den Security Officer aufgehoben, „weder durch den Principal, der die Sperre ausgelöst hat, noch durch
einen anderen derselben Person, und nicht für eine Identität der eigenen Person (Vier-Augen-Regel,
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k))“.

Für eine Sperre, die im Verlustfenster gesetzt und nach einem Restore aus dem Protokoll angewendet wurde, kennt die
wiederhergestellte Datenhaltung den Auslöser nicht. Nach einem Restore kann die Person, die gesperrt hat, die
angewendete Sperre dann selbst aufheben, oder die Prüfung scheitert an einer fehlenden Angabe; welches, sagt keine
Stelle (Review vom 2026-12-17 zu den Widersprüchen der Spezifikation, Befund F-6).

## 2. Ziel und Abgrenzung

Die Vier-Augen-Regel beim Aufheben einer Sicherheitssperre bleibt nach einem Restore prüfbar: Der Eintrag trägt den
Auslöser in einer Form, aus der die Person nicht zurückgerechnet werden kann. Nicht Gegenstand: ein Auslöser bei den
übrigen Einschränkungen nach a) (für sie verlangt das Lastenheft beim Aufheben keine Vier-Augen-Regel); Form, Schlüssel
und Wechsel des Schlüssels (Sache der Spezifikation); die Beendigung ausgestellter Tokens und Sitzungen.

## 3. Beantragte Lastenheftänderungen

### Inhalt eines Eintrags: Auslöser einer Sicherheitssperre

**Beschreibung:** An [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) wird
angefügt:

> Bei einer Sicherheitssperre nennt der Eintrag zusätzlich den Principal, der sie ausgelöst hat, und dessen
> [Person](../../../spec/lastenheft.md#glossar-dieselbe-person), beide allein in einer nicht rückrechenbaren Form, etwa
> als Hash mit einem Schlüssel des Mandanten, an der das Framework sie beim Aufheben wiedererkennt, solange der Mandant
> besteht. Nach dem Löschen des Mandanten ([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)) lässt
> sich diese Angabe keinem Principal und keiner Person mehr zuordnen.

An [LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) wird nach „Eine
angewendete Sicherheitssperre hat alle Folgen nach
[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität).“ eingefügt:

> Ihr Aufheben, auch durch den Wechsel nach `LEFT`, ist dem Principal und der Person aus dem Eintrag nach b) verwehrt
> wie dem Auslöser nach [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Lässt sich die
> Angabe nicht prüfen, wird das Aufheben abgewiesen.

**Akzeptanzkriterien** (neu in
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)):

- **Happy Path (Auslöser der Sperre):** Gegeben: Im Verlustfenster sperrt Principal A die Identität K; der Eintrag
  steht in der Ablage; B ist Security Officer einer anderen Person. Wenn: nach dem Restore initialisiert wird und B die
  Sperre aufhebt. Dann: ist K bis zum Aufheben gesperrt, danach `ACTIVE`, und das Aufheben steht mit B als Auslöser im
  Audit.
- **Boundary (Auslöser nicht in der Datenhaltung):** Gegeben: Der Fall von „Happy Path (Auslöser der Sperre)“; A trägt
  die Rolle Security Officer und wurde erst im Verlustfenster zugeordnet, sodass die wiederhergestellte Datenhaltung
  weder die Sperre von K noch A kennt. Wenn: A nach dem Restore erneut der Identität seiner Person zugeordnet wird und
  die Sperre aufheben will, und das Einschränkungsprotokoll mit einem Payload-Scanner mit den synthetischen Kennungen
  von A und seiner Person geprüft wird. Dann: wird das Aufheben abgelehnt und ist auditiert, K bleibt gesperrt, und der
  Scanner findet keine dieser Kennungen.
- **Negative (Aufheben durch den Auslöser nach dem Restore):** Gegeben: Der Fall von „Happy Path (Auslöser der
  Sperre)“; A trägt die Rolle Security Officer, und P ist ein weiterer Principal der Person von A. Wenn: nach dem
  Restore A oder P die Sperre aufheben oder durch einen Wechsel des Grundes nach `LEFT` ersetzen will. Dann: wird das
  Aufheben abgelehnt; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`, und der Versuch ist als Audit-Ereignis erfasst.

**Out-of-Scope:** Ein Auslöser in den Einträgen der übrigen Einschränkungen nach a); Grund: Ihr Aufheben verlangt keine
Vier-Augen-Regel gegen den Auslöser.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Unter `SECURITY_HOLD` an „Eine Sicherheitssperre gilt nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) auch, wenn sie im Verlustfenster liegt; … nicht auf“ anfügen: „; das Aufheben bleibt dem Principal, der sie ausgelöst hat, und seiner Person verwehrt ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e)).“ |
| [LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | Pflichtfall „Sicherheitssperre und Austritt im Verlustfenster mit Wirkung im Ziel nach dem Restore ([LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore))“ ergänzen um „, dabei das abgewiesene Aufheben der Sperre durch ihren Auslöser,“ |
| Abschnitt 6 des Lastenhefts (Glossar) | Eintrag „Einschränkungsprotokoll“: „ohne Personendaten“ ergänzen um „; bei einer Sicherheitssperre mit ihrem Auslöser in nicht rückrechenbarer Form“ |

[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) gelten unverändert: Der Eintrag trägt wie beim
Principal einer Zuordnung nach b) keine rückrechenbare Angabe, und mit dem Mandanten werden seine Einträge entfernt
([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c)); ein Änderungsauftrag entsteht daraus nicht.

## 5. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag ändert allein Anforderungen,
die der Antrag [CR — Einschränkungen überdauern den Restore](CR-einschraenkungen-ueberdauern-den-restore.md) angelegt
oder geändert hat; er setzt dessen Annahme voraus (Lastenheft 0.102.0). Der Antrag [CR — Reichweite des
Notfallentzugs](CR-reichweite-des-notfallentzugs.md) ist davon unabhängig und wird danach angenommen.

## 6. Entscheidungen

Der Auftraggeber hat am 2026-12-17 entschieden: Der Auslöser steht im Eintrag in nicht rückrechenbarer Form, etwa als
Hash mit einem Schlüssel des Mandanten, und das Aufheben ist dem auslösenden Principal und seiner Person auch nach einem
Restore verwehrt. Die Form legt die Spezifikation fest.

## 7. Nachtrag nach Review (Lastenheft 0.107.1)

Das Review fand für den Satz „Lässt sich die Angabe nicht prüfen, wird das Aufheben abgewiesen“ in
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) keine Prüfform. Der
Nachtrag ergänzt sie; die Zusagen und die Entscheidung bleiben unverändert. Neu unter den Akzeptanzkriterien von
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore):

> - **Negative (Auslöser nicht prüfbar):** Gegeben: Der Fall von „Happy Path (Auslöser der Sperre)“; die Angabe zum
>   Auslöser im Eintrag lässt sich nach dem Restore nicht prüfen, weil ihre Form ungültig oder ihr Schlüssel nicht
>   verfügbar ist. Wenn: B die Sperre aufheben oder durch einen Wechsel des Grundes nach `LEFT` ersetzen will. Dann:
>   wird das Aufheben abgelehnt und ist auditiert; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`. Gegenprobe:
>   Eine Umsetzung, die eine nicht prüfbare Angabe wie einen Eintrag ohne Auslöser behandelt, lässt den Nachweis
>   fehlschlagen.

Im Pflichtfall von [LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) wird „dabei
das abgewiesene Aufheben der Sperre durch ihren Auslöser“ zu „dabei das abgewiesene Aufheben der Sperre durch
ihren Auslöser und bei nicht prüfbarer Angabe zum Auslöser“.

Ob eine Sperre mit nicht prüfbarer Angabe auf einem anderen Weg aufhebbar sein soll, entscheidet dieser Nachtrag nicht;
die Frage liegt beim Operator.
