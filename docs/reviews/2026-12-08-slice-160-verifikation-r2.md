# Nachverifikation slice-160 — Autorisierungsschritt — 2026-12-08

**Rolle:** Verifier nach `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Stand:** `e38f43e4` auf `main`, geprüft im unveränderten getrennten Klon.
**Modell:** Codex · **Datum:** 2026-12-08.

**Grundlage:** Slice-DoD und die Erstverifikation zu `65e4ec1a`, Nachschau des Code-Reviews zu V-1 und V-4,
SPEC-382 Nr. 1–8, SPEC-383, SPEC-393, SPEC-123 e), SPEC-128,
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md).

## Ausgang der Befunde

| ID | Ergebnis | Beleg |
|---|---|---|
| V-1 | Geschlossen | `DefaultAuthorizationStep.authorize` erfasst die Abweisung vor Provider, Lesesicht und Policy. `AuthorizationLog.inactiveIdentity` schreibt den strukturierten Eintrag mit Mandant, Korrelations-ID, `DENY` und `ACCESS_DENIED`. Bei leerer Frageliste entfällt `action`. Der Unit-Fall beobachtet beide Formen und behält den Fachcode bei einem werfenden Handler. Der PostgreSQL-Durchstich prüft die Ablehnung im vorhandenen Objektlesepfad, den Logeintrag und die unveränderte Zahl der Audit-Ereignisse. |
| V-2 | Geschlossen | Plan §3 nennt `AuthorizationLog` und die Zuordnung zu SPEC-128. |
| V-3 | Grenze bestätigt | Die Referenzprüfung setzt die inaktive Identität beim Testaufbau. Der produktive Zuordnungspfad und das Audit entscheidender Handlungen folgen dem Schnitt aus §1. |
| V-4 | Geschlossen | Der Test misst das an den Warteaufruf tatsächlich übergebene Budget bei unverstrichener monotoner Zeit. Das Testorakel verlangt unabhängig von der Implementierungskonstante genau 1.000.000.000 ns. Der getrennte Blockadefall prüft die reale Abweisung und Unterbrechung des Providers. |

## Prüfumfang und Gegenproben

Die Fixes für Abweisungslog und Wartebudget liegen auf `a0af12b4`, `6883a03e` und `57db29fa`.
`0668c5ba` ergänzt den Dateiplan. `blf/core/blf-security/src` und `DurchstichTest.kt` stimmen mit
der Implementer-Kopie bytegleich überein. Das wurde anhand ihrer Git-Objektkennungen geprüft.

Die Gegenproben M2 bis M5, M8 und M9 aus der Erstverifikation bleiben auf die jeweils unveränderten Bedingungen
und Orakel bezogen. M1 prüfte die Identitätsschranke. Die Schranke steht an derselben Stelle und ihr Fall verlangt
zusätzlich den Logeintrag und scheitert sofort bei einem Provider- oder Policy-Aufruf. M6 prüfte die grobe
Wartegrenze mit real blockierendem Provider. Die Bedingung verwendet weiterhin eine monotone Systemuhr und die
Wartefunktion reicht Nanosekunden an `FutureTask.get` weiter. M7 blieb zuvor bei einer Verdopplung auf zwei
Sekunden grün. Die Nachprüfung wiederholt diese Mutation auf dem integrierten Stand.

| Gegenprobe auf `e38f43e4` | Beobachtung |
|---|---|
| Abweisungslog auslassen und `ACCESS_DENIED` beibehalten | Genau 1 von 26 Tests rot. Der korrelierte Logeintrag fehlt, nachdem der Aufrufer `ACCESS_DENIED` beobachtet hat. |
| Wartebudget von 1.000 auf 2.000 ms ändern | Genau 1 von 26 Tests rot. Erwartet wurden 1.000.000.000 ns, übergeben wurden 2.000.000.000 ns. |

Die Gegenproben liefen in einem Wegwerfklon über `make test` mit begrenztem Testaufruf für
`SecurityTest` auf dem gepinnten JDK 21. Der integrierte Gate-Lauf prüfte beide JDKs.

## Integrierte Nachweise

- `make gates` auf `e38f43e4` endete mit Exit 0. `SecurityTest` meldet 26 grüne Fälle je JDK.
  Alle 556 Port-Vertragsfälle und die Selbstprobe des Stempelchecks waren grün.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten
  auf `e38f43e4` jeweils mit Exit 0.
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

**Ergebnis:** Die drei Lieferpunkte sind auf dem gemeinsamen Stand bestätigt. V-1, V-2 und V-4 sind
geschlossen. Die Verifier-Klone sind entfernt.
