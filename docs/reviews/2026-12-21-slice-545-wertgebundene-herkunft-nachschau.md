# Review-Report: slice-545 – H3- und Struktur-Fitness-Nachschau – 2026-12-21

**Review-Art:** Gezielte Design-Nachschau.

**Gegenstand:** Nachtrag `h3-lokale-herkunftsrelation.md` im eingefrorenen R2-Entwurf unter
`/tmp/545-wertgebundene-herkunft-r2/` auf `2e044c0fa`, einschließlich der Basisfallkorrektur.
Alle zehn Artefaktprüfsummen des aktualisierten Manifests stimmen.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- `slice-545`, [ursprüngliche Verifikation](2026-12-20-slice-545-verifikation.md),
  [Invariantenprüfung](2026-12-21-slice-545-invariantenpruefung.md) und
  [Verifikation der dritten Stufe](2026-12-21-slice-545-stufe3-verifikation.md).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- SPEC-401 Nr. 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5.
- `AGENTS.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-11-verification.md` und
  `regelwerk/modul-13-quality-gates.md` §Fitness Function aus einem ADR-Satz.
- Voriges R2-Designreview unter `/tmp/2026-12-21-slice-545-wertgebundene-herkunft-review.md`.

---

## Findings

F-1 des R2-Designreviews ist geschlossen. Der Nachtrag definiert die neue statische Prüfform für die gebauten
JVM-Hauptartefakte einschließlich neutraler technischer Strukturgegenprobe. Die geplante Prüfung ist mit den
vorhandenen JDKs und der vorgesehenen Symbolprüfung innerhalb der bestehenden Teststufe realisierbar. Der
Implementierungsplan bestimmt die tatsächlichen Symbol-Deskriptoren und die geschlossene autoritative Form.
Die Prüfung trägt die strukturelle Zusage und wird durch den unabhängigen fachlichen Code-Review ergänzt.

Der bisher fehlende konkrete lokale historische Satz H3 ist im Nachtrag als endliche normativ bestimmte
Herleitungsrelation mit vollständiger mechanisch entscheidbarer Prüfform ausgearbeitet. Der Abgleich mit den
vorhandenen Quellen bestätigt die zugrunde liegenden lokalen Regeln und die unterschiedlichen fachlichen Zwecke
der Vorwärtsauflösung von O, der Fremdursachenauflösung für N, der Rückwechselgrenze und der Folgegrundlage.
Die erforderlichen tatsächlichen historischen Wurzeln und ihre vollständigen normativen Folgereferenzen bleiben
an die autoritativen Versions- und Feldbelege gebunden. Die wohlfundierte Herleitung stützt einen begrenzten
lokalen Nachweisauftrag mit unabhängigen neutralen Vertragsfällen und der tatsächlichen regulären Komposition.
Die bedarfsgesteuerte Positionsprüfung und die technische Lesesicht bleiben nach dem Entwurf getrennt gebunden.

Der zusätzlich geprüfte Basisfall ohne Fremdbeitrag ist korrekt präzisiert. Eine leere Fremdbeitragssammlung bleibt
zulässig, `CauseSet` entsteht ausgehend von `current.causes`, und der separate Fremdbeitrag steht für die bisherige
Wahl zur Verfügung. Das entspricht `CauseSet.of`, der vorhandenen `union` und der Wahl in `ProcessStandwahl`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Konkrete JVM-Strukturprüfung und kausale technische Prüfform | geklärt |
| Lokale historische Relation und vollständige neutrale Prüfform | geklärt |
| Legitimer leerer Fremdbeitrag und selektive historische Prüfung | geklärt |
| Bestehende fachliche Schutz- und Abnahmepflichten | fortgeltend |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. F-1 der ursprünglichen Slice-Verifikation bleibt offen.

## Verdikt

**Merge-blockierend:** nein für die geprüfte Vor-Bau-Machbarkeit. Der konkret definierte zusammenhängende Bau- und
Nachweisplan ist mit den vorhandenen technischen Mitteln und den vorgesehenen lokalen defensiven Nachweisen
realisierbar. Die Zwischenbefunde des R2-Reviews sind geklärt. Die vollständige neue Konstruktionsherleitung am
gebauten Produkt, ihre tatsächlich ausgeführten Belege und ihre Gleich- oder Höherwertigkeit zur ursprünglichen
Abnahme sind noch zu verifizieren. Die bisherige besondere Abnahme bleibt bis zur unabhängig bestätigten
tatsächlichen vollständigen Leistung und einer etwaigen danach gemeinsam geprüften Entscheidung verbindlich.
Der Review meldet weder die ursprüngliche F-1-Closure noch eine vorab bestätigte neue Ersatz-Fitness.

**Übergabe:** Architect und Operator erhalten die bestätigte konkrete Vor-Bau-Machbarkeit. Der neue Bauauftrag
setzt die Operatorfreigabe und vollständige spätere unabhängige Verifikation voraus. Keine Tests ausgeführt,
keine Produktdateien geändert.
