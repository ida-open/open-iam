# Verifikation von Slice 282 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `slice-282` auf dem gemeinsamen Stand `776d55fccf1eebf4e0576bcbfae2c4758e8ceae3`.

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

**Prüfkontext:** `slice-282` §1 bis §7, `SPEC-026`, `SPEC-125`, `SPEC-291`, `SPEC-386`, `SPEC-402`,
`SPEC-440`, `SPEC-460` und die Hard Rules aus `AGENTS.md`.
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0006](../plan/adr/0006-transaktionale-outbox.md) ·
[ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

## Lieferpunkte und Belege

1. **Rückwärtssuche.** `ReverseRelationReads` prüft die registrierten Typen und die Max-1-Schritte in
   Vorwärtsrichtung. Es liest eingehende Kanten rückwärts je Stufe, in stabilen Seiten im angeforderten
   Mandanten. Der PostgreSQL-Fall vergleicht die exakten Tupel mit einem unabhängigen Vorwärtsscan der
   Testkanten. Die Fixture überschreitet die Seitengrenze. Fremder Typ, anderes Attribut, nicht erreichbare
   Wurzeln und der zweite Mandant haben eigene Orakel.
2. **Lokaler Schreibcommit.** `RecalculationScheduler` übernimmt Kennung und Version des Endobjekts und
   Urheber des Befehls. Die Sollmenge zählt gemeinsame Routen und getrennte Regelstände. Dieselbe
   Versionsnummer an zwei Endobjekten bezeichnet zwei verschiedene Ursachen. Der Wiederholungsfall prüft
   das gespeicherte Ergebnis und die unveränderte Auftragsliste. Ein fehlschlagender Teilnehmer nach
   dem Scheduler belegt den Rollback von Objektattribut und Aufträgen. Der Engine-Fall verlangt einen Aufruf zum
   Anhängen der beiden tatsächlich angelegten Jobkennungen am offenen Endwerteingang. Er prüft die
   Mandantenbindung des Relationslesers und des Eingangs.
3. **Produktbindung.** Die öffentlichen Objektbefehle der Referenzkomposition rufen den Scheduler mit
   dem bestehenden Relationsspeicher auf. Der PostgreSQL-Durchstich setzt die Kanten am Persistenzport.
   Er verarbeitet die entstandenen Aufträge über den Worker und liest anschließend die berechneten
   Werte an erreichbaren und unbeteiligten Wurzeln. Der zweite Mandant wird getrennt geprüft.

Die Abgrenzung entspricht der DoD. Kantenmutationen, Messaging und alle tatsächlich vom Worker gelesenen
Urheberinputs liegen bei `slice-288`. Die Rollenwirkung durch produktive Policy liegt bei `slice-073` und
im Wellenabschluss. Der hier belegte Objektpfad verwendet bestehende Max-1-Relationen. Der Sensorindex und
die ausführliche Sensorseite nennen die rückwärtige Relationssuche.

## Gegenmutationen

`v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

- Der PostgreSQL-Fall auf `b5198b61` gerät mit übersprungener Folgeseite am Vergleich der Auftragsmenge
  aus dem unabhängigen Vorwärtsscan in einen Assertion-Fehler. Die Mutation belässt nur die erste Seite.
- In einer Wegwerfkopie von `6c67f018` erhält `attachJobs` durch `.take(1)` nur die erste Jobkennung.
  Auf JDK 21 und 25 schlägt derselbe `RecalculationTest` an seinem Mengenvergleich in Zeile 212
  fehl. Pro JDK ist genau einer der 77 Engine-Fälle rot. Auf dieser Vorstufe meldete die API-Suite aus
  Slice 292 zusätzlich einen Kompilierungsfehler. Der gezielte Engine-Fehlschlag ist unabhängig davon.
  Mit vollständiger Jobliste lief `RecalculationTest` am korrigierten Slice-Kopf `c1019210` auf beiden
  JDKs mit je 28 bestandenen Fällen.

## Sensorbelege

Die JUnit-Berichte auf `776d55fcc` weisen für `RecalculationTest` je 28 bestandene Fälle
auf JDK 21 und 25 aus. Beide Berichte melden null Fehlschläge, Fehler und ausgelassene Fälle.
Der vorangegangene Docker-Lauf auf `88214d78` bestand mit 211 PostgreSQL-Fällen, 13
Keycloak-Fällen und einem Ende-zu-Ende-Fall. Seither ändern sich im Code nur die JUnit-Aufrufe
im Test `RecalculationJobTest`. Die übrigen Änderungen betreffen Sensor- und Plan-Dokumentation.

`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` haben auf `776d55fcc`
je Exit 0. Die XML-Suites enthalten 211 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen
Ende-zu-Ende-Fall. Es gab keine Fehlschläge, Fehler oder ausgelassenen Fälle.

Der rohe Bericht `TEST-io.github.pt9912.openiam.referenzanwendung.LocalRelationSchedulingDurchstichTest.xml`
belegt die lokale Relationssuche mit einem bestandenen Fall. Die JUnit-Berichte
`TEST-io.github.pt9912.openiam.blf.engine.RecalculationTest.xml` liegen je JDK auch zum Mutanten vor.

Der Diff `88214d78..776d55fcc` ändert `RecalculationJobTest.kt`, `harness/README.md`, `wave-004-kern.md`
und ergänzt den Plan von `slice-293`. Die neuen Produktpfade sind zwischen beiden Ständen bytegleich.

`make gates` endete auf `776d55fcc` mit Exit 0. Die Vertragsprüfung meldete 556 PASS und null FAIL.
Architektur und SOLID meldeten null Befunde. Die Stempelprobe meldete 254 erwartete Ergebnisse ohne
Abweichung. Der Gate-Nachweis nennt `776d55fcc`. Im separaten Verifikationsklon meldete
`make docs-check` null Befunde. `git diff --check` war für den Integrationsdiff und die Berichte grün.

## Verdikt

Die technische DoD für Slice 282 ist auf `776d55fcc` erfüllt. Der unabhängige Vollscan, die
Gegenprobe an der Seitengrenze und die Gegenprobe zur Bindung beider Jobkennungen tragen die
Relationssuche und den lokalen Transaktionspfad. Die Nachschau des Reviews hat den
Mehrfachzuordnungsbefund geschlossen.

Der Planner führt Closure-Notiz, Risikoausgänge, Registerbezug und Wellen-Paarungen nach.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
