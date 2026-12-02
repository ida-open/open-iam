# Ergebnis: a-check v0.25.0 gegen die Entwürfe F01 bis F12

Stand: 2026-12-02. Image
`ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776` (v0.25.0). Beleg zu
[ADR-0014](../../../../0014-solid-und-architecture-fitness-functions.md) und
[ADR-0069](../../../../0069-a-check-allein-als-architektur-pruefer.md), abgelegt nach
[MR-001](../../../../../../../harness/conventions/MR-001-belege-der-adrs.md). Die Schalter stammen aus dem Changelog
(§[0.25.0]) und dem Benutzerhandbuch im Stand v0.25.0; jede Aussage unten steht auf einer Ausgabe in diesem Verzeichnis,
nicht auf dem Changelog allein. Die Mini-Bäume und ihre Schalter beschreibt [`README.md`](README.md), den Lauf
[`lauf.sh`](lauf.sh); die Probe am Baum dieses Repositories liegt in [`repo/`](repo/lauf.sh).

## Das Ergebnis in Kürze

- Sechs Entwürfe sind erledigt (F04, F05, F06, F07, F10, F12), einer teils (F09), fünf sind offen (F01, F02, F03, F08,
  F11). Das deckt sich mit der Vermutung: offen sind #13, #17, #18, #22 und #24.
- Die bestehende `.a-check.yml` dieses Repositories läuft mit v0.25.0 unverändert: Exit 0, 0 Befunde, dieselbe Ausgabe
  wie mit v0.24.0 (`repo/repo-alt.out`, `repo/repo-alt-v0.24.out`).
- Mit `build_edges` liest a-check die Projektkanten der `build.gradle.kts` selbst: auf dem Baum Exit 0, 0 Befunde, wie
  die Allowlists. Auf den neunzehn Beispielen kommen zwei Befunde dazu (B11 und B12 auch als Kante), B14 bleibt allein
  bei den Allowlists. Von 1522 Kanten zwischen Modulen, die die Allowlists verbieten, verbietet `build_edges` allein
  1175 (77 %); 347 (23 %) erlauben die Schichten-`edges` (gleiche Schicht oder gröbere Kante). Plugin-Pin und
  Katalog-Alias der Allowlists ersetzt es nicht.
- Laufzeit des a-check-Laufs über die Kopie des Baums, warm: rund 0,8 s mit der bestehenden Konfiguration (v0.24.0
  ebenso), rund 0,9 s mit `build_edges`; davon gut 0,3 s Start des Containers.

## 1. F01 bis F12

Die Dateien stehen in [`./`](.): `<probe>.out`, `.err` und `.exit`. „Konfiguration“ ist, was die `.a-check.yml` des
Mini-Baums gegenüber der Grundform ergänzt.

