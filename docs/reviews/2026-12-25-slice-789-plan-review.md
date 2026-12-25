# Review-Report: Planreview slice-789 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-789 auf `main` `8274fd7c5`; verglichen mit den Zweigen der Slices in
`in-progress/`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-123 „Ausgewertete Regeln“, SPEC-388 Nr. 1 a) und d), SPEC-386, SPEC-404 Nr. 7;
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik);
Planwortlaute des Architects zu slice-303; Pläne slice-303, slice-523; `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** `EvaluatedStands` in `blf-engine` sammelt Validierungen und Modell. `ObjectMutationRights` trägt das
Modell nach einer Prüfung auf eigene Vorteile ein, abgeleitet aus Code und geprüften Handelnden. Die Neuberechnung nennt
ihre Regeln. Weder Vorschau noch Wächter geben Stände zurück; auf keinem Zweig ist davon etwas gebaut.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | V2 des Plans und V5 des Architects verlangen das Modell am Ereignis zu `ASSIGN_ROLE`. Diesen Aufbau gibt es nicht: Beim Zuweisen vergleicht die Schranke die Person selbst und fragt weder Modell noch Wächter; der einzige Aufruf von `check` liegt beim Beenden. Ein Eintrag wäre nach SPEC-123 falsch, denn kein Modell hat entschieden. | SPEC-123 a), SPEC-309 Nr. 3 h) | `AssignmentGate.kt` · „fun checkedAssignment“, „fun checkEnd“ | ja — V5 | Aufbau nicht herstellbar |
| F-2 | MEDIUM | Die Neuberechnung fehlt. Sie ruft den Wächter mit `RECALCULATION_WRITE`; ihr Ereignis nennt nur die rechnende Regel, das einer Abweisung gar keinen Stand. SPEC-123 a) verlangt das Modell „auch bei der Prüfung auf eigene Vorteile“, SPEC-388 Nr. 1 a) die Übernahme durch jeden Anwendungsfall. | SPEC-123 a) und c) | `RecalculationRightCheck.kt` · „fun passes“; `RecalculationRunner.kt` · „auditRejectedWrite“ | ja — V6 | Aufrufer fehlt |
| F-3 | MEDIUM | §1, §3 und §4 stehen vor der Festlegung: offene Frage, V3 „ein Eintrag je Objekt“, „Festlegung folgt“. Die freigegebene Spezifikation zählt je Attribut. Matrix und Satztabelle sind zu ersetzen. | SPEC-123 a), SPEC-388 Nr. 1 d) | Plan §1, §3, §4 | ja — Review | Plan überholt |
| F-4 | MEDIUM | Zwei gescheiterte Regeln desselben Pakets ergeben zwei gleiche Einträge (gleicher Stand, leere `matchedRuleIds`). `EvaluatedStands` hält Modelle in einer Menge; legt der Bau die Einträge der Vorschau dazu, fällt einer weg. Kein Fall zeigt das. | SPEC-388 Nr. 1 d) | `EvaluatedStands.kt` · „linkedSetOf“ | ja — V2 | Zusage ohne Zelle |
| F-5 | MEDIUM | Der Vertragsfall vergleicht Antworten des Wächters mit `==`. Mit dem neuen Feld scheitert daran eine eigene Umsetzung, die zulässig die leere Liste liefert. | SPEC-388 Nr. 1 a) letzter Satz | `RightsChangeGuardUnknownCases.kt` · „actual == row.expected“; `RightsChangeGuardContract.kt` | ja — V7 | Vertrag zu streng |
| F-6 | LOW | Der Start hängt an slice-303. Gemeinsam ist allein `AssignmentGate.kt`; Vorschau, Wächter und Objektbefehle brauchen nichts daraus. | Modul 5, Trigger | Plan §4 | ja — Review | Entflechtung |
| F-7 | LOW | Die Dateitabelle nennt `ObjectTransactions.kt`; die Stände trägt `ObjectMutationRights.kt` ein. Es fehlen `EvaluatedStands.kt` und die Neuberechnung. Rund 30 Dateien außerhalb des Hauptquelltexts bilden die geänderten Typen. | Modul 9, Schritt 4 | Plan §3 | ja — Übersetzung | Dateitabelle |

Eine Frage an den Architect gibt es nicht. Zu F-1 genügt seine Kenntnisnahme: V5 aus seinen Planwortlauten entfällt für
`ASSIGN_ROLE`; die Spezifikation bleibt.

## Wortlaut §1

> **Ziel:** Das Audit einer Änderung nennt jede Regel und jedes Berechtigungsmodell, nach denen das Framework auf eigene
> Vorteile geprüft hat, auch wenn es die Änderung abweist.
>
> **Ist:** Vorschau und Wächter geben die ausgewerteten Stände nicht zurück. Objektbefehle leiten das Modell aus Code
> und Handelnden ab; `END_ASSIGNMENT` und die Neuberechnung nennen es nicht.

Der Absatz „Offene Frage an den Architect“ entfällt. Ausschlüsse ergänzen:

> - Kein Eintrag bei `ASSIGN_ROLE`: Dort entscheidet kein Modell (SPEC-309 Nr. 3 h)).
> - Keine Stände von `DerivedEffectGuard` — slice-523 baut ihn.

## Wortlaut §2, Liefer-Punkte

> - [ ] **Prüfung:** Vorschau und Wächter nennen ihre ausgewerteten Stände, auch bei Abweisung und Abbruch (V1 bis V3,
>       V7).
> - [ ] **Ereignis:** Objektbefehl, `END_ASSIGNMENT` und Neuberechnung nehmen sie auf (V1, V3, V5, V6).

## Wortlaut §3

**Matrix**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Änderung einer Eingabe eines berechneten Attributs bei aktivem Modell, das es liest; drei betroffene Objekte, davon eines mit ruhender Beziehung; je Objektbefehl eines Principals und eines Prozesses | im Ereignis der Änderung genau ein Eintrag mit Stand und rechnender Regel und einer mit dem Modell; geordnet nach Paket und Version, neben den Validierungen | Unit, E2E | `evaluations` nennt allein Validierungen und Modell; ein Eintrag je Objekt oder Sicht |
| V2 | Vorschau mit Attributen aus zwei Paketen: eine Regel scheitert für ein Objekt, zwei desselben Pakets für jedes, eine rechnet mit fehlendem Wert; ein nicht ausgewähltes geht als Zwischenwert ein; ein ausgewähltes hat kein betroffenes Objekt; eines wird allein aus `baseline` gelesen | je ausgewertetem Attribut ein Eintrag; die überall gescheiterten zwei gleiche mit leeren `matchedRuleIds`; der Zwischenwert steht; die beiden letzten fehlen | Unit | gescheiterte Regel fehlt; gleiche Einträge zusammengelegt; ausgewähltes ohne Auswertung genannt; Zwischenwert fehlt |
| V3 | Abweisung mit `OWN_ADVANTAGE_REJECTED`; Vorschau endet nach dem ersten Attribut mit `LimitExceeded` bzw. `MissingInput`; Lesefehler nach und vor dem Anwenden des Modells (`POLICY_UNAVAILABLE`) | das Ereignis `REJECTED` nennt die bis dahin ausgewerteten Stände; vor dem Anwenden kein Modell | Unit | Einträge allein bei `Allow`; Abbruch ohne Einträge; Modell bei jedem `POLICY_UNAVAILABLE` |
| V5 | `END_ASSIGNMENT` bei aktivem Modell, ausgeführt und abgewiesen; ohne aktives Modell; auslösende Person ohne Identität und kein `unknown`; Gegenprobe `ASSIGN_ROLE` bei aktivem Modell | die ersten zwei nennen das Modell; die übrigen drei nennen keines | Unit | Modell fehlt; genannt ohne Anwendung |
| V6 | Neuberechnung bei aktivem Modell: geschrieben; teilweise gehalten; ganz abgewiesen; mehrere Prüfungen in einem Auftrag | jedes Ereignis nennt Regel und Modell, das Modell einmal; auch das der Abweisung | Unit | Modell fehlt; ein Eintrag je Prüfung; Abweisung ohne Einträge |
| V7 | Vertrag von Vorschau und Wächter: die ausgelieferte Umsetzung und das Double nennen ihre Stände; eine Umsetzung nennt keine | beide bestehen; eine Umsetzung, die einen nicht aktiven Stand nennt, fällt durch | Vertrag | Vergleich der ganzen Antwort; Feld ungeprüft |

V4 des Architects (`account`) steht in der Satztabelle als Ausnahme.

**Satztabelle**

| Satz | Ausgang |
|---|---|
| SPEC-123 a): Bestimmung vor dem Schreiben, einmal je Änderung und Attribut | V1, V2 |
| ebenda: Modell der Prüfung auf eigene Vorteile, einmal je Änderung | V1, V5, V6 |
| ebenda: „in wie vielen Prüfungen“ | Ausnahme: slice-523 (V4) |
| ebenda: `EVALUATE_RULE`; Funktionstrennungsregeln | Ausnahme: slice-303; slice-509 |
| SPEC-123 c): abgewiesene Änderung | V3, V5, V6 |
| SPEC-388 Nr. 1 a): `evaluations` an `Allow` und `Reject`; Übernahme; leere Liste zulässig | V1, V3; V5, V6; V7 |
| ebenda: unbekannte Antwort abgewiesen | Ausnahme: die Menge der Antworten ist im Bau geschlossen |
| SPEC-388 Nr. 1 d): je Attribut; Zwischenwert; gescheitert; Abbruch | V2; V3 |
| SPEC-404 Nr. 7 | Ausnahme: slice-523 |

**Dateitabelle**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `CalculatedValuePreview.kt`, `RightsChangeGuard.kt` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | `evaluations` ohne Vorgabewert; `MissingInput` und `LimitExceeded` tragen das Feld |
| `RuleGraphCalculationPreview.kt` (`blf-engine`) | update | `PreviewRule` nennt seinen Stand; Sammlung über alle Bilder |
| `ModelRightsChangeGuard.kt` (`blf-policy`) | update | Sammlung außerhalb von `outcome`, damit eine Ausnahme sie nicht verliert |
| `EvaluatedStands.kt`, `ObjectMutationRights.kt` (`blf-engine`) | update | Einträge der Antwort statt Ableitung aus Code und Handelnden; Einträge der Vorschau als Liste |
| `RecalculationRightCheck.kt`, `RecalculationRunner.kt`, `ObjectWriteBack.kt` (`blf-engine`) | update | V6 |
| `AssignmentGate.kt` (`open-iam-access`) | update | V5 |
| `CalculatedValuePreviewContract.kt`, `RightsChangeGuardContract.kt`, `RightsChangeGuardUnknownCases.kt`, `MemoryPreview.kt`, `MemoryRightsGuard.kt`, `MemoryUnknownCauses.kt` (`blf-testing`) | update | V7, Doubles |
| `ObjectMutationRightsOrderTest.kt` | update | erwartet `POLICY_UNAVAILABLE` ohne Modell; das gilt nur noch vor dem Anwenden (V3) |
| rund 30 Testdateien, die `RightsCheck` oder `PreviewResult` bilden | update | dieselbe Ursache: neues Feld |
| `docs/user/betrieb-audit.md`, `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Anleitung, Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 10 Kotlin-Dateien im Hauptquelltext, 6 im Testkit (Schätzung). Ein Schnitt ist nicht nötig. Wird es zu
viel, geht V6 als eigener Slice danach.

