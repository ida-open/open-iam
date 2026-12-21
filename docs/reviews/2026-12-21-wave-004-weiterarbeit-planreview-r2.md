# Review-Report: wave-004-kern, Rückführung und slice-289 — 2026-12-21

**Review-Art:** Plan-Review.

**Gegenstand:** `545-564-rueckfuehrung-und-289-vorschlag-r2.patch` auf `3fa8b1deb`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- slice-545 und slice-564 §§4–6, ihre unabhängigen Verifikationen und die Beurteilungen der Abnahmemachbarkeit.
- slice-289 §§1–5, die geschlossenen slice-244, slice-278 und slice-558, wave-004-kern §4.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  SPEC-005, SPEC-041, SPEC-124, SPEC-402, SPEC-440, SPEC-457, SPEC-462, SPEC-463, SPEC-542 Anm. 10.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- AGENTS.md §§3.3, 4 und 6, `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Lifecycle als State Machine
  sowie §Trigger je Lifecycle-Übergang und WIP-Limit, Modul 11 §Bewusstes Brechen für DoD-Testbehauptungen.

---

## Findings

**F-1 · MEDIUM · SPEC-005 Nr. 4 b)–d) · Abnahmeweg einer kritischen Reihenfolgezusage unvollständig.**

Fundstelle im R2-Patch, slice-289 §3, „Die Bindung der Sperren vor Schrittcommit folgt SPEC-005 Nr. 4 b)“ sowie
„Auch Restore ohne die Aktivierung erhält den früheren Istzustand“. Der Abnahmeweg nennt keinen ausdrücklich
beobachtbaren Commit-Ordnungsfall der konkurrierenden zulässigen Aktivierung und Schrittausführung und keine
Fortsetzung nach Restore bis erneuter Aktivierung, ebenso wenig das Ruhen des Gruppenworkers im gesperrten Mandanten.
Verifizierbar: ja, reguläre Prozess-, Wiederanlauf- und PostgreSQL-Aktivierungsfälle auf den vereinbarten Stufen.

**F-2 · LOW · Maintainability · Schreibort dem falschen Lieferstand zugeordnet.**

Fundstelle im R2-Patch, slice-289 §3, „`ParticipantPortsTest.kt`“. Diese Datei besteht allein auf dem
zurückzuführenden Zweig slice-564. Der vorgeschlagene Träger ist auf `3fa8b1deb` noch nicht vorhanden.
Verifizierbar: ja, Bestandsabgleich.

**F-3 · LOW · AGENTS.md §6 · Gemeinsame erzeugte Dateien im Pfad-Abgleich unvollständig.**

Fundstelle im R2-Patch, slice-289 §3 und Wellenplan, „Gemeinsame Schreibpfade“. Das von beiden Arbeiten berührte
DDL-Paar `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/referenzschema/`
(`schema.yaml`, `schema.sql`) fehlt in beiden Listen. Verifizierbar: ja, Abgleich mit den Branch-Diffs.

## Negativbefunde

- **Lifecycle.** Der neue konditionale Trigger geht der tatsächlichen neuen Operatorentscheidung voraus. Der Grund
  wird beim Übergang gesondert nachgetragen. Die DoD, Zuständigkeit für offene Befunde und Belege bleiben erhalten.
  Der spätere Inhaltscommit setzt Verantwortlich auf `—`; die erhaltenen Zweige und Prüfstände bleiben verankert.
- **Startvoraussetzungen.** 244, 278 und 558 sind auf main geschlossen. 558 führt 289 ohne offene Spec-Frage.
  278 verankert 289 als Träger der produktiven Abbruchanforderung. Der Wellenplan erhält die Vorgängerabhängigkeit.
- **Produktiver Prüfgegenstand.** Persistente `CANCEL`-Zustellung durch vorhandenen Dispatcher, `ABORTED`, einmaliges
  Audit je Instanz, Weiterarbeit der gebundenen Nachbarinstanz und atomarer Rollback sind als reguläre
  Beobachtungsziele mit vorhandenen Trägern beschrieben. Die Pfade außer F-2 und F-3 sind plausibel.
- **Stufen.** Die integrierten Stempel sowie E2Es nach Auslöser auf dem zur Integration bestimmten Stand sind
  verbindlich vorgesehen. Ein weiterer E2E-Lauf wird am tatsächlichen Closure-Zeitpunkt entschieden.
- **Abgrenzung.** Welle und Plan erhalten die Folgeverantwortung für die laufende externe Activity in 297.
  Die Rückführung enthält keine Abnahmeabsenkung und verlagert die offenen Befunde von 545/564 nicht.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abnahmeweg einer kritischen Reihenfolgezusage unvollständig ·
Schreibort dem falschen Lieferstand zugeordnet · Gemeinsame erzeugte Dateien im Pfad-Abgleich unvollständig

## Verdikt

Die Rückführungslogik ist tragfähig. Der Plan für 289 ist nach den benannten Präzisierungen zur Abnahme und den
Schreibpfaden grundsätzlich baubar, sobald die tatsächliche Aussetzung, Priorisierung und Schreibübergabe erfolgt
sind und der Abnahmeweg bestätigt ist. F-1 ist vor Anspruch zu beheben. F-2 und F-3 sind formale Planpräzisierungen.
Es wurden keine Repoänderungen, Builds, Tests oder neuen Starts vorgenommen.
