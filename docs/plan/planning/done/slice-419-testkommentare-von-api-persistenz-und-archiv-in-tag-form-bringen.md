# Slice slice-419: Testkommentare von blf-api, blf-persistence-postgresql und blf-archive-postgresql in Tag-Form bringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1 und Nr.
5) · [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Zweig `slice-419`).

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Kennung aus Lastenheft und Spezifikation, die ein Kommentar der Testquellen (`src/test`) von `blf-api`,
`blf-persistence-postgresql` und `blf-archive-postgresql` heute nennt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall sie prüft. Der
Bestand liegt bei 27 Testdateien mit 158 Fällen (`blf-api` 15 Dateien mit 96 Fällen, davon eine Datei mit 5 Fällen schon
mit `@spec`; Persistenz 11 mit 60, dazu vier Hilfsdateien ohne Fall; Archiv 1 mit 2). Ohne Kennung im Kommentar sind in
`blf-api` vier Dateien mit 42 Fällen und in der Persistenz fünf mit 14. Der Quellsatz `src/integration` dieser Module
gehört den Slices
[slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) bis
[slice-428](../done/slice-428-integrationsfaelle-von-outbox-neuberechnung-archiv-und-connector-taggen.md).

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
- Keine Tags in den vier Dateien ohne Fall der Persistenz (`DdlFixtureQuellen.kt`, `Kettenglieder.kt`,
  `Principalpaar.kt`, `Provisionierungsauftrag.kt`) — sie sind Hilfsdateien; ein Tag an einer Klasse ohne Fall gilt für
  keinen Fall und das Werkzeug meldet ihn als Hinweis. Ihre Kennungen im Kommentar (`SPEC-542`, `SPEC-123`, `SPEC-451`)
  bleiben, wie sie sind.
- Keine Zuordnung für Fälle, deren Kommentar keine Kennung nennt — das ist kein Umformen, sondern ein neues Urteil
  gegen den Wortlaut der Spezifikation; die Fälle der Test-Slices tragen ihre Tags selbst, der Rest bleibt unter *Ohne
  Nachweis* sichtbar, und §7 nennt je Datei die Zahl der Fälle ohne Kennung.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung darüber ist der erste
  Re-Evaluierungs-Trigger der ADR und folgt der Closure des letzten Nachtag-Slice, nicht ihr voraus.
- Kein Umbenennen von Fällen — die Kennung gehört in das KDoc, nicht in den Namen; ein umbenannter Fall wäre für `make
  umzugsbilanz` ein Wegfall.
- Keine Testquellen anderer Module und keine Quellsätze `integration` und `durchstich` — jede Gruppe hat einen eigenen
  Slice (Tabelle in §3), damit sich die Läufe nicht überschneiden.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Umformen: Die Testquellen von `blf-api`, `blf-persistence-postgresql` und `blf-archive-postgresql` nennen keine
      Kennung aus Lastenheft oder Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; jede Ausnahme
      (Kennung ohne Prüfung, Fall ohne Kennung) steht mit Datei in §7.
