# Lastenheft — Code-first IAM/IGA

**Version:** 0.140.0 (`Major.Minor.Patch`; Entwurf, nicht akzeptiert)
**Status:** Draft
**Autor:** Projektteam (Entwurf mit KI-Unterstützung), **Datum:** 2027-01-02

---

## 1. Zweck und Geltungsbereich

Ziel ist **Open IAM als primär einbettbares, quelloffenes IAM-/IGA-Library-Framework für Kotlin/Java-Anwendungen**, auf
Basis eines wiederverwendbaren, deploymentunabhängigen Kotlin/JVM-Business-Logic-Frameworks (BLF), mit kundenseitig
ausschließlich deklarativ anpassbarer Fachlogik und einem im Code typisiert deklarierten Objektmodell,
Identitätslebenszyklus, Governance, ereignisgesteuerten Prozessen, Berechnungen und Provisionierung.

- a) Abnahmegegenstand der IAM-Funktionen sind die im [Glossar](#glossar-iam-anwendungsfall) genannten
  IAM-Anwendungsfälle, der Lebenszyklus der Identität (LH-FA-32), die Übernahme von Identitäten aus führenden Quellen,
  die Bestandsaufnahme der Zielsysteme, die Organisationsstruktur mit Vorgesetzten, der vorab datierte Eintritt und
  Austritt und die nicht menschlichen Identitäten (LH-FA-45 bis LH-FA-49), die Behandlung fehlerhafter Vermerke der
  Ablage (LH-FA-64), die Autorisierung durch das Berechtigungsmodell mit den Berechtigungsabfragen (LH-FA-50, LH-FA-51)
  sowie die Governance ([IGA](#glossar-iga)): Rollen- und Berechtigungskatalog, Zugriffsanfragen mit Genehmigung,
  Funktionstrennung, befristete Zuweisungen, Rezertifizierung und Berechtigungsberichte (LH-FA-38 bis LH-FA-43 und
  LH-FA-52). Aus dem Access Management ([IAM](#glossar-iam)) gehören Rollenpflege, befristete Zuweisung und
  Autorisierung dazu, eine eigene Anmeldung nicht (§5).
- b) Zum System gehören veröffentlichbare IAM-/IGA-Libraries, der framework- und domänenunabhängige BLF-Kern, die
  Bausteine, aus denen eine Anwendung ihre Komposition bildet (Ports für Bootstrap, Konfiguration und Lifecycle,
  Adapter), sowie IAM-spezifische Backend-Funktionen, die Governance-Funktionen (LH-FA-38 bis LH-FA-43 und LH-FA-52),
  die Funktionen nach LH-FA-45 bis LH-FA-49 und LH-FA-64, die Umsetzung der [Policy](#glossar-policy) mit den
  Berechtigungsabfragen (LH-FA-50, LH-FA-51), die Registrierung der typisierten Objekttypen mit Ableitung von
  Schema-Snapshot und Schemadatei des Persistenzadapters (LH-FA-01, LH-FA-34), die Verwaltung von Regelpaketen und
  Prozessdefinitionen, Integrationsschnittstellen, Berechnungs- und Prozessverarbeitung, fachliches Audit, die
  Pseudonymisierung konfigurierter Attribute (LH-FA-33) sowie die Mandantenfähigkeit mit der Verwaltung der Mandanten
  (LH-FA-36, LH-FA-37).
- c) Das Framework ist ohne Kubernetes, Messaging-Broker, Spring oder Micronaut in einem JVM-Prozess nutzbar. Ohne
  Netzwerk nutzbar ist der Kern; dauerhafte Speicherung braucht eine Umsetzung der Persistenz-Ports, der mitgelieferte
  Persistenzadapter eine Datenbank. Die Komposition bildet die Anwendung: Das Framework liefert Bausteine und
  beschreibt in der Anwenderdokumentation, wie eine Anwendung ihre Komposition bildet, liefert aber keine Komposition
  (siehe [Glossar](#glossar-komposition)); das Verhalten einer Komposition richtet sich nach den Adaptern, die sie
  bindet. Die Referenzanwendung bildet in jedem
  Release die Basiskomposition (alles in einem JVM-Prozess, ohne Broker und Workflow-Server) und eine weitere
  Komposition mit Broker, Workflow-Engine und mehreren Services. Für jede weitere Komposition sind die Parität
  (LH-FA-11, LH-QA-10), die kompositionsübergreifende E2E (LH-FA-22, LH-FA-23, LH-QA-21), die Messung der
  API-Performance (LH-QA-05) und jeder weitere Test- und Messlauf gegen sie in jedem Release Release-Gate; **ein
  separater IAM-Server ist keine Voraussetzung für die Nutzung des Frameworks in einem JVM-Prozess**.
- d) Objekttypen und Felder werden typisiert im Code deklariert, nicht zur Laufzeit (LH-FA-01); Regelpakete und
  Prozessdefinitionen werden über die Metadaten-API der Library gepflegt (typisierte In-Process-API, in einer
  weiteren Komposition zusätzlich deren Schnittstelle); eine vorgegebene Benutzeroberfläche gehört nicht zum System
  (siehe §5).
- e) Jedes Release liefert alles, was dieses Lastenheft für das Framework spezifiziert, darunter alle Adapter
  (Persistenz für PostgreSQL, OIDC, OpenTelemetry, Messaging mit Kafka und mit NATS, Prozess mit Temporal, Integrationen
  für Spring Boot und für Micronaut, führende Quellen aus einer CSV-Datei und aus SAP SuccessFactors, Ablage außerhalb
  der wiederherzustellenden Datenhaltung in PostgreSQL), die Connectoren aller Provisionierungsziele (LH-FA-05 f)), die
  Umsetzung der Policy (LH-FA-50) und das Testkit (LH-FA-16), und weist es mit beiden Kompositionen der
  Referenzanwendung (c)) nach, einen Baustein, den keine von beiden bindet, an eigenen Testaufbauten
  ([Glossar](#glossar-testaufbau)). Jeder dieser Bausteine hat in jedem Release seine Testumgebung und seine E2E
  (LH-QA-21). „Optional“ bezeichnet bei einem Baustein allein die Nutzung durch den Anwender: Er muss ihn nicht
  einbinden, und der Baustein ist weder Voraussetzung für die Nutzung des Frameworks noch Pflichtbestandteil seiner
  Anwendung.
- f) Grundmodell ist die Installation mit mehreren Mandanten (Shared Multi-Tenancy): Eine Installation, die Einheit aus
  Datenhaltung und Prozessen, führt einen oder mehrere Mandanten als getrennte Datenräume mit einem gemeinsamen
  Typbestand. Mandantenkontext und Isolation legt LH-FA-36 fest, die Verwaltung der Mandanten LH-FA-37; die Trennung
  prüfen LH-FA-23 und LH-QA-07.

### Abgrenzung: Framework, Referenzanwendung, Anwendung

Das Lastenheft unterscheidet, was das Projekt als Framework zusagt, was es als Referenzanwendung zum Nachweis
bereitstellt und was zu einer Anwendung gehört, die das Framework einbettet. Die Begriffe stehen im
[Glossar](#6-glossar).

#### Framework

Die Lieferung des Projekts ist das Framework: die veröffentlichte Library mit allem, was die hexagonale Architektur
ausmacht, dem BLF-Kern, der Anwendungsschicht (den IAM-/IGA-Modulen), den Ports (Driving und Driven) und den Adaptern,
dazu dem Werkzeug (Testkit). Das Lastenheft sagt dem Framework seine Funktionen und
Qualitäten zu. Jede Anforderung in §3 und §4 gilt ihm, soweit sie nicht ausdrücklich einen anderen Gegenstand nennt;
nennt sie einen Teil (Kern, Anwendungsschicht, Port, Adapter, Werkzeug), gilt sie diesem Teil; die Werte einzelner
Qualitätsanforderungen gelten nach ihrem Wortlaut für die Referenzanwendung und ihre weiteren Kompositionen.

#### Referenzanwendung

Die Referenzanwendung ist eine vom Projekt bereitgestellte, lauffähige Anwendung und Nachweisträger: Sie trägt die
Abnahmetests und Messungen (LH-FA-10, LH-QA-05, LH-QA-06, LH-QA-08, LH-QA-21) und ist Teil des Release-Nachweises. Sie
gehört nicht zur Lieferung und nicht zum Framework; sie weist die Zusagen für das Framework nach und trägt keine
eigene. Welche Werkzeuge und Produkte ihre Bestückung einsetzt, legt das Lastenheft nicht fest; die gemessenen Werte
gelten für sie und für kein anderes Programm.

#### Anwendung

Eine Anwendung ist ein Programm, das das Framework einbettet. Was sie über die Ports des Frameworks hinaus tut, legt das
Lastenheft nicht fest. Das gilt auch für das Schema ihrer Datenhaltung: Das Framework leitet aus den Typen die
Schemadatei des Persistenzadapters ab (LH-FA-34); Anlegen, Migrieren und Aktuellhalten des Schemas und die
Veröffentlichung eines neuen Stands der Typen ohne Neustart sind nicht Gegenstand des Lastenhefts. Eine Änderung der
Typen ist ein neues Release der Anwendung und gilt ab der Initialisierung mit diesem Release (LH-FA-01).

#### Rollen

Der Entwickler/Integrator (§2) bettet das Framework ein und deklariert die Typen im Code. Der Plattformbetreiber (§2)
betreibt die Installation. „Betreiber“ meint im Lastenheft den Plattformbetreiber.

**Abnahmeverständnis:** Jedes funktionale Kriterium besitzt Happy Path, Boundary, Negative und expliziten Out-of-Scope.
Die Szenarien sind Soll-Kriterien für die Abnahme, keine Behauptung bereits bestandener Tests. Die Zielwerte der
Qualitätsanforderungen sind vereinbart und stehen in der jeweiligen Anforderung; LH-QA-39 und LH-QA-40 setzen noch
keinen Zeitwert.

## 2. Stakeholder

| Stakeholder | Rolle | Erwartung |
|---|---|---|
| Plattformbetreiber | Betrieb und Sicherheit | Kontrollierbare Deployments, Wiederanlauf und Diagnose |
| Kundenadministrator | Regelkonfiguration | Eigene Regeln, Berechnungen und Prozesse über die Metadaten-API ohne Anwendungsprogrammierung; die Objekttypen werden im Code deklariert |
| IAM-Fachverantwortliche | Prozess- und Governance-Owner | Nachvollziehbare Identitäts- und Berechtigungsprozesse |
| Entwickler/Integrator | Framework-Embedding, API- und Connector-Nutzer | Typisierte Deklaration von Objekttypen und Feldern im Code, In-Process-API, versionierte Verträge und stabile Erweiterungspunkte |
| Auditor | Prüfung | Unveränderbar nachvollziehbare fachliche Ereignisse |
| Datenschutzbeauftragter des Auftraggebers | Rechtliche Einordnung | Bestätigt vor der Abnahme die rechtliche Einordnung nach der Datenschutz-Grundverordnung einschließlich der Wirkung der Pseudonymisierung (LH-RB-12, LH-FA-33) |

## 3. Funktionale Anforderungen

### 3.1 Framework

Anforderungen, deren Gegenstand die Funktion des Frameworks ist (§1, Abgrenzung). Die Referenzanwendung kommt hier nur
als Träger eines Nachweises vor.

#### LH-FA-01 — Typisiertes Objektmodell im Code

**Beschreibung:** Das Framework nimmt Objekttypen, Felder, Referenzen und Kardinalitäten als typisierte Deklarationen im
Code entgegen (Kotlin; Java-Typen über Annotationen), aus dem Typmodul der Anwendung, aus den Typmodulen seiner
fachlichen Module und aus denen fachlicher Module außerhalb des Frameworks (LH-FA-62).

- a) Das Framework registriert die Typen bei der Initialisierung (LH-FA-09) und leitet daraus Validierung, Persistenz
  (LH-FA-34) und einen unveränderlichen, versionierten Schema-Snapshot ab. Datentyp und Pflichtfeld ergeben sich aus dem
  Typ des Feldes (ein nicht nullbares Feld ist Pflicht); Wertebereich, Eindeutigkeit und Pseudonymisierung (LH-FA-33)
  sind optionale Ergänzungen am Feld. Der Snapshot gilt für die ganze Installation und damit für jeden Mandanten:
  Mandanten unterscheiden sich nicht in den Typen, und die Eindeutigkeit gilt je Mandant (LH-FA-36).
- b) Ein neues Feld oder ein neuer Typ ist eine Codeänderung im Typmodul und damit ein neues Release dieser Typen, das
  ab der Initialisierung mit ihm gilt; kein Workflow zur Laufzeit legt Typen oder Felder an oder ändert sie. Eine
  Veröffentlichung eines Stands der Typen und ein Nachladen in der laufenden Anwendung gibt es nicht.
- c) Die Typen der fachlichen Module des Frameworks (etwa Identität, Rolle und Konto) liefert das Framework; einen
  solchen Typ, den das Framework dafür freigibt, kann das Typmodul der Anwendung um eigene Felder erweitern, ohne dass
  das Framework geändert wird. Eine Erweiterung führt kein Pflichtfeld: Eine mit einem Pflichtfeld wird bei der
  Registrierung mit einem strukturierten Fehler samt Feldpfad abgewiesen, und die Initialisierung mit ihr scheitert
  (fail-closed). Die Erweiterung verändert, überschreibt oder entfernt kein Feld des Frameworks. Dasselbe gilt für einen
  Typ eines fachlichen Moduls außerhalb des Frameworks (LH-FA-62), den dieses Modul freigibt: Er ist erweiterbar, ohne
  dass das Modul geändert wird, und die Erweiterung verändert, überschreibt oder entfernt kein Feld des Moduls. Ein Typ,
  den das Modul, das ihn deklariert, nicht freigibt, ist nicht erweiterbar. Einen freigegebenen Typ, auch einen des
  Frameworks, kann außer der Anwendung auch ein anderes fachliches Modul erweitern, das die Anwendung einbindet.
- d) Typdeklarationen enthalten nur Daten und keine Logik (LH-QA-01); Validierungsregeln, berechnete Attribute und
  Prozesse über die Typen bleiben deklarativ und werden als Regelpakete geführt (LH-FA-03, LH-FA-12). Die registrierten
  Typen sind über die Metadaten-API lesbar (Introspection).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Typmodul der Anwendung deklariert einen Objekttyp mit Text-, Zahlen- und Referenzfeld.
  Wenn: das Framework mit diesen Typen initialisiert wird und anschließend eine gültige Instanz über die API angelegt
  wird. Dann: der Snapshot ist bei der Initialisierung aus den registrierten Typen abgeleitet, die Instanz wird gegen
  ihn validiert, mit Schema-Version gespeichert und ist wieder lesbar; der Typ ist über die lesende Metadaten-API
  einsehbar; zur Laufzeit wurde kein Typ und kein Feld angelegt oder geändert.
- **Boundary:** Gegeben: Ein nullbares Feld fehlt und eine erlaubte Referenz-Kardinalität wird exakt erreicht. Wenn: die
  Instanz angelegt wird. Dann: das fehlende nullbare Feld ist zulässig und die Grenzkardinalität wird akzeptiert.
- **Boundary (Wertebereich):** Gegeben: Ein Zahlenfeld mit dem Wertebereich 1 bis 100. Wenn: Instanzen mit dem Wert 1
  und mit dem Wert 100 angelegt werden. Dann: beide Grenzwerte werden akzeptiert.
- **Boundary (Eindeutigkeit):** Gegeben: Ein Textfeld mit der Ergänzung „eindeutig“ und ein Objekt O1 mit dem Wert W.
  Wenn: ein weiteres Objekt desselben Typs mit dem Wert W angelegt wird, und wenn danach O1 gelöscht und erneut ein
  Objekt mit dem Wert W angelegt wird. Dann: wird das weitere Objekt mit einer eindeutigen Fehlerkennung abgelehnt und
  es entsteht keine Instanz; nach dem Löschen von O1 gelingt das Anlegen.
- **Negative:** Gegeben: Ein Pflichtfeld fehlt oder eine Referenz überschreitet die deklarierte Kardinalität. Wenn: die
  Instanz angelegt wird. Dann: die Anfrage wird mit einem strukturierten Validierungsfehler samt Attributpfad abgelehnt;
  es entsteht keine Instanz.
- **Negative (Wertebereich):** Gegeben: Dasselbe Zahlenfeld mit dem Wertebereich 1 bis 100. Wenn: eine Instanz mit dem
  Wert 0 oder mit dem Wert 101 angelegt wird. Dann: die Anfrage wird mit einem strukturierten Validierungsfehler samt
  Attributpfad abgelehnt; es entsteht keine Instanz.
- **Negative (Typdeklaration):** Gegeben: Eine Typdeklaration mit einem nicht unterstützten Datentyp, einer Referenz auf
  einen nicht registrierten Typ oder einer Ergänzung, die für den Datentyp des Feldes nicht zulässig ist. Wenn: der Typ
  registriert wird. Dann: wird die Registrierung mit einem strukturierten Fehler samt Feldpfad abgewiesen; es entsteht
  kein Snapshot, und die Initialisierung mit diesem Typ scheitert (fail-closed).
- **Negative (Logik im Typmodul):** Gegeben: Ein Typmodul enthält ausführbare Logik über Daten hinaus (etwa eine
  Berechnung, einen Zugriff auf Datei, Netz oder Datenbank oder eine Abhängigkeit auf ein Adaptermodul). Wenn: die
  Architekturprüfung läuft. Dann: schlägt der Build mit nachvollziehbarer Verletzung fehl.
- **Negative (Typen zur Laufzeit):** Gegeben: Ein Principal mit allen Berechtigungen. Wenn: er über eine Schnittstelle
  des Systems einen Objekttyp oder ein Feld anlegen, ändern oder entfernen will. Dann: gibt es keine solche Operation;
  die Anfrage wird mit dem dokumentierten Fehler für eine unbekannte Operation abgewiesen, und der Snapshot bleibt
  unverändert.
- **Happy Path (Typerweiterung):** Gegeben: Der Typ Identität des Frameworks ist für Erweiterungen freigegeben, und das
  Typmodul der Anwendung deklariert dazu ein weiteres nullbares Feld. Wenn: das Framework mit dem neuen Release der
  Typen initialisiert wird. Dann: das Feld gehört zum Snapshot des Typs Identität, ohne dass das Framework geändert
  wurde, und ist nutzbar; Anlegen, Lesen, Regeln, Eindeutigkeit und Pseudonymisierung (LH-FA-33) gelten wie bei jedem
  anderen Feld.
- **Boundary (Typerweiterung):** Gegeben: Bestandsobjekte des erweiterten Typs ohne das neue Feld. Wenn: sie gelesen
  werden. Dann: sie bleiben lesbar, das Feld ist ungesetzt, und kein Bestandsobjekt verletzt die Deklaration.
- **Negative (Typerweiterung):** Gegeben: Eine Erweiterung, die ein Feld des erweiterten Typs überschreibt, einen
  Feldnamen doppelt vergibt (auch in zwei Erweiterungen), mit einem Feldnamen des erweiterten Typs kollidiert (auch nach
  einem Versionssprung des Moduls, das ihn deklariert) oder einen Typ erweitert, den das Modul, das ihn deklariert,
  nicht freigibt. Wenn: die Erweiterung registriert wird. Dann: wird die Registrierung mit einem strukturierten Fehler
  samt Feldpfad abgewiesen; es entsteht kein Snapshot, und die Initialisierung mit diesem Typ scheitert (fail-closed);
  eine Kollision nach einem Versionssprung meldet schon die Prüfung im Build.
- **Happy Path (Typerweiterung, Modul außerhalb des Frameworks):** Gegeben: Ein fachliches Modul außerhalb des
  Frameworks gibt einen eigenen Typ für Erweiterungen frei, und das Typmodul der Anwendung und das eines weiteren
  fachlichen Moduls deklarieren dazu je ein weiteres nullbares Feld. Wenn: das Framework mit diesen Typen
  initialisiert wird und das Modul danach ein Objekt ändert, dessen Felder der Erweiterungen gesetzt sind. Dann: Die
  Felder gehören zum Snapshot des Typs und sind nutzbar wie jedes andere, weder Framework noch Modul wurden geändert,
  und die Änderung lässt die Werte der Felder unverändert.
- **Negative (Typerweiterung, Freigabe entfällt):** Gegeben: Eine Erweiterung eines Typs, den das deklarierende Modul
  in einer neuen Version nicht mehr freigibt. Wenn: die Erweiterung registriert wird. Dann: Die Registrierung wird mit
  einem strukturierten Fehler samt Feldpfad abgewiesen, die Initialisierung scheitert (fail-closed), und kein
  Bestandsobjekt ist geändert.

**Out-of-Scope:** Automatische Generierung beliebiger kundeneigener UI-Komponenten; die Definition, Änderung oder
Entfernung von Objekttypen und Feldern durch Administratoren zur Laufzeit (kein Schreiben von Typen über die
Metadaten-API und kein Schema-Entwurf durch Administratoren); die Veröffentlichung eines Stands der Typen und das
Nachladen eines Stands in der laufenden Anwendung ohne Neustart; Logik in Typdeklarationen; das Ändern oder Entfernen
von Feldern des Frameworks oder des freigebenden Moduls durch eine Typerweiterung; die Erweiterung interner Datensätze
des Frameworks (Audit, Lebenszyklus, Aufträge, Outbox); mandantenspezifische Typen (LH-FA-36).

---

#### LH-FA-02 — Objekt- und Relationsverwaltung

**Beschreibung:** Objekte und Relationen können versionskontrolliert angelegt, geändert und gelöscht werden;
Schreibkonflikte verhindern stille Datenverluste. Ein Objekt kann nicht gelöscht werden, solange eingehende Referenzen
auf es bestehen; jede Löschung wird auditiert. Ausgenommen sind die Verweise auf die Vorgesetzte (LH-FA-47) und auf die
verantwortliche Identität einer Dienstidentität (LH-FA-49) sowie, beim Löschen einer Identität, ihre über
Zugriffsanfragen entstandenen Zugriffe (LH-FA-52 g)): Sie hindern das Löschen nicht, und das Löschen entfernt sie
gemeinsam mit dem Objekt, auditiert. Beim Löschen einer Identität hindern außerdem die Beziehungen zu ihren verwalteten
Konten nicht, wenn die Identität im Zustand `DELETED` ist (LH-FA-32) und jedes Konto bestätigt deaktiviert oder gelöscht
ist: Der jüngste Auftrag zum Konto, soweit es einen gibt, ist verifiziert, und das Konto ist deaktiviert bzw., in einem
Ziel ohne Deaktivieren, seine Zuordnungen sind entzogen. Ein offener, in Quarantäne stehender, dauerhaft
fehlgeschlagener oder verworfener jüngster Auftrag hindert, auch einer, dessen Anlage nicht geklärt ist; ein verworfener
lässt sich neu stellen (LH-FA-05 d)). Ein verwaltetes Konto, das das Ziel nicht mehr führt, gilt mit dem verifizierten
Auftrag, der es deaktivieren, seine Zuordnungen entziehen oder es löschen soll, als deaktiviert bzw. gelöscht (LH-FA-05
o)). Ohne diesen Nachweis genügt in zwei Fällen eine ausdrückliche Bestätigung, die genau die betroffenen Ziele nennt:
bei einem nicht bestätigt deaktivierten Konto an einem Ziel, das der Betreiber entfernt hat (LH-FA-05 m)), und bei einem
Ziel, in dem nie ein verwaltetes Konto der Identität bestand, deren jüngster Auftrag dort aber nicht verifiziert ist,
etwa weil das Abgleichsmerkmal ein fremdes Konto trifft (LH-FA-05 j)). „Nie“ gilt allein, wenn die Aufzeichnungen des
Systems es belegen: Sie führen dort weder ein bestehendes noch ein früheres verwaltetes Konto und keinen Nachweis einer
Anlage (LH-FA-05 k)), und kein anlegender Auftrag ist offen oder in seinem Ausgang ungeklärt; sonst hindert das Ziel
weiter. Nach einem Restore (LH-QA-08) zählen die Aufzeichnungen im Stand der Sicherung. Die Bestätigung braucht eine
eigene Berechtigung (Deny-by-default), ist eine entscheidende Handlung (LH-FA-06 j)), die niemand für eine Identität der
eigenen Person vornimmt (LH-FA-06 k)); dafür zählt auch der Stand beim Entstehen der Aufträge zu den genannten Zielen,
sodass auch eine frühere Verantwortliche ausgeschlossen ist. Sie ist auditiert, ebenso ihre Abweisung. Welche Ziele sie
nennen muss, gibt das System dem dazu Berechtigten auf Anfrage an. Sie gilt für ein entferntes Ziel nur, solange es
entfernt ist, für ein Ziel ohne je verwaltetes Konto nur, solange das belegt ist, und immer nur, solange die Identität
im Zustand `DELETED` bleibt. Das Löschen entfernt dann die Aufzeichnungen dieser Konten mit der Identität und verwirft
ihre offenen Aufträge, auditiert, und ändert nichts in den Zielen; die Konten dort sind nicht mehr verwaltet. Sonst
hindert ein verwaltetes Konto das Löschen. Nicht zugesagt ist, dass beim Löschen kein Konto der Person mehr aktiv ist in
einem bestätigten Ziel, dass keines aktiv ist, das im Ziel anstelle eines verschwundenen neu entstanden ist oder das das
System nicht mehr findet (LH-FA-05 o)), und dass keines aktiv ist, das bestätigt deaktiviert war und das jemand im Ziel
selbst wieder aktiviert hat, solange keine Prüfung auf Abweichungen einen Auftrag erzeugt hat. Zum Sperrvermerk beim
Löschen einer mit einer führenden Quelle verknüpften Identität siehe LH-FA-45 i). Objekt- und Relationszustand wird
ausschließlich über die autoritative Objektkomponente innerhalb ihrer Transaktion geändert. Ist ein Attribut als
pseudonymisiert deklariert (LH-FA-33), tragen Objektzustand und Versionshistorie nur sein Pseudonym; die Löschung des
Objekts entfernt es mit dem Objekt. Jedes Objekt und jede Relation gehört genau einem Mandanten; eine Relation verbindet
nur Objekte desselben Mandanten (LH-FA-36). Ein verwaltetes Konto in SAP SuccessFactors,
geführt vom ausgelieferten Connector (LH-FA-54), hindert das Löschen einer Identität im Zustand `DELETED` nicht, gleich
wie sein jüngster Auftrag steht; das Löschen verwirft dessen offene Aufträge, auditiert, entfernt die Aufzeichnung des
Kontos und ändert nichts im Ziel. Nicht zugesagt ist, dass dort geschriebene Angaben entfernt werden. Auch die Zuordnung
eines Principals zu der Identität hindert das Löschen nicht; sie besteht nach LH-FA-24 d) fort. Die Löschung entfernt
außerdem die Werte und Einträge des Objekts in einem angehaltenen Lauf einer führenden Quelle (LH-FA-45 m)) und im
Bericht der Bestandsaufnahme (LH-FA-46 e)) sowie seine Attributwerte und externen Kennungen (etwa E-Mail-Adresse,
Distinguished Name, Kennung im Zielsystem) in Aufträgen jedes Zustands, bei der erneut angewendeten Löschung nach einem
Restore ebenso; interne Kennungen, Status samt Fehlerkennung und Zeitpunkte bleiben dort. Abgeschlossen ist ein
Provisionierungsauftrag, der erfolgreich oder verworfen ist; in Quarantäne, im dauerhaften Fehlerstatus oder
zurückgehalten ist er es nicht. Das Löschen verwirft allein nicht abgeschlossene Provisionierungsaufträge zu dem
gelöschten Objekt. Ein nicht abgeschlossener zu einem anderen Objekt besteht weiter, und jeder Entzug an einem anderen
Objekt bleibt ausführbar, gleich ob sein Auftrag vor oder nach dem Löschen entsteht oder neu gestellt wird (LH-FA-05 d)
und p)).

Entfernt werden auch Werte berechneter Attribute anderer Objekte (LH-FA-03), in die ein Attribut des gelöschten Objekts
allein über Berechnungen, auch mehrere, eingegangen ist. Der geltende Wert wird neu berechnet. Gelingt das nicht, weil
das Zurückschreiben abgewiesen wird, eine Eingabe unbestimmt ist oder die Wiederholungen erschöpft sind, entfällt er,
und das Attribut gilt als unbestimmt (LH-FA-50 l)). Aus früheren Versionen, die selbst bestehen bleiben, entfällt der
Wert spätestens mit dem Ende der Neuberechnung. Im vorhandenen Bericht der Bestandsaufnahme (LH-FA-46 e)) entfällt ein
solcher Wert am Konto eines anderen Objekts ebenfalls spätestens mit dem Ende der Neuberechnung, ausgenommen Kontoname
und Distinguished Name; ein danach abgeschlossener Bericht zeigt, was das Ziel trägt.

In Aufträgen zu anderen Objekten bleibt eine Angabe des gelöschten, etwa die externe Kennung einer Gruppe oder ein
solcher berechneter Wert, nur, soweit und solange ein ausstehender Entzug sie braucht, weil auch Abbildung und Lesen im
Ziel sie nicht ersetzen. Ein berechneter Wert bleibt ebenso für einen später möglichen Entzug, solange das System ihn im
Ziel zuletzt erfolgreich geschrieben und seither weder ersetzt noch entfernt hat. Nicht entfernt werden die externe
Kennung des anderen Objekts, auch wenn sie so berechnet ist, und Werte in nicht berechneten Attributen anderer Objekte,
auch in deren Versionen und Aufträgen. Diente eine Ressource der fachdomänenunabhängigen Provisionierung (LH-FA-62)
allein dem gelöschten Objekt, bleibt ihr ausstehender Entzug ebenso ausführbar, auch ein Löschen oder Deaktivieren, das
noch auf eine Freigabe wartet. Ihre Kennung und die Angaben, die er oder ein schon gesendeter Aufruf braucht, bleiben
allein, bis er verifiziert oder durch eine berechtigte Entscheidung verworfen und kein Aufruf mehr ungeklärt ist; der
offene Vorgang wird gemeldet. Dasselbe gilt, solange nicht feststeht, ob ein Entzug aussteht. Für jede Ausnahme, die
dieses Lastenheft für einen Entzug an einem anderen Objekt nennt, steht er diesem gleich. Alle übrigen Aufträge zu ihr
werden verworfen. Für die IAM-Provisionierung ändert sich nichts.

Ablage außerhalb der Datenhaltung: Das Löschprotokoll (LH-RB-12), die dauerhaften Vermerke (LH-FA-45 i), LH-FA-46) samt
den Übergaben zu fehlerhaften (LH-FA-64), das Einschränkungsprotokoll (LH-FA-55 a)) und den Nachweis über Policy-,
Vertrauens- und Sperrstände und Entscheidungsgenerationen (LH-FA-57 h), LH-FA-61 j)) und die Einträge einer Fachdomäne
zu ihren Einschränkungen in der fachdomänenunabhängigen Provisionierung (LH-FA-62 j)) schreibt das Framework über Ports
an einen Ablageort außerhalb der wiederherzustellenden Datenhaltung. Es liefert dafür einen Adapter, der in eine eigene,
von der Datenhaltung getrennte PostgreSQL-Datenbank schreibt, nur anhängend außer beim Löschen eines Mandanten
(LH-FA-37); ein Anwender kann statt dessen einen eigenen schreiben (LH-FA-21). Ohne Ablage scheitert die Initialisierung
(LH-FA-09), außer die Ablage ist ausdrücklich mit einer Begründung abgeschaltet; die Abschaltung wird bei jeder
Initialisierung gemeldet und im [Audit der Installation](#glossar-audit-installation) erfasst. Alle Zusagen dieses
Lastenhefts, dass etwas nach einem Restore erneut angewendet wird oder bestehen bleibt, gelten nur mit Ablage, auch die
des Einschränkungsprotokolls (LH-FA-55); ohne sie stellt der Betreiber den Datenschutz sicher (LH-RB-12). Eine Löschung
und ein Vermerk gelingen auch, während die Ablage nicht erreichbar ist; der Eintrag wird nachgeholt und der Rückstand
gemeldet. Eine Einschränkung nach LH-FA-55 a) ist bestätigt, sobald ihr Eintrag in der Ablage steht oder, ist die Ablage
nicht erreichbar, sobald sein Rückstand gemeldet ist (LH-FA-55 c)). Steht ein Eintrag beim Zurücksetzen oder Verlust der
Datenhaltung noch nicht in der Ablage, wird er nach dem Restore nicht angewendet. Ob die Datenbank der Ablage getrennt
gesichert und nicht zusammen mit der Datenhaltung zurückgesetzt wird, prüft das System nicht; die Betreiberanleitung
muss das nennen.

Löschung nach Restore: Wird eine Löschung erneut angewendet, gewinnt sie. Beziehungen und Zuweisungen, die der
wiederhergestellte Stand noch auf das Objekt oder vom Objekt führt, werden dabei entfernt bzw. beendet und auditiert,
auch wo sie sonst das Löschen hindern; offene Zugriffsanfragen, die das Objekt nennen, scheitern. Andere Objekte löscht
das nicht. Nicht zugesagt ist, dass verbundene Objekte danach Mindestkardinalitäten und Validierungsregeln erfüllen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein berechtigter Client liest Objekt O mit Version 5. Wenn: er mit erwarteter Version 5 ein
  Attribut ändert. Dann: die Änderung wird atomar gespeichert und die neue Objektversion 6 zurückgegeben.
- **Boundary:** Gegeben: Zwei Clients lesen O mit Version 5; Client A schreibt zuerst erfolgreich. Wenn: Client B danach
  mit erwarteter Version 5 schreibt. Dann: Client B erhält einen strukturierten Konfliktfehler mit eindeutiger
  Fehlerkennung (Konflikt-Status der Schnittstelle); der Zustand von A bleibt unverändert.
- **Boundary (Relation löschen):** Gegeben: Eine bestehende Relation zwischen den Objekten O und P. Wenn: die Relation
  gelöscht wird. Dann: ist sie nicht mehr lesbar, die Löschung ist im Audit nachvollziehbar, und O und P bleiben bis auf
  ihre Referenzen unverändert.
- **Boundary (Löschen):** Gegeben: Objekt O wurde von einem anderen Objekt referenziert; die letzte eingehende Referenz
  wurde entfernt. Wenn: O gelöscht wird. Dann: die Löschung gelingt, O ist nicht mehr lesbar und die Löschung ist im
  Audit nachvollziehbar.
- **Boundary (Löschumfang):** Gegeben: Objekt O ohne eingehende Referenzen, mit Versionshistorie, nicht abgeschlossene
  (auch in Quarantäne, im dauerhaften Fehlerstatus oder zurückgehalten), erfolgreiche und verworfene
  Provisionierungsaufträge zu O, die Attributwerte und externe Kennungen von O tragen, und ein noch nicht versandtes
  Ereignis zu O. Wenn: O gelöscht wird. Dann: sind O, seine Versionshistorie und die Attributwerte und externen
  Kennungen in allen diesen Aufträgen entfernt, ebenso das zur Rückführung gehaltene Zusatzwissen, das nur zu O gehört
  (LH-FA-33); das Ereignis trägt keine Attributwerte (LH-FA-04) und bleibt unverändert; jeder nicht abgeschlossene
  dieser Aufträge wird verworfen und führt zu keiner Operation im Zielsystem, ausgenommen ein Entzug an einer Ressource
  einer Fachdomäne ohne IAM (nächstes Kriterium); die abgeschlossenen behalten ihren Zustand und führen ebenfalls zu
  keiner; in allen bleiben interne Kennungen, Status samt Fehlerkennung und Zeitpunkte; die Verwerfung ist im Audit
  nachvollziehbar, und die Audit-Ereignisse tragen nur Kennungen (LH-RB-12).
- **Boundary (Löschumfang, Ressource einer Fachdomäne):** Gegeben: Objekt O einer Fachdomäne ohne IAM und eine Ressource
  mit nachgewiesenem Eigentum, die allein O dient und beim Wegfall des letzten Bedarfs entfernt werden soll, ohne
  erteilte Löschfreigabe. Wenn: O gelöscht und die Freigabe danach erteilt wird; in einem zweiten Lauf wird die Löschung
  zuvor nach einem Restore erneut angewendet. Dann: ist der offene Vorgang bis zur Freigabe gemeldet, danach ist die
  Ressource im Ziel entfernt, und kein Auftrag und kein Bestand der Provisionierung trägt noch eine Angabe von O.
- **Boundary (Löschumfang, Auftrag zu einem anderen Objekt):** Gegeben: Objekt O, im Ziel als Gruppe abgebildet, ohne
  eingehende Referenzen; Identität I, im Ziel noch Mitglied dieser Gruppe; ein erfolgreicher Auftrag zu I und ein nicht
  abgeschlossener, der I aus der Gruppe nimmt, je mit oder ohne deren externe Kennung. Wenn: O gelöscht und danach der
  offene Auftrag ausgeführt wird; in einem zweiten Lauf wird die Löschung nach einem Restore vor seiner Ausführung
  erneut angewendet; in einem dritten entsteht er erst nach dem Löschen; in einem vierten wird er nach dem Löschen
  verworfen und neu gestellt. Dann: verwirft das Löschen keinen Auftrag zu I; in jedem Lauf ist I danach im Ziel nicht
  mehr Mitglied, und die Gruppe besteht dort weiter; die Kennung tragen Aufträge zu I nach dem Löschen nur, soweit der
  ausstehende Entzug sie braucht, und nach ihm keiner mehr.
- **Boundary (Löschumfang, berechneter Wert):** Gegeben: Identität X mit einem berechneten Attribut, in das ein Attribut
  von O einging, und Objekt Y, dessen berechnetes Attribut den Wert von X liest; beide mit früheren Versionen und in den
  Zielen Z1 und Z2 mit je einem erfolgreichen und einem nicht abgeschlossenen Auftrag, die den Wert tragen, ihre
  externen Kennungen nicht; der nicht abgeschlossene zu X entzieht auch eine Zuordnung. Z1 lässt ein Konto nur als
  Ganzes ersetzen, verlangt das Feld mit dem Wert und liefert es beim Lesen nicht; Z2 kennt Teiländerungen und liefert
  jedes Feld. Wenn: die Beziehung zu O entfernt, O gelöscht, die Neuberechnung abgeschlossen ist und alle Aufträge
  ausgeführt sind; in einem zweiten Lauf wird die Löschung nach einem Restore erneut angewendet; in einem dritten wird X
  nach dem Löschen und vor der Neuberechnung gesperrt; in einem vierten wird das Zurückschreiben zu X abgewiesen und X
  danach gesperrt; in einem fünften scheitert die Neuberechnung zu X, bis ihre Wiederholungen erschöpft sind. Dann:
  bestehen X, Y und ihre Versionen, und keine Version, auch nicht der geltende Stand, enthält den Wert, auch nicht in
  umgeformter Schreibweise; der Entzug der Zuordnung ist in jedem Lauf in beiden Zielen wirksam, ebenso jede Sperre; in
  den ersten drei Läufen enthält auch kein Auftrag zu X oder Y den Wert; im vierten und fünften gelten die Attribute von
  X und Y als unbestimmt, und den Wert trägt allein der letzte erfolgreiche Auftrag je Konto in Z1, bis dort ein anderer
  Wert geschrieben ist, und keiner in Z2. Gegenprobe: Eine Umsetzung, die allein nach der unveränderten Zeichenfolge
  sucht, eine, die den Wert vor einer Sperre aus dem letzten erfolgreichen Auftrag in Z1 entfernt, und eine, die ihn
  auch in Z2 behält, lassen den Nachweis fehlschlagen.
- **Boundary (Löschen nach Restore):** Gegeben: Objekt O wurde nach dem Stand einer Sicherung gelöscht, und die
  Datenhaltung wird aus dieser Sicherung wiederhergestellt (Restore, LH-QA-08). Wenn: der Restore abgeschlossen ist.
  Dann: wird die Löschung von O anhand des Löschprotokolls erneut angewendet, bevor das Framework Anfragen bedient; O,
  seine Versionshistorie und seine Attributwerte und externen Kennungen in Aufträgen jedes Zustands sind nicht mehr
  vorhanden, ausgenommen, was ein Entzug an einem anderen Objekt noch braucht.
- **Boundary (Löschen nach Restore mit Beziehungen):** Gegeben: Nach dem Stand der Sicherung wurden die Beziehung eines
  Objekts P auf O entfernt und eine Zuweisung der Identität I beendet, danach O und I gelöscht. Wenn: die Datenhaltung
  aus dieser Sicherung wiederhergestellt wird. Dann: gelingt die Initialisierung, O und I sind gelöscht, die
  wiederhergestellte Beziehung ist entfernt und die Zuweisung beendet, beides auditiert, und P besteht.
- **Boundary (Identität mit Konto):** Gegeben: Eine Identität im Zustand `DELETED`, deren Konto in einem Ziel ohne
  Löschen deaktiviert und durch Lesen verifiziert ist, eine zweite mit aktivem Konto und eine dritte, deren
  Deaktivierungsauftrag verworfen wurde. Wenn: alle gelöscht werden sollen. Dann: gelingt das erste Löschen, das Konto
  im Ziel bleibt unverändert, ist nicht mehr verwaltet, und es entsteht kein Auftrag; die beiden anderen werden mit
  einer eindeutigen Fehlerkennung ohne Änderung abgewiesen, die dritte bis ein neu gestellter Auftrag verifiziert ist.
- **Boundary (Konto an entferntem Ziel):** Gegeben: Eine Identität im Zustand `DELETED` mit einem aktiven Konto an einem
  Ziel, das der Betreiber entfernt hat. Wenn: sie ohne Bestätigung gelöscht werden soll, danach eine Bestätigung ohne
  das Ziel, eine durch die eigene Person und eine durch eine berechtigte andere Person mit dem Ziel erfolgen. Dann: wird
  das Löschen ohne Bestätigung abgewiesen, die ersten beiden Bestätigungen werden mit eindeutiger Fehlerkennung
  abgewiesen und auditiert, die dritte wird mit dem Ziel auditiert, und danach gelingt das Löschen ohne Zielaufruf.
- **Boundary (nie verwaltetes Konto):** Gegeben: Zwei Identitäten im Zustand `DELETED`, bei der ersten traf jeder
  Auftrag eines Ziels ein nicht verwaltetes Konto, bei der zweiten ist der Ausgang einer Anlage ungeklärt. Wenn: beide
  gelöscht, die zu bestätigenden Ziele abgefragt und bestätigt werden. Dann: wird jedes Löschen ohne Bestätigung
  abgewiesen; für die erste nennt die Abfrage das Ziel, die Bestätigung und danach das Löschen gelingen, und das fremde
  Konto bleibt unverändert; für die zweite nennt sie es nicht, und die Bestätigung wird abgewiesen.
- **Negative:** Gegeben: Eine Relation verletzt die veröffentlichte Kardinalität oder verweist auf ein nicht existentes
  Ziel. Wenn: sie gespeichert werden soll. Dann: die Änderung wird vollständig abgelehnt; weder Relation noch
  zugehöriges Outbox-Ereignis werden angelegt.
- **Negative (Löschen):** Gegeben: Objekt O wird noch von mindestens einem anderen Objekt referenziert. Wenn: die
  Löschung von O angefordert wird. Dann: die Löschung wird mit einer eindeutigen Fehlerkennung abgelehnt; O und die
  referenzierenden Objekte bleiben unverändert.
- **Negative (autoritativer Writer):** Gegeben: Objekt- oder Relationszustand soll auf einem anderen Weg geändert werden
  als über die autoritative Objektkomponente innerhalb ihrer Transaktion (etwa durch einen direkten Schreibzugriff eines
  Adapters, Connectors oder Prozessschritts auf den Zustand). Wenn: die Änderung versucht wird. Dann: ist sie unzulässig
  und wird abgewiesen; der Zustand bleibt unverändert. Zusätzlich erkennt eine Architekturprüfung Umgehungen im Code.
- **Negative (Löschumfang gehaltener Bestände):** Gegeben: Eine Identität mit synthetischen Personendaten in einem
  angehaltenen Lauf und im Bericht der Bestandsaufnahme und mit einer vollzogenen Zuordnung eines Kontos (LH-FA-46 b));
  in einem zweiten Lauf ein Restore nach ihrer Löschung, dessen Stand auch eine offene Zuordnung führt. Wenn: sie
  gelöscht bzw. ihre Löschung erneut angewendet wird und danach Bericht und Lauf abgerufen und der Lauf freigegeben
  werden soll. Dann: enthalten beide keinen ihrer Werte und Einträge, keine Aufzeichnung über eine Zuordnung nennt sie
  oder ihr Konto, ausgenommen Audit-Ereignisse, die allein interne Kennungen und Kontosuchwerte tragen (LH-FA-06 e)),
  und die Freigabe des Laufs wird abgewiesen; ging ein Attribut von ihr allein über Berechnungen in ein berechnetes
  Attribut einer anderen Identität ein, enthält der vorhandene Bericht nach dem Ende der Neuberechnung auch diesen Wert
  an deren Konto nicht, ausgenommen Kontoname und Distinguished Name.
- **Boundary (Ablage in eigener Datenbank):** Gegeben: der mitgelieferte Ablage-Adapter mit einer von der Datenhaltung
  getrennten Datenbank. Wenn: ein Objekt gelöscht, danach allein die Datenhaltung auf einen Stand vor der Löschung
  zurückgesetzt wird. Dann: wendet das Framework die Löschung aus der Ablage erneut an, bevor es Anfragen bedient; ist
  die Ablage nicht lesbar, bedient es nichts.
- **Boundary (Ablage abgeschaltet):** Gegeben: Eine Komposition ohne Ablage, einmal ohne und einmal mit ausdrücklicher,
  begründeter Abschaltung. Wenn: sie initialisiert wird. Dann: scheitert die erste, die zweite gelingt, meldet die
  Abschaltung und erfasst sie im Audit der Installation.

**Out-of-Scope:** Verteilte ACID-Transaktionen über mehrere Zielsysteme; kaskadierendes Löschen referenzierter Objekte;
das Entfernen von Personendaten aus Sicherungskopien selbst und aus bereits zugestellten Ereignissen (Gegenstand ist die
Wiederanwendung der Löschung nach einem Restore).

---

#### LH-FA-55 — Einschränkungen überdauern den Restore

**Beschreibung:** Eine bestätigte Einschränkung der Rechte einer Identität, deren Eintrag in der Ablage steht, gilt nach
einem Restore (LH-QA-08) weiter, auch wenn sie im Verlustfenster liegt; kein Auftrag aus dem Sicherungsstand hebt sie im
Ziel auf. Ein Eintrag, der beim Verlust der Datenhaltung noch als Rückstand aussteht, wird nach dem Restore nicht
angewendet (LH-FA-02).

- a) Einschränkungsprotokoll: Das Framework führt in der Ablage außerhalb der wiederherzustellenden Datenhaltung
  (LH-FA-02) ein Einschränkungsprotokoll, je Mandant (LH-FA-36). Es enthält allein diese Einschränkungen:
  - das Setzen einer Sicherheitssperre (`SECURITY_HOLD`, LH-FA-32);
  - den Übergang nach `DISABLED` mit dem Grund `LEFT` (LH-FA-32);
  - das Lösen und das Ändern einer Zuordnung eines Principals (LH-FA-24);
  - das Beenden einer Zuweisung, auch durch Entzug, Fristende (LH-FA-41) oder Rezertifizierung (LH-FA-42), und das
    Beenden eines Zugriffs aus einem Zugriffsangebot (LH-FA-52).

  Erweiternde Änderungen, etwa Zuweisen, Reaktivieren, Rückkehr oder Zuordnen, stehen nicht im Protokoll. Ein Eintrag
  entsteht gleich auf welchem Weg die Einschränkung entsteht, auch durch einen Wechsel des Grundes, zeitgesteuert und
  aus einem Lauf einer führenden Quelle (LH-FA-45); auch das Aufheben einer Sicherheitssperre steht im Protokoll.
- b) Inhalt eines Eintrags: Mandant, Kennung des Objekts, Art der Einschränkung, Zeitpunkt und gegebenenfalls der
  codierte Grund; keine Personendaten (LH-RB-12). Den Principal einer Zuordnung nennt der Eintrag nur in einer nicht
  rückrechenbaren Form, an der das Framework ihn beim Anwenden wiedererkennt, wie beim Sperrvermerk (LH-FA-45 i)).
  Bei einer Sicherheitssperre nennt der Eintrag zusätzlich den Principal, der sie ausgelöst hat, und dessen
  [Person](#glossar-dieselbe-person), beide allein in einer nicht rückrechenbaren Form, etwa als Hash mit einem
  Schlüssel des Mandanten, an der das Framework sie beim Aufheben wiedererkennt, solange der Mandant besteht. Ein
  Wechsel eines Schlüssels, mit dem eine solche Angabe gebildet ist, macht sie nicht unprüfbar. Nach dem Löschen des
  Mandanten (LH-FA-37) lässt sich diese Angabe keinem Principal und keiner Person mehr zuordnen.
- c) Schreiben: Der Eintrag entsteht in der Transaktion der Einschränkung. Ist die Ablage nicht erreichbar, gilt die
  Einschränkung trotzdem, der Eintrag wird nach der Regel aus LH-FA-02 nachgeholt und sein Rückstand gemeldet; eine
  Einschränkung scheitert nie an der Ablage. In die Ablage gelangt der Eintrag erst nach dem Abschluss der Transaktion;
  eine gescheiterte oder zurückgerollte Transaktion hinterlässt keinen Eintrag, und angewendet wird allein ein Eintrag
  zu einer bestätigten Einschränkung. Bestätigt wird die Einschränkung, sobald ihr Eintrag in der Ablage steht oder, ist
  die Ablage nicht erreichbar, sobald ihr Rückstand gemeldet ist.
- d) Anwenden: Bei jeder Initialisierung (LH-FA-09) wendet das Framework die Einträge an, die der Stand der Datenhaltung
  noch nicht enthält, in der Reihenfolge ihrer Zeitpunkte und bevor es Anfragen bedient, offene Aufträge wieder
  aufnimmt, einen Lauf einer führenden Quelle beginnt oder zeitgesteuerte Übergänge ausführt. Ob ein Eintrag enthalten
  ist, hält die Datenhaltung in der Transaktion der Einschränkung und in der des Anwendens fest; einen enthaltenen
  wendet sie nicht erneut an, sodass eine spätere Änderung im laufenden Betrieb, etwa eine Rückkehr, nach einem Neustart
  bestehen bleibt. Jedes Anwenden ist ein Audit-Ereignis im Audit des Mandanten mit dem Auslöser „System“, der Art und
  dem Zeitpunkt des Eintrags. Das Anwenden gilt auch in einem gesperrten Mandanten (LH-FA-37 b)); seine Aufträge ruhen
  dort. Es braucht keine Erlaubnis der Policy, bei jeder Umsetzung (LH-FA-50 a)); es genügt die Berechtigung, die bei
  der Einschränkung geprüft wurde, und die Bedingungen des ursprünglichen Übergangs gelten als erfüllt.
- e) Wirkung: Ein angewendeter Austritt hat alle Folgen nach LH-FA-32; seine Löschfrist beginnt mit dem Zeitpunkt des
  Eintrags. Eine angewendete Sicherheitssperre hat alle Folgen nach LH-FA-32. Ihr Aufheben, auch durch den Wechsel nach
  `LEFT`, ist dem Principal und der Person aus dem Eintrag nach b) verwehrt wie dem Auslöser nach LH-FA-32. Ist die Form
  der Angabe ungültig oder fehlt ihr Schlüssel endgültig, wird das Aufheben durch einen Security Officer allein
  abgewiesen; die Sperre heben dann zwei Security Officer gemeinsam auf, die verschiedene Personen sind (LH-FA-06 k))
  und von denen jeder die übrigen Bedingungen des Aufhebens nach LH-FA-32 erfüllt. Aufgehoben ist sie erst, wenn beide
  zugestimmt haben; jede Zustimmung ist eine entscheidende Handlung (LH-FA-06 j)), und das Aufheben steht mit beiden
  Principals im Audit. Das gilt auch für den Wechsel nach `LEFT`, auch beim fälligen Austritt (LH-FA-48 c)). Ob einer
  der beiden der Auslöser ist, prüft das Framework dann nicht. Erfüllen im Mandanten keine zwei Personen außer der der
  gesperrten Identität diese Bedingungen, bleibt die Sperre, bis zwei es tun; die Systemrolle teilt die Anwendung zu
  (LH-FA-38 g)). Endgültig fehlt der Schlüssel, wenn die Schlüsselverwaltung erreichbar ist und ihn nicht mehr führt,
  obwohl er nach b) erhalten bleibt; zeitweise nicht erreichbar ist er, wenn die Schlüsselverwaltung nicht erreichbar
  ist. Ist er zeitweise nicht erreichbar, wird das Aufheben abgewiesen, durch einen Security Officer allein wie durch
  die Zustimmung zweier, ohne Zustandsänderung, auditiert und mit einer Fehlerkennung, nach der der Aufruf wiederholt
  werden darf; ist die Schlüsselverwaltung wieder erreichbar, gilt die Regel für eine prüfbare Angabe, und solange sie
  es nicht ist, bleibt die Sperre: Weder Zeitablauf noch die Zahl der Versuche machen aus dem Ausfall ein endgültiges
  Fehlen. Ist der letzte Eintrag zu einer Identität das Aufheben einer Sicherheitssperre, setzt das Protokoll keine
  Sperre; eine Sperre, die der wiederhergestellte Stand führt, bleibt, bis der Security Officer sie erneut aufhebt. Eine
  geänderte Zuordnung ist danach von der bisherigen Identität gelöst; die neue Zuordnung entsteht nicht aus dem
  Protokoll. Eine erneut angewendete Löschung (LH-FA-02) geht jedem Eintrag zu demselben Objekt vor, und ein Eintrag zu
  einem Objekt, das der wiederhergestellte Stand nicht führt, ändert nichts. Ein aktivierender zeitgesteuerter Übergang
  (LH-FA-48 e)), dessen Voraussetzung ein angewendeter Eintrag aufhebt, entfällt.
- f) Offene Aufträge: Ein offener Auftrag, dessen Sollzustand ein angewendeter Eintrag überholt, ändert in keinem Ziel
  etwas; maßgeblich ist der Sollzustand nach dem Anwenden (LH-FA-05).
- g) Wiederanlaufsperre: Nach einem Restore, den der Betreiber bei der Initialisierung nach LH-FA-09 angibt, hält das
  Framework in jedem Mandanten jeden erlaubenden Provisionierungsauftrag zurück, bis die Freigabe nach h) erfolgt.
  Entziehen, Deaktivieren, Löschen und Austritte laufen sofort. Ohne Restore-Angabe gilt die Wiederanlaufsperre nicht;
  der Restore gilt dann als Neustart. Erlaubend ist ein Auftrag, der in einem Ziel ein Konto anlegt oder aktiviert, eine
  Zuordnung herstellt oder ein Feld setzt, aus dem ein Zielsystem oder ein nachgelagerter Dienst nach LH-FA-05 e) Rechte
  oder eine Anmeldung ableiten kann; ein Auftrag, der allein andere Attribute ändert, läuft. Die Sperre gilt für die
  offenen Aufträge des Sicherungsstands und für jeden erlaubenden Auftrag, der im Mandanten bis zur Freigabe entsteht.
  Verlangt ein Auftrag beides, führt das Framework die einschränkenden Operationen aus und hält die erlaubenden zurück;
  erfolgreich ist er erst nach ihnen. Ein zurückgehaltener Auftrag ist weder im dauerhaften Fehlerstatus noch in
  Quarantäne und verbraucht keine Wiederholungen. Die Sperre gilt auch ohne Ablage. Solange ein Mandant zurückgehaltene
  Aufträge hat, meldet das Framework das.
- h) Freigabe: Die Freigabe erfolgt im laufenden Betrieb; Freigabe und abgewiesene Freigabe sind auditiert. Freigeben
  darf allein ein Principal, dem im Mandanten die Systemrolle `security-officer` (LH-FA-38 g)) zugeteilt ist, dem die
  Policy das Freigeben ausdrücklich erlaubt (LH-FA-06 i)) und der die Bedingung nach LH-FA-06 j) erfüllt; die Freigabe
  ist eine entscheidende Handlung. Sie gilt allen zurückgehaltenen Aufträgen des Mandanten und beendet für ihn die
  Wiederanlaufsperre. Ausgenommen sind Aufträge zu einer Identität der Person des Freigebenden (LH-FA-06 k)): Sie
  bleiben zurückgehalten, bis eine andere Person mit der Systemrolle sie freigibt; hat der Mandant keine, bleiben sie
  es, bis die Anwendung einer anderen Person die Systemrolle zuteilt (LH-FA-38 g)). Ein freigegebener Auftrag läuft mit
  dem dann geltenden Sollzustand.
- i) Abfrage: Die zurückgehaltenen Aufträge eines Mandanten sind berechtigt (Deny-by-default, LH-FA-06) abfragbar, mit
  Ziel, Kennung der Identität, verlangten Operationen und Zeitpunkt des Zurückhaltens, nur Daten des Mandanten des
  Aufrufs (LH-FA-36).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Sicherung S; danach im Verlustfenster eine Sicherheitssperre der Identität A, der
  Austritt von B, das Lösen der Zuordnung von Principal P, das Beenden einer Zuweisung von C und das Beenden eines
  Zugriffs aus einem Zugriffsangebot von C, jede bestätigt und mit Eintrag in der Ablage. Wenn: die Datenhaltung auf S
  zurückgesetzt und mit Restore-Angabe initialisiert wird. Dann: ist vor der ersten bedienten Anfrage A gesperrt, B
  ausgetreten mit allen Folgen und dem Beginn der Löschfrist zum Zeitpunkt des Eintrags, P keiner Identität zugeordnet
  und Zuweisung und Zugriff von C beendet; jedes Anwenden steht im Audit des Mandanten mit dem Auslöser „System“.
- **Happy Path (Auslöser der Sperre):** Gegeben: Im Verlustfenster sperrt Principal A die Identität K; der Eintrag
  steht in der Ablage; B ist Security Officer einer anderen Person. Wenn: nach dem Restore initialisiert wird und B die
  Sperre aufhebt. Dann: ist K bis zum Aufheben gesperrt, danach `ACTIVE`, und das Aufheben steht mit B als Auslöser im
  Audit.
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
- **Boundary (Auslöser nicht in der Datenhaltung):** Gegeben: Der Fall von „Happy Path (Auslöser der Sperre)“; A trägt
  die Rolle Security Officer und wurde erst im Verlustfenster zugeordnet, sodass die wiederhergestellte Datenhaltung
  weder die Sperre von K noch A kennt. Wenn: A nach dem Restore erneut der Identität seiner Person zugeordnet wird und
  die Sperre aufheben will, und das Einschränkungsprotokoll mit einem Payload-Scanner mit den synthetischen Kennungen
  von A und seiner Person geprüft wird. Dann: wird das Aufheben abgelehnt und ist auditiert, K bleibt gesperrt, und der
  Scanner findet keine dieser Kennungen.
- **Boundary (Ablage nicht erreichbar):** Gegeben: Die Ablage ist nicht erreichbar. Wenn: eine Identität gesperrt wird
  und die Ablage danach zurückkehrt. Dann: gilt und bestätigt das System die Sperre sofort, meldet den Rückstand und
  holt den Eintrag nach der Rückkehr nach.
- **Negative (gescheiterte Transaktion):** Gegeben: Ein Austritt, der am Versionskonflikt (LH-FA-02) scheitert, und
  einer, den die Policy abweist. Wenn: das Framework danach mit und ohne Restore initialisiert wird. Dann: steht kein
  Eintrag zu ihnen in der Ablage, keine der beiden Identitäten ist ausgetreten, und keine Löschfrist läuft. Gegenprobe:
  Ein Eintrag, der vor dem Abschluss der Transaktion in die Ablage gelangt, lässt den Nachweis fehlschlagen.
- **Negative (Aufheben durch den Auslöser nach dem Restore):** Gegeben: Der Fall von „Happy Path (Auslöser der
  Sperre)“; A trägt die Rolle Security Officer, und P ist ein weiterer Principal der Person von A. Wenn: nach dem
  Restore A oder P die Sperre aufheben oder durch einen Wechsel des Grundes nach `LEFT` ersetzen will. Dann: wird das
  Aufheben abgelehnt; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`, und der Versuch ist als Audit-Ereignis erfasst.
- **Negative (Auslöser nicht prüfbar):** Gegeben: Der Fall von „Happy Path (Auslöser der Sperre)“; die Angabe zum
  Auslöser im Eintrag lässt sich nach dem Restore nicht prüfen, in einem Fall, weil ihre Form ungültig ist, im anderen,
  weil ihr Schlüssel endgültig fehlt: Die Schlüsselverwaltung ist erreichbar und führt ihn nicht mehr. Wenn: B allein
  die Sperre aufheben oder durch einen Wechsel des Grundes nach `LEFT` ersetzen will. Dann: wird das Aufheben abgelehnt
  und ist auditiert; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die eine nicht
  prüfbare Angabe wie einen Eintrag ohne Auslöser behandelt, lässt den Nachweis fehlschlagen.
- **Boundary (gemeinsames Aufheben):** Gegeben: Je ein Lauf für jeden der beiden Fälle von „Negative (Auslöser nicht
  prüfbar)“, einmal mit ungültiger Form der Angabe und einmal mit endgültig fehlendem Schlüssel; C ist Security Officer
  einer anderen Person als B und K, und eine gesperrte Identität L, deren Angabe im selben Fall nicht prüfbar ist, hat
  einen fälligen Austritt (LH-FA-48 c)). Wenn: B dem Aufheben der Sperre von K zustimmt, danach C, und beide dem Wechsel
  von L nach `LEFT` zustimmen. Dann: ist in jedem Lauf K nach der Zustimmung von B weiter `DISABLED` mit `SECURITY_HOLD`
  und nach der von C `ACTIVE`, L ist `DISABLED` mit `LEFT`, und ihre Löschfrist beginnt; beide Vorgänge stehen mit B und
  C im Audit.
- **Negative (gemeinsames Aufheben durch dieselbe Person):** Gegeben: Der Fall von „Negative (Auslöser nicht
  prüfbar)“; B2 ist ein weiterer Principal der Person von B mit der Rolle Security Officer. Wenn: B zweimal zustimmt,
  oder B und B2 dem Aufheben oder dem Wechsel nach `LEFT` zustimmen. Dann: wird jeweils die zweite Zustimmung abgelehnt
  und ist auditiert; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die allein
  Principals vergleicht, lässt den Nachweis fehlschlagen.
- **Negative (Bedingungen jeder Zustimmung):** Gegeben: Der Fall von „Negative (Auslöser nicht prüfbar)“; je einer
  anderen Person als B gehören D1 ohne die Systemrolle `security-officer`, D2 als Security Officer ohne Erlaubnis der
  Policy für das Aufheben, D3 als Security Officer, der die Bedingung nach LH-FA-06 j) nicht erfüllt, etwa mit fälligem
  Austritt, und D4 als Security Officer der Person von K. Wenn: nach der Zustimmung von B jeder von ihnen dem Aufheben
  der Sperre oder dem Wechsel nach `LEFT` zustimmt, und in einem zweiten Fall D2 als erster und danach B. Dann: wird
  jede Zustimmung von D1 bis D4 abgelehnt und ist auditiert; K bleibt `DISABLED` mit dem Grund `SECURITY_HOLD`.
  Gegenprobe: Eine Umsetzung, die die Bedingungen nur bei der ersten Zustimmung prüft, lässt den Nachweis
  fehlschlagen.
- **Negative (Schlüsselwechsel):** Gegeben: Der Fall von „Negative (Aufheben durch den Auslöser nach dem Restore)“; nach
  dem Schreiben des Eintrags und vor dem Restore wird der Schlüssel gewechselt, mit dem die Angabe zum Auslöser gebildet
  ist. Wenn: nach dem Restore A die Sperre aufheben will und danach B allein. Dann: wird das Aufheben durch A abgelehnt
  und ist auditiert, und B hebt die Sperre allein auf; K ist danach `ACTIVE`. Gegenprobe: Eine Umsetzung, die mit dem
  Wechsel den früheren Schlüssel aufgibt, lässt den Nachweis fehlschlagen.
- **Negative (Schlüssel zeitweise nicht erreichbar):** Gegeben: Der Fall von „Happy Path (Auslöser der Sperre)“; C ist
  Security Officer einer anderen Person als B und K; nach dem Restore ist die Schlüsselverwaltung nicht erreichbar, die
  den Schlüssel der Angabe zum Auslöser führt. Wenn: B allein die Sperre aufheben oder durch einen Wechsel des Grundes
  nach `LEFT` ersetzen will, und B und danach C dem Aufheben und dem Wechsel nach `LEFT` zustimmen. Dann: wird jeder
  Versuch und jede Zustimmung ohne Zustandsänderung mit einer eindeutigen Fehlerkennung abgewiesen, nach der der Aufruf
  wiederholt werden darf, und ist auditiert; keine Zustimmung bleibt erfasst, und K bleibt `DISABLED` mit dem Grund
  `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die einen zeitweisen Ausfall wie einen endgültig fehlenden Schlüssel
  behandelt, lässt den Nachweis fehlschlagen.
- **Boundary (Schlüssel wieder erreichbar):** Gegeben: Der Fall von „Negative (Schlüssel zeitweise nicht erreichbar)“; A
  trägt die Rolle Security Officer. Wenn: die Schlüsselverwaltung wieder erreichbar ist, A die Sperre aufheben will und
  danach B allein. Dann: wird das Aufheben durch A abgelehnt und ist auditiert, und B hebt die Sperre allein auf; K ist
  danach `ACTIVE`.
- **Negative (Ausfall ohne Frist):** Gegeben: Der Fall von „Negative (Schlüssel zeitweise nicht erreichbar)“ mit
  steuerbarer Uhr; die Schlüsselverwaltung bleibt nicht erreichbar. Wenn: B allein und B und C gemeinsam das Aufheben
  und den Wechsel nach `LEFT` mindestens 100-mal versuchen, während die Uhr über mindestens 400 Tage fortschreitet.
  Dann: wird jeder Versuch und jede Zustimmung wie dort ohne Zustandsänderung mit der Fehlerkennung abgewiesen, nach der
  der Aufruf wiederholt werden darf, und ist auditiert; keine Zustimmung bleibt erfasst, und K bleibt `DISABLED` mit dem
  Grund `SECURITY_HOLD`. Gegenprobe: Eine Umsetzung, die einen Ausfall nach einer Frist oder nach einer Zahl
  gescheiterter Anfragen als endgültig fehlenden Schlüssel behandelt, lässt den Nachweis fehlschlagen.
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
  Sperre gilt nach dem Restore nicht (LH-FA-02).

**Out-of-Scope:** Erweiternde Änderungen im Verlustfenster bleiben verloren, und eine Einschränkung, der im
Verlustfenster eine erweiternde Änderung folgte (etwa Austritt und Rückkehr), gilt nach dem Restore wieder; Grund: Das
Protokoll hebt keine Einschränkung auf. Nicht im Protokoll und weiter auf dem Sicherungsstand: die Beurlaubung
(`TEMPORARY_ABSENCE`), Beziehungen und Attribute, aus denen Rechte folgen (LH-FA-50), Rollenänderungen (LH-FA-38),
Stände eines Berechtigungsmodells, Ausnahmen der Funktionstrennung, Mandantensperren (LH-FA-37) und das Entfernen eines
Ziels (LH-FA-05 m)); Grund: Der Umfang des Protokolls ist vorgegeben. Ein erlaubender Auftrag, der daraus folgt, etwa
die Reaktivierung eines Kontos nach einer verlorenen Beurlaubung, wartet nach einem angegebenen Restore auf die Freigabe
nach h). Ein Konto, das ein Auftrag vor dem Ausfall im Ziel schon angelegt oder aktiviert hat, behandelt der Abgleich
nach LH-FA-05, nicht das Protokoll. Ob ein Principal freigeben darf, entscheidet der wiederhergestellte Stand von Modell
und Systemrolle. Nicht Gegenstand sind außerdem das Kürzen des Protokolls, die Beendigung ausgestellter Tokens und
Sitzungen (LH-FA-32, Out-of-Scope) und eine Sperre der Authentisierung und der Entscheidungen der Policy nach einem
Restore.

---

#### LH-FA-03 — Berechnete Attribute und dauerhafte Neuberechnung

**Beschreibung:** Deklarative Value Templates berechnen Attribute auf Basis versionierter Regeln; Änderungen an Objekten
und Relationen stoßen dauerhafte, deduplizierbare Neuberechnungen an.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein veröffentlichtes azyklisches Template leitet displayName aus zwei Textfeldern ab. Wenn:
  eines der Quellfelder geändert wird. Dann: ein Neuberechnungsauftrag entsteht und der Zielwert wird deterministisch
  aktualisiert; die auslösende Version ist nachvollziehbar.
- **Boundary:** Gegeben: Dasselbe Änderungsereignis wird mindestens zweimal zugestellt. Wenn: die Verarbeitung beide
  Zustellungen abarbeitet. Dann: das Endergebnis entspricht einer einmaligen Verarbeitung und es entstehen keine
  doppelten wirksamen Änderungen.
- **Negative:** Gegeben: Ein neuer Template-Entwurf enthält eine direkte oder transitive zyklische Abhängigkeit. Wenn:
  die Veröffentlichung angefordert wird. Dann: die Veröffentlichung wird mit einer eindeutigen Fehlerkennung für
  zyklische Regelabhängigkeit abgelehnt; der zuletzt gültige Snapshot bleibt aktiv.

**Out-of-Scope:** Beliebiger Kotlin-, JavaScript-, SQL- oder Shell-Code in Templates.

---

#### LH-FA-04 — Ereignisse und deklarative Prozesse

**Beschreibung:** Fachliche Ereignisse starten versionierte, persistente Prozesse mit nachvollziehbarem Status,
Wiederanlauf und idempotenter Verarbeitung. Eine Prozessdefinition gehört zu einem Regelpaket (LH-FA-01 d)); sie wird
nur mit dessen Freigabe durch zwei Personen veröffentlicht und geändert (LH-FA-14). Eine Instanz läuft nach dem Stand,
mit dem sie begonnen hat. Jeder spätere Stand des Pakets kann je Prozess festlegen, dass Instanzen früherer Stände
abbrechen, auch für einen Prozess, den er nicht mehr enthält; ohne diese Angabe laufen sie weiter. Ab seiner Aktivierung
führt eine abzubrechende Instanz keinen Schritt mehr aus; schon Bewirktes bleibt, und der Abbruch ist auditiert. Nach
einem Restore, der die Aktivierung verliert, läuft eine abgebrochene Instanz weiter, bis der Stand erneut aktiviert ist.
Die Ereignisse der Neubewertung externer Entscheidungen werden dauerhaft und wiederaufnehmbar verarbeitet; Duplikate und
Reihenfolgewechsel reaktivieren keine Erlaubnis (LH-FA-61 b)).

Ereignisse eines Prozesses: Ein Prozess wartet und beginnt allein auf Ereignisse, die das Framework führt oder die
Anwendung im Code deklariert, und erzeugt allein deklarierte. Prozesse eines Mandanten, die einander über deklarierte
Ereignisse im Kreis beginnen lassen, auch ein Prozess sich selbst, werden nicht wirksam: Die Veröffentlichung wird mit
einem konkreten Validierungsfehler abgewiesen. Nicht zugesagt ist, dass Kreise über Änderungen von Objekten, Beziehungen
oder Zuweisungen, über Activities oder über Verbraucher außerhalb der Prozesse erkannt werden. Ein Prozess beginnt keine
Instanz für ein Ereignis, das entstand, bevor er wirksam wurde; wirksam ist er seit der Aktivierung, seit der er
ununterbrochen in einem aktiven Stand steht, auch wenn das Ereignis erst danach zugestellt wird. Weichen die Uhren der
Instanzen ab, ist die richtige Einordnung eines Ereignisses nahe der Aktivierung nicht zugesagt.

Warten auf ein Ereignis: Ob ein erwartetes Ereignis verarbeitet wird, bevor oder nachdem die wartende Instanz besteht,
ändert nicht, ob es zählt. Ein Ereignis, das vor dem auslösenden entstand, zählt nicht. Weichen die Uhren der Instanzen
ab, ist die richtige Einordnung eines Ereignisses nahe dem auslösenden nicht zugesagt. Nicht zugesagt ist auch, dass ein
Ereignis zählt, dessen Verarbeitung mehr als die Aufbewahrungsfrist versandter Ereignisse vor der des auslösenden liegt.

Inhalt der Ereignisse: Kein Ereignis, das das Framework erzeugt, auch keines eines Typs, den die Anwendung deklariert,
trägt Attributwerte, Pseudonyme, Namen, Begründungen oder auslösende Personen, ausgenommen die Korrelationskennung, die
der Aufrufer in einer bei der Initialisierung festgelegten anderen Form mitgibt (LH-FA-08); es nennt Kennungen, Typen,
Versionen, Zustände, Codes und Zeitpunkte.

Fortsetzung durch einen Prozess-Adapter: Ein Prozess-Adapter setzt eine Instanz ohne Sicherheitskontext fort und nennt
dabei allein Mandant, Instanz und Korrelationskennung. Er bewirkt nur, was nach dem Zustand der Instanz fällig ist; er
wird nicht über das Netz angeboten. Nicht zugesagt ist ein Schutz der Fortsetzung gegen Code im selben Prozess.

Aufbewahrung versandter Ereignisse: Von einem über einen Messaging-Adapter versandten Ereignis bewahrt das Framework
nach dem Versand ohne Inhalt die Kennung, den Zeitpunkt des Entstehens, die auslösenden Personen (LH-FA-50 g)) und den
Prüfwert der versandten Nachricht eine konfigurierbare Frist auf (Default 30 Tage ab dem Versand). Ein später
zugestelltes Ereignis wird, auch wenn es noch nicht verarbeitet war, ohne Wirkung abgewiesen und gezählt. Der Ablauf
der Frist betrifft allein Prozesse und Verbraucher der Ereignisse: Die Neuberechnung berechneter Attribute (LH-FA-03)
unterbleibt seinetwegen nicht. Wird ein Ereignis innerhalb der Frist zugestellt, während sein Mandant gesperrt oder
zur Löschung vorgemerkt ist (LH-FA-37), hält das Framework es für die Prozesse fest: Typ, Art der Änderung, Kennungen,
Version, Zeitpunkt des Entstehens und auslösende Personen, ohne weiteren Inhalt. Es verarbeitet es nach dem Aufheben
der Sperre, auch nach Ablauf der Frist, und bewahrt es, bis es verarbeitet ist; mit dem Löschen des Mandanten entfällt
es.

Echtheit der Nachricht: Mit dem Ereignis hält das Framework die Nachricht so fest, wie sie versandt wird, und mit ihr
einen Prüfwert (SHA-256) über Ereignistyp, Mandant, Ereigniskennung und Nachrichteninhalt. Über einen Messaging-Adapter
wirkt eine empfangene Nachricht in der Verarbeitung des Frameworks allein, wenn diese vier Angaben zum Prüfwert ihres
Ereignisses passen; sonst wird sie ohne Wirkung mit einer eindeutigen Fehlerkennung abgewiesen, quittiert, gezählt und
ohne Personendaten protokolliert. Das gehört zum Vertrag des Messaging-Ports und gilt für jeden Messaging-Adapter, auch
einen eigenen (LH-FA-21). Die Zusage gilt nicht für Angaben zur Nachverfolgung (Trace), nicht gegen Änderungen in der
Datenhaltung selbst und nicht für Verbraucher außerhalb des Frameworks.

Dauerhaftigkeit im Messaging-Broker: Ein Messaging-Adapter wertet ein Ereignis erst als versandt, wenn der Broker die
Speicherung bestätigt hat, und versendet nur über einen Broker, der jedes Ereignis in mindestens drei Kopien auf
verschiedenen Knoten führt, die Speicherung erst bestätigt, wenn mindestens zwei Kopien das Ereignis haben, und keine
Kopie führend werden lässt, der ein bestätigtes Ereignis fehlt. Der Adapter prüft die Einstellungen dafür bei der
Initialisierung (LH-FA-09); ist eine Bedingung verletzt oder nicht prüfbar, scheitert sie und nennt die Einstellung. Ist
der Broker dabei nicht erreichbar, wird die Prüfung nachgeholt, und bis sie gelingt, wird nichts versandt. Abgewichen
wird nur ausdrücklich mit einer Begründung; die Abweichung wird bei jeder Initialisierung gemeldet und im [Audit der
Installation](#glossar-audit-installation) erfasst. Das gehört zum Vertrag des Messaging-Ports: Ein eigener Adapter
(LH-FA-21) erfüllt es oder verlangt dieselbe Abweichung. Nicht zugesagt ist, dass bestätigte Ereignisse erhalten
bleiben, wenn die Knoten mit den Kopien gleichzeitig vor dem Schreiben auf den Datenträger ausfallen, die Datenträger
verloren gehen oder der Broker die Bedingungen nicht einhält oder vor diesem Schreiben bestätigt. Nicht zugesagt ist
auch, dass das System das Verhalten des Brokers, seinen Schreibzeitpunkt oder die Kopien eines Zustellstands prüft, den
nicht der Adapter anlegt, oder eine Änderung der Einstellungen vor der nächsten Initialisierung erkennt. Die
Betreiberanleitung muss das nennen und für den Zustellstand mehrere Kopien verlangen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein veröffentlichter Prozess ist auf das fachliche Ereignis „Objekt geändert“ registriert.
  Wenn: ein passendes Ereignis erstmals verarbeitet wird. Dann: genau eine logisch eindeutige Prozessinstanz mit
  Definition-Version, Status und Korrelations-ID wird angelegt.
- **Boundary:** Gegeben: Ein Worker stürzt nach persistierter Schrittbearbeitung, aber vor Bestätigung ab. Wenn: der
  Auftrag erneut zugestellt wird. Dann: die Instanz wird aus gespeichertem Zustand fortgesetzt und der Schritt bewirkt
  keinen doppelten fachlichen Effekt.
- **Negative:** Gegeben: Ein Prozessentwurf enthält einen unbekannten Step-Typ, einen unbekannten Ereignistyp oder eine
  nicht erlaubte Aktion. Wenn: die Veröffentlichung versucht wird. Dann: die Definition wird mit einem konkreten
  Validierungsfehler abgewiesen.
- **Negative (Kreis deklarierter Ereignisse):** Gegeben: Ein aktiver Prozess, der auf Ereignis A beginnt und B erzeugt,
  und ein Paket mit einem Prozess für denselben Objekttyp, der auf B beginnt und A erzeugt; dazu ein Paket mit einem
  Prozess, der sein eigenes Auslöseereignis erzeugt. Wenn: die beiden Pakete veröffentlicht werden sollen. Dann: wird
  jede dieser Veröffentlichungen mit einem konkreten Validierungsfehler abgewiesen, der bisherige Stand bleibt aktiv,
  und nach den abgewiesenen Prozessen entsteht keine Instanz. Gilt der zweite Prozess für einen anderen Objekttyp als
  der erste, wird sein Paket wirksam.
- **Negative (Freigabe):** Gegeben: Eine Prozessdefinition mit nur einer Unterschrift, eine mit zwei Unterschriften
  derselben Person und eine nach der Freigabe geänderte. Wenn: jede veröffentlicht werden soll und danach ein passendes
  Ereignis eintrifft. Dann: wird jede Veröffentlichung abgewiesen und auditiert, und es entsteht keine Instanz nach ihr.
- **Negative (veränderte Nachricht):** Gegeben: Ein Messaging-Adapter, ein versandtes, noch nicht verarbeitetes Ereignis
  und je eine Nachricht unter seiner Kennung mit anderem Typ bzw. anderem Inhalt. Wenn: sie zugestellt werden und danach
  die versandte. Dann: wird jede abweichende ohne Wirkung mit einer eindeutigen Fehlerkennung abgewiesen, quittiert und
  gezählt, das Protokoll enthält ihren Inhalt nicht, und die versandte wirkt genau einmal.
- **Boundary (neuer Stand):** Gegeben: Je eine wartende Instanz zweier Prozesse eines Stands und ein späterer
  freigegebener Stand, der für den ersten den Abbruch festlegt und zum zweiten nichts sagt. Wenn: er aktiviert wird und
  die Wartezeit beider abläuft. Dann: führt die erste Instanz keinen weiteren Schritt aus, und ihr Abbruch ist
  auditiert; die zweite läuft nach ihrem bisherigen Stand weiter.
- **Negative (Inhalt der Ereignisse):** Gegeben: Objekte, Begründungen und ein von der Anwendung deklariertes Ereignis
  eines Prozesses mit synthetischen Personendaten. Wenn: die Ereignisse erzeugt und zugestellt werden. Dann: findet ein
  Payload-Scanner die Daten in keiner Nachricht und in keinem noch nicht versandten Ereignis.
- **Boundary (Aufbewahrungsfrist):** Gegeben: ein versandtes, noch nicht verarbeitetes Ereignis und eine steuerbare Uhr.
  Wenn: es einmal vor und einmal nach Ablauf der Frist zugestellt wird. Dann: wirkt es vor Ablauf, und nach Ablauf wird
  es ohne Wirkung abgewiesen und gezählt.
- **Boundary (Ereignis im gesperrten Mandanten):** Gegeben: Mandant A ist gesperrt, B ist aktiv, und beide haben
  versandte, noch nicht verarbeitete Ereignisse, auf die ein Prozess reagiert. Wenn: sie innerhalb der Frist zugestellt
  werden und die Sperre von A erst nach Ablauf der Frist aufgehoben wird. Dann: wirkt das Ereignis von B während der
  Sperre von A, in A ändert sich bis zum Aufheben keine Prozessinstanz, und danach wirkt das Ereignis von A genau
  einmal.
- **Negative (Dauerhaftigkeit im Broker):** Gegeben: Ein Broker, der ein Ereignis in nur einer Kopie führt, einmal ohne
  und einmal mit ausdrücklicher, begründeter Abweichung. Wenn: initialisiert wird. Dann: scheitert die erste
  Initialisierung mit Nennung der Einstellung; die zweite gelingt, meldet die Abweichung und erfasst sie im Audit der
  Installation.
- **Boundary (Broker erst später erreichbar):** Gegeben: Derselbe Broker ohne Abweichung ist bei der Initialisierung
  nicht erreichbar. Wenn: er erreichbar wird und ein Ereignis zum Versand ansteht. Dann: wird nichts versandt, das
  Ereignis bleibt anstehend, und die Meldung nennt die Einstellung.
- **Boundary (Ausfall eines Knotens):** Gegeben: Ein Broker, der die Bedingungen erfüllt und den Stand der Zustellung
  auf mehreren Knoten führt, und ein als versandt gewertetes, noch nicht verarbeitetes Ereignis. Wenn: der führende
  Knoten dauerhaft ausfällt. Dann: wird das Ereignis zugestellt.
- **Boundary (Ereignis vor dem Prozess):** Gegeben: Ein Ereignis, das vor der Aktivierung eines Prozesses entstand und
  erst danach zugestellt wird, und eines, das danach entstand. Wenn: beide verarbeitet werden. Dann: entsteht allein für
  das zweite eine Instanz.

**Out-of-Scope:** Ausführung kundeneigener Plugins oder Skripte.

---

#### LH-FA-05 — Provisionierung

**Beschreibung:** Zielsysteme werden über austauschbare Connectoren mit einem berechneten Sollzustand abgeglichen;
Fehler und Wiederholungen sind kontrolliert. Die fachdomänenunabhängige Provisionierung regelt LH-FA-62. IAM-spezifisch
sind an dieser Anforderung die Festlegungen, die an die Identitätsverwaltung gebunden sind; was nach ihr ohne IAM
nutzbar ist (LH-FA-06 j)), bleibt es. Die IAM-Provisionierung nutzt die gemeinsamen Mechanismen nach LH-FA-62, und jede
Zusage dieser Anforderung bleibt dabei unverändert gültig (LH-FA-62 l)).

- a) Gegenstand der Provisionierung je Ziel — Anlegen, Ändern, Aktivieren und Deaktivieren, Löschen, Zuordnen und
  Entziehen — legen LH-FA-25, LH-FA-28 bis LH-FA-31, LH-FA-44 und LH-FA-54 fest; was dort nicht genannt ist, ist nicht
  Gegenstand.
  Gruppen löscht das System in keinem Ziel. Bei SCIM-, LDAP- und Active-Directory-Zielen wird eine Abbildung, die
  Identitäten, die einzigen Quellobjekte mit Lebenszyklus, auf eine Gruppenklasse des Zielsystems abbildet, als ungültig
  abgewiesen. Bei den Cloud- und Infrastruktur-Zielen (LH-FA-30) bleibt diese Abbildung zulässig; auch dann löscht das
  System die Gruppe nie: Verlassen und Deaktivieren der Identität entziehen die Zuordnungen der Gruppe, und die Gruppe
  bleibt bestehen. Eine Gruppenklasse ist eine Mehrnutzerklasse (n)). Mitgliedschaften von Identitäten in Gruppen und
  das Abbilden anderer Quellobjekte als Gruppen bleiben zulässig, soweit der Gegenstand des Ziels sie umfasst. Welche
  Operation ein Ziel für das Verlassen, die Beurlaubung oder die Sicherheitssperre einer Identität erhält, bestimmt der
  Lebenszyklus der Identität (LH-FA-32); der Connector kennt den Grund nicht. Für Active Directory gelten beim Anlegen
  und Aktivieren die Festlegungen in LH-FA-44 d).
- b) Ein als pseudonymisiert definiertes Attribut (LH-FA-33) erhält ein Ziel nur dann im Klartext, wenn die Abbildung
  des Ziels es nennt und das Attribut rückführbar ist; die Rückführung ist auditiert, und ein Auftrag, der den Klartext
  eines Attributs außerhalb der Abbildung verlangt, verletzt die Abbildung.
- c) Das Ergebnis jedes Provisionierungsauftrags (erfolgreich, dauerhafter Fehler, Quarantäne, manuelle Entscheidung,
  Zurückhalten nach einem Restore und die Freigabe, LH-FA-55 g), h)) wird als Audit-Ereignis erfasst (LH-FA-06). Eine
  Verbindung zu einem Zielsystem ohne Transportabsicherung wird für keinen Connector aufgebaut.
- d) Der Endstatus eines nicht erfolgreichen Auftrags folgt der Ursache: Ein dauerhafter Fehler (ungültige Zugangsdaten,
  fehlende Rechte im Ziel, dauerhafter Validierungs- oder Schemaverstoß, vom Zielsystem dauerhaft abgelehnte Operation,
  die Reaktivierung eines Active-Directory-Kontos, die das System nach LH-FA-44 d) nicht ausführt, im Ziel nicht
  vorhandene Rolle, Gruppe, Policy oder sonstige vorausgesetzte Definition, fehlende Transportabsicherung (außerhalb der
  IAM-Provisionierung gilt LH-FA-62 f)), Verstoß gegen die Abbildung, Verletzung der Rechtegrenze) führt in den
  dauerhaften Fehlerstatus; erschöpfte Wiederholungen und ein nicht aufklärbarer Zielzustand (das Abgleichsmerkmal
  trifft vor oder nach einer Operation mehrere Zielobjekte, oder der Zielzustand weicht auch nach erschöpften
  Wiederholungen weiterhin vom Sollzustand ab) führen in Quarantäne. Beide Zustände werden nicht automatisch
  weiterverarbeitet; Wiederaufnahme oder Verwerfen entscheidet nur die manuelle Entscheidung. Ein verworfener Auftrag,
  der der jüngste für sein Ziel und Objekt ist, lässt sich durch eine manuelle Entscheidung neu stellen: Es entsteht ein
  neuer Auftrag mit dem dann geltenden Sollzustand, auditiert; das geht nicht an einem entfernten Ziel. Wo die
  Identitätsverwaltung eingebunden ist, entscheidet niemand selbst über einen Auftrag, der eine Identität der eigenen
  Person (LH-FA-06 k)) betrifft: Wiederaufnahme, Verwerfen, Neustellen und die gemeinsame Wiederaufnahme mehrerer
  Aufträge werden für diesen Auftrag mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert.
  Dasselbe gilt, wenn die nach einer Freigabe (l)) gescheiterte Ableitung des Sollzustands wieder aufgenommen wird: Für
  Identitäten der eigenen Person wird sie abgewiesen und auditiert, für die übrigen wirkt sie. Ein nach einem Restore
  zurückgehaltener Auftrag (LH-FA-55 g)) ist ein eigener Zustand neben dauerhaftem Fehlerstatus und Quarantäne: Er
  verbraucht keine Wiederholungen und läuft nach der Freigabe (LH-FA-55 h)) mit dem dann geltenden Sollzustand. Verlangt
  er auch einschränkende Operationen, führt das System diese sofort aus und hält allein die erlaubenden zurück;
  erfolgreich ist der Auftrag erst, wenn auch diese ausgeführt sind.
- e) Die Rechtegrenze ist verletzt, wenn ein Auftrag im Zielsystem Rechte erweitern würde (etwa eine Zuordnung außerhalb
  der Positivliste der Abbildung oder an die technische Identität des Connectors selbst), den Geltungsbereich verlassen
  würde oder ein Zielobjekt ändern, deaktivieren oder löschen würde, das das System nicht verwaltet
  ([Glossar](#6-glossar): [Abbildung](#glossar-abbildung), [Positivliste](#glossar-positivliste),
  [Geltungsbereich](#glossar-geltungsbereich), [Verwaltetes Zielobjekt](#glossar-verwaltetes-zielobjekt)). Was das
  Zielsystem selbst der technischen Identität eines Connectors verwehrt, hängt an der Pflichtkonfiguration des
  Betreibers („Rechte im Ziel begrenzen“). Die Betreiberanleitung nennt sie je Ziel und sagt, was sie im Zielsystem
  begrenzt und was nicht; als begrenzt nennt sie allein, was für das Ziel nachgewiesen ist. Die Konfiguration ersetzt
  die Prüfung durch das System nicht. Nicht zugesagt ist, dass ein Zielsystem die technische Identität auf die
  Zuordnungen der Positivliste begrenzt. Voraussetzung ist, dass die technische Identität als Administrator des
  Bereichs, den ihre Pflichtkonfiguration umfasst, behandelt und ebenso geschützt wird. Was als begrenzt genannt ist,
  gilt für unmittelbare Zuordnungen; Voraussetzung ist, dass der Betreiber dafür sorgt, dass die Objekte der
  Positivliste im Zielsystem nichts Weiteres vermitteln. Je Ziel ist festgelegt, welche Felder fest gesperrt sind:
  solche, über die das Zielsystem den Zustand eines Kontos, sein Passwort oder Anmeldegeheimnis oder Mitgliedschaften
  und Rollen steuert, und solche, die die Art eines Objekts bestimmen, vom Zielsystem selbst geführt werden oder
  außerhalb des Gegenstands des Ziels liegen. Eine Abbildung, die ein Attribut oder das Abgleichsmerkmal auf ein fest
  gesperrtes Feld legt, weist das System ab; eine Freischaltung gibt es dafür nicht. Weitere je Ziel festgelegte Felder,
  aus denen ein Zielsystem oder ein nachgelagerter Dienst Rechte oder eine Anmeldung ableiten kann, weist das System
  ebenso ab, solange die Abbildung sie nicht ausdrücklich freischaltet. Eine Freischaltung ist Teil der Abbildung; die
  Freigabe nach l) weist sie als solche aus, und sie ist auditiert. Nicht zugesagt ist, dass die je Ziel festgelegten
  Felder jedes Feld umfassen, über das ein Zielsystem oder ein nachgelagerter Dienst den Zustand eines Kontos, seine
  Anmeldung oder Rechte steuert, etwa Felder weiterer Schemata, und dass das System ein nicht festgelegtes Feld erkennt.
  Mindestens fest gesperrt sind je Ziel die folgenden Kernfelder; die Festlegung je Ziel kann mehr sperren, nicht
  weniger:

  | Ziel | Zustand | Anmeldegeheimnis | Mitgliedschaften und Rollen |
  |---|---|---|---|
  | Keycloak | `enabled` | `credentials` | `realmRoles`, `clientRoles`, `groups` |
  | SCIM-Dienst | `active` | `password` | `groups`, `members`, `roles`, `entitlements` |
  | LDAP-Verzeichnis | `pwdAccountLockedTime`, Feld der Konvention (LH-FA-29 b)) | `userPassword` | `member`, `memberOf` |
  | Active Directory | `userAccountControl` | `unicodePwd`, `userPassword` | `member`, `memberOf`, `primaryGroupID` |
  | AWS IAM Identity Center | — | — | `roles` |
  | Google Workspace / Cloud Identity | `suspended` | `password` | `isAdmin`, `isDelegatedAdmin` |
  | HashiCorp Vault | `disabled` | — | `policies`, `member_entity_ids`, `member_group_ids` |
  | JDBC, Benutzer- und Rollentabellen | Spalte, über die die Abbildung deaktiviert | — | Rollenspalte, wenn die Kontentabelle auch die der Zuordnungen ist |
  | JDBC, Datenbankkonten und -rollen | `LOGIN` | `PASSWORD` | `SUPERUSER`, `CREATEROLE`, `BYPASSRLS`, `REPLICATION` |
  | SAP SuccessFactors | `status`, `endDate`, `operation` | `password` | — |

  Für AWS IAM, Azure RBAC und Kubernetes RBAC nennt dieses Kriterium keine Kernfelder.
- f) Provisionierungsziele sind Keycloak (LH-FA-25), ein SCIM-Dienst (eine Service-Instanz; LH-FA-28), ein
  LDAP-Verzeichnis (ein Verzeichnisdienst; LH-FA-29), ein Active Directory (eine Domäne; LH-FA-44), jedes der Cloud- und
  Infrastruktur-Ziele nach LH-FA-30, je unterstütztem Produkt eine JDBC-Datenbank (LH-FA-31) und SAP SuccessFactors
  (ein Mandant der Schnittstelle; LH-FA-54); eine Gruppierung wie
  „Cloud- und Infrastruktur-Ziele“ dient nur der Gliederung. Jedes Release liefert den Connector jedes dieser Ziele;
  Einheit des Nachweises ist das Ziel. Ein Anwender muss keinen Connector einbinden.
- g) Jedes Ziel hat in jedem Release eine reproduzierbare Testumgebung, an der seine Integrations-E2E (LH-QA-24,
  LH-QA-27 bis LH-QA-30, LH-QA-36, LH-QA-41), seine Lebenszyklus-E2E (LH-QA-32) und seine Bestandsaufnahme (LH-QA-38)
  laufen. Für Google Workspace / Cloud Identity ist sie eine reproduzierbare Emulation der Directory API, für SAP
  SuccessFactors eine reproduzierbare Emulation seiner Schnittstelle; der Release-Nachweis weist beide eigens als
  Emulation aus.
- h) Für das Ziel LDAP-Verzeichnis ist allein das Referenzverzeichnis (LH-RB-09) zugesagt. Active Directory ist ein
  eigenes Ziel (LH-FA-44); ein anderes Verzeichnis ist kein zugesagtes Ziel.
- i) Die Konfiguration eines Ziels (Connector-Konfiguration, Abbildung, Geltungsbereich und Positivliste) gehört genau
  einem Mandanten; ein Auftrag eines Mandanten erreicht nur die Ziele dieses Mandanten (LH-FA-36). Änderungen der
  Abbildung mit Geltungsbereich und Positivliste und das Einschalten der automatischen Erstübernahme (j)) brauchen die
  Freigabe durch eine zweite Person (l)). Die übrige Connector-Konfiguration legt allein der Betreiber fest; keine
  Handlung eines Mandanten ändert sie. Die Freigabe durch eine zweite Person gilt nicht für die übrige
  Connector-Konfiguration. Die Verweise auf die Zugangsdaten eines Ziels (Port zur
  [Secret-Verwaltung](#glossar-secret-verwaltung)) legt allein der Betreiber fest und bindet sie an den Mandanten und an
  die Gegenstelle, für die sie gelten; keine Konfiguration eines Mandanten legt sie fest oder ändert sie, und das
  Framework verwendet einen Verweis nur in diesem Mandanten und nur gegenüber dieser Gegenstelle.
- j) Für eine Identität im Zustand `PLANNED` entsteht kein Provisionierungsauftrag (LH-FA-48). Ein vorhandenes, nicht
  verwaltetes Konto ordnet das System auf bestätigte Anforderung zu (LH-FA-46). Einen
  [Service-Account](#glossar-service-account) übernimmt kein Auftrag selbsttätig (LH-FA-25 f)), ebenso wenig ein Konto,
  das an die Stelle eines verschwundenen verwalteten getreten ist (o)). Ein anderes Konto
  übernimmt ein Auftrag nur, wenn die Konfiguration des Ziels die automatische Erstübernahme ausdrücklich einschaltet;
  ohne diese Einstellung (Default: nur nach Bestätigung) verletzt ein Auftrag, dessen Abgleichsmerkmal ein solches Konto
  trifft, die Rechtegrenze (e)), und es entsteht kein zweites Konto. Bei AWS IAM Identity Center übernimmt kein Auftrag
  selbsttätig, und die Einstellung lässt sich dort nicht einschalten (LH-FA-30). Das Einschalten ist berechtigt
  (Deny-by-default, LH-FA-06) und auditiert. Verlangt ein Kriterium eines Ziels die Wiederverwendung eines vorhandenen
  Objekts über das Abgleichsmerkmal, gilt sie für verwaltete Objekte und für nicht verwaltete nur bei eingeschalteter
  automatischer Erstübernahme. Ein in der Bestandsaufnahme ausgenommenes Konto wird auch dann nicht über die
  Erstübernahme verwaltet: Ein Auftrag, dessen Abgleichsmerkmal es trifft, verletzt die Rechtegrenze. Ein Attribut, das
  einem Ziel als Abgleichsmerkmal dient, ändert nur, wem die Policy das Ändern dieses Attributs ausdrücklich erlaubt,
  und niemand an einer Identität der eigenen Person (LH-FA-06 k)). Das gilt auch für Befehle von Prozessen (LH-FA-50
  g)). Beim Anlegen eines neuen Objekts braucht es die ausdrückliche Erlaubnis zum Ändern nicht; an einer neu angelegten
  Identität der eigenen Person setzt es trotzdem niemand (LH-FA-50 h)). Ist ein Abgleichs- oder Korrelationsmerkmal
  berechnet, gilt das für jedes Attribut, aus dem es berechnet wird, beim Korrelationsmerkmal an unverknüpften
  Identitäten (LH-FA-45 c)); das Zurückschreiben des berechneten Werts selbst braucht keine eigene Erlaubnis (LH-FA-50
  g)).
- k) Eigentumsnachweis: Ein Objekt, das ein Auftrag angelegt hat, ist auch dann verwaltet, wenn der Auftrag vor der
  Verifikation ersetzt wird oder die Antwort der Anlage verloren geht, sofern sich die Anlage nachweisen lässt: durch
  die Kennung, die das Ziel bei der Anlage geliefert hat, durch eine vom System vorab gewählte Kennung oder durch ein
  Kennzeichen des Systems am Objekt. Bietet ein Ziel eine vorab gewählte Kennung oder ein Kennzeichen, verlangt die
  Abbildung eines davon. Bietet es keines, gilt das Objekt nach verlorener Antwort als nicht verwaltet: Die Wiederholung
  übernimmt es nicht (j)) und legt kein zweites an, und zugeordnet wird es über die Bestandsaufnahme (LH-FA-46). Die
  Wiederverwendung in den Kriterien „Wiederholung nach Timeout“ der Ziele setzt den Nachweis voraus. Die
  Anwenderdokumentation nennt je Ziel, welcher Nachweis möglich ist.
- l) Freigabe durch eine zweite Person: Jede Änderung der Abbildung eines Ziels (auch des Geltungsbereichs und der
  Positivliste), auch die erste, und jedes Einschalten der automatischen Erstübernahme wird erst wirksam, wenn ein
  anderer Principal als der Vorlegende sie freigibt ([Vier-Augen-Regel](#glossar-vier-augen-regel)). Wo die
  Identitätsverwaltung eingebunden ist, sind beide auch nicht dieselbe Person (LH-FA-06 k)), und ist einem der beiden
  keine Identität zugeordnet, wird die Freigabe abgewiesen. Die Freigabe braucht eine eigene Berechtigung
  (Deny-by-default, LH-FA-06). Bis zur Freigabe gilt der bisherige Stand; ein Ziel ohne freigegebene Abbildung hat
  keine. Je Ziel ist höchstens eine Änderung offen, und freigegeben wird genau der vorgelegte Inhalt. Der Vorlegende
  kann eine offene Änderung zurückziehen, ein zur Freigabe berechtigter Principal sie ablehnen; beides lässt den Stand
  unverändert. Vorlegen, Freigeben, Ablehnen und Zurückziehen sind auditiert. Das Ausschalten der Erstübernahme braucht
  keine Freigabe; es ist berechtigt (Deny-by-default, LH-FA-06), wirkt sofort und ist auditiert. Sonst ändert keine
  Handlung eines Mandanten den Stand ohne die Freigabe. Mit der Freigabe folgt der Sollzustand aller betroffenen
  Identitäten dem neuen Stand, und die Provisionierungsaufträge dafür entstehen. Die Freigabe wird abgewiesen, wenn
  danach eine nicht beendete Zuweisung ohne genehmigte Anfrage eine Genehmigung bräuchte, weil die Abbildung Identitäten
  auf eine Mehrnutzerklasse (n)) legt oder die Identität in diesem Ziel einen
  [Service-Account](#glossar-service-account) führt (LH-FA-39 g)). Vorlegen und Freigeben werden auch abgewiesen, wenn
  die Abbildung die Identitäten auf eine andere Objektklasse legt als die, unter der das Ziel für sie verwaltete Konten,
  offene Zuordnungen oder nicht abgeschlossene Aufträge führt. Voraussetzung für das Einrichten eines Ziels sind zwei
  Personen im Mandanten. Eine Prüfung auf eigene Vorteile nach LH-FA-50 h) findet für diese Änderungen nicht statt.
- m) Entfernen eines Ziels: Ein Ziel entfernt allein der Betreiber, ausdrücklich. Damit entfallen ohne Freigabe nach l)
  seine Abbildung und die automatische Erstübernahme, offene Änderungen verfallen, und jeder nicht abgeschlossene
  Auftrag des Ziels wird ohne weiteren Aufruf verworfen und auditiert. Das System ändert dabei nichts im Ziel; die
  Aufzeichnungen über verwaltete Konten bleiben; eine Identität mit einem dort nicht bestätigt deaktivierten Konto lässt
  sich nur mit der Bestätigung nach LH-FA-02 löschen. Geht ein Entfernen durch einen Restore verloren, lässt es sich
  wiederholen, ohne das Ziel zuvor erneut zu binden. Wird das Ziel erneut eingerichtet, braucht die Abbildung eine neue
  Freigabe, und der Sollzustand aller betroffenen Identitäten folgt ihr. Fehlt in der Konfiguration ein Ziel mit
  freigegebener Abbildung, ohne dass es entfernt wurde, scheitert die Initialisierung (LH-FA-09). Solange ein Ziel
  entfernt ist, bewirken Austritt, Sperre und Entzug dort nichts.
- n) Mehrnutzerklassen: Eine [Mehrnutzerklasse](#glossar-mehrnutzerklasse) ist eine Objektklasse eines Ziels, deren
  Rechte mehrere nutzen können, etwa eine Gruppe über ihre Mitglieder, eine Rolle, die andere annehmen, oder ein
  Dienstkonto, das mehrere verwenden. Gewöhnliche Benutzerkonten (eine Person, ein Konto) gehören nicht dazu. Ob eine
  Abbildung Identitäten auf eine Mehrnutzerklasse legt, meldet der Connector; maßgeblich ist die Klasse, nicht das
  einzelne Zielobjekt. Eine Rolle mit Rechten in einem Ziel mit solcher Abbildung ist genehmigungspflichtig (LH-FA-39
  g)). Die Mehrnutzerklassen je Ziel, soweit sein Gegenstand eine Klasse umfasst:

  | Ziel | Mehrnutzerklassen | Keine Mehrnutzerklasse |
  |---|---|---|
  | Keycloak | keine (zu Service-Accounts unten) | Benutzer |
  | SCIM-Dienst | Gruppen (Identitäten darauf abgewiesen, a)) | Benutzer |
  | LDAP-Verzeichnis | Gruppen (Identitäten darauf abgewiesen, a)) | Benutzer |
  | Active Directory | Gruppen (Identitäten darauf abgewiesen, a)) | Benutzer |
  | AWS IAM | Gruppen, Rollen | Benutzer |
  | AWS IAM Identity Center | Gruppen | Benutzer |
  | Google Workspace / Cloud Identity | Gruppen | Benutzer |
  | Azure RBAC | Gruppen, Dienstprinzipale | Benutzer |
  | Kubernetes RBAC | Benutzer, Gruppen, Dienstkonten | — |
  | HashiCorp Vault | Entities, Gruppen | — |
  | JDBC-Datenbank | keine | Datenbankkonten, Benutzerzeilen |
  | SAP SuccessFactors | keine | Personen mit ihren Benutzern |

  Ein [Service-Account](#glossar-service-account) bei Keycloak (LH-FA-25 f)) ist ein Benutzer, und seine Klasse ist
  keine Mehrnutzerklasse. Dennoch ist eine Rolle mit Rechten dort für seine Identität genehmigungspflichtig wie bei
  einer Mehrnutzerklasse (LH-FA-39 g)).

  Für Benutzer bei Kubernetes und Entities bei Vault, und für keine andere Klasse, kann der Betreiber je Ziel
  ausdrücklich und mit einer Begründung erklären, dass dort jeder Name bzw. jede Entity genau einer Person oder einem
  Programm gehört. Solange die Erklärung gilt, zählt die Klasse an diesem Ziel nicht als Mehrnutzerklasse; ohne sie
  zählt sie. Die Erklärung ist eine Eingabe des Betreibers wie die Bindung der Zugangsdaten (i)) und keine Konfiguration
  eines Mandanten: Keine Handlung eines Mandanten gibt sie ab, ändert sie oder nimmt sie zurück. Sie wirkt ohne Freigabe
  nach l), und das Erklären und das Zurücknehmen sind auditiert. Nach der Rücknahme braucht jede neue Zuweisung wieder
  eine Genehmigung; bestehende Zuweisungen bleiben. Nicht zugesagt ist, dass das System die Erklärung oder die Meldung
  eines eigenen Connectors prüft. Die Regel zu Mehrnutzerklassen gilt nicht für ein Konto einer anderen Klasse, das
  mehrere verwenden, ausgenommen ein Service-Account bei Keycloak.

  Unabhängig von der Erklärung wird bei Kubernetes ein Benutzer- oder Gruppenname, der mit `system:` beginnt, nie
  zugeordnet oder angelegt (LH-FA-30).
- o) Verschwundenes Konto: Führt ein Ziel mit eigenen Konten ein verwaltetes Konto einer Identität nicht mehr, ist ein
  Auftrag, der es deaktivieren, löschen oder aus Sicherheitssperre, Beurlaubung oder Austritt seine Zuordnungen
  entziehen soll, ohne Schreiben im Ziel erfolgreich, und das Fehlen hindert das Löschen der Identität nicht (LH-FA-02).
  Besteht stattdessen ein anderes Konto mit demselben Abgleichsmerkmal, bleibt es unberührt und lässt sich allein über
  die bestätigte Zuordnung (LH-FA-46) neu zuordnen, auch bei eingeschalteter automatischer Erstübernahme (j)); dabei
  wird die bisherige Aufzeichnung erst mit der Bestätigung durch Lesen abgelöst, und die Ablösung ist auditiert. Das
  System meldet das fehlende Konto und das an seiner Stelle gefundene. Verlangt der Sollzustand ein aktives Konto und
  besteht kein anderes, gelten die Regeln des Ziels für das Anlegen; ein [Service-Account](#glossar-service-account)
  wird nie angelegt (LH-FA-25 f)). Bei Zielen ohne eigene Konten gilt die Regel nicht. Als nicht mehr geführt gilt jedes
  Konto, das ein erfolgreiches Lesen im Geltungsbereich nicht liefert, auch ein daraus verschobenes, der technischen
  Identität verborgenes oder noch nicht sichtbares. Sperre und Austritt gelten damit als ausgeführt; auf ein neu
  entstandenes Konto wirken sie erst, wenn es zugeordnet ist, und die Identität lässt sich löschen, während es aktiv
  ist. Zuordnungen, die ein Ziel außerhalb des Kontos führt, entzieht ein solcher Auftrag nicht. Ein neu angelegtes
  Konto mit derselben Kennung wie das gelöschte behandelt das System als das verwaltete. Die Meldung nennt das Ziel, die
  Identität, deren Konto fehlt, und ob ein anderes an seiner Stelle gefunden ist; Namen und Kennungen im Zielsystem
  trägt sie nicht.
- p) Entzüge: Entzug ist das Deaktivieren, das Löschen, das Entziehen einer Zuordnung und das Entfernen eines Werts aus
  einem freigeschalteten Feld (e)) eines verwalteten Objekts. Die Entzüge, die ein Auftrag verlangt, führt das System
  auch dann aus, wenn ein anderer Teil desselben Auftrags, auch ein anderer Entzug, abgewiesen wird oder scheitert, auch
  eine verweigerte oder nicht auswertbare Rückführung eines Attributs (LH-FA-50 g)). Wird ein Wert durch
  einen anderen ersetzt, ist das Entfernen des bisherigen ein Entzug und das Schreiben des neuen ein neues Recht; bei
  einem Feld mit mehreren Werten gilt das je Wert. Ein Auftrag, bei dem ein Teil abgewiesen wird oder scheitert, gilt
  nie als erfolgreich. Nicht erfasst ist, was den Entzug selbst trifft: ein nicht verwaltetes Objekt, ein Objekt
  außerhalb des Geltungsbereichs oder der Abbildung, die technische Identität selbst, ein Löschen, das die Abbildung
  nicht zulässt, ein Feld, dessen verlangten Inhalt das System nicht bestimmen kann, eine Verbindung, die nicht zustande
  kommt, ein Zielsystem, das den Entzug abweist, ein Connector, der die Arbeit verweigert (LH-FA-25 e)), und ein
  überholter oder verworfener Auftrag. Nicht erfasst ist das Entfernen eines Werts in SAP SuccessFactors durch den
  ausgelieferten Connector (LH-FA-54 a)). Nicht erfasst ist außerdem ein Entzug, der den Klartext eines
  pseudonymisierten Werts braucht, solange das Zusatzwissen (LH-FA-33) nicht verfügbar ist; er braucht ihn allein, um
  das Objekt zu adressieren, um zurückzunehmende Werte zu bestimmen oder um beim Ersetzen eines Objekts ein Feld
  mitzusenden, das das Zielsystem beim Lesen nicht liefert. Neue Rechte, also neue Zuordnungen, das Aktivieren und das
  Schreiben eines Werts in ein freigeschaltetes Feld, vergibt ein Auftrag erst, wenn seine Entzüge ausgeführt sind; wird
  einer abgewiesen oder gelingt er nicht, vergibt er keine, bei keinem Ziel. Lässt ein Zielsystem einen bisherigen Wert
  nicht ohne Nachfolger entfernen, ersetzt das System ihn in einem Schritt, erst wenn die übrigen Entzüge ausgeführt
  sind; weist das System einen anderen Teil des Auftrags ab oder gelingt ein anderer Entzug nicht, bleibt der bisherige
  Wert bestehen. In je Ziel festgelegten Feldern, in denen ein Wert allein einschränkt, sodass ohne ihn mehr erlaubt
  ist, ist jedes Entfernen und Ändern kein Entzug, sondern ein neues Recht. Nicht zugesagt ist, dass das Entfernen eines
  Werts aus einem anderen Feld im Zielsystem nichts erlaubt, was vorher nicht erlaubt war.
- q) Gemeinsame Zielobjekte: Änderungen an einem Zielobjekt, das Aufträge zu verschiedenen Objekten des Systems ändern,
  etwa die Mitgliederliste einer Gruppe, führt das System nacheinander aus, auch über mehrere Prozesse einer
  Installation, sodass kein Auftrag die Änderung eines anderen zurücknimmt. Nicht zugesagt ist das gegenüber Änderungen,
  die nicht von dieser Installation stammen, gegenüber einem Aufruf mit unbekanntem Ausgang, der erst nach dem folgenden
  wirkt, und bei einem eigenen Connector, der sich nicht daran hält; wo ein Zielsystem eine Liste allein als Ganzes
  schreiben lässt, kann dann ein ergänzter Eintrag verloren gehen und ein entfernter zurückkehren.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Zielsystem ist angebunden und eine berechtigte Änderung erzeugt einen
  Provisionierungsauftrag. Wenn: der Connector die Operation erfolgreich bestätigt. Dann: der Auftrag wechselt
  nachvollziehbar auf erfolgreich, speichert externe Korrelation sowie Ergebnis ohne Secrets, und das Ergebnis wird als
  Audit-Ereignis erfasst.
- **Boundary:** Gegeben: Das Zielsystem meldet einen temporären Fehler und wird nach einem Retry wieder erreichbar.
  Wenn: die Retry-Policy ausgeführt wird. Dann: derselbe logische Auftrag wird erneut versucht und erreicht ohne
  doppelte wirksame Anlage den Sollzustand, soweit das Zielsystem Idempotenz unterstützt; andernfalls erfolgt
  Vorab-Abgleich.
- **Boundary (Quarantäne):** Gegeben: Die letzte nach Retry-Policy zulässige Wiederholung eines Auftrags gelingt bzw.
  scheitert. Wenn: der Auftrag ausgeführt wird. Dann: gelingt sie, endet der Auftrag als erfolgreich ohne Quarantäne;
  scheitert sie, sind die Wiederholungen erschöpft und der Auftrag wechselt in Quarantäne.
- **Boundary (verschwundenes Konto):** Gegeben: Ein verwaltetes Konto, das jemand im Ziel gelöscht und unter demselben
  Abgleichsmerkmal neu angelegt hat, bei eingeschalteter automatischer Erstübernahme (o)). Wenn: die Identität gesperrt,
  die Sperre aufgehoben und danach das neue Konto bestätigt zugeordnet wird. Dann: ist der Auftrag zur Sperre ohne
  Schreiben erfolgreich und das neue Konto unverändert, nach dem Aufheben bleibt es unverwaltet und der Auftrag
  verletzt die Rechtegrenze, und erst die Zuordnung löst die Aufzeichnung auditiert ab.
- **Boundary (Meldung nennt den Gegenstand):** Gegeben: Ein verwaltetes Konto, das jemand im Ziel gelöscht und unter
  demselben Abgleichsmerkmal neu angelegt hat, und ein verwalteter Service-Account, der Verwaltungsrechte erhalten hat
  (LH-FA-25 f)). Wenn: der Zielbestand abgeglichen wird, ohne dass ein Auftrag offen ist. Dann: nennt jede Meldung das
  Ziel und die betroffene Identität, die erste auch, dass ein anderes Konto gefunden ist, und keine Namen und Kennungen
  im Zielsystem.
- **Boundary (Entzug neben gescheitertem Teil):** Gegeben: Ein verwaltetes Konto mit einer Zuordnung und ein Auftrag,
  der es deaktiviert, die Zuordnung entzieht und zugleich eine Änderung verlangt, die nicht gelingt (eine Zuordnung
  außerhalb der Positivliste, eine im Ziel nicht vorhandene Definition, ein vom Zielsystem abgewiesener Wert oder ein
  Fehler bis zur Erschöpfung der Wiederholungen). Wenn: der Auftrag ausgeführt wird. Dann: sind Deaktivieren und Entzug
  im Zielsystem umgesetzt, soweit der Gegenstand des Ziels sie vorsieht, die andere Änderung wirkt nicht, und der
  Auftrag gilt nicht als erfolgreich, sondern endet nach d).
- **Boundary (Wert zurückgenommen neben abgewiesenem Teil):** Gegeben: Ein verwaltetes Konto, das in einem
  freigeschalteten Feld Werte trägt, und je ein Auftrag, der einen davon entfernt bzw. durch einen neuen ersetzt und
  zugleich eine Zuordnung außerhalb der Positivliste verlangt. Wenn: er ausgeführt wird. Dann: ist der entfernte bzw.
  bisherige Wert im Zielsystem nicht mehr vorhanden, soweit es ihn ohne Nachfolger entfernen lässt, und sonst
  unverändert, kein neuer Wert ist geschrieben, die weiter verlangten Werte bestehen, und der Auftrag gilt nicht als
  erfolgreich; ein Feld, in dem ein Wert allein einschränkt, ist unverändert (p)).
- **Boundary (abgewiesener Entzug):** Gegeben: Ein Auftrag, der einem verwalteten Konto zwei Zuordnungen entzieht, ihm
  eine neue gibt und es aktiviert, und ein Zielsystem, das den ersten Entzug abweist. Wenn: der Auftrag ausgeführt wird.
  Dann: ist der zweite Entzug umgesetzt, die neue Zuordnung ist nicht gesetzt, das Konto ist nicht aktiviert, und der
  Auftrag gilt nicht als erfolgreich.
- **Negative (Entzug ohne Zusatzwissen):** Gegeben: Das Zusatzwissen ist nicht verfügbar, und je ein Auftrag, der
  einem verwalteten Konto eine Zuordnung entzieht, an einem Zielsystem, das Teiländerungen kennt, und an einem, das das
  Konto nur als Ganzes ersetzen lässt und ein Feld aus einem rückführbar pseudonymisierten Attribut beim Lesen nicht
  liefert. Wenn: die Aufträge ausgeführt werden. Dann: ist die Zuordnung am ersten entzogen; am zweiten bleibt das
  Konto unverändert, und der Auftrag gilt nicht als erfolgreich.
- **Boundary (gemeinsames Zielobjekt):** Gegeben: Zwei verwaltete Konten, deren Mitgliedschaften dasselbe Zielobjekt
  führt, und zwei Prozesse der Installation. Wenn: gleichzeitig ein Auftrag die Mitgliedschaft des ersten entzieht und
  einer die des zweiten ändert. Dann: sind beide Änderungen im Zielsystem wirksam, und kein Eintrag ist zurückgekehrt
  oder verloren.
- **Negative (Feld für Zustand oder Rechte):** Gegeben: Je Ziel nach f), das Attribute schreibt, eine Änderung der
  Abbildung, die ein Attribut auf ein Feld ohne Freischaltmöglichkeit legt und es zugleich freischalten will, und, wo
  das Ziel ein freischaltbares Feld hat, eine, die ein Attribut ohne Freischaltung darauf legt (e)). Wenn: sie vorgelegt
  werden. Dann: wird jede mit einer eindeutigen Fehlerkennung abgewiesen, und es entsteht keine Änderung und kein
  Auftrag.
- **Negative (Kernfeld):** Gegeben: Zu jedem Kernfeld jedes Ziels (e)) eine Änderung der Abbildung, die ein Attribut,
  und eine, die das Abgleichsmerkmal darauf legt, je ohne und mit Freischaltung. Wenn: sie vorgelegt werden. Dann: wird
  jede mit einer eindeutigen Fehlerkennung abgewiesen, und es entsteht keine Änderung und kein Auftrag.
- **Happy Path (Freischaltung):** Gegeben: Ein Ziel mit einem freischaltbaren Feld (e)) und eine Änderung der Abbildung,
  die es freischaltet und ein Attribut darauf legt. Wenn: ein Principal sie vorlegt und ein anderer sie freigibt. Dann:
  weist die offene Änderung das Feld als freigeschaltet aus, Vorlegen und Freigeben nennen es im Audit, und der folgende
  Auftrag schreibt das Feld im Zielsystem.
- **Negative:** Gegeben: Der Connector erhält ungültige Zugangsdaten, einen dauerhaften Validierungsfehler, eine vom
  Zielsystem dauerhaft abgelehnte Operation, eine im Ziel nicht vorhandene Rolle, Gruppe oder Policy oder einen Auftrag,
  den die Abbildung nicht zulässt. Wenn: eine Operation gestartet wird. Dann: der Auftrag erhält einen dauerhaften
  Fehlerstatus mit diagnostizierbarem Fehlercode; keine unendliche Retry-Schleife; das Ergebnis wird als Audit-Ereignis
  erfasst; er wird nicht automatisch weiterverarbeitet, und den Ausgang bestimmt ausschließlich die manuelle
  Entscheidung nach dem Kriterium „Negative (Quarantäne)“.
- **Negative (Quarantäne):** Gegeben: Die Wiederholungen eines Auftrags sind erschöpft, das Abgleichsmerkmal trifft vor
  oder nach einer Operation mehrere Zielobjekte, oder der Zielzustand weicht auch nach erschöpften Wiederholungen
  weiterhin vom Sollzustand ab. Wenn: der Auftrag nicht abgeschlossen werden kann. Dann: wechselt er in Quarantäne und
  wird nicht automatisch weiterverarbeitet; den Ausgang bestimmt ausschließlich eine autorisierte, auditierte manuelle
  Entscheidung (Wiederaufnahme oder Verwerfen). Eine nicht ausdrücklich berechtigte Entscheidung wird abgewiesen
  (Deny-by-default); der Auftrag bleibt in Quarantäne und der Versuch wird auditiert.
- **Negative (eigener Auftrag):** Gegeben: Je ein quarantänierter und ein dauerhaft fehlgeschlagener Auftrag zu der
  Identität einer Person P und zu einer von ihr verantworteten Dienstidentität, dazu ein Auftrag zu einer anderen
  Person, die Identitätsverwaltung eingebunden und P mit jeder Erlaubnis. Wenn: P, auch über einen zweiten Principal,
  einzeln wiederaufnimmt, verwirft und die quarantänierten gemeinsam wiederaufnimmt. Dann: wird jede Entscheidung zu den
  Aufträgen der eigenen Person abgewiesen und auditiert, und sie bleiben unverändert; die zum Auftrag der anderen Person
  wirkt.
- **Negative (eigene Ableitung):** Gegeben: Nach einer Freigabe (l)) eine endgültig gescheiterte Ableitung des
  Sollzustands für die Identität einer Person P und eine für eine andere, die Identitätsverwaltung eingebunden und P mit
  jeder Erlaubnis. Wenn: P die Ableitung wiederaufnimmt. Dann: wird die zur eigenen Person abgewiesen und auditiert und
  bleibt gescheitert; die zur anderen Person läuft wieder.
- **Negative (Transport):** Gegeben: Für ein Zielsystem ist keine Transportabsicherung der Verbindung gegeben. Wenn:
  eine Operation gestartet wird. Dann: wird keine Verbindung aufgebaut und keine Zugangsdaten werden übertragen; der
  Auftrag endet im dauerhaften Fehlerstatus, außerhalb der IAM-Provisionierung wartet er nach LH-FA-62 f); in keinem
  Fall gilt er stillschweigend als erfolgreich.
- **Boundary (Transport, Abweichung):** Gegeben: Der Anwender hat die Anforderung an das Zertifikat der Gegenstelle
  bewusst gelockert (etwa eine kürzere Schlüssellänge), für alle Ziele oder für ein Ziel. Wenn: das Framework
  initialisiert und die Verbindung aufgebaut wird. Dann: gilt die Lockerung nur im benannten Bereich, ist begründet und
  im Bericht und im Audit ausgewiesen; die übrige Prüfung des Zertifikats bleibt aktiv, und ein Wert unter der
  dokumentierten Untergrenze wird bei der Initialisierung abgewiesen (LH-FA-15).
- **Negative (Rechtegrenze):** Gegeben: Ein Auftrag, der im Zielsystem Rechte erweitern, den Geltungsbereich verlassen
  oder ein nicht verwaltetes Zielobjekt ändern, deaktivieren oder löschen würde. Wenn: der Auftrag ausgeführt wird.
  Dann: endet er im dauerhaften Fehlerstatus, ohne dass das Verletzende im Zielsystem aufgerufen wird oder wirkt; allein
  zugleich verlangte zulässige Entzüge sind ausgeführt (p)); seine Wiederaufnahme wird abgewiesen, solange der Auftrag
  die Grenze verletzt (zulässig sind das Verwerfen und ein neuer Auftrag mit zulässigem Inhalt).
- **Boundary (Drift):** Gegeben: Ein vom System verwaltetes Objekt im Zielsystem wurde nach einem erfolgreichen Auftrag
  von dritter Seite geändert. Wenn: der Abgleich mit dem Sollzustand läuft. Dann: wird die Abweichung erkannt und als
  Audit-Ereignis erfasst; ob sie auf den Sollzustand zurückgeführt oder nur gemeldet wird, bestimmt die dokumentierte,
  konfigurierbare Drift-Policy.
- **Boundary (Fremdbestand):** Gegeben: Im Zielsystem existieren Objekte oder Zuordnungen, die das System nicht
  verwaltet. Wenn: Aufträge ausgeführt oder der Zielbestand abgeglichen wird. Dann: bleiben sie unverändert; sie werden
  höchstens gemeldet und nie geändert, deaktiviert oder gelöscht.
- **Boundary (Entzug):** Gegeben: Der Sollzustand verlangt den Entzug einer Zuordnung, die Deaktivierung oder das
  Löschen eines verwalteten Objekts, soweit der Gegenstand des Ziels (LH-FA-25, LH-FA-28 bis LH-FA-31, LH-FA-44,
  LH-FA-54) diese
  Operation vorsieht. Wenn: der Auftrag ausgeführt wird. Dann: ist der Entzug im Zielsystem umgesetzt und durch Lesen
  verifiziert; eine Wiederholung erzeugt keine weitere Wirkung.
- **Boundary (Lieferung):** Gegeben: Ein Release-Kandidat. Wenn: der Release-Nachweis erstellt wird. Dann: führen
  Publikationsmanifest und Artefakte den Connector jedes Ziels nach f), und der Release-Nachweis führt je Ziel den
  bestandenen Lauf seiner Integrations-E2E und seiner Lebenszyklus-E2E; die Testumgebungen für Google Workspace / Cloud
  Identity und SAP SuccessFactors sind als Emulation ausgewiesen.
- **Negative (Lieferung unvollständig):** Gegeben: Ein Release-Kandidat, in dem für ein Ziel nach f) das Artefakt des
  Connectors oder sein Eintrag im Publikationsmanifest fehlt oder der Lauf seiner Integrations-E2E oder Lebenszyklus-E2E
  fehlt, nicht ausgeführt oder fehlgeschlagen ist. Wenn: das Release-Gate läuft. Dann: schlägt es fehl und nennt das
  Ziel; es wird nichts publiziert.
- **Boundary (Betreiberanleitung):** Gegeben: Die Betreiberanleitung der Release-Dokumentation. Wenn: sie geprüft wird.
  Dann: nennt sie für jedes Ziel nach f) die Pflichtkonfiguration „Rechte im Ziel begrenzen“ und, was diese im
  Zielsystem begrenzt und was nicht; fehlt eines davon für ein Ziel, schlägt das Release-Gate fehl.
- **Negative (Erstübernahme nur nach Bestätigung):** Gegeben: Ein Ziel ohne eingeschaltete automatische Erstübernahme,
  ein vorhandenes privilegiertes Konto und ein Principal, der das Abgleichsmerkmal ändern darf. Wenn: er das Merkmal
  einer anderen Identität auf dieses Konto setzt, eine genehmigungsfreie Rolle zugewiesen wird und der Auftrag läuft,
  und wenn er das Merkmal an der eigenen Identität oder an einer von ihm verantworteten Dienstidentität ändert oder eine
  solche neu mit diesem Merkmal anlegt. Dann: endet der Auftrag im dauerhaften Fehlerstatus, das Konto bleibt
  unverändert, es entsteht kein zweites, und Änderung und Anlage mit eigenem Merkmal werden abgewiesen und auditiert.
- **Boundary (verlorene Antwort):** Gegeben: Ein Ziel mit Eigentumsnachweis und eines ohne. Wenn: eine Anlage im Ziel
  wirkt, die Antwort verloren geht und der Auftrag wiederholt wird. Dann: verwendet er im ersten das angelegte Objekt;
  im zweiten verletzt er die Rechtegrenze, und in keinem entsteht ein zweites Objekt.
- **Boundary (Sperre nach der Anlage):** Gegeben: Ein Konto, dessen Anlage gelungen, aber noch nicht verifiziert ist.
  Wenn: die Identität unter die Sicherheitssperre kommt. Dann: deaktiviert der folgende Auftrag dieses Konto.
- **Negative (Zugang zum Ziel):** Gegeben: Die Mandanten A und B mit je einem Ziel und vom Betreiber gebundenem Verweis
  auf die Zugangsdaten. Wenn: ein in A berechtigter Principal den Verweis von B oder einen frei gewählten Verweis
  konfiguriert oder die Adresse seines Ziels auf eine andere Gegenstelle ändert und ein Auftrag läuft. Dann: wird keine
  Verbindung aufgebaut, keine Zugangsdaten werden übertragen, und der Versuch ist mit Fehlerkennung nachvollziehbar.
- **Negative (Identitäten als Gruppen):** Gegeben: Ein SCIM-, LDAP- oder Active-Directory-Ziel und eine Änderung der
  Abbildung, die Identitäten auf eine Gruppenklasse abbildet, dazu eine, die Identitäten Gruppen zuordnet und, wo das
  Ziel eine Gruppenklasse zum Abbilden kennt, Quellobjekte eines anderen Typs auf sie abbildet. Wenn: beide vorgelegt
  werden. Dann: wird die erste mit einer eindeutigen Fehlerkennung abgewiesen, und es entsteht keine Änderung und kein
  Auftrag; die zweite wird angenommen.
- **Boundary (Gruppe eines Cloud-Ziels):** Gegeben: Ein Cloud- oder Infrastruktur-Ziel, in dem das System Gruppen anlegt
  und ihnen Policies zuordnet, eine vorgelegte Abbildung, die Identitäten auf die Gruppenklasse abbildet und das Löschen
  zulässt, und eine Identität mit genehmigter Zuweisung einer Rolle, deren Berechtigung dort eine Policy gibt. Wenn: die
  Abbildung freigegeben wird und die Identität später bis über die Löschfrist austritt. Dann: wird die Abbildung
  angenommen, und das System legt für die Identität eine Gruppe an und ordnet ihr die Policy zu; mit dem Austritt ist
  die Policy von der Gruppe gelöst, die Gruppe besteht auch nach der Löschfrist, und der Connector ruft kein Löschen
  einer Gruppe auf.
- **Negative (übrige Connector-Konfiguration):** Gegeben: Ein Principal eines Mandanten mit jeder Erlaubnis, die ein
  Mandant vergeben kann. Wenn: er die Connector-Konfiguration außerhalb von Abbildung, Geltungsbereich, Positivliste und
  Erstübernahme ändern will. Dann: gibt es dafür keine Operation, und die Konfiguration bleibt, wie der Betreiber sie
  festgelegt hat.
- **Happy Path (Freigabe der Abbildung):** Gegeben: Zwei Principals verschiedener Personen, einer berechtigt, Änderungen
  vorzulegen, einer, sie freizugeben. Wenn: der erste eine Änderung der Positivliste vorlegt und der zweite sie
  freigibt. Dann: gilt bis zur Freigabe der bisherige Stand, und es entsteht daraus kein Auftrag; danach gilt der neue,
  und Vorlegen wie Freigeben stehen im Audit.
- **Negative (Freigabe durch dieselbe Person):** Gegeben: Eine Person mit zwei Principals, der die Policy alles erlaubt,
  bei eingebundener Identitätsverwaltung. Wenn: sie eine Änderung der Abbildung oder das Einschalten der Erstübernahme
  vorlegt und selbst freigibt. Dann: wird die Freigabe abgewiesen und auditiert, und der bisherige Stand gilt.
- **Boundary (Ausschalten der Erstübernahme):** Gegeben: Ein Ziel mit eingeschalteter automatischer Erstübernahme. Wenn:
  ein dazu berechtigter Principal sie allein ausschaltet. Dann: wirkt das ohne Freigabe sofort und ist auditiert.
- **Boundary (Ziel entfernen):** Gegeben: Ein Ziel mit freigegebener Abbildung, verwaltetem Konto und offenem Auftrag.
  Wenn: es ohne Entfernen aus der Konfiguration genommen und initialisiert wird, danach entfernt wird, die Identität
  austritt und das Ziel erneut eingerichtet wird. Dann: scheitert die erste Initialisierung; mit dem Entfernen ist der
  Auftrag verworfen und auditiert, und es gibt keinen Zielaufruf; nach der neuen Freigabe ist das Konto deaktiviert.

**Out-of-Scope:** Garantierte Unterstützung aller denkbaren Zielsysteme; Ziele sind die in f) genannten, eine Aufnahme
weiterer Zielsysteme braucht eine Änderung des Lastenhefts; andere Verzeichnisse als das Referenzverzeichnis und Active
Directory (h)); Änderung, Deaktivierung oder Löschung von Objekten im Zielsystem, die das System nicht verwaltet,
ausgenommen das ausdrücklich aufgerufene Entfernen von Verweisen (LH-FA-29 h)); die Konfiguration der Rechte im
Zielsystem durch das System selbst.

---

#### LH-FA-62 — Fachdomänenunabhängige Provisionierung

**Beschreibung:** Das Framework stellt eine eigenständig nutzbare, fachdomänenunabhängige Provisionierung bereit, die
deklarativ bestimmte Sollzustände fachlicher Ressourcen über austauschbare Connectoren mit externen Zielsystemen
abgleicht.

- a) Die generische Provisionierung ist ohne IAM-spezifische Module, Typen, Regeln und Lebenszyklen nutzbar.
- b) Fachdomänen können eigene Quellobjekttypen, Zielobjektklassen, Sollzustände, Lebenszyklen und zulässige
  Zieloperationen definieren. Ein IAM-Kontolebenszyklus wird nicht vorausgesetzt. Löschung bedarf einer ausdrücklichen
  autorisierten Vorgabe und einer freigegebenen Zieloperation.
- c) Ein Quellobjekt kann mehrere Zielressourcen in einem oder mehreren Zielen benötigen; eine Zielressource kann
  mehreren Quellobjekten dienen. Ressourcen sind innerhalb ihrer Mandanten- und Zielbindung eindeutig unterscheidbar.
  Verwaltungsbereiche sind auch über Zielbindungen, Mandanten und Fachdomänen hinweg eindeutig abgegrenzt oder
  nachweislich koordiniert. Nicht sicher abgrenzbare oder koordinierbare Bereiche werden nicht zum Schreiben
  freigegeben. Bei unabhängigen Installationen ist die nachweisbare Abgrenzung eine Betreiberpflicht; eine globale
  Erkennung unbekannter Bindungen wird nicht zugesagt. Der Wegfall eines Bedarfs darf verbleibende berechtigte Bedarfe
  nicht beeinträchtigen. Erst der Wegfall des letzten Bedarfs kann eine fachlich autorisierte Entfernung auslösen; er
  allein ist keine Löschfreigabe.
- d) Die fachliche Ableitung und Zusammenführung des Sollzustands liegt in der jeweiligen Fachdomäne. Kundenspezifische
  Ableitungen, Abbildungen und Entscheidungen unterliegen LH-QA-01. Implementierungen von Fachdomänen und Connectoren
  über veröffentlichte Ports sind davon zu unterscheiden; beliebiger ausführbarer Kundencode wird nicht zugelassen.
  Connectoren enthalten keine fachliche Entscheidungslogik.
- e) Je verwalteter Ressource liegt höchstens ein zur Ausführung freigegebener Sollzustand vor. Nicht aufgelöste
  Konflikte sperren betroffene Änderungen und werden gemeldet. Eine Ausnahme ist allein eine eindeutige, deklarativ
  priorisierte und fachlich autorisierte Schutzmaßnahme, deren sichere Ausführung nachgewiesen ist; die Engine
  entscheidet keine fachlichen Konflikte. Vor jedem Schreibaufruf werden Aktualität des Auftrags, gültige fachliche
  Freigabe und technische Ausführungsberechtigung einschließlich Zielbindung und Verwaltungsumfang geprüft. Erkennbar
  überholte oder nicht mehr freigegebene Aufträge beginnen keinen weiteren Schreibaufruf. Bereits abgesendete Aufrufe
  können nachträglich wirksam werden; bei unbekanntem Ausgang bleibt die betroffene Ressource für weitere
  Schreibzugriffe gesperrt, bis eine sichere Fortsetzung nachgewiesen ist. Wird die Zielbindung stillgelegt und ist
  nicht nachgewiesen, wie lange ein solcher Aufruf noch wirken kann, gilt die sichere Fortsetzung auch dann als
  nachgewiesen, wenn zwei berechtigte Personen unabhängig vom Connector feststellen, dass er im Ziel nicht mehr wirken
  kann; die Feststellung wird auditiert. Eine Schutzmaßnahme hebt diese technische Sperre nicht auf. Ein Entzug, der
  keinen Zugang erweitert und dessen Wiederholung nachweislich keine weitere Wirkung hat, wird trotz der Sperre sofort
  ausgeführt; er gibt keine andere Änderung frei. Kann der ungeklärte Aufruf ihn noch zurücknehmen, gilt der Entzug
  nicht als verifiziert und wird, wenn nötig, wiederholt, bis das ausgeschlossen ist. Nicht ausführbare Schutzmaßnahmen
  werden als Sicherheitsproblem gemeldet.
- f) Auftragsverarbeitung, Wiederholungen, Verifikation durch Lesen, Behandlung unbekannter Ausgänge, Quarantäne,
  Eigentumsnachweis, Mandantentrennung und Audit sind fachdomänenunabhängig nutzbar. Eine Schreibbestätigung allein gilt
  nicht als Verifikation. Teilweise ausgeführte Änderungen werden erfasst; Erfolg setzt die vollständige Verifikation
  des freigegebenen Sollzustands voraus. Weicht das Ziel in anderen Teilen ab, über deren Behandlung die Fachdomäne nach
  h) entscheidet, ist eine einzelne Änderung mit der Verifikation ihres Teils ausgeführt; der Sollzustand gilt damit
  nicht als erreicht. Kompensation ist nur bei eigener fachlicher Autorisierung und nachgewiesener technischer
  Sicherheit zulässig. Systemübergreifende Atomarität wird nicht zugesagt. Wiederholungen dürfen nur erfolgen, wenn eine
  doppelte fachliche Wirkung durch nachgewiesene Zielsystemfähigkeiten ausgeschlossen werden kann; andernfalls bleibt
  der Auftrag gesperrt oder quarantänisiert. Ein einmaliges Lesen genügt nicht, wenn ein früherer Aufruf noch verspätet
  wirksam werden kann. Dauerhafte Fehler und ausgeschöpfte Wiederholungen werden kontrolliert behandelt; manuelle
  Entscheidungen sind autorisiert und auditiert und umgehen keine Schutzgrenzen; der bestätigte Entzug nach
  [LH-FA-63](#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j) ist keine Umgehung. Scheitert die
  Transportabsicherung vor dem ersten Schreibaufruf eines Versuchs und ist kein früherer Aufruf des Auftrags ungeklärt,
  ist das außerhalb der IAM-Provisionierung kein dauerhafter Fehler und kein Befund über das Zielobjekt nach LH-FA-63.
  Das Scheitern wird sofort gemeldet. Der Auftrag wartet ohne Höchstzahl der Wiederholungen und läuft, sobald die
  Transportabsicherung gelingt, nach erneuter Prüfung nach e) ohne Entscheidung einer Person weiter. Ebenso ist es dort
  kein dauerhafter Fehler, wenn ein Connector zum Schreiben eine Sperre am Ziel braucht und das Ziel deren rechtzeitiges
  Ende nicht sicherstellt oder die Einstellung dafür nicht zeigt, oder wenn es das Verwerfen eines liegen gebliebenen
  eigenen Entwurfs abweist. Der Auftrag sendet dann nichts und wartet ohne Höchstzahl der Wiederholungen; dauert das an,
  wird es gemeldet. Ist die Ursache behoben, läuft er nach erneuter Prüfung nach e) ohne Entscheidung einer Person
  weiter. Kann ein Zielsystem außerhalb der IAM-Provisionierung eine wirksame Änderung durch einen Neustart verlieren,
  gilt sie erst als verifiziert, wenn belegt ist, dass sie dauerhaft gespeichert ist. Bis dahin ist der Auftrag als
  wirksam, aber nicht dauerhaft erkennbar; dauert das an, wird es gemeldet. Er wartet ohne Höchstzahl der Wiederholungen
  und läuft ohne Entscheidung einer Person weiter; geht die Änderung vorher verloren, wird sie nach erneuter Prüfung
  nach e) erneut ausgeführt.
- g) Fachliche Änderungen und die dauerhafte Erfassung der daraus entstehenden Provisionierungsabsicht werden atomar
  gespeichert. Externe Zieloperationen erfolgen außerhalb dieser Transaktion. Bei verzögerter Ableitung muss die
  dauerhaft gespeicherte Absicht nach Neustart vollständig und ohne doppelte fachliche Wirkung verarbeitet werden. Eine
  zurückgerollte Änderung darf keinen ausführbaren Auftrag erzeugen.
- h) Bestandsaufnahme, Erkennung von Soll-Ist-Abweichungen und kontrollierte Wiederherstellung des Sollzustands sind
  fachdomänenunabhängig nutzbar. Die Fachdomäne entscheidet über die Behandlung von Abweichungen. Unvollständige
  Bestandsaufnahme gilt nicht als Nachweis der Abwesenheit einer Ressource. Fremdbestand bleibt unverändert, solange
  keine zulässige Übernahme erfolgt ist.
- i) Die Fachdomäne verantwortet die fachliche Autorisierung und Freigabe. Die generische Provisionierung erzwingt
  Mandanten- und Zielbindung, freigegebene Verwaltungsgrenzen, Eigentumsnachweis und Ausführungsberechtigung. Der
  Connector erzwingt die zielsystemspezifischen technischen Schutzgrenzen, Transportabsicherung und zulässigen
  Operationen. Unzulässige oder nicht sicher bestimmbare Änderungen werden abgewiesen, außer einem bestätigten Entzug
  nach [LH-FA-63](#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j). Eigentumsnachweis und
  freigegebener Verwaltungsumfang sind getrennt zu prüfen: Eigentum an einer Ressource berechtigt nicht automatisch zur
  Änderung aller Attribute oder Zuordnungen. Lesender Fremdbestand, verwaltete Teilbereiche und vollständig verwaltete
  Ressourcen sind zu unterscheiden. Die unterstützten Operationen und Garantien eines Connectors (einschließlich
  Verifikation, Sichtbarkeit, Bestandsumfang, Eigentumsnachweis und Konkurrenzkontrolle) sind dokumentiert und
  nachgewiesen; nicht unterstützte oder nicht sicher ausführbare Operationen werden vor dem Schreiben abgewiesen. Kann
  ein Connector nicht ausschließen, dass eine Ressource zwischen der Prüfung und dem Schreibaufruf einen Bereich
  außerhalb der Zielbindung betrifft, gibt er das an. Dann werden allein Entzüge ausgeführt, auch als Deaktivieren oder
  Löschen, soweit sie keinen Zugang erweitern, und nur, wenn die Zielbindung diese Art von Ressourcen nennt und so
  freigegeben ist; jede andere Änderung wird abgewiesen. Der Umfang wird in diesem Fall unmittelbar vor jedem
  Schreibaufruf erneut geprüft; betrifft die Ressource einen fremden Bereich, unterbleibt der Aufruf, auch ein Entzug.
  Ein Aufruf kann einen fremden Bereich dennoch treffen, der erst danach hinzukommt. Zeigt das folgende Lesen ihn, wird
  das gemeldet; nach einem Löschen ist es nicht feststellbar. Ein allgemeiner CRUD-Vertrag wird nicht vorausgesetzt.
  Zugangsdaten und geschützte Werte werden gemäß den bestehenden Sicherheits- und Datenschutzanforderungen behandelt;
  sie dürfen nicht unzulässig in Audit, Fehlern oder Diagnose erscheinen.
- j) Die Provisionierung unterstützt kontrollierte Wiederaufnahme nach Neustart und Restore. Ein Restore, den der
  Betreiber bei der Initialisierung nach LH-FA-09 angibt, darf nicht als gewöhnlicher Neustart behandelt werden. Bis zur
  sicheren Feststellung der maßgeblichen Vorgaben und Eigentumsnachweise werden Änderungen gesperrt, die veraltete
  Berechtigungen wiederherstellen, Ressourcen unzulässig entfernen oder andere Sicherheitsgrenzen verletzen könnten. Die
  maßgebliche Grundlage muss nachweislich gültig sein; weder der externe Istzustand noch die wiederhergestellte
  Datenhaltung allein beweisen die Gültigkeit fachlicher Freigaben. Die bestehende Ablage außerhalb der
  wiederherzustellenden Datenhaltung und die Restore-Zusagen nach LH-FA-02, LH-FA-09 und LH-QA-08 sind einzubeziehen.
  Fehlt die gültige Grundlage, bleibt die Sperre bestehen. Fachliche Freigaben verbleiben in der Fachdomäne. Führt eine
  Fachdomäne Einträge zu ihren Einschränkungen in der Ablage nach LH-FA-02, gilt nach dem Anwenden bei der
  Initialisierung als festgestellt, was diese Einträge enthalten. Wertet die Fachdomäne ihre Einträge erst nach der
  Initialisierung aus, gilt ihr Inhalt erst danach als festgestellt. Bis dahin beginnt in ihr keine Änderung, die eine
  Berechtigung oder einen Zugang herstellt oder erweitert, auch ohne Restore-Angabe; Entzüge laufen, außer in einem
  gesperrten Mandanten, in dem alle Aufträge ruhen (LH-FA-37 b)). Das ist keine Sperre im Sinne des letzten Satzes
  dieses Punkts. Gesperrt sind allein Änderungen, die eine Berechtigung oder einen Zugang herstellen oder erweitern, für
  jede Vorgabe ohne solchen Eintrag und in einer Fachdomäne ohne solche Einträge für alle; ein Entzug, ein Deaktivieren
  und ein Löschen einer Ressource, deren Eigentum nachgewiesen ist, laufen sofort. Legt eine Fachdomäne fest, dass ein
  Löschen, Deaktivieren oder Entfernen bei ihr einen Zugang herstellt oder erweitert, ist es wie jede solche Änderung
  gesperrt; was sich dabei entziehen lässt, ohne einen Zugang zu erweitern, wird sofort entzogen. Ohne diese Festlegung
  und für die IAM-Provisionierung bleibt es beim sofortigen Lauf. Das Entfernen einer Ressource ohne Eigentumsnachweis
  ist kein Entzug und wird abgewiesen, nicht zurückgehalten. Aufgelöst wird die Sperre durch eine berechtigte,
  auditierte Freigabe im laufenden Betrieb; wer mit welcher Berechtigung freigibt, legt die Fachdomäne fest. Ohne
  Restore-Angabe gilt der Restore als Neustart, und die Sperre greift nicht.
- k) Die generische Provisionierung wird als optional einbindbare, versionierte Bibliothek mit dokumentierten
  öffentlichen Ports ausgeliefert. Der BLF-Kern bleibt ohne Provisionierung und ohne Netzwerk nutzbar.
- l) Die bestehenden fachlichen Anforderungen und Sicherheitsgrenzen der IAM-Provisionierung bleiben unverändert gültig.
  Die generische Erweiterbarkeit begründet keine zusätzlichen zulässigen Operationen für ausgelieferte IAM-Connectoren.
  Die Restore-Regel nach j) gilt auch für die IAM-Provisionierung. Welche Aufträge dort gesperrt sind und wer die Sperre
  wie auflöst, regelt LH-FA-55 mit ihrer Wiederanlaufsperre und deren Freigabe, auch für Aufträge zu einer Identität der
  Person des Freigebenden. Eine Zuordnung eines Principals nach LH-FA-24 d), die allein die wiederhergestellte
  Datenhaltung führt, ist keine gültige Grundlage für einen gesperrten Auftrag.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine unabhängige Kotlin/JVM-Anwendung ohne IAM-Abhängigkeiten definiert einen eigenen
  Ressourcentyp, deklarative Ableitung und einen Connector. Wenn: Eine autorisierte Änderung verarbeitet wird. Dann:
  Wird der Sollzustand umgesetzt, durch Lesen verifiziert und auditiert.
- **Boundary (Lebenszyklus):** Gegeben: Ein Ziel kennt nur Vorhandensein und Abwesenheit. Wenn: Eine autorisierte Anlage
  bzw. ausdrücklich freigegebene Entfernung verlangt wird. Dann: Wird der jeweilige Zustand ohne IAM-Kontolebenszyklus
  verifiziert.
- **Boundary (mehrere Ressourcen):** Gegeben: Ein Quellobjekt benötigt zwei Ressourcen im selben Ziel. Wenn: Eine
  geändert wird. Dann: Bleibt die andere unverändert.
- **Boundary (gemeinsame Ressource):** Gegeben: Zwei gültige Bedarfe verlangen dieselbe Ressource. Wenn: Einer entfällt.
  Dann: Bleibt der andere wirksam. Entfällt der letzte, erfolgt eine Entfernung nur bei ausdrücklicher zulässiger
  Vorgabe.
- **Boundary (Konkurrenz):** Gegeben: Zwei Worker und aufeinanderfolgende Sollversionen derselben Ressource. Wenn:
  Aufträge überlappen. Dann: Wird nach Erkennen der neueren Vorgabe kein weiterer alter Schreibaufruf begonnen; ein
  ungewisser Aufruf sperrt weitere Schreibzugriffe außer Entzügen nach e) bis zum Nachweis sicherer Fortsetzung. Danach
  wird der aktuelle Sollzustand verifiziert.
- **Boundary (unbekannter Ausgang):** Gegeben: Ein Schreibaufruf wurde im Ziel ausgeführt, seine Antwort ging verloren.
  Wenn: Der Auftrag wiederaufgenommen wird. Dann: Erfolgt vor erneutem Schreiben ein Abgleich; Wiederholung erfolgt nur
  bei nachgewiesener Sicherheit, sonst bleibt der Auftrag gesperrt.
- **Boundary (Drift):** Gegeben: Eine verwaltete Ressource weicht vom bestätigten Soll ab. Wenn: Der Abgleich erfolgt.
  Dann: Wird die Abweichung erkannt und gemäß autorisierter fachlicher Entscheidung behandelt.
- **Boundary (Restore):** Gegeben: Ein Restore stellt einen Sollzustand vor einem bereits vollzogenen Entzug wieder her.
  Wenn: Die Verarbeitung startet. Dann: Wird der entzogene Zugriff nicht allein aufgrund des alten Sollzustands wieder
  eingerichtet; die Sperre und ihre autorisierte Auflösung sind nachvollziehbar.
- **Boundary (Restore ohne Einträge in der Ablage):** Gegeben: Eine Fachdomäne ohne IAM, die keine Einschränkungen in
  der Ablage führt, und ein im Verlustfenster vollzogener Entzug. Wenn: Nach dem Restore die Verarbeitung startet. Dann:
  Bleibt die Änderung, die den Zugriff wieder einrichten würde, bis zur autorisierten Auflösung der Sperre gesperrt.
- **Boundary (Zuordnung nach Restore):** Gegeben: Eine Zuordnung eines Principals, die im Verlustfenster gelöst wurde
  und die die wiederhergestellte Datenhaltung führt, und ein offener Auftrag des Sicherungsstands, der eine andere
  Zuordnung im Ziel entzieht. Wenn: Nach dem Restore mit Restore-Angabe ein Auftrag aus der ersten Zuordnung ein Recht
  im Ziel herstellen würde und danach der Security Officer freigibt. Dann: Läuft der Entzug sofort; der erste Auftrag
  bleibt bis zur Freigabe gesperrt und läuft danach mit dem dann geltenden Sollzustand.
- **Boundary (Entzug ohne Einträge in der Ablage):** Gegeben: Eine Fachdomäne ohne IAM, die keine Einschränkungen in der
  Ablage führt, und ein offener Auftrag des Sicherungsstands, der einen Zugriff auf eine Ressource mit nachgewiesenem
  Eigentum entzieht. Wenn: Nach dem Restore mit Restore-Angabe die Verarbeitung startet. Dann: Läuft der Entzug sofort,
  und ein Auftrag, der eine Ressource ohne Eigentumsnachweis entfernen würde, wird abgewiesen.
- **Boundary (Löschen, das einen Zugang öffnet):** Gegeben: Eine Fachdomäne ohne IAM, die für eine Art ihrer Ressourcen
  festgelegt hat, dass deren Löschen einen Zugang erweitert, und je ein offener, zulässiger Löschauftrag des
  Sicherungsstands für eine Ressource dieser Art, die selbst einen Zugriff gewährt, und für eine Ressource einer anderen
  Art, beide mit nachgewiesenem Eigentum. Wenn: Nach dem Restore mit Restore-Angabe die Verarbeitung startet. Dann: Ist
  der gewährte Zugriff der ersten sofort entzogen, sie selbst besteht aber bis zur autorisierten Auflösung der Sperre
  fort; die zweite wird sofort gelöscht.
- **Boundary (Restore ohne Angabe):** Gegeben: Ein Restore, den der Betreiber bei der Initialisierung nicht angibt.
  Wenn: Die Verarbeitung startet. Dann: Gilt er als Neustart, und kein Auftrag wird nach j) gesperrt.
- **Boundary (Einträge noch nicht ausgewertet):** Gegeben: In einem aktiven Mandanten eine Fachdomäne ohne IAM mit einem
  Eintrag zu einer beendeten Freigabe in der Ablage und ein Restore auf den Stand davor, den der Betreiber nicht angibt.
  Wenn: Die Verarbeitung startet, bevor die Fachdomäne ihre Einträge ausgewertet hat. Dann: Wird der Zugang nicht wieder
  eingerichtet, und ein Entzug läuft.
- **Negative (Transaktion):** Gegeben: Eine fachliche Änderung wird zurückgerollt. Wenn: Worker laufen. Dann: Wird kein
  daraus abgeleiteter Zielschreibzugriff ausgeführt. Bei Commit und anschließendem Prozessabbruch bleibt die Absicht
  wiederaufnehmbar.
- **Negative (Konflikt):** Gegeben: Widersprüchliche Vorgaben ohne fachliche Auflösung oder eindeutig autorisierte
  Schutzmaßnahme. Wenn: Die betroffene Ressource verarbeitet wird. Dann: Erfolgt kein Schreibzugriff auf sie; der
  Konflikt wird erfasst.
- **Negative (Verwaltungsgrenze):** Gegeben: Fremdbestand, fehlender Eigentumsnachweis oder nicht freigegebene
  Operation. Wenn: Ein Auftrag eine unzulässige Änderung verlangt. Dann: Erfolgt kein Zielschreibzugriff außer einem
  bestätigten Entzug nach [LH-FA-63](#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j); die Abweisung wird
  erfasst.
- **Negative (Mandantengrenze):** Gegeben: Ein Auftrag verweist auf eine fremde Mandantenbindung. Wenn: Er verarbeitet
  wird. Dann: Erfolgt kein Zugriff auf deren Ziel oder Zugangsdaten; die Abweisung wird auditiert.
- **Negative (Bestandsaufnahme):** Gegeben: Eine Bestandsseite kann nicht gelesen werden. Wenn: Der Abgleich erfolgt.
  Dann: Wird die fehlende Seite nicht als Abwesenheit interpretiert; keine darauf gestützte Entfernung erfolgt.
- **Negative (Kundenlogik):** Gegeben: Eine kundenspezifische Abbildung verlangt nicht zulässigen ausführbaren Code.
  Wenn: Sie validiert wird. Dann: Wird sie abgewiesen.
- **Boundary (verspätete Wirkung):** Gegeben: Ein Schreibaufruf endet mit Timeout und kann noch wirksam werden. Wenn:
  Ein neuer Sollzustand vorliegt und ein erstes Lesen keine Änderung zeigt. Dann: Bleibt weiteres Schreiben außer
  Entzügen nach e) gesperrt, bis sichere Fortsetzung nachgewiesen ist; ohne Nachweis erfolgt sonst kein weiterer
  Schreibaufruf.
- **Boundary (Feststellung bei Stilllegung):** Gegeben: Eine stillgelegte Zielbindung mit einem Aufruf ohne bekannten
  Ausgang, für den nicht nachgewiesen ist, wie lange er noch wirken kann. Wenn: Eine berechtigte Person feststellt, dass
  er nicht mehr wirken kann, und danach eine zweite. Dann: Bleibt der Bereich nach der ersten Feststellung für andere
  Zielbindungen gesperrt und wird mit der zweiten frei; beide sind auditiert.
- **Boundary (Entzug nach unbekanntem Ausgang):** Gegeben: Ein Aufruf, der ein Recht herstellt, endete ohne Antwort und
  kann noch wirksam werden, und die Wiederholung eines Entzugs hat im Ziel nachweislich keine weitere Wirkung. Wenn: Das
  Recht danach entzogen wird und der erste Aufruf erst nach dem Entzug wirkt. Dann: Ist der Entzug sofort ausgeführt,
  gilt aber nicht als verifiziert; das zurückgekehrte Recht wird erneut entzogen, und verifiziert ist der Entzug erst,
  wenn der erste Aufruf nicht mehr wirken kann.
- **Boundary (Teilausführung):** Gegeben: Eine von mehreren Zieloperationen gelingt, eine weitere scheitert dauerhaft.
  Wenn: Der Auftrag ausgewertet wird. Dann: Wird die Teilwirkung erfasst, kein vollständiger Erfolg gemeldet und keine
  nicht autorisierte Kompensation ausgeführt.
- **Boundary (Schutzmaßnahme):** Gegeben: Ein Sollkonflikt und ein eindeutig autorisierter, sicher ausführbarer
  Sicherheitsentzug. Wenn: Die Ressource verarbeitet wird. Dann: Kann der Entzug gemäß fachlicher Priorisierung
  ausgeführt werden, ohne andere Konfliktänderungen freizugeben. Bei technisch ungewissem Ausgang bleibt die
  Schreibsperre bestehen; ein Entzug, der nicht nach e) ausgeführt werden kann, wird gemeldet.
- **Negative (überlappende Bindungen):** Gegeben: Zwei Bindungen beanspruchen dieselbe externe Ressource ohne
  nachgewiesene Koordination. Wenn: Die Schreibfreigabe geprüft wird. Dann: Wird die unkoordinierte Verwaltung
  abgewiesen, auch bei unterschiedlichen Mandanten oder Fachdomänen.
- **Negative (entzogene Freigabe):** Gegeben: Eine fachliche Freigabe oder technische Ausführungsberechtigung entfällt
  zwischen zwei Schreibaufrufen. Wenn: Der nächste Aufruf ansteht. Dann: Wird er nicht begonnen und die Abweisung
  erfasst.
- **Negative (Capability):** Gegeben: Eine Operation verlangt eine nicht nachgewiesene Zielfähigkeit. Wenn: Die Freigabe
  oder Ausführung geprüft wird. Dann: Erfolgt kein Schreibaufruf, außer einem Entzug nach i).
- **Boundary (Umfang ändert sich vor dem Schreiben):** Gegeben: Ein Connector, der eine Änderung des Umfangs zwischen
  Prüfung und Schreibaufruf nicht ausschließen kann. Wenn: Eine Zielbindung vorgelegt wird. Dann: Nennt sie die
  betroffenen Arten von Ressourcen, und ohne Freigabe erfolgt kein Schreibaufruf. Nach der Freigabe wird ein Entzug
  ausgeführt, eine Anlage wird abgewiesen. Kommt ein fremder Bereich nach dem ersten Abgleich und vor der erneuten
  Prüfung hinzu, erfolgt kein Schreibaufruf, und die Abweisung wird gemeldet.
- **Negative (Teilverwaltung):** Gegeben: Eine verwaltete Ressource enthält fremdverwaltete Attribute und Zuordnungen.
  Wenn: Ein Auftrag deren Änderung verlangt. Dann: Bleiben diese unverändert und die unzulässige Änderung wird
  abgewiesen.
- **Boundary (Transportabsicherung):** Gegeben: Das Zertifikat eines Zielsystems ist abgelaufen, und an je einer
  eigenen Ressource sind ein Entzug, eine Erweiterung und eine Schutzmaßnahme fällig. Wenn: Das Zertifikat erst nach
  mehr Versuchen erneuert wird, als die Höchstzahl der Wiederholungen zulässt. Dann: Hat die Gegenstelle bis dahin
  keine Zugangsdaten erhalten, jeder Auftrag ist mit dem ersten Scheitern gemeldet, die Schutzmaßnahme als
  Sicherheitsproblem, und alle drei sind danach ohne Entscheidung einer Person ausgeführt und verifiziert. Ein
  inzwischen überholter Auftrag schreibt nichts.
- **Boundary (Sperre am Ziel):** Gegeben: Ein Connector braucht zum Schreiben eine Sperre am Ziel, und an je einer
  eigenen Ressource sind ein Entzug, eine Erweiterung und eine Schutzmaßnahme fällig. In je einem eigenen Lauf stellt
  das Ziel das rechtzeitige Ende der Sperre nicht sicher, zeigt die Einstellung dafür nicht oder weist das Verwerfen
  eines liegen gebliebenen eigenen Entwurfs ab. Wenn: Die Ursache erst nach mehr Versuchen behoben wird, als die
  Höchstzahl der Wiederholungen zulässt. Dann: Ist das Ziel bis dahin unverändert, das andauernde Warten jedes Auftrags
  gemeldet, die Schutzmaßnahme als Sicherheitsproblem, und alle drei sind danach ohne Entscheidung einer Person
  ausgeführt und verifiziert. Aus dem liegen gebliebenen Entwurf ist nichts wirksam. Ein inzwischen überholter Auftrag
  schreibt nichts.
- **Boundary (dauerhafte Speicherung):** Gegeben: Ein Zielsystem, das wirksame Änderungen nicht von selbst dauerhaft
  speichert, und an je einer eigenen Ressource ein fälliger Entzug und eine fällige Erweiterung. Wenn: Beide ausgeführt
  sind, das Zielsystem neu startet und die Änderungen erst danach dauerhaft gespeichert werden. Dann: Wirkt der Entzug
  sofort, keiner der Aufträge gilt vor dem dauerhaften Speichern als verifiziert, das andauernde Warten ist gemeldet,
  der nach dem Neustart zurückgekehrte Zugang ist ohne Entscheidung einer Person erneut entzogen, und nach dem Speichern
  sind beide verifiziert.
- **Negative (Fehler und Quarantäne):** Gegeben: Ein dauerhafter Fehler beziehungsweise ausgeschöpfte Wiederholungen.
  Wenn: Die Verarbeitung endet. Dann: Wird der Fehler nachvollziehbar erfasst beziehungsweise der Auftrag
  quarantänisiert; kein weiterer automatischer Schreibversuch erfolgt ohne zulässige Wiederaufnahme.
- **Negative (Redaction):** Gegeben: Eine Zielantwort enthält Zugangsdaten und geschützte Werte. Wenn: Fehler, Audit und
  Diagnose erzeugt werden. Dann: Enthalten sie keine unzulässig offengelegten Werte.
- **Boundary (manuelle Entscheidung):** Gegeben: Ein quarantänisierter Auftrag. Wenn: Eine unberechtigte und
  anschließend eine berechtigte Person die Wiederaufnahme beantragt. Dann: Wird die erste Entscheidung abgewiesen und
  die zweite nur bei weiterhin erfüllten Schutzgrenzen ausgeführt; beide Entscheidungen werden auditiert.
- **Negative (Restore-Grundlage):** Gegeben: Nach Restore sind externe Sicherungsnachweise nicht verfügbar und der
  Istzustand ist lesbar. Wenn: Eine alte Freigabe erneut wirksam werden könnte. Dann: Bleibt die Änderung gesperrt; das
  Lesen allein hebt die Sperre nicht auf.

**Out-of-Scope:** Eine bestimmte weitere Fachdomäne und ihre Connectoren, allgemeine Infrastrukturverwaltung,
zusätzliche Operationen bestehender IAM-Connectoren, Änderungen an IAM-Lebenszyklen, ein verpflichtender Server und die
Auslagerung des Frameworks in ein eigenes Repository.

---

#### LH-FA-63 — Situationsklassifikation des Vorab-Abgleichs

**Beschreibung:** Das Framework klassifiziert das Ergebnis des Vorab-Abgleichs je verwalteter Ressource und dem
betrachteten Zielobjekt in benannte, vollständige Situationen und erzwingt die zugehörigen Schutzaktionen. Die
Klassifikation ist technisches Verhalten der fachdomänenunabhängigen Provisionierung des BLF nach
[LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung). Die fachliche Behandlung wird deklarativ festgelegt.
Der BLF-Kern bleibt ohne Provisionierung nutzbar.

- a) Jedes im Vorab-Abgleich betrachtete Objekt erhält genau eine der folgenden Situationen: **bestätigt** (eindeutig
  zugeordnet und verwaltet, mit lebendem fachlichem Bedarf), **ziel-fehlend** (die verwaltete Ressource fehlt im Ziel),
  **mehrdeutig** (Zuordnung nicht eindeutig oder nicht lesbar), **fremd** (gleicher Name oder gleiche
  Abgleichsmerkmale ohne Eigentumsnachweis), **außerhalb-der-Verwaltung** (Objekt erfüllt die Verwaltungskriterien
  nicht mehr) und **verwaist** (verwaltete Ressource ohne lebenden fachlichen Bedarf). Die Situationen sind
  dokumentiert, vollständig und schließen einander aus. Die aktuelle Zuordnung folgt dieser Reihenfolge:
  - (1) Nicht lesbare, widersprüchliche oder für die Klassifikation nicht sicher bestimmbare Zielbestands-,
    Verwaltungs- oder Eigentumsfakten ergeben mehrdeutig.
  - (2) Bei eindeutiger Überschreitung der Verwaltungskriterien gilt außerhalb-der-Verwaltung.
  - (3) Im Verwaltungsbereich ergibt nachgewiesene Zielabwesenheit ziel-fehlend, auch beim Entfall des letzten
    Bedarfs. Ist Abwesenheit Sollzustand, gilt f).
  - (4) Ein vorhandener Treffer im Verwaltungsbereich ohne tragfähigen Eigentumsnachweis ist fremd, soweit die
    Zuordnung anhand der tatsächlich bekannten Fakten nach c) eindeutig bestimmbar ist.
  - (5) Bei einer vorhandenen eindeutig verwalteten Ressource entscheidet der fachliche Bedarf nach e), mit
    verwaist vor bestätigt. Eine wegen unzureichender Fakten nicht eindeutig bestimmbare Zuordnung ist mehrdeutig.
- b) Die Klassifikation unterscheidet die Zielbestandsfakten (Treffer, Abwesenheit und Nicht-Lesbarkeit), die der
  generische Connector meldet, und die Information über lebende fachliche Bedarfe, die die Fachdomäne aus ihrem
  deklarierten Sollzustand liefert. Der Connector trifft keine Aussage über den fachlichen Bedarf. Die Klassifikation
  selbst wertet die bereits vorliegenden Fakten und Bedarfsinformationen aus, ohne zusätzliche Connector-Aufrufe
  oder Netzwerkzugriffe zu benötigen. Eine Treffermenge wird nicht vorausgesetzt. Die Zuordnung beruht auf den
  Eigentumsmerkmalen und der stabilen Kennung. Vorhandene Port- und Connector-Verträge, öffentliche Signaturen und
  die Signatur-Baseline bleiben unverändert, außer für den bestätigten Entzug nach j). Die nach f) geschuldeten erneuten
  Lesungen zur sicheren Wiederaufnahme bleiben Teil des Abgleichs.
- c) Ein eindeutig zugeordneter Treffer mit eigenen Eigentumsmerkmalen und passender stabiler Kennung ist bestätigt,
  soweit die Zuordnungsreihenfolge nach a) und die Bedarfsregel nach e) es ergeben. Bei einem eindeutig
  identifizierten Treffer mit fehlenden eigenen Zielmerkmalen trägt der nachgewiesene lokale Eigentumsbeleg des
  Framework-Bestands (Ressourcenreferenz und stabile Kennung in derselben Mandanten-, Ziel- und Verwaltungsbindung).
  Bei einem Connector mit Eigentumsmerkmalen muss aus seinen tatsächlich verfügbaren und nachgewiesenen
  Bestandsfakten feststehen, dass keine widersprechenden fremden Merkmale vorliegen. Eine Angabe, die das Fehlen
  eigener Merkmale und das Vorliegen fremder Merkmale offenlässt, genügt bei lokalem Beleg für diese Entscheidung
  nicht. Die Einstufung folgt derselben Bedarfsregel. Fehlende Zielmerkmale werden im selben Auftrag dokumentiert
  nachgezogen, soweit ihr Fehlen nachgewiesen ist, der Connector sie unterstützt und die jeweiligen Felder im
  freigegebenen Verwaltungsumfang liegen. Unterstützt der Connector keine Eigentumsmerkmale, ist kein Zielmarker
  erforderlich. Der tragfähige lokale Eigentumsbeleg und die eindeutig festgestellte Identität tragen die
  Einstufung in diesem Fall allein, der Nachzug entfällt. Ohne eigene Zielmerkmale und ohne tragfähigen lokalen
  Eigentumsbeleg gilt ein eindeutig bestimmter Fremdtreffer als fremd nach a). Beobachtete widersprüchliche
  Eigentums- oder Identitätsangaben, darunter mehrere Objekte mit denselben Abgleichsmerkmalen und fremde Merkmale
  trotz lokalem Eigentumsbeleg, ergeben mehrdeutig. Nicht-Lesbarkeit oder unzureichende tatsächlich nachgewiesene
  Fakten ergeben ebenfalls mehrdeutig. Bei mehrdeutigen oder nicht klassifizierbaren Objekten wird der Auftrag
  gesperrt und gemeldet, es findet kein Schreiben statt außer einem bestätigten Entzug nach j). Einen beliebigen Treffer
  auszuwählen ist unzulässig. Der Eigentumsnachweis und der freigegebene Verwaltungsumfang bleiben getrennte Prüfungen
  nach [LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) i). Die Klassifikation setzt keine zusätzlichen
  Connector-Fähigkeiten oder Port-Fakten voraus. Die für die jeweilige Entscheidung notwendigen Tatsachen müssen
  im Rahmen des bestehenden Connector-Vertrags tatsächlich nachweisbar sein. Zielbezogene Nachweispflichten der
  IAM-Provisionierung nach [LH-FA-05](#lh-fa-05--provisionierung) k) und den geltenden Zielanforderungen bleiben gültig.
- d) Fremde Objekte werden gemeldet und bleiben unverändert. Eine Erstübernahme ist die allein zulässige
  Schreiboperation auf einem fremden Objekt. Sie ist ausdrücklich fachlich autorisiert und freigegeben, das Ziel
  liegt im freigegebenen Verwaltungsbereich, das Zielobjekt trägt keine widersprechenden fremden Eigentumsmerkmale,
  und seine Identität ist über die Abgleichsmerkmale nachgewiesen. Vor der individuellen fachlichen Freigabe einer
  generischen Erstübernahme werden die Feldänderungen und Zuordnungen ausgewiesen, die das Objekt durch diese
  Übernahme erhalten würde. Für die individuelle IAM-Zuordnung gilt die Vorschau und Bestätigung nach
  [LH-FA-46](#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) c). Für die bereits nach
  [LH-FA-05](#lh-fa-05--provisionierung) j) und l) ausdrücklich eingeschaltete und durch eine zweite Person
  freigegebene automatische IAM-Erstübernahme gilt diese vorab freigegebene Zielkonfiguration. Ein zulässiger
  künftiger konkreter Fall wird nach der bestehenden Prüfung gemäß [LH-FA-05](#lh-fa-05--provisionierung) und
  [LH-FA-25](#lh-fa-25--keycloak-als-provisionierungsziel) ausgeführt, ohne eine weitere individuelle Vorschau
  oder Freigabe zu verlangen. Die dort geltenden Ausschlüsse und Zielgrenzen bleiben verbindlich.
  In derselben fachlich freigegebenen Übernahmeoperation werden die unterstützten und im Verwaltungsumfang
  freigegebenen eigenen Eigentumsmerkmale gesetzt und die notwendigen zulässigen Feldänderungen des freigegebenen
  Sollzustands durchgeführt. Maßgeblich sind [LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) i),
  der nach c) tatsächlich belegbare Eigentumsnachweis und die jeweiligen Zielverträge. Ein Ziel ohne unterstützten
  Marker setzt keinen Marker voraus, soweit der geltende Eigentumsvertrag den lokalen Nachweis zulässt. Danach
  wird das Ergebnis durch Lesen verifiziert und das Objekt neu klassifiziert. Ein außerhalb der Verwaltung
  liegendes Objekt wird gemeldet und weder geschrieben noch übernommen. Die geltenden fachlichen Freigaben,
  Rechtegrenzen und Eigentumsnachweise der IAM-Provisionierung und der IAM-Bestandsaufnahme nach
  [LH-FA-05](#lh-fa-05--provisionierung), [LH-FA-25](#lh-fa-25--keycloak-als-provisionierungsziel) und
  [LH-FA-46](#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) bleiben verbindlich.
- e) Verwaist wird anhand des fachlichen Bedarfs bestimmt. Entfällt bei einer geteilten Ressource nur einer von
  mehreren lebenden Bedarfen, bleibt die Ressource erhalten und ist nicht verwaist. Ihr Sollzustand wird aus den
  verbleibenden Bedarfen neu abgeleitet und abgeglichen. Die davon abgeleiteten Inhalte, etwa Mitgliedermengen,
  dürfen sich entsprechend ändern, ohne die verbleibenden berechtigten Bedarfe zu beeinträchtigen
  ([LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) c)). Entfällt der letzte lebende fachliche Bedarf
  einer vorhandenen eindeutig verwalteten Ressource nach vollständiger Bedarfsermittlung, gilt sie im nächsten
  Abgleich als verwaist und diese Einstufung hat Vorrang vor bestätigt. Bei nachgewiesener Zielabwesenheit gilt
  die Einstufung ziel-fehlend nach a) (3). Eine unvollständige Bestandsaufnahme begründet keine Verwaist-Einstufung
  und keine Aussage über Abwesenheit. Bei unvollständiger Bedarfsermittlung bleibt die Ressource für Entfernungen
  gesperrt und aus der Bedarfsermittlung folgt keine Verwaist-Einstufung. Die bisherige Einstufung bleibt nur
  bestehen, soweit die aktuellen tatsächlich bestimmbaren Fakten und die belegbare Bedarfslage sie weiterhin
  tragen. Nach a) (5) gilt für eine vorhandene eindeutig verwaltete Ressource bei nachweislich mindestens einem
  lebenden Bedarf bestätigt, auch wenn weitere Bedarfe unvollständig ermittelt sind. Lässt sich bei unvollständiger
  Bedarfsermittlung kein lebender Bedarf nachweisen, gilt bei diesem Bestand mehrdeutig. Das gilt auch beim ersten
  Abgleich ohne bisherige Einstufung und für eine bisher als verwaist eingestufte Ressource, deren weiter fehlender
  Bedarf nicht nachgewiesen ist. Das Ergebnis nach a) (1)–(4) folgt den jeweils aktuellen Bestands- und Schutzfakten
  unabhängig von der Vollständigkeit des Bedarfs. Eine frühere Einstufung ersetzt keinen Nachweis einer aktuellen
  sicheren Änderung. Die Schutzregeln nach a), c), d) und h) und die Schreibprüfungen und Freigaben nach
  [LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i) gelten bei jedem Abgleich. Verwaiste
  Ressourcen werden erkannt und gemeldet. Ihre Behandlung, auch
  Entzug oder Neubewertung, ist fachlich autorisiert und auditiert. Eine Entfernung bedarf einer ausdrücklichen
  fachlich autorisierten Vorgabe und Löschfreigabe. Der letzte entfallene Bedarf allein löst keine Entfernung aus.
  Stillschweigende Löschung und Übernahme sind unzulässig. Für die IAM-Bestandsaufnahme gelten die eigenen
  Einstufungen und Zusagen nach [LH-FA-46](#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).
- f) Ist Abwesenheit der freigegebene Sollzustand, ist ein ziel-fehlendes Objekt bereits im Soll und löst keinen
  Schreibzugriff aus. Nach einem Schreibversuch mit unbekanntem Ausgang wird der Zielzustand über die
  tatsächlich nachweisbaren Eigentumsmerkmale und die Auftragsreferenz abgeglichen. Nur ein die Identität und
  Wirkung des konkreten Auftrags im bestehenden Connector-Vertrag tatsächlich tragender Beleg weist die frühere
  Wirkung nach. Ist dieser Nachweis gegeben, wird der Zielzustand verifiziert, statt die Operation zu wiederholen.
  Ein allgemeiner Eigentumsnachweis oder eine bloße Angabe eigener Eigentumsmerkmale beweist für sich allein
  keine Wirkung eines bestimmten Auftrags. Fehlt eine nachweisbare Zuordnung der Wirkung, bleibt der Ausgang
  unbekannt und die sichere Fortsetzung folgt den unten festgelegten Wegen und Schutzgrenzen. Die vollständige
  Verifikation des freigegebenen Sollzustands bleibt nach
  [LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) f) erforderlich. Sichere Wiederholung setzt einen
  der folgenden drei nachgewiesenen Wege voraus:
  - (1) Das Ziel sichert für denselben Idempotenzschlüssel verbindliche at-most-once-Semantik zu, einschließlich
    verspäteter Wirksamkeit des Erstaufrufs. Das Ergebnis ist über den Schlüssel oder den Zielzustand feststellbar.
  - (2) Die Wiederholung erfolgt als bedingtes Schreiben gegen eine gelesene Version. Ein verspätet wirksam
    werdender Erstaufruf lässt die Bedingung scheitern, und das Bedingungsergebnis ist verifiziert feststellbar.
  - (3) Bei nachgewiesenem `CONVERGENT_SET` liest der Worker nach Ablauf von `lateEffectBound` seit Ende des
    Schreibaufrufs erneut. Weicht der gelesene Zustand vom freigegebenen Soll ab, darf der Worker unter den
    geltenden Schreibprüfungen ohne manuelle Freigabe fortsetzen. Entspricht der gelesene Zustand dem Soll, wird
    verifiziert und nicht erneut geschrieben.

  Den Ablauf von `lateEffectBound` setzen nicht voraus: ein Entzug nach LH-FA-62 e) und bei nachgewiesenem
  `CONVERGENT_SET` die Wiederholung desselben Inhalts, soweit er noch fehlt, durch denselben Auftrag nach erneutem
  Lesen, solange kein Aufruf eines anderen Auftrags ungeklärt ist. Beide geben keine andere Änderung frei. Eine fehlende
  Schlüsselgarantie sperrt die Wiederholung, die sich allein auf Schlüsselgleichheit stützt. Ist sichere Wiederholung
  auf keinem der drei Wege nachgewiesen, bleibt der Auftrag gesperrt oder quarantänisiert. Die Fortsetzung erfolgt dann
  allein durch autorisierte, auditierte Freigabe unter den weiterhin geltenden Schutzgrenzen. Zeitablauf allein erlaubt
  keine Wiederholung. Die erneute fachliche und technische Prüfung, die Sperre bei unbekanntem Ausgang und der
  Verifikations- und Fehlervertrag nach [LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) und i)
  gelten vollständig.
- g) Die gemeinsame fachdomänenunabhängige Provisionierungsbibliothek stellt die Situationsklassifikation und
  verpflichtenden Mindestaktionen für ihre eingebundenen Fachdomänen bereit. Die Fachdomäne entscheidet die
  fachliche Behandlung je Situation deklarativ. Abweichende fachliche Behandlungen bedürfen einer eigenen
  ausdrücklichen fachlichen Anforderung der jeweiligen Fachdomäne und halten die nicht abdingbaren Schutzaktionen
  nach c), d) und h) ein. Die Engine entscheidet keine fachlichen Konflikte.
- h) Für jede Situation ist die Mindestaktion dokumentiert und durch Bibliothekstests der fachdomänenunabhängigen
  Provisionierung gesichert: bestätigt (Abgleich, Ausführung nach Freigabe und Verifikation), ziel-fehlend (Anlage
  nach Freigabe, sofern Anwesenheit verlangt wird), mehrdeutig (Sperre und Meldung, kein Schreiben außer einem
  bestätigten Entzug nach j)), fremd (Meldung, kein Schreiben außer der ausdrücklich freigegebenen Erstübernahme nach
  d)), außerhalb-der-Verwaltung (Meldung, kein Schreiben), verwaist (Meldung, fachlich autorisierte und auditierte
  Behandlung nach e)). Die Tests prüfen je Situation auch die negativen Ausgänge und die vollständige eindeutige
  Zuordnung. Die Situationsnamen und Mindestaktionen werden dokumentiert. Die Adapter-Lastenhefte, die diese Bibliothek
  nutzen, beziehen sich auf das gemeinsame Vokabular.
- i) Korrelationen beruhen ausschließlich auf deklarativen Abgleichsmerkmalen und Eigentumsmerkmalen. Ausführbarer
  Kundencode, insbesondere eine ausführbare Korrelations- oder Hook-Schnittstelle, ist in der Klassifikation
  unzulässig ([LH-QA-01](#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)).
- j) Trägt allein ein bei der Anlage geschriebener Wert die stabile Kennung und fehlt er an dem einzigen Treffer zu
  einer Ressource mit lokalem Eigentumsbeleg oder weicht er ab, bleibt das Objekt mehrdeutig. Eine berechtigte Person
  kann dann einen fachlich freigegebenen Entzug für genau den gelesenen Stand bestätigen, nachdem sie ihn und den
  letzten bekannten Stand gesehen hat; von geheimen Feldern sieht sie nie einen Wert, sondern allein, ob sie abweichen
  und ob der Entzug sie ändert, und nur an die Abweichung ist die Bestätigung insoweit gebunden. Ausgeführt wird er
  allein, soweit er keinen Zugang herstellt oder erweitert, und nur, wenn nachgewiesen ist, dass der bestätigte Stand
  bis zur Wirkung des Schreibaufrufs unverändert gilt. Ein Löschen verlangt außerdem die Löschfreigabe durch eine andere
  Person. Abgewiesen wird die Bestätigung, wenn dem Framework bekannt ist, dass das bisherige Objekt unter anderem Namen
  besteht oder inzwischen fehlte, wenn der Bereich mit einer anderen Zielbindung koordiniert genutzt wird oder wenn sich
  der gelesene Stand nicht vergleichen lässt. Trägt das Objekt ein fremdes Eigentumsmerkmal oder ist nach einem Restore
  die Sperre nach [LH-FA-62](#lh-fa-62--fachdomänenunabhängige-provisionierung) j) nicht aufgelöst, erfolgt kein
  Schreibzugriff. Die Bestätigung wird auditiert, ist kein Eigentumsnachweis und gibt keine andere Änderung frei. Für
  die IAM-Provisionierung gilt dieser Buchstabe nicht.

**Akzeptanzkriterien:**

- **Happy Path (bestätigt):** Gegeben: Eine eindeutig zugeordnete, verwaltete Ressource mit nachgewiesenen eigenen
  Eigentumsmerkmalen, passender stabiler Kennung und lebendem fachlichem Bedarf. Wenn: der Vorab-Abgleich läuft.
  Dann: wird bestätigt klassifiziert und der Auftrag nach Freigabe ausgeführt und verifiziert. Ohne gültige Freigabe
  findet kein Schreibzugriff statt.
- **Boundary (ziel-fehlend):** Gegeben: Eine verwaltete Ressource ohne Zielobjekt, deren freigegebener Sollzustand
  Anwesenheit verlangt. Wenn: der Vorab-Abgleich läuft. Dann: wird ziel-fehlend klassifiziert und nur nach Freigabe
  angelegt. Es entsteht kein zweites Zielobjekt.
- **Negative (mehrdeutig):** Gegeben: Im Abgleich wurden zwei zu den Abgleichsmerkmalen passende Zielobjekte oder
  widersprüchliche Eigentumsmerkmale beobachtet. Wenn: der Vorab-Abgleich läuft. Dann: wird mehrdeutig klassifiziert,
  der Auftrag gesperrt und gemeldet, und kein Schreibzugriff außer einem bestätigten Entzug nach j) findet statt.
- **Boundary (bestätigter Entzug bei verlorener Kennung):** Gegeben: Eine verwaltete Ressource, deren bei der Anlage
  geschriebene Kennung im Ziel geleert wurde, und ein freigegebener Entzug. Wenn: der Abgleich läuft, danach eine
  unberechtigte und dann eine berechtigte Person den gelesenen Stand bestätigt. Dann: wird die erste abgewiesen, und es
  erfolgt kein Schreibzugriff; nach der zweiten wird allein der Entzug ausgeführt und durch Lesen verifiziert; das
  Objekt bleibt mehrdeutig. Ändert sich das Objekt nach der Bestätigung, erfolgt kein Schreibzugriff.
- **Negative (fremd):** Gegeben: Ein Zielobjekt mit gleichem Namen ohne eigene Eigentumsmerkmale und ohne
  tragfähigen lokalen Eigentumsbeleg. Wenn: der Vorab-Abgleich ohne freigegebene Erstübernahme läuft. Dann: wird
  fremd klassifiziert, das Objekt gemeldet und nicht verändert.
- **Boundary (außerhalb-der-Verwaltung):** Gegeben: Ein vormals verwaltetes Objekt erfüllt die Verwaltungskriterien
  nicht mehr. Wenn: der Abgleich läuft. Dann: wird außerhalb-der-Verwaltung klassifiziert und gemeldet. Es erfolgen
  weder Schreibzugriff noch Übernahme.
- **Boundary (verwaist, geteilte Ressource):** Gegeben: Eine verwaltete Ressource bedient zwei lebende fachliche
  Bedarfe. Wenn: einer entfällt und der Abgleich läuft. Dann: ist die Ressource nicht verwaist, bleibt erhalten und
  ihr Sollzustand wird aus dem verbleibenden Bedarf neu abgeleitet. Notwendige Änderungen der daraus abgeleiteten
  Inhalte lassen den verbleibenden berechtigten Bedarf wirksam.
- **Boundary (verwaist, letzter Bedarf):** Gegeben: Eine eindeutig verwaltete Ressource ist bestätigt und der letzte
  lebende Bedarf entfällt. Wenn: der vollständige Abgleich oder die Bestandsaufnahme läuft. Dann: wird verwaist
  klassifiziert und gemeldet. Ohne ausdrückliche fachlich autorisierte Vorgabe und Löschfreigabe erfolgt keine
  Entfernung oder stillschweigende Übernahme.
- **Boundary (unvollständige Bestandsaufnahme):** Gegeben: Eine unvollständige Bestandsaufnahme. Wenn: sie ausgewertet
  wird. Dann: begründet sie keine Verwaist-Einstufung oder Abwesenheitsaussage und führt zu keiner darauf gestützten
  Entfernung.
- **Boundary (unvollständige Bedarfsermittlung):** Gegeben: Eine vorhandene eindeutig verwaltete Ressource,
  deren Bedarf nicht vollständig ermittelbar ist. Wenn: der Abgleich läuft. Dann: erfolgt keine Verwaist-Einstufung
  oder Entfernung. Ist mindestens ein lebender Bedarf nachweislich vorhanden und sind die aktuellen Bestandsfakten
  entsprechend eindeutig, gilt bestätigt. Eine bisherige gültige Einstufung bleibt nur bestehen, soweit diese
  Voraussetzungen sie weiterhin tragen. Fehlt ein nachgewiesener lebender Bedarf bei unvollständiger Bedarfslage,
  gilt mehrdeutig, der Auftrag wird gesperrt und gemeldet und ein Schreibzugriff erfolgt nicht. Geprüft werden
  bisher bestätigt, bisher verwaist und der erste Abgleich ohne bisherige Einstufung.
- **Negative (aktuelle Schutzfakten):** Gegeben: Eine früher bestätigte Ressource mit unvollständiger
  Bedarfsermittlung. Wenn: der aktuelle Abgleich einen nicht lesbaren oder widersprüchlichen Zielbefund ergibt.
  Dann: gilt mehrdeutig mit Sperre, Meldung und ohne Schreibzugriff außer einem bestätigten Entzug nach j). Bei
  eindeutigem aktuell fremdem Bestand oder eindeutig überschrittener Verwaltungsgrenze gilt die entsprechend aktuelle
  Schutzsituation nach a), einschließlich ihrer Meldung und Schreibgrenze. Erfüllt ein eindeutig bestimmter Fremdtreffer
  die Verwaltungskriterien nicht, gilt außerhalb-der-Verwaltung nach a) (2). Ein früherer bestätigter Zustand hebt diese
  Folgen nicht auf.
- **Boundary (Zielabwesenheit und letzter Bedarf):** Gegeben: Der letzte lebende fachliche Bedarf entfällt, die
  Zielabwesenheit ist nachgewiesen und Abwesenheit ist der freigegebene Sollzustand. Wenn: der Abgleich läuft.
  Dann: gilt ziel-fehlend, der Sollzustand ist erfüllt und es findet weder eine Anlage noch eine Entfernung statt.
- **Boundary (gewünschte Abwesenheit):** Gegeben: Das Ziel existiert nicht und Abwesenheit ist der freigegebene
  Sollzustand. Wenn: der Vorab-Abgleich läuft. Dann: gilt der Sollzustand als erfüllt und kein Schreibzugriff erfolgt.
- **Boundary (Wiederaufnahme mit Eigentumsbeleg des Auftrags):** Gegeben: Eine Anlage wurde abgesendet und ihr
  Ausgang ist unbekannt. Der Abgleich findet das Zielobjekt mit den Eigentumsmerkmalen dieses Auftrags. Wenn: der
  Auftrag wiederaufgenommen wird. Dann: wird der Treffer durch Lesen verifiziert statt erneut angelegt.
- **Negative (unbestimmbarer Auftragsbeleg):** Gegeben: Der Ausgang eines Auftrags ist unbekannt. Die vorhandenen
  Zielbestandsfakten tragen einen allgemeinen Eigentumsbeleg, erlauben aber keine nachgewiesene Zuordnung der Wirkung
  zu diesem Auftrag. Wenn: der Auftrag wiederaufgenommen wird. Dann: gilt der Ausgang weiterhin unbekannt. Eine
  Fortsetzung folgt nur den tatsächlich nachgewiesenen Wiederaufnahmewegen und den geltenden Schutzgrenzen.
  Fehlt dieser Nachweis, bleibt der Auftrag gesperrt oder quarantänisiert.
- **Negative (Wiederholung ohne Nachweis):** Gegeben: Der Ausgang ist unbekannt. Die Schlüsselgarantie fehlt und
  verspätete Wirksamkeit ist durch den Abgleich nicht ausgeschlossen. Kein anderer sicherer Wiederholungsweg ist
  nachgewiesen. Wenn: dieselbe Anlage allein über Schlüsselgleichheit wiederholt werden soll. Dann: bleibt der
  Auftrag gesperrt oder quarantänisiert. Die Fortsetzung erfolgt nur nach autorisierter, auditierter Freigabe
  unter den geltenden Schutzgrenzen und nie allein durch Zeitablauf.
- **Boundary (Idempotenzschlüssel):** Gegeben: Der Ausgang einer Anlage ist unbekannt und für denselben Schlüssel
  wird verbindliche at-most-once-Semantik einschließlich verspäteter Wirksamkeit des Erstaufrufs nachgewiesen.
  Wenn: die Operation mit demselben Schlüssel wiederholt wird. Dann: entsteht keine zweite fachliche Wirkung und
  das Ergebnis wird über den Schlüssel oder den Zielzustand festgestellt.
- **Boundary (bedingtes Schreiben):** Gegeben: Der Ausgang einer Anlage ist unbekannt. Eine Schlüsselgarantie
  fehlt, aber bedingtes Schreiben gegen eine gelesene Version ist nachgewiesen. Wenn: die Wiederholung bedingt
  ausgeführt wird und der Erstaufruf verspätet wirksam wurde. Dann: scheitert die Bedingung, es entsteht keine
  zweite Wirkung und der Istzustand wird verifiziert.
- **Boundary (CONVERGENT_SET):** Gegeben: Der Ausgang einer Anlage ist unbekannt. `CONVERGENT_SET` ist nachgewiesen und
  `lateEffectBound` ist seit dem Ende des Schreibaufrufs abgelaufen. Wenn: der Worker erneut liest. Dann: setzt er bei
  Abweichung vom freigegebenen Soll nach den geltenden Schreibprüfungen ohne manuelle Freigabe fort. Bei erreichtem Soll
  wird verifiziert, ohne erneut zu schreiben.
- **Boundary (Wiederholung vor Ablauf):** Gegeben: Ein Aufruf endete ohne Antwort, `CONVERGENT_SET` ist nachgewiesen,
  `lateEffectBound` ist nicht abgelaufen oder nicht angegeben, und kein Aufruf eines anderen Auftrags ist ungeklärt.
  Wenn: Der Worker liest und der Zielzustand vom freigegebenen Soll abweicht. Dann: Sendet derselbe Auftrag denselben
  Inhalt, soweit er noch fehlt, sofort erneut, und eine Änderung eines anderen Auftrags wartet, außer einem Entzug nach
  LH-FA-62 e).
- **Boundary (Erstübernahme):** Gegeben: Ein eindeutig bestimmtes Zielobjekt im freigegebenen Verwaltungsbereich
  ohne widersprechende fremde Eigentumsmerkmale, dessen Übernahme notwendige zulässige Feldänderungen verlangt.
  Wenn: die ausgewiesenen Feldänderungen und Zuordnungen ausdrücklich fachlich autorisiert und freigegeben sind
  und die Übernahme erfolgt. Dann: werden die eigenen Eigentumsmerkmale und die erforderlichen zulässigen
  Feldänderungen in derselben Übernahmeoperation durchgeführt, der Zustand verifiziert und das Objekt neu
  klassifiziert.
- **Boundary (bereits freigegebene automatische IAM-Erstübernahme):** Gegeben: Eine nach den geltenden IAM-Regeln
  ausdrücklich eingeschaltete und durch eine zweite Person freigegebene automatische Erstübernahme und ein erst
  danach auftretender eindeutig zulässiger Fall. Wenn: der Auftrag verarbeitet wird. Dann: folgt die Übernahme
  mit freigegebener Felddifferenz und Verifikation dem geltenden Zielvertrag, ohne neue individuelle Vorschau
  oder Freigabe.
  Die vorhandenen fachlichen und zielbezogenen Ausschlüsse behalten ihre Abweisungsfolge.
- **Negative (Erstübernahme ohne Freigabe):** Gegeben: Ein fremdes Objekt ohne lokalen Eigentumsbeleg, das fremde
  Eigentumsmerkmale trägt. Wenn: eine Übernahme ohne ausdrückliche Freigabe ansteht. Dann: bleibt es fremd,
  wird gemeldet und nicht verändert. Widersprechende fremde Eigentumsmerkmale schließen eine Erstübernahme aus.
- **Boundary (Zuordnung ohne Treffermenge):** Gegeben: Der Connector liefert keine Treffermenge. Der vorhandene
  Vorab-Abgleich ergibt einen eindeutig identifizierten Treffer mit eigenen Eigentumsmerkmalen, passender stabiler
  Kennung und lebendem Bedarf. Wenn: die Klassifikation läuft. Dann: ist die Situation bestätigt. Die fehlende
  Treffermenge allein begründet keine Mehrdeutigkeit oder zusätzliche Abfrage.
- **Negative (nicht lesbar und nicht klassifizierbar):** Gegeben: Ein Connector meldet Nicht-Lesbarkeit oder die
  vorliegenden Informationen erlauben keine eindeutige Klassifikation. Wenn: der Vorab-Abgleich läuft. Dann: gilt
  mehrdeutig, der betroffene Auftrag wird gesperrt und gemeldet, und ein Schreibzugriff außer einem bestätigten Entzug
  nach j) erfolgt nicht.
- **Boundary (Merkmalsnachzug):** Gegeben: Ein eindeutig identifizierter Treffer mit lebendem Bedarf ohne eigene
  Zielmerkmale, mit tragfähigem lokalem Eigentumsbeleg und ohne widersprechende fremde Merkmale. Wenn: der Abgleich
  mit einem Connector läuft, der Eigentumsmerkmale unterstützt. Dann: gilt bestätigt. Fehlende Zielmerkmale werden
  im selben Auftrag dokumentiert in unterstützten, freigegebenen Feldern nachgezogen. Felder außerhalb des
  Verwaltungsumfangs bleiben unverändert.
- **Boundary (ohne Markerunterstützung):** Gegeben: Ein Connector unterstützt keine Eigentumsmerkmale. Der
  eindeutig identifizierte Treffer hat lebenden Bedarf und einen tragfähigen lokalen Eigentumsbeleg. Wenn: der
  Vorab-Abgleich läuft. Dann: wird bestätigt klassifiziert und kein Merkmalsnachzug verlangt.
- **Negative (unbestimmbare Markersemantik):** Gegeben: Ein eindeutig identifizierter Treffer mit lokalem
  Eigentumsbeleg bei einem Connector mit Markerunterstützung. Seine tatsächlich verfügbaren Bestandsfakten können
  fehlende eigene Merkmale und vorhandene fremde Merkmale nicht zuverlässig unterscheiden. Wenn: der Abgleich läuft.
  Dann: ergibt diese unbestimmbare Eigentumslage mehrdeutig, der Auftrag bleibt gesperrt und gemeldet, und weder
  ein Merkmalsnachzug noch ein sonstiger Schreibzugriff außer einem bestätigten Entzug nach j) findet statt. Es wird
  keine zusätzliche Fähigkeit des Connectors vorausgesetzt.
- **Negative (widersprechende Fremdmerkmale):** Gegeben: Ein Treffer ohne eigene Zielmerkmale trägt trotz lokalem
  Eigentumsbeleg widersprechende fremde Eigentumsmerkmale. Wenn: der Vorab-Abgleich läuft. Dann: gilt mehrdeutig,
  der Auftrag wird gesperrt und gemeldet, und es findet kein Schreibzugriff statt.
- **Boundary (gemeinsame Bibliothek und Dokumentation):** Gegeben: Die fachdomänenunabhängige Provisionierungsbibliothek
  und ihre dokumentierten Situationen mit Mindestaktionen. Wenn: die Bibliothekstests mit gültigen und negativen
  Fällen je Situation ausgeführt werden. Dann: erhält jedes Testobjekt genau eine Situation, jede Mindestaktion
  einschließlich Meldung, Sperre und Schreibgrenzen ist beobachtbar, und die Klassifikation benötigt keine zusätzliche
  Testumgebung oder Netzverbindung. Die drei Entscheidungen zu lokalem Eigentumsbeleg, sicherer Wiederholung und
  letztem bzw. unvollständig ermitteltem Bedarf werden gesondert geprüft.
- **Negative (Portgrenze und Kundenlogik):** Gegeben: Der bestehende öffentliche Port- und Connector-Vertrag und
  die bestehenden Vertrags- und Signaturprüfungen. Wenn: die Klassifikation bereitgestellt und ihre
  Schnittstellengrenze geprüft wird. Dann: bestehen die vorhandenen Vertrags- und Signaturprüfungen sowie die
  Qualitätsprüfungen ohne Änderung der vorhandenen Port-Verträge, zugehörigen Vertragsprüfungen und Signatur-Baseline,
  außer für den bestätigten Entzug nach j). Ausführbarer Kundencode wird gemäß
  [LH-QA-01](#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) abgewiesen, und keine ausführbare
  Korrelations- oder Hook-Schnittstelle wird bereitgestellt.

**Out-of-Scope:** Neue oder geänderte öffentliche Ports, Port-Methoden, Signatur-Baselines oder Connector-Verträge außer
für den bestätigten Entzug nach j), eine zusätzliche Korrelationssprache, ausführbarer Kundencode, fachliche
Konfliktentscheidungen der Engine, Änderungen an den bestehenden IAM-Bestandsaufnahme- und Provisionierungszusagen sowie
Open NET und Open PAM als Liefergegenstand oder Voraussetzung.

---

#### LH-FA-06 — Governance, Autorisierung und Audit

**Beschreibung:** Alle Zugriffe (Lesen und Schreiben) auf Objekte und Attribute unterliegen einer standardmäßig
verweigernden [Policy](#glossar-policy), die das Framework selbst umsetzt (LH-FA-50); die Ausnahmen für das Aktivieren
eines Berechtigungsmodells, für zeitgesteuerte Übergänge, für die Hintergrundverarbeitung nach freigegebenen Regeln, für
die Rückführung bei Entzügen, für das Anwenden des Einschränkungsprotokolls (LH-FA-55 d)), für die Schutzoperation
(LH-FA-61 k)) und für den Notfallentzug (LH-FA-57 h)) stehen in LH-FA-50 e) und g). Fachliche Änderungen sind
nachvollziehbar auditierbar.

- a) Audit-Ereignisse sind append-only: Ein einmal erfasstes Ereignis wird nicht geändert oder gelöscht; ein Ablauf ist
  nur durch das dokumentierte, selbst als Ereignis erfasste Aufbewahrungsverfahren zulässig.
- b) Ein Ereignis wird mindestens 12 Monate im Online-Speicher aufbewahrt und danach in ein Archiv überführt, in dem es
  bis zum Ablauf der regulatorischen Frist des Auftraggebers verbleibt; erst danach darf das Aufbewahrungsverfahren es
  entfernen. Die Dauer im Online-Speicher ist je Installation verlängerbar, nie kürzer als 12 Monate; ein kürzerer Wert
  wird abgewiesen. Die regulatorische Frist benennt der Auftraggeber je Installation als Konfigurationswert (Dauer ab
  Erfassung des Ereignisses, mindestens 12 Monate und nicht kürzer als die Dauer im Online-Speicher; ein kürzerer Wert
  wird abgewiesen); ist keine benannt, entfernt das Aufbewahrungsverfahren nichts. „Aufbewahrung abgelaufen“ bezeichnet
  den Ablauf dieser Frist.
- c) Eine Manipulation am Audit-Speicher wird bei der Prüfung gemeldet, soweit das Ereignis vor der letzten Absicherung
  erfasst wurde (LH-QA-13; [„Absicherung“](#glossar-absicherung-audit) und [„Prüfung“](#glossar-pruefung-audit) sind im
  [Glossar](#6-glossar) bestimmt).
- d) Ein Restore der Datenhaltung (LH-QA-08) ist ein dokumentiertes, selbst als Ereignis erfasstes Vorgehen: Der dabei
  entstehende Verlust von Ereignissen bis zum Recovery Point Objective ist zulässig, wird als Lücke ausgewiesen und von
  der Prüfung nicht als Manipulation gemeldet. Das Anwenden des Einschränkungsprotokolls bei der Initialisierung
  (LH-FA-55 d)) ist je Eintrag ein Audit-Ereignis im Audit des Mandanten mit dem Auslöser „System“, der Art und dem
  Zeitpunkt des Eintrags.
- e) Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten, ausgenommen zwei Angaben: Ereignisse zu einem
  Konto im Zielsystem oder zu einem Verweis darauf (LH-FA-05 o), LH-FA-29 h), LH-FA-46) dürfen
  [Kontosuchwerte](#glossar-kontosuchwert) tragen, auch nach dem Löschen der Identität und des Kontos, bis das Ereignis
  nach seiner Aufbewahrung entfällt. Die Korrelationskennung, die der Aufrufer in einer bei der Initialisierung
  festgelegten anderen Form mitgibt (LH-FA-08), steht in Ereignissen, Audit, Protokoll, Telemetrie (Span-Attribut
  `correlation_id`) und Fehlermeldungen auch nach dem Löschen. Jede Rückführung eines pseudonymisierten Werts wird ohne
  Klartext auditiert, in der Form nach LH-FA-33, ebenso jede Gleichheitsabfrage über ein pseudonymisiertes Attribut,
  ohne den gesuchten Wert (LH-FA-33). Änderungen der Vertrauenskonfiguration und Abweisungen von Identitätsnachweisen
  sind auditiert, ohne private Schlüssel, vollständige Tokens und unnötige Zertifikatsinhalte (LH-FA-57 a), e)). Ebenso
  sind externe Entscheidungen, ihre Invalidierung, Auflagen und Durchsetzungsnachweise auditiert (LH-FA-58 bis
  LH-FA-61); Datenschutz und Ausfallsemantik dieser Anforderung gelten auch dort.
- f) Jedes Audit-Ereignis gehört genau einem Mandanten (LH-FA-36). Absicherung und Prüfung, das Aufbewahrungsverfahren,
  die Erfassung eines Restores und der Ausweis der Lücke (d)) gelten je Mandant: Eine Absicherung deckt nur die
  Ereignisse ihres Mandanten, ein Befund der Prüfung nennt den Mandanten, und ein Restore ist im Audit jedes Mandanten
  der Installation erfasst. Die regulatorische Frist (b)) gilt für jeden Mandanten der Installation. Ausgenommen sind
  die Ereignisse der Installation: die zum Berechtigungsmodell der Installation (LH-FA-50 j)), die abgewiesenen Aktionen
  der Mandantenverwaltung, die keinen vorhandenen Mandanten treffen (LH-FA-37), das Abschalten der Ablage (LH-FA-02),
  die Abweichung der Dauerhaftigkeit im Messaging-Broker (LH-FA-04), die Rückkehr eines Messaging-Brokers zur Zustellung
  im Prozess (LH-FA-10), die Abweichungen der Transportabsicherung, die
  global oder für eine Verbindung ohne Zielsystem gelten (LH-FA-15; sie stehen zusätzlich im Audit jedes nicht
  gelöschten Mandanten), die von der Voreinstellung abweichenden Mindestlängen der Signaturschlüssel eines Ausstellers
  (LH-FA-24 i); sie stehen zusätzlich im Audit jedes nicht gelöschten Mandanten, für den der Aussteller gilt), die
  Abweisungen am Aussteller (LH-FA-36 a)) und das Entfernen der Audit-Ereignisse eines gelöschten Mandanten. Sie bilden
  das [Audit der Installation](#glossar-audit-installation), das keinem Mandanten gehört; a) bis e) und g) gelten dafür
  entsprechend, mit eigenem Schlüssel, und ein Restore ist auch dort erfasst. Ist die Aufbewahrung aller Ereignisse
  eines gelöschten Mandanten abgelaufen und entfernt das Aufbewahrungsverfahren sie vollständig, erfasst das Audit der
  Installation das mit Mandantenkennung, Anzahl und Zeitbereich; ohne diese Erfassung wird nichts entfernt. Die
  Abweisungen am Aussteller und die abgewiesenen Aktionen der Mandantenverwaltung, die keinen vorhandenen Mandanten
  treffen, stehen je Aussteller und Zeitfenster bis zu einer festgelegten Zahl einzeln im Audit der Installation; jede
  weitere Abweisung im Fenster erfasst ein Sammelereignis je Aussteller und Fenster mit Anzahl und Zeitbereich, und ein
  Zähler als Metrik zählt die Abweisungen.
- g) Schlüssel der Absicherung: Der Schlüssel, der die Absicherung eines Mandanten erzeugt (Signaturschlüssel), und der
  Schlüssel, mit dem die Prüfung sie verifiziert (Verifikationsschlüssel; bei einem symmetrischen Verfahren derselbe),
  gehören genau diesem Mandanten; ihre Haltung außerhalb der Audit-Datenhaltung gilt je Mandant. Die Prüfung eines
  Mandanten verifiziert nur mit dessen Schlüssel. Jeder Schlüssel, der zur Prüfung noch aufbewahrter Ereignisse eines
  Mandanten nötig ist, wird nicht vor dem Ablauf der Aufbewahrung dieser Ereignisse vernichtet, auch nicht beim Löschen
  des Mandanten (LH-FA-37); die Schlüssel der Pseudonymisierung (LH-FA-33) sind davon ausgenommen. Ist keine
  regulatorische Frist benannt (b)), läuft die Aufbewahrung nicht ab.
- h) Die Governance-Anwendungsfälle (LH-FA-38 bis LH-FA-43 und LH-FA-52) unterliegen derselben Policy. Jede ihrer
  Änderungen und jeder ihrer zeitgesteuerten Übergänge (Auslöser „System“) ist ein Audit-Ereignis, auch das Vorlegen,
  Freigeben, Ablehnen und Zurückziehen einer Rollenänderung (LH-FA-38 f)), das Vorlegen, Zustimmen, Ablehnen,
  Zurückziehen und Verfallen des Starts einer Kampagne (LH-FA-42 h)) und das Scheitern einer Zugriffsanfrage (LH-FA-39
  j)). Die Funktionen nach LH-FA-45 bis LH-FA-49 unterliegen derselben Policy und werden ebenso auditiert; ihre
  Audit-Ereignisse enthalten weder Namen von Organisationseinheiten noch Begründungstexte noch Inhalte einer führenden
  Quelle. Die Audit-Ereignisse der Governance enthalten Kennungen, Berechtigungsnamen und Kennzeichen; Name und
  Beschreibung einer Rolle, Werte einer Typerweiterung und Begründungstexte enthalten sie nicht (LH-FA-38 d), LH-FA-39
  i)).
- i) In der Governance berechtigt eine Benennung (etwa als Prüfender), eine Verantwortung für eine Rolle oder eine
  Dienstidentität, ein Vorgesetztenverhältnis oder eine Systemrolle allein weder zum Handeln noch zum Lesen: Zusätzlich
  muss die Policy es dem Principal ausdrücklich erlauben. Eine Regel des aktivierten Berechtigungsmodells, die ein
  Handeln oder Lesen ausdrücklich aus einer solchen Beziehung ableitet (LH-FA-50), ist eine solche Erlaubnis; ohne eine
  Regel berechtigt die Beziehung nicht. Ausgenommen ist das Handeln über eigene Daten: Der Antragsteller liest seine
  eigene Zugriffsanfrage und zieht sie zurück (LH-FA-39). Das gilt auch für die Systemrolle `security-officer` beim
  Freigeben zurückgehaltener Aufträge nach einem Restore (LH-FA-55 h)); für die Freigabe gilt außerdem k). Dasselbe gilt
  beim Freigeben der Sperre externer Freigaben nach einem Restore (LH-FA-61 f)). Abweichend davon brauchen eine
  Schutzoperation nach LH-FA-61 k) und ein Notfallentzug nach LH-FA-57 h) keine Erlaubnis der Policy.
- j) Entscheidende Handlungen sind das Genehmigen und Ablehnen einer Zugriffsanfrage, das Rezertifizieren, das Zustimmen
  und Ablehnen zum Start einer Rezertifizierungskampagne mit automatischem Entzug (LH-FA-42 h)), das Freigeben und
  Ablehnen einer Rollenänderung oder einer Änderung eines Zugriffsangebots (LH-FA-52 b)), das Genehmigen einer Ausnahme
  der Funktionstrennung, das Freigeben eines angehaltenen Laufs einer führenden Quelle, das Freigeben und Ablehnen einer
  Änderung ihrer Konfiguration (LH-FA-45 k)), das Aufheben einer Sicherheitssperre (auch durch den Wechsel nach `LEFT`)
  und die Zustimmung zu ihrem gemeinsamen Aufheben (LH-FA-55 e)), das Ändern oder Entfernen eines fälligen
  Austrittsdatums (LH-FA-48 d)), das Bestätigen ruhender Beziehungen und Stellungen (LH-FA-32), das Bestätigen eines
  unbestimmten berechneten Werts (LH-FA-50 l)), das Vorlegen und Freigeben der Bestätigung von Angaben mit nicht
  feststellbarem Auslöser (LH-FA-50 m)), das Zuordnen oder Ausnehmen eines Kontos in der Bestandsaufnahme (LH-FA-46),
  das Anfordern, Zustimmen und Ablehnen beim zustimmungspflichtigen Zuordnen, Ändern und Lösen eines Principals
  (LH-FA-24 f)), das Festlegen einer Vertretung (LH-FA-39 l)), das Bestätigen, eine Identität trotz nicht bestätigt
  deaktivierter Konten an entfernten Zielen zu löschen (LH-FA-02), das Freigeben zurückgehaltener Aufträge nach einem
  Restore (LH-FA-55 h)), das Bestätigen nach einer Übergabe zu einem fehlerhaften Vermerk (LH-FA-64 f)), das Freigeben
  der Sperre externer Freigaben nach einem Restore (LH-FA-61 f)), das Auslösen einer Schutzoperation (LH-FA-61 k)) und
  eines Notfallentzugs (LH-FA-57 h)) und, wo die Identitätsverwaltung der IAM-Module eingebunden ist, die manuelle
  Entscheidung über einen quarantänierten oder dauerhaft fehlgeschlagenen Provisionierungsauftrag und das Neustellen
  eines verworfenen (LH-FA-05), das Freigeben einer Rückführung und das Freigeben und Ablehnen einer Änderung der
  Abbildung oder des Einschaltens der Erstübernahme eines Ziels (LH-FA-05 l)); alle drei bleiben ohne IAM nutzbar
  (LH-FA-05, LH-FA-33). Sie darf nur ein Principal, dem das Framework eine Identität zuordnet (LH-FA-24), die im
  Mandanten vorhanden, `ACTIVE`, ohne fälligen Austritt (LH-FA-48 c)) und von der Art `PERSON` ist; sonst wird die
  Handlung mit einer Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert. Maßgeblich ist der Zeitpunkt der
  Handlung. Nicht betroffen sind die Mandantenverwaltung, die ohne Mandantenkontext wirkt (LH-FA-37), und die signierte
  Freigabe eines Regelpakets (LH-FA-14); zeitgesteuerte Übergänge sind keine Handlungen eines Principals.
- k) [Vier-Augen-](#glossar-vier-augen-regel) und Selbstausschlussregeln vergleichen Identitäten, nicht Principals
  allein: Eine Identität der Art `PERSON`, die Dienstidentitäten, für die sie als Verantwortliche benannt ist (auch
  während diese Verantwortung nicht wirksam ist), und alle Principals dieser Identitäten sind [dieselbe
  Person](#glossar-dieselbe-person). Wo zwei Handelnde verschieden sein müssen, sind sie weder derselbe Principal noch
  dieselbe Person; wo der Handelnde nicht der Betroffene sein darf, gilt jede Identität seiner Person als er selbst.
  Auch die Funktionstrennung gilt je Person (LH-FA-40). Das gilt für jede solche Regel dieses Lastenhefts; für die
  Rückführung (LH-FA-33) gilt es, soweit die Identitätsverwaltung eingebunden ist. Maßgeblich sind die Zuordnung und die
  Verantwortung zum Zeitpunkt jeder der beiden Handlungen und zum Zeitpunkt der Prüfung; stimmt die Person nach einem
  dieser Stände überein, ist sie dieselbe. Niemand benennt sich selbst: Als Verantwortliche einer Dienstidentität
  (LH-FA-49 b)) oder einer Rolle (LH-FA-38 a)), als Prüfende (LH-FA-42 a)), als benannte Genehmigende (LH-FA-47 d)), als
  Vertretung (LH-FA-39 l)) und als Verantwortliche eines Zielobjekts (LH-FA-52 c)) wird keine Identität und kein
  Principal der eigenen Person neu benannt, auch nicht beim Anlegen; die Benennung nimmt eine andere Person vor. Als
  Benennen gilt auch das Freigeben einer Änderung, mit der die Benennung wirksam wird. Ein Principal ohne zugeordnete
  Identität ist von anderen nur als Principal unterscheidbar.
- l) Zustand und Grund (LH-FA-32), Art und Verantwortliche (LH-FA-49), Vorgesetzte (LH-FA-47), Eintritts-, Austritts-
  und Wiedereintrittsdatum (LH-FA-48), Konfigurationen führender Quellen, Läufe, Verknüpfungen und Sperrvermerke
  (LH-FA-45), Ausnehmungen (LH-FA-46), Zuordnungen von Principals (LH-FA-24), Bestätigungen (LH-FA-32), Zuweisungen,
  Zugriffsanfragen, Zugriffsangebote, Vertretungen, Ausnahmen der Funktionstrennung, Rezertifizierungskampagnen und das
  aktivierte Berechtigungsmodell ändern sich allein über ihre Anwendungsfälle mit deren Bedingungen; für fehlerhafte
  Vermerke gilt LH-FA-64. Kein anderer Weg, auch nicht die Objektverwaltung (LH-FA-02), umgeht sie.
- m) Offene Änderungen Gesperrter und Ausgetretener: Eine offene Änderung einer Rolle (LH-FA-38 f)), eines
  Zugriffsangebots (LH-FA-52 b)), der Abbildung oder Erstübernahme eines Ziels (LH-FA-05 l)), der Konfiguration einer
  führenden Quelle (LH-FA-45 k)) und eine vorgelegte Bestätigung nach LH-FA-50 m) wird nicht freigegeben, solange die
  vorlegende Person unter Sicherheitssperre steht oder ausgetreten ist; ein fälliger, noch nicht vollzogener Austritt
  zählt als Austritt. Die Freigabe wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und
  auditiert, die Änderung bzw. Bestätigung bleibt offen, und Ablehnen und Zurückziehen bleiben möglich. Ebenso wird dem
  Start einer Rezertifizierungskampagne (LH-FA-42 h)) nicht zugestimmt, solange die anlegende oder die vorlegende Person
  so gesperrt oder ausgetreten ist. Maßgeblich ist der Zeitpunkt der Freigabe bzw. Zustimmung. Wo die
  Identitätsverwaltung nicht eingebunden ist, gilt das nicht.
- n) Audit einer Abweisung: Verlangt eine Anforderung für eine abgewiesene Operation ein Audit-Ereignis und kann es
  nicht erfasst werden, hat die Operation keine Wirkung, und die Antwort nennt statt der fachlichen Fehlerkennung eine
  Fehlerkennung der Datenhaltung. Eine Verarbeitung ohne Aufrufer wird wiederholt. Nicht zugesagt ist das Ereignis, wenn
  der Prozess zwischen Abweisung und Erfassung abbricht.
- o) Leserecht vor dem Ändern: Über die Objektverwaltung (LH-FA-02) ändert oder löscht ein bestehendes Objekt nur, wer
  es auch lesen darf. Ein Attribut daran setzt oder entfernt nur, wer dieses Attribut dort lesen darf. Eine Beziehung
  eines bestehenden Objekts legt nur an, wer das Objekt lesen darf, von dem sie ausgeht. Entfernen darf sie, außer mit
  dem Löschen eines der beiden verbundenen Objekte, nur, wer beide lesen darf. Fehlt ein solches Leserecht, wird der
  Aufruf mit derselben Zugriffsverweigerungs-Fehlerkennung abgewiesen, gleich ob das Objekt oder die Beziehung besteht,
  welchen Stand das Objekt hat und welchen Wert das Attribut trägt, auch bei der Wiederholung eines früheren Aufrufs.
  Dass ein genanntes Objekt oder eine genannte Beziehung nicht besteht, erfährt aus der Abweisung nur, wer alle Objekte
  des Typs lesen darf, bei einer Beziehung alle Objekte beider Typen. Vorher wird ein Aufruf nur aus Gründen abgewiesen,
  die nichts über Objekt, Beziehung oder Wert aussagen, etwa wegen seiner Form, des Mandanten oder weil seine Kennung
  schon für einen eigenen früheren Aufruf mit anderem Inhalt verwendet ist; die Fehlerkennung nach LH-FA-50 g) bleibt.
  Das Anlegen eines Objekts verlangt kein Leserecht an ihm und seinen Attributen. Ein Ziel, das der Handelnde nicht
  lesen darf, gilt beim Anlegen einer Beziehung als nicht vorhanden. Nicht betroffen sind Wirkungen, die nach LH-FA-50
  e) und g) keine Erlaubnis der Policy brauchen, und Befehle eines Prozesses, auch wo ein solcher Befehl nach LH-FA-05
  j) eine ausdrückliche Erlaubnis braucht. Für Änderungen über andere Anwendungsfälle, etwa der Organisation, der
  Zuweisungen oder des Lebenszyklus, legt dieser Buchstabe nichts fest.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Akteur darf ein Objekt und ein freigegebenes Attribut daran lesen und besitzt eine
  explizite Berechtigung zur Änderung dieses Attributs. Wenn: er die Änderung ausführt. Dann: die Mutation gelingt und
  ein dauerhaftes Audit-Ereignis mit Akteur, Aktion, Objektbezug, Zeit und Korrelations-ID wird erzeugt.
- **Boundary:** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut A; die Policy legt für A
  ausdrücklich fest, ob A ausgeblendet oder der Abruf verweigert wird. Wenn: er O abruft. Dann: genau das in der Policy
  für A festgelegte Verhalten tritt ein (entweder A fehlt in der Antwort oder der Abruf wird verweigert, nie beides) und
  keine geschützten Werte werden offengelegt.
- **Boundary (Archiv):** Gegeben: Ein Audit-Ereignis ist älter als die Dauer im Online-Speicher, die regulatorische
  Frist ist noch nicht abgelaufen (Aufbewahrung nicht abgelaufen). Wenn: das Aufbewahrungsverfahren ausgeführt wird.
  Dann: wird das Ereignis ins Archiv überführt, bleibt dort lesbar und unverändert und wird nicht entfernt; die
  Überführung wird selbst als Audit-Ereignis erfasst.
- **Boundary (Aufbewahrung):** Gegeben: Ein Audit-Ereignis, dessen Aufbewahrung abgelaufen ist (die regulatorische Frist
  ist verstrichen), und ein Ereignis, dessen Aufbewahrung nicht abgelaufen ist. Wenn: das Aufbewahrungsverfahren
  ausgeführt wird. Dann: wird nur das abgelaufene Ereignis entfernt, das nicht abgelaufene bleibt unverändert, die
  Entfernung wird selbst als Audit-Ereignis erfasst, und die Prüfung der Manipulationserkennung (LH-QA-13) besteht für
  die verbleibenden Ereignisse ohne Befund.
- **Negative (Frist):** Gegeben: Der Auftraggeber benennt als regulatorische Frist einen Wert unter 12 Monaten. Wenn:
  die Konfiguration übernommen werden soll. Dann: wird sie abgewiesen; die bisherige Konfiguration bleibt wirksam.
- **Boundary (keine Frist benannt):** Gegeben: Für die Installation ist keine regulatorische Frist benannt, und ein
  Audit-Ereignis ist älter als jede übliche Frist. Wenn: das Aufbewahrungsverfahren ausgeführt wird. Dann: wird nichts
  aus dem Archiv entfernt; die Überführung nach der Dauer im Online-Speicher findet statt.
- **Boundary (Online-Aufbewahrung):** Gegeben: Ein 13 Monate altes Audit-Ereignis und die Dauer im Online-Speicher
  einmal nicht eingestellt, einmal auf 24 Monate verlängert. Wenn: das Aufbewahrungsverfahren ausgeführt wird. Dann:
  wird es im ersten Fall ins Archiv überführt und bleibt im zweiten im Online-Speicher.
- **Negative (Online-Aufbewahrung):** Gegeben: Für die Dauer im Online-Speicher ist ein Wert unter 12 Monaten
  eingestellt. Wenn: die Konfiguration übernommen werden soll. Dann: wird sie abgewiesen; die bisherige bleibt
  wirksam, und kein Ereignis, das jünger als 12 Monate ist, wird überführt.
- **Negative:** Gegeben: Ein Akteur ohne Schreibberechtigung versucht eine Mutation. Wenn: die Anfrage ausgeführt wird.
  Dann: sie wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen; die
  Ablehnung wird ohne geheime Nutzlast protokolliert.
- **Negative (Attribut ohne Festlegung):** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut
  A; die Policy legt für A weder Ausblenden noch Verweigern fest. Wenn: er O abruft. Dann: wird der Wert von A nicht
  offengelegt; A fehlt in der Antwort (ausgeblendet), und der Abruf der übrigen Attribute von O gelingt.
- **Negative (Schreiben ohne Festlegung):** Gegeben: Ein Akteur darf Objekt O lesen, aber nicht das geschützte Attribut
  A ändern; die Policy legt für A weder Ausblenden noch Verweigern fest. Wenn: er A ändern will. Dann: wird die Änderung
  mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgelehnt; der Zustand bleibt unverändert.
- **Negative (Ändern ohne Leserecht):** Gegeben: Ein Akteur darf Objekte eines Typs ändern und löschen und Beziehungen
  daran anlegen und entfernen, aber kein Objekt dieses Typs lesen, darunter O; ein zweiter darf O lesen und das Attribut
  A daran ändern, aber A nicht lesen; ein dritter darf O lesen und Beziehungen von O entfernen, aber kein Objekt vom Typ
  ihres Ziels lesen. Wenn: der erste O mit passender und mit veralteter Version ändert und löscht, eine Beziehung an O
  anlegt und entfernt und dasselbe mit einer nicht vorhandenen Kennung versucht, der zweite A auf den gespeicherten und
  auf einen anderen Wert setzt und A entfernt, der dritte eine bestehende und eine nicht vorhandene Beziehung entfernt
  und ein vierter eine gelungene Änderung unverändert wiederholt, nachdem ihm das Leserecht an O entzogen wurde. Dann:
  wird jeder Aufruf mit derselben Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen, und die Antwort
  lässt weder Existenz noch Version noch Wert erkennen. Gegenprobe: Der erste legt mit der Erlaubnis dazu ein Objekt
  ohne Beziehungen an, und ein freigegebener Prozess ändert ein Objekt, das die auslösende Person nicht lesen darf;
  beides gelingt.
- **Negative (Lesen ohne Policy):** Gegeben: Ein Akteur ohne ausdrückliche Leseberechtigung und ein Objekt, für das
  keine Policy-Festlegung besteht. Wenn: er das Objekt oder ein Attribut abruft. Dann: der Zugriff wird verweigert; es
  werden keine Werte offengelegt.
- **Negative (Audit append-only):** Gegeben: Ein bestehendes Audit-Ereignis, dessen Aufbewahrung nicht abgelaufen ist.
  Wenn: seine Änderung oder Löschung über den Anwendungspfad versucht wird. Dann: sie wird abgelehnt, das Ereignis
  bleibt unverändert, und der Versuch wird selbst als Audit-Ereignis erfasst; eine Manipulation am Audit-Speicher, etwa
  eine Entfernung außerhalb des Aufbewahrungsverfahrens, wird bei der Prüfung nach LH-QA-13 gemeldet, soweit das
  Ereignis vor der letzten Absicherung erfasst wurde.
- **Boundary (Restore):** Gegeben: Die Datenhaltung wird nach einem Totalausfall aus einer Sicherung wiederhergestellt,
  und Audit-Ereignisse der letzten Minuten vor dem Ausfall (höchstens bis zum Recovery Point Objective, LH-QA-08) sind
  verloren. Wenn: die Prüfung nach LH-QA-13 nach dem Restore läuft. Dann: ist der Restore als Audit-Ereignis erfasst,
  die Lücke (Zeitraum und Bereich der verlorenen Absicherungen) ausgewiesen und eine neue Absicherung erzeugt; die
  Prüfung meldet die ausgewiesene Lücke als dokumentierten Restore, nicht als Manipulation; eine Entfernung oder
  Veränderung außerhalb dieser Lücke wird weiterhin gemeldet.
- **Boundary (Mandanten):** Gegeben: Eine Installation mit den Mandanten A und B, die je Audit-Ereignisse und
  Absicherungen tragen; ein Ereignis im Audit-Speicher von A wird nachträglich verändert. Wenn: die Prüfung läuft.
  Dann: meldet sie den Befund und nennt den Mandanten A; für B meldet sie keinen Befund, und keine Absicherung von A
  deckt ein Ereignis von B. Wenn danach die Datenhaltung aus einer Sicherung wiederhergestellt wird, ist der Restore im
  Audit von A und im Audit von B als Ereignis erfasst, und die Lücke ist je Mandant ausgewiesen.
- **Boundary (Audit eines gelöschten Mandanten):** Gegeben: Ein gelöschter Mandant A, bei dem die Aufbewahrung aller
  Ereignisse abgelaufen ist. Wenn: das Aufbewahrungsverfahren läuft, einmal bei nicht schreibbarem Audit der
  Installation und einmal bei schreibbarem. Dann: bleiben im ersten Fall alle Ereignisse von A; im zweiten sind sie
  entfernt, und das Audit der Installation nennt das Entfernen mit der Mandantenkennung von A, Anzahl und Zeitbereich.
- **Negative (Schlüssel eines anderen Mandanten):** Gegeben: Die Mandanten A und B mit je eigenem Schlüssel der
  Absicherung; im Bestand von A wird eine mit dem Schlüssel von B erzeugte Absicherung anstelle einer Absicherung von A
  eingefügt. Wenn: die Prüfung läuft. Dann: meldet sie für A eine gefälschte Absicherung mit Nennung von A, weil sie nur
  mit dem Schlüssel von A verifiziert; für B meldet sie keinen Befund.
- **Boundary (Schlüssel beim Löschen des Mandanten):** Gegeben: Ein Mandant A mit aufbewahrten Audit-Ereignissen und
  Absicherungen wird gelöscht (LH-FA-37). Wenn: die Prüfung für A nach dem Löschen läuft, auch nachdem ein aufbewahrtes
  Ereignis von A verändert wurde. Dann: besteht sie ohne Befund, solange kein Ereignis verändert ist, und meldet die
  Veränderung mit Nennung von A; Signatur- und Verifikationsschlüssel von A sind nicht vernichtet, die Schlüssel der
  Pseudonymisierung von A sind es.

- **Negative (entscheidende Handlung):** Gegeben: Je eine offene Handlung nach j) und Principals mit allen Erlaubnissen
  der Policy, denen keine oder eine nicht vorhandene Identität zugeordnet ist oder eine, die `PLANNED`, `DISABLED`,
  `DELETED`, mit fälligem Austritt oder eine Dienstidentität ist. Wenn: jeder jede Handlung versucht. Dann: wird jede
  mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen und auditiert.
- **Boundary (nicht betroffen):** Gegeben: Ein Principal ohne Identität mit der Berechtigung zur Mandantenverwaltung und
  eine signierte Regelpaket-Freigabe nach LH-FA-14. Wenn: er einen Mandanten sperrt bzw. das Paket aktiviert wird. Dann:
  gelten allein LH-FA-37 bzw. LH-FA-14.
- **Negative (dieselbe Person):** Gegeben: Eine Person mit zwei zugeordneten Principals und eine Dienstidentität D mit
  eigenem Principal, für die sie verantwortlich ist; die Policy erlaubt allen alles. Wenn: je Konstellation die zweite
  Handlung von derselben Person versucht wird: eine Anfrage der Person oder für D genehmigen, eine Ausnahme für D
  genehmigen, eine Änderung einer von D getragenen Rolle freigeben, D ein Konto zuordnen, über den Principal von D die
  eigene Vorgesetzte setzen, den selbst angeforderten Lauf freigeben, die selbst ausgelöste Sicherheitssperre aufheben,
  D rezertifizieren und die selbst angeforderte Rückführung freigeben. Dann: wird jede mit einer eindeutigen
  Fehlerkennung ohne Zustandsänderung abgewiesen und auditiert.
- **Boundary (Aufträge ohne Identitätsverwaltung):** Gegeben: Ein quarantänierter und ein dauerhaft fehlgeschlagener
  Auftrag, einmal ohne eingebundene Identitätsverwaltung und einmal mit ihr. Wenn: ein berechtigter Principal ohne
  zugeordnete Identität über beide entscheidet. Dann: wirkt die Entscheidung im ersten Fall, und im zweiten wird sie
  abgewiesen und auditiert.
- **Negative (Selbstbenennung):** Gegeben: Eine Person mit zwei Principals, der die Policy alles erlaubt. Wenn: sie sich
  oder den zweiten Principal als Verantwortliche einer bestehenden oder neuen Dienstidentität benennt, in einer
  Rollenänderung neu als Verantwortliche aufnimmt, eine Änderung freigibt, die sie neu aufnimmt, oder in einer Kampagne
  als Prüfende benennt. Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen und
  auditiert; dieselbe Benennung durch eine andere Person gelingt.
- **Negative (vorlegende Person gesperrt):** Gegeben: Je eine offene Änderung einer Rolle, eines Zugriffsangebots, der
  Abbildung eines Ziels und der Konfiguration einer führenden Quelle, deren vorlegende Person danach unter
  `SECURITY_HOLD` gestellt wird bzw. austritt. Wenn: eine andere berechtigte Person jede freigibt. Dann: wird jede
  Freigabe abgewiesen und auditiert, der bisherige Stand gilt, und das Ablehnen gelingt; nach dem Aufheben der Sperre
  gelingt die Freigabe einer noch offenen Änderung.
- **Negative (Audit nicht schreibbar):** Gegeben: Ein quarantänierter Auftrag, ein Principal ohne die Berechtigung, über
  ihn zu entscheiden, und eine Datenhaltung, die das Anfügen eines Audit-Ereignisses abweist. Wenn: er entscheidet und,
  nachdem das Anfügen wieder gelingt, erneut entscheidet. Dann: nennt die erste Antwort eine Fehlerkennung der
  Datenhaltung statt der Zugriffsverweigerung, und der Auftrag bleibt unverändert; die zweite wird mit der
  Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert.
- **Negative (kein anderer Weg):** Gegeben: Ein Principal mit allen Schreibrechten der Objektverwaltung. Wenn: er über
  sie eine Sicherheitssperre aufhebt, Art, Verantwortliche, Vorgesetzte, ein Datum nach LH-FA-48, eine Verknüpfung,
  einen Sperrvermerk, eine Zuordnung eines Principals, den Zustand einer Anfrage oder eine Ausnahme ändert. Dann: wird
  jede Änderung ohne Zustandsänderung abgewiesen und auditiert.

**Out-of-Scope:** Vollständige regulatorische Zertifizierung ohne gesonderte Compliance-Abnahme.

---

#### LH-FA-07 — Schemaversionierung und Kompatibilitätsvergleich

**Beschreibung:** Der aus den registrierten Typen abgeleitete Schema-Snapshot ist unveränderlich versioniert; seine
Versionskennung folgt aus seinem Inhalt, gleiche Typen ergeben dieselbe Version. Eine Auswertung legt sich auf eine
Version fest ([Glossar](#6-glossar): [Snapshot](#glossar-snapshot)). Zusätzlich vergleicht das Framework zwei Snapshots
als Funktion: Der Vergleich klassifiziert den Unterschied als kompatibel (etwa ein neues nullbares Feld) oder
inkompatibel (Änderung des Datentyps, neues Pflichtfeld, engerer Wertebereich, entferntes Feld, geänderte
Pseudonymisierung eines Attributs) und nennt die Liste der Änderungen. Das Framework wendet den Vergleich nicht von sich
aus an: Es weist keine Registrierung wegen einer Änderung ab, migriert keinen Bestand und veröffentlicht keinen Stand;
was mit dem Ergebnis geschieht, ist nicht Gegenstand des Lastenhefts.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Zwei Release-Stände der Typen; der zweite fügt ein neues nullbares Feld hinzu. Wenn: aus
  beiden der Snapshot abgeleitet und beide verglichen werden. Dann: haben sie verschiedene Versionskennungen, der
  Vergleich klassifiziert die Änderung als kompatibel und nennt das neue Feld, und beide Snapshots bleiben
  unverändert.
- **Happy Path (unveränderte Typen):** Gegeben: Ein abgeleiteter Snapshot v1. Wenn: aus denselben Typen erneut
  abgeleitet wird, auch bei einer erneuten Initialisierung des Frameworks. Dann: die Versionskennung ist unverändert,
  und der Vergleich nennt keine Änderung.
- **Boundary:** Gegeben: Ein bisher nullbares Feld ist im zweiten Stand nicht nullbar. Wenn: beide Snapshots verglichen
  werden. Dann: klassifiziert der Vergleich die Änderung als inkompatibel und nennt Typ und Feld; beide Snapshots
  bleiben unverändert.
- **Boundary (Änderungsarten):** Gegeben: Je ein zweiter Stand mit geändertem Datentyp, neuem Pflichtfeld, engerem
  Wertebereich, entferntem Feld bzw. geänderter Pseudonymisierung eines Attributs und ein zweiter Stand mit einem neuen
  nullbaren Feld. Wenn: er jeweils mit dem ersten verglichen wird. Dann: sind die ersten fünf inkompatibel und der
  letzte kompatibel, jeweils mit der Liste der Änderungen.
- **Negative:** Gegeben: Typen eines neuen Release, die gegenüber dem Stand des vorigen Release eine inkompatible
  Änderung enthalten. Wenn: das Framework mit ihnen initialisiert wird. Dann: leitet es den Snapshot ab, und die
  Initialisierung gelingt; es weist die Registrierung nicht wegen der Änderung ab, migriert keinen Bestand und ändert
  die Datenhaltung nicht.

**Out-of-Scope:** Eine Migrationsstrategie und die Migration von Bestand, auch die automatische verlustfreie Migration
beliebiger kundenspezifischer Daten; die Veröffentlichung eines Stands der Typen und das Nachladen in der laufenden
Anwendung; die Ablehnung einer Registrierung gegen einen früheren Stand; die Rücknahme eines Stands.

---

#### LH-FA-08 — Integrationsschnittstellen und Vertragsversionierung

**Beschreibung:** Versionierte APIs und asynchrone Ereignisse ermöglichen technische Adapter ohne Kopplung der Domain an
konkrete Transporttechnologien. Jeder Aufruf trägt den Mandantenkontext, und jedes Ereignis trägt die Mandantenkennung
(LH-FA-36). Die Korrelationskennung, die ein Aufrufer mitgibt, ist eine UUID, solange nichts anderes festgelegt ist.
Bei der Initialisierung kann ausdrücklich eine andere Form festgelegt werden: Zeichen aus `A` bis `Z`, `a` bis `z`,
`0` bis `9`, `.`, `_`, `:` und `-` bis zu einer festgelegten Länge von 36 bis 128 Zeichen. Ein Aufruf mit einer Kennung,
die der geltenden Form nicht entspricht, wird ohne Wirkung abgewiesen. Dass eine Kennung der festgelegten Form keine
Personendaten trägt, auch in Ereignissen, Audit und Protokoll, ist nicht zugesagt; dafür ist verantwortlich, wer die
Form festlegt.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Client sendet einen gültigen v1-Objekt-Command mit Authentifizierung und Korrelations-ID.
  Wenn: die API ihn verarbeitet. Dann: die dokumentierte Antwort enthält stabile Identität und Version; die
  Korrelations-ID wird weitergegeben.
- **Boundary:** Gegeben: Ein v1-Consumer empfängt ein Event mit einem neuen optionalen, kompatiblen Feld. Wenn: er das
  Event verarbeitet. Dann: bekannte Felder bleiben verarbeitbar und die dokumentierte Kompatibilitätsregel gilt.
- **Negative:** Gegeben: Ein Client sendet eine unbekannte Vertragsversion oder eine unzulässige Payload. Wenn: die
  Anfrage eintrifft. Dann: sie wird mit dokumentiertem Fehlercode abgewiesen; keine Mutation erfolgt.
- **Boundary (Korrelationskennung):** Gegeben: Eine Komposition ohne Festlegung und eine, die die andere Form mit der
  Länge 40 festlegt. Wenn: je ein Command mit einer UUID, mit 40 und mit 41 zulässigen Zeichen und mit einem Zeichen
  außerhalb des Vorrats eingeht. Dann: nimmt die erste allein die UUID an, die zweite die UUID und die 40 Zeichen; jeder
  andere Aufruf wird ohne Wirkung abgewiesen.

**Out-of-Scope:** Beliebige nicht versionierte öffentliche Integrationsendpunkte.

---

#### LH-FA-09 — Wiederverwendbares, deploymentunabhängiges Business Logic Framework

**Beschreibung:** Ein eigenständig nutzbarer Kotlin/JVM-Framework-Kern stellt Objektmodell, Metadaten, deklarative
Regeln, Abhängigkeitsanalyse und fachliche Entscheidungen über stabile In-Process-Ports bereit. IAM-spezifische Regeln
und Integrationen sind getrennte Module. Der Kern darf weder ein Kubernetes-Cluster noch einen Netzwerkdienst
voraussetzen. Die Authentisierung mit verifizierten Identitätsnachweisen (LH-FA-56) und die dynamische Policy (LH-FA-58
bis LH-FA-61) sind auch in einer Komposition ohne IAM-Module und ohne verpflichtenden Netzwerkdienst nutzbar, ebenso die
fachdomänenunabhängige Provisionierung (LH-FA-62) für einen unabhängigen Verbraucher; sie ist optional einbindbar, und
der Kern bleibt ohne sie und ohne Netzwerk nutzbar.

Initialisierung: Das Framework besteht aus Bibliotheken und startet nicht selbst. Die Komposition ruft genau eine
Initialisierung auf. Sie prüft die angebundenen Ports und wendet bei jedem Aufruf die Ablage außerhalb der Datenhaltung
einschließlich des Einschränkungsprotokolls an (LH-FA-55 d)); erst danach bedient das Framework Anfragen, nimmt offene
Aufträge wieder auf und beginnt Läufe führender Quellen und zeitgesteuerte Übergänge. Die Einträge einer Fachdomäne zu
ihren Einschränkungen wertet diese selbst aus, auch nach der Initialisierung (LH-FA-62 j)). Ist die Ablage nicht lesbar
oder ein Vermerk darin fehlerhaft (LH-FA-64), scheitert sie. Vorher weist jeder Anwendungsfall ab; ein Fehler der
Initialisierung nennt die Ursache. Die Integrationen für Spring Boot und Micronaut rufen sie selbst auf.

Restore-Angabe: Dass die Datenhaltung zurückgesetzt wurde (LH-QA-08), gibt der Betreiber bei der Initialisierung an.
Allein mit dieser Angabe erfasst das Framework den Restore im Audit (LH-FA-06 d)), schließt offene Wiederöffnungen des
Startzustands (LH-FA-24 h)), schiebt aktivierende und löschende Übergänge auf (LH-FA-48 e)), lässt offene Vorlagen zum
Start von Rezertifizierungskampagnen verfallen (LH-FA-42 h)), nimmt den bestehenden Kampagnen den automatischen Entzug
(LH-FA-42 i)), bestätigt die Vertrauenskonfiguration einschließlich der Sperrstände und die Policy-, Vertrauens- und
Sperrstände und Entscheidungsgenerationen der dynamischen Policy aus der Ablage (LH-FA-57 c), LH-FA-61 j)), setzt die
Sperre externer Freigaben (LH-FA-61 f)) und setzt die Wiederanlaufsperre, die erlaubende Aufträge bis zur Freigabe
zurückhält (LH-FA-55 g)), und sperrt in der fachdomänenunabhängigen Provisionierung die Änderungen nach LH-FA-62 j).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein unabhängiger Kotlin/JVM-Testaufbau ([Glossar](#glossar-testaufbau)) ohne IAM-spezifische
  Abhängigkeiten bindet das Framework als Bibliothek ein und deklariert einen eigenen Objekttyp im Code. Wenn: das
  Framework den Typ registriert, ein deklaratives Regelpaket veröffentlicht wird und eine Regel über den In-Process-Port
  ausgewertet wird. Dann: liefert das Framework ein reproduzierbares Ergebnis, ohne Netzwerkdienst, Kubernetes oder
  Remote-API-Aufruf; die Beispieldomäne enthält keine IAM-spezifischen Abhängigkeiten.
- **Boundary:** Gegeben: Eine Anwendung, die ausschließlich den veröffentlichten Framework-API-Vertrag nutzt. Wenn: eine
  unterstützte kompatible Framework-Version eingesetzt wird. Dann: laufen die dokumentierten Vertrags- und
  Konformitätstests unverändert; inkompatible Änderungen sind über eine neue Hauptversion ausgewiesen.
- **Negative:** Gegeben: Ein Modul des Framework-Kerns importiert IAM-spezifische Klassen oder einen HTTP-, Kubernetes-,
  Datenbank- oder Messaging-Adapter. Wenn: die Architekturprüfung ausgeführt wird. Dann: schlägt der Build mit
  nachvollziehbarer Abhängigkeitsverletzung fehl.
- **Negative (Initialisierung):** Gegeben: Eine Komposition ohne einen verlangten Port und eine, die die Initialisierung
  nicht aufruft. Wenn: die erste initialisiert und in der zweiten ein Anwendungsfall aufgerufen wird. Dann: scheitert
  die Initialisierung mit Nennung des Ports, und der Anwendungsfall wird ohne Zustandsänderung abgewiesen.
- **Boundary (Restore-Angabe):** Gegeben: Eine zweimal auf denselben Stand mit offener Wiederöffnung des Startzustands
  und einem offenen Auftrag, der ein Konto anlegt, zurückgesetzte Datenhaltung. Wenn: einmal mit und einmal ohne Angabe
  zum Restore initialisiert wird. Dann: ist mit der Angabe die Öffnung geschlossen, der Restore im Audit erfasst und der
  Auftrag bis zur Freigabe zurückgehalten (LH-FA-55 g)); ohne sie ist nichts davon geschehen, und die Ablage ist in
  beiden Fällen angewandt.

**Out-of-Scope:** Binärkompatibilität über nicht unterstützte Hauptversionen und ein beliebiges kundenseitiges
Code-Plugin-System.

---

#### LH-FA-10 — Vollwertiger Betrieb im modularen Monolithen

**Beschreibung:** Das Framework ist in einer Anwendung innerhalb eines einzelnen JVM-Prozesses produktiv nutzbar, ohne
Broker, Workflow-Server und Kubernetes; ohne Netzwerk nutzbar ist allein der Kern (§1 c)). Es stellt für Bootstrap,
Konfiguration und Lifecycle dokumentierte Ports bereit. Für persistente Mutationen definiert das Framework verbindliche
Anforderungen an atomare Transaktions- und Outbox-Grenzen und bezieht die Transaktion über einen dokumentierten Port
(Transaktionsadapter), dessen Vertrag diese Grenzen festlegt; ist kein Transaktionsadapter angebunden, scheitert die
Initialisierung (LH-FA-09, fail-closed). Ist kein Messaging-Adapter gebunden, verarbeitet das Framework seine Aufträge
mit lokalen Workern aus einer persistenten Warteschlange und braucht keinen Message Broker; ist ein Messaging-Adapter
gebunden, legt das Framework Aufträge aus den Ereignissen an und dedupliziert sie. Dasselbe gilt für Initialisierung,
dauerhafte Absicht, Worker und Transaktionsgrenzen der fachdomänenunabhängigen Provisionierung (LH-FA-62 g)).

Zustellung ohne Messaging-Adapter: Ohne Messaging-Adapter stellt das Framework Ereignisse nach dem Commit im Prozess
zu, an vor der Initialisierung angemeldete Verbraucher und an wartende Prozessinstanzen, mit derselben Hülle wie über
einen Messaging-Adapter: jedes Ereignis mindestens einmal, ohne zugesagte Reihenfolge und erneut, solange ein
Verbraucher es nicht annimmt, auch nach einem Neustart. Ein Verbraucher, der ein Ereignis dauerhaft nicht annimmt, hält
keine Prozessinstanz auf; jeder gescheiterte Versuch wird gezählt und protokolliert. Voraussetzung ist, dass alle
Instanzen einer Installation dieselben Verbraucher anmelden; die Zustellung an einen neu angemeldeten Verbraucher ist
nicht zugesagt, solange nicht alle Instanzen ihn führen. Nutzt die Installation Prozesse ohne Messaging-Broker, ist
Voraussetzung, dass alle Instanzen den Prozesskern einbinden. Nicht zugesagt ist, dass ein Verbraucher ein Ereignis
erhält, dessen Zustellung abgeschlossen war, bevor er angemeldet wurde.

Mit Messaging-Adapter gibt es diese Zustellung nicht; ein dennoch angemeldeter Verbraucher lässt die Initialisierung
scheitern; ausgenommen ist ein Verbraucher, den die Komposition bei der Initialisierung ausdrücklich erklärt: Er
empfängt über den Messaging-Broker, ohne den Versand zu beeinflussen. Nutzt die Installation einen Messaging-Broker,
stellt auch ein Prozess ohne Messaging-Adapter nicht im Prozess zu. Als nutzend gilt sie, sobald die Initialisierung
eines Prozesses mit Messaging-Adapter erfolgreich abgeschlossen ist; eine gescheiterte oder abgebrochene Initialisierung
ändert daran nichts. Ein Absturz des Prozesses vor der Rücknahme lässt das beim Restore angelegte Merkmal bis zur
Rückkehr bestehen. Endet der Prozess oder die Verbindung zur Datenhaltung während dieses Abschlusses, ist nicht
zugesagt, dass die Installation nicht als nutzend gilt. Eine Rückkehr zur Zustellung im Prozess ist nach Beginn der
Nutzung nicht zugesagt.

Die Anwenderdokumentation beschreibt, wie eine Anwendung ihre Komposition in einem
JVM-Prozess und eine Komposition mit verteilten Adaptern aus Kern, Ports und Adaptern bildet: die einzubindenden
Bausteine, die anzubindenden Ports, die Reihenfolge von Initialisierung und Betrieb sowie die Fehler, die ein fehlender
Port oder eine falsche Reihenfolge erzeugt.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine monolithische Referenzanwendung mit konfiguriertem Persistenzadapter, ihren
  registrierten Typen und veröffentlichtem Regelpaket. Wenn: eine Objektänderung erfolgt, die synchrone Validierung und
  eine nachgelagerte Neuberechnung auslöst. Dann: erfolgen Validierung und Commit atomar; die Neuberechnung wird
  dauerhaft eingeplant und nach Neustart wiederaufgenommen, ohne doppelte fachliche Wirkung.
- **Boundary:** Gegeben: Die Anwendung wird zwischen Commit und Verarbeitung eines persistenten Berechnungsauftrags
  beendet. Wenn: sie erneut gestartet wird. Dann: wird der ausstehende Auftrag wiederaufgenommen, ohne eine doppelte
  wirksame Änderung zu erzeugen.
- **Negative:** Gegeben: Es stehen weder Kubernetes noch ein Messaging-Broker, Temporal oder ein externer
  Framework-Service zur Verfügung. Wenn: die monolithische Referenzanwendung gestartet und die definierten
  Kern-Abnahmetests ausgeführt werden. Dann: darf dies nicht wegen fehlender verteilter Infrastruktur scheitern.
- **Negative (Transaktionsadapter):** Gegeben: Für persistente Mutationen ist kein Transaktionsadapter angebunden. Wenn:
  das Framework initialisiert wird. Dann: scheitert die Initialisierung mit einer eindeutigen Fehlerkennung, bevor es
  eine Anfrage annimmt, und ändert nichts an der Datenhaltung.
- **Negative (gescheiterte Initialisierung mit Messaging-Adapter):** Gegeben: Eine Installation, die keinen Broker
  nutzt, mit einem laufenden Prozess ohne Messaging-Adapter und angemeldetem Verbraucher. Wenn: die erste
  Initialisierung eines Prozesses mit Messaging-Adapter scheitert und danach eine Änderung festgeschrieben wird. Dann:
  stellt der laufende Prozess ihr Ereignis dem Verbraucher zu.
- **Boundary (Dokumentation der Komposition):** Gegeben: Die Anwenderdokumentation des Release. Wenn: ein
  Entwickler/Integrator ohne Kenntnis des Quelltexts nach ihr eine Anwendung in einem JVM-Prozess zusammensetzt. Dann:
  gelingt die Initialisierung mit den dort genannten Ports und Bausteinen; lässt er einen Port weg, nennt sie den
  Fehler, den die Dokumentation für ihn angibt.

**Out-of-Scope:** Garantie, dass ein Connector ohne sein externes Zielsystem funktioniert.

---

#### LH-FA-11 — Fachliche Parität zwischen Kompositionen

**Beschreibung:** Dieselben Typmodule (mit demselben abgeleiteten Snapshot) und Regelpakete müssen ohne fachliche
Anpassung in der Basiskomposition und in jeder weiteren Komposition der Referenzanwendung verwendbar sein. Die
Auswertung verwendet dieselbe versionierte Engine und dieselbe fachliche Semantik. Infrastrukturabhängige Zustellungs-
und Latenzunterschiede sind ausdrücklich zulässig. Die Anforderung gilt für jede weitere Komposition der
Referenzanwendung (siehe [Glossar](#glossar-referenzanwendung)); der Paritätsvergleich zwischen der Basiskomposition und
jeder weiteren Komposition ist in jedem Release Release-Gate.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein fixierter Schema- und Regel-Snapshot sowie identische Anfangsdaten und eine Folge von
  Commands. Wenn: die Konformitätssuite dieselbe Folge in der Basiskomposition und in jeder weiteren Komposition
  ausführt und alle asynchronen Aufträge abgeschlossen sind. Dann: stimmen die kanonisch normalisierten fachlichen
  Objektzustände, Berechnungsresultate und Entscheidungen überein.
- **Boundary:** Gegeben: In einer weiteren Komposition werden Ereignisse wiederholt oder in unterschiedlicher zulässiger
  Reihenfolge zugestellt. Wenn: die Verarbeitung innerhalb des dokumentierten, versionierten Testzeitfensters
  abgeschlossen wird. Dann: stimmt nach vollständiger Verarbeitung das fachliche Endergebnis mit dem der
  Basiskomposition überein; technische Event-IDs und Zeitstempel dürfen abweichen. Wird das Zeitfenster überschritten,
  gilt der Test als fehlgeschlagen, nicht als bestanden.
- **Negative (Lauf fehlt):** Gegeben: Ein Lauf der Konformitätssuite in der Basiskomposition oder in einer weiteren
  Komposition fehlt, ist nicht ausgeführt oder fehlgeschlagen. Wenn: eine Release-Freigabe angefordert wird. Dann: wird
  sie verweigert; ein nicht ausgeführter Lauf wird weder als bestanden gewertet noch stillschweigend übersprungen.
- **Boundary (Snapshot):** Gegeben: Dasselbe Typmodul wird in der Basiskomposition und in jeder weiteren Komposition
  registriert. Wenn: der Snapshot abgeleitet wird. Dann: sind Inhalt und Versionskennung des Snapshots identisch; eine
  Abweichung lässt die Konformitätssuite fehlschlagen.
- **Negative:** Gegeben: Eine Regel liefert in der Basiskomposition und in einer weiteren Komposition unterschiedliche
  fachliche Ergebnisse. Wenn: der gemeinsame Konformitätstest läuft. Dann: schlägt er mit Regelversion, Eingabedaten und
  einem fachlichen Ergebnis-Diff fehl; eine Veröffentlichung des betroffenen Release wird blockiert.

**Out-of-Scope:** Identische Transaktionsgrenzen, Antwortzeiten oder globale ACID-Garantien zwischen der
Basiskomposition und einer weiteren Komposition; ob und wann ein Abbruch durch die Laufzeitgrenze der Regel-Engine
erfolgt (LH-FA-15); er ist nicht Teil des Paritätsvergleichs.

---

#### LH-FA-12 — Zentrale Verwaltung und Nachvollziehbarkeit der Geschäftslogik

**Beschreibung:** Sämtliche kundenspezifischen Geschäftsentscheidungen werden ausschließlich über einen logisch
zentralen, versionierten deklarativen Regelkatalog definiert. Technische Adapter und Connectoren dürfen keine eigenen
kundenspezifischen Geschäftsentscheidungen enthalten. Der Katalog ermöglicht Abhängigkeitsanalyse, Simulation und
Erklärung von Entscheidungen in der Basiskomposition und in jeder weiteren Komposition der Referenzanwendung. „Zentral“
bezeichnet die autoritative Definition und Veröffentlichung, nicht einen verpflichtenden zentralen Netzwerkdienst; das
Framework kann freigegebene Snapshots lokal laden. Zum Katalog gehört je Mandant das
[Berechtigungsmodell](#glossar-berechtigungsmodell) (LH-FA-50), ebenso die Policies der dynamischen Zugriffsentscheidung
mit ihren Kontextbedingungen und Auflagen (LH-FA-58 e), LH-FA-59 c)); sie sind simulierbar, und eine Simulation ist
keine ausführbare Erlaubnis (LH-FA-58 b)). Seine Simulation zeigt vor der Aktivierung für benannte Anfragen die
Entscheidung des Entwurfs und die Abweichung vom aktiven Stand, ohne ihn wirksam zu machen und ohne offenzulegen, was
der Aufrufer nicht lesen darf (LH-FA-51 g)).

Validierungsregeln halten keinen Entzug auf: Keine Validierungsregel eines Regelpakets weist einen Austritt (LH-FA-32,
LH-FA-48), das Ende einer Frist (LH-FA-41, LH-FA-52 f)), den Widerruf eines Zugriffs oder den Entzug in einer
Rezertifizierung (LH-FA-42) ab, weder beim Übergang selbst noch beim dadurch ausgelösten Entfernen, auch nicht, weil ihr
Ergebnis wegen ruhender Beziehungen fehlt oder ihre Auswertung scheitert. Das gilt auch für das Austrittsdatum aus einem
Lauf einer führenden Quelle (LH-FA-45), wenn eine Validierungsregel die übrigen Änderungen desselben Datensatzes
abweist. Von Hand ausgeführte gewöhnliche Schreibvorgänge bleiben geprüft.

Validierungsregeln halten auch kein Zurückschreiben auf: Keine Validierungsregel eines Regelpakets weist das
Zurückschreiben berechneter Werte (LH-FA-03) ab, weder weil sie zutrifft noch weil ihr Ergebnis wegen ruhender
Beziehungen fehlt oder ihre Auswertung scheitert, auch nicht beim Zurückschreiben eines unbestimmten oder bestätigten
Werts (LH-FA-50 l)). Nicht zugesagt ist, dass Validierungsregeln nach einem solchen Entzug oder Zurückschreiben erfüllt
sind.

Eine Validierungsregel liest kein berechnetes Attribut, auch keines eines anderen Objekts; ein Regelpaket mit einer
solchen Regel weist das Framework ab, bevor es wirksam werden kann.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Regel zur Rollenzuweisung ist mit Version und Abhängigkeiten veröffentlicht. Wenn: ein
  berechtigter Anwender eine Teständerung simuliert. Dann: werden betroffene Objekte, die verwendete Regelversion, die
  begründete Entscheidung und die erwarteten Folgeaktionen ausgegeben und über die API abrufbar, ohne produktive Daten
  zu verändern.
- **Boundary:** Gegeben: Während einer laufenden Auswertung wird eine neue Regelversion veröffentlicht. Wenn: die
  Auswertung abgeschlossen wird. Dann: verwendet sie durchgängig den bei Start fixierten Snapshot; neue Auswertungen
  dürfen die neue freigegebene Version verwenden.
- **Boundary (Entzug trotz Validierung):** Gegeben: Eine Validierungsregel, die an Identitäten zutrifft, deren Zugriffe
  aus Anfragen Beziehungen der Identität sind. Wenn: die Identität austritt, ein Zugriff durch Fristende, Widerruf und
  Rezertifizierung endet und jemand eine solche Beziehung von Hand entfernt. Dann: gelingen die ersten vier, und das
  Entfernen von Hand wird abgewiesen.
- **Boundary (Zurückschreiben trotz Validierung):** Gegeben: Ein berechnetes Attribut, an dem eine Bedingung des
  Berechtigungsmodells hängt, und eine Validierungsregel, die am Objekt nach einem Entzug verletzt ist. Wenn: der Entzug
  die Neuberechnung auslöst. Dann: wird der Wert zurückgeschrieben, und das an ihm hängende Recht entfällt.
- **Negative (Validierung auf berechnetem Wert):** Gegeben: Ein Regelpaket, dessen Validierungsregel ein berechnetes
  Attribut liest. Wenn: es übergeben wird. Dann: wird es abgewiesen, und der bisherige Stand bleibt wirksam.
- **Negative:** Gegeben: Ein Connector oder Prozessadapter versucht eine kundenspezifische fachliche Entscheidung
  außerhalb des Katalogs zu implementieren oder ein Regelpaket enthält ausführbaren Kundencode. Wenn: Architektur- bzw.
  Publish-Validierung ausgeführt wird. Dann: wird die unzulässige Erweiterung zurückgewiesen; ein Gate-Test erkennt
  zusätzlich die verbotene Abhängigkeit.

**Out-of-Scope:** Automatisches Verstehen und Migrieren beliebiger bestehender OIM-Skripte.

---

#### LH-FA-13 — Nachvollziehbares Threat Modeling

**Beschreibung:** Für Framework, IAM-/IGA-Anwendung, Basiskomposition und jede weitere Komposition werden schützenswerte
Assets, Datenflüsse, Vertrauensgrenzen, Bedrohungen nach STRIDE, Risiken, Gegenmaßnahmen und Verifikationsnachweise
versioniert dokumentiert. Jede Bedrohung besitzt eine eindeutige ID und einen verantwortlichen Owner; Owner ist der
Security Owner (siehe [Glossar](#glossar-security-owner)). Änderungen an Trust Boundaries, an der Art, wie über
Berechtigungen entschieden wird, an Rule-Operationen oder externen Schnittstellen lösen eine Neubewertung vor Freigabe
aus. Die Mandantengrenze (LH-FA-36) ist eine Vertrauensgrenze dieses Modells.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine neue Connector-Schnittstelle mit Datenfluss und Verantwortlichem. Wenn: die
  Architekturänderung zur Freigabe vorgelegt wird. Dann: existieren ein aktualisiertes Datenflussdiagramm, eine
  STRIDE-Bewertung, Risikoentscheidungen und referenzierte Kontrollen/Tests; offene hohe oder kritische Risiken besitzen
  einen dokumentierten Freigabeentscheid.
- **Boundary:** Gegeben: Eine rein redaktionelle Änderung ohne Einfluss auf Assets, Datenflüsse oder Vertrauensgrenzen.
  Wenn: der Security-Impact-Check durchgeführt wird. Dann: wird „kein Modell-Update erforderlich“ mit Begründung und
  Reviewer dokumentiert, ohne das Modell künstlich zu ändern.
- **Negative:** Gegeben: Eine neue Trust Boundary oder eine Regeloperation mit privilegierter Wirkung ohne
  Threat-Model-Eintrag. Wenn: das Security-Review-Gate läuft. Dann: scheitert die Freigabe mit Verweis auf die fehlende
  Bedrohungsanalyse.

**Out-of-Scope:** Garantie vollständiger Angriffserkennung oder automatische Sicherheitsfreigabe durch ein Tool.

---

#### LH-FA-14 — Integrität und Freigabe deklarativer Regelpakete

**Beschreibung:** Regelpakete werden vor Aktivierung hinsichtlich Syntax, Typen, zulässigen Operatoren, Abhängigkeiten,
Berechtigungen und Integrität geprüft. Erstellung und Freigabe privilegierter Regeländerungen werden getrennt
autorisiert und auditiert. Das Framework akzeptiert nur freigegebene, unveränderliche Pakete mit nachgewiesenem Digest
und autorisierter Herkunft. Der unterschriebene Inhalt nennt die Installation, durch eine vom Betreiber festgelegte
Kennung, und bei einem Paket eines Mandanten diesen Mandanten; nur dort wird er angenommen und aktiviert, auch wenn
derselbe Schlüssel anderswo zugelassen ist. Voraussetzung ist, dass jede Installation eine eigene Kennung trägt. Die
Reihenfolge der Stände vergibt das Framework (LH-FA-50 e)). Aktiviert wird nur ein Stand, der darin nach jedem bisher
aktivierten desselben Pakets steht; wer zu einem früheren Inhalt zurückkehren will, erstellt ihn als neuen Stand mit
neuen Unterschriften. Ein aktiver Stand endet allein durch die Aktivierung eines späteren. Nicht zugesagt ist, dass ein
abgelöster Stand nach einem Restore (LH-QA-08) abgewiesen wird. Wer in einem Mandanten Regelpakete freigeben darf,
verantwortet dessen [Security Officer](#glossar-security-officer). Die zugelassenen Freigabeschlüssel bleiben nach
dieser Anforderung verwaltet und sind keine Vertrauensanker der Identitätsnachweise (LH-FA-57). Die Freigabe nach dieser
Anforderung gilt auch für die Policies, Kontextbedingungen und Auflagen der dynamischen Policy (LH-FA-58 e)); eine
parallele unkontrollierte Policy-Verwaltung gibt es nicht.

Jede Änderung eines Regelpakets, auch eines [Berechtigungsmodells](#glossar-berechtigungsmodell), ist eine privilegierte
Regeländerung. Zur Prüfung eines Berechtigungsmodells vor der Aktivierung gehören seine Prüffälle (LH-FA-50 e)). Bei
jeder privilegierten Regeländerung, auch bei jedem Stand eines Berechtigungsmodells, unterschreiben Ersteller und
Freigebender je mit einem zugelassenen Schlüssel, der ihrem Principal zugeordnet ist. Wer erstellt und wer freigegeben
hat, folgt allein aus den Schlüsseln; eine Angabe im Paket zählt nicht. Beide sind verschiedene Principals und, soweit
ihnen Identitäten zugeordnet sind (LH-FA-24), verschiedene Identitäten und nicht dieselbe Person (LH-FA-06 k)); sonst
wird der Stand nicht aktiviert. Das Audit nennt beide. Für das Berechtigungsmodell der Installation (LH-FA-50 j)) gelten
die Festlegungen dieser Anforderung entsprechend: Seine zugelassenen Freigabeschlüssel erhält das Framework von der
Anwendung, wer freigeben darf, verantwortet der Betreiber, und die Ereignisse gehören zum [Audit der
Installation](#glossar-audit-installation). Identitäten kennt dieses Modell nicht; dort sind Ersteller und Freigebender
verschiedene Principals.

Die zugelassenen Freigabeschlüssel eines Mandanten erhält das Framework von der Anwendung, mit dem Principal, dem jeder
zugeordnet ist. Ein Schlüssel ist höchstens einem Principal zugeordnet (eine Liste, die das verletzt, wird nicht
übernommen), und ein Schlüssel ohne Principal trägt keine Unterschrift einer privilegierten Regeländerung. Jede Änderung
gegenüber dem zuletzt übernommenen Stand erfasst das Framework selbst als Audit-Ereignis, mit den Kennungen der
hinzugefügten, entfernten und geänderten Schlüssel (auch bei geänderter Zuordnung zu einem Principal) und mit dem
ändernden Principal, wenn die Anwendung ihn mitgibt, sonst mit dem Auslöser „System“; diese Angabe prüft das Framework
nicht. Jede Unterschrift wird gegen den übernommenen Stand geprüft. Lässt sich eine Änderung nicht erfassen, wird sie
nicht übernommen, und die betroffene Instanz aktiviert in dem Mandanten kein Paket, bis eine Übernahme gelingt.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein validiertes Regelpaket mit korrektem Digest und den Unterschriften von Ersteller und
  Freigebendem. Wenn: das Framework den Snapshot aktiviert. Dann: wird genau diese Paketversion geladen und ihre
  Herkunft im Audit nachgewiesen.
- **Boundary:** Gegeben: Eine Veröffentlichung findet während einer laufenden Auswertung statt, und beide Paketversionen
  sind freigegeben. Wenn: die Auswertung abgeschlossen wird. Dann: gilt die Snapshot-Bindung gemäß LH-FA-12 (Boundary);
  zusätzlich ist die Herkunft beider Paketversionen im Audit nachweisbar.
- **Boundary (Freigabeschlüssel):** Gegeben: Ein Mandant mit übernommenem Stand der Freigabeschlüssel. Wenn: die
  Anwendung eine geänderte Liste ohne Angabe eines ändernden Principals übergibt und danach dieselbe Liste noch einmal.
  Dann: entsteht genau ein Audit-Ereignis mit dem Auslöser „System“ und den Kennungen der betroffenen Schlüssel.
- **Negative (Freigabeschlüssel):** Gegeben: Die Erfassung der Änderung scheitert. Wenn: die Anwendung die Liste
  übergibt und danach ein Paket des Mandanten aktiviert werden soll. Dann: gilt der frühere Stand weiter, und diese
  Instanz weist die Aktivierung mit einer eindeutigen Fehlerkennung ab.
- **Negative (Unterschriften):** Gegeben: Privilegierte Regeländerungen mit nur einer Unterschrift, mit zwei
  Unterschriften desselben Schlüssels, desselben Principals oder derselben Person, mit einem nicht zugelassenen
  Schlüssel oder einem ohne Principal und eine, deren Ersteller auch als Freigebender unterschreibt, während das Paket
  eine andere Person nennt; dazu eine Schlüsselliste, die einen Schlüssel zwei Principals zuordnet. Wenn: jede Änderung
  aktiviert und die Liste übergeben werden soll. Dann: wird jede mit einer eindeutigen Fehlerkennung abgewiesen und
  auditiert, die Liste wird nicht übernommen, und der bisherige Stand bleibt aktiv.
- **Negative:** Gegeben: Ein Paket wurde nach Freigabe manipuliert, ist nicht freigegeben oder enthält einen nicht
  zugelassenen Operator. Wenn: Laden oder Veröffentlichung versucht wird. Dann: wird es vor jeder fachlichen Wirkung
  abgelehnt, der letzte gültige Snapshot bleibt aktiv und der Vorfall wird auditiert.
- **Negative (früherer Stand):** Gegeben: Ein aktiver Stand eines Pakets und ein früher entgegengenommener. Wenn: der
  frühere erneut aktiviert werden soll, auch mit neu geleisteten Unterschriften. Dann: wird er mit einer eindeutigen
  Fehlerkennung abgewiesen und auditiert, und der aktive bleibt.
- **Negative (anderer Mandant):** Gegeben: Zwei Mandanten A und B, in denen dieselben Freigabeschlüssel zugelassen sind,
  und ein für A unterschriebener Stand eines Berechtigungsmodells und eines Regelpakets. Wenn: jeder in B übergeben und
  aktiviert werden soll, ebenso in der Installation und in einer zweiten Installation mit einem Mandanten A. Dann: wird
  er mit einer eindeutigen Fehlerkennung abgewiesen und auditiert, und dort bleibt jeweils der bisherige Stand aktiv.

**Out-of-Scope:** Kundenseitige Skripte, SQL-Ausführung und beliebige Code-Plugins; ein Anwendungsfall des Frameworks
zum Ändern der zugelassenen Freigabeschlüssel. Weg und Zugriffsprüfung dafür liegen bei der
Anwendung; die Verantwortung beim [Security Officer](#glossar-security-officer) bleibt.

---

#### LH-FA-15 — Durchsetzung von Sicherheitsgrenzen und Missbrauchsschutz

**Beschreibung:** Kritische Objekt-, Rollen- und Provisionierungsoperationen erfordern durchgängig Authentisierung,
kontextbezogene Autorisierung, überprüfbare Service-Identität (in einer Komposition aus mehreren Services) und
Least-Privilege-Rechte. Externe Daten und Connector-Ergebnisse sind unvertrauenswürdig. Die Regel-Engine begrenzt
Rechenaufwand und Datenvolumen; Audit und Telemetrie dürfen keine Secrets offenlegen.

- a) Für jede TLS-Verbindung des Systems entspricht die Voreinstellung den Technischen Richtlinien nach LH-RB-14, soweit
  eine Abweichung nicht im Abgleich nach LH-RB-14 ausgewiesen und vom Security Owner entschieden ist.
- b) Abweichungen von der Voreinstellung sind einstellbar (per Konfiguration oder im Code), global, je Zielsystem oder
  je Verbindung ohne Zielsystem, und tragen eine Begründung. Eine dokumentierte, versionierte Untergrenze lässt sich
  nicht unterschreiten. Jede Abweichung der wirksamen Einstellung von der Voreinstellung erzeugt einen Bericht und ein
  Audit-Ereignis, nie eine stille Lockerung, und kein Client kann die Einstellung zur Laufzeit ändern.
- c) Für die TLS-Verbindungen der Nachweisprofile (LH-FA-56) gelten a) und b), soweit ein Driving Adapter des Frameworks
  sie terminiert; eine Verbindung, die die Anwendung terminiert, regelt LH-FA-56 c). Die Prüfung eines Nachweises ist
  durch dokumentierte, versionierte Grenzen für die Länge des Zertifizierungspfads, die Zahl der Statusabfragen und die
  Größe der Nachweise begrenzt; ein Nachweis, der eine Grenze überschreitet, wird abgewiesen.
- d) Die deterministischen Grenzen nach dem Boundary-Kriterium gelten auch für Kontextbedingungen, Auflagen,
  Pull-Adapter und Zeitgrenzen der dynamischen Policy (LH-FA-58 bis LH-FA-61), in jeder Komposition gleich.
- e) Eine Verbindung zu einem Zielsystem über SSH gilt nur dann als Transportabsicherung, wenn die Gegenstelle vor der
  Anmeldung des Connectors nachweist, dass sie den privaten Schlüssel zu einem öffentlichen Schlüssel besitzt, den der
  Betreiber für dieses Zielsystem vorab hinterlegt hat. Dem gleich steht der Nachweis mit einem gültigen, auf dieses
  Zielsystem ausgestellten Zertifikat einer Stelle, die der Betreiber für dieses Zielsystem vorab hinterlegt hat. Ein
  beim Verbinden erhaltener Schlüssel wird nie von selbst hinterlegt. Diese Prüfung ist nicht abschaltbar, und eine
  Abweichung von ihr ist nicht einstellbar. Für die Verfahren der Verbindung und der Anmeldung gelten a) und b)
  entsprechend; eine Abweichung ist hier nur je Zielsystem einstellbar. Der Connector meldet sich mit einem Schlüssel
  an; die Anmeldung mit einem Passwort ist eine Abweichung nach b).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein autorisierter Request mit gültigem Kontext und freigegebenem Regel-Snapshot. Wenn: eine
  Berechtigungsänderung ausgeführt wird. Dann: wird die Autorisierung vor Mutation und Provisionierung geprüft; die
  Entscheidung ist im getrennten Audit mit korrelierbarer ID nachweisbar.
- **Boundary:** Gegeben: Eine gültige Regel, deren Verbrauch genau auf der dokumentierten, versionierten Grenze für
  Auswertungsschritte, Rekursionstiefe oder Datenvolumen liegt, und eine Regel, die diese Grenze um eins überschreitet
  (etwa durch wiederholtes Verdoppeln eines Textwerts über eine Sammlungs- oder Wiederholungsfunktion). Wenn: sie
  ausgewertet werden. Dann: wird die Auswertung auf der Grenze abgeschlossen; bei Überschreitung der Grenze für
  Schritte, Rekursionstiefe oder Datenvolumen (Eingabe, Zwischen- und Ausgabewerte) bricht die Engine in jeder
  Komposition mit demselben Ergebnis und ohne partielle Mutation ab. Die Laufzeitgrenze ist ein Schutz des Prozesses
  und bricht ebenfalls ohne partielle Mutation ab; ob und wann ein Abbruch durch die Laufzeitgrenze erfolgt, ist nicht
  Teil des Paritätsvergleichs.
- **Negative:** Gegeben: Ein unberechtigter Principal, eine manipulierte Nachricht, ein Replay ohne gültige Idempotenz
  oder ein Connector-Resultat mit unzulässigem Attribut. Wenn: die Operation verarbeitet wird. Dann: wird sie abgelehnt
  beziehungsweise dedupliziert; es entsteht keine unautorisierte Berechtigung und keine Secret-Ausgabe.
- **Boundary (TLS-Abweichung):** Gegeben: Für eine TLS-Verbindung des Systems ist mit Begründung eine Abweichung von der
  Voreinstellung eingestellt (etwa eine kürzere Mindestlänge des Schlüssels im Zertifikat der Gegenstelle), global, für
  ein Zielsystem oder für eine Verbindung ohne Zielsystem. Wenn: das Framework initialisiert und die Verbindungen
  aufgebaut werden. Dann: gilt die Abweichung nur im eingestellten Bereich, die übrigen Verbindungen behalten ihre
  Einstellung, Bericht und Audit-Ereignis weisen sie mit ihrer Begründung aus, und die übrige Prüfung des Zertifikats
  bleibt aktiv.
- **Negative (TLS-Abweichung):** Gegeben: Eine Einstellung unter der dokumentierten Untergrenze, eine Abweichung ohne
  Begründung, oder ein Client versucht, die Einstellung zur Laufzeit zu ändern. Wenn: das Framework initialisiert wird
  bzw. die Änderung eintrifft. Dann: scheitert die Initialisierung mit einer eindeutigen Fehlerkennung bzw. weist die
  Änderung ab; die wirksame Einstellung bleibt unverändert.
- **Boundary (SSH, Wechsel des Schlüssels):** Gegeben: Für ein Zielsystem sind zwei Schlüssel der Gegenstelle
  hinterlegt, für ein zweites Zielsystem ein anderer. Wenn: sich das erste mit einem seiner beiden Schlüssel ausweist
  und das zweite mit einem Schlüssel des ersten. Dann: wird die Verbindung zum ersten aufgebaut und die zum zweiten
  nicht. Hat der Betreiber einen der beiden Schlüssel entfernt, wird eine neue Verbindung mit ihm abgewiesen.
- **Boundary (SSH-Abweichung):** Gegeben: Für ein Zielsystem ist mit Begründung ein Verfahren zugelassen, das nicht zur
  Voreinstellung gehört, oder die Anmeldung mit einem Passwort. Wenn: das Framework initialisiert und die Verbindungen
  aufgebaut werden. Dann: gilt die Abweichung nur für dieses Zielsystem, Bericht und Audit-Ereignis weisen sie mit
  ihrer Begründung aus, und die Prüfung der Gegenstelle bleibt unverändert.
- **Negative (SSH):** Gegeben: Für das Zielsystem ist weder ein Schlüssel noch eine Stelle hinterlegt, die Gegenstelle
  weist einen anderen Schlüssel nach, ihr Zertifikat ist abgelaufen oder auf ein anderes Zielsystem ausgestellt, oder
  sie bietet nur nicht zugelassene Verfahren an. Wenn: ein Auftrag ausgeführt wird. Dann: bricht die Verbindung vor der
  Anmeldung ab, die Gegenstelle hat keine Zugangsdaten erhalten, der angebotene Schlüssel ist nicht hinterlegt, und der
  Auftrag gilt nicht als erfolgreich, und das Scheitern wird gemeldet.

**Out-of-Scope:** Vollständige Kompromittierungssicherheit innerhalb einer gemeinsamen JVM; Modulgrenzen des Builds sind
keine Sandbox.

---

#### LH-FA-16 — Modulare Maven-Publikation und BOM

**Beschreibung:** Das generische Kotlin/JVM Business Logic Framework und die IAM-/IGA-Module werden als versionierte
Maven-Artefakte mit expliziten öffentlichen APIs und importierbaren BOMs ausgeliefert. Der Kern bleibt ohne Kubernetes,
Kafka, NATS, Spring, Micronaut oder Netzwerk nutzbar; eine Komposition liefert das Framework nicht.

- a) Jedes Release veröffentlicht alle Artefakte: den BLF-Kern, die IAM-/IGA-Module, die Adapter für Persistenz
  (PostgreSQL), OIDC, OpenTelemetry, Messaging (Kafka und NATS) und Prozess (Temporal), die Integrationen für Spring
  Boot und Micronaut, die Adapter der führenden Quellen (CSV-Datei, LH-FA-45; SAP SuccessFactors, LH-FA-53), den Adapter
  der Ablage außerhalb der wiederherzustellenden Datenhaltung (PostgreSQL, LH-FA-02), die Connectoren aller
  Provisionierungsziele (LH-FA-05 f)), die fachdomänenunabhängige Provisionierung (LH-FA-62), die Umsetzung der Policy
  (LH-FA-50), das Testkit und die BOMs; jedes Artefakt außer einem BOM ist im BOM seines Teils (BLF oder IAM, LH-FA-17)
  verwaltet und trägt SBOM bzw. Metadaten-Nachweis (LH-FA-18) und Provenienz (LH-FA-19); jeder Adapter, jeder Connector
  und die Umsetzung der Policy bestehen ihre Contract-Tests (LH-FA-21, LH-QA-20).
- b) Adapter, Connectoren, die fachdomänenunabhängige Provisionierung, die Umsetzung der Policy und das Testkit sind für
  den Anwender optionale Abhängigkeiten: Keiner dieser Bausteine ist Pflichtabhängigkeit des Kerns, und keiner ist
  bevorzugt: Die Ports sind produktneutral, das Framework ist auch ohne jede Integration nutzbar (LH-FA-09), und weitere
  Adapter und Integrationen können hinzukommen.
- c) Zuschnitt, Zahl und Namen der Funktionsartefakte sind eine technische Festlegung des Projekts; das Lastenheft
  schreibt keine Anzahl vor. Koordinaten und Veröffentlichungsweg legt LH-RB-13 fest.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein externes Gradle-Kotlin-DSL-Projekt und ein externes Maven-Projekt, die die BOMs einer
  veröffentlichten Version importieren. Wenn: beide Projekte die Artefakte des Kerns und der IAM-/IGA-Module, jeden
  Adapter, jeden Connector, die Umsetzung der Policy und das Testkit ohne Einzelversionen auflösen. Dann: stammen alle
  Artefaktversionen aus den BOMs, der Testaufbau kompiliert und der Smoke-Test in einem JVM-Prozess läuft ohne verteilte
  Infrastruktur.
- **Boundary:** Gegeben: Ein Testaufbau, der nur den Kern und den Persistenzadapter einbindet. Wenn: sein
  Abhängigkeitsbaum aufgelöst wird. Dann: enthält er keinen weiteren Adapter, keinen Connector, nicht die Umsetzung der
  Policy und kein Testkit; die BOMs verwalten ausschließlich im selben Release publizierte und validierte Artefakte
  dieses Projekts.
- **Negative:** Gegeben: Ein fehlendes Artefakt nach a), ein fehlender BOM-Eintrag, eine nicht existierende publizierte
  Version, ein zirkulärer Modulbezug oder eine direkte Abhängigkeit des Framework-Kerns von Spring, Micronaut, Kafka,
  NATS oder Kubernetes. Wenn: die Release-Prüfung läuft. Dann: scheitert die Veröffentlichung mit einer eindeutigen
  Diagnose.

**Out-of-Scope:** Adapter und Connectoren über die in a) genannten hinaus, deren Aufnahme eine Änderung des Lastenhefts
braucht; Verwaltung aller Drittanbieter-Abhängigkeiten der Kundenanwendung.

---

#### LH-FA-17 — Kompatibilität und reproduzierbare Framework-Releases

**Beschreibung:** Öffentliche JVM-/Kotlin-APIs, Maven-POMs und BOM werden als gemeinsam getesteter Release-Train mit
einheitlicher Framework-Version veröffentlicht. Kompatibilitätsprüfungen erkennen unerlaubte Binär-/API-Brüche; externe
Verbraucherprojekte validieren Maven- und Gradle-Integration. Veröffentlichte Versionen werden nicht nachträglich
überschrieben. Die Versionierung folgt SemVer 2.0: Vor 1.0 dürfen Minor-Versionen brechende Änderungen enthalten, sofern
sie dokumentiert sind; ab 1.0 blockiert das API-Diff-Gate jeden Bruch in einer Minor- oder Patch-Version. BLF und IAM
werden getrennt versioniert, und das IAM-BOM nennt die kompatible BLF-Versionsspanne. Die fachdomänenunabhängige
Provisionierung (LH-FA-62) gehört zum BLF; die Kompatibilität der IAM-Provisionierung zu ihr und die Migration ihrer API
fallen unter diese Prüfungen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Release-Kandidat mit identischer Version aller enthaltenen BLF-Artefakte. Wenn: API-,
  Metadaten-, Dependency-, Gradle-/Maven-Consumer- und Kompositions-Conformance-Gates bestehen. Dann: werden Artefakte,
  BOM und Provenienz unter unveränderlichen Koordinaten veröffentlicht.
- **Boundary:** Gegeben: Ein bewusst inkompatibles API-Release, dessen Versionsanhebung genau der nach der
  Versionierungspolitik geforderten entspricht, und eine Migrationsnotiz. Wenn: das Release-Gate läuft. Dann: ist die
  Veröffentlichung nur nach ausdrücklicher gemeinsamer Freigabe durch Release-Manager und Security Owner zulässig,
  nachgewiesen durch je eine Signatur für beide Rollen (LH-QA-18 d)), im Zwei-Personen-Betrieb von zwei verschiedenen
  Personen (LH-QA-18 f)); ohne diese Freigabe oder ohne Migrationsnotiz wird sie blockiert; bleibt die Versionsanhebung
  unter der geforderten, wird sie blockiert; eine neue Version ersetzt keine bereits veröffentlichte Version.
- **Boundary (vor 1.0):** Gegeben: Ein Release mit einer Version unter 1.0, der in der Minor-Version einen
  dokumentierten Bruch enthält, und ein Release, der denselben Bruch in einer Patch-Version enthält. Wenn: das
  Release-Gate läuft. Dann: ist der erste nach der gemeinsamen Freigabe des vorangehenden Kriteriums zulässig und wird
  ohne sie oder ohne Migrationsnotiz blockiert, der zweite wird blockiert; ab 1.0 werden beide blockiert.
- **Boundary (Betriebsart):** Gegeben: Eine gemeinsame Freigabe, deren beide Signaturen von derselben Person stammen.
  Wenn: das Release-Gate läuft. Dann: wird die Veröffentlichung im Zwei-Personen-Betrieb blockiert; im
  Ein-Personen-Betrieb ist sie zulässig, und der Release-Nachweis weist die Selbstfreigabe aus (LH-QA-18 f)).
- **Negative:** Gegeben: Ein unerlaubter Binärbruch, fehlende POM-Transitivität, ein verwaister BOM-Eintrag oder eine
  Komposition mit abweichender Engine-Version. Wenn: der Release-Gate läuft. Dann: wird die Veröffentlichung blockiert.

**Out-of-Scope:** Garantie vollständiger Drittanbieter-Kompatibilität allein durch ein Maven BOM.

---

#### LH-FA-18 — SBOM pro veröffentlichtem Framework-Artefakt und Release

**Beschreibung:** Jede tatsächlich veröffentlichte Framework-Bibliothek wird mit einer maschinenlesbaren, auf genau den
Build bezogenen SBOM ausgeliefert; zusätzlich entsteht eine aggregierte Release-SBOM. Die SBOM
beschreibt aufgelöste Komponenten, Versionen, Dependency-Beziehungen, Herkunft soweit ermittelbar und den Bezug zum
veröffentlichten Artefakt. Sie ist kein Ersatz für eine kundenspezifische Anwendungs-/Container-SBOM.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein erfolgreich gebautes und zur Veröffentlichung vorgesehenes JAR. Wenn: der Release-Prozess
  läuft. Dann: werden eine schema-valide, eindeutig auf das JAR und seine Prüfsumme bezogene Artefakt-SBOM sowie eine
  aggregierte Release-SBOM erzeugt und zusammen mit dem Release archiviert.
- **Boundary:** Gegeben: Nicht veröffentlichte Build-Module und rein deklarative Maven-BOM-POMs. Wenn: die
  SBOM-Erzeugung läuft. Dann: werden sie nicht fälschlich als ausführbare JARs behandelt; für POM-/BOM-Artefakte wird
  ein Metadaten-Nachweis erstellt und mit dem Release archiviert, der Koordinaten, Prüfsumme der Datei, bei einem BOM
  die Liste der verwalteten Artefaktversionen und den Signaturnachweis nach LH-FA-19 enthält. Die aggregierte
  Release-SBOM erfasst jedes veröffentlichte Artefakt des Release (LH-FA-16 a)) und führt keine nicht veröffentlichten
  Artefakte.
- **Negative:** Gegeben: Eine erforderliche SBOM fehlt, ist formal ungültig, enthält unaufgelöste Komponenten ohne
  dokumentierte Ausnahme oder trägt einen unpassenden Artefakt-Digest. Wenn: die Release-Prüfung läuft. Dann: wird die
  Veröffentlichung blockiert.

**Out-of-Scope:** SBOM einer Anwendung, die das Framework einbettet, Containerimages oder Infrastruktur, sofern diese
nicht selbst Teil eines vom Projekt veröffentlichten Release-Artefakts sind.

---

#### LH-FA-19 — Software-Supply-Chain-Prüfung und nachvollziehbare Release-Herkunft

**Beschreibung:** Der Release-Prozess prüft veröffentlichte Abhängigkeiten auf bekannte Schwachstellen und
Lizenzkonflikte, archiviert Ergebnisse und genehmigte befristete Ausnahmen und verknüpft SBOM, Artefakt-Digest,
Build-Provenance und Signaturnachweis. Ein Schwachstellenbefund darf nicht allein anhand eines Scores ohne dokumentierte
Policyentscheidung freigegeben werden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Release mit reproduzierbarer Build-Identität. Wenn: der Release-Prozess abgeschlossen
  ist. Dann: sind SBOM, Prüfsummen, Scanbericht, Lizenzbericht und verifizierbare Herkunfts-/Signaturnachweise vorhanden
  und die Anforderungen von LH-QA-18 sind erfüllt.
- **Boundary:** Gegeben: Eine nicht ausnutzbare oder falsch zugeordnete Schwachstelle. Wenn: sie im Release-Prozess
  behandelt wird. Dann: ist das nur über eine nachweisbare, befristete und autorisierte Ausnahme mit Begründung und
  Ablaufdatum möglich.
- **Boundary (ohne Korrektur, ohne Bewertung, ungeklärt):** Gegeben: Eine Schwachstelle mit CVSS-3.1-Basiswert ab 7,0
  ohne verfügbare Korrektur, eine ohne CVSS-3.1-Basiswert und eine zur Klärung markierte Lizenz. Wenn: das Release-Gate
  läuft. Dann: blockiert jede, bis eine Ausnahme nach LH-QA-18 a) sie freigibt; die ohne Basiswert ist auch freigegeben,
  sobald ein CVSS-3.1-Basiswert unter 4,0 für sie vorliegt. Eine andere Form der Freigabe gibt es nicht.
- **Negative:** Gegeben: Fehlende Provenance, ungültige Signatur, unzulässige Lizenz oder ein nicht genehmigter
  Policy-Verstoß. Wenn: das Release-Gate läuft. Dann: schlägt es fehl; es wird nichts publiziert.
- **Negative (Genehmigung):** Gegeben: Eine Ausnahme ohne Signatur, mit der Signatur eines anderen als des Security
  Owners, auch der des Build-Workflows, nach der Unterschrift verändert oder im Zwei-Personen-Betrieb (LH-QA-18 f)) von
  der antragstellenden Person selbst genehmigt. Wenn: das Release-Gate läuft. Dann: gibt sie nichts frei.
- **Boundary (Ein-Personen-Betrieb):** Gegeben: Der Ein-Personen-Betrieb nach LH-QA-18 f) und eine von der
  antragstellenden Person selbst genehmigte, im Übrigen gültige Ausnahme. Wenn: das Release-Gate läuft. Dann: gibt sie
  frei, und der Release-Nachweis weist die Betriebsart und die Selbstfreigabe aus.
- **Negative (Advisory-Daten):** Gegeben: Advisory- oder Lizenzdaten, die seit ihrem Bezug verändert wurden, deren
  Herkunft nicht nachgewiesen ist oder in denen eine benannte Quelle fehlt oder leer ist. Wenn: das Release-Gate läuft.
  Dann: schlägt es fehl; es wird nichts publiziert.

**Out-of-Scope:** Zusicherung der Abwesenheit unbekannter Schwachstellen oder Garantie vollständiger Reproduzierbarkeit
auf beliebiger Kundeninfrastruktur; Richtigkeit, Vollständigkeit und Aktualität der Daten, die die Quellen der
Advisories selbst liefern.

---

#### LH-FA-20 — Durchsetzbare Architektur- und SOLID-Regeln

**Beschreibung:** Das generische Kotlin/JVM-Framework setzt SOLID über dokumentierte Verantwortlichkeiten, explizite
Ports, kontrollierte Modulabhängigkeiten, gemeinsame Adapterverträge und verbindliche Architektur-Reviews durch. Die
zentrale deklarative Geschäftslogik darf nicht in Adaptern, Controllern oder Connectoren dupliziert werden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine neue Adapterimplementierung für einen Port. Wenn: sie gegen denselben Port-Contract
  wie die bestehenden Adapter geprüft wird. Dann: erfüllt sie die fachlichen Invarianten der Basiskomposition und
  jeder weiteren Komposition der Referenzanwendung; Architektur- und Contract-Gates bestehen.
- **Boundary:** Gegeben: Eine Klasse überschreitet den dokumentierten, versionierten statischen Komplexitätsschwellwert
  und besitzt eine begründete, befristete Ausnahme. Wenn: das CI-Gate läuft. Dann: akzeptiert es die Überschreitung nur
  mit Regel-ID, Owner, Begründung, Geltungsbereich und Ablaufdatum der Ausnahme; ein fachliches Review bleibt
  erforderlich.
- **Negative:** Gegeben: Ein Kernmodul importiert Spring, Micronaut, Kafka, NATS oder JPA, oder ein Connector führt
  kundenspezifische Berechtigungsentscheidungen aus. Wenn: das Architektur-Gate läuft. Dann: schlägt es mit
  identifizierbarer Regelverletzung fehl.

**Out-of-Scope:** Vollständiger maschineller Beweis aller SOLID-Prinzipien.

---

#### LH-FA-21 — Port-Contracts und API-Kompatibilität

**Beschreibung:** Jeder austauschbare Driven Adapter erfüllt einen versionierten Port-Vertrag mit Vorbedingungen,
Nachbedingungen, Fehlern, Transaktions- und Idempotenzsemantik. Öffentliche Maven-APIs werden auf Binärkompatibilität
geprüft; inkompatible Änderungen benötigen eine explizite Versionsentscheidung. Jeder Port, Driving wie Driven, ist
öffentlich, dokumentiert und versioniert, und seine Vertragsfälle liegen als Testkit vor, sodass ein Anwender einen
eigenen Adapter schreiben und seine Konformität nachweisen kann, ohne ein internes Paket des Frameworks zu nutzen. Die
Anwenderdokumentation beschreibt, wie. Die Vertragsfälle der Ports enthalten Fälle zur Mandantenisolation, soweit der
Port mandantengebundene Daten trägt (LH-FA-36). Der Port der Ablage (LH-FA-02) trägt auch die Einträge des
Einschränkungsprotokolls (LH-FA-55); für eigene Ablage-Adapter ist das eine inkompatible Änderung nach LH-FA-17.
Öffentlich und versioniert sind auch die Verträge der Authentisierung und der Evidenz der Nachweisprofile (LH-FA-56,
LH-FA-57) und die generischen Policy-, Kontext- und Enforcement-Verträge der dynamischen Policy (LH-FA-58 bis LH-FA-61),
mit Testkit; die bestehende Konformität bleibt erhalten.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Zwei Implementierungen desselben Ports und ein kompatibler Release-Kandidat. Wenn: dieselben
  Contract-Fixtures und der API-Diff laufen. Dann: bestehen beide Implementierungen die identischen Fixtures und der
  API-Diff meldet keinen Bruch.
- **Boundary:** Gegeben: Eine bewusst inkompatible API-Änderung mit dokumentiertem Breaking-Change-Entscheid, getroffen
  von Release-Manager und Security Owner gemeinsam (Betriebsart: LH-QA-18 f)), und mit Versionsanhebung genau auf der
  geforderten Höhe. Wenn: der
  Release freigegeben werden soll. Dann: ist die Freigabe zulässig; fehlt der Entscheid oder liegt die Anhebung unter
  der geforderten, blockiert das Gate.
- **Boundary (eigener Adapter):** Gegeben: Ein Anwender schreibt nach der Anwenderdokumentation und ohne Kenntnis des
  Quelltexts einen Driven Adapter für einen Driven Port und einen Driving Adapter für einen Driving Port. Wenn: er die
  Vertragsfälle des Testkits gegen sie laufen lässt. Dann: bestehen sie bei Erfüllung des Vertrags und schlagen bei
  einer Verletzung fehl; beide Adapter kommen mit öffentlichen APIs des Frameworks aus.
- **Negative:** Gegeben: Eine Adapterimplementierung verletzt die vereinbarte Fehler- oder Idempotenzsemantik, oder
  ein Release enthält einen nicht freigegebenen ABI-Bruch, oder ein Port ist nur über ein internes Paket erreichbar.
  Wenn: Contract-Test bzw. Release-Gate laufen. Dann: blockiert das Gate.

**Out-of-Scope:** Erzwingen identischer technischer Latenzen oder interner Algorithmen der Adapter.

---

#### LH-FA-24 — Providerneutrale Authentisierung

**Beschreibung:** Aufrufer werden über verifizierte Identitätsnachweise authentisiert, ohne die Anwendungsfälle an einen
bestimmten Identity Provider zu koppeln: OIDC-Access-Tokens (Pflichtprofil), X.509-Client-Authentisierung mit mTLS,
SPIFFE X.509-SVID und SPIFFE JWT-SVID (LH-FA-56). Der Anwendungsfall erhält einen providerneutralen Sicherheitskontext
mit den verifizierten Merkmalen nach LH-FA-56 e). Der Mandantenkontext des Aufrufs gehört zum Sicherheitskontext
(LH-FA-36). Welcher [Principal](#glossar-principal) welche Identität ist, führt das Framework selbst (a) bis h), j));
die Angabe trägt die [Vier-Augen-Regel](#glossar-vier-augen-regel) der Governance (LH-FA-38 bis LH-FA-40, LH-FA-42) und
bei LH-FA-45 bis LH-FA-49. Die Zuordnung gilt für jedes Nachweisprofil; kein Profil und keine Kombination von Nachweisen
umgeht sie (LH-FA-56 d), g)). Externe Enforcement Points und Quellen von Sicherheitsinformationen werden nach dieser
Anforderung authentisiert; ihre Autorisierung und ihre Bindung an Mandant und Verwaltungsbereich regeln LH-FA-60 a) und
LH-FA-61 c), und Authentisierung allein autorisiert keine Aussage (LH-FA-60 g)).

- a) Ein Principal ist durch Aussteller und Kennung bestimmt. Je Mandant ordnet das Framework ihm höchstens eine
  Identität dieses Mandanten zu ([Zuordnung eines Principals](#glossar-zuordnung-principal)); eine Identität kann
  mehrere Principals haben. Die Zuordnungen gehören dem Mandanten (LH-FA-36).
- b) Zuordnen, Ändern und Lösen sind berechtigt (Deny-by-default, LH-FA-06) und auditiert, nur mit Kennungen. Niemand
  ändert die Zuordnung des eigenen Principals, und niemand ordnet einen Principal einer Identität der eigenen Person zu
  oder löst eine solche Zuordnung (LH-FA-06 k)). Wann zusätzlich eine zweite Person zustimmen muss, regeln f) bis h).
- c) Ist dem Principal eine Identität zugeordnet, gehört sie zum Sicherheitskontext. Maßgeblich ist die Zuordnung: Ob
  und woher ein Driving Adapter eine Angabe zur Identität nimmt, bestimmt der Adapter; nennt der Sicherheitskontext eine
  Identität, die von der Zuordnung abweicht, auch bei einem Principal ohne Zuordnung, wird der Aufruf mit einer
  eindeutigen Fehlerkennung abgewiesen. Wo eine Anforderung die Identität des Sicherheitskontexts nennt, ist die
  zugeordnete gemeint.
- d) Wird die Identität gelöscht (LH-FA-02), besteht die Zuordnung als Verweis auf eine nicht vorhandene Identität fort,
  bis ein berechtigter Principal sie löst; Aussteller und Kennung hält sie dann weder im Klartext noch rückrechenbar.
  Eine offene Anforderung nach f), die diese Identität betrifft, entfällt als Ganzes. Nach einem Restore (LH-QA-08)
  gelten die Zuordnungen des Sicherungsstands mit den danach gelösten und geänderten aus dem Einschränkungsprotokoll:
  Eine gelöste bleibt gelöst, eine geänderte ist von der bisherigen Identität gelöst; eine danach neu entstandene
  Zuordnung und das Ziel einer Änderung gehen verloren. Eine wiederhergestellte Zuordnung trägt nach einem Restore keine
  Änderung, die ein Recht herstellt, vor der autorisierten Auflösung der Sperre nach LH-FA-62 j), in den IAM-Modulen der
  Wiederanlaufsperre nach LH-FA-55 (LH-FA-62 l)).
- e) Eine Zuordnung, die keine Zustimmung braucht (g), h)), verlangt keine Identität des Zuordnenden. In einem neuen
  Mandanten kann ein Principal ohne Identität, dem die Policy das erlaubt (bei der ausgelieferten über eine Berechtigung
  seines Sicherheitskontexts, LH-FA-50 e)), die ersten Identitäten anlegen und ihnen andere Principals zuordnen. Die
  Anwenderdokumentation beschreibt diesen Start.
- f) Zustimmung einer zweiten Person: Außerhalb des Startzustands (g), h)) braucht jedes Zuordnen, Ändern und Lösen sie.
  Anfordern und Zustimmen sind dann entscheidende Handlungen (LH-FA-06 j)), jedes mit Berechtigung (Deny-by-default,
  LH-FA-06). Anfordernder und Zustimmender sind verschiedene Identitäten und nicht dieselbe Person; keiner von beiden
  gehört zur Person einer betroffenen Identität (die, der zugeordnet wird, und die, von der gelöst wird), und keiner
  ordnet den eigenen Principal zu (LH-FA-06 k)). Eine Anforderung kann eine Liste von höchstens 100 Zuordnungen
  umfassen, eine längere wird abgewiesen; eine Zustimmung gilt dann der ganzen Liste. Die Bedingungen gelten für jeden
  Eintrag; ist einer unzulässig, ändert sich nichts. Bis zur Zustimmung ändert sich nichts; sie gilt genau der
  angeforderten Änderung. Beide Schritte sind auditiert, jede Zuordnung einzeln. Eine offene Anforderung kann der
  Anfordernde zurückziehen und ein Principal ablehnen, der ihr zustimmen dürfte; das Ablehnen ist eine entscheidende
  Handlung. Sie verfällt nach der Antragsfrist (LH-FA-39 e)) und entfällt, wenn der Anfordernde in die Sicherheitssperre
  wechselt. Alle diese Ausgänge sind endgültig und auditiert, die zeitgesteuerten mit dem Auslöser „System“.
- g) Startzustand: Ein neuer Mandant ist im Startzustand; in ihm braucht es die Zustimmung nach f) nicht, b) gilt auch
  dann. Er endet, sobald im Mandanten zwei verschiedene Personen eine Zuordnung haben oder hatten, auch nacheinander;
  Lösen, Austritt oder Löschen zählen eine Person nicht heraus. Er kehrt nicht von selbst wieder, auch nicht durch einen
  Wechsel der Verantwortlichen; öffnen kann ihn nur der Betreiber (h)). Ein Restore auf einen Stand vor seinem Ende
  stellt ihn wieder her.
- h) Wiederöffnen des Startzustands: Allein der Betreiber kann den Startzustand eines Mandanten befristet wieder öffnen,
  außerhalb der Mandantenkonfiguration; kein Principal und keine Erlaubnis der Policy bewirkt das. Er übergibt die
  Öffnung im laufenden Betrieb, ohne Neustart, und kann sie ebenso vorzeitig schließen; beides gilt für alle Instanzen.
  Den Anlass prüft das Framework nicht. Die Öffnung nennt den Mandanten und als Zeitpunkt ihr Ende, höchstens 24 Stunden
  nach dem Übernehmen; nach diesem Zeitpunkt wirkt sie nicht, auch nicht nach Neustart oder Restore, und nach dem
  Schließen nicht, auch nicht nach einem Neustart; ein Restore, den der Betreiber bei der Initialisierung angibt
  (LH-FA-09), schließt sie. Das Framework erfasst sie samt Ende und das Schließen im Audit des Mandanten, ohne die
  Erfassung der Öffnung wirkt sie nicht, und kennzeichnet dort jede während der Öffnung ohne Zustimmung wirksame
  Zuordnung. b) gilt auch dann. Voraussetzung ist ein Principal, dem die Policy das Zuordnen erlaubt; die
  Anwenderdokumentation beschreibt, wie es ihn notfalls ohne Identität (e)) oder nach dem Aktivieren eines neuen Stands
  (LH-FA-50 e)) gibt. Zuordnungen aus dem Startzustand, auch dem wieder geöffneten, bestehen danach fort; nicht zugesagt
  ist, dass die Vier-Augen-Regeln gegen Zuordnungen schützen, die dort eine Person allein angelegt hat. Voraussetzung
  ist ebenso, dass der Weg zum Öffnen, der in der Anwendung liegt, dort abgesichert ist; die Anwenderdokumentation
  beschreibt, wie. Geht die Erfassung einer Öffnung bei einem Restore verloren, gilt ihre erneute Übergabe als neu. Nach
  einem Restore ohne diese Angabe wirkt eine im wiederhergestellten Stand offene Öffnung bis zu ihrem Ende, auch eine
  inzwischen geschlossene.
- i) Länge der Signaturschlüssel: In der Voreinstellung nimmt das Framework kein Token an, dessen RSA-Signaturschlüssel
  weniger als 3000 Bit hat. Je Aussteller ist diese Mindestlänge ausdrücklich und mit Begründung auf 2048 bis 4096 Bit
  einstellbar, nie darunter. Eine Abweichung von 3000 Bit gilt allein für diesen Aussteller, steht im Bericht der
  Initialisierung und erzeugt ein Audit-Ereignis, und kein Client kann sie zur Laufzeit ändern. Sie wirkt nie still:
  Solange sie nicht so erfasst ist, nimmt das Framework kein Token dieses Ausstellers an. Ein Wert außerhalb dieses
  Bereichs und eine Abweichung ohne Begründung werden bei der Initialisierung abgewiesen. Die Untergrenze gilt in jedem
  Nachweisprofil für jeden Schlüssel, dessen Signatur geprüft wird (LH-FA-56 i)).
- j) Abfrage: Ein berechtigter Principal (Deny-by-default, LH-FA-06) liest die Zuordnungen seines Mandanten, je
  Identität ihre Principals und je Principal seine Identität, mit Aussteller und Kennung; nur Daten des Mandanten des
  Aufrufs (LH-FA-36). Eine Zuordnung zu einer gelöschten Identität erscheint ohne Aussteller und Kennung (d)). Lesen
  ändert nichts.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein gültiges OIDC-Access-Token. Wenn: es geprüft wird. Dann: wird es als providerneutraler
  Sicherheitskontext an einen autorisierten Anwendungsfall übergeben.
- **Boundary:** Gegeben: Eine Schlüsselrotation, eine Uhrzeitabweichung innerhalb der dokumentierten, versionierten
  Toleranz oder ein ablaufendes Token. Wenn: das Token geprüft wird. Dann: folgt das Ergebnis der dokumentierten
  Toleranz- und Rotationsregel; eine Uhrzeitabweichung innerhalb der Toleranz führt nicht zur Abweisung, ein
  abgelaufenes Token außerhalb der Toleranz wird abgewiesen.
- **Boundary (Identität des Principals):** Gegeben: Zwei gültige Aufrufe, der eine von einem Principal mit zugeordneter
  Identität, dessen Token sie nicht nennt, der andere von einem Dienst ohne Zuordnung. Wenn: sie geprüft werden. Dann:
  nennt der Sicherheitskontext des ersten diese Identität und der des zweiten keine; beide werden an einen autorisierten
  Anwendungsfall übergeben.
- **Negative:** Gegeben: Falscher Issuer oder falsche Audience, ungültige Signatur, abgelaufenes Token oder ID-Token
  statt Access-Token. Wenn: die Anfrage eintrifft. Dann: wird sie abgewiesen, bevor eine Mutation erfolgt.
- **Negative (kurzer Signaturschlüssel):** Gegeben: Ein Aussteller ohne Absenkung. Wenn: ein sonst gültiges Token
  eintrifft, das mit einem RSA-Schlüssel von 2048 Bit signiert ist. Dann: wird es abgewiesen, bevor eine Mutation
  erfolgt.
- **Boundary (abgesenkte Mindestlänge):** Gegeben: Zwei Aussteller mit RSA-Schlüsseln von 2048 Bit, nur beim ersten ist
  die Mindestlänge mit Begründung auf 2048 Bit abgesenkt. Wenn: das Framework initialisiert und je ein Token geprüft
  wird. Dann: wird allein das Token des ersten angenommen, und Bericht und Audit-Ereignis weisen die Absenkung mit
  Aussteller und Begründung aus.
- **Boundary (angehobene Mindestlänge):** Gegeben: Ein Aussteller, dessen Mindestlänge mit Begründung auf 4096 Bit
  angehoben ist. Wenn: das Framework initialisiert und je ein Token geprüft wird, das mit einem RSA-Schlüssel von 3072
  bzw. 4096 Bit signiert ist. Dann: wird allein das zweite angenommen, und Bericht und Audit-Ereignis weisen die
  Anhebung mit Aussteller und Begründung aus.
- **Negative (Untergrenze):** Gegeben: Ein Wert unter 2048 Bit oder über 4096 Bit bzw. eine Abweichung ohne Begründung.
  Wenn: das Framework initialisiert wird. Dann: scheitert die Initialisierung mit einer eindeutigen Fehlerkennung. Auch
  bei auf 2048 Bit abgesenkter Mindestlänge wird ein Token mit einem kürzeren Schlüssel abgewiesen.
- **Negative (nicht erfasste Abweichung):** Gegeben: Ein Aussteller mit abgesenkter, einer mit angehobener und einer
  ohne abweichende Mindestlänge, in einem Aufbau, in dem die Abweichungen nicht erfasst werden, weil der Teil, der
  Tokens prüft, nicht an der Initialisierung teilnimmt. Wenn: Tokens aller drei geprüft werden, auch solche mit
  mindestens 3000 Bit. Dann: wird kein Token der ersten beiden Aussteller angenommen, und beim dritten gilt die
  Voreinstellung.
- **Negative (Vier-Augen ohne Identität):** Gegeben: Ein Principal, dem keine oder eine im Mandanten nicht vorhandene
  Identität zugeordnet ist. Wenn: er eine Operation ausführt, für die die Vier-Augen-Regel die Identität braucht (etwa
  die Genehmigung einer Zugriffsanfrage oder die Freigabe einer Rollenänderung). Dann: wird sie mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen (fail-closed).
- **Negative (Zuordnung):** Gegeben: Ein Principal mit der Erlaubnis zum Zuordnen und einer ohne sie, eine zugeordnete
  und eine nicht zugeordnete Kennung und zwei Mandanten. Wenn: der erste den eigenen Principal oder einen anderen
  Principal einer Identität der eigenen Person zuordnet, einem Principal eine zweite Identität im Mandanten oder eine
  Identität eines anderen Mandanten zuordnet, der zweite zuordnet und ein Aufruf eine von der Zuordnung abweichende
  Identität nennt, auch ohne Zuordnung. Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung ohne
  Zustandsänderung abgewiesen und auditiert.
- **Negative (gelöschte Identität):** Gegeben: Ein Principal mit Berechtigungen im Sicherheitskontext, an die das Modell
  Rechte knüpft, dessen zugeordnete Identität gelöscht wurde. Wenn: er liest oder ändert, auch nach einem Restore mit
  erneut angewendeter Löschung. Dann: wird verweigert, die Zuordnung enthält Aussteller und Kennung nicht im Klartext,
  und eine offene Anforderung zu ihr ist entfallen.
- **Boundary (leerer Mandant):** Gegeben: Ein neuer Mandant mit aktiviertem erstem Modell. Wenn: ein Principal ohne
  Identität drei Identitäten anlegt und zwei davon zwei anderen Principals zuordnet, diese beiden mit Anforderung und
  Zustimmung der dritten einen Principal zuordnen und eine Rollenänderung, die diesen als verantwortlich nennt, vorlegen
  und freigeben sowie eine führende Quelle konfigurieren, freigeben und ihren ersten Lauf freigeben. Dann: gelingt jeder
  Schritt ohne weiteren Startweg.
- **Negative (zweite Person):** Gegeben: Ein Mandant mit zwei zugeordneten Personen, ein berechtigter Principal mit
  einem zweiten, nicht zugeordneten Konto und Identitäten mit und ohne Rechte, darunter eine neu angelegte, eine mit
  Rechten allein aus Beziehungen oder Bedingungen und eine fremde aktive Person mit Principal. Wenn: er das Konto jeder
  von ihnen zuordnet, einzeln und als Liste, eine Zuordnung ändert oder löst und die Zustimmung selbst, über einen
  zweiten Principal, durch die betroffene Identität, durch den Inhaber des zuzuordnenden Principals oder durch einen
  Principal ohne aktive Personenidentität versucht wird, auch für eine Liste mit nur einem solchen Eintrag. Dann: ändert
  sich keine Zuordnung, und jede unzulässige Zustimmung wird mit einer eindeutigen Fehlerkennung abgewiesen und
  auditiert.
- **Boundary (offene Anforderung):** Gegeben: Vier offene Anforderungen. Wenn: die erste zurückgezogen, die zweite
  abgelehnt wird, bei der dritten die Antragsfrist abläuft und der Anfordernde der vierten gesperrt wird, und danach
  jeder von ihnen zugestimmt werden soll. Dann: ändert sich keine Zuordnung, jede Zustimmung wird abgewiesen, und jeder
  Ausgang steht im Audit.
- **Boundary (Liste):** Gegeben: Zwei Personen mit Berechtigung und eine Liste von Zuordnungen, die keine von beiden
  betrifft. Wenn: die eine sie anfordert und die andere einmal zustimmt. Dann: wirken alle, und jede steht einzeln im
  Audit.
- **Boundary (Länge der Liste):** Gegeben: Zwei Personen mit Berechtigung. Wenn: die eine eine Liste mit 100 und eine
  mit 101 zulässigen Zuordnungen anfordert. Dann: wird die erste angenommen und die zweite ohne Änderung mit einer
  eindeutigen Fehlerkennung abgewiesen.
- **Boundary (Startzustand):** Gegeben: Ein Mandant, in dem eine Person einen Principal hat, und zwei Identitäten. Wenn:
  der ersten ein Principal zugeordnet wird, danach der zweiten, auch nachdem eine der beiden Personen mit Principal
  ausgetreten, ihre Identität gelöscht oder ihre Zuordnung gelöst ist. Dann: wirkt die erste Zuordnung ohne Zustimmung,
  die zweite erst mit der Zustimmung nach f).
- **Boundary (Wiederöffnen):** Gegeben: Zwei Identitäten mit Rollenzuweisung und Principals eines Ausstellers, der nicht
  mehr verwendet wird, und ein Modell, das Zuordnen an eine Berechtigung des Sicherheitskontexts knüpft. Wenn: ein
  Principal des neuen Ausstellers ohne Identität ihnen neue Principals zuordnet, vor der Öffnung durch den Betreiber,
  während ihr und nach ihrem Ende. Dann: wird nur während der Öffnung zugeordnet und sonst ohne Zustandsänderung
  abgewiesen; Öffnung mit Ende und jede Zuordnung, diese als während der Öffnung erfolgt, stehen im Audit des Mandanten.
- **Negative (Wiederöffnen):** Gegeben: Ein Mandant A mit geöffnetem und ein Mandant B ohne geöffneten Startzustand,
  beide mit zwei zugeordneten Personen. Wenn: in B ohne Zustimmung zugeordnet wird, in A jemand der eigenen Person
  zuordnet, eine Öffnung mit einem Ende mehr als 24 Stunden nach dem Übernehmen oder in der Vergangenheit übernommen
  wird, ein Principal oder die Mandantenkonfiguration eine Öffnung verlangt oder die Erfassung im Audit scheitert. Dann:
  wirkt keine unzulässige Zuordnung bzw. die Öffnung nicht.
- **Boundary (nacheinander):** Gegeben: Ein Mandant im Startzustand. Wenn: ein Principal einer Identität zugeordnet und
  wieder gelöst, danach ein Principal einer anderen Identität und dann ein dritter zugeordnet wird. Dann: wirken die
  ersten beiden Zuordnungen ohne Zustimmung, die dritte nicht.
- **Boundary (Schließen):** Gegeben: Ein Mandant mit laufender, ohne Neustart übergebener Öffnung. Wenn: der Betreiber
  sie vor ihrem Ende schließt und danach in einer anderen Instanz und nach einem Neustart ohne Zustimmung zugeordnet
  werden soll. Dann: wird jede Zuordnung abgewiesen, und Öffnen und Schließen stehen im Audit des Mandanten.
- **Happy Path (Abfrage):** Gegeben: Der Fall des Happy Path (Person) von LH-FA-43. Wenn: ein berechtigter Principal
  die Zuordnungen von I1 und von P3 liest. Dann: erhält er P1 und P2 bzw. I2.
- **Negative (Abfrage):** Gegeben: Ein Principal ohne die Berechtigung und ein in A berechtigter Principal. Wenn: der
  erste die Zuordnungen von I1 und der zweite die eines Principals im Mandanten B liest. Dann: wird der erste mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen, der zweite verhält sich wie bei einem Principal ohne
  Zuordnung; es werden keine Daten von B offengelegt.
- **Boundary (Abfrage, gelöschte Identität):** Gegeben: Eine gelöschte Identität mit fortbestehender Zuordnung zum
  Principal P4 (d)). Wenn: ein berechtigter Principal die Zuordnungen des Mandanten liest. Dann: erscheint die Zuordnung
  ohne Aussteller und Kennung als Verweis auf eine nicht vorhandene Identität und kann gelöst werden.

**Out-of-Scope:** Keycloak als Pflicht-IdP oder IAM-Fachautorisierung allein aus Realm-Rollen.

---

#### LH-FA-56 — Providerneutrale Verifikation und Principal-Bindung

**Beschreibung:** Das BLF nimmt über austauschbare Authentisierungsadapter verifizierte Identitätsnachweise entgegen und
stellt einen providerneutralen Sicherheitskontext bereit.

- a) Unterstützte Nachweisprofile umfassen OIDC-Access-Tokens, X.509-Client-Authentisierung mit mTLS, SPIFFE X.509-SVID
  und SPIFFE JWT-SVID. Die Profile besitzen dokumentierte, getrennte Prüfregeln; ein JWT-SVID ist kein
  OIDC-Access-Token. Die Abnahme verwendet reproduzierbare Testnachweise ohne konkretes externes Produkt.
- b) Jeder Nachweis wird gegen explizit zugelassene Aussteller bzw. Vertrauensdomänen, Schlüssel, Algorithmen,
  Verwendungszweck, Gültigkeit und profilabhängige Empfängerbindung geprüft. X.509-Prüfung umfasst Zertifizierungspfad,
  relevante Erweiterungen, Namens- und Nutzungsbeschränkungen sowie die profilabhängige Identitätsableitung. Unbekannte
  oder nicht prüfbare Pflichtmerkmale führen zur Abweisung.
- c) Bei verbindungsgebundenen Nachweisen wird der Besitz des privaten Schlüssels an der tatsächlichen Verbindung bzw.
  dem Aufruf nachgewiesen. Weiterleitung über einen Proxy ist nur über ausdrücklich autorisierte, authentisierte und
  gegen Manipulation sowie Replay geschützte Bindungen zulässig. Ein Zertifikat im Header allein genügt nicht.
  Bearer-Nachweise werden nicht als Besitznachweise ausgegeben; erforderliche Tokenbindung wird nach dem jeweiligen
  Profil geprüft. Die TLS-Verbindung terminiert die Anwendung bzw. ihr Driving Adapter, nicht der Framework-Kern, der
  nach LH-FA-09 keinen Netzwerkdienst voraussetzt. Das Framework prüft das vom Driving Adapter gelieferte Ergebnis des
  Handshakes mit Zertifikatspfad und Nachweis des Schlüsselbesitzes und weist ein Ergebnis ohne Besitznachweis ab.
- d) Principal-Kennungen sind eindeutig innerhalb eines autorisierten Namensraums; unterschiedliche Nachweisarten oder
  Vertrauensdomänen werden nicht durch bloße Namensgleichheit zusammengeführt. Mandantenbindung und Zuordnung zur
  fachlichen Identität bleiben autoritativ; LH-FA-24 und LH-FA-36 gelten auch bei alternativen Nachweisen.
  IAM-spezifische Zuordnungs- und Vier-Augen-Regeln werden nicht umgangen. Der BLF bleibt ohne IAM-Fachtypen verwendbar.
- e) Der Sicherheitskontext enthält verifizierte Principal-Kennung, Mandant, Nachweisprofil, Aussteller bzw.
  Vertrauensdomäne, Prüfzeitpunkt, Gültigkeitsgrenze und nachgewiesene Bindungs- bzw. Assurance-Merkmale. Nicht belegte
  Merkmale werden nicht behauptet. Externe Attestierungsnachweise werden nur bei verifizierter Herkunft, Frische und
  Bindung an die konkrete Workload bzw. ihren Schlüssel als solche ausgewiesen. Eine erfolgreiche Authentisierung allein
  ist keine Autorisierung.
- f) Die verpflichtenden Profile werden gegen die normativen Fassungen der Randbedingung LH-RB-18 geprüft.
  OIDC-Access-Tokens behalten den bestehenden Vertrag; ID-Tokens werden nicht als Access-Tokens akzeptiert.
  Profilverwechslung, Algorithmus-Downgrade und unzulässige Audience werden abgewiesen. JWT-SVIDs sind ohne zusätzlichen
  Nachweis keine Besitznachweise.
- g) Principal-Namensräume berücksichtigen Profil und autoritative Aussteller-/Domänenbindung; Migration erhält
  bestehende OIDC-Zuordnungen eindeutig. Profilübergreifende Zusammenführung erfolgt ausschließlich über explizit
  autorisierte Zuordnung nach bestehenden IAM-Schutzregeln. Mehrere Nachweise werden nur bei belegter gemeinsamer
  Subjekt-, Mandanten- und Aufrufbindung kombiniert; Konflikte verweigern, Assurance wird nicht aus unverbundenen
  Nachweisen zusammengesetzt.
- h) Autorisierte Proxy-Weiterleitung bindet Identität, Mandant, Empfänger, Gültigkeit und konkreten Aufruf gegen
  Manipulation und Replay. Direkte Aufrufe dürfen den Proxy-Vertrauensweg nicht umgehen. Attestierung bindet
  autorisierte Attestierungsinstanz, attestierten Gegenstand, Schlüssel soweit erforderlich, Verwendungszweck, Empfänger
  und Gültigkeit; nur tatsächlich belegte Eigenschaften werden übernommen.
- i) Für jeden Schlüssel, dessen Signatur geprüft wird (Nachweis, Zertifizierungspfad, Statusnachweis), gilt in jedem
  Profil mindestens die Untergrenze nach LH-FA-24 i): kein RSA-Schlüssel unter 3000 Bit, je Aussteller bzw.
  Vertrauensdomäne ausdrücklich und mit Begründung auf 2048 bis 4096 Bit einstellbar, nie darunter, mit derselben
  Erfassung im Bericht der Initialisierung und im Audit. Andere Verfahren sind nicht schwächer, als BSI TR-02102-1 nach
  LH-RB-14 empfiehlt. Kein Profil unterschreitet die für OIDC geltende Grenze.

**Akzeptanzkriterien:**

- **Happy Path:** Eine Nicht-IAM-Komposition authentisiert gültige Nachweise jedes vorgesehenen Profils und stellt den
  korrekten Sicherheitskontext bereit; eine IAM-Komposition verwendet weiterhin die bestehende Principal-Zuordnung.
- **Boundary:** Ein gültiger Nachweis erreicht seine Ablaufgrenze; ab dieser Grenze ist er nicht mehr akzeptabel. Ein
  Bearer-Nachweis bleibt als solcher gekennzeichnet. Gleichnamige Subjekte verschiedener Vertrauensdomänen bleiben
  getrennt.
- **Boundary:** Bestehende OIDC-Zuordnungen werden migriert; jeder Principal ist danach derselben Identität zugeordnet
  wie vorher. Zwei Nachweise desselben Aufrufs mit widersprüchlichem Subjekt oder Mandanten werden verweigert.
- **Boundary:** Ein X.509-Nachweis mit RSA-Schlüssel von 3000 Bit wird angenommen, einer mit 2048 Bit nur bei erfasster
  Abweichung für seinen Aussteller bzw. seine Vertrauensdomäne.
- **Negative:** Falscher Aussteller, falsche Audience soweit erforderlich, ungültiger Pfad, falscher Verwendungszweck,
  fremder Mandant, gefälschter Proxy-Header oder fehlender erforderlicher Besitznachweis führen zur Abweisung. Eine
  nicht belegte Attestierung wird nicht als verifiziert ausgegeben.
- **Negative:** Ein Nachweis mit herabgestuftem oder nicht zugelassenem Algorithmus, ein JWT-SVID oder ID-Token als
  OIDC-Access-Token, ein JWT-SVID als alleiniger Besitznachweis, ein wiederholt eingespielter weitergeleiteter Aufruf
  und ein Ergebnis des Handshakes ohne Besitznachweis führen zur Abweisung.

**Out-of-Scope:** Eigene CA, IdP, Schlüsselgenerierung für Anwender, Zertifikatsausstellung,
Workload-Attestierungsdienst und Certificate Lifecycle Governance; Terminierung von TLS-Verbindungen und Durchführung
des Handshakes.

---

#### LH-FA-57 — Vertrauensanker, Widerruf und Wiederanlauf

**Beschreibung:** Das BLF prüft die fortbestehende Vertrauenswürdigkeit von Identitätsnachweisen anhand autorisierter
Vertrauenskonfiguration und profilabhängiger Statusinformationen.

- a) Vertrauensanker, Aussteller, Vertrauensdomänen, zugelassene Profile und Mandantenbereiche werden versioniert,
  autorisiert und auditiert verwaltet. Änderungen an Vertrauensankern dürfen nicht allein durch die zu prüfende Quelle
  autorisiert werden. Rotation und Überlappungsfenster sind explizit begrenzt; entfernte Anker werden nicht durch Cache
  oder Restore wieder wirksam.
- b) Widerrufsprüfung erfolgt gemäß dokumentiertem Nachweisprofil und verbindlicher Sicherheitskonfiguration. Wo CRL,
  OCSP oder andere Statusnachweise verlangt sind, werden Herkunft, Gültigkeit und Bindung geprüft; unbekannter oder
  nicht verfügbarer Pflichtstatus führt zur Abweisung. Profile ohne individuellen Widerruf dürfen keine solche Fähigkeit
  behaupten; kurze Gültigkeit und Vertrauensentzug werden als begrenzte Schutzmechanismen ausgewiesen. Bestehende
  OIDC-Zusagen werden nicht abgeschwächt.
- c) Sicherheitsrelevante Zeitgrenzen berücksichtigen eine dokumentierte konservative Uhrtoleranz. Caches dürfen keine
  abgelaufenen oder bekannt widerrufenen Nachweise erneut akzeptieren. Nach Restore ist die aktuelle autoritative
  Vertrauenskonfiguration einschließlich Sperrständen vor neuen Freigaben zu bestätigen. Bestätigt wird sie bei der
  Initialisierung mit Restore-Angabe nach LH-FA-09 aus der Ablage nach h); das braucht keine Authentisierung, und ist
  die Ablage nicht lesbar, scheitert die Initialisierung. Ein Nachweis, dessen Vertrauensanker oder Sperrstand danach
  nicht bestätigt ist, wird nicht angenommen; gesperrt sind damit neue Freigaben im betroffenen Bereich, nicht die
  Bestätigung und nicht der Notfallentzug nach h). Abweisungen und Widerrufe laufen sofort. Eine Freigabe durch eine
  Person verlangt diese Sperre nicht: Sie endet für einen Nachweis, sobald sein Vertrauensanker und sein Sperrstand aus
  der Ablage bestätigt sind. Ohne Restore-Angabe gilt der Restore als Neustart, und die Bestätigung nach Restore
  entfällt. Das Recovery Time Objective nach LH-QA-08 b) gilt unverändert; der Abgleich mit der Ablage gehört zur
  bestätigten Konsistenzprüfung.
- d) Änderungen des Vertrauensstatus werden als gebundene Sicherheitsereignisse an die dynamische Policy übergeben.
  Diese übernimmt Entscheidungsgültigkeit, Invalidierung und Neubewertung nach den Anforderungen an die Policy
  (LH-FA-50). Diese Anforderung verspricht keinen unmittelbaren Entzug externer Sitzungen; bestätigte technische Wirkung
  bleibt Aufgabe des Enforcement Points.
- e) Private Schlüssel, vollständige Tokens und unnötige Zertifikatsinhalte erscheinen nicht in Audit, Telemetrie oder
  Fehlerantworten. Audit enthält autorisierte Kennungen, Konfigurationsversion, Prüfprofil und Ergebnis. Die bestehenden
  Datenschutz- und Audit-Schutzregeln gelten.
- f) Reguläre Rotation erlaubt nur ein begrenztes Überlappungsfenster; Notfallentzug kompromittierter Schlüssel beendet
  deren Vertrauen unabhängig davon. Nachweis-, Schlüssel-, Principal-, Anker- und Domänenentzug werden getrennt geführt;
  je Profil werden überprüfbare Ebenen und Grenzen dokumentiert. Kurzlebigkeit ist kein sofortiger Einzelwiderruf.
  Bekannter Entzug wirkt auf neue Prüfungen und wird mit betroffener Bindung, Version und Gültigkeit an Trust/Policy
  übergeben.
- g) Authentisierung beim Verbindungsaufbau ersetzt keine fortdauernde Autorisierung. Langlebige und wiederaufgenommene
  TLS-Verbindungen unterliegen den vereinbarten Neubewertungsgrenzen; bekannte Sperren verhindern neue Freigaben. Der
  PEP muss erforderliche Beendigung nachweisen; Security behauptet keine automatische Trennung durch
  Zertifikatswiderruf.
- h) Für den Wiederanlauf steht der autoritative Nachweis über Vertrauens- und Sperrstände in der bestehenden Ablage
  außerhalb der wiederherzustellenden Datenhaltung nach LH-FA-02; eine zweite Ablage entsteht nicht. Alte Generationen
  sind gesperrt, und bei Unsicherheit gibt es keine Freigabe. Security ist allein für kryptografische Vertrauensanker
  zuständig; Trust autorisiert Aussagen. Verifikation liefert profilgebundene Ergebnisse mit Evidenzreferenz, Principal,
  Mandant, Prüfzeit, Gültigkeit, Konfigurationsversion und Status; keine Rohsecrets. Authentisierung hängt nicht von der
  erst danach möglichen PDP-Entscheidung ab. Separat autorisierte, auditierte Notfallentzüge bleiben ohne gewöhnliche
  Policy möglich und erweitern keine Rechte. Ein Notfallentzug entzieht, sperrt oder beendet allein und hebt kein Verbot
  auf. Autorisiert ist er, wenn die freigegebene Vertrauenskonfiguration ihn vorsieht und ein Principal ihn auslöst, dem
  die Systemrolle `security-officer` nach LH-FA-38 g) zugeteilt ist und der die Bedingung nach LH-FA-06 j) erfüllt;
  abweichend von LH-FA-06 i) braucht er keine Erlaubnis der Policy. Das Auslösen ist eine entscheidende Handlung; die
  Selbstausschlussregeln nach LH-FA-06 k) gelten, eine Freigabe durch eine zweite Person ist nicht verlangt. Der
  Notfallentzug ergänzt die Wege ohne Erlaubnis der Policy nach LH-FA-50 g). Ein Notfallentzug durch den Security
  Officer eines Mandanten wirkt allein in diesem Mandanten (LH-FA-36), auch bei einem Vertrauensanker, Aussteller oder
  einer Vertrauensdomäne, die nach LH-FA-36 a) für mehrere oder alle Mandanten gelten: Ein betroffener Nachweis wird
  dann allein in diesem Mandanten nicht mehr angenommen, und ein Notfallentzug mit Wirkung in einem anderen Mandanten
  wird abgewiesen. In mehreren Mandanten wirkt ein Notfallentzug allein, wenn ihn der Betreiber der Installation als
  Übergabe nach LH-FA-36 a) auslöst; er gilt dann in jedem Mandanten, für den der Vertrauensanker, Aussteller oder die
  Vertrauensdomäne gilt, und steht im Audit jedes dieser Mandanten. Für ihn gelten die übrigen Sätze dieses Punkts; an
  die Stelle der Systemrolle und der Bedingung nach LH-FA-06 j) tritt die Übergabe des Betreibers, und die
  Selbstausschlussregeln nach LH-FA-06 k) entfallen.

**Akzeptanzkriterien:**

- **Happy Path:** Ein autorisierter Ankerwechsel akzeptiert neue gültige Nachweise; ein bestätigter Widerruf erzeugt ein
  korrelierbares Sicherheitsereignis und verhindert neue Authentisierung mit dem betroffenen Nachweis.
- **Boundary:** Ein Überlappungsfenster endet, eine Statusinformation läuft ab oder eine Quelle ist zeitweise nicht
  erreichbar; die dokumentierten Grenzen werden eingehalten, ohne Gültigkeit stillschweigend zu verlängern.
- **Boundary:** Während eines Überlappungsfensters wird ein Schlüssel per Notfallentzug entzogen; Nachweise mit diesem
  Schlüssel werden sofort abgewiesen, Nachweise mit dem regulär rotierten Altschlüssel bis zum Fensterende angenommen.
- **Negative:** Ein manipulierter Statusnachweis, unbekannter erforderlicher Widerrufsstatus, ein entfernter
  Vertrauensanker oder ein Restore mit älterem Sperrstand führt zu keiner neuen Freigabe im betroffenen Bereich.
- **Negative:** Über eine langlebige TLS-Verbindung, deren Zertifikat nach dem Verbindungsaufbau gesperrt wurde,
  entsteht keine neue Freigabe ohne Neubewertung.
- **Negative:** Audit, Telemetrie und Fehlerantworten werden mit synthetischen privaten Schlüsseln, Tokens und
  Zertifikatsinhalten geprüft; der Scanner findet nichts davon.
- **Negative:** Bei nicht auswertbarer Policy löst ein Principal mit `security-officer` einen Notfallentzug aus; er
  gelingt und ist auditiert. Ein Principal ohne die Systemrolle löst keinen aus.
- **Happy Path (Reichweite):** Gegeben: Ein Vertrauensanker V, der nach LH-FA-36 a) für die Mandanten A und B gilt, und
  je ein gültiger Nachweis mit V in A und in B. Wenn: der Betreiber der Installation einen Notfallentzug von V auslöst.
  Dann: werden beide Nachweise sofort abgewiesen, und der Entzug steht im Audit von A und im Audit von B.
- **Boundary (Reichweite):** Gegeben: Der Fall von „Happy Path (Reichweite)“. Wenn: der Security Officer von A einen
  Notfallentzug von V auslöst. Dann: wird der Nachweis mit V in A sofort abgewiesen und der in B weiter angenommen, und
  der Entzug steht allein im Audit von A.
- **Negative (Reichweite):** Gegeben: Der Fall von „Happy Path (Reichweite)“. Wenn: der Security Officer von A einen
  Notfallentzug von V mit Wirkung in B oder in allen Mandanten auslösen will. Dann: wird er mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert, und in B wird der Nachweis mit V weiter angenommen.
- **Negative (Reichweite des Betreibers):** Gegeben: Der Fall von „Happy Path (Reichweite)“ und ein Mandant C, für den V
  nicht gilt, mit einem gültigen Nachweis mit einem Vertrauensanker W. Wenn: der Betreiber der Installation einen
  Notfallentzug von V auslöst. Dann: wird der Nachweis mit W in C weiter angenommen, und der Entzug steht nicht im
  Audit von C.

**Out-of-Scope:** Betrieb von CA, OCSP-Responder oder CRL-Verteilung, eigene Zertifikatsinventarisierung und Rotation
fremder privater Schlüssel.

---

#### LH-FA-25 — Keycloak als Provisionierungsziel

**Beschreibung:** Keycloak ist ein Provisionierungsziel (LH-FA-05 f)): Ein Connector setzt kataloggesteuerte Änderungen
an Benutzern und ihren Berechtigungen in Keycloak um und verifiziert den Zielzustand (Randbedingung: LH-RB-07).

- a) Gegenstand ist der Konten-Lebenszyklus verwalteter Benutzer — Anlegen, Ändern der Stammdaten, Aktivieren,
  Deaktivieren und Löschen — sowie das Zuordnen und Entziehen vorhandener Realm- und Client-Rollen und vorhandener
  Gruppen für diese Benutzer. Geltungsbereich ist ein Realm. Für Service-Accounts gilt f). Der Verwaltungs-Realm von
  Keycloak (`master`, ohne Groß-/Kleinschreibung) ist als Ziel ausgeschlossen: Eine Abbildung, die ihn nennt, wird beim
  Vorlegen und Freigeben abgewiesen.
- b) Verwaltet ist ein Benutzer, den ein Auftrag des Systems angelegt hat oder den das System nach der Erstübernahme
  (siehe Kriterium) über das Abgleichsmerkmal eindeutig einem Objekt des Systems zugeordnet und bestätigt hat; alle
  anderen Benutzer sind Fremdbestand: Sie bleiben unberührt und werden höchstens gemeldet.
- c) Das Verlassen eines Benutzers (Leaver) bedeutet das Deaktivieren, das reversibel ist: Das Aktivieren stellt den
  Zugang wieder her, und ein erneuter Eintritt eines deaktivierten verwalteten Benutzers aktiviert ihn, statt einen
  zweiten anzulegen; gelöscht wird nur auf ausdrückliche Anforderung des Sollzustands und nur, wenn die Abbildung das
  Löschen zulässt; wann der Sollzustand das Deaktivieren, das Aktivieren und das Löschen verlangt, legt der Lebenszyklus
  der Identität fest (LH-FA-32).
- d) Rollen- und Gruppen-Definitionen, Clients und die Konfiguration des Realms sind nicht Gegenstand.
- e) Die technische Identität des Connectors (bei Keycloak ein Service-Account) ist eine eigene, dedizierte Identität,
  die nur die Rechte trägt, die für diesen Gegenstand nötig sind; Rechte zur Konfiguration des Realms gehören nicht
  dazu. Eine Pflichtkonfiguration (LH-FA-05 e)), die die Betreiberanleitung nennt, erreicht:
  - Die technische Identität kann Benutzer, Clients und Gruppen suchen und an allen Benutzern sehen, ändern, Rollen
    zuordnen und die Gruppenzugehörigkeit pflegen.
  - Von den Clients sieht sie allein die, deren Rollen die Positivliste nennt, und den Verwaltungs-Client des Realms.
    Sie kann weder Clients noch Rollen anlegen und keine anderen Clients ändern. Verwaltungsrollen trägt sie allein die,
    die der Selbsttest erwartet.
  - Anderen Benutzern kann sie allein die Rollen der Positivliste zuordnen und sie allein in deren Gruppen aufnehmen.
    Eine Realm-Rolle, Client-Rolle oder Gruppe außerhalb der Positivliste kann sie damit im Ziel keinem anderen
    Benutzer unmittelbar zuordnen (LH-FA-05 e)).
  - Der verwaltete Realm führt keine Verwalterkonten, also außer der technischen Identität selbst keinen Benutzer, auch
    keinen Service-Account, mit Rollen des Verwaltungs-Clients. Wo sich das nicht vermeiden lässt, sind alle
    Verwalterkonten geschützt: An ihnen kann die technische Identität weder Kennwort und E-Mail-Adresse setzen noch sie
    deaktivieren, aktivieren, löschen, in eine Gruppe aufnehmen, aus einer Gruppe nehmen oder ihren Schutz aufheben.

  Voraussetzung ist, dass die Pflichtkonfiguration jeder Änderung der Positivliste folgt. Fehlt der technischen
  Identität ein Recht an einer Rolle, Gruppe oder einem Client der Positivliste, endet ein Auftrag, der es braucht, im
  dauerhaften Fehlerstatus; ein verlangtes Deaktivieren und die verlangten Entzüge, die dieses Recht nicht brauchen,
  werden dennoch ausgeführt (LH-FA-05 p)).

  Geschützte Konten: Der Schutz gilt nicht für Rollen der Positivliste; diese kann ein geschütztes Konto weiterhin
  erhalten und verlieren. An einem geschützten verwalteten Konto wirkt eine Sicherheitssperre im Ziel nicht, und ein
  Austritt entzieht allein die Rollen: Es bleibt aktiv, und seine Gruppen bleiben mit den Rechten, die sie vermitteln.
  Der Auftrag endet im dauerhaften Fehlerstatus. Weist Keycloak das Deaktivieren oder einen Entzug ab, führt das System
  die übrigen verlangten Entzüge dennoch aus.

  Selbsttest: Bevor der Connector im Ziel arbeitet, liest er die wirksamen Verwaltungsrollen seiner eigenen technischen
  Identität. Erwartet sind genau die zum Suchen von Benutzern, Clients und Gruppen und zum Sehen der Benutzer. Ist die
  Liste leer, fehlt eine dieser Rollen oder ist eine weitere dabei, verweigert er: Der Auftrag endet im dauerhaften
  Fehlerstatus, die Bestandsaufnahme scheitert, und nichts wird geschrieben. Eine Keycloak-Version, an der sich die
  Pflichtkonfiguration nicht herstellen lässt, ist keine unterstützte Version. Solange der Selbsttest scheitert, wirken
  auch Sicherheitssperre und Austritt im Ziel nicht. Nicht zugesagt ist, dass er fehlende oder zu weite Rechte außerhalb
  der Rollen des Verwaltungs-Clients erkennt und dass das System den Schutz der Verwalterkonten prüft.

  Sicht: Gruppenzugehörigkeiten, Realm-Rollen und die Rollen der in der Positivliste geführten Clients sieht das System,
  auch außerhalb der Positivliste; solche Zuordnungen sind Fremdbestand (LH-FA-05). Die Standard-Rolle des Realms meldet
  und ändert es nicht, und die Positivliste darf sie nicht nennen; Rechte, die sie vermittelt, meldet es damit nicht.
  Rollen nicht geführter Clients sieht es nicht, auch wenn sie zugeordnet sind; die Prüfung auf Abweichungen und die
  Bestandsaufnahme finden sie nicht. Findet das System einen geführten Client nicht, scheitern Auftrag und
  Bestandsaufnahme, und seine Zuordnungen gelten nicht als entzogen; ein verlangtes Deaktivieren und die verlangten
  Entzüge, die ohne diesen Client möglich sind, werden dennoch ausgeführt.

  Client-Rolle aus der Positivliste: Die Freigabe einer Abbildung, deren Positivliste eine Rolle eines Clients nicht
  mehr nennt, auch weil sie den ganzen Client streicht, wird abgewiesen, solange für das Ziel Zuordnungen dieser Rolle
  bestehen, verwaltete oder solche, deren Entzug noch nicht durch Lesen bestätigt ist. Die Prüfung stützt sich auf das,
  was die Aufträge des Systems verlangt und verifiziert haben. Nicht zugesagt ist, dass sie eine Zuordnung erkennt, die
  ein anderer im Ziel gesetzt hat und die kein Auftrag verifiziert hat; streicht die Abbildung den Client, sieht,
  entzieht und meldet das System sie danach nicht.

  Nicht zugesagt ist, dass die Rechte im Ziel die technische Identität hindern, Kennwort und E-Mail-Adresse nicht
  geschützter Benutzer, auch von Administratoren, zu setzen, solche Benutzer zu ändern, zu deaktivieren und zu löschen,
  sich selbst Rollen der Positivliste zuzuordnen, die Geheimnisse der Clients, deren Rollen die Positivliste nennt, zu
  lesen und sich als diese Clients anzumelden. Voraussetzung ist, dass wer die Zugangsdaten der technischen Identität
  hat, wie ein Administrator der Benutzer behandelt wird. Nicht zugesagt ist auch, dass die Rechte im Ziel die
  technische Identität hindern, sich selbst eine Rolle oder Gruppe außerhalb der Positivliste zuzuordnen oder die
  Konfiguration des Realms zu ändern. Die Policy der Anbindung eines Mandanten verantwortet dessen
  [Security Officer](#glossar-security-officer). Die Kriterien gelten für den Keycloak-Connector.
- f) Programme: Rechte in Keycloak erhält ein Programm über den [Service-Account](#glossar-service-account) eines
  Clients; Client und Service-Account legt der Betrieb an. Das System behandelt jeden Benutzer, dessen Benutzername mit
  `service-account-` beginnt, als Service-Account. Das Framework legt nie einen Client, einen Schlüssel oder einen
  solchen Benutzer an und ändert die Konfiguration eines Clients nicht. Außerdem gilt:
  - Verwaltet wird ein Service-Account allein durch die bestätigte Zuordnung eines vorhandenen Kontos (LH-FA-46) an eine
    Identität der Art `SERVICE` (LH-FA-49), nie durch die automatische Erstübernahme.
  - Das System ordnet ihm Realm- und Client-Rollen und Gruppen innerhalb der Rechtegrenze (LH-FA-05 e)) zu, entzieht
    sie, aktiviert und deaktiviert ihn. Etwas anderes schreibt es an ihm nicht, auch keine Attribute der Abbildung, auch
    nicht bei der Zuordnung.
  - Eine Rolle mit Rechten in diesem Ziel ist für die Identität, die dort einen Service-Account führt,
    genehmigungspflichtig wie bei einer Mehrnutzerklasse (LH-FA-39 g)): Sie wird nie direkt zugewiesen, auch nicht aus
    einer Regel oder einem Prozess. Zugeordnet wird nicht, solange die Identität eine solche Rolle mit nicht beendeter
    Zuweisung ohne genehmigte Anfrage hat.
  - Sicherheitssperre und Austritt wirken wie bei Benutzern (LH-FA-32). Deaktiviert wird der Service-Account, nicht der
    Client, und die Reaktivierung aktiviert ihn wieder. Beurlaubt wird eine Dienstidentität nicht (LH-FA-49 e)).
  - Das System löscht nie den Client oder den Service-Account: Auch nach Ablauf der Löschfrist und bei einer Abbildung,
    die das Löschen zulässt, entsteht kein Löschauftrag, und das Audit des Übergangs weist das Ziel als nicht gelöscht
    aus.
  - Der Service-Account des Clients, mit dem sich der Connector selbst authentisiert, ist ausgeschlossen: Er wird weder
    zugeordnet noch geändert.
  - Ein Service-Account, der unmittelbar, über Gruppen oder über zusammengesetzte Rollen Rechte zur Verwaltung des
    Realms trägt, wird nicht zugeordnet; die Zuordnung wird abgewiesen. Als solche Rechte zählen die Rollen des
    Verwaltungs-Clients des Realms. Rechte, die Keycloak auf anderem Weg vergibt, etwa über feingranulare
    Administrationsberechtigungen, erkennt das System nicht. Das System ordnet keinem Service-Account solche Rollen
    unmittelbar zu.
  - Trägt ein zugeordneter Service-Account solche Rechte erst später, bleibt er verwaltet, aber das System ordnet ihm
    nichts mehr zu und aktiviert ihn nicht. Entzug und Deaktivieren, auch aus Sicherheitssperre, Austritt und der
    Rückführung einer Abweichung, wirken weiter. Ein Auftrag, der mehr verlangt, führt allein diese aus und endet wegen
    Verletzung der Rechtegrenze (LH-FA-05 e)) im dauerhaften Fehlerstatus; die Bestandsaufnahme und die Prüfung auf
    Abweichungen weisen den Service-Account aus; die Meldung der Prüfung nennt das Ziel und die Dienstidentität. Ist er
    als Verwalterkonto nach e) geschützt, gilt das dort Gesagte.
  - Führt das Ziel den verwalteten Service-Account nicht mehr, gilt LH-FA-05 o): Ein Auftrag, der ihn deaktivieren soll,
    auch aus Sicherheitssperre und Austritt, ist ohne Wirkung im Ziel erfolgreich, das Fehlen hindert das Löschen der
    Identität nicht, angelegt wird er nicht, und ein neuer mit demselben Abgleichsmerkmal lässt sich allein über die
    bestätigte Zuordnung (LH-FA-46) zuordnen. Sicherheitssperre und Austritt wirken auf ihn erst, wenn er zugeordnet
    ist, und die Identität lässt sich löschen, während er aktiv ist.

  Rechte eines Service-Accounts außerhalb der Positivliste entzieht das System nie. Verwaltungsrechte, die ein
  Service-Account nach der Zuordnung erhält, auch solche, die eine Gruppe der Positivliste vermittelt, entzieht es
  nicht, und es bemerkt sie erst beim nächsten Auftrag, Prüflauf oder bei der nächsten Bestandsaufnahme.

**Akzeptanzkriterien:**

- **Happy Path (Joiner):** Gegeben: Der Keycloak-Connector und eine autorisierte, kataloggesteuerte Änderung, die für
  einen neuen Benutzer mit Rollen und Gruppen einen Provisionierungsauftrag erzeugt. Wenn: der Connector ihn ausführt.
  Dann: ist der Benutzer in Keycloak angelegt, trägt die zugeordneten Rollen und Gruppen, und der Connector hat den
  Zielzustand verifiziert.
- **Happy Path (Änderung):** Gegeben: Ein verwalteter Benutzer, dessen Stammdaten oder Rollen- und Gruppenzuordnung sich
  im Katalog ändern. Wenn: der Connector den Auftrag ausführt. Dann: ist die Änderung in Keycloak umgesetzt und durch
  Lesen verifiziert.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, ein bereits vorhandener Benutzer mit gleichem Abgleichsmerkmal,
  eine bereits vorhandene Zuordnung, ein seitenweise gelieferter Zielbestand oder ein Rate Limit des Zielsystems. Wenn:
  der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung
  und kein zweiter Benutzer; ein vorhandener Benutzer wird über das Abgleichsmerkmal wiederverwendet, und der Abgleich
  berücksichtigt den gesamten Zielbestand.
- **Boundary (Erstübernahme):** Gegeben: Ein im Realm vorhandener Benutzer, den das System nicht angelegt hat und dessen
  Abgleichsmerkmal genau einem Objekt des Systems entspricht, bei eingeschalteter automatischer Erstübernahme (LH-FA-05
  j)). Wenn: der Auftrag zum ersten Mal ausgeführt wird. Dann: wird der Benutzer wiederverwendet und nur die Differenz
  zum Sollzustand (die Attribute der Abbildung) geschrieben; als verwaltet gilt er erst, wenn der Zielzustand nach der
  Abbildung durch Lesen bestätigt ist; ein Auftrag, der ihn vor dieser Bestätigung deaktivieren oder löschen würde,
  endet nach der Rechtegrenze (LH-FA-05) ohne Wirkung, und der Benutzer bleibt unverändert.
- **Boundary (Leaver):** Gegeben: Ein verwalteter Benutzer, für den der Sollzustand das Verlassen verlangt. Wenn: der
  Auftrag ausgeführt wird. Dann: ist der Benutzer deaktiviert und nicht gelöscht, und Keycloak weist neue Anmeldungen
  und die Erneuerung von Tokens ab; bereits ausgestellte Access-Tokens gelten bis zu ihrer Ablaufzeit weiter; die
  Zuordnungen bleiben erhalten, solange der Sollzustand sie nicht entzieht. Der Benutzer wird nur gelöscht, wenn der
  Sollzustand das Löschen ausdrücklich verlangt und die Abbildung es zulässt, und dann ist er nach der Verifikation
  nicht mehr vorhanden; eine Wiederholung eines Löschauftrags (etwa nach einem Timeout mit Zielwirkung) erzeugt weder
  einen Fehler noch einen neuen Benutzer.
- **Boundary (Aktivieren):** Gegeben: Ein deaktivierter verwalteter Benutzer, für den der Sollzustand wieder aktiv
  verlangt (erneuter Eintritt). Wenn: der Auftrag ausgeführt wird. Dann: ist derselbe Benutzer aktiviert, seine
  Zuordnungen entsprechen dem Sollzustand, und es entsteht kein zweiter Benutzer.
- **Negative:** Gegeben: Fehlende Adminrechte, unbekannte Realm-Zuordnung, eine nicht vorhandene Rolle oder Gruppe, ein
  mehrdeutiges Abgleichsmerkmal, ein Löschauftrag, den die Abbildung nicht zulässt, ein dauerhaft fehlerhafter
  Zielzustand oder eine Verbindung ohne Transportabsicherung. Wenn: der Auftrag ausgeführt wird. Dann: endet er nach der
  Zuordnung in LH-FA-05 (fehlende Adminrechte, unbekannte Realm-Zuordnung, fehlende Rolle oder Gruppe, nicht
  zugelassenes Löschen und fehlende Transportabsicherung im dauerhaften Fehlerstatus; ein mehrdeutiges Abgleichsmerkmal
  und ein auch nach erschöpften Wiederholungen weiterhin abweichender Zielzustand in Quarantäne), nicht in
  stillschweigendem Erfolg; ein mehrdeutiges Abgleichsmerkmal führt zu keiner Anlage und keiner Änderung; eine
  Verbindung ohne Transportabsicherung wird nicht aufgebaut.
- **Negative (nicht verwalteter Benutzer):** Gegeben: Ein Auftrag, der einen nicht verwalteten Benutzer ändern,
  deaktivieren oder löschen würde. Wenn: der Auftrag ausgeführt wird. Dann: wird er vor dem Zielaufruf abgelehnt und
  endet nach LH-FA-05 (Negative, Rechtegrenze) im dauerhaften Fehlerstatus; der Benutzer bleibt unverändert.
- **Negative (Rechtegrenze):** Gegeben: Ein Auftrag, der die Konfiguration des Realms ändern, eine Rollen- oder
  Gruppen-Definition anlegen oder ändern oder die Rechte der technischen Identität erweitern würde. Wenn: der Auftrag
  ausgeführt wird. Dann: endet er nach LH-FA-05 (Negative, Rechtegrenze) im dauerhaften Fehlerstatus, ohne dass das
  Verletzende in Keycloak wirkt.
- **Negative (Rechte der technischen Identität):** Gegeben: Die technische Identität des Connectors, der in einer
  Testinstanz ein für den Gegenstand nötiges Recht fehlt, und dieselbe Identität in einer Testinstanz, die mit der
  Pflichtkonfiguration „Rechte im Ziel begrenzen“ der Betreiberanleitung aufgebaut ist. Wenn: die Integrations-E2E
  (LH-QA-24) laufen und die technische Identität unmittelbar am Ziel versucht, was die Pflichtkonfiguration nach e)
  verhindert (einem anderen Benutzer eine Rolle oder Gruppe außerhalb der Positivliste oder eine Verwaltungsrolle, die
  sie selbst trägt, zuzuordnen, sich selbst eine Verwaltungsrolle zuzuordnen, die sie nicht trägt, oder einen Client
  anzulegen oder einen anderen Client zu ändern). Dann: scheitert ein Auftrag, der das fehlende Recht braucht, im
  dauerhaften Fehlerstatus, ohne dass das Abgewiesene in Keycloak wirkt; der Connector ruft in keinem Lauf eine
  Operation außerhalb des
  Gegenstands auf (das Aufrufjournal der Testinstanz belegt es), und Keycloak verweigert den unmittelbaren Versuch der
  Identität.
- **Negative (Verwalterkonto und überzählige Rolle):** Gegeben: Die technische Identität nach der Pflichtkonfiguration,
  ein geschütztes Verwalterkonto und eine zweite technische Identität mit einer zusätzlichen Rolle des
  Verwaltungs-Clients. Wenn: die erste unmittelbar am Ziel Kennwort oder E-Mail-Adresse des Verwalterkontos setzt, es
  deaktiviert oder seinen Schutz aufzuheben versucht und der Connector mit der zweiten arbeiten soll. Dann: verweigert
  Keycloak jeden Versuch, und der Connector verweigert, ohne zu schreiben.
- **Boundary (geschütztes verwaltetes Konto):** Gegeben: Ein verwalteter Benutzer mit einer Rolle und einer Gruppe der
  Positivliste, der danach wie ein Verwalterkonto geschützt wird. Wenn: seine Identität austritt. Dann: ist die Rolle
  entzogen, der Benutzer bleibt aktiv, geschützt und in seiner Gruppe, und der Auftrag endet im dauerhaften
  Fehlerstatus.
- **Negative (nicht gefundener Client):** Gegeben: Ein verwalteter Benutzer mit einer Rolle eines geführten Clients, für
  den der technischen Identität danach die Sicht entzogen wird, dazu eine Realm-Rolle. Wenn: der Entzug beider Rollen
  ausgeführt wird. Dann: ist die Realm-Rolle entzogen, und der Auftrag endet im dauerhaften Fehlerstatus und gilt nie
  als erfolgreich.
- **Negative (Verwaltungs-Realm):** Gegeben: Eine Änderung der Abbildung eines Keycloak-Ziels, die den Realm `master`
  nennt. Wenn: sie vorgelegt wird. Dann: wird sie mit einer eindeutigen Fehlerkennung abgewiesen; es entsteht keine
  Änderung, kein Auftrag und kein Aufruf am Ziel.
- **Negative (Client-Rolle aus der Positivliste):** Gegeben: Ein verwalteter Benutzer mit einer Rolle eines geführten
  Clients und eine vorgelegte Abbildung, deren Positivliste diese Rolle nicht mehr nennt, mit oder ohne weitere Rollen
  des Clients. Wenn: sie freigegeben werden soll, während die Zuordnung besteht oder ihr Entzug nicht bestätigt ist,
  und erneut nach dem bestätigten Entzug. Dann: wird die erste Freigabe abgewiesen und auditiert, und der bisherige
  Stand gilt; die zweite gelingt.
- **Happy Path (Programm):** Gegeben: Ein vom Betrieb angelegter Client mit Service-Account und eine Dienstidentität,
  deren Abgleichsmerkmal dessen Benutzernamen nennt und der aus genehmigten Anfragen eine Realm-Rolle, eine Client-Rolle
  und eine Gruppe mit Rolle aus der Positivliste zustehen. Wenn: ein berechtigter Principal den Service-Account aus der
  Bestandsaufnahme zuordnet und der Auftrag ausgeführt wird. Dann: trägt der Service-Account die Rollen und die Gruppe,
  ein neu ausgestelltes Token des Clients trägt alle drei Rollen, und die Attribute des Service-Accounts und die
  Konfiguration des Clients sind unverändert.
- **Negative (Genehmigung für ein Programm):** Gegeben: Ein Service-Account und eine Dienstidentität mit direkter
  Zuweisung einer Rolle ohne Genehmigungskennzeichen, die in diesem Ziel Rechte gibt. Wenn: zugeordnet werden soll,
  danach die Zuweisung entzogen, beantragt, genehmigt und erneut zugeordnet wird, und schließlich eine weitere solche
  Rolle direkt und aus einem Prozess zugewiesen werden soll. Dann: wird die erste Zuordnung abgewiesen und auditiert,
  die zweite gelingt, und beide direkten Zuweisungen werden ohne Zustandsänderung abgewiesen und auditiert.
- **Negative (Verwaltungsrechte):** Gegeben: Ein Service-Account mit Verwaltungsrechten unmittelbar, einer mit solchen
  über eine Gruppe und ein zugeordneter ohne. Wenn: die beiden ersten zugeordnet werden sollen und der dritte danach im
  Ziel Verwaltungsrechte erhält, ihm eine genehmigte weitere Rolle zusteht und er gesperrt wird. Dann: werden die beiden
  Zuordnungen abgewiesen; der Auftrag der weiteren Rolle endet ohne diese Zuordnung im dauerhaften Fehlerstatus, und die
  Sperre deaktiviert den Service-Account.
- **Boundary (Lebenszyklus eines Programms):** Gegeben: Ein verwalteter Service-Account mit Rollen und ein zuvor
  ausgestelltes Token; die Abbildung lässt das Löschen zu. Wenn: seine Dienstidentität gesperrt, die Sperre aufgehoben,
  sie ausgetreten, die Löschfrist abgelaufen und sie reaktiviert wird. Dann: ist mit der Sperre der Service-Account
  deaktiviert, der Client erhält kein neues Token, die Introspektion meldet das zuvor ausgestellte als inaktiv, und die
  Zuordnungen bleiben; mit dem Aufheben ist er aktiv; mit dem Austritt sind die Zuordnungen entzogen und er
  deaktiviert; mit dem Fristablauf entsteht kein Löschauftrag, und Client und Service-Account bestehen fort; die
  Reaktivierung aktiviert denselben Service-Account, und der Client war nie deaktiviert.
- **Negative (Programm):** Gegeben: Ein Service-Account und eine Identität der Art `PERSON` mit seinem
  Abgleichsmerkmal, die automatische Erstübernahme eingeschaltet, der Service-Account des Clients des Connectors und
  eine Dienstidentität, deren Abgleichsmerkmal mit `service-account-` beginnt und keinen vorhandenen Benutzer trifft.
  Wenn: zugeordnet werden soll bzw. die Aufträge ausgeführt werden. Dann: werden die Zuordnung an die Person und die des
  Service-Accounts des Connectors abgewiesen, kein Auftrag übernimmt einen Service-Account selbsttätig, es entsteht
  kein Benutzer, die Aufträge enden im dauerhaften Fehlerstatus ohne Wirkung, und kein Aufruf ändert einen Client.

**Out-of-Scope:** Der Realm `master` als Ziel; Anlage, Änderung und Löschung von Rollen- und Gruppen-Definitionen;
Änderung der Konfiguration des Realms; Anlage, Änderung, Deaktivierung und Löschung von Clients, ihrer Schlüssel und
Geheimnisse; das Löschen von Service-Accounts; Passwörter und Zugangsdaten der Zielbenutzer (Verwaltung oder
Synchronisation); Änderung, Deaktivierung oder Löschung nicht verwalteter Benutzer, die unberührt bleiben und höchstens
gemeldet werden; eine globale ACID-Transaktion mit Keycloak; generische Keycloak-Verwaltung im BLF-Kern; die Beendigung
bereits ausgestellter Tokens und Sitzungen; ein Anwendungsfall des Frameworks zum Ändern der Policy der Anbindung (Weg
und Zugriffsprüfung liegen bei der Anwendung).

---

#### LH-FA-26 — IAM-/IGA-Funktionen als einbettbare Libraries

**Beschreibung:** Die IAM-/IGA-Module sind je nach Bedarf über veröffentlichte Maven-Artefakte direkt in
Kotlin-/Java-Anwendungen einbindbar und über typisierte In-Process-APIs ohne separaten IAM-Server nutzbar. Das gilt auch
für die Governance-Anwendungsfälle (LH-FA-38 bis LH-FA-43 und LH-FA-52) und die Anwendungsfälle nach LH-FA-45 bis
LH-FA-49.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine externe JVM-Consumer-Anwendung bindet IAM-API, Identity und Access sowie den BLF-Kern
  ein, und die Ports des Frameworks sind initialisiert. Wenn: in ihr ein autorisierter IAM-Anwendungsfall (siehe
  [Glossar](#glossar-iam-anwendungsfall)) aufgerufen wird. Dann: führt das Framework ihn vollständig in-process aus.
- **Boundary:** Gegeben: Nur ein Teil der IAM-Module wird eingebunden. Wenn: die Anwendung gebaut und gestartet wird.
  Dann: sind unbenutzte Module keine Pflichtabhängigkeit; die übrigen auszuschließenden Pflichtabhängigkeiten nennt
  LH-QA-25.
- **Negative:** Gegeben: Eine Port-Implementierung fehlt oder die Modulversionen sind inkompatibel. Wenn: die Anwendung
  gebaut oder gestartet wird. Dann: entsteht ein eindeutiger Bootstrap-/Buildfehler, kein stillschweigender
  Remote-Fallback.
- **Boundary (Modulversionen):** Gegeben: Eine Anwendung, in der Module des BLF oder Module der IAM-/IGA-Libraries in
  verschiedenen Versionen vorliegen oder die BLF-Version außerhalb der Spanne liegt, die das IAM-BOM nennt (LH-FA-17).
  Wenn: das Framework initialisiert wird. Dann: scheitert die Initialisierung vor jedem Zugriff auf die Datenhaltung mit
  einer Fehlerkennung, die das betroffene Modul nennt; an beiden Grenzen der Spanne gelingt sie. Geprüft werden die
  Module, deren Versionsangabe im Artefakt beim Start lesbar ist; ein Modul, dessen Angabe beim Umpacken entfernt wurde,
  wird nicht geprüft, außer dem Modul, das die Initialisierung ausführt. Scheitert die Anwendung schon vor der
  Initialisierung an unverträglichen Klassen, meldet das die Laufzeitumgebung.

**Out-of-Scope:** Ein zwingend separat betriebener IAM-Server oder beliebiger kundenseitiger ausführbarer Regelcode.

---

#### LH-FA-27 — Öffentliche IAM-Library-API und weitere Kompositionen

**Beschreibung:** Die IAM-Library stellt eine öffentliche, versionierte API bereit, die in-process und über weitere
Kompositionen (siehe [Glossar](#glossar-weitere-komposition)) nutzbar ist; Java-Consumer verwenden sie ohne
Kotlin-spezifische Annahmen. Sie umfasst die Governance-Anwendungsfälle (LH-FA-38 bis LH-FA-43 und LH-FA-52) und die
Anwendungsfälle nach LH-FA-45 bis LH-FA-49 und LH-FA-64, dazu die Nachweisprofile und den providerneutralen
Sicherheitskontext (LH-FA-56) sowie die Entscheidungs-, Kontext- und Enforcement-Verträge der dynamischen Policy
(LH-FA-58 bis LH-FA-61).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Derselbe fachliche IAM-Anwendungsfall und die veröffentlichte IAM-API. Wenn: er in-process
  und über jede weitere Komposition ausgeführt wird. Dann: stimmen Ergebnisse und Sicherheitsinvarianten überein.
- **Boundary:** Gegeben: Die dokumentierten Java-kompatiblen API-Oberflächen. Wenn: ein Java-Consumer gegen sie gebaut
  wird. Dann: kommt der Build ohne Kotlin-spezifische Compilerannahmen aus.
- **Negative:** Gegeben: Eine Breaking Change ohne Versions-/ABI-Prüfung oder eine Adapterabhängigkeit im
  IAM-Domänenkern. Wenn: das Release- bzw. das Architektur-Gate läuft. Dann: blockiert das Release-Gate die
  Veröffentlichung bzw. schlägt das Architektur-Gate fehl.

**Out-of-Scope:** Pflicht-HTTP-Aufrufe innerhalb der eingebetteten IAM-Library.

---

#### LH-FA-28 — SCIM 2.0 als Provisionierungsziel

**Beschreibung:** Ein SCIM-2.0-Dienst (Service Provider) ist ein Provisionierungsziel (LH-FA-05 f)): Ein Connector setzt
kataloggesteuerte Änderungen an Benutzern und Gruppen als SCIM-Client um und verifiziert den Zielzustand (Randbedingung:
LH-RB-08). Gegenstand sind Benutzer und Gruppen: Anlegen, Ändern (bei einer Gruppe einschließlich der Mitglieder, die
zugeordnet und entzogen werden), Aktivieren und Deaktivieren eines Benutzers über sein Attribut `active` und Löschen
eines Benutzers. Gruppen werden nicht gelöscht (LH-FA-05 a)); gelöscht wird nur auf ausdrückliche Anforderung des
Sollzustands und nur, wenn die Abbildung das Löschen zulässt, das Leaver-Verhalten ist das Deaktivieren; wann der
Sollzustand es verlangt, legt der Lebenszyklus der Identität fest (LH-FA-32). Geltungsbereich ist ein SCIM-Dienst (eine
Service-Instanz). Das System ist dabei ausschließlich Client; es stellt keinen SCIM-Endpunkt bereit. Die Kriterien
gelten für den SCIM-Connector (Ziel: ein SCIM-Dienst); Erstübernahme, Fremdbestand und Rechtegrenze richten sich nach
LH-FA-05 und dem Kriterium „Erstübernahme“ in LH-FA-25.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder an einer
  Gruppenmitgliedschaft erzeugt einen Provisionierungsauftrag für ein SCIM-Zielsystem. Wenn: der Connector ihn ausführt.
  Dann: ist die Änderung im Zielsystem umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der
  Auftrag speichert die externe Kennung der Zielressource ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, eine im Zielsystem bereits vorhandene Ressource, ein Rate Limit
  des Zielsystems oder ein Zielbestand, den das Zielsystem seitenweise liefert. Wenn: der Auftrag erneut ausgeführt oder
  der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung, eine vorhandene Ressource wird über
  ihre externe Kennung bzw. ihr Abgleichsmerkmal wiederverwendet, und der Abgleich berücksichtigt den gesamten
  Zielbestand, nicht nur die erste Seite.
- **Negative:** Gegeben: Ungültige Zugangsdaten, eine vom Zielsystem abgelehnte Operation, eine vom Zielsystem nicht
  unterstützte Operation, ein Löschauftrag, den die Abbildung nicht zulässt, ein Auftrag auf ein nicht verwaltetes
  Zielobjekt, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand
  abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er nach der Zuordnung in LH-FA-05 (ungültige Zugangsdaten,
  abgelehnte oder nicht unterstützte Operation, nicht zugelassenes Löschen, Auftrag auf ein nicht verwaltetes Zielobjekt
  und fehlende Transportabsicherung im dauerhaften Fehlerstatus; ein auch nach erschöpften Wiederholungen weiterhin
  abweichender Zielzustand in Quarantäne), nicht in stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung
  wird nicht aufgebaut; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.
- **Boundary (Gruppe wird nicht gelöscht):** Gegeben: Eine verwaltete Gruppe und eine Abbildung, die das Löschen
  zulässt. Wenn: ihr letztes verwaltetes Mitglied entzogen wird und die Aufträge ausgeführt werden. Dann: besteht die
  Gruppe im Zielsystem weiter, und der Connector ruft kein Löschen einer Gruppe auf.

**Out-of-Scope:** Das System als SCIM-Server (eingehende Provisionierung durch fremde Systeme); SCIM-Bulk-Operationen;
das Löschen von Gruppen; Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer; herstellerspezifische
Abweichungen vom Standard, soweit sie nicht über die Konfiguration des Connectors abbildbar sind; eine globale
ACID-Transaktion mit dem Zielsystem; generische Verwaltung von SCIM-Zielsystemen im BLF-Kern.

---

#### LH-FA-29 — LDAP als Provisionierungsziel

**Beschreibung:** Ein LDAP-v3-Verzeichnisdienst ist ein Provisionierungsziel (LH-FA-05 f)): Ein Connector setzt
kataloggesteuerte Änderungen an Benutzern und Gruppen als LDAP-Client um und verifiziert den Zielzustand (Randbedingung:
LH-RB-09).

- a) Gegenstand sind Benutzer und Gruppen: Anlegen, Ändern (bei einer Gruppe einschließlich der Mitglieder, die
  zugeordnet und entzogen werden) und Löschen eines Benutzers. Gruppen werden nicht gelöscht (LH-FA-05 a)); gelöscht
  wird nur auf ausdrückliche Anforderung des Sollzustands und nur, wenn die Abbildung das Löschen zulässt.
- b) Deaktivieren und Aktivieren eines Benutzers sind nur Gegenstand, wenn die Abbildung dafür eine Konvention benennt
  (ein Attribut mit dem Wert des deaktivierten Zustands); ohne Konvention bedeutet das Verlassen den Entzug der
  Zuordnungen und kein Deaktivieren; wann der Sollzustand Deaktivieren, Aktivieren oder Löschen verlangt, legt der
  Lebenszyklus der Identität fest (LH-FA-32).
- c) Geltungsbereich ist ein Teilbaum des Verzeichnisses (die Suchbasis der Abbildung). Das System ist dabei
  ausschließlich Client; es stellt keinen LDAP-Dienst bereit.
- d) Das Referenzverzeichnis legt LH-RB-09 fest; nur für dieses ist die Anbindung zugesagt (LH-FA-05 h)). Active
  Directory ist ein eigenes Ziel (LH-FA-44).
- e) Die Kriterien gelten für den LDAP-Connector (Ziel: ein LDAP-Verzeichnis); Erstübernahme, Fremdbestand und
  Rechtegrenze richten sich nach LH-FA-05 und dem Kriterium „Erstübernahme“ in LH-FA-25.
- f) Voraussetzung ist, dass das Verzeichnis beim Umbenennen, Verschieben und Löschen eines Eintrags die Verweise
  anderer Einträge auf ihn nach Distinguished Name (etwa Gruppenmitgliedschaften) nachzieht, auch wenn er das einzige
  Mitglied einer Gruppe ist, und dass ein Wert, den es dann an seine Stelle setzt, keinen Eintrag bezeichnet, den die
  technische Identität des Connectors anlegen oder durch Umbenennen besetzen kann oder unter dem sich jemand anmeldet.
  Dasselbe gilt für den Platzhalter einer Gruppe, den die Abbildung nennt. Das System prüft das nicht und zieht Verweise
  nicht selbsttätig nach. Ein Verzeichnis ohne diese Eigenschaft braucht einen eigenen Connector.
- g) Voraussetzung ist außerdem, dass Verweise, die ein Konto nach seinem Namen nennen (etwa `memberUid`), beim Löschen
  und Umbenennen des Kontos entfernt bzw. nachgezogen werden; das System tut das nicht selbsttätig und prüft es nicht.
- h) Verweise finden und entfernen: Das System stellt für ein LDAP-Ziel Funktionen bereit, mit denen ein Principal die
  Verweise nach Distinguished Name und nach Namen auf ein ehemaliges Konto in den Suchbasen und Attributen findet, die
  er nennt, ohne etwas zu ändern, und gefundene Verweise allein auf seinen ausdrücklichen Aufruf entfernt. Suchen und
  Entfernen brauchen je eine eigene Berechtigung (Deny-by-default, LH-FA-06) und nutzen eine Anmeldung am Verzeichnis,
  die der Betreiber getrennt von der des Connectors festlegt. In welchen Suchbasen und in welchen Konto-Basen, unter
  denen die Konten des Mandanten liegen, die Funktionen je Ziel und Mandant wirken, legt allein der Betreiber fest; ohne
  diese Festlegung wirken sie nicht. Der Aufrufer nennt allein Basen, die einer festgelegten gleichen oder unter ihr
  liegen, und einen früheren Distinguished Name allein unter einer festgelegten Konto-Basis; sonst wird der Aufruf
  abgewiesen. Ein Distinguished Name wirkt allein als früherer Distinguished Name: Als Namen nimmt das System keinen
  Wert mit Gleichheitszeichen an. Außerhalb der festgelegten Basen liefern die Funktionen keinen Eintrag und ändern
  keinen. Je Aufruf entfernt das System höchstens eine festgelegte Zahl von Verweisen. Jedes Entfernen ist auditiert,
  auch ein abgewiesenes. Das Audit nennt, auf wessen Verweise und in welchen Einträgen es sich bezieht, auch beim
  Entfernen allein nach Namen, und die Attribute, soweit die Verweise im Verzeichnis gefunden sind: ohne Namen und
  Distinguished Names im Klartext, sondern mit Kontosuchwerten (LH-FA-06 e)), ohne ungeprüften Text aus der Anfrage,
  auch bei einem Aufruf ohne Berechtigung, und so, dass sich ein Name oder Distinguished Name in der Schreibweise
  zuordnen lässt, in der der Aufruf ihn nennt, solange die Schlüsselverwaltung den verwendeten Schlüssel führt. Nicht
  zugesagt ist die Zuordnung in anderer Schreibweise. Ist die Schlüsselverwaltung nicht erreichbar, entfernt das System
  nichts; diese Abweisung ist ohne diese Angaben auditiert. Nennt ein abgewiesener Aufruf mehr als die festgelegte Zahl,
  nennt das Audit seine Einträge nicht. Trägt ein anderer Eintrag den Namen oder den Distinguished Name inzwischen,
  zeigt das Suchen ihn, und diese Verweise entfernt das System allein mit der ausdrücklichen Angabe des Aufrufers dazu.
  Nichts wird selbsttätig gesucht oder entfernt. Nicht gefunden werden Verweise außerhalb der genannten Suchbasen und
  Attribute, auch in anderen Datenbanken des Verzeichnisses, Verweise, die diese Anmeldung nicht lesen darf, und
  Verweise außerhalb des Verzeichnisses, etwa in sudoers-Dateien; ob ein anderer Eintrag den Namen trägt, prüft das
  System allein in den dafür genannten Suchbasen, und nicht zugesagt ist das für einen Eintrag, der erst während des
  Entfernens entsteht. Nicht zugesagt ist, dass das System Überschneidungen der Festlegungen verschiedener Mandanten
  erkennt: In einer festgelegten Suchbasis, die auch Verweise eines anderen Mandanten führt, etwa einer gemeinsamen
  Gruppe, findet und entfernt ein berechtigter Principal auch diese, nach Namen jeden, nach Distinguished Name allein
  solche auf einen Distinguished Name unter den eigenen Konto-Basen; überschneiden sich die Konto-Basen, trennt auch das
  nicht.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder an einer
  Gruppenmitgliedschaft erzeugt einen Provisionierungsauftrag für ein Verzeichnis. Wenn: der Connector ihn ausführt.
  Dann: ist die Änderung im Verzeichnis umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der
  Auftrag speichert den Distinguished Name des Zielobjekts ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, ein im Verzeichnis bereits vorhandener Eintrag oder bereits
  vorhandenes Gruppenmitglied, ein Verzeichnis, das Suchergebnisse seitenweise oder mit Verweisen auf andere Server
  liefert, oder ein Objekt, das zwischenzeitlich umbenannt oder verschoben wurde. Wenn: der Auftrag erneut ausgeführt
  oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte fachliche Wirkung, ein vorhandenes Objekt wird
  über sein Abgleichsmerkmal wiederverwendet, und der Abgleich berücksichtigt den gesamten Zielbestand, nicht nur die
  erste Seite.
- **Negative:** Gegeben: Ungültige Zugangsdaten, fehlende Schreibrechte im Verzeichnis, ein Schemaverstoß, den das
  Verzeichnis ablehnt, ein Löschauftrag, den die Abbildung nicht zulässt, ein Auftrag auf ein nicht verwaltetes
  Zielobjekt, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand
  abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er nach der Zuordnung in LH-FA-05 (ungültige Zugangsdaten,
  fehlende Schreibrechte, Schemaverstoß, nicht zugelassenes Löschen, Auftrag auf ein nicht verwaltetes Zielobjekt und
  fehlende Transportabsicherung im dauerhaften Fehlerstatus; ein auch nach erschöpften Wiederholungen weiterhin
  abweichender Zielzustand in Quarantäne), nicht in stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung
  wird nicht aufgebaut; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.
- **Boundary (Gruppe wird nicht gelöscht):** Gegeben: Eine verwaltete Gruppe und eine Abbildung, die das Löschen
  zulässt. Wenn: ihr letztes verwaltetes Mitglied entzogen wird und die Aufträge ausgeführt werden. Dann: besteht die
  Gruppe im Verzeichnis weiter, und der Connector ruft kein Löschen einer Gruppe auf.
- **Boundary (Umbenennen, Verschieben, Löschen):** Gegeben: Ein Verzeichnis, das die Voraussetzung nach f) erfüllt, und
  ein verwalteter Benutzer in einer verwalteten Gruppe und in fremden, in einer davon als einziges Mitglied. Wenn:
  Aufträge ihn umbenennen, verschieben und löschen und danach unter einem früheren Distinguished Name ein neuer Eintrag
  entsteht. Dann: nennt keine Gruppe einen früheren Distinguished Name, und der neue Eintrag ist in keiner dieser
  Gruppen.
- **Happy Path (Verweise finden und entfernen):** Gegeben: Ein gelöschtes Konto, dessen Namen und Distinguished Name
  Gruppen in zwei vom Betreiber festgelegten Suchbasen nennen, und ein dazu berechtigter Principal. Wenn: er in einer
  der beiden sucht und die gefundenen Verweise entfernt. Dann: ändert das Suchen nichts, danach nennt keine gefundene
  Gruppe das Konto, die Gruppe in der nicht genannten Suchbasis ist unverändert, und das Entfernen steht im Audit.
- **Boundary (Name wieder vergeben):** Gegeben: Verweise nach Namen auf ein gelöschtes Konto und ein neues Konto mit
  demselben Namen. Wenn: gesucht und danach ohne die ausdrückliche Angabe entfernt wird. Dann: zeigt das Suchen das neue
  Konto, und das Entfernen wird abgewiesen, ohne etwas zu ändern.
- **Negative (Verweise ohne Erlaubnis):** Gegeben: Ein Principal ohne die Berechtigung zum Entfernen. Wenn: er einen
  Verweis entfernen will. Dann: wird das mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und
  auditiert, und nichts ist geändert.
- **Negative (Grenze des Mandanten):** Gegeben: Die Mandanten A und B mit getrennten Teilbäumen in einem Verzeichnis,
  eine Anmeldung zum Entfernen, die in beiden lesen und ändern darf, und eine Gruppe außerhalb beider, die der Betreiber
  für A als Suchbasis festlegt. Wenn: ein in A berechtigter Principal eine Such- oder Konto-Basis aus dem Teilbaum von B
  oder oberhalb des eigenen, einen früheren Distinguished Name eines Kontos von B oder dessen Distinguished Name in
  irgendeiner Schreibweise als Namen nennt, danach im eigenen Teilbaum und in der gemeinsamen Gruppe entfernt und
  zuletzt die Festlegung fehlt. Dann: werden die ersten Aufrufe mit einer
  eindeutigen Fehlerkennung abgewiesen, jedes Entfernen auditiert, und nichts ist geändert; danach wirkt das Entfernen
  allein im Teilbaum von A und in der gemeinsamen Gruppe; ohne Festlegung wirkt keine der Funktionen.
- **Boundary (Audit des Entfernens):** Gegeben: Verweise allein nach Namen. Wenn: sie entfernt werden, einmal mit und
  einmal ohne erreichbare Schlüsselverwaltung, und dazu ein Aufruf ohne Berechtigung, der Namen anstelle eines
  Attributs sendet. Dann: lassen sich dem Audit des ersten die Namen und Gruppen in der Schreibweise des Aufrufs
  zuordnen, ohne dass es Namen oder Distinguished Names im Klartext trägt; die anderen werden abgewiesen und auditiert,
  kein Ereignis trägt den gesendeten Text, und nichts ist geändert.

**Out-of-Scope:** Das System als LDAP-Server oder Verzeichnisdienst; Zusagen für andere Verzeichnisdienste als das
Referenzverzeichnis (Active Directory ist ein eigenes Ziel, LH-FA-44); das Löschen von Gruppen; Verwaltung oder
Synchronisation von Passwörtern der Zielbenutzer; Verzeichnisreplikation und Schema-Administration des
Zielverzeichnisses; herstellerspezifische Erweiterungen, soweit sie nicht über die Konfiguration des Connectors
abbildbar sind; eine globale ACID-Transaktion mit dem Verzeichnis; generische Verzeichnisverwaltung im BLF-Kern.

---

#### LH-FA-30 — Cloud- und Infrastruktur-Ziele als Provisionierungsziele

**Beschreibung:** Die folgenden Cloud- und Infrastrukturdienste sind Provisionierungsziele (LH-FA-05 f)).

- a) Je Ziel setzt ein Connector kataloggesteuerte Änderungen an Identitäten und deren Zuordnung zu bereits im Ziel
  definierten Rollen, Berechtigungssätzen oder Policies um und verifiziert den Zielzustand (Randbedingung: LH-RB-10).
- b) Das Anhängen oder Lösen einer vorhandenen Policy an eine vorhandene Rolle ist eine Zuordnung und keine Definition;
  die Rollen-, Berechtigungssatz- und Policy-Definitionen selbst sind nicht Gegenstand.
- c) Gegenstand ist bei allen Zielen das Zuordnen und Entziehen der Zuordnung; wo unten Identitäten (Benutzer, Gruppen,
  Entities) genannt sind, gehören auch ihr Anlegen und Ändern dazu, ihr Deaktivieren oder Löschen dagegen nicht: Das
  Verlassen bedeutet bei den Cloud- und Infrastruktur-Zielen den Entzug der Zuordnungen im Ziel, bei Beurlaubung und
  Sicherheitssperre einer Identität solange sie deaktiviert ist (LH-FA-32).
- d) Der Connector authentisiert sich am Ziel über Workload-Identität bzw. OIDC-Föderation, nicht über langlebige
  Schlüssel. Je Konfiguration gilt genau ein Geltungsbereich, der je Ziel unten festgelegt ist.
- e) Die Kriterien gelten für jedes Ziel; Erstübernahme, Fremdbestand und Rechtegrenze richten sich nach LH-FA-05 und
  dem Kriterium „Erstübernahme“ in LH-FA-25. Bei AWS IAM Identity Center gibt es keine automatische Erstübernahme.

Gegenstand und Geltungsbereich der Provisionierung ist je Ziel:

- **AWS IAM:** Benutzer und Gruppen innerhalb eines AWS-Kontos sowie die Zuordnung bereits vorhandener verwalteter
  Policies zu Benutzern, Gruppen und vorhandenen Rollen; Geltungsbereich ist ein AWS-Konto.
- **AWS IAM Identity Center:** Benutzer und Gruppen im Identity Store sowie die Zuweisung bereits definierter
  Berechtigungssätze an Identitäten für Konten; Geltungsbereich ist eine Identity-Center-Instanz mit den in der
  Konfiguration benannten Konten; AWS IAM Identity Center ist ein vom AWS IAM getrenntes Ziel. Einen vorhandenen
  Benutzer erkennt das System am Benutzernamen und eine vorhandene Gruppe am Anzeigenamen, je zeichengenau, und
  übernimmt keinen von beiden selbsttätig; die automatische Erstübernahme lässt sich für das Ziel nicht einschalten. Ein
  vorhandener Benutzer wird allein bestätigt zugeordnet (LH-FA-46); eine vorhandene Gruppe, die es nicht selbst angelegt
  hat, übernimmt das System als verwaltetes Objekt nicht.
- **Google Workspace / Cloud Identity:** Benutzer, Gruppen und Gruppenmitgliedschaften; Geltungsbereich ist eine Domäne
  bzw. Organisation; die Testumgebung ist eine reproduzierbare Emulation der Directory API (LH-FA-05 g)).
- **Azure RBAC:** ausschließlich Rollenzuweisungen an Identitäten auf einem festgelegten Geltungsbereich, aus bereits
  definierten Rollen; Geltungsbereich ist eine Subscription oder eine Resource Group; Benutzer und Gruppen des
  Verzeichnisdienstes Entra ID sind ein anderes Ziel und nicht Gegenstand.
- **Kubernetes RBAC:** ausschließlich Bindungen von Subjekten an vorhandene Rollen bzw. Cluster-Rollen; Geltungsbereich
  ist ein Cluster, in dem Rollenbindungen je Namespace oder nach Konfiguration clusterweit gelten. Ein Benutzer- oder
  Gruppenname, der mit `system:` beginnt (ohne Groß-/Kleinschreibung), wird nie als Benutzer oder Gruppe zugeordnet
  oder angelegt, auch nicht mit der Erklärung des Betreibers nach LH-FA-05 n): Kein Auftrag gibt ihm eine Bindung, er
  endet im dauerhaften Fehlerstatus, und auch die Bestandsaufnahme ordnet ihn nicht zu (LH-FA-46).
- **HashiCorp Vault:** Entities und Gruppen sowie deren Zuordnung zu vorhandenen Policies; Geltungsbereich ist ein
  Namespace bzw. ein Mount. Besteht unmittelbar vor dem Anlegen eine Entity bzw. Gruppe gleichen Namens (ohne
  Groß-/Kleinschreibung), legt das System nichts an und überschreibt sie nicht; sie gilt als vorhandenes Objekt
  (LH-FA-05 j)). Die Zusage gilt nicht für ein Objekt, das ein anderer zwischen diesem Lesen und dem Anlegen anlegt: Das
  System überschreibt es dann und führt es als angelegt. Gruppen legt und ändert das System allein, wenn ihr Name mit
  dem Namenspräfix beginnt (ohne Groß-/Kleinschreibung), das die Abbildung festlegt; eine Abbildung, deren Positivliste
  eine andere Gruppe nennt, wird abgewiesen. Nach der Pflichtkonfiguration (LH-FA-05 e)) ist der technischen Identität
  ihre eigene Entity über Kennung und Namen verwehrt, und das System liest und ändert sie nicht. Voraussetzung ist, dass
  keine Gruppe unter dem Namenspräfix eine Policy außerhalb der Positivliste trägt oder Mitglied einer Gruppe ist, die
  eine solche trägt, und dass keine Policy Rechte aus den Metadaten einer Entity oder Gruppe ableitet; das System prüft
  das nicht.
  Nicht zugesagt ist, dass das System unter der Pflichtkonfiguration die Policies einer Entity oder Gruppe ändert oder
  entzieht, die eine Policy außerhalb der Positivliste trägt; ein solcher Auftrag gilt nie als erfolgreich, und seine
  übrigen Entzüge führt das System aus (LH-FA-05 p)).

Das System ist dabei ausschließlich Client des jeweiligen Ziels.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung erzeugt einen Provisionierungsauftrag für ein
  Cloud- oder Infrastruktur-Ziel. Wenn: der Connector ihn ausführt. Dann: ist die Zuordnung im Ziel umgesetzt, der
  Connector hat den Zielzustand durch Lesen verifiziert, und der Auftrag speichert die externe Kennung des Zielobjekts
  ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, eine im Ziel bereits vorhandene Zuordnung, ein Rate Limit oder
  Throttling des Ziels, ein seitenweise gelieferter Zielbestand oder eine nur eventual-consistent sichtbare Änderung des
  Ziels. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte
  fachliche Wirkung, die Verifikation wartet im Rahmen der Retry-Policy auf die Sichtbarkeit der Änderung, und der
  Abgleich berücksichtigt den gesamten Zielbestand.
- **Negative:** Gegeben: Ungültige oder abgelaufene Zugangsdaten des Connectors, eine Zuordnung, die die Rechte des
  Connectors übersteigen würde, eine im Ziel nicht vorhandene Rolle oder Policy, eine vom Ziel abgelehnte Operation, ein
  Auftrag auf ein nicht verwaltetes Zielobjekt, eine Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach
  der Operation vom Sollzustand abweicht. Wenn: der Auftrag ausgeführt wird. Dann: endet er nach der Zuordnung in
  LH-FA-05 (Rechtegrenze, fehlende Rolle oder Policy, abgelehnte Operation, ungültige Zugangsdaten und fehlende
  Transportabsicherung im dauerhaften Fehlerstatus; ein auch nach erschöpften Wiederholungen weiterhin abweichender
  Zielzustand in Quarantäne), nicht in stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung wird nicht
  aufgebaut; der Connector legt weder Rollen, Berechtigungssätze noch Policies selbst an noch erweitert er seine eigenen
  Rechte; Zugangsdaten erscheinen weder in Fehlermeldungen noch in Protokollen.
- **Negative (Authentisierung):** Gegeben: Eine Connector-Konfiguration hinterlegt einen langlebigen statischen
  Schlüssel statt einer Workload-Identität. Wenn: die Konfiguration validiert wird. Dann: wird sie abgewiesen; es wird
  keine Verbindung zum Ziel aufgebaut.
- **Negative (vorhandenes Vault-Objekt):** Gegeben: Ein Vault-Ziel ohne eingeschaltete automatische Erstübernahme mit
  einer nicht verwalteten Entity bzw. Gruppe, deren Name sich vom Abgleichswert allein in der Groß-/Kleinschreibung
  unterscheidet. Wenn: der anlegende Auftrag ausgeführt wird. Dann: endet er im dauerhaften Fehlerstatus, das Objekt
  bleibt unverändert, und es entsteht kein zweites.
- **Boundary (Vault-Namenspräfix):** Gegeben: Ein Vault-Ziel unter der Pflichtkonfiguration. Wenn: eine Abbildung
  vorgelegt wird, deren Positivliste eine Gruppe ohne das Namenspräfix nennt, und wenn eine Gruppe mit dem Präfix
  angelegt, ihr eine Policy zugeordnet und wieder entzogen wird. Dann: wird die Abbildung abgewiesen, und die Änderungen
  an der Gruppe sind umgesetzt und durch Lesen verifiziert.
- **Boundary (Vault, eigene Entity):** Gegeben: Ein Vault-Ziel unter der Pflichtkonfiguration. Wenn: eine
  Bestandsaufnahme läuft. Dann: endet sie erfolgreich und führt die Entity der technischen Identität als solche, ohne
  dass das System sie liest.
- **Negative (Vault, fremde Policy):** Gegeben: Eine verwaltete Entity mit einer Policy der Positivliste, einer
  außerhalb von ihr und der Mitgliedschaft in einer Gruppe der Positivliste. Wenn: ein Auftrag die gelistete Policy und
  die Mitgliedschaft entzieht. Dann: ist die Mitgliedschaft entzogen, die Policies der Entity sind unverändert, und der
  Auftrag gilt nicht als erfolgreich.
- **Negative (vorhandenes Objekt in AWS IAM Identity Center):** Gegeben: Ein nicht verwalteter Benutzer und eine nicht
  verwaltete Gruppe mit den Namen, die der Sollzustand verlangt. Wenn: die automatische Erstübernahme für das Ziel
  vorgelegt wird und die Aufträge ausgeführt werden. Dann: wird die Vorlage abgewiesen, die Aufträge enden im
  dauerhaften Fehlerstatus, und beide Objekte bleiben unverändert.

**Out-of-Scope:** Deaktivieren und Löschen von Identitäten im Ziel; Anlage und Änderung der Rollen-, Berechtigungssatz-
und Policy-Definitionen im Ziel (nur die Zuordnung von Identitäten zu vorhandenen Definitionen), bei AWS IAM auch
Inline- und Trust-Policies, Zugangsschlüssel und Anmeldeprofile der Benutzer sowie jede Änderung des Inhalts einer
Policy oder Rolle (das Anhängen und Lösen einer vorhandenen verwalteten Policy ist Gegenstand); Verwaltung von Secrets,
Schlüsseln, Workloads und sonstigen Ressourcen des Ziels; Zugriff auf Secret-Inhalte; Verwaltung oder Synchronisation
von Passwörtern der Zielbenutzer; Verwaltung mehrerer Konten, Mandanten oder Cluster über die konfigurierten
Geltungsbereiche hinaus; eine globale ACID-Transaktion mit dem Ziel; generische Cloud-Verwaltung im BLF-Kern.

---

#### LH-FA-31 — JDBC-/Datenbank-Connector als Provisionierungsziel

**Beschreibung:** Eine relationale Datenbank eines beliebigen Fachsystems (nicht nur der Anwendung, die das Framework
einbettet) ist ein Provisionierungsziel (LH-FA-05 f)): Ein Connector setzt kataloggesteuerte Änderungen an Benutzern und
Rollen über JDBC um und verifiziert den Zielzustand (Randbedingung: LH-RB-11).

- a) Gegenstand ist je konfiguriertem Ziel entweder die Verwaltung von Datenbankkonten und -rollen oder von Benutzer-
  und Rollenzeilen in Tabellen der Zieldatenbank, und zwar je Abbildungsart: bei Benutzer- und Rollenzeilen das Anlegen,
  Ändern und Löschen von Zeilen, das Setzen eines in der Abbildung benannten Statuskennzeichens (Aktivieren und
  Deaktivieren) sowie das Zuordnen und Entziehen von Rollenzuordnungen; bei Datenbankkonten und -rollen das Anlegen,
  Ändern und Löschen von Konten, das Sperren und Freigeben der Anmeldung (Deaktivieren und Aktivieren) sowie das
  Zuordnen und Entziehen von Rollenmitgliedschaften.
- b) Gelöscht wird nur auf ausdrückliche Anforderung des Sollzustands und nur, wenn die Abbildung das Löschen zulässt;
  das Leaver-Verhalten ist das Deaktivieren, wo die Abbildung es vorsieht, sonst der Entzug der Zuordnungen; wann der
  Sollzustand Deaktivieren, Aktivieren oder Löschen verlangt, legt der Lebenszyklus der Identität fest (LH-FA-32).
- c) Geltungsbereich sind die Tabellen der Abbildung bzw. die Konten und Rollen ihrer Positivliste in einer Datenbank.
- d) Die Abbildung auf Tabellen, Spalten bzw. Datenbankrollen ist deklarative Konfiguration des Connectors; das System
  führt keine vom Kunden formulierten SQL-Anweisungen aus (LH-QA-01).
- e) Unterstütztes Produkt ist PostgreSQL (LH-RB-11); die Verwaltung von Datenbankkonten und -rollen ist nur dafür
  vorgesehen.
- f) Die technische Datenbankrolle des Connectors erhält nach der Pflichtkonfiguration (LH-FA-05 e)) nur die Rechte,
  die die Abbildung braucht, soweit das Ziel das trennt, und ihre Zugangsdaten bezieht das Framework über den Port zur
  Secret-Verwaltung ([Glossar](#glossar-secret-verwaltung)).
- g) Die Kriterien gelten für den JDBC-Connector (Ziel: je unterstütztem Produkt eine Datenbank); Erstübernahme,
  Fremdbestand und Rechtegrenze richten sich nach LH-FA-05 und dem Kriterium „Erstübernahme“ in LH-FA-25.
- h) Der Entzug einer Rollenmitgliedschaft eines Datenbankkontos gilt erst als ausgeführt, wenn das Konto die Rolle
  nicht mehr unmittelbar führt, gleich wer sie vergeben hat. Bleibt eine Mitgliedschaft bestehen, die ein anderer
  vergeben hat, gilt der Auftrag nie als erfolgreich und endet im dauerhaften Fehlerstatus; die übrigen verlangten
  Änderungen, auch das Sperren der Anmeldung, führt das System aus, neue Rechte ausgenommen (LH-FA-05 p)).
- i) Tabellen-, Spalten- und Schemanamen der Abbildung und bei Datenbankkonten und -rollen auch Konto- und Rollennamen,
  die länger als 63 Byte (UTF-8) sind, weist das System ab, bevor es dafür die Datenbank aufruft.
- j) Die Kennung eines Datenbankkontos ist nicht sein Name: Ein gelöschtes und unter gleichem Namen neu angelegtes Konto
  ist ein anderes Konto (LH-FA-05 o)). Die Zusage gilt nicht für ein Konto, das während eines schreibenden Auftrags
  gelöscht und unter gleichem Namen neu angelegt wird. Voraussetzung ist, dass die Datenbank die Kennung eines
  verwalteten Kontos behält; erhält es eine neue, etwa nach einem Neuaufbau der Datenbank, gilt es als anderes Konto,
  und Sperre und Austritt gelten als ausgeführt, während es aktiv sein kann.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder einer Rollenzuordnung
  erzeugt einen Provisionierungsauftrag für ein Datenbank-Ziel mit gültiger Abbildung. Wenn: der Connector ihn ausführt.
  Dann: ist die Änderung in der Datenbank umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert, und der
  Auftrag speichert die Schlüssel des Zielobjekts ohne Secrets.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, ein bereits vorhandener Datensatz bzw. eine bereits vorhandene
  Rollenzuordnung, ein Sperr- oder Deadlock-Konflikt in der Datenbank oder ein Zielbestand, der nur seitenweise gelesen
  werden kann. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine doppelte
  fachliche Wirkung, jede Mutation läuft in einer lokalen Transaktion der Zieldatenbank, verlangte Entzüge in einer
  eigenen vor den übrigen Änderungen (LH-FA-05 p)), und der Abgleich berücksichtigt den gesamten Zielbestand.
- **Negative:** Gegeben: Ungültige Zugangsdaten, fehlende Datenbankrechte, eine Constraint-Verletzung in der
  Zieldatenbank, ein Attributwert mit SQL-Injection-Payload, ein nicht in der Abbildung konfigurierter Tabellen- oder
  Spaltenname, ein Löschauftrag, den die Abbildung nicht zulässt, ein Auftrag auf ein nicht verwaltetes Zielobjekt, eine
  Verbindung ohne Transportabsicherung oder ein Zielzustand, der nach der Operation vom Sollzustand abweicht. Wenn: der
  Auftrag ausgeführt wird.
  - a) Dann: endet er nach der Zuordnung in LH-FA-05 (ungültige Zugangsdaten, fehlende Datenbankrechte,
    Constraint-Verletzung, Verstoß gegen die Abbildung einschließlich nicht zugelassenem Löschen, Auftrag auf ein nicht
    verwaltetes Zielobjekt und fehlende Transportabsicherung im dauerhaften Fehlerstatus; ein auch nach erschöpften
    Wiederholungen weiterhin abweichender Zielzustand in Quarantäne), nicht in stillschweigendem Erfolg;
  - b) Attributwerte werden ausschließlich als Parameter übergeben, nie als SQL-Text ausgeführt;
  - c) Bezeichner stammen nur aus der validierten Abbildung und werden, auch wo das Produkt keine Parameter zulässt
    (etwa in Verwaltungsanweisungen für Datenbankkonten und -rollen), nur nach Validierung gegen die Abbildung und
    produktgerechter Quotierung verwendet, nie als vom Kunden formulierter SQL-Text;
  - d) eine Verbindung ohne Transportabsicherung wird nicht aufgebaut; Zugangsdaten erscheinen weder in Fehlermeldungen
    noch in Protokollen.
- **Negative (fremd vergebene Mitgliedschaft):** Gegeben: Ein verwaltetes Datenbankkonto mit einer Rolle, die außer dem
  Connector auch der Betrieb vergeben hat, und eines, dem sie allein der Betrieb vergeben hat. Wenn: der Entzug
  ausgeführt wird. Dann: gilt keiner der Aufträge als erfolgreich, beide enden im dauerhaften Fehlerstatus, die vom
  Connector vergebene Mitgliedschaft ist entfernt, und eine zugleich verlangte neue Mitgliedschaft ist nicht gesetzt.
- **Negative (zu langer Name):** Gegeben: Ein vorhandenes Datenbankkonto mit einem 63 Byte langen Namen und ein
  Sollzustand mit einem längeren Namen, der mit diesem beginnt. Wenn: der Auftrag ausgeführt wird. Dann: endet er im
  dauerhaften Fehlerstatus ohne Aufruf der Datenbank, und das Konto bleibt unverändert.
- **Boundary (neu angelegtes Datenbankkonto):** Gegeben: Ein verwaltetes Datenbankkonto, das jemand löscht und unter
  gleichem Namen neu anlegt. Wenn: die Identität gesperrt, die Sperre aufgehoben und ihr eine weitere Rolle zugewiesen
  wird. Dann: erhält und verliert das neue Konto nichts, die Sperre gilt als ausgeführt, und die folgenden Aufträge
  verletzen die Rechtegrenze (LH-FA-05 o)).

**Out-of-Scope:** Vom Kunden formulierte SQL-Anweisungen, Skripte oder Stored Procedures; Schemaänderungen an den
Daten der Zieldatenbank (Tabellen, Spalten, Indizes) und ihre Migrationen, wobei die Verwaltung von Datenbankkonten
und -rollen Gegenstand dieser Anforderung ist und von diesem Ausschluss nicht erfasst wird; Verwaltung oder
Synchronisation von Passwörtern der Zielbenutzer; Zugriff auf Daten außerhalb der konfigurierten Abbildung; verteilte
(XA-)Transaktionen und eine globale ACID-Transaktion mit dem Ziel; generische Datenbankverwaltung im BLF-Kern.

---

#### LH-FA-32 — Lebenszyklus der Identität

**Beschreibung:** Jede Identität des Systems hat einen Zustand: `PLANNED`, `ACTIVE`, `DISABLED` oder `DELETED`; eine neu
angelegte Identität ist `ACTIVE`, mit einem künftigen Eintrittsdatum `PLANNED` (LH-FA-48). `PLANNED` bedeutet, dass der
Eintritt bevorsteht: Die Identität hat in keinem Ziel ein Konto. Der Zustand `DISABLED` trägt als Pflichtangabe den
Grund der Deaktivierung (`lifecycleReason`), eine geschlossene, codierte Menge ohne Freitext: `LEFT` (Austritt),
`TEMPORARY_ABSENCE` (Beurlaubung, Elternzeit, unbezahlter Urlaub oder Sabbatical; optional mit Rückkehrdatum) und
`SECURITY_HOLD` (Sicherheitssperre). Der Name `lifecycleReason` ist vom Ursachencode eines Provisionierungsauftrags
(LH-FA-05) unabhängig. Der Zustand `DELETED` bedeutet, dass die verwalteten Konten der Identität in den Zielen gelöscht
sind, soweit Gegenstand und Abbildung des Ziels das Löschen zulassen; die Identität selbst bleibt im System bestehen,
ihr Löschen regelt LH-FA-02 mit LH-RB-12. Zustand und Grund bestimmen den Sollzustand der verwalteten Konten in jedem
Ziel (LH-FA-05, LH-FA-25, LH-FA-28 bis LH-FA-31, LH-FA-44, LH-FA-54); ein Connector kennt und wertet den Grund nicht,
und der Grund wird in keinem Zielsystem gespeichert. Jeder Übergang unterliegt der Policy (Deny-by-default, LH-FA-06);
ausgenommen sind zeitgesteuerte Übergänge (LH-FA-50 g)) und das Anwenden des Einschränkungsprotokolls nach einem Restore
(LH-FA-55 d)). Wirkung je Grund:

- **`LEFT`:** Die Zuordnungen der Identität werden entzogen, und offene Zugriffsanfragen zu ihr als Begünstigter
  scheitern sofort (LH-FA-39 j)). Verwaltete Konten werden deaktiviert; in einem Ziel, das kein Deaktivieren kennt, ist
  der Zugang durch den Entzug der Zuordnungen im Ziel beendet. Nach Ablauf der Löschfrist wird der Sollzustand der
  Konten `DELETED`, sofern Gegenstand und Abbildung des Ziels das Löschen zulassen; sonst bleibt das Konto deaktiviert
  bzw. die Zuordnung im Ziel entzogen. Eine Rückkehr, auch eine vorab datierte (LH-FA-48 f)), vor Ablauf der Löschfrist
  reaktiviert dieselben Konten (gleiche Kennungen im Ziel); eine Rückkehr nach der Löschung legt für dieselbe Identität
  neue Konten an (Erstübernahme und Abgleichsmerkmal nach LH-FA-25). Entzogene Zuordnungen werden bei einer Rückkehr
  nicht wiederhergestellt; sie ergeben sich neu aus dem Regelkatalog und neuen Zuweisungen. Für Beziehungen, Stellungen
  und Ausnahmen gilt „Ruhende Beziehungen“. Ein Austritt gilt nach einem Restore (LH-QA-08) auch, wenn er im
  Verlustfenster liegt.
- **`TEMPORARY_ABSENCE`:** Die Zuordnungen bleiben im System erhalten. Verwaltete Konten werden deaktiviert, in einem
  Ziel ohne Deaktivieren sind die Zuordnungen im Ziel entzogen, solange die Identität deaktiviert ist. Konten werden aus
  diesem Grund nie automatisch gelöscht. Mit Rückkehrdatum wird die Identität zu Beginn dieses Tages automatisch
  reaktiviert (zeitgesteuerter Übergang), ohne Rückkehrdatum nur manuell. Setzen und Ändern des Rückkehrdatums brauchen
  dieselbe Berechtigung wie die Reaktivierung (Deny-by-default, LH-FA-06).
- **`SECURITY_HOLD`:** Die Zuordnungen bleiben im System erhalten. Verwaltete Konten werden wie bei `TEMPORARY_ABSENCE`
  deaktiviert und nie automatisch gelöscht. Die Sperre wird nur durch den Security Officer aufgehoben
  ([Glossar](#glossar-security-officer)), der die Bedingung nach LH-FA-06 j) erfüllt, weder durch den Principal, der die
  Sperre ausgelöst hat, noch durch einen anderen derselben Person, und nicht für eine Identität der eigenen Person
  (Vier-Augen-Regel, LH-FA-06 k)). Das Aufheben reaktiviert die Identität. Die Sperre der Identität einer Person selbst,
  nicht die einer von ihr verantworteten Dienstidentität, beendet die von ihr festgelegten Vertretungen (LH-FA-39 l)),
  und offene Änderungen, die die Person vorgelegt hat, werden währenddessen nicht freigegeben (LH-FA-06 m)). Eine
  Sicherheitssperre gilt nach einem Restore (LH-QA-08) auch, wenn sie im Verlustfenster liegt; ein Aufheben im
  Verlustfenster setzt keine Sperre, hebt aber eine im Sicherungsstand bestehende nicht auf; das Aufheben bleibt dem
  Principal, der sie ausgelöst hat, und seiner Person verwehrt (LH-FA-55 b) und e)); ist die Angabe zum Auslöser
  ungültig oder fehlt ihr Schlüssel endgültig, heben zwei Security Officer verschiedener Personen sie gemeinsam auf, und
  ob einer von ihnen der Auslöser ist, bleibt dann ungeprüft; ist der Schlüssel nur zeitweise nicht erreichbar, wird das
  Aufheben abgewiesen und kann wiederholt werden (LH-FA-55 e)).

**SAP SuccessFactors:** Im Ziel SAP SuccessFactors mit dem ausgelieferten Connector (LH-FA-54), und in keinem anderen
Ziel, wirken die Gründe und die Löschfrist nicht:
Für eine Identität in `DISABLED` oder `DELETED` schreibt das System dort nichts, und die Person und ihr Benutzer
bleiben, wie sie sind.

**Active Directory:** Ein dort neu angelegtes Konto ist deaktiviert und ohne Passwort, auch bei einer Rückkehr nach der
Löschung; Passwort und erstes Aktivieren sind Sache des Betriebs der Active Directory (LH-FA-44 d)). Das spätere
Deaktivieren und Reaktivieren nach dem Lebenszyklus führt das Framework aus; aktiviert es das Konto nach LH-FA-44 d)
nicht oder lehnt das Verzeichnis eine Reaktivierung ab, endet der Auftrag im dauerhaften Fehlerstatus (LH-FA-05), und
der Zustand der Identität im System bleibt `ACTIVE`.

**Wechsel mit `PLANNED`:** Von `PLANNED` wechselt eine Identität nach `ACTIVE` (Eintritt, LH-FA-48) oder nach
`DISABLED` mit `LEFT` oder `SECURITY_HOLD`; `TEMPORARY_ABSENCE` und `DELETED` sind von dort nicht zulässig. Wird eine
Identität reaktiviert, deren Eintrittsdatum noch künftig ist, ist sie `PLANNED` statt `ACTIVE`. Eine Identität, die
schon `ACTIVE` war, wird nie `PLANNED`.

**Löschfrist:** Die Löschfrist beginnt mit dem Übergang nach `DISABLED` mit dem Grund `LEFT`, bei einem nach einem
Restore angewendeten Austritt mit dem Zeitpunkt seines Eintrags im Einschränkungsprotokoll (LH-FA-55 e)). Sie ist je
Installation konfigurierbar (ganze Tage, mindestens ein Tag; ein kürzerer Wert wird abgewiesen), gilt in jedem
Mandanten, und ihr Default ist dokumentiert. Ein zeitgesteuerter Übergang prüft fällige Fristen und Rückkehrdaten; er
ist idempotent und auditiert, und ein fälliger Übergang, der während eines Ausfalls fällig wurde, wird nach dem
Wiederanlauf nachgeholt; nach einem Restore gilt LH-FA-48 e). Zulässige Wechsel des Grundes sind `TEMPORARY_ABSENCE`
nach `LEFT` (die Frist beginnt mit dem Wechsel neu), `TEMPORARY_ABSENCE` nach `SECURITY_HOLD` (das Rückkehrdatum
entfällt, und die Sperre gilt als von dem Principal ausgelöst, der den Grund wechselt) und `SECURITY_HOLD` nach `LEFT`
(dieser nur unter den Bedingungen des Aufhebens einer Sicherheitssperre, damit zwischen Sperre und Austritt kein Konto
aktiv wird); jeder andere Wechsel setzt zuerst die Reaktivierung voraus. Eine Rückkehr oder Reaktivierung bricht die
Frist ab. **Audit:** Jeder Übergang, auch ein zeitgesteuerter, ist ein Audit-Ereignis mit Zustand vorher und nachher,
Grund, gegebenenfalls Rückkehrdatum und dem auslösenden Principal; ein Fristablauf, ein Eintritts-, Austritts-,
Wiedereintritts- oder Rückkehrdatum und das Anwenden des Einschränkungsprotokolls (LH-FA-55 d)) erscheinen als Auslöser
„System“. Ein Übergang aus einem Lauf einer führenden Quelle nennt zusätzlich die Quelle (LH-FA-45 g)). Das Ereignis
trägt nur Kennungen und den codierten Grund (LH-RB-12). **Mandant:** Jede Identität gehört genau einem Mandanten
(LH-FA-36). Der zeitgesteuerte Übergang wirkt im Mandanten der Identität und ruht, solange dieser gesperrt ist
(LH-FA-37); die Rolle Security Officer wird je Mandant vergeben.

**Ruhende Beziehungen:** Mit dem Übergang nach `DISABLED` mit `LEFT` und weiter im Zustand `DELETED`
[ruhen](#glossar-ruhende-beziehung) die Beziehungen der Identität, aus denen sich Rechte ergeben können, auch in dieser
Zeit angelegte, und ihre Stellung als Vorgesetzte (LH-FA-47), als Verantwortliche für Rollen und als benannte
Genehmigende von Rollen und Zugriffsangeboten (LH-FA-47 d), LH-FA-52 c); beides über die ihr zugeordneten Principals)
und als Verantwortliche für Dienstidentitäten (LH-FA-38, LH-FA-49): Aus ihnen folgt keine Erlaubnis, und niemand
handelt oder genehmigt aus ihnen; Verbote wirken weiter. Ausnahmen der Funktionstrennung, die die Identität nennen oder
deren Person sie ist, enden (LH-FA-40). Nach einer Rückkehr, auch einer vorab datierten, wirkt eine ruhende Beziehung
oder Stellung erst, wenn ein berechtigter Principal (Deny-by-default, LH-FA-06), der nicht dieselbe Person ist (LH-FA-06
k)) und die Bedingung nach LH-FA-06 j) erfüllt, sie bestätigt; für eine Dienstidentität wird die Verantwortliche neu
benannt (LH-FA-49 b)). Der Bestätigende gehört weder zur Person der zurückgekehrten Identität noch zu der der anderen an
der Beziehung beteiligten Identität. Wird eine ruhende Beziehung oder Stellung entfernt, ruht auch eine danach erneut
angelegte gleiche (gleiche Art zwischen denselben Objekten), bis sie so bestätigt ist. Wer die Stellung einer
Vorgesetzten bestätigt, gilt zusätzlich zu dem, der sie zuletzt gesetzt hat, als solcher (LH-FA-47 c)). Vom Framework
selbst geführte Beziehungen zu Zielkonten verschaffen keine Rechte und ruhen nicht. Stellungen, die an einem Principal
hängen, etwa die Verantwortung für eine Rolle, ruhen auch nach dem Löschen der Identität weiter; ihr Vermerk benennt den
Principal nur durch eine nicht rückrechenbare Angabe, und wird derselbe Principal erneut zugeordnet, wirken sie erst
nach der Bestätigung. Jede Bestätigung ist auditiert.

**Zeitzone:** Die Kalendertage des Lebenszyklus (Rückkehr-, Eintritts-, Austritts- und Wiedereintrittsdatum) gelten in
einer Zeitzone der Installation (konfigurierbar, Default UTC; eine unbekannte Zeitzone wird abgewiesen). Ein Tag beginnt
mit seinem ersten Zeitpunkt in dieser Zeitzone, auch wenn eine Zeitumstellung Mitternacht überspringt oder doppelt
entstehen lässt. Eine Änderung der Zeitzone ist im Audit jedes Mandanten erfasst und gilt für noch nicht wirksame Daten.

**Akzeptanzkriterien:**

- **Happy Path (Austritt und Löschung):** Gegeben: Eine aktive Identität mit Zuordnungen und je einem verwalteten Konto
  in einem Ziel, das das Deaktivieren kennt und dessen Abbildung das Löschen zulässt; die Löschfrist ist konfiguriert.
  Wenn: ein berechtigter Principal die Identität mit dem Grund `LEFT` deaktiviert und danach die Löschfrist abläuft.
  Dann: sind die Zuordnungen entzogen und das Konto im Ziel deaktiviert und durch Lesen verifiziert; mit Fristablauf ist
  das Konto gelöscht und nach der Verifikation nicht mehr vorhanden, die Identität steht im Zustand `DELETED` und bleibt
  im System bestehen; beide Übergänge sind mit Zustand vorher und nachher, Grund und Auslöser im Audit nachvollziehbar,
  der Fristablauf mit dem Auslöser „System“.
- **Happy Path (Beurlaubung):** Gegeben: Eine aktive Identität mit Zuordnungen und verwaltetem Konto. Wenn: sie mit dem
  Grund `TEMPORARY_ABSENCE` und einem Rückkehrdatum deaktiviert wird und das Rückkehrdatum eintritt. Dann: bleiben die
  Zuordnungen während der Beurlaubung im System erhalten, das Konto ist deaktiviert und wird nicht gelöscht; zu Beginn
  des Rückkehrdatums ist die Identität `ACTIVE`, und dasselbe Konto ist wieder aktiviert (gleiche Kennung im Ziel, kein
  zweites Konto); der Übergang ist mit dem Auslöser „System“ im Audit.
- **Happy Path (Sicherheitssperre):** Gegeben: Eine Identität im Zustand `DISABLED` mit dem Grund `SECURITY_HOLD`,
  ausgelöst von Principal A; der Security Officer ist ein Principal B einer anderen Person. Wenn: B die Sperre aufhebt.
  Dann: ist die Identität `ACTIVE`, dasselbe Konto ist wieder aktiviert, die Zuordnungen waren durchgehend erhalten, und
  das Aufheben ist mit B als Auslöser im Audit.
- **Boundary (Rückkehr vor Fristablauf):** Gegeben: Eine Identität im Zustand `DISABLED` mit dem Grund `LEFT`, deren
  Löschfrist noch nicht abgelaufen ist (ein Zeitpunkt unmittelbar vor dem Ablauf). Wenn: sie reaktiviert wird. Dann: ist
  sie `ACTIVE`, dasselbe Konto ist wieder aktiviert (gleiche Kennung im Ziel, kein zweites Konto), die Frist ist
  abgebrochen, die zuvor entzogenen Zuordnungen sind nicht wiederhergestellt, und der zeitgesteuerte Übergang löscht das
  Konto nicht mehr.
- **Boundary (Rückkehr nach Löschung):** Gegeben: Eine Identität im Zustand `DELETED` nach Fristablauf. Wenn: sie
  reaktiviert wird. Dann: ist sie `ACTIVE`, und für sie entsteht in jedem Ziel, für das ihr Sollzustand ein Konto
  verlangt, ein neues Konto nach den Regeln der Erstübernahme und des Abgleichsmerkmals (LH-FA-25); die Identität im
  System ist dieselbe, die gelöschten Konten werden nicht wiederhergestellt.
- **Boundary (Löschfrist):** Gegeben: Eine Löschfrist von genau einem Tag und eine Identität, die mit dem Grund `LEFT`
  deaktiviert wurde. Wenn: der zeitgesteuerte Übergang unmittelbar vor und unmittelbar nach Ablauf des Tages läuft.
  Dann: löscht er vor dem Ablauf nichts und danach genau einmal; ein wiederholter Lauf des zeitgesteuerten Übergangs
  erzeugt keine weitere Wirkung und kein zweites Audit-Ereignis für denselben Übergang.
- **Boundary (Löschen nicht zugelassen):** Gegeben: Eine Identität mit dem Grund `LEFT`, deren Konto in einem Ziel
  liegt, dessen Abbildung das Löschen nicht zulässt (oder dessen Gegenstand es nicht vorsieht). Wenn: die Löschfrist
  abläuft. Dann: ist die Identität `DELETED`, das Konto in diesem Ziel bleibt deaktiviert bzw. die Zuordnung entzogen
  und wird nicht gelöscht; es entsteht kein Provisionierungsauftrag, der das Löschen versucht, und das Audit-Ereignis
  weist das Ziel als nicht gelöscht aus.
- **Boundary (Rückkehrdatum):** Gegeben: Eine Deaktivierung mit dem Grund `TEMPORARY_ABSENCE`. Wenn: als Rückkehrdatum
  der Tag nach der Deaktivierung angegeben, später geändert oder entfernt wird. Dann: wird das Datum des folgenden Tages
  akzeptiert und wirkt zu Beginn dieses Tages; ein geändertes Datum ersetzt das bisherige, ein entferntes Datum macht
  die Reaktivierung zu einer manuellen; jede dieser Änderungen ist im Audit.
- **Boundary (Wechsel des Grundes):** Gegeben: Eine Identität mit dem Grund `TEMPORARY_ABSENCE` und Rückkehrdatum. Wenn:
  der Grund auf `LEFT` wechselt. Dann: sind die Zuordnungen mit dem Wechsel entzogen, das Rückkehrdatum entfällt (keine
  automatische Reaktivierung), die Löschfrist beginnt mit dem Wechsel, und der Wechsel ist mit dem früheren und dem
  neuen Grund im Audit.
- **Boundary (Wechsel in die Sicherheitssperre):** Gegeben: Eine Identität mit dem Grund `TEMPORARY_ABSENCE` und
  Rückkehrdatum. Wenn: Principal A den Grund auf `SECURITY_HOLD` wechselt und danach das frühere Rückkehrdatum eintritt.
  Dann: entfällt das Rückkehrdatum mit dem Wechsel, der zeitgesteuerte Übergang reaktiviert die Identität nicht, die
  Konten bleiben deaktiviert, die Sperre hebt nur ein anderer Principal als A mit der Rolle Security Officer auf, und
  der Wechsel ist mit dem früheren und dem neuen Grund im Audit.
- **Boundary (Ausfall des zeitgesteuerten Übergangs):** Gegeben: Ein Rückkehrdatum und eine Löschfrist werden während
  eines Ausfalls des Systems fällig. Wenn: das System wieder läuft. Dann: werden beide Übergänge nachgeholt, jeder genau
  einmal.
- **Negative (Aufheben durch den Auslöser):** Gegeben: Eine Sicherheitssperre, ausgelöst von Principal A, der zugleich
  die Rolle Security Officer trägt. Wenn: A oder ein anderer Principal der Person von A die Sperre aufheben oder durch
  einen Wechsel des Grundes nach `LEFT` ersetzen will, oder jemand die Sperre einer von ihm verantworteten
  Dienstidentität aufhebt. Dann: wird das Aufheben abgelehnt; die Identität bleibt `DISABLED` mit dem Grund
  `SECURITY_HOLD`, das Konto bleibt deaktiviert, und der Versuch ist als Audit-Ereignis erfasst.
- **Negative (Aufheben ohne Rolle):** Gegeben: Eine Sicherheitssperre und ein Principal ohne die Rolle Security Officer.
  Wenn: er die Sperre aufheben oder die Identität reaktivieren will. Dann: wird die Anfrage mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen, und der Versuch ist als Audit-Ereignis erfasst.
- **Negative (Rückkehrdatum ohne Berechtigung):** Gegeben: Ein Principal, der deaktivieren, aber nicht reaktivieren
  darf. Wenn: er ein Rückkehrdatum setzt oder ändert. Dann: wird er mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Änderung abgewiesen, und der Versuch ist auditiert.
- **Negative (Zustand und Grund):** Gegeben: Eine Deaktivierung ohne Grund, mit einem Grund außerhalb der drei Werte
  (auch als Freitext), mit einem Rückkehrdatum bei einem anderen Grund als `TEMPORARY_ABSENCE`, mit einem Rückkehrdatum
  am Tag der Deaktivierung oder davor, oder ein nicht vorgesehener Übergang (etwa von `ACTIVE` nach `DELETED` oder
  `PLANNED`, von `PLANNED` nach `DELETED` oder nach `DISABLED` mit `TEMPORARY_ABSENCE`, von `DELETED` nach `DISABLED`
  oder ein Wechsel des Grundes außer den zulässigen Wechseln). Wenn: sie angefordert wird. Dann: wird sie mit einem
  strukturierten Validierungsfehler abgelehnt, dessen Hinweis zur Behebung (LH-QA-31) auf die dokumentierten Gründe
  verweist, ohne einen Grund, seinen Code oder den Namen `lifecycleReason` zu nennen; Zustand, Zuordnungen und Konten
  bleiben unverändert.
- **Negative (kein automatisches Löschen):** Gegeben: Identitäten mit dem Grund `TEMPORARY_ABSENCE` oder
  `SECURITY_HOLD`, deren Deaktivierung länger als die Löschfrist zurückliegt, und eine Identität mit dem Grund `LEFT`
  vor Ablauf ihrer Frist. Wenn: der zeitgesteuerte Übergang läuft. Dann: wird kein Konto gelöscht.
- **Negative (Löschfrist):** Gegeben: Eine konfigurierte Löschfrist unter einem Tag. Wenn: die Konfiguration übernommen
  werden soll. Dann: wird sie abgewiesen; die bisherige Konfiguration bleibt wirksam.
- **Negative (Datenschutz):** Gegeben: Identitäten mit jedem der drei Gründe und mit synthetischen Personendaten. Wenn:
  die Übergänge ausgeführt und Zielsysteme, Logs, Telemetrie und Fehlermeldungen geprüft werden. Dann: enthalten sie
  weder den Grund noch seinen Code noch den Namen `lifecycleReason`; der Grund steht nur im System und codiert im
  Audit-Ereignis (LH-RB-12).
- **Boundary (ruhende Beziehungen):** Gegeben: Eine Identität mit Gruppenmitgliedschaft und Eigentum, aus denen das
  Modell Rechte ableitet, die Vorgesetzte einer anderen und verantwortlich für eine Rolle ist und eine Ausnahme der
  Funktionstrennung hat. Wenn: sie austritt, währenddessen eine weitere solche Beziehung entsteht, und sie vorab datiert
  zurückkehrt. Dann: hat sie keine Rechte aus diesen Beziehungen, entscheidet nicht als Vorgesetzte oder
  Verantwortliche, und die Ausnahme ist beendet; erst nach der Bestätigung durch eine andere Person wirkt jeweils die
  bestätigte.
- **Negative (Bestätigung):** Gegeben: Eine ruhende Beziehung nach der Rückkehr. Wenn: die zurückgekehrte Person selbst,
  auch über eine von ihr verantwortete Dienstidentität, die andere an der Beziehung beteiligte Person, ein Principal
  ohne Erlaubnis oder ohne aktive Personenidentität bestätigt. Dann: wird jede Bestätigung abgewiesen und auditiert, und
  die Beziehung ruht.
- **Negative (neu angelegt):** Gegeben: Eine zurückgekehrte Identität mit einer ruhenden Stellung als Vorgesetzte. Wenn:
  sie oder jemand anderes die Beziehung entfernt und gleich neu anlegt. Dann: ruht auch die neue, bis sie bestätigt ist.
- **Boundary (ruhende Benennung am Angebot):** Gegeben: Zwei ausgetretene und zurückgekehrte Personen mit Erlaubnis
  der Policy zum Genehmigen, die eine vor ihrem Austritt in einem Zugriffsangebot als Genehmigende benannt, die andere
  während ihres Austritts durch eine freigegebene Änderung, und eine offene Anfrage auf das Angebot. Wenn: jede
  entscheidet, danach eine andere berechtigte Person die Benennungen bestätigt und erneut entschieden wird. Dann: wird
  jede Entscheidung vor der Bestätigung ohne Zustandsänderung abgewiesen und auditiert, und erst danach gelingt sie.
- **Boundary (Zeitzone):** Gegeben: Eine konfigurierte Zeitzone mit Zeitumstellung und Daten an den Tagen der
  Umstellung. Wenn: die Uhr die Tage erreicht. Dann: wirkt jedes Datum genau einmal zum ersten Zeitpunkt seines
  Kalendertags in dieser Zeitzone; eine unbekannte Zeitzone wird bei der Konfiguration abgewiesen.

**Out-of-Scope:** Antrags-, Genehmigungs- und Rezertifizierungsprozesse für Austritt, Beurlaubung und Sicherheitssperre:
Die Übergänge sind keine Zugriffsanfragen (LH-FA-39), und der Entzug der Zuordnungen nach `LEFT` braucht keine
Genehmigung; die Anbindung eines Personal- oder HR-Quellsystems über die Übernahme aus führenden Quellen hinaus
(LH-FA-45); andere Übergänge werden über die Schnittstellen des Systems angefordert; Freitext-Begründungen und weitere
Gründe als die drei genannten; das Löschen der Identität im System selbst (LH-FA-02, LH-RB-12); die Wiederherstellung
entzogener Zuordnungen bei einer Rückkehr; Konten im Ziel, die das System nicht verwaltet (LH-FA-05, Fremdbestand); die
Beendigung bereits ausgestellter Tokens und Sitzungen (LH-FA-25); die Benachrichtigung von Personen.

---

#### LH-FA-33 — Pseudonymisierung konfigurierbarer Attribute

**Beschreibung:** Die Deklaration eines Attributs am Typ (LH-FA-01) legt fest, ob sein Wert pseudonymisiert wird; welche
Attribute pseudonymisiert werden, entscheidet diese Deklaration im Code, nicht eine Eingabe zur Laufzeit.
Pseudonymisiert heißt: Der Wert wird durch ein Pseudonym ersetzt, das ohne Zusatzwissen nicht auf den Klartext
zurückführbar ist; das Zusatzwissen wird getrennt vom Objektzustand gehalten und gegen unbefugten Zugriff geschützt
([Glossar](#6-glossar): [Pseudonymisierung](#glossar-pseudonymisierung), [Pseudonym](#glossar-pseudonym),
[Zusatzwissen](#glossar-zusatzwissen-pseudonymisierung)). Die Deklaration wählt je Attribut eine von zwei Arten:
*stabil* (derselbe Klartext ergibt dasselbe Pseudonym; der Klartext ist aus dem Pseudonym nicht zurückführbar; die
Zusage gilt nicht gegen das Bestätigen eines bekannten Kandidatenwerts mit dem Zusatzwissen) oder *rückführbar* (der
Klartext ist nur mit dem Zusatzwissen und nur nach den Regeln dieser Anforderung zurückführbar). Pseudonymisierbar sind
Attribute vom Datentyp Text; berechnete Attribute sind es nicht.

**Wirkungsbereich:** Ein pseudonymisiertes Attribut erscheint als Klartext weder im Objektzustand und in der
Versionshistorie noch in Ereignissen (auch erneut zugestellten), Aufträgen und Exporten (auch als Grundlage von
Testdaten). Audit-Ereignisse, Logs, Telemetrie, Entscheidungsnachweise und Fehlermeldungen tragen den Wert eines
pseudonymisierten Attributs weder als Klartext noch als Pseudonym (für Audit-Ereignisse auch LH-FA-06 e)). Fragt das
Framework die Policy (LH-FA-50) zu einem noch nicht gespeicherten Wert eines pseudonymisierten Attributs, erhält sie
weder Klartext noch Pseudonym; für sie ist der Wert vorhanden und unbekannt (LH-FA-50 c)). Aus einem pseudonymisierten
Attribut bildet das Framework weder ein Abgleichsmerkmal noch eine externe Kennung noch den Namen eines Zielobjekts:
Eine Abbildung, die das täte, wird abgewiesen, und eine Einstellung, die es erlaubt, gibt es nicht. Welche Felder ein
eigener Connector zur Kennung macht, gilt nach seinen Angaben. Für Werte aus
einer führenden Quelle (LH-FA-45) gilt das ebenso, auch für ihre Berichte und für einen angehaltenen Lauf, bei der
Bestandsaufnahme (LH-FA-46) für die abgebildeten Attribute der Konten, die verwaltet sind oder mindestens eine Identität
treffen (LH-FA-46 e)). Der Klartext existiert nur im Speicher der Operation, die ihn entgegennimmt oder nach einer
Rückführung verwendet, und, bei einem rückführbaren Attribut, im getrennt gehaltenen Zusatzwissen. Ein Lesezugriff
liefert das Pseudonym; den Klartext liefert nur die Rückführung.

**Reihenfolge, Regeln und Abfragen:** Pflichtangabe, Datentyp, Wertebereich und Kardinalität (LH-FA-01) werden am
Klartext geprüft, bevor pseudonymisiert wird. Die deklarativen Regeln (LH-FA-03, LH-FA-12) sehen ein pseudonymisiertes
Attribut nur als Existenz und als Gleichheit mit einem anderen Wert desselben Attributs, nie als Klartext; ein Ausdruck,
der mehr verlangt, wird bei der Veröffentlichung abgewiesen. Abfragen auf einem pseudonymisierten Attribut sind auf die
Gleichheit mit einem Klartext-Suchwert beschränkt; Bereichs-, Teiltext-, Muster- und sortierte Abfragen gibt es nicht.
Eine solche Gleichheitsabfrage braucht zusätzlich zur Leseerlaubnis eine eigene ausdrückliche Berechtigung
(Deny-by-default, LH-FA-06), und jeder Aufruf, auch jeder abgewiesene, ist ein Audit-Ereignis ohne den gesuchten
Wert und ohne Pseudonym. Ausgenommen sind allein Aufrufe, die ohne Wirkung vor jedem Datenzugriff abgewiesen werden
(das Framework ist nicht initialisiert, die Korrelationskennung entspricht nicht ihrer Form, der Mandantenkontext fehlt
oder ist mehrdeutig, der Mandant ist unbekannt, gelöscht oder gesperrt), und der Ausfall der Datenhaltung. Weist ein
Driving Adapter den Aufruf ab, weil der Aussteller für den Mandanten nicht gilt, erfasst das allein das Audit der
Installation (LH-FA-36 a)). Eine
Netzschnittstelle nimmt den Suchwert allein im Inhalt der Anfrage an, nie in ihrer Adresse oder Anfragezeile; ein dort
genannter Wert liefert keinen Treffer. Nicht zugesagt sind eine Begrenzung der Zahl der Gleichheitsabfragen und dass die
Abweisung eines doppelten Werts an einem eindeutigen Attribut dessen Vorhandensein verbirgt.

**Rückführung:** Den Klartext eines rückführbaren Attributs erhalten nur ein ausdrücklich berechtigter Principal, der
Auftrag eines Provisionierungsziels, dessen Abbildung das Attribut nennt (LH-FA-05), und der Migrationsauftrag eines
Wechsels seines Schlüssels (c)). Jede Rückführung ist ein Audit-Ereignis ohne Klartext (LH-FA-06); abweichend davon
erfasst die Rückführungen eines Migrationsauftrags ein Audit-Ereignis je Lauf des Auftrags mit der Anzahl der Objekte,
nicht eines je Rückführung, auch für den Lauf nach der Wiederaufnahme eines unterbrochenen Auftrags. Ein Lauf reicht vom
Start oder von der Wiederaufnahme des Auftrags bis zu seinem Abschluss oder seiner Unterbrechung durch einen Fehler, den
die Wiederholung nicht behebt, etwa den Ausfall des Zusatzwissens (der Auftrag wartet dann in der Quarantäne auf eine
autorisierte Wiederaufnahme); bei einem abgeschlossenen Auftrag ergeben die Anzahlen aller seiner Läufe zusammen die
Zahl der Objekte, deren Rückführung der Auftrag braucht. Eine Rückführung auf Anforderung eines Principals verlangt die
Freigabe durch einen anderen Principal (Vier-Augen-Regel), der, wo die Identitätsverwaltung eingebunden ist, die
Bedingung nach LH-FA-06 j) erfüllt und nicht dieselbe Person ist wie der Anfordernde (LH-FA-06 k)); die Freigabe ist
befristet und genau einmal verwendbar. Die Rückführungen des Migrationsauftrags nach c) trägt der über den Port
gemeldete Wechsel des Schlüssels. Ein stabiles Pseudonym ist nicht rückführbar.

**Zusatzwissen, Löschen und Änderungen:** Die Schlüssel des Zusatzwissens bezieht das Framework über einen Port. Wie die
Schlüssel verwahrt, gewechselt und vernichtet werden, legt das Framework bis auf die Voraussetzung nach c) nicht fest;
welche Schlüssel es gibt und in welchem Zustand, nennt der Port, und ihre Vernichtung beim Löschen eines Mandanten
verlangt es über ihn (LH-FA-37 c)). Die Ablage zur Rückführung hält das Framework getrennt vom Objektzustand und nur
verschlüsselt. Ist das Zusatzwissen nicht verfügbar, scheitert die Mutation, ohne dass ein Klartext oder ein Teilzustand
gespeichert wird. Schlüssel und Ablage des Zusatzwissens gehören je Mandant (LH-FA-36): Derselbe Klartext ergibt in
verschiedenen Mandanten verschiedene Pseudonyme; Gleichheit, Eindeutigkeit und Abfragen auf einem pseudonymisierten
Attribut gelten je Mandant, und der Wechsel oder die Vernichtung eines Schlüssels betrifft nur seinen Mandanten.

- a) Das Löschen eines Objekts (LH-FA-02) entfernt sein Pseudonym und das nur zu ihm gehörende Zusatzwissen zur
  Rückführung; die Vernichtung eines Schlüssels macht die mit ihm gebildeten Pseudonyme unumkehrbar. Ob diese Wirkung
  eine Anonymisierung im Sinn des Datenschutzrechts ist, ordnet der Datenschutzbeauftragte des Auftraggebers ein
  (LH-RB-12).
- b) Die Pseudonymisierung eines bestehenden Attributs und der Wechsel eines Attributs von rückführbar auf stabil sind
  keine Funktion des Frameworks: Es stellt keinen Bestand um und führt dafür keinen Migrationsauftrag aus; der Vergleich
  zweier Snapshots (LH-FA-07) weist die geänderte Deklaration als inkompatible Änderung aus. Der Wirkungsbereich gilt
  für Werte, die unter der geltenden Deklaration gebildet werden.
- c) Bei einem rückführbaren Attribut stellt ein Migrationsauftrag das Zusatzwissen auf einen neuen Schlüssel um; bei
  einem stabilen Attribut gilt ein neuer Schlüssel für neue Pseudonyme, und die bestehenden bleiben unter ihrem
  Schlüssel gültig und abfragbar, solange er über den Port verfügbar ist. Solange ein früherer Schlüssel lesbar ist,
  bleiben Gleichheit und Eindeutigkeit über Pseudonyme unter altem und neuem Schlüssel hinweg entscheidbar; gegenüber
  den Pseudonymen eines vernichteten Schlüssels gelten sie nicht mehr. Voraussetzung ist, dass ein neuer Schlüssel auf
  allen Instanzen lesbar ist, bevor er auf einer aktiv wird (Einführen und Aktivieren sind zwei Schritte); fehlt er
  einer Instanz dennoch, scheitern deren Anlagen und Änderungen mit pseudonymisiertem Wert, sobald das Framework den
  Schlüssel als aktiv erfasst hat. Verschlüsselt wird ein Klartext im Zusatzwissen zur Rückführung allein unter dem
  dafür vorgesehenen Schlüssel, den das Framework als aktiven erfasst hat; eine Instanz, die ihn nicht als aktiven
  führt, legt keinen Klartext ab, und ihre Anlage oder Änderung eines rückführbaren Werts scheitert ohne Teilzustand.
  Ein pseudonymisierter Wert bleibt auch in Evidenz, Erklärungen, historischen Entscheidungen und Registern der
  dynamischen Policy (LH-FA-58 bis LH-FA-61) pseudonym.

**Akzeptanzkriterien:**

- **Happy Path (stabil):** Gegeben: Ein Objekttyp mit einem Textattribut, dessen Deklaration es als stabil
  pseudonymisiert ausweist, und zwei Objekte O1 und O2 mit demselben synthetischen Klartext in diesem Attribut. Wenn:
  ein berechtigter Client O1 und O2 anlegt und O1 liest. Dann: tragen Objektzustand, Versionshistorie und Aufträge nur
  das Pseudonym und die Ereignisse keinen Wert (LH-FA-04); O1 und O2 tragen dasselbe Pseudonym; die Antwort auf das
  Lesen enthält das Pseudonym, nicht den Klartext; ein Payload-Scanner mit dem synthetischen Klartext findet ihn in
  Objektspeicher, Versionshistorie, Ereignissen, Aufträgen, Exporten, Audit-Ereignissen, Logs, Telemetrie und
  Fehlermeldungen nicht.
- **Happy Path (Gleichheitsabfrage):** Gegeben: O1 und O2 wie zuvor und ein weiteres Objekt O3 mit anderem Klartext.
  Wenn: ein dazu berechtigter Principal eine Abfrage auf Gleichheit mit dem Klartext von O1 ausführt. Dann: findet sie
  O1 und O2 und nicht O3, die Abfrage legt den Klartext nicht offen, und sie steht ohne den gesuchten Wert im Audit.
- **Happy Path (rückführbar, Provisionierung):** Gegeben: Ein rückführbar pseudonymisiertes Attribut (etwa eine
  private Telefonnummer), die Abbildung eines Ziels nennt es als geschriebenes Attribut, und ein Auftrag legt ein Konto
  im Ziel an. Wenn: der Auftrag
  ausgeführt wird. Dann: erhält das Zielsystem den Klartext und der Auftrag endet erfolgreich; Auftrag,
  Audit-Ereignisse, Logs und Telemetrie tragen den Klartext nicht; die Rückführung ist als Audit-Ereignis mit Zweck und
  Attributkennung, ohne Klartext, erfasst.
- **Happy Path (Rückführung auf Anforderung):** Gegeben: Principal A mit der Berechtigung zur Anforderung, Principal B
  als anderer Principal mit der Berechtigung zur Freigabe und einer Identität nach LH-FA-06 j) und ein rückführbar
  pseudonymisiertes Attribut eines Objekts. Wenn: A die Rückführung anfordert, B sie freigibt und A sie innerhalb der
  Frist ausführt. Dann: erhält A den Klartext genau einmal; Anforderung, Freigabe und Ausführung sind als
  Audit-Ereignisse ohne Klartext erfasst.
- **Boundary (Validierung vor Pseudonymisierung):** Gegeben: Ein pseudonymisiertes Textattribut mit dem Wertebereich 1
  bis 64 Zeichen. Wenn: Instanzen mit 1, 64, 0 und 65 Zeichen angelegt werden. Dann: werden die Grenzwerte 1 und 64
  akzeptiert, 0 und 65 mit einem strukturierten Validierungsfehler samt Attributpfad abgelehnt; die Fehlermeldung
  enthält den Klartext nicht, und es entsteht weder eine Instanz noch ein Eintrag des Zusatzwissens.
- **Boundary (Regeln):** Gegeben: Zwei Regelpakete, das erste prüft auf ein pseudonymisiertes Attribut nur Existenz und
  die Gleichheit zweier Werte desselben Attributs, das zweite verwendet es in einem Teiltext- oder Verkettungsausdruck.
  Wenn: beide veröffentlicht werden sollen. Dann: wird das erste veröffentlicht und liefert ein reproduzierbares
  Ergebnis; das zweite wird mit einer eindeutigen Fehlerkennung abgewiesen, und der zuletzt gültige Snapshot bleibt
  aktiv.
- **Boundary (Abfragearten):** Gegeben: Ein pseudonymisiertes Attribut. Wenn: eine Bereichs-, Teiltext-, Muster- oder
  sortierte Abfrage auf diesem Attribut verlangt wird. Dann: wird sie mit einer eindeutigen Fehlerkennung abgewiesen;
  die Gleichheitsabfrage bleibt zulässig.
- **Negative (Gleichheitsabfrage ohne Berechtigung):** Gegeben: Ein Principal, der die Objekte und das Attribut lesen
  darf, aber nicht die Berechtigung zur Gleichheitsabfrage über pseudonymisierte Attribute hat. Wenn: er eine solche
  Abfrage mit einem vorhandenen und mit einem nicht vorhandenen Klartext ausführt. Dann: wird jede mit derselben
  Zugriffsverweigerungs-Fehlerkennung ohne Treffer abgewiesen und ohne den Wert auditiert.
- **Negative (Umstellung des Bestands):** Gegeben: Ein Attribut mit Bestandsdaten im Klartext, dessen Deklaration in
  einem neuen Release der Typen auf pseudonymisiert umgestellt ist. Wenn: das Framework mit diesem Release initialisiert
  wird. Dann: ändert es keinen Bestandswert und führt keinen Migrationsauftrag aus; der Vergleich der beiden Snapshots
  weist die Umstellung als inkompatibel aus.
- **Boundary (Wechsel des Schlüssels, stabil):** Gegeben: Objekte mit stabil pseudonymisiertem Attribut, und über den
  Port wird ein neuer Schlüssel eingeführt. Wenn: ein weiteres Objekt mit demselben Klartext angelegt und die
  Gleichheitsabfrage ausgeführt wird. Dann: trägt das neue Objekt das Pseudonym des neuen Schlüssels, die vorhandenen
  behalten ihres, und die Gleichheitsabfrage findet alle Objekte mit dem Klartext; nach der Vernichtung des alten
  Schlüssels sind dessen Pseudonyme nicht mehr bestätigbar und die Abfrage findet sie nicht mehr. Ist das Attribut
  eindeutig, gilt, solange der alte Schlüssel lesbar ist: Ein weiteres Objekt mit dem Klartext eines vorhandenen
  Objekts wird nach dem Wechsel abgewiesen, auch wenn zwei solche Objekte gleichzeitig angelegt werden; gibt es noch
  kein Objekt mit dem Klartext und werden gleichzeitig mit der Einführung des neuen Schlüssels zwei Objekte mit ihm
  angelegt, gelingt genau eine der beiden Anlagen. Nach der Vernichtung des alten Schlüssels gilt die Eindeutigkeit
  gegenüber den mit ihm gebildeten Pseudonymen nicht mehr.
- **Boundary (Wechsel des Schlüssels, rückführbar):** Gegeben: Objekte mit rückführbar pseudonymisiertem Attribut, und
  über den Port wird ein neuer Schlüssel eingeführt. Wenn: der Migrationsauftrag läuft und wenn er abgeschlossen ist.
  Dann: bleibt der Objektzustand unverändert, und Rückführung und Gleichheitsabfrage liefern vor, während und nach dem
  Auftrag dieselben Ergebnisse; wird nach dem Abschluss der alte Schlüssel vernichtet, scheitert keine Rückführung; der
  Fortschritt ist nachvollziehbar, und die Rückführungen des Auftrags sind je Lauf als Audit-Ereignis mit der Anzahl
  der Objekte und ohne Klartext erfasst; die Anzahlen ergeben zusammen die Zahl der Objekte, deren Rückführung der
  Auftrag braucht.
- **Boundary (gleichzeitige Anlage beim Schlüsselwechsel, rückführbar):** Gegeben: Ein eindeutiges und ein nicht
  eindeutiges rückführbar pseudonymisiertes Attribut, ein neuer Schlüssel, den alle Instanzen lesen, und zwei Instanzen,
  von denen die eine ihn schon und die andere noch den früheren als aktiven führt. Wenn: beide gleichzeitig denselben
  neuen Klartext anlegen, auch während der Migrationsauftrag läuft. Dann: tragen die gelungenen
  Anlagen des nicht eindeutigen Attributs dasselbe Pseudonym, und beim eindeutigen gelingt höchstens eine. Ist es nicht
  der Schlüssel, unter dem das Zusatzwissen zur Rückführung verschlüsselt wird, gelingen beide bzw. genau eine; ist er
  es, scheitert die Anlage einer Instanz, die den erfassten nicht als aktiven führt, ohne Teilzustand.
- **Boundary (Vernichtung nach dem Wechsel):** Gegeben: Rückführbare Objekte, ein neuer Schlüssel zur Verschlüsselung
  des Zusatzwissens, den alle Instanzen lesen, und eine Instanz, die nach seiner Erfassung noch den früheren als
  aktiven führt. Wenn: sie während und nach dem Migrationsauftrag Objekte anlegt, andere Instanzen Objekte mit
  vorhandenen und neuen Klartexten anlegen und löschen und nach dem Abschluss der frühere Schlüssel vernichtet wird.
  Dann: scheitern die Anlagen der ersten Instanz ohne Teilzustand, und die Rückführung jedes vorhandenen Objekts
  gelingt.
- **Negative (neuer Schlüssel fehlt einer Instanz):** Gegeben: Ein neuer Schlüssel, den eine Instanz entgegen der
  Voraussetzung nach c) nicht liest und den das Framework als
  aktiv erfasst hat. Wenn: sie ein Objekt mit pseudonymisiertem
  Attribut anlegt und der Migrationsauftrag auf ihr ausgeführt wird. Dann: scheitert die Anlage mit einer eindeutigen
  Fehlerkennung ohne Teilzustand, und danach liefern Gleichheitsabfrage und Anlage auf den anderen Instanzen zum
  selben Klartext dasselbe Pseudonym wie zuvor.
- **Negative (Suchwert in der Adresse):** Gegeben: Ein pseudonymisiertes Attribut und eine Netzschnittstelle. Wenn: eine
  Gleichheitsabfrage ihren Suchwert in der Adresse bzw. Anfragezeile nennt. Dann: wird sie ohne Treffer abgewiesen und
  ohne den Wert auditiert; mit dem Wert im Inhalt der Anfrage gelingt sie, und Logs und Telemetrie tragen ihn nicht.
- **Negative (Wert für die Policy):** Gegeben: Eine eigene Policy, die ihre Anfragen aufzeichnet, und ein Modell mit
  einem Verbot, das den Wert eines pseudonymisierten Attributs braucht. Wenn: ein Objekt mit dem Attribut angelegt wird.
  Dann: enthält keine Anfrage Klartext oder Pseudonym des vorgeschlagenen Werts, und das Verbot greift.
- **Negative (Kennung aus pseudonymisiertem Attribut):** Gegeben: Abbildungen, die das Abgleichsmerkmal, die externe
  Kennung oder den Namen eines Zielobjekts aus einem stabil bzw. rückführbar pseudonymisierten Attribut bilden. Wenn:
  jede vorgelegt bzw. freigegeben wird. Dann: wird jede ohne Änderung abgewiesen, gleich mit welcher Einstellung, und
  weder Auftrag noch Konto trägt den Klartext als Kennung.
- **Boundary (Löschen und Vernichten):** Gegeben: Objekt O mit einem rückführbar pseudonymisierten Attribut und ein
  Objekt P mit einem stabil pseudonymisierten Attribut. Wenn: O gelöscht wird und der Schlüssel von P vernichtet
  wird. Dann: sind Pseudonym und zugehöriges Zusatzwissen von O entfernt, und ein Payload-Scanner findet O nicht
  mehr; das Pseudonym von P ist nicht mehr bestätigbar, auch nicht mit einem bekannten Kandidatenwert; die Prüfung der
  Manipulationserkennung (LH-QA-13) besteht danach ohne Befund.
- **Boundary (Mandanten):** Gegeben: Die Mandanten A und B einer Installation und je ein Objekt mit demselben
  synthetischen Klartext in einem stabil pseudonymisierten, eindeutigen Attribut. Wenn: beide Objekte angelegt werden,
  in A eine Gleichheitsabfrage mit diesem Klartext ausgeführt und danach der Schlüssel von A vernichtet wird. Dann:
  gelingen beide Anlagen, die Pseudonyme beider Objekte unterscheiden sich, die Abfrage in A findet nur das Objekt von
  A, und nach der Vernichtung ist das Pseudonym von A nicht mehr bestätigbar, das von B bleibt bestätigbar.
- **Boundary (Restore):** Gegeben: Die Datenhaltung wird aus einer Sicherung wiederhergestellt (LH-QA-08), und ein nach
  der Sicherung gelöschtes Objekt trägt ein rückführbar pseudonymisiertes Attribut. Wenn: der Restore abgeschlossen ist.
  Dann: wird die Löschung anhand des Löschprotokolls erneut angewendet (LH-FA-02), und auch das zugehörige Zusatzwissen
  des Objekts ist entfernt.
- **Negative (Zusatzwissen nicht verfügbar):** Gegeben: Der Schlüssel oder die Ablage des Zusatzwissens ist nicht
  verfügbar. Wenn: ein Objekt mit pseudonymisiertem Attribut angelegt oder geändert wird. Dann: scheitert die Mutation
  mit einer eindeutigen Fehlerkennung; es wird weder ein Klartext noch ein Teilzustand gespeichert, und es entsteht kein
  Ereignis.
- **Negative (Rückführung ohne Berechtigung):** Gegeben: Ein Principal ohne ausdrückliche Berechtigung zur Rückführung.
  Wenn: er den Klartext eines rückführbaren Attributs verlangt. Dann: wird er mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen; es wird kein Klartext geliefert, und der Versuch ist als
  Audit-Ereignis ohne Klartext erfasst.
- **Negative (Vier-Augen-Regel):** Gegeben: Eine angeforderte Rückführung. Wenn: der Anfordernde selbst oder, bei
  eingebundener Identitätsverwaltung, ein anderer Principal seiner Person freigibt, die Freigabe abgelaufen ist oder
  eine bereits verwendete Freigabe erneut verwendet wird. Dann: wird die Rückführung jeweils abgelehnt und liefert
  keinen Klartext; die Ablehnung ist als Audit-Ereignis erfasst.
- **Negative (stabiles Pseudonym):** Gegeben: Ein stabil pseudonymisiertes Attribut. Wenn: seine Rückführung angefordert
  wird. Dann: wird sie mit einer eindeutigen Fehlerkennung für ein nicht rückführbares Pseudonym abgewiesen.
- **Negative (Abbildung):** Gegeben: Ein Auftrag verlangt den Klartext eines rückführbaren Attributs, das die Abbildung
  des Ziels nicht nennt. Wenn: der Auftrag ausgeführt wird. Dann: endet er im dauerhaften Fehlerstatus, ohne dass die
  verlangte Anlage oder Änderung im Zielsystem wirkt, verlangte Entzüge (LH-FA-05 p)) ausgenommen, und es wird kein
  Klartext übergeben.
- **Negative (Datentyp):** Gegeben: Eine Typdeklaration, die ein Feld eines anderen Datentyps als Text oder ein
  berechnetes Attribut als pseudonymisiert ausweist. Wenn: der Typ registriert wird. Dann: wird die Registrierung mit
  einem strukturierten Fehler samt Feldpfad abgewiesen, und es entsteht kein Snapshot.
- **Negative (Offenlegung):** Gegeben: Objekte mit pseudonymisierten Attributen und synthetischen Personendaten, auch
  aus abgelehnten und fehlgeschlagenen Operationen. Wenn: Zielsysteme, Logs, Telemetrie, Fehlermeldungen, Exporte und
  Audit-Ereignisse geprüft werden. Dann: enthalten sie den Klartext nicht.

**Out-of-Scope:** Eine Anonymität, die auch gegen Dritte mit eigenen Zusatzinformationen oder gegen die Kombination
mehrerer Merkmale besteht (die Einordnung nimmt der Datenschutzbeauftragte vor, LH-RB-12); Attribute anderer Datentypen
als Text; die Pseudonymisierung von Kennungen (Objekt-, Principal- und Auftragskennungen); die Zurücknahme einer
Pseudonymisierung (Rückstellung eines Attributs auf Klartext); Teiltext-, Bereichs- und Mustersuche auf
pseudonymisierten Attributen; formaterhaltende oder sprechende Pseudonyme; das Entfernen von Personendaten aus
Sicherungskopien selbst und aus bereits zugestellten Ereignissen (LH-FA-02); die Pseudonymisierung von Daten im
Zielsystem; die Verwahrung, Erzeugung und der Betrieb der Schlüssel (das Framework bezieht sie über einen Port); eine
Benutzeroberfläche für Anforderung und Freigabe der Rückführung; Gleichheit und Eindeutigkeit gegenüber Pseudonymen
eines vernichteten Schlüssels; die Umstellung des Bestands bei einer geänderten Deklaration der Pseudonymisierung (b));
Gleichheit, Eindeutigkeit und Abfragen über Pseudonyme verschiedener Mandanten.

---

#### LH-FA-34 — Persistenzschema aus den Typen

**Beschreibung:** Der mitgelieferte Persistenzadapter (für PostgreSQL) leitet aus den registrierten Typen eine neutrale
Schemadatei ab: die Struktur je Typ, Eindeutigkeit und Indizes aus den Ergänzungen am Feld, die Pseudonymisierung und
die Grundtabellen des Adapters. Jede Tabelle mit mandantengebundenen Daten trägt die Mandantenkennung, und Eindeutigkeit
und Indizes gelten je Mandant (LH-FA-36). Gleiche Typen ergeben dieselbe Datei; die Ableitung ist reproduzierbar
(LH-QA-34). Die Datei liegt als Artefakt vor; ihre Verwendung ist Hilfe, kein Zwang. Der Adapter führt nie DDL aus.
Anlegen, Migrieren und Veröffentlichen des Schemas, ein Versionszeichen der Datenbank, die Prüfung des Schemas bei der
Initialisierung, Freigaben, Plan und Rücknahme sind nicht Gegenstand des Frameworks. Weitere Datenbankprodukte bedienen
weitere Adapter, die ein Anwender nach LH-FA-21 selbst schreibt; ein solcher Adapter und eine eigene Persistenz anstelle
des mitgelieferten Adapters erfüllen dieselben Port-Verträge (LH-FA-21) und leiten ihr Schema selbst ab.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Registrierte Typen. Wenn: der Adapter die Schemadatei zweimal ableitet und die Datei auf eine
  leere Testdatenbank angewendet wird. Dann: sind beide Dateien und ihre Digests gleich, Instanzen sind speicherbar und
  lesbar, und Eindeutigkeit und Index aus den Ergänzungen am Feld sind in der Datenbank wirksam (ein Verstoß wird auch
  von der Datenbank abgewiesen).
- **Boundary (Mandanten):** Gegeben: Ein Typ mit einem eindeutigen Feld und die auf eine leere Testdatenbank
  angewendete Schemadatei. Wenn: für die Mandanten A und B je eine Instanz mit demselben Wert und danach für A eine
  weitere mit diesem Wert gespeichert wird. Dann: gelingt die Instanz für B, und die weitere für A wird auch von der
  Datenbank abgewiesen; jede Abfrage des Adapters liefert nur Instanzen des Mandanten des Aufrufs.
- **Boundary (pseudonymisiertes Feld):** Gegeben: Ein pseudonymisiertes Textfeld (LH-FA-33). Wenn: die Schemadatei
  abgeleitet wird. Dann: nimmt die Spalte nur das Pseudonym auf, die Gleichheitsabfrage nutzt einen Index auf dem
  Pseudonym, und für Bereichs-, Teiltext-, Muster- und sortierte Abfragen auf diesem Feld wird kein Index angelegt.
- **Boundary (eigene Persistenz):** Gegeben: Eine eigene Persistenz anstelle des mitgelieferten Adapters. Wenn: die
  Port-Contract-Tests laufen. Dann: bestehen sie unverändert, und die aus den Typen ableitbare Schemadatei liegt als
  Artefakt vor.
- **Negative (kein DDL):** Gegeben: Der Persistenzadapter in einer laufenden Anwendung, auch bei der Initialisierung.
  Wenn: er Instanzen speichert und liest. Dann: führt er kein DDL aus, ändert das Schema nicht, prüft bei der
  Initialisierung keine Version des Datenbankschemas und braucht keine Rechte zur Änderung des Schemas.

**Out-of-Scope:** Mitgelieferte Adapter für weitere Datenbankprodukte; die Übertragung von Daten zwischen
Datenbankprodukten; Schemaänderungen, die nicht aus einer Änderung der Typen folgen; Tabellen der Anwendung außerhalb
der Tabellen des Frameworks; Anlegen, Migrieren und Veröffentlichen des Schemas, ein Versionszeichen der Datenbank, die
Prüfung des Schemas bei der Initialisierung, das Nachladen eines Stands der Typen, Freigaben, Plan und Rücknahme; eine
Administrationsoberfläche für das Schema; das Zurücklesen der Struktur der Datenbank durch das Framework; ein Schema
oder eine Datenbank je Mandant.

---

#### LH-FA-36 — Mandantenfähigkeit und Mandantentrennung

**Beschreibung:** Das Framework führt in einer Installation ([Glossar](#glossar-installation)) mehrere Mandanten
([Glossar](#glossar-mandant-tenant)) in gemeinsamer Datenhaltung. Jeder Aufruf eines Ports trägt den Mandantenkontext,
mit den Ausnahmen nach a), und das Framework stellt sicher, dass ein Aufruf nur Daten seines Mandanten liest und ändert.

- a) Mandantenkontext: Jeder Aufruf eines Driving Ports trägt den Mandantenkontext in seinen Eingaben und im
  Sicherheitskontext; die Driven Ports erhalten ihn mit. Woher ein Driving Adapter den Mandantenkontext nimmt (etwa aus
  einem Claim des Tokens, einem Pfad oder einem Header), bestimmt der Adapter; der OIDC-Adapter des Frameworks kann ihn
  aus einem konfigurierbaren Claim lesen. Fehlt der Kontext, ist er mehrdeutig oder nennt er einen Mandanten, den es
  nicht gibt, wird der Aufruf mit einer eindeutigen Fehlerkennung abgewiesen, bevor ein Zugriff auf Daten erfolgt; einen
  Standardmandanten gibt es nicht. Nimmt ein Driving Adapter den Mandanten eines Aufrufs eines Principals nicht aus
  einem verifizierten Claim, etwa aus einem Pfad oder Header, gilt er allein, wenn verifizierte Angaben der
  Authentisierung den Principal für diesen Mandanten ausweisen; sonst wird der Aufruf mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen, bevor ein Zugriff auf Daten erfolgt. Das gilt für jeden Driving
  Adapter, auch einen eigenen. Außerdem ist für jeden Aussteller und jede Vertrauensdomäne, deren Principals ein Driving
  Adapter in einem Nachweisprofil nach LH-FA-56 annimmt, und für jede Quelle von Sicherheitsinformationen (LH-FA-60 a))
  ausdrücklich festgelegt, für welche Mandanten sie gelten: entweder eine nicht leere Liste von Mandanten oder
  ausdrücklich alle, mit Begründung. Genau eine der beiden Angaben ist Pflicht, einen Default gibt es nicht. Ein Aufruf
  für einen anderen Mandanten, auch eine Aktion der Mandantenverwaltung an ihm, wird mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen, bevor ein Zugriff auf Daten erfolgt. Auch das gilt für jeden Driving
  Adapter, auch einen eigenen, gleich woher er den Mandanten nimmt. Eine Auflistung der Mandanten nennt allein die, für
  die der Aussteller bzw. die Vertrauensdomäne des Principals gilt. Ein externer Enforcement Point ist an Mandant und
  Verwaltungsbereich gebunden (LH-FA-61 c)); seine Anfrage für einen anderen Mandanten wird abgewiesen und auditiert.
  Weist ein Driving Adapter einen gültig authentisierten Aufruf, etwa mit einem gültig signierten Token, ab, weil der
  Aussteller bzw. die Vertrauensdomäne für den genannten Mandanten nicht gilt, erfasst das Audit der Installation die
  Abweisung (LH-FA-06 f)). Ausgenommen vom Mandantenkontext in Eingabe und Sicherheitskontext sind: die
  Mandantenverwaltung (LH-FA-37), die den betroffenen Mandanten als Gegenstand nennt; die Änderung und Prüfung des
  Berechtigungsmodells der Installation (LH-FA-50 j)); die Initialisierung und das Abschalten (LH-FA-09), die keinen
  Mandanten tragen; die Übergaben des Betreibers (Wiederöffnen des Startzustands, LH-FA-24 h); Bindungen, LH-FA-45 a);
  zugelassene Freigabeschlüssel, LH-FA-14; Notfallentzug für mehrere Mandanten, LH-FA-57 h); fehlerhafte Vermerke der
  Ablage, LH-FA-64) und die von ihm ausgelöste Prüfung und Aufbewahrung des Audits (LH-FA-06), die ohne
  Sicherheitskontext den Mandanten als Eingabe nennen oder die Installation betreffen; der Empfang einer Nachricht eines
  Messaging-Adapters, der ohne Sicherheitskontext den Mandanten der Nachricht verwendet (LH-FA-04); die Fortsetzung
  eines Prozesses durch einen Prozess-Adapter, die ohne Sicherheitskontext den Mandanten der Instanz nennt (LH-FA-04);
  die Ausführung fälliger Hintergrundarbeit des Kerns, die ohne Sicherheitskontext den Mandanten nennt oder die
  Installation bzw. alle ihre Mandanten betrifft; und die Erfassung einer Abweisung am Aussteller bzw. an der
  Vertrauensdomäne, die ohne Sicherheitskontext den Mandanten, soweit der Aufrufer einen nennt, als Eingabe nimmt.
- b) Isolation: Die Mandanten einer Installation teilen die Datenhaltung. Jede gespeicherte Zeile gehört genau einem
  Mandanten und trägt dessen Mandantenkennung, außer den Daten, die nach dem letzten Satz dieses Punkts keinem Mandanten
  gehören; die Persistenz erzwingt sie in jeder Abfrage und jeder Mutation. Objekte (auch Rollen), Relationen (auch
  Zuweisungen), offene Rollenänderungen, Organisationseinheiten, Konfigurationen führender Quellen mit Verknüpfungen und
  Laufberichten, Sperrvermerke, Berichte der Bestandsaufnahme und Ausnehmungen von Konten, Zuordnungen von Principals,
  Bestätigungen ruhender Beziehungen, Zugriffsanfragen, Funktionstrennungsregeln mit ihren Ausnahmen,
  Rezertifizierungskampagnen, Ereignisse (Outbox), Aufträge (Neuberechnung, Provisionierung), Audit-Ereignisse, das
  Löschprotokoll, die Ablage des Zusatzwissens der Pseudonymisierung, Regelpakete, Policies und Provisionierungsziele
  mit ihrer Konfiguration gehören genau einem Mandanten; die Fristen je Installation (LH-FA-06, LH-FA-32, LH-FA-37,
  LH-FA-39) gelten für jeden Mandanten. Berechtigungen gelten je Mandant: Eine Berechtigung in einem Mandanten gibt
  keinen Zugriff in einem anderen. Keinem Mandanten gehören allein die Mandanten selbst, das Berechtigungsmodell der
  Installation (LH-FA-50 j)), ihre zugelassenen Freigabeschlüssel (LH-FA-14), die Aufzeichnung, welcher Mandant einen in
  einer Betreiberbindung genannten Zugang belegt (LH-FA-45 a), LH-FA-05 i)), die Aufzeichnung, welcher Mandant welchen
  Verwaltungsbereich eines Ziels belegt und ob er sich mit dem eines anderen überschneidet (LH-FA-62 c)), die Erfassung
  eines Restore der Installation (LH-QA-08), der Zustand der abgeschalteten Ablage (LH-FA-02) und das [Audit der
  Installation](#glossar-audit-installation).
- c) Verhalten an der Grenze: Ein Objekt eines anderen Mandanten verhält sich für den Aufrufer wie ein nicht
  vorhandenes Objekt (derselbe Fehler, kein Hinweis auf seine Existenz). Es gibt keine mandantenübergreifende Abfrage,
  Auswertung oder Relation, kein Verschieben eines Objekts zwischen Mandanten und keinen Principal mit Datenzugriff
  über Mandanten. Objektkennungen sind installationsweit eindeutig; die Eindeutigkeit als Ergänzung am Feld
  (LH-FA-01) gilt je Mandant.
- d) Ein Typbestand je Installation: Alle Mandanten verwenden dieselben Typen und denselben Snapshot; sie
  unterscheiden sich in Daten, Regelpaketen, Policies und Provisionierungszielen mit ihrer Konfiguration.
- e) Ereignisse tragen die Mandantenkennung; der Schlüssel der Nachricht bleibt die Objektkennung. Audit und
  Pseudonymisierung führt das Framework je Mandant (LH-FA-06, LH-FA-33): eine Audit-Absicherung mit eigenem Schlüssel
  und ein Schlüsselsatz mit Ablage je Mandant.
- f) Die Vertragsfälle (LH-FA-21) der Ports, die mandantengebundene Daten tragen, prüfen die Isolation: Ein Zugriff über
  die Mandantengrenze liefert nichts, ändert nichts und gibt nichts preis. Für Driving Adapter prüfen Vertragsfälle
  die Bindungen des Mandanten nach a). Jeder eigene Adapter besteht sie.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Installation mit den Mandanten A und B, in jedem ein Objekt desselben Typs, und ein
  Principal, der in A berechtigt ist. Wenn: er im Kontext von A ein Objekt anlegt, ändert und liest und die Objekte des
  Typs auflistet. Dann: sieht und ändert er nur Objekte von A; die Objekte von B sind unverändert; das Outbox-Ereignis
  trägt die Mandantenkennung von A, und Audit-Ereignis und Aufträge gehören zu A.
- **Boundary (Eindeutigkeit):** Gegeben: Ein Textfeld mit der Ergänzung „eindeutig“ und ein Objekt in A mit dem Wert W.
  Wenn: in B ein Objekt desselben Typs mit dem Wert W und in A ein weiteres mit dem Wert W angelegt wird. Dann: gelingt
  die Anlage in B; die weitere Anlage in A wird mit einer eindeutigen Fehlerkennung abgelehnt und es entsteht keine
  Instanz.
- **Boundary (Typen):** Gegeben: Die Mandanten A und B. Wenn: die registrierten Typen im Kontext von A und im Kontext
  von B über die Metadaten-API gelesen werden. Dann: sind Typen und Versionskennung des Snapshots gleich.
- **Boundary (Regelpakete und Ziele):** Gegeben: In A ist ein Regelpaket veröffentlicht, das ein berechnetes Attribut
  ableitet, und A und B haben je ein eigenes Provisionierungsziel. Wenn: ein Objekt in B und ein Objekt in A geändert
  werden. Dann: wirkt die Regel nur auf das Objekt von A, und der Provisionierungsauftrag jedes Mandanten erreicht nur
  das Ziel dieses Mandanten.
- **Boundary (Vertragsfälle):** Gegeben: Die Vertragsfälle der Ports mit zwei Mandanten. Wenn: sie gegen den
  mitgelieferten Persistenzadapter und gegen einen Adapter laufen, der die Mandantenkennung nicht in jeder Abfrage
  erzwingt. Dann: besteht der mitgelieferte Adapter, und der andere besteht nicht (ein Zugriff über die Mandantengrenze
  liefert Daten, ändert Daten oder gibt ihre Existenz preis).
- **Negative (Objekt eines anderen Mandanten):** Gegeben: Ein Objekt O in B und ein Principal, der in A berechtigt ist.
  Wenn: er im Kontext von A über die Kennung von O liest, ändert, löscht, auf O verweist oder O über eine Abfrage oder
  Liste sucht. Dann: verhält sich jeder Zugriff wie der auf ein nicht vorhandenes Objekt, mit demselben Fehler wie bei
  einer unbekannten Kennung und ohne Hinweis auf die Existenz von O; in B entsteht keine Mutation und kein Ereignis.
- **Negative (Relation über die Mandantengrenze):** Gegeben: Ein Objekt in A und ein Objekt in B. Wenn: eine Relation
  oder ein Referenzfeld zwischen beiden gespeichert werden soll. Dann: wird die Änderung vollständig abgelehnt wie eine
  Referenz auf ein nicht existentes Ziel; weder Relation noch Outbox-Ereignis entstehen.
- **Negative (Mandantenkontext):** Gegeben: Ein Aufruf ohne Mandantenkontext, einer mit widersprüchlichen Angaben zum
  Mandanten und einer mit einer Mandantenkennung, die keinem Mandanten gehört. Wenn: die Aufrufe eintreffen. Dann: wird
  jeder mit einer eindeutigen Fehlerkennung abgewiesen, bevor ein Zugriff auf Daten erfolgt; es gibt weder Mutation noch
  Ereignis noch einen Hinweis auf Daten eines Mandanten.
- **Negative (mandantenübergreifende Operation):** Gegeben: Ein Principal mit allen Berechtigungen in A. Wenn: er eine
  Abfrage oder Auswertung über mehrere Mandanten, eine Relation über die Mandantengrenze oder das Verschieben eines
  Objekts von A nach B verlangt. Dann: gibt es keine solche Operation; die Anfrage wird mit dem dokumentierten Fehler
  für eine unbekannte Operation abgewiesen, und die Daten bleiben unverändert.
- **Negative (nicht ausgewiesener Mandant):** Gegeben: Ein Driving Adapter, der den Mandanten aus einem Header nimmt,
  und ein Principal, den die verifizierten Angaben der Authentisierung allein für A ausweisen und dessen Berechtigungen
  B erlauben würden. Wenn: er mit dem Header für B liest und ändert. Dann: wird jeder Aufruf mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen, bevor ein Zugriff auf Daten von B erfolgt; mit dem Header für A
  gelingt der Aufruf.
- **Negative (Aussteller eines anderen Mandanten):** Gegeben: Eine Installation mit den Mandanten A und B, ein
  Aussteller, der allein für A gilt, und ein Token von ihm, das B nennt und Berechtigungen trägt, die in B reichen
  würden. Wenn: damit in B gelesen, geschrieben und B verwaltet wird, und wenn ein Aussteller ohne Angabe zu seinen
  Mandanten oder mit beiden Angaben konfiguriert wird. Dann: wird jeder Aufruf mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung vor jedem Datenzugriff abgewiesen, in A gelingt er, und die beiden Konfigurationen
  werden bei der Initialisierung abgewiesen. Die Abweisungen am Aussteller stehen im Audit der Installation, je
  Aussteller und Zeitfenster bis zur festgelegten Zahl einzeln, darüber als Sammelereignis (LH-FA-06 f)), und ist es
  nicht schreibbar, gilt LH-FA-06 n). Eine Auflistung der Mandanten mit demselben Token nennt allein A.

**Out-of-Scope:** Mandantenübergreifende Abfragen, Auswertungen und Relationen; das Verschieben und Kopieren eines
Objekts zwischen Mandanten; ein Principal mit Datenzugriff über Mandanten; mandantenspezifische Typen; Ressourcenquoten,
Leistungszusagen und Fairness je Mandant; eine physische Trennung (eigene Datenbank, eigener Prozess) je Mandant; die
Festlegung, woher der Mandantenkontext stammt (das bestimmt der Driving Adapter in den Grenzen von a)); Gleichheit und
Eindeutigkeit über Mandanten hinweg.

---

#### LH-FA-37 — Mandantenverwaltung

**Beschreibung:** Das Framework verwaltet die Mandanten einer Installation als berechtigten, auditierten
Anwendungsfall der IAM-Module: Es legt einen Mandanten an, sperrt ihn, hebt die Sperre auf und löscht ihn mit Frist;
den eigenen Mandanten kann zusätzlich ein Principal im Mandanten sperren (d)).
Ein Mandant ist selbst ein Objekt der Installation und gehört zu keinem Mandanten; seine Daten gehören ihm.

- a) Zustände: Ein Mandant ist aktiv, gesperrt, zur Löschung vorgemerkt oder gelöscht. Ein neu angelegter Mandant ist
  aktiv; er hat einen leeren Datenraum, eigene Audit-Ereignisse mit eigener Absicherung und eigenem Schlüssel
  (LH-FA-06) und einen eigenen Schlüsselsatz mit Ablage für die Pseudonymisierung (LH-FA-33). Die Mandantenkennung
  ist installationsweit eindeutig und wird nie wiederverwendet, auch nicht nach der Löschung. Das Anlegen nimmt die
  Kennung des Mandanten; es teilt keinen Principal und keine Berechtigung im neuen Mandanten zu, dessen Policy ist
  zunächst leer (Deny-by-default, LH-FA-06).
- b) Sperren: Ein gesperrter Mandant weist jeden Aufruf in seinem Kontext mit einer eindeutigen Fehlerkennung ab, bevor
  ein Zugriff auf Daten erfolgt; seine Daten bleiben unverändert, außer durch das Anwenden der Ablage bei der
  Initialisierung (LH-FA-09, LH-FA-55 d)), das Festhalten zugestellter Ereignisse (LH-FA-04) und das Festhalten der
  Kennung eines Objekts, dessen Anlage in einem Zielsystem vor dem Sperren begonnen hat, sowie eines ungeklärten
  Ausgangs eines vor dem Sperren begonnenen Aufrufs; die daraus entstehenden Aufträge ruhen. Aufträge und zeitgesteuerte
  Übergänge des Mandanten ruhen, solange er gesperrt ist, und werden nach dem Aufheben der Sperre verarbeitet; eine
  Rezertifizierungskampagne, deren Frist in der Sperre ablief, entzieht dann nicht automatisch (LH-FA-42 i)). Das Ruhen
  gilt auch für Entzüge. Nach dem Sperren beginnt kein Aufruf an ein Zielsystem mehr, auch nicht für einen Auftrag in
  Bearbeitung. Ein Aufruf, den das System vorher freigegeben hat, gilt als begonnen und kann während der Sperre noch
  wirken; ein vorher begonnener Vorgang darf dazu noch lesen, aber nichts Weiteres ändern. Liefert das Zielsystem auf
  eine so begonnene Anlage die Kennung des Kontos, hält das System sie fest und, wo das erste Aktivieren aussteht, auch
  das, damit es das Konto nach dem Aufheben als eigenes erkennt; der Auftrag selbst bleibt unverändert. Dasselbe gilt
  für jedes andere Objekt, das das System in einem Zielsystem anlegt; ebenso hält es fest, dass der Ausgang eines
  begonnenen Aufrufs ungeklärt ist. Geht die Antwort verloren oder nennt sie keine Kennung, gilt für ein Konto LH-FA-05
  k), für jedes andere Objekt LH-FA-62 e) und f).
- c) Löschen mit Frist: Die Anforderung der Löschung setzt den Mandanten in den Zustand „zur Löschung vorgemerkt“, in
  dem er sich wie ein gesperrter verhält. Die Löschfrist ist je Installation konfigurierbar (ganze Tage, mindestens ein
  Tag; ein kürzerer Wert wird abgewiesen), und ihr Default ist dokumentiert. Bis zum Ablauf der Frist stellt eine
  Rücknahme den Zustand aktiv ohne Datenverlust wieder her. Mit dem Ablauf entfernt ein zeitgesteuerter Übergang alle
  Daten des Mandanten (Objekte mit Versionshistorie, Relationen, Ereignisse, Aufträge, Organisationseinheiten,
  Konfigurationen führender Quellen mit Verknüpfungen und Laufberichten, Sperrvermerke, Einträge im
  Einschränkungsprotokoll (LH-FA-55), Berichte der Bestandsaufnahme, Ausnehmungen von Konten, Zuordnungen von
  Principals, Zugriffsanfragen, Ausnahmen der Funktionstrennung, Rezertifizierungskampagnen, Regelpakete, Konfiguration,
  Policies, Provisionierungsziele sowie Schlüssel und Ablage der Pseudonymisierung) und setzt den Zustand gelöscht; der
  Mandant bleibt als Objekt bestehen. Die Schlüssel der Pseudonymisierung vernichtet der Übergang über den Port
  (LH-FA-33); eine eigene Umsetzung kann melden, dass der Betreiber vernichtet und die Vernichtung bestätigt. Bis dahin
  bleibt der Mandant zur Löschung vorgemerkt und gesperrt, und das Framework meldet, dass die Vernichtung aussteht. Hat
  der Übergang begonnen, lässt er sich nicht zurücknehmen. Die Schlüssel der Absicherung des Mandanten bleiben erhalten,
  solange Audit-Ereignisse des Mandanten aufbewahrt sind (LH-FA-06 g)). Der Übergang ist idempotent und auditiert, ein
  während eines Ausfalls fälliger Übergang wird nach dem Wiederanlauf nachgeholt, und die Löschung wird im
  Löschprotokoll erfasst, sobald der Übergang beginnt, und nach einem Restore erneut angewendet (LH-RB-12): Allein der
  wiedergekehrte Mandant ist dann gesperrt, bevor das Framework Anfragen bedient, und bleibt es, bis er wieder gelöscht
  ist; die übrigen Mandanten werden bedient, und das Framework meldet die ausstehende Löschung. Die Audit-Ereignisse des
  Mandanten verbleiben nach LH-FA-06.
- d) Berechtigung: Die Verwaltung der Mandanten erfordert eine eigene Berechtigung zur Mandantenverwaltung
  (Deny-by-default, LH-FA-06); bei der ausgelieferten Policy entscheidet darüber allein das Berechtigungsmodell der
  Installation (LH-FA-50 j)). Sie gibt keinen Zugriff auf Daten eines Mandanten und keine Berechtigung in einem
  Mandanten, und eine Berechtigung in einem Mandanten berechtigt nicht zur Mandantenverwaltung. Das Übergeben und
  Aktivieren eines nach LH-FA-14 freigegebenen Stands eines Berechtigungsmodells braucht von niemandem eine Erlaubnis
  (LH-FA-50 e)) und ist davon nicht erfasst; für andere Regelpakete gilt das nicht. Zusätzlich gibt es eine Berechtigung
  im Mandantenkontext zum Sperren des eigenen Mandanten: Sie berechtigt einen Principal allein dazu, den Mandanten zu
  sperren, in dessen Kontext er aufruft. Sie wird im Mandanten per Policy zugeteilt (Deny-by-default, LH-FA-06), gibt
  keinen Zugriff auf Daten und berechtigt zu keinem anderen Übergang und zu keinem anderen Mandanten; Anlegen, Aufheben
  der Sperre, Löschvormerkung, deren Rücknahme und Löschung bleiben bei der Berechtigung zur Mandantenverwaltung. Ein
  gesperrter Mandant weist alle Aufrufe in ihm ab (b)), auch das Aufheben der Sperre durch den Principal, der ihn
  gesperrt hat.
- e) Audit: Jeder Übergang eines Mandanten, auch ein zeitgesteuerter, ist ein Audit-Ereignis im Audit des betroffenen
  Mandanten mit Zustand vorher und nachher und dem auslösenden Principal; ein Fristablauf erscheint als Auslöser
  „System“. Das Ereignis trägt nur Kennungen (LH-RB-12).

**Akzeptanzkriterien:**

- **Happy Path (Anlegen):** Gegeben: Ein Principal mit der Berechtigung zur Mandantenverwaltung. Wenn: er einen neuen
  Mandanten anlegt. Dann: ist der Mandant aktiv mit leerem Datenraum, und im Audit des neuen Mandanten steht das
  Anlegen mit dem Principal als Auslöser; ein Aufruf im Kontext des Mandanten wird nach dessen Policy bearbeitet, und
  die Daten der übrigen Mandanten sind unverändert; das Anlegen teilt im neuen Mandanten keine Berechtigung zu.
- **Happy Path (Sperren des eigenen Mandanten):** Gegeben: Ein aktiver Mandant A mit Daten und ein Principal P in A mit
  der Berechtigung zum Sperren des eigenen Mandanten, ohne Berechtigung zur Mandantenverwaltung. Wenn: P im Kontext von
  A den Mandanten sperrt und danach selbst die Sperre aufzuheben versucht. Dann: ist A gesperrt, und im Audit von A
  steht der Übergang mit Zustand vorher und nachher und P als Auslöser; jeder weitere Aufruf von P in A, auch das
  Aufheben, wird mit einer eindeutigen Fehlerkennung abgewiesen; ein Principal mit der Berechtigung zur
  Mandantenverwaltung hebt die Sperre auf, und A ist aktiv mit unveränderten Daten.
- **Happy Path (Sperren):** Gegeben: Ein aktiver Mandant mit Daten und ein offener Provisionierungsauftrag. Wenn: er
  gesperrt wird und später die Sperre aufgehoben wird. Dann: weist er während der Sperre jeden Aufruf in seinem Kontext
  mit einer eindeutigen Fehlerkennung ab, ohne Mutation und ohne Ereignis, der Auftrag ruht; nach dem Aufheben ist er
  aktiv, seine Daten sind unverändert, und der Auftrag wird verarbeitet; beide Übergänge sind im Audit des Mandanten.
- **Boundary (Sperre während eines Auftrags):** Gegeben: Zwei Aufträge in Bearbeitung; für den einen hat die Anlage
  eines Kontos begonnen, der andere entzieht zwei Zuordnungen, und die erste ist entzogen. Wenn: der Mandant gesperrt
  oder zur Löschung vorgemerkt wird, das Zielsystem danach die Anlage bestätigt und die Kennung des Kontos liefert und
  später die Sperre aufgehoben oder die Vormerkung zurückgenommen wird. Dann: ist während der Sperre die Kennung des
  Kontos festgehalten, beide Aufträge sind unverändert, kein weiterer Aufruf an ein Zielsystem beginnt, außer einem
  Lesen, das zu einem vorher begonnenen Vorgang gehört, und die zweite Zuordnung besteht fort; danach werden beide
  Aufträge verarbeitet, ohne dass die Unterbrechung als gescheiterter Versuch zählt, im Zielsystem steht genau ein
  Konto, das als eigenes erkannt ist, und beide Zuordnungen sind entzogen.
- **Boundary (ungeklärter Ausgang während der Sperre):** Gegeben: Eine Fachdomäne ohne IAM und ein vor dem Sperren
  begonnener Aufruf, der ein Recht herstellt. Wenn: der Mandant gesperrt wird, der Aufruf danach ohne Antwort endet und
  die Sperre später aufgehoben wird. Dann: ist während der Sperre festgehalten, dass sein Ausgang ungeklärt ist, und
  kein weiterer ändernder Aufruf an ein Zielsystem beginnt; nach dem Aufheben gilt LH-FA-62 e).
- **Happy Path (Löschen):** Gegeben: Ein Mandant A mit Objekten mit synthetischen Personendaten, einem
  pseudonymisierten Attribut und einer Löschfrist von einem Tag, und ein Mandant B. Wenn: die Löschung von A angefordert
  wird und die Frist abläuft. Dann: ist A gelöscht; ein Payload-Scanner findet die synthetischen Personendaten und das
  Zusatzwissen von A in Objektspeicher, Versionshistorie, Ereignissen, Aufträgen und der Ablage nicht mehr; A bleibt als
  Objekt bestehen, seine Audit-Ereignisse sind erhalten und von der Prüfung ohne Befund verifizierbar (die Schlüssel
  der Absicherung von A sind erhalten, die Schlüssel der Pseudonymisierung von A vernichtet), die Löschung steht im
  Löschprotokoll, und B ist unverändert.
- **Boundary (Löschfrist):** Gegeben: Eine Löschfrist von genau einem Tag und ein zur Löschung vorgemerkter Mandant.
  Wenn: der zeitgesteuerte Übergang unmittelbar vor und unmittelbar nach Ablauf des Tages läuft, auch wiederholt und
  nach einem Ausfall. Dann: löscht er vor dem Ablauf nichts und danach genau einmal; ein wiederholter Lauf erzeugt keine
  weitere Wirkung und kein zweites Audit-Ereignis für denselben Übergang; ein während des Ausfalls fälliger Übergang
  wird nachgeholt.
- **Boundary (Rücknahme):** Gegeben: Ein zur Löschung vorgemerkter Mandant kurz vor Ablauf der Frist. Wenn: die
  Löschung zurückgenommen wird. Dann: ist er aktiv, seine Daten sind vollständig vorhanden, und der zeitgesteuerte
  Übergang löscht nichts mehr.
- **Boundary (Restore):** Gegeben: Ein Mandant A wurde nach dem Stand einer Sicherung gelöscht, daneben ein Mandant B,
  und die Datenhaltung wird aus dieser Sicherung wiederhergestellt (LH-QA-08); die erneute Löschung von A scheitert
  zunächst. Wenn: das Framework nach dem Restore Anfragen bedient und später die Ursache behoben ist. Dann: ist A anhand
  des Löschprotokolls schon vor der ersten Anfrage gesperrt, jeder Aufruf in A und jede Rücknahme der Löschung wird
  abgewiesen, B wird bedient, die ausstehende Löschung ist gemeldet, und danach ist A gelöscht.
- **Boundary (Vernichtung steht aus):** Gegeben: Ein Mandant mit fälliger Löschung und eine Umsetzung der Schlüssel, bei
  der der Betreiber vernichtet. Wenn: der Übergang läuft, vor und nach der Bestätigung der Vernichtung. Dann: ist der
  Mandant vor ihr nicht gelöscht, sondern gesperrt und zur Löschung vorgemerkt, die Rücknahme wird abgewiesen und die
  ausstehende Vernichtung gemeldet; danach ist er gelöscht.
- **Negative (Berechtigung):** Gegeben: Ein Principal ohne die Berechtigung zur Mandantenverwaltung, auch mit allen
  Berechtigungen innerhalb eines Mandanten. Wenn: er einen Mandanten anlegt, sperrt, entsperrt oder zur Löschung
  vormerkt. Dann: wird die Anfrage mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung
  abgewiesen; bei einem bestehenden Mandanten ist der Versuch als Audit-Ereignis in dessen Audit erfasst.
- **Negative (kein Datenzugriff):** Gegeben: Ein Principal mit der Berechtigung zur Mandantenverwaltung, aber ohne
  Berechtigung in einem Mandanten. Wenn: er Objekte dieses Mandanten liest oder ändert oder dessen Policy anders ändert
  als durch das Aktivieren eines freigegebenen Stands eines Berechtigungsmodells (LH-FA-50 e)). Dann: wird der Zugriff
  verweigert; die Mandantenverwaltung liefert keine Daten des Mandanten.
- **Negative (Sperren des eigenen Mandanten):** Gegeben: Die Mandanten A und B, ein Principal P in A mit der
  Berechtigung zum Sperren des eigenen Mandanten und ein Principal Q in A mit allen Berechtigungen in A außer
  dieser. Wenn: Q A sperrt und P B sperrt, einen Mandanten anlegt, A zur Löschung vormerkt oder die Löschvormerkung
  zurücknimmt, auch P selbst die Sperre von A aufhebt. Dann: wird jede Anfrage mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen; der Versuch ist im Audit des bestehenden
  Mandanten erfasst, und P erhält durch die Berechtigung keinen Zugriff auf Daten von A.
- **Negative (Zustand):** Gegeben: Ein gesperrter, zur Löschung vorgemerkter oder gelöschter Mandant. Wenn: ein Aufruf
  in seinem Kontext eintrifft, ein Mandant mit der Kennung eines bestehenden oder gelöschten Mandanten angelegt wird,
  ein gelöschter Mandant gesperrt oder entsperrt wird oder eine Löschfrist unter einem Tag konfiguriert werden soll.
  Dann: wird der Aufruf bzw. die Änderung mit einer eindeutigen Fehlerkennung abgewiesen, ohne Mutation und ohne
  Ereignis; die bisherige Konfiguration bleibt wirksam.

**Out-of-Scope:** Sicherung, Wiederherstellung und Export einzelner Mandanten; das Zusammenführen, Teilen, Umbenennen
und Verschieben von Mandanten; Hierarchien von Mandanten; das Ändern oder Löschen von Konten in Zielsystemen beim
Löschen eines Mandanten; eine Benutzeroberfläche für die Mandantenverwaltung; ein Principal mit Datenzugriff über
Mandanten (LH-FA-36); ein anderer Übergang als das Sperren des eigenen Mandanten durch eine Berechtigung im Mandanten;
die Vernichtung der Schlüssel der Absicherung nach Ablauf der Aufbewahrung; die erste Berechtigung im neu angelegten
Mandanten (wer sie vergibt und wem, liegt bei der Anwendung; mit der ausgelieferten Policy entsteht sie aus dem ersten
Berechtigungsmodell, LH-FA-50 e)), ein erster Principal beim Anlegen und eine Berechtigung, die Policy eines Mandanten
zu verwalten, die das Framework beim Anlegen zuteilt; welchen Principals zuerst Identitäten zugeordnet werden (LH-FA-24
e)), die dann eine Rollenänderung vorlegen und freigeben (LH-FA-38 f)), und wer ihnen die Berechtigungen dafür gibt
(LH-FA-38, Out-of-Scope).

---

#### LH-FA-38 — Rollen- und Berechtigungskatalog

**Beschreibung:** [Rollen und ihre Berechtigungen](#glossar-rolle-berechtigung) werden je Mandant zentral definiert und
gepflegt. Der Katalog ist die Grundlage der Zuweisungen, der Zugriffsanfragen (LH-FA-39), der Funktionstrennung
(LH-FA-40), der befristeten Zuweisungen (LH-FA-41), der Rezertifizierung (LH-FA-42) und der Berechtigungsberichte
(LH-FA-43).

- a) Eine Rolle ist ein Objekt des Framework-Typs Rolle (LH-FA-01) in genau einem Mandanten (LH-FA-36). Sie trägt Name,
  Beschreibung, Berechtigungen, die verantwortlichen Principals, das Genehmigungskennzeichen (ob die Zuweisung eine
  Genehmigung braucht), die Genehmigungsstufen (LH-FA-47 d)), die zulässigen Identitätsarten (LH-FA-49 d)) und optional
  eine Höchstdauer der Zuweisung in ganzen Tagen (mindestens ein Tag).
- b) Das Genehmigungskennzeichen ist standardmäßig gesetzt, die Genehmigung besteht standardmäßig aus einer Stufe mit
  einer Zustimmung der Verantwortlichen, und zulässig ist allein die Art `PERSON`. Eine Rolle hat immer mindestens einen
  verantwortlichen Principal und mindestens so viele, wie eine Stufe Zustimmungen Verantwortlicher verlangt; eine Stufe
  mit benannten Genehmigenden nennt mindestens so viele, wie sie Zustimmungen verlangt.
- c) Eine Berechtigung ist ein benanntes Recht, das die Rolle bündelt. Ihre Wirkung legen die Policy (LH-FA-06; bei der
  ausgelieferten Umsetzung das Berechtigungsmodell, LH-FA-50), der Regelkatalog (LH-FA-12) und die Abbildung eines Ziels
  (LH-FA-05) fest; eine Berechtigung enthält keinen ausführbaren Code (LH-QA-01) und erweitert weder die Positivliste
  noch die Rechtegrenze eines Ziels. Ändern sich die Berechtigungen einer Rolle, folgt mit der Freigabe der Änderung
  (f)) der Sollzustand aller Identitäten mit einer wirksamen Zuweisung dieser Rolle. Das Lesen der Zuordnungen von
  Principals (LH-FA-24 j)) ist eine eigene Berechtigung, getrennt von der zum Abruf der Berechtigungsberichte
  (LH-FA-43). Ebenso ist die Abfrage zurückgehaltener Aufträge nach einem Restore (LH-FA-55 i)) eine eigene
  Berechtigung, das Verwalten von Vertrauensankern, Ausstellern und Vertrauensdomänen (LH-FA-57 a)) ist je eine eigene
  Berechtigung, und ebenso das Registrieren, Ändern, Sperren und der Schlüsselwechsel einer Quelle von
  Sicherheitsinformationen (LH-FA-60 a)).
- d) Anlegen, Ändern und Löschen einer Rolle sind berechtigt (Deny-by-default, LH-FA-06), brauchen die Freigabe nach f)
  und sind auditiert mit dem Zustand vorher und nachher und versioniert (LH-FA-02). Das Audit nennt davon nur Kennungen,
  Berechtigungsnamen und Kennzeichen (verantwortliche und benannte genehmigende Principals, Genehmigungskennzeichen,
  Genehmigungsstufen, zulässige Identitätsarten, Höchstdauer), nicht Name, Beschreibung oder Werte einer Typerweiterung;
  diese stehen in der Versionshistorie der Rolle. Eine Rolle mit Zuweisungen, offenen Zugriffsanfragen oder einer
  Funktionstrennungsregel, die sie nennt, wird nicht gelöscht.
- e) Eine freigegebene Änderung der Rolle lässt bestehende Zuweisungen unverändert, auch wenn sie das
  Genehmigungskennzeichen setzt oder die Höchstdauer verkürzt. Eine beantragte Zugriffsanfrage wird nach der
  freigegebenen Definition entschieden, die zum Zeitpunkt der Entscheidung gilt; für eine genehmigte, noch nicht
  ausgeführte Anfrage gilt LH-FA-39 j). Abgewiesen wird die Freigabe, wenn eine nicht beendete Zuweisung der Rolle ohne
  genehmigte Anfrage danach eine Genehmigung bräuchte, weil die Rolle Rechte in einem Ziel mit Identitäten auf einer
  Mehrnutzerklasse (LH-FA-05 n)) oder an einen Service-Account ihrer Identität gäbe (LH-FA-39 g)).
- f) Freigabe durch eine zweite Person: Jede Änderung der Rollendefinition im Katalog (Anlegen; Ändern von Name,
  Beschreibung, Berechtigungen, verantwortlichen Principals, Genehmigungskennzeichen, Genehmigungsstufen samt benannten
  Genehmigenden, zulässigen Identitätsarten, Höchstdauer und Feldern einer Typerweiterung; Löschen) wird erst wirksam,
  wenn ein anderer Principal als der Ändernde sie freigibt ([Vier-Augen-Regel](#glossar-vier-augen-regel)). Beide sind
  auch nicht dieselbe Person (LH-FA-06 k)); ist einem der beiden keine Identität zugeordnet (LH-FA-24), wird die
  Freigabe abgewiesen. Freigeben und Ablehnen sind entscheidende Handlungen nach LH-FA-06 j). Niemand gibt eine Änderung
  an der eigenen Rolle frei: Die Freigabe wird abgewiesen, wenn zu ihrem Zeitpunkt eine Identität der Person des
  Freigebenden (LH-FA-06 k)) (1) eine nicht beendete Zuweisung der Rolle hat, auch eine noch nicht begonnene, oder (2)
  Begünstigter einer offenen Zugriffsanfrage auf die Rolle ist (beantragt oder genehmigt, LH-FA-39). Die Freigabe
  braucht eine eigene Berechtigung (Deny-by-default, LH-FA-06). Bis zur Freigabe ist die Änderung offen: Es gilt die
  bisherige Definition, und eine neu angelegte Rolle kann weder beantragt noch zugewiesen werden. Je Rolle ist höchstens
  eine Änderung offen, und freigegeben wird genau der vorgelegte Inhalt. Der Ändernde kann eine offene Änderung
  zurückziehen, ein zur Freigabe berechtigter Principal sie ablehnen; beides lässt die Definition unverändert. Sind bei
  der Freigabe die Bedingungen nach b) oder d) nicht erfüllt, wird die Freigabe abgewiesen, und die Änderung bleibt
  offen. Vorlegen, Freigeben, Ablehnen und Zurückziehen sind auditiert. Kein anderer Weg, auch nicht die
  Objektverwaltung (LH-FA-02), ändert eine Rolle ohne diese Freigabe. Voraussetzung für das Anlegen einer Rolle sind
  mindestens drei Personen mit Identität: Eine legt vor, eine gibt frei und eine dritte ist verantwortlich (LH-FA-06
  k)).
- g) `security-officer` ([Security Officer](#glossar-security-officer)) ist eine feste Systemrolle außerhalb des
  Rollenkatalogs: Sie ist keine Rolle nach a), wird nicht im Katalog gepflegt und nicht beantragt, und keine Rolle des
  Katalogs und keine ihrer Berechtigungen verleiht sie. Wer sie wem zuteilt, liegt bei der Anwendung. Ihr obliegen auch
  die Freigabe zurückgehaltener Aufträge nach einem Restore (LH-FA-55 h)), die Freigabe der Sperre externer Freigaben
  nach einem Restore (LH-FA-61 f)) und das Auslösen einer Schutzoperation (LH-FA-61 k)) und eines Notfallentzugs
  (LH-FA-57 h)).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Im Mandanten A ein zur Rollenpflege berechtigter Principal P und ein zur Freigabe
  berechtigter Principal Q, mit verschiedenen Identitäten. Wenn: P eine Rolle mit Name, Beschreibung, zwei
  Berechtigungen und dem Principal einer dritten Person als verantwortlich, ohne Angabe zum Genehmigungskennzeichen,
  anlegt, Q das freigibt, P danach die Beschreibung ändert und Q auch das freigibt. Dann: kann die Rolle vor der ersten
  Freigabe weder beantragt noch zugewiesen werden, und vor der zweiten gilt die alte Beschreibung; nach der Freigabe ist
  sie in A mit gesetztem Genehmigungskennzeichen, einem Genehmigenden und ohne Höchstdauer gespeichert; die Änderung
  ergibt eine neue Version, beide Stände sind in der Versionshistorie nachvollziehbar, und Vorlegen wie Freigeben stehen
  im Audit mit dem jeweiligen Principal als Auslöser.
- **Boundary (Grenzwerte):** Gegeben: Eine Höchstdauer von genau einem Tag und eine Rolle mit drei Genehmigungsstufen,
  eine davon mit zwei Zustimmungen der Verantwortlichen, und genau zwei verantwortlichen Principals. Wenn: sie vorgelegt
  und freigegeben werden. Dann: werden beide akzeptiert.
- **Boundary (Änderung der Berechtigungen):** Gegeben: Eine Identität mit wirksamer Zuweisung einer Rolle, deren
  Berechtigung eine Gruppenmitgliedschaft in einem Ziel ist. Wenn: das Entfernen der Berechtigung aus der Rolle
  vorgelegt und danach freigegeben wird. Dann: entsteht vor der Freigabe kein Provisionierungsauftrag; mit der Freigabe
  folgt ein Provisionierungsauftrag, der die Mitgliedschaft entzieht, sofern keine andere wirksame Zuweisung der
  Identität sie verlangt; die Zuweisung der Rolle bleibt bestehen.
- **Boundary (offene Änderung):** Gegeben: Eine offene Löschung einer Rolle ohne Zuweisung. Wenn: vor der Freigabe eine
  Zuweisung dieser Rolle entsteht, danach die Freigabe verlangt und schließlich die Änderung zurückgezogen oder
  abgelehnt wird. Dann: wird die Freigabe abgewiesen, und die Änderung bleibt offen; nach Rücknahme bzw. Ablehnung
  besteht die Rolle unverändert, und eine neue Änderung kann vorgelegt werden.
- **Negative:** Gegeben: Ein Principal ohne die Berechtigung zur Rollenpflege, eine Rolle mit weniger verantwortlichen
  Principals als verlangten Zustimmungen Verantwortlicher (auch ohne einen), eine Höchstdauer unter einem Tag oder die
  Löschung einer Rolle mit bestehender Zuweisung. Wenn: die Änderung vorgelegt wird. Dann: wird sie mit einer
  eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen; die Ablehnung ohne Berechtigung wird protokolliert
  (LH-FA-06).
- **Negative (Freigabe):** Gegeben: Eine offene Änderung einer Rolle, je eine für jeden Bestandteil nach f). Wenn: der
  Ändernde selbst, ein anderer Principal derselben Person (auch der einer Dienstidentität, für die er verantwortlich
  ist), ein Principal ohne zugeordnete Identität oder ohne die Berechtigung zur Freigabe sie freigibt, eine zweite
  Änderung derselben Rolle vorgelegt oder die Rolle über die Objektverwaltung ohne Freigabe geändert werden soll. Dann:
  wird jede Anfrage mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen; die Definition bleibt
  unverändert, und der Versuch ist auditiert.
- **Negative (eigene Rolle):** Gegeben: Eine offene Änderung der Rolle R und vier zur Freigabe berechtigte Principals,
  die nicht die Ändernden sind: die Identität des ersten hat eine wirksame Zuweisung von R, die des zweiten eine noch
  nicht begonnene, die des dritten ist Begünstigter einer offenen Zugriffsanfrage auf R, die des vierten verantwortet
  eine Dienstidentität mit Zuweisung von R. Wenn: jeder von ihnen freigibt. Dann: wird jede Freigabe mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen, die Änderung bleibt offen, und jeder
  Versuch ist auditiert.
- **Boundary (eigene Rolle beendet):** Gegeben: Wie zuvor, und die Zuweisung des ersten Principals ist beendet und seine
  Identität Begünstigter keiner offenen Anfrage auf R. Wenn: er freigibt. Dann: wird die Änderung wirksam.
- **Boundary (Audit ohne Texte):** Gegeben: Eine Rolle, deren Name, Beschreibung und Feld einer Typerweiterung
  synthetische Personendaten tragen. Wenn: sie angelegt, geändert und gelöscht wird, jeweils mit Freigabe. Dann: nennen
  die Audit-Ereignisse Kennung, Berechtigungsnamen und Kennzeichen vorher und nachher und enthalten keinen der Texte.
- **Negative (Systemrolle):** Gegeben: Eine Identität, die eine Katalogrolle mit dem Namen `security-officer` trägt,
  ohne dass ihrem Principal die Systemrolle zugeteilt ist. Wenn: der Principal eine Sicherheitssperre aufheben oder eine
  Ausnahme der Funktionstrennung genehmigen will oder eine Zugriffsanfrage auf die Systemrolle gestellt wird. Dann: wird
  jede Anfrage mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen.
- **Negative (Mandant):** Gegeben: Eine Rolle im Mandanten B. Wenn: ein in A berechtigter Principal sie im Kontext von A
  liest, ändert oder zuweist. Dann: verhält sich der Zugriff wie der auf eine nicht vorhandene Rolle (LH-FA-36).

**Out-of-Scope:** Rollenhierarchien und das Verschachteln von Rollen; das Ableiten von Rollen aus bestehenden
Zuweisungen oder Zielbeständen (Role Mining); das Anlegen oder Ändern von Rollen-, Gruppen- oder Policy-Definitionen in
Zielsystemen; die Zuteilung der Systemrolle `security-officer` (g)); welchen Principals zuerst Identitäten zugeordnet
werden (LH-FA-24 e)), die eine Rollenänderung vorlegen und freigeben (f)), und wie die Policy ihnen Berechtigungen
zuteilt (das entscheidet die Anwendung; das Framework hat dafür keinen eigenen Startweg; mit der ausgelieferten Policy
kann das erste Berechtigungsmodell Rechte an Berechtigungen des Sicherheitskontexts knüpfen, LH-FA-50 e)); eine
Benutzeroberfläche.

---

#### LH-FA-39 — Zugriffsanfragen und Genehmigung

**Beschreibung:** Ein Principal beantragt in einer [Zugriffsanfrage](#glossar-zugriffsanfrage) die Zuweisung oder den
Entzug einer Rolle für eine Identität, oder nach LH-FA-52 den Zugriff auf ein einzelnes Objekt; ein Principal, den die
Rolle für eine Stufe als Genehmigenden bestimmt (etwa die [Vorgesetzte](#glossar-vorgesetzte) des Begünstigten, LH-FA-47
d)), oder seine [Vertretung](#glossar-vertretung) (l)), jeweils mit Erlaubnis der Policy, gibt die
[Genehmigung](#glossar-genehmigung) oder lehnt ab.

- a) Eine Anfrage nennt den Antragsteller (Principal), den Begünstigten (Identität), die Rolle, die Art (Zuweisung oder
  Entzug), eine Begründung (Pflicht) und, bei einer Zuweisung, optional eine Gültigkeit mit Beginn und Ende (LH-FA-41).
  Für sich selbst und für andere beantragt ein Principal, soweit die Policy es erlaubt (Deny-by-default, LH-FA-06). Je
  Identität, Rolle und Art ist höchstens eine Anfrage offen.
- b) Zustände: beantragt, genehmigt, abgelehnt, zurückgezogen, verfallen, ausgeführt, gescheitert. Eine neue Anfrage ist
  beantragt; von dort wird sie genehmigt, abgelehnt, zurückgezogen (nur durch den Antragsteller), verfällt oder
  scheitert (nur beim Austritt oder Löschen des Begünstigten, bei einem Zugriff nach LH-FA-52 auch beim Löschen des
  Zielobjekts, j)). Eine genehmigte Anfrage wird ausgeführt, scheitert (j)) oder ist wieder beantragt, wenn eine
  Zustimmung entfällt (c), LH-FA-47 c)). Abgelehnt, zurückgezogen, verfallen, ausgeführt und gescheitert sind
  Endzustände; offen ist eine Anfrage, die beantragt oder genehmigt ist.
- c) Genehmigen und ablehnen darf nur ein Principal, den die Rolle für die offene Stufe als Genehmigenden bestimmt
  (LH-FA-47 d)) oder der eine solche Person vertritt (l)), und dem die Policy das Genehmigen ausdrücklich erlaubt
  (Deny-by-default, LH-FA-06); keines von beidem genügt allein. Er erfüllt die Bedingung nach LH-FA-06 j) und hat die
  Vorgesetzte des Begünstigten nicht zuletzt gesetzt (LH-FA-47 c)). Er ist weder der Antragsteller noch der Begünstigte
  und nicht dieselbe Person wie einer von beiden ([Vier-Augen-Regel](#glossar-vier-augen-regel), LH-FA-06 k)). Die
  Genehmigung hat eine bis drei Stufen, die nacheinander entschieden werden; offen ist die erste Stufe, der Zustimmungen
  fehlen. Alle Zustimmenden einer Anfrage, über alle Stufen, sind verschiedene Principals, die auch nicht dieselbe
  Person sind; eine vertretene Person und ihre Vertretung zählen zusammen höchstens einmal. Bis zu den Zustimmungen
  aller Stufen bleibt die Anfrage beantragt. Eine Ablehnung in einer Stufe braucht eine Begründung und beendet die
  Anfrage. Entfällt eine Zustimmung, entfallen auch die Zustimmungen aller späteren Stufen. Die Antragsfrist (e)) gilt
  für die ganze Anfrage. Diese Regeln gelten für beide Arten der Anfrage und auch für Rollen ohne
  Genehmigungskennzeichen. Braucht die Anfrage eine Ausnahme der Funktionstrennung, genehmigt sie nicht, wer die
  Ausnahme genehmigt hat (LH-FA-40 c)). Wechselt die Identität eines Zustimmenden in die Sicherheitssperre (LH-FA-32),
  entfällt seine Zustimmung, solange die Anfrage nicht ausgeführt ist; eine genehmigte Anfrage ist damit wieder
  beantragt (auditiert, Auslöser „System“).
- d) Welche Identität des Mandanten ein Principal ist, bestimmt die Zuordnung des Frameworks (LH-FA-24). Ist dem
  Entscheidenden keine Identität zugeordnet, ist die Vier-Augen-Regel nicht prüfbar, und die Entscheidung wird
  abgewiesen (fail-closed).
- e) Eine beantragte Anfrage verfällt nach Ablauf der Antragsfrist. Die Antragsfrist ist je Installation konfigurierbar
  (ganze Tage, mindestens ein Tag; ein kürzerer Wert wird abgewiesen), ihr Default sind 14 Tage, und sie beginnt mit dem
  Antrag. Nach ihrem Ablauf wird die Anfrage weder genehmigt noch abgelehnt, auch wenn der Verfall noch aussteht. Der
  zeitgesteuerte Verfall ist idempotent, wird nach einem Ausfall nachgeholt und ruht, solange der Mandant gesperrt ist
  (LH-FA-37).
- f) Nach der Genehmigung folgen die Zuweisung bzw. der Entzug und die Provisionierung. Ausgeführt ist die Anfrage, wenn
  die Zuweisung bzw. der Entzug im System gespeichert und die Provisionierungsaufträge erzeugt sind, was gemeinsam mit
  dem Zustand oder gar nicht geschieht (für eine Identität im Zustand `PLANNED` entstehen sie erst mit dem Eintritt,
  LH-FA-48 b)); deren Ergebnis führt der Auftrag (LH-FA-05). Eine Unterbrechung zwischen Genehmigung und Ausführung wird
  genau einmal nachgeholt (LH-QA-02).
- g) Braucht eine Rolle eine Genehmigung, wird eine direkte Zuweisung abgewiesen. Direkt ist jede Zuweisung, die nicht
  aus einer genehmigten Anfrage stammt, auch eine aus dem Regelkatalog (LH-FA-12) oder aus einem Prozess. Eine
  Genehmigung braucht eine Rolle mit Genehmigungskennzeichen und, auch ohne dieses, jede Rolle, die Rechte in einem Ziel
  gibt, also dort mindestens einer ihrer Berechtigungen eine Zuordnung gibt, wenn die freigegebene Abbildung des Ziels
  Identitäten auf eine Mehrnutzerklasse legt (LH-FA-05 n)) oder, dann allein für diese Identität, wenn die Identität
  dort einen [Service-Account](#glossar-service-account) führt (LH-FA-25 f)). Geprüft wird bei jeder Zuweisung nach dem
  dann geltenden Stand von Rolle, Abbildung und Konten. Die Freigabe einer Rollenänderung (LH-FA-38 f)) bzw. einer
  Abbildung (LH-FA-05 l)) und die Zuordnung eines Service-Accounts (LH-FA-46 c)), nach denen eine genehmigungspflichtige
  Rolle dieser Art eine nicht beendete Zuweisung ohne genehmigte Anfrage hätte, werden mit einer eindeutigen
  Fehlerkennung abgewiesen und auditiert; eine abgewiesene Änderung bleibt offen, bis diese Zuweisungen beendet sind.
  Nicht zugesagt ist, dass eine Prüfung, auch die Vier-Augen-Regel, die Funktionstrennung und die Rezertifizierung,
  berücksichtigt, wer ein Zielobjekt einer Mehrnutzerklasse oder ein Client-Geheimnis mitnutzt. Niemand weist einer
  Identität der eigenen Person (LH-FA-06 k)) direkt eine Rolle zu, auch keine ohne Genehmigungskennzeichen; dafür
  braucht es eine Zugriffsanfrage, die eine andere Person genehmigt (c)). Der direkte Entzug bleibt nach der Policy
  zulässig, ebenso die Entzüge durch Lebenszyklus (LH-FA-32), Fristende (LH-FA-41), Rezertifizierung (LH-FA-42) und
  Prozesse (LH-FA-50 g)); sie brauchen keine Anfrage.
- h) Einer Identität im Zustand `DELETED` oder `DISABLED` mit dem Grund `LEFT` wird keine Rolle zugewiesen (LH-FA-32);
  Entzüge bleiben möglich. Einer Identität im Zustand `PLANNED` wird zugewiesen, mit Wirkung ab dem Eintritt (LH-FA-48).
  Für Identitätsarten und Dienstidentitäten ohne Verantwortliche gilt LH-FA-49.
- i) Jeder Schritt (Antrag, jede Zustimmung und ihr Entfall, Ablehnung, Rücknahme, Verfall, Ausführung, Scheitern mit
  seinem codierten Grund) ist ein Audit-Ereignis, ein zeitgesteuerter und das Scheitern mit dem Auslöser „System“. Die
  Audit-Ereignisse tragen die Begründungen nicht (LH-RB-12); die Begründungen stehen bei der Anfrage und werden mit dem
  Löschen der begünstigten Identität entfernt (LH-FA-02).
- j) Kann eine genehmigte Anfrage nicht ausgeführt werden, ist sie gescheitert. Tritt der Begünstigte aus (Übergang nach
  `DISABLED` mit `LEFT`, LH-FA-32) oder wird seine Identität gelöscht (LH-FA-02), so scheitert jede offene Anfrage zu
  ihm, beantragt oder genehmigt und gleich welcher Art, sofort und gemeinsam mit dem Übergang bzw. der Löschung; ebenso
  scheitert eine offene Anfrage nach LH-FA-52 mit dem Löschen ihres Zielobjekts. Der Grund ist ein Wert einer
  geschlossenen, codierten Menge ohne Freitext: Begünstigter nicht zuweisbar (Zustand nach h), die Identität ist
  gelöscht oder sie ist eine Dienstidentität ohne wirksame Verantwortliche); Funktionstrennungskonflikt ohne gültige
  Ausnahme (LH-FA-40); Rolle geändert (die gegebenen Zustimmungen erfüllen ihre Genehmigungsstufen nicht mehr, sie lässt
  die Identitätsart des Begünstigten nicht mehr zu oder die Gültigkeit verletzt ihre Höchstdauer, LH-FA-38); beantragtes
  Ende vergangen (LH-FA-41); Zuweisungsstand geändert (die zu entziehende Zuweisung besteht nicht mehr, oder die Rolle
  ist bereits ohne Ende zugewiesen; bei einem Zugriff entsprechend, auch bei verletzter Kardinalität); Zielobjekt
  gelöscht; Angebot geändert (bei einem Zugriff anstelle von „Rolle geändert“, auch wenn das Angebot nicht mehr
  besteht); Änderung zu eigenen Gunsten (die Ausführung brächte den Zustimmenden einen nicht ausgenommenen Vorteil,
  LH-FA-52 c), oder die Verarbeitung wiese damit eine Rolle zu, die sie nach LH-FA-50 g) nicht zuweist). Das Scheitern
  hat keine Teilwirkung: Es entstehen weder Zuweisung noch Entzug noch Provisionierungsauftrag. Ein vorübergehender
  technischer Fehler und die Sperre des Mandanten lassen die Anfrage nicht scheitern; die Ausführung wird nachgeholt
  (f)). Der codierte Grund nennt weder den Grund der Deaktivierung noch dessen Code (LH-FA-32). Nach dem Scheitern ist
  eine neue Anfrage zulässig. Steht ein Hindernis schon bei der Entscheidung fest, wird die Genehmigung abgewiesen, und
  die Anfrage bleibt beantragt.
- k) Eine Anfrage liest ihr Antragsteller. Wer für die Rolle bzw. das Zielobjekt verantwortlich oder die Vorgesetzte des
  Begünstigten ist, liest die Anfragen dazu, auch nach ihrem Ende und samt Begründung, wenn ihm die Policy das
  Genehmigen von Zugriffsanfragen ausdrücklich erlaubt (Deny-by-default, LH-FA-06 i)); die Verantwortung bzw. das
  Verhältnis allein genügt nicht, und eine eigene Erlaubnis zum Lesen braucht er dann nicht. Wer so nicht berechtigt
  ist, braucht eine ausdrückliche Erlaubnis der Policy zum Lesen, außer nach dem folgenden Satz. Wer eine beantragte
  Anfrage in diesem Zeitpunkt nach c) entscheiden darf, auch als benannter Genehmigender oder in Vertretung (l)), liest
  sie, solange er das darf; als Erlaubnis dafür gilt seine Erlaubnis zum Entscheiden. Die Begründungen sieht nur, wer
  die Anfrage lesen darf.
- l) Vertretung: Eine Identität der Art `PERSON` kann für das Genehmigen von Zugriffsanfragen und das Rezertifizieren
  (LH-FA-42) eine andere solche Identität des Mandanten befristet als ihre [Vertretung](#glossar-vertretung) festlegen,
  höchstens für die je Installation einstellbare Höchstdauer (ganze Tage, mindestens ein Tag, Default 90); auch ihre
  Vorgesetzte (LH-FA-47) kann das für sie tun. Das Festlegen ist eine entscheidende Handlung (LH-FA-06 j)), braucht eine
  Erlaubnis der Policy und ist wie das Beenden, das beiden und der Vorgesetzten offensteht, auditiert. Niemand legt sich
  selbst als Vertretung fest (LH-FA-06 k)). Die Vertretung handelt im eigenen Namen. Sie darf bei einer Anfrage oder
  Zuweisung nur, was die vertretene Person dort selbst dürfte, und nur, wenn weder gegen sie noch gegen die vertretene
  Person ein Ausschluss nach c) bzw. LH-FA-42 b) besteht und wer die Vertretung festgelegt hat weder Antragsteller noch
  Begünstigter ist noch dieselbe Person wie einer von beiden. Wer eine Vertretung festgelegt hat, die vertretene Person
  und die Vertretung zählen in einer Anfrage zusammen höchstens einmal. Zusätzlich muss die Policy ihr das Entscheiden
  in Vertretung ausdrücklich erlauben. Sie ist nicht weitergebbar. Sie wirkt nicht, solange die vertretene Identität
  unter Sicherheitssperre steht, und endet, wenn eine der beiden austritt, `DELETED` oder gelöscht wird; während einer
  Beurlaubung wirkt sie. Eine von der Vorgesetzten festgelegte Vertretung endet, wenn diese nicht mehr Vorgesetzte der
  vertretenen Person ist. Die Sicherheitssperre der Identität einer Person selbst beendet die von ihr festgelegten
  Vertretungen, die eigenen wie die für andere; sie leben mit dem Aufheben der Sperre nicht auf. Mit der
  Sicherheitssperre der Identität der vertretenen oder der festlegenden Person selbst entfallen die noch nicht
  ausgeführten, in dieser Vertretung gegebenen Zustimmungen. Die Sicherheitssperre einer von der festlegenden Person
  verantworteten Dienstidentität beendet keine Vertretung und lässt die Zustimmungen bestehen. Andere
  entscheidende Handlungen und die Eskalation an den Security Officer vertritt niemand.
- m) Bestellkatalog: Das Framework beantwortet dem anfragenden Principal für eine Identität seitenweise und vollständig,
  was er beantragen kann: Rollen und [Zugriffsangebote](#glossar-zugriffsangebot) (LH-FA-52), zu einem Angebot ebenso
  die Zielobjekte. Ein Eintrag steht genau dann darin, wenn bei gleichem Stand ein Antrag dieses Principals auf den
  Zugriff für diese Identität angenommen würde, oder wenn die Identität ihn schon hat oder eine Anfrage dazu offen ist;
  dieser Stand wird ausgewiesen, für eine andere Person als den Aufrufer nur, soweit die Policy ihm das Lesen erlaubt,
  sonst fehlt der Eintrag. Ändert sich der Stand beim Blättern, enthält keine Seite einen beim Abruf nicht zulässigen
  Eintrag, und kein durchgehend zulässiger fehlt; sonst scheitert der Abruf. Je Eintrag nennt der Katalog Kennung, Art
  (Rolle oder Angebot), Name, Beschreibung, die Felder der Typerweiterung, eine Höchstdauer und die Genehmigungsstufen
  ihrer Art nach ohne Personen; je Zielobjekt die Kennung und die im Angebot benannte Anzeigeangabe, pseudonymisierte
  nur als Pseudonym. Er ist nach Name und Beschreibung durchsuchbar, Zielobjekte nach der Anzeigeangabe, und nach
  Feldern der Typerweiterung filterbar. Er setzt keine Erlaubnis zum Lesen des Rollenkatalogs, der Angebote oder der
  Zielobjekte voraus und nennt nur diese Angaben.
- n) [Sammelanfrage](#glossar-sammelanfrage): Ein Principal beantragt für eine Identität mehrere Zuweisungen von Rollen
  und Zugriffe auf einzelne Objekte (LH-FA-52) auf einmal, mit einer Begründung und je Posten eigener Gültigkeit,
  höchstens so viele wie je Installation eingestellt (mindestens einer, Default 20). Er kann sie vorab prüfen lassen,
  ohne dass etwas entsteht; das Ergebnis nennt je Posten alle Gründe, die ihn unzulässig machen, auch Konflikte der
  Posten untereinander, etwa der Funktionstrennung (LH-FA-40); allein eine fehlende Erlaubnis oder ein nicht vorhandenes
  Objekt beendet die Prüfung eines Postens. Dieselben Gründe nennt die Abweisung beim Einreichen. Ist beim Einreichen
  ein Posten unzulässig, entsteht keine Anfrage. Sonst wird jeder Posten gemeinsam mit den übrigen zu einer gewöhnlichen
  Anfrage nach a) bis l) mit gemeinsamer Sammelkennung; Genehmigung, Frist, Ausführung und Lesen gelten je Anfrage, ein
  gemeinsames Ergebnis gibt es nicht. Der Antragsteller kann einzeln oder alle noch beantragten Anfragen der
  Sammelanfrage zusammen zurückziehen. Berechtigt ist, wer jeden Posten einzeln beantragen dürfte. Nicht zugesagt ist,
  dass Prüfung und Einreichen Konflikte mit zuvor gestellten offenen Anfragen nennen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Rolle R mit Genehmigungskennzeichen und einem Genehmigenden, eine aktive Identität I,
  ein zum Antrag berechtigter Principal P und der verantwortliche Principal A, dem die Policy das Genehmigen erlaubt und
  der weder P noch I ist. Wenn: P die Zuweisung von R an I mit Begründung beantragt und A genehmigt. Dann: ist die
  Anfrage ausgeführt, I trägt R, der Provisionierungsauftrag ist erzeugt, und Antrag, Genehmigung und Ausführung stehen
  im Audit ohne den Text der Begründung. Wenn danach der Entzug beantragt und genehmigt wird, ist die Zuweisung entzogen
  und der Entzug provisioniert.
- **Boundary (zwei Genehmigende):** Gegeben: Eine Rolle, die zwei Genehmigende verlangt, mit den verantwortlichen
  Principals A und B. Wenn: A zustimmt, A erneut zustimmt und danach B zustimmt. Dann: bleibt die Anfrage nach den
  Zustimmungen von A beantragt und ohne Zuweisung; erst mit der Zustimmung von B ist sie genehmigt und wird ausgeführt.
- **Boundary (Antragsfrist):** Gegeben: Zwei beantragte Anfragen und eine Antragsfrist von 14 Tagen. Wenn: die eine
  unmittelbar vor Ablauf genehmigt wird und für die andere die Frist während eines Ausfalls abläuft. Dann: wird die
  erste ausgeführt; die andere ist nach dem Wiederanlauf genau einmal verfallen, mit einem Audit-Ereignis, ohne
  Zuweisung.
- **Negative (nach der Antragsfrist):** Gegeben: Zwei beantragte Anfragen, deren Antragsfrist während eines Ausfalls
  bzw. während einer Mandantensperre abgelaufen ist und deren Verfall noch aussteht. Wenn: nach dem Wiederanlauf bzw.
  dem Aufheben der Sperre ein bestimmter Principal die eine genehmigt und die andere ablehnt. Dann: wird jede
  Entscheidung mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen, ohne Zuweisung und
  Provisionierungsauftrag; der zeitgesteuerte Verfall setzt jede Anfrage genau einmal auf verfallen.
- **Boundary (Wiederanlauf):** Gegeben: Ein Abbruch nach der Genehmigung und vor der Ausführung, dessen Voraussetzungen
  fortbestehen. Wenn: das Framework erneut initialisiert wird. Dann: wird die Anfrage ausgeführt, und es gibt genau eine
  Zuweisung und keine doppelte Wirkung im Ziel.
- **Boundary (Ablehnung und Rücknahme):** Gegeben: Zwei beantragte Anfragen. Wenn: ein verantwortlicher Principal die
  eine mit Begründung ablehnt und der Antragsteller die andere zurückzieht. Dann: sind sie abgelehnt bzw. zurückgezogen,
  ohne Zuweisung und ohne Provisionierungsauftrag.
- **Boundary (gescheitert):** Gegeben: Genehmigte, noch nicht ausgeführte Zuweisungsanfragen, nach deren Genehmigung je
  einer der Fälle eintritt: eine neue Funktionstrennungsregel macht die Rolle unverträglich, die freigegebene
  Rollendefinition verlangt eine zweite Genehmigung bzw. verkürzt die Höchstdauer unter die beantragte Gültigkeit, oder
  das beantragte Ende ist vergangen; dazu eine genehmigte Entzugsanfrage, deren Zuweisung inzwischen entzogen ist. Wenn:
  die Ausführung läuft, auch wiederholt. Dann: ist jede Anfrage genau einmal gescheitert, mit dem zugehörigen codierten
  Grund nach j), ohne Zuweisung, Entzug oder Provisionierungsauftrag aus der Anfrage und mit genau einem Audit-Ereignis
  mit dem Auslöser „System“; eine neue Anfrage für dieselbe Identität, Rolle und Art wird nicht wegen der gescheiterten
  abgewiesen.
- **Boundary (Austritt und Löschen):** Gegeben: Für eine Identität je eine beantragte und eine genehmigte, noch nicht
  ausgeführte Anfrage, darunter eine Entzugsanfrage, und für eine zweite Identität eine beantragte Anfrage. Wenn: die
  erste mit dem Grund `LEFT` deaktiviert und die zweite gelöscht wird. Dann: ist jede dieser Anfragen mit dem Übergang
  bzw. der Löschung gescheitert, mit dem Grund „Begünstigter nicht zuweisbar“, der Austritt und Löschen nicht
  unterscheidet, ohne Wirkung aus der Anfrage und mit je einem Audit-Ereignis mit dem Auslöser „System“; eine danach
  verlangte Entscheidung wird abgewiesen. Eine Deaktivierung mit einem anderen Grund lässt Anfragen offen.
- **Boundary (vorübergehender Fehler):** Gegeben: Eine genehmigte Anfrage, bei deren Ausführung die Datenhaltung
  vorübergehend nicht verfügbar ist. Wenn: sie wieder verfügbar ist. Dann: wird die Anfrage genau einmal ausgeführt und
  gilt nicht als gescheitert.
- **Negative (Vier-Augen-Regel):** Gegeben: Eine beantragte Anfrage. Wenn: der Antragsteller, der Begünstigte, ein
  Principal, den die Rolle nicht als Genehmigenden bestimmt, ein anderer Principal der Person des Antragstellers oder
  Begünstigten, die Verantwortliche einer begünstigten Dienstidentität oder ein Principal ohne zugeordnete Identität
  genehmigt, auch wenn er sonst bestimmt ist. Dann: wird die Entscheidung mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen; die Anfrage bleibt beantragt, und der Versuch ist auditiert.
- **Negative (ohne Erlaubnis der Policy):** Gegeben: Eine beantragte Anfrage und ein verantwortlicher Principal der
  Rolle, für den die Policy keine Festlegung zum Genehmigen trifft. Wenn: er zustimmt oder ablehnt. Dann: wird die
  Entscheidung mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen; die Anfrage bleibt beantragt, und
  der Versuch ist auditiert.
- **Negative (Lesen ohne Erlaubnis):** Gegeben: Eine beantragte Anfrage, ein verantwortlicher Principal der Rolle ohne
  Festlegung der Policy und ein weiterer Principal ohne Erlaubnis, die beide nicht der Antragsteller sind. Wenn: sie
  die Anfrage lesen. Dann: wird jeder Zugriff mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen, und
  die Begründung wird nicht offengelegt; der Antragsteller liest seine Anfrage.
- **Boundary (Lesen durch Verantwortliche):** Gegeben: Eine abgelehnte Anfrage, eine verantwortliche Person der Rolle
  mit Erlaubnis der Policy zum Genehmigen und ohne eigene zum Lesen. Wenn: sie die Anfrage liest. Dann: gelingt es samt
  Begründung.
- **Negative (Rechte an Mehrnutzerklassen):** Gegeben: Je ein Ziel, dessen Abbildung Identitäten auf Gruppen, auf
  AWS-IAM-Rollen bzw. auf Kubernetes-Dienstkonten legt, eine Rolle R ohne Genehmigungskennzeichen, deren Berechtigung
  dort eine Zuordnung gibt, und die Identität G, die für ein solches Zielobjekt steht. Wenn: ein zur Zuweisung
  berechtigter Principal, der das Zielobjekt mitnutzt, und ein Prozess R an G direkt zuweisen und danach R für G
  beantragt wird, was eine andere Person genehmigt. Dann: werden beide direkten Zuweisungen mit einer eindeutigen
  Fehlerkennung ohne Zustandsänderung abgewiesen und auditiert; die genehmigte Anfrage wird ausgeführt.
- **Boundary (gewöhnliche Benutzerkonten):** Gegeben: Ein Ziel, dessen Abbildung Identitäten auf Benutzer legt, die
  keine Mehrnutzerklasse sind (LH-FA-05 n)), und eine Rolle ohne Genehmigungskennzeichen, deren Berechtigungen allein
  dort eine Zuordnung geben. Wenn: ein berechtigter Principal sie der Identität einer anderen Person direkt zuweist, die
  dort keinen Service-Account führt. Dann: gelingt die Zuweisung.
- **Boundary (Erklärung des Betreibers):** Gegeben: Zwei Kubernetes-Ziele, deren Abbildungen Identitäten auf Benutzer
  legen, eines mit der Erklärung des Betreibers nach LH-FA-05 n), und je eine Rolle ohne Genehmigungskennzeichen mit
  Rechten allein dort. Wenn: beide Rollen direkt zugewiesen werden, der Betreiber eine Erklärung für Gruppen abgeben
  will, die erste Erklärung zurücknimmt und die Rolle ihres Ziels danach einer weiteren Identität direkt zugewiesen
  werden soll. Dann: gelingt allein die Zuweisung im Ziel mit Erklärung; die Erklärung für Gruppen wird abgewiesen;
  nach der Rücknahme bleibt die bestehende Zuweisung, die neue wird abgewiesen, und Erklären und Zurücknehmen stehen im
  Audit.
- **Negative (Rechte an Mehrnutzerklassen, spätere Freigabe):** Gegeben: Eine direkte Zuweisung einer Rolle ohne
  Genehmigungskennzeichen, deren Berechtigungen in keinem solchen Ziel eine Zuordnung geben. Wenn: eine Abbildung bzw.
  eine Rollenänderung freigegeben werden soll, nach der sie eine gäben, und nach dem Entzug der Zuweisung erneut. Dann:
  wird die erste Freigabe mit einer eindeutigen Fehlerkennung abgewiesen und auditiert, die Änderung bleibt offen, und
  kein Auftrag entsteht; die zweite gelingt.
- **Negative (Selbstzuweisung):** Gegeben: Eine Rolle ohne Genehmigungskennzeichen und ein zur Zuweisung berechtigter
  Principal, dessen Person auch eine Dienstidentität verantwortet. Wenn: er die Rolle seiner Identität, der
  Dienstidentität und einer anderen Person direkt zuweist und danach für sich beantragt, was eine andere berechtigte
  Person genehmigt. Dann: werden die ersten beiden Zuweisungen ohne Zustandsänderung abgewiesen und auditiert; die
  dritte und die Anfrage gelingen.
- **Negative (direkte Zuweisung):** Gegeben: Eine Rolle mit Genehmigungskennzeichen. Wenn: ein zur Zuweisung
  berechtigter Principal oder eine Regel des Regelkatalogs sie direkt zuweisen will. Dann: wird die Zuweisung mit einer
  eindeutigen Fehlerkennung abgewiesen; es entstehen weder Zuweisung noch Provisionierungsauftrag.
- **Negative (Anfrage und Zustand):** Gegeben: Eine Anfrage ohne Begründung, eine für eine andere Identität ohne
  Erlaubnis der Policy, eine Zuweisung an eine ausgetretene Identität, ein Entzug einer nicht zugewiesenen Rolle, die
  Zuweisung einer bereits ohne Ende zugewiesenen Rolle, eine zweite offene Anfrage gleicher Art, eine Ablehnung ohne
  Begründung oder eine Entscheidung, Rücknahme oder Ausführung zu einer Anfrage in einem Endzustand, auch einer
  gescheiterten. Wenn: sie eintrifft. Dann: wird sie mit einer eindeutigen Fehlerkennung ohne Zustandsänderung
  abgewiesen.
- **Negative (Sperre des Zustimmenden):** Gegeben: Eine Anfrage mit zwei Genehmigenden und einer Zustimmung und eine
  genehmigte, noch nicht ausgeführte Anfrage. Wenn: der Zustimmende unter `SECURITY_HOLD` gestellt wird und danach der
  zweite zustimmt bzw. die Ausführung läuft. Dann: zählt seine Zustimmung nicht, beide Anfragen sind beantragt und ohne
  Zuweisung und Provisionierungsauftrag, und der Entfall ist auditiert.
- **Boundary (Stufen):** Gegeben: Eine Rolle mit den Stufen Vorgesetzte, Verantwortliche und benannte Genehmigende.
  Wenn: jemand der dritten Stufe vor der zweiten zustimmt und danach die Stufen der Reihe nach zustimmen. Dann: wird die
  vorzeitige Zustimmung abgewiesen, und erst mit der dritten Stufe ist die Anfrage genehmigt; eine Ablehnung in der
  zweiten Stufe hätte sie beendet.
- **Happy Path (Vertretung):** Gegeben: Eine verantwortliche Person A in Beurlaubung mit befristeter Vertretung durch B,
  dem die Policy das Entscheiden in Vertretung erlaubt. Wenn: B eine Anfrage genehmigt. Dann: wird sie ausgeführt, und
  das Audit nennt B und die vertretene Person.
- **Negative (Vertretung):** Gegeben: Anfragen, bei denen die vertretene Person oder wer die Vertretung festgelegt hat
  antragstellend oder begünstigt ist, eine abgelaufene Vertretung, eine über der Höchstdauer, eine Vertretung der
  Vertretung, eine Person, die sich selbst festlegen will, und eine Zustimmung der Vorgesetzten, die die Vertretung
  festgelegt hat, neben der Zustimmung dieser Vertretung. Wenn: jeweils entschieden bzw. festgelegt wird. Dann: wird
  jede Handlung abgewiesen und auditiert.
- **Boundary (Sperre der vertretenen Person):** Gegeben: Eine genehmigte, noch nicht ausgeführte Anfrage mit einer
  Zustimmung in Vertretung. Wenn: die vertretene Person unter `SECURITY_HOLD` gestellt wird. Dann: entfällt die
  Zustimmung, die Anfrage ist wieder beantragt, und der Entfall ist auditiert.
- **Boundary (Sperre der festlegenden Person):** Gegeben: Eine selbst festgelegte Vertretung und eine, die eine
  Vorgesetzte für eine unterstellte Person festgelegt hat. Wenn: die jeweils festlegende Person unter `SECURITY_HOLD`
  gestellt und die Sperre später aufgehoben wird. Dann: sind beide mit der Sperre beendet und wirken auch danach nicht.
- **Boundary (Sperre einer verantworteten Dienstidentität):** Gegeben: Eine selbst festgelegte Vertretung mit einer
  gegebenen Zustimmung, und die festlegende Person verantwortet eine Dienstidentität. Wenn: allein die Dienstidentität
  unter `SECURITY_HOLD` gestellt wird. Dann: bleiben die Vertretung und die Zustimmung bestehen.
- **Boundary (Bestellkatalog):** Gegeben: Rollen und ein Zugriffsangebot mit Zielobjekten: beantragbare, solche ohne
  Erlaubnis, mit unpassender Identitätsart, schon vorhandene, mit offener Anfrage und mit einer Stufe, deren fehlende
  Besetzung den Antrag abweist (LH-FA-47 e), LH-FA-52 c)). Wenn: ein Principal den Katalog für sich liest, nach einer
  Kategorie filtert und für jeden nicht als vorhanden oder offen ausgewiesenen Eintrag einen Antrag stellt. Dann: werden
  genau diese Anträge angenommen, vorhandene und offene sind ausgewiesen, und die übrigen fehlen.
- **Boundary (Lesen beim Entscheiden):** Gegeben: Eine beantragte Anfrage, eine benannte Genehmigende der offenen Stufe
  und eine Vertretung, beide mit Erlaubnis der Policy zum Entscheiden und ohne eigene zum Lesen. Wenn: sie die Anfrage
  lesen, solange sie entscheiden dürfen, und erneut nach der eigenen Zustimmung bzw. nach dem Ende der Vertretung. Dann:
  gelingt das erste samt Begründung, und danach wird der Zugriff abgewiesen.
- **Happy Path (Sammelanfrage):** Gegeben: Eine Rolle und ein Zugriff auf ein Objekt mit verschiedenen Genehmigenden.
  Wenn: ein Principal beides für eine Identität in einer Sammelanfrage beantragt, einer zustimmt und der andere ablehnt.
  Dann: wird allein der genehmigte Posten ausgeführt, und beide Anfragen nennen die Sammelkennung.
- **Negative (Sammelanfrage):** Gegeben: Zwei Rollen, die eine Funktionstrennungsregel ausschließt, und ein dritter
  zulässiger Posten, ohne Ausnahme. Wenn: die Sammelanfrage geprüft und eingereicht wird. Dann: nennt die Prüfung beide
  Rollen als Konflikt, und es entsteht beim Einreichen keine Anfrage.
- **Boundary (alle Gründe):** Gegeben: Ein Posten, dessen Rolle die Identitätsart nicht zulässt und zugleich gegen eine
  Funktionstrennungsregel mit einer bestehenden Zuweisung verstößt, und ein Posten ohne Erlaubnis zum Beantragen. Wenn:
  die Sammelanfrage geprüft und eingereicht wird. Dann: nennen Prüfung und Abweisung für den ersten Posten beide Gründe
  und für den zweiten allein die fehlende Erlaubnis.
- **Boundary (Höchstzahl):** Gegeben: Eine eingestellte Höchstzahl von Posten. Wenn: eine Sammelanfrage mit genau so
  vielen und eine mit einem Posten mehr eingereicht wird. Dann: entstehen aus der ersten die Anfragen, und die zweite
  wird mit einer eindeutigen Fehlerkennung abgewiesen, ohne dass etwas entsteht.
- **Boundary (Sammelanfrage zurückziehen):** Gegeben: Eine Sammelanfrage mit drei Posten, von denen einer schon
  ausgeführt ist. Wenn: der Antragsteller alle zurückzieht. Dann: werden die zwei beantragten zurückgezogen, und der
  ausgeführte bleibt.

**Out-of-Scope:** Mehr als drei Genehmigungsstufen oder mehr als zwei Zustimmungen je Stufe; das Weitergeben einer
Vertretung; Eskalation bei ausbleibender Entscheidung; mehrere Rollen in einer Anfrage mit gemeinsamem Ergebnis; eine
Sammelanfrage für mehrere Identitäten oder für Entzüge; Benachrichtigung und Erinnerung von Personen; die Anbindung
externer Ticket- oder Workflow-Systeme als Genehmigungsort; eine Genehmigung für die Übergänge des Lebenszyklus
(LH-FA-32); eine Benutzeroberfläche.

---

#### LH-FA-40 — Funktionstrennung (SoD)

**Beschreibung:** Regeln je Mandant zur [Funktionstrennung](#glossar-funktionstrennung) benennen unverträgliche Rollen
mit Begründung; das Framework weist Zuweisungen ab, die gegen sie verstoßen, soweit keine genehmigte Ausnahme besteht.

- a) Eine Regel nennt mindestens zwei Rollen eines Mandanten und eine Begründung. Ein Konflikt besteht, wenn eine Person
  (LH-FA-06 k)), also eine Identität zusammen mit den Dienstidentitäten, für die sie als Verantwortliche benannt ist,
  auch während diese Verantwortung nicht wirksam ist, zwei der genannten Rollen mit sich überschneidender Gültigkeit
  trägt oder tragen würde, gleich über welche ihrer Identitäten. Die Regeln gehören zum Regelkatalog (LH-FA-12) und
  werden wie Regelpakete versioniert, geprüft und freigegeben (LH-FA-14). Mit dem Wegfall oder Wechsel der Verantwortung
  sind es verschiedene Personen, auch wenn die frühere Verantwortliche Zugangsdaten der Dienstidentität behält (LH-FA-49
  b)).
- b) Geprüft wird beim Antrag, bei der Genehmigung, bei der Ausführung einer genehmigten Anfrage, bei der direkten
  Zuweisung, bei der Rezertifizierung und beim Benennen einer Verantwortlichen (LH-FA-49 b)), auch beim Anlegen. Ein
  Konflikt ohne gültige Ausnahme wird abgewiesen: Die Anfrage entsteht nicht, die Genehmigung wird abgewiesen und die
  Anfrage bleibt beantragt, die Ausführung unterbleibt und die Anfrage scheitert (LH-FA-39 j)), die direkte Zuweisung
  entsteht nicht, in der Rezertifizierung wird die Bestätigung abgewiesen, und die Benennung unterbleibt. Der Wegfall
  einer Verantwortlichen wird nie abgewiesen. Gleichzeitige Zuweisungen unverträglicher Rollen, auch an verschiedene
  Identitäten einer Person, und eine gleichzeitige Benennung umgehen die Prüfung nicht.
- c) Eine Ausnahme nennt genau eine Identität und eine Regel. Sie gilt für diese Regel und für die Identitäten, die bei
  der Genehmigung zur Person dieser Identität gehören; die Policy muss die Genehmigung an jeder von ihnen erlauben,
  sonst wird sie ohne Zustandsänderung abgewiesen. Eine später zur Person gekommene Identität deckt sie nicht: Ein
  Konflikt, an dem eine solche beteiligt ist, wird abgewiesen, auch an einer Benennung, und braucht eine neue Ausnahme.
  Sie trägt eine Begründung und ein Ende (Pflicht), das höchstens 90 Tage nach ihrer Genehmigung liegt (ein späteres
  Ende wird abgewiesen, nicht gekürzt), und wird vom [Security Officer](#glossar-security-officer) des Mandanten
  genehmigt, dem die Policy das ausdrücklich erlaubt (LH-FA-06 i)), nicht durch einen Principal der Person des
  Begünstigten (LH-FA-06 k)) und nur durch einen Principal, der die Bedingung nach LH-FA-06 j) erfüllt. Wer die Ausnahme
  genehmigt, genehmigt nicht die zugehörige Zugriffsanfrage, also eine, die nur aufgrund der Ausnahme zulässig ist:
  Beide Genehmigungen stammen von verschiedenen Principals, die auch nicht dieselbe Person sind; das gilt in beiden
  Reihenfolgen. Wer die Ausnahme genehmigt hat, oder dieselbe Person, weist die nur durch sie zulässige Rolle auch nicht
  direkt zu, verlängert sie nicht und benennt keine Verantwortliche, wenn die Benennung nur durch sie zulässig ist; ist
  er auslösender Urheber (LH-FA-50 g)), entsteht die Zuweisung nicht durch die Verarbeitung, auch nicht aus einer von
  ihr angelegten Anfrage. Jeder dieser Versuche wird mit einer eindeutigen Fehlerkennung abgewiesen und auditiert. Die
  Ausnahme ist auditiert und läuft mit ihrem Ende automatisch ab; der zeitgesteuerte Ablauf ist idempotent, wird nach
  einem Ausfall nachgeholt und ruht, solange der Mandant gesperrt ist (LH-FA-37). Mit dem Übergang der genannten
  Identität oder der Identität ihrer Person nach `LEFT` oder `DELETED` und sobald die genannte Identität zu einer
  anderen Person gehört, endet die Ausnahme (auditiert, Auslöser „System“) und lebt nicht wieder auf (LH-FA-32). Die
  Begründung einer Ausnahme wird mit dem Löschen der genannten Identität oder der Identität ihrer Person entfernt
  (LH-FA-02).
- d) Eine neue oder geänderte Regel meldet die bestehenden Konflikte, abrufbar und als Audit-Ereignis, und entzieht
  nichts von selbst. Ebenso wird ein Konflikt gemeldet, dessen Ausnahme abgelaufen ist.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Regel nennt die Rollen R1 und R2, und die Identität I trägt R1. Wenn: R2 für I beantragt
  wird, danach der Security Officer, der nicht I ist, eine befristete Ausnahme genehmigt und R2 erneut beantragt und von
  einem anderen Principal als dem Security Officer genehmigt wird. Dann: wird der erste Antrag mit einer eindeutigen
  Fehlerkennung abgewiesen, die die Regel nennt; mit der Ausnahme wird die Anfrage ausgeführt, und Abweisung, Ausnahme
  und Zuweisung sind im Audit.
- **Boundary (neue Regel):** Gegeben: I trägt R1 und R2. Wenn: eine Regel über R1 und R2 veröffentlicht wird. Dann: wird
  der Konflikt von I gemeldet, und beide Zuweisungen bleiben unverändert.
- **Boundary (Höchstdauer der Ausnahme):** Gegeben: Ein Security Officer, der nicht der Begünstigte ist. Wenn: er eine
  Ausnahme mit einem Ende genau 90 Tage und eine mit einem Ende mehr als 90 Tage nach der Genehmigung genehmigen will.
  Dann: wird die erste akzeptiert und die zweite abgewiesen.
- **Boundary (Ablauf der Ausnahme):** Gegeben: Eine unter einer Ausnahme entstandene Zuweisung, und das Ende der
  Ausnahme liegt in einem Ausfall. Wenn: das Framework wieder läuft. Dann: ist die Ausnahme genau einmal abgelaufen und
  der Konflikt gemeldet, die Zuweisungen bleiben bestehen, und eine neue Zuweisung gegen die Regel wird abgewiesen.
- **Boundary (Gültigkeit):** Gegeben: I trägt R1 befristet. Wenn: R2 mit einem Beginn zugewiesen wird, der gleich dem
  Ende der Zuweisung von R1 ist, bzw. einen Zeitpunkt davor liegt. Dann: ist der erste Fall ohne Konflikt zulässig, der
  zweite wird abgewiesen.
- **Boundary (gleichzeitig):** Gegeben: R1 und R2 sind unverträglich und I trägt keine davon. Wenn: beide gleichzeitig
  direkt zugewiesen werden. Dann: gelingt höchstens eine der beiden Zuweisungen.
- **Negative:** Gegeben: Eine Ausnahme, die der Begünstigte selbst, ein anderer Principal seiner Person oder die
  Verantwortliche einer begünstigten Dienstidentität genehmigt (auch als Security Officer), eine durch einen Principal
  ohne die Rolle Security Officer, eine durch den Security Officer ohne Erlaubnis der Policy, eine ohne Ende oder ohne
  Begründung, oder eine Genehmigung einer Anfrage, für die seit dem Antrag ein Konflikt entstanden ist. Wenn: sie
  angefordert wird. Dann: wird sie mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen, und der Versuch
  ist auditiert.
- **Negative (Ausnahme und Anfrage):** Gegeben: Principal A ist Security Officer und verantwortlicher Principal einer
  Rolle, die zwei Genehmigende verlangt, und eine Anfrage auf diese Rolle braucht eine Ausnahme. Wenn: A die Ausnahme
  genehmigt und danach der Anfrage zustimmen will, bzw. A der Anfrage vor dem Entstehen des Konflikts zugestimmt hat und
  danach die Ausnahme genehmigen will. Dann: wird jeweils der zweite Schritt mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen, und der Versuch ist auditiert.
- **Negative (Ausnahme nach Austritt):** Gegeben: Eine gültige Ausnahme und eine Identität, die austritt, innerhalb der
  Frist der Ausnahme zurückkehrt und der eine Zuweisung gegen die Regel zugewiesen wird. Wenn: die Zuweisung verlangt
  wird. Dann: ist die Ausnahme beendet und die Zuweisung wird abgewiesen.
- **Negative (je Person):** Gegeben: R1 und R2 sind unverträglich; die beurlaubte Person P verantwortet die
  Dienstidentität D mit R2, sodass die Verantwortung nicht wirksam ist, die Person Q trägt R1, und die Dienstidentität E
  einer anderen Person trägt R2. Wenn: P R1 zugewiesen wird, Q als Verantwortliche von E benannt wird, R1 und R2
  gleichzeitig an eine Person ohne beide und an ihre Dienstidentität zugewiesen werden und danach die Verantwortliche
  von D wegfällt. Dann: werden die Zuweisung an P und die Benennung mit einer eindeutigen Fehlerkennung abgewiesen,
  gelingt höchstens eine der gleichzeitigen Zuweisungen, und der Wegfall wird nicht abgewiesen.
- **Boundary (Ausnahme für die Person):** Gegeben: Eine Ausnahme, die eine Dienstidentität nennt, deren verantwortliche
  Person R1 trägt. Wenn: R2 der Dienstidentität und, in einem zweiten Aufbau, R2 der Person zugewiesen wird, jeweils von
  einer anderen Person als der genehmigenden. Dann: gelingen beide.
- **Negative (Ausnahme je Identität der Person):** Gegeben: Eine Person mit einer Dienstidentität; die Policy erlaubt
  dem Security Officer das Genehmigen an der Dienstidentität, aber nicht an der Person, und in einem zweiten Aufbau an
  beiden, und danach kommt eine weitere Dienstidentität zur Person. Wenn: eine Ausnahme genehmigt und im zweiten Aufbau
  die unverträgliche Rolle der später hinzugekommenen zugewiesen wird. Dann: wird die erste Genehmigung abgewiesen und
  auditiert, und die Zuweisung an die später hinzugekommene wird abgewiesen.
- **Negative (Genehmigende der Ausnahme):** Gegeben: Ein Security Officer, dem die Policy auch das Zuweisen erlaubt, hat
  für eine andere Person eine Ausnahme genehmigt. Wenn: er oder ein anderer Principal seiner Person die nur durch sie
  zulässige Rolle direkt zuweist, ihre Verlängerung genehmigt, oder ein Prozess, den er ausgelöst hat, sie zuweist bzw.
  beantragt. Dann: wird jeder Versuch mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen und
  auditiert; die direkte Zuweisung durch eine andere berechtigte Person gelingt.

**Out-of-Scope:** Der automatische Entzug bei einem Konflikt; Regeln auf einzelnen Berechtigungen statt auf Rollen;
Konflikte aus Zuordnungen im Ziel, die das System nicht verwaltet (LH-FA-05, Fremdbestand); Risikobewertung und
Konfliktanalyse über die Meldung hinaus.

---

#### LH-FA-41 — Befristete Zuweisungen

**Beschreibung:** Eine Zuweisung hat optional Beginn und Ende ([Befristete Zuweisung](#glossar-befristete-zuweisung));
am Ende entzieht das Framework sie zeitgesteuert, provisioniert den Entzug und auditiert ihn.

- a) Beginn und Ende sind Zeitpunkte; die Zuweisung wirkt ab dem Beginn bis vor das Ende. Ohne Beginn wirkt sie ab ihrer
  Ausführung. Das Ende liegt nach dem Beginn und in der Zukunft. Vor dem Beginn wirkt die Zuweisung nicht und wird nicht
  provisioniert; mit dem Beginn wird sie zeitgesteuert wirksam und provisioniert.
- b) Mit dem Ende entzieht das Framework die Zuweisung und erzeugt die Provisionierungsaufträge; der Sollzustand
  berücksichtigt die übrigen wirksamen Zuweisungen der Identität.
- c) Hat die Rolle eine Höchstdauer (LH-FA-38), braucht jede Zuweisung ein Ende, das höchstens um die Höchstdauer nach
  ihrem Beginn liegt. Eine Anfrage oder Zuweisung, die das nicht erfüllt, wird abgewiesen und nicht gekürzt.
- d) Eine Verlängerung ist eine neue Zugriffsanfrage (LH-FA-39), auch bei einer Rolle ohne Genehmigungskennzeichen; das
  Ende einer bestehenden Zuweisung wird nicht direkt hinausgeschoben. Die ausgeführte Verlängerung vor dem bisherigen
  Ende ersetzt dieses Ende ohne Unterbrechung; für ihr neues Ende gilt abweichend von c), dass es höchstens um die
  Höchstdauer nach der Ausführung liegt.
- e) Die zeitgesteuerten Übergänge sind idempotent und auditiert (Auslöser „System“), werden nach einem Ausfall
  nachgeholt und ruhen, solange der Mandant gesperrt ist (LH-FA-37). Sie gelten auch für Zuweisungen deaktivierter
  Identitäten. Der Entzug nach `LEFT` (LH-FA-32) entfernt auch noch nicht begonnene Zuweisungen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Zuweisung mit Ende, die in einem Ziel provisioniert ist. Wenn: das Ende erreicht wird.
  Dann: ist die Zuweisung entzogen, der Entzug im Ziel umgesetzt und durch Lesen verifiziert, und das Audit-Ereignis
  nennt als Auslöser „System“.
- **Boundary (Höchstdauer):** Gegeben: Eine Rolle mit einer Höchstdauer von 30 Tagen. Wenn: eine Zuweisung mit genau 30
  Tagen und eine mit mehr als 30 Tagen verlangt werden. Dann: wird die erste akzeptiert und die zweite abgewiesen.
- **Boundary (Beginn):** Gegeben: Eine Zuweisung mit einem Beginn in der Zukunft. Wenn: der Zeitpunkt unmittelbar vor
  und der Beginn erreicht werden. Dann: gibt es vorher keinen Provisionierungsauftrag und danach genau eine Wirkung.
- **Boundary (Ausfall):** Gegeben: Das Ende einer Zuweisung liegt während eines Ausfalls. Wenn: das Framework wieder
  läuft und der zeitgesteuerte Übergang wiederholt läuft. Dann: ist die Zuweisung genau einmal entzogen, mit einem
  Audit-Ereignis.
- **Boundary (zweite Rolle):** Gegeben: Zwei Rollen verlangen dieselbe Gruppenmitgliedschaft in einem Ziel, und eine der
  Zuweisungen ist befristet. Wenn: sie endet. Dann: ist die Zuweisung entzogen, und die Mitgliedschaft im Ziel bleibt
  bestehen.
- **Negative:** Gegeben: Ein Ende, das nicht nach dem Beginn oder in der Vergangenheit liegt (auch bei der Genehmigung
  einer Anfrage, deren beantragtes Ende inzwischen vergangen ist), eine Zuweisung ohne Ende zu einer Rolle mit
  Höchstdauer oder das direkte Hinausschieben eines Endes. Wenn: es verlangt wird. Dann: wird es mit einer eindeutigen
  Fehlerkennung ohne Zustandsänderung abgewiesen.

**Out-of-Scope:** Automatische Verlängerung; Erinnerungen vor dem Ablauf; wiederkehrende Zeitfenster oder Tageszeiten;
die Aktivierung privilegierter Rechte bei Bedarf (Just-in-Time); die Beendigung bereits ausgestellter Tokens und
Sitzungen (LH-FA-25).

---

#### LH-FA-42 — Rezertifizierung

**Beschreibung:** Eine Kampagne zur [Rezertifizierung](#glossar-rezertifizierung) legt je Mandant Umfang, Prüfende und
Frist fest; jede Zuweisung und jeder Zugriff aus einem Zugriffsangebot (LH-FA-52 h)) im Umfang wird bestätigt oder
entzogen.

- a) Der Umfang nennt Rollen, [Zugriffsangebote](#glossar-zugriffsangebot) (LH-FA-52) oder Identitäten; Gegenstand sind
  die Zuweisungen dieses Umfangs, die beim Start der Kampagne bestehen. Prüfende sind benannte Principals, die Frist ist
  ein Zeitpunkt in der Zukunft. Anlegen und Starten sind berechtigt (Deny-by-default, LH-FA-06); mit automatischem
  Entzug startet eine Kampagne erst nach h). Jedem benannten Prüfenden erlaubt die Policy das Entscheiden schon beim
  Anlegen ausdrücklich, sonst wird das Anlegen mit einer eindeutigen Fehlerkennung abgewiesen. Dafür zählen die
  Festlegungen der Policy für diesen Principal und für die ihm zugeordnete Identität (LH-FA-24) mit ihren Rollen und
  Beziehungen, nicht Angaben aus dem Aufruf des Anlegenden; eine Erlaubnis, die von Angaben eines Aufrufs des Prüfenden
  abhängt, zählt beim Anlegen nicht. Die vorgesehene Benennung als Prüfender dieser Kampagne zählt dabei mit: Leitet das
  Modell das Entscheiden aus ihr ab, ist es erlaubt; vor dem Anlegen folgt aus ihr kein Recht. Ein Principal mit
  Dienstidentität oder ohne zugeordnete Identität wird nicht als Prüfender benannt; jede Entscheidung, auch die des
  Security Officers, verlangt die Bedingung nach LH-FA-06 j).
- b) Ein Prüfender, dem die Policy das Entscheiden ausdrücklich erlaubt, bestätigt oder entzieht eine Zuweisung; die
  Benennung allein genügt nicht (LH-FA-06 i)). Die erste Entscheidung gilt. Seine [Vertretung](#glossar-vertretung)
  entscheidet nach LH-FA-39 l). Er bewertet keine Zuweisung einer Identität der eigenen Person (LH-FA-06 k)), also weder
  die eigene noch die einer Dienstidentität, für die er verantwortlich ist (LH-FA-49 c)). Der Entzug wirkt sofort, ohne
  Zugriffsanfrage, und wird provisioniert. Die Bestätigung ändert die Gültigkeit der Zuweisung nicht und unterliegt der
  Funktionstrennung (LH-FA-40).
- c) Am Fristende werden nicht entschiedene Zuweisungen als überfällig ausgewiesen und an den Security Officer des
  Mandanten eskaliert: Ihre Entscheidung liegt dann allein bei ihm, soweit die Policy es ihm ausdrücklich erlaubt
  (LH-FA-06 i)), mit Ausnahme seiner eigenen Zuweisungen und derer von Dienstidentitäten, für die er verantwortlich ist.
  Gibt es keinen anderen Security Officer, ist nicht zugesagt, dass über diese jemand entscheidet. Die Eskalation ist
  ein Ereignis und im Bericht abrufbar; eine Zustellung an Personen gehört nicht dazu. Ein automatischer Entzug am
  Fristende erfolgt nur, wenn die Kampagne ihn ausdrücklich festlegt (Default: nein), und nie in den Fällen nach i).
- d) Eine Zuweisung, die während der Kampagne anderweitig endet, wird als entfallen ausgewiesen und gilt nicht als
  überfällig.
- e) Jede Entscheidung, die Eskalation und der Abschluss sind auditiert. Das Ergebnis ist als Bericht abrufbar: je
  Zuweisung bestätigt, entzogen, überfällig oder entfallen, mit Principal oder „System“ und Zeitpunkt, bei
  Dienstidentitäten mit Art und verantwortlicher Identität (LH-FA-49 f)). Der zeitgesteuerte Fristablauf ist idempotent,
  wird nach einem Ausfall nachgeholt und ruht, solange der Mandant gesperrt ist (LH-FA-37).
- f) Prüfende sehen bei pseudonymisierten Attributen nur das Pseudonym, auch im Bericht der Kampagne; den Klartext
  liefert nur die Rückführung nach LH-FA-33.
- g) Die Zuweisungen und den Bericht einer Kampagne lesen Prüfende und der Security Officer nur, wenn die Policy es
  ihnen ausdrücklich erlaubt (LH-FA-06 i)); jeder andere Principal braucht ebenso eine Erlaubnis der Policy.
- h) Zustimmung einer zweiten Person: Legt eine Kampagne den automatischen Entzug fest (c)), wird ihr Start zunächst
  vorgelegt, und sie startet erst mit der Zustimmung einer zweiten Person
  ([Vier-Augen-Regel](#glossar-vier-augen-regel)). Diese ist weder derselbe Principal noch dieselbe Person (LH-FA-06 k))
  wie die, die die Kampagne angelegt, und die, die den Start vorgelegt hat. Eine angelegte Kampagne wird nicht geändert;
  eine Operation dafür gibt es nicht. Zustimmen und Ablehnen sind entscheidende Handlungen (LH-FA-06 j)) und brauchen
  eine eigene Berechtigung (Deny-by-default, LH-FA-06). Zugestimmt wird der Kampagne, wie sie angelegt ist: Umfang,
  Prüfende, Frist und die Festlegung zum automatischen Entzug gelten unverändert. Mit der Zustimmung startet sie.
  Gegenstand sind dann die Zuweisungen und Zugriffe, die zu diesem Zeitpunkt bestehen (a)), auch solche, die erst nach
  der Vorlage entstanden sind; was nach der Zustimmung entsteht, gehört nicht dazu. Vorher zeigt das System dem zur
  Zustimmung berechtigten Principal in einer Vorschau, welche Zuweisungen und Zugriffe die Kampagne bei einer Zustimmung
  zu diesem Zeitpunkt erfassen würde, und eine Prüfsumme dieses Umfangs. Gezeigt wird nur, was er lesen darf; dass etwas
  fehlt, weist die Vorschau aus, und auch das nicht Gezeigte geht in die Prüfsumme ein. Die Zustimmung nennt die
  Prüfsumme. Nennt sie keine oder hat sich der Umfang seit der Vorschau geändert, wird sie mit einer eindeutigen
  Fehlerkennung abgewiesen, und es braucht eine neue Vorschau. Darf der Zustimmende eine Zuweisung oder einen Zugriff
  des Umfangs nicht lesen, wird die Zustimmung abgewiesen. Die Prüfsumme erfasst, welche Zuweisungen und Zugriffe zum
  Umfang gehören, nicht ihre Gültigkeit und keine Attributwerte. Die Zustimmung wird auch abgewiesen, wenn für
  mindestens eine Zuweisung oder einen Zugriff des Umfangs kein benannter Prüfender entscheiden darf: weil er nicht
  aktiv ist (LH-FA-06 j)), seine Benennung ruht (LH-FA-32), die Policy ihm das Entscheiden nicht ausdrücklich erlaubt
  oder es seine eigene Zuweisung bzw. die einer von ihm verantworteten Dienstidentität ist (b)). Vertretungen zählen
  dabei nicht. Die Vorschau weist aus, ob das bei mindestens einer Zuweisung oder einem Zugriff der Fall ist, ohne
  diese, einen Prüfenden oder den Grund zu nennen, und nur gegenüber dem, der alles im Umfang lesen darf. Geprüft wird
  bei der Zustimmung; fällt ein Prüfender erst danach aus, wirkt der automatische Entzug wie festgelegt. Die Zustimmung
  wird außerdem abgewiesen, wenn die Frist nicht mehr in der Zukunft liegt, wenn die zustimmende Person als Prüfende
  benannt ist (LH-FA-06 k)), wenn der anlegenden oder der vorlegenden Person bei ihrer Handlung oder bei der Zustimmung
  keine Identität zugeordnet ist, wenn eine von beiden unter Sicherheitssperre steht oder ausgetreten ist (LH-FA-06 m))
  oder wenn der Start zu Gunsten der anlegenden, der vorlegenden oder der zustimmenden Person wirkt (LH-FA-50 h)). Eine
  abgewiesene Zustimmung lässt die Vorlage offen. Wer den Start vorgelegt hat, kann die Vorlage mit demselben Principal
  zurückziehen, ein anderer Principal derselben Person nicht; ein zur Zustimmung berechtigter Principal kann sie
  ablehnen. Beides lässt die Kampagne nicht gestartet, und ihr Start kann erneut vorgelegt werden. Läuft die Frist ab,
  ohne dass zugestimmt wurde, verfällt die Vorlage: Die Kampagne ist nicht gestartet, prüft nichts und lässt sich nicht
  mehr starten. In einem gesperrten Mandanten verfällt sie nach dem Aufheben. Eine Eskalation gibt es dafür nicht.
  Vorlegen, Zustimmen, Ablehnen, Zurückziehen und Verfallen sind auditiert. Nach einem Restore (LH-QA-08), den der
  Betreiber bei der Initialisierung angibt, verfällt eine offene Vorlage. Eine Kampagne ohne automatischen Entzug
  startet ohne Zustimmung. Anlegen und Vorlegen gelingen auch ohne zugeordnete Identität. Voraussetzung für eine
  Kampagne mit automatischem Entzug sind zwei Personen mit Identität, von denen die zustimmende nicht zu den Prüfenden
  gehört und alles lesen darf, was im Umfang liegt, und für jede Zuweisung und jeden Zugriff ein Prüfender, der
  entscheiden darf. Eine Mindestdauer zwischen Zustimmung und Frist und eine Obergrenze für den Umfang gibt es nicht.
  Ein Sperren des Mandanten wartet auf eine laufende Zustimmung. Nicht zugesagt sind ein Start bei wiederholt geändertem
  Umfang und das Gelingen der Zustimmung bei beliebig großem Umfang. Ein Funktionstrennungskonflikt hindert die
  Zustimmung nicht.
- i) Kein automatischer Entzug nach Mandantensperre oder Restore: Läuft die Frist einer Kampagne mit automatischem
  Entzug ab, während ihr Mandant gesperrt oder zur Löschung vorgemerkt ist (LH-FA-37), oder bestand die Kampagne im
  Stand eines Restore (LH-QA-08), den der Betreiber bei der Initialisierung angibt, entzieht sie dauerhaft nicht
  automatisch, auch nicht nach dem Aufheben der Sperre. Am Fristende werden ihre nicht entschiedenen Zuweisungen und
  Zugriffe wie ohne Festlegung als überfällig ausgewiesen und eskaliert (c)). Dass der automatische Entzug entfällt, ist
  auditiert, und Kampagne, Bericht und Vorschau weisen es aus. Beim Restore gilt das für jede nicht abgeschlossene
  Kampagne mit automatischem Entzug im wiederhergestellten Stand, auch für eine noch nicht gestartete. Nach einem
  Restore ohne diese Angabe, nach einem anderen Ausfall, in dem die Prüfenden nicht entscheiden konnten, und nach einer
  Sperre, die vor der Frist endet oder erst nach ihr beginnt, wirkt der automatische Entzug ohne weitere Prüfung.
  Voraussetzung für die Einordnung einer Sperre ist, dass der Betreiber für übereinstimmende Uhren der Instanzen sorgt.
  Eine Sperre des Mandanten (LH-FA-37), durch die der automatische Entzug entfällt, verlangt weder eine zweite Person
  noch eine Prüfung auf eigene Vorteile.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Kampagne über eine Rolle mit zwei Zuweisungen und einem Prüfenden, der keine davon
  trägt und dem die Policy das Entscheiden und Lesen erlaubt. Wenn: er die eine bestätigt und die andere entzieht.
  Dann: bleibt die erste bestehen, die zweite ist entzogen und provisioniert, und der Bericht und das Audit weisen beide
  Entscheidungen mit dem Prüfenden aus.
- **Boundary (Frist, Default):** Gegeben: Eine Kampagne ohne Festlegung zum automatischen Entzug, mit einer nicht
  entschiedenen Zuweisung, deren Frist während eines Ausfalls abläuft. Wenn: das Framework wieder läuft. Dann: besteht
  die Zuweisung weiter, sie ist genau einmal als überfällig ausgewiesen und an den Security Officer eskaliert, und
  dieser kann sie, mit der Erlaubnis der Policy, bestätigen oder entziehen.
- **Boundary (automatischer Entzug):** Gegeben: Eine Kampagne, die den automatischen Entzug ausdrücklich festlegt und
  deren Start eine zweite Person zugestimmt hat. Wenn: die Frist mit einer nicht entschiedenen Zuweisung abläuft. Dann:
  ist sie entzogen und provisioniert, mit dem Auslöser „System“ im Audit.
- **Happy Path (Zustimmung):** Gegeben: Eine Kampagne mit automatischem Entzug, die A angelegt hat, und B als andere
  Person, beide nicht als Prüfende benannt, B mit dem Leserecht auf alles im Umfang. Wenn: A den Start vorlegt, B die
  Vorschau abruft und mit ihrer Prüfsumme zustimmt. Dann: nennt die Vorschau die Zuweisungen und Zugriffe des Umfangs;
  es gibt vor der Zustimmung keine zu bewertende Zuweisung, keine Entscheidung und keinen Entzug; mit ihr läuft die
  Kampagne über genau das Gezeigte, und Vorlegen wie Zustimmen stehen im Audit mit dem jeweiligen Principal.
- **Negative (geänderter Umfang):** Gegeben: Eine vorgelegte Kampagne und die Vorschau von B. Wenn: danach eine
  Zuweisung im Umfang entsteht bzw. endet und B mit der alten Prüfsumme zustimmt, oder B ohne Prüfsumme zustimmt. Dann:
  wird jede Zustimmung mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen und auditiert; nach einer
  neuen Vorschau gelingt sie mit deren Prüfsumme.
- **Negative (nicht Lesbares im Umfang):** Gegeben: Eine vorgelegte Kampagne, deren Umfang eine Zuweisung einer
  Identität enthält, die B nicht lesen darf. Wenn: B die Vorschau abruft und mit ihrer Prüfsumme zustimmt. Dann: zeigt
  die Vorschau diese Zuweisung nicht und weist aus, dass etwas fehlt; eine Änderung an ihr im Umfang ändert die
  Prüfsumme; die Zustimmung wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert.
- **Negative (niemand darf entscheiden):** Gegeben: Vorgelegte Kampagnen mit automatischem Entzug, bei denen für eine
  Zuweisung des Umfangs kein benannter Prüfender entscheiden darf: weil der einzige Prüfende nach dem Anlegen
  ausgetreten ist oder die Erlaubnis verloren hat bzw. weil es seine eigene Zuweisung oder die einer von ihm
  verantworteten Dienstidentität ist, auch wenn er eine wirksame Vertretung hat. Wenn: B mit dem Leserecht auf alles im
  Umfang die Vorschau abruft und mit ihrer Prüfsumme zustimmt. Dann: weist die Vorschau aus, dass für den Umfang ein
  Prüfender fehlt, und jede Zustimmung wird mit einer eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen und
  auditiert; eine Kampagne, bei der ein zweiter Prüfender die Zuweisung entscheiden darf, startet.
- **Negative (zweite Person):** Gegeben: Eine von A angelegte und von B vorgelegte Kampagne mit automatischem Entzug.
  Wenn: A, B, ein zweiter Principal einer der beiden, ein benannter Prüfender, ein Principal ohne zugeordnete Identität
  und einer ohne die Berechtigung zustimmen. Dann: wird jede Zustimmung mit einer eindeutigen Fehlerkennung ohne
  Zustandsänderung abgewiesen und auditiert, und die Kampagne ist nicht gestartet.
- **Negative (eigene Vorteile und gesperrte Vorlegende):** Gegeben: Eine vorgelegte Kampagne, deren Umfang eine
  Zuweisung der zustimmenden Person enthält, mit deren Entzug ein Verbot gegen sie entfiele, und eine, deren vorlegende
  Person danach unter `SECURITY_HOLD` steht. Wenn: eine sonst berechtigte Person zustimmt. Dann: wird jede Zustimmung
  abgewiesen und auditiert, und keine der Kampagnen ist gestartet.
- **Boundary (Vorlage endet ohne Start):** Gegeben: Je eine vorgelegte Kampagne, deren Frist abläuft, die abgelehnt
  wird, die der vorlegende Principal zurückzieht und die ein Restore mit Restore-Angabe trifft. Wenn: der Fristlauf
  läuft und danach zugestimmt wird. Dann: wird die Zustimmung abgewiesen, und keine Zuweisung ist entzogen; die an der
  Frist verfallene ist nicht gestartet, und das ist auditiert; solange die Frist in der Zukunft liegt, lässt sich der
  Start der abgelehnten, der zurückgezogenen und der durch den Restore verfallenen erneut vorlegen.
- **Boundary (ohne automatischen Entzug):** Gegeben: Eine Kampagne ohne automatischen Entzug. Wenn: ein berechtigter
  Principal sie startet. Dann: läuft sie ohne Zustimmung einer zweiten Person.
- **Boundary (Frist in der Mandantensperre):** Gegeben: Zwei laufende Kampagnen mit automatischem Entzug und nicht
  entschiedenen Zuweisungen, die Frist der einen vor, die der anderen während einer Sperre des Mandanten, die beide
  noch nicht verarbeitet sind. Wenn: die Sperre aufgehoben wird. Dann: entzieht die erste; die zweite entzieht nichts,
  weist die Zuweisungen als überfällig aus und eskaliert sie, und das ist auditiert; auch nach einem weiteren Lauf
  entzieht sie nicht.
- **Boundary (Restore und automatischer Entzug):** Gegeben: Eine Sicherung mit einer laufenden und einer noch nicht
  gestarteten Kampagne mit automatischem Entzug. Wenn: die Datenhaltung mit Restore-Angabe zurückgesetzt wird, die
  zweite vorgelegt und mit Zustimmung gestartet wird und beide Fristen ablaufen. Dann: entzieht keine automatisch, beide
  weisen die nicht entschiedenen Zuweisungen als überfällig aus und eskalieren sie, und Audit und Bericht weisen den
  entfallenen automatischen Entzug aus.
- **Boundary (Umfang):** Gegeben: Eine gestartete Kampagne. Wenn: danach eine weitere Zuweisung im Umfang entsteht und
  eine enthaltene Zuweisung durch Fristende (LH-FA-41) endet. Dann: gehört die neue nicht zur Kampagne, und die beendete
  ist als entfallen ausgewiesen.
- **Boundary (Pseudonym):** Gegeben: Eine Kampagne mit der Zuweisung einer Identität, die ein pseudonymisiertes Attribut
  trägt. Wenn: der Prüfende die zu entscheidenden Zuweisungen und den Bericht abruft, ohne eine Rückführung auszuführen.
  Dann: enthalten beide das Pseudonym und nicht den Klartext; die Prüferrolle allein berechtigt nicht zur Rückführung.
- **Negative:** Gegeben: Ein Prüfender, der über die eigene Zuweisung entscheidet, ein Principal, der nicht Prüfender
  ist, eine zweite Entscheidung über eine entschiedene Zuweisung oder die Bestätigung einer Zuweisung mit einem
  Funktionstrennungskonflikt ohne gültige Ausnahme. Wenn: die Entscheidung eintrifft. Dann: wird sie mit einer
  eindeutigen Fehlerkennung ohne Zustandsänderung abgewiesen, und der Versuch ist auditiert.
- **Negative (Prüfender beim Anlegen):** Gegeben: Ein zum Anlegen berechtigter Principal und zwei benannte Prüfende, von
  denen die Policy nur einem das Entscheiden erlaubt. Wenn: er die Kampagne anlegt. Dann: wird sie mit einer eindeutigen
  Fehlerkennung abgewiesen, und es entsteht weder eine Kampagne noch eine Entscheidung oder ein Entzug.
- **Negative (ohne Erlaubnis der Policy):** Gegeben: Eine Kampagne mit einer offenen und einer überfälligen Zuweisung,
  ein benannter Prüfender, dem die Policy die Erlaubnis nach dem Anlegen entzogen hat, und der Security Officer, für den
  sie keine Festlegung trifft. Wenn: der Prüfende über die offene und der Security Officer über die überfällige
  Zuweisung entscheidet und beide den Bericht abrufen. Dann: wird jede Anfrage mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen, die Entscheidungsversuche sind auditiert, und
  der Bericht wird nicht offengelegt.

- **Negative (eigene Dienstidentität):** Gegeben: Eine Kampagne mit der Zuweisung einer Dienstidentität, deren
  Verantwortliche benannte Prüfende ist, und nach Fristende dieselbe Zuweisung bei einem Security Officer, der für sie
  verantwortlich ist. Wenn: jede von ihnen bestätigt oder entzieht. Dann: wird jede Entscheidung mit einer eindeutigen
  Fehlerkennung ohne Zustandsänderung abgewiesen und auditiert.
- **Negative (abwesende Prüfende):** Gegeben: Zwei benannte Prüfende, die nicht aufrufen, dem einen erlaubt das Modell
  das Entscheiden über seine zugeordnete Identität, dem anderen allein über eine Berechtigung eines Sicherheitskontexts,
  und ein dritter ohne zugeordnete Identität. Wenn: je eine Kampagne mit ihnen angelegt wird. Dann: wird nur die mit dem
  ersten angelegt; die beiden anderen werden mit einer eindeutigen Fehlerkennung abgewiesen. Ein zweiter Principal der
  Person des ersten bewertet deren Zuweisungen nicht.
- **Negative (vorgesehene Benennung):** Gegeben: Ein Modell, das das Entscheiden allein aus der Benennung als Prüfender
  ableitet, mit einem Verbot gegen den zweiten von zwei vorgesehenen Prüfenden. Wenn: je eine Kampagne mit ihnen
  angelegt wird und ein nicht benannter Principal in der angelegten entscheidet. Dann: wird nur die mit dem ersten
  angelegt, die andere abgewiesen, und die Entscheidung des nicht Benannten wird abgewiesen und auditiert.

**Out-of-Scope:** Wiederkehrende oder automatisch geplante Kampagnen; Erinnerung und Benachrichtigung von Personen; das
Weitergeben einer Vertretung; die Rezertifizierung von Rollendefinitionen, Berechtigungen oder Konten und Zuordnungen im
Ziel, die das System nicht verwaltet; eine Benutzeroberfläche.

---

#### LH-FA-43 — Berechtigungsberichte

**Beschreibung:** Je Mandant ist abrufbar, wer welche Rolle hat, seit wann, bis wann und warum
([Berechtigungsbericht](#glossar-berechtigungsbericht)).

- a) Je Zuweisung nennt der Bericht Identität, Rolle, Beginn, Ende (soweit festgelegt) und die Herkunft: Zugriffsanfrage
  mit Genehmigung oder direkte Zuweisung (mit dem Principal bzw. bei einer Zuweisung aus dem Regelkatalog der
  Regelversion, LH-QA-11), eine Ausnahme der Funktionstrennung und die letzte Rezertifizierung, soweit vorhanden, dazu
  die Art der Identität und bei einer Dienstidentität die verantwortliche Identität (LH-FA-49).
- b) Der Bericht ist nach Identität und nach Rolle abrufbar und maschinenlesbar exportierbar; Abruf und Export nennen
  Person und Principals nach e). Er gibt den Stand zum Zeitpunkt des Abrufs wieder; noch nicht begonnene Zuweisungen,
  auch die einer Identität im Zustand `PLANNED` (LH-FA-48), sind als solche ausgewiesen.
- c) Abruf und Export sind nur berechtigt möglich (Deny-by-default, LH-FA-06) und enthalten nur Daten des Mandanten des
  Aufrufs (LH-FA-36). Pseudonymisierte Attribute erscheinen nach den Regeln der Pseudonymisierung (LH-FA-33): als
  Pseudonym, den Klartext liefert nur die Rückführung.
- d) Die Berichte nennen ebenso die Zugriffe aus Zugriffsangeboten (LH-FA-52) mit Angebot, Zielobjekt, Beginn, Ende und
  Herkunft.
- e) Person und Principals: Abruf und Export nach b) nennen je Identität ihre Person nach dem Glossareintrag
  [Dieselbe Person](#glossar-dieselbe-person) und die ihr zugeordneten Principals mit Aussteller und Kennung
  (LH-FA-24 a)); ein Bericht nach Identität enthält die Identitäten ihrer Person, zusammengefasst unter der Person, und
  ein Bericht nach Rolle nennt je Zuweisung die Person.

  Die Person einer Identität der Art `PERSON` ist sie selbst; die einer Dienstidentität ist die als Verantwortliche
  benannte Identität (LH-FA-49 b)), auch während diese Verantwortung nicht wirksam ist (LH-FA-06 k)). Fällt die
  Verantwortliche nach LH-FA-49 b) weg, steht die Dienstidentität ohne Person und ist als ohne Verantwortliche
  ausgewiesen. Eine weitere Identität der Person erscheint mit ihren Zuweisungen, Zugriffen aus Zugriffsangeboten und
  Principals, auch ohne Zuweisung, nur, wenn der Aufrufende den Bericht auch zu ihr abrufen darf; sonst erscheint sie
  nicht, und der Bericht weist nicht aus, dass etwas fehlt. Die Person benennt er mit der Kennung ihrer Identität der
  Art `PERSON`, wie a) die verantwortliche Identität nennt. Vollständig ist die Zusammenfassung damit nur für einen
  Principal, der den Bericht zu jeder Identität der Person abrufen darf.

  Aussteller und Kennung eines Principals stehen nur im Bericht eines Principals, der auch die Zuordnungen lesen darf
  (LH-FA-24 j)); sonst nennt der Bericht die Person ohne Principals und weist das aus. Der Bericht fügt einer Identität
  kein Attribut außer ihrer Kennung hinzu; pseudonymisierte Attribute erscheinen nach c) als Pseudonym (LH-FA-33). Eine
  Zuordnung zu einer gelöschten Identität (LH-FA-24 d)) erscheint nicht, weil sie keine Identität und keine Person
  hat; die Abfrage nach LH-FA-24 j) weist sie aus, damit sie gelöst werden kann. Ist die Kennung eines Principals
  selbst ein Personendatum, etwa eine E-Mail-Adresse, steht sie im Bericht; die Einordnung nach LH-RB-12 schließt das
  ein.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Identität mit einer Zuweisung aus einer genehmigten Anfrage und einer direkten
  Zuweisung, und ein berechtigter Principal. Wenn: er den Bericht nach der Identität und nach einer der Rollen abruft
  und exportiert. Dann: enthalten beide Sichten und der Export die Zuweisungen mit Beginn, Ende und Herkunft nach a)
  übereinstimmend.
- **Boundary (leer):** Gegeben: Eine Identität bzw. eine Rolle ohne Zuweisung. Wenn: der Bericht abgerufen wird. Dann:
  ist er leer und kein Fehler.
- **Boundary (Pseudonym):** Gegeben: Eine Identität mit einem pseudonymisierten Attribut. Wenn: der Bericht abgerufen
  und exportiert wird. Dann: enthalten Bericht und Export das Pseudonym und nicht den Klartext.
- **Negative:** Gegeben: Ein Principal ohne die Berechtigung zum Abruf oder ein in A berechtigter Principal, der eine
  Identität oder Rolle des Mandanten B abfragt. Wenn: er den Bericht verlangt. Dann: wird der erste mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen, der zweite verhält sich wie bei einer nicht vorhandenen
  Identität oder Rolle; es werden keine Daten offengelegt.
- **Happy Path (Person):** Gegeben: Im Mandanten A eine Person mit zwei Identitäten, der Identität I1 der Art `PERSON`
  mit den Principals P1 und P2 und der von I1 verantworteten Dienstidentität I2 mit dem Principal P3, je mit einer
  Zuweisung, und ein Principal, der Bericht und Zuordnungen lesen darf. Wenn: er den Bericht nach I2 und nach I1 abruft
  und exportiert. Dann: enthalten beide Exporte und die beiden Abrufe übereinstimmend I1 und I2 geschlossen unter einer
  Person mit der Kennung von I1, je mit ihrer Zuweisung, P1 und P2 bei I1 und P3 bei I2 mit Aussteller und Kennung.
- **Boundary (Rolle):** Gegeben: Der Fall des Happy Path (Person), I1 und I2 tragen dieselbe Rolle. Wenn: nach dieser
  Rolle exportiert wird. Dann: nennt der Export bei beiden Zuweisungen dieselbe Person.
- **Boundary (Verantwortung):** Gegeben: Der Fall des Happy Path (Person). Wenn: I1 unter `SECURITY_HOLD` steht,
  danach die Verantwortung für I2 auf I3 wechselt und danach I3 gelöscht wird. Dann: steht I2 zuerst unter der Person
  von I1, dann unter der von I3 und nicht mehr unter der von I1, und zuletzt ohne Person, so ausgewiesen.
- **Boundary (Austritt der Verantwortlichen):** Gegeben: Der Fall des Happy Path (Person). Wenn: I1 austritt und danach
  nach I1 und nach I2 exportiert wird. Dann: steht I2 ohne Person, als ohne Verantwortliche ausgewiesen, und der Export
  nach I1 enthält I2 nicht.
- **Boundary (Leserecht je Identität):** Gegeben: Der Fall des Happy Path (Person) und ein Principal, der den Bericht
  zu I2 und die Zuordnungen, aber nicht den Bericht zu I1 abrufen darf. Wenn: er nach I2 exportiert und nach I1
  exportiert. Dann: enthält der erste Export I2 unter der Person mit der Kennung von I1, ohne Zuweisungen, Zugriffe und
  Principals von I1 und ohne Hinweis, dass etwas fehlt; der zweite wird mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen.
- **Boundary (ohne Leserecht auf Zuordnungen):** Gegeben: Ein Principal, der den Bericht, aber nicht die Zuordnungen
  lesen darf. Wenn: er nach I1 exportiert. Dann: enthält der Export I1 und I2 unter einer Person, keinen Aussteller und
  keine Kennung eines Principals, und er weist das aus.
- **Boundary (Pseudonym bei Person):** Gegeben: Der Fall des Happy Path (Person), I1 mit einem pseudonymisierten
  Attribut. Wenn: nach I2 exportiert wird. Dann: nennt der Export I1 als Person und als weitere Identität der Person
  mit ihrer Kennung und mit keinem anderen ihrer Attribute; das pseudonymisierte Attribut steht weder als Pseudonym
  noch als Klartext darin. Für den Export nach I1 gilt „Boundary (Pseudonym)“.
- **Negative (Mandant):** Gegeben: P1 ist auch im Mandanten B einer Identität zugeordnet, und ein in A berechtigter
  Principal. Wenn: er nach I1 exportiert und nach einer Identität von B exportiert. Dann: nennt der erste Export bei P1
  allein I1 und keine Identität von B, und der zweite verhält sich wie bei einer nicht vorhandenen Identität; es werden
  keine Daten von B offengelegt (LH-FA-36).
- **Negative (Deny-by-default):** Gegeben: Ein Principal ohne die Berechtigung zum Abruf. Wenn: er nach I1 exportiert.
  Dann: wird er mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen; es werden keine Daten
  offengelegt.
- **Negative (gelöschte Identität):** Gegeben: Eine gelöschte Identität mit fortbestehender Zuordnung (LH-FA-24 d)) und
  synthetischen Kennungen. Wenn: der ganze Mandant exportiert und der Export mit einem Payload-Scanner geprüft wird.
  Dann: findet der Scanner weder Aussteller noch Kennung dieser Zuordnung.

**Out-of-Scope:** Berichte zu einem zurückliegenden Stichtag; Auswertungen und Kennzahlen über die Zuweisungen hinaus
(Person und Principals nach e) zählen nicht dazu); der Abgleich mit dem Zielbestand und die Ausweisung von Fremdbestand
(Bestandsaufnahme: LH-FA-46); Rechte, die das Berechtigungsmodell aus Beziehungen oder Bedingungen ergibt (Abfragen
dazu: LH-FA-51); zeitgesteuerter Versand; Personen über Mandantengrenzen; die Verbindung mehrerer Identitäten der Art
`PERSON` desselben Menschen, die das Modell als verschiedene Personen führt; ein Abgleich, ob die Kennung eines
Principals ein Personendatum ist; Principals ohne Zuordnung; eine Benutzeroberfläche.

---

#### LH-FA-44 — Active Directory als Provisionierungsziel

**Beschreibung:** Ein [Active-Directory](#glossar-active-directory)-Verzeichnis ist ein Provisionierungsziel (LH-FA-05
f)): Ein Connector setzt kataloggesteuerte Änderungen an Benutzern und Gruppenmitgliedschaften als Client um und
verifiziert den Zielzustand (Randbedingung: LH-RB-16).

- a) Gegenstand sind Benutzer (Anlegen, Ändern, Deaktivieren, Reaktivieren und Löschen) und die Mitgliedschaft
  verwalteter Benutzer in vorhandenen Gruppen (Zuordnen und Entziehen).
- b) Gelöscht wird nur auf ausdrückliche Anforderung des Sollzustands und nur, wenn die Abbildung das Löschen zulässt;
  das Leaver-Verhalten ist das Deaktivieren. Wann der Sollzustand Deaktivieren, Aktivieren oder Löschen verlangt, legt
  der Lebenszyklus der Identität fest (LH-FA-32).
- c) Geltungsbereich ist ein Teilbaum einer Domäne (die Suchbasis der Abbildung). Das System ist ausschließlich Client.
- d) Das Framework legt Konten deaktiviert an und setzt kein Passwort; Passwort und erstes Aktivieren sind Sache des
  Betriebs der Active Directory. Solange das System ein neu angelegtes Konto nicht selbst deaktiviert hat, verlangt sein
  Sollzustand weder aktiv noch deaktiviert: Das erste Aktivieren im Verzeichnis ist keine Abweichung (Drift), und kein
  Auftrag nimmt es zurück. Das spätere Deaktivieren und Reaktivieren nach dem Lebenszyklus (LH-FA-32) führt das
  Framework aus. Ein Konto, für das das Verzeichnis keinen Zeitpunkt des letzten Setzens eines Passworts führt,
  aktiviert das System nicht, auch wenn das Verzeichnis es zuließe; nicht zugesagt ist, dass ein Konto mit einem solchen
  Zeitpunkt ein Passwort hat. Ein solcher Auftrag und eine vom Verzeichnis abgelehnte Reaktivierung enden im dauerhaften
  Fehlerstatus (LH-FA-05 d)). Active Directory ist ein eigenes Ziel mit eigenem Connector, getrennt vom Ziel
  LDAP-Verzeichnis (LH-FA-29).
- e) Die Kriterien gelten für den Active-Directory-Connector; Erstübernahme, Fremdbestand und Rechtegrenze richten sich
  nach LH-FA-05 und dem Kriterium „Erstübernahme“ in LH-FA-25.
- f) Voraussetzung ist, dass in der Suchbasis kein Konto mit Verwaltungsrechten der Domäne liegt; das System prüft das
  nicht.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine autorisierte, kataloggesteuerte Änderung an einem Benutzer oder an einer
  Gruppenmitgliedschaft erzeugt einen Provisionierungsauftrag für ein Active Directory. Wenn: der Connector ihn
  ausführt. Dann: ist die Änderung im Verzeichnis umgesetzt, der Connector hat den Zielzustand durch Lesen verifiziert,
  und der Auftrag speichert die Kennung des Zielobjekts ohne Secrets; ein neu angelegter Benutzer ist deaktiviert, ihm
  ist kein Passwort gesetzt, und der Auftrag ist erfolgreich.
- **Boundary:** Gegeben: Eine Wiederholung nach Timeout, ein bereits vorhandener Benutzer oder eine bereits vorhandene
  Mitgliedschaft, seitenweise gelieferte Suchergebnisse oder Mitgliederlisten oder ein zwischenzeitlich umbenannter oder
  verschobener Benutzer. Wenn: der Auftrag erneut ausgeführt oder der Zielzustand abgeglichen wird. Dann: entsteht keine
  doppelte fachliche Wirkung, ein vorhandenes Objekt wird wiederverwendet, und der Abgleich berücksichtigt den gesamten
  Zielbestand.
- **Boundary (erstes Aktivieren):** Gegeben: Ein vom Connector angelegter Benutzer, dem der Betrieb der Active Directory
  (im Test die Fixture) ein Passwort setzt und den er aktiviert. Wenn: der Zielzustand abgeglichen und danach ein
  Attribut des Benutzers geändert wird. Dann: meldet der Abgleich keine Abweichung, und der Benutzer bleibt aktiv mit
  unverändertem Passwort.
- **Boundary (Leaver und Rückkehr):** Gegeben: Ein verwalteter, aktiver Benutzer mit Passwort, für den der Sollzustand
  das Verlassen und später wieder aktiv verlangt. Wenn: die Aufträge ausgeführt werden. Dann: ist der Benutzer erst
  deaktiviert und nicht gelöscht und danach derselbe Benutzer reaktiviert; es entsteht kein zweiter.
- **Negative:** Gegeben: Ungültige Zugangsdaten, fehlende Rechte im Verzeichnis, eine vom Verzeichnis abgelehnte
  Operation (auch durch seine Kennwortrichtlinie), eine nicht vorhandene Gruppe, ein nicht zugelassenes Löschen, ein
  Auftrag auf ein nicht verwaltetes Zielobjekt, eine Verbindung ohne Transportabsicherung oder ein nach der Operation
  abweichender Zielzustand. Wenn: der Auftrag ausgeführt wird. Dann: endet er nach der Zuordnung in LH-FA-05, nicht in
  stillschweigendem Erfolg; eine Verbindung ohne Transportabsicherung wird nicht aufgebaut; Zugangsdaten erscheinen
  weder in Fehlermeldungen noch in Protokollen.
- **Negative (Reaktivierung ohne Passwort):** Gegeben: Ein vom Connector angelegter Benutzer ohne Passwort, den das
  System deaktiviert hat und dessen Reaktivierung der Sollzustand verlangt, auch in einem Verzeichnis, das das
  Aktivieren ohne Passwort zuließe. Wenn: der Auftrag ausgeführt wird. Dann: endet er im dauerhaften Fehlerstatus mit
  diagnostizierbarem Fehlercode; der Benutzer bleibt deaktiviert, es entsteht kein zweiter, und das Framework setzt kein
  Passwort.
- **Negative (Rechtegrenze):** Gegeben: Ein Auftrag, der eine Mitgliedschaft in einer Gruppe außerhalb der Positivliste
  (etwa einer Administratorengruppe) zuordnen, eine Gruppe anlegen oder ändern oder die Rechte der technischen Identität
  erweitern würde. Wenn: er ausgeführt wird. Dann: endet er nach LH-FA-05 (Negative, Rechtegrenze) im dauerhaften
  Fehlerstatus, ohne dass das Verletzende im Verzeichnis wirkt.

**Out-of-Scope:** Das Anlegen, Ändern und Löschen von Gruppen; Überwachung von Änderungen in der Active Directory;
Härtung gegen Angriffe; Passwortvergabe, -verwaltung und -synchronisation; das erste Aktivieren eines neu angelegten
Kontos; Verwaltung von Domänen, Vertrauensstellungen und Richtlinien; Entra ID (LH-FA-30); das System als
Verzeichnisdienst.

---

#### LH-FA-45 — Übernahme von Identitäten aus führenden Quellen

**Beschreibung:** Identitäten eines Mandanten werden aus einer [führenden Quelle](#glossar-fuehrende-quelle)
übernommen: Das System liest ihren Vollbestand, gleicht ihn über ein
[Korrelationsmerkmal](#glossar-korrelationsmerkmal) mit seinen Identitäten ab, legt an, ändert und meldet, und wendet
bei auffälligen Verlusten nichts ohne Freigabe an.

- a) Die Konfiguration einer führenden Quelle gehört genau einem Mandanten (LH-FA-36); die Quelle ist über einen Driven
  Port angebunden (LH-FA-21). Ausgeliefert werden genau zwei Adapter: einer für eine CSV-Datei (RFC 4180, UTF-8, mit
  Kopfzeile), die der Betreiber bereitstellt, und einer für SAP SuccessFactors (LH-FA-53). Weitere Quellen sind eigene
  Adapter mit dem Testkit. Die Quelle ist eine Vertrauensgrenze
  (LH-FA-13), und ihre Daten sind unvertrauenswürdig (LH-FA-15). Den Schutz der Quelldatei vor unbefugter Änderung
  stellt der Betreiber sicher; er ist eine Pflichtkonfiguration („Quelldatei schützen“), die die Betreiberanleitung
  nennt, und das System ersetzt ihn nicht. Den Ort der Datei bzw. den Zugang zur Quelle samt Zugangsdaten legt allein
  der Betreiber fest und bindet ihn an genau den Mandanten; die Konfiguration eines Mandanten legt weder Pfad noch
  Adresse noch Zugangsdaten fest und erreicht nur, was an diesen Mandanten gebunden ist. Die Pflichtkonfiguration
  umfasst diese Bindung. Eingriffe in die Datei erkennt das System nicht; ein solcher Eingriff wirkt wie eine Angabe der
  Quelle, begrenzt allein durch Schutzschwellen (e)) und Ausschluss der Beteiligten (l)).
- b) Die Abbildung der Quelle ist deklarativ und enthält keine Skripte (LH-QA-01): die Attribute des Identitätstyps,
  genau ein eindeutiges Korrelationsmerkmal und die Angabe, welche Attribute die Quelle führt. Ein geführtes Attribut
  einer verknüpften Identität lässt sich auf keinem anderen Weg ändern; ein solcher Versuch wird abgewiesen. Eine
  Identität ist mit höchstens einer Quelle verknüpft. Zustand, Grund der Deaktivierung, Wiedereintrittsdatum,
  Identitätsart und verantwortliche Identität führt eine Quelle nicht. Ein leerer Wert eines geführten Attributs
  bedeutet, dass die Identität dafür keinen Wert hat.
- c) Ein Lauf verarbeitet den Vollbestand, auf Anforderung und zeitgesteuert, und ist idempotent; je Quelle läuft
  höchstens ein Lauf zugleich. Auch ein angeforderter oder freigegebener Lauf wirkt kraft der freigegebenen
  Konfiguration: Die Policy entscheidet, wer ihn anfordern und freigeben darf; für seine einzelnen Änderungen prüft das
  Framework keine weitere Erlaubnis, die Ausschlüsse nach l) gelten. Ein Verbot gegen den Anfordernden zu einzelnen
  Änderungen hält diese nicht auf. Je Datensatz lautet das Ergebnis: angelegt, geändert, unverändert oder abgewiesen
  (ungültig, Korrelationsmerkmal fehlt, doppelt, trifft mehrere Identitäten oder gesperrt nach i) und j)). Nichts wird
  geraten. Eine Ausnahme von der Abweisung gilt für den Austritt (LH-FA-12): Setzt ein Datensatz einer bestehenden
  Identität ein Austrittsdatum erstmals oder zieht er es vor, und weist eine Validierungsregel seine übrigen Änderungen
  ab, wird allein das Austrittsdatum angewandt und eine noch unverknüpfte Identität dabei verknüpft; der Datensatz gilt
  als abgewiesen, und der Bericht weist beides aus. Eine unverknüpfte Identität, auf die das Korrelationsmerkmal genau
  passt, wird verknüpft. Das Attribut, das als Korrelationsmerkmal dient, ändert an einer unverknüpften Identität nur,
  wem die Policy das Ändern dieses Attributs ausdrücklich erlaubt, und niemand an einer Identität der eigenen Person
  (LH-FA-06 k)); beim Anlegen gilt LH-FA-05 j) entsprechend. Angelegt und verknüpft werden nur Identitäten der Art
  `PERSON` (LH-FA-49); ein Datensatz, der eine mit einer anderen Quelle verknüpfte Identität oder eine Dienstidentität
  trifft, wird abgewiesen. Ist die Quelle nicht lesbar, verletzt sie das Format oder fehlt eine in der Abbildung
  genannte Spalte, scheitert der Lauf als Ganzes ohne Änderung.
- d) Verschwindet der Datensatz einer verknüpften Identität, meldet der Lauf das nur (Default); je Quelle lässt sich
  stattdessen der Austritt (`DISABLED` mit `LEFT`, LH-FA-32) konfigurieren. Solange das Korrelationsmerkmal einer
  Identität in einem Datensatz steht, auch in einem abgewiesenen, gilt er nicht als verschwunden. Ein Lauf reaktiviert
  keine Identität und setzt kein Wiedereintrittsdatum (LH-FA-48 f)); eine ausgetretene Identität, deren Datensatz wieder
  oder weiterhin geliefert wird, weist der Bericht aus. Den Austritt einer Identität unter `SECURITY_HOLD` nimmt ein
  Lauf nicht vor: Er wird als fällig ausgewiesen wie in LH-FA-48 c).
- e) Schutzschwellen: Ein Lauf prüft vor der ersten Änderung zwei je Quelle konfigurierbare Anteile mit einer
  gemeinsamen, je Quelle konfigurierbaren Mindestzahl (Default 5, mindestens 1; ein kleinerer Wert wird abgewiesen).
  - Verluste (Default 5 %): bezogen auf die verknüpften Identitäten, die weder ausgetreten noch `DELETED` sind; gezählt
    werden die, die der Lauf austreten ließe, für die er ein Austrittsdatum neu setzte oder vorzöge, oder die er
    erstmals als verschwunden führte.
  - Änderungen (Default 20 %): bezogen auf die vor dem Lauf verknüpften Identitäten; gezählt werden die, bei denen der
    Lauf ein geführtes Attribut, die Organisationseinheit oder die Vorgesetzte ändern oder entfernen würde, auch die er
    erst verknüpft, die, für die er ein Eintrittsdatum setzte, verschöbe oder entfernte oder ein Austrittsdatum
    entfernte oder auf später verschöbe, und jede Identität, die er neu anlegen würde.

  Anteile und Mindestzahl gelten für den Lauf zusammen mit allen Läufen der Quelle, die im Zeitfenster davor und seit
  dem letzten freigegebenen Lauf angewandt wurden; jede Identität zählt dabei je Anteil einmal, und an die Stelle der
  Bezugsmenge des einzelnen Laufs tritt die vor dem ersten dieser Läufe. Das Zeitfenster ist je Quelle konfigurierbar
  (ganze Stunden, Default 24, mindestens eine und höchstens 8760; ein Wert außerhalb wird abgewiesen). Ein Lauf, der
  selbst keine Identität in einem Anteil zählt, hält dessentwegen nicht an. Ein Anteil hält den Lauf nur an, wenn er
  überschritten ist und zugleich mindestens die Mindestzahl Identitäten betroffen ist; ist die Bezugsmenge leer, gilt
  der Anteil bei jeder gezählten Identität als überschritten. Eine leere Quelle hält immer an, und solange noch kein
  Lauf einer Quelle angewandt wurde, wendet jeder Lauf erst nach Freigabe an. Ein angehaltener Lauf wendet nichts an,
  bis ein berechtigter Principal, der die Bedingung nach LH-FA-06 j) erfüllt, genau diesen Lauf freigibt; nicht
  freigeben darf, wer diesen oder seit dem zuletzt angewandten Lauf einen anderen angehaltenen Lauf der Quelle
  angefordert hat oder wer die wirksame Konfiguration zuletzt geändert hat, auch nicht über einen anderen Principal
  derselben Person ([Vier-Augen-Regel](#glossar-vier-augen-regel), LH-FA-06 k)). Eine neu freigegebene Konfiguration der
  Quelle hebt den Ausschluss der Anfordernden früherer Läufe auf; wer die Konfiguration zuletzt geändert hat, bleibt
  ausgeschlossen. Freigegeben wird genau der berichtete Stand: Haben sich Quelle oder betroffene Identitäten seitdem
  geändert oder lief die Quelle erneut (ein Probelauf zählt nicht), wird die Freigabe abgewiesen. Solange ein Lauf
  angehalten ist, ruhen die zeitgesteuerten Läufe der Quelle; ein angeforderter Lauf tritt an seine Stelle. Das Anhalten
  wird als Ereignis an den [Security Officer](#glossar-security-officer) eskaliert und ist im Bericht abrufbar; eine
  Zustellung an Personen gehört nicht dazu. Ein nicht freigegebener Lauf verfällt nach der Haltefrist der Quelle ab
  seinem Anhalten (ganze Stunden, Default 24, mindestens eine und höchstens 8760; ein Wert außerhalb wird abgewiesen):
  Er wird nicht mehr freigegeben, der Verfall ist auditiert (Auslöser „System“), und die zeitgesteuerten Läufe laufen
  wieder; ein späterer Lauf hält erneut an, wenn seine Bedingungen zutreffen. Der Verfall wird nach einem Ausfall
  nachgeholt und ruht, solange der Mandant gesperrt ist (LH-FA-37). Wer freigeben darf, kann vorher je Datensatz die
  bisherigen und die neuen Werte abrufen, nur von Attributen, die er lesen darf, pseudonymisierte nur als Pseudonym; der
  Abruf ist berechtigt (Deny-by-default, LH-FA-06) und auditiert. Der Bericht nennt, warum der Lauf angehalten ist.
- f) Ein Probelauf liefert denselben Bericht ohne Wirkung: keine Änderung, keine Verknüpfung, kein Zustandswechsel und
  kein Provisionierungsauftrag.
- g) Jede Änderung ist ein Audit-Ereignis mit der Quelle als Herkunft, bei einem angeforderten Lauf mit dem Principal,
  bei einem zeitgesteuerten mit dem Auslöser „System“; die Freigabe eines Laufs nennt den freigebenden Principal. Die
  üblichen Folgen einer Änderung (Regeln, Neuberechnung, Provisionierung) gelten, ebenso Pseudonymisierung (LH-FA-33),
  Datenschutz (LH-RB-12) und Mandantentrennung (LH-FA-36): Inhalte der Quelle stehen weder in Logs noch in
  Audit-Ereignissen. Je Lauf gibt es einen maschinenlesbaren Bericht, der Datensätze und Identitäten über Position,
  Kennung, Ergebnis, codierten Grund und Attributnamen benennt, ohne Attributwerte. Konfigurieren, Starten, Probelauf,
  Freigeben, Lesen des Berichts, Entknüpfen, Entfernen und das Aufheben einer Sperre sind berechtigt (Deny-by-default,
  LH-FA-06); die Konfiguration ist versioniert, vor der Aktivierung geprüft und nach k) freigegeben, und ihre Änderung
  ist auditiert. Zeitgesteuerte Läufe ruhen, solange der Mandant gesperrt ist (LH-FA-37).
- h) Die Quelle kann Eintritts- und Austrittsdatum (LH-FA-48), Organisationseinheit und Vorgesetzte (LH-FA-47)
  liefern. Sie legt keine Organisationseinheiten an; ein Verweis auf eine Einheit oder Vorgesetzte, der kein oder
  mehrere Objekte trifft oder einen Zyklus ergäbe, weist den Datensatz ab. Das Ergebnis hängt nicht von der Reihenfolge
  der Datensätze ab.
- i) [Sperrvermerk](#glossar-sperrvermerk): Wird eine mit einer führenden Quelle verknüpfte Identität gelöscht
  (LH-FA-02), bleibt je Mandant ein Sperrvermerk: Kein Lauf legt sie neu an oder verknüpft sie über einen Datensatz,
  dessen Korrelationsmerkmal der Vermerk trifft, und ein solcher Datensatz wird als gesperrt abgewiesen. Der Vermerk
  enthält das Korrelationsmerkmal weder im Klartext noch in einer Form, aus der es sich zurückrechnen lässt (LH-RB-12).
  Er entsteht auch, wenn die Löschung nach einem Restore erneut angewendet wird. Lässt sich ein Vermerk nicht prüfen,
  wendet der Lauf nichts an. Ein berechtigter Principal kann ihn aufheben (auditiert); er bleibt beim Entfernen der
  Quelle bestehen und wird mit dem Mandanten gelöscht (LH-FA-37). Sperrvermerke und die Sperren nach j) führt das
  Framework samt ihrem Aufheben wie das Löschprotokoll außerhalb der wiederherzustellenden Datenhaltung; nach einem
  Restore wendet es diesen Stand an, bevor es Anfragen bedient oder ein Lauf stattfindet.
- j) Das Entknüpfen einer Identität von ihrer Quelle und das Entfernen einer Quelle sind berechtigt (Deny-by-default,
  LH-FA-06) und auditiert; die Identitäten bleiben unverändert, und ihre geführten Attribute sind wieder änderbar. Nach
  dem Entknüpfen verknüpft kein Lauf derselben Quelle diese Identität erneut und legt zu ihrem Datensatz keine neue an,
  bis ein berechtigter Principal diese Sperre aufhebt (auditiert); sie hält das Korrelationsmerkmal wie ein
  Sperrvermerk, und wird die Identität gelöscht, während die Sperre gilt, bleibt sie als Sperrvermerk nach i). Beim
  Entfernen einer Quelle enden alle ihre Verknüpfungen ohne Lauf, und ein angehaltener Lauf verfällt. Das Entknüpfen
  einer Identität der eigenen Person wird abgewiesen (LH-FA-06 k)).
- k) Freigabe der Konfiguration: Das Anlegen und jede Änderung der Konfiguration einer führenden Quelle, auch der
  Abbildung, der Schutzschwellen, der Mindestzahl, des Zeitfensters, der Haltefrist, des Verhaltens beim Verschwinden
  und des Zeitplans, werden erst wirksam, wenn eine andere Person als die ändernde sie freigibt (LH-FA-06 k)); ist einem
  der beiden keine Identität zugeordnet, wird die Freigabe abgewiesen. Die Freigabe ist eine entscheidende Handlung
  (LH-FA-06 j)), braucht eine eigene Berechtigung und gilt genau dem vorgelegten Inhalt. Bis dahin gilt die bisherige
  freigegebene Konfiguration; ohne eine solche läuft die Quelle nicht.
- l) Beteiligte: Beteiligt an einem Lauf ist, wer die wirksame Konfiguration angelegt, geändert oder freigegeben oder
  den Lauf angefordert oder freigegeben hat. Für eine Identität der Person eines Beteiligten übernimmt ein Lauf weder
  die Vorgesetzte noch ein Abgleichsmerkmal (LH-FA-05 j)) noch eine Änderung zu ihren Gunsten (LH-FA-50 h)) noch das
  Entfernen oder Verschieben ihres Austrittsdatums auf später; er weist den Fall aus. Einen so zurückgehaltenen Wert
  setzt abweichend von b) ein berechtigter Principal, der nicht dieselbe Person ist. Bis dahin übernimmt auch kein
  späterer Lauf eine solche Angabe der Quelle für dieses Attribut dieser Identität, gleich wer an ihm beteiligt ist und
  ob die Quelle denselben oder einen weiteren Wert liefert; das endet, wenn ein solcher Principal den Wert setzt oder
  die Quelle wieder den bestehenden Wert liefert.
- m) Aufbewahrung: Die für einen angehaltenen Lauf gehaltenen Werte entfernt das System, sobald der Lauf angewandt,
  verfallen oder ersetzt ist oder die Quelle entfernt wird. Das Löschen einer Identität entfernt ihre Werte darin
  (LH-FA-02); ein so veränderter Lauf verfällt und wird nicht mehr freigegeben.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Quelle mit Abbildung, deren erster Lauf angewandt ist, und eine CSV-Datei mit einem
  neuen Datensatz, einem geänderten zu einer verknüpften Identität, einem unveränderten und einem, der genau auf eine
  unverknüpfte Identität passt. Wenn: ein berechtigter Principal den Lauf startet und danach erneut. Dann: nennt der
  erste Bericht je Datensatz sein Ergebnis, und die passende unverknüpfte Identität ist verknüpft; jede Änderung ist mit
  der Quelle als Herkunft im Audit, und die Provisionierungsaufträge sind erzeugt; der zweite Lauf meldet alle
  Datensätze als unverändert und erzeugt weder eine Änderung noch ein Audit-Ereignis zu einer Identität noch einen
  Auftrag.
- **Boundary (Verlustschwelle):** Gegeben: 100 verknüpfte, nicht ausgetretene Identitäten, die Schwelle 5 % und die
  Mindestzahl 5. Wenn: in zwei getrennten Fällen, je nach dem freigegebenen ersten Lauf und ohne weiteren angewandten
  Lauf seitdem, ein Lauf 5 bzw. 6 von ihnen erstmals als verschwunden führen würde. Dann: wird der erste angewandt; der
  zweite wendet nichts an, bis ein anderer berechtigter Principal als der Anfordernde ihn freigibt, und wendet dann
  genau den berichteten Stand an.
- **Boundary (Mindestzahl):** Gegeben: 10 verknüpfte Identitäten und die Defaults. Wenn: in zwei getrennten Fällen, je
  nach dem freigegebenen ersten Lauf und ohne weiteren angewandten Lauf seitdem, ein Lauf 4 bzw. 5 von ihnen erstmals
  als verschwunden führen würde. Dann: wird der erste trotz überschrittenen Anteils angewandt und der zweite angehalten;
  eine Mindestzahl unter 1 wird bei der Konfiguration abgewiesen.
- **Boundary (verteilte Läufe):** Gegeben: 10 verknüpfte Identitäten, das Verschwinden-Verhalten Austritt und die
  Defaults. Wenn: nach dem freigegebenen ersten Lauf innerhalb von 24 Stunden drei Läufe erfolgen, denen erst 4, dann 4
  weitere und dann 2 weitere Datensätze fehlen. Dann: wird der erste angewandt, und der zweite hält an; ohne Freigabe
  tritt danach niemand mehr aus.
- **Boundary (Änderungsschwelle):** Gegeben: 100 verknüpfte Identitäten und die Defaults. Wenn: in zwei getrennten
  Fällen, je nach dem freigegebenen ersten Lauf und ohne weiteren angewandten Lauf seitdem, ein Lauf bei 20 bzw. 21 von
  ihnen ein geführtes Attribut, die Einheit oder die Vorgesetzte ändern oder entfernen würde. Dann: wird der erste
  angewandt und der zweite angehalten, ohne eine Änderung.
- **Negative (erster Lauf):** Gegeben: Eine neue Quelle mit einem einzigen neuen Datensatz. Wenn: nach einem Probelauf
  der erste Lauf erfolgt und der Anfordernde ihn freigibt. Dann: wendet der Lauf nichts an, die Freigabe wird
  abgewiesen, und auch der nächste Lauf wartet auf eine Freigabe, solange keiner angewandt wurde.
- **Boundary (Verschwinden):** Gegeben: Zwei Quellen, eine mit dem Default und eine mit konfiguriertem Austritt, jede
  nach ihrem ersten angewandten Lauf, und in jeder fehlt der Datensatz einer verknüpften Identität unterhalb der
  Schwellen. Wenn: beide Läufe erfolgen. Dann: meldet der erste das Verschwinden und ändert den Zustand nicht; der
  zweite deaktiviert mit `LEFT` mit allen Folgen nach LH-FA-32.
- **Boundary (Probelauf und Wiederanlauf):** Gegeben: Eine Datei mit Änderungen. Wenn: ein Probelauf ausgeführt, danach
  ein Lauf mitten in der Verarbeitung abgebrochen und erneut ausgeführt wird. Dann: ändert der Probelauf nichts, und
  nach der Wiederholung ist jede Änderung genau einmal wirksam.
- **Negative (nichts raten):** Gegeben: Datensätze ohne Korrelationsmerkmal, zwei mit demselben, einer, der mehrere
  Identitäten trifft, einer mit einem ungültigen Wert, einer auf eine Dienstidentität und einer auf eine mit einer
  anderen Quelle verknüpfte Identität. Wenn: der Lauf erfolgt. Dann: ist jeder mit codiertem Grund abgewiesen, und zu
  keinem wird eine Identität angelegt, geändert oder verknüpft; die verknüpfte Identität eines abgewiesenen Datensatzes
  wird nicht als verschwunden geführt.
- **Boundary (Austritt trotz Validierung):** Gegeben: Eine verknüpfte und eine unverknüpfte Identität, deren Datensatz
  ein Austrittsdatum setzt und einen Wert ändert, den eine Validierungsregel abweist. Wenn: der Lauf erfolgt. Dann: ist
  bei beiden allein das Austrittsdatum angewandt, die unverknüpfte ist verknüpft, und beide Datensätze sind als
  abgewiesen mit angewandtem Austritt ausgewiesen.
- **Negative (leere oder defekte Quelle):** Gegeben: Eine leere Datei, eine mit falscher Zeichenkodierung und eine ohne
  eine abgebildete Spalte. Wenn: ein Lauf erfolgt. Dann: wendet er in keinem Fall etwas an; die leere Datei wartet
  unabhängig von der Mindestzahl auf die Freigabe, die anderen scheitern mit einer eindeutigen Fehlerkennung, und eine
  Freigabe ist für sie nicht möglich.
- **Negative (Freigabe):** Gegeben: Ein angehaltener Lauf. Wenn: der Anfordernde, ein anderer Principal seiner Person,
  ein Principal ohne Berechtigung, ein Principal ohne aktive Personenidentität (LH-FA-06 j)) oder, nach einer Änderung
  der Datei, ein sonst Berechtigter ihn freigibt. Dann: wird jede Freigabe mit einer eindeutigen Fehlerkennung ohne
  Zustandsänderung abgewiesen und ist auditiert.
- **Negative (geführtes Attribut und Berechtigung):** Gegeben: Eine verknüpfte Identität. Wenn: ein sonst berechtigter
  Principal oder eine Regel ein geführtes Attribut ändern will und ein Principal ohne Erlaubnis der Policy die Quelle
  konfiguriert, einen Lauf startet oder den Bericht liest. Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung
  ohne Änderung abgewiesen.
- **Negative (Sicherheitssperre und Rückkehr):** Gegeben: Eine Quelle mit konfiguriertem Austritt, eine Identität unter
  `SECURITY_HOLD`, deren Datensatz fehlt, und eine ausgetretene, deren Datensatz wieder erscheint. Wenn: der Lauf
  erfolgt. Dann: bleibt die erste unter `SECURITY_HOLD` und ihr Austritt ist als fällig ausgewiesen; die zweite bleibt
  deaktiviert.
- **Negative (Offenlegung und Mandant):** Gegeben: Zwei Mandanten und eine Quelle mit synthetischen Personendaten, auch
  in einem pseudonymisierten Attribut und in abgewiesenen Datensätzen. Wenn: Läufe, Probeläufe und Zugriffe aus dem
  anderen Mandanten ausgeführt werden. Dann: enthalten Logs, Telemetrie, Fehlermeldungen, Audit-Ereignisse und Berichte
  die Werte nicht, und der andere Mandant sieht und ändert weder Quelle noch Bericht noch Identität.

- **Boundary (Entknüpfen und Entfernen):** Gegeben: Zwei verknüpfte Identitäten. Wenn: die erste entknüpft, ein
  geführtes Attribut geändert und der Lauf mit ihrem Datensatz ausgeführt, danach die Sperre aufgehoben und später die
  Quelle entfernt wird. Dann: ist die Änderung zulässig, der Datensatz erst als gesperrt abgewiesen ohne Verknüpfung und
  ohne neue Identität, nach dem Aufheben wieder verknüpfbar, und das Entfernen beendet beide Verknüpfungen ohne Lauf;
  die Identitäten bleiben unverändert.
- **Negative (Sperrvermerk):** Gegeben: Eine gelöschte, zuvor verknüpfte Identität mit synthetischem
  Korrelationsmerkmal, deren Datensatz weiter geliefert wird. Wenn: Läufe erfolgen, auch nach einem Restore, und
  Datenhaltung, Logs, Audit und Berichte durchsucht werden. Dann: entsteht keine Identität und keine Verknüpfung, der
  Datensatz ist als gesperrt ausgewiesen, und das Merkmal wird nirgends im Klartext gefunden.
- **Negative (Aufheben und Entfernen ohne Berechtigung):** Gegeben: Ein Principal ohne Erlaubnis der Policy. Wenn: er
  entknüpft, eine Quelle entfernt oder eine Sperre oder einen Sperrvermerk aufhebt. Dann: wird jede Anfrage mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Änderung abgewiesen und auditiert.
- **Negative (Entknüpfen der eigenen Identität):** Gegeben: Ein Principal mit der Erlaubnis der Policy zum Entknüpfen
  und eine mit einer Quelle verknüpfte Identität seiner eigenen Person. Wenn: er sie entknüpft. Dann: wird die Anfrage
  mit einer eindeutigen Fehlerkennung ohne Änderung abgewiesen und auditiert.
- **Boundary (Betreiberanleitung):** Gegeben: Die Betreiberanleitung der Release-Dokumentation. Wenn: sie geprüft wird
  und die Pflichtkonfiguration „Quelldatei schützen“ fehlt. Dann: schlägt das Release-Gate fehl.
- **Negative (Neuanlagen und Daten):** Gegeben: Eine Quelle, deren erster Lauf angewandt ist, 100 verknüpfte
  Identitäten, darunter 21 im Zustand `PLANNED` und 21 mit künftigem Austrittsdatum, und die Defaults. Wenn: je ein Lauf
  21 neue Identitäten anlegen würde, bei leerer Spalte die 21 Austrittsdaten entfernte oder die 21 Eintrittsdaten
  entfernte, und ein weiterer 20 neue anlegen würde. Dann: wird jeder der ersten drei angehalten, ohne Anlage und ohne
  Änderung eines Datums oder Zustands, und der letzte angewandt.
- **Boundary (Ausschlüsse nach neuer Konfiguration):** Gegeben: Zwei Personen A und B, die beide seit dem letzten
  angewandten Lauf einen angehaltenen angefordert haben. Wenn: eine freigeben will, danach A eine Änderung der
  Konfiguration vorlegt, B sie freigibt, ein neuer Lauf anhält und B ihn freigeben will, den A angefordert hat. Dann:
  wird die erste Freigabe abgewiesen und die letzte angenommen; A kann nicht freigeben.
- **Boundary (angehaltener Lauf):** Gegeben: Ein angehaltener Lauf einer zeitgesteuerten Quelle. Wenn: vor Ablauf der
  Haltefrist der nächste Zeitpunkt des Zeitplans eintritt, ein Probelauf ausgeführt und danach ein Freigabeberechtigter
  die Werte abruft und freigibt. Dann: läuft kein zeitgesteuerter Lauf, die Freigabe gelingt, der Abruf zeigt nur
  lesbare Attribute und pseudonymisierte als Pseudonym und ist auditiert; nach dem Anwenden sind die gehaltenen Werte
  entfernt.
- **Boundary (Verfall):** Gegeben: Ein angehaltener Lauf einer zeitgesteuerten Quelle mit der Haltefrist von 24 Stunden.
  Wenn: unmittelbar vor und nach ihrem Ablauf ein Zeitpunkt des Zeitplans eintritt, danach der alte Lauf freigegeben und
  eine Haltefrist oder ein Zeitfenster unter einer oder über 8760 Stunden konfiguriert werden soll. Dann: ist das
  Anhalten als Ereignis an den Security Officer abrufbar; vorher läuft kein zeitgesteuerter Lauf; danach ist der Lauf
  verfallen und seine gehaltenen Werte sind entfernt, der nächste Lauf findet statt und hält bei unveränderter Quelle
  erneut an, und Freigabe wie Haltefrist werden abgewiesen.
- **Negative (Konfiguration):** Gegeben: Eine freigegebene Konfiguration und eine vorgelegte Änderung, die die Schwellen
  anhebt. Wenn: die Ändernde, ein anderer Principal ihrer Person, ein Principal ohne zugeordnete Identität oder ohne
  Berechtigung freigibt und ein Lauf stattfindet. Dann: wird jede Freigabe abgewiesen und auditiert, und der Lauf
  verwendet die bisherigen Schwellen; eine neue Quelle ohne Freigabe läuft nicht.
- **Negative (Ort und Zugang der Quelle):** Gegeben: Zwei Mandanten mit je einer vom Betreiber gebundenen Datei. Wenn:
  ein in A berechtigter Principal die Datei von B, einen anderen Pfad oder andere Zugangsdaten konfiguriert. Dann: wird
  die Konfiguration abgewiesen, und kein Inhalt außerhalb der Bindung von A wird gelesen.
- **Negative (Beteiligte):** Gegeben: Eine Person, die die Quelle geändert hat, und eine, die den Lauf freigibt, und
  eine Datei, die für beide eine Vorgesetzte, ein Attribut mit zusätzlichen Rechten und ein späteres Austrittsdatum
  liefert, daneben Änderungen für Unbeteiligte. Wenn: der Lauf angewandt wird. Dann: bleiben die Werte beider
  unverändert und sind im Bericht ausgewiesen, die übrigen Änderungen sind wirksam.
- **Negative (zurückgehalten bleibt):** Gegeben: Ein Lauf hat für die Person eines Beteiligten eine Vorgesetzte
  zurückgehalten. Wenn: spätere Läufe ohne dessen Beteiligung denselben und danach einen weiteren Wert liefern. Dann:
  übernimmt keiner die Angabe, bis eine andere Person den Wert setzt oder die Quelle den bestehenden liefert.
- **Negative (Freigabe nach Verfall):** Gegeben: Ein von A angeforderter, angehaltener und verfallener Lauf und danach
  ein zeitgesteuerter angehaltener Lauf mit geänderter Datei; B hat die wirksame Konfiguration zuletzt geändert. Wenn: A
  oder B den zweiten freigeben. Dann: wird jede Freigabe abgewiesen.
- **Negative (Korrelationsmerkmal):** Gegeben: Eine unverknüpfte Identität und ein Principal, der Attribute ändern darf,
  aber ohne ausdrückliche Erlaubnis für das Korrelationsmerkmal, und einer mit ihr, dem die Identität gehört. Wenn:
  jeder das Merkmal oder ein Attribut ändert, aus dem es berechnet wird. Dann: wird jede Änderung abgewiesen.
- **Boundary (Vermerke nach Restore):** Gegeben: Nach dem Stand einer Sicherung wurde eine Identität angelegt, verknüpft
  und gelöscht und eine andere entknüpft. Wenn: die Datenhaltung wiederhergestellt wird und ein Lauf beide Datensätze
  liefert. Dann: entsteht keine Identität und keine Verknüpfung, und beide sind als gesperrt ausgewiesen.

**Out-of-Scope:** Rollen oder Berechtigungen aus Quellen; Passwörter; das Zurückschreiben in die Quelle durch den
Quell-Adapter oder einen Lauf (in SAP SuccessFactors schreibt allein der Connector, LH-FA-54); Delta- oder
Ereignisübernahme; weitere ausgelieferte Quell-Adapter (andere Personalprodukte, Datenbank, Verzeichnis); mehrere
Quellen für eine Identität; das System als SCIM-Server (LH-FA-28).

---

#### LH-FA-46 — Bestandsaufnahme der Zielsysteme und verwaiste Konten

**Beschreibung:** Eine [Bestandsaufnahme](#glossar-bestandsaufnahme) zeigt, welche Konten in einem Ziel vorhanden sind
und wie sie zu den Identitäten stehen, darunter [verwaiste Konten](#glossar-verwaistes-konto); ein berechtigter
Principal ordnet ein Konto zu oder nimmt es aus.

- a) Auf Anforderung eines berechtigten Principals liest das System je Ziel und Abbildung im Geltungsbereich alle Konten
  mit ihren Mitgliedschaften (bei Zielen ohne eigene Konten die Subjekte mit ihren Zuordnungen) und stuft jedes Konto
  ein: *verwaltet*; *technische Identität* (das Konto der technischen Identität eines Connectors); *ausgenommen* (eine
  Ausnehmung gilt, b)); *zuordenbar* (das Abgleichsmerkmal trifft genau eine Identität, die weder `PLANNED` noch
  `DELETED` ist und kein verwaltetes Konto in diesem Ziel hat, wobei ein verwaltetes Konto, das das Ziel nicht mehr
  führt, nicht zählt, wenn das neue Konto dasselbe Abgleichsmerkmal trägt (LH-FA-05 o)), und kein weiteres Konto trifft
  sie); *nicht zuordenbar* (es trifft allein eine Identität im Zustand `PLANNED` oder `DELETED`, oder es ist ein
  Service-Account mit Rechten zur Verwaltung des Realms, LH-FA-25 f)); *mehrdeutig* (es trifft mehrere Identitäten,
  mehrere Konten treffen dieselbe, oder die getroffene Identität hat schon ein verwaltetes Konto); *verwaist* (es trifft
  keine Identität). Die Bestandsaufnahme schreibt nie ins Ziel. Kann der Bestand nicht vollständig gelesen werden,
  scheitert sie und weist kein Ergebnis als vollständig aus. Führt die Aufzählung eines Ziels ein Konto nicht, sucht das
  System es gezielt: bei Keycloak die [Service-Accounts](#glossar-service-account) (LH-FA-25 f)), deren Benutzername das
  Abgleichsmerkmal einer Dienstidentität des Mandanten ist, und jeden verwalteten Service-Account, auch wenn sein
  Benutzername keinem Abgleichsmerkmal mehr entspricht. Andere Service-Accounts zeigt der Bericht nicht, auch nicht als
  verwaist; bei Keycloak fehlen den Mitgliedschaften die Rollen nicht geführter Clients und die Standard-Rolle des
  Realms (LH-FA-25 e)). Ist das Quellattribut des Abgleichsmerkmals einer wirksamen Abbildung nachträglich
  pseudonymisiert deklariert (LH-FA-33), sucht das System keine
  Service-Accounts über das Abgleichsmerkmal, und ein nicht verwalteter lässt sich nicht zuordnen; verwaltete sucht es
  weiterhin.
- b) Handlungen an einem nicht verwalteten Konto: *Zuordnen* (Erstübernahme, nur bei einem zuordenbaren Konto; das Konto
  wird verwaltet) oder *Ausnehmen* (als bekannt und nicht verwaltet führen, mit Begründung, optional befristet). Eine
  Ausnehmung kann aufgehoben werden; sie endet zeitgesteuert mit ihrer Frist, und zuordnen lässt sich ein ausgenommenes
  Konto erst danach. Solange sie gilt, übernimmt auch kein Provisionierungsauftrag das Konto (LH-FA-05 j)). Die
  Begründung wird mit dem Ende der Ausnehmung entfernt. Ausnehmungen und ihr Ende führt das Framework ohne Begründung
  wie die Sperrvermerke außerhalb der wiederherzustellenden Datenhaltung und wendet sie nach einem Restore an (LH-FA-45
  i)).
- c) Vor dem Zuordnen zeigt das System, welche Änderungen der Sollzustand am Konto bewirken würde, auch Entzüge,
  Deaktivieren und Löschen; ohne Bestätigung genau dieser Änderungen wird nicht zugeordnet. Hat sich der Stand von
  Konto, Identität oder Sollzustand inzwischen geändert, wird abgewiesen. Die Erstübernahme folgt dem Kriterium
  „Erstübernahme“ in LH-FA-25, und die Rechtegrenze (LH-FA-05 e)) bleibt. Einer Identität im Zustand `PLANNED` oder
  `DELETED` wird nicht zugeordnet, und das Konto der technischen Identität eines Connectors wird nicht zugeordnet. Ein
  Service-Account wird allein einer Dienstidentität zugeordnet, und die Zuordnung ändert seine Attribute nicht. Ersetzt
  ein Konto eines, das das Ziel nicht mehr führt, löst es dessen Aufzeichnung erst mit der Bestätigung durch Lesen ab
  (LH-FA-05 o)). Nicht
  zugeordnet wird ein Service-Account, solange er Rechte zur Verwaltung des Realms trägt (LH-FA-25 f)) oder die
  Identität eine dadurch genehmigungspflichtige Rolle mit nicht beendeter Zuweisung ohne genehmigte Anfrage hat
  (LH-FA-39 g)).
- d) Nichts wird durch die Bestandsaufnahme automatisch zugeordnet; mehrere ausgewählte Einträge lassen sich gemeinsam
  bestätigen, und trifft c) auf einen von ihnen nicht zu, wird die gemeinsame Bestätigung als Ganzes abgewiesen. Niemand
  ordnet ein Konto einer Identität der eigenen Person zu, und niemand nimmt ein Konto aus, das eine Identität der
  eigenen Person trifft (LH-FA-06 k)); ist dem Zuordnenden keine Identität zugeordnet, wird abgewiesen (LH-FA-39 d)).
- e) Der Bericht ist maschinenlesbar und zeigt bei Konten, die verwaltet sind oder mindestens eine Identität treffen,
  pseudonymisierte Attribute und die ihnen nach der Abbildung entsprechenden Werte des Ziels nicht im Klartext
  (LH-FA-33). Die Maskierung gilt nicht für Kontonamen, Distinguished Names, nicht abgebildete Werte und die Werte
  verwaister Konten. Je Ziel hält das System nur den jüngsten Bericht; das Löschen einer Identität entfernt die sie
  treffenden Einträge und die Aufzeichnungen über Zuordnungen von Konten zu ihr nach b), offene wie vollzogene, auch bei
  der erneut angewendeten Löschung nach einem Restore (LH-FA-02); für berechnete Werte anderer Identitäten gilt
  LH-FA-02; die Audit-Ereignisse dazu bleiben, auch mit Kontosuchwerten (LH-FA-06 e)). Mit dem Entfernen des Ziels
  entfällt der Bericht. Anfordern, Lesen, Zuordnen, Ausnehmen und Aufheben sind berechtigt (Deny-by-default, LH-FA-06)
  und auditiert, ohne den Text der Begründung; Berichte und Ausnehmungen gehören genau einem Mandanten. Die Anforderung
  gilt für jedes Ziel nach LH-FA-05 f).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Ziel mit einem verwalteten, einem zuordenbaren und einem verwaisten Konto. Wenn: ein
  berechtigter Principal die Bestandsaufnahme anfordert, sich die Änderungen am zuordenbaren Konto zeigen lässt, genau
  diese bestätigt und das verwaiste mit Begründung ausnimmt. Dann: stuft der Bericht die drei Konten richtig ein, das
  zugeordnete Konto ist nach der Bestätigung durch Lesen verwaltet und entspricht dem Sollzustand, das ausgenommene
  bleibt unverändert, und die Handlungen stehen ohne den Text der Begründung im Audit.
- **Boundary (mehrdeutig):** Gegeben: Zwei Konten, die dieselbe Identität treffen, ein Konto, das zwei Identitäten
  trifft, und seitenweise gelieferter Bestand. Wenn: die Bestandsaufnahme läuft. Dann: sind alle drei Konten mehrdeutig,
  keines lässt sich zuordnen, und der gesamte Bestand ist berücksichtigt.
- **Boundary (Befristung):** Gegeben: Ein befristet ausgenommenes Konto. Wenn: die Frist während eines Ausfalls abläuft.
  Dann: endet die Ausnehmung genau einmal, auditiert mit dem Auslöser „System“, und das Konto wird nicht von selbst
  zugeordnet, deaktiviert oder gelöscht.
- **Boundary (Service-Accounts):** Gegeben: Ein Keycloak-Ziel mit einem Service-Account, den eine Dienstidentität
  trifft, einem, den keine trifft, und dem des Connectors, den eine Dienstidentität trifft. Wenn: die Bestandsaufnahme
  läuft. Dann: ist der erste zuordenbar, der zweite nicht im Bericht und der dritte als technische Identität eingestuft,
  und das Journal des Ziels enthält keinen schreibenden Aufruf.
- **Negative (nur lesen):** Gegeben: Ein Ziel mit verwaisten Konten. Wenn: die Bestandsaufnahme läuft, auch wiederholt.
  Dann: enthält das Journal des Ziels keinen schreibenden Aufruf, und kein Konto ist zugeordnet.
- **Negative (veralteter Stand):** Gegeben: Gezeigte Änderungen zu zwei gemeinsam ausgewählten Konten. Wenn: sich eines
  vor der Bestätigung ändert oder ohne Bestätigung zugeordnet werden soll. Dann: wird die Anfrage als Ganzes
  abgewiesen, und kein Konto wird verwaltet.
- **Negative (eigenes Konto und Berechtigung):** Gegeben: Ein zuordenbares Konto. Wenn: ein Principal, zu dessen Person
  die getroffene Identität gehört (auch eine von ihm verantwortete Dienstidentität), oder einer ohne zugeordnete
  Identität zuordnet, und ein Principal ohne Erlaubnis der Policy die Bestandsaufnahme anfordert, ihren Bericht liest,
  zuordnet oder ausnimmt. Dann: wird jede Anfrage mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung ohne Wirkung
  abgewiesen und ist auditiert.
- **Negative (eigenes Konto ausnehmen):** Gegeben: Ein Konto, das eine Identität der Person eines berechtigten
  Principals trifft. Wenn: er es ausnimmt, auch über einen zweiten Principal. Dann: wird mit einer eindeutigen
  Fehlerkennung abgewiesen und auditiert, und das Konto ist nicht ausgenommen.
- **Negative (Rechtegrenze und Ausnehmung):** Gegeben: Das Konto der technischen Identität des Connectors, ein
  ausgenommenes Konto und ein Provisionierungsauftrag, dessen Abgleichsmerkmal das ausgenommene trifft. Wenn: sie
  zugeordnet werden sollen bzw. der Auftrag läuft. Dann: werden die Zuordnungen abgewiesen, der Auftrag endet im
  dauerhaften Fehlerstatus ohne Wirkung im Ziel, und es entsteht kein zweites Konto.
- **Negative (Mandant):** Gegeben: Ein Ziel des Mandanten B. Wenn: ein in A berechtigter Principal seine
  Bestandsaufnahme anfordert oder liest. Dann: verhält sich das Ziel wie ein nicht vorhandenes (LH-FA-36).
- **Negative (Einstufung):** Gegeben: Das Konto der technischen Identität, ein ausgenommenes Konto und je eines, das
  allein eine Identität in `PLANNED` bzw. `DELETED` trifft. Wenn: die Bestandsaufnahme läuft und jedes zugeordnet werden
  soll. Dann: sind sie als technische Identität, ausgenommen und nicht zuordenbar eingestuft, und jede Zuordnung wird
  abgewiesen.
- **Boundary (Aufbewahrung):** Gegeben: Zwei Bestandsaufnahmen desselben Ziels, eine befristete Ausnehmung und ein nach
  dem Stand einer Sicherung ausgenommenes Konto. Wenn: die zweite abgeschlossen ist, die Frist endet und die
  Datenhaltung wiederhergestellt wird. Dann: gibt es nur den jüngsten Bericht, die Begründung der beendeten Ausnehmung
  ist entfernt, und die nach der Sicherung angelegte Ausnehmung gilt weiter.

**Out-of-Scope:** Das automatische Deaktivieren oder Löschen verwaister Konten; das Ableiten von Rollen aus
vorgefundenen Mitgliedschaften; das Anlegen von Identitäten aus Konten eines Ziels; verwaiste Konten in
Rezertifizierung und Funktionstrennung.

---

#### LH-FA-64 — Fehlerhafte Vermerke der Ablage

**Beschreibung:** Verhindern fehlerhafte dauerhafte Vermerke der Ablage (LH-FA-02) die Initialisierung, macht ein
Werkzeug des Betreibers das System wieder startfähig. Kein Schutz entfällt dabei ohne Audit und Bestätigung.

- a) Fehlerhafter Vermerk: Das ist ein Sperrvermerk, eine Sperre nach dem Entknüpfen, ein zurückgehaltener Wert, soweit
  die Ablage ihn führt (LH-FA-45 i), j), l)), oder eine Ausnehmung (LH-FA-46 b)), deren Eintrag in der Ablage ungültig
  ist oder einem anderen Eintrag oder der Datenhaltung so widerspricht, dass die Regeln für das Anwenden nach einem
  Restore nicht bestimmen, was gilt. Solange einer besteht, scheitert die Initialisierung. Ein Ausfall der Ablage oder
  der Schlüsselverwaltung und ein fehlender Schlüssel machen keinen Vermerk fehlerhaft; das Werkzeug meldet sie.
- b) Anzeigen: Das Werkzeug läuft ohne gelungene Initialisierung. Es nennt jeden fehlerhaften Vermerk mit Mandant, Art,
  Kennung und Grund und, soweit feststellbar, Quelle bzw. Ziel und den gültigen Ständen mit Herkunft, Zeitpunkt und
  Wirkung, und ändert dabei nichts. Anzeige, Protokoll und Fehlermeldungen enthalten weder Personendaten noch externe
  Kennungen noch daraus gebildete Werte (LH-RB-12).
- c) Übergabe: Je Aufruf behandelt der Betreiber einen angezeigten Vermerk. *Berichtigen* bestimmt einen der angezeigten
  gültigen Stände als geltend, *Beenden* hebt den Vermerk auf; eigenen Inhalt nimmt das Werkzeug nicht an. Er nennt den
  Mandanten und als Begründung einen Verweis auf seine Entscheidung, ohne Personendaten. Fehlt etwas davon, ist der
  Vermerk nicht fehlerhaft oder hat sich sein Stand seit der Anzeige geändert, wird der Aufruf ohne Änderung abgewiesen;
  die Abweisung nennt allein das Protokoll des Werkzeugs.
- d) Wirkung und Nachweis: Die Übergabe wird der Ablage angehängt, der fehlerhafte Eintrag bleibt unverändert. Sie wirkt
  mit der nächsten Initialisierung und erst, wenn das Audit des Mandanten sie mit dem Auslöser „Betreiber“, Art und
  Kennung des Vermerks, Handlung und Begründung erfasst hat, nach einem Restore ebenso. Kein Principal und keine
  Erlaubnis der Policy bewirkt sie (LH-FA-36 a)). Der Betreiber sichert den Zugang zum Werkzeug ab und hält fest, wer
  gehandelt hat; die Betreiberanleitung beschreibt beides.
- e) Schutz bis zur Bestätigung: Nach jeder Übergabe gilt im Mandanten bis zur Bestätigung nach f): Betrifft sie eine
  führende Quelle, wendet kein Lauf einer Quelle etwas an, wie bei einem nicht prüfbaren Vermerk (LH-FA-45 i)). Betrifft
  sie eine Ausnehmung, gilt die automatische Erstübernahme in jedem Ziel als ausgeschaltet (LH-FA-05 j)), und kein Konto
  wird zugeordnet (LH-FA-46 b)). Entzüge laufen weiter. Solange das gilt, meldet das Framework es.
- f) Bestätigung: Ein Security Officer beendet die Folgen nach e) je Vermerk unter den Bedingungen nach LH-FA-55 h),
  nicht für einen Vermerk zu einer Identität seiner Person (LH-FA-06 k)). Lässt sich nicht feststellen, ob der Vermerk
  eine solche betrifft, bestätigen zwei Security Officer verschiedener Personen. Vorher zeigt das System die Angaben
  nach b) und welcher Schutz danach fehlt. Ein Konto lässt sich vorher neu ausnehmen und ein zurückgehaltener Wert
  setzen; nach einem beendeten Sperrvermerk oder einer beendeten Sperre kann ein späterer Lauf die Identität wieder
  anlegen oder verknüpfen. Bestätigung und Abweisung sind auditiert; geht die Bestätigung bei einem Restore verloren,
  ist sie neu nötig.
- g) Andere Wege: Einträge der Ablage von Hand anzuhängen, zu ändern oder zu entfernen, ist kein zulässiger Weg. Lässt
  sich der Mandant eines Eintrags nicht feststellen, bleibt allein das Einspielen einer Sicherung der Ablage; die
  Betreiberanleitung beschreibt es und nennt, dass spätere Einträge, auch Löschungen und Einschränkungen, dabei verloren
  gehen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine ungültige Ausnehmung des Kontos K ohne gültigen Stand, eingeschaltete Erstübernahme und
  eine Identität, deren Abgleichsmerkmal K trifft. Wenn: der Betreiber sie beendet und initialisiert, ein Auftrag zu der
  Identität läuft, K neu ausgenommen und danach bestätigt wird. Dann: ist K zu keinem Zeitpunkt übernommen oder
  zugeordnet, es entsteht kein zweites Konto, bis zur Bestätigung meldet das Framework die Folgen nach e), vor ihr zeigt
  das System die Angaben nach f), der fehlerhafte Eintrag steht unverändert in der Ablage, und Übergabe und Bestätigung
  stehen im Audit.
- **Boundary (Berichtigen):** Gegeben: Zu einer Ausnehmung führt die Datenhaltung einen gültigen befristeten Stand und
  die Ablage einen späteren ungültigen Eintrag. Wenn: der Betreiber den befristeten als geltend bestimmt, initialisiert
  und die Frist vor der Bestätigung abläuft. Dann: gilt die Ausnehmung bis zu ihrer Frist, und das Konto wird bis zur
  Bestätigung weder übernommen noch zugeordnet. Gegenprobe: Eine Umsetzung, die nach dem Berichtigen nichts zurückhält,
  lässt den Nachweis fehlschlagen.
- **Boundary (führende Quelle):** Gegeben: Je in einem Lauf ein beendeter Sperrvermerk, eine beendete Sperre und ein
  beendeter zurückgehaltener Wert, dessen Person an den Läufen danach nicht beteiligt ist (LH-FA-45 l)); die Quelle
  liefert den betroffenen Datensatz. Wenn: vor und nach der Bestätigung je ein Lauf der Quelle erfolgt. Dann: wendet der
  erste nichts an und nennt den Grund, und erst der zweite legt an, verknüpft bzw. übernimmt den Wert.
- **Boundary (Entzug):** Gegeben: Eine Übergabe vor der Bestätigung und ein verwaltetes Konto im selben Ziel. Wenn:
  dessen Identität gesperrt wird. Dann: wird das Konto deaktiviert.
- **Boundary (mehrere Mandanten):** Gegeben: Je ein fehlerhafter Vermerk in den Mandanten A und B. Wenn: der Betreiber
  anzeigen lässt, den in A beendet und initialisiert, danach den in B. Dann: nennt die Anzeige beide; die erste
  Initialisierung scheitert und nennt B, die zweite gelingt; jede Übergabe steht allein im Audit ihres Mandanten, und
  ihre Folgen gelten allein dort.
- **Boundary (Restore):** Gegeben: Eine Übergabe und ihre Bestätigung nach dem Stand einer Sicherung. Wenn: die
  Datenhaltung zurückgesetzt und initialisiert wird. Dann: gelingt das ohne neue Übergabe, und e) gilt bis zu einer
  neuen Bestätigung.
- **Boundary (kein Fehler):** Gegeben: Gültige Vermerke, die im Verlustfenster entstanden und endeten, und in drei
  weiteren Läufen eine nicht erreichbare Ablage, eine nicht erreichbare Schlüsselverwaltung bzw. ein endgültig fehlender
  Schlüssel. Wenn: nach einem Restore angezeigt und initialisiert wird. Dann: nennt das Werkzeug keinen fehlerhaften
  Vermerk, und in den weiteren Läufen meldet es den Ausfall bzw. den fehlenden Schlüssel.
- **Negative (Übergabe):** Gegeben: Ein fehlerhafter und ein gültiger Vermerk und ein Eintrag, dessen Mandant sich nicht
  feststellen lässt. Wenn: der Betreiber den gültigen oder diesen Eintrag beendet, den fehlerhaften ohne Begründung,
  unter einem anderen Mandanten oder nach einer Änderung seines Stands behandelt oder eigenen Inhalt angibt. Dann: wird
  jeder Aufruf mit einer eindeutigen Fehlerkennung abgewiesen, und die Ablage ist unverändert.
- **Negative (Audit):** Gegeben: Eine Übergabe und eine Datenhaltung, die das Audit-Ereignis nicht annimmt. Wenn:
  initialisiert wird. Dann: scheitert die Initialisierung, und die Übergabe hat keine Wirkung.
- **Negative (Bestätigung):** Gegeben: Ein beendeter Vermerk zu einer Identität der Person von S1 und einer, dessen
  Person sich nicht feststellen lässt. Wenn: den ersten ein Principal ohne die Systemrolle, ein Security Officer ohne
  Erlaubnis der Policy, einer eines anderen Mandanten und S1 bestätigen und den zweiten S1 allein, auch über einen
  zweiten Principal. Dann: wird keiner bestätigt, jeder abgewiesene Versuch ist mit einer eindeutigen Fehlerkennung
  auditiert, und e) gilt weiter.
- **Negative (Offenlegung):** Gegeben: Fehlerhafte Vermerke, deren Einträge synthetische Personendaten, externe
  Kennungen und daraus gebildete Werte tragen. Wenn: ein Payload-Scanner Anzeige, Protokoll, Fehlermeldungen und Audit
  prüft. Dann: findet er nichts davon.

**Out-of-Scope:** Fehlerhafte Einträge des Löschprotokolls, des Einschränkungsprotokolls und der Nachweise über Policy-,
Vertrauens- und Sperrstände (LH-FA-02); Grund: Ihr Beenden könnte Gelöschtes, Rechte oder Vertrauen wiederherstellen,
dafür bleibt die Sicherung der Ablage. Ebenso die Prüfung, ob der vom Betreiber als geltend bestimmte Stand der richtige
ist, das Reparieren der Datenbank der Ablage und das Ändern gültiger Vermerke mit dem Werkzeug.

---

#### LH-FA-47 — Organisationsstruktur und Vorgesetzte

**Beschreibung:** Je Mandant bilden [Organisationseinheiten](#glossar-organisationseinheit) Bäume; Identitäten gehören
einer Einheit an und haben eine [Vorgesetzte](#glossar-vorgesetzte), die für den Rollenkatalog zur Genehmigenden werden
kann.

- a) Eine Organisationseinheit ist ein Objekt eines Framework-Typs (LH-FA-01) in genau einem Mandanten, mit Name und
  optional einer übergeordneten Einheit desselben Mandanten; die Einheiten bilden Bäume ohne Zyklen, auch bei
  gleichzeitigen Änderungen; eine Einheit ohne übergeordnete ist die Wurzel eines Baums, und mehrere sind zulässig. Das
  Löschen ist abgewiesen, solange Identitäten oder Untereinheiten an ihr hängen.
- b) Eine Identität gehört höchstens einer Einheit an und hat höchstens eine Vorgesetzte: eine Identität der Art
  `PERSON` desselben Mandanten, nicht sie selbst, ohne Zyklen. Eine Dienstidentität hat keine eigene Vorgesetzte
  (LH-FA-49 e)). Der Verweis auf die Vorgesetzte hindert das Löschen ihrer Identität nicht (LH-FA-02).
- c) Änderungen an Einheiten, Zugehörigkeit und Vorgesetzten sind berechtigt (Deny-by-default, LH-FA-06) und auditiert,
  nur mit Kennungen. Niemand legt die Vorgesetzte einer Identität der eigenen Person fest, ändert oder entfernt sie
  (LH-FA-06 k)), auch nicht über einen Lauf (LH-FA-45 l)). Wer die Vorgesetzte einer Identität zuletzt gesetzt hat,
  entscheidet über keine Zugriffsanfrage, deren Begünstigter diese Identität ist, auch nicht ein anderer Principal
  derselben Person. Hat er oder ein anderer Principal seiner Person zuvor einer noch nicht ausgeführten solchen Anfrage
  zugestimmt, entfällt diese Zustimmung damit; eine genehmigte Anfrage ist wieder beantragt (auditiert, Auslöser
  „System“, LH-FA-39 c)). Das Entfallen gilt ebenso in den beiden folgenden Fällen. Stammt die Angabe aus einem Lauf
  einer führenden Quelle, gilt das für jeden an dem Lauf Beteiligten (LH-FA-45 l)). Bei einer Dienstidentität gilt es
  für die letzte Benennung der verantwortlichen Identität und für das letzte Setzen der Vorgesetzten dieser Identität.
  Führende Quellen können Zugehörigkeit und Vorgesetzte liefern (LH-FA-45).
- d) Der Rollenkatalog bestimmt je Rolle die Genehmigungsstufen in ihrer Reihenfolge, eine bis drei: je Stufe die
  Vorgesetzte des Begünstigten (eine Zustimmung), die Verantwortlichen der Rolle oder je Rolle benannte Genehmigende (je
  eine oder zwei Zustimmungen); Default ist eine Stufe der Verantwortlichen mit einer Zustimmung. Eine andere Angabe
  wird abgewiesen. Benannte Genehmigende sind Principals, und niemand benennt sich selbst (LH-FA-06 k)). Eine Änderung
  dieser Angabe ist eine Rollenänderung mit Freigabe durch eine zweite Person (LH-FA-38 f)). Die Vorgesetzte entscheidet
  als ein Principal, dem ihre Identität zugeordnet ist (LH-FA-24), nur wenn die Policy es ihm ausdrücklich erlaubt
  (LH-FA-06 i)), ihre Identität `ACTIVE` ist und die [Vier-Augen-Regel](#glossar-vier-augen-regel) hält (LH-FA-39 c)).
  Maßgeblich ist die Vorgesetzte zum Zeitpunkt der Entscheidung.
- e) Verlangt eine Stufe die Vorgesetzte und hat der Begünstigte keine wirksame, wird der Antrag abgewiesen. Fällt sie
  während einer offenen Anfrage weg, bleibt die Anfrage offen und kann verfallen (LH-FA-39 e)). Ist die Vorgesetzte
  ausgetreten, `DELETED` oder gelöscht, gilt die Identität als ohne wirksame Vorgesetzte und wird so ausgewiesen. Nach
  einer Rückkehr bleibt das so, bis das Verhältnis bestätigt ist (LH-FA-32).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Baum aus zwei Einheiten, eine Identität I mit Vorgesetzter V und eine Rolle, die die
  Vorgesetzte verlangt; die Policy erlaubt V das Genehmigen. Wenn: die Zuweisung für I beantragt wird und V zustimmt.
  Dann: ist die Anfrage ausgeführt, und Einheit, Vorgesetzte, Antrag und Genehmigung sind im Audit nachvollziehbar.
- **Boundary (dieselbe Person in zwei Stufen):** Gegeben: Eine Rolle mit den Stufen Vorgesetzte und Verantwortliche, ein
  Principal, der beides ist, und ein zweiter Verantwortlicher. Wenn: der erste in beiden Stufen und danach der zweite
  zustimmt. Dann: zählt der erste nur in der ersten Stufe, und erst mit der Zustimmung des zweiten ist die Anfrage
  genehmigt.
- **Boundary (Wechsel und Wegfall):** Gegeben: Eine offene Anfrage, die die Vorgesetzte verlangt. Wenn: die Vorgesetzte
  wechselt, bzw. die Vorgesetzte austritt. Dann: entscheidet im ersten Fall nur noch die neue; im zweiten bleibt die
  Anfrage offen bis zur Neubesetzung oder zum Verfall, und I ist als ohne wirksame Vorgesetzte ausgewiesen.
- **Boundary (Löschen):** Gegeben: Eine Einheit mit einer Untereinheit und eine Identität, die Vorgesetzte ist. Wenn:
  die Einheit und danach, nach Entfernen der Untereinheit, erneut gelöscht und die Identität gelöscht wird. Dann: wird
  das erste Löschen abgewiesen und das zweite ausgeführt; die gelöschte Identität ist keine Vorgesetzte mehr.
- **Negative (Zyklen und Mandant):** Gegeben: Änderungen, die eine Einheit unter ihre Untereinheit, eine Identität sich
  selbst oder ihre Untergebene zur Vorgesetzten setzen (auch zwei gleichzeitige, die nur zusammen einen Zyklus
  ergeben), und ein Verweis auf eine Einheit oder Identität eines anderen Mandanten. Wenn: sie angefordert werden. Dann:
  wird abgewiesen, was einen Zyklus ergäbe, und der fremde Verweis wie ein nicht vorhandenes Ziel.
- **Negative (Entscheidung):** Gegeben: Eine beantragte Anfrage, die die Vorgesetzte verlangt. Wenn: die Vorgesetzte
  ohne Erlaubnis der Policy, eine frühere Vorgesetzte, die Vorgesetzte als Antragstellerin, ein Verantwortlicher der
  Rolle oder eine Vorgesetzte, deren Identität nicht `ACTIVE` ist, zustimmt. Dann: wird jede Entscheidung mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und ist auditiert.
- **Negative (eigene Vorgesetzte und Berechtigung):** Gegeben: Ein zur Organisationspflege berechtigter Principal und
  einer ohne Berechtigung. Wenn: der erste die eigene Vorgesetzte ändert, der zweite eine Einheit oder Vorgesetzte
  ändert oder ein Antrag für eine Identität ohne wirksame Vorgesetzte auf eine Rolle gestellt wird, die sie verlangt.
  Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung ohne Änderung abgewiesen.

- **Negative (Vorgesetzte selbst gesetzt):** Gegeben: Principal A hat die Vorgesetzte von I gesetzt; bei J stammt sie
  aus einem Lauf, den B angefordert und C freigegeben hat, aus einer Quelle, deren Konfiguration D geändert hat; A, B, C
  und D sind für die Rolle verantwortlich und haben die Erlaubnis der Policy. Wenn: A oder ein anderer Principal seiner
  Person über eine Anfrage für I und B, C oder D über eine für J entscheidet. Dann: wird jede Entscheidung mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert.
- **Boundary (mehrere Bäume):** Gegeben: Zwei Einheiten ohne übergeordnete mit je einer Untereinheit. Wenn: sie angelegt
  werden und danach eine Wurzel unter die andere gehängt wird. Dann: ist beides zulässig.
- **Negative (Zustimmung vor dem Setzen):** Gegeben: Eine Rolle mit den Stufen Verantwortliche und Vorgesetzte und A,
  verantwortlich und zur Organisationspflege berechtigt. Wenn: A einer Anfrage für I zustimmt, danach M als Vorgesetzte
  von I setzt und M zustimmt. Dann: ist die Anfrage nicht genehmigt, und die Zustimmung von A ist entfallen und
  auditiert.

**Out-of-Scope:** Eskalation an höhere Ebenen; Rezertifizierung durch Vorgesetzte (Prüfende bleiben benannt, LH-FA-42);
automatische Rollen aus der Einheit außerhalb des Regelkatalogs; mehrere Einheiten je Identität; eine eigene Funktion
zur delegierten Verwaltung nach Teilbaum (Rechte aus Beziehungen regelt LH-FA-50).

---

#### LH-FA-48 — Vorab datierter Eintritt und Austritt

**Beschreibung:** Eintritt, Austritt und Wiedereintritt einer Identität lassen sich vorab datieren; das Framework führt
sie zum Datum aus (LH-FA-32).

- a) Eine Identität hat optional ein Eintrittsdatum und ein Austrittsdatum (Kalendertage, in derselben Zeitzone wie das
  Rückkehrdatum, LH-FA-32).
- b) Eine neue Identität mit künftigem Eintrittsdatum ist `PLANNED`: Sie hat in keinem Ziel ein Konto. Zuweisungen und
  Zugriffsanfragen sind möglich und wirken ab dem Eintritt; die Funktionstrennung (LH-FA-40) gilt schon dann. Zu Beginn
  des Eintrittstags wird sie `ACTIVE` (Auslöser „System“). Ohne Eintrittsdatum bleibt eine neue Identität `ACTIVE`.
  Eine Identität, die schon `ACTIVE` war, erhält kein künftiges Eintrittsdatum; ihr Wiedereintritt wird nach f) datiert.
- c) Das Austrittsdatum ist der letzte Tag: Zu Beginn des Folgetags wird die Identität `DISABLED` mit `LEFT` mit allen
  Folgen (LH-FA-32). Steht sie dann unter `SECURITY_HOLD`, geschieht das nicht selbsttätig: Der Austritt wird als fällig
  ausgewiesen, und den Wechsel nimmt der [Security Officer](#glossar-security-officer) unter den bestehenden Bedingungen
  vor. Die Sperre ist auch dann noch zulässig, wenn der Austritt schon fällig, aber nicht vollzogen ist, und hat
  dieselbe Folge. Hebt er die Sperre bei fälligem Austritt auf, wird die Identität nicht `ACTIVE`, sondern wechselt nach
  `LEFT`. Wer unter `TEMPORARY_ABSENCE` steht, wechselt mit dem Fälligwerden nach `LEFT`; fallen Rückkehr und Austritt
  auf denselben Beginn, gilt der Austritt.
- d) Die Daten sind bis zum Wirksamwerden änderbar und entfernbar. Setzen, Ändern und Entfernen sind auditiert und
  brauchen dieselbe Berechtigung wie der Übergang, den das Datum auslöst (Deny-by-default, LH-FA-06). Ein Datum, dessen
  Wirkungszeitpunkt erreicht ist, ist sofort fällig; das Entfernen des Eintrittsdatums einer `PLANNED`-Identität macht
  sie sofort `ACTIVE`. Ein Austrittsdatum vor dem Eintrittsdatum wird abgewiesen. Mit der Reaktivierung einer
  ausgetretenen Identität entfällt ihr Austrittsdatum; ein Austritt vor dem Datum auf anderem Weg lässt es entfallen.
  Niemand setzt, ändert oder entfernt ein Eintritts-, Austritts- oder Wiedereintrittsdatum einer Identität der eigenen
  Person (LH-FA-06 k)). Ein fälliges, noch nicht vollzogenes Austrittsdatum (c)) ändert oder entfernt nur der [Security
  Officer](#glossar-security-officer), dem die Policy das ausdrücklich erlaubt, als entscheidende Handlung (LH-FA-06
  j)); ein Lauf einer führenden Quelle ändert und entfernt es nicht und weist den Fall aus.
- e) Die zeitgesteuerten Übergänge sind idempotent und auditiert, werden nach einem Ausfall nachgeholt und ruhen,
  solange der Mandant gesperrt ist (LH-FA-37). Sind beim Nachholen Eintritt und Austritt fällig, entsteht in keinem Ziel
  ein Konto. Werden während eines Ausfalls der Ablauf der Löschfrist und ein Wiedereintritt fällig, werden sie in der
  Reihenfolge ihrer Fälligkeit nachgeholt. Nach einem Restore (LH-QA-08), den der Betreiber bei der Initialisierung
  angibt (LH-FA-09), führt das Framework die zeitgesteuerten Übergänge, die eine Identität aktivieren (Rückkehr,
  Eintritt, Wiedereintritt) oder löschen, erst 24 Stunden nach dessen Abschluss aus; Austritte laufen sofort. Das
  Anwenden des Einschränkungsprotokolls (LH-FA-55 d)) geht den zeitgesteuerten Übergängen voran; ein aktivierender
  Übergang, dessen Voraussetzung ein angewendeter Eintrag aufhebt, entfällt.
- f) Eine Identität in `DISABLED` mit `LEFT` oder in `DELETED` kann ein künftiges Wiedereintrittsdatum erhalten. Setzen,
  Ändern und Entfernen sind bis zum Wirksamwerden möglich, auditiert und brauchen dieselbe Berechtigung wie die
  Reaktivierung. Ein nicht künftiges Datum und ein Datum für eine Identität in einem anderen Zustand werden abgewiesen.
  Zu Beginn des Tages wird die Identität reaktiviert (Auslöser „System“; zum Zustand danach LH-FA-32). Bis dahin ändern
  sich Zustand, Konten, Zuordnungen und Löschfrist durch das Datum nicht: Die Frist läuft weiter; vor ihrem Ablauf
  werden dieselben Konten reaktiviert, danach entstehen neue, und entzogene Zuordnungen werden nicht wiederhergestellt.
  Eine Reaktivierung vor dem Datum lässt es entfallen. Eine führende Quelle setzt das Datum nicht: Liefert sie für eine
  solche Identität, die schon `ACTIVE` war, ein künftiges Eintrittsdatum, übernimmt der Lauf es nicht und weist den Fall
  aus. Ebenso übernimmt ein Lauf kein Austrittsdatum, dessen Wirkungszeitpunkt vor der letzten Reaktivierung der
  Identität liegt, und weist es aus.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine neue Identität mit Eintritts- und Austrittsdatum in der Zukunft und eine Zuweisung.
  Wenn: die Uhr den Eintrittstag und danach den Tag nach dem Austrittsdatum erreicht. Dann: gibt es vor dem Eintritt
  kein Konto und keinen Provisionierungsauftrag; zu Beginn des Eintrittstags ist die Identität `ACTIVE` und
  provisioniert, am Austrittstag noch aktiv und zu Beginn des Folgetags `DISABLED` mit `LEFT`, beides mit dem Auslöser
  „System“.
- **Boundary (Daten):** Gegeben: Eine Identität mit Eintritt und Austritt am selben Tag, und eine, deren Daten vor dem
  Wirksamwerden geändert und entfernt werden. Wenn: die Daten übernommen werden und wirken. Dann: wird der gleiche Tag
  akzeptiert, und es gilt jeweils der letzte Stand.
- **Boundary (Ausfall):** Gegeben: Eintritt und Austritt einer `PLANNED`-Identität werden während eines Ausfalls fällig.
  Wenn: das Framework wieder läuft, auch wiederholt. Dann: ist die Identität genau einmal `DISABLED` mit `LEFT`, und es
  entsteht kein Konto.
- **Boundary (Sicherheitssperre):** Gegeben: Eine Identität unter `SECURITY_HOLD` mit fälligem Austrittsdatum. Wenn: der
  zeitgesteuerte Übergang läuft und danach der Security Officer, der die Sperre nicht ausgelöst hat, sie aufhebt. Dann:
  bleibt sie bis dahin gesperrt und als fällig ausgewiesen, und mit dem Aufheben ist sie `DISABLED` mit `LEFT`, ohne
  dass ein Konto aktiv wird.
- **Negative (Funktionstrennung und Zustand):** Gegeben: Eine `PLANNED`-Identität mit der Rolle R1, eine mit R1
  unverträgliche Rolle R2 und eine aktive Identität. Wenn: R2 zugewiesen, die `PLANNED`-Identität mit
  `TEMPORARY_ABSENCE` deaktiviert, ein Austrittsdatum vor dem Eintrittsdatum oder der aktiven Identität ein künftiges
  Eintrittsdatum gesetzt wird. Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung ohne Änderung abgewiesen.
- **Negative (Berechtigung):** Gegeben: Ein Principal, der Identitäten pflegen, aber nicht deaktivieren darf. Wenn: er
  ein Austrittsdatum setzt, ändert oder entfernt, auch eines in der Vergangenheit. Dann: wird er mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Änderung abgewiesen, und der Versuch ist auditiert.

- **Boundary (Wiedereintritt):** Gegeben: Zwei ausgetretene Identitäten mit Wiedereintrittsdatum, bei der einen vor, bei
  der anderen nach dem Ablauf der Löschfrist. Wenn: die Uhr die Daten erreicht. Dann: sind beide mit dem Auslöser
  „System“ reaktiviert, die erste mit denselben Konten, die zweite nach der Löschung mit neuen, und keine hat die früher
  entzogenen Zuordnungen.
- **Boundary (altes Austrittsdatum):** Gegeben: Eine wieder eingetretene Identität, für die die Quelle noch das
  Austrittsdatum aus der Zeit vor dem Wiedereintritt liefert. Wenn: ein Lauf stattfindet. Dann: bleibt die Identität
  `ACTIVE`, das Datum wird nicht übernommen, und der Bericht weist den Fall aus.
- **Negative (Wiedereintritt):** Gegeben: Identitäten in `ACTIVE`, `PLANNED`, `TEMPORARY_ABSENCE` und `SECURITY_HOLD`,
  eine ausgetretene und eine führende Quelle, die für sie ein künftiges Eintrittsdatum liefert. Wenn: ein
  Wiedereintrittsdatum für die ersten vier, ein nicht künftiges oder eines ohne Berechtigung zur Reaktivierung gesetzt
  wird und der Lauf erfolgt. Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung ohne Änderung abgewiesen; der
  Lauf reaktiviert nicht, setzt kein Datum und weist den Fall aus.
- **Negative (eigene und fällige Daten):** Gegeben: Ein zum Deaktivieren berechtigter Principal, eine von ihm
  verantwortete Dienstidentität und eine Identität unter `SECURITY_HOLD` mit fälligem Austrittsdatum. Wenn: er ein Datum
  der eigenen Identität oder der Dienstidentität ändert oder entfernt, auch über einen zweiten Principal, bzw. als nicht
  dazu Befugter oder ein Lauf das fällige Austrittsdatum entfernt. Dann: bleibt jedes Datum unverändert, die Anfragen
  werden abgewiesen und auditiert, und der Lauf weist den Fall aus.
- **Boundary (Restore):** Gegeben: Eine Sicherung, in der eine ausgetretene Identität ein Wiedereintrittsdatum hat, das
  danach entfernt wurde. Wenn: wiederhergestellt wird, der Tag erreicht ist und ein Berechtigter das Datum innerhalb der
  Frist entfernt. Dann: ist die Identität zu keinem Zeitpunkt reaktiviert.
- **Boundary (Sperre bei fälligem Austritt):** Gegeben: Eine Identität mit fälligem, noch nicht vollzogenem Austritt.
  Wenn: sie unter `SECURITY_HOLD` gestellt wird. Dann: gelingt die Sperre, und der Austritt ist als fällig ausgewiesen.

**Out-of-Scope:** Vorab angelegte deaktivierte Konten vor dem Eintritt; Uhrzeiten.

---

#### LH-FA-49 — Nicht menschliche Identitäten

**Beschreibung:** Neben Identitäten von Personen führt das System
[Dienstidentitäten](#glossar-identitaetsart), jede mit einer verantwortlichen Person.

- a) Jede Identität hat eine Art: `PERSON` (Default) oder `SERVICE`. Sie wird beim Anlegen festgelegt und ist
  unveränderlich.
- b) Eine `SERVICE`-Identität braucht eine verantwortliche Identität der Art `PERSON` desselben Mandanten, die beim
  Benennen `ACTIVE` ist. Der Wechsel ist berechtigt und auditiert; ein Benennen, das einen Funktionstrennungskonflikt
  ohne gültige Ausnahme ergäbe, wird abgewiesen (LH-FA-40 b)). Fällt sie weg (Austritt, `DELETED`, Löschen), wird die
  Dienstidentität als ohne Verantwortliche ausgewiesen und nicht selbsttätig deaktiviert; neue Zuweisungen und
  Verlängerungen werden bis zur Neubesetzung abgewiesen, auch wenn die frühere Verantwortliche zurückkehrt. Der Verweis
  auf die Verantwortliche hindert das Löschen ihrer Identität nicht (LH-FA-02). Solange die Verantwortliche unter
  `SECURITY_HOLD` oder `TEMPORARY_ABSENCE` steht oder ihr Austritt fällig ist, ist die Dienstidentität ebenfalls ohne
  wirksame Verantwortliche, mit denselben Folgen für Zuweisungen und Verlängerungen. Jeder Wegfall wird als Ereignis an
  den [Security Officer](#glossar-security-officer) eskaliert und ist im Bericht abrufbar; eine Zustellung an Personen
  gehört nicht dazu. Eine frühere Verantwortliche gilt für spätere Handlungen nicht mehr als dieselbe Person wie die
  Dienstidentität (LH-FA-06 k)), auch wenn sie deren Zugangsdaten behält.
- c) Ein Principal, dessen Identität `SERVICE` ist, führt keine entscheidende Handlung nach LH-FA-06 j) aus; für die
  signierte Regelpaket-Freigabe gilt LH-FA-14. Eine Dienstidentität und ihre Verantwortliche sind dieselbe Person
  (LH-FA-06 k)): Wer für sie verantwortlich ist, entscheidet über keine Zugriffsanfrage, deren Antragsteller oder
  Begünstigter sie ist, genehmigt für sie keine Ausnahme der Funktionstrennung, gibt keine Änderung einer Rolle frei,
  die sie trägt oder offen angefragt hat, ordnet ihr kein Konto zu und rezertifiziert ihre Zuweisungen nicht; ein
  Principal der Dienstidentität legt die Vorgesetzte ihrer Verantwortlichen nicht fest.
- d) Der Rollenkatalog nennt je Rolle die zulässigen Identitätsarten, mindestens eine; Default ist allein `PERSON`. Eine
  Änderung ist eine Rollenänderung mit Freigabe durch eine zweite Person (LH-FA-38 f)). Eine Zuweisung oder
  Zugriffsanfrage für eine nicht zugelassene Art wird abgewiesen, auch aus dem Regelkatalog.
- e) Eine `SERVICE`-Identität wird nicht beurlaubt (`TEMPORARY_ABSENCE` wird abgewiesen); Eintritts- und Austrittsdatum
  sind zulässig (LH-FA-48). Verlangt eine Rolle die Vorgesetzte (LH-FA-47 d)), ist das bei einer Dienstidentität die
  Vorgesetzte ihrer verantwortlichen Identität.
- f) Funktionstrennung, Rezertifizierung und Berichte gelten auch für Dienstidentitäten; die Funktionstrennung je Person
  (LH-FA-40 a)). Die Berichte nennen Art und Verantwortliche und die Person nach LH-FA-43 e).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine Rolle, die `SERVICE` zulässt und die Vorgesetzte verlangt, und eine Dienstidentität mit
  verantwortlicher Person V, deren Vorgesetzte W ist, der die Policy das Genehmigen erlaubt. Wenn: ein anderer Principal
  die Zuweisung beantragt und W zustimmt. Dann: ist die Zuweisung ausgeführt, und der Berechtigungsbericht nennt Art und
  Verantwortliche.
- **Boundary (Wegfall):** Gegeben: Eine Dienstidentität mit Zuweisungen. Wenn: die Verantwortliche austritt, eine neue
  Zuweisung verlangt, die Verantwortliche zurückkehrt und danach neu benannt wird. Dann: bleibt die Dienstidentität
  aktiv mit ihren Zuweisungen, ist als ohne Verantwortliche ausgewiesen und an den Security Officer eskaliert; neue
  Zuweisungen werden bis zur Neubenennung abgewiesen und danach angenommen.
- **Negative (Principal mit Dienstidentität):** Gegeben: Ein Principal mit Dienstidentität, dem die Policy alles erlaubt
  und der verantwortlich für eine Rolle und benannter Prüfender werden soll. Wenn: er eine Anfrage genehmigt oder
  ablehnt, rezertifiziert, eine Rollenänderung, eine Rückführung, einen angehaltenen Lauf oder eine Konfiguration einer
  Quelle freigibt, eine ruhende Beziehung bestätigt, eine Ausnahme genehmigt, eine Sicherheitssperre aufhebt oder eine
  Kampagne mit ihm als Prüfendem angelegt wird. Dann: wird jede Anfrage mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung ohne Änderung abgewiesen und auditiert.
- **Negative (Art):** Gegeben: Eine Rolle mit dem Default. Wenn: sie einer Dienstidentität beantragt oder direkt
  zugewiesen, die Art einer Identität geändert, eine Dienstidentität ohne oder mit einer Dienstidentität, einer nicht
  aktiven oder einer fremden Identität als Verantwortlicher angelegt oder beurlaubt wird. Dann: wird jede Anfrage mit
  einer eindeutigen Fehlerkennung ohne Änderung abgewiesen.
- **Negative (eigene Anfrage der Dienstidentität):** Gegeben: Je eine Anfrage, deren Antragstellerin bzw. Begünstigte
  eine Dienstidentität ist, und ihre Verantwortliche, die für die Rolle verantwortlich und Security Officer ist. Wenn:
  sie zustimmt, eine Ausnahme für die Dienstidentität genehmigt, eine Änderung einer von ihr getragenen Rolle freigibt
  oder ihr ein Konto zuordnet. Dann: wird jede Anfrage abgewiesen und auditiert.
- **Negative (nicht wirksame Verantwortliche):** Gegeben: Eine Dienstidentität, deren Verantwortliche je in einem Fall
  unter `SECURITY_HOLD`, unter `TEMPORARY_ABSENCE` oder mit fälligem Austritt ist. Wenn: eine neue Zuweisung oder
  Verlängerung verlangt wird. Dann: wird sie abgewiesen, und der Wegfall ist als Ereignis an den Security Officer
  abrufbar.

**Out-of-Scope:** Zugangsdaten, Schlüssel und deren Rotation; die Anmeldung von Maschinen: Das Framework stellt keine
Zugangsdaten aus und meldet niemanden an, und die Tokens eines Programms prüft es wie die einer Person (LH-FA-24); das
selbsttätige Auffinden von Dienstkonten (die gezielte Suche nach LH-FA-46 a) zu vorhandenen Dienstidentitäten gehört
nicht dazu). Rechte eines Programms in Keycloak regelt LH-FA-25 f).

---

#### LH-FA-50 — Berechtigungsmodell

**Beschreibung:** Das Framework entscheidet selbst, wer was darf: Es liefert eine Umsetzung der
[Policy](#glossar-policy), die aus dem [Berechtigungsmodell](#glossar-berechtigungsmodell) eines Mandanten über Rollen,
Beziehungen und Bedingungen entscheidet.

- a) Die ausgelieferte Umsetzung läuft im Prozess der Anwendung, ohne eigenen Dienst und ohne zweiten Datenbestand. Die
  Policy bleibt ein Port (LH-FA-21); eine Anwendung kann eine eigene Umsetzung schreiben und ihre Konformität mit dem
  Testkit nachweisen. Der Vertrag des Ports verlangt von jeder Umsetzung: Ohne zutreffende Erlaubnis wird verweigert,
  ebenso bei nicht auswertbarer oder nicht erreichbarer Policy (g)), keine Zwischenspeicherung verzögert einen Entzug
  (f), ausgenommen allein die Verwendung einer ausgestellten externen Entscheidung durch den Enforcement Point nach
  LH-FA-61 b)), die Mandanten bleiben getrennt (i)), eine Identität, die im Mandanten nicht vorhanden oder nicht
  `ACTIVE` ist oder deren Austritt fällig ist, wird verweigert (d)), und die Bedingung nach LH-FA-06 j) gilt. Alle
  weiteren Festlegungen dieser Anforderung und LH-FA-51 gelten für die ausgelieferte Umsetzung; dass zeitgesteuerte
  Übergänge, die Hintergrundverarbeitung nach freigegebenen Regeln, die Rückführung bei Entzügen, das Anwenden des
  Einschränkungsprotokolls (LH-FA-55 d)), die Schutzoperation (LH-FA-61 k)) und der Notfallentzug (LH-FA-57 h)) keine
  eigene Erlaubnis der Policy brauchen (g), mit den dort genannten Grenzen), gilt bei jeder Umsetzung. Der Zustand der
  dynamischen Policy (LH-FA-58 bis LH-FA-61) — Quellenregister, Signalstände, Entscheidungsregister, Abhängigkeitsindex
  und der Stand der Ereignisverarbeitung — liegt in der Datenhaltung der Installation, die die Anwendung über die
  Persistenz-Ports bindet, je Mandant getrennt nach LH-FA-36. Die ausgelieferte Umsetzung bleibt auch damit ohne eigenen
  Dienst und ohne zweiten Datenbestand. Außerhalb der Datenhaltung steht allein der Nachweis für den Wiederanlauf, in
  der bestehenden Ablage nach LH-FA-02. Das Entscheidungsregister ist kein Rechtespeicher: Es führt ausgestellte
  Entscheidungen zur Invalidierung und Nachverfolgung; keine Entscheidung wird aus ihm beantwortet, und Rechte entstehen
  weiter allein nach b). Die generische Zugriffsentscheidung wertet ohne IAM-Fachsemantik aus (LH-FA-58 a)); diese
  Anforderung, ihre Abfragen und Ausnahmen und ihre Sicherheitszusagen gelten in der IAM-Komposition unverändert.
- b) Rechte entstehen allein aus:
  1. den Berechtigungen zugewiesener Rollen (LH-FA-38, LH-FA-41); eine Zuweisung zählt nur innerhalb ihrer Gültigkeit,
     auch wenn ein zeitgesteuerter Übergang noch nicht gelaufen ist, und allein auf diesem Weg, nicht als Beziehung;
  2. Beziehungen des Objektmodells (LH-FA-02), auch über mehrere Stufen vererbt (etwa Mitgliedschaft in einer Gruppe
     oder Eigentum an einer übergeordneten Einheit); dazu zählen die Verantwortung für eine Rolle (über die dem
     verantwortlichen Principal zugeordnete Identität, LH-FA-24) und für eine Dienstidentität, das
     Vorgesetztenverhältnis und die Benennung als Prüfender; aus ruhenden Beziehungen (LH-FA-32) folgt keine Erlaubnis;
  3. Bedingungen über Attribute des Handelnden, des Objekts und des Aufrufs (auch die Zeit, die Berechtigungen und die
     verifizierten Merkmale des Sicherheitskontexts nach LH-FA-56 e)) in der deklarativen Ausdruckssprache, ohne Skripte
     (LH-QA-01); für pseudonymisierte Attribute gelten die Grenzen nach LH-FA-33.

  Rechte nach 2. und 3. sind [abgeleitete Rechte](#glossar-abgeleitetes-recht). Welche Aktionen auf welchen Objekten und
  Attributen daraus folgen, legt das Modell fest, auch je geschütztem Attribut, ob es ausgeblendet oder der Abruf
  verweigert wird (LH-FA-06). Eine Berechtigung, die das Modell nicht nennt, erlaubt nichts.
- c) Ein ausdrückliches Verbot geht jeder Erlaubnis vor. Ohne zutreffende Erlaubnis wird verweigert. Fehlt ein Wert, den
  eine Bedingung braucht, gilt ein Verbot als zutreffend und eine Erlaubnis als nicht zutreffend. Was andere
  Anforderungen verlangen (etwa die [Vier-Augen-Regel](#glossar-vier-augen-regel), LH-FA-06 j), die Rechtegrenze und die
  Mandantentrennung), gilt zusätzlich; keine Erlaubnis des Modells hebt es auf, und kein Modell verleiht die Systemrolle
  `security-officer` (LH-FA-38 g)).
- d) Rechte nach b) 1 und 2 hat der Handelnde nur über die Identität, die ihm das Framework zuordnet (LH-FA-24); ist ihm
  keine zugeordnet, bleiben allein Bedingungen, die keine Identität voraussetzen. Ist die zugeordnete Identität eine,
  die im Mandanten nicht vorhanden oder nicht `ACTIVE` ist oder deren Austritt fällig ist (LH-FA-48 c)), wird
  verweigert. Berechtigungen aus dem Sicherheitskontext sind nur Eingabe; entschieden wird allein durch das Modell. Das
  gilt ebenso für die Merkmale eines Nachweisprofils (LH-FA-56 e)); kein Nachweisprofil umgeht die Grenzen nach c).
- e) Das Modell gehört je Mandant zum Regelkatalog (LH-FA-12): Es ist versioniert und simulierbar, und jede Änderung ist
  eine privilegierte Regeländerung, die Ersteller und Freigebender mit zugelassenen Schlüsseln unterschreiben (LH-FA-14,
  LH-FA-06 k)). Es enthält erwartete Entscheidungen als Prüffälle; jeder bringt seine Ausgangslage mit und läuft ohne
  produktive Daten. Ein Stand ohne Prüffälle oder mit einem scheiternden wird nicht aktiviert, und der bisher aktive
  bleibt. Die Reihenfolge der Stände vergibt das Framework, wenn es einen Stand erstmals entgegennimmt; eine Angabe im
  Paket zählt nicht, und erneutes Übergeben ändert sie nicht. Aktiviert wird nur ein freigegebener Stand, der in dieser
  Reihenfolge nach jedem bisher aktivierten steht (ein früherer Inhalt wird als neuer Stand erstellt, geprüft und
  freigegeben). Das Aktivieren eines solchen Stands braucht nie eine Erlaubnis der Policy, auch nicht beim Modell der
  Installation (j)) ebenso wenig die Übergabe eines außerhalb erstellten Stands dafür; es ist auditiert. Nicht zugesagt
  ist ein Schutz der Aktivierung über die Freigabe durch zwei Personen mit zugelassenen Schlüsseln hinaus. Ein noch
  nicht übergebener Stand gilt mit der Übergabe als neu, auch wenn er früher unterschrieben wurde oder ein Restore seine
  Übergabe verloren hat. Solange kein Modell aktiv ist, wird alles verweigert, worüber die Policy im Mandanten
  entscheidet; auch das Erstellen und Prüfen eines Modells braucht dann keine Erlaubnis der Policy. Einen Startweg, der
  Rechte zuteilt, hat das Framework nicht; das erste Modell kann Rechte an Berechtigungen des Sicherheitskontexts
  knüpfen.
- f) Eine Änderung an Rolle, Zuweisung, Beziehung, Attribut, Zustand einer Identität oder Modell wirkt auf jede
  Entscheidung, die nach ihrem Wirksamwerden beginnt, in jeder Instanz; keine Zwischenspeicherung verzögert einen
  Entzug. Ausgenommen ist allein die Verwendung einer ausgestellten [externen
  Entscheidung](#glossar-externe-entscheidung) durch den Enforcement Point für einen bereits eröffneten Zugriff, bis die
  Invalidierung bei ihm wirksam ist, spätestens bis zu ihrer Gültigkeitsgrenze (LH-FA-61 b), c)). Für eine Bedingung auf
  einem berechneten Attribut (LH-FA-03) gilt das erst ab dem Abschluss der Neuberechnung; bis dahin sieht sie den
  bisherigen Wert. Für eine externe Entscheidung gilt ein solches Attribut, dessen Neuberechnung aussteht, als veraltet
  (LH-FA-59 b)).
- g) Die Auswertung ist durch dokumentierte, versionierte Grenzen für Tiefe und Aufwand begrenzt (LH-QA-14) und endet
  auch bei Zyklen in Beziehungen; ein Zyklus allein erlaubt und verweigert nichts. Die deterministischen Grenzen wirken
  in jeder Komposition gleich (LH-FA-15). Wird eine Grenze überschritten oder ist die Policy nicht auswertbar bzw. nicht
  erreichbar, wird verweigert, auch wenn schon eine Erlaubnis gefunden war, mit einer eigenen Fehlerkennung und ohne
  Zustandsänderung; asynchrone Verarbeitung, die die Policy braucht, versucht es erneut. Zeitgesteuerte Übergänge mit
  dem Auslöser „System“ (etwa Eintritt, Rückkehr, Wiedereintritt, Austritt zum Datum, Beginn und Ende einer Zuweisung,
  Ende einer Ausnahme, Ablauf der Löschfrist, automatischer Entzug einer Rezertifizierung, zeitgesteuerter Lauf einer
  führenden Quelle) und ihre Provisionierung brauchen keine eigene Erlaubnis der Policy: Es genügt die Berechtigung, die
  beim Setzen des Datums bzw. beim Anlegen der Zuweisung geprüft wurde, bei einem Lauf die Freigabe der Konfiguration
  mit ihrem Zeitplan. Für die Änderungen eines angeforderten oder freigegebenen Laufs gilt LH-FA-45 c). Sie wirken auch
  ohne zutreffende Erlaubnis und bei nicht auswertbarer Policy; was andere Anforderungen für den Übergang verlangen
  (etwa Sicherheitssperre, Schutzschwellen, Mandantensperre), gilt weiter. Was die Identität danach darf, entscheidet
  die Policy zum Zeitpunkt des Aufrufs. Ebenso braucht die Verarbeitung, mit der das Framework freigegebene Regeln
  ausführt – das Zurückschreiben berechneter Attribute und die Befehle von Prozessen –, keine eigene Erlaubnis der
  Policy; Grundlage ist die Freigabe des Regelpakets (LH-FA-14), bei Prozessen ebenso (LH-FA-04). Eine Grenze davon sind
  die Merkmale nach LH-FA-05 j): Ein Befehl eines Prozesses ändert ein solches nur, wenn die Policy diesem Prozess das
  ausdrücklich erlaubt; die Erlaubnis gilt dem Prozess, auch in späteren freigegebenen Ständen. Befehle eines Prozesses
  beenden auch Zuweisungen, die ein Prozess desselben Regelpakets unmittelbar angelegt hat, und entfernen Beziehungen,
  die nicht das Framework selbst führt (anders als etwa Zuweisungen, Verantwortungen, das Vorgesetztenverhältnis und die
  Zugehörigkeit zu Organisationseinheiten). Weist ein Prozess eine Rolle zu, die die Identität schon trägt, ist der
  Schritt erledigt, und die bestehende Zuweisung bleibt unverändert. Zuweisungen von Hand oder aus Zugriffsanfragen
  beendet ein Prozess nicht. h) und jede Selbstausschlussregel gelten für diese Verarbeitung weiter: Auch die Personen,
  deren Handlungen die Verarbeitung ausgelöst haben, auch über mehrere Verarbeitungsschritte, gelten für das von ihr
  Bewirkte als Handelnde, und die Verarbeitung weist keiner Identität dieser Personen eine Rolle zu. Sie weist auch
  niemandem eine Rolle zu, die nur durch eine Ausnahme der Funktionstrennung zulässig ist, die eine dieser Personen
  genehmigt hat (LH-FA-40 c)). Eine Zugriffsanfrage für eine solche Identität darf sie anlegen, wenn die Rolle eine
  Genehmigung braucht (LH-FA-38 b)). Über eine Zugriffsanfrage, die die Verarbeitung angelegt hat, für wen auch immer,
  entscheidet keine der auslösenden Personen. Nicht als auslösende Person gilt, wer für eine Identität der eigenen
  Person selbst eine Rolle oder einen Zugriff nach LH-FA-52 beantragt hat, für das, was die Verarbeitung allein wegen
  dieser von anderen genehmigten Zuweisung an Identitäten dieser Person bewirkt; die Genehmigenden gelten weiter als
  auslösende. Ebenso gilt nicht als auslösende Person, wer ein Regelpaket unterschrieben oder aktiviert hat, für das,
  was die Verarbeitung allein wegen dessen Aktivierung bewirkt, sofern zwei verschiedene Personen mit Identität es
  unterschrieben haben; über Zugriffsanfragen, die daraus entstehen, entscheidet er weiterhin nicht. Dasselbe gilt für
  Vorlegende und Freigebende einer Änderung der Abbildung oder der Erstübernahme eines Ziels (LH-FA-05 l)), für das, was
  die Verarbeitung allein wegen ihrer Freigabe bewirkt. Ebenso gilt eine Person, deren Handlung an einer Angabe sich
  nicht feststellen lässt, nach der Bestätigung der Angabe (m)) für das, was die Verarbeitung aus den bestätigten Werten
  bewirkt, weder als auslösende Person noch als Handelnde nach h); Vorlegende und Freigebende der Bestätigung gelten
  dafür als auslösende. Das Zusammenwirken solcher Zuweisungen, Aktivierungen, Zieländerungen und Bestätigungen
  untereinander und mit vorhandenen Angaben hebt keine dieser Ausnahmen auf, und das Ergebnis hängt, außer in den unten
  nicht zugesagten Fällen, nicht davon ab, wann verarbeitet wird; wer genehmigt hat, gilt weiter als auslösende Person.
  Wer allein ein Hindernis beseitigt, an dem ein früherer Schritt einer Verarbeitung gescheitert ist oder gescheitert
  wäre, gilt dadurch für die Wirkungen ihrer späteren Schritte nicht als auslösende Person. Auslösend bleibt, wer ein
  Ereignis herbeiführt, auf das die Verarbeitung wartet, und wer etwas ändert, von dem Inhalt oder Weg einer späteren
  Wirkung abhängen, auch über das, was ein früherer Schritt ermittelt oder geschrieben hat. Nicht zugesagt ist, dass die
  Genehmigung ein Recht berücksichtigt, das erst aus einem selbst gepflegten Attribut zusammen mit der genehmigten Rolle
  folgt. Nicht zugesagt ist ferner, dass vom Zeitpunkt der Verarbeitung unabhängig ist, ob zu Lasten der betroffenen
  Person abgewiesen wird oder ein Wert unbestimmt bleibt, wenn ein Prozess auf einen berechneten Wert reagiert, in den
  selbst gesetzte Angaben gemeinsam eingehen, oder eine frühere eigene Änderung nicht auf eigene Vorteile geprüft wurde;
  einen Vorteil, den die Ausnahmen nicht zulassen, gewinnt sie auch dann nicht. Wird nach dem Auslöser außerhalb der
  Verarbeitung etwas geändert oder gelöscht, das sie berücksichtigt, lässt sich manchmal nicht mehr feststellen, was sie
  ohne diese Änderung ergeben hätte. Nicht zugesagt ist dann, dass ein Recht oder eine Beziehung, die sie beenden darf,
  bestehen bleibt: Kommt als nächste Wirkung ein Entzug in Betracht, darf sie entziehen. Kommt keiner in Betracht, darf
  sie ohne weitere Wirkung enden, ebenso, wenn sich nicht feststellen lässt, ob es eine solche Änderung gab. Nicht
  zugesagt ist dann, dass eine spätere Einschränkung derselben Verarbeitung eintritt. Der Entzug und dieses Ende sind
  mit ihrem Grund auditiert. Scheitert eine Regel oder ein Befehl der Verarbeitung allein, weil nach dem Auslöser eine
  Angabe des auslösenden Objekts geändert, erneut gesetzt oder entfernt wurde, hält das einen späteren Entzug einer
  Rolle oder Beziehung nicht auf: Die Verarbeitung läuft dann mit den Angaben beim Auslöser weiter und lässt aus, was
  nicht entzieht. Eine Beziehung legt sie dabei allein an Stelle einer bestehenden an. Das ist mit seinem Grund
  auditiert. Nicht zugesagt ist es, wenn der Entzug von etwas Ausgelassenem abhängt, wenn ihn eigener Programmcode der
  Anwendung ausführt oder solcher davor scheitert, wenn er selbst auch mit den Angaben beim Auslöser unzulässig ist,
  wenn ein anderes Ereignis als die Änderung dieses Objekts die Verarbeitung ausgelöst hat und wenn das auslösende
  Objekt gelöscht ist. Wer eine Verarbeitung auslöst, gewinnt für sich selbst damit ohne die Zustimmung anderer weder
  ein Recht noch eine Rolle noch ein Konto oder eine Zuordnung in einem Ziel, und eine so entstandene Zugriffsanfrage
  genehmigt er nicht. Ein Entzug in einem Ziel (LH-FA-05 p)) scheitert nicht an der Policy: Die dafür nötige Rückführung
  (LH-FA-33) braucht keine Erlaubnis, wirkt auch bei nicht auswertbarer Policy und bleibt auditiert. Ebenso braucht das
  Anwenden des Einschränkungsprotokolls bei der Initialisierung (LH-FA-55 d)) keine eigene Erlaubnis der Policy; es
  genügt die Berechtigung, die bei der Einschränkung geprüft wurde. Ebenso brauchen eine Schutzoperation nach LH-FA-61
  k) und ein Notfallentzug nach LH-FA-57 h) keine Erlaubnis der Policy; beide schränken allein ein, sperren oder beenden
  und heben kein Verbot auf.
- h) Aus welchen Beziehungen und Attributen das aktivierte Modell Rechte ableitet und aus welchen die freigegebenen
  Regeln und Abbildungen Konten und Zuordnungen in Zielen ableiten ([Sollzustand](#glossar-sollzustand)), ist aus ihnen
  erkennbar. Die Änderung einer solchen Beziehung oder eines solchen Attributs ist geschützt: Sie unterliegt der Policy
  und ist auditiert, ohne Attributwerte. Niemand ändert eine solche Beziehung oder ein solches Attribut zu eigenen
  Gunsten, also so, dass eine Identität der eigenen Person (LH-FA-06 k)) ein Recht gewinnt, ein Verbot gegen sie nicht
  mehr zutrifft oder ihr Sollzustand ein Konto oder eine Zuordnung neu verlangt, auch nicht über ein berechnetes
  Attribut und auch nicht durch das Anlegen eines Objekts. Ausgenommen sind allein Rechte am neu angelegten Objekt
  selbst: Gewinnt die handelnde Person oder eine von ihr verantwortete Dienstidentität durch das Anlegen ein Recht an
  einem bestehenden Objekt, wird es abgewiesen. Eine neu angelegte Identität der eigenen Person (auch eine
  Dienstidentität) ist nicht ausgenommen, auch nicht für Attribute und Abgleichsmerkmale, die ihr Rechte oder Konten
  verschaffen. Für Rollen gilt das ebenso: Eine Rollenänderung wird abgewiesen, wenn durch sie eine Identität der Person
  des Vorschlagenden oder des Freigebenden ein Recht gewinnt, ein Verbot gegen sie nicht mehr zutrifft oder ihr
  Sollzustand ein Konto oder eine Zuordnung neu verlangt, und niemand entzieht oder verkürzt eine Zuweisung einer
  Identität der eigenen Person, wenn damit ein Verbot gegen sie nicht mehr zutrifft. Das gilt auch für die Person, die
  einen solchen Entzug, auch eines Zugriffs nach LH-FA-52, allein beantragt und von anderen genehmigen lässt. Für eine
  Änderung eines Zugriffsangebots gilt für Vorschlagende und Freigebende dasselbe wie für eine Rollenänderung. Ein
  solcher Versuch wird abgewiesen und auditiert. Änderungen der Abbildung und der Erstübernahme eines Ziels prüft diese
  Nummer nicht; für sie gilt LH-FA-05 l). Rechte, die ein Zielsystem selbst aus dorthin geschriebenen Attributen
  ableitet, erkennt das Framework nicht. Direkte Rechte an einem einzelnen Objekt sind Beziehungen des Objektmodells;
  eine eigene Rechtetabelle gibt es nicht.
- i) Modell, Rechte und Beziehungen wirken nur im eigenen Mandanten (LH-FA-36). Die Mandantenverwaltung wirkt ohne
  Mandantenkontext (LH-FA-37); kein Modell eines Mandanten erlaubt sie; über sie entscheidet allein das
  Berechtigungsmodell der Installation (j)).
- j) Die Installation hat ein eigenes Berechtigungsmodell, ausschließlich für die Mandantenverwaltung (LH-FA-37) und für
  die Änderung dieses Modells. Für Freigabe, Prüffälle und Aktivierung (e)) und für die Auswertung (c), f), g)) gilt
  dasselbe wie für das Modell eines Mandanten; Rechte entstehen darin allein aus Bedingungen über Sicherheitskontext und
  Aufruf (b) 3.). Solange keines aktiv ist, wird die Mandantenverwaltung verweigert. Es gehört keinem Mandanten; seine
  Änderungen, Aktivierungen und abgewiesenen Versuche stehen im [Audit der Installation](#glossar-audit-installation)
  (LH-FA-06 f)).
- k) Beziehungen und ihr Ziel: Eine Regel über das Anlegen, Ändern oder Entfernen einer Beziehung kann auch das
  Zielobjekt eingrenzen. Eine Erlaubnis dafür nennt das Ziel, notfalls ausdrücklich „jedes“; ein Stand, in dem eine
  solche Erlaubnis dazu nichts sagt, wird nicht aktiviert. Ein Verbot ohne Angabe zum Ziel gilt für jedes.
- l) Abgewiesene Neuberechnung: Weist h) das Zurückschreiben eines berechneten Attributs ab, gilt dessen Wert als
  unbestimmt: Auf seiner Grundlage entsteht weder ein Recht noch ein Konto noch eine Zuordnung, und ein Verbot, das ihn
  liest, trifft zu. Dasselbe gilt für einen Wert, den das Löschen eines anderen Objekts entfernt hat, ohne dass eine
  Neuberechnung gelang (LH-FA-02); eine spätere gelungene Neuberechnung beendet das ebenso wie die Bestätigung. Eine
  berechtigte Person (Deny-by-default, LH-FA-06), die nicht zu den auslösenden gehört (g)), kann den Wert bestätigen,
  den die Regel dann ergibt; er wird damit übernommen, auch wenn eine auslösende Person dadurch etwas gewinnt. Das
  Bestätigen ist eine entscheidende Handlung (LH-FA-06 j)), und h) gilt für die bestätigende Person selbst. Vorher zeigt
  das Framework ihr den Wert; haben sich seine Eingaben seither geändert, wird die Bestätigung abgewiesen. Sie ist ohne
  Attributwerte auditiert, und die unbestimmten Werte sind für Berechtigte abrufbar.
- m) Nicht feststellbarer Auslöser: Lässt sich für eine Angabe nicht feststellen, wessen Handlungen sie bewirkt haben
  (ein Attribut oder das Bestehen eines Objekts, eine Beziehung, ein vorgemerkter Zugriff, die Zuweisungen einer
  Identität, ihre Verknüpfung mit einer führenden Quelle nach LH-FA-45, die Zugriffsangebote einer Beziehungsart nach
  LH-FA-52 oder das Ende des Schutzes eines Merkmals nach LH-FA-05 j)), etwa für Angaben, die schon vor der
  Inbetriebnahme bestanden, oder für Änderungen, deren Urheber mit einem Restore (LH-QA-08) verloren sind, kann jede
  Person auslösend sein (g)). Zwei Personen können diese Angaben gemeinsam bestätigen, je Objekt alle zusammen, bei
  Zugriffsangeboten die einer Beziehungsart, beim Schutz den eines Merkmals: Eine legt die Bestätigung vor, ein Security
  Officer einer anderen Person (LH-FA-06 k)) gibt sie frei. Beide sind berechtigt (Deny-by-default, LH-FA-06) und dürfen
  alles lesen, was das Framework ihnen dafür zeigt; keine ist die Person einer Identität, die das Objekt ist, die an
  einer gezeigten Beziehung oder einem gezeigten vorgemerkten Zugriff beteiligt ist oder die als Verantwortliche eines
  gezeigten Zugriffsangebots benannt ist. Beim Schutz eines Merkmals ist keine die Person einer Identität, die das
  Merkmal trägt. Vorher zeigt das Framework die Angaben, ihre gespeicherte Geschichte und dass ihr früherer Auslöser
  nicht feststellbar ist; haben sie sich seit der Vorlage geändert, wird die Freigabe abgewiesen. Mit der Freigabe
  gelten Vorlegende und Freigebende für die bestätigten Werte als auslösende Personen, die nicht feststellbaren nicht
  mehr (g)); eine nicht feststellbare auslösende Person kann dadurch ein Recht, eine Rolle, ein Konto oder eine
  Zuordnung in einem Ziel gewinnen. Für einen früheren Wert bleibt der Auslöser nicht feststellbar. Vorlegen und
  Freigeben sind entscheidende Handlungen (LH-FA-06 j)) und ohne Attributwerte auditiert; die Angaben mit nicht
  feststellbarem Auslöser sind für Berechtigte abrufbar. Ohne Bestätigung bleibt der Auslöser nicht feststellbar. Den
  Auslöser einer Sicherheitssperre (LH-FA-32, LH-FA-55 b) und e)) bestimmt m) nicht; eine Sperre heben allein die Wege
  nach LH-FA-32 und LH-FA-55 e) auf.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein aktives Modell, in dem eine Rolle das Lesen eines Objekttyps erlaubt, die Mitgliedschaft
  in einer Gruppe, die Eigentümerin einer übergeordneten Einheit ist, das Ändern der Objekte dieser Einheit erlaubt und
  eine Bedingung das Ändern auf einen Zeitraum begrenzt. Wenn: eine aktive Identität mit Rolle und Mitgliedschaft im
  Zeitraum liest und ändert. Dann: gelingt beides; ohne die Rolle wird das Lesen, ohne die Mitgliedschaft oder außerhalb
  des Zeitraums das Ändern mit einer Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen.
- **Boundary (Verbot und fehlender Wert):** Gegeben: Eine zutreffende Erlaubnis und daneben ein zutreffendes Verbot, ein
  Verbot mit fehlendem Wert oder allein eine Erlaubnis mit fehlendem Wert. Wenn: entschieden wird. Dann: wird in jedem
  Fall verweigert.
- **Boundary (Wirksamwerden):** Gegeben: Eine erlaubte Identität. Wenn: nacheinander in je eigenem Fall ihre Rolle
  entzogen, ihre Zuweisung ihr Ende erreicht (auch bevor der zeitgesteuerte Entzug lief), ihre Beziehung entfernt, ein
  Attribut geändert oder ein Modell ohne die Erlaubnis aktiviert wird und danach erneut entschieden wird, auch von einer
  anderen Instanz. Dann: wird jede dieser Entscheidungen verweigert.
- **Boundary (Grenze und Zyklus):** Gegeben: Eine Kette von Beziehungen genau auf der dokumentierten Tiefe, eine um eine
  Stufe längere, eine Erlaubnis neben einem Zweig, der die Grenze überschreitet, und ein Zyklus von Beziehungen mit und
  ohne Weg zu einem Recht. Wenn: entschieden wird. Dann: wird die erste ausgewertet, die beiden folgenden Fälle werden
  mit der Fehlerkennung für die Grenze verweigert, und der Zyklus endet mit Erlaubnis bzw. Verweigerung.
- **Boundary (Simulation):** Gegeben: Ein aktives Modell und ein Entwurf, der eine Erlaubnis entfernt. Wenn: ein
  berechtigter Principal den Entwurf für eine betroffene Anfrage simuliert. Dann: zeigt die Simulation die Verweigerung
  als Abweichung, und die Anfrage selbst wird weiterhin erlaubt.
- **Boundary (erstes Modell):** Gegeben: Ein neuer Mandant ohne Modell und ein freigegebenes erstes Modell, das eine
  Aktion an eine Berechtigung des Sicherheitskontexts knüpft. Wenn: die Aktion vor und nach dem Aktivieren von einem
  Principal ohne Identität mit dieser Berechtigung und von einem ohne sie versucht wird. Dann: wird vorher beides
  verweigert, nachher nur der erste Principal zugelassen.
- **Negative (Sicherheitskontext):** Gegeben: Ein Principal, dessen Sicherheitskontext beliebige Berechtigungen nennt,
  an die das aktive Modell nichts knüpft. Wenn: er liest oder ändert. Dann: wird verweigert.
- **Negative (Identität):** Gegeben: Identitäten in `PLANNED`, in `DISABLED` mit jedem Grund und in `DELETED`, eine mit
  fälligem Austritt und eine nicht vorhandene, mit Rollen, Beziehungen und Berechtigungen im Sicherheitskontext. Wenn:
  ein Principal mit einer dieser Identitäten handelt. Dann: wird jede Anfrage mit einer
  Zugriffsverweigerungs-Fehlerkennung ohne Zustandsänderung abgewiesen.
- **Negative (Aktivierung):** Gegeben: Ein Modell mit scheiterndem Prüffall, eines ohne Prüffälle, eines ohne Freigabe
  und eines mit einem Skript. Wenn: es aktiviert werden soll. Dann: wird jedes mit einer eindeutigen Fehlerkennung
  abgewiesen und auditiert; der bisher aktive Stand entscheidet weiter.
- **Negative (nicht auswertbar):** Gegeben: Ein nicht auswertbares Modell bzw. eine nicht erreichbare Umsetzung des
  Ports und eine anstehende asynchrone Verarbeitung, die die Policy braucht. Wenn: ein Aufruf eintrifft und die
  Verarbeitung läuft, und danach die Policy wieder auswertbar ist. Dann: wird bis dahin mit der eigenen Fehlerkennung
  ohne Zustandsänderung verweigert, und die Verarbeitung gelingt bei erneutem Versuch genau einmal.
- **Negative (Beziehung):** Gegeben: Eine Beziehung, aus der das Modell Rechte ableitet, und ein Principal ohne
  Erlaubnis, sie zu ändern. Wenn: er sich selbst oder einen anderen darüber berechtigen will. Dann: wird die Änderung
  ohne Zustandsänderung abgewiesen und ist auditiert.
- **Negative (Mandant):** Gegeben: Die Mandanten A und B und eine Identität mit Rechten in A. Wenn: sie in B handelt
  oder eine Beziehung über die Mandantengrenze Rechte verschaffen soll. Dann: entsteht kein Recht, und Objekte von B
  verhalten sich in A wie nicht vorhandene.
- **Negative (alter Stand und Freigabe):** Gegeben: Ein früher aktivierter Stand, ein vor dem aktiven
  entgegengenommener, auch erneut übergeben und mit späterer Angabe im Paket, ein Stand mit nur einer Unterschrift und
  einer, dessen beide Unterschriften von derselben Person stammen. Wenn: jeder aktiviert werden soll, auch von einem
  Principal mit allen Erlaubnissen, die letzten beiden auch als erstes Modell eines Mandanten oder als Modell der
  Installation. Dann: wird jeder mit einer eindeutigen Fehlerkennung abgewiesen und auditiert; der bisherige Stand gilt
  weiter.
- **Boundary (keine Aussperrung):** Gegeben: Ein aktives Modell eines Mandanten bzw. der Installation, unter dem kein
  Principal mehr etwas darf, weil die einzige Person ausgetreten ist oder der Identity Provider den Aussteller
  gewechselt hat, und ein außerhalb erstellter neuer Stand mit den Unterschriften zweier Personen mit zugelassenen
  Schlüsseln. Wenn: ein Principal ohne Erlaubnis der Policy ihn übergibt und aktiviert. Dann: wird er aktiv, und das
  Audit nennt den aktivierenden Principal, Ersteller und Freigebenden.
- **Negative (eigene Vorteile):** Gegeben: Ein Modell, das Rechte aus Gruppenmitgliedschaft, Vorgesetztenverhältnis und
  dem Attribut einer Abteilung ableitet, und ein Principal, der diese pflegen darf. Wenn: er sie so ändert, dass seine
  Identität oder eine von ihm verantwortete Dienstidentität ein Recht gewinnt oder ein Verbot entfällt, auch über einen
  zweiten Principal. Dann: wird jede Änderung ohne Zustandsänderung abgewiesen und auditiert; dieselbe Änderung für eine
  andere Person und das Anlegen eines neuen Objekts mit ihm als Eigentümer, das ihm an Bestehendem kein Recht gibt,
  gelingen.
- **Negative (Anlegen zu eigenen Gunsten):** Gegeben: Ein Modell, in dem Mitglieder einer Gruppe, die Eigentümerin einer
  Einheit ist, deren Objekte ändern dürfen und das Rechte aus einer Vertretung und aus einem Attribut ableitet, ein
  privilegiertes Konto in einem Ziel mit eingeschalteter Erstübernahme und ein Principal, der Gruppen, Vertretungen und
  Dienstidentitäten anlegen darf. Wenn: er eine neue Gruppe mit sich als Mitglied und der bestehenden Einheit als
  Eigentum, eine neue Vertretung mit Verweis auf ein bestehendes Objekt oder eine neue, von ihm verantwortete
  Dienstidentität mit dem Attribut oder dem Abgleichsmerkmal des Kontos anlegt. Dann: wird jedes Anlegen ohne
  Zustandsänderung abgewiesen und auditiert, und es entstehen weder Recht noch Auftrag.
- **Boundary (zeitgesteuerter Übergang):** Gegeben: Ein fälliger Austritt, das Fristende einer Zuweisung, ein fälliger
  Eintritt und der Beginn einer Zuweisung, ein aktives Modell ohne passende Erlaubnis und danach eine nicht erreichbare
  Policy. Wenn: die zeitgesteuerte Verarbeitung läuft. Dann: werden alle samt Provisionierung vollzogen, und ein Aufruf
  der eingetretenen Identität wird verweigert, solange die Policy ihn nicht erlaubt.
- **Negative (zeitgesteuert ohne Berechtigung):** Gegeben: Ein Principal ohne die Berechtigung zum Reaktivieren und
  Zuweisen. Wenn: er ein Wiedereintrittsdatum setzt oder eine Zuweisung mit künftigem Beginn anlegt und die Uhr die
  Zeitpunkte erreicht. Dann: wird beides beim Setzen bzw. Anlegen abgewiesen und auditiert, und kein Übergang findet
  statt.
- **Negative (Mandantenverwaltung):** Gegeben: Eine Installation ohne Modell der Installation, ein Modell eines
  Mandanten, das die Mandantenverwaltung erlauben soll, und ein erstes freigegebenes Modell der Installation. Wenn: ein
  Mandant vor und nach dessen Aktivierung angelegt wird. Dann: wird vorher verweigert, nachher nur dem erlaubt, den das
  Modell der Installation zulässt; das Modell des Mandanten wirkt nicht, und Aktivierung und Abweisungen stehen im Audit
  der Installation.
- **Negative (Vertrag des Ports):** Gegeben: Eine eigene Umsetzung der Policy, die eine nicht aktive Identität zulässt.
  Wenn: die Vertragsfälle des Testkits laufen. Dann: besteht sie nicht.
- **Negative (Ziel einer Beziehung):** Gegeben: Ein Modell, das der Verwalterin einer Gruppe erlaubt, diese nur an
  Einheiten als Eigentümerin zu hängen, die sie verwaltet, und ein Stand, dessen Erlaubnis für Beziehungen zum Ziel
  nichts sagt. Wenn: sie die Gruppe an eine verwaltete und an eine fremde Einheit hängt und der Stand aktiviert werden
  soll. Dann: gelingt nur das erste; das zweite wird ohne Zustandsänderung abgewiesen und auditiert, und der Stand wird
  mit einer eindeutigen Fehlerkennung nicht aktiviert.
- **Negative (eigene Rolle als Weg):** Gegeben: Ein Verbot an eine Berechtigung der Rolle E, eine Erlaubnis an eine noch
  nicht vergebene Berechtigung, und eine Person mit E und der Rolle R, die Rollen pflegen und Zuweisungen entziehen
  darf. Wenn: sie sich E entzieht oder verkürzt, eine Änderung von E vorschlägt, die die Berechtigung entfernt, oder
  eine Änderung von R, die die neue Berechtigung hinzufügt. Dann: wird jedes abgewiesen und auditiert; dasselbe durch
  eine Person, der die Änderung nichts bringt, gelingt.
- **Negative (Entzug eines eigenen Zugriffs):** Gegeben: Eine Person mit einem Zugriff auf ein Objekt, an den ein Verbot
  gegen sie anknüpft, und eine zustimmungsberechtigte andere Person. Wenn: sie den Entzug beantragt bzw. den Zugriff
  selbst entfernt. Dann: wird beides abgewiesen und auditiert, und der Zugriff bleibt.
- **Negative (Angebotsänderung zu eigenen Gunsten):** Gegeben: Eine vorgelegte Änderung eines Zugriffsangebots, durch
  die die vorschlagende bzw. die freigebende Person ein Recht gewänne. Wenn: sie freigegeben wird. Dann: wird die
  Freigabe abgewiesen und auditiert, und der bisherige Stand gilt.
- **Boundary (Hintergrundverarbeitung):** Gegeben: Ein freigegebenes Regelpaket mit berechnetem Attribut und einem
  Prozess, der eine Beziehung anlegt, ein aktives Modell ohne Erlaubnis dafür und eine auslösende Person. Wenn:
  Neuberechnung und Prozess laufen, einmal zugunsten einer anderen und einmal zugunsten der auslösenden Person. Dann:
  wird im ersten Fall beides ausgeführt, im zweiten die Änderung abgewiesen und auditiert, auch wenn mehrere
  Verarbeitungsschritte dazwischen liegen.
- **Boundary (Entzug ohne Erlaubnis):** Gegeben: Ein Ziel, dessen Abbildung ein pseudonymisiertes Attribut nennt, ein
  Konto darin und ein aktives Modell ohne Erlaubnis für die Rückführung bzw. eine nicht auswertbare Policy. Wenn: das
  Konto deaktiviert, gelöscht, eine Zuordnung entzogen oder, wo das Ziel ein freischaltbares Feld hat, ein Wert daraus
  entfernt oder ersetzt wird, auch neben einem anderen Entzug. Dann: wirkt jeder Entzug im Ziel, kein neuer Wert wird
  geschrieben, und jede Rückführung ist auditiert. Einen Wert, den das Ziel nicht ohne Nachfolger entfernt, ersetzt das
  System nach LH-FA-05 erst, wenn die übrigen Entzüge ausgeführt sind.
- **Negative (auslösende Person):** Gegeben: Freigegebene Prozesse, von denen einer der auslösenden Person eine Rolle
  zuweist, einer für eine andere Identität eine Zugriffsanfrage anlegt und einer ein Abgleichsmerkmal einer anderen
  Identität ändert, und ein aktives Modell ohne ausdrückliche Erlaubnis für den dritten. Wenn: die Person sie auslöst
  und danach die Anfrage genehmigt. Dann: werden Zuweisung, Änderung des Merkmals und Genehmigung ohne Zustandsänderung
  abgewiesen und auditiert; mit der ausdrücklichen Erlaubnis für den dritten Prozess gelingt die Änderung des Merkmals.
- **Boundary (Wechsel durch Prozess):** Gegeben: Ein Prozess, der bei einem Abteilungswechsel die alte Rolle entzieht,
  die alte Beziehung entfernt und beides neu setzt, mit je einer Zuweisung aus einem früheren Lauf, von Hand und aus
  einer Zugriffsanfrage, und eine Identität, die die neue Rolle schon trägt. Wenn: der Wechsel erfolgt. Dann: enden nur
  die von Prozessen des Pakets angelegten Zuweisungen, die übrigen bleiben, die bestehende neue Zuweisung bleibt
  unverändert, und der Prozess läuft zu Ende.
- **Boundary (Scheitern durch spätere Änderung):** Gegeben: Ein Prozess, der eine Angabe eines Objekts in ein
  eindeutiges Attribut übernimmt und danach eine Rolle einer Person beendet, und ein zweiter, der ihr vor dem Beenden
  eine andere Rolle nach dieser Angabe zuweist. Wenn: sie die Angabe nach dem Auslöser so ändert, dass der erste Schritt
  scheitert, in weiteren Läufen erneut mit demselben Wert setzt und entfernt. Dann: endet die Rolle in jedem Lauf, die
  andere erhält sie nicht, ein seither von Hand geänderter Wert bleibt, und das Audit nennt den Grund.
- **Boundary (Anfrage für die auslösende Person):** Gegeben: Ein Prozess, der für die auslösende Person eine
  genehmigungspflichtige Rolle anfragt. Wenn: sie ihn auslöst, selbst zu entscheiden versucht und danach eine
  unbeteiligte berechtigte Person genehmigt. Dann: entsteht die Anfrage, die eigene Entscheidung wird abgewiesen und
  auditiert, und die Genehmigung gelingt.
- **Negative (Zuordnung im Ziel):** Gegeben: Eine freigegebene Regel, nach der eine Abteilung eine privilegierte Gruppe
  in einem Ziel verlangt, aus der das Modell keine Rechte ableitet, und eine Person, die Abteilungen pflegen darf. Wenn:
  sie die Abteilung ihrer eigenen Identität und danach die einer anderen Person so ändert. Dann: wird das erste ohne
  Zustandsänderung und ohne Auftrag abgewiesen und auditiert, das zweite gelingt.
- **Boundary (unbestimmter Wert):** Gegeben: Eine abgewiesene Neuberechnung zugunsten der auslösenden Person, ein
  Verbot, das den Wert liest, und eine unbeteiligte berechtigte Person. Wenn: die auslösende, eine nicht berechtigte und
  die unbeteiligte Person den Wert bestätigen, die letzte auch nach einer zwischenzeitlichen Änderung der Eingaben.
  Dann: greift bis dahin das Verbot; die ersten beiden und die veraltete Bestätigung werden abgewiesen und auditiert,
  die aktuelle übernimmt den Wert.
- **Boundary (nicht feststellbarer Auslöser):** Gegeben: Eine Identität X der Person P besteht seit vor der
  Inbetriebnahme; wer ihre Beziehungen bewirkt hat, lässt sich nicht feststellen. Nach der Inbetriebnahme entstehen eine
  Gruppe und eine Rolle ohne Genehmigungspflicht, und eine berechtigte Person R ohne Identität an X nimmt X in die
  Gruppe auf; die Mitgliedschaft ist eine Beziehung, die von X ausgeht. Ein Prozess weist Mitgliedern der Gruppe die
  Rolle zu; Q ist berechtigt, S ist Security Officer, beide ohne Identität an X oder an der Gruppe. Wenn: der Prozess
  vor der Bestätigung läuft, Q die Angaben von X vorlegt, S sie freigibt und der Prozess erneut läuft. Dann: erhält X
  vor der Bestätigung keine Rolle und danach die Rolle; die Vorschau zeigte die gespeicherte Geschichte und den nicht
  feststellbaren früheren Auslöser; Vorlage und Freigabe stehen mit Q und S, ohne Attributwerte, im Audit.
- **Negative (Bestätigung durch Betroffene oder dieselbe Person):** Gegeben: Der Fall von „Boundary (nicht
  feststellbarer Auslöser)“; Q2 ist ein weiterer Principal der Person von Q mit der Systemrolle, P ist berechtigt, T ist
  Security Officer und Person einer Identität, auf die eine Beziehung von X zeigt, und U ist berechtigt, aber kein
  Security Officer. Wenn: Q vorlegt und Q2 freigibt, P vorlegt oder freigibt, T freigibt, U freigibt, eine Person ohne
  die Berechtigung vorlegt, Q vorlegt und danach gesperrt wird und S freigibt, oder Q vorlegt, die Mitgliedschaft danach
  geändert wird und S freigibt. Dann: wird jede dieser Handlungen abgewiesen und auditiert; der Auslöser der Angaben von
  X bleibt nicht feststellbar, und X erhält keine Rolle. Gegenprobe: Eine Umsetzung, die allein Principals vergleicht
  oder die Angaben bei der Freigabe nicht erneut vergleicht, lässt den Nachweis fehlschlagen.
- **Negative (früherer Wert):** Gegeben: Ein Attribut von X mit nicht feststellbarem Auslöser, aus dessen Wert A ein
  Prozess X eine Rolle zuweist; ein Ereignis zu A, danach ändert eine andere Person den Wert auf B, und zwei Personen
  bestätigen B. Wenn: der Prozess zum Ereignis mit A arbeitet. Dann: weist er X aus A keine Rolle zu. Gegenprobe: Eine
  Umsetzung, die die Bestätigung auf jeden Wert des Attributs anwendet, lässt den Nachweis fehlschlagen.
- **Negative (Sicherheitssperre):** Gegeben: Eine Identität X steht nach einem Restore unter Sicherheitssperre, deren
  Angabe zum Auslöser ungültig ist (LH-FA-55 e)); ihre übrigen Angaben haben einen nicht feststellbaren Auslöser. Wenn:
  zwei Personen die Angaben von X nach m) bestätigen. Dann: bleibt die Sperre bestehen, und ihr Auslöser gilt weiter als
  nicht prüfbar; die Sperre heben allein zwei Security Officer verschiedener Personen nach LH-FA-55 e) gemeinsam auf.
  Gegenprobe: Eine Umsetzung, die mit der Bestätigung die Sperre oder ihre Angabe zum Auslöser ändert, lässt den
  Nachweis fehlschlagen.
- **Boundary (eigene genehmigte Anfrage):** Gegeben: Eine Person beantragt für sich eine Rolle, eine andere genehmigt;
  ein Prozess gibt jeder Person mit dieser Rolle eine Rolle ohne Genehmigungskennzeichen, und ein berechneter Wert aus
  den Rollen verlangt eine Zuordnung im Ziel. Wenn: die Zuweisung ausgeführt wird, auch in einem zweiten Fall, in dem
  die Verarbeitung daraus der Genehmigenden etwas gäbe. Dann: erhält die Antragstellende Rolle und Zuordnung; der
  Vorteil der Genehmigenden wird abgewiesen und auditiert.
- **Boundary (Aktivierung eines Regelpakets):** Gegeben: Ein freigegebenes Regelpaket mit einem berechneten Attribut für
  alle Identitäten, das eine Zuordnung im Ziel verlangt, unterschrieben von zwei Personen mit Identität. Wenn: es
  aktiviert wird. Dann: erhalten beide wie alle anderen Wert und Zuordnung.
- **Boundary (Abbildung für alle):** Gegeben: Zwei Personen mit Identität ohne Konto in einem Ziel. Wenn: eine eine
  Abbildung vorlegt, die jeder aktiven Identität ein Konto abverlangt, und die andere sie freigibt. Dann: wird sie
  wirksam, und beide erhalten wie alle anderen ihr Konto.
- **Boundary (Zusammenwirken):** Gegeben: Zwei von anderen genehmigte, selbst beantragte Rollen derselben Person und ein
  früher gesetztes, dabei auf eigene Vorteile geprüftes Attribut, aus denen zusammen ein berechneter Wert eine Zuordnung
  im Ziel verlangt. Wenn: beide Zuweisungen vor und nach der Verarbeitung der jeweils anderen ausgeführt werden. Dann:
  erhält die Person in jedem Fall Wert und Zuordnung.
- **Negative (Aktivierung ohne zwei Personen):** Gegeben: Ein Regelpaket wie bei der Aktivierung eines Regelpakets,
  unterschrieben von einer Person mit Identität und mit dem Schlüssel eines Principals ohne Identität. Wenn: es
  aktiviert wird. Dann: bleibt der Wert der unterzeichnenden Person unbestimmt, und sie erhält daraus keine Zuordnung.

**Out-of-Scope:** Ein eigener Autorisierungsserver und ein eigener Rechtespeicher; Beziehungstypen, die zur Laufzeit
definiert werden (LH-FA-01); wählbare Konsistenzstufen; Rechte über Mandantengrenzen; wem das Modell der Installation
die Mandantenverwaltung (LH-FA-37) erlaubt, und eine Entscheidung darüber durch ein Modell eines Mandanten; die
vorzeitige Beendigung eines Sicherheitskontexts, dessen Berechtigungen gelten, solange er gültig ist; eine
Benutzeroberfläche. **Funktionstrennung (LH-FA-40) erfasst nur Rollenzuweisungen, Rezertifizierung (LH-FA-42) nur
Rollenzuweisungen und Zugriffe aus Zugriffsangeboten (LH-FA-52 h)):** Aus Beziehungen oder Bedingungen abgeleitete
Rechte werden weder auf Unverträglichkeit geprüft noch für sich rezertifiziert.

---

#### LH-FA-51 — Berechtigungsabfragen

**Beschreibung:** Über seine öffentliche, versionierte API (LH-FA-27), in-process und in jeder weiteren Komposition,
beantwortet das Framework [Berechtigungsabfragen](#glossar-berechtigungsabfrage) zur ausgelieferten Policy (LH-FA-50).
Die verifizierten Merkmale des Sicherheitskontexts (LH-FA-56 e)) gehen wie in jede Entscheidung nach LH-FA-50 ein; keine
Abfrage umgeht die Grenzen der IAM-Module. Die generische Zugriffsentscheidung (LH-FA-58) lässt diese Abfragen und ihre
Ausnahmen unverändert.

- a) Eine Entscheidung ist erklärbar: welche Rolle, Beziehung oder Regel erlaubt oder verbietet, bzw. dass nichts
  zutrifft, mit der Version des Modells. Bei einer nicht aktiven Identität nennt die Erklärung weder den Grund der
  Deaktivierung noch dessen Code (LH-FA-32).
- b) Mehrere Entscheidungen lassen sich in einem Aufruf prüfen. Jede gleicht der Einzelentscheidung; eine, die sich
  nicht treffen lässt, ist als verweigert mit ihrer Fehlerkennung ausgewiesen (LH-FA-50 g)).
- c) „Auf welchen Objekten eines Typs darf diese Identität die Aktion?“ wird seitenweise und vollständig beantwortet,
  nie stillschweigend mit einem Teilergebnis: Lässt sich die Vollständigkeit nicht sichern, auch wegen einer Grenze nach
  LH-FA-50 g), scheitert der Abruf mit einer eindeutigen Fehlerkennung. Die Zahl der Treffer oder Objekte allein ist
  kein Grund, dass eine Abfrage scheitert, auch nicht über eine Grenze nach LH-FA-50 g).
- d) „Welche Identitäten dürfen die Aktion an diesem Objekt?“ wird ebenso beantwortet. Auch hier ist die Zahl der
  Treffer oder Objekte allein kein Grund, dass die Abfrage scheitert.
- e) Listen und Einzelentscheidung stimmen überein: Bei gleichem Stand steht ein Eintrag genau dann in der Liste, wenn
  die Einzelentscheidung erlaubt. Ändert sich der Stand beim Blättern, enthält keine Seite einen bei ihrem Abruf nicht
  erlaubten Eintrag, und kein durchgehend erlaubter Eintrag fehlt; sonst scheitert der Abruf.
- f) Für abwesende Identitäten bleiben Regeln unberücksichtigt, die vom Aufruf abhängen (Sicherheitskontext, Zeit);
  abwesend ist jede Identität außer der des Aufrufers. Das Ergebnis über sie, ob Liste, Einzelentscheidung oder
  Erklärung, weist aus, dass solche Regeln unberücksichtigt sind, und nennt sie; es erscheint nie als vollständig, ist
  keine Erlaubnis, und e) gilt dafür ohne diese Regeln. Die Gültigkeit der Zuweisungen zählt zum Zeitpunkt des Abrufs.
- g) Abfragen über andere als den Aufrufer sind berechtigt (Deny-by-default, LH-FA-06), und ein abgewiesener Aufruf wird
  protokolliert. Erklärung und Liste legen keine Objekte, Identitäten oder Werte offen, die der Aufrufer nicht lesen
  darf, und pseudonymisierte Werte bleiben pseudonym (LH-FA-33). Eine Liste enthält nur Einträge, die der Aufrufer lesen
  darf, und jedes Listenergebnis sagt das, ob etwas fehlt oder nicht; c) bis e) gelten für diese Einträge. Eine
  Erklärung weist statt eines nicht lesbaren Bestandteils aus, dass ein nicht offengelegter entschieden hat. Eine
  Abfrage zu einem anderen als dem Aufrufer, deren Objekt oder Identität er nicht lesen darf, verhält sich wie eine zu
  einem nicht vorhandenen Ziel, ausgenommen die Fehlerkennung nach LH-FA-50 g).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Modell und ein Bestand, in dem eine Identität ein erstes Objekt über eine Rolle und ein
  zweites über eine vererbte Beziehung lesen darf, ein drittes wegen eines Verbots aber nicht, und ein berechtigter
  Principal, der alle lesen darf. Wenn: er die drei Entscheidungen in einem Aufruf prüft, jede erklären lässt und beide
  Listen abruft. Dann: nennen die Erklärungen Rolle, Beziehung und Verbot mit der Modellversion, und die Listen
  enthalten genau die erlaubten Einträge.
- **Boundary (Seiten und Stand):** Gegeben: Mehr erlaubte Einträge, als eine Seite fasst, und eine Liste ohne Eintrag.
  Wenn: alle Seiten abgerufen werden, auch mit einem Entzug zwischen zwei Seiten. Dann: enthalten die Seiten jeden
  durchgehend erlaubten Eintrag und nach dem Entzug den entzogenen nicht mehr auf folgenden Seiten, oder der Abruf
  scheitert; die leere Liste ist vollständig und kein Fehler.
- **Boundary (aufrufabhängige Regel):** Gegeben: Eine Erlaubnis, die von der Zeit, und ein Verbot, das von einer
  Berechtigung des Sicherheitskontexts abhängt. Wenn: ein berechtigter Principal beide Listen und eine Entscheidung zu
  einer anderen Identität abruft und diese Identität die Liste über sich selbst. Dann: weisen die ersten Ergebnisse
  beide Regeln als unberücksichtigt aus und sich nicht als vollständig; das eigene Ergebnis wertet sie aus.
- **Negative (Grenze):** Gegeben: Ein Bestand, bei dem die Auswertung einer Liste eine Grenze überschreitet, etwa die
  der Tiefe. Wenn: die Liste abgerufen wird. Dann: scheitert der Abruf mit der eindeutigen Fehlerkennung, und kein
  Teilergebnis gilt als Antwort.
- **Negative (Berechtigung):** Gegeben: Ein Principal ohne Erlaubnis für Abfragen über andere. Wenn: er eine
  Entscheidung, Erklärung, einen Stapel oder eine Liste über eine andere Identität verlangt. Dann: wird jede Abfrage mit
  einer Zugriffsverweigerungs-Fehlerkennung abgewiesen und protokolliert.
- **Negative (Offenlegung):** Gegeben: Ein zu Abfragen berechtigter Principal, der einen Teil der Objekte, Identitäten
  und Attributwerte nicht lesen darf, darunter pseudonymisierte. Wenn: er Listen und Erklärungen abruft und nach einem
  nicht lesbaren Ziel fragt. Dann: enthalten Ergebnisse und Fehlermeldungen davon nichts, pseudonymisierte Werte nur als
  Pseudonym, jede Liste weist ihre Beschränkung auf lesbare Einträge aus, und das nicht lesbare Ziel verhält sich wie
  ein nicht vorhandenes.
- **Negative (Mandant):** Gegeben: Objekte und Identitäten des Mandanten B. Wenn: ein in A berechtigter Principal nach
  ihnen fragt. Dann: verhält sich jede Abfrage wie zu einem nicht vorhandenen Ziel, und keine Liste enthält Einträge aus
  B.
- **Negative (Zahl der Treffer):** Gegeben: Bestände gleichen Aufbaus mit wenigen und mit vielfach mehr Treffern und
  Objekten, als eine Seite fasst, deren einzelne Einträge innerhalb der Grenzen liegen. Wenn: beide Listenabfragen auf
  jedem Bestand alle Seiten abrufen. Dann: gelingen sie vollständig; ein Abbruch allein wegen der Zahl ist ein
  Fehlschlag.

**Out-of-Scope:** Abfragen über Mandanten; historische Stände („wer durfte am …“); weitere Berichte neben LH-FA-43.

---

#### LH-FA-58 — Fachdomänenunabhängige Zugriffsentscheidung

**Beschreibung:** Das Framework bewertet deklarativ konkrete Zugriffe auf typisierte interne oder externe Ressourcen
unabhängig von IAM-Fachtypen.

- a) Die Anwendung definiert Subjekt-, Ressourcen- und Aktionstypen sowie fachliche Sicherheitsgrenzen. Die generische
  Auswertung setzt keine IAM-Identität, Rolle oder einen IAM-Lebenszyklus voraus. IAM-spezifische zwingende Prüfungen
  bleiben in der IAM-Komposition nicht umgehbar; die bestehenden Policy-Verträge und Ausnahmen werden nicht
  abgeschwächt.
- b) Jede Anfrage ist an Mandant, authentisierten Aufrufer, autorisiertes Subjekt, Ressource, Aktion und relevanten
  Kontext gebunden. Stellvertretende Entscheidungen erfordern eine ausdrücklich autorisierte, nachgewiesene Bindung.
  Simulationen und Auskünfte über abwesende Subjekte sind keine ausführbaren Erlaubnisse; LH-FA-51 f) und g) bleiben
  gültig.
- c) Rollen, Beziehungen und Attribute sowie Aufrufbedingungen werden deklarativ ausgewertet. Fehlende Erlaubnis,
  zutreffendes Verbot, nicht auswertbare Policy oder überschrittene Auswertungsgrenze führen zu keiner Freigabe.
  Fachliche zwingende Grenzen können nicht durch Kundenregeln aufgehoben werden. LH-QA-01 gilt auch für neue
  Kontextbedingungen und Auflagen.
- d) Eine Entscheidung nennt Ergebnis, eindeutige Kennung, maßgebliche Policy-Version, Zeitpunkt, Gültigkeitsgrenze und
  nachvollziehbare Gründe. Die Auswertung verwendet einen konsistenten, identifizierbaren Stand der relevanten Eingaben;
  nicht sicher zusammenführbare Stände erlauben keinen Zugriff. Erklärungen respektieren Leserechte und Datenschutz.
  Eine Entscheidung ist keine Bestätigung der technischen Durchsetzung.
- e) Die vorhandenen Regeln zur signierten Freigabe, Simulation, Aktivierung und Mandantenisolation gelten auch für die
  neuen Policies. Keine parallele unkontrollierte Policy-Verwaltung. Änderungen an sicherheitsrelevanten Attributen,
  Quellen und Zuordnungen unterliegen autorisierten, auditierten Verfahren; Selbsterhöhung von Rechten bleibt gemäß
  bestehenden fachlichen Grenzen ausgeschlossen.
- f) Die generische Entscheidung ist nur eine notwendige Bedingung für fachliche Freigaben. Nicht übersteuerbare
  Framework-Grenzen (Mandant, authentisierte Bindung) und zwingende Fachprüfungen werden auch bei alternativen
  Policy-Implementierungen und allen Driving Ports erzwungen. IAM behält insbesondere Lebenszyklus, Vier-Augen-Regeln,
  Selbstausschluss und die ausdrücklich begrenzten Ausnahmen nach LH-FA-50 g). Keine externe Erlaubnis ersetzt diese
  Prüfungen.
- g) Historische Entscheidungen referenzieren unveränderliche Policy- und Konfigurationsversionen, Eingabestände,
  Evidenzkennungen und Auswertungsgrenzen. Berechtigte können die maßgeblichen Gründe und den damaligen Kenntnisstand
  nachvollziehen; fehlende oder fristgerecht gelöschte Evidenz wird ausgewiesen, nicht rekonstruiert oder als
  vollständig behauptet. Keine Speicherung von Secrets oder unnötigen personenbezogenen Rohdaten.

**Akzeptanzkriterien:**

- **Happy Path:** Eine JVM-Anwendung ohne IAM-Abhängigkeit bewertet eine eigene Ressourcenaktion anhand deklarativer
  Attribute und Beziehungen; Ergebnis und Modellversion sind nachvollziehbar.
- **Boundary:** Dieselbe Anfrage mit geändertem Kontext oder abgelaufener Zuweisung ergibt die jeweils erwartete
  Entscheidung; eine Simulation erzeugt keine ausführbare Erlaubnis.
- **Boundary:** Eine historische Entscheidung, deren Evidenz fristgerecht gelöscht ist, wird abgerufen; die Erklärung
  weist die Evidenz als gelöscht aus und erscheint nicht als vollständig.
- **Negative:** Fremder Mandant, nicht autorisierte Stellvertretung, fehlende Erlaubnis, ausdrückliches Verbot oder
  Auswertungsfehler führen zu keiner Freigabe; IAM-Sperren bleiben auch bei erlaubender generischer Regel wirksam.
- **Negative:** Zwei Eingaben stammen aus nicht sicher zusammenführbaren Ständen; es entsteht keine Freigabe. Ein
  Principal ändert ein sicherheitsrelevantes Attribut, eine Quelle oder eine Zuordnung zu eigenen Gunsten; die Änderung
  wird ohne Zustandsänderung abgewiesen und auditiert.

**Out-of-Scope:** Definition fachlicher Rollen und Ressourcen durch den BLF; Anmeldung von Benutzern; Ersatz bestehender
IAM-Governance.

---

#### LH-FA-59 — Vertrauenswürdige Sicherheitsinformationen und verpflichtende Auflagen

**Beschreibung:** Entscheidungen berücksichtigen externe Sicherheitsinformationen mit überprüfbarer Herkunft und
zeitlicher Gültigkeit und können verbindliche Auflagen enthalten.

- a) Quellen werden autorisiert und mandantenbezogen gebunden. Sicherheitsinformationen tragen Typ, Herkunft,
  Subjekt-/Ressourcenbindung, Beobachtungszeit und Gültigkeitsgrenze. Die Anwendung legt zulässige Quellen und
  Aktualitätsgrenzen deklarativ fest. Aufruferbehauptungen gelten nicht ohne nachgewiesene Herkunft als
  vertrauenswürdig. Integrität, Zeitbasis, Wiederholungsschutz und Zuordnung werden geprüft.
- b) Fehlende, veraltete, nicht vertrauenswürdige, widersprüchliche oder nicht verfügbare Informationen werden
  unterscheidbar behandelt. Für erforderliche Informationen führt ein solcher Zustand zu keiner Erlaubnis. Die
  konservative Semantik fehlender Werte nach LH-FA-50 c) bleibt erhalten. Ein alter berechneter Wert darf bei externen
  Entscheidungen nicht über seine nachgewiesene Aktualitätsgrenze hinaus als gültiger Sicherheitsnachweis dienen; die
  bestehende interne Semantik nach LH-FA-50 f) wird nicht stillschweigend geändert. Was eine externe Entscheidung ist,
  bestimmt der Glossareintrag [Externe Entscheidung](#glossar-externe-entscheidung); ob die interne oder die externe
  Semantik gilt, hängt allein davon ab, nicht von der Policy.
- c) Auflagen sind typisierte, versionierte, deklarativ bestimmte Anforderungen an die Durchsetzung. Ihre fachliche
  Bedeutung und zulässige Kombination sind dokumentiert. Unbekannte, widersprüchliche oder nicht nachweislich
  durchsetzbare verpflichtende Auflagen verhindern die Zugriffsfreigabe. Unverbindliche Hinweise sind eindeutig
  getrennt. Keine stillschweigende Abschwächung.
- d) Die Entscheidungsgültigkeit endet spätestens an der frühesten bekannten relevanten Grenze von Authentisierung,
  Zuweisung, Sicherheitsinformation, Policy-Zeitbedingung und konfigurierter Höchstgültigkeit. Nicht sicher bestimmbare
  Grenzen erlauben keine längerfristige Freigabe. Abweichende Uhren werden konservativ berücksichtigt. Eine Verlängerung
  erfordert eine neue vollständige Entscheidung.
- e) Pflichtauflagen unterscheiden Voraussetzungen vor Beginn, fortlaufende Bedingungen, nachgelagerte Nachweise und
  Maßnahmen bei Sicherheitsereignissen. Vorbedingungen sind vor Freigabe nachzuweisen; fortlaufende Bedingungen müssen
  technisch überwacht werden und bei Ausfall die vorgeschriebene Einschränkung oder Beendigung auslösen. Nachgelagerte
  Nachweise bleiben bis zur Prüfung offen; ihr Ausfall ist eine Verletzung, kein rückwirkender Erfolgsnachweis. Ein
  bedingtes Ergebnis ist keine ausführbare Erlaubnis, solange Vorbedingungen fehlen. Die Kombination von Auflagen ist
  deterministisch; unauflösbare Konflikte verweigern.

**Akzeptanzkriterien:**

- **Happy Path:** Ein autorisierter Kontextlieferant liefert einen aktuellen, gebundenen Gerätenachweis; eine passende
  Policy ergibt eine befristete Erlaubnis mit verpflichtender Aufzeichnung.
- **Boundary:** Der früheste Ablauf begrenzt die Entscheidung; am Ablaufzeitpunkt ist sie nicht mehr verwendbar.
  Widersprüchliche Auflagen werden nicht als Erlaubnis ausgegeben.
- **Boundary:** Eine fortlaufende Bedingung fällt während eines eröffneten Zugriffs aus; die vorgeschriebene
  Einschränkung oder Beendigung wird ausgelöst. Ein nachgelagerter Nachweis bleibt bis zu seiner Frist aus; er wird als
  Verletzung geführt, nicht als Erfolg.
- **Boundary:** Ein berechnetes Attribut, dessen Neuberechnung aussteht, wird in einer externen und in einer internen
  Entscheidung gelesen; die externe Entscheidung behandelt es als veraltet, die interne sieht den bisherigen Wert.
- **Negative:** Gefälschter MFA-Status, falsche Bindung, veralteter Nachweis, Ausfall einer erforderlichen Quelle oder
  nicht unterstützte Pflichtauflage führen zu keiner Zugriffsfreigabe.

**Out-of-Scope:** Eigene Geräteprüfung, Risikoerkennungsprodukte, Festlegung konkreter Sicherheitsprodukte oder
fachlicher Auflagentypen.

---

#### LH-FA-60 — Generische Trust-Infrastruktur

**Beschreibung:** Das BLF verwaltet vertrauenswürdige Sicherheitsinformationen produktunabhängig als Eingaben der
dynamischen Policy. Die Verifikation kryptografischer Identitätsnachweise gehört zur Authentisierung nach LH-FA-24; die
Trust-Infrastruktur übernimmt deren verifizierte Ergebnisse, nicht ungeprüfte Nachweise.

- a) Quellen besitzen eine stabile Kennung, autorisierte Mandanten, Signaltypen, Subjektbereiche, Referenzen auf
  Vertrauensanker und einen versionierten Konfigurationsstand. Registrierung, Änderung, Sperrung und Schlüsselwechsel
  sind berechtigt, auditiert und gegen Selbstfreigabe geschützt. Keine Quelle darf ihre eigenen Vertrauensgrenzen
  erweitern. Globale Quellen benötigen explizite Mandantenbindungen.
- b) Push- und Pull-Adapter liefern typisierte Aussagen mit Quelle, betroffenem Subjekt bzw. Ressource, Beobachtungs-
  und Empfangszeit, Gültigkeit und nachvollziehbarer Evidenzreferenz. Authentisierung, Integrität, Bindung und
  Replay-Schutz werden vor Übernahme geprüft. Empfang oder erneute Abfrage verlängern die Beobachtungsgültigkeit nicht.
  Verspätete Aussagen überschreiben keine neueren oder widerrufenen Aussagen; nicht vergleichbare Stände werden als
  Konflikt behandelt.
- c) Deklarative Regeln bestimmen zulässige Quellen, maximale Signalalter, erforderliche Evidenz und Konfliktauflösung.
  Fehlende, abgelaufene, widerrufene, widersprüchliche und nicht überprüfbare Pflichtinformationen erlauben keinen
  Zugriff. Ein aggregierter Risikowert ersetzt keine zwingenden Einzelbedingungen. Sicherheitsrelevante Ableitungen
  übernehmen die engste Gültigkeitsgrenze ihrer Eingaben.
- d) Quellenstatus wird gemäß h) bewertet; Vertrauensentzug und erkannte Kompromittierung invalidieren betroffene
  Aussagen und Entscheidungen. Ausfall darf nicht durch unbegrenzte Nutzung alter Werte verdeckt werden. Periodische
  Prüfung ergänzt Ereignisse; eine fehlende Aktualisierung wird spätestens an der Gültigkeitsgrenze wirksam.
  Wiederzulassung erfordert autorisierte Konfiguration und frische Nachweise.
- e) Nach Neustart oder Restore werden alte Aussagen nicht allein aufgrund lokaler Speicherung erneut vertrauenswürdig.
  Externe aktuelle Evidenz und wirksame Sperrstände sind vor Freigabe erforderlich. Sperrstände sind hier die eigenen
  Quellen- und Vertrauenssperren und die invalidierten Entscheidungen des Frameworks; Sicherheitssperren einer Identität
  folgen LH-FA-32. Rohdaten, Tokens und Secrets werden nicht in Entscheidungsprotokollen gespeichert. Leserechte,
  Aufbewahrung und Mandantentrennung gelten auch für Evidenzreferenzen.
- f) Öffentliche versionierte Ports und ein Testkit ermöglichen unabhängige Informationsadapter. Keine konkrete EDR-,
  MDM-, SIEM- oder Attestierungsimplementierung ist Release-Voraussetzung. Adapter sind Teil der Vertrauensgrenze;
  behauptete Fähigkeiten allein genügen nicht.
- g) Kryptografische Vertrauensanker werden ausschließlich in der Vertrauenskonfiguration der Authentisierung nach
  LH-FA-24 verwaltet; die zugelassenen Freigabeschlüssel nach LH-FA-14 sind davon nicht berührt. Quellenkonfiguration
  referenziert diese und autorisiert zusätzlich konkrete Aussagen. Änderungen von Prioritäten, Konfliktregeln, Signal-
  und Subjektbereichen bedürfen geschützter Freigabe; Quellen und ihre Betreiber dürfen sich dadurch nicht selbst
  zusätzliche Rechte verschaffen. Authentisierung allein autorisiert keine Aussage.
- h) Bekannte relevante Änderungen einer Eingabe invalidieren sicherheitsrelevante Ableitungen sofort im autoritativen
  Stand; bis zur sicheren Neuberechnung begründen sie keine neue externe Erlaubnis. Dies erweitert nicht stillschweigend
  die interne IAM-Semantik nach LH-FA-50 f). Eine vorübergehend unerreichbare Quelle lässt bereits verifizierte Aussagen
  nur bis zur ursprünglichen Grenze und nur bei ausdrücklich erlaubter Offline-Nutzung gelten; eine erforderliche
  Live-Prüfung scheitert. Bestätigter Vertrauensentzug invalidiert unabhängig von Restgültigkeit. Wiederzulassung
  erfordert frische Evidenz und autorisierte Freigabe.

**Akzeptanzkriterien:**

- **Happy Path:** Ein autorisierter Push- und ein Pull-Adapter liefern gebundene aktuelle Signale; eine deklarative
  Policy kombiniert sie nachvollziehbar und begrenzt die Entscheidung auf die früheste Gültigkeitsgrenze.
- **Boundary:** Ein Signal trifft verspätet ein oder wird erneut gelesen; seine Gültigkeit verlängert sich nicht. Bei
  Quellenentzug werden auch laufende Entscheidungen invalidiert. Bei verlorenem Ereignis greift die Fristprüfung.
- **Boundary:** Eine Quelle ist vorübergehend unerreichbar. Mit ausdrücklich erlaubter Offline-Nutzung gilt die
  verifizierte Aussage bis zu ihrer ursprünglichen Grenze und danach nicht mehr; verlangt die Regel eine Live-Prüfung,
  entsteht keine Freigabe.
- **Boundary:** Ein unabhängiger Informationsadapter besteht die Vertragsfälle des Testkits; ein Adapter, der Bindung
  oder Replay-Schutz auslässt, besteht sie nicht.
- **Negative:** Fremder Mandant, nicht autorisierter Signaltyp, manipulierte Bindung, Replay, ungelöster Konflikt oder
  wiederhergestellte widerrufene Evidenz führen zu keiner Freigabe. Ein günstiger Risikowert hebt eine fehlende
  Pflichtinformation nicht auf.
- **Negative:** Eine Quelle oder ihr Betreiber erweitert die eigenen Signaltypen, Subjektbereiche oder Mandanten bzw.
  gibt die eigene Änderung frei; die Änderung wird ohne Zustandsänderung abgewiesen und auditiert.

**Out-of-Scope:** Eigene Geräteverwaltung, EDR, SIEM, Attestierungsdienst, Risikoakzeptanz- und Ausnahme-Governance als
eigenständige Fachdomäne.

---

#### LH-FA-61 — Neubewertung und kontrollierte Durchsetzung

**Beschreibung:** Das Framework unterstützt zeitlich begrenzte externe Entscheidungen, deren Invalidierung und
Neubewertung sowie nachvollziehbare Durchsetzungsnachweise.

- a) Für fortdauernde Zugriffe werden Entscheidung, Zugriffskorrelation, relevante Abhängigkeiten, Gültigkeit und
  zuständiger Enforcement Point nachvollziehbar geführt. Änderungen relevanter Policies, Berechtigungen und
  Sicherheitsinformationen lösen Invalidierung bzw. Neubewertung aus. Auch neue Verbote und zuvor nicht zutreffende
  Regeln werden berücksichtigt; eine bloße Liste der ursprünglich erlaubenden Regeln genügt nicht. Bei unvollständiger
  Abhängigkeitsanalyse wird konservativ ein größerer Bereich invalidiert.
- b) Ereignisse werden dauerhaft und wiederaufnehmbar verarbeitet. Duplikate, Reihenfolgewechsel, verlorene
  Benachrichtigungen und Neustarts dürfen keine ältere Erlaubnis reaktivieren. Fristbasierte Neubewertung und begrenzte
  Gültigkeit sichern gegen ausgebliebene Ereignisse ab. Neue Entscheidungen verwenden den wirksamen Stand gemäß LH-FA-50
  f); keine Cache-Verlängerung entzogener Rechte. Die Zusage nach LH-FA-50 a) und f), dass keine Zwischenspeicherung
  einen Entzug verzögert, gilt für jede Entscheidung des Frameworks. Ausgenommen ist allein die Verwendung einer
  ausgestellten externen Entscheidung durch den Enforcement Point für einen bereits eröffneten Zugriff, bis die
  Invalidierung bei ihm wirksam ist, spätestens bis zur Gültigkeitsgrenze nach c); die Ausnahme wird in LH-FA-50 a) und
  f) ausdrücklich genannt.
- c) Externe Enforcement Points werden authentisiert, autorisiert und an Mandant und Verwaltungsbereich gebunden.
  Entscheidungen sind gegen Verwechslung, Manipulation und unzulässige Wiederverwendung geschützt und an den
  vorgesehenen Zugriff gebunden. Der PEP prüft Gültigkeit und Auflagen vor Freigabe und während fortdauernder Zugriffe
  entsprechend seinem nachgewiesenen Vertrag. Bei Ausfall des PDP oder fehlendem Nachweis gibt es keine neue Freigabe;
  bestehende Freigaben enden spätestens an ihrer konservativen Gültigkeitsgrenze, sofern der PEP dafür nachweislich
  geeignet ist.
- d) Eine Neubewertung, die verweigert oder strengere Auflagen ergibt, löst die fachlich definierte Einschränkung oder
  Beendigung aus. Die Fachdomäne bestimmt die Maßnahmen; die Provisionierung nach LH-FA-05 oder die
  fachdomänenunabhängige nach LH-FA-62 kann dauerhafte Zieländerungen übernehmen, interaktive Maßnahmen nutzen geeignete
  Ports. Sicherheitsentzüge werden nicht durch fehlende gewöhnliche Policy-Erlaubnis blockiert, soweit sie ausdrücklich
  als Schutzmaßnahme nach k) autorisiert sind; technische Grenzen bleiben bestehen.
- e) Entscheidung, angeforderte Maßnahme, technische Bestätigung und verifizierte Wirkung sind getrennte Zustände.
  Unbekannte oder teilweise Wirkung, nicht erreichbare PEPs und verbleibende Exposition werden sichtbar und eskaliert.
  Verifiziert beendet ist ein Zugriff, wenn nachgewiesen ist, dass über den Enforcement Point mit ihm nichts mehr
  möglich ist. Vorgänge, die er vorher beim Ziel ausgelöst hat und die dort noch laufen können, sind verbleibende
  Exposition: Sie werden getrennt ausgewiesen und eskaliert, und sie sperren neue Freigaben nicht. Eine dauerhafte
  Zieländerung braucht ihren eigenen Wirkungsnachweis.
  Eine gesendete Nachricht oder API-Bestätigung allein beweist keinen Entzug. Keine Zusage sofortiger globaler
  Durchsetzung oder systemübergreifender Atomarität. Ein bereits begonnener Zugriff kann bis zur wirksamen Einschränkung
  fortbestehen; diese Grenze ist dokumentiert.
- f) Nach Restore werden alte Entscheidungen nicht allein aufgrund wiederhergestellter Daten erneut gültig. Aktuelle
  autoritative Policy-, Freigabe- und Sicherheitsnachweise sowie ein gegen alte Entscheidungen wirksamer
  Wiederanlaufmechanismus sind Voraussetzung für neue Freigaben. Die wiederhergestellte Datenhaltung führt auch mit der
  bei der Initialisierung angewendeten Ablage nach LH-FA-02 nicht die im Verlustfenster entfernten Beziehungen,
  Attribute, Rollen und Stände eines Modells; dieser Stand ist nicht aktuell. Nach einem Restore, den der Betreiber bei
  der Initialisierung nach LH-FA-09 angibt, stellt das Framework deshalb in keinem Mandanten eine neue externe
  Entscheidung mit Erlaubnis aus, bis die Sperre externer Freigaben für den Mandanten freigegeben ist. Freigeben darf
  allein ein Principal, dem im Mandanten die Systemrolle `security-officer` nach LH-FA-38 g) zugeteilt ist, dem die
  Policy das ausdrücklich erlaubt (LH-FA-06 i)) und der die Bedingung nach LH-FA-06 j) erfüllt; die Freigabe ist eine
  entscheidende Handlung, erfolgt im laufenden Betrieb und ist auditiert. Bis dahin werden Anfragen mit Verweigerung
  beantwortet; Invalidierungen, Entzüge und Schutzoperationen nach k) laufen sofort, und die Authentisierung ist nicht
  gesperrt. Nach der Freigabe gilt der dann wirksame Stand; eine im Verlustfenster entfernte Beziehung, die bis dahin
  nicht erneut entfernt ist, trägt danach wieder Erlaubnisse. Ein Restore ohne Angabe ist für das Framework ein
  Neustart; die Sperre greift dann nicht. Nicht auflösbare Unsicherheit sperrt neue Freigaben; offene Entzüge bleiben
  sichtbar. LH-QA-08 ist einzubeziehen.
- g) Öffentliche versionierte Ports ermöglichen lokale Einbettung und externe Driving-/Driven-Adapter. Konkrete
  PEP-Produkte sind nicht vorgeschrieben. Konformität wird durch Testkit und simulierte externe Zugriffe nachgewiesen;
  reale Adapter müssen ihre Fähigkeiten im jeweiligen Produkt-, Versions-, Protokoll- und Konfigurationskontext
  nachweisen. Externer Adaptercode ist eine explizite Vertrauensgrenze.
- h) Vor Zugriffseröffnung prüft der PEP die Bindung, Frist und den aktuell erreichbaren autoritativen
  Invalidierungsstand; bei fehlender erforderlicher Prüfung keine neue Freigabe. Bereits bekannte Invalidierungen
  verhindern jede weitere Verwendung. Konkurrierende Entscheidungen, Bestätigungen und Invalidierungen besitzen eine
  eindeutige monotone Ordnungssemantik je Zugriff; ältere Nachrichten können weder eine neuere Sperre aufheben noch
  einen Entzug als Erfolg markieren. Unvermeidbare Laufzeit zwischen Prüfung und Wirkung ist als Expositionsgrenze
  auszuweisen; keine globale Atomarität.
- i) Der Lebenszyklus unterscheidet ausgestellt, eröffnet, fortdauernd, verlängert, abgelaufen, invalidiert, Beendigung
  angefordert, Wirkung unbekannt und verifiziert beendet. Verlängerung erfordert vollständige neue Prüfung.
  Fehlgeschlagene Schutzmaßnahmen werden dauerhaft verfolgt, begrenzt wiederholt, bei unklarem Ausgang quarantänisiert
  und nach vereinbarter Frist eskaliert; autorisierte manuelle Entscheidungen sind auditiert. Neue betroffene Freigaben
  bleiben gesperrt, solange die Sicherheitsgrenze nicht nachgewiesen ist. Eine manuelle Bestätigung ersetzt keinen
  Wirkungsnachweis.
- j) Wiederanlauf: Der autoritative Nachweis über wirksame Policy-, Vertrauens- und Sperrstände sowie
  Entscheidungsgenerationen steht in der bestehenden Ablage außerhalb der wiederherzustellenden Datenhaltung nach
  LH-FA-02; eine zweite Ablage entsteht nicht. Er verhindert Rollback. Sperrstände sind hier die eigenen Quellen- und
  Vertrauenssperren und die invalidierten Entscheidungen des Frameworks; Sicherheitssperren einer Identität folgen
  LH-FA-32. Bestätigt wird der aktuelle Stand bei der Initialisierung mit Restore-Angabe nach LH-FA-09; das braucht
  keine Authentisierung und keine Entscheidung der Policy, und ist die Ablage nicht lesbar, scheitert die
  Initialisierung. Die Bestätigung aus der Ablage deckt die eigenen Stände des Frameworks; für die übrigen Daten der
  Datenhaltung gilt nach einem angegebenen Restore die Sperre externer Freigaben nach f). Ohne nachweislich aktuellen
  Stand und wirksame Sperre alter Entscheidungsgenerationen keine neuen betroffenen Freigaben; gesperrt werden neue
  Freigaben, nicht Authentisierung und nicht Schutzoperationen nach k). Bereits laufende externe Zugriffe werden separat
  ermittelt und nachverfolgt; fehlende Erreichbarkeit bleibt Exposition. Die Wiederherstellung setzt keine sofortige
  externe Wirkung voraus. Das Recovery Time Objective nach LH-QA-08 b) gilt unverändert; der Abgleich mit der Ablage
  gehört zur bestätigten Konsistenzprüfung, die Ermittlung laufender externer Zugriffe nicht.
- k) Die Authentisierung und Prüfung von Quellen benötigt keine Entscheidung, die erst deren Ergebnis voraussetzt. Eng
  begrenzte, separat autorisierte und auditierte Schutzoperationen bleiben bei Ausfall gewöhnlicher Policy möglich; sie
  dürfen keine Rechte erweitern. Eine Schutzoperation schränkt Rechte, Vertrauen oder Zugriffe allein ein, sperrt oder
  beendet sie und hebt kein Verbot auf. Autorisiert ist sie, wenn die freigegebene Konfiguration des Mandanten sie als
  Schutzoperation benennt und ein Principal sie auslöst, dem die Systemrolle `security-officer` nach LH-FA-38 g)
  zugeteilt ist und der die Bedingung nach LH-FA-06 j) erfüllt; abweichend von LH-FA-06 i) braucht sie keine Erlaubnis
  der Policy. Das Auslösen ist eine entscheidende Handlung; die Selbstausschlussregeln nach LH-FA-06 k) gelten, eine
  Freigabe durch eine zweite Person ist nicht verlangt. Die Schutzoperation ergänzt die Wege ohne Erlaubnis der Policy
  nach LH-FA-50 g). Sie wirkt allein im Mandanten des auslösenden Security Officers (LH-FA-36), auch gegenüber einer
  Quelle von Sicherheitsinformationen (LH-FA-60 a)) oder einem Vertrauensanker, die für mehrere oder alle Mandanten
  gelten; eine Schutzoperation mit Wirkung in einem anderen Mandanten wird abgewiesen. Mandantenübergreifend entzieht
  einen Vertrauensanker allein der Notfallentzug durch den Betreiber nach LH-FA-57 h). Dauerhafte Solländerungen
  nutzen die Provisionierung nach LH-FA-05 oder die fachdomänenunabhängige nach LH-FA-62; interaktive Sitzungs- und
  Entzugsoperationen sind keine automatisch wiederholbaren Sollobjekte.
  Unbekannte Wirkung wird vor erneuter nicht idempotenter Ausführung geklärt.

**Akzeptanzkriterien:**

- **Happy Path:** Ein simulierter PEP fordert eine Entscheidung an, erzwingt die Auflagen und meldet den Nachweis. Eine
  spätere Sperre löst Neubewertung und verifizierten Entzug aus.
- **Boundary:** Ein neues Verbot betrifft einen laufenden Zugriff, obwohl es in der ursprünglichen Erklärung nicht
  vorkam; der Zugriff wird invalidiert. Bei verlorener Nachricht endet die Freigabe spätestens an der nachgewiesenen
  Gültigkeitsgrenze.
- **Boundary:** Zwei Instanzen verarbeiten Ereignisse in anderer Reihenfolge; eine ältere Erlaubnis ersetzt keine neuere
  Invalidierung. Bei strengeren Auflagen erfolgt keine unveränderte Fortsetzung.
- **Boundary:** Eine Schutzmaßnahme scheitert wiederholt; nach der begrenzten Zahl von Versuchen wird sie
  quarantänisiert und nach der vereinbarten Frist eskaliert, und neue betroffene Freigaben bleiben bis zum
  Wirkungsnachweis gesperrt.
- **Boundary (verbleibende Exposition):** Gegeben: Ein entzogener Zugriff, der beim Ziel einen Vorgang ausgelöst hat,
  der dort noch läuft, und keine offene dauerhafte Zieländerung für dasselbe Subjekt und dieselbe Ressource. Wenn: Der
  Enforcement Point weist nach, dass über ihn mit diesem Zugriff nichts mehr möglich ist. Dann: Der Zugriff ist
  verifiziert beendet, der Vorgang ist als verbleibende Exposition ausgewiesen und wird, besteht sie fort, nach der
  vereinbarten Frist eskaliert, und eine neue Entscheidung für dasselbe Subjekt und dieselbe Ressource ist wegen des
  beendeten Zugriffs nicht gesperrt. Ohne diesen Nachweis bleibt sie gesperrt.
- **Negative:** Ein PEP kann Aufzeichnung oder Ablauf nicht erzwingen; keine Freigabe. Ein Entzug scheitert oder bleibt
  ungewiss; kein verifizierter Erfolg, verbleibende Exposition wird gemeldet.
- **Negative:** Eine Entscheidung wird für andere Ressource, Aktion, Mandant oder Zugriff wiederverwendet; sie wird
  abgewiesen. Nach Restore wird eine alte Erlaubnis nicht reaktiviert.
- **Negative (Restore):** Gegeben: Eine Beziehung, aus der für einen Principal eine Erlaubnis folgt, wird im
  Verlustfenster entfernt; die Datenhaltung wird mit Restore-Angabe wiederhergestellt. Wenn: ein PEP für diesen und
  einen anderen Principal eine Entscheidung anfordert, ein Principal ohne die Systemrolle freizugeben versucht und
  danach der Security Officer freigibt. Dann: stellt das Framework vor der Freigabe keine Erlaubnis aus, sondern
  Verweigerungen, eine Invalidierung läuft sofort, der Freigabeversuch ohne Systemrolle wird abgewiesen und auditiert,
  und nach der Freigabe entscheidet das Framework nach dem dann wirksamen Stand; die Freigabe steht im Audit.
- **Negative:** Ein nicht authentisierter PEP oder ein PEP eines fremden Mandanten bzw. Verwaltungsbereichs fordert eine
  Entscheidung an oder meldet einen Nachweis; die Anfrage wird abgewiesen und auditiert.
- **Negative:** Bei nicht auswertbarer Policy löst ein Principal mit `security-officer` eine Schutzoperation aus; eine
  einschränkende gelingt und ist auditiert, eine, die ein Recht erweitern oder ein Verbot aufheben würde, wird
  abgewiesen, und ein Principal ohne die Systemrolle löst keine aus.
- **Boundary (Reichweite):** Gegeben: Eine Quelle von Sicherheitsinformationen Q, die nach LH-FA-36 a) für die
  Mandanten A und B gilt. Wenn: der Security Officer von A eine Schutzoperation gegen Q auslöst und danach eine mit
  Wirkung in B auslösen will. Dann: wirkt die erste allein in A, und in B gelten die Aussagen von Q unverändert; die
  zweite wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert.
- **Boundary (Reichweite eines Vertrauensankers):** Gegeben: Ein Vertrauensanker V, der nach LH-FA-36 a) für die
  Mandanten A und B gilt, und je ein gültiger Nachweis mit V in A und in B. Wenn: der Security Officer von A eine
  Schutzoperation auslöst, die das Vertrauen in V sperrt. Dann: wird der Nachweis mit V in A nicht mehr angenommen und
  der in B weiter angenommen, und die Schutzoperation steht allein im Audit von A.
- **Negative:** Nach Restore ist der Nachweis in der Ablage nicht lesbar; die Initialisierung scheitert, und es entsteht
  keine Freigabe.

**Out-of-Scope:** Eigene Gateways, Firewalls, Session-Proxies, globale sofortige Entzugsgarantie, produktspezifische
Adapterimplementierungen.

---

#### LH-FA-52 — Zugriffsangebote: Zugriff auf einzelne Objekte

**Beschreibung:** Neben Rollen kann der Zugriff auf ein einzelnes Objekt beantragt werden, etwa die Mitarbeit in einem
Projekt. Ein [Zugriffsangebot](#glossar-zugriffsangebot) legt je Mandant fest, welche Beziehungsart zwischen einer
Identität und Objekten eines Typs so beantragt wird und wer genehmigt. Der Zugriff selbst ist diese Beziehung des
Objektmodells; Rechte, Konten und Zuordnungen folgen aus ihr wie aus jeder Beziehung (LH-FA-50, LH-FA-05).

- a) Ein Zugriffsangebot ist ein Objekt eines Framework-Typs in einem Mandanten mit Name, Beschreibung, einer im Code
  deklarierten Beziehungsart, deren eines Ende Identitäten sind und die das Framework nicht selbst führt,
  Genehmigungskennzeichen (Default gesetzt), Genehmigungsstufen, zulässigen Identitätsarten (Default allein `PERSON`),
  optional einer Höchstdauer, einer Anzeigeangabe der Zielobjekte und Feldern einer Typerweiterung. Je Mandant und
  Beziehungsart gibt es höchstens eines.
- b) Anlegen, Ändern und Löschen sind berechtigt, auditiert und versioniert und werden erst mit der Freigabe durch eine
  zweite Person wirksam, wie bei Rollen (LH-FA-38 f)); niemand gibt eine Änderung frei, solange eine Identität seiner
  Person einen Zugriff aus dem Angebot hat oder beantragt. Ein Angebot mit offenen Anfragen wird nicht gelöscht.
  Bestehende Beziehungen bleiben von Änderungen unberührt.
- c) Die Genehmigungsstufen folgen LH-FA-47 d); an die Stelle der Rollenverantwortlichen treten die Verantwortlichen des
  Zielobjekts, also die Identitäten, die über eine im Angebot benannte Beziehungsart mit ihm verbunden sind, etwa als
  Eigentümer. Verlangt eine Stufe die Verantwortlichen des Zielobjekts und hat es keine wirksame, wird der Antrag
  abgewiesen. Niemand legt eine Identität der eigenen Person als verantwortlich für ein Zielobjekt fest (LH-FA-06 k)),
  und wer eine Verantwortliche zuletzt gesetzt hat, entscheidet über keine Anfrage zu diesem Zielobjekt (wie LH-FA-47
  c)). Zustimmen und das Ausführen der Anfrage gelten für Zustimmende und von ihnen Vertretene nicht deshalb als
  Änderung zu eigenen Gunsten (LH-FA-50 h)), weil sie dadurch Rechte an der begünstigten Identität oder an dieser
  Beziehung gewinnen; an der begünstigten Identität heißt an ihr selbst und ihren Attributen. Gewinnen sie ein Recht an
  einem anderen Objekt oder das Recht, andere Beziehungen anzulegen oder zu entfernen, auch andere der begünstigten
  Identität, trifft ein Verbot gegen sie nicht mehr zu oder verlangt ihr Sollzustand ein Konto oder eine Zuordnung neu,
  wird abgewiesen. Für Verantwortliche, die festgelegt wurden, bevor ein Angebot ihre Beziehungsart nannte, kennt das
  System die festlegende Person nicht.
- d) Eine Zugriffsanfrage nennt statt der Rolle das Angebot und das Zielobjekt. Für sie gelten LH-FA-39 a) bis l)
  sinngemäß; je Identität, Angebot, Zielobjekt und Art ist höchstens eine offen. Ausgeführt wird sie, indem die
  Beziehung angelegt bzw. entfernt wird, gemeinsam mit dem Zustand der Anfrage oder gar nicht. Wird das Zielobjekt
  gelöscht, scheitert die offene Anfrage; ein Angebot mit offenen Anfragen wird nicht gelöscht (b)). Jede Anfrage
  braucht die Zustimmungen aller Stufen, auch auf ein Angebot ohne Genehmigungskennzeichen; ohne sie wird nichts gewährt
  oder entzogen. Das Kennzeichen betrifft allein das Anlegen ohne Anfrage (e)).
- e) Braucht das Angebot eine Genehmigung, wird das Anlegen einer Beziehung dieser Art ohne genehmigte Anfrage auf jedem
  Weg abgewiesen (Objektverwaltung, Regelkatalog, Prozess). Niemand legt eine solche Beziehung direkt für eine Identität
  der eigenen Person an. Das Entfernen bleibt nach der Policy zulässig; Beziehungen, die vor dem Angebot bestanden,
  bleiben.
- f) Ein Zugriff kann Beginn und Ende haben; bei einer Höchstdauer braucht er ein Ende (wie LH-FA-41 a) bis d)). Das
  Framework legt die Beziehung zum Beginn an und entfernt sie zum Ende, idempotent und nach einem Ausfall nachgeholt.
- g) Beim Austritt oder Löschen der Identität entfernt das Framework die über Anfragen entstandenen Beziehungen, und
  offene Anfragen scheitern. Das Löschen eines Zielobjekts folgt LH-FA-02.
- h) Zugriffe aus Angeboten sind Gegenstand der Rezertifizierung (LH-FA-42) und der Berechtigungsberichte (LH-FA-43);
  ein Entzug in der Rezertifizierung entfernt die Beziehung.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein freigegebenes Angebot „Mitglied eines Projekts“ mit der Stufe Verantwortliche des
  Zielobjekts, ein Projekt mit Eigentümerin E und eine Identität I. Wenn: I die Mitgliedschaft beantragt und E zustimmt.
  Dann: besteht die Beziehung, die Rechte daraus gelten, Anfrage und Genehmigung sind auditiert, und der Bericht nennt
  den Zugriff.
- **Negative (Angebot ohne Genehmigungskennzeichen):** Gegeben: Ein freigegebenes Angebot ohne Genehmigungskennzeichen.
  Wenn: eine Person den Zugriff für sich beantragt und niemand anderes zustimmt, auch bis zum Verfall. Dann: entsteht
  keine Beziehung, ihre eigene Zustimmung wird abgewiesen und auditiert; mit der Zustimmung der bestimmten anderen
  Person entsteht sie.
- **Boundary (Frist):** Gegeben: Ein genehmigter Zugriff mit Beginn und Ende und eine steuerbare Uhr, mit einem Ausfall
  über das Ende hinaus. Wenn: Beginn und Ende erreicht werden. Dann: besteht die Beziehung genau dazwischen, und nach
  dem Wiederanlauf ist sie genau einmal entfernt.
- **Negative (direkt):** Gegeben: Ein Angebot mit Genehmigung. Wenn: ein berechtigter Principal, eine Regel oder ein
  Prozess die Beziehung ohne Anfrage anlegt. Dann: wird jeder Weg ohne Zustandsänderung abgewiesen und auditiert.
- **Negative (eigene Entscheidung):** Gegeben: Eine Anfrage, deren Antragstellerin oder Begünstigte Verantwortliche des
  Zielobjekts ist, und eine, bei der der Zustimmende die Verantwortliche selbst gesetzt hat. Wenn: sie entscheiden.
  Dann: wird jede Entscheidung abgewiesen und auditiert.
- **Boundary (Austritt):** Gegeben: Eine Identität mit einem Zugriff aus einer Anfrage und einer offenen Anfrage. Wenn:
  sie austritt. Dann: ist die Beziehung entfernt und die Anfrage gescheitert.
- **Boundary (Rechte der Zustimmenden):** Gegeben: Ein Modell, nach dem Eigentümer eines Projekts dessen Mitglieder
  lesen dürfen, eines, nach dem sie mit der Aufnahme zusätzlich ein anderes Objekt ändern dürfen, und eines, nach dem
  sie damit andere Beziehungen des Mitglieds anlegen oder entfernen dürfen. Wenn: die Eigentümerin eine Mitgliedschaft
  genehmigt. Dann: gelingt das im ersten Fall, und in den beiden anderen wird die Zustimmung abgewiesen und auditiert.
- **Boundary (Freigabe):** Gegeben: Ein vorgelegtes neues Zugriffsangebot und zwei berechtigte Personen. Wenn: vor der
  Freigabe ein Zugriff daraus beantragt wird, die zweite Person es freigibt und danach beantragt wird. Dann: wird der
  erste Antrag abgewiesen, und der zweite wird angenommen.
- **Negative (Angebot):** Gegeben: Offene Änderungen eines Angebots, ein bestehendes Angebot mit offener Anfrage und ein
  weiteres für dieselbe Beziehungsart. Wenn: die vorlegende Person freigibt, auch über einen zweiten Principal, eine
  Person freigibt, die selbst einen Zugriff aus dem Angebot hat bzw. beantragt hat, das Angebot mit der offenen Anfrage
  gelöscht und das zweite Angebot angelegt werden soll. Dann: wird jede Anfrage mit einer eindeutigen Fehlerkennung
  abgewiesen und auditiert, und die Angebote bleiben unverändert.
- **Boundary (Zielobjekt gelöscht):** Gegeben: Eine offene Anfrage zu einem Zielobjekt ohne bestehende Beziehung. Wenn:
  das Zielobjekt gelöscht wird. Dann: ist die Anfrage mit dem Grund „Zielobjekt gelöscht“ gescheitert, ohne Beziehung,
  und das Scheitern ist mit dem Auslöser „System“ im Audit.

**Out-of-Scope:** Funktionstrennung über Zugriffsangebote (LH-FA-40 gilt für Rollen); Beziehungen, an denen keine
Identität beteiligt ist; Zugriff auf alle Objekte eines Teilbaums mit einem Antrag; technische Konten, Geräte, Lizenzen
und andere Gegenstände außerhalb des Objektmodells.

---

#### LH-FA-53 — SAP SuccessFactors als führende Quelle

**Beschreibung:** [SAP SuccessFactors](#glossar-sap-successfactors) ist eine führende Quelle (LH-FA-45): Ein
ausgelieferter Adapter liest ihren Vollbestand (Randbedingung: LH-RB-17).

- a) Es gelten die Regeln von LH-FA-45. Je Person liefert der Adapter höchstens einen Datensatz, auch bei mehreren
  Beschäftigungsverhältnissen. Personen ohne Beschäftigungsverhältnis, etwa Angehörige, liefert er nicht,
  ebenso wenig ein Beschäftigungsverhältnis eines Bewerbers, dessen Einstellung im Onboarding nicht abgeschlossen ist.
  Voraussetzung ist ein Mandant, der Personen und Beschäftigungsverhältnisse in Employee Central führt; das gilt auch
  für LH-FA-54.
- b) Welche Objekte und Felder die Quelle liest, auch eigene, und mit welchem Auswahlwert, etwa welcher Art einer
  E-Mail-Adresse, legt die Abbildung der Quelle fest. Der Adapter setzt dafür keine bestimmte Konfiguration des
  Mandanten in SAP SuccessFactors voraus. Nennt die Abbildung ein Objekt oder Feld, das der Mandant nicht führt,
  scheitert der Lauf ohne Änderung. Gibt es für eine Angabe einer Person mehrere gewählte Sätze mit verschiedenen
  Werten oder mehrere Beschäftigungsverhältnisse ohne ein vorrangiges mit verschiedenen Werten, wird ihr Datensatz
  abgewiesen; geraten wird nicht. Vorrangig ist das einzige laufende Beschäftigungsverhältnis, unter mehreren
  laufenden das in SAP SuccessFactors als vorrangig gekennzeichnete, ohne laufendes das zuletzt beendete. Das
  Austrittsdatum wird nach c) zusammengefasst; das Eintrittsdatum kommt wie jede andere Angabe vom vorrangigen
  Beschäftigungsverhältnis.
- c) Die Quelle liefert Eintritts- und Austrittsdatum, auch künftige, soweit SAP SuccessFactors sie führt. Von zeitlich
  gestaffelten Angaben zählt der heute geltende Stand, ohne einen solchen der nächste künftige, sonst der letzte
  vergangene. Welches Feld das Austrittsdatum trägt, legt die Abbildung fest; es gilt als letzter Tag (LH-FA-48 c)).
  Beendet ist ein Beschäftigungsverhältnis, dessen in Employee Central geführtes Enddatum vor dem Tag des Laufs liegt;
  maßgeblich dafür ist dieses Enddatum, nicht das gewählte Feld. Der Tag des Laufs ist der Kalendertag in der
  Zeitzone der Installation. Solange die Person ein nicht beendetes, auch künftiges,
  Verhältnis hat, liefert der Adapter ein Austrittsdatum nur, wenn jedes nicht beendete im gewählten Feld eines trägt,
  und dann das späteste. Sind alle beendet, liefert er immer eines: das späteste, wobei für ein Verhältnis ohne Wert im
  gewählten Feld sein Enddatum zählt. Das gilt gleich, welches Feld, auch ein eigenes, die Abbildung nennt; ein Feld,
  das nicht je Beschäftigungsverhältnis als Datum geführt wird, lässt den Lauf scheitern. Wird der Datensatz nach b)
  abgewiesen und setzt er ein Austrittsdatum erstmals oder zieht er es vor, wird allein dieses angewandt. Nicht zugesagt
  ist, dass SAP SuccessFactors künftig eintretende und ausgetretene Personen und künftige Austritte liefert.
- d) Der Vollbestand wird vollständig gelesen, oder der Lauf scheitert ohne Änderung; ein Teilbestand wird nie
  verwendet. Meldet die Schnittstelle eine Ratengrenze, wartet der Adapter begrenzt und scheitert danach. Findet der
  Adapter keine Beschäftigungsverhältnisse, etwa an einem Mandanten ohne Employee Central, oder kann er nicht erkennen,
  ob ein Beschäftigungsverhältnis das eines Bewerbers ist, scheitert der Lauf; abweichend von LH-FA-45 e) gilt ein
  leerer Bestand dieser Quelle nie als gelesen. Nicht zugesagt ist, dass die gelesenen Objekte denselben Zeitpunkt
  wiedergeben, und eine Dauer des Laufs.
- e) Der Adapter schreibt nie in SAP SuccessFactors. Adresse, Mandant der Schnittstelle und Zugangsdaten legt allein
  der Betreiber fest (LH-FA-45 a)). Pflichtkonfiguration „Rechte im Quellsystem begrenzen“: Die technische Identität
  hat allein lesende Rechte an dem, was die Abbildung braucht. Die Betreiberanleitung nennt sie; das System ersetzt und
  prüft sie nicht. Pflichtkonfiguration „OAuth-Client an die technische Identität binden“: Der OAuth-Client bzw. die
  Anmeldung ist in SAP SuccessFactors so gebunden, dass allein für diese eine technische Identität Zugriffstoken zu
  erlangen sind; eine Bindung, die weitere Benutzer zulässt, ist ausgeschlossen. Quelle und Ziel nutzen je
  einen eigenen Client. Voraussetzung ist diese Bindung; das System prüft sie nicht. Voraussetzung ist, dass die
  technische Identität jedes abgebildete Feld und die Eigenschaften, nach denen der Adapter Personen und
  Beschäftigungsverhältnisse auswählt (Kennzeichen und Klasse des Beschäftigungsverhältnisses, Enddatum,
  Kennzeichnung als vorrangig), jeder Person lesen darf; fehlt eine dieser Eigenschaften, scheitert der Lauf; ein ihr
  verborgener Wert kann wie ein leerer wirken und einen Austritt ausbleiben lassen, das zählen die Schutzschwellen
  nicht.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine freigegebene Quelle auf SAP SuccessFactors, deren erster Lauf angewandt ist, und seitdem
  eine neue Person mit künftigem Eintritt, bei einer verknüpften eine geänderte dienstliche E-Mail-Adresse der in der
  Abbildung gewählten Art und ein geändertes eigenes Feld. Wenn: zwei Läufe erfolgen. Dann: legt der erste die neue
  Identität im Zustand `PLANNED` an und übernimmt beide Änderungen, und der zweite meldet alle als unverändert.
- **Boundary (Austritt und zeitlich gestaffelte Angaben):** Gegeben: Eine verknüpfte Person, deren einziges
  Beschäftigungsverhältnis im abgebildeten Feld ein künftiges Austrittsdatum trägt, eine künftig eintretende, deren
  abgebildete Angabe erst künftig gilt, und eine mit einer heute und einer künftig geltenden. Wenn: ein Lauf erfolgt.
  Dann: erhält die erste das Austrittsdatum und bleibt bis dahin aktiv, die zweite die künftige Angabe und die dritte
  die heute geltende.
- **Boundary (Austritt bei weiterlaufendem Verhältnis):** Gegeben: Zwei Personen mit zwei laufenden
  Beschäftigungsverhältnissen, bei denen allein das vorrangige im abgebildeten Austrittsfeld, bei der zweiten einem
  eigenen, ein Datum trägt, und eine Abbildung mit einem Austrittsfeld, das nicht je Verhältnis geführt wird. Wenn: je
  ein Lauf erfolgt. Dann: liefert der erste für beide kein Austrittsdatum, und der zweite scheitert ohne Änderung.
- **Negative (Bewerber und ohne Employee Central):** Gegeben: Ein Bewerber mit nicht abgeschlossener Einstellung, ein
  Mandant ohne Employee Central und eine technische Identität, die das Kennzeichen des Bewerbers nicht lesen darf. Wenn:
  je ein Lauf erfolgt. Dann: entsteht für den Bewerber keine Identität, und die beiden anderen Läufe scheitern mit einer
  Fehlerkennung ohne Änderung.
- **Boundary (Austritt nach beendeten Verhältnissen):** Gegeben: Verknüpfte Personen: wiedereingestellt, mit einem
  alten beendeten ohne Wert im gewählten Feld und einem neuen beendeten mit Datum; mit zwei laufenden, eines mit Datum;
  mit allen beendet und ohne Wert; mit einem beendeten und einem künftigen ohne Wert; mit allen beendet und einer nicht
  eindeutigen anderen Angabe. Wenn: ein Lauf erfolgt. Dann: erhält die erste das Datum des neuen, die zweite keines,
  die dritte das späteste Enddatum, die vierte keines, und bei der fünften wird allein das Austrittsdatum angewandt und
  der Datensatz abgewiesen.
- **Boundary (mehrere Beschäftigungsverhältnisse):** Gegeben: Eine Person mit einem beendeten und einem laufenden und
  eine mit zwei laufenden Beschäftigungsverhältnissen ohne ein vorrangiges, die sich in einem abgebildeten Feld
  unterscheiden. Wenn: ein Lauf erfolgt. Dann: liefert er für die erste einen Datensatz ohne Austrittsdatum; der der
  zweiten ist abgewiesen, und sie wird nicht als verschwunden geführt.
- **Boundary (Seiten und Ratengrenze):** Gegeben: Mehr Personen, als eine Antwortseite fasst, und eine Schnittstelle,
  die eine Ratengrenze meldet, einmal vorübergehend und einmal dauerhaft. Wenn: Läufe erfolgen. Dann: liest der erste
  jede Person genau einmal, und der zweite scheitert ohne Änderung.
- **Negative (Teilbestand):** Gegeben: Eine fehlende Folgeseite, eine Antwort ohne bestätigte gleichbleibende
  Seitenfolge, ein abgebildetes Feld, das der Mandant nicht führt, und ungültige Zugangsdaten. Wenn: je ein Lauf
  erfolgt. Dann: scheitert jeder mit einer eindeutigen Fehlerkennung ohne Änderung, und niemand wird als verschwunden
  geführt.
- **Negative (nur lesend):** Gegeben: Läufe und Probeläufe der Quelle. Wenn: die Aufrufe an der Schnittstelle erfasst
  werden. Dann: ist keiner schreibend.
- **Boundary (Betreiberanleitung):** Gegeben: Die Betreiberanleitung der Release-Dokumentation. Wenn: sie geprüft wird
  und die Pflichtkonfiguration „Rechte im Quellsystem begrenzen“ oder „OAuth-Client an die technische Identität binden“
  fehlt. Dann: schlägt das Release-Gate fehl.

**Out-of-Scope:** Delta- oder Ereignisübernahme; Bewerber und Angehörige als Identitäten; Objekte, für die die
Schnittstelle keine gleichbleibende Seitenfolge bestätigt, etwa generische Objekte; das Anlegen von
Organisationseinheiten; Mandanten ohne Employee Central; andere Personalprodukte.

---

#### LH-FA-54 — SAP SuccessFactors als Provisionierungsziel

**Beschreibung:** SAP SuccessFactors ist ein Provisionierungsziel (LH-FA-05 f)): Ein Connector ändert Angaben an
vorhandenen Personen und ihren Benutzern und verifiziert sie durch Lesen (Randbedingung: LH-RB-17).

- a) Gegenstand ist allein das Ändern: das Setzen und Ersetzen eines Werts, auch eines noch nicht gesetzten, etwa einer
  dienstlichen E-Mail-Adresse oder eines Benutzernamens. Fehlt dafür der Satz, der den Wert trägt, etwa eine
  E-Mail-Adresse der gewählten Art, legt der Connector ihn an. Er legt nie eine Person, ein Beschäftigungsverhältnis
  oder einen Benutzer an, aktiviert, deaktiviert und löscht keine, ordnet nichts zu, entzieht nichts, löscht keinen
  Satz und entfernt keinen Wert: Hat die Identität für ein abgebildetes Attribut keinen Wert, bleibt das Feld
  unverändert. Zeitlich gestaffelte Angaben und die Objekte, die Person und Beschäftigungsverhältnis begründen, schreibt
  er nicht, ebenso wenig einen inaktiven Benutzer. Die Ausnahmen für dieses Ziel (LH-FA-02, LH-FA-05 p), LH-FA-32)
  gelten für den ausgelieferten Connector unter der ihm vorbehaltenen Zielart. Voraussetzung ist, dass keine eigene
  Implementierung unter dieser Zielart angebunden wird; das System erkennt eine solche nicht.
- b) Welche Objekte und Felder er schreibt, auch eigene, und mit welchen Auswahlwerten, legt die Abbildung des Ziels
  fest (Freigabe: LH-FA-05 l)). Vor dem Schreiben prüft das System gegen die Metadaten des Mandanten, dass Objekt und
  Feld vorhanden und änderbar sind und beim Anlegen eines Satzes jedes Pflichtfeld bedient ist; sonst schreibt der
  Auftrag nichts und endet im dauerhaften Fehlerstatus (LH-FA-05 d)).
- c) Der Connector sendet allein Schreibvorgänge, die nach der Beschreibung der Schnittstelle nur das Genannte ändern;
  ein Schreiben, das vorhandene Sätze oder Zeitscheiben als Ganzes ersetzt oder löscht, sendet er nie.
- d) Es gelten die gesperrten Felder nach LH-FA-05 e). Ein Attribut lässt sich außerdem nicht auf einen Schlüssel eines
  Objekts legen; als Abgleichsmerkmal, das allein gelesen wird, darf ein Schlüssel dienen. Der Benutzername ist nur mit
  Freischaltung abbildbar.
- e) Kein Kreislauf: Eine Angabe, die eine führende Quelle desselben Mandanten aus SAP SuccessFactors liest und bei
  jedem Lauf verwendet (geführtes Attribut, Korrelationsmerkmal, Eintritts- und Austrittsdatum, Organisationseinheit,
  Vorgesetzte), schreibt der Connector nicht. Wird die Abbildung des Ziels oder die Konfiguration der Quelle vorgelegt
  oder freigegeben und träfe beides zusammen, wird abgewiesen. Als dieselbe Angabe gilt alles, was nicht nachweislich
  verschieden ist; zwei verschiedene Arten einer E-Mail-Adresse sind verschieden. Nicht zugesagt ist, dass das System
  Angaben erkennt, die SAP SuccessFactors selbst ineinander überträgt, und die Angaben eines eigenen Adapters oder
  Connectors prüft.
- f) Welche Person gemeint ist, bestimmt das Abgleichsmerkmal der Abbildung (Default: die Personenkennung). Trifft es
  keine Person, wird nichts angelegt, und der Auftrag endet im dauerhaften Fehlerstatus; trifft es mehrere, kommt der
  Auftrag in Quarantäne. Als Konto dieses Ziels gilt eine Person mit Beschäftigungsverhältnis samt ihren Benutzern,
  nicht ein Bewerber mit nicht abgeschlossener Einstellung; auch inaktive Benutzer zählen beim Finden. Übernommen
  wird sie allein nach LH-FA-05 j). Findet ein Auftrag, der schreiben soll, keine Beschäftigungsverhältnisse in Employee
  Central, etwa an einem Mandanten ohne dieses, endet er im Fehler, und die Bestandsaufnahme scheitert dann. Für eine
  Identität in `DISABLED` oder `DELETED` wird nichts gelesen.
- g) Erfolgreich ist ein Auftrag nur, wenn jedes verlangte Feld bestätigt und durch Lesen verifiziert ist. Meldet die
  Schnittstelle für einen Satz einen Fehler, auch bei insgesamt erfolgreicher Antwort, gilt dieser Teil als
  gescheitert.
- h) Die Pflichtkonfiguration „Rechte im Ziel begrenzen“ (LH-FA-05 e)) gibt der technischen Identität zum Schreiben
  allein Rechte an den abgebildeten Feldern, kein Recht, alle Objekte zu schreiben oder Beschäftigtendaten zu
  importieren. Voraussetzung ist, dass kein anderer Abgleich von SAP SuccessFactors die geschriebenen Felder
  überschreibt. Pflichtkonfiguration und Voraussetzung ist auch hier „OAuth-Client an die technische Identität binden“
  (LH-FA-53 e)); das System prüft sie nicht.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine vorhandene, zugeordnete Person ohne dienstliche E-Mail-Adresse und eine freigegebene
  Abbildung ohne eigene Angabe zum Abgleichsmerkmal, die ein Attribut auf die Adresse einer gewählten Art, eines auf ein
  eigenes Feld und freigeschaltet eines auf den Benutzernamen legt. Wenn: der Auftrag läuft. Dann: sind die drei Werte
  gesetzt und durch Lesen verifiziert, und alle anderen Felder und Sätze der Person sind unverändert.
- **Boundary (Wiederholung):** Gegeben: Eine Person mit E-Mail-Adressen mehrerer Arten und mehreren Zeitscheiben anderer
  Angaben. Wenn: der Auftrag nach einem Timeout wiederholt wird. Dann: entsteht kein zweiter Satz, und kein nicht
  genannter Satz und keine Zeitscheibe ist geändert.
- **Boundary (Teilfehler):** Gegeben: Eine Schnittstelle, die für einen von zwei Sätzen einen Fehler meldet und
  insgesamt Erfolg. Wenn: der Auftrag läuft. Dann: gilt er nicht als erfolgreich und endet nach LH-FA-05 d).
- **Boundary (Lebenszyklus):** Gegeben: Eine Identität mit verwaltetem Konto in SAP SuccessFactors. Wenn: sie
  nacheinander unter jedem Grund deaktiviert wird, die Löschfrist abläuft und sie gelöscht wird. Dann: gibt es keinen
  schreibenden Aufruf, die Person im Ziel ist unverändert, und das Löschen gelingt.
- **Boundary (leeres Attribut):** Gegeben: Ein abgebildetes Attribut ohne Wert und ein Feld mit Wert im Ziel. Wenn: der
  Auftrag läuft. Dann: bleibt der Wert, und kein Aufruf entfernt ihn.
- **Negative (keine oder mehrere Personen):** Gegeben: Ein Abgleichsmerkmal, das keine Person, allein eine Person ohne
  Beschäftigungsverhältnis, allein einen Bewerber bzw. zwei Personen trifft. Wenn: der Auftrag läuft. Dann: wird nichts
  angelegt und nichts geschrieben; er endet in den ersten drei Fällen im dauerhaften Fehlerstatus und im vierten in
  Quarantäne.
- **Negative (inaktiver Benutzer, ohne Employee Central):** Gegeben: Eine Person, deren Benutzer inaktiv ist, mit
  abgebildetem Benutzernamen, und ein Mandant, an dem keine
  Beschäftigungsverhältnisse zu finden sind. Wenn: je ein Auftrag für eine aktive Identität und am zweiten eine
  Bestandsaufnahme laufen. Dann: wird nichts geschrieben, die Aufträge enden im Fehler, und die Bestandsaufnahme
  scheitert.
- **Negative (eigener Connector):** Gegeben: Ein eigener Connector unter eigener Zielart für ein anderes Ziel, das weder
  anlegt noch deaktiviert noch löscht, mit verwaltetem Konto und Zuordnung. Wenn: die Identität austritt und gelöscht
  werden soll. Dann: verlangt der Auftrag den Entzug wie an jedem Ziel ohne Deaktivieren, und das Konto hindert das
  Löschen, solange es die Bedingungen aus LH-FA-02 nicht erfüllt.
- **Boundary (Betreiberanleitung):** Gegeben: Die Betreiberanleitung ohne die Pflichtkonfiguration „OAuth-Client an die
  technische Identität binden“. Wenn: sie geprüft wird. Dann: schlägt das Release-Gate fehl.
- **Negative (Metadaten):** Gegeben: Ein nicht vorhandenes, ein nicht änderbares Feld und ein anzulegender Satz mit
  einem nicht bedienten Pflichtfeld. Wenn: je ein Auftrag läuft. Dann: wird nichts geschrieben, und jeder endet im
  dauerhaften Fehlerstatus.
- **Negative (gesperrt):** Gegeben: Abbildungen, die ein Attribut auf einen Objektschlüssel, auf das Löschkennzeichen,
  auf ein Objekt des Beschäftigungsverhältnisses, auf eine zeitlich gestaffelte Angabe und ohne Freischaltung auf den
  Benutzernamen legen. Wenn: sie vorgelegt und, wo die Abweisung die Metadaten braucht, ausgeführt werden. Dann: wird
  keine von ihnen im Ziel wirksam; jede endet mit einer eindeutigen Fehlerkennung.
- **Negative (Kreislauf):** Gegeben: Eine freigegebene Quelle, die die E-Mail-Adresse einer Art führt, und eine
  freigegebene Abbildung des Ziels, die den Benutzernamen schreibt. Wenn: eine Abbildung vorgelegt wird, die diese
  Adresse schreibt, und eine Konfiguration der Quelle, die den Benutzernamen führt. Dann: werden beide abgewiesen; eine
  Abbildung, die die Adresse einer anderen Art schreibt, wird angenommen.

**Out-of-Scope:** Anlegen, Aktivieren, Deaktivieren und Löschen von Personen, Beschäftigungsverhältnissen und Benutzern;
das Entfernen von Werten und Sätzen; zeitlich gestaffelte Angaben; Rollen, Berechtigungen und Passwörter; die Verwaltung
der Anmeldung; Onboarding-Dienste;
Mandanten ohne Employee Central; andere Personalprodukte.

---

### 3.2 Nachweis durch die Referenzanwendung und die Testaufbauten

Anforderungen an den Nachweis: Sie legen fest, wie die Funktionen und Qualitäten des Frameworks geprüft werden. Träger
sind die Referenzanwendung und die Testaufbauten ([Glossar](#6-glossar):
[Referenzanwendung](#glossar-referenzanwendung), [Testaufbau](#glossar-testaufbau)); die Zusage bleibt beim Framework.

#### LH-FA-22 — End-to-End-Tests für die Kompositionen des Nachweises

**Beschreibung:** Vollständige generische Framework-Abläufe werden vom öffentlichen Driving Port bis zum autoritativen
Objektzustand, Audit, Outbox, Prozess und simulierten externen Zielsystem mit **denselben fachlichen
Szenariodefinitionen** für die Basiskomposition und jede weitere Komposition der Referenzanwendung geprüft. Die
Basiskomposition muss ohne Kubernetes, Messaging-Broker oder Temporal testbar sein; jede weitere Komposition erhält
zusätzliche Infrastruktur-/Netzwerkprüfungen. Was als Lauf gegen eine Komposition zählt, legt LH-QA-21 fest. Die Läufe
gegen die Basiskomposition und jede weitere Komposition sind in jedem Release Release-Gate.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein generisches Objekt wird erstellt und regelgesteuert geändert, nach derselben fachlichen
  Szenariodefinition. Wenn: das Szenario auf der Basiskomposition und jeder weiteren Komposition ausgeführt wird.
  Dann: liefern alle denselben normalisierten Objektzustand, dieselben fachlichen Entscheidungen und dieselben
  externen Wirkungen.
- **Boundary:** Gegeben: Ein asynchroner Prozess. Wenn: die Prüfung auf sein Ergebnis wartet. Dann: wartet sie
  zustandsbasiert bis zu einem dokumentierten, versionierten Deadline-Budget und vergleicht keine instabilen technischen
  Zeitstempel oder internen Event-Reihenfolgen.
- **Negative:** Gegeben: Eine Komposition erzeugt einen abweichenden fachlichen Effekt oder eine fehlende
  Audit-/Outbox-Wirkung, oder ein Lauf gegen eine Komposition fehlt, ist nicht ausgeführt oder fehlgeschlagen, oder ein
  Test wird ohne Laufnachweis als bestanden markiert. Wenn: die E2E-Suite läuft. Dann: blockiert das Gate.

**Out-of-Scope:** UI-Tests und konkrete Joiner-Mover-Leaver-Fachprozesse der IAM-/IGA-Anwendung.

---

#### LH-FA-23 — Wiederanlauf-, Sicherheits-, Release- und Mandantentrennungs-E2E

**Beschreibung:** Verbindliche E2E-Fälle decken Regelpaket-Freigabe, Snapshot-Pinning, Fehler/Wiederanlauf, Idempotenz,
konkurrierende Änderungen, unberechtigte Zugriffe, Audit und Secret-Redaction ab. Release-Gates unterscheiden schnelle
Smoke-Läufe der Basiskomposition, vollständige Suiten für die Basiskomposition und jede weitere Komposition der
Referenzanwendung sowie zusätzliche Infrastrukturtests der weiteren Kompositionen; die vollständigen Suiten und die
Infrastrukturtests sind in jedem Release Release-Gate. Zu den Infrastrukturtests gehören Ausfall und Wiederanlauf nach
LH-QA-08 d). Pflichtfälle prüfen die Mandantentrennung der Installation mit mehreren Mandanten (LH-FA-36, LH-FA-37):
Zugriffe über die Mandantengrenze hinweg, ein fehlender Mandantenkontext und ein gesperrter Mandant. Die Zugriffe über
die Mandantengrenze umfassen auch Rollen, Zugriffsanfragen, Ausnahmen, Rezertifizierungskampagnen und
Berechtigungsberichte mit den Personen im Export (LH-FA-38 bis LH-FA-43 und LH-FA-52), die Abfrage der Zuordnungen von
Principals (LH-FA-24 j)), die Abfrage zurückgehaltener Aufträge (LH-FA-55 i)), Notfallentzug und Schutzoperation eines
Security Officers gegenüber einem Vertrauensanker bzw. einer Quelle, die auch für einen anderen Mandanten gilt
(LH-FA-57 h), LH-FA-61 k)), sowie führende Quellen mit ihren Berichten, Bestandsaufnahmen und Ausnehmungen,
Organisationseinheiten, Vorgesetzte und verantwortliche Identitäten (LH-FA-45 bis LH-FA-49).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein Provisionierungsauftrag wird nach simuliertem Crash wiederholt. Wenn: der Wiederanlauf
  abgeschlossen ist. Dann: ist genau eine fachliche Wirkung entstanden; Zustand, Audit und Outbox bleiben konsistent.
- **Boundary (Mandantentrennung):** Gegeben: Zwei Mandanten A und B einer Installation und ein Principal, der nur in A
  berechtigt ist. Wenn: er im Kontext von B auf ein Objekt von B zugreift und im Kontext von A über die Kennung eines
  Objekts von B zugreift. Dann: wird der erste Zugriff verweigert, und der zweite verhält sich wie der Zugriff auf ein
  nicht vorhandenes Objekt; in beiden Fällen ohne Datenleck, Mutation oder Ereignis in B.
- **Boundary (Mandantenkontext und Sperre):** Gegeben: Ein Aufruf ohne Mandantenkontext und ein Aufruf im Kontext eines
  gesperrten Mandanten. Wenn: sie verarbeitet werden. Dann: werden beide mit einer eindeutigen Fehlerkennung abgewiesen,
  bevor ein Zugriff auf Daten erfolgt, ohne Mutation und ohne Ereignis.
- **Negative:** Gegeben: Ein unberechtigter Request oder ein manipuliertes Regelpaket. Wenn: er bzw. es in der E2E-Suite
  verarbeitet wird. Dann: entsteht weder eine Mutation noch ein Outbox-Auftrag noch ein externer Effekt; entsteht eine
  solche Wirkung, schlägt der E2E-Test fehl.
- **Negative (Release-Freigabe):** Gegeben: Ein Fall zur Mandantentrennung oder eine Suite gegen eine Komposition fehlt,
  ist nicht ausgeführt, fehlgeschlagen oder ohne Laufnachweis. Wenn: eine Release-Freigabe angefordert wird. Dann: wird
  sie verweigert; ein nicht ausgeführter Pflichtfall wird weder als bestanden gewertet noch stillschweigend
  übersprungen.

**Out-of-Scope:** Ersatz von Unit-, Port-Contract-, Security-Negativ- oder Performance-Tests.

---

## 4. Nichtfunktionale Anforderungen und Randbedingungen

### 4.1 Framework: Qualitätsanforderungen

Qualitätsanforderungen an das Framework (§1, Abgrenzung), etwa zu Sicherheit, Zuverlässigkeit, Leistung, Wartbarkeit
und Betrieb. Die Referenzanwendung kommt hier nur als Träger einer Messung vor.

#### LH-QA-01 — Sicherheit: ausschließlich deklarative Kundenlogik

- **Anforderung:** Keine vom Kunden eingereichten Skripte, SQL-Fragmente, Binärplugins, dynamische Klassen oder nicht
  freigegebenen Funktionsaufrufe werden ausgeführt; jeder Ausdruck hat Positivliste, Typprüfung und Ressourcenbudget.
  Das gilt auch für Kontextbedingungen und Auflagen der dynamischen Policy (LH-FA-58 bis LH-FA-61) und für Ableitungen,
  Abbildungen und Entscheidungen der fachdomänenunabhängigen Provisionierung (LH-FA-62 d)).
- **Messmethode:** Automatisierte Positiv-/Negativtests mit erlaubten Funktionen sowie Shell-/SQL-/Reflection-Payloads;
  Publish muss unzulässige Konstrukte zurückweisen, ohne sie auszuführen.

#### LH-QA-02 — Zuverlässigkeit und Wiederanlauf

- **Anforderung:** Nach bestätigter Objektmutation dürfen Objektzustand, Outbox-Ereignis und fachlicher Audit-Nachweis
  nicht auseinanderfallen; Queue-Aufträge müssen nach Neustart erneut zustellbar sein; Outbox-Ereignisse werden
  mindestens einmal zugestellt (Grenze bei einem Messaging-Broker: LH-FA-04); die Ereignisverarbeitung der Neubewertung
  ist nach einem Neustart wiederaufnehmbar, und Duplikate und Reihenfolgewechsel reaktivieren keine Erlaubnis (LH-FA-61
  b)).
- **Messmethode:** Integrationstest mit erzwungenem Prozessabbruch vor/nach Commit und erneutem Worker-Start;
  Datenbankzustand, Outbox und Queue gegen erwartete Zustände vergleichen; dazu ein Fall mit doppelt und in anderer
  Reihenfolge zugestellten Ereignissen der Neubewertung, nach dem keine ältere Erlaubnis wieder gilt.

#### LH-QA-03 — Observability und Datenschutz

- **Anforderung:** Das Framework exportiert in der Referenzanwendung und in jeder weiteren Komposition Traces, Metriken
  und Logs über die in LH-RB-03 vorgegebene Telemetrie-Schnittstelle; Telemetrie enthält keine Passwörter, Tokens,
  vollständigen Attributwerte oder sonstige Geheimnisse, auch keine privaten Schlüssel, vollständigen Tokens und
  Zertifikatsinhalte der Nachweisprofile (LH-FA-57 e)) und keine Evidenzrohdaten der dynamischen Policy (LH-FA-58 bis
  LH-FA-61).
- **Messmethode:** End-to-End-Test mit Test-Empfänger der Telemetrie; Korrelation über HTTP, Events und Worker
  nachweisen; Payload-Scanner mit synthetischen Secrets, privaten Schlüsseln, Tokens, Zertifikatsinhalten und
  Evidenzrohdaten muss null Treffer ergeben.

#### LH-QA-04 — Architekturkonformität: Schichtung und Abhängigkeitsrichtung

- **Anforderung:** Domain-Module sind unabhängig von Frameworks, Adaptern, Datenbank-Clients, Messaging-Clients und
  Telemetrie-Clients; Driving Adapters rufen Inbound Ports auf, Driven Adapters implementieren Outbound Ports. Die
  Durchsetzung vor der Übernahme einer Änderung in den Hauptzweig und die Behandlung von Ausnahmen regelt LH-QA-19.
- **Messmethode:** Abhängigkeitsprüfung des Build-Systems und automatisierte Import-/Architekturtests; bewusst
  eingeführte verbotene Abhängigkeit muss den Check fehlschlagen lassen.

#### LH-QA-05 — API-Performance

- **Anforderung:** Im Lastprofil der Messmethode liegt das 95. Perzentil der Antwortzeit bei
  Einzelobjekt-Leseoperationen (Abruf eines Objekts über seine Identität) unter 200 ms und bei Einzelobjekt-Mutationen
  (Änderung eines Attributs mit erwarteter Version, wie im Happy Path von LH-FA-02) unter 500 ms, ohne externe
  Provisionierungsdauer. Die Werte gelten für die Referenzanwendung und jede weitere Komposition; für andere Anwendungen
  sind sie nicht zugesagt, und der Nachweis weist die Messwerte als Messung der Referenzanwendung aus. Die Messung der
  Referenzanwendung in der Basiskomposition und in jeder weiteren Komposition ist in jedem Release Release-Gate: Eine
  fehlende, nicht ausgeführte oder die Werte verfehlende Messung blockiert die Veröffentlichung. Die Fehlerrate je
  Operationsart liegt im Lastprofil der Messmethode unter 1 %; ab 1 % blockiert die Messung die Veröffentlichung.
- **Messmethode:** Reproduzierbarer Lasttest mit 1.000.000 Objekten zu je 10 Attributen, einer Mischung aus 90 % Lesen
  und 10 % Schreiben bei 100 Requests/s über 15 Minuten nach Cache-Warmup, auf einem CI-Runner mit 4 vCPU und 16 GB
  Arbeitsspeicher mit der Datenhaltung der Referenzanwendung; für jede weitere Komposition wird dieselbe Messung mit
  demselben Lastprofil, Runner und derselben Ressourcenaufteilung wiederholt, wobei die Komposition mit ihrer
  Datenhaltung an die Stelle der Referenzanwendung tritt. Die Zugriffe sind über alle Objekte gleichverteilt. Der
  Lastgenerator läuft getrennt von Anwendung und Datenhaltung (anderer Rechner oder dokumentierte feste
  Ressourcenaufteilung des Runners). Was eine Messung darüber hinaus braucht, etwa Broker, Workflow-Engine, deren
  Datenhaltung und die Ablage (LH-FA-02), erhält feste, im Ergebnisprotokoll genannte Ressourcen außerhalb des Anteils
  von Anwendung und Datenhaltung. Der Messbestand wird so geladen, dass die Manipulationserkennung (LH-QA-13) ihn wie im
  Betrieb deckt, und das Ergebnisprotokoll nennt den Ladeweg. Die ausgelieferte Policy entscheidet aus einem
  Berechtigungsmodell mit Rollen, vererbten Beziehungen, Verboten und Bedingungen, dessen Zusammensetzung das
  Ergebnisprotokoll nennt. Authentisierung, Policy-Prüfung und Audit einschließlich der Manipulationserkennung
  (LH-QA-13) sind im Lastpfad aktiv. Anfragen, die mit einem Fehler enden (auch ein Versionskonflikt), zählen mit ihrer
  Dauer in das Perzentil; Ergebnisprotokoll mit Perzentilen je Operationsart und der Fehlerrate. Gegenprobe des Gates:
  Ein Ergebnis an der Grenze (200 ms beim Lesen, 500 ms bei der Mutation), eines mit anderem Lastprofil, Messbestand
  oder anderer Umgebung und eine Gate-Konfiguration mit anderen Werten lassen das Gate fehlschlagen. Ein Lauf, in dem
  jede Anfrage schnell scheitert, lässt das Gate fehlschlagen.

#### LH-QA-06 — Skalierbarkeit und Queue-Verarbeitung

- **Anforderung:** Bei 10.000 unabhängigen Recalculation-Jobs erreicht der Durchsatz mit zwei Workern mindestens das
  1,6-Fache des Durchsatzes mit einem Worker (80 % Effizienz), ohne Ergebnisabweichungen oder doppelte wirksame
  Änderungen; die Quote gilt nur für parallelisierbare Aufträge. Ein Provisionierungsauftrag erreicht das Zielsystem
  im 95. Perzentil in unter 60 Sekunden ab seiner Erzeugung; die Erzeugung ist der Commit des Auftrags, das Erreichen
  der erste Aufruf des Connectors am Zielsystem (lesend oder schreibend), unabhängig davon, ob dieser Aufruf gelingt.
  Aufträge, die nach LH-FA-05 vor dem Zielaufruf enden (Verletzung der Rechtegrenze, Auftrag auf ein nicht verwaltetes
  Zielobjekt), erreichen das Zielsystem nie und sind nicht Teil der Messung. Die Messung ist in jedem Release
  Release-Gate: Eine fehlende, nicht ausgeführte oder die Werte verfehlende Messung blockiert die Veröffentlichung.
- **Messmethode:** Vergleichstest mit einem und zwei Worker-Replikaten bei identischem Datensatz und derselben Umgebung
  wie LH-QA-05, mit aktiver Audit-Manipulationserkennung (LH-QA-13); die Beschleunigung ist der Median aus 5 Läufen;
  Durchsatz, Fehler, Duplikatwirkungen und Queue-Restbestand messen. Die Dauer bis zum Zielsystem wird gegen ein
  Fake-Zielsystem mit Effektjournal im Lastprofil von LH-QA-05 gemessen, wobei jede zehnte Mutation einen
  Provisionierungsauftrag erzeugt; das Ergebnisprotokoll nennt Zahl der Aufträge und Perzentil, und Aufträge, deren
  erster Aufruf scheitert, zählen mit ihrer Dauer bis zu diesem Aufruf mit. Gegenprobe des Gates: Eine Beschleunigung
  unter dem 1,6-Fachen, ein Perzentil der Dauer bis zum Zielsystem von 60 Sekunden, ein Lauf mit anderem Datensatz und
  eine Gate-Konfiguration mit anderen Werten lassen das Gate fehlschlagen.

#### LH-QA-07 — Berechtigungsisolation

- **Anforderung:** Ein nicht autorisierter Akteur darf keine fremden oder geschützten Objekte/Attribute über API,
  Eventpayloads, Fehlermeldungen oder Berechtigungsabfragen (LH-FA-51) auslesen, auch nicht über die Grenze eines
  Mandanten der Installation hinweg; Deny-by-default gilt für alle Zugriffe (Lesen und Schreiben). Das gilt auch für
  Quellen-, Signal- und Entscheidungsregister der dynamischen Policy (LH-FA-58 bis LH-FA-61).
- **Messmethode:** Rollenmatrix-basierte Negativtests für Lesen, Schreiben, Listen, Referenzen und Fehlermeldungen;
  Zugriffe eines Principals eines Mandanten auf Objekte, Listen, Referenzen, Ereignisse und Fehlermeldungen eines
  anderen Mandanten derselben Installation, ebenso auf seine Rollen, Zugriffsanfragen, Rezertifizierungskampagnen und
  Berechtigungsberichte sowie führende Quellen, Bestandsaufnahmen, Organisationseinheiten, Vorgesetzte und
  verantwortliche Identitäten (Mandantentrennung, LH-FA-23, LH-FA-36); die Antwort auf ein Objekt eines anderen
  Mandanten gleicht der auf ein nicht vorhandenes Objekt. Dazu Negativtests der Erklärungen, Stapel und Listen nach
  LH-FA-51 und der Rechte aus Beziehungen über die Mandantengrenze (LH-FA-50). Dazu Negativtests, dass kein Mandant über
  den Pfad oder Zugang einer führenden Quelle (LH-FA-45 a)) oder den Verweis auf Zugangsdaten eines Ziels (LH-FA-05 i))
  auf Daten oder Ziele eines anderen zugreift, und über die Zuordnungen der Principals (LH-FA-24). Dazu der Vertragsfall
  der Driving Adapter zur Bindung des Mandanten an die Authentisierung (LH-FA-36 a)).

#### LH-QA-08 — Betrieb und Wiederherstellbarkeit

- **Anforderung:** Persistente Daten sind durch dokumentierte Backup-/Restore-Verfahren wiederherstellbar; ein Restore
  muss Konsistenz von Objekten, Schemaversionen, Outbox, Audit und Jobs erhalten, und zwar so, dass die Prüfung nach
  LH-QA-13 nach dem Restore ohne Manipulationsbefund besteht.
  - a) Ein Restore ist ein dokumentiertes, selbst als Audit-Ereignis erfasstes Vorgehen: Der Verlust von
    Audit-Ereignissen bis zum Recovery Point Objective ist zulässig und wird als Lücke ausgewiesen (LH-FA-06, LH-QA-13);
    eine Löschung personenbezogener Daten nach dem Stand der Sicherung wird erneut angewendet (LH-RB-12), ebenso eine
    Einschränkung nach dem Stand der Sicherung (LH-FA-55, LH-FA-62 j)). Der Restore betrifft die ganze Installation und
    ist im Audit jedes Mandanten erfasst (LH-FA-06 f)). Zum Vorgehen gehört die Restore-Angabe bei der Initialisierung
    (LH-FA-09).
  - b) Das Recovery Point Objective beträgt höchstens 5 Minuten, das Recovery Time Objective höchstens 1 Stunde; beide
    gelten für den Totalausfall der Datenhaltung. Datenverlust entsteht nur in der Datenbank, abgesehen von den Grenzen
    beim Messaging-Broker (LH-FA-04); Outbox-Ereignisse werden mindestens einmal zugestellt (LH-QA-02).
  - c) Das Framework legt Backup und Wiederherstellung nicht fest; die Werte werden für die
    Referenzanwendung eingehalten und nachgewiesen, für andere Anwendungen gibt es keine Zusage.
  - d) Fällt in einer weiteren Komposition eine Instanz oder ein Nachbardienst aus, arbeitet die Komposition nach der
    Rückkehr ohne Eingriff einer Person weiter. Kein bestätigter Command geht verloren, und die Ereignisse werden nach
    LH-QA-02 zugestellt, ohne doppelte fachliche Wirkung (LH-FA-23). Nachbardienste sind die Dienste, an die die
    Komposition anbindet: Messaging-Broker, Workflow-Engine, die Datenbank der Ablage (LH-FA-02), Identity Provider,
    Zielsysteme und der Empfänger der Telemetrie; sie kehren mit ihrem Datenbestand zurück. Die Datenhaltung ist
    ausgenommen, für ihren Totalausfall gilt b). Es gelten die Grenzen, die dieses Lastenheft an anderer Stelle zieht:
    Was seine Wiederholungen während des Ausfalls erschöpft, läuft nicht von selbst weiter: Ein Auftrag in Quarantäne
    bzw. im dauerhaften Fehlerstatus braucht die manuelle Entscheidung (für die Provisionierung LH-FA-05 d)); in einem
    Ziel ohne Eigentumsnachweis endet eine Anlage, deren Antwort im Ausfall verloren ging, ohne erschöpfte Wiederholung
    im dauerhaften Fehlerstatus (LH-FA-05 k)); eine Prozessinstanz, deren Retry-Policy erschöpft ist, bleibt
    gescheitert; versandte Ereignisse, deren Aufbewahrungsfrist während eines Stillstands abläuft, wirken nicht in
    Prozessen und Verbrauchern, die Neuberechnung unterbleibt dadurch nicht (LH-FA-04), und die Grenzen beim
    Messaging-Broker gelten (LH-FA-04); während eines Ausfalls der Ablage bedient eine neu gestartete
    Instanz nichts (LH-FA-09). Aufrufe, die während eines Ausfalls abgewiesen werden, sind nicht bestätigt;
    Telemetriedaten sind weder Command noch Ereignis.
- **Messmethode:** Wiederherstellung in isolierter Testumgebung mit dem Datenumfang von LH-QA-05; referenzielle
  Konsistenz und Replay-/Idempotenzverhalten prüfen. Das RPO ist der Zeitversatz zwischen der letzten bestätigten
  Mutation vor dem Abbruch der Datenhaltung und dem letzten wiederhergestellten Stand; das RTO die Zeit vom Beginn der
  Wiederherstellung (Erkennung des Ausfalls und Entscheidung zählen nicht) bis zur bestätigten Konsistenzprüfung; beide
  als gemessene Werte im Ergebnisprotokoll ausweisen. Zur Konsistenzprüfung gehören die Prüfung nach LH-QA-13 mit
  ausgewiesener Restore-Lücke, ein Fall, in dem eine Absicherung im Verlustfenster liegt, und ein Fall mit einer
  Löschung nach dem Stand der Sicherung. Ausfall und Wiederanlauf (d)) werden in jedem Release gegen jede weitere
  Komposition geprüft, als Release-Gate: Je Service der Komposition fällt eine Instanz aus, und je Nachbardienst nach d)
  fällt der Dienst während laufender Verarbeitung aus und kehrt zurück. Der Test greift außer in Ausfall und Rückkehr
  nicht ein, wartet zustandsbasiert bis zu einem dokumentierten, versionierten Deadline-Budget und vergleicht Zustand,
  Audit, Ereignisse und Wirkungen mit den bestätigten Commands. Gegenprobe: Ein entfernter Fall oder ein verlorenes
  Ereignis lässt das Gate fehlschlagen. Zur Konsistenzprüfung gehört außerdem ein Restore-Fall mit einer
  Sicherheitssperre, einem Austritt, einer gelösten Zuordnung und einer beendeten Zuweisung im Verlustfenster
  (LH-FA-55). Nach der Initialisierung ist jede Einschränkung vor der ersten bedienten Anfrage wirksam; kein offener
  Auftrag aus dem Sicherungsstand aktiviert ein Konto oder ordnet ein Recht zu, das sie entziehen; ein erlaubender
  Auftrag wartet bis zur Freigabe, ein Entzug läuft sofort, beides durch Lesen im Ziel verifiziert. Gegenproben: Ein
  fehlender Eintrag im Einschränkungsprotokoll wird als Rückstand gemeldet, eine Freigabe durch einen Principal ohne die
  Systemrolle wird abgewiesen, und ein abgewiesener Austritt wird bei der Initialisierung nicht vollzogen; ein
  entfernter Fall lässt das Gate fehlschlagen. Das Anwenden des Einschränkungsprotokolls liegt im vorhandenen Schritt
  der Initialisierung vor der bestätigten Konsistenzprüfung und zählt zum RTO; die Freigabe (LH-FA-55 h)) folgt im
  laufenden Betrieb und zählt nicht dazu. Die zusätzliche Dauer einer Einschränkung durch das Schreiben in die Ablage
  (LH-FA-55 c)) fällt unter die Messung nach LH-QA-05. Dazu ein Restore-Fall mit einem nach der Sicherung entfernten
  Vertrauensanker und einem gesperrten Nachweis: Nach der Initialisierung mit Restore-Angabe wird keiner von beiden
  angenommen (LH-FA-57 c), h)). Ebenso ein Restore-Fall der dynamischen Policy: Eine alte externe Entscheidung wird
  nicht reaktiviert, und bis zur Freigabe der Sperre externer Freigaben entsteht keine neue Erlaubnis (LH-FA-61 f), j)).
  Ebenso ein Restore-Fall der fachdomänenunabhängigen Provisionierung ohne IAM: Ein im Verlustfenster vollzogener Entzug
  wird nicht allein aus dem alten Sollzustand wieder eingerichtet, bis die Sperre autorisiert aufgelöst ist (LH-FA-62
  j)).

#### LH-QA-09 — Betrieb in einem JVM-Prozess ohne verteilte Infrastruktur

- **Anforderung:** Alle Kernfunktionen des Frameworks sind innerhalb eines einzelnen JVM-Prozesses aufrufbar. Verteilte
  Laufzeitkomponenten sind Adapter, die der Anwender nicht einbinden muss, und die Komposition bildet die Anwendung; der
  Betrieb in einem JVM-Prozess ist kein reiner Demo- oder Testmodus.
- **Messmethode:** CI-Test der monolithischen Referenzanwendung ohne Kubernetes, Broker oder Workflow-Server;
  Ausführung der funktionalen Konformitätssuite einschließlich Neustart- und Wiederanlaufszenario.

#### LH-QA-10 — Betriebsmodellübergreifende Konformität

- **Anforderung:** Für identische, versionierte Regelpakete, Anfangszustände und fachliche Eingaben liefern die
  Basiskomposition und jede weitere Komposition der Referenzanwendung nach Abschluss aller ausstehenden Aufträge
  identische kanonische fachliche Ergebnisse; der Vergleich ist in jedem Release Release-Gate (LH-FA-11).
- **Messmethode:** Parametrisierte gemeinsame Testfälle mit Ergebnis-Diff für Objektzustand, Regelentscheidung,
  Fehlercode und Abhängigkeitseffekte; absichtliche Abweichung muss den Quality Gate fehlschlagen lassen.

#### LH-QA-11 — Zentralität und Regeltransparenz

- **Anforderung:** Jede kundenspezifische fachliche Entscheidung ist auf eine veröffentlichte Regeldefinition und
  Version zurückführbar. Regeländerungen lassen sich vor Aktivierung validieren und simulieren; technische Connectoren
  führen Entscheidungen nur aus.
- **Messmethode:** Automatisierte Prüfungen für Snapshot-Pinning, Entscheidungsprotokolle, Simulation ohne Seiteneffekt,
  Abhängigkeitsanalyse und verbotene Geschäftslogik in Adaptern.

#### LH-QA-12 — Threat-Model-Abdeckung und Security-Gates

- **Anforderung:** Jede produktive Trust Boundary und jeder privilegierte Datenfluss muss einem versionierten Threat
  Model zugeordnet sein; jede als hoch/kritisch eingestufte Bedrohung benötigt eine geprüfte Gegenmaßnahme oder eine
  ausdrückliche, befristete Risikoakzeptanz des Security Owners (höchstens 90 Tage, einmal um höchstens 90 Tage
  verlängerbar). Die Risikoakzeptanz ist durch Signatur nachgewiesen (LH-QA-18 d)), und für sie gilt die Betriebsart
  nach LH-QA-18 f); eine weitere Akzeptanz derselben Bedrohung ist die Verlängerung.
- **Messmethode:** Review der DFDs, Bedrohungs-IDs und Traceability-Matrix; CI prüft fehlende Pflichtfelder/Referenzen,
  jede Vertrauensgrenze und jeden Datenfluss des Modells ohne zugeordnete Bedrohung sowie abgelaufene, zweimal
  verlängerte und nicht gültig unterschriebene Risikoakzeptanzen. Gegenproben: eine neue Vertrauensgrenze und ein neuer
  Datenfluss ohne Bedrohung lassen die Prüfung scheitern; eine von der antragstellenden Person selbst genehmigte
  Risikoakzeptanz lässt sie im Zwei-Personen-Betrieb scheitern und ist im Ein-Personen-Betrieb zulässig und als
  Selbstfreigabe ausgewiesen. Fachliches Security-Review bleibt erforderlich.

#### LH-QA-13 — Regelpaket-Integrität, Privilegientrennung und Audit-Integrität

- **Anforderung:** Veröffentlichte Pakete sind unveränderlich und gegen Manipulation verifizierbar.
  - a) Privilegierte Regeländerungen erfordern getrennte Rollen für Erstellung und Freigabe; die Engine akzeptiert keine
    ungeprüften Snapshots.
  - b) Audit-Ereignisse sind append-only (LH-FA-06): Ein erfasstes Ereignis wird nicht geändert oder gelöscht; Änderung
    oder Löschung über den Anwendungspfad wird abgelehnt und erfasst; ein Ablauf ist nur durch das dokumentierte, selbst
    als Ereignis erfasste Aufbewahrungsverfahren zulässig; Manipulation am Speicher ist erkennbar: Jede nachträgliche
    Veränderung, Entfernung oder Einfügung außerhalb des Aufbewahrungsverfahrens wird bei der Prüfung gemeldet, soweit
    das Ereignis vor der letzten Absicherung erfasst wurde ([Glossar](#6-glossar):
    [Absicherung](#glossar-absicherung-audit), [Prüfung](#glossar-pruefung-audit)); ein verfahrensgemäß entferntes
    Ereignis lässt die Prüfung der übrigen Ereignisse bestehen.
  - c) Die Absicherung erfolgt mindestens täglich (Abstand höchstens 24 Stunden) und bei jedem Lauf des
    Aufbewahrungsverfahrens; fällt sie aus, werden die Ereignisse weiter erfasst, die Absicherung wird nachgeholt, und
    der Ausfall und der betroffene Zeitraum werden gemeldet. Eine gefälschte, fehlende oder in ihrer Reihenfolge
    lückenhafte Absicherung wird ebenfalls gemeldet.
  - d) Ein Restore (LH-QA-08) ist ein dokumentiertes, als Audit-Ereignis erfasstes Vorgehen: Die dabei verlorenen
    Ereignisse bis zum Recovery Point Objective sind als Lücke ausgewiesen, werden nicht als Manipulation gemeldet, und
    nach dem Restore entsteht eine neue Absicherung.
  - e) Die Aufbewahrungsdauer beträgt mindestens 12 Monate im Online-Speicher, danach bleibt ein Ereignis im Archiv bis
    zum Ablauf der regulatorischen Frist (LH-FA-06).
  - f) Absicherung und Prüfung gelten je Mandant (LH-FA-06 f), g)): Ein Befund nennt den Mandanten, die Absicherung
    eines Mandanten deckt kein Ereignis eines anderen, und ihr Schlüssel gehört genau einem Mandanten. Für das [Audit
    der Installation](#glossar-audit-installation) gelten b) bis e) entsprechend, mit eigenem Schlüssel.
  - g) Für Änderungen der Vertrauenskonfiguration der Identitätsnachweise (LH-FA-57 a)) gelten die Audit-Integrität
    nach b) und die Privilegientrennung nach a): Erstellung und Freigabe einer Änderung sind getrennt. Ausgenommen von
    der getrennten Freigabe sind der Notfallentzug nach LH-FA-57 h) und die Schutzoperation nach LH-FA-61 k). Für die
    Quellen-, Signal- und Entscheidungsregister der dynamischen Policy (LH-FA-58 bis LH-FA-61) gilt die
    Audit-Integrität nach b); ihre Isolation regelt LH-QA-07.
- **Messmethode:** Manipulations-, Rollenmissbrauchs-, Replay- und Snapshot-Wechseltests, auch für Änderungen der
  Vertrauenskonfiguration (g)); Nachweis eines Audit-Eintrags ohne Secret-Inhalte; Negativtest, der ein bestehendes
  Audit-Ereignis über den Anwendungspfad zu ändern und zu löschen versucht (Ablehnung und Erfassung des Versuchs
  prüfen), Prüfung, dass nur das Aufbewahrungsverfahren Ereignisse nach Ablauf der regulatorischen Frist entfernt und
  die Entfernung wie die Überführung ins Archiv als Ereignis erfasst wird, sowie ein Prüfverfahren am Speicher
  (Online-Speicher und Archiv), das eine nachträgliche Veränderung, Entfernung oder Einfügung außerhalb des
  Aufbewahrungsverfahrens und eine gefälschte, fehlende oder lückenhafte Absicherung meldet und nach einem Lauf des
  Aufbewahrungsverfahrens für die verbleibenden Ereignisse ohne Befund besteht; Fälle: ein Ereignis nach der letzten
  Absicherung (nicht gemeldet und als nicht erkennbar ausgewiesen), ein Ausfall der Absicherung, und ein Restore mit
  einer Absicherung im Verlustfenster (ausgewiesene Lücke ohne Manipulationsbefund, eine Veränderung außerhalb der Lücke
  wird gemeldet), und zwei Mandanten, von denen nur im Audit des einen ein Ereignis verändert wird (Befund nur für
  diesen Mandanten), eine mit dem Schlüssel eines anderen Mandanten erzeugte Absicherung (gemeldet) und die Prüfung
  eines gelöschten Mandanten mit erhaltenem Schlüssel der Absicherung.

#### LH-QA-14 — Ressourcengrenzen und sichere Fehler

- **Anforderung:** Die Rule Engine setzt konfigurierbare, testbare Limits für Auswertungsschritte, Laufzeit, Rekursion
  und Datenvolumen (Eingabe, Zwischen- und Ausgabewerte) gegen dokumentierte, versionierte Grenzwerte durch. Bei
  Grenzverletzung erfolgt ein sicherer Abbruch ohne partielle fachliche Mutation. Die Grenzen gelten auch für
  Kontextbedingungen und Auflagen der dynamischen Policy (LH-FA-58 bis LH-FA-61); eine Grenzverletzung führt dort zu
  keiner Freigabe.
- **Messmethode:** Negativtests mit übergroßen, tief verschachtelten und zyklischen Eingaben; keine Teilmutation und
  strukturierte Fehlercodes. Die Grenzwerte sind dokumentiert und versioniert; ihre Überschreitung ist der
  Prüfgegenstand. Die Prüfung der Grenzen für Schritte, Rekursion und Datenvolumen ist in jeder Komposition mit
  identischem Ergebnis wiederholbar; ob und wann ein Abbruch durch die Laufzeitgrenze erfolgt, ist nicht Teil des
  Paritätsvergleichs; die Paritätsläufe verwenden nur die deterministischen Grenzen (Schritte, Rekursionstiefe,
  Datenvolumen), die Laufzeitgrenze wird je Komposition einzeln geprüft.

#### LH-QA-15 — Modulgrenzen und Dependency-Hygiene

- **Anforderung:** Öffentliche BLF-Artefakte haben dokumentierte API- und Abhängigkeitsgrenzen; es gibt keine
  Modulzyklen. Der generische Kern hängt nicht von IAM, Spring, Micronaut, Kafka, NATS, Kubernetes oder technischen
  Adaptern ab. Die Adapter jeder Komposition verwenden denselben Engine-Kern. Die Module der Nachweisprofile (LH-FA-56),
  der dynamischen Policy (LH-FA-58 bis LH-FA-61) und der fachdomänenunabhängigen Provisionierung (LH-FA-62) hängen nicht
  von IAM-Modulen und nicht von NET- oder PAM-Modulen ab; der BLF-Kern hängt nicht von der Provisionierung ab.
- **Messmethode:** Abhängigkeitsgraph des Builds, Architekturregel-Tests, Fail-Fixtures mit verbotener Abhängigkeit und
  Conformance-Tests für die Basiskomposition und jede weitere Komposition der Referenzanwendung.

#### LH-QA-16 — Veröffentlichungsqualität und Kompatibilität

- **Anforderung:** Ein Release enthält ein gültiges Maven BOM mit ausschließlich publizierten BLF-Artefakten,
  vollständige Maven-Metadaten, unveränderliche Versionen und dokumentierte API-Kompatibilitätsentscheidungen.
- **Messmethode:** Vor der Veröffentlichung: Maven- und Gradle-Consumer-Smoke-Tests in isolierten Projekten gegen ein
  isoliertes Test-Repository, auch eines Verbrauchers der fachdomänenunabhängigen Provisionierung ohne IAM-Artefakte
  (LH-FA-62), API-Diff gegen letzte freigegebene Version, auch der Verträge der Nachweisprofile (LH-FA-21, LH-FA-56),
  POM/BOM- und Artefakt-Repository-Prüfung einschließlich Signatur (LH-FA-19) und Lizenzangabe (LH-RB-15); Release-Gate
  blockiert bei Fehlern. Nach der Veröffentlichung: dieselben Consumer-Smoke-Tests über die Repository-Adresse der
  Release-Dokumentation und der Dateivergleich nach LH-RB-13 b).

#### LH-QA-17 — SBOM-Vollständigkeit und Rückverfolgbarkeit

- **Anforderung:** 100 % der tatsächlich publizierten Framework-Artefakte besitzen einen nachprüfbaren
  SBOM-/Metadaten-Nachweis nach Artefakttyp; jedes veröffentlichte JAR besitzt eine maschinenlesbare SBOM.
  Aggregierte Release-SBOM und Artefaktliste stimmen überein.
- **Messmethode:** Schema-/Referenzvalidierung, Vergleich gegen Publikationsmanifest und Artefakt-Digests, negativer
  Tampering-Test.

#### LH-QA-18 — Supply-Chain-Gates und Ausnahmedisziplin

- **Anforderung:** Keine Release-Freigabe bei nicht bewerteten Policy-Verstößen, ungültiger Signatur/Provenance oder
  unzulässiger Lizenz.
  - a) Ausnahmen sind durch den Security Owner genehmigt, auf betroffene Komponente und Version begrenzt und befristet:
    höchstens 90 Tage, einmal um höchstens 90 Tage verlängerbar; bei einer Schwachstelle mittlerer Schwere
    (CVSS-3.1-Basiswert 4,0 bis unter 7,0) höchstens 30 Tage, einmal um höchstens 30 Tage verlängerbar. Eine weitere
    Ausnahme zum selben Befund derselben Komponente und Version ist die Verlängerung. Eine Ausnahme kann einen
    Schwachstellenbefund (LH-FA-19) oder eine zur Klärung markierte Lizenz oder Zuordnung freigeben, nicht aber eine
    ungültige Signatur oder Provenance, einen Treffer in der Liste aktiv ausgenutzter Schwachstellen oder eine verbotene
    Lizenz.
  - b) Ohne gültige Ausnahme nach a) wird die Freigabe blockiert bei einer bekannten Schwachstelle mit einem
    CVSS-3.1-Basiswert ab 4,0, mit oder ohne verfügbare Korrektur, bei einer Schwachstelle ohne CVSS-3.1-Basiswert, bis
    ein solcher vorliegt, und bei einer zur Klärung markierten Lizenz oder Zuordnung. Auch mit Ausnahme wird sie
    blockiert bei einem Treffer in der Liste aktiv ausgenutzter Schwachstellen (KEV-Liste der US-Behörde CISA) und bei
    einer Lizenz, die AGPL, SSPL oder GPL ohne Classpath-Ausnahme ist. Eine Testinstanz, die nur im Testlauf als
    eigener Prozess läuft, nur über ihr Netzprotokoll angesprochen wird, in keinem veröffentlichten Artefakt und keinem
    Image liegt, das der Build erzeugt, nicht als Bibliothek eingebunden und vom Projekt nicht weitergegeben wird,
    blockiert wegen ihrer Lizenz nicht; der Lizenzbericht weist sie mit ihrer Lizenz aus. Ebenso blockieren in einem
    Image, das der Build erzeugt, die Betriebssystempakete nicht, die ein per Digest gepinntes Basis-Image mitbringt und
    die der Build unverändert lässt; der Lizenzbericht weist sie aus. Eigener Code, eingebundene Bibliotheken und alles,
    was der Build hinzufügt oder ändert, bleiben von der Sperre erfasst. Das Projekt veröffentlicht keine
    Container-Images (§5).
  - c) Der Vertrauensanker der Herkunftsnachweise ist die Identität des Build-Workflows (OIDC); bereits veröffentlichte
    Releases werden täglich neu bewertet, und bei einem Advisory der Schwere kritisch (Quelle: die Advisory-Datenbasis
    des Release-Prozesses) erscheint binnen 7 Tagen ein Release mit Korrektur.
  - d) Ausnahmen nach a), Risikoakzeptanzen (LH-QA-12) und die gemeinsame Freigabe eines inkompatiblen Release
    (LH-FA-17) sind durch eine Signatur der genehmigenden Rolle nachgewiesen, geprüft gegen einen eigenen
    Vertrauensanker der Genehmigungen, der vom Anker nach c) getrennt ist; ohne gültige Signatur gilt eine Genehmigung
    nicht. Nicht zugesagt ist, dass das Gate die Verwahrung der Schlüssel und den Schutz dieses Ankers prüft.
  - e) Die Advisory- und Lizenzdaten, die die Prüfung nutzt, darunter die KEV-Liste, werden vor der Prüfung auf Herkunft
    und Unversehrtheit geprüft: Der Release-Prozess hat sie über eine geprüfte Verbindung von den benannten Quellen
    bezogen, und sie sind seit dem Bezug unverändert; sonst gibt es keine Freigabe.
  - f) Für die Genehmigungen nach d) gilt eine [Betriebsart](#glossar-betriebsart-genehmigungen); Vier-Augen-Regeln im
    laufenden System berührt sie nicht. Vorgabe ist der Zwei-Personen-Betrieb: Antragsteller und Genehmiger sind
    verschiedene Personen, und die gemeinsame Freigabe eines inkompatiblen Release kommt von zwei verschiedenen
    Personen. Im Ein-Personen-Betrieb darf der Genehmiger der Antragsteller sein, und eine Person darf Release-Manager
    und Security Owner zugleich sein und die Signaturen beider Rollen leisten; alles Übrige nach a), b) und d) gilt
    unverändert. Den Ein-Personen-Betrieb setzt allein eine geschützte Einstellung des Release-Prozesses mit
    ausdrücklicher Begründung; eine Angabe im geprüften Stand setzt ihn nicht, und ohne die Einstellung gilt der
    Zwei-Personen-Betrieb. Maßgeblich ist die Betriebsart bei der Prüfung. Der Release-Nachweis weist die Betriebsart
    aus und je angewandter Genehmigung, ob sie eine Selbstfreigabe ist: Der Genehmiger ist der Antragsteller, oder die
    gemeinsame Freigabe stammt von einer Person. Personen unterscheidet die Prüfung an den Principals, die der
    Vertrauensanker der Genehmigungen und die Genehmigung nennen; nicht zugesagt ist, dass sie erkennt, dass zwei
    Principals dieselbe Person sind, dass der genannte Antragsteller den Antrag gestellt hat oder dass die Einstellung
    geschützt ist.
- **Messmethode:** Negative Gate-Fixtures, Bericht-/Freigabeprüfung und verifizierter Veröffentlichungsnachweis;
  Schwellenwerte, Lizenzklassen und Fristen werden als Fixtures an der Grenze geprüft: CVSS-3.1-Basiswert 3,9 (nicht
  blockiert), 4,0 und 6,9 (ohne Ausnahme blockiert, mit einer Ausnahme von höchstens 30 Tagen zulässig) und 7,0 (ohne
  Ausnahme blockiert); eine Schwachstelle ohne CVSS-3.1-Basiswert (ohne Ausnahme blockiert); eine Ausnahme mit der
  Höchstdauer (zulässig) und mit der Höchstdauer plus einem Tag sowie eine zweite Verlängerung, auch als neue Ausnahme
  zum selben Befund (abgewiesen); eine Lizenz je Klasse; Genehmigungen ohne gültige Signatur (abgewiesen); veränderte,
  unvollständige oder fremde Advisory-Daten (keine Freigabe); eine Gate-Konfiguration, die Schwelle, Lizenzklassen,
  Höchstdauern oder den Vertrauensanker der Herkunftsnachweise anders setzt (abgewiesen); die tägliche Neubewertung wird
  mit einem neu veröffentlichten Advisory zu einem bereits veröffentlichten Release geprüft, das binnen eines Tages
  einen Befund mit der Frist von 7 Tagen erzeugt. Betriebsarten: eine selbst genehmigte Ausnahme und eine gemeinsame
  Freigabe durch eine Person werden im Zwei-Personen-Betrieb und ohne Einstellung abgewiesen und sind im
  Ein-Personen-Betrieb zulässig und als Selbstfreigabe ausgewiesen; ein Ein-Personen-Betrieb ohne Begründung oder allein
  im geprüften Stand angegeben ergibt keine Freigabe; im Ein-Personen-Betrieb werden eine Ausnahme über der Höchstdauer,
  eine zweite Verlängerung, eine fehlende Signatur und ein nicht freigebbarer Verstoß wie im Zwei-Personen-Betrieb
  abgewiesen; ein Release-Nachweis ohne Betriebsart oder mit unzutreffender Angabe zur Selbstfreigabe wird abgewiesen.

#### LH-QA-19 — Architekturkonformität: prüfbare Ausnahmen und Durchsetzung

- **Anforderung:** Verbotene Modul-/Paketabhängigkeiten und Zyklen im Sinne von LH-QA-04 blockieren die Übernahme
  einer Änderung in den Hauptzweig; technische Ausnahmen besitzen Regel-ID, Owner, Begründung, Scope und
  Ablaufdatum. SOLID-Heuristiken sind keine automatische Aussage über fachliche Qualität.
- **Messmethode:** Abhängigkeitsgraph des Builds, statische Architektur- und Code-Analyse, Review-Checkliste und
  Negativfixtures; abgelaufene Ausnahmen führen zum Gate-Fehler.

#### LH-QA-20 — Adapter-Vertragskonformität und ABI-Stabilität

- **Anforderung:** Jeder Adapter und jeder Connector eines Release (LH-FA-16 a)) erfüllt seine Port-Contracts;
  öffentliche Maven-APIs werden gegen die letzte freigegebene Version verglichen. Die Basiskomposition und jede weitere
  Komposition verwenden dieselbe fachliche Engine.
- **Messmethode:** Gemeinsame Contract-Tests, Conformance-Fixtures, Kotlin-/JVM-ABI-Diff und isolierte
  Maven-/Gradle-Consumer-Smoke-Tests; ein fehlender, nicht ausgeführter oder fehlgeschlagener Contract-Test eines
  Adapters oder Connectors blockiert die Veröffentlichung.

#### LH-QA-23 — Sicherheit: Sicherheitsgrenzen und Secret-Redaktion

- **Anforderung:** Bei fehlender oder ungültiger Authentisierung bzw. Autorisierung erfolgt keine fachliche Mutation;
  Tokenvalidierung, Least Privilege und die Isolation externer Identitätsbereiche halten den Negativtests stand;
  Telemetrie, Audit und Fehlermeldungen enthalten keine Secrets (Secret-Redaktion).
- **Messmethode:** Negativtests für Tokenvalidierung, Least Privilege, Isolation externer Identitätsbereiche und
  Secret-Redaktion; in jedem Negativfall wird geprüft, dass keine fachliche Mutation stattgefunden hat.

#### LH-QA-25 — Wartbarkeit: Library-First, minimale Laufzeitkopplung

- **Anforderung:** Für die in LH-FA-26 genannten Module (IAM-API, Identity und Access, BLF-Kern) ist im aufgelösten
  Abhängigkeitsbaum weder ein separater IAM-Server noch Spring, Micronaut, Kafka, NATS, Kubernetes oder Keycloak eine
  Pflichtabhängigkeit; ihre Anwendungsfälle laufen in einer externen Kotlin- und einer externen Java-Consumer-Anwendung
  ohne separaten IAM-Server. Die externen Consumer-Läufe und die Prüfung des Abhängigkeitsbaums sind in jedem Release
  Release-Gate: Eine fehlende, nicht ausgeführte oder fehlgeschlagene Prüfung blockiert die Veröffentlichung.
- **Messmethode:** Externe Kotlin- und Java-Consumer-Smoke-Tests ohne separaten IAM-Server; Abhängigkeitsbaum-Prüfung
  jedes der genannten veröffentlichten Artefakte, auch jedes Artefakts des BLF-Kerns, gegen die genannten
  Pflichtabhängigkeiten, auch transitive; Gegenprobe: eine bewusst eingeführte Pflichtabhängigkeit und ein Release ohne
  Laufnachweis einer der beiden Prüfungen werden blockiert.

#### LH-QA-26 — Wartbarkeit: IAM-Publikations- und Kompatibilitätsqualität

- **Anforderung:** IAM-BOM, veröffentlichte POMs, API/ABI-Baselines, SBOM/Provenienz und Contract-/E2E-Parität werden an
  den tatsächlichen Release-Artefakten geprüft. Jedes im Release-Nachweis als implementiert ausgewiesene Gate besitzt
  einen archivierten Laufnachweis zu genau diesem Release; ein Gate ohne Laufnachweis wird nicht als implementiert oder
  bestanden ausgewiesen.
- **Messmethode:** Abgleich der im Release-Nachweis ausgewiesenen Gates gegen die archivierten Laufnachweise; Prüfung
  von IAM-BOM (einschließlich der genannten kompatiblen BLF-Versionsspanne: die Consumer-Smoke-Tests bestehen mit der
  niedrigsten und der höchsten Version der Spanne, beide eingeschlossen), POMs, API/ABI-Baselines, SBOM/Provenienz und
  Contract-/E2E-Parität an den veröffentlichten Artefakten; Gegenprobe: ein ausgewiesenes Gate ohne Laufnachweis lässt
  die Prüfung fehlschlagen.

#### LH-QA-31 — Usability: Einstieg und Fehlermeldungen

- **Anforderung:** Ein unabhängiger Entwickler (mit Kotlin- oder Java-Erfahrung, ohne Kenntnis des Projekts) baut mit
  der veröffentlichten Dokumentation ausgehend von einem leeren Projekt einen lauffähigen Quickstart in höchstens 30
  Minuten (Median der Durchläufe). Jede Fehlermeldung, die die Library selbst erzeugt, trägt einen stabilen Fehlercode
  (englischer Bezeichner) und einen Hinweis zur Behebung; Fehler fremder Bibliotheken und der JVM sind ausgenommen,
  soweit die Library sie nicht selbst meldet.
- **Messmethode:** Zeitmessung von mindestens drei Quickstart-Durchläufen durch Entwickler, die nicht zum Projektteam
  gehören, jeweils vom leeren Projekt bis zum lauffähigen Quickstart; der Median ist der Messwert, die Protokolle liegen
  im Release-Nachweis. Die Durchläufe sind für jedes Major- und Minor-Release verlangt, nicht für ein Patch-Release;
  Major- oder Minor-Release ist das erste Release und jedes, in dem sich bei BLF oder IAM (LH-FA-17) die Major- oder
  Minor-Stelle ändert. Alles Übrige gilt für jedes Release. Fehlercode-Register der Library: Jede Fehlerstelle der
  Library liefert einen im Register geführten Code, und jeder registrierte Code trägt einen Hinweis; Gegenprobe: ein
  Fehlercode ohne Hinweis oder eine Fehlerstelle ohne registrierten Code lässt die Prüfung fehlschlagen.

#### LH-QA-39 — Dauer von Quellenlauf und Bestandsaufnahme

- **Anforderung:** Die Dauer eines Laufs einer führenden Quelle (LH-FA-45) mit 100.000 Datensätzen und einer
  Bestandsaufnahme (LH-FA-46) mit 100.000 Konten wird in jedem Release in der Umgebung von LH-QA-05 gemessen und im
  Release-Nachweis ausgewiesen, in der Basiskomposition und in jeder weiteren Komposition. Eine fehlende, nicht
  ausgeführte oder gescheiterte Messung blockiert die Veröffentlichung. Ein Zeitwert ist noch nicht festgelegt: Die
  gemessene Dauer blockiert nicht, bis eine Änderung des Lastenhefts einen Wert setzt.
- **Messmethode:** Lauf des CSV-Adapters mit 100.000 Datensätzen ohne die Wartezeit auf eine Freigabe und
  Bestandsaufnahme gegen ein Fake-Zielsystem mit 100.000 Konten, auf dem Runner und mit der Datenhaltung nach LH-QA-05;
  das Ergebnisprotokoll nennt Zusammensetzung der Daten, Dauer und Fehler; Gegenprobe: eine entfernte Messung lässt das
  Gate fehlschlagen.

#### LH-QA-44 — Portabilität: Betrieb im nativen Image

- **Anforderung:** Jedes Artefakt des Frameworks nach LH-FA-16 a) außer dem Testkit, den BOMs und Werkzeugen, die
  ausschließlich beim Bau laufen, läuft in einem
  [nativen Image](#glossar-natives-image) einer Anwendung, und zwar je JDK-Version, die das Artefakt nach LH-RB-01
  unterstützt, gebaut mit dem Native-Image-Werkzeug von GraalVM für diese JDK-Version und mit der aktuellen
  Kotlin-Version. Gibt es zu einer dieser JDK-Versionen kein solches Werkzeug, gilt die Anforderung für sie nicht, und
  der Release-Nachweis weist das aus.
  - a) Die Anwendung schreibt dafür keine Metadaten zu Reflection, dynamischen Proxies, Ressourcen und Diensten des
    Frameworks; was das Image davon braucht, bringen die Artefakte des Frameworks mit, bei den Adaptern für PostgreSQL
    (Persistenz und Ablage) auch für den Datenbanktreiber in der Version, die die Anwenderdokumentation des Release
    nennt. Das gilt ebenso für die Typmodule der Anwendung (LH-FA-01): Was das Framework braucht, um sie zu lesen,
    schreibt die Anwendung nicht.
  - b) Im nativen Image gelten die Zusagen der übrigen Anforderungen wie in einem JVM-Prozess (LH-QA-09): Für
    dieselben Eingaben entstehen dieselben fachlichen Ergebnisse, Fehler und Fehlercodes wie auf der JVM. Maßstab ist
    die JVM des JDK, aus dem das Image gebaut ist, in genau dieser Version; „auf der JVM“ meint in dieser Anforderung
    sie. Das gilt auch für Daten, die das Image beim Bau aus dem JDK übernimmt, etwa die bekannten Zeitzonen und ihre
    Regeln (LH-FA-32). Fehlt dem Image eine Angabe, die das Framework braucht, endet der betroffene
    Aufruf mit einem Fehler; ein anderes Ergebnis oder ein anderer Fehler als auf der JVM entsteht daraus nicht.
    Meldet das Framework diesen Fehler nicht selbst, ist er ein Fehler der Laufzeit im Sinn von LH-QA-31.
  - c) Den Standard-Truststore übernimmt das Image beim Bau aus dem JDK. Die Anwendung ersetzt ihn zur Laufzeit wie
    auf der JVM, und die Anwenderdokumentation nennt die Übernahme und den Weg, ihn zu ersetzen.
  - d) Kann ein Adapter, ein Connector oder eine Integration für ein Anwendungsframework nicht im nativen Image
    laufen, weil eine Bibliothek, ein Produkt oder das Anwendungsframework, das er bindet, es nicht unterstützt,
    nennt seine Anwenderdokumentation diese Grenze mit ihrem Grund, und der Release-Nachweis weist sie aus. Eine
    andere Grenze gibt es nicht; für den BLF-Kern, die IAM-/IGA-Module, die Ports, die Typmodule des Frameworks, die
    Umsetzung der Policy und die Adapter für PostgreSQL gibt es keine.
  - e) Nicht zugesagt sind Startdauer, Speicherbedarf und Leistung im nativen Image und der Betrieb mit der vorherigen
    Kotlin-Version. Nicht Gegenstand sind Code, Ressourcen (auch Regelpakete, die die Anwendung aus dem Klassenpfad
    lädt), Bibliotheken und Treiber der Anwendung außerhalb des Frameworks und ihre Metadaten, darunter eine andere
    Version des Datenbanktreibers als die nach a). Das Projekt veröffentlicht kein natives Image.
- **Messmethode:** In jedem Release und je JDK-Version nach der Anforderung wird die Verdrahtung der Basiskomposition
  der Referenzanwendung zusätzlich als natives Image gebaut (nativer Lauf), ohne Metadaten der Referenzanwendung zu
  Klassen des Frameworks und zu ihren Typmodulen. Der native Lauf ist keine weitere Komposition nach §1 c); die
  Prüfungen je Komposition, darunter LH-QA-05, LH-QA-06, LH-QA-10, LH-QA-21 und LH-QA-34, gelten für ihn nicht, allein
  diese Messmethode prüft ihn. Er führt die Szenarien der E2E-Matrix (LH-QA-21) für die Basiskomposition und ihren Test
  am Ganzen aus, und seine normalisierten Ergebnisse gleichen denen derselben Fälle auf der JVM nach b). Der native Lauf
  verwendet den Datenbanktreiber in der Version, die die Anwenderdokumentation des Release nach a) nennt; weicht die
  Version ab, schlägt die Prüfung fehl.
  Ein von der Anforderung erfasstes Artefakt, das die Basiskomposition nicht bindet und keine Grenze nach d) trägt,
  läuft ebenso als natives Image
  eines eigenen Testaufbaus mit seiner E2E.
  - Boundary: Ein Testaufbau als natives Image lädt ein Typmodul der Anwendung über dessen Registrierung im
    Klassenpfad. Es enthält eine Kotlin-Klasse, eine Java-Klasse, die kein Record ist, und einen Java-Record, jede mit
    zwei Feldern gleichen Typs, dazu jede Ergänzung der Typdeklaration, eine Relation und die Erweiterung eines
    Frameworktyps mit einem pseudonymisierten Attribut (LH-FA-01, LH-FA-33). Snapshot und Versionskennung gleichen
    denen auf der JVM.
  - Negative: Eine Verletzung eines eindeutigen Merkmals, auch eines Textmerkmals, ergibt im nativen Image denselben
    Fehler
    mit demselben Verletzungsnamen wie auf der JVM. Eine zweite Relation, wo höchstens eine erlaubt ist, ergibt
    denselben Fehler wie auf der JVM; eine Absicherung des Audits
    mit jedem Signaturverfahren, das das Release für sie verwendet, ergibt dasselbe Prüfergebnis; eine unbekannte
    Zeitzone wird ebenso abgewiesen, und eine Zeitzone mit Zeitumstellung ergibt dieselben Kalendertage (LH-FA-32).
  - Gegenproben: Für jeden der folgenden Gegenstände, zu dem das Framework eine Angabe für das native Image
    mitliefert, fehlt diese Angabe im Image eines eigenen Testaufbaus: eine Ergänzung der Typdeklaration eines Typs
    der Anwendung, darunter die Pseudonymisierung, der Name der Verletzung eines eindeutigen Merkmals, eine Ressource
    des Frameworks und ein Proxy der Datenbankverbindung. Je Gegenprobe fehlt genau eine Angabe. Der betroffene Aufruf
    endet jeweils mit einem Fehler; liefert er ein Ergebnis, etwa ein
    Attribut im Klartext oder eine Verletzung ohne Namen, schlägt die Prüfung fehl. Eine Metadatendatei der
    Referenzanwendung zu einer Klasse des Frameworks oder ihrer Typmodule, eine Grenze nach d) ohne Eintrag in
    Anwenderdokumentation und Release-Nachweis und ein fehlender Eintrag zum Truststore in der Anwenderdokumentation
    lassen die Prüfung fehlschlagen. Eine TLS-Verbindung eines Adapters zu einem Ziel, dessen Zertifikat allein der
    zur Laufzeit gesetzte Truststore führt, gelingt im nativen Image und wird ohne ihn abgewiesen. Fehlt der native
    Lauf für eine JDK-Version nach der Anforderung, ohne dass der Release-Nachweis für sie das fehlende Werkzeug
    ausweist, schlägt die Prüfung fehl.
  - Das ist ein Release-Gate: Ein fehlender, nicht ausgeführter oder fehlgeschlagener Lauf blockiert die
    Veröffentlichung.

### 4.2 Nachweis durch die Referenzanwendung und die Testaufbauten

Anforderungen an den Nachweis: Sie legen fest, wie die Funktionen und Qualitäten des Frameworks geprüft werden. Träger
sind die Referenzanwendung und die Testaufbauten ([Glossar](#6-glossar):
[Referenzanwendung](#glossar-referenzanwendung), [Testaufbau](#glossar-testaufbau)); die Zusage bleibt beim Framework.

#### LH-QA-21 — Reproduzierbare End-to-End-Abnahme

- **Anforderung:** Gemeinsame fachliche E2E-Fixtures laufen für die Basiskomposition und jede weitere Komposition der
  Referenzanwendung mit identischen normalisierten Ergebnissen, jedes Szenario gegen einen
  [Ausschnitt](#glossar-ausschnitt) aus denselben Bausteinen der Komposition. Je Komposition prüft genau ein Test das
  Ganze: Start, Bereitschaft, einen durchgehenden Weg über alle ihre Bausteine und geordnetes Beenden, in einer weiteren
  Komposition auch Ausfall und Wiederanlauf nach LH-QA-08 d). Wo dieses Lastenheft eine E2E, einen Pflichtfall oder
  einen Lauf der Konformitätssuite in einer oder gegen eine Komposition verlangt, zählt der Lauf gegen einen solchen
  Ausschnitt; für Messungen gilt das nicht. Jeder Lauf ist isoliert, reproduzierbar, zeitlich begrenzt und einem
  Commit/Artefakt-Digest zugeordnet. Die Referenzanwendung belegt jede in diesem Lastenheft geforderte Funktion des
  Frameworks, die im Prozess der Anwendung läuft, durch mindestens ein Szenario der E2E-Matrix; dieselben Szenarien
  laufen für jede weitere Komposition. Einheit ist die funktionale Anforderung: Die Abdeckungsmatrix führt jede
  LH-FA-Kennung dieses Lastenhefts als Zeile, und jede Zeile trägt mindestens ein Szenario, die Ausnahme am Ende dieses
  Absatzes oder die Begründung, dass die Anforderung keine Funktion im Prozess der Anwendung beschreibt (Klassen: Gate,
  Lieferung, Prozess im Sinn eines Entwicklungs- oder Freigabeprozesses des Projekts, Dokumentation). Eine Funktion ohne
  Szenario blockiert die Freigabe. Die Funktion jedes Provisionierungsziels (LH-FA-05 f)) und die jeder weiteren
  Komposition ist in jedem Release belegt. Die Funktionen nach LH-FA-38 bis LH-FA-43 und LH-FA-52 weist zusätzlich die
  Governance-E2E nach (LH-QA-37), die nach LH-FA-45 bis LH-FA-49 und LH-FA-64 zusätzlich LH-QA-38; sie ist auch die E2E
  der Adapter der führenden Quellen. Die Funktionen nach LH-FA-50 und LH-FA-51 weist zusätzlich LH-QA-40 nach; sie ist
  auch die E2E der Umsetzung der Policy. Jeder Baustein eines Release nach LH-FA-16 a) (jeder Adapter, jeder Connector,
  die Umsetzung der Policy und das Testkit) hat in jedem Release seine Testumgebung und seine E2E; ein fehlender, nicht
  ausgeführter oder fehlgeschlagener Lauf blockiert die Freigabe. Ausdrücklich ausgenommen sind die Funktionen, die nur
  außerhalb des Projekts belegbar sind: die Einbindung der Libraries in eine fremde Anwendung (LH-FA-26) und die Nutzung
  der öffentlichen Library-API durch externe Verbraucher (LH-FA-27); sie belegen die externen Consumer-Anwendungen nach
  LH-QA-25.
- **Messmethode:** E2E-Matrix, normalisierte Ergebnis-Diffs, deterministische Testdaten, maschinenlesbare Reports;
  Abdeckungsmatrix Funktion → Szenario je Komposition im E2E-Bericht, dazu je Komposition das Ergebnis des Tests am
  Ganzen; im Release-Nachweis zusätzlich die Zuordnung Baustein → Testumgebung → E2E-Lauf; fehlende, nicht ausgeführte
  oder fehlgeschlagene Pflichtfälle blockieren die Freigabe; Gegenproben: ein entferntes Szenario, eine fehlende
  LH-FA-Zeile, ein entfernter Lauf für eine weitere Komposition, ein Baustein ohne E2E-Lauf, ein entfernter Test am
  Ganzen und ein Baustein der Komposition, den dessen Weg nicht durchläuft, lassen das Gate fehlschlagen.

#### LH-QA-22 — Nachweis vollständiger Prozesswirkungen

- **Anforderung:** E2E-Assertions prüfen neben API-Antworten auch persistierten Zustand, Audit, Outbox, Prozessstatus,
  Snapshot-Version und beobachtete externe Effekte. Asynchrone Tests nutzen begrenztes Polling statt fixer Sleeps.
- **Messmethode:** Zustandsorakel, Fake-Zielsystem mit Effektjournal, Crash-/Replay- und Konkurrenz-Fixtures, isolierte
  Testumgebungen.

#### LH-QA-24 — Reproduzierbare Keycloak-Integrations-E2E

- **Anforderung:** Die Integrations-E2E des Keycloak-Connectors laufen in jedem Release reproduzierbar mit
  deterministischen Fixtures für jede Komposition; ein fehlender, nicht ausführbarer, nicht ausgeführter oder
  fehlgeschlagener Test bzw. Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Reale Keycloak-Testinstanz, deterministische Fixtures, Zielzustands- und Audit-Assertions je
  Komposition einschließlich Joiner, Änderung, Leaver (Deaktivieren), ausdrücklichem Löschen, mehrdeutigem
  Abgleichsmerkmal, Wiedereintritt (Aktivieren), Erstübernahme, nicht verwaltetem Benutzer und der Rechtegrenze der
  technischen Identität (LH-FA-25) mit Positiv- und Negativlauf (eine fehlende Berechtigung lässt den Auftrag scheitern,
  die Pflichtkonfiguration „Rechte im Ziel begrenzen“ der Betreiberanleitung ist in der Testinstanz aufgebaut, auch
  mit den begrenzten Rechten, dem Selbsttest und einem geschützten Verwalterkonto (LH-FA-25 e)), und die Versuche der
  Identität am Ziel, die die Pflichtkonfiguration verhindert, werden verweigert, während eine Gegenprobe mit
  Überschussrechten sie ausführt), dem abgewiesenen Realm `master`, der abgewiesenen Freigabe, die eine Client-Rolle mit
  bestehenden Zuordnungen aus der Positivliste nimmt, sowie
  den Kriterien aus LH-FA-05 (Drift, Fremdbestand, Entzug, Quarantäne und manuelle Entscheidung) und dem Service-Account
  eines Clients (LH-FA-25 f)) mit Zuordnung, Realm- und Client-Rollen und Gruppen aus genehmigten Anfragen,
  Sicherheitssperre, Austritt, Löschfrist, Reaktivierung, Verwaltungsrechten vor und nach der Zuordnung, einem im Ziel
  verschwundenen und neu entstandenen Benutzer und Service-Account und den abgewiesenen Fällen; die Wirkung des
  Lebenszyklus der Identität auf dieses Ziel weist LH-QA-32 nach; Gegenprobe: ein entfernter Test bzw. Runner lässt das
  Gate fehlschlagen.

#### LH-QA-27 — Reproduzierbare SCIM-Integrations-E2E

- **Anforderung:** Die Integrations-E2E des SCIM-Connectors laufen in jedem Release reproduzierbar mit deterministischen
  Fixtures für jede Komposition; ein fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw.
  Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Reale SCIM-Testinstanz (Service Provider), deterministische Fixtures, Zielzustands- und
  Audit-Assertions je Komposition; Pflichtinhalt sind die Kriterien aus LH-FA-28 und LH-FA-05 (Drift, Fremdbestand,
  Entzug, Rechtegrenze, Quarantäne und manuelle Entscheidung) und die Betreiberanleitung (LH-FA-05); die Wirkung des
  Lebenszyklus der Identität (LH-FA-32) auf dieses Ziel weist LH-QA-32 nach; Gegenprobe: ein entfernter Test bzw. Runner
  lässt das Gate fehlschlagen.

#### LH-QA-28 — Reproduzierbare LDAP-Integrations-E2E

- **Anforderung:** Die Integrations-E2E des LDAP-Connectors laufen in jedem Release reproduzierbar mit deterministischen
  Fixtures für jede Komposition; ein fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw.
  Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Reale Testinstanz des Referenzverzeichnisses (LH-RB-09), deterministische Fixtures, Zielzustands- und
  Audit-Assertions je Komposition; Pflichtinhalt sind die Kriterien aus LH-FA-29 und LH-FA-05 (Drift, Fremdbestand,
  Entzug, Rechtegrenze, Quarantäne und manuelle Entscheidung) und die Betreiberanleitung (LH-FA-05); die Wirkung des
  Lebenszyklus der Identität (LH-FA-32) auf dieses Ziel weist LH-QA-32 nach; Gegenprobe: ein entfernter Test bzw. Runner
  lässt das Gate fehlschlagen.

#### LH-QA-29 — Reproduzierbare Cloud- und Infrastruktur-Integrations-E2E

- **Anforderung:** Für den Connector jedes Ziels nach LH-FA-30 laufen die Integrations-E2E in jedem Release
  reproduzierbar mit deterministischen Fixtures für jede Komposition; ein fehlender, nicht ausführbarer, nicht
  ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Je Ziel (AWS IAM und AWS IAM Identity Center zählen getrennt) eine reproduzierbare Testumgebung
  (Testinstanz oder Emulation); bei einer Emulation weist der Bericht ausdrücklich aus, dass sie Protokollverhalten und
  nicht echtes Cloud-Verhalten belegt; Pflichtlauf je Ziel ist ein Positivlauf, in dem der Connector sich mit einem
  Workload-Identitäts-Token (OIDC) authentisiert und ein der Testumgebung vorgeschalteter Proxy das Token validiert
  (Signatur, Aussteller, Zielgruppe), während ein Aufruf ohne gültiges Token abgewiesen wird; ein Lauf gegen ein echtes
  Testkonto ist eine zusätzliche, nicht verlangte Prüfung; deterministische Fixtures, Zielzustands- und Audit-Assertions
  je Komposition; Pflichtinhalt sind die Kriterien aus LH-FA-30 und LH-FA-05 (Drift, Fremdbestand, Entzug, Rechtegrenze,
  Quarantäne und manuelle Entscheidung) und die Betreiberanleitung (LH-FA-05); die Wirkung des Lebenszyklus der
  Identität (LH-FA-32) auf dieses Ziel weist LH-QA-32 nach; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate
  fehlschlagen.

#### LH-QA-30 — Reproduzierbare Datenbank-Integrations-E2E

- **Anforderung:** Die Integrations-E2E des JDBC-Connectors laufen in jedem Release je unterstütztem Datenbankprodukt
  reproduzierbar mit deterministischen Fixtures für jede Komposition; ein fehlender, nicht ausführbarer, nicht
  ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Reale, isolierte Testdatenbank je Produkt, deterministische Fixtures, Zielzustands- und
  Audit-Assertions je Komposition sowie Injection-Payloads aus LH-FA-31; Pflichtinhalt sind die Kriterien aus LH-FA-31
  und LH-FA-05 (Drift, Fremdbestand, Entzug, Rechtegrenze, Quarantäne und manuelle Entscheidung) und die
  Betreiberanleitung (LH-FA-05); die Wirkung des Lebenszyklus der Identität (LH-FA-32) auf dieses Ziel weist LH-QA-32
  nach; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-32 — Reproduzierbare Lebenszyklus-E2E

- **Anforderung:** Der Lebenszyklus der Identität (LH-FA-32) ist in jedem Release je Komposition reproduzierbar
  nachgewiesen: gegen ein Fake-Zielsystem mit Effektjournal und für jedes Ziel gegen dessen Testumgebung (LH-QA-24,
  LH-QA-27 bis LH-QA-30, LH-QA-36, LH-QA-41) mit deterministischen Fixtures und einer steuerbaren Uhr, ohne reale
  Wartezeit. Pflichtfälle sind Austritt bis Löschung, Rückkehr vor und nach Ablauf der Löschfrist, Beurlaubung mit und
  ohne Rückkehrdatum, Sicherheitssperre mit zulässigem und unzulässigem Aufheben, Wechsel des Grundes (nach `LEFT` und
  nach `SECURITY_HOLD`), Sicherheitssperre und Austritt im Verlustfenster mit Wirkung im Ziel nach dem Restore
  (LH-FA-55), dabei das abgewiesene Aufheben der Sperre durch ihren Auslöser und durch einen Security Officer allein bei
  ungültiger Angabe zum Auslöser oder endgültig fehlendem Schlüssel, das gemeinsame Aufheben durch zwei Security Officer
  verschiedener Personen, das abgewiesene Aufheben bei zeitweise nicht erreichbarem Schlüssel und das Aufheben nach
  dessen Rückkehr, und das Wiederaktivieren je Ziel;
  Eintritts- und Austrittsdatum und den Zustand `PLANNED` weist LH-QA-38 nach. Ein fehlender, nicht ausführbarer, nicht
  ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Zustands-, Audit- und Zielzustands-Assertions je Pflichtfall und je Komposition einschließlich der
  Kriterien aus LH-FA-32; je Ziel Verifikation durch Lesen im Ziel (Deaktivieren, Reaktivieren derselben Konten,
  Löschen, neue Konten nach Löschung, Entzug der Zuordnungen in einem Ziel ohne Deaktivieren; in Active Directory neue
  Konten deaktiviert und ohne Passwort, Reaktivieren mit einem von der Fixture gesetzten Passwort und abgelehntes
  Reaktivieren ohne Passwort im dauerhaften Fehlerstatus, LH-FA-44 d); in SAP SuccessFactors kein schreibender Aufruf
  bei einem Wechsel nach `DISABLED` oder `DELETED`, LH-FA-54); Wiederholung des zeitgesteuerten Übergangs und
  Nachholen nach einem Ausfall; Payload-Scanner nach LH-RB-12 über Zielsysteme, Logs, Telemetrie und Fehlermeldungen mit
  dem Grund jedes Falls; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-33 — Reproduzierbare Pseudonymisierungs-E2E

- **Anforderung:** Die Pseudonymisierung (LH-FA-33) ist in jedem Release je Komposition reproduzierbar nachgewiesen:
  gegen eine Beispieldomäne ohne IAM-Bezug und, für die Rückführung durch einen Provisionierungsauftrag, gegen das
  Fake-Zielsystem mit Effektjournal; Zusatzwissen und Uhr sind im Test steuerbar. Pflichtfälle sind stabile und
  rückführbare Pseudonymisierung, Validierung vor der Pseudonymisierung, Gleichheitsabfrage mit eigener Berechtigung und
  Audit, auch abgewiesen, und die Grenzen der Abfragearten, die Grenzen der Regeln, Rückführung auf Anforderung
  (berechtigt, unberechtigt, Vier-Augen-Regel, Frist, Einmalverwendung), Rückführung durch einen Auftrag (mit und ohne
  Nennung in der Abbildung), Löschen eines Objekts und Vernichtung eines Schlüssels, Wechsel des Schlüssels (bei einem
  eindeutigen Attribut auch mit gleichzeitigen Anlagen), Änderung der Deklaration eines Attributs mit Bestand (ohne
  Umstellung des Bestands), Ausfall des Zusatzwissens (bei einem Migrationsauftrag mit Unterbrechung des Laufs und
  Wiederaufnahme), Restore und Pseudonyme je Mandant (zwei Mandanten mit demselben Klartext, Vernichtung des Schlüssels
  in einem von ihnen). Ein fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw. Runner
  blockiert das Gate und gilt nie als bestanden. Stabile Pseudonyme sind je Schlüssel in jeder Komposition gleich; bei
  rückführbaren Pseudonymen stimmen die Kompositionen in der Gleichheitsstruktur der Werte überein (gleicher Klartext,
  gleiches Pseudonym).
- **Messmethode:** Zustands-, Audit-, Ereignis- und Zielzustands-Assertions je Pflichtfall und je Komposition
  einschließlich der Kriterien aus LH-FA-33: Der Klartext steht nach der Operation in keinem Objektzustand, keiner
  Version, keinem Ereignis, keinem Auftrag und keinem Export, und die Rückführung ist nur berechtigt möglich und je
  Ausführung als Audit-Ereignis ohne Klartext erfasst (bei einem Migrationsauftrag je Lauf mit Anzahl, auch für den Lauf
  nach der Wiederaufnahme eines unterbrochenen Auftrags); Payload-Scanner nach LH-RB-12 mit synthetischen Personendaten
  über Zielsysteme, Logs, Telemetrie, Fehlermeldungen, Entscheidungsnachweise, Audit-Ereignisse und die Ablage des
  Zusatzwissens (dort nur verschlüsselt, ohne Klartext-Treffer); derselbe Scanner mit den gebildeten Pseudonymen über
  Audit-Ereignisse, Logs, Telemetrie, Entscheidungsnachweise und Fehlermeldungen (ohne Treffer); Vergleich der
  Pseudonyme und der Gleichheitsstruktur zwischen den Kompositionen; Gegenproben: eine unberechtigte oder abgelaufene
  Rückführung liefert keinen Klartext, und ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-34 — Reproduzierbare Schema-Ableitung

- **Anforderung:** Die Ableitung des Schema-Snapshots, der Vergleich zweier Snapshots und die Ableitung der Schemadatei
  des Persistenzadapters aus den registrierten Typen (LH-FA-01, LH-FA-07, LH-FA-34) sind deterministisch und in jedem
  Release je Komposition reproduzierbar nachgewiesen: Dasselbe Typmodul ergibt in der Basiskomposition und in jeder
  weiteren Komposition denselben Snapshot und dieselbe Versionskennung (LH-FA-11) und dieselbe Schemadatei. Die
  Schemadatei ist gegen eine reale Testdatenbank nachgewiesen: aus der leeren Datenbank angewendet, mit Speichern und
  Lesen von Instanzen und wirksamer Eindeutigkeit und wirksamem Index. Die Erweiterung eines Frameworktyps (LH-FA-01)
  ist nachgewiesen. Ein fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw. Runner
  blockiert das Gate und gilt nie als bestanden.
- **Messmethode:** Zweimalige Ableitung desselben Typmoduls mit Vergleich von Snapshot und Schemadatei (byte-gleich);
  Vergleich der Versionskennung zwischen den Kompositionen; Anwendung der Schemadatei auf eine leere Testdatenbank,
  anschließend Speichern und Lesen synthetischer Objekte zweier Mandanten und Prüfung von Eindeutigkeit (je Mandant)
  und Index; Vergleich zweier Snapshots je Änderungsart nach LH-FA-07 (kompatibel und inkompatibel) mit der erwarteten
  Liste der Änderungen; Erweiterung eines Frameworktyps mit Bestandsobjekten, Überschreiben, Doppelname und nicht
  freigegebenem Typ; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-36 — Reproduzierbare Active-Directory-Integrations-E2E

- **Anforderung:** Die Integrations-E2E des Active-Directory-Connectors laufen in jedem Release reproduzierbar mit
  deterministischen Fixtures für jede Komposition gegen eine reproduzierbare Testinstanz eines AD-kompatiblen
  Domänencontrollers; ein fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw. Runner
  blockiert das Gate und gilt nie als bestanden. Der Nachweis gilt für diese Testinstanz und belegt nicht das Verhalten
  eines Microsoft Active Directory; der Release-Nachweis weist das aus.
- **Messmethode:** Reale Testinstanz des AD-kompatiblen Domänencontrollers, deterministische Fixtures, Zielzustands- und
  Audit-Assertions je Komposition; Pflichtinhalt sind die Kriterien aus LH-FA-44 und LH-FA-05 (Drift, Fremdbestand,
  Entzug, Rechtegrenze, Quarantäne und manuelle Entscheidung), der Negativfall ohne Transportabsicherung (LH-RB-16) und
  die Betreiberanleitung (LH-FA-05); das Anlegen deaktiviert ohne Passwort, das erste Aktivieren durch die Fixture ohne
  Drift und die Reaktivierung mit und ohne Passwort (LH-FA-44 d)); die Wirkung des Lebenszyklus der Identität (LH-FA-32)
  auf dieses Ziel weist LH-QA-32 nach; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-37 — Reproduzierbare Governance-E2E

- **Anforderung:** Die Governance (LH-FA-38 bis LH-FA-43 und LH-FA-52) ist in jedem Release in der Basiskomposition und
  in jeder weiteren Komposition reproduzierbar nachgewiesen, mit deterministischen Fixtures und einer steuerbaren Uhr,
  ohne reale Wartezeit. Pflichtfälle sind Rollenpflege mit Versionen und Freigabe jeder Art der Änderung durch eine
  zweite Person samt abgewiesener Selbstfreigabe und abgewiesener Freigabe durch einen Träger oder Anfragenden der
  Rolle, Anfrage bis Ausführung mit einem und mit zwei Genehmigenden, abgewiesene Entscheidung über Anfragen und in der
  Rezertifizierung ohne Erlaubnis der Policy, die Zustimmung einer zweiten Person zum Start einer Kampagne mit
  automatischem Entzug mit Vorschau und Prüfsumme samt abgewiesener Zustimmung der anlegenden und der vorlegenden
  Person, nach geändertem Umfang, ohne Leserecht auf den Umfang und bei einer Zuweisung, über die kein benannter
  Prüfender entscheiden darf, der unterbliebene automatische Entzug nach einer Frist in der Mandantensperre und nach
  einem Restore, abgewiesenes Lesen von Anfragen und Kampagnenbericht ohne sie, abgewiesene entscheidende Handlungen
  ohne aktive Personenidentität (LH-FA-06 j), auch über quarantänierte und dauerhaft fehlgeschlagene Aufträge und in der
  Bestandsaufnahme), Zuordnung der Principals mit abgewiesener abweichender Identität, mit Zustimmung einer zweiten
  Person, abgewiesener Selbstzustimmung, Startzustand und seinem befristeten Wiederöffnen, abgewiesene Handlungen
  derselben Person über einen zweiten Principal und eine verantwortete Dienstidentität, entfallene Zustimmung nach einer
  Sicherheitssperre, ruhende Beziehungen mit Bestätigung und beendeter Ausnahme, Ablehnung, Rücknahme und Verfall,
  Scheitern je Grund (LH-FA-39 j)), auch offener Anfragen beim Austritt und beim Löschen der Identität, Vier-Augen-Regel
  und abgewiesene direkte Zuweisung, auch bei Rechten an Identitäten auf Mehrnutzerklassen und mit Service-Account samt
  abgewiesener Freigabe von Abbildung und Rollenänderung und abgewiesener Zuordnung (LH-FA-39 g)) und mit der Erklärung
  des Betreibers (LH-FA-05 n)), der Verfall einer nicht zugestimmten Vorlage am Fristende, Genehmigung in drei Stufen
  mit Ablehnung und Entfall, Vertretung samt abgewiesener Entscheidung bei einem Ausschluss, Bestellkatalog in
  Übereinstimmung mit der Annahme des Antrags mit Suche und Filter, Zugriffe aus Angeboten mit Genehmigung, Frist,
  abgewiesenem direktem Anlegen, Austritt und Rezertifizierung, Funktionstrennung je Person an allen sechs Prüfpunkten
  mit Ausnahme, deren Höchstdauer, Trennung von der Genehmigung der Anfrage, abgewiesener Zuweisung durch die
  Genehmigende und Ablauf, die abgewiesene Freigabe offener Änderungen gesperrter oder ausgetretener Vorlegender, das
  Ende der Vertretungen mit der Sperre der Festlegenden, die abgewiesene Entscheidung über Aufträge der eigenen Person,
  die abgewiesene Freigabe zurückgehaltener Aufträge nach einem Restore ohne die Systemrolle, ohne Erlaubnis der Policy,
  über eine Dienstidentität und für die eigene Person (LH-FA-55 h)), die Freigabe von Zugriffsangeboten durch eine
  zweite Person und das Scheitern beim Löschen des Zielobjekts, befristete Zuweisung mit Höchstdauer, Beginn, Ende und
  Verlängerung, Rezertifizierung mit und ohne automatischen Entzug und die Berichte, der Export mit Person und
  Principals (LH-FA-43 e)), ohne Leserecht auf die Zuordnungen und über die Mandantengrenze, Rezertifizierung und
  Berichte auch mit pseudonymisierten Attributen. Das ist ein Release-Gate: Ein fehlender, nicht ausführbarer, nicht
  ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert die Veröffentlichung und gilt nie als bestanden.
- **Messmethode:** Zustands-, Audit-, Ereignis- und Zielzustands-Assertions (Fake-Zielsystem mit Effektjournal) je
  Pflichtfall und je Komposition einschließlich der Kriterien aus LH-FA-38 bis LH-FA-43 und LH-FA-52; Wiederholung der
  zeitgesteuerten Übergänge und Nachholen nach einem Ausfall; Payload-Scanner mit synthetischen Personendaten in
  Begründungen und pseudonymisierten Attributen über Audit-Ereignisse, Logs, Telemetrie, Fehlermeldungen und Exporte,
  dazu in Namen und Beschreibungen von Rollen über die Audit-Ereignisse und mit synthetischen Kennungen der Zuordnung
  einer gelöschten Identität über die Exporte; Vergleich der fachlichen Ergebnisse zwischen
  den Kompositionen; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-38 — Reproduzierbare E2E zu Quellen, Bestandsaufnahme, Organisation, Datierung und Dienstidentitäten

- **Anforderung:** Die Funktionen nach LH-FA-45 bis LH-FA-49 und LH-FA-64 sind in jedem Release in der Basiskomposition
  und in jeder weiteren Komposition reproduzierbar nachgewiesen, mit deterministischen Fixtures (darunter CSV-Dateien
  für die führende Quelle) und einer steuerbaren Uhr, ohne reale Wartezeit; die Bestandsaufnahme (LH-FA-46) zusätzlich
  für jedes Ziel nach LH-FA-05 f) gegen dessen Testumgebung. Pflichtfälle sind Anlegen, Ändern, Verknüpfen und jedes
  Abweisen eines Datensatzes, Verschwinden mit beiden Einstellungen, beide Schutzschwellen mit Mindestzahl und Freigabe,
  erster Lauf, leere und defekte Quelle, Probelauf, Sperrvermerk, Entknüpfen und Entfernen, auch nach einem Restore, die
  Freigabe der Konfiguration, die gezählten Neuanlagen und Daten, die ruhenden Zeitläufe, Eskalation und Verfall eines
  angehaltenen Laufs, die zurückgehaltenen Werte Beteiligter, der gebundene Zugang zur Quelle und der Start eines leeren
  Mandanten bis zum ersten angewandten Lauf; Erstübernahme durch einen Auftrag mit und ohne eingeschaltete Automatik;
  jede Einstufung, Zuordnen, Ausnehmen mit Befristung und abgewiesener veralteter Stand; Organisationsbaum, jede
  Genehmigerangabe, der Wegfall der Vorgesetzten und die abgewiesene Entscheidung dessen, der sie gesetzt hat; Eintritt,
  Austritt und Wiedereintritt zum Datum, nach einem Ausfall und unter Sicherheitssperre; Dienstidentität mit und ohne
  Verantwortliche, ihre abgewiesenen Entscheidungen und die abgewiesene Rezertifizierung durch die Verantwortliche;
  Berichtigen und Beenden je Art eines fehlerhaften Vermerks, mit Bestätigung. Das ist ein Release-Gate: Ein fehlender,
  nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert die Veröffentlichung und gilt
  nie als bestanden.
- **Messmethode:** Zustands-, Audit-, Ereignis- und Zielzustands-Assertions (Fake-Zielsystem mit Effektjournal, je Ziel
  Lesen und Zuordnen in der Testumgebung) je Pflichtfall und je Komposition einschließlich der Kriterien aus LH-FA-45
  bis LH-FA-49 und LH-FA-64, mit maschinenlesbarem Bericht; Wiederholung der zeitgesteuerten Läufe und Übergänge und
  Nachholen nach einem Ausfall; Payload-Scanner mit synthetischen Personendaten aus CSV-Fixtures und Zielkonten über
  Audit-Ereignisse, Logs, Telemetrie, Fehlermeldungen und Berichte; Vergleich der fachlichen Ergebnisse zwischen den
  Kompositionen; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-40 — Nachweis der Autorisierung

- **Anforderung:** Die Funktionen nach LH-FA-50 und LH-FA-51 sind in jedem Release in der Basiskomposition und in jeder
  weiteren Komposition durch E2E-Szenarien reproduzierbar nachgewiesen, mit deterministischen Fixtures und einer
  steuerbaren Uhr. Pflichtfälle sind die Kriterien beider Anforderungen, die Übereinstimmung von Liste und
  Einzelentscheidung über erzeugte Bestände und die Negativfälle Verbot, Zyklus, Grenze, Mandant, Offenlegung, Änderung
  zu eigenen Gunsten, alter Stand und Freigabe bei der Aktivierung, Aktivierung ohne Aussperrung, Mandantenverwaltung,
  zeitgesteuerter Übergang und Zahl der Treffer. Das ist ein Release-Gate: Ein fehlender, nicht ausführbarer, nicht
  ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert die Veröffentlichung und gilt nie als bestanden. Die
  Dauer von Einzelentscheidung, Stapel und beiden Listenabfragen im Lastprofil von LH-QA-05 wird in jedem Release in der
  Basiskomposition und in jeder weiteren Komposition gemessen und im Release-Nachweis ausgewiesen; eine fehlende, nicht
  ausgeführte oder gescheiterte Messung blockiert die Veröffentlichung. Ein Zeitwert ist noch nicht festgelegt: Die
  gemessene Dauer blockiert nicht, bis eine Änderung des Lastenhefts einen Wert setzt. LH-QA-05 bleibt davon unberührt
  und gilt mit der ausgelieferten Policy.
- **Messmethode:** E2E mit Zustands-, Audit- und Entscheidungs-Assertions und maschinenlesbarem Bericht; Vergleich jeder
  Liste mit den Einzelentscheidungen über reproduzierbar erzeugte Bestände aus Rollen, Beziehungen, Verboten und
  Bedingungen; Vergleich der fachlichen Ergebnisse zwischen den Kompositionen; Messprotokoll mit Zusammensetzung des
  Modells (Rollen, vererbte Beziehungen, Verbote, Bedingungen) und des Bestands, Größe von Stapel und Listen, Dauer je
  Abfrageart und Fehlern, auf dem Runner und mit der Datenhaltung nach LH-QA-05; Gegenproben: ein entfernter Test bzw.
  Runner, eine entfernte Messung und eine Liste, die von der Einzelentscheidung abweicht, lassen das Gate fehlschlagen.

#### LH-QA-41 — Reproduzierbare SAP-SuccessFactors-Integrations-E2E

- **Anforderung:** Die Integrations-E2E des Quell-Adapters (LH-FA-53) und des Connectors (LH-FA-54) laufen in jedem
  Release je Komposition reproduzierbar mit deterministischen Fixtures gegen eine Emulation der Schnittstelle; ein
  fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw. Runner blockiert das Gate und gilt
  nie als bestanden.
- **Messmethode:** Reproduzierbare Emulation, die das Zugriffstoken prüft; der Bericht weist aus, dass sie das
  dokumentierte Protokollverhalten und nicht das Verhalten von SAP SuccessFactors belegt; ein Lauf gegen einen
  Test-Mandanten ist eine zusätzliche, nicht verlangte Prüfung; Zielzustands- und Audit-Assertions je Komposition;
  Pflichtinhalt sind die Kriterien aus LH-FA-53, LH-FA-54 und LH-FA-05 (Drift, Fremdbestand, Rechtegrenze, Quarantäne
  und manuelle Entscheidung) und die Betreiberanleitung; die Wirkung des Lebenszyklus weist zusätzlich LH-QA-32 nach,
  die Bestandsaufnahme LH-QA-38; Gegenprobe: ein entfernter Test bzw. Runner lässt das Gate fehlschlagen.

#### LH-QA-42 — Nachweis der Identitätsnachweise

- **Anforderung:** Die Funktionen nach LH-FA-56 und LH-FA-57 sind in jedem Release in der Basiskomposition und in jeder
  weiteren Komposition mit reproduzierbaren kryptografischen Testaufbauten ohne konkretes externes Produkt nachgewiesen.
  Das ist ein Release-Gate: Ein fehlender, nicht ausführbarer, nicht ausgeführter oder fehlgeschlagener Test bzw. Runner
  blockiert die Veröffentlichung und gilt nie als bestanden. Verifikationslatenz und Fehlerrate je Profil, mit und ohne
  Cache, im Lastprofil von LH-QA-05 werden in jedem Release in jeder Komposition gemessen und im Release-Nachweis
  ausgewiesen; eine fehlende, nicht ausgeführte oder gescheiterte Messung blockiert die Veröffentlichung. Zielwert
  des 95. Perzentils und Grenze der Fehlerrate sind noch nicht festgelegt: Bis eine Änderung des Lastenhefts sie setzt,
  blockiert der gemessene Wert die Veröffentlichung nicht, und die verbindliche Abnahme der Leistung setzt die Werte
  voraus. Ebenso setzt eine Änderung des Lastenhefts vor der verbindlichen Abnahme Statusalter, Uhrtoleranzen und
  Rotationsfenster sowie die zulässigen Algorithmen innerhalb der Profile; die Untergrenze der Schlüssellänge nach
  LH-FA-56 i) gilt unabhängig davon.
- **Messmethode:**
  - a) Sicherheit: profilbezogene positive und negative Testvektoren, Mandanten-, Replay-, Proxy- und
    Schlüsselbindungstests; je Grenze nach LH-FA-15 c) ein Nachweis genau auf der Grenze (angenommen) und einer darüber
    (abgewiesen).
  - b) Aktualität: Ablauf-, Uhrabweichungs-, Cache-, Widerrufs- und Rotationsgrenztests.
  - c) Resilienz: Ausfall von Vertrauensquellen, Neustart, Restore und konkurrierende Konfigurationswechsel; Gegenprobe:
    ein nach Restore wieder angenommener entfernter Anker oder gesperrter Nachweis lässt den Nachweis fehlschlagen.
  - d) Leistung: Verifikationslatenz und Fehlerrate je Profil, mit und ohne Cache, im Lastprofil von LH-QA-05;
    Entscheidungsregel: 95. Perzentil unter dem Zielwert, Fehlerrate unter der Grenze des Auftraggebers, sobald beide
    festgelegt sind.
  - e) Kompatibilität: bestehende OIDC-, IAM- und Governance-Regressionstests; unabhängige BLF-Komposition und
    Adapter-TCK.
  - f) Datenschutz: Prüfung von Audit, Fehlerantworten und Telemetrie auf unzulässige Nachweisinhalte; ein
    Payload-Scanner mit synthetischen Schlüsseln, Tokens und Zertifikatsinhalten muss wie bei LH-QA-03 null Treffer
    ergeben.

  Gegenprobe des Gates: ein entfernter Test bzw. Runner und eine entfernte Messung lassen das Gate fehlschlagen.

#### LH-QA-43 — Nachweis der dynamischen Policy

- **Anforderung:** Die Funktionen nach LH-FA-58 bis LH-FA-61 sind in jedem Release in der Basiskomposition und in jeder
  weiteren Komposition mit simulierten Quellen und simulierten Enforcement Points ohne konkretes externes Produkt
  nachgewiesen; ein fehlender, nicht ausgeführter oder fehlgeschlagener Nachweis blockiert die Veröffentlichung.
  Quantitative Zielwerte, Lastprofile, maximale Gültigkeiten, tolerierte Uhrabweichungen und Eskalationsfristen sind
  noch nicht festgelegt; die Werte setzt der Auftraggeber mit einer Änderung des Lastenhefts vor der verbindlichen
  Abnahme. Bis dahin gilt für Entscheidungslatenz und Invalidierung dasselbe wie für die Dauer nach LH-QA-40: In jedem
  Release wird in jeder Komposition gemessen und im Release-Nachweis ausgewiesen; eine fehlende, nicht ausgeführte oder
  gescheiterte Messung blockiert die Veröffentlichung, der gemessene Wert (Dauer und Fehlerrate) nicht; gemessen wird
  bis dahin im Lastprofil von LH-QA-05. Die verbindliche Abnahme von a) und b) setzt den Wert voraus.
- **Messmethode:**
  - a) Entscheidungslatenz: 95. Perzentil und Fehlerrate je Komposition im Lastprofil von LH-QA-05 messen; lokale und
    externe Komposition getrennt; Entscheidungsregel: 95. Perzentil unter dem Zielwert, Fehlerrate unter der Grenze des
    Auftraggebers.
  - b) Invalidierung: Zeit von wirksamer Änderung bis Invalidierung sowie bis bestätigter und verifizierter PEP-Wirkung
    getrennt messen; Ausfälle und verlorene Ereignisse einschließen; Entscheidungsregel: Zeit bis zur Invalidierung
    im 95. Perzentil unter dem Zielwert, eine Freigabe nach verlorener Benachrichtigung über ihre Gültigkeitsgrenze
    hinaus lässt den Nachweis fehlschlagen.
  - c) Aktualität: Grenzwerttests für Zeit, Uhrabweichung, Quellenalter, Cache und Ablauf; keine Freigabe mit ungültigem
    Pflichtnachweis.
  - d) Sicherheit: Negativtests für Mandantengrenzen, Stellvertretung, Replay, Auflagen, manipulierte Quellen und
    Rechteeskalation.
  - e) Resilienz: Fehler-, Konkurrenz-, Neustart- und Restore-Tests; kein Wiederaufleben alter Erlaubnisse; Gegenprobe:
    eine nach Neustart, Restore oder Reihenfolgewechsel wieder wirksame Erlaubnis lässt den Nachweis fehlschlagen.
  - f) Audit: Entscheidung und Wirkung korrelierbar; keine Secrets oder unzulässigen Kontextwerte in Audit, Erklärung
    oder Telemetrie; bestehende Audit-Schutzregeln gelten; ein Payload-Scanner mit synthetischen Secrets und
    Kontextwerten muss wie bei LH-QA-03 null Treffer ergeben.
  - g) Auswertungsgrenzen: Kontextbedingungen und Auflagen unter dokumentierten, versionierten Grenzen für Schritte,
    Rekursion und Datenvolumen nach LH-QA-14; ein Fall genau auf der Grenze wird ausgewertet, einer darüber ohne
    Freigabe mit Fehlerkennung abgebrochen, in jeder Komposition gleich.
  - h) Kompatibilität: Bestehende IAM-Policy- und Governance-Tests unverändert erfolgreich; unabhängige
    Nicht-IAM-Komposition und Adapter-TCK als Release-Nachweis.

  Zusätzlich werden Quellenentzug, Signalalter, verspätete Updates, Konflikte, Schlüsselwechsel und Restore mit
  simulierten Quellen getestet. Die Zeit bis zur Invalidierung wird getrennt von der technischen Entzugswirkung
  gemessen.

### 4.3 Randbedingungen

Randbedingungen sind Vorgaben des Auftraggebers oder von außen (Standards, Schnittstellen, Recht), die die Umsetzung
einschränken und keine Funktion beschreiben. Ein Eintrag, der keine solche Vorgabe ist, ist zurückgezogen.

#### LH-RB-01 — Plattform: Kotlin, JVM und Betriebsmodelle

- **Art:** technisch
- **Vorgabe:** Kotlin/JVM für Framework, Backend und Worker; produktiv unterstützter modularer Monolith ohne Kubernetes
  sowie Kubernetes als Zielplattform für den verteilten Betrieb, den der Anwender nicht nutzen muss. Unterstützt sind
  die zwei jüngsten JDK-LTS-Versionen sowie die aktuelle und die vorherige Kotlin-Minor-Version. Ausgenommen ist allein
  eine Integration für ein Anwendungsframework (LH-FA-16): Verlangt ihr Anwendungsframework eine höhere JDK- oder
  Kotlin-Version, unterstützt sie von den genannten allein die, die es zulässt; die Anwenderdokumentation nennt das.
- **Nachweis:** Framework-JAR und monolithische Referenzanwendung ohne Cluster sowie in jedem Release die
  Kubernetes-Testbereitstellung der weiteren Komposition prüfen; Build und Konformitätstest laufen je Baustein und Achse
  gegen jede von ihm unterstützte JDK-Version (mit der aktuellen Kotlin-Version) und gegen jede von ihm unterstützte
  Kotlin-Version (mit dem jüngsten JDK).

#### LH-RB-02 — zurückgezogen (Randbedingung)

Die Forderung nach einer Schichtung mit Driving und Driven Ports und Adaptern steht in LH-QA-04 und LH-FA-20. Die Nummer
bleibt vergeben.

#### LH-RB-03 — Telemetrie über OTLP

- **Art:** technisch
- **Vorgabe:** Telemetrie (Traces, Metriken, Logs) wird per OTLP an einen OpenTelemetry Collector als einheitlichen
  Empfänger exportiert (Anforderung: LH-QA-03); fachliches Audit wird unabhängig davon persistent gehalten.
- **Nachweis:** OTLP-Konfiguration, Telemetrie-Test und Audit-Integrationstest prüfen.

#### LH-RB-04 — zurückgezogen (Randbedingung)

Die Forderung nach einem eigenständigen, IAM-domänenunabhängigen Kern steht in LH-FA-09, LH-FA-12 und LH-QA-15. Die
Nummer bleibt vergeben.

#### LH-RB-05 — zurückgezogen (Randbedingung)

Die Nummer bleibt vergeben.

#### LH-RB-06 — zurückgezogen (Randbedingung)

Das Lastenheft verlangt eine maschinenlesbare SBOM (LH-FA-18, LH-QA-17) und legt ihr Format nicht fest. Die Nummer
bleibt vergeben.

#### LH-RB-07 — Authentisierung über OIDC

- **Art:** technisch
- **Vorgabe:** Authentisierung erfolgt über OpenID Connect (OIDC); Keycloak ist kein Pflicht-IdP. OIDC bleibt
  Pflichtprofil der Authentisierung; Keycloak bleibt kein Pflicht-IdP. Weitere Nachweisprofile nach LH-FA-24 sind
  zulässig, solange das Verhalten der OIDC-Authentisierung unverändert bleibt. Anforderungen: LH-FA-24, LH-FA-25,
  LH-FA-56.
- **Nachweis:** Tests der Tokenprüfung gemäß LH-FA-24 für die OIDC-Authentisierung; Integrations-E2E gegen eine reale
  Keycloak-Testinstanz (LH-QA-24) für die Keycloak-Anbindung.

#### LH-RB-08 — SCIM-2.0-Standard

- **Art:** technisch
- **Vorgabe:** Die Anbindung von SCIM-Zielsystemen folgt SCIM 2.0 (RFC 7642, RFC 7643, RFC 7644); ein Anwender muss kein
  SCIM-Zielsystem anbinden. Anforderung: LH-FA-28.
- **Nachweis:** Integrations-E2E gegen eine reale SCIM-Testinstanz (LH-QA-27).

#### LH-RB-09 — LDAP-v3-Standard

- **Art:** technisch
- **Vorgabe:** Die Anbindung von Verzeichnisdiensten folgt LDAP v3 (RFC 4510 bis RFC 4519); das Referenzverzeichnis ist
  OpenLDAP; ein Anwender muss kein Verzeichnis anbinden. Anforderung: LH-FA-29; für Active Directory gilt zusätzlich
  LH-RB-16.
- **Nachweis:** Integrations-E2E gegen eine reale Testinstanz des Referenzverzeichnisses (LH-QA-28).

#### LH-RB-10 — Öffentliche Ziel-APIs der Cloud- und Infrastruktur-Ziele

- **Art:** technisch
- **Vorgabe:** Die Anbindung der Ziele nach LH-FA-30 erfolgt über die öffentlich dokumentierten APIs der jeweiligen
  Anbieter bzw. Projekte; ein Anwender muss keines dieser Ziele anbinden. Anforderung: LH-FA-30. AWS IAM und AWS IAM
  Identity Center sind getrennte Ziele mit eigenen APIs. Die Authentisierung am Ziel erfolgt über Workload-Identität
  bzw. OIDC-Föderation, nicht über langlebige Schlüssel.
- **Nachweis:** Integrations-E2E je Ziel (LH-QA-29), einschließlich des Pflichtlaufs, in dem die Authentisierung per
  Workload-Identität (OIDC-Token-Validierung durch einen vorgeschalteten Proxy) gelingt, und der Konfigurationsprüfung,
  die einen langlebigen statischen Schlüssel abweist (LH-FA-30, LH-QA-29); ein Lauf mit Workload-Identität gegen ein
  echtes Testkonto ist die zusätzliche, nicht verlangte Prüfung von LH-QA-29.

#### LH-RB-11 — JDBC als Zugriffsschnittstelle der Datenbank-Ziele

- **Art:** technisch
- **Vorgabe:** Der Zugriff auf Datenbank-Ziele erfolgt über JDBC; unterstütztes Produkt ist PostgreSQL; ein Anwender
  muss kein Datenbank-Ziel anbinden. Anforderung: LH-FA-31.
- **Nachweis:** Integrations-E2E gegen eine reale Testdatenbank je unterstütztem Produkt (LH-QA-30).

#### LH-RB-12 — Datenschutz: personenbezogene Daten

- **Art:** rechtlich
- **Vorgabe:** Das Löschen personenbezogener Daten ist das Löschen des Objekts als Command mit Restrict-Semantik
  (LH-FA-02); es entfernt das Objekt einschließlich seiner Versionshistorie und seine Attributwerte und externen
  Kennungen in Aufträgen jedes Zustands (LH-FA-02, Boundary „Löschumfang“, dort auch die Ausnahme für einen Entzug an
  einem anderen Objekt; berechnete Werte anderer Objekte, in die seine Attribute eingegangen sind, entfernt es nach
  LH-FA-02; Ereignisse tragen keine Attributwerte, LH-FA-04); nach einem Restore der Datenhaltung (LH-QA-08) wird die
  Löschung anhand des Löschprotokolls erneut angewendet, bevor das Framework Anfragen bedient; Audit-Ereignisse tragen
  nur Kennungen, keine Klartext-Personendaten (LH-FA-06), ausgenommen die Korrelationskennung, die der Aufrufer in einer
  bei der Initialisierung festgelegten anderen Form mitgibt (LH-FA-08); sie steht in Ereignissen, Audit, Protokoll,
  Telemetrie (Span-Attribut `correlation_id`) und Fehlermeldungen auch nach dem Löschen; ebenso ausgenommen sind
  Kontosuchwerte in Audit-Ereignissen; sie sind nicht anonym und bleiben auch nach dem Löschen (LH-FA-06 e)); der Grund
  der Deaktivierung einer Identität (LH-FA-32) ist ein codierter Wert ohne Freitext, steht nur im System und im Audit
  und gelangt in kein Zielsystem, kein Log, keine Telemetrie und keine Fehlermeldung. Als pseudonymisiert definierte
  Attribute (LH-FA-33) tragen Objektzustand und Aufträge nur als Pseudonym; das Löschen des Objekts und die Vernichtung
  von Schlüsseln sind Bausteine der Löschung personenbezogener Daten. Beim Löschen einer mit einer führenden Quelle
  verknüpften Identität bleiben außer den Aufträgen mit dem Inhalt nach LH-FA-02 allein ein Sperrvermerk, der das
  Korrelationsmerkmal weder im Klartext noch rückrechenbar enthält (LH-FA-45 i)), und die Zuordnungen ihrer Principals
  ohne Klartext von Aussteller und Kennung (LH-FA-24 d)) sowie die Vermerke ihrer ruhenden Stellungen (LH-FA-32).
  Zuordnungen und diese Vermerke ohne Klartext bleiben auch beim Löschen jeder anderen Identität. Das Löschen entfernt
  auch die Werte der Identität in angehaltenen Läufen und im Bericht der Bestandsaufnahme sowie die Aufzeichnungen über
  Zuordnungen von Konten zu ihr (LH-FA-45 m), LH-FA-46 e)). Sperrvermerke, Sperren und Ausnehmungen liegen ohne
  Begründungstexte außerhalb der wiederherzustellenden Datenhaltung, ebenso das Einschränkungsprotokoll (LH-FA-55 b)),
  das nur Kennungen trägt. Audit und Telemetrie der Nachweisprofile (LH-FA-56, LH-FA-57) tragen keine personenbezogenen
  Zertifikatsinhalte über das Nötige hinaus. Evidenz, Erklärungen, historische Entscheidungen und Register der
  dynamischen Policy (LH-FA-58 bis LH-FA-61) tragen keine unnötigen personenbezogenen Rohdaten. Die Orientierung an der
  Datenschutz-Grundverordnung und an den BSI-Vorgaben regelt LH-RB-14. Die rechtliche Einordnung nach der
  Datenschutz-Grundverordnung nimmt der Datenschutzbeauftragte des Auftraggebers vor.
- **Nachweis:** Payload-Scanner mit synthetischen Personendaten über Audit-Ereignisse, Telemetrie, Fehlermeldungen sowie
  nach dem Löschen und nach einem Restore mit anschließender Wiederanwendung der Löschung über Objektspeicher,
  Versionshistorie, Ereignisse, Aufträge jedes Zustands und Aufzeichnungen über Zuordnungen von Konten ohne Treffer, in
  Aufträgen und diesen Aufzeichnungen auch nicht für externe Kennungen des Objekts, ausgenommen, was ein Entzug an einem
  anderen Objekt noch braucht, berechnete Werte anderer Objekte, bis sie nach LH-FA-02 zu entfernen sind, externe
  Kennungen anderer Objekte und Werte aus deren nicht berechneten Attributen (LH-FA-02) (LH-QA-03, LH-QA-23, LH-QA-08);
  derselbe Scanner findet den Grund der Deaktivierung und seinen Code in Zielsystemen, Logs, Telemetrie und
  Fehlermeldungen nicht (LH-QA-32); derselbe Scanner findet den Klartext pseudonymisierter Attribute weder im
  Objektzustand noch in Ereignissen, Aufträgen, Exporten, Logs, Telemetrie und Fehlermeldungen (LH-QA-33); derselbe
  Scanner findet Inhalte einer führenden Quelle weder in Logs noch in Audit-Ereignissen und das Korrelationsmerkmal
  einer gelöschten Identität nicht in ihrem Sperrvermerk (LH-QA-38); der Scanner wertet die Korrelationskennung, die der
  Aufrufer in einer bei der Initialisierung festgelegten anderen Form mitgibt, in Audit, Telemetrie und Fehlermeldungen
  nicht als Treffer, ebenso wenig einen mit dem Schlüssel des Mandanten gebildeten Kontosuchwert in Audit-Ereignissen,
  wohl aber jeden ohne Schlüssel gebildeten Hash einer externen Kennung, eines Namens, eines Distinguished Name oder
  eines Abgleichsmerkmals; Gegenprobe: eine Umsetzung, die einen solchen Hash (SHA-256) einträgt, lässt den Nachweis
  fehlschlagen; schriftliche Bestätigung der rechtlichen Einordnung durch den Datenschutzbeauftragten des Auftraggebers
  vor der Abnahme, die diese Ausnahme, die für Entzüge und bei anderen Objekten verbleibenden Angaben (LH-FA-02), die
  nach dem Löschen in Audit-Ereignissen verbleibenden Kontosuchwerte (LH-FA-06 e)) und die Kennungen der Principals im
  Export der Berechtigungsberichte (LH-FA-43 e)) einschließt.

#### LH-RB-13 — Veröffentlichung über Cloudsmith

- **Art:** technisch
- **Vorgabe:** Release-Artefakte werden ausschließlich über ein öffentliches Maven-Repository bei Cloudsmith im
  Open-Source-Plan veröffentlicht, nicht über Maven Central, und sind signiert (LH-FA-19); die Group-ID ist
  `io.github.pt9912.openiam` (Anforderungen: LH-FA-16, LH-FA-17). Verbraucher beziehen die Artefakte über die
  Repository-Adresse, die die Release-Dokumentation nennt.
- **Nachweis:**
  - a) Vor der Veröffentlichung, blockierend im Release-Gate: die Veröffentlichungsprüfung im isolierten
    Test-Repository mit Signatur- und Metadatenprüfung und den Consumer-Smoke-Tests (LH-QA-16) sowie die Prüfung, dass
    die Release-Konfiguration als Veröffentlichungsziel nur das Repository bei Cloudsmith nennt; das isolierte
    Test-Repository dieser Prüfung ist kein Veröffentlichungsziel.
  - b) Nach der Veröffentlichung: Die Consumer-Smoke-Tests lösen die Artefakte über die in der Release-Dokumentation
    genannte Repository-Adresse auf (LH-QA-16), und jede Datei des Publikationsmanifests wird über diese Adresse bezogen
    und mit Prüfsumme und Signatur gegen das vor der Veröffentlichung geprüfte Manifest verglichen. Ein Fehler ist im
    Release-Nachweis ausgewiesen; die veröffentlichte Version wird nicht überschrieben (LH-FA-17), und die Korrektur
    erscheint als neues Release. Gegenprobe: Eine nach der Prüfung vor der Veröffentlichung getauschte oder fehlende
    Datei ergibt einen Fehler.

#### LH-RB-14 — Orientierung an DSGVO und BSI-Vorgaben

- **Art:** rechtlich
- **Vorgabe:** Das System orientiert sich bei Datenschutz und Sicherheit an der Datenschutz-Grundverordnung (Art. 4 Nr.
  5 Pseudonymisierung, Art. 25 Datenschutz durch Technikgestaltung und durch datenschutzfreundliche Voreinstellungen,
  Art. 32 Sicherheit der Verarbeitung) und an den Bausteinen ORP.4 Identitäts- und Berechtigungsmanagement, OPS.1.1.5
  Protokollierung und CON.2 Datenschutz des IT-Grundschutz-Kompendiums des BSI sowie an den Technischen Richtlinien BSI
  TR-02102-1 (Kryptographische Verfahren: Empfehlungen und Schlüssellängen) für jedes kryptographische Verfahren des
  Systems, BSI TR-02102-2 (Verwendung von Transport Layer Security) für jede TLS-Verbindung des Systems und BSI
  TR-02102-4 (Verwendung von Secure Shell) für jede SSH-Verbindung des Systems. Das gilt auch für die Verfahren und die
  TLS-Verbindungen der Nachweisprofile (LH-FA-56) und für Evidenz, Erklärungen, historische Entscheidungen und Register
  der dynamischen Policy (LH-FA-58 bis LH-FA-61). Abweichungen in der Konfiguration der TLS- und SSH-Verbindungen regelt
  LH-FA-15.
  - a) Von den Bausteinen sind die Basis-Anforderungen Gegenstand der Abnahme; die Standard-Anforderungen und die
    Anforderungen bei erhöhtem Schutzbedarf sind nicht Gegenstand und im Abgleich als „nicht Gegenstand“ ausgewiesen.
    Es wird keine Konformität und keine Zertifizierung zugesagt (LH-FA-06, Out-of-Scope).
  - b) Maßgeblich sind die gelesenen Fassungen: BSI TR-02102-1, BSI TR-02102-2 und BSI TR-02102-4 jeweils in der Version
    2026-01, das IT-Grundschutz-Kompendium in der Edition 2023 und die Datenschutz-Grundverordnung (Verordnung (EU)
    2016/679) in der amtlichen deutschen Fassung einschließlich ihrer Berichtigungen. Eine neuere Fassung zugrunde zu
    legen ist eine Änderung des Lastenhefts.
- **Nachweis:** Ein dokumentierter, im Release-Nachweis archivierter Abgleich der Anforderungen dieses Lastenhefts mit
  den genannten Quellen: je Anforderung bzw. Maßnahme der Quelle (bei den Bausteinen je Basis-Anforderung) die Stelle
  der Umsetzung und der Status (erfüllt, teilweise, nicht Gegenstand) mit Begründung; für jedes kryptographische
  Verfahren des Systems und jede Festlegung der TLS- und SSH-Verbindungen der Abgleich mit der jeweiligen Technischen
  Richtlinie (konform, abweichend, in der Richtlinie nicht geregelt) mit der Fassung nach b); eine Abweichung ist
  ausgewiesen und vom Security Owner entschieden. Der Abgleich ist vollständig, wenn jedes im System festgelegte
  kryptographische Verfahren einen Eintrag trägt; ein Verfahren ohne Eintrag lässt die Prüfung fehlschlagen.

#### LH-RB-15 — Lizenz MIT

- **Art:** rechtlich
- **Vorgabe:** Das Projekt und jedes veröffentlichte Artefakt stehen unter der MIT-Lizenz.
- **Nachweis:** Der Quelltext des Projekts und jedes veröffentlichte Artefakt tragen den Text der MIT-Lizenz; die
  Veröffentlichungsprüfung (LH-QA-16) prüft die Lizenzangabe MIT in den POM-Metadaten jedes veröffentlichten Artefakts
  und in seiner SBOM (LH-FA-18).

#### LH-RB-16 — Active-Directory-Zugriff

- **Art:** technisch
- **Vorgabe:** Der Zugriff auf [Active Directory](#glossar-active-directory) erfolgt über LDAP (LDAP v3, LH-RB-09) mit
  Transportabsicherung (LH-FA-05 c), LH-FA-15); die Schnittstelle gehört zum Threat Model (LH-FA-13). Ein Anwender muss
  kein Active Directory anbinden. Das Lastenheft schreibt für die Testinstanz kein Produkt vor. Anforderung: LH-FA-44.
- **Nachweis:** Integrations-E2E gegen eine reproduzierbare Testinstanz eines AD-kompatiblen Domänencontrollers
  (LH-QA-36) einschließlich des Negativfalls, in dem ohne Transportabsicherung keine Verbindung aufgebaut und keine
  Zugangsdaten übertragen werden.

#### LH-RB-17 — SAP-SuccessFactors-Schnittstelle

- **Art:** technisch
- **Vorgabe:** Die Anbindung von [SAP SuccessFactors](#glossar-sap-successfactors) erfolgt über dessen öffentlich
  dokumentierte OData-Schnittstelle mit Transportabsicherung. Die Anmeldung erfolgt allein über OAuth 2.0 oder OpenID
  Connect mit Zugriffstoken, nie mit Benutzername und Passwort an der Schnittstelle (HTTP Basic). Die Schnittstelle
  gehört zum Threat Model (LH-FA-13). Ein Anwender muss SAP SuccessFactors nicht anbinden. Anforderung: LH-FA-53,
  LH-FA-54.
- **Nachweis:** Integrations-E2E (LH-QA-41) einschließlich der Negativfälle, in denen ein Aufruf ohne gültiges
  Zugriffstoken abgewiesen wird, ohne Transportabsicherung keine Verbindung entsteht und die Konfiguration keine Angabe
  für eine Anmeldung mit Benutzername und Passwort an der Schnittstelle annimmt.

#### LH-RB-18 — Normen der Nachweisprofile

- **Art:** technisch
- **Vorgabe:** Die Prüfung der Nachweisprofile folgt den normativen Fassungen: RFC 9068 (JWT Access Token, soweit dieses
  Format verwendet wird), RFC 8725 (JWT BCP), RFC 5280 (X.509-Pfadprüfung), RFC 6960 (OCSP, soweit OCSP verlangt ist),
  RFC 8446 (TLS 1.3) sowie den SPIFFE-Spezifikationen für X.509-SVID und JWT-SVID in der bei der Abnahme dokumentierten
  Fassung. Anforderungen: LH-FA-24, LH-FA-36, LH-FA-56.
- **Nachweis:** Profilbezogene positive und negative Testvektoren je Norm mit reproduzierbaren Testnachweisen ohne
  konkretes externes Produkt.

## 5. Globale Out-of-Scope-Punkte

Die folgenden Punkte sind ausgeschlossen. Eine Aufnahme eines dieser Punkte braucht eine Änderung des Lastenhefts.

- Keine Ausführung kundeneigener Skripte, Plugins oder beliebiger SQL-Abfragen.
- Keine eingehende Provisionierung durch fremde Systeme (das System als SCIM-Server): Übernommen wird allein aus
  führenden Quellen, die das System liest (LH-FA-45); ausgeliefert werden als Quell-Adapter allein die CSV-Datei und SAP
  SuccessFactors (LH-FA-53). Zurück schreibt das System in eine Quelle allein als Provisionierungsziel mit dessen Regeln
  (LH-FA-54).
- Keine Definition, Änderung oder Entfernung von Objekttypen und Feldern durch Administratoren zur Laufzeit: Typen
  werden im Code deklariert (LH-FA-01); die Metadaten-API schreibt keine Typen und liest sie nur.
- Keine Veröffentlichung eines neuen Stands der Typen in einer laufenden Anwendung ohne Neustart und keine Migration des
  Schemas durch das Framework: Eine Änderung der Typen ist ein neues Release und gilt ab der Initialisierung (LH-FA-01,
  LH-FA-34).
- Keine eigene Anmeldung: Das Framework meldet niemanden an und bietet weder Mehr-Faktor-Anmeldung noch Single Sign-on
  noch Föderation mit einem externen Identity Provider; Aufrufer authentisiert es über verifizierte Identitätsnachweise
  eines externen Ausstellers außerhalb des Frameworks (LH-FA-24). Das Framework meldet weiter niemanden an und stellt
  keine Nachweise aus. Die Authentisierung der Connectoren an ihren Zielen (LH-FA-30 d)) ist davon nicht berührt.
- Kein Privileged Access Management: kein Tresor für Anmeldedaten, keine Passwortrotation und keine
  Sitzungsaufzeichnung. Gegenstand sind allein die auch dort verwendeten Funktionen Genehmigung (LH-FA-39) und
  befristete Zuweisung (LH-FA-41).
- Kein Betrieb eines Active Directory: keine Überwachung seiner Änderungen und keine Härtung gegen Angriffe; Gegenstand
  ist allein die Provisionierung (LH-FA-44). Passwort und erstes Aktivieren neu angelegter Konten sind Sache des
  Betriebs der Active Directory.
- Keine Verpflichtung zu einer bestimmten UI oder zu allen denkbaren Connectoren: Connectoren gibt es für die
  Provisionierungsziele nach LH-FA-05 f).
- Keine Zusage für andere Verzeichnisdienste als das LDAP-Referenzverzeichnis (LH-RB-09) und Active Directory
  (LH-FA-44).
- Keine Pflicht zur Nutzung von Kubernetes, eines Messaging-Brokers oder Temporal im Monolithen.
- Kein eigener Autorisierungsserver und kein eigener Rechtespeicher: Die ausgelieferte Policy läuft im Prozess der
  Anwendung ohne zweiten Datenbestand. Keine zur Laufzeit definierten Beziehungstypen, keine wählbaren Konsistenzstufen
  und keine Rechte über Mandantengrenzen (LH-FA-50). Die Register der dynamischen Policy liegen in derselben
  Datenhaltung und sind kein Rechtespeicher. Das Konsistenzmodell der dynamischen Policy ist fest und nicht wählbar; die
  ausdrücklich erlaubte Offline-Nutzung einer Quelle (LH-FA-60 h)) ist eine deklarative Regel je Pflichtinformation,
  keine Konsistenzstufe.
- Keine Funktionstrennung für Rechte aus Beziehungen oder Bedingungen und keine Rezertifizierung dieser Rechte: Die
  Funktionstrennung erfasst nur Rollenzuweisungen, die Rezertifizierung nur Rollenzuweisungen und Zugriffe aus
  Zugriffsangeboten (LH-FA-40, LH-FA-42, LH-FA-50, LH-FA-52 h)).
- Keine Veröffentlichung von Container-Images: Das Projekt liefert Quelltext, die veröffentlichten Artefakte und die
  Beschreibung, wie Images gebaut werden.
- Keine mandantenübergreifende Abfrage, Auswertung oder Relation, kein Verschieben eines Objekts zwischen Mandanten und
  kein Principal mit Datenzugriff über Mandanten (LH-FA-36, LH-FA-37).
- Keine mandantenspezifischen Typen und keine physische Trennung (eigene Datenbank, eigener Prozess), keine
  Ressourcenquote und keine Leistungszusage je Mandant: Die Mandanten einer Installation teilen Typen, Datenhaltung und
  Ressourcen (LH-FA-36).
- Keine vorgegebene Benutzeroberfläche und keine Anforderung an Bedienbarkeit, Barrierefreiheit und
  Internationalisierung einer Benutzeroberfläche. Einstieg, Dokumentation und Fehlermeldungen der Library regelt
  LH-QA-31; Fehler werden zusätzlich über stabile Fehlerkennungen maschinenlesbar ausgewiesen (LH-FA-08).
- Keine Zusage einer Verfügbarkeit, etwa als Anteil je Zeitraum, und kein Probebetrieb als Nachweis: Zugesagt sind
  Wiederherstellung und Wiederanlauf nach LH-QA-08.

## 6. Glossar

| Begriff | Bedeutung im Lastenheft |
|---|---|
| <a id="glossar-abbildung"></a>Abbildung | Teil der Connector-Konfiguration, der für jedes Ziel festlegt, welche Zielobjekte, Attribute und Zuordnungen der Connector verwaltet (Gegenstand des Ziels), über welches Abgleichsmerkmal er sie wiedererkennt und welche Operationen, etwa das Löschen, er ausführen darf |
| <a id="glossar-abgeleitetes-recht"></a>Abgeleitetes Recht | Recht, das das Berechtigungsmodell nicht aus der Berechtigung einer zugewiesenen Rolle, sondern aus Beziehungen des Objektmodells oder aus Bedingungen ergibt; es ist nicht als eigenes Recht gespeichert und von Funktionstrennung, Rezertifizierung und Berechtigungsbericht nicht für sich erfasst; Rezertifizierung und Berechtigungsbericht erfassen die Zugriffe aus Zugriffsangeboten, aus denen solche Rechte folgen können (LH-FA-50, LH-FA-52 h)) |
| <a id="glossar-abgleichsmerkmal"></a>Abgleichsmerkmal | Merkmal, über das ein vorhandenes Zielobjekt einem Objekt des Systems zugeordnet wird, damit es wiederverwendet statt doppelt angelegt wird |
| <a id="glossar-absicherung-audit"></a>Absicherung (Audit) | Signierter Nachweis über den Stand der Audit-Ereignisse eines Mandanten zu einem Zeitpunkt, erzeugt mit dem Schlüssel dieses Mandanten (Signaturschlüssel), der außerhalb der Audit-Datenhaltung liegt und dem Zugriff auf die Datenhaltung allein nicht zugänglich ist; er entsteht im Abstand von höchstens 24 Stunden und bei jedem Lauf des Aufbewahrungsverfahrens (LH-QA-13) |
| <a id="glossar-active-directory"></a>Active Directory | Verzeichnisdienst für Benutzer und Gruppen einer Domäne und Provisionierungsziel des Systems mit eigenem Connector; Zugriff über LDAP mit Transportabsicherung (LH-FA-44, LH-RB-16); Konten legt das Framework deaktiviert und ohne Passwort an; nicht Entra ID |
| <a id="glossar-adapter"></a>Adapter | Baustein außerhalb des Hexagons, der einen Port mit einer Technik oder einem Zielsystem verbindet (Driving Adapter oder Driven Adapter); der Anwender kann eigene Adapter schreiben (LH-FA-21), jedes Release liefert die Adapter nach LH-FA-16 a); ein Anwender muss sie nicht einbinden |
| <a id="glossar-anwendung"></a>Anwendung | Programm, das das Framework als Library einbettet und betreibt; die Referenzanwendung ist eine. Was eine Anwendung über die Ports des Frameworks hinaus tut, legt das Lastenheft nicht fest |
| <a id="glossar-anwendungsschicht"></a>Anwendungsschicht | Use Cases und Port-Verträge auf dem Kern, die IAM-/IGA-Module; zusammen mit dem Kern das Hexagon |
| <a id="glossar-audit-trail"></a>Audit-Trail | Persistierter fachlicher Änderungs- und Entscheidungsnachweis aus append-only erfassten Audit-Ereignissen |
| <a id="glossar-audit-installation"></a>Audit der Installation | Audit-Ereignisse der Installation: zum Berechtigungsmodell der Installation, zu abgewiesenen Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten, zum Abschalten der Ablage, zur Abweichung der Dauerhaftigkeit im Messaging-Broker, zur Rückkehr eines Messaging-Brokers zur Zustellung im Prozess, zu Abweichungen der Transportabsicherung, die global oder für eine Verbindung ohne Zielsystem gelten, zu abweichenden Mindestlängen der Signaturschlüssel eines Ausstellers, zu Abweisungen, weil ein Aussteller für den genannten Mandanten nicht gilt, zu den Abweisungen oberhalb der festgelegten Zahl je Aussteller und Zeitfenster als Sammelereignis und zum Entfernen der Audit-Ereignisse eines gelöschten Mandanten; es gehört keinem Mandanten, und für Aufbewahrung, Absicherung mit eigenem Schlüssel und Prüfung gilt dasselbe wie für das Audit eines Mandanten (LH-FA-02, LH-FA-04, LH-FA-06 f), LH-FA-10, LH-FA-15, LH-FA-24, LH-FA-36, LH-FA-37, LH-FA-50 j)) |
| <a id="glossar-ausschnitt"></a>Ausschnitt (einer Komposition) | Teil einer Komposition der Referenzanwendung, der für ein Szenario startet: dieselben Bausteine mit derselben Verdrahtung und denselben Adaptern wie in ihr, ohne die übrigen. Kein Baustein, dessen Wirkung das Szenario prüft, fehlt oder ist nachgebildet. Keine eigene Komposition (LH-QA-21) |
| <a id="glossar-basiskomposition"></a>Basiskomposition | Komposition, die die Referenzanwendung in jedem Release bildet: alles in einem JVM-Prozess, ohne Broker und Workflow-Server |
| <a id="glossar-befristete-zuweisung"></a>Befristete Zuweisung | Zuweisung einer Rolle an eine Identität mit Beginn oder Ende; sie wirkt ab dem Beginn bis vor das Ende, und am Ende entzieht das Framework sie zeitgesteuert (LH-FA-41) |
| <a id="glossar-berechtigungsabfrage"></a>Berechtigungsabfrage | Abfrage zur ausgelieferten Policy: Erklärung einer Entscheidung, mehrere Entscheidungen in einem Aufruf, Objekte, auf denen eine Identität eine Aktion darf, und Identitäten, die eine Aktion an einem Objekt dürfen (LH-FA-51); verschieden vom Berechtigungsbericht, der Rollenzuweisungen ausweist |
| <a id="glossar-berechtigungsbericht"></a>Berechtigungsbericht | Abruf und Export je Mandant, wer welche Rolle und welchen Zugriff aus einem Zugriffsangebot hat, seit wann, bis wann und mit welcher Herkunft, dazu je Identität ihre Person und die ihr zugeordneten Principals (LH-FA-43) |
| <a id="glossar-berechtigungsmodell"></a>Berechtigungsmodell | Je Mandant der Teil des Regelkatalogs, aus dem die ausgelieferte Policy entscheidet: welche Rollen, Beziehungen und Bedingungen was erlauben oder verbieten, mit erwarteten Entscheidungen als Prüffällen; versioniert, als privilegierte Regeländerung von Ersteller und Freigebendem unterschrieben (LH-FA-14) und ohne Erlaubnis der Policy aktivierbar (LH-FA-50 e)). Daneben hat die Installation ein eigenes Berechtigungsmodell allein für die Mandantenverwaltung (LH-FA-50 j)). Nicht das Objektmodell, das die Typen deklariert |
| <a id="glossar-bestandsaufnahme"></a>Bestandsaufnahme | Angefordertes, nur lesendes Erfassen aller Konten eines Ziels im Geltungsbereich mit Einstufung als verwaltet, technische Identität, ausgenommen, zuordenbar, nicht zuordenbar, mehrdeutig oder verwaist (LH-FA-46) |
| <a id="glossar-betriebsart-genehmigungen"></a>Betriebsart der Genehmigungen | Zwei-Personen-Betrieb (Vorgabe) oder Ein-Personen-Betrieb für Ausnahmen, Risikoakzeptanzen und die gemeinsame Freigabe eines inkompatiblen Release im Projekt (LH-QA-18 f)); nicht die [Vier-Augen-Regel](#glossar-vier-augen-regel) des laufenden Systems |
| <a id="glossar-blf"></a>BLF | Business Logic Framework: der framework- und domänenunabhängige Kotlin/JVM-Kern |
| <a id="glossar-blf-kern"></a>BLF-Kern | Domain des Frameworks: domänenneutrales Objektmodell, Regeln, Engine, Prozesse, Katalog und Security; kennt weder IAM noch ein Produkt |
| <a id="glossar-boundary"></a>Boundary | Grenzfall, der definiertes Verhalten verifiziert |
| <a id="glossar-connector"></a>Connector | Austauschbarer Driven Adapter, der Operationen an einem Zielsystem ausführt und dessen Zielzustand liest; er trifft keine kundenspezifischen fachlichen Entscheidungen (LH-FA-12) |
| <a id="glossar-connector-konfiguration"></a>Connector-Konfiguration | Versionierte, vor Aktivierung validierte Konfiguration eines Connectors ohne ausführbaren Code (LH-QA-01) |
| <a id="glossar-dauerhafte-warteschlange"></a>Dauerhafte Warteschlange | Dauerhafte, wiederanlaufbare Warteschlange für Berechnungsaufträge; die Art der Persistenz legt das Lastenheft nicht fest |
| <a id="glossar-dauerhafter-fehlerstatus"></a>Dauerhafter Fehlerstatus | Zustand eines Provisionierungsauftrags nach einem dauerhaften Fehler; er wird wie die Quarantäne nicht automatisch weiterverarbeitet (LH-FA-05) |
| <a id="glossar-dieselbe-person"></a>Dieselbe Person | Eine Identität der Art `PERSON`, die Dienstidentitäten, für die sie verantwortlich ist, und alle Principals dieser Identitäten; Maßstab jeder Vier-Augen- und Selbstausschlussregel und der Funktionstrennung (LH-FA-06 k), LH-FA-40) |
| <a id="glossar-driven-adapter"></a>Driven Adapter | Technischer Ausgang, der einen Outbound Port implementiert |
| <a id="glossar-driving-adapter"></a>Driving Adapter | Technischer Eingang, der einen Inbound Port aufruft |
| <a id="glossar-einschraenkungsprotokoll"></a>Einschränkungsprotokoll | Je Mandant in der Ablage außerhalb der wiederherzustellenden Datenhaltung geführte Aufzeichnung der bestätigten Einschränkungen der Rechte einer Identität (Setzen und Aufheben einer Sicherheitssperre, Austritt, Lösen und Ändern der Zuordnung eines Principals, Beenden einer Zuweisung oder eines Zugriffs aus einem Zugriffsangebot) ohne Personendaten; bei einer Sicherheitssperre mit ihrem Auslöser in nicht rückrechenbarer Form; die Initialisierung wendet sie an, bevor das Framework Anfragen bedient (LH-FA-55) |
| <a id="glossar-entwickler-integrator"></a>Entwickler/Integrator | Stakeholder (§2), der das Framework in eine Anwendung einbettet und die Typen im Code deklariert |
| <a id="glossar-erstuebernahme"></a>Erstübernahme | Erstmalige Zuordnung eines im Ziel vorhandenen, nicht vom System angelegten Objekts zu einem Objekt des Systems über das Abgleichsmerkmal, auf bestätigte Anforderung (LH-FA-46) oder, nur wenn das Ziel die automatische Erstübernahme einschaltet, durch einen Auftrag (LH-FA-05 j), LH-FA-25) |
| <a id="glossar-externe-entscheidung"></a>Externe Entscheidung | Eine Entscheidung, die ein Enforcement Point außerhalb des Frameworks über den Entscheidungs-Port für einen Zugriff anfordert, den er selbst durchsetzt. Jede andere Entscheidung, auch über die Driving Ports des Frameworks und der IAM-Module, ist intern und folgt LH-FA-50 f). Für eine externe Entscheidung gilt ein berechnetes Attribut, dessen Neuberechnung aussteht, als veraltet (LH-FA-59 b)) |
| <a id="glossar-externer-identitaetsbereich"></a>Externer Identitätsbereich | Von einem externen System abgegrenzter Bereich von Identitäten und Berechtigungen (etwa ein Realm, eine Domäne, ein Konto oder ein Namespace); ein Mandant ist kein externer Identitätsbereich, er kann einen oder mehrere solcher Bereiche eines Zielsystems verwenden |
| <a id="glossar-framework"></a>Framework | Die Lieferung des Projekts, die veröffentlichte Library: alles, was die hexagonale Architektur ausmacht (BLF-Kern, Anwendungsschicht, Ports, Adapter) und das Werkzeug (Testkit); Gegenstand aller Zusagen des Lastenhefts. Die Komposition, die Referenzanwendung und die Testaufbauten gehören nicht dazu (§1) |
| <a id="glossar-framework-typ"></a>Framework-Typ | Vom Framework in einem seiner fachlichen Module gelieferter Objekttyp, etwa Identität, Rolle oder Konto; das Framework gibt ihn für Erweiterungen frei oder nicht (LH-FA-01) |
| <a id="glossar-fuehrende-quelle"></a>Führende Quelle | Je Mandant konfiguriertes, über einen Driven Port gelesenes System oder eine Datei, deren Vollbestand Identitäten anlegt und ändert und deren geführte Attribute auf keinem anderen Weg änderbar sind; ausgeliefert ist der Adapter für eine CSV-Datei (LH-FA-45) |
| <a id="glossar-funktionstrennung"></a>Funktionstrennung (SoD) | Regeln je Mandant über unverträgliche Rollen, die eine Person ([dieselbe Person](#glossar-dieselbe-person)) über ihre Identitäten nicht gleichzeitig tragen soll (Segregation of Duties); eine Ausnahme ist auf höchstens 90 Tage befristet und vom Security Officer genehmigt, der weder die zugehörige Zugriffsanfrage genehmigt noch die Rolle selbst zuweist; sie endet auch mit dem Austritt (LH-FA-40) |
| <a id="glossar-geltungsbereich"></a>Geltungsbereich | Teil des Zielsystems, in dem der Connector tätig wird: bei Keycloak ein Realm, bei SCIM ein Dienst (eine Service-Instanz), bei LDAP ein Teilbaum (die Suchbasis der Abbildung), bei Active Directory ein Teilbaum einer Domäne (die Suchbasis der Abbildung), bei den Cloud- und Infrastruktur-Zielen nach LH-FA-30, bei JDBC die Tabellen der Abbildung bzw. die Konten und Rollen ihrer Positivliste in einer Datenbank |
| <a id="glossar-genehmigung"></a>Genehmigung | Zustimmung zu einer Zugriffsanfrage in den bis zu drei Stufen der Rolle durch Principals, die sie je Stufe bestimmt ([Vorgesetzte](#glossar-vorgesetzte) des Begünstigten, Verantwortliche oder benannte Genehmigende), oder durch deren [Vertretung](#glossar-vertretung), und denen die Policy das Genehmigen ausdrücklich erlaubt; keiner von ihnen ist Antragsteller oder Begünstigter oder [dieselbe Person](#glossar-dieselbe-person) wie sie (LH-FA-39). Davon verschieden ist die Freigabe, etwa eines Regelpakets (LH-FA-14), einer Rollenänderung (LH-FA-38) oder einer Rückführung (LH-FA-33) |
| <a id="glossar-grund-der-deaktivierung"></a>Grund der Deaktivierung (`lifecycleReason`) | Pflichtangabe des Zustands `DISABLED`: ein Wert der geschlossenen, codierten Menge `LEFT` (Austritt), `TEMPORARY_ABSENCE` (Beurlaubung, Elternzeit, unbezahlter Urlaub, Sabbatical) und `SECURITY_HOLD` (Sicherheitssperre); kein Freitext, nicht zu verwechseln mit dem Ursachencode eines Provisionierungsauftrags (LH-FA-32, LH-FA-05) |
| <a id="glossar-iam"></a>IAM (Identity and Access Management) | Verwaltung von Identitäten und ihrer Zugriffsrechte; im Lastenheft die IAM-Anwendungsfälle, aus dem Access Management darunter Rollenpflege und befristete Zuweisung, dazu die Autorisierung mit Berechtigungsabfragen (LH-FA-50, LH-FA-51); eine Anmeldung gehört nicht dazu (§5) |
| <a id="glossar-iam-anwendungsfall"></a>IAM-Anwendungsfall | Anlegen, Ändern oder Deaktivieren einer Identität (Deaktivieren mit Grund, LH-FA-32) sowie Zuweisen oder Entziehen einer Rolle; dazu die Governance-Anwendungsfälle: Pflegen einer Rolle sowie Freigeben, Ablehnen und Zurückziehen einer Rollenänderung (LH-FA-38), Beantragen, Genehmigen, Ablehnen und Zurückziehen einer Zugriffsanfrage (LH-FA-39), Pflegen einer Funktionstrennungsregel und Genehmigen einer Ausnahme (LH-FA-40), befristetes Zuweisen (LH-FA-41), Anlegen einer Rezertifizierungskampagne und Entscheiden in ihr (LH-FA-42) und Abrufen eines Berechtigungsberichts (LH-FA-43); dazu die Anwendungsfälle nach LH-FA-45 bis LH-FA-49 (Konfigurieren, Starten, Prüfen und Freigeben eines Laufs einer führenden Quelle, Bestandsaufnahme mit Zuordnen und Ausnehmen, Pflegen von Organisationseinheiten und Vorgesetzten, Setzen von Eintritts- und Austrittsdatum, Benennen der Verantwortlichen einer Dienstidentität, Entknüpfen, Entfernen einer Quelle, Aufheben einer Sperre, Setzen des Wiedereintrittsdatums, Freigeben der Konfiguration einer führenden Quelle, Zuordnen, Ändern und Lösen eines Principals samt Zustimmen, Ablehnen und Zurückziehen, Bestätigen ruhender Beziehungen); Lesen der Zuordnungen der Principals (LH-FA-24 j)); Freigeben und Abfragen zurückgehaltener Aufträge nach einem Restore (LH-FA-55 h), i)); jeweils im Mandantenkontext und mit Policy-Prüfung, jede Änderung mit Audit-Ereignis; diese Anwendungsfälle prüfen LH-FA-26 und LH-FA-27 |
| <a id="glossar-iam-api"></a>IAM-API | Öffentliche, versionierte, typisierte In-Process-Schnittstelle der IAM-Library, über die die IAM-Anwendungsfälle aufgerufen werden |
| <a id="glossar-identitaetsart"></a>Identitätsart, Dienstidentität | Unveränderliche Art einer Identität: `PERSON` oder `SERVICE`; eine Dienstidentität (`SERVICE`) hat eine verantwortliche Identität der Art `PERSON`, mit der sie [dieselbe Person](#glossar-dieselbe-person) ist, und ein Principal mit Dienstidentität führt keine entscheidende Handlung aus (LH-FA-06 j), LH-FA-49) |
| <a id="glossar-identitaetslebenszyklus"></a>Identitätslebenszyklus | Zustände einer Identität im System: `PLANNED` (Eintritt bevorstehend, keine Konten in Zielen), `ACTIVE`, `DISABLED` (mit Grund der Deaktivierung) und `DELETED` (die verwalteten Konten in den Zielen sind gelöscht, die Identität bleibt im System); Zustand und Grund bestimmen den Sollzustand der Konten (LH-FA-32) |
| <a id="glossar-identity-und-access"></a>Identity und Access | IAM-Module für Identitäten (Anlegen, Ändern, Deaktivieren mit Grund, Reaktivieren; Lebenszyklus nach LH-FA-32; Übernahme aus führenden Quellen, Organisation, Datierung und Dienstidentitäten nach LH-FA-45, LH-FA-47 bis LH-FA-49) und Berechtigungen (Rollen pflegen, zuweisen und entziehen, auch befristet) sowie für die Governance (Zugriffsanfragen mit Genehmigung, Funktionstrennung, Rezertifizierung, Berechtigungsberichte; LH-FA-38 bis LH-FA-43 und LH-FA-52) und für die Autorisierung (Berechtigungsmodell und Berechtigungsabfragen, LH-FA-50, LH-FA-51) |
| <a id="glossar-iga"></a>IGA (Identity Governance and Administration) | Steuerung und Nachweis der Berechtigungen von Identitäten: Rollen- und Berechtigungskatalog, Zugriffsanfragen mit Genehmigung, Funktionstrennung, befristete Zuweisungen, Rezertifizierung und Berechtigungsberichte (LH-FA-38 bis LH-FA-43 und LH-FA-52) zusammen mit Lebenszyklus der Identität, Provisionierung, Bestandsaufnahme der Ziele und Organisationsstruktur |
| <a id="glossar-installation"></a>Installation | Einheit aus Datenhaltung und Prozessen, die der Plattformbetreiber betreibt; sie führt einen oder mehrere Mandanten und teilt ihnen Typen (einen Snapshot), Schema und Datenhaltung (LH-FA-36) |
| <a id="glossar-jdbc"></a>JDBC | Java-Standardschnittstelle für den Zugriff auf relationale Datenbanken; das System nutzt sie als Client für Datenbank-Ziele (LH-FA-31) |
| <a id="glossar-joiner-mover-leaver"></a>Joiner, Mover, Leaver | Lebenszyklusereignisse einer Identität: Eintritt (Joiner), Änderung (Mover) und Austritt (Leaver); der Austritt ist im System der Übergang nach `DISABLED` mit dem Grund `LEFT` (LH-FA-32); in den Kriterien der Provisionierungsziele bezeichnen sie die Wirkung im Zielsystem (Anlegen, Ändern von Stammdaten und Zuordnungen, Deaktivieren bzw. Entziehen der Zuordnungen), nicht die Fachprozesse der Anwendung (LH-FA-22, Out-of-Scope) |
| <a id="glossar-komposition"></a>Komposition | Verdrahtung von Kern, Ports und Adaptern zu einer lauffähigen Anwendung; ihr Verhalten richtet sich nach den gebundenen Adaptern; sie ist Sache der Anwendung; das Framework liefert Bausteine und beschreibt in der Anwenderdokumentation, wie man sie bildet (LH-FA-10), aber keine Komposition |
| <a id="glossar-konformitaetssuite"></a>Konformitätssuite | Dieselben fachlichen Testfälle für die Basiskomposition und jede weitere Komposition der Referenzanwendung |
| <a id="glossar-kontosuchwert"></a>Kontosuchwert | Mit einem Schlüssel des Mandanten gebildeter Wert, der im Audit die externe Kennung, den Namen oder den Distinguished Name eines Kontos im Zielsystem oder eines Eintrags mit einem Verweis darauf vertritt. Er ist nicht anonym: Dieselbe Angabe in derselben Schreibweise ergibt je Ziel und Schlüssel denselben Wert, sodass sich Ereignisse auch ohne Schlüssel verbinden lassen, und wer den Schlüssel nutzen kann, kann eine bekannte oder vermutete Angabe gegen ihn prüfen. Ohne den Schlüssel lässt sich die Angabe aus ihm nicht bestimmen. Verschieden vom Suchwert einer Gleichheitsabfrage und vom Pseudonym (LH-FA-33) |
| <a id="glossar-korrelationsmerkmal"></a>Korrelationsmerkmal | Genau ein eindeutiges Merkmal der Abbildung einer führenden Quelle, über das ein Datensatz einer Identität zugeordnet wird (LH-FA-45); verschieden vom Abgleichsmerkmal eines Provisionierungsziels |
| <a id="glossar-langlebiger-statischer-schluessel"></a>Langlebiger statischer Schlüssel | Zugangsschlüssel oder Token, das nicht aus einer Workload-Identität bzw. OIDC-Föderation entsteht und nicht von selbst abläuft (etwa ein dauerhaft gültiger Access Key) |
| <a id="glossar-ldap"></a>LDAP | Lightweight Directory Access Protocol v3 (RFC 4510–4519); Protokoll zum Zugriff auf Verzeichnisdienste. Das System tritt nur als Client auf (LH-FA-29, LH-FA-44) |
| <a id="glossar-loeschfrist"></a>Löschfrist | Konfigurierbare Frist in ganzen Tagen (mindestens ein Tag), die mit dem Übergang nach `DISABLED` mit dem Grund `LEFT` beginnt; nach ihrem Ablauf wird der Sollzustand der verwalteten Konten `DELETED`, soweit Gegenstand und Abbildung des Ziels es zulassen (LH-FA-32) |
| <a id="glossar-loeschprotokoll"></a>Löschprotokoll | Vom Framework über einen Port geschriebene, außerhalb der wiederherzustellenden Datenhaltung liegende Aufzeichnung der Löschungen personenbezogener Daten und von Mandanten (Mandantenkennung, Kennung des Objekts bzw. des Mandanten und Zeitpunkt, keine Personendaten), die nach einem Restore die erneute Anwendung der Löschungen ermöglicht (LH-RB-12, LH-FA-37) |
| <a id="glossar-mandant-tenant"></a>Mandant (Tenant) | Abgegrenzter Datenraum einer Installation, bezeichnet durch die Mandantenkennung; er hat eigene Objekte, Relationen, Ereignisse, Aufträge, Organisationseinheiten, führende Quellen, Bestandsaufnahmen, Zuordnungen von Principals, Zugriffsanfragen, Rezertifizierungskampagnen, Audit-Ereignisse, Regelpakete, Policies, Provisionierungsziele sowie Schlüsselsatz und Ablage der Pseudonymisierung und den Schlüssel der Absicherung seiner Audit-Ereignisse. Mandanten teilen die Typen und die Datenhaltung, nicht ihre Daten; ein Mandant ist kein externer Identitätsbereich (LH-FA-36, LH-FA-37) |
| <a id="glossar-mandantenkontext"></a>Mandantenkontext | Angabe des Mandanten, in dem ein Aufruf wirkt; jeder Aufruf eines Ports trägt sie, mit den Ausnahmen nach LH-FA-36 a), die Driven Ports erhalten sie mit; woher ein Driving Adapter sie nimmt, bestimmt der Adapter, ohne verifizierten Claim gilt sie aber allein für einen dafür ausgewiesenen Principal (LH-FA-36) |
| <a id="glossar-mandantenverwaltung"></a>Mandantenverwaltung | Berechtigter, auditierter Anwendungsfall der IAM-Module auf der Ebene der Installation: einen Mandanten anlegen, sperren, die Sperre aufheben und mit Frist löschen; bei der ausgelieferten Policy entscheidet über sie das Berechtigungsmodell der Installation (LH-FA-50 j)); sie gibt keinen Zugriff auf Daten eines Mandanten; den eigenen Mandanten sperren kann zusätzlich ein Principal mit der Berechtigung dazu im Mandanten (LH-FA-37) |
| <a id="glossar-mehrnutzerklasse"></a>Mehrnutzerklasse | Objektklasse eines Provisionierungsziels, deren Rechte mehrere nutzen können (etwa Gruppe, annehmbare Rolle, Dienstkonto); gewöhnliche Benutzerkonten (eine Person, ein Konto) gehören nicht dazu; für Benutzer bei Kubernetes und Entities bei Vault kann der Betreiber je Ziel erklären, dass jeder genau einer Person oder einem Programm gehört, und die Klasse zählt dort dann nicht (LH-FA-05, LH-FA-39) |
| <a id="glossar-metadaten-api"></a>Metadaten-API | Schnittstelle der Library (typisierte In-Process-API, in einer weiteren Komposition zusätzlich deren Schnittstelle), über die Regelpakete und Prozessdefinitionen gepflegt und veröffentlicht werden und die die registrierten Objekttypen lesend bereitstellt (Introspection) |
| <a id="glossar-mutation"></a>Mutation | Schreibender Aufruf, der persistierten Zustand ändert (Anlegen, Ändern oder Löschen etwa von Objekten, Relationen oder Zuweisungen); ein lesender Aufruf ist keine. Eine partielle (Teil-)Mutation ist eine Änderung, von der nur ein Teil ihrer Wirkung bestehen bleibt; das Lastenheft schließt sie aus, wo es „keine Mutation“ oder „ohne partielle Mutation“ fordert |
| <a id="glossar-natives-image"></a>Natives Image | Ausführbares Programm, in das eine Anwendung samt Framework beim Bau vorab übersetzt ist (GraalVM Native Image); es läuft ohne JVM. Reflection, dynamische Proxies, Ressourcen und Dienste stehen darin, soweit der Bau sie erkennt oder Metadaten sie nennen (LH-QA-44) |
| <a id="glossar-objektinstanz-object-instance"></a>Objektinstanz (Object Instance) | Persistierte Instanz eines registrierten Objekttyps; in den Kriterien kurz „Instanz“ |
| <a id="glossar-objekttyp-object-type"></a>Objekttyp (Object Type) | Im Code typisiert deklarierter Typ mit Feldern, Referenzen und optionalen Ergänzungen (Wertebereich, Eindeutigkeit, Pseudonymisierung); sein Stand ist im Snapshot versioniert (LH-FA-01) |
| <a id="glossar-optionaler-baustein"></a>Optionaler Baustein | Adapter, Connector, Umsetzung der Policy oder Testkit, den ein Anwender nicht einbinden muss (keine Pflichtabhängigkeit seiner Anwendung); „optional“ betrifft allein diese Nutzung, jedes Release liefert den Baustein (LH-FA-16) |
| <a id="glossar-organisationseinheit"></a>Organisationseinheit | Knoten eines Organisationsbaums eines Mandanten mit Name und optional übergeordneter Einheit; eine Identität gehört höchstens einer an (LH-FA-47) |
| <a id="glossar-outbox"></a>Outbox | In derselben Transaktion wie die Mutation gespeicherte Ereignisnachricht; benennt die Zusage, nicht das Umsetzungsmuster |
| <a id="glossar-plattformbetreiber-betreiber"></a>Plattformbetreiber, Betreiber | Stakeholder (§2), der eine Installation betreibt; das Lastenheft nennt ihn kurz „Betreiber“ |
| <a id="glossar-policy"></a>Policy | Entscheidung, ob ein Zugriff erlaubt ist, standardmäßig verweigernd; ein Port, den das Framework selbst umsetzt und für den eigene Umsetzungen möglich sind (LH-FA-06, LH-FA-50). Verschieden davon sind Retry- und Drift-Policy und die Policies eines Zielsystems |
| <a id="glossar-port"></a>Port | Schnittstelle, die das Hexagon nach außen hin begrenzt: Driving Port (Inbound, löst einen Use Case aus) oder Driven Port (Outbound, verlangt Technik oder ein Zielsystem); öffentlich, versioniert, mit Vertragsprüfung (LH-FA-21) |
| <a id="glossar-positivliste"></a>Positivliste | Teil der Abbildung: die ausdrücklich benannten Zielobjekte (Rollen, Gruppen, Policies, Privilegien), die ein Auftrag zuordnen darf; alles andere darf er nicht zuordnen |
| <a id="glossar-principal"></a>Principal | Authentisierter Aufrufer (Person oder Dienst), dem Berechtigungen zugeordnet sind; Berechtigungen gelten je Mandant (LH-FA-36); er ist durch Aussteller und Kennung bestimmt; welche Identität eines Mandanten er ist, führt das Framework selbst, und sie gehört zum Sicherheitskontext (LH-FA-24) |
| <a id="glossar-provisionierungsauftrag"></a>Provisionierungsauftrag | Dauerhaft geführter Auftrag, einen Sollzustand in einem Zielsystem herzustellen; er trägt einen nachvollziehbaren Status (etwa erfolgreich, dauerhafter Fehlerstatus, Quarantäne) und bis zum Löschen des Objekts, zu dem er gehört (LH-FA-02), die externe Korrelation zum Zielobjekt |
| <a id="glossar-provisionierungsziel"></a>Provisionierungsziel | Zielsystem, an das ein Connector Änderungen weitergibt; die Ziele nennt LH-FA-05 f), jedes Release liefert den Connector jedes Ziels. Kein Ziel ist Voraussetzung für die Nutzung des Frameworks; ein Anwender muss seinen Connector nicht einbinden |
| <a id="glossar-pruefung-audit"></a>Prüfung (Audit) | Lauf, der die Audit-Ereignisse eines Mandanten in Online-Speicher und Archiv mit dessen Verifikationsschlüssel gegen die Absicherungen prüft und Abweichungen als Befund mit Nennung des Mandanten meldet; sie läuft auf Anforderung des Betreibers, nach jedem Lauf des Aufbewahrungsverfahrens und nach jedem Restore (LH-QA-13) |
| <a id="glossar-pseudonym"></a>Pseudonym | Wert, der anstelle des Klartexts eines pseudonymisierten Attributs gespeichert und weitergegeben wird; stabil (derselbe Klartext ergibt dasselbe Pseudonym, nicht rückführbar) oder rückführbar (LH-FA-33) |
| <a id="glossar-pseudonymisiertes-attribut"></a>Pseudonymisiertes Attribut | Textfeld, dessen Deklaration am Typ eine stabile oder rückführbare Pseudonymisierung vorsieht (LH-FA-33) |
| <a id="glossar-pseudonymisierung"></a>Pseudonymisierung | Verarbeitung eines Attributwerts so, dass er ohne Zusatzwissen nicht mehr dem Klartext (und damit der Person) zugeordnet werden kann, sofern das Zusatzwissen gesondert gehalten wird und technischen und organisatorischen Maßnahmen unterliegt (LH-FA-33; Begriff nach Art. 4 Nr. 5 der Datenschutz-Grundverordnung, LH-RB-14); sie ist weder Verschlüsselung der Datenhaltung noch Löschung |
| <a id="glossar-quarantaene"></a>Quarantäne | Zustand eines Provisionierungs- oder Migrationsauftrags, der nicht automatisch weiterverarbeitet wird, bis eine autorisierte, auditierte manuelle Entscheidung (Wiederaufnahme oder Verwerfen) vorliegt |
| <a id="glossar-realm"></a>Realm | Isolierter Identitätsbereich eines Keycloak-Servers; verwendet in LH-FA-24 und LH-FA-25 |
| <a id="glossar-rechtegrenze"></a>Rechtegrenze | Grenze dessen, was ein Auftrag im Zielsystem tun darf: Er darf keine Rechte erweitern (etwa Zuordnung außerhalb der Positivliste oder an die technische Identität des Connectors), den Geltungsbereich nicht verlassen und kein nicht verwaltetes Zielobjekt ändern, deaktivieren oder löschen (LH-FA-05) |
| <a id="glossar-referenzanwendung"></a>Referenzanwendung | Vom Projekt bereitgestellte, lauffähige Anwendung, die die Library in der Basiskomposition mit einer relationalen Datenhaltung und in der weiteren Komposition einbindet und die Abnahmetests und Messungen trägt (LH-FA-10, LH-QA-05, LH-QA-06, LH-QA-08); sie belegt die geforderten Funktionen des Frameworks im E2E (LH-QA-21) und ist Teil des Release-Nachweises; sie ist nicht Teil des Frameworks und trägt keine eigene Zusage, und das Lastenheft legt die Werkzeuge und Produkte ihrer Bestückung nicht fest |
| <a id="glossar-regelkatalog-business-logic-catalog"></a>Regelkatalog (Business Logic Catalog) | Zentrale, versionierte Quelle für deklarative fachliche Entscheidungen, je Mandant geführt (LH-FA-36); dazu gehört das [Berechtigungsmodell](#glossar-berechtigungsmodell) |
| <a id="glossar-regelpaket"></a>Regelpaket | Gemeinsam versioniertes, geprüftes und freigegebenes Bündel deklarativer Regeln; es gehört genau einem Mandanten (LH-FA-36) oder, mit dem Berechtigungsmodell der Installation, der Installation (LH-FA-50 j)) |
| <a id="glossar-registrierung"></a>Registrierung | Bei der Initialisierung des Frameworks (LH-FA-09): Ableitung des Snapshots aus den Typmodulen und Prüfung der Typdeklarationen; eine ungültige Deklaration lässt die Initialisierung scheitern (LH-FA-01) |
| <a id="glossar-release-gate"></a>Release-Gate | Gesamtheit der Prüfungen, die vor einer Veröffentlichung bestanden sein müssen; bei einem Fehler wird nichts publiziert (LH-FA-19) |
| <a id="glossar-release-manager"></a>Release-Manager | Rolle, die einen Release verantwortet; gibt einen inkompatiblen Release gemeinsam mit dem Security Owner frei; im Ein-Personen-Betrieb darf dieselbe Person beide Rollen tragen (LH-QA-18 f)) |
| <a id="glossar-release-nachweis"></a>Release-Nachweis | Archivierter Nachweis der Release-Prüfungen (Gates, Berichte und Laufnachweise) zu genau einem Release (LH-QA-26) |
| <a id="glossar-restore"></a>Restore | Wiederherstellung der Datenhaltung aus einer Sicherung nach einem Totalausfall (LH-QA-08) |
| <a id="glossar-restrict-semantik"></a>Restrict-Semantik | Ein Objekt wird nur gelöscht, wenn keine eingehende Referenz mehr auf es besteht; kaskadierendes Löschen gibt es nicht; die Verweise auf Vorgesetzte und verantwortliche Identität und die über Anfragen entstandenen Zugriffe einer gelöschten Identität hindern das Löschen nicht, unter den Bedingungen dort auch nicht die Beziehungen zu ihren verwalteten Konten (LH-FA-02) |
| <a id="glossar-rezertifizierung"></a>Rezertifizierung | Kampagne je Mandant, in der benannte Prüfende, denen die Policy das Entscheiden ausdrücklich erlaubt, bestehende Zuweisungen und Zugriffe aus Zugriffsangeboten bis zu einer Frist bestätigen oder entziehen; mit automatischem Entzug startet sie erst nach Zustimmung einer zweiten Person zum vorher gezeigten Umfang, über dessen jede Position ein Prüfender entscheiden darf, und entzieht nicht automatisch, wenn ihre Frist in einer Mandantensperre ablief oder sie im Stand eines angegebenen Restores bestand; niemand bewertet die eigene Zuweisung oder die einer Dienstidentität, für die er verantwortlich ist (LH-FA-42) |
| <a id="glossar-rolle-berechtigung"></a>Rolle (Berechtigung) | Rolle: Objekt des Framework-Typs Rolle in einem Mandanten, das Berechtigungen bündelt und Identitäten zugewiesen wird. Berechtigung: ein benanntes Recht, das eine Rolle trägt und dessen Wirkung Policy bzw. Berechtigungsmodell, Regelkatalog und Abbildung festlegen (LH-FA-38, LH-FA-50). Berechtigungen des Sicherheitskontexts sind Angaben des Aufrufs, die allein nichts erlauben. Die Rolle bestimmt auch die Genehmigungsstufen und die zulässigen Identitätsarten. Rollenänderung: Anlegen, Ändern oder Löschen einer Rolle, wirksam erst mit der Freigabe durch eine zweite Person. Rollen eines Zielsystems (etwa Realm- oder Datenbankrollen), die Systemrolle `security-officer` und die Projektrollen Security Owner und Release-Manager sind davon zu unterscheiden |
| <a id="glossar-rueckfuehrung"></a>Rückführung | Ermittlung des Klartexts eines rückführbar pseudonymisierten Attributs; nur berechtigt und immer auditiert (im Migrationsauftrag je Lauf mit Anzahl): auf Anforderung eines Principals mit Freigabe durch einen anderen Principal, für den Auftrag eines Provisionierungsziels, dessen Abbildung das Attribut nennt, oder im Migrationsauftrag eines Wechsels des Schlüssels, den der über den Port gemeldete Wechsel trägt (LH-FA-33) |
| <a id="glossar-rueckkehrdatum"></a>Rückkehrdatum | Optionale Angabe der Deaktivierung mit dem Grund `TEMPORARY_ABSENCE`: Kalendertag, zu dessen Beginn die Identität automatisch reaktiviert wird (LH-FA-32) |
| <a id="glossar-ruhende-beziehung"></a>Ruhende Beziehung | Beziehung oder Stellung einer ausgetretenen oder gelöschten Identität (`LEFT` oder `DELETED`), aus der keine Erlaubnis folgt, bis ein berechtigter, an ihr nicht beteiligter Mensch sie nach der Rückkehr bestätigt; eine entfernte und neu angelegte gleiche ruht ebenfalls (LH-FA-32) |
| <a id="glossar-sammelanfrage"></a>Sammelanfrage | Mehrere gemeinsam eingereichte [Zugriffsanfragen](#glossar-zugriffsanfrage) für eine Identität mit einer Begründung und gemeinsamer Sammelkennung; genehmigt und ausgeführt wird jede für sich (LH-FA-39 n)) |
| <a id="glossar-scim"></a>SCIM | System for Cross-domain Identity Management 2.0 (RFC 7642–7644); Standardprotokoll zur Provisionierung von Benutzern und Gruppen. Das System tritt nur als Client auf (LH-FA-28) |
| <a id="glossar-secret-verwaltung"></a>Secret-Verwaltung | Ablage von Zugangsdaten und Schlüsseln außerhalb des Frameworks, aus der das Framework sie über einen Port bezieht, getrennt von Aufträgen, Abbildung, Audit und Telemetrie; wie sie abgelegt sind, legt das Framework nicht fest |
| <a id="glossar-sap-successfactors"></a>SAP SuccessFactors | Personalsystem von SAP; führende Quelle (LH-FA-53) und Provisionierungsziel (LH-FA-54) über seine OData-Schnittstelle (LH-RB-17) |
| <a id="glossar-security-officer"></a>Security Officer | Rolle `security-officer` im laufenden System: eine feste Systemrolle je Mandant außerhalb des Rollenkatalogs mit benannter Vertretung, deren Zuteilung bei der Anwendung liegt (LH-FA-38 g)); hebt eine Sicherheitssperre einer Identität auf (LH-FA-32), genehmigt Ausnahmen der Funktionstrennung (LH-FA-40), nimmt den fälligen Austritt einer gesperrten Identität vor (LH-FA-48 c)) ändert ein fälliges Austrittsdatum (LH-FA-48 d)), entscheidet eskalierte Rezertifizierungen (LH-FA-42) und gibt nach einem Restore zurückgehaltene Aufträge frei (LH-FA-55 h)), jeweils soweit die Policy es ihm ausdrücklich erlaubt (LH-FA-06 i)); gibt nach einem Restore die Sperre externer Freigaben frei (LH-FA-61 f)), soweit die Policy es ihm ausdrücklich erlaubt; löst ohne Erlaubnis der Policy eine Schutzoperation (LH-FA-61 k)) und einen Notfallentzug (LH-FA-57 h)) aus, beide mit Wirkung allein in seinem Mandanten; verantwortet im Mandanten, wer Regelpakete freigeben darf (LH-FA-14), und die Policy der Keycloak-Anbindung (LH-FA-25 e)), wobei der Weg zum Ändern beider bei der Anwendung liegt. An ihn werden der Wegfall der Verantwortlichen einer Dienstidentität (LH-FA-49 b)) und das Anhalten eines Laufs einer führenden Quelle (LH-FA-45 e)) eskaliert. Nicht der [Security Owner](#glossar-security-owner) des Projekts |
| <a id="glossar-security-owner"></a>Security Owner | Rolle im Projekt (Threat Model, Release, Repository) mit benannter Vertretung, die im Ein-Personen-Betrieb (LH-QA-18 f)) fehlen darf, keine Rolle im laufenden System; verantwortet Threat Model, Risikoakzeptanz, Ausnahmefreigaben und den Abgleich nach LH-RB-14. Sie verleiht keine Berechtigung eines Mandanten; nicht der [Security Officer](#glossar-security-officer) |
| <a id="glossar-service-account"></a>Service-Account | Benutzer, unter dem ein Client eines Keycloak-Realms selbst Tokens erhält; Client und Service-Account legt der Betrieb an. Rechte erhält er über eine [Dienstidentität](#glossar-identitaetsart) und allein aus genehmigten Anfragen (LH-FA-25, LH-FA-39) |
| <a id="glossar-slo"></a>SLO | Verbindlich vereinbartes Service-Level-Ziel; die Zielwerte stehen in LH-QA-05, LH-QA-06 und LH-QA-08 |
| <a id="glossar-snapshot"></a>Snapshot | Unveränderlicher, versionierter Stand der aus den registrierten Typen abgeleiteten Schemametadaten oder eines Regelpakets, auf den sich eine Auswertung festlegt; ein Schema-Snapshot wird beim Start aus den registrierten Typen abgeleitet (LH-FA-01), und seine Versionskennung folgt aus seinem Inhalt (LH-FA-07) |
| <a id="glossar-sollzustand"></a>Sollzustand | Aus dem Regelkatalog, den wirksamen Zuweisungen mit den Berechtigungen ihrer Rollen (LH-FA-38, LH-FA-41) und dem Lebenszyklus der Identität (LH-FA-32) berechneter Zustand, den ein Zielsystem erhalten soll; für eine Identität im Zustand `PLANNED` verlangt er kein Konto |
| <a id="glossar-sperre-externer-freigaben"></a>Sperre externer Freigaben | Sperre je Mandant, die das Framework bei der Initialisierung mit Restore-Angabe setzt: Bis der [Security Officer](#glossar-security-officer) sie im laufenden Betrieb freigibt, stellt es dort keine externe Entscheidung mit Erlaubnis aus; Invalidierungen, Entzüge und Schutzoperationen laufen sofort, und die Authentisierung ist nicht gesperrt (LH-FA-61 f)) |
| <a id="glossar-sperrvermerk"></a>Sperrvermerk | Je Mandant gehaltener Vermerk, der nach dem Löschen einer mit einer führenden Quelle verknüpften Identität verhindert, dass ein Lauf sie neu anlegt oder verknüpft; er enthält das Korrelationsmerkmal weder im Klartext noch rückrechenbar ist aufhebbar und liegt außerhalb der wiederherzustellenden Datenhaltung (LH-FA-45) |
| <a id="glossar-technische-identitaet"></a>Technische Identität | Eigene, dedizierte Identität, mit der sich ein Connector am Zielsystem authentisiert (bei Keycloak ein Service-Account, bei der Datenbank eine technische Datenbankrolle); sie trägt nur die Rechte, die der Gegenstand des Ziels braucht |
| <a id="glossar-testaufbau"></a>Testaufbau | Vom Projekt bereitgestellter Aufbau zur Prüfung einer Anforderung: eine kleine Anwendung oder ein externes Verbraucherprojekt, das das Framework einbindet, damit eine Anforderung geprüft werden kann (LH-FA-09, LH-FA-16), auch die externen Consumer-Anwendungen (LH-FA-26, LH-QA-21, LH-QA-25); er ist keine Referenzanwendung und trägt keine eigene Zusage |
| <a id="glossar-transportabsicherung"></a>Transportabsicherung | Verschlüsselte Verbindung zu einer Gegenstelle des Systems (etwa einem Zielsystem) einschließlich Prüfung des Zertifikats und der Identität der Gegenstelle; bei einer Verbindung zu einem Zielsystem über SSH tritt an die Stelle dieser Prüfung die nach LH-FA-15 e); eine unverschlüsselte oder nicht authentisierte Verbindung ist eine Verbindung ohne Transportabsicherung |
| <a id="glossar-typerweiterung"></a>Typerweiterung | Zusätzliche Felder eines freigegebenen Typs, deklariert im Typmodul der Anwendung oder eines anderen fachlichen Moduls als dessen, das den Typ deklariert; sie werden mit den Feldern des Typs zu einem Typ mit einem Snapshot und einer Tabelle zusammengeführt (LH-FA-01) |
| <a id="glossar-typmodul"></a>Typmodul | Eigene Bibliothek, die ausschließlich Typdeklarationen, ihre Ergänzungen und reine Datenklassen enthält, keine Logik; Typmodule gibt es von der Anwendung und von fachlichen Modulen (LH-FA-01) |
| <a id="glossar-value-template"></a>Value Template | Eingeschränkter, validierter Ausdruck zur Wertberechnung |
| <a id="glossar-vertretung"></a>Vertretung | Befristet festgelegte andere Person, die für eine genehmigende oder prüfende Person Zugriffsanfragen entscheidet und rezertifiziert (LH-FA-39 l)); davon verschieden ist die benannte Vertretung des Security Officers |
| <a id="glossar-verwaistes-konto"></a>Verwaistes Konto | Konto in einem Ziel, das das System nicht verwaltet und dessen Abgleichsmerkmal keine Identität trifft (LH-FA-46) |
| <a id="glossar-verwaltetes-zielobjekt"></a>Verwaltetes Zielobjekt | Objekt oder Zuordnung im Zielsystem, die ein Auftrag des Systems nachweislich angelegt hat (LH-FA-05 k)) oder die das System nach der Erstübernahme (durch einen Auftrag oder auf Anforderung, LH-FA-46) über das Abgleichsmerkmal eindeutig einem Objekt des Systems zugeordnet und bestätigt hat; eine Zuordnung ist verwaltet, wenn ihr Objekt verwaltet ist und das zugeordnete Zielobjekt in der Positivliste steht. Alles andere im Ziel ist nicht verwaltet (Fremdbestand) und bleibt unberührt |
| <a id="glossar-vier-augen-regel"></a>Vier-Augen-Regel | Der Principal, der eine Operation anfordert, startet oder auslöst, gibt sie nicht selbst frei und hebt sie nicht selbst auf, und auch kein anderer Principal [derselben Person](#glossar-dieselbe-person) (LH-FA-06 k)): Die Rückführung auf Anforderung gibt ein anderer Principal als der Anfordernde frei, befristet und genau einmal verwendbar (LH-FA-33); eine Sicherheitssperre hebt nicht der Principal auf, der sie ausgelöst hat (LH-FA-32); ist die Angabe zu ihrem Auslöser nach einem Restore ungültig oder fehlt ihr Schlüssel endgültig, heben zwei Security Officer verschiedener Personen sie gemeinsam auf, und ob einer von ihnen der Auslöser ist, bleibt dann ungeprüft; bei einem nur zeitweise nicht erreichbaren Schlüssel wird das Aufheben bis zu seiner Rückkehr abgewiesen (LH-FA-55 e)). Eine Rollenänderung gibt ein anderer Principal als der Ändernde frei, dessen Identität die Rolle weder trägt noch Begünstigter einer offenen Zugriffsanfrage auf sie ist (LH-FA-38). Eine Änderung der Abbildung und das Einschalten der Erstübernahme eines Ziels gibt ein anderer Principal als der Vorlegende frei (LH-FA-05 l)), die Bestätigung von Angaben mit nicht feststellbarem Auslöser ein Security Officer einer anderen Person als der vorlegenden, und keine der beiden ist die Person einer Identität an diesen Angaben (LH-FA-50 m)), und über einen Provisionierungsauftrag zu einer Identität der eigenen Person entscheidet niemand selbst (LH-FA-05 d)). Bei Zugriffsanfragen, Ausnahmen und Rezertifizierung ist zusätzlich der Begünstigte ausgeschlossen: Eine Zugriffsanfrage genehmigt weder Antragsteller noch Begünstigter (LH-FA-39), eine Ausnahme der Funktionstrennung nicht der Begünstigte, und wer sie genehmigt, genehmigt nicht die zugehörige Anfrage und weist die nur durch sie zulässige Rolle nicht zu (LH-FA-40), und niemand rezertifiziert die eigene Zuweisung (LH-FA-42). Dem Start einer Rezertifizierungskampagne mit automatischem Entzug stimmt eine andere Person als die anlegende und die vorlegende zu (LH-FA-42 h)). Einen angehaltenen Lauf einer führenden Quelle gibt nicht der Anfordernde frei (LH-FA-45), niemand ordnet der eigenen Identität ein Konto zu (LH-FA-46) oder legt die eigene Vorgesetzte fest (LH-FA-47), und die Verantwortliche einer Dienstidentität entscheidet nicht über deren Antrag und rezertifiziert deren Zuweisungen nicht (LH-FA-49). Wer die Vorgesetzte einer Identität zuletzt gesetzt hat, entscheidet nicht über Anfragen zu ihr als Begünstigter (LH-FA-47). Eine Änderung der Konfiguration einer führenden Quelle (LH-FA-45) und eine privilegierte Regeländerung, darunter jeden Stand eines Berechtigungsmodells (LH-FA-14, LH-FA-50), gibt nicht frei, wer sie erstellt hat, und niemand weist der eigenen Identität direkt eine Rolle zu (LH-FA-39 g)), niemand ändert eine Beziehung oder ein Attribut, aus denen Rechte, Konten oder Zuordnungen in Zielen folgen, zu eigenen Gunsten, auch nicht durch Anlegen, außer für Rechte am neu angelegten Objekt selbst (LH-FA-50 h)). Einer zustimmungspflichtigen Zuordnung eines Principals stimmt eine andere Person als die anfordernde zu, und keine von beiden ist betroffen (LH-FA-24 f)) |
| <a id="glossar-vorgesetzte"></a>Vorgesetzte | Höchstens eine Identität der Art `PERSON` desselben Mandanten, die einer Identität zugeordnet ist und für eine Rolle genehmigen kann; ausgetreten, `DELETED` oder gelöscht ist sie nicht wirksam, nach einer Rückkehr erst wieder mit Bestätigung; bei einer Dienstidentität tritt an ihre Stelle die Vorgesetzte der verantwortlichen Identität (LH-FA-47, LH-FA-49) |
| <a id="glossar-weitere-komposition"></a>Weitere Komposition | Komposition der Referenzanwendung neben der Basiskomposition; die Referenzanwendung bildet in jedem Release eine mit Broker, Workflow-Engine und mehreren Services. Parität (LH-FA-11), kompositionsübergreifende E2E (LH-FA-22) und jeder Test- und Messlauf gegen sie sind für jede weitere Komposition Release-Gate |
| <a id="glossar-werkzeug"></a>Werkzeug | Bestandteil des Frameworks außerhalb des Hexagons, der kein Adapter ist: das Testkit |
| <a id="glossar-wiederanlaufsperre"></a>Wiederanlaufsperre | Nach einem Restore, den der Betreiber bei der Initialisierung angibt, je Mandant geltendes Zurückhalten jedes erlaubenden Provisionierungsauftrags bis zur auditierten Freigabe durch den [Security Officer](#glossar-security-officer) im laufenden Betrieb; Entziehen, Deaktivieren, Löschen und Austritte laufen sofort (LH-FA-55 g), h)) |
| <a id="glossar-wiedereintrittsdatum"></a>Wiedereintrittsdatum | Künftiger Kalendertag einer ausgetretenen oder gelöschten Identität (`LEFT` oder `DELETED`), zu dessen Beginn sie reaktiviert wird; eine führende Quelle setzt ihn nicht (LH-FA-48) |
| <a id="glossar-zielzustand"></a>Zielzustand | Tatsächlicher, durch Lesen ermittelter Zustand im Zielsystem |
| <a id="glossar-zugriffsanfrage"></a>Zugriffsanfrage | Antrag eines Principals auf Zuweisung oder Entzug einer Rolle, oder auf Anlegen bzw. Entfernen eines Zugriffs aus einem Zugriffsangebot, für eine Identität mit Begründung und optionaler Gültigkeit; Zustände beantragt, genehmigt, abgelehnt, zurückgezogen, verfallen, ausgeführt, gescheitert (mit codiertem Grund) (LH-FA-39) |
| <a id="glossar-zugriffsangebot"></a>Zugriffsangebot | Je Mandant freigegebene Festlegung, welche Beziehungsart zwischen Identitäten und Objekten eines Typs beantragt werden kann und wer genehmigt (LH-FA-52) |
| <a id="glossar-zuordnung-principal"></a>Zuordnung eines Principals | Vom Framework je Mandant geführte Angabe, welcher Principal (Aussteller und Kennung) welche Identität ist; je Principal höchstens eine; außerhalb des Startzustands nur mit Zustimmung einer zweiten Person; den Startzustand kann allein der Betreiber befristet wieder öffnen (LH-FA-24) |
| <a id="glossar-zusatzwissen-pseudonymisierung"></a>Zusatzwissen (Pseudonymisierung) | Informationen, mit denen ein Pseudonym dem Klartext zugeordnet oder bestätigt werden kann, insbesondere die Schlüssel und bei rückführbaren Pseudonymen die zugehörige Ablage; das Framework hält die Ablage getrennt vom Objektzustand und je Mandant und bezieht die Schlüssel über einen Port (LH-FA-33) |

## 7. Historie

Da der Dokumentstatus **Draft** ist, handelt es sich um eine überarbeitete Entwurfsfassung, nicht um eine akzeptierte
Vertragsänderung. Die Historie dokumentiert Entwurfsänderungen; sie stellt keine fachliche Freigabe dar. Die Spalte
„Verweis“ nennt den angenommenen Change Request mit seinem Titel; eine Zeile ohne Change Request trägt „—“.

| Version | Datum | Änderung | Verweis |
|---|---|---|---|
| 0.2.0 | 2026-10-23 | Initiale vollständige Entwurfsfassung mit funktionalen Abnahmeszenarien und messbaren QA-Nachweisen | — |
| 0.3.0 | 2026-11-20 | Deploymentunabhängiges Business Logic Framework, produktiver modularer Monolith, Parität der Betriebsmodelle und zentraler Regelkatalog mit Abnahmekriterien ergänzt (LH-FA-09 bis 12, LH-QA-09 bis 11, LH-RB-01/04) | — |
| 0.3.1 | 2026-11-20 | Reviewkorrekturen: Formatierung, Kennungen, präzisierte Betriebs- und Abnahmesemantik | — |
| 0.4.0 | 2026-11-20 | Threat Modeling, Integrität von Regelpaketen, Trust Boundaries und Security-Gates ergänzt (LH-FA-13 bis 15, LH-QA-12 bis 14) | — |
| 0.5.0 | 2026-11-20 | Maven-Artefakte, BOM, Kompatibilitäts- und Release-Gates (LH-FA-16–17, LH-QA-15–16) | — |
| 0.6.0 | 2026-11-20 | SBOM und Software-Supply-Chain-Release-Nachweise (LH-FA-18–19, LH-QA-17–18) | — |
| 0.7.0 | 2026-11-20 | SOLID, Architecture Fitness Functions, Port-Contracts und ABI-Gates (LH-FA-20–21, LH-QA-19–20) | — |
| 0.8.0 | 2026-11-20 | E2E-Strategie, Runtime-Parität und Release-Gates (LH-FA-22–23, LH-QA-21–22) | — |
| 0.9.0 | 2026-11-20 | OIDC-Sicherheitskontext und Keycloak-Provisionierungsintegration (LH-FA-24–25, LH-QA-23–24) | — |
| 0.10.0 | 2026-11-20 | Open IAM Library-First als primäres Produkt und optionale Serveradapter (LH-FA-26–27, LH-QA-25–26) | — |
| 0.10.1 | 2026-11-21 | Entwurfsüberarbeitung: Versionszeile am Entwurfsstatus ausgerichtet (die Zeile 0.10.0 trug zuvor die Nummer 1.0.0); Anforderungen vor die Historie geordnet; technische Festlegungen verhaltensbeschreibend gefasst; LH-FA-20 bis 27 und LH-QA-23 bis 26 in Ziel-Form; offene Entscheidungen und „Schwellwert offen“ ausgewiesen; LH-RB-06 und LH-RB-07 ergänzt, LH-RB-05 zurückgezogen (Inhalt in den offenen Entscheidungen); Draft-Änderung ohne Change Request: LH-FA-02 um das Kriterium „autoritativer Writer“ und LH-FA-23 um die Release-Sperre bei offenem Mandantenmodell ergänzt | — |
| 0.10.2 | 2026-11-21 | LH-RB-07: Nachweis auf die Integrations-E2E begrenzt (Keycloak-Version als Berichtsinhalt entfällt) | — |
| 0.11.0 | 2026-11-21 | Entwurfsüberarbeitung nach Review: Embedded Runtime als Pflichtlieferung, Distributed Runtime optional mit Gate-Regel (LH-FA-11, LH-FA-16, LH-FA-22, LH-QA-10, LH-QA-21); Deny-by-default für alle Zugriffe (LH-FA-06, LH-QA-07); Audit append-only (LH-FA-06, LH-QA-13); Kriterien für Wertebereiche und Löschen (LH-FA-01, LH-FA-02); Speicherlimit als Rechenaufwand und Datenvolumen (LH-FA-15); Boundary-Pfade LH-FA-14, LH-FA-17, LH-FA-21 geschärft; Out-of-Scope sachlich statt zeitlich formuliert (§5, LH-FA-05, LH-FA-16); Metadaten-API und Glossar ergänzt; LH-FA-03 technikneutral benannt; Randbedingungen mit aussagekräftigen Titeln; offene Entscheidungen zu Audit-Aufbewahrung, Datenschutz, Freigaberolle und Versionierung ergänzt | — |
| 0.12.0 | 2026-11-21 | SCIM 2.0 als optionales Provisionierungsziel (LH-FA-28, LH-QA-27, LH-RB-08); offene Entscheidung zum SCIM-Umfang ergänzt | — |
| 0.13.0 | 2026-11-21 | LDAP als optionales Provisionierungsziel (LH-FA-29, LH-QA-28, LH-RB-09); offene Entscheidung zum LDAP-Umfang ergänzt | — |
| 0.14.0 | 2026-11-21 | Cloud- und Infrastruktur-Ziele (AWS IAM / IAM Identity Center, Google Workspace / Cloud Identity, Azure RBAC, Kubernetes RBAC, HashiCorp Vault) als optionale Provisionierungsziele (LH-FA-30, LH-QA-29, LH-RB-10); offene Entscheidung zum Umfang ergänzt | — |
| 0.15.0 | 2026-11-21 | JDBC-/Datenbank-Connector als optionales Provisionierungsziel (LH-FA-31, LH-QA-30, LH-RB-11); offene Entscheidung zum Datenbank-Umfang ergänzt | — |
| 0.15.1 | 2026-11-21 | Offene Entscheidungen um Keycloak-Anbindung, Drift-Policy, Betriebsparameter der Provisionierung, Maven-Koordinaten, Freigabetechnik für Regelpakete, Nightly-Policy und Schlüsselabruf der Tokenprüfung ergänzt | — |
| 0.16.0 | 2026-11-21 | Entwurfsüberarbeitung nach Review: Betriebsadapter als Begriff, Parität und Runtime-übergreifende E2E durchgängig je ausgeliefertem Betriebsadapter-Artefakt (LH-FA-11, LH-FA-16, LH-FA-20, LH-FA-22, LH-FA-23, LH-FA-27, LH-QA-10, LH-QA-15, LH-QA-20, LH-QA-21, LH-RB-01); „optional“ bei Provisionierungszielen definiert, Kriterien je ausgeliefertem Connector (LH-FA-25, LH-FA-28 bis LH-FA-31, LH-QA-24, LH-RB-07, LH-RB-10); Audit-Aufbewahrung (LH-FA-06, LH-QA-13); Quarantäne, manuelle Entscheidung, Ergebnis-Audit und Transportabsicherung (LH-FA-05); LH-FA-30 und LH-FA-31 präzisiert; Passwörter der Zielbenutzer ausgeschlossen; Stakeholder und Usability-Ausschluss sachlich gefasst; Offene Entscheidungen auf Auftraggeber-Themen begrenzt; Glossar ergänzt | — |
| 0.16.1 | 2026-11-22 | Offene Entscheidung zur Keycloak-Version und zum Image-Digest der Testinstanz entfernt (kein Bestandssystem des Auftraggebers; technische Festlegung des Projekts); LH-RB-07 entsprechend | — |
| 0.17.0 | 2026-11-22 | Offene Entscheidungen auf Themen des Auftraggebers begrenzt: Web-Framework, Persistenz- und Messagingprodukt, Workflow-Engine, Uhrzeittoleranz, Grenzwerte der Regel-Engine, Komplexitätsschwellwert, Deadline-Budget, Drift-Policy, Positivlisten, Transportabsicherung je Ziel sowie Vertrauensanker und Freigabetechnik für Regelpakete sind technische Festlegungen des Projekts und stehen nicht mehr in der Tabelle; LH-FA-11, LH-FA-15, LH-FA-20, LH-FA-22, LH-FA-24 und LH-QA-14 verlangen dokumentierte, versionierte Grenzwerte statt eines offenen Werts | — |
| 0.18.0 | 2026-11-22 | Offene Entscheidungen des Auftraggebers entschieden und in die Anforderungen übernommen: Single-Tenant-Installation als Grundmodell und regulärer Fall zur Mandantentrennung (LH-FA-23, LH-QA-07, §5); Zielwerte für Performance, Skalierung, Verfügbarkeit, RPO und RTO (LH-QA-05, LH-QA-06, LH-QA-08); Audit-Aufbewahrung und Manipulationserkennung (LH-FA-06, LH-QA-13); Standardverhalten bei geschütztem Attribut (LH-FA-06); Security Owner, Release-Manager und befristete Ausnahmen (LH-FA-13, LH-FA-17, LH-FA-21, LH-QA-12, LH-QA-18, Glossar); Versionierung, JDK- und Kotlin-Unterstützung (LH-FA-17, LH-RB-01); Veröffentlichung über Maven Central mit Group-ID `io.github.pt9912.openiam` (LH-RB-13); Datenschutz (LH-RB-12); Usability (LH-QA-31); Regel zum Connector-Umfang (LH-FA-05); Anbindung von Keycloak, LDAP, Cloud- und Infrastruktur-Zielen und JDBC (LH-FA-25, LH-FA-29, LH-FA-30, LH-FA-31, LH-QA-29, LH-RB-10, LH-RB-11); Schwellenwerte der Supply-Chain-Gates (LH-QA-18) | — |
| 0.18.1 | 2026-11-22 | Cloud- und Infrastruktur-Ziele: AWS IAM und AWS IAM Identity Center als zwei getrennte Ziele geführt (LH-FA-30, LH-QA-29, LH-RB-10) | — |
| 0.18.2 | 2026-11-22 | Keycloak-Integrations-E2E: Messmethode um die Rechtegrenze des Service-Accounts ergänzt (LH-QA-24) | — |
| 0.18.3 | 2026-11-22 | Titel von LH-FA-11, LH-FA-22, LH-FA-23, LH-QA-13, LH-QA-23 und LH-QA-24 am Inhalt ausgerichtet; Ausnahmefristen (LH-QA-18), Löschumfang (LH-RB-12) und Nachweis der Workload-Identität (LH-RB-10) präzisiert; Kriterium zum Löschen von Relationen (LH-FA-02); Lieferregel je Ziel mit Lieferumfang-Erklärung und Abnahmekriterium (LH-FA-05, LH-FA-25, LH-FA-28 bis LH-FA-31, §1, Glossar); Endstatus je Fehlerursache, Rechtegrenze, Drift, Fremdbestand und Entzug (LH-FA-05, LH-FA-25, LH-FA-28 bis LH-FA-31); Gegenstand und Geltungsbereich je Ziel (LH-FA-25, LH-FA-30); Audit-Aufbewahrung und Manipulationserkennung als Schutzziel (LH-FA-06, LH-QA-13); Grenzen der Regel-Engine (LH-FA-11, LH-FA-15, LH-QA-14); Zielwerte und Messmethoden (LH-QA-05, LH-QA-06, LH-QA-08); Zustellzusage der Outbox (LH-QA-02); Messung von Einstieg und Fehlercodes (LH-QA-31); Referenzverzeichnis als Randbedingung (LH-RB-09); IAM-Anwendungsfälle, Datenschutzbeauftragter und weitere Begriffe im Glossar und in §2, Abnahmegegenstand der IAM-Funktionen (§1, §5, LH-FA-26) | — |
| 0.18.4 | 2026-11-22 | Keycloak-Connector an die übrigen Ziele angeglichen: Konten-Lebenszyklus verwalteter Benutzer (Anlegen, Ändern, Deaktivieren, ausdrückliches Löschen) und Zuordnung vorhandener Rollen und Gruppen, nicht verwaltete Benutzer bleiben unberührt (LH-FA-25); Zuordnung eines mehrdeutigen Abgleichsmerkmals zur Quarantäne (LH-FA-05); Messmethode der Keycloak-Integrations-E2E (LH-QA-24); Begriff „Verwaltetes Zielobjekt“ im Glossar | — |
| 0.18.5 | 2026-11-22 | Korrekturrunde: Lieferregel präzisiert (Lieferumfang-Erklärung als Eingabe des Release-Nachweises, Voraussetzung ist eine reproduzierbare Testumgebung, Release-Gate und Release-Nachweis im Glossar), Gegenstand je Ziel mit Anlegen, Ändern, Aktivieren und Deaktivieren, Löschen, Zuordnen und Entziehen festgelegt, Rechtegrenze, Abbildung, Positivliste, Geltungsbereich, Erstübernahme und technische Identität bestimmt, Endstatus und Auslöser der Quarantäne vereinheitlicht (LH-FA-05, LH-FA-25, LH-FA-28 bis LH-FA-31, LH-QA-24, LH-QA-27 bis LH-QA-30); Keycloak-Wiedereintritt, Leaver-Zugriffsaussage und Rechte der technischen Identität prüfbar gefasst (LH-FA-25); Audit: Absicherung, Prüfung und Restore bestimmt, Fristen mit Kriterien, Restore als dokumentiertes Ereignis mit ausgewiesener Lücke (LH-FA-06, LH-QA-08, LH-QA-13); Löschumfang und Löschen nach Restore (LH-FA-02, LH-RB-12); Grenzen der Regel-Engine einheitlich formuliert (LH-FA-11, LH-FA-15, LH-QA-14); Messmethoden von LH-QA-05, LH-QA-06, LH-QA-08, LH-QA-12, LH-QA-18, LH-QA-26 und LH-QA-29 geschärft, Positivlauf der Workload-Identität (LH-RB-10), Nachweis je ausgeliefertem Verzeichnis (LH-RB-09); Verweise in LH-FA-16 und LH-FA-18 korrigiert, Abnahmegegenstand in §1 eingegrenzt; nachgetragen zu 0.18.3: Verweise und Schärfungen in LH-FA-16 bis LH-FA-20, Versionsspanne in LH-QA-26, Achsen in LH-RB-01 und Out-of-Scope in LH-FA-11 | — |
| 0.19.0 | 2026-11-22 | Lebenszyklus der Identität mit Zuständen, codierten Gründen der Deaktivierung (Austritt, Beurlaubung, Sicherheitssperre), Wirkung je Grund auf die Konten der ausgelieferten Ziele, Löschfrist, zeitgesteuerten Übergängen, Vier-Augen-Regel beim Aufheben der Sicherheitssperre und Datenschutz des Grundes (LH-FA-32, LH-QA-32, LH-RB-12); Abnahmegegenstand (§1, §5), Glossar, LH-FA-05, LH-FA-25, LH-FA-28 bis LH-FA-31 und Messmethoden von LH-QA-24 und LH-QA-27 bis LH-QA-30 angeglichen | — |
| 0.20.0 | 2026-11-22 | Pseudonymisierung konfigurierbarer Attribute: Art (stabil oder rückführbar) und Wirkungsbereich in der Metadatendefinition, Reihenfolge von Validierung und Pseudonymisierung, Grenzen für Regeln und Abfragen, Rückführung nur berechtigt und auditiert mit Vier-Augen-Regel, Zusatzwissen beim Host, Löschen und Vernichten, Änderung der Definition und Wechsel des Schlüssels (LH-FA-33, LH-QA-33); Orientierung an DSGVO, BSI-Bausteinen und BSI TR-02102-1 als Randbedingung (LH-RB-14); LH-FA-02, LH-FA-05, LH-FA-06, LH-RB-12, Stakeholder, §1 und Glossar angeglichen | — |
| 0.21.0 | 2026-11-22 | Code-first-Objektmodell: Der Host deklariert Objekttypen und Felder typisiert im Code, das Framework leitet Validierung, Persistenz und Schema-Snapshot ab; Pflichtfeld aus Nicht-Nullbarkeit, Wertebereich, Eindeutigkeit und Pseudonymisierung als optionale Ergänzungen; die Definition von Typen und Feldern durch Administratoren zur Laufzeit entfällt, die Metadaten-API liest Typen nur (LH-FA-01, §1, §2, §5, Glossar); Kompatibilitätsprüfung und Migrationsstrategie beim Start (LH-FA-07); Parität des Snapshots (LH-FA-11); Pseudonymisierung als Deklaration am Typ (LH-FA-33, LH-FA-02); Persistenzschema aus den Typen mit versioniertem Migrationsverfahren (LH-FA-34, LH-QA-34) | — |
| 0.22.0 | 2026-11-22 | Orientierung an BSI-Vorgaben: BSI TR-02102-2 für TLS neben BSI TR-02102-1; Basis-Anforderungen der Bausteine als Gegenstand der Abnahme, Standard- und erhöhte Anforderungen als zweite Stufe, Abgleich je Anforderung und Verfahren (LH-RB-14) | — |
| 0.23.0 | 2026-11-22 | Schema ohne Neustart der Anwendung: Schema-App als privilegiertes Programm des Betreibers, Nachladen des veröffentlichten Stands, Reihenfolge je Release, Berechtigung und Freigabe (LH-FA-35, LH-QA-35, LH-FA-07, LH-FA-34); Erweiterung freigegebener Framework-Typen durch den Host (LH-FA-01); Abweichungen von den Technischen Richtlinien in der TLS-Konfiguration durch den Anwender einstellbar und ausgewiesen (LH-RB-14, LH-FA-05) | — |
| 0.24.0 | 2026-11-22 | Präzisierungen: Festlegung jedes Werkzeug-Artefakts der Schema-App durch Prüfsumme bzw. Digest (LH-QA-35); Rücknahme als Vorwärtskorrektur durch ein neues Release (LH-FA-34); Funktionsnachweis durch die Referenzanwendung mit Abdeckungsmatrix, Gegenprobe und benannter Ausnahme für externe Hosts (LH-QA-21), Glossar „Referenzanwendung“ | — |
| 0.25.0 | 2026-11-22 | Begriff „Host“ ersetzt: Das Lastenheft legt fest, was das Framework tut, nicht was die einbettende Anwendung tut; Pflichten der Anwendung entfallen oder sind Ports des Frameworks (Transaktion, Secret-Verwaltung, Schlüssel des Zusatzwissens) (LH-FA-10, LH-FA-31, LH-FA-33, LH-QA-08); ohne Transaktionsadapter verweigert das Framework den Start (LH-FA-10); beim Start gleiche Versionskennung, beim Nachladen ein verträglicher Stand (LH-FA-35); nur die Schema-App veröffentlicht den Stand der Typen und migriert das Schema des mitgelieferten Adapters, wie eine eigene Persistenz migriert wird, legt das Framework nicht fest; beim Start prüft das Framework nur, ob die registrierten Typen zum veröffentlichten Stand passen, und verweigert sonst den Start (LH-FA-01, LH-FA-07, LH-FA-34, LH-FA-35, LH-QA-35); LH-FA-09, LH-FA-26, LH-QA-05, LH-QA-21, LH-RB-14, §1, §2, §5 und Glossar angeglichen, Glossar „Anwendung“ neu, „Secret-Verwaltung“ als Port gefasst | — |
| 0.26.0 | 2026-11-22 | Korrekturrunde: die Startregel steht einmal in LH-FA-35 d), LH-FA-01, LH-FA-07 und Glossar „Registrierung“ verweisen darauf; mit unveränderten Typen startet das Framework ohne neuen Lauf der Schema-App (LH-FA-35, LH-QA-35); ein älterer Stand wird in der Voreinstellung nicht veröffentlicht, die Rücknahme ist in der Konfiguration zulassbar (LH-FA-07, LH-FA-34, LH-FA-35, LH-QA-34); Veröffentlichung der Typen und Schema-Migration als eigener Lauf der Schema-App (LH-FA-09, LH-FA-10, LH-QA-09); freigabepflichtige Läufe und Release-Nachweis der Schema-App (LH-FA-35), Vier-Augen-Regel im Glossar; einstellbare TLS-Abweichungen als Kriterien für jede TLS-Verbindung (LH-FA-15, LH-FA-05, LH-RB-14); maßgebliche Fassungen der Quellen und sachlicher Ausschluss der Standard- und der erhöhten Anforderungen (LH-RB-14); Wirkungsbereich und Ablage der Pseudonymisierung (LH-FA-33, Glossar); Wechsel in die Sicherheitssperre, Konten nach der Rückkehr aus `DELETED` und Fehlermeldung bei ungültigem Grund (LH-FA-32, LH-QA-32); Einheit der Abdeckungsmatrix (LH-QA-21); Werkzeug-Artefakte der Schema-App benannt (LH-QA-35); Veröffentlichung ausschließlich über Cloudsmith, nicht über Maven Central (LH-RB-13); Lizenz MIT als Randbedingung (LH-RB-15); Abschnitt „Offene Entscheidungen“ entfernt; Wechsel eines Attributs von rückführbar auf stabil mit Migrationsstrategie und zweiter Freigabe zugelassen, unumkehrbar (LH-FA-33); Gleichheit und Eindeutigkeit stabiler Pseudonyme über einen Schlüsselwechsel hinweg, solange der frühere Schlüssel lesbar ist (LH-FA-33) | — |
| 0.27.0 | 2026-11-23 | Korrekturrunde: Beim Start veröffentlicht und migriert das Framework nichts, die Prüfung der Version des Datenbankschemas durch den mitgelieferten Adapter gilt daneben; nachgeladen wird ein Stand, der die Regeln der Schemaversionierung erfüllt (LH-FA-35); eine zugelassene Rücknahme braucht keine Migrationsstrategie, ihre destruktiven Änderungen brauchen die Freigabe (LH-FA-07, LH-FA-34); freigabepflichtig ist jeder Wechsel der Pseudonymisierung (LH-FA-35); das Framework führt im Prozess der Anwendung kein DDL aus und braucht dort keine Rechte zur Änderung des Schemas, ohne Pflicht an die Anwendung (LH-FA-35); der Migrationsauftrag des Wechsels von rückführbar auf stabil erhält den Klartext, getragen von der Freigabe des Wechsels und je Auftrag auditiert (LH-FA-33, Glossar); Eindeutigkeit bei gleichzeitigen Anlagen im Moment des Schlüsselwechsels, keine Gleichheit und Eindeutigkeit gegenüber Pseudonymen eines vernichteten Schlüssels (LH-FA-33); Pflichtfälle und Pseudonym-Scanner der Pseudonymisierungs-E2E (LH-QA-33); Nachweis der Veröffentlichung vor und nach der Veröffentlichung getrennt, Prüfung des einzigen Veröffentlichungsziels (LH-RB-13, LH-QA-16); Nachweis der Lizenz ohne Dateinamen (LH-RB-15); Datenbank eines beliebigen Fachsystems als Ziel (LH-FA-31); TLS-Abweichung ohne Begründung, Abweichung je Verbindung des Systems (LH-FA-15); Prüfaufbauten statt Anwendung als Subjekt (LH-FA-09, LH-FA-26, LH-FA-27), Glossar „Beispielanwendung“ neu; Signaturnachweis (LH-FA-18); Begründungsklasse „Prozess“ (LH-QA-21); §1 und Glossar „Schema-App“, „Snapshot“, „Zusatzwissen“, „Vier-Augen-Regel“ und „Rückführung“ angeglichen; nachgetragen zu 0.25.0: LH-FA-02, LH-FA-18, LH-QA-03 und LH-RB-12 angeglichen | — |
| 0.28.0 | 2026-11-23 | Korrekturrunde: eine zugelassene Rücknahme gegen Bestand, der den Stand der Vorversion verletzt, wird abgewiesen und ändert nichts (LH-FA-07, LH-FA-34, LH-QA-34); der Migrationsauftrag eines Wechsels des Schlüssels erhält den Klartext, getragen vom gemeldeten Wechsel und je Auftrag auditiert, Vorrang des Audits je Auftrag vor dem je Rückführung (LH-FA-06, LH-FA-33, LH-QA-33, Glossar „Rückführung“); TLS-Abweichung je Verbindung ohne Zielsystem (LH-FA-15); die übrige Prüfung des Zertifikats bleibt aktiv (LH-FA-05); Nachladen eines zugelassenen Rücknahme-Stands als Messfall (LH-QA-35); das Test-Repository der Veröffentlichungsprüfung ist kein Veröffentlichungsziel (LH-RB-13); Lizenztext im Quelltext des Projekts (LH-RB-15); Glossar „Beispielanwendung“ und „Transportabsicherung“ angeglichen | — |
| 0.29.0 | 2026-11-23 | Korrekturrunde: die Rückführungen eines Migrationsauftrags sind je Lauf mit der Anzahl der Objekte auditiert, auch für den Lauf nach der Wiederaufnahme eines unterbrochenen Auftrags; ein Lauf reicht vom Start oder von der Wiederaufnahme bis zum Abschluss oder zur Unterbrechung (LH-FA-33, LH-QA-33, Glossar „Rückführung“); eine zugelassene Rücknahme, deren Bedingung sich am Bestand ohne Klartext nicht prüfen lässt, wird stets abgewiesen, auch bei erfüllendem Bestand (LH-FA-07, LH-FA-34, LH-QA-34) | — |
| 0.30.0 | 2026-11-24 | Klarstellungen: die Abweisung einer Rücknahme ohne prüfbaren Bestand gilt für eine Bedingung, die die Rücknahme gegenüber dem aktuellen Stand verengt (LH-FA-07, LH-FA-34, LH-QA-34); die Anzahlen der Läufe eines Migrationsauftrags ergeben die Zahl der Objekte, deren Rückführung der Auftrag braucht (LH-FA-33, LH-QA-33); die Unterbrechung eines Migrationsauftrags hat einen Auslöser und ihre Wiederaufnahme einen Pflichtfall (LH-FA-33, LH-QA-33, Glossar „Quarantäne“) | — |
| 0.31.0 | 2026-11-24 | Gliederung nach Gegenständen: eigener Abschnitt „Abgrenzung: Framework, Referenzanwendung, Anwendung“ in §1 mit Framework, Referenzanwendung, Anwendung und Schema-App und Rollen; die Schema-App ist ein Programm neben einer Anwendung und nicht Teil des Frameworks, das Framework liefert ihren Framework-Teil; neue Glossareinträge „Framework“, „Framework-Teil der Schema-App“, „Plattformbetreiber, Betreiber“, „Entwickler/Integrator“ und erweiterte Einträge „Schema-App“ und „Referenzanwendung“ (LH-FA-10, LH-FA-34, LH-FA-35, LH-QA-09); die Anforderungen in §3 und §4 sind nach Gegenstand gruppiert (Framework, Nachweis, Randbedingungen), die Kennungen sind unverändert und der Wortlaut ändert sich nur in LH-FA-10, LH-FA-18, LH-FA-35, LH-QA-09 und LH-QA-17; LH-RB-02, LH-RB-04 und LH-RB-06 sind zurückgezogen, weil sie keine Vorgaben des Auftraggebers waren (LH-QA-04, LH-FA-09, LH-FA-18) | — |
| 0.32.0 | 2026-11-25 | Klarstellungen zum Gegenstand: Die Pflicht zur Festlegung der Werkzeug-Artefakte gilt für die Schema-App der Referenzanwendung, für die einer anderen Anwendung gibt das Lastenheft keine Zusage (LH-QA-35); Einleitungen der Gruppen 3.1 und 4.1 getrennt; die Werte einzelner Qualitätsanforderungen gelten nach ihrem Wortlaut für die Referenzanwendung und die ausgelieferten Betriebsadapter-Artefakte (LH-QA-05) | — |
| 0.33.0 | 2026-11-25 | Klarstellung zum Negativfall der Abweichung außerhalb des Verfahrens: Das Migrationsverfahren und die Prüfung auf Abweichung sind die des Betreibers; das Framework liest die Struktur der Datenbank nicht zurück und erkennt eine Abweichung bei unverändertem Versionszeichen nicht (LH-FA-34) | — |
| 0.34.0 | 2026-11-25 | Die Komposition (Embedded Runtime, Distributed Runtime, Server) bildet die Anwendung, nicht das Framework: Der Begriff „Betriebsadapter“ entfällt, an seine Stelle tritt die weitere Komposition der Referenzanwendung (optional, „nicht gebildet“ statt „nicht ausgeliefert“); Parität und Runtime-übergreifende E2E gelten für die Embedded Runtime und jede weitere Komposition der Referenzanwendung; die Embedded Runtime ist keine Pflichtlieferung des Releases, die Referenzanwendung bildet sie in jedem Release (LH-FA-10 mit der Pflicht, die Komposition in der Anwenderdokumentation zu beschreiben, LH-FA-11, LH-FA-16, LH-FA-22, LH-FA-23, LH-FA-26, LH-FA-27, LH-QA-03, LH-QA-04, LH-QA-08, LH-QA-09, LH-QA-10, LH-QA-15, LH-QA-20, LH-QA-21, LH-QA-25) | — |
| 0.35.0 | 2026-11-25 | Benennung nach der hexagonalen Architektur: Das Framework besteht aus BLF-Kern, Anwendungsschicht, Ports, Adaptern und Werkzeugen (Glossar: Framework, BLF-Kern, Anwendungsschicht, Port, Adapter, Werkzeug); der Anwender kann zu jedem Driving- und Driven-Port einen eigenen Adapter schreiben (LH-FA-21); der mitgelieferte Persistenzadapter ist der für PostgreSQL, weitere Datenbankprodukte bedienen weitere Adapter (LH-FA-34) | — |
| 0.36.0 | 2026-11-26 | LH-FA-35 entfällt, die Nummer bleibt unbelegt, ebenso LH-QA-35: Das Framework veröffentlicht keinen Stand der Typen ohne Neustart und lädt keinen nach, führt kein Versionszeichen der Datenbank und prüft beim Start keinen veröffentlichten Stand; die Typen werden beim Start registriert, eine Änderung der Typen ist ein neues Release und gilt mit dessen Start (LH-FA-01); Schema-App, Framework-Teil der Schema-App, berechtigte und freigegebene Läufe sowie Nachladen entfallen, das Werkzeug des Frameworks ist nur das Testkit (§1, Glossar, LH-FA-09, LH-FA-10, LH-QA-09); LH-FA-07 ist Schemaversionierung und Kompatibilitätsvergleich zweier Snapshots, Migrationsstrategie, Veröffentlichung, Ablehnung der Registrierung und Rücknahme entfallen; LH-FA-34: der Persistenzadapter leitet die Schemadatei ab und führt nie DDL aus, Migrationsverfahren, Plan, Rücknahme, Versionszeichen, Prüfung beim Start und Freigabe entfallen (LH-QA-34 entsprechend, mit der Erweiterung von Frameworktypen aus dem früheren LH-QA-35); LH-FA-33: Die Umstellung der Pseudonymisierung eines bestehenden Attributs und der Wechsel von rückführbar auf stabil entfallen, der Wechsel des Schlüssels bleibt (LH-QA-33); neuer Punkt in §5 | — |
| 0.37.0 | 2026-11-26 | Installation mit mehreren Mandanten (Shared Multi-Tenancy) als Grundmodell statt der Single-Tenant-Installation: Mandantenfähigkeit und Mandantentrennung mit Mandantenkontext, gemeinsamer Datenhaltung mit Mandantenkennung, Eindeutigkeit je Mandant und einem Typbestand je Installation (LH-FA-36, neu); Mandantenverwaltung mit Anlegen, Sperren und Löschen mit Frist (LH-FA-37, neu); Audit, Absicherung, Prüfung und Löschprotokoll je Mandant (LH-FA-06, LH-QA-08, LH-QA-13), Schlüssel und Ablage der Pseudonymisierung je Mandant (LH-FA-33, LH-QA-33), Mandantenisolation in Schemadatei und Vertragsfällen der Ports (LH-FA-34, LH-QA-34, LH-FA-21); Mandantentrennungs-E2E und Berechtigungsisolation über die Mandantengrenze (LH-FA-23, LH-QA-07); LH-FA-01, LH-FA-02, LH-FA-05, LH-FA-08, LH-FA-13, LH-FA-24, LH-FA-32, §1, §5 und Glossar angeglichen; der Punkt „Keine Shared Multi-Tenancy“ in §5 entfällt | — |
| 0.38.0 | 2026-11-26 | Keine Betriebsform-Namen im Framework: Die Namen „Embedded Runtime“, „Distributed Runtime“ und „Server“ als Betriebsform entfallen; das Verhalten hängt an den gebundenen Adaptern (ohne Messaging-Adapter lokale Worker mit persistenter Warteschlange, ohne Broker), neuer Begriff „Basiskomposition“ für die Komposition, die die Referenzanwendung in jedem Release bildet (Pflicht), die weitere Komposition bleibt optional; LH-FA-11 und LH-FA-22 tragen neue Titel (Fachliche Parität zwischen Kompositionen; End-to-End-Tests für die Kompositionen des Nachweises); Läufe je Runtime heißen je gebildeter Komposition (§1, LH-FA-09 bis LH-FA-17, LH-FA-20, LH-FA-22, LH-FA-23, LH-FA-27, LH-QA-05, LH-QA-08 bis LH-QA-10, LH-QA-14, LH-QA-15, LH-QA-20, LH-QA-21, LH-QA-24, LH-QA-27 bis LH-QA-30, LH-QA-32 bis LH-QA-34, LH-RB-01, Glossar) | — |
| 0.39.0 | 2026-11-26 | Nachtrag zur Mandantenfähigkeit: Der Schlüssel der Audit-Absicherung gehört wie Absicherung, Prüfung und Schlüsselsatz genau einem Mandanten, die Prüfung verifiziert nur mit dessen Schlüssel, und der Schlüssel der Absicherung wird beim Löschen eines Mandanten nicht vor Ablauf der Aufbewahrung seiner Audit-Ereignisse vernichtet, anders als die Schlüssel der Pseudonymisierung (LH-FA-06, LH-FA-36, LH-FA-37, LH-QA-13, Glossar); zusätzliche Berechtigung im Mandanten zum Sperren des eigenen Mandanten, alle anderen Übergänge bleiben bei der Mandantenverwaltung (LH-FA-37); erster Principal beim Anlegen eines Mandanten mit einmaliger Berechtigung, die Policy des Mandanten zu verwalten (LH-FA-37) | — |
| 0.40.0 | 2026-11-26 | Das Anlegen eines Mandanten nimmt nur dessen Kennung: Der erste Principal mit einmaliger Berechtigung, die Policy des Mandanten zu verwalten, entfällt ersatzlos; die erste Berechtigung im neuen Mandanten vergibt die Anwendung (LH-FA-37) | — |
| 0.41.0 | 2026-11-26 | Jedes Release liefert alles, was spezifiziert ist: die Adapter für Persistenz, OIDC, OpenTelemetry, Messaging und Prozess, der Spring-Boot-Starter, die Connectoren aller Provisionierungsziele und das Testkit; die Referenzanwendung bildet in jedem Release die Basiskomposition und die weitere Komposition, alle Läufe gegen sie sind Release-Gate; jeder Baustein hat Testumgebung und E2E. „Optional“ meint allein die Nutzung durch den Anwender. Lieferumfang-Erklärung und Lieferregel, „nicht ausgeliefert“ und „nicht gebildet“ entfallen; zugesagt ist als Verzeichnis allein das Referenzverzeichnis; LH-FA-25 und LH-FA-28 bis LH-FA-31 tragen neue Titel; Verweise auf das Glossar sind verlinkt (§1, LH-FA-05, LH-FA-10, LH-FA-11, LH-FA-16, LH-FA-18, LH-FA-22, LH-FA-23, LH-FA-25, LH-FA-27 bis LH-FA-33, LH-QA-05, LH-QA-06, LH-QA-08 bis LH-QA-10, LH-QA-20, LH-QA-21, LH-QA-24, LH-QA-27 bis LH-QA-30, LH-QA-32 bis LH-QA-34, LH-RB-01, LH-RB-07 bis LH-RB-11, §5, Glossar) | — |
| 0.42.0 | 2026-11-26 | IGA ist vollständig Abnahmegegenstand: Rollen- und Berechtigungskatalog, Zugriffsanfragen mit Genehmigung, Funktionstrennung mit befristeten Ausnahmen, befristete Zuweisungen, Rezertifizierung und Berechtigungsberichte (LH-FA-38 bis LH-FA-43, LH-QA-37); Active Directory als Provisionierungsziel mit eigener Integrations-E2E gegen eine Testinstanz eines AD-kompatiblen Domänencontrollers (LH-FA-44, LH-QA-36, LH-RB-16); aus dem Access Management kommen Rollenpflege und befristete Zuweisung hinzu, eine eigene Anmeldung nicht; neue Ausschlüsse für Anmeldung, Mehr-Faktor-Anmeldung, Single Sign-on, Föderation, Privileged Access Management über Genehmigung und Befristung hinaus und den Betrieb eines Active Directory, der Ausschluss der Antrags-, Genehmigungs- und Rezertifizierungsprozesse entfällt (§1, §5); Zielliste, Testumgebungen, Audit, Mandantentrennung und E2E angeglichen (LH-FA-05, LH-FA-06, LH-FA-23, LH-FA-26, LH-FA-27, LH-FA-29, LH-FA-32, LH-FA-36, LH-FA-37, LH-QA-07, LH-QA-21, LH-QA-32, LH-RB-09, Glossar); Rollenänderungen werden erst mit der Freigabe durch eine zweite Person wirksam; `security-owner` ist eine feste Systemrolle außerhalb des Rollenkatalogs; Zugriffsanfragen kennen den Zustand „gescheitert“ mit codiertem Grund; Ausnahmen der Funktionstrennung gelten höchstens 90 Tage und werden von einem anderen Principal genehmigt als die zugehörige Anfrage; Prüfende sehen bei pseudonymisierten Attributen nur Pseudonyme; Active-Directory-Konten werden deaktiviert und ohne Passwort angelegt; die Identität eines Principals gehört zum Sicherheitskontext (LH-FA-05, LH-FA-06, LH-FA-24, LH-FA-32, LH-FA-36, LH-FA-38 bis LH-FA-40, LH-FA-42, LH-FA-44, LH-QA-32, LH-QA-36, LH-QA-37, §5, Glossar) | — |
| 0.43.0 | 2026-11-26 | Sicherheitsentscheidungen zur Governance: Eine Zugriffsanfrage entscheidet nur, wer für die Rolle verantwortlich ist und dem die Policy das Genehmigen ausdrücklich erlaubt; niemand gibt eine Änderung an einer Rolle frei, die seine Identität trägt oder als Begünstigter offen angefragt hat; die Audit-Ereignisse der Governance enthalten Kennungen, Berechtigungsnamen und Kennzeichen, nicht Name, Beschreibung oder Begründungstexte; die Systemrolle heißt Security Officer (`security-officer`), Security Owner bezeichnet allein die Rolle im Projekt; die ersten zwei Principals mit Identität und ihre Policy-Zuteilung entscheidet die Anwendung; offene Zugriffsanfragen zu einer ausgetretenen oder gelöschten Identität scheitern sofort (LH-FA-06, LH-FA-32, LH-FA-37, LH-FA-38, LH-FA-39, LH-FA-40, LH-FA-42, LH-QA-37, Glossar) | — |
| 0.44.0 | 2026-11-26 | Benennung, Verantwortung oder Systemrolle allein berechtigen in der Governance weder zum Handeln noch zum Lesen, zusätzlich erlaubt es die Policy ausdrücklich: Entscheiden und Lesen in der Rezertifizierung, Lesen von Zugriffsanfragen durch Verantwortliche und Genehmigen von Ausnahmen; ausgenommen bleibt das Lesen und Zurückziehen der eigenen Anfrage; wer in einem Mandanten Regelpakete freigeben darf, und die Policy der Keycloak-Anbindung verantwortet statt des Security Owners des Projekts der Security Officer des Mandanten (LH-FA-06, LH-FA-14, LH-FA-25, LH-FA-39, LH-FA-40, LH-FA-42, LH-QA-37, Glossar) | — |
| 0.45.0 | 2026-11-26 | Eine Testinstanz, die nur im Testlauf läuft und nicht weitergegeben wird, blockiert die Freigabe nicht wegen ihrer Lizenz und wird mit ihr ausgewiesen (LH-QA-18); eine Rezertifizierungskampagne wird nur mit Prüfenden angelegt, denen die Policy das Entscheiden erlaubt (LH-FA-42); zum Ändern der Freigabeschlüssel und der Policy der Keycloak-Anbindung hat das Framework keinen Anwendungsfall (LH-FA-14, LH-FA-25) | — |
| 0.46.0 | 2026-11-26 | Das Projekt veröffentlicht keine Container-Images (§5); unveränderte Betriebssystempakete eines per Digest gepinnten Basis-Images blockieren die Freigabe nicht wegen ihrer Lizenz und werden mit ihr ausgewiesen (LH-QA-18) | — |
| 0.47.0 | 2026-11-26 | Änderungen der zugelassenen Freigabeschlüssel erfasst das Framework beim Übernehmen selbst als Audit-Ereignis, mit dem ändernden Principal, wenn die Anwendung ihn mitgibt; ohne Erfassung keine Übernahme und in der Instanz keine Aktivierung (LH-FA-14) | — |
| 0.48.0 | 2026-11-26 | Neu: Übernahme von Identitäten aus führenden Quellen mit CSV-Adapter und Schutzschwelle (LH-FA-45), Bestandsaufnahme der Zielsysteme mit verwaisten Konten (LH-FA-46), Organisationsstruktur, Vorgesetzte und Genehmigung durch sie (LH-FA-47), vorab datierter Eintritt und Austritt mit dem Zustand `PLANNED` (LH-FA-48), nicht menschliche Identitäten (LH-FA-49) und ihre E2E (LH-QA-38); dazu Sperrvermerk beim Löschen, Entknüpfen und Entfernen von Quellen, Schutzschwellen mit Mindestzahl, Änderungsschwelle und freizugebendem erstem Lauf, geplanter Wiedereintritt, kein Entscheiden durch den, der die Vorgesetzte gesetzt hat, keine Rezertifizierung der eigenen Dienstidentität, entscheidende Handlungen nur mit aktiver Personenidentität (LH-FA-06) und Messung der Dauer von Quellenlauf und Bestandsaufnahme ohne Zeitwert (LH-QA-39); angepasst unter anderem Löschen (LH-FA-02), Provisionierung, Governance, Lebenszyklus, Publikation, Mandantentrennung, Nachweise, globale Ausschlüsse und Glossar | — |
| 0.49.0 | 2026-11-26 | Eigene Autorisierung: Berechtigungsmodell und Umsetzung der Policy aus Rollen, Beziehungen und Bedingungen mit Verbotsvorrang, Prüffällen und Grenzen (LH-FA-50); Berechtigungsabfragen mit Erklärung, Stapel und Listen (LH-FA-51); Nachweis und Messung (LH-QA-40); Quarantäne-Entscheidung und Zuordnen oder Ausnehmen in der Bestandsaufnahme sind entscheidende Handlungen (LH-FA-06); angepasst §1, §5, Glossar, LH-FA-12, LH-FA-13, LH-FA-14, LH-FA-16, LH-FA-37, LH-FA-38, LH-FA-43, LH-FA-47, LH-QA-07, LH-QA-21, LH-QA-37; Vier-Augen- und Selbstausschlussregeln vergleichen Identitäten samt verantworteter Dienstidentitäten; das Framework führt die Zuordnung der Principals; Freigabe der Konfiguration führender Quellen, vom Betreiber gebundener Zugang zu Quellen und Zugangsdaten der Ziele, Zählung von Neuanlagen und Daten, Ausschluss Beteiligter; keine Änderung Rechte erzeugender Beziehungen und Attribute zu eigenen Gunsten; ruhende Beziehungen nach dem Austritt; Aktivierung nur neuer Modellstände ohne Aussperrung; Berechtigungsmodell und Audit der Installation für die Mandantenverwaltung; Listen scheitern nicht an der Zahl; Erstübernahme durch Aufträge nur nach Einschalten; Zeitzone, eigene und fällige Daten, entfallende Zustimmungen, zeitgesteuerte Übergänge ohne eigene Erlaubnis der Policy, Sperrvermerke und Ausnehmungen über den Restore, Aufbewahrung gehaltener Bestände, nicht wirksame Verantwortliche und Schutz vor Umgehung über die Objektverwaltung (LH-FA-02, LH-FA-05, LH-FA-06, LH-FA-14, LH-FA-24, LH-FA-25, LH-FA-32, LH-FA-33, LH-FA-36 bis LH-FA-40, LH-FA-42, LH-FA-45 bis LH-FA-51, LH-QA-05, LH-QA-07, LH-QA-13, LH-QA-37, LH-QA-38, LH-QA-40, LH-RB-12, Glossar); dazu Zustimmung einer zweiten Person bei jedem Zuordnen, Ändern und Lösen von Principals außerhalb des Startzustands, auch einmal für eine Liste, befristetes Wiederöffnen des Startzustands durch den Betreiber, Selbstausschluss auch beim Anlegen außer am neuen Objekt, Aktivieren freigegebener neuer Modellstände ohne Erlaubnis der Policy, Unterschriften von Ersteller und Freigebendem mit einem Principal zugeordneten Schlüsseln, Reihenfolge der Stände durch das Framework, Eskalation und Verfall angehaltener Läufe, Berechtigung für das Rückkehrdatum, Mitzählen der vorgesehenen Benennung beim Anlegen einer Kampagne und benannte Restrisiken (LH-FA-05, LH-FA-06, LH-FA-14, LH-FA-24, LH-FA-32, LH-FA-42, LH-FA-45, LH-FA-49, LH-FA-50, LH-QA-37, LH-QA-38, LH-QA-40, Glossar) | — |
| 0.50.0 | 2026-11-27 | Klargestellt: mehrere Organisationsbäume je Mandant; eine Zustimmung entfällt, wenn der Zustimmende danach die Vorgesetzte setzt; ruhende Beziehungen bestätigt keine der beteiligten Personen, neu angelegte gleiche ruhen ebenfalls, das Bestätigen einer Vorgesetzten gilt als Setzen; Sicherheitssperre auch bei fälligem Austritt; nach einem Restore aufgeschobene aktivierende und löschende Übergänge (LH-FA-32, LH-FA-39, LH-FA-47, LH-FA-48, Glossar) | — |
| 0.51.0 | 2026-11-27 | Klargestellt: welche Zustimmung beim Setzen der Vorgesetzten entfällt; Setzende und Bestätigende sind beide ausgeschlossen; Beziehungen zu Zielkonten verschaffen keine Rechte; der Aufschub nach einem Restore beträgt fest 24 Stunden (LH-FA-32, LH-FA-47, LH-FA-48, Glossar) | — |
| 0.52.0 | 2026-11-27 | Unterschriebene Pakete nennen auch die Installation; jede Änderung eines Regelpakets ist privilegiert; ein früherer Stand wird nicht erneut aktiviert; der Startzustand endet einmalig und kehrt nur durch den Betreiber wieder; offene Anforderungen zur Zuordnung lassen sich ablehnen und zurückziehen, verfallen und entfallen bei Sicherheitssperre des Anfordernden (LH-FA-06, LH-FA-14, LH-FA-24) | — |
| 0.53.0 | 2026-11-27 | Ein aktiver Paketstand endet nur durch einen späteren, Restrisiko nach Restore; der Startzustand endet, sobald zwei Personen eine Zuordnung haben oder hatten; Öffnung durch den Betreiber im laufenden Betrieb mit vorzeitigem Schließen; Vermerke ruhender Stellungen überdauern das Löschen ohne Klartext (LH-FA-14, LH-FA-24, LH-FA-32, LH-RB-12, Glossar) | — |
| 0.54.0 | 2026-11-27 | Zurückgehaltene Angaben bleiben es auch in späteren Läufen; Korrelationsmerkmal und Eingaben berechneter Merkmale geschützt; weitere Ausschlüsse bei der Freigabe angehaltener Läufe; Schutzschwellen über ein Zeitfenster; kein Ausnehmen eines eigenen Kontos (LH-FA-05, LH-FA-45, LH-FA-46) | — |
| 0.55.0 | 2026-11-27 | Eigentumsnachweis für angelegte Objekte und Ausnahme für Ziele ohne ihn; eine neu freigegebene Quellenkonfiguration hebt den Ausschluss früherer Anfordernder auf; angeforderte Läufe wirken kraft der Konfiguration; Kriterien der Schutzschwellen nach dem ersten Lauf (LH-FA-05, LH-FA-45, LH-FA-50, Glossar) | — |
| 0.56.0 | 2026-11-27 | Regeln nennen das Ziel einer Beziehung; Rollenänderung und eigener Entzug nicht zu eigenen Gunsten; niemand benennt sich selbst; Hintergrundverarbeitung nach freigegebenen Regeln und Rückführung bei Entzügen ohne eigene Erlaubnis der Policy (LH-FA-06, LH-FA-33, LH-FA-38, LH-FA-42, LH-FA-49, LH-FA-50) | — |
| 0.57.0 | 2026-11-27 | Prozessdefinitionen nur mit Freigabe durch zwei Personen; auslösende Personen gelten bei Hintergrundverarbeitung als Handelnde; Abgleichsmerkmale ändert ein Prozess nur mit ausdrücklicher Erlaubnis; Freigeben einer Benennung der eigenen Person ist Selbstbenennung; Aktivieren eines freigegebenen Stands ist kein Zugriff der Mandantenverwaltung (LH-FA-04, LH-FA-05, LH-FA-06, LH-FA-37, LH-FA-38, LH-FA-50) | — |
| 0.58.0 | 2026-11-27 | Prozesse beenden selbst angelegte Zuweisungen und entfernen nicht vom Framework geführte Beziehungen; spätere Stände können laufende Instanzen abbrechen; Zugriffsanfrage für auslösende Personen bei genehmigungspflichtigen Rollen; Bestätigen unbestimmter berechneter Werte; nicht zu eigenen Gunsten auch für Konten und Zuordnungen in Zielen; Aktivieren ohne Erlaubnis nur für Berechtigungsmodelle (LH-FA-04, LH-FA-06, LH-FA-37, LH-FA-39, LH-FA-50) | — |
| 0.59.0 | 2026-11-27 | Keine direkte Zuweisung an die eigene Person; wer für sich beantragt bzw. ein Regelpaket unterschreibt oder aktiviert, gilt für dessen Folgen nicht als auslösende Person; mindestens drei Personen zum Anlegen einer Rolle; Anfragen aus der Verarbeitung entscheidet keine auslösende Person; Restrisiko Abbruch nach Restore (LH-FA-04, LH-FA-38, LH-FA-39, LH-FA-50, Glossar) | — |
| 0.60.0 | 2026-11-27 | Zielkonfiguration nicht zu eigenen Gunsten; Zusammenwirken genehmigter Zuweisungen, Aktivierungen und vorhandener Angaben macht nicht zur auslösenden Person; Ausnahme beim Aktivieren nur bei zwei Personen mit Identität und ohne Entscheidungsrecht über daraus entstandene Anfragen (LH-FA-05, LH-FA-50) | — |
| 0.60.1 | 2026-11-27 | Wortlaut: Zusammenwirken hebt die beiden Ausnahmen nicht auf, Genehmigende gelten weiter als auslösende (LH-FA-50) | — |
| 0.61.0 | 2026-11-28 | Übrige Connector-Konfiguration allein beim Betreiber, Restrisiko; Prüfung auf eigene Vorteile für Abbildung, Geltungsbereich, Positivliste und Erstübernahme; Restrisiko Abweisung je nach Zeitpunkt der Verarbeitung (LH-FA-05, LH-FA-50) | — |
| 0.62.0 | 2026-11-28 | Änderungen der Abbildung (mit Geltungsbereich und Positivliste) und der automatischen Erstübernahme werden erst mit der Freigabe durch eine zweite Person wirksam; Freigeben und Ablehnen als entscheidende Handlungen (LH-FA-05, LH-FA-06, LH-FA-50, Glossar) | — |
| 0.63.0 | 2026-11-28 | Die Freigabe durch eine zweite Person ersetzt bei Änderungen der Abbildung und der Erstübernahme die Prüfung auf eigene Vorteile; Vorlegende und Freigebende gelten für die Folgen nicht als auslösende Person; das Ausschalten der Erstübernahme braucht keine Freigabe (LH-FA-05, LH-FA-06, LH-FA-50, Glossar) | — |
| 0.63.1 | 2026-11-28 | Wortlaut im Glossar „Regelpaket“: ein Paket gehört einem Mandanten oder der Installation (LH-FA-36, LH-FA-50, Glossar) | — |
| 0.64.0 | 2026-11-28 | Mitgelieferter Adapter der Ablage außerhalb der Datenhaltung in einer eigenen PostgreSQL-Datenbank; Aufbewahrungsfrist für Kennung und auslösende Personen versandter Ereignisse (Default 30 Tage); Wortlaut im Glossar Löschprotokoll (LH-FA-02, LH-FA-04, LH-FA-16, Glossar) | — |
| 0.65.0 | 2026-11-28 | Genehmigung in bis zu drei Stufen nacheinander (Vorgesetzte, Verantwortliche, benannte Genehmigende) statt „beide“; befristete, nicht weitergebbare Vertretung beim Genehmigen und Rezertifizieren; Auswahl der beantragbaren Rollen (LH-FA-06, LH-FA-38, LH-FA-39, LH-FA-42, LH-FA-47, LH-QA-37, Glossar) | — |
| 0.66.0 | 2026-11-28 | Zugriffsangebote: Zugriff auf einzelne Objekte beantragen, mit Genehmigung, Frist, Rezertifizierung und Bericht; Bestellkatalog für Rollen und Zugriffsangebote mit Suche und Filter; Vertretung zählt mit der festlegenden Person nur einmal und endet mit deren Wechsel (LH-FA-06, LH-FA-39, LH-FA-42, LH-FA-43, LH-FA-50, LH-FA-52, LH-QA-37, Glossar) | — |
| 0.67.0 | 2026-11-28 | Adapter und Integrationen optional und ohne Bevorzugung, zusätzlich Messaging mit NATS und Integration für Micronaut; ausdrückliche Initialisierung; Ablage ausdrücklich abschaltbar, Restrisiko bei Ausfall der Ablage; Höchstdauer der Vertretung; Zustimmende zu einem Objektzugriff dürfen Rechte allein an der begünstigten Identität und der Beziehung gewinnen; Wortlaut zum Löschen eines Angebots und zum Katalog-Kriterium (LH-FA-02, LH-FA-09, LH-FA-16, LH-FA-39, LH-FA-52, LH-QA-15, LH-QA-25) | — |
| 0.67.1 | 2026-11-28 | Die Ablage wird bei jeder Initialisierung angewandt, nicht erst nach einem erkannten Restore (LH-FA-09) | — |
| 0.68.0 | 2026-11-28 | Eine Integration für ein Anwendungsframework darf erst bei der JDK- bzw. Kotlin-Version beginnen, die ihr Anwendungsframework verlangt (LH-RB-01) | — |
| 0.69.0 | 2026-11-28 | Dauerhaftigkeit versandter Ereignisse im Messaging-Broker: drei Kopien, Bestätigung ab zwei, keine Führung ohne bestätigten Stand, geprüft bei der Initialisierung, Abweichung nur ausdrücklich und begründet, Restrisiko (LH-FA-04, LH-QA-02, LH-QA-08) | — |
| 0.69.1 | 2026-11-28 | Wortlaut: Wo das Framework gemeint ist, steht Initialisierung statt Start; kein geänderter Inhalt (LH-FA-01, LH-FA-05, LH-FA-07, LH-FA-10, LH-FA-15, LH-FA-33, LH-FA-34, LH-FA-39) | — |
| 0.70.0 | 2026-11-28 | Restrisiko des Messaging-Brokers erweitert: Verlass auf das Verhalten des Brokers, Ausfall einzelner Knoten; der Stand der Zustellung wird nicht geprüft, wenn ihn nicht der Adapter anlegt, und sein Verlust hält die Zustellung an (LH-FA-04) | — |
| 0.71.0 | 2026-11-28 | Wer eine beantragte Zugriffsanfrage entscheiden darf, liest sie, solange er das darf; bei Zugriffen auf Objekte gehören andere Beziehungen der begünstigten Identität nicht zur Ausnahme für Zustimmende (LH-FA-39, LH-FA-52) | — |
| 0.72.0 | 2026-11-28 | Prozesse nennen allein bekannte und deklarierte Ereignisse und beginnen keine Instanz für Ereignisse von vor ihrem Wirkbeginn; zum versandten Ereignis wird auch der Zeitpunkt des Entstehens aufbewahrt (LH-FA-04) | — |
| 0.73.0 | 2026-11-28 | Sammelanfrage: mehrere Zugriffe für eine Identität gemeinsam prüfen, einreichen und zurückziehen; Genehmigung und Ausführung je Posten (LH-FA-39) | — |
| 0.74.0 | 2026-11-28 | Versandte Ereignisse tragen einen Prüfwert, und abweichende Nachrichten wirken nicht; Funktionstrennung je Person, auch beim Benennen von Verantwortlichen; wer eine Ausnahme genehmigt, weist die Rolle nicht zu; keine Entscheidung über Aufträge der eigenen Person; Gleichheitsabfrage über pseudonymisierte Attribute mit eigener Berechtigung und Audit; Mandant ohne Claim nur für ausgewiesene Principals; keine Freigabe offener Änderungen Gesperrter oder Ausgetretener; Sperre beendet festgelegte Vertretungen; Restore-Angabe und Restrisiken; keine Wiederaufnahme der Ableitung nach einer Zielfreigabe für die eigene Person; nicht erfassbares Audit einer Abweisung als Fehlerkennung der Datenhaltung; Ereignisse tragen keine Attributwerte, Pseudonyme, Namen, Begründungen und auslösende Personen, das Entfernen von Werten aus Ereignissen entfällt; Fortsetzung eines Prozesses durch einen Prozess-Adapter ohne Sicherheitskontext; Widersprüche und fehlende Kriterien behoben (LH-FA-02, LH-FA-04, LH-FA-05, LH-FA-06, LH-FA-09, LH-FA-24, LH-FA-32, LH-FA-33, LH-FA-36, LH-FA-39, LH-FA-40, LH-FA-42, LH-FA-45, LH-FA-48, LH-FA-49, LH-FA-50, LH-FA-52, LH-QA-05, LH-QA-07, LH-QA-08, LH-QA-33, LH-QA-37, LH-RB-12, Glossar); eine Identität im Zustand `DELETED` ist mit bestätigt deaktivierten oder gelöschten verwalteten Konten löschbar, ein offener oder verworfener Auftrag hindert, und bei entfernten Zielen braucht es eine auditierte Bestätigung als entscheidende Handlung (LH-FA-02, LH-FA-06); das Entfernen eines Ziels durch den Betreiber verwirft offene Aufträge, lässt die Abbildung entfallen und ist Voraussetzung, es aus der Konfiguration zu nehmen; ein verworfener Auftrag lässt sich neu stellen (LH-FA-05); Prüfung und Aufbewahrung des Audits und die Übergabe der Freigabeschlüssel ohne Sicherheitskontext, Daten der Installation ohne Mandant (LH-FA-36); eine Ausnahme der Funktionstrennung verlangt die Erlaubnis an jeder Identität der Person und deckt keine später hinzukommende (LH-FA-40) | — |
| 0.75.0 | 2026-11-29 | Validierungsregeln halten Austritt, Fristende, Widerruf und Rezertifizierungsentzug nicht auf (LH-FA-12); Bestätigung zum Löschen auch für Ziele ohne je verwaltetes Konto, mit Abfrage der Ziele und Ausschluss früherer Verantwortlicher (LH-FA-02); beim erneuten Anwenden gewinnt die Löschung (LH-FA-02); Entfernen eines Ziels nach Restore direkt wiederholbar (LH-FA-05); Aussteller an Mandanten gebunden, Ausnahme für Hintergrundarbeit und vollständige Liste der Daten ohne Mandant (LH-FA-36) | — |
| 0.76.0 | 2026-11-29 | Validierungsregeln weisen auch das Zurückschreiben berechneter Werte nicht ab; eine Regel auf einen berechneten Wert wird dabei nicht erzwungen (LH-FA-12); Restrisiko benannt: nach einem Restore kann ein im Verlustfenster angelegtes Konto als nie verwaltet freigegeben werden (LH-FA-02); nur die Sicherheitssperre der Identität der Person selbst beendet die von ihr festgelegten Vertretungen und lässt darin gegebene Zustimmungen entfallen, nicht die einer verantworteten Dienstidentität (LH-FA-32, LH-FA-39); Austritt trotz abweisender Validierungsregel als Ausnahme der Übernahme benannt, eine unverknüpfte Identität wird dabei verknüpft (LH-FA-45); Hintergrundarbeit darf alle Mandanten betreffen (LH-FA-36) | — |
| 0.77.0 | 2026-11-29 | Validierungsregeln lesen keine berechneten Attribute; ein Regelpaket mit einer solchen Regel wird abgewiesen (LH-FA-12) | — |
| 0.78.0 | 2026-11-29 | Gruppen werden in keinem Ziel gelöscht, leere Gruppen räumt der Betreiber im Ziel auf (LH-FA-05, LH-FA-28, LH-FA-29); eine Rezertifizierungskampagne mit automatischem Entzug startet erst mit Zustimmung einer zweiten Person (LH-FA-06, LH-FA-42, LH-QA-37, Glossar); die Quickstart-Durchläufe sind nur für Major- und Minor-Releases verlangt (LH-QA-31); die Zusage einer Verfügbarkeit je Kalendermonat samt Probebetrieb entfällt, an ihre Stelle treten Ausfall- und Wiederanlauftests der weiteren Kompositionen (§1, LH-FA-23, LH-QA-08, §5) | — |
| 0.79.0 | 2026-11-29 | Zustimmung zum Start einer Rezertifizierungskampagne mit automatischem Entzug nur nach Vorschau mit Prüfsumme des Umfangs und nur, wenn über jede Position ein benannter Prüfender entscheiden darf; Identität der Anlegenden und Vorlegenden als Voraussetzung benannt; kein automatischer Entzug, wenn die Frist in einer Mandantensperre ablief oder die Kampagne im Stand eines Restore bestand, mit Entscheidung von Hand als Preis und dem Missbrauch durch eine sperrende Einzelperson als Restrisiko (LH-FA-09, LH-FA-37, LH-FA-42, LH-QA-37); eine Abbildung von Identitäten auf eine Gruppenklasse wird bei SCIM-, LDAP- und Active-Directory-Zielen abgewiesen und bleibt bei Cloud- und Infrastruktur-Zielen zulässig, ohne dass die Gruppe gelöscht wird (LH-FA-05) | — |
| 0.80.0 | 2026-11-29 | Eine Rolle mit Rechten in einem Ziel, dessen Abbildung Identitäten auf eine Gruppenklasse legt, braucht immer eine Genehmigung; Freigaben von Rollenänderung und Abbildung werden abgewiesen, solange eine betroffene Zuweisung ohne genehmigte Anfrage besteht (LH-FA-05, LH-FA-38, LH-FA-39, LH-QA-37); eine nicht zugestimmte Vorlage eines Kampagnenstarts verfällt am Fristende, Zurückziehen allein durch den vorlegenden Principal, Restrisiken zu geändertem und großem Umfang, Funktionstrennungskonflikt und abweichenden Uhren benannt (LH-FA-42, LH-QA-37); eine im Ausfall verlorene Anlage in einem Ziel ohne Eigentumsnachweis als Grenze des Wiederanlaufs benannt (LH-QA-08) | — |
| 0.81.0 | 2026-11-29 | Die Genehmigungspflicht gilt für jede Mehrnutzerklasse, nicht nur für Gruppenklassen; die Mehrnutzerklassen je Ziel sind festgelegt, gewöhnliche Benutzerkonten gehören nicht dazu; der Betreiber kann je Ziel mit Begründung erklären, dass Benutzer bei Kubernetes bzw. Entities bei Vault genau einer Person oder einem Programm gehören; mehr Genehmigungen als Folge, nicht geprüfte Erklärung, nicht prüfbare Meldung eigener Connectoren und mehrfach genutzte Konten anderer Klassen als Restrisiko benannt (LH-FA-05, LH-FA-38, LH-FA-39, LH-QA-37, Glossar); Programme erhalten Rechte in Keycloak über den Service-Account eines vom Betrieb angelegten Clients, den eine bestätigte Zuordnung allein an eine Dienstidentität gibt, mit Realm- und Client-Rollen, Gruppen, Deaktivieren und Reaktivieren, nie Anlegen oder Löschen; Rollen mit Rechten dort brauchen für seine Identität eine Genehmigung, und die Zuordnung wird bei nicht genehmigten Zuweisungen abgewiesen; keine Zuordnung mit Verwaltungsrechten, später erhaltene erlauben nur noch Entzug und Deaktivieren; Bestandsaufnahme sucht Service-Accounts gezielt; ausgestellte Tokens, Kenner des Client-Geheimnisses, später erhaltene Verwaltungsrechte und ein neu entstandener Service-Account als Restrisiko benannt; Klarstellung, dass das Framework keine Zugangsdaten ausstellt und niemanden anmeldet (LH-FA-05, LH-FA-25, LH-FA-46, LH-FA-49, LH-QA-24, Glossar) | — |
| 0.82.0 | 2026-11-29 | Bei Keycloak trägt die technische Identität aus dem Verwaltungs-Client allein Rechte zum Suchen von Benutzern, Clients und Gruppen und zum Sehen der Benutzer und alles Weitere über feingranulare Administrationsberechtigungen, die sie auf die Rollen, Gruppen und Clients der Positivliste begrenzen; Selbsttest auf genau diese Verwaltungsrollen, der auch bei überzähligen verweigert; keine Verwalterkonten im verwalteten Realm, sonst eine vor der technischen Identität geschützte Gruppe; eine Version ohne diese Möglichkeiten ist nicht unterstützt; Übernahme jedes ungeschützten Benutzers über Kennwort und E-Mail-Adresse, Selbstzuordnung von Rollen der Positivliste und lesbare Geheimnisse der genannten Clients als Restrisiko benannt; Rollen nicht geführter Clients sind nicht sichtbar, ein nicht gefundener geführter Client lässt Auftrag und Bestandsaufnahme scheitern, die Standard-Rolle des Realms bleibt außer Betracht; ein abgewiesenes Deaktivieren oder Entziehen hält die übrigen Entzüge nicht auf, an geschützten Konten wirken Rollenentzüge, Sperre und Gruppenentzug nicht; der unmittelbare Versuch der Selbstzuordnung wird allein für Rollen außerhalb der Positivliste und Verwaltungsrollen verweigert; ein im Ziel verschwundenes verwaltetes Konto, auch ein Service-Account, hindert Sperre, Austritt und Löschen nicht, ein neu entstandenes lässt sich allein bestätigt zuordnen und löst die Aufzeichnung auditiert ab; Umfang der erkannten Verwaltungsrechte benannt; Rückführung einer Abweichung entzieht und deaktiviert auch bei Verwaltungsrechten; verwaltete Service-Accounts erscheinen unabhängig vom Abgleichsmerkmal; die Objektklasse der Identitäten einer Abbildung wechselt nicht, solange Konten bestehen; Benutzernamen mit `system:` werden bei Kubernetes nie zugeordnet (LH-FA-02, LH-FA-05, LH-FA-25, LH-FA-30, LH-FA-46, LH-QA-24) | — |
| 0.83.0 | 2026-11-29 | Bereinigung ohne geänderte Zusage: Das Lastenheft nennt, was das System tun muss, nicht tun darf und was nicht zugesagt ist; Folgen, Bedrohungen, Angriffswege, Erläuterungen, Begründungen, Messergebnisse, Erprobungsstände und Hinweise ohne Zusage entfallen; bestimmtes Verhalten, auch an Grenzen, steht im Indikativ; was offen bleibt, steht als „Nicht zugesagt ist …“, „Die Zusage gilt nicht …“ oder „Voraussetzung ist …“; die Pflichtkonfiguration bei Keycloak ist nach ihrem Ergebnis beschrieben, ebenso ihre Kriterien (LH-FA-02, LH-FA-04, LH-FA-05, LH-FA-06, LH-FA-09, LH-FA-12, LH-FA-14, LH-FA-24, LH-FA-25, LH-FA-28, LH-FA-29, LH-FA-32, LH-FA-33, LH-FA-37, LH-FA-38, LH-FA-39, LH-FA-40, LH-FA-42, LH-FA-45, LH-FA-46, LH-FA-48, LH-FA-49, LH-FA-50, LH-FA-51, LH-FA-52, LH-QA-05, LH-QA-08, LH-QA-13, LH-QA-24, LH-RB-02, LH-RB-04, LH-RB-05, LH-RB-06, §5) | — |
| 0.84.0 | 2026-11-29 | Für kein Zielsystem wird zugesagt, dass es die technische Identität auf die Positivliste begrenzt: Die Betreiberanleitung sagt je Ziel, was die Pflichtkonfiguration begrenzt und was nicht, und die technische Identität gilt als Administrator ihres Bereichs; der Realm `master` ist als Keycloak-Ziel ausgeschlossen; die Grenzen gelten für unmittelbare Zuordnungen unter der Voraussetzung, dass gelistete Objekte nichts Weiteres vermitteln; die Freigabe, die eine Keycloak-Client-Rolle mit bestehenden Zuordnungen aus der Positivliste nimmt, wird abgewiesen, und die Zusagen zu den Rechten der technischen Identität gelten für Zuordnungen an andere Benutzer; ein Entzug bleibt bei Datenbankkonten offen, solange eine fremd vergebene Mitgliedschaft besteht, Namen über 63 Byte werden abgewiesen, und ein neu angelegtes gleichnamiges Datenbankkonto ist ein anderes, vorausgesetzt die Datenbank behält die Kennungen; Vault-Objekte werden beim Anlegen nicht überschrieben, mit benannten Grenzen; AWS IAM Identity Center gleicht über Benutzer- und Anzeigenamen ab und übernimmt nie selbsttätig; Active-Directory-Konten ohne Zeitpunkt des Passworts aktiviert das System nicht, und die Suchbasis führt keine Konten mit Verwaltungsrechten; bei Kubernetes sind auch Gruppennamen mit `system:` ausgeschlossen (LH-FA-05, LH-FA-25, LH-FA-30, LH-FA-31, LH-FA-32, LH-FA-44, LH-QA-24, LH-QA-36) | — |
| 0.85.0 | 2026-11-30 | Erwartete Ereignisse zählen gleich, ob sie vor oder nach dem Beginn der wartenden Instanz verarbeitet werden, mit Grenzen bei abweichenden Uhren und nach der Aufbewahrungsfrist; der Ablauf der Aufbewahrungsfrist betrifft allein Prozesse und Verbraucher, nicht die Neuberechnung; Korrelationskennung als UUID mit bei der Initialisierung ausdrücklich festlegbarer anderer Form; Zustellung im Prozess ohne Messaging-Adapter, unter der Voraussetzung gleicher Verbraucher je Instanz, ohne Aufhalten der Prozessinstanzen durch einen Verbraucher und nicht in einer Installation, die einen Broker nutzt, was erst mit erfolgreich abgeschlossener Initialisierung eines Prozesses mit Messaging-Adapter beginnt; ohne Netzwerk nutzbar ist allein der Kern; die Stufe „Prüfung“ privilegierter Regeländerungen entfällt; ein Pflichtfeld in einer Typerweiterung wird bei der Registrierung abgewiesen (§1, LH-FA-01, LH-FA-04, LH-FA-08, LH-FA-10, LH-FA-14, LH-QA-08); ohne Messaging-Broker binden bei Nutzung von Prozessen alle Instanzen den Prozesskern ein | — |
| 0.86.0 | 2026-11-30 | Globale Out-of-Scope-Punkte: die Abgrenzung gegen ein fremdes Produkt ist gestrichen | — |
| 0.87.0 | 2026-11-30 | Entfernen der Audit-Ereignisse eines gelöschten Mandanten und globale bzw. verbindungsbezogene Abweichungen der Transportabsicherung stehen im Audit der Installation; Pseudonymisierung: kein Wert für die Policy vor dem Speichern, kein Abgleichsmerkmal, keine externe Kennung und kein Zielname aus pseudonymisierten Attributen, Suchwert nie in der Anfrageadresse, Audit jeder abgewiesenen Gleichheitsabfrage mit benannten Ausnahmen, ein Pseudonym bei gleichzeitiger Anlage im Schlüsselwechsel; Löschen eines Mandanten vernichtet die Schlüssel über den Port und lässt sich nach Beginn nicht zurücknehmen; nach einem Restore bleibt allein der wiedergekehrte gelöschte Mandant gesperrt; Liste der Mandanten je Aussteller; jede Zugriffsanfrage braucht Zustimmende; beim Entzug zählt die antragstellende Person, bei Angebotsänderungen auch die vorschlagende; RSA-Signaturschlüssel der Aussteller mindestens 3000 Bit, je Aussteller ausdrücklich auf 2048 bis 4096 Bit einstellbar; Online-Aufbewahrung des Audits mindestens 12 Monate und verlängerbar; ein neuer Pseudonymschlüssel ist auf allen Instanzen lesbar, bevor er aktiv wird; Abweisungen am Aussteller stehen im Audit der Installation; ein Klartext wird zur Rückführung allein unter dem als aktiv erfassten Schlüssel verschlüsselt (LH-FA-06, LH-FA-24, LH-FA-33, LH-FA-36, LH-FA-37, LH-FA-46, LH-FA-50, LH-FA-52, LH-QA-13, Glossar) | — |
| 0.88.0 | 2026-11-30 | Provisionierung: Entzüge eines Auftrags laufen auch, wenn ein anderer Teil scheitert; Änderungen an gemeinsamen Zielobjekten laufen nacheinander, mit benannter Grenze beim Zurückschreiben von Listen; Abbildungen nennen keine Felder, die Zustand, Anmeldung oder Rechte steuern; die Meldung einer Abweichung nennt ihren Gegenstand; LDAP verlangt ein Verzeichnis, das Verweise nachzieht; Vault: Gruppen allein unter einem Namenspräfix, eigene Entity verwehrt, weitere Voraussetzungen; Lieferkette und Nachweis: ohne Ausnahme blockieren Schwachstellen ab CVSS 4,0, ohne CVSS-3.1-Wert und zur Klärung markierte Befunde; Genehmigungen mit Signatur und eigenem Vertrauensanker; Advisory-Daten auf Herkunft und Unversehrtheit geprüft; Dateivergleich nach der Veröffentlichung; Modulversionen bei der Initialisierung; Gegenproben an Leistungswerten, Bedrohungsabdeckung und Abhängigkeitsbaum; Consumer-Läufe und Abhängigkeitsprüfung als Release-Gate; Migrationsnotiz bei jedem freigegebenen Bruch (LH-FA-17, LH-FA-19, LH-FA-26, LH-QA-05, LH-QA-06, LH-QA-12, LH-QA-16, LH-QA-18, LH-QA-25, LH-RB-13); Governance: nach Ablauf der Antragsfrist keine Genehmigung und keine Ablehnung, auch vor dem Verfall; die Benennung als Genehmigende eines Zugriffsangebots ruht wie die einer Rolle (LH-FA-32, LH-FA-39) | — |
| 0.89.0 | 2026-11-30 | Abbildungen: Felder für Zustand, Anmeldegeheimnis, Mitgliedschaft und Struktur bleiben gesperrt, weitere sind je Abbildung mit Freigabe und Audit freischaltbar; nach einem gescheiterten Entzug vergibt ein Auftrag keine neuen Rechte; LDAP: Anforderungen an den Ersatzwert eines Verweises, Verweise nach Namen als Voraussetzung, Funktionen zum Finden und Entfernen von Verweisen; Vault: keine Rechte aus Metadaten auch von Gruppen; Genehmigungen der Release-Prüfungen: Zwei-Personen-Betrieb als Vorgabe, Ein-Personen-Betrieb mit Begründung allein über eine geschützte Einstellung, Betriebsart und Selbstfreigaben im Release-Nachweis (LH-FA-17, LH-FA-19, LH-FA-21, LH-QA-12, LH-QA-18, Glossar) | — |
| 0.90.0 | 2026-11-30 | Verweisfunktionen bei LDAP: wirken allein in Such- und Konto-Basen, die der Betreiber je Ziel und Mandant festlegt, mit benannter Grenze bei Überschneidungen; das Audit eines Entfernens nennt ohne Klartext, auf wessen Verweise und wo es sich bezieht, und ohne Schlüsselverwaltung wird nichts entfernt; das Entfernen eines Werts aus einem freigeschalteten Feld läuft wie ein Entzug, ausgenommen Felder, in denen ein Wert allein einschränkt; eine Definition des Entzugs, auch bei verweigerter oder nicht auswertbarer Rückführung; Distinguished Names nie als Namen, Höchstzahl der Verweise je Aufruf, kein Aufrufertext im Audit, Zuordnung in der Schreibweise des Aufrufs; fest gesperrt sind die je Ziel festgelegten Felder, ohne Zusage der Vollständigkeit (LH-FA-05, LH-FA-29, LH-FA-33, LH-FA-50) | — |
| 0.91.0 | 2026-12-01 | Gesperrte Felder: Kernfelder je Ziel für Zustand, Anmeldegeheimnis, Mitgliedschaften und Rollen als Mindestumfang ohne Freischaltmöglichkeit, mit Akzeptanzkriterium; Entzüge: ausgenommen ist ein Entzug, der den Klartext eines pseudonymisierten Werts braucht, solange das Zusatzwissen nicht verfügbar ist, mit Akzeptanzkriterium (LH-FA-05) | — |
| 0.92.0 | 2026-12-01 | SAP SuccessFactors als zweite ausgelieferte führende Quelle (LH-FA-53) und als Provisionierungsziel, das allein Angaben an vorhandenen Personen ändert (LH-FA-54), mit Schnittstellen-Randbedingung (LH-RB-17) und Integrations-E2E gegen eine Emulation (LH-QA-41); Objekte, Felder und Auswahlwerte legt die Abbildung fest; Voraussetzung ist ein Mandant mit Employee Central, ohne den Läufe und schreibende Aufträge scheitern; Bewerber mit nicht abgeschlossener Einstellung und inaktive Benutzer werden nicht bedient; Voraussetzung ist ein OAuth-Client, der allein für die eine technische Identität Token erlaubt; Ausnahmen allein für den ausgelieferten Connector; Austrittsdatum bei nicht beendeten Verhältnissen nur, wenn jedes eines trägt, bei allen beendeten immer; Kernfelder des neuen Ziels; kein Kreislauf zwischen Quelle und Ziel; Ausnahmen für dieses Ziel: Gründe und Löschfrist des Lebenszyklus wirken dort nicht, seine Konten hindern das Löschen einer Identität nicht, und es entfernt keinen Wert; Zurückschreiben in eine Quelle ist nicht mehr allgemein ausgeschlossen (LH-FA-02, LH-FA-05, LH-FA-16, LH-FA-32, LH-FA-45, LH-QA-32, §1, §5, Glossar) | — |
| 0.93.0 | 2026-12-02 | Durchsetzung der Architekturkonformität vor der Übernahme einer Änderung in den Hauptzweig (LH-QA-04, LH-QA-19) | — |
| 0.94.0 | 2026-12-03 | Rückkehr eines Messaging-Brokers zur Zustellung im Prozess steht im Audit der Installation; ein bei der Initialisierung ausdrücklich erklärter Verbraucher neben einem Messaging-Adapter empfängt über den Broker, und ein Absturz des Prozesses vor der Rücknahme lässt das beim Restore angelegte Merkmal bis zur Rückkehr bestehen; die Korrelationskennung einer bei der Initialisierung festgelegten anderen Form ist von den Sätzen zu Kennungen ohne Personendaten in Audit und Ereignissen und vom Löschen ausgenommen (LH-FA-04, LH-FA-06, LH-FA-10, LH-RB-12, Glossar) | — |
| 0.95.0 | 2026-12-03 | Entzug ohne Erlaubnis: ein Wert, den das Ziel nicht ohne Nachfolger entfernt, wird erst ersetzt, wenn die übrigen Entzüge ausgeführt sind; Verweisfunktionen bei LDAP: das Audit eines abgewiesenen Aufrufs mit mehr als der festgelegten Zahl nennt seine Einträge nicht; Berechtigungsabfragen: die Fehlerkennung nach LH-FA-50 g) ist von der Gleichbehandlung einer Abfrage zu einem nicht lesbaren Objekt mit einer zu einem nicht vorhandenen Ziel ausgenommen (LH-FA-50, LH-FA-29, LH-FA-51) | — |
| 0.96.0 | 2026-12-03 | Führende Quellen: ein Sperrvermerk sperrt allein Datensätze, deren Korrelationsmerkmal er trifft; das Entknüpfen einer Identität der eigenen Person wird abgewiesen, mit Akzeptanzkriterium (LH-FA-45) | — |
| 0.97.0 | 2026-12-03 | SAP SuccessFactors als führende Quelle: das Eintrittsdatum kommt vom vorrangigen Beschäftigungsverhältnis, nur das Austrittsdatum wird zusammengefasst; der Tag des Laufs ist der Kalendertag in der Zeitzone der Installation; die Voraussetzung der Leserechte nennt die Eigenschaften, nach denen der Adapter auswählt, und ein Fehlen lässt den Lauf scheitern, ein verborgener Wert kann einen Austritt ausbleiben lassen (LH-FA-53) | — |
| 0.98.0 | 2026-12-03 | Mandantenkontext: die Erfassung einer Abweisung am Aussteller steht in der Ausnahmeliste, sie nimmt ohne Sicherheitskontext den Mandanten, soweit der Aufrufer einen nennt, als Eingabe (LH-FA-36) | — |
| 0.99.0 | 2026-12-04 | Abweisungen am Aussteller und abgewiesene Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten: je Aussteller und Zeitfenster bis zu einer festgelegten Zahl einzeln im Audit der Installation, darüber ein Sammelereignis mit Anzahl und Zeitbereich, dazu ein Zähler als Metrik (LH-FA-06, LH-FA-36) | — |
| 0.100.0 | 2026-12-04 | API-Performance: die Fehlerrate je Operationsart liegt im Lastprofil der Messmethode unter 1 %, ab 1 % blockiert die Messung die Veröffentlichung; ein Lauf, in dem jede Anfrage schnell scheitert, lässt das Gate fehlschlagen (LH-QA-05) | — |
| 0.101.0 | 2026-12-17 | Personen im Berechtigungsexport: Abruf und Export nennen je Identität ihre Person und die ihr zugeordneten Principals, Aussteller und Kennung nur bei Leserecht auf die Zuordnungen (LH-FA-43 e)), eine Identität, die allein als Person oder weitere Identität der Person erscheint, mit keinem Attribut außer ihrer Kennung; berechtigte Abfrage der Zuordnungen (LH-FA-24 j)); Folgeänderungen in LH-FA-43 b) und Out-of-Scope, LH-FA-24, LH-FA-38 c), LH-FA-49 f), LH-FA-23, LH-QA-37, LH-RB-12 und im Glossar | Antrag „Personen im Berechtigungsexport“ |
| 0.102.0 | 2026-12-17 | Einschränkungen überdauern den Restore: Einschränkungsprotokoll in der Ablage mit Sicherheitssperre, Austritt, gelöster und geänderter Zuordnung und beendeter Zuweisung bzw. beendetem Zugriff aus einem Zugriffsangebot, angewendet bei jeder Initialisierung vor Anfragen, Aufträgen, Läufen und zeitgesteuerten Übergängen; Wiederanlaufsperre für erlaubende Provisionierungsaufträge nach einem angegebenen Restore mit Freigabe durch den Security Officer und Abfrage der zurückgehaltenen Aufträge (LH-FA-55); Folgeänderungen in LH-FA-02, LH-FA-05, LH-FA-06, LH-FA-09, LH-FA-21, LH-FA-23, LH-FA-24 d), LH-FA-32, LH-FA-37, LH-FA-38, LH-FA-48 e), LH-FA-50, LH-RB-12, LH-QA-08, LH-QA-32, LH-QA-37 und im Glossar | Antrag „Einschränkungen überdauern den Restore“ |
| 0.103.0 | 2026-12-17 | Providerneutrale kryptografische Identitätsnachweise: Nachweisprofile OIDC-Access-Token (Pflicht), X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID mit getrennten Prüfregeln, Besitznachweis, Principal-Namensräumen, Proxy- und Attestierungsbindung und Untergrenze der Schlüssellänge in jedem Profil (LH-FA-56); Vertrauensanker, Widerruf, Rotation, Notfallentzug durch den Security Officer und Bestätigung der Vertrauens- und Sperrstände aus der Ablage nach einem Restore (LH-FA-57); Normen der Nachweisprofile (LH-RB-18); Nachweis mit noch nicht festgelegten Zielwerten der Leistung (LH-QA-42); Folgeänderungen in LH-FA-02, LH-FA-06, LH-FA-09, LH-FA-14, LH-FA-15 c), LH-FA-21, LH-FA-24, LH-FA-27, LH-FA-36 a), LH-FA-38, LH-FA-50, LH-FA-51, LH-RB-07, LH-RB-12, LH-RB-14, LH-QA-03, LH-QA-08, LH-QA-13 g), LH-QA-15, LH-QA-16, §5 und im Glossar | Antrag „Providerneutrale kryptografische Identitätsnachweise“ |
| 0.104.0 | 2026-12-17 | Fachdomänenunabhängige dynamische Policy-Entscheidungen: generische Zugriffsentscheidung ohne IAM-Fachtypen (LH-FA-58); Sicherheitsinformationen mit Herkunft und Gültigkeit und verpflichtende Auflagen (LH-FA-59); Trust-Infrastruktur für Quellen und Signale (LH-FA-60); Neubewertung, Invalidierung, Durchsetzungsnachweis, Sperre externer Freigaben nach einem Restore und Schutzoperation des Security Officers, mit dem Notfallentzug als Fall davon (LH-FA-61); Nachweis mit noch nicht festgelegten Zielwerten (LH-QA-43); Register in der Datenhaltung der Installation, Ausnahme für ausgestellte externe Entscheidungen und Schutzoperation in LH-FA-50; Folgeänderungen in LH-FA-02, LH-FA-04, LH-FA-06, LH-FA-09, LH-FA-12, LH-FA-14, LH-FA-15 d), LH-FA-21, LH-FA-24, LH-FA-27, LH-FA-33, LH-FA-36 a), LH-FA-38, LH-FA-51, LH-FA-57 h), LH-RB-12, LH-RB-14, LH-QA-01, LH-QA-02, LH-QA-03, LH-QA-07, LH-QA-08, LH-QA-13, LH-QA-14, LH-QA-15, §5 und im Glossar | Antrag „Fachdomänenunabhängige dynamische Policy-Entscheidungen“ |
| 0.105.0 | 2026-12-17 | Fachdomänenunabhängige Provisionierung als optionale Bibliothek mit eigenen Ressourcentypen, Konflikt- und Schreibsperren, Verifikation durch Lesen, Restore-Sperre je Fachdomäne und unveränderten Zusagen der IAM-Provisionierung, deren Restore-Sperre LH-FA-55 regelt (LH-FA-62); Folgeänderungen in LH-FA-02, LH-FA-05, LH-FA-09, LH-FA-10, LH-FA-16, LH-FA-17, LH-FA-24 d), LH-FA-61 d) und k), LH-QA-01, LH-QA-08, LH-QA-15, LH-QA-16 | Antrag „Fachdomänenunabhängige Provisionierung“ |
| 0.105.1 | 2026-12-17 | Berichtigung nach Review: LH-QA-13 g) verlangt Audit-Integrität und Privilegientrennung für Änderungen der Vertrauenskonfiguration, ohne getrennte Freigabe für Notfallentzug und Schutzoperation, und für die Register der dynamischen Policy allein Audit-Integrität; Notfallentzug (LH-FA-57 h)) und Schutzoperation (LH-FA-61 k)) stehen nebeneinander, mit je eigener Autorisierung, in LH-FA-06, LH-FA-38, LH-FA-50 und im Glossar; Abgrenzung in LH-FA-05; TLS-Regeln in LH-FA-15 c) auf terminierte Verbindungen begrenzt, Grenzfälle in LH-QA-42; Vertrauensdomäne in LH-FA-36 a); Übergangsregel in LH-QA-43 | Antrag „Providerneutrale kryptografische Identitätsnachweise“, Antrag „Fachdomänenunabhängige dynamische Policy-Entscheidungen“, Antrag „Fachdomänenunabhängige Provisionierung“ |
| 0.106.0 | 2026-12-17 | Auslöser der Sicherheitssperre im Einschränkungsprotokoll: Ein Eintrag nennt bei einer Sicherheitssperre den auslösenden Principal und seine Person in nicht rückrechenbarer Form, nach dem Löschen des Mandanten keinem Principal und keiner Person mehr zuzuordnen; das Aufheben einer angewendeten Sperre bleibt ihnen verwehrt, und eine nicht prüfbare Angabe weist das Aufheben ab (LH-FA-55 b) und e)); Folgeänderungen in LH-FA-32, LH-QA-32 und im Glossar | Antrag „Auslöser der Sicherheitssperre im Einschränkungsprotokoll“ |
| 0.107.0 | 2026-12-17 | Reichweite des Notfallentzugs: Ein Notfallentzug und eine Schutzoperation des Security Officers wirken allein in seinem Mandanten, auch bei einem Vertrauensanker, Aussteller, einer Vertrauensdomäne oder Quelle für mehrere Mandanten, und eine Wirkung in einem anderen Mandanten wird abgewiesen; in mehreren Mandanten wirkt allein ein Notfallentzug, den der Betreiber der Installation als Übergabe auslöst (LH-FA-57 h), LH-FA-61 k)); Folgeänderungen in LH-FA-36 a), LH-FA-23 und im Glossar | Antrag „Reichweite des Notfallentzugs“ |
| 0.107.1 | 2026-12-17 | Berichtigung nach Review, Prüfform ohne Änderung der Zusagen: LH-FA-55 erhält „Negative (Auslöser nicht prüfbar)“ und LH-QA-32 den Pflichtfall des abgewiesenen Aufhebens bei nicht prüfbarer Angabe zum Auslöser; LH-FA-57 erhält „Negative (Reichweite des Betreibers)“, LH-FA-61 „Boundary (Reichweite eines Vertrauensankers)“ | Antrag „Auslöser der Sicherheitssperre im Einschränkungsprotokoll“, Antrag „Reichweite des Notfallentzugs“ |
| 0.108.0 | 2026-12-17 | Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre: Ein Wechsel eines Schlüssels macht eine bestehende Angabe zum Auslöser nicht unprüfbar (LH-FA-55 b)); lässt sich die Angabe nicht prüfen, wird das Aufheben durch einen Security Officer allein abgewiesen, und zwei Security Officer verschiedener Personen heben die Sperre gemeinsam auf, auch durch den Wechsel nach `LEFT` beim fälligen Austritt, mit beiden im Audit (LH-FA-55 e)); neue Kriterien „Boundary (gemeinsames Aufheben)“, „Negative (gemeinsames Aufheben durch dieselbe Person)“ und „Negative (Schlüsselwechsel)“, „Negative (Auslöser nicht prüfbar)“ auf den einzelnen Security Officer beschränkt; Folgeänderungen in LH-FA-32 (`SECURITY_HOLD`), LH-QA-32 (Pflichtfall) und im Glossar (Vier-Augen-Regel) | Antrag „Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre“ |
| 0.108.1 | 2026-12-17 | Berichtigung nach Review, Prüfform und Wortlaut ohne Änderung der Entscheidung: LH-FA-55 erhält „Negative (Bedingungen jeder Zustimmung)“; e) nennt als Grenze, dass keine zwei Personen die Bedingungen erfüllen; LH-FA-06 j) nennt die Zustimmung zum gemeinsamen Aufheben als entscheidende Handlung; LH-FA-32 nennt die Grenze, dass der Auslöser beim gemeinsamen Aufheben ungeprüft bleibt | Antrag „Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre“ |
| 0.109.0 | 2026-12-17 | Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre: Der Ausweg mit zwei Security Officern verschiedener Personen gilt allein bei ungültiger Angabe zum Auslöser oder endgültig fehlendem Schlüssel, endgültig fehlend, wenn die Schlüsselverwaltung erreichbar ist und ihn nicht mehr führt; ist die Schlüsselverwaltung nicht erreichbar, wird das Aufheben durch einen wie durch zwei Security Officer ohne Zustandsänderung, auditiert und mit einer Fehlerkennung abgewiesen, nach der der Aufruf wiederholt werden darf, und nach ihrer Rückkehr gilt die Regel für eine prüfbare Angabe (LH-FA-55 e)); neue Kriterien „Negative (Schlüssel zeitweise nicht erreichbar)“ und „Boundary (Schlüssel wieder erreichbar)“, „Negative (Auslöser nicht prüfbar)“ und „Boundary (gemeinsames Aufheben)“ auf ungültige Angabe und endgültig fehlenden Schlüssel beschränkt; Folgeänderungen in LH-FA-32 (`SECURITY_HOLD`), LH-QA-32 (Pflichtfall) und im Glossar (Vier-Augen-Regel, dort auch die Grenze des ungeprüften Auslösers) | Antrag „Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre“ |
| 0.109.1 | 2026-12-17 | Berichtigung nach Review, Prüfform und Wortlaut ohne Änderung der Entscheidung: LH-FA-55 e) nennt ausdrücklich, dass weder Zeitablauf noch die Zahl der Versuche aus dem Ausfall ein endgültiges Fehlen machen, und verweist nicht mehr auf das Stratum darunter; neues Kriterium „Negative (Ausfall ohne Frist)“; „Boundary (gemeinsames Aufheben)“ verlangt je Fall einen Lauf | Antrag „Zeitweise nicht erreichbarer Schlüssel beim Aufheben der Sicherheitssperre“ |
| 0.110.0 | 2026-12-19 | Angaben mit nicht feststellbarem Auslöser: Eine berechtigte Person legt die Bestätigung der Angaben eines Objekts, der Zugriffsangebote einer Beziehungsart bzw. des Schutzes eines Merkmals vor, ein Security Officer einer anderen Person gibt sie frei, beide nicht betroffen; danach gelten sie für die bestätigten Werte als auslösende Personen, und die nicht feststellbaren weder als auslösende noch als Handelnde nach h); für frühere Werte bleibt der Auslöser nicht feststellbar (LH-FA-50 m), neue Ausnahme in g)); beim Schutz eines Merkmals ist keine der beiden die Person einer Identität, die das Merkmal trägt; Vorlegen und Freigeben sind entscheidende Handlungen (LH-FA-06 j)), eine vorgelegte Bestätigung einer gesperrten oder ausgetretenen Person wird nicht freigegeben (LH-FA-06 m)); den Auslöser einer Sicherheitssperre bestimmt die Bestätigung nicht; neue Kriterien „Boundary (nicht feststellbarer Auslöser)“, „Negative (Bestätigung durch Betroffene oder dieselbe Person)“, „Negative (früherer Wert)“ und „Negative (Sicherheitssperre)“; Folgeänderung im Glossar (Vier-Augen-Regel) | — |
| 0.111.0 | 2026-12-19 | Betrieb im nativen Image: Jedes Artefakt des Frameworks außer Testkit und BOMs läuft je unterstützter JDK-Version, zu der es ein Native-Image-Werkzeug von GraalVM gibt, in einem nativen Image, ohne dass die Anwendung Metadaten zu Reflection, Proxies, Ressourcen und Diensten des Frameworks und ihrer Typmodule schreibt; Datenbanktreiber in der dokumentierten Version eingeschlossen; dieselben Ergebnisse und Fehler wie auf der JVM des JDK, aus dem das Image gebaut ist, auch für Zeitzonen, eine fehlende Angabe endet mit einem Fehler; Standard-Truststore zur Laufzeit ersetzbar und dokumentiert; eine Grenze nur bei Adaptern, Connectoren und Integrationen wegen einer gebundenen Bibliothek, eines Produkts oder Anwendungsframeworks, dokumentiert; keine Zusage zu Startdauer, Speicher, Leistung und zur vorherigen Kotlin-Version; Nachweis im nativen Lauf der Basiskomposition, der keine weitere Komposition ist, mit Gegenproben gegen stille Abweichung, abweichende Treiberversion und einen nicht ausgewiesenen fehlenden Lauf (LH-QA-44, neu); Glossar „Natives Image“ | — |
| 0.112.0 | 2026-12-20 | LH-QA-44 nimmt ausschließlich beim Bau laufende Werkzeuge aus. Die Gegenprobe entfernt je Gegenstand eine tatsächlich mitgelieferte Angabe. Der native Fall zur Verletzung eines eindeutigen Merkmals prüft den Verletzungsnamen. | — |
| 0.113.0 | 2026-12-22 | Situationsklassifikation des Vorab-Abgleichs als gemeinsame fachdomänenunabhängige Provisionierungsanforderung mit Mindestaktionen, lokalem Eigentumsbeleg, zulässiger Erstübernahme, sicheren Wiederholungswegen und vollständiger Bedarfsermittlung ([LH-FA-63](#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), neu) | Antrag „Situationsklassifikation des Vorab-Abgleichs“ |
| 0.114.0 | 2026-12-22 | Löschumfang in Aufträgen: Das Löschen eines Objekts entfernt seine Attributwerte und externen Kennungen aus Aufträgen jedes Zustands statt allein seine Attributwerte aus nicht abgeschlossenen, bei der regulären Löschung und nach einem Restore gleich; interne Kennungen, Status samt Fehlerkennung und Zeitpunkte bleiben, und ein abgeschlossener Auftrag behält seinen Zustand; „abgeschlossen“ ist bestimmt; verworfen werden allein nicht abgeschlossene Aufträge zu dem gelöschten Objekt, Entzüge an anderen Objekten bleiben ausführbar, und eine Angabe des gelöschten Objekts bleibt nur, soweit und solange ein ausstehender Entzug sie braucht, mit Bestätigung des Datenschutzbeauftragten (LH-FA-02 mit Boundary „Löschumfang“, „Löschumfang, Auftrag zu einem anderen Objekt“, neu, und „Löschen nach Restore“); das Löschen einer Identität entfernt auch die Aufzeichnungen über Zuordnungen von Konten zu ihr (LH-FA-46 e), „Negative (Löschumfang gehaltener Bestände)“); Vorgabe und Nachweis in LH-RB-12 und Glossar „Provisionierungsauftrag“ angeglichen | — |
| 0.115.0 | 2026-12-22 | Berechnete Werte anderer Objekte: Das Löschen entfernt auch Werte berechneter Attribute anderer Objekte, in die ein Attribut des gelöschten allein über Berechnungen einging, aus Versionen und Aufträgen; in Aufträgen bleibt ein solcher Wert nur, soweit und solange ein ausstehender oder später möglicher Entzug ihn braucht; gelingt die Neuberechnung nicht, gilt das Attribut als unbestimmt (LH-FA-50 l)); externe Kennungen anderer Objekte und Werte in deren nicht berechneten Attributen bleiben, mit Bestätigung des Datenschutzbeauftragten (LH-FA-02 mit Boundary „Löschumfang, berechneter Wert“, neu, LH-RB-12); Audit-Ereignisse zu Konten im Zielsystem dürfen neben internen Kennungen einen mit dem Schlüssel des Mandanten gebildeten Kontosuchwert tragen, auch nach dem Löschen; er ist nicht anonym, und der Datenschutzbeauftragte bestätigt den Verbleib (LH-FA-06 e), LH-FA-02 „Negative (Löschumfang gehaltener Bestände)“, LH-FA-29 h), LH-FA-46 e), LH-RB-12, Glossar „Kontosuchwert“, neu) | — |
| 0.116.0 | 2026-12-22 | Fehlerhafte Vermerke der Ablage: Ein Werkzeug des Betreibers nennt Sperrvermerke, Sperren, zurückgehaltene Werte und Ausnehmungen, deren Eintrag ungültig oder widersprüchlich ist und die Initialisierung scheitern lässt, und berichtigt oder beendet sie einzeln, mit Begründung, angehängt und im Audit des Mandanten; nach jeder Übergabe wendet kein Lauf einer führenden Quelle etwas an bzw. wird kein vorhandenes Konto übernommen oder zugeordnet, bis ein Security Officer bestätigt, zwei, wenn die betroffene Person nicht feststellbar ist; von Hand angehängte Einträge sind kein zulässiger Weg (LH-FA-64, neu); Folgeänderungen in §1 a) und b), LH-FA-02, LH-FA-06 j) und l), LH-FA-09, LH-FA-27, LH-FA-36 a), LH-QA-21 und LH-QA-38 | — |
| 0.117.0 | 2026-12-22 | Berechnete Werte im Bericht der Bestandsaufnahme: Mit dem Ende der Neuberechnung entfällt ein Wert, in den ein Attribut einer gelöschten Identität allein über Berechnungen einging, auch am Konto einer anderen Identität im vorhandenen Bericht, ausgenommen Kontoname und Distinguished Name; ein danach abgeschlossener Bericht zeigt, was das Ziel trägt (LH-FA-02 mit „Negative (Löschumfang gehaltener Bestände)“, LH-FA-46 e)) | — |
| 0.118.0 | 2026-12-23 | Auslösende Personen und Änderungen während der Verarbeitung: Wer allein ein Hindernis eines früheren Schritts beseitigt, gilt für die Wirkungen späterer Schritte nicht als auslösende Person; auslösend bleibt, wer ein erwartetes Ereignis herbeiführt oder etwas ändert, von dem Inhalt oder Weg einer späteren Wirkung abhängen; lässt sich nach einer Änderung oder Löschung außerhalb der Verarbeitung nicht mehr feststellen, was sie ohne diese ergeben hätte, darf sie im Zweifel entziehen oder ohne weitere Wirkung enden, auditiert mit Grund (LH-FA-50 g)) | — |
| 0.119.0 | 2026-12-23 | Löschen, das einen Zugang öffnet: Legt eine Fachdomäne das fest, wartet es nach einem Restore auf die Freigabe, und was sich ohne Öffnung entziehen lässt, wird sofort entzogen; ohne Festlegung und für die IAM-Provisionierung unverändert (LH-FA-62 j) mit „Boundary (Löschen, das einen Zugang öffnet)“, neu) | — |
| 0.120.0 | 2026-12-23 | Einzelne Änderung neben einer Abweichung: Weicht das Ziel in anderen Teilen ab, über deren Behandlung die Fachdomäne entscheidet, ist eine einzelne Änderung mit der Verifikation ihres Teils ausgeführt; der Sollzustand gilt damit nicht als erreicht (LH-FA-62 f), klarstellend) | — |
| 0.121.0 | 2026-12-23 | Erweiterbare Typen fachlicher Module außerhalb des Frameworks: Ein solches Modul kann einen eigenen Typ für Erweiterungen freigeben; einen freigegebenen Typ, auch einen des Frameworks, kann außer der Anwendung auch ein anderes fachliches Modul erweitern, das die Anwendung einbindet; ein Typ ohne Freigabe des Moduls, das ihn deklariert, ist nicht erweiterbar (LH-FA-01 mit „Happy Path (Typerweiterung, Modul außerhalb des Frameworks)“ und „Negative (Typerweiterung, Freigabe entfällt)“, neu; Glossar) | — |
| 0.122.0 | 2026-12-23 | Entzug und Wiederholung nach unbekanntem Ausgang: Ein Entzug, der keinen Zugang erweitert und wirkungsgleich wiederholbar ist, läuft trotz der Schreibsperre sofort und gilt erst als verifiziert, wenn der ungeklärte Aufruf ihn nicht mehr zurücknehmen kann (LH-FA-62 e) mit „Boundary (Entzug nach unbekanntem Ausgang)“, neu); derselbe Auftrag wiederholt bei nachgewiesenem `CONVERGENT_SET` denselben Inhalt nach erneutem Lesen ohne Wartezeit (LH-FA-63 f) mit „Boundary (Wiederholung vor Ablauf)“, neu) | — |
| 0.123.0 | 2026-12-23 | Daten ohne Mandant: Die Installation zeichnet auf, welcher Mandant welchen Verwaltungsbereich eines Ziels belegt und ob er sich mit dem eines anderen überschneidet; die Aufzeichnung gehört wie die der belegten Zugänge keinem Mandanten (LH-FA-36 b)) | — |
| 0.124.0 | 2026-12-23 | Löschumfang bei Ressourcen einer Fachdomäne ohne IAM: Diente eine Ressource allein dem gelöschten Objekt, bleibt ihr ausstehender Entzug ausführbar, auch einer, der auf eine Freigabe wartet; ihre Kennung und die dafür nötigen Angaben bleiben, bis er verifiziert oder durch eine berechtigte Entscheidung verworfen und kein Aufruf mehr ungeklärt ist, und der offene Vorgang wird gemeldet; für die IAM-Provisionierung unverändert (LH-FA-02 mit „Boundary (Löschumfang)“, ergänzt, und „Boundary (Löschumfang, Ressource einer Fachdomäne)“, neu) | — |
| 0.125.0 | 2026-12-23 | Umfang ändert sich zwischen Prüfung und Schreibaufruf: Kann ein Connector das nicht ausschließen, gibt er es an, und an den in der Zielbindung so genannten und freigegebenen Arten von Ressourcen werden allein Entzüge ausgeführt, nach erneuter Prüfung unmittelbar vor jedem Schreibaufruf; ein danach gelesener fremder Bereich wird gemeldet (LH-FA-62 i) mit „Negative (Capability)“, ergänzt, und „Boundary (Umfang ändert sich vor dem Schreiben)“, neu) | — |
| 0.126.0 | 2026-12-23 | Entzug bei verlorener Kennung: Fehlt einem verwalteten Objekt der bei der Anlage geschriebene Wert, der allein seine Kennung trägt, oder weicht er ab, kann eine berechtigte Person einen freigegebenen Entzug für genau den gelesenen Stand bestätigen; das Objekt bleibt mehrdeutig, Löschen verlangt außerdem die Löschfreigabe durch eine andere Person, für die IAM-Provisionierung gilt es nicht (LH-FA-63 j) und „Boundary (bestätigter Entzug bei verlorener Kennung)“, neu; LH-FA-63 c), h), „Negative (mehrdeutig)“, „Negative (aktuelle Schutzfakten)“, „Negative (nicht lesbar und nicht klassifizierbar)“, „Negative (unbestimmbare Markersemantik)“ und „Out-of-Scope“ sowie LH-FA-62 f), i) und „Negative (Verwaltungsgrenze)“, ergänzt) | — |
| 0.127.0 | 2026-12-23 | Klarstellung zum bestätigten Entzug bei verlorener Kennung: Auch die Aussagen, dass vorhandene Port- und Connector-Verträge und die Signatur-Baseline unverändert bleiben, nehmen ihn aus, wie schon „Out-of-Scope“ (LH-FA-63 b) und „Negative (Portgrenze und Kundenlogik)“, ergänzt) | — |
| 0.128.0 | 2026-12-23 | Stilllegung einer Zielbindung mit ungeklärtem Schreibaufruf: Ist nicht nachgewiesen, wie lange der Aufruf noch wirken kann, gilt die sichere Fortsetzung auch dann als nachgewiesen, wenn zwei berechtigte Personen unabhängig vom Connector feststellen, dass er im Ziel nicht mehr wirken kann; die Feststellung wird auditiert (LH-FA-62 e) mit „Boundary (Feststellung bei Stilllegung)“, neu) | — |
| 0.129.0 | 2026-12-23 | Scheitern einer Verarbeitung durch eine spätere Änderung: Wird eine Angabe des auslösenden Objekts nach dem Auslöser geändert, erneut gesetzt oder entfernt und scheitert deshalb ein Schritt, hält das einen späteren Entzug einer Rolle oder Beziehung nicht auf; die Verarbeitung lässt aus, was nicht entzieht (LH-FA-50 g), ergänzt, und „Boundary (Scheitern durch spätere Änderung)“, neu) | — |
| 0.130.0 | 2026-12-24 | Verbindungen zu Zielsystemen über SSH: Transportabsicherung mit vorab hinterlegtem Schlüssel der Gegenstelle oder Zertifikat einer hinterlegten Stelle, Prüfung nicht abschaltbar, Verfahren und Anmeldung nach der Technischen Richtlinie mit ausgewiesener Abweichung je Zielsystem (LH-FA-15 e) mit „Boundary (SSH, Wechsel des Schlüssels)“, „Boundary (SSH-Abweichung)“ und „Negative (SSH)“, neu; Glossar „Transportabsicherung“); BSI TR-02102-4 in der Version 2026-01 (LH-RB-14) | — |
| 0.131.0 | 2026-12-24 | Gescheiterte Transportabsicherung: Außerhalb der IAM-Provisionierung wartet der Auftrag, wird sofort gemeldet und läuft nach der Reparatur ohne Entscheidung einer Person weiter; für die IAM-Provisionierung bleibt es beim dauerhaften Fehlerstatus (LH-FA-05 d) und „Negative (Transport)“, LH-FA-62 f) und „Boundary (Transportabsicherung)“, neu, LH-FA-15 „Negative (SSH)“) | — |
| 0.132.0 | 2026-12-24 | Kein Kreis deklarierter Ereignisse: Prozesse eines Mandanten, die einander oder sich selbst am selben Objekt über deklarierte Ereignisse ohne Ende beginnen lassen könnten, werden bei der Veröffentlichung abgewiesen; Kreise über Änderungen von Daten, Activities und Verbraucher sind nicht erfasst (LH-FA-04 „Ereignisse eines Prozesses“, ergänzt, und „Negative (Kreis deklarierter Ereignisse)“, neu) | — |
| 0.133.0 | 2026-12-24 | Warten auf eine Sperre am Ziel: Außerhalb der IAM-Provisionierung wartet der Auftrag, wenn das Ziel das rechtzeitige Ende einer zum Schreiben nötigen Sperre nicht sicherstellt oder nicht zeigt oder das Verwerfen eines liegen gebliebenen eigenen Entwurfs abweist; dauert es an, wird es gemeldet, und nach der Behebung läuft er ohne Entscheidung einer Person weiter (LH-FA-62 f), ergänzt, und „Boundary (Sperre am Ziel)“, neu) | — |
| 0.134.0 | 2026-12-25 | Ereignis im gesperrten Mandanten: Ein innerhalb der Aufbewahrungsfrist zugestelltes Ereignis eines gesperrten Mandanten wirkt für die Prozesse nach dem Aufheben der Sperre, auch nach Ablauf der Frist, und hält andere Mandanten nicht auf; festgehalten werden Typ, Art der Änderung, Kennungen, Version, Zeitpunkt und auslösende Personen, bis es verarbeitet ist (LH-FA-04, LH-FA-37 b), ergänzt, und „Boundary (Ereignis im gesperrten Mandanten)“, neu) | — |
| 0.135.0 | 2026-12-25 | Dauerhafte Speicherung im Zielsystem: Außerhalb der IAM-Provisionierung gilt eine Änderung, die ein Neustart des Zielsystems zurücknehmen kann, erst als verifiziert, wenn ihre dauerhafte Speicherung belegt ist; bis dahin wartet der Auftrag, wird gemeldet und führt eine verlorene Änderung erneut aus (LH-FA-62 f), ergänzt, und „Boundary (dauerhafte Speicherung)“, neu) | — |
| 0.136.0 | 2026-12-25 | Sperre eines Mandanten während eines Auftrags: Nach dem Sperren beginnt kein Aufruf an ein Zielsystem mehr; ein schon begonnener kann noch wirken, und was das Zielsystem darauf belegt, etwa die Kennung eines angelegten Kontos, oder dass der Ausgang ungeklärt ist, wird festgehalten (LH-FA-37 b), ergänzt, und „Boundary (Sperre während eines Auftrags)“ und „Boundary (ungeklärter Ausgang während der Sperre)“, neu) | — |
| 0.137.0 | 2026-12-25 | Einträge einer Fachdomäne zu ihren Einschränkungen: Die Fachdomäne darf sie nach der Initialisierung auswerten; bis dahin beginnt in ihr keine erweiternde Änderung, Entzüge laufen, außer in einem gesperrten Mandanten (LH-FA-09 und LH-FA-62 j), ergänzt, und „Boundary (Einträge noch nicht ausgewertet)“, neu) | — |
| 0.138.0 | 2026-12-31 | Leserecht vor dem Ändern: Über die Objektverwaltung ändert oder löscht nur, wer das Objekt lesen darf, setzt oder entfernt ein Attribut nur, wer es dort lesen darf, und Beziehungen verlangen das Leserecht an dem Objekt, von dem sie ausgehen, beim Entfernen an beiden; das Anlegen eines Objekts verlangt keines, Befehle von Prozessen sind ausgenommen (LH-FA-06 o) und „Negative (Ändern ohne Leserecht)“, neu, „Happy Path“, ergänzt) | — |
| 0.139.0 | 2027-01-01 | Verifizierte Beendigung eines externen Zugriffs: Verifiziert beendet ist er, wenn über den Enforcement Point mit ihm nachweislich nichts mehr möglich ist; beim Ziel noch laufende Vorgänge sind verbleibende Exposition, werden getrennt ausgewiesen und eskaliert und sperren neue Freigaben nicht; eine dauerhafte Zieländerung braucht ihren eigenen Wirkungsnachweis (LH-FA-61 e), ergänzt, und „Boundary (verbleibende Exposition)“, neu) | — |
| 0.140.0 | 2027-01-02 | E2E gegen Ausschnitte: Szenarien laufen gegen Ausschnitte aus denselben Bausteinen einer Komposition, und je Komposition prüft genau ein Test das Ganze mit Start, Bereitschaft, Weg über alle Bausteine und Beenden; Messungen laufen weiter gegen die ganze Komposition, jede LH-FA-Kennung behält mindestens ein Szenario und jeder Baustein seine E2E; der native Lauf führt dieselben Szenarien und den Test am Ganzen aus (LH-QA-21, LH-QA-44, LH-FA-22, Glossar „Ausschnitt“) | — |
