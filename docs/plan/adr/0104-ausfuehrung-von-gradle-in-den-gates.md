# ADR-0104: Ausführung von Gradle in den Gates

**Status:** Deprecated

**Datum:** 2026-12-11

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:** keine Anforderung des Lastenhefts; die Laufzeit der Gates ist ein Werkzeug der Entwicklung.
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Nr. 4 a) Rahmen, Nr. 6 fester Rahmen der Test-Läufe),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md) (gepinnte Werkzeuge)

**Schärft:** [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 6, Rahmen der
Läufe) und eine neue Kennung in [§7](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) für Daemon
und Prüfung. Diese ADR ändert keine Spec-Datei; die Schärfungen landen mit dem umsetzenden Slice.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

`tools/repo/gradle.sh` ruft Gradle mit `--no-daemon` und `-Pkotlin.compiler.execution.strategy=in-process` auf. Der
Grund steht nur im Kommentar dort: Kein Daemon bleibt stehen, zwei Klone teilen keinen Prozess. Weder Plan noch ADR legt
es fest. Jeder Aufruf startet damit eine frische JVM und konfiguriert rund 40 Projekte ohne Configuration Cache; der
Build des Prüfers von `make solid-check` startet eine weitere.

Gemessen auf `main` (2026-12-11), Stand ohne Codeänderung, Gates einzeln nacheinander: rund 4½ min, je Gradle-Gate
20–33 s ohne einen gefahrenen Test (`test`, `contract-test`, `solid-check`, `solid-fixtures`, `coverage-check`,
`coverage-fixtures`, `stempel-check`, `architecture-fixtures`). Ein Teil davon ist der Lauf von `make test`, den die
Ordnungskanten der Einzel-Targets wiederholen; in einem `make gates` fährt er einmal. Der Anlauf je Gradle-Aufruf
bleibt.

Was ein Stempel sagt, legt [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) fest: Ein Lauf mit gleichem
Eingang hat `PASS` beobachtet. `gradle.sh` gehört zum Rahmen nach Nr. 4 a) und ist damit Eingang jeder Test-Einheit;
`fixtures-solid-check` führt es ebenfalls. Die Targets mit Testumgebung
([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)) laufen nicht in `make gates` und sind nicht
Gegenstand dieser ADR.

## Entscheidung

Wir wählen **B — ein Daemon je Klon, am Ende von `make gates` beendet**.

1. **Geltung.** Die Aufrufe von `gradle.sh`, die ein Target aus `make gates` fährt (`test`, `solid`), laufen mit
   Daemon. Jeder andere Aufruf (Durchstiche, `fetch`, `checksums`, `schema`, `messung`, `audit-chain-verify`,
   `version`) bleibt bei `--no-daemon`.
2. **Kennung des Klons.** `gradle.sh` hängt an die JVM-Argumente des Daemons `-Dopeniam.klon=<physischer Pfad der
   Wurzel>`. Gradle nimmt einen vorhandenen Daemon nur bei gleichen JVM-Argumenten; ein Klon an anderem Pfad bekommt
   damit nie den Daemon eines anderen, auch bei gemeinsamem Gradle-User-Home.
3. **Kotlin bleibt `in-process`.** Ein Kotlin-Daemon entsteht nicht.
4. **Feste Umgebung für jeden Aufruf mit Daemon.** Jeder Aufruf nach Nr. 1 startet Gradle mit der festen Umgebung aus
   ADR-0070 Nr. 6 (`env -i`, `PATH`, `HOME`, `TZ=UTC`, `LANG=C.UTF-8`, die Werte des Skripts), nicht nur `test`. So
   ist der Daemon gleich, gleich welches Gate ihn gestartet hat.
5. **Ende.** Der letzte Schritt vor dem Gate-Nachweis beendet jeden Daemon, dessen Kommandozeile die Kennung dieses
   Klons trägt, und keinen anderen (`gradle --stop` beendete auch die Daemons anderer Klone desselben
   Gradle-User-Home). Als Schranke für abgebrochene Läufe und Einzel-Targets setzt `gradle.sh` die Leerlaufzeit des
   Daemons auf zwei Minuten.
6. **Stempel.** Ein Lauf auf einem warmen Daemon desselben Klons ist ein sauberer Lauf, unter drei Bedingungen, die der
   umsetzende Slice belegt:
   - a) Tests laufen in Test-Workern, die Gradle je Build neu startet, nicht im Daemon; ihre Umgebung folgt Nr. 4.
   - b) Was den Daemon festlegt (JVM-Argumente, Umgebung, Leerlaufzeit), steht in `gradle.sh` und ist damit Eingang
     jeder Einheit, deren Lauf den Daemon nutzt; eine Änderung daran lässt jede solche Einheit fahren.
   - c) `build-logic/` und der Build des Prüfers halten keinen Zustand zwischen zwei Builds (kein veränderliches
     statisches Feld, Build-Services allein je Build).

   Der Daemon trägt dann zwischen zwei Builds nur geladene Klassen und den JIT-Stand, keinen Eingang des Ergebnisses.
   Die Stichprobe nach ADR-0070 Nr. 8 bleibt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — kein Daemon (Ist) | Kein Prozess überlebt, keine Kennung nötig, jeder Lauf von null | Anlauf einer JVM und volle Konfiguration je Aufruf, 20–33 s je Gradle-Gate ohne Test |
