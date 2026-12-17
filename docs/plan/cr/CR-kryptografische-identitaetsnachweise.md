# CR — Providerneutrale kryptografische Identitätsnachweise

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.103.0  
**Vergebene Kennungen:** „Providerneutrale Verifikation und Principal-Bindung“
[LH-FA-56](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung),
„Vertrauensanker, Widerruf und Wiederanlauf“
[LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf), neue Randbedingung
[LH-RB-18](../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile), Abschnitt 4
[LH-QA-42](../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise)  
**Entscheidung des Auftraggebers (2026-12-17):** alle Vorschläge angenommen; geändert ist allein die Reihenfolge der
Annahme in §5, der Antrag zur Provisionierung kommt zuletzt. Die offenen Punkte in §6 sind nicht entschieden; wer sie
entscheidet, sagt §6.  

## 1. Ausgangssituation und Ziel

[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) spezifiziert OIDC-Access-Tokens und
die Principal-Zuordnung; [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
regelt Aussteller- und Mandantenbindung.
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) verlangt öffentliche
versionierte Portverträge. Die Build-Dateien von blf-security und blf-security-oidc zeigen keine direkte
IAM-Abhängigkeit. Der konkrete Kotlin-Code wurde noch nicht vollständig geprüft. Beantragt wird die Erweiterung um
kryptografische Identitätsnachweise für Personen, Programme und Workloads, ohne eigene CA, IdP oder Attestierungsdienst.
Die bisherige OIDC-Semantik und alle IAM-Governance-Sicherheitsgrenzen bleiben erhalten.

## 2. Beantragte Lastenheftänderungen

### Providerneutrale Verifikation und Principal-Bindung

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
  Profil geprüft. Die TLS-Verbindung terminiert die Anwendung bzw. ihr Driving Adapter, nicht der Framework-Kern,
  der nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  keinen Netzwerkdienst voraussetzt. Das Framework prüft das vom Driving Adapter gelieferte Ergebnis des Handshakes
  mit Zertifikatspfad und Nachweis des Schlüsselbesitzes und weist ein Ergebnis ohne Besitznachweis ab.
- d) Principal-Kennungen sind eindeutig innerhalb eines autorisierten Namensraums; unterschiedliche Nachweisarten oder
  Vertrauensdomänen werden nicht durch bloße Namensgleichheit zusammengeführt. Mandantenbindung und Zuordnung zur
  fachlichen Identität bleiben autoritativ;
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und
  [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) gelten auch bei
  alternativen Nachweisen. IAM-spezifische Zuordnungs- und Vier-Augen-Regeln werden nicht umgangen. Der BLF bleibt ohne
  IAM-Fachtypen verwendbar.
- e) Der Sicherheitskontext enthält verifizierte Principal-Kennung, Mandant, Nachweisprofil, Aussteller bzw.
  Vertrauensdomäne, Prüfzeitpunkt, Gültigkeitsgrenze und nachgewiesene Bindungs- bzw. Assurance-Merkmale. Nicht belegte
  Merkmale werden nicht behauptet. Externe Attestierungsnachweise werden nur bei verifizierter Herkunft, Frische und
  Bindung an die konkrete Workload bzw. ihren Schlüssel als solche ausgewiesen. Eine erfolgreiche Authentisierung allein
  ist keine Autorisierung.

- f) Die verpflichtenden Profile werden gegen die normativen Fassungen der Randbedingung
  LH-RB-18 (neu) <!-- d-check:ignore (Randbedingung entsteht erst mit der Annahme des Antrags) -->
  geprüft. OIDC-Access-Tokens behalten den bestehenden Vertrag; ID-Tokens werden nicht als Access-Tokens akzeptiert.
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
  Profil mindestens die Untergrenze nach
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i): kein RSA-Schlüssel unter 3000
  Bit, je Aussteller bzw. Vertrauensdomäne ausdrücklich und mit Begründung auf 2048 bis 4096 Bit einstellbar, nie
  darunter, mit derselben Erfassung im Bericht der Initialisierung und im Audit. Andere Verfahren sind nicht schwächer,
  als BSI TR-02102-1 nach
  [LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) empfiehlt. Kein Profil
  unterschreitet die für OIDC geltende Grenze.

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
  OIDC-Access-Token, ein JWT-SVID als alleiniger Besitznachweis, ein wiederholt eingespielter weitergeleiteter
  Aufruf und ein Ergebnis des Handshakes ohne Besitznachweis führen zur Abweisung.

