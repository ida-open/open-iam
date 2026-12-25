# Review-Report: `OBJECT_REFERENCED` ohne Angabe der Referenzierer — 2026-12-25

**Review-Art:** Design (Spezifikation) · **Gegenstand:** `s-798-referenced.patch` (b81ddb00), gelesen gegen `main`
`800219d94`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-125, SPEC-126, SPEC-129, SPEC-253 Nr. 10, SPEC-337 Nr. 7, SPEC-341 Nr. 10, SPEC-440 Nr. 4,
`SEC-29`, THR-048; [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); `slice-798`; `AGENTS.md`.

**Verfahren:** gelesen, kein Testlauf. Patch und Gegenvorschlag in einer Wegwerfkopie angewendet, d-check je ohne
Befund.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | „Lesbare findet er mit `listRelations`, bei einer dort ausgeschlossenen Relation über den Port ihres Moduls“ stimmt nicht für jeden Fall, und kein Fall prüft es. (a) Welche Identitäten an einer Einheit hängen (`identity_unit`), nennt keine Operation: `OrganisationPort.get` fragt je Identität, `units` nennt nur Einheiten. (b) `listRelations` verlangt Leserecht am Ziel; wer nur löschen darf, erhält `ACCESS_DENIED`. (c) Bei einer Identität kann ein Paar ohne `account` hindern, das keine Relation ist. | SPEC-341 Nr. 10; SPEC-440 Nr. 4 c); SPEC-125 i); SPEC-337 Nr. 7 | Patch, SPEC-126 · „Lesbare findet er mit“ | ja — Review | Zusage ohne Prüfform |
| F-2 | LOW | Der Patch sagt, dass der Code ein nicht lesbares Hindernis erkennen lässt. Der Satz davor zählt die Ausnahmen der Existenzaussagen abschließend auf, THR-048 ebenso; beide nennen diese nicht. | SPEC-126, THR-048 | Patch, SPEC-126 · „Die Ausnahmen sind“ | ja — Review | Liste nicht nachgezogen |
| F-3 | MEDIUM, für den Slice | Testkit und Plan folgen noch dem alten Satz. Das Speicher-Double nennt die Kennungen lesbarer Referenzierer und beruft sich auf SPEC-126. `OCP-SC-07` prüft nur, dass die nicht lesbare fehlt, und ließe eine Umsetzung durch, die lesbare nennt. S5 in `slice-798` verlangt ebenfalls nur das, und §6 führt die Frage noch als offen. | SPEC-126 nach dem Patch | `MemoryObjectCommands.kt` · „nur die Kennungen lesbarer“; `ObjectRelationWriteScenarios.kt` · `namesOnlyReadableReferencers` | ja — `make contract-test` | Prüfung schwächer als Zusage |
| F-4 | INFO | Es gibt keinen Weg, die Identitäten einer Einheit abzufragen. Wer eine Einheit nicht löschen kann, muss jede Identität einzeln fragen. Das bestand schon vorher und gehört nicht in diesen Patch. | SPEC-341 Nr. 10 | `spec/specification.md` · `OrganisationPort` | ja — Review | Fehlende Abfrage |

## Wortlaute

Alle Wortlaute zu F-1 und F-2 stehen anwendbar in `s-798-referenced-r2.patch` (gegen `800219d94`, ersetzt den Patch).

**F-1**, SPEC-126, statt „Lesbare findet er mit … (SPEC-440 Nr. 4 d)).“:

> Was er lesen darf, zeigen allein die Abfragen: Wer auch das Ziel lesen darf, fragt je Relationsart mit
> `listRelations` nach `targetId` (SPEC-440 Nr. 4 c)); für eine dort ausgeschlossene Relation gelten die Abfragen ihres
> Moduls (SPEC-440 Nr. 4 d)). Eine Abfrage, die jedes Hindernis nennt, ist nicht zugesagt.

Historie, statt „lesbare findet der Aufrufer über die Liste der Relationen“:

> was der Aufrufer lesen darf, zeigen allein die Abfragen (SPEC-126, `SEC-29` (e), THR-048)

**F-2**, SPEC-126:

> Die Ausnahmen sind eine Entscheidung `FAILED` (unten), `decide` für einen Änderungsvorschlag nach dem folgenden
> Absatz und `OBJECT_REFERENCED`, das ohne Angabe zeigt, dass etwas das Löschen hindert.

THR-048, nach „die Existenz des Vorschlags erkennen lassen“:

> ; `OBJECT_REFERENCED` zeigt ohne Angabe, dass etwas das Löschen hindert (SPEC-126)

**F-3**, `slice-798`, S5, erwartetes Ergebnis:

> je `RELATION_INVALID` mit gleichem Text; `OBJECT_REFERENCED` in beiden Fällen mit demselben Text, ohne Kennung, Typ
> und Zahl der Referenzierer

Rote Mutation dazu: „die Antwort nennt das lesbare Objekt“. Der Risikopunkt in §6 bekommt seinen Ausgang. Double,
`OCP-SC-07` und eine Verletzung „nennt lesbare“ brauchen einen Träger, in `slice-798` oder einem eigenen Slice.

## Antworten

1. **Deckung:** Ja.
   [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) verlangt Ablehnung, eindeutige Kennung
   und unveränderte Objekte, keine Angabe der Referenzierer.
   [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) wird strenger erfüllt als bisher. Die übrigen
   Stellen zu `OBJECT_REFERENCED` nennen nur den Code. Nachzuziehen ist F-2.
2. **Weg über `listRelations`:** Vorhanden, am Port und über `GET /v1/relations`, aber nicht für jeden: F-1.
3. **Nutzung:** Keine gefunden. `docs/user` nennt nur den Code, und an den Verträgen der Provisionierungsbibliothek
   steht nichts dazu.
4. **Verlorene Zusage:** Keine, die jemand nutzen konnte. Der Kern nennt keine Kennung, eine Fehlerantwort hat dafür
   kein Feld (SPEC-129), und es gibt keinen Release-Tag. Eine Nutzerfrage ist nicht nötig.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel | geprüft, ohne Befund |
| `RELATION_INVALID` | geprüft, ohne Befund: Der gestrichene Satz galt nur für ein fehlendes Ziel; das bleibt durch „nicht unterscheidbar“ gedeckt |
| `SEC-29` (e) | geprüft, ohne Befund: Der neue Aufbau trennt beide Fälle, und der alte Text ließ die Richtung der Referenz offen |
| `StoreViolation` | geprüft, ohne Befund: Der dort genannte Typ ist der des gelöschten Objekts und erreicht den Aufrufer nicht |
| `E2E-012`, `IDN-E2E-002`, `PERS-CT-04` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage ohne Prüfform · Liste nicht nachgezogen · Prüfung schwächer als Zusage ·
Fehlende Abfrage

## Verdikt

**Merge-blockierend:** ja, allein F-1. Mit `s-798-referenced-r2.patch` frei. F-3 hält die Spezifikation nicht auf,
braucht aber einen Träger im Plan.

**Übergabe:** F-1 und F-2 an den Architect, F-3 an den Planner, F-4 als Hinweis an den Architect.
