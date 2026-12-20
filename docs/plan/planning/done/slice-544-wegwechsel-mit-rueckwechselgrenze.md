# Slice slice-544: Wegwechsel mit Rückwechselgrenze

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 e), f) und h) · `SPEC-124` · `SPEC-454` Nr. 11 · `SPEC-462` · `SPEC-123` ·
`SPEC-456` Nr. 5 · `SPEC-386` Nr. 8 c) · `ARC-004` · `ARC-087`

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-544`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Zerlegung von [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) nach dessen
Startabgleich in §3 (Rückführung „zu groß“); dieser Slice trägt dort Teil c). Die Bedrohung steht im Wortlaut in
[slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md); dieser Slice schließt ihr Fenster über einen
Warteschritt.

**Ziel:** Weicht der gewählte Weg vom gelaufenen ab, schreibt der Commit nach
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 6 den Wegwechsel mit Zielschritt,
Regelresultaten, `decisionId` und Wegwechselzahl fest, begrenzt den Rückwechsel N→O je Branch und relevanter
Fremdgrundlage und belegt K-1 nach einem tatsächlich konsumierten Warteereignis. Ein `END_ASSIGNMENT`-Schritt erhöht
den Rechtezähler nach `SPEC-386` Nr. 6 nur, wenn seine Transaktion eine Zuweisung tatsächlich beendet; endet er im
Wegwechsel oder mit `NO_EFFECT`, sperrt er geteilt. `NO_EFFECT` bestand schon vor diesem Slice; es gehört dazu, weil die
Ursache dieselbe ist (Lücke im selben Slice).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kandidaten, Wahl, `prepare` und `apply`, die Folgeinstanz ohne Wegwechsel und `PROVENANCE_MISSING` —
  [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md) liefert sie vorher; dieser Slice ersetzt
  dessen
  Zwischenausgang bei abweichendem Weg.
- Eigenänderungen derselben Instanz, darunter der Fall „Eigenänderung hebt die Rückwechselgrenze nicht auf“ aus
  `SPEC-401` Nr. 4 e) und h) — [slice-545](../in-progress/slice-545-eigenaenderungen-mit-positionsbelegen.md); ohne
  Objektbefehl
  schreibt kein Prozess eine Attributposition des auslösenden Objekts, der Fall ist hier nicht aufbaubar.
- Prüfung der Rückkehrbereiche auf `CREATE_OBJECT` bei der Paketzulassung —
  [slice-313](../done/slice-313-rueckkehrbereiche-bei-der-paketzulassung-pruefen.md) hat sie geliefert.
- Der Ausdruck `result` — [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Wegwechsel in `make test`.** Der Commit hält nach `SPEC-401` Nr. 4 e) das Ziel des ersten abweichenden
      `BRANCH`, die passenden Regelresultate und die `decisionId` fest, zählt `pathChanges` einmal und führt den
      Zielschritt erst beim nächsten fälligen Aufruf aus. Die Befehlskennung bindet die Wegwechselzahl; eine
      Bestandsinstanz ohne Zahl gilt als 0 (`SPEC-124`), ein zurückgerollter Wechsel verbraucht keine Zahl. Die
      Folgeinstanz beim bloßen Wegwechsel nach f) und das Audit mit `processSelection` zum Wegwechsel (`SPEC-123`)
      entstehen im selben Commit. Ein `END_ASSIGNMENT`, der im Wegwechsel oder mit `NO_EFFECT` nichts beendet, beginnt
      mit geteilter Sperre des Rechtezählers neu und erhöht ihn nicht; ein tatsächliches Beenden erhöht ihn weiter
      (`SPEC-386` Nr. 6). Die vorhandene Begrenzung der Moduswechsel je Schritt verhindert ein Hin- und Herspringen.
- [x] **Rückwechselgrenze in `make test`.** Je Instanz, Branch und belegter relevanter Fremdgrundlage ist ein
      Rückwechsel N→O zulässig; `branchReturns` hält das verlassene Ziel und die gesperrte Version. Die Fälle trennen
      Replay, für den Branch irrelevante Fremdänderung und unveränderte Rückwechselgrundlage (Grenze hält, Ergebnis
      bleibt O, auch wenn der Befehl keine hinzugekommene Identität mehr betrifft) von neuer relevanter Fremdänderung
      und anderem Branch (eigene Grenze). Die Auswahl der anderen Grundlage bei unverändertem Zweigziel verbraucht
      keinen Rückwechsel.
- [x] **K-1 am produktiven Weg.** Nach `SPEC-401` Nr. 4 h) erster Fall: Ein festgeschriebener N-Schritt betrifft eine
      andere Person, erst nach einem tatsächlich konsumierten Warteereignis beträfe der N-Befehl die hinzugekommene
      Identität; O wird gewählt, endet ohne diesen Befehl und legt dieselbe Folgeinstanz genau einmal an. Beide
      Aufrufreihenfolgen enden ohne das zuvor bestehende Recht, am produktiven `advance` mit dem Warteereignispfad aus
      [slice-278](../done/slice-278-produktive-prozessports-anbinden.md) in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit den Zustandsraum aus dem Wortlaut von `SPEC-401`
      Nr. 4 e), f) und h) sowie `SPEC-124` zu `pathChanges` und `branchReturns` (Weg gleich oder abweichend,
      Wegwechselzahl fehlend, 0 oder größer, Rückwechsel je Branch verbraucht oder frei, Fremdänderung relevant oder
      irrelevant, Replay, Rollback; Paare, wo die Spezifikation eine Rangfolge setzt) und jeden Satz dieser Stellen mit
      Fall, Probe mit Träger oder Ausnahme mit Grund.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [x] E2E an der Closure nach `SPEC-542` Anm. 10 Nr. 7 (der Diff ändert Dateien unter `referenzanwendung/`): jedes
      E2E-Target nach Nr. 1 einmal, nacheinander, auf dem Stand, der nach `main` geht; Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: [`docs/user/regelpakete.md`](../../../user/regelpakete.md) beschreibt den Wegwechsel, soweit er für
      den Autor eines Regelpakets sichtbar ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Ziel und Zustandsfelder des Wegwechsels in den Commit des Schritts; `commandId` mit Wegwechselzahl (heute fest 0); KDoc ohne den Zwischenausgang; `applyWithRights` erzwingt `ADVANCE` nicht mehr ohne Aufzeichnung, den Modus nach dem ersten Versuch bestimmt der Befehlsschritt |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt` | update | Weg mit genommenen Branches und Lesemenge je Regelschritt; Rückwechselgrenze als Grund `RETURN_LIMIT` der Wahl |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStep.kt` | update | Wegwechsel statt Zwischenausgang, auch nach dem Rückgriff auf O; Folgeinstanz und `PROCESS_STEP_SELECTION` mit Branch im selben Commit; ein `END_ASSIGNMENT` ohne Beenden (Wegwechsel, `NO_EFFECT` aus `prepare` bzw. `execute`) verlangt `SHARED`, ein Beenden unter `SHARED` verlangt `ADVANCE` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessWegwechsel.kt` | neu | Ziel des ersten abweichenden `BRANCH`, Regelergebnisse davor, `path_changes` und `branch_returns` |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahlTest.kt`, `ProcessWegwechselTest.kt`, `StandwahlFixture.kt` | update, neu | Fälle der Tabelle unten; drei Fälle des Zwischenausgangs werden zu Wegwechsel-Fällen (Fall → Ziel). Der Kern im Speicher zieht in `StandwahlFixture`, die Wegwechsel-Fälle in eine eigene Klasse (Schwelle `MAX_LINES_PER_CLASS` je Klasse) |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStepTest.kt` | update | Helfer `run` an den Rückgabetyp `Gewaehlt` angepasst; Handler je Befehlsart mit steuerbarem Ergebnis für den Fall zum Rechtezähler ohne Standwahl (Zeilen 25 und 26) |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessRechtezaehlerTest.kt`, `ProcessKernelFixture.kt` | neu, update | Fälle zum Rechtezähler (Zeilen 24 bis 27); die Fixture steuert das Ergebnis des Handlers. Zeile 23 steht in `ProcessWegwechselTest`; `StandwahlFixture` bindet dafür einen Handler `END_ASSIGNMENT` und hält die Sperrmodi des Zählers fest |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessRechteFixture.kt` | update | Helfer `ref`, `wege` und `followUps` für K-1 und das Beispiel |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Beispiel der Bedrohung mit Wegwechsel statt Zwischenausgang; K-1 in beiden Aufrufreihenfolgen am produktiven `advance` |
