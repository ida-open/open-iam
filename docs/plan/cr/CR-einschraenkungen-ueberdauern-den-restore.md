# CR — Einschränkungen überdauern den Restore

**Projekt:** ida-open/open-iam  
**Status:** Vorgeschlagen  
**Änderungsart:** Funktionale Erweiterung, Änderung bestehender Zusagen  

## 1. Ausgangssituation und Motivation

Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gilt der Stand
der Sicherung; das Recovery Point Objective nach b) lässt ein Verlustfenster von bis zu 5 Minuten zu. Aus der Ablage
außerhalb der wiederherzustellenden Datenhaltung
([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) wendet das Framework danach
Löschungen, Sperrvermerke, Sperren nach dem Entknüpfen
([LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) und j)) und
Ausnehmungen ([LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
b)) erneut an. Andere Einschränkungen gehen im Verlustfenster verloren, und das Lastenheft sagt das an drei Stellen
ausdrücklich:

- [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d): „Nach einem Restore
  ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gelten die Zuordnungen des
  Sicherungsstands; eine danach gelöste oder geänderte Zuordnung lebt wieder auf.“
- [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität): „Nach einem Restore
  ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gilt eine im Verlustfenster
  gesetzte Sicherheitssperre nicht; der Betreiber setzt sie erneut.“
- [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework):
  Die Initialisierung „nimmt offene Aufträge wieder auf“. Ein Auftrag aus dem Sicherungsstand kann damit ein Konto
  aktivieren oder eine Zuordnung im Ziel herstellen, die nach dem Sicherungsstand entzogen war.

Ebenso fallen ein Austritt ([LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), `LEFT`), eine
beendete Zuweisung und ein beendeter Zugriff aus einem Zugriffsangebot
([LH-FA-52](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)) auf den
Sicherungsstand zurück, ohne dass eine Stelle des Lastenhefts das nennt.

Motivation: Das Lastenheft der Zero-Trust-Reference verlangt in
`ZTR-LH-FA-17`, dass entzogene Rechte <!-- d-check:ignore (Kennung der Zero-Trust-Reference) -->
nach einem Restore nicht wieder aufleben, und nennt genau diese Stellen als Lücke; `ZTR-OD-06` führt die Restore-Sperre
als offene Vertragsfrage. Die Zero-Trust-Reference ist Anlass, keine Voraussetzung: Dieser Antrag steht für sich, und
weder seine Annahme noch seine Abnahme hängt von ihr ab.

## 2. Ziel und Abgrenzung

Eine Einschränkung, deren Eintrag in der Ablage steht, überdauert einen Restore. Zwei Linien tragen das: Die bestehende
Ablage nach [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) führt ein
Einschränkungsprotokoll, das die Initialisierung anwendet, bevor irgendetwas anderes geschieht (erste Linie). Nach einem
Restore, den der Betreiber angibt, hält eine Wiederanlaufsperre jeden erlaubenden Provisionierungsauftrag bis zu einer
auditierten Freigabe im laufenden Betrieb zurück (zweite Linie).

Nicht Gegenstand: eine zweite Ablage; ein Protokoll erweiternder Änderungen und die Wiederherstellung erweiternder
Änderungen aus dem Verlustfenster; eine Änderung von Recovery Point Objective und Recovery Time Objective; eine Sperre
der Authentisierung und der Entscheidungen der Policy nach einem Restore; Schutzmaßnahmen an Enforcement Points
außerhalb des Frameworks.

## 3. Beantragte Lastenheftänderung

### Neue Anforderung: Einschränkungen überdauern den Restore

Die Kennung vergibt der Commit, der den Antrag annimmt; der Text steht in Abschnitt 3.1 des Lastenhefts nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung). (Vorschlag, offen für den
Auftraggeber)

**Beschreibung:** Eine bestätigte Einschränkung der Rechte einer Identität, deren Eintrag in der Ablage steht, gilt nach
einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) weiter, auch wenn
sie im Verlustfenster liegt; kein Auftrag aus dem Sicherungsstand hebt sie im Ziel auf. Ein Eintrag, der beim Verlust
der Datenhaltung noch als Rückstand aussteht, wird nach dem Restore nicht angewendet
([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)).

