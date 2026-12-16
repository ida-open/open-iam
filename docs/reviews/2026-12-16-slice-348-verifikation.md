# Verifikation zu Slice 348 — 2026-12-16

**Review-Art:** Verifikation gegen Definition of Done und Liefergrenzen.

**Gegenstand:** `slice-348`, veröffentlichte Basis `668cdc9b7` und Prüfstand `afd15a579`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 348 §1–3 und §5–7. Abgrenzung der Träger in Slice 347, Slice 338 und Slice 350.
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `SPEC-001`, `SPEC-254`, `SPEC-256`, `SPEC-300`, `SPEC-441`, `SPEC-539` und `SPEC-542` Anm. 10.
- Freigabe des Operators vom 16. Dezember für 46 Gegenproben in der DoD von Slice 348.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Registrierter Speicher | `PostgresRegisteredObjectStoreTest` prüft Zugriff, Seiten, Versionsbedingungen, Historie, Formen und Löschbudget. Der Integrationslauf belegt die Wirkung an PostgreSQL. |
| Layout und Werte | `RegisteredObjectValuesTest` prüft Live- und Historienform, Zeitpräzision, Text- und Dezimallistendarstellung. Gleichwertige Dezimalwerte und unzulässige Kodierungen haben eigene Orakel. |
| Satztabelle und Fallmatrix | §3 ordnet jedem Bereich einen Unit-Fall, einen vorhandenen Integrationsträger oder eine Grenze zu. Die übrigen 44 Varianten verweisen auf 14 grüne Unit-Fälle je JDK. |
| Gegenproben | 46 genehmigte Inventarpositionen stimmen mit den archivierten Ergebniszeilen auf `9706ae64e` überein. Alle melden Rot auf beiden JDKs. |
| Coverage | 43,1 % Zeilen und 47,7 % Zweige. Die Untergrenze von 40 % steht in der Gate-Konfiguration und in `SPEC-539`. |
| Tags und Matrix | Die Speicher-, Wert- und Listenfälle tragen Tags. Die Matrix zählt 2.137 Fälle mit Kennung und null Formbefunde. |
| Umfang und Doku | Vier interne Adapterdateien bilden die Testnaht. Portsignaturen, Treiberkonfiguration und JDBC-Nenner bleiben erhalten. Sensor-Index und Beschreibung nennen den Umfang. |

Die Slice-Grenzen ordnen Wirkung auf realen Tabellen der Adapter-Integration zu. Port, Transaktionsklammer
und Treiberbindung liegen im bestehenden Vertrag. Die allgemeine RecordStore-Abdeckung und die weiteren
Speicher, Kompositions- und Herkunftsträger bleiben in ihrer Zuordnung nach §1 und §3.

## Laufbelege

- `make docs-check-host` prüfte 2.716 Dateien mit null Befunden. `make spec-abdeckung` meldete 2.137 Fälle
  mit Kennung und null Formbefunde. `make contract-test` meldete 558 PASS und 0 FAIL.
- Die 161 Persistenz-Unit-Fälle je JDK sind grün. Darunter sind 17 Speicher-, neun Wert- und zwei Listenfälle.
  Die native Persistenz-Integration meldet 139 Fälle in 30 Suiten mit 0 Fehlern und Auslassungen.
- `make integration-test` meldet fünf gültige Einheiten. Die Persistenz-Integration lief mit dem gemessenen
  Eingang `6297d90a…`, der Persistenz-DDL-Generator bestand die Stichprobe und drei Einheiten übernahmen PASS.
- Inventar, Ergebniszeilen und XMLs bestätigen den jeweils benannten roten Fall auf beiden JDKs.
  Der Baum von `src/main` und
  `src/integration` des Moduls ist auf `9706ae64e` und `afd15a579` identisch. Das Test-Delta besteht allein
  aus dem separat veröffentlichten `RegisteredObjectListValuesTest`. Die aktuelle Ausführung belegt die
  funktionsfähige Gesamtmenge am Lieferstand. Zwei Ergebniszeilen liegen außerhalb der genehmigten Auswahl.

- `make -j4 gates` endete am 16. Dezember auf `afd15a579` mit Exit 0. `make stempel-check` meldete
  gültige Integrations- und Generatorstempel.

## Closure-Belege

Der Diff enthält keinen E2E-Auslöser aus `SPEC-542` Anm. 10 Nr. 7. Die Pfade der Referenzanwendung,
der E2E-Rahmen und die von den E2E-Targets aufgerufenen Skripte sind unverändert.

Die Verifikation bestätigt die Lieferpunkte und den genehmigten Belegumfang. Die Closure hält
Lerneintrag, Registerausgang und die drei Risikoausgänge in §7 fest. Die Wellen-Closure prüft die drei Paarungen.
Die Abdeckung enthält sämtliche JDBC-Klassen des Moduls. Die Auswertung nach Welle §5 trägt der erste
Modul-Slice mit einer tatsächlichen Klassenausnahme.

## Verdikt

Freigabe für die Planner-Closure. Die DoD-Pfadliste entspricht nach der Reviewer-Nachschau auf
`afd15a579` der internen Testnaht. Das Vollgate und die regulären Prüfläufe sind grün. Die Closure
verankert das Vollgate auf dem tatsächlichen Lieferstand.
