**Vorgang:** slice-228
**Fund:** Die erste Build-Allowlist wies Produktionskanten aus erfassten Modulen ab. Die Referenzanwendung
lag außerhalb dieser Prüfung und konnte die Produktionsvariante des internen Testprojekts auflösen.
Die Nacharbeit prüft eingehende Projektabhängigkeiten bei der Gradle-Konfiguration des Hauptbuilds.
Eine zusätzlich eingetragene Referenzkante bricht den Testaufruf vor der Stempelplanung ab.
**Quelle:** [Code-Review F-1](../../../../../../reviews/2026-12-07-slice-228-code-review.md#findings)
und [Nachreview](../../../../../../reviews/2026-12-07-slice-228-code-review-r2.md#findings).
