# Review-Report: slice-545 — Positionsnachweis je Objektversion — 2026-12-20

**Review-Art:** Design-Review der vorgeschlagenen ADR mit technischem Spec-Entwurf.

**Gegenstand:** slice-545, [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md), ADR-Index und
Spezifikation. Basis `29eaae10888ca1d33a6f575e3cd09f7118b1020e`, SHA-256 des geprüften Patches
`5211d0d53099dace92dab6ef2faa529dff25c8506cd3844471a2fb9d2f0afb68`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- slice-545, insbesondere §1, §3 und der Rückführungstrigger. slice-297 führt die tatsächliche Ausführung registrierter
  Activities.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und AGENTS.md §§3–6. Die Sicht weist
  der Objektkomponente die Mutation und dem Prozesskern die Ausführung zu (ARC-002, ARC-004, ARC-087).
- Abgleich in der gesamten Spezifikation mit den Suchausdrücken `ObjectVersionProvenance`, `ProcessFieldProvenance`,
  `fieldProvenance`, `Attributposition`, `PROVENANCE_MISSING`, `Activity`, `Gleichheitsformen` und `Objektversion`.
  Gelesen wurden insbesondere SPEC-440 Nr. 2, SPEC-441 Nr. 4 f), SPEC-401 Nr. 1 e), 3 b) und 4, SPEC-402 Nr. 7 f),
  SPEC-457 Nr. 1 und 5, SPEC-235 Nr. 7 a) und SPEC-256 Nr. 2 c).
- Entwurf digestgeprüft, statischer Vertragsabgleich. Implementierung, Gates und Laufzeitverhalten sind kein Beleg
  dieses Berichts.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Eine Activity kann aus zwei Parametern ein Attribut setzen. Der Kern kennt die geänderte Kennung, erhält auf dem zulässigen Weg über `execute(context, fields)` aber keine Zuordnung der tatsächlich genutzten Eingabe zum Feld. Die vorgeschriebene vollständige Feldherkunft wäre auf diesem Weg unbelegt oder die zulässige Schreibung müsste scheitern. | [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), Kontext und Nr. 1–2. SPEC-401 Nr. 3 b), SPEC-402 Nr. 7 f), SPEC-457 Nr. 1 und 5 | `docs/plan/adr/0135-positionsnachweis-je-objektversion.md` · „Bei Prozessschreibungen decken die Feldbelege die Menge genau ab.“ Ebenso `spec/specification.md` · „Bei einem Prozessbefehl trägt jede Position der“ | nein, Widerspruch der normativen Geltungsbereiche | zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | MEDIUM | Eine Bestandsversion ohne Positionsmenge kann einen vollständigen früheren Prozessfeldbeleg für P und die erforderlichen Urheber tragen. Ein Leser, der bei einer so belegten relevanten Berührung abbricht, erfüllt alle genannten Bestandsprüfungen, obwohl SPEC-401 Nr. 4 g) die Zuordnung aus dem belegten Verlauf zusagt. | [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 und 7, SPEC-401 Nr. 4 g), Reviewer-Skill (Zusage ohne Prüfform) | `docs/plan/adr/0135-positionsnachweis-je-objektversion.md` · „Die belegte Nichtberührung lässt den Schritt fortfahren.“ | nein, der Legacy-Fall mit belegter Berührung und regulärer Standwahl fehlt | Zusage ohne Prüfform |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/` · Status, Index und Schärft-Feld | Geprüft, ohne Befund. ADR und Index führen Proposed. Die drei Abschnitte im Schärft-Feld entsprechen dem Spec-Diff. |
| `spec/` · Schreib- und Speichervertrag | Geprüft, ohne weiteren Befund. Eine Anlage mit und ohne Attribute, ein reguläres Update mit tatsächlich entfernter Position und eine reine Relationsänderung haben bestimmte Ausgänge. Das Entfernen eines Attributwerts über den allgemeinen Objektport ist von SPEC-401 Nr. 1 e) (1) für Prozessbefehle abgegrenzt. |
| `spec/` · Wertsemantik und Fremdgrundlage | Geprüft, ohne weiteren Befund. Gleicher gewöhnlicher Wert, erneut gesetztes Pseudonym und ungenannter Nachbar sind unterschieden. Beim dokumentierten Kandidatenpfad trägt die Änderung durch eine andere Instanz eine Fremdgrundlage für den betroffenen Branch. |
| `spec/` · Bestandsdarstellung, Persistenz und Fehlerfolge | Geprüft, ohne weiteren Befund. Fehlende Version, Version ohne Herkunft, Herkunft ohne Menge und vorhandene leere oder nichtleere Menge sind unterscheidbar. Schreiben, Rollback, Datenumfang, Outbox-Bereinigung und Historienlöschung haben verknüpfte Prüfungen. Die erfolgreiche Historienlesung mit dauerhaft fehlendem benötigtem Beleg ist von der gelöschten Ereignisversion und dem vorübergehenden Lesefehler abgegrenzt. |
| `spec/` · Decken-Regel | Geprüft, ohne Befund. Der Entwurf enthält die fachlichen Verträge und keinen neuen Historieneintrag. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** zwei Stellen derselben Festlegung ohne Abgleich · Zusage ohne Prüfform

## Verdikt

**Merge-blockierend:** ja. F-1 berührt die in
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) festgelegte Grenze der Befehlsausführung
von Activities. F-2 betrifft die Prüfform für eine ausdrückliche Bestandszusage.

**Übergabe:** Architect zur Klärung beider Befunde. Nachschau des gemeinsam korrigierten Entwurfs vor der Vorlage zur
Annahme. Die Finding-Klassen gehen an die Closure von slice-545.
