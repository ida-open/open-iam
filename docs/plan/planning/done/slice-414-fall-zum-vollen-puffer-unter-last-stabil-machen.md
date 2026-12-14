# Slice slice-414: Fall zum vollen Puffer unter Last stabil machen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** keine. Geprüft bei der Closure am 2026-12-14: [wave-011-testabdeckung](../wave-011-testabdeckung.md)
misst die Abdeckung der Festlegungen und die Zeilenabdeckung, [wave-004-kern](../wave-004-kern.md) führt Kern und
Spezifikationsentscheidungen, die Closure von [wave-012-teststufen](../done/wave-012-teststufen-results.md) führte
diesen Slice wellenlos; die Stabilisierung eines Falls dient keiner von ihnen, und es entsteht keine Welle dafür.

**Bezug:** [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** keine; der Gegenstand ist der Aufbau eines Falls.

**Verantwortlich:** Claude (Zweig `slice-414`).

**Autor:** Claude (Planner, aus der Closure von
[slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md) §7). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Fall `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer des Testdoubles mehr“
wird unter Last nicht mehr rot, ohne seine Aussage zu verlieren: Nach dem Fall `OBS-CT-03` hält
`MemoryObservability` mit `BLOCKS_WHEN_FULL` keinen Aufrufer mehr.

Der Fall war zweimal unter Gate-Last rot und im nächsten Lauf auf demselben Stand grün
(`BEO-ALL/flackernder-fall-unter-last`, Belege slice-401 und slice-361). Im zweiten Fund hielt der dritte von vier
Aufbauten nach dem Warten von `RELEASE` (5 s Wandzeit) noch einen Aufrufer (`[0, 0, 1, 0]`). Das Warten auf die Freigabe
und die Schranke von `ManualContractClock` messen Wandzeit, und die Arbeit der gestarteten Fäden zählt in sie hinein
(Review von slice-401 F-4). Eine größere Schranke vergrößert nur den Abstand zur Last.

Zuerst klärt ein Durchgang die Ursache: Gibt `close` den Aufrufer erst verzögert frei, oder kommt der wartende Faden
unter Last nicht rechtzeitig zum Zug? Danach folgt der Fall einem Warten, das an ein Ereignis gebunden ist (Freigabe
gemeldet, Faden beendet), nicht an eine Wandzeit.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) oder an `ManualContractClock` über diesen
  Fall hinaus — braucht die Lösung das, gehört sie in eine Folge-ADR und einen eigenen Slice.
- Keine anderen Fälle mit Fäden im Testdouble (`BEO-ALL/testdouble-beendet-seine-faeden-nicht`) — sie sind ohne Fund
  unter Last; ein zweiter Fund hier wird dort Beleg, nicht Umfang.
- Kein Anheben von `RELEASE` als Lösung — das verschiebt die Grenze, nicht die Kopplung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Ursache des Funds `[0, 0, 1, 0]` ist in §3 benannt und mit einem Lauf unter künstlicher Last belegt.
- [x] Der Fall wartet auf ein Ereignis statt auf eine Wandzeit; eine Mutation, die `close` einen Aufrufer weiter halten
      lässt, macht ihn rot; zehn Läufe des Test-Tasks unter Last sind grün.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/` (`EngineContractsTest`) | update | Warten des Falls; neuer Fall zum Zählen |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryObservability`) | update | `blocked()` zählt Haltende |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

### Ist-Zustand am Start

- Kopf `4e89a068e`; `:blf-testing:test --tests '*EngineContractsTest*'` ist ohne zusätzliche Last grün.
- `MemoryObservability.offer` zählt `waiting` hoch, bevor es prüft, ob der Puffer voll ist, und senkt es nach dem
  Prüfen; `blocked()` liefert diesen Zähler. Jeder Aufruf von `offer` zählt damit für die Dauer seines Durchlaufs,
  gleich ob er hält. Nach `close` setzt der Faden von `OBS-CT-03` (`Background`, gestartet über die Uhr) seine
  Schleife fort (`2 * CAPACITY + 1` Durchläufe je fünf Signale), und jeder dieser Durchläufe zählt kurz eins.
- Der Fall liest `blocked()` zweimal: in der Bedingung von `awaitUntil` und danach für die Zusicherung.

### Ursache

Das zweite Lesen trifft einen Durchlauf des Fadens, der nach `close` weiterläuft; er hält nichts, zählt aber eins.
Das Freigeben durch `close` ist nicht die Ursache: Ein Aufrufer, der beim Lesen noch hält, wird von `awaitUntil`
abgewartet. Je länger der Faden unter Last für den Rest seiner Schleife braucht, desto wahrscheinlicher trifft das
Lesen einen Durchlauf.

Beleg: Eine Sonde in einer Wegwerfkopie (`open-iam-s414-mut`, nicht committet) fährt den Aufbau des Falls
200-mal und liest je Aufbau nach `run`: die Bedingung, das Ergebnis von `awaitUntil` und `blocked()` erneut, daneben
einen Zähler, der allein Aufrufer zählt, die vor `close` hielten. Die Sonde sitzt in der Wegwerfkopie, weil sie
`MemoryObservability` um diesen Zähler erweitert.

| Lauf | Aufbauten | `awaitUntil` falsch | `blocked() != 0` nach wahrer Bedingung | davon gehalten vor `close` |
|---|---|---|---|---|
| ohne zusätzliche Last, Rechner belegt durch ein fremdes `make gates` | 800 | 0 | 4 | nicht erhoben |
| 8 Busy-Schleifen (`CPUQuota=800%`) | 800 | 0 | 2 | 0 |

In beiden Läufen steht `blocked() != 0` nach der Freigabe nur bei Durchläufen, die nichts hielten; eine falsche
Bedingung (der Fund `[0, 0, 1, 0]` durch Ablauf von `RELEASE`) kam in 1600 Aufbauten nicht vor.

### Weg

- `MemoryObservability` zählt einen Aufrufer erst, wenn er hält, und nach `close` keinen mehr: Anmeldung und
  `close` laufen unter derselben Sperre, `close` setzt die Marke unter ihr. Ein Aufrufer, der die Marke gesetzt
  findet, wartet nicht und zählt nicht; wird der Zähler 0, bleibt er 0. Das Freigeben meldet der Aufrufer der Uhr
  (`changed`). Der neue Fall beobachtet diese Meldung aus dem Faden des Aufrufers; der Hauptfall hängt nicht an ihr,
  weil auch das Ende des gestarteten Fadens der Manual-Uhr eine Änderung meldet.
- Der Fall wartet über `awaitUntil(RELEASE)` auf `blocked() == 0`, hält das Ergebnis fest (`true`) und liest
  danach noch einmal; beides ist nach `close` stabil. `RELEASE` bleibt, was es ist (Zeit der Uhr des Falls, kein
  Wandzeit-Wert der Zusage).
- Ein neuer Fall hält die Eigenschaft des Doubles: nach `close` hält ein voller Puffer keinen Aufrufer, auch nicht für
  die Dauer eines Durchlaufs (`blocked()` ist beim Warten des Durchlaufs 0, und er wartet nicht). Er zählt auch die
  Meldungen `changed`, die der freigegebene Aufrufer aus seinem Faden gibt (genau eine).

### Mutationen und Läufe unter Last

Mutationen in einer Wegwerfkopie des committeten Stands, Lauf `:blf-testing:test --tests '*EngineContractsTest*'`
und `*EngineContractViolationTest*` (113 Fälle, vorher und nachher ohne Fehler):

| Nr. | Mutation in `MemoryObservability` | rot |
|---|---|---|
| M1 | `close` setzt `closed` nicht (ein Aufrufer bleibt gehalten) | Hauptfall, neuer Fall |
| M2 | `release` zählt nicht herunter | Hauptfall, neuer Fall |
| M3 | `hold` zählt auch nach `close` und wartet (Zählung der Basis) | allein der neue Fall |
| M4 | `hold` zählt nach `close`, gibt nicht frei | Hauptfall, neuer Fall |
| M5 | `release` ruft `clock.changed()` nicht | allein der neue Fall (Meldung des Aufrufers) |
| M6 | `close` ruft `clock.changed()` nicht | allein der neue Fall (Meldung aus dem Faden des Falls) |

Der Hauptfall trägt keine der beiden Meldungen (M5, M6); beide trägt allein der neue Fall.
Der Review (R4) bestätigt es für die Fassung der Basis: Der Hauptfall allein ist grün, nur der neue Fall fängt sie.
M5 entspricht R3 des Reviews: Vor der Nacharbeit blieb sie grün (F-1).

Zehn Läufe von `:blf-testing:cleanTest :blf-testing:test` unter 8 Busy-Schleifen (`CPUQuota=800%`) waren grün
(`EngineContractsTest` je 9 Fälle). Sie belegen die Stabilität nicht: Bei 2 und 4 Treffern in je 800 Aufbauten (Tabelle
oben) zeigen zehn grüne Läufe nichts. Die Stabilität tragen der belegte Mechanismus und die Mutationen M1 bis M6.

Nicht geprüft: Ein Deadlock durch `clock.changed()` unter dem Monitor `buffer` in `release` ist aus dem Quelltext
ausgeschlossen (die Uhren werten Bedingungen außerhalb ihrer Sperre aus und nehmen weder `buffer` noch `gate`), ein
Fall dafür besteht nicht.

### Gelesen wurden

`ContractClock.kt` (`ManualContractClock.drive`, `wait`, `changed`), `ContractSupport.kt` (`Background`),
`ObservabilityContract.kt` (`neverThrowsOrBlocks`), die Stellen `SPEC-455` Nr. 4 und Nr. 7 sowie `SPEC-299` Nr. 2 c);
suchbegriffe der Verneinung im KDoc des Falls („nennt kein Satz“): `BLOCKS_WHEN_FULL`, `keine Blockade`, gehaltene
Aufrufer, Faden und Testdouble, `blocked`, `Puffer voll`, `wartet auf den Empfänger` in `spec/specification.md`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next`): Kein Slice, der `blf-testing/src/testFixtures/` ändert, liegt in `in-progress/`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Fall verliert beim Umbau seine Aussage (Freigabe nur behauptet); die Mutation in der DoD hält dagegen.
  **Ausgang: entfallen.** M1 bis M4 sind am Hauptfall oder am neuen Fall rot, M5 und M6 allein am neuen Fall (§3).
