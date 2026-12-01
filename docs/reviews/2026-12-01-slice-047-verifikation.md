# Verifikation slice-047: Architektur-Gate allein mit a-check — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3 samt
Fortschreibung, §5, §6, §7) und die Spezifikation, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** die Commits mit `slice-047`: Bau `83e84a0` bis `1571adf`, Korrekturen nach dem Review `4ab4431`,
`2d49d73`, `25d5589`; geprüft auf `origin/main` `f916b34` im Arbeitsbaum `verif-047`. Danach liefen andere Slices;
keiner berührt `.a-check.yml`, die beiden Skripte, die Sollform oder die Beispiele (`git diff 25d5589 f916b34`: allein
`harness/README.md`, `repo.mk` und `spec/specification.md` in fremden Zeilen). Eine Implementer-Datei liegt nicht vor;
die Behauptung ist die DoD selbst mit den Belegen in §7 und die Commit-Folge.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w2. Implementer lief auf w3, Review und
Nachblick auf w1.

**Vorbehalt:** Auf diesem Rechner sind
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) und Teile von
[ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) entstanden (Architect-Läufe in anderen Kontexten), und er
hat [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) vor der Annahme reviewt. Geprüft ist hier die
Konformität von Code und Plan mit diesen ADRs, nicht die ADRs selbst; was an einer ADR auffiel, steht unter „An den
Architect“ ohne Bewertung. An Plan, Code und Review von `slice-047` hat dieser Rechner keinen Anteil.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-047-architektur-gate-allein-mit-a-check.md` (§1 bis §7)
- Review [2026-12-01-slice-047.md](2026-12-01-slice-047.md) (Stand `1571adf`); Nachblick zu F-1 bis F-4 ohne eigenes
  Dokument
- Accepted: [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) (Nr. 1 bis 7, §Umfang der Ablösung,
  §Konsequenzen, Fitness Function), [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Teilablösung
  von Nr. 5), [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md)
- [CO-001](../plan/carveouts/done/CO-001-architecture-fixtures-ausserhalb-der-gates.md),
  `docs/plan/carveouts/README.md`
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln);
  [`LH-FA-20.a`](../../spec/specification.md#lh-fa-20a--architecture-fitness-functions), `SPEC-075`, `SPEC-076`,
  `SPEC-080` bis `SPEC-082`, `SPEC-279`, `SPEC-280`, dazu `SPEC-057` `SEC-26`, `SPEC-065`, `SPEC-066`, `SPEC-111`,
  `SPEC-113` Anm. 2, `SPEC-253` Nr. 1
- `.a-check.yml`, `tools/repo/architecture-check.sh`, `tools/repo/architecture-fixtures.sh`,
  `tools/repo/architecture-settings.gradle.kts`, `tools/repo/architecture/beispiele/`,
  `tools/repo/environment-inventory.txt`, `repo.mk`, `harness/sensors/architecture-check.md`, `harness/README.md`
  §Sensors, `docs/developer/bauen-und-testen.md`
- `AGENTS.md` §3 (3.1 bis 3.8)

## Urteil

**Die drei Liefer-Punkte und `make gates` sind bestätigt; das Review liegt vor.** `architecture-check` prüft allein mit
a-check und ohne Gradle, und jede tragende Regel wird unter einer eigenen Mutation aus dem behaupteten Grund rot: Kante
Kern → Adapter im Quelltext (M1, `app-impurity`), Projektkante ohne Allowlist (M2, `shape-unlisted`), neues Modul ohne
Sollform (M3, `shape-differs`), `java.sql.Connection` ohne Import im Kern (M4, `construct-leak`), gesperrter JDK-Typ im
Typmodul (M5, `construct-leak`). Die Sperre gegen `allow` und `markers.ignore_symbols` hält in jeder geprobten
Schreibweise mit Exit 2 vor dem Start von a-check (M6, acht Formen, dazu die sechs der Schlüsselprobe); der Lauf der
Beispiele wird rot, wenn ein Beispiel samt Zeile fehlt (M7). Die Gegenproben bleiben grün (G1, G2). F-1 und F-3 des
Reviews sind damit im Code geschlossen.

**Kein Befund bricht eine Zusage so, dass er vor der Closure einen Ausgang im Code verlangt (kein HIGH, kein MEDIUM).**
Ein LOW betrifft die DoD selbst: Ihr Beleg zu DoD 3 nennt eine Mutation, die den Lauf nicht rot macht, weil das Gate
an dieser Stelle strenger ist als angenommen (V-1). Die INFO-Befunde sind Abweichungen zwischen Plan-Text und Code und
Messwerte für die Closure. CO-001 ist in der Sache richtig aufgelöst; die Hälfte „`slice-047` liegt in `done/`“
seines Auslösers hängt an dieser Closure (Frage 2).

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **1 Spezifikation folgt der Entscheidung**, erster Commit, allein `spec/specification.md` | bestätigt | `83e84a0` ist der erste Commit des Slice und ändert allein `spec/specification.md` (126+/71−). Jede Stelle der Folgepflicht (Spezifikation) von [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) ist nachgezogen: [`LH-FA-20.a`](../../spec/specification.md#lh-fa-20a--architecture-fitness-functions) (Allowlists der Build-Dateien), `SPEC-075` (Regelname statt Regel-ID), `SPEC-076` Einleitung, b) ohne Ausnahmesatz, d) mit Sperrliste und Grenze, Satz zu den Kennungen; `SPEC-080` (Vertrag an `solid-check`, Exit 2 bei `allow`/`ignore_symbols`), `SPEC-081` (Text), `SPEC-082` (Form je Fall, ein Lauf, Multimenge, Schlüsselprobe; V-6), `SPEC-065`, `SPEC-066` P-03/P-04, `SPEC-111` (`SOLID-DIP-01`, `-OCP-01`, `-EXC-01` an `solid-check`), `SPEC-253` Nr. 1 a) und b), `SPEC-279` Nr. 2 bis 5, `SPEC-057` `SEC-26` (a) mit dem Orakel der ADR, `SPEC-113` Anm. 2, `SPEC-280` ([LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) mit `ARCH-NEG-06` über `solid-check`, [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) „Befundzeile des Gates“, [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) mit `ARCH-NEG-21`/`-22`; [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) und [LH-RB-03](../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) unverändert). `SPEC-022`, `SPEC-061`, `SPEC-121` Nr. 4 ohne Hunk. Keine Stelle nennt eine ADR, einen Slice, eine Welle oder einen Commit, auch die neue Historie-Zeile nicht. Lastenheft und Sicht unverändert (`git diff 4717a74 25d5589 -- spec/lastenheft.md spec/architecture.md` leer) |
| **2 a-check allein auf dem Baum** | bestätigt | `.a-check.yml`: Schichten und Kanten nach [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1 und 2 (a), `tech` mit `io.micrometer.tracing` unter den produktneutralen Teilen (b, W-1), `constructs` mit `match: regex` für Port-Namen, Paket der zweiten Rolle, Name in ein solches Paket, je eines der vier JDK-Pakete aus `tech` und die Sperrliste mit der Zone als Liste (c), je Modul eine Zeile unter `shapes` — jede der 43 Build-Dateien unter `blf/` und `iam/`, die Referenzanwendung ohne (d) —, `mode: exact` auf `settings.gradle.kts` gegen die Sollform, die bis auf Kommentare gleich ist (e), kein `allow` auf oberster Ebene, kein `ignore_symbols` (f). Das Aufrufskript ruft kein Gradle, reicht 0/1/2 durch, bildet 125 bis 127 und jeden anderen Exit auf 2 ab und legt den Bericht unter `build/reports/architecture-check/` ab (nach dem Lauf vorhanden). Task, Plugin, Klassen, ArchUnit-Pin und Prüfsummen, die fünf Regeldateien und der Befehl `architecture` in `gradle.sh` sind entfernt (`git grep` ohne Treffer außerhalb von Plan, ADRs, Berichten). Werkzeuge beider Skripte stehen im Inventar (V-5 zur Spalte „genutzt von“). Grün auf dem Baum: `gesamt: 0 Befund(e)`. Rot-Belege M1 bis M6; Probe 1 bei der Einführung reproduziert (M3) |
| **3 Neunzehn Beispiele in einem Lauf, wieder in `make gates`** | bestätigt, Beleg abweichend (V-1) | Ein a-check-Lauf über die Kopie, Vergleich als Multimenge gegen `erwartet.txt` (21 Zeilen, je mit Kennung), B18 in allen drei Typmodulen; Schlüsselprobe in sechs Schreibweisen mit Exit 2 ohne Ausgabe von a-check; Bestand B01 bis B19 fest (Konstante, jede Datei `B<nr>*` und jede Build-Datei des Baums an eine Kennung gebunden). Die 48 Fixtures sind entfernt; die Tabelle in §7 führt jede der 48 Namen am Stand `4717a74` genau einmal, `BYTECODE-JDBC` → 17, `TYPMODUL-JDK` → 18, `BYTECODE-ZWEITE-ROLLE` → 19. `architecture-fixtures` hängt an `GATE_CHECKS` (`repo.mk`), CO-001 liegt in `done/`. Rot-Belege M1 bis M5, M7, M7b und drei der vier Mutationen der Fitness Function (FF1, FF3, FF4); FF2 bleibt grün (V-1) |
| `make gates` grün | bestätigt | Exit 0 auf `f916b34`, Wandzeit 54,5 s; Zeilen `gesamt: 0 Befund(e)` und `architecture-fixtures: 19 Beispiele, 21 Befunde wie erwartet; Schluesselprobe in 6 Schreibweisen Exit 2`; `stempel: 22 von 24 stempelbaren Einheiten uebernommen`, die zwei übrigen als Stichprobe `PASS`; `stempel-check` gültig. Danach kein geänderter Stempel im Baum |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report auf w1 (Stand `1571adf`), Implementer w3. F-1 bis F-4 laut w1 im Nachblick geschlossen; der Nachblick hat kein Dokument (V-8). Hier bestätigt: F-1 (M6, Schlüsselprobe), F-3 (M7, M7b), F-2 (§7 nennt beide wirkungslosen Mutationen; FF2 und die Mutation aus [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) hier nachgefahren), F-4 (§5 beschreibt den gelaufenen Ablauf) |
| Doku-Update | bestätigt | `harness/README.md` §Sensors: Zeilen beider Targets mit [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md), ohne Bindung an CO-001; Sensor-Beschreibung mit Regelquellen, Beispieltabelle, sieben Grenzen nach §Konsequenzen der ADR und der Sperre in jeder Quotung; `docs/developer/bauen-und-testen.md` beschreibt beide Targets als Teil von `make gates` |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen bis Closure | siehe §Offen bis Closure |

## Frage 2 — CO-001

In der Sache korrekt aufgelöst. `repo.mk` hängt `architecture-fixtures` an `GATE_CHECKS`, und `make gates` fährt die
Beispiele (Zeile im Lauf oben). Die Datei ging mit eigenem Inhalts-Commit (`a93d81c`), reinem Move (`7a60e31`, R100)
und Verweis-Commit (`626a168`) nach `done/` (AGENTS.md §3.3); der Index führt sie unter „Aufgelöste Carveouts“, keine
Gate-Zeile verweist mehr darauf.

Der Auflösungs-Trigger hat zwei Hälften. Die Hälfte „`architecture-fixtures` hängt wieder an `GATE_CHECKS`, und
`make gates` bleibt unter einer Minute“ ist eingetreten: 54,5 s hier, die Beispiele davon ≈ 2,3 s; ohne gültige
Stempel nennt §7 64 s, die in `make test` liegen, nicht in den Beispielen (V-4). Die Hälfte „`slice-047` liegt in
`done/`“ tritt erst mit dieser Closure ein; CO-001 und §5 sagen das. Der Move vor ihrem Eintritt geht auf die Vorgabe
des Operators zurück und ist in §3 (Fortschreibung) und §5 benannt (Review F-4). An der Closure hängt allein, den Slice
nach `done/` zu ziehen und in der Closure-Notiz festzuhalten, dass damit der Auslöser von CO-001 vollständig
eingetreten ist.

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `verif-047` auf `f916b34`; jede Mutation vor dem nächsten Lauf mit `git checkout` bzw.
Entfernen der neuen Datei zurückgesetzt, danach `git status` ohne Änderung. Werkzeugaufruf von a-check mit
`A_CHECK_REF` aus `a-check.mk` (`v0.24.0`, Digest `188ae45c…`).

| Befehl bzw. Probe | Exit | Maßgebliche Zeilen |
|---|---|---|
| `make gates` | 0 | siehe DoD; Wandzeit 54,5 s, Last ≈ 2 |
| `make architecture-check` ×3 | 0 | `gesamt: 0 Befund(e)`; Wandzeit 2,09 bis 2,15 s, davon das Aufrufskript allein 0,94 bis 1,04 s (×3); der Rest sind die Werkzeug-Prüfungen, die `repo.mk` jedem Gate voranstellt (V-3) |
| `make architecture-fixtures` ×3 | 0 | `19 Beispiele, 21 Befunde wie erwartet; Schluesselprobe in 6 Schreibweisen Exit 2`; 2,29 bis 2,45 s |
| `make docs-check` (Stand vor diesem Bericht) | 0 | `373 Datei(en) geprüft, 0 Befund(e)` |
| M1 `VerifM1.kt` in `blf-engine` importiert `PostgresUnitOfWork` | 1 / 1 | `VerifM1.kt:3: app-impurity: Application importiert …PostgresUnitOfWork`; Beispiele: überzählige Zeile |
| M2 `implementation(project(":blf-persistence-postgresql"))` in der Build-Datei von `blf-engine` | 1 / 1 | `blf/core/blf-engine/build.gradle.kts:5: shape-unlisted` |
| M3 `include("blf-verif")` in `settings.gradle.kts`, Sollform unverändert | 1 / 1 | `settings.gradle.kts:117: shape-differs: include("blf-verif") (nicht in der Sollform)` |
| M4 `class VerifM4(val c: java.sql.Connection)` in `blf-engine`, ohne Import | 1 / 1 | `VerifM4.kt:3: construct-leak: Konstrukt \bjava\.sql\. außerhalb …` |
| M5 `data class VerifM5(val p: java.nio.file.Path)` in `open-iam-access-types` | 1 / 1 | `VerifM5.kt:3: construct-leak` mit dem Muster der Sperrliste |
| M5b `Thread` als bloßer Typ im Typmodul | 0 | grün, wie §Konsequenzen der ADR annimmt (akzeptiertes Negativ) |
| M6 an `.a-check.yml` angehängt: `"allow": [{from: kern, to: iam-app}]`, `'allow': []`, `allow : []`, `!!str allow: []`, `"markers": {"ignore_symbols": [x]}`, `markers: {'ignore_symbols': [x]}` | je 2 | Meldung des Aufrufskripts, a-check startet nicht |
| M6 `Allow: []`, `ALLOW: []` | je 2 | von a-check: `field Allow not found in type config.yamlConfig` — der Parser ist streng und kennt den Schlüssel nur klein; kein Umweg |
| M7 `B03Kafka.kt` samt Zeile `B03` entfernt | – / 1 | `erwartet.txt fuehrt nicht genau B01 bis B19: < B03` |
| M7b allein Zeile `B13` entfernt | – / 1 | überzählige Zeile `B13Exporter.kt:3: app-impurity` und Bestandsmeldung |
| FF1 `org.springframework` aus `tech` | – / 1 | B01 fehlt |
| FF2 Kante `kern` → `driven` in `edges` | – / 0 | grün (V-1) |
| FF3 `blf-engine` in der Allowlist von `blf-api` | – / 1 | B11 fehlt |
| FF4 `java\.io` aus der Sperrliste | – / 1 | B18 in `open-iam-identity-types` fehlt |
| Fitness Function [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md): `driving` → `driven` und `driven` → `driving` in `edges` | – / 0 | grün; `lateral-adapter` nach den Rollen (wie §7) |
| Fitness Function [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md): Kante `open-iam-connector-keycloak` → `open-iam-provisioning` in der Build-Datei | 1 | `…/open-iam-connector-keycloak/build.gradle.kts:5: shape-unlisted` |
| G1 Import `blf.api.ObjectInstance` in `blf-engine` (erlaubte Kante) | 0 / 0 | grün |
| G2 Kommentarzeile an `.a-check.yml` | 0 / 0 | grün |

Exit-Spalte: `architecture-check` / `architecture-fixtures`, „–“ nicht gefahren.

## Plan gegen Code

| Plan-Stelle | Code | Ergebnis |
|---|---|---|
| §3 Tabelle, 14 Zeilen | alle Dateien geändert bzw. entfernt wie genannt; zusätzlich die Roadmap und `slice-005` im Verweis-Commit des Moves von CO-001 | konform; die zwei zusätzlichen Dateien sind der mechanische Nachzug |
| §3 Fortschreibung, neun Commits | Bau in elf Commits (dazu Stempel und Belege), Reihenfolge Spezifikation → Plan → Prüfer → Entfernen → Beispiele → Doku → CO-001 | konform |
| §3 Schreibweisen der Allowlist | `plugins` wörtlich, `dependencies` als Regex über die Ziele der Matrixzeile, `runtimeOnly(libs.postgresql)` als eigener Zweig allein bei `blf-persistence-postgresql`; keine Shape für die Referenzanwendung | konform |
| §3 Aufruf mit `--user` | `docker run --user "$(id -u):$(id -g)"` | konform |
| §3 Werkzeuge | `architecture-check.sh` nutzt seit `4ab4431` zusätzlich `sed`, `architecture-fixtures.sh` seit `2d49d73` zusätzlich `find`, `tr`, `cut`, `wc` | alle im Inventar; Plan-Text nicht nachgezogen (V-5) |
| DoD 3 „ruft das Aufrufskript **einmal** mit … `allow`“ | sechs Aufrufe (vier Formen `allow`, zwei `ignore_symbols`), alle vor dem Start von a-check | Obermenge; der Kern der Zusage, kein zweiter a-check-Lauf, hält (V-2) |
| §3 Ansatz „der reine `git mv` … folgt nach dem `git mv` dieses Slice“ | Move im Slice | §5 und Fortschreibung beschreiben den Ablauf; der Ansatz-Satz steht noch (V-6) |
| §1 Out-of-Scope | kein Quelltext unter `blf/`, `iam/`, `referenzanwendung/` geändert; Pin `v0.24.0`; kein Stempel der Beispiele; keine ADR berührt | konform |
| §5 Closure-Trigger „Wandzeit von `make architecture-check` unter 3 s“ | 2,1 s hier | erfüllt (V-3 zur Messgröße) |

**Spec-Nachzug** präzisiert und erweitert nicht: Die Stellen lesen die Messmethoden von
[LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) so, wie
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 6 sie liest (Allowlists statt ausgewertetem
Graph, Beispiele je Fall); keine neue Zusage gegenüber dem Lastenheft. Wo die Spezifikation mehr zusagt als das Gate
hält, steht es unter V-7.

## Hard Rules (`AGENTS.md` §3)

| Regel | Ergebnis |
|---|---|
| 3.1 Gepinnte Werkzeuge | konform: a-check per Digest, `make a-check-verify` vor dem Gate; jedes Werkzeug beider Skripte im Inventar, `make environment-check-repo` in `make gates` grün |
| 3.2 Suppression-Verbot | konform: keine Inline-Suppression in den hinzugefügten Zeilen |
| 3.3 git mv | konform: CO-001 Inhalt, reiner Move (R100), Verweise je eigener Commit |
| 3.4 Sicht und Straten ohne Abwärtsverweis | konform: Spezifikation ohne ADR-, Slice-, Wellen- oder Commit-Verweis, Sicht unverändert |
| 3.5 Accepted-ADRs | konform: kein Commit des Slice berührt `docs/plan/adr/` |
| 3.6 Lockerung nur mit ADR | konform: die Lockerung trägt [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 1, Accepted vor dem Start |
| 3.7 Kommentare | konform: neue Kommentare in Skripten und `.a-check.yml` im Indikativ, Klassen Zusage, Kopplung, Grenze |
| 3.8 Stempel | konform: die 22 Stempel aus `aa4880d` schrieb `make test` laut Commit; hier übernahm `make gates` sie mit passendem Hash, die zwei Stichproben liefen `PASS`, `stempel-check` gültig |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | LOW | Der Beleg von DoD 3 („Jede der vier Mutationen aus der Fitness Function der ADR macht den Lauf rot“) ist so nicht erbringbar: FF2, eine Kante vom Kern zu einer Adapterschicht in `edges`, lässt den Lauf grün, weil a-check `app-impurity` nach den Rollen vergibt und nicht nach `edges`. Das Gate hält dort mehr als angenommen; eine kantenabhängige Ersatzmutation (`kern` → `iam-app`, B07 fehlt) ist rot und in §7 genannt. Wer DoD 3 abhakt, nennt die Abweichung und die Ersatzmutation, oder der Planner fasst den Beleg neu. | DoD 3; [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Fitness Function | Slice §2 DoD 3 · „Jede der vier Mutationen“ |
| V-2 | INFO | DoD 3 und `SPEC-082` sagen „einmal“ bzw. „eine Konfiguration, die `allow` … trägt“; der Code fährt die Schlüsselprobe in sechs Formen, auch für `ignore_symbols`. Obermenge ohne zweiten a-check-Lauf, keine Verletzung; Plan-Text und Code weichen ab. | DoD 3; `SPEC-082` | `tools/repo/architecture-fixtures.sh` · `schluessel=(` |
| V-3 | INFO | `make architecture-check` braucht hier 2,1 s, §7 nennt 1,04 bis 1,22 s (w3). Das Aufrufskript allein liegt bei ≈ 1 s; den Rest tragen die Werkzeug-Prüfungen, die `repo.mk` jedem Gate als Order-only-Voraussetzung voranstellt. Der Trigger der ADR (3 s) misst das Target; der Abstand ist kleiner, als §7 nahelegt. Die Closure-Messung nennt Rechner und ob das Target oder das Skript gemessen ist. | [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) §Re-Evaluierungs-Trigger; Slice §5 | `repo.mk` · `$(filter-out $(TOOL_CHECKS),$(GATE_CHECKS)): \| $(TOOL_CHECKS)` |
| V-4 | INFO | CO-001 hakt „`make gates` unter einer Minute“ ab. Hier 54,5 s mit 22 übernommenen Stempeln; §7 nennt 64 s, wenn alle Test-Einheiten fahren. Die Beispiele tragen davon ≈ 2,3 s; die Bedingung des Triggers hält im Regelfall, nicht nach einer Änderung am Rahmen der Tests. | CO-001 §Auflösungs-Trigger | `docs/plan/carveouts/done/CO-001-architecture-fixtures-ausserhalb-der-gates.md` · „`make gates` unter einer Minute“ |
| V-5 | INFO | Die Spalte „genutzt von“ des Inventars nennt `architecture-fixtures.sh` bei `tar`, `tr`, `cp`, `diff`, `cut`, `wc`, nicht bei `find`, `sort`, `mktemp`, `sed`, `grep`, die es ebenso ruft; §3 („Werkzeuge“) nennt `find`, `tr`, `cut`, `wc` und das `sed` des Aufrufskripts nicht. Die Prüfung der Anwesenheit wirkt; dieselbe Klasse wie F-10 des Reviews, dort nur für `tr` nachgezogen. | `AGENTS.md` §3.1; DoD 2 (F-7) | `tools/repo/environment-inventory.txt` · `find\|Anwesenheit\|pflicht\|manifest:anwesend\|Skripte unter tools/harness` |
| V-6 | INFO | §3 trägt zwei Sätze zu CO-001, die dem Ablauf und dem neuen §5 widersprechen: im Ansatz „der reine `git mv` … folgt nach dem `git mv` dieses Slice (§5)“ und in der Fortschreibung „Abweichend von §5“ — §5 beschreibt seit `25d5589` den Move im Slice. | Slice §3, §5 | Slice §3 · „folgt nach dem `git mv` dieses Slice (§5)“ |
| V-7 | INFO | `SPEC-076` d) („eine weitere Abhängigkeit und jede Logik weist `architecture-check` ab“) und `SPEC-253` Nr. 1 b) (Methoden mit Rumpf, `init`-Blöcke „weist `architecture-check` ab“) sagen eine Prüfung der Logik im Typmodul zu, die das Gate nicht hat; [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 7 und §1 des Slice nennen das und führen es bei `wave-002-ports`. Benannt, kein DoD-Bruch; Zuständigkeit Spec-Review bzw. jene Welle (wie F-9 des Reviews). Daneben: Der Commit ändert `SPEC-225` (Nr. 5, „die Allowlist seiner Build-Datei prüft es“), das „Berührte Spec-Stellen“ nicht nennt; präzisierend. | `SPEC-076` d), `SPEC-253` Nr. 1 b) | `spec/specification.md` · „eine weitere Abhängigkeit und jede Logik weist `architecture-check` ab“ |
| V-8 | INFO | Der Nachblick zu F-1 bis F-4 hat kein Dokument; das Review nennt F-1 merge-blockierend für die Closure. Die Schließung von F-1 und F-3 belegt dieser Bericht (M6, M7, M7b, Schlüsselprobe), die von F-2 und F-4 der Text von §7 und §5. Die Closure-Notiz verweist für F-1 auf diese Belege. | Review §Verdikt | `docs/reviews/2026-12-01-slice-047.md` · „allein wegen F-1 (MEDIUM)“ |

### An den Architect (unbewertet)

- A-1: Die Fitness Function von [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) nennt „eine Kante
  vom Kern zu einer Adapterschicht in `edges` erlaubt“ als rote Mutation, die von
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) „eine Kante zwischen den
  Adapterschichten in `edges`“; beide lassen den Lauf auf `v0.24.0` grün (FF2 und die Probe zu
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) oben).
- A-2: [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) spricht weiter vom „Entwurf 0070“; ihre
  Folgepflicht sieht einen Referenz-Nachzug zum Link vor, sobald beide ADRs auf `main` liegen, und
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ist Accepted.
- A-3: [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 sagt, der Lauf rufe das
  Aufrufskript „einmal mit einer Konfiguration, die `allow` trägt“; umgesetzt sind sechs Aufrufe in sechs Formen
  (V-2).

## Offen bis Closure

- DoD: keiner der Punkte ist abgehakt; DoD 3 mit der Abweichung im Beleg (V-1).
- Closure-Notiz mit Lerneintrag; Finding-Klassen des Reviews und dieser Verifikation in §7.
- Beobachtungs-Register: `BEO-ALL/bestandszahl-ohne-pruefung` hat seit `2d49d73` eine Prüfung (Bestand B01 bis B19,
  M7); die Begründung in §3 („die erwartete Menge hält jetzt jedes Beispiel“) trägt allein nicht, die Konstante im
  Skript trägt. `BEO-ALL/werkzeugfehler-statt-befund` entfällt mit der Überführung.
- Ausgänge der fünf Risiken aus §6. Daten dafür: Risiko 1 — drei frühere Gegenproben (Micrometer-Starter, OTLP-Adapter,
  Snappy) wären heute `shape-unlisted`; Risiko 2 — jede der 48 Fixtures hat in §7 genau eine Zeile; Risiko 3 —
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) und
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) tragen die Nachzüge in ihrer
  Geschichte vor der Annahme; Risiko 4 — `SPEC-080`, `SPEC-082` und `SPEC-111` stellen `ARCH-NEG-06` und `SOLID-EXC-01`
  an `solid-check`; Risiko 5 — `v0.24.0` trägt jede Annahme, die DoD 2 nennt (Allowlist je Build-Datei, `mode: exact`
  mit `expect:`, `constructs` mit Zone als Liste, Abbruch bei kaputter Konfiguration: M6 `Allow`).
- CO-001: die Hälfte „`slice-047` liegt in `done/`“ seines Auslösers tritt mit dem Move dieses Slice ein (Frage 2).
- Messung der Wandzeit auf dem Closure-Stand (§5; V-3).
- F-5 des Reviews (Struktur-IDs in zwei Commit-Messages) bleibt ohne Ausgang im Code; die Closure nennt ihn.
- Außerhalb des Slice, als übergeben zu nennen: Neubewertung von `THR-031` durch den Security Owner
  ([ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 7), Stempel der Beispiele
  (`slice-046`).
- Die drei Paarungen prüft die Closure der Welle.

## Nicht geprüft

- Probe 2 bei der Einführung (Zyklus zweier Projekte unter `make test`): nicht nachgefahren; Verhalten von Gradle, kein
  Gate. Die Gate-Seite derselben Kante (`shape-unlisted`) belegt M2.
- `make doc-commits` für den Bereich des Slice: endet im Arbeitsbaum mit Exit 2 („kein lesbares git-Repository“, `.git`
  ist dort eine Datei); die Kennungen in den Betreffzeilen sind von Hand gelesen, Struktur-IDs stehen in keiner.
- Ob jeder einzelne Commit des Slice mit grünem `make gates` endete (§3, Ansatz): nicht rückwärts gefahren.
- Die Konformität der ADRs selbst (Vorbehalt oben).
- Läufe auf einem anderen Rechner als w2.
