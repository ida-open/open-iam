# Review-Report: Startreview Plan slice-696 — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Spezifikation, Entscheidungen und gebauten Stand, vor dem Start.

**Gegenstand:** `slice-696-validierungen-am-prozessbefehl-auswerten` auf `main` am Stand `e51c80c4b`, Code am selben
Stand.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- `SPEC-461` Nr. 3 und 6, `SPEC-401` Nr. 2, 3 und 4 a) und d), `SPEC-440` Nr. 5, `SPEC-402` Nr. 7 c) bis f),
  `SPEC-123` „Ausgewertete Regeln“, `SPEC-542` Anm. 10 Nr. 1, 6 und 7, `SPEC-544` Anm. 11
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 und Fitness Function
- Hauptcode in `blf-engine`: beide Handler, `ObjectValidations.kt`, `ValidationReads.kt`, `ValidationRules.kt`,
  `ProcessCommandChecks.kt`, `ObjectMutationRights.kt`, `EngineObjectWriter.kt`, `ProcessStepEvaluation.kt`; dazu
  `ProcessCommandStep.kt` und `Basiskomposition.kt`
- Die Fälle der Sperre aus slice-302 und die Prüfwelten aus slice-650 und 651
- Plan slice-714; `tools/repo/process-proof/`; Plan-Review zu slice-696 bis 698 vom 2026-12-23

**Vorgehen:** Jede Zelle gegen Text und Code gelesen: Ist der Aufbau am genannten Träger herstellbar, und wird er unter
der Mutation rot? Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Kein Fall hält, dass die Urheber nach den Werten gelesen werden und die Validierung genau auf den gelesenen Werten rechnet. Naheliegend ist: Stände vor der Vorteilsprüfung sammeln, am Ende `check` an der Stelle der Sperre rufen. Das liest ein zweites Mal. Ändert U das verbundene Objekt dazwischen, lässt die Validierung wegen Us Wert durch, und U fehlt in der Vorteilsprüfung. Alle Zellen bleiben grün | `SPEC-402` Nr. 7 d) („nach dessen Wert gelesen“) und f) | §1, §3 D2a bis D2g | ja, Mutation | Satz ohne Zelle |
| F-2 | MEDIUM | Der Träger für W1 bis W5 ist falsch. `ProcessCommandStepTest` nutzt gestellte Handler; die Reihenfolge der Prüfungen liegt in den Handlern der Engine. Die Mutation von W1 bliebe dort grün. Der Träger von P20 ist `ProcessPseudonymStepTest` mit `ProcessPseudonymKernelWorld` in `blf-testing`, und der kennt allein `UPDATE_OBJECT`, keinen Relationsbefehl | `SPEC-401` Nr. 4 d) | §3 Dateitabelle, W1 bis W5, B3 | ja, Mutation | Orakel am falschen Träger |
| F-3 | MEDIUM | B2 ist nicht herstellbar: Der Prozesskern führt noch keine Activities aus, das liefert slice-297. Baubar ist `execute` heute unter einem anderen Auslöser als `ObjectChanged.v2` | `SPEC-401` Nr. 3 b) | §3 B2, Satztabelle | ja, Code | Zelle ohne Gegenstand |
| F-4 | MEDIUM | Zwei Sätze zu den Urhebern haben keine Zelle. (a) Die Validierung liest direkt ein Attribut des Objekts selbst, das der Befehl nicht schreibt. D2a bis D2d und D2g lesen Z, D2e das geschriebene Attribut; wer allein Pfade sammelt, bleibt grün. (b) Ein Befehl ohne Wirkung wertet nicht aus und bringt deshalb keine Stände der Validierung ein. `NO_EFFECT` vereinigt Urheber in die genannten Positionen, und die Vorteilsprüfung läuft davor | `SPEC-402` Nr. 7 e) und f) | §3 A5, D2 | ja, Mutation | Satz ohne Zelle |
| F-5 | LOW | §3 stimmt an mehreren Stellen nicht mehr mit `main`. Einzelheiten unter „Korrekturen“ | — | §1, §2, §3 | ja, Lesen | Plan hinter dem Code |
| F-6 | LOW | B1 „keine Auswertung“ ist nicht beobachtbar, denn `UNIQUENESS_VIOLATED` hat kein Ereignis. Beobachtbar ist die Reihenfolge am Ereignis zu `OWN_ADVANTAGE_REJECTED`. D1 nennt außerdem das Berechtigungsmodell nicht; am erfolgreichen Prozessbefehl fehlt `evaluations` heute ganz | `SPEC-123`, „Ausgewertete Regeln“ a) und c) | §3 B1, D1 | ja, Zelle | Orakel nicht beobachtbar |
| F-7 | LOW | Die Zuordnung der Fitness Function ist für den Start vorgesehen und steht noch aus | [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | §3 Satztabelle | ja, Lesen | Offene Zuordnung |

F-1 bis F-4 gehören vor dem Start in den Plan. F-5 bis F-7 gehen im selben Nachzug mit. Alle ändern allein den Plan;
bei Übernahme des Wortlauts ist keine Nachschau nötig.

**Klasse „Satz ohne Zelle“:** Sie trat schon im Plan-Review vom 2026-12-23 auf. Deshalb ist `SPEC-402` Nr. 7 d) bis f),
Punkt „Validierungen“, hier Satz für Satz durchgesehen. Offen sind allein F-1 und F-4. **Klasse „Orakel am falschen
Träger“:** Sie trat im Startreview zu slice-651 auf. Alle Zellen mit Kern und Handler sind durchgesehen; betroffen sind
W1 bis W5 und B3.

