# Verifikations-Report: slice-418 — 2026-12-13

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-13-slice-418-review.md`). Es folgt keine weitere Nachschau; dies ist die letzte Prüfung vor der Closure.

**Gegenstand:** slice-418, Zweig `slice-418`, Kopf `5d6812826`, Basis `f879e1d0d` (Anspruchs-Commit). `main` steht auf
`3715130c8` (zwei Commits nach der Basis, beide ändern allein `.claude/commands/implement-slice.md`).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingang:** DoD-Bestätigung und Sensor-Belege des Implementers (laut Auftrag), Plan, Review mit der Nacharbeit zu F-1,
F-3, F-4, F-5 und F-9. Die Belege habe ich nicht übernommen, sondern die Läufe unten selbst gefahren. Kein `make gates`,
kein E2E-Target, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

---

## Läufe (selbst gefahren, in einem Wegwerf-Arbeitsbaum auf `5d6812826`, unter `systemd-run --scope` mit `MemoryMax`
und `timeout`; je ein schwerer Lauf, vor jedem `free -g` und `pgrep -ax make`; ein fremdes `make` lief jeweils bis zum
Ende abgewartet, danach keines mehr bei meinem Start eines Gradle-Laufs)

| Lauf | Ergebnis |
|---|---|
| Quellen ohne Kommentare und Leerraum, Basis gegen Kopf (eigenes Wegwerfskript: Zeichenketten, Raw-Strings, Zeichenliterale, geschachtelte Blockkommentare; Selbstprobe: gleich bei verschobenem Kommentar, ungleich bei geändertem Literal) | alle 23 geänderten Quelldateien `SAME`; `git diff --name-status`: 39 mal `M`, einmal `A` (der Review-Report), keine Datei hinzugefügt, gelöscht oder umbenannt |
| `make umzugsbilanz` | PASS; Referenz `main`, Basis `f879e1d0d`; Fälle der Basis 2309, des Arbeitsbaums 2309; bilanzpflichtig 0, Befunde 0 |
| `make spec-abdeckung` (fährt `make test`, 8G, 112 s) | Exit 0; 790 Fälle mit Kennung, 593 Festlegungen ohne Nachweis, 0 Befunde; ein Hinweis (Verbraucher-Projekt `verbraucher`, ohne Bezug zu diesem Slice); `git status` danach leer, die Matrix ist byte-gleich zum Commit |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 stempelbaren Einheiten übernommen, die Stichprobe fuhr `test-blf-testing-jdk25` und `test-open-iam-api-jdk25`; keine Integrations- oder Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| `make solid-check` | Exit 0, 0 `FAIL`; der eine Befund (`SOLID-ZEIT-01`, `TenantModelPolicyTest`) ist `PASS` einer Ausnahme und liegt nicht im Diff |
| `make docs-check-host` (mit diesem Report, vor dem Commit) | Exit 0, 0 Befunde |
| `git merge-tree --write-tree HEAD main` | konfliktfrei (siehe „Rückführung“) |

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Umformen: keine Kennung allein im Kommentar, wo der Fall sie prüft; jede Ausnahme mit Datei in §7 | **offen** | Nur Kommentare (23 von 23 Dateien gleich); außer den Fallnamen steht keine Kennung mehr außerhalb einer `@spec`-Zeile (`git grep` über alle vier Testquellsätze); 159 von 257 Fällen tragen einen Tag. Offen aus zwei Gründen: §7 trägt noch die Vorlage (keine Ausnahme steht dort), und acht Fälle in `FreigabenachweisTest` verloren die Kennung ihres Klassenkommentars ohne Tag und ohne Ausnahme (V-1) |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit, nach dem letzten Merge von `main` erzeugt | erfüllt | Exit 0, 0 Befunde, Matrix byte-gleich. `main` hat sich seit der Basis nur in `.claude/commands/` bewegt; ein späterer Merge von slice-420 macht die Matrix veraltet (V-7) |
| 3 | `make gates` grün; Stempel committet; `make stempel-check` ohne Einheit ohne Stempel; `make umzugsbilanz` ohne Wegfall | teilweise belegt | `make stempel-check` Exit 0 und `make umzugsbilanz` 0 Befunde (beides selbst). `make gates` nicht gefahren (Auftrag, Closure-Lauf); das Protokoll des Implementers endet mit `exit 0` und `stempel-check: Selbstprobe und Stempel gueltig` (gelesen, nicht nachgefahren) |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-13-slice-418-review.md`; F-1, F-3, F-4, F-5, F-9 sind im Kopf behoben (Prüfung unten) |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | Der Diff ändert nur Testkommentare, die Matrix, Stempel und den Review-Report |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 7 | Beobachtungs-Register fortgeschrieben, §7 nennt Beleg oder Ausgang | offen (Closure) | nichts im Diff unter `docs/plan/planning/observations/` |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten „Risiken aus §6“ |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Slice-Laufs |

**Prüfung der DoD gegen „Ausdrücklich NICHT“ (§1) und die Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1
ausschließt. Punkt 1 verlangt keine Zuordnung für Fälle ohne Kennung im Kommentar (dritter Ausschluss: die Ausnahmen
nur zu nennen); Punkt 2 und 3 verlangen keinen strengen Modus und keine Formprüfung in `make gates` (vierter
Ausschluss); kein Fall wurde umbenannt (fünfter Ausschluss, belegt durch `make umzugsbilanz` und den Vergleich ohne
Kommentare); kein Modul außerhalb der vier und kein Quellsatz `integration` oder `durchstich` berührt (sechster
Ausschluss). Die DoD-Zeile 1 kennt nur zwei Ausnahme-Klassen („Kennung ohne Prüfung“, „Fall ohne Kennung“); zwei
Gruppen fallen in keine (V-1 und V-5) — das ist eine Lücke an der DoD, nicht am Code.

