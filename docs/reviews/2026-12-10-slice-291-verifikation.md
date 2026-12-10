# Verifikation zu slice-291 — 2026-12-10

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen, Kriterien und Spezifikation.

**Gegenstand:** `slice-291`, Stand `cf7cf366e863f6d269dd3e9d54dde4d370ffb0a6` auf dem Zweig `slice-291`.
Grundlage ist `git diff main...cf7cf366e` (Merge-Basis vor `1a31f1d31`, siehe V-7).

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-10.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-291` §§1–6 (Ziel, DoD, Abgleichstabelle, Mutationsproben, Risiko); `slice-073` §1 und §2 als benannter
  Träger.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 1 bis 6,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ und „Negative
  (Anlegen zu eigenen Gunsten)“, [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- SPEC-386 Nr. 1 bis 9, SPEC-388 Nr. 1 d), SPEC-402 Nr. 1 und 2, SPEC-440 Nr. 5 und 6.
- Code-Review in drei Läufen (`2026-12-10-slice-291-code.md`, `-r2.md`, `-r3.md`); übergeben sind F-7 und I-1.
- Eigene Läufe: `make docs-check` (Exit 0, 0 Befunde), `tools/harness/working-tree-hash.sh` gegen den
  Gate-Nachweis, Auszählung der JUnit-Berichte unter `referenzanwendung/build/test-results/`. Kein Gradle-,
  Docker- oder Mutationslauf durch den Verifier.

---

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — `ObjectWriter.prepare` bestimmt die Sperrart aus Modell und Regelständen; Abgleich unter der Sperre, Neubeginn bei Abweichung | erfüllt | `ObjectMutationRights.prepare` liest Modell, Abbildungen und aktive Regelstände samt Lesewegen und wählt `ADVANCE` bzw. `SHARED`; `EngineObjectWriter.prepare` delegiert. `ObjectComponent.plannedMutation` bereitet außerhalb der Transaktion im Lesestand vor, `commandAccess` sperrt den Zähler im vorbereiteten Modus und ruft danach `verify`; ein `CONFLICT` startet über `ObjectTransactions.executePrepared` neu, mit neuer Vorbereitung je Versuch. Fälle: `ObjectMutationRightsTest` (jede Quelle, Leseweg, Versionsabgleich je Komponente), PostgreSQL Modellwechsel (`SHARED`, `ADVANCE`), Regelpaket-Aktivierung (`ADVANCE`, `ADVANCE`, Zähler +2), Versuchsschranke. Mutationsproben in §3 rot beobachtet. |
| 2 — Mitschreibende, `MutationGuard`, `RightsChangeGuard` in der Reihenfolge; Abweisung ohne Teilmutation | erfüllt | Reihenfolge am Code gegen SPEC-440 Nr. 5: Zähler, `verify`, Mandant, `commandId`, `mutations.lock`, `guard.open` (d)); Version, Schema, `MutationGuard`, MAC (g) bis j)); `RightsChangeGuard.check` (k)); Schreiben, `mutations.applied`, Ledger, Audit (l) bis n)). `ObjectMutationRightsOrderTest` mit vier Fällen; Rückschreiben über `RecalculationRightCheck` mit Guard. Abweisung wirft vor `afterObjectWrite`; die PostgreSQL-Fälle vergleichen den Mandantenbestand vorher und nachher. |
| 3 — Erlaubte und abgewiesene rechtewirksame Änderungen einschließlich konkurrierender Aktivierung belegen Objekt, Aufträge, Outbox und Audit am produktiven Einstieg | erfüllt, mit Grenze (F-7) | `MutationRightsPostgresTest`, zehn Fälle über `Basiskomposition.commands`, `.rules` und `.recalculation` mit PostgreSQL-Adaptern: zulässig (Objekt, Relation, Aufträge, Outbox, Ledger, Audit `EXECUTED`), abgewiesen (unveränderter Bestand samt Zähler, Audit `REJECTED`), Modellwechsel und Regelpaket-Aktivierung zwischen Vorbereitung und Sperre (Objekt, Relation, Aufträge, Outbox, Audit), Anlegen zulässig und abgewiesen, Rückschreiben der Erstbestimmung, offene Urheber an Kante und Endobjekt. Zu F-7 siehe unten. |
| `make gates` grün | erfüllt | `.harness/state/gates-passed.head` nennt `cf7cf366e`; `gates-passed.diffsha` und der aktuelle Arbeitsbaum-Hash sind gleich (`8e2797a6…a9ad9`). |
| Review mit Report | erfüllt | Drei Reports; der Nachschau-Lauf r3 ist nicht blockierend. |
| Doku-Update bei Änderung eines öffentlichen Vertrags | erfüllt | Kein öffentlicher Vertrag berührt: die neuen Verträge in `blf-api` sind nach SPEC-440 Nr. 6 keine öffentliche API; Signaturstand nachgezogen. `harness/README.md` und `harness/sensors/durchstich.md` nennen die neuen Fälle. Hinweis V-4. |
| Closure-Notiz mit Lerneintrag | offen | §7 trägt nur den Platzhaltersatz; erwartbar vor der Closure. |
| Beobachtungs-Register | offen | Noch kein Beleg oder Ausgang in §7. |
| Risiko aus §6 mit Ausgang | offen | Ausgang noch nicht notiert. Der Modellwechsel-Fall (`SHARED`, dann `ADVANCE`) belegt das Risiko als gemindert. |
| Drei Paarungen | nicht Gegenstand | Prüft die Wellen-Closure. |

**Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3
a).** Der Diff ändert Kotlin-Quellen, der Beleg ist also verlangt. Die JUnit-Berichte liegen vor:
`durchstichTest` 365 Fälle, `keycloakTest` 13, `ganzerWegTest` 1, jeweils ohne Fehlschlag, Fehler oder Auslassung,
geschrieben 10:29 bis 10:31 Uhr; `5c2a4a912` ist um 10:32:55 Uhr festgeschrieben. Zwischen `5c2a4a912` und
`cf7cf366e` liegt allein `docs/reviews/2026-12-10-slice-291-code-r3.md`. Der Beleg trägt mit der Grenze aus V-6.

## Übergebene Fragen

**F-7 — trägt der Schalter `tenantPolicyEnabled` den „produktiven Einstieg“?** Ja, mit Grenze. Der Pfad liegt
vollständig in `src/main`: `Basiskomposition` baut `ObjectMutationRights`, `ModelRightsChangeGuard`, Vorschau und
Rückschreibe-Guard aus den PostgreSQL-Adaptern; die Fixture setzt allein den Konstruktorparameter und ruft die
öffentlichen Ports. Es gibt in diesem Repo keinen anderen produktiven Einstieg als die Komposition (kein
Anwendungs-`main`, der sie baut). Mit `false` bleibt das Verhalten fail-closed: Die Modellaktivierung endet ohne
`modelCompiler` in `PORT_NOT_CONFIGURED`, und ein dennoch aktives Modell lässt jede Objektänderung über
`checkActiveModel` mit `POLICY_UNAVAILABLE` enden. Ein Vorteil kann also nicht ungeprüft entstehen. Den Wechsel des
Defaults trägt `slice-073` DoD 2 („`GrantPolicy` steht in keiner Komposition mehr“). Die Grenze: §1 und §3 nennen
weder den Schalter noch diesen Träger (V-4); die Closure-Notiz soll die Paarung nennen.

**I-1 — fällt ein Auftrag aus einer Aktivierung derselben Person unter SPEC-386 Nr. 4 e) Satz 2?** Nein.
`createdHere` verlangt `causes == creation.causes`, und `CauseSet.equals` vergleicht `origins`, `actors` und
`unknown`. Ein Aktivierungsauftrag trägt `origins = {ACTIVATION}` (`RulePackageCatalog.activationCauses`), die
vereinigten Urheber enthalten damit `ACTIVATION` und sind ungleich den Urhebern der Anlage (`COMMAND`); dazu
kommen die Unterzeichnenden als weitere `actors`. Das gilt auch für zusammengefasste Aufträge. Das Ergebnis ist
spec-konform: Nach Nr. 4 f) und Nr. 9 a) prüft erst die Berechnung eine Aktivierung, und hier prüft sie das
Objekt als bestehendes. Es hängt aber allein an der `origins`-Komponente des Vergleichs, die kein Fall hält (V-2).
Die Ausnahme greift dagegen für einen Auftrag aus einem späteren Befehl desselben Principals mit gleichem
`CauseSet`; das Lesart-Urteil dazu steht in V-3.

## Plan gegen Code

| Plan §3 | Code | Abweichung |
|---|---|---|
| ObjectWriter, Autorisierung, Guards, Komposition | `ObjectMutationRights`, `EngineObjectWriter`, `ObjectComponent`, `ObjectTransactions`, `ModelRightsChangeGuard`, `MutationModelComparison`, `MutationCondition`, `TenantModelPolicy`, `Basiskomposition`, `RecordPrincipalIdentity.lockAssignments` | Schalter `tenantPolicyEnabled` mit Default `false` und Startprüfung ungeplant (V-4) |
| Produktiver Durchstich und Gegenfälle | `MutationRightsPostgresTest`, `MutationRightsFixture`, `MutationRightsModel` | — |
| `ObjectWriteBack`, `RecalculationRunner` | wie geplant, dazu `RecalculationRightCheck`, `RecalculationPreparation` | — |
| — | `blf-api`: `CalculatedObjectValuePreview`; `blf-engine`: `RuleGraphCalculationPreview`, `PreviewTargets`, `MutationReadView` | Vertragszugang nicht in der Datei-Tabelle (V-5) |
| Abgleichstabelle, elf Zeilen | Je Zeile ein Fall gefunden, Zuordnung stimmt | — |
| Benannt statt gebaut: Objektbefehl und eingebettete Relationen | `delete`, `createRelation`, `deleteRelation` unverändert fail-closed | Kein Träger benannt (V-1) |

## Befunde

| ID | Schwere | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | MEDIUM | `delete`, `createRelation` und `deleteRelation` enden bei aktivem Modell immer mit `POLICY_UNAVAILABLE`, auch mit gebundenem Guard. Das ist fail-closed und verletzt keinen Liefer-Punkt, die DoD sagt diese Pfade nicht zu. SPEC-386 Nr. 2 nennt aber „die Objekt- und Relationsports“ als geprüfte Wege, und weder §1 noch „Benannt statt gebaut“ noch ein Slice in `open/` nennt den Träger. `slice-073` setzt einen Relationswechsel unter aktivem Modell voraus. Die Closure nennt einen Träger mit Kennung oder legt einen Slice in `open/` an. | SPEC-386 Nr. 2, [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 3 | `ObjectComponent.kt` `delete`, `createRelation`, `deleteRelation` »checkActiveModel(tx, caller, rejection)« |
| V-2 | LOW | Die Abgrenzung der Ausnahme nach der Herkunftsart hat keinen Fall. Der Gegenfall „fremder Urheber“ in `RecalculationRightCheckTest` ändert nur `actors`; eine Mutation, die in `createdHere` allein `actors` vergleicht, bliebe grün und ließe einen Auftrag mit anderer `CauseOrigin` unter die Ausnahme fallen. | SPEC-386 Nr. 4 e) Satz 2, Nr. 8 b); SPEC-402 Nr. 1 | `RecalculationRightCheck.kt` »causes == creation.causes« · `RecalculationRightCheckTest.kt` »open[1] = open[1].copy(causes = other)« |
| V-3 | INFO | Lesart zu Nr. 4 e) Satz 2: Der dritte Fall von `RecalculationRightCheckTest` hält ausdrücklich, dass ein Auftrag einer anderen Änderung mit den Urhebern der Anlage unter die Ausnahme fällt. Das trägt der Wortlaut, der an die Urheber anknüpft; der spätere Befehl selbst ist nach Nr. 4 f) mit dem Objekt als bestehendem geprüft, ein ungeprüfter Vorteil entsteht nicht. „aus dessen Anlage“ lässt sich auch als Herkunft des Auftrags lesen; ist das gemeint, ist es eine Spec-Lücke an den Planner. | SPEC-386 Nr. 4 e), f) | `RecalculationRightCheckTest.kt` »job.copy(cause = RecalculationCause.Change(UUID.randomUUID()))« |
| V-4 | LOW | Der Schalter `tenantPolicyEnabled` steht nicht im Plan, nicht im KDoc der `Basiskomposition` (der jeden anderen Parameter nennt), und seine Startprüfung (`PORT_NOT_CONFIGURED` ohne `identity` oder `role`) hat keinen Fall. Den Wechsel des Defaults trägt `slice-073`; §7 soll die Paarung nennen. | Plan §3, `AGENTS.md` §3.7 | `Basiskomposition.kt` »private val tenantPolicyEnabled: Boolean = false,« |
| V-5 | LOW | Der neue Vertrag `CalculatedObjectValuePreview` in `blf-api` steht nicht in der Datei-Tabelle. SPEC-388 Nr. 1 d) zeigt einen einzigen Vertrag `CalculatedValuePreview` mit `PreviewValues { before: ObjectValue?, after: ObjectValue? }`; der Code führt ihn mit `TypedValue` weiter und trägt die Spec-Form unter einem zweiten Namen. Keine Spec-Änderung, keine ADR. Planner entscheidet, ob die Spezifikation den zweiten Vertrag nennt oder der alte entfällt. | SPEC-388 Nr. 1 d), Plan §3 | `CalculatedObjectValuePreview.kt` »interface CalculatedObjectValuePreview : CalculatedValuePreview« |
| V-6 | LOW | Die Durchstich-Berichte binden sich über Zeitstempel an den Stand von `5c2a4a912`, nicht über einen Hash, und weisen den Exit-Code nicht selbst aus. `5c2a4a912` liegt noch nicht auf `main`; nach `AGENTS.md` §6 nennt die Closure einen Commit auf dem Hauptzweig oder läuft neu. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), `AGENTS.md` §6 | `referenzanwendung/build/test-results/` |
| V-7 | INFO | `main` steht inzwischen auf `1a31f1d31` (Plan von `slice-320`, nur Markdown). Der Zweig enthält ihn nicht; `git diff main..cf7cf366e` zeigt deshalb das Löschen dieser Datei. Die Verifikation stützt sich auf `main...cf7cf366e`. Vor der Closure `main` erneut einführen. | — | `docs/plan/planning/in-progress/slice-320-testabdeckung-als-gate-festlegen.md` |
| V-8 | LOW | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ verlangt, dass „dieselbe Änderung für eine andere Person“ gelingt. Der zulässige Fall nutzt ein Modell ohne Recht, nicht eine andere Person, und §3 nennt diesen Teil nicht unter den Kriterien ohne Fall. Die Closure führt ihn in der Liste der Träger mit. | Plan §3 „Gegen die Kriterien im Bezug“ | `MutationRightsPostgresTest.kt` »test.activate("1", false)« |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 4 und 5 | Mit Mandantenmodell ist der Guard Pflicht (Startprüfung), ohne gilt `GrantPolicy` als eigene Policy; Zähler zuerst, feste Sperrfolge. Ohne Befund. |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) | Transaktionsskript im Anwendungsfall, Wiederholung nur bei `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`, danach `PERSISTENCE_UNAVAILABLE` ohne Fachschreibvorgang (PostgreSQL-Fall). Ohne Befund. |
| [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) | `guard.open` je Mandant, `check` verlangt den Mandanten des Schreibkontexts; einen Fall über die Mandantengrenze verspricht der Plan nicht. Ohne Befund. |
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | Versionsprüfung vor `MutationGuard` und Rechteprüfung (`ObjectMutationRightsOrderTest`). Ohne Befund. |
| SPEC-386 Nr. 5 | `OWN_ADVANTAGE_REJECTED` weist ohne Zustandsänderung ab, Audit `REJECTED` in eigener Transaktion. Ohne Befund. |
| `make docs-check` | Exit 0, 0 Befunde auf `cf7cf366e` samt diesem Report. |
| Hard Rules | Keine Suppression, keine neue Abhängigkeit in `verification-metadata.xml`, Stempel durch den Gate-Lauf gedeckt. Ohne Befund. |

## Summary

| Schwere | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 5 |
| INFO | 2 |

## Verdikt

Die drei Liefer-Punkte sind erfüllt, `make gates` ist auf dem Stand bestätigt, die Durchstich-Berichte liegen vor.
Kein Befund blockiert die Lieferung. Vor `done/` stehen die Closure-Pflichten aus: Notiz, Register, Risikoausgang.
Die Closure nennt dabei den Träger zu V-1 und die Paarung zu F-7 und V-4, führt V-8 in der Kriterienliste, bindet
den Durchstich-Beleg nach V-6 und führt `main` nach V-7 erneut ein. V-2 und V-5 gehen als Folgearbeit an den
Planner, V-3 als mögliche Spec-Lücke.
