# Nachschau: slice-061, Testressourcen-Buildbindung — 2026-12-21

**Rolle:** Reviewer · **Prüfstand:** `99aa0e860` · **Diff:** `043297f48..99aa0e860`.
Gegenstand ist allein T-1 des Standträger-Unit-Reviews. Normen SPEC-279, SPEC-081 und AGENTS.md §3.6/§4.
Eingänge: der feste Diff, der bisherige Testreview und die bereits beobachteten Architektur- und Doku-Läufe R14.
Der Reviewer hat keine Änderungen vorgenommen und keine erneuten Läufe gestartet.

## T-1: vollständige konkrete Testressourcen-Bindung

**Geschlossen.** Die einzige Änderung der exakten Referenz-Buildform in
`tools/repo/architecture-referenzanwendung.gradle.kts` ist die Aufnahme der tatsächlich vorhandenen neutralen
historischen Layoutressource `stand-cause-legacy-layouts.yaml` in die schon bestehende Testressourcenkopie.
Der lesende Vergleich der gesamten Build-Datei und ihrer Sollform ergibt identische Gradle-Anweisungen. Es besteht
allein eine textuelle Abweichung im Kommentar zur Testressourcengruppe. Der tatsächliche Testressourcen-Umfang,
alle bisherigen Dependencies und Build-Anweisungen sind durch die unveränderte exakte Formregel erfasst.

Das konkrete Artefakt wird weiterhin im vorhandenen `processTestResources`-Lauf aus dem Durchstich-
Ressourcenverzeichnis für den neuen regulären Unit-Test gebunden. Die Rolle des Artefakts wurde im vorigen
Review als fachlich erforderlich bestätigt. Die neue Sensorzeile und `harness/sensors/architecture-check.md`
beschreiben diese Testresource-Bindung. Produkt-Hauptquellen, Dependency-Konfiguration, Architekturregeldatei,
Coverage-Schwellen und die übrigen Werkzeug- und Sollformquellen sind unverändert.

**Laufbelege:** `/tmp/061-coverage-buildform-r14.log`, Zeile 9, meldet `gesamt: 0 Befund(e)` des tatsächlichen
Architekturlaufs. Zeile 21 und `/tmp/061-coverage-buildform-docs-r14.log`, Zeile 12, melden keine Dokumentations-
befunde. Die geprüfte konkrete Ergänzung hält damit dieselbe exakte Buildformregel wie der frühere Bestand.

**Verdikt:** Die gezielte Nachschau ist abgeschlossen. T-1 ist behoben. Kein weiterer blockierender Befund im
geforderten Prüfumfang. Die bestehenden vollständigen Produkt-, Coverage-, Architektur- und Gate-Pflichten gelten
für die Gesamtabnahme weiterhin.
