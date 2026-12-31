# Review-Report: slice-816, Vorabreview — 2026-12-30

**Review-Art:** Code gegen Plan und Entscheidungen. Keine Verifikation der DoD.

**Gegenstand:** Basis auf main `631cce261`, Änderungen von slice-816 bis zum Git-Baum
`42bd898f48bc158e396d2fa14a74ea4f11a38be3`. Unabhängige Wegwerfkopie mit `git archive`.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-816 §§1–8 mit Vorabfreigabe in §6, AGENTS.md §§3–6, harness/README.md, Reviewer-Rolle und Planreview.
- [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), ARC-037 bis
  ARC-040 und E2E-Verifikationsarchitektur. Kein Treffer für diese ARC-Kennungen in open/.
- [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
  [ADR-0015](../plan/adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md) und insbesondere
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) sind Entwürfe.
- Planreview zu slice-816, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) mit
  Nachschau, Befunde zu slice-316, slice-648 und slice-795.
- Suche in der Spezifikation nach `SPEC-542`, `SPEC-540`, `e2e-embedded`, `durchstichTest`,
  `durchstich-abdeckung`, `Laufnachweis`, `Target-Paar`, `RAM-Budget`, `Rechnerprofil` und `zwei Gruppen`.
  Abgleich mit SPEC-542 Anm. 10 Nr. 1 und 5–7, SPEC-540 Anm. 9, SPEC-086 bis SPEC-089, SPEC-121 Nr. 4 und SPEC-283.
- Implementer-Protokolle zu Gates, Startprobe und Abbruch. Keine eigenen Gradle-, Docker- oder E2E-Läufe.
  Zwei Gegenproben mit gestellten Ressourcen in der Archivkopie. Der erste kleine Python-Aufruf lief versehentlich
  ohne eigenen Scope. Die Wiederholung mit 128 MiB, 100 % CPU und 20 s Frist bestätigte beide Ergebnisse.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Controller reserviert 256 MiB und 100 % CPU für sich, prüft und misst aber nur den Build-Scope und beobachtete Container. Bei anderer Quota des Controllers belastet ein ungeprüftes Profil den Rechner, der Beleg enthält weder dessen Spitzenverbrauch noch dessen CPU-Zeit und Drosselung. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 2, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) | `docs/plan/adr/belege/0241/embedded.py` · `stats["build"] = sample(path, parts[0])` | nein, Controller mit abweichenden Grenzen | Wirksame Grenzen ungeprüft |
