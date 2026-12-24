# Review-Report: SPEC-357 — Handelnder im Ereignis der Betreiberbindung — 2026-12-24

**Review-Art:** Spezifikation — Patch zu SPEC-357 Nr. 2 und Nr. 3 gegen Lastenheft, übrige Spezifikation, ADR und
Code; dazu die Zelle P9 und die Satztabellenzeile für `slice-602`.

**Gegenstand:** Patch des Architects gegen `main`, Commit `6d89b3191`; er lässt sich dort anwenden
(`git apply --check`, Exit 0).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Freigabeschlüssel)
- [SPEC-357](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
  [SPEC-368](../../spec/specification.md#spec-368--fehlercodes-zu-quellen-bestandsaufnahme-und-betreiberbindung),
  SPEC-300 Nr. 2 d), SPEC-336 Nr. 1 und Nr. 3, SPEC-382 Nr. 4, SPEC-402 Nr. 2 und Nr. 6
- [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1
- Code: `AdoptOperatorBindings.kt`, `OperatorBindingValidation.kt`, `MemoryOperatorBindings.kt`,
  `OperatorBindingScenarios.kt`

**Unabhängigkeit.** Die Empfehlung, der der Patch folgt, stammt aus dem Planreview zu `slice-602` und damit von
derselben Rolle im selben Kontext. Geprüft ist hier die Ausführung; ob die Entscheidung richtig ist, hat dieser Report
nicht unabhängig geprüft.

**Nicht gefahren.** Dieses Review liest allein. `make docs-check-host` hat nach eigener Angabe der Architect gefahren.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | **P9 lässt den Vertrag dort aus, wo das Double heute falsch ist.** `MemoryOperatorBindings.kt` schreibt jedes `REJECTED` ohne `changedBy` und damit immer mit dem Systemakteur. Das ist genau die vierte Mutation von P9. Im Vertrag laufen aber nur (a) und (b) mit `{ system, provisioning-worker }`; dort ist der Systemakteur richtig. **Szenario:** Double und jeder fremde Adapter bestehen den Vertrag, obwohl eine von U übergebene ungültige Liste im Audit „System“ nennt. | SPEC-357 Nr. 2 (neu) | P9, Spalte Teststufe; `MemoryOperatorBindings.kt` · `reject` | ja — `make contract-test` | Mutation ohne Zelle auf ihrer Stufe |
| F-2 | LOW | Der letzte neue Satz in Nr. 2 lässt offen, was wen ungültig macht („eine Übergabe, die kein Ziel entfernt, macht sie nicht ungültig“). Gemeint ist, dass die Angabe die Übergabe nicht ungültig macht. | — | Patch, Nr. 2, neuer Absatz | nein — Lesart | Mehrdeutiger Satz |
| F-3 | INFO | Die Lücke der Allowlist besteht wie vom Architect beschrieben (SPEC-336 Nr. 1 und Nr. 3). Einen passenden Träger gibt es: `slice-715` ändert laut Dateitabelle `TenantAllowlist.kt`. | SPEC-336, [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | Nebenbefund des Architects | nein — Lesart am Plan | Zusage ohne Träger |
| F-4 | INFO | Ein einzelnes Surrogat in `issuer` oder `principalId` bleibt ungeregelt. Der Auditschreiber weist es ab, die Übergabe endet mit `PERSISTENCE_UNAVAILABLE`, und der Zugang ist gesperrt. Das bestand schon vor dem Patch, und er ändert daran nichts. | SPEC-357 Nr. 2 und Nr. 3 | `AdoptOperatorBindings.kt` · `unavailable` | ja — Einheitsfall | Randwert ohne Festlegung |

## Wortlaut

**F-1, P9, Spalte Teststufe:** „Unit; `{ system, provisioning-worker }` in (a) und (b) sowie Principal U in (c) auch
Vertrag“. Im Bau-Hinweis dazu: „`reject` im Double übergibt `changedBy` an `record`; eine Verletzung ‚`actor` bei
`REJECTED` stets der Systemakteur‘ steht in `DrivingDefect.kt`.“

**F-2, SPEC-357 Nr. 2, letzter neuer Satz:** „Eine Angabe, die keinen nennt, steht nicht im Ereignis; entfernt die
Übergabe kein Ziel, bleibt sie trotz einer solchen Angabe gültig.“

**F-3, `slice-715` oder ein anderer benannter Slice:** „`actor` in `ALLOWLIST_CHANGE` ist `changedBy`, wenn es einen
handelnden Principal nennt, sonst `{ system, allowlist }`; Maßstab wie `SPEC-357` Nr. 2.“ Davor braucht SPEC-336
denselben Satz.

## Antworten zu den Fragen des Auftrags

1. **Widerspruchsfrei:** ja.
   - Lastenheft: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) legt den Handelnden
     dieser Übergabe nicht näher fest, und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m) nennt
     allein den
     Betreiber. Der Patch erweitert keine Zusage.
   - SPEC-300 Nr. 2 d) und SPEC-382 Nr. 4: `issuer = "system"` bleibt den Kontexten des Frameworks vorbehalten. Das
     `ACCESS_DENIED` dort gilt einem `SecurityContext`; dieser Port nimmt keinen. Dass die Übergabe gültig bleibt,
     widerspricht dem nicht.
   - SPEC-368: Der Code gilt weiter allein beim Entfernen eines Ziels.
   - SPEC-402: „`changedBy`, wo einer bekannt ist“ und `CAU-E2E-21` b) passen; den `actor` legen sie nicht fest.
   - [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1 behandelt „leer“ und
     `system` schon wie „fehlt“.
2. **Vollständig:** ja. Nr. 2 deckt `EXECUTED` und `REJECTED`, Nr. 3 verweist darauf, und keine weitere Stelle nennt
   den `actor` dieses Ereignisses. Die Definition von „nennt nichts“ gilt jetzt ausdrücklich für beide Felder und
   gleicht der Menge, die `isBlank()` in Kotlin erkennt.
3. **Decken-Regel:** eingehalten. Der Patch nennt weder ADR noch Slice, auch nicht in der Historie; deren Zeile
   verweist allein auf das Lastenheft.
4. **Code:** `applyLocked` setzt heute `changedBy ?: SYSTEM_ACTOR` und weicht damit bei leerer Angabe und Aussteller
   `system` ab. Diese Lücke schließt `slice-602`.
5. **P9 und Satztabelle:** richtig. (c) mit fehlendem Principal ergibt `OPERATOR_BINDING_INVALID`, wie es die Rangfolge
   verlangt, und jede der vier Mutationen macht mindestens einen Unterfall rot. Die Satztabellenzeile passt; offen ist
   allein die Stufe aus F-1.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen:** Mutation ohne Zelle auf ihrer Stufe · Mehrdeutiger Satz · Zusage ohne Träger · Randwert ohne
Festlegung

## Verdikt

**Nicht blockierend.** Kein Widerspruch zu Lastenheft oder ADR, kein Verstoß gegen die Decken-Regel, und die neue Zusage
hat mit P9 ihre Prüfform. Der Patch kann auf `main`; F-2 ist ein Satz und geht am besten im selben Zug mit, F-1 mit P9
in den Plan.

**Übergabe:** an den Architect (F-2, F-3) und den Planner (F-1), dieser Report.
