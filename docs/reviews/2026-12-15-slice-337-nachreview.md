# Review-Report: slice-337 — Nachschau — 2026-12-15

**Review-Art:** Unabhängige Nachschau der Korrekturen gegen Slice-Plan, Lastenheft, ADRs und Hard Rules.

**Gegenstand:** `slice-337` · Erstbericht `87d4903dd`, Erstprüfstand `c04daaf93`.
Korrekturdiff `c04daaf93..cce8b3649`, geprüfter Kopf `cce8b364914ff483ea593926288b7e75ba289e2d`.
Die gemeinsame Basis `f7fe22ce1` enthält die getrennte Wellen-Umplanung.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- `slice-337` §1 und §3, Anschlussgrenzen in `slice-057`, `slice-289`, `slice-444` und `slice-463`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) und
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- `SPEC-454` Nr. 4 und 7, `SPEC-457` Nr. 1 und 2, `SPEC-486` Nr. 1 a), `SPEC-539` und
  `SPEC-542` Anm. 10 Nr. 7. Prozesskern und Worker-Grenze in `ARC-004`, `ARC-008` und `ARC-101`.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3 bis §6, `.claude/commands/implement-slice.md` Schritt 18 und 21 sowie die Nachschauen
  zu `slice-336` und `slice-346`.

---

## Findings

Die Kategorie folgt dem Reviewer-Skill und
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Der Zwischenstand `72ac81768` begrenzt das positive Warten auf das Fadenende mit `@Timeout(10)` pro Testmethode. Ein unter Last verzögerter gültiger Aufruf kann vor der zentralen Zwei-Minuten-Frist abbrechen. Die lokale Frist ist auf `cce8b3649` entfernt. | [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md) Nr. 2, zentrale Vorgabe `junit.jupiter.execution.timeout.default` in `build-logic/` | `ProcessWorkerTest.kt` · „Worker waehlt Arbeit fuer beide Adapterbindungen“ · `@Timeout(10)` auf `72ac81768` | nein · Vergleich der testlokalen Annotation mit der Task-Vorgabe | Testlokale Überschreibung des zentralen Hängerschutzes |

Der horizontale Abgleich umfasst alle drei geänderten Testdateien und ihre Helfer aus der Nacharbeit. Der Worker
wartet auf sein beobachtetes Fadenende. Die Dispatch-Fälle stellen Fälligkeit über die Uhr der Fixture her und
zeichnen die Adapterwirkungen synchron auf. Die Auswertung erfasst den Transaktionszustand direkt in `finally`.
Der geprüfte Korrekturdiff enthält keine weitere testlokale Zeitvorgabe.

## Nachschau der Befunde

| Befund | Ausgang | Beobachtung |
|---|---|---|
| F-1 | geschlossen | Das Double sammelt alle regulären Aufrufe des Worker-Fadens bis zu dessen Ende. Nach `join()` vergleicht der Fall für beide Bindungen die Aufrufliste samt `ALL_TENANTS`. Der gezielt zusätzliche `PROCESS_STEP` nach `PROCESS_WAKE` macht dieselbe Assertion auf beiden JDKs rot. Der zentrale Hängerschutz aus N-1 gilt. |
| F-2 | geschlossen | `ProcessDispatchTest` erfasst die vollständige Referenz jedes Wake- und Cancel-Aufrufs. Die Cancel-Satzbilder zeigen vor dem Adapteraufruf eine offene Vormerkung derselben Generation und beim Retry den zweiten Versuch. Nach dem Aufruf ist die Vormerkung quittiert. Der übersprungene Retry-Aufruf macht die Referenzliste auf beiden JDKs rot. Die ergänzten Wake-Assertions vergleichen Referenzen bis zur Quittung und nach einem leeren Aufruf. |
| F-3 | geschlossen | Der Auswertungsfall vergleicht vor und nach jedem Aufruf die vollständige in der Aufrufertransaktion vorgemerkte Schreibmenge mit Schlüsseln und Werten. Der Vergleich läuft auch auf Fehlerpfaden. Das Überschreiben eines Objekts bei gleicher Version und die Neuanlage unter anderer Kennung brechen dieses Orakel jeweils auf beiden JDKs. |
| F-4 | geschlossen | §3 ordnet dem neuen Wiederanlauffall gespeicherten Schritt, Handlerwirkung und festgeschriebenen Endzustand zu. Die vorhandenen Fälle zu `END_ASSIGNMENT` und `ASSIGN_ROLE` vergleichen in `assertCommandReplay` die konkrete Aufzeichnung vor und nach Wiederholung und ihre Entfernung im Abschlusscommit. |
| F-5 | Ablaufhinweis dokumentiert | Der Implementer-Vermerk nennt zwei lokale Textbearbeitungen ohne den vorgeschriebenen Scope. Die Belege für Tests, Gegenproben und Stempel stammen aus den danach protokollierten Make-Läufen. |