**Risiken aus §6** (Ausgang vorgeschlagen, setzt die Closure): (1) Klassen-Tag über Fälle mit verschiedenen
Festlegungen: eingetreten in kleinem Umfang, nicht in der Form des Risikos (ein Tag meldet einen Nachweis, den ein Fall
nicht trägt): `TypeRegistryInvalidTest` trägt den Klassen-Tag `SPEC-253 Nr. 4 f)` auch über den Fall „kleinster
Feldpfad“, den die Festlegung nicht nennt, und `SnapshotComparatorTest` den Tag `SPEC-255 Nr. 3` auch über die Hälfte
„ohne version“ (V-2, V-3); alle übrigen Klassen-Fälle tragen. (2) Eingang vieler Einheiten: eingetreten, zehn von 48
Test-Einheiten geändert (siehe „Kosten“). (3) Matrix nach Merge veraltet: für den Merge gegen `main` entfallen, gegen
slice-420 eintretend (V-7).

---

## Nur Kommentare (Plan §1, erster Ausschluss; ADR-0111 Nr. 5)

Verglichen: je Datei der Quelltext ohne Zeilen- und Blockkommentare und ohne Leerraum außerhalb von Literalen,
`f879e1d0d` gegen `5d6812826`. Ergebnis: 23 von 23 gleich (`blf-catalog` 17 Dateien, `blf-process` 3, `blf-security` 3;
`blf-rules` ist nicht im Diff). Damit ist kein Fall umbenannt, keine Assertion, Annotation oder Literal geändert.
Dateien des Diffs außerhalb von `src/test`, `stempel/` und `docs/`: keine; nichts unter `spec/`, `harness/`,
`tools/repo/solid/`, kein Hauptcode, kein `.java`. Kein neues `@Suppress`/`@SuppressWarnings`; keine `slice-`, `ADR-`
oder Befund-Kennung in den neuen Testkommentaren.

## Zahlen des Plans (Messung am Basis-Stand, `git ls-tree` und Zählung der `@Test`)

22 Testdateien mit Fällen und 257 Fälle: `blf-catalog` 12 Dateien mit 163 Fällen, `blf-process` 3 mit 22,
`blf-rules` 1 mit 18, `blf-security` 6 mit 54. Ohne Kennung im Kommentar der Basis: `RulePackageCatalogTest` (13),
`ProcessWorkerTest` (2), `RuleCheckerTest` (18), `AuditCheckpointSignaturesTest` (2), `CommandLedgerTest` (2) und
`PseudonymEqualityFormsTest` (7) — eine Datei mit 13 im Katalog, eine mit 2 in `blf-process`, eine mit 18 in
`blf-rules`, drei mit 11 in `blf-security`. Die Zahlen in §1 stimmen. Die acht Hilfsdateien ohne Fall (zwei `.java`,
`CatalogFixture`, `Immutability`, `OrderDeclarations`, `RegistryProbe`, `Events` und die Deklarationsdateien) liegen im
Gegenstand; keine trägt nach dem Lauf eine Kennung außerhalb eines Tags.

Am Kopf: 159 Fälle mit Tag (132 am Fall, 27 über zwei Klassen-Tags), 98 ohne. Die Fallliste von `make spec-abdeckung`
führt dieselben 159 verschiedenen Fälle, alle `PASS`, alle Art `Unit`. Gegenüber dem Review (157) kommen zwei hinzu: der
Fall zur Kennungsform in `SchemaQueryTest` und der Teilausschnitt in `TypeMarkingsTest`.

## Kosten der Stempel (ADR-0111, Plan §3)

Der Diff ändert 15 Stempeldateien: je Familie `test-blf-catalog`, `-process`, `-security`, `-testing` und
`test-referenzanwendung` in `-jdk21`, `-jdk21.abdeckung` (bei `-testing` mit mehr Zeilen) und `-jdk25`; das sind zehn
Test-Einheiten von 48, `blf-rules` und alle Integrations- und Generator-Stempel bleiben unverändert. Herkunft aus
den Protokollen des Implementers: im ersten Lauf `gelaufen` für `blf-catalog`, `blf-process`, `blf-security`,
`blf-testing` und `referenzanwendung`, je `jdk21` und `jdk25`; `blf-rules` `uebernommen`; im Lauf nach der Nacharbeit
`gelaufen` für `blf-catalog`, `blf-process`, `blf-testing`, `referenzanwendung` (Kommentare in diesen Einheiten
änderten sich oder ihr Eingang), `blf-security` und `blf-rules` `uebernommen`. Das stimmt mit der Angabe des Auftrags.
Im Wegwerf-Arbeitsbaum sind alle zehn Stempel dieser Einheiten gegen den Eingang gültig übernommen (46 von 48 Einheiten
übernommen, zwei als Stichprobe gefahren). Der erwartete Fall des Plans („Hülle einer Integrationseinheit schließt das
Modul ein, ihr Stempel wird ungültig“) ist nicht eingetreten: `make stempel-check` nennt keine Einheit.
`make integration-test` ist nicht Teil dieser Verifikation (Docker, Auftrag).

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

