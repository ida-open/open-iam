# Verifikation für slice-265 · 2026-12-08

**Prüfstände** · Separater Leseklon auf dem Integrationsstand `e127971e531c3ea2fc4fac29a2cd839d986af60b` .
`1408b40ce0f18f15119ad93406d7bb41074f1d2f` korrigiert genau ein überzähliges Zeichen im Modelltest-Sollvektor und
lässt die Produktions- und Datenbank-Testdateien bytegleich. Der PostgreSQL-Herkunftslauf trägt
`c9cdb67d8809e0a0357bc007b4d3d74808783985` . Die unabhängige Integrationsnachschau gleicht den Übertrag der
Slice-Dateien und die gemeinsame Sensorbeschreibung ab. Die nachgelagerte Integration auf
`ee962f90774ce6509942da77dfdf4db7fbceee25` erhält die Produktions- und Datenbank-Testdateien. Die Prüfung dieses
Berichts hat keine eigenen Gradle- oder Docker-Läufe gestartet. Der endgültige Prüfstand ist
`1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` . Der veröffentlichte Nachfolger `ceebdb3f` übernimmt ausschließlich die
erzeugten Stempel.

**Verdikt** · Auf `1acc8e21` sind die Lieferzusagen der Audit-Speicherform, die vollständigen Gates und alle drei
Durchstiche bestätigt. Fünf PostgreSQL-Gegenproben und vier gezielte Modell-Gegenproben zeigen jeweils die erwartete
Abweichung. CO-004 Teil 4b bleibt für den Prüfpfad der Wave 004 aktiv.

## Lieferzusagen und Carveout

| DoD | Unabhängig geprüfter Nachweis |
|---|---|
| Typisierte kanonische Projektion | Die feste TSV-Matrix verfügt über 33 Vektoren für exakt die 26 Ergänzungsgruppen aus §3. Unabhängig geparste Sollwerte belegen die leeren Pflichtlisten der Auswertung und Zielfreigabe, vollständige gespeicherte Zeitwerte und die Einbettung von U+0000 in `principalLink`. Die Hashprojektion rundet Gruppenzeitpunkte durch Abschneiden auf Millisekunden und behält die Pflichtliste `matchedRuleIds:[]`; optionale Leerlisten können allein in der Speicherform stehen. Der 32-Byte-Kontosuchwert hat in Base64url die unterscheidenden Zeichen `-` und `_`. |
| Dieselbe Speicherung und Rückgabe in beiden Ketten | Der Schreibpfad verwendet die vorhandenen Text-Payloads der Mandanten- und Installationskette. Der Zeilendecoder bindet Kopf und Kernfelder aus dem regulären Lesepfad und übergibt die typisierten Ergänzungen gemeinsam zur Validierung. Die Datenbankprobe liest beide Ketten vor und nach der beobachteten Archivgrenze und prüft die Fortsetzung per Cursor. Fehlende, fremde, doppelte, falsch typisierte und auf JSON-NULL gesetzte Felder führen zur erwarteten datenneutralen Abweisung. Der Datenbank-Sollpfad baut den Ereignismantel getrennt vom Produkt-Codec zusammen und hasht die fest erwarteten JSON-Bytes mit SHA-256. |
| Altbestand, Quell-Review und Integrationsnachschau | Die PostgreSQL-Fälle halten vorhandene Kettenglieder in beiden Geltungsräumen. Für die neu eingeführte Installations-Altzeile stimmen der feste Vorgängerhash und das erwartete Folgesiegel. Der Archivcursor am Altglied liefert das neue Glied. R2 korrigiert die fachlichen Vektoren `plain`, `targetSetting` und `approval`, wählt unterscheidbare Base64-Alphabete und prüft das Abweisen doppelter Schlüssel ohne weitergereichte Ursache. Der integrierte Produktionscode der Audit-Feldgruppen entspricht dem Seitenstand. Die gemeinsam bearbeitete Sensorbeschreibung bindet den Audit- und Rechtezähler-Nachweis. |

CO-004 Teil 4b bleibt für W004 aktiv. Der hier belegte Teil umfasst Speicherung und Rückgabe vorbereiteter
Audit-Entwürfe. Der produktive `AuditVerifier` , periodische Prüfung, Aufbewahrung und die Lesart leerer
Governance-Strukturen liegen bei W004. Die produzierenden Fachpfade liegen in W004/W005, die Migration historischer
physischer JSONB-Spalten in W007. Im Carveout ist die bisherige Kontrollstelle `AuditJson.requireSupported` beim
Abschluss auf den belegten Speicheranteil umzustellen. Die Funktion ist aus dem aktuellen Audit-Pfad entfernt.

## Beobachtete Laufbelege

- Der echte PostgreSQL-Positivlauf auf `c9cdb67d` meldet Exit 0. Die XML-Summe ist 125 Tests in 20 Suiten, ohne
  Fehler, Fehlschläge oder Skips. Beide Audit-Ergänzungsfälle und der Festwertfall der Installations-Altzeile sind
  grün. Dieser Lauf deckt den PostgreSQL-Pfad ab.
- Die gezielten PostgreSQL-Gegenproben auf `c9cdb67d` sind für drei Veränderungen ausgewertet. Das Zulassen
  doppelter Schlüssel lässt die erwartete `TransactionFailed` ausbleiben. Das Weiterreichen der ursprünglichen
  Ausnahme verletzt das Null-Orakel für die Ursache und gibt den ungültigen UUID-Prüfwert weiter. Die falsche
  Installationsverkettung verändert im Altzeilenfall sowohl `previousHash` als auch `eventHash` . Alle drei einzeln
  ausgewerteten Läufe melden Make-Exit 2 und den vorgesehenen Fehlschlag.
