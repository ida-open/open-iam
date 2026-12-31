# Slice slice-699: Prozess nach einem Scheitern am geänderten Stand weiterlaufen lassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h), „Boundary (Scheitern durch spätere
Änderung)“ ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md), beide in Teilen abgelöst

**Berührte Spec-Stellen:** `SPEC-401` Nr. 1, 3 b) und e) (3), Nr. 4 a) und c) bis k) · `SPEC-123` · `SPEC-124` ·
`SPEC-386` Nr. 9 b) · `SPEC-462` Nr. 3 und Nr. 4 · `POL-E2E-064` · `SPEC-542` Anm. 10 · `ARC-004`
— gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-699)

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess soll einer Person U eine Rolle entziehen und scheitert davor, weil jemand die auslösende Angabe
geändert, erneut gesetzt oder entfernt hat. Er läuft dann mit den Angaben beim Auslöser weiter, lässt aus, was nicht
entzieht, und der Entzug tritt ein. Einen älteren Wert schreibt er dabei nie, und niemand erhält aus einem ausgelassenen
Feld eine Rolle.

**Ist im Code:** Die Wahl zwischen N und O liegt in `ProcessStandwahl.kt` und `ProcessCommandStep.kt`,
der Regelschritt in `ProcessKernel.kt` und `ProcessCommandStep.evaluateRule`, der Rückwechsel in
`ProcessWegwechsel.kt`. `ProcessRejection.kt` ermittelt die noch erreichbaren Entzüge. Nach der Prüfung
auf eigenen Vorteil läuft die Instanz bei einem auslassbaren Befehl und einem ausstehenden Entzug
gemäß Nr. 4 k) weiter. Bei unbestimmtem Attribut und offener Position gelten die eigenen Regeln
aus Nr. 4 a). Ausfälle nach Nr. 3 e) (3) zählen keinen Versuch.

**Warum ein Slice:** Nach dem Auslassen steht am ausgelassenen Feld noch der alte Wert. Ohne das dauerhafte Kennzeichen
liest ein späterer Schritt ihn als gültig und könnte einer dritten Person danach eine Rolle geben (R15 (b)).
Weiterlaufen und Kennzeichen gehen deshalb gemeinsam nach `main`. Ein erster Teil allein müsste diese Fälle erkennen und
abweisen; das verlangte dieselbe Prüfung der gelesenen Positionen und eine Zwischenregel, die die Spezifikation nicht
führt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `REQUEST_ASSIGNMENT` als Teil von R8 — [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) (S5):
  Der Befehl hat bis dahin keinen Handler.
- Kein Weiterlaufen, wenn O eine offene Position liest, außer am ausgelassenen Feld: Dafür gelten die Ausgänge aus
  [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
  [slice-648](../done/slice-648-entzug-im-zweifel.md).
- Keine ungezählte Wiederholung bei einem Ausfall —
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md);
  hier steht allein, dass ein Ausfall kein Weiterlaufen auslöst.
- Kein Weiterlaufen, wenn ein anderes Objekt den Wert belegt, für andere Auslöser als `ObjectChanged.v2` und für einen
  Entzug, den allein eine Activity ausführt:
  [ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) nimmt diese Grenzen hin.
- Kein Weiterlaufen bei `EVALUATION_BASIS_DORMANT`: die beiden Fälle in `SPEC-401` Nr. 4 k) (1) dazu, die Ergänzungen in
  (3), (4) und (6) sowie die Fälle sechzehntens bis neunzehntens in h) trägt
  [slice-703](../open/slice-703-weiterlaufen-bei-unbestimmtem-attribut.md) nach
  [ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md).
- Keine Nachtragsliste für Ausgelassenes: Der Hinweis steht im Audit; die Entscheidung sieht nicht mehr vor.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Weiterlaufen und Auslassen:** Die Wahl nach `SPEC-401` Nr. 4 k) (1) bis (4) und (6); R1 bis R10, R12, R13, R16,
      Z1 bis Z6 und Z8 sind grün, ihre Mutationen rot.
- [x] **Spätere Schritte:** `omitted` und `afterRejection` stehen dauerhaft an der Instanz und gelten nach
      `SPEC-401` Nr. 4 k) (5) und (7); R11 und R15 sind grün, auch nach einem Neustart, ihre Mutationen rot.
- [x] **Nachweis:** Das Audit nennt das Weiterlaufen ohne Wert und Attribut, bestehende Prüfsummen bleiben gleich (R14,
      Z7); `POL-E2E-064`, R1, R4 und R9 laufen in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Bestand: Vor dem Start liest der Planner jeden Fall, der nach einem Scheitern oder einem eigenen Vorteil `FAILED`
      erwartet, auf einen späteren Entzug. Folgt einer, kehrt sich die Erwartung um, sonst bleibt der Fall unverändert
      grün; „Fall → Ziel“ nennt die ersetzten (`make umzugsbilanz`).