- [x] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [x] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
      stempel-check` nennt keine Einheit ohne gültigen Stempel; `make umzugsbilanz` meldet keinen Wegfall.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Testquellen (`src/test`) von `blf-api`, `blf-persistence-postgresql` und `blf-archive-postgresql` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `blf-api` | Slices aus wave-004-kern, die Ports ändern | Fälle, die heute keinen Tag tragen | jetzt |
| `blf-persistence-postgresql` (Unit) | [slice-338](../open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md), [slice-339](../open/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md), [slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md), [slice-347](../in-progress/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md), [slice-348](../open/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md), [slice-349](../open/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md), [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) | Fälle der Dateien, die diese Slices nicht anfassen | jetzt für die Dateien ohne offenen Test-Slice; sonst nach dessen Closure |
| `blf-archive-postgresql` (Unit) | [slice-341](../in-progress/slice-341-postgresql-archiv-abdecken.md) | Fälle, die heute keinen Tag tragen | jetzt |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über den
Verzeichnissen `src/test` von `blf-api`, `blf-persistence-postgresql` und `blf-archive-postgresql` (`.kt` und `.java`);
Fälle sind die Zeilen mit `@Test`, `@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen
die `LH-`, `SPEC-` und Katalog-Kennungen im Text der Datei. Summe: 27 Dateien mit Fall (158 Fälle), davon 1 mit `@spec`
(5 Fälle), 17 mit Kennung im Kommentar (97) und 9 ohne Kennung (56); 4 Hilfsdateien ohne Fall. Der Lauf misst am Start
neu (Schritt 12 von `implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit
nach. Messung am Start (2026-12-13, `git ls-files` und `grep` über die drei Quellsätze): Dateiliste, 31 Dateien, und
Fälle je Datei (158) stimmen mit der Tabelle überein; §1 und DoD bleiben. Die Spalte „Festlegungen (Tags, Kopf)“
nennt den Stand am Kopf (`c814ee360`) nach den `@spec`-Zeilen im Quelltext; die Spalte „erwartete Festlegungen“ der
Planung ist ersetzt (§7, Planänderung).

| Modul | Datei | Fälle | Kennungen im Kommentar (Basis) | Festlegungen (Tags, Kopf) | ohne Tag |
|---|---|---|---|---|---|
| blf-api | `BuildNachweisTest.kt` | 2 | SPEC-199 | `SPEC-199` (Laufachse; Übersetzung für die ältere JDK-Version) | 0 |
| blf-api | `AuditEventDraftTest.kt` | 13 | — | keine | 13 |
| blf-api | `AuditIdentityChangesTest.kt` | 13 | — | keine | 13 |
| blf-api | `AuditSourceAndTargetChangesTest.kt` | 14 | — | keine | 14 |
| blf-api | `AuditVerificationTest.kt` | 5 | SPEC-222 | `SPEC-222` Nr. 4, Nr. 4 c), Nr. 4 e) und f), Nr. 4 g); `SPEC-482` Nr. 5 | 0 |
| blf-api | `CauseSetTest.kt` | 10 | SPEC-402 | `SPEC-402` Nr. 2, Nr. 3 e), Nr. 5; `SPEC-454` Nr. 11; `SPEC-451` Nr. 7; `SPEC-457` | 1 |
| blf-api | `CommandRejectedTest.kt` | 2 | SPEC-401 | `SPEC-401` Nr. 3 e) | 0 |
| blf-api | `EntryTypesTest.kt` | 6 | SPEC-403 SPEC-428 | `SPEC-428` Nr. 1, Nr. 4, Nr. 6; `SPEC-403` Nr. 3 | 1 |
| blf-api | `ErrorCodeTest.kt` | 7 | SPEC-238 SPEC-292 SPEC-302 SPEC-346 SPEC-358 SPEC-501 | `SPEC-358` Nr. 1, `SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3, `SPEC-346` Nr. 3, `SPEC-501` Nr. 2, Nr. 6, Nr. 7 c), `SPEC-350`, `SPEC-345`, `SPEC-120`, `SPEC-368` | 2 |
| blf-api | `PolicyQueryTypesTest.kt` | 8 | SPEC-387 | `SPEC-387` Nr. 1, Nr. 9 (auch b), c) und f), e)) | 0 |
| blf-api | `ProcessAdvanceTest.kt` | 3 | SPEC-454 | `SPEC-454` Nr. 1 | 0 |
| blf-api | `RecalculationJobTest.kt` | 2 | — | keine | 2 |
| blf-api | `ResourceTest.kt` | 2 | SPEC-382 SPEC-383 | `SPEC-382` Nr. 1 h); `SPEC-383` | 0 |
| blf-api | `SecretValueTest.kt` | 5 | SPEC-095 | `SPEC-095` f) (Klasse), f) (3); ein Fall trägt allein den Klassen-Tag | 0 |
| blf-api | `TypeDeclarationTest.kt` | 4 | SPEC-253 | `SPEC-253` Nr. 12, Nr. 4 | 0 |
| blf-persistence-postgresql | `BindTest.kt` | 2 | SPEC-001 | keine; `SPEC-001` sagt das Binden nicht | 2 |
| blf-persistence-postgresql | `CommandRecordJsonTest.kt` | 2 | — | keine | 2 |
| blf-persistence-postgresql | `DdlFixtureQuellen.kt` | 0 | SPEC-542 | Hilfsdatei ohne Fall, kein Tag-Ziel | 0 |
| blf-persistence-postgresql | `DdlFixtureTest.kt` | 7 | SPEC-542 | `SPEC-542` Anm. 10 Nr. 8 a) (Klasse) | 0 |
| blf-persistence-postgresql | `Kettenglieder.kt` | 0 | SPEC-123 | Hilfsdatei ohne Fall, kein Tag-Ziel | 0 |
| blf-persistence-postgresql | `PersistenceSettingsTest.kt` | 3 | — | keine | 3 |
| blf-persistence-postgresql | `PostgresAuditLogTest.kt` | 7 | SPEC-123 SPEC-441 | `SPEC-123` g) und Manipulationserkennung a) (3); `SPEC-441` Nr. 7 | 1 |
| blf-persistence-postgresql | `PostgresConnectionPoolTest.kt` | 19 | SPEC-441 | `SPEC-441` Nr. 2 h) (1), (2), (3) | 8 |
| blf-persistence-postgresql | `PostgresPolicyBudgetTest.kt` | 2 | — | keine | 2 |
| blf-persistence-postgresql | `PostgresSchemaTest.kt` | 8 | SPEC-254 SPEC-256 SPEC-470 | `SPEC-256` Nr. 2 bis Nr. 4, Nr. 6, Nr. 9 bis Nr. 11; `SPEC-254`; `SPEC-470` Nr. 1 bis Nr. 3; `SPEC-446` Nr. 2; `SPEC-253` Nr. 2 | 2 |
| blf-persistence-postgresql | `PostgresUnitOfWorkTest.kt` | 4 | — | keine | 4 |
| blf-persistence-postgresql | `PostgresVaultSetupTest.kt` | 3 | — | keine | 3 |
| blf-persistence-postgresql | `Principalpaar.kt` | 0 | — | Hilfsdatei ohne Fall, kein Tag-Ziel | 0 |
| blf-persistence-postgresql | `Provisionierungsauftrag.kt` | 0 | SPEC-451 | Hilfsdatei ohne Fall, kein Tag-Ziel | 0 |
| blf-persistence-postgresql | `RecordErasureTest.kt` | 3 | SPEC-446 | `SPEC-446` Nr. 3 i) | 1 |
| blf-archive-postgresql | `ArchiveSchemaFixtureTest.kt` | 2 | SPEC-542 | `SPEC-542` Anm. 10 Nr. 8 a) (Klasse) | 0 |

