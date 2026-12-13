# Slice slice-409: Lücken der Auditprüfung und des Schlüsselbestands

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** keine; die Aufnahme in eine Welle entscheidet der Planner.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Berührte Spec-Stellen:** `SPEC-193` · `SPEC-222` Nr. 2 c), Nr. 4 b), e), Nr. 5 · `SPEC-236` Nr. 3 bis 5 und 7 ·
`SPEC-441` Nr. 2 g).

**Verantwortlich:** Claude (Zweig `slice-409`).

**Autor:** Claude (Implementer, aus
[slice-344](../done/slice-344-auditpruefung-und-schluesselbestand-belegen.md) §3). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Spezifikation legt fest, was die Prüfoperation und der Schlüsselbestand in `blf-security` heute ohne
Festlegung tun. Die Punkte stammen aus der Satztabelle von slice-344 (E1 bis E18); kein Fall dort hält ein Ist zu
ihnen fest.

- E1: Ein Signaturintervall von null oder darunter weist `StoredAuditVerifier` mit `AUDIT_CONFIGURATION_INVALID` ab;
  `SPEC-193` nennt allein die Obergrenze.
- E2: Bei einem Mandanten in `DELETED` endet das Fenster von `CHECKPOINT_OVERDUE` mit der Löschung, wenn sie zwischen
  zwei Prüfpunkten liegt; `SPEC-222` Nr. 3 und Nr. 4 b), f) sagen nicht, wie der Abstand dann gemessen wird.
- E3: Ist das jüngste Glied strukturell beschädigt, prüft die Prüfung am Kettenkopf allein die `auditId`; `SPEC-222`
  Nr. 4 b), e) sagt nicht, ob dort neben `HASH_MISMATCH` ein weiterer Befund steht.
- E4: Ein Prüfpunkt, dessen Kopf fehlt, ohne dass das Aufbewahrungsverfahren ihn entfernt haben kann (nach einem
  Prüfpunkt mit Position oder als jüngster), ergibt `CHECKPOINT_HEAD_MISMATCH`; zwei Prüfpunkte an derselben Position
  gelten als in Ordnung. `SPEC-222` Nr. 4 b) regelt allein den Kopf, den die Aufbewahrung entfernt hat.
- E5: Eine Signaturzeit außerhalb von RFC 3339 (Jahr über 9999 oder vor 0) ergibt `CHECKPOINT_SIGNATURE_INVALID`, ein
  lesbares Ereignis, dessen Hash sich nicht bilden lässt, `HASH_MISMATCH`; `SPEC-222` Nr. 4 e) nennt den strukturell
  beschädigten Eintrag, nicht diese.
- E6: Ein Ausweis mit `from` nach `to`, ein Prüfpunkt mit `sequence` von null oder darunter und eine `keyId`, die der
  Bestand eines Mandanten zweimal führt, ergeben `CHECKPOINT_SEQUENCE_GAP` bzw. `CHECKPOINT_SIGNATURE_INVALID`;
  `SPEC-222` Nr. 2 a), Nr. 5 und Nr. 6 legen die Form fest, nicht den Befund.
- E7: Nennt der Provider für `VAULT` einen Schlüssel anderen Zwecks oder führt der erfasste Stand die Kennung mit
  anderem Zweck, endet die Bindung des Siegels mit `PSEUDONYMIZATION_UNAVAILABLE`, und der Abgleich ersetzt die Zeile
  nicht; `SPEC-236` Nr. 5 und Nr. 7 a), d) nennen den Zweck nicht.
- E8: Der Abgleich ersetzt eine vorhandene Siegelzeile nicht durch einen Schlüssel ohne erfassten Stand; `SPEC-236`
  Nr. 7 d) verlangt allein „ohne erfasstes“ `retiredAt`, `revokedAt`, `compromisedFrom` oder `destroyedAt`.
- E9: Ein Rückschritt des erfassten Stands oder der Siegelzeile endet teils mit `IllegalArgumentException`, teils mit
  `false`; `SPEC-236` Nr. 4 b), c) und Nr. 7 d) nennen die Form der Abweisung nicht.
