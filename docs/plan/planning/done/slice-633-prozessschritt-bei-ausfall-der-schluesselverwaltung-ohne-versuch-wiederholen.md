# Slice slice-633: Prozessschritt bei Ausfall der Schlüsselverwaltung ohne Versuch wiederholen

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 6)

**Berührte Spec-Stellen:** `SPEC-124` · `SPEC-166` · `SPEC-382` Nr. 7 · `SPEC-401` Nr. 3 e) · `SPEC-454` Nr. 3 c) und
Nr. 11 · `SPEC-457` Nr. 2 · `SPEC-684` · `SPEC-128` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-633.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Scheitert ein Prozessschritt an der Schlüsselverwaltung, wiederholt ihn der Prozesskern, bis die Ursache
behoben ist. Ein Entzug, den der Schritt bewirken soll, geht damit nicht verloren. Die Wartezeit wächst bis 300 s,
auch bei nicht erreichbarer Policy; ein Zähler und ein Logeintrag machen das Warten sichtbar.

**Ist:** `ProcessKernel` nimmt nur `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` vom Zählen aus. Die Wartezeit
folgt `stepAttempts`, das bei diesen Durchläufen gleich bleibt, und wächst deshalb nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Vergleich pseudonymisierter Werte im Schritt —
  [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md). Hier liefern Auswertung und
  Befehl
  den Code aus einem gestellten Fehler.
- Keine Änderung an der Neuberechnung: Sie behält ihre Höchstzahl und endet in `QUARANTINED`
  ([ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 6); den Fall trägt
  [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md).
- Keine Anzeige von `stepDeferrals` in der Auskunft über Instanzen — die Spezifikation nennt das Feld dort nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Wiederholung:** `PSEUDONYMIZATION_UNAVAILABLE` aus Auswertung oder Befehl zählt nie als Versuch; die Instanz
      bleibt `RUNNING`, und `stepDeferrals` bestimmt die Wartezeit, auch bei `POLICY_UNAVAILABLE` und
      `POLICY_LIMIT_EXCEEDED`. Die beiden Bestandsfälle aus slice-650, die den Versuch heute zählen, erwarten danach
      das Gegenteil (§3, „Bestandsfälle“).
- [x] **Sichtbarkeit:** Jeder solche Durchlauf zählt in `blf.process.step.deferred` und schreibt einen Logeintrag ohne
      Werte.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. — Exit 0 auf `fc83172df` und auf `main` (`e4b705814`).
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
| `blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml` | update | Spalte `step_deferrals` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt`, `ProcessTransitions.kt`, `ProcessKernel.kt` | update | Feld, Übergänge, Fehlerbuchung, Zähler und Log |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | `ObservabilityPort` an den Prozesskern |
| `StepDeferralSignals.kt` (`blf-process`) | neu | Zähler und Logeintrag nach dem Commit; ohne Port geht der Eintrag an `System.Logger` (`SPEC-455` Nr. 5) |
| `StepFailure.kt` (`blf-process`) | neu | Code, Ereignis und Ladeabweisung eines gescheiterten Durchlaufs und das Backoff, aus dem Kern gelöst (`SPEC-178`, `SPEC-180`) |
| `ProcessClaimPlanner.kt` (`blf-process`) | update | `PSEUDONYMIZATION_UNAVAILABLE` ist ein Auswertungsfehler der Leseprobe am erschöpften Budget (`SPEC-457` Nr. 2) |
| `ProcessStepDeferralTest.kt`, `ProcessDeferralWorld.kt`, `ProcessWorld.kt` (`blf-testing`, Testquellsatz) | neu / neu / update | D1 bis D8 am Kern über den gebundenen Doubles, die Signale über `MemoryObservability` ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)) |
| `ProcessInstancesTest.kt`, `ProcessKernelGrundlageTest.kt`, `ProcessKernelTest.kt`, `ProcessUndeterminedAttributeTest.kt` (`blf-process`) | update | D9 (Lesen, Anlage), bisherige JVM-Formen von Instanz und Kern, Leseprobe, geänderte Erwartung des Falls V8 |
| `ProcessPseudonymStepTest.kt`, `ProcessPseudonymKernelWorld.kt` (`blf-testing`); `ProzessPseudonymDurchstichTest.kt`, `ProzessPseudonymFixture.kt` (`referenzanwendung/src/durchstich`), alle aus slice-650 | update | geänderte Erwartung der Bestandsfälle unten; `stepDeferrals` im gelesenen Stand |
| `NeutralesUpgradeIntegrationTest.kt`, `PostgresRecordMigrationIntegrationTest.kt`, `DdlFixtureQuellen.kt` | update | Zelle D9; Migrationspaar `process-step-deferrals-upgrade` |
| `process-step-deferrals-upgrade/`, `process-step-deferrals-upgrade-before.yaml` und die Paare mit dem Prozessmodul unter `src/integration/fixtures/ddl/` | neu / erzeugt | `upgrade-vorher` und die früheren Migrationspaare bleiben; `berechnungsstand-vorher`, `prozessaktivierung-vorher` und `urheberstaende-vorher` sind aus `referenzschema` abgeleitet und folgen ihm |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | viertes Paar im Upgrade der Prozessinstanzen |
| `tools/repo/process-proof/` | update | Sollform der geänderten Übergänge; das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/auftraege-und-warteschlangen.md` | update | Wartende Prozesse, Bedeutung des Zählers und was der Betreiber tut |
| `docs/user/komposition.md` | update | Verweis auf die Wiederholung bei einem Ausfall |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/test.md`, `harness/sensors/integration-test.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 10 Kotlin-Dateien. **Gemeinsame Dateien:** `ProcessKernel.kt` und
`tools/repo/process-proof/` mit
[slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) und
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md);
`Basiskomposition.kt` mit
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md),
[slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) und
[slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md);
das DDL-Paar
`referenzschema` ändert auch das abgeschlossene
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md).

