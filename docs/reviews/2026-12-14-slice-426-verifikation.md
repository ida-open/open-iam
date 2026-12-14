# Verifikation von slice-426 am 2026-12-14

**Gegenstand** · Plan und DoD von `slice-426`, Diff `33e02aa77..787eefaf2`.
Prüfstand `787eefaf2f6a0983fb39ff3ce1d9b481a67c3ef9` im separaten Arbeitsbaum auf `verify-slice-426`.

**Rolle** · Codex, Verifier gemäß `.claude/agents/verifier.md` und Baseline `v7.0.0` ·
`regelwerk/modul-11-verification.md`.

**Eingang** · `slice-426` §§1–7, `wave-011-testabdeckung` §5, `AGENTS.md` §§3 und 6,
`SPEC-545` Anm. 12, `SPEC-542` Anm. 10, der Erstbericht `7fa7f1d20` und die Nachschau `ea0569711`.
Geprüfte Entscheidungen:
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

## Plan und Diff

Der Diff umfasst 28 Kotlin-Dateien des Integrationsquellsatzes, den Slice-Plan, die generierte Matrix
und 15 Stempel- bzw. Messdateien. Ein eigener Abgleich über `git ls-files` und `git show 33e02aa77:<Datei>`
vergleicht alle 43 Kotlin-Quellen der drei Projekte nach Entfernen ihrer KDocs bytegenau. Keine Änderung an
Fallnamen, Annotationen, Rümpfen, Assertions oder den elf fallfreien Hilfsdateien. Die 32 Testdateien haben
insgesamt 151 Fälle. Vier der Dateien sind im Diff unverändert. `git diff --check 33e02aa77..787eefaf2` ist grün.

Quellfälle, KDoc-Tags (einschließlich Klassentags), `zuordnung.tsv`, `faelle.tsv` und die Ausnahmetabelle
stimmen auf den Schlüsseln Datei und Fall überein. 126 Fälle haben zusammen 143 Tag-Zeilen. Sechs Fälle beziehen
ihren Tag aus dem bestehenden Klassen-KDoc in `PostgresCounterStoreIntegrationTest.kt`. Die Differenz sind genau
die 25 Ausnahmen in §3, jeweils mit Begründung.

| Datei mit Fällen ohne Tag | Zahl |
|---|---:|
| `AuditLesepfadIntegrationTest.kt` | 1 |
| `BerechnungsstandUpgradeIntegrationTest.kt` | 4 |
| `KeycloakIntegrationTest.kt` | 1 |
| `NeutralesUpgradeIntegrationTest.kt` | 3 |
| `ObjektUndRelationsspeicherIntegrationTest.kt` | 2 |
| `PersistenzVertragsfaelleTest.kt` | 8 |
| `PostgresCommandStoreIntegrationTest.kt` | 1 |
| `PostgresOutboxStoreIntegrationTest.kt` | 1 |
| `PostgresRecordMigrationIntegrationTest.kt` | 3 |
| `RegistryObjectPortIntegrationTest.kt` | 1 |

§1 und die Grenzen von `slice-410`, `slice-419`, `slice-427` und `slice-428` sind eingehalten. Die DoD verlangt
keine der ausgeschlossenen Lieferungen. Der Diff lässt Hauptquellen, Fixtures, Compose, DDL, Werkzeuge, Gates, die Spec
und Accepted-ADRs unberührt. Die Test-Slices 338–341 und 347–350 tragen die neuen Fälle. Das Integrationsergebnis in
der Matrix trägt `slice-432`. Beide Generator-Eingänge halten ihren Hash. Der Diff enthält keinen E2E-Auslöser nach
`SPEC-542` Anm. 10 Nr. 7.

## Laufbelege

Die archivierten Belege stammen aus `.harness/state/runs/slice-426/nachschau/` im Implementer-Arbeitsbaum.
Die Verifikation hat dort Belege gelesen und im Prüf-Arbeitsbaum die Matrix sowie den Stempelcheck reproduziert.

