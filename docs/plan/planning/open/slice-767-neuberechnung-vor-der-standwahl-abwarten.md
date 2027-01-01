# Slice slice-767: Neuberechnung vor der Standwahl abwarten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (vierter Bauschritt,
erster Teil) · [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2 (ohne Frist)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (4) und (7) und h), fünftens, a) (6) · `SPEC-004` (`lastCode`), e) und j)
· `SPEC-124` (`stepDeferrals`) · `SPEC-386` Nr. 8 e) und Nr. 9 a) (3) · `SPEC-454` Nr. 3 c) · `SPEC-004` h) · `SPEC-128`
· `SPEC-684` · `SPEC-441` Nr. 6 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liest ein Prozessschritt ein berechnetes Attribut, dessen Neuberechnung aus einer eigenen Schreibung oder
einer Aktivierung noch aussteht, wartet er, statt mit dem alten Wert zu entscheiden. Das Warten zählt nicht als
Versuch.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-642-plan-review.md)): Teil B aus
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
das die Urheber über berechnete Attribute und den
Zähler der Neuberechnung baut.

**Ist, gelesen am 2026-12-25:** Die Wiederholung ohne Versuch mit wachsender Wartezeit, `stepDeferrals`, Zähler und
Logeintrag bei Fehlern stehen seit
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md);
`unfinished`, `openActivations` und `openCauses` stehen am Speicher samt Vertragsfällen.

**Festgelegt:** Womit der letzte Durchlauf endete, nennt `lastCode` am Auftrag (`SPEC-004`); das Feld baut
[slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md). Welche Regeln eine
Aktivierung einführt oder ändert, nennt `attributeIds` ihres Aktivierungsauftrags. Über Zwischenwerte wartet der
Schritt in jeder Stufe, soweit deren Einträge einen Beitrag der eigenen Schreibung nennen, bei fremder Änderung mit
Frist; das baut [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) (beide `SPEC-401` Nr. 4 a) (4)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Urheber über berechnete Attribute und kein `blf.recalculation.deferred` —
  [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md).
- Kein eigener Wert berechneter Attribute auf O —
  [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md), weil er die Quellmengen aus
  [slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md) braucht.
- Kein Warten auf die Aufgabe eines Vermerks und keine Frist: Die Aufgabe entsteht erst mit
  [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md), das Warten darauf baut
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md). Auf einen gewöhnlichen Auftrag
  wartet der Schritt nach `SPEC-401` Nr. 4 a) (4) ohne Höchstzahl, auch nach einer fremden Änderung.
- Kein eigener Ausgang für ein unbestimmtes Attribut —
  [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md); hier kommt
  nur das Warten
  davor.
- Keine Ausnahme nach zwei Unterschriften — die Auswahl nach `SPEC-402` Nr. 9 baut
  [slice-530](slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md); die Zelle dazu steht dort.
- Kein `lastCode` in Port, Speicher und DDL —
  [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) geht voraus; dieser Slice liest das Feld.
- Kein Warten auf die Einträge und Folgeaufträge eines Zwischenwerts und keine Unterscheidung nach `attributeIds` —
  [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md): `contributions` entsteht mit
  [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md), `ownWrites` mit
  [slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md), `attributeIds` mit
  [slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md). Bis dahin gilt die Regel für den
  Bestand: Ein Eintrag ohne `contributions` hält nicht auf, und jede Aktivierung für den Typ des Attributs aus dem Paket
  seiner Regel zählt. Ist der erste Auftrag fertig und der für das gelesene Attribut noch offen, entscheidet der Schritt
  deshalb wie heute mit dem alten Wert. Dieser Slice macht das nicht schlechter und nicht besser.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Warten:** Der Schritt trifft am `APPLY_COMMAND` und am `EVALUATE_RULE` keine Wahl, solange die Neuberechnung
      nach `SPEC-401` Nr. 4 a) (4) aussteht; er wird ohne Versuch und mit wachsender Wartezeit wiederholt (W1, W2, W5,
      W7, W10 bis W13, W15 bis W17, W20, W21).
- [ ] **Kein Warten:** Auf Aufträge in Quarantäne und nach `POLICY_LIMIT_EXCEEDED` wartet er nicht, und ihre Urheber
      zählen für beide Kandidaten; dasselbe gilt nach erschöpften Versuchen mit abgelaufener Lease. Eine
      Instanz ohne `originalState` oder mit einem anderen Auslöser als `ObjectChanged.v2` wartet nicht (W3, W4, W19,
      W23).
