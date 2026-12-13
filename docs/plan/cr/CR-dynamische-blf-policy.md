# CR — Fachdomänenunabhängige dynamische Policy-Entscheidungen

**Projekt:** ida-open/open-iam  
**Status:** Vorgeschlagen  
**Änderungsart:** Funktionale Erweiterung und Generalisierung des BLF  

## 1. Ausgangssituation

[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
[LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) spezifizieren bereits RBAC, ReBAC, ABAC,
Aufrufbedingungen, Deny-by-default, Vorrang ausdrücklicher Verbote, versionierte Modelle und erklärbare Entscheidungen.
[LH-FA-12](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und
[LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) regeln Katalog und
Freigabe. Die Gradle-Modulstruktur enthält `blf-policy`, `blf-security`, `blf-rules`, `blf-catalog` und `blf-process`.
Diese Grundlage soll für dynamische externe Zugriffe nutzbar werden. Die bisherige Spezifikation garantiert insbesondere
keine laufende Neubewertung externer Sitzungen, keine generischen verpflichtenden Auflagen und keine umfassende
Aktualitätssemantik externer Signale. Die Bestandsaufnahme betrifft Anforderungen und Modulstruktur, nicht einen
vollständigen Implementierungsnachweis.

## 2. Ziel und Abgrenzung

Das BLF stellt einen optional einbettbaren, fachdomänenunabhängigen PDP bereit. Open IAM behält sämtliche bisherigen
Autorisierungs- und Governance-Zusagen. Open NET und Open PAM sind motivierende Anwendungsfälle, keine Liefer- oder
Abnahmevoraussetzungen. Kein zweiter Regelinterpreter, kein obligatorischer Server, keine eigene Authentisierung, kein
eigener Netzwerk- oder Sitzungs-Enforcement-Point, kein eigenes EDR/SIEM und keine neue Provisionierungsengine. Der CR
setzt keine Auslagerung des BLF oder ein Repository open-pdp voraus.

## 3. Beantragte Lastenheftänderungen

### Fachdomänenunabhängige Zugriffsentscheidung

**Beschreibung:** Das Framework bewertet deklarativ konkrete Zugriffe auf typisierte interne oder externe Ressourcen
unabhängig von IAM-Fachtypen.

- a) Die Anwendung definiert Subjekt-, Ressourcen- und Aktionstypen sowie fachliche Sicherheitsgrenzen. Die generische
  Auswertung setzt keine IAM-Identität, Rolle oder einen IAM-Lebenszyklus voraus. IAM-spezifische zwingende Prüfungen
  bleiben in der IAM-Komposition nicht umgehbar; die bestehenden Policy-Verträge und Ausnahmen werden nicht
  abgeschwächt.
- b) Jede Anfrage ist an Mandant, authentisierten Aufrufer, autorisiertes Subjekt, Ressource, Aktion und relevanten
  Kontext gebunden. Stellvertretende Entscheidungen erfordern eine ausdrücklich autorisierte, nachgewiesene Bindung.
  Simulationen und Auskünfte über abwesende Subjekte sind keine ausführbaren Erlaubnisse;
  [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f) und g) bleiben gültig.
- c) Rollen, Beziehungen und Attribute sowie Aufrufbedingungen werden deklarativ ausgewertet. Fehlende Erlaubnis,
  zutreffendes Verbot, nicht auswertbare Policy oder überschrittene Auswertungsgrenze führen zu keiner Freigabe.
  Fachliche zwingende Grenzen können nicht durch Kundenregeln aufgehoben werden.
  [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) gilt auch für neue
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
  Selbstausschluss und die ausdrücklich begrenzten Ausnahmen nach
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Keine externe Erlaubnis ersetzt diese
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
- **Negative:** Fremder Mandant, nicht autorisierte Stellvertretung, fehlende Erlaubnis, ausdrückliches Verbot oder
  Auswertungsfehler führen zu keiner Freigabe; IAM-Sperren bleiben auch bei erlaubender generischer Regel wirksam.

**Out-of-Scope:** Definition fachlicher Rollen und Ressourcen durch den BLF; Anmeldung von Benutzern; Ersatz bestehender
IAM-Governance.

