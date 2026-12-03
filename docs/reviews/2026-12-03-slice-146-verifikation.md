# Review-Report: slice-146 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan, `SPEC-279`, `SPEC-082`, `SPEC-076` und die
Entscheidungen; Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-146 auf `origin/main` (Stand `d6ec7f54`); Bau 4e23ee35, 171f69e9, 55208eb3; Review-Report
`2026-12-03-slice-146` (2f93445b, 0 HIGH, 2 MEDIUM); Spec-Nachzug f6cb0be1 (`ARCH-NEG-25`, `ARCH-NEG-26`) und
1940019b (`SPEC-279` Nr. 2 d), `SPEC-082` `ARCH-NEG-23`, `ARCH-NEG-24`); Einarbeitung d6ec7f54.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w1; Bau, Review und Verifikation sind Subagenten
derselben Maschine — gleiche Maschine, anderer Kontext · eigener Wegwerf-Worktree `../open-iam-ver146` auf
`d6ec7f54`, Mutationen in einem Klon davon, nie in `/Development/open-iam`.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-146`, `SPEC-279`), `make
> <target>` und Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md`
> §Ziel-Form: Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-146 (§1 bis §8), `slice-016` M-3 als Herkunft der Verbote
- [`ADR-0069`](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4,
  [`ADR-0073`](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (`Proposed`),
  [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `SPEC-279` Nr. 1, Nr. 2 b) und d), Nr. 4; `SPEC-082`; `SPEC-076` a) und f); `SPEC-080`