## Korrekturen

**F-1.** §1, Absatz „Urheber der gelesenen Stände“, am Ende:

> Reihenfolge in der Vorbereitung: Zielobjekte und Beziehungen einmal lesen, danach die Urheber dieser Stände, dann
> Vorteil, Eindeutigkeit und Validierung. Die Validierung rechnet auf den schon gelesenen Werten und liest nicht erneut.

§3, neue Zelle:

| D2h | wie D2a, aber U ändert Z erst während der Vorbereitung; je Handler zwei Läufe: (a) nach der Lesung der Urheber, (b) zwischen der Lesung des Werts und der seiner Urheber | (a) die Validierung sieht den alten Wert und weist ab; (b) ebenso der alte Wert, und U zählt als Urheber: `OWN_ADVANTAGE_REJECTED` | Unit, Speicher mit Eingriff zwischen den Lesungen | die Auswertung liest nach der Vorteilsprüfung erneut; die Urheber werden vor dem Wert gelesen |
|---|---|---|---|---|

Satztabelle: „`SPEC-402` Nr. 7 d): Urheber nach dem Wert, in derselben Transaktion | D2h“.

**F-2.** Dateitabelle, statt der Zeile zu `blf-process`:

| neue Klasse in `blf-testing`, Aufbau nach `ProcessPseudonymKernelWorld.kt` | neu | W1 bis W5 und B3: der Kern mit den wirklichen Handlern für Objekt- und Relationsbefehle und gebundenen Validierungen |
|---|---|---|

`ProcessCommandStepTest.kt` entfällt aus dem Plan, ebenso in §8 „dazu Tests in `blf-process`“.

**F-3.** B2, Klasse und Erwartung:

> Befehl über `execute` (anderer Auslöser als `ObjectChanged.v2`), je Handler zugelassen und verletzt | wie A1 und A2;
> der Versuch gilt als gescheitert

Mutation: „allein `prepare` der Standwahl wertet aus“. Satztabelle: „gefangene Ausnahme und frühere Befehle einer
Activity | Ausnahme: slice-297“. Slice-297 nimmt den Fall in seine Zellen auf.

**F-4.**