`git diff --name-only f879e1d0d 5d6812826` nennt allein `blf/core/*/src/test`, `stempel/` und `docs/`. Nichts unter
`referenzanwendung/` außer dem Stempel, kein Skript, Rahmen, Compose, keine Schwelle. Bestätigt: kein Auslöser, kein
E2E-Lauf nötig.

## Nacharbeit der Review-Befunde (geprüft im Kopf)

| Befund | Stand im Kopf |
|---|---|
| F-1 (vier KDocs in `SchemaQueryTest`) | behoben. Die vier „gilt so im Code; Nr. 5 nennt allein …“ sind durch Sätze nach Wortlaut ersetzt und tragen `SPEC-383`, `SPEC-300 Nr. 3 e)`, `SPEC-120`, `SPEC-300 Nr. 3`, `SPEC-042 h)`, `SPEC-441 Nr. 2 e)` und `SPEC-445`. Gegen die Festlegung gelesen: „sperren den Mandantensatz geteilt“ (`SPEC-300` Nr. 3 e), `LockMode.SHARED` im Rumpf), „NOT_INITIALIZED vor jeder anderen Prüfung“ (`SPEC-120`-Zeile), „fehlender Mandant ergibt `TENANT_CONTEXT_MISSING`“ (`SPEC-300` Nr. 3 a), `SPEC-042` c)), „höchstens 5 Ausführungen, bei `UNAVAILABLE` und `OUTCOME_UNKNOWN` eine“ (`SPEC-441` Nr. 2 e), `SPEC-445`; Rumpf prüft 5, 5, 1, 1). Die offene Lesart zu `TENANT_UNKNOWN` für eine Kennung ohne gültige Form steht im KDoc des Falls, ohne Entscheidung (Abweichung 1). Der Kommentar stimmt jetzt mit der Rangquelle überein |
| F-3 (`SPEC-440 Nr. 6 i)`) | behoben. Der Fall „Löschdeklarationen …“ und der Fall „ein veröffentlichter Teilausschnitt …“ tragen `SPEC-440 Nr. 6 i)`; der erste trägt `SPEC-253 Nr. 12 d)` nicht mehr, obwohl sein Rumpf auch `participantRequired` und `removedWithTarget` prüft, die `SPEC-440` Nr. 6 i) selbst als „die Markierung“ nennt — kein Verlust |
| F-4 (Klassen-KDoc `ProcessKernelTest`) | behoben: „Prozesskern mit Datensätzen im Speicher: Anlage, Übernahme mit Lease, Schritte, Wiederholung und Abweisung“; der Tag `SPEC-454 Nr. 3 c) und Nr. 11` sitzt allein am Fencing-Fall |
| F-5 (zweites Provider-KDoc `TypeRegistryTest`) | behoben: „Der Fehlercode eines Providers, dessen Typliste sich nicht lesen lässt, gilt so im Code; die Spezifikation nennt den Fehler der Deklaration“ |
| F-9 (zwei KDocs „Mit AGENTS.md §3.9“) | behoben: „Nach AGENTS.md §3.9 ist `y` … kleiner als p“ und „Nach AGENTS.md §3.9 gilt für EC … Die Koordinaten …“ |

## Tags gegen Wortlaut (Stichprobe)

**Gelesen: 36 Fälle** und die zwei Klassen-Tags, davon **31 ohne Vorbehalt tragend, 5 mit Vorbehalt, 0 nicht
tragend**. Die fünf: „P-256-Koordinate ab p“ und „Snapshots stehen aufsteigend nach typeId“ (knapp), die zwei
Provider-Fälle in `TypeRegistryTest` und „ohne Mandant oder mit ungültiger Kennung“ in `SchemaQueryTest` (Ist ohne
Festlegung bzw. offene Lesart, im KDoc genannt). Gewählt nach `random.seed(418)` über die 159 getaggten Fälle: 20
zufällig; dazu 16 gezielt: die Nacharbeit-Fälle in `SchemaQueryTest` (fünf), `TypeMarkingsTest` (zwei),
`ProcessKernelTest` (einer), `TypeRegistryTest` (die zwei Provider-Fälle), `TenantAllowlistTest` (die zwei
§3.9-Fälle) und die Fälle mit `SEC-06` und `SEC-41` (vier; `SEC-52` war ein Zufallstreffer). Dazu je Datei mit mehreren
Tags mindestens ein Fall (`UebernommeneAllowlistTest`, `FreigabenachweisTest`, `EventTriggerTest`,
`TypeRegistryBoundariesTest`, `OperatorBindingValidationTest`, `TenantAllowlistTest`). Die Stellennummer jedes
gelesenen Tags habe ich in `spec/specification.md` geöffnet: `SPEC-255` Nr. 1, 2, 3, 5; `SPEC-253` Nr. 2, 3, 4 f),
4 g), 12 b), 12 d); `SPEC-336` Nr. 1 bis 5; `SPEC-041` b) bis i); `SPEC-300` Nr. 3 a) bis e); `SPEC-042` c), h);
`SPEC-120`; `SPEC-383`; `SPEC-441` Nr. 2 e); `SPEC-445`; `SPEC-440` Nr. 6 h), i); `SPEC-454` Nr. 3 c), Nr. 11;
`SPEC-465` Nr. 4; `SPEC-357` Nr. 2, 7 a); `SPEC-506` Nr. 1; `SPEC-268`; und die Katalogzeilen `SEC-06`, `SEC-41`,
`SEC-52` (alle drei als erste Spalte einer nicht eingerückten Tabelle). Bei allen Tags sind Nummer und Unterpunkt
vorhanden und tragen den genannten Gegenstand; eine falsche Stellennummer fand ich nicht. Rümpfe gelesen bei 24 der
36 Fälle (alle Rümpfe von `SchemaQueryTest`, `TypeMarkingsTest`, `TypeRegistryTest`, `TypeRegistryBoundariesTest`,
`TypeRegistryInvalidTest`, `SnapshotFormTest` und `EventTriggerTest`, `ProcessKernelTest` Fencing, sieben in
`FreigabenachweisTest` mit den vier `SEC`-Fällen, einer in `UebernommeneAllowlistTest`); die übrigen nach KDoc, Name
und Wortlaut der Festlegung, bei `TenantAllowlistTest` und `OperatorBinding*` ohne Rumpf, bei den Klassen-Tags
`SnapshotComparatorTest` alle 17 Namen und zwei Rümpfe.

