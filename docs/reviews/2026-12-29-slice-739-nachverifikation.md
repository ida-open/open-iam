# Nachverifikation von slice-739 am 29.12.2026

**Ergebnis** — Die drei Befunde des [Merge-Reviews](2026-12-29-slice-739-merge-review.md) sind geschlossen.
Die Abnahmebelege zu Tags, Schlüsselnutzung und Zustandswechseln brauchen Ergänzungen vor der Closure.

Geprüft wurde der Stand der [Merge-Nachschau](2026-12-29-slice-739-merge-nachschau.md) auf Basis
`c783a9ad1` von main. Gegenüber der [Erstverifikation](2026-12-29-slice-739-verifikation.md)
umfasst die Prüfung die Übernahme von slice-777, die Änderungen an den Löschgruppen und der Komposition
sowie die Belege für §2 des Plans. Der Abgleich erfolgte statisch und anhand der übergebenen Laufprotokolle.

## Befunde zur Abnahme

1. **V-1, Kennungen der Fälle.** SPEC-545 Anm. 12 Nr. 1 und
   [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5
   verlangen eine Kennung je Tag-Zeile. In `PurgeGroupsTest` stehen ab Zeile 38, in
   `PseudonymizationRunPortTest` beim fremden Cursor und in `PseudonymPurgeDurchstichTest` beim leeren
   Bestand mehrere Kennungen auf einer Zeile. Für B7a führt die Fallliste SPEC-484 und SPEC-213 nur als
   Freitext. In B14 fehlt vor „Löschen und Vernichten“ das Kriterium `Boundary`.
   Die Matrix zählt bei [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
   unter Boundary keinen E2E-Fall. Je Fall die tatsächlich geprüften Kennungen einzeln zuordnen und die
   Fallliste nach der Neuerzeugung prüfen. Die Grenze 500 aus SPEC-248 trägt der Fall zur Vorgabe.
2. **V-2, B14.** `PseudonymPurgeDurchstichTest` prüft in Zeilen 75 bis 85 über `byForms` die Suche mit einer
   vor der Vernichtung gespeicherten Form und die Entfernung aus beiden Tabellen. Der Adapter erhält dabei
   direkt die Form. Die Satztabelle zu SPEC-240 Nr. 3 und `PSEUDO-E2E-008` verlangen zusätzlich,
   dass für einen bekannten Kandidaten unter dem vernichteten Schlüssel keine Form mehr entsteht.
   Die Prüfung muss den Provider mit `destroyedAt` sehen und auch bei noch vorhandenen Tabellenzeilen greifen.
   Der Verlauf der Tokenfreigabe und die Prüfung der Auditkette sind belegt.
3. **V-3, Zustandswechsel.** Bei `REKEY_VAULT` setzt `PseudonymizationRunScenarios.run` auch in `PENDING`
   einen Umfang von 501. Der eigene Portfall liest 90 in `RUNNING`. Die Sicht vor der ersten Gruppe ohne
   `total` bleibt ungeprüft. In `PseudonymizationRunPortTest` setzt `RunFixture.seed` acht Versuche.
   Der Fall beobachtet den gespeicherten Wert 0 nach `resume` gemäß SPEC-484 Nr. 4 nicht.
   Bei gleichem Anlage- und Wiederaufnahmezeitpunkt fällt auch ein Überschreiben von `startedAt` nicht auf.
   Für B11 und B12 braucht die Prüfung verschiedene Zeitpunkte bei Anlage, Übernahme und Wiederaufnahme.
   In B7 erzeugt `PurgeGroupsTest.exhausted` vor dem letzten Versuch in beiden Fällen
   `TransactionFailed`. Die Folge mit Leaseablauf vor dem abschließenden Datenhaltungsfehler fehlt.

## Lieferpunkte und Entscheidungen

- **Laufpfad.** Der Vergleich in `PseudonymizationJobs.update` bindet die Gruppe an die Lease.
  Die Fälle B1 bis B9, B16a und B16b, B17 bis B19 belegen Gruppengrenze, Wiederanlauf, Quarantäne,
  Abbruch und Mandantentrennung. BGW-SC-04 hält in beiden Sperrzuständen Abgleich und Löschung auseinander.
  `REKEY_VAULT` bleibt liegen. F-1 und F-2 sind geschlossen. Ohne die Prüfung in `PseudonymKeyWork.process`
  endet der Lauf nach Unterbrechung in beiden Geltungsbereichen mit `COMPLETED`. Ohne den Statuswechsel in
  `PurgeGroups.retry` bleibt die Sicht nach beiden Ausfallarten in `RUNNING`.
- **Sicht.** Die Basiskomposition bindet die drei Aufrufe. B10 bis B12 prüfen Seiten, Mandant, Berechtigung,
  Wiederholung und Ablehnungsereignis mit den Grenzen aus V-3. Der Signaturdiff nach
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) betrifft nur
  `AuditPseudonymizationRun` und `PseudonymizationRunView`. Die geänderten Prozessformen betreffen die
  Gruppengröße in beiden Konstruktorformen. Die ausgelagerte Startprüfung bleibt vor der ersten Verbindung.
- **Restore und Komposition.** B13a bis B15 decken die erneute Erfassung nach dem Restore, die Wiederholung
  und die Kernfälle BGW-SC-01 bis BGW-SC-09 ab. Für das Löschen und Vernichten bleibt V-2.
  Die Beschreibung der Teststufen nennt Löschgruppen, Mandantenausfälle und die fehlende Wertformtabelle.
  Damit ist F-3 geschlossen.

Die Grenzen von slice-280 und slice-632 sind gewahrt. Die Anwenderdokumentation nennt Fortschritt, leere
Läufe, die Übernahme bei fehlender Wertformtabelle und die Grenze vor der Tresorumstellung.
Die Migration bleibt bei slice-740, die vollständige Port-Fixture bei slice-795, die Regelfälle bei slice-636,
die gemeinsame Fehlerbehandlung bei slice-567 und die REST-Abbildung beim Adapter.

## Belege und offene Pflichten

`make test` und `make gates spec-abdeckung` vor dem letzten Abgleich mit main endeten mit Exit 0.
Der Vertragsbericht nennt 602 PASS und 0 FAIL. Die Matrix enthält SPEC-248. Der Abdeckungslauf meldet
null Befunde und erkennt V-1 nicht. Der letzte Abgleich betraf die Planung, die Nachweise und das
Werkzeuginventar. Die Protokolle der bisherigen Gegenproben und die neuen XML-Berichte zu B19 und B7a
liegen vor. Je neuer Gegenprobe scheitern die beiden zugehörigen Fälle von `PurgeGroupsTest`.

Der zusätzliche Embedded-Lauf vor dem ersten Abschlussreview dauerte 1352,28 Sekunden und endete
laut Übergabe mit Exit 0. Der Folgelauf von `make integration-test spec-abdeckung stempel-check` nach
der Merge-Nachschau endete mit Exit 0. Die Hashes für Archiv, PostgreSQL-Persistenz und Keycloak und die
beiden übernommenen DDL-Hashes stimmen mit den eingecheckten PASS-Stempeln überein.
`make stempel-check` nennt keine ungültige Einheit. Damit ist der Befund nach
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) für den geprüften Stand geschlossen.

Nach den Korrekturen stehen die aktualisierten Belege und die Nachprüfung aus.
An der Closure folgen die sequenziellen E2E-Läufe gemäß
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
mit Stand und Exit, die Closure-Notiz, der Lerneintrag, der Registerausgang und die drei Risikoausgänge.
Die Laufzeit auf großem Bestand bleibt ungemessen. Die Wellen-Closure prüft Anker, Folge-Slice und Register.
