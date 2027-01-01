# Review-Report: slice-816, Integration — 2026-12-31

**Review-Art:** Unabhängiges Code-Review der Integration nach Annahme der
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).

**Gegenstand:** slice-816 auf der Basis `761c08470` von main. Eigene Archivkopie des Git-Baums
`2216c2f56ad0d0158370dea7df75bcbd247e5c4d`. Der Diff ohne Stempel hat die SHA-256-Prüfsumme
`f13affe3fdc7528a43319bf86153c9346eb6a38e03b2b29dcdf397d3c500d6c0`.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-31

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

- slice-816 §§1–6, AGENTS.md §§3–6, Sensorindex, Reviewer-Rolle und Regeln für die Übergabe nach
  Zusammenführung. Planreview, Erstbericht zum Code, Nachschau F-1 bis F-6, Vorabverifikation und
  Teilverifikation der Messung mit Agent.
- [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-037 bis ARC-040,
  [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) und die angenommene
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md). Keine Treffer für diese vier
  Architekturkennungen in den offenen Slices.
- Suche in der Spezifikation nach `SPEC-542`, `SPEC-540`, `e2e-embedded`, `durchstichTest`,
  `durchstich-abdeckung`, `Laufnachweis`, `Target-Paar`, `Überschneidung` und `zwei Gruppen`.
  Gelesen wurden insbesondere SPEC-542 Anm. 10 Nr. 1 und 5 bis 7, SPEC-540 Anm. 9, SPEC-086,
  SPEC-088, SPEC-089, SPEC-121 Nr. 4 und die Rolle der Referenzanwendung nach SPEC-283.
- Beide Eltern der Zusammenführung, Pfad- und Objektlisten, Inhaltsdiff, Gate-Protokoll sowie
  Messbericht, Kontrollprotokolle und Ergebnisdaten der zweiten Rechnerprüfung. Keine eigenen
  Builds oder E2E-Aufrufe.

## Abgleich der Integration

Die Annahme auf main in `de9187cc7` ändert an
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Status, Datum und Geschichte. Die
Entscheidung
und die Fitness Function stimmen mit der geprüften Fassung überein. Die Spezifikation ergänzt die
Historie zum bereits vorliegenden Text von SPEC-542 Anm. 10 Nr. 1. Die gemeinsame Ressourcenprüfung,
der serielle Messlauf mit Agent und ein Laufnachweis je Aufruf sind damit konsistent.

Die 32 Pfade und ihre Objektkennungen stimmen in beiden Richtungen mit dem Diff zur Basis überein.
Die Dateien, deren zusammengeführter Inhalt von beiden Eltern abweicht, sind die Abdeckungsmatrix,
der Sensorindex und die Sensoren zu `make test` und `make e2e-embedded`. Die Ergänzungen von main zu
den Prozessfällen bleiben erhalten. Gegen main ändert sich in der Matrix nur der Eintrag zu SPEC-542
von 13 auf 20. Das entspricht den sieben neuen Testmethoden in `EmbeddedResultCheckTest`.

Gegen den Prüfstand der Nachschau bleiben die geprüften Änderungen an Start, Gruppenbildung, Abgleich,
Messung und Abbau unverändert. Damit bleibt die Nachschau zu F-1 bis F-6 anwendbar.
Die Architektur-Sollform und das Gegenbeispiel B41 unterscheiden sich allein an der Testkante.
Beide Aufrufe des Schemagenerators tragen Grenzen und Kennung. Der im Plan für slice-572 bezeichnete
SQL-Abschnitt liegt außerhalb dieser Änderung.

Der Lauf von `make -j1 test spec-abdeckung gates stempel-check` endete am 31.12.2026 um 02:00:05
mit Exit 0. Die protokollierten Eingangs-Hashes der gelaufenen Tests der Referenzanwendung auf JDK 21
und 25 stimmen mit den Stempeln überein, ebenso die Prüfsumme der Messdatei. Nur diese drei Dateien
änderten sich seit dem geprüften Inhaltsstand. Die beiden Fixture-Stempel stimmen mit den übernommenen
PASS-Einträgen überein. Die Bilanz meldet 5.412 gegenüber 5.405 Fällen, die Abdeckungsprüfung 23 Module
ohne Unterschreitung. Die Stempelprüfung meldet gültige Stempel. `git diff --check` blieb ohne Befund.

