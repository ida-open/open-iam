# CR — Providerneutrale kryptografische Identitätsnachweise

**Projekt:** ida-open/open-iam  
**Status:** Vorgeschlagen  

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
  Profil geprüft.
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

**Akzeptanzkriterien:**

- **Happy Path:** Eine Nicht-IAM-Komposition authentisiert gültige Nachweise jedes vorgesehenen Profils und stellt den
  korrekten Sicherheitskontext bereit; eine IAM-Komposition verwendet weiterhin die bestehende Principal-Zuordnung.
- **Boundary:** Ein gültiger Nachweis erreicht seine Ablaufgrenze; ab dieser Grenze ist er nicht mehr akzeptabel. Ein
  Bearer-Nachweis bleibt als solcher gekennzeichnet. Gleichnamige Subjekte verschiedener Vertrauensdomänen bleiben
  getrennt.
- **Negative:** Falscher Aussteller, falsche Audience soweit erforderlich, ungültiger Pfad, falscher Verwendungszweck,
  fremder Mandant, gefälschter Proxy-Header oder fehlender erforderlicher Besitznachweis führen zur Abweisung. Eine
  nicht belegte Attestierung wird nicht als verifiziert ausgegeben.

**Out-of-Scope:** Eigene CA, IdP, Schlüsselgenerierung für Anwender, Zertifikatsausstellung,
Workload-Attestierungsdienst und Certificate Lifecycle Governance.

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
  Vertrauenskonfiguration einschließlich Sperrständen vor neuen Freigaben zu bestätigen; andernfalls keine neue
  Authentisierung im betroffenen Bereich.
- d) Änderungen des Vertrauensstatus werden als gebundene Sicherheitsereignisse an die dynamische Policy übergeben.
  Diese übernimmt Entscheidungsgültigkeit, Invalidierung und Neubewertung gemäß begleitendem PDP-CR. Der Security-CR
  verspricht keinen unmittelbaren Entzug externer Sitzungen; bestätigte technische Wirkung bleibt Aufgabe des
  Enforcement Points.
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
- h) Security verwendet den gemeinsamen Wiederanlaufvertrag des PDP-CR (unabhängiger autoritativer Stand, Sperre alter
  Generationen, keine Freigabe bei Unsicherheit). Security ist allein für kryptografische Vertrauensanker zuständig;
  Trust autorisiert Aussagen. Verifikation liefert profilgebundene Ergebnisse mit Evidenzreferenz, Principal, Mandant,
  Prüfzeit, Gültigkeit, Konfigurationsversion und Status; keine Rohsecrets. Authentisierung hängt nicht von der erst
  danach möglichen PDP-Entscheidung ab. Separat autorisierte, auditierte Notfallentzüge bleiben ohne gewöhnliche Policy
  möglich und erweitern keine Rechte.

**Akzeptanzkriterien:**

- **Happy Path:** Ein autorisierter Ankerwechsel akzeptiert neue gültige Nachweise; ein bestätigter Widerruf erzeugt ein
  korrelierbares Sicherheitsereignis und verhindert neue Authentisierung mit dem betroffenen Nachweis.
- **Boundary:** Ein Überlappungsfenster endet, eine Statusinformation läuft ab oder eine Quelle ist zeitweise nicht
  erreichbar; die dokumentierten Grenzen werden eingehalten, ohne Gültigkeit stillschweigend zu verlängern.
- **Negative:** Ein manipulierter Statusnachweis, unbekannter erforderlicher Widerrufsstatus, ein entfernter
  Vertrauensanker oder ein Restore mit älterem Sperrstand führt zu keiner neuen Freigabe im betroffenen Bereich.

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
  Token, soweit dieses Format verwendet wird), RFC 8725 (JWT BCP), RFC 5280 (X.509-Pfadprüfung), RFC 8446 (TLS 1.3)
  sowie den SPIFFE-Spezifikationen für X.509-SVID und JWT-SVID in der bei der Abnahme dokumentierten Fassung.
  Anforderungen:
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
  **Nachweis:** Profilbezogene positive und negative Testvektoren je Norm mit reproduzierbaren Testnachweisen ohne
  konkretes externes Produkt.

