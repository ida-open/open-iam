# Review-Report: slice-421 — Nachschau — 2026-12-15

**Review-Art:** Code, gezielte Nachschau gegen Slice-Plan, Spezifikation, ADRs und Hard Rules.

**Gegenstand:** `slice-421`, Diff von `5761fe73e4a31d2e0f4bb89df218d7cde83760a6` bis
`fa162cc6d508aea5c31a4da819808bf386800482`. Erstbericht `9d4e300df4d6ec78e6b1e7baaeba6ea47b72947f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-15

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

- `slice-421` §1 und §3, `wave-011-testabdeckung` §5, `slice-434` §1 Nr. 17 und der
  [Erstbericht](2026-12-15-slice-421-review.md) F-1 bis F-5.
- `AGENTS.md` §3.7 und §6. Tag-Form und Teilbelege folgen
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 5 und 6.
  Die Sensorbelege folgen [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).
- Objektbefehle, Outbox und Abweisungen folgen
  [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 und 6,
  [SPEC-442](../../spec/specification.md#spec-442--audit-einer-abweisung) Nr. 1,
  [ADR-0006](../plan/adr/0006-transaktionale-outbox.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
  Dazu gehören [ARC-002](../../spec/architecture.md#arc-002),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
- Rechteprüfung, Urheber und Geltungsraum folgen
  [SPEC-386](../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute),
  [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
  [SPEC-402](../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) und
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md).
  Dazu gehören [ARC-085](../../spec/architecture.md#arc-085), [ARC-086](../../spec/architecture.md#arc-086) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Zuweisungsschranke und Ereignisentwürfe folgen
  [SPEC-309](../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 3 a) und Nr. 5,
  [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz)
  Nr. 4 b), [SPEC-465](../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt) Nr. 1 und 4,
  [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ARC-076](../../spec/architecture.md#arc-076) und
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen).

---

## Findings

Keine neuen Findings nach dem Output-Schema des Reviewer-Skills.
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

## Nachschau der Befunde

| Befund | Ausgang | Beobachtung |
|---|---|---|
| F-1 | geschlossen | `OutboxEventWriterTest` vergleicht `append` vor `start`, die Zeilenidentität und am Starter die Aufrufertransaktion. Das Append-Double erfasst die Zeile. Der Fehlerfall mit werfendem Starter prüft `IllegalStateException` und leeren Endbestand. Seine Zuordnung zu [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 h) entfällt. Der getrennte Append-Fehlerfall prüft den leeren Aufrufbestand am Starter. |
| F-2 | geschlossen | Beide Guard-Abweisungen zählen die beobachtete `SHARED`-Phase. Die zwei Vorteileabweisungen zählen außerdem ihre jeweiligen Bestandsvergleiche und den Grund im letzten Audit-Ereignis. Die vier präzisierten Zuordnungen bilden diese Beobachtungen zu [SPEC-442](../../spec/specification.md#spec-442--audit-einer-abweisung) Nr. 1 b) und c) ab. Die fünf verwalteten Abweisungen zählen unter denselben Teilklauseln ihre Bestandsvergleiche und den letzten Auditgrund. |
| F-3 | geschlossen | Beim Löschen des Objekts, Anlegen und Entfernen der Relation bezieht sich `checked` auf jeden vorhandenen Urheber. `assertWrittenChecked` vergleicht die Zahl der Zeilen und prüft `actors.all { it.checked }`, das auch für leere Urheberlisten gilt. Die Tags zu [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 k) und l) benennen Delta und fachliche Wirkung. Der separate Anlagefall verlangt zusätzlich mit `actors.isNotEmpty()` Urheber in jeder Zeile. |
| F-4 | geschlossen | Der Fall zu einem fremden Objekt im Delta hält `guardChecks == 0` und lässt zwei Ausnahmearten zu. Seine Zuordnung zu [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) Nr. 1 entfällt. `slice-434` §1 Nr. 17 führt die Antwort auf eine fremde Speicherzeile an der Engine-Grenze als offene Festlegung. |
| F-5 | geschlossen | Der `REVOKED`-Fall liest Audit und Ereignisentwurf. Er behält die Teilbelege zu [SPEC-314](../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz) Nr. 4 b) und [SPEC-465](../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt) Nr. 4. Sein Tag zum gespeicherten Zuweisungsende entfällt. Der geplante Fall prüft `APPLIED`, den ersten Protokolleintrag `lock` und die leere Relationsschreibfolge. Sein Tag zu [SPEC-309](../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 5 zählt die Annahme des Entzugsaufrufs im gewählten Aufbau. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-engine` · Outbox und Writer | Reihenfolge, die Versionsgrenzen 0 und 1, zurückgegebener Auditentwurf ohne Audit-Append sowie der einfache History-Bestand geprüft, ohne weiteren Befund. |
| `blf-engine` · Rechte- und Objektbefehle | Sperrprotokolle, letzte Audit-Ereignisse, die Varianten der Anlageausnahme mit unbestimmtem Ausgangswert und anderer Änderungskennung sowie die Grenzen des Urheberorakels geprüft, ohne weiteren Befund. |
| `open-iam-access` · Zuweisungsschranke | Audit- und Ereignisentwurf, Sperrprotokoll, Relationsschreibfolge sowie Revisionsaufrufe für Identität und Person geprüft, ohne weiteren Befund. |
| `docs/plan/planning/`, `docs/developer/` und `stempel/` | Eingrenzung und erzeugte Fallzuordnungen gegen die Assertions abgeglichen, ohne Befund. |

## Laufbelege

Die Nachschau hat den fachlichen Diff und die vom Implementer abgelegten Sensorbelege gelesen. Der Vergleich der
14 Kotlin-Testdateien ab Hauptzweigstand `918b192811ff2f84f400f9c5475d63d980e2a217` ergibt denselben
ausführbaren Quelltext und dieselben Fallnamen. Die drei Korrektur-Commits vor dem Prüfkopf sind
`554b19c98ef6e046573a9976bf01b723f4145dc7` (Plan), `76c9c17b0a76d363ac1deb3c8b9884ecb2131b10` (KDocs) und
`97caedc5e40cbcfd056d7a63294d8e89f21fd30b` (erzeugte Artefakte und Planbelege). Der Prüfkopf bricht eine
Planzeile um.

Die emittierte Fallliste enthält alle 16 präzisierten Fall-Kennungs-Zuordnungen mit passendem Freitext und `PASS`.
Der Abgleich bestätigt den Entfall von drei Zuordnungen. Die sechs Projekte zählen 414 Fälle,
308 mit mindestens einer Kennung und 106 ohne. Die repo-weite Matrix meldet 2065 Fälle mit Kennung,
511 Festlegungen ohne Nachweis und 0 Formbefunde. Alle 22 Modulbefunde für Zeilen und Zweige stimmen mit dem
Startlauf überein. Das Protokoll von `make stempel-check` meldet gültige Stempel. `make gates` endete auf
`fa162cc6d508aea5c31a4da819808bf386800482` mit Exit 0. Der Gate-Inhaltshash lautet
`6bfbc7670b5bc993dcc45f81ca90a93758d54b3f5f36fb7c19a5cc52e7c99a1e`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Keine neuen. „Kommentar sagt mehr als der Code“ aus F-1 bis F-5 ist geschlossen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind geschlossen.

**Übergabe:** Der geprüfte Stand und dieser Bericht gehen an den unabhängigen Verifier.
Die Closure führt die Finding-Klasse des Erstberichts in §7.