- [x] `docs/user/regelpakete.md` und `docs/user/auftraege-und-warteschlangen.md` nennen, wann ein Prozess weiterläuft,
      was er auslässt, dass die Instanz dann regulär endet, wo das Audit es zeigt, dass jemand Ausgelassenes von Hand
      nachträgt und welche Grenzen gelten. `docs/user/betrieb-audit.md` erklärt Grund, Fehlercode und Kennzeichen.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Ändert der Bau Start oder Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal zusätzlich
      vor dem Review; die Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün.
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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`, `ProcessCommandStep.kt` | update | Voraussetzungen, Wahl von O nach einem Scheitern, Auslassen, Zählung, Urheber von O und N |
| `ProcessPathWrite.kt` in `blf-process` | ergänzen | Gemeinsamer Weg der gespeicherten Entscheidungen für die Nachprüfung mit und ohne Relationspfad. `ProcessPathWriteTest`, `ProcessOwnWritesTest` und der JVM-Nachweis prüfen die Bindung. |
| `OpenRoutes.kt`, `OpenRevocations.kt` in `blf-process` | abgleichen | Eigene Suche für k) (1) auf O, bei noch nicht ausgeführter Regel beide Ziele eines `BRANCH`, auch hinter Warteschritt und `EMIT_EVENT`. Z1a liegt bei slice-297. Die Auswahl nach a) (5) und (7) bleibt getrennt. |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | `EVALUATE_RULE` hält das Resultat von O; `OWN_ADVANTAGE_REJECTED` beendet nicht mehr in jedem Fall |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessWegwechsel.kt`, `OriginalState.kt`, `OriginalStateRecording.kt`, `ProcessInstances.kt` | update | `afterRejection`, `omitted`, ihr Lesen und Schreiben, Gültigkeit nach einer Fremdversion und `adoptedCauses` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessRelationCommands.kt`, `ProcessCandidates.kt` in `blf-api`, eigener Test auf Basis von `RelationCommandsFixture` | prüfen / ergänzen | Vorbereiteter Befehl für `REPLACE_RELATION` meldet, ob die bisherige Beziehung unter der Sperre besteht. Normale Ersetzung nach Nr. 1 bleibt erhalten. |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditProcessSelection.kt`, `tools/repo/ports/signaturstand.txt` | update | `REJECTED_FALLBACK`, `rejectedCode`, `omitted`; bestehende Aufrufformen bleiben |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/AuditProcessSupplement.kt` | update | kanonische Bytes nur bei Werten |
| `StandwahlFixture.kt`, `ProcessUndeterminedAttributeTest.kt`, `ProcessOriginalStateRecordingTest.kt`, `ProcessInstancesTest.kt` und neue Fälle zum Weiterlaufen in `blf-process` | prüfen / ergänzen | Unit-Zellen R1 bis R16 und Z1 bis Z8, insbesondere V8 aus slice-651 |
| `AuditProcessSelectionTest.kt` (`blf-api`), `AuditProcessSelectionSupplementTest.kt` (`blf-model-tests`), `ChainedAuditWriterTest.kt` (`blf-security`), `AuditSupplementVectors.kt` und neue Fälle in `blf-persistence-postgresql`, `src/integration/` | update / neu | R14 und gespeicherter Entwurf, Neustart und Konkurrenz R11, R12, R15 |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/AuditLogContract.kt` | ergänzen | R14 im Fall `PERS-CT-07` des Ports `audit-log` über Speicher und PostgreSQL |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractViolationTest.kt` | ergänzen | `CHAIN_SHARED` trifft neben `ISO-06` auch die zusätzliche Mandantenkette von `PERS-CT-07` |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessfortsetzungDurchstichTest.kt`, `ProzessPseudonymFixture.kt` | neu / ergänzen | E2E mit eindeutigen Werten, Tresor, neuem Prozesskern und konkurrierender Belegung. Die Urheber-Fixture bleibt bei slice-562. |
| `docs/user/regelpakete.md`, `docs/user/auftraege-und-warteschlangen.md`, `docs/user/betrieb-audit.md` | update | Folgen nach §2 und Auswertung des Audits |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `tools/repo/process-proof/JvmProofPolicy.java` | ergänzen | Auswahlliste für die Entscheidung zur Fortsetzung und die Helfer der Befehlsvorbereitung |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Abgleich mit dem Bestand auf `cee6dedbd`.** `OpenRoutes` verfolgt auch Kanten hinter einer Meldung.
`OpenRevocations.advance` begrenzt die für einen Entzug im Zweifel geeigneten Wege an einer ausstehenden
Meldung oder Schreibung. `ProcessStandwahl.revocation` für das unbestimmte Attribut endet an der nächsten
Wirkung. Beide zählen `END_ASSIGNMENT` und `DELETE_RELATION`. Bei k) zählt auch `REPLACE_RELATION`.
R3 prüft die gesperrte bisherige Beziehung, denn in `ObjectProcessRelationCommands.prepare` kann auch die
Anlage ohne bisherige Beziehung `APPLIED` ergeben. Z1 hält den Unterschied der Wege, Z6 die Grenze aus V4.

