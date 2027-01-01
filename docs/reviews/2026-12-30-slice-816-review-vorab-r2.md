# Review-Report: slice-816, Vorab-Nachschau — 2026-12-30

**Review-Art:** Gezielte Code-Nachschau zu F-1 bis F-10 und unmittelbaren Folgebefunden

**Gegenstand:** Änderungen zwischen den Git-Bäumen `42bd898f48bc158e396d2fa14a74ea4f11a38be3` und
`b79923d93a01198e640e14b70bf835e5bb0ae002` auf Basis von `631cce261` auf main.
Eigene Archivkopie des zweiten Baums. Kein eigener Gradle-, Python-, Docker- oder E2E-Lauf.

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

- Vorabreview zu slice-816, AGENTS.md §§3–6, Reviewer-Rolle, slice-816 §§1–3 und §6.
- [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), ARC-037 bis
  ARC-040, [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) ist Proposed.
- Abgleich des geänderten Nachweiswegs mit SPEC-542 Anm. 10 Nr. 1 und 6 b), SPEC-088, SPEC-089, SPEC-121 Nr. 4
  und SPEC-540 Anm. 9. Suchbegriffe aus dem Vorabreview, insbesondere `e2e-embedded`, `Laufnachweis`,
  `Target-Paar`, `durchstich-abdeckung` und `zwei Gruppen`.
- Protokolle des Implementers `816-shellfaults2.log` mit gestelltem Docker und Gradle sowie `816-startprobe4.log`.
  Das Startprotokoll nennt den Vorgänger als HEAD und zehn grüne Fälle. Die Nachschau vergleicht den vorgelegten
  Code, sie bestätigt keinen vollständigen Testlauf am neuen Stand.

## Nachschau