- a) Einschränkungsprotokoll: Das Framework führt in der Ablage außerhalb der wiederherzustellenden Datenhaltung
  ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) ein Einschränkungsprotokoll, je
  Mandant ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Es enthält
  allein diese Einschränkungen:
  - das Setzen einer Sicherheitssperre (`SECURITY_HOLD`,
    [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität));
  - den Übergang nach `DISABLED` mit dem Grund `LEFT`
    ([LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität));
  - das Lösen und das Ändern einer Zuordnung eines Principals
    ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung));
  - das Beenden einer Zuweisung, auch durch Entzug, Fristende
    ([LH-FA-41](../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen)) oder Rezertifizierung
    ([LH-FA-42](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung)), und das Beenden eines Zugriffs aus einem
    Zugriffsangebot ([LH-FA-52](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)).

  Erweiternde Änderungen, etwa Zuweisen, Reaktivieren, Rückkehr oder Zuordnen, stehen nicht im Protokoll. Ein Eintrag
  entsteht gleich auf welchem Weg die Einschränkung entsteht, auch durch einen Wechsel des Grundes, zeitgesteuert und
  aus einem Lauf einer führenden Quelle
  ([LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)); auch das Aufheben
  einer Sicherheitssperre steht im Protokoll.
  (Vorschlag, offen für den Auftraggeber, für die Sätze ab „Ein Eintrag entsteht“)
- b) Inhalt eines Eintrags: Mandant, Kennung des Objekts, Art der Einschränkung, Zeitpunkt und gegebenenfalls der
  codierte Grund; keine Personendaten
  ([LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Den Principal einer Zuordnung
  nennt der Eintrag nur in einer nicht rückrechenbaren Form, an der das Framework ihn beim Anwenden wiedererkennt, wie
  beim Sperrvermerk ([LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
  i)). (Vorschlag, offen für den Auftraggeber, für den Satz ab „Den Principal einer Zuordnung“)
- c) Schreiben: Der Eintrag entsteht in der Transaktion der Einschränkung. Ist die Ablage nicht erreichbar, gilt die
  Einschränkung trotzdem, der Eintrag wird nach der Regel aus
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) nachgeholt und sein Rückstand
  gemeldet; eine Einschränkung scheitert nie an der Ablage. In die Ablage gelangt der Eintrag erst nach dem Abschluss
  der Transaktion; eine gescheiterte oder zurückgerollte Transaktion hinterlässt keinen Eintrag, und angewendet wird
  allein ein Eintrag zu einer bestätigten Einschränkung. Bestätigt wird die Einschränkung, sobald ihr Eintrag in der
  Ablage steht oder, ist die Ablage nicht erreichbar, sobald ihr Rückstand gemeldet ist. (Vorschlag, offen für den
  Auftraggeber, für die Sätze ab „In die Ablage gelangt“)
- d) Anwenden: Bei jeder Initialisierung
  ([LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework))
  wendet das Framework die Einträge an, die der Stand der Datenhaltung noch nicht enthält, in der Reihenfolge ihrer
  Zeitpunkte und bevor es Anfragen bedient, offene Aufträge wieder aufnimmt, einen Lauf einer führenden Quelle beginnt
  oder zeitgesteuerte Übergänge ausführt. Ob ein Eintrag enthalten ist, hält die Datenhaltung in der Transaktion der
  Einschränkung und in der des Anwendens fest; einen enthaltenen wendet sie nicht erneut an, sodass eine spätere
  Änderung im laufenden Betrieb, etwa eine Rückkehr, nach einem Neustart bestehen bleibt. Jedes Anwenden ist ein
  Audit-Ereignis im Audit des Mandanten mit dem Auslöser „System“, der Art und dem Zeitpunkt des Eintrags. Das Anwenden
  gilt auch in einem gesperrten Mandanten ([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b));
  seine Aufträge ruhen dort. Es braucht keine Erlaubnis der Policy, bei jeder Umsetzung
  ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a)); es genügt die Berechtigung, die bei der
  Einschränkung geprüft wurde, und die Bedingungen des ursprünglichen Übergangs gelten als erfüllt. (Vorschlag, offen
  für den Auftraggeber, für die Sätze ab „Ob ein Eintrag enthalten ist“)
