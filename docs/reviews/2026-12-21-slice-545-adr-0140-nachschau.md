# Review-Report: slice-545 – Entwurf ADR-0140 R2 – Nachschau vom 2026-12-21

**Review-Art:** Gezielte Nachschau des gemeinsamen Design- und Spec-Reviews.

**Gegenstand:** R2 zu [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) und zugehörige
Spec-, Index- und Bauumfangsänderungen auf `f46e9dbac`. Beide Entwurfspatches sind anwendbar
(`git apply --check --whitespace=error-all`); alle vier SHA-256-Prüfsummen stimmen überein.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6.2-sol (Codex) · **Datum:** 2026-12-21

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

**Eingangs-Kontext:**

- [R1-Review](2026-12-21-slice-545-adr-0140-review.md) (zwei HIGH), Diffs der vorgelegten Fassungen R1 und R2.
- [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3, 5 und Folgepflicht,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
- `SPEC-061`, `SPEC-076`, `SPEC-082`, `SPEC-513` Anm. 6 Nr. 3 und `SPEC-542` Anm. 10 Nr. 1.
- [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), `AGENTS.md`.

Geprüfte R2-Standdateien:

- ADR: `1f97bbfe5247613d024f3ad5c01998b58f8462159cdb2c4eb58daf7b0072cc5d`
- Spec-Patch: `51de7b8b74601c126f700cc99927b9bb1b95d127a0269f8f0e974cdc47bda83f`
- Index-Patch: `6e59be469b46fd05cccdcf6f0390aa287f9735c752d978672071e7ba441b310c`
- Bauumfang: `b0283bbc4e7cefb1185e903cecf0994e80c871e935c4f19a814514c5c6fb0b69`

---

## Findings

Keine neuen Findings im Korrekturdiff.

### Ausgang der R1-Findings

- **F-1 – geschlossen.** Die R2-Teilablösung nennt Nr. 3 und den fortgeltenden Teil von Nr. 5 sowie die
  Folgepflicht zu den Regelquellen aus [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)
  begrenzt auf Aufzählung und Eingangsbindung der Sollformen. Nr. 3 der neuen Entscheidung präzisiert die
  zusätzliche Regelquelle; SPEC-076 nennt ausdrücklich beide genauen Sollformen und die weiter geltende
  Allowlist-Prüfung. Das übrige Regelwerk bleibt erhalten.
- **F-2 – geschlossen.** SPEC-513 Anm. 6 Nr. 3 nennt beide Sollform-Dateien im geschlossenen Eingangssatz.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b) gilt weiterhin. Der konkrete
  Bauumfang schreibt die Aufnahme der neuen Sollform in den Fixture-Hash und den exakten Konfigurations-Diff
  zwischen Sollform und neutraler Gegenprobe vor. Projektquellen und Build-Dateien der Projekte bleiben
  außerhalb des Fixture-Hashes. Der tatsächliche zulässige Aufbau ist Gegenbeleg im ungestempelten
  `make architecture-check`; die Ist-Befundmenge ist im regulären Fixture-Lauf zu belegen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Normative Regelquellen | Neue genaue Form im ausdrücklich abgegrenzten Umfang, sonst unveränderte Regeln. |
| Fixture-Eingang | Vollständiger Satz nach SPEC-513; neue Sollform und neutraler Fixture-Diff vorgesehen. |
| Test-Fixtures-Kante | Beschränkung auf den Referenz-Testklassenpfad gegenüber R1 unverändert. |
| Teststufen und Speicherprobe | Regulärer legitimer Vorgang; bestehende Adapterintegration und E2E bleiben. |
| 564 | Prüfung und Behandlung des bestehenden Befunds im zugehörigen Slice bleibt vorgesehen. |
| Entwurfspatches | Prüfsummen OK; beide anwendbar; alter und korrigierter Stand separat erhalten. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen; zwei Findings des R1-Reviews geschlossen.

## Verdikt

**Merge-blockierend:** nein. Der korrigierte Entwurf R2 ist zur Annahme durch den Operator freigabefähig.
Die neue speichergebundene Zusammenschaltungsprobe besitzt die benannte begrenzte Belegreichweite.
Der bisherige kombinierte E2E-Nachweis der Rollenwirkung und F-1 in slice-545 gelten weiter.

**Übergabe:** Architect und Operator entscheiden über die Annahme des gemeinsam geprüften R2-Entwurfs;
der anschließende Bau folgt der konkret festgelegten Formregel, Stempel-Eingangsliste und sicheren regulären
Testbindung. Die tatsächlichen Tests, der neutrale Gegenbeleg und die Auswirkungen der Testkante werden in
der Implementierung beobachtet und unabhängig geprüft. Kein Produktcode geändert, kein Test oder Gate gefahren.
