# Review-Report: slice-562 — paralleler Start — 2026-12-30

**Review-Art:** Plan gegen Spezifikation, Entscheidungen und laufende Arbeiten der Welle 4.

**Gegenstand:** Entwurf vom 30.12.2026 auf `56f985663` vor dem Anspruch. Geprüft sind die Änderungen an
slice-562 §§1 bis 4 und 8, wave-004-kern und dem Drift-Log einschließlich der Aufteilung in A bis C.
Die geprüfte Fassung führt „Speichervertrag und Prozesslesung nach der Übergabe von 648 und 316“ und
„Zusammenführung nach der Übergabe von 304“ getrennt.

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

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m), ARC-004 und ARC-086 bis ARC-088.
- SPEC-402 Nr. 2 und 7, SPEC-441 Nr. 4 g) und Nr. 9, SPEC-457 Nr. 5 a), SPEC-994 und SPEC-542 Anm. 10.
  Suchbegriffe waren `StandCauseStore`, `unknownSubjects`, `unknownStands`, `usedVersion`, `positionVersions`,
  `confirmedFrom`, `CAUSES_CONFIRMATION`, `PERS-CT-29` und `CNF-03`.
- Entscheidungen im jeweils geltenden Umfang
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md),
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `v7.0.0` · `regelwerk/modul-05-planning-harness.md`
  §Trigger je Lifecycle-Übergang und WIP-Limit.
- Planreview zu slice-562 vom 25.12.2026, Reviews und Nachschauen zu slice-561 und slice-563.
  Folgearbeiten in slice-583, slice-792 und slice-793 sowie die Zuordnungen zu slice-509, slice-581,
  slice-584, slice-585, slice-586 und slice-587.
- Pläne von slice-648, slice-316 und slice-304 auf dem Hauptzweig und auf den jeweiligen Zweigen.
  Abgleich der Diffs ab gemeinsamem Vorgänger mit dem Hauptzweig und der Arbeitsbäume einschließlich neuer Dateien.

---

## Findings

Keine Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | geprüft, ohne Befund. slice-561 und slice-563 liegen in `done/`. Wellenplan und Drift-Log halten dieselbe Reihenfolge für die Integration wie §4. Keine der beiden Dateien aus A ist in den drei laufenden Arbeiten beansprucht. |
| `docs/plan/planning/open/` | geprüft, ohne Befund. Die drei Lieferpunkte aus §2 decken Bestätigen, Finden und Lesen ab Version aus §1. B1 bis B11 samt Gegenproben bleiben im Auftrag. Port und Freigabe liegen bei slice-792, die Bindung bei slice-793 und die Bestätigung des unbestimmten Werts bei slice-583. |
| `spec/` und `docs/plan/adr/` | geprüft, ohne Befund. B1 und B7 halten die Trennung von Urhebern und unbestimmtem Wert. B8 und B9 erhalten bei älterer verwendeter Version das zusätzliche `unknown`, einschließlich der Ersatzmenge von `$id`. |
| `blf/testing/blf-testing/` | geprüft, ohne Befund. `baseCases` richtet den Bestand ein und ruft die Fälle für Kanten, Zuweisung, Verknüpfung, Angebot und Schutz auf. Die vorhandenen Mengenerwartungen verlangen den bekannten Schreiber an der Position und `unknown` an `Offers`. Die Sollmengen bleiben im Vertrag. |
| `blf/adapters/driven/blf-persistence-postgresql/` | geprüft, ohne Befund. `PersistenzVertragsfaelleTest` und `MemoryContracts` nutzen denselben Vertrag. A erhält den Teilvermerk. B übernimmt die DDL-Fixtures mit Archivschema nach slice-316 und prüft das Upgrade einschließlich Wiederholung in B11. |
| `blf/core/blf-engine/` | geprüft, ohne Befund. Der Zweig von slice-648 nennt und ändert `ProcessStepEvaluation.kt` für Z8. Die Änderung steht ebenfalls im Diff von slice-316. B bindet die Versionslesung in beiden Zwischenspeichern und bei Abbruch mit `OpenConditionReads` erst nach beiden Übergaben. |
| `referenzanwendung/` | geprüft, ohne Befund. B übernimmt `ProzessUrheberFixture.kt` und `ProvisioningModuleStartTest.kt`. Die Kompositionsdateien von slice-304 sind bis C gesperrt. Dessen Dateiliste enthält keinen zwingenden direkten Aufruf von `StandCauseStore.read`. |
| `tools/repo/`, `harness/` und `stempel/` | geprüft, ohne Befund. B führt eigene Deskriptoren und Sensorangaben je Fall-Commit. C gleicht Aufrufer, Laufzeitfälle, beide JDKs, Vertragsberichte, DDL, Matrix und Stempel auf dem übernommenen Stand ab. §2 erhält Integrationspflicht, E2E-Folge mit Laufbelegen und `make gates`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Nach erneutem Pfadabgleich und Anspruch auf dem Hauptzweig darf A im eigenen
Zweig und Arbeitsbaum starten. Die Ausnahme für Z8 gilt allein für diesen begrenzten Start.

**Übergabe:** Vor dem ersten Code bleibt der Ist-Abgleich nach `.claude/commands/implement-slice.md` Nr. 12
und 13 beim Implementer. Für B gelten die dokumentierte Übergabe von slice-648 und slice-316 nach Integration
und der erneute Abgleich aller betroffenen Pfade. Gemeinsame Änderungen mit slice-304 und der vollständige
Nachweis folgen in C nach dessen Übergabe. Die Integration auf dem Hauptzweig folgt 648 → 316 → 304 → 562.

**Grenze:** Geprüft sind Plan und Pfadbelegung. Die Mutationen, Vertragsläufe, Gates und die unabhängige
Verifikation der Lieferung stehen aus.