| **B — ein Daemon je Klon über `-Dopeniam.klon`, Ende mit `make gates` (gewählt)** | Spart Anlauf und JIT ab dem zweiten Aufruf; die Trennung der Klone übernimmt Gradles Prüfung der JVM-Argumente; Gates bleiben einzeln aufrufbar | Gezieltes Beenden und eine Prüfung sind nötig; nach einem abgebrochenen Lauf lebt der Daemon bis zur Leerlaufzeit; Speicher bleibt bis zum Ende belegt |
| C — ein Gradle-Aufruf für alle Gradle-Gates | Eine Konfiguration für alle | Der Prüfer ist ein eigener Build; Exit-Codes und Berichte je Gate und die Ordnungskanten von `make -j` gingen in einem Aufruf auf; die Gates wären nicht mehr einzeln lauffähig |
| D — Configuration Cache | Spart die Konfiguration selbst, auch ohne Daemon | Verlangt Verträglichkeit von `build-logic/` und jedem Plugin, Aufwand unbekannt; ein Eingang der Konfiguration, den Gradle nicht verfolgt, liefert eine alte Konfiguration zu neuen Dateien — der Stempel hasht dann anderes, als gelaufen ist |
| B + D | Größter Gewinn | Trägt das Risiko von D; erst wägen, wenn B allein nicht reicht (Trigger) |

## Konsequenzen

- Positiv: Ab dem zweiten Gradle-Aufruf eines `make gates` entfällt der Anlauf der JVM; der Grund des Ist bleibt
  gewahrt (Nr. 2, 3, 5).
- Negativ, akzeptiert: Nach einem roten oder abgebrochenen `make gates` und nach einem Einzel-Target lebt der Daemon bis
  zur Leerlaufzeit von zwei Minuten. Er trägt die Kennung seines Klons; kein anderer Klon nutzt ihn, und ein späterer
  Lauf desselben Klons nutzt ihn unter Nr. 6.
- Negativ: Unter `make -j` können mehrere Daemons desselben Klons zugleich leben, je gleichzeitigem Gradle-Aufruf
  einer, jeder mit dem Heap aus `gradle.properties`, bis zum Ende von `make gates`.
- Folgepflicht: der umsetzende Slice — `gradle.sh`, die Prüfung, die Spec-Stellen aus
  `Schärft:`, der Kommentar in `gradle.sh`, `harness/README.md` §Sensors.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Prüfung in den Settings jedes Builds, den `gradle.sh` mit Daemon startet (Wurzel und Prüfer) | Die JVM des Builds trägt `openiam.klon` gleich dem physischen Pfad der Wurzel; sonst bricht der Build ab, `gradle.sh` endet mit Exit 2 (fremder Daemon oder fehlende Kennung) | `make test`, `make solid-check` |
| Skript am Ende von `make gates`, nach dem Beenden nach Nr. 5 | Kein Prozess mit der Kennung dieses Klons und kein Kotlin-Daemon unter einem Daemon dieses Klons lebt; sonst Exit 1 mit Prozess-ID (überlebender Daemon) | `make gradle-daemon-check` |

Mutationsprobe des Slice: Beenden ausgelassen → Exit 1; Daemon mit anderer Kennung → Exit 2; Strategie `daemon` statt
`in-process` → Exit 1.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Messung des Slice auf einem Stand ohne Codeänderung weniger als ein Viertel der Laufzeit von `make gates` spart —
  dann ist D zu wägen;
- eine Stichprobe nach ADR-0070 Nr. 8 nicht `PASS` ist und der Fall allein mit warmem Daemon auftritt (ein Fall) —
  dann trägt Nr. 6 nicht;
- ein Speicherabbruch während `make gates` auftritt, an dem Daemons dieses Klons beteiligt sind;
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a) oder Nr. 6 abgelöst wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-11 | Proposed | — |
| 2026-12-11 | Accepted, vorab durch den Menschen | — |
| 2026-12-12 | Abgelöst durch ADR-0105 (Nr. 1 bis 6 übernommen, Kennung des Klons ersetzt, Nr. 7 neu) | [ADR-0105](0105-trennung-der-gradle-daemons-je-klon.md) |
| 2026-12-12 | Deprecated mit ADR-0105 | [ADR-0105](0105-trennung-der-gradle-daemons-je-klon.md) |

**Vermerk (2026-12-12).** Die Entscheidung dieser ADR (Option B, Nr. 1 bis 6) ging vollständig in
[ADR-0105](0105-trennung-der-gradle-daemons-je-klon.md) auf, angenommen am 2026-12-12. Diese übernahm Nr. 1 bis 6,
ersetzte die Kennung des Klons nach Nr. 2, weil ein `-D` in `org.gradle.jvmargs` unter Gradle 9.9.3 keine Daemons
trennt, und brachte Nr. 7 (kopierte Wurzeln) neu hinzu. ADR-0105 ist `Deprecated`, ihr erster
Re-Evaluierungs-Trigger ist eingetreten, und kein Code der Umsetzung liegt auf `main`. Ein unabhängig gültiger Teil
bleibt nicht: Die Abgrenzung der Targets mit Testumgebung und die Feststellung zum Kommentar in `gradle.sh` stehen im
Kontext und entscheiden nichts. `tools/repo/gradle.sh` ruft Gradle weiter mit `--no-daemon` (Option A, Ist).

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
