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

Eine Einschränkung, die das System bestätigt hat, überdauert einen Restore. Zwei Linien tragen das: Die bestehende
Ablage nach [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) führt ein Journal der
Einschränkungen, das die Initialisierung anwendet, bevor irgendetwas anderes geschieht (erste Linie). Nach einem
Restore, den der Betreiber angibt, hält das Framework zusätzlich jeden erlaubenden Provisionierungsauftrag bis zu einer
auditierten Freigabe im laufenden Betrieb an (zweite Linie).

Nicht Gegenstand: eine zweite Ablage; ein Journal erweiternder Änderungen und die Wiederherstellung erweiternder
Änderungen aus dem Verlustfenster; eine Änderung von Recovery Point Objective und Recovery Time Objective; eine Sperre
der Authentisierung oder der Entscheidungen der Policy nach einem Restore; Schutzmaßnahmen an Enforcement Points
außerhalb des Frameworks.

## 3. Beantragte Lastenheftänderung

### Neue Anforderung: Einschränkungen überdauern den Restore

Die Kennung vergibt der Commit, der den Antrag annimmt; der Text steht in Abschnitt 3.1 des Lastenhefts nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung). (Vorschlag, offen für den
Auftraggeber)

**Beschreibung:** Eine bestätigte Einschränkung der Rechte einer Identität gilt nach einem Restore
([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) weiter, auch wenn sie im
Verlustfenster liegt; kein Auftrag aus dem Sicherungsstand hebt sie im Ziel auf.

- a) Journal: Das Framework führt in der Ablage außerhalb der wiederherzustellenden Datenhaltung
  ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) ein Journal der Einschränkungen,
  je Mandant ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Es enthält
  allein diese Einschränkungen, gleich auf welchem Weg sie entstehen, auch zeitgesteuert und aus einem Lauf einer
  führenden Quelle ([LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)):
  - das Setzen und das Aufheben einer Sicherheitssperre (`SECURITY_HOLD`,
    [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)), auch durch einen Wechsel des Grundes;
  - den Übergang nach `DISABLED` mit dem Grund `LEFT`
    ([LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität));
  - das Lösen und das Ändern einer Zuordnung eines Principals
    ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung));
  - das Beenden einer Zuweisung, auch durch Entzug, Fristende
    ([LH-FA-41](../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen)) oder Rezertifizierung
    ([LH-FA-42](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung)), und das Beenden eines Zugriffs aus einem
    Zugriffsangebot ([LH-FA-52](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)).
- b) Inhalt eines Eintrags: Mandant, Kennung des Objekts, Art der Einschränkung, Zeitpunkt und gegebenenfalls der
  codierte Grund; keine Personendaten
  ([LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Den Principal einer Zuordnung
  nennt der Eintrag nur in einer nicht rückrechenbaren Form, an der das Framework ihn beim Anwenden wiedererkennt, wie
  beim Sperrvermerk ([LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
  i)). Erweiternde Änderungen, etwa Zuweisen, Reaktivieren, Rückkehr oder Zuordnen, stehen nicht im Journal. (Vorschlag,
  offen für den Auftraggeber)
- c) Schreiben: Der Eintrag gehört zur Transaktion der Einschränkung. Bestätigt wird die Einschränkung, wenn der Eintrag
  in der Ablage steht; ist die Ablage nicht erreichbar, gilt die Einschränkung trotzdem, wird bestätigt, und der Eintrag
  wird nach der Regel aus [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) nachgeholt
  und sein Rückstand gemeldet. Eine Einschränkung scheitert nie an der Ablage. (Vorschlag, offen für den Auftraggeber)
- d) Anwenden: Bei jeder Initialisierung
  ([LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework))
  wendet das Framework die Einträge an, die der Stand der Datenhaltung noch nicht enthält, in der Reihenfolge ihrer
  Zeitpunkte und bevor es Anfragen bedient, offene Aufträge wieder aufnimmt, einen Lauf einer führenden Quelle beginnt
  oder zeitgesteuerte Übergänge ausführt. Ob ein Eintrag enthalten ist, hält die Datenhaltung in der Transaktion der
  Einschränkung fest; einen enthaltenen wendet sie nicht erneut an, und eine spätere Änderung im laufenden Betrieb, etwa
  eine Rückkehr, bleibt nach einem Neustart bestehen. Das Anwenden gilt auch in einem gesperrten Mandanten
  ([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b)); seine Aufträge ruhen dort. Es braucht
  keine Erlaubnis der Policy; es genügt die Berechtigung, die bei der Einschränkung geprüft wurde, und die Bedingungen
  des ursprünglichen Übergangs gelten als erfüllt. Jedes Anwenden ist ein Audit-Ereignis im Audit des Mandanten mit dem
  Auslöser „System“, der Art und dem Zeitpunkt des Eintrags.
