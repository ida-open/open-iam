**Vorgang:** slice-045
**Fund:** Der Abschluss erkannte ein rotes Ergebnis allein an `failures`/`errors` im Testbericht; ein Test-Task, den
Gradle nach einem Abbruch der Test-JVM rot meldete, bekam einen `PASS`-Stempel (Review F-1). `tools/repo/gradle.sh`
weist Init-Skripte im Gradle-User-Home ab, nicht unter `init.d/` der Distribution (Review F-7).
