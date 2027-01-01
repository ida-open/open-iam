# Slice slice-297: Registrierte Activities im Prozesskern ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Slice liegt vor dem
ersten Release in `done/`; `wave-004-kern` schließt ohne ihn, und er wartet nicht auf deren Closure.

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0021](../../adr/0021-workflow-engine.md) · [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md).

**Berührte Spec-Stellen:** `SPEC-005` Nr. 2 und 4 · `SPEC-401` Nr. 1 e), Nr. 3 und Nr. 4 a) · `SPEC-428` Nr. 7 ·
`SPEC-441` Nr. 4 f) · `SPEC-1010` · `SPEC-440` Nr. 6 · `SPEC-454` Nr. 2–3, 6–7 ·
`SPEC-386` Nr. 6 · `SPEC-457` Nr. 1–3 · `SPEC-462` Nr. 5 und 7–8.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-214`
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `INVOKE_ACTIVITY` ruft die registrierte Activity mit typisierten Parametern außerhalb jeder Transaktion auf
und führt die Befehle, die sie gibt, nach ihrer Rückkehr gemeinsam mit dem Ende des Schritts aus.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-297-plan-review.md)): Den
Ausführungskontext und die Sperre der Driving Ports baut
[slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md).
Wie die Activity zur Transaktion steht,
entscheidet [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md). Mehrere Fäden im Worker, das Abschalten
mit Frist und die Sperre des Mandanten, die nicht als Versuch zählt, baut
[slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) (nach dem zweiten
[Planreview](../../../reviews/2026-12-25-slice-297-plan-review-2.md), F-5).

**Abgrenzung**

- Der Prozess-Adapter bleibt Aufrufgeber nach `ProcessExecution` und `ProcessStepPort`. Activities werden
  von der Anwendung vor `initialize` registriert. Die Anwendungslogik verbleibt in der registrierenden Anwendung.
- Das Warten auf eine Neuberechnung baut [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md); der Start
  der Activity nutzt es (D5) und bildet kein zweites.
- Keine Schreibung der eigenen Activity auf der Ereignisgrundlage —
  [slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md); bis dahin endet eine solche Position mit
  `PROVENANCE_MISSING`. Er ersetzt danach die Erwartung der Gegenprobe zu B10 „die eigene Activity schrieb die
  Position“.
- Paketaktivierung schreibt Wirkbeginn und Abbruch über
  [Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md).
  Dieser Slice ergänzt den Nachweis der Start- und Befehlsgrenze einer tatsächlich laufenden Activity.
  Die Kandidatenwahl gilt für `APPLY_COMMAND`; ein Befehl aus einer Activity läuft über `execute` des Handlers.
  `EMIT_EVENT` folgt seinem eigenen Plan.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Registrierung:** `ProcessActivity`, `ActivityContext`, `ProcessCommands` und `ProcessCommand` liegen in
      `blf-api`; Initialisierung und Paketprüfung weisen ungültige Angaben ab. D1 bis D4 sind belegt.
- [ ] **Ausführung:** Start, Lauf und Abschluss nach `SPEC-462` Nr. 5 e) bis h). D5, R1 bis R8, B1 bis B10, U1 bis U3
      und W1 bis W5 sind belegt.
- [ ] **Abbruch und Sperren:** Während die Activity läuft, wartet nichts auf sie; A1 bis A5 sind belegt.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Stelle `SPEC-214` trägt je Schrittart, auch `EMIT_EVENT` (slice-296) und `INVOKE_ACTIVITY`,
      mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren Wortlaut prüft; die mit `make
      spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter
      „Ohne Nachweis“. Für `EMIT_EVENT` liegen die Fälle in `ProcessEmitEventTest.kt` („ein dauerhafter Fehler endet
      nach der Zahl der Versuche ohne Ereignis“, „ein Schritt über seiner Frist …“); ihnen fehlt dieser Tag.
