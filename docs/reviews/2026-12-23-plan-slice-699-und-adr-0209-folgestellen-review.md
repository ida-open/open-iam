# Review-Report: Plan slice-699 und Folgestellen zweier Entscheidungen — 2026-12-23

**Review-Art:** Plan — Slice-Pläne gegen Spezifikation und Entscheidungen, vor `next/`.

**Gegenstand:** Zweig `plan-start`: `8326da18e` (slice-699 ganz, Änderungen in slice-616, 651 und 696, `wave-004-kern`,
Roadmap) und `b386728a0` (Änderungen in slice-541, 658, 659, 660, 675 und 695, `wave-016`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) mit R1 bis R15,
  [ADR-0209](../plan/adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md)
- Lastenheft 0.129.0, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- SPEC-123, SPEC-124, SPEC-401 Nr. 4 a) bis k), SPEC-402 Nr. 7 d) und e), SPEC-674 Nr. 3, SPEC-675 Nr. 5 d), SPEC-677
  Nr. 7 f), SPEC-679 Nr. 3, `POL-E2E-064`, `PRV-CT-179`, am Stand `efb641a81`

**Vorgehen:** Jeder Fall der ADR, jeder Satz in SPEC-401 Nr. 4 k) und jeder Teilfall von `PRV-CT-179` ist einer Zelle
zugeordnet. Danach je Zelle geprüft, ob der Aufbau herstellbar ist und die Mutation sie rot macht. Nichts ist
ausgeführt.
Die Lesart zu Z6 klärt der Architect; sie ist nicht Gegenstand.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | R15 (d) erwartet „Rolle endet“. Das ergibt der Text nicht: O liest dort eine offene Position, der erste Punkt der Ausgänge gilt nicht, und der nächste Befehl von O ist die Zuweisung, kein Entzug. Es bleibt der dritte Punkt, also `FAILED` mit `PROVENANCE_MISSING`. Die ADR nennt für (d) auch nur „keine Zuweisung nach dem alten Wert“ | SPEC-401 Nr. 4 k) (5), Nr. 4 a) (5) und g) | slice-699 §3 | ja, Zelle | Erwartung gegen den Text |
| F-2 | MEDIUM | Z7 lässt `REJECTED_FALLBACK` auch „bei `RETURN_LIMIT` nach (7)“ vorgehen. Wird an einem späteren Schritt allein wegen der Sperre ausgelassen, ist kein neuer Fehler da; der Text nennt dort `RETURN_LIMIT` mit `omitted`. Wer Z7 baut, schreibt den falschen Grund ins Audit | SPEC-123, SPEC-401 Nr. 4 k) (7) | slice-699 §3 | ja, Zelle | Erwartung gegen den Text |
| F-3 | MEDIUM | Der zweite Fall in (1) hat für ein nach d) gewähltes O keine Zelle: N nützt U, O wird aus einem anderen Grund abgewiesen, danach folgt ein Entzug. R5 (b), in der Satztabelle dafür genannt, wählt N und prüft O nicht. slice-696 verweist genau diesen Fall (W5 mit folgendem Entzug) hierher. Gälte k) nur für ein nach c) gewähltes O, bliebe alles grün, und der Entzug bliebe aus | SPEC-401 Nr. 4 k) (1) | slice-699 §3 | ja, Mutation | Satz ohne Zelle |
| F-4 | MEDIUM | Die Mutation in R9b wird im naheliegenden Aufbau nicht rot. O nimmt die Urheber aus dem neuesten Stand der Träger; hat U die Angabe geändert, die auch O liest, steht U schon bei O. „Nur die Urheber von O zählen“ ändert dann nichts. Z3 nennt den richtigen Fall, aber nicht, wie U allein zu N kommt | SPEC-401 Nr. 4 a) und d), SPEC-402 Nr. 7 d) | slice-699 §3 | ja, Mutation | Orakel |
| F-5 | LOW | `EVALUATION_BUDGET_EXCEEDED` und „die von O nicht“ haben keine Zelle | SPEC-401 Nr. 4 k) (1) | slice-699 §3 | ja, Zelle | Satz ohne Zelle |
| F-6 | LOW | slice-303 und 530 nennen ebenfalls `ProcessKernel.kt`, slice-625 `OriginalState.kt`. Der Start schließt allein slice-642 und 648 aus | — | slice-699 §4 | nein, Review | Parallele Läufe |
| F-7 | LOW | In slice-696 gilt die Einschränkung auch für D1: Eine Abweisung je Versuch gibt es nach slice-699 nur ohne folgenden Entzug. Ebenso für die E2E-Läufe von A1 und A2 mit verletzter Validierung | SPEC-401 Nr. 4 k) | slice-696 §3 | nein, Review | Übergang |
| F-8 | LOW | Bis slice-695 tragen auch Aufträge einer Übernahme `adoption` falsch. Vergliche eine Fachdomäne schon vorher allein Aufträge mit `adoption`, prüfte sie keine Übernahme gegen die Freigabe. Der Plan sagt nicht, dass bis dahin jeder Auftrag verglichen wird | SPEC-675 Nr. 5 c) (2) | slice-541 §3 | ja, Zelle | Übergang |