- [ ] **Sichtbar:** Ein lange wartender Prozess zählt in `blf.process.step.deferred` mit `RECALCULATION_PENDING`, mit
      Logeintrag (W6).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/` (neue Klasse) | neu | Warten: Entscheidung und Signal außerhalb von `ProcessKernel`, der nahe an der Grenze von 600 Zeilen steht (`SPEC-178` bis `SPEC-181`) |
| `ProcessKernel.kt`, `ProcessStandwahl.kt`, `ProcessCommandStep.kt`, `StepFailure.kt`, `StepDeferralSignals.kt` ebenda | update | Aufruf vor der Wahl und vor dem Regelergebnis, Buchung ohne Versuch, Grenze |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/`: Abfrage aus [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md), ihr Port in `blf-api` | update | offene Einträge, Aktivierungsauftrag und Aufträge je Objekt |
| `ProcessStepEvaluation.kt` in `blf-engine`, `ProcessReadCauses.kt` in `blf-api`, `signaturstand.txt` | update | Lesungen auch bei gescheiterter Auswertung |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Abfrage an den Prozesskern |
| `ProcessStepDeferralTest`, `ProcessDeferralWorld`, neue Klasse in `blf-process` | update / neu | W6, W7, W10 und W17 erweitern den Bestand; übrige Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `docs/user/auftraege-und-warteschlangen.md` | update | Prozesse, die auf eine Neuberechnung warten: `RUNNING`, gleicher `currentStep`, `nextRunAt` rückt weiter; der Zähler, sein `code` und was hilft |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 11 Kotlin-Dateien.

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W1 | eigene Schreibung; der offene Eintrag in `RecalculationStore` nennt noch keine Aufträge; Auftrag `PENDING`; `IN_PROGRESS`; je am `APPLY_COMMAND` und am `EVALUATE_RULE` mit altem, bestimmtem Wert | keine Wahl und kein Regelergebnis, `WAIT`; danach Ergebnis mit dem neuen Wert | Unit | je Stand: er gilt als fertig; allein `APPLY_COMMAND` wartet |
| W2 | a) Aktivierung führt die Regel ein bzw. ändert sie; Auftrag für den Typ offen; danach Auftrag am Objekt offen; fertig (Fall fünftens); b) Aktivierungsauftrag ohne `attributeIds`, dessen Stand die Regel gleich lässt | a) wartet; wartet; U erhält die Rolle nicht; b) wartet, bis Typauftrag und Auftrag am Objekt fertig sind | Unit, E2E | Wahl vor der Neuberechnung; `causes` des Auftrags fehlen; Aktivierung ohne `attributeIds` übergangen |
| W3 | Auftrag in `QUARANTINED` | wartet nicht, `causes` zählen für O und N | Unit, E2E | wartet; `causes` zählen nur für N |
| W4 | `lastCode` ist `POLICY_LIMIT_EXCEEDED`, auch während der Wiederholung in `IN_PROGRESS`: a) aus einer Aktivierung, ohne eigene Schreibung, O trägt einen Entzug; b) aus einer eigenen Schreibung | wartet nicht; a) Entzug nach (7); b) gezählter Versuch, keine Zuweisung; `causes` des Auftrags zählen | Unit | wartet; `lastCode` bei der Übernahme gelöscht |
| W5 | ausstehende Neuberechnung aus fremder Schreibung a) an einer anderen Quelle ohne Zwischenwert, b) an derselben Position nach der eigenen Schreibung, deren Aufträge fertig sind; für ein nicht gelesenes Attribut; für ein anderes Objekt; Aktivierung eines anderen Pakets | wartet nicht | Unit | jeder offene Auftrag hält an; allein Objekt und Attribut des Eintrags verglichen |
| W6 | mehr Durchläufe als die Höchstzahl der Versuche; war `stepDeferrals` aus einem anderen Grund schon 8, zählt der erste wartende Durchlauf | `RUNNING`, `stepAttempts` gleich, `stepDeferrals` wächst, Wartezeit bis 300 s; bis zum achten Durchlauf bleibt `blf.process.step.deferred` 0 ohne Logeintrag, ab dem neunten (Backoff vor dem Jitter 300 s) je Durchlauf 1 mit `RECALCULATION_PENDING` und Logeintrag | Unit | zählt als Versuch; zählt vom ersten Durchlauf an; zählt nie; Grenze mit Jitter bestimmt |
| W7 | Neuberechnung endet wiederholt mit `POLICY_UNAVAILABLE` | Schritt wartet und entscheidet nicht; Signal der Neuberechnung: Bestand aus slice-642 | Unit | Schritt entscheidet mit dem alten Wert |
| W10 | Lease inzwischen vergeben; Abbruch während des Wartens | keine Buchung; Abbruch wirkt | Unit | Buchung ohne Prüfung der Lease |
| W11 | N liest das Attribut unbestimmt, O trüge einen Entzug, je am `EVALUATE_RULE` und am `APPLY_COMMAND`: Aktivierungsauftrag offen; danach fertig, das Attribut bestimmt; danach fertig, weiter unbestimmt | wartet ohne Entzug; Wahl mit dem neuen Wert; Entzug nach (7) | Unit | (7) gilt vor dem Warten; allein `APPLY_COMMAND` wartet |
| W12 | gewöhnlicher Auftrag aus der eigenen Schreibung offen, dazu eine fremde Änderung, mehr als acht Durchläufe | wartet weiter, `blockWaits` bleibt ohne Wert | Unit | die Frist gilt für jeden Auftrag |
| W13 | `s` geschrieben, `m` aus `s`, `k` aus `m`, je am selben Objekt und mit `m` an einem verbundenen Objekt; der Auftrag, der `m` rechnet, in `PENDING`; in `IN_PROGRESS` | wartet, obwohl der Auftrag `k` nicht nennt | Unit | allein Aufträge für `k` halten an |
| W15 | `EVALUATE_RULE`: Die Neuberechnung schreibt fest, nachdem der Schritt den Wert las und bevor er nach offenen Aufträgen fragt | kein Ergebnis aus dem alten Wert | Unit, E2E | Wert vor der Abfrage gelesen |
| W16 | Regelschritt mit altem Wert, dessen `BRANCH` ans Ende führt; mit dem neuen Wert folgt `END_ASSIGNMENT` | die Rolle endet | Unit | Ergebnis ohne Warten festgehalten |
| W17 | während des Wartens wird der Mandant gesperrt und wieder freigegeben | keine Buchung, `stepDeferrals` unverändert; danach läuft der Schritt weiter | Unit | Warten im gesperrten Mandanten gebucht |
| W19 | Versuche erschöpft, Lease abgelaufen, die Prüfung des letzten Versuchs endet mit a) `POLICY_LIMIT_EXCEEDED`, b) `POLICY_UNAVAILABLE`: Der Auftrag bleibt `IN_PROGRESS` ohne neuen Commit; c) Gegenprobe: Versuche erschöpft, Lease läuft noch | a) und b) wartet nicht, `causes` zählen für O und N wie in W3; c) wartet | Unit | wartet auf jeden Auftrag in `IN_PROGRESS`; allein `attempts` geprüft |
| W20 | zwischen zwei Abfragen des Schritts a) legt der Worker die letzten Aufträge einer Aktivierung an und schließt sie ab, b) nennt der offene Eintrag seine Aufträge | je wartet; kein Ergebnis aus dem alten Wert | Unit | Aufträge vor Aktivierungsauftrag bzw. Eintrag abgefragt |
| W21 | eine Aktivierung führt die Regel ein, das Attribut fehlt am Objekt noch: a) ein Befehlsfeld liest es, und die Auswertung scheitert, für O und für N; b) ein `EVALUATE_RULE` liest es, und die Regel ergibt ohne den Wert „nein“; c) Gegenprobe zu a): keine Neuberechnung steht aus | a) und b) wartet, `stepAttempts` gleich, kein Regelergebnis; c) zählt einen Versuch | Unit | Warten allein nach einer gelungenen Auswertung geprüft; fehlendes Attribut gilt als nicht gelesen |
| W23 | eigene Schreibung, Auftrag `PENDING`: a) Bestandsinstanz ohne `originalState`, b) `EVALUATE_RULE` einer Instanz mit anderem Auslöser als `ObjectChanged.v2` | wartet nicht, Verhalten wie bisher | Unit | wartet ohne Blick auf Liste und Auslöser |