**Bestehende Fehlerfälle.** In `blf-testing` ergänzen `ProcessValidationKernelWorld.kt` und
`ProcessPseudonymKernelWorld.kt` jeweils einen Aufbau ohne den nachfolgenden Entzug. Die Varianten mit
`ObjectChanged.v2` bei Anlage führen in beiden Welten von `setzen` zu `beenden` (`END_ASSIGNMENT`).
Die Abweisungen von N, von O nach der Vorteileprüfung von N und bei eigener Begünstigung auf beiden
Ständen führen dann zum Auslassen. Die Varianten ohne Entzug prüfen den Fehler samt seiner Zählung.
Bei den Zuweisungen in `ProcessStandwahlTest`, `ProzessStandwahlPostgresTest` und `ProzessRechtePostgresTest`
folgt auf dem gewählten Zuweisungsweg kein Entzug. Dasselbe gilt für die Befehle in
`ProzessValidierungPostgresTest` und die getrennten Prozesse in `ValidierungDurchstichTest`.
Bei abgewiesenem letztem Entzug ist kein weiterer erreichbar. Die offenen Positionen aus
`ProcessOpenPositionTest` und `ProcessRevocationTest`, fehlende Herkunft, Ladefehler und erschöpfte Leases
bleiben eigenen Ausgängen unterworfen. Kein Fall wechselt den Quellsatz.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessValidationStepTest` „die Validierung allein fuehrt nicht zu O“ | `ProcessValidationStepTest` „die Verletzung auf N lässt allein mit ausstehendem Entzug aus“ | Ziel hält alles |
| `ProcessValidationStepTest` „ein O, das die Validierung verletzt, wirkt nicht“ | `ProcessValidationStepTest` „die Verletzung auf O nach dem Rückgriff lässt allein mit ausstehendem Entzug aus“ | Ziel hält alles |
| `ProcessValidationStepTest` „wer die Validierung oeffnete und beguenstigt ist, laesst den Schritt ohne Wiederholung scheitern“ | `ProcessValidationStepTest` „die eigene Begünstigung auf beiden Ständen endet ohne Entzug endgültig“ | Ziel hält alles |
| `ProcessPseudonymStepTest` „der fremde Eintrag desselben Klartexts wird neu geprüft“ | `ProcessPseudonymStepTest` „die erneute Prüfung mit fremder Form lässt allein mit ausstehendem Entzug aus“ | Ziel hält alles |

Für Objektänderung und Beziehungsanlage lauten O und N bei der ersten Verletzung „erlaubt“ und
„verboten“, nach dem Rückgriff „verboten“ und „vorteil“. In der dritten Zeile nützen „erlaubt“
und „anders“ beide der Person, die die Validierung geöffnet hat. Der Auftrag zum geschützten Feld
nennt auf O „erster“ und auf N „zweiter“. Die erneute Vorbereitung liest nach dem Konflikt die
fremde Form von „zweiter“. Die Abweisung eines ausgelassenen N erzeugt kein eigenes Audit.

V8 in `ProcessUndeterminedAttributeTest` prüft mit R4 `EVALUATION_ERROR` und
`EVALUATION_BUDGET_EXCEEDED` am Regelschritt und am Befehl. Der Aufbau `simple()` führt auf O
über „nein“ zum Entzug. Die Auswertung auf N scheitert unter der Sperre, auf O gelingt sie.
Scheitert auch O, zählt ein Versuch. Der Fehler der ersten Auswertung am gespeicherten Objekt
allein belegt kein Scheitern unter der Sperre. Für die übrigen Codes bleiben V8 und die Grenze aus R10 bestehen.

**Stufen für R11, R12 und R15.** Die Integration prüft am PostgreSQL-Adapter den wieder gelesenen Zustand
und den Konflikt zweier Transaktionen samt Rollback. Nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b) bleibt der Kern außerhalb dieses
Quellsatzes. Die Durchstiche prüfen zusätzlich die Fortsetzung durch den Kern nach Neustart und nach
dem Konflikt, einschließlich Zählung und einmaliger Wirkung.

**Benannt statt gebaut.** Die Liefer-Punkte setzen am fälligen Prozessschritt an. Für
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
prüfen R11 und R15 die Fortsetzung aus dem gespeicherten Stand, R12 den Abbruch ohne Teilwirkung.
Der Neustart belegt keinen Absturz vor Bestätigung des Auftrags. Die Verbote und Grenzen zu unbekannten
Schritten, Kreisen, Freigabe und Standwechsel, veränderten Nachrichten und ihrem Inhalt, Fristen, Sperren,
Broker und Ereignissen vor Aktivierung liegen außerhalb dieses Wegs.

Für [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) prüfen D1, R1 bis R9b und R15
die spätere Änderung, das Auslassen und den Schutz vor einem eigenen Vorteil. Z3 prüft die Urheber beider
Kandidaten, R10 die Ausfälle beim Schritt. Die Fälle setzen die Prüfung durch die Policy voraus. Sie belegen
weder deren Entscheidungsregeln, Grenzen, Simulation, Schutz des ersten Modells oder der Aktivierung noch
die Rechte aus Sicherheitskontext, Identität, Beziehungen oder Mandantenverwaltung. Außerhalb liegen auch
die übrigen Verbote und Grenzen zu Anlage, zeitgesteuerten Übergängen, eigenen Rollen, Angeboten, Anfragen,
Hintergrundrechten, Zielsystemen, Bestätigungen, Sicherheitssperren, Regelpaketfreigaben und Zusammenwirken
mehrerer Zuweisungen. R9 belegt keinen Wechsel von Hand oder per Anfrage angelegter Zuweisungen.
Die Ausnahmen aus §1 gelten auch für die Satztabelle.

**Größe:** drei Liefer-Punkte. Keine neue Tabelle oder Spalte.
**Bauabgleich bei `2b630e52b`.** Gegenüber dem Startabgleich gibt es unter `blf/`, `referenzanwendung/`
und `spec/` kein Delta. Die Übergaben von slice-617, slice-641, slice-648, slice-650, slice-651, slice-696 und
slice-434 passen zu den Grenzen aus §1 und „Benannt statt gebaut“ in §3. Die drei Lieferpunkte betreffen die
Schrittwahl, die gespeicherte Fortsetzung und deren Nachweis. Die Matrix unten bindet ihre Fälle an
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h).

| Weitere Stelle | Änderung | Grund |
|---|---|---|
| `ProcessRejection.kt`, `ProcessVersionHistory.kt`, `StepSourceFailure` in `ProcessStepSource.kt`, `StepFailure.kt` | ergänzen | Wege zu Entzügen, gelesene Positionen, Abweisung von O neben dem Fehler von N |
| `OriginalStateFixture.kt`, `ProcessPathWriteTest.kt`, `ProcessOwnWritesTest.kt` in `blf-process` | update | Befehlseinstieg `chooseCommand` ruft wie die offene Regel die zentrale Wahl `choose` auf. `CandidateOriginStructureTest` prüft weiterhin den einzigen Erzeugungsort der gesperrten Grundlage. |
| `ProcessRejectionTest.kt`, `ProcessFallbackRouteTest.kt`, `ProcessPreviousRelationTest.kt` | ergänzen | R1 bis R16 und Z1 bis Z8, gesperrte bisherige Beziehung |
| `ProcessRejectionIntegrationTest.kt`, Durchstiche zur Prozessfortsetzung | ergänzen | R11, R12 und R15 nach der Stufentrennung unten |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/audit/supplement-vectors.tsv` | ergänzen | R14 mit kanonischem Inhalt und gespeichertem Entwurf der ausgelassenen Auswahl |


**Zustandsraum:** Befehlsart (acht) × Kandidat (N gewählt, O gewählt, beide gleich) × Ausgang von N (wirkt, abgewiesen,
nicht auswertbar, eigener Vorteil, Ausfall, nicht eingerichtet, Versionskonflikt) × Ausgang von O (wirkt, abgewiesen,
eigener Vorteil, Ausfall) × Entzug auf dem Weg von O (keiner, dieser Schritt, später, hinter Verzweigung, Warteschritt
oder Activity) × ausgelassenes Feld (nicht gelesen, gelesen, seither geändert) × wer änderte (U, ein Dritter, niemand).
Rangfolge: Ausfall vor Weiterlaufen; eigener Vorteil von N zuerst nach d), danach nach k).

