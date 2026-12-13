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
[slice-426](../open/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) bis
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

- [ ] Umformen: Die Testquellen von `blf-api`, `blf-persistence-postgresql` und `blf-archive-postgresql` nennen keine
      Kennung aus Lastenheft oder Spezifikation mehr allein im Kommentar, wo der Fall sie prüft; jede Ausnahme
      (Kennung ohne Prüfung, Fall ohne Kennung) steht mit Datei in §7.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
      stempel-check` nennt keine Einheit ohne gültigen Stempel; `make umzugsbilanz` meldet keinen Wegfall.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `blf-persistence-postgresql` (Unit) | [slice-338](../open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md), [slice-339](../open/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md), [slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md), [slice-347](../open/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md), [slice-348](../open/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md), [slice-349](../open/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md), [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) | Fälle der Dateien, die diese Slices nicht anfassen | jetzt für die Dateien ohne offenen Test-Slice; sonst nach dessen Closure |
| `blf-archive-postgresql` (Unit) | [slice-341](../open/slice-341-postgresql-archiv-abdecken.md) | Fälle, die heute keinen Tag tragen | jetzt |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über den
Verzeichnissen `src/test` von `blf-api`, `blf-persistence-postgresql` und `blf-archive-postgresql` (`.kt` und `.java`);
Fälle sind die Zeilen mit `@Test`, `@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen
die `LH-`, `SPEC-` und Katalog-Kennungen im Text der Datei. Summe: 27 Dateien mit Fall (158 Fälle), davon 1 mit `@spec`
(5 Fälle), 17 mit Kennung im Kommentar (97) und 9 ohne Kennung (56); 4 Hilfsdateien ohne Fall. Der Lauf misst am Start
neu (Schritt 12 von `implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit
nach. Messung am Start (2026-12-13, `git ls-files` und `grep` über die drei Quellsätze): Dateiliste, 31 Dateien, und
Fälle je Datei (158) stimmen mit der Tabelle überein; §1 und DoD bleiben. Die Spalte „erwartete Festlegungen“ nennt den
Stand nach dem Umformen; der Lauf hat jede Stelle der Spezifikation vor dem Tag gelesen.

| Modul | Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|---|
| blf-api | `BuildNachweisTest.kt` | 2 | 0 | SPEC-199 | SPEC-199 an beiden Fällen |
| blf-api | `AuditEventDraftTest.kt` | 13 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-api | `AuditIdentityChangesTest.kt` | 13 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-api | `AuditSourceAndTargetChangesTest.kt` | 14 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-api | `AuditVerificationTest.kt` | 5 | 0 | SPEC-222 | SPEC-222 Nr. 4 (4 Fälle), SPEC-482 Nr. 5 (1 Fall) |
| blf-api | `CauseSetTest.kt` | 10 | 0 | SPEC-402 | SPEC-402 Nr. 2, 3 e), 5, SPEC-454 Nr. 11, SPEC-451 Nr. 7, SPEC-457 an 9 Fällen; 1 Fall ohne Tag |
| blf-api | `CommandRejectedTest.kt` | 2 | 0 | SPEC-401 | SPEC-401 Nr. 3 e) an beiden Fällen |
| blf-api | `EntryTypesTest.kt` | 6 | 0 | SPEC-403 SPEC-428 | SPEC-428 Nr. 1 und 6, SPEC-403 Nr. 3 an 5 Fällen; 1 Fall ohne Tag |
| blf-api | `ErrorCodeTest.kt` | 7 | 0 | SPEC-238 SPEC-292 SPEC-302 SPEC-346 SPEC-358 SPEC-501 | SPEC-358, 302, 292, 238, 346, 501, 350, 345, 120, 368 an 5 Fällen; 2 Fälle ohne Tag |
| blf-api | `PolicyQueryTypesTest.kt` | 8 | 0 | SPEC-387 | SPEC-387 Nr. 1, 9 an allen 8 Fällen |
| blf-api | `ProcessAdvanceTest.kt` | 3 | 0 | SPEC-454 | SPEC-454 Nr. 1 an allen 3 Fällen |
| blf-api | `RecalculationJobTest.kt` | 2 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-api | `ResourceTest.kt` | 2 | 0 | SPEC-382 SPEC-383 | SPEC-382 Nr. 1 h), SPEC-383 |
| blf-api | `SecretValueTest.kt` | 5 | 5 | SPEC-095 | Tags vorhanden; unverändert (1 Fall ohne Tag) |
| blf-api | `TypeDeclarationTest.kt` | 4 | 0 | SPEC-253 | SPEC-253 Nr. 12 und Nr. 4 an allen 4 Fällen |
| blf-persistence-postgresql | `BindTest.kt` | 2 | 0 | SPEC-001 | kein Tag: SPEC-001 sagt das Binden nicht; Ist-Satz |
| blf-persistence-postgresql | `CommandRecordJsonTest.kt` | 2 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-persistence-postgresql | `DdlFixtureQuellen.kt` | 0 | — | SPEC-542 | kein Fall, kein Tag-Ziel |
| blf-persistence-postgresql | `DdlFixtureTest.kt` | 7 | 0 | SPEC-542 | SPEC-542 Anm. 10 Nr. 8 a) an der Klasse |
| blf-persistence-postgresql | `Kettenglieder.kt` | 0 | — | SPEC-123 | kein Fall, kein Tag-Ziel |
| blf-persistence-postgresql | `PersistenceSettingsTest.kt` | 3 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-persistence-postgresql | `PostgresAuditLogTest.kt` | 7 | 0 | SPEC-123 SPEC-441 | SPEC-441 Nr. 7, SPEC-123 an 6 Fällen; 1 Fall ohne Tag |
| blf-persistence-postgresql | `PostgresConnectionPoolTest.kt` | 19 | 0 | SPEC-441 | SPEC-441 Nr. 2 h) an 11 Fällen; 8 Fälle ohne Tag |
| blf-persistence-postgresql | `PostgresPolicyBudgetTest.kt` | 2 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-persistence-postgresql | `PostgresSchemaTest.kt` | 8 | 0 | SPEC-254 SPEC-256 SPEC-470 | SPEC-256, 254, 470, 446, 253 an 6 Fällen; 2 Fälle ohne Tag |
| blf-persistence-postgresql | `PostgresUnitOfWorkTest.kt` | 4 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-persistence-postgresql | `PostgresVaultSetupTest.kt` | 3 | 0 | — | keine; Fälle ohne Kennung bleiben (§1) |
| blf-persistence-postgresql | `Principalpaar.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| blf-persistence-postgresql | `Provisionierungsauftrag.kt` | 0 | — | SPEC-451 | kein Fall, kein Tag-Ziel |
| blf-persistence-postgresql | `RecordErasureTest.kt` | 3 | 0 | SPEC-446 | SPEC-446 Nr. 3 i) an 2 Fällen; 1 Fall ohne Tag |
| blf-archive-postgresql | `ArchiveSchemaFixtureTest.kt` | 2 | 0 | SPEC-542 | SPEC-542 Anm. 10 Nr. 8 a) an der Klasse |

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
