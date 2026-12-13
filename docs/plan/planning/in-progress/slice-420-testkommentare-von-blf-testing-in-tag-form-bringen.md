# Slice slice-420: Testkommentare von blf-testing in Tag-Form bringen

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

**Verantwortlich:** Claude (Zweig `slice-420`).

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

**Ziel:** Jede Kennung aus Lastenheft und Spezifikation, die ein Kommentar der Testquellen (`src/test`) von
`blf-testing` (mit dem Verbraucher-Projekt unter `blf/testing/blf-testing/verbraucher`) heute nennt, steht in der
Tag-Form nach [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, wo der Fall
sie prüft. Der Bestand liegt bei 52 Testdateien mit 261 Fällen, davon zwei Dateien mit 19 Fällen schon mit `@spec`, 38
mit Kennung im Kommentar (195 Fälle) und zwölf Dateien ohne Kennung (47 Fälle); dazu das Verbraucher-Projekt mit einem
Fall. Die Fälle des Vertragsberichts (`ruleId`) brauchen keinen Tag
([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 b)); ein Tag an einem Fall
der Tests des Testkits nennt, was der Fall des Testkits selbst prüft.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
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

- [ ] Umformen: Die Testquellen von `blf-testing` (mit dem Verbraucher-Projekt unter
      `blf/testing/blf-testing/verbraucher`) nennen keine Kennung aus Lastenheft oder Spezifikation mehr allein im
      Kommentar, wo der Fall sie prüft; jede Ausnahme (Kennung ohne Prüfung, Fall ohne Kennung) steht mit Datei in §7.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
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
| Testquellen (`src/test`) von `blf-testing` (mit dem Verbraucher-Projekt unter `blf/testing/blf-testing/verbraucher`) | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `blf-testing` | [slice-407](../open/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md), [slice-415](../open/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md), Slices aus wave-004-kern, die Vertragsfälle ändern | Fälle der Dateien, die diese Slices nicht anfassen | jetzt für Dateien ohne offenen Test-Slice |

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
Je Datei (Stand nach der Umformung; Fälle gezählt nach `@Test`, `@TestFactory`; die letzte Zeile ist das
Verbraucher-Projekt):

| Datei | Fälle | Festlegungen (Tags) |
|---|---|---|
| `AuditDrivingViolationTest.kt` | 2 | keine |
| `AuditIssuerKeyRecordTest.kt` | 5 | `SPEC-445`, `SPEC-480 Nr. 6 f)`, `SPEC-480 Nr. 6 f) (1)`, `SPEC-480 Nr. 6 f) (2)` |
| `AuditPruefoperationTest.kt` | 20 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), `SPEC-193`, `SPEC-207`, `SPEC-222 Nr. 2 c)`, `SPEC-222 Nr. 3`, `SPEC-222 Nr. 4 b)`, `SPEC-222 Nr. 4 b) (1)`, `SPEC-222 Nr. 4 b) (2)`, `SPEC-222 Nr. 4 e)`, `SPEC-222 Nr. 4 f)`, `SPEC-222 Nr. 4 g)`, `SPEC-222 Nr. 4 h)`, `SPEC-222 Nr. 5`, `SPEC-222 Nr. 6 a)` |
| `AuditViolationTest.kt` | 3 | `SPEC-299 Nr. 2 c)` |
| `BackgroundWorkOwnershipTest.kt` | 4 | `SPEC-486 Nr. 4` |
| `BrokerMessageIntakeTest.kt` | 4 | `SPEC-402 Nr. 3 e)`, `SPEC-402 Nr. 3 g)`, `SPEC-402 Nr. 3 h)`, `SPEC-429 Nr. 6`, `SPEC-429 Nr. 9 c)` |
| `ContractGateTest.kt` | 11 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), `POL-E2E-019`, `SPEC-081`, `SPEC-299 Nr. 2 c)` |
| `ContractReportTest.kt` | 9 | `SPEC-081`, `SPEC-087` |
| `ContractViolationTest.kt` | 4 | `SPEC-299 Nr. 2 c)` |
| `DrivingViolationTest.kt` | 4 | `SPEC-299 Nr. 2 c)` |
| `EmbeddedRelationCommandTest.kt` | 1 | `SPEC-440 Nr. 5 l)`, `SPEC-440 Nr. 5 m)` |
| `EngineContractViolationTest.kt` | 3 | `SPEC-299 Nr. 2 c)` |
| `EngineContractsTest.kt` | 8 | keine |
| `EntryViolationTest.kt` | 4 | `SPEC-299 Nr. 2 c)` |
| `HelpersVisibilityTest.kt` | 1 | `SPEC-299 Nr. 2 e)` |
| `KennungOrderTest.kt` | 3 | `SPEC-441 Nr. 4 e)`, `SPEC-484 Nr. 3` |
| `LocalRelationSchedulingTest.kt` | 1 | keine |
| `ManualContractClockTest.kt` | 5 | keine |
| `MemoryDoublesTest.kt` | 5 | keine |
| `ModelRecalculationTest.kt` | 4 | `SPEC-386 Nr. 4 e)`, `SPEC-441 Nr. 6 i)` |
| `ModellKatalogTest.kt` | 8 | `SPEC-041 d)`, `SPEC-041 e)`, `SPEC-041 g) (4)`, `SPEC-041 i)`, `SPEC-384 Nr. 3`, `SPEC-384 Nr. 4 e)`, `SPEC-384 Nr. 5`, `SPEC-384 Nr. 6 c)`, `SPEC-387 Nr. 10 c)` |
| `ModuleScopeViolationTest.kt` | 1 | keine |
| `NumericRecalculationTest.kt` | 3 | keine |
| `ObjectCommandBoundaryTest.kt` | 2 | keine |
| `ObjectPortBlockDeletionTest.kt` | 2 | `SPEC-441 Nr. 6 i)` |
| `ObjectPortDeletionReplayTest.kt` | 3 | `SPEC-443 Nr. 7` |
| `ObjectPortKernelContractTest.kt` | 1 | keine |
| `ObjectPortMutationBoundaryTest.kt` | 16 | keine |
| `ObjectPortViolationTest.kt` | 5 | `SPEC-299 Nr. 2 c)` |
| `OperatorBindingAdoptionTest.kt` | 3 | `SPEC-357`, `SPEC-357 Nr. 7` |
| `OperatorBindingOperationsTest.kt` | 23 | `SPEC-300 Nr. 3 b)`, `SPEC-300 Nr. 3 d)`, `SPEC-301 Nr. 6 a)`, `SPEC-357 Nr. 2`, `SPEC-357 Nr. 2 a)`, `SPEC-357 Nr. 3`, `SPEC-357 Nr. 4`, `SPEC-357 Nr. 4 h)`, `SPEC-357 Nr. 5`, `SPEC-357 Nr. 6`, `SPEC-357 Nr. 7 c)`, `SPEC-366 Nr. 3 b)`, `SPEC-366 Nr. 8`, `SPEC-441 Nr. 2 e)`, `SPEC-441 Nr. 2 g)`, `SPEC-445` |
| `PolicyQueryAnswerViolationTest.kt` | 3 | `SPEC-299 Nr. 2 c)` |
| `PolicyQueryViolationTest.kt` | 3 | `SPEC-299 Nr. 2 c)` |
| `PolicyViolationTest.kt` | 4 | `SPEC-299 Nr. 2 c)` |
| `ProcessInstanceQueriesTest.kt` | 1 | `SPEC-491` |
| `ProcessWorkTest.kt` | 3 | `SPEC-454 Nr. 4`, `SPEC-454 Nr. 7`, `SPEC-462 Nr. 6 e)`, `SPEC-486 Nr. 1 b)` |
| `PseudonymKeyStoreTest.kt` | 2 | `SPEC-236 Nr. 4 c)`, `SPEC-236 Nr. 4 d)`, `SPEC-236 Nr. 5`, `SPEC-236 Nr. 7 a)`, `SPEC-236 Nr. 7 b)` |
| `PseudonymSchluesselstandTest.kt` | 8 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), `SPEC-236 Nr. 4 b)`, `SPEC-236 Nr. 4 c)`, `SPEC-236 Nr. 4 d)`, `SPEC-236 Nr. 5`, `SPEC-441 Nr. 2 g)` |
| `PseudonymSiegelTest.kt` | 15 | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), `SPEC-236 Nr. 3`, `SPEC-236 Nr. 4 d)`, `SPEC-236 Nr. 5`, `SPEC-236 Nr. 7 a)`, `SPEC-236 Nr. 7 b)`, `SPEC-236 Nr. 7 d)`, `SPEC-244`, `SPEC-441 Nr. 2 g)` |
| `PseudonymTypesTest.kt` | 3 | `SPEC-411 Nr. 1`, `SPEC-484` |
| `PseudonymViolationTest.kt` | 5 | `SPEC-236 Nr. 1 b)`, `SPEC-299 Nr. 2 c)` |
| `RecalculationAuthorsTest.kt` | 3 | `SPEC-386 Nr. 4 e)`, `SPEC-386 Nr. 8 b)` |
| `RecalculationBlockBaselineTest.kt` | 7 | `SPEC-386 Nr. 9 a)`, `SPEC-386 Nr. 9 a) (2)`, `SPEC-388 Nr. 1 d)` |
| `RecalculationCatchupTest.kt` | 2 | `SPEC-402 Nr. 3 c)`, `SPEC-486 Nr. 1` |
| `RecordProbeTest.kt` | 6 | `SPEC-441 Nr. 9`, `SPEC-446 Nr. 2` |
| `RelationPathRecalculationTest.kt` | 2 | keine |
| `RestoreNoticeTest.kt` | 2 | `SPEC-428 Nr. 6` |
| `RuleActivationRejectionTest.kt` | 1 | `SPEC-457 Nr. 3` |
| `RulePackageRejectionTest.kt` | 2 | `SPEC-041 e)`, `SPEC-041 h)` |
| `StoredAuditVerifierTest.kt` | 10 | `SPEC-222 Nr. 4`, `SPEC-222 Nr. 4 b)`, `SPEC-222 Nr. 4 c)`, `SPEC-222 Nr. 4 e)`, `SPEC-222 Nr. 4 f)`, `SPEC-222 Nr. 4 g)`, `SPEC-222 Nr. 4 h)`, `SPEC-222 Nr. 5 d)`, `SPEC-222 Nr. 6`, `SPEC-482 Nr. 7`, `SPEC-482 Nr. 9` |
| `TenantAllowlistCatalogTest.kt` | 10 | `SPEC-041 d)`, `SPEC-041 e)`, `SPEC-336 Nr. 1`, `SPEC-336 Nr. 2`, `SPEC-336 Nr. 3`, `SPEC-336 Nr. 4`, `SPEC-336 Nr. 5` |
| `TypedOnlyStoreContractTest.kt` | 1 | keine |
| `Vertragsprobe.kt` | 1 | keine |