- e) Wirkung: Ein angewendeter Austritt hat alle Folgen nach
  [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität); seine Löschfrist beginnt mit dem
  Zeitpunkt des Eintrags. Eine angewendete Sicherheitssperre hat alle Folgen nach
  [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Ist der letzte Eintrag zu einer
  Identität das Aufheben einer Sicherheitssperre, setzt das Protokoll keine Sperre; eine Sperre, die der
  wiederhergestellte Stand führt, bleibt, bis der Security Officer sie erneut aufhebt. Eine geänderte Zuordnung ist
  danach von der bisherigen Identität gelöst; die neue Zuordnung entsteht nicht aus dem Protokoll. Eine erneut
  angewendete Löschung ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) geht jedem
  Eintrag zu demselben Objekt vor, und ein Eintrag zu einem Objekt, das der wiederhergestellte Stand nicht führt, ändert
  nichts. Ein aktivierender zeitgesteuerter Übergang
  ([LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e)), dessen Voraussetzung ein
  angewendeter Eintrag aufhebt, entfällt. (Vorschlag, offen für den Auftraggeber, für den ganzen Punkt)
- f) Offene Aufträge: Ein offener Auftrag, dessen Sollzustand ein angewendeter Eintrag überholt, ändert in keinem Ziel
  etwas; maßgeblich ist der Sollzustand nach dem Anwenden
  ([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung)). (Vorschlag, offen für den Auftraggeber, für den
  ganzen Punkt)
- g) Wiederanlaufsperre: Nach einem Restore, den der Betreiber bei der Initialisierung nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  angibt, hält das Framework in jedem Mandanten jeden erlaubenden Provisionierungsauftrag zurück, bis die Freigabe nach
  h) erfolgt. Entziehen, Deaktivieren, Löschen und Austritte laufen sofort. Ohne Restore-Angabe gilt die
  Wiederanlaufsperre nicht; der Restore gilt dann als Neustart. Erlaubend ist ein Auftrag, der in einem Ziel ein Konto
  anlegt oder aktiviert, eine Zuordnung herstellt oder ein Feld setzt, aus dem ein Zielsystem oder ein nachgelagerter
  Dienst nach [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) Rechte oder eine Anmeldung ableiten
  kann; ein Auftrag, der allein andere Attribute ändert, läuft. Die Sperre gilt für die offenen Aufträge des
  Sicherungsstands und für jeden erlaubenden Auftrag, der im Mandanten bis zur Freigabe entsteht. Verlangt ein Auftrag
  beides, führt das Framework die einschränkenden Operationen aus und hält die erlaubenden zurück; erfolgreich ist er
  erst nach ihnen. Ein zurückgehaltener Auftrag ist weder im dauerhaften Fehlerstatus noch in Quarantäne und verbraucht
  keine Wiederholungen. Die Sperre gilt auch ohne Ablage. Solange ein Mandant zurückgehaltene Aufträge hat, meldet das
  Framework das. (Vorschlag, offen für den Auftraggeber, für die Sätze ab „Erlaubend ist ein Auftrag“)
- h) Freigabe: Die Freigabe erfolgt im laufenden Betrieb; Freigabe und abgewiesene Freigabe sind auditiert. Freigeben
  darf allein ein Principal, dem im Mandanten die Systemrolle `security-officer`
  ([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)) zugeteilt ist, dem die Policy
  das Freigeben ausdrücklich erlaubt
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i)) und der die Bedingung nach
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erfüllt; die Freigabe ist eine
  entscheidende Handlung. Sie gilt allen zurückgehaltenen Aufträgen des Mandanten und beendet für ihn die
  Wiederanlaufsperre. Ausgenommen sind Aufträge zu einer Identität der Person des Freigebenden
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)): Sie bleiben zurückgehalten,
  bis eine andere Person mit der Systemrolle sie freigibt; hat der Mandant keine, bleiben sie es, bis die Anwendung
  einer anderen Person die Systemrolle zuteilt
  ([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)). Ein freigegebener Auftrag
  läuft mit dem dann geltenden Sollzustand. (Vorschlag, offen für den Auftraggeber, für die Sätze ab „Freigeben darf
  allein“)