Summe: 158 Fälle, davon 84 mit Tag (`blf-api` 50, Persistenz 32, Archiv 2) und 74 ohne (`blf-api` 46, Persistenz 28).

Kosten der Läufe: Eingang einer Test-Einheit sind die Verzeichnisse der Projekte, die Gradle in ihrem Klassenpfad
nennt ([`docs/developer/bauen-und-testen.md`](../../../developer/bauen-und-testen.md) §Stempel der Test-Tasks). Ein
Kommentar in `src/test` ändert damit den Hash der Einheit des Moduls und jeder Einheit, die das Projekt im Klassenpfad
nennt; `make test` fährt sie, statt zu übernehmen, und `make gates` schreibt neue Stempel. Das ist der erwartete
Stand, nicht belegt; der Lauf nennt je Einheit `gelaufen` oder `uebernommen`. Eine Integrationseinheit, deren Hülle
das Modul einschließt, ist danach ohne gültigen Stempel; `make stempel-check` nennt sie, und die Closure fährt `make
integration-test` mit Docker. Jedes Bestandsmodul ohne Docker-Bedarf bleibt bei `make test`.

- Vorgehen nach Nr. 5 der ADR, je Datei: Kennung im KDoc der Klasse oder des Falls wird `@spec`, der Unterpunkt bleibt
  Freitext; eine Kennung im Zeilenkommentar im Rumpf wandert als `@spec` an das KDoc des Falls; ein Fall, der die
  Festlegung nicht prüft, bekommt den Tag nicht. Ein Tag an der Klasse gilt für jeden Fall (Nr. 1 e)); prüfen
  verschiedene Fälle verschiedene Festlegungen, sitzt der Tag am Fall.
- Das Review liest jeden Tag, der aus einem Zeilenkommentar an das KDoc wandert, vollständig gegen den Wortlaut der
  Festlegung, den Rest stichprobenweise je Datei (`AGENTS.md` §3.7, letzter Absatz). Satztabelle und Zustandsraum der
  DoD eines Test-Slice entfallen hier: Der Slice schreibt keinen Fall, er formt Kommentare um; das Review hält die
  Zuordnung Tag → Festlegung gegen den Wortlaut.
- Erkennung: Fall und Klasse liefert `tools/repo/umzugsbilanz.sh`; `make spec-abdeckung` nennt einen Tag an einer
  Klasse ohne Fall als Hinweis und einen Tag vor keinem Ziel als Befund `ohne-ziel`.
- Messung am Start: Zahl der Dateien, Fälle und Kennungen je Modul, mit `grep` über die Quellen; trägt der Lauf sie
  nicht, teilt der Planner nach Modulen (§4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und sein Selbsttest liegen auf `main`; sieben Test-Slices der Persistenz und
einer des Archivs liegen in `open/`; sie halten diesen Slice nicht auf, solange keiner in `in-progress/` liegt. Für
ein Modul mit einem Test-Slice in `in-progress/` wartet das Umformen auf dessen Closure (Rückführung unten). Kein
Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Umformen und sein Review passen nicht in einen Lauf;
  dann teilt der Planner die Gruppe nach Modulen.
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert Testdateien eines Moduls dieser Gruppe in
  großem Umfang; das Umformen dieses Moduls wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Tag an der Klasse gilt für jeden ihrer Fälle
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e)); eine Klasse, deren
  Fälle verschiedene Festlegungen prüfen, meldet Nachweise, die einzelne Fälle nicht tragen. Das Umformen setzt den
  Tag dann an die Fälle statt an die Klasse.
