# Slice slice-449: Bestandsfälle ohne Kennung von blf-api, blf-persistence-postgresql und blf-archive-postgresql taggen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1 und Nr. 5) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Zweig `slice-449`).

**Autor:** Claude (Planner, Closure von
[slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Bestandsfall von `blf-api`, `blf-persistence-postgresql` und `blf-archive-postgresql` (Quellsatz
`src/test`), den ein Satz der Spezifikation trägt und der nach slice-419 keinen Tag trägt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, mit der Nummer, die der
Wortlaut der Festlegung trägt; ein Fall, den kein Satz trägt, steht mit Grund in §7. Der Bestand nach slice-419: 74 von
158 Fällen ohne Tag (Messung aus `build/spec-abdeckung/faelle.tsv` nach `make spec-abdeckung`; der Lauf misst beim
Start neu). Davon gehören nicht in diesen Slice: sechs Fälle, die ein Ist ohne Festlegung festschreiben oder deren
Lesart offen ist (Träger
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md):
„Entwurf eines anderen Mandanten“, „Textform der Eingaben der Laufzeit“, „limit 0 und darunter“, die Abweisung in
`BindTest`, „Schemaergänzung braucht mindestens eine Tabelle“, „Outbox-Bereichsregeln“); es bleiben 68: 56 in neun
Dateien, deren Kommentar der Basis von slice-419 keine Kennung nannte, und 12 in Dateien mit Kennung.

Kandidaten, nach Dateiname und Fallname gelesen (Stand slice-419), **nicht** gegen die Rümpfe; der Lauf liest jeden
Rumpf, bevor er den Tag setzt, und sucht die Stelle nach Stichwort, Fehlercode, Operation, Typ- und Spaltenname und
der Wirkung, die der Fall verneint (wave-011-testabdeckung §5, Regel 9):

- `AuditEventDraftTest` (13), `AuditIdentityChangesTest` (13), `AuditSourceAndTargetChangesTest` (14): Kettenkennung,
  Aktionen und Referenzen der Audit-Ereignisse (`SPEC-123`, `SPEC-441` Nr. 7 und die Festlegungen der Audit-Gruppen).
- `RecalculationJobTest` (2): Paketkennungen der Aktivierungsursachen und ihre Bindung an den Regelstand.
- `CommandRecordJsonTest` (2): gespeicherte Fragen des Befehlsprotokolls (Reihenfolge, Ressourcenkennungen, Abweisung
  vorgeschlagener Attributwerte).
- `PersistenceSettingsTest` (3): Grundeinstellung und Untergrenzen mit `INSTALLATION_CONFIGURATION_INVALID`.
- `PostgresPolicyBudgetTest` (2), `PostgresUnitOfWorkTest` (4): Transaktionsträger, `CONFLICT` und `UNAVAILABLE`,
  Vorrat der Verbindungen (`SPEC-441` Nr. 1 und Nr. 2).
- `PostgresVaultSetupTest` (3): zulässige Bezeichner der Einrichtung des Tresors (`SPEC-236`).
- Die zwölf Fälle in Dateien mit Kennung: `PostgresConnectionPoolTest` 8 (zweites `close`, `abort`, nach `close`,
  Unterbrechung, Öffnen scheitert zweimal, nach dem Schließen, Ausnahme unverpackt; `SPEC-441` Nr. 2 h) (1) bis (3)
  nennt nach der Lesung von Review und Verifikation keinen dieser Zweige), `ErrorCodeTest` 2 (Namensform und Meldung
  der Codes), `CauseSetTest` 1 („gleich sind zwei `CauseSet` …“, `SPEC-402` Nr. 1), `BindTest` 1 („Text, Zahl und
  Wahrheitswert werden gebunden“).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix.
- Kein Tag für einen Fall, dessen Rumpf eine Festlegung nicht prüft, und keiner für einen Fall, der das Ist
  festschreibt, wo die Spezifikation schweigt — der Fall bleibt ohne Tag und steht mit Grund in §7; die Entscheidung
  darüber trägt der Architect (slice-448 für die sechs Fälle oben).