| Beleg | Ausgang und Zuordnung |
|---|---|
| `make gates` | `gates.exit` ist 0. `gates-stand.txt`, `belege-stand.txt` und `gates-passed.head` nennen den vollen Prüfstand. `gates-passed.diffsha` und eine eigene Berechnung mit `tools/harness/working-tree-hash.sh` ergeben denselben Hash (unten). Das Protokoll enthält den grünen Stempelcheck und den Selbsttest der Abdeckung. |
| `make spec-abdeckung` | Exit 0, 1433 Fälle mit Kennung, 537 Festlegungen ohne Nachweis, 0 Formbefunde. Ausgangs-HEAD des Matrixlaufs `34180ff6b`, Matrix im Folgecommit `787eefaf2`. Der Diff zwischen beiden enthält ausschließlich Matrix und beobachtete Stempel bzw. Messdateien. Unabhängiger Lauf des Erzeugers mit der protokollierten Herkunft und den Testkit-Berichten ergibt bytegenau die eingecheckte Matrix und die archivierte Fallliste. |
| `make integration-test` | Exit 0, fünf Einheiten PASS. `integrations-stand.txt` nennt `34180ff6b`. Im Protokoll sind beide Gradle-Tasks `:integrationTest` ausgeführt, jeweils mit `BUILD SUCCESSFUL`. JUnit-XML und `integration-junit-summen.tsv` belegen 139 + 6 frisch gelaufene Fälle ohne Auslassung, Fehler oder Fehlschlag. |
| Stempelcheck | Eigener Aufruf des Rezepts `bash tools/repo/stempel.sh check` mit der Einheitenliste und den Integrationshüllen des belegten Laufs, ohne Docker. Exit 0, keine fehlende, ungültige oder nicht stempelbare Einheit. Die fünf Hashes wurden zusätzlich mit `integration-hash` nachgerechnet und stimmen mit Laufprotokoll und Commit überein. |
| `make umzugsbilanz` und Doku | Archivierter Sensorlauf Exit 0. Basis `33e02aa77`, je 2379 Fälle, 0 bilanzpflichtige Fälle und 0 Befunde. Doku-Prüfung mit 0 Befunden. |

Arbeitsbaumhash des Gate-Belegs am Prüfstand:

```text
1c7707d6b16e86b091f2f3935a328aa52e734f36b13cc31a79c789d242a69bbb
```

| Einheit | Ursprung im aktuellen Aggregat | Nachgerechneter Hash |
|---|---|---|
| `ddl-blf-archive-postgresql` | Stichprobe PASS | `0178b5abf2dcea3d5983d7bf9a70ebd2e839e85441456e89a182e7aff0b67999` |
| `ddl-blf-persistence-postgresql` | übernommen PASS | `660fe3ca9e76caa1585f94b37e2ecc419d6b4b0649082e34bd16463e31532039` |
| `integration-blf-archive-postgresql-jdk21` | übernommen PASS | `4e8573a1cec2efb58c51cca6771df090a6c2ee63299cc1b26d35554a2632cea5` |
| `integration-blf-persistence-postgresql-jdk21` | gelaufen PASS, 139 Fälle | `fb80cd1790ab1f87c7b789f5d393c49c8fcd268c77e4b106c0964da4957cc0d8` |
| `integration-open-iam-connector-keycloak-jdk21` | gelaufen PASS, 6 Fälle | `d39517ea6acab50827bb4c0da055e1fd8f7806491e636e340cafc2af940e4e31` |

Die Integrationseinheit des Archivs lief in `nacharbeit/integration-test.log` mit demselben Hash und PASS.
Die sechs Archivfälle sind durch das passende frühere Ergebnis gedeckt. Der aktuelle Lauf zählt 145 frische
Testfälle und eine DDL-Stichprobe. Die Test- und Integrationsherkünfte sind eigenständig. `herkunft-matrix.tsv`
führt u. a. Keycloak JDK 21 als `gelaufen PASS` mit dem Hash des Unit-Stempels `e1c78d29…`. Der Integrationsbericht
des Connectors enthält neun Vertragskennungen mit PASS, davon TGT-CT-11, TGT-CT-12 und TGT-CT-14 als Teil.

