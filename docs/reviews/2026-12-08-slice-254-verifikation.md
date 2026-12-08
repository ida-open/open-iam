# Verifikation slice-254 — RecordStore für die Installation — 2026-12-08

**Rolle:** Verifier nach `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Stand:** `e38f43e4` auf `main`, fachlich geprüft im unveränderten getrennten Klon.
**Modell:** Codex · **Datum:** 2026-12-08.

**Grundlage:** Slice-Plan §1–§6 und die unabhängigen Review-Berichte vom 2026-12-08.
Die fachliche Prüfung folgt SPEC-357 Nr. 2 a), SPEC-446 Nr. 2, Nr. 3 a) und Nr. 5 sowie SPEC-532.
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

## DoD und Entscheidungen

| Nr. | Zusage | Nachweis | Ergebnis |
|---|---|---|---|
| 1 | Geltungsräume in Port, Aufrufern, Testdoubles und Vertragsfällen. Erneuerter Signaturstand. | `RecordStore` und `tools/repo/ports/signaturstand.txt` führen `TenantId?` für `get`, `insert`, `insertIfAbsent`, `update`, `delete`, `find` und `count`. `eraseTenant` behält `TenantId`. Der vorhandene Konstruktor von `RecordContractTable` bleibt erhalten. Der öffentliche Fall PERS-CT-18 und die Memory-Gegenprobe belegen die Installationsform. Der Slice trägt die Signaturänderung nach M2. Das Prüfskript von `make port-signaturen-check` bestätigt den Stand im getrennten Klon. | Bestätigt |
| 2 | Deklarierte Installationssätze und Mandantensätze in derselben PostgreSQL-Transaktion. Abweisung falscher Paarungen und Installationsnamen vor SQL. | `PostgresRecordStore.connectionFor` prüft die Paarung von `tenantId` und Tabellenpräfix sowie die Menge der tatsächlich eingebundenen Modulnamen vor dem Zugriff auf die Transaktionsverbindung. `RecordstoreUndMandantensatzTest` führt alle sieben Operationen aus, beobachtet die Installation aus zwei Mandantenkontexten und prüft Commit und Rollback mit beiden Satzformen. Die Mandantenfälle prüfen weiterhin Schlüssel, Listen, Zählung und Partitionierung. `PostgresSchemaDurchstichTest` weist die physisch vorhandene Adaptertabelle `blf_installation_audit_event` nach und beobachtet `ScopeViolation` für den Zugriff über den RecordStore. Er prüft auch den Zugriff ohne eingebundene Modulressource. | Bestätigt |
| 3 | Repo-weite Gates und drei Durchstiche. | `make gates` prüfte 556 Portfälle und die Stempel. Alle drei Durchstiche endeten mit Exit 0. | Bestätigt auf `e38f43e4` |
| 4 | Unabhängiges Review, Verifikation und Closure-Notiz mit Lerneintrag. | Nachschau bestätigt F-1 und F-3 und ordnet F-2 `slice-059` zu. `e38f43e4` korrigiert F-4 und F-5. Dieser Bericht hält die unabhängige Verifikation fest. Closure-Notiz und Lerneintrag folgen im Slice-Plan. | Review und Verifikation liegen vor |

## Gegenproben und Befunde

| Gegenprobe | Beobachtung | Planbezug |
|---|---|---|
| Gemeinsame Prüfung der Paarung am Adapter zurücknehmen | `RecordstoreUndMandantensatzTest` meldet einen Fehler. Die erste falsche Paarung erreicht die Schlüsselaufbereitung und wirft `IllegalArgumentException` anstelle von `ScopeViolation`. | §2 Nr. 2, §6 |
| Prüfung der Menge gebundener Modulnamen zurücknehmen | Der Test an der physisch vorhandenen Audit-Tabelle meldet das Ausbleiben von `ScopeViolation`. Auf dem integrierten Stand läuft dieselbe Tabellenprobe mit dem Namenswächter. | §2 Nr. 2, F-1 |
| Memory-Adapter weist sämtliche Installationszugriffe ab | `ContractViolationTest` beobachtet auf JDK 21 und 25 den erwarteten Fehler an PERS-CT-18. Die entsprechende reguläre Suite bestätigt den Fall. | §2 Nr. 1, F-3 |

Die Rotläufe sind anhand der JUnit-Protokolle der Implementierung geprüft. Die nachfolgenden Adapter- und
Teständerungen erhalten die geprüfte Paarung und die Probe gegen die echte Adaptertabelle. Der integrierte Stand
enthält die automatisierte Memory-Gegenprobe.

`eraseTenant`, Schemaressourcen für Bestandswege und die Sperre fehlender Schlüssel verbleiben gemäß §1 bei den
dort benannten Folgeslices. Für vorhandene Datensätze trägt PostgreSQL die Zeilensperre. Für fehlende Mandanten- und
Installationsschlüssel führt `slice-059` die Sperre und den Nachweis gemäß
[CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-7. Jede der geprüften Lieferzeilen ist mit
diesen Grenzen vereinbar. Der gebundene Installationspfad erfüllt den entsprechenden Eingang für `slice-249`.
Dessen Plan §3 weist die Port-Anpassung noch als Arbeit aus, §4 setzt die gelieferte Signatur bereits voraus. Der
Konkurrenznachweis für Claims auf fehlenden Schlüsseln benötigt die Sperre aus `slice-059`.

**Ergebnis:** Die Lieferpunkte sind auf `e38f43e4` bestätigt. Die verbleibende Sperrgrenze ist `slice-059` zugeordnet.
