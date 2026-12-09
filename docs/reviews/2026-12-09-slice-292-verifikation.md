# Verifikation von Slice 292 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `slice-292` auf dem gemeinsamen Stand `776d55fccf1eebf4e0576bcbfae2c4758e8ceae3`.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Prüfkontext:** `slice-292` §1 bis §7, `SPEC-004`, `SPEC-441`, `SPEC-463`, `SPEC-470` und die Hard Rules aus
`AGENTS.md`. [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md) ·
[ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0096](../plan/adr/0096-sql-ausdruecke-allein-im-postgresql-adapter.md) ·
[ADR-0097](../plan/adr/0097-postgresql-hash-regeln-fuer-gewoehnlichen-objekttext.md).

## Lieferpunkte und Belege

1. **Speicherverhalten.** Der Store benutzt je Ursachentyp eine eigene Spalte und bindet seinen
   Konfliktfall exakt an deren Eindeutigkeitsindex. Bestehende UUID-Aufträge bleiben über den bisherigen
   Einstieg lesbar und aktualisierbar. Die Alt-JSONB-Probe aktualisiert einen fortgeführten UUID-Auftrag.
   Der Vertragsfall beansprucht und ändert UUID-Aufträge auf dem abgeleiteten und auf dem additiven Profil.
   Der PostgreSQL-Test hält die Paketkennung mit gleicher
   UUID-Schreibweise und die UUID-Änderungsursache getrennt. Er variiert Aktivierungsfolge, Regelstand,
   Mandant und Auftragskennung und provoziert auf zwei Verbindungen gleichzeitige Einfügen-Versuche.
   Der Lesegegenfall schreibt beide beziehungsweise keine Ursache direkt in die Datenbank. Die
   Dekodierung des Datensatzes weist beide Formen ab. `PERS-CT-12` trägt den öffentlichen Vertrag
   einschließlich Wiederholung und belegter Jobkennung. Die API weist ungültige Paketkennungen und ein
   vom Regelstand abweichendes Paket vor der Speicherung ab.
2. **Neutrales Upgrade.** Die Testprofile verwenden d-migrate für das neue Ziel und das Upgrade aus dem
   UUID-Quellschema. Ein Katalogvergleich bindet beide Ziele. Der Fall liest einen vor dem Übergang
   eingelegten UUID-Auftrag inklusive seiner Fälligkeit, Urheber und Ursachenversion. Er nimmt die
   Migration vor einer Text-Ursache vollständig zurück und vergleicht den alten Katalog. Nach dem
   erneuten Übergang und einer Text-Ursache scheitert die Rücknahme beim Setzen von `NOT NULL` mit
   SQLSTATE `23502`. Die Transaktion bewahrt den neuen Katalog und beide Aufträge. Der Text-Auftrag
   wird anschließend über den Store beansprucht und erneut gelesen.
3. **Registry-Textmigration.** Das historische Ziel-Fixture stimmt bytegleich mit dem bei `752c1dfb3`
   erzeugten Ziel überein. Das aufgezeichnete historische Artefakt und die eingecheckte Datei haben
   beide SHA-256 `5ff6128e9f8bb60b162d65094be5e1b01114dd64f12483cd36b42a485a4540e0`.
   Der Registry-Durchstich vergleicht die beiden betroffenen Objekt- und Historientabellen mit der
   aktuellen Ableitung. Er prüft auch den Katalog vor und nach DDL, werttreues Lesen und Historie,
   exakte Such- und Eindeutigkeitswerte sowie transaktionalen Rollback. Die Auftragsmigration
   besitzt ein eigenes Belegprofil.

