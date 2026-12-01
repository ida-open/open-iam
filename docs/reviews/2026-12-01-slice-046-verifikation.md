# Verifikation slice-046: Stempel der Fixture-Sätze — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §5, §6) und
die Spezifikation, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** slice-046 mit Plan `17482d3`, Bau `2466a1e`, Stempel `2add0fe`, Review `520e3c3`, Korrektur zu Review
F-1 `03cdec8` und Stempel danach `6da6d37`; geprüft auf `6da6d37` im Arbeitsbaum `verif-046`. Eine Implementer-Datei
liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge und die Commit-Texte, für die Korrektur der Text von
`03cdec8` („der Lauf liest aus dem Beispielbaum genau `git ls-files -co --exclude-standard`“). §7 des Slice steht auf
„Offen“ und trägt keine Belege.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w2. Implementer war w1, Review w3.

**Vorbehalt:** Dieser Rechner hat slice-047 verifiziert, also die Beispiele, die slice-046 stempelt, und vor der Annahme
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) kurz reviewt sowie slice-045 verifiziert (V-1, V-2
dort sind Mitnahmen hier). An Plan, Code und Review von slice-046 hat er keinen Anteil.

**Eingang:**

- Slice-Plan [slice-046](../plan/planning/in-progress/slice-046-stempel-der-architektur-einheiten.md) (§1 bis §8)
- Review [2026-12-01-slice-046.md](2026-12-01-slice-046.md) (Stand `2add0fe`; F-1 bis F-7)
- Verifikation [2026-12-01-slice-045-verifikation.md](2026-12-01-slice-045-verifikation.md) (V-1, V-2, V-5/F-4)
- Accepted: [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Nr. 2 b) und c), 3, 4 b) und c),
  5, 7, 8, §Umfang der Ablösung, §Konsequenzen, Fitness Function),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
  `SPEC-513` Anm. 6 Nr. 1 bis 9, `SPEC-082`, `SPEC-024`
- `tools/repo/stempel.sh`, `tools/repo/architecture-fixtures.sh`, `tools/repo/gradle.sh`, `repo.mk`, `a-check.mk`,
  `.gitignore`, `harness/README.md` §Sensors, `harness/sensors/architecture-check.md`,
  `docs/developer/bauen-und-testen.md`, `AGENTS.md` §3 (3.1 bis 3.8)
- Vorgabe des Menschen: Fixtures, die einen Prüfer prüfen, laufen einmal und legen einen Stempel ab; sie laufen nur
  wieder, wenn sich der Prüfer ändert (Pin, Konfiguration, Regeldaten, Skript, Fixture), nie wegen einer Änderung an
  Projektquellen

## Urteil

**Die drei Liefer-Punkte und `make gates` sind bestätigt; das Review liegt vor.** Jeder Teil der Eingangsliste des
Satzes fährt ihn, wenn er sich ändert: `.a-check.yml`, Sollform, Wert von `A_CHECK_REF`, Aufruf- und Laufskript,
Beispieldatei, erwartete Menge und Hash-Funktion (P1, P2, P3). Projektquelle, Projekt-Build-Datei und Doku fahren ihn
nicht, der Satz wird übernommen, während die Test-Einheiten der Hülle fahren (P4) — das ist die Vorgabe des Menschen.
Die Korrektur zu Review F-1 wirkt aus dem richtigen Grund: Mit ignorierten Dateien unter `build/`, `.gradle/` und
`.kotlin/` im Beispielbaum sehen Hash und Lauf dieselbe Liste, der Lauf endet `PASS`, das Skript vor `03cdec8` auf
demselben Baum mit Exit 1 (P5). Die roten Fälle sind belegt: geschwächte Regel (P8), Wert nicht im Hash (P9),
Stichprobe mit Projektverstoß (P10), Stempel eines entfernten Satzes und für `architecture-check` (P11, P12).