| `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md` | update | R-47 aufgelöst |
| `docs/user/regelpakete.md` | update | Wegwechsel aus Sicht des Regelpakets |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

`ProcessInstances.kt`, `ProcessAwaiting.kt`, `ProcessWaitingSteps.kt` und `ProcessStepAudit.kt` bleiben unverändert:
Decodieren und Schreiben von `path_changes`/`branch_returns` (fehlend = 0 bzw. leer), der Ereignisverbrauch mit
Zusammenführung der Urheber und das Feld `branchStepId` im Audit liegen schon vor.

**Startabgleich.** Der Plan trägt; zwei Rückführungen aus §4 greifen nicht: Die Befehlskennung braucht kein Upgrade
abgelegter Einträge, weil `SPEC-401` Nr. 3 c) mit der Zahl 0 den alten Schlüssel erhält. Instanzen, die der
Zwischenausgang von slice-543 nach `FAILED` führte, sind endgültig und werden nicht wieder aufgenommen; ein Wegwechsel
entsteht nur an einem fälligen Schritt einer laufenden Instanz. Bedrohung, ADR und Spezifikation sind unverändert.

**Lesarten.**

- *Erster abweichender `BRANCH`:* Der Weg eines Kandidaten führt die genommenen Branches in Reihenfolge. Abweichend
  ist der erste, an dem der gewählte Kandidat ein anderes Ziel nimmt als der gelaufene Weg; das Ziel löst der Kern wie
  jeden Schrittwechsel über folgende Branches auf. Passende Regelresultate sind die des gewählten Kandidaten vor diesem
  Branch, mit `processBasis`; Ergebnisse des verlassenen Zweigs entfallen.