**Abfrage und Lesung:** Der Schritt ermittelt zuerst, welche berechneten Attribute des auslösenden Objekts ausstehen,
und wertet danach aus. Er wartet, wenn ein Kandidat eines davon liest, auch wenn dessen Auswertung scheitert; die
Auswertung nennt ihre Lesungen deshalb auch im Fehlerfall. Eine Schreibung ist die eigene, wenn `causeId` und
`causeVersion` des Eintrags oder Auftrags das Objekt und eine Version nennen, deren `processWrite` die `instanceId`
trägt.

Der Schritt fragt zuerst, ob eine Neuberechnung aussteht, und liest danach den Wert; dabei fragt er den offenen
Eintrag bzw. den Aktivierungsauftrag vor den Aufträgen daraus. Am `APPLY_COMMAND` liegt beides
unter der Objektsperre. Das Warten hält keine Sperre: Die Transaktion rollt zurück, eine zweite bucht die
Wiederholung. Keine Neuberechnung wartet auf einen Prozess, also entsteht kein Kreis. W15 hält den Schritt über ein
Double an, ohne Wartezeit.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (3) Satz 3 und (4) Satz 1 | Ausnahme: [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) |
| (4) Satz 2 mit seinen vier Punkten | Ausnahme: [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| (4) „Warten“ Satz 1: eigene Schreibung oder Aktivierung, von O oder N gelesen; ohne Versuch und Höchstzahl | W1, W2, W5, W6, W15 |
| Satz 2: wann sie aussteht | W1, W2; Aufträge eines Zwischenwerts W13; Einträge und Folgeaufträge: Ausnahme, [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) |
| „Warten“ am `EVALUATE_RULE` mit bestimmtem Wert; erst fragen, dann lesen | W1, W15, W16 |
| Reihenfolge der Abfragen: Eintrag bzw. Aktivierungsauftrag vor den Aufträgen daraus | W20; über Stufen: Ausnahme, [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) |
| (4) „fällt keine Wahl“, auch wenn die Auswertung scheitert | W21 |
| (6): Bestandsinstanz ohne Liste; (4) allein unter `ObjectChanged.v2` | W23 |
| Auftrag mit erschöpften Versuchen und abgelaufener Lease | W19 |
| `attributeIds`; Bestand ohne das Feld | W2 b) für den Bestand; mit Feld: Ausnahme, [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) |
| `SPEC-004`, `lastCode`: bestimmt, ob der Schritt wartet | W4; Speichern, Bestand und `PERS-CT-24`: Ausnahme, [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) |
| `SPEC-401` Nr. 4 h), dreizehntens | Ausnahme: [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) |
| Satz 3: Quarantäne und `POLICY_LIMIT_EXCEEDED`; `causes` für beide | W3, W4 |
| `SPEC-401` Nr. 4 h), fünftens | W2 |
| „Warten“: Schreibung aus einer Activity | Ausnahme: Den Beleg liefert [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) (B7), das Warten prüft [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) W1 |
| „Warten“ zur Aufgabe eines Vermerks; Frist, auch für Folgen eines Zwischenwerts | Ausnahme: [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md); [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) |
| (7): „und ist nach (4) nicht zu warten“; (4) gilt auch am `EVALUATE_RULE` | W4, W11, W16 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2, zweiter Spiegelstrich: gewöhnlicher Auftrag ohne Höchstzahl | W12 |
| `SPEC-124`, `SPEC-684`, `SPEC-128`: `stepDeferrals`, Wartezeit, Zähler und Logeintrag ab der Höchstwartezeit | W6, W10, W17 |
| `SPEC-454` Nr. 3 c): `WAIT` mit der Wartezeit | W1, W6 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Neuberechnung endet wiederholt mit `POLICY_LIMIT_EXCEEDED`“ (`make test`) | W4 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Nach dem Auslöser aktivierter Stand gibt U eine Rolle“ (`make test`, `make e2e-embedded`) | W2, W3; Teilfall „nach zwei Unterschriften ausgenommen“ [slice-530](slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) |
| DoD Warten / Kein Warten / Sichtbar | W1, W2, W5, W7, W10 bis W13, W15 bis W17, W20, W21 / W3, W4, W19, W23 / W6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `lastCode` in `SPEC-004` und das Warten in `SPEC-401` Nr. 4 a) (4) stehen in der
Fassung vom 2026-12-25 auf `main`.

