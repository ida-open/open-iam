# ADR-0013: Software Bill of Materials und Software Supply Chain Security

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [Lastenheft](../../../spec/lastenheft.md) — [LH-FA-18](../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release)–19, [LH-QA-17](../../../spec/lastenheft.md#lh-qa-17--sbom-vollständigkeit-und-rückverfolgbarkeit)–18

**Schärft:** [Architektur](../../../spec/architecture.md) — ARC-030–032; [Spezifikation](../../../spec/spezifikation.md) — SPEC-067–074, SPEC-115–116

## Kontext

Ein Maven BOM koordiniert Versionen, dokumentiert aber weder die tatsächlich aufgelösten transitiven Abhängigkeiten eines Builds noch deren Herkunft. Framework-JARs und optionale Adapter werden unabhängig konsumiert. Release-Artefakte benötigen nachprüfbare SBOMs und Supply-Chain-Nachweise.

## Entscheidung (Vorschlag, nicht freigegeben)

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

| Geplantes Gate | Nachweis | Target |
|---|---|---|
| SBOM-Vollständigkeit | Schema, Manifest, Dependency-Graph, Digest-Zuordnung | `make sbom-check` |
| Supply Chain | Advisories, Lizenzen, Ausnahmegültigkeit, Attestation | `make supply-chain-check` |
| Veröffentlichung | Gate-Nachweise vollständig und unverändert | `make publication-check` |

**Die Targets sind spezifiziert, nicht implementiert oder ausgeführt.**

## Re-Evaluierungs-Trigger

Neue Artefaktklassen (Container/Native), SBOM-Standardwechsel, neue Signatur-/Provenance-Anforderungen, andere Lizenz- oder Schwachstellenpolitik.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed; keine formale Freigabe | Lastenheft v0.6.0 |
