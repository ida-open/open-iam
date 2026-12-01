# Verifikation slice-045: Stempel der Test-Tasks — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §5, §6) und
die Spezifikation, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** slice-045 mit Plan `07140ee` bis `b30e0a6`, Bau `1ce14af` bis `fe4f597`, Fix `8fdaa7f`, Stempel
`b3e007c`, Korrekturen nach dem Review `a86ea9f` und `188f98a`; geprüft auf `origin/main` `b444395` im Arbeitsbaum
`verif-045`. Danach liefen andere Slices (slice-040, slice-041, slice-043, slice-047); sie schreiben Stempel und
ändern weder `tools/repo/stempel.sh` noch das Plugin `openiam.stempel`; `tools/repo/gradle.sh` bekam in `4ac1f35`
(slice-043) den Befehl `messung`, der Pfad von `test` ist unverändert. Eine Implementer-Datei
liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge und die Commit-Texte von `8fdaa7f` und `a86ea9f`. §7 des
Slice steht auf „Offen“ und trägt keine Belege.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w2. Implementer war w1, Review und Nachblick w3.

**Vorbehalt:** Dieser Rechner hat [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) vor der
Annahme kurz reviewt (Befunde F-1 bis F-3 zur Grenze gestempelt/ungestempelt) und die Stichprobe gegen die erste
Fassung mitgeprägt. Die Probe (w1 #1 bis #10) und die Angriffe auf die Stempel (H1 bis H6) stammen von den anderen
Rechnern. Geprüft ist hier die Konformität von Code und Plan mit der ADR, nicht die ADR selbst; was an ihr auffiel,
steht unter „An den Architect“ ohne Bewertung. An Plan, Code und Review von slice-045 hat dieser Rechner keinen Anteil.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-045-stempel-der-test-tasks.md` (§1 bis §8)
- Review [2026-12-01-slice-045.md](2026-12-01-slice-045.md) (Stand `1571adf`); Nachblick von w3 ohne Dokument, laut
  Auftrag: F-1 und F-2 geschlossen, N-1 LOW in die Closure, N-2 INFO
- Accepted: [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) vollständig (Nr. 1 bis 8,
  §Befunde der Belege, §Konsequenzen, Fitness Function, Trigger), Belege `docs/plan/adr/belege/0070/` (Probe w1,
  `angriffe-w3/`); [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md),
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
- [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme); `SPEC-513` (Anm. 6 in §7, mit
  Nr. 5 in der nachgezogenen Fassung), `SPEC-024`, `SPEC-121` Nr. 2, `SPEC-111`, `SPEC-065`
- `tools/repo/stempel.sh`, `tools/repo/gradle.sh`, `build-logic/src/main/kotlin/openiam.stempel.gradle.kts`,
  `openiam.library.gradle.kts`, `build.gradle.kts`, `repo.mk`, `Makefile`, `.gitattributes`,
  `tools/repo/environment-inventory.txt`, `harness/README.md` §Sensors, `docs/developer/bauen-und-testen.md`
- `AGENTS.md` §3 (3.1 bis 3.8)

## Urteil

**Die drei Liefer-Punkte und `make gates` sind bestätigt; das Review liegt vor.** `make test` übernimmt genau die
Einheiten mit unverändertem Eingangs-Hash und fährt die übrigen samt Stichprobe: Eine Quelländerung in `blf-rules` fährt
dessen Einheiten auf beiden JDKs und die von `blf-catalog`, `blf-engine` und `blf-policy`, sonst nichts außer der
Stichprobe (P1); eine Änderung allein unter `docs/` fährt nur die Stichprobe (P2). Ein roter Test schreibt keinen
Stempel und endet rot, nach der Rücknahme entstehen die Stempel byte-gleich neu (P3). Die beiden Befunde, die das Review
Closure-blockierend nannte, sind im Code geschlossen und hier aus dem richtigen Grund rot belegt: Eine Test-JVM mit
`halt(1)` hinterlässt keinen `PASS`-Stempel, auch nicht als Stichprobe (F-1: P4, P4b, P4c); mit zurückgenommenem Fix
aus `8fdaa7f` endet die Selbstprobe mit Exit 2 (F-2: P10). Jeder rote Fall der Fitness Function ist belegt.

**Kein Befund verlangt vor der Closure einen Ausgang im Code (kein HIGH, kein MEDIUM).** Vier LOW: `plan` übernimmt
einen Stempel mit unbekanntem Feld, den `check` ablehnt (V-1); der Bericht nennt eine Einheit, deren Task Gradle rot
meldet, `PASS` und schweigt über ihren gelöschten Stempel (V-2); `make gates` endet bei der Stichprobe mit Exit 2, nicht
mit dem Exit 1, den DoD 3 nennt (V-3); Review-Befunde ohne Ausgang und Plan §3 nicht nachgezogen (V-4), darunter
`STICHPROBE`, das `SPEC-513` über Nr. 8 der ADR hinaus zusagt (V-5). Die INFO-Befunde sind Abweichungen zwischen
Plan-Text und Code, Ränder und Messwerte für die Closure.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **1 Spezifikation** mit eigener `SPEC`-Kennung nach der Folgepflicht | bestätigt, mit V-5 und V-6 | `SPEC-513` in §7 (Tabellenzeile, Anm. 6), Commit `57ca58c`, Nr. 5 ergänzt in `a86ea9f`: Kennung (Nr. 1), Ort und Format (Nr. 2), Eingänge nach Nr. 4 a) und c) der ADR (Nr. 3), Hash-Funktion samt Selbstprobe und „nicht stempelbar“ (Nr. 4), Rahmen (Nr. 5), Stichprobe (Nr. 6), Ergebnisstatus gegen `SPEC-121` Nr. 2, `SPEC-111`, `SPEC-065` (Nr. 7), `make stempel-check` (Nr. 8). `SPEC-024` nennt die Übernahme. Die Menge der Einheiten nennt allein Test-Tasks („Weitere Einheiten gibt es nicht“). Keine ADR, kein Slice, keine Welle, kein Commit in den neuen Zeilen; `make docs-check` grün (Klasse `spec-straten`) |
| **2 `make test` übernimmt und fährt**, Stempel nach `PASS`, Rahmen, Bericht | bestätigt, mit V-1 und V-2 | P1 (8 gelaufen, 14 übernommen, 2 Stichprobe; Gradle fährt genau diese zehn Tasks), P2 (22 übernommen, 2 Stichprobe), P3/P3b (`FAIL`, Exit 2, kein Stempel; danach 24 Stempel byte-gleich zu `HEAD`), P6 (falscher Hash fährt), P8 (nicht stempelbar mit Grund), P12 (Rahmen im Test sichtbar), P15 (`ERROR` ohne Bericht). Hülle aus `stempelHuelle` im selben Gradle-Lauf, der übersetzt; Kommentar an den Test-Tasks in `openiam.library.gradle.kts` nennt die Übernahme. Bericht je Einheit `gelaufen`/`stichprobe`/`uebernommen`/`nicht stempelbar` mit Kennung, Hash und Ergebnis, Zählzeile `22 von 24 stempelbaren Einheiten uebernommen` |
| **3 `make stempel-check`** in `GATE_CHECKS`, rote Fälle der Fitness Function | bestätigt, Belege abweichend (V-3, V-7) | `repo.mk`: `GATE_CHECKS += stempel-check`, Ordnungskante `stempel-check: \| test $(TOOL_CHECKS)`; `make -n -j4 gates` ordnet `gradle.sh test` → `stempel.sh check` → `record-gates.sh`, `make -j4 gates` grün in dieser Folge. Rot: Werkzeugsatz mit gleichförmigem `sha256sum` (P11, Exit 2), Stempel `durchstich` und Stempel eines entfernten Projekts (P7), unbekanntes Feld (P7), `ergebnis FAIL` (P13, über das Skript), von Hand passender Stempel für einen fehlschlagenden Test unter der Stichprobe (P5b: `make gates` rot mit `Stichprobe test-blf-api-jdk21 ist FAIL; Stempel … geloescht`) |
| `make gates` grün | bestätigt | Exit 0 auf `b444395`, Wandzeit 54,4 s (erster Lauf im frischen Arbeitsbaum); `22 von 24 stempelbaren Einheiten uebernommen`, Stichprobe `test-blf-api-jdk21` und `test-open-iam-provisioning-jdk21` `PASS`; `stempel-check: Selbstprobe und Stempel gueltig`; `d-check: 374 Datei(en) geprüft, 0 Befund(e)`. `make -j4 gates` danach Exit 0 mit derselben Stichprobe. Kein geänderter Stempel im Baum |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt, Nachblick ohne Dokument (V-11) | Report von w3, Implementer w1. F-1 und F-2 hier geschlossen belegt (P4, P4b, P4c, P10) |
| Doku-Update | bestätigt, mit V-9 | `harness/README.md` §Sensors: Zeilen `make stempel-check` und `make stempel-treiber` mit Bindung an [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `make test` mit der Übernahme; `docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks; `AGENTS.md` §3.8 mit Falsch/Richtig, Begründung, Durchsetzung und Auflösungs-Trigger; `.gitattributes` `stempel/** merge=stempel`; `hooks-install: stempel-treiber`. Treiber wirksam: P14 |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen bis Closure | siehe §Offen bis Closure |

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `verif-045` auf `b444395`; jede Mutation vor dem nächsten Lauf mit `git checkout -- stempel/`
bzw. Entfernen der neuen Datei zurückgesetzt, danach `git status` leer. Exit: `make` meldet ein gescheitertes Target mit
2; der Exit des Skripts steht dahinter, wo er abweicht.

| Befehl bzw. Probe | Erwartet | Exit | Maßgebliche Zeilen |
|---|---|---|---|
| `make gates` | grün | 0 | siehe DoD |
| `make -j4 gates` | grün, Reihenfolge test → stempel-check → Nachweis | 0 | dieselbe Stichprobe wie im Lauf ohne `-j`; `gates-passed.*` nach `stempel-check` geschrieben |
| `make stempel-check` einzeln | fährt `make test` vorher | 0 | `22 von 24 …`, `Selbstprobe und Stempel gueltig` |
| P1 Kommentarzeile in `blf-rules/…/RuleChecker.kt` | `blf-rules`, `blf-catalog`, `blf-engine`, `blf-policy` je jdk21/jdk25 fahren, übrige übernommen | 0 | 8× `gelaufen PASS`, 2× `stichprobe PASS`, `14 von 24`; Gradle fährt genau diese zehn Tasks; 8 Stempel neu |
| P2 Zeile an `docs/developer/bauen-und-testen.md` | nur Stichprobe | 0 | `test-blf-engine-jdk25`, `test-blf-model-jdk21` `stichprobe PASS` (rotiert gegenüber dem sauberen Stand), Rest übernommen |
| P3 neue, nicht versionierte Testklasse mit `assertEquals(1, 2)` in `blf-model` | `FAIL`, kein Stempel, alle Dependents fahren | 2 / 1 | `test-blf-model-jdk21 gelaufen FAIL`, ebenso jdk25; Gradle-Exit ≠ 0, darum verlieren alle 22 gefahrenen Einheiten ihren Stempel; `blf-api` übernommen |
| P3b Testklasse entfernt | Stempel entstehen neu | 0 | `0 von 24`, 22 gelaufen + 2 Stichprobe `PASS`; `git status` leer, also byte-gleich zu `HEAD` |
| P4 Testklasse mit `Runtime.getRuntime().halt(1)` in `blf-api` (F-1) | kein `PASS`-Stempel | 2 / 1 | Gradle `finished with non-zero exit value 1`; Bericht `test-blf-api-jdk21 gelaufen PASS` (V-2); Stempel gelöscht |
| P4b derselbe Stand | nicht übernommen, wieder rot | 2 / 1 | `0 von 24`; `stempel.sh check` danach 0 (kein Stempel unter `stempel/`) |
| P4c Stempel von Hand mit dem Hash aus P4, `STICHPROBE=test-blf-api-jdk21` | Stichprobe fährt, Stempel gelöscht | 2 / 1 | `stichprobe PASS` (V-2), Stempel gelöscht, keine Zeile „Stichprobe … geloescht“ |
| P5a/P5b Testklasse mit `assertEquals(1, 2)` in `blf-api`, Stempel von Hand mit dem Hash aus dem Bericht, `make gates STICHPROBE=test-blf-api-jdk21` | `make gates` rot mit Einheit und Stempel | 2 / 1 | `Stichprobe test-blf-api-jdk21 ist FAIL; Stempel stempel/test-blf-api-jdk21 (7748916e…) geloescht`; `make: *** [repo.mk:45: test] Error 1` |
| P6 `hash` in `stempel/test-blf-catalog-jdk25` auf Nullen | Einheit fährt, Stempel neu | 0 | `gelaufen PASS (ab664f12…)`; Stempel gleich `HEAD` |
| P7 fünfte Zeile `rechner w2` an `test-blf-rules-jdk21`, `ergebnis FAIL` an `…-jdk25`, Stempel `durchstich` und `test-blf-entfernt-jdk21` | `make stempel-check` rot | 2 / 1 | drei Befundzeilen (kein Stempel einer Einheit ×2, `unbekanntes Feld: rechner w2`); `test-blf-rules-jdk21 uebernommen PASS` im vorangehenden `make test` (V-1); der `FAIL`-Stempel wurde vom Lauf überschrieben (V-7) |
| P8 symbolischer Link `blf-security/link-nach-docs` → `docs/`; `blf-process/.gitignore` mit `*.tmp` und `probe.tmp` | nicht stempelbar mit Grund, fährt | 0 | `nicht stempelbar (symbolischer Link …) PASS`, `nicht stempelbar (ignorierte Datei …/probe.tmp) PASS`; `18 von 20`; kein Stempel geschrieben |
| P9 `.harness/state/tools` vorübergehend auf eine Schatten-Ablage, deren `gradle/` auf die Inhalte des geteilten Homes verweist, plus `init.gradle.kts`, `init.d/a.gradle`, `gradle.properties` | Exit 2 | 2 je Fall | `make test` bricht schon in `build-tools-verify` ab (`gradle startet nicht: gradle.sh: … liegt vor`); `gradle.sh test` direkt mit `init.gradle`: Exit 2; ohne Zusatz grün (`22 von 24`); Verknüpfung danach zurück, geteiltes Home unberührt |
| P10 `--directory` auch für Glob-Pfade (Fix `8fdaa7f` zurückgenommen) | Selbstprobe Exit 2 | 2 | `Selbstprobe: ein ignoriertes Verzeichnis ausserhalb der Eingaenge aendert einen Glob-Eingang (ignorierte Datei w/)`; `make stempel-check` rot, kein Plan, kein Stempel |
| P11 `sha256sum` vor dem `PATH`, das jede Summe gleich liefert | Exit 2 | 2 | `Selbstprobe: fester Baum ergibt 0000…, erwartet 7295fb9b…` |
| P12 Test in `blf-api` schreibt Arbeitsverzeichnis und Umgebung; gestartet mit `VERIF_PROBE=1 TZ=Europe/Berlin LC_ALL=C.UTF-8` | Rahmen nach Nr. 6 | 0 | `wd=/tmp/tmp.…/arbeit/blf-api-test`, leer; `TZ=UTC`, `LANG=C.UTF-8`, kein `LC_ALL`, kein `VERIF_PROBE`; Umgebung `GRADLE_OPTS, GRADLE_USER_HOME, HOME, JAVA_HOME, LANG, PATH, PWD, TZ`. Der Test schrieb über einen absoluten Pfad, das akzeptierte Negativ |
| P13 `ergebnis FAIL` in einem Stempel, `stempel.sh check` direkt | rot | 1 | `Zeile 4 ist nicht 'ergebnis PASS': ergebnis FAIL` |
| P14 Konflikt an `stempel/test-blf-api-jdk21` über `git merge-tree --write-tree` zweier unverknüpfter Commits (temporärer Index) | ohne Treiber Konflikt, mit `-c merge.stempel.driver=true` eigene Seite | 0 | ohne: Stufen 1/2/3; mit: Baum mit der eigenen Seite (`hash aaaa…`), kein Konflikt. Keine Zweige, keine Konfiguration geändert |
| P15 nur `src/test/resources/verif.txt` in `open-iam-access` | Einheit entsteht, kein Bericht | 2 / 1 | `test-open-iam-access-jdk21 gelaufen ERROR`, Gradle `NO-SOURCE` (V-8) |
| Nr. 3 der ADR: Tests mit Testumgebung | nicht im gestempelten Task | – | `durchstichTest` und `keycloakTest` sind eigene Tasks im Quellsatz `durchstich` und passen nicht auf `test\|testJdk[0-9]+`; `referenzanwendung:test` ist `NO-SOURCE`. Suche über alle `src/test/` nach Testcontainers, Docker, JDBC, Compose: allein `KeycloakTargetTest` mit einem `HttpsServer` im Prozess auf `127.0.0.1` und `keytool` der laufenden JDK, keine Testumgebung |
| `make docs-check` mit diesem Bericht | grün | 0 | `d-check: 375 Datei(en) geprüft, 0 Befund(e)` |

Gradle-Dauer je Lauf (Zeile `BUILD … in`): 15 bis 17 s mit 21 oder 22 übernommenen Einheiten, 24 s mit keiner, 38 s im
ersten Lauf des frischen Arbeitsbaums (Übersetzen); Last ≈ 4 bei 8 Kernen.

## ADR-0070 gegen die Umsetzung

| Nr. | Zusage | Ergebnis |
|---|---|---|
| 1 Lockerung, `PASS` mit Herkunft | übernommenes Ergebnis `PASS` mit Kennung und Hash, kein `SKIPPED` | konform: Zeile `uebernommen PASS (stempel/<Kennung>, <Hash>)`; Gradle meldet den Task `SKIPPED`, der Bericht des Laufs nicht |
| 2 a) Einheiten | je Projekt mit Tests und je JDK, Test-Task ohne Testumgebung | konform: 24 Einheiten = 12 Projekte × 2 JDKs; b) und c) nach Plan §1 nicht in diesem Slice |
| 3 nie gestempelt | Übersetzen, Durchstich, Tests mit Testumgebung in eigenem Task | konform (Zeile Nr. 3 oben); `stempel-check` lehnt einen Stempel `durchstich` ab (P7) |
| 4 a), c) Eingänge | Rahmen, Hash-Funktion samt Liste, ganzes Projektverzeichnis der Hülle aus Gradle | konform: `RAHMEN` in `stempel.sh` deckt die Liste der ADR wörtlich samt `tools/repo/stempel.sh`; Hülle aus `compileClasspath`, `testCompileClasspath`, `testRuntimeClasspath`, nur Projekte des eigenen Builds; P1 |
| 5 Hash-Funktion | `ls-files -co --exclude-standard`, NUL-Serialisierung, Exit 2, nicht stempelbar | konform: P3 (neue Datei), P8, P10, P11; Gitlink nicht geprobt |
| 6 Rahmen | Exit 2 bei Init-Skript und `gradle.properties`, feste Umgebung, `--continue`, leeres Arbeitsverzeichnis außerhalb, Ergebnis aus dem Testbericht | konform: P9, P12, P15; Grenze V-2 |
| 7 Stempel | vier Zeilen, allein der Lauf nach beobachtetem `PASS`, Treiber | konform: P3/P3b, P4 (kein Stempel bei Gradle rot), P14; V-1 zur Lesart in `plan` |
| 8 Stichprobe | zwei Einheiten mit passendem Stempel, Auswahl nach Hash des Arbeitsbaums, stabil auf demselben Stand; nicht `PASS` → Stempel gelöscht, Exit 1 mit Einheit und Stempel | konform in der Wirkung: P2 (rotiert), drei Läufe auf `b444395` mit derselben Auswahl, P5b; Abweichungen V-3 (Exit), V-2 (Meldung bei `halt`), V-5 (`STICHPROBE`) |
| Fitness Function | Selbstprobe, Stempel-Prüfung, Stichprobe | je roter Fall belegt (DoD 3) |
| §Befunde der Belege | Ausgänge w1 #1 bis #10, H1 bis H6 | stichprobenhaft bestätigt: w1 #1 (P3), #5 (P9), #8 (P12), #9 (P3: beide JDKs und alle Dependents im selben Lauf), H1 (P11), H3 (P8); übrige siehe Review §Ausgänge |