- *Rückwechsel:* Jeder Wegwechsel mit gewähltem O hält für den abweichenden Branch das verlassene Ziel und die
  gesperrte Version fest und ersetzt einen früheren Eintrag desselben Branch. Gesperrt ist der N-Zweig, wenn N am Branch
  das festgehaltene Ziel nimmt, der gelaufene Weg dort ein anderes, und keine Version nach der festgehaltenen bis zur
  gesperrten ein Attribut ändert, das die Regel des Branch für N liest. Die Hinzugekommene-Identität-Prüfung geht der
  Grenze vor (`ADDED_IDENTITY` vor `RETURN_LIMIT`); nur `RETURN_LIMIT` allein legt keine Folgeinstanz an (c)).
- *`basisReason` beim Wegwechsel ohne Kandidatenabweichung:* Haben O und N gleichen Weg und gleiche Felder und weicht
  der gelaufene Weg ab (Regelschritt lief auf einer Zwischenversion), wirkt O mit dem Wegwechsel und
  `PROCESS_STEP_SELECTION` nennt `BRANCH_CHANGE` (`SPEC-123`: ein Ereignis je Commit mit Wegwechsel, der Grund ist
  Pflicht, `BRANCH_CHANGE` ist der einzige passende Wert, eindeutig durch Ausschluss der übrigen Werte nach
  `SPEC-401` Nr. 4 c), d), g)).
- *Folgeinstanz:* Die Eindeutigkeit der Folgeinstanz folgt dem Wortlaut von `SPEC-401` Nr. 4 f), `SPEC-124` und
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 6 (je Mandant, Elterninstanz und
  Schritt). Eine zweite O-Wahl wegen derselben hinzugekommenen Identität an einem weiteren Befehlsschritt legt deshalb
  eine zweite Folgeinstanz zum selben Ereignis an. Das ist entschiedener Stand, bis eine Folge-ADR ihn ablöst.
- *Rechtezähler (`SPEC-386` Nr. 6,
  [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5):* Erhöhen darf allein die Transaktion, die eine
  Zuweisung tatsächlich beendet; jede andere sperrt geteilt. Der Schritt `END_ASSIGNMENT` beginnt wie bisher mit
  `ADVANCE`. Stellt er fest, dass er nichts beendet (Wegwechsel; `NO_EFFECT` aus `prepare` unter der Standwahl oder aus
  `execute` ohne sie), verwirft er den Versuch mit `ChangeRightsMode(SHARED)` und beginnt geteilt neu. Würde er unter
  `SHARED` ohne Aufzeichnung doch beenden, verlangt er `ADVANCE`. Jeder Wechsel zählt in `applyWithRights` gegen
  `transactionAttempts`; ein Hin und Her endet nach dieser Zahl mit `CONFLICT` als Versuch des Schritts.
  Abweisungen laufen nach dem Rollback in eigener geteilter Transaktion und bleiben unberührt.
- *K-1-Aufbau (h) erster Fall):* Paket mit `in_berichte`, der Anlage-Regel des Referenzpakets und dem Prozess
  `k1`: `check` → `route` (then `n_first`, otherwise `END`) → `n_first` (`END_ASSIGNMENT` an `x_delegate`) →
  `warten` (`WAIT_FOR_EVENT`) → `n_cmd` (`ASSIGN_ROLE` an `$id`). Y trägt die Rolle aus der Anlage. P1 (ohne Identität)
  setzt `x_delegate` von X auf Y (I1, X in `vertrieb`), P2 (Identität X) setzt X auf `berichte` (I2). I1 wählt an
  `n_first` N (Y ist keine hinzugekommene Identität) und beendet Ys Rolle; nach dem verbrauchten Ereignis von P1 beträfe
  `n_cmd` X, also wirkt O: Wegwechsel an `route` nach `END` ohne Befehl, Folgeinstanz genau einmal. Der O-Zweig führt
  keinen Befehl; ein Befehl dort würde nach f) (Eindeutigkeit je Elterninstanz und Schritt) eine zweite Folgeinstanz
  am zweiten Schritt anlegen.

**Zustands- und Satztabelle** (`SPEC-401` Nr. 4 c) bis h), Nr. 3 c), `SPEC-124`, `SPEC-123`). Fälle in
`ProcessStandwahlTest`, `ProcessWegwechselTest`, `ProcessRechtezaehlerTest` bzw. `ProcessKernelTest` (U) und
`ProzessStandwahlPostgresTest` (D); Mutation je Zelle in einer Wegwerfkopie. Zeilen 23 bis 27 halten `SPEC-386` Nr. 6.