| Klasse | Fälle | Festlegung (Wortlaut gelesen) | Urteil |
|---|---|---|---|
| `SchemaQueryTest` | alle zwölf, davon fünf nach Nacharbeit | `SPEC-255` Nr. 5 (Operationen, `schema.read`, Fehlerliste), `SPEC-383` (`schema.read`, Geltung `T`), `SPEC-300` Nr. 3 a), b), e), `SPEC-120` (`NOT_INITIALIZED` „vor jeder anderen Prüfung“), `SPEC-042` c), h), `SPEC-441` Nr. 2 e) | trägt; Rest „maxAttempts unter 1“ ohne Tag zu Recht (Programmfehler, keine Festlegung) |
| `TypeMarkingsTest` | sieben | `SPEC-253` Nr. 12 d) (Kennzeichnungen, Aufzählung der Gesetzten), `SPEC-440` Nr. 6 i) (`deletionDeclarations`, „unbekannter Typ oder fehlende vollständige Sicht → `null`“) | trägt, 7 |
| `TypeRegistryTest` | elf | `SPEC-255` Nr. 1 und 2, `SPEC-254`, `SPEC-253` Nr. 2, 3, 4 f); `SPEC-002` | trägt, 9; die beiden Provider-Fälle schreiben das Ist fest und sagen es im KDoc (V-2); „Snapshots stehen aufsteigend nach typeId“ trägt `SPEC-255` Nr. 2 für die Version; die Sortierung nennt nur Nr. 5 für `listTypes` (knapp) |
| `TypeRegistryBoundariesTest` | acht | `SPEC-253` Nr. 2, 3, 12 b), 4 f), 4 g); `SPEC-262` (`IDENTIFIER_MAX_LENGTH` 40) | trägt, 5; „zwei Konstruktoren“, „der Fehler einer Klasse steht allein“, „vertauschte Parameter“ und „Provider-Klassen nicht ladbar“ schreiben Ist fest (V-2) |
| `TypeRegistryInvalidTest` (Klassen-Tag `SPEC-253 Nr. 4 f)`, zehn Fälle) | alle zehn Rümpfe | `SPEC-253` Nr. 4 f) („Fehler der Deklaration … `TYPE_REGISTRATION_INVALID` und Feldpfad ohne Wert … scheitert als Ganzes“) | trägt, 9; „mehrere Fehler melden den kleinsten Feldpfad“ ist Ist ohne Festlegung (V-2) |
| `SnapshotComparatorTest` (Klassen-Tag `SPEC-255 Nr. 3`, 17 Fälle) | alle 17 Namen, zwei Rümpfe | `SPEC-255` Nr. 3 und 3 a) bis d) | trägt, 16; „gleiche version … ohne version zählt der Inhalt“: zweite Hälfte Ist (V-3) |
| `SnapshotFormTest` | alle elf | `SPEC-255` Nr. 1 und 2, `SPEC-253` Nr. 4 d) | trägt, 10; „derive kopiert die enumValues“ ohne Tag zu Recht |
| `TenantAllowlistTest` | 31, KDoc und Name | `SPEC-336` Nr. 1 bis 5, `SPEC-463` Nr. 6 c), `SPEC-302`, `SPEC-441` Nr. 2 e), `SPEC-041` d) | trägt, 31; „P-256-Koordinate ab p“ trägt über „Wert gleicht dem erneut kodierten dekodierten Wert“ (`SPEC-463` Nr. 6 c)) und die Hard Rule, nicht über einen Satz zu P-256, knapp |
| `UebernommeneAllowlistTest` | sieben, ein Rumpf | `SPEC-336` Nr. 4 und 5, `SPEC-041` d), e), `SPEC-185` Anm. 2, [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | trägt, 7 |
| `FreigabenachweisTest` | 31; 22 getaggt, sieben Rümpfe gelesen | `SPEC-041` b) bis i), `SEC-06`, `SEC-41`, `SEC-52` | trägt, 22; neun Fälle ohne Tag (V-1) |
| `ProcessKernelTest` (der getaggte Fall), `EventTriggerTest` | 16 bzw. vier | `SPEC-454` Nr. 3 c) und Nr. 11 („nur mit gültiger Lease“, `leaseVersion` als Fencing); `SPEC-465` Nr. 4 und `SPEC-440` Nr. 6 h) | trägt, 1 und 3 |
| `OperatorBindingValidationTest`, `OperatorBindingCodecTest` | 12 und drei | `SPEC-357` Nr. 1, 2, 7 a); `SPEC-506` Nr. 1; `SPEC-095` f) | trägt, 15 (nach KDoc und Name) |
| `SecurityTest` | der eine getaggte Fall | `SPEC-268` („Millisekunden“ im Audit-Ereignis) | trägt |

