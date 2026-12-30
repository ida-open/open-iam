# Gemeinsamer Stand für den Abschluss von Slice 795

Der Zweig slice-795 vereinigt in a3489a759 den unabhängig geprüften Stand a8a781805 mit 6dc23eadc
aus slice-303checks einschließlich des Abschlusses von Slice 787. Der damalige Hauptzweig 9317b3b42
ist Vorfahr des gemeinsamen Commits. Die Sensorzeilen für make test und make e2e-embedded enthalten
die Fälle beider Zweige. Die Beschreibungen in harness/sensors/test.md und durchstich.md wurden
automatisch zusammengeführt und gegen 6dc23eadc abgeglichen. Der Lieferdiff gegen 6dc23eadc berührt
keine Hauptquellen. Die Matrix aus 6dc23eadc wurde zur Neuberechnung übernommen. Die von git
zusammengeführten Stempel prüft der Lauf gegen den neuen Stand.

## Rechner und Isolation

Der Rechner 82Y3 mit Intel Core i9-13900H besitzt 20 logische CPUs und 33.362.550.784 Byte RAM.
Nach Abzug der Reserve von 2 GiB beträgt das gemeinsame Budget 31.215.067.136 Byte.
Jeder Lauf hat seinen eigenen systemd-Scope mit 300 % CPU und einem Zeitlimit. Die CPU-Messungen
umfassen Nutzung und Drosselung. Die Arbeitsbäume von 795 und den parallelen Läufen haben getrennte
Gradle-Verzeichnisse. Die E2E-Läufe nutzen getrennte Compose-Projektnamen, Volumes, Netze und Ports.
Die Compose-Dateien entsprechen dem Stand des Paarversuchs. Der gemeinsame Hosthaushalt wird über
docs/plan/adr/belege/0239/budget.py gebucht. Der E2E-Beobachter nutzt paar.Run, die Protokolle enthalten
auch die Limits und Messungen je Dienst. Gleichzeitig laufende make-Aufrufe werden alle drei Sekunden
erfasst. Für Keycloak gilt die gemeinsame Exklusivsperre.

## Zusammenführung und Prüfläufe

Am 30.12.2026 startete um 07:13:07 MEZ der Lauf auf a3489a759 mit
make -k test contract-test spec-abdeckung integration-test stempel-check gates nach 0,095 s
Wartezeit. Der Scope war auf 4 GiB begrenzt, für Dienste waren 2 GiB gebucht. Nach 948,45 s
endete er mit Exit 0. Das Protokoll steht unter /tmp/795-combined1.log. 41 von 53 stempelbaren
Einheiten wurden übernommen, die zwölf übrigen bestanden frisch. Der Vertragsbericht nennt
637 Fälle mit PASS, davon je elf für core und memory am Laufport. Archiv und Persistenz auf
PostgreSQL sowie der Connector zu Keycloak bestanden die Integration frisch. Beide DDL-Stempel
waren gültig. stempel-check ist grün. Die Umzugsbilanz gegen 6dc23eadc zählt vier neue Fälle,
keinen bilanzpflichtigen Fall und keinen Befund. Commit 282e4d88b enthält die vom Lauf
geschriebenen Stempel.

Der Vergleich 6dc23eadc..655a53a2a betrifft die Doku zum Abschluss von 303,
655a53a2a..cce34c78c die Ansprüche von 789 und 312 mit Korrekturen der Verweise.
Beide Diffs bestehen ausschließlich aus Markdown unter docs/. Belege sind
/tmp/795-303-doc-diff.tsv und /tmp/795-303-claims-doc-diff.tsv. Die Übernahme in d58654509
bestand den Abgleich über basis_versuch aus tools/repo/doku-weg.sh gegen den ersten Elterncommit.
Der dabei übernommene Diff steht unter /tmp/795-doc-merge.tsv.