- i) Abfrage: Die zurückgehaltenen Aufträge eines Mandanten sind berechtigt (Deny-by-default,
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) abfragbar, mit Ziel, Kennung der
  Identität, verlangten Operationen und Zeitpunkt des Zurückhaltens, nur Daten des Mandanten des Aufrufs
  ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). (Vorschlag, offen für
  den Auftraggeber, für den ganzen Punkt)

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Sicherung S; danach im Verlustfenster eine Sicherheitssperre der Identität A, der
  Austritt von B, das Lösen der Zuordnung von Principal P, das Beenden einer Zuweisung von C und das Beenden eines
  Zugriffs aus einem Zugriffsangebot von C, jede bestätigt und mit Eintrag in der Ablage. Wenn: die Datenhaltung auf S
  zurückgesetzt und mit Restore-Angabe initialisiert wird. Dann: ist vor der ersten bedienten Anfrage A gesperrt, B
  ausgetreten mit allen Folgen und dem Beginn der Löschfrist zum Zeitpunkt des Eintrags, P keiner Identität zugeordnet
  und Zuweisung und Zugriff von C beendet; jedes Anwenden steht im Audit des Mandanten mit dem Auslöser „System“.
- **Boundary (Herkunft der Einträge):** Gegeben: Im Verlustfenster ein Austritt aus einem Lauf einer führenden Quelle,
  ein Austritt zum Datum, ein Wechsel von `TEMPORARY_ABSENCE` nach `SECURITY_HOLD` und das Fristende einer befristeten
  Zuweisung. Wenn: nach dem Restore initialisiert wird. Dann: ist jede dieser Einschränkungen angewendet.
- **Boundary (Reihenfolge):** Gegeben: Im Sicherungsstand ein fälliges Rückkehrdatum der im Verlustfenster gesperrten
  Identität A, ein fälliger vorab datierter Eintritt der im Verlustfenster ausgetretenen Identität K, ein fälliger Lauf
  einer führenden Quelle und ein Principal mit Erlaubnis der Policy für A. Wenn: nach dem Restore initialisiert wird und
  der Principal sofort A liest. Dann: ist A beim Lesen gesperrt, der Lauf sieht A gesperrt, der zeitgesteuerte Übergang
  reaktiviert A nicht, und der Eintritt von K entfällt.
- **Boundary (ohne Policy und gesperrter Mandant):** Gegeben: Ein Berechtigungsmodell, das nach dem Restore niemandem
  das Deaktivieren erlaubt, und ein Mandant, der im Sicherungsstand gesperrt ist. Wenn: nach dem Restore initialisiert
  wird. Dann: sind die Einträge beider Mandanten angewendet; die Aufträge des gesperrten Mandanten ruhen bis zum
  Aufheben seiner Sperre.
- **Boundary (Löschung und fehlendes Objekt):** Gegeben: Im Verlustfenster der Austritt von D und danach das Löschen von
  D, und ein Eintrag zu einer Identität E, die erst nach S angelegt wurde. Wenn: nach dem Restore initialisiert wird.
  Dann: ist D gelöscht, ohne Austritt und Löschfrist, und zu E ändert sich nichts.
- **Boundary (offener Auftrag):** Gegeben: S enthält offene Aufträge, die das Konto von B aktivieren und die Zuordnung
  aus der Zuweisung von C herstellen. Wenn: nach dem Restore initialisiert wird. Dann: aktiviert kein Auftrag das Konto
  von B und ordnet keiner die Zuordnung von C zu; die Aufträge, die beides entziehen, laufen sofort und werden durch
  Lesen verifiziert.
