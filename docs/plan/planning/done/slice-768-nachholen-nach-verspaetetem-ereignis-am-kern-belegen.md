# Slice slice-768: Nachholen nach verspätetem Ereignis am Kern belegen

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
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-042`) · `SPEC-083` · `SPEC-084` · `SPEC-402` Nr. 3 c) · `SPEC-386` Nr. 8 e)
— gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-768)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `E2E-042` läuft am Kern mit dem Broker-Double, und Schema und Fixture dazu liegen unter `tests/e2e/`. Den
verteilten Lauf mit demselben Fixture trägt
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-073-plan-review.md)): Teil aus
[slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
  Dort war ein Fixture ohne Lauf verlangt; hier
führt ein Fall es aus.

**Stand:** `CatchupScenarioDurchstichTest` führt `tests/e2e/E2E-042.json` aus. Die vollständige Folge steht vor der
Aufteilung in Wertänderung und Relationsentzug mit und ohne Outbox-Zeile fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein gemeinsamer Runner nach `SPEC-084` und kein verteilter Lauf —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine übrigen Szenarien als Fixture — sie laufen in ihren Slices als Fall; erst der Runner aus
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) braucht sie.
- Kein Recht über eine Rolle — `SPEC-083` lässt keine IAM-Fachobjekte voraussetzen. Die Komposition des Falls
  registriert `role`, weil erst damit die ausgelieferte Policy gebunden ist; das Fixture nennt den Typ nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Fall:** Ein Fall in `make e2e-embedded` führt mit gebundenem Broker, aktivem Modell und einem Prozess auf
      `ObjectChanged.v2` beide Ausgangszustände aus: Outbox-Zeile vorhanden und vorher entfernt. Er belegt je Ursache
      genau eine Aufgabe, den neuen Wert, den Wegfall des Rechts, `CAUSES_MISSING` für die späten Ereignisse ohne
      Prozessinstanz aus ihnen.
- [x] **Fixture:** `tests/e2e/` führt Schema und Fixture E2E-042 nach `SPEC-083`. Ein Fall in `make test` prüft das
      Fixture gegen das Schema, und der Fall oben liest Schritte und Orakel aus dem Fixture. Typen stammen aus der
      Beispieldomäne; das Recht hängt an `call.permissions` und einer Bedingung über das berechnete Attribut, nicht an
      einer Rolle.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
      Der Fall trägt `@spec SPEC-085 E2E-042, Teil am Kern mit Broker-Double; Lauf distributed: slice-512`.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `tests/e2e/` | neu | `scenario.schema.json` und Fixture `E2E-042` |
| `MutationRightsFixture.kt`, `MutationRightsModel.kt` | update | Testuhr, Broker und Lesebedingung am berechneten Wert |
| `CatchupScenarioDurchstichTest.kt`, `CatchupScenario.kt`, `CatchupScenarioTest.kt` | neu | Schritte, Orakel und Strukturprüfung |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | Fall, der Schritte und Orakel aus dem Fixture liest; `RecalculationCatchupDurchstichTest.kt` als Vorbild |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | Prüfung des Fixtures auf `JsonReader`, ohne neue Abhängigkeit; Abgleich mit dem Schema |
| Build-Konfiguration der Referenzanwendung | update | `tests/e2e/` als Eingang beider Läufe, damit eine Änderung daran den Stempel ungültig macht |
| `tools/repo/architecture-referenzanwendung.gradle.kts` | update | Ressourcenquelle in Sollform |
| `tools/repo/architecture/beispiele/baum/referenzanwendung/build.gradle.kts` | update | Gegenprobe B41 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| N-0 | vor jeder Änderung, Uhr am Anfang | dieselbe Anfrage, die danach verweigert wird, gelingt über den Driving Port | E2E | Modell erlaubt nie |
| N-1 | Eingabewert eines berechneten Attributs geändert, an dem eine Bedingung des Modells hängt; Uhr über `sentAt` plus Frist; Outbox-Zeile vorhanden | je Ursache genau eine Aufgabe, neuer Wert, das Recht entfällt; die Anfrage aus N-0 ist nach der Neuberechnung `ACCESS_DENIED`, vorher noch nicht | E2E (`make e2e-embedded`, Broker-Double) | Aufgabe allein aus der Nachricht; Aufgabe doppelt; Recht unabhängig vom berechneten Wert |
| N-2 | wie N-1, die Zeile ist vorher entfernt | wie N-1 | E2E | Nachholen liest die Outbox statt der offenen Einträge |
| N-3 | wie N-1 und N-2, statt des Werts entfällt eine Relation, die eine Regel liest | wie N-1 | E2E | offener Eintrag der Relation fehlt |
| N-4 | danach startet der Consumer; er erhält die späten Ereignisse und das Ereignis des Zurückschreibens | jedes späte: `CAUSES_MISSING`, quittiert, keine Instanz mit seiner `eventId` als `triggerEventId`, keine zweite Aufgabe; das des Zurückschreibens beginnt genau eine Instanz | E2E | Frist nicht geprüft; jedes Ereignis abgewiesen |
| N-5 | Gegenprobe: dasselbe Ereignis innerhalb der Frist | der Prozess beginnt genau einmal | E2E | jedes Ereignis abgewiesen |
| N-6 | Fixture mit fehlendem Pflichtfeld, mit `notApplicable` ohne Begründung, mit unbekanntem Feld, mit unbekannter Aktion; das gültige | je abgewiesen; angenommen | Unit | Schema prüft das Feld nicht |
| N-7 | je Feld aus `expected` ein geänderter Erwartungswert: `objectState`, `decisionTrace`, `processState`, `audit`, `outbox`, `snapshotVersion` | der Fall wird je Feld rot; `externalEffects` ist `notApplicable` mit Begründung | E2E, als Mutation | Fall liest das Feld nicht |
| N-8 | Befehle vor der Pause, doppelte Wiederaufnahme | beide vor dem Lauf abgewiesen | Unit | Reihenfolge oder Anzahl entfällt |

Der Prozess beobachtet den Objekttyp des geänderten Werts. Für das entfernte Relationsereignis (N-3) gilt aus N-4 allein
`CAUSES_MISSING` ohne zweite Aufgabe, weil kein Prozess darauf wartet.

**Format des Fixtures:** Ein Schritt trägt entweder `command` mit Port, Operation und Eingabe oder `fault` mit genau
einer Aktion aus: `ADVANCE_CLOCK { duration }`, `PAUSE_CONSUMER { role }`, `RESUME_CONSUMER { role }`,
`PURGE_OUTBOX { sentUntil }`, `RUN_WORK { work }`. Eine andere Aktion weist die Prüfung ab. `RUN_WORK` führt fällige
Arbeit einmal aus
und ersetzt keine Wartezeit; wer asynchron wartet, pollt nach `SPEC-087`.

Das Schema heißt `scenario.schema.json`. Die Prüfung in `make test` ist eigener Code auf `JsonReader`, ohne neue
Abhängigkeit: Pflichtfelder, bekannte Felder, Aktionen, Grund bei `notApplicable`. Ein Fall hält Schema und Prüfung
gleich: Er liest Pflichtfelder und Aktionen aus dem Schema und vergleicht sie mit denen der Prüfung.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-042`, Auslöser: Wert, Relation, mit und ohne Zeile | N-1 bis N-3 |
| `E2E-042`, Erwartung: genau einmal, neuer Wert, Recht entfällt | N-0 bis N-3 |
| `E2E-042`, Erwartung: verspätetes Ereignis | N-4, N-5 |
| `E2E-042`, Lauf `distributed` | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `SPEC-083`: Felder, `notApplicable`, Ablage, keine IAM-Fachobjekte; jedes Feld aus `expected` | N-6, N-7; Review des Fixtures |
| `SPEC-084`: ein Runner für jede Komposition | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Fall / Fixture | N-0 bis N-5 / N-6, N-7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
  [slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md)
  liegt in
