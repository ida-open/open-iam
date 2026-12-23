# Slice slice-624: Ergebnis nach einer Aktivierung unabhängig vom Zeitpunkt der Verarbeitung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 b) und Nr. 9 a) · `SPEC-402` Nr. 9 f) und g) · `SPEC-004` j) — hier nicht
geändert; die Festlegung ist Sache des Architects und liegt vor dem Bau vor (§4).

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

**Ziel:** Haben mehrere Personen vor einer Regelaktivierung je eine geprüfte Eingabe geändert und haben zwei Personen
die Regel unterschrieben, ist das Ergebnis der Berechnung dasselbe, gleich wann die früheren Änderungen verarbeitet
werden.

**Der Mangel.** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt das zu, `SPEC-402`
Nr. 9 g) wiederholt es, die Regeln in Nr. 9 f) und g) leisten es nicht. Er besteht auf `main` schon. Er geht allein zu
Lasten der betroffenen Person, niemand gewinnt ein Recht. Bis er behoben oder das Lastenheft geändert ist, gilt g) an
dieser Stelle als nicht erfüllt. Drei Wege sind bekannt; P und Q aktivieren jeweils die Regel, U und V ändern vorher:

- **Weg A, zwei Änderungen:** U ändert E1, V ändert E2, beide geprüft. Die neue Regel liest beide und gibt U ein Recht.
  Sind die Änderungen vor der Aktivierung verarbeitet, wird der Wert geschrieben. Sind sie noch offen, wird er
  unbestimmt.
- **Weg B, anderes Attribut desselben Auftrags:** Die neue Regel für Y liest die geänderten Eingaben nicht, das Attribut
  W am selben Objekt aber schon. Läuft der Auftrag der Aktivierung zuerst, rechnet er auch W, und U und V zählen in der
  gemeinsamen Prüfung auch für Y.
- **Weg C, Wiederaufnahme nach `QUARANTINED`:** Die Aufträge zu den Änderungen von U und V sind gescheitert. Werden sie
  vor der ersten Berechnung mit der neuen Regel wiederaufgenommen, wird der Wert geschrieben, danach bleibt er
  unbestimmt.

**Herkunft:** Findings F-2, F-5, F-7 und F-9 im
[Report zu ADR-0165](../../../reviews/2026-12-23-adr-0165-urheber-aktivierung-review.md);
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) nennt den Mangel als offene Grenze. Der
Report ist der Eingang für den Architect. Die Abläufe sind aus dem Text der Spezifikation hergeleitet, keiner ist
ausgeführt.
[slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md)
schließt die Lücke zum Vorteil einer allein aktivierenden Person und lässt diesen Mangel offen.

**Beginn beim Architect.** Vor dem Bau steht eine eigene ADR mit dem Wortlaut der Spezifikation. Zwei Lösungen sind mit
Grund verworfen und brauchen für eine Wiederaufnahme neue Gründe:

- **Warten** (die neue Regel rechnet erst, wenn die früheren Änderungen mit der alten Regel verarbeitet sind): Ein
  Auftrag, der seine Grenze überschreitet und ohne Höchstzahl wiederholt wird, hielte die neue Regel auf, auch einen
  Entzug. Weg B und Weg C blieben offen.
- **„Zählt nie“** (Urheber früherer Änderungen zählen für eine neue Regel nicht): Zwei Personen, die zusammen schon nach
  der alten Regel einen Vorteil hätten, entgingen der Prüfung, wenn vorher irgendeine Änderung der Regel aktiviert wird.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Urheber der Aktivierung bei der ersten Berechnung — sie trägt
  [slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md); dieser Slice setzt darauf auf.
- Keine Änderung des Lastenhefts — entscheidet sich der Architect für eine Ausnahme, etwa bei Weg C, ist das eine eigene
  Änderung mit Freigabe durch den Operator.
- Keine Zeitabhängigkeit bei Prozessen, die auf einen berechneten Wert reagieren, und bei ungeprüften Änderungen —
  `SPEC-402` Nr. 9 i) nennt sie als zulässig.
