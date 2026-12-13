# Slice slice-408: Budget und offene Festlegungen der Betreiberbindung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** keine; die Aufnahme in eine Welle entscheidet der Planner.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) i) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Berührte Spec-Stellen:**
[SPEC-357](../../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)
(Nr. 1, 2, 2 a), 5, 6, 7 c)) · `SPEC-445` (`TRANSACTION_MAX_ATTEMPTS`) · `SPEC-441` Nr. 2 e).

**Verantwortlich:** Claude (Zweig `slice-408`).

**Autor:** Claude (Implementer, aus [slice-332](../done/slice-332-betreiberbindung-belegen.md) §3).
**Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Übernahme der Bindungen in `blf-security` folgt `SPEC-445`, und die Spezifikation legt fest, was die
Prüfung und die Übernahme heute ohne Festlegung tun. Die Punkte stammen aus §3 von slice-332 (E1 bis E13). Die Fälle,
die dort das Ist zu E6 außerhalb von `location` und zu E9 festschrieben, sind entfernt. Drei Fälle von slice-332 halten
eine Lesart und sind mit der Festlegung anzupassen: V9 (E6, einzelnes Surrogat in `location`), V7 (E12) und K2 (E13).

- E1 Abweichung: `AdoptOperatorBindings` wiederholt bei `CONFLICT` ohne Angabe höchstens dreimal, `SPEC-445` nennt 5;
  die Komposition der Referenzanwendung übergibt kein Budget.
- E2 Abweichung: Ein Budget unter 1 endet mit `IllegalArgumentException`, `SPEC-445` nennt
  `INSTALLATION_CONFIGURATION_INVALID`.
- E3 Lücke: Die Prüfung weist einen Endpunkt mit leerem Schema, leerem Host oder einem Port außerhalb von 1 bis 65535
  ab; `SPEC-357` Nr. 1 nennt allein `port: Int`.
- E4 Lücke: Wechselt an derselben `bindingId` Ziel, Adaptertyp oder Klasse der Erklärung, schreibt die Übernahme
  `WITHDRAWN` und `DECLARED`, bei geänderter Begründung `CHANGED`; `SPEC-357` Nr. 7 c) nennt „geänderte“ Erklärungen
  ohne diese Abgrenzung.
- E5 Lücke: Ob ein gesperrter Mandant Zugang zu einer Zielbindung erhält (`SPEC-357` Nr. 5 und 6); das Ist verweigert
  ihn.
- E6 Lücke: Die Prüfung weist jede Bindung ab, deren kanonisches JSON ein einzelnes Surrogat trägt, auch außerhalb der
  Werte, die `SPEC-357` Nr. 2 a) als kanonisches JSON belegt. Anzupassen: V9 in slice-332 verlangt die Abweisung für
  `location`.
- E7 Lücke: Eine Übernahme ohne `TargetRemovalParticipant` mit Zielpfad (Kennung ohne Stand in `removedBindingIds`,
  Entfernen einer Zielbindung) endet mit `PERSISTENCE_UNAVAILABLE`; eine Quellbindung mit leerer Liste
  `referenceSecretRefs` ist ungültig. Beides legt `SPEC-357` Nr. 2 nicht fest.
- E8 Lücke: `AdoptOperatorBindings.releaseClaims` weist eine Grenze unter 1 mit `IllegalArgumentException` ab;
  `SPEC-357` Nr. 2 a) nennt für den Löschlauf keine Grenze.
- E9 Lücke: Ein eigenes Quellprofil unter `csv`, `successfactors` oder einer Kennung ohne andere Zeichen als
  Leerzeichen (`isBlank`, auch die leere) verweigert `OperatorBindingValidation` mit `IllegalArgumentException`;
  `SPEC-357` Nr. 2 nennt die Kennungen vorbehalten, aber keine Folge.
- E10 Lücke: Ein `adapterType` oder eine `targetId` aus Leerzeichen gilt als nicht genannt, ebenso `scope` oder `name`
  einer `SecretRef` aus Leerzeichen; `SPEC-357` Nr. 2 sagt nicht, ob eine solche Angabe „nennt“.
- E11 Lücke: Nennen zwei Kennungen einer Übergabe dasselbe Ziel, ruft `AdoptOperatorBindings` den
  `TargetRemovalParticipant` für das Ziel einmal (`distinct()`); kein Fall prüft das, eine Mutation ohne `distinct()`
  bleibt grün. `SPEC-357` Nr. 4 sagt nicht, ob je Ziel oder je Kennung entfernt wird.
- E12 Lücke: `SPEC-357` Nr. 2 legt die Form einer `bindingId` fest und sagt zugleich, eine Kennung in
  `removedBindingIds` ohne übernommenen Stand, die kein Ziel nennt, bleibe ohne Wirkung. Das Ist weist eine Kennung
  unzulässiger Form dort mit `OPERATOR_BINDING_INVALID` ab. Anzupassen: V7 in slice-332.
- E13 Lücke: Ob derselbe Wert einer Bindung stets dieselbe gespeicherte Form hat (`settings` in anderer
  Einfügereihenfolge); `SPEC-357` Nr. 3 vergleicht nach `bindingId` und verlangt es nicht. Anzupassen: K2 in
  slice-332.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation; eine Lesart, die das Lastenheft berührt,
  geht als Frage an den Operator.
- Fälle zu den Zusagen, die slice-332 belegt — sie liegen dort.

## 2. Definition of Done

- [ ] E1 und E2: Budget nach `SPEC-445` in Übernahme und Komposition, mit Fall und Mutation.
- [ ] E3 bis E13: je Punkt ein Satz der Spezifikation mit Zeile in ihrer Historie oder eine Entscheidung des Architects
      mit Kennung; danach je Satz ein Fall und eine rot gesehene Mutation. V7, V9 und K2 in slice-332 folgen der
      Festlegung.
- [ ] `make gates` grün; die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) an der Closure.
- [ ] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-357`) | update | Festlegungen zu E3 bis E13 |
| `blf/core/blf-security/src/main/` | update | Budget nach `SPEC-445` und, was die Festlegungen verlangen |
| `referenzanwendung/src/main/` | update | Budget in der Komposition |
| Testquellen von `blf-security` und `blf-testing` | update | Fälle zu den neuen Sätzen |

## 4. Trigger

**Start** (`open` → `next`): Die Closure von slice-332 liegt vor, und kein Slice, der `AdoptOperatorBindings` ändert,
liegt in `in-progress/`.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die bestehenden E2E-Targets sind grün.

## 6. Risiken und offene Punkte

- Eine Festlegung zu E5 berührt die Sperre des Mandanten für Zielaufrufe außerhalb der Bindung — **Ausgang:** bei
  Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
