# Slice 304 · Korrekturen zur zweiten Nachschau

Bezug sind `/tmp/304-review-r2.md` und der Auslegungsbericht `/tmp/304-architect-budget.md`. Die erste
Korrekturrunde liegt unter `/tmp/304-revision.md`, die erste Übergabe unter `/tmp/304-handoff.md`.
Die Korrekturen betreffen ausschließlich die Eingabegrenzen und Pfadrechte des Prüf- und Simulationsports
sowie die entsprechenden Nachweise. Für die Nachschau eignet sich der Vergleich mit `49d3e5d8b`.

## F-3 · Rechte am ganzen Pfad

Die Änderung ist in `68cb9176e` geplant. Die Unit-Fälle in `8651e213c` trennen den Zugriff auf mehrere
Pfadziele vom Laden eines Pakets nach Absenken der Tiefengrenze. Bei gesperrtem Eingabewert bleibt
`ACCESS_DENIED` wirksam, auch wenn der nächste Schritt des Vorablesens die Grenze überschreitet.
Der Fehler am Pfad bleibt bis zum Zugriff der Rechnung aufgeschoben. Nach Überschreiten einer Grenze
genügt es für die Rechteprüfung, einen mehrfach erreichten Zwischenschritt ab derselben Quelle einmal
zu verfolgen. Bei gegebenem Recht bleibt die genaue Grenze am Fehler erkennbar. Für Gleichheitsabfragen
prüfen beide Fälle das verpflichtende Ablehnungsaudit samt Fehlercode.

Das erste Prüfergebnis in `/tmp/304-reprobe-depthred` zeigt den Budgetfehler statt der Rechteverweigerung
für die Tiefe. Der zweite Testaufbau verletzte die Eindeutigkeit von `code` und ist daher kein Gegenbeleg.
Die Korrektur der Vorablesung steht in `b4d0606f3`. Der zweite Datensatz hat in `4caa3929b` einen eigenen
Code. Auf dieser Basis besteht der Filter mit allen 20 Fällen (`/tmp/304-reprobe-depthgreen`).

## F-11 · Größe der gelesenen Werte

Der Plan `5f1071917` hält die Zählweise als technische Ableitung fest. Am Laufzeitport zählen je Regel
die direkt angeforderten Werte einmal. Ein gelesener Pfad zählt die an seinem Ende angeforderten Werte
je erreichtem Weg einmal. Verschiedene Wege zum selben Objekt zählen getrennt. Reine Zwischenstationen
tragen 0 Byte bei. Die Regel für einen berechneten Wert hat ihr eigenes Budget und die Folgeregel rechnet
den gelesenen Wert auf ihr Budget an. Die Größe richtet sich wie im bisherigen Auswerter nach den
Eigenschaften, die Objektkennung gehört zu den Metadaten.
Die Prüfung der Rechte und die eigentliche Auswertung erhalten weiterhin dieselben aufgelösten Ziele.

Die fünf neuen Fälle in `59de91a9d` prüfen 128 und 129 Byte bei fehlendem, falschem und wahrem
verborgenem Boolean, je am Ausgangsobjekt und am Pfadziel. Bei zusätzlicher Lesung der gesperrten
Position wird der Aufruf unabhängig von der Belegung abgewiesen. Weitere Fälle prüfen ein unverändertes
Abfrageaudit an der Grenze, die Wiederholung im selben und in verschiedenen Pfaden und die Größe eines
neu berechneten Werts. Vor der Korrektur scheiterten genau diese fünf Fälle an `maxInputBytes`
(`/tmp/304-reprobe-bytered`). Auf `75a6aebc0` bestanden alle 25 gefilterten Fälle
(`/tmp/304-reprobe-bytegreen`). Die statische Vorprüfung meldete eine zu hohe zyklomatische Komplexität
in `Evaluator` und `RelationExpressionReads`. `2746f4644` trennt die Zählung und die Wiederholungsprüfung
von den übrigen Aufgaben der betroffenen Methoden.

## Mutationen am gemeinsamen Korrekturstand

Der isolierte Zweig `probe304-rev` enthielt für diese Proben den Stand
`2746f464411b86a2ad8183ca93938f4211195408`. `make test` lief mit demselben Filter für die fünf
Laufzeitklassen. Je Gruppe liegen `commit`, `filter.diff`, `change.diff`, `run.log` und die JUnit-Berichte
unter `/tmp/304-reprobe-<Name>/`. Commit und Testfilter wurden über alle Gruppen auf Gleichheit geprüft.
Der Lauf `/tmp/304-bytemut.log` dauerte 405,69 Sekunden nach 426,26 Sekunden Wartezeit, maximal
2.060.648.448 Byte im Scope mit 4 GiB und 300 Prozent CPU. Die saubere Prüfkopie wurde nach der Prüfung
der Belege entfernt.

