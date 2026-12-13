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
