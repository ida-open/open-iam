# Verifikation slice-252 — Audit-Schreibpfad — 2026-12-08

**Rolle:** Verifier nach `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Stand:** `9c8a3a56` auf `main`, geprüft im unveränderten getrennten Klon.
**Modell:** Codex · **Datum:** 2026-12-08.

**Grundlage:** Slice-DoD, die drei Code-Review-Berichte zu `slice-252`, SPEC-123, SPEC-222, SPEC-352,
SPEC-354, SPEC-441 Nr. 2 und 7, SPEC-470 Nr. 4, SPEC-480,
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Zwischenstand:** Die Lieferpunkte des Schreibpfads sind fachlich belegt. Der integrierte Gate-Lauf ist rot.
Der Slice ist auf diesem Stand nicht zur Closure bestätigt. Die Nachprüfung folgt auf dem Korrekturcommit.

## DoD und Entscheidungen

| Nr. | Zusage | Nachweis | Ergebnis |
|---|---|---|---|
| 1 | Getrennte Mandanten- und Installationsketten, Rollback, feste Installationswurzel, eindeutiger Kopf und konkurrierender Append. | `ChainedAuditWriter` leitet die Wurzeln getrennt ab. Der Adapter prüft den Geltungsraum vor JDBC und die gebundene Installations-ID samt Wurzel vor `seal`. Postgres-Fälle rollen beide Ketten vor und nach der ersten Kopfbindung zurück. Die Kopf-Constraints weisen eine zweite Zeile ab. Die Konkurrenzprobe beobachtet `SELECT … FOR UPDATE` über `pg_blocking_pids` und prüft drei lückenlose Kettenglieder. | Fachlich bestätigt |
| 2 | Kanonische Rohwerte, Zeit, Verkettung und Fortsetzung eines Altstands ohne Neusiegelung. | Der Test rekonstruiert den Hash aus SQL-Spalten und kanonischen JSON-Textgruppen mit eigenem Fixture-Kanonisierer. Er prüft die exakte Zeit auf Millisekunden und die Gruppen `governance`, `drift` und `policyChange`. U+0000 bleibt in der eingebetteten Governance und Installations-Payload als JSON-Escape gespeichert und ergibt nach dem Lesen den ursprünglichen Wert. Ein eigenes Altschema hat zunächst weder `policy_change` noch `payload`. Der bestehende Hash und alle Werte der Altzeile bleiben beim additiven Upgrade erhalten. | Fachlich bestätigt |
| 3 | `make gates` und drei Durchstiche auf dem verifizierten Stand. | `make gates` auf `9c8a3a56` endet im Gradle-Testschritt mit Fehler. Zwei SQL-/Meldungsorakel und ein Scope-Orakel scheitern auf beiden JDKs. Die seriell geplanten Durchstiche wurden dadurch auf diesem Commit nicht gestartet. | Offen nach Korrektur |
| 4 | Unabhängiger Review und Verifikation, Lerneintrag und Risikoausgang. | Drei Review-Berichte liegen zur Übergabe vor. Diese Verifikation hält die fachlichen Belege und das fehlende Gate fest. Closure-Notiz, Risikoausgang und Register-Sichtung stehen im Slice noch aus. | Teilweise |

Die DoD-Zeilen setzen keinen Cursor-, Prüfpunkt- oder Archivlesepfad voraus. Die Ausgabe des produktiven Schreibpfads
wird in der PostgreSQL-Probe aus Rohspalten gelesen. `slice-253` trägt die gekoppelte Speicherung und Rekonstruktion
der direkt in SQL-Textspalten geschriebenen Fachkennungen mit U+0000. Diese Grenze steht im Plan und ist durch
`a87715aa` als Folge-DoD verankert. Das NUL-Ergebnis für eingebettete JSON-Gruppen gilt unabhängig davon.

## Übertragene Positiv- und Rotbelege

Die integrierten Änderungen sind `a3de221f` und `b3339cc7`. Die geprüften Git-Objekte für
`PostgresAuditLog.kt`, `ChainedAuditWriter.kt`, `AuditJson.kt`, `SecurityTest.kt`, den neuen
Audit-Durchstich, das Alt-DDL, die Komposition und das Referenz-DDL entsprechen dem Stand `a05cd833`
aus der letzten unabhängigen Nachschau. Die übrigen Änderungen vor der Integration betreffen andere Abschnitte
des Grundschemas und des Speicheradapters, darunter CommandStore und TenantRegistry. Deshalb werden die
Durchstiche auf dem integrierten Stand neu ausgeführt.

| Prüfung | Beobachtung |
|---|---|
| PostgreSQL-Positivprobe aus dem Implementer-Handoff | Drei Audit-Fälle grün. Getrennte Köpfe und Rückrollen, Altstand und konkurrierende Appends wurden beobachtet. |
| Entfernen der Kopfsperre | Genau ein Fall von 89 rot. Die Diagnose meldet, dass der zweite Append den vorhandenen Kettenkopf ohne SELECT-Sperre erreicht hat. |
| Entfernen der Fortschreibung des Kopfes | Genau der kombinierte Audit-Fall rot. PostgreSQL weist die beim nächsten Append wiederverwendete Sequenz im Primärschlüssel der Installationsereignisse ab. |
| I-JSON-Eingangsgrenze | Der Unit-Fall liefert Zahlwerte außerhalb der exakten Grenze, isolierte Surrogatwerte und einen ungültigen Schlüssel in einem beim Kanonisieren entfallenden Feld. Der Zähler des Audit-Doubles bleibt nach jedem ungültigen Paket auf dem vorherigen Stand. Der DB-Fall bestätigt das Zurückrollen eines bereits geschriebenen Effekts bei zu großer Zahl. |

Unabhängig nachgerechnet wurden die SHA-256-Werte für die Alt-Mandantenwurzel `635b4cc6…fb3fd`, den alten
Ereignisvektor `eaa27b33…be481`, den Installationsvektor mit NUL `51c8d27c…e66b0`, die größte exakte
I-JSON-Ganzzahl im neuen Schreibpfad `4fb78f87…209b7` und die vorbestehende Kodierung einer größeren
Alt-Ganzzahl `e35df0f2…02a68`. Die Prüfung verwendet unabhängig erzeugte sortierte JSON-Bytes für die vorliegenden
ASCII-Schlüssel und Ganzzahlen. Die letzte Zahl gehört allein zur Kompatibilitätsprüfung für bestehende Hashes.

## Integrierter Gate-Befund

- Der Drift-Fall in `PostgresAuditLogTest` verlangt den alten SQL-Substring ohne `policy_change` und
  `payload`. Die Position des Drift-Parameters bleibt 21.
- Der Test eines fremden Mandantenentwurfs verlangt den alten Text der neutralen Fehlermeldung. Die Klasse der
  Ausnahme und die Prüfung vor dem Ereignis-INSERT sind erhalten.
- Der Scope-Test in `SecurityTest` verwendet keine Installation-ID. Bei einem Installations-Append erreicht er
  deshalb den nach SPEC-354 vorgesehenen Konfigurationsfehler vor der Entwurfsvalidierung. Der Test für einen
  mandantengebundenen Entwurf unter Installations-Scope braucht eine gültig konfigurierte Installation-ID.

Auf dem Korrekturstand folgen der genaue Gesamtexit von `make gates`, `contract-test` und `stempel-check`
sowie je ein erfolgreicher `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`.
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

Der getrennte Leseklon wurde nach der Prüfung entfernt. Die zugehörigen Review-Berichte und Laufprotokolle sind
erhalten.
