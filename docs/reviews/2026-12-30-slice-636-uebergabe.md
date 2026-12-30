# Slice 636 · Übergabe an das Review

## Gegenstand

Plan von slice-636, §§1–3 und §6.
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c),
[LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md).
Der Beitrag betrifft die Durchstichtests der Referenzanwendung und den Nachweis ihrer Abdeckung.
Der Hauptcode, die Auslieferung, die Verdrahtung der Basiskomposition und die Gate-Schwellen bleiben gleich.

## Stand

Der Arbeitsbaum `/Development/ida-open/open-iam-636` auf `slice-636` liefert
`cdaa6c51a`. Der Diff gegen `75016b1aa` (787 mit 740/788/448) enthält die Änderungen für 636.
`git diff --check 75016b1aa cdaa6c51a` und der Status des Arbeitsbaums sind sauber.
Die Prüfung der gemeinsamen Hilfen schließt O14 aus 787 ein.

## Läufe

- `make -k test spec-abdeckung gates` auf `1b0b27c81` mit Exit 0 in `/tmp/636-verified.log`.
  Beide JDKs liefen für die Referenzanwendung. Die Erzeugung der Matrix ergab null Befunde.
  Die zugehörigen Stempel stammen allein aus dem Lauf.
- `make gates` auf `cdaa6c51a` mit Exit 0, gültigen Stempeln, bestandenem Vertragslauf und ohne Befund aus
  der Prüfung der Prozessformen oder der Statikanalyse in `/tmp/636-head.log`.
  Das E2E-Testpaket ändert keine Integrationseinheit.
- `make e2e-embedded` mit Klassenfilter im Wegwerfzweig `slice-636probe`, mit dem Inhalt von
  `referenzanwendung/` aus `cdaa6c51a`.
  Alle 20 Fälle bestanden, Exit 0, in `/tmp/636-green.log`. JUnit-XML und Buildlog liegen in
  `/tmp/636-green/`. Der Filter ist nur in der Wegwerfkopie vorhanden. Die Prüfungen hatten
  getrennte Caches, begrenzte Scopes mit Timeout und eine Reservierung über
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- Bei der Diagnose zu E9 wartete ein zweiter vollständiger Befehl auf `pg_advisory_xact_lock`
  der ersten Transaktion. `pg_blocking_pids` ist im JUnit-XML unter `/tmp/636-diag/` festgehalten.
  Die endgültige Probe schreibt die Version von V in einer eigenen Transaktion mit
  `PseudonymWriteForms`, `ObjectStore` und Urheberbeleg. Der Haltepunkt ist das Siegeln in
  `apply` vor dem Einfügen des geplanten Eintrags. Der konkurrierende vollständige Befehl
  ist ausschließlich in der Diagnose enthalten.

## Prüfbare Aussagen

- E1, E2, E3 und E11 in `PseudonymRegelvergleichDurchstichTest` zeigen die erlaubte Regel, die Pfade der
  abgewiesenen Ausdrücke, den aktiven Stand, gleiche und verschiedene Eingaben nach Schlüsselwechsel,
  die Unterscheidung von Widerruf, Kompromittierung und Vernichtung und das Wiederholen der Relationsanlage.
  Bei Fehlschlägen vergleicht der Test die Tabellen des Mandanten vor und nach dem Aufruf mit Ausnahme des Audits.
- E4 bis E8 in `PseudonymProzessvergleichDurchstichTest` prüfen den derzeitigen und den früheren Wert
  desselben Objekts, die Wahl der Grundlage, den gemeinsamen Schlüssel vor und nach der Bereinigung,
  die Rückstellungen und den einmaligen Entzug. Nach der beschädigten Form prüft der Fall Logfelder,
  Berichtigung und Löschen einschließlich der Zeilen je Wert.
- E9 und E10 in `ProzessPseudonymDurchstichTest` teilen die Testhilfe mit O14 aus 787.
  Der erste Fall lässt eine unabhängige Transaktion vor dem Einfügen des Tokens festschreiben.
  Der zweite prüft die fehlenden Wiederholungsversuche und die gewählte Grundlage nach der Störung.
- `PseudonymVergleichSpeicher` prüft die Tabellen mit tenant_id in public und blf_vault,
  beide Archivtabellen, die dekodierten Rümpfe der Outbox, die Fehlertexte und die Signale der Komposition.
  In Audit, Entscheidungsspuren und den weiteren Ausgabewegen prüft der Scanner zusätzlich die Formen.

