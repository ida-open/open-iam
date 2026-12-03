# Verifikation: slice-071 — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Plan §1/§3/§6, Spezifikation und Entscheidungen; dazu
Plan-vs-Code-Diff. Nicht gegen den Diff als Review (das war `docs/reviews/2026-12-03-slice-071-review.md`).

**Rolle und Maschine:** Verifier-Subagent auf Maschine w1 = **andere Maschine als der Bauer** (Bauer und Review:
Subagenten von w3, Maschine w3). Frischer Kontext, eigener Wegwerf-Worktree neben dem Hauptbaum, am Hauptbaum nichts
geändert.

**Gegenstand:** slice-071 — Bau `a607687b..02ae020c`, Review `b0822685` (0 HIGH, 3 MEDIUM, 1 LOW, 5 INFO), Nacharbeit
`ba76a979` bis `bab31563` (F-1, F-3, F-4, F-7; DoD und Ziel auf das Gebaute `767a1ab0`, `3ab7beea`).
**Stand:** `3ab7beea` = `origin/main` nach `git pull`; `02ae020c` und `bab31563` sind Vorfahren.

**Skill:** `.claude/agents/verifier.md` · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- `slice-071` §1 bis §3, §6 (Plan, Stand `3ab7beea`)
- `SPEC-003`, `SPEC-005` Nr. 5 und 6, `SPEC-268`, `SPEC-440` Nr. 6 h), `SPEC-462` Nr. 2 und 6, `SPEC-465` Nr. 1, 2, 4
- [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5, [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- `CO-008` R-14, R-14b, R-31; Roadmap Zeile `wave-004-kern`; `wave-002-ports`; `slice-145`
- `AGENTS.md` (Hard Rules, §3.7), Review-Report zu slice-071

**Gefahren:** `make test` (Exit 0), `make solid-check` (0 Befunde), `make architecture-check` (0 Befunde),
`make docs-check-host` (0 Befunde), `make stempel-check` (gültig), 17 Mutationen mit `make test`. **Nicht gefahren**
(Auftrag): die drei Durchstich-Targets und `make gates` als Ganzes.

---

## DoD-Zeilen gegen Code und Fälle

| DoD-Zeile (§2) | Ergebnis | Beleg |
|---|---|---|
| 1 `EventWriter` in `blf-api`, Umsetzung in `blf-engine`; `ObjectComponent` und `AssignmentGate` hängen allein darüber an | bestätigt | `git grep`: einziger `append` auf `OutboxStore` in `src/main` ist `OutboxEventWriter`; `ObjectComponent` und `AssignmentGate` tragen `events: EventWriter`; `TriggerEvent` entfällt |
| 2 `EventWriter` ruft `ProcessStarter` mit der Zeile; Objekt je Typ aus Umschlag und Inhalt; Fall je Typ, rot unter Mutation | bestätigt für den Code; Durchstiche unbestätigt (V-6) | `EventTriggerTest`, `ProcessKernelTest`, `OutboxEventWriterTest`; Mutationen M5, M6, M8, M9, M10, M16 rot; Zusage ist seit `767a1ab0` das Objekt, nicht die Instanz — ehrlich benannt, Träger fehlt (V-1) |
| 3 Hüllform von `RoleAssignmentChanged.v1` nach `SPEC-465` Nr. 1 und 2; fester Vektor, rot unter Mutation | bestätigt für den Code; Durchstiche unbestätigt (V-6) | `OutboxEventWriterTest` (Vektor), `AssignmentGateTest`, `ProzessTest` (Vektor aus PostgreSQL, nicht gefahren); Mutationen M1 bis M4, M11, M12, M15 rot |
| 4 `make gates` grün | Teile bestätigt | `make test`, `make solid-check`, `make architecture-check`, `make docs-check-host`, `make stempel-check` grün auf `3ab7beea`; das Ganze nicht gefahren (V-6) |
| 5 Review, Report liegt vor | bestätigt | Review-Report vorhanden; F-1, F-3, F-4, F-7 behoben (M8, M9, M7; keine Zeile über 120 in `src/main` unter `blf/` und `iam/`); F-2 durch die Änderung der DoD behoben; F-5, F-6, F-8 ohne Ausgang (V-5) |
| 6 bis 10 Doku-Update, Closure-Notiz, Register, Ausgang je Risiko, Paarungen | offen, vor Closure erwartet | §7 steht auf „offen bis zur Closure“; §6 trägt „bei Closure“ als Ausgang (V-5) |

## Plan-vs-Code-Diff (§3)

Jede Zeile der Datei-Tabelle ist im Diff `a607687b^..HEAD` wiederzufinden: `Events.kt` und `Process.kt` in `blf-api`,
`OutboxEventWriter.kt`, `ObjectComponent.kt`, `ProcessKernel.kt`, `EventTrigger.kt`, `AssignmentGate.kt`,
`Basiskomposition.kt` und die genannten Tests. Nicht im Plan, aber im Diff: `Events.kt` unter `blf-process` (Testhilfe),
Änderungen an `.a-check.yml`, `spec/specification.md`, `repo.mk` u. a. stammen von `slice-146` und gehören nicht zu
diesem Slice. „Benannt statt gebaut“ stimmt mit dem Code überein: kein `schemaVersion`, kein `validTo`, keine Instanz
aus
`RoleAssignmentChanged.v1`.

## Mutationen (je `make test` auf einer Wegwerfkopie des committeten Stands)

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M1 | `payload` aus der Hüllform streichen | rot: `OutboxEventWriterTest`, `ObjectComponentTest` |
| M2 | Grenze `aggregateVersion >= 1` auf `>= 0` | rot: `OutboxEventWriterTest` |
| M3 | `occurredAt` als `Instant.toString()` statt Form nach `SPEC-268` | rot: `OutboxEventWriterTest`, `ObjectComponentTest` |
| M4 | `aggregateVersion` als Zeichenkette | rot: `OutboxEventWriterTest`, `ObjectComponentTest` |
| M5 | Objekt von `RoleAssignmentChanged.v1` aus `aggregateId` statt `payload.identityId` | rot: `EventTriggerTest` (2 Fälle) |
| M6 | `typeId` von `RoleAssignmentChanged.v1` statt `identity` auf `null` | rot: `EventTriggerTest` |
| M7 | `trigger_occurred_at` aus dem Umschlag (Millisekunden) statt aus der Zeile | rot: `ProcessKernelTest` |
| M8 | Typfilter `eventType == event.type` streichen | rot: `ProcessKernelTest` |
| M9 | Fehler von `ProcessStarter.start` im Schreiber verschlucken | rot: `OutboxEventWriterTest` |
| M10 | `start` vor `append` | rot: `OutboxEventWriterTest` (2 Fälle) |
| M11 | `aggregateVersion` der Zuweisung plus 1 | rot: `AssignmentGateTest` (2 Fälle) |
| M12 | `aggregateVersion` von `ObjectChanged.v2` fest 1 | rot: `ObjectComponentTest` |
| M13 | `events.append` hinter `recalculation.schedule` (Review F-6) | **überlebt**, `make test` Exit 0 |
| M14 | `subjectId ?: return` durch Nullwert ersetzen (§6, dritter Punkt) | **überlebt**, `make test` Exit 0 |
| M15 | Schlüssel des Gates `assignmentId` statt `identityId` | rot: `AssignmentGateTest` (2 Fälle) |
| M16 | Objekt von `ObjectChanged.v2` nicht aus `aggregateId` | rot: `EventTriggerTest`, `ProcessKernelTest` |
| M17 | `change` von `ObjectChanged.v2` fest `UPDATED` statt aus `payload` | **überlebt**, `make test` Exit 0 |

14 von 17 rot, drei überlebende (M13 und M14 bekannt, M17 neu). Der Hauptbaum blieb unverändert; jede Kopie wurde
nach dem Lauf auf den Stand zurückgesetzt.

## Findings

Spalten gespiegelt aus dem Output-Schema des Reviewer-Skills
(`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill).

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Träger der Anlage einer Instanz aus `RoleAssignmentChanged.v1` mit Definition steht nicht auf `main`: Die Zeile `wave-004-kern` der Roadmap nennt weder das Ereignis noch den Auslöser aus Ereignissen; `git grep RoleAssignmentChanged` findet ihn in keiner Roadmap-, Wellen- oder Carveout-Zeile als Träger. §1, §3 und §6 sagen „Träger ist die Zeile `wave-004-kern` der Roadmap“, die Rückführung nach §4 trägt den Gegenstand nicht. | `BEO-ALL/uebergebener-befund-ohne-traeger` · `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | `slice-071` §6 · „Träger: Zeile `wave-004-kern` der Roadmap“; `roadmap.md` · Zeile `wave-004-kern` | ja — `git grep -n RoleAssignmentChanged -- docs/plan` | Träger genannt, am Ort nicht vorhanden |
| V-2 | MEDIUM | §1 „Löst CO-008 R-31 und den Rest von R-14 auf“ sagt mehr zu, als gebaut ist: R-31 nennt zwei Teile, den Weg über `OutboxStore.append` (behoben) und „das Ereignis legt keine Instanz an“ (bleibt, §3 „Benannt statt gebaut“). Die Zeile R-31 trägt weiter den Slice als Träger. | `slice-071` §3 · „Benannt statt gebaut“; `CO-008` R-31 | `slice-071` §1 · „Löst CO-008 R-31 und den Rest von R-14 (Hüllform nach `SPEC-465` Nr. 1 und 2) auf“; `CO-008` · Zeile R-31 | nein — Dokument-Befund | Zusage im Ziel über dem Gebauten |
| V-3 | MEDIUM | `schemaVersion` von `ObjectChanged.v2` (`SPEC-465` Nr. 1) fehlt in der Nachricht, und `validTo?` des Ereignisses hat keinen Schreiber; beides steht unter „Benannt statt gebaut“ ohne Träger. Weder `wave-003-persistenz` noch `slice-145` noch die Roadmap tragen einen Halbsatz dazu (`slice-145` bildet die Versionskennung des Snapshots, nennt das Ereignis nicht). `validFrom?`/`validTo?` in der Zeile `wave-004-kern` meint `ASSIGN_ROLE` des Prozessschritts, nicht das Ereignisfeld. | `SPEC-465` Nr. 1 und 4 · `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (Ausschluss mit Träger) | `slice-071` §3 · „`schemaVersion` in `ObjectChanged.v2` … `SchemaSnapshot` trägt keine Version“ | ja — `git grep -n schemaVersion -- docs/plan/planning` | Abweichung von der Spezifikation benannt, ohne Träger |
| V-4 | LOW | Die Lesart von `change` aus `payload` in `EventTrigger` hat keinen Fall unter Mutation (M17): `change` fest auf `UPDATED` lässt `make test` grün; der Fall der Auslösung nach `change` prüft kein Ereignis, dessen `change` von `UPDATED` abweicht. | `AGENTS.md` §3.7 · `BEO-ALL/tragende-stelle-ohne-fall` | `EventTrigger.kt` · `OBJECT_CHANGED -> trigger(payload["typeId"] as String, payload["change"] as String, entry.aggregateId)` | ja — Mutation, `make test` | Lesart eines Feldes ohne Fall unter Mutation |
| V-5 | LOW | Die Mutationen M13 (Reihenfolge `append` vor `schedule`, Review F-6) und M14 (`subjectId ?: return`) überleben; F-6, F-5 (`typeId` `identity` gegen `SPEC-462` Nr. 2 a)) und F-8 (ungetypte Ausnahmen) haben in §6 keinen Ausgang, und die beiden Risiken mit „bei Closure“ tragen bis dahin keinen der drei Ausgänge. F-6 ist laut Nacharbeit „nicht billig testbar“ (`RecalculationScheduler`), das steht nirgends im Plan. | `slice-071` §2 · „Jedes Risiko aus §6 trägt einen Ausgang“ | `slice-071` §6 · „**Ausgang:** bei Closure“ | nein — Dokument-Befund | Überlebende Mutation ohne Ausgang in §6 |
| V-6 | LOW | Der Beleg der drei Durchstiche und von `make gates` (Exit 0 auf `bab31563`) liegt allein als Meldung des Bauers vor, nicht als Datei im Repo, und wurde hier nicht gefahren. Der Belegstand gilt: `bab31563` liegt auf `main`, und seither ändert keine Nicht-Markdown-Datei (`git diff --name-only bab31563 HEAD`). Bestätigt sind damit nur die hier gefahrenen Sensoren. | `AGENTS.md` §6 · „Ein Beleg mit Commit …“ · [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Meldung des Bauers; `ProzessTest.kt` unter `referenzanwendung/src/durchstich` | ja — `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, `make gates` auf einem freien Docker-Host | Beleg ohne Datei, von der Verifikation nicht gefahren |
| V-7 | INFO | `trigger_occurred_at` kommt aus dem Feld `occurredAt` der Zeile (unverkürzt), der Umschlag trägt Millisekunden: kein Fehler und keine Lücke der Spezifikation. `SPEC-005` Nr. 6 a), `SPEC-462` Nr. 6 und `SPEC-465` führen den Wert der Zeile als maßgeblich, „nie eine Angabe der Nachricht“; M7 färbt `ProcessKernelTest` rot. | `SPEC-005` Nr. 6 a) · `SPEC-462` Nr. 6 | `EventTrigger.kt` · `entry.eventId, entry.type, typeId, change, subjectId, entry.occurredAt,` | ja — M7 | — |
| V-8 | INFO | Die Regel „Anhängen an `OutboxStore` allein über `EventWriter`“ (`SPEC-440` Nr. 6 h)) hält kein Wächter; `make architecture-check` und `make solid-check` kennen sie nicht. Heute stimmt der Baum (`git grep`), die DoD sagt keinen Wächter zu. | `SPEC-440` Nr. 6 h) | `OutboxEventWriter.kt` · `outbox.append(tx, tenantId, entry)` | nein | Regel ohne maschinelle Durchsetzung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD Zeile 1: Deklaration und Umsetzung des `EventWriter`, Aufrufer des `OutboxStore` | geprüft, ohne Befund |
| Hüllform von `RoleAssignmentChanged.v1` und `ObjectChanged.v2` gegen `SPEC-465` Nr. 1, 2, 4: Felder, `aggregateVersion` ab 1, `occurredAt` nach `SPEC-268`, kein `null`, `tenantId` und `occurredAt` allein im Umschlag | geprüft, ohne Befund außer V-3 |
| `validTo?` fehlt ohne Gültigkeit regelkonform (optionales Feld fehlt, kein `null`) | geprüft, ohne Befund außer dem Träger in V-3 |
| Reihenfolge `append` vor `start`, gleiche Transaktion, Fehlerpfade (M9, M10) | geprüft, ohne Befund |
| Nacharbeit F-1, F-3, F-4, F-7 des Reviews | geprüft, behoben und unter Mutation rot (M8, M9, M7); keine Zeile über 120 Zeichen in `src/main` unter `blf/` und `iam/` |
| Suppression (`@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`) im Diff | geprüft, ohne Befund |
| `stempel/`: Änderungen allein in den Lauf-Commits (`02ae020c`, `bab31563`); `make stempel-check` grün | geprüft, ohne Befund |
| Decken-Regel: Der Slice ändert weder `spec/` noch das Lastenheft; Kommentare und KDoc der geänderten `src/main`-Dateien nach `AGENTS.md` §3.7 gelesen | geprüft, ohne Befund |
| Belegstand: `bab31563` Vorfahr von `main`, keine Nicht-Markdown-Datei seither | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Träger genannt, am Ort nicht vorhanden · Zusage im Ziel über dem Gebauten ·
Abweichung von der Spezifikation benannt, ohne Träger · Lesart eines Feldes ohne Fall unter Mutation ·
Überlebende Mutation ohne Ausgang in §6 · Beleg ohne Datei, von der Verifikation nicht gefahren ·
Regel ohne maschinelle Durchsetzung

## Verdikt

**Merge-blockierend:** ja für die Closure — V-1 bis V-3 sind Dokument-Befunde an Plan, Roadmap und `CO-008`, nicht am
Code. Der Code erfüllt DoD 1 bis 3 in den gefahrenen Sensoren; kein HIGH. Closure erst nach: Träger in der Roadmap
(V-1, V-3), §1 und `CO-008` R-31 auf das Gebaute (V-2), Ausgang je Risiko in §6 (V-5) und einem Lauf der drei
Durchstiche und von `make gates` auf einem Docker-Host (V-6).

**Übergabe:** Dieser Bericht geht an den Planner. V-1 und V-3 sind Planner-Sache (Roadmap, Welle); V-2 und V-5 an den
Implementer (§1, §6, `CO-008`); V-4 an den Implementer (Fall mit `CREATED` und Definition mit `change`). Dieser Report
ist ein Lauf-Beleg und ersetzt kein Review.
