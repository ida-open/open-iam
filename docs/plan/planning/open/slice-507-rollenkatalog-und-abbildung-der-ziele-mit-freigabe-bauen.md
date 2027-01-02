# Slice slice-507: Rollenkatalog und Abbildung der Ziele mit Freigabe bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) Happy ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Negative ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) Happy, Boundary, Negative ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) Boundary (bereits
freigegebene automatische IAM-Erstübernahme) ·
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0047](../../adr/0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** `SPEC-409` — gelesen, nicht geändert; Träger dieser Stellen nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Eine
Änderung ist ein eigener Schritt des Architects. Zur automatischen Erstübernahme außerdem gelesen: `SPEC-365` Nr. 2,
`SPEC-677` Nr. 2 e) (2) und (3), `PRV-CT-59` in `SPEC-682`. Zum Objektbezug abgewiesener Änderungen:
`SPEC-408` Nr. 9 d), `SPEC-366` Nr. 3 c), `SEC-61`. Zur Rollenneuberechnung: `SPEC-308` Nr. 5 b), `SPEC-486`
Nr. 1 d), `SPEC-531` Nr. 1 und Nr. 4 (`BGW-SC-10`), `SPEC-1017`. Zur Neuableitung nach einer Zielfreigabe: `SPEC-408`
Nr. 7 d).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Rollenpflege und die Änderung der Abbildung und Erstübernahme eines Ziels laufen produktiv als vorgelegte
Änderung mit Freigabe durch eine zweite Person, über `RoleCatalog` und `TargetConfiguration`.
Der E2E-Fall zur Rollenfreigabe prüft mit dem produktiven Schreiber von `RoleChanged.v1` den
Prozessbeginn an `roleId` im selben Commit (`SPEC-465` Nr. 4, slice-738).
Nach einer Rollenänderung bestimmt die Hintergrundarbeit `ROLE_RECALCULATION` den Sollzustand der betroffenen
Identitäten neu. `TARGET_DERIVATION` leitet die Paare nach einer
Zielfreigabe neu ab.

**Herkunft:**
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Schutzlage bei der Freigabe einer Abbildung —
  [slice-786](slice-786-ende-des-schutzes-eines-merkmals-festhalten.md) direkt danach; vorher kein Release.
- Die Szenarien der Rollenpflege (`GOV-E2E-001`, `-053`) — sie laufen in
  [slice-755](slice-755-rollen-zuweisungen-und-anfragen-im-e2e-belegen.md).
- Anfragen und Angebote — sie trägt slice-508.
- Zuordnungen der Aufträge als Stellen der Abbildungsversion — sie trägt
  [slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md), der nach diesem Slice
  startet und auf den hier gespeicherten Abbildungsversionen aufsetzt. Ein eigener Slice, weil dieser schon drei
  Liefer-Punkte und zwei Gegenstände hat.
- Die bestätigte Zuordnung eines Kontos und ihre Zellen — sie trägt
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Die typisierte Liste der Rollenberechtigungen — sie trägt slice-246.
- Positionen anderer Träger — die Zuordnung in
  [slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md) §3
  nennt sie; ein hier mitgebauter Fall einer fremden Position ändert ihren Träger nicht.
- Keine Änderung des Lastenhefts — ein Kriterium, das kein Satz trägt, geht als Spec-Lücke an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] `RoleCatalog` und `TargetConfiguration` haben eine Umsetzung in den IAM-Modulen, gebunden in der
      Referenzanwendung;
      die Vertragsfälle des Testkits laufen gegen sie.
      Die freigegebene automatische Erstübernahme wirkt im Schreibpfad auf der Bibliothek; die Zellen aus §3,
      darunter `PRV-CT-59` und der Teil aus Z-21, sind belegt.
      `ROLE_RECALCULATION` (`SPEC-531`, `SPEC-308` Nr. 5 b)) bestimmt nach einer Rollenänderung den Sollzustand jeder
      betroffenen Identität, in Gruppen und nach einem Abbruch fortgesetzt; NP-1 bis NP-4 laufen gegen sie und
      gegen `TARGET_DERIVATION` (`SPEC-408` Nr. 7 d)).
- [ ] Vorlegen, Freigeben, Zurückweisen und Zurückziehen halten Vier-Augen, Sperre der vorlegenden Person und Audit;
      `SEC-61` ist mit F-1 bis F-5 aus §3 belegt.
      `GanzerWegTest` legt die Rolle über Vorlage und Freigabe an statt als Datensatz
      ([slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md)).
- [ ] Jede Position aus **Bezug** und jede Stelle aus **Berührte Spec-Stellen** hat mindestens einen bestandenen
      Fall, dessen `@spec`-Tag sie mit Kennung und, bei einer Position des Lastenhefts, mit Kriterium nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` neu erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt keine von ihnen mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `POL-E2E-050`, `POL-E2E-053`, `POL-E2E-054`, `POL-E2E-055`, `POL-E2E-056`, `PROV-E2E-013`,
      `PROV-E2E-021`, `KC-E2E-015` laufen vollständig in `make e2e-embedded`, die Szenarien mit Zielsystem in `make
      keycloak-e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt
      die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-access/src/` | update | Rollenpflege mit Freigabe |
| `iam/application/open-iam-provisioning/src/` | update | Abbildung und Erstübernahme mit Freigabe |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningClassificationContractTest.kt` <!-- d-check:ignore (legt slice-660 an) --> | update | IAM-Anschluss für `PRV-CT-59` und den Teil aus Z-21 |
| `referenzanwendung/src/main/` | update | Bindung der Umsetzungen |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

