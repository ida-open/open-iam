# Review-Report: ADR-0098 Spezifikationsnachzug — 2026-12-09

**Review-Art:** Unabhängige Prüfung des Spezifikationsdiffs gegen die angenommene Entscheidung und die Portverträge.

**Gegenstand:** `58dbc2609..32d51306f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10
**Modell:** GPT-6 · **Datum:** 2026-12-09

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

- [Angenommene Entscheidung](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
  [Vorgängerentscheidung](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md).
- [Dritte Nachschau](2026-12-09-adr-0098-plan-r3.md) und [vierte Nachschau](2026-12-09-adr-0098-plan-r4.md).
- `slice-295` vor `slice-057`, `AGENTS.md` §3 und `ARC-004`, `ARC-087`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Einer aktiven Altinstanz kann die Trigger-Version fehlen. Das obligatorische Fehler-Audit verlangt diese Versionsnummer. | [ADR-0098 Nr. 7](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) · `stepId, eventObjectVersion, lockedObjectVersion` | Nein, statischer Widerspruch | Fehlerweg ohne darstellbaren Zustand |
| F-2 | HIGH | Der unbedingte Prozessindex lässt die gewöhnliche Instanz und die Folgeinstanz mit gleicher Triggerkennung nicht zugleich zu. | [ADR-0098 Nr. 6](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-446](../../spec/specification.md#spec-446--datensätze-und-recordstore) · `eindeutig (definition_id, trigger_event_id)` | Ja, später `make durchstich` | Speichervertrag widerspricht fachlicher Eindeutigkeit |
| F-3 | MEDIUM | Ein tatsächlich ausgeführtes `otherwise` kann auf einer noch nicht ausgeführten Regel beruhen. Der Feldbeleg kann diesen Weg ohne `decisionId` nicht darstellen. | [ADR-0098 Nr. 1–2](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) · `branches[] { stepId, decisionId, targetStepId }` | Ja, später `make durchstich` | Herkunftsbeleg ohne darstellbaren Randfall |
| F-4 | HIGH | Bei abweichendem Weg ohne betroffene neue Identität verlangt c) die Wahl N. Derselbe N-Zweig kann nach e) gesperrt sein, obwohl die Kandidaten weiter abweichen. | [ADR-0098 Nr. 3 und 6](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) · `Bei einer Abweichung wirkt N` | Ja, später `make durchstich` | Wahlregel ohne Vorrang der Sperre |
| F-5 | HIGH | Die Zuweisungsschranke kann bei vorhandener RULE-Zuweisung in e) ohne Wirkung zurückkehren. Die Reihenfolge a)–j) führt erst danach zur Prüfung, die h) für Prozessbefehle vor e) fordert. | [ADR-0098 Nr. 5](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-309](../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) · `in dieser Reihenfolge` | Ja, später `make durchstich` | Erfolgspfad umgeht vorgeschriebene Prüfung |
| F-6 | HIGH | Der Auswertungsport bekommt weder den Ereignisstand mit den gewählten Eigenpositionen noch liefert er die tatsächlich gelesenen Positionen. Der Prozesskern darf die Engine nicht direkt umgehen. | [ADR-0098 Nr. 1–2](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-457](../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) · `evaluate(tx, tenantId, step: StepRef, subjectId: UUID?` | Nein, Portform enthält die Information nicht | Handlung ohne Port |
| F-7 | HIGH | Nach Bereinigung der Outbox fehlt die Korrelationskennung des neuen Triggers. Bei abweichender Elternkennung kann eine Folgeinstanz die falschen Warteereignisse erhalten. | [ADR-0098 Nr. 1 und 6](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) · `objectEvent? { eventId, occurredAt }` | Ja, später `make durchstich` | Herkunft trägt keinen vollständigen Ereignisbezug |
| F-8 | MEDIUM | Der abschließende Datensatzkatalog ordnet die Historie allein dem `ObjectStore` zu. Die neue Versionsherkunft hat dort keinen Eintrag für ihren eigenen Port. | [ADR-0098 Folgepflicht](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-446](../../spec/specification.md#spec-446--datensätze-und-recordstore) · `geht über genau einen Port` | Nein, statische Differenz | Geschlossene Portzuordnung unvollständig |
| F-9 | MEDIUM | Ein Trace nennt eine Eigenversion auch bei Übernahme nur einzelner Felder. Derselbe Trace kann dann unterschiedliche tatsächliche O-Eingaben bezeichnen. | [ADR-0098 Nr. 8](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-456](../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) · `ownVersions die tatsächlich für diese Auswertung überlagerten Eigenversionen` | Ja, später `make durchstich` | Trace verliert Herkunftsposition |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/` · Annahme der Entscheidung | Geprüft, ohne Befund. Angenommene Fassungen bleiben auf dem Stand des Prüfeingangs unverändert. |
| `docs/plan/planning/` · Anschluss und Start | Geprüft, ohne Befund im Schnitt zwischen Persistenz vor dem Prozesspfad und den ausführenden Prozessproben. |
| `spec/` · Compiler | Geprüft, ohne Befund bei der Erreichbarkeit von `CREATE_OBJECT` über Zielschritt, verschachtelte Branches sowie explizite und implizite Fortsetzung. |
| `spec/` · Replay und Hash | Geprüft, ohne Befund bei der Bestandskennung `<instanceId>:<stepId>:0`, der Behandlung eines zurückgenommenen Wegwechsels und dem Auslassen neuer Felder bei bestehenden Audit-Ereignissen. |
| `spec/` · Lücke und Lesefehler | Geprüft, ohne Befund bei der getrennten Behandlung von Lesestörung, regulärer Löschung und dauerhaft unbelegter Herkunft. Die Audit-Feldform ist F-1. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 6 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlerweg ohne darstellbaren Zustand · Speichervertrag widerspricht fachlicher
Eindeutigkeit · Herkunftsbeleg ohne darstellbaren Randfall · Wahlregel ohne Vorrang der Sperre ·
Erfolgspfad umgeht vorgeschriebene Prüfung · Handlung ohne Port · Herkunft trägt keinen vollständigen Ereignisbezug ·
Geschlossene Portzuordnung unvollständig · Trace verliert Herkunftsposition.

## Verdikt

**Merge-blockierend:** ja. Die Funde betreffen den ausführbaren Vertrag, den Bestandsfehler und die Folgeanlage.
Die angenommene Entscheidung ist der Maßstab für die Reconciliation.

**Übergabe:** Statischer Diff- und Vertragsreview. Der Rollenwechsel zur Nachschau erfolgt auf einem neuen Stand.
