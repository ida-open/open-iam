# Review zur Anrechnung des Embedded-Vorabtests am 31.12.2026

**Review-Art:** Design

**Gegenstand:** Vorschlag zu [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md)
mit Index und Spec-Entwurf auf `aca1cb45b` von main.
SHA-256-Präfixe der geprüften Dateien sind `f5d850735ee3` für die ADR, `9a6d73b97c9b` für den
Index-Patch und `c3e60734bfff` für den Spec-Patch.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI GPT-6 Codex · **Datum:** 2026-12-31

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

- Wunsch nach Vermeidung doppelter Embedded-Läufe vor Review und an der Slice-Closure.
- [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  Parität in der Architektur. Keine geänderte Produktvertrauensgrenze.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) und
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).
- `AGENTS.md` §§3–6, Rollen von Planner und Verifier, Implementer-Workflow Schritt 18.
- Code-Review, Nachschau, Integrations- und Lieferstandsreview zu slice-816, Planreview zu slice-817
  und slice-818 samt Nachschau.

## Findings

Keine Findings am gemeinsamen Entwurf.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/` | Teilablösungen, Status Proposed, Index, Geltungsbereich der Ausnahme und Fitness Function geprüft, ohne Befund. |
| `spec/` | Prüfstufen, Übernahmeverbot, Auslöser, Bericht und Nachweis am selben Stand geprüft, ohne Befund. |
| `.claude/agents/` und `.claude/commands/` | Rollen und beim Übergang anzupassende Pflichten geprüft, ohne Befund. |
| `harness/sensors/` und `tools/repo/` | Erwartete Läufe, Originalbelege und Fehlerausgänge gegen den Entwurf geprüft, ohne Befund. |
| `tools/harness/` und `docs/plan/adr/belege/0241/` | Umfang des Arbeitsbaum-Hashs, Freigabe und flüchtige Isolationswerte geprüft, ohne Befund. |
| `docs/plan/planning/open/` | Abgrenzung zur Berichtszuordnung und zu offenen Szenarionachweisen in slice-817 und slice-818 geprüft, ohne Befund. |

**Abgleich der Festlegungen.** Suchausdrücke in der gesamten Spezifikation waren `SPEC-513`, `SPEC-542`,
`Vorabtest`, `[Ss]tempel.*[Ee]2[Ee]`, `[Ee]2[Ee].*[Ss]tempel`, `e2e-embedded`, `make e2e-report`,
`artifactDigest` und `runId`. Gelesen wurden insbesondere SPEC-513 Anm. 6 Nr. 1, 7 und 8, SPEC-542
Anm. 10 Nr. 1 und 5–7 sowie 11, SPEC-054, SPEC-088, SPEC-089, SPEC-121 Nr. 2–4 und SPEC-283 Nr. 4.
Die betroffenen Stellen entsprechen dem Feld `Schärft`. Beide Patches bestehen `git apply --check`.

**Umfang und Kosten.** Nur der erste Abschlussversuch kann genau einen vollständigen Embedded-Lauf sparen.
Beide Keycloak-Tasks und die bisherigen Berichtspflichten bleiben. Bis zum Ende der Berichtsprüfung
erzwingt ein Standwechsel die Wiederholung der Folge. Danach gilt die bestehende Ausnahme für Dokumente.
Flüchtige Zuweisungen bleiben im ursprünglichen Isolationsnachweis prüfbar. Die Regeln dafür gehören zum
erneut ermittelten Eingang. Die Nettoersparnis hängt von Treffern und Aufwand des erneuten Abgleichs ab.
Der Entwurf verspricht keine feste Laufzeitverkürzung.

**Prüfgrenze.** Geprüft wurde die Entscheidung. Der Nachweis der Umsetzung mit konkurrierenden Versuchen,
beschädigten Belegen, Abbruch und Wiederherstellung steht aus. Bis dahin gilt die bestehende Laufpflicht.
Keine Build-, Gate- oder E2E-Ausführung in diesem Design-Review.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Der gemeinsame Vorschlag kann dem Operator zur Entscheidung vorgelegt werden.
Annahme und Verifikation der späteren Umsetzung stehen aus.