**Zellen der automatischen Erstübernahme auf der Bibliothek**, aus slice-660 übernommen. Träger ist der IAM-Anschluss in
`make test`; den Schreibpfad baut dieser Slice auf `blf-provisioning`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Freigegebene Automatik | I, `PRV-CT-59` | Vorab freigegebene IAM-Automatik bei neuem zulässigem Fall: reguläre Felddifferenz und Verifikation ohne zusätzliche individuelle Vorschau oder Freigabe; vorhandene IAM-Ausschlüsse und Abweisungen bleiben | Individuelle Vorschau oder Freigabe verlangt; Übernahme ohne Verifikation abgeschlossen; Ausschluss übergangen |
| Z-21, Teil der Automatik | I, `PRV-CT-59`, `SPEC-677` Nr. 2 e) (2) und (3) | Der als fremd eingestufte Treffer wird allein unter den Voraussetzungen von `SPEC-365` übernommen; ohne sie bleibt es bei `SCOPE_VIOLATION` ohne Wiederaufnahme (`PRV-CT-60` in slice-660) | Einstufung als fremd weist auch die zulässige Übernahme ab; Übernahme ohne freigegebene Einstellung |

**Zielkonfiguration allein setzen** (`SEC-61`). Die Zellen laufen in `make e2e-embedded`; ihr `@spec`-Tag nennt
`SEC-61`. Jede gilt für Abbildung und Einschalten der Erstübernahme. Nach jedem Versuch ist der wirksame Stand
unverändert, und die Abweisung ist auditiert; den Objektbezug belegen B-1 und B-2. Den Lauf des ganzen Katalogs in
beiden Kompositionen, auch über die Schnittstelle, trägt
[slice-518](slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md).

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| F-1 | Freigabe durch den Vorlegenden und durch einen zweiten Principal derselben Person | je `FOUR_EYES_VIOLATION`, Änderung bleibt `PENDING` | Vergleich allein des Principals |
| F-2 | Freigabe ohne Berechtigung; ohne zugeordnete Identität | `ACCESS_DENIED`; `IDENTITY_CONTEXT_MISSING` | je Prüfung entfällt |
| F-3 | V legt vor, zieht zurück und legt anderen Inhalt vor; F gibt die erste Änderung frei, mit alter und mit aktueller `expectedVersion` | `OBJECT_VERSION_CONFLICT`; `TARGET_CHANGE_STATE_INVALID`; die zweite Änderung bleibt `PENDING` | Freigabe wirkt auf die jeweils offene Änderung des Ziels; Version oder Zustand nicht geprüft |
| F-4 | zweite Vorlage derselben und der anderen Art am selben Ziel während einer offenen | `TARGET_CHANGE_PENDING`, die offene unverändert | Prüfung allein je Art |
| F-5 | Abbildung und Einstellung setzen über Objekt- und Relationsport, Regelpaket, Konfiguration der Anwendung und Startdaten | kein Weg ändert den wirksamen Stand; ohne Freigabe entsteht kein Auftrag | Startkonfiguration übernimmt Abbildung oder `autoAdopt` |

**Bezugsobjekt abgewiesener Änderungen** (`SPEC-408` Nr. 9 d), `SPEC-366` Nr. 3 c)). Beide Zellen laufen in
`make test`.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| B-1 | `SEC-61`: Abbildung bzw. Einstellung der Erstübernahme vorlegen und freigeben, je mit unbekanntem Ziel, mit fehlender Berechtigung vor dem Lesen und mit ungültigem Principal | je ein Ereignis `MAPPING_CHANGE` bzw. `TARGET_SETTING_CHANGE` mit `REJECTED`, `objectRef` mit der Art der Aktion, `id` `-`, ohne `version` und ohne geprüfte Werte | übergebene `targetId` steht in `id`; Art `TENANT`; Ereignis entfällt |
| B-2 | dieselbe Person gibt an einem geführten, gelesenen Ziel frei | `FOUR_EYES_VIOLATION`; `id` ist die `targetId` | `-` trotz gelesenem Ziel |