- **Boundary (Wiederanlaufsperre und Freigabe):** Gegeben: Nach dem Restore mit Restore-Angabe ein Auftrag, der für die
  Identität F ein Konto anlegt, und ein Auftrag, der eine Zuordnung von G entzieht. Wenn: beide anstehen, die
  zurückgehaltenen Aufträge abgefragt werden und danach der Security Officer freigibt. Dann: wartet der erste bis zur
  Freigabe, erscheint in der Abfrage, verbraucht keine Wiederholung und wird als zurückgehalten gemeldet; der zweite
  läuft sofort; nach der Freigabe läuft der erste mit dem dann geltenden Sollzustand, und die Freigabe steht im Audit.
- **Boundary (gemischter Auftrag und Felder):** Gegeben: Nach dem Restore ein Auftrag, der in einem Ziel eine Zuordnung
  entzieht und eine andere herstellt, einer, der ein Feld setzt, aus dem das Ziel eine Anmeldung ableitet, und einer,
  der allein eine Telefonnummer ändert. Wenn: sie anstehen. Dann: wird der Entzug sofort ausgeführt, die Zuordnung und
  das Feld erst nach der Freigabe, die Telefonnummer sofort; der erste Auftrag gilt bis zur Freigabe nicht als
  erfolgreich.
- **Boundary (Neustart ohne Restore):** Gegeben: Eine Sicherheitssperre und ein Austritt, die der Security Officer bzw.
  eine Rückkehr im laufenden Betrieb wieder aufgehoben haben, und ein zweiter Restore-Fall, in dem nach dem ersten
  Anwenden eine angewendete Sperre aufgehoben wurde. Wenn: das Framework jeweils ohne Restore neu initialisiert wird.
  Dann: wendet es keinen Eintrag erneut an, die Identitäten bleiben aktiv, und kein Auftrag wird zurückgehalten.
- **Boundary (Restore ohne Angabe):** Gegeben: Der Fall des Happy Path. Wenn: ohne Restore-Angabe initialisiert wird.
  Dann: sind alle Einschränkungen angewendet, und kein Auftrag wird zurückgehalten.
- **Boundary (Aufheben einer Sperre):** Gegeben: Eine Identität H, deren Sperre S führt und im Verlustfenster aufgehoben
  wurde, und eine Identität J, deren Sperre im Verlustfenster gesetzt und wieder aufgehoben wurde. Wenn: nach dem
  Restore initialisiert wird. Dann: ist H gesperrt, bis der Security Officer erneut aufhebt, und J nicht gesperrt.
- **Boundary (Ablage nicht erreichbar):** Gegeben: Die Ablage ist nicht erreichbar. Wenn: eine Identität gesperrt wird
  und die Ablage danach zurückkehrt. Dann: gilt und bestätigt das System die Sperre sofort, meldet den Rückstand und
  holt den Eintrag nach der Rückkehr nach.
- **Negative (gescheiterte Transaktion):** Gegeben: Ein Austritt, der am Versionskonflikt
  ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) scheitert, und einer, den die
  Policy abweist. Wenn: das Framework danach mit und ohne Restore initialisiert wird. Dann: steht kein Eintrag zu ihnen
  in der Ablage, keine der beiden Identitäten ist ausgetreten, und keine Löschfrist läuft. Gegenprobe: Ein Eintrag, der
  vor dem Abschluss der Transaktion in die Ablage gelangt, lässt den Nachweis fehlschlagen.
- **Negative (Freigabe):** Gegeben: Zurückgehaltene Aufträge, darunter einer zur Identität des Security Officers. Wenn:
  ein Principal ohne die Systemrolle, ein Security Officer ohne Erlaubnis der Policy, ein Principal einer
  Dienstidentität und der Security Officer für den Auftrag seiner eigenen Person freigeben. Dann: wird jede Freigabe mit
  einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert, und die Aufträge bleiben
  zurückgehalten.
- **Negative (Abfrage):** Gegeben: Ein Principal ohne die Berechtigung und ein in Mandant A berechtigter Principal.
  Wenn: der erste die zurückgehaltenen Aufträge von A und der zweite die von Mandant B abfragt. Dann: wird der erste mit
  einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen, der zweite erhält keine Aufträge von B.