- Die Ursache liegt im Double, nicht im Fall; dann ändert sich `MemoryObservability`, und
  `EngineContractViolationTest` muss vorher und nachher dieselbe Sollmenge treffen. **Ausgang: eingetreten,
  behandelt.** Die Ursache lag in der Zählung des Doubles; `EngineContractsTest` und `EngineContractViolationTest`
  (113 Fälle) liefen vorher und nachher ohne Fehler (§3), und der Diff berührt `EngineContractViolationTest` nicht
  (Verifikation).
- Ein Deadlock durch `clock.changed()` unter dem Monitor `buffer` in `release` (aus der Nacharbeit zu F-1).
  **Ausgang: weiter offen.** Grund: kein Lauf und kein Fall, allein der Quelltext schließt ihn aus (Sperrenfolge
  `buffer` → `gate`; die Uhren werten Bedingungen außerhalb ihrer Sperre aus und nehmen weder `buffer` noch `gate`;
  Review und §3). Wer die Sperrenfolge in `MemoryObservability` oder die Auswertung in `ContractClock.kt` ändert,
  prüft ihn neu.
- Der Fund `[0, 0, 1, 0]` ist nicht reproduziert; belegt ist der Mechanismus, nicht der Fund selbst (§3, 1600 Aufbauten
  ohne falsche Bedingung). **Ausgang: weiter offen.** Träger: `BEO-ALL/flackernder-fall-unter-last`; kommt nach dem
  Merge ein weiterer Fund an diesem Fall, trägt die Ursache nicht, und der Beleg dort sagt es.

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

