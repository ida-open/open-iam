# Review-Report: Planreview slice-699 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-699 auf `main` `c37425f98`; verglichen mit den Zweigen von slice-296
`2ea2ea2e3`, slice-434 `97dd47135`, slice-775 `8273a25b9` und slice-280 `aa7b9acee`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-401 Nr. 4, SPEC-457, SPEC-461 Nr. 4, SPEC-462 Nr. 3 und Nr. 4;
[ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md);
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); Pläne slice-297, -303, -616, -641, -642, -648,
-651, -703, -767, -780; das frühere Planreview vom 2026-12-23.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** nichts, weder auf `main` noch auf einem der vier Zweige: Weder `REJECTED_FALLBACK` noch `omitted`,
`afterRejection` oder `rejectedCode` kommt im Code vor. `ProcessStandwahl` kennt aus slice-651 allein den Entzug als
nächsten Befehl. Kein anderer Slice trägt den Gegenstand. slice-641 liefert die Suche über beide Ziele eines `BRANCH`,
slice-703 den Rest bei unbestimmtem Attribut, slice-780 die Eingaben einer Activity. Der Slice entfällt nicht, auch
nicht in Teilen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die zweite Hälfte von R4 ist nicht herstellbar. Entfernt U die Angabe, die ein `EVALUATE_RULE` liest, fehlt der Wert von `when`, und die Regel trifft nicht zu. Das ist kein Fehler, also scheitert N nicht. `EVALUATION_ERROR` wegen eines fehlenden Werts gibt es nur an Feldern eines Befehls. Denselben Aufbau nennt `SPEC-401` Nr. 4 h) im vierten Gegenfall. | SPEC-461 Nr. 4; SPEC-462 Nr. 4 | Plan §3, R4; `ProcessStepEvaluation.kt` · „private fun decided“ | ja — R4 | Aufbau nicht herstellbar |
| F-2 | MEDIUM | Z1 verlangt `INVOKE_ACTIVITY` auf dem Weg und einen Entzug allein in einer Activity. Den Schritt gibt es erst mit slice-297, und der ist kein Vorgänger. | Modul 5, Ziel-Form Slice | Plan §3, Z1; `RulePackage.kt` · „sealed interface Step“ | ja — Z1 | Aufbau nicht herstellbar |
| F-3 | MEDIUM | slice-434 fehlt im Start. Er ändert `ObjectProcessRelationCommands.kt` auf seinem Zweig ebenfalls; §4 prüft allein fünf Dateien aus `blf-process`. | Modul 5, Trigger | Plan §4 | ja — `git diff` | Entflechtung |
| F-4 | LOW | Die Dateitabelle legt die E2E-Zellen in `ProzessStandwahlPostgresTest.kt` (848 Zeilen). slice-641 und slice-780 nehmen `ProzessEreignisgrundlageDurchstichTest.kt`. `AuditProcessSelectionSupplementTest.kt` fehlt. | Modul 5, Ziel-Form Slice | Plan §3 | ja — Review | Dateitabelle |

**Zu F-1, Folge für die Zusage:** Ein `when`, dessen Wert fehlt, ist auf N falsch. Danach gilt die gewöhnliche Wahl
nach c): Der Weg wechselt oder nicht, und eine hinzugekommene Identität wird am nächsten Befehl geprüft. Führt der
Zweig von N direkt ans Ende, gibt es keinen Befehl mehr und damit keine Wahl.
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) spricht vom Scheitern; hier
scheitert nichts. Das ist kein Befund an diesem Slice.

## Frage an den Architect, mit Empfehlung

**Wie lautet der vierte Gegenfall in `SPEC-401` Nr. 4 h)?** Empfehlung, statt „Viertens entfernt U die Angabe, einmal
liest sie der Befehl, einmal ein `EVALUATE_RULE` davor: weiter.“:

> Viertens entfernt U die Angabe, die der Befehl liest, oder gibt einer Angabe, die ein `EVALUATE_RULE` davor liest,
> einen Wert, an dem dessen Auswertung scheitert, etwa null als Divisor: weiter.

Die ADR bleibt unverändert. Ihre Zusage zu R4 (auch ein gescheiterter Regelschritt führt weiter) gilt weiter; allein
der Aufbau des Falls ändert sich.

## Wortlaute für den Plan

**§3, Zelle R4, Spalte „Klasse“:**

> U entfernt die Angabe, die der Befehl liest; eigener Lauf: U gibt einer Angabe, die ein `EVALUATE_RULE` davor liest,
> einen Wert, an dem die Auswertung scheitert (Divisor null); ebenso `EVALUATION_BUDGET_EXCEEDED` auf N. Eigener Lauf:
> Auch die Auswertung von O scheitert