**Out-of-Scope:** Eigene CA, IdP, Schlüsselgenerierung für Anwender, Zertifikatsausstellung,
Workload-Attestierungsdienst und Certificate Lifecycle Governance; Terminierung von TLS-Verbindungen und Durchführung
des Handshakes.

### Vertrauensanker, Widerruf und Wiederanlauf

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
  Initialisierung mit Restore-Angabe nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  aus der Ablage nach h); das braucht keine Authentisierung, und ist die Ablage nicht lesbar, scheitert die
  Initialisierung. Ein Nachweis, dessen Vertrauensanker oder Sperrstand danach nicht bestätigt ist, wird nicht
  angenommen; gesperrt sind damit neue Freigaben im betroffenen Bereich, nicht die Bestätigung und nicht der
  Notfallentzug nach h). Abweisungen und Widerrufe laufen sofort. Eine Freigabe durch eine Person verlangt diese
  Sperre nicht: Sie endet für einen Nachweis, sobald sein Vertrauensanker und sein Sperrstand aus der Ablage bestätigt
  sind. Ohne Restore-Angabe gilt der Restore als Neustart, und die Bestätigung nach Restore entfällt. Das Recovery
  Time Objective nach
  [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) gilt unverändert; der Abgleich
  mit der Ablage gehört zur bestätigten Konsistenzprüfung.
- d) Änderungen des Vertrauensstatus werden als gebundene Sicherheitsereignisse an die dynamische Policy übergeben.
  Diese übernimmt Entscheidungsgültigkeit, Invalidierung und Neubewertung nach den Anforderungen an die Policy
  ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)). Diese Anforderung verspricht keinen
  unmittelbaren Entzug externer Sitzungen; bestätigte technische Wirkung bleibt Aufgabe des Enforcement Points.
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
  außerhalb der wiederherzustellenden Datenhaltung nach
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); eine zweite Ablage entsteht nicht.
  Alte Generationen sind gesperrt, und bei Unsicherheit gibt es keine Freigabe. Security ist allein für
  kryptografische Vertrauensanker zuständig; Trust autorisiert Aussagen. Verifikation liefert profilgebundene
  Ergebnisse mit Evidenzreferenz, Principal, Mandant, Prüfzeit, Gültigkeit, Konfigurationsversion und Status; keine
  Rohsecrets. Authentisierung hängt nicht von der erst danach möglichen PDP-Entscheidung ab. Separat autorisierte,
  auditierte Notfallentzüge bleiben ohne gewöhnliche Policy möglich und erweitern keine Rechte. Ein Notfallentzug
  entzieht, sperrt oder beendet allein und hebt kein Verbot auf. Autorisiert ist er, wenn die freigegebene
  Vertrauenskonfiguration ihn vorsieht und ein Principal ihn auslöst, dem die Systemrolle `security-officer` nach
  [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) zugeteilt ist und der die
  Bedingung nach [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erfüllt;
  abweichend von [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) braucht er
  keine Erlaubnis der Policy. Das Auslösen ist eine entscheidende Handlung; die Selbstausschlussregeln nach
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) gelten, eine Freigabe durch
  eine zweite Person ist nicht verlangt. Der Notfallentzug ergänzt die Wege ohne Erlaubnis der Policy nach
  [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).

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

**Out-of-Scope:** Betrieb von CA, OCSP-Responder oder CRL-Verteilung, eigene Zertifikatsinventarisierung und Rotation
fremder privater Schlüssel.