Die Fallliste führt `PERS-CT-14` als direkte Integration mit `nicht bewertet` und als Contract mit PASS.
`PERS-CT-16` kommt allein aus dem Vertragsbericht mit PASS. Beide Kennungen stehen in der eingerückten Tabelle
von `SPEC-441` Nr. 9. Die Integrationsberichte belegen den Lauf. Die Integrationstags bleiben in der Matrix gemäß
`SPEC-545` Anm. 12 Nr. 2 c) und der Entscheidung Nr. 3 c) ohne Passbewertung.
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Review-Befunde am Prüfstand

| Befund | Abgleich mit dem Fall |
|---|---|
| F-1 | `SPEC-220` Nr. 9 c) belegt die Abweisung des Verwaltungs-Realms. Der Fall prüft drei Schreibweisen in `readState`, `apply` mit `master` und den unveränderten Anfragezähler. Der KDoc führt `checkMapping` und den Fehler aus Nr. 1 a) als eigenen Vertrag. |
| F-2 | Der Keycloak-Vertragswrapper hat keinen Tag zu `SPEC-450` Nr. 10. Seine neun Einträge und drei Teilfälle stimmen mit dem JSON-Bericht überein. `slice-440` Nr. 6 führt die Kataloglücke. |
| F-3 | Der Rundlauf behauptet keine numerische Ordnung. `PERS-CT-16` erzwingt sie mit Schreibfolge 10, 2, 3 und Leseerwartung 2, 3, 10. |
| F-4 | Die Altform `durchstich-objekte.sql` provoziert die zweite Einfügung, das Orakel schließt `StoreViolation` aus. Der Fall trägt keinen Tag für das Fehlerverhalten und nennt im KDoc `UNIQUENESS_VIOLATED` aus `SPEC-441` Nr. 4 c). Der vorgeschlagene Träger ist noch offen (A-2). |
| F-5 | Die zusätzlichen Orakel der Vertragswrapper sind getaggt: die unabhängige UTF-8-Gleichheit der Testkit-Deklaration und das DDL- und Vertragsorakel mit sowie ohne explizites `RESTRICT`. Beide Varianten führen für Objekt- und Relationsspeicher `PERS-CT-04` mit PASS und jeweiliger Teilreichweite. |
| F-6 | Die drei Rollback-Tags nennen `SPEC-441` Nr. 2 a) und c). Die Assertions beobachten das Zurückrollen und den gemeinsam sichtbaren Zustand. |
| F-7 | Der CauseSet-Tag benennt `SPEC-441` Nr. 5 und den gespeicherten Wert, den das SQL-Orakel gegen die Eingabe hält. |
| F-8 | Der dritte Anlageversuch kollidiert am Principalpaar trotz anderer `key_id`. Der Tag zu `SPEC-349` Nr. 4 benennt nur das Paar. |
| N-1 | Der Rundlauf hält den vollständigen Prüfpunkt durch `assertEquals` im Lese- und Prüfpfad gemäß `SPEC-441` Nr. 7. Beide Signaturpfade verwenden `PruefpunktBytes.of`. Die gemeinsame Projektion könnte sich auf beiden Seiten gleich ändern. Der externe Vektortest hält getrennt davon die Bytes gemäß `SPEC-222` Nr. 2 c) mit festen Signaturen für Ed25519 und ECDSA, beide Geltungsräume, jeweils mit und ohne Gap. Die Prüfung erwartet bei einer Änderung der gespeicherten Signaturzeit um eine Nanosekunde `false`. |
| N-2 | Beide KDocs benennen Pfad und beobachtetes Verhalten. `slice-440` Nr. 4 ist für `readState` auflösbar und braucht die ausgewiesene Ergänzung zu `apply`. `slice-448` führt die Doppelanlage in der Altform noch an keiner Stelle (A-2). |

## DoD und offene Punkte

