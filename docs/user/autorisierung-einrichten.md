# Autorisierung einrichten: Principals zuordnen, Berechtigungsmodell, eigene Vorteile und Regelpakete

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Verantwortlichen eines Mandanten, der Berechtigungen und Identitäten verantwortet, und für den
Entwickler/Integrator, der die Policy in seine Komposition einbindet
([Eine Anwendung aus dem Framework zusammensetzen](komposition.md)).

## 1. Wer entscheidet

Das Framework entscheidet selbst, wer was darf. Dafür fragt es den Port `PolicyPort`. Ausgeliefert ist die Umsetzung
`blf-policy`: Sie läuft in Ihrem Prozess, ohne eigenen Dienst und ohne zweiten Datenbestand, und entscheidet aus dem
**Berechtigungsmodell** des Mandanten. Ohne angebundene Umsetzung endet der Start mit `PORT_NOT_CONFIGURED`.

- Ohne zutreffende Erlaubnis ist alles verweigert. Solange kein Modell aktiv ist, ist jede Entscheidung eine
  Verweigerung.
- Ein Verbot geht jeder Erlaubnis vor.
- Berechtigungen aus dem Sicherheitskontext sind nur Eingabe. Eine Berechtigung einer Rolle erlaubt nur, was eine Regel
  des Modells an sie knüpft.
- Vier-Augen-Regeln, Mandantentrennung und die Rechtegrenze der Ziele gelten zusätzlich. Keine Erlaubnis hebt sie auf.

## 2. Einem Principal eine Identität zuordnen

Ein Principal ist durch Aussteller und Kennung bestimmt. **Welche Identität er ist, führt allein das Framework**, je
Mandant höchstens eine; eine Identität kann mehrere Principals haben. Weder ein Claim im Token noch Ihr Driving Adapter
legt das fest: Nennt der Sicherheitskontext eine Identität, die von der Zuordnung abweicht, auch bei einem Principal
ohne Zuordnung, wird der Aufruf mit `IDENTITY_CONTEXT_MISMATCH` abgewiesen. Binden Sie dafür den Port
`LookupKeyProvider` an; ohne den nötigen Schlüssel endet der Aufruf mit `PRINCIPAL_KEY_UNAVAILABLE`.

Ist die zugeordnete Identität nicht aktiv, ihr Austritt fällig oder sie gelöscht, darf der Principal weder lesen noch
ändern. **Entscheidende Handlungen** (etwa Genehmigen, Freigeben, Rezertifizieren) verlangen eine zugeordnete, aktive
Identität der Art `PERSON`.

### 2.1 Start eines Mandanten

Ein neuer Mandant ist im **Startzustand**: Ein Principal, dem die Policy `principal.link.manage` erlaubt, ändert
Zuordnungen direkt, auch ohne eigene Identität (mit der ausgelieferten Policy über eine Berechtigung seines
Sicherheitskontexts, Abschnitt 3.2).

1. Legen Sie die ersten Identitäten an.
2. Ordnen Sie ihnen Principals zu. Den eigenen Principal ordnet niemand zu.
3. Beachten Sie das Ende: Der Startzustand endet, sobald **zwei verschiedene Personen** eine Zuordnung haben oder
   hatten, auch nacheinander. Er kehrt nicht von selbst zurück.

Entscheidende Handlungen sind erst mit einer Zuordnung möglich. Geben Sie den ersten beiden Personen die Berechtigungen
zum Anfordern und Zustimmen (Abschnitt 2.2), sonst lässt sich keine dritte zuordnen.

Auch ein technischer Principal an einer Dienstidentität, deren Verantwortliche keinen Principal hat, zählt als zweite
Person und beendet den Startzustand.

### 2.2 Danach: Anfordern und Zustimmen

Danach braucht jedes Zuordnen, Ändern und Lösen eine zweite Person.

1. Eine Person fordert an (`principal.link.manage`), einzeln oder als Liste.
2. Eine andere Person stimmt zu (`principal.link.approve`). Die Zustimmung gilt der ganzen Liste; ist ein Eintrag
   unzulässig, ändert sich nichts.
3. Keiner von beiden ist die Person einer betroffenen Identität, und keiner ordnet den eigenen Principal zu.

Eine offene Anforderung kann der Anfordernde zurückziehen und ein zur Zustimmung Berechtigter ablehnen. Sie verfällt
nach der Antragsfrist und entfällt, wenn der Anfordernde in die Sicherheitssperre wechselt.

