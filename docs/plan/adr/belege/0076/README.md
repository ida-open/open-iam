# Belege zu ADR-0076

Stand: 2026-12-02. Proben zu [ADR-0076](../../0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md); abgelegt nach
[MR-001](../../../../../harness/conventions/MR-001-belege-der-adrs.md). Die Messung der Regeln am Bestand steht im
[Messbericht](../0014/solid-messung/README.md) zu [ADR-0014](../../0014-solid-und-architecture-fitness-functions.md);
dieses Verzeichnis trägt, was die ADR darüber hinaus belegt.

Werkzeug: Detekt `2.0.0-alpha.6` aus dem Prüfer des Repos (`gradle/libs.versions.toml`), aufgerufen über
`tools/repo/gradle.sh solid` mit der Prüfmenge, die `make solid-check` bildet (Kotlin-Dateien ausser unter `docs/`,
`tools/` und `.harness/`). Aufruf: `bash docs/plan/adr/belege/0076/lauf.sh` aus der Wurzel; ohne Netz und ohne Docker.
Je Probe liegen `<probe>.yml` (Konfiguration), `<probe>.txt` (Befunde `pfad:zeile: regel`), `<probe>.exit` und, bei
ungültiger Konfiguration, `<probe>.log`. Die Konfigurationen tragen allein die Regel der Probe, ohne
`--build-upon-default-config`, wie die Konfiguration des Gates.

| Probe | Regel und Einstellung | Befunde | Was sie belegt |
|---|---|---|---|
| `ifc4`, `ifc5`, `ifc6` | `ComplexInterface` 4, 5, 6 | 2, 0, 0 | die zwei Funde bei 4 sind `RecordStore` (`Persistence.kt:95`) und `RecalculationStore` (`:176`) mit je fünf Funktionen; bei 5 meldet die Regel nichts |
| `cond3`, `cond4` | `ComplexCondition` 3, 4 | 1, 0 | der eine Fund ist `PackageJson.kt:32`; bei 4 bleibt nichts |
| `nest3`, `nest4` | `NestedBlockDepth` 3, 4 | 3, 0 | die drei Funde: `RuleChecker.kt:119`, `Pruefung.kt:92`, `Steuerung.kt:252` |
| `objekt11-ignorePrivate-true` | `TooManyFunctions` je Objekt 11, private Funktionen nicht gezählt (Einstellung des Gates) | 0 | bei der Einstellung des Gates meldet die Regel kein Objekt |
| `objekt11-ignorePrivate-false` | dieselbe Regel, private Funktionen gezählt (Einstellung der Messung) | 4 | `RulePackageReader`, `OrderStateMachine`, `ProvisioningRecords`, `Steuerung`: die Zahl des Messberichts |
| `largeclass300`, `largeclass350` | `LargeClass` 300, 350 | 3, 1 | zwei Testklassen und `Steuerung`; bei 350 bleibt allein `ProvisioningTest` |
| `notimpl-exceptions` | `NotImplementedDeclaration` unter `exceptions:` | 2 | die Regel meldet `TODO()` und `NotImplementedError` in der Sonde (`Sonde.kt` entsteht beim Lauf unter einem Verzeichnis in der Wurzel und wird entfernt); die Gruppe `exceptions` braucht kein eigenes `active: true` |
| `notimpl-style` | dieselbe Regel unter `style:` | Exit 1 | `validation: true` weist `style>NotImplementedDeclaration` ab (`.log`) |

**Gruppe der Regel im Jar.** `detekt-rules-exceptions-2.0.0-alpha.6.jar` führt
`dev/detekt/rules/exceptions/NotImplementedDeclaration.class`; `detekt-rules-style` führt die Klasse nicht, und
`default-detekt-config.yml` in `detekt-core-2.0.0-alpha.6.jar` führt `NotImplementedDeclaration` unter `exceptions:`
mit `active: false`. `ComplexInterface` (`allowedDefinitions` 10, `active: false`), `ComplexCondition`
(`allowedConditions` 3, `active: true`) und `NestedBlockDepth` (`allowedDepth` 4) liegen in `detekt-rules-complexity`.
Ein Aufruf liegt dafür nicht bei; die Jars liegen im Gradle-Cache des Repos.

**Wertklassen im Messbericht.** `konsist-messung.txt` führt in Hauptquellen 13 Zeilen `KONKRET`: 5 echte (`RuleStands`
dreimal, `ObjectComponent`, `RecalculationScheduler`) und 8 aus drei Wertklassen (`CauseSet` sechsmal, `BlfException`,
`Failed`). Der Messbericht schreibt „drei Fehltreffer (Wertklassen …)“ und meint drei Typen.

**Laufzeit.** [`laufzeit.txt`](laufzeit.txt) führt die Wandzeiten von `make solid-check` auf drei Rechnern bzw. Läufen:
die zwei Läufe des Messberichts (Rechner nicht genannt), sieben Läufe der Nachschau (Median 7,04 s) und fünf Läufe der
Einarbeitung (Median 8,31 s), je mit Kernzahl und Last, soweit bekannt. Sie tragen die Bezugsgröße der 10 s in der ADR.

## Konfiguration der Referenz (`tdswire-detekt.yml`)

Abgelegt, wie abgerufen: `config/detekt/detekt.yml` aus dem Repository `pt9912/tdswire` (ein Repository des
Auftraggebers dieses Repos, kein fremder Quelltext), Abrufdatum 2026-12-02, ohne Commit-Kennung. Ein Abrufskript liegt
nicht bei (nicht abgelegt). Sie trägt `warningsAsErrors: true`, den ktlint-Regelsatz des Wrappers mit je einem `active`,
die drei Stellvertreter (`CognitiveComplexMethod`, `ComplexInterface` unter `complexity:`, `NotImplementedDeclaration`
unter `exceptions:`) und `ForbiddenImport` je Schicht.

**Die Reihe „tdswire-Linie“ des Messberichts ist eine Nachbildung.** `konfig-tdswire-linie.yml` im Verzeichnis des
Messberichts führt Standardkonfiguration plus die drei Stellvertreter, ohne ktlint, ohne `ForbiddenImport` und ohne
`warningsAsErrors`. Die Zahlen der Reihe (1113 Befunde, 164 Ausnahmen, Zeiten) gelten für diese Nachbildung, nicht für
die abgelegte Konfiguration der Referenz.

## Hauptquellen als Geltungsbereich

Zur Änderung des Geltungsbereichs (SOLID-Menge: Dateien mit `/src/main/` unter `blf/` und `iam/`, 47 Dateien):

| Datei | Inhalt |
|---|---|
| `haupt-werte.yml`, `haupt-werte.txt` | ein Detekt-Lauf (`tools/repo/gradle.sh solid <liste> haupt-werte.yml <bericht>`) über die SOLID-Menge mit niedrigen Schwellen und `MaxLineLength` 120; je Zeile `pfad:zeile: regel \| Meldung` mit dem Wert; Baum des Laufs |
| `haupt-auszaehlung.sh`, `haupt-auszaehlung.txt` | rechnet aus den Rohdaten des Messberichts, `haupt-werte.txt` und den Proben dieses Verzeichnisses; kein Werkzeuglauf |

Die 660 Befunde „Haupt“ der Reihe „tdswire-Linie“ im Messbericht (Testquelle nach seiner Festlegung) sind 504 in `blf/`
und `iam/`, 18 in `referenzanwendung/src/main/` und 138 im Messwerkzeug; Test sind 453. Die 325 `MaxLineLength`
dieses Laufs gegen 324 der Rohdaten: Der Baum hat seitdem eine Zeile (`PackageApprovals.kt`) gewonnen.