- [ ] **E2E-Szenarien:** `REG-E2E-010` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
- [ ] **Security-Fall:** `SEC-57` (`SPEC-057`) läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts
      hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht. Der Import eines Driving Ports im Modul einer
      Activity (`ARCH-NEG-19`) ist Sache des eigenen Slice danach:
      [slice-781](slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api`: `ProcessActivity`, `ActivityContext`, `ProcessCommands`, `ProcessCommand`, `ProcessDeclarations` | neu / update | Verträge; Parameter als `FieldDeclaration` mit ihren vier Typen, Werte als `TypedValue` |
| `RulePackage.kt`, `blf-rules`, `blf-catalog` | update | Schritt lesen und prüfen |
| `ProcessStepEvaluation.kt` in `blf-engine`, `ProcessReadBinding.kt` | update | Parameter, ihre Urheber, Warten auf eine Neuberechnung |
| neue Klasse für die Ausführung in `blf-process` | neu | Start, Lauf, Abschluss; `ProcessKernel` ruft sie allein auf |
| `ProcessKernel.kt` · `claimDue`, beide Kompositionen | update | eigene Gruppe je Activity; Plätze für Activities zählt der Kern (belegt ab der Übernahme bis zum Ende von `execute` oder eines Durchlaufs ohne Start); Registrierung vor `initialize` |
| `ProcessStandwahl.kt` · `revocation` | update | Weg von O endet an `INVOKE_ACTIVITY` |
| `ObjectProcessObjectCommands.kt` | update | Herkunftsbeleg bei `execute` |
| `ProcessVersionHistory.kt` | update | ein Beleg einer anderen Instanz mit leerem `fields` ist eine fremde Änderung (B10) |
| `signaturstand.txt`, `soll.tsv`, Sensor-Beschreibungen, `docs/developer/spec-abdeckung.md` | update | aus den Läufen |
| `docs/user/komposition.md`, `docs/user/regelpakete.md` | update | die Punkte unten |
| neue Klassen in `blf-process` (Tests); neue Klasse unter `referenzanwendung/src/durchstich/`; Vertragsfälle | neu / update | Zellen der Stufen Unit, Integration und E2E |

**Anwenderdokumentation:** Befehle wirken erst nach der Rückkehr, gemeinsam, ohne Rückmeldung. Jeder Aufruf nach außen
trägt die `commandId` und hat eine eigene Zeitgrenze unter der des Schritts. Eine Wiederholung ist jederzeit möglich,
auch nach vollständigem Lauf. Soll etwas außen erst nach einer wirksamen Änderung geschehen, steht die Änderung als
eigener Schritt davor. Dazu wörtlich:

> Zwei Aufrufe mit derselben `commandId` können sich überschneiden. Übergeben Sie sie dem fremden System als Schlüssel
> gegen doppelte Ausführung; eine Abfrage vorab genügt nicht. Ob ein Befehl abgewiesen wurde, sehen Sie im Audit
> (`REJECTED`) und am Status der Instanz, nicht in der Activity.
>
> Leiten Sie Rollen und Rechte nicht aus der Antwort eines fremden Systems ab: Wer sie beeinflusst hat, kennt das
> Framework nicht und prüft es deshalb nicht auf eigene Vorteile.
>
> Hängen Activities ohne Zeitgrenze, laufen irgendwann keine weiteren mehr; die übrigen Schritte laufen weiter. Mit
> einem Prozess-Adapter gilt das nicht: Dort können sie alle Plätze der Engine belegen.

`ProcessDeclarations` ergänzt die Activity-Signaturen beim Prozess-Teilnehmer. `StepEvaluation`, `StepRef`
und `StepInputs.values` bleiben die Verbindung zwischen `blf-process` und dem lesenden `blf-engine`. Ruft eine
Activity `CREATE_OBJECT` oder `UPDATE_OBJECT`, nennt `ProcessCommand.fields` jedes Attribut als eigenes Feld
`properties.<attributeId>` (`SPEC-401` Nr. 1 e) (4)); die Werttypen dieser Übergabe stehen in `SPEC-401` Nr. 1 e) (5)
(festgelegt 2026-12-19,
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3 F25):
`ProcessCommand.fields` ist `Map<name, ObjectValue>`, und Text in der Textform eines anderen Typs, etwa
`TypedValue.Text("1.50")` für ein `DECIMAL`, passt nicht; ebenso ein `PseudonymizedValue` aus `StepInputs` an
`UPDATE_OBJECT` eines anderen Attributs und ein `UndeterminedValue`, je mit Fall und roter Mutation „als Wert
annehmen“. Ohne Übergabe prüft die
Objektkomponente `ProcessCommand.fields` bei der Ausführung: kein Feld `properties.*`, ein unbekanntes oder berechnetes
Attribut, ein Feld ohne Wert, ein fremdes Feld oder ein unpassender Typ sind `CommandRejected` mit
`SCHEMA_VALIDATION_FAILED` (`SPEC-401` Nr. 1 e)), mit Weg und Folge nach `SPEC-401` Nr. 3 e) (1) und (3), also ein
gescheiterter Versuch nach `retryPolicy`; dieser Slice belegt je Verstoß
einen Fall ohne Wirkung. Der
Aufruf erfolgt im Prozess, der den `advance`- bzw. lokalen Worker bindet. Die Befehlsfähigkeit wird allein
aus dem laufenden Schritt erteilt. Sie verwendet die bestehenden Handler und die `CommandLedger`-Semantik.
Lease, Mandant, Abbruch und Frist schützen den Commit des Abschlusses. Bereits gestartete externe Wirkungen
können nach SPEC-005 Nr. 4 b) fortdauern. Die Anwenderdokumentation übernimmt die Grenze aus SPEC-401 Nr. 3 d).

- **Folgelauf zu V4 aus**
  [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md):
  O führt zum Entzug erst hinter `INVOKE_ACTIVITY`, und ein berechnetes Attribut wurde allein durch die Änderung eines
  anderen Objekts unbestimmt, je am `EVALUATE_RULE` und am Befehl. Erwartung nach `SPEC-401` Nr. 4 a) (7): Der Versuch
  scheitert; weder `INVOKE_ACTIVITY` noch der Entzug wirkt. Rote Mutation: Die Suche nach dem nächsten Befehl geht über
  `INVOKE_ACTIVITY` hinweg.
- **Validierung am Befehl einer Activity aus**
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md), der in `done/` liegt, wenn dieser
  Fall entsteht:
  Eine Activity ändert ein Objekt und ruft danach einen Befehl, der eine aktive Validierung verletzt, je Lauf
  `UPDATE_OBJECT` und `DELETE_RELATION`. Gegenlauf: Beide Befehle sind
  zugelassen. Erwartung nach `SPEC-461` Nr. 3 a) und `SPEC-401` Nr. 3 e) (1): `CommandRejected` mit
  `VALIDATION_RULE_REJECTED`; der Versuch gilt als gescheitert, auch die erste Änderung entfällt, und das Ereignis der
  Abweisung ist erfasst. Im Gegenlauf wirken beide. Rote Mutation: Allein
  `prepare` der Standwahl wertet aus.

Der Test hält die Activity über ein Double an, ohne Wartezeit (`SOLID-ZEIT-01`). E2E heißt `make e2e-embedded`.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| D1 | doppelte `activityId`; `activityId` und Parametername außerhalb der Form; doppelter Parametername | `ACTIVITY_CONFIGURATION_INVALID`, keine Anfrage angenommen | Unit, E2E | je Prüfung entfällt |
| D2 | Paket mit unbekannter Activity, unbekanntem, fehlendem verlangten und falsch getyptem Parameter, unzulässig verwendetem pseudonymisiertem Attribut; Ausdruck vom Typ `DECIMAL`, `DATE`, `DATETIME` oder `LIST<T>` | `PROCESS_DEFINITION_INVALID` mit Pfad; der aktive Stand bleibt | Unit, E2E | je Prüfung entfällt |
| D3 | verlangter und wahlfreier Parameter je Typ `TEXT`, `BOOLEAN`, `INTEGER` und `UUID`; wahlfreier nicht genannt | Werte typisiert, der wahlfreie fehlt | Unit, E2E | Wert als Text übergeben |
| D4 | genannter Parameter ohne Wert; unbestimmter Wert | gescheiterter Versuch, die Activity läuft nicht | Unit, E2E | Aufruf mit leerem Wert |
| D5 | `ObjectChanged.v2`: `UPDATE_OBJECT` ändert `s`, danach Activity mit einem Parameter aus `k`, das aus `s` berechnet wird; Neuberechnung angehalten, dann abgeschlossen; eigene Läufe: Auftrag in `QUARANTINED`, der auch eine Änderung von U an einem zweiten Eingang von `k` trägt, U weder Urheber der Instanz noch in der Urhebermenge von `k`, und Rolle für U; `k` danach unbestimmt | kein Aufruf, `WAIT`, `stepAttempts` unverändert; danach genau ein Aufruf mit dem neuen Wert; ohne Warten, `OWN_ADVANTAGE_REJECTED`; gescheiterter Versuch ohne Aufruf | Unit | Start ohne Warten; Warten zählt als Versuch; `causes` des Auftrags fehlen |
| R1 | Ausnahme, danach Erfolg; der Parameter ändert sich dazwischen | gleiche `commandId`, neuer Wert, ein gezählter Versuch | Unit, E2E | Kennung je Versuch neu; Parameter gehalten |
| R2 | Höchstzahl der Versuche; ohne `retryPolicy` | `FAILED`; Vorgabe nach `SPEC-214` | Unit | Vorgabe nicht angewandt |
| R3 | Rückkehr nach Ablauf der Frist, ohne und mit Übernahme durch einen zweiten Worker | kein Befehl des ersten Laufs wirkt | Unit, E2E | Frist im Abschluss nicht geprüft; Lease nicht geprüft |
| R4 | Absturz nach der Rückkehr, vor dem Commit des Abschlusses | kein Befehl wirkt; erneuter Aufruf mit gleicher `commandId`, danach wirkt jeder genau einmal | E2E | Befehle einzeln festgeschrieben |
| R5 | `CONFLICT` im Abschluss, einmal; Wechsel der Sperre im Abschluss; Konflikte bis zur Höchstzahl | die Activity lief einmal, die Befehle wirken einmal. `CONFLICT` bis zur Höchstzahl: `PERSISTENCE_UNAVAILABLE`, kein Befehl wirkt; Wechsel der Sperre bis zur Höchstzahl: `CONFLICT`, kein Befehl wirkt; beides ein gescheiterter Versuch, gebucht oder mit Ablauf der Lease | Unit | Wiederholung umfasst die Activity |
| R6 | die Activity endet mit `IOException`, `InterruptedException`, `BlfException` je mit `NOT_INITIALIZED`, `POLICY_UNAVAILABLE` und `OWN_ADVANTAGE_REJECTED`, selbst gebildetem `CommandRejected`, `TransactionFailed` | je ein gezählter Versuch mit Backoff, kein Ereignis der Abweisung, kein `FAILED` vor der Höchstzahl; der Mandant dahinter läuft | Unit | allein `RuntimeException` gefangen; Code der Activity wie einer des Kerns gewertet |
| R7 | die Activity kehrt mit gesetztem Unterbrechungszeichen zurück | die Befehle wirken; der Faden des Workers läuft weiter | Unit | Zeichen bleibt gesetzt |
| R8 | die Activity endet mit einem `java.lang.Error` | er verlässt den Aufruf unverändert; kein Befehl wirkt; der Platz ist frei, `submit` und der Kontext sind beendet; die Lease läuft ab | Unit | Platz bleibt belegt; Kontext bleibt offen |
| B1 | zwei Befehle, beide gelingen; der zweite liest, was der erste schrieb | beide wirken im Commit des Schritts, Kennungen mit den Ordnungszahlen 0 und 1 | Unit, E2E | eigene Transaktion je Befehl; gleiche Kennung; Reihenfolge vertauscht |
| B2 | der zweite Befehl wird abgewiesen, ein dritter folgt; in `E2E-055` darf die auslösende Person K und das geänderte Attribut lesen | nichts wirkt, genau ein Ereignis der Abweisung, der dritte läuft nicht, gezählter Versuch | Unit, E2E (`E2E-055`) | Abschluss setzt nach der Abweisung fort |
| B3 | Activity gibt Befehle und endet mit einer Ausnahme | nichts wirkt, gezählter Versuch | Unit, E2E | Abschluss auch nach Ausnahme |
| B4 | `OWN_ADVANTAGE_REJECTED`; `POLICY_UNAVAILABLE`; `PSEUDONYMIZATION_UNAVAILABLE` im Abschluss | `FAILED` ohne Wiederholung; ohne Versuch wiederholt, die Activity läuft erneut | Unit | jede Abweisung zählt gleich |
| B5 | `submit` nach dem Ende von `execute`, auch aus einem gestarteten Thread und nach einer Ausnahme; `submit` aus einem zweiten Thread während des Laufs; Felder nach `submit` geändert; ein Prüfwert in den Feldern, je bei Erfolg, Abweisung und Ausnahme | `ACCESS_DENIED`, keine Wirkung; angenommen; der Stand bei `submit` wirkt; der Prüfwert steht in keinem Logeintrag | Unit, E2E | Zugang bleibt offen; keine Kopie; Felder im Text der Meldung |
| B6 | Verstöße nach `SPEC-401` Nr. 1 e) an `CREATE_OBJECT` und `UPDATE_OBJECT`, je Verstoß | `SCHEMA_VALIDATION_FAILED`, keine Wirkung | Unit | je Verstoß: als Wert annehmen |
| B7 | `UPDATE_OBJECT` aus der Activity | neue Version mit `processWrite`: Instanz, Schritt, Befehl, leeres `fields` | Unit, Integration | Beleg fehlt |
| B10 | aus dem [Planreview](../../../reviews/2026-12-25-slice-780-plan-review.md) (dort A1): Eine andere Instanz schreibt eine Position über `execute`, je unter `RelationChanged.v2` und aus einer Activity; ein Prozess unter `ObjectChanged.v2` liest sie; Gegenproben: der Feldbeleg der anderen Instanz ist nicht leer, nennt aber die gelesene Position nicht; die eigene Activity schrieb die Position | fremde Änderung mit ihren Urhebern, der Entzug wirkt; kein `PROVENANCE_MISSING`; in den Gegenproben weiter `PROVENANCE_MISSING` | Unit, E2E | leeres `fields` gilt als fehlende Herkunft; jeder unvollständige Feldbeleg gilt als fremde Änderung |
| B8 | Activity ohne Befehl | Übergang geschrieben, sonst nichts | Unit | Abschluss entfällt |
| B9 | eine Activity gibt `UPDATE_OBJECT` ohne Rechtebezug und `END_ASSIGNMENT` mit Wirkung, in beiden Folgen; dasselbe mit `END_ASSIGNMENT` ohne bestehende Zuweisung; zwei gewöhnliche `UPDATE_OBJECT`, während eine andere Änderung des Mandanten angehalten ist | beide wirken in einem Abschluss mit höchstens einem Wechsel der Sperre; die Activity lief einmal; die andere Änderung wartet, kein `CONFLICT` | Unit | je Befehl genau sein Modus verlangt; Modus allein aus dem ersten Befehl; mehrere Befehle sperren geteilt |
| U1 | ein Parameter liest eine Angabe, die U änderte; die Activity weist U eine Rolle zu; Gegenprobe mit X | `OWN_ADVANTAGE_REJECTED`; mit X zugewiesen | Unit, E2E | Urheber der Parameter fehlen im Abschluss |
| U2 | wie U1 über das Regelresultat eines `BRANCH` auf dem Weg | `OWN_ADVANTAGE_REJECTED` | Unit | Urheber des Wegs fehlen |
| U3 | `unknown` in den Urhebern der Instanz oder eines Parameters | `FAILED` mit `CAUSES_MISSING`, die Activity läuft nicht | Unit | Prüfung erst im Abschluss |
| A1 | Aktivierung mit Abbruch vor dem Start; während die Activity läuft, nachdem sie einen Befehl gab | kein Start; Aktivierung schreibt fest, ohne zu warten, der Befehl wirkt nicht, `ABORTED`, ein `PROCESS_INSTANCE_ABORT` | Unit, E2E (`E2E-024`) | Abbruch allein beim Start geprüft |
| A2 | Aktivierung mit Abbruch nach dem Abschluss | der Schritt hat gewirkt, danach `ABORTED` ohne weiteren Schritt | E2E | Abbruch nimmt Bewirktes zurück |
| A3 | während die Activity läuft und schon einen Befehl gab: Rolle zuweisen, anderes Paket aktivieren, Mandanten sperren (eigener Lauf) | alle schreiben vor ihrer Rückkehr fest; `UnitOfWork` hat keine offene Transaktion dieses Fadens | Unit, E2E (`REG-E2E-010`) | Lauf in der Transaktion von Start oder Abschluss |
| A4 | Mandant gesperrt vor dem Start; während des Laufs, `maxAttempts` 1; Aufheben nach der Rückkehr, vor und nach Ablauf der Lease; Gegenlauf: Sperre begann und endete vor der Übernahme, dann Absturz | kein Start; keine Wirkung, die Instanz bleibt unverändert; danach läuft die Activity erneut, `stepAttempts` 1, und die Befehle wirken einmal; im Gegenlauf `FAILED` | Unit, E2E | Mandant allein beim Start geprüft; Sperre zählt als Versuch; jede Sperre in `locks` zählt; Korrektur erst nach der Prüfung der Höchstzahl |
| A5 | während die Activity läuft, wird das geänderte Recht wirksam, das den Befehl verbietet | im Abschluss abgewiesen | Unit | Prüfung am Stand des Starts |
| W1 | lokaler Worker und `advance` | gleiches Ergebnis | Unit | zweiter Ausführungsweg |
| W2 | drei fällige Instanzen, die zweite vor `INVOKE_ACTIVITY` | Gruppen 1, 2, 3; `more` wahr; die Lease der dritten beginnt nach der Activity | Unit | Gruppe über die Activity hinweg |
| W3 | zwei Fäden, eine angehaltene Activity, eine fällige Instanz eines anderen Mandanten | die andere wirkt, bevor die Activity zurückkehrt | Unit, E2E | ein Faden |
| W4 | zwei Fäden, eine Activity hängt über ihre Frist hinaus; dahinter mehr Instanzen vor `INVOKE_ACTIVITY`, als eine Gruppe fasst, danach eine mit `END_ASSIGNMENT`; eine wartende ist abzubrechen; danach kehrt die Activity zurück; weiterer Lauf ohne hängende: Der Start der ersten scheitert mit `EVALUATION_ERROR`, eigener Lauf mit Warten nach D5 | die Rolle endet; keine zweite Activity beginnt, keine wartende Instanz verliert einen Versuch, `more` ist danach falsch; die abzubrechende geht nach `ABORTED`; nach der Rückkehr beginnt die nächste Activity, im weiteren Lauf ohne sie | Unit | Activities belegen jeden Faden; Übernahme sieht allein die erste Seite; `more` zählt wartende Activities; Platz wird mit der Frist oder nie frei; Platz bleibt nach gescheitertem Start belegt |
| W5 | `shutdown` mit Frist, während eine Activity hängt; sie kehrt danach zurück; Gegenlauf: Rückkehr vor der Frist | `shutdown` endet mit der Frist, `unfinished` zählt sie, die Activity wird nicht unterbrochen, ihre Befehle wirken nicht; im Gegenlauf wirken sie | Unit | Warten ohne Grenze; Unterbrechung des Fadens |
| S1 | `SEC-57`: Eine laufende Activity ruft einen ändernden Driving Port mit eigenem Principal, aus ihrem Thread und aus einem gestarteten | `ACCESS_DENIED`, nichts geschrieben | E2E | Ausführung setzt den Kontext nicht; Kontext nicht vererbt |
| V4 | Folgelauf aus [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md), oben beschrieben | der Versuch scheitert; weder `INVOKE_ACTIVITY` noch der Entzug wirkt | Unit | Suche geht über die Activity hinweg |
| V5 | Validierung aus [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md): `UPDATE_OBJECT`, danach ein Befehl, der eine aktive Validierung verletzt; Gegenlauf ohne Verletzung | nichts wirkt, `VALIDATION_RULE_REJECTED` erfasst; im Gegenlauf wirken beide | Unit | allein `prepare` der Standwahl wertet aus |
| V6 | aus [slice-648](../done/slice-648-entzug-im-zweifel.md): Eine Position auf O ist offen, und der einzige mögliche Entzug liegt hinter `INVOKE_ACTIVITY`; das Ziel besteht | `FAILED` mit `PROVENANCE_MISSING`; kein Entzug, die Activity läuft nicht. Liegt slice-648 noch nicht in `done/`, ergänzt er die Zelle | Unit | die Suche läuft über die Activity hinweg |
| V7 | aus [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md): `EVALUATE_RULE`, danach `INVOKE_ACTIVITY` mit zwei Befehlen; dazu eine Wiederholung allein des Abschlusses | die Ereignisse beider Befehle nennen den Regelschritt mit seiner `decisionId`, nach der Wiederholung dieselben | Unit | Befehle einer Activity ohne Einträge |
| V8 | aus [slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md), dort Z1a; gilt, wenn er schon in `done/` liegt, sonst trägt er die Zelle: Entzug hinter `INVOKE_ACTIVITY`; Entzug allein in einer Activity | der erste lässt weiterlaufen, der zweite nicht | Unit | die Suche endet an der Activity; der Befehl einer Activity zählt als Entzug |

Der Abschluss sperrt den Rechtezähler erhöhend, wenn ein Befehl das verlangt, sonst bei mehreren Befehlen ausschließlich
ohne Erhöhung, bei höchstens einem geteilt. Hält er ihn erhöhend, genügt das jedem Befehl. Was aus `execute` der
Activity kommt, trägt nie eine Bedeutung für den Kern: Jede Ausnahme ist ein gescheiterter Versuch ohne Code.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-462` Nr. 5 a), b), c) | D1; D2 bis D4; R1 |
| `SPEC-462` Nr. 5 d) | R1 bis R3, R6 bis R8, B3 |
| `SPEC-462` Nr. 5 e) | D4, D5, U3, A1, A4 |
| `SPEC-462` Nr. 5 f) | A1, A3 |
| `SPEC-462` Nr. 5 g) | R3, R5, B1, B2, B8, B9, U1, U2, A1, A4, A5 |
| `SPEC-462` Nr. 5 g), `SPEC-401` Nr. 3 a): frühere Regelauswertungen an jedem Befehl | V7; liegt [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) beim Start nicht in `done/`, trägt er sie |
| `SPEC-386` Nr. 6: Rechtezähler vorab, übrige Sperren je Befehl | B9, R5 |
| `SPEC-486` Nr. 5: `java.lang.Error` unverändert | R8 |
| `SPEC-401` Nr. 1 e) (5): Parameter und Werte | D2, D3 |
| `SPEC-462` Nr. 5 h) | R1, R4, B4 |
| `SPEC-401` Nr. 1 e), Nr. 3 b), c), e) | B6; B5, B7; B1; B2, B4 |
| `SPEC-401` Nr. 3 d) | Ausnahme: [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md), Import [slice-781](slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md); `SEC-57` mit laufender Activity S1 |
| `SPEC-401` Nr. 4 a) (4) | D5 |
| `SPEC-401` Nr. 4 a) (7) | V4 |
| `SPEC-401` Nr. 4 a) (5), Entzug im Zweifel, Teil `INVOKE_ACTIVITY` | V6 |
| `SPEC-401` Nr. 4 k) (1): Entzug hinter und in einer Activity | V8 |
| `SPEC-005` Nr. 4 b), `E2E-024` | A1, A2 |
| `SPEC-441` Nr. 4 f) (3) | B7; Schreibung einer anderen Instanz: B10 |
| `SPEC-401` Nr. 4 a) (5): fremd ist, was nicht diese Instanz schrieb, Teil `execute` | B10; Schreibung der eigenen Activity: Ausnahme, [slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) |
| `SPEC-454` Nr. 3 c), `SPEC-301` Nr. 1 f) | A4, W1; übrige Schritte: [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) F2 |
| `SPEC-454` Nr. 7, `SPEC-1010` | W2 bis W4; Zahl der Fäden: [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) F1 |
| `SPEC-428` Nr. 7 | W5; Bau: [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) F4 |
| `SPEC-214` | R2 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Activity läuft in der Transaktion des Starts oder des Abschlusses“ | A3 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „`CONFLICT` im Abschluss ruft die Activity erneut“ | R5 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Eigene Transaktion je Befehl“ | B1, B2 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Abbruch allein beim Start geprüft“ | A1 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Urheber der Parameter fehlen im Abschluss“ | U1 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Kontext endet nicht mit der Activity, oder er gilt nicht für gestartete Threads“ | [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) G4, G2; S1 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Activities dürfen jeden Faden belegen“ | W4 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Der Start wartet nicht auf die Neuberechnung“ | D5 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Der Platz bleibt nach gescheitertem Start belegt“ | W4 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Eine Sperre des Mandanten zählt als Versuch“ | A4; [slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md) F2 |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Weitere Instanzen in der Gruppe einer Activity übernommen“ | W2 |
| `REG-E2E-010` · `E2E-013` · `E2E-023` | D1 bis D4, R1, A3, A4 · D2 · ein Audit je Abbruch A1 |
| DoD Registrierung / Ausführung / Abbruch und Sperren | D1 bis D4 / D5, R1 bis R8, B1 bis B10, U1 bis U3, W1 bis W5, V4 bis V7 / A1 bis A5, S1 |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md),
[slice-784](../done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md),
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) und
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) liegen in `done/`. Kein Slice in `in-progress/` nennt
in §3 `ProcessKernel.kt`, `ProcessStandwahl.kt`, `ProcessWorker.kt` oder `RulePackage.kt` oder ändert den Hauptquelltext
von `blf-engine` oder `blf-rules` (Ort: die Pläne in `in-progress/`); das betrifft
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md),
[slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md),
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md),
[slice-648](../done/slice-648-entzug-im-zweifel.md),
[slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md),
[slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md),
[slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md) und
[slice-777](../done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md).
`SPEC-462` Nr. 5 g) und `SPEC-386`
Nr. 6 nennen auf `main`, dass der Abschluss den Rechtezähler vorab sperrt, bestimmt aus allen Befehlen, und die übrigen
Sperren je Befehl (F-2); erfüllt am 2026-12-25. Das [erste](../../../reviews/2026-12-25-slice-297-plan-review.md) und
das [zweite Planreview](../../../reviews/2026-12-25-slice-297-plan-review-2.md) und die [Nachschau zur
Entscheidung](../../../reviews/2026-12-25-adr-0229-review.md) sind eingearbeitet, und der Nutzer hat den Bau nach Angabe
des Koordinators am 2026-12-25 freigegeben, nach den genannten Vorgängern.
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) ist angenommen, ihr Text steht in der Spezifikation.