- e) Wirkung: Ein angewendeter Austritt hat alle Folgen nach
  [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität); seine Löschfrist beginnt mit dem
  Zeitpunkt des Eintrags. Eine angewendete Sicherheitssperre hat alle Folgen nach
  [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Ist der letzte Eintrag zu einer
  Identität das Aufheben einer Sicherheitssperre, setzt das Journal keine Sperre; eine Sperre, die der
  wiederhergestellte Stand führt, bleibt, bis der Security Officer sie erneut aufhebt. Eine geänderte Zuordnung ist
  danach von der bisherigen Identität gelöst; die neue Zuordnung entsteht nicht aus dem Journal. Eine erneut angewendete
  Löschung ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)) geht jedem Eintrag zu
  demselben Objekt vor, und ein Eintrag zu einem Objekt, das der wiederhergestellte Stand nicht führt, ändert nichts.
  (Vorschlag, offen für den Auftraggeber)
- f) Offene Aufträge: Ein offener Auftrag, dessen Sollzustand ein angewendeter Eintrag überholt, ändert in keinem Ziel
  etwas; maßgeblich ist der Sollzustand nach dem Anwenden
  ([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung)).
- g) Anhalten nach Restore: Nach einem Restore, den der Betreiber bei der Initialisierung nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  angibt, hält das Framework in jedem Mandanten jeden Provisionierungsauftrag an, der in einem Ziel ein Konto anlegt
  oder aktiviert oder eine Zuordnung herstellt (erlaubender Auftrag), bis die Freigabe nach h) erfolgt. Das gilt für die
  offenen Aufträge des Sicherungsstands und für jeden erlaubenden Auftrag, der im Mandanten bis zur Freigabe entsteht.
  Entziehen, Deaktivieren, Löschen und Austritte laufen sofort. Verlangt ein Auftrag beides, führt das Framework die
  einschränkenden Operationen aus und hält die erlaubenden an; erfolgreich ist er erst nach ihnen. Ein Auftrag, der
  allein Stammdaten ändert, läuft. Das Anhalten ist weder dauerhafter Fehlerstatus noch Quarantäne und verbraucht keine
  Wiederholungen. Es gilt auch ohne Ablage. Solange ein Mandant angehaltene Aufträge hat, meldet das Framework das.
  (Vorschlag, offen für den Auftraggeber)
- h) Freigabe: Angehaltene Aufträge gibt allein ein Principal frei, dem im Mandanten die Systemrolle `security-officer`
  ([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)) zugeteilt ist, dem die Policy
  das Freigeben ausdrücklich erlaubt
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i)) und der die Bedingung nach
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erfüllt; die Freigabe ist eine
  entscheidende Handlung. Sie erfolgt im laufenden Betrieb, gilt allen angehaltenen Aufträgen des Mandanten und beendet
  für ihn das Anhalten. Ausgenommen sind Aufträge zu einer Identität der Person des Freigebenden
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)): Sie bleiben angehalten, bis
  eine andere Person mit der Systemrolle sie freigibt. Ein freigegebener Auftrag läuft mit dem dann geltenden
  Sollzustand. Freigabe und abgewiesene Freigabe sind auditiert. (Vorschlag, offen für den Auftraggeber)
