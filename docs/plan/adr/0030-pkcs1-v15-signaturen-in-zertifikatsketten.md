# ADR-0030: Zulassung von PKCS#1-v1.5-Signaturen in Zertifikatsketten trotz TR-02102-2 und einstellbare Zertifikatsanforderungen

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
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
[`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben)

## Kontext

Das System baut TLS-Verbindungen zu den Zielsystemen, zum Issuer und, wo es TLS selbst terminiert, zu seinen Aufrufern
auf. BSI TR-02102-2 (Version 2026-01) empfiehlt für die Signaturen in Zertifikaten (`signature_algorithms_cert`) die
Verfahren `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` nur bis 2025, weil sie das Padding PKCS#1 v1.5
verwenden (Tabelle 12 und der Hinweis dazu); die Dokumenthistorie der Fassung 2026-01 nennt die Einstellung der
Empfehlung von RSA-Signaturen mit diesem Padding. Die PSS- und ECDSA-Verfahren stehen bis 2032+
([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 22). Das System erzeugt die Zertifikate der Gegenstellen nicht; deren Ketten stammen von den Betreibern der Ziele
und von den Zertifizierungsstellen, die sie gewählt haben.
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) verlangt, dass eine
Abweichung von der Richtlinie ausgewiesen und entschieden ist.

Entscheidungsdruck: Verlangt das System für jede Kette PSS oder ECDSA, weist es jedes Ziel ab, dessen Kette mit
PKCS#1 v1.5 signiert ist, und die Anbindung der Ziele nach
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) scheitert an Zertifikaten, die das System nicht
beeinflusst. Eine Fehlentscheidung betrifft die Echtheit der Gegenstelle: Eine zu schwache Signatur in der Kette macht
ein gefälschtes Zertifikat möglich. Ob die Ketten der Zielsysteme dieses Padding tatsächlich verwenden, ist gegen die
Zielsysteme zu prüfen und hier nicht belegt.

## Entscheidung

Wir wählen **eine Voreinstellung nach BSI TR-02102-2 und zwei Einstellungen, mit denen der Anwender die Anforderungen an
das Zertifikat der Gegenstelle bewusst ändern kann, begründet und ausgewiesen**.

Die Voreinstellung verlangt für das Endzertifikat der Gegenstelle einen RSA-Schlüssel von mindestens 3000 Bit
(`TRANSPORT_TLS_RSA_MIN_BITS`) und lässt `rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` in
Zertifikatsketten als bewusste, dokumentierte Abweichung von der Richtlinie zu (`TRANSPORT_TLS_CERT_PKCS1 = ALLOW`); die
Handshake-Signatur bleibt auf PSS und ECDSA beschränkt, und Signaturen mit SHA-1 oder MD5 werden nie angenommen
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 5). Der Anwender kann
beide Parameter einstellen: die Mindestlänge von 2048 bis 4096 Bit und `ALLOW` oder `DENY`, global und je Zielsystem,
der Betreiber in der Konfiguration, der Entwickler der Anwendung im Code über das Richtlinienobjekt
`TransportSecurityPolicy`; beide Wege führen zur selben Prüfung beim Start. Die Untergrenze von 2048 Bit unterschreitet
kein Weg, ein ungültiger Wert endet beim Start mit `TRANSPORT_CONFIGURATION_INVALID`, und die Zertifikatsprüfung selbst
ist nicht abschaltbar. Eine Einstellung, die weniger streng ist als die Voreinstellung, ist nie still: Sie erzeugt ein
Audit-Ereignis `SECURITY_POLICY_RELAXED`, steht im Bericht (`tlsDeviations`) und im Abgleich mit der Richtlinie
([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 22 und Zeile 23); sie ist eine Entscheidung des Betreibers bzw. des Entwicklers der Anwendung, kein Befehl eines
Clients zur Laufzeit
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 11). Für die Signaturen
der Zugriffstokens bleibt es bei 3000 Bit ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Feste Regel: PKCS#1 v1.5 mit SHA-2 in Ketten zulassen, Endzertifikat mindestens 3000 Bit (die frühere Entscheidung; jetzt die Voreinstellung) | Eine Regel, wie bei `RS256`; kein Konfigurationsweg, der sich verstellen lässt; Ziele mit PKCS#1-v1.5-Kette und Endzertifikat ab 3000 Bit sind anbindbar | Ziele mit einem 2048-Bit-Endzertifikat sind nicht anbindbar, und der Anwender kann die Anforderung selbst bei eigener Verantwortung nicht ändern; die Abweichung beim Padding ist fest |
| B — Keine PKCS#1-v1.5-Signaturen in Ketten (Richtlinie) | Konform mit der Richtlinie; kleinere Menge angenommener Verfahren | Ziele mit PKCS#1-v1.5-Kette sind nicht anbindbar (nicht belegt, ob die Zielsysteme es verwenden) |
| C — RSA-Endzertifikate ab 2048 Bit fest zulassen | Größte Interoperabilität | Verletzt die Schlüssellänge der Richtlinie für alle Installationen; widerspricht der Mindestlänge der Tokenprüfung ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)); kein Ausweis je Installation |
| **D — Voreinstellung nach der Richtlinie, Lockerung und Verschärfung durch den Anwender einstellbar und ausgewiesen (gewählt)** | A ist die Voreinstellung; B (`DENY`) und C (2048 Bit) sind Einstellungen des Anwenders; wer ein Ziel mit 2048-Bit-Endzertifikat anbinden muss, kann es bewusst, begrenzt auf dieses Ziel, tun; jede Abweichung ist ausgewiesen und auditiert | Mehr Konfigurationsfläche und ein Prüfpfad mehr (Konfiguration und Code); ein Konfigurationsfehler oder eine unbedachte Lockerung schwächt die Echtheitsprüfung des Ziels; die Abweichung ist je Installation verschieden und der Abgleich muss sie je Lauf ausweisen |

## Konsequenzen

- Positiv: Die Voreinstellung ist konform (RSA-Endzertifikate ab 3000 Bit) bzw. eine ausgewiesene Abweichung (PKCS#1
  v1.5 in Ketten); der Anwender kann ein Ziel mit 2048-Bit-Endzertifikat anbinden, ohne das Projekt ändern zu müssen.
- Negativ: Die Verantwortung für eine Lockerung liegt beim Anwender: Ein Endzertifikat mit 2048 Bit liegt unter der
  Empfehlung der Richtlinie, und der Anwender entscheidet, ob das Ziel das rechtfertigt. Das System behauptet für die
  gelockerte Einstellung keine Konformität; die Abgleichszeilen nennen die Voreinstellung als konform und die Abweichung
  als durch den Anwender konfigurierbar und ausgewiesen.
- Negativ: Die Verbindungsfähigkeit zu Zielen mit 2048-Bit-Endzertifikat hängt von dieser Entscheidung des Anwenders ab;
  ohne sie wird ein solches Ziel unter der Voreinstellung abgewiesen. Dieselbe Folge trifft die Tokenprüfung, für die es
  keine Einstellung gibt ([ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md)).
- Negativ: Das Padding PKCS#1 v1.5 bleibt in der Voreinstellung in Zertifikatsketten zugelassen, obwohl die Richtlinie
  es nicht mehr empfiehlt; die Schlüssellängen der Zwischen- und Wurzelzertifikate und die Pfadvalidierung sind nicht
  gegen die Richtlinie gemessen (TR-02103 nicht gelesen,
  [`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
  Zeile 26).