| # | Zustand / Satz | Erwartung (Spec-Stelle) | Fall | Mutation |
|---|---|---|---|---|
| 1 | Weg gleich | Befehl wie bisher, kein Wegwechsel, `pathChanges` bleibt 0 (e)) | U „verschiedene Felder wirken mit N“, „Abweisung von N faellt auf O zurueck“ (prüft Zahl und Grenze) | Wegwechsel bei gleichem Weg ausgelöst |
| 2 | Weg abweichend, N gewählt, Ziel Befehl | Ziel des ersten abweichenden Branch, Regelresultate mit `decisionId`, Zahl +1, kein Befehl, Ledger leer, Audit mit Branch (e), `SPEC-123`) | U „Wegwechsel zu N haelt Ziel, Ergebnisse und Zahl fest“ | Zahl nicht erhöht; Ziel = gelaufenes Ziel |
| 3 | Zielschritt beim nächsten Aufruf, Befehlskennung | Zielbefehl erst im nächsten Aufruf mit `commandId` `…:1` (e), Nr. 3 c)) | U dieselbe, zweiter Aufruf | `commandId` fest `:0` |
| 4 | Weg abweichend, O wegen hinzugekommener Identität, O ohne Befehl | Wegwechsel nach `END`, Folgeinstanz im selben Commit, Rückwechsel festgehalten (e), f)) | U „das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung“; D „das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung an P2“ | Folgeanlage im Wegwechsel entfernt |
| 5 | Rückgriff auf O, O-Weg abweichend | Wegwechsel mit `OWN_ADVANTAGE_FALLBACK` (d), e)) | U „Fallback mit abweichendem Weg wechselt den Weg“ | Rückgriff mit abweichendem Weg wirft |
| 6 | Kandidaten gleich, gelaufener Weg abweichend | Wegwechsel O mit `BRANCH_CHANGE` (Lesart) | U „Wegwechsel ohne Kandidatenabweichung nennt BRANCH_CHANGE“ | Grund `FOREIGN_CHANGE` statt `BRANCH_CHANGE` |
| 7 | `pathChanges` fehlt | gilt als 0, Replay mit `…:0` (`SPEC-124`, Nr. 3 c)) | U „Instanz ohne Wegwechselzahl spielt den Befehl unter 0 ab“ | Vorgabe beim Decodieren 1 |
| 8 | Rollback des Wechsels | keine Zahl, keine Folgeinstanz; Wiederholung legt sie genau einmal an (e), f)) | U „zurueckgerollter Wegwechsel verbraucht keine Zahl“ | Ausnahme: Ein Commit ist strukturell; keine Codeänderung trennt Zahl und Folgeanlage ohne andere Fälle zu brechen — die Probe hält den Ablauf fest |
| 9 | Rückwechsel N→O | `branchReturns` mit verlassenem Ziel und gesperrter Version, zusammen mit der Zahl (e), `SPEC-124`) | U „Rueckwechsel sperrt den N-Zweig bei unveraenderter Grundlage“ | `branch_returns` nicht geschrieben |
| 10 | Grenze, Grundlage unverändert | O mit `RETURN_LIMIT`, auch ohne betroffene hinzugekommene Identität; keine Folgeanlage (c), e), h)) | U dieselbe, zweiter Aufruf | Grenze nie wirksam; Folgeanlage auch bei `RETURN_LIMIT` |
| 11 | Grenze, irrelevante Fremdänderung | bleibt gesperrt (e), h)) | U „irrelevante Fremdaenderung hebt die Grenze nicht auf“ | jede Version hebt die Grenze auf |
| 12 | Grenze, neue relevante Fremdänderung | N wirkt mit `FOREIGN_CHANGE` (e), h)) | U „neue relevante Fremdaenderung oeffnet den N-Zweig“ | Grenze ohne Blick auf Versionen |
| 13 | Grenze an anderem Branch oder anderem Ziel | sperrt diesen Zweig nicht (e), h)) | U „Grenze gilt je Branch und Ziel“ | Vergleich von Branch bzw. Ziel entfernt |
| 14 | Replay nach Rückwechsel | spielt ab, Grenze und Zahl unverändert (e), h)) | U „Replay nach Rueckwechsel bleibt bei O“ | `commandId` mit Zahl + 1 |
| 15 | Eigenänderung hebt die Grenze nicht auf (e), h)) | — | Ausnahme: slice-545 (§1) | — |
| 16 | Belege bleiben lesbar (e) Satz 4) | — | Ausnahme: Der Wegwechsel schreibt und bereinigt keine Versionsherkunft; Träger `SPEC-441` Nr. 4 f) unverändert | — |
| 17 | K-1 (h) erster Fall) | N-Schritt bleibt wirksam, O ohne `n_cmd`, Folgeinstanz genau einmal im Commit des Wechsels, beide Reihenfolgen ohne Ys Rolle, kein Wiederanlauf legt eine zweite an | D „K-1 wechselt nach dem Warteereignis ohne Befehl und legt die Folgeinstanz einmal an“ | Folgeanlage im Wegwechsel entfernt |
| 18 | Grenze, Fremdänderung an einem Attribut, das N außerhalb der Branch-Regel liest | bleibt gesperrt (e), h)) | U „Fremdaenderung ausserhalb der Branch-Regel haelt die Grenze“ | Grenze mit der gesamten Lesemenge von N |
| 19 | Grenze, der gelaufene Weg nimmt am Branch schon das verlassene Ziel | sperrt nicht (e)) | U „Grenze greift nicht auf dem Weg, den der Lauf schon nimmt“ | Vergleich mit dem gelaufenen Weg entfernt |
| 20 | Grenze, Versionsbereich | nach der festgehaltenen bis einschließlich der gesperrten Version (e), h)) | U „Grenze rechnet die Versionen bis zur gesperrten“; untere Grenze U „Rueckwechsel sperrt …“ | gesperrte Version ausgenommen; festgehaltene Version eingeschlossen |
| 21 | Wegwechsel, Kandidat wertet hinter dem Branch weitere Regeln aus | allein die Regelergebnisse vor dem Branch (e), Nr. 3 a)) | U „Wegwechsel traegt allein die Regelergebnisse vor dem Branch“ | Filter vor dem Branch entfernt |
| 22 | Wegwechsel von N nach `END` | Abschluss ohne Befehl, Zahl 1, Audit mit Branch (e)) | U „Wegwechsel zu N endet ohne Befehl“ | Ziel `END` durch den laufenden Schritt ersetzt |
| 23 | `END_ASSIGNMENT` im Wegwechsel | Commit unter `SHARED`, Zähler unverändert (`SPEC-386` Nr. 6) | U „Wegwechsel an END_ASSIGNMENT erhoeht den Rechtezaehler nicht“ | Prüfung beim Wegwechsel entfernt |
| 24 | `END_ASSIGNMENT` mit `NO_EFFECT` unter der Standwahl | Commit unter `SHARED`, Zähler unverändert (`SPEC-386` Nr. 6) | U „NO_EFFECT unter der Standwahl erhoeht den Rechtezaehler nicht“ | Prüfung nach `prepare` entfernt |
| 25 | `END_ASSIGNMENT` mit `NO_EFFECT` ohne Standwahl | wie 24 | U „END_ASSIGNMENT ohne Standwahl sperrt nach seinem Ergebnis“ (`ProcessCommandStepTest`) | Prüfung nach `execute` entfernt |
| 26 | `END_ASSIGNMENT` beendet | erhöht; unter `SHARED` ohne Aufzeichnung verlangt er `ADVANCE` (`SPEC-386` Nr. 6) | U „END_ASSIGNMENT wiederholt unter SHARED …“ (bestehend); U „Beenden nach geteiltem Neubeginn erhoeht den Rechtezaehler“; U „END_ASSIGNMENT ohne Standwahl sperrt nach seinem Ergebnis“ | Prüfung unter `SHARED` entfernt; Erzwingen von `ADVANCE` ohne Aufzeichnung im Kern wieder eingesetzt |
| 27 | Hin und Her der Modi | endet nach `transactionAttempts` Wechseln mit `CONFLICT` als Versuch, Zähler unverändert | U „Wechsel der Sperrmodi endet an der Grenze der Versuche“ | Zählung der Wechsel entfernt |