**Spezifikation präzisiert, mit einer Ausnahme:** `SPEC-513` Nr. 1 bis 5, 7 und 8 lesen die ADR enger oder gleich
(Klassenpfade benannt, Zeilenform, Exit-Codes, Gradle-Exit 0 als Bedingung des Stempels). Nr. 6 sagt mit `STICHPROBE`
eine festgelegte Auswahl zu, die Nr. 8 der ADR nicht kennt (V-5). Lastenheft und Sicht sind unverändert.

## Plan gegen Code

| Plan-Stelle | Code | Ergebnis |
|---|---|---|
| §3 Tabelle, neun Zeilen | jede Datei wie genannt; zusätzlich `.gitattributes` (in der Zeile `repo.mk`) | konform |
| §3 Ansatz „Die Spezifikation zuerst“ | `1ce14af` (Übernahme) und `55e3972` (Stempel) vor `57ca58c` (`SPEC-513`) | abweichend, Review F-3 ohne Ausgang (V-4) |
| §3 Kennung `test-<projekt>-jdk<n>` aus `openiam.jvm.test` | so umgesetzt; `SPEC-513` sagt `<artifactId>` | V-6 |
| §3 ein Gradle-Lauf, `stempelHuelle`, `stempelPlan`, `onlyIf`, Testberichte gelöscht | so umgesetzt; `ERROR` ohne Bericht (P15) | konform |
| §3 Hash und Stichprobe, `STICHPROBE` für den roten Beleg | so umgesetzt; `STICHPROBE` wirkt in jedem Lauf, nicht allein im Beleg | V-5 |
| §3 `make stempel-check` liest `build/stempel/einheiten`, ohne Liste Exit 2 | so umgesetzt | konform |
| §3 gradle.sh: Exit 2 bei Init-Skript, fester Rahmen, `stempel.sh abschluss` | so umgesetzt, dazu `init.d/` | konform |
| Korrektur `a86ea9f`: Stempel nur nach Gradle-Exit 0 | `SPEC-513` Nr. 5 nachgezogen, §3 und §6 nicht | V-4 |
| Korrektur `8fdaa7f`: Glob-Pfade ohne `--directory`, leere Planfelder als `-`; Glob-Fall in der Selbstprobe (`a86ea9f`) | §3 nicht nachgezogen | V-4 |
| §1 Out-of-Scope | keine Fixture-Stempel, kein Wächter auf `stempel/`, kein Volllauf, keine feineren Einheiten, kein Build-Cache | konform |
| §5 Closure-Trigger „nach einem Commit allein unter `docs/` außer der Stichprobe kein Test-Task“ | P2 (Änderung im Arbeitsbaum, nicht committet; der Hash liest den Arbeitsbaum) | erfüllt auf diesem Stand; die Closure misst auf ihrem Stand |

