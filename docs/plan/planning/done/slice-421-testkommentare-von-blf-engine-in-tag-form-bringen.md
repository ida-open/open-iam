# Slice slice-421: Testkommentare von blf-engine, identity, access und domain in Tag-Form bringen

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

**Verantwortlich:** Codex (Implementer, Zweig `slice-421-umsetzung`).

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

**Ziel:** Die bereits benannten Festlegungen in den Testkommentaren von `blf-engine`, `open-iam-identity`,
`open-iam-access`, `open-iam-domain`, `open-iam-identity-types` und `open-iam-access-types` bekommen die Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 an den Fällen, deren Orakel
sie beobachten. Die Startinventur in §3 misst `918b19281` nach den Closures der Engine-Fälle und der IAM-Vorgänger
aus §4.

1. `blf-engine`: 35 Testdateien mit 277 Fällen, 151 mit erkanntem Tag und 126 ohne. Sieben Dateien enthalten beide
   Zustände. Drei weitere Dateien sind Helfer ohne erkannten Fall.
2. Identität, Zugriff, Domain und ihre Typartefakte: 21 Testdateien mit 137 Fällen, 91 mit erkanntem Tag und 46 ohne.
   Zwei Dateien enthalten beide Zustände. Drei weitere Dateien sind Helfer ohne erkannten Fall.

Die Startinventur zählt 56 Testdateien mit 414 Fällen und sechs Helfer. Dateien und Fälle ohne Tag zählen
zum Inventar. §3 nennt die Altkommentare und die beobachteten Teilzusagen je Fall. Die Zuordnung gilt auch in Dateien
mit bestehenden Tags.

