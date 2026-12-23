# Slice slice-680: Unbekannten Ausgang am Keycloak-Connector melden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle (Korrektur am Bestand, startet unabhängig von W016 und vor ihren Produkt-Slices).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Rang mehrerer Ausgänge, hier für den
heutigen Connector),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

**Berührte Spec-Stellen:** `SPEC-137` Nr. 11 c) (2) bis (4), d) und e) · `SPEC-166` · `SPEC-450` Nr. 6 b) und g), Nr. 7
und Nr. 10 (`TGT-CT-14` vierter und siebter Fall) · gelesen: `SPEC-138` Nr. 5, `SPEC-220` Nr. 5 c), `SPEC-225` Nr. 3 b),
`SPEC-542` Anm. 10 Nr. 6 und Nr. 7

**Verantwortlich:** Claude (Implementer), Zweig slice-680.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Hat ein Entzug am Keycloak-Ziel einen unbekannten Ausgang, erfährt es der Auftrag auch
dann, wenn andere Entzüge desselben Aufrufs scheitern oder er angehalten wird. Der Auftrag liest dann zuerst, bevor ein
neuerer beginnt.

**Herkunft:** [Plan-Review](../../../reviews/2026-12-23-plaene-slice-541-673-bis-678-review.md) (F-4) und
[Startreview](../../../reviews/2026-12-23-plan-slice-680-review.md). Drei Stellen des Connectors weichen von der
Spezifikation ab; die erste und die dritte verlieren den unbekannten Ausgang, die zweite verschweigt ihn:

- `Collected.outcome()` in `Rejections.kt` nimmt den ersten Fehler, der nicht dauerhaft ist. Endet zuerst ein Entzug mit
  429 (vorübergehend) und danach einer mit 503 (unbekannt), meldet der Connector `RETRYABLE`. In umgekehrter Reihenfolge
  stimmt das Ergebnis heute. Bestätigt auch im
  [Review zu ADR-0188](../../../reviews/2026-12-23-adr-0188-review.md).
- `KeycloakTarget.apply` liefert nach `STOP` `STOPPED` ohne `failure`, auch wenn vorher ein Aufruf unbekannt endete.
  Das weicht von `SPEC-450` Nr. 6 b) ab. Am heutigen Worker hat es keine Folge: Er geht nach jedem gesendeten Aufruf
  mit `RECONCILING` weiter und liest zuerst. Der Adapter aus slice-660 braucht die Angabe.
- `Collected.record` in `Rejections.kt` wirft `CREDENTIALS_INVALID` und `TRANSPORT_NOT_SECURED` sofort weiter. Endete
  vorher ein Entzug unbekannt oder vorübergehend, meldet der Connector dennoch `PERMANENT`, und der Auftrag bleibt nicht
  offen. Die Klarstellung vom 2026-12-23 (`SPEC-137` Nr. 11 c) (3)) gibt dem früheren Ausgang den Vorrang.

Beim Bau kam eine vierte Stelle am selben Ergebnis hinzu: `KeycloakTarget.check` verwirft das `Retry-After` einer
Antwort mit 5xx. `SPEC-166` verlangt es für jede Antwort, auch bei unbekanntem Ausgang und nicht lesbarem Istzustand;
bestimmt ein 503 das Ergebnis, ist es nach `SPEC-137` Nr. 11 c) (3) sein Wert. Der Slice schließt sie mit (K-10).

**Folge der ersten Stelle:** Der Auftrag gilt als geklärt. Eine neue Sollversion, die das Recht wieder erteilt, verwirft
ihn sofort, findet die Zuordnung noch vor und endet `VERIFIED`. Wirkt der frühere Entzug danach, fehlt das neu erteilte
Recht. Ein Zugang öffnet sich nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreibsperre mit Frist nach unbekanntem Ausgang (`SPEC-677` Nr. 3) — sie entsteht mit der Bibliothek;
  [slice-674](../open/slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md), für `iam`
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
   Bis dahin schützt das klärende Lesen,
  bei einem Ziel mit verzögerter Sichtbarkeit auch deren Fenster; eine Wirkung danach bleibt möglich.
- Adapter auf die Bibliothek und derselbe Rang dort (U-50, U-55) —
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); die Fälle von hier laufen dort als
  Bestand weiter.
