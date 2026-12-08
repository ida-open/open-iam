# `make durchstich` — PostgreSQL-Integration der Referenzanwendung prüfen

## Vertrag

`make durchstich` fährt die Persistenz- und Verwendungspfade der Referenzanwendung gegen PostgreSQL
aus Docker Compose. Der Lauf erzeugt das Schema aus den gepinnten Modulressourcen und wendet es
auf die Datenbank des Laufs an. Die Durchstichtests verwenden den veröffentlichten JDBC-Port.
Der [Skripteinstieg](../../tools/repo/durchstich.sh) hält Aufbau und Abbau der Umgebung zusammen.

Das Modulschema des Katalogs liefert die Regelpakettabellen für den Bestandsaufbau und den Registry-Aufbau.
Die Registry-Proben installieren das aus den registrierten Snapshots erzeugte Schema. Sie prüfen die Objekt- und
Relationsports darin sowie einen Bestandsausschnitt aus dem ausdrücklichen Legacy-Aufbau. Textlisten speichern
U+0000-haltige Elemente in PostgreSQL als JSON-Objekt mit Textstücken. Gewöhnliche Textelemente bleiben JSON-Strings.
Der Registry-Speicher liest beide Formen als unveränderte Textliste zurück. Der Fachwert und seine Gleichheit sind
über Live-Werte, Zustandshistorie und COLUMN-Auswahl beobachtbar.

Der BLF-Modellfall startet mit einem neutralen registrierten Typ, übernimmt die Freigeberliste und aktiviert signierte
Mandantenmodelle. Er prüft Policy-Entscheidungen auf Objektwerten, Attributschutz, Abweisungen und Lade-Audit.

Die neutrale Neuberechnung belegt aus dem registrierten Schema die Rechtezählermodi beider Modellstände,
Modellwechsel während der Vorbereitung, Kausalbelege aus Objektport und Outbox, den wertfreien Update-Audit
sowie die abgewiesene Schreibtransaktion und die gezielte Entfernung erledigter Job-Bezüge.

## Grenze — was das Grün nicht abdeckt

Das Ergebnis gilt für den PostgreSQL-Adapter in der Referenzkomposition mit dem Schema dieses Laufs.
Die eingebundene Archivstrecke verwendet eine getrennte PostgreSQL-Instanz.
Aufrufe gegen einen laufenden Keycloak-Server gehören zu `make durchstich-keycloak` und
`make durchstich-ganzer-weg`. Der Release-Nachweis folgt den zugehörigen E2E-Fällen und Gates.

## Ausgabe und Ausgänge

Gradle schreibt JUnit XML unter `referenzanwendung/build/test-results/durchstichTest/`.
Exit 0 gilt für einen abgeschlossenen erfolgreichen Lauf. Bei Fehlern in Schemaaufbau oder Compose
endet das Skript mit dem Status der fehlgeschlagenen Anweisung. Testfehler meldet Gradle mit Fall
und Fehlerursache.

## Sperren

Docker Compose muss den gepinnten PostgreSQL-Dienst starten können. Der Lauf wartet auf dessen
Bereitschaft und benötigt das erfolgreich erzeugte und eingespielte Schema. Jeder Lauf erhält
einen eigenen Compose-Projektnamen. Beim Ende räumt das Skript dessen Container, Netz und Volumen auf.

## Bindung

Durchstich außerhalb von `make gates` nach
[ADR-0071](../../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
Die Spezifikation führt die Verträge zu
[Persistenzports](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[RecordStore](../../spec/specification.md#spec-446--datensätze-und-recordstore),
[Freigeber-Übernahme](../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel) und
[Betreiberbindungen](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber).