Der Slice trägt den Gegenstand von `slice-425`: Beide Gruppen formen allein Kommentare um, brauchen keine Testumgebung
und laufen mit `make test`, und kein Start-Trigger einer Gruppe hängt an einem Slice der anderen.

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt) und `slice-425` (Gegenstand, §3 und DoD sind hier zusammengeführt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix,
  die Fälle tragen Fall-Slices des Planners.
- Kein Tag für eine Kennung, die der Fall nicht prüft, und kein Tag für Lücken, die ein anderer Slice als Ist ohne
  Festlegung führt — ein Tag behauptete einen Nachweis, den es nicht gibt.
- Keine Tags in den sechs Dateien ohne Fall (`InMemory.kt`, `RecalculationFixture.kt`, `UnusedStores.kt`,
  `IdentityWelt.kt`, `RecordSicht.kt`, `AccessMemory.kt`) — sie sind
  Hilfsdateien; ein Tag an einer Klasse ohne Fall gilt für keinen Fall und das Werkzeug meldet ihn als Hinweis.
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

- [x] Umformen: Jeder Kommentar mit Kennung aus dem Startinventar §3 hat den Ausgang Tag am tragenden Fall,
      bereits von einem gleichlautenden Tag abgedeckt, Kontext mit Grund oder benannter Träger. §7 belegt je Datei
      die hinzugekommenen, entfallenen und verbleibenden Kennungen, einschließlich der Fälle ohne Tag. Ein bestehender
      Tag gilt auch in einer teilgetaggten Datei allein für sein tatsächliches Fall- oder Klassenziel.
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
| Testquellen (`src/test`) von `blf-engine` | update | Tag-Form nach Nr. 1 und 5 der ADR; nur KDoc und Kommentare |
| Testquellen (`src/test`) von `open-iam-identity`, `open-iam-access`, `open-iam-domain` und ihren `-types`-Projekten | update | dito |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

Abgrenzung je Modul — neue Fälle trägt der Test-Slice, den Bestand dieser Slice:

| Modul | Neue Fälle: Test-Slice (Tag-Pflicht in seinem Plan) | Bestand: dieser Slice | Start dieses Moduls |
|---|---|---|---|
| `blf-engine` | [slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md) (`done/`), [slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md), [slice-346](../done/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md), [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md), [slice-337](../done/slice-337-prozesskern-belegen.md), [slice-437](../done/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md), [slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md), [slice-439](../done/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md) | Offene Kommentarzuordnungen nach deren Closure | Startinventur nach den Engine-Closures aus §4 |
| `open-iam-identity`, `-types` | [slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md), [slice-416](../done/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) | Offene Kommentarzuordnungen nach deren Closure | nach der Closure von slice-413 und slice-416 |
| `open-iam-access`, `-types` | [slice-416](../done/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md), [slice-407](../done/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md) | Offene Kommentarzuordnungen nach deren Closure | nach der Closure von slice-416 |
| `open-iam-domain` | — (kein Test-Slice offen) | Offene Kommentarzuordnungen | jetzt |

### Startinventur

Gemessen auf `918b19281` (2026-12-15) im getrennten Arbeitsbaum dieses Slice. `git ls-files -- '*.kt' '*.java'`
begrenzt auf `src/test` der sechs Projekte listet die Dateien. `git show 918b19281:<Pfad>` liefert den Quelltext.
Je Zeile bilden Pfad, Zeilennummer
und Text mit `SOH` als Trennzeichen die Eingabe für `ERKENNUNG` aus `tools/repo/umzugsbilanz.sh` und `TAGS` aus
`tools/repo/spec-abdeckung.sh`. Als Fälle zählen `F`-Zeilen, als Tag am Fall eine `T`-Zeile mit gleichem Dateipfad
und gleicher Fallzeile (`C`) oder gleicher einfacher Klasse (`K`). Die Tag-Spalte zählt Fälle, nicht Tag-Zeilen.
`make -j2 stempel-check spec-abdeckung coverage-check` endete auf dem sauberen `918b19281` mit Exit 0. Die
Dateibilanz zieht von den Quellfällen je Datei die eindeutigen Fälle mit Kennung aus `build/spec-abdeckung/faelle.tsv`
ab. Sie stimmt mit der statischen Zuordnung aus der Quellerkennung überein. Repo-weit waren 1999 Fälle mit Kennung,
511 Festlegungen ohne Nachweis und 0 Formbefunde. `make stempel-check` meldete gültige Stempel. Die automatische
Stichprobe führte `test-blf-testing-jdk21` und `test-open-iam-provisioning-jdk25` mit `PASS` aus. Die Messdatei von
`blf-testing` wurde anschließend bei unverändertem Stempel auf den zu Beginn eingecheckten Stand zurückgestellt.
Seit der Vorabinventur `1cc204347` kamen die zwei Fälle von `ObjectReferencedDeleteTest.kt` und der Fall zu
`POLICY_UNAVAILABLE` in `RecalculationRightCheckTest.kt` hinzu. Alle drei tragen Tags aus Slice 439. Für die
Altkommentare liest der Lauf Dateiklassen, einzelne Fälle und Kommentare im Rumpf. Die sechs Modulwerte für Zeilen
und Zweige stehen in der folgenden Tabelle.

| Modul | Zeilen | Zweige |
|---|---:|---:|
| `blf-engine` | 3037/3201 | 2122/2584 |
| `open-iam-access` | 297/312 | 140/160 |
| `open-iam-access-types` | 23/23 | 0/0 |
| `open-iam-domain` | 38/38 | 50/52 |
| `open-iam-identity` | 394/395 | 343/372 |
| `open-iam-identity-types` | 5/5 | 0/0 |

| Modul | Testdatei | Fälle | Mit erkanntem Tag | Ohne Tag | Festlegungen aus den Altkommentaren |
|---|---|---:|---:|---:|---|
| `blf-engine` | `CalculationEventTest.kt` | 4 | 4 | 0 | Digestwerte im Aufbau |
| `blf-engine` | `DecimalListEvaluationTest.kt` | 4 | 0 | 4 | — |
| `blf-engine` | `EngineObjectWriterTest.kt` | 13 | 13 | 0 | Tresor-Double |
| `blf-engine` | `EvaluatorTest.kt` | 14 | 14 | 0 | — |
| `blf-engine` | `InMemory.kt` | 0 | 0 | 0 | Helfer und Speichergrenzen |
| `blf-engine` | `InitialCalculationProofTest.kt` | 7 | 7 | 0 | — |
| `blf-engine` | `LifecycleWorkAdmissionTest.kt` | 2 | 2 | 0 | — |
| `blf-engine` | `MutationReadViewTest.kt` | 10 | 10 | 0 | `Source`-Double |
| `blf-engine` | `NumericEvaluationTest.kt` | 3 | 0 | 3 | — |
| `blf-engine` | `ObjectAttributeChecksTest.kt` | 4 | 4 | 0 | — |
| `blf-engine` | `ObjectCommandContentTest.kt` | 5 | 1 | 4 | — |
| `blf-engine` | `ObjectComponentSpecTest.kt` | 3 | 0 | 3 | `SPEC-440` Nr. 1, 2 g) und 6 je Fall |
| `blf-engine` | `ObjectComponentTest.kt` | 33 | 0 | 33 | — |
| `blf-engine` | `ObjectDeletionCleanupTest.kt` | 7 | 7 | 0 | Tresor-Double |
| `blf-engine` | `ObjectListingsTenantTest.kt` | 4 | 4 | 0 | — |
| `blf-engine` | `ObjectMutationCommandRightsTest.kt` | 30 | 12 | 18 | `SPEC-386`, `SPEC-440`, `SPEC-442` je beobachtetem Teil, vorhandene Tag-Ziele bleiben lesbar |
| `blf-engine` | `ObjectMutationHooksTest.kt` | 3 | 0 | 3 | — |
| `blf-engine` | `ObjectMutationRightsOrderTest.kt` | 4 | 0 | 4 | `SPEC-440` Nr. 5, `SPEC-442` Nr. 1 |
| `blf-engine` | `ObjectMutationRightsTest.kt` | 4 | 1 | 3 | `SPEC-386` Nr. 6, vorhandenes Mandantenorakel |
| `blf-engine` | `ObjectReferencedDeleteTest.kt` | 2 | 2 | 0 | — |
| `blf-engine` | `ObjectRemovalLocksTenantTest.kt` | 2 | 2 | 0 | — |
| `blf-engine` | `ObjectWriteBackTest.kt` | 9 | 9 | 0 | — |
| `blf-engine` | `OutboxEventWriterTest.kt` | 7 | 1 | 6 | `SPEC-440` Nr. 6 h), `SPEC-465` Nr. 1 und 2, `SPEC-268` |
| `blf-engine` | `OutboxMessageDigestTest.kt` | 1 | 0 | 1 | — |
| `blf-engine` | `RecalculationCatchupTest.kt` | 8 | 8 | 0 | — |
| `blf-engine` | `RecalculationFixture.kt` | 0 | 0 | 0 | Helfer |
| `blf-engine` | `RecalculationLoadAuditTest.kt` | 5 | 0 | 5 | — |
| `blf-engine` | `RecalculationRightCheckTenantTest.kt` | 7 | 7 | 0 | — |
| `blf-engine` | `RecalculationRightCheckTest.kt` | 20 | 18 | 2 | `SPEC-386` Nr. 4 e) Satz 2 |
| `blf-engine` | `RecalculationSchedulerTest.kt` | 6 | 6 | 0 | — |
| `blf-engine` | `RecalculationTest.kt` | 28 | 1 | 27 | — |
| `blf-engine` | `RecalculationWorkerTest.kt` | 4 | 4 | 0 | — |
| `blf-engine` | `RelationEvaluationBudgetTest.kt` | 5 | 0 | 5 | — |
| `blf-engine` | `RelationRowsOfForeignTenantTest.kt` | 3 | 3 | 0 | — |
| `blf-engine` | `RuleGraphCalculationPreviewTest.kt` | 12 | 9 | 3 | `SPEC-388` Nr. 1 d) |
| `blf-engine` | `RuleStandsTenantCacheTest.kt` | 2 | 2 | 0 | — |
| `blf-engine` | `TextListCommandTest.kt` | 2 | 0 | 2 | — |
| `blf-engine` | `UnusedStores.kt` | 0 | 0 | 0 | Helfer |
| `open-iam-access` | `AccessMemory.kt` | 0 | 0 | 0 | Helfer |
| `open-iam-access` | `AccessSourcesContractTest.kt` | 14 | 10 | 4 | `SPEC-304` an den Katalogläufen, bestehende `SPEC-388` und `SPEC-314` |
| `open-iam-access` | `AssignmentGateTest.kt` | 17 | 0 | 17 | `SPEC-309`, `SPEC-314`, `SPEC-465` je beobachtetem Teil |
| `open-iam-access` | `RoleResponsibilitiesContractTest.kt` | 4 | 4 | 0 | Bestehende Katalog-Tags, Kennungsform bei Slice 450 und Slice 451 |
| `open-iam-access` | `RoleResponsibilitiesTest.kt` | 3 | 3 | 0 | `SPEC-388` Nr. 1 e) mit Teilklauseln bereits an den Fällen |
| `open-iam-access-types` | `AccessTypesTest.kt` | 1 | 0 | 1 | `SPEC-253` Nr. 7 |
| `open-iam-domain` | `IdentityLifecycleTest.kt` | 3 | 0 | 3 | — |
| `open-iam-domain` | `RoleOwnerPrincipalTest.kt` | 5 | 0 | 5 | `SPEC-308` Nr. 1 b), Paketverweis als Kontext |
| `open-iam-identity` | `AssignmentRevisionTest.kt` | 4 | 4 | 0 | — |
| `open-iam-identity` | `DeletedIdentityTest.kt` | 4 | 4 | 0 | — |
| `open-iam-identity` | `DormancyTest.kt` | 6 | 6 | 0 | — |
| `open-iam-identity` | `IdentityViewGapsTest.kt` | 5 | 4 | 1 | UTF-8-Festlegung trägt Slice 453 |
| `open-iam-identity` | `IdentityWelt.kt` | 0 | 0 | 0 | Helfer, Datensatzaufbau |
| `open-iam-identity` | `ModuleCreationTest.kt` | 5 | 5 | 0 | — |
| `open-iam-identity` | `MutationGuardTest.kt` | 6 | 6 | 0 | `SPEC-356` Nr. 7 am Wächterfall, `SPEC-362` Nr. 4 verweist auf Slice 460 |
| `open-iam-identity` | `MutationParticipantTest.kt` | 16 | 16 | 0 | `SPEC-253` Nr. 10 d) im Katalogaufbau |
| `open-iam-identity` | `PrincipalLookupTest.kt` | 7 | 7 | 0 | — |
| `open-iam-identity` | `PrincipalReadsTest.kt` | 3 | 0 | 3 | — |
| `open-iam-identity` | `PrincipalResolutionTest.kt` | 11 | 11 | 0 | — |
| `open-iam-identity` | `RecordIdentityDirectoryTest.kt` | 11 | 0 | 11 | `SPEC-224` Nr. 1 und `SPEC-341` Nr. 1 a) |
| `open-iam-identity` | `RecordSicht.kt` | 0 | 0 | 0 | Helfer |
| `open-iam-identity` | `RecordSourceAttributesTest.kt` | 2 | 2 | 0 | `SPEC-356` Nr. 7 an beiden Lesefällen. Nr. 1 bleibt Aufbau |
| `open-iam-identity` | `SamePersonTest.kt` | 9 | 9 | 0 | — |
| `open-iam-identity-types` | `IdentityTypesTest.kt` | 1 | 0 | 1 | `SPEC-253` Nr. 7 |

### Zuordnung der Altkommentare

Die folgenden Fundgruppen entstehen aus der Sichtung der Kommentare auf dem Inventurstand. Der Startabgleich
liest die Quelle erneut und führt je Fund Datei, Fall, Kennung, Fundstelle und Ausgang. Klassen-KDoc wird pro Fall
gegen den Rumpf gelesen, auch wenn dort schon ein Tag steht. Eine Wiederholung derselben Kennung im Kommentar ist
nur dann erledigt, wenn der vorhandene Tag dieselbe geprüfte Teilzusage nennt.

