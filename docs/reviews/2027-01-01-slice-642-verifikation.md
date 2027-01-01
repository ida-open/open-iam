# Verifikation von slice-642 am Stand 91b788614 — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `a819cbe46..91b788614` auf dem Zweig `slice-642`, Teile A und B.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-642, seine Reports und der vierte Bauschritt aus
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- `SPEC-004` h) und j), `SPEC-124`, `SPEC-401` Nr. 4 a), `SPEC-454` Nr. 3 c), `SPEC-457` Nr. 2 und Nr. 6 i),
  `SPEC-542` Anm. 10
- Belege des Implementers: Protokolle von `make gates`, `make integration-test` und der Mutationen

Selbst gefahren, in einer Wegwerfkopie von `91b788614`: `make stempel-check`, `make process-proof-check`,
`make spec-abdeckung`, `make docs-check-host`, `make port-signaturen-check`, neun eigene Mutationen und drei Läufe ohne
Änderung. E2E und Integration fuhr die Verifikation nicht.

---

## Verdikt

**Bestanden.** Beide Liefer-Punkte entsprechen der Spezifikation. Offen sind zwei Nachträge im Plan (V-1, V-2) und die
Schritte der Closure.

| DoD | Verdikt | Beleg |
|---|---|---|
| **Urheber** (V1 bis V5, W8, W9) | bestätigt; die Stufe E2E von W8 belegt der Lauf an der Closure | Code gelesen; neun eigene Mutationen rot |
| **Sichtbar** (W7) | bestätigt | Code und Fälle gelesen: Signal nach dem Commit an allen drei Buchungsstellen, Wartezeit aus `leaseVersion`; Protokoll der Mutationen |
| Jede Zelle mit Fall und roter Mutation, Satztabelle stimmt | bestätigt, V-1 | Zellen gegen Testklassen gelesen; `blf-process` ist im Hauptquelltext seit `93079e8a6` unverändert, die Mutationen dort gelten weiter |
| Zusätzlicher Lauf von `make e2e-embedded` vor dem Review | entfällt | Start und Verdrahtung beider Kompositionen stehen nicht im Diff |
| `@spec` und Matrix | bestätigt | Matrix neu erzeugt, bytegleich mit dem Stand, 0 Befunde |
| `make stempel-check` | bestätigt | Exit 0; alle 44 Test-Einheiten übernommen, keine lief; keine Integrations- oder Generator-Einheit genannt |
| `make gates` | bestätigt für den Code ab `6503a490b` | Protokoll; danach ändern sich allein Plan, Matrix und Stempel. Auf dem Stand für `main` neu |
| Review | Report zu Teil B liegt vor | Die Nachschau zu `fcc09b8fe` und `6503a490b` gibt nach Angabe der Koordination frei; ihr Report fehlt an `91b788614` noch |
| E2E, Closure-Notiz, Register, Risiko aus §6, Paarungen | offen | Closure |

**Einstufung.**

| Punkt | Stufe | Geschützte Eigenschaft und Folge |
|---|---|---|
| Urheber, mit V1 bis V5, W8, W9 | sicherheitskritisch | Niemand erhält eine Rolle aus eigener Angabe. Fehlt ein Urheber, entsteht eine unzulässige Berechtigung; zählt das Warten als Versuch, bleibt ein Entzug dauerhaft aus. Den Rot-Beleg hat die Verifikation deshalb selbst erbracht |
| W7, Wartezeit und `attempts` | korrektheitskritisch | Ein falsch gezählter Durchlauf führte in `QUARANTINED`, und der berechnete Wert bliebe veraltet |
| W7, Zähler und Logeintrag | unkritisch | Diagnose; Ausgang und Buchung bleiben auch bei einem werfenden Port gleich |
| Matrix, Sensor-Texte, Anwenderdoku | unkritisch | ändern keine Entscheidung |

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „Ausdrücklich NICHT“ oder „Benannt statt gebaut in A“ steht.
Warten auf die Neuberechnung, eigener Wert auf O und die Auswahl nach `SPEC-402` Nr. 9 sind nicht gebaut und nicht
behauptet.

## Eigene Mutationen

Je Lauf die engsten Klassen auf der JDK `default`; vor jeder Mutation sind Commit und sauberer Baum geprüft. Ohne
Änderung: `blf-process` 15, `blf-engine` 10, `blf-testing` 28 Fälle, keiner rot. Jede Mutation übersetzt, und die roten
Fälle scheitern an ihrer fachlichen Prüfung.