| Punkt aus §2 | Stand |
|---|---|
| Tags und Ausnahmen | Fallmenge und Tag-Form bestätigt. Eine zusätzlich prüfende Assertionengruppe ist ohne passenden Tag (V-1). Die 25 Ausnahmen sind fallgenau in §3 begründet, der Ablageort aus der DoD steht noch aus (A-1). |
| Matrix nach dem letzten Merge von `main` | Für den Prüfstand reproduzierbar. `33e02aa77` ist sein Vorfahr auf `main`; danach enthält der Slice-Zweig keinen weiteren Merge. `main` steht bei der Verifikation auf `dc37976f9`; nach Zusammenführung Matrix neu erzeugen. |
| Gates, Integration und Stempelcheck | Am Prüfstand erfüllt. Die beiden neu geschriebenen Integrationsstempel sowie die drei weiter gültigen Einheiten sind nachgerechnet und durch das Protokoll gedeckt. Der Gate-Nachweis gilt für den geprüften Baum. |
| Unabhängiges Review | Beide Reports liegen als eigene Commits vor. Die Closure übernimmt sie unter `docs/reviews/`. |
| Doku-Update bei öffentlichem Vertrag | Entfällt. Der Slice ändert Zuordnungen und Belege vorhandener Fälle. |
| Closure-Notiz mit Lerneintrag | Offen. §7 verweist auf §3 und erwartet Lauf-, Review- und Verifikationsbelege. |
| Beobachtungs-Register | Offen. Die Klasse der Reichweite eines Tags und der fehlende Abweichungsträger gehören in den Closure-Ausgang. |
| Ausgang je Risiko aus §6 | Offen. Besonders Zuordnungsurteil, Matrixstand nach Merge und Laufbedingungen belegen. |
| Drei Paarungen | An der Wellen-Closure zu prüfen. |

**V-1 · Tags eines Falls unvollständig.** Der externe Vektortest in
`AuditCheckpointSignaturenIntegrationTest.kt` belegt neben `SPEC-222` Nr. 2 c) auch `SPEC-441` Nr. 7.
`saveAndRead` vergleicht den vollständigen Prüfpunkt mit der Eingabe in beiden Speicher-Lesepfaden,
einschließlich `Readable(checkpoint)`, für Mandant und Installation. Eine Speicherung mit verändertem
Feld würde bereits vor der Signaturprüfung an der Feldgleichheit scheitern. Die DoD und Wellenregel §5 Nr. 11
verlangen für beide Festlegungen einen Tag. Den Speicherteil am Vektortest taggen, anschließend Matrix und
betroffene Stempel durch die zuständigen Läufe aktualisieren. Die Fallzahl und die Zahl der ungetaggten Fälle
bleiben gleich, die Zahl der Tag-Zeilen steigt um eine. Die Klasse „Bestandsfall ohne Kennung bleibt ohne Nachweis“
aus F-5 kehrt als fehlender zweiter Nachweis wieder. Die Nachprüfung liest alle Tags der betroffenen Audit-Fälle
einschließlich der anwendbaren Klassentags gegen ihre unabhängigen Orakel.

**A-1 · Ausnahmen in §7.** Die DoD verlangt die ungetaggten Fälle mit Datei und Grund in §7. Der Abschnitt
hat derzeit einen Verweis auf §3. Die Closure verankert dort das fallgenau abgeglichene Inventar.

**A-2 · Abweichungsträger vervollständigen.** `slice-440` Nr. 4 um die Laufzeitreaktion von `apply` ergänzen.
Den doppelten Relationsschlüssel im Altschema als eigenen Punkt in `slice-448` anlegen und die Stelle am
KDoc und im Plan verankern. Der geprüfte registrierte Pfad meldet `UNIQUENESS_VIOLATED`. Die Zuordnung
des Altform-Orakels und seine Konsequenzen liegen beim Architect.

## Verdikt

Die Laufbelege sind für `787eefaf2` bestätigt. Die DoD ist vor der Closure in V-1 zu vervollständigen
und mit den Auflagen A-1 und A-2 zu schließen. Die Verifikation hat die vorhandenen Integrationsbelege
ohne Docker ausgewertet. Für die Tag-Änderung ist kein eigener veränderter Laufzeitpfad entstanden.