| Stelle | Prüfansatz und Grenze |
|---|---|
| `ObjectComponentSpecTest.kt` | `SPEC-440` Nr. 2 g) am Ergebnis und an der Abweisung einer fremden `schemaVersion` lesen. Der getrennte Writer-Fall prüft die Übergabe von Subjekt, Änderung und Auditentwurf vor dem Append nach Nr. 6; der Klassenkommentar nennt beide Teilzusagen. |
| `ObjectMutationCommandRightsTest.kt`, `ObjectMutationRightsOrderTest.kt`, `ObjectMutationRightsTest.kt` | Klassenkommentare zu `SPEC-386` Nr. 5 und 6 bzw. `SPEC-440` Nr. 5 prüfen. KDoc zu veralteter Version, Abweisung durch `MutationGuard`, geprüftem Delta und Wiederholung gehört jeweils an sein Fallorakel. Die feste Phasenliste des bestehenden Relationsfalls trägt [slice-437](../done/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md) §1 (d). Der Guard-Argumentfall N-4 folgt [slice-439](../done/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md) §1 Nr. 3. |
| `OutboxEventWriterTest.kt` | Hüllform und angehängte Zeile aus `SPEC-465` Nr. 1 und 2, Reihenfolge und Bindung des `ProcessStarter` aus `SPEC-440` Nr. 6 h) je beobachtendem Fall zuordnen. Für den Millisekundenfall bindet `SPEC-465` Nr. 1 die beobachtete Form von `occurredAt` an `SPEC-268`. Die alte Namensstelle bleibt erhalten. |
| `RecalculationRightCheckTest.kt`, `RuleGraphCalculationPreviewTest.kt` | `SPEC-386` Nr. 4 e) Satz 2 an den beiden Alt-Fällen zum Vorherbild lesen. Für die Vorschau `SPEC-388` Nr. 1 d) an Werten, `MissingInput` oder Aufwand prüfen; bereits getaggte Mandantenfälle haben eigene Zustände. Der Kommentar zur portablen Speichergrenze hat am Einzelwertfall bereits einen Tag zu `SPEC-441` Nr. 6 i). |
| `RecordIdentityDirectoryTest.kt`, `RoleOwnerPrincipalTest.kt` | `SPEC-224` Nr. 1 und `SPEC-341` Nr. 1 a) am Lesen und Mitschreiben des Lebenszyklus prüfen; Zuordnung, Wirksamkeit und Austrittszeit brauchen eine tragende Teilzusage aus dem Kommentar. Bei Owner-Paaren trägt `SPEC-308` Nr. 1 b) die kanonische Arrayform. `SPEC-463` Nr. 3 wird auf die tatsächlich geprüfte Kanonizitätsgrenze gelesen. |
| `AssignmentGateTest.kt`, `RoleResponsibilitiesTest.kt` | Die KDoc-Verweise auf `SPEC-309`, `SPEC-314` und `SPEC-465` an die beobachteten Grenzen der Zuweisungsschranke halten. Im bereits getaggten `RoleResponsibilitiesTest` stehen die Teilklauseln von `SPEC-388` Nr. 1 e) an den Fällen; der Klassenkommentar beschreibt den Aufbau. |
| `AccessSourcesContractTest.kt`, `RoleResponsibilitiesContractTest.kt` | Im Körper ausgewählte Katalog-`fixtureId` und `Verdict.PASS` belegen die beiden Zustandsfälle. Deren `SPEC-304`- und `SPEC-388`-Tags bleiben am jeweiligen Fall. `ERS-CT-01` und `PRS-CT-01` stehen mit Port in der ersten Spalte, `ISO-01` hat mehrere Träger. Die Kennungsform und ihre Matrixbindung tragen [slice-450](../in-progress/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) und [slice-451](../open/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md). |
| `AccessTypesTest.kt`, `IdentityTypesTest.kt` | `SPEC-253` Nr. 7 am einzigen per `ServiceLoader` geladenen Provider und dessen Typenliste. Die Deklaration der Typen gegen die Typregistratur trägt der im KDoc genannte `TypartefakteTest` der Referenzanwendung. |
| `MutationGuardTest.kt`, `MutationParticipantTest.kt`, `RecordSourceAttributesTest.kt` | Die konkrete Wächterentscheidung bleibt `SPEC-356` Nr. 7. Der Verweis auf `SPEC-362` Nr. 4 nennt den Produktvorgang der Identitätslöschung, dessen Abnahme [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) trägt. `SPEC-253` Nr. 10 d) beschreibt den Katalogaufbau im Teilnehmertest. `SPEC-356` Nr. 1 steht am KDoc und als Klassen-Tag des Quellenfalls. |

Kommentare zu Aufbau oder Doubles sind getrennte Fundstellen. Dazu gehören die Digestwerte in `CalculationEventTest`,
`Vault` und der Speicherfehler in `EngineObjectWriterTest`, `Source` in `MutationReadViewTest`, das Tresor-Double in
`ObjectDeletionCleanupTest` und die Rechenstands- und Guard-Doubles in `RecalculationRightCheckTest`. Gleiches gilt
für die Audit-Fixtures in `ObjectMutationCommandRightsTest` und `ObjectMutationRightsOrderTest`, die Helfer
`InMemory.kt` und `IdentityWelt.kt` sowie reine Kennungen in Fallnamen. Die Zahl der Fälle ohne Tag ist damit keine
Zahl noch zu setzender Tags. Für die UTF-8-Grenze im Ist-Fall von `IdentityViewGapsTest.kt` trägt
[slice-453](../open/slice-453-zeitzonen-und-principals-ohne-utf8-form-der-identitaetssicht-entscheiden.md)
die Festlegung.

**Gelesen wurden** die Bestandsstellen der Spezifikation aus der folgenden Fallzuordnung, einschließlich
`SPEC-004` j) für die Neuberechnung und `SPEC-338` Nr. 3 für die Kardinalität der Verantwortlichenrelation. Der
Slice ändert die Darstellungsform des Belegs. Die Spezifikationsstellen stehen im Bezug des jeweiligen Falls.

### Fundstellen der umgeformten Kommentare

Die folgenden Zeilen liegen auf `918b19281`. Die Vorher-/Nachher-Liste des Laufs hält je geändertem Tag die
Fallkennung, beide Zeilen, Kennung, bisherige und neue Zielart und die Fundstelle fest. Bei einem Klassenkommentar
entscheidet die Fallzuordnung unten, ob der Rumpf den benannten Teil trägt.