| F | Issue | Stand | Konfiguration, bei „teils“ und „offen“ was fehlt | Begründung und Fundstelle |
|---|---|---|---|---|
| F01 | [#17](https://github.com/pt9912/a-check/issues/17) | offen | fehlt: `--format`, JSON, JUnit | v0.25.0 kennt die Option nicht: `f1-json.err`, `f1-junit.err` `flag provided but not defined: -format`, Exit 2 |
| F02 | [#13](https://github.com/pt9912/a-check/issues/13) | offen | fehlt: Block `exceptions` mit Owner und Ablauf | der Schlüssel ist unbekannt: `f2.err` `field exceptions not found in type config.yamlConfig`, Exit 2 |
| F03 | [#18](https://github.com/pt9912/a-check/issues/18) | offen | fehlt: Regel-ID je Kante, Quell- und Zielschicht in jeder Meldung | `f3b.err` `field rule_ids not found`; `f3.out`: `app-impurity` ohne Schichten, `wrong-direction` mit |
| F04 | [#20](https://github.com/pt9912/a-check/issues/20) | erledigt | `qualified_names: [kotlin]` | `f4.out`: `Fqn.kt:4: core-impurity` ohne `import`; `f4b.out` ein Befund bei Import; `f4c.err` Hinweis bei Umbruch |
| F05 | [#15](https://github.com/pt9912/a-check/issues/15) | erledigt | `build_edges: {dialect: gradle-kotlin, files: ["**/build.gradle.kts"]}` | `f5.out`: `domain/build.gradle.kts:3: core-impurity: Kern importiert project(":adapters:persistence")`; Koordinate über `tech` in `f5b.out` |
| F06 | [#21](https://github.com/pt9912/a-check/issues/21) | erledigt | `cycles: fail` | `f6.out`: `Pricing.kt:3: cycle: Zyklus app -> billing -> app (…)` mit je einer Fundstelle; `f6-graph.err` warnt bei `--print-graph` |
| F07 | [#14](https://github.com/pt9912/a-check/issues/14) | erledigt | `coverage: fail`; optional `strict: true` in `resolution.kotlin`; für Module `build_edges` | `f7.out`: `Gen.kt:1: layer-unassigned` ohne Importe; `f7c.out` `root-unmatched`; `f7d.out` Build-Datei ohne Schicht |
| F08 | [#24](https://github.com/pt9912/a-check/issues/24) | offen | fehlt: Ziel-Auflösung für `**` in der Mitte | `f8.out` und `f8.err`: `gesamt: 0 Befund(e)`, Exit 0, kein Hinweis; `f8b.out` mit literalem Glob meldet |
| F09 | [#16](https://github.com/pt9912/a-check/issues/16) | teils | `forbidden_constructs: {app: [...]}`, `allowed_imports: {domain: [...]}` | `f9.out` `forbidden-construct`, `f9b.out` `import-unlisted`; fehlt: ein voll qualifizierter Name ohne `tech`-Eintrag (`f9d.out`) |
| F10 | [#19](https://github.com/pt9912/a-check/issues/19) | erledigt | `implements: [{iface_layer: app, impl_layer: adapter}]` | `f10.out`: `SystemClock.kt:5: implements: SystemClock implementiert dev.example.app.Clock aus app (persistence)` |
| F11 | [#22](https://github.com/pt9912/a-check/issues/22) | offen | fehlt: der getroffene Text im `construct-leak` | `f11.out`: `Row.kt:4: construct-leak: Konstrukt java\.sql\.[A-Za-z]+ außerhalb persistence`, unverändert |
| F12 | [#23](https://github.com/pt9912/a-check/issues/23) | erledigt | `strings: ignore` am Eintrag unter `constructs` | `f12.out`: Exit 0, der Treffer im String bleibt aus; `f12b.out`: Vorlagen-Ausdruck meldet weiter, Rohstring nicht |

### Begründung je Entwurf

- **F01 offen.** `--format json` und `--format junit` enden mit Exit 2, das Handbuch v0.25.0 kennt weder Option noch
  Schlüssel; der Bericht bleibt Klartext `pfad:zeile: regel: meldung`.
- **F02 offen.** Eine Ausnahme mit Ablauf gibt es nicht; `exceptions` ist ein unbekannter Schlüssel (Exit 2). Bleibt
  `markers.ignore_symbols` und `allow` ohne Owner und Datum, was `architecture-check` ohnehin verbietet.
- **F03 offen.** Keine konfigurierbare Regel-ID (`f3b`: unbekannter Schlüssel `rule_ids`). Die neuen Regeln nennen
  ihre Schicht oder Schichten (`cycle`, `implements`, `import-unlisted`, `wrong-direction`), `app-impurity` und
  `forbidden-construct` nicht (`f3.out`, `f9.out`); eine Regel-ID kennt keine.
- **F04 erledigt.** Der Name in `f4/…/Fqn.kt` wird eine Kante wie ein Import und läuft durch dieselben Regeln. Ist der
  Typ importiert, zählt nur der Import (`f4b.out`, ein Befund an Zeile 3). Ein über Zeilen geteilter Name ist kein
  Befund, steht aber im Hinweis `voll qualifizierter Name über Zeilenumbruch` (`f4c.err`, Exit 0). Nur Kotlin, wie im
  Entwurf; Java ist ausgenommen.
- **F05 erledigt.** Jede Projektkante der `build.gradle.kts` ist ein eigener Befund mit Zeile und Kante, nicht der
  ganze Block (`f5.out`); eine Koordinate meldet über `tech` (`f5b.out`, `org.postgresql:postgresql`). Das
  Modulverzeichnis folgt aus `:a:b` zu `a/b` oder dem eindeutigen Verzeichnisnamen; `modules` ist nur bei Mehrdeutigkeit
  nötig (am Baum dieses Repositories drei Einträge, §2.2). Was ein Plugin einträgt, sieht a-check nicht; der Hinweis
  nennt das, wenn eine Zeile unbeurteilt bleibt.
- **F06 erledigt.** Beide Kanten stehen in `edges`, trotzdem ein Befund `cycle` mit kürzestem Zyklus und einer
  Fundstelle je Kante (`f6.out`). `--print-graph` nennt einen Zyklus der konfigurierten Kanten auf stderr, Exit 0
  (`f6-graph.err`).
- **F07 erledigt.** `coverage: fail` macht eine Datei in keiner Schicht zum Befund, auch ohne Importe (`f7.out`).
  `strict: true` macht einen `roots`-Eintrag ohne Datei zum Befund an dessen Zeile in `.a-check.yml` (`f7c.out`). Für
  Module genügt `build_edges`: eine Build-Datei in keiner Schicht ist mit `coverage: fail` ein Befund (`f7d.out`); das
  ersetzt den optionalen `module-undeclared` des Entwurfs. Ohne die Schalter ändert sich nichts (`f7-ohne.out`).
- **F08 offen.** Die Zielschicht `app/**/internal/**` löst nicht auf: `f8.out` bleibt bei 0 Befunden, `f8.err` ohne
  Hinweis; erst der literale Glob meldet (`f8b.out`, `persistence -> app-internal`). Das Handbuch nennt es weiter als
  Grenze (§3.4).
- **F09 teils.** `forbidden_constructs` gilt an jeder Rolle, außerhalb der Ports als `forbidden-construct` (`f9.out`,
  auch bei einem Namen ohne `import`); `allowed_imports` meldet `import-unlisted` (`f9b.out`). Fehlt: die Allowlist
  sieht einen voll qualifizierten Namen nur, wenn `qualified_names` ihn als Kante zählt, also bei `package_base` oder
  einem `tech`-Muster. `java.sql.Connection` ohne `tech`-Eintrag ist keine Kante: `f9d.out` bleibt bei 0 Befunden,
  `f9c.out` mit dem Muster meldet `core-impurity` und `import-unlisted`. Abhilfe heute: das Muster unter
  `forbidden_constructs` oder `tech`.
- **F10 erledigt.** Die Klasse implementiert eine Schnittstelle der Anwendungsschicht, der Import ist erlaubt, a-check
  meldet es trotzdem (`f10.out`). Grenzen aus dem Handbuch: eine Zwischen-Schnittstelle (`interface TimedClock : Clock`)
  folgt es nicht, Java ist ausgenommen; „ruft auf“ war nicht Teil des Wunsches. Eine Regel-ID dazu hängt an F03.
- **F11 offen.** Der Treffer steht weiter nicht in der Meldung, nur das Muster (`f11.out`).
- **F12 erledigt.** Mit `strings: ignore` melden weder der Kommentar noch das String-Literal (`f12.out`, Exit 0). Der
  Rohstring und `Class.forName("java.sql.Driver")` fallen ebenfalls heraus; der Vorlagen-Ausdruck
  `"${java.sql.Connection::class…}"` bleibt Code und meldet (`f12b.out`, Zeile 5, wie das Handbuch es sagt). Das
  Handbuch warnt: ein Name, den Code als Zeichenkette benutzt, entgeht damit auch. Andere Sprachen als Kotlin und Go:
  ein eigener Hinweis statt Wirkung.

### Eine Angabe im Entwurf F07 stimmt nicht

[`../F07-abdeckung-als-befund.md`](../F07-abdeckung-als-befund.md) (#14) schreibt, eine schichtlose Datei ohne Importe
bleibe „ganz unsichtbar“, es gebe keinen Abdeckungs-Hinweis. Mit v0.24.0 stimmt das nicht: `f7-ohne-v0.24.out` und
`.err` nennen `tools/gen/…/Gen.kt` im Abdeckungs-Hinweis, Exit 0. Der Baum `../probe/f7` enthielt die Datei nicht (er
war gleich `basis`), die Angabe war dort nicht belegt. Richtig ist: der Hinweis nennt die Datei, ändert aber den
Exit-Code nicht; das trägt den Wunsch nach `coverage: fail` weiter. Der Text des Issues ist nicht geändert.

## 2. Der Baum dieses Repositories

Alle Läufe über Kopien (`git archive HEAD` nach `mktemp`), Image von v0.25.0, `--network none`, der Baum nur lesend. Die
Konfiguration des Repositories ist nirgends geändert; jede Variante unten betrifft nur die Kopie. Ausgaben und Skript:
[`repo/`](repo/lauf.sh).

### 2.1 Die bestehende Konfiguration läuft

| Lauf | Exit | Befunde | Datei |
|---|---|---|---|
| v0.25.0, `.a-check.yml` unverändert | 0 | 0 | `repo/repo-alt.out`, `.err` |
| v0.24.0, `.a-check.yml` unverändert (Vergleich) | 0 | 0 | `repo/repo-alt-v0.24.out`, `.err` |

Keine Hinweise auf stderr. Die Konfiguration braucht für v0.25.0 keine Änderung, solange sie keinen neuen Schalter
nutzt. Die Pin-Hebung in `a-check.mk` ist damit allein ein Wechsel von Version und Digest.

### 2.2 Mit `build_edges`

Der Block, an die Kopie der Konfiguration angehängt:

```yaml
build_edges:
  dialect: gradle-kotlin
  files: ["**/build.gradle.kts"]
  modules: {":blf-api": "blf/ports/blf-api", ":open-iam-access": "iam/application/open-iam-access",
    ":open-iam-provisioning": "iam/application/open-iam-provisioning"}
```

| Lauf | Exit | Befunde | Hinweise |
|---|---|---|---|
| `repo-build-edges-ohne-modules` | 0 | 0 | 3 Build-Dateien ohne Schicht; 30 Build-Abhängigkeiten unbeurteilt |
| `repo-build-edges` (mit `modules`) | 0 | 0 | 3 Build-Dateien ohne Schicht; 1 unbeurteilt (`libs.postgresql`) |

- **Dieselbe Befundmenge wie die Allowlists auf dem Baum: ja**, beide 0.
- **Drei `modules`-Einträge sind nötig.** `blf-api`, `open-iam-access` und `open-iam-provisioning` gibt es zweimal, weil
  `tools/repo/architecture/beispiele/baum/` sie wiederholt. a-check findet ausgenommene Build-Dateien trotz `exclude`
  als Ziel; ohne `modules` bleiben 30 Kanten unbeurteilt und das Gate prüft sie still nicht.
- **Drei Build-Dateien ohne Schicht:** `blf/bom/blf-bom/build.gradle.kts`, `iam/bom/open-iam-bom/build.gradle.kts` und
  die Wurzel `build.gradle.kts`. Die Wurzel gehört nach `composition_root`; die beiden BOMs tragen nur `plugins` und
  brauchen eine Schicht oder ein `exclude`. Mit `coverage: fail` sind sie zwei Befunde (§2.5).
- **Die eine unbeurteilte Zeile** ist `runtimeOnly(libs.postgresql)` in `blf-persistence-postgresql` (Versionskatalog).

### 2.3 Die neunzehn Beispiele von `architecture-fixtures`

Die Beispiele liegen wie im Skript über einer Kopie der Dateien, die a-check liest. Vergleich:
[`repo/beispiele-vergleich.txt`](repo/beispiele-vergleich.txt).

| Konfiguration | Befunde | Unterschied |
|---|---|---|
| bestehend (`beispiele-alt`) | 21 | gleich `erwartet.txt` |
| mit `build_edges` (`beispiele-build-edges`) | 23 | B11 `blf-api/build.gradle.kts:6: wrong-direction`, B12 `open-iam-provisioning/…:8: app-impurity` |
| mit `build_edges`, ohne die Modul-Allowlists | 20 | B11 und B12 bleiben als Kante, B14 fällt ganz heraus |

B12 meldet über das Muster `com.unboundid` in `tech` (die Koordinate `com.unboundid.product.scim2:…` enthält es), nicht
über das Muster `com.unboundid.scim2`. B14 (`open-iam-access` hängt an `open-iam-governance`) liegt in einer Schicht
(`iam-app`); `edges` beurteilt keine Kante innerhalb einer Schicht. Das hält nur die Matrixzeile der Allowlist.

### 2.4 Welche Allowlist-Zeilen ein `build_edges` ersetzt

Je Modul mit Zeile unter `shapes` (41, ohne die zwei BOMs) eine Build-Datei, die jedes andere Modul als Projektkante
nennt; Allowlist und `edges` beurteilen dieselben 1640 Paare
([`repo/allowlist-vergleich.py`](repo/allowlist-vergleich.py), Ausgabe
[`repo/allowlist-vergleich.txt`](repo/allowlist-vergleich.txt)):

| Paare (Modul, Ziel) | Zahl |
|---|---|
| beide erlauben | 118 |
| beide verbieten | 1175 |
| nur die Allowlist verbietet | 347 |
| nur `build_edges` verbietet | 0 |

- **Ersetzt** (jede Kante, die auch `edges` verbietet, mit Kante und Zeile statt dem ganzen Block): 1175 von 1522
  verbotenen Paaren. Das sind die Kanten, die `edges` nicht nennt, also gegen die Richtung der Schichten.
- **Nicht ersetzt:** 347 Paare. 177 innerhalb einer Schicht (die sechs Kernmodule untereinander, die vier
  IAM-Fachmodule, die zwölf Connectoren und zwei Quellen, die drei Typmodule); 170 über eine Schichtgrenze, die `edges`
  erlaubt (etwa `driving -> iam-app`, `iam-driven -> iam-types`, `iam-app -> kern`). Die Matrix aus
  [`SPEC-061`](../../../../../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln) ist feiner als die
  Schichten.
- **Zeilen ohne Lücke:** allein `blf-model`. Jede andere der 41 Modulzeilen verbietet mehr als `edges`.
- **Nicht von `build_edges` gehalten, unabhängig von den Kanten:** der Pin `plugins { id("openiam.library") }` je Datei,
  der Katalog-Alias (`libs.postgresql`), jede andere Anweisung in der Datei, und eine Fremdkoordinate ohne
  `tech`-Muster.
- **Die Zeile für `settings.gradle.kts`** (`mode: exact` gegen die Sollform) ersetzt `build_edges` nicht; a-check liest
  die Datei dafür nicht.
- Ungeprüft: Eine Schicht je Fachmodul würde die 347 verkleinern, kostet aber eine Schicht und `edges` je Modul. Das ist
  eine Entscheidung zur Regel, keine Probe.

### 2.5 Weitere Schalter am Baum

| Konfiguration (Kopie) | Exit | Befunde | Datei |
|---|---|---|---|
| `build_edges`, `coverage: fail`, `cycles: fail`, Wurzel in `composition_root` | 1 | 2 | `repo-abdeckung` |
| dazu `strict: true` in `resolution.kotlin` | 1 | 30 | `repo-strict-kotlin` |
| dazu `strict: true` auch in `resolution.java` | 1 | 74 | `repo-strict-kotlin-java` |
| dazu `strings: ignore` an allen neun `constructs`, `qualified_names`, `implements` | 1 | 2 | `repo-alles` |

- **`coverage: fail`:** zwei Befunde `layer-unassigned`, beide BOM-Dateien. Ein Modul in keiner Schicht wäre damit Exit
  1 statt eines stillen Auslassens.
- **`cycles: fail`:** kein Befund auf dem Baum.
- **`strict: true`:** heute nicht tragbar: 28 `roots` für Kotlin und 44 für Java zeigen auf Module ohne Quelltext; sie
  trügen erst mit dem ersten Quelltext einen Eintrag.
- **`strings: ignore`, `qualified_names`, `implements`** (mit `iface_layer: app`, `impl_layer: adapter`, eine Wahl
  dieser Probe): kein zusätzlicher Befund auf dem Baum.
- **Name ohne Import:** eine Datei in `blf-engine`, die einen Typ aus `open-iam-identity` voll qualifiziert nennt,
  meldet die bestehende Konfiguration nicht (`repo-fqn-alt`, Exit 0), mit `qualified_names` ein `wrong-direction: kern
  -> iam-app` (`repo-fqn-alles`).
- **Sperrliste der Typmodule als `forbidden_constructs` der Schicht `iam-types`:** die drei Beispiele B18 melden mit
  derselben Datei und Zeile, als `forbidden-construct` statt `construct-leak` (`beispiele-sperrliste`). Das Muster ist
  ein Teilstring (kein `\b`, keine Regex); die Zone als Pfad-Teilstring entfällt.
- **Die vier JDK-Muster ohne Import** (`java.sql`, `javax.sql`, `javax.naming`, `com.sun.jndi`) aus `constructs` weg,
  dafür `qualified_names`: B17 meldet an derselben Zeile, als `app-impurity` statt `construct-leak`
  (`beispiele-ohne-jdk-constructs`), weil `tech` die Muster schon führt.

### 2.6 Was `make architecture-check` heute zusätzlich zu a-check tut

Nach [`tools/repo/architecture-check.sh`](../../../../../../../tools/repo/architecture-check.sh) und
[`harness/sensors/architecture-check.md`](../../../../../../../harness/sensors/architecture-check.md):

| Schritt des Aufrufs | Kann a-check 0.25.0 es allein? |
|---|---|
| `A_CHECK_REF` und `.a-check.yml` müssen vorhanden sein | nein, das ist der Aufruf |
| Exit 2 bei `allow` auf oberster Ebene und `markers.ignore_symbols`, in jeder Quotung, bei Escape, Anker, Alias, Merge | nein; a-check kennt keine Sperre für Schlüssel (F02 offen), der Aufruf prüft Text |
| `docker run --network none --user <uid> -v …:ro` | nein, das ist der Aufruf |
| Bericht nach `build/reports/architecture-check/a-check.txt` und `.err` | nein; a-check schreibt nichts (F01 offen) |
| Exit durchreichen, Docker-Fehler 125 bis 127 und fremde Exits als 2 | nein, das ist der Aufruf |
| Sollform von `settings.gradle.kts` (`shapes`, `mode: exact`) | ja, schon mit v0.24.0 |
| Importe, Schichten, `tech`, `constructs`, Allowlists der Build-Dateien | ja |
| Kanten der Build-Dateien als Schichtkanten, Zyklen, Modul ohne Schicht, Name ohne Import, `implements` | neu ja, mit den Schaltern oben |
| die Beispiele und die Schlüsselprobe (`make architecture-fixtures`) | nein, ein eigenes Gate |

## 3. Zeit

Wandzeit eines Laufs von `docker run` über die Kopie des Baums, warm (das Image liegt lokal, zwölf Läufe je Fall, die
ersten zwei verworfen). 59 Quelldateien und 45 Build-Dateien im Scan. Beleg: [`repo/zeit.txt`](repo/zeit.txt).

| Fall | Median | kleinster | größter |
|---|---|---|---|
| leerer Baum (Start des Containers) | 0,30 s | 0,27 s | 0,38 s |
| v0.24.0, bestehende Konfiguration | 0,79 s | 0,72 s | 0,88 s |
| v0.25.0, bestehende Konfiguration | 0,83 s | 0,77 s | 0,91 s |
| v0.25.0, mit `build_edges` | 0,88 s | 0,76 s | 0,95 s |
| v0.25.0, mit `build_edges`, Abdeckung, Zyklen | 1,00 s | 0,87 s | 1,08 s |
| v0.25.0, alles zusammen (§2.5, letzte Zeile) | 1,19 s | 1,06 s | 1,29 s |

Der Rechner schwankt zwischen Läufen: eine frühere Messung derselben Fälle in dieser Sitzung lag bei 0,54 s
(bestehend) und 0,64 s (`build_edges`); ein Lauf wiederholt sich auf dem Rechner mit etwa ±0,2 s. Der Aufruf bleibt
deutlich unter den drei Sekunden des Re-Evaluierungs-Triggers aus
[ADR-0069](../../../../0069-a-check-allein-als-architektur-pruefer.md).

## 4. Was bleibt am Gradle-Teil, was könnte weg

„Gradle-Teil“ sind der Aufruf, die Sollform von `settings.gradle.kts` und die Allowlists der Build-Dateien.

### Was bleibt

- **`tools/repo/architecture-check.sh`** als Ganzes. Die Prüfung der verbotenen Schlüssel (F02 offen), die Ablage des
  Berichts (F01 offen), die UID, `--network none` und die Abbildung der Docker-Exits hat a-check nicht.
- **`tools/repo/architecture-settings.gradle.kts`** und die Zeile `mode: exact` für `settings.gradle.kts`. a-check
  wertet Gradle nicht aus: Es sieht kein Modul, dessen `build.gradle.kts` fehlt, und keine Zeile in
  `settings.gradle.kts` selbst (Plugin-Verwaltung, `includeBuild`, Repositories). Die Sollform bleibt der einzige Zwang
  zu einem Diff neben `.a-check.yml` beim Anlegen eines Moduls.
- **Die Matrixzeile je Modul unter `shapes`**, soweit sie feiner ist als die Schichten: 347 der 1522 verbotenen Paare,
  in jeder Zeile außer `blf-model`. Dazu der Pin des Plugins, der Katalog-Alias und jede unbekannte Anweisung.
- **Das Muster der Port-Namen und der zweiten Rolle** (`constructs`, `HEX-05` und `SPEC-279` Nr. 2): a-check 0.25.0
  hat keine Form dafür.
- **Treffer im `construct-leak`** (F11), **Ausnahmen** (F02), **Regel-ID** (F03) und **Globs mit `**` in der Mitte**
  (F08): weiter offen; die Zeile `constructs` für die zweite Rolle (`\.adapter\.driv(ing|en)\.`) trägt F08.

### Was könnte weg oder sich ändern

Nichts davon ist in der Konfiguration des Repositories geändert; jeder Punkt ist ein Kandidat mit der Probe, die ihn
trägt.

- **Die Regex je Modul für die Kanten zwischen Schichten.** `build_edges` hält sie als einzelne Kante mit Zeile;
  bestehen bleibt die Matrix innerhalb der Schichten. Ein erster Schritt ohne Verlust ist `build_edges` zusätzlich zu
  den Allowlists (Beispiele: 21 auf 23 Befunde, nichts fällt weg). Entfielen die Allowlists ganz, ginge B14 verloren
  (§2.3).
- **Die Grenze „Ein Modul, das `.a-check.yml` keiner Schicht zuordnet, prüft a-check still nicht“**
  ([`architecture-check.md`](../../../../../../../harness/sensors/architecture-check.md), Grenze 5): `coverage: fail`
  mit `build_edges` macht es zu einem Befund; am Baum sofort die zwei BOM-Dateien. Es braucht `composition_root` für die
  Wurzel-Datei.
- **Die Zone der Sperrliste der Typmodule als Pfad-Teilstring** (Grenze 3): als `forbidden_constructs` der Schicht
  `iam-types` bindet die Regel an die Schicht; die Beispiele B18 bleiben rot. Das Muster verliert Wortgrenzen und
  Regex. Eine geschlossene Liste mit `allowed_imports` für `iam-types` ist die in ADR-0069 genannte Folge von #16; sie
  ist am Baum nicht geprobt.
- **Die vier Muster der JDK-Technik ohne Import** unter `constructs`: `qualified_names` liest dieselben Namen über
  `tech` (Beispiel 17, gleiche Zeile). Die Meldung heißt dann `app-impurity`.
- **Der Fehlbefund in Zeichenketten** (Grenze 2): `strings: ignore` an den neun `constructs`-Einträgen, ohne Befund auf
  dem Baum; ein Name in einer Zeichenkette fällt damit aus allen neun Mustern heraus.
- **Zyklen:** die Aussage „Zyklen fängt die Allowlist“ lässt sich um `cycles: fail` stützen; auf dem Baum kein Befund.
- Nicht ersetzt, aber näher: der Teil von Grenze 1 „Name ohne Import hinter einer erlaubten Kante“ ist für Kotlin
  gehoben, solange der Name mit dem `package_base` beginnt oder ein `tech`-Muster trifft.

## 5. Bezug zu ADR-0069

Die Re-Evaluierungs-Trigger von [ADR-0069](../../../../0069-a-check-allein-als-architektur-pruefer.md) nennen die Issues
#13 bis #20 und #23. Geliefert mit v0.25.0 sind #14, #15, #16 (die Allowlist je Schicht, ohne `tech` kein Name ohne
Import), #19 (Teil 1), #20, #21 und #23; offen bleiben #13, #17, #18, #22 und #24. Ob und wie die ADR darauf antwortet,
ist nicht Gegenstand dieser Probe. Ein Folge-ADR oder der Trigger-Audit entscheidet.
[`LH-QA-04`](../../../../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
und
[`LH-QA-19`](../../../../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
verlangen Kanten aus Build-Dateien, Zyklen und Namen ohne Import; diese Prüfungen trägt a-check jetzt selbst, nach den
Schaltern in §1.

## 6. Grenzen dieser Probe

- Die Mini-Bäume sind klein und zeigen je eine Eigenschaft; sie belegen keine Skalierung.
- Die Probe am Baum dieses Repositories misst gegen den Stand `HEAD` bei der Ablage; die Zahlen (45 Build-Dateien, 41
  Modulzeilen) ändern sich mit dem Baum.
- Die Wahl der `implements`-Schichten ist ein Beispiel; ob sie zu den Rollen dieses Repositories passt, ist offen.
- Ein Lauf von `make architecture-check` über die Kopie fand nicht statt, nur der Lauf von a-check; Wrapper und
  Beispiele sind aus den Skripten gelesen und in §2.3 nachgestellt.
- Nichts nach außen geschrieben: die Issues in `pt9912/a-check` sind unverändert.