**Festlegungen beim Bau:**

- **Abgelaufene Lease:** Ein Absturz ist ein gezählter Versuch (`SPEC-454` Nr. 3 c)), den niemand bucht. Die Übernahme
  einer Instanz, deren Zeile noch eine Lease trägt, setzt deshalb `stepDeferrals` auf 0.
- **Ende nach erschöpftem Budget:** Auch dieser Versuch ist gezählt; `stepDeferrals` steht danach auf 0.
- **Logfelder:** `instance_id`, `step_id` und `code`, dazu `tenant_id` und `correlation_id` nach `SPEC-128`; der Zähler
  trägt allein `code`.
- **Zeitpunkt:** Gezählt wird nach dem Commit der Buchung (`SPEC-455` Nr. 2 b)). Bucht der Durchlauf nichts, weil die
  Lease fehlt, die Instanz abgebrochen oder der Mandant nicht `ACTIVE` ist, entsteht kein Signal.
- **Befehle an Objekten und Relationen:** Seit slice-696 (auf `main` `0a8038a95`) melden sie
  `PSEUDONYMIZATION_UNAVAILABLE` einheitlich als `CommandRejected` ohne Ereignis. D1 und D6 stellen die Abweisung so;
  D7 stellt daneben eine mit Ereignis, das der Kern in jedem Durchlauf erfasst.
- **Gemeinsame Dateien mit slice-696:** `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md` und die Stempel;
  im Code keine.
- **Verdrahtung:** `Basiskomposition` übergibt dem Kern ihren vorhandenen Beobachter; den Zähler dort hält der E2E-Fall
  der Konflikte in `ProzessPseudonymDurchstichTest`.