**Mutationen, gesehen rot** (Wegwerfkopie des Stands `fef72641c`, je Mutation `:blf-process:test --tests
ProcessStandwahlTest`; Zeile 17 und 4 im engen Lauf von `ProzessStandwahlPostgresTest` gegen PostgreSQL aus Compose):

| Zeile | Mutation | rot |
|---|---|---|
| 1 | Wegwechsel auch bei gleichem Weg | „verschiedene Felder wirken mit N“, „Abweisung von N faellt auf O zurueck“ und weitere |
| 2 | Zahl nicht erhöht · Ziel = gelaufener Schritt | „Wegwechsel zu N haelt Ziel, Ergebnisse und Zahl fest“ und weitere |
| 3 | `commandId` fest `:0` | „Wegwechsel zu N haelt Ziel, Ergebnisse und Zahl fest“, „Replay nach Rueckwechsel bleibt bei O“ |
| 4, 17 | Folgeanlage im Wegwechsel entfernt | U „das Beispiel wechselt …“, „Rueckwechsel sperrt …“, „zurueckgerollter Wegwechsel …“; D „das Beispiel wechselt … an P2“, „K-1 wechselt …“ |
| 5 | Rückgriff mit abweichendem Weg wirft | „Fallback mit abweichendem Weg wechselt den Weg“ |
| 6 | `FOREIGN_CHANGE` statt `BRANCH_CHANGE` | „Wegwechsel ohne Kandidatenabweichung nennt BRANCH_CHANGE“ |
| 7 | Vorgabe beim Decodieren 1 | „Instanz ohne Wegwechselzahl spielt den Befehl unter 0 ab“ |
| 9 | `branch_returns` nicht geschrieben | „Rueckwechsel sperrt …“ und weitere |
| 10 | Grenze nie wirksam · Folgeanlage auch bei `RETURN_LIMIT` | „Rueckwechsel sperrt den N-Zweig bei unveraenderter Grundlage“ (beide) |
| 11 | jede Version hebt die Grenze auf | „irrelevante Fremdaenderung hebt die Grenze nicht auf“ |
| 12 | Grenze ohne Blick auf Versionen | „neue relevante Fremdaenderung oeffnet den N-Zweig“ |
| 13 | Branch- bzw. Zielvergleich entfernt | „Grenze gilt je Branch und Ziel“ (beide) |
| 14 | `commandId` mit Zahl + 1 | „Replay nach Rueckwechsel bleibt bei O“, „Instanz ohne Wegwechselzahl …“ |