- **Stand der Closure:** Kopf des Implementers `0f26c584c` (zuletzt Stempel nach der Nacharbeit zu B-1 und B-2),
  Review `10ce57240`, Verifikation `7e17593c9` (geprüft am Kopf `22b492bc5`). Der Zweig liegt hinter `main`
  (Basis `4e89a068e`); die Closure ändert weder Quelltext noch Spezifikation noch Stempel.
- **Gegenstand und Ergebnis:** Die Ursache lag in der Zählung des Doubles, nicht in der Freigabe: `MemoryObservability`
  zählte jeden Durchlauf von `offer` für die Dauer seines Durchlaufs, auch die des Fadens von `OBS-CT-03` nach `close`,
  und das zweite Lesen von `blocked()` im Fall traf einen solchen Durchlauf. Jetzt zählt das Double einen Aufrufer erst,
  wenn er hält, und nach `close` keinen mehr (Anmeldung und `close` unter derselben Sperre); der Hauptfall wartet über
  `awaitUntil(RELEASE)` auf `blocked() == 0`; ein neuer Fall belegt, dass nach `close` kein Aufrufer zählt und dass
  die Meldungen `changed` aus dem Faden des Aufrufers genau einmal kommen. Der Diff liegt in `EngineContractsTest.kt`
  und `MemoryObservability.kt` (testFixtures); `spec/` und `ManualContractClock` sind unberührt.