U ist die Person, deren Rolle der Prozess am Ende beendet, N der gesperrte Stand, O der Stand des Ereignisses. „Weiter“
heißt: Der Schritt ist erledigt, kein Versuch gezählt, die Rolle endet genau einmal, und das Audit nennt
`REJECTED_FALLBACK`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R1 | `UPDATE_OBJECT` übernimmt eine Angabe; U ändert sie auf einen vergebenen Wert; je gewöhnliches, stabiles und rückführbares Attribut | weiter mit `omitted`, Feld unverändert, nichts im Tresor | Unit, E2E | kein Weiterlaufen; der Wert von O wird geschrieben |
| R2 | wie R1, je ungültig nach Schema, vom Wächter abgewiesen, Validierung verletzt | weiter | Unit | allein Eindeutigkeit löst aus |
| R3 | `REPLACE_RELATION`; U nennt als Ziel ein fehlendes Objekt und eines falschen Typs; bisherige Beziehung besteht bzw. nicht | weiter mit der Beziehung zum ursprünglichen Ziel; ausgelassen | Unit | die Beziehung entsteht auch ohne bisherige |
| R4 | U entfernt die Angabe, die der Befehl liest; eigener Lauf: U gibt einer Angabe, die ein `EVALUATE_RULE` davor liest, einen Wert, an dem die Auswertung scheitert (die Zahl 0 als Divisor); ebenso `EVALUATION_BUDGET_EXCEEDED` auf N. Eigener Lauf: Auch die Auswertung von O scheitert | weiter; der Regelschritt hält das Resultat von O mit `decisionId` und den Urhebern von O und N; scheitert auch O, ein gescheiterter Versuch | Unit, E2E | nur Abweisungen der Vorbereitung lösen aus; der Regelschritt ist ausgenommen; allein `EVALUATION_ERROR` löst aus; O wird trotz gescheiterter Auswertung verwendet |
| R5 | (a) Angabe unverändert, ein anderes Objekt nahm den Wert; (b) O und N verschieden, beide unzulässig | (a) gescheiterter Versuch, danach `FAILED`; (b) weiter | Unit | (a) jedes Scheitern löst aus; (b) O wird vor dem Auslassen geprüft |
| R6 | R1 ohne Entzug auf dem Weg von O; Versetzung ohne zweiten Schritt | gescheiterter Versuch; sofort `FAILED` | Unit | die Bedingung „Entzug steht aus“ fehlt |
| R7 | wie R1, ein Dritter hat das Zielfeld nach dem Auslöser von Hand geändert, am auslösenden und an einem anderen Objekt | der Wert von Hand bleibt | Unit | O wird geschrieben |
| R8 | `ASSIGN_ROLE`, `CREATE_RELATION`, `CREATE_OBJECT` scheitern auf N, O ist zulässig | nichts vergeben oder angelegt, `omitted`, weiter | Unit | O wird ausgeführt |
| R9 | Versetzung: Der Prozess weist U die Rolle zur neuen Abteilung zu und beendet die alte. U ändert die Abteilung gültig bzw. ohne gültige Rolle, setzt sie erneut gleich, entfernt sie; ein Dritter ändert sie so, dass N scheitert bzw. gültig ist | alte Rolle endet; U erhält keine neue, außer im letzten Fall die zur neuen Abteilung | Unit; Änderung, gleicher Wert und ungültiger Wert auch E2E | nur ein gewähltes N löst aus; gleiche Kandidaten sind ausgenommen; die Prüfung eines auszulassenden Befehls entscheidet |
| R9a | U hat die Abteilung selbst gesetzt; danach löst eine andere Person den Prozess mit der Änderung eines anderen Felds desselben Objekts aus, und niemand ändert mehr etwas. Die alte Rolle hat ein Prozess desselben Regelpakets angelegt | alte Rolle endet genau einmal, U erhält keine neue, `COMPLETED` ohne gezählten Versuch; Audit `REJECTED_FALLBACK` mit `rejectedCode = OWN_ADVANTAGE_REJECTED` und `omitted`, dazu die Abweisung; keine Folgeinstanz | Unit | Ein eigener Vorteil bei gleichen Kandidaten führt nur dann weiter, wenn ein Urheber die Angabe nach dem Auslöser geschrieben hat |
| R9b | `REPLACE_RELATION` nützt U auf O und ist der letzte Entzug | keine Wirkung, Abweisung auditiert, ein Versuch mit dem Fehler von N | Unit | der eigene Vorteil von O beendet die Instanz sofort; der Versuch trägt den Fehler von O |
| R10 | N scheitert mit `POLICY_UNAVAILABLE`, `PSEUDONYMIZATION_UNAVAILABLE`, `CAUSES_MISSING`, `PORT_NOT_CONFIGURED`, `OBJECT_VERSION_CONFLICT`; O und N verschieden | Ausgang wie ohne k) | Unit | jeder Fehler löst aus |
| R11 | O führt auf den anderen Zweig, dort `ASSIGN_ROLE` und dann der Entzug | Wegwechsel mit `afterRejection`, nichts vergeben, Rolle endet; auch nach Neustart zwischen den Schritten | Unit, Integration | das Kennzeichen am Rückwechsel fehlt; es geht beim Neustart verloren |
| R12 | Zweite Transaktion belegt den Wert zwischen Prüfung und Schreiben von N | ein gezählter Versuch ohne Teilzustand, im nächsten Durchlauf weiter | Integration | Auslassen in der abgebrochenen Transaktion |
| R13 | Die spätere Änderung hat ein eigenes passendes Ereignis; einmal kam U hinzu, einmal ein Dritter | eigene Instanz; Folgeinstanz allein, wenn eine betroffene Identität hinzukam | Unit | Auslassen legt immer bzw. nie eine Folgeinstanz an |
| R14 | Audit-Kette mit Ereignissen vor und nach der Erweiterung | alte Prüfsummen gleich; kein Wert und kein Attribut in den neuen | Unit, `make contract-test` und PostgreSQL-Integration über `PERS-CT-07` | die neuen Felder stehen immer in den Bytes |
| R15 | R1 durch einen Dritten; danach liest eine Regel das ausgelassene Feld: (a) der Entzug tritt allein beim Wert von O ein; (b) davor steht eine Zuweisung an eine weitere Person nach dem Feld; (c) wie (a), jemand hat das Feld nach dem Auslassen von Hand geändert; (d) wie (b), ein für das Feld über eine Beziehung gelesenes Objekt ist gelöscht | (a) Rolle endet; (b) keine Zuweisung nach dem alten Wert, Rolle endet; (c) die Wahl nach c) gilt; (d) keine Zuweisung nach dem alten Wert, `FAILED` mit `PROVENANCE_MISSING` wie in slice-641 | Unit; (a) und (b) mit Neustart auch Integration | das Kennzeichen fehlt; es überlebt den Neustart nicht; es gilt trotz späterer Änderung; bei (d) wirkt N |
| R16 | V setzte lange vor dem Ereignis eine Angabe, die der Schritt liest; er wird ausgelassen: (a) O und N gleich, eigener Vorteil von V, niemand ändert danach etwas; (b) W ändert nach dem Ereignis die gelesene Angabe, N wird abgewiesen; (c) das Ereignis löste X aus, sonst wie (b), aber die Auswertung von N scheitert | (a) der Eintrag trägt `omitted` ohne `adoptedCauses`; (b) und (c) `adoptedCauses` nennt allein W | Unit | alle Urheber von N stehen darin, auch V; das Feld entsteht nur, wenn N wirkt; in (c) stehen die des Ereignisses darin |
| Z1 | Entzug auf dem Weg von O: hinter einem `BRANCH` nach noch nicht ausgeführtem `EVALUATE_RULE` in je einem Ziel; hinter Warteschritt und `EMIT_EVENT`; allein ein einschränkendes `UPDATE_OBJECT` | die ersten drei weiter; der letzte nicht | Unit | ein Ziel des `BRANCH` fehlt; die Suche endet an `EMIT_EVENT`; jeder einschränkende Befehl zählt |
| Z1a | Entzug hinter `INVOKE_ACTIVITY`; Entzug allein in einer Activity | der erste weiter, der zweite nicht | Unit | die Suche endet an der Activity; der Befehl einer Activity zählt als Entzug |
| Z2 | `END_ASSIGNMENT` und `DELETE_RELATION` auf O abgewiesen; auf O fällt die Policy aus | ein Versuch mit dem Fehler von N; kein gezählter Versuch | Unit | der Fehler von O zählt; der Ausfall zählt als Versuch; der Entzug wird ausgelassen |
| Z3 | Ein Dritter ändert die Angabe, sodass N über einen anderen Weg zum selben Schritt führt und dort scheitert; auf diesem Weg liest allein N eine Position, die U geschrieben hat. Der Entzug nach O höbe ein Verbot zu Gunsten einer Person auf, die allein Urheber von N ist, auch bei nicht auswertbarem N; ebenso mit `REPLACE_RELATION` als letztem Entzug | keine Wirkung, Abweisung auditiert | Unit | die Urheber von N fehlen, je Weg |
| Z4 | R15 (b) ohne einen Entzug danach; dieselbe Zuweisung wird auf N und auf O zulässig | ausgelassen, `COMPLETED` | Unit | (5) gilt nur bei ausstehendem Entzug |
| Z5 | Auslöser `RelationChanged.v2`; Instanz ohne belegte Ereignisgrundlage; Instanz ohne `originalState`, deren Befehl ausgelassen wird | Ausgang wie ohne k); wie ohne k); weiter, am Feld gilt danach die Wahl nach c) | Unit | k) gilt für jeden Auslöser; fehlende Liste bricht den Schritt ab |
| Z6 | U macht ein berechnetes Attribut unbestimmt, O trägt es aus der Ereignisversion; nächster Befehl von O ist `ASSIGN_ROLE`, kein Entzug danach | gescheiterter Versuch wie V4 aus slice-651, keine Rolle vergeben | Unit | `ASSIGN_ROLE` nach O wirkt |
| Z7 | Audit: Weiterlaufen bei hinzugekommener Identität, bei gleichen Kandidaten, am Regelschritt, nach (5), beim Wegwechsel aus R11; der spätere Schritt aus R11, den allein die Sperre auslässt | `REJECTED_FALLBACK` geht den anderen Gründen vor; `rejectedCode` nennt N, bei gewähltem O dessen Code, fehlt nach (5); `omitted` nur beim Auslassen; kein `REJECTED` von N; der spätere Schritt aus R11 nennt `RETURN_LIMIT` mit `omitted`, ohne `rejectedCode` | Unit | `ADDED_IDENTITY` geht vor; `rejectedCode` steht auch nach (5); `omitted` steht immer; der spätere Schritt nennt `REJECTED_FALLBACK`; `omitted` fehlt bei `RETURN_LIMIT` |
| Z8 | N nützt U, der Eintrag von U steht allein in einem Stand, den nur N liest; O verletzt eine Validierung (W5 aus slice-696); danach folgt ein Entzug. Eigener Lauf: kein Entzug danach | ausgelassen, weiter, `rejectedCode = VALIDATION_RULE_REJECTED`; ohne Entzug gescheiterter Versuch mit dem Fehler von O | Unit | k) gilt allein für ein nach c) gewähltes O; `rejectedCode` nennt den Fehler von N |
| D1 | `POL-E2E-064` mit seinen drei genannten Mutationen | wie dort | E2E | wie dort |