- [`LH-QA-04`](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [`LH-QA-19`](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [`LH-FA-20`](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)
- `AGENTS.md` (§3.7, §3.8, §4, §6)

**Läufe dieses Verifiers:** `make architecture-check` (0 Befunde), `make architecture-fixtures` (Stempel
übernommen) und `tools/repo/architecture-fixtures.sh` direkt (28 Beispiele, 30 Befunde wie erwartet, Schlüsselprobe
6 Schreibweisen Exit 2), `make solid-check` (0 Befunde), `make stempel-check` (Selbstprobe und Stempel gültig; 30 von
32 Einheiten übernommen, Stichprobe `test-blf-model-jdk25` und `test-open-iam-provisioning-jdk21`), `make
docs-check-host` (0 Befunde). Nicht gefahren: die drei Durchstich-Targets (Docker bei anderen), `make gates` (es
überschriebe den gemeinsamen Nachweis; er liegt für `d6ec7f54` vor, siehe DoD-Tabelle).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Regel zur Worker-Bindung in `.a-check.yml`, Beispiel in `erwartet.txt` | bestätigt, mit V-4 | `forbidden_constructs` mit sieben Schichten zu je 29 Einträgen `api.<Name>`, alle Mengen gleich; Beispiele B20 bis B26 je Zeile 3 `forbidden-construct`; Bestand 0 Befunde |
| 2 Port-Namen-Ausdruck vollständig, `ARCH-NEG-17` je Name gegen den Bestand | bestätigt | 53 Namen = Driving Ports (24) und Driven Ports (29) aus `SPEC-279` Nr. 1, Differenz in beide Richtungen leer; `architecture-check` 0 Befunde; je neuer Name eine Schnittstelle in einem Adaptermodul: mit Name `construct-leak`, ohne Name 0 Befunde (alle sieben) |
| 3 Beispiele Kubernetes und `blf-policy`, Fixtures und Check grün, rot unter Mutation | bestätigt | B27 (`app-impurity`, Zeile `io.kubernetes`), B28 (`shape-unlisted`, Allowlist von `blf-catalog`); Zeile entfernt bzw. Kante erlaubt: je genau dieses Beispiel fällt heraus |
| 4 `make gates` grün | bestätigt am Nachweis, nicht neu gefahren | `.harness/state/gates-passed.head` = `d6ec7f54`, `gates-passed.diffsha` = Hash des Arbeitsbaums dieses Worktrees (`tools/harness/working-tree-hash.sh`, gleich); der Nachweis ist ein Stolperdraht, kein Lauf-Beleg (`harness/README.md` §Sensors) |
| 5 Review mit Report | bestätigt | `docs/reviews/2026-12-03-slice-146.md`, 0 HIGH, 2 MEDIUM, beide mit Ausgang (unten) |
| 6 Doku-Update | bestätigt | `harness/README.md` §Sensors, Sensor-Beschreibung (Tabelle B20 bis B28, Grenze 8, „Nicht geprüft“ ohne `SPEC-279` Nr. 2 d)), `docs/developer/bauen-und-testen.md`, `wave-002-ports` §2 |
| 7 bis 10 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; vier Risiken in §6 tragen „bei Closure“ statt eines Ausgangs; kein Befund vor der Closure |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Durchstich-Beleg deckt den heutigen Stand nicht: Die Logs (`dd-durchstich*.log`, 18:32 bis 18:34) nennen keinen Commit und liegen vor `d6ec7f54` (18:49); ein Log nach der Einarbeitung fehlt. Seit `55208eb3` ändern Nicht-Markdown außerhalb der ausgenommenen Verzeichnisse: `blf/core/blf-engine/src/main/kotlin/…/ObjectComponent.kt`, `…/OutboxEventWriter.kt`, `blf/core/blf-engine/src/test/kotlin/…/OutboxEventWriterTest.kt`, `blf/core/blf-process/src/test/kotlin/…/Events.kt`, `…/ProcessKernelTest.kt`, `blf/ports/blf-api/src/main/kotlin/…/Process.kt` (alle ba76a979, `slice-071`) sowie `tools/repo/architecture-fixtures.sh` und `tools/repo/architecture/beispiele/erwartet.txt` (d6ec7f54). | [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 (Beleg mit Commit) | Scratchpad der Sitzung · keine Commit-Angabe in den Logs; `git diff --name-only 55208eb3 HEAD` | ja — `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` auf dem Stand der Closure | Durchstich-Beleg ohne Commit und vor späteren Nicht-Markdown-Änderungen |
| V-2 | LOW | `SPEC-082` (Aufbau zu `ARCH-NEG-26`) nennt in Zeile 5 `implementation(project(":blf-policy"))` als Befund; die Kante steht in der Build-Datei des Beispiels in Zeile 8, Zeile 5 ist `dependencies {`, der Block, den a-check meldet. | `SPEC-082`; `SPEC-081` | `spec/specification.md` · „in Zeile 5 `implementation(project(":blf-policy"))`“; `tools/repo/architecture/beispiele/erwartet.txt` · `B28 …/blf-catalog/build.gradle.kts:5` | ja — `make architecture-fixtures` meldet Zeile 5 | Zeilenangabe der Spezifikation nennt Befund-Zeile statt Anweisung |
| V-3 | LOW | Die Prüfmatrix der Spezifikation führt für [`LH-FA-20`](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) und [`LH-QA-04`](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) die Fälle `ARCH-NEG-14` bis `ARCH-NEG-24`; `ARCH-NEG-25` und `ARCH-NEG-26` fehlen dort, obwohl `SPEC-082` und die Zeile `HEX-02` sie führen. | `SPEC-082`; `SPEC-279` Nr. 4 | `spec/specification.md` · Rückverfolgbarkeits-Zeilen zu [`LH-FA-20`](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) und [`LH-QA-04`](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), „`ARCH-NEG-14` bis `ARCH-NEG-24`“ | nein — kein Gate liest die Matrix | Fall in `SPEC-082` ohne Zeile der Rückverfolgbarkeit |
| V-4 | LOW | DoD Punkt 1 sagt „die Regel … als Zeile“ und „ein Beispiel“; gebaut und im Ziel genannt sind sieben Listen und sieben Beispiele. Der Punkt trägt weniger als das Ziel, nicht mehr; er sagt zu, was §1 nicht ausschließt. | `slice-146` §2 gegen §1 | `slice-146` §2 · „steht als Zeile in `.a-check.yml` mit einem Beispiel in `erwartet.txt`“ | nein | DoD-Wortlaut hinter dem Ziel zurück |
| V-5 | LOW | Die Sensor-Beschreibung (Grenze 8) und der Reviewer-Skill nennen „die sieben Listen“; kein Lauf hält die Zahl gegen `.a-check.yml`, und Grenze 8 räumt selbst ein, dass kein Lauf die Listen abgleicht. | `AGENTS.md` §4 (Zahl aus dem Bestand nur mit Lauf) | `harness/sensors/architecture-check.md` · „Die sieben Listen unter `forbidden_constructs`“; `.harness/skills/reviewer.md` · „die sieben Listen“ | nein | Zahl aus dem Bestand in Beschreibung ohne Lauf |
| V-6 | INFO | Bestätigt F-4 des Reviews: `api.CounterStore` aus der Liste von `blf-engine` entfernt lässt die Beispiele grün (28 Beispiele, 30 Befunde); ein Name je Liste hat keinen Fall. Der Ausgang steht (§6, weiter offen, akzeptiert; Grenze 8; Zeile im Reviewer-Skill). | [`ADR-0073`](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md); `slice-146` §6 | `.a-check.yml` · `forbidden_constructs` | ja — Mutation `api.CounterStore` entfernen | Name der geschlossenen Liste ohne eigenen Fall |
| V-7 | INFO | Zwei Kleinigkeiten ohne Wirkung: `erwartet.txt` führt B27 zwischen B21 und B22 und B23 nach B24 (verglichen wird als Multimenge); der Kommentar der Schlüsselprobe im Skript nennt „a-check v0.24.0“, gepinnt ist v0.26.0 (Zeile unverändert seit vor dem Slice). | `AGENTS.md` §3.7 | `tools/repo/architecture/beispiele/erwartet.txt`; `tools/repo/architecture-fixtures.sh` · „das a-check v0.24.0 annimmt“ | nein | Reihenfolge und Versionsangabe im Kommentar |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spec-Treue `forbidden_constructs` | geprüft, ohne Befund: sieben Schichten = die sieben Pakete `adapter.driving` aus `SPEC-279` Nr. 4 a); je 29 Einträge, gleich der Aufzählung der Driven Ports in Nr. 1 samt Speichern nach `SPEC-441`, `UnitOfWork`, `RecordStore`, `AuditLog`, `AuditChainStore` (skriptgestützt, Differenz leer); Form `api.<Name>` |
| Spec-Treue `constructs` | geprüft, ohne Befund: 53 Namen = Vereinigung der Driving und Driven Ports aus Nr. 1; die sieben ergänzten Namen (`CounterStore`, `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `CommandStore`, `IssuerKeyRecordPort`) je aktiv |
| Randformen `SPEC-279` Nr. 4 c) und e) gegen Probe | geprüft, ohne Befund: Kommentar trifft nicht; Zeichenkette, ausgeschriebener Name, Alias (`as`) und Typ `api.UnitOfWorkX` treffen; `java.time.Clock` und ein Driving Port eines anderen Moduls treffen nicht; Sternimport bleibt unentdeckt wie benannt |
| Beispiele B20 bis B28 gegen `SPEC-082` und `erwartet.txt` | geprüft, ohne Befund am Aufbau: Zeile 1 `package`, Zeile 3 `UnitOfWork`, Zeile 4 Gegenprobe, in B20 Zeile 5 `java.time.Clock`; Kennungen `ARCH-NEG-23` bis `ARCH-NEG-26` stimmen mit Tabelle, Sensor-Tabelle und Fall-Texten; `beispiele_soll=28` = B01 bis B28; 30 Befunde (19 Beispiele B01 bis B19 mit B18 dreifach = 21, dazu 9) |
| Mutationen, 17 nachgefahren in einem Klon (Eintrag je Schicht, `api.Clock`, `constructs`-Name, B27, B28) | geprüft: sieben Schichten je Eintrag entfernt — genau das Beispiel der Schicht fällt, kein anderes; `api.Clock` zu `Clock` — B20 Zeile 5 wird rot; Zeile `io.kubernetes` entfernt — B27 fällt; Allowlist von `blf-catalog` mit `blf-policy` — B28 fällt; sieben `constructs`-Namen — ohne Namen kein Fund; alle in Wegwerfkopie, danach zurückgesetzt |
| Review F-1 bis F-7 | geprüft: F-1 behoben (`SPEC-082` führt `ARCH-NEG-25` und `ARCH-NEG-26` mit Tabelle, Aufbau, Gegenprobe; Sensor-Tabelle nennt sie; Rest in V-2, V-3); F-2 behoben (Skript, `erwartet.txt`: B01 bis B19 [`ADR-0069`](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4, B20 bis B28 [`ADR-0073`](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1); F-3 mit Ausgang „weiter offen“ und Träger `wave-002-ports` §2; F-4 und F-5 mit Ausgang „weiter offen, akzeptiert“ und Träger (Grenze 8, Reviewer-Skill Zeile „Worker-Regel ohne Wächter an ihren Rändern“); F-6 (Plan bereinigt, sieben Namen) und F-7 (Anlass in §3 zweiteilig) behoben |
| [`ADR-0073`](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (`Proposed`) | geprüft, ohne Befund: Risiko ehrlich benannt (Abweichung von [`ADR-0069`](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4, Trigger Annahme, bei anderer Annahme Nacharbeit B20 bis B28); in `docs/plan/adr/README.md` im Index; die DoD hängt nicht an der Annahme |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund: 30 Stempel der Test-Einheiten in 171f69e9 neu — Anlass `repo.mk` (jede `*.mk` der Wurzel ist Eingang jeder Einheit, [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a)), die Hilfezeile von `architecture-fixtures` ändert sich in 4e23ee35; `make stempel-check` bestätigt alle Hashes am heutigen Stand, die Stichprobe fuhr zwei Einheiten mit `PASS`; keine Handschrift erkennbar; `fixtures-architecture-check` übernommen |
| Zahlen und Zeilen (`AGENTS.md` §4, `make docs-check-host`) | geprüft: Hilfezeile `repo.mk`, `harness/README.md` §Sensors, `docs/developer/bauen-und-testen.md` nennen keine Zahl; `make docs-check-host` 0 Befunde (Zeilenlänge ≤120); Rest in V-5 |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund außer V-7: Kommentare in `.a-check.yml` zu `forbidden_constructs` sagen Zusage, Kopplung und Grenze am Verhalten, gegen die Proben gelesen |
| Grenzen der Vorgänger und „Ausdrücklich NICHT“ | geprüft, ohne Befund: keine DoD-Zeile sagt Zonenregeln (`slice-078`), Test für Logik im Typmodul (`slice-075`) oder die Lesart `SPEC-279` Nr. 2 d) Satz 1 zu; die Ausnahme nach `SPEC-080` ist unberührt |
| Belegstand (Vorfahr) | geprüft: 4e23ee35, 171f69e9 und 55208eb3 sind Vorfahren von `origin/main`; Rest in V-1 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Durchstich-Beleg ohne Commit und vor späteren Nicht-Markdown-Änderungen · Zeilenangabe
der Spezifikation nennt Befund-Zeile statt Anweisung · Fall in `SPEC-082` ohne Zeile der Rückverfolgbarkeit ·
DoD-Wortlaut hinter dem Ziel zurück · Zahl aus dem Bestand in Beschreibung ohne Lauf · Name der geschlossenen Liste
ohne eigenen Fall

## Verdikt

**Merge-blockierend:** nein für den Stand auf `main`; Code, Konfiguration, Beispiele und Spec-Nachzug halten gegen
DoD, Plan und `SPEC-279`. V-1 blockiert die **Closure**: Der Beleg der drei Durchstich-Targets mit Exit 0 braucht einen
Lauf auf dem Stand der Closure (oder die Dateiliste oben, vom Implementer als ohne Wirkung auf die Durchstiche
begründet, mit dem Vorgänger auf dem Hauptzweig benannt). V-2 bis V-5 sind Nachzug an Spezifikation, DoD und
Beschreibung, keine Code-Änderung; V-6 und V-7 sind INFO.

**Übergabe:** Findings gehen an den Planner (V-2 bis V-4: Wortlaut der Spezifikation und der DoD; V-1: Beleg), die
Finding-Klassen in die Slice-Closure §7. Diese Verifikation ersetzt weder Review noch Validierung.
