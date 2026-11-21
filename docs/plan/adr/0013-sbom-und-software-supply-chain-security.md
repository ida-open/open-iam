# ADR-0013: Software Bill of Materials und Software Supply Chain Security

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-18`](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release), [`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft), [`LH-QA-17`](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit), [`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin), [`LH-RB-06`](../../../spec/lastenheft.md#lh-rb-06--randbedingung)

**Schärft:** [`ARC-030`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-031`](../../../spec/architecture.md#1-komponenten-übersicht), [`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht), [`LH-FA-18.a`](../../../spec/spezifikation.md#lh-fa-18a--sbom-release-vertrag), [`LH-FA-19.a`](../../../spec/spezifikation.md#lh-fa-19a--schwachstellen--lizenz--und-provenance-vertrag), [`SPEC-067`](../../../spec/spezifikation.md#spec-067--sbom-manifest-und-artefaktzuordnung) bis [`SPEC-074`](../../../spec/spezifikation.md#spec-074--testorakel-und-maschinenlesbarer-bericht), [`SPEC-115`](../../../spec/spezifikation.md#spec-115--supply-chain-flüsse-und-risikoregister), [`SPEC-116`](../../../spec/spezifikation.md#spec-116--supply-chain-negativtestorakel)

## Kontext

Ein Maven BOM koordiniert Versionen, dokumentiert aber weder die tatsächlich aufgelösten transitiven Abhängigkeiten eines Builds noch deren Herkunft. Framework-JARs und optionale Adapter werden unabhängig konsumiert. Release-Artefakte benötigen nachprüfbare SBOMs und Supply-Chain-Nachweise.

## Entscheidung

1. **CycloneDX JSON** ist das primäre SBOM-Format; Schema-Version wird in der Release-Policy gepinnt. SPDX ist optional.
2. **Jedes veröffentlichte JAR** erhält eine artefaktbezogene SBOM; zusätzlich entsteht eine aggregierte Framework-Release-SBOM. Ein BOM-POM erhält einen passenden Metadaten-/SBOM-Nachweis, kein künstliches JAR.
3. SBOM, Artefakt, Build-Identität und Digests werden über ein unveränderliches Release-Manifest verknüpft; Signaturen und Provenance werden gegen definierte Vertrauensanker geprüft.
4. Schwachstellen- und Lizenz-Scans sowie dokumentierte, befristete Risikoausnahmen sind verpflichtende Release-Gates. Unbewertete Verstöße blockieren; ein CVSS-Wert allein entscheidet nicht.
5. Kunden erzeugen für ihre Host-Anwendungen/Container eigene SBOMs. Build-Werkzeuge und Scanner bleiben außerhalb des Framework-Runtime-Kerns.

## Verglichene Alternativen

| Option | Vorteil | Nachteil |
|---|---|---|
| Nur Maven BOM | Einfach | Keine tatsächliche Komponenten-/Herkunftstransparenz |
| Nur aggregierte Release-SBOM | Weniger Dateien | Einzelartefakte nicht isoliert prüfbar |
| **CycloneDX pro JAR plus Aggregat und Supply-Chain-Gates** | Prüfbarkeit pro Library und Release | CI-/Release-Aufwand |
| SBOM als Laufzeitmodul | Zentral verfügbar | Unnötige Kopplung an Laufzeit und Kundenbetrieb |

## Konsequenzen

- Zusätzliche Build-/Release-Artefakte, Validierung und Aufbewahrung.
- Scan-Ergebnisse sind zeitpunktbezogen und benötigen erneute Bewertung bei neuen Advisories.
- Formatversion, Signaturverfahren, Vertrauensanker, Schwachstellenschwellen, Lizenz-Allowlist und Owner müssen vor erster öffentlicher Veröffentlichung festgelegt werden.
- SBOM ist kein Sicherheitsbeweis und ersetzt keine Penetrationstests oder Laufzeit-Sicherheitsmaßnahmen.

## Fitness Function (falls maschinell prüfbar)

| Gate | Nachweis | Make-Target |
|---|---|---|
| SBOM-Vollständigkeit | Schema, Manifest, Dependency-Graph, Digest-Zuordnung | `make sbom-check` |
| Supply Chain | Advisories, Lizenzen, Ausnahmegültigkeit, Attestation | `make supply-chain-check` |
| Veröffentlichung | Pflichtchecks tatsächlich ausgeführt und für denselben Commit/Release-Kandidaten gültig; fehlende oder übersprungene Pflichtchecks blockieren den Release | `make publication-check` |

Exit-Codes legen [`SPEC-073`](../../../spec/spezifikation.md#spec-073--sbom-supply-chain-gates) (`make sbom-check`, `make supply-chain-check`) und [`SPEC-065`](../../../spec/spezifikation.md#spec-065--publikations--und-bom-gates) (`make publication-check`) fest.

## Re-Evaluierungs-Trigger

Neue Artefaktklassen (Container/Native), SBOM-Standardwechsel, neue Signatur-/Provenance-Anforderungen, andere Lizenz- oder Schwachstellenpolitik.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