- Neue Zelle D2i: „wie D2a, die Validierung liest statt Z ein Attribut des Objekts selbst, das U früher schrieb und der
  Befehl nicht schreibt; `UPDATE_OBJECT`, `CREATE_RELATION` | wie D2a | Unit | allein Stände über Pfade zählen“.
- A5, Klasse, am Ende: „; eigener Lauf: U schrieb Z, das die Validierung liest“. Erwartung, am Ende: „; U steht danach
  nicht an den genannten Positionen“. Mutation, am Ende: „; die Stände der Validierung zählen auch ohne Wirkung“.

**F-5.**

- `CommandValidation.kt` gibt es nicht; die Klasse steht in `ObjectValidations.kt`, die Sperre heißt `checkProcess`.
- Es fehlen `ValidationReads.kt` und `ValidationRules.kt` (gelesene Stände, getrenntes Lesen und Rechnen) sowie
  `ProcessCommandChecks.kt` (Vereinigen der Urheber).
- Die Bindung besteht schon: `ObjectComponent` reicht die Validierungen an beide Handler, `Basiskomposition` und
  `BlfModelComposition` binden sie. Diese beiden Zeilen, `ObjectProcessCommands.kt` und `soll.tsv` entfallen, solange
  sich dort nichts ändert. In `ObjectComponent.kt` ändert sich allein das KDoc („Grenze“); ebenso ändert sich das KDoc
  „Grenze“ beider Handler.
- §2, „Der Slice ändert die Verdrahtung der Komposition“: trifft nicht zu. Vorschlag: „Ändert der Diff doch die
  Verdrahtung, fährt der Implementer `make e2e-embedded` einmal zusätzlich vor dem Review.“
- Es fehlen `ProcessValidationLockTest.kt` und `ProcessValidationLockRelationTest.kt`. Sie tragen PB-1 bis PB-5 und den
  Fall „ein vergebener Wert geht der Sperre vor“, der B1 ist. PB-5 ist A8 und bleibt; der Plan nennt allein PB-2 bis
  PB-4.
- §3 braucht `### Fall → Ziel` in der Form von `SPEC-544` Anm. 11 Nr. 3, sobald die Ziele im Code stehen. Es entfallen:
  - `ProcessValidationLockTest`: „ein wirksamer Objektbefehl auf einen Typ mit aktiver Validierung endet mit
    PORT_NOT_CONFIGURED“
  - `ProcessValidationLockRelationTest`: „ein wirksamer Relationsbefehl mit aktiver Validierung der Quelle endet mit
    PORT_NOT_CONFIGURED“
  - `ValidierungDurchstichTest`: „ein Prozessbefehl schreibt nicht auf einen Typ mit aktiver Validierung“
  - jeder weitere Fall, dessen Name mit der Sperre wechselt
- `MutationRightsBackgroundPostgresTest.kt` (§6) gehört in die Dateitabelle.
- „Ist im Code (Zweig von slice-650)“ → „Ist im Code (`main`)“.

**F-6.**

- B1, Erwartung: „`UNIQUENESS_VIOLATED` ohne Ereignis, auch wenn die Validierung mit `EVALUATION_ERROR` endete“.
- D1, Erwartung: „`evaluations` nennt jede Validierung des gewählten Kandidaten, auch ohne Treffer, und das
  Berechtigungsmodell, nach dem die Vorteilsprüfung entschied; am Ereignis zu `OWN_ADVANTAGE_REJECTED` steht allein das
  Modell“. Mutation dazu: „Validierung läuft vor der Vorteilsprüfung; das Modell fehlt am Erfolg“.

**F-7.** Satztabelle, statt „wird beim Übergang nach `in-progress` Zeile für Zeile zugeordnet“:

> Fitness Function: „Prozess-Durchstich“ (N scheitert am eigenen Vorteil, O wirkt oder wird endgültig abgewiesen): W1,
> W5, PB-4. Alle übrigen Zeilen betreffen Herkunft, Wegwechsel, Folgeinstanz und Zulassung; dieser Slice ändert sie
> nicht, ihre Fälle bleiben im Bestand grün.