## Gesehene Gegenbeispiele

Die Mutationen liefen ausschließlich im Wegwerfzweig, getrennt vom Lieferzweig. Jede Gruppe baut auf dem
gleichen Kontrollstand auf. Der Buchstabe bezeichnet jeweils `/tmp/636-mut<buchstabe>.diff` und
`/tmp/636-mut<buchstabe>/` mit Buildlog und JUnit-XML. Das erwartete Rot ist eine fehlgeschlagene Assertion
nach abgeschlossener Übersetzung und beendetem Testprozess. Die Prüfung von `paar.Run.finish` meldet
bei rotem Make-Aufruf entsprechend keinen bestandenen Lauf.

| Gruppe | Eingriff | Betroffene neue Fälle |
|---|---|---|
| a | Aufrufsperre in RuleChecker auslassen, vernichtete Schlüssel mitzählen, Providerfehler als leere Menge behandeln, Fremdtoken nach Kollision übernehmen, Ausfall als Versuch zählen | E1, E2, E3, E5, E6 beide, E7, E9, E10 |
| b | Aktuelle Formen für die Ereignisversion nehmen, Zeilen je Wert beim Löschen übergehen, widerrufenen Schlüssel ausschließen | E4, E8 (Fremdschlüssel verhindert Löschung), E11 Widerruf |
| c | Gespeicherte Form im Fehlertext und beschädigte Form als Attribut im Log ausgeben, kompromittierten Schlüssel ausschließen | E2 und E5 mit Scannerbefund „Geschützter Wert in Ausgabe“, E7, E11 Kompromittierung |
| d | Gespeicherte D1-Formen in der Validierung direkt vergleichen, Wartezeit festhalten und beschädigte Form als Auswertungsfehler melden | E2, E3, E6 beide, E7, E10, E11 |
| e | Fehlenden gemeinsamen Schlüssel als ungleich behandeln und den Schritt bei Ausfall als Versuch zählen | E2, E5, E6 beide, E7, E10 |
| f | Schutzkennzeichen am Ergebnistyp entfernen, Rückgriff auf O bei abgewiesenem Befehl wegen fehlender Pseudonymisierung erlauben, Löschung je Wert und zugehörigen Fremdschlüssel auslassen | E1 berechnetes Attribut, E8 verwaiste Formen, E10 |

In b wies die Typprüfung den direkten Einsatz für ein berechnetes Attribut auch nach Entfernen der
ausdrücklichen Sperre ab. Außerdem erreicht der Ausfall des Siegelschlüssels den Prozess als
`CommandRejected`, sodass ein zusätzlicher Rückgriff allein für `BlfException` dort nicht greift.
Gruppe f prüft den wirkenden Pfad beider Eingriffe und lässt den Scanner bei tatsächlich stehengebliebenen
Zeilen greifen. Die Versuchszählung in e läuft ohne den Eingriff in die Schlüsselliste aus a.

## Grenzen

Die Anwendung veröffentlicht bei E5 die Anzahl der Fehlversuche. Den konkreten Fehlercode prüft der Fall
auch unmittelbar am Auswertungsport mit der Ereignisversion und den Diensten derselben Datenbank.
Die Testuhr stellt die Fälligkeit der Zurückstellungen. Für die kurze monotone Frist von `keys` in E3
blockiert der Testanbieter an einem Latch. Die Komposition beendet den Aufruf an ihrer eigenen Frist.

Die drei Klassen wurden in einem getrennten Arbeitsbaum mit einem Testfilter unter `make e2e-embedded`
ausgeführt. Die vollständigen E2E-Läufe beider Targets gehören gemäß SPEC-542 Anm. 10 Nr. 7 und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
auf den Stand der Closure. Review, Verifikation, Beobachtungsregister und Closure stehen aus.

## Risiken für die Closure

Die fremden Träger der PSEUDO-E2E-014 und PSEUDO-E2E-005 stehen unverändert in §3 und §6.
Die Wartezeiten aus E6 sind in der Probe mit gestellter Uhr bis zur Obergrenze durchlaufen.
Die Ausgänge für §6 und die abschließende DoD-Bewertung bleiben bei Verifikation und Closure.
Für die Dokumentation der Closure die Commits und Revision des dann integrierten Hauptzweigs verwenden.