- `STOP` aus `lockShared` (`TGT-CT-13` zweiter Lauf) — Keycloak sperrt keine gemeinsamen Zielobjekte; slice-660 (U-56).
- Der Abbruch selbst bei fehlender Anmeldung oder ungesicherter Verbindung — `SPEC-137` Nr. 11 d): Danach geht kein
  weiterer Entzug hinaus, und ohne früheren unbekannten oder vorübergehenden Ausgang bleibt das Ergebnis, wie es ist.
  Hier ändert sich allein der Rang (K-9).
- Änderung am Worker (`OrderProcessor.kt`, `OrderStateMachine.kt`) — er verhält sich nach beiden Ergebnissen richtig;
  W-3 bis W-5 halten es.
- Änderung an `open-iam-api` — `ProvisioningResult.failure` und `OUTCOME_UNKNOWN` bestehen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Rang am Connector:** Von mehreren gescheiterten Entzügen meldet der Keycloak-Connector den ersten mit
      unbekanntem Ausgang, sonst den ersten vorübergehenden, sonst die erste Abweisung; K-1 bis K-5, K-8 bis K-10,
      W-1 und W-2 sind grün, ihre Mutationen rot.
- [ ] **`STOP` nach unbekanntem Ausgang:** `STOPPED` nennt ihn in `failure`; K-6 und K-7 sind grün, ihre
      Mutationen rot. Der Worker bleibt unverändert; W-3 bis W-5 halten sein Verhalten.
- [ ] **Testkit:** `TGT-CT-14` führt den vierten und den siebten Fall für jeden Connector; T-1 und T-2 sind grün, ihre
      Defekte rot.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Rot vor Grün: K-1 (429 vor 503), K-6, K-9 und K-10 laufen zuerst gegen den unveränderten Hauptquelltext und sind
      rot; §7 nennt Commit und Ausgabe.
- [ ] Bestand: Kein Fall entfällt oder zieht um (`make umzugsbilanz`). Die übrigen Fälle von `TGT-CT-14`, `PROV-E2E-019`
      und `PROV-E2E-022` bleiben grün; angepasst wird allein, was den bisherigen Rang des Doubles festhielt.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] Integration (`SPEC-542` Anm. 10 Nr. 6 a)): Hauptquelle und Quellsatz `integration` des Connectors ändern sich, der
      Stempel `integration-open-iam-connector-keycloak-jdk21` wird ungültig. Der Implementer fährt
      `make integration-test` am Stand der Verifikation und committet die Stempel; `make stempel-check` nennt danach
      keine Einheit ohne gültigen Stempel.
- [ ] E2E (`SPEC-542` Anm. 10 Nr. 7): Der Diff ändert keinen Auslöser, die Closure schuldet kein E2E-Target. §7 belegt
      es mit `git diff --name-only` gegen `main`. Kommt doch ein Auslöser hinzu, laufen alle E2E-Targets nach Nr. 6 b).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku: Kein öffentlicher Vertrag ändert sich; das KDoc der geänderten Stellen nennt den neuen Rang.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/Rejections.kt` | update | `outcome()` und `outcome(read)`: Rang nach `SPEC-137` Nr. 11 c) (3); `record`: Vor dem Abbruch ohne Anmeldung oder gesicherte Verbindung geht ein früherer unbekannter oder vorübergehender Ausgang vor (K-9); dazu die Auskunft über einen unbekannten Ausgang für `STOPPED` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | `apply` nennt bei `STOPPED` nach einem unbekannten Ausgang `failure` mit `OUTCOME_UNKNOWN` (`SPEC-450` Nr. 6 b)); eine Antwort mit 5xx behält ihr `Retry-After` (K-10) |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetKindsTest.kt` | update | K-1 bis K-10; der vierte Fall erhält die Prüfung von `failure` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TargetTestBase.kt` | update | Der Testserver sendet je Antwort ein eigenes `Retry-After` (K-3, K-5, K-10) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt` | update | Das Ziel-Double meldet nach demselben Rang und nennt bei `STOPPED` den unbekannten Ausgang; ein Entzug kann verspätet wirken |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/UnknownOutcomeTest.kt` | neu | W-1 bis W-5 |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningTargetContract.kt` | update | T-1 und T-2; `failWrite` in Folge gerufen trifft die nächsten Versuche der Art in dieser Reihenfolge (KDoc, Signatur unverändert); der Hinweis nennt den vierten und den siebten Fall als geführt |
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryProvisioningTarget.kt`, `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/TargetCatalog.kt` | update | Folge von Fehlern je Art; Das Double nennt bei `STOPPED` den unbekannten Ausgang. Defekte `TRANSIENT_HIDES_UNKNOWN`, `STOPPED_HIDES_UNKNOWN` und `STOPPED_NAMES_ANY_FAILURE` mit `TGT-CT-14` als rotem Fall; `IGNORES_STOP` und `IGNORES_STOP_AFTER_FIRST` werden dort ebenfalls rot |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakZiel.kt` | update | Folge von Fehlern je Art für T-1, unbekannter Ausgang vor `STOP` für T-2 am echten Ziel |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel allein aus den Läufen |

