# Review-Report: SPEC-025 und SPEC-456 — Wertform der Laufzeit

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-304-wertform.patch` (SHA-256 `20193716…`) auf `c37425f98`; Bau in slice-304 und den Teilen daraus
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Planreview zu slice-304; SPEC-001, SPEC-238 Nr. 3, SPEC-253 Nr. 3, SPEC-287, SPEC-292, SPEC-440 Nr. 2, SPEC-456,
  SPEC-496; `Runtime.kt`, `MemoryRuntime.kt`, `ObjectSnapshotValidation.kt`.
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).

**Nicht gefahren:** Tests, `make gates`, d-check. `git apply --check` gegen `main` gelingt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Bei `evaluate` fehlt die Stelle des neuen Fehlers in der Reihenfolge. „Ohne Auswertung“ sagt nicht, ob `SCHEMA_VALIDATION_FAILED` vor oder nach den Rechten nach Nr. 6 kommt. Ein Aufrufer ohne Leserecht an dem, was die Regel liest, kann so statt `ACCESS_DENIED` den Typfehler erhalten. Bei einem pseudonymisierten Attribut bleibt offen, ob `pseudonym.query` geprüft und auditiert wird. Zwei Umsetzungen dürften verschieden antworten. | [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); SPEC-456 Nr. 6 | SPEC-456 Nr. 3 b) | ja, zwei Fehler zugleich | Reihenfolge fehlt |
| F-2 | LOW | `ObjectValue` umfasst auch `PseudonymizedValue` und `UndeterminedValue`. Die bestehende Typprüfung lässt die gespeicherte Form an einem pseudonymisierten Attribut durch. Für einen Prozessbefehl schließt SPEC-401 Nr. 1 e) (5) beide aus, hier fehlt der Satz. Ein Aufrufer könnte so mit einer Form statt mit dem Klartext suchen. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); SPEC-001 | SPEC-025; SPEC-456 Nr. 3 b) | ja, Unit | Sonderformen |
| F-3 | LOW | Ein berechnetes Attribut in `change` ist nicht geregelt; der Verweis auf `ObjectUpdate` gilt allein für `null`. Dort ist es `SCHEMA_VALIDATION_FAILED`. | SPEC-440 Nr. 2 g) | SPEC-456 Nr. 3 b) | ja, Unit | Fall fehlt |

**Wortlaut zu F-1 bis F-3**, in SPEC-456 Nr. 3 b) den Satz „Ein unbekanntes Attribut und ein Wert, der nicht zum
Datentyp passt, sind `SCHEMA_VALIDATION_FAILED` ohne Auswertung.“ ersetzen:

> Ein unbekanntes oder berechnetes Attribut und ein Wert, der nicht zum Datentyp passt, sind
> `SCHEMA_VALIDATION_FAILED` ohne Auswertung; ein `PseudonymizedValue` und ein `UndeterminedValue` passen zu keinem. Das
> folgt auf die Berechtigung nach dieser Nummer, die Prüfung von Version und Existenz und die Berechtigungen nach Nr. 6
> samt `pseudonym.query`; das Ereignis nach Nr. 6 c) ist dann `REJECTED` mit diesem Code.

**Wortlaut zu F-2**, in SPEC-025 nach „… (SPEC-238 Nr. 3 c) (4)).“ einfügen:

> Ein `PseudonymizedValue` und ein `UndeterminedValue` passen zu keinem Datentyp.

## Antworten auf die Schwerpunkte

- **`SCHEMA_VALIDATION_FAILED` statt `TYPE_MISMATCH`:** richtig, mein Vorschlag war falsch. `TYPE_MISMATCH` ist allein
  die Textkennung eines Befunds von `validate`; für die Auswahl legt SPEC-238 Nr. 3 c) (4) den Code fest.
- **Listenattribut `QUERY_ATTRIBUTE_NOT_INDEXED`:** richtig und eindeutig. Eine Liste trägt weder Index noch
  Pseudonymisierung (SPEC-253 Nr. 3), und (4) prüft die Zusage vor dem Wert. Eine Liste als Suchwert an einem Attribut
  mit Index ist `SCHEMA_VALIDATION_FAILED`.
- **`null` entfernt:** richtig, wie SPEC-440 Nr. 2 c) und der Double.
- **`ACCESS_DENIED` vor Typfehler bei der Auswahl:** ja. Weil der Adapter einen nicht bildbaren Wert als Text
  weitergibt, entscheidet die Prüfreihenfolge auch bei einem unbekannten Attribut. SPEC-287 und SPEC-496 bleiben gültig.
- **Port vollständig:** im Text ja. Der Bau zieht `Runtime.kt`, `signaturstand.txt`, `RuntimeSupport.kt`,
  `RuntimeScenarios.kt`, `RuntimeReadScenarios.kt` und `MemoryRuntime.kt` nach; der Double hält seinen Bestand heute als
  `TypedValue`. Die Sicht nennt keine Felder und bleibt unverändert.

## Summary

HIGH 0 · MEDIUM 1 · LOW 2 · INFO 0

## Verdikt

**Frei: nein, erst mit F-1.** Mit dem Wortlaut oben frei, ohne weitere Nachschau.

---

## Nachtrag zu r3

**Gegenstand:** `s-304-wertform-r3.patch` (1c9808ec), nur die Zusätze gegenüber r2 (ffeada28); angewendet auf
`5331c5129`, d-check ohne Befund, keine Tests.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | MEDIUM, blockiert | Schritt (2b) hat keinen Prüffall. `REG-E2E-012` prüft die abweichende `schemaVersion` nur bei `validate` und `evaluate`; `SEC-29` prüft die Gleichheitsauswahl ohne diese Eingabe. | SPEC-238 Nr. 3 c) (2b); SPEC-456 Nr. 1 | `REG-E2E-012` | ja, `REG-E2E-012` | Zusage ohne Prüfform |

**Wortlaut**, fertig in `s-304-wertform-r4.patch`, der r3 ersetzt. In `REG-E2E-012` am Ende der Spalte Ablauf:

> `findByAttribute` über ein Attribut mit Index mit abweichender `schemaVersion`, dasselbe durch einen Principal ohne
> Leseberechtigung für den Typ

und am Ende der Erwartung:

> ohne Leseberechtigung `ACCESS_DENIED`

**Ohne Befund**

- **Unbekannte `ruleId`:** Code, Stelle in der Reihenfolge und Negativfall sind eindeutig. Vor der Prüfung steht
  `object.read`. Dass Nr. 6 d) die Offenlegung nennt, genügt für
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), denn sie betrifft keine Objektwerte. Kein
  Ereignis nach Nr. 6 c) ist richtig, weil keine Regel einen Wert vergleicht.
- **Stelle von (2b):** Nach (1), (2) und (2a) erfährt ein Unberechtigter nichts über die Version. Bei einem
  pseudonymisierten Attribut ist die Abweisung nach SPEC-238 Nr. 3 e) auditiert.
- **Nicht deklarierter Typ mit leerem Text:** stimmt. Auch wer (1) besteht, endet in (2), weil ein nicht deklariertes
  Attribut als nicht lesbar gilt.

**Frei: r3 nein; r4 ja, ohne weitere Nachschau.**
