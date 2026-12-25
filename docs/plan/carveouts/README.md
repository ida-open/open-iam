# Carveouts — open-iam

Aktive Carveouts mit Auflösungs-Trigger. Aufgelöste Carveouts wandern nach
`done/` (reiner `git mv`).
Derivativ: Quelle der Wahrheit sind die Carveout-Dateien; bei jedem neuen oder aufgelösten Carveout mitziehen.

## Aktive Carveouts

Keiner der aktiven nimmt ein Gate aus: Sie nehmen Abweichungen des Codes von der Spezifikation aus, die allein Review
und Verifikation fangen.

| ID | Titel | Folge-Slice | Trigger | Letzte Prüfung |
|---|---|---|---|---|
| [CO-002](CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Keycloak-Ziel ohne Mandantenbindung, Verbote und Pflichteinrichtung | `slice-250` | Bindung an die Gegenstelle einschließlich Tokenabruf, CO-002 Trigger 3 | 2026-12-17 |
| [CO-008](CO-008-gebaute-abweichungen-des-durchstichs.md) | Gebaute Abweichungen des Durchstichs (Sammel-Carveout) | je Punkt: `slice-057`, `slice-543` bis `slice-545`, `slice-769` (Teilbeleg `slice-073`), `slice-246`, `slice-247`, `slice-608` bis `slice-610`, `slice-717`, `slice-719`; weitere gemäß den Zeilen W004–W006 | je Punkt eigener Trigger; R-23 mit produktiver Standwahl nach [ADR-0098](../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | 2026-12-24 |

## Aufgelöste Carveouts

| ID | Titel | Gate | aufgelöst durch |
|---|---|---|---|
| [CO-001](done/CO-001-architecture-fixtures-ausserhalb-der-gates.md) | architecture-fixtures außerhalb von `make gates` | `architecture-fixtures` | `slice-047`: Beispiele in einem Lauf wieder in `GATE_CHECKS`; Trigger vollständig eingetreten mit `slice-047` in `done/` |
| [CO-003](done/CO-003-signaturen-der-persistenz-ports.md) | Signaturen von RecordStore und TenantRegistry | keines (Konformität gegen die Spezifikation) | `slice-052`: ein `find` mit `index?`, `list(tx, state?)`, die Worker fragen `ACTIVE` |
| [CO-004](done/CO-004-persistenz-ohne-commandledger-und-verletzungen.md) | Persistenzweg und Audit-Form | keines (Konformität gegen die Spezifikation) | [Slice 273](../planning/done/slice-273-audit-verifier-und-kanonische-governance.md): produktiver AuditVerifier und Governance-Hashform für Teil 4b |
| [CO-005](done/CO-005-provisionierung-ohne-audit.md) | Provisionierung ohne Audit, Nachweis über die Positivliste hinaus | keines (Konformität gegen die Spezifikation) | `slice-051`: je Ausgang eines Auftrags ein Ereignis in der Transaktion des Übergangs, Nachweis allein innerhalb der Positivliste nach `sameGrant` des Ziels; Trigger vollständig eingetreten mit `slice-051` in `done/` |
| [CO-006](done/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) | Keycloak-Ziel ohne Trust-Manager des Frameworks, Entzug allein und konfigurierbares Schreibbudget | keines (Konformität gegen die Spezifikation) | `slice-054`: Entzug allein, Vertrauensanker statt `SSLContext`, Zeitgrenzen an einer Stelle; Trigger vollständig eingetreten mit `slice-054` in `done/` |
| [CO-007](done/CO-007-secretprovider-ohne-arten-und-anbindung.md) | SecretProvider ohne alle Arten und ohne Anbindung in der Komposition | keines (Konformität gegen die Spezifikation) | `slice-056`: vier Arten in `SecretValue`, die Basiskomposition nimmt den `SecretProvider` an, eine Referenz ohne Provider oder Pfad endet mit `PORT_NOT_CONFIGURED`; Trigger vollständig eingetreten mit `slice-056` in `done/` |

## Konventionen

- Jeder aktive Carveout braucht: Trigger, Folge-Slice, letzten Prüf-Termin.
- Bei Welle-Closure: Carveout-Audit zwingend — welche gültig, welche aufgelöst?
- Siehe Baseline-Regelwerk `modul-07-carveouts.md`.