- Folgepflicht: Jede wirksame Abweichung steht im Bericht `tlsDeviations`, im Audit-Ereignis `SECURITY_POLICY_RELAXED`
  und im Abgleich der Richtlinie
  ([`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtest | `SEC-17` (f): Eine Zertifikatskette mit PKCS#1-v1.5-Signatur und SHA-256 wird angenommen, mit SHA-1 abgewiesen (`TRANSPORT_NOT_SECURED`); (e): Ein Endzertifikat mit RSA-Schlüssel von 2048 Bit wird bei der Voreinstellung abgewiesen; (g) bis (k): Lockerung auf 2048 Bit global und je Ziel mit Audit-Ereignis und Eintrag in `tlsDeviations`, ungültige Werte, `DENY`, keine Änderung zur Laufzeit ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Bericht | `tlsDeviations` führt jede wirksame Abweichung je Zielsystem; eine gelockerte Einstellung ohne Eintrag lässt das Gate fehlschlagen ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine neue Fassung von BSI TR-02102-2 PKCS#1-v1.5-Signaturen in Zertifikaten ausdrücklich zulässt oder ausschließt;
- die Berichte `tlsDeviations` zeigen, dass Anwender die Mindestlänge regelmäßig senken müssen und die Voreinstellung
  nicht mehr zur Verbreitung der Endzertifikate passt;
- die gelesenen Ketten der ausgelieferten Ziele ausnahmslos PSS oder ECDSA verwenden, sodass die Abweichung entfallen
  kann;
- ein Angriff auf RSASSA-PKCS1-v1_5 mit SHA-2 bei Schlüsseln ab 3000 Bit bekannt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