## Hard Rules (`AGENTS.md` §3)

| Regel | Ergebnis |
|---|---|
| 3.1 Gepinnte Werkzeuge | konform: `env`, `mkdir`, `rm`, `mv`, `chmod`, `ln`, `cat`, `sort`, `grep`, `mktemp`, `xargs`, `uname` im Repo-Inventar, `git`, `sha256sum`, `bash` im Harness-Inventar; `make environment-check-repo` grün |
| 3.2 Suppression-Verbot | konform: keine Inline-Suppression in `build-logic`, `stempel.sh`, `gradle.sh` |
| 3.3 git mv | konform: `ba9539e`, `eba0ef9` reine Moves |
| 3.4 Straten ohne Abwärtsverweis | konform: `SPEC-513`, `SPEC-024` und Historie ohne ADR, Slice, Welle, Commit |
| 3.5 Accepted-ADRs | konform: letzte Änderung an der ADR-Datei ist `ec6f1af` (Annahme); kein Commit des Slice berührt sie |
| 3.6 Lockerung nur mit ADR | konform: die Übernahme trägt [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1, Accepted vor dem Start (Trigger §4) |
| 3.7 Kommentare | konform: Kopf von `stempel.sh`, Plugin und `repo.mk` im Indikativ (Zusage, Kopplung, Grenze) |
| 3.8 Stempel allein aus dem Lauf | konform auf dem Stand: alle 24 Stempel passen zu ihrem Hash (22 übernommen, zwei Stichproben `PASS`), P3b schreibt sie byte-gleich neu. Die Regel hält der Reviewer; `plan` ist an einer Stelle lockerer als `check` (V-1) |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW | `stempel_lesen` bricht bei einer fünften Zeile mit Befund ab, setzt aber `STEMPEL_HASH` nicht zurück; `plan` prüft allein den Hash und übernimmt die Einheit. P7: `test-blf-rules-jdk21 uebernommen PASS` mit Zeile `rechner w2`, `make test` Exit 0; erst `make stempel-check` weist den Stempel ab. `SPEC-513` Nr. 2 verlangt „genau vier Zeilen“, Nr. 6 übernimmt bei „dem Hash … ihres Stempels“. Kein neuer falscher Grünfall: Der Hash muss passen, also ist es das akzeptierte Negativ des von Hand geschriebenen Stempels; `make gates` bleibt rot. Die Lesart von `plan` und `check` weicht ab. | `SPEC-513` Nr. 2, Nr. 6; Fitness Function „Stempel-Prüfung“ | `tools/repo/stempel.sh` · `STEMPEL_BEFUND="unbekanntes Feld: $zeile" && return 0` |
| V-2 | LOW | Endet ein Test-Task bei Gradle rot, ohne dass ein Bericht einen Fehler trägt (`halt(1)`), nennt der Bericht die Einheit `gelaufen PASS` bzw. `stichprobe PASS`; der Stempel wird nach `SPEC-513` Nr. 5 gelöscht, ohne dass eine Zeile es sagt. Bei der Stichprobe fehlt damit die Zeile „Stichprobe … ist …; Stempel … geloescht“, die Nr. 8 der ADR („mit Einheit und Stempel“) verlangt. Richtung sicher: Exit ≠ 0, kein Stempel (P4, P4c). Möglicherweise deckungsgleich mit N-1 des Nachblicks, das hier nicht dokumentiert vorliegt. | ADR Nr. 6, Nr. 8; `SPEC-513` Nr. 5, Nr. 6; `SPEC-121` Nr. 2 | `tools/repo/stempel.sh` · `if [ "$rc" -ne 0 ] && [ "$entscheidung" != nicht-stempelbar ]; then` |
| V-3 | LOW | DoD 3 verlangt für den roten Fall der Stichprobe „`make gates` Exit 1 mit Einheit und Stempel“, Nr. 5 und Nr. 8 der ADR trennen Exit 2 (Werkzeugfehler) von Exit 1. `make` endet bei jedem gescheiterten Target mit 2 (P5b: `make gates` 2, Skript 1); die Trennung trägt allein das Skript. §6 führt das als Grenze; DoD 3 ist mit dieser Abweichung abzuhaken oder neu zu fassen. | DoD 3; ADR Nr. 5, Nr. 8 | Slice §2 DoD 3 · „(`make gates` Exit 1 mit Einheit und Stempel)“ |
| V-4 | LOW | Plan und Review sind nach den Korrekturen nicht nachgeführt: §3 und §6 nennen weder die Bedingung „Stempel nur nach Gradle-Exit 0“ (`a86ea9f`) noch den Glob-Fall der Selbstprobe und die Zeilenform `-` (`8fdaa7f`); die letzte Änderung der Slice-Datei ist `b30e0a6`. F-3, F-4 und F-6 des Reviews haben keinen Ausgang, F-5 und F-7 gehen laut Review an die Closure der Welle. | Review §Verdikt (Rückkante Review → Plan §3) | Slice §3 · „Ansatz:“ |
| V-5 | LOW | `SPEC-513` Nr. 6 sagt `STICHPROBE=<Kennung>[,<Kennung>]` als feste Auswahl zu; Nr. 8 der ADR sagt, die Auswahl folge dem Hash des Arbeitsbaums. Die Variable wirkt in jedem `make test` und `make gates` (P4c, P5b), der Bericht zeigt eine festgelegte Auswahl wie eine rotierte. Damit geht die Spezifikation über die Entscheidung hinaus, die sie präzisiert; Review F-4, ohne Ausgang. | ADR Nr. 8; `SPEC-513` Nr. 6 | `tools/repo/gradle.sh` · `[ -z "${STICHPROBE:-}" ] \|\| printf '%s\n' "$STICHPROBE" >"$lauf/stichprobe"` |
| V-6 | INFO | `SPEC-513` Nr. 1 nennt die Kennung `test-<artifactId>-jdk<n>`, Plan §3 und Code nehmen den Gradle-Projektnamen. Heute gleich: keine Publikation setzt eine `artifactId`, Gradle nimmt den Projektnamen. | `SPEC-513` Nr. 1 | `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` · `val projektName = project.name` |
| V-7 | INFO | Der rote Fall „ein `FAIL`“ von DoD 3 zeigt sich über `make stempel-check` nur bei einer nicht stempelbaren Einheit: Sonst fährt das vorangehende `make test` die Einheit (der Stempel passt nicht) und überschreibt ihn mit `PASS` (P7). Belegt ist er über `stempel.sh check` direkt (P13). Die Richtung ist sicher; der DoD-Beleg nennt den Weg. | DoD 3 | `repo.mk` · `stempel-check: \| test $(TOOL_CHECKS)` |
| V-8 | INFO | Ein Projekt mit Testressourcen, aber ohne Testklassen wird Einheit und endet `ERROR` (Gradle `NO-SOURCE`, kein Bericht), `make test` rot (P15); vor dem Slice war der Fall grün. Folgt aus `SPEC-513` Nr. 1 („mit Testquellen“, `allSource` samt Ressourcen) und Nr. 5; §6 nennt den Rand nicht. | `SPEC-513` Nr. 1, Nr. 5 | `openiam.stempel.gradle.kts` · `if (!sourceSets.getByName("test").allSource.isEmpty) {` |
| V-9 | INFO | Auf diesem Rechner ist `merge.stempel.driver` nicht gesetzt (`core.hooksPath` schon): `make hooks-install` lief vor `stempel-treiber`. Ohne Treiber bleibt ein Konflikt unter `stempel/` ein gewöhnlicher Konflikt (P14, ohne `-c`). Jeder Rechner fährt `make hooks-install` einmal neu; die Zahl der von Hand aufgelösten Konflikte ist ein Trigger der ADR. | ADR Nr. 7, Trigger „mehr als fünf Merge-Konflikte“ | `repo.mk` · `hooks-install: stempel-treiber` |
| V-10 | INFO | Messwerte für die Ausgänge in §6 und die Trigger: übernommen 22 von 24, nicht stempelbar 0 von 24; Gradle 15 bis 17 s mit Übernahme, 24 s ohne, die Ersparnis also ≈ 8 s je Lauf (§6 nennt ≈ 4 s); `make gates` 54,4 s im ersten Lauf, nahe am Trigger 60 s. Ein Rechner, Last ≈ 4. | ADR §Re-Evaluierungs-Trigger; Slice §6 Risiken 2 und 7 | Slice §6 · „spart die Übernahme heute ≈ 4 s je Lauf“ |
| V-11 | INFO | Der Nachblick von w3 zu F-1 und F-2 hat kein Dokument, ebenso N-1 und N-2. Die Schließung von F-1 und F-2 belegt dieser Bericht (P4, P4b, P4c, P10); die Closure-Notiz verweist darauf und nennt N-1 und N-2 im Wortlaut. | Review §Verdikt | `docs/reviews/2026-12-01-slice-045.md` · „Closure-blockierend: ja — F-1 (HIGH) und F-2 (MEDIUM)“ |

### An den Architect (unbewertet)

- A-1: Nr. 5 und Nr. 8 der [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) sagen Exit 1 bzw. 2
  von `make gates` zu; GNU make meldet jedes gescheiterte Target mit 2 (V-3).
- A-2: Nr. 6 der ADR nimmt das Ergebnis eines Test-Tasks aus seinem Testbericht. Ein Task, den Gradle rot meldet,
  dessen Bericht keinen Fehler trägt, ist nach diesem Wortlaut `PASS`; `SPEC-513` Nr. 5 schließt die Stempel-Seite, das
  Ergebnis bleibt `PASS` (V-2).
- A-3: `SPEC-513` Nr. 6 sagt `STICHPROBE` zu, Nr. 8 der ADR nicht (V-5).

## Nicht geprüft

- Zwei gleichzeitige `make test` in verschiedenen Klonen auf demselben Rechner; ein zweiter Rechner oder eine zweite
  Plattform.
- Ein echter `git merge` mit eingerichtetem Treiber (P14 nutzt `git merge-tree` mit `-c`).
- Gitlink unter einem Eingang; Init-Skripte unter `init.d/` der Distribution (Review F-7); `files(…)` außerhalb des
  Projektverzeichnisses.
- `GRADLE_USER_HOME` aus der Umgebung allein im Code gelesen (`gradle.sh` setzt es aus der Verknüpfung), nicht geprobt.
- Nr. 4 b) der ADR (Fixture-Sätze) — Gegenstand von slice-046.