- Keine neuen Sätze in der Spezifikation — eine Lücke der Spezifikation ist Sache des Architects; der Slice nennt sie
  in §7 mit Träger.
- Keine Tags in den vier Hilfsdateien ohne Fall der Persistenz und keine Änderung der Fälle mit Tag aus slice-419 — sie
  sind gelesen; die fünf Fälle mit Tag und offener Lesart (Träger slice-448) ändert allein jener Slice.
- Keine Fälle des Quellsatzes `src/integration` dieser Module — die tragen slice-426 bis slice-428.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung folgt der Closure des letzten
  Nachtag-Slice.
- Kein Umbenennen von Fällen — ein umbenannter Fall wäre für `make umzugsbilanz` ein Wegfall.
- Keine Aufnahme in
  [slice-445](../in-progress/slice-445-bestandsfaelle-ohne-kennung-von-rules-catalog-process-und-security-taggen.md)
  — sein Plan, seine
  Dateitabelle und seine Kandidatenliste führen vier andere Module, sein Start hängt an anderen Slices
  (slice-307 bis slice-309), und 85 plus 68 Fälle verlangten zwei Läufe unter einem Plan; §4 von slice-445 sieht in
  diesem Fall die Teilung nach Modulen vor.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zuordnen: Jeder Fall der Gegenstandsliste in §3 (68 Fälle) trägt einen `@spec`-Tag mit der Nummer, die der
      Wortlaut der Festlegung trägt, oder steht in §7 mit Grund (kein Satz trägt ihn · der Rumpf prüft ihn nicht); die
      Liste der Kandidaten aus §1 ist abgearbeitet.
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

Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen hier: Der Slice schreibt keinen Fall, er formt
Kommentare um; das Review hält die Zuordnung Tag → Festlegung gegen den Wortlaut.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/test/` (sechs Dateien der Tabelle unten) | update | 45 Bestandsfälle: KDoc mit `@spec`, soweit ein Satz sie trägt |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (sieben Dateien der Tabelle unten) | update | 23 Bestandsfälle, wie oben |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Dateien des Gegenstands, gemessen am Kopf von slice-419 (`c814ee360`; Fälle: Zeilen mit `@Test`, `@TestFactory`,
`@ParameterizedTest` oder `@RepeatedTest`; Fälle mit Tag aus `build/spec-abdeckung/faelle.tsv`):

| Modul | Datei | Fälle | ohne Tag | Stand der Kennung |
|---|---|---|---|---|
| blf-api | `AuditEventDraftTest.kt` | 13 | 13 | keine Kennung der Basis |
| blf-api | `AuditIdentityChangesTest.kt` | 13 | 13 | keine Kennung der Basis |
| blf-api | `AuditSourceAndTargetChangesTest.kt` | 14 | 14 | keine Kennung der Basis |
| blf-api | `RecalculationJobTest.kt` | 2 | 2 | keine Kennung der Basis |
| blf-api | `CauseSetTest.kt` | 10 | 1 | Datei mit Tags |
| blf-api | `ErrorCodeTest.kt` | 7 | 2 | Datei mit Tags |
| blf-persistence-postgresql | `CommandRecordJsonTest.kt` | 2 | 2 | keine Kennung der Basis |
| blf-persistence-postgresql | `PersistenceSettingsTest.kt` | 3 | 3 | keine Kennung der Basis |
| blf-persistence-postgresql | `PostgresPolicyBudgetTest.kt` | 2 | 2 | keine Kennung der Basis |
| blf-persistence-postgresql | `PostgresUnitOfWorkTest.kt` | 4 | 4 | keine Kennung der Basis |
| blf-persistence-postgresql | `PostgresVaultSetupTest.kt` | 3 | 3 | keine Kennung der Basis |
| blf-persistence-postgresql | `PostgresConnectionPoolTest.kt` | 19 | 8 | Datei mit Tags |
| blf-persistence-postgresql | `BindTest.kt` | 2 | 1 | Datei ohne Tag; der zweite Fall: slice-448 |

Summe: 68 Fälle in 13 Dateien (45 in `blf-api`, 23 in der Persistenz); `blf-archive-postgresql` trägt keinen Fall
ohne Tag.

Erwartete Festlegungen je Datei (Messung im Arbeitsbaum von slice-449: dieselben Zahlen wie in der Tabelle; 74 Fälle
ohne Tag, davon 6 bei slice-448, bleiben 68):

| Datei | ohne Tag | erwartete Festlegungen |
|---|---|---|
| `AuditEventDraftTest.kt` | 13 | SPEC-123, -301 Nr. 4, -227, -267 Nr. 11, -336, -352, -403, -411, -429, -492, -222 |
| `AuditIdentityChangesTest.kt` | 13 | SPEC-123, -341 Nr. 3, -349 Nr. 3, -239, -241, -484, -501 |
| `AuditSourceAndTargetChangesTest.kt` | 14 | SPEC-123, -366 Nr. 3, -359, -408 Nr. 9, -357, -483 Nr. 9 |
| `RecalculationJobTest.kt` | 2 | SPEC-463 Nr. 1 a) für den ersten Fall |
| `CauseSetTest.kt` | 1 | keine; die Gleichheit steht nicht in SPEC-402 Nr. 1 |
| `ErrorCodeTest.kt` | 2 | keine; die Namensform hält `make usability-check` nicht in diesem Repo, die Meldung steht nicht |
| `CommandRecordJsonTest.kt` | 2 | SPEC-443 Nr. 4 und Nr. 8 |
| `PersistenceSettingsTest.kt` | 3 | SPEC-514, -515, -530; der dritte Fall (Meldung) ohne |
| `PostgresPolicyBudgetTest.kt` | 2 | SPEC-382 Nr. 1 b) für den ersten Fall |
| `PostgresUnitOfWorkTest.kt` | 4 | SPEC-441 Nr. 2 a), d), h) |
| `PostgresVaultSetupTest.kt` | 3 | keine; die Form der Bezeichner steht nicht in der Spezifikation |
| `PostgresConnectionPoolTest.kt` | 8 | keine; SPEC-441 Nr. 2 h) nennt diese Zweige nicht |
| `BindTest.kt` | 1 | keine; die JDBC-Bindung steht nicht in der Spezifikation |

Die Zuordnung ist vor dem Lesen der Rümpfe geschätzt; was der Rumpf nicht trägt, bleibt ohne Tag.

Fälle ohne Tag (21 im Slice nach dem Review; zwei weitere sind getaggt), Grund und gesuchte Begriffe
in `spec/specification.md`:

| Datei | Fall | Grund | Suchbegriffe |
|---|---|---|---|
| `AuditEventDraftTest.kt` | zwei Fälle zu den JVM-Konstruktoren | Kein Satz nennt die JVM-Konstruktoren; der Stand von `make port-signaturen-check` ist nach SPEC-532 Anm. 7 Nr. 1 keine Kompatibilitätsaussage | „Konstruktor“, „JVM“, „Defaultmaske“, „Kompatibilitätsaussage“ |
| `AuditIdentityChangesTest.kt` | JVM-Konstruktoren | wie oben | wie oben |
| `AuditSourceAndTargetChangesTest.kt` | JVM-Defaultkonstruktor | wie oben | wie oben |
| `CauseSetTest.kt` | Gleichheit zweier `CauseSet` | SPEC-402 Nr. 1 nennt das Vereinigen, nicht die Gleichheit | „CauseSet“ mit „gleich“, „Gleichheit“, „Reihenfolge“ |
| `ErrorCodeTest.kt` | Namensform der Codes | SPEC-204 Nr. 2 verlangt `[A-Z][A-Z0-9_]*` und nennt `make usability-check`; das Target gibt es in diesem Repo nicht, den Satz trägt kein Wächter und kein Fall; der Fall prüft ein anderes Muster | „usability-check“, „[A-Z]“, „Bezeichner“ |
| `ErrorCodeTest.kt` | `BlfException` ohne Meldung | Kein Satz nennt die Standardmeldung | „BlfException“, „Meldung“ |
| `RecalculationJobTest.kt` | Aktivierungsursache gehört zum Paket des Regelstands | SPEC-004 i) nennt das Paket der `ruleVersion` und legt die Gleichheit nahe, sagt sie nicht | „Aktivierungsursache“, „packageId“, „ruleVersion“ |
| `PersistenceSettingsTest.kt` | Meldung nennt den Wert | Kein Satz nennt den Inhalt der Meldung | „Meldung nennt“, „IllegalArgumentException“, „Programmfehler“ |
| `PostgresVaultSetupTest.kt` | drei Fälle | Die Form der Bezeichner der Einrichtung steht nicht in der Spezifikation | „Bezeichner“, `[a-z][a-z0-9_]`, „Betreiber-DDL“, „PostgresVaultSetup“, „Injection“, „Eigentümerrolle“, „Laufzeitrolle“, „Quellschema“ |
| `PostgresConnectionPoolTest.kt` | acht Fälle | SPEC-441 Nr. 2 h) (1) bis (3) nennt diese Zweige nicht | „Vorrat“, „abort“, „Leihe“, „verliehen“, „Ersatzverbindung“, „schließt“, „Verbindungsquelle“ |
| `BindTest.kt` | erster Fall | Die Bindung der JDBC-Werte steht nicht in der Spezifikation | „bind“, „bigint“, „boolean“, „TypedValue“ |


- Vorgehen nach Nr. 5 der ADR, je Datei, ohne neue Fälle. Vor dem ersten Tag misst der Lauf die Zahlen neu und trägt
  je Datei die Zeile „Datei, Fälle ohne Tag, erwartete Festlegungen“ in diese Liste nach.
- Das Review liest jeden neuen Tag gegen den Wortlaut der Festlegung und den Rumpf (`AGENTS.md` §3.7, letzter Absatz).
- Kosten der Läufe: Ein Kommentar in `src/test` ändert den Hash der Einheit des Moduls und jeder Einheit, die das
  Projekt im Klassenpfad nennt (`docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks); `make gates` schreibt
  die Stempel, `make stempel-check` nennt eine Integrationseinheit ohne gültigen Stempel.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) liegt in