Gelesen wurden außerdem `SPEC-455` (Port ohne Adapter, Ausnahme des Adapters, Zeitpunkt der Zählung) und `SPEC-300`
Nr. 10.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| D1 | `PSEUDONYMIZATION_UNAVAILABLE` aus der Auswertung, aus `prepare`, aus dem Befehl und aus dem zweiten Konflikt der Pseudonymisierung, je mehr Durchläufe als `maxAttempts`; Gegenfall: Der erste Konflikt im letzten erlaubten Durchlauf zählt als Versuch | Instanz bleibt `RUNNING`, `stepAttempts` unverändert, `stepDeferrals` gleich der Zahl der Durchläufe | Unit | Durchlauf zählt als Versuch; nur ein Weg ist ausgenommen |
| D2 | D1 mit beschädigter gespeicherter Form als Ursache | wie D1 | Unit | Unterscheidung nach Ursache |
| D3 | Wartezeit bei fester Zufallsquelle über 10 Durchläufe, je für die drei Codes | 2 s, 4 s, 8 s … höchstens 300 s, auch nach dem Jitter | Unit | Wartezeit aus `stepAttempts`; Grenze vor dem Jitter; Policy-Codes bleiben bei 2 s |
| D4 | Behebung nach mehr als `maxAttempts` Durchläufen, mit `END_ASSIGNMENT` und mit `DELETE_RELATION` | der Entzug wirkt genau einmal; ein erneuter Aufruf wirkt nicht erneut | Unit | Aufgabe nach der Höchstzahl; Wiederholung mit neuer `commandId` |
| D5 | nächster Schritt nach D4; gezählter Versuch nach zwei Durchläufen ohne Versuch | `stepDeferrals` 0, die nächste Wartezeit beginnt bei 2 s | Unit | Zähler bleibt stehen |
| D6 | gewöhnlicher Fehler, `EVALUATION_ERROR`, Ausnahme ohne Code | zählt als Versuch, nach der Höchstzahl `FAILED` | Unit | jeder Fehler wird ohne Versuch wiederholt |
| D7 | Lease inzwischen vergeben; Abbruch während der Wartezeit; Abweisung aus einem Befehl | keine Buchung ohne gültige Lease; Abbruch wirkt; jeder Durchlauf erfasst sein Ereignis | Unit | Buchung ohne Prüfung der Lease; Ereignis nur beim ersten Mal |
| D8 | Signale zu D1 und D3 | je Durchlauf 1 mit `code`, ohne Kennung und Wert; Log mit `instance_id`, `step_id`, `code`; kein Signal bei gezählten Versuchen | Unit | Zählung fehlt; Kennung als Attribut |
| D9 | Bestandsinstanz ohne Wert in `step_deferrals`; neue Instanz | gelesen als 0; angelegt mit 0 | Unit und Integration | Lesen scheitert am fehlenden Wert |

**Bestandsfälle aus [slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md)
mit geänderter Erwartung:**

| Fall | Heute | Danach |
|---|---|---|
| `ProcessPseudonymStepTest`, „der zweite Konflikt gleich welcher Ursache beendet den Versuch“ (Unit, neun Paare) | `RUNNING`, `stepAttempts` 1 | `RUNNING`, `stepAttempts` 0, `stepDeferrals` 1; der nächste Durchlauf wirkt und setzt auf 0. Der Fall erhält einen Namen, der nicht mehr vom Versuch spricht |
| `ProzessPseudonymDurchstichTest`, „Konflikte an Siegelzeile und Suchschlüssel teilen sich eine Wiederholung“ (E2E) | `RUNNING`, `stepAttempts` 1 in beiden Läufen | mit zwei Durchläufen `stepAttempts` 0 und `stepDeferrals` 1. Mit einem erlaubten Durchlauf bleibt es bei `stepAttempts` 1: Der erste Konflikt endet dort als gewöhnlicher (Gegenfall in D1) |
| `ProcessPseudonymStepTest`, „ein Ausfall der Pseudonymisierung führt nicht auf die Ereignisgrundlage“ (Unit) | nennt `stepAttempts` nicht | prüft zusätzlich `stepAttempts` 0 und `stepDeferrals` 1 |