**Kein Befund ist Closure-blockierend (kein HIGH, kein MEDIUM).** Zwei LOW:
Die Korrektur zu F-1 nimmt eine gelöschte, noch versionierte Beispieldatei in die Liste des Laufs, der Hash nicht; der
Lauf endet dann mit `tar`-Fehler als `ERROR`, Exit 2 (V-1). Plan §3 ist nach `03cdec8` nicht nachgezogen, Review F-3
und F-4 haben keinen Ausgang (V-2). Vier INFO: N-1 aus slice-045 zur Hälfte (V-3), keine Prüfung der Eingangsliste
gegen `SPEC-513` Nr. 3 (V-4), Kopfkommentar des Laufskripts (V-5), Messwerte (V-6).

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **1 Spezifikation:** jeder Fixture-Satz als Einheit mit Kennung und geschlossener Eingangsliste nach ADR Nr. 4 b); übernommener Satz als `PASS` mit Herkunft zu `SPEC-082` | bestätigt, mit V-2 (Review F-4) | `SPEC-513` Nr. 1 nennt `fixtures-architecture-check` als einzigen Satz, Kennung `fixtures-<Gate>`; Nr. 3 die Liste `.a-check.yml`, `tools/repo/architecture-settings.gradle.kts`, Wert von `A_CHECK_REF`, `architecture-check.sh`, `architecture-fixtures.sh`, `tools/repo/architecture/beispiele/`, `stempel.sh` — wortgleich mit `SATZ_EINGANG` und `SATZ_WERTE` im Code; Nr. 4 Wert als Art `w` im Hash; Nr. 7 Beispiele nach `SPEC-082` als `PASS` mit Herkunft. Keine ADR, kein Slice, keine Welle in den neuen Zeilen; `make docs-check` grün |
| **2 Beispiele bringen ihre Ziele mit;** Übernahme bei passendem Hash, Stempel nach `PASS`; Belege Projektquelle → übernommen, `.a-check.yml` → fährt | bestätigt, mit V-1 | P4 (Projektquelle, Build-Datei, Doku: `uebernommen PASS`), P1 (`.a-check.yml`: `gelaufen PASS`, Stempel neu), P7 (alle 72 Kotlin-Quellen unter `blf/`, `iam/`, `referenzanwendung/` entfernt: `19 Beispiele, 21 Befunde wie erwartet`). Stempel `6da6d37` passt zum Baum und entsteht byte-gleich neu (P13) |
| **3 `make stempel-check`** kennt die neuen Einheiten: rot beim Stempel eines entfernten Satzes und bei einem Stempel `architecture-check` | bestätigt | P11: Satz aus `SATZ_LAUF` entfernt, `make test`, `stempel.sh check` Exit 1 mit `stempel/fixtures-architecture-check ist kein Stempel einer Einheit`; P12: Stempel `architecture-check` und `fixtures-solid-check`, Exit 1 je Zeile |
| `make gates` grün | bestätigt | Exit 0 zweimal auf `6da6d37`, 56,7 s (erster Lauf im frischen Arbeitsbaum) und 31,3 s nach den Proben; je `23 von 25 stempelbaren Einheiten uebernommen`, Stichprobe rotiert `fixtures-architecture-check` und `test-blf-security-jdk25`, beide `stichprobe PASS`; `stempel-check: Selbstprobe und Stempel gueltig`; `d-check: 409 Datei(en) geprüft, 0 Befund(e)`; `stempel/` danach unverändert |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report von w3, Implementer w1; F-1 hier geschlossen belegt (P5, P6), F-3 und F-4 ohne Ausgang (V-2) |
| Doku-Update: Sensor-Doku und Zeile `architecture-fixtures` nennen die Übernahme, Bindung an [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | bestätigt | `harness/sensors/architecture-check.md` Absatz „Stempel“ mit Eingang, Übernahme, Stichprobe und Grenze; `harness/README.md` §Sensors Zeile mit `SPEC-513` und Bindung an die ADR; dazu `docs/developer/bauen-und-testen.md` und `AGENTS.md` §3.8 (Target als zweiter Schreiber, wie ADR Nr. 7) |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen bis Closure | siehe §Offen bis Closure |

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `verif-046` auf `6da6d37`. Den Hash ohne Lauf rechnete ein Helfer im Scratchpad, der die
Funktionen der jeweils liegenden `tools/repo/stempel.sh` einliest (`selbstprobe`, `tabelle`, `satz_eingang`,
`satz_werte`, `einheit_hash`); er ergibt auf dem sauberen Stand den Hash des Stempels `0cd9b152…`. Jede Mutation vor
der nächsten mit `git checkout --` bzw. Entfernen zurückgesetzt, `stempel/` ebenso; danach `git status` leer. Kein
Stempel von Hand mit passendem Hash; P11 und P12 legen Stempel mit Null-Hash für Kennungen ohne Einheit an. Exit:
`make` meldet ein gescheitertes Target mit 2, der Exit des Skripts steht dahinter.

| Probe | Erwartet | Exit | Maßgebliche Zeilen |
|---|---|---|---|
| `make gates` (Anfang) | grün | 0 | 56,7 s; Satz `stichprobe PASS (0cd9b152…)`, `23 von 25` |
| P1 Kommentarzeile je in `.a-check.yml`, `tools/repo/architecture-settings.gradle.kts`, `architecture-check.sh`, `architecture-fixtures.sh`, `B06Ziel.kt`, `B06KernZuAdapter.kt`, `erwartet.txt`; je `stempel.sh satz` | je anderer Hash, Satz fährt | 0 je | je `gelaufen PASS (<neuer Hash>)`, Stempel neu geschrieben; Lauf ≈ 2,1 s |
| P2 Wert: `make architecture-fixtures A_CHECK_REF=ghcr.io/pt9912/a-check:v0.24.0@sha256:188ae45c…` (dasselbe Image, andere Schreibweise), `STICHPROBE` auf zwei Test-Einheiten | Satz fährt | 0 | Plan `gelaufen (0f630ed8…)`, `satz` `gelaufen PASS (0f630ed8…)`; Hash von Plan und `satz` gleich; `Stichprobe fest nach STICHPROBE: …` |
| P3 Hash-Funktion: Kommentarzeile an `stempel.sh`, `make architecture-fixtures` | alle Einheiten und der Satz fahren | 0 | `0 von 25 stempelbaren Einheiten uebernommen`, 24× `gelaufen PASS`, Satz `gelaufen PASS (067a81db…)` |
| P4 Projektquelle `RuleChecker.kt`, Build-Datei `blf/core/blf-rules/build.gradle.kts` und `docs/developer/bauen-und-testen.md` geändert, `make architecture-fixtures STICHPROBE=test-blf-api-jdk21,test-blf-model-jdk21` | Satz übernommen | 0 | 23 s; Satz `uebernommen PASS (stempel/fixtures-architecture-check, 0cd9b152…)` in `make test` und im Target; `blf-rules`, `blf-catalog`, `blf-engine`, `blf-policy` je jdk21/jdk25 `gelaufen PASS`, `15 von 25` |
| P4b Hash bei geänderter `settings.gradle.kts`, `a-check.mk`, `repo.mk`, `Makefile`, `.gitignore` (Kommentarzeile) | gleich | – | je `0cd9b152…` |
| P5 ignorierte Dateien `baum/blf/build/a.txt`, `baum/iam/.kotlin/b.txt`, `baum/blf/core/.gradle/c.txt` | Hash gleich, Lauf `PASS` | 0 / 1 | Hash `0cd9b152…`; `architecture-fixtures.sh` Exit 0; Skript aus `520e3c3` auf demselben Baum Exit 1 mit je `… ist weder B<nr>* noch build.gradle.kts` (F-1 nachgestellt). Der Text von `03cdec8` nennt für das alte Skript „Exit 2 (Liste) bzw. Befund“; nachgestellt ist der Befund mit Exit 1 |
| P5b derselbe Baum, `make architecture-fixtures STICHPROBE=fixtures-architecture-check,test-blf-api-jdk21` | Satz fährt als Stichprobe, `PASS` | 0 | `fixtures-architecture-check stichprobe PASS (0cd9b152…)` |
| P6 Liste des Hashes (`git ls-files -co --exclude-standard` von der Wurzel, unter `baum/`) gegen Liste des Laufs (dasselbe im Beispielbaum), mit ignorierten Dateien und einer neuen unversionierten `baum/blf/NeuUnversioniert.kt` | gleich | 0 / 1 | 29 Pfade, gleich; `satz` `gelaufen FAIL`, `… NeuUnversioniert.kt ist weder B<nr>* noch build.gradle.kts`, Stempel gelöscht |
| P6b `baum/blf/.gitignore` mit `*.log` und `baum/blf/B99Ignoriert.log` | nicht stempelbar, fährt | 1 | `nicht stempelbar (ignorierte Datei …/B99Ignoriert.log) FAIL` (die neue `.gitignore` ist weder `B<nr>*` noch Build-Datei) |
| P6c `B06Ziel.kt` im Arbeitsbaum gelöscht, nicht aus dem Index | Hash und Lauf sehen dasselbe | 2 | Hash ohne die Datei (`cce64eaa…`); Lauf: `tar: …B06Ziel.kt: Cannot stat`, `gelaufen ERROR`, Stempel gelöscht (V-1). Skript aus `520e3c3` auf demselben Baum: Exit 0, `19 Beispiele, 21 Befunde wie erwartet` |
| P7 Klon von `6da6d37` im Scratchpad, alle 72 `*.kt`/`*.java` unter `blf/`, `iam/`, `referenzanwendung/` entfernt, `architecture-fixtures.sh` | `PASS` | 0 | `19 Beispiele, 21 Befunde wie erwartet` |
| P8 Prüfer geschwächt: Schicht `driven` in `.a-check.yml` auf `blf/adapters/drivenX/**` | rot | 1 | `Befundmenge weicht ab`, `gelaufen FAIL (bdf6965e…)`, `ist FAIL; Stempel … geloescht` |
| P9 `stempel.sh`: Wert nicht in die Felder des Hashes | rot | 2 | `Selbstprobe: ein Wert aendert den Hash nicht` in `satz` und `check` |
| P9b `stempel.sh`: `tools/repo/architecture/beispiele` aus `SATZ_EINGANG` entfernt, `satz`, dann eine Zeile `B09` aus `erwartet.txt` gelöscht, `satz` | sollte fahren | 0 | erster `satz` `gelaufen PASS (c9968b23…)`; danach `uebernommen PASS (…, c9968b23…)`, der echte Lauf Exit 1 (V-4) |
| P10 `make test STICHPROBE=fixtures-architecture-check,test-blf-api-jdk21`, dann `VerifVerstoss.kt` mit `import org.springframework…` in `blf-rules`, `stempel.sh satz` | Stichprobe rot, Stempel gelöscht mit Hash | 1 | `stichprobe FAIL (0cd9b152…)`, `Stichprobe fixtures-architecture-check ist FAIL; Stempel stempel/fixtures-architecture-check (0cd9b152…) geloescht`; `architecture-check.sh` Exit 1 mit derselben Zeile `app-impurity` |
| P11 `SATZ_LAUF` leer, `make test`, `stempel.sh check` | rot | 0 / 1 | `0 von 24`; `stempel/fixtures-architecture-check ist kein Stempel einer Einheit (Test-Task oder Fixture-Satz) des letzten make test` |
| P12 Stempel `architecture-check` und `fixtures-solid-check` (Null-Hash), `stempel.sh check` | rot | 1 | je `ist kein Stempel einer Einheit …` |
| P13 V-1 (slice-045): fünfte Zeile `rechner w2` an `stempel/test-blf-model-jdk21` und `stempel/fixtures-architecture-check`; `make test STICHPROBE=test-blf-security-jdk21,test-open-iam-domain-jdk21` mit nicht übersetzbarer Testklasse in `open-iam-connector-keycloak`, danach `satz` | nicht übernommen | 2 / 1; 0 | `test-blf-model-jdk21 gelaufen PASS`, Plan des Satzes `gelaufen (0cd9b152…)`; `satz` `gelaufen PASS (0cd9b152…)`, Stempel mit vier Zeilen byte-gleich zu `HEAD` |
| P13b N-1/V-2 (slice-045), derselbe Lauf: Gradle-Exit 1 (`compileTestKotlin FAILED`) | gelöschter Stempel gemeldet | 2 / 1 | `test-blf-model-jdk21 gelaufen PASS` + `test-blf-model-jdk21 Gradle-Exit 1; Stempel stempel/test-blf-model-jdk21 geloescht`; `test-blf-security-jdk21 stichprobe PASS` + `Stichprobe test-blf-security-jdk21 Gradle-Exit 1; Stempel stempel/test-blf-security-jdk21 (72fbc790…) geloescht`; ebenso `test-open-iam-domain-jdk21` (V-3) |
| F-4 (slice-045) | Herkunft der Auswahl im Bericht | – | `Stichprobe fest nach STICHPROBE: …` (P2, P4, P10, P13) gegen `Stichprobe rotiert nach dem Hash des Arbeitsbaums: …` (`make gates`) |
| F-5 (Review) `satz` ohne `A_CHECK_REF` | wie im Review | 2 | `A_CHECK_REF fehlt`, `gelaufen ERROR (2d7e4337…)`, Stempel gelöscht — bestätigt, keine neue Lage |
| `make gates` (Ende) | grün | 0 | 31,3 s, Gradle 14 s; Auswahl gleich dem ersten Lauf (derselbe Stand); `stempel/` unverändert |
| `make docs-check` mit diesem Bericht | grün | 0 | `d-check: 410 Datei(en) geprüft, 0 Befund(e)` |

## ADR-0070 gegen die Umsetzung

| Nr. | Zusage | Ergebnis |
|---|---|---|
| 2 b) Einheit Beispiele | ein Lauf, eine Einheit | konform: `fixtures-architecture-check`, ein Aufruf von `architecture-fixtures.sh` |
| 2 c) weitere Sätze | Einheit mit Eintrag in der Spezifikation | konform in der Form: `SATZ_LAUF`, `SATZ_EINGANG`, `SATZ_WERTE` je Kennung, `stempel.sh satz <Kennung>`; `solid-check` liegt nicht in `done/`, kein Satz (Plan §1) |
| 3 nie gestempelt | `architecture-check` selbst | konform: kein Stempel, `stempel-check` lehnt einen ab (P12); läuft in jedem `make gates` |
| 4 b) Eingang allein der Prüfer | Konfiguration, Sollform, aufgelöster Pin, Aufruf- und Laufskript, Fixtures samt Menge; keine Projektquelle | konform: P1 bis P4b, P7. Was die Liste vollständig hält, prüft kein Wächter (V-4) |
| 4 c) Hash-Funktion samt Liste | Eingang jeder Einheit | konform: P3 |
| 5 Hash-Funktion | Dateimenge `ls-files -co --exclude-standard`, Ausnahme `build/`, `.gradle/`, `.kotlin/`, nicht stempelbar | konform: P5, P6b; der Lauf liest seit `03cdec8` dieselbe Menge (P6), ausgenommen die gelöschte versionierte Datei (V-1) |
| 7 Stempel | allein der Lauf nach `PASS`; Target als Schreiber | konform: P1, P2, P13; nach `FAIL`/`ERROR` gelöscht (P6, P6c, P8) |
| 8 Stichprobe | über alle Einheiten samt Sätzen; nicht `PASS` → Stempel gelöscht mit Einheit und Stempel, Exit 1 | konform: `make gates` wählt den Satz, P10; Wahl stabil auf demselben Stand |
| §Konsequenzen, Negativ „Befundmenge … hängt doch an einer Projektquelle“ | `architecture-check` meldet im selben Lauf | konform: P10 (dieselbe Zeile in beiden) |
| Fitness Function | Selbstprobe, Stempel-Prüfung, Stichprobe | rote Fälle belegt: P9, P11, P12, P10 |