### Randbedingungen und globaler Ausschluss

**Beschreibung:** Dieser Antrag ändert zwei Stellen des Lastenhefts, die Authentisierung auf OIDC bzw. auf Tokens eines
Identity Providers festlegen, und beantragt eine neue Randbedingung für die Normen der Nachweisprofile.

- a) Die Randbedingung
  [LH-RB-07](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc)
  wird ergänzt um: OIDC bleibt Pflichtprofil der Authentisierung; Keycloak bleibt kein Pflicht-IdP. Weitere
  Nachweisprofile nach
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)
  sind zulässig, solange das Verhalten der OIDC-Authentisierung unverändert bleibt. Bisheriger Wortlaut der Vorgabe:
  „Authentisierung erfolgt über OpenID Connect (OIDC); Keycloak ist kein Pflicht-IdP.“
- b) Der Out-of-Scope-Punkt „Keine eigene Anmeldung“ in Abschnitt 5 des Lastenhefts wird geändert: „Aufrufer
  authentisiert es über die Tokens eines Identity Providers außerhalb des Frameworks“ wird ersetzt durch „Aufrufer
  authentisiert es über verifizierte Identitätsnachweise eines externen Ausstellers außerhalb des Frameworks“. Das
  Framework meldet weiter niemanden an und stellt keine Nachweise aus.
- c) Neue Randbedingung
  LH-RB-18 (neu) <!-- d-check:ignore (Randbedingung entsteht erst mit der Annahme des Antrags) -->
  **Art:** technisch. **Vorgabe:** Die Prüfung der Nachweisprofile folgt den normativen Fassungen: RFC 9068 (JWT Access
  Token, soweit dieses Format verwendet wird), RFC 8725 (JWT BCP), RFC 5280 (X.509-Pfadprüfung), RFC 6960 (OCSP, soweit
  OCSP verlangt ist), RFC 8446 (TLS 1.3) sowie den SPIFFE-Spezifikationen für X.509-SVID und JWT-SVID in der bei der
  Abnahme dokumentierten Fassung.
  Anforderungen:
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
  **Nachweis:** Profilbezogene positive und negative Testvektoren je Norm mit reproduzierbaren Testnachweisen ohne
  konkretes externes Produkt.
- d) [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) gelten für die neuen Profile:
  keine personenbezogenen Zertifikatsinhalte über das Nötige hinaus in Audit und Telemetrie, BSI TR-02102-1 für die
  Verfahren und BSI TR-02102-2 für die TLS-Verbindungen der Nachweisprofile.