**Grenzen der Vorschau, Fehlerzählung und Abweisung.** Zu Z1 und R11 prüft
`ProcessFallbackRouteTest` hinter dem neuen Warteziel beide Regelergebnisse und einen Auswertungsfehler.
Die Vorschau endet vor der künftigen Auswertung. Zu Z4 und Z7 prüft der Fall auch eine frühere Lesung im
abgeschlossenen Befehl und die spätere Regel mit und ohne weiteren Entzug. Die Sperre gilt für die Eingaben
der Regel und des Wegs. Für die Herkunft zählt die Nennung nach k) (3).
`ProcessRejectionTest` prüft bei fehlender ausgelassener Pflichtangabe den gescheiterten Entzug auf O
mit der zusätzlichen Abweisung. Die Auswahl unterdrückt nach k) (5) nur den Fehlercode im Audit.
Zu R3 und Z2 entfallen in getrennten Proben jeweils die Prüfung auf Ersetzung, die auf einen späteren
Entzug und die auf `CommandRejected`. Die Änderungen betreffen `ProcessStandwahl`, `ProcessRejection`,
`ProcessCommandStep`, die beiden Tests und die Nachweise der Auswertung und der JVM-Formen.

**Weicheneingaben und belegte Eigenversionen.** Zu Z4 und Z7 zählen auch bei einer erfolgreichen
Folgeregel die gelaufenen Weichen. Eine spätere Fremdversion an der ausgelassenen Eingabe hebt die
Sperre auf, eine Änderung an einem anderen Feld lässt sie bestehen. Der abgeschlossene unabhängige
Befehl löst sie weder bei einem Fehler noch bei einem Erfolg der Regel aus.
Zu Z1, Z5 und R11 endet auch die Prüfung der damaligen Eingänge einer Eigenschreibung vor dem
ausstehenden Timer. `ProcessFallbackRouteTest` prüft die Kopie vor dem Entzug jeweils mit und ohne
Liste, bei abweichendem O oder N. Die Prüfung umfasst die gespeicherte Version, die Auswertung hinter
dem Timer und die Wirkung des Entzugs. `ProcessStandwahl` und `ProcessRejection` binden die
Vorschau der damaligen Eingänge an den belegten Weg. `JvmProofPolicy.java` und die Sollformen
erfassen auch die Nachprüfung der Eigenschreibung.