### Vertrauenswürdige Sicherheitsinformationen und verpflichtende Auflagen

**Beschreibung:** Entscheidungen berücksichtigen externe Sicherheitsinformationen mit überprüfbarer Herkunft und
zeitlicher Gültigkeit und können verbindliche Auflagen enthalten.

- a) Quellen werden autorisiert und mandantenbezogen gebunden. Sicherheitsinformationen tragen Typ, Herkunft,
  Subjekt-/Ressourcenbindung, Beobachtungszeit und Gültigkeitsgrenze. Die Anwendung legt zulässige Quellen und
  Aktualitätsgrenzen deklarativ fest. Aufruferbehauptungen gelten nicht ohne nachgewiesene Herkunft als
  vertrauenswürdig. Integrität, Zeitbasis, Wiederholungsschutz und Zuordnung werden geprüft.
- b) Fehlende, veraltete, nicht vertrauenswürdige, widersprüchliche oder nicht verfügbare Informationen werden
  unterscheidbar behandelt. Für erforderliche Informationen führt ein solcher Zustand zu keiner Erlaubnis. Die
  konservative Semantik fehlender Werte nach [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c)
  bleibt erhalten. Ein alter berechneter Wert darf bei externen Entscheidungen nicht über seine nachgewiesene
  Aktualitätsgrenze hinaus als gültiger Sicherheitsnachweis dienen; die bestehende interne Semantik nach
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f) wird nicht stillschweigend geändert.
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
- **Negative:** Gefälschter MFA-Status, falsche Bindung, veralteter Nachweis, Ausfall einer erforderlichen Quelle oder
  nicht unterstützte Pflichtauflage führen zu keiner Zugriffsfreigabe.

**Out-of-Scope:** Eigene Geräteprüfung, Risikoerkennungsprodukte, Festlegung konkreter Sicherheitsprodukte oder
fachlicher Auflagentypen.

### Generische Trust-Infrastruktur

**Beschreibung:** Das BLF verwaltet vertrauenswürdige Sicherheitsinformationen produktunabhängig als Eingaben der
dynamischen Policy. Die Verifikation kryptografischer Identitätsnachweise ist Gegenstand des begleitenden Security-CR;
die Trust-Infrastruktur übernimmt deren verifizierte Ergebnisse, nicht ungeprüfte Nachweise.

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
  Externe aktuelle Evidenz und wirksame Sperrstände sind vor Freigabe erforderlich. Rohdaten, Tokens und Secrets werden
  nicht in Entscheidungsprotokollen gespeichert. Leserechte, Aufbewahrung und Mandantentrennung gelten auch für
  Evidenzreferenzen.
- f) Öffentliche versionierte Ports und ein Testkit ermöglichen unabhängige Informationsadapter. Keine konkrete EDR-,
  MDM-, SIEM- oder Attestierungsimplementierung ist Release-Voraussetzung. Adapter sind Teil der Vertrauensgrenze;
  behauptete Fähigkeiten allein genügen nicht.

- g) Kryptografische Vertrauensanker werden ausschließlich durch den gemeinsamen Security-Vertrag verwaltet;
  Quellenkonfiguration referenziert diese und autorisiert zusätzlich konkrete Aussagen. Änderungen von Prioritäten,
  Konfliktregeln, Signal- und Subjektbereichen bedürfen geschützter Freigabe; Quellen und ihre Betreiber dürfen sich
  dadurch nicht selbst zusätzliche Rechte verschaffen. Authentisierung allein autorisiert keine Aussage.
- h) Bekannte relevante Änderungen einer Eingabe invalidieren sicherheitsrelevante Ableitungen sofort im autoritativen
  Stand; bis zur sicheren Neuberechnung begründen sie keine neue externe Erlaubnis. Dies erweitert nicht stillschweigend
  die interne IAM-Semantik nach [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f). Eine
  vorübergehend unerreichbare Quelle lässt bereits verifizierte Aussagen nur bis zur ursprünglichen Grenze und nur bei
  ausdrücklich erlaubter Offline-Nutzung gelten; eine erforderliche Live-Prüfung scheitert. Bestätigter Vertrauensentzug
  invalidiert unabhängig von Restgültigkeit. Wiederzulassung erfordert frische Evidenz und autorisierte Freigabe.

