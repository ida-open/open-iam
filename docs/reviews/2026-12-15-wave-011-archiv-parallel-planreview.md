# Review-Report: Paralleler Archiv-Slice in Welle 011 — 2026-12-15

**Review-Art:** Plan-Review gegen Spezifikation, ADRs und Harness-Regeln.

**Gegenstand:** [Welle 011 §5](../plan/planning/done/wave-011-testabdeckung/wave-011-testabdeckung.md#5-abhängigkeiten), die Startbedingungen
für `slice-341` und `slice-351` und der Roadmap-Eintrag im Diff `4de439d32..ae0b816a6`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-15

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

- Lastenheft zur getrennten Ablage, Mandantengrenze und zum Löschprotokoll.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- Spezifikation `SPEC-411`, `SPEC-537`, `SPEC-539` und `SPEC-542` Anm. 10 Nr. 6 bis 9 sowie die Trennung von
  `ARC-009`, `ARC-064`, `ARC-072` und `ARC-097` bis `ARC-102` in der [Architektur](../../spec/architecture.md).
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [AGENTS.md](../../AGENTS.md) §§3, 5 und 6 und `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §§Lifecycle
  und WIP-Limit, `regelwerk/modul-06-roadmap.md` §Roadmap-Struktur und `regelwerk/modul-10-review-harness.md`
  §Drei Review-Arten.
- `slice-315`, `slice-316`, `slice-317`, die Persistenzfolge ab `slice-347`, `slice-341` und `slice-351`.
  Zum Vergleich die Reviews zu `slice-426`, `slice-429`, `slice-431` und der
  [Plan-Review der Engine-Folge](2026-12-14-wave-011-wip-planreview.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der Startabgleich in 348 bindet die schon vorhandene Klassenauswertung ausdrücklich an 347. In 339 begrenzt „die Vorgänger“ den ersichtlichen Suchraum ebenfalls auf die Persistenzfolge. Publiziert 341 die erste Auswertung, können diese Formulierungen eine zweite Gate-Planung auslösen. | Welle 011 §5, [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 | `slice-348` §§3/4 · „Eine vorhandene Bindung aus slice-347“ und „Hat slice-347 noch keine JDBC-Klasse ausgenommen“; `slice-339` §4 · „ob die Vorgänger die Folgepflicht bereits ausgelöst und gebaut haben“ | Nein, Planabgleich gegen den tatsächlichen Gate-Stand auf `main`. | Geteilter Startabgleich nennt nur einen möglichen Träger |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Adapterquellen und Build | Geprüft, ohne Befund. Die Gradle-Dateien von Archiv und Persistenz nutzen `blf-api`, `blf-model` und für Integration `blf-testing`. Die beiden Adapter haben getrennte Quellsätze ohne gegenseitige Modulabhängigkeit. Die Schreibpfade in den Fällen und Nähten des Archivplans liegen im Archivmodul. |
| DDL, Compose und Kernwelle | Geprüft, ohne Befund. Beide Adapter haben eigene Compose-Dateien und Stempel für Integration und DDL. Die Archiveinheit bindet `src/integration/fixtures/ddl/schema.sql` im Archivmodul. Die Architektur trennt die Datenbanken. `slice-315` und `slice-316` sind `open`. Ihre Startgrenze und der allgemeine Schreibpfadabgleich gelten in beiden Vergleichsrichtungen. |
| Abhängigkeit der Referenzanwendung | Geprüft, ohne Befund. Die Referenzanwendung konsumiert beide Adapter und die Testausgabe der Persistenz für DDL-Fixtures. `slice-351` wartet auf die Closures von 341 und 350. Die Abhängigkeiten innerhalb der Persistenzfolge bleiben wirksam. |
| Erste JDBC-Ausnahme | Geprüft, ohne Befund im geänderten Wellenplan. Die Archiveinheit beginnt mit sämtlichen Klassen im Nenner. §5 bindet die erste gemeinsame Änderung von Auswertung, Konfiguration und Spezifikation an genau einen Träger. Die Eignung der übersetzten Klasse und ihr Integrationsbeleg bleiben Voraussetzung. `slice-349` §4 prüft den Hauptzweig zeitlich seit 347, womit ein früher 341-Merge erfasst ist. `slice-350` §3 führt den vorhandenen Gate-Stand auf `main` ausdrücklich als Wiederverwendungsfall. Die zwei engeren Formulierungen stehen in F-1. |
| Gemeinsame Sperrklinke und Gate-Pin | Geprüft, ohne Befund. `coverage-line-floor` vergleicht die vollständige Wertzeile in beiden Dateien. Auf `4de439d32` stimmen beide Zeilen überein. Archiv und Persistenz haben eigene Einträge in derselben Zeile. Die serielle Messung nach dem letzten Hauptzweig-Merge hält bereits veröffentlichte Werte, Spec-Historie und Sensorbindungen. |
| Matrix, Stempel und E2E | Geprüft, ohne Befund. Die Matrix entsteht erneut nach dem letzten Hauptzweig-Merge. Stempelprüfung und nötige Integrationsläufe gelten für diesen Stand. Der geplante Diff berührt keinen Pfad nach `SPEC-542` Anm. 10 Nr. 7. Die Closure hält den Abgleich des tatsächlichen Diffs und fährt bei einem Auslöser sämtliche Targets auf dem Stand für `main`. Die Abschlussläufe sind seriell. |
| Lifecycle und Roadmap | Geprüft, ohne Befund. Der Archiv-Slot hat einen eigenen Anspruch, Zweig und Arbeitsbaum mit Pfadabgleich. Der bisherige Modulplatz ist für die Persistenzfolge weiter einzeln belegt. Der Roadmap-Eintrag trägt die Umplanung mit Datum und Grund. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Geteilter Startabgleich nennt nur einen möglichen Träger.

## Verdikt

**Merge-blockierend:** nein. Welle §5 regelt die Zuweisung der gemeinsamen Gate-Änderung. F-1 betrifft ihre
nachgelagerte Beschreibung in zwei Startabgleichen.

**Übergabe:** Der Planner kann den eigenen Archiv-Slot übernehmen. Der Abgleich zu F-1 ist erfüllt, wenn die
Starttexte den tatsächlich veröffentlichten Gate-Stand auf `main` einschließlich eines möglichen Belegs aus
341 berücksichtigen und bei noch offener Auswertung die Zuweisung aus Welle §5 voraussetzen.
