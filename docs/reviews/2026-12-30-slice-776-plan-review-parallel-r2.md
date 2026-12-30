# Review-Report: slice-776 — Nachschau zum parallelen Start — 2026-12-30

**Review-Art:** Plan, gezielte Nachschau zu F-1 bis F-5 aus dem
[ersten Planreview zum Parallelstart](2026-12-30-slice-776-plan-review-parallel.md).

**Gegenstand:** Kopf und §3 von slice-776. Grundlage ist `main` bei `631cce261`.
SHA-256 des vorab geprüften Korrekturdeltas `413607c859476c53d86c6e6b5802f0d28d51e51a8657020be25949d97579f423`.
SHA-256 des vollständigen Diffs `cc7836e5c80b4a7cc3cfadc0ca086008352c18d2da00c9397425aa9e589075d1`.
Das Delta auf dem Erstentwurf und der vollständige Diff in einer zweiten Kopie aus `git archive`
ergeben unter `docs/plan/planning/` denselben Stand.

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

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
  ARC-087, ARC-090, THR-051 und SEC-57.
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) Nr. 5 und `AGENTS.md` §§3, 4 und 6.
- SPEC-401 Nr. 3 d), SPEC-128, SPEC-279 Nr. 1, SPEC-300 Nr. 2 e), SPEC-336 Nr. 1, SPEC-357 Nr. 2,
  SPEC-484, SPEC-486 Nr. 1 und 3 und SPEC-531 Nr. 3. Abgleich zu `changedBy`, `runDue`, `admittedWhen`,
  `IssuerRejectionPort`, `ReidentificationPort` und `PseudonymizationRunPort`.

---

## Findings

Keine neuen Befunde im Korrekturdelta.

| Befund aus dem Erstbericht | Ausgang | Nachschau |
|---|---|---|
| F-1 MEDIUM | erledigt | A1 beobachtet bei beiden Geltungsräumen den ersten Zugriff auf die Liste vor und nach der Initialisierung. Die Mutation zieht allein die Kopie vor. Die Gegenprobe außerhalb des Kontexts belegt den Mitschnitt. |
| F-2 MEDIUM | erledigt | G1a kreuzt eigene und fremde Arbeit mit erlaubtem und falschem Geltungsraum je Umsetzung. G1b prüft die Bereitschaft einschließlich beider Hüllen in `Abschalten.kt` und die fehlende Installationskennung bei `IssuerRejections`. |
| F-3 MEDIUM | erledigt | G1c prüft die Warnung unabhängig von der Meldung der Abweisung. Das gilt bei gültigen und ungültigen Bindungen mit allen drei Formen der Angabe. Auslassung, Doppelmeldung und Ausgabe des Werts haben eigene Gegenproben. |
| F-4 MEDIUM | erledigt | A4 trennt gleichzeitig laufende Kontexte und ihre Kinder. Beim Ende eines inneren Aufrufs muss die äußere Sperre bei Rückkehr und bei Ausnahme erhalten bleiben. Die Gegenproben erfassen eine gemeinsame Marke und eine verspätete Freigabe. |
| F-5 MEDIUM | erledigt | G1d erfasst `request`, `decide`, `execute`, `resume` und `record`. Die Dateiliste schließt die Transaktionsführung und die Unit-Fälle in `open-iam-provisioning` ein. Die Leseprobe gilt auch für `attributeIds`. G3 schützt die Lesewege. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Geprüft, ohne Befund. Alle Änderungen betreffen den Kopf und §3. Die neuen Fälle an weiteren Ports bleiben in B, die Startbedingungen bleiben erhalten. |
| `spec/` und `docs/plan/adr/` | Geprüft, ohne Befund. Der Vorrang der Initialisierung, die Warnung ohne Eingabewert und das Ende des einzelnen Kontexts stimmen mit den Gegenfällen überein. |
| `blf/core/blf-catalog/` und `blf/domain/blf-model/` | Geprüft, ohne Befund. Die zusätzlichen Proben in A sind am selben Port mit eigenen Testhilfen möglich. |
| `blf/core/blf-security/` | Geprüft, ohne Befund. Die Fälle treffen die Warnung in `applyLocked`, den Eintritt in `GrantTransactions.run`, den Schreibweg von `resume` und die Zählererfassung. |
| `blf/core/blf-engine/`, `blf/core/blf-process/` und `iam/application/open-iam-provisioning/` | Geprüft, ohne Befund. Die Aufrufe mit unzulässiger Arbeit und falschem Geltungsraum sind an den benannten Umsetzungen möglich. |
| `referenzanwendung/` | Geprüft, ohne Befund. Die beiden Hüllen von `admittedWhen` prüfen die Initialisierung vor der Weitergabe. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. Alle fünf Befunde des Erstberichts sind erledigt.

**Übergabe:** Vor dem Anspruch für A steht der erneute Abgleich nach §4 an. B bleibt bis zur Übergabe gesperrt.
Statische Nachschau ohne Test-, Mutations- oder Gate-Lauf. Die Verifikation bleibt getrennt.