**Akzeptanzkriterien:**

- **Happy Path:** Ein autorisierter Push- und ein Pull-Adapter liefern gebundene aktuelle Signale; eine deklarative
  Policy kombiniert sie nachvollziehbar und begrenzt die Entscheidung auf die früheste Gültigkeitsgrenze.
- **Boundary:** Ein Signal trifft verspätet ein oder wird erneut gelesen; seine Gültigkeit verlängert sich nicht. Bei
  Quellenentzug werden auch laufende Entscheidungen invalidiert. Bei verlorenem Ereignis greift die Fristprüfung.
- **Negative:** Fremder Mandant, nicht autorisierter Signaltyp, manipulierte Bindung, Replay, ungelöster Konflikt oder
  wiederhergestellte widerrufene Evidenz führen zu keiner Freigabe. Ein günstiger Risikowert hebt eine fehlende
  Pflichtinformation nicht auf.

**Out-of-Scope:** Eigene Geräteverwaltung, EDR, SIEM, Attestierungsdienst, Risikoakzeptanz- und Ausnahme-Governance als
eigenständige Fachdomäne.

### Neubewertung und kontrollierte Durchsetzung

**Beschreibung:** Das Framework unterstützt zeitlich begrenzte externe Entscheidungen, deren Invalidierung und
Neubewertung sowie nachvollziehbare Durchsetzungsnachweise.

- a) Für fortdauernde Zugriffe werden Entscheidung, Zugriffskorrelation, relevante Abhängigkeiten, Gültigkeit und
  zuständiger Enforcement Point nachvollziehbar geführt. Änderungen relevanter Policies, Berechtigungen und
  Sicherheitsinformationen lösen Invalidierung bzw. Neubewertung aus. Auch neue Verbote und zuvor nicht zutreffende
  Regeln werden berücksichtigt; eine bloße Liste der ursprünglich erlaubenden Regeln genügt nicht. Bei unvollständiger
  Abhängigkeitsanalyse wird konservativ ein größerer Bereich invalidiert.
- b) Ereignisse werden dauerhaft und wiederaufnehmbar verarbeitet. Duplikate, Reihenfolgewechsel, verlorene
  Benachrichtigungen und Neustarts dürfen keine ältere Erlaubnis reaktivieren. Fristbasierte Neubewertung und begrenzte
  Gültigkeit sichern gegen ausgebliebene Ereignisse ab. Neue Entscheidungen verwenden den wirksamen Stand gemäß
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f); keine Cache-Verlängerung entzogener Rechte.
- c) Externe Enforcement Points werden authentisiert, autorisiert und an Mandant und Verwaltungsbereich gebunden.
  Entscheidungen sind gegen Verwechslung, Manipulation und unzulässige Wiederverwendung geschützt und an den
  vorgesehenen Zugriff gebunden. Der PEP prüft Gültigkeit und Auflagen vor Freigabe und während fortdauernder Zugriffe
  entsprechend seinem nachgewiesenen Vertrag. Bei Ausfall des PDP oder fehlendem Nachweis gibt es keine neue Freigabe;
  bestehende Freigaben enden spätestens an ihrer konservativen Gültigkeitsgrenze, sofern der PEP dafür nachweislich
  geeignet ist.
- d) Eine Neubewertung, die verweigert oder strengere Auflagen ergibt, löst die fachlich definierte Einschränkung oder
  Beendigung aus. Die Fachdomäne bestimmt die Maßnahmen; generische Provisionierung kann dauerhafte Zieländerungen
  übernehmen, interaktive Maßnahmen nutzen geeignete Ports. Sicherheitsentzüge werden nicht durch fehlende gewöhnliche
  Policy-Erlaubnis blockiert, soweit sie ausdrücklich als Schutzmaßnahme autorisiert sind; technische Grenzen bleiben
  bestehen.
- e) Entscheidung, angeforderte Maßnahme, technische Bestätigung und verifizierte Wirkung sind getrennte Zustände.
  Unbekannte oder teilweise Wirkung, nicht erreichbare PEPs und verbleibende Exposition werden sichtbar und eskaliert.
  Eine gesendete Nachricht oder API-Bestätigung allein beweist keinen Entzug. Keine Zusage sofortiger globaler
  Durchsetzung oder systemübergreifender Atomarität. Ein bereits begonnener Zugriff kann bis zur wirksamen Einschränkung
  fortbestehen; diese Grenze ist dokumentiert.
