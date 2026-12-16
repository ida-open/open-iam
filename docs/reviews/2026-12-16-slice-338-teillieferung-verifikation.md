# Verifikation der Teillieferung zu Slice 338 — 2026-12-16

**Review-Art:** Verifikation der gelieferten Teilmenge gegen Plan, Definition of Done und Liefergrenzen.

**Gegenstand:** `slice-338`, veröffentlichte Basis `fd4f68976` und Prüfstand `4a8ac7367`.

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

- Slice 338 §1–3 und §5–7. `SPEC-441`, `SPEC-443`, `SPEC-513` Anm. 6 Satz 3, `SPEC-539`
  und `SPEC-542` Anm. 10 Nr. 6–7.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7–8.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8, §4 und §6, Review und Nachschauen auf `395394017`, `eb8e1ea95` und `4a8ac7367`.
  Vorgehen nach `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Abgleich mit der gelieferten Teilmenge

- **Objekte und Relationen.** Die Unit-Berichte tragen Seitenaufrufe und Zuordnung der Auswahl an der SQL-Naht,
  Objekt- und Relationsschreibpfade, Versionsprüfung, Historienaufträge, Restlimit und Constraint-Zuordnung.
  Die native PostgreSQL-Einheit trägt die Abfrage- und Datenbankwirkung nach der Zuordnung in §3.
- **Befehle und Löschprotokoll.** Unit-Berichte belegen Aufzeichnung und Aufruferform, den gebundenen Schlüssel,
  Zeitgrenze, Löschergebnis und die Aufträge für Aufzeichnung, Seite und Bestätigung von Löschungen.
  Die Seite prüft Limit und erhaltene Reihenfolge. Die Abfragewirkung trägt `PERS-CT-22`.
- **Mandantenargument.** Die vier ergänzten Fälle führen mit gestellten Daten zur `ScopeViolation` vor dem
  ersten SQL- oder Speicherauftrag. Bestehende native Fälle halten Transaktionsraum und Datenwirkung.
  F-1 bis F-3 aus dem Review sind auf `4a8ac7367` nachgeschaut.
- **Liefergrenzen.** Der Lieferdiff hat 24 Dateien. Der Anteil unter `src/main/` liegt an den in §3 geplanten
  Modul- und JDBC-Nähten. Die öffentliche Portgrenze und das Integrationsschema bleiben erhalten.
  Die Ergänzung der Unit-Quellen ist in der Sensorzeile und der Sensorbeschreibung verankert.
  Spezifikation und Gate-Konfiguration erhöhen allein die Persistenz-Untergrenze.
- **E2E-Auslöser.** Der Diff berührt weder `referenzanwendung/` selbst noch den in `SPEC-513` Anm. 6 Satz 3
  festgelegten Rahmen oder ein von den E2E-Targets gerufenes Skript. Die erneuerten Stempel der
  Referenzanwendung sind Laufbelege unter `stempel/`. Der Diff löst nach `SPEC-542` Anm. 10 Nr. 7 keinen
  E2E-Lauf zur Slice-Closure aus. Die Wellen-Closure behält ihre eigene Laufpflicht.

## Laufbelege

- Die sechs neuen Testsuiten enthalten je 30 Fälle im JUnit-XML der Tasks `test` und `testJdk25`.
  Beide Sätze enthalten 0 Fehler, Failures oder Skips. Der reguläre Lauf `argumentvergleich/test.log`
  meldet PASS auf JDK 21 und 25. Die beobachteten Hashes `a8c6c03f…` und `b6859f83…` stimmen mit den
  eingecheckten Stempeln überein. Das Vollgate übernimmt diese beiden gültigen PASS-Belege.
- `make coverage-check` meldet 1618 von 3190 Zeilen (50,7 %) und 1018 von 1954 Zweigen (52,0 %).
  Alle 22 Modulprüfungen sind grün. Die Sperrklinke ergibt 50 %. `SPEC-539` und
  `tools/repo/coverage/untergrenzen.txt` enthalten dieselbe Untergrenzen-Zeile und die Spezifikation
  enthält den Historieneintrag. Alle JDBC-Klassen zählen weiterhin zur Modulmessung.
- `make integration-test-blf-persistence-postgresql` lief auf `a0292fbb4` am 16.12.2026 um 04:27 MEZ
  mit Exit 0. Die 30 nativen JUnit-Suiten enthalten 139 Tests ohne Fehler, Failures oder Skips.
  Das Protokoll und `4a8ac7367` weisen denselben frischen Integrationshash `f173a8ae…` aus.
  Der passende DDL-Stempel `0cfcdcf1…` wurde übernommen. Seit dem Lauf kamen Plantext und der
  regulär erzeugte Integrationsstempel hinzu.
- Der zusammengeführte Stand meldet 558 Vertragsfälle PASS und 2195 getaggte Fälle bei 0 Formbefunden
  in der Matrix. `make stempel-check` meldet gültige Stempel. Das Vollgate auf `4a8ac7367` endete
  am 16.12.2026 um 04:32 MEZ mit Exit 0. Der Gate-HEAD-Stempel weist exakt diesen Commit aus.
  `git diff --check fd4f68976..4a8ac7367` ist grün.
- Diese Verifikation liest die festen Git-Objekte, Laufprotokolle, Stempel und vorhandenen JUnit-Dateien.
  Die Logpfade liegen unter `.harness/state/runs/slice-338/` in `argumentvergleich/`, `nach-main/`,
  `native-nach-main/` und `gates/`.

## Offene Abschlussbedingungen

- Die derzeitige DoD verlangt einzeln beobachtete Gegenproben. §3 beschreibt Kandidaten und reguläre
  Träger; die Ausführungstabelle mit einzeln beobachtetem rotem Ausgang ist für die Teillieferung offen.
- Die DoD und der Lifecycle bleiben offen. Nach der Zusammenführung auf dem Liefercommit folgen die
  aktualisierte Matrix, einschließlich der Testtags, der Stempelabgleich und das exakte Vollgate.

## Verdikt

Die geprüfte Testteilmenge, der Scope und die Laufbelege auf `4a8ac7367` tragen die Teillieferung.
Die Veröffentlichung setzt den Nachweis auf dem endgültigen Liefercommit voraus. Die Slice-Closure bleibt offen.
