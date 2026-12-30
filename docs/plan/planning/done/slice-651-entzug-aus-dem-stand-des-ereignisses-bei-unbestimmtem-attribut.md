# Slice slice-651: Entzug aus dem Stand des Ereignisses bei unbestimmtem Attribut

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 1, 4 und 5 ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) — abgelöst, soweit
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) es nennt

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (6) und (7), d) bis g), h) neuntens und zwölftens · `SPEC-124`
(`results`) · `SPEC-123` (`UNDETERMINED_ATTRIBUTE`) · `SPEC-340` Nr. 3 d) und Nr. 7 a) · `SPEC-462` Nr. 2 c) und Nr. 3 ·
`SPEC-457` Nr. 5 a) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-651.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess soll eine Rolle von U beenden, weil ein berechnetes Attribut beim Ereignis „nein“ ergab. U ändert
danach eine andere Angabe, und das Attribut wird unbestimmt. Der Entzug wirkt dann aus dem Stand des Ereignisses. Heute
verbraucht der Schritt seine Versuche und endet mit `FAILED`; die Rolle bleibt.

**Der einfachste Fall:** Der Prozess hat an keiner Position des auslösenden Objekts geschrieben. Der Wert auf O ist dann
der der Ereignisversion, und nichts daran ist zweifelhaft. Der Slice braucht deshalb weder `startRevision`, `ownWrites`
und `blockWaits` noch offene Positionen, berechnete Attribute auf O oder den Entzug im Zweifel.

**Grundlage aus slice-617:** Nach `SPEC-401` Nr. 4 a) (6) gilt die Regel allein für Instanzen mit der Liste
`originalState`. Seit [slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) beginnt
jede neue Instanz mit der leeren Liste, und jedes `UPDATE_OBJECT` unter der Standwahl trägt seine Einträge ein. Eine
leere Liste belegt damit, dass der Prozess nichts geschrieben hat. Ohne Liste sind allein Instanzen, die davor
begannen.

**Ist im Code:** `RecalculationRightCheck.kt` setzt ein abgewiesenes oder gehaltenes Attribut auf unbestimmt.
`ProcessStepEvaluation.kt` wirft dafür `EVALUATION_BASIS_DORMANT`, bei einem Befehlsfeld `EVALUATION_ERROR`.
`ProcessStandwahl.kt` bildet O vor N und verliert O, wenn N scheitert. `ProcessKernel.kt` wertet `EVALUATE_RULE` allein
am gespeicherten Objekt aus, ohne es zu sperren, und zählt den Fehler als Versuch. Diese Auswertung liest Relationen
jedes Mal neu; den gemeinsamen Lesestand haben allein Kandidaten. Wertet der Regelschritt O aus, wertet er deshalb auch
N als Kandidaten aus, beide nach der Objektsperre (V12).

**Träger der Fälle neuntens bis zwölftens** (`SPEC-401` Nr. 4 h)), je Teil genau einer:

| Teil | Träger |
|---|---|
| neuntens: nichts geschrieben, Entzug aus der Ereignisversion, mit und ohne `EVALUATE_RULE`, auch hinter einem Warteschritt; Grund im Audit; dazu allein eine Zuweisung | dieser Slice, V1 bis V4, V10 |
| neuntens: Eingang geschrieben, Entzug im Zweifel, mit und ohne `EVALUATE_RULE`; dazu allein eine Zuweisung | [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) C13, C14 |
| neuntens: verbundenes Objekt innerhalb einer Stunde, gleicher Stand wie die eigene Notiz; Änderung vor dem Auslöser | [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B1, B2 |
| zehntens, alle vier Abläufe und `stepDeferrals` | [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) T1, T2 |
| elftens | [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) T3 bis T5, B3 |
| zwölftens: Verbot zu Gunsten von V, auch allein aus einem offenen Eintrag; fehlende Felder | [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B4, B5 |
| zwölftens: Ergebnis im Zweifel ohne `decisionId` | [slice-648](../done/slice-648-entzug-im-zweifel.md) Z11 |
| zwölftens: Wert auf O fest, V in der neuesten Urhebermenge | dieser Slice, V9 |

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Instanz mit eigenen Einträgen in `originalState` —
  [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md): Ob ein Eintrag in das Attribut
  eingeht,
  bestimmt erst er.
- Kein Entzug im Zweifel — [slice-648](../done/slice-648-entzug-im-zweifel.md).
- Kein Warten — [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und
  [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md). Bis dahin entzieht der Schritt
  auch,
  während
  eine Neuberechnung nach einer Aktivierung aussteht;
  [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md)
  W11 stellt das Warten davor.
- Keine Auswertung eines Kandidaten nach einer Schreibung derselben Transaktion: Der gemeinsame Lesestand aus
  [slice-639](../done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md) gilt für die ganze
  Transaktion, auch in `ProcessStepEvaluation.kt`; eine spätere Auswertung läse den Stand vor der Schreibung. N und
  der ganze Weg von O bis zum nächsten Befehl sind deshalb vor der ersten Schreibung ausgewertet (V11).
- Kein unbestimmtes Attribut, das erst eine Validierung liest: N liest nach `SPEC-401` Nr. 4 b) seinen Weg und seine
  Befehlsfelder. Ein Fehler aus `prepare` behält seinen Ausgang (V8); die Validierungen am Prozessbefehl baut
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md).
- Keine Regel für Bestandsinstanzen ohne Liste: `SPEC-401` Nr. 4 a) (6) nimmt sie aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Befehl:** Liest N ein unbestimmtes Attribut, führt die Instanz eine leere Liste `originalState` und
      führt O als nächsten Befehl zu `END_ASSIGNMENT` oder `DELETE_RELATION`, wirkt O nach `SPEC-401` Nr. 4 d) bis f),
      ohne gescheiterten Versuch. Jeder andere Befehl von O bleibt ein gescheiterter Versuch, auch wenn dahinter ein
      Entzug folgt.
