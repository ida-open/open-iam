# Verifikation von slice-168 am 29.12.2026

**Urteil** — Die beiden Lieferpunkte sind im vereinbarten Umfang umgesetzt. Kein offener Lieferbefund.
Die E2E-Abschlussläufe und die Closure stehen aus.

**Gegenstand** — Basis `d6a6a51f1` auf `main`, dazu der Diff von slice-168 bis einschließlich
[Nachschau](2026-12-29-slice-168-nachschau.md). SHA-256 des Diffs mit `git diff --binary` ist
`013ba4c8a3a59f01f14d2a2b0c011b92266469f1cf97fd659947412098b73ac5`.

**Rolle** — Codex GPT-6 als Verifier nach `.claude/agents/verifier.md` und
`v7.0.0` · `regelwerk/modul-11-verification.md`.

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

## Eingangs-Kontext

- slice-168 §§1 bis 6, [Erstbericht](2026-12-29-slice-168.md), Nachschau und Übergaben aus slice-279 und slice-739.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- SPEC-239 Nr. 3 bis 5, SPEC-242, SEC-24 in SPEC-057, SPEC-484, SPEC-299, SPEC-081 und ARC-061.
- `AGENTS.md`,
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Plan und Lieferung

Alle 18 Kotlin-Dateien entsprechen §3. Die drei Dateien unter `src/main` gehören zum Szenarienkatalog des Testkits.
Die gebundenen Doubles liegen in den Test-Fixtures. Die Kernfixture instanziiert `DefaultReidentification`.
Die übrigen Änderungen betreffen Tests, die Anleitung zum Testkit, Prüfbeschreibungen, Matrix, Stempel und Planung
samt Review. Der Produktivcode und der Start der Komposition bleiben unverändert.

| Zelle | Bestätigung und beobachtete Gegenprobe |
|---|---|
| S1 | Der Vertragsbericht enthält jede Nummer von `PSEUDO-E2E-006.1` bis `.24` genau einmal je `memory` und `core` mit PASS. `ContractGateTest` vergleicht auch die Teilvermerke der bisherigen Fixture. Fehlender Adapter, übergangene Person und Gleichheit am Fristende fallen auf. Die Zählerproben erkennen vorgezogene Aufrufe, fehlende Zählungen und ein zusätzliches `keyState` beim Replay. |
| S2 | `.22` prüft frische Anforderung und Wiederholung vor und nach dem Löschen. Das Recht für O2 ersetzt das für O1. Nach Löschung trägt allein das uneingeschränkte Leserecht die Wiederholung. Die Mutationen liefern trotz fehlenden Rechts eine Kennung oder den falschen Fehler. |
| S3 | `.19` ordnet die Principals vorab derselben Person zu. Erst die Einbindung aktiviert den Vergleich. Die verfrühte Prüfung verhindert die erwartete Freigabe. |
| S4 | Bei `SUSPENDED` und `DELETION_PENDING` liefert die neue Command-ID `TENANT_SUSPENDED`. Die Zeilenzahl bleibt bei eins. Die Gegenprobe hinterlässt zwei Zeilen. |
| S5 | `ReidentificationDurchstichTest` prüft Fremdzugriff in jeder Phase, Selbstfreigabe, stabiles Attribut, Ausführung und Wiederholung. Der Ereignisvergleich prüft unter anderem Anzahl, Phase, Ergebnis und Ablehnungsgrund. Ein fehlendes und ein doppeltes Ereignis werden erkannt. |
| S6 | `ReidentificationScanner` durchsucht Tabellen, Fehler, protokollierte Ausgaben und Telemetrie, prüft die Siegel und erfasst auch den Commit-Abbruch. Die Proben finden Klartext im Audit und in der Ausgabe sowie das Token im Audit. |
| S7 | Beide offenen Zustände werden mit Lesen, Entscheidung und Ausführung kombiniert. Die neue Lesung zeigt nach dem unberechtigten Aufruf den alten Stand, nach dem berechtigten dauerhaft `EXPIRED`, auch nach dem Zurückstellen der Uhr. Rollback und vorzeitiges Festschreiben fallen bei Lesen und Ausführung auf. |
| S8 und S9 | Der Port und die Basiskomposition trennen zwei Freigaben desselben Anfordernden. Geprüft sind Objekt, Zweck und Attribute vor und nach Freigabe, die genaue Antwort und die zweite weiterhin genehmigte Freigabe. Die Gegenproben treffen falsche Auswahl, zusätzliche Attribute und geänderten Umfang. S9 erkennt auch den falschen Umfang im Ereignis. |

## Belege und Grenzen

Die Prüfsummen beider Belegverzeichnisse stimmen. Die JUnit-Berichte der Gegenproben zeigen je JDK 13 gezielte
Fehlschläge im ersten Unit-Satz und 17 in der Nacharbeit. Die regulären Tests der vier geprüften Klassen bestehen
auf beiden JDKs. Bei den PostgreSQL-Gegenproben in `rot-execute.xml` scheitern die 13 Eingriffe mit den erwarteten
Abweichungen, die vier regulären Fälle bestehen. Die Nacharbeit ändert diese Durchstiche nicht.

`green168review2.log` belegt 626 bestandene Vertragsfälle, fünf Integrationseinheiten und den erfolgreichen
Abschluss von `make gates`. Der geprüfte Tree `a0c3ee2f600d3047045ed9784719b127d77867fc` stimmt mit der Lieferung
vor der Nachschau überein. Hinzu kam allein deren Bericht. `make stempel-check` meldet gültige Stempel.
Der separate Abgleich ohne Docker bestätigt für die drei Integrations- und zwei Generatorstempel jeweils PASS
und den protokollierten Hash. Die neuen Fälle tragen Tags. `make spec-abdeckung` erfasst 4569 Fälle mit Kennung
und meldet null Befunde. 588 Festlegungen im Gesamtbestand bleiben ohne Nachweis.

Die Portfälle decken den beobachtbaren Ausschnitt ab. Die Prüfung in der Basiskomposition erfolgt über den
Driving Port. Separate Aufträge, Exporte, Berichte und Decision Traces entstehen dabei nicht. Die Schnittstelle
aus SEC-24 (d) und die weitere Komposition bleiben bei slice-512, (e) bei slice-664. Läufe und Schlüsselwechsel
bleiben bei slice-795 und slice-740. Weder der Release-Vergleich noch die eigenen Kernfälle aus slice-279 sind
Teil dieser Lieferung. Die Satztabelle trennt diese Grenzen zutreffend.

## Übergabe an den Planner

Das Risiko in §6 entfällt, da S3 die vorbereitete Zuordnung tatsächlich prüft. Für den integrierten Stand fehlen
die Abschlussbelege nach SPEC-542 mit Zeiten und Ressourcen. Die Verifikation hat keine E2E-Targets gestartet.
Die Closure ergänzt §7, den Lerneintrag und den Ausgang im Register. Die drei Paarungen prüft die Wellen-Closure.