**Mutationen der Nachschau, gesehen rot** (Wegwerfkopien der Stände `3a29e4649` und `5ea99e831`, je Mutation
`:blf-process:test`):

| Zeile | Mutation | rot |
|---|---|---|
| 18 | Grenze mit der gesamten Lesemenge von N | „Fremdaenderung ausserhalb der Branch-Regel haelt die Grenze“ |
| 19 | Vergleich mit dem gelaufenen Weg entfernt | „Grenze greift nicht auf dem Weg, den der Lauf schon nimmt“ |
| 20 | gesperrte Version ausgenommen | „Grenze rechnet die Versionen bis zur gesperrten“ |
| 20 | festgehaltene Version eingeschlossen | „Rueckwechsel sperrt …“, „irrelevante Fremdaenderung …“, „Replay nach Rueckwechsel …“, „Fremdaenderung ausserhalb …“ |
| 21 | Filter vor dem Branch entfernt | „Wegwechsel traegt allein die Regelergebnisse vor dem Branch“ |
| 22 | Ziel `END` durch den laufenden Schritt ersetzt | „Wegwechsel zu N endet ohne Befehl“, „das Beispiel wechselt …“, „Fallback mit abweichendem Weg …“ |
| 23 | Prüfung beim Wegwechsel entfernt | „Wegwechsel an END_ASSIGNMENT erhoeht den Rechtezaehler nicht“ |
| 24 | Prüfung nach `prepare` entfernt | „NO_EFFECT unter der Standwahl …“, „Beenden nach geteiltem Neubeginn …“, „Wechsel der Sperrmodi …“ |
| 25 | Prüfung nach `execute` entfernt | „END_ASSIGNMENT ohne Standwahl sperrt nach seinem Ergebnis“ |
| 26 | Beenden unter `SHARED` ohne Wechsel | „Beenden nach geteiltem Neubeginn …“, „Wechsel der Sperrmodi …“, „END_ASSIGNMENT ohne Standwahl …“ |
| 26 | `ADVANCE` ohne Aufzeichnung im Kern erzwungen | „NO_EFFECT unter der Standwahl …“, „Wegwechsel an END_ASSIGNMENT …“ |
| 27 | Grenze der Wechsel verdoppelt | „Wechsel der Sperrmodi endet an der Grenze der Versuche“ |

Die Mutation „Ziel `END` fällt auf den Folgeschritt zurück“ blieb grün; sie ist gleichwertig, weil `assign` der letzte
Schritt ist und sein Folgeschritt `END`. Die Begrenzung der Moduswechsel ist der Zähler `changes` in
`applyWithRights` gegen `transactionAttempts`. Im engen Lauf gegen PostgreSQL aus Compose (Stand `5ea99e831`) laufen
`ProzessStandwahlPostgresTest` und `ProzessTest` grün, darunter „END_ASSIGNMENT beendet allein eine Zuweisung RULE
desselben Pakets“ mit `NO_EFFECT`. Den Rechtezähler nach dem Lauf liest unter `durchstich/` allein der Rückgriff-Fall
von `ProzessStandwahlPostgresTest` mit `ASSIGN_ROLE`; er bleibt unverändert.

**Beobachtet im engen Lauf:** Im Beispiel des Referenzpakets wählt I1 nach dem Wechsel auch an `revoke` O wegen
derselben hinzugekommenen Identität; nach f) (Eindeutigkeit je Elterninstanz und Schritt) entsteht dort eine zweite
Folgeinstanz zum selben Ereignis. Der Fall hält das fest; die Frage steht in §6.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessStandwahlTest` „abweichender Weg endet ohne Wirkung“ | `ProcessWegwechselTest` „Wegwechsel zu N haelt Ziel, Ergebnisse und Zahl fest“ | Ziel hält alles |
| `ProcessStandwahlTest` „das Beispiel endet in beiden Reihenfolgen ohne Zuweisung“ | `ProcessStandwahlTest` „das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung“ | Ziel hält alles |
| `ProcessStandwahlTest` „Fallback mit abweichendem Weg endet ohne Wirkung“ | `ProcessStandwahlTest` „Fallback mit abweichendem Weg wechselt den Weg“ | Ziel hält alles |
| `ProzessStandwahlPostgresTest` „das Beispiel endet in beiden Reihenfolgen ohne Zuweisung an P2“ | `ProzessStandwahlPostgresTest` „das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung an P2“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md) liegt in
`done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Befehlskennung mit Wegwechselzahl verlangt ein Upgrade
  gespeicherter Command-Einträge; das wird ein eigener Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): Instanzen, die der Zwischenausgang aus slice-543 beendet hat, lassen
  sich ohne eine Behandlung durch den Betreiber nicht in den Wegwechsel überführen, und die Spezifikation nennt keine.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Replay nach dem Wechsel der Befehlskennung liefert nicht das gespeicherte Ergebnis, sondern wirkt erneut —
  **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Die Eindeutigkeit der Folgeinstanz gilt nach `SPEC-401` Nr. 4 f) je Elterninstanz und Schritt. Wählt eine Instanz
  nach dem Wegwechsel an einem weiteren Befehlsschritt O wegen derselben hinzugekommenen Identität, entsteht eine zweite
  Folgeinstanz zum selben Ereignis; im Beispiel des Referenzpakets (`revoke` nach dem Wechsel) enden beide mit
  `OWN_ADVANTAGE_REJECTED`. Ob eine Folgeinstanz je Elterninstanz und Auslöseversion genügen soll, ist eine
  Spec-Frage; die Lesart in §3 hält den entschiedenen Stand — **Ausgang** an der Closure: Folge-Entscheidung
  vorgeschlagen, eigener Slice (der Operator entscheidet noch).
