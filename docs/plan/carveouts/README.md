# Carveouts — open-iam

Aktive Carveouts mit Auflösungs-Trigger. Aufgelöste Carveouts wandern nach
`done/` (reiner `git mv`).
Derivativ: Quelle der Wahrheit sind die Carveout-Dateien; bei jedem neuen oder aufgelösten Carveout mitziehen.

## Aktive Carveouts

Keiner der aktiven nimmt ein Gate aus: Sie nehmen Abweichungen des Codes von der Spezifikation aus, die allein Review
und Verifikation fangen.

| ID | Titel | Folge-Slice | Trigger | Letzte Prüfung |
|---|---|---|---|---|
| [CO-002](CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Keycloak-Ziel ohne Mandantenbindung, Verbote und Pflichteinrichtung | `slice-048`, `slice-006` | beide in `done/`; Testinstanz ohne `manage-users` | 2026-12-02 |
| [CO-003](CO-003-signaturen-der-persistenz-ports.md) | Signaturen von RecordStore und TenantRegistry | `slice-052` | in `done/`; Signaturen nach Spezifikation | 2026-12-02 |
| [CO-004](CO-004-persistenz-ohne-commandledger-und-verletzungen.md) | Persistenzweg ohne CommandLedger, RecordViolation, Schemaressource und Audit-Form | `slice-053`, `slice-055` | je Teil eigener Trigger; nach `done/`, wenn alle vier aufgelöst | 2026-12-02 |
| [CO-005](CO-005-provisionierung-ohne-audit.md) | Provisionierung ohne Audit, Nachweis über die Positivliste hinaus | `slice-051` | in `done/`; Ereignisse in der Kette geprüft | 2026-12-02 |
| [CO-006](CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) | Keycloak-Ziel ohne Trust-Manager des Frameworks, Entzug allein und konfigurierbares Schreibbudget | `slice-054` | in `done/`; drei Zusagen mit Fall | 2026-12-02 |
| [CO-007](CO-007-secretprovider-ohne-arten-und-anbindung.md) | SecretProvider ohne alle Arten und ohne Anbindung in der Komposition | `slice-056` | in `done/`; Start setzt die Ergänzung von [ADR-0062](../adr/0062-zugangsdaten-ueber-secretprovider.md) voraus | 2026-12-02 |

## Aufgelöste Carveouts

| ID | Titel | Gate | aufgelöst durch |
|---|---|---|---|
| [CO-001](done/CO-001-architecture-fixtures-ausserhalb-der-gates.md) | architecture-fixtures außerhalb von `make gates` | `architecture-fixtures` | `slice-047`: Beispiele in einem Lauf wieder in `GATE_CHECKS`; Trigger vollständig eingetreten mit `slice-047` in `done/` |

## Konventionen

- Jeder aktive Carveout braucht: Trigger, Folge-Slice, letzten Prüf-Termin.
- Bei Welle-Closure: Carveout-Audit zwingend — welche gültig, welche aufgelöst?
- Siehe Baseline-Regelwerk `modul-07-carveouts.md`.