## Messbelege und Grenzen

Die Objektlisten in `versuchsstand.tsv` und `pruefstand.tsv` entsprechen den jeweiligen Änderungen
gegenüber `631cce261` auf main. Beim zweiten Vergleich stimmen Stand, Sauberkeit und Artefaktdigest
für Abbruch, zwei Gruppen und serielle Kontrolle überein. Die Abbruchprobe dokumentiert den Fortschritt
des zweiten Prozesses von null auf drei Erfolge ohne Erfolgseintrag für den Lauf. Beide vollständigen
Läufe haben Exit 0 und je 470 Fälle in 90 Klassen. Die unabhängig nachgerechnete SHA-256-Prüfsumme
beider sortierten Falllisten ist
`2865331800957a338eea1a878e2fd0d434de75725cff2a1231f2034985cc7fd4`.
Die Laufzeiten von 1.462,83 und 2.687,45 Sekunden stimmen mit dem Protokoll überein. Die Tabelle
der Dienstmessungen entspricht bytegenau der gesicherten Auswertung. Die Aufteilung auf 221 und 249
Fälle wurde laut Übergabe live abgelesen. Die archivierte Gesamtliste enthält keine Gruppennummer
pro Fall. Nur die Gesamtmenge und die Zahl der Gruppen sind daraus unabhängig nachzählbar.

Die Agentmessung gilt dem ersten Versuchsstand. Der Vergleich von `make e2e-report` dort meldete
in beiden Betriebsarten dieselben 410 Befunde der Szenariozuordnung und -erkennung. Die fachliche
Vollständigkeit der Matrix ist nach §3 gesondert zu prüfen. Aus den Messungen ergibt sich keine
Freigabe für parallele E2E-Targets verschiedener Slices.

## Findings

Keine neuen Befunde im Integrationsdelta.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` und `docs/plan/adr/` | Annahme, Regeltext und Geltung der Rechnerprüfung geprüft, ohne Befund |
| `docs/plan/planning/` | Abgrenzung des Schemastarts und Trigger geprüft, ohne Befund |
| `docs/plan/adr/belege/0241/` | Dateilisten, zweiter Vergleich und Messwerte im genannten Umfang geprüft, ohne Befund |
| `docs/developer/` | Bedienung und Änderung der Abdeckungsmatrix geprüft, ohne Befund |
| `harness/` und `harness/sensors/` | Zusammengeführte Sensoren und Index geprüft, ohne Befund |
| `referenzanwendung/` | Testauswahl, zusätzliche Prozessklasse und Erhalt der Korrekturen geprüft, ohne Befund |
| `tools/repo/` | Skripte und Gradle-Sollform samt Gegenbeispiel geprüft, ohne Befund |
| `stempel/` | Zuordnung der Test- und Fixture-Stempel zum Lauf geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** Kein neuer Befund aus dem Integrationsreview. Die Übernahme bleibt bis zu den
ausstehenden Nachweisen offen.

**Übergabe:** Der Eingang für die Rechnerfreigabe hat sich mit `repo.mk` und dem Quellsatz
`durchstich` geändert. Die sechs ungetaggten Methoden in `ProzessfortsetzungDurchstichTest` verwenden
die gruppengebundene Archiv- und Schemavorbereitung. Aus dem bisherigen Bestand und diesen Methoden
ergeben sich für den neuen Vergleich 476 Fälle in 91 Klassen mit 467 Methoden. Die Abbruchprobe und
der Vergleich am neuen Stand sind separat zu prüfen. Die Verifikation der DoD und die aufeinanderfolgenden
Pflichtläufe von `make e2e-embedded` und `make keycloak-e2e-embedded` an der Closure stehen aus.
