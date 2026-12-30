# Review-Report: slice-568 — Teilstart A — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen, Bestand und laufende Arbeiten der Welle 4.

**Gegenstand:** slice-568, §4 von slice-699 und slice-799, wave-004-kern und Drift-Log.
Eigene Wegwerfkopie aus `git archive` von `main` bei `dd7a404b7`, Entwurf mit `git apply` übernommen.
SHA-256 des Diffs `43f7fb9fab749852f5e7b1fe3561de08783689a18d7bf194753bdc592f42a650`.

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

- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
  ARC-003, ARC-085, ARC-088.
  Schnitt an der Antwort des Guards und am Auftrag. Die Vertrauensgrenzen bleiben unverändert.
- SPEC-388 Nr. 1 a), SPEC-386 Nr. 5 und Nr. 9 a) (2) und (3) sowie b), SPEC-382 Nr. 7,
  SPEC-004 b), d), h) und j), SPEC-123, POL-E2E-009 und POL-E2E-061 (h).
  Suche nach diesen Kennungen und nach `RightsChangeGuard`, `Reject`, `unbekannte Antwort`,
  `POLICY_UNAVAILABLE`, `ACCESS_DENIED`, `RecalculationJob`, `attempts`, `lastCode`,
  `contributions` und `blf.recalculation.deferred`.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md).
  Abgegrenzt gegen die Arbeiten zu slice-074, slice-625, slice-627, slice-628, slice-642,
  slice-774 und slice-792. Planreview zu slice-568 und slice-569, Übergabe, Review und Nachschau
  zu slice-789 und die Planreviews zum Parallelstart von slice-567, slice-776 und slice-791.
- `AGENTS.md` §§3, 4 und 6, `harness/README.md`, `.claude/commands/implement-slice.md` §Plan vor Code.
  §§3 und 4 der laufenden Pläne zu slice-562, slice-567, slice-572, slice-699, slice-776,
  slice-791, slice-799 und slice-816, einschließlich der abweichenden Zweigstände.
  Abgleich der betroffenen Pfade über `git worktree list`, `git diff --name-only main...HEAD`
  und `git status --porcelain --untracked-files=all` je Arbeitsbaum einschließlich des Prüfbaums von 816.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der bestehende `PortableRecalculationBlock` trägt `inputs`, `jobs` und `causes`. Die Beiträge je Stelle aus der Spezifikation entstehen erst mit slice-625, und bei der leeren Vorgabe für `jobs` in `seedBlock` bleibt selbst ein Verlust aller bisher beitragenden Aufträge beim Vergleich des ganzen Vermerks unentdeckt. | SPEC-386 Nr. 9 a), [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) Nr. 2, slice-625 §1 | slice-568 §3 A, RC-2b · „einschließlich Version, Beiträgen und Urhebern“ | nein, der Entwurf verlangt keinen vorhandenen Eintrag in `jobs` | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/open/` | Abseits F-1 geprüft, ohne Befund. §2 trennt den Nachweis RC-2 in A vom Abgleich der Befehle in B. Die Zählung und das Log liegen bei W7 von slice-642, das Feld `lastCode` bei slice-774. |
| `docs/plan/planning/in-progress/` | Geprüft, ohne Befund. Der neue Testpfad ist frei. §4 der Entwürfe von 699 und 799 lässt genau die späteren Nennungen der Prozessbefehle und Objektkomponente zu. Beim Abgleich gilt die Voraussetzung, beide Klarstellungen vor dem Anspruch auf `main` zu übernehmen. |
| `docs/plan/planning/` | Geprüft, ohne Befund. Die Welle und das Drift-Log binden B an 562, 699, 572, 799, 567, 791 und 776. Die späteren Änderungen am Läufer bleiben bei 567, 791 und 776. 569 folgt erst nach dem Abschluss von 568. |
| `spec/` und `docs/plan/adr/` | Abseits F-1 geprüft, ohne Befund. Der unbekannte Code führt auch mit gemeldeter Auswertung zur Wiederholung ohne gezählten Versuch. Bei der Neuberechnung entfällt die fachliche Wirkung. |
| `blf/ports/blf-api/` und `blf/core/blf-engine/` | Geprüft, ohne Befund. `Reject.reason()` bildet den Code ab, `RecalculationRightCheck.Run.passes` wirft ihn, `RecalculationRunner.recordFailure` nimmt die Erhöhung zurück. `RecalculationRightCheckTest` führt `ACCESS_DENIED` direkt an `decide()` ohne Vermerk. |
| `blf/testing/blf-testing/` | Abseits F-1 geprüft, ohne Befund. `RecalculationBlockJobsTest` und `RecalculationRunnerClaimTest` führen den bekannten Ausfall. Der fremde Code bei abgelaufener letzter Lease kommt aus der Vorbereitung. Die Verbindung von fremder Guard-Antwort und gespeichertem Auftrag fehlt tatsächlich. `calculate` setzt den Auftrag erneut fällig, daher ist die Lesung vor dem Folgeaufruf entscheidend. In 562 bleibt `position()` mit zusätzlichem internem Argument `null` aufrufbar. |
| `iam/application/open-iam-access/` und `blf/core/blf-process/` | Geprüft, ohne Befund für A. `AssignmentGateTest` erfasst die unbekannte Antwort mit gemeldeter Auswertung, `StepFailure` wertet den Code einer Befehlsabweisung für die Wiederholung aus. Der vollständige Nachweis je Eingang bleibt in B. |
| `harness/` | Geprüft, ohne Befund. Der Fall-Commit ergänzt ausschließlich die eigenen Angaben zu `make test`. Gemeinsame Sensorfassung, Matrix und Stempel folgen in B. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft den geplanten Nachweis in A und blockiert den Anspruch.

**Übergabe:** Zurück an die Planung. Die Nachschau prüft F-1 am korrigierten Entwurf.
Der erneute Pfadabgleich vor dem Anspruch und vor dem ersten Code bleibt bestehen.
Die Klasse geht an die Closure §7. Reines Planreview ohne Testlauf oder Verifikation.