## Antworten

1. **Startbedingungen (§4):** erfüllt. slice-302, 617, 650 und 651 liegen in `done/`, die Klarstellung zu `SPEC-402`
   Nr. 7 f) und `SPEC-401` Nr. 2 steht auf `main`, slice-633 und 641 laufen nicht. Die Freigabe des Operators hat der
   Koordinator gemeldet; hier ist sie nicht geprüft.
2. **§3 gegen den Code:** Aufrufweg und Ort stimmen: Beide Handler rufen die Sperre am Ende von `prepare`, `execute` ist
   `apply` nach `prepare`. Dateien und Bindung stimmen nicht (F-5). Neue Sperren braucht der Slice nicht: Das Objekt
   bzw. die Quelle ist gesperrt, verbundene Objekte liest er wie der Prozessschritt ohne Sperre. Genau deshalb zählt die
   Lesefolge (F-1).
3. **Zellen:** mit F-1 bis F-4 und F-6 vollständig.
4. **Umfang:** Ein Slice trägt. Es bleiben drei Liefer-Punkte; aus 25 Zellen werden 27, dafür entfällt die Arbeit an der
   Komposition. Die Naht bei den Relationsbefehlen ist brauchbar; bei einer Teilung gehen auch die Relationsläufe aus
   A5, A6, B2, D2a, D2d, D2h und D2i mit.
5. **slice-714:** verträglich. Gemeinsam sind allein die Matrix und `stempel/`; beide erzeugt der zweite nach dem Merge
   von `main` neu. Geht slice-714 nach den E2E-Läufen von slice-696, aber vor dessen Merge nach `main`, laufen die E2E
   erneut (`SPEC-542` Anm. 10 Nr. 6 b)). Günstig ist deshalb: slice-714 zuerst.
6. **E2E:** ja, sicher, nicht nur bei Bedarf. Der Diff ändert Dateien unter `referenzanwendung/src/durchstich/`, und
   jede Datei unter `referenzanwendung/` löst aus. An der Closure laufen `make e2e-embedded` und
   `make keycloak-e2e-embedded` nacheinander, nach dem letzten Merge von `main`.
7. **Prüferlisten von `make process-proof-check`:** nach heutigem Plan keine Änderung. Weder `JvmProofPolicy.java` noch
   `soll.tsv` führen die Handler oder Validierungen der Engine; aus der Engine hält das Gate allein andere Klassen.
   Vorschlag für §3: „Ändert der Bau doch `ProcessKernel`, `ProcessCommandStep` oder den Konstruktor von
   `Basiskomposition`, zieht er `soll.tsv` nach; ein dort herausgezogener Körper kommt in die Namenslisten von
   `JvmProofPolicy.java`.“

## Negativbefunde

- Der Vorrang in W1, W3 und W4 stimmt mit `SPEC-401` Nr. 4 d) und `SPEC-440` Nr. 5 überein.
- A7 widerspricht ihm nicht: Ein nicht ladbarer Regelstand scheitert schon beim Bestimmen der Rechteprüfung, vor
  Vorteil und Validierung.
- W5 mit gestelltem `PSEUDONYMIZATION_UNAVAILABLE` ist richtig geschnitten; den echten Weg trägt erst slice-704.
- Die Befunde F-2, F-3, F-5 und F-6 des Plan-Reviews vom 2026-12-23 zu slice-696 sind im Plan eingearbeitet.
- Bedrohungen, Suppressionen, Gate-Schwellen: nicht berührt.

## Verdikt

**Startreif: nein, solange F-1 bis F-4 nicht im Plan stehen; danach ja.** Kein HIGH, keine Frage an den Architect, kein
anderer Schnitt.

**Läufe:** keine Tests und keine Mutationen; allein `make docs-check-host` für diesen Bericht.

**Übergabe:** an den Planner, Nachzug im Plan slice-696 und eine Zeile in slice-297.
