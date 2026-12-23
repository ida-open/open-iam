# Slice slice-621: Urheber zwischen Aktivierung und Neuberechnung zählen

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
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-004` h) und j) (Vorrang beim Rückschreiben) · `SPEC-386` Nr. 8 b) und e), Nr. 9 a) ·
`SPEC-402` Nr. 2 (Zeile `ACTIVATION`) und Nr. 9 b) und g) ·
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation)
Nr. 4 — gelesen, nicht geändert.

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

**Stand 2026-12-23, vor dem Start neu zu fassen:** Der Architect hat die Fragen in §6 beantwortet. Lücke 1 ist keine.
Falsch ist die umgekehrte Reihenfolge: Dort zählt U zu Unrecht (Zelle E2). Lücke 2 bleibt. Der Wortlaut der
Spezifikation kommt mit einem gemeinsamen Entwurf samt kleiner ADR. Danach werden Ziel und Zellen dieses Plans neu
gefasst; bis dahin gelten sie nicht. Der Slice startet nach slice-618.

**Neuer Umfang:** Er folgt der verkleinerten ADR Nr. 0165 (Zweig `spec-vermerk`, `b0db466b3`, noch nicht angenommen):
Die Urheber der Aktivierung zählen bei der ersten Berechnung mit der Regel, gleich aus welchem Auftrag. Der Nachweis ist
`POL-E2E-062` (a) bis (j). Dieser Plan wird nach der Annahme neu gefasst. Dass das Ergebnis bei früheren geprüften
Änderungen vom Zeitpunkt abhängt, trägt
[slice-624](slice-624-ergebnis-nach-einer-aktivierung-unabhaengig-vom-zeitpunkt.md).

**Ziel:** Wird ein Regelpaket aktiviert, während Änderungen an Eingaben noch auf ihre Neuberechnung warten, zählt bei
der ersten Berechnung mit dem neuen Stand jede Person, die dazu beigetragen hat: wer die Eingabe geändert und wer
die Regel aktiviert hat. Das Ergebnis hängt nicht davon ab, welcher Auftrag zuerst läuft.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`): Eine Person verschafft sich ein Recht, weil die Berechnung, die es
begründet, sie nicht als Urheberin kennt.

- **Lücke 1, Urheber der Eingabe:** U ändert E1. Bevor der Auftrag läuft, ersetzt ein neuer Stand das Attribut X durch
  Y, das ebenfalls E1 liest. Us Auftrag läuft zuerst: Nach dem Vorrang aus `SPEC-004` j) lässt er X aus, wird
  `COMPLETED`, und der offene Eintrag entfällt. Der Auftrag aus der Aktivierung trägt allein die Urheber der
  Aktivierung. Y wird ohne U geprüft.
- **Lücke 2, Urheber der Aktivierung:** A aktiviert einen Stand, dessen Regel ihm nützt. Bevor der Auftrag aus der
  Aktivierung läuft, ändert V eine Eingabe. Dieser Auftrag rechnet schon mit dem neuen Stand, seine Prüfung kennt A
  nicht. Danach ergibt der Auftrag aus der Aktivierung denselben Wert und prüft nichts mehr. A gewinnt, wenn er als
  Urheber zählt, also wenn nicht zwei verschiedene Personen mit Identität unterschrieben haben.

**Herkunft:** Vom Architect am 2026-12-23 auf `cccec450f` am Code gelesen, nicht ausgeführt:
`RecalculationRunner.completeHeld` → `finish` → `completeJob`; `RuleActivationWork.materialize` gibt dem Auftrag
`activation.causes`; `RecalculationRightCheck.check` vereinigt die Urheber des Auftrags, der offenen Einträge und der
Vermerke. Beim Anlegen dieses Plans nachgelesen, mit einer Ergänzung: Lücke 1 braucht kein ausgelassenes Ergebnis. Der
Eintrag entfällt auch, wenn X bleibt und Y hinzukommt, wenn Y in einem anderen Paket liegt oder wenn X eine neue Regel
erhält (Zellen E3 bis E5). Es gibt noch kein Release; keine Installation ist betroffen.

**Erst belegen, dann bauen:** Der erste Schritt ist je Lücke ein Test, der den Ablauf bestätigt oder widerlegt. Ist er
widerlegt, bleibt der Test als Beleg, und die Lücke endet mit einem Eintrag in §7 statt mit einem Umbau.

**Verhältnis zu anderen Slices:** Kein Slice trug die beiden Lücken.

- [slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) prüft
  Berechnungen mit unbekannten Urhebern. Er ändert, wie die Prüfung vorhandene Urheber behandelt; hier fehlt ein
  bekannter Urheber in der Menge. Beide ändern dieselben Klassen, dieser Slice folgt ihm.
