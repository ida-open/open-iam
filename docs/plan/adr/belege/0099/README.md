# Belege zu ADR-0099

Erkundungslauf, auf den sich [ADR-0099](../../0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) stützt:
Laufzeit der Test-Tasks mit und ohne Messung und die Abdeckung je Modul. Ein Image gibt es nicht; Gradle lief direkt
am Rechner mit den gepinnten Werkzeugen. Alle Dateien liegen, wie der Lauf sie schrieb; abgelegt hat sie ein späterer
Schritt aus dem Arbeitsverzeichnis des Laufs.

**Aufbau.** 2026-12-10, Linux x86_64, Wegwerf-Arbeitsbaum (`git worktree add --detach`) auf `0d63d83db`. Gradle 9.9.3
über `gradlew`, JDK 21.0.13.1, `--no-daemon`, `--continue`. Gefahren ist allein der Test-Task `test` jedes Projekts,
also die JDK 21; kein `testJdk25`, kein Stempel, nicht `make test`. Die Prüfsummen prüfte Gradle nur nachsichtig
(`--dependency-verification lenient`), weil JaCoCo nicht in `gradle/verification-metadata.xml` steht; `jacoco.log` nennt
die nicht verzeichneten Artefakte. JaCoCo 0.8.15 über das Gradle-Plugin `jacoco`, eingehängt per Init-Skript.
Konkurrierende Arbeit im Messfenster ist nicht festgehalten; jede Zeit ist ein einzelner Lauf ohne Wiederholung.

| Probe | Aufruf | Protokoll | Ergebnis |
|---|---|---|---|
| Übersetzen vorab | [`run.sh`](run.sh), `testClasses` | [`warm.log`](warm.log) | Exit 0 |
| JaCoCo-Agent auflösen | [`run.sh`](run.sh), Init-Skript [`jacoco.init.gradle.kts`](jacoco.init.gradle.kts) | [`fetch.log`](fetch.log) | Exit 0, `org.jacoco.agent:0.8.15` |
| Test-Tasks ohne Messung | [`run.sh`](run.sh), `test` | [`base.log`](base.log) | Exit 0, 303 s ([`run.log`](run.log), `sek=`) |
| Test-Tasks mit Messung, Bericht je Modul | [`run.sh`](run.sh), `test` mit [`jacoco.init.gradle.kts`](jacoco.init.gradle.kts) | [`jacoco.log`](jacoco.log) | Exit 0, 315 s ([`run.log`](run.log), `sek=`); die Zeit enthält `jacocoTestReport` je Modul |
| Abdeckung je Modul allein durch die eigenen Tests | [`parse.py`](parse.py) über [`reports.txt`](reports.txt) | — | [`ergebnis.txt`](ergebnis.txt) |
| Aggregiert: alle Ausführungsdaten gegen den Hauptcode jedes Moduls | Init-Skript [`aggregate.init.gradle.kts`](aggregate.init.gradle.kts), Task `jacocoAggregated`; Aufruf nicht abgelegt | [`agg.log`](agg.log) | Exit 0, 12 s (letzte Zeile `BUILD SUCCESSFUL`); [`agg-ergebnis.txt`](agg-ergebnis.txt) über [`agg-reports.txt`](agg-reports.txt) |

Rechnung: Mehrzeit der Messung 315 s − 303 s = 12 s, rund 4 %. Beide Läufe übersetzten nicht neu (`warm.log` davor);
der zweite löschte vorher die Testergebnisse, damit jeder Test-Task fährt.

Nicht abgelegt: die Ausführungsdaten (`*.exec`, 21 Dateien, zusammen 1,6 MB), die XML-Berichte von JaCoCo und der
Aufruf der Aggregation, der die Ausführungsdaten in ein Verzeichnis kopierte und `jacocoAggregated` fuhr. `run.sh` nennt
Pfade des Rechners und des Arbeitsverzeichnisses, das es nicht mehr gibt.

Nicht gemessen: die JDK 25, ein Lauf über `make test` mit Stempeln, die Größe einer Messdatei in der Form der ADR,
die Dauer der Auswertung ohne Gradle-Start, Streuung.

**Erster Bericht des Laufs nach Nr. 9.** [`durchstiche/`](durchstiche/README.md): `make durchstich-abdeckung` auf Commit
`0999b2e7d`, Abdeckung je Modul durch die Durchstiche, durch `make test` und vereinigt, mit Laufzeit.
