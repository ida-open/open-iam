# Zweite Nachverifikation von slice-739 am 29.12.2026

**Ergebnis** — Die drei Befunde der [Nachverifikation](2026-12-29-slice-739-nachverifikation.md) sind geschlossen.
Die drei Lieferpunkte sind fachlich belegt. Die vollständigen E2E-Läufe und die Closure-Notiz stehen aus.

Grundlage ist der Lieferdiff ab `ba0d7988e` von main mit den in der
[Nachschau](2026-12-29-slice-739-nachschau-verifikationsbefunde.md) geprüften Fällen. Hinzu kommen allein die
Zuordnungen der Versionsfreigabe und des Kernberichts in §3 des Plans. Geprüft wurden der feste Quellstand,
die Protokolle der Sensoren, die Fallliste, die Stempel sowie die angewandten Änderungen und Ergebnisse der
Gegenproben des Implementers. Die Verifikation hat keine E2E-Läufe gestartet.

## Nachprüfung der Befunde

- **V-1.** Beide Fälle zum Backoff führen in der Fallliste je SPEC-004, SPEC-213, SPEC-241 und SPEC-484.
  Der Cursorfall umfasst SPEC-484 Nr. 3, 5 und 6. B9 nennt die Mandantensperre als Teil von PSEUDO-E2E-015.
  Je Tag-Zeile steht eine Kennung gemäß
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
  Die Matrix zählt den bestandenen Unit-Fall für SPEC-248 mit 0, 499, 500 und 501 Formen sowie einen E2E-Fall für
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary
  „Löschen und Vernichten“. Die Fallliste kennzeichnet E2E als „nicht bewertet“. Die positive Kontrolle zu V-2
  belegt den Lauf.
- **V-2.** Bei der Suche über `findByAttribute` nach „danach“ kommen zunächst zwei Treffer. Nach der Vernichtung
  nutzt die Suche nur `mac-2` und liefert allein das zweite Objekt. Die frühere Form liegt noch vor.
  Ohne den Filter auf `destroyedAt` liefert die Suche erneut beide Objekte.
  Die Kontrolle in der Wegwerfkopie beschränkt `make e2e-embedded` auf je einen Fall aus
  `PseudonymPurgeDurchstichTest` und `ProtectedValuesDurchstichTest`. Beide bestehen (Exit 0).
  Beschränkt `ObjectDeletionCleanup` die Freigabe auf
  einen Aufruf je Token und Objekt, bleiben im Fall mit sechs Versionen vier Verweise auf das gemeinsame
  Token statt eines (Exit 2). Der Fall mit einer Version je Objekt bleibt dabei grün.
- **V-3.** Die vier Folgen aus Datenhaltungsfehler und Leaseablauf sind abgedeckt. Bei Übernahme des ersten
  Fehlercodes scheitern beide Folgen mit Wechsel. Setzt die nächste Übernahme `startedAt` neu, scheitern beide
  Fälle zum Backoff. Drei getrennte Gegenproben am Tresorlauf erkennen 0 statt fehlendem `total`,
  einen um eine Stunde verschobenen Anlagezeitpunkt nach `resume` und acht gespeicherte Versuche statt null.

## Lieferpunkte und Vergleich mit dem Plan

- **Laufpfad, B1 bis B9 und B16 bis B19.** `PseudonymizationJobs.ready` lässt nur `PURGE_KEY_FORMS` zu.
  Die Gruppe schreibt Löschung und Fortschritt mit Vergleich der Lease in einer Transaktion fest. Ohne
  Fencing zählt der alte Halter mit. Bei Fortschritt trotz Abbruch zeigt B2 den Stand 16 statt 2.
  Eine fehlende Wertformtabelle führt zur Quarantäne. Die Gegenprobe ohne Tabellenzugriff verfehlt in B16a
  die erwartete Ausnahme und meldet in B16b `COMPLETED`. B17 bis B19 prüfen Leaseablauf, weitere Mandanten,
  VM-Fehler und Unterbrechung vor der Übernahme.
- **Sicht, B10 bis B12.** Die Basiskomposition bindet `DefaultPseudonymizationRuns`. Die Unit-Fälle
  prüfen Seitenfolge, Mandant, Rechte, Wiederholung, Abweisung und Fortschritt. Die abgewiesene
  Wiederholung schreibt ihr Audit in einer eigenen Transaktion gemäß
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 4 und 5. Der Signaturdiff gemäß
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) betrifft
  `total` in Audit und Sicht sowie `destroyedKeyId` und `unreadable` in der Sicht.
  `AuditStoredDraft` delegiert das Lesen bereits an `AuditIdentitySupplement`. Der bestehende Eintrag in
  `driving.tsv` und die Konstruktoraufrufe der Szenarien und des Speicherdoubles bleiben verwendbar.
- **Restore und Komposition, B13 bis B15.** Die Datenbankkopie belegt die erneute Anlage für den
  vernichteten MAC-Schlüssel. Ohne Bereinigung der zweiten Ablage zählt sie eine statt drei Formen.
  Die Unit-Fälle prüfen leeren Bestand, Wiederholung und Quarantäne. B14 verteilt sich auf zwei
  Durchstiche. In B15 prüft `PseudonymizationWorkContractTest` für BGW-SC-01 bis BGW-SC-09 am Kern
  Erfolg und fehlende Teilvermerke. Eine vertauschte Schlüsselkennung fällt in 02 bis 04 und 06 bis 08 auf.
  Der gesonderte Bericht von `make contract-test` führt diese Fälle am Testdouble `memory` mit Teilvermerk.

Die Lieferpunkte wahren die Grenzen aus slice-280 und slice-632. Der Abgleich bleibt in der Komponente
nach ARC-061. Wie in [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 7 vorgesehen, endet die
Bestätigbarkeit schon mit der Vernichtung des Schlüssels. Die Anwenderdokumentation erklärt Fortschritt
je Laufart, den Abschluss mit 0 Formen nach Wiederherstellung, die Übernahme bei fehlender `pfv_` und
die Grenzen der Schlüsselvernichtung. Die Tresorumstellung bleibt bei slice-740, der Vertragsnachweis des
Laufports am Kern bei slice-795, die Regelfälle bei slice-636 und die allgemeine Fehlerbehandlung bei slice-567.
REST bleibt beim Adapter.

## Belege und Abschluss

Nach dem letzten Abgleich mit main meldete `make spec-abdeckung` 4563 Fälle mit Kennung und 0 Befunde
bei Exit 0. Die Matrix liegt im Lieferdiff. `make gates` einschließlich `make port-signaturen-check` endete
mit Exit 0, der Vertragsbericht nennt 602 PASS und 0 FAIL. Die zwölf Unit- und drei Integrationsstempel
der Korrektur stimmen mit den PASS-Hashes der Läufe überein, die sechs Messdateien mit ihren Prüfsummen.
`make stempel-check` nennt keine ungültige Integrationseinheit oder Generatoreinheit gemäß
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).

Der zusätzliche Lauf von `make e2e-embedded` vor dem ersten Abschlussreview endete laut Übergabe mit Exit 0.
Das Protokoll nennt BUILD SUCCESSFUL und 1352,28 Sekunden. Die gezielte Kontrolle zu B14 deckt nur die
beiden Fälle ab. Die Closure fährt die E2E-Targets auf dem Stand für main und hält je Target Exit und Commit
fest gemäß [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Offen bleiben Lerneintrag, Registerausgang und die drei Risikoausgänge. Die Laufzeit bei großem Bestand
ist ungemessen. Die Wellen-Closure prüft Anker, Folge-Slice und Register.