| Testdatei | Altkommentar und Ausgang |
|---|---|
| `ObjectComponentSpecTest.kt` | Z. 33 nennt die Versionszusage und den Writer-Vertrag. Beide gehen an die passenden Fälle. Nr. 1 bestimmt die beobachtete Ergebnisform, Nr. 2 g) die verwendete Snapshot-Version und ihre Abweisung. |
| `ObjectMutationCommandRightsTest.kt` | Z. 89–91 nennt Sperrwahl, Phasen und Vorteilsprüfung, Z. 431 das Abweisungsaudit. Z. 472, 484, 498–499 und 525–526 nennen die Einzelklauseln für Version, Guard-Abweisung, Audit und Wiederholung. Z. 207 bleibt Kontext der Speicher-Double-Ausgänge. Z. 308 bleibt Kontext des erfassten Guard-Aufrufs und trägt keinen Nachweis über die Vergleichs-Map. Z. 916 bleibt am gemeinsamen Abweisungsorakel, dessen fünf Aufrufer bereits direkte Tags tragen. |
| `ObjectMutationRightsOrderTest.kt` | Z. 46–48 nennt die Phasen. Z. 146 nennt die getrennte, geteilte Sperre der Abweisungstransaktion. Die tagspezifischen Teilfolgen stehen an den Fällen. |
| `ObjectMutationRightsTest.kt` | Z. 38 nennt Sperrwahl und Versionsabgleich. Der bisherige Tag am Mandantenfall entfällt. Im Fehlerfall erreicht der Aufruf die Guard-Prüfung nicht. Die Reaktion an der Engine-Grenze trägt [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) Nr. 17. |
| `OutboxEventWriterTest.kt` | Z. 21 nennt Hülle, Nachricht und Starter-Aufruf. Z. 63 benennt das Zeitformat im Fallnamen, das `SPEC-465` Nr. 1 für den Ereigniszeitpunkt an `SPEC-268` bindet. |
| `RecalculationRightCheckTest.kt` | Z. 37–38 nennt die Ausnahme für das Vorherbild. Z. 55 und 83 erklären die Doubles. Z. 144–149 nennt die Speichergrenze, zu der bereits ein direkter Tag besteht. Z. 253–255 nennt den Rückschreibvergleich mit einer Writer-Klausel, die durch die Rückschreibklausel `SPEC-004` j) ersetzt wird. Z. 388–392 trägt den Tag zum Compare-and-Set. Der Ausgang der Abbruchform steht bei Slice 434 Nr. 4. |
| `RuleGraphCalculationPreviewTest.kt` | Z. 48 nennt die Vorschauklausel im Klassenkommentar. Liste, fehlende Referenz und Aufwandsgrenze tragen deren Teilzusagen. Die vorhandenen Mandantentags gelten den entsprechenden einzelnen Fällen. |
| `RecordIdentityDirectoryTest.kt` | Z. 38 nennt Lebenszyklus und Directory-Vertrag. Zeitgrenzen des Helfers, fehlender Datensatz und Mehrfachrelation behalten ihre technischen Orakel. Der Mehrfachfall hält eine stabile Auswahl im inkonsistenten Bestand, während `SPEC-338` Nr. 3 für gültige Daten höchstens eine Verantwortlichenrelation verlangt. |
| `RoleOwnerPrincipalTest.kt` | Z. 9–11 und Z. 17, 24, 32, 43, 52–53 binden die Form der Owner-Einträge an `SPEC-308` Nr. 1 b). Die Lastenheftreferenz [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bleibt der Bezug des Rollenkatalogs. Die KDoc-Stelle zu `SPEC-463` Nr. 3 bleibt Kontext der kanonischen JSON-Form. |
| `AssignmentGateTest.kt` | Z. 56–57 nennt Schranke, Audit und Ereignisse. Z. 352 und 364 bleiben als Fallnamen erhalten. Die Zeitform von `validFrom` ist Teil der beobachteten Nutzlast. Der eigene Formatvertrag `SPEC-268` für `occurredAt` steht am Writer-Fall. Die Fälle zur Sperr- und Leseabfolge nennen Zählererhöhung und die an den Guard übergebene Änderung. |
| `AccessSourcesContractTest.kt` | Z. 33 nennt den Isolationskatalog. Z. 40, 48, 56, 69, 74 und 88 nennen die bestehenden Katalogfälle. Deren Kennungsform und Aufnahme als eigene Fallkennungen tragen Slice 450 und Slice 451. Die vorhandenen Mehrseiten-Tags in Z. 138–139, 154–155 und 173–174 werden je Kennung mit ihrer geprüften Teilzusage zusammengeführt. |
| `AccessTypesTest.kt` | Z. 9 trägt die Kennung für die Typartefakte. Das Orakel liest die Providerliste für `role` und `access_offer`. |
| `IdentityTypesTest.kt` | Z. 9 trägt die Kennung für die Typartefakte. Das Orakel liest die Providerliste für `identity` und `org_unit`. |
| `RecordSourceAttributesTest.kt` | Z. 14–19 nennt die Leseoperation, die drei Datensatzarten und die bisherigen Klassentags. Z. 96 ist der direkte Fehlerfall-Tag. Nr. 7 gilt je Lesefall für dessen Teilzusage. Nr. 1 beschreibt den Aufbau. Der geerbte Tag [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) entfällt hier an beiden Fällen. Den Schutz vor einer tatsächlichen Mutation prüft der bereits getaggte `MutationGuardTest`. |

### Fallzuordnung aus den tragenden Altkommentaren

Die Zeilenangabe benennt `@Test` auf `918b19281`, die Kennungsspalte die erwartete Tag-Zuordnung oder den
bereits am Fall gelesenen Nachweis. Das Orakel und der Ausgang stehen in der letzten Spalte.

| Testklasse | Zeile | Kennung am Fall | Orakel und Ausgang |
|---|---:|---|---|
| `ObjectComponentSpecTest` | 60 | SPEC-440 Nr. 1 und Nr. 2 g). Snapshot-Version in Ergebnis und gelesener Instanz, Anlegen ohne Versionsangabe | Kennung und Mandant sind Teile der Ergebnisorakel |
| `ObjectComponentSpecTest` | 71 | SPEC-440 Nr. 6 a), c) und e). Änderung und Ergebnis, Subjekt und Auditentwurf ohne Audit-Append | Objekt und Outbox sind geschrieben. Die Auditliste ist leer. Stände der Befehlsaufzeichnung und des Teilnehmers sowie DateTime-Gleichheit bleiben Teil des Bestandsfalls |
| `ObjectComponentSpecTest` | 110 | SPEC-440 Nr. 2 g). Abweisung fremder Schema-Version bei Anlage und Änderung, positive Anlage mit Snapshot-Version | Die Anlage ohne Versionsangabe liegt in Zeile 60. Objekt und Outbox sind nach abgewiesener Anlage leer. Die Historie hat nach Anlage und abgewiesener Änderung einen Eintrag |
| `ObjectMutationCommandRightsTest` | 386 | SPEC-386 Nr. 6. Modus für Relationsarten aus Modell und aktivem Regelleseweg | Die Fälle für andere Relationsarten halten SHARED |
| `ObjectMutationCommandRightsTest` | 404 | SPEC-386 Nr. 6. Modus für Löschung bei relevantem Attribut oder eingehender und ausgehender Relationsdeklaration | Vorentscheidung der Sperrart am Typ |
| `ObjectMutationCommandRightsTest` | 420 | — | Technisches Geltungsraumorakel für ScopeViolation bei den beiden prepare-Aufrufen |
| `ObjectMutationCommandRightsTest` | 458 | SPEC-386 Nr. 6. Rechtezähler vor Mandant und Teilnehmer · SPEC-440 Nr. 5 a), d), i), k) und l). vorbereiteter Zähler, Teilnehmer und Rechteöffnung vor Lesen, Guard und Prüfung vor Schreiben | Reihenfolge der protokollierten Aufrufe, drei Operationen |
| `ObjectMutationCommandRightsTest` | 473 | SPEC-440 Nr. 5 d), g) und k). Abbruch an der Version vor Rechteprüfung | Löschung des Objekts und der Relation |
| `ObjectMutationCommandRightsTest` | 485 | SPEC-440 Nr. 5 d), i) und k). Abweisung des MutationGuard vor Rechteprüfung · SPEC-442 Nr. 1 c). geteilter Rechtezähler nach Abweisung | Protokollierte fachliche Abweisung für alle drei Operationen. Das Protokoll erfasst Sperrmodus und Folge |
| `ObjectMutationCommandRightsTest` | 501 | SPEC-386 Nr. 2 und 5. Vorteileabweisung mit rightsChange · SPEC-440 Nr. 5 i), k) und l). Prüfung nach MutationGuard vor Schreiben · SPEC-442 Nr. 1 b) und c). Vergleichsbestände, geteilte Sperre und Auditgrund | Vorher- und Nachher-Nachweise halten Objekt- und Relationsbestand, Outbox, Befehlsaufzeichnung und Mitschreiben. Protokoll und letztes Audit-Ereignis halten Sperre und Abweisungsgrund |
| `ObjectMutationCommandRightsTest` | 528 | SPEC-440 Nr. 5 c). aufgezeichnetes Ergebnis bei Wiederholung ohne neue Vorteileprüfung oder Wirkung | Vergleich von Ergebnis, Zuständen, Aufrufen und Anzahlen |
| `ObjectMutationCommandRightsTest` | 554 | SPEC-386 Nr. 2. rightsChange nennt das relevante Attribut | Ein Attribut der Abweisung wird ohne Wert aufgezeichnet |
| `ObjectMutationCommandRightsTest` | 569 | SPEC-440 Nr. 3. OBJECT_VERSION_CONFLICT beim abgewiesenen Löschen | Bestehender Tag |
| `ObjectMutationCommandRightsTest` | 587 | SPEC-440 Nr. 3. OBJECT_REFERENCED beim abgewiesenen Löschen | Bestehender Tag |
| `ObjectMutationCommandRightsTest` | 596 | — | Der Fall verwendet ein aktives Modell ohne gebundene Vorteileprüfung. Er hält die technische Abweisung bei dieser Zusammenstellung fest. |
| `ObjectMutationCommandRightsTest` | 631 | SPEC-041 i). Ablehnung beim Laden und Audit | Bestehender Tag, die Testquelle nennt die weiteren geprüften Auditfelder |
| `ObjectMutationCommandRightsTest` | 663 | SPEC-440 Nr. 5 k) und l). Löschdelta an Vorteileprüfung und geschriebene Wirkung | Vorherbild von Objekt und zwei entfernten Relationen, Ruhenszustand und checked für vorhandene Urheber der Outbox-Zeilen |
| `ObjectMutationCommandRightsTest` | 687 | SPEC-300 Nr. 2 b). Mandant im Aufruf an die Teilnehmer | Bestehender Tag |
| `ObjectMutationCommandRightsTest` | 700 | SPEC-441 Nr. 2 g). Mandantenkennung des Löschprotokolls | Bestehender Tag |
| `ObjectMutationCommandRightsTest` | 712 | SPEC-300 Nr. 2 b). Mandant im Abweisungsaufruf an den Teilnehmer | Bestehender Tag |
| `ObjectMutationCommandRightsTest` | 721 | SPEC-440 Nr. 5 k) und l). Delta und geschriebene Relation bei Anlage | Delta mit fehlendem Vorherbild, gespeicherte Relation und checked für vorhandene Urheber der Outbox-Zeile |
| `ObjectMutationCommandRightsTest` | 736 | SPEC-440 Nr. 5 k) und l). Delta und Entfernung der Relation | Vorherbild mit Ruhenszustand, abwesende Relation im Speicher und checked für vorhandene Urheber der Outbox-Zeile |
| `ObjectMutationCommandRightsTest` | 755 | SPEC-440 Nr. 5 k). eingebettete Beziehungsänderungen im Delta der Vorteileprüfung | Delta nach update und create, einschließlich Vorherbild bei update |
| `ObjectMutationCommandRightsTest` | 783 | — | N-4 belegt das Guard-Argument mit Vergleichsinformation und dessen leere Form. Träger ist Slice 434 Nr. 18 |
| `ObjectMutationCommandRightsTest` | 812 | SPEC-341 Nr. 1 c) · SPEC-386 Nr. 6 · SPEC-388 Nr. 1 a) · SPEC-440 Nr. 2 e) und Nr. 5 a), d), e), h), i) und k) | Vorhandene Teilnachweise aus Slice 437, Zustands- und Reihenfolgeorakel mit ausgebliebenem Vorteilecheck |
| `ObjectMutationCommandRightsTest` | 854 | SPEC-386 Nr. 2 und Nr. 5. Vorteileabweisung bei Anlage mit rightsChange | Unveränderte Fachstände und Audit-Outcome |
| `ObjectMutationCommandRightsTest` | 881 | SPEC-386 Nr. 2. rightsChange · SPEC-440 Nr. 5 l). Objekt, Relation, Auftrag und Outbox | Audit und geprüfter Urheber als Teil des Bestandsorakels |
| `ObjectMutationCommandRightsTest` | 903 | SPEC-440 Nr. 5 l). Auftrag an der Quelle bei Anlage und Entfernung einer Relation | Beide Aufrufe und jeweilige Menge der Aufträge |
| `ObjectMutationCommandRightsTest` | 944 | SPEC-440 Nr. 5 f) · SPEC-442 Nr. 1 b) und c). Abweisung verwalteter Anlage, unveränderte Bestände und Auditgrund | Der gemeinsame Helfer vergleicht Objekte, Relationen, Outbox und Befehlsaufzeichnung und prüft das letzte Audit-Ereignis |
| `ObjectMutationCommandRightsTest` | 958 | SPEC-440 Nr. 5 f) · SPEC-442 Nr. 1 b) und c). Abweisung verwalteter Änderung, unveränderte Bestände und Auditgrund | Der gemeinsame Helfer vergleicht Objekte, Relationen, Outbox und Befehlsaufzeichnung und prüft das letzte Audit-Ereignis |
| `ObjectMutationCommandRightsTest` | 972 | SPEC-440 Nr. 5 f) · SPEC-442 Nr. 1 b) und c). Abweisung verwalteter Löschung, unveränderte Bestände und Auditgrund | Der gemeinsame Helfer vergleicht Objekte, Relationen, Outbox und Befehlsaufzeichnung und prüft das letzte Audit-Ereignis |
| `ObjectMutationCommandRightsTest` | 985 | SPEC-440 Nr. 5 f) · SPEC-442 Nr. 1 b) und c). Abweisung beim Anlegen einer verwalteten Relation oder am verwalteten Typ, unveränderte Bestände und Auditgrund | Der gemeinsame Helfer vergleicht Objekte, Relationen, Outbox und Befehlsaufzeichnung und prüft das letzte Audit-Ereignis |
| `ObjectMutationCommandRightsTest` | 998 | SPEC-440 Nr. 5 f) · SPEC-442 Nr. 1 b) und c). Abweisung beim Entfernen einer verwalteten Relation oder am verwalteten Typ, unveränderte Bestände und Auditgrund | Der gemeinsame Helfer vergleicht Objekte, Relationen, Outbox und Befehlsaufzeichnung und prüft das letzte Audit-Ereignis |
| `ObjectMutationRightsOrderTest` | 150 | SPEC-440 Nr. 5 a), d), i), k) und l). Zähler, Rechteöffnung vor Lesen, MutationGuard vor Rechteprüfung, Mitschreiben danach | Phasenorakel mit erfolgreicher Änderung |
| `ObjectMutationRightsOrderTest` | 161 | SPEC-440 Nr. 5 d), g) und k). Versionsabweisung vor Rechteprüfung | Protokoll endet am Lesen |
| `ObjectMutationRightsOrderTest` | 171 | SPEC-440 Nr. 5 d), i) und k). MutationGuard-Abweisung vor Rechteprüfung · SPEC-442 Nr. 1 c). geteilter Rechtezähler nach Abweisung | ACCESS_DENIED und Phasen bis zum geteilten Rechtezähler |
| `ObjectMutationRightsOrderTest` | 182 | SPEC-440 Nr. 5 i), k) und l). Abweisung nach MutationGuard und ausbleibendes Mitschreiben · SPEC-442 Nr. 1 b) und c). Vergleichsbestände, geteilte Sperre und Auditgrund | Protokoll und Bestandsvergleich belegen Mitschreiben und unveränderte Objekte, Historie, Outbox und Aufzeichnungen. Das letzte Ereignis hält Outcome, Fehlercode und rightsChange |
| `ObjectMutationRightsTest` | 65 | SPEC-386 Nr. 6. Sperrwahl aus Modell, Regelstand und Abbildung für die beobachteten Änderungen | SHARED und ADVANCE, einschließlich Modellauswirkung bei Anlage |
| `ObjectMutationRightsTest` | 89 | SPEC-386 Nr. 6. Sperrwahl für die Relationsart eines Regellesewegs | SHARED vor Aktivierung und ADVANCE danach |
| `ObjectMutationRightsTest` | 116 | SPEC-386 Nr. 6. Konflikt bei geändertem Modell, Regelstand oder Abbildungsstand | Versionen schneiden Konflikt ab, unveränderter Stand lässt verify passieren · kein erneuter Transaktionslauf als Orakel |
| `ObjectMutationRightsTest` | 169 | — | Die Probe hält die Ablehnung vor dem Guard fest und akzeptiert ScopeViolation und IllegalStateException. Die normative Reaktion der Engine trägt [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) Nr. 17 |
| `OutboxEventWriterTest` | 62 | SPEC-465 Nr. 1 und 2. JSON-Hülle, Kopfwerte und Nachricht in der Zeile · SPEC-268. Millisekundenform von occurredAt im JSON | Der Zeitstempel in der Zeile bleibt als Instant ungekürzt. Digest ist ein eigenes Bestandsorakel |
| `OutboxEventWriterTest` | 82 | SPEC-440 Nr. 6 h). Append vor Start, Zeilenidentität und Aufrufertransaktion am Starter | Der Append-Double zeichnet den Aufruf und die Zeile auf. Nur am Starter vergleicht der Fall die Transaktion |
| `OutboxEventWriterTest` | 96 | SPEC-300 Nr. 2 b). Mandant im Aufruf an ProcessStarter | Bestehender Tag |
| `OutboxEventWriterTest` | 103 | SPEC-440 Nr. 6 h). Append ohne Prozesskern | Append-Liste und leerer Starter-Aufrufbestand |
| `OutboxEventWriterTest` | 111 | SPEC-465 Nr. 1. aggregateVersion 1 zulässig, 0 abgewiesen | Version 1 passiert den Aufruf. Version 0 ergibt IllegalArgumentException. Nach beiden Aufrufen steht genau eine Zeile in der Append-Liste |
| `OutboxEventWriterTest` | 119 | — | Technisches Orakel mit werfendem Starter. Der Fall fordert IllegalStateException und eine leere Outbox am Ende |
| `OutboxEventWriterTest` | 131 | SPEC-440 Nr. 6 h). leerer Starter-Aufrufbestand beim Append-Fehler | IllegalStateException und kein Starter-Aufruf im Aufbau mit werfendem Append |
| `RecalculationRightCheckTest` | 120 | SPEC-386 Nr. 4 e) Satz 2. Vorherbild bei Erstbestimmung aus eigener Anlage fehlt | Nicht bestimmter Vorwert sowie variierte Änderungskennung des Auftrags |
| `RecalculationRightCheckTest` | 128 | SPEC-386 Nr. 4 e) Satz 2. vorhandenes Vorherbild außerhalb der Anlageausnahme | Fremde Urheber, andere Herkunft, andere Version, bestimmter Vorwert oder fehlende Anlageherkunft |
| `RecalculationRightCheckTest` | 152 | SPEC-386 Nr. 9 a) · SPEC-441 Nr. 6 d) und i) | Bestehende Tags zur Speichergrenze, Nr. 6 i) im Text verweist auf dasselbe Fallorakel |
| `RecalculationRightCheckTest` | 257 | `SPEC-004` j) zur Rückschreibentscheidung | Das Orakel liest `changed` der Neuberechnung. Der bisherige Verweis `SPEC-440` Nr. 6 a) gilt dem Ergebnis des `ObjectWriter`. |
| `RecalculationRightCheckTest` | 394 | `SPEC-441` Nr. 6 d) zur erwarteten Version am CAS | Der Aufruf und der ausbleibende Ersatz sind geprüft. Die Abbruchform trägt [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) Nr. 4. |
| `RuleGraphCalculationPreviewTest` | 95 | SPEC-388 Nr. 1 d). vollständige Listenform im Vorher- und Nachherwert | Beide Sichten im Listenfall |
| `RuleGraphCalculationPreviewTest` | 104 | SPEC-388 Nr. 1 d). erforderliche fehlende Referenz ergibt MissingInput | Die Referenz fehlt im Aufbau |
| `RuleGraphCalculationPreviewTest` | 114 | SPEC-388 Nr. 1 d). Aufwand an der Grenze und LimitExceeded unter dem Mindestbedarf | Vorher gemeldeter Aufwand reicht exakt |
| `RecordIdentityDirectoryTest` | 83 | SPEC-224 Nr. 1. Art, Zustand und everActive gelesen · SPEC-341 Nr. 1 a). Directory-Auskunft für Art, Zustand, everActive und wirksame Verantwortliche | Beobachtete Felder aus mehreren Arten und Zuständen |
| `RecordIdentityDirectoryTest` | 103 | SPEC-341 Nr. 1 a). Auskunft über Wirksamkeit bei nicht aktiver oder austrittsfälliger Verantwortlicher | Definition der Wirksamkeit in SPEC-338 Nr. 3 |
| `RecordIdentityDirectoryTest` | 117 | SPEC-224 Nr. 1. Zustand und Grund aus Lebenszyklusdatensatz · SPEC-341 Nr. 1 a). lesende Abbildung dieser Felder | Orakel enthält ACTIVE, DISABLED aus zwei Gründen und DELETED |
| `RecordIdentityDirectoryTest` | 134 | — | Das technische Zeitgrenzenorakel ruft exitIsDue direkt auf · der Klassenkommentar nennt die Directory-Lesestelle |
| `RecordIdentityDirectoryTest` | 147 | — | Grenzorakel am Bibliotheksrand LocalDate.MAX im Helfer exitIsDue |
| `RecordIdentityDirectoryTest` | 156 | — | Fehlender Datensatz ergibt null als technisches Nullbarkeitsorakel der Methode |
| `RecordIdentityDirectoryTest` | 161 | SPEC-341 Nr. 1 a). Person einer Personenidentität ist ihre Kennung | Der Directory-Vertrag bindet diese Identitätsart ausdrücklich |
| `RecordIdentityDirectoryTest` | 167 | SPEC-341 Nr. 1 a). Person einer Dienstidentität ist Ziel der Verantwortlichenrelation | Ergebnis ist die Zielkennung |
| `RecordIdentityDirectoryTest` | 176 | — | Technischer Auswahlfall bei mehreren Verantwortlichenrelationen. SPEC-338 Nr. 3 begrenzt den gültigen Bestand auf höchstens eine |
| `RecordIdentityDirectoryTest` | 187 | SPEC-341 Nr. 1 a). ohne Verantwortlichenrelation ist die Person der Dienstidentität sie selbst | Die Antwort für eine unbekannte Kennung bleibt technisches Orakel |
| `RecordIdentityDirectoryTest` | 195 | SPEC-224 Nr. 1. ACTIVE ohne Grund · SPEC-341 Nr. 1 a). Directory liest beide Felder nach Mitschreiben | Der Recorder wird direkt gerufen. Das Orakel hält das Schreib- und Lesezusammenspiel des Recorders mit dem Directory |
| `RoleOwnerPrincipalTest` | 18 | SPEC-308 Nr. 1 b). kanonisches Array löst Aussteller und Principal auf | Auch kanonisch escaped Zeichen werden gelesen |
| `RoleOwnerPrincipalTest` | 25 | SPEC-308 Nr. 1 b). nicht kanonische Schreibweise ergibt kein Paar | Leerraum und unnötiges Maskieren geprüft |
| `RoleOwnerPrincipalTest` | 33 | SPEC-308 Nr. 1 b). andere Länge, Elementarten und Nicht-Arrays ergeben kein Paar | Arrayform und Typen der Elemente |
| `RoleOwnerPrincipalTest` | 44 | SPEC-308 Nr. 1 b). ungültiger JSON-Text ergibt kein Paar | Mehrere Nicht-JSON-Eingaben |
| `RoleOwnerPrincipalTest` | 55 | SPEC-308 Nr. 1 b). einzeln stehende Surrogate ergeben kein Paar, ein gültiges Paar im Text wird gelesen | SPEC-463 Nr. 3 erklärt die RFC-8785-Form im Paketkontext. Die Owner-Zuordnung folgt SPEC-308 Nr. 1 b) |
| `AssignmentGateTest` | 351 | SPEC-309 Nr. 2. ACTIVE bei sofortiger Anlage · SPEC-314 Nr. 4 b). transition CREATE und kein Endgrund · SPEC-465 Nr. 4. Nutzlastfelder validFrom und state | validFrom wird als Wert der Nutzlast geprüft. SPEC-268 in der Fallbezeichnung bleibt als Bezug zur Zeitdarstellung |
| `AssignmentGateTest` | 363 | SPEC-465 Nr. 1 und 4. adressierter Entwurf und Nutzlast von RoleAssignmentChanged.v1 | Zeitpunkt als Instant und übriger Entwurf werden geprüft, die Hüllenbytes sind ein separater Writer-Fall |
| `AssignmentGateTest` | 381 | SPEC-314 Nr. 4 b). Übergang END mit REVOKED im Audit · SPEC-465 Nr. 4. Schlüsselfeld und Nutzlast des Entwurfs | Das bisherige validFrom, Version und der neue Zeitpunkt sind eigene Orakel |
| `AssignmentGateTest` | 401 | SPEC-314 Nr. 4 b). abgewiesener Übergang CREATE im Ereignis | Grundcode und leerer EventWriter-Ausgang bleiben als Ergebnisorakel erhalten |
| `AssignmentGateTest` | 415 | SPEC-309 Nr. 3 b). OBJECT_NOT_FOUND bei fehlender Identität | IDENTITY_NOT_ASSIGNABLE bei vorhandener Objektzeile ohne Lebenszyklus ist technischer inkonsistenter Aufbau |
| `AssignmentGateTest` | 425 | SPEC-309 Nr. 3 b). Austritt, DELETED und Dienstidentität ohne wirksame Verantwortliche weisen ab | Im Orakel entsteht keine Zuordnung |
| `AssignmentGateTest` | 439 | SPEC-309 Nr. 2 und Nr. 3 b). SECURITY_HOLD bleibt zuweisbar, PLANNED ohne everActive bleibt SCHEDULED · SPEC-465 Nr. 4. Nutzlast hält den Zustand | Die Relation fehlt beim geplanten Fall |
| `AssignmentGateTest` | 457 | SPEC-309 Nr. 3 c) und d). Prüfung der Art, danach Genehmigungspflicht | Erfolg bei erlaubter Art und ohne Genehmigungspflicht |
| `AssignmentGateTest` | 473 | SPEC-309 Nr. 3 d). Abweisung bei gesetztem Genehmigungskennzeichen | Das Standardverhalten bei fehlenden Angaben bleibt Bestandsorakel. Die Standardwerte der Rollendefinition stehen in `SPEC-308` Nr. 1. |
| `AssignmentGateTest` | 489 | SPEC-309 Nr. 3 e) und h). Abweisung wegen eigener Vorteile einschließlich frischem Prozessbefehl bei bestehender Zuordnung | Ohne auslösende Person NO_EFFECT im Wiederanschluss |
| `AssignmentGateTest` | 504 | SPEC-309 Nr. 3 h). Wahl der auslösenden Personen für die Zuweisungsabweisung | ACTIVATION und TARGET_CHANGE allein sind kein Auslöser. OWN_ASSIGNMENT und ein weiterer Eintrag werden im Orakel berücksichtigt |
| `AssignmentGateTest` | 516 | — | CAUSES_MISSING und leerer Sperrverlauf sind Bestandsorakel der Schranke. Die gesonderten Belege zur Prozessgrenze trägt Slice 300 |
| `AssignmentGateTest` | 524 | SPEC-309 Nr. 3 a). Aufruf der Revisionserhöhung für Identität und Person vor den Lesungen | Das Orakel liest die Sperre und den Aufruf mit beiden Kennungen vor den Lesungen |
| `AssignmentGateTest` | 537 | SPEC-309 Nr. 3 a) und Nr. 5. Rechteprüfung und Revision beim Ende | Orakel hält Reihenfolge, PROCESSING, Delta ended und übergebene Urheber fest |
| `AssignmentGateTest` | 557 | SPEC-309 Nr. 5. Der Entzug durch den Prozess erreicht die Rechteprüfung | Die Auswahl der auslösenden Einträge ist als Bestandsorakel sichtbar. SPEC-401 Nr. 2 bindet Selbstausschlüsse an die für die Wirkung auslösenden Urheber |
| `AssignmentGateTest` | 575 | SPEC-309 Nr. 5. Vorteilsabweisung des Endes · SPEC-314 Nr. 4 b). abgewiesener Übergang END | Zuordnungen, Relationsschreibungen und EventWriter behalten ihren Stand |
| `AssignmentGateTest` | 595 | SPEC-309 Nr. 5. Annahme eines Entzugsaufrufs bei SCHEDULED | APPLIED, zuerst Zuordnungssperre und keine Relationsschreibungen |
| `AccessSourcesContractTest` | 39 | SPEC-304 Nr. 1. Isolationskatalog der Rollenquelle | Voller Katalog besteht, die Fallkennung ISO-01 bleibt Bezug für Slice 450/451 |
| `AccessSourcesContractTest` | 47 | SPEC-304 Nr. 1. Isolationskatalog der Vormerkungsquelle | Voller Katalog besteht, die Fallkennung ISO-01 bleibt Bezug für Slice 450/451 |
| `AccessSourcesContractTest` | 62 | SPEC-304 Nr. 1 · SPEC-388 Nr. 1 e) (1) | Bestehende Tags, fixtureId ERS-CT-01 und bestandener Katalogfall |
| `AccessSourcesContractTest` | 81 | SPEC-304 Nr. 1 · SPEC-388 Nr. 1 e) (2) | Bestehende Tags, fixtureId PRS-CT-01 und bestandener Katalogfall |
| `AccessSourcesContractTest` | 92 | — | Der lokale Zustandsfilter ist kein Isolationstest. Der getrennte Katalogfall hält den gekennzeichneten Nachweis |
| `AccessSourcesContractTest` | 113 | — | Der lokale Zustandsfilter samt Ende ist kein Isolationstest. Der getrennte Katalogfall hält den gekennzeichneten Nachweis |
| `AccessSourcesContractTest` | 141 | SPEC-388 Nr. 1 und e) (1). vollständige wirksame Zuweisungen über mehrere Seiten | Zwei bestehende Tags derselben Kennung zusammenziehen |
| `AccessSourcesContractTest` | 157 | SPEC-388 Nr. 1 und e) (1). vollständige nicht beendete Zuweisungen über mehrere Seiten | Zwei bestehende Tags derselben Kennung zusammenziehen |
| `AccessSourcesContractTest` | 176 | SPEC-388 Nr. 1 und e) (2). vollständige Vormerkungen über mehrere Seiten | Zwei bestehende Tags derselben Kennung zusammenziehen |
| `AccessTypesTest` | 13 | SPEC-253 Nr. 7. Arbeitsweise von ServiceLoader und Liste role/access_offer | Typeigenschaften prüft TypartefakteTest der Referenzanwendung |
| `IdentityTypesTest` | 13 | SPEC-253 Nr. 7. Arbeitsweise von ServiceLoader und Liste identity/org_unit | Typeigenschaften prüft TypartefakteTest der Referenzanwendung |
| `RecordSourceAttributesTest` | 70 | SPEC-356 Nr. 7. geführte Attribute einer verknüpften Identität aus der wirksamen Quellenkonfiguration | SPEC-356 Nr. 1 bleibt Kontext des Fixture-Aufbaus. [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) gehört dem Wächterfall in MutationGuardTest |
| `RecordSourceAttributesTest` | 98 | SPEC-356 Nr. 7. Lesefehler einer Verknüpfung oder Abbildung ergibt PERSISTENCE_UNAVAILABLE | Der direkte Tag bleibt. SPEC-356 Nr. 1 beschreibt den Aufbau. [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) gehört dem Wächterfall in MutationGuardTest |

