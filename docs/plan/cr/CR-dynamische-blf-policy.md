# CR — Fachdomänenunabhängige dynamische Policy-Entscheidungen

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.104.0  
**Vergebene Kennungen:** in Abschnitt 3 „Fachdomänenunabhängige Zugriffsentscheidung“
[LH-FA-58](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
„Vertrauenswürdige Sicherheitsinformationen und verpflichtende Auflagen“
[LH-FA-59](../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen),
„Generische Trust-Infrastruktur“ [LH-FA-60](../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur),
„Neubewertung und kontrollierte Durchsetzung“
[LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung);
„Datenhaltung, Begriffe und globaler Ausschluss“ ohne eigene Kennung, eingearbeitet in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), Abschnitt 5 und das Glossar; Abschnitt 5
[LH-QA-43](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy)  
**Entscheidung des Auftraggebers (2026-12-17):** alle Vorschläge angenommen; geändert ist allein die Reihenfolge der
Annahme in §7, der Antrag zur Provisionierung kommt zuletzt. Die offenen Punkte in §7 sind nicht entschieden; wer sie
entscheidet, sagt §7.  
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
- **Boundary:** Eine historische Entscheidung, deren Evidenz fristgerecht gelöscht ist, wird abgerufen; die Erklärung
  weist die Evidenz als gelöscht aus und erscheint nicht als vollständig.
- **Negative:** Fremder Mandant, nicht autorisierte Stellvertretung, fehlende Erlaubnis, ausdrückliches Verbot oder
  Auswertungsfehler führen zu keiner Freigabe; IAM-Sperren bleiben auch bei erlaubender generischer Regel wirksam.
- **Negative:** Zwei Eingaben stammen aus nicht sicher zusammenführbaren Ständen; es entsteht keine Freigabe. Ein
  Principal ändert ein sicherheitsrelevantes Attribut, eine Quelle oder eine Zuordnung zu eigenen Gunsten; die Änderung
  wird ohne Zustandsänderung abgewiesen und auditiert.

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
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f) wird nicht stillschweigend geändert. Was
  eine externe Entscheidung ist, bestimmt der Glossareintrag nach „Datenhaltung, Begriffe und globaler Ausschluss“ c);
  ob die interne oder die externe Semantik gilt, hängt allein davon ab, nicht von der Policy.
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

### Generische Trust-Infrastruktur

**Beschreibung:** Das BLF verwaltet vertrauenswürdige Sicherheitsinformationen produktunabhängig als Eingaben der
dynamischen Policy. Die Verifikation kryptografischer Identitätsnachweise gehört zur Authentisierung nach
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung); die Trust-Infrastruktur übernimmt
deren verifizierte Ergebnisse, nicht ungeprüfte Nachweise.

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
  folgen [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Rohdaten, Tokens und Secrets
  werden nicht in Entscheidungsprotokollen gespeichert. Leserechte, Aufbewahrung und Mandantentrennung gelten auch für
  Evidenzreferenzen.
- f) Öffentliche versionierte Ports und ein Testkit ermöglichen unabhängige Informationsadapter. Keine konkrete EDR-,
  MDM-, SIEM- oder Attestierungsimplementierung ist Release-Voraussetzung. Adapter sind Teil der Vertrauensgrenze;
  behauptete Fähigkeiten allein genügen nicht.

- g) Kryptografische Vertrauensanker werden ausschließlich in der Vertrauenskonfiguration der Authentisierung nach
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) verwaltet; die zugelassenen
  Freigabeschlüssel nach
  [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) sind davon nicht
  berührt. Quellenkonfiguration referenziert diese und autorisiert zusätzlich konkrete Aussagen. Änderungen von
  Prioritäten, Konfliktregeln, Signal- und Subjektbereichen bedürfen geschützter Freigabe; Quellen und ihre Betreiber
  dürfen sich dadurch nicht selbst zusätzliche Rechte verschaffen. Authentisierung allein autorisiert keine Aussage.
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
  Die Zusage nach [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und f), dass keine
  Zwischenspeicherung einen Entzug verzögert, gilt für jede Entscheidung des Frameworks. Ausgenommen ist allein die
  Verwendung einer ausgestellten externen Entscheidung durch den Enforcement Point für einen bereits eröffneten Zugriff,
  bis die Invalidierung bei ihm wirksam ist, spätestens bis zur Gültigkeitsgrenze nach c); die Ausnahme wird in
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und f) ausdrücklich genannt.
- c) Externe Enforcement Points werden authentisiert, autorisiert und an Mandant und Verwaltungsbereich gebunden.
  Entscheidungen sind gegen Verwechslung, Manipulation und unzulässige Wiederverwendung geschützt und an den
  vorgesehenen Zugriff gebunden. Der PEP prüft Gültigkeit und Auflagen vor Freigabe und während fortdauernder Zugriffe
  entsprechend seinem nachgewiesenen Vertrag. Bei Ausfall des PDP oder fehlendem Nachweis gibt es keine neue Freigabe;
  bestehende Freigaben enden spätestens an ihrer konservativen Gültigkeitsgrenze, sofern der PEP dafür nachweislich
  geeignet ist.