- Messung am Start: Zahl der Dateien, Fälle und Kennungen je Modul, mit `grep` über die Quellen; trägt der Lauf sie
  nicht, teilt der Planner nach Modulen (§4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und sein Selbsttest liegen auf `main`;
[slice-407](../open/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md) liegt in `open/` und
ändert Testquellen von `blf-testing`; er hält diesen Slice nicht auf, solange er nicht in `in-progress/` liegt. Kein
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

- **Stand der Closure:** Der Slice bleibt in `in-progress/`, bis die Auflage V-4 (unten) erfüllt ist: ein Fall trägt
  einen Tag zu wenig (`@spec SPEC-314 Nr. 4 c)` an „beide gespeicherten Governance-Rohformen …“,
  `StoredAuditVerifierTest`), ein Kommentar, den der Planner nicht schreibt. Danach laufen `make test`, `make
  spec-abdeckung` und `make gates` neu; die Zahlen unten ändern sich um einen Fall mit Tag (191 → 192) und eine Zeile
  der Matrix. Alles andere der Closure steht.
- **Gegenstand und Ergebnis:** Die Testquellen von `blf-testing` nennen ihre Kennungen in Tag-Form, wo der Fall sie
  prüft. Der Diff von der Basis (`fbd559d84`, Anspruchs-Commit) bis zum Kopf des Implementers (`f06dd72fd`) ändert in
  `blf/testing/blf-testing` allein Kommentare und KDoc: Vergleich der Quellen ohne Kommentare und Leerraum 40 von 40
  Dateien gleich (eigenes Skript des Planners, String-bewusst für Raw-Strings und `${…}`-Vorlagen; an einer
  eingefügten Zeile Code und an einem geänderten Zeichen in einem Literal mutationsgeprüft, beide erkannt), `make
  umzugsbilanz` 2309 gegen 2309 Fälle, 0 Befunde (auf dem Stand nach dem Merge von `main`). Kein Fall ist umbenannt,
  keine Assertion geändert, keine Datei neu, gelöscht oder umbenannt; Review und Verifikation fanden dasselbe.
- **Zahlen:** Quelle der Dateien und Fälle: `@Test` und `@TestFactory` der Basis, `git grep -cE
  '^\s*@(Test|TestFactory)\b' fbd559d84 -- blf/testing/blf-testing/src/test blf/testing/blf-testing/verbraucher`:
  262 (52 Dateien mit 261 Fällen unter `src/test`, dazu das Verbraucher-Projekt mit 1 Fall). Fälle mit Tag nachher
  aus `build/spec-abdeckung/faelle.tsv` nach `make spec-abdeckung` auf diesem Stand (`awk -F'\t' '$1 ~
  /blf\/testing\/blf-testing\/(src\/test|verbraucher)/ {k=$1"\t"$3; if ($6!="-" && !(k in s)) {s[k]=1; n++}} END {print
  n}' build/spec-abdeckung/faelle.tsv`): 191 (11 unter sechs Klassen-Tags, 180 am Fall); vorher aus `git show
  fbd559d84:<Datei>` der zwei Dateien mit `@spec` (`ContractGateTest`, `ModellKatalogTest`): 3 Fälle (19 Fälle in
  den zwei Dateien). Je Datei zählt die Fälle ohne Tag das Skript `@Test`/`@TestFactory` gegen die Fallliste; die
  Summe stimmt mit dem Messbefehl (261 − 191 = 70).

  | Modul | Dateien mit Fällen | Fälle | mit Tag vorher | mit Tag nachher | ohne Tag |
  |---|---|---|---|---|---|
  | `blf-testing` (`src/test`) | 52 | 261 | 3 | 191 | 70 |
  | Verbraucher-Projekt | 1 | 1 | 0 | 0 | 1 |

  Dateien mit Kennung im Kommentar der Basis: 38 (195 Fälle); ohne Kennung: 12 (47 Fälle). Diff Basis → Kopf in
  `blf/testing/blf-testing`: 40 Dateien, 618 Einfügungen, 159 Löschungen (`git diff --shortstat fbd559d84 f06dd72fd --
  blf/testing/blf-testing`); der Verbraucher-Fall ist unverändert. Matrix nach dem Merge von `main` (`364ee9991`) und
  neu erzeugt: 986 Fälle mit Kennung, 577 Festlegungen ohne Nachweis, 0 Befunde (ein Hinweis zum Verbraucher-Projekt
  unter `iam/`, nicht aus diesem Slice).
- **Rückführung von `main`:** Merge-Commit `364ee9991` (Eltern `f06dd72fd` und `main` auf `232675949`, dem Stand mit
  dem Merge von slice-418 und dem Anspruch von slice-419). Der Konflikt in `docs/developer/spec-abdeckung.md` war
  vorläufig mit der eigenen Seite aufgelöst; die Matrix ist danach mit `make spec-abdeckung` neu erzeugt, nicht von
  Hand (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`). `make test` schrieb die drei Stempel der Einheit
  `blf-testing` neu (`test-blf-testing-jdk21`, `….abdeckung`, `-jdk25`; `gelaufen` für jdk21 und jdk25), die übrigen 44
  Einheiten wurden übernommen.
- **Kosten der Stempel:** Im Diff gegen `main` stehen 18 Stempeldateien: fünf Projekte (`blf-testing`,
  `open-iam-access`, `open-iam-connector-keycloak`, `open-iam-identity`, `open-iam-testing`) je in `jdk21`,
  `jdk21.abdeckung` und `jdk25` (zehn von 48 Test-Einheiten) und drei Integrationseinheiten
  (`blf-archive-postgresql`, `blf-persistence-postgresql`, `open-iam-connector-keycloak`). `make
  stempel-check` Exit 0 („Selbstprobe und Stempel gueltig“, 46 von 48 Einheiten übernommen, 2 Stichprobe), keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` war darum
  nicht nötig und wurde nicht gefahren.
- **E2E:** kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --name-only main HEAD` nennt allein
  `blf/testing/blf-testing/src/test`, `stempel/`, die Matrix, Pläne und Reports; nichts unter `referenzanwendung/`,
  kein E2E-Skript, nicht den Rahmen. Kein E2E-Target gefahren.
- **Ausnahmen (DoD 1), Kennungen, die der Kommentar der Basis nannte und die der Kopf in der Datei nicht mehr
  nennt** (Vergleich der Kennungen und Stellen je Datei, Basis gegen Kopf, Backticks ignoriert; Review und
  Verifikation kamen zum selben Ergebnis; was als Tag am Fall steht, ist nicht entfallen):
  - `ContractGateTest`: `SPEC-441` Nr. 9, `SPEC-304` Nr. 1, `SPEC-500` standen im KDoc von `expectedFixtures` („die
    Fixture-Kennungen je Port, die dieses Testkit führt“), einem Hilfsstück ohne Fall; kein Satz der drei Stellen trägt
    den Katalog des Testkits als Festlegung eines Falls. Der Fall „die beobachteten Portkataloge behalten ihre
    Fixture-Kennungen“ bleibt ohne Tag, Träger slice-447.
  - `ProcessWorkTest`: `SPEC-457` im Klassen-KDoc („… und Schritte (SPEC-454, SPEC-457)“); kein Fall der Datei prüft
    sie, die drei Fälle tragen `SPEC-454` Nr. 4 und Nr. 7, `SPEC-462` Nr. 6 e), `SPEC-486` Nr. 1 b).
  - `RecalculationBlockBaselineTest`: `SPEC-001` („jede Wertform nach SPEC-001“, Beschreibung der Eingangswerte der
    Matrix, keine Festlegung, die ein Fall prüft); die Fälle tragen `SPEC-386` Nr. 9 a), `SPEC-388` Nr. 1 d).
  - Tags der Zwischenstände, die nicht mehr stehen: `SPEC-440` Nr. 5 k) an `EmbeddedRelationCommandTest` (die
    Rechteprüfung der Befehle; der Fall prüft l) und m), Review F-8); `SPEC-480` Nr. 6 f) (1) mit „Vertragsfälle
    IKR-SC-01 und IKR-SC-02“ in `AuditIssuerKeyRecordTest` steht jetzt als `Nr. 6 f)` mit der Angabe „am Ende von
    f)“ (V-6 b)).
    `SPEC-041` g) (4) in `ModellKatalogTest` stand zwischenzeitlich nicht (V-3) und steht wieder, neben `SPEC-384`
    Nr. 6 c).
  - Alle übrigen Kennungen der Basis stehen als Tag oder, wo die Basis eine ganze Kennung nannte, mit Nummer:
    `SPEC-041`, `SPEC-336`, `SPEC-357`, `SPEC-387`, `SPEC-402`, `SPEC-482`, `SPEC-486`,
    [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (je mit der
    Stelle, die der Wortlaut trägt).
- **Ausnahmen (DoD 1), Fälle ohne Tag, je Datei (Summe 70 = 261 − 191):**
  - 47 Fälle in zwölf Dateien, deren Kommentar der Basis (auch das Klassen-KDoc) keine Kennung nannte; die Zuordnung
    wäre ein neues Urteil gegen den Wortlaut (§1, dritter Ausschluss): `ObjectPortMutationBoundaryTest` 16 von 16,
    `EngineContractsTest` 8 von 8, `ManualContractClockTest` 5 von 5, `MemoryDoublesTest` 5 von 5,
    `NumericRecalculationTest` 3 von 3, `AuditDrivingViolationTest` 2 von 2, `ObjectCommandBoundaryTest` 2 von 2,
    `RelationPathRecalculationTest` 2 von 2, je 1 von 1 in `LocalRelationSchedulingTest`, `ModuleScopeViolationTest`,
    `ObjectPortKernelContractTest` und `TypedOnlyStoreContractTest`. Träger
    [slice-447](../open/slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md).
  - 23 Fälle in Dateien mit Kennung: 13 Selbstprüfungen der Verletzungstests („jede eingespielte Verletzung ist in
    einem Port verbaut“, „der Port einer Verletzung folgt dem Präfix ihres Namens“ in `AuditViolationTest`,
    `ContractViolationTest`, `DrivingViolationTest` 2, `EngineContractViolationTest`, `EntryViolationTest` 2,
    `ObjectPortViolationTest` 2, `PolicyQueryAnswerViolationTest`, `PolicyQueryViolationTest`, `PolicyViolationTest`,
    `PseudonymViolationTest`); sie prüfen das Gerüst der Probe, ein Satz der Spezifikation trägt sie nicht (Review,
    Verifikation), slice-447 liest sie nochmals gegen `SPEC-299` Nr. 2. Dazu `ContractGateTest` 3 („die beobachteten
    Portkataloge …“, „eine doppelte Modulvertragskennung …“, „ein Adapter mit Prüfung des Geltungsraums …“),
    `ObjectPortDeletionReplayTest` „Rollback der Löschung“ (`SPEC-443` Nr. 7 nennt das Löschen mit Erfolg),
    `BrokerMessageIntakeTest` „gleichzeitige Brokerprüfungen“ und `KennungOrderTest` (Kontrollfall): Träger slice-447.
    Vier Fälle schreiben das Ist fest, wo die Festlegung schweigt (Abweichungen 1 bis 3 des Reviews):
    `ObjectPortDeletionReplayTest` „ein Altbestand mit Objekt-Subject …“, `OperatorBindingAdoptionTest` „unbekannte
    Quellprofile …“, `TenantAllowlistCatalogTest` zwei Fälle zur Zahl der Lesungen: Träger
    [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) (Nr. 1
    bis 3); die KDocs nennen das Ist ohne Nummer des Trägers, die Entscheidung dort löst sie auf oder ergänzt sie.
  - Das Verbraucher-Projekt (`Vertragsprobe.kt`, 1 Fall) bleibt ohne Tag; die Herkunft der Verbraucher-Projekte
    entscheidet slice-442.
  - Mit Tag, aber als Ist: `ContractReportTest` „ein Fall mit Ausnahme des Adapters ist FAIL …“ trägt `SPEC-087`; der
    Satz nennt `Error` → `ERROR` und die verletzte Aussage → `FAIL`, nicht die gewöhnliche Ausnahme → `FAIL` (V-5 a):
    Der Tag zählt für `SPEC-087`, was der Satz nicht sagt. Träger slice-446 (Nr. 4).
- **Planänderungen während des Laufs (Wortlaut davor, Grund):**
  1. §1, F-7, V-7: davor stand „… 42 mit Kennung im Kommentar (215 Fälle) und acht Dateien ohne Kennung (27 Fälle)“;
     danach „38 mit Kennung im Kommentar (195 Fälle) und zwölf Dateien ohne Kennung (47 Fälle)“. Grund: Die Messung am
     Start zählte mit `grep` über die Quellen und verfehlte vier Dateien ohne Kennung; die Zählung gegen die Basis
     (`git ls-files`, `git grep`) fand 12 und 47, die Summe 261 stimmte beide Male (Lerneintrag, Regel 10).
  2. §3: davor stand allein die Sammelzeile „Testquellen (`src/test`) von `blf-testing` … | update | Tag-Form nach Nr. 1
     und 5 der ADR; nur KDoc und Kommentare“. Danach trägt §3 je Datei „Datei, Fälle, Festlegungen (Tags)“, gemessen
     auf dem Kopf (die Zeilen stimmen mit den Tags im Quelltext überein, Vergleich des Planners). Grund: Die Regel,
     dass ein Tag-Slice Zahlen und Dateiliste vor dem ersten Tag misst, kam mit `3715130c8` auf `main`, nach dem Start
     dieses Slice; wie bei slice-418 zog der Implementer die Zeilen nach der Verifikation nach.
  3. §1, vierter Satz des Ziels: unverändert, aber die Auslegung des dritten Ausschlusses folgt Regel 8 (Klassen-KDoc
     der Basis zählt zum Kommentar der Basis); die zwei Klassen mit Kennung im Klassen-KDoc, deren Fälle verschieden
     prüfen (`OperatorBindingAdoptionTest`, `ModelRecalculationTest`), tragen den Tag am Fall (V-1, V-2).
- **Review:** [Review](../../../reviews/2026-12-13-slice-420-review.md) (F-1 bis F-10, 0 HIGH, 2 MEDIUM, 6 LOW,
  2 INFO), eine Runde Nacharbeit zu F-1 bis F-6 und F-8 (Kopf `18dd67f27`). Ausgang je Befund:
  - F-1 (MEDIUM, `SPEC-443` Nr. 7 am Altbestand-Fall): im Slice geschlossen (Tag entfernt, KDoc nennt Festlegung und
    Ist); die Abweichung trägt slice-446 (Nr. 1).
  - F-2 (MEDIUM, `SPEC-357` Nr. 2 am Fall des unbekannten Quellprofils): im Slice geschlossen (Tag am Fall entfernt,
    KDoc korrigiert, Klassen-Tag auf Fall-Tags umgestellt, V-1); die Abweichung trägt slice-446 (Nr. 2).
  - F-3 (LOW, Zahl der Lesungen ohne Träger-Nummer): im Slice geschlossen (beide Sätze nennen `SPEC-336` Nr. 4 und die
    fehlende Zahl, der Tag am Fall entfällt); Träger der Abweichung slice-446 (Nr. 3).
  - F-4 (`SPEC-041` g) (4)), F-5 (`SPEC-480` Nr. 6 f) (1)), F-6 (fünf Zuordnungen, davon vier nachgetragen, der
    FAIL-Fall in V-5) und F-8 (`SPEC-440` Nr. 5 k)): im Slice geschlossen, siehe die Zeilen zu V-3, V-5 und V-6.
  - F-7 (LOW, Zahl im Plan): §1 berichtigt, siehe Planänderung 1. F-9 (INFO, Hinweis zum Verbraucher-Projekt): der
    Hinweis nennt `iam/testing/open-iam-testing/verbraucher`, aus slice-424; der Fall unter `blf/` bleibt ohne Tag,
    die Herkunft entscheidet slice-442. F-10 (INFO, Kosmetik zu `PseudonymSchluesselstandTest` und `ModellKatalogTest`):
    gelesen, der Satz zur Form der Abweisung stammt unverändert aus der Basis; keine Änderung, kein Träger.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-420-verifikation.md), konform mit Auflagen
  (V-1 bis V-10, 0 HIGH, 1 MEDIUM, 6 LOW, 3 INFO); 40 gelesene Fälle, rund 30 überflogene, alle 101 Tags gegen die
  Spezifikation aufgelöst, keiner widerspricht der Festlegung. Ausgang der Auflagen:
  - V-1 (MEDIUM, Klassen-Tag `SPEC-357`), V-2 (LOW, Klassen-Tag `SPEC-386` Nr. 4 e)), V-3 (LOW, `SPEC-384` Nr. 6 c)
    ersetzte g) (4)), V-5 (LOW, drei Fälle ohne Tag): im Slice geschlossen (Kopf `f06dd72fd`): Tags an den Fällen,
    `SPEC-441` Nr. 6 i) an den zwei Vermerk-Fällen, `SPEC-041` g) (4) wieder neben `SPEC-384` Nr. 6 c), `SPEC-087` am
    FAIL-Fall von `ContractReportTest`, die Selbstprüfung „fehlende Fehlersteuerung“ und „die Modulvertragsfälle tragen
    keinen Teil-Vermerk“ mit `SPEC-299` Nr. 2 c).
  - **V-4 (LOW, `StoredAuditVerifierTest` „beide gespeicherten Governance-Rohformen führen zu festen Projektionsbytes“
    mit `SPEC-222` Nr. 4 b)): Auflage, offen.** Gelesen: Der Rumpf verifiziert die Kette mit beiden Rohformen (`OK`,
    `verifyChain`) und hält die Projektionsbytes fest (derselbe SHA-256 mit und ohne leere `permissions`-Liste).
    `SPEC-222` Nr. 4 b) („verifiziert die Hashes … bis zum Kettenkopf“) trägt den ersten Teil, der Tag bleibt.
    Die Bytes legt `SPEC-314` Nr. 4 c) fest: „In der Hashprojektion (SPEC-123) fehlen leere Objekte und Listen als
    Feldwerte einschließlich der Schlüssel. Das gilt auch für eine leere `permissions`-Liste“. Der Fall trägt beide
    Stellen; im Quelltext steht allein der erste Tag (`grep SPEC-314` in `blf/testing/blf-testing` ist leer, die
    Fallliste nennt für den Fall `SPEC-222` Nr. 4 b)). Auflage an den Implementer: `@spec SPEC-314 Nr. 4 c)` an den Fall
    setzen, `SPEC-222` Nr. 4 b) belassen (ein Kommentar, kein Code; Regel 5 und 11), danach `make test`, `make
    spec-abdeckung` und `make gates` neu fahren und die Stempel und die Matrix committen.
  - V-6 (INFO): (a) Tag der Verwahrung ohne Bestätigung auf `SPEC-236` Nr. 1 b) gesetzt, (b) Tag `SPEC-480` Nr. 6 f) mit
    der Angabe „am Ende von f)“: im Slice geschlossen. V-7 (LOW, Zahlen im Plan): Planänderung 1. V-8 (LOW, Gate-Beleg):
    siehe Belege. V-9 (INFO, Rückführung): hier erledigt (Merge, Matrix, Stempel); beim Merge nach `main` weiter
    offen, wenn slice-419 zuvor nach `main` geht (Matrix und Stempel von `blf-testing` neu). V-10 (INFO, §7): hier
    erfüllt.
- **Risiken aus §6, Ausgang:** (1) Klassen-Tag über Fälle mit verschiedenen Festlegungen: eingetreten in zwei Klassen
  (`OperatorBindingAdoptionTest`, `ModelRecalculationTest`; V-1, V-2), im Slice auf Fall-Tags umgestellt; sechs
  Klassen-Tags (11 Fälle) tragen für jeden ihrer Fälle (Verifikation). (2) Eingang vieler Einheiten: eingetreten,
  zehn von 48 Test-Einheiten und drei Integrationsstempel, siehe „Kosten der Stempel“. (3) Matrix nach dem Merge
  veraltet: eingetreten beim Merge von slice-418 (Konflikt, Matrix neu erzeugt); beim Merge nach `main` weiter offen,
  vorhandene Beobachtung `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`.
- **Was hat funktioniert:** Der Vergleich der Quellen ohne Kommentare, im Skript mit Raw-Strings und `${…}`-Vorlagen
  (an einer Datei, an der `git diff -U0` des Implementers scheiterte), belegte „nur Kommentare“ ohne Lektüre jeder
  Zeile, zusammen mit `make umzugsbilanz` (2309 gegen 2309). Die Liste der entfallenen Kennungen gegen die Basis, je
  Datei, fand die fünf Stellen, die der Eindruck nicht trug (Regel 6). Review und Verifikation lasen die Tags gegen den
  Wortlaut; die Befunde kamen aus dieser Lektüre, nicht aus dem Werkzeug
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6).
- **Was ging anders als geplant:** (a) Die Nacharbeit zu F-2 und F-4 schloss die gemeldete Stelle und ließ die Klasse
  offen: Der Fall-Tag verschwand, der Klassen-Tag blieb (V-1); der Tag wurde ersetzt, nicht ergänzt (V-3); der Rumpf
  mit zwei Festlegungen bekam einen Tag (V-4). Die Befunde F-1 bis F-8 kehrten als V-1 bis V-5 wieder
  (`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`). (b) Der Plan zählte 42/215 und 8/27 statt 38/195 und 12/47 (F-7,
  V-7). (c) Die Zahl der Fälle mit Tag war 180 im Review und ist 191 auf dem Kopf; Regel 10 gilt hier weiter: eine Zahl
  entsteht aus dem benannten Messbefehl am Stand, der nach `main` geht.
- **Doku-Update:** keiner. Der Diff ändert Kommentare, Stempel, die Matrix und Pläne, keinen öffentlichen Vertrag.
- **Folge-Slices dieser Closure** (alle in `open/`, in den Wellen geführt; wenige Träger, keiner je Befund):
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
  (wave-004-kern, Architect: vier Stellen, `SPEC-443` Nr. 7, `SPEC-357` Nr. 2 zusammen mit slice-412, `SPEC-336` Nr. 4,
  `SPEC-087`; Abweichungen 1 bis 3, V-5) und
  [slice-447](../open/slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md) (wave-011-testabdeckung,
  Test-Slice: 66 Bestandsfälle ohne Tag, 47 ohne Kennung und 19 in Dateien mit Kennung). Slice-445 nimmt `blf-testing`
  nicht auf: sein Plan, seine Dateitabelle und seine Kandidatenliste führen vier andere Module, und 85 plus 66 Fälle
  verlangten zwei Läufe unter einem Plan; §4 von slice-445 sieht in diesem Fall die Teilung nach Modulen vor. Die Welle
  führt beide in §4 (wave-011) bzw. in der Tabelle der Träger (wave-004-kern).
- **Steering-Loop-Eintrag (Lerneintrag):** Elfte Regel für einen Nachtag-Slice, `liegt in`
  `docs/plan/planning/wave-011-testabdeckung.md` §5 (Regel 11 des Eintrags „seit slice-420“) · seit slice-420:
  (11) Eine Nacharbeit zu einem Befund an einem Tag liest danach jeden Tag desselben Falls und jeden Klassen-Tag der
  Datei gegen den Rumpf und ergänzt, wo der Rumpf mehr als eine Festlegung prüft, den Tag für den Teil, den die
  korrigierte Stelle nicht trägt, statt den alten zu ersetzen; ein Tag, den der Basistext lieferte, gilt dabei nicht
  als gelesen (V-1, V-3, V-4). Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure der Welle
  `wave-011-testabdeckung`. Keine weitere Regel: Die Klasse „Klassen-Tag über gemischte Fälle“ tragen Regel 3 und 9, die
  Zahlen im Plan Regel 10, die Zuordnung am Review Regel 5.
- **Beobachtungs-Register:** Evidence `slice-420.md` in `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (jetzt 5 Dateien,
  die Wellen-Closure liest ihn), `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (jetzt 7 Dateien),
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (jetzt 12 Dateien),
  `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` (jetzt 2 Dateien, Träger slice-447) und
  `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (jetzt 2 Dateien). Keine Evidence zu
  `BEO-ALL/klassenkommentar-mit-kennung-bindet-seine-faelle`: Regel 8 hielt, kein Fall verlor beim Umformen den
  Nachweis ohne Entscheidung.
- **Belege:** Läufe des Planners auf dem Stand nach dem Merge von `main` (`364ee9991`): `make test` Exit 0 (44 von 48
  Einheiten übernommen, `test-blf-testing-jdk21` und `-jdk25` gelaufen), `make stempel-check` Exit 0, `make
  spec-abdeckung` Exit 0 (986 Fälle mit Kennung, 577 Festlegungen ohne Nachweis, 0 Befunde), `make umzugsbilanz` PASS
  (2309 gegen 2309), `make solid-check` Exit 0 (0 FAIL). `make gates` Exit 0 auf Commit `7b6d1ff25` (Inhalt der
  Closure vollständig, Stand vor der Auflage V-4; `stempel-check: Selbstprobe und Stempel gueltig`; der Lauf schrieb
  keine Stempel und keine Matrix neu, `git status` danach leer). Nach der Auflage V-4 laufen `make test`, `make
  spec-abdeckung` und `make gates` neu.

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