F-1 bis F-4 sind vor `next/` von slice-699 zu beheben. F-8 gehört vor `next/` von slice-541, die übrigen gehen mit dem
nächsten Nachzug mit. Keiner verlangt einen anderen Schnitt.

**Klasse „Satz ohne Zelle“:** Sie trat schon in den Berichten zu slice-688 bis 698 auf. Verlangt ist deshalb die ganze
Abdeckung: SPEC-401 Nr. 4 k) (1) bis (7) ist hier vollständig durchgesehen; offen sind allein F-3 und F-5.

## Korrekturen

**F-1,** slice-699, R15, Erwartung:

> (a) Rolle endet; (b) keine Zuweisung nach dem alten Wert, Rolle endet; (c) die Wahl nach c) gilt; (d) keine Zuweisung
> nach dem alten Wert, `FAILED` mit `PROVENANCE_MISSING` wie in slice-641

**F-2,** slice-699, Z7:

- Klasse: „Audit: Weiterlaufen bei hinzugekommener Identität, bei gleichen Kandidaten, am Regelschritt, nach (5), beim
  Wegwechsel aus R11; der spätere Schritt aus R11, den allein die Sperre auslässt“.
- Erwartung, am Ende: „; der spätere Schritt aus R11 nennt `RETURN_LIMIT` mit `omitted`, ohne `rejectedCode`“.
- Mutation, am Ende: „; der spätere Schritt nennt `REJECTED_FALLBACK`; `omitted` fehlt bei `RETURN_LIMIT`“.
- §4, Rückführung „zu groß“, nach „Der Wegwechsel (R11“: „und sein Teil von Z7“.

**F-3,** slice-699, neue Zelle nach Z7:

| Z8 | N nützt U, der Eintrag von U steht allein in einem Stand, den nur N liest; O verletzt eine Validierung (W5 aus slice-696); danach folgt ein Entzug. Eigener Lauf: kein Entzug danach | ausgelassen, weiter, `rejectedCode = VALIDATION_RULE_REJECTED`; ohne Entzug gescheiterter Versuch mit dem Fehler von O | Unit | k) gilt allein für ein nach c) gewähltes O; `rejectedCode` nennt den Fehler von N |

Satztabelle: „(1): O gewählt und abgewiesen; gleiche Kandidaten mit eigenem Vorteil | nach c) R9, nach d) Z8; R9, R9a“;
„(1): N abgewiesen, O ungeprüft ausgelassen | R5 (b)“. Größe: 26 Zellen. Zuordnung zur DoD und Testklasse:
Z8 ergänzen (Weiterlaufen: „Z1 bis Z6, Z8“).

**F-4,** slice-699:

- R9b, Mutation: „der eigene Vorteil von O beendet die Instanz sofort; der Versuch trägt den Fehler von O“.
- Z3, Klasse, am Anfang: „Ein Dritter ändert die Angabe, sodass N über einen anderen Weg zum selben Schritt führt und
  dort scheitert; auf diesem Weg liest allein N eine Position, die U geschrieben hat.“ Danach wie bisher.
- Z3, Klasse, am Ende: „; ebenso mit `REPLACE_RELATION` als letztem Entzug“.

**F-5,** slice-699, R4:

- Klasse, am Ende: „; ebenso `EVALUATION_BUDGET_EXCEEDED` auf N. Eigener Lauf: Auch die Auswertung von O scheitert“.
- Erwartung, am Ende: „; scheitert auch O, ein gescheiterter Versuch“.
- Mutation, am Ende: „; allein `EVALUATION_ERROR` löst aus; O wird trotz gescheiterter Auswertung verwendet“.

**F-6,** slice-699 §4, statt „ändern dieselben Dateien; dieser Slice läuft nicht neben ihnen.“:

> ändern dieselben Dateien. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessCommandStep.kt`,
> `ProcessKernel.kt`, `ProcessWegwechsel.kt` oder `OriginalState.kt`.

**F-7,** slice-696 §3, statt „In B3, W2, W5, D2a, D2c und D2g folgt auf dem Weg von O kein Entzug“:

> In B3, W2, W5, D1 (Abweisung), D2a, D2c, D2g und den E2E-Läufen von A1 und A2 mit verletzter Validierung folgt auf dem
> Weg von O kein Entzug

**F-8,** slice-541 §3, nach „wahr wird es mit slice-695.“:

> Bis dahin vergleicht die Fachdomäne bei `create` jeden Auftrag einer übernommenen Ressource mit der Freigabe.

## Antworten

1. **slice-699, Abdeckung:** R1 bis R15 der ADR, R9a und `POL-E2E-064` (D1) haben je einen Träger in der verlangten
   Stufe; `REQUEST_ASSIGNMENT` aus R8 trägt slice-616 (S5). Herstellbar sind alle Aufbauten außer der Erwartung in
   R15 (d). R9a ist herstellbar: O und N sind gleich, und U steht im Träger der Abteilung.
2. **Größe und Teilung:** Ein Slice trägt. Die Begründung stimmt: Ohne Kennzeichen hält der Eintrag fest, was O ergab,
   am Feld steht aber der alte Wert. O und N weichen dann ab, N wirkt, und eine dritte Person erhielte eine Rolle nach
   dem alten Wert. Heute verhindert das `FAILED`. Die genannte Naht am Wegwechsel ist sicher, weil es dort bis zum
   zweiten Teil beim gescheiterten Versuch bleibt.
3. **Reihenfolge und Release:** richtig. slice-641 bringt slice-633 und 635 als Vorgänger mit. slice-648 darf davor oder
   danach laufen; R15 (d) hängt mit F-1 nicht mehr daran. Die Release-Bedingung in der Roadmap nennt den Grund richtig;
   slice-616 liegt über `wave-005-iam` hinter slice-699.
4. **slice-696:** B3, W2, W5, D2a, D2c und D2g sind mit der Einschränkung herstellbar, und ihre Mutationen bleiben rot.
   In W5 gilt ohne Entzug der Fehler von O, wie erwartet. W1, W3 und W4 bleiben gültig, weil d) k) vorgeht und ein
   Ausfall ausgenommen ist. Zu ergänzen ist F-7.
5. **`PRV-CT-179`:** vollständig verteilt.

   | Teil | Träger |
   |---|---|
   | Fremdes Objekt, beide Zeitpunkte; Entzug nach `ADOPTED` | EA-33; EA-34 |
   | Freigabe nennt z; Abbruch und neue Freigabe | EA-35 |
   | Eigene Ressource, sechs Teilfälle | slice-659, fünf Zellen |
   | Neustart vor der erweiternden Entfernung | slice-658; ohne sie EA-36 |
   | `adoption` wahr an jedem Auftrag; `iam` | EA-37; U-70 |

   Der Neustart liegt in slice-658 richtig: Eine erweiternde Entfernung nach dem Marker gibt es vorher nicht, und EA-36
   prüft dasselbe Festhalten des Eigentums schon in slice-695.
6. **`adoption` bis slice-695 falsch:** sicher, wenn F-8 dasteht. `iam` bleibt danach falsch, kein Release liegt
   dazwischen, und kein Auftrag aus der Zwischenzeit muss umgeschrieben werden.

## Negativbefunde

- V4 in slice-651 und Z6 in slice-699 widersprechen sich nicht; die Lesart selbst prüft der Architect.
- M-13 in slice-675 ist ohne Übernahme herstellbar und kollidiert nicht mit EA-33.
- Die Zellen in slice-659 setzen Ablösung und erneute Übernahme voraus; beides entsteht dort.
- Die übrigen Mutationen in slice-699 und die der neuen Zellen in slice-658, 659, 660, 675 und 695 treffen ihre Zelle.

## Verdikt

- **slice-699:** Schnitt und Reihenfolge tragen; vor `next/` F-1 bis F-4.
- **slice-696, 616, 651, Welle, Roadmap:** in Ordnung, mit F-7.
- **Folgestellen zum verbotenen Inhalt (slice-541, 658, 659, 660, 675, 695):** in Ordnung, mit F-8
  vor `next/` von slice-541.