**Planen Sie genug Personen ein:** Eine Änderung braucht zwei handlungsfähige Personen neben der betroffenen Identität.
Teilen Sie die beiden Berechtigungen rechtzeitig mindestens drei Personen zu.

### 2.3 Startzustand wieder öffnen (Betreiber)

Fehlen die Personen dafür, etwa nach einem Austritt oder dem Wegfall eines Ausstellers, öffnet **allein der Betreiber**
den Startzustand befristet: über den Port `PrincipalBootstrapPort` mit Mandant, einer Kennung der Öffnung und ihrem
Ende, höchstens 24 Stunden später. `close` schließt vorzeitig. Beides wirkt im laufenden Betrieb in allen Instanzen und
steht im Audit. Sie brauchen danach noch einen Principal, dem die Policy das Zuordnen erlaubt; notfalls aktivieren Sie
dafür einen neuen Stand des Modells (Abschnitt 3.3).

**Pflicht:** Der Port nimmt keinen Sicherheitskontext, und das Framework prüft weder Anlass noch Aufrufer. Sichern Sie
den Auslöser so ab, dass nur der Betreiber ihn erreicht, kein Principal und keine Mandantenkonfiguration. Wiederholen
Sie Aufrufe nie selbsttätig: Nach einem Restore kann eine Wiederholung eine neue Öffnung sein.

**Restrisiko:** Im Startzustand, auch im wieder geöffneten, kann eine berechtigte Person allein jeder Identität außer
denen der eigenen Person Principals zuordnen, in deren Namen handeln und so eine scheinbar zweite Person schaffen.
Diese Zuordnungen bleiben bestehen. Prüfen Sie sie nach dem Schließen.

## 3. Das Berechtigungsmodell (ausgelieferte Policy)

### 3.1 Was das Modell enthält

- **Regeln:** Erlaubnis oder Verbot für Aktionen auf einer Ressource, wahlweise an eine Berechtigung einer Rolle, an
  einen Weg über Beziehungen zur handelnden Identität und an eine Bedingung über Attribute, Principal und Aufruf
  geknüpft. Skripte gibt es nicht.
- **Ziel einer Beziehung:** Eine Erlaubnis für `relation.*` nennt das Ziel, notfalls ausdrücklich „jedes“ (`ANY`);
  sonst wird der Stand nicht aktiviert.
- **Geschützte Attribute:** je Attribut, ob es beim Lesen ausgeblendet oder der Abruf verweigert wird.
- **Prüffälle:** erwartete Entscheidungen mit eigener Ausgangslage. Ohne Prüffall oder mit einem scheiternden wird der
  Stand nicht aktiviert (`POLICY_MODEL_TESTS_FAILED`).

Fehlt ein Wert, den eine Bedingung braucht, trifft ein Verbot zu und eine Erlaubnis nicht. Tiefe und Aufwand einer
Entscheidung sind begrenzt; darüber wird mit `POLICY_LIMIT_EXCEEDED` verweigert.

### 3.2 Das erste Modell

Einen Startweg, der Rechte zuteilt, gibt es nicht. Erstellen und Prüfen des ersten Modells brauchen keine Erlaubnis.

- **Mandant:** Knüpfen Sie die ersten Rechte an Berechtigungen des Sicherheitskontexts, etwa das Anlegen von
  Identitäten, das Zuordnen von Principals und das Vorlegen und Freigeben von Rollen.
- **Pseudonymisierte Attribute in Zielen:** Nehmen Sie eine Regel auf, die dem Provisionierungs-Worker
  (`issuer` = `system`, `principalId` = `provisioning-worker`) die Rückführung `pseudonym.reidentify.target` erlaubt.
  Ohne sie scheitern Anlagen und Änderungen in Zielen, die ein solches Attribut brauchen.
- **Installation:** Die Mandantenverwaltung entscheidet ein eigenes Modell der Installation; ohne aktives ist sie
  verweigert. Seine Regeln stützen sich allein auf Sicherheitskontext und Aufruf, und es erlaubt nur `tenant.manage`,
  `rulepackage.submit` und `policy.model.simulate`.

### 3.3 Aktivieren und Aussperrung

Ein Modell ist ein Regelpaket mit zwei Unterschriften (Abschnitt 8). Das Aktivieren braucht nie eine Erlaubnis der
Policy, ebenso wenig die Übergabe eines Stands, der beide Unterschriften trägt. Darf unter dem aktiven Modell niemand
mehr etwas, erstellen Sie außerhalb einen Stand, lassen ihn von zwei Personen unterschreiben, übergeben und aktivieren
ihn. Folge: Wer die Liste der Freigabeschlüssel ändert, bestimmt, wer solche Stände erzeugt.