**§3, Zelle Z1:**

> Entzug auf dem Weg von O: hinter einem `BRANCH` nach noch nicht ausgeführtem `EVALUATE_RULE` in je einem Ziel; hinter
> Warteschritt und `EMIT_EVENT`; allein ein einschränkendes `UPDATE_OBJECT`

> die ersten drei weiter; der letzte nicht

> ein Ziel des `BRANCH` fehlt; die Suche endet an `EMIT_EVENT`; jeder einschränkende Befehl zählt

**§3, neue Zelle Z1a:**

> Entzug hinter `INVOKE_ACTIVITY`; Entzug allein in einer Activity

> der erste weiter, der zweite nicht

> Teststufe Unit; Mutation: die Suche endet an der Activity; der Befehl einer Activity zählt als Entzug

**§3, unter der Matrix:**

> Z1a gilt, wenn [slice-297](../plan/planning/open/slice-297-registrierte-prozess-activities-ausfuehren.md) in `done/`
> liegt. Liegt er noch
> nicht dort, trägt slice-297 die Zelle.

**§3, Satztabelle, erste Zeile, Spalte „Ausgang“:**

> R6, Z1; Activity: Z1a, Ausnahme
> [slice-297](../plan/planning/open/slice-297-registrierte-prozess-activities-ausfuehren.md), wenn er nach diesem Slice
> baut

**§3, Dateitabelle:** Zeile „Suche nach einem erreichbaren Entzug“, Begründung:

> beide Ziele eines `BRANCH`, hinter Warteschritt, `EMIT_EVENT` und `INVOKE_ACTIVITY`. Die Suche aus slice-648 endet
> dagegen an `EMIT_EVENT` und `INVOKE_ACTIVITY` (`SPEC-401` Nr. 4 k) (1)); beide Regeln bleiben getrennt

Zeile „Zellen der Stufe E2E“: `ProzessEreignisgrundlageDurchstichTest.kt` statt `ProzessStandwahlPostgresTest.kt`.
Zeile zu `AuditProcessSelectionTest.kt`: dazu `AuditProcessSelectionSupplementTest.kt` (`blf-model-tests`).

**§4 Start,** nach dem Verweis auf slice-641:

> [slice-434](../plan/planning/in-progress/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)
> liegt auf
> `main`; er ändert `ObjectProcessRelationCommands.kt` ebenso.

> Der berichtigte vierte Gegenfall in `SPEC-401` Nr. 4 h) liegt auf `main`.

Zu den Slices, die dieselben Dateien ändern, kommen
slice-303 und slice-297. Der letzte Satz des Starts nennt zusätzlich
`ObjectProcessRelationCommands.kt`.

**§8:** Die Zellenzahl steigt mit Z1a von 26 auf 27.

## Nachträge an andere Pläne

- **slice-297, §3, neue Zelle:** „Liegt slice-699 schon in `done/`, trägt dieser Slice dessen Zelle Z1a mit ihrer
  Mutation: Ein Entzug hinter `INVOKE_ACTIVITY` lässt weiterlaufen, ein Entzug allein in einer Activity nicht.“
- **slice-703, §3:** E2E-Zellen ebenfalls in `ProzessEreignisgrundlageDurchstichTest.kt`.

## Geprüft, ohne Befund

- **R1, R2, R3:** herstellbar. Die Vorbereitung der Objektbefehle prüft Rechte, Eindeutigkeit, Validierung, Wächter und
  Schema und liefert je `CommandRejected`; bei `REPLACE_RELATION` kommt `RELATION_INVALID` aus der Vorbereitung.
- **Satztabelle:** Jeder Satz aus k) (1) bis (7) hat Zelle oder Ausnahme. Die Ausnahmen zu slice-616 (S5), slice-703
  und slice-780 (A11) stimmen mit deren Plänen überein.
- **Größe und Schnitt:** zwölf Dateien, drei Liefer-Punkte, Rückführung über R11 benannt. Trägt.
- **Früheres Review:** F-1 bis F-8 sind eingearbeitet.

## Verdikt

**Heute nicht baubar.** Baubar, wenn der Satz in h) auf `main` steht, F-1 bis F-4 eingearbeitet sind und slice-641 und
slice-434 auf `main` liegen. HIGH 1 · MEDIUM 2 · LOW 1 · INFO 0. Keine weitere Nachschau nötig, wenn die Wortlaute
übernommen werden.