| Name | Änderung | Ergebnis |
|---|---|---|
| bytefixedgreen | Unveränderter Produktcode | Alle 25 Fälle bestanden |
| b1 | Abbruch beim Überschreiten der Schritt- oder Tiefengrenze | Beide neuen Fälle melden `EVALUATION_BUDGET_EXCEEDED` statt `ACCESS_DENIED` |
| b2 | Alle Werte des Ausgangsobjekts anrechnen | Fünf rote Fälle zur Eingabegröße |
| b3 | Alle Werte des Pfadziels anrechnen | Zwei rote Fälle zu Pfadziel und Abfrageaudit |
| b4 | Zielbytes bei Vorbereitung und Auswertung auslassen | Drei rote Fälle zu Pfadziel, getrennten Wegen und Budgetfehler mit Recht |
| b5 | Wiederholte Lesung desselben Pfads erneut zählen und berechneten Wert auslassen | Zwei rote Fälle zu Wiederholung und neuer Berechnung |

Jeweils 25 Fälle ausgeführt, keine übersprungenen Tests und keine technischen Testfehler.

## Prüfkopf

Die vollständige Prüfung `make -k test contract-test integration-test spec-abdeckung stempel-check gates`
auf `2746f464411b86a2ad8183ca93938f4211195408` lief am 30.12.2026 zwischen 14:18:50 und 14:35:36 MEZ in
1006,30 Sekunden nach 153,12 Sekunden Wartezeit erfolgreich durch. Das Protokoll liegt unter
`/tmp/304-gates5.log`. Der Scope hatte ein Limit von 5 GiB sowie 300 Prozent CPU und erreichte maximal
3.197.345.792 Byte. Weitere 1 GiB waren für den Dienst der Integration gebucht.

Die Testläufe auf beiden JDKs übernahmen 37 von 53 stempelbaren Einheiten. 637 Vertragsfälle und fünf
Integrationseinheiten bestanden. Die Matrix enthält 4926 Fälle mit Kennung, 566 Festlegungen ohne Nachweis
und keine Befunde. Die statische Prüfung und die 3968 Quell- und JVM-Formen waren ohne Befund. In
`blf-engine` liegt die Abdeckung bei 97,1 Prozent der Zeilen und 85,9 Prozent der Zweige. Die Umzugsbilanz
gegen `cee6dedbd` enthält keine Befunde.

Die aus diesem Lauf stammende Matrix und seine Stempel sind als einzige Änderung danach in
`4c04b1ffa30139c43cbcfa5300d0d45fc5288ea0` übernommen. Der Lieferbaum ist sauber.
Die direkte Basis für die Nachschau ist `49d3e5d8b`. Für den ganzen Slice ist es
`cee6dedbdfa66862b50eec1c67d32d8533b746b3`, der gemeinsame Hauptzweig nach 648 und 316.

## Ungefilterter Vorlauf

Auf dem festen Stand `2746f464411b86a2ad8183ca93938f4211195408` lief `make e2e-embedded` im sauberen
Arbeitsbaum `open-iam-304-preflight` auf `preflight-304-r3` vom 30.12.2026 14:16:12 bis 14:58:24 MEZ.
Alle 470 Fälle in 90 Berichten bestanden ohne Überspringen. Das umfasst zehn Fälle in `RuntimePostgresTest`.
Die Laufkennung lautet `openiam-durchstich-3107174-2096`. Der Artefaktbezug ist
`sha256:ee8ca3f6235200c52d1e3e77c2748cde98d74744ca4ba37e25f23ff9f9adc32f`. Die geprüfte Kopie liegt unter
`/tmp/304-full3-evidence` mit `lauf.tsv` und dem Verzeichnis `junit`. Der Arbeitsbaum wurde nach erneutem
Abgleich mit der Kopie und Prüfung auf lokale Änderungen sauber entfernt. Der Zweig bleibt erhalten.

`/tmp/304-full3.log` dokumentiert 2531,89 Sekunden bei 0,02 Sekunden Wartezeit und maximal 3.401.482.240 Byte
im Scope mit 4 GiB und 300 Prozent CPU. Parallel liefen unter anderem die Gates des Lieferbaums,
Mutationsläufe und Prüfungen zu 562 und 699. Die Dienstmessungen in `/tmp/304-full3-services.log` zeigen
maximal 1.073.754.112 Byte bei PostgreSQL und 116.129.792 Byte für eine Archivinstanz.
Die Buchung umfasste zusätzlich 1 GiB für PostgreSQL und je 512 MiB für vier Archivplätze.
Die abschließenden E2E-Läufe sind gesondert zu prüfen.