- [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) setzt `rewritten` an Vermerken. Ein
  Vermerk entsteht erst nach einer Abweisung; in beiden Lücken unterbleibt sie. Fachlich unabhängig, aber beide berühren
  den Vermerk und seine Eingaben; dieser Slice startet nach ihm.
- [slice-457](slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md) belegt den Vorrang nach
  `SPEC-004` j) in den Kompositionen und verlangt, dass ein Auftrag mit ausgelassenen Ergebnissen aus den offenen
  Einträgen verschwindet. Ändert die Antwort auf Frage 1 das, ist sein dritter Liefer-Punkt nachzuziehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung des Vorrangs selbst — welcher Stand ein Attribut schreibt, bleibt nach `SPEC-004` j).
- Keine Ausnahme für Aktivierungen zweier Personen (`onlyBy`) —
  [slice-356](slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md) bindet sie an
  die Personenbedingung; hier wird allein belegt, dass die Einträge der Aktivierung ankommen.
- Kein Vermerk des Verwerfens —
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md).
- Kein Umfang der Urheber am Ereignis des Zurückschreibens —
  [slice-619](slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md).
- Keine Prüfung der Aktivierung selbst — die Prüfung liegt nach `SPEC-386` Nr. 4 f) bei der Berechnung.
- Keine Änderung der Spezifikation — die Fragen in §6 beantwortet der Architect.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Befund:** Zu jeder Lücke gibt es einen Test, der auf dem Ausgangsstand gelaufen ist. §7 nennt je Lücke Commit
      und Ergebnis, bestätigt oder widerlegt, vor der ersten Änderung am Hauptcode.
- [ ] **Urheber der Eingabe:** Wer eine Eingabe geändert hat, deren Neuberechnung bei der Aktivierung noch aussteht,
      zählt bei der ersten Berechnung jedes Attributs des neuen Stands, das diese Eingabe liest, unabhängig von der
      Reihenfolge der Aufträge.
- [ ] **Urheber der Aktivierung:** Bis der Auftrag aus der Aktivierung für ein Objekt abgeschlossen ist, zählen ihre
      Urheber bei jeder Berechnung dieses Objekts mit dem neuen Stand, danach nicht mehr.