## 3. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Beschreibung „über OIDC-Access-Tokens“ nennt die Profile OIDC-Access-Token (Pflicht), X.509 mit mTLS, SPIFFE X.509-SVID und JWT-SVID; providerneutralen Kontext erweitern; Zuordnungsschutz erhalten |
| [LH-RB-07](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) | OIDC bleibt Pflichtprofil, weitere Nachweisprofile zulässig, OIDC-Verhalten unverändert |
| Abschnitt 5 des Lastenhefts, Punkt „Keine eigene Anmeldung“ | „Tokens eines Identity Providers“ ersetzen durch „verifizierte Identitätsnachweise eines externen Ausstellers“ |
| LH-RB-18 (neu) | Normative Fassungen der Nachweisprofile mit Nachweis durch Testvektoren | <!-- d-check:ignore (Randbedingung entsteht erst mit der Annahme des Antrags) -->
| [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | Aussteller-, Vertrauensdomänen- und Mandantenbindung für alle Profile |
| [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Öffentliche versionierte Authentisierungs- und Evidenzverträge mit TCK |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Audit von Vertrauensänderungen und Abweisungen ohne Secrets |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Unabhängige Nicht-IAM-Komposition |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | Verifizierte Kontextmerkmale nutzen; keine Umgehung der IAM-Grenzen |
| [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-16](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) | Restore, Abhängigkeiten und Kompatibilität nachweisen |

## 4. Qualitätsanforderungen und Nachweise

| Qualität | Messmethode |
| --- | --- |
| Sicherheit | Profilbezogene positive und negative Testvektoren, Mandanten-, Replay-, Proxy- und Schlüsselbindungstests |
| Aktualität | Ablauf-, Uhrabweichungs-, Cache-, Widerrufs- und Rotationsgrenztests |
| Resilienz | Ausfall von Vertrauensquellen, Neustart, Restore und konkurrierende Konfigurationswechsel |
| Leistung | Verifikationslatenz und Fehlerrate je Profil, mit und ohne Cache, unter dokumentiertem Lastprofil |
| Kompatibilität | Bestehende OIDC-, IAM- und Governance-Regressionstests; unabhängige BLF-Komposition und Adapter-TCK |
| Datenschutz | Prüfung von Audit, Fehlerantworten und Telemetrie auf unzulässige Nachweisinhalte |

Quantitative Latenzen, Statusalter, Uhrtoleranzen, Rotationsfenster und Lastprofile sind vor verbindlicher Abnahme
festzulegen. Keine erfundenen Zielwerte.

## 5. Architekturfolgen und Abnahme

Die vorhandenen Security- und OIDC-Module sowie öffentlichen Ports werden wiederverwendet und kompatibel erweitert.
Konkrete Modulzuschnitte, Bibliotheken, Protokollprofile und Kotlin-Verträge folgen erst nach Code- und ADR-Review.
Keine zweite Policy-Engine, kein verpflichtender Server und keine Pflichtabhängigkeit von IAM, NET oder PAM. Der
begleitende PDP-CR verantwortet Trust-Signale, Obligations und Neubewertung; dieser CR verantwortet die Verifikation von
Identitätsnachweisen und Vertrauensankern. Produktspezifische Adapter können unabhängig veröffentlicht werden.
Die Ergänzung von
[LH-RB-07](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
die Änderung des Out-of-Scope-Punkts „Keine eigene Anmeldung“ und die neue Randbedingung
LH-RB-18 (neu) <!-- d-check:ignore (Randbedingung entsteht erst mit der Annahme des Antrags) -->
sind Teil des Antrags. Abnahme durch TCK, reproduzierbare kryptografische Testaufbauten, Regressionstests und
Harness-Gates. Keine konkreten externen Produkte als Release-Voraussetzung.

## 6. Offene Entscheidungen

- Zulässige Algorithmen innerhalb der verbindlichen Nachweisprofile und quantitative Betriebsgrenzen.
- Kompatible Portentwicklung und autoritative Vertrauenskonfiguration nach vollständigem Code-Review.
- Kein eigenständiges Open PKI, solange keine fachliche Certificate Lifecycle Governance benötigt wird.

