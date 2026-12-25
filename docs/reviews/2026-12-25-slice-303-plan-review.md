# Review-Report: Planreview slice-303 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-303 auf `main` `2c653cfc4`, gegen `542b907ef` abgeglichen;
Zweige slice-296 `cdc50b01c`, slice-434 `9a57481d9`, slice-775 `de35dbae9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-123 „Ausgewertete Regeln“, SPEC-386 Nr. 4 f), SPEC-388 Nr. 1, SPEC-401 Nr. 3, SPEC-456,
SPEC-461 Nr. 4, SPEC-462 Nr. 3, SPEC-466 (`REG-E2E-013`);
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md); `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:**

- `DECIDE` ganz: Lesen, Typprüfung, Auswertung im Prozessschritt, `decisionId`, Resultat an der Instanz, `BRANCH`,
  Standwahl.
- Die Abweisung unzulässiger pseudonymisierter Attribute im `when` (slice-614) und das Audit einer gescheiterten Ladung
  im Schritt (`ProzessLadeauditDurchstichTest`).
- `evaluations` mit Validierungen und Berechtigungsmodell an Objekt- und Relationsbefehlen, auch aus einem Prozess
  (slice-302, slice-696).

Es fehlen drei Dinge: `REQUEST_ACTION`, die `EVALUATE_RULE` der Instanz in `evaluations` und die Stände der Vorschau.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan beschreibt überwiegend Gebautes und hat außer V1 keine Zelle und keine Satztabelle. Von drei Liefer-Punkten bleiben zwei Teilsätze übrig. | Modul 5, Ziel-Form Slice | Plan §2, §3 | ja — `git grep` | Plan hinter dem Bestand |
| F-2 | MEDIUM | V1 ist ein eigener Slice. Die Vorschau ruft der Wächter in `blf-policy`; weder `PreviewResult` noch `RightsCheck` geben die ausgewerteten Stände zurück. Beide Formen stehen wörtlich in der Spezifikation, zwei Vertragssätze und rund zwanzig Testdateien benutzen sie. | SPEC-388 Nr. 1 a), d) | Plan §3 · V1; `RightsChangeGuard.kt`, `CalculatedValuePreview` | ja — `git grep` | Lieferwerte vermengt |
| F-3 | MEDIUM | Ein Befehl kann die früheren `EVALUATE_RULE` nicht nennen: `ProcessCommandContext` führt allein die letzte `decisionId`. Seine Felder stehen wörtlich in SPEC-401 Nr. 3. Das Feld fehlt im Plan, ebenso `AssignmentGate`: `ASSIGN_ROLE` und `END_ASSIGNMENT` schreiben ihr Audit dort und nennen gar keine `evaluations`. | SPEC-123 „Ausgewertete Regeln“ a), b) | `Process.kt` · „class ProcessCommandContext“; `AssignmentGate.kt` · „private fun event“ | ja — D1 bis D3 | Schreibweg übersehen |
| F-4 | MEDIUM | Der Start hängt an slice-615 und slice-635, braucht aber keinen von beiden. Beide ändern nur dieselben Dateien. Dadurch wartet auch slice-646, dessen Gegenstand (`REJECT`, `DECIDE`) schon gebaut ist. | — | Plan §4 | ja — `git grep` | Unnötige Bedingung |
| F-5 | LOW | „Der gemeinsame Kern liefert die normierte `REQUEST_ACTION`-Wirkung“ und der „geordnete Wirkungsbeleg“ haben im Prozess keinen Verbraucher: Die Instanz hält allein Treffer und `decisionId`. `effects` braucht erst `evaluate` in slice-304. | SPEC-461 Nr. 5, SPEC-456 Nr. 3 | Plan §2 | nein — Review | Code ohne Verbraucher |

## Schnitt

| Slice | Inhalt | Start |
|---|---|---|
| slice-303 | `REQUEST_ACTION` im Prozessschritt; `EVALUATE_RULE` der Instanz in `evaluations` jedes Prozessbefehls; `REG-E2E-013`, Prozessteil | nach slice-296, slice-775 und slice-434 |
| neu (V): „Stände der Vorschau und des Modells im Audit nennen“, `wave-004-kern` | V1, dazu das Berechtigungsmodell an `ASSIGN_ROLE` und `END_ASSIGNMENT` | nach slice-303; eigenes Planreview |
| slice-304 | `effects` je zutreffender Regel, dazu der Kern dafür | wie bisher |

## Fragen an den Architect

