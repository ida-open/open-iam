# Verifikation von slice-739 am 29.12.2026

Der Verifier bestätigt die drei Lieferpunkte auf dem Zweig `slice-739` nach der Nachschau.
Prüfgrundlage ist der Diff ab `e11cf7758` auf main einschließlich Matrix, Stempeln und beiden Code-Reports.
Während der exklusiven Messung erfolgte die Prüfung statisch anhand des Quelltexts und der Laufbelege des Implementers.

## Plan, Entscheidungen und Umsetzung

- B1 bis B9, B16 bis B18. `PseudonymizationJobs.ready` lässt allein `PURGE_KEY_FORMS` zu.
  `PurgeGroups` bindet Fortschritt und Abschluss an die übernommene Version und beendet den Lauf bei einer
  leeren Gruppe. `PurgeGroupsTest` prüft die Grenze aus SPEC-248, beide letzten Fehlerarten und die
  Weiterarbeit im nächsten Mandanten. Der Durchstich prüft 2 nach dem Abbruch und 5 nach der Wiederaufnahme,
  die Übernahme der Lease sowie die Quarantäne bis zur Übernahme der Wertformen. Die Speicherprobe trifft
  die fehlende Tabelle in PostgreSQL.
- B10 bis B12. Die Basiskomposition bindet `DefaultPseudonymizationRuns`. Der Porttest umfasst Cursor,
  Sicht je Laufart, Wiederholung, Rechteentzug und das Ablehnungsereignis. Die Nachschau schließt F-1 bis F-3.
  Der Signaturdiff gemäß
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)
  betrifft allein `AuditPseudonymizationRun` und `PseudonymizationRunView`
  gemäß SPEC-484.
- B13 bis B15. `PseudonymLaufanlageTest` prüft erste und erneute Erfassung einschließlich Quarantäne.
  `PseudonymPurgeDurchstichTest` trägt den MAC-Teil des Restore und
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „Löschen und Vernichten“.
  Der Kernvertrag vergleicht die Löschaufrufe und Abschlüsse je Transaktionsmandant, Zielmandant und Schlüssel.
  Die Gegenprobe mit falscher Kennung scheitert in BGW-SC-02 bis 04 und 06 bis 08.
- Die Satztabelle und die Lieferpunkte wahren die Grenzen der Laufanlage aus slice-280 und der Übernahme
  aus slice-632. Die Anwenderdokumentation erklärt Fortschritt, leere Läufe, Übernahme bei fehlender
  `pfv_` und den wartenden Tresorlauf. Die Migration trägt slice-740, die vollständige Port-Fixture
  slice-795, die Regelfälle slice-636 und die allgemeine Fehlerbehandlung slice-567. REST bleibt beim Adapter.

## Belege und Übergabe

Die Mutationsübersicht und die roten Testausgaben decken B1 bis B18 einschließlich der Unterfälle ab.
Für B2 zählt die gesonderte Probe mit 16 statt 2 nach dem Abbruch. Für B16a zählt der Integrationsfall
mit ausgebliebener Ausnahme. Die Matrix aus dem Hauptzweigabgleich nennt für SPEC-248 einen Nachweis.
`make spec-abdeckung` meldet 0 Befunde. Der übergebene Gate-Lauf einschließlich
`make port-signaturen-check` endete laut Übergabe mit Exit 0, der Vertragsbericht nennt 602 PASS und 0 FAIL.

`make stempel-check` meldete drei ungültige Integrationseinheiten. Der Folgelauf von `make integration-test`
meldet 5 von 5 PASS. Alle drei neuen Hashes stimmen mit den geforderten Eingängen und den eingecheckten
PASS-Stempeln überein, beide übernommenen DDL-Hashes ebenfalls. Damit ist der Befund nach
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) aufgelöst.
Der zusätzliche Embedded-Lauf vor dem Abschlussreview endete laut Übergabe mit Exit 0 auf dem Lieferstand
samt diesen Stempeln. Das Protokoll nennt BUILD SUCCESSFUL und 1352,28 Sekunden.

Kein offener Lieferbefund. Der koordinierte Lauf von `make docs-check-host` folgt nach diesem Bericht.
An der Closure stehen die sequenziellen E2E-Läufe gemäß
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
 mit Stand und Exit, die Closure-Notiz,
der Lerneintrag, der Registerausgang und die drei Risikoausgänge aus. Die Laufzeit auf großem Bestand
bleibt ungemessen. Die Wellen-Closure prüft die Paarungen aus Anker, Folge-Slice und Register.
