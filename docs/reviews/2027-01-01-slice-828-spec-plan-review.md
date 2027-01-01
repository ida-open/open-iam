# Review-Report: slice-828, Plan und Spezifikation — 2027-01-01

**Review-Art:** Plan, dazu die geänderten Stellen der Spezifikation — gegen Lastenheft, Spezifikation, Sicht, ADRs und
den Code.

**Gegenstand:** Diff `dc1284aa9..1479f8b72`, Plan von slice-828, Änderungen an slice-539 und slice-540, `SPEC-279` Nr.
1, `SPEC-299` Nr. 2, 6 und 7, `SPEC-659` Nr. 4

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- Pläne slice-828, slice-539, slice-540
- [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)
- [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
  [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen),
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
- Spezifikation: `SPEC-646` bis `SPEC-648`, `SPEC-650` bis `SPEC-652`, `SPEC-658`, `SPEC-659`, `SPEC-299`, `SPEC-087`
- Open PEP, `spec/specification.md`, Abschnitte zum BLF-Profil, nur gelesen
- `AGENTS.md` (Hard Rules), `harness/conventions.md`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Ausgang eines abgewiesenen `open` ist nicht bestimmt. `SPEC-652` Nr. 3 a) nennt `REFUSED` allein für einen invalidierten Zugriff. Für eine abgelaufene Entscheidung und für `CONDITIONAL` ohne Nachweis gibt es keinen Code, und bei `DECISION_BINDING_MISMATCH` steht nicht, ob `open` `REFUSED` liefert oder wirft. Ebenso fehlt die Form, in der `report` `ENFORCEMENT_REPORT_STALE` meldet, obwohl es `AccessStatus` zurückgibt. Die Gegenseite des Testkits müsste das erfinden; ein Enforcement Point, der dagegen besteht, kann an `blf-decision` scheitern. Betroffen sind P-3, P-4, E-2 und E-4. | Reviewer-Skill, „unklare Fehlerbehandlung“; [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) h), [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `spec/specification.md` · „a) `open` prüft in einer Transaktion Bindung (SPEC-647 Nr. 4), `PERMIT`, `validUntil` > jetzt“ | nein | Ausgang einer Operation nicht bestimmt |
| F-2 | MEDIUM | `SPEC-659` Nr. 4 a) gibt dem Aufrufer zwei Mittel: einen Zugriff anfordern und lesen, ob er eröffnet ist. Damit sind zwei Fälle nicht herstellbar: `PEP-CT-03` braucht einen Bericht, den der Enforcement Point auf Anlass des Falls sendet, `PEP-CT-05` eine bestätigte Beendigung, deren Verifikation der Fall zurückhält und später zulässt. | `SPEC-299` Nr. 2 d) (3); [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) | `spec/specification.md` · „den Mitteln, einen Zugriff anzufordern und zu lesen, ob er eröffnet ist“ | nein | Mittel reicht für den Pflichtfall nicht |
| F-3 | LOW | Zwei Stellen sagen zum Geltungsbereich Verschiedenes: `SPEC-659` Nr. 1 und `SPEC-648` Nr. 6 kennen für diese Fälle und für `AccessDecisionPort` allein `blf-decision`, `SPEC-659` Nr. 4 b) jede Umsetzung beider Ports. | Maintainability | `spec/specification.md` · „die übrigen prüfen `blf-decision` mit der gebundenen Auswertung“ | nein | zwei Stellen derselben Festlegung ohne Abgleich |
| F-4 | LOW | T-3 verlangt feste Vektoren des Bindungsprüfwerts. Die Form von `validUntil` im kanonischen JSON (Nachkommastellen) legt `SPEC-647` Nr. 4 nicht fest; die Spezifikation kennt Millisekunden im Audit und sechs Stellen an anderer Stelle. Für den Enforcement Point ist der Wert undurchsichtig. | `SPEC-647` Nr. 4 | slice-828 §3 · „Bindungsprüfwert an festen Vektoren“ | nein | Kodierung nicht bestimmt |
| F-5 | INFO | Der Start hinter slice-661 ist nach dem Plan keine fachliche Bedingung. 661 ändert auch `.a-check.yml` nicht; nötig ist allein slice-824. | slice-828 §4 | slice-828 §4 · „Fachlich braucht er 661 nicht“ | nein | Reihenfolge ohne fachlichen Grund |
| F-6 | INFO | Kein `PEP-CT`-Fall prüft `requestInventory` und das Ende eines Zugriffs an `validUntil` ohne Mitteilung, die Open PEP zu Bestandsabgleich und Ablauf führt. Die Lücke bestand vor diesem Diff. | `SPEC-659` Nr. 3 | `spec/specification.md` · Tabelle `PEP-CT` | nein | Operation ohne Vertragsfall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Umfang der drei Ports für Open PEP | geprüft, ohne Befund: Jede Operation aus dessen Spezifikation ist enthalten, ebenso jeder Typ, den die Signaturen erreichen. `EnforcementPointPort` ruft die Verwaltung, nicht Open PEP. `DEC-CT-12`, `DEC-CT-14` und `PEP-CT-08` aus dessen Liste laufen erst mit 539 und 540 |
| Abhängigkeiten | geprüft, ohne Befund: `blf-testing` hängt allein von `blf-api` und `blf-model` ab; Tests gegen `blf-policy` liegen im Testquellsatz |
| Grenze ohne Umsetzung | geprüft, ohne Befund: Plan und `SPEC-659` Nr. 4 c) sagen, dass der Lauf `blf-decision` nicht belegt |
| [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) | geprüft, ohne Widerspruch: Ports in `blf-api`, serverseitige Bindung, keine Kante auf `blf-decision` |
| slice-539 und slice-540 | geprüft, ohne Befund: Abgegebene Teile sind dort ausgeschlossen, die Fälle laufen dort mit `blf-decision` erneut, beide warten auf 828 |
| Offenheit für die Umsetzung | geprüft, ohne Befund: Die Typen stehen wörtlich in der Spezifikation, und vor dem ersten Release ist eine Änderung zulässig |
| Zellen, Liefer-Punkte, Decken-Regel | geprüft: je Zelle eine Mutation, drei Liefer-Punkte, kein Verweis der Spezifikation nach unten |

Gesucht in der Spezifikation: `REFUSED`, `DECISION_BINDING_MISMATCH`, `ENFORCEMENT_REPORT_STALE`, `BlfException`,
`AccessDecisionPort`, `EnforcementPort`, `EnforcementPointNotifier`, `RFC 8785`, `RFC 3339`, `PEP-CT`, `DEC-CT`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Ausgang einer Operation nicht bestimmt · Mittel reicht für den Pflichtfall nicht ·
zwei
Stellen derselben Festlegung ohne Abgleich · Kodierung nicht bestimmt · Reihenfolge ohne fachlichen Grund · Operation
ohne Vertragsfall

## Verdikt

**Merge-blockierend:** ja, wegen F-1 und F-2. Beide sind in der Spezifikation vor dem Bau zu präzisieren.

**Übergabe:** Die Findings gehen an den Verfasser der Pläne, die Klassen zusätzlich in die Closure des Slice. Es folgt
höchstens eine Nachschau, sie prüft allein die blockierenden Findings.