| Zelle | Mutation | Rot | Darunter |
|---|---|---|---|
| W8 a) | Ein Befehlsfeld auf O zählt allein Einträge direkt gelesener Positionen | 9 | „ein Befehlsfeld mit dem berechneten Attribut zaehlt den Urheber der Angabe“ |
| W8 c) | Der Eintrag trägt allein die Urheber der Instanz statt der von O | 1 | „ein Feld aus dem berechneten Attribut gibt den Urheber im naechsten Eintrag weiter“ |
| W8 d) | Kern: Der offene Befehl nennt keine Urheber aus Einträgen | 1 | „jeder Eintrag traegt die Urheber aller gelesenen Positionen“ |
| W8 d) | Auswertung: Allein das erste Feld nennt Urheber | 7 | „ein offenes Feld laesst die Urheber der uebrigen Felder nicht aus“ |
| W8 e) | Kein Ende an der offenen Position vor der Berechnung | 10 | „der Entzug auf N wirkt trotz eines Fehlers neben der offenen Position“ |
| W8 e) | Lesung der Eingänge mit Aufwandsgrenze | 2 | „die offene Position geht jedem Auswertungsfehler des Schritts vor“ |
| V1 | Ergebnis ohne Filter auf den Typ | 2 | „der Vertrag fuehrt jede Stufe auch ueber einen anderen Typ …“ |
| V1 | Allein eine Stufe | 5 | derselbe; dazu drei Fälle aus A2 und einer aus A3 |
| V4, V5 | Ohne Antwort allein die direkt gelesenen Urheber zählen, statt zu warten | 4 | „ohne Antwort wartet jeder Schritt …“; am Entzug „nach der Reparatur wirkt der Entzug genau einmal …“ |

## Befunde

### V-1 — Plankopf und Satztabelle nennen geänderte Spec-Stellen nicht (LOW, Plan, vor der Closure)

- **Quelle:** `AGENTS.md` §3.7; DoD „Satztabelle stimmt mit dem gebauten Stand überein“
- **Befund:** „Berührte Spec-Stellen“ führt `SPEC-004` h) unter „gelesen, nicht geändert“. Der Diff ändert `SPEC-004` h)
  und j), `SPEC-401` Nr. 4 a) (5) und `SPEC-457` Nr. 2; der Kopf nennt keine davon als geändert. In der Satztabelle
  fehlt der neue Satz aus `SPEC-004` j): Die Prüfung des letzten Versuchs schreibt das geschuldete Ereignis und setzt
  den Auftrag ohne Versuch nach `PENDING`. Belegt ist er, in `RecalculationLoadAuditTest` („abgelaufene letzte Lease
  wiederholt ein Modell-Ladeaudit ohne Verbrauch des Versuchs“) und W7.

### V-2 — Geänderte Dateien fehlen in §3 B (LOW, Plan, vor der Closure)

- **Quelle:** Plan §3 B, Dateitabelle
- **Befund:** `ProcessStepSource.kt` trägt im Hauptquelltext die Einordnung des Ladefehlers der Frage und steht nicht in
  der Tabelle; sie nennt dafür allein `StepFailure.kt`. Ebenso fehlen `ProcessWorkerTest.kt` (Messung am Signal statt am
  Wettlauf der Fäden, `a452ba6ff`), `ProcessStepReadCausesTest.kt`, `ProcessOriginalPseudonymTest.kt`,
  `ProcessPseudonymKernelWorld.kt` und `ProzessUrheberFixture.kt`. Die Änderungen selbst sind ohne Beanstandung.

## Plan gegen Diff

| Gegenstand | Ergebnis |
|---|---|
| Vertrag `calculationInputs` ohne Vorgabe im Interface, Doubles ziehen nach | wie geplant; der Signaturstand wächst um genau diese Operation |
| `StandwahlPorts`, `ProcessKernel` und Kompositionen unverändert | trifft zu |
| Ohne Antwort warten, auch ein Entzug | wie vom Nutzer am 2027-01-01 entschieden; Spezifikation, Code und Anwenderdoku stimmen überein |
| `tools/repo/process-proof/soll.tsv` | vier geänderte Prüfsummen der Standwahl, kein Eintrag entfällt; 4108 Formen, 0 Befunde |
| Stempel, Matrix, Signaturstand | passen zum Endstand |

## Offen für die Closure

- V-1 und V-2 im Plan, Report der Nachschau
- `make e2e-embedded` über den Budget-Runner, danach `make keycloak-e2e-embedded`: Der Diff ändert Dateien unter
  `referenzanwendung/` (`SPEC-542` Anm. 10 Nr. 7). §7 nennt auch den ersten, abgebrochenen Versuch
- `make gates` auf dem Stand, der nach `main` geht
- Closure-Notiz mit Lerneintrag, Register, Ausgang des Risikos aus §6, Paarungen der Welle