Der Fall V8 „ein anderer Fehler des gesperrten Stands bleibt ohne Entzug“ in `ProcessUndeterminedAttributeTest`
erwartet bei `PSEUDONYMIZATION_UNAVAILABLE` danach `stepAttempts` 0 statt 1.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessPseudonymStepTest` „der zweite Konflikt gleich welcher Ursache beendet den Versuch“ | `ProcessPseudonymStepTest` „der zweite Konflikt gleich welcher Ursache wiederholt ohne Versuch“ | Ziel hält alles |

Unverändert zählen als Versuch: der erste Konflikt im letzten erlaubten Durchlauf und der Ausfall der Datenhaltung im
Tresor (`PERSISTENCE_UNAVAILABLE`, P19 aus slice-650). `StepConflicts.kt` liefert den Code schon und ändert sich nicht.
Geänderte Fälle tragen `@spec`; der neue Name eines Falls steht unter „Fall → Ziel“ (`make umzugsbilanz`).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-124`: Wiederholung bei `PSEUDONYMIZATION_UNAVAILABLE` aus Auswertung oder Befehl, gleich aus welcher Ursache | D1, D2, Bestandsfälle |
| `SPEC-124`: bleibt `RUNNING`, führt den Schritt nach der Behebung aus; abbrechen lässt sie sich | D4, D7 |
| `SPEC-124`: `stepAttempts` auf den Wert vor der Übernahme, `stepDeferrals` + 1, `nextRunAt` nach `SPEC-166`, mit gültiger Lease | D1, D3, D7 |
| `SPEC-124`: neuer Schritt und gezählter Versuch setzen auf 0; Bestandsinstanz 0; neue Instanz 0 | D5, D9 |
| `SPEC-124`: keine Höchstzahl | D1, D4 |
| `SPEC-124`, `SPEC-684`, `SPEC-128`: Zähler und Log je Durchlauf wegen eines Fehlers | D8 |
| `SPEC-124`, `SPEC-684`: `RECALCULATION_PENDING` beim langen Warten auf eine Neuberechnung | nicht dieser Slice; [slice-642](../open/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und [slice-652](../open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) |
| `SPEC-382` Nr. 7: Prozessschritt bei Policy-Codes mit der Wartezeit aus `stepDeferrals` | D3 |
| `SPEC-401` Nr. 3 e): Abweisung mit diesem Code erfasst je Durchlauf ihr Ereignis; jede andere zählt | D7, D6 |
| `SPEC-454` Nr. 3 c): `WAIT` mit der Wartezeit | D3 am Ergebnis von `advance` |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile „Prozesskern-Tests, Ausfall“: `keys` fällt über die Höchstzahl hinaus aus, beschädigte Form, Entzug genau einmal | D1 bis D5, D8; mit echtem `keys` in [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| DoD Wiederholung / Sichtbarkeit | D1 bis D7, D9 / D8 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Produktstand von
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt auf `main`.
[slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) liegt in `done/`:
Er ändert dieselbe Wiederholung in `ProcessKernel.kt` und liefert den Ausfall aus `prepare` und `apply`.
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md)
ändert `ProcessKernel.kt` und `soll.tsv` ebenfalls; dieser Slice läuft nicht neben ihm.
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Zähler und Log gehen mit D8 in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Prozessnachweis (`make process-proof-check`) lässt den neuen Übergang nicht
  zu, ohne eine festgelegte Form zu ändern.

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