- Keine zwei gewöhnlichen Änderungen ohne Aktivierung — dort bleiben beide Personen auslösend (`POL-E2E-037`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Befund:** Zu jedem Weg A bis C gibt es einen Test, der beide Reihenfolgen auf dem Ausgangsstand fährt. §7 nennt
      je Weg Commit und Ergebnis, bestätigt oder widerlegt, vor der ersten Änderung am Hauptcode.
- [ ] **Gleiches Ergebnis:** Wege A bis C ergeben in jeder Reihenfolge denselben Wert, dieselbe Urhebermenge und
      denselben Vermerk, nach dem Wortlaut der ADR.
- [ ] **Keine Lockerung, kein Aufhalten:** Ein Vorteil, der vorher abgewiesen wurde, wird weiter abgewiesen, und ein
      Entzug durch eine neue Regel wartet auf keinen fremden Auftrag.

Ein Fall zu Weg A läuft auch in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Ändert der Diff Start oder Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (`RecalculationRightCheck.kt`, `RecalculationRunner.kt`) | update | Auswahl der zählenden Urheber nach der ADR; der Planner prüft die Liste nach deren Annahme |
| `blf/testing/blf-testing/src/test/`, `referenzanwendung/src/durchstich/` | neu, update | Zellen Z1 bis Z6 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Zellen halten Aufbau und Zusage fest. Welcher Wert richtig ist, wo heute zwei herauskommen, legt die ADR fest; der
Planner trägt ihn mit der Satztabelle vor `next` → `in-progress` ein.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| Z1 | Weg A: Änderungen von U und V vor der Aktivierung verarbeitet; beide offen; nur eine offen | dreimal dasselbe Ergebnis | Urheber allein aus den noch offenen Einträgen | Unit, dazu E2E |
| Z2 | Weg B: Auftrag der Änderung zuerst; Auftrag der Aktivierung zuerst | Y in beiden gleich, W in beiden gleich | gemeinsame Urhebermenge für alle Attribute des Auftrags | Unit |
| Z3 | Weg C: Wiederaufnahme vor und nach der ersten Berechnung mit der neuen Regel | nach der letzten Verarbeitung dasselbe Ergebnis | Vermerk bleibt nach der Wiederaufnahme unverändert stehen | Unit |
| Z4 | U und V hätten zusammen schon nach der alten Regel einen Vorteil; danach wird eine andere Änderung der Regel aktiviert | Vorteil in jeder Reihenfolge abgewiesen | Urheber früherer Änderungen zählen nie | Unit |
| Z5 | neue Regel entzieht U ein Recht; ein früherer Auftrag an einem anderen Objekt überschreitet dauerhaft seine Grenze | Entzug wirkt mit dem Auftrag der Aktivierung | neue Regel wartet auf frühere Aufträge | Unit |
| Z6 | wie Z1, die Regel hat nur eine Person mit Identität unterschrieben und gibt ihr ein Recht | in jeder Reihenfolge abgewiesen, wie nach slice-621 | Ausnahme ohne zwei Personen angewendet | Unit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die ADR ist angenommen, sie deckt Weg A, B und C ab, und ihr Wortlaut steht auf `main`
in der Spezifikation. Verlangt sie eine Änderung des Lastenhefts, ist auch die freigegeben und auf `main`.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) liegt in `done/`, und kein Slice in
`in-progress/` nennt in §3 `RecalculationRightCheck.kt` oder `RecalculationRunner.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die ADR verlangt ein neues gespeichertes Feld; der Speicherteil geht dann in einen
  eigenen Slice voraus.
- `in-progress` → `open` (blockiert): Ein vierter Weg tritt auf, zu dem die ADR nichts sagt; er geht an den Architect.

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

**Fragen an den Architect:**

1. Welches der beiden heutigen Ergebnisse gilt in Weg A, B und C, und woran erkennt die Berechnung es ohne Warten?
2. Weg C: Soll die gescheiterte Verarbeitung im Lastenheft ausgenommen werden? Das entscheidet der Operator (F-7).

Risiken:

- Weitere Wege derselben Art sind nicht bekannt; das Review hat sie nacheinander gefunden. Die ADR braucht deshalb eine
  Regel für jede Reihenfolge, nicht drei Einzelfälle. — **Ausgang:** bei der Closure.
- Eine Lösung, die Einträge weglässt, lockert die Prüfung; Z4 hält das. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dessen
Tests, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle S1),
`BEO-ALL/urheberregeln-oeffnen-ketten` (Fragen in §6).

Alle berührten Sub-Areas GF.