- Ein Befehlsschritt `END_ASSIGNMENT`, der im Wegwechsel ohne Befehl oder mit `NO_EFFECT` endet, hat den
  Rechtezähler mit `ADVANCE` gehalten und rückt ihn vor — **Ausgang:** wird in diesem Slice gebaut (`SPEC-386` Nr. 6,
  Lesart in §3, Zeilen 23 bis 27).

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

**Ergebnis.** Weicht der gewählte Weg vom gelaufenen ab, schreibt der Befehlsschritt nach `SPEC-401` Nr. 4 e) den
Wegwechsel mit Ziel des ersten abweichenden Branch, Regelergebnissen davor, `decisionId` und Wegwechselzahl fest, im
selben Commit die Folgeinstanz nach f) und `processSelection` mit Branch. Die Befehlskennung bindet die Zahl; der
Rückwechsel N→O ist je Branch und relevanter Fremdgrundlage begrenzt. K-1 endet an PostgreSQL in beiden Reihenfolgen
ohne Ys Rolle und mit genau einer Folgeinstanz. Ein `END_ASSIGNMENT`, das nichts beendet, sperrt den Rechtezähler
geteilt (`SPEC-386` Nr. 6). CO-008 R-47 ist mit diesem Slice in `done/` aufgelöst; die Carveout-Datei hält das in
§Begründung, in der Punkt-Tabelle und in der Geschichte schon fest.

**Belege.** [Code-Review](../../../reviews/2026-12-18-slice-544-code.md),
[Verifikation](../../../reviews/2026-12-18-slice-544-verifikation.md),
[Nachschau](../../../reviews/2026-12-18-slice-544-nachschau.md) (nicht blockierend; N-1 in `b198873be` geschlossen).

**DoD.** Liefer-Punkte 1 und 2 stützen sich auf Verifikation und Nachschau, Liefer-Punkt 3 zusätzlich auf den E2E-Lauf
unten. `main` ist in `b83931f95` in den Zweig gemerged, ohne Konflikt. Danach `make gates` Exit 0 (395 s), Stempel in
`142892cea`. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Stempel
`integration-open-iam-connector-keycloak-jdk21` ist nach dem Merge gültig, `make integration-test` lief nicht.
`make spec-abdeckung` Exit 0, 0 Befunde, Matrix in `409827cf8`.

**E2E an der Closure** (`SPEC-542` Anm. 10 Nr. 7,
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), nacheinander auf `8d28506ea`, dem
Stand nach dem letzten Merge von `main`; danach ändert sich nur diese Notiz:

| Target | Exit | Fälle | Dauer |
|---|---|---|---|
| `make e2e-embedded` | 0 | 181, keiner rot oder übersprungen; darunter `ProzessStandwahlPostgresTest` 4 mit „K-1 wechselt nach dem Warteereignis ohne Befehl und legt die Folgeinstanz einmal an“, `ProzessTest` 17, `ProzessRechtePostgresTest` 6 | 318 s |
| `make keycloak-e2e-embedded` | 0 | 12 im Lauf `keycloak`, 1 im Lauf `ganzer-weg`, keiner rot | 171 s |

Die Grenze der Sperrwechsel legt `SPEC-401` Nr. 3 c) auf dem Zweig `slice-444` fest (`928f588fe`, noch nicht auf
`main`): höchstens `TRANSACTION_MAX_ATTEMPTS` Wechsel je Ausführung, danach `CONFLICT` als gescheiterter Versuch. Der
Code dieses Slice tut das schon (Zeile 27); er hängt nicht an jenem Commit.

**Befunde und ihr Ausgang.**