- [x] **Regelschritt:** Dasselbe gilt am `EVALUATE_RULE`; er hält das Regelresultat von O mit `decisionId`, Beleg und
      Urhebern fest. Hat N ein Ergebnis, bleibt der gewöhnliche Regelschritt wie bisher (Regressionsfall V13).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `ProzessStandwahlPostgresTest.kt` liegt unter `referenzanwendung/` und ist damit Auslöser nach `SPEC-542` Anm. 10
      Nr. 7. Die Closure fährt `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Stand für
      `main`, nach dem letzten Merge von `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün: Exit 0 auf `223d967e3`; auf `main` Exit 0 auf `d7221a4e5`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | „unbestimmtes Attribut gelesen“ als eigener Ausgang, getrennt von jedem anderen Fehler, für Regel und Feld |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ProcessReadCauses.kt` (`ProcessCandidateCauseEvaluation`), bei Bedarf `ProcessCandidates.kt`; `tools/repo/ports/signaturstand.txt` | update | dieser Ausgang am Port, den der Kern ruft, samt den gelesenen Positionen; bestehende Aufrufformen bleiben |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditProcessSelection.kt`, `AuditProcessSelectionTest.kt`, `AuditProcessSelectionSupplementTest.kt` | update | Grund `UNDETERMINED_ATTRIBUTE`; bestehende Ereignisse behalten Bytes und Hashes |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`, `ProcessCommandStep.kt`, bei Bedarf `ProcessWegwechsel.kt` und `CheckedProcessCandidate.kt` | update | Wahl von O ohne Befehl von N, nächster Befehl von O, Folgeinstanz; `Wahl` verlangt heute O und N |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | `applyStep`, Zweig `EvaluateRule`: bei diesem Ausgang N und O als Kandidaten unter der Objektsperre; der Schritt hält das Resultat von O. Hat N ein Ergebnis, bleibt es bei dessen Resultat (V13). Die Zählung der Konflikte in `StepConflicts.kt` (slice-650) bleibt unverändert |
| `StandwahlFixture.kt`, `OriginalStateFixture.kt`; neue Klasse für V1 bis V11 und V13 (`blf-process`) | update / neu | Zellen der Stufe Unit; V6 braucht eine Instanz, der die Liste fehlt |
| `ProcessStepEvaluationTest.kt`, `CandidateOriginStructureTest.kt` (`blf-testing`) | update | der neue Ausgang der Auswertung (V7, V8); Bildungsorte der geprüften Kandidaten (K1) |
| neue Klasse für V12 (`blf-testing`), Aufbau nach `ProcessPseudonymKernelWorld.kt` | neu | der Kern mit der echten Auswertung und Relationen; zwischen zwei Auswertungen schreibt eine andere Transaktion |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt`, `ProzessRechteFixture.kt`, `MutationRightsBackgroundPostgresTest.kt`, `MutationRightsFixture.kt`, `MutationRightsModel.kt` | update | Zellen der Stufe E2E |
| `docs/user/regelpakete.md` | update | der neue Fall von `PROCESS_STEP_SELECTION` mit seinem Grund |
| `docs/user/auftraege-und-warteschlangen.md` | update | wann ein Prozess trotz unbestimmtem Attribut entzieht |
| `tools/repo/process-proof/soll.tsv`, `tools/repo/process-proof/JvmProofPolicy.java` | update | Sollform der geänderten Klassen und Prüferlisten der verschobenen Körper. slice-650 ändert darin die Zeilen zu `retrying`, `applyWithRights`, `fail`, `claimDue` und `advance`; das Delta dieses Slice wird erst auf dem Stand mit slice-650 gebildet und vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 16 Kotlin-Dateien, 14 Zellen, zwei Liefer-Punkte.

