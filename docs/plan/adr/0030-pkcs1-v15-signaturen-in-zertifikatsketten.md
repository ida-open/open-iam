# ADR-0030: Zulassung von PKCS#1-v1.5-Signaturen in Zertifikatsketten trotz TR-02102-2 und einstellbare Zertifikatsanforderungen

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md), [ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)

**Schärft:** [`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung),
[`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[`SPEC-184`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-276`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-277`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis),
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

Entscheidungsdruck: Verlangt das System für jede Kette PSS oder ECDSA, weist es jedes Ziel ab, dessen Kette mit
PKCS#1 v1.5 signiert ist, und die Anbindung der Ziele nach
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) scheitert an Zertifikaten, die das System nicht
beeinflusst. Eine Fehlentscheidung betrifft die Echtheit der Gegenstelle: Eine zu schwache Signatur in der Kette macht
ein gefälschtes Zertifikat möglich. Die Ketten verbreiteter Ziele verwenden dieses Padding: Die Endpunkte von AWS IAM
und IAM Identity Center und von Microsoft Entra ID und Microsoft Graph liefern Ketten mit `sha256WithRSAEncryption`
(PKCS#1 v1.5) und Endzertifikate mit RSA 2048 Bit und keine ECDSA-Kette; Google bietet daneben eine ECDSA-Kette
(Handshake am 2026-11-22, Momentaufnahme,
[`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 12).

## Entscheidung

Wir wählen **eine Voreinstellung mit RSA-Endzertifikaten ab 3000 Bit nach BSI TR-02102-2 und PKCS#1 v1.5 in
Zertifikatsketten als ausgewiesener Abweichung von ihr, und zwei Einstellungen, mit denen der Anwender die
Anforderungen an das Zertifikat der Gegenstelle bewusst ändern kann, begründet und ausgewiesen**.

Die Voreinstellung verlangt für das Endzertifikat der Gegenstelle einen RSA-Schlüssel von mindestens 3000 Bit
(`TRANSPORT_TLS_RSA_MIN_BITS`) und lässt `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` in
Zertifikatsketten als bewusste, dokumentierte Abweichung von der Richtlinie zu (`TRANSPORT_TLS_CERT_PKCS1 = ALLOW`); die
Handshake-Signatur bleibt auf PSS und ECDSA beschränkt, und Signaturen mit SHA-1 oder MD5 werden nie angenommen
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 5). Der Anwender kann
beide Parameter einstellen: die Mindestlänge von 2048 bis 4096 Bit und `ALLOW` oder `DENY`, global und je Zielsystem,
der Betreiber in der Konfiguration, der Entwickler der Anwendung im Code über das Richtlinienobjekt
`TransportSecurityPolicy`; beide Wege führen zur selben Prüfung beim Start. Die Untergrenze von 2048 Bit unterschreitet
kein Weg, ein ungültiger Wert endet beim Start mit `TRANSPORT_CONFIGURATION_INVALID`, und die Zertifikatsprüfung selbst
ist nicht abschaltbar. Jede Abweichung der wirksamen Einstellung von der Voreinstellung trägt eine Begründung (ein
Verweis auf die Entscheidung, kein Freitext) und ist nie still, ob sie lockert oder verschärft: Sie erzeugt ein
Audit-Ereignis `SECURITY_POLICY_RELAXED` (der Name bleibt auch für eine Verschärfung), steht im Bericht
(`tlsDeviations`) und im Abgleich mit der Richtlinie
([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 22 und Zeile 23); sie ist eine Entscheidung des Betreibers bzw. des Entwicklers der Anwendung, kein Befehl eines
Clients zur Laufzeit
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11). Für die Signaturen
der Zugriffstokens bleibt es bei 3000 Bit ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)).

Die Voreinstellung bleibt bei 3000 Bit, auch wenn verbreitete Ziele darunter liegen: Zu AWS IAM, IAM Identity Center,
Microsoft Entra ID und Microsoft Graph baut das System in der Voreinstellung keine Verbindung auf
(`TRANSPORT_NOT_SECURED` vor dem Zielaufruf, ohne gesendete Zugangsdaten); wer ein solches Ziel anbindet, stellt für
dieses Ziel `TRANSPORT_TLS_RSA_MIN_BITS = 2048` mit Begründung ein, als konfigurierte und ausgewiesene Abweichung. Die
Betreiberanleitung trägt je ausgeliefertem Ziel `aws-iam`, `aws-identity-center`, `azure` und `google` das Fehlerbild
ohne die Abweichung und die Einstellung; `make operator-guide-check` prüft den Abschnitt
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 12,
[`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Feste Regel: PKCS#1 v1.5 mit SHA-2 in Ketten zulassen, Endzertifikat mindestens 3000 Bit (die Voreinstellung von Option D) | Eine Regel, wie bei `RS256`; kein Konfigurationsweg, der sich verstellen lässt; Ziele mit PKCS#1-v1.5-Kette und Endzertifikat ab 3000 Bit sind anbindbar | Ziele mit einem 2048-Bit-Endzertifikat sind nicht anbindbar, und der Anwender kann die Anforderung selbst bei eigener Verantwortung nicht ändern; die Abweichung beim Padding ist fest |
| B — Keine PKCS#1-v1.5-Signaturen in Ketten (Richtlinie) | Konform mit der Richtlinie; kleinere Menge angenommener Verfahren | Ziele mit PKCS#1-v1.5-Kette sind nicht anbindbar, darunter AWS und Microsoft (SPEC-267 Nr. 12) |
| C — RSA-Endzertifikate ab 2048 Bit fest zulassen | Größte Interoperabilität | Verletzt die Schlüssellänge der Richtlinie für alle Installationen; widerspricht der Mindestlänge der Tokenprüfung ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)); kein Ausweis je Installation |
| **D — Voreinstellung A (RSA ab 3000 Bit nach der Richtlinie, PKCS#1 v1.5 in Ketten als ausgewiesene Abweichung), Lockerung und Verschärfung durch den Anwender einstellbar und ausgewiesen (gewählt)** | A ist die Voreinstellung; B (`DENY`) und C (2048 Bit) sind Einstellungen des Anwenders; wer ein Ziel mit 2048-Bit-Endzertifikat anbinden muss, kann es bewusst, begrenzt auf dieses Ziel, tun; jede Abweichung ist ausgewiesen und auditiert | Mehr Konfigurationsfläche und ein Prüfpfad mehr (Konfiguration und Code); ein Konfigurationsfehler oder eine unbedachte Lockerung schwächt die Echtheitsprüfung des Ziels; die Abweichung ist je Installation verschieden und der Abgleich muss sie je Lauf ausweisen |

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
  Gegenstellen dort RSA 2048 Bit tragen
  ([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
  Zeile 26).
- Folgepflicht: Die Betreiberanleitung führt je Cloud-Ziel den Abschnitt „TLS-Mindestlänge“ (SPEC-267 Nr. 12 b)). Jede
  wirksame Abweichung steht im Bericht `tlsDeviations`, im Audit-Ereignis `SECURITY_POLICY_RELAXED`
  und im Abgleich der Richtlinie
  ([`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtest | `SEC-17` (f): Eine Zertifikatskette mit PKCS#1-v1.5-Signatur und SHA-256 wird angenommen, mit SHA-1 abgewiesen (`TRANSPORT_NOT_SECURED`); (e): Ein Endzertifikat mit RSA-Schlüssel von 2048 Bit wird bei der Voreinstellung abgewiesen; (g) bis (l): Lockerung auf 2048 Bit global und je Ziel, Verschärfung, jeweils mit Begründung, Audit-Ereignis und Eintrag in `tlsDeviations`, ungültige Werte und fehlende Begründung, `DENY`, keine Änderung zur Laufzeit ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Betreiberanleitung | Je ausgeliefertem Ziel `aws-iam`, `aws-identity-center`, `azure` und `google` der Abschnitt „TLS-Mindestlänge“ mit Fehlerbild und Abweichung ([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 12 b)) | `make operator-guide-check` |
| Bericht | `tlsDeviations` führt jede wirksame Abweichung je Zielsystem mit Begründung; eine abweichende Einstellung ohne Eintrag lässt das Gate fehlschlagen ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine neue Fassung von BSI TR-02102-2 PKCS#1-v1.5-Signaturen in Zertifikaten ausdrücklich zulässt oder ausschließt;
- die Berichte `tlsDeviations` zeigen, dass Anwender die Mindestlänge regelmäßig senken müssen und die Voreinstellung
  nicht mehr zur Verbreitung der Endzertifikate passt;
- die gelesenen Ketten der ausgelieferten Ziele ausnahmslos PSS oder ECDSA verwenden, sodass die Abweichung entfallen
  kann, oder die Endpunkte von AWS und Microsoft Endzertifikate ab 3000 Bit oder eine ECDSA-Kette liefern, sodass die
  Abweichung je Ziel entfallen kann;
- ein Angriff auf RSASSA-PKCS1-v1_5 mit SHA-2 bei Schlüsseln ab 3000 Bit bekannt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