### Erster enger Sensorlauf nach dem Umformen

`make -k -j2 stempel-check spec-abdeckung coverage-check` endete mit Exit 0. Die Matrix nennt repo-weit 2067
Testfälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Der Abgleich mit der Fallliste zählt
414 Testfälle der sechs Projekte, davon 310 mit und 104 ohne Kennung. Zeilen und Zweige aller sechs Projekte
haben dieselben Zähler wie am Startstand.

`make stempel-check` meldete für `integration-open-iam-connector-keycloak-jdk21` den Hinweis
`Stempel ungueltig`. Der gespeicherte Hash ist
`25a17444204af04eb6bf41b566bf0697fb6b8abcb13f50f3d48668b5addfe6ef`.
Der neu ermittelte Eingang hat den Hash
`f49d81e10c36dfe8dc50a0ec1c310d4df79433279fd4805eff237ee4ccc5e776`.
Der Eingangsvergleich ist ein Hinweis des Werkzeugs. `make contract-test` erneuerte den Vertragsbericht mit
558 bestandenen Fällen. Danach meldete `make integration-test` fünf gültige Einheiten. Keycloak lief mit `PASS`
und schrieb den Stempel zum erwarteten Eingang. `ddl-blf-persistence-postgresql` lief als Stichprobe. Drei
Einheiten wurden übernommen. Der anschließende Lauf von `make stempel-check`, `make spec-abdeckung` und
`make coverage-check` endete ohne Stempelhinweis oder Formbefund. Die Fallliste stimmt byteweise mit dem ersten
Lauf nach dem Umformen überein. Alle 22 Modulwerte für Zeilen und Zweige stimmen mit dem Startlauf überein.