- E10: Die Bindung fragt `activeKeyId` nach `keys` ein zweites Mal und weist eine abweichende Antwort ab; `SPEC-236`
  Nr. 5 verlangt `retiredAt` „aus derselben Provider-Sicht“, ohne zu sagen, wann zwei Aufrufe dieselbe Sicht sind.
- E11: Eine `keyId` außerhalb der Form nach `SPEC-236` Nr. 3 vom Provider macht die Bindung unmöglich; Nr. 5 nennt
  diesen Fall nicht als „nicht bestimmbar“.
- E12: Der erfasste Stand verlangt `version` 1 beim Anlegen und genau eins mehr je Fortschreibung; `SPEC-236` Nr. 4 c)
  nennt Compare-and-Set auf `version` ohne Schritt.
- E13: Das Fortschreiben eines `VAULT`-Schlüssels sperrt die Siegelzeile ausschließlich; `SPEC-236` Nr. 7 d) sagt das
  für die Änderung der Zeile, nicht für den Schlüssel.
- E14: Ein Wechsel von Zweck oder Kennung zwischen erwartetem und neuem Stand und das Erfassen von Aktivierung und Marke
  in einem Schritt werden abgewiesen; `SPEC-236` Nr. 4 b) nennt beides nicht.
- E15: Der Schlüsselbestand weist den Geltungsraum `INSTALLATION` mit `ScopeViolation` ab; `SPEC-441` Nr. 2 g)
  schränkt dort den Mandanten nicht ein.
- E16: Ein beschädigter jüngster Prüfpunkt zählt mit seiner `sequence` als vorhanden für `CHECKPOINT_NEWEST_MISSING`;
  `SPEC-222` Nr. 4 e) sagt nicht, ob er „vorhanden“ ist.
- E17: Der Abgleich ersetzt die Siegelzeile nicht durch dieselbe `keyId` mit späterem `validFrom`; `SPEC-236` Nr. 7 d)
  verlangt allein das spätere `validFrom` und nennt nicht, ob ein Schlüssel zwei Gültigkeitsbeginne haben kann.
- E18: Die unterlegene Erstbindung des Siegels wird einmal wiederholt und endet bei erneutem Scheitern mit
  `PSEUDONYMIZATION_UNAVAILABLE`; `SPEC-236` Nr. 7 b) verweist dafür auf `SPEC-237` Nr. 4, `SPEC-441` Nr. 2 e) lässt
  den Anwendungsfall bis `TRANSACTION_MAX_ATTEMPTS` wiederholen. Die Bindung endet mit `CONFLICT` (Lesart L8); kein
  Anwendungsfall in `blf-security` ruft sie, und keiner legt fest, wer die Grenze auf eine Wiederholung hält.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation; eine Lesart, die das Lastenheft berührt,
  geht als Frage an den Operator.
- Fälle zu den Zusagen, die slice-344 belegt — sie liegen dort.

## 2. Definition of Done

- [ ] E1 bis E18: je Punkt ein Satz der Spezifikation mit Zeile in ihrer Historie oder eine Entscheidung des Architects
      mit Kennung; danach je Satz ein Fall und eine rot gesehene Mutation, oder die Umsetzung folgt dem Satz.
- [ ] Die Lesarten L1 bis L8 aus §3 von slice-344 sind bestätigt oder durch einen Satz der Spezifikation ersetzt; die
      Fälle dort folgen.
- [ ] `make gates` grün; die Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) an der Closure.
- [ ] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-193`, `SPEC-222`, `SPEC-236`) | update | Festlegungen zu E1 bis E18 |
| `blf/core/blf-security/src/main/` | update | was die Festlegungen verlangen |
| Testquellen von `blf-testing` | update | Fälle zu den neuen Sätzen |

## 4. Trigger

**Start** (`open` → `next`): Die Closure von slice-344 liegt vor, und kein Slice, der `blf-security` ändert, liegt in
`in-progress/`.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die Durchstiche sind grün.

## 6. Risiken und offene Punkte

- Eine Festlegung zu E2 berührt `SPEC-301` Nr. 5 (Löschlauf) — **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