- Eine Instanz kann lange warten, wenn niemand die Ursache behebt; das ist so entschieden
  ([ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 6), und der Zähler zeigt es —
  **Ausgang:** entfallen als Risiko dieses Slice. Das Warten ist die entschiedene Wirkung; Zähler und Logeintrag sind
  gebaut und belegt (D8), und `docs/user/auftraege-und-warteschlangen.md` sagt dem Betreiber, was er tut.
- Bei `POLICY_UNAVAILABLE` wachsen Wartezeiten, die heute 2 s bleiben; ein Fall mit fester Erwartung in den E2E-Läufen
  könnte darauf warten — **Ausgang:** entfallen. Beide E2E-Targets endeten auf `fc83172df` mit Exit 0.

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

### Mutationen des Implementers

Je Zeile eine oder mehrere Änderungen am Stand `f8c28fd53`, jede einzeln in einer Wegwerfkopie gefahren; für den
scheiternden Adapter und die Anlage mit den Prüfungen, die erst danach dazukamen. Jede Änderung machte den Fall rot,
der unveränderte Stand ist grün. Die beiden Zeilen „D7, D8“ zum Signal je Ausgang liefen am Stand `9342b7fb6`.

| Zelle | Mutation | roter Fall |
|---|---|---|
| D1 | `PSEUDONYMIZATION_UNAVAILABLE` fehlt in den Codes ohne Versuch | ProcessStepDeferralTest „ein Ausfall der Pseudonymisierung zählt auf keinem Weg einen Versuch“ |
| D1 | nur Auswertungsfehler ausgenommen; nur Abweisungen ausgenommen | derselbe |
| D1 | der erste Konflikt gilt schon als Ausfall | ProcessStepDeferralTest „der erste Konflikt im letzten erlaubten Durchlauf zählt als Versuch“ |
| D2, Bestandsfälle | wie D1, erste Zeile | ProcessPseudonymStepTest „eine beschädigte gespeicherte Form wiederholt ohne Versuch“, „der zweite Konflikt gleich welcher Ursache wiederholt ohne Versuch“ |
| D3 | Wartezeit aus `stepAttempts`; Grenze vor dem Jitter; Policy-Codes bleiben bei 2 s | ProcessStepDeferralTest „die Wartezeit wächst mit den Durchläufen ohne Versuch bis zur Grenze“ |
| D4 | Aufgabe nach der Höchstzahl auch ohne Versuch | ProcessStepDeferralTest „nach der Behebung wirkt der Entzug genau einmal“ |
| D4 | neue `commandId` je Durchlauf | ProcessStepDeferralTest „nach der Behebung wirkt der Entzug genau einmal“ |
| D5 | neuer Schritt behält die Zahl | ProcessStepDeferralTest „nach der Behebung wirkt der Entzug genau einmal“ |
| D5 | gezählter Versuch behält die Zahl | ProcessStepDeferralTest „ein gezählter Versuch beginnt die Durchläufe ohne Versuch neu“ |
| D5 | Absturz oder Ende behält die Zahl; Leseprobe der Übernahme ohne den Code | ProcessStepDeferralTest „ein Absturz zählt als Versuch und beginnt die Durchläufe neu“ |
| D6 | jeder Fehler zählt nicht als Versuch | ProcessStepDeferralTest „jeder andere Fehler zählt als Versuch“ |
| D7 | Buchung ohne gültige Lease; Signal vor dem Commit; Signal ohne Buchung | ProcessStepDeferralTest „ohne Lease und ohne Commit bleibt der Durchlauf ohne Buchung und Signal“ |
| D7 | Ereignis nur beim ersten Durchlauf | ProcessStepDeferralTest „jeder Durchlauf erfasst das Ereignis seiner Abweisung“ |
| D7, D8 | Signal bei jedem Ausgang außer dem verworfenen; Signal auch nach einem Abbruch vor der Buchung | ProcessStepDeferralTest „ein Abbruch vor der Buchung beendet die Instanz ohne Signal“ |
| D7, D8 | Signal bei jedem Ausgang außer dem verworfenen; Signal auch bei gesperrtem Mandanten | ProcessStepDeferralTest „ein gesperrter Mandant lässt den Durchlauf ohne Buchung und Signal“ |
| D8 | Zähler fehlt; Kennung als Attribut; Logeintrag ohne `step_id` | wie D1, erste Zeile |
| D8 | Signal auch bei gezähltem Versuch | ProcessStepDeferralTest „jeder andere Fehler zählt als Versuch“ |
| D8 | Ausnahme des Adapters schlägt durch; ohne Adapter kein Logeintrag | ProcessStepDeferralTest „ein fehlender oder scheiternder Adapter hält den Schritt nicht auf“ |
| D8 | `Basiskomposition` ohne `observability` am Kern (Lauf mit Docker) | ProzessPseudonymDurchstichTest „Konflikte an Siegelzeile und Suchschlüssel teilen sich eine Wiederholung“ |
| D9 | Lesen verlangt einen Wert | ProcessInstancesTest „eine Bestandszeile ohne step_deferrals gilt als 0“ |
| D9 | Anlage ohne `step_deferrals` | ProcessKernelGrundlageTest „die Anlage aus ObjectChanged bindet Ereignisgrundlage, …“ |
| D9 | `copy` der früheren Form verliert die Zahl | ProcessInstancesTest „ProcessInstance behaelt die JVM-Form ohne die Belegfelder“ |
| D9 | Hinweg ergänzt die Spalte mit Vorgabe 0 (Lauf mit Docker) | NeutralesUpgradeIntegrationTest „Upgrade der Durchläufe ohne Versuch beginnt ohne Wert und nimmt danach Zahlen an“ |

### Läufe

Nacheinander gefahren am 2026-12-24. Zwischen `c8af81083` und `fc83172df` ändern sich allein Stempel und Matrix, danach
allein Dateien unter `docs/`.

| Target | Commit | Exit |
|---|---|---|
| `make test` | `c8af81083` | 0 |
| `make contract-test` | `c8af81083` | 0 |
| `make integration-test` | `c8af81083` | 0 |
| `make spec-abdeckung` | `c8af81083` | 0 |
| `make gates` | `fc83172df` | 0 |
| `make e2e-embedded` | `fc83172df` | 0 |
| `make keycloak-e2e-embedded` | `fc83172df` | 0 |
| `make e2e-embedded`, vor dem Review | `b7b3c1e2a` | 0 |

### Closure

**Closure, 2026-12-24.** Scheitert ein Prozessschritt an der Schlüsselverwaltung, zählt der Durchlauf nicht mehr als
Versuch. Die Instanz bleibt `RUNNING` und wiederholt den Schritt, bis die Ursache behoben ist; ein Entzug geht nicht
verloren. Die Wartezeit wächst bis 300 s, auch bei nicht erreichbarer Policy. Ein Zähler und ein Logeintrag zeigen es.

- **Was hat funktioniert:** Die Codes ohne Versuch stehen an einer Stelle, und die Buchung hängt an der Lease. Review
  und Verifikation fanden am Verhalten des Codes nichts zu ändern.
- **Was ging anders als geplant:**
  - F-1, V1: Endet die Instanz oder wird der Mandant gesperrt, während der Schritt scheitert, darf kein Signal
    entstehen. Der Code hielt das, aber kein Fall; `879818655` ergänzt zwei Fälle mit ihren Mutationen.
  - Der Kern wurde für die Schwellen von `make solid-check` zu groß. Fehleranalyse und Backoff stehen jetzt in
    `StepFailure.kt`.
- **Berichte:** [Review](../../../reviews/2026-12-24-slice-633-review.md): 1 MEDIUM, 1 LOW, 1 INFO, nicht blockierend.
  [Verifikation](../../../reviews/2026-12-24-slice-633-verifikation.md): bestätigt mit Auflagen, alle erfüllt.
  - F-1 und V1: behoben mit `879818655`. F-2 (vier Zeilen über 120 Zeichen): behoben.
  - F-3: Der Zweig geht mit Merge nach `main`, nicht mit Rebase; die genannten Commits lösen dort auf.
  - V2, V4: Satztabelle und Dateitabelle in §3 angeglichen. V5: Die Betreiberdoku sagt jetzt, dass Abstürze auch während
    eines Ausfalls zählen. V3 ohne Umbau: Die Verdrahtung hält allein ein E2E-Fall, er lief auf `fc83172df` grün.
- **Läufe zur Closure:** Tabelle „Läufe“ oben. Der Gate-Nachweis und die Laufnachweise beider E2E-Targets nennen
  `fc83172df` mit sauberem Arbeitsbaum: `make e2e-embedded` 272 Fälle, `make keycloak-e2e-embedded` 14 Fälle und der
  ganze Weg, kein Fehler, keiner übersprungen. Danach kamen der Merge von `main` (`8bff1fcb7`) und die Closure dazu; sie
  ändern gegenüber `fc83172df` allein Dateien unter `docs/` und `spec/`. Nach `SPEC-542` Anm. 10 Nr. 6 b) gelten beide
  E2E-Läufe weiter. `stempel.sh check` nennt keine Einheit ohne gültigen Stempel.