**Klassen, die ich gezielt gesucht habe:** „Tag nennt Festlegung, die der Fall nicht prüft“ — kein Treffer in der
Stichprobe. „Fall schreibt Ist fest, wo die Spec schweigt“ — sieben Fälle der Abweichungsliste des Reviews (V-2) und ein
weiterer in `SnapshotComparatorTest` (V-3). „Klassen-Tag über gemischte Fälle“ — die zwei Klassen-Tags tragen bis auf
je einen Fall (V-2, V-3). „Satz quantifiziert weiter als sein Träger“ — kein Treffer. „Falsche Stellennummer“ — kein
Treffer.

## Abweichungen und Lesarten (Review F-2 und Abweichung 1)

**Abweichung 1** (`SPEC-300` Nr. 3 b), Kennung ohne gültige Form): Der Wortlaut im Review stimmt („Der Mandantensatz
wird in der Transaktion des Aufrufs gelesen. Ein unbekannter oder gelöschter Mandant ergibt `TENANT_UNKNOWN`“), und
der Fall erwartet `TENANT_UNKNOWN` bei null Ausführungen für `a b` und die leere Kennung. Beide Lesarten (A: eine
Kennung ohne gültige Form ist unbekannt, ohne den Satz zu lesen; B: auch sie wird gelesen) sind mit dem Wortlaut
vereinbar, keine ist ausgeschlossen. Das KDoc nennt die offene Lesart („Nr. 3 b) nennt allein den unbekannten
Mandanten, dessen Satz in der Transaktion gelesen wird, und lässt offen, ob dies für eine solche Kennung gilt“) und
entscheidet nicht. Der Tag `SPEC-300 Nr. 3` zählt den Fall für die ganze Nr. 3; die Matrix sagt nicht, dass sein
Teil `TENANT_UNKNOWN` Ist ist (Grenze 1 von
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)).

**Die Fälle aus F-2:** Der Review nennt „neun Fälle“, seine Aufzählung führt sieben: `TypeRegistryTest` zwei,
`TypeRegistryBoundariesTest` vier („kein eindeutiger Konstruktor“, „Provider-Klassen nicht ladbar“, „der Fehler einer
Klasse steht allein“, „vertauschte Parameter“), `TypeRegistryInvalidTest` einen („kleinster Feldpfad“). Fünf davon
sagen das Ist im KDoc („gilt so im Code; die Spezifikation nennt …“), ohne Nummer eines Trägers; zwei tragen kein KDoc
(V-2). Die Nacharbeit hat F-2 nicht angefasst; der Review stellte es zurück, bis der Planner die Träger anlegt.

---

## Rückführung von `main` (`git merge-tree --write-tree HEAD main`)

Gegen `main` (`3715130c8`): konfliktfrei. `main` hat seit der Basis allein `.claude/commands/implement-slice.md`
geändert, kein Eingang einer Test-Einheit und keine Matrixzeile; die Stempel dieses Zweigs bleiben nach dem Merge
gültig, die Matrix bleibt byte-gleich zu dem, was `make spec-abdeckung` auf dem Merge-Stand erzeugt (nicht
gefahren). Die Plan-Datei dieses Slice liegt in beiden Ständen gleich (der Diff ändert sie nicht).

Erwartete Konflikte **nach** dem Merge von slice-420 (Zweig `slice-420`, Basis `fbd559d84`), simuliert mit
`git merge-tree --write-tree --name-only HEAD slice-420`: Inhaltskonflikt in `docs/developer/spec-abdeckung.md` (beide
Seiten schreiben die Matrix; wird neu erzeugt, nie von Hand). Beide Zweige ändern `stempel/test-blf-testing-jdk21`,
`….abdeckung` und `…-jdk25`; `git merge-tree` mischt sie ohne Konflikt, der Merge-Treiber behält die eigene Seite,
und die Stempel sind danach ungültig, weil beide Zweige den Eingang von `blf-testing` ändern (Kommentare in
`blf/testing/`) und die Hülle von `test-referenzanwendung` und die der Einheiten, die `blf-testing` im Klassenpfad
nennen, mit. Sie schreibt `make test` neu. Aus diesem Slice ebenso ungültig, sobald slice-420 hineinwirkt:
`test-blf-testing-*` und `test-referenzanwendung-*`; ob `test-blf-catalog`, `-process`, `-security` betroffen sind,
hängt vom Klassenpfad ab (dort steht `blf-testing` als Testabhängigkeit) und ist nicht gerechnet. Die Wellen-Pläne
(`wave-011-testabdeckung.md`) ändert dieser Slice nicht; kein Konflikt dort.

