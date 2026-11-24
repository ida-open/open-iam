# ADR-0030: PKCS#1 v1.5 in Zertifikatsketten trotz TR-02102-2 und einstellbare Zertifikatsanforderungen

**Status:** Proposed

**Datum:** 2026-11-23

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md),
[ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)

**Schärft:** [`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung),
[`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[`SPEC-184`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-276`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-277`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-293`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-269`](../../../spec/spezifikation.md#spec-269--schema-app-aufbau-kommandos-ablauf-und-rolle),
[`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung),
[`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben),
[`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung)

## Kontext

Das System baut TLS-Verbindungen zu den Zielsystemen, zum Issuer und, wo es TLS selbst terminiert, zu seinen Aufrufern
auf. BSI TR-02102-2 (Version 2026-01) empfiehlt für die Signaturen in Zertifikaten (`signature_algorithms_cert`) die
Verfahren `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` nur bis 2025, weil sie das Padding PKCS#1 v1.5
verwenden (Tabelle 12 und der Hinweis dazu); die Dokumenthistorie der Fassung 2026-01 nennt die Einstellung der
Empfehlung von RSA-Signaturen mit diesem Padding. Die PSS- und ECDSA-Verfahren stehen bis 2032+
([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 22). Das System erzeugt die Zertifikate der Gegenstellen nicht; deren Ketten stammen von den Betreibern der Ziele
und von den Zertifizierungsstellen, die sie gewählt haben.
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a) und b)
verlangen für jede TLS-Verbindung eine Voreinstellung nach den Richtlinien, soweit eine Abweichung im Abgleich nach
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) ausgewiesen und vom Security
Owner entschieden ist, und Abweichungen von der Voreinstellung, die einstellbar, begründet, ausgewiesen und auditiert
sind und eine dokumentierte Untergrenze nicht unterschreiten.

Entscheidungsdruck: Verlangt das System für jede Kette PSS oder ECDSA, weist es jedes Ziel ab, dessen Kette mit PKCS#1
v1.5 signiert ist, und die Anbindung der Ziele nach [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung)
scheitert an Zertifikaten, die das System nicht beeinflusst. Eine Fehlentscheidung betrifft die Echtheit der
Gegenstelle: Eine zu schwache Signatur in der Kette macht ein gefälschtes Zertifikat möglich. Die Ketten verbreiteter
Ziele verwenden dieses Padding: Die Endpunkte von AWS IAM und IAM Identity Center und von Microsoft Entra ID und
Microsoft Graph liefern Ketten mit RSA-Signaturen im PKCS#1-v1.5-Padding (`sha256WithRSAEncryption` bei Amazon,
`sha384WithRSAEncryption` bei Microsoft) und Endzertifikate mit RSA 2048 Bit und keine ECDSA-Kette;
`admin.googleapis.com` sendet eine ECDSA-Kette (Handshake am 2026-11-24, Momentaufnahme, P1 unter
[`belege/0030/`](belege/0030/README.md);
[`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 12).

Dasselbe gilt für den Rückrufstatus: BSI TR-02103 Abschnitt 8.5 verlangt seine Prüfung für jedes Zertifikat im Pfad,
die JVM prüft ihn ohne eigene Einstellung nicht, und eine Gegenstelle, deren Aussteller weder OCSP noch eine Sperrliste
bereitstellt (etwa eine interne CA ohne Verteilpunkt), ist mit der Prüfung nicht erreichbar. Trifft das die
Datenhaltung, startet das Framework nicht. Dasselbe Muster zeigt der Abruf beim Issuer, wenn dessen Endpunkt ein
RSA-2048-Endzertifikat liefert (etwa Microsoft Entra ID): Beide Verbindungen gehören zu keinem Zielsystem.
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) b)
lässt Abweichungen global, je Zielsystem oder je Verbindung ohne Zielsystem zu; eine Abweichung, die nur global
einstellbar ist, lockerte für eine solche Verbindung alle übrigen Verbindungen ohne Zielsystem mit.

**Belege.** Die Angaben zu den Ketten fremder Endpunkte sind am 2026-11-24 mit einem Handshake geprüft
([`belege/0030/`](belege/0030/README.md), P1); die Richtlinien beruhen auf den Lesungen vom 2026-11-22, eine erneute
Abfrage liegt nicht vor.

