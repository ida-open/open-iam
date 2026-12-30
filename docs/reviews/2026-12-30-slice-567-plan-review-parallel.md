# Review-Report: slice-567 — paralleler Start — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen und laufende Arbeiten der Welle 4.

**Gegenstand:** slice-567, wave-004-kern, Drift-Log und Übergaben von slice-799 und slice-791.
Geprüft in einer eigenen Wegwerfkopie von `main` bei `c329ab525` mit dem eingefrorenen Diff.
Sein `git hash-object` ist `305f1c2018789a021783bdc304acde1e69c67357`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-30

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

- [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und
  [ARC-008](../../spec/architecture.md#arc-008). Abgrenzung gegen slice-813.
- SPEC-486 Nr. 1 und 5, SPEC-531 Nr. 1 und 5, SPEC-004 j), SPEC-454 Nr. 7, SPEC-428 Nr. 7,
  SPEC-241 Nr. 2 a), SPEC-382 Nr. 1 b), SPEC-283 Nr. 7, SPEC-128, SPEC-455, SPEC-992, SPEC-993,
  SPEC-1011, SPEC-1012 und SPEC-542 Anm. 10. Gesucht wurden `java.lang.Error`, `VirtualMachineError`,
  `Replikat`, `onFatal`, `Runtime.halt`, `work.tenant.failed`, `work.halted`, `TenantRun` und `runDue(`.
- [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/commands/implement-slice.md` Nr. 12 und 13,
  `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.
  Planreview zu slice-567 und Review zu SPEC-486 vom 25.12.2026, Berichte zu slice-739, slice-745,
  slice-777 und slice-784. Übergaben aus slice-735, slice-739, slice-745 und slice-775.
- §§3 und 4 der laufenden Pläne auf dem Hauptzweig und den Zweigen von 562, 699, 572 und 799.
  Pfadabgleich mit `git diff --name-only main...<zweig>` und `git status --short --untracked-files=all`
  einschließlich der Prüfbäume `probe-699-r3active` und `probe-699-r3mirror`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | W13 verlangt bei jeder Arbeit mit `TenantRun` den Zähler `blf.work.tenant.failed`. Damit fällt die korrekte Meldung von `OrderProcessor` für `PROVISIONING_ORDER` über `iam.work.tenant.failed` durch und die falsche Zuordnung zum Kern besteht. | SPEC-531 Nr. 1, SPEC-1012 | slice-567 §3 W13 · „je Arbeit mit `TenantRun` einmal“ | ja, `make test` mit W13 am IAM-Port | Falsches Orakel für IAM |
| F-2 | MEDIUM | W10 erfasst allein die Basiskomposition, doch auch `BlfModelComposition.worker()` baut in der Referenzanwendung einen `RecalculationWorker`. Dort kann bei einem VM-Fehler der Worker ohne JVM-Abbruch enden und W10 bleibt grün. | SPEC-283 Nr. 7 b), SPEC-486 Nr. 5 a) | slice-567 §3 W10 · „Basiskomposition: Rückruf an jedem Worker“ | nein, dieser Anschluss fehlt im Fall | Fall ohne Träger |
| F-3 | MEDIUM | Die Basiskomposition kann im selben Replikat erneut einen Worker für dieselbe Arbeit erzeugen. Liegt der Stopp allein im Worker, nimmt eine zweite Instanz die Arbeit ohne Neustart wieder auf, auch wenn W3 und W6 am ersten Worker grün bleiben. | SPEC-486 Nr. 5 c), ARC-008 | slice-567 §3 Satztabelle · „der Zustand liegt allein im Worker“ | nein, W6 prüft Fäden eines Workers | Zu enger Geltungsbereich der Sperre |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Start von A geprüft, ohne Befund. 280, 735, 739, 745, 775, 777, 784, 785 und 788 liegen in `done/`. Die Welle und das Drift-Log trennen A und B. Die Pfade in A sind frei. 699 hat den Startabgleich vollzogen. Die zwei späteren Nennungen in 799 geben keinen Pfad frei. |
| `spec/` und `docs/plan/adr/` | Verträge für A geprüft, ohne Befund. Ein gewöhnlicher Fehler beendet die Arbeit im betroffenen Mandanten. Der erste solche Fehler hat am Ende Vorrang vor den gewöhnlichen Ausnahmen. Fehler des Aufrufs und Abbruch bleiben sofortige Ausgänge. |
| `blf/domain/blf-model/` und `blf/testing/blf-model-tests/` | geprüft, ohne Befund. Die Unterscheidung ist in `all` möglich. `one` und M8 bleiben erhalten. W13a bis W13c ergänzen M16 und M18. W13c berücksichtigt den Fadenabbruch nach einem früheren Fehler. |
| `blf/core/blf-security/` und `blf/testing/blf-testing/` | geprüft, ohne Befund. B17 und B18 am Lauf aus 739 bleiben erhalten. W2, W3 und W13 erfassen die Übergabe aus `PseudonymKeyWork.allTenants`, Lauf und Abgleich. Der Worker des Ausstellers aus 745 ist für W3 erfasst. |
| `blf/core/blf-engine/` und `blf/core/blf-process/` | Pfadfolge geprüft, ohne Befund. Die Änderungen nach 562 und 699 setzen die Übergabe voraus. W4, W5 und W14 mit ihren Mutationen liegen vor der Wiederaufnahme. W15 bleibt geschuldet. An `RecalculationRunner.kt` übernimmt der zweite Lauf den integrierten Stand des ersten. |
| `iam/application/open-iam-provisioning/` | Abgrenzung von W8 geprüft, ohne Befund. Der Aufrufer steuert den Worker über `runOnce`. Für den Zähler in W13 gilt F-1. |
| `referenzanwendung/` und `docs/user/` | Belegung der Basiskomposition geprüft, ohne Befund. Die Betriebsanleitung und `Hintergrundarbeit.kt` enthalten denselben Beispielsatz zum Weiterlauf. Die Geltung von Rückruf und Stopp behandeln F-2 und F-3. |
| `harness/`, `tools/repo/` und `stempel/` | geprüft, ohne Befund. Auf den gemeinsamen Sensorpfaden beschränkt sich A im Fall-Commit auf die eigenen Angaben zu `make test`. Gemeinsame Nachweise, Komposition und Konstruktorformen bleiben bis zur Übergabe gesperrt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Falsches Orakel für IAM · Fall ohne Träger · Zu enger Geltungsbereich der Sperre

## Verdikt

**Merge-blockierend:** ja, F-1 bis F-3 betreffen B. Die Arbeiten in A sind technisch trennbar.
Vor dem Anspruch verlangt §4 ein unabhängiges Planreview ohne blockierenden Befund.

**Übergabe:** Zurück an die Planung und zur gezielten Nachschau. Nach Freigabe und erneutem
Pfadabgleich ist nur §3 A im eigenen Zweig und Arbeitsbaum zulässig. Die Übergabe der Worker folgt
562 und 699, die der Komposition und gemeinsamen Nachweise folgt 572 und 799.

**Grenze:** Der Bericht beurteilt den Plan, die vorhandenen Verträge und die Pfadbelegung.
Bau, Mutationsproben, Gates und unabhängige Verifikation der Lieferung stehen aus.