**Spezifikation präzisiert:** `SPEC-513` Nr. 1, 3, 4, 6 bis 9 lesen die ADR gleich oder enger (Wert als Feld der Art
`w`, Wahl in `make test`, Satz als zweiter Schreiber). Lastenheft und Sicht sind unverändert; kein Commit des Slice
berührt eine ADR.

## Plan gegen Code

`git log --oneline --grep slice-046`: Anspruch `b574eee`, Moves `dffb500`, `e8cd48a`, Plan und Spezifikation
`17482d3`, Code `2466a1e`, Stempel `2add0fe`, Review `520e3c3`, Korrektur `03cdec8`, Stempel `6da6d37`.

| Plan-Stelle (§3, Plan des Laufs) | Code | Ergebnis |
|---|---|---|
| `tools/repo/stempel.sh`: Verzeichnis der Sätze, Wert der Art `w`, `plan` mit Sätzen, `satz`, `abschluss`, Rest-Befunde | so umgesetzt (`2466a1e`) | konform; Rest-Befunde P13, P13b, F-4 |
| `tools/repo/gradle.sh`: Werte vor Gradle | `stempel.sh werte` vor Gradle | konform: P2 (Hash von Plan und `satz` gleich) |
| `repo.mk`: `architecture-fixtures` ruft `satz`, läuft nach `test` | `architecture-fixtures: \| test`, `stempel-check: \| test architecture-fixtures …` | konform: Reihenfolge test → Satz → `stempel-check` in beiden `make gates` |
| `tools/repo/architecture-fixtures.sh` „unverändert“ | geändert in `03cdec8` | abweichend, Plan nicht nachgezogen (V-2) |
| `spec/specification.md` §7 Anm. 6, Historie | `17482d3` | konform; „heute“ steht noch (Review F-4, V-2) |
| `stempel/` eigener Commit | `2add0fe`, `6da6d37` | konform |
| Sensor-Doku, Index | `2466a1e` | konform; dazu `AGENTS.md`, Entwicklerdoku ohne Tabellenzeile (Review F-3, V-2) |
| Gegenproben „Eingang → fährt; Projektquelle → übernommen; falscher Stempel → rot; `STICHPROBE` bei roten Beispielen → gelöscht, Exit ≠ 0“ | – | je belegt: P1 bis P3, P4, P11/P12, P10 |
| §1 Out-of-Scope | `architecture-check` keine Einheit, keine Regel oder Beispiel geändert, kein Satz für `solid-check` | konform (`git diff 53412e8 6da6d37` ohne `.a-check.yml`, Beispielbaum, `erwartet.txt`) |
| §5 Closure-Trigger „nach einer Änderung allein an Projektquellen übernimmt `make gates` jeden Satz“ | – | erfüllt auf diesem Stand mit `make architecture-fixtures` (P4); die Closure misst auf ihrem Stand |