- **Aussagegrenze der Läufe (A-2):** Zehn Läufe von `:blf-testing:cleanTest :blf-testing:test` unter acht
  Busy-Schleifen waren grün (je 9 Fälle von `EngineContractsTest`). Sie belegen die Stabilität nicht: Bei 2 und 4
  Treffern in je 800 Aufbauten der Sonde zeigen zehn grüne Läufe nichts. Die Stabilität tragen der belegte Mechanismus
  und die Mutationen M1 bis M6. Der Fund `[0, 0, 1, 0]` selbst ist nicht reproduziert: In 1600 Aufbauten kam keine
  falsche Bedingung vor; belegt ist der Mechanismus, der ein Lesen ungleich 0 nach der Freigabe erzeugt, nicht der
  Lauf, der den Fund erzeugte. Die Verifikation wiederholte die zehn Läufe nicht.
- **Mutationsproben** (Wegwerfkopie): M1 bis M6 aus §3. Der Review fuhr vier (R1 bis R4), die Verifikation M5, M3′ und
  M6 nach; M6 (`close` meldet nicht an die Uhr) blieb in der Fassung der Verifikation grün und ist mit der Nacharbeit
  zu B-1 allein am neuen Fall rot gesehen. M3′ (Zählen nach `close` ohne Warten) ist rot an Hauptfall und neuem Fall.
- **Review:** [Review](../../../reviews/2026-12-14-slice-414-review.md): 0 HIGH, 1 MEDIUM, 1 LOW, 2 INFO. F-1 (MEDIUM,
  Meldung von `release()` ohne Fall) und F-2 (LOW, KDoc des Hauptfalls): in der Nacharbeit geschlossen (neuer Fall zählt
  die Meldungen, R3 danach rot). F-3 (INFO, DoD-Beleg): §3 trägt Mutationen, Läufe und Einordnung. F-4 (INFO, Stempel):
  bestätigt.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-414-verifikation.md), Verdikt erfüllt mit Auflagen.
  B-1 (LOW, `changed()` in `close` ohne Fall) und B-2 (LOW, KDoc sagt mehr als der Hauptfall): vom Implementer im selben
  Slice geschlossen (Fall beobachtet die Meldung von `close`, KDoc gefasst, M6 rot gesehen).
  A-1 bis A-4: A-1 (Gate-Beleg am Zweig-Kopf) steht unter *Belege*, A-2 oben, A-3 mit dieser Notiz und dem
  Register, A-4 im Kopf (`Welle: keine`).
- **Folge-Slices dieser Closure:** keine. Der Hinweis zur Sperrenfolge unter `buffer` und die Aussagegrenze stehen als
  Risiken mit Ausgang „weiter offen“ in §6; die Beobachtung `BEO-ALL/flackernder-fall-unter-last` trägt den Fall weiter.
- **Risiken aus §6, Ausgang:** (1) Fall verliert seine Aussage: entfallen. (2) Ursache im Double: eingetreten, behandelt
  (Sollmenge von `EngineContractViolationTest` vorher und nachher gleich). (3) Deadlock durch `clock.changed()` unter
  `buffer`: weiter offen, aus dem Quelltext ausgeschlossen, nicht durch einen Fall geprüft. (4) Fund
  `[0, 0, 1, 0]` nicht reproduziert: weiter offen.