### 3.4 Was Sie bereitstellen

Mit `blf-policy` kommen die übrigen Verträge der Autorisierung aus den Modulen des Frameworks und dem
Persistenzadapter. Sie binden zusätzlich `CursorKeyProvider` an (Schlüssel der Cursor der Berechtigungsabfragen) und,
wenn es einen Security Officer geben soll, `SystemRoleProvider`. Er nennt, welcher Principal die Systemrolle
`security-officer` hält; ohne ihn hält sie niemand. Kein Modell und keine Rolle verleiht sie.

## 4. Niemand ändert zu eigenen Gunsten

Zur **eigenen Person** gehören Ihre Identität, die Dienstidentitäten, die Sie verantworten, und alle Principals dieser
Identitäten. Mit der ausgelieferten Policy weist das Framework mit `OWN_ADVANTAGE_REJECTED` ab, was dieser Person ein
Recht gibt, ein Verbot gegen sie beendet oder für sie neu ein Konto oder eine Zuordnung in einem Ziel verlangt.

Praktisch heißt das:

- Abteilung, Gruppenmitgliedschaft oder ein anderes Attribut, aus dem Rechte oder Konten folgen, pflegt für Sie eine
  andere Person, auch nicht Sie selbst über einen zweiten Principal.
- Sie legen weder eine Gruppe an, die ein bestehendes Objekt besitzt und Sie als Mitglied führt, noch eine eigene
  Dienstidentität mit einem solchen Attribut. Rechte am neu angelegten Objekt selbst bleiben möglich.
- Eine Rollenänderung, die Ihnen etwas bringt, können Sie weder vorlegen noch freigeben.
- Eine eigene Zuweisung entziehen oder verkürzen Sie nicht, wenn damit ein Verbot gegen Sie endet.
- Wer einen Prozess auslöst, gewinnt über ihn nichts: Die Änderung wird abgewiesen, und über eine so entstandene
  Zugriffsanfrage entscheidet die auslösende Person nicht.

Unabhängig davon gilt: Niemand weist sich eine Rolle direkt zu, und niemand benennt sich selbst als verantwortlich
oder prüfend. Planen Sie deshalb für jede Pflegeaufgabe mindestens zwei Personen mit zugeordneter Identität ein. Ein
Principal ohne Identität hat keine eigene Person; das Framework erkennt ihn nur als Principal.

**Ausnahmen, bei denen andere mit dafür einstehen:**

