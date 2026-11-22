# ADR-0030: Zulassung von PKCS#1-v1.5-Signaturen in Zertifikatsketten trotz TR-02102-2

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
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)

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

Wir wählen **`rsa_pkcs1_sha256`, `rsa_pkcs1_sha384` und `rsa_pkcs1_sha512` in der Menge der Signaturverfahren für
Zertifikate (`signature_algorithms_cert`), als bewusste, dokumentierte Abweichung von BSI TR-02102-2**; alle übrigen
Teile des Profils folgen der Richtlinie.

Die Handshake-Signatur (`signature_algorithms`) bleibt auf PSS und ECDSA beschränkt, und der Schlüssel des
Endzertifikats muss die Mindestlänge der Richtlinie erfüllen (RSA mindestens 3000 Bit), wie bei `RS256` in
[ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md). Signaturen mit SHA-1 oder MD5 werden nie angenommen
([`SPEC-267`](../../../spec/spezifikation.md#spec-267--tls-profil-der-transportabsicherung) Nr. 5). Die Zeile 22 des
Abgleichs steht als „abweichend, bewusst zugelassen“; für sie wird keine Konformität zur Richtlinie behauptet.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — PKCS#1 v1.5 mit SHA-2 in Zertifikatsketten zulassen, Endzertifikat nach der Richtlinie (gewählt)** | Ziele, deren Kette dieses Padding trägt, sind anbindbar; die Schlüssellänge des Endzertifikats und der Handshake folgen der Richtlinie; eine Regel, wie bei `RS256` | Abweichung von der Richtlinie bei der Signatur in der Kette; ein Angriff auf das Padding betrifft die Echtheitsprüfung der Kette |
| B — Keine PKCS#1-v1.5-Signaturen, PSS oder ECDSA in jeder Kette | Konform mit der Richtlinie; kleinere Menge angenommener Verfahren | Ziele mit PKCS#1-v1.5-Kette sind nicht anbindbar; der Betreiber müsste die Kette des Ziels austauschen oder einen Vermittler einsetzen, den das System nicht kennt |
| C — Wie A, zusätzlich RSA-Endzertifikate ab 2048 Bit | Größte Interoperabilität: Endzertifikate mit 2048-Bit-Schlüsseln würden angenommen | Verletzt zusätzlich die Schlüssellänge der Richtlinie (die Fassung 2020-01 der TR-02102-1 führte RSA ab 2000 Bit nur bis Ende 2023 fort); widerspricht der Mindestlänge von 3000 Bit der Entscheidung zu `RS256`; zwei Regeln je Verfahren |
| D — Zulassung je Ziel konfigurierbar | Der Host entscheidet je Ziel, und die Voreinstellung bleibt streng | Mehr Konfigurationsfläche und ein Prüfpfad mehr; ein Konfigurationsfehler öffnet das Verfahren; die Abweichung wäre je Installation verschieden und schwerer nachzuweisen |

## Konsequenzen

- Positiv: Ziele mit einer PKCS#1-v1.5-signierten Kette und einem Endzertifikat ab 3000 Bit sind anbindbar, ohne die
  Mindestlänge der Schlüssel zu senken.
- Negativ: Viele Betreiber setzen RSA-Endzertifikate mit 2048 Bit ein (nicht belegt, gegen die Zertifikate der
  Zielsysteme zu prüfen); ein solches Ziel wird unter dieser Regel abgewiesen, und der Betreiber des Ziels muss auf
  mindestens 3072 Bit umstellen. Dieselbe Folge trifft die Tokenprüfung nach ADR-0029.
- Negativ: Das Padding PKCS#1 v1.5 bleibt in Zertifikatsketten zugelassen, obwohl die Richtlinie es nicht mehr
  empfiehlt; die Echtheit der Kette beruht für diese Ketten auf einem Verfahren, das die Richtlinie nicht mehr trägt.
- Negativ: Die Schlüssellängen der Zwischen- und Wurzelzertifikate und die Pfadvalidierung insgesamt sind nicht gegen
  die Richtlinie gemessen; sie verweist dafür auf TR-02103, die nicht gelesen ist
  ([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
  Zeile 26).
- Folgepflicht: Die Abweichung steht im Abgleich der Richtlinie und im Release-Nachweis
  ([`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtest | `SEC-17` (f): Eine Zertifikatskette mit PKCS#1-v1.5-Signatur und SHA-256 wird angenommen, mit SHA-1 abgewiesen (`TRANSPORT_NOT_SECURED`); (e): Ein Endzertifikat mit RSA-Schlüssel von 2048 Bit wird abgewiesen ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine neue Fassung von BSI TR-02102-2 PKCS#1-v1.5-Signaturen in Zertifikaten ausdrücklich zulässt oder ausschließt;
- die gelesenen Ketten der ausgelieferten Ziele ausnahmslos PSS oder ECDSA verwenden, sodass die Abweichung entfallen
  kann;
- ein Angriff auf RSASSA-PKCS1-v1_5 mit SHA-2 bei Schlüsseln ab 3000 Bit bekannt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