- Zwei weitere PostgreSQL-Gegenproben auf `c9cdb67d` melden je Exit 2 und einen erwarteten Fehlschlag. Die falsche
  Archivgrenze ergibt 0 statt 25. Die auf `{}` reduzierte Mandanten-Payload scheitert im vollständigen Rücklesefall
  mit der erwarteten datenneutralen Abweisung. Auch diese Änderungen greifen jeweils in eine einzelne
  Produktionsdatei ein.
- Auf `ee962f90774ce6509942da77dfdf4db7fbceee25` endeten `make durchstich` , `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0. Das neu ausgewertete Originalarchiv `durchstich-junit.tar.gz`
  zählt 148, 13 und 1 Fälle in 24, 1 und 1 Suiten, ohne Fehler, Fehlschläge oder Skips. Die gemeinsame Datei
  `commit` ordnet die Exitdateien und Laufprotokolle diesem Stand zu. Das Archiv hat SHA-256
  `ac18ae9f8322ca61f3eb68dd118578c38ff76702163e54a3d807d168a87b1ad7` . Die PostgreSQL-Rohberichte enthalten die
  beiden grünen Audit-Ergänzungsfälle und die nachgewiesene Altzeile.

## Korrigierter Modell-Orakelbefund

Der zuerst betrachtete Integrationsstand `e127971e` enthält im Sollvektor des Pflichtlisten-Modelltests ein
zusätzliches wörtliches Anführungszeichen vor `evaluations` . Das korrekte `matchedRuleIds:[]` im Ist-JSON erreicht
deshalb im unverändert gebliebenen Pflichtlisten-Orakel der isolierten Alphabet-Gegenprobe die Sollgleichheit auf
beiden JDKs nicht. Der JSON-Parser bestätigt die fehlerhafte Sollform. Der Lauf beobachtet den absichtlichen
Unterschied im Alphabet als separaten Fehlschlag und ist durch den zusätzlichen, unabsichtlichen Pflichtlistenfehler
als Einzelgegenprobe beeinträchtigt.

`1408b40c` entfernt allein dieses Zeichen. Der aus den Rohzeichenketten zusammengesetzte Sollvektor ist unabhängig
geparst und enthält `matchedRuleIds:[]` . Der korrigierte fokussierte Lauf auf `700d0ee3` zeigt drei grüne
Modellfälle je JDK, also sechs Fälle ohne Fehler oder Skips. Die Testdatei ist bytegleich zur Korrektur. Vier
einzelne Produktionsmutanten zeigen auf beiden JDKs je genau einen vorgesehenen Fehlschlag. Das falsche
Standardalphabet liefert `+/8…` statt `-_8…` . Die gelockerte Leseregel lässt die erwartete Ausnahme ausbleiben. Die
Hash-Mutation lässt die Pflichtliste weg und die Speicher-Mutation die optionale Lebenszyklus-Leerliste. Der ältere
Pflichtlisten-Rotlauf bleibt als Diagnose des fehlerhaften Sollvektors dokumentiert.

## Gate und Durchstiche des Hauptstands

- Auf `ee962f90` waren alle geführten Testeinheiten der Matrix grün. `make gates` endete anschließend mit Exit 2 am
  SOLID-Befund `MAX_CYCLOMATIC_COMPLEXITY` für `RecordColumn.read` . Der Vertragsbericht nach SOLID wurde in diesem
  Lauf nicht erreicht.
- Die beiden Folgediffs betreffen gemeinsam allein `PostgresRecordValues.kt` . `ac8fef08` zieht die bestehenden
  `wasNull()` -Prüfungen für Boolean und Integer in private Helfer. Der SOLID-Vorlauf meldete danach noch denselben
  Befund. `1acc8e21` bündelt die bereits vorhandenen Nullprüfungen der sechs Referenztypen. Jede Spalte verwendet
  weiter genau einen identischen JDBC-Getter. `wasNull()` folgt bei primitiven Typen direkt auf den Getter.
  SQL-NULL, `false` , `0` , die UTC-Konvertierung und der kanonische JSON-Wert behalten ihre bisherige Behandlung.
  Die statischen Nachschauen R3/R4 bestätigen den Übergang. Der SOLID-Vorlauf auf `1acc8e21` zählt null Befunde.
- `make gates` endete auf `1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` mit Exit 0. Der Gate-HEAD nennt genau diesen
  Commit. SOLID meldet null Befunde, `contract-test` meldet 556 PASS und 0 FAIL, `stempel-check` meldet gültige
  Stempel und 254 Selbstprobefälle ohne Abweichung. Von 44 stempelbaren Einheiten übernimmt der Lauf 38. Die übrigen
  sechs wurden gefahren. Das vollständige Protokoll liegt als `1acc8e21-gates.log` vor.
- `make durchstich` , `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf
  `1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` jeweils mit Exit 0. Das frische JUnit-Archiv `durchstich-junit.tar.gz`
  zählt 148, 13 und 1 Fälle in 24, 1 und 1 Suiten. Es enthält keine Fehler, Fehlschläge oder Skips. Seine SHA-256
  lautet `cc9d8bc88e32268116eaaec5f2f7936fc0509ac5c9b31107b9b3bd905e63a931` . Der PostgreSQL-Lauf enthält beide
  Audit-Ergänzungsfälle und alle acht Fälle des Audit-Lesepfads.
- Closure-Notiz, Lerneintrag, Beobachtung und dokumentierter Risikoausgang des Slices.
