# Verifikation · slice-249 · 2026-12-08

**Rolle** Verifier · **Hauptstand** `e440496e90a47bdc5eeac8151b22e094b43a7f9e` · **Herkunft**
`f7ecb6cb066fcd3bf82d981ebc1e7e1aaa5a67b9`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität bestätigt. Die dokumentarischen Closure-Schritte stehen
unten.

Geprüft im unabhängigen, sauberen Leseklon gegen die DoD, SPEC-357, SPEC-446, SPEC-300, SPEC-366,
[ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) und die unabhängigen Code-Reviews R1
bis R3. Die Quellen aus `f7ecb6cb` sind auf dem Hauptstand in 17 von 21 geänderten Dateien bytegleich. Die vier
gemeinsamen Dateien sind `harness/README.md` , `Basiskomposition.kt` , `BasiskompositionTest.kt` und
`tools/repo/ports/signaturstand.txt` . Die gemeinsame Komposition ergänzt den registrierten Attribut-Snapshot und
dessen skalare Korrelationsprüfung vor der Verwendung eines Ziels. Die Zielhülle bezieht die Zugangsdaten danach aus
der übernommenen Betreiberbindung. Die Testdatei und der Signaturstand enthalten beide Änderungen. Der in R3
beanstandete Replikat-Restore steht im PostgreSQL-Sensor, der seinen Test tatsächlich fährt.

Die statische Prüfung erfolgte auf dem Hauptzweig-Vorgänger `af1375fa318f9392820c3b99acae3b632f879543` . Der erste
Lauf von `make gates` endete dort mit Exit 2, weil die Korrelationsprobe in `BasiskompositionTest.kt` noch
`ZielKonfiguration(emptyList())` übergab. Der einzige Diff zu `e440496e` setzt im selben Test
`requiresSecrets = false` für das bereits an den Provider gebundene Testziel. Der Prüfungspfad erreicht damit die
unveränderten Assertions für `CONNECTOR_CONFIGURATION_INVALID` und `correlation.sourceAttributeId` . Produktivcode
und alle drei Durchstich-Quellsätze sind bytegleich. Die unabhängige XML-Nachschau auf `e440496e` sieht in beiden
Referenz-Testtasks jeweils 13/13 grün, einschließlich der korrigierten Korrelationsprobe.

## Plan, Code und beobachtete Nachweise

| Zusage | Verifikation |
|---|---|
| Vollständige Betreiberübernahme, kanonische Claims, Audit und Rechte | `AdoptOperatorBindings` plant anhand des vorhandenen Stands, nimmt den passenden Rights-Lock zu Beginn des Schreiblaufs und prüft Mandantenzustand, Standversion und Lockmodus unter Sperre erneut. Die drei kanonischen Vorräume werden als JSON-Arrays und SHA-256 im Installationsbereich belegt. `secretRefs` und `referenceSecretRefs` teilen den Vorrat. Ein fremder Inhaber führt zu `OPERATOR_BINDING_INVALID` und bereinigtem `REJECTED` im Aufrufmandanten. Der angenommene Stand, die Claims und das Erfolgs-Audit liegen in derselben Übernahmetransaktion. Der PostgreSQL-Fall liest `bindingChange` über die Auditkette. Ein unveränderter Vollstand spart Version und Audit. Die Quellprofil-Validierung sowie SingleHolder-Deklaration, -Änderung und -Entzug sind am Übernahmepfad gebunden. Der unveränderte Vollstand mit Erklärung warnt weiterhin. |
| Konkurrenz, Rückrolle, Freigabe und Zielentfernung | `OperatorBindingPostgresTest` führt die Vertragsfälle am produktiven PostgreSQL-Port. Geprüft sind die drei Wertarten, gemeinsamer Secret-Claim, zwei konkurrierende Mandanten, Claim-Freigabe nach letztem Verweis, Rückrolle beim Erfolgs-Audit, auf den Mandanten begrenzte Freigabe, Rechtefortschritt und Zielentfernung mit demselben `tx` samt Ersatz, Rückrolle und unaufgelöster Entfernen-ID. Der Ortskonflikt belegt den W003-Anteil von SEC-45. Replikat-Restore entwertet den persistenten Stand auch bei vorheriger lokaler Bereitschaft. |
| Keycloak-Zugang und Dokumentation | Die Betreiberangabe erfolgt nach Schema- und Mandanteninitialisierung. Die Betreiberanleitung `docs/user/komposition.md` dokumentiert `keycloakOperatorBinding` und die Referenz. `BetreibergebundenesZiel` prüft Zielmandant und statische Zugangsparameter vor der Übernahmeprüfung und löst den Secret erst im Connector für die autoritative Referenz auf. Version 0 bleibt fehlender Stand und damit retryable. Ein vorhandener Vollstand mit unpassender Bindung führt zu permanentem Konfigurationsfehler. Ein fremder Request-Mandant führt zu permanentem `SCOPE_VIOLATION`. Der Keycloak-Durchstich prüft Eindeutigkeit beim Standard über zwei Mandanten und danach die beiden getrennten expliziten Referenzen. |