- **Negative (Inhalt):** Gegeben: Im Verlustfenster eine Zuweisung, eine Reaktivierung und eine neue Zuordnung. Wenn:
  nach dem Restore initialisiert und das Einschränkungsprotokoll mit einem Payload-Scanner mit synthetischen
  Personendaten und Principal-Kennungen geprüft wird. Dann: steht keine der drei Änderungen im Einschränkungsprotokoll,
  keine lebt wieder auf, und der Scanner findet nichts.
- **Negative (Rückstand):** Gegeben: Eine Sperre bei nicht erreichbarer Ablage, danach der Verlust der Datenhaltung vor
  dem Nachholen. Wenn: nach dem Restore initialisiert wird. Dann: war der Rückstand vor dem Verlust gemeldet, und die
  Sperre gilt nach dem Restore nicht
  ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)).

**Out-of-Scope:** Erweiternde Änderungen im Verlustfenster bleiben verloren, und eine Einschränkung, der im
Verlustfenster eine erweiternde Änderung folgte (etwa Austritt und Rückkehr), gilt nach dem Restore wieder; Grund: Das
Protokoll hebt keine Einschränkung auf. Nicht im Protokoll und weiter auf dem Sicherungsstand: die Beurlaubung
(`TEMPORARY_ABSENCE`), Beziehungen und Attribute, aus denen Rechte folgen
([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)), Rollenänderungen
([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)), Stände eines Berechtigungsmodells,
Ausnahmen der Funktionstrennung, Mandantensperren
([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)) und das Entfernen eines Ziels
([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m)); Grund: Der Umfang des Protokolls ist vorgegeben.
Ein erlaubender Auftrag, der daraus folgt, etwa die Reaktivierung eines Kontos nach einer verlorenen Beurlaubung, wartet
nach einem angegebenen Restore auf die Freigabe nach h). Ein Konto, das ein Auftrag vor dem Ausfall im Ziel schon
angelegt oder aktiviert hat, behandelt der Abgleich nach
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung), nicht das Protokoll. Ob ein Principal freigeben darf,
entscheidet der wiederhergestellte Stand von Modell und Systemrolle. (Vorschlag, offen für den Auftraggeber, für die
Sätze ab „Ein erlaubender Auftrag, der daraus folgt“) Nicht Gegenstand sind außerdem das Kürzen des Protokolls, die
Beendigung ausgestellter Tokens und Sitzungen
([LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), Out-of-Scope) und eine Sperre der
Authentisierung und der Entscheidungen der Policy nach einem Restore.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Abschnitt „Ablage außerhalb der Datenhaltung“: Die Ablage führt auch das Einschränkungsprotokoll; eine Einschränkung wird bestätigt, wenn ihr Eintrag in der Ablage steht oder sein Rückstand gemeldet ist; „Alle Zusagen …, dass etwas nach einem Restore erneut angewendet wird“, gelten auch für das Einschränkungsprotokoll nur mit Ablage |
| [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) | Zurückgehaltener Auftrag nach Restore als eigener Zustand neben dauerhaftem Fehlerstatus und Quarantäne; Ausführung der einschränkenden Operationen eines gemischten Auftrags; c) das Zurückhalten und die Freigabe als Ergebnis im Audit |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Beschreibung: Aufzählung der Ausnahmen von der Policy um das Anwenden des Einschränkungsprotokolls ergänzen; d) Audit des Anwendens je Eintrag mit dem Auslöser „System“; j) das Freigeben zurückgehaltener Aufträge in die Liste der entscheidenden Handlungen; i) und k) gelten für die Freigabe |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Initialisierung: Reihenfolge „Ablage einschließlich Einschränkungsprotokoll anwenden, dann Anfragen bedienen, offene Aufträge wieder aufnehmen, Läufe und zeitgesteuerte Übergänge“; Restore-Angabe: Aufzählung um „setzt die Wiederanlaufsperre, die erlaubende Aufträge bis zur Freigabe zurückhält“ ergänzen; Kriterium „Restore-Angabe“ um die Wiederanlaufsperre ergänzen |
| [LH-FA-23](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) | Zugriffe über die Mandantengrenze umfassen auch die Abfrage zurückgehaltener Aufträge |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) | Letzten Satz ersetzen. Bisher: „Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gelten die Zuordnungen des Sicherungsstands; eine danach gelöste oder geänderte Zuordnung lebt wieder auf.“ Neu: „Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gelten die Zuordnungen des Sicherungsstands mit den danach gelösten und geänderten aus dem Einschränkungsprotokoll: Eine gelöste bleibt gelöst, eine geänderte ist von der bisherigen Identität gelöst; eine danach neu entstandene Zuordnung und das Ziel einer Änderung gehen verloren.“ |
| [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Unter `SECURITY_HOLD` den Satz zum Restore ersetzen. Bisher: „Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gilt eine im Verlustfenster gesetzte Sicherheitssperre nicht; der Betreiber setzt sie erneut.“ Neu: „Eine Sicherheitssperre gilt nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) auch, wenn sie im Verlustfenster liegt; ein Aufheben im Verlustfenster setzt keine Sperre, hebt aber eine im Sicherungsstand bestehende nicht auf.“ Unter `LEFT` neu: „Ein Austritt gilt nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) auch, wenn er im Verlustfenster liegt.“ Abschnitt „Löschfrist“: bei einem angewendeten Austritt beginnt sie mit dem Zeitpunkt seines Eintrags. Abschnitt „Audit“: das Anwenden als Auslöser „System“. Satz „Jeder Übergang unterliegt der Policy … ausgenommen sind zeitgesteuerte Übergänge“ um das Anwenden ergänzen |
| [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | b) „seine Daten bleiben unverändert“ ergänzen um „außer durch das Anwenden der Ablage bei der Initialisierung“; die daraus entstehenden Aufträge ruhen; c) Aufzählung der Daten, die mit dem Mandanten entfernt werden, um seine Einträge im Einschränkungsprotokoll ergänzen |
| [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | g) Freigabe zurückgehaltener Aufträge als Aufgabe der Systemrolle; Abfrage der zurückgehaltenen Aufträge als Berechtigung |
| [LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e) | Das Anwenden des Einschränkungsprotokolls geht den zeitgesteuerten Übergängen voran; ein aktivierender Übergang, dessen Voraussetzung ein angewendeter Eintrag aufhebt, entfällt |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | a) Das Anwenden des Einschränkungsprotokolls in die Wege aufnehmen, die bei jeder Umsetzung keine eigene Erlaubnis der Policy brauchen; g) ebenso, mit der bei der Einschränkung geprüften Berechtigung |
| [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Port der Ablage um die Einträge des Einschränkungsprotokolls erweitern; für eigene Ablage-Adapter ist das eine inkompatible Änderung nach [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) |
| [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | Satz „Sperrvermerke, Sperren und Ausnehmungen liegen ohne Begründungstexte außerhalb der wiederherzustellenden Datenhaltung“ um das Einschränkungsprotokoll ergänzen, das nur Kennungen trägt |
| [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | a) um „eine Einschränkung nach dem Stand der Sicherung wird erneut angewendet“ ergänzen; Messmethode nach Abschnitt 5; das Recovery Time Objective nach b) bleibt |
| [LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | Pflichtfall Sicherheitssperre und Austritt im Verlustfenster mit Wirkung im Ziel nach dem Restore |
| [LH-QA-37](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) | Pflichtfall: abgewiesene Freigabe zurückgehaltener Aufträge ohne die Systemrolle, ohne Erlaubnis der Policy, über eine Dienstidentität und für die eigene Person |
| Abschnitt 6 des Lastenhefts (Glossar) | Neue Einträge „Einschränkungsprotokoll“ und „Wiederanlaufsperre“; Eintrag „Security Officer“ um die Freigabe zurückgehaltener Aufträge ergänzen; Eintrag „IAM-Anwendungsfall“ um Freigabe und Abfrage zurückgehaltener Aufträge ergänzen |

[LH-FA-39](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) j),
[LH-FA-40](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-41](../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
[LH-FA-42](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) und
[LH-FA-52](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) gelten unverändert: Ein
angewendeter Austritt, eine angewendete Sperre oder ein angewendetes Beenden hat dort die Folgen, die diese
Anforderungen schon nennen; ein Änderungsauftrag entsteht daraus nicht.

## 5. Qualitätsanforderungen und Nachweise

Ergänzung der Messmethode von [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit): Ein
Restore-Fall mit einer Sicherheitssperre, einem Austritt, einer gelösten Zuordnung und einer beendeten Zuweisung im
Verlustfenster. Nach der Initialisierung ist jede Einschränkung vor der ersten bedienten Anfrage wirksam; kein offener
Auftrag aus dem Sicherungsstand aktiviert ein Konto oder ordnet ein Recht zu, das sie entziehen; ein erlaubender Auftrag
wartet bis zur Freigabe, ein Entzug läuft sofort, beides durch Lesen im Ziel verifiziert. Gegenproben: Ein fehlender
Eintrag im Einschränkungsprotokoll wird als Rückstand gemeldet, eine Freigabe durch einen Principal ohne die Systemrolle
wird abgewiesen, und ein abgewiesener Austritt wird bei der Initialisierung nicht vollzogen; ein entfernter Fall lässt
das Gate fehlschlagen.

Das Recovery Time Objective nach [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b)
bleibt bei höchstens 1 Stunde: Das Anwenden des Einschränkungsprotokolls liegt im vorhandenen Schritt der
Initialisierung vor der bestätigten Konsistenzprüfung; die Freigabe folgt im laufenden Betrieb und zählt nicht dazu.

Annahme, nicht gemessen: Das Anwenden des Einschränkungsprotokolls passt für das Verlustfenster nach
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) und den Datenumfang von
[LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance) in das Recovery Time Objective. Hält die Annahme
nicht, weist die Messung nach [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) das
RTO als überschritten aus; der Auftraggeber entscheidet dann über das RTO oder den Umfang des Protokolls mit einer
Änderung des Lastenhefts. Ebenso nicht gemessen ist die zusätzliche Dauer einer Einschränkung durch das Schreiben in die
Ablage nach c); sie fällt unter die Messung nach [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance).

