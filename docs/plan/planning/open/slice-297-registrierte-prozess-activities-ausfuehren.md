# Slice slice-297: Registrierte Activities im Prozesskern ausführen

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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0021](../../adr/0021-workflow-engine.md) · [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-005` Nr. 2 und 4 · `SPEC-401` Nr. 3 · `SPEC-440` Nr. 6 · `SPEC-454` Nr. 2–3, 6–7 ·
`SPEC-457` Nr. 1–3 · `SPEC-462` Nr. 5 und 7–8.
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-214`
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `INVOKE_ACTIVITY` führt die registrierte Activity mit typisierten Eingaben und einem an den laufenden
Schritt gebundenen Befehlszugang aus.

**Abgrenzung**

- Der Prozess-Adapter bleibt Aufrufgeber nach `ProcessExecution` und `ProcessStepPort`. Activities werden
  von der Anwendung vor `initialize` registriert. Die Anwendungslogik verbleibt in der registrierenden Anwendung.
- Paketaktivierung schreibt Wirkbeginn und Abbruch über
  [Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md).
  Dieser Slice ergänzt den Nachweis der Start- und Befehlsgrenze einer tatsächlich laufenden Activity.
  Die Kandidatenwahl von `APPLY_COMMAND`
  bleibt bei Slice 057. `EMIT_EVENT` folgt seinem eigenen Plan.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `ProcessActivity`, `ActivityContext`, `ProcessCommands` und `ProcessCommand` liegen in `blf-api`.
      Initialisierung prüft die registrierte Menge und die Paketprüfung die Deklaration und Parametertypen.
      Doppelregistrierung und ungültige Deklaration ergeben `ACTIVITY_CONFIGURATION_INVALID`. Eine fehlende
      Activity, fehlende oder unzulässige Parameter ergeben `PROCESS_DEFINITION_INVALID` (E2E-013), auch ein
      Parameter, der den Wert eines pseudonymisierten Attributs unzulässig verwendet (SPEC-238 Nr. 1, mit der Prüfung
      aus
      [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md)).
- [ ] `StepEvaluation` wertet Parameter lesend im gebundenen Stand aus. Fehlende Laufzeitwerte rufen die
      Activity nicht. Die Activity bekommt eine stabile Schritt-Command-ID und je Befehl eine stabile
      Ordnungszahl. Erneuter Aufruf wertet Parameter neu aus. Worker und `advance` nutzen dieselbe Ausführung.
      Frist, Wiederanlauf und eine abgefangene `CommandRejected` belegen die spezifizierte Versuchswirkung.
- [ ] Ein echter Abbruch-Commit sperrt weitere Activity-Starts und Befehlswirkungen der bereits laufenden
      Activity. Nach Schrittende und bei ändernden Driving-Port-Aufrufen aus ihrem Ausführungskontext gilt
      `ACCESS_DENIED`. PostgreSQL belegt vor und nach Commit den Status, unveränderte Fachwirkungen und das
      einmalige Abbruch-Audit (E2E-023, E2E-024).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Stelle `SPEC-214` trägt je Schrittart, auch `EMIT_EVENT` (slice-296) und `INVOKE_ACTIVITY` mit `Retry-After`,
      mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren Wortlaut prüft; die mit `make
      spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter
      „Ohne Nachweis“. Für `EMIT_EVENT` liegen die Fälle in `ProcessEmitEventTest.kt` („ein dauerhafter Fehler endet
      nach der Zahl der Versuche ohne Ereignis“, „ein Schritt über seiner Frist …“); ihnen fehlt dieser Tag.
- [ ] **E2E-Szenarien:** `REG-E2E-010` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
- [ ] **Security-Fall:** `SEC-57` (`SPEC-057`) läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts
      hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht. Die Abweisung des Imports belegt `make architecture-check` mit `ARCH-NEG-19`.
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
| `blf-api`, Port-Signaturstand, Anwendungsregistrierung | Neu / Update | Activity- und Schritt-Befehlsvertrag nach SPEC-401 und SPEC-462. |
| `blf-model`, `blf-rules`, `blf-catalog` | Update | Schrittform, Deklarationen des Teilnehmers und Prüfung bei Übergabe und Aktivierung. |
| `blf-engine` und `blf-process` | Update | Typisierte Parameter über `StepEvaluation`, Ausführung, Befehlsgrenze und Abbruch. |
| PostgreSQL-Durchstich und Vertragsfälle | Update | E2E-013, E2E-023, E2E-024, fehlende Parameter, Timeout und Wiederanlauf. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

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
gescheiterter Versuch nach `retryPolicy`, auch wenn die Activity die Ausnahme fängt; dieser Slice belegt je Verstoß
einen Fall ohne Wirkung. Der
Aufruf erfolgt im Prozess, der den `advance`- bzw. lokalen Worker bindet. Die Befehlsfähigkeit wird allein
aus dem laufenden Schritt erteilt. Sie verwendet die bestehenden Handler und die `CommandLedger`-Semantik.
Der gesperrte Paketstand, die aktuelle Lease und die zeitliche Schrittgrenze schützen den Commit. Start,
Befehlsprüfung und Überlappung mit Aktivierung werden getrennt belegt. Bereits gestartete externe Wirkungen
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
  `UPDATE_OBJECT` und `DELETE_RELATION`; sie fängt die Ausnahme und kehrt zurück. Gegenlauf: Beide Befehle sind
  zugelassen. Erwartung nach `SPEC-461` Nr. 3 a) und `SPEC-401` Nr. 3 e) (1): `CommandRejected` mit
  `VALIDATION_RULE_REJECTED`; der Versuch gilt als gescheitert, auch die erste Änderung entfällt, und das Ereignis der
  Abweisung ist erfasst. Im Gegenlauf wirken beide. Rote Mutationen: Die gefangene Ausnahme zählt als Erfolg; allein
  `prepare` der Standwahl wertet aus.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle ist eröffnet.
[Slice 296](../in-progress/slice-296-deklarierte-prozessereignisse-erzeugen.md) liegt in `done/` (`EMIT_EVENT` für
`SPEC-214`).
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) ist abgeschlossen.
Die Deklarations- und Abbruchmechanismen aus
[Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
sind auf `main` verfügbar. Der Nachweis der laufenden Activity aus E2E-024 liegt in diesem Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Activity-Kontext erfordert einen öffentlichen
  Portvertrag außerhalb von SPEC-401 und SPEC-462.
- `in-progress` → `open` (blockiert — Carveout?): Katalogteilnehmer, gemeinsamer Schrittpfad oder dauerhafte
  Abbruchentscheidung fehlen.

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
- Eine Aktivierung und der Beginn der Activity können zeitlich überlappen. **Ausgang:** bei Closure.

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
