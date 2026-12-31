# Review-Report: slice-572 — 2026-12-31 · Nachschau

**Review-Art:** Code, gezielte unabhängige Nachschau zu F-1 bis F-5

**Gegenstand:** slice-572, 33 Dateien im Korrekturdelta von
`5a7c121bb5f9da79054a611682bb5a30f2f59c3f` bis `427fcfb6bbc4335ce86f3ac1f9e481be96bd074a`.
Eigenes Archiv des Zielstands. Der gesamte Slice umfasst damit 111 Dateien gegenüber dem
Hauptzweig-Vorgänger `24c68a5bf168834af71f77c39bc49baf7edfb0fc`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-31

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

- Erstes Code-Review zu slice-572, Plan §§1–4 und 6 mit der Präzisierung zu K3, K4 und K9.
  Übergabe des Implementers, Belege der Phase B, Auslegung zu K4 und ergänzendes Urteil des
  Architect zu den beiden Auslösern von
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung). ARC-008, ARC-009 und ARC-103.
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1–3 und 6,
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md), die im Erstbericht genannten
  Entscheidungen zur Bindung
  und die Prüfregeln aus [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) bis
  [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/agents/reviewer.md`,
  `.claude/commands/implement-slice.md`, `v7.0.0` · `regelwerk/modul-10-review-harness.md`.
- Die Suche in der gesamten Spezifikation umfasst `SPEC-256`, `SPEC-386`, `SPEC-428`,
  `OperatorBindingPort`, `ModuleUse`, `Modulbindung`, `Modulverzeichnis`, `Austragen`,
  `Austragung`, `PERS-CT-30`, `Formtabelle`, `search_path`, `Suchpfad` und `pg_temp`.
  Erneut gelesen wurden SPEC-428 Nr. 2, 5 und 8 a), SPEC-256 Nr. 1 und 9 f) sowie
  SPEC-386 Nr. 6. Der Abgleich mit SPEC-279, SPEC-357 und SPEC-441 Nr. 2 i) und 9 aus
  der ersten Prüfung gilt weiter. Keine widersprechende Festlegung im geprüften Bereich.

## Findings

Keine neuen Befunde. Alle fünf Befunde der ersten Prüfung sind im Korrekturstand behoben.

### Ausgang je Finding

| Erstbefund | Ergebnis der Nachschau | Trennender Nachweis |
|---|---|---|
| F-1 · MEDIUM · K3 | **Behoben.** In `BlfModelComposition.starting` liegt die Vorbedingung vor dem Rücknahmeblock. `initialize`, `attach` und `close` verwenden denselben Monitor. Ein abgewiesener weiterer Start schließt die erste Sitzung nicht. | `ModuleWritePostgresTest` führt nach dem zweiten, abgewiesenen `attach` auf der ersten Instanz eine geschützte Transaktion aus. Bei Rückverlegung der Prüfung in den Rücknahmeblock scheitert sie mit `UNAVAILABLE`. Die Serialisierung ist am Code geprüft. |
| F-2 · MEDIUM · K3 | **Behoben.** `Basiskomposition` übergibt die Bereitschaft einschließlich Bindungsverlust am einzigen produktiven Aufruf von `AdoptOperatorBindings`. `apply` prüft sie vor Sperre, Validierung und Speicherzugriff. `applyRestore` bleibt während des Starts möglich. | `KompositionsStartTest` speichert den Empfänger vor Verlust und erwartet danach bei der Übergabe `NOT_INITIALIZED`. Ohne die Übergabe der Bereitschaft meldet derselbe Fall auf JDK 21 und 25 jeweils `PERSISTENCE_UNAVAILABLE`. |
| F-3 · HIGH · K4 | **Behoben.** `ValueFormUpgradeRun.run` hält die Veröffentlichungssperre vor der ersten Lesung von `PostgresCatalogDigest.tables`, auch bei leerer Auswahl. Bis zur zweiten Lesung und zum Transaktionsende kann kein anderer Bereitsteller einen Typ hinzufügen. | `ModuleWriteIntegrationTest` versucht auf einer zweiten Verbindung genau beim ersten Vorbereiten der Katalogabfrage dieselbe Veröffentlichung. Ohne den frühen Erwerb gelingt diese unerwartet. Regulär scheitert sie mit `Bereitstellung belegt` und die erste Übernahme gelingt. |
| F-4 · MEDIUM · K9 | **Behoben.** Die Probe misst die Wirkung von `FOR SHARE` über einen unabhängigen Schreibsperrversuch. Sie prüft außerdem das UPDATE im Policy-Budget und den SELECT-Aufruf der Löschfunktion des Tresors. | Bei fehlendem `FOR SHARE` entfällt SQLSTATE 55P03 bei `FOR UPDATE NOWAIT`. Ohne die Weitergabe von `::checkStatement` gelingt das UPDATE. Ohne den Ausschluss der Tresorfunktion erreicht der Aufruf den Adapterfehler `TransactionFailed` statt der erwarteten Abweisung der Anweisung. |
| F-5 · HIGH · K4 | **Behoben.** `RegistryTextUpgrade.JdbcUpgradeSession.catalogTables` legt für beide Upgrade-Arten vor der Kataloglesung den Suchpfad fest. Unter der Veröffentlichungssperre vergleicht `ModuleSchemaExclusion.forTables` die tatsächlich aufgelösten Namen von Herkunft und Bestandskatalog mit den Relationen in `public`. | Die Gegenprobe mit später Pfadwahl trifft bei Text und beiden Urheberwechseln auf die falsche Herkunftsquelle. Ohne den Vergleich erreicht die TEMP-Probe den verdeckenden Namenszwilling. Regulär werden beide Namen je mit und ohne öffentliche Entsprechung geprüft. |

### Nachbarpfade und Aussagegrenzen

- Die Sperrmenge beim Text- und Urheberwechsel stammt aus dem gebundenen Plan. Die vor dem
  Modulausschluss gelesenen weiteren Tabellen gehen in die Tabellensperre ein. Der Fall zur
  Formübernahme ermittelt dagegen die betroffenen Namen über den physischen Bestand. Hier muss
  folglich schon die erste Auswahl unter der Veröffentlichungssperre liegen.
- Gegengelesen wurden beide Aufrufer von `forTables`, der Ausschluss über die angegebenen
  Vor- und Nachinventare, die Vereinigung der Namen bei der Übernahme, das Installationsskript,
  der Altwechsel ohne Zuordnung und die Prozessaktivierung mit festem Namen. Die TEMP-Probe
  betrifft die beiden Quellen der Eigentümerbestimmung in `forTables`. Eine generelle Aussage
  zur Auflösung beliebiger Fachtabellen auf vorbelasteten Verbindungen lässt sich daraus
  nicht ableiten.
- Die F-3- und F-5-Gegenproben trennen Zeitpunkt und Herkunft des Ausschlusses. Die mögliche
  Änderung unter einer fremden Bindung in der Vorfassung war am Code hergeleitet.
  Ein unzulässiger Commit wurde dabei nicht beobachtet. Der Architect hat den Auslöser für
  ungeschützte Schreibwege und den getrennten Auslöser aus der Messung bewertet und
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
  bestätigt. Die Skalierungsquote bleibt verfehlt. Die Diagnose liegt bei slice-819 und die
  Release-Prüfung bei slice-513. Der Lebenszyklus bis `CLOSED` bleibt bei slice-522.

### Stand und Laufbelege

- Die 37 Einträge der übergebenen Prüfsummenliste stimmen. Der SHA-256-Wert der Liste ist
  `9e51404c5dbef8d4594beadb3b8ebcd207853997654546d82c9454f835201e31`.
  Die Pfadliste gegen den Hauptzweig-Vorgänger und der vollständige Diff von der dritten
  Vorabprüfung bis zum Lieferstand stimmen mit Git überein. `git diff --check` war leer.
- Die gezielten Änderungen für die Gegenproben und die Fehlermeldungen der XML-Berichte wurden
  abgeglichen. In der Adapterkopie scheiterten fünf von 281 Fällen, im gekürzten Durchstich
  vier von sieben. Die JVM-Gegenprobe traf auf jedem JDK den erwarteten Startfall.
  Die Adapterkopie vereinte die Eingriffe in einem Lauf. Drei getrennte Testfälle beobachten
  die drei Änderungen zu F-4.
- Der vollständige dritte Vorabtest `make e2e-embedded` auf
  `dd21eb7bc293166ced5027f4e5426b2964415b48` endete mit Exit 0. Die XML-Berichte ergeben
  478 bestandene Fälle ohne Auslassung. Bis zum Prüfstand änderten sich sechs KDoc-Zeilen in
  `PostgresValueFormUpgrade.kt`, die Abdeckungsmatrix und sieben Stempeldateien.
  Die beiden Prüfsummenlisten der 263 kompilierten Kotlin-Klassen des Adapters sind gleich.
- Die Berichte der Adapterintegration nach der KDoc-Änderung ergeben 281 bestandene Fälle.
  Die Matrix erhöht für SPEC-256 und SPEC-386 die Integrationszahl jeweils um zwei.
  Für die JVM-Form des Konstruktors der Basiskomposition stimmen die normierten Änderungen der
  beiden JDKs überein. Die Übergabe der Bereitschaft ist darin sichtbar.
- `make gates` am Lieferstand endete mit Exit 0, je JDK 4.056 geprüften Formen ohne Befund,
  637 bestandenen Vertragsfällen und gültigen Stempeln. Der gesonderte Abgleich
  `make integration-test spec-abdeckung` endete mit Exit 0 und 5.021 Fällen mit Kennung,
  565 Festlegungen ohne Nachweis und null Befunden. Die Nachschau hat die gelieferten Läufe
  ausgewertet. Sie hat keine eigenen Gates oder Durchstiche gestartet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security/src/main/` · Betreiberzugang und Wiederherstellung | geprüft, ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` · Veröffentlichung, Auflösung der Herkunft und Lesesicht | geprüft, ohne Befund |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` · konkurrierende Übernahme, TEMP, Rechte-Lesesicht | geprüft, ohne Befund |
| `referenzanwendung/src/main/` · gemeinsamer Übergang beider Upgrades | geprüft, ohne Befund |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` · beide Kompositionen | geprüft, ohne Befund |
| `referenzanwendung/src/test/` · Start und gespeicherter Empfänger | geprüft, ohne Befund |
| `referenzanwendung/src/durchstich/` · zweiter Start und vorangestelltes Fremdschema | geprüft, ohne Befund |
| `docs/plan/planning/` · Präzisierungen zu K3, K4 und K9 | geprüft, ohne Befund |
| `docs/developer/` · Abdeckungsmatrix | geprüft, ohne Befund |
| `harness/` · Target-Zeilen im jeweiligen Änderungscommit | geprüft, ohne Befund |
| `harness/sensors/` · Test-, Integrations-, Durchstich- und Formprüfung | geprüft, ohne Befund |
| `tools/repo/process-proof/` · Form des Konstruktors | geprüft, ohne Befund |
| `stempel/` · Einheiten und protokollierte Ergebnisse | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine. Die Klassen der Erstprüfung bleiben für §7 erhalten.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind im geprüften Delta behoben.

**Übergabe:** Der Stand kann an die unabhängige Verifikation gehen. Die Nachschau trifft keine
Entscheidung über die DoD oder eine Veröffentlichung.
