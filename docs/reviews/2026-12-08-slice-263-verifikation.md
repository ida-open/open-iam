# Verifikation für slice-263 · 2026-12-08

**Prüfstand** · Separater Leseklon auf `1408b40ce0f18f15119ad93406d7bb41074f1d2f` . Herkunft des geprüften
Rechtezähler-Inhalts ist `96e1604e527e5bb24016f689f3afa43a536330cf` . 14 der 16 Slice-Dateien sind bytegleich. Die
gemeinsame Sensorbeschreibung führt Audit und Rechtezähler zusammen. In der Referenzkomposition kommt gegenüber dem
Herkunftsstand die Tresorbindung hinzu. Der Rechtezähler und seine Bindung für Katalog, Worker und Messpfad bleiben
gleich. `ee962f90774ce6509942da77dfdf4db7fbceee25` erhält diese Produktionspfade. Die RecordStore-Integration stellt
im gemeinsam berührten Katalog-Testdouble die Schlüsseltypen um und führt die Sensorbeschreibung fort. Der
endgültige Prüfstand ist `1acc8e21b364bd5f4f9d187f8a7bde962ab5992a` . Der veröffentlichte Nachfolger `ceebdb3f`
übernimmt ausschließlich die erzeugten Stempel.

**Verdikt** · Auf `1acc8e21` sind die Lieferzusagen zum produktiven Sperr- und Versionspfad, das vollständige Gate
und die drei Durchstiche bestätigt. Der Export der Messpunkte und die gezielten Gegenproben sind ausgewertet. Der
Durchsatznachweis bleibt bei slice-049.

## DoD und Entscheidungen

| Lieferzusage | Unabhängig geprüfter Nachweis |
|---|---|
| Sperrreihenfolge und Sperrmodus | Übernehmen, Quarantäne und Rücksetzen nehmen `SHARED` auf dem Rechtezähler vor dem Mandantensatz. Die Vorbereitung läuft in einer abgeschlossenen Lesetransaktion. Der Worker wertet den gebundenen Regelstand aus und prüft tatsächliche Wertdifferenzen einschließlich Entfernen anhand aktiver Modell-, Paket- und Zielstände. Transitive Eingaben zählen zur Relevanz. Der Schreibversuch nimmt zuerst den Rechtezähler, mit `ADVANCE` bei relevanter Änderung, sonst `SHARED`. Anschließend werden Mandant, Versionssnapshot, Auftrag, Lease und Objekt geprüft. Ohne Objekt schließt der gehaltene Auftrag geteilt ab. |
| Versionswechsel und Vorrang | Der echte PostgreSQL-Fall lässt zwei geteilte Worker parallel arbeiten. Er beobachtet den wartenden exklusiven Aktivierer und den nachfolgenden geteilten Worker per `pg_locks`. Eine Änderung der aktiven Paketliste führt zum Rollback des unter dem alten Stand vorbereiteten Versuchs. Die Wiederholung schreibt einmal wirksam. Die echte idempotente Paketaktivierung übernimmt nach Rollback der vorläufigen Erhöhung den vorhandenen Stand. |
| Review und gekoppelte Rollbacks | Review R2 verifiziert den Versuchsrücksatz für `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` innerhalb desselben Lease-CAS. Beide Fehler lassen den Auftrag am letzten Versuch PENDING mit Backoff. Der Versionssnapshot kopiert äußere und verschachtelte Maps und Sets. Die Modellfälle variieren die aktive Version und beobachten die Folge `SHARED`, `SHARED`, `ADVANCE`. Review R3 schließt den Export der beiden Commit-Zeitpunkte. |
| Produktive Bindung und Messsicherheit | Die Referenzkomposition bindet denselben PostgreSQL-Rechtezähler im Katalog und im Worker. Die Messhülle markiert die reale erste Rechtezähler-Anweisung und erfasst ihren JDBC-Aufruf und die bestätigte Festschreibung getrennt. Das CSV-Nebenartefakt erhält Lauf, Replikat, Art, Modus, Anforderung, Erhalt, Commitbeginn, Commitende und Festschreibungskennzeichen. |

## Beobachtete Laufbelege

- Der echte PostgreSQL-Herkunftslauf auf `3138ba5c` meldet Exit 0 und 123 Tests ohne Fehler, Fehlschläge oder Skips.
  Er enthält das Konkurrenzorakel. Die anschließenden Änderungen an Produktionscode, Tests und Messausgabe liegen im
  Prüfling `96e1604e` ; den gesamten integrierten Stand muss der exakte gemeinsame Lauf belegen.