### Eingrenzung der Fallbelege nach Review

Die Nacharbeit zu F-1 bis F-5 des unabhängigen Reviews hält die Grenzen der Doubles fest.
Die Protokolle prüfen die Aufrufreihenfolge und Sperrmodi.
Die gespeicherten Zustände und das letzte Audit-Ereignis bleiben eigene Orakel. Der Outbox-Ersatz im Erfolgsfall
hält die Reihenfolge und die Zeile fest. Den Vergleich der Aufrufertransaktion trägt die Beobachtung am Starter.
Zwei Fälle liefern nach der Eingrenzung technische Belege ohne Vertrags-Tag. Der Outbox-Fehlerfall belegt die
Ausnahmeart und den Endbestand. Für den Fremdmandantenfall vor der Guard-Prüfung trägt
[slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) Nr. 17 die
Entscheidung über die Reaktion an der Engine-Grenze. Beim Beenden hält das eine Orakel Audit und Ereignisentwurf,
das andere die Annahme des Aufrufs, Sperrprotokoll und leere Relationsschreibfolge fest.

Der Sensorlauf nach der Eingrenzung auf `76c9c17b0` endete für `make stempel-check`, `make spec-abdeckung`
und `make coverage-check` mit Exit 0. Die erzeugte Liste bestätigt 414 Fälle in den sechs Projekten, davon
308 mit und 106 ohne Kennung. Alle 16 präzisierten Zuordnungen stehen mit dem erwarteten Freitext und `PASS`
in der Fallliste. Die drei entfallenen Zuordnungen fehlen. Repo-weit meldet die Matrix 2065 Fälle mit Kennung,
511 Festlegungen ohne Nachweis und 0 Formbefunde. Alle Zeilen- und Zweigwerte der 22 gemessenen Module stimmen
mit dem Startlauf überein. Alle fünf Integrations- und Generatorstempel sind gültig. Der erneuerte
Keycloak-Stempel aus dem Lauf vor dem Review gilt auf demselben Eingang weiter. Der Vergleich der
Testquellen ergibt nach Abzug der KDocs bytegleichen Quelltext in allen 14 Dateien.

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
- Messung am Start: §3 mit aktuellem `main` und der Zuordnung je Datei und Fall erneuern. Die Zahl der Fälle ohne
  Tag entsteht je Datei aus der Quellerkennung abzüglich der eindeutigen Fälle in `build/spec-abdeckung/faelle.tsv`
  nach `make spec-abdeckung` (Welle §5 Nr. 10). Die Liste entfallener Kennungen wird je Datei gegen die Basis gelesen.
  Die Closure vergleicht dieselben Mengen am finalen Stand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und sein Selbsttest liegen auf `main`;
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md) liegt in `done/`.
Die Closures von Slice 335, 336, 346 und 438 sind für den Engine-Bestand übernommen. Die Engine-Startinventur misst
den Rest nach Slice 337 und den beiden Fall-Slices gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten).
Die Closures von
[slice-437](../done/slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md)
und [slice-439](../done/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md)
liegen auf `main`. Für die IAM-Gruppe sind
[slice-413](../done/slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md) und
[slice-416](../done/slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) abgeschlossen.
Das Umformen wartet auf die Closure jedes laufenden Slice mit umfangreichen Änderungen an denselben Testdateien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Umformen und sein Review passen nicht in einen Lauf;
  dann teilt der Planner die Gruppe nach den zwei Gruppen aus §1 (`blf-engine`; Identität, Zugriff und Domain).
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