## 6. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Der Antrag [CR — Providerneutrale
kryptografische Identitätsnachweise](CR-kryptografische-identitaetsnachweise.md) und der Antrag [CR —
Fachdomänenunabhängige dynamische Policy-Entscheidungen](CR-dynamische-blf-policy.md) ändern
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) und
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ebenfalls; der Antrag zur
dynamischen Policy führt zusätzlich eine eigene Wiederanlaufsperre für externe Entscheidungen. Der Antrag [CR —
Fachdomänenunabhängige Provisionierung](CR-fachdomaenenunabhaengige-provisionierung.md) nennt die Ablage als maßgebliche
Grundlage nach einem Restore, wo sie die Einschränkungen führt. Der Antrag [CR — Personen im
Berechtigungsexport](CR-personen-im-berechtigungsexport.md) ändert
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-QA-37](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und das Glossar ebenfalls, an
anderen Stellen.

Angenommen wird zuerst dieser Antrag, danach der zu den Identitätsnachweisen, danach der zur dynamischen Policy; der
Antrag zu den Personen im Export ist davon unabhängig. Der später angenommene Antrag führt die Änderungen derselben
Anforderung im selben Commit zusammen. Der Antrag zur Provisionierung wird nach diesem und vor dem zu den
Identitätsnachweisen angenommen. (Vorschlag, offen für den Auftraggeber, allein für die Stelle der Provisionierung)

## 7. Offene Entscheidungen

- Ob die Anforderung eine eigene Kennung erhält oder in
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  aufgeht.
- Ob weitere Einschränkungen in das Protokoll gehören, etwa Beurlaubung, Mandantensperren und Beziehungen, aus denen
  Rechte folgen.
- Ob die Freigabe statt beim Security Officer bei einer eigenen Berechtigung liegt.