## Sensoren und Gegenbelege

- `make gates` endete auf `e440496e` mit Exit 0. Die Gate-Datei `.harness/state/gates-passed.head` nennt denselben
  SHA. Die Testmatrix ist grün, SOLID meldet 0 Befunde, der Vertragssensor 556 PASS und 0 FAIL, die
  Stempel-Selbstprobe 254 erwartete Ausgänge. Der Testlauf übernahm 0/44 Stempel. 42 Testeinheiten und zwei
  Fixture-Stichproben liefen.

- Herkunft `e222ab06` PostgreSQL 160/160. Regression `599c6def` 12/12. Die XML liegen unter
  `/tmp/open-iam-slice-249-e222ab06-evidence` und `/tmp/open-iam-slice-249-599c6def-evidence/fokus-junit` . Der
  anschließende Herkunftsdiff vor Übernahme korrigiert die Sensorbeschreibung.
- Die drei fokussierten Gegenproben auf Basis `599c6def` wurden im Roh-XML gelesen. Beim abgebauten konkurrierenden
  Claim bleibt `OPERATOR_BINDING_INVALID` aus. Bei abgeschalteter Mandantengrenze bleibt `TENANT_UNKNOWN` aus. Bei
  der abgebauten lokalen Serialisierung bleibt der erwartete Timeout bis zur Freigabe des konkurrierenden Ablaufs
  aus. Je Probe genau ein beabsichtigter Fehler, Exit 2. Rohdaten `/tmp/open-iam-slice-249-599c6def-evidence` .
- Auf dem Hauptzweig-Vorgänger `af1375fa` endeten `make durchstich` , `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0. Das XML-Archiv enthält 160 PostgreSQL-Fälle, 13 Keycloak-Fälle
  und einen Ganzer-Weg-Fall, jeweils ohne Fehler und Skips. Die Nachweise sind auf den verifizierten Stand
  übertragbar, da der einzige Folgediff die Unit-Test-Fixture betrifft. Rohlog des ersten Gateversuchs
  `/tmp/open-iam-wave003-249-266-gates-af1375fa-fail.log` , Log des neuen Gate-Laufs
  `/tmp/open-iam-wave003-249-266-gates.log` , Durchsticharchiv `/tmp/open-iam-wave003-249-266-db.p3Ofcy` .

## Liefergrenzen und Ablage

Der Beleg zur Freigabe und zum Restore liegt an den Bindungsoperationen. W004 trägt die vollständigen
Eintrittspunkte des Lösch- und Initialisierungsworkflows. W005 trägt produktive IAM-Zielentfernung, Anwendung von
SingleHolder in der IAM-Policy und Gegenstellenprüfung bei Referenzverwendung in slice-250. Der LDAP-spezifische
SEC-45-Anteil bleibt bei slice-132. Für die Closure sind der Beleg in CO-002 und in der Roadmap, Lerneintrag,
Register, Risikoausgänge und Review-/Verifier-Berichte im Repo zu verankern. Die Paarungsprüfung gehört zur
Wellen-Closure.