- Der Slice ändert den Eingang vieler Einheiten (§3, Kosten der Läufe); `make gates` fährt sie alle.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`): Ein
  Merge-Konflikt dort wird nie von Hand gelöst, die Matrix wird neu erzeugt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Stand der Closure:** Kopf des Implementers `c814ee360` (nach der Nacharbeit zu den Auflagen V-1 bis V-3 der
  Verifikation; Matrix `c75efd2b2`, Stempel `c814ee360`); `main` (`b8d786eb6`, mit slice-418 und slice-420) ist
  eingemerged (`1d2c0b65f`).
- **Gegenstand und Ergebnis:** Die Testquellen von `blf-api`, `blf-persistence-postgresql` und
  `blf-archive-postgresql` nennen ihre Kennungen in Tag-Form, wo der Fall sie prüft. Der Diff von der Basis
  (`d2cee699d`, Anspruchs-Commit) bis zum Kopf ändert in den drei Modulen allein Kommentare und KDoc: Vergleich der
  Quellen ohne Kommentare und Leerraum 17 von 17 Dateien gleich, mit Gegenprobe an einer Mutation im Literal und an
  einem angehängten Kommentar (Review und Verifikation, Basis gegen `4e863cf87`); für die Nacharbeit danach
  (`4e863cf87` bis Kopf) zeigt `git diff -U0` über die drei `src/test`-Verzeichnisse, gefiltert auf Zeilen, die nicht
  mit `*`, `/**`, `//` oder `*/` beginnen, keine Zeile. Kein Fall ist umbenannt, keine Assertion geändert, keine Datei
  neu, gelöscht oder umbenannt (`git diff --name-status`: nur `M`); nichts im Hauptcode, in `spec/`, `harness/` oder
  `tools/repo/solid/`. `make umzugsbilanz` PASS: 2309 gegen 2309 Fälle, 0 Befunde (Verifikation, Basis `4f4dd19e7`).
- **Geänderte Dateien nach Modul** (`git diff --name-only d2cee699d c814ee360 -- <src/test des Moduls>`): `blf-api` 10
  (`BuildNachweisTest`, `AuditVerificationTest`, `CauseSetTest`, `CommandRejectedTest`, `EntryTypesTest`,
  `ErrorCodeTest`, `PolicyQueryTypesTest`, `ProcessAdvanceTest`, `ResourceTest`, `TypeDeclarationTest`),
  `blf-persistence-postgresql` 6 (`BindTest`, `DdlFixtureTest`, `PostgresAuditLogTest`, `PostgresConnectionPoolTest`,
  `PostgresSchemaTest`, `RecordErasureTest`), `blf-archive-postgresql` 1 (`ArchiveSchemaFixtureTest`): 17 Dateien, 281
  Einfügungen, 24 Löschungen (`git diff --shortstat`). Dazu 69 Stempel, die Matrix `docs/developer/spec-abdeckung.md`,
  dieser Plan, Review und Verifikation.
- **Zahlen:** Dateien und Fälle der Basis aus `git grep -cE '^\s*@(Test|TestFactory|ParameterizedTest|RepeatedTest)\b'
  d2cee699d -- <die drei src/test-Verzeichnisse>`: 27 Dateien mit Fall, 158 Fälle (31 Dateien mit den vier
  Hilfsdateien ohne Fall); 17 Dateien mit 97 Fällen mit Kennung im Kommentar, 9 mit 56 ohne, eine Datei mit 5 Fällen
  schon mit `@spec` (`SecretValueTest`, `git grep '@spec' d2cee699d`). Fälle mit Tag nachher aus
  `build/spec-abdeckung/faelle.tsv` nach `make spec-abdeckung` auf dem Kopf, Messbefehl je Modul `grep -F <Modul>
  build/spec-abdeckung/faelle.tsv | grep -F /src/test/ | cut -f1,2,3 | sort -u | wc -l`:

  | Modul (`src/test`) | Dateien mit Fällen | Fälle | mit Tag vorher | mit Tag nachher | ohne Tag |
  |---|---|---|---|---|---|
  | `blf-api` | 15 | 96 | 5 | 50 | 46 |
  | `blf-persistence-postgresql` | 11 | 60 | 0 | 32 | 28 |
  | `blf-archive-postgresql` | 1 | 2 | 0 | 2 | 0 |

  Die Zahl 38 für die Persistenz, die der Implementer nannte, misst ohne den Filter `/src/test/` und zählt sechs
  getaggte Fälle von `PostgresCounterStoreIntegrationTest` aus `src/integration` mit (slice-426 bis slice-428); mit dem
  Filter sind es 32 (Regel 10). Matrix auf dem Kopf: 1065 Fälle mit Kennung, 0 Befunde (`make spec-abdeckung`, Lauf des
  Implementers).
- **Entfallene Kennungen (DoD 1), je Datei** (Kennungen und Stellen der Basis gegen den Kopf, `grep` je Datei; Review
  F-7 und Verifikation kamen zum selben Ergebnis):
  - `BindTest`: `SPEC-001` stand im Klassen-KDoc der Basis („Welche Werte die Spalten dieses Wegs binden (SPEC-001
    …)“); `SPEC-001` sagt das Binden nicht, kein Tag. Die zwei Fälle bleiben ohne Tag, einer als Ist unter
    slice-448 (Nr. 6), einer unter slice-449. Das KDoc nennt jetzt `SPEC-446` Nr. 3 h) und `SPEC-256` Nr. 2.
  - Stellen, deren Kennung bleibt: `CauseSetTest` nannte „SPEC-402 Nr. 1, 2, 5“ und trägt Nr. 2, Nr. 3 e), Nr. 5; Nr. 1
    trägt kein Tag, der Fall „gleich sind zwei `CauseSet` …“ prüft sie nach der Lesung der Verifikation nicht (Träger
    slice-449). `TypeDeclarationTest` nannte „SPEC-253 Nr. 2 bis Nr. 4“ und trägt Nr. 12 und Nr. 4; beide Tags gegen
    den Wortlaut gelesen (Verifikation). `PostgresConnectionPoolTest` nannte „SPEC-441 Nr. 2 h)“ und trägt (1), (2),
    (3); `PostgresSchemaTest` nannte `SPEC-256` und `SPEC-470` ohne Nummer und trägt sie mit Nummern.
  - Alle übrigen Kennungen der Basis stehen im Kopf wieder (Kennungsvergleich je Datei über die 17 Dateien des Diffs:
    entfallen ist allein `SPEC-001`); neu hinzu kamen `SPEC-482`, `SPEC-253`, `SPEC-256`, `SPEC-446`, `SPEC-350`,
    `SPEC-345`, `SPEC-120`, `SPEC-368`, `SPEC-451`, `SPEC-454`, `SPEC-457`, `SPEC-128`, `SPEC-387`, `SPEC-441`,
    `SPEC-236`.
- **Fälle ohne Tag, je Datei, mit Grund** (Summe 74 = 158 − 84):
  - 56 Fälle in neun Dateien, deren Kommentar der Basis keine Kennung nannte; die Zuordnung wäre ein neues Urteil gegen
    den Wortlaut (§1, vierter Ausschluss): `AuditEventDraftTest` 13 von 13, `AuditIdentityChangesTest` 13 von 13,
    `AuditSourceAndTargetChangesTest` 14 von 14, `RecalculationJobTest` 2 von 2 (zusammen 42 in `blf-api`);
    `CommandRecordJsonTest` 2 von 2, `PersistenceSettingsTest` 3 von 3, `PostgresPolicyBudgetTest` 2 von 2,
    `PostgresUnitOfWorkTest` 4 von 4, `PostgresVaultSetupTest` 3 von 3 (zusammen 14 in der Persistenz). Träger
    [slice-449](../done/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md).
  - 18 Fälle in Dateien mit Tags: `PostgresConnectionPoolTest` 8 von 19 (zweites `close`, `abort`, nach `close`,
    Unterbrechung beim Warten, Öffnen scheitert zweimal, nach dem Schließen, Ausnahme unverpackt: `SPEC-441` Nr. 2 h)
    (1) bis (3) nennt keinen dieser Zweige), `ErrorCodeTest` 2 von 7 (Namensform und Meldung der Codes),
    `CauseSetTest` 1
    von 10 (Gleichheit), `BindTest` 1 von 2 („gebunden“): Träger slice-449. Sechs Fälle schreiben das Ist fest, wo die
    Festlegung schweigt oder die Lesart offen ist: `PostgresAuditLogTest` 1 von 7 (Entwurf eines anderen Mandanten),
    `EntryTypesTest` 1 von 6 (Textform der Eingaben der Laufzeit), `RecordErasureTest` 1 von 3 (`limit` unter 1),
    `BindTest` 1 von 2 (Abweisung), `PostgresSchemaTest` 2 von 8 (Schemaergänzung braucht eine Tabelle, Bereichsregeln
    der Outbox): Träger [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
    (Nr. 1, 4, 5, 6, 7, 8).
  - Mit Tag, aber in einer Lesart ohne tragenden Satz (Tag zählt, was der Satz nicht sagt): `ResourceTest` zwei Fälle
    (`SPEC-382` Nr. 1 h) für die Abweisung, `SPEC-383` für `TENANT` und `RECORD` ohne Typ), `PostgresConnectionPoolTest`
    „Rollback scheitert“ und „Prüfung wirft“ (`SPEC-441` Nr. 2 h) (2)), `EntryTypesTest` Vorschau (`SPEC-403` Nr. 3,
    Teil `previewDigest`): Träger slice-448 (Nr. 2, 3, 4).
  - Die vier Hilfsdateien ohne Fall (`DdlFixtureQuellen.kt`, `Kettenglieder.kt`, `Principalpaar.kt`,
    `Provisionierungsauftrag.kt`) tragen keinen Tag (§1); ihre Kennungen im Kommentar (`SPEC-542`, `SPEC-123`,
    `SPEC-451`) bleiben. `SecretValueTest`: fünf von fünf Fällen mit Tag, einer allein über den Klassen-Tag.
- **Planänderungen während des Laufs (Wortlaut davor, Grund):** §3, Spalte „erwartete Festlegungen“: davor stand in
  der Fassung der Planung „wie Spalte davor; Stelle am Start zu messen“ bzw. „am Start zu messen“ (Basis `d2cee699d`),
  nach der Messung am Start je Datei ein Ist wie „SPEC-402 Nr. 2, 3 e), 5 an 6 Fällen; 4 Fälle ohne Tag“
  (`CauseSetTest`) und „… an 4 Fällen; 3 Fälle ohne Tag“ (`ErrorCodeTest`); danach die Spalten „Festlegungen (Tags,
  Kopf)“ und „ohne Tag“, gemessen am Kopf aus den `@spec`-Zeilen und `faelle.tsv`. Grund: Die Nacharbeit zu F-1, F-2
  und F-6 des Reviews fügte Tags hinzu (V-7: `CauseSetTest` 9 mit Tag und 1 ohne statt 6 und 4, `ErrorCodeTest` 5 und 2
  statt 4 und 3, `AuditVerificationTest` trägt `Nr. 4 c)`), die Tabelle blieb zurück; zwei Zeilen zog der Implementer
  mit `04f1d2e8d` nach, die Closure alle. Die Messung am Start (31 Dateien, 158 Fälle) bleibt gültig. §1 und die DoD
  bleiben, wie sie sind; die Zahlen von §1 (27 Dateien, 158 Fälle, 17/97 und 9/56) stimmen mit dem Messbefehl der Basis
  überein.
- **Review:** [Review](../../../reviews/2026-12-13-slice-419-review.md) (F-1 bis F-8, 0 HIGH, 3 MEDIUM, 1 LOW, 4 INFO,
  Abweichungen 1 bis 6), eine Runde Nacharbeit zu F-1 bis F-4 und F-6 (Kopf `000d47fa7`). Ausgang je Befund:
  - F-1 (MEDIUM, `CauseSetTest`, zwei Sätze „legt die Spezifikation nicht fest“): im Slice geschlossen (beide Sätze
    entfallen; der Fall „Textform ist kanonisch“ trägt `SPEC-454` Nr. 11 und `SPEC-451` Nr. 7, der Fall „gibt jedes
    Feld unverändert zurück“ `SPEC-402` Nr. 5; die Schlüsselfolge bleibt Ist-Satz).
  - F-2 (MEDIUM, `ErrorCodeTest`, `PRINCIPAL_KEY_UNAVAILABLE`): im Slice geschlossen (Satz entfällt, die Tags
    `SPEC-501` Nr. 2, Nr. 6, Nr. 7 c) und `SPEC-350` stehen am Fall).
  - F-3 (MEDIUM, `PostgresAuditLogTest`, Entwurf eines anderen Mandanten): im Slice geschlossen (das KDoc nennt das Ist
    und `SPEC-441` Nr. 2 g), „ob das Ergebnis von `seal` darunter fällt, steht offen“; kein Tag); die Abweichung trägt
    slice-448 (Nr. 1).
  - F-4 (LOW, Klassen-KDoc von `DdlFixtureTest` ohne den siebten Fall): im Slice geschlossen.
  - F-5 (INFO, unvollständige Nummern): im Slice teils übernommen (`EntryTypesTest` Nr. 4, `PostgresSchemaTest`,
    `AuditVerificationTest` Nr. 4 c)); nicht übernommen `governance` in `PostgresAuditLogTest` (der Tag `SPEC-441` Nr. 7
    trägt die Spalte) und `close` im Pool-Fall (der Tag nennt nicht mehr, als der Fall prüft); die Verifikation las
    beide: kein Fehler.
  - F-6 (INFO, Fälle ohne Tag, die ein Satz trägt): im Slice übernommen für `ProcessDeclarations` (`SPEC-457`) und die
    neun Codes der IAM-Ports; der Rest geht mit Nummer an slice-448 (Schemaergänzung Nr. 7, Outbox-Bereichsregeln
    Nr. 8, Entwurf Nr. 1).
  - F-7 (INFO, entfallene Kennung `SPEC-001`): siehe „Entfallene Kennungen“. F-8 (INFO, Kosten): bestätigt, 69
    Stempel.
  - Abweichungen 1 bis 6: Träger slice-448, Nr. 1 bis 6 in der Folge des Reviews (Mandant des Entwurfs; `typeId` je
    Art; Rollback und Prüfung im Pool; Textform der Vorschau; `limit` unter 1; Abweisung beim Binden).
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-419-verifikation.md), konform mit Auflagen (V-1
  bis V-10, 0 HIGH, 0 MEDIUM, 3 LOW, 7 INFO); alle 84 getaggten Fälle gelesen, rund 70 mit dem Rumpf, jede
  Stellennummer in `spec/specification.md` geöffnet, keine falsch nummeriert. Ausgang:
  - V-1 (LOW, Klassen-KDoc von `ErrorCodeTest` ohne die IAM-Ports), V-2 (LOW, `EntryTypesTest` „Textform der Eingaben“:
    `SPEC-128` besteht), V-3 (LOW, `ResourceTest` `SPEC-383`: Tag nennt mehr, als der Fall in Lesart B prüft): im
    Slice geschlossen (`04f1d2e8d`); die Lesarten zu V-2 und V-3 trägt slice-448 (Nr. 4 und Nr. 2).
  - V-4 (INFO, KDocs der Abweichungen 2, 3, 5 und 6 nennen die Lesart A nicht): die Form, die das Review bis zur
    Entscheidung verlangt; nach der Entscheidung in slice-448 ziehen die KDocs nach. V-5 (INFO, Schemaergänzung ohne
    KDoc und Tag): Träger slice-448 (Nr. 7). V-6 (INFO, zwei `@spec`-Zeilen derselben Kennung zählt `faelle.tsv` einmal
    und nennt allein die Nummer der ersten): Eigenschaft des Werkzeugs, kein Fehler, kein Träger; die Matrix zählt
    richtig.
  - V-7 (INFO, Plan weicht vom Ist ab): Planänderung 1. V-8 (INFO, Herkunft der drei Integrationsstempel in der
    Commit-Nachricht nicht belegt): Der Hash jedes Stempels gleicht dem neu gebildeten (Verifikation), `make
    integration-test` fuhr der Implementer (5 PASS), `make stempel-check` nennt keine Einheit ohne gültigen Stempel.
    V-9 (INFO, Rückführung gegen slice-420): erledigt, slice-420 liegt auf `main` und in diesem Zweig (`1d2c0b65f`),
    Matrix und Stempel danach neu (`c75efd2b2`, `c814ee360`). V-10 (INFO, §7 offen): hier erfüllt.
- **Risiken aus §6, Ausgang:** (1) Klassen-Tag über Fälle mit verschiedenen Festlegungen: nicht eingetreten;
  Klassen-Tags stehen allein an `DdlFixtureTest` und `ArchiveSchemaFixtureTest` (jeder Fall trägt `SPEC-542` Anm. 10
  Nr. 8 a),
  alle neun Rümpfe gelesen) und an `SecretValueTest` (unverändert); sonst sitzt der Tag am Fall. (2) Eingang vieler
  Einheiten: eingetreten, 69 Stempel (44 Test-Einheiten in `jdk21` und `jdk25`, 22 Messdateien `.abdeckung`, 3
  Integrationsstempel), siehe „Kosten der Stempel“. (3) Matrix nach einem Merge veraltet: eingetreten bei beiden
  Merges von `main` (`f9bf3d0f9`, `1d2c0b65f`, Konflikt in der Matrix, neu erzeugt mit `a2892c0fc`, `c75efd2b2`);
  beim Merge nach `main` erledigt, solange `main` (`b8d786eb6`) im Zweig liegt, sonst weiter offen
  (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`).