`done/` und ist auf `main` gemergt (Tags und KDocs der Dateien aus §3 stehen dort), und kein Slice in `in-progress/`
ändert Testdateien dieser Module in großem Umfang (Ort: die Pläne in `in-progress/`, insbesondere
[slice-338](../open/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md) bis
[slice-340](../open/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md),
[slice-347](../open/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md) bis
[slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) und
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md),
der `PostgresConnectionPoolTest` und `BindTest` mit diesem Slice teilt).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehr als die Hälfte der Fälle verlangt ein Urteil, das der Wortlaut nicht trägt,
  oder der Lauf trägt `blf-api` und die Persistenz nicht in einem Zug; dann teilt der Planner nach Modulen
  (`blf-api` 45 Fälle in sechs Dateien, Persistenz 23 in sieben), und jede Stelle ohne tragenden Satz geht mit Nummer
  an den Architect (Ort: §7).
- `in-progress` → `open` (blockiert): Einer der Slices aus der Start-Bedingung ändert Testdateien aus §3 in großem
  Umfang und hält `in-progress/`.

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

- Ein Tag, der einen Fall für eine Festlegung zählt, die sein Rumpf nicht prüft: Die Kandidaten des Plans sind nach dem
  Namen gelesen, nicht gegen die Rümpfe; der Lauf liest den Rumpf zuerst, das Review jeden neuen Tag.
- Ein Kommentar, der die Spezifikation verneint, ohne dass der Lauf sie nach Typ-, Spaltenname und Wirkung gesucht hat
  (`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`): Der Lauf nennt die Suchbegriffe je verneinendem Satz
  in seinem Bericht.
- Der Slice ändert den Eingang vieler Einheiten (§3, Kosten der Läufe); `make gates` fährt sie alle.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet
  (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`): Ein Merge-Konflikt dort wird nie von Hand gelöst, die Matrix wird
  neu erzeugt.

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
`BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` — die Klasse dieses Slice;
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — Regel 9 der Welle gilt für jede Verneinung der
Spezifikation; `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das
Review liest ihn gegen den Wortlaut; `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem
letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