## 3. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Beschreibung „über OIDC-Access-Tokens“ nennt die Profile OIDC-Access-Token (Pflicht), X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID; providerneutralen Kontext erweitern; Zuordnungsschutz erhalten; Untergrenze der Schlüssellänge nach i) für alle Profile |
| [LH-RB-07](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) | OIDC bleibt Pflichtprofil, weitere Nachweisprofile zulässig, OIDC-Verhalten unverändert |
| Abschnitt 5 des Lastenhefts, Punkt „Keine eigene Anmeldung“ | „Tokens eines Identity Providers“ ersetzen durch „verifizierte Identitätsnachweise eines externen Ausstellers“ |
| LH-RB-18 (neu) | Normative Fassungen der Nachweisprofile mit Nachweis durch Testvektoren | <!-- d-check:ignore (Randbedingung entsteht erst mit der Annahme des Antrags) -->
| [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Aussteller-, Vertrauensdomänen- und Mandantenbindung für alle Profile |
| [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Öffentliche versionierte Authentisierungs- und Evidenzverträge mit TCK |
| [LH-FA-27](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) | Öffentliche API um Nachweisprofile und den providerneutralen Sicherheitskontext ergänzen |
| [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Die Ablage außerhalb der Datenhaltung führt auch den Nachweis über Vertrauens- und Sperrstände |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Audit von Vertrauensänderungen und Abweisungen ohne Secrets; Notfallentzug als Ausnahme zu i) und sein Auslösen als entscheidende Handlung nach j) |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Unabhängige Nicht-IAM-Komposition; Initialisierung mit Restore-Angabe bestätigt die Vertrauenskonfiguration aus der Ablage |
| [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | Klarstellen: Die zugelassenen Freigabeschlüssel bleiben nach dieser Anforderung verwaltet und sind keine Vertrauensanker der Identitätsnachweise |
| [LH-FA-15](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) | Konfigurationsregeln für die TLS-Verbindungen der Nachweisprofile; Grenzen für Pfadlänge, Statusabfragen und Größe der Nachweise |
| [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Verwaltung von Vertrauensankern, Ausstellern und Vertrauensdomänen als Berechtigungen; Auslösen eines Notfallentzugs an die Systemrolle `security-officer` binden, die außerhalb des Katalogs bleibt |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | Verifizierte Kontextmerkmale nutzen; keine Umgehung der IAM-Grenzen; in [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) den Notfallentzug als Weg ohne Erlaubnis der Policy nennen |
| [LH-QA-03](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) | Telemetrie ohne private Schlüssel, vollständige Tokens und Zertifikatsinhalte |
| [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Audit-Integrität und Privilegientrennung für Änderungen der Vertrauenskonfiguration |
| [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-RB-14](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) | Als betroffen nennen: Datenschutz der Zertifikatsinhalte, BSI TR-02102-1 und TR-02102-2 für die neuen Profile |
| [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-16](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) | Restore, Abhängigkeiten und Kompatibilität nachweisen |

## 4. Qualitätsanforderungen und Nachweise

| Qualität | Messmethode |
| --- | --- |
| Sicherheit | Profilbezogene positive und negative Testvektoren, Mandanten-, Replay-, Proxy- und Schlüsselbindungstests |
| Aktualität | Ablauf-, Uhrabweichungs-, Cache-, Widerrufs- und Rotationsgrenztests |
| Resilienz | Ausfall von Vertrauensquellen, Neustart, Restore und konkurrierende Konfigurationswechsel; Gegenprobe: ein nach Restore wieder angenommener entfernter Anker oder gesperrter Nachweis lässt den Nachweis fehlschlagen |
| Leistung | Verifikationslatenz und Fehlerrate je Profil, mit und ohne Cache, im Lastprofil von [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance); Entscheidungsregel: 95. Perzentil unter dem Zielwert, Fehlerrate unter der Grenze des Auftraggebers |
| Kompatibilität | Bestehende OIDC-, IAM- und Governance-Regressionstests; unabhängige BLF-Komposition und Adapter-TCK |
| Datenschutz | Prüfung von Audit, Fehlerantworten und Telemetrie auf unzulässige Nachweisinhalte; ein Payload-Scanner mit synthetischen Schlüsseln, Tokens und Zertifikatsinhalten muss wie bei [LH-QA-03](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) null Treffer ergeben |

Quantitative Latenzen, Statusalter, Uhrtoleranzen, Rotationsfenster und Lastprofile sind vor verbindlicher Abnahme
festzulegen. Keine erfundenen Zielwerte. Die Werte setzt der Auftraggeber mit einer Änderung des Lastenhefts. Bis dahin
gilt für die Leistung dasselbe wie für die Dauer nach
[LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung): In jedem Release wird in jeder
Komposition gemessen und im Release-Nachweis ausgewiesen; eine fehlende, nicht ausgeführte oder gescheiterte Messung
blockiert die Veröffentlichung, die gemessene Dauer nicht. Die verbindliche Abnahme der Zeile Leistung setzt den Wert
voraus.

## 5. Architekturfolgen und Abnahme

Die vorhandenen Security- und OIDC-Module sowie öffentlichen Ports werden wiederverwendet und kompatibel erweitert.
Konkrete Modulzuschnitte, Bibliotheken, Protokollprofile und Kotlin-Verträge folgen erst nach Code- und ADR-Review.
Keine zweite Policy-Engine, kein verpflichtender Server und keine Pflichtabhängigkeit von IAM, NET oder PAM. Der Antrag
[CR — Fachdomänenunabhängige dynamische Policy-Entscheidungen](CR-dynamische-blf-policy.md) regelt Trust-Signale,
Obligations und Neubewertung; dieser Antrag regelt die Verifikation von Identitätsnachweisen und Vertrauensankern.
Produktspezifische Adapter können unabhängig veröffentlicht werden.
Die Ergänzung von
[LH-RB-07](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
die Änderung des Out-of-Scope-Punkts „Keine eigene Anmeldung“ und die neue Randbedingung
LH-RB-18 (neu) <!-- d-check:ignore (Randbedingung entsteht erst mit der Annahme des Antrags) -->
sind Teil des Antrags. Abnahme durch TCK, reproduzierbare kryptografische Testaufbauten, Regressionstests und
Harness-Gates. Keine konkreten externen Produkte als Release-Voraussetzung.

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag und der Antrag
[CR — Fachdomänenunabhängige dynamische Policy-Entscheidungen](CR-dynamische-blf-policy.md) ändern teilweise dieselben
Anforderungen, darunter [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); der Antrag
[CR — Fachdomänenunabhängige Provisionierung](CR-fachdomaenenunabhaengige-provisionierung.md) ändert
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
und [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ebenfalls, ebenso der Antrag
[CR — Einschränkungen überdauern den Restore](CR-einschraenkungen-ueberdauern-den-restore.md). Angenommen wird zuerst
der Antrag zu den Einschränkungen nach dem Restore, danach dieser, danach der zur dynamischen Policy, zuletzt der zur
Provisionierung; der später angenommene Antrag führt die Änderungen derselben Anforderung im selben Commit zusammen.
Der Antrag [CR — Personen im Berechtigungsexport](CR-personen-im-berechtigungsexport.md) ist davon unabhängig.
Die Bindung von Ausstellern und Quellen an Mandanten nach
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) wird dabei eine Liste,
nicht zwei. Der Notfallentzug nach Widerruf h) ist ein Fall der Schutzoperation, die der Antrag zur dynamischen Policy
führt; weil dieser Antrag vor ihm angenommen wird, steht der Notfallentzug bis zu dessen Annahme allein in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).

## 6. Offene Punkte

Die Entscheidung vom 2026-12-17 lässt diese Punkte offen. Was der Auftraggeber entscheidet, wird ihm bei der Annahme
vorgelegt; was Spezifikation und ADRs entscheiden, ist so vermerkt.

- Zulässige Algorithmen innerhalb der verbindlichen Nachweisprofile und quantitative Betriebsgrenzen; die Untergrenze
  der Schlüssellänge nach Verifikation i) gilt unabhängig davon. Bei der Annahme dem Menschen vorzulegen; bis er die
  Werte setzt, gilt für die Leistung §4. **Entscheidung des Operators 2026-12-17:** Die Zahlengrenzen von
  [LH-QA-42](../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) bleiben offen, bis erste Messungen
  vorliegen; dann setzt sie ein Change Request. Bis dahin gilt die vorläufige Regel, die das Lastenheft schon trägt.
- Kompatible Portentwicklung und autoritative Vertrauenskonfiguration nach vollständigem Code-Review. Keine Vorlage:
  Das entscheiden Spezifikation und ADRs nach der Annahme (§5); wo der Nachweis über Vertrauens- und Sperrstände steht,
  entscheidet schon Widerruf h).
- Kein eigenständiges Open PKI, solange keine fachliche Certificate Lifecycle Governance benötigt wird. Entschieden mit
  diesem Antrag: Eigene CA, Zertifikatsausstellung und Certificate Lifecycle Governance stehen im Out-of-Scope.

