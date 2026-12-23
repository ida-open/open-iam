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

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (6) und (7), d) bis f), h) neuntens und zwölftens · `SPEC-124`
(`results`) · `SPEC-123` (`UNDETERMINED_ATTRIBUTE`) · `SPEC-340` Nr. 3 d) und Nr. 7 a) · `SPEC-462` Nr. 3 — gelesen,
nicht geändert.

**Verantwortlich:** —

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

**Warum nach slice-617:** Nach `SPEC-401` Nr. 4 a) (6) gilt die Regel allein für Instanzen mit der Liste
`originalState`. Heute führt keine Instanz sie. Die leere Liste belegt zugleich, dass der Prozess nichts geschrieben
hat.

**Ist im Code:** `RecalculationRightCheck.kt` setzt ein abgewiesenes oder gehaltenes Attribut auf unbestimmt.
`ProcessStepEvaluation.kt` wirft dafür `EVALUATION_BASIS_DORMANT`, bei einem Befehlsfeld `EVALUATION_ERROR`.
`ProcessStandwahl.kt` bildet O vor N und verliert O, wenn N scheitert. `ProcessKernel.kt` wertet `EVALUATE_RULE` allein
am gesperrten Stand aus und zählt den Fehler als Versuch.

**Träger der Fälle neuntens bis zwölftens** (`SPEC-401` Nr. 4 h)), je Teil genau einer:

| Teil | Träger |
|---|---|
| neuntens: nichts geschrieben, Entzug aus der Ereignisversion, mit und ohne `EVALUATE_RULE`, auch hinter einem Warteschritt; Grund im Audit; dazu allein eine Zuweisung | dieser Slice, V1 bis V4, V10 |
| neuntens: Eingang geschrieben, Entzug im Zweifel, mit und ohne `EVALUATE_RULE`; dazu allein eine Zuweisung | [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) C13, C14 |
| neuntens: verbundenes Objekt innerhalb einer Stunde, gleicher Stand wie die eigene Notiz; Änderung vor dem Auslöser | [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B1, B2 |
| zehntens, alle vier Abläufe und `stepDeferrals` | [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) T1, T2 |
| elftens | [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) T3 bis T5, B3 |
| zwölftens: Verbot zu Gunsten von V, auch allein aus einem offenen Eintrag; fehlende Felder | [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B4, B5 |
| zwölftens: Ergebnis im Zweifel ohne `decisionId` | [slice-648](slice-648-entzug-im-zweifel.md) Z11 |
| zwölftens: Wert auf O fest, V in der neuesten Urhebermenge | dieser Slice, V9 |

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Instanz mit eigenen Einträgen in `originalState` —
  [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md): Ob ein Eintrag in das Attribut eingeht,
  bestimmt erst er.
- Kein Entzug im Zweifel — [slice-648](slice-648-entzug-im-zweifel.md).
- Kein Warten — [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md) und
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md). Bis dahin entzieht der Schritt auch,
  während
  eine Neuberechnung nach einer Aktivierung aussteht; [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md)
  W11 stellt das Warten davor.
- Keine Auswertung eines Kandidaten nach einer Schreibung derselben Transaktion: Der gemeinsame Lesestand aus
  [slice-639](../done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md) gilt für die ganze
  Transaktion, auch in `ProcessStepEvaluation.kt`; eine spätere Auswertung läse den Stand vor der Schreibung. N und
  der ganze Weg von O bis zum nächsten Befehl sind deshalb vor der ersten Schreibung ausgewertet (V11).
- Keine Regel für Bestandsinstanzen ohne Liste: `SPEC-401` Nr. 4 a) (6) nimmt sie aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Befehl:** Liest N ein unbestimmtes Attribut und führt O als nächsten Befehl zu `END_ASSIGNMENT` oder
      `DELETE_RELATION`, wirkt O nach `SPEC-401` Nr. 4 d) bis f), ohne gescheiterten Versuch. Jeder andere Befehl von O
      bleibt ein gescheiterter Versuch.
