# ADR-0118: Prüfung der Nachweisprofile mit der Kryptographie des JDK in einem eigenen Driving Adapter

**Status:** Accepted

**Datum:** 2026-12-17

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-56`](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung),
[`LH-FA-57`](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf),
[`LH-RB-18`](../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-42`](../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise),
[ADR-0001](0001-hexagonale-kotlin-module.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-549`](../../../spec/specification.md#spec-549--gemeinsamer-prüfweg-der-nachweisprofile) Nr. 1 und
Nr. 5, [`SPEC-555`](../../../spec/specification.md#spec-555--widerruf-status-und-zeitgrenzen) Nr. 1, die Zeile von
`blf-security-proof` in [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`ARC-115`](../../../spec/architecture.md#arc-115)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die Spezifikation legt die Prüfung der Profile X.509 mit mTLS, SPIFFE X.509-SVID und SPIFFE JWT-SVID fest
(`SPEC-549` bis `SPEC-553`), samt Statusabfragen über CRL und OCSP (`SPEC-555` Nr. 1). Offen ist, in welchem Modul
der Code liegt und womit er Pfade, Signaturen, JWS und Statusnachweise prüft. Der OIDC-Adapter `blf-security-oidc`
hängt allein von `blf-api` ab und führt noch keinen Quelltext; im Versionskatalog steht keine JOSE- oder
X.509-Bibliothek.

Randbedingungen: Die Module der Nachweisprofile hängen nicht von IAM-, NET- oder PAM-Modulen ab
([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)); der Kern
setzt keinen Netzwerkdienst voraus, TLS terminiert die Anwendung
([`LH-FA-56`](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) c)); jede neue
Abhängigkeit braucht einen
Eintrag in `gradle/verification-metadata.xml`, und eine ohne geprüfte Herkunft legt der Slice dem Menschen vor
(`AGENTS.md` §3.1). Eine Prüfung, die eine Grenze nach
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c) zählt,
muss jede Statusabfrage selbst auslösen.

Annahmen, geprüft im Bau, nicht hier: (1) `java.security.cert.CertPathValidator` mit dem Algorithmus `PKIX` prüft
den Pfad nach RFC 5280 §6 und weist eine unbekannte kritische Erweiterung ab. (2) `PKIXRevocationChecker` prüft
OCSP-Antworten, die der Adapter selbst geholt und mit `setOcspResponses` übergeben hat, und fragt mit der Option
`NO_FALLBACK` bei vollständig übergebenen Antworten selbst nicht über das Netz. (3) Ed25519, ECDSA mit P-256 und
P-384 und RSASSA-PSS stehen in den beiden unterstützten JDK-Versionen (`SPEC-199`) über `java.security.Signature`
bereit. Hält (1) oder (3) nicht, kippt Option B; hält (2) nicht, gilt der Trigger unten.

## Entscheidung

Wir wählen **Option B**: ein eigener Driving Adapter `blf-security-proof` unter `blf/adapters/driving/`, der allein
von `blf-api` und dem JDK abhängt.

1. Pfadprüfung über `CertPathValidator` (`PKIX`) mit den Ankern des Eintrags als `TrustAnchor`, ohne AIA-Nachladen;
   CRLs über `X509CRL` und einen `CertStore` aus den geholten CRLs, OCSP über `PKIXRevocationChecker` mit den vom
   Adapter geholten bzw. gehefteten Antworten.
2. Statusabfragen über `java.net.http.HttpClient` mit `PROOF_STATUS_TIMEOUT`; der Adapter zählt sie gegen
   `PROOF_STATUS_QUERY_MAX`.
3. JWS (JWT-SVID, Assertion, Attestierung) prüft eigener Code im Modul: kompakte Serialisierung, ein JSON-Leser nach
   RFC 8259 mit der Grenze `PROOF_MAX_BYTES`, Signatur über `java.security.Signature`, Algorithmus aus der Allowlist
   des Eintrags vor der Schlüsselwahl.
4. `blf-security-oidc` bleibt ein eigenes Modul; beide teilen keinen Code. Teilen sie JOSE-Code später, gilt der
   Trigger unten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts entscheiden; die Profile in `blf-security-oidc` mitführen | Ein Modul der Authentisierung | Getrennte Prüfregeln je Profil ([`LH-FA-56`](../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) a)) liegen in einem Modul mit dem OIDC-Vertrag; wer allein OIDC einbindet, erhält die X.509-Prüfung und ihre Statusabfragen mit; Modulort bleibt dem Bau-Slice überlassen |
| **B — Eigener Adapter, allein JDK (gewählt)** | Keine neue Abhängigkeit, kein Eintrag in `verification-metadata.xml`, keine Herkunftsfrage; dieselbe Grundlage wie `blf-security` („Kryptographie des JDK“, `SPEC-107`); jede Statusabfrage löst der Adapter selbst aus | Eigener JWS- und JSON-Code ist sicherheitskritisch und braucht eigene Negativfälle; OCSP hängt an Annahme (2) |
| C — Eigener Adapter mit einer JOSE-Bibliothek (etwa Nimbus JOSE+JWT) und JDK-PKIX | Erprobter JWS-Code | Neue Abhängigkeit eines veröffentlichten Artefakts mit Herkunftsprüfung (`AGENTS.md` §3.1) und Pflege; der Bibliothek eigene Algorithmuswahl muss gegen die Allowlist gehalten werden |
| D — Eigener Adapter mit Bouncy Castle (`bcpkix`) für Pfad, CRL und OCSP | Vollständige OCSP-Strukturen, unabhängig von Annahme (2) | Große Abhängigkeit mit eigenem Provider; dieselbe Herkunftsfrage wie C; zwei Kryptographie-Grundlagen im Framework |

## Konsequenzen

- Positiv: Der Bau braucht keine Entscheidung über Herkunft und Prüfsummen neuer Bibliotheken; die Abhängigkeitsgrenze
  ist eine einfache, prüfbare Regel.
- Negativ: Der JWS- und JSON-Code des Moduls trägt die Negativfälle nach `SEC-121` und die Testvektoren je Norm
  (`SPEC-573`) allein.
- Folgepflicht (Bau): Modul, Eintrag in `settings.gradle.kts`, Paket `io.github.pt9912.openiam.blf.security.proof`
  (`SPEC-279`), Regel und Beispiele unten.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| a-check, Build-Form | `blf-security-proof` deklariert als einzige Abhängigkeit `project(":blf-api")`, keine Koordinate außerhalb des Projekts; ein Beispiel mit einer fremden Koordinate ist rot | `make architecture-check`, `make architecture-fixtures` |
| a-check, Importe | `ARCH-NEG-14` nennt `blf-security-proof`; Kern und Anwendungsschicht importieren es nicht | `make architecture-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Testfall des Adapters zeigt, dass `PKIXRevocationChecker` trotz vollständig übergebener Antworten über das Netz
  fragt oder eine übergebene OCSP-Antwort nicht prüft (Annahme 2); dann ist zwischen eigenem OCSP-Code und Option D zu
  wählen;
- ein zweites Modul des Frameworks, etwa `blf-security-oidc`, JWS-Code braucht, den `blf-security-proof` schon führt;
  dann ist ein gemeinsamer Ort zu entscheiden;
- eine Änderung des Lastenhefts nach
[`LH-QA-42`](../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) ein Verfahren zulässt, das keine
der beiden unterstützten JDK-Versionen
  über `java.security.Signature` anbietet.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-17 | Proposed | [Slice 537](../planning/open/slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md) |
| 2026-12-18 | Accepted durch den Menschen | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