Träger K ist der Connector gegen seinen Testserver, W der heutige Worker gegen das Ziel-Double, T das Testkit; alle drei
laufen in `make test`, T zusätzlich am echten Ziel in `make integration-test`. 403 ist eine Abweisung, 429
vorübergehend, 503 auf einen schreibenden Aufruf von unbekanntem Ausgang (`SPEC-220` Nr. 5 c)).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Heute | Rote Mutation |
|---|---|---|---|---|
| K-1 Zwei Entzüge | K, `TGT-CT-14` siebter Fall | Rolle 429 und Gruppe 503, eigener Lauf umgekehrt: `FAILED` mit `OUTCOME_UNKNOWN`, beide Entzüge gesendet, keine neue Zuordnung. Die Wiederholung liest zuerst und sendet allein, was noch fehlt | 429 vor 503 rot, umgekehrt grün | Erster nicht dauerhafter Fehler gewinnt; letzter Fehler gewinnt |
| K-2 Drei Entzüge | K, `TGT-CT-14` siebter Fall | Deaktivieren, Rolle und Gruppe mit 403, 429 und 503 in allen sechs Reihenfolgen: immer `OUTCOME_UNKNOWN`; `rejectedRevocations` nennt allein die mit 403 | rot, wo 429 vor 503 kommt | Rang hängt von der Stelle der Abweisung ab |
| K-3 Der erste seiner Klasse | K, `SPEC-137` Nr. 11 c) (3) | Zwei Entzüge mit 429, eigener Lauf mit 503, und verschiedenem `Retry-After`: Es gilt das erste, gleich ob es das kleinere oder das größere ist. Zwei Abweisungen: die erste (dritter Fall) | grün | Letzter der Klasse gewinnt |
| K-4 Lesefehler nach unbekanntem Ausgang | K, `SPEC-137` Nr. 11 c) (3) | Deaktivieren 503, danach scheitert das Lesen der Zuordnungen mit 503: `OUTCOME_UNKNOWN` | grün | Lesefehler geht vor |
| K-5 Lesefehler nach anderem Fehler | K, `TGT-CT-14` fünfter Fall | Deaktivieren 403, eigener Lauf 429, danach scheitert das Lesen vorübergehend: `RETRYABLE`, kein Entzug gesendet. Deaktivieren 429 mit `Retry-After` 60, dann Lesen mit 503 und, eigener Lauf, mit 429 und anderem Wert: `RETRYABLE` mit 60 s | grün | Frühere Abweisung geht dem Lesefehler vor; Lesefehler ersetzt den früheren vorübergehenden Fehler |
| K-6 `STOP` nach unbekanntem Ausgang | K, `TGT-CT-14` vierter Fall | Je eigener Lauf Deaktivieren 503 und Deaktivieren 429, Rolle 503; danach `STOP`: `STOPPED`, `failure` nennt `OUTCOME_UNKNOWN`, kein weiterer schreibender Aufruf | rot | `failure` bleibt leer |
| K-7 `STOP` ohne unbekannten Ausgang | K, `TGT-CT-14` vierter Fall | `STOP` beim ersten Aufruf, nach 429 und nach 403: `STOPPED` ohne `failure` | grün | `STOPPED` nennt jeden früheren Fehler |
| K-8 Dauerhafter Lesefehler | K, `SPEC-137` Nr. 11 c) (3) | Deaktivieren 503, eigener Lauf 429, danach scheitert das Lesen der Zuordnungen mit 403: `OUTCOME_UNKNOWN` bzw. `RETRYABLE`, nie `PERMANENT` | grün | Dauerhafter Lesefehler geht vor |
| K-9 Anmeldung fehlt danach | K, `SPEC-137` Nr. 11 c) (3) und d) | Deaktivieren 503, eigener Lauf 429, danach antwortet das Ziel auf den nächsten Entzug zweimal mit 401: `OUTCOME_UNKNOWN` bzw. `RETRYABLE`, kein weiterer Entzug gesendet. Eigener Lauf mit einer Weiterleitung auf `http` statt 401 (`TRANSPORT_NOT_SECURED`): ebenso | rot | `CREDENTIALS_INVALID` geht vor; `TRANSPORT_NOT_SECURED` geht vor; allein der unbekannte Ausgang geht vor |
| K-10 `Retry-After` bei 5xx | K, `SPEC-166`, `SPEC-137` Nr. 11 c) (3) | 503 mit und ohne `Retry-After` und 429 mit 90 s, beide Reihenfolgen: `OUTCOME_UNKNOWN` allein mit dem Wert des 503. Das Lesen des Istzustands mit 503 nennt sein `Retry-After` | rot | 5xx ohne `Retry-After`; `Retry-After` des 429 am unbekannten Ausgang |
| W-1 Rang im Auftrag | W, `SPEC-137` Nr. 11 c) (3) | Zwei Entzüge, einer vorübergehend, einer unbekannt, je Reihenfolge ein Lauf: `RECONCILING` mit `outcomeUnknown` | grün, sobald das Double den Rang der Spezifikation meldet | Double meldet den vorübergehenden Fehler: `RETRYABLE` |
| W-2 Verspäteter Entzug | W, `SPEC-225` Nr. 3 b) | Wie W-1; eine neue Sollversion erteilt das Recht wieder, bevor der frühere Entzug wirkt. Der neue Auftrag wartet. Der Entzug wirkt vor dem klärenden Lesen, eigener Lauf im offenen Sichtbarkeitsfenster: Der frühere Auftrag endet `DISCARDED`, der neue ordnet zu, das Recht besteht am Schluss | wie W-1 | Wie W-1: Der frühere Auftrag wird sofort verworfen, der neue endet ohne Schreiben, das Recht fehlt am Schluss |
| W-3 `STOPPED` nach gesendetem Aufruf | W, `SPEC-450` Nr. 6 b) und g) | `STOPPED` mit `OUTCOME_UNKNOWN` und, eigener Lauf, ohne `failure`: `RECONCILING` mit `outcomeUnknown`; der nächste Lauf liest zuerst | grün | `STOPPED` führt immer nach `RETRYABLE` und setzt `outcomeUnknown` zurück |
| W-4 Überholt während des Aufrufs | W, `SPEC-450` Nr. 6 b), `SPEC-225` Nr. 3 b) | Die neue Sollversion entsteht zwischen zwei Entzügen, der erste endete unbekannt; `beforeWrite` liefert deshalb `STOP`: Der Auftrag wird nicht verworfen, bevor das Lesen ihn klärt; Ausgang wie W-2 | grün | wie W-3 |
| W-5 `STOPPED` ohne gesendeten Aufruf | W, `SPEC-450` Nr. 6 g) | `STOP` vor dem ersten schreibenden Aufruf: `RETRYABLE`, kein Versuch gezählt. Eine Ausnehmung, die zwischen zwei Entzügen entsteht, nach unbekanntem erstem: `RECONCILING`, nicht ihr Grund | grün | Jedes `STOPPED` führt nach `RECONCILING`; Grund der Ausnehmung geht vor |
| T-1 Siebter Fall im Testkit | T, `TGT-CT-14` siebter Fall | Zwei Entzüge, `RETRYABLE` und `OUTCOME_UNKNOWN`, beide Reihenfolgen: `OUTCOME_UNKNOWN`, danach sendet die Wiederholung, was fehlt. Keycloak: am echten Ziel grün | Fall fehlt | Defekt `TRANSIENT_HIDES_UNKNOWN` |
| T-2 Vierter Fall im Testkit | T, `TGT-CT-14` vierter Fall | Das Deaktivieren endet mit unbekanntem Ausgang, danach liefert `beforeWrite` `STOP`: `STOPPED`, `failure` nennt `OUTCOME_UNKNOWN`, kein weiterer schreibender Aufruf; die Wiederholung sendet, was fehlt. Eigener Lauf mit vorübergehendem Fehler vor `STOP`: `STOPPED` ohne `failure`. Keycloak: am echten Ziel grün | Fall fehlt; das Double liefert `STOPPED` ohne `failure` | Defekte `STOPPED_HIDES_UNKNOWN` und, im eigenen Lauf, `STOPPED_NAMES_ANY_FAILURE`; am echten Ziel die Mutation aus K-6 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-137` Nr. 11 c) (2): übrige Entzüge gehen dennoch raus; `STOP` endet mit `STOPPED` | K-1, K-2, K-6; Bestand (erster bis vierter Fall) |
| `SPEC-137` Nr. 11 c) (3) Satz 1: Rang der Ausgänge | K-1, K-2, K-3, T-1; W-1 |
| `SPEC-137` Nr. 11 c) (3): Lesefehler danach, vorübergehend; dauerhaft | K-4, K-5; K-8 |
| `SPEC-137` Nr. 11 c) (3) mit d): fehlende Verbindung oder Anmeldung danach | K-9 |
| `SPEC-137` Nr. 11 c) (3), `SPEC-166`: `reasonCode` und `retryAfter` allein vom bestimmenden Fehler | K-3, K-5, K-10 |
| `SPEC-137` Nr. 11 c) (3), Lesen vor dem dauerhaften Ende | unverändert; `PROV-E2E-022` im Bestand |
| `SPEC-137` Nr. 11 c) (4): Wiederholung liest zuerst | K-1, W-3 |
| `SPEC-137` Nr. 11 e): keine neuen Rechte | K-1, K-2 |
| `SPEC-450` Nr. 6 b): `failure` bei `STOPPED` | K-6, K-7, T-2; W-3 |
| `SPEC-450` Nr. 6 g): Folge von `STOPPED` am Auftrag | W-3 bis W-5, ohne Änderung am Worker |
| `SPEC-450` Nr. 10, `TGT-CT-14` vierter und siebter Fall | K-1, K-2, K-6, K-7, T-1, T-2 |
| Fitness Function von [ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md), `TGT-CT-14` | K-1, K-6, T-1, T-2 in `make test`; die Fälle der Bibliothek tragen slice-678 und slice-660 |
| Fitness Function von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | Läufe nach §2; kein eigener Fall |

**Zustandsraum:**

| Achse | Stände |
|---|---|
| Ausgang je Entzug | angenommen · abgewiesen · vorübergehend · unbekannt; Paare in beiden Reihenfolgen (K-1, dritter Fall), alle drei Fehler in allen sechs (K-2) |
| Danach | alle Entzüge gesendet · Lesen scheitert vorübergehend (K-4, K-5) · dauerhaft (K-8) · Anmeldung oder gesicherte Verbindung fehlt (K-9) · `STOP` (K-6, K-7) |
| Grund des `STOP` | Lease (W-3) · Überholung (W-4) · Ausnehmung (W-5) |
| Neue Sollversion | keine · nach dem Aufruf (W-2) · während des Aufrufs (W-4) |
| Wirkung des unbekannten Entzugs | keine · vor dem klärenden Lesen · im Sichtbarkeitsfenster; danach: nicht hier (§1) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Das
[Startreview](../../../reviews/2026-12-23-plan-slice-680-review.md) hat den Plan gegen die Spezifikation und den Bestand
auf `main` gelesen; seine Befunde F-1 und F-2 sind eingetragen.

**Start** (`next` → `in-progress`):
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) liegt in `done/`; so
ist die Reihenfolge der Läufe festgelegt. Die Klarstellung zu `SPEC-137` Nr. 11 c) (3), `SPEC-166` und `SPEC-220` Nr. 5
c) vom 2026-12-23 liegt auf `main`. Kein Slice in `in-progress/` nennt in §3 `open-iam-provisioning`, den
Keycloak-Connector oder `open-iam-testing`. Der Operator hat den Bau am 2026-12-23 freigegeben. W016, die W4-Closure und
slice-541 sind keine Bedingung.

**Bindung nach außen:** in `done/`, bevor
[slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Rang verlangt eine Änderung an
  `open-iam-api` oder an einem zweiten Connector; dann trägt ein eigener Slice diesen Teil.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Berührung mit laufenden Slices, geprüft am 2026-12-23: slice-302 und slice-617 ändern auf ihren
  Zweigen weder den Connector noch `open-iam-provisioning` noch `open-iam-testing`; der Plan von slice-650 nennt keines
  davon. Gemeinsam sind allein
  `docs/developer/spec-abdeckung.md` und `stempel/`; beide entstehen nach dem letzten Merge von `main` neu. —
  **Ausgang:** bei der Closure.
- Eine Wirkung nach dem klärenden Lesen und außerhalb des Sichtbarkeitsfensters bleibt bis slice-660 möglich (§1).
  — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