- [ ] **Regelschritt:** Dasselbe gilt am `EVALUATE_RULE`; er hält das Regelresultat von O mit `decisionId`, Beleg und
      Urhebern fest.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | „unbestimmtes Attribut gelesen“ als eigener Ausgang, getrennt von jedem anderen Fehler, für Regel und Feld |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ProcessCandidates.kt`, `tools/repo/ports/signaturstand.txt` | update | dieser Ausgang am Port, samt den gelesenen Positionen; bestehende Aufrufformen bleiben |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditProcessSelection.kt`, `AuditProcessSelectionTest.kt` | update | Grund `UNDETERMINED_ATTRIBUTE`; bestehende Ereignisse behalten Bytes und Hashes |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`, `ProcessCommandStep.kt` | update | Wahl von O ohne Befehl von N, nächster Befehl von O, Folgeinstanz |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | `EVALUATE_RULE` wertet bei diesem Ausgang O unter der Objektsperre aus und hält dessen Resultat |
| `ProcessStandwahlTest.kt`, `ProcessWegwechselTest.kt`, `StandwahlFixture.kt`; neue Klasse für V1 bis V11 | update / neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `docs/user/regelpakete.md` | update | der neue Fall von `PROCESS_STEP_SELECTION` mit seinem Grund |
| `docs/user/auftraege-und-warteschlangen.md` | update | wann ein Prozess trotz unbestimmtem Attribut entzieht |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 11 Kotlin-Dateien, zwölf Zellen, zwei Liefer-Punkte.

**Matrix nach Klassen** (U ist die betroffene Person, V eine weitere; O ist die Ereignisgrundlage, N der gesperrte
Stand; `k` ist ein berechnetes Attribut des auslösenden Objekts, bei „nein“ endet eine Rolle von U):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Die Regel ergab schon „nein“, `END_ASSIGNMENT` ist fällig; U ändert eine andere Angabe, die `k` liest, die Berechnung weist sie ab, keine Aufgabe steht aus; ebenso `DELETE_RELATION` | Rolle bzw. Relation endet genau einmal, `stepAttempts` gleich, Urheber sind die von O | Unit, E2E | der Fehler von N beendet den Versuch; die Regel gilt nur nach einem Warten |
| V2 | wie V1, `k` ist schon unbestimmt, wenn der `EVALUATE_RULE` fällig ist | Resultat „nein“ mit `decisionId`, `processBasis` O und Urhebern; danach endet die Rolle | Unit, E2E | der Regelschritt ist ausgenommen; das Resultat nennt N oder keinen Beleg |
| V3 | N führte wegen der Änderung eines nicht betroffenen Dritten zu einem anderen Zweig, dann wird `k` unbestimmt; O führt über `BRANCH`, eine weitere Regel, die ebenfalls `k` liest, und einen Warteschritt zum Entzug | Wegwechsel nach e) mit dem Resultat von O; `k` bleibt über das Warten unbestimmt, der Entzug wirkt danach genau einmal; das Audit des Wegwechsels nennt `UNDETERMINED_ATTRIBUTE` und `branchStepId` | Unit | nur der fällige Schritt wird geprüft; der Warteschritt beendet die Suche nach dem nächsten Befehl; am `EVALUATE_RULE` beendet er sie; `BRANCH_CHANGE` verdrängt den Grund |
| V4 | O führt als nächstem Befehl zu `ASSIGN_ROLE`, zu `UPDATE_OBJECT` oder zu `END`, je am Regelschritt und am Befehl; auf dem Weg von O folgt kein Entzug. Eigener Lauf: O führt zum Entzug erst hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`, und `k` wurde allein durch die Änderung eines anderen Objekts unbestimmt | gescheiterter Versuch wie bisher, nach dem letzten `FAILED`; keine Rolle, keine Änderung | Unit, E2E für `ASSIGN_ROLE` | O wirkt mit jedem Befehl; die Suche läuft über eine Activity oder `EMIT_EVENT` hinweg; das Resultat von O wird trotzdem gehalten |
| V5 | `k` war schon beim Ereignis unbestimmt; `k` liegt am verbundenen Objekt und wird über eine Relation gelesen | auch O liest es unbestimmt: gescheiterter Versuch | Unit | unbestimmt gilt auf O als „nein“ |
| V6 | Instanz ohne `originalState`; Instanz mit einem Eintrag darin; `EVALUATE_RULE` einer Instanz unter `ObjectChanged.v1` | je gescheiterter Versuch wie bisher | Unit | je Stand: er gilt als leere Liste |
| V7 | ein Feld des Entzugs liest das unbestimmte Attribut unmittelbar, ohne `EVALUATE_RULE` davor; ein Feld `properties.*` eines `UPDATE_OBJECT` liest es | der Wert der Ereignisversion gilt, der Entzug wirkt; gescheiterter Versuch | Unit | allein Regeln zählen; N wirkt mit dem unbestimmten Wert |
| V8 | N scheitert aus anderem Grund: Feld ohne Wert, auslösendes Objekt gelöscht, Regelpaket nicht ladbar, Policy nicht verfügbar | je bisheriger Ausgang, kein Entzug aus O | Unit | jeder Fehler von N führt zu O |
| V9 | Fall zwölftens, letzter Teil: `k` beim Ereignis „nein“, ein Dritter bringt es auf „ja“, V macht es unbestimmt; der Entzug höbe ein Verbot gegen V auf | `FAILED`, keine Wirkung | Unit | O nimmt die Urheber von `k` aus der Ereignisversion |
| V10 | U ist gegenüber dem Ereignis hinzugekommen und vom Entzug betroffen; allein ein Dritter ist hinzugekommen und nicht betroffen | eine Folgeinstanz mit `ADDED_IDENTITY`; keine, das Audit nennt `UNDETERMINED_ATTRIBUTE` mit `candidate = O` an jedem Commit, der so wählt, auch am `EVALUATE_RULE` | Unit | `FOREIGN_CHANGE` oder kein Ereignis; `UNDETERMINED_ATTRIBUTE` verdrängt `ADDED_IDENTITY`; die fremden Urheber gehen mit N verloren; jede fremde Änderung legt eine an |
| V11 | Reihenfolge im Commit, am Befehl und am `EVALUATE_RULE`: O wirkt mit `DELETE_RELATION`; der Schritt danach liest über diese Relation | N und der Weg von O samt Regeln dahinter sind vor der ersten Schreibung ausgewertet, danach wertet die Transaktion keinen Kandidaten aus; der Schritt danach liest in eigener Transaktion die Relation als beendet | Unit | der Weg von O oder der Schritt danach wird nach der Schreibung in derselben Transaktion ausgewertet und liest die Relation noch |
| K1 | der Weg von O entsteht allein aus Auswertungen derselben Transaktion | Prüfung grün | `make process-proof-check` | ein weiterer Ort bildet ihn |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (7) Satz 1: N ergibt keinen Befehl | V1, V2, V7 |
| (7) „und ist nach (4) nicht zu warten“ | Ausnahme: [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md) W11, [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| (7): Attribut auf O offen; Urheber der fremd festgestellten Änderungen | Ausnahme: [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), [slice-648](slice-648-entzug-im-zweifel.md), [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| (7): O trägt es aus der Ereignisversion und führt zum Entzug; Urheber von O; kein gescheiterter Versuch | V1, V3, V9 |
| (7): sonst gilt k), andernfalls scheitert der Versuch; `SPEC-340` Nr. 3 d) und Nr. 7 a) | Scheitern: V4, V5, V8; k) mit belegter Änderung am auslösenden Objekt: Ausnahme, [slice-703](slice-703-weiterlaufen-bei-unbestimmtem-attribut.md) |
| (7): hinzugekommen sind auch Identitäten fremder Änderungen; f) | V10 |
| (7): der nächste Befehl zählt auch hinter Warteschritten, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT` | V3; V4 |
| `SPEC-123`: `UNDETERMINED_ATTRIBUTE`, Vorrang von `ADDED_IDENTITY` | V10 |
| (7): Regelschritt mit `decisionId` und Beleg der Auswertung auf O; `SPEC-462` Nr. 3; `SPEC-124` | V2, V3 |
| (7): Regelschritt im Zweifel | Ausnahme: [slice-648](slice-648-entzug-im-zweifel.md) Z11 |
| (7): der folgende Befehl wertet neu aus | V2, V11 |
| `SPEC-457` Nr. 5 a): gemeinsamer Lesestand je Transaktion | V11 |
| (6): ohne Liste gilt (7) nicht | V6 |
| a), letzter Absatz: Urhebermengen aus dem neuesten Stand | V9 |
| `SPEC-401` Nr. 4 h), neuntens und zwölftens | Tabelle in §1 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Neuntens“ (`make test`, `make e2e-embedded`): „der Schritt Versuche verbraucht“ · „nur nach dem Warten“ · „`EVALUATE_RULE` ausgenommen“ · „O eine Rolle vergibt“ | V1 · V1 · V2 · V4; mit eigener Schreibung [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); „vor dem Auslöser“ und „Stand ohne die Stelle“ [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zwölftens“ (`make test`), Teil „O die Urheber aus der Ereignisversion“ | V9 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function, übrige Zeilen | Ausnahme: „Zehntens“, „Elftens“ [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md); „Speichervertrag“ [slice-640](../done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md) |
| DoD Befehl / Regelschritt | V1, V3 bis V11, K1 / V2 bis V6, V11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-617](../in-progress/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md)
liegt in `done/`, und kein Slice in `in-progress/` nennt in §3
`ProcessStandwahl.kt`, `ProcessKernel.kt` oder `ProcessStepEvaluation.kt`. Der Operator hat den Bau am 2026-12-23
freigegeben; der
Slice beginnt, sobald einer der drei Plätze frei ist.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md)
und [slice-648](slice-648-entzug-im-zweifel.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): V2 geht als eigener Slice zum Regelschritt, vor
  [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md).
- `in-progress` → `open` (blockiert): Der Regelschritt kann das auslösende Objekt nicht sperren, ohne die Folge aus
  `SPEC-386` Nr. 6 zu verletzen; der Architect entscheidet.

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

- Bis [slice-642](slice-642-neuberechnung-vor-der-standwahl-abwarten.md) entzieht der Schritt, statt eine Neuberechnung
  nach
  einer Aktivierung abzuwarten. Er nimmt damit höchstens eine Rolle, die der neue Wert erhielte — **Ausgang:** bei der
  Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
