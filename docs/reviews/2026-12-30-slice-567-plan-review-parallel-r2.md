# Review-Report: slice-567 — Nachschau zum parallelen Start — 2026-12-30

**Review-Art:** Gezielte Nachschau zum Plan, F-1 bis F-3 aus dem Erstbericht.

**Gegenstand:** slice-567, wave-004-kern, Drift-Log und Übergaben mit slice-799 und slice-791.
In der Wegwerfkopie von `main` bei `c329ab525` liegt die Korrektur auf dem geprüften Erstentwurf.
Die Dateikennungen aller fünf Dateien stimmen mit dem Gesamtdiff überein.

| Geprüfter Stand | SHA-256 |
|---|---|
| Korrektur | `93ada60366014fdba299d68fca9caf5f786eafe2d36c59dfc86c3f50daaf17c5` |
| Gesamtdiff | `ac72ec6c0abc3903fe5df68b40bec911b1d0ad69679718e55ee581c34f6724a1` |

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
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [ARC-008](../../spec/architecture.md#arc-008), SPEC-486 Nr. 1 und 5, SPEC-531 Nr. 1 und 5,
  SPEC-1011 und SPEC-1012, SPEC-992 und SPEC-993, SPEC-455 Nr. 2, SPEC-283 Nr. 7 und SPEC-542 Anm. 10.
- `AGENTS.md` §§3 bis 6,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Planreview zum Parallelstart von slice-567 vom 30.12.2026. Abgleich der Bereitstellung von Workern
  und Meldungen über `worker()`, `processWorker`, `issuerRejectionWorker`, `pseudonymizationWorker`,
  `provisioningWorker`, `TenantRun`, `work.tenant.failed`, `work.halted`, `onFatal` und `Replikat`.

---

## Findings

Keine offenen Befunde.

| Erstbericht | Ausgang der Nachschau |
|---|---|
| F-1 | Erledigt. W13 prüft den IAM-Zähler bei `PROVISIONING_ORDER` und den Kernzähler bei den übrigen Arbeiten von `TenantRun`. Nur die gewöhnliche Ausnahme zählt. Vertauschte oder doppelt erhöhte Zähler sind rote Mutationen. Der Bezug auf SPEC-531 Nr. 1 und SPEC-1012 steht auch in der Satztabelle. |
| F-2 | Erledigt. W10 erfasst alle Fabriken der Basiskomposition und `BlfModelComposition.worker()`. Die Probe erwartet je einen Rückruf mit Status 1 und prüft das Entfernen jeder einzelnen Bindung. Die Dateitabelle nennt beide Kompositionen, ihre Tests und das Beispiel. |
| F-3 | Erledigt. W12a prüft in beiden Kompositionen die fortbestehende Sperre für einen vorhandenen und einen neu erzeugten Worker desselben Replikats. W12 trennt die Abmeldung des Momentwerts davon. Die Arbeit bleibt in einem anderen Replikat und nach Neustart möglich. In der Basis ist auch die IAM-Arbeit vor der Übernahme erfasst. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | geprüft, ohne Befund. Lieferpunkte, Satztabelle und Übergaben stimmen überein. Welle und Roadmap stellen beide Kompositionen hinter 572 und 799. Die Nennungen von 567 und 791 im Plan von 799 geben keinen Pfad vorab frei. |
| `spec/` und `docs/plan/adr/` | geprüft, ohne Befund. Geltungsbereich der Zähler, Umfang des Rückrufs und Dauer des Stopps entsprechen den genannten Verträgen. |
| `iam/application/open-iam-provisioning/` und `blf/domain/blf-model/` | geprüft, ohne Befund. Der Zähler aus `OrderProcessor` und die gemeinsame Behandlung in `TenantRun` passen zu W13. |
| `referenzanwendung/` und `docs/user/` | geprüft, ohne Befund. Beide Einstiege und wiederholte Fabrikaufrufe haben Fälle. `Hintergrundarbeit.kt` und der Abdruck in der Anleitung gehören zur selben Übergabe. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-3 sind im Plan erledigt. Nach erneutem Pfadabgleich und
Anspruch auf dem Hauptzweig darf ausschließlich §3 A im eigenen Zweig und Arbeitsbaum starten.

**Übergabe:** Vor dem ersten Code wiederholt der Implementer den Pfadabgleich. Für B gelten die
getrennten Übergaben nach 562 und 699 sowie nach 572 und 799. Die Wiederaufnahme setzt W4, W5 und
W14 mit ihren Mutationen voraus. An `RecalculationRunner.kt` übernimmt der zweite Lauf den
integrierten Stand des ersten. Bei Überschneidung oder Vertragsänderung ruht die betroffene Arbeit.

**Grenze:** Geprüft wurde die Korrektur des Plans. Bau, Mutationsproben, Gates und Verifikation
der Lieferung stehen aus.