Der zweite und der dritte Punkt gelten nach der Antwort des Architects auf die Fragen in §6. Ein Fall je Lücke läuft
auch in `make e2e-embedded`.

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
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RecalculationAuthorsTest.kt`, `RuleActivationWorkTest.kt`, `RecalculationWorkFixture.kt` | update | Schritt 1: Zellen E1 und A1 über Mutation, Aktivierung und beide Worker; danach die übrigen Zellen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt` | update (nach Antwort 1) | Abschluss eines Auftrags und Ende des offenen Eintrags |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRightCheck.kt` | update (nach Antwort 2) | Urheber noch nicht abgeschlossener Aktivierungen in die Prüfung aufnehmen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RuleActivationWork.kt` | update (nach Antwort 1) | Urheber, die der Auftrag aus der Aktivierung führt |
| `blf-api` `RecalculationStore`, `MemoryPersistence` im Testkit, `blf-persistence-postgresql`, Vertragsfälle | update (bedingt) | allein wenn die Antwort eine neue Lesung oder ein neues Feld verlangt |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRightCheckTest.kt` | update | Menge der geprüften Urheber |
| `referenzanwendung/src/durchstich/` | update | Zellen D1 und D2 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). „Abgewiesen“ heißt:
Das Attribut ist `UndeterminedValue` mit Vermerk, `OWN_ADVANTAGE_REJECTED` ist auditiert. In jeder Zelle gibt der neue
Wert der genannten Person ein Recht. E1 und A1 sind Schritt 1.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| E1 | U ändert E1; neuer Stand ersetzt X durch Y, das E1 liest; Us Auftrag läuft zuerst | Y abgewiesen für U | Urheber entfallen mit dem Auftrag | U |
| E2 | wie E1, der Auftrag aus der Aktivierung läuft zuerst | wie E1 | offene Einträge nicht gelesen | U |
| E3 | wie E1, X bleibt und Y kommt hinzu: Us Auftrag schreibt X, lässt nichts aus | wie E1 | Urheber bleiben nur bei ausgelassenem Ergebnis | U |
| E4 | wie E1, Y liegt in einem anderen Paket | wie E1 | allein das Paket des Auftrags | U |
| E5 | X behält den Namen und erhält eine neue Regel; Us Auftrag rechnete mit der alten | X nach der neuen Regel abgewiesen für U | Attribut gilt als schon geprüft | U |
| E6 | Relation statt Attribut; Eingabe an einem Objekt am Ende eines Pfads; Änderung ohne Ereignis | wie E1 | je Art des offenen Eintrags eine Auslassung | U |
| E7 | zwei Aktivierungen nacheinander, bevor ein Auftrag aus einer Aktivierung läuft | U zählt auch beim letzten Stand | Urheber entfallen nach der ersten Aktivierung | U |
| E8 | Gegenproben: unbeteiligte W statt U; Y liest E1 nicht; Us Auftrag vor der Aktivierung abgeschlossen | Wert wird geschrieben | jeder frühere Urheber zählt | U |
| A1 | A zählt als Urheber der Aktivierung; V ändert danach eine Eingabe; Vs Auftrag läuft zuerst | Y abgewiesen für A | Urheber der Aktivierung nicht vereinigt | U |
| A2 | wie A1, der Auftrag aus der Aktivierung läuft zuerst; er ist noch gar nicht angelegt; er steht in `QUARANTINED` | wie A1 | allein angelegte bzw. allein laufende Aufträge zählen | U |
| A3 | A als Aktivierender, als Ersteller, als Freigebender; über einen zweiten Principal derselben Person | wie A1 | allein der Aktivierende; Principal statt Person | U |
| A4 | zwei verschiedene Personen mit Identität haben unterschrieben | Wert wird geschrieben, sobald der Aktivierungsstand `onlyBy` führt; sonst abgewiesen | `onlyBy` geht beim Vereinigen verloren | U |
| A5 | Objekt nach der Aktivierung angelegt, vor und hinter dem Lesezeiger des Workers | wie A1, solange der Typauftrag offen ist | allein Objekte mit angelegtem Auftrag | U |
| A6 | Gegenproben: Auftrag aus der Aktivierung für das Objekt abgeschlossen; anderer Typ; anderes Paket; anderer Mandant | A zählt nicht, Wert wird geschrieben | Urheber der Aktivierung zählen dauerhaft oder zu weit | U |
| S1 | Aktivierung wird zwischen Vorbereitung und Abschluss einer Berechnung festgeschrieben; zwei Worker zugleich | kein Urheber fehlt, Konflikt führt zu neuer Vorbereitung | Lesung vor der Sperre | U, I |
| D1 | E1 über Command, Aktivierung und Worker gegen PostgreSQL, mit erzwungener Reihenfolge | wie E1 | wie E1 | D |
| D2 | A1 ebenso | wie A1 | wie A1 | D |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, aus dem dann geltenden Wortlaut.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) und
[slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) liegen in `done/`, Ziel und Zellen sind
nach den Antworten des Architects neu gefasst (Hinweis in §1), die Antworten stehen auf `main` in `SPEC-386` Nr. 8
bzw. `SPEC-004` j), und kein Slice in
`in-progress/` nennt in §3 `RecalculationRunner.kt` oder `RecalculationRightCheck.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-457](slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md) beginnt; dessen dritter
Liefer-Punkt hält das Ende der offenen Einträge fest.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Beide Lücken verlangen je eine eigene Änderung am Port `RecalculationStore`; dann
  geht Lücke 2 in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Schritt 1 zeigt einen anderen Ablauf, als die Antworten des Architects
  voraussetzen. Bestätigt er einen Ablauf nicht, ist das kein Grund zur Rückführung, sondern der Beleg.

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

**Fragen an den Architect, vor dem Start zu beantworten:**

1. Der Code folgt bei Lücke 1 dem Wortlaut: `SPEC-004` j) entfernt den Auftrag auch dann aus den offenen Einträgen, wenn
   alle Ergebnisse ausgelassen wurden, und `SPEC-386` Nr. 8 b) zählt allein offene Einträge. Wie lange zählt U, und wer
   trägt die Urheber bis zur ersten Berechnung mit dem neuen Stand? Gilt das auch ohne ausgelassenes Ergebnis (E3 bis
   E5)?
2. Zählen die Urheber einer Aktivierung bei jeder Berechnung mit dem neuen Stand, solange der Auftrag aus der
   Aktivierung für das Objekt aussteht? `SPEC-386` Nr. 8 b) nennt sie dort nicht.
3. Endet das Zählen in Frage 2 auch, wenn dieser Auftrag verworfen wird?

Risiken:

- Schritt 1 widerlegt eine der Lücken — **Ausgang:** bei der Closure.
- Nach einer Aktivierung zählen mehr Personen, und mehr Werte bleiben bis zur Bestätigung unbestimmt — **Ausgang:** bei
  der Closure.
- Die Prüfung liest zusätzlich offene Aktivierungen; das kostet je Berechnung eine Lesung unter der Sperre —
  **Ausgang:** bei der Closure.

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