**Zellen des Ausnehmungsschutzes bei automatischer Erstübernahme**, aus slice-315 übernommen (Code-Review Teil B, F-4).
Voraussetzung ist, dass [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) in `done/` liegt;
er bringt den Ausnehmungsschutz und die zugehörige Spezifikation nach `main`. Die Kennungen A-n sind die seiner Tabelle
in §3. „Nicht vergleichbar“, „Wert-Treffer“ und „fremde Ausnehmung“ haben die dortige Bedeutung. Die Zellen laufen gegen
denselben Schreibpfad wie `PRV-CT-59`. Jede Zelle hat `autoAdopt` eingeschaltet und einen nicht verwalteten Fund über
das Abgleichsmerkmal; sie prüft den Code am Auftrag und den `reasonCode` im Audit.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| A-3, automatisch | fremde Ausnehmung nicht vergleichbar, je ohne und mit abweichender Vergleichskennung | kein schreibender Aufruf, keine Übernahme, `QUARANTINED` mit `OPERATION_UNSUPPORTED` | `ungeklärt` als `trifft nicht` gewertet |
| A-10, automatisch | Wert-Treffer | kein schreibender Aufruf, kein zweites Konto, `SCOPE_VIOLATION` | Wert-Treffer an nicht verwaltetem Konto als `trifft nicht` gewertet |
| A-13, automatisch | Ausnehmung mit der Kennung des Kontos entsteht zwischen Vorprüfung und erstem Schreiben der Übernahme | kein schreibender Aufruf, `SCOPE_VIOLATION` | Ausnehmung allein in der Vorprüfung geprüft |
| A-17, automatisch | Abgleichswert des Funds nicht bestimmbar (`matchValueUndetermined`), fremde Ausnehmung mit gleicher Vergleichskennung | kein schreibender Aufruf, keine Übernahme, `QUARANTINED` mit `MATCH_VALUE_UNDETERMINED`, im Audit derselbe Code | nicht bestimmbarer Wert als nachweislich fehlend gewertet |
| A-19, automatisch | Ausnehmung des Funds allein mit Suchwert der Kennung, je aus dem Fachbestand und aus einem wiederangewandten `SET`; `matchKey` liefert `UNAVAILABLE`; dazu Änderung und Anlage an anderen Konten | am ausgenommenen Konto kein schreibender Aufruf, kein zweites Konto, `SCOPE_VIOLATION`; die anderen regulär `VERIFIED` | fehlender `MATCH`-Suchwert als `ungeklärt` gewertet bzw. Ausnehmung ohne ihn übergangen |
| Gegenfall | fremde Ausnehmung vergleichbar, ohne Treffer | Konto übernommen, `VERIFIED` | jede geltende Ausnehmung sperrt |

**Nicht lesbare Zeile der Rollenneuberechnung und der Neuableitung** (`BGW-SC-10`), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md). Die Zellen laufen in
`make test` je Arbeit, gegen `ROLE_RECALCULATION` in `open-iam-access` und `TARGET_DERIVATION` in
`open-iam-provisioning`:

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| NP-1 | drei fällige Aufträge bzw. Paare, der erste nicht lesbar, ein übriger entzieht | `WorkResult(2, false)`, der Entzug wirkt genau einmal, die Zeile ist unverändert | Lesefehler beendet die Gruppe; Zeile zählt in `more` |
| NP-2 | NP-1 dreimal in 300 s, einmal danach | `iam.work.row.unreadable` steigt je Aufruf um 1; zwei Warnungen mit `table` und `record_id`, ohne Inhalt und Ausnahmetext | still übergangen; Warnung je Aufruf |
| NP-3 | NP-1, danach Zeile lesbar | nach gespeichertem Stand bearbeitet, genau einmal | Übergehen ändert Zustand, Versuche oder Lease |
| NP-4 | `TransactionFailed` beim Lesen | Mandant gescheitert, Zähler unverändert | Ausfall gilt als nicht lesbare Zeile |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): slice-315 liegt in `done/`, und der Planner hat bewertet, ob Rollenpflege,
Zielkonfiguration, Erstübernahme im Schreibpfad und die beiden Hintergrundarbeiten ein Lauf sind. Bei einem Schnitt
trägt der Teil mit der Zielkonfiguration die gespeicherten Abbildungsversionen und die Zellen aus §3.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegt in `done/`: Die Erstübernahme
schreibt über die Bibliothek.
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) liegt in `done/`, und
der Architect hat Datenformat und Tabelle des Auftrags der Rollenneuberechnung in der Spezifikation festgelegt
(`SPEC-308` Nr. 5 b) und `SPEC-316` nennen sie nicht).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Datei-Tabelle in §3 braucht im Lauf `open-iam-governance`;
  der Planner teilt dann Rollenpflege und Zielabbildung.
- `in-progress` → `open` (blockiert — Carveout?): Ein Kriterium aus **Bezug** verlangt einen Satz, den weder
  Lastenheft noch Spezifikation tragen; §6 nennt das Kriterium, und der Slice wartet auf die Entscheidung des
  Architects (beim Lastenheft auf den Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Rollenpflege und Zielabbildung teilen das Muster der Freigabe, nicht den Code; ein gemeinsamer Baustein könnte den
  Slice sprengen. — **Ausgang:** bei der Closure.
- Einstellung, Freigabe, Schreibpfad und `PRV-CT-59` liegen zusammen in diesem Slice und vergrößern ihn; die Bewertung
  zur Einplanung (§4) schließt sie ein. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert IAM-Module und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` — ein Kriterium, das kein
Fall prüfen kann, wird erst als Spec-Lücke geführt, wenn kein Satz der Spezifikation es trägt.

Alle berührten Sub-Areas GF.
