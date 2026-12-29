# Merge-Nachschau für slice-736 am 29.12.2026

**Review-Art** Unabhängige statische Nachschau zum Code-Review.

**Gegenstand** Stand nach „CPU-Regel und Abschluss von 739 übernehmen“ gegenüber dem nachverifizierten Stand
von slice-736 und dem übernommenen Stand von slice-739 samt
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

**Skill** `.harness/skills/reviewer.md` Version 18 · **Modell** GPT-6 Codex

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

## Eingangs-Kontext

- slice-736, Review-Runden 1 bis 5, Verifikation, Nachverifikation und fachliche Validierung.
- AGENTS.md §§3 und 4,
   [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-004 und ARC-025.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
  und [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- Suche nach `typeId`, `EVALUATION_ERROR`, `REG-E2E-020` und deklarierten Ereignissen.
  Geprüft wurden insbesondere SPEC-005 Nr. 5 d), SPEC-462 Nr. 2 b) und c), SPEC-466 und SPEC-542 Anm. 10 Nr. 6.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-10 | LOW | Im Vergleich zum übernommenen Stand von slice-739 fehlt bei der Vertragsprüfung „Pseudonymisierung“ und bei beiden Integrationseinträgen „Formlöschung“. Die zugehörigen Sensorbeschreibungen führen alle Fälle. | AGENTS.md §4 | `harness/README.md` · „Fremdaudit, Anlage/Kanten“, „dauerhafte Positionsmengen und Manifestvertrag“, „Einrichtung/Link/Archiv/Manifest/Werte“ | nein, Vergleich der Tabellenzeilen | Target-Zeile ohne Nachführung |

Die Klasse aus F-8 der zweiten Runde betrifft hier die Integration der drei Zeilen aus slice-739.
Der Abgleich umfasst alle fünf gegenüber diesem Stand veränderten Zeilen des Sensorindex.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/` | geprüft, ohne Befund. F-9 behoben. Der Punkt nach `payload.sourceId` trennt die beiden Zuordnungen. |
| `docs/user/` | geprüft, ohne Befund. Die Anleitung trennt den Ablehnungsgrund bei Übergabe vom späteren Lesefehler. |
| `harness/sensors/` | geprüft, ohne Befund. Die Detailbeschreibungen beider Slices sind enthalten. |
| `docs/developer/` | geprüft, ohne Befund. Die Fallliste weist beide Fälle zu REG-E2E-020 und [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative aus. Die Matrix erhält die Einträge von slice-739. |
| `spec/` | geprüft, ohne Befund. Die übernommene CPU-Regel in SPEC-542 lässt die Reihenfolge innerhalb des Slice bestehen. |
| `referenzanwendung/` | geprüft, ohne Befund. Die Prozessfälle bleiben gegenüber der Nachverifikation unverändert. |

## Summary

0 HIGH · 0 MEDIUM · 1 LOW · 0 INFO

**Finding-Klassen dieses Laufs** Target-Zeile ohne Nachführung.

## Verdikt

Kein blockierender Befund. F-10 geht an den Implementer. Die Protokolle zeigen die bestandenen
Integrationseinheiten und den Matrixlauf ohne Befund. Die Nachschau hat keinen eigenen Build gestartet
und trifft keine Aussage zum Abschluss der Gates oder der E2E-Läufe.
