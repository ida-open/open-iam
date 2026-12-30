# Slice 636 · Gemeinsamer Stand aus 303, 795 und 636

Die Übergabe der Umsetzung und der Mutationsbelege liegt unter [Übergabe](2026-12-30-slice-636-uebergabe.md). Zum
unabhängigen Review gehören [Review](2026-12-30-slice-636-review.md),
[Nacharbeit](2026-12-30-slice-636-korrekturen.md) und [Nachschau](2026-12-30-slice-636-nachschau.md). Die Nachschau
bestätigt die Behebung von F-1 bis F-4 am Stand `2fb434e03`.

## Zusammenführung

Auf dem Zweig `slice-636` vereint `c5dc9aef3` den Stand `2fb434e03` mit `a8a781805`. Der gemeinsame Stand
`2568c600d7da845deb5a8c035dd8fed41ef4f5ad` enthält über `a3489a759` auch `6dc23eadc` aus 303. Die Sensorzeilen für
die neuen Regel- und Prozessfälle und die Fälle zum Schlüsselwechsel stehen zusammen in `harness/README.md`. Die
zugehörigen Sensorbeschreibungen sind erhalten.

`PseudonymSignals.kt` ist bytegleich mit der in 795 eingeführten Aufzeichnung aus `07c883cdf`. In
`ProtectedValuesFixture.kt` kommen gegenüber `a3489a759` nur der Import für `Calculated` und das berechnete Feld mit
dieser Annotation hinzu. Alle übrigen von 636 geänderten Kotlin-Dateien entsprechen der Nachschau. Der Diff zu 795
enthält ausschließlich Änderungen an Tests, Dokumentation und generierten Nachweisen.

## Lauf des gemeinsamen Stands

`make -k test contract-test spec-abdeckung integration-test stempel-check gates` in `open-iam-636`, eigene
Gradle-Ablage, eigener systemd-Scope mit 300 % CPU und 4 GiB, gemeinsam reserviert mit 2 GiB für Testdienste und 2
GiB Hostreserve. Log unter `/tmp/636-combined.log`. JVM-Lauf auf JDK 21 und 25 erfolgreich, 41 von 53 stempelbaren
Einheiten übernommen. Alle 637 Vertragsfälle bestanden. Die erzeugte Matrix enthält 4794 Fälle mit Kennung, 576
Festlegungen ohne Nachweis und 0 Befunde.

Die drei Integrationstests liefen neu, beide DDL-Einheiten wurden übernommen. Alle fünf Einheiten bestanden.
Stempelprüfung und Gates waren erfolgreich. Exit 0 nach 951 s. Nur die Läufe haben die Nachweise unter `stempel/`
erzeugt. `bebcf75e7` enthält die Matrix und die 21 geänderten Stempeldateien.

## Stand vor dem E2E-Abschluss

`00aa41681` präzisiert im Plan die E2-Mutation der Gruppe a. Der Dekorator zählt auch vernichtete MAC-Schlüssel mit.
Das entspricht dem Eingriff in `ReadableEqualityForms.load` aus `/tmp/636-muta.diff`. V-1 ist laut
[Verifikation](2026-12-30-slice-636-verifikation.md) damit behoben. Die fachlichen Zusagen bleiben unverändert.

Der Merge `3c5c6e9ea499ff82124fb1b628e81dd8e9a9945e` schließt `674c28663` aus 795 einschließlich `main` auf
`cce34c78c` ein. Die Matrix des umfassenderen 636-Laufs und alle Stempel aus `bebcf75e7` blieben dabei bytegleich.
Der direkte Diff zu `2568c600d` umfasst 60 Pfade unter `docs/` und 21 unter `stempel/`. Die Prüfung der
Merge-Differenz mit `git diff --check` war leer.

## Geltung für spätere Abschlüsse

Nach SPEC-542 Anm. 10 Nr. 6 b und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) bleiben die E2E-Belege bei
nachfolgenden reinen Dokumentations-Merges gültig. Vor dem Merge nach `main` den direkten Diff des nachstehend
belegten Commits zum endgültig zusammengeführten Baum prüfen, einschließlich beider Pfade bei Umbenennungen
(`git diff --no-renames --name-only`). Unter die Ausnahme fallen `docs/`, `spec/`, `stempel/`, `.claude/`,
`.harness/` und Markdown-Dateien. Unter `referenzanwendung/` und `referenzanwendung-typen/` löst jede geänderte
Datei aus, auch Markdown. Bei einer einzigen Änderung außerhalb der Ausnahme müssen beide Targets auf dem neuen
Stand erneut nacheinander laufen. Die Gültigkeit aller Integrationsstempel bleibt bei jeder Closure erforderlich.
Ein reiner Dokumentationsstand wird mit `make docs-check-host` geprüft.

## Schlussprüfung