- d) Eine Neubewertung, die verweigert oder strengere Auflagen ergibt, löst die fachlich definierte Einschränkung oder
  Beendigung aus. Die Fachdomäne bestimmt die Maßnahmen; die Provisionierung nach
  [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) kann dauerhafte Zieländerungen übernehmen,
  interaktive Maßnahmen nutzen geeignete Ports. Sicherheitsentzüge werden nicht durch fehlende gewöhnliche
  Policy-Erlaubnis blockiert, soweit sie ausdrücklich als Schutzmaßnahme nach k) autorisiert sind; technische Grenzen
  bleiben bestehen.
- e) Entscheidung, angeforderte Maßnahme, technische Bestätigung und verifizierte Wirkung sind getrennte Zustände.
  Unbekannte oder teilweise Wirkung, nicht erreichbare PEPs und verbleibende Exposition werden sichtbar und eskaliert.
  Eine gesendete Nachricht oder API-Bestätigung allein beweist keinen Entzug. Keine Zusage sofortiger globaler
  Durchsetzung oder systemübergreifender Atomarität. Ein bereits begonnener Zugriff kann bis zur wirksamen Einschränkung
  fortbestehen; diese Grenze ist dokumentiert.
- f) Nach Restore werden alte Entscheidungen nicht allein aufgrund wiederhergestellter Daten erneut gültig. Aktuelle
  autoritative Policy-, Freigabe- und Sicherheitsnachweise sowie ein gegen alte Entscheidungen wirksamer
  Wiederanlaufmechanismus sind Voraussetzung für neue Freigaben. Die wiederhergestellte Datenhaltung führt auch mit der
  bei der Initialisierung angewendeten Ablage nach
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) nicht die im Verlustfenster
  entfernten Beziehungen, Attribute, Rollen und Stände eines Modells; dieser Stand ist nicht aktuell. Nach einem
  Restore, den der Betreiber bei der Initialisierung nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  angibt, stellt das Framework deshalb in keinem Mandanten eine neue externe Entscheidung mit Erlaubnis aus, bis die
  Sperre externer Freigaben für den Mandanten freigegeben ist. Freigeben darf allein ein Principal, dem im Mandanten
  die Systemrolle `security-officer` nach
  [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) zugeteilt ist, dem die Policy
  das ausdrücklich erlaubt
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i)) und der die Bedingung nach
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erfüllt; die Freigabe ist
  eine entscheidende Handlung, erfolgt im laufenden Betrieb und ist auditiert. Bis dahin werden Anfragen mit
  Verweigerung beantwortet; Invalidierungen, Entzüge und Schutzoperationen nach k) laufen sofort, und die
  Authentisierung ist nicht gesperrt. Nach der Freigabe gilt der dann wirksame Stand; eine im Verlustfenster entfernte
  Beziehung, die bis dahin nicht erneut entfernt ist, trägt danach wieder Erlaubnisse. Ein Restore ohne Angabe ist für
  das Framework ein Neustart; die Sperre greift dann nicht. Nicht auflösbare Unsicherheit sperrt neue Freigaben; offene
  Entzüge bleiben sichtbar.
  [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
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
- j) Wiederanlauf: Der autoritative Nachweis über wirksame Policy-, Vertrauens- und Sperrstände sowie
  Entscheidungsgenerationen steht in der bestehenden Ablage außerhalb der wiederherzustellenden Datenhaltung nach
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); eine zweite Ablage entsteht nicht.
  Er verhindert Rollback. Sperrstände sind hier die eigenen Quellen- und Vertrauenssperren und die invalidierten
  Entscheidungen des Frameworks; Sicherheitssperren einer Identität folgen
  [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Bestätigt wird der aktuelle Stand bei
  der Initialisierung mit Restore-Angabe nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
  das braucht keine Authentisierung und keine Entscheidung der Policy, und ist die Ablage nicht lesbar, scheitert die
  Initialisierung. Die Bestätigung aus der Ablage deckt die eigenen Stände des Frameworks; für die übrigen Daten der
  Datenhaltung gilt nach einem angegebenen Restore die Sperre externer Freigaben nach f).
  Ohne nachweislich aktuellen Stand und wirksame Sperre alter Entscheidungsgenerationen keine neuen
  betroffenen Freigaben; gesperrt werden neue Freigaben, nicht Authentisierung und nicht Schutzoperationen nach k).
  Bereits laufende externe Zugriffe werden separat ermittelt und nachverfolgt; fehlende Erreichbarkeit bleibt
  Exposition. Die Wiederherstellung setzt keine sofortige externe Wirkung voraus. Das Recovery Time Objective nach
  [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) gilt unverändert; der Abgleich
  mit der Ablage gehört zur bestätigten Konsistenzprüfung, die Ermittlung laufender externer Zugriffe nicht.
