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
sie beobachten. Die Vorabinventur in §3 misst `1cc204347` nach den Closures von Slice 335, 336, 346, 413, 416 und 438.

1. `blf-engine`: 34 Testdateien mit 274 Fällen, 148 mit erkanntem Tag und 126 ohne. Sieben Dateien enthalten beide
   Zustände. Drei weitere Dateien sind Helfer ohne erkannten Fall.
2. Identität, Zugriff, Domain und ihre Typartefakte: 21 Testdateien mit 137 Fällen, 91 mit erkanntem Tag und 46 ohne.
   Zwei Dateien enthalten beide Zustände. Drei weitere Dateien sind Helfer ohne erkannten Fall.

Damit umfasst die Vorabinventur 55 Testdateien mit 411 Fällen und sechs Helfer. Dateien und Fälle ohne Tag zählen zum
Inventar. Die tatsächlich umzuformenden Zuordnungen folgen aus den belegten Kommentarfunden in §3, auch in Dateien
mit bestehenden Tags. Die Engine-Startinventur misst den Rest nach den in §4 genannten Closures.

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

- [ ] Umformen: Jeder Kommentar mit Kennung aus dem Startinventar §3 hat den Ausgang Tag am tragenden Fall,
      bereits von einem gleichlautenden Tag abgedeckt, Kontext mit Grund oder benannter Träger. §7 belegt je Datei
      die hinzugekommenen, entfallenen und verbleibenden Kennungen, einschließlich der Fälle ohne Tag. Ein bestehender
      Tag gilt auch in einer teilgetaggten Datei allein für sein tatsächliches Fall- oder Klassenziel.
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

### Vorabinventur

Gemessen auf `1cc204347` (2026-12-14). `git ls-files -- '*.kt' '*.java'` begrenzt auf `src/test` der sechs
Projekte listet die Dateien. `git show 1cc204347:<Pfad>` liefert den Quelltext. Je Zeile bilden Pfad, Zeilennummer
und Text mit `SOH` als Trennzeichen die Eingabe für `ERKENNUNG` aus `tools/repo/umzugsbilanz.sh` und `TAGS` aus
`tools/repo/spec-abdeckung.sh`. Als Fälle zählen `F`-Zeilen, als Tag am Fall eine `T`-Zeile mit gleichem Dateipfad
und gleicher Fallzeile (`C`) oder gleicher einfacher Klasse (`K`). Die Tag-Spalte zählt Fälle, nicht Tag-Zeilen.
Die Vorabinventur bewertet weder die fachliche Zuordnung noch den Testausgang. Die sechs Helfer aus §1 haben null
`F`-Zeilen. Dateiklassen, einzelne Fälle und Kommentare im Rumpf werden getrennt gelesen.