## Offen bis Closure

- DoD: keiner der Punkte ist abgehakt; DoD 3 mit den Abweichungen V-3 und V-7, DoD 2 mit V-1 und V-2.
- Ausgänge der Review-Befunde F-3, F-4 (V-5), F-6, N-1, N-2; F-5 und F-7 an die Closure der Welle; Plan §3 nach
  `8fdaa7f` und `a86ea9f` (V-4).
- Closure-Notiz mit Lerneintrag; Finding-Klassen des Reviews und dieser Verifikation in §7.
- Beobachtungs-Register: `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` — heute kein dritter Beleg: Jeder `Test`-Task hat
  die Form `test`/`testJdk<n>` oder ist `durchstichTest`/`keycloakTest` mit Testumgebung. Der Rand aus V-8 ist zu
  sichten.
- Ausgänge der sieben Risiken aus §6. Daten: Risiko 1 — P12 zeigt, dass ein Test über einen absoluten Pfad schreibt und
  liest, ohne dass ein Eingang es sieht; Risiko 2 und 7 — V-10; Risiko 3 — Zahl der von Hand aufgelösten Konflikte
  unter `stempel/` (V-9); Risiko 4 — siehe Register; Risiko 5 — V-3; Risiko 6 — `make stempel-check` fährt `make test`
  vorher (bestätigt).
- §5: Messung auf dem Closure-Stand nach einem Commit allein unter `docs/` (P2 auf diesem Stand).
- Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.
