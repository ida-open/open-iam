# Verifikation slice-255 — Rechte- und Paketzähler in PostgreSQL

**Rolle:** Verifier · **Datum:** 2026-12-08 · **Stand:** `e38f43e49b97febeecfe83f351c2d4812fef5275` auf `main`.

**Gegenstand:** `slice-255`, integriert durch `c2eb8b5d`, `5bcf73e7`, `cc55cbba` und `9daa6278`. DoD und Risiken
nach §§2, 5 und 6 des Slice-Plans. Grundlage sind `SPEC-386` Nr. 6, `SPEC-441` Nr. 3 und `SPEC-301` Nr. 5 b),
[ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

## Plan-vs-Code und DoD

| Zusage | Nachweis am integrierten Stand |
|---|---|
| `READ`, `SHARED`, `EXCLUSIVE` und `ADVANCE` je Mandant und fachlichem Zähler | `PostgresCounterStore` bildet `RIGHTS` auf `blf_policy_revision` und `PACKAGE` auf `blf_package_counter` ab. `READ` liest ohne Advisory-Sperre. Die übrigen Modi halten die passende Transaktionssperre. `ADVANCE` prüft `expected` gegen den Vorzustand und liefert den neuen Stand. Der Datenbankfall prüft für beide Zählerarten außerdem Konflikte in allen Modi und Sichtbarkeit eigener Schreibvorgänge bis zum Rollback. |
| Batchgrenze und Geltungsraum | Der PostgreSQL-Fall belegt die Abweisung von 0 und −1, das Batch-Ergebnis 2, 1, 0 über beide Tabellen, die Abweisung des Fremdmandanten und den unveränderten Stand im Fremdmandanten. Der Löschlauf nach `SPEC-301` Nr. 5 b) nimmt die ausschließliche Rechtssperre vor jedem Batch. |
| Vorrang, Wiedereintritt und unabhängige Schlüssel | `PostgresCounterStoreDurchstichTest` belegt `PERS-CT-02` auf PostgreSQL und beobachtet beide wartenden Transaktionen in `pg_locks`. Der Halter kann erneut eintreten. Der wartende `EXCLUSIVE`- bzw. `ADVANCE`-Zugriff hält den späteren geteilten Zugriff bis zur Freigabe zurück. Drei getrennte Fälle halten die Sperre auf einem Schlüssel und lassen die andere Transaktion bei geändertem Mandanten, Paket oder Zählertyp fortfahren. |
| Grenze zu anderen Slices | Die Nutzung in den produktiven Schreibpfaden bleibt bei deren Anbindung. Die Skalierungsmessung folgt in `slice-049` nach der Anbindung durch `slice-263`. Zeilensperren der Objekt- und Record-Speicher verbleiben bei deren Slices. Keine der DoD-Zeilen greift diese Arbeiten vor. |
| Unabhängiger Review und Risiko | Die unabhängige Nachschau schloss F-1 bis F-4. Der Datenbanktest belegt die tatsächliche Wartefolge, die Gegenprobe belegt die Empfindlichkeit des Orakels. |

## Belege

- `make gates` auf `e38f43e4`: Exit 0. Der Gradle-Lauf meldete `BUILD SUCCESSFUL in 12m 47s`. `make contract-test`
  bestätigte 556 von 556 Fällen, `make stempel-check` war grün.
- `make durchstich` auf `e38f43e4`: Exit 0, 86 Fälle ohne Fehler oder Skip. Die Zählersuite meldet sechs Fälle ohne
  Fehler oder Skip.
- `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf `e38f43e4`: je Exit 0. Die XML-Berichte
  zeigen 13 Keycloak-Fälle sowie einen Fall für den ganzen Weg, jeweils ohne Fehler oder Skip.
- Implementer-Lauf und drei Durchstiche auf Vorschau-Stand `70bec478`; dessen Zählerimplementierung und Testklasse
  liegen
  bytegleich im integrierten Stand. Im Grundschema ergänzt der integrierte Stand die beiden Auditfelder
  `rule_package_id`
  und `rule_package_version`; die zwei Zählertabellen sind gleich.
- Die erste isolierte Gegenprobe trifft die Prüfung von `expected`, die Batchgrenze und die beobachtete Warteposition.
  Drei ergänzende isolierte Gegenproben auf dem korrigierten Code: ausgelassener `EXCLUSIVE` und aufgehobene
  Limitprüfung lassen zwei Fälle
  scheitern, das Zusammenlegen von Schlüsseldimensionen drei, die Änderung der benutzten Schemaspalte alle sechs.
- Der unabhängige Review-Nachschau-Bericht vom 2026-12-08 bestätigt den korrigierten Stand und die Gegenproben.

## Verdikt

Die technischen DoD-Punkte sind auf `e38f43e4` erfüllt. Der unabhängige Review und die vier Pflichtläufe
sind belegt. Der Planner kann Closure-Notiz, Lerneintrag und den Ausgang des Risikos dokumentieren und den
Slice in `done/` überführen.