- Ein Tag an der Klasse gilt für jeden ihrer Fälle. **Ausgang: entfallen.** Die Fallzuordnung aus §3 hält
  den beobachteten Teil der Festlegung fest. Der Befund zu geerbten und direkten Tags ist im Review belegt.
- Die Testkommentare ändern die Eingänge der betroffenen Einheiten. **Ausgang: entfallen.** §7 belegt die
  grünen Unit-Stichproben und die tatsächlich erneuerte Keycloak-Integration.
- Bei zusammengeführten Testquellen muss die Matrix neu erzeugt werden. **Ausgang: entfallen.** Die erzeugte
  Fallliste stimmt im unabhängigen Lauf bytegleich mit dem Stand des Implementers überein.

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

### Gelieferte Nachweise

- **Kommentarbestand:** Der Lieferdiff formt KDocs in 14 Dateien aus Engine, Identity, Access, ihren Typmodulen
  und Domain um. Die Start- und Abschlussinventur zählen dieselben 414 ausführbaren Fälle in 56 Testdateien.
  308 Fälle tragen eine Kennung und 106 bleiben ohne Kennung. Am Start trugen 242 Fälle eine Kennung.
- **Fallliste:** Im Vergleich zum Start auf `918b1928` enthält die erzeugte Ausgabe 84 neue und 13 präzisierte
  Fall-Kennungs-Zuordnungen. Vier Zuordnungen entfallen. Die Nacharbeit nach dem Review präzisiert darin den
  beobachteten Transaktionsbezug, die Abweisungs-Audits, Urheberdaten und den Zuweisungsausgang. Der technische
  Fremdmandantenfall behält seine ausführbare Guard-Prüfung. Die normative Reaktion trägt
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 17.
- **Sensornachweise:** `make spec-abdeckung` meldet 2.065 Fälle mit Kennung, 511 Festlegungen ohne Nachweis im
  Gesamtbestand und 0 Formbefunde. `make umzugsbilanz` beobachtet 2.456 Fälle vor und nach dem Diff und 0 Befunde.
  Alle 22 JaCoCo-Modulwerte entsprechen dem Startlauf. 558 Vertragsfälle bestanden. Keycloak lief im
  `make integration-test` auf `408427d67` tatsächlich neu, der PostgreSQL-Generator bestand die Stichprobe.
  Der Stempel- und Matrixlauf der Rolle Verifier bestätigt fünf gültige Einheiten und die erzeugte Fallliste.