**Matrix nach Klassen** (U ist die betroffene Person, V eine weitere; O ist die Ereignisgrundlage, N der gesperrte
Stand; `k` ist ein berechnetes Attribut des auslösenden Objekts, bei „nein“ endet eine Rolle von U):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Die Regel ergab schon „nein“, `END_ASSIGNMENT` ist fällig; U ändert eine andere Angabe, die `k` liest, die Berechnung weist sie ab, keine Aufgabe steht aus; ebenso `DELETE_RELATION` | Rolle bzw. Relation endet genau einmal, `stepAttempts` gleich, Urheber sind die von O | Unit, E2E | der Fehler von N beendet den Versuch; die Regel gilt nur nach einem Warten |
| V2 | wie V1, `k` ist schon unbestimmt, wenn der `EVALUATE_RULE` fällig ist | Resultat „nein“ mit `decisionId`, `processBasis` O und Urhebern; danach endet die Rolle | Unit, E2E | der Regelschritt ist ausgenommen; das Resultat nennt N oder keinen Beleg |
| V3 | N führte wegen der Änderung eines nicht betroffenen Dritten zu einem anderen Zweig, dann wird `k` unbestimmt; O führt über `BRANCH`, eine weitere Regel, die ebenfalls `k` liest, und einen Warteschritt zum Entzug; je ein Lauf mit fälligem Befehl und mit fälligem `EVALUATE_RULE` auf dem Zweig von N | Wegwechsel nach e) mit dem Resultat von O; `k` bleibt über das Warten unbestimmt, der Entzug wirkt danach genau einmal; das Audit des Wegwechsels nennt `UNDETERMINED_ATTRIBUTE` und `branchStepId` | Unit | nur der fällige Schritt wird geprüft; der Warteschritt beendet die Suche nach dem nächsten Befehl; am `EVALUATE_RULE` beendet er sie; `BRANCH_CHANGE` verdrängt den Grund |
| V4 | O führt als nächstem Befehl zu `ASSIGN_ROLE`, zu `UPDATE_OBJECT` oder zu `END`, je am Regelschritt und am Befehl; auf dem Weg von O folgt kein Entzug. Eigener Lauf: O führt zum Entzug erst hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`, und `k` wurde allein durch die Änderung eines anderen Objekts unbestimmt | gescheiterter Versuch wie bisher, nach dem letzten `FAILED`; keine Rolle, keine Änderung | Unit, E2E für `ASSIGN_ROLE` | O wirkt mit jedem Befehl; die Suche läuft über eine Activity oder `EMIT_EVENT` hinweg; das Resultat von O wird trotzdem gehalten |
| V5 | `k` war schon beim Ereignis unbestimmt; `k` liegt am verbundenen Objekt und wird über eine Relation gelesen | auch O liest es unbestimmt: gescheiterter Versuch | Unit | unbestimmt gilt auf O als „nein“ |
| V6 | Instanz ohne `originalState`; Instanz mit einem Eintrag darin; `EVALUATE_RULE` einer Instanz unter `ObjectChanged.v1` | je gescheiterter Versuch wie bisher | Unit | je Stand: er gilt als leere Liste |
| V7 | ein Feld des Entzugs liest das unbestimmte Attribut unmittelbar, ohne `EVALUATE_RULE` davor; ein Feld `properties.*` eines `UPDATE_OBJECT` liest es | der Wert der Ereignisversion gilt, der Entzug wirkt; gescheiterter Versuch | Unit | allein Regeln zählen; N wirkt mit dem unbestimmten Wert |
| V8 | N scheitert aus anderem Grund: Feld ohne Wert, auslösendes Objekt gelöscht, Regelpaket nicht ladbar, Policy nicht verfügbar, `PSEUDONYMIZATION_UNAVAILABLE`; `prepare` von N endet mit `EVALUATION_BASIS_DORMANT`. Eigene Läufe, je am Befehl und am `EVALUATE_RULE`: N liest `k` unbestimmt, und die Ereignisversion ist gelöscht; ebenso, und der Ereignisversion fehlt der Herkunftsbeleg | je bisheriger Ausgang, kein Entzug aus O; gelöscht: gescheiterter Versuch mit `EVALUATION_ERROR`; ohne Beleg: sofort `FAILED` mit `PROVENANCE_MISSING` | Unit | jeder Fehler von N führt zu O; der Code statt des gelesenen Attributs entscheidet; fehlende Herkunft zählt am Regelschritt als Versuch |
| V9 | Fall zwölftens, letzter Teil: `k` beim Ereignis „nein“, ein Dritter bringt es auf „ja“, V macht es unbestimmt; der Entzug höbe ein Verbot gegen V auf | `FAILED`, keine Wirkung | Unit | O nimmt die Urheber von `k` aus der Ereignisversion |
| V10 | U ist gegenüber dem Ereignis hinzugekommen und vom Entzug betroffen; allein ein Dritter ist hinzugekommen und nicht betroffen | eine Folgeinstanz mit `ADDED_IDENTITY`; keine, das Audit nennt `UNDETERMINED_ATTRIBUTE` mit `candidate = O` an jedem Commit, der so wählt, auch am `EVALUATE_RULE` | Unit | `FOREIGN_CHANGE` oder kein Ereignis; `UNDETERMINED_ATTRIBUTE` verdrängt `ADDED_IDENTITY`; die fremden Urheber gehen mit N verloren; jede fremde Änderung legt eine an |
| V11 | Reihenfolge im Commit, am Befehl und am `EVALUATE_RULE`: O wirkt mit `DELETE_RELATION`; der Schritt danach liest über diese Relation | N und der Weg von O samt Regeln dahinter sind vor der ersten Schreibung ausgewertet, danach wertet die Transaktion keinen Kandidaten aus; der Schritt danach liest in eigener Transaktion die Relation als beendet | Unit | der Weg von O oder der Schritt danach wird nach der Schreibung in derselben Transaktion ausgewertet und liest die Relation noch |
| V12 | Gemeinsamer Lesestand am Befehl und am `EVALUATE_RULE`: Die Regel liest `k` und ein Attribut über eine Relation. Zwischen den Auswertungen der beiden Kandidaten ändert eine andere Transaktion das Zielobjekt oder entfernt die Kante, je ein Lauf je Schrittart. Eigener Lauf am Befehl: Eine Regel davor liest dieselbe Relation und hat auf beiden Kandidaten ein Ergebnis; dazwischen erweitert jemand die Urhebermenge | Beide verwenden Zielobjekt, Kantenmenge und Urhebermenge, die der zuerst ausgewertete gelesen hat. Eine Urhebermenge, die N wegen des unbestimmten Attributs nicht gelesen hat, nimmt O aus dem neuesten Stand | Unit | der Regelschritt wertet N am gespeicherten Objekt aus und O als Kandidaten; der zweite Kandidat liest neu |
| V13 | `EVALUATE_RULE` unter `ObjectChanged.v2`, N hat ein Ergebnis: (a) O ergäbe das andere; (b) dazu ist eine betroffene Identität hinzugekommen; (c) die Ereignisversion ist gelöscht | je das Resultat von N wie bisher, mit `decisionId` und Urhebern, ohne `processBasis`; O wird nicht ausgewertet, kein `PROCESS_STEP_SELECTION`, keine Folgeinstanz | Unit | der Regelschritt wählt wie der Befehl; `processBasis` steht auch ohne Wahl; die Historie wird vor N gelesen |
| K1 | der Weg von O entsteht allein aus Auswertungen derselben Transaktion | Prüfung grün | `CandidateOriginStructureTest` (`make test`); `make process-proof-check` führt diese Orte nicht | ein weiterer Ort bildet ihn |

**Verfeinerung vor dem Code:**

- **Ausgang der Auswertung:** `UndeterminedAttributeRead` in `ProcessReadCauses.kt` ist eine `BlfException` mit den
  gelesenen direkten Positionen. Der Fehlercode bleibt je Lesart der bisherige: `EVALUATION_BASIS_DORMANT` bei der
  Regel, `EVALUATION_ERROR` beim Feld. Der Kern entscheidet am Typ, nie am Code. Ein Befehl wertet alle Felder aus,
  bevor er scheitert; liest eines ein unbestimmtes Attribut, geht das einem Feld ohne Wert vor. Ein Feld
  `properties.*` trägt den unbestimmten Wert weiter; der Kern erkennt ihn dort an den Werten von N.
- **Befehl:** Es bleibt bei O vor N unter der Objektsperre. Liest N unbestimmt und ist `originalState` leer, bildet der
  Kern den Weg von O ein zweites Mal, nur bis zum nächsten Befehl. Eine Regel dahinter kann den Entzug dann nicht
  aufhalten, auch wenn sie auf O scheitert. Eine unbestimmte Lesung von O scheitert deshalb erst, wenn N ein Ergebnis
  hat.
- **Regelschritt:** Zuerst läuft die bisherige Auswertung am gespeicherten Objekt. Nur wenn sie ein unbestimmtes
  Attribut meldet, sperrt der Schritt das Objekt und wertet N als Kandidaten aus, bei unbestimmtem Ausgang danach O bis
  zum nächsten Befehl. Hat N unter der Sperre doch ein Ergebnis, gilt es ohne `processBasis`. Bleibt der Weg gleich,
  hält der Schritt die Resultate von O bis zu ihm selbst fest, auch die früherer Regeln: Ein `BRANCH` danach kann sie
  lesen.
- **`ADDED_IDENTITY`** verlangt wie bisher einen jetzt auswertbaren Befehl (`SPEC-401` Nr. 4 c)). Am `EVALUATE_RULE` und
  beim Wegwechsel ohne Befehl nennt das Audit deshalb `UNDETERMINED_ATTRIBUTE`; die Folgeinstanz legt der Commit des
  Befehls an.
- **V4, `INVOKE_ACTIVITY` und `EMIT_EVENT`:** `RulePackageReader` weist beide Schrittarten ab, und `Step` ist
  versiegelt ohne sie. Der eigene Lauf ist heute nicht herstellbar; ihn tragen
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) und
  [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md).
  Alle übrigen Läufe von V4 bleiben hier.
- **V6, `ObjectChanged.v1`:** Der Leser kennt als Objektauslöser allein `ObjectChanged.v2`. Den Lauf mit einer anderen
  Auslöserart deckt `RoleAssignmentChanged.v1`: Auch dort fehlt die Ereignisversion, und der Versuch
  scheitert wie bisher.
- **Vorrang der Fehler:** Scheitert O, gilt wie bisher sein Fehler vor dem von N. Allein der Entzug nach (7) geht ihm
  vor, weil dessen Weg am nächsten Befehl endet: Ein Fehler von O dahinter hält ihn nicht auf, gleich aus welchem Grund.
- **`CandidateOriginStructureTest`:** Der eine Bildungsort des geprüften Kandidaten O ist jetzt `originalCandidate`, das
  der volle und der begrenzte Weg gemeinsam nutzen; der von N bleibt `choose`.
- **E2E:** V1 läuft in `MutationRightsBackgroundPostgresTest` mit der echten Kette, von der abgewiesenen Berechnung bis
  zur Folgeinstanz. Die Fälle zu V1, V2 und V4 in `ProzessStandwahlPostgresTest` schreiben das berechnete
  `x_display_name` und seinen unbestimmten Wert mit Beleg direkt im Speicher. V4 fährt dort `ASSIGN_ROLE` am
  Regelschritt und am Befehl, `UPDATE_OBJECT` und `END` als Unit.
- **`make process-proof-check`:** Die Prüferlisten nennen die Körper, die der Umbau verschob: `ProcessKernel.decided`,
  `ProcessCommandStep.undetermined` und `proven` sowie `reason`, `based` und `resultsWith` in derselben Datei.

| Zelle | Zusätzliche Läufe | Rote Mutation |
|---|---|---|
| V1 | E2E mit echter Kette: U aktiviert eine Fassung der Berechnung, deren Wert U nützte; sie weist ihn ab, danach endet Us Rolle mit `ADDED_IDENTITY` und Folgeinstanz | der Fehler von N beendet den Versuch; `UNDETERMINED_ATTRIBUTE` verdrängt `ADDED_IDENTITY` |
| V2 | die `decisionId` ist die Kennung, die die Auswertung auf O ergab | eine beliebige Kennung |
| V3 | der Warteschritt auf dem Weg von O ist ein `WAIT_FOR_EVENT` | `WAIT_FOR_EVENT` beendet die Suche |
| V4 | der Entzug steht hinter `ASSIGN_ROLE` bzw. `UPDATE_OBJECT`, je am Regelschritt und am Befehl: gescheiterter Versuch, nichts wirkt | der Kern sucht den nächsten Entzug statt des nächsten Befehls |
| V13 | die `decisionId` ist die Kennung der Auswertung am Stand beim Schritt, in (d) die von N | eine beliebige Kennung |
| V2 | eine frühere Regel ergab auf N „ja“, auf O „nein“, und erst nach dem fälligen Regelschritt verzweigt ein `BRANCH` darauf | allein das Resultat des fälligen Schritts kommt von O |
| V3 | hinter dem Entzug auf dem Weg von O liest eine Regel ein Attribut, das schon beim Ereignis unbestimmt war | der Weg von O wird bis `END` ausgewertet |
| V3 | hinter dem Entzug scheitert die Regel auf O aus einem anderen Grund | allein ein unbestimmtes Attribut dahinter wird übergangen |
| V5 | O liest unbestimmt, N scheitert anders oder ihm fehlt ein Beleg: ein gezählter Versuch | der Fehler von N entscheidet |
| V6 | ohne Liste und ohne Herkunftsbeleg der Ereignisversion am `EVALUATE_RULE`: gescheiterter Versuch, kein `FAILED` | die Herkunft wird vor der Liste geprüft |
| V7 | ein Feld ohne Wert steht vor dem Feld, das unbestimmt liest | das erste Feld ohne Wert entscheidet |
| V8 | einer Zwischenversion, die `k` ändert, fehlt der Beleg, am Befehl und am `EVALUATE_RULE`: `FAILED` mit `PROVENANCE_MISSING` | die Fremdherkunft von N wird übergangen |
| V9 | zusätzlich mit der echten Auswertung in der Klasse für V12 | wie V9 |
| V13 | (d) die Auswertung am gespeicherten Objekt liest unbestimmt, N unter der Sperre hat ein Ergebnis | das Ergebnis von N wird übergangen; es trägt `processBasis` |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (7) Satz 1: N ergibt keinen Befehl | V1, V2, V7 |
| (7) „und ist nach (4) nicht zu warten“ | Ausnahme: [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) W11, [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| (7): Attribut auf O offen; Urheber der fremd festgestellten Änderungen | Ausnahme: [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), [slice-648](../done/slice-648-entzug-im-zweifel.md), [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| (7): O trägt es aus der Ereignisversion und führt zum Entzug; Urheber von O; kein gescheiterter Versuch | V1, V3, V9 |
| (7): sonst gilt k), andernfalls scheitert der Versuch; `SPEC-340` Nr. 3 d) und Nr. 7 a) | Scheitern: V4, V5, V8; k) mit belegter Änderung am auslösenden Objekt: Ausnahme, [slice-703](../open/slice-703-weiterlaufen-bei-unbestimmtem-attribut.md) |
| (7): hinzugekommen sind auch Identitäten fremder Änderungen; f) | V10 |
| (7): der nächste Befehl zählt auch hinter Warteschritten, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT` | Warteschritte: V3; anderer Befehl davor: V4; `INVOKE_ACTIVITY` und `EMIT_EVENT`: Ausnahme, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) und [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) |
| `SPEC-123`: `UNDETERMINED_ATTRIBUTE`, Vorrang von `ADDED_IDENTITY` | V10 |
| (7): Regelschritt mit `decisionId` und Beleg der Auswertung auf O; `SPEC-462` Nr. 3; `SPEC-124` | V2, V3 |
| `SPEC-462` Nr. 2 c) und Nr. 3: Ohne unbestimmtes Attribut gilt am Regelschritt der Stand beim Schritt | V13 |
| `SPEC-401` Nr. 4 g): fehlende Herkunft, gelöschte Ereignisversion | V8 |
| (7): Regelschritt im Zweifel | Ausnahme: [slice-648](../done/slice-648-entzug-im-zweifel.md) Z11 |
| (7): der folgende Befehl wertet neu aus | V2, V11 |
| `SPEC-457` Nr. 5 a): direkte Attribute allein aus der Instanz des Kandidaten, Version der Position; Relationen aus der bisherigen Lesesicht | V2, V7; V5 |
| Nr. 5 a): Version einer überlagerten oder entfernten Position | Ausnahme: ohne eigene Einträge gibt es keine; mit Einträgen [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| Nr. 5 a): Vergleich eines pseudonymisierten Werts | Ausnahme: [slice-635](../done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| Nr. 5 a): gemeinsamer Lesestand beider Kandidaten, auch nach fremder Änderung | V12 |
| Nr. 5 a): Mandant vor jedem Zugriff | bestehender Fall in `ProcessStepEvaluationTest.kt` |
| Nr. 5 a) schweigt zur Auswertung nach einer eigenen Schreibung derselben Transaktion | Der Slice braucht sie nicht: V11 hält die Reihenfolge |
| (6): ohne Liste gilt (7) nicht | V6 |
| a), letzter Absatz: Urhebermengen aus dem neuesten Stand | V9 |
| `SPEC-401` Nr. 4 h), neuntens und zwölftens | Tabelle in §1 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Neuntens“ (`make test`, `make e2e-embedded`): „der Schritt Versuche verbraucht“ · „nur nach dem Warten“ · „`EVALUATE_RULE` ausgenommen“ · „O eine Rolle vergibt“ | V1 · V1 · V2 · V4; mit eigener Schreibung [slice-643](../open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); „vor dem Auslöser“ und „Stand ohne die Stelle“ [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zwölftens“ (`make test`), Teil „O die Urheber aus der Ereignisversion“ | V9 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function, übrige Zeilen | Ausnahme: „Zehntens“, „Elftens“ [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md); „Speichervertrag“ [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) |
| DoD Befehl / Regelschritt | V1, V3 bis V12, K1 / V2 bis V6, V8, V10 bis V13, K1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md)
und
[slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) liegen in `done/`, und kein
Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessKernel.kt` oder `ProcessStepEvaluation.kt`. Der
Operator hat den Bau am 2026-12-23 freigegeben; der Slice beginnt, sobald einer der drei Plätze frei ist. §3 ist gegen
den Zweig von slice-650 gelesen (`7b3d5c246`); ändern Review oder Verifikation dort `ProcessKernel.kt`, liest der
Planner die Zeile vor dem Start neu.

**Reihenfolge zu slice-696 und slice-633:** Dieser Slice geht vor
[slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md). Inhaltlich braucht keiner den
anderen, und den Hauptcode teilen sie nicht. Gemeinsam sind `ProzessStandwahlPostgresTest.kt`, `soll.tsv` und
`docs/user/regelpakete.md`; außerdem prüft slice-696 mit W1 bis W5 die Wahl zwischen N und O, die dieser Slice ändert.
Beide laufen deshalb nacheinander.
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
ändert `ProcessKernel.kt` und `soll.tsv` und läuft ebenfalls nicht daneben.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md)
und [slice-648](../done/slice-648-entzug-im-zweifel.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Liefer-Punkt „Regelschritt“ geht als eigener Slice, mit V2, V13 und den Teilen
  von V3, V4, V6, V8 und V10 bis V12 am `EVALUATE_RULE`, vor
  [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md).
- `in-progress` → `open` (blockiert): Der Regelschritt kann das auslösende Objekt nicht sperren, ohne die Folge aus
  `SPEC-386` Nr. 6 zu verletzen; der Architect entscheidet. Ebenso, wenn ein Kandidat erst nach einer Schreibung
  derselben Transaktion auszuwerten ist: Dazu sagt `SPEC-457` Nr. 5 a) nichts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bis [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md)
  entzieht der Schritt, statt eine
  Neuberechnung nach einer Aktivierung abzuwarten. Er nimmt damit höchstens eine Rolle, die der neue Wert erhielte —
  **Ausgang:** eingetreten als Grenze des gebauten Stands, übergeben an slice-642: Zelle W11 verlangt das Warten vor dem
  Entzug, am Befehl und am Regelschritt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Closure, 2026-12-24.** Wird ein berechnetes Attribut nach dem Ereignis unbestimmt, endet die Rolle jetzt aus dem Stand
des Ereignisses, statt dass der Prozess nach seinen Versuchen mit `FAILED` stehen bleibt. Das gilt am Befehl und am
Regelschritt, solange der Prozess am auslösenden Objekt nichts geschrieben hat.

- **Was hat funktioniert:** Das Startreview ergänzte V13; der gewöhnliche Regelschritt blieb damit nachweislich, wie er
  war. V12 läuft mit der echten Auswertung.
- **Was ging anders als geplant:**
  - F-1: Die E2E-Fälle schrieben den unbestimmten Wert von Hand. Ein Fall fährt jetzt die ganze Kette, von der
    abgewiesenen Berechnung bis zur Folgeinstanz.
  - F-2: Der Umbau zog sechs Körper in neue Methoden, die `make process-proof-check` nicht kannte. Das Gate blieb grün
    und hielt sie nicht mehr. Die Prüferlisten nennen sie jetzt.
  - V-1: Kein Fall hielt, dass der nächste **Befehl** zählt und nicht der nächste Entzug. V4 hat dafür vier Läufe mehr.
- **Berichte:** [Startreview](../../../reviews/2026-12-23-plan-slice-651-startreview.md): 2 MEDIUM, 3 LOW,
  eingearbeitet.
  [Review](../../../reviews/2026-12-24-slice-651-review.md) mit Nachschau: 2 MEDIUM, 1 LOW, behoben mit `2ee2a2634`;
  2 INFO, unten mit Träger.
  [Verifikation](../../../reviews/2026-12-24-slice-651-verifikation.md): bestätigt mit der Auflage V-1; 1 MEDIUM, 4 LOW,
  1 INFO, alle behoben mit `2ee2a2634`. Die Nachschau hat das bestätigt.
- **Läufe zur Closure,** nach dem letzten Merge von `main` (`b3573b461`):

  | Lauf | Commit | Exit | Nachweis |
  |---|---|---|---|
  | `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung` | `7b67e37cd` | je 0 | Angabe des Koordinators; dazu Stempel und Matrix in `223d967e3` |
  | `make gates` | `223d967e3` | 0 | Gate-Nachweis nennt diesen Commit |
  | `make e2e-embedded` | `223d967e3` | 0 | Laufnachweis: 267 Fälle, kein Fehler, keiner übersprungen; darin „nach der abgewiesenen eigenen Berechnung endet die Rolle aus dem Stand des Ereignisses“ aus `MutationRightsBackgroundPostgresTest` (F-1) |
  | `make keycloak-e2e-embedded`, danach | `223d967e3` | 0 | Laufnachweis: 14 Fälle und der ganze Weg, kein Fehler, keiner übersprungen |

  Der Laufnachweis von `make keycloak-e2e-embedded` nennt den Arbeitsbaum nicht sauber: Kurz nach dem Beginn des ersten
  Laufs kam die Nachschau im Review-Bericht hinzu. Geändert war bei der Closure allein diese Datei. Sie liegt unter
  `docs/` und gehört zur Ausnahme nach `SPEC-542` Anm. 10 Nr. 6 b); der Lauf gilt. `make e2e-report` nähme ihn nicht an.

  Zwischen `7b67e37cd` und `223d967e3` ändern sich allein Matrix und `stempel/`, danach allein Dateien unter `docs/`.
  `tools/repo/stempel.sh check`, die Prüfung von `make stempel-check`, nennt keine Einheit ohne gültigen Stempel.

  **Lauf auf `main`:** `make gates` Exit 0 auf `d7221a4e5`, nach dem Merge und vor dem Push.
- **Lerneintrag, benannte Spec-Lücke:** `SPEC-123` lässt offen, welchen Grund das Audit an einem `EVALUATE_RULE` nennt,
  wenn erst der spätere Entzug eine hinzugekommene Identität betrifft (F-4). Gebaut ist `UNDETERMINED_ATTRIBUTE` am
  Regelschritt und `ADDED_IDENTITY` am Befehl; die Folgeinstanz entsteht in beiden Lesarten. Den klarstellenden Halbsatz
  schreibt der Architect.
- **Beobachtungs-Register:** neu
  [Wächter ohne Gegenstand](../observations/BEO-ALL/waechter-verliert-gegenstand-beim-umbau/evidence/slice-651.md)
  (F-2).
  Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-651.md) (V-1 bis V-3),
  [Beleg auf anderem Weg](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/evidence/slice-651.md) (F-1),
  [Lesart offen](../observations/BEO-ALL/praezisierung-laesst-lesart-offen/evidence/slice-651.md) (F-4),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-651.md) (F-3,
  Nachschau),
  [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-651.md) (V-4),
  [Nachweis ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-651.md) (V-5),
  [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-651.md) (V-6) und
  [Änderung im Lauf](../observations/BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie/evidence/slice-651.md)
  (Lauf mit Keycloak).
- **Offen mit Träger:**

  | Punkt | Träger |
  |---|---|
  | F-4: Halbsatz in `SPEC-123` | Architect; [slice-648](../done/slice-648-entzug-im-zweifel.md) §6 verlangt ihn vor dem Start, weil er die Gründe erweitert |
  | KDoc des neuen E2E-Falls sagt „nein“, der Wert von `x_display_name` ist „gesperrt“ | [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) §6, sofern kein Slice davor `MutationRightsBackgroundPostgresTest.kt` ändert. Hier hätte die Änderung beide E2E-Läufe neu ausgelöst |
  | V4 hinter `EMIT_EVENT` und `INVOKE_ACTIVITY` | [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) und [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) |
  | Warten auf die Neuberechnung nach einer Aktivierung | [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) W11 |
- **Risiken aus §6:** eines, eingetreten und übergeben; Begründung dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-process` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2026-12-23 gesichtet, nach
der Closure von slice-617. Für diesen Slice gelten:

- `BEO-ALL/tragende-stelle-ohne-fall`: Jeder Teil der Bedingung (leere Liste, Ausgang der Auswertung, Art des nächsten
  Befehls, Schritte dazwischen) bekommt seine Mutation.
- `BEO-ALL/fall-rot-an-anderer-stelle`: In V2, V9 und V12 unterscheiden sich O und N im Aufbau; das Protokoll nennt die
  Meldung, nicht nur „rot“.
- `BEO-ALL/orakel-trennt-abweisungswege-mit-gleichem-code-nicht`: V4 bis V6 und V8 enden mit demselben Ausgang; je Lauf
  belegt der Fall, welcher Weg ihn liefert.
- `BEO-ALL/fitness-mutation-wirkungslos`: Die vier Mutationen zu „Neuntens“ werden am Fall geprobt.
- `BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade`: V6 hält Instanzen ohne Liste.
- `BEO-ALL/double-und-adapter-weichen-an-randform-ab`: Der neue Ausgang gilt auch für die gestellten Auswertungen der
  Tests; V12 läuft mit der echten.
- `BEO-ALL/benannt-statt-gebaut-ohne-traeger` und `BEO-ALL/plan-tabelle-neben-dem-code`: Tabelle in §1 und §3 vor dem
  Review gegen den Diff.

Alle berührten Sub-Areas GF.