Z1a gilt, wenn [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) in `done/` liegt.
Liegt er noch nicht dort, trägt [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) die Zelle.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 k) (1): Entzug, Weg, `BRANCH`, Warteschritt, `EMIT_EVENT`, Activity | R6, Z1; Activity: Z1a, Ausnahme [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md), wenn er nach diesem Slice baut |
| (1): O liest keine offene Position | Ausnahme: [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und [slice-648](../done/slice-648-entzug-im-zweifel.md); ausgelassenes Feld R15 (d) |
| (1): N abgewiesen oder nicht auswertbar; eigener Vorteil zuerst nach d) | R1 bis R4; R9 |
| (1): O gewählt und abgewiesen; gleiche Kandidaten mit eigenem Vorteil | nach c) R9, nach d) Z8; R9, R9a |
| (1): N abgewiesen, O ungeprüft ausgelassen | R5 (b) |
| (1): Ausgenommene Fehler; fehlende Herkunft | R10; Z5 |
| (2): `END_ASSIGNMENT`, `DELETE_RELATION`; `REPLACE_RELATION`; auszulassende Befehle; Eintrag mit `omitted` | Z2; R3, R9b; R1, R8, `REQUEST_ASSIGNMENT` [slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) (S5); R15 |
| (3): Urheber von O und N | R9b, Z3 |
| (4): Regelschritt | R4 |
| (5): Ausgelassene Position, auch ohne ausstehenden Entzug, auch offen | R15; Z4; R15 (d) |
| (5): Befehl einer Activity nennt die ausgelassene Position | Ausnahme: [slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) (A11), wenn er nach diesem Slice baut; liegt er vorher in `done/`, trägt dieser Slice die Zelle A11 mit ihrer Mutation, ebenso A15 und A17; A15 trägt [slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md), solange er nicht in `done/` liegt |
| (6): Zählung; eigener Vorteil von O; Fehler erst beim Schreiben | R1, Z2; R9a, R9b; R12 |
| (7): Wegwechsel, spätere Schritte unter der Sperre; Folgeinstanz | R11; R13 |
| Nr. 3 e) (3), `SPEC-386` Nr. 9 b): kein `FAILED`, wenn k) gilt, sonst sofort | R9, R9a; R6 |
| Nr. 4 a) (7): sonst gilt k), wenn dessen Voraussetzungen vorliegen; andernfalls scheitert der Versuch | Scheitern: Z6 und V4 aus [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md); die beiden Fälle in k) (1) zum unbestimmten Attribut und zu verschiedenen Sichten: Ausnahme, [slice-703](../open/slice-703-weiterlaufen-bei-unbestimmtem-attribut.md) |
| Nr. 4 h): erster bis fünfzehnter Gegenfall zu k), im neunten auch die vorher gesetzte Angabe; sechzehnter bis neunzehnter | R1 bis R15, R9a, R9b; Ausnahme: [slice-703](../open/slice-703-weiterlaufen-bei-unbestimmtem-attribut.md) |
| `SPEC-123`, `SPEC-124`: neue Angaben | Z7, R14; R11, R15 |
| `SPEC-124`: `adoptedCauses` bei `omitted`; k) (2) letzter Satz | R16 |
| `SPEC-462` Nr. 3 und Nr. 4 | R4, R15 |
| Fitness Function [ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md), R1 bis R15 | gleichnamige Zellen in der dort genannten Stufe; R14 liest `make contract-test` als `audit-log` (`PERS-CT-07`) aus `make test` |
| DoD Weiterlaufen / Spätere Schritte / Nachweis | R1 bis R10, R12, R13, R16, Z1, Z1a, Z2 bis Z6, Z8 / R11, R15 / R14, Z7, D1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Zellen gegen die Spezifikation gelesen.
Das [Planreview](../../../reviews/2026-12-25-slice-699-plan-review.md) bestätigt die Korrekturen zum
[ersten Review](../../../reviews/2026-12-23-plan-slice-699-und-adr-0209-folgestellen-review.md).
R4 nennt die Zahl 0 als Divisor gemäß [Textreview](../../../reviews/2026-12-25-slice-699-text-review.md),
Z1a liegt bei slice-297, slice-434 ist Startbedingung, die Testpfade stehen in §3.
Der Text der Spezifikation ist gegengelesen
([Bericht](../../../reviews/2026-12-23-adr-0208-weiterlaufen-nach-scheitern-review.md)).

**Start** (`next` → `in-progress`):
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md),
[slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md),
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md),
[slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) und
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) liegen in `done/`.
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
`main`; er ändert `ObjectProcessRelationCommands.kt` ebenso. Der berichtigte vierte Gegenfall in `SPEC-401` Nr. 4 h)
liegt auf `main`; der Nutzer hat ihn am 2026-12-25 angenommen und den Bau nach Angabe des Koordinators am selben Tag
freigegeben. slice-651 geht voraus, weil er dieselben Dateien ändert und V4 dort den Fall zu Z6 festlegt. Der Planner
liest §3 dann gegen den Stand auf `main`.
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
[slice-767](../open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-648](../done/slice-648-entzug-im-zweifel.md),
[slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) und
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) ändern dieselben Dateien. Kein Slice in
`in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessCommandStep.kt`, `ProcessKernel.kt`, `ProcessWegwechsel.kt`,
`OriginalState.kt` oder `ObjectProcessRelationCommands.kt`.

Beim erneuten Abgleich sind ausschließlich folgende Nennungen späterer Arbeit ohne Anspruch zulässig.
[slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) §3 B benennt
`ProcessKernel.kt` für die Übernahme,
[slice-791](../in-progress/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) §3 B
`ProcessStandwahl.kt` für die Prüfung der Lesungen und
[slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) §3 B
`ProcessKernel.kt` für die Sperre von `advance` und `runDue`. Diese Pfade bleiben für die Genannten
bis zur Integration von 699 in `done/` und bis zur jeweiligen Übergabe ohne Anspruch und ohne Änderung.
776 übernimmt den Prozesskern erst nach 567.
[slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) §3 B
benennt `ObjectProcessRelationCommands.kt` für die Ereignisfolge beim Relationsbefehl. Die Datei
und ihre Fälle bleiben für 568 bis nach 699 und der Übergabe nach §4 von 568 ohne Anspruch und
ohne Änderung. Bei einem Anspruch oder einer Änderung greift die Sperre.

**Startabgleich am 2026-12-30 auf `main` bei `cee6dedbd`.** Alle sechs Vorgänger und slice-648 liegen in
`done/`. Der vierte Gegenfall nennt die entfernte Befehlsangabe und die Zahl 0 als Divisor am Regelschritt.
Die sechs Dateien sind frei. Geprüft sind §3 und §4 von slice-304 und slice-562 auf dem Hauptzweig und in
ihren Arbeitsbäumen, `git diff --name-only main...<zweig>` und `git status --short` einschließlich neuer
Dateien sowie die Prüfbäume von 304. Die Ausschlüsse der [Welle](../wave-004-kern.md) greifen nicht.

**Grenzen der Parallelität.** Die Laufzeit und ihre Testfälle bleiben bei
[slice-304](../done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), die Versionslesung,
`StandCauseStore.kt`, `postgresql-base.yaml`, `ProcessStepEvaluation.kt`, `ProcessCommandChecks.kt`,
`ProzessUrheberFixture.kt` und die Fälle der Bestätigung bei
[slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).
Auch `ObjectProcessRelationCommandsTest.kt` bleibt bei 562 für die Lesungen mit Versionsangabe.
699 prüft den bisherigen Relationsstand in einer eigenen Testklasse und nutzt die Fixture unverändert.
Benötigt er einen dieser Pfade, meldet er das vor der Änderung und
wartet dort auf Übergabe. In `docs/user/regelpakete.md` ändert er den Prozessabschnitt und nach Übernahme
des Stands von 562 auch den Absatz „Validierungen gelten auch für Prozesse“ unter „Nachschlagen: Regeln“.

Auf dem eigenen Zweig zieht 699 allein seine geprüften Deskriptoren in `tools/repo/process-proof/soll.tsv`
und seine Portsignaturen nach. Er beschreibt die eigenen Fälle in den betroffenen Target-Zeilen und
Sensorbeschreibungen im selben Commit. Matrix und Stempel erzeugen die Läufe im eigenen Arbeitsbaum.
Integration auf `main` in der Folge 304 → 562 → 699. Nach Übernahme des gemeinsamen Stands prüft 699 die
Testpfade und Sensorangaben erneut, erzeugt den Signaturstand mit `make port-signaturen-schreiben` und
prüft das gemeinsame Delta mit `make port-signaturen-check` und `make process-proof-check` auf beiden JDKs.
Matrix und Stempel folgen aus den erneuten Läufen auf diesem Stand.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor
[slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) (`wave-005-iam`) und vor dem ersten Release
(`wave-008-release`): Bis dahin erfüllt die Anwendung die Zusage aus
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nicht, und wer die eigene Angabe ändern
darf, wendet damit den eigenen Entzug ab.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Wegwechsel (R11 und sein Teil von Z7) geht in einen eigenen Slice, der dieselbe
  Bindung nach außen trägt. Führt O auf einen anderen Weg, bleibt es bis dahin beim gescheiterten Versuch. Das
  Kennzeichen am Feld (R15) bleibt hier.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar; der Architect
  entscheidet.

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