---

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Acht Fälle in `FreigabenachweisTest` verloren mit der Kennung des Klassenkommentars („Freigabenachweis nach SPEC-041 a) bis e) … Fälle aus SEC-06, SEC-41, SEC-52“) jeden Nachweis, ohne dass der Tag sie trägt oder eine Ausnahme sie führt: „kanonisch kodierte Unterschriften und Schlüssel … werden entgegengenommen, aktiviert …“, „bei der Entgegennahme / bei der Aktivierung / beim Laden gilt eine nicht kanonisch kodierte Unterschrift bzw. ein nicht kanonisch kodierter öffentlicher Schlüssel als ungültig“ (je Rolle und Abweichung) und „dieselbe Unterschrift in anderer Kodierung wird nicht als neue Unterschrift festgehalten“. Die Rümpfe erwarten `RULE_PACKAGE_INTEGRITY_FAILED` bei ungültiger Unterschrift bzw. ungültigem Schlüssel (`SPEC-041` e): „eine ungültige Unterschrift und ein Schlüssel, der nicht zur Allowlist gehört … sind `RULE_PACKAGE_INTEGRITY_FAILED`“) und prüfen die Form nach `SPEC-463` Nr. 6 c) („Eine `signature` in anderer Form ist eine ungültige Unterschrift; für `publicKey` gilt `SPEC-336` Nr. 1“). Der Review führt sie als F-7 (INFO, „Fall ohne Tag, den ein Satz trägt“, ausgeschlossen durch §1 dritter Punkt); §1 schließt Fälle aus, „deren Kommentar keine Kennung nennt“ — der Klassenkommentar der Basis nannte `SPEC-041`. Der neunte Fall der Review-Liste („eine INSTALLATION_ID ausserhalb der Form“) steht ohne Kennung in der Basis und gehört nicht hierher. Ob die acht Fälle `SPEC-041 d) und e)` und `SPEC-463 Nr. 6 c)` tragen oder als Ausnahme in §7 stehen, setzt der Implementer vor der Closure um (kein Spec-Urteil, kein Folge-Slice; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5, Regel des Nutzers ab 2026-12-13) | Plan §1 dritter Ausschluss und §2 Punkt 1; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5; Review F-7 | `FreigabenachweisTest.kt` · die acht Fälle zur kanonischen Kodierung (Namen oben) | ja — `git diff f879e1d0d 5d6812826` auf den Klassenkommentar, `git grep -n "@spec"` an den acht Fällen ist leer | DoD-Zusage ohne Träger (Kennung entfällt ohne Tag und ohne Ausnahme) |
| V-2 | LOW | Sieben Fälle schreiben das Ist fest, wo die Festlegung schweigt, und der Tag zählt sie trotzdem für die Festlegung (Review F-2, dort „neun“, aufgezählt sieben). Fünf nennen es im KDoc ohne Nummer („gilt so im Code“): `TypeRegistryTest` zwei Provider-Fälle, `TypeRegistryBoundariesTest` „zwei Konstruktoren …“ und „ein Provider, dessen Klassen sich nicht laden lassen …“, `TypeRegistryInvalidTest` „mehrere Fehler melden den kleinsten Feldpfad“ (Klassen-Tag `SPEC-253 Nr. 4 f)`, damit zählt die Matrix ihn für alle zehn). Zwei haben kein KDoc: `TypeRegistryBoundariesTest` „der Fehler einer Klasse steht allein …“ (prüft den vollen Meldungstext; `SPEC-253` Nr. 4 f) nennt Code und Feldpfad ohne Wert) und „eine Java-Klasse mit vertauschten Parametern gleichen Typs …“ (prüft zwei volle Meldungstexte, nicht den Code `TYPE_REGISTRATION_INVALID` der Festlegung, `SPEC-253` Nr. 4 g)). Zu schließen sind zwei KDoc-Sätze, die das Ist nennen (und bei „vertauschte Parameter“, dass der Rumpf allein den Meldungstext prüft); die Nummer des Trägers legt der Planner an | wave-011 §5 Regel 3 und 7; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | siehe Spalte „Befund“ | ja — Rumpf gegen den Satz | Fall schreibt Ist fest, wo die Spec schweigt (Träger ohne Nummer; zwei ohne KDoc) |
| V-3 | LOW | `SnapshotComparatorTest` „gleiche version ist kompatibel mit leerer Liste, ohne version zählt der Inhalt“: Die erste Hälfte trägt `SPEC-255` Nr. 3 („Zwei Snapshots mit gleicher `version` sind kompatibel mit leerer Liste“). Die zweite Hälfte erwartet bei zwei Snapshots ohne `version` (beide leer, also „gleich“) `INCOMPATIBLE`, wenn der Inhalt verschieden ist; die Festlegung schweigt zu einer leeren `version`, und der Hauptcode (`previous.version.isNotEmpty() && …`) schreibt das Ist. Der Klassen-Tag zählt den Fall für Nr. 3, das KDoc fehlt. Der Review hat alle 17 Rümpfe gelesen und das nicht gefunden (Klasse „Ist ohne Spec“, hier unter einem Klassen-Tag) | wave-011 §5 Regel 3 und 7; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | `SnapshotComparatorTest.kt` · Fall `gleiche version ist kompatibel mit leerer Liste, ohne version zählt der Inhalt` | ja — Rumpf gegen Nr. 3 | Fall schreibt Ist fest, wo die Spec schweigt (Klassen-Tag) |
| V-4 | LOW | Plan §3 trägt keine Zeile je Datei. `main` führt seit `3715130c8` die Regel für einen Tag-Slice: Dateien, Fälle und Kennungen vor dem ersten Tag messen, die Zahlen und Dateiliste gegen den Plan nachtragen und in §3 je Datei „Datei, Fälle, erwartete Festlegungen“ anlegen (Durchsetzung: Review und Verifikation). Die Zahlen und die Dateiliste in §1 stimmen mit meiner Messung (22 Dateien, 257 Fälle, 163/22/18/54); §3 nennt allein eine Sammelzeile für alle Testquellen. Die Regel steht auf `main`, nicht im Zweig; der Nachzug ist ein Plan-Commit der Closure | `.claude/commands/implement-slice.md` (auf `main`); Plan §3 | `docs/plan/planning/in-progress/slice-418-…md` · §3 | ja — Lesen von §3 | Regel nach dem Start eingeführt, Nachtrag steht aus |
| V-5 | INFO | Zwei Fälle in `SecurityTest` tragen die Katalog-Kennung `POL-CT-20` im Namen („POL CT 20 gibt bei unverstrichener Zeit …“, „POL CT 20 weist Ausfall vor Policy und Lesesicht ab …“) und keinen Tag; die Zeile steht in der Spezifikation in einer eingerückten Tabelle (drei Leerzeichen), die `tools/repo/spec-abdeckung.sh` nicht erkennt (Review F-8, gleiche Klasse wie `OWN-ADAPTER-06` in slice-424). Die DoD kennt für sie keine Ausnahme-Klasse („Kennung ohne Prüfung“ und „Fall ohne Kennung“ treffen nicht); §7 muss sie nennen, und ein Träger des Planners nimmt den Rand des Werkzeugs auf | Plan §2 Punkt 1; `SPEC-545` Anm. 12 | `SecurityTest.kt` · die zwei Fälle | ja — Fallname und Tabelle in der Spezifikation | Wächter-Rand ohne Träger; DoD-Lücke (Ausnahme-Klasse fehlt) |
| V-6 | INFO | `blf-rules` hat 0 von 18 Fällen mit Tag, `RuleCheckerTest` nennt keine Kennung. Das ist kein Befund dieses Slice (§1 dritter Ausschluss; kein Eintrag im Diff), wohl aber eine Lücke des Plans: Die Festlegungen bestehen. `RuleChecker.kt` (Hauptcode) nennt selbst `SPEC-460` Nr. 5, `SPEC-461` Nr. 2 a) und b) und Nr. 4, `SPEC-462` Nr. 2 bis 4, `SPEC-005` Nr. 2 und `SPEC-027`; in der Spezifikation stehen `SPEC-461` Nr. 2 a) („höchstens eine Regel je `(typeId, attributeId)` in allen aktiven Ständen eines Mandanten“), Nr. 2 b) („der `dependencyGraph` folgt allein aus den `attr`-Knoten“), Nr. 4 („`DECIDE` … allein auf Anforderung ausgewertet“) und `SPEC-011` `RULE_CYCLE_DETECTED`. Die Fälle „über mehrere Pakete höchstens ein Schreiber je Attribut und kein Zyklus“, „direkte und transitive Zyklen …“, „liefert den dependencyGraph aus den attr-Knoten“, „DECIDE steht nicht im Graph“ und die Typfälle (`coalesce`, `if`, `and`, `isNull`, `exists`) prüfen sie. Kein Slice trägt die Bestandsfälle: `slice-307`, `-308`, `-309` taggen „jeden neuen oder geänderten Fall“; die 18 Bestandsfälle bleiben unter „Ohne Nachweis“, solange sie nicht geändert werden. Ob ein Fall-Slice oder eine Planänderung sie aufnimmt, entscheidet der Planner | Plan §1 dritter Ausschluss; `slice-307` bis `slice-309` | `RuleCheckerTest.kt` | ja — Fallnamen gegen `SPEC-461` | Lücke am Plan (Bestandsfälle ohne Träger), nicht am Code |
| V-7 | INFO | Rückführung (siehe oben): gegen `main` konfliktfrei; gegen slice-420 Konflikt in der Matrix (neu erzeugen) und ungültige, gemischte Stempel von `test-blf-testing-*` und `test-referenzanwendung-*`; `make spec-abdeckung` und `make gates` nach dem Merge. Die DoD Punkt 2 („nach dem letzten Merge von `main`“) gilt erst danach | Plan §2 Punkt 2, §6 dritter Punkt | `docs/developer/spec-abdeckung.md`, `stempel/` | ja — `git merge-tree` | Rückführung nach Basiswechsel |
| V-8 | INFO | §7 des Plans trägt noch die Vorlage. Die Liste der Kennungen, die aus Kommentaren ohne Tag entfielen (Review F-6), ist gegen den Diff gerechnet: entfallen ist `SPEC-041` a) (Klassen-KDoc `FreigabenachweisTest`, kein Fall trägt es: der Fall mit `SCOPE_MISMATCH` prüft die Felder des Nachweises, nicht die Deckung der Unterschrift); an Hilfsdateien ohne Fall `SPEC-446` (`CatalogFixture`), `SPEC-002` (`Immutability`), `SPEC-253` und `SPEC-254`, `SPEC-262` (die Deklarationsdateien), `SPEC-465` (`Events`); `SPEC-123` a) und c) (`TenantAllowlistTest`, am Hilfsstück `rejected`, das `SPEC-336` Nr. 1 und 3 trägt). Dazu je Datei die Zahl der Fälle ohne Tag: `FreigabenachweisTest` 9, `RulePackageCatalogTest` 13, `SchemaQueryTest` 1, `SnapshotFormTest` 1, `EventTriggerTest` 1, `ProcessKernelTest` 15, `ProcessWorkerTest` 2, `RuleCheckerTest` 18, `AuditCheckpointSignaturesTest` 2, `CommandLedgerTest` 2, `SecurityTest` 27, `PseudonymEqualityFormsTest` 7 (Summe 98) | Plan §2 Punkt 1; §1 dritter Ausschluss | `docs/plan/planning/in-progress/slice-418-…md` · §7 | ja — Lesen von §7, `git diff` auf die Kennungen | DoD-Ausnahme ohne Eintrag (Auflage an die Closure) |
| V-9 | INFO | `make gates` und `make integration-test` habe ich nicht gefahren (Auftrag). Gefahren und grün sind die Gates, die ein Kommentar berühren kann (`make umzugsbilanz`, `make stempel-check`, `make solid-check`, `make spec-abdeckung`). Dass die Stempel der zehn Einheiten aus Läufen stammen (`AGENTS.md` §3.8), belegt das Protokoll des Implementers (`gelaufen`) und mein Lauf (gegen den Eingang gültig, `PASS`) | Plan §2 Punkt 3; `AGENTS.md` §3.8 | wie oben | nein — `make gates` auf dem Stand, der nach `main` geht | Gate-Beleg steht aus (an der Closure) |