**Berührung:** Die eigene Gruppe einer Activity und die nach `SPEC-486` Nr. 5 e), die
[slice-567](../done/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
gebaut hat (`ProcessClaimGroup`), sind dieselbe Grenze. Dieser Slice nutzt sie.

Aus [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) übernimmt er
`ActivityExecutionContext` in `blf-model`: Die Ausführung ruft `execute` mit `run` darin auf (R8, S1). Der Kontext endet
mit `execute`, nicht mit der Frist des Schritts. Eine neue Operation oder Umsetzung eines Driving Ports braucht ihren
Eintrag in `DrivingPorts` und `ActivityPorts` der Referenzanwendung. Ein Lambda an `BackgroundWorkPort`,
`IamBackgroundWorkPort`, `MessageIntakePort` oder `ProcessStepPort` findet `DrivingPortInventoryTest` nicht; das Review
liest, ob es an eine gesperrte Klasse weiterreicht.

**Reihenfolge:**
[slice-804](../done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md)
geht voraus: Baut dieser Slice einen gehaltenen Körper unter neuem Namen, meldet `make process-proof-check` den alten
Eintrag.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) beginnt; er braucht
Schritt, Parameter und Beleg einer ausgeführten Activity.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Registrierung (D1 bis D4) wird ein eigener Slice davor;
  der Leser weist `INVOKE_ACTIVITY` bis zum Ende der Ausführung weiter ab.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die
  [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) nicht entscheidet; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Activity-Registrierung und tatsächliche Ausführung sind auf `main` integriert. `make gates` und
`make e2e-embedded` bestehen, unabhängiger Review und Verifikation sind verankert, §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Command-Fähigkeit bleibt gegenüber dem beendeten Schritt gültig. **Ausgang:** bei Closure.
- Bis der Provisionierungs-Worker den Rechtezähler sperrt, kann der Abschluss an ihm mit `CONFLICT` scheitern; er wird
  wiederholt, bei erschöpften Wiederholungen zählt ein Versuch. Der Worker sperrt ihn seit
  [slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) zuerst;
  dessen Fall P6 lief gegen eine Transaktion, die den Zähler ausschließlich hält, nicht gegen den Abschluss einer
  Activity. **Ausgang:** bei Closure.
- Hängende Activities ohne eigene Zeitgrenze belegen alle Plätze für Activities eines Replikats. **Ausgang:** bei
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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