- i) Abfrage: Die angehaltenen Aufträge eines Mandanten sind berechtigt (Deny-by-default,
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) abfragbar, mit Ziel, Kennung der
  Identität, verlangten Operationen und Zeitpunkt des Anhaltens, nur Daten des Mandanten des Aufrufs
  ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Sicherung S; danach im Verlustfenster eine Sicherheitssperre der Identität A, der
  Austritt von B, das Lösen der Zuordnung von Principal P und das Beenden einer Zuweisung von C, jede bestätigt. Wenn:
  die Datenhaltung auf S zurückgesetzt und mit Restore-Angabe initialisiert wird. Dann: ist vor der ersten bedienten
  Anfrage A gesperrt, B ausgetreten mit allen Folgen, P keiner Identität zugeordnet und die Zuweisung von C beendet;
  jedes Anwenden steht im Audit des Mandanten mit dem Auslöser „System“.
- **Boundary (offener Auftrag):** Gegeben: S enthält offene Aufträge, die das Konto von B aktivieren und die Zuordnung
  aus der Zuweisung von C herstellen. Wenn: nach dem Restore initialisiert wird. Dann: aktiviert kein Auftrag das Konto
  von B und ordnet keiner die Zuordnung von C zu; die Aufträge, die beides entziehen, laufen sofort und werden durch
  Lesen verifiziert.
- **Boundary (Anhalten und Freigabe):** Gegeben: Nach dem Restore mit Restore-Angabe ein Auftrag, der für die Identität
  D ein Konto anlegt, und ein Auftrag, der eine Zuordnung von E entzieht. Wenn: beide anstehen, die angehaltenen
  Aufträge abgefragt werden und danach der Security Officer freigibt. Dann: wartet der erste bis zur Freigabe und
  erscheint in der Abfrage, der zweite läuft sofort; nach der Freigabe läuft der erste mit dem dann geltenden
  Sollzustand, und die Freigabe steht im Audit.
- **Boundary (gemischter Auftrag):** Gegeben: Nach dem Restore ein Auftrag, der in einem Ziel eine Zuordnung entzieht
  und eine andere herstellt. Wenn: er ansteht. Dann: wird der Entzug sofort ausgeführt, die Zuordnung erst nach der
  Freigabe, und der Auftrag gilt bis dahin nicht als erfolgreich.
- **Boundary (Neustart ohne Restore):** Gegeben: Eine Sicherheitssperre und ein Austritt, die der Security Officer bzw.
  eine Rückkehr im laufenden Betrieb wieder aufgehoben haben. Wenn: das Framework ohne Restore neu initialisiert wird.
  Dann: wendet es keinen Eintrag erneut an, beide Identitäten bleiben aktiv, und kein Auftrag wird angehalten.
- **Boundary (Restore ohne Angabe):** Gegeben: Der Fall des Happy Path. Wenn: ohne Restore-Angabe initialisiert wird.
  Dann: sind alle vier Einschränkungen angewendet, und kein Auftrag wird angehalten.
- **Boundary (Aufheben einer Sperre):** Gegeben: Eine Identität F, deren Sperre S führt und im Verlustfenster aufgehoben
  wurde, und eine Identität G, deren Sperre im Verlustfenster gesetzt und wieder aufgehoben wurde. Wenn: nach dem
  Restore initialisiert wird. Dann: ist F gesperrt, bis der Security Officer erneut aufhebt, und G nicht gesperrt.
- **Boundary (Ablage nicht erreichbar):** Gegeben: Die Ablage ist nicht erreichbar. Wenn: eine Identität gesperrt wird
  und die Ablage danach zurückkehrt. Dann: gilt und bestätigt das System die Sperre sofort, meldet den Rückstand und
  holt den Eintrag nach der Rückkehr nach.
- **Negative (Freigabe):** Gegeben: Angehaltene Aufträge, darunter einer zur Identität des Security Officers. Wenn: ein
  Principal ohne die Systemrolle, ein Security Officer ohne Erlaubnis der Policy, ein Principal einer Dienstidentität
  und der Security Officer für den Auftrag seiner eigenen Person freigeben. Dann: wird jede Freigabe mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert, und die Aufträge bleiben angehalten.
- **Negative (Inhalt):** Gegeben: Im Verlustfenster eine Zuweisung, eine Reaktivierung und eine neue Zuordnung. Wenn:
  nach dem Restore initialisiert und das Journal mit einem Payload-Scanner mit synthetischen Personendaten und
  Principal-Kennungen geprüft wird. Dann: steht keine der drei Änderungen im Journal, keine lebt wieder auf, und der
  Scanner findet nichts.