**Klasse, die wiederkehrt:** „Fall schreibt Ist fest, wo die Festlegung schweigt“ (Review F-2 mit sieben Fällen,
hier V-2 und V-3 mit einem weiteren unter einem Klassen-Tag). Dies ist die Verifikation nach der einzigen Nachschau;
die Klasse bleibt offen, weil die Abweichungsliste dem Planner gehört. Abdeckung statt Einzelkorrektur, wenn der
Implementer die KDocs schließt: in den vier Dateien mit „gilt so im Code“ alle Fälle durchsehen, deren Rumpf eine
Meldung im Wortlaut oder eine Reihenfolge prüft (`TypeRegistryTest`, `TypeRegistryBoundariesTest`,
`TypeRegistryInvalidTest`, `SnapshotComparatorTest`); das sind die Fälle V-2 und V-3, keine weiteren in meiner
Stichprobe.

**Offene Punkte aus dem Review (nennen, nicht lösen):** F-2 mit der Abweichungsliste (Träger-Nummern legt der
Planner an), F-6 (V-8, §7), F-7 (V-1 und V-6), F-8 (V-5), F-10 (gelesen, bestätigt).

**Vorschläge für den Lerneintrag der Closure-Notiz (nicht gesetzt):** (1) Ein Klassenkommentar, der eine Kennung
nannte, bindet die Fälle der Klasse: Wer ihn kürzt, entscheidet je Fall zwischen Tag und Ausnahme (V-1). (2) Die Zahl
„neun Fälle“ in einem Befund prüft sich gegen die Aufzählung (V-2). (3) Ein Klassen-Tag deckt jeden Fall der Klasse; ein
Fall, den die Festlegung nicht nennt, steht deshalb in der Klasse, die ihn nicht trägt (V-2, V-3).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-1) |
| LOW | 3 (V-2, V-3, V-4) |
| INFO | 5 (V-5, V-6, V-7, V-8, V-9) |