Die erste Matrix lief vor den Integrationen und konnte deren Stempel noch nicht übernehmen.
Nach dem Dokumentationsmerge liefen make spec-abdeckung docs-check-host erneut mit Exit 0 in
35,14 s nach 0,021 s Wartezeit. Alle 53 stempelbaren Einheiten wurden übernommen. Die Fallliste
weist 4.783 Fälle mit Kennung aus, darunter die 22 PASS am Laufport. Die Matrix nennt die gültigen
Integrationen und keine Befunde. Der Doku-Lauf prüfte 4.722 Dateien ohne Befund. Protokoll unter
/tmp/795-combined2.log. 674c28663 trägt die endgültige Matrix. Vor Beginn der E2E bestätigte
basis_versuch gegen .harness/state/gates-passed.tree ausschließlich Dokumentationsänderungen.
Der Git-Baum von 674c28663070aad730038f53a578cc711c4ef495 ist 4689ee00e6757c0ac4a492f4c19d170dd119da60.

## E2E-Abschlussläufe

Die beiden E2E-Targets laufen nacheinander auf 674c28663. Das Scope-Limit beträgt 3 GiB
ohne Swap, PostgreSQL ist auf 200 % CPU und 1 GiB begrenzt, jeder Archivdienst auf 100 % CPU und
0,5 GiB. Bei Keycloak kommen 200 % CPU und 1,5 GiB für Keycloak hinzu. Mit zwei Archivplätzen
bei Keycloak und vier bei Embedded betragen die Buchungen insgesamt 6,5 und 6 GiB.

make keycloak-e2e-embedded startete um 07:29:42 MEZ nach 0,481 s Wartezeit, lief 183 s und
endete mit Exit 0. Die XML-Berichte weisen 15 von 15 Fällen in keycloakTest und ganzerWegTest aus.
Der Scope verbrauchte 151,18 s CPU-Zeit, die Drosselung betrug 5,46 s. Beim Start lief auf
slice-636 make -k test contract-test spec-abdeckung integration-test stempel-check gates.
Während des Laufs kamen der nächste Gate-Lauf von 636, die Werkzeugprüfung und make hooks-install test
von 789 sowie make -k test process-proof-check von 312 hinzu. Messungen und Isolation stehen unter
/tmp/795-k795close.log, die Fallliste unter /tmp/795-k795close/k795close.json.

make e2e-embedded startete um 07:32:46 MEZ nach 0,340 s Wartezeit und endete um 08:03:00
nach 1.814 s mit Exit 0. Die XML-Berichte weisen 438 von 438 Fällen aus. Der Scope
verbrauchte 719,46 s CPU-Zeit, die Drosselung betrug 3,06 s. Beim Start liefen make gates von
636, make hooks-install test von 789 und make -k test process-proof-check von 312.
Ab 07:33:56 lief auch make e2e-embedded von 636. Im weiteren Verlauf liefen auf den
Arbeitsbäumen von 312 und 789 make test sowie bei 312 make -k test process-proof-check
und bei 789 make -k test contract-test integration-test spec-abdeckung stempel-check gates.
Messungen und Isolation unter /tmp/795-e795close.log, Fallliste unter
/tmp/795-e795close/e795close.json.

Alle drei lauf.tsv unter build/e2e/embedded weisen 674c28663, sauber ja und Exit 0 aus.
Es gab keine übersprungenen Fälle, keine Speicherabbrüche und keine Zeitüberschreitung.
Die JUnit-Berichte des vollständigen Durchstichs ergeben für die Fälle mit je 501 Objekten
28,865 s für L2 und 10,980 s für L4. Der stabile Wechsel dauerte 3,417 s, L3 1,285 s
und C11 3,710 s. Die beiden 501er-Fälle tragen zusammen 39,845 s bei. Die E2E-Targets
dauerten insgesamt 1.997 s, über den 1.200 s des Triggers T3 aus
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md). Für die
Closure ist dies beim bestehenden Eintrag BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger
zu berücksichtigen.

Der Arbeitsbaum war am Ende sauber. git diff --check cce34c78c HEAD ist grün.
Alle gebuchten Läufe sind beendet. Hauptzweig und Remote blieben unberührt.