- k) Die Authentisierung und Prüfung von Quellen benötigt keine Entscheidung, die erst deren Ergebnis voraussetzt. Eng
  begrenzte, separat autorisierte und auditierte Schutzoperationen bleiben bei Ausfall gewöhnlicher Policy möglich; sie
  dürfen keine Rechte erweitern. Eine Schutzoperation schränkt Rechte, Vertrauen oder Zugriffe allein ein, sperrt oder
  beendet sie und hebt kein Verbot auf. Autorisiert ist sie, wenn die freigegebene Konfiguration des Mandanten sie als
  Schutzoperation benennt und ein Principal sie auslöst, dem die Systemrolle `security-officer` nach
  [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) zugeteilt ist und der die
  Bedingung nach [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erfüllt;
  abweichend von [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) braucht sie
  keine Erlaubnis der Policy. Das Auslösen ist eine entscheidende Handlung; die Selbstausschlussregeln nach
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) gelten, eine Freigabe durch
  eine zweite Person ist nicht verlangt. Die Schutzoperation ergänzt die Wege ohne Erlaubnis der Policy nach
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
  Dauerhafte Solländerungen nutzen die Provisionierung nach
  [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung); interaktive Sitzungs- und Entzugsoperationen sind
  keine automatisch wiederholbaren Sollobjekte. Unbekannte Wirkung wird vor erneuter nicht idempotenter Ausführung
  geklärt.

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
- **Negative:** Nach Restore ist der Nachweis in der Ablage nicht lesbar; die Initialisierung scheitert, und es entsteht
  keine Freigabe.

**Out-of-Scope:** Eigene Gateways, Firewalls, Session-Proxies, globale sofortige Entzugsgarantie, produktspezifische
Adapterimplementierungen.

### Datenhaltung, Begriffe und globaler Ausschluss

**Beschreibung:** Dieser Antrag legt fest, wo der Zustand der dynamischen Policy liegt, ergänzt den globalen Ausschluss
eines eigenen Rechtespeichers und führt einen Begriff ein.

- a) Der Zustand der dynamischen Policy — Quellenregister, Signalstände, Entscheidungsregister, Abhängigkeitsindex und
  der Stand der Ereignisverarbeitung — liegt in der Datenhaltung der Installation, die die Anwendung über die
  Persistenz-Ports bindet, je Mandant getrennt nach
  [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung). Die ausgelieferte
  Umsetzung bleibt ohne eigenen Dienst und ohne zweiten Datenbestand nach
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a). Außerhalb der Datenhaltung steht allein der
  Nachweis für den Wiederanlauf, in der bestehenden Ablage nach
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung). Das Entscheidungsregister ist kein
  Rechtespeicher: Es führt ausgestellte Entscheidungen zur Invalidierung und Nachverfolgung; keine Entscheidung wird
  aus ihm beantwortet, und Rechte entstehen weiter allein nach
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b).
- b) Der Punkt „Kein eigener Autorisierungsserver und kein eigener Rechtespeicher“ in Abschnitt 5 des Lastenhefts
  bleibt und wird ergänzt um: „Die Register der dynamischen Policy liegen in derselben Datenhaltung und sind kein
  Rechtespeicher.“ Das Konsistenzmodell der dynamischen Policy ist fest und nicht wählbar; die ausdrücklich erlaubte
  Offline-Nutzung einer Quelle (Trust-Infrastruktur h)) ist eine deklarative Regel je Pflichtinformation, keine
  Konsistenzstufe.