- **Lauf auf `main`:** `make spec-abdeckung` (Matrix unverändert) und `make gates` auf `e4b705814`, je Exit 0.
- **Bekannter roter Fall unter Last:** `KeycloakTargetDeadlineTest` „eine Antwort ohne Text behält die Verbindung“. Die
  Ursache ist geklärt und liegt im Connector, nicht in diesem Slice;
  [slice-732](../done/slice-732-verbindung-nach-einer-antwort-ohne-text-behalten.md) behebt sie.
- **Lerneintrag, benannte Lücke:** Der Satz „Zeitpunkt“ in §3 nennt drei Lagen ohne Signal: fehlende Lease, Abbruch,
  gesperrter Mandant. Er kam erst beim Bau unter „Festlegungen beim Bau“ dazu, und nur die Lease hatte eine Zelle in der
  Matrix. Ein späterer Bruch hätte beendete Instanzen als wartend gemeldet, ohne dass ein Fall rot wird.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Jede Festlegung, die der Bau in §3 ergänzt, bekommt im selben
  Zug ihre Zeile in der Matrix; nennt sie mehrere Lagen, je Lage eine.
- **Beobachtungs-Register:** Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-633.md) (F-1, V1),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-633.md) (F-1),
  [Kotlin-Zeile über 120](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-633.md) (F-2) und
  [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-633.md) (V2, V4).
  F-3 und V5 ohne Eintrag: F-3 löst der Merge, V5 ist im Slice ergänzt.
- **Risiken aus §6:** beide entfallen; Begründung dort.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`, das Schema
des Moduls und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