## Wortlaut §4

„Einplanung“ entfällt. **Start:**

> slice-434 liegt auf `main`. Kein Slice in `in-progress/` nennt in §3 `RuleGraphCalculationPreview.kt`,
> `ModelRightsChangeGuard.kt`, `ObjectMutationRights.kt`, `RecalculationRunner.kt` oder `AssignmentGate.kt` (Ort: die
> Pläne in `in-progress/`). slice-303 ist kein Vorgänger; wer als Zweiter auf `main` geht, führt in `AssignmentGate.kt`
> die Einträge des Kontexts und des Wächters zusammen, geordnet nach SPEC-123. Der Nutzer gibt den Bau eigens frei.

**Frühester Start:** nach slice-434. Der Zweig ändert zwei der betroffenen Testdateien, keine im Hauptquelltext.

## Nachträge an andere Pläne

- **slice-303:** in §4 slice-789 als Berührung führen, mit demselben Satz zu `AssignmentGate.kt`. In der Satztabelle
  „Modell an Rollenbefehlen“ auf „Modell an `END_ASSIGNMENT`“ kürzen.
- **slice-523:** V4 aufnehmen: „`account` registriert: dieselbe Regel in der Prüfung der Rechte und der Konten; ohne
  aktives Modell allein in der zweiten“ — je ein Eintrag, ohne Modell keines genannt. Rot: je Prüfung ein Eintrag;
  Stände von `DerivedEffectGuard` fehlen.

## Negativbefunde

- Die Form an den Verträgen ist festgelegt und reicht: `AuditEvaluation` liegt schon in `blf-api`.
- Ein Auftrag der Neuberechnung ruft keine Vorschau; dort kommt allein das Modell hinzu.
- Gespeicherte Form des Audits: unverändert, kein Migrationspaar.
- Bei `NO_EFFECT` eines Rollenbefehls entsteht kein Ereignis, also auch kein Eintrag.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Aufbau nicht herstellbar · Aufrufer fehlt · Plan überholt · Zusage ohne Zelle · Vertrag zu streng ·
Entflechtung · Dateitabelle

## Verdikt

**Baubar: ja, nach Einarbeitung** der Wortlaute. Ohne Schnitt, unabhängig von slice-303.
