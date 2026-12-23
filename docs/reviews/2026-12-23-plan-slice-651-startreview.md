# Review-Report: Startreview Plan slice-651 — 2026-12-23

**Review-Art:** Plan — Slice-Plan gegen Spezifikation, Entscheidungen und gebauten Stand, vor dem Start.

**Gegenstand:** `slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut` am Stand `22899f377`
(Zweig `plan-start`). Bestand: `main` und der Zweig von slice-650 am Stand `7b3d5c246`, nur gelesen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- SPEC-401 Nr. 4 a) (4) bis (7), b) bis g), h) neuntens und zwölftens; SPEC-457 Nr. 5 a) bis e); SPEC-462 Nr. 2 c),
  Nr. 3 und 4; SPEC-386 Nr. 6; SPEC-340 Nr. 7 a); SPEC-123, SPEC-124, SPEC-456 Nr. 5 a)
- [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 1, 4, 5 und Fitness Function
- Code am Stand von slice-650: `ProcessKernel.kt`, `ProcessStandwahl.kt`, `ProcessCommandStep.kt`,
  `ProcessWegwechsel.kt`, `CheckedProcessCandidate.kt`, `StepConflicts.kt`, `ProcessReadCauses.kt`,
  `ProcessStepEvaluation.kt`, `CandidateReads.kt` und die Prüfwelten dazu
- Pläne slice-633, 696 und 703 (Ziel, Dateien, Zellen)

**Vorgehen:** Jede Zelle gegen den Text und den Code gelesen: Ist der Aufbau am genannten Träger herstellbar, und macht
die Mutation ihn dort rot? Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | V12 ist am genannten Träger nicht belegbar. `CandidateReadStandTest.kt` ruft allein die Auswertung, nie den Kern. Die Mutation „der Regelschritt wertet N am gespeicherten Objekt aus“ liegt im Kern und bleibt dort grün; die Klasse für den Kern in `blf-process` hat nur gestellte Auswertungen. Auch der Lauf zur Urhebermenge hängt in der Luft: `evaluateWithCauses` liest die Urheber erst nach allen Werten. Scheitert N am unbestimmten Attribut, hat N keine gelesen, und O nimmt nach dem Text die neueste | SPEC-457 Nr. 5 a) | slice-651 §3, V12 und Testzeile | ja, Mutation | Orakel am falschen Träger |
| F-2 | MEDIUM | Der Regelschritt wertet künftig auch im gewöhnlichen Fall anders aus: N als Kandidat unter der Objektsperre. Keine Zelle hält, dass dann alles bleibt wie bisher. Verwendet der Bau die Wahl des Befehls wieder, nimmt der Schritt O, obwohl N ein Ergebnis hat, trägt `processBasis`, schreibt ein Auswahl-Audit oder scheitert an einer gelöschten Ereignisversion, die er heute nicht liest. Der einzige Bestandsfall ohne `processBasis` am Regelschritt (`ProcessKernelGrundlageTest`) läuft ohne Standwahl und bliebe grün | SPEC-401 Nr. 4 a) (7), SPEC-462 Nr. 2 c) und 3, SPEC-456 Nr. 5 a) | slice-651 §3 | ja, Mutation | Satz ohne Zelle |
| F-3 | LOW | V8 nennt die fehlende Herkunft nicht: N liest unbestimmt, und die Ereignisversion ist gelöscht oder ihr Beleg fehlt. Am Regelschritt entsteht dieser Weg erst mit diesem Slice | SPEC-401 Nr. 4 g) | slice-651 §3, V8 | ja, Zelle | Satz ohne Zelle |
| F-4 | LOW | V3 sagt nicht, welcher Schritt fällig ist. Der Wegwechsel aus einem Regelschritt ist neu und braucht einen eigenen Lauf | SPEC-401 Nr. 4 e), SPEC-123 | slice-651 §3, V3 | ja, Zelle | Satz ohne Zelle |
| F-5 | LOW | Die Rückführung „zu groß“ gibt allein V2 ab. Die Regelschritt-Teile der übrigen Zellen blieben ohne Träger | — | slice-651 §4 | nein, Review | Schnitt |

