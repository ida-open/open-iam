# ADR-0029: Zulassung von RS256 trotz TR-02102-1

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0011](0011-threat-modeling-und-security-architecture.md), [ADR-0027](0027-pseudonymisierung-im-framework.md)

**Schärft:** [`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)

## Kontext

Die Tokenprüfung nimmt nur Verfahren aus einer Allowlist an
([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze)). BSI TR-02102-1 (Version 2026-01)
empfiehlt den PKCS#1-v1.5-Padding in neuen Systemen weder für Verschlüsselung noch für Signaturen und nennt ihn in der
Tabelle der RSA-Signaturen nicht; `RS256` (RSASSA-PKCS1-v1_5 mit SHA-256) entspricht dem nicht
([`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 3). `RS256` ist zugleich ein verbreitetes Standardverfahren von Identity Providern: Ein neuer Realm von Keycloak
signiert mit `RS256` und einem RSA-Schlüssel von 2048 Bit (Quelltext des Tags 26.8.2, `DefaultKeyProviders`,
`AbstractGeneratedRsaKeyProviderFactory`).
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) verlangt, dass eine
Abweichung von der Richtlinie ausgewiesen und entschieden ist.

Entscheidungsdruck: Ohne `RS256` verweigert das System Tokens von Ausstellern, die nur dieses Verfahren anbieten oder es
als Standard führen; die Interoperabilität mit dem eingesetzten Identity Provider ist eine Kernanforderung der
Authentisierung ([`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)). Eine
Fehlentscheidung betrifft die Sicherheit der Signaturprüfung: Ein zu kurzer Schlüssel macht Tokens fälschbar.

**Belege.** Die Aussagen über BSI TR-02102-1 beruhen auf der Lesung vom 2026-11-22; eine erneute Abfrage liegt nicht
vor.

| Aussage | Quelle und Stelle | Abruf bzw. gelesen am | Beleg |
|---|---|---|---|
| BSI TR-02102-1 „Cryptographic Mechanisms: Recommendations and Key Lengths“, Version 2026-01 (Stand 23. Januar 2026), nennt den PKCS#1-v1.5-Padding in der Tabelle der RSA-Signaturen nicht und empfiehlt ihn in neuen Systemen weder für Verschlüsselung noch für Signaturen | bsi.bund.de, PDF `…/TG02102/BSI-TR-02102-1.pdf`, im Wortlaut gelesen: Abschnitte 1.1, 1.5, 2.1, 2.3.2, 3.1, 4, 5.2, 5.3, Kapitel 8, Anhänge B.1 und B.3 | 2026-11-22 | — |

## Entscheidung

Wir wählen **`RS256` in der Allowlist der Tokenprüfung mit einem RSA-Modulus von mindestens 3000 Bit als bewusste,
dokumentierte Abweichung von BSI TR-02102-1**.

Die Allowlist enthält `RS256`, `PS256`, `ES256` und `EdDSA`; die Mindestlänge von 3000 Bit gilt für jedes RSA-Verfahren
([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze)). Ein Schlüssel unter 3000 Bit
wird mit `TOKEN_REJECTED` abgewiesen. Die Zeile von `RS256` in
[`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
steht als „abweichend, bewusst zugelassen“; für sie wird keine Konformität zur Richtlinie behauptet. Das Lastenheft
nennt keinen Algorithmus.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — `RS256` mit mindestens 3000 Bit zulassen (gewählt)** | Interoperabilität mit Ausstellern, die `RS256` mit einem Schlüssel ab 3000 Bit signieren (etwa ein Keycloak-Realm mit einem Schlüssel von 3072 Bit); die Schlüssellänge entspricht der Empfehlung der Richtlinie für RSA; eine Regel für alle RSA-Verfahren | Abweichung von der Richtlinie beim Padding; Aussteller mit 2048-Bit-Schlüsseln werden abgelehnt, auch ein unveränderter Keycloak-Realm; der Gewinn gegenüber B besteht nur für Aussteller, die `RS256` mit mindestens 3000 Bit anbieten |
| B — `RS256` nicht zulassen | Konform mit der Richtlinie, kleinere Allowlist, weniger Angriffsfläche durch das ältere Padding | Aussteller, die nur `RS256` anbieten, sind nicht anbindbar; der Aussteller wäre umzukonfigurieren oder ein Vermittler einzusetzen |
| C — `RS256` ab 2048 Bit zulassen | Größte Interoperabilität: Die Standardschlüssel vieler Aussteller würden akzeptiert | Verletzt die Schlüssellänge der Richtlinie zusätzlich zum Padding; widerspricht der bereits getroffenen Mindestlänge von 3000 Bit für alle RSA-Verfahren; zwei Regeln je Verfahren |
| D — Zulassung je Aussteller konfigurierbar | Die Zulassung ist je Aussteller wählbar, und die Standardeinstellung bleibt streng | Mehr Konfigurationsfläche und ein Prüfpfad mehr; ein Fehler in der Konfiguration öffnet das Verfahren; die Abweichung wäre je Installation verschieden und schwerer nachzuweisen |

## Konsequenzen

- Positiv: Aussteller mit `RS256` und einem Schlüssel ab 3000 Bit sind anbindbar, ohne die Mindestlänge zu senken.
- Negativ: Der Standardschlüssel eines neuen Keycloak-Realms ist ein RSA-Schlüssel von 2048 Bit mit `RS256` (Stand
  26.8); Tokens eines unveränderten Realms werden unter dieser Regel abgelehnt. Der Betreiber stellt einen Schlüssel ab
  3000 Bit ein; Keycloak bietet als Längen darüber 3072 und 4096 Bit an. Für andere Aussteller gilt dasselbe, soweit
  sie mit 2048 Bit signieren. Die Testinstanz verwendet `PS256` mit 3072 Bit
  ([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)).
- Negativ: Das Padding PKCS#1 v1.5 bleibt zugelassen, obwohl die Richtlinie es für neue Systeme nicht empfiehlt; ein
  Angriff auf dieses Padding betrifft vor allem Verschlüsselung, die das System nicht nutzt, bleibt aber ein Restrisiko.
- Folgepflicht: Die Abweichung steht im Abgleich der Richtlinie nach
  [`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
  und im Release-Nachweis ([`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtest | `SEC-27`: `RS256` mit 3072 Bit wird akzeptiert; `RS256` mit 2048 Bit, `PS256` mit 2048 Bit, `alg=none` und `HS256` mit dem öffentlichen Schlüssel werden mit `TOKEN_REJECTED` abgewiesen ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Keycloak-Integrations-E2E | `KC-E2E-002`: `RS256` mit 3072 Bit akzeptiert, mit 2048 Bit abgewiesen ([`SPEC-117`](../../../spec/spezifikation.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine neue Fassung von BSI TR-02102-1 RSA-Signaturen mit PKCS#1 v1.5 ausdrücklich zulässt oder ausschließt;
- alle in den Integrations-E2E gebundenen Aussteller in ihrer Voreinstellung `PS256` oder `ES256` signieren (Messgröße:
  `alg` ihrer ausgegebenen Tokens), sodass `RS256` aus der Voreinstellung entfallen kann;
- ein Angriff auf RSASSA-PKCS1-v1_5 mit SHA-256 bei Schlüsseln ab 3000 Bit bekannt wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