## Hard Rules (`AGENTS.md` §3)

| Regel | Ergebnis |
|---|---|
| 3.1 Gepinnte Werkzeuge | konform: `tar`, `tr`, `awk` im Repo-Inventar (`architecture-fixtures.sh` als Nutzer genannt) |
| 3.2 Suppression-Verbot | konform: keine in den geänderten Dateien |
| 3.3 git mv | konform: `dffb500`, `e8cd48a` reine Moves |
| 3.4 Straten | konform: `SPEC-513` und Historie ohne ADR, Slice, Welle, Commit |
| 3.5 Accepted-ADRs | konform: kein Commit des Slice berührt `docs/plan/adr/` |
| 3.6 Lockerung nur mit ADR | konform: die Übernahme des Satzes trägt [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1, 2 b) |
| 3.7 Kommentare | konform bis auf V-5: der neue Kommentar in `03cdec8` nennt Zusage und Kopplung im Indikativ |
| 3.8 Stempel allein aus dem Lauf | konform auf dem Stand: alle 25 Stempel passen (23 übernommen, 2 Stichprobe `PASS`); der Stempel aus `6da6d37` entsteht byte-gleich neu (P13) |
| Commit-Texte (§5) | `03cdec8`, `6da6d37` nennen `slice-046` und [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), keine Struktur-ID; `17482d3` siehe Review F-2 |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW | Die Korrektur zu F-1 nimmt die Liste des Beispielbaums aus `git ls-files -co`, ohne die Prüfung, ob die Datei im Arbeitsbaum liegt, die derselbe Lauf für die Projektdateien macht. Eine im Arbeitsbaum gelöschte, noch versionierte Beispieldatei fehlt im Hash (`einheit_hash` überspringt sie), steht aber in der Liste des Laufs: `tar` endet mit `Cannot stat`, der Satz `gelaufen ERROR`, Exit 2, Stempel gelöscht (P6c). Das Skript vor `03cdec8` endete auf demselben Baum mit `PASS`. Hash und Lauf sehen hier nicht dasselbe; Richtung sicher (rot, kein Stempel), aber als Werkzeugfehler eingestuft, den Nr. 4 und der Kopf des Skripts für Werkzeug, Aufruf und Eingabe vorsehen. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b), Nr. 5; `SPEC-513` Nr. 4 | `tools/repo/architecture-fixtures.sh` · `(cd "$beispiele/baum" && git ls-files -z -co --exclude-standard -- . >"$arbeit/beispieldateien")` gegen `[ -e "$root/$datei" ] && printf '%s\0' "$datei" >>"$arbeit/dateien"` |
| V-2 | LOW | Plan §3 ist nach `03cdec8` nicht nachgezogen: Die Tabelle des Laufs führt `tools/repo/architecture-fixtures.sh` als „unverändert“, die letzte Änderung der Slice-Datei ist `17482d3`. Review F-3 (`AGENTS.md`, Entwicklerdoku fehlen in der Tabelle) und F-4 (`SPEC-513` Nr. 1 „heute allein“, Z. 6043) haben keinen Ausgang; das Review gab beide mit F-1 an den Implementer. | Review §Verdikt (Rückkante Review → Plan §3); Baseline-Regelwerk `modul-09-implementierung.md` §Rücksprungkanten-Regeln | Slice §3 · `\| tools/repo/architecture-fixtures.sh \| unverändert \|` |
| V-3 | INFO | N-1/V-2 aus slice-045 zur Hälfte geschlossen, wie Review F-6: Nach Gradle-Exit ≠ 0 folgt auf `gelaufen PASS` bzw. `stichprobe PASS` die Zeile mit gelöschtem Stempel und Grund, bei der Stichprobe mit Hash (P13b). Die Einheit trägt im Bericht weiter `PASS`, nach ADR Nr. 6 (Ergebnis aus dem Testbericht) folgerichtig; die Lesart ist A-2 der Verifikation von slice-045. Ausgang des dritten Risikos in §6 bei der Closure. | ADR Nr. 6, Nr. 8; `SPEC-513` Nr. 5, 6 | `tools/repo/stempel.sh` · `loeschen "$kennung" "$entscheidung" "$hash" "Gradle-Exit $rc"` |
| V-4 | INFO | Die Eingangsliste eines Satzes prüft kein Wächter gegen `SPEC-513` Nr. 3: Ohne `tools/repo/architecture/beispiele` in `SATZ_EINGANG` fährt der Satz einmal (die Liste ist Eingang), danach übernimmt er nach einer gelöschten erwarteten Zeile `PASS`, der echte Lauf endet mit Exit 1 (P9b). Die Selbstprobe prüft die Mechanik des Hashes, nicht den Inhalt der Liste; die Liste hält das Review, ein Fehler darin hält bis zur Stichprobe. Für das Muster von Nr. 2 c) (jeder weitere Satz bringt seine Liste) ist das der Rand. | ADR Nr. 4 c), Fitness Function; `SPEC-513` Nr. 3 | `tools/repo/stempel.sh` · `declare -A SATZ_EINGANG=([fixtures-architecture-check]=".a-check.yml …` |
| V-5 | INFO | Der Kopf von `architecture-fixtures.sh` ist nach `03cdec8` nicht nachgezogen: „Die Kopie enthaelt allein, was a-check liest“ nennt für `blf/`, `iam/`, `referenzanwendung/` die versionierten und neuen Dateien, für den Beispielbaum nichts; Zusage (3) spricht von „jede Datei `B<nr>*` im Beispielbaum“, geprüft werden nur die, die git kennt. | `AGENTS.md` §3.7 (Zusage) | `tools/repo/architecture-fixtures.sh` · `# Die Kopie enthaelt allein, was a-check liest: .a-check.yml, settings.gradle.kts, die Sollform` |
| V-6 | INFO | Messwerte für §6 und die Trigger der ADR: `make gates` 56,7 s im ersten Lauf des frischen Arbeitsbaums, 31,3 s danach (Gradle 14 s), je 23 von 25 übernommen, nicht stempelbar 0; Lauf des Satzes ≈ 2,1 s; `make architecture-fixtures` nach einer Projektänderung in `blf-rules` 23 s (acht Test-Einheiten). Ein Rechner. | ADR §Re-Evaluierungs-Trigger („länger als 60 s“, „weniger als ein Viertel“) | – |