- Liest N ein unbestimmtes Attribut oder endet die Auswertung von N mit `EVALUATION_BASIS_DORMANT`, baut dieser Slice
  das Weiterlaufen nicht; der Versuch scheitert bis dahin.
  [ADR-0212](../../adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md) ist am 2026-12-23 angenommen, der Bau liegt in
  [slice-703](../open/slice-703-weiterlaufen-bei-unbestimmtem-attribut.md) —
  **Ausgang:** entfallen, Folge-Slice angelegt.
- Ausgelassene Befehle können bei einem regulären Abschluss der Instanz unbemerkt bleiben.
  **Ausgang** · weiter offen. Die
  [Anleitung zu Prozessinstanzen](../../../user/auftraege-und-warteschlangen.md#prozessinstanzen)
  verweist zur Prüfung der Nacharbeit auf `omitted` im Audit.
  [ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 6 ist seit
  23.12.2026 angenommen. Eine Vergabe der ausgelassenen Rolle oder Beziehung von Hand nach
  `REJECTED_FALLBACK` mit `omitted` löst die erneute Prüfung der Entscheidung aus.
  [Beleg](../observations/BEO-ALL/regulaeres-ende-trotz-ausgelassenem-befehl/evidence/slice-699.md).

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

**Abschluss am 31.12.2026.** Auf `098611043` bestanden alle 491 Fälle der beiden Abschlussläufe.

Bei einer nachträglich geänderten Angabe kann die Instanz den noch erreichbaren Entzug auf der
Ereignisgrundlage ausführen. Die Wahl wahrt die Prüfung eigener Vorteile. Die Instanz schreibt
den früheren Wert eines ausgelassenen Feldes nicht zurück. Bei einer Ersetzung zählt die unter
der Sperre vorliegende Beziehung. Ein erst beim Schreiben bemerkter Konflikt verwirft den Schritt.

Bei der späteren Lesung zählen die Weichen des Wegs und die verwendeten Regelresultate. Eine spätere
fremde Schreibung am Feld hebt die Sperre auf. Eine Änderung der Notiz lässt sie bestehen.
`afterRejection` bleibt beim Wegwechsel erhalten. Die Schritte mit `omitted` sind im Audit erkennbar.
Bei einer Instanz ohne `originalState` gilt für die spätere Lesung die gewöhnliche Wahl.
Die Prüfung des Neustarts betrifft den bestätigten Stand.

**Review und Verifikation.** Der [Erstbericht](../../../reviews/2026-12-30-slice-699-review.md)
nennt F-1 bis F-13. Die [erste Nachschau](../../../reviews/2026-12-30-slice-699-nachschau-1.md)
ordnet die Korrekturen zu und nennt F-14 bis F-17. Die
[zweite Nachschau](../../../reviews/2026-12-30-slice-699-nachschau-2.md) prüft diese und nennt
F-18 und F-19. Die [dritte Nachschau](../../../reviews/2026-12-30-slice-699-nachschau-3.md)
bestätigt die Korrekturen an Weiche und Vorschau. Die
[vierte Nachschau](../../../reviews/2026-12-30-slice-699-nachschau-4.md) schließt F-20 zur
Zuordnung des historischen Kopierbelegs. Damit überschritt die Zahl der Nachschauen die Grenze
aus Schritt 22 des Implementer-Ablaufs. Die zweite Nachschau nennt außerdem die wiederholte
Auswertung mit `awk` nach drei lesenden Python-Aufrufen ohne die vorgesehenen Grenzen.

Die [Zusammenführung mit slice-562](../../../reviews/2026-12-30-slice-699-zusammenfuehrung.md)
ist ohne Befund geprüft. Die [Verifikation](../../../reviews/2026-12-30-slice-699-verifikation.md)
fand V-1 zur Nachweisstufe von R14. Die
[Nachschau zu V-1](../../../reviews/2026-12-30-slice-699-nachschau-v1.md) und die
[Nachverifikation](../../../reviews/2026-12-30-slice-699-nachverifikation.md) bestätigen die
Korrektur. Alle drei Lieferpunkte sind im Prüfumfang der Verifikation belegt.

**Validierung.** Die [Validierung](../../../reviews/2026-12-30-slice-699-validierung.md)
bestätigt die Rechtewirkung im geprüften Umfang. Bei einer Versetzung erhält die betroffene Person
durch eine spätere eigene Änderung weder die neue Rolle noch behält sie die bisherige.
Eine zulässige Änderung durch einen Dritten kann zur einmaligen Vergabe führen.
Der Betrieb prüft auch nach einem regulären Ende die Auslassung im Audit und entscheidet nach
dem aktuellen Stand, ob eine Nacharbeit noch erforderlich und zulässig ist.

**D-1.** Die [Nachschau](../../../reviews/2026-12-30-slice-699-nachschau-d1.md)
auf `0c0fd9de1` bestätigt die Unterscheidung beim Rollenwechsel mit und ohne ausstehenden Entzug.
Auf `098611043` trennt die Anleitung den abgewiesenen Kandidaten vom maßgeblichen Fehler des
Schritts. Die [zweite Nachschau](../../../reviews/2026-12-30-slice-699-nachschau-d1-2.md)
bestätigt die Unterscheidung zwischen erfolgreichem Rückgriff, Auslassen, gezähltem Versuch
und endgültigem Scheitern. Die [Nachverifikation zu D-1](../../../reviews/2026-12-30-slice-699-nachverifikation-d1.md)
bestätigt die Korrektur. Die [Nachvalidierung](../../../reviews/2026-12-30-slice-699-nachvalidierung-d1.md)
schließt D-1. Die Anleitung erklärt, wann eine abgewiesene Vergabe den Prozess beendet
und wann der Entzug trotzdem folgt.

**Abgrenzung.** Z1a übernimmt
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) in V8,
die Eingaben der Activity bei Auslassung übernimmt
[slice-780](../open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md).
`REQUEST_ASSIGNMENT` mit einem späteren Entzug liegt bei
[slice-616](../open/slice-616-prozessbefehl-request-assignment-bauen.md) in S5.
Für das unbestimmte Attribut gilt die Zuordnung in §6.

### Prüfstände

Auf `341e195b0` nach Übernahme von `c8ce827ac` blieben die neu erzeugten Portsignaturen
unverändert. Beide JDKs meldeten je 361 bestandene Prozessfälle. `make integration-test` erbrachte
die zuvor fehlenden Nachweise für Archiv und Keycloak. Auf `a1d66ca36` kamen die erzeugte
[Matrix](../../../developer/spec-abdeckung.md) und die Stempel hinzu.

Die Korrektur von V-1 bindet R14 an `PERS-CT-07` des Ports `audit-log`. Auf `d87bc172d`
bestanden alle 637 Vertragsfälle. In der Integration bestanden acht Archiv-, 269 Persistenz-
und zehn Keycloak-Fälle. `make gates` und `make stempel-check` endeten mit Exit 0.
Die Prozessprüfung meldete je 4056 Formen auf JDK 21 und 25 ohne Befund. Die Matrix nennt
4991 Fälle mit Kennung und 565 Festlegungen ohne Nachweis. Die Umzugsbilanz bestätigt die
vollständige Übernahme der vier in §3 genannten Fälle.
Auf `0e26db9ef` kamen die erzeugten Stempel und Messdateien hinzu. Die Nachverifikation
bestätigt alle 58 Einheiten einschließlich der drei Integrationen und der beiden Generatoren.
Start und Verdrahtung der Komposition blieben unverändert. Die Koordination prüft `make gates`
auf `main` bei der Integration.

**Abschlussläufe.** Die [Abschlussprüfungen](../../../reviews/2026-12-31-slice-699-abschluss.md)
belegen die Laufkennungen, Prüfsummen, Zeiten und Messwerte je Scope und Dienst. Auf `legion7i16`
standen bei 2000 % CPU und 33.362.550.784 Byte RAM nach 2 GiB Reserve 31.215.067.136 Byte für
alle Buchungen zur Verfügung. Die CPU-Grenzen gelten je Scope und Dienst. Jeder Gradle-Scope
hatte 300 % und 4 GiB. Mit Diensten und Beobachtung betrug die Buchung für Embedded 7,25 GiB,
für Keycloak 7,75 GiB. Kein Fall wurde übersprungen.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit | Gleichzeitig laufende Targets |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `098611043` | 0 | 476 | 876,060 s | 1968 s | `gates` von odata-recorder |
| `make keycloak-e2e-embedded` | `098611043` | 0 | 14 + 1 | 0,256 s | 190 s | `gates` von odata-recorder, `schema-validate`, `schema-generate` |

Die beiden Läufe dauern zusammen 2158 Sekunden ohne Wartezeit und überschreiten damit die
Schwelle von 1200 Sekunden. Die [Welle](../wave-004-kern.md) wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.

**Übergaben nach §4.** Die Koordination übergibt nach der Integration auf `main` den Prozesskern
mit der Prozessfortsetzung an 567 für die Worker. Die Kompositionen bleiben bis zur gesonderten
Übergabe nach 572 und 799 gesperrt. 791 übernimmt die Standwahl und die Prozessfälle nach 572
und 799. 776 übernimmt den Prozesskern nach 567 und 791. 568 übernimmt nach 776 unter anderem
`ObjectProcessRelationCommands.kt` mit der Ereignisfolge und den Fällen des Relationsbefehls.
Für alle vier gelten die übrigen Voraussetzungen aus §4 des jeweiligen Plans, der Abgleich auf
dem integrierten Stand und die ausdrückliche Übergabe der Pfade durch die Koordination.

### Steering-Loop-Eintrag

**Geschärfte Prüfregel für den Vertragsnachweis.** Bei einer vorgeschriebenen Vertragsstufe
muss die Mutation im Primärbericht des benannten Ports genau den vorgesehenen Fall treffen.
Für R14 ändert die zusätzliche Angabe von `omitted` bei `false` die bisherige Prüfsumme.
Der Bericht des Testkits enthält genau einen Fehlschlag bei `audit-log/PERS-CT-07`.
Der rote Testlauf sperrt die Zusammenfassung. Die grüne Fassung belegt denselben Fall im
Vertragsbericht und in der PostgreSQL-Integration. Die Unterscheidung der Berichte folgt
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).