- c) Neuer Eintrag im Glossar (Abschnitt 6 des Lastenhefts): **Externe Entscheidung** — eine Entscheidung, die ein
  Enforcement Point außerhalb des Frameworks über den Entscheidungs-Port für einen Zugriff anfordert, den er selbst
  durchsetzt. Jede andere Entscheidung, auch über die Driving Ports des Frameworks und der IAM-Module, ist intern und
  folgt [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f). Für eine externe Entscheidung gilt ein
  berechnetes Attribut, dessen Neuberechnung aussteht, als veraltet.
- d) Eine neue Randbedingung für die Form eingehender Sicherheitsinformationen wird nicht beantragt: Formate und
  Produkte bleiben offen. [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) gelten für Evidenz,
  Erklärungen, historische Entscheidungen und Register.

## 4. Folgeänderungen bestehender Anforderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Die Ablage außerhalb der Datenhaltung führt auch den Nachweis über Policy-, Vertrauens- und Sperrstände und Entscheidungsgenerationen |
| [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | Dauerhafte, wiederaufnehmbare Ereignisverarbeitung der Neubewertung; Duplikate und Reihenfolgewechsel reaktivieren keine Erlaubnis |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Audit von Entscheidung, Invalidierung, Auflagen und Durchsetzungsnachweis; Datenschutz und Ausfallsemantik erhalten; Schutzoperation als Ausnahme zu i) und ihr Auslösen als entscheidende Handlung nach j); die Freigabe der Sperre externer Freigaben nach einem Restore als entscheidende Handlung nach j) |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Unabhängige Nutzung ohne IAM und ohne verpflichtenden Netzwerkdienst nachweisen; Initialisierung mit Restore-Angabe bestätigt den Stand aus der Ablage und setzt die Sperre externer Freigaben nach Neubewertung f) |
| [LH-FA-12](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | Kontextbedingungen, Auflagen, Simulation und Freigabe in bestehendem Katalog führen |
| [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | Deterministische Grenzen auch für Kontextbedingungen, Auflagen, Pull-Adapter und Zeitgrenzen, in jeder Komposition gleich |
| [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Generische Policy-, Kontext- und Enforcement-Verträge ergänzen; bestehende Konformität erhalten |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Authentisierte Bindung und Mandantengrenzen externer Anfragen und Quellen präzisieren |
| [LH-FA-27](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) | Öffentliche API um Entscheidungs-, Kontext- und Enforcement-Verträge ergänzen |
| [LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | Evidenz, Erklärung, historische Entscheidungen und Register ohne unnötige personenbezogene Rohdaten; pseudonymisierte Werte bleiben pseudonym |
| [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Registrieren, Ändern, Sperren und Schlüsselwechsel von Quellen als Berechtigungen; Auslösen einer Schutzoperation und Freigabe der Sperre externer Freigaben an die Systemrolle `security-officer` binden, die außerhalb des Katalogs bleibt |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | Generische Auswertung von IAM-Fachsemantik trennen; bestehende Abfragen, Ausnahmen und Sicherheitszusagen erhalten; in [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) die Datenhaltung der Register, in a) und f) die Ausnahme für ausgestellte externe Entscheidungen, in g) die Schutzoperation nennen |
| [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik), [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-QA-14](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | Deklarativität, Restore und deterministische Auswertungsgrenzen auf Erweiterung anwenden |
| [LH-QA-03](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) | Telemetrie der Erweiterung ohne Secrets, Tokens und Evidenzrohdaten |
| [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Isolation und Audit-Integrität für Quellen-, Signal- und Entscheidungsregister |
| [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) | Unabhängige BLF-Artefakte ohne Abhängigkeit von IAM, NET oder PAM berücksichtigen |
| Abschnitt 5 des Lastenhefts, Punkt „Kein eigener Autorisierungsserver und kein eigener Rechtespeicher“ | Ergänzen: Die Register der dynamischen Policy liegen in derselben Datenhaltung und sind kein Rechtespeicher |
| Abschnitt 6 des Lastenhefts (Glossar) | Neue Einträge „Externe Entscheidung“ und „Sperre externer Freigaben“ |

[LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) und
[LH-QA-16](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) gelten unverändert
auch für die neuen Artefakte; ein Änderungsauftrag entsteht daraus nicht.

## 5. Qualitätsanforderungen und Nachweise

| Qualität | Anforderung und Messmethode |
| --- | --- |
| Entscheidungslatenz | 95. Perzentil und Fehlerrate je Komposition im Lastprofil von [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance) messen; lokale und externe Komposition getrennt; Entscheidungsregel: 95. Perzentil unter dem Zielwert, Fehlerrate unter der Grenze des Auftraggebers |
| Invalidierung | Zeit von wirksamer Änderung bis Invalidierung sowie bis bestätigter und verifizierter PEP-Wirkung getrennt messen; Ausfälle und verlorene Ereignisse einschließen; Entscheidungsregel: Zeit bis zur Invalidierung im 95. Perzentil unter dem Zielwert, eine Freigabe nach verlorener Benachrichtigung über ihre Gültigkeitsgrenze hinaus lässt den Nachweis fehlschlagen |
| Aktualität | Grenzwerttests für Zeit, Uhrabweichung, Quellenalter, Cache und Ablauf; keine Freigabe mit ungültigem Pflichtnachweis |
| Sicherheit | Negativtests für Mandantengrenzen, Stellvertretung, Replay, Auflagen, manipulierte Quellen und Rechteeskalation |
| Resilienz | Fehler-, Konkurrenz-, Neustart- und Restore-Tests; kein Wiederaufleben alter Erlaubnisse; Gegenprobe: eine nach Neustart, Restore oder Reihenfolgewechsel wieder wirksame Erlaubnis lässt den Nachweis fehlschlagen |
| Audit | Entscheidung und Wirkung korrelierbar; keine Secrets oder unzulässigen Kontextwerte in Audit, Erklärung oder Telemetrie; bestehende Audit-Schutzregeln gelten; ein Payload-Scanner mit synthetischen Secrets und Kontextwerten muss wie bei [LH-QA-03](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) null Treffer ergeben |
| Auswertungsgrenzen | Kontextbedingungen und Auflagen unter dokumentierten, versionierten Grenzen für Schritte, Rekursion und Datenvolumen nach [LH-QA-14](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler); ein Fall genau auf der Grenze wird ausgewertet, einer darüber ohne Freigabe mit Fehlerkennung abgebrochen, in jeder Komposition gleich |
| Kompatibilität | Bestehende IAM-Policy- und Governance-Tests unverändert erfolgreich; unabhängige Nicht-IAM-Komposition und Adapter-TCK als Release-Nachweis |

Quantitative Zielwerte, Lastprofile, maximale Gültigkeiten, tolerierte Uhrabweichungen und Eskalationsfristen sind vor
verbindlicher Abnahme festzulegen. Messwerte werden nicht ohne Auftraggeberentscheidung erfunden. Die Werte setzt der
Auftraggeber mit einer Änderung des Lastenhefts. Bis dahin gilt für Entscheidungslatenz und Invalidierung dasselbe wie
für die Dauer nach [LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung): In jedem Release wird
in jeder Komposition gemessen und im Release-Nachweis ausgewiesen; eine fehlende, nicht ausgeführte oder gescheiterte
Messung blockiert die Veröffentlichung, die gemessene Dauer nicht. Die verbindliche Abnahme dieser beiden Zeilen setzt
den Wert voraus.

Zusätzlich werden Quellenentzug, Signalalter, verspätete Updates, Konflikte, Schlüsselwechsel und Restore mit
simulierten Quellen getestet. Die Zeit bis zur Invalidierung wird getrennt von der technischen Entzugswirkung gemessen.
Die Verifikation von Identitätsnachweisen gehört zur Authentisierung nach
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung); dieser Antrag regelt deren
Verwendung und die Verwaltung weiterer Sicherheitsinformationen.

## 6. Architektur- und Spezifikationsfolgen

Vorgeschlagen ist die Erweiterung der vorhandenen BLF-Policy-Architektur unter Wiederverwendung von Regelkatalog,
Ausdruckssprache, Sicherheitskontext, Ereignissen und Prozessen. Die generische Provisionierung bleibt eine getrennte
Fähigkeit. Konkrete Modulgrenzen, Kotlin-Verträge, Entscheidungsformat, Abhängigkeitsindex, festes Konsistenzmodell und
PEP-Protokolle sind Gegenstand nachfolgender Spezifikation und ADRs. Vor Umsetzung sind vorhandene Policy-Ports,
Implementierung, Tests und ADRs vollständig zu prüfen. Keine doppelte Policy-Engine und keine direkte Abhängigkeit von
IAM, NET oder PAM für die generische Auswertung.

## 7. Offene Punkte und Abnahme

Die Entscheidung vom 2026-12-17 lässt diese Punkte offen. Was der Auftraggeber entscheidet, wird ihm bei der Annahme
vorgelegt; was Spezifikation und ADRs entscheiden, ist so vermerkt.

- Quantitative Betriebs- und Sicherheitsgrenzen; die verpflichtenden Authentisierungsprofile stehen im Antrag
  [CR — Providerneutrale kryptografische Identitätsnachweise](CR-kryptografische-identitaetsnachweise.md). Bei der
  Annahme dem Menschen vorzulegen; bis er die Werte setzt, gilt §5. **Entscheidung des Operators 2026-12-17:** Die
  Zahlengrenzen von [LH-QA-43](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) bleiben offen,
  bis erste Messungen vorliegen; dann setzt sie ein Change Request. Bis dahin gilt die vorläufige Regel, die das
  Lastenheft schon trägt.
- Konsistenz- und Wiederanlaufvertrag für verteilte Entscheidungen, einschließlich externer Sicherungsnachweise. Den
  Wiederanlauf entscheidet dieser Antrag mit Neubewertung f) und j); keine Vorlage: Konsistenzmodell und
  PEP-Protokolle legen Spezifikation und ADRs nach der Annahme fest (§6).
- Kompatible Weiterentwicklung der vorhandenen Policy-Portverträge nach Code- und Spezifikationsreview. Keine Vorlage:
  Das entscheiden Spezifikation und ADRs nach der Annahme (§6).

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag und der Antrag
[CR — Providerneutrale kryptografische Identitätsnachweise](CR-kryptografische-identitaetsnachweise.md) ändern
teilweise dieselben Anforderungen, darunter
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); der Antrag
[CR — Fachdomänenunabhängige Provisionierung](CR-fachdomaenenunabhaengige-provisionierung.md) ändert
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
und [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ebenfalls, ebenso der Antrag
[CR — Einschränkungen überdauern den Restore](CR-einschraenkungen-ueberdauern-den-restore.md), der für
Provisionierungsaufträge eine eigene Wiederanlaufsperre mit derselben Freigabeberechtigung einführt; die Sperre
externer Freigaben nach Neubewertung f) steht für sich und gilt auch ohne ihn. Angenommen wird zuerst der Antrag zu
den Einschränkungen nach dem Restore, danach der zu den Identitätsnachweisen, danach dieser, zuletzt der zur
Provisionierung; der später angenommene Antrag führt die Änderungen derselben Anforderung im selben Commit zusammen. Der
Antrag [CR — Personen im Berechtigungsexport](CR-personen-im-berechtigungsexport.md) ist davon unabhängig. Neubewertung
d) und k) nennen deshalb die Provisionierung nach
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung); was der Antrag zur Provisionierung daran ändert,
führt er bei seiner Annahme nach.
Die Bindung von Ausstellern und Quellen an Mandanten nach
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) wird dabei eine Liste,
nicht zwei. Die Schutzoperation nach Neubewertung k) führt dieser Antrag; der Notfallentzug von Vertrauensankern und
Schlüsseln ist ein Fall davon.

Abnahme setzt die funktionalen Szenarien, Qualitätsnachweise, bestehende IAM-Regressionstests und Harness-Gates voraus.
Konkrete externe Produkte sind keine Abnahmevoraussetzung. Der CR ist angenommen (2026-12-17); das
Lastenheft führt ihn ab Version 0.104.0. Die Befunde des unabhängigen Reviews vom 2026-12-13 sind eingearbeitet.