## Mutations- und Messbelege

Die vier Laufprotokolle der Nacharbeit nennen `f14e9f5d` als Basis und jeweils Make-Exit 2. Die Belegzeilen der JUnit
benennen für JDK 21 und 25 den zusätzlichen Worker-Aufruf, die fehlende zweite Cancel-Referenz und beide Änderungen
der Schreibmenge. In der Nachschau sind die beobachteten Assertion-Fehler gegen die zugehörigen Eingriffe gelesen.

Auf `abb18a6c6` meldet `make integration-test` Exit 0 und fünf bestandene Einheiten. `8a5e0bbb3` hält die drei
neu geschriebenen Integrationsstempel. Das Vollgate auf `72ac81768` meldet Exit 0, 558 Vertragsfälle und eine grüne
Stempelprüfung. Die Beobachtung `review-gate-messstreuung.tsv` weist denselben Eingangs- und Stempel-Hash von
`test-blf-testing-jdk21` aus. Die Messdatei streute bei der Gate-Stichprobe und wurde nach Schritt 18 wiederhergestellt.
Der während des Laufs geschriebene Gate-Inhaltshash ist von dem anschließend sauberen Baum unterscheidbar.
Der fokussierte Lauf auf `72f8f66f2` meldet Exit 0 für Vertragsprüfung, Spec-Matrix, Abdeckung, Doku, SOLID,
Umzugsbilanz und Stempelprüfung. Die Spec-Matrix bleibt unverändert, und die Integrationsstempel sind gültig.
`cce8b3649` ergänzt allein die neun aus diesem Lauf stammenden Unit-Stempel und Messdateien.
Der kombinierte Hauptstand erhält seinen eigenen Gate-Lauf.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process/src/test/` | Geprüft: vollständige reguläre Aufrufliste, Scope und beobachtetes Fadenende. Der lokale Zeitrahmen aus N-1 ist entfernt. |
| `blf/testing/blf-testing/src/test/` | Geprüft: unabhängiger Satzlesezugriff bei Adapteraufruf, Referenzen, Quittung und Schreibmenge der Aufrufertransaktion. Ohne offenen Befund. |
| `docs/plan/planning/`, `harness/` | Geprüft: getrennte Ledger-Zuordnung, Auswertungsgrenze und Sensor-Bindung. Ohne offenen Befund. |
| `stempel/`, Hauptquellen und Build | Nachweis bei geändertem Eingang und Behandlung der Stichprobenstreuung geprüft. Der Korrekturdiff hält die Produktionsquellen, Build-Kanten und Schwellen unverändert. |

## Summary

| Kategorie | Anzahl neuer Befunde | Davon offen |
|---|---|---|
| HIGH | 1 | 0 |
| MEDIUM | 0 | 0 |
| LOW | 0 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Testlokale Überschreibung des zentralen Hängerschutzes (geschlossen).

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 und N-1 sind geschlossen. F-5 bleibt als Ablaufhinweis belegt.

**Übergabe:** Der korrigierte Stand geht an den unabhängigen Verifier. Die Closure erhält die Befundklassen und den
Ablaufhinweis für §7. Die kombinierte Hauptzweigprüfung ist ein eigener Lauf des Root-Agents.