**Register.** Für F-4, F-14 und F-19 gibt es einen gemeinsamen Beleg zur Vorschau am Warteziel.
Der Eintrag zu den Nachrunden erfasst die Wiederkehr der Klasse. V-1 gehört zur bestehenden
Klasse der Nachweise auf einem anderen Weg. Das Betriebsrisiko aus §6 bleibt offen.
Die [Wellen-Closure](../wave-004-kern.md) prüft die drei Paarungen und die Auslöser von
[ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md).

- [Offene Position](../observations/BEO-ALL/offene-position-beendet-die-suche-vor-dem-entzug/evidence/slice-699.md)
- [Urheber bei Abbruch](../observations/BEO-ALL/urheber-bei-abgebrochener-auswertung-verloren/evidence/slice-699.md)
- [Vorschau am Warteziel](../observations/BEO-ALL/vorschau-legt-kuenftige-verzweigung-fest/evidence/slice-699.md)
- [Fehlercode](../observations/BEO-ALL/auswahl-und-versuchszaehlung-teilen-den-fehlercode/evidence/slice-699.md)
- [Weichen](../observations/BEO-ALL/lesungen-des-wegs-und-frueherer-befehle-vertauscht/evidence/slice-699.md)
- [Anforderung im Durchstich](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-699.md)
- [Rollen bei der Versetzung](../observations/BEO-ALL/falltabelle-beschreibt-anderen-ablauf/evidence/slice-699.md)
- [Ersetzung und fehlende Liste](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-699.md)
- [Reichweite der Tags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-699.md)
- [Anleitung](../observations/BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle/evidence/slice-699.md)
- [Länge der Hauptquellen](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-699.md)
- [Geänderte Dateien](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-699.md)
- [Stellen im Plankopf](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/evidence/slice-699.md)
- [Nachrunden](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-699.md)
- [Nacharbeit im Audit](../observations/BEO-ALL/regulaeres-ende-trotz-ausgelassenem-befehl/evidence/slice-699.md)
- [Vertragsstufe R14](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/evidence/slice-699.md)
- [Ausnahme am Fehlerweg](../observations/BEO-ALL/ausnahme-steht-nicht-an-der-allgemeinen-regel/evidence/slice-699.md)
- [Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-699.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine`, `blf-api`, `blf-model` und Tests der Persistenz und der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-30 im [Register](../observations/README.md)
geprüft. [Vorrang von Fehlern](../observations/BEO-ALL/frueherer-fehler-verdeckt-den-rueckgriff/observation.md)
betrifft den Vorrang bei R9b, Z2 und Z8. Die
[Regel zur tragenden Stelle](../observations/BEO-ALL/tragende-stelle-ohne-fall/state.md) gilt für
jedes Glied der Wahl und die gespeicherten Kennzeichen.

Alle berührten Sub-Areas GF.