| F-2 | HIGH | Der Monitor akzeptiert leere Dienstlisten und verlangt am Ende nur eine Build-Messung. Ein Generator, der zwischen zwei Stichproben startet und endet, kann ohne wirksames Limit und ohne Messwert durchlaufen, auch wenn dadurch mehr RAM als reserviert nutzbar ist. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 2, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) | `embedded.py` · `if not run or "build" not in stats:`, `proc.wait(timeout=2)` | nein, kurzer Dienst zwischen Stichproben | Wirksame Grenzen ungeprüft |
| F-3 | HIGH | Die Freigabe der Reservierung hängt nach Ende des Steuerprozesses nur vom Docker-Bestand zur letzten gelesenen Laufkennung ab. Nach einem harten Abbruch ohne Container, etwa während des Gradle-Schemaaufbaus, kann der Build-Scope noch belegt sein oder das temporäre Arbeitsverzeichnis bestehen bleiben und der Platz wird erneut vergeben. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 2 und 4 | `embedded.py` · `if current and current != previous and resources(current):` | nein, Abbruch mit verbleibendem Kindprozess | Reservierung vor geprüftem Abbau gelöst |
| F-4 | HIGH | Eine aktive Platzdatei mit dem Präfix `impl-` oder `check-` gilt ungeachtet der ausgeführten Targets als parallel verträglich. Die Gegenprobe mit einem aktiven Platz `impl-fremder-e2e.json` und genügend RAM gewährte den Start zweier Gruppen ohne Paarbeleg. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 5, SPEC-542 Anm. 10 Nr. 6 b) | `embedded.py` · `not p.name.startswith(("check-", "impl-"))` | nein, Startprobe mit fremder Reservierung | Wächter-Rand |
| F-5 | HIGH | Die Profilprüfung liest für ausgewählte Dateien den Git-Baum von HEAD. Eine lokale Änderung der Compose-Limits oder eine eingecheckte Änderung an den Generatorlimits in DerivedSchemaProbe.kt lässt die Freigabe gleich, sodass zwei Gruppen bereits vor der ersten Stichprobe unter anderem Profil starten können. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Re-Evaluierung, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) Re-Evaluierung | `embedded.py` · `inputs=call("git", "ls-tree", "HEAD", "--", *files)` | nein, geänderte Dienste bei vorhandener Freigabe | Eingangsmenge eines Werkzeugs ungeprüft |
| F-6 | MEDIUM | Die Shell schreibt den Erfolg vor den abschließenden Prüfungen des Budget-Runners. Mit einem dort gemeldeten Restgenerator scheitert der Runner und behält die Reservierung, während lauf.tsv weiterhin exit 0 meldet und der Leser den Runnerfehler nicht sieht. | [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 4 | `tools/repo/durchstich.sh` · `ende embedded durchstichTest "$rc"`, `embedded.py` · `Reste der Testumgebung` | nein, gestellter Restgenerator nach Make | Erfolg vor letzter Prüfung |
| F-7 | MEDIUM | Beim direkten Target bleibt das Kopieren der Gruppenereignisse bei fehlender Datei aus und ein gescheitertes Kopieren der JUnit-Dateien macht den find-Aufruf mit Einzelaktion nicht rot. Mit einem cp-Doppel mit Exit 1 endete die echte Abschlussroutine mit Exit 0 und schrieb exit 0 bei leerem junit-Verzeichnis. | [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), SPEC-088, SPEC-121 Nr. 4, slice-816 §3 C | `tools/repo/durchstich.sh` · `if [ -f "$work/$group/events" ]`, `tools/repo/e2e-lauf.sh` · `-exec cp {} "$ablage/junit/"` | ja, `make e2e-embedded` mit Kopierfehler | Erfolg ohne vollständigen Nachweis |
| F-8 | MEDIUM | Beide Prozesse verwenden dasselbe beschreibbare JVM-Temp-Verzeichnis. Die eigene TempDirFactory trennt die JUnit-Verzeichnisse, ein Hilfsprozess oder eine Fixture mit festem Dateinamen unter java.io.tmpdir kann die Datei der anderen Gruppe überschreiben. | [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 2, slice-816 §3 A | `referenzanwendung/build.gradle.kts` · `systemProperty("java.io.tmpdir", "$embeddedRun/jvm")` | ja, `make e2e-embedded` mit je einer Probe beider Forks am selben Dateinamen | Gemeinsames Schreibziel |
| F-9 | MEDIUM | Die Startprobe reicht das Ergebnis der Warteschlangenentscheidung als Booleschen Wert an select und umgeht die echte Sperre in book. Ein Entfall von `pending and not closure` oder die erneute Verwendung eines veralteten Messwerts bei der Buchung lässt alle sechs Fälle grün. | slice-816 §3 A, Planreview F-3 | `docs/plan/adr/belege/0241/startprobe.py` · `return select(held,`, `embedded.py` · `busy or (pending and not closure)` | nein, eigenständige Startprobe | Tragende Stelle ohne Fall |
| F-10 | MEDIUM | Im Abgleich stammen selection und die method-Ereignisse aus derselben Discovery des jeweiligen Forks. Beim Vertauschen der vollständigen Gruppen einschließlich ihrer Auswahl bleiben Gesamtsoll, Klassenprüfung, Zeiten und XML unverändert, der Gegenfall vertauscht allein Ereignisse. | slice-816 §3 B, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 3 | `EmbeddedSession.kt` · `val selection = testPlan.methods().map`, `EmbeddedResultCheckTest.kt` · `reject(second, first)` | ja, `make test` mit vertauschten Auswahl- und Ereignisdateien | Sollmenge gröber als ihre Festlegung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/durchstich/` | Tag-Ausschlüsse, Vergabe per exklusiver Datei, Bindung der JDBC-Adresse und der Archivprojekte geprüft, ohne Befund |
| `referenzanwendung/src/test/` | Abgleich der registrierten IDs mit Start und PASS, Häufigkeiten im XML sowie Zeitüberschneidung geprüft, ohne Befund |
| `tools/repo/architecture/` und Gradle-Sollform | Kopplung der neuen Build-Statements und einzelne abweichende Testkante in B41 geprüft, ohne Befund |
| `tools/repo/` | Vorrang des Agenten und Fortsetzung des Abbaus nach Fehler der ersten Gruppe geprüft, ohne Befund |
| `docs/plan/adr/belege/0241/` | Rechnerische RAM-Grenzen, CPU-Überbuchung und Vergleich der erfolgreichen Kontrollfälle nach ID und Häufigkeit geprüft, ohne Befund |
| `docs/developer/`, `harness/` und `harness/sensors/` | Einsprung, Tags, serieller Agent und Zuordnung der Targets geprüft, ohne Befund |
| `stempel/` | Änderungen und Gateprotokoll gesichtet, ohne Befund zur Einheitenzuordnung |
| `docs/plan/planning/` | Abgrenzung der Vorabfreigabe geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 5 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wirksame Grenzen ungeprüft · Reservierung vor geprüftem Abbau gelöst ·
Wächter-Rand · Eingangsmenge eines Werkzeugs ungeprüft · Erfolg vor letzter Prüfung ·
Erfolg ohne vollständigen Nachweis · Gemeinsames Schreibziel · Tragende Stelle ohne Fall ·
Sollmenge gröber als ihre Festlegung.

## Verdikt

**Merge-blockierend:** ja. Kein Freigabeentscheid zu
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md). Die Kontrolle des vollständigen Laufs,
Fehlerproben des Implementers und Messbericht standen bei diesem Vorabreview noch aus.

**Übergabe:** F-1 bis F-10 an den Implementer zur fachlichen Klärung und unabhängigen Nachschau.
Die Verifikation bleibt der Verifier-Rolle vorbehalten.