## Verdikt

**Konform mit Auflagen.** Der Diff tut, was der Plan nennt, und nicht mehr: Nur Kommentare (23 von 23 Dateien gleich
ohne Kommentare, 2309 gegen 2309 Fälle, `make umzugsbilanz` 0 Befunde), `make spec-abdeckung` Exit 0 ohne Befund und
mit unveränderter Matrix, `make stempel-check` und `make solid-check` grün, kein E2E-Auslöser, keine Datei außerhalb
von `src/test`, `stempel/` und `docs/`; die Zahlen des Plans stimmen. Die fünf nachgearbeiteten Befunde (F-1, F-3,
F-4, F-5, F-9) sind im Kopf behoben. Von 36 gelesenen Fällen und zwei Klassen-Tags trägt keiner nicht; eine falsche
Stellennummer fand ich nicht. Offen sind die Punkte, die an der Closure entstehen (§7, Notiz, Register, `make
gates`, Integrationslauf), die Kommentare und Tags aus V-1 bis V-3 und die Nachträge aus V-4.

Auflagen an den Implementer, vor der Closure und in dieser Reihenfolge (alle Kommentare, Tags und Plan-Text, kein
Hauptcode, kein Fall): (1) V-1: die acht Fälle zur kanonischen Kodierung entweder taggen (`SPEC-041 d) und e)`,
`SPEC-463 Nr. 6 c)`, soweit der Rumpf sie prüft) oder als Ausnahme mit Datei in §7 führen; (2) V-2 und V-3: den zwei
Fällen ohne KDoc und dem Fall „ohne version“ je einen Satz geben, der das Ist nennt (wie bei den fünf übrigen); (3)
§7 aus V-8 füllen und V-5 als Träger-Wunsch an den Planner nennen, Closure-Notiz und Register; (4) V-4: §3 um die
Zeilen je Datei nachziehen; (5) `make spec-abdeckung` und `make gates` nach der letzten Änderung, Matrix und Stempel
nicht von Hand; `make integration-test` ist nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr.
4 b) nicht nötig, weil `make stempel-check` keine Einheit nennt. Der Planner entscheidet über V-6 (Träger der 18
Bestandsfälle in `blf-rules`) und über die Träger zu V-2 und V-5.

Der Report ist ein Lauf-Beleg (dieser Diff, dieser Stand, dieses Modell, dieses Verdikt) und ersetzt weder die
Validierung gegen den Bedarf noch den Review. Es folgt keine Nachschau dieses Verifiers.