- **Negative (Rückstand):** Gegeben: Eine Sperre bei nicht erreichbarer Ablage, danach der Verlust der Datenhaltung vor
  dem Nachholen. Wenn: nach dem Restore initialisiert wird. Dann: war der Rückstand vor dem Verlust gemeldet, und die
  Sperre gilt nach dem Restore nicht
  ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)).

**Out-of-Scope:** Erweiternde Änderungen im Verlustfenster bleiben verloren, und eine Einschränkung, der im
Verlustfenster eine erweiternde Änderung folgte (etwa Austritt und Rückkehr), gilt nach dem Restore wieder; Grund: Das
Journal hebt keine Einschränkung auf. Nicht im Journal und weiter auf dem Sicherungsstand: Beziehungen und Attribute,
aus denen Rechte folgen ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)), Rollenänderungen
([LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)), Stände eines Berechtigungsmodells,
Ausnahmen der Funktionstrennung, Mandantensperren
([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)) und das Entfernen eines Ziels
([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m)); Grund: Der Antrag beschränkt das Journal auf die
Einschränkungen einer Identität, die das Lastenheft heute ausdrücklich verloren gibt. Ein Konto, das ein Auftrag vor dem
Ausfall im Ziel schon angelegt oder aktiviert hat, behandelt der Abgleich nach
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung), nicht das Journal. Das Kürzen des Journals, die
Beendigung ausgestellter Tokens und Sitzungen
([LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), Out-of-Scope) und eine Sperre interner
Entscheidungen nach einem Restore.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Abschnitt „Ablage außerhalb der Datenhaltung“: Die Ablage führt auch das Journal der Einschränkungen; eine Einschränkung wird bestätigt, wenn ihr Eintrag in der Ablage steht oder sein Rückstand gemeldet ist; „Alle Zusagen …, dass etwas nach einem Restore erneut angewendet wird“, gelten auch für das Journal nur mit Ablage |
| [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) | Angehaltener Auftrag nach Restore als eigener Zustand neben dauerhaftem Fehlerstatus und Quarantäne; Ausführung der einschränkenden Operationen eines gemischten Auftrags; c) das Anhalten und die Freigabe als Ergebnis im Audit |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | d) Audit des Anwendens je Eintrag mit dem Auslöser „System“; j) das Freigeben angehaltener Aufträge in die Liste der entscheidenden Handlungen; i) und k) gelten für die Freigabe |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Initialisierung: Reihenfolge „Ablage einschließlich Journal anwenden, dann Anfragen bedienen, offene Aufträge wieder aufnehmen, Läufe und zeitgesteuerte Übergänge“; Restore-Angabe: Aufzählung um das Anhalten erlaubender Aufträge bis zur Freigabe ergänzen; Kriterium „Restore-Angabe“ um das Anhalten ergänzen |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) | Letzten Satz ersetzen. Bisher: „Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gelten die Zuordnungen des Sicherungsstands; eine danach gelöste oder geänderte Zuordnung lebt wieder auf.“ Neu: „Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gelten die Zuordnungen des Sicherungsstands mit den danach gelösten und geänderten aus dem Journal der Einschränkungen: Eine gelöste bleibt gelöst, eine geänderte ist von der bisherigen Identität gelöst; eine danach neu entstandene Zuordnung und das Ziel einer Änderung gehen verloren.“ |
| [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Satz zum Restore unter `SECURITY_HOLD` ersetzen. Bisher: „Nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) gilt eine im Verlustfenster gesetzte Sicherheitssperre nicht; der Betreiber setzt sie erneut.“ Neu: „Eine Sicherheitssperre und ein Austritt gelten nach einem Restore ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)) auch, wenn sie im Verlustfenster liegen; ein Aufheben im Verlustfenster setzt keine Sperre, hebt aber eine im Sicherungsstand bestehende nicht auf.“ Satz „Jeder Übergang unterliegt der Policy … ausgenommen sind zeitgesteuerte Übergänge“ um das Anwenden des Journals ergänzen |
| [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | b) Das Anwenden des Journals gilt auch im gesperrten Mandanten, die daraus entstehenden Aufträge ruhen; c) Aufzählung der Daten, die mit dem Mandanten entfernt werden, um seine Einträge im Journal ergänzen |
| [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | g) Freigabe angehaltener Aufträge als Aufgabe der Systemrolle; Abfrage der angehaltenen Aufträge als Berechtigung |
| [LH-FA-48](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e) | Das Anwenden des Journals geht den zeitgesteuerten Übergängen voran; ein aktivierender Übergang, dessen Voraussetzung ein angewendeter Eintrag aufhebt, entfällt |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | Das Anwenden des Journals in die Wege ohne eigene Erlaubnis der Policy aufnehmen, mit der bei der Einschränkung geprüften Berechtigung |
| [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Port der Ablage um die Einträge des Journals erweitern; für eigene Ablage-Adapter ist das eine inkompatible Änderung nach [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) |
| [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | Satz „Sperrvermerke, Sperren und Ausnehmungen liegen ohne Begründungstexte außerhalb der wiederherzustellenden Datenhaltung“ um das Journal ergänzen, das nur Kennungen trägt |
| [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | a) um „eine Einschränkung nach dem Stand der Sicherung wird erneut angewendet“ ergänzen; Messmethode nach Abschnitt 5; das Recovery Time Objective nach b) bleibt |
| [LH-QA-32](../../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | Pflichtfall Sicherheitssperre und Austritt im Verlustfenster mit Wirkung im Ziel nach dem Restore |
| [LH-QA-37](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) | Pflichtfall: abgewiesene Freigabe angehaltener Aufträge ohne die Systemrolle, ohne Erlaubnis der Policy, über eine Dienstidentität und für die eigene Person |
| Abschnitt 6 des Lastenhefts (Glossar) | Neuer Eintrag „Journal der Einschränkungen“; Eintrag „Security Officer“ um die Freigabe angehaltener Aufträge ergänzen |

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
Eintrag im Journal wird als Rückstand gemeldet, und eine Freigabe durch einen Principal ohne die Systemrolle wird
abgewiesen; ein entfernter Fall lässt das Gate fehlschlagen.

Das Recovery Time Objective nach [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b)
bleibt bei höchstens 1 Stunde: Das Anwenden des Journals liegt im vorhandenen Schritt der Initialisierung vor der
bestätigten Konsistenzprüfung; die Freigabe folgt im laufenden Betrieb und zählt nicht dazu.

Annahme, nicht gemessen: Das Anwenden des Journals passt für das Verlustfenster nach
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) und den Datenumfang von
[LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance) in das Recovery Time Objective. Hält die Annahme
nicht, weist die Messung nach [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) das
RTO als überschritten aus; der Auftraggeber entscheidet dann über das RTO oder den Umfang des Journals mit einer
Änderung des Lastenhefts. Ebenso nicht gemessen ist die zusätzliche Dauer einer Einschränkung durch das Schreiben in die
Ablage nach c); sie fällt unter die Messung nach [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance).