- Drei einzeln ausgewertete PostgreSQL-Gegenproben auf `96e1604e` melden je Make-Exit 2, 123 Fälle und genau einen
  erwarteten Fehlschlag. Ohne Versionsvergleich erwartet das Orakel einen Rollback und beobachtet null. Ohne die
  Aktivierungssperre meldet PostgreSQL keinen wartenden `ExclusiveLock` der benannten Aktivierung. Die dritte
  Gegenprobe verschiebt den Versionskonflikt hinter das Transaktionsende. Auch dort fehlt der beobachtete Rollback
  des Schreibversuchs, 0 statt 1.
- Die fokussierte Kotlin-Gegenprobe auf `96e1604e` prüft je JDK 25 Fälle mit fünf exakt beabsichtigten Fehlschlägen
  und null weiteren Fehlern oder Skips. Die Unterschiede betreffen transitive Abbildungseingaben (`SHARED` statt
  `ADVANCE` ), den Abschluss eines entfernten Objekts (`RETRY` statt `COMPLETED` ), den Policyfehler am
  Versuchslimit (`QUARANTINED` statt `RETRY` ), die wiederverwendete Zielmappe (fehlendes `ADVANCE` ) und die
  ausgeliehenen verschachtelten Attributmengen (unerwartete Zusatzattribute).
- Auf `ee962f90774ce6509942da77dfdf4db7fbceee25` endeten `make durchstich` , `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0. Das neu ausgewertete Originalarchiv `durchstich-junit.tar.gz`
  zählt 148, 13 und 1 Fälle in 24, 1 und 1 Suiten, ohne Fehler, Fehlschläge oder Skips. Die gemeinsame Datei
  `commit` ordnet die Exitdateien und Laufprotokolle diesem Stand zu. Das Archiv hat SHA-256
  `ac18ae9f8322ca61f3eb68dd118578c38ff76702163e54a3d807d168a87b1ad7` . Die zwölf Fälle von `NeuberechnungTest` sind
  grün, einschließlich des Rechtezähler-Konkurrenzfalls.

## Unabhängige Auswertung der Messartefakte

Die öffentliche Funktionsprobe auf `96e1604e` läuft mit 24 Aufträgen einmal auf einem und einmal auf zwei
Replikaten. Das Protokoll nennt Exit 0, je 24 Abschlüsse, null verworfene Schreibversuche und null Restbestand. Das
separat gelesene CSV enthält 53 Transaktionszeilen. Darunter sind 48 bestätigte Schreibversuche und fünf bestätigte
Übernahmen. Die Zuordnung der Schreibversuche ist 24 für ein Replikat und 8/16 für zwei Replikate. Alle Zeilen
tragen `SHARED` und `festgeschrieben=1` . Für jede Zeile gilt `Anforderung ≤ Erhalt ≤ Commitbeginn ≤ Commitende` .
Wartezeit lässt sich als Erhalt minus Anforderung, Haltezeit als Commitende minus Erhalt berechnen.

Die isolierte Gegenprobe entfernt ausschließlich die Commit-Spalten aus dem Export. Sie verarbeitet ebenfalls 24
Aufträge je Konfiguration und meldet technischen Exit 0. Das CSV hat weiterhin 53 Zeilen, aber weder `commit_beginn`
noch `commit_ende` . Die unabhängige Auswertung kann dadurch für keine dieser Zeilen die Haltezeit bilden und macht
den Bruch sichtbar. Die Kennzeichen eines Rollbacks, eines unbestätigten Commits und einer gescheiterten Anforderung
werden zusätzlich vom CSV-Fixture unterschieden.

Die Mini-Läufe weisen den Erhalt der Messpunkte im geteilten Pfad nach. Im CSV gibt es keine tatsächlich beobachtete
ADVANCE-Zeile. Die reale exklusive Aktivierung ist im PostgreSQL-Sperrorakel beobachtbar. Den produktiven
dynamischen Modellstand, den zweiten Bestand mit rechterelevanten Änderungen und den vollständigen Messbericht nach
SPEC-203 Nr. 2 trägt slice-049. Seine Bestände von je 10.000 Aufträgen und je fünf Läufe pro Konfiguration,
Perzentile und Bewertung der Entscheidungs-Trigger sind eigenständige Nachweise. Die in der Mini-Probe ausgegebene
Quote ist deshalb keine Entscheidungsgrundlage für diese Aufgabe. Die fachliche Aktivierung von Modellen,
freigegebenen Zielabbildungen und anderen Schreibpfaden bleibt bei ihren jeweiligen Slices.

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
  lautet `cc9d8bc88e32268116eaaec5f2f7936fc0509ac5c9b31107b9b3bd905e63a931` . Die zwölf Fälle von
  `NeuberechnungTest` sind grün, einschließlich des Rechtezähler-Konkurrenzfalls.
- Closure-Notiz, Lerneintrag, Beobachtung und Ausgänge beider Risiken.
