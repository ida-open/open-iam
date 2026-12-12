# ADR-0105: Gradle-Daemon je Klon in den Gates, getrennt über die Kommandozeile

**Status:** Deprecated

**Datum:** 2026-12-11

**Autor:** Claude (Architect)

**Supersedes:** ADR-0104 (Verweis in §Geschichte)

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

`tools/repo/gradle.sh` ruft Gradle mit `--no-daemon` und `-Pkotlin.compiler.execution.strategy=in-process` auf. Jeder
Aufruf startet eine frische JVM und konfiguriert rund 40 Projekte; der Build des Prüfers von `make solid-check` startet
eine weitere. Gemessen auf `main` (2026-12-11), Stand ohne Codeänderung: je Gradle-Gate 20–33 s ohne einen gefahrenen
Test, `make gates` rund 4½ min. Was ein Stempel sagt, legt [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)
fest; `gradle.sh` gehört zum Rahmen nach Nr. 4 a). Die Targets mit Testumgebung
([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)) sind nicht Gegenstand dieser ADR.

Diese ADR übernimmt die Entscheidung der Vorgängerin (Daemon je Klon, am Ende von `make gates` beendet) und ersetzt ihr
Trennmittel. Unter Gradle 9.9.3 mit gemeinsamem Gradle-User-Home und `env -i` gilt:

- Ein `-Dopeniam.klon=…` in `org.gradle.jvmargs` steht nicht in der Kommandozeile des Daemons; Gradle reicht es je
  Build als veränderliche Eigenschaft durch. Aufrufe mit `/probe/a`, `/probe/a` und `/probe/b` liefen auf einem Daemon.
- Ein Argument ohne `-D`, `-XX:ErrorFile=<Wurzel>/build/gradle-daemon/hs_err_pid%p.log`, trennt: zweimal `probe-a` lief
  auf einem Daemon, `probe-b` auf einem zweiten. Das Argument steht in der Kommandozeile.
- `tools/repo/solid-fixtures.sh` fährt einen `solid-check` aus einer kopierten Wurzel unter `/tmp`. Das ist ein eigener
  Klon; sein Daemon überlebt `make gates`.

## Entscheidung

Wir wählen **ein Daemon je Klon, getrennt über ein Argument ohne `-D`, am Ende von `make gates` beendet**.

1. **Geltung.** Die Aufrufe von `gradle.sh`, die ein Target aus `make gates` fährt (`test`, `solid`), laufen mit
   Daemon. Jeder andere Aufruf (Durchstiche, `fetch`, `checksums`, `schema`, `messung`, `audit-chain-verify`,
   `version`) bleibt bei `--no-daemon`.
2. **Kennung des Klons.** `gradle.sh` hängt an die JVM-Argumente des Daemons
   `-XX:ErrorFile=<physischer Pfad der Wurzel>/build/gradle-daemon/hs_err_pid%p.log` und legt das Verzeichnis an.
   Gradle nimmt einen vorhandenen Daemon nur bei gleichem Argument, und es steht in seiner Kommandozeile; ein Klon an
   anderem Pfad bekommt nie den Daemon eines anderen, auch bei gemeinsamem Gradle-User-Home. Eine Eigenschaft mit `-D`
   ist kein Träger der Kennung.
3. **Kotlin bleibt `in-process`.** Ein Kotlin-Daemon entsteht nicht.
4. **Feste Umgebung für jeden Aufruf mit Daemon.** Jeder Aufruf nach Nr. 1 startet Gradle mit der festen Umgebung aus
   ADR-0070 Nr. 6 (`env -i`, `PATH`, `HOME`, `TZ=UTC`, `LANG=C.UTF-8`, die Werte des Skripts), nicht nur `test`.
5. **Ende.** Der letzte Schritt vor dem Gate-Nachweis beendet jeden Daemon, dessen Kommandozeile das Argument nach
   Nr. 2 für diese Wurzel trägt, und keinen anderen (`gradle --stop` beendete auch die Daemons anderer Klone). Als
   Schranke für abgebrochene Läufe und Einzel-Targets setzt `gradle.sh` die Leerlaufzeit auf zwei Minuten.
6. **Stempel.** Ein Lauf auf einem warmen Daemon desselben Klons ist ein sauberer Lauf, unter drei Bedingungen, die der
   umsetzende Slice belegt:
   - a) Tests laufen in Test-Workern, die Gradle je Build neu startet, nicht im Daemon; ihre Umgebung folgt Nr. 4.
   - b) Was den Daemon festlegt (JVM-Argumente, Umgebung, Leerlaufzeit), steht in `gradle.sh` und ist damit Eingang
     jeder Einheit, deren Lauf den Daemon nutzt.
   - c) `build-logic/` und der Build des Prüfers halten keinen Zustand zwischen zwei Builds (kein veränderliches
     statisches Feld, Build-Services allein je Build).

   Die Stichprobe nach ADR-0070 Nr. 8 bleibt.
7. **Kopierte Wurzeln.** Startet ein Skript Gradle mit Daemon aus einer kopierten Wurzel (etwa ein Fixture unter
   `/tmp`), ist die Kopie ein eigener Klon. Das Skript beendet deren Daemon nach Nr. 5 für diese Wurzel, auch beim
   Abbruch (im `trap`), bevor es die Kopie löscht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — kein Daemon (Ist) | Kein Prozess überlebt, jeder Lauf von null | Anlauf einer JVM und volle Konfiguration je Aufruf, 20–33 s je Gradle-Gate ohne Test |
