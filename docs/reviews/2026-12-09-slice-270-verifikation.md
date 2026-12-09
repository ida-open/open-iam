# Verifikation von Slice 270

**Rolle** Verifier · **Datum** 2026-12-09 · **Prüfgegenstand** `5cc8d3b1bb034ee67414052bea1e0f48388b5e4d`.
[ADR-0097](../plan/adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md) ·
[ADR-0034](../plan/adr/0034-migrationsschritt-generator-d-migrate.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

## Generator, Bezug und Wiederholung

Die bisher im Durchstich verwendete Version 1.17.0 wurde auf das JVM-Image `1.18.0` mit OCI-Index-Digest
`efa3c192dce8b9788dcd20c57c29ef3f814a6038f251054cfee6959ff090aa10` umgestellt. Der gepullte Digest,
Registry-Tag und Pin stimmen überein. P7 fand in Release-Assets, GitHub-Attestierungen und cosign keine
prüfbare Signatur. Die SLSA-Provenienz im Image-Index ist unsigniert. P12 hat keine Kerby-Datei gefunden.
Die direkte SnakeYAML-Engine-Abhängigkeit nutzt die bereits geprüfte Version 2.10. Die Prüfsummendatei
musste dafür nicht erweitert werden. Die Wiederholungsproben P1, P3, P5 und P7–P12 liefen mit den
Originaleingaben und dem neuen Image. P11 weist den erwarteten PostgreSQL-Katalog, `ON DELETE RESTRICT`
mit SQLSTATE `23001` und `UNKNOWN_SCHEMA_KEY` mit Exit 3 für alle drei strengen Schemabefehle nach.
Rohprotokolle und Prüfsummen liegen unter `/tmp/open-iam-dm118-verify.isrNCn/beleg/`.

## Rotfälle und Überprüfung der Korrekturen

Der erste produktive CLI- und Durchstichversuch auf `2c6c73921` wies einen gültigen Generatorbericht ab.
Der echte Bericht nennt den Dialekt `POSTGRESQL`. `846afaea7` übernimmt die wirkliche Form und prüft je
Typänderung den Generatorbeleg `PG_TYPE_CONVERSION_APPLIED` mit der Operation-ID für
`text-to-json-string`. Beide CLI-Targets liefen auf diesem Stand im getrennten Probe-Klon. Die SQL-Abfrage
beobachtete den Altwert `{}` nach der Installation als JSON-String in einer JSONB-Spalte.

Die dadurch wieder erreichbare Altbestand-Fixture scheiterte auf `846afaea7` beim Altwert-Insert in der
alten VARCHAR-Spalte. Im kontrollierten PostgreSQL-19-Vergleich für dasselbe Mandanten-/Wertepaar werden
2.673 bis 2.680 Zeichen im alten B-Baum angenommen und im JSONB-B-Baum mit SQLSTATE `54000` abgewiesen.
`e87efdb53` setzt den Fixture-Wert auf 2.676 Zeichen. Der tatsächliche Treiberwechsel, die Migration und
beide Keycloak-Testpfade haben in diesem Commit kein Delta. Das Rohprotokoll der Längengegenprobe liegt
unter `/tmp/open-iam-slice270-verifier-final.uMiLz2/btree-probe.log`.

Der erste Vollgate-Lauf in einem frischen Klon auf `2c6c73921` lief 706 s. Alle Testeinheiten bestanden und
42 Teststempel änderten sich. SOLID wies `RegisteredObjectProperty.physical` wegen zyklomatischer
Komplexität ab. `5cc8d3b1b` zieht die vollständige Text-Wertunterscheidung als eigene Methode heraus.
Die vier Zweige verwenden die bisherigen Rückgabewerte und Bedingungen. Auf dem korrigierten Stand meldete
der enge SOLID-Sensor null Befunde.

## Durchstiche des Kandidaten

Der vollständige PostgreSQL-Durchstich auf `e87efdb530d0083fbb693645c4c8840defb0013e` endete mit Exit 0.
Die XML-Berichte zählen 203 Tests in 33 Suites ohne Fehler, Fehlschläge oder übersprungene Tests. Der
Lauf belegte die echte Registry-Migration mit Katalogbindung, Rücknahme der gestörten Transaktion, Erhalt
der Altwerte und Historie, Marker-Roundtrip, `COLUMN`-Seitengrenze und genaue Eindeutigkeit bei Kollision
und Konkurrenz. Der vollständige Lauf liegt unter
`/tmp/open-iam-slice270-root.x1SWES/candidate-durchstich-final.log` .

Die ersten Keycloak-Durchstiche nutzten denselben exakten Commit in einem getrennten Klon. Beide endeten mit
Exit 0. Die gesicherten XML-Berichte zählen 13 Tests für `make durchstich-keycloak` und einen Test für
`make durchstich-ganzer-weg`, jeweils ohne Fehler, Fehlschläge oder übersprungene Tests. Die Keycloak-Probe
im frischen Klon dauerte 144 s insgesamt, davon 58 s für den Gradle-Testlauf. Der folgende ganze Weg dauerte
52 s insgesamt, davon 13 s für den Gradle-Testlauf. Der PostgreSQL-Testlauf auf dem erwärmten Klon dauerte
3 min 3 s laut Gradle. Die Dauern beschreiben verschiedene Testumfänge und den beobachteten Laufzustand.
Die Compose- und Build-Anteile erlauben daraus keinen Leistungsvergleich der Implementierung. Die beiden
Durchstiche wurden auf `5cc8d3b1b` im erwärmten Klon wiederholt. Beide meldeten Exit 0. Die XML-Berichte zählen
13 und einen
Test ohne Fehler, Fehlschläge oder übersprungene Tests. Der Keycloak-Durchstich dauerte 78 s insgesamt
(Gradle-Testlauf 26 s), der ganze Weg 62 s (Gradle-Testlauf 15 s).
Der vollständige PostgreSQL-Durchstich auf `5cc8d3b1b` meldete ebenfalls Exit 0 und 203 Tests in 33 Suites
mit null Fehlern, Fehlschlägen und Skips. Die Registry-Upgrade-Suite bestand in 10,874 s. Der gesamte
Gradle-Testlauf dauerte 3 min 12 s. Rohlog `/tmp/open-iam-slice270-root.x1SWES/candidate-durchstich-solid.log`.

Der synthetische Vorlauf zeigt den passenden PostgreSQL-Ausdrucksindex bei erzwungenem Indexplan.
Die Kandidatenfälle prüfen die fachlich korrekte Auswahl vor der Seitengrenze. Der Upgrade-Plan bindet die
Kataloge und Indexänderungen für den Registry-Bestand. Die vollständige Flyway-Komposition
und der Paritätsnachweis der Kompositionen gehören zum vorgesehenen späteren Wellenpfad.

## Vollgate und Übergabe

`make gates` auf `5cc8d3b1bb034ee67414052bea1e0f48388b5e4d` lief von 04:38:47 bis 04:40:19 UTC
und endete mit Exit 0. Architektur und SOLID meldeten null Befunde, `contract-test` 556 PASS und null FAIL.
Die Stempel-Selbstprobe bestätigte 254 erwartete Ergebnisse ohne Abweichung. 37 von 44 stempelbaren Einheiten
konnten auf ihre gültigen Ergebnisse zurückgreifen. Gegenüber dem frischen Klon lag der Umlauf mit vorhandenen
Build-Ausgaben und übernommenen Stempeln bei 92 s. Die beiden Laufzeiten umfassen unterschiedliche Arbeit.
Rohlog `/tmp/open-iam-slice270-verifier-final.uMiLz2/gates.log`.

Der Gate-Klon `/tmp/open-iam-slice270-verifier.b2NkYt/repo` blieb auf dem geprüften Commit. Er wurde mit
43 durch die Prüfungen erzeugten Stempeländerungen und den unveränderten Dateien
`.harness/state/gates-passed.head` und `.harness/state/gates-passed.diffsha` übergeben. Der bestätigte Diff-Hash
lautet `3376cdc3cabcf7ef062dc8bf457393651e3087b46dd1bec7278df2bab190a3fb`.

**Verdikt.** Die technische DoD und die erforderlichen Laufnachweise sind erfüllt. Die Closure hält die
Erkenntnisse zum tatsächlichen Generatorbericht und zur B-Baum-Grenze fest und ordnet die vollständige
Kompositionsmigration dem vorgesehenen Folgepfad zu.