Die DoD hält Aktivierungsworker, historischen Katalog-Lookup nach Aktivierungsfolge und Urheberbindung
bei `slice-283`. `OpenInputCause` bleibt UUID-förmig. Das neutrale Auftragsschema trägt die
Spalten und Eindeutigkeitsregeln. Der PostgreSQL-Adapter enthält die SQL-Ausführung.
Der Port-Signaturstand und der Referenzhinweis zum neutralen Upgrade bilden die Vertragsänderung ab.
Die geänderte sechste Destrukturierungsposition bleibt in der Sichtung des Portbestands dokumentiert.
Vorauskompilierte Adapter waren kein Gegenstand des Quellkompatibilitätsnachweises.

## Gegenmutationen

`v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

- Der Store-Mutantenlauf verliert die Ausnahme zur belegten Jobkennung, die Ablehnung der inkonsistenten
  Ursachenspalten und die Wiederherstellung des Zielkatalogs. Die zugehörigen PostgreSQL-Fälle schlagen
  genau an diesen Orakeln fehl.
- Der gezielte Registry-Index-Mutant löst den Fehler im Sollvergleich der abgeleiteten und historischen
  Registry-Tabellen aus. Das schützt die Trennung der beiden Upgrade-Belege.
- Die API-Mutation auf `472479af` entfernt die zwei Konstruktorprüfungen. Der JUnit-Bericht enthält
  genau zwei Fehlschläge wegen der ausbleibenden `IllegalArgumentException`.

## Sensorbelege

Die JUnit-Berichte auf `776d55fcc` weisen für `RecalculationJobTest` je 2 bestandene Fälle
auf JDK 21 und 25 aus. Beide Berichte melden null Fehlschläge, Fehler und ausgelassene Fälle.
Der vorangegangene Docker-Lauf auf `88214d78` bestand mit 211 PostgreSQL-Fällen, 13
Keycloak-Fällen und einem Ende-zu-Ende-Fall. Seither ändern sich im Code nur die JUnit-Aufrufe
im Test `RecalculationJobTest`. Die übrigen Änderungen betreffen Sensor- und Plan-Dokumentation.

`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` haben auf `776d55fcc`
je Exit 0. Die XML-Suites enthalten 211 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen
Ende-zu-Ende-Fall. Es gab keine Fehlschläge, Fehler oder ausgelassenen Fälle.

Die rohen Berichte `TEST-io.github.pt9912.openiam.referenzanwendung.PostgresRecalculationDurchstichTest.xml`
und `TEST-io.github.pt9912.openiam.referenzanwendung.RegistryTextUpgradeDurchstichTest.xml` enthalten neun
beziehungsweise einen bestandenen Fall. Die JUnit-Berichte
`TEST-io.github.pt9912.openiam.blf.api.RecalculationJobTest.xml` liegen je JDK und zum API-Mutanten vor.

Der Diff `88214d78..776d55fcc` ändert `RecalculationJobTest.kt`, `harness/README.md`, `wave-004-kern.md`
und ergänzt den Plan von `slice-293`. Die neuen Produktpfade sind zwischen beiden Ständen bytegleich.

`make gates` endete auf `776d55fcc` mit Exit 0. Die Vertragsprüfung meldete 556 PASS und null FAIL.
Architektur und SOLID meldeten null Befunde. Die Stempelprobe meldete 254 erwartete Ergebnisse ohne
Abweichung. Der Gate-Nachweis nennt `776d55fcc`. Im separaten Verifikationsklon meldete
`make docs-check` null Befunde. `git diff --check` war für den Integrationsdiff und die Berichte grün.

## Verdikt

Die technische DoD für Slice 292 ist auf `776d55fcc` erfüllt. Der UUID-Bestand, die getrennten
typisierten Ursachen sowie Upgrade und Rücknahme sind auf dem produktiven Store belegt.
Die Nachschau des Reviews hat den Befund zur Eingabevalidierung und die vier Längenbefunde geschlossen.
Der Hinweis zur ABI vorab kompilierter Adapter bleibt dokumentiert. Die Aktivierungsverarbeitung
folgt gemäß Plan in `slice-283`.

Der Planner führt Closure-Notiz, Risikoausgänge, Registerbezug und Wellen-Paarungen nach.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