- Änderungen der Abbildung und der Erstübernahme eines Ziels werden nicht auf eigene Vorteile geprüft; dort braucht es
  zwei Personen ([Ziele und Quellen](ziele-und-quellen.md#3-ein-ziel-einrichten-und-ändern)). Für das, was allein wegen
  der Freigabe folgt, gelten beide nicht als auslösend.
- Dasselbe gilt für das, was allein wegen des Aktivierens eines Regelpakets folgt, das zwei verschiedene Personen mit
  Identität unterschrieben haben.
- Wer für sich selbst eine Rolle beantragt und von anderen genehmigt bekommt, gilt für deren Folgen nicht als
  auslösend; die Genehmigenden schon.

**Unbestimmte Werte.** Wirkt erst die Neuberechnung eines Attributs zu Gunsten einer auslösenden Person, gilt der Wert
als unbestimmt: Aus ihm folgt weder Recht noch Konto, und ein Verbot, das ihn liest, trifft zu, auch für Unbeteiligte.
Eine unbeteiligte Person mit `calculated.value.confirm` sieht den Wert in der Vorschau und bestätigt ihn
(`UndeterminedValuePort`, eine entscheidende Handlung). Haben sich die Eingaben geändert, braucht es eine neue
Vorschau.

### 4.1 Attribute nicht zur Selbstpflege freigeben

**Geben Sie Attribute, aus denen Regeln Rechte, Konten oder Zuordnungen in Zielen ableiten, nicht zur Selbstpflege
frei.** Folgt ein Recht, ein Konto oder eine Zuordnung erst aus einem selbst gepflegten Attribut zusammen mit einer
genehmigten Rolle, **sieht die genehmigende Person das nicht**. Wer eine Rolle genehmigt, lässt alles zu, was die
freigegebenen Regeln aus ihr und den vorhandenen Angaben folgen lassen.

Welche Attribute das sind, folgt aus Modell, Regeln und Abbildungen. Für das Modell nennt `checkModel` sie
(Abschnitt 6).

## 5. Eine eigene Policy

Sie können `PolicyPort` selbst umsetzen ([Einen eigenen Adapter schreiben](eigenen-adapter-schreiben.md)). Ihre
Umsetzung besteht die Vertragsfälle: ohne zutreffende Erlaubnis und bei nicht auswertbarer Policy verweigern, keinen
Entzug durch Zwischenspeicher verzögern, Mandanten trennen und nicht aktive Identitäten verweigern. Wie ihre
Festlegungen entstehen, bestimmen Sie.

**Dann fehlt:**

- Berechtigungsmodell, Prüffälle, `checkModel` und Simulation,
- die Berechtigungsabfragen (`PolicyQueryPort` ist nicht angebunden),
- die Prüfung auf eigene Vorteile bei den Änderungen eines Principals, sowohl für Rechte als auch für Konten und
  Zuordnungen in Zielen. Das Framework stellt diesen Schutz dann nicht her.

**Weiter gilt:** die Vier-Augen-Regeln, die Bedingung entscheidender Handlungen, das Verbot der Selbstbenennung und der
direkten Selbstzuweisung sowie der Ausschluss auslösender Personen. Die Hintergrundverarbeitung verschafft ihnen auch
kein Konto und keine Zuordnung in einem Ziel. Läufe führender Quellen halten für Beteiligte vorsichtshalber mehr
zurück.

## 6. Berechtigungen prüfen und erklären

Der Port `PolicyQueryPort` (ausgelieferte Policy) beantwortet, wer was darf:

| Operation | Zweck |
|---|---|
| `check`, `explain` | eine Entscheidung abfragen bzw. mit den zutreffenden Regeln erklären |
| `objects`, `identities` | Objekte einer Identität bzw. Identitäten zu einem Objekt auflisten |
| `checkModel`, `simulate` | einen Entwurf prüfen und gegen den aktiven Stand vergleichen |

Abfragen über andere brauchen `policy.query`; was Sie nicht lesen dürfen, erscheint nicht. Für abwesende Identitäten
bleiben Regeln über Principal und Aufruf unberücksichtigt; `POSSIBLE` ist dann keine Erlaubnis.

Rechte aus Beziehungen oder Bedingungen erfassen **weder Funktionstrennung noch Rezertifizierung noch
Berechtigungsbericht**. Fragen Sie sie über diesen Port ab.

## 7. Was ohne Erlaubnis wirkt und was bei Ausfall der Policy geschieht

Ist die Policy nicht auswertbar oder nicht erreichbar, werden Aufrufe mit `POLICY_UNAVAILABLE` verweigert;
asynchrone Verarbeitung, die sie braucht, versucht es erneut. Ohne eigene Erlaubnis und auch bei einem Ausfall wirken
dagegen:

- zeitgesteuerte Übergänge samt Provisionierung (etwa Eintritt, Austritt zum Datum, Beginn und Ende einer Zuweisung),
- angeforderte, zeitgesteuerte und freigegebene Läufe führender Quellen,
- der Entzug in Zielen.

Eine später entzogene Berechtigung hält also keinen vorgesehenen Übergang auf; entfernen Sie dafür das Datum oder die
Zuweisung.

Auch das Zurückschreiben berechneter Attribute und die Befehle von Prozessen brauchen keine eigene Erlaubnis. Muss
dabei auf eigene Vorteile geprüft werden und ist das Modell nicht auswertbar, wird später wiederholt.

**Prozesse** wirken auf der Grundlage ihres freigegebenen Regelpakets. Ausnahme: Ein Abgleichs- oder
Korrelationsmerkmal ändert ein Prozess nur, wenn das Modell es diesem Prozess ausdrücklich erlaubt; die Erlaubnis gilt
auch für spätere freigegebene Stände. Rufen Sie aus einer Activity eines Prozesses keine ändernden Driving Ports auf.
Arbeit, die eine Activity an bestehende Thread-Pools, an einen anderen Prozess oder über REST weitergibt, erkennt das
Framework nicht: Sie läuft mit ihrem Principal und ohne auslösende Personen.

## 8. Regelpakete freigeben und aktivieren

Jede Änderung eines Regelpakets, auch eines Berechtigungsmodells, einer Prozessdefinition oder einer
Funktionstrennungsregel, braucht **zwei Unterschriften**.

- Ersteller und Freigebender unterschreiben mit je einem zugelassenen Schlüssel, dem Ihre Liste einen Principal
  zuordnet. Wer erstellt und freigegeben hat, folgt allein aus den Schlüsseln.
- Beide sind verschiedene Principals und, soweit zugeordnet, nicht dieselbe Person.
- Die Unterschrift nennt **die Installation** (`INSTALLATION_ID`) **und den Mandanten** (beim Modell der Installation:
  dass es ihr gehört). Anderswo wird der Stand nicht angenommen, auch bei demselben Schlüssel.

Ablauf mit `RuleCatalogPort`:

1. Der Ersteller unterschreibt; der Stand wird mit dieser Unterschrift übergeben. Dabei vergibt das Framework seine
   Position in der Reihenfolge.
2. Der Freigebende unterschreibt; der Stand wird erneut übergeben.
3. Aktivieren Sie den Stand.

**Reihenfolge:** Aktiviert wird nur ein Stand, der nach jedem bisher aktivierten steht. Ein früherer wird nicht erneut
aktiviert, auch nicht mit neuen Unterschriften. Um zu einem früheren Inhalt zurückzukehren, übergeben Sie ihn unter
neuer Version mit neuen Unterschriften. Ein aktiver Stand endet allein durch einen späteren.

Bei Regelpaketen verlangen Übergabe und Aktivierung `rulepackage.submit` bzw. `rulepackage.activate`. Beim
Berechtigungsmodell braucht nur die Übergabe mit allein der Unterschrift des Erstellers `rulepackage.submit`, solange
ein Modell aktiv ist.

**Liste der Freigabeschlüssel:** Übergeben Sie dem Framework je Mandant und für die Installation die vollständige
Liste beim Start und nach jeder Änderung, am besten mit der ändernden Person. Ändern und Prüfen des Zugriffs darauf
bauen Sie selbst; im Mandanten verantwortet sie der Security Officer. Scheitert das Speichern der Liste, aktiviert
diese Instanz dort nichts, bis eine Übergabe gelingt. Geben Sie allen Instanzen dieselbe Liste.

## 9. Fehlerbilder

| Fehlerkennung | Ursache | Abhilfe |
|---|---|---|
| `IDENTITY_CONTEXT_MISMATCH` | Die genannte Identität weicht von der Zuordnung ab | Zuordnung prüfen oder die Angabe im Driving Adapter weglassen |
| `IDENTITY_CONTEXT_MISSING` | Entscheidende Handlung ohne zugeordnete Identität | Principal zuordnen (Abschnitt 2) |
| `PRINCIPAL_APPROVAL_REQUIRED` | Direkte Änderung außerhalb von Startzustand und Öffnung | Anfordern und zustimmen lassen |
| `PRINCIPAL_LINK_CONFLICT` | Der Principal ist schon zugeordnet | Bestehende Zuordnung ändern |
| `OWN_ADVANTAGE_REJECTED` | Änderung zu Gunsten der eigenen Person | Eine andere Person ändern lassen |
| `FOUR_EYES_VIOLATION` | Dieselbe oder die betroffene Person handelt | Andere Person wählen |
| `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` | Policy nicht auswertbar bzw. Grenze überschritten | Modell und Datenhaltung prüfen, Beziehungswege kürzen |
| `RULE_PACKAGE_NOT_APPROVED` | Unterschrift oder Principal fehlt, dieselbe Person, Übernahme der Liste gescheitert | Unterschriften und Liste prüfen |
| `RULE_PACKAGE_INTEGRITY_FAILED` | Digest, Unterschrift oder Schlüssel ungültig | Neu erstellen und unterschreiben |
| `RULE_PACKAGE_SCOPE_MISMATCH` | Stand für eine andere Installation oder einen anderen Mandanten | Für das richtige Ziel unterschreiben |
| `RULE_PACKAGE_SUPERSEDED` | Der Stand steht vor einem schon aktivierten | Unter neuer Version erstellen |
| `ALLOWLIST_INVALID` | Doppelte Schlüsselkennung oder ein Schlüssel mit verschiedenen Principals | Liste korrigieren |

## 10. Weiterlesen

- [Zugriffe verwalten](zugriffe-verwalten.md): Rollen, Anfragen und Rezertifizierung.
- [Ziele und Quellen](ziele-und-quellen.md): Zielsysteme und führende Quellen einrichten.
- [Betreiber-Eingaben und Restore](betrieb-restore.md): Kennung der Installation, Schlüssel und Wiederherstellung.