- **Was hat funktioniert:** Die Sonde, die den Aufbau des Falls hundertfach unter künstlicher Last fährt und jedes Lesen
  einzeln festhält; sie trennte „Bedingung falsch“ von „Zähler trifft einen Durchlauf“, und R4 bestätigte die Ursache
  am Kopf (Zählung der Basis: allein der neue Fall rot).
- **Was ging anders als geplant:** (a) Der Plan vermutete eine verzögerte Freigabe oder einen Faden, der nicht
  rechtzeitig zum Zug kommt; die Ursache war die Zählung (§3). (b) Zwei Zeilen, die das Double an die Uhr meldet
  (`release`, `close`), trugen keinen Fall: Review F-1 und Verifikation B-1, beide in der Nacharbeit mit je einer
  Mutation geschlossen, bevor die Closure sie sah.
- **Neuer Beleg zum Fall:** Im Lauf von slice-438 scheiterte einmal `make test` an
  `EngineContractsTest > nach dem Fall haelt ein voller Puffer …` (`blf-testing`, vor dem Merge dieses Slice); die
  Wiederholung war grün (Verifikation von slice-438, Abschnitt „Gemeldeter Einmalausfall“). Das ist ein weiteres
  Auftreten der Beobachtung, kein Befund gegen diese Fassung: Der Lauf fuhr den Fall in der Fassung ohne diesen Slice.
- **Doku-Update:** keines (kein öffentlicher Vertrag, keine Spezifikation); Validator: n/a (Testdouble, kein
  Nutzerverhalten).
- **Steering-Loop-Eintrag (Lerneintrag):** Keine neue Regel. Benannte Lücke und geschärfte Lesart der vorhandenen
  Beobachtung: Ein flackernder Fall ist erst erklärt, wenn eine Sonde den Aufbau unter Last vielfach fährt und jedes
  Lesen des Falls einzeln festhält; die Vermutung „die Wandzeit“ aus dem Review von slice-401 (F-4) trug nicht, die
  Ursache lag im Zähler des Doubles. Und: Zehn grüne Läufe belegen die Stabilität eines Falls nicht, dessen Fund bei
  einem von vierhundert Aufbauten auftritt; der Beleg ist der Mechanismus mit einer Mutation je tragender Zeile.
  Träger: `BEO-ALL/flackernder-fall-unter-last` (verkörpert in `.harness/skills/reviewer.md`
  §Prüfungen im Plan- und Code-Review, „seit wave-002-ports“; ein weiterer Satz wäre dieselbe Forderung erneut) und
  `BEO-ALL/testdouble-beendet-seine-faeden-nicht`.
- **Beobachtungs-Register:** Evidence `slice-414.md` in `BEO-ALL/flackernder-fall-unter-last` (Ursache und Stand nach
  dem Fix) und `slice-438.md` dort (erneutes Auftreten, vor dem Merge dieses Slice); Evidence `slice-414.md` in
  `BEO-ALL/testdouble-beendet-seine-faeden-nicht` (der Faden von `OBS-CT-03` läuft nach `close` weiter; zwei Belege,
  Stand bleibt offen). Keine neue Beobachtung; die Wellen-Closure liest die Einträge.
- **Belege:** `make gates` Exit 0 am Kopf des Implementers (Nachweis des Laufs, `gates-passed.head`, Verifikation);
  `make gates` Exit 0 im Zweig am Stand der Closure-Notiz (kein Stempel geändert), `make docs-check-host` 0 Befunde,
  `make stempel-check` Exit 0. Der Diff berührt weder `referenzanwendung/` noch Rahmen oder Skripte der E2E-Targets,
  also kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 und kein E2E. Der belegte Stand liegt nicht auf `main`
  (`AGENTS.md` §6): „`make gates` auf `main`“ (§5) belegt der Koordinator nach dem Merge am Stand auf `main`; bis dahin
  ist dieser Haken nicht gesetzt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/flackernder-fall-unter-last` (verkörpert) — Anlass dieses Slice;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fäden des Doubles enden mit `close`.

Alle berührten Sub-Areas GF.