## Nicht geprüft

- Ein Abbruch des Test-Workers mit `Runtime.getRuntime().halt(1)`: P13b erzeugt Gradle-Exit 1 über eine nicht
  übersetzbare Testklasse; der Pfad in `abschluss` ist derselbe (`rc ≠ 0`), der Auslöser nicht.
- `make -j4 gates`; zwei Läufe parallel in verschiedenen Arbeitsbäumen; ein zweiter Rechner oder eine zweite Plattform.
- Stempel mit Leerzeile am Ende und mit CRLF (das Review hat beide geprobt), Gitlink und symbolischer Link im
  Beispielbaum.
- Eine ignorierte Datei, die über `.git/info/exclude` oder `core.excludesFile` ignoriert ist (Hash und Lauf nutzen
  beide `--exclude-standard` im selben Repo; nicht geprobt, um die gemeinsame Git-Konfiguration nicht zu ändern).
- Der Merge-Treiber unter `stempel/` in einem echten Konflikt.
- `solid-check` als Satz — `slice-005` liegt in `open/`.

## Offen bis Closure

- DoD: keiner der Punkte ist abgehakt; DoD 2 mit V-1.
- Ausgänge der Review-Befunde F-3 und F-4 (V-2), F-2 an die Closure (Pflege-Schwelle), F-5 bis F-7; Plan §3 nach
  `03cdec8` (V-2); V-1 als Korrektur im Laufskript oder als Rand in §6.
- Closure-Notiz mit Lerneintrag; Finding-Klassen des Reviews und dieser Verifikation in §7.
- Beobachtungs-Register: `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` — `stempel-check` erkennt Sätze an der Kennung in
  der Liste des letzten `make test` (P11, P12); V-4 ist ein Rand derselben Art (die Liste der Eingänge hält kein
  Wächter) und zu sichten.
- Ausgänge der drei Risiken aus §6: Risiko 1 — P7 und P10 (keine Abhängigkeit der Befundmenge von Projektquellen außer
  dem Verstoß, den `architecture-check` im selben Lauf meldet); Risiko 2 — siehe Register; Risiko 3 — V-1, F-4 und
  V-6 aus slice-045 geschlossen (P13, F-4-Zeile, `SPEC-513` Nr. 1), N-1/V-2 zur Hälfte (V-3).
- §5: Messung auf dem Closure-Stand mit `make gates` nach einer Änderung allein an Projektquellen (P4 auf diesem Stand
  mit `make architecture-fixtures`).
- Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.