1. **Vor slice-303:** Wie erreichen die früheren Auswertungen den Handler? Empfehlung, SPEC-401 Nr. 3: Feld
   `evaluations[]` an `ProcessCommandContext`, dazu in a):

   > `evaluations` nennt je vor dem Befehl ausgeführtem `EVALUATE_RULE` der Instanz einen Eintrag nach SPEC-123, bei
   > der Standwahl den Resultaten des gewählten Kandidaten entnommen; der Handler nimmt sie in jedes Ereignis des
   > Befehls auf, auch in eine Abweisung.

2. **Vor V:** Wie nennt die Prüfung ihre Stände, und was zählt als eine Auswertung? Empfehlung: `evaluations[]` an
   `PreviewResult.Values` und an beiden Formen von `RightsCheck`, dort samt dem Modell; je Objekt und berechnetem
   Attribut ein Eintrag, gleich wie oft die Vorschau es vorher, nachher und ohne ruhende Beziehungen rechnet.

## Wortlaute

**§1, Ziel:**

> **Ziel:** Ein Prozess wertet mit `EVALUATE_RULE` auch eine Regel `REQUEST_ACTION` aus und verzweigt danach. Das
> Audit jedes Befehls, den ein Prozess ausführt, nennt die Regeln, die er davor ausgewertet hat, mit ihrer
> `decisionId`.
>
> **Ist:** `DECIDE` ist angebunden. `REQUEST_ACTION` weist das Lesen des Pakets ab. `evaluations` nennt an einem
> Prozessbefehl allein Validierungen und Berechtigungsmodell, an `ASSIGN_ROLE` und `END_ASSIGNMENT` nichts.

**§1, Abgrenzung, neu:**

> - Keine `effects` und kein Decision Trace nach außen — slice-304; der Prozess hält allein Treffer und `decisionId`.
> - Keine Stände der Vorschau und kein Modell an den Rollenbefehlen — V; dafür ändern sich zwei Port-Verträge.

**§2, Liefer-Punkte:** ersetzen

> - [ ] **Wirkung:** Eine Regel `REQUEST_ACTION` ist im Paket zulässig und im Schritt auswertbar; sie schreibt nichts.
> - [ ] **Audit:** Jedes Ereignis eines Prozessbefehls nennt die vorher ausgeführten `EVALUATE_RULE` der Instanz.

**§3, Matrix:** V1 streichen, neu

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R1 | Paket mit `REQUEST_ACTION`: gültig, mit und ohne `when`; `action` leer, mit 65 Zeichen, mit unzulässigem Zeichen; Feld `decision` daneben; `when` nicht `BOOLEAN`; `when` mit unzulässig verwendetem pseudonymisiertem Attribut | gültig gelesen; sonst `RULE_PACKAGE_REJECTED` mit Regel und Feldpfad | Unit | Form ungeprüft; `when` ohne Typprüfung |
| R2 | `EVALUATE_RULE` nennt `REQUEST_ACTION`; nennt `REJECT` bzw. `SET_CALCULATED_ATTRIBUTE`; Regel eines anderen Typs | zulässig; je `PROCESS_DEFINITION_INVALID` | Unit | jede Wirkung zulässig |
| R3 | `REQUEST_ACTION` mit `when` wahr, falsch, ohne Wert, ohne `when`; danach `BRANCH` | trifft zu, nicht, nicht, zu; der Weg folgt; `decisionId` an der Instanz; keine Version, keine Zeile der Outbox, kein Auftrag, kein Audit aus der Auswertung | Unit, E2E | fehlender Wert trifft zu; Auswertung erzeugt eine Wirkung |
| D1 | zwei `EVALUATE_RULE`, eine zutreffend, danach je `CREATE_OBJECT`, `UPDATE_OBJECT`, `CREATE_RELATION`, `DELETE_RELATION`, `ASSIGN_ROLE`, `END_ASSIGNMENT`; ein dritter Regelschritt hinter dem Befehl | zwei Einträge mit Paket, Version und eigener `decisionId`; `matchedRuleIds` nennt die zutreffende, sonst leer; der dritte fehlt; Reihenfolge nach SPEC-123 | Unit | nur der letzte Schritt; nur zutreffende; Rollenbefehle ohne Einträge |
| D2 | derselbe Befehl wird abgewiesen: Validierung, eigener Vorteil; zwei Versuche | jedes Ereignis `REJECTED` nennt dieselben Einträge | Unit | Einträge allein bei `EXECUTED` |
| D3 | Standwahl: N wirkt; Rückgriff auf O | die Einträge gehören zum gewählten Kandidaten und gleichen den Resultaten der Instanz | Unit | Resultate des gelaufenen Wegs; Resultate von N nach dem Rückgriff |
| D4 | `REG-E2E-013`, Prozessteil: Befehl nach `EVALUATE_RULE` unter zwei Validierungspaketen und einem Modell; danach ein neuer Stand des Prozesspakets | das Ereignis nennt alle Stände und die `decisionId`; das frühere nennt weiter den früheren Stand; kein Attributwert | E2E | `evaluations` ohne den Regelschritt; Stand zur Lesezeit bestimmt |