**Start** (`next` → `in-progress`): [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md),
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt),
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md),
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegen in `done/`. Kein Slice in
`in-progress/` nennt in §3 `ProcessStandwahl.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` oder ändert den
Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/`); das betrifft
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
[slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md),
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md),
[slice-648](../done/slice-648-entzug-im-zweifel.md) und
[slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md). Das
[Planreview](../../../reviews/2026-12-25-slice-767-plan-review.md) ist bestanden und eingearbeitet. Der Nutzer hat den
Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-774.

**Berührungen:** [slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
[slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md),
[slice-572](../done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) und
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) ändern
`Basiskomposition.kt`. Wer später auf `main` geht, erzeugt die Sollform neu. Läuft einer davon zugleich, stimmt der
Koordinator die Reihenfolge vor dem Start ab.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md),
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) und
[slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Warten nach einer gescheiterten Auswertung (W21) geht als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die (4) nicht nennt; der Architect entscheidet.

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

- Fällt die Policy dauerhaft aus oder ändern sich die Eingaben fortlaufend, wartet der Prozess ebenso lange. Kein Recht
  entsteht dabei, ein Entzug verzögert sich; beide Zähler zeigen es (W6 und W7 in slice-642) — **Ausgang:** bei der
  Closure.
- **Zwischenstand:** Bis [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) entscheidet ein Schritt über
  Zwischenwerte ab der zweiten Stufe mit dem alten Wert; ein Entzug kann ausbleiben. Kein Release liegt vor
  [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md). — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`,
`blf-engine` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