| Aussage | Quelle und Stelle | Abruf bzw. gelesen am | Beleg |
|---|---|---|---|
| Die Endpunkte `iam.amazonaws.com` und `identitystore.eu-central-1.amazonaws.com` senden RSA-Ketten mit `sha256WithRSAEncryption` und Endzertifikat RSA 2048; mit auf ECDSA beschränkten Signaturverfahren scheitert der Handshake | Handshake mit OpenSSL 3.5.9 (Image mit Digest) | 2026-11-24 | P1 `run.out` |
| Die Endpunkte `graph.microsoft.com` und `login.microsoftonline.com` senden RSA-Ketten mit `sha384WithRSAEncryption` und Endzertifikat RSA 2048; mit auf ECDSA beschränkten Signaturverfahren scheitert der Handshake | dasselbe | 2026-11-24 | P1 `run.out` |
| `admin.googleapis.com` sendet eine ECDSA-Kette (`prime256v1`, `ecdsa-with-SHA256`) auch ohne Einschränkung | dasselbe | 2026-11-24 | P1 `run.out` |
| BSI TR-02102-2 „Cryptographic Mechanisms: Recommendations and Key Lengths, Part 2 – Use of Transport Layer Security (TLS)“, Version 2026-01 (Stand 27. Januar 2026), empfiehlt `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` für `signature_algorithms_cert` nur bis 2025 (Tabelle 12 und Hinweis); die Dokumenthistorie nennt die Einstellung der Empfehlung | bsi.bund.de, PDF `…/TG02102/BSI-TR-02102-2.pdf`, vollständig gelesen (Abschnitte 1 bis 4, Tabellen 2 bis 14) | 2026-11-22 | — |
| BSI TR-02103 „X.509 Zertifikate und Zertifizierungspfadvalidierung“, Version 1.0 (Stand 29.09.2020, die einzige Fassung), verlangt in Abschnitt 8.5 die Rückrufprüfung für jedes Zertifikat im Pfad; BSI TR-03116-4 (Stand 2025, 3. Juli 2025) ist für Vorhaben der Bundesregierung gelesen | bsi.bund.de, PDF; TR-02103 Kapitel 8, TR-03116-4 Kapitel 2, 6 und 7 | 2026-11-22 | — |

Die Beobachtung vom 2026-11-22, auf die die frühere Fassung dieser ADR sich stützte, ist nicht abgelegt; die Probe vom
2026-11-24 zeigt bei Microsoft `sha384WithRSAEncryption` statt `sha256WithRSAEncryption` und bei Google eine
ECDSA-Kette ohne Einschränkung.

## Entscheidung

Wir wählen **eine Voreinstellung mit RSA-Endzertifikaten ab 3000 Bit nach BSI TR-02102-2, PKCS#1 v1.5 in
Zertifikatsketten als ausgewiesener Abweichung von ihr und einer Rückrufprüfung jedes Zertifikats im Pfad, und drei
Einstellungen, mit denen der Anwender die Anforderungen an das Zertifikat der Gegenstelle bewusst ändern kann, begründet
und ausgewiesen**.

