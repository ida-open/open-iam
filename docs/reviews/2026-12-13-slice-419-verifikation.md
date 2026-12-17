# Verifikations-Report: slice-419 — 2026-12-13

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-13-slice-419-review.md`). Es folgt keine weitere Nachschau; dies ist die letzte Prüfung vor der Closure.

**Gegenstand:** slice-419, Zweig `slice-419`, Kopf `4e863cf87`, Basis `d2cee699d` (Anspruchs-Commit). `main` steht auf
`4f4dd19e7` und ist eingemerged (Merge `f9bf3d0f9`); der Vergleich gegen `main` ist `git diff 4f4dd19e7..HEAD`.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingang:** DoD-Bestätigung und Sensor-Belege des Implementers (laut Auftrag), Plan, Review mit der Nacharbeit zu F-1
bis F-6. Die Belege habe ich nicht übernommen, sondern die Läufe unten selbst gefahren. Kein `make gates`, kein
E2E-Target, kein Docker, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

---

## Läufe (selbst gefahren, in einem Wegwerf-Arbeitsbaum auf `4e863cf87`, unter `systemd-run --scope` mit `MemoryMax`
und `timeout`; vorher `free -g` und `pgrep -ax make`: 18 GB verfügbar, ein fremdes `make` (`make integration-test`
von slice-420), das ich nicht berührt habe)

| Lauf | Ergebnis |
|---|---|
| Quellen ohne Kommentare und Leerraum, Basis gegen Kopf (eigenes Wegwerfskript: Zeichenketten mit maskierten Anführungszeichen, Raw-Strings, `${}`-Vorlagen, Zeichenliterale, geschachtelte Blockkommentare) | alle 17 Quelldateien des Diffs gegen `main` `SAME`; `git diff --name-status`: nur `M` |
| Gegenprobe des Vergleichs | in `PostgresSchemaTest.kt` (10 maskierte Anführungszeichen, 2 `${}`, 4 Raw-String-Marken): Mutation `schema_format: \"1.1\"` zu `1.2` ergibt `DIFF`; ein Zeichen in einer `${}`-Vorlage ergibt `DIFF`; ein angehängter Kommentar mit `"` und `${` ergibt `SAME` |
| `make umzugsbilanz` | PASS; Basis `4f4dd19e7`; Fälle der Basis 2309, des Arbeitsbaums 2309; bilanzpflichtig 0, Befunde 0 |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 stempelbaren Einheiten übernommen, die Stichprobe fuhr `test-blf-security-jdk25` und `test-open-iam-access-types-jdk25` (PASS); die Hüllen der drei Integrationseinheiten sind gebildet und der Hash jedes Stempels gleicht `stempel.sh integration-hash` (drei von drei); keine Integrations- oder Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| `make solid-check` | Exit 0, 0 FAIL; der eine Befund (`SOLID-ZEIT-01`, `TenantModelPolicyTest`) ist PASS einer Ausnahme und liegt nicht im Diff |
| `make spec-abdeckung` (`make test`, 8G, 23 s, alle Einheiten übernommen) | Exit 0; 877 Fälle mit Kennung, 576 Festlegungen ohne Nachweis, 0 Befunde; ein Hinweis (Verbraucher-Projekt `Vertragsprobe.kt`, nicht im Diff); `git status` danach leer, die Matrix ist byte-gleich zum Commit |
| `make docs-check-host` (mit diesem Report, vor dem Commit) | Exit 0, 0 Befunde |
| `git merge-tree --write-tree HEAD main` | konfliktfrei (`main` ist die Basis); gegen `slice-420` zwei Konflikte, siehe „Rückführung“ |

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Umformen: keine Kennung allein im Kommentar, wo der Fall sie prüft; jede Ausnahme (Kennung ohne Prüfung, Fall ohne Kennung) mit Datei in §7 | **erfüllt am Code, §7 offen (Closure)** | Kennungen außerhalb eines `@spec` stehen noch in Namen von Fällen (unverändert, `ErrorCodeTest`, `AuditVerificationTest`), in den Hilfsdateien `DdlFixtureQuellen.kt`, `Provisionierungsauftrag.kt` und `Kettenglieder.kt` (§1, dritter Ausschluss) und als Prosa in KDocs (`ErrorCodeTest` `SPEC-350`, `PostgresAuditLogTest` `SPEC-441` Nr. 2 g)); die Tags sind gelesen (unten). §7 trägt noch die Vorlage; die Ausnahmen, die §7 nennen muss, stehen unter „Was §7 tragen muss“ |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit, nach dem letzten Merge von `main` erzeugt | erfüllt | Exit 0, 0 Befunde, Matrix byte-gleich; der Merge `f9bf3d0f9` liegt vor dem Matrix-Commit `a2892c0fc`, `main` hat sich seither nicht bewegt |
| 3 | `make gates` grün; Stempel committet; `make stempel-check` ohne Einheit ohne Stempel; `make umzugsbilanz` ohne Wegfall | teilweise belegt, Rest Closure | `make stempel-check` und `make umzugsbilanz` selbst gefahren (grün). `make gates` nicht gefahren (Auftrag): `.harness/state/gates-passed.head` des Arbeitsbaums nennt `a2892c0fc`; `git diff a2892c0fc 4e863cf87` ändert allein `stempel/` (69 Dateien: `hash`, drei `klasse`-Zeilen in `.abdeckung`), nichts sonst. Die Stempel im Kopf sind gültig; `make integration-test` ist nicht nötig (V-8) |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-13-slice-419-review.md`; F-1 bis F-4 behoben, F-5 und F-6 teils übernommen (Prüfung unten) |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | Der Diff ändert nur Testkommentare, die Matrix, Stempel, Plan und Review-Report |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 7 | Beobachtungs-Register fortgeschrieben, §7 nennt Beleg oder Ausgang | offen (Closure) | nichts im Diff unter `docs/plan/planning/observations/` |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten „Risiken aus §6“ |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Slice-Laufs |

**Prüfung der DoD gegen „Ausdrücklich NICHT“ (§1) und die Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1
ausschließt. Punkt 1 verlangt keine Tags für Fälle ohne Kennung im Kommentar und keine für die vier Hilfsdateien
(dritter und vierter Ausschluss: die Ausnahmen nur zu nennen); Punkt 2 und 3 verlangen keinen strengen Modus und
keine Formprüfung in `make gates` (fünfter Ausschluss); kein Fall wurde umbenannt (sechster Ausschluss; `make
umzugsbilanz` und der Vergleich ohne Kommentare); kein Modul außerhalb der drei und kein Quellsatz `integration`
oder `durchstich` berührt (siebter Ausschluss). Anders als in slice-424 gibt es in den drei Modulen keine
`.java`-Datei im Quellsatz `src/test` (0 nach `git ls-tree`), die DoD hat hier keine Lücke an dieser Stelle. Die
Zeile 1 kennt zwei Ausnahme-Klassen („Kennung ohne Prüfung“, „Fall ohne Kennung“); die Fälle dieses Slice fallen
in eine von beiden.

**Zahlen aus §1 und §3 gegen `git ls-tree`/Zählung am Stand der Basis `d2cee699d`** (eigenes Skript, Fälle sind Zeilen
mit `@Test`, `@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang): `blf-api` 15 Dateien mit 96
Fällen (eine Datei mit 5 Fällen schon `@spec`, 10 Dateien mit Kennung und 49 Fällen, 4 ohne mit 42); Persistenz 11
Dateien mit 60 Fällen (6 mit Kennung und 46 Fällen, 5 ohne mit 14) und 4 Hilfsdateien ohne Fall; Archiv 1 Datei mit 2
Fällen. Summe 27 Dateien mit Fall, 158 Fälle, 17 Dateien mit Kennung und 97 Fällen, 9 ohne mit 56, 31 Dateien mit den
Hilfsdateien: alle Zahlen stimmen.

**Fälle mit Tag je Modul, gemessen** (`build/spec-abdeckung/faelle.tsv` nach `make spec-abdeckung`, je Zeile
`Datei`/`Klasse`/`Fall` einmal gezählt, Quellsatz `src/test`; Basis: `git grep '@spec'` am Stand `d2cee699d`):

| Modul | Basis | Kopf |
|---|---|---|
| `blf-api` | 5 | 50 |
| `blf-persistence-postgresql` (`src/test`) | 0 | 32 |
| `blf-archive-postgresql` | 0 | 2 |

Die Persistenz-Zahl 38 des Implementers und 32 sind beide richtig und messen Verschiedenes: Mit dem Filter
„Datei liegt im Verzeichnis des Moduls“ kommen die 6 getaggten Fälle von `PostgresCounterStoreIntegrationTest`
(`src/integration`, unverändert, Art Integration) hinzu, das gibt 38; mit dem Filter `src/test` sind es 32
(`DdlFixtureTest` 7 über den Klassen-Tag, `PostgresConnectionPoolTest` 11, `PostgresAuditLogTest` 6,
`PostgresSchemaTest` 6, `RecordErasureTest` 2). Messbefehl: `faelle.tsv` einlesen, die Spalten Datei, Klasse und
Fall auf Zeilen mit dem Pfadteil `blf-persistence-postgresql/src/test` filtern und die verschiedenen Tripel
zählen. Die erwartete Spalte der Tabelle in §3 ist an zwei Stellen überholt (V-7).

**Risiken aus §6** (Ausgang vorgeschlagen, setzt die Closure): (1) Klassen-Tag über Fälle mit verschiedenen
Festlegungen: nicht eingetreten; die Klassen-Tags sitzen allein an `DdlFixtureTest` und
`ArchiveSchemaFixtureTest`, deren Fälle alle `SPEC-542` Anm. 10 Nr. 8 a) tragen (alle neun gelesen); sonst
sitzen die Tags am Fall. (2) Eingang vieler Einheiten: eingetreten, alle 44 Test-Einheiten (22 mal `-jdk21` und
`-jdk25`), 22 Messdateien `.abdeckung` und 3 Integrationsstempel, zusammen 69 (siehe „Kosten“). (3) Matrix nach
Merge von `main` veraltet: nicht eingetreten in diesem Slice; tritt ein, wenn slice-420 vor diesem Slice nach
`main` geht (Rückführung).

---

## Nur Kommentare (Plan §1, erster Ausschluss; ADR-0111 Nr. 5)

Verglichen: je Datei der Quelltext ohne Zeilen- und Blockkommentare und ohne Leerraum außerhalb von Literalen,
`d2cee699d` gegen `4e863cf87`. Ergebnis: 17 von 17 gleich (`blf-api`: `BuildNachweisTest`,
`AuditVerificationTest`, `CauseSetTest`, `CommandRejectedTest`, `EntryTypesTest`, `ErrorCodeTest`,
`PolicyQueryTypesTest`, `ProcessAdvanceTest`, `ResourceTest`, `TypeDeclarationTest`; Persistenz: `BindTest`,
`DdlFixtureTest`, `PostgresAuditLogTest`, `PostgresConnectionPoolTest`, `PostgresSchemaTest`,
`RecordErasureTest`; Archiv: `ArchiveSchemaFixtureTest`). Damit ist kein Fall umbenannt, keine Assertion,
Annotation oder Literal geändert. Dateien des Diffs gegen `main` außerhalb von `src/test`, `stempel/` und
`docs/`: keine (`.claude/commands/plan-welle.md` gehört dem Merge von `main`, nicht dem Zweig); nichts unter
`spec/`, `harness/`, `tools/repo/solid/`, kein Hauptcode. Kein neues `@Suppress`/`@SuppressWarnings`; kein
`slice-`, `ADR-` oder Befund-Kennung, kein Konjunktiv über eine verworfene Alternative und keine Zeile über 120
Zeichen in den neuen Texten; die Commits nennen `slice-419` und je eine der ADRs 0111, 0102 und 0070, keine
`SPEC-` oder `ARC-`-Kennung.

## Kosten der Stempel (ADR-0111, Plan §3)

Gegen `main` ändert der Diff 69 Stempel: je Familie der 22 Test-Einheiten `-jdk21` und `-jdk25` (44), 22
Messdateien `.abdeckung` (nur `jdk21`) und die drei Integrationsstempel
`integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`,
`integration-open-iam-connector-keycloak-jdk21`. Das stimmt mit dem Plan („jede Test-Einheit hängt an
`blf-api`“) und mit der Aussage des Implementers überein. Unverändert sind die Stempel `ddl-*` und `fixtures-*`;
das passt zum Eingang (neutrale Schemas, DDL und Fixture-Sätze nicht berührt). Im Wegwerf-Arbeitsbaum sind alle
46 von 48 Einheiten gültig übernommen und die Stichprobe PASS: Kein Stempel passt nicht zum Eingang. Die
Herkunft „gelaufen“ gegen „übernommen“ des Gate-Laufs des Implementers steht nicht im Kopf (die Herkunftsdatei
liegt in `build/` und gehört dem letzten Lauf); die Stempel selbst sind im Hash gültig, und die Stichprobe habe
ich neu gefahren. `make integration-test` ist nicht nötig (V-8).

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

`git diff --name-only 4f4dd19e7 HEAD` nennt allein `src/test` der drei Module unter `blf/`, `stempel/` und
`docs/`. Nichts unter `referenzanwendung/` außer dem Stempel der Einheit (liegt unter `stempel/`), kein Skript
unter `tools/repo/`, kein Rahmen, kein Compose. Bestätigt: kein Auslöser, kein E2E-Lauf nötig.

## Nacharbeit der Review-Befunde (geprüft im Kopf)

| Befund | Stand im Kopf |
|---|---|
| F-1 (`CauseSetTest`, zwei Sätze „legt die Spezifikation nicht fest“) | behoben. Beide Sätze entfallen; der Fall „Textform ist kanonisch“ trägt `SPEC-454` Nr. 11 und `SPEC-451` Nr. 7 (Zeile „Kanonisches JSON-Dokument des `CauseSet`“, „als kanonische JSON-Dokumente im Spaltentyp `text`“), die Schlüsselfolge bleibt Ist-Satz; der Fall „gibt jedes Feld unverändert zurück“ trägt `SPEC-402` Nr. 5 („Fixtures prüfen an jedem Adapter, dass er sie unverändert zurückgibt“). Gelesen gegen den Wortlaut: trägt |
| F-2 (`ErrorCodeTest`) | behoben. Der Satz „gehört zur Zuordnung der Principals“ entfällt; das KDoc nennt `SPEC-350` für das Entfernen; die vier Tags `SPEC-501` Nr. 2, Nr. 6, Nr. 7 c) und `SPEC-350` gegen `CONNECTOR_CONFIGURATION_INVALID`, `REFERENCE_STATE_CHANGED`/`REFERENCE_NAME_IN_USE`, `PRINCIPAL_KEY_UNAVAILABLE` geöffnet: stimmen |
| F-3 (`PostgresAuditLogTest`, Entwurf eines anderen Mandanten) | behoben. Das KDoc nennt das Ist (`IllegalStateException`, nach Anlegen und Sperren des Kopfs, kein Ereignis) und `SPEC-441` Nr. 2 g) samt `ScopeViolation` „vor jedem Zugriff“; „ob das Ergebnis von `seal` darunter fällt, steht offen“. Kein Tag, keine Entscheidung |
| F-4 (`DdlFixtureTest`) | behoben. Das Klassen-KDoc nennt den siebten Fall (Referenzschema liest jede Modulressource aus den Kopien); gegen `SPEC-542` Anm. 10 Nr. 8 a) („die Ableitung liest allein diese Kopien“) gelesen |
| F-5 (unvollständige Stellennummer) | teils übernommen. `EntryTypesTest` trägt `SPEC-428` Nr. 1 und Nr. 4; `PostgresSchemaTest` „physische Typen“ trägt `SPEC-256` Nr. 2 bis Nr. 4, Nr. 9 und Nr. 10, `SPEC-470` Nr. 2 und `SPEC-254`; `AuditVerificationTest` trägt `Nr. 4` und `Nr. 4 c)`. Nicht übernommen: `governance` in `PostgresAuditLogTest` (der Tag nennt `SPEC-123` g) und `SPEC-441` Nr. 7; `SPEC-441` Nr. 7 nennt `governance` ausdrücklich mit `SPEC-314` Nr. 4 b), trägt also die Spalte) und der Pool-Fall „Ersatzverbindung … `close` schließt sie“ (der Tag `Nr. 2 h) (2)` trägt den Ersatz; dass `close` den Vorrat schließt, prüft der Fall zusätzlich; der Tag nennt nicht mehr, als der Fall prüft). Beide Lesarten gelesen: kein Fehler |
| F-6 (Fälle ohne Tag, die ein Satz trägt) | übernommen für `ProcessDeclarations` (`SPEC-457`) und die Codes der IAM-Ports (`SPEC-302`, `SPEC-345`, `SPEC-120`, `SPEC-350`, `SPEC-368`, jeder der neun Codes in einer Zeile der Fehlercode-Tabelle seiner Festlegung geöffnet); unverändert ohne Tag: „Schemaergänzung braucht mindestens eine Tabelle“, „Outbox-Bereichsregeln“ (`submicro` steht nirgends in `spec/specification.md`), „Entwurf anderen Mandanten“ (V-5) |

## Tags gegen Wortlaut (Stichprobe)

**Gelesen: alle 84 getaggten Fälle von `src/test` der drei Module auf Tag, KDoc und Fallname, davon rund 70 mit dem
Rumpf; die Stellennummer jedes Tags habe ich in `spec/specification.md` geöffnet und den Satz gelesen.** Statt 20
zufälliger Fälle mit festem Seed habe ich alle gelesen; das schließt die 15 gezielten Fälle und alle mit mehreren Tags
ein (sieben Fälle mit zwei bis fünf Tags: `PostgresAuditLogTest` „drift“, `PostgresSchemaTest` „physische Typen“ und
„ungültige Ressourcen“, `CauseSetTest` „kanonisch“, `ErrorCodeTest` „IAM-Ports“, „SPEC-302/292/238“ und „SPEC-501“).

| Klasse (Fälle) | Festlegung (Wortlaut gelesen) | Urteil |
|---|---|---|
| `BuildNachweisTest` (2) | `SPEC-199`: „zwei jüngste JDK-LTS … Artefakte werden für die ältere JDK-Version übersetzt“; „Build und Konformitätstest laufen gegen jede“ | trägt beide |
| `AuditVerificationTest` (5) | `SPEC-222` Nr. 4 g) (`NOT_EXECUTED`: „die übrigen Felder außer `tenantId` fehlen, `findings` ist leer“), c) (Feld `unprotectedFromAuditId` fehlt, wenn das Fenster leer ist), e) und f) (zehn Codes je Schwere, Menge gleicht `FindingCode`); `SPEC-482` Nr. 5 („Ohne `RestoreNotice` fehlt das Feld“) | trägt; `Nr. 4 c)` trägt die Feldmenge, nicht das Fehlen des Felds (knapp, kein Fehler) |
| `CauseSetTest` (9) | `SPEC-402` Nr. 2 (21 Zeilen, abschließend), Nr. 3 e) (`CAUSES_MISSING`), Nr. 5 (Typ ohne `origins` oder ohne `actors` außer `DRIFT`, `OPERATION`, `unknown` nicht bildbar; Rückgabe unverändert); `SPEC-454` Nr. 11; `SPEC-451` Nr. 7; `SPEC-457` (`ProcessDeclarations { commands[] { commandType, fields[] { name, type, required } } }`) | trägt; „höchstens einmal“ ist als Ist-Satz benannt (Spezifikation nennt es nicht, durch Suche bestätigt) |
| `CommandRejectedTest` (2) | `SPEC-401` Nr. 3 e) (`CommandRejected { reasonCode, event? }`) | trägt; „Meldung ist der Code“ als Ist-Satz benannt |
| `EntryTypesTest` (5) | `SPEC-428` Nr. 6 (`restoreId` 1 bis 64 Zeichen `[A-Za-z0-9_-]`, `IllegalArgumentException`), Nr. 1 und Nr. 4 (`InitializationFailed { code, port?, … }`), `SPEC-403` Nr. 3 („Der Wert steht allein in der Antwort, nie in Log“) | trägt; die Textform der Vorschau trägt allein den Teil „Wert“, `previewDigest` ist als nicht festgelegt benannt |
| `ErrorCodeTest` (5) | alle zwölf Codes der vier Gruppen und die neun der IAM-Ports in der Tabelle ihrer Festlegung (`SPEC-358` Nr. 1, `SPEC-302`, `SPEC-292` (Tabellenzeile), `SPEC-238` Nr. 3, `SPEC-346` Nr. 3, `SPEC-501` Nr. 2/6/7 c), `SPEC-350`, `SPEC-345`, `SPEC-120`, `SPEC-368`) | trägt; Klassen-KDoc nennt die IAM-Ports nicht (V-1) |
| `PolicyQueryTypesTest` (8) | `SPEC-387` Nr. 1 (Formen `QueryDecision`, `ObjectResult`, `IdentityResult`, `Explanation`), Nr. 9 (Felder, b) Codes und `FAILED`, c) `active`, e) `path`, f) `model`) | trägt je Fall; Feldmengen gegen die Formen geprüft |
| `ProcessAdvanceTest` (3) | `SPEC-454` Nr. 1 („`delay` ist eine Dauer von mindestens 0 mit der Auflösung einer Millisekunde“) | trägt; der Ausnahmetyp ist als Ist benannt |
| `ResourceTest` (2) | `SPEC-382` Nr. 1 h) (Arten, `ALL_OF_TYPE` und `ANY_OF_TYPE` am „Typ“), `SPEC-383` (Kopf: `O`, `R(art)`, `T`) | erster Fall trägt die Arten, die Abweisung als Ist; zweiter Fall V-3 |
| `TypeDeclarationTest` (4) | `SPEC-253` Nr. 12 (Retention `RUNTIME`, Tabelle der Annotationen mit Voreinstellungen), Nr. 4 (`ServiceLoader<TypeModuleProvider>`) | trägt |
| `PostgresAuditLogTest` (6) | `SPEC-441` Nr. 7 (`append` sperrt, übergibt an `seal`, speichert den neuen Kopf; „die Speicherform wählt der Adapter“; `governance` ausdrücklich), `SPEC-123` g) (`drift { targetId, finding, count?, identityId?, … found? }`), `SPEC-123` a) (3) („Zeitpunkte … auf Millisekunden abgeschnitten“) | trägt; der Tag `Manipulationserkennung a) (3)` ist Freitext der Kennung `SPEC-123`, die Überschrift steht dort |
| `PostgresConnectionPoolTest` (11) | `SPEC-441` Nr. 2 h) (1) (Vorrat bei der Initialisierung), (2) (Prüfung vor dem Verleihen, „Fehler der Verbindung“, Höchstalter „älter als“, Frist 5 Sekunden, Rückgabe nach Commit oder Rollback), (3) („wartet höchstens …, danach `UNAVAILABLE`“) | trägt; die zwei Lesarten (Rollback und Ausnahme der Prüfung) sind als Ist benannt |
| `PostgresSchemaTest` (6) | `SPEC-256` Nr. 6, Nr. 10 b), Nr. 2 bis Nr. 4, Nr. 9, Nr. 11; `SPEC-470` Nr. 1 bis Nr. 3 (zwölf Varianten je einer Regel), Nr. 2; `SPEC-446` Nr. 2 („ohne SQL-Ausdrücke“, „eine Tabelle deklariert genau ein Modul“); `SPEC-253` Nr. 2 (ENUM-Namen `[A-Za-z][A-Za-z0-9_]*`); `SPEC-254` | trägt; der Check `ck_blf_installation_audit_singleton` steht nirgends in der Spezifikation (bestätigt) |
| `RecordErasureTest` (2 getaggt) | `SPEC-446` Nr. 3 i) („verweisende vor den Datensätzen, auf die sie verweisen“; Zyklus „Programmfehler nach h) … beim Binden“) | trägt; „`limit` unter 1“ ohne Tag (V-4) |
| `DdlFixtureTest` (7), `ArchiveSchemaFixtureTest` (2) | `SPEC-542` Anm. 10 Nr. 8 a) (Ableitung gleich Fixture byte-gleich, „ein Paar ohne Ableitung ist rot“, Kopien statt Ressourcen des Core, Ressource des Adapters) | Klassen-Tag trägt jeden Fall (alle neun Rümpfe gelesen) |

**Klassen, die ich gesucht habe, und was ich fand:** „Tag nennt mehr, als der Fall prüft“: V-3, sonst keiner.
„Fall schreibt Ist fest, wo die Spezifikation schweigt“: jeden Satz der Form „gilt so im Code“, „legt die
Spezifikation nicht fest“, „nennt sie nicht“ (rund 25 im Diff) gegen die Spezifikation gesucht; die meisten
stimmen (die Stelle fehlt, oder sie nennt die Form und nicht das Ist), einer benennt eine bestehende Stelle
nicht (V-2), die übrigen gehören zu den Lesarten der Abweichungen (V-4). „Klassen-Tag über gemischte Fälle“:
keiner. „Zweit-Tag ersetzt statt ergänzt“: keiner (kein Fall hat einen Tag verloren, den die Basis trug). „Satz
quantifiziert weiter als sein Träger“: der zweite Fall von `ResourceTest` (V-3); `ErrorCodeTest` Klassen-KDoc
sagt weniger (V-1). „Falsche Stellennummer“: keine; jede Stellennummer, die ich las, habe ich in der
Spezifikation geöffnet.

## Die Abweichungen und die zwei Fälle ohne Entscheidung (Auftragspunkt 6)

| Nr. | Fall | KDoc im Kopf | Urteil |
|---|---|---|---|
| 1 | `PostgresAuditLogTest` „Entwurf eines anderen Mandanten“ | nennt das Ist, `SPEC-441` Nr. 2 g) und „ob das Ergebnis von `seal` darunter fällt, steht offen“ | benannt, ohne Entscheidung, ohne Träger-Nummer. Wortlaut (1) „Programmfehler … `ScopeViolation`“, (2) „vor jedem Zugriff“, (3) „Mandant im Argument“ stimmt |
| 2 | `ResourceTest` | „gilt so im Code; die Spezifikation nennt sie nicht“ | Wortlaut: `SPEC-382` Nr. 1 h) nennt den Typ nicht als Pflichtfeld je Art, `SPEC-387` Nr. 9 b) (1) nennt „Fehlt `typeId` bei `OBJECT`, `NEW`, `ALL_OF_TYPE`, `ANY_OF_TYPE`“ für die Modelldatei; der Satz verneint für den API-Typ, die Lesart A (V-4) fehlt im KDoc |
| 3 | `PostgresConnectionPoolTest` Rollback und Prüfung | „zählt … als Fehler der Verbindung / als nicht bestanden; die Spezifikation nennt es nicht“ | Wortlaut (2) „die die Prüfung nicht besteht“, „Fehler der Verbindung“; beide Lesarten tragen, KDoc nennt eine (V-4) |
| 4 | `EntryTypesTest` Vorschau | „nennt den Wert nicht; dass sie auch `previewDigest` nicht nennt, legt die Spezifikation nicht fest“ | stimmt; trennt beide Teile des Falls sauber |
| 5 | `RecordErasureTest` `limit` | „legt die Spezifikation nicht fest“ | `SPEC-446` Nr. 3 i) und `SPEC-441` Nr. 4 d) nennen kein Minimum; `SPEC-236` g) verlangt es allein für den Tresor; stimmt als Aussage über den Wortlaut, Lesart A (V-4) fehlt |
| 6 | `BindTest` | „legt das Binden der einzelnen Wertarten nicht fest; die Fälle halten das Ist fest“ | `SPEC-446` Nr. 3 h) („ein Wert falschen Typs ist ein Programmfehler“) ist die Stelle der Lesart B (V-4) |
| — | `PostgresSchemaTest` „Schemaergänzung braucht mindestens eine Tabelle“ | **kein KDoc**, kein Tag | Die Spezifikation nennt `deriveExtension` nirgends (`grep` auf Schemaergänzung, `deriveExtension`: kein Treffer); `SPEC-470` Nr. 2 trägt „mindestens eine“ für die Schemadatei, und die Ergänzung ist eine `PostgresSchemaFile` desselben Formats. Beide Lesarten stehen nirgends im Kopf (V-5) |
| — | `PostgresConnectionPoolTest` Pool-Fall `Nr. 2 h) (3)`; `governance` | siehe Tabelle „Tags gegen Wortlaut“ und F-5 | gelesen: kein Fehler |

Der Wortlaut der sechs Abweichungen im Review stimmt gegen `spec/specification.md` (jede Stelle geöffnet); keine
Entscheidung steht im KDoc; keine erfundene Träger-Nummer (`slice-446`-artige Kennungen stehen nirgends in den
Testquellen).

## Ungetaggte Fälle (Auftragspunkt 7)

Gesehen und gelesen: die 56 Fälle in Dateien ohne Kennung bleiben nach §1 unberührt; ich habe von ihnen nur die
Namen gegen die Spezifikation gehalten (`AuditEventDraftTest`, `AuditIdentityChangesTest`,
`AuditSourceAndTargetChangesTest`, `RecalculationJobTest`, `CommandRecordJsonTest`, `PersistenceSettingsTest`,
`PostgresPolicyBudgetTest`, `PostgresUnitOfWorkTest`, `PostgresVaultSetupTest`) und keine Zuordnung gefunden,
die ein Rumpf klar trüge. In getaggten Dateien ohne Tag: `PostgresConnectionPoolTest` 8 Fälle (zweites `close`,
`abort`, nach `close`, Unterbrechung, Öffnen scheitert zweimal, nach dem Schließen, Ausnahme unverpackt):
`SPEC-441` Nr. 2 h) (1) bis (3) nennt keinen dieser Zweige; `CauseSetTest` „gleich sind zwei `CauseSet`“
(Gleichheit nennt `SPEC-402` Nr. 1 nicht); `EntryTypesTest` „Textform der Eingaben der Laufzeit“: **verpasste
Zuordnung der Lesart, V-2** (`SPEC-128`, letzter Satz); `SecretValueTest` 1 Fall (`jede Art traegt ihre Felder`,
Felder nennt `SPEC-095` f) im Tag der Klasse; unverändert, nicht Gegenstand); `PostgresSchemaTest` 2 Fälle
(V-5); `RecordErasureTest` 1 Fall (Abweichung 5); `BindTest` 2 Fälle (Abweichung 6, F-7).

## Was §7 tragen muss (Closure)

Die DoD verlangt je Ausnahme eine Zeile mit Datei in §7; folgende sind nach meiner Lesung zu nennen:

- Entfallene Kennung `SPEC-001` im KDoc von `BindTest` (F-7 des Reviews) und die Lesart aus Abweichung 6.
- Je Datei die Zahl der Fälle ohne Kennung: `AuditEventDraftTest` 13, `AuditIdentityChangesTest` 13,
  `AuditSourceAndTargetChangesTest` 14, `RecalculationJobTest` 2 (zusammen 42); `CommandRecordJsonTest` 2,
  `PersistenceSettingsTest` 3, `PostgresPolicyBudgetTest` 2, `PostgresUnitOfWorkTest` 4, `PostgresVaultSetupTest` 3
  (zusammen 14); und die ungetaggten Fälle in getaggten Dateien: `PostgresConnectionPoolTest` 8, `CauseSetTest` 1,
  `EntryTypesTest` 1, `PostgresSchemaTest` 2, `RecordErasureTest` 1, `BindTest` 2, `PostgresAuditLogTest` 1,
  `SecretValueTest` 1 (Stand im Kopf; die Tabelle der „erwarteten Festlegungen“ in §3 ist überholt, V-7).
- Die sechs Abweichungen mit Datei und Fall (Tabelle oben) und die Lesarten, an den Planner.

## Rückführung (`git merge-tree --write-tree HEAD main`)

Konfliktfrei: `main` steht auf `4f4dd19e7`, der Basis des Merges. Gegen `slice-420` (in der Closure, Kopf
`96e06d4ee`, noch nicht auf `main`) zeigt `git merge-tree --write-tree HEAD slice-420` **zwei Konflikte**:
`docs/developer/spec-abdeckung.md` (die Matrix, wird nie von Hand gelöst, sondern neu erzeugt) und
`docs/plan/planning/done/wave-011-testabdeckung.md`. Die 18 Stempel, die beide Zweige ändern (`test-blf-testing`,
`test-open-iam-testing`, `-access`, `-connector-keycloak`, `-identity` je `-jdk21`, `-jdk21.abdeckung`,
`-jdk25`, dazu die drei `integration-*`), „mergen“ ohne Konflikt, tragen danach aber die Seite des einen Zweigs
und sind für den vereinten Eingang ungültig (`AGENTS.md` §3.8): Die Einheiten fahren, `make gates` schreibt sie
neu, und die drei Integrationsstempel brauchen `make integration-test` mit Docker. Die 51 übrigen Stempel dieses
Slice (alle Einheiten ohne `blf-testing` im Klassenpfad) bleiben gültig. Reihenfolge, Zuschnitt und welcher
Zweig zuerst geht, entscheidet der Mensch.

## Befunde

| ID | Kategorie | Befund | Pfad | Klasse |
|---|---|---|---|---|
| V-1 | LOW | Das Klassen-KDoc von `ErrorCodeTest` nennt die Codes der Verweisfunktionen, der führenden Quelle, des Mandantenkontexts, der Gleichheitsauswahl und der Zuordnung, nicht die neun der IAM-Ports, die der erste Fall `die Codes der IAM-Ports sind in der Menge und tragen ihren Namen` mit fünf Tags trägt und die der Fall mit seinen fünf Tags trägt. | `ErrorCodeTest.kt`, Klassen-KDoc | Kommentar sagt weniger als die Stelle trägt (wie F-4 des Reviews) |
| V-2 | LOW | `EntryTypesTest`, Fall `die Textform der Eingaben der Laufzeit nennt keinen Wert` (ohne Tag): das KDoc sagt „Die Textform dieser Typen legt die Spezifikation nicht fest“. `SPEC-128` (letzter Satz) legt fest: „Logeinträge, Spans und Fehlerantworten tragen keine Attributwerte (nur Kennungen)“; ob `toString` ein Weg ins Log ist, ist dieselbe Lesart wie Abweichung 4 für die Vorschau. Das KDoc benennt die Stelle nicht, wo der Fall des Nachbarn (Vorschau) `SPEC-403` Nr. 3 trägt. | `EntryTypesTest.kt`, KDoc „Die Textform dieser Typen legt die Spezifikation nicht fest …“ | Ist ohne Spec behauptet, wo eine Stelle besteht (Klasse F-1 bis F-3 des Reviews, einmal noch gefunden) |
| V-3 | LOW | `ResourceTest`, Fall `TENANT und RECORD fuehren keinen Typ`: Tag `SPEC-383` (Aktionen, abschließende Tabelle), KDoc „… gilt so im Code; die Spezifikation nennt es nicht“. Der Kopf von `SPEC-383` ordnet `T` und `R(art)` den Arten `TENANT` und `RECORD` zu, nicht, dass sie keinen Typ führen. Unter Lesart B der Abweichung 2 trägt der Tag den Fall nicht; die Matrix zählt `SPEC-383` als nachgewiesen. Tag und KDoc widersprechen sich in der einen Lesart. | `ResourceTest.kt`, Fall und KDoc | Tag nennt mehr, als der Fall prüft |
| V-4 | INFO | Die KDocs zu den Abweichungen 2, 3, 5 und 6 (`ResourceTest`, `PostgresConnectionPoolTest` Rollback und Prüfung, `RecordErasureTest` `limit`, `BindTest`) nennen die Spezifikation als schweigend; die Lesart A des Reviews (`SPEC-387` Nr. 9 b) (1), `SPEC-441` Nr. 2 h) (2), `SPEC-441` Nr. 4 d) mit `SPEC-236` g), `SPEC-446` Nr. 3 h)) steht nicht im Kopf, allein Abweichung 1 nennt „steht offen“. Das ist die Form, die das Review für die Zeit bis zur Entscheidung verlangt („das KDoc nennt bis dahin das Ist“); nach der Entscheidung des Planners ziehen die KDocs nach. | die vier Dateien | Lesart nicht im KDoc benannt |
| V-5 | INFO | `PostgresSchemaTest`, Fall `Eine Schemaergänzung braucht mindestens eine Tabelle`: weder KDoc noch Tag; die Zuordnung zu `SPEC-470` Nr. 2 („`tables` … mindestens eine“) ist eine Lesart (die Ergänzung ist eine Schemadatei desselben Formats), für `deriveExtension` schweigt die Spezifikation (durchsucht). §7 nennt den Fall mit beiden Lesarten, der Planner entscheidet. | `PostgresSchemaTest.kt` | Fall ohne Tag, den ein Satz tragen kann |
| V-6 | INFO | Zwei `@spec`-Zeilen derselben Kennung in einem KDoc (`ErrorCodeTest` `SPEC-501` Nr. 2, Nr. 6, Nr. 7 c); `AuditVerificationTest` `SPEC-222` Nr. 4 und Nr. 4 c)) zählen als eine; die Fallliste zeigt allein den Freitext der ersten Zeile (`Nr. 2`, `Nr. 4`). Die Matrix zählt richtig, die Nummern dahinter sind in `faelle.tsv` nicht lesbar. Kein Fehler, eine Eigenschaft des Werkzeugs. | `faelle.tsv` | — |
| V-7 | INFO | Die Spalte „erwartete Festlegungen“ der Tabelle in §3 ist nach der Nacharbeit überholt: `CauseSetTest` „6 Fälle, 4 ohne Tag“ (Kopf: 9 getaggt, 1 ohne), `ErrorCodeTest` „4 Fälle, 3 ohne“ (Kopf: 5, 2 ohne), `PostgresSchemaTest` stimmt, `AuditVerificationTest` trägt jetzt `Nr. 4 c)` zusätzlich. §7 nennt den Ist-Stand; der Plan nennt ihn als „Stand nach dem Umformen“ und sagt, die Messung gelte. | Plan §3 | Plan weicht vom Ist ab |
| V-8 | INFO | Die Commit-Nachricht von `4e863cf87` nennt die Herkunft der drei Integrationsstempel nicht (die von `e66f624cb` sagt „Aus make integration-test“). Der Hash jedes Stempels gleicht dem neu gebildeten (`stempel.sh integration-hash`), und die Änderungszeiten der Stempel (19:06:00, 19:07:48, 19:08:35) liegen in der Folge dreier Läufe; ob Docker lief, kann ich ohne Docker nicht beobachten. Die Stichprobe von `make integration-test` und der Lauf der Closure prüfen sie. | `stempel/integration-*` | Herkunft nicht belegt, Hash gültig |
| V-9 | INFO | Rückführung gegen `slice-420`: zwei Konflikte (Matrix, Wellenplan) und 18 ungültige Stempel nach dem Merge (siehe oben). | — | — |
| V-10 | INFO | Offen für die Closure, nicht am Code: §7 (Notiz, Lerneintrag, Ausnahmen mit Datei, `SPEC-001`, Zahlen), Beobachtungs-Register, Ausgang der drei Risiken, Wellen-Closure. | Plan §7 | — |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 7 |

**Befund-Klassen dieses Laufs:** Kommentar sagt weniger als die Stelle trägt · Ist ohne Spec behauptet, wo eine
Stelle besteht · Tag nennt mehr, als der Fall prüft · Lesart nicht im KDoc benannt · Fall ohne Tag, den ein Satz
tragen kann · Plan weicht vom Ist ab.

**Gleiche Klasse wie in der Vorrunde:** „Ist ohne Spec behauptet, wo eine Stelle besteht“ stand schon im Review
(F-1 bis F-3 dieses Slice, F-1 von slice-418). Die Vollständigkeit ist hier die Liste der rund 25 Sätze („gilt
so im Code“, „legt die Spezifikation nicht fest“, „nennt sie nicht“), die ich gegen die Spezifikation gesucht
habe: V-2 ist der eine Satz, der noch eine Stelle hat (`SPEC-128`); V-4 sind die vier, deren Lesart der Planner
entscheidet. Mit V-2 ist die Klasse in diesen drei Modulen abgedeckt.

## Verdikt

**Konform mit Auflagen.** Der Diff ist, was der Plan sagt: nur Kommentare und Tags in den drei Modulen, die
Matrix und 69 Stempel, Plan und Review; alle 17 Quelldateien sind ohne Kommentare gleich (mit Gegenprobe); `make
umzugsbilanz`, `make stempel-check`, `make solid-check` und `make spec-abdeckung` sind grün, die Matrix ist
byte-gleich, die Stempel im Kopf sind gültig und `make integration-test` ist nicht nötig. Kein HIGH und kein
MEDIUM; keine Tag-Stelle ist falsch nummeriert.

**Auflagen vor der Closure (Regel des Nutzers ab 2026-12-13; der Implementer schließt, kein Planner-Urteil nötig):**

1. V-1: das Klassen-KDoc von `ErrorCodeTest` um die Codes der IAM-Ports ergänzen.
2. V-2: das KDoc des Falls in `EntryTypesTest` auf die Stelle bringen (`SPEC-128` nennen und die Lesart
   benennen, wie das KDoc der Vorschau), ohne zu entscheiden.
3. V-3: Tag und KDoc von `ResourceTest` `TENANT und RECORD fuehren keinen Typ` in Übereinstimmung bringen; ob der Tag
   bleibt oder fällt, gehört zu Abweichung 2 und damit zum Planner. Bis zur Entscheidung genügt, dass das KDoc nennt,
   welchen Satz von `SPEC-383` der Tag meint (der Kopf mit `T` und `R(art)`).

Jede Änderung der Kommentare ändert den Eingang aller 44 Test-Einheiten und der drei Integrationsstempel; die
Closure fährt `make gates` ohnehin, danach `make stempel-check` und für die Integrationsstempel `make
integration-test` mit Docker. Die Matrix ändert sich nur, wenn ein Tag fällt oder hinzukommt (`make
spec-abdeckung`, nicht von Hand).

**Träger für den Planner** (keine Auflage): Abweichungen 1 bis 6 mit ihren Lesarten, V-5, F-6 des Reviews (Fälle ohne
Tag in getaggten Dateien); die Reihenfolge gegen slice-420 (V-9).