`make gates` auf dem sauberen Stand `3c5c6e9ea499ff82124fb1b628e81dd8e9a9945e` endete nach 204 s mit Exit 0. Die 53
von 53 stempelbaren Testeinheiten wurden übernommen. Vertragsprüfung, Prozessnachweise, Stempelprüfung und
Dokuprüfung waren grün. Log unter `/tmp/636-combinedhead.log`. Der Diff gegen `main` auf `cce34c78c` enthält keine
Änderung in `src/main/`.

## Abschlussläufe

Es gelten [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Beide Targets verwenden denselben sauberen Commit `3c5c6e9ea499ff82124fb1b628e81dd8e9a9945e`, eigene Ablage für
Gradle und temporäre Dateien, eigene Compose-Projekte und getrennte Laufkennungen. Rechner `legion7i16` mit 20
logischen CPUs und 33362550784 Byte RAM. Gemeinsames RAM-Budget 31215067136 Byte nach 2 GiB Reserve. Die Buchung
schließt die jeweiligen Dienste ein. Der Beobachter läuft mit 100 % CPU und 256 MiB, das Target mit 300 % CPU, 3 GiB
RAM, Swap 0 und 3600 s Timeout. Für PostgreSQL gelten 200 % und 1 GiB, je Archiv 100 % und 512 MiB, für Keycloak 200
% und 1,5 GiB. Reserviert wurden einschließlich der Dienste für Embedded 6 GiB und für Keycloak 6,5 GiB. Die beiden
Targets von 636 laufen nacheinander. Keycloak nutzt die gemeinsame Sperre.

### make e2e-embedded

Start am 30.12.2026 um 07:33:56 MEZ nach 0,231 s Wartezeit. Laufzeit 1851 s, Exit 0, 449/449 Fälle erfolgreich.
Laufkennung `openiam-durchstich-791929-8783`. Der Vergleich mit `/tmp/795-e795close/e795close.json` ergibt 438
übernommene Fälle, keine entfallenen Fälle und elf zusätzliche bestandene Fälle. Davon gehören vier zu
`PseudonymRegelvergleichDurchstichTest`, fünf zu `PseudonymProzessvergleichDurchstichTest` und zwei zu
`ProzessPseudonymDurchstichTest`.

Gleichzeitig liefen `make e2e-embedded` von 795 und zeitweise die Prüfungen `make hooks-install test`,
`make -k test process-proof-check`, `make test` und
`make -k test contract-test integration-test spec-abdeckung stempel-check gates` in anderen Arbeitsbäumen. Der
direkte Abgleich der beiden Embedded-Protokolle zeigt keine Überschneidung der beobachteten Containernamen,
beschreibbaren Mounts, Netze und Ports. Die gemeinsamen Reservierungen und getrennten Gradle-Ablagen wurden vor dem
Start geprüft.

Beobachtete CPU-Nutzung und Drosselung in Sekunden im Scope 738,77 / 6,33, für PostgreSQL 651,51 / 0,01 und über die
beobachteten Archive 587,90 / 7,35. Kein OOM-Abbruch, kein Timeout. Der Runner prüfte den Abbau der Laufprojekte vor
der Freigabe. Die Einzelwerte stehen in `/tmp/636-e636close.log`. Testausgabe und JUnit-Auswertung liegen unter
`/tmp/636-combined-e2e/e636close.log` und `/tmp/636-combined-e2e/e636close.json`.

### make keycloak-e2e-embedded

Start am 30.12.2026 um 08:04:50 MEZ nach 0,233 s Wartezeit. Laufzeit 180 s, Exit 0, 15/15 Fälle erfolgreich in
`keycloakTest` und `ganzerWegTest`. Laufkennungen `openiam-keycloak-4078783-21871` und
`openiam-keycloak-4110474-15324`. Zeitgleich liefen `make test`,
`make -k test contract-test integration-test spec-abdeckung stempel-check gates` und ab 08:07:28 auch ein fremdes
`make e2e-embedded`.

Beobachtete CPU-Nutzung und Drosselung in Sekunden im Scope 150,89 / 6,62, über die beobachteten PostgreSQL-Dienste
10,63 / 0,00, Keycloak-Dienste 117,79 / 64,74, Hilfscontainer 0,75 / 0,01 und Archive 4,74 / 0,03. Kein OOM-Abbruch,
kein Timeout. Der Runner prüfte den Abbau der Laufprojekte vor der Freigabe. Die Einzelwerte stehen in
`/tmp/636-k636close.log`. Testausgabe und JUnit-Auswertung liegen unter `/tmp/636-combined-e2e/k636close.log` und
`/tmp/636-combined-e2e/k636close.json`.

Die drei Belege `build/e2e/embedded/*/lauf.tsv` nennen den identischen Commit, jeweils `sauber ja` und Exit 0. Die
eigenen Buchungen sind freigegeben. Der Arbeitsbaum ist sauber, `git diff --check cce34c78c HEAD` blieb ohne Befund.
Keine offenen Produktbefunde. Dokumentationsabschluss und Merge liegen bei der Koordination.