Die Voreinstellung verlangt für das Endzertifikat der Gegenstelle einen RSA-Schlüssel von mindestens 3000 Bit
(`TRANSPORT_TLS_RSA_MIN_BITS`) und lässt `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` in
Zertifikatsketten als bewusste, dokumentierte Abweichung von der Richtlinie zu (`TRANSPORT_TLS_CERT_PKCS1 = ALLOW`); die
Handshake-Signatur bleibt auf PSS und ECDSA beschränkt, und Signaturen mit SHA-1 oder MD5 werden nie angenommen
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 5). Der Rückrufstatus
jedes Zertifikats im Pfad wird geprüft (`TRANSPORT_TLS_REVOCATION_CHECK = REQUIRE`); ist er nicht ermittelbar, wird die
Verbindung nicht aufgebaut (`TRANSPORT_NOT_SECURED`,
[`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 7 a)). Der Anwender kann
die drei Parameter einstellen: die Mindestlänge von 2048 bis 4096 Bit, `ALLOW` oder `DENY` und `REQUIRE` oder `OFF`,
global, je Zielsystem und je Verbindung ohne Zielsystem; `OFF` gilt nur je Zielsystem oder je Verbindung ohne
Zielsystem, und ein globales `OFF` endet beim Start mit `TRANSPORT_CONFIGURATION_INVALID`, auch mit Begründung
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11 c) und d)). Der
Betreiber stellt sie in der Konfiguration ein, der Entwickler der Anwendung im Code über das Richtlinienobjekt
`TransportSecurityPolicy`; beide Wege führen zur selben Prüfung beim Start. Setzen beide denselben Parameter im selben
Geltungsbereich, ist das nur mit gleichem Wert und gleicher Begründung zulässig; sonst endet der Start mit
`TRANSPORT_CONFIGURATION_INVALID` (Nr. 11 b)).
Jede Verbindung ohne Zielsystem trägt einen festen Namen (`persistence` für die Datenhaltung einschließlich der
Schema-App, `broker`, `workflow-engine`, `otlp`, `oidc-issuer`, `rest-inbound`); für eine Verbindung gilt die
Einstellung ihres Namens bzw. ihres Zielsystems vor der globalen und die globale vor der Voreinstellung, und ein
unbekannter Name endet beim Start mit `TRANSPORT_CONFIGURATION_INVALID`
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11 c)). Die Untergrenze
von 2048 Bit unterschreitet kein Weg, und die übrige Zertifikatsprüfung (Pfad, Gültigkeit, Key Usage, Servername) ist
nicht abschaltbar, auch nicht mit `OFF`. Jede Abweichung der wirksamen Einstellung von der Voreinstellung trägt eine
Begründung (ein Verweis auf die Entscheidung, 1 bis 128 Zeichen, kein Freitext); ein ungültiger Wert und eine Abweichung
ohne gültige Begründung enden beim Start mit `TRANSPORT_CONFIGURATION_INVALID`, in jedem Geltungsbereich gleich. Jede
Abweichung ist nie still, ob sie lockert oder verschärft: Sie erzeugt je Geltungsbereich ein Audit-Ereignis
`SECURITY_POLICY_RELAXED` (der Name bleibt auch für eine Verschärfung), steht im Bericht (`tlsDeviations`) und im
Abgleich mit der Richtlinie
([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 22, Zeile 23 und Zeile 26); sie ist eine Entscheidung des Betreibers bzw. des Entwicklers der Anwendung, kein
Befehl eines Clients zur Laufzeit
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11). Für die
Signaturen der Zugriffstokens bleibt es bei 3000 Bit ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)).

Die Voreinstellung bleibt bei 3000 Bit, auch wenn verbreitete Ziele darunter liegen: Zu AWS IAM, IAM Identity Center,
Microsoft Entra ID und Microsoft Graph baut das System in der Voreinstellung keine Verbindung auf
(`TRANSPORT_NOT_SECURED` vor dem Zielaufruf, ohne gesendete Zugangsdaten); wer ein solches Ziel anbindet, stellt für
dieses Ziel `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung ein, als konfigurierte und ausgewiesene Abweichung. Die
Betreiberanleitung trägt je ausgeliefertem Ziel `aws-iam`, `aws-identity-center`, `azure` und `google` das Fehlerbild
ohne die Abweichung und die Einstellung; `make operator-guide-check` prüft den Abschnitt
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 12,
[`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung)). Ist ein solcher Endpunkt
der OIDC-Issuer, gilt die Lockerung nur für die Verbindung `oidc-issuer`; die übrigen Verbindungen und die Ziele
behalten 3000, und die Betreiberanleitung nennt das im Abschnitt „OIDC-Issuer mit RSA-2048-Endzertifikat“
(Nr. 12 c)).

Die Rückrufprüfung bleibt auch dort in der Voreinstellung, wo die Gegenstelle keinen Rückrufstatus bereitstellt. Für die
Datenhaltung von `blf-persistence-jdbc` endet dann der Start des Frameworks mit `TRANSPORT_NOT_SECURED` ohne
Schreibzugriff, ein Lauf der Schema-App vor jeder Änderung mit Exit 2 und demselben Code als Ursache. Abhilfe ist die
Abweichung `TRANSPORT_TLS_REVOCATION_CHECK = OFF` mit Begründung für die betroffene Verbindung (für die Datenhaltung
`persistence`, in der Konfiguration der Anwendung für das Framework und in der eigenen Konfiguration der Schema-App
für deren Lauf; für ein Ziel dessen Connector-Konfiguration); die übrigen Verbindungen prüfen weiter. Die
Betreiberanleitung nennt Fehlerbild und Abweichung im Abschnitt „Rückrufprüfung“, und `make operator-guide-check`
prüft ihn
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 7 a),
[`SPEC-293`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).

Die Schema-App baut nur die Verbindung `persistence` auf und liest ihre Einstellung nur aus ihrer eigenen
Konfiguration (die globalen Schlüssel und `transport.tls.connections.<Name>`, von denen nur `persistence` wirkt; ein
Richtlinienobjekt im Code führt sie nicht). Sie prüft die Einstellung wie der Start des Frameworks, auch auf einen
unbekannten Namen, bevor sie die Verbindung aufbaut; ein Fehler beendet den Lauf mit Exit 2 vor jedem
Datenbankzugriff, mit `TRANSPORT_CONFIGURATION_INVALID` als Ursache im Bericht. Jeder Lauf, der die Verbindung aufbaut
(`plan`, `migrate`, `rollback` und `approve`), erfasst eine wirksame Abweichung selbst: je Einstellung ein
Audit-Ereignis `SECURITY_POLICY_RELAXED` mit dem Akteur `schema-app` und ein Eintrag in `tlsDeviations` seines
Berichts. Kein Lauf mit wirksamer Abweichung endet, ohne dass ihre Ereignisse geschrieben sind, außer mit Exit 2
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11 i)):

1. Besteht die Audit-Tabelle des Grundschemas, schreibt der Lauf die Ereignisse in einer eigenen Transaktion
   unmittelbar nach dem Aufbau der Verbindung und vor jedem anderen Schreibzugriff, auch wenn er danach abgewiesen
   wird.
2. Fehlt sie, schreibt `migrate` die Ereignisse in der Transaktion des ersten Skripts nach dessen Anweisungen, die die
   Tabelle anlegen: Skript und Ereignisse werden gemeinsam festgeschrieben oder keines von beiden. Die Schema-App
   übergibt sie dem Runner dafür als `firstScriptWrite`
   ([`SPEC-281`](../../../spec/spezifikation.md#spec-281--port-schemamigrationrunner-und-vertragsprüfung) Nr. 1,
   `RUNNER-05`).
3. Fehlt sie und ist der Lauf `plan`, `rollback` oder `approve`, oder endet ein `migrate`, ohne dass die Transaktion
   des ersten Skripts festgeschrieben ist, endet der Lauf mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE`
   ([`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)),
   ohne Ereignis und vor jedem Schreibzugriff bzw. ohne die Anweisungen des ersten Skripts.

Damit ist auch eine Abweichung auditiert, die nur in der Konfiguration der Schema-App steht und eine Verbindung mit
DDL-Rechten lockert, auch bei der Erstinstallation.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Feste Regel: PKCS#1 v1.5 mit SHA-2 in Ketten zulassen, Endzertifikat mindestens 3000 Bit (die Voreinstellung von Option D) | Eine Regel, wie bei `RS256`; kein Konfigurationsweg, der sich verstellen lässt; Ziele mit PKCS#1-v1.5-Kette und Endzertifikat ab 3000 Bit sind anbindbar | Ziele mit einem 2048-Bit-Endzertifikat sind nicht anbindbar, und der Anwender kann die Anforderung selbst bei eigener Verantwortung nicht ändern; die Abweichung beim Padding ist fest |
| B — Keine PKCS#1-v1.5-Signaturen in Ketten (Richtlinie) | Konform mit der Richtlinie; kleinere Menge angenommener Verfahren | Ziele mit PKCS#1-v1.5-Kette sind nicht anbindbar, darunter AWS und Microsoft (SPEC-267 Nr. 12) |
| C — RSA-Endzertifikate ab 2048 Bit fest zulassen | Größte Interoperabilität | Verletzt die Schlüssellänge der Richtlinie für alle Installationen; widerspricht der Mindestlänge der Tokenprüfung ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)); kein Ausweis je Installation |
| **D — Voreinstellung A (RSA ab 3000 Bit nach der Richtlinie, PKCS#1 v1.5 in Ketten als ausgewiesene Abweichung), Lockerung und Verschärfung durch den Anwender einstellbar und ausgewiesen (gewählt)** | A ist die Voreinstellung; B (`DENY`) und C (2048 Bit) sind Einstellungen des Anwenders; wer ein Ziel mit 2048-Bit-Endzertifikat anbinden muss, kann es bewusst, begrenzt auf dieses Ziel, tun; jede Abweichung ist ausgewiesen und auditiert | Mehr Konfigurationsfläche und ein Prüfpfad mehr (Konfiguration und Code); ein Konfigurationsfehler oder eine unbedachte Lockerung schwächt die Echtheitsprüfung des Ziels; die Abweichung ist je Installation verschieden und der Abgleich muss sie je Lauf ausweisen |

Teilentscheidung: Wie wird der Rückrufstatus geprüft?

| Option | Pro | Contra |
|---|---|---|
| A — Rückrufprüfung fest, nicht abschaltbar | Konform mit TR-02103 Abschnitt 8.5 in jeder Installation; kein Konfigurationsweg, der sich verstellen lässt | Eine Gegenstelle ohne OCSP und Sperrliste ist nie erreichbar; trifft es die Datenhaltung, startet das Framework nie, und der Anwender kann auch bei eigener Verantwortung nichts tun |
| B — Voreinstellung der Plattform (die JVM prüft den Rückrufstatus nicht) | Keine eigene Logik; jede Gegenstelle mit gültiger Kette ist erreichbar | Ein widerrufenes Zertifikat wird angenommen; die Abweichung von der Richtlinie gälte still in jeder Installation |
| C — Prüfen mit Rückfall: ist der Status nicht ermittelbar, trotzdem verbinden | Widerrufene Zertifikate werden erkannt, wenn der Status erreichbar ist; keine Gegenstelle fällt aus | Wer den Weg zum OCSP-Responder und zur Sperrliste sperrt, schaltet die Prüfung ab; die Abweichung entsteht im Lauf, nicht durch eine Entscheidung, und ist weder begründet noch auditiert |
| **D — Prüfung in der Voreinstellung (`REQUIRE`), Abschalten (`OFF`) nur als begründete, auditierte und ausgewiesene Abweichung je Zielsystem oder je Verbindung ohne Zielsystem, nie global (gewählt)** | Die Voreinstellung folgt der Richtlinie; eine Gegenstelle ohne Rückrufstatus ist bewusst anbindbar, begrenzt auf ihre Verbindung; kein einzelner Eintrag schaltet die Prüfung für alle Verbindungen ab; die übrige Zertifikatsprüfung bleibt; jede Abweichung steht in Audit, Bericht und Abgleich | Ein Parameter mehr; mit `OFF` wird ein widerrufenes Zertifikat der Gegenstelle angenommen; wer mehrere Gegenstellen ohne Rückrufstatus anbindet, setzt `OFF` für jede einzeln |
| E — Wie D, `OFF` aber auch global | Eine Einstellung genügt, wenn viele Gegenstellen keinen Rückrufstatus bereitstellen; dieselbe Form wie die übrigen Parameter | Ein einziger begründeter Eintrag schaltet die Rückrufprüfung für jede Verbindung ab, auch für `persistence` und `oidc-issuer` und für jedes später angebundene Ziel; jede Verbindung, die die Prüfung behalten soll, muss `REQUIRE` ausdrücklich setzen |

Teilentscheidung: Wo gilt eine Abweichung?

| Option | Pro | Contra |
|---|---|---|
| A — Nur global | Eine Einstellung, kleinste Konfigurationsfläche | Jede Abweichung gilt für alle Verbindungen; wer ein Ziel mit 2048-Bit-Endzertifikat anbindet, lockert auch Datenhaltung und Issuer |
| B — Global und je Zielsystem; die Verbindungen ohne Zielsystem nur global | Die Ziele lassen sich einzeln lockern; keine Namen für Verbindungen | Eine Abweichung nur für die Datenhaltung oder nur für den Issuer gibt es nicht: Sie wird global gesetzt, lockert Broker, Workflow-Engine, OTLP und die übrigen Verbindungen ohne Zielsystem mit, und jedes Ziel muss sie ausdrücklich überschreiben |
| C — Je Endpunkt (Rechnername und Port), frei konfigurierbar | Feinste Begrenzung, auch innerhalb eines Ziels | Die Zuordnung hängt an Adressen, die sich mit der Umgebung ändern; ein Tippfehler trifft keinen Endpunkt und bleibt unbemerkt; Audit und Bericht hätten keinen stabilen Geltungsbereich |
| **D — Global, je Zielsystem und je Verbindung ohne Zielsystem unter festem Namen; für eine Verbindung gilt die Einstellung ihres Zielsystems bzw. ihres Namens vor der globalen (gewählt)** | Jede Verbindung lässt sich einzeln lockern, ohne die übrigen mitzulockern; feste Namen ergeben stabile Geltungsbereiche in Audit und Bericht; ein unbekannter Name verhindert den Start | Sechs Namen, die der Betreiber kennen muss; eine Einstellung für eine Verbindung, die der Prozess nicht aufbaut, wirkt nicht; eine neue Verbindung ohne Zielsystem braucht einen neuen Namen |

Teilentscheidung: Was gilt, wenn Konfiguration und Richtlinienobjekt denselben Parameter im selben Geltungsbereich
setzen?

| Option | Pro | Contra |
|---|---|---|
| A — Die Konfiguration gilt vor dem Richtlinienobjekt | Der Betreiber hat das letzte Wort, ohne Release der Anwendung | Eine Verschärfung des Entwicklers lässt sich still aufheben; welcher Wert und welche Begründung gelten, zeigt erst das Audit |
| B — Das Richtlinienobjekt gilt vor der Konfiguration | Der Entwickler legt fest, was die Anwendung braucht | Eine Einstellung des Betreibers wirkt nicht, ohne dass der Start es meldet; ändern lässt sie sich nur mit einem Release |
| **C — Gleicher Wert und gleiche Begründung sind zulässig, verschiedene Werte oder Begründungen brechen den Start mit `TRANSPORT_CONFIGURATION_INVALID` ab (gewählt)** | Keine stille Wahl zwischen zwei Quellen (fail-closed); die Begründung in Audit und Bericht ist eindeutig; dieselbe Angabe an beiden Stellen bleibt erlaubt | Ein Widerspruch verhindert den Start, bis eine Seite angepasst ist; der Betreiber muss die Einstellungen im Code kennen |
| D — Beide gelten, die strengere setzt sich durch | Die wirksame Einstellung ist nie lockerer als eine der beiden | Welche Begründung gilt, bleibt offen; eine bewusste Lockerung einer Seite wirkt still nicht, und „strenger“ ist für eine Mischung aus Mindestlänge, Padding und Rückrufprüfung je Parameter verschieden |

Teilentscheidung: Wie auditiert ein Lauf der Schema-App eine wirksame Abweichung auf einer Datenbank, deren
Audit-Tabelle noch fehlt (Erstinstallation)?

| Option | Pro | Contra |
|---|---|---|
| **A — `migrate` schreibt die Ereignisse in der Transaktion des ersten Skripts nach dessen Anweisungen (`firstScriptWrite` des Ports), jeder andere Lauf endet mit Exit 2 und `TRANSPORT_DEVIATION_NOT_AUDITABLE` (gewählt)** | Kein Lauf mit gelockerter Verbindung endet ohne geschriebenes Ereignis, außer mit Exit 2; die Erstinstallation ist auch mit einer Abweichung möglich, etwa ohne Rückrufstatus der Datenbank; Skript und Ereignis gelingen gemeinsam oder keines; das Framework erzeugt kein eigenes DDL | Der Port bekommt einen Parameter und `RUNNER-05` eine Ausnahme; jeder Runner muss Anweisungen der Schema-App in der Transaktion des ersten Skripts ausführen können; `plan` auf der leeren Datenbank mit Abweichung endet mit Exit 2 |
| B — Jeder Lauf auf einer Datenbank ohne Audit-Tabelle endet mit wirksamer Abweichung mit Exit 2, auch `migrate` | Keine Änderung am Port; einfache Regel | Die Erstinstallation ist mit einer Abweichung unmöglich: Fehlt der Datenbank der Rückrufstatus, gibt es keinen Weg, das Grundschema anzulegen, ohne die Abweichung vorher still zu entfernen |
| C — `migrate` schreibt die Ereignisse in einer eigenen Transaktion nach dem ersten Skript | Keine Ausnahme in `RUNNER-05`; der Runner bleibt frei von Anweisungen der Schema-App | Zwischen dem festgeschriebenen ersten Skript und dem Ereignis liegt ein Fenster: Bricht der Lauf dort ab, hat eine gelockerte Verbindung DDL ausgeführt, ohne dass ein Ereignis steht |
| D — Die Ereignisse nur in Bericht und Log, ohne Audit-Ereignis | Kein Schreibzugriff nötig, keine Änderung am Port | Die Abweichung steht nicht im Audit; Bericht und Log ersetzen es nicht ([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) b) verlangt eine auditierte Abweichung) |
| E — Die Schema-App legt die Audit-Tabelle vor dem ersten Skript mit eigenem DDL an | Das Ereignis steht immer vor jedem anderen Schreibzugriff | Das Framework erzeugte eigenes DDL außerhalb der erzeugten, geprüften Skripte und des Manifests; Struktur und Verlauf wichen vom ersten Skript ab |

## Konsequenzen

- Positiv: Die Voreinstellung ist konform (RSA-Endzertifikate ab 3000 Bit) bzw. eine ausgewiesene Abweichung (PKCS#1
  v1.5 in Ketten); der Anwender kann ein Ziel mit 2048-Bit-Endzertifikat anbinden, ohne das Projekt ändern zu müssen.
- Negativ: Die Verantwortung für eine Lockerung liegt beim Anwender: Ein Endzertifikat mit 2048 Bit liegt unter der
  Empfehlung der Richtlinie, und der Anwender entscheidet, ob das Ziel das rechtfertigt. Das System behauptet für die
  gelockerte Einstellung keine Konformität; die Abgleichszeilen nennen die Voreinstellung als konform und die Abweichung
  als durch den Anwender konfigurierbar und ausgewiesen.
- Negativ: Die Verbindungsfähigkeit zu Zielen mit 2048-Bit-Endzertifikat hängt von dieser Entscheidung des Anwenders ab;
  ohne sie wird ein solches Ziel unter der Voreinstellung abgewiesen. Das trifft heute die Cloud-Ziele von AWS und
  Microsoft, und ebenso den Abruf von Discovery-Dokument und JWKS eines Issuers mit einem solchen Endzertifikat. Für die
  Schlüssellänge der Zugriffstokens selbst gibt es keine Einstellung
  ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)).
- Negativ: Das Padding PKCS#1 v1.5 bleibt in der Voreinstellung in Zertifikatsketten zugelassen, obwohl die Richtlinie
  es nicht mehr empfiehlt. Die Pfadvalidierung ist konform zu BSI TR-02103; die Schlüssellängen der Zwischen- und
  Wurzelzertifikate misst das System nicht, und das ist eine ausgewiesene Abweichung, weil die Ketten verbreiteter
  Gegenstellen dort RSA 2048 Bit tragen; ausgewiesen ist sie in Zeile 26 von
  [`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1).
- Negativ: Mit `TRANSPORT_TLS_REVOCATION_CHECK = OFF` nimmt das System ein widerrufenes Zertifikat der Gegenstelle an;
  die Verantwortung liegt beim Anwender, der die Abweichung begründet. Ohne sie ist eine Gegenstelle ohne Rückrufstatus
  nicht erreichbar, und für die Datenhaltung verweigert das Framework den Start. Die Abweichung für die Datenhaltung
  gilt nur für `persistence`, nicht für die übrigen Verbindungen (SPEC-267 Nr. 11 c)); im Framework wirkt sie aus der
  Konfiguration der Anwendung, im Lauf der Schema-App nur aus deren eigener Konfiguration (Nr. 11 i)). Steht sie nur
  in der Konfiguration der Anwendung, endet jeder Lauf der Schema-App weiter mit Exit 2 und `TRANSPORT_NOT_SECURED`.
- Negativ: Der Betreiber muss die Namen der Verbindungen ohne Zielsystem kennen; ein unbekannter Name verhindert den
  Start (`TRANSPORT_CONFIGURATION_INVALID`), eine Einstellung für eine nicht aufgebaute Verbindung wirkt nicht. Ein
  globales `OFF` und ein Widerspruch zwischen Konfiguration und Richtlinienobjekt verhindern den Start ebenso.
- Negativ: Eine Abweichung der Verbindung `persistence` steht in der Konfiguration der Anwendung und in der der
  Schema-App; jeder Lauf der Schema-App schreibt für sie ein eigenes Audit-Ereignis, auch `plan` und ein abgewiesener
  Lauf. Auf einer Datenbank ohne Audit-Tabelle ist nur der `migrate` mit gültiger Berechtigung möglich, der den
  Anfangsstand anlegt; `plan`, `rollback` und `approve` enden dort mit einer wirksamen Abweichung mit Exit 2.
- Negativ: Der Port `SchemaMigrationRunner` trägt mit `firstScriptWrite` Anweisungen der Schema-App in die Transaktion
  des ersten Skripts; `RUNNER-05` hat dafür eine Ausnahme, und jeder Runner muss sie bestehen. Ob der Runner der
  Referenzbestückung das kann, ist nicht belegt
  ([ADR-0032](0032-austauschbarer-runner-der-schema-skripte.md)).
- Folgepflicht: Die Betreiberanleitung führt je Cloud-Ziel den Abschnitt „TLS-Mindestlänge“ (SPEC-267 Nr. 12 b)) und
  die Abschnitte „Rückrufprüfung“ und „OIDC-Issuer mit RSA-2048-Endzertifikat“ (Nr. 7 a), Nr. 12 c)). Jede
  wirksame Abweichung steht im Bericht `tlsDeviations`, im Audit-Ereignis `SECURITY_POLICY_RELAXED`
  und im Abgleich der Richtlinie
  ([`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtest | `SEC-17` (f): Eine Zertifikatskette mit PKCS#1-v1.5-Signatur und SHA-256 wird angenommen, mit SHA-1 abgewiesen (`TRANSPORT_NOT_SECURED`); (e): Ein Endzertifikat mit RSA-Schlüssel von 2048 Bit wird bei der Voreinstellung abgewiesen; (g) bis (l): Lockerung auf 2048 Bit global und je Ziel, Verschärfung, jeweils mit Begründung, Audit-Ereignis und Eintrag in `tlsDeviations`, ungültige Werte und fehlende Begründung, `DENY`, keine Änderung zur Laufzeit, dazu in (i) ein unbekannter Name einer Verbindung und in (l) ein globales `OFF` auch mit Begründung, (i) und (l) auch in der Konfiguration eines Laufs der Schema-App (Exit 2 vor jedem Datenbankzugriff); (m) und (n): widerrufene Zertifikate und nicht erreichbarer Rückrufstatus abgewiesen; (r): `OFF` mit Begründung nur für ein Ziel, die übrige Prüfung gilt weiter; (s) bis (u): Abweichung nur für `persistence` bzw. `oidc-issuer`, im Lauf der Schema-App mit Audit-Ereignis des Akteurs `schema-app` und Eintrag in `tlsDeviations` seines Berichts, auch bei `plan` und einem abgewiesenen Lauf, auf einer Datenbank ohne Audit-Tabelle Exit 2 mit `TRANSPORT_DEVIATION_NOT_AUDITABLE` für `plan`, einen abgewiesenen `migrate` und ein gescheitertes erstes Skript und das Ereignis in der Transaktion des ersten Skripts für den `migrate` des Anfangsstands, und Rangfolge Verbindung vor global; (v): derselbe Parameter in Konfiguration und Richtlinienobjekt mit gleichem und mit verschiedenem Wert bzw. verschiedener Begründung ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Betreiberanleitung | Je ausgeliefertem Ziel `aws-iam`, `aws-identity-center`, `azure` und `google` der Abschnitt „TLS-Mindestlänge“ mit Fehlerbild und Abweichung, dazu die Abschnitte „Rückrufprüfung“ und „OIDC-Issuer mit RSA-2048-Endzertifikat“ ([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 7 a), Nr. 12 b) und c)) | `make operator-guide-check` |
| Bericht | `tlsDeviations` führt jede wirksame Abweichung je Geltungsbereich (global, Zielsystem, Verbindung ohne Zielsystem) mit Begründung; eine abweichende Einstellung ohne Eintrag lässt das Gate fehlschlagen ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine neue Fassung von BSI TR-02102-2 PKCS#1-v1.5-Signaturen in Zertifikaten ausdrücklich zulässt oder ausschließt;
- die Berichte `tlsDeviations` zeigen, dass Anwender die Mindestlänge regelmäßig senken müssen und die Voreinstellung
  nicht mehr zur Verbreitung der Endzertifikate passt;
- die gelesenen Ketten der ausgelieferten Ziele ausnahmslos PSS oder ECDSA verwenden, sodass die Abweichung entfallen
  kann, oder die Endpunkte von AWS und Microsoft Endzertifikate ab 3000 Bit oder eine ECDSA-Kette liefern, sodass die
  Abweichung je Ziel entfallen kann;
- ein Angriff auf RSASSA-PKCS1-v1_5 mit SHA-2 bei Schlüsseln ab 3000 Bit bekannt wird;
- die Berichte `tlsDeviations` zeigen, dass Anwender die Rückrufprüfung regelmäßig abschalten, oder `OFF` für so
  viele Ziele einzeln setzen, dass ein globales `OFF` verlangt wird;
- Betreiber eine Einstellung des Richtlinienobjekts ohne Release der Anwendung ändern müssen, sodass der Startabbruch
  bei verschiedenen Werten den Betrieb blockiert;
- eine Verbindung ohne Zielsystem hinzukommt, die keinem der festen Namen entspricht, oder Anwender eine Abweichung für
  einzelne Endpunkte innerhalb eines Ziels verlangen;
- ein Runner, auch der der Referenzbestückung, den Fall `RUNNER-05` mit `firstScriptWrite` nicht besteht: dann die
  Teilentscheidung zum Audit auf einer Datenbank ohne Audit-Tabelle erneut bewerten.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