- **Kosten der Stempel:** Im Diff gegen `main` stehen 69 Stempeldateien: alle Test-Einheiten `-jdk21` und `-jdk25` (44),
  22 Messdateien `.abdeckung` und die drei Integrationsstempel (`blf-archive-postgresql`,
  `blf-persistence-postgresql`, `open-iam-connector-keycloak`); die `ddl-*`- und `fixtures-*`-Stempel bleiben, wie es
  zum Eingang passt. `make stempel-check` Exit 0 (Verifikation: 46 von 48 Einheiten übernommen, 2 Stichprobe, keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel,
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **E2E:** kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --name-only main HEAD` nennt allein `src/test` der
  drei Module unter `blf/`, `stempel/`, die Matrix, Pläne, Beobachtungs-Register und Reports; nichts unter
  `referenzanwendung/` außer den Stempeln der Einheit (unter `stempel/`), kein E2E-Skript, nicht den Rahmen. Kein
  E2E-Target gefahren.
- **Doku-Update:** keiner. Der Diff ändert Kommentare, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
- **Was hat funktioniert:** Der Vergleich der Quellen ohne Kommentare (an einer Mutation im Literal mit maskierten
  Anführungszeichen geprüft) belegte „nur Kommentare“ ohne Lektüre jeder Zeile, zusammen mit `make umzugsbilanz`. Die
  Liste der verneinenden KDoc-Sätze („gilt so im Code“, „legt … nicht fest“), von Review und Verifikation gegen die
  Spezifikation gesucht, fand fünf Sätze, die eine Stelle hatten; jede der Abweichungen 1 bis 6 kam mit Wortlaut und
  beiden Lesarten an den Planner, nicht als Entscheidung im KDoc.
- **Was ging anders als geplant:** (a) Regel 9 verlangte die Suche, und fünf Sätze verneinten die
  Spezifikation trotzdem, wo eine Stelle bestand (F-1 zweimal, F-2, F-3, V-2); der fünfte stand in `EntryTypesTest`,
  dessen Sätze der Review auf der Liste der 25 führte, ohne diesen zu treffen. (b) Die Befunde des Reviews kehrten
  als V-1 bis V-3 wieder
  (`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`). (c) Der Plan zählte 56 Fälle ohne Kennung im Kommentar; mit
  den 18
  Fällen ohne Tag in Dateien mit Tags sind es 74, und die Tabelle in §3 führte sie je Datei veraltet (V-7). (d) Die
  Zahl der getaggten
  Fälle der Persistenz war 38 beim Implementer und 32 bei Verifikation und Planner; sie unterscheiden sich im Filter
  (Regel 10 gilt weiter).
- **Folge-Slices dieser Closure** (beide in `open/`, in den Wellen geführt; wenige Träger, keiner je Befund):
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  (wave-004-kern, Architect: acht Stellen, elf Fälle, `SPEC-441`, `SPEC-382`, `SPEC-383`, `SPEC-387`, `SPEC-403`,
  `SPEC-128`, `SPEC-236`, `SPEC-446`, `SPEC-256`, `SPEC-470`; Abweichungen 1 bis 6, V-2, V-3, V-5, Bereichsregeln
  der Outbox)
  und
  [slice-449](../done/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md)
  (wave-011-testabdeckung, Test-Slice: 68 Bestandsfälle ohne Tag, 56 ohne Kennung und 12 in Dateien mit Kennung).
  Kein offener Slice nimmt den Gegenstand auf: slice-440, slice-444 und slice-446 führen andere Module und andere
  Stellen der Spezifikation (keine der acht Stellen steht in ihren Plänen), slice-445 führt vier andere Module mit
  eigenem Start (slice-307 bis slice-309), und 85 plus 68 Fälle verlangten zwei Läufe unter einem Plan (§4 von
  slice-445 sieht in diesem Fall die Teilung nach Modulen vor; Vorbild: slice-447 für `blf-testing`). Die Welle führt
  slice-448 in `wave-004-kern` §4 und slice-449 in `wave-011-testabdeckung` §4 und §5.
- **Steering-Loop-Eintrag (Lerneintrag):** Geschärfte Regel 9 für einen Nachtag-Slice, `liegt in`
  `docs/plan/planning/wave-011-testabdeckung.md` §5 (Regel 9, geschärft, im Eintrag „seit slice-419“) · seit
  slice-419: (9, geschärft) Der Lauf nennt in seinem Bericht je Satz, der die Spezifikation verneint („gilt so im
  Code“, „legt … nicht fest“, „nennt … nicht“, „schweigt“), die Suchbegriffe, mit denen er `spec/specification.md`
  durchsucht hat; zu ihnen gehören neben Stichwort, Fehlercode und Operation der Typ-, Feld- und Spaltenname des
  Gegenstands und die Wirkung, die der Fall verneint; Review und Verifikation halten die Liste gegen eine Suche nach
  diesen Wendungen im Diff (F-1, F-2, F-3, V-2). Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure der
  Welle `wave-011-testabdeckung`. Keine neue Regel: Die Klasse „Tag nennt mehr, als der Fall prüft“ (V-3) tragen Regel 3
  und 9, die Wiederkehr der Klassen in der Nachrunde Regel 11 (die Nacharbeit zu F-1 bis F-4 ersetzte keinen Tag).
  Benannte Spec-Lücken: acht Stellen in slice-448.
- **Beobachtungs-Register:** Evidence `slice-419.md` in `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`
  (jetzt 8 Dateien), `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (jetzt 6),
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (jetzt 13), `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
  (jetzt 3, Träger slice-449), `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (jetzt 3) und
  `BEO-ALL/plan-tabelle-neben-dem-code` (jetzt 28). Keine Evidence zu
  `BEO-ALL/klassenkommentar-mit-kennung-bindet-seine-faelle`: Regel 8 hielt, kein Fall verlor beim Umformen den
  Nachweis ohne Entscheidung.
- **Belege:** Läufe des Implementers auf dem Kopf `c814ee360` und davor: `make spec-abdeckung` Exit 0 (1065 Fälle mit
  Kennung, 0 Befunde), `make gates` Exit 0 (auf dem Stand vor dem Stempel-Commit), `make integration-test` 5 PASS,
  `make stempel-check` Exit 0; Läufe der Verifikation auf `4e863cf87`: `make umzugsbilanz` PASS (2309 gegen 2309),
  `make stempel-check`, `make solid-check` Exit 0 (0 FAIL), `make spec-abdeckung` Exit 0 (Matrix byte-gleich).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
