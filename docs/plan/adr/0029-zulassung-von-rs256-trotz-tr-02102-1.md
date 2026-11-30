# ADR-0029: Zulassung von RS256 trotz TR-02102-1

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0027](0027-pseudonymisierung-im-framework.md)

**Schärft:** [`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext),
[`SPEC-497`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

Die Tokenprüfung nimmt nur Verfahren aus einer Allowlist an
([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)). BSI TR-02102-1 (Version 2026-01)
empfiehlt den PKCS#1-v1.5-Padding in neuen Systemen weder für Verschlüsselung noch für Signaturen und nennt ihn in der
Tabelle der RSA-Signaturen nicht; `RS256` (RSASSA-PKCS1-v1_5 mit SHA-256) entspricht dem nicht
([`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
Zeile 3). `RS256` ist zugleich ein verbreitetes Standardverfahren von Identity Providern: Ein neuer Realm von Keycloak
signiert mit `RS256` und einem RSA-Schlüssel von 2048 Bit (Quelltext des Tags 26.8.2, `DefaultKeyProviders`,
`AbstractGeneratedRsaKeyProviderFactory`).
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) verlangt, dass eine
Abweichung von der Richtlinie ausgewiesen und entschieden ist.

Entscheidungsdruck: Ohne `RS256` verweigert das System Tokens von Ausstellern, die nur dieses Verfahren anbieten oder es
als Standard führen; die Interoperabilität mit dem eingesetzten Identity Provider ist eine Kernanforderung der
Authentisierung ([`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)). Eine
Fehlentscheidung betrifft die Sicherheit der Signaturprüfung: Ein zu kurzer Schlüssel macht Tokens fälschbar.

Microsoft Entra ID und Google veröffentlichen Signaturschlüssel mit RSA 2048 Bit (Probe P1). Eine Mindestlänge ohne
Ausweg schlösse diese Aussteller aus.

**Belege.** Die Proben liegen unter [`belege/0029/`](belege/0029/). Die Aussagen über BSI TR-02102-1 beruhen auf der
Lesung vom 2026-11-22; eine erneute Abfrage liegt nicht vor.

| Aussage | Quelle und Stelle | Abruf bzw. gelesen am | Beleg |
|---|---|---|---|
| BSI TR-02102-1 „Cryptographic Mechanisms: Recommendations and Key Lengths“, Version 2026-01 (Stand 23. Januar 2026), nennt den PKCS#1-v1.5-Padding in der Tabelle der RSA-Signaturen nicht und empfiehlt ihn in neuen Systemen weder für Verschlüsselung noch für Signaturen | bsi.bund.de, PDF `…/TG02102/BSI-TR-02102-1.pdf`, im Wortlaut gelesen: Abschnitte 1.1, 1.5, 2.1, 2.3.2, 3.1, 4, 5.2, 5.3, Kapitel 8, Anhänge B.1 und B.3 | 2026-11-22 | — |
| Alle am Abrufdatum veröffentlichten Signaturschlüssel von Microsoft Entra ID (`common`, `organizations`) und Google sind RSA mit 2048 Bit; beide nennen `RS256`. Nicht belegt sind andere Aussteller, mandanteneigene Signaturschlüssel und spätere Stände | öffentliche JWKS der Anbieter | 2026-11-30 | P1, [`belege/0029/`](belege/0029/) |

## Entscheidung

Wir wählen **`RS256` in der Allowlist der Tokenprüfung als bewusste, dokumentierte Abweichung von BSI TR-02102-1, mit
einem RSA-Modulus von in der Voreinstellung mindestens 3000 Bit, je Aussteller ausdrücklich von 2048 bis 4096 Bit
einstellbar**.

Die Allowlist enthält `RS256`, `PS256`, `ES256` und `EdDSA`; die Mindestlänge gilt für jedes RSA-Verfahren
([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)). Ein kürzerer Schlüssel wird mit
`TOKEN_REJECTED` abgewiesen. Die Abweichung, nach unten oder oben, folgt dem Muster der Abweichungen der
Transportabsicherung: je Aussteller mit Begründung, auditiert, im Bericht der Initialisierung ausgewiesen, zur Laufzeit
nicht änderbar und nie unter 2048 oder über 4096 Bit
([`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext) Nr. 6). Ohne
erfasste Abweichung nimmt der Adapter kein Token des Ausstellers an, gleich in welche Richtung sie geht: So wirkt keine
Abweichung still, und ersatzweise gilt nie eine andere Länge. Der Preis ist, dass ein Aufbau, der den Adapter nicht an
die Initialisierung übergibt, diesen Aussteller nicht bedient. Die Initialisierung hält die Abweichungen als Datensatz
der Installation, damit auch ein Prozess ohne den Adapter bei der Anlage eines Mandanten das Ereignis schreibt. Die
Zeile von `RS256` in
[`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
steht als „abweichend, bewusst zugelassen“; für sie und für eine abgesenkte Mindestlänge wird keine Konformität zur
Richtlinie behauptet. Das Lastenheft sagt die Mindestlängen für RSA-Signaturschlüssel zu; die Allowlist nennt es nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `RS256` fest mit mindestens 3000 Bit zulassen | Eine Regel ohne Konfiguration; die Schlüssellänge entspricht der Empfehlung der Richtlinie | Aussteller mit 2048-Bit-Schlüsseln sind nicht anbindbar, auch Microsoft Entra ID und Google (P1), und der Anwender kann das nicht ändern |
| B — `RS256` nicht zulassen | Konform mit der Richtlinie, kleinere Allowlist, weniger Angriffsfläche durch das ältere Padding | Aussteller, die nur `RS256` anbieten, sind nicht anbindbar; der Aussteller wäre umzukonfigurieren oder ein Vermittler einzusetzen |
| C — `RS256` ab 2048 Bit für alle Aussteller zulassen | Größte Interoperabilität ohne Konfiguration: Die Standardschlüssel vieler Aussteller würden akzeptiert | Verletzt die Schlüssellänge der Richtlinie zusätzlich zum Padding, für jeden Aussteller und ohne Ausweis; zwei Regeln je RSA-Verfahren |
| **D — Voreinstellung 3000 Bit, je Aussteller ausdrücklich von 2048 bis 4096 Bit einstellbar (gewählt)** | Die Voreinstellung bleibt konform bei der Länge; die Lockerung trifft allein den benannten Aussteller und ist auditiert und ausgewiesen | Mehr Konfigurationsfläche und ein Prüfpfad mehr; die Abweichung ist je Installation verschieden; die Verantwortung für die Lockerung liegt beim Anwender |

## Konsequenzen

- Positiv: Aussteller mit `RS256` und einem Schlüssel ab 3000 Bit sind ohne Abweichung anbindbar; Aussteller mit
  2048 Bit sind es mit ausdrücklicher Absenkung, und wer strengere
  Schlüssel verlangt, hebt die Mindestlänge je Aussteller an.
- Negativ: Der Standardschlüssel eines neuen Keycloak-Realms ist ein RSA-Schlüssel von 2048 Bit mit `RS256` (Stand
  26.8); in der Voreinstellung werden Tokens eines unveränderten Realms abgelehnt. Der Betreiber stellt einen
  Schlüssel ab 3000 Bit ein (Keycloak bietet 3072 und 4096 Bit an) oder senkt die Mindestlänge für diesen Aussteller
  ab. Die Testinstanz verwendet `PS256` mit 3072 Bit
  ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)).
- Negativ: Ein abgesenkter Aussteller liegt unter der Schlüssellänge der Richtlinie.
- Negativ: Das Padding PKCS#1 v1.5 bleibt zugelassen, obwohl die Richtlinie es für neue Systeme nicht empfiehlt; ein
  Angriff auf dieses Padding betrifft vor allem Verschlüsselung, die das System nicht nutzt, bleibt aber ein Restrisiko.
- Folgepflicht: Die Abweichung steht im Abgleich der Richtlinie nach
  [`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
  und im Release-Nachweis ([`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtest | `SEC-27`: in der Voreinstellung wird `RS256` mit 3072 Bit akzeptiert und mit 2048 Bit abgewiesen, ebenso `PS256` mit 2048 Bit, `alg=none` und `HS256` mit dem öffentlichen Schlüssel; `SEC-82`: Absenkung und Anhebung je Aussteller, Grenzen 2048 und 4096 Bit, Audit und Bericht ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Keycloak-Integrations-E2E | `KC-E2E-002`: `RS256` mit 3072 Bit akzeptiert, mit 2048 Bit abgewiesen ([`SPEC-117`](../../../spec/specification.md#spec-117--keycloak-integrations-e2e-szenarien-und-harness)) | `make keycloak-e2e-embedded`, `make keycloak-e2e-distributed` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine neue Fassung von BSI TR-02102-1 RSA-Signaturen mit PKCS#1 v1.5 ausdrücklich zulässt oder ausschließt;
- alle in den Integrations-E2E gebundenen Aussteller in ihrer Voreinstellung `PS256` oder `ES256` signieren (Messgröße:
  `alg` ihrer ausgegebenen Tokens), sodass `RS256` aus der Voreinstellung entfallen kann;
- ein Angriff auf RSASSA-PKCS1-v1_5 mit SHA-256 bei Schlüsseln ab 2048 Bit bekannt wird;
- Microsoft Entra ID und Google Signaturschlüssel ab 3000 Bit veröffentlichen (Messgröße: Probe P1).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