`done/`; er führt das Berechtigungsmodell ein und stellt die Fixtures um. Das
[Planreview](../../../reviews/2026-12-25-slice-768-plan-review.md) ist bestanden und eingearbeitet. Der Nutzer hat den
Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-073.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt und bevor
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) das Fixture übernimmt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Schema und Fixture gehen dem Fall als eigener Slice voraus.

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

- Das Schema entsteht an einem Szenario; der Runner aus slice-512 kann Felder brauchen, die hier fehlen. — **Ausgang:**
  weiter offen. [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
  §2 übernimmt das Format für den verteilten Lauf und ergänzt Schema und Prüfung gemeinsam, falls ein weiteres
  Szenario zusätzliche Felder braucht.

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

**2026-12-28** · Bei einer Wertänderung und beim Entfernen einer Relation holt der Kern die Berechnung je Ursache
genau einmal nach. Mit und ohne Outbox-Zeile entfällt dadurch das Leserecht. Die verspäteten Ereignisse starten
keinen Prozess. Der rechtzeitige Auslöser startet genau eine Instanz. Das Fixture und sein Schema liegen unter
`tests/e2e/`. Den verteilten Lauf und den Abgleich beider Kompositionen übernimmt
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

**Prüfung.** Der [Erstbericht](../../../reviews/2026-12-28-slice-768.md) nennt F-1.
Die [Nachschau](../../../reviews/2026-12-28-slice-768-nachschau.md) bestätigt die Korrektur.
Die [Verifikation](../../../reviews/2026-12-28-slice-768-verifikation.md) belegt die Gegenproben und die Stempel.
Die [Validierung](../../../reviews/2026-12-28-slice-768-validierung.md) bestätigt den Entzug am Kern.
Die persönliche Betreiberabnahme steht aus.

**Läufe.** Beide Abschlussläufe liefen nacheinander auf dem Lieferstand. Der Rechner hat 20 logische CPUs und
31 GiB RAM. Die Reserve beträgt zwei CPUs und 2 GiB. Jeder Lauf erhielt 300 % CPU, 3 GiB RAM, keinen Swap und
3600 Sekunden. PostgreSQL hat 200 % und 1 GiB, jedes der vier möglichen Archive 100 % und 512 MiB,
Keycloak zusätzlich 200 % und 1,5 GiB.

| Ziel | Commit | Exit | Laufzeit |
|---|---|---:|---|
| `make stempel-check` laut Verifikation | `67d3e20d1` | 0 | alle Integrations- und Generatoreinheiten gültig |
| `make e2e-embedded` | `557a5aba2` | 0 | 20:27:55 bis 20:49:44, 1309 s, 370 Fälle |
| `make keycloak-e2e-embedded` | `557a5aba2` | 0 | 20:50:10 bis 20:53:13, 183 s, 15 Fälle |
| `make gates` auf `main` | `557a5aba2` | 0 | alle Stempel gültig |

Zeitweise liefen neben dem ersten Lauf einzelne Embedded-Proben von 737 und 644, jeweils im eigenen Arbeitsbaum
mit 300 % und 3 GiB. Weitere Prüfungen umfassten Tests und Gates aus 635. Beim gemeinsamen Start von 737 und
den Gates von 635 um 20:35 Uhr überschritt die Summe der Profile das CPU-Budget von 18 CPUs. Die Koordination
begrenzte den Gate-Lauf auf 50 %. Der Keycloak-Lauf war der einzige E2E-Lauf im zweiten Zeitfenster.
Gleichzeitig lief `make test` von 635 mit 300 % und 4 GiB.

**Steering-Loop-Eintrag.** Vor dem Aufteilen eines Szenarios in Varianten die vollständige Schrittfolge prüfen.
Eine Gegenprobe verschiebt die Eingaben vor die Pause, eine zweite wiederholt den letzten Schritt.
Beide verändern den Ablauf bei gleicher Menge von Aktionsarten.

**Register.**
[Schrittfolge durch getrennte Filter verloren](../observations/BEO-ALL/schrittfolge-durch-getrennte-filter-verloren/evidence/slice-768.md).
Die Wellen-Closure prüft die drei Paarungen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Tests der Referenzanwendung
und legt `tests/e2e/` an.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