- Code-Review F-1 (Lesemenge der Grenze): behoben, Zeile 18 mit roter Mutation.
- Code-Review F-2 (R-47 schon „aufgelöst“): ohne Handlung; die Auflösung stimmt mit dem Move nach `done/`.
- Code-Review F-3 (Grenze gegen PostgreSQL nicht zurückgelesen): *weiter offen*, Träger
  [slice-545](../in-progress/slice-545-eigenaenderungen-mit-positionsbelegen.md), Liefer-Punkt „K-2 und Eigenwirkung“;
  der Satz
  steht dort in der DoD, weil die Zeile „Rückwechsel“ der Fitness Function von
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) auch die Eigenänderung nennt.
- Code-Review F-4 (Wechsel von N nach `END`): behoben, Zeile 22.
- Code-Review F-5 (`Wegwechsel.of` außerhalb von `stepSource`): ohne Handlung, der Weg ist nicht erreichbar.
- Verifikation F-1 (Datei-Tabelle): behoben, §3 nennt beide Dateien.
- Verifikation F-2 (Filter vor dem Branch): behoben, Zeile 21.
- Verifikation F-3 (Gate-Nachweis vor dem letzten Commit) und F-4 (`main` weiter): geschlossen durch Matrix, Stempel,
  `make gates` und E2E nach dem Merge oben.
- Verifikation F-5 (zweite Folgeinstanz): siehe Risiko 3.
- Nachschau N-1 (KDoc des Wechselfalls): behoben in `b198873be`; die Mutation „`finishStepFailure` zählt den Versuch
  nicht“ wird rot.
- Nachschau N-2 (Mutationsstände nur auf dem Zweig): `3a29e4649` und `5ea99e831` (wie `fef72641c`) sind Vorfahren des
  Zweigs, der nach `main` geht, und lösen nach dem Merge dort auf.

**Risiken aus §6.**

1. Replay nach dem Wechsel der Befehlskennung wirkt erneut: *entfallen*. Ein Replay bildet die Kennung mit der
   gespeicherten Zahl; Zeilen 7 und 14 halten es, die Mutationen „Vorgabe beim Decodieren 1“ und „Zahl + 1“ sind rot.
2. Sicherung ohne Fall: *eingetreten* und im Slice geschlossen (Code-Review F-1, Verifikation F-2); jede Bedingung von
   Grenze und Filter hat eine rote Mutation (Zeilen 18 bis 22).
3. Zweite Folgeinstanz zum selben Ereignis: *eingetreten* als Fehler der Festlegung in `SPEC-401` Nr. 4 f).
   [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) ist angenommen, Träger von
   Spezifikation, Kern und Fällen ist
   [slice-555](../done/slice-555-folgeinstanz-je-elterninstanz-und-ausloeseereignis-bauen.md). Bis dahin folgt
   der Code
   dem geltenden Wortlaut von f); der Fall im Referenzpaket hält zwei Folgeinstanzen fest und kippt mit slice-555.
4. Rechtezähler bei `END_ASSIGNMENT` ohne Beenden: *eingetreten* und in diesem Slice gebaut; der Code folgt
   `SPEC-386` Nr. 6 (Entscheidung des Operators), Zeilen 23 bis 27.

**Lerneintrag.**

- *Benannte Spec-Lücke:* Die Eindeutigkeit der Folgeinstanz je Elterninstanz und Schritt (`SPEC-401` Nr. 4 f)) legt
  bei einem zweiten Befehlsschritt eine zweite Folgeinstanz zum selben Ereignis an und bei neuerer Version an einem
  erneut erreichten Schritt keine. Entschieden in
  [ADR-0122](../../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md), Träger
  [slice-555](../done/slice-555-folgeinstanz-je-elterninstanz-und-ausloeseereignis-bauen.md).
- *Neue Klasse, offen:* Beim Rechtezähler wich vorhandener Code von `SPEC-386` Nr. 6 ab, und vorgeschlagen war, den
  Satz der Spezifikation nach dem Code zu schreiben. Die Spezifikation ist das Zielbild; nur ein Fehler in ihr bewegt
  sie, und dann über ADR oder Spec-Änderung mit eigener Begründung (wie bei der Folgeinstanz). Gezählt in
  `BEO-ALL/nachzug-der-spezifikation-an-den-code-vorgeschlagen`, 1 Beleg.

**Beobachtungs-Register.** `evidence/slice-544.md` angelegt in:

- `BEO-ALL/tragende-stelle-ohne-fall` (Code-Review F-1, Verifikation F-2), verkörpert;
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (N-1), verkörpert;
- `BEO-ALL/plan-tabelle-neben-dem-code` (Verifikation F-1), verkörpert;
- `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Verifikation F-3, N-2), verkörpert;
- `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (Code-Review F-3), verkörpert;
- `BEO-ALL/nachzug-der-spezifikation-an-den-code-vorgeschlagen` (Rechtezähler), neu, offen.

Kein Eintrag erreicht mit diesem Slice genau 3×.

**Folge-Slices.** Keiner neu. Träger bestehen: slice-555 (Risiko 3), slice-545 (Code-Review F-3, Eigenänderung).

**Was ging anders als geplant:** Der Rechtezähler kam nach dem Code-Review in den Slice (Zeilen 23 bis 27,
`cf1dd72f2`); die Grenze bekam nach Review und Verifikation fünf weitere Zeilen (18 bis 22). Die Closure ging nicht an
den Implementer zurück.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