F-1 und F-2 gehören vor den Start in den Plan; F-3 bis F-5 gehen im selben Nachzug mit. Alle fünf ändern allein den
Plan. Eine weitere Nachschau ist bei Übernahme des Wortlauts nicht nötig.

**Klasse „Satz ohne Zelle“:** Sie trat schon in den Berichten zu slice-688 bis 699 auf. Verlangt ist deshalb die ganze
Abdeckung: SPEC-401 Nr. 4 a) (7), c) bis g) und SPEC-457 Nr. 5 a) sind hier für beide Schrittarten durchgesehen; offen
sind allein F-2 bis F-4.

## Korrekturen

**F-1,** slice-651 §3.

Dateitabelle, statt der Zeile zu `ProcessStepEvaluationTest.kt`, `CandidateReadStandTest.kt`:

| `ProcessStepEvaluationTest.kt`, `CandidateReadStandTest.kt` (`blf-testing`) | update | der neue Ausgang der Auswertung (V7, V8); gemeinsamer Lesestand auch nach diesem Ausgang |
|---|---|---|
| neue Klasse für V12 (`blf-testing`), Aufbau nach `ProcessPseudonymKernelWorld.kt` | neu | der Kern mit der echten Auswertung und Relationen; zwischen zwei Auswertungen schreibt eine andere Transaktion |

V12:

- Klasse, statt „Zwischen der Auswertung von N und der von O ändert …“: „Zwischen den Auswertungen der beiden
  Kandidaten ändert eine andere Transaktion das Zielobjekt oder entfernt die Kante, je ein Lauf je Schrittart. Eigener
  Lauf am Befehl: Eine Regel davor liest dieselbe Relation und hat auf beiden Kandidaten ein Ergebnis; dazwischen
  erweitert jemand die Urhebermenge.“
- Erwartung: „Beide verwenden Zielobjekt, Kantenmenge und Urhebermenge, die der zuerst ausgewertete gelesen hat. Eine
  Urhebermenge, die N wegen des unbestimmten Attributs nicht gelesen hat, nimmt O aus dem neuesten Stand“
- Mutation, statt „O liest neu“: „der zweite Kandidat liest neu“

**F-2,** slice-651 §3, neue Zelle nach V12:

| V13 | `EVALUATE_RULE` unter `ObjectChanged.v2`, N hat ein Ergebnis: (a) O ergäbe das andere; (b) dazu ist eine betroffene Identität hinzugekommen; (c) die Ereignisversion ist gelöscht | je das Resultat von N wie bisher, mit `decisionId` und Urhebern, ohne `processBasis`; O wird nicht ausgewertet, kein `PROCESS_STEP_SELECTION`, keine Folgeinstanz | Unit | der Regelschritt wählt wie der Befehl; `processBasis` steht auch ohne Wahl; die Historie wird vor N gelesen |
|---|---|---|---|---|

Dazu: Satztabelle „`SPEC-462` Nr. 2 c) und Nr. 3: Ohne unbestimmtes Attribut gilt am Regelschritt der Stand beim Schritt
| V13“; Größe „14 Zellen“; Klasse für `blf-process` „V1 bis V11 und V13“; Zuordnung zur DoD, Regelschritt „V10 bis V13“.

**F-3,** V8:

- Klasse, am Ende: „. Eigene Läufe, je am Befehl und am `EVALUATE_RULE`: N liest `k` unbestimmt, und die
  Ereignisversion ist gelöscht; ebenso, und der Ereignisversion fehlt der Herkunftsbeleg“.
- Erwartung, am Ende: „; gelöscht: gescheiterter Versuch mit `EVALUATION_ERROR`; ohne Beleg: sofort `FAILED` mit
  `PROVENANCE_MISSING`“.
- Mutation, am Ende: „; fehlende Herkunft zählt am Regelschritt als Versuch“.

**F-4,** V3, Klasse, am Ende: „; je ein Lauf mit fälligem Befehl und mit fälligem `EVALUATE_RULE` auf dem Zweig von N“.

**F-5,** §4, statt „V2 geht als eigener Slice zum Regelschritt“:

> Der Liefer-Punkt „Regelschritt“ geht als eigener Slice, mit V2, V13 und den Teilen von V3, V4, V6, V8 und V10 bis V12
> am `EVALUATE_RULE`,

## Antworten zu den Schwerpunkten

1. **Tragen die Festlegungen V12, oder ist der Architect gefragt?** Sie tragen es; keine Frage an den Architect.
   - SPEC-401 Nr. 4 a) (7) lässt den Punkt für einen `EVALUATE_RULE` „ebenso“ gelten, samt d) bis f).
   - SPEC-457 Nr. 5 a) spricht von beiden Kandidaten „eines Schritts“, nicht allein eines Befehls. Wer O auswertet, muss
     N deshalb ebenfalls als Kandidaten auswerten.
   - SPEC-386 Nr. 6 sperrt „bei der Kandidatenwahl nach SPEC-401“ das auslösende Objekt vor der Versionslesung. Der
     Regelschritt hält davor Rechtezähler, Mandant und Paket und sperrt danach die Instanz. Die Objektsperre passt
     dazwischen, wie beim Befehl. Die Rückführung an den Architect bleibt als Vorsorge richtig.
   - Frei ist, ob N immer als Kandidat ausgewertet wird oder erst, wenn die bisherige Auswertung ein unbestimmtes
     Attribut meldet. Beides erfüllt den Text. Im zweiten Fall sperrt der gewöhnliche Regelschritt nichts; ergibt N
     unter der Sperre dann doch einen Wert, gilt dieser. V13 hält beide Wege.
2. **Zellen und Mutationen:** Mit F-1 bis F-4 vollständig. Neuntens und zwölftens haben je Teil einen Träger, ebenso die
   vier Mutationen aus [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md).
3. **`ProcessReadCauses.kt`:** Der richtige Ort. Der Kern ruft `ProcessCandidateCauseEvaluation.evaluateWithCauses`;
   `ProcessCandidates.kt` allein genügte nicht. Die gelesenen Positionen braucht der Kern, um hinzugekommene Identitäten
   zu bestimmen (V10). Urheber gelesener Stände muss der Ausgang nicht nennen.
4. **Verhältnis zu den Nachbarn:**
   - slice-650: Der Start danach ist richtig. `StepConflicts.kt` zählt Konflikte je Schritt, gleich welcher Art; ein
     Deadlock an der neuen Objektsperre fällt ohne Änderung darunter.
   - slice-633: Nicht daneben, sonst ohne feste Reihenfolge. `PSEUDONYMIZATION_UNAVAILABLE` führt nach V8 nicht zu O; ob
     der Durchlauf zählt, ändert erst slice-633.
   - slice-696: Davor ist richtig. Kein gemeinsamer Hauptcode, aber W1 bis W5 prüfen die Wahl, die hier entsteht.
   - Weitere offene Pläne nennen dieselben Dateien, etwa slice-303, 530 und 635. Die Startbedingung schließt sie aus.
5. **Umfang:** Ein Slice trägt: zwei Liefer-Punkte, ein gemeinsamer Ausgang der Auswertung, eine gemeinsame Suche nach
   dem nächsten Befehl. Die Naht am Regelschritt ist sicher, denn ohne ihn bleibt es dort beim gescheiterten Versuch.

## Negativbefunde

- „Ist im Code“ stimmt mit dem Stand `7b3d5c246` überein: O vor N, `EVALUATE_RULE` am gespeicherten Objekt ohne Sperre,
  gemeinsamer Lesestand allein für Kandidaten.
- V4 und V7 passen zum Weiterlaufen aus slice-703: In V4 ist `k` allein durch ein anderes Objekt unbestimmt.
- V9 bleibt mit dem gemeinsamen Lesestand herstellbar; V ändert vor dem Schritt.
- V11 hält die Reihenfolge, zu der SPEC-457 Nr. 5 a) schweigt; eine Klärung ist nicht nötig.
- Bedrohungen, Suppressionen, Gate-Schwellen: nicht berührt.

## Verdikt

**Startreif, sobald F-1 und F-2 im Plan stehen** und slice-650 in `done/` liegt. Kein HIGH, keine Frage an den
Architect, kein anderer Schnitt.