**§3, Dateitabelle:** ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RulePackage.kt` (`blf-model`), `RuleChecker.kt` (`blf-rules`), `ProcessStepEvaluation.kt` (`blf-engine`) | update | R1 bis R3 |
| `Process.kt` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | Feld an `ProcessCommandContext` |
| `ProcessKernel.kt`, `ProcessCommandStep.kt` (`blf-process`) | update | Einträge aus den Resultaten der Instanz bzw. des Kandidaten |
| `ProcessCommandChecks.kt`, `ObjectTransactions.kt` (`blf-engine`), `AssignmentGate.kt` (`open-iam-access`) | update | Einträge in jedes Ereignis |
| Einheitsfälle dieser Module; neue Durchstichklasse | update / neu | R1 bis R3, D1 bis D4 |
| `docs/user/regelpakete.md`, `docs/user/betrieb-audit.md` | update | `REQUEST_ACTION`; was `evaluations` bei einem Prozess nennt |
| `tools/repo/process-proof/soll.tsv`, `harness/sensors/`, `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Sollform, Beschreibung der neuen Fälle, Matrix, Stempel |

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-461` Nr. 1 und 4 zu `REQUEST_ACTION` | R1, R3; zu `DECIDE` gebaut |
| `SPEC-461` Nr. 5: `effects` | Ausnahme: slice-304 |
| `SPEC-462` Nr. 3 Satz 1 bis 3 | R2, R3 |
| `SPEC-123` „Ausgewertete Regeln“ a): `EVALUATE_RULE` der Instanz | D1 bis D3 |
| ebenda: Bestimmung vor dem Schreiben; Modell an Rollenbefehlen | Ausnahme: V |
| ebenda: Funktionstrennungsregeln | Ausnahme: slice-509 |
| ebenda b), c) | D1, D2 |
| `REG-E2E-013` | Prozessteil D4; Objektteil gebaut (`ValidierungDurchstichTest`) |
| DoD Wirkung / Audit | R1 bis R3 / D1 bis D4 |

**§4, Start:**

> slice-302 und slice-566 liegen in `done/`. slice-296, slice-775 und slice-434 liegen auf `main`. Der Architect hat
> Frage 1 beantwortet, und der Satz steht in der Spezifikation. Kein Slice in `in-progress/` nennt in §3
> `ProcessStepEvaluation.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in `in-progress/`).
> slice-615 und slice-635 sind keine Vorgänger: Wer von den dreien später kommt, gleicht `RuleChecker.kt` und
> `ProcessStepEvaluation.kt` ab. Der Nutzer gibt den Bau frei.

**slice-646, §4, Start:**

> Keine offene Bedingung: slice-302 liegt in `done/`, und `DECIDE` ist angebunden. Der Nutzer gibt den Bau frei.

**slice-304:** Lieferwert „`effects`“ und seinen Kern ausdrücklich aufnehmen. **slice-645:** Verweis zu den Ständen der
Vorschau von slice-303 auf V ändern. **`wave-004-kern`:** slice-615 und slice-635 als Vorgänger von slice-303 streichen,
V aufnehmen, slice-646 ohne Vorgänger.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| slice-312, slice-304 nach slice-303 | Reihenfolge bleibt sinnvoll; sie folgt aus gemeinsamen Dateien |
| Ladeaudit am Prozessschritt | gebaut; kein Punkt der DoD mehr nötig |
| slice-641, slice-642, slice-767, slice-699 | gemeinsame Dateien im Prozesskern, keine fachliche Abhängigkeit |
| Größe | etwa 9 Dateien im Hauptcode, ein Lauf |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Plan hinter dem Bestand · Lieferwerte vermengt · Schreibweg übersehen · Unnötige Bedingung · Code
ohne Verbraucher

## Verdikt

**Baubar:** in der heutigen Fassung nein. Geschnitten ja, sobald F-1 bis F-4 eingearbeitet sind, der Architect Frage 1
beantwortet hat, slice-296, slice-775 und slice-434 auf `main` liegen und der Nutzer den Bau freigibt. Eine Nachschau
ist nicht nötig, wenn die Wortlaute unverändert übernommen werden und der Architect der Empfehlung folgt.