| Modul | Testdatei | Fälle | Mit erkanntem Tag | Ohne Tag |
|---|---|---:|---:|---:|
| `blf-engine` | `CalculationEventTest.kt` | 4 | 4 | 0 |
| `blf-engine` | `DecimalListEvaluationTest.kt` | 4 | 0 | 4 |
| `blf-engine` | `EngineObjectWriterTest.kt` | 13 | 13 | 0 |
| `blf-engine` | `EvaluatorTest.kt` | 14 | 14 | 0 |
| `blf-engine` | `InitialCalculationProofTest.kt` | 7 | 7 | 0 |
| `blf-engine` | `LifecycleWorkAdmissionTest.kt` | 2 | 2 | 0 |
| `blf-engine` | `MutationReadViewTest.kt` | 10 | 10 | 0 |
| `blf-engine` | `NumericEvaluationTest.kt` | 3 | 0 | 3 |
| `blf-engine` | `ObjectAttributeChecksTest.kt` | 4 | 4 | 0 |
| `blf-engine` | `ObjectCommandContentTest.kt` | 5 | 1 | 4 |
| `blf-engine` | `ObjectComponentSpecTest.kt` | 3 | 0 | 3 |
| `blf-engine` | `ObjectComponentTest.kt` | 33 | 0 | 33 |
| `blf-engine` | `ObjectDeletionCleanupTest.kt` | 7 | 7 | 0 |
| `blf-engine` | `ObjectListingsTenantTest.kt` | 4 | 4 | 0 |
| `blf-engine` | `ObjectMutationCommandRightsTest.kt` | 30 | 12 | 18 |
| `blf-engine` | `ObjectMutationHooksTest.kt` | 3 | 0 | 3 |
| `blf-engine` | `ObjectMutationRightsOrderTest.kt` | 4 | 0 | 4 |
| `blf-engine` | `ObjectMutationRightsTest.kt` | 4 | 1 | 3 |
| `blf-engine` | `ObjectRemovalLocksTenantTest.kt` | 2 | 2 | 0 |
| `blf-engine` | `ObjectWriteBackTest.kt` | 9 | 9 | 0 |
| `blf-engine` | `OutboxEventWriterTest.kt` | 7 | 1 | 6 |
| `blf-engine` | `OutboxMessageDigestTest.kt` | 1 | 0 | 1 |
| `blf-engine` | `RecalculationCatchupTest.kt` | 8 | 8 | 0 |
| `blf-engine` | `RecalculationLoadAuditTest.kt` | 5 | 0 | 5 |
| `blf-engine` | `RecalculationRightCheckTenantTest.kt` | 7 | 7 | 0 |
| `blf-engine` | `RecalculationRightCheckTest.kt` | 19 | 17 | 2 |
| `blf-engine` | `RecalculationSchedulerTest.kt` | 6 | 6 | 0 |
| `blf-engine` | `RecalculationTest.kt` | 28 | 1 | 27 |
| `blf-engine` | `RecalculationWorkerTest.kt` | 4 | 4 | 0 |
| `blf-engine` | `RelationEvaluationBudgetTest.kt` | 5 | 0 | 5 |
| `blf-engine` | `RelationRowsOfForeignTenantTest.kt` | 3 | 3 | 0 |
| `blf-engine` | `RuleGraphCalculationPreviewTest.kt` | 12 | 9 | 3 |
| `blf-engine` | `RuleStandsTenantCacheTest.kt` | 2 | 2 | 0 |
| `blf-engine` | `TextListCommandTest.kt` | 2 | 0 | 2 |
| `open-iam-access` | `AccessSourcesContractTest.kt` | 14 | 10 | 4 |
| `open-iam-access` | `AssignmentGateTest.kt` | 17 | 0 | 17 |
| `open-iam-access` | `RoleResponsibilitiesContractTest.kt` | 4 | 4 | 0 |
| `open-iam-access` | `RoleResponsibilitiesTest.kt` | 3 | 3 | 0 |
| `open-iam-identity` | `AssignmentRevisionTest.kt` | 4 | 4 | 0 |
| `open-iam-identity` | `DeletedIdentityTest.kt` | 4 | 4 | 0 |
| `open-iam-identity` | `DormancyTest.kt` | 6 | 6 | 0 |
| `open-iam-identity` | `IdentityViewGapsTest.kt` | 5 | 4 | 1 |
| `open-iam-identity` | `ModuleCreationTest.kt` | 5 | 5 | 0 |
| `open-iam-identity` | `MutationGuardTest.kt` | 6 | 6 | 0 |
| `open-iam-identity` | `MutationParticipantTest.kt` | 16 | 16 | 0 |
| `open-iam-identity` | `PrincipalLookupTest.kt` | 7 | 7 | 0 |
| `open-iam-identity` | `PrincipalReadsTest.kt` | 3 | 0 | 3 |
| `open-iam-identity` | `PrincipalResolutionTest.kt` | 11 | 11 | 0 |
| `open-iam-identity` | `RecordIdentityDirectoryTest.kt` | 11 | 0 | 11 |
| `open-iam-identity` | `RecordSourceAttributesTest.kt` | 2 | 2 | 0 |
| `open-iam-identity` | `SamePersonTest.kt` | 9 | 9 | 0 |
| `open-iam-domain` | `IdentityLifecycleTest.kt` | 3 | 0 | 3 |
| `open-iam-domain` | `RoleOwnerPrincipalTest.kt` | 5 | 0 | 5 |
| `open-iam-access-types` | `AccessTypesTest.kt` | 1 | 0 | 1 |
| `open-iam-identity-types` | `IdentityTypesTest.kt` | 1 | 0 | 1 |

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
| `AccessSourcesContractTest.kt`, `RoleResponsibilitiesContractTest.kt` | Im Körper ausgewählte Katalog-`fixtureId` und `Verdict.PASS` belegen die beiden Zustandsfälle. Deren `SPEC-304`- und `SPEC-388`-Tags bleiben am jeweiligen Fall. `ERS-CT-01` und `PRS-CT-01` stehen mit Port in der ersten Spalte, `ISO-01` hat mehrere Träger. Die Kennungsform und ihre Matrixbindung tragen [slice-450](../open/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) und [slice-451](../open/slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md). |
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
Die Closure von Slice 416 führt außerdem `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`. §3 bindet deshalb auch alte
Klassenkommentare in teilgetaggten Dateien an das jeweilige Fallorakel.

Alle berührten Sub-Areas GF.