## 6. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Der Antrag [CR — Providerneutrale
kryptografische Identitätsnachweise](CR-kryptografische-identitaetsnachweise.md) und der Antrag [CR —
Fachdomänenunabhängige dynamische Policy-Entscheidungen](CR-dynamische-blf-policy.md) stützen ihren Wiederanlauf für die
IAM-Daten auf die Wiederanlaufsperre nach
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
die dieser Antrag einführt, und ändern
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) und
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ebenfalls; der Antrag [CR —
Fachdomänenunabhängige Provisionierung](CR-fachdomaenenunabhaengige-provisionierung.md) nennt die Ablage als maßgebliche
Grundlage nach einem Restore. Angenommen wird zuerst dieser Antrag, danach der zu den Identitätsnachweisen, danach der
zur dynamischen Policy; der später angenommene Antrag führt die Änderungen derselben Anforderung im selben Commit
zusammen. Der Antrag [CR — Personen im Berechtigungsexport](CR-personen-im-berechtigungsexport.md) ist davon unabhängig.
(Vorschlag, offen für den Auftraggeber)

## 7. Offene Entscheidungen

- Ob die Anforderung eine eigene Kennung erhält oder in
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  aufgeht.
- Ob weitere Einschränkungen in das Journal gehören, etwa Mandantensperren und Beziehungen, aus denen Rechte folgen.
- Ob die Freigabe statt beim Security Officer bei einer eigenen Berechtigung liegt.