- f) Nach Restore werden alte Entscheidungen nicht allein aufgrund wiederhergestellter Daten erneut gültig. Aktuelle
  autoritative Policy-, Freigabe- und Sicherheitsnachweise sowie ein gegen alte Entscheidungen wirksamer
  Wiederanlaufmechanismus sind Voraussetzung für neue Freigaben. Nicht auflösbare Unsicherheit sperrt neue Freigaben;
  offene Entzüge bleiben sichtbar. [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
  ist einzubeziehen.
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
- j) Gemeinsamer Wiederanlaufvertrag mit Security: Ein außerhalb der zurückgesetzten Datenhaltung geführter
  autoritativer Nachweis über wirksame Policy-, Vertrauens- und Sperrstände sowie Entscheidungsgenerationen verhindert
  Rollback. Ohne nachweislich aktuellen Stand und wirksame Sperre alter Entscheidungsgenerationen keine neuen
  betroffenen Freigaben. Bereits laufende externe Zugriffe werden separat ermittelt und nachverfolgt; fehlende
  Erreichbarkeit bleibt Exposition. Die Wiederherstellung setzt keine sofortige externe Wirkung voraus.
- k) Die Authentisierung und Prüfung von Quellen benötigt keine Entscheidung, die erst deren Ergebnis voraussetzt. Eng
  begrenzte, separat autorisierte und auditierte Schutzoperationen bleiben bei Ausfall gewöhnlicher Policy möglich; sie
  dürfen keine Rechte erweitern. Dauerhafte Solländerungen nutzen den generischen Provisionierungsvertrag; interaktive
  Sitzungs- und Entzugsoperationen sind keine automatisch wiederholbaren Sollobjekte. Unbekannte Wirkung wird vor
  erneuter nicht idempotenter Ausführung geklärt.

**Akzeptanzkriterien:**

- **Happy Path:** Ein simulierter PEP fordert eine Entscheidung an, erzwingt die Auflagen und meldet den Nachweis. Eine
  spätere Sperre löst Neubewertung und verifizierten Entzug aus.
- **Boundary:** Ein neues Verbot betrifft einen laufenden Zugriff, obwohl es in der ursprünglichen Erklärung nicht
  vorkam; der Zugriff wird invalidiert. Bei verlorener Nachricht endet die Freigabe spätestens an der nachgewiesenen
  Gültigkeitsgrenze.
- **Boundary:** Zwei Instanzen verarbeiten Ereignisse in anderer Reihenfolge; eine ältere Erlaubnis ersetzt keine neuere
  Invalidierung. Bei strengeren Auflagen erfolgt keine unveränderte Fortsetzung.
- **Negative:** Ein PEP kann Aufzeichnung oder Ablauf nicht erzwingen; keine Freigabe. Ein Entzug scheitert oder bleibt
  ungewiss; kein verifizierter Erfolg, verbleibende Exposition wird gemeldet.
- **Negative:** Eine Entscheidung wird für andere Ressource, Aktion, Mandant oder Zugriff wiederverwendet; sie wird
  abgewiesen. Nach Restore wird eine alte Erlaubnis nicht reaktiviert.

**Out-of-Scope:** Eigene Gateways, Firewalls, Session-Proxies, globale sofortige Entzugsgarantie, produktspezifische
Adapterimplementierungen.