| **B a) — Daemon je Klon, Kennung als Argument ohne `-D` (`-XX:ErrorFile`) (gewählt)** | Gradle vergleicht das Argument beim Wiederverwenden; Beenden und Prüfung lesen es aus der Kommandozeile; Absturzberichte landen im Klon | Ein JVM-Argument trägt nebenbei die Kennung; gezieltes Beenden und eine Prüfung sind nötig |
| B b) — Kennung über `-Djava.io.tmpdir=<Wurzel>/…` | Gehört zu den Eigenschaften, die Gradle vergleicht | Verlegt das Temp-Verzeichnis jedes Builds und Workers und ändert so das Verhalten von Tests und Plugins; die Trennung hängt an Gradles interner Liste |
| B c) — eigene Daemon-Registry je Klon | Getrennte Register; `--stop` träfe nur den eigenen Klon | Die Kennung steht nicht in der Kommandozeile, Beenden und Prüfung müssten Registerdateien lesen |
| B mit `-Dopeniam.klon` | Kein zweckfremdes Argument | Trennt nicht (Kontext) |
| C — ein Gradle-Aufruf für alle Gradle-Gates | Eine Konfiguration für alle | Der Prüfer ist ein eigener Build; Exit-Codes, Berichte je Gate und die Ordnungskanten von `make -j` gingen in einem Aufruf auf |
| D — Configuration Cache | Spart die Konfiguration selbst | Verlangt Verträglichkeit von `build-logic/` und jedem Plugin; ein Eingang, den Gradle nicht verfolgt, liefert eine alte Konfiguration zu neuen Dateien — der Stempel hasht anderes, als gelaufen ist |

## Konsequenzen

- Positiv: Ab dem zweiten Gradle-Aufruf eines `make gates` entfällt der Anlauf der JVM; kein Daemon überlebt
  `make gates`, und kein Klon nutzt den eines anderen (Nr. 2, 3, 5, 7).
- Negativ, akzeptiert: Nach einem roten oder abgebrochenen `make gates` und nach einem Einzel-Target lebt der Daemon bis
  zur Leerlaufzeit von zwei Minuten; er trägt die Kennung seines Klons.
- Negativ: Unter `make -j` können mehrere Daemons desselben Klons zugleich leben, je mit dem Heap aus
  `gradle.properties`, bis zum Ende von `make gates`.
- Folgepflicht: der umsetzende Slice — `gradle.sh`, `solid-fixtures.sh` nach Nr. 7, die Prüfung, die Spec-Stellen aus
  `Schärft:`, der Kommentar in `gradle.sh`, `harness/README.md` §Sensors.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Prüfung in den Settings jedes Builds, den `gradle.sh` mit Daemon startet (Wurzel und Prüfer) | Die Eingabe-Argumente der JVM des Builds enthalten das Argument nach Nr. 2 mit dem physischen Pfad der Wurzel; sonst bricht der Build ab, `gradle.sh` endet mit Exit 2 (fremder Daemon oder fehlende Kennung) | `make test`, `make solid-check` |
| Skript am Ende von `make gates`, nach dem Beenden nach Nr. 5 | Kein Prozess mit dem Argument dieses Klons und kein Kotlin-Daemon unter einem Daemon dieses Klons lebt; sonst Exit 1 mit Prozess-ID (überlebender Daemon) | `make gradle-daemon-check` |

Mutationsprobe des Slice: Beenden ausgelassen → Exit 1; Argument auf einen anderen Pfad → Exit 2; Strategie `daemon`
statt `in-process` → Exit 1; Beenden in `solid-fixtures.sh` ausgelassen → nach `make gates` lebt ein Daemon mit dem
Argument der Kopie (Probe des Slice; `make gradle-daemon-check` sieht nur den eigenen Klon).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- die Messung des Slice auf einem Stand ohne Codeänderung weniger als ein Viertel der Laufzeit von `make gates` spart —
  dann ist D zu wägen;
- eine Stichprobe nach ADR-0070 Nr. 8 nicht `PASS` ist und der Fall allein mit warmem Daemon auftritt;
- ein Speicherabbruch während `make gates` auftritt, an dem Daemons dieses Klons beteiligt sind;
- eine neue Gradle-Version das Argument nach Nr. 2 nicht mehr beim Wiederverwenden vergleicht (die Probe mit zwei
  Pfaden aus dem Kontext liefert einen Daemon);
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a) oder Nr. 6 abgelöst wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-11 | Proposed, löst ADR-0104 ab | [ADR-0104](0104-ausfuehrung-von-gradle-in-den-gates.md) |
| 2026-12-12 | Accepted durch den Menschen | — |
| 2026-12-12 | Deprecated: erster Re-Evaluierungs-Trigger eingetreten, Code nicht übernommen | [Closure-Notiz von slice-396](../planning/in-progress/slice-396-gradle-daemon-je-klon-in-den-gates.md#7-closure-notiz) |

**Vermerk (2026-12-12).** Der erste Re-Evaluierungs-Trigger ist eingetreten: `make gates` auf einem Stand ohne
Codeänderung brauchte vor der Umsetzung 118,5 s und 119,3 s, danach 113,3 s und 119,9 s; der Daemon sparte allein im
zweiten Gradle-Aufruf (`solid-check`) 2–3 s. Beleg ist die Messung in der Closure-Notiz von slice-396 (Zeile oben).
Der Code der Umsetzung wurde nicht nach `main` übernommen; `tools/repo/gradle.sh` ruft Gradle weiter mit
`--no-daemon`. Alternative D (Configuration Cache) wird nicht weiterverfolgt: Der Gradle-Anteil an `make gates` liegt
bei rund 30 von 119 s. Der Bedarf, für den diese Entscheidung stand, besteht nicht mehr; sie entfällt ohne Nachfolgerin.