| ID | Ausgang | Beleg |
|---|---|---|
| F-1 | geschlossen | `run` prüft CONTROL vor der Buchung. `monitor` erfasst im Steuerungs-Scope die Limits, OOM-Zähler, CPU-Zeit, Drosselung und RAM-Spitze. |
| F-2 | teilweise behoben, HIGH offen | Für jede erkannte Generator-ID und beide PostgreSQL-Projekte ist eine Messung erforderlich. Die Vollständigkeitsprüfung erfasst nur einen beliebigen Archivdienst. Siehe Findings. |
| F-3 | geschlossen für das Abbruchszenario | `check_cleanup` prüft vor der Freigabe den Scope auf verbliebene Prozesse, das über die work-Datei gemeldete Verzeichnis und die Ressourcen des Laufs. `test_remaining_files` deckt die Verzeichnisprüfung ab. |
| F-4 | geschlossen | Eine untypisierte Platzdatei sperrt den Start auch mit Präfix impl-. `test_other_target` prüft das Warten und die anschließende Buchung mit der früher durchgelassenen Platzdatei. |
| F-5 | geschlossen | Die Freigabeprüfung in auto bindet auch den Baum des Quellsatzes durchstich und die Startskripte ein. Änderungen außerhalb der Stempel sperren eine bestehende Freigabe. |
| F-6 | geschlossen für den überwachten Durchstich | `publish` kommt erst nach Fallabgleich, Restprüfung und Rückgabe der Reservierung. Ein gemeldeter Restgenerator verhindert exit 0. Den benachbarten Keycloak-Pfad betrifft F-11. |
| F-7 | geschlossen | Die Shell verlangt je Gruppe eine nicht leere Ereignisdatei und kontrolliert den Kopierstatus jeder XML-Datei. Die Gegenproben noevents und copyfail zeigen den fehlenden Erfolgsbeleg. |
| F-8 | teilweise behoben, MEDIUM offen | Direkte Abfragen der Systemeigenschaft und die JUnit-Factory verwenden den Gruppenpfad. Die JDK-Standardfunktionen verwenden den beim Start gemeinsamen Pfad. Siehe Findings. |
| F-9 | geschlossen für den gemeldeten Vorrangfehler | `test_priority` ruft book mit wartendem Abschluss auf und verlangt genau ein Warten sowie zwei Kapazitätsabfragen. Ein eigenständiger Nachweis für konkurrierende Buchungen um den letzten Platz ist dieser sequenzielle Test nicht. |
| F-10 | geschlossen | Bei einer Vertauschung der vollständigen Gruppenverzeichnisse bleiben die vor den Fällen geschriebenen Auswahldateien im Elternverzeichnis erhalten. Die dynamische Zuteilung durch Gradle ist zulässig, das ungeteilte Soll bleibt unabhängig von beiden Forks. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | HIGH | Ein gemessener Archivdienst reicht für den ganzen Lauf, auch wenn weitere eigenständige Archivdienste gestartet und zwischen den Stichproben verpasst wurden. Für diese Dienste bleiben wirksame Grenzen, Verbrauch und Drosselung ungeprüft, ein unlesbarer Generator-ID-Eintrag geht ebenfalls still aus der Sollmenge verloren. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 2, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md), slice-816 §3 A | `docs/plan/adr/belege/0241/embedded.py` · `if not any(key.endswith("-archive-1") for key in stats):` und `if re.fullmatch("[0-9a-f]{64}", value):` | nein, Dienstprobe mit fehlendem zweitem Archivwert und beschädigter ID neben gültigen IDs | Wirksame Grenzen ungeprüft |
| F-8 | MEDIUM | Beide Forks starten mit demselben java.io.tmpdir und der spätere Property-Wechsel erreicht die JDK-Standardfunktionen für temporäre Dateien nicht. Bei `Files.createTempDirectory("probe")` landet der Elternpfad weiterhin im gemeinsamen jvm-Verzeichnis, obwohl die Probe mit explizitem Pfad erfolgreich ist. | [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 2, slice-816 §3 A | `referenzanwendung/build.gradle.kts` · `systemProperty("java.io.tmpdir", "$embeddedRun/jvm")`, `EmbeddedSession.kt` · `System.setProperty("java.io.tmpdir", directory)` | ja, `make e2e-embedded` mit Kontrolle der tatsächlichen Elternpfade in beiden Prozessen | Gemeinsames Schreibziel |
| F-11 | MEDIUM | keycloakTest und ganzerWegTest rufen dieselbe Abschlussroutine mit der Komposition embedded auf. Mit einem geerbten OPENIAM_EMBEDDED_CONTROL endet diese bei beiden trotz fehlender exit-Zeile erfolgreich, und kein Runner ergänzt ihren Nachweis. | slice-816 §1, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Einleitung, SPEC-089 | `tools/repo/e2e-lauf.sh` · `if [ -n "${OPENIAM_EMBEDDED_CONTROL:-}" ]; then exit 0; fi`, `tools/repo/durchstich-keycloak.sh` · `ende embedded "$task" "$rc"` | ja, `make keycloak-e2e-embedded` mit gesetztem Kontrollnamen und anschließender Prüfung | Erfolg ohne vollständigen Nachweis |
| F-12 | MEDIUM | Scheitert der tatsächlich gebuchte Start vor dem Aufruf der Shell, etwa weil systemd-run den Scope nicht anlegen kann, bleibt der bisherige Erfolg am selben Commit lesbar. Erst die Shell entfernt den alten Nachweis. | [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 4, slice-816 §3 C | `embedded.py` · `proc = sp.Popen(["systemd-run",`, `tools/repo/durchstich.sh` · `beginn embedded e2e-embedded durchstichTest` | nein, Startfehler mit vorhandenem Erfolg | Alter Erfolg bleibt lesbar |
| F-13 | MEDIUM | Der im Messergebnis gespeicherte Zeitraum endet vor Dienstabgleich, Fallvergleich mit den kopierten Berichten, Restprüfung und Veröffentlichung. Eine verzögerte Restprüfung mit Wartezeit auf den leeren Scope und Docker-Abfragen fehlt im Vergleich der Gesamtlaufzeiten. | slice-816 §3 C, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Konsequenzen | `embedded.py` · `elapsed = time.monotonic() - started` und `check_cleanup(name, metadata().get("runId"), previous)` | nein, verzögerte Abschlussprüfung | Messung endet vor dem Abschluss |

**Reichweite der wiederholten Befunde.** Für F-2 gilt die Prüfung der tatsächlich gestarteten Dienste für alle
Instanzen einschließlich eigenständiger Archive und Generatoren. Für F-8 gilt die Trennung für die tatsächlich
beschriebenen Pfade. In den lokalen Quellen beider gepinnter JDKs (21 und 25) lädt `java.lang.System`
mit `StaticProperty.javaHome()` den Cache bei der Initialisierung. In `jdk.internal.util.StaticProperty` hält
`JAVA_IO_TMPDIR` den Startwert, den `java.nio.file.TempFileHelper` mit `Path.of(StaticProperty.javaIoTmpDir())`
für den Aufruf ohne Verzeichnis benutzt. Der Kontrollfall mit einem explizit aufgelösten Pfad erreicht diese
Stelle nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/belege/0241/` | Steuerungsgrenzen, Vorrang, Fremdplatz, Profiländerung und Reihenfolge der Freigabe geprüft, ohne weiteren Befund |
| `tools/repo/` | Kopierfehler und fehlende Ereignisse beim direkten Durchstich geprüft, ohne weiteren Befund |
| `referenzanwendung/src/durchstich/` und `referenzanwendung/src/test/` | Zuordnung beim Austausch der Gruppenverzeichnisse geprüft, ohne weiteren Befund |
| `docs/developer/`, `docs/plan/planning/`, `harness/` | Dokumentierte Freigabevoraussetzungen und Abgrenzung der Vorarbeit geprüft, ohne weiteren Befund |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Wirksame Grenzen ungeprüft · Gemeinsames Schreibziel · Erfolg ohne vollständigen
Nachweis · Alter Erfolg bleibt lesbar · Messung endet vor dem Abschluss.

## Verdikt

**Merge-blockierend:** ja. Acht Erstbefunde sind im geprüften Umfang geschlossen. F-2 und F-8 bleiben offen,
F-11 bis F-13 gehen als Folgebefunde an den Implementer. Die vollständige Messung, Gradle- und Kotlin-Läufe
sowie die Verifikation stehen außerhalb dieser Nachschau. Keine Annahme der ADR und keine Freigabe.