## 4. Folgeänderungen bestehender Anforderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Audit von Entscheidung, Invalidierung, Auflagen und Durchsetzungsnachweis; Datenschutz und Ausfallsemantik erhalten |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Unabhängige Nutzung ohne IAM und ohne verpflichtenden Netzwerkdienst nachweisen |
| [LH-FA-12](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | Kontextbedingungen, Auflagen, Simulation und Freigabe in bestehendem Katalog führen |
| [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Generische Policy-, Kontext- und Enforcement-Verträge ergänzen; bestehende Konformität erhalten |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Authentisierte Bindung und Mandantengrenzen externer Anfragen und Quellen präzisieren |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | Generische Auswertung von IAM-Fachsemantik trennen; bestehende Abfragen, Ausnahmen und Sicherheitszusagen erhalten |
| [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik), [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-QA-14](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | Deklarativität, Restore und deterministische Auswertungsgrenzen auf Erweiterung anwenden |
| [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases), [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-16](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) | Unabhängige BLF-Artefakte, Kompatibilität und Release-Nachweise berücksichtigen |

## 5. Qualitätsanforderungen und Nachweise

| Qualität | Anforderung und Messmethode |
| --- | --- |
| Entscheidungslatenz | Perzentile und Fehlerrate unter dokumentiertem Lastprofil messen; lokale und externe Komposition getrennt |
| Invalidierung | Zeit von wirksamer Änderung bis Invalidierung sowie bis bestätigter und verifizierter PEP-Wirkung getrennt messen; Ausfälle und verlorene Ereignisse einschließen |
| Aktualität | Grenzwerttests für Zeit, Uhrabweichung, Quellenalter, Cache und Ablauf; keine Freigabe mit ungültigem Pflichtnachweis |
| Sicherheit | Negativtests für Mandantengrenzen, Stellvertretung, Replay, Auflagen, manipulierte Quellen und Rechteeskalation |
| Resilienz | Fehler-, Konkurrenz-, Neustart- und Restore-Tests; kein Wiederaufleben alter Erlaubnisse |
| Audit | Entscheidung und Wirkung korrelierbar; keine Secrets oder unzulässigen Kontextwerte in Audit, Erklärung oder Telemetrie; bestehende Audit-Schutzregeln gelten |
| Kompatibilität | Bestehende IAM-Policy- und Governance-Tests unverändert erfolgreich; unabhängige Nicht-IAM-Komposition und Adapter-TCK als Release-Nachweis |

Quantitative Zielwerte, Lastprofile, maximale Gültigkeiten, tolerierte Uhrabweichungen und Eskalationsfristen sind vor
verbindlicher Abnahme festzulegen. Messwerte werden nicht ohne Auftraggeberentscheidung erfunden.

Zusätzlich werden Quellenentzug, Signalalter, verspätete Updates, Konflikte, Schlüsselwechsel und Restore mit
simulierten Quellen getestet. Die Zeit bis zur Invalidierung wird getrennt von der technischen Entzugswirkung gemessen.
Der begleitende Security-CR definiert die Verifikation von Identitätsnachweisen; dieser CR definiert deren Verwendung
und die Verwaltung weiterer Sicherheitsinformationen.

## 6. Architektur- und Spezifikationsfolgen

Vorgeschlagen ist die Erweiterung der vorhandenen BLF-Policy-Architektur unter Wiederverwendung von Regelkatalog,
Ausdruckssprache, Sicherheitskontext, Ereignissen und Prozessen. Die generische Provisionierung bleibt eine getrennte
Fähigkeit. Konkrete Modulgrenzen, Kotlin-Verträge, Entscheidungsformat, Abhängigkeitsindex, Konsistenzmodell und
PEP-Protokolle sind Gegenstand nachfolgender Spezifikation und ADRs. Vor Umsetzung sind vorhandene Policy-Ports,
Implementierung, Tests und ADRs vollständig zu prüfen. Keine doppelte Policy-Engine und keine direkte Abhängigkeit von
IAM, NET oder PAM für die generische Auswertung.

## 7. Offene Entscheidungen und Abnahme

- Quantitative Betriebs- und Sicherheitsgrenzen; die verpflichtenden Authentisierungsprofile stehen im Security-CR.
- Konsistenz- und Wiederanlaufvertrag für verteilte Entscheidungen, einschließlich externer Sicherungsnachweise.
- Kompatible Weiterentwicklung der vorhandenen Policy-Portverträge nach Code- und Spezifikationsreview.

Abnahme setzt die funktionalen Szenarien, Qualitätsnachweise, bestehende IAM-Regressionstests und Harness-Gates voraus.
Konkrete externe Produkte sind keine Abnahmevoraussetzung. Der CR ist ein Vorschlag; weder Lastenheft noch Repository
wurden geändert. Ein unabhängiges Review steht aus.