- **Rollenbelege:** [Review](../../../reviews/2026-12-15-slice-421-review.md) in `9d4e300df`,
  [Nachreview](../../../reviews/2026-12-15-slice-421-nachreview.md) in `e661da6d9` und
  [Verifikation](../../../reviews/2026-12-15-slice-421-verifikation.md) in `695ae0349`. F-1 bis F-5 sind
  geschlossen. Für das interne Umformen der Testkommentare entfällt die Validierung auf End-Nutzer-Wert.
- **Gates:** Vollgate des Implementers auf `fa162cc6d` Exit 0. Hauptzweig-Vollgate auf `7bff8bb88`
  Exit 0 nach 328 s. Beide festen Unit-Stichproben PASS. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt
  keinen E2E-Auslöser.
  Die Wellen-Closure trägt ihre E2E-Pflichtläufe.

### Steering Loop und verbleibende Träger

- **Steering-Loop-Eintrag:** Der Vergleich eines Tags liest die emittierte Fallzeile mit ihrem Freitext und
  die beobachtende Assertion zusammen. Er differenziert dabei eine übergebene Transaktion von gespeichertem
  Zustand und die Eigenschaften vorhandener Einträge von deren Vorhandensein. Eine geerbte oder stehen
  gebliebene Kennung wird am tatsächlich ausgeführten Fall gelesen.
- **Beobachtungs-Register:**
  [`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-421.md)
  und
  [`BEO-ALL/kommentar-beschreibt-nicht-den-code`](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-421.md).
- **Weitere Träger:** Vertragsfallkennungen und ihre Matrix-Verknüpfung tragen Slice 450 und Slice 451.
  Der fachliche Nachweis für das Guard-Feld N-4 folgt in Slice 434 §1 Nr. 18.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slices und Register.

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
Die Closure von Slice 416 führt außerdem `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`. §3 bindet deshalb auch alte
Klassenkommentare in teilgetaggten Dateien an das jeweilige Fallorakel.

Alle berührten Sub-Areas GF.
