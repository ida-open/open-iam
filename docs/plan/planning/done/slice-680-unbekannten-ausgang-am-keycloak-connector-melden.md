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
[Startreview](../../../reviews/2026-12-23-plan-slice-680-review.md). Vor dem Bau wichen drei Stellen des Connectors von
der Spezifikation ab; die erste und die dritte verloren den unbekannten Ausgang, die zweite verschwieg ihn:

- `Collected.outcome()` in `Rejections.kt` nahm den ersten Fehler, der nicht dauerhaft ist. Endete zuerst ein Entzug mit
  429 (vorübergehend) und danach einer mit 503 (unbekannt), meldete der Connector `RETRYABLE`. In umgekehrter
  Reihenfolge stimmte das Ergebnis. Bestätigt auch im
  [Review zu ADR-0188](../../../reviews/2026-12-23-adr-0188-review.md).
- `KeycloakTarget.apply` lieferte nach `STOP` `STOPPED` ohne `failure`, auch wenn vorher ein Aufruf unbekannt endete.
  Das wich von `SPEC-450` Nr. 6 b) ab. Am Worker hatte es keine Folge: Er geht nach jedem gesendeten Aufruf
  mit `RECONCILING` weiter und liest zuerst. Der Adapter aus slice-660 braucht die Angabe.
- `Collected.record` in `Rejections.kt` warf `CREDENTIALS_INVALID` und `TRANSPORT_NOT_SECURED` sofort weiter. Endete
  vorher ein Entzug unbekannt oder vorübergehend, meldete der Connector dennoch `PERMANENT`, und der Auftrag blieb
  nicht offen. Die Klarstellung vom 2026-12-23 (`SPEC-137` Nr. 11 c) (3)) gibt dem früheren Ausgang den Vorrang.

Beim Bau kam eine vierte Stelle am selben Ergebnis hinzu: `KeycloakTarget.check` verwarf das `Retry-After` einer
Antwort mit 5xx. `SPEC-166` verlangt es für jede Antwort, auch bei unbekanntem Ausgang und nicht lesbarem Istzustand;
bestimmt ein 503 das Ergebnis, ist es nach `SPEC-137` Nr. 11 c) (3) sein Wert. Der Slice schließt sie mit (K-10).

Das [Review](../../../reviews/2026-12-23-slice-680-review.md) (F-2) nennt eine fünfte Stelle: Der Connector wertete die
Größe und den Text einer Antwort vor ihrem Status. Ein 503 mit mehr als 4 MiB auf einen Entzug wurde `PERMANENT`, ein
angenommener Entzug mit unlesbarem Text galt als abgewiesen. Der Slice schließt sie mit (K-11).

**Folge der ersten Stelle:** Der Auftrag galt als geklärt. Eine neue Sollversion, die das Recht wieder erteilt, verwarf
ihn sofort, fand die Zuordnung noch vor und endete `VERIFIED`. Wirkte der frühere Entzug danach, fehlte das neu erteilte
Recht. Ein Zugang öffnete sich nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreibsperre mit Frist nach unbekanntem Ausgang (`SPEC-677` Nr. 3) — sie entsteht mit der Bibliothek;
  [slice-674](../open/slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md), für `iam`
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
  Bis dahin schützt das klärende Lesen, bei einem Ziel mit verzögerter Sichtbarkeit auch deren Fenster; eine Wirkung
  danach bleibt möglich.
- Adapter auf die Bibliothek und derselbe Rang dort (U-50, U-55) —
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); die Fälle von hier laufen dort als
  Bestand weiter.
- `STOP` aus `lockShared` (`TGT-CT-13` zweiter Lauf) — Keycloak sperrt keine gemeinsamen Zielobjekte; slice-660 (U-56).
- Der Abbruch selbst bei fehlender Anmeldung oder ungesicherter Verbindung — `SPEC-137` Nr. 11 d): Danach geht kein
  weiterer Entzug hinaus, und ohne früheren unbekannten oder vorübergehenden Ausgang bleibt das Ergebnis, wie es ist.
  Hier ändert sich allein der Rang (K-9).
- Frist über den ganzen Aufruf samt Text der Antwort (F-5 des Reviews, `SPEC-163`) — Bestand, den der Diff nicht
  berührt; [slice-714](../in-progress/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md).
- `Retry-After` eines Versuchs, der mit `STOPPED` endet (F-3 des Reviews) — der Worker wertet es nicht aus, und er
  bleibt hier unverändert; slice-660 (U-71).
- Änderung am Worker (`OrderProcessor.kt`, `OrderStateMachine.kt`) — er verhält sich nach beiden Ergebnissen richtig;
  W-3 bis W-5 halten es.
- Änderung an `open-iam-api` — `ProvisioningResult.failure` und `OUTCOME_UNKNOWN` bestehen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Rang am Connector:** Von mehreren gescheiterten Entzügen meldet der Keycloak-Connector den ersten mit
      unbekanntem Ausgang, sonst den ersten vorübergehenden, sonst die erste Abweisung; K-1 bis K-5, K-8 bis K-11,
      W-1 und W-2 sind grün, ihre Mutationen rot.
- [x] **`STOP` nach unbekanntem Ausgang:** `STOPPED` nennt ihn in `failure`; K-6 und K-7 sind grün, ihre
      Mutationen rot. Der Worker bleibt unverändert; W-3 bis W-5 halten sein Verhalten.
- [x] **Testkit:** `TGT-CT-14` führt den vierten und den siebten Fall für jeden Connector; T-1 und T-2 sind grün, ihre
      Defekte rot.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [x] Rot vor Grün: K-1 (429 vor 503), K-6, K-9, K-10 und K-11 laufen zuerst gegen den unveränderten Hauptquelltext und
      sind rot; §7 nennt Commit und Ausgabe.
- [x] Bestand: Kein Fall entfällt oder zieht um (`make umzugsbilanz`). Die übrigen Fälle von `TGT-CT-14`, `PROV-E2E-019`
      und `PROV-E2E-022` bleiben grün; angepasst wird allein, was den bisherigen Rang des Doubles festhielt.
- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [x] Integration (`SPEC-542` Anm. 10 Nr. 6 a)): Hauptquelle und Quellsatz `integration` des Connectors ändern sich, der
      Stempel `integration-open-iam-connector-keycloak-jdk21` wird ungültig. Der Implementer fährt
      `make integration-test` am Stand der Verifikation und committet die Stempel; `make stempel-check` nennt danach
      keine Einheit ohne gültigen Stempel.
- [x] E2E (`SPEC-542` Anm. 10 Nr. 7): Der Diff ändert keinen Auslöser, die Closure schuldet kein E2E-Target. §7 belegt
      es mit `git diff --name-only` gegen `main`. Kommt doch ein Auslöser hinzu, laufen alle E2E-Targets nach Nr. 6 b).
- [x] `make gates` grün: Exit 0 auf `ee5ab79a9`; auf `main` Exit 0 auf `efe27d895`, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Doku: Kein öffentlicher Vertrag ändert sich; das KDoc der geänderten Stellen nennt den neuen Rang.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/Rejections.kt` | update | `outcome()` und `outcome(read)`: Rang nach `SPEC-137` Nr. 11 c) (3); `record`: Vor dem Abbruch ohne Anmeldung oder gesicherte Verbindung geht ein früherer unbekannter oder vorübergehender Ausgang vor (K-9); dazu die Auskunft über einen unbekannten Ausgang für `STOPPED` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | `apply` nennt bei `STOPPED` nach einem unbekannten Ausgang `failure` mit `OUTCOME_UNKNOWN` (`SPEC-450` Nr. 6 b)); eine Antwort mit 5xx behält ihr `Retry-After` (K-10); der Status gilt vor dem Text, den der Connector allein bei 2xx auf einen lesenden Aufruf liest (K-11) |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetOutcomeTest.kt` | neu | K-1 bis K-11; eigene Klasse, weil `KeycloakTargetKindsTest` sonst `MAX_LINES_PER_CLASS` (`make solid-check`) überschreitet |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetKindsTest.kt`, `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TargetKindsBase.kt` | update, neu | Der vierte Fall erhält die Prüfung von `failure`; den gemeinsamen Aufbau der beiden Klassen trägt `TargetKindsBase` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TargetTestBase.kt` | update | Der Testserver sendet je Antwort ein eigenes `Retry-After` (K-3, K-5, K-10); eine festgelegte Antwort des Token-Endpunkts (K-11) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt` | update | Das Ziel-Double meldet nach demselben Rang und nennt bei `STOPPED` den unbekannten Ausgang; ein Entzug kann verspätet wirken |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/UnknownOutcomeTest.kt` | neu | W-1 bis W-5 |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningTargetContract.kt` | update | T-1 und T-2; `failWrite` in Folge gerufen trifft die nächsten Versuche der Art in dieser Reihenfolge (KDoc, Signatur unverändert); der Hinweis nennt den vierten und den siebten Fall als geführt |
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/MemoryContracts.kt`, `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningTargetCapabilityTest.kt` | update | T-2: Aufbau eines Doubles, das nach den Entzügen deaktiviert, und der Fall, dass es alle Vertragsfälle besteht |
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryProvisioningTarget.kt`, `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/TargetCatalog.kt` | update | Folge von Fehlern je Art; Das Double nennt bei `STOPPED` den unbekannten Ausgang. Defekte `TRANSIENT_HIDES_UNKNOWN`, `STOPPED_HIDES_UNKNOWN` und `STOPPED_NAMES_ANY_FAILURE` mit `TGT-CT-14` als rotem Fall; `IGNORES_STOP` und `IGNORES_STOP_AFTER_FIRST` werden dort ebenfalls rot |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakZiel.kt` | update | Folge von Fehlern je Art für T-1, unbekannter Ausgang vor `STOP` für T-2 am echten Ziel |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel allein aus den Läufen |

Träger K ist der Connector gegen seinen Testserver, W der heutige Worker gegen das Ziel-Double, T das Testkit; alle drei
laufen in `make test`, T zusätzlich am echten Ziel in `make integration-test`. 403 ist eine Abweisung, 429
vorübergehend, 503 auf einen schreibenden Aufruf von unbekanntem Ausgang (`SPEC-220` Nr. 5 c)).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Vor dem Bau | Rote Mutation |
|---|---|---|---|---|
| K-1 Zwei Entzüge | K, `TGT-CT-14` siebter Fall | Rolle 429 und Gruppe 503, eigener Lauf umgekehrt: `FAILED` mit `OUTCOME_UNKNOWN`, beide Entzüge gesendet, keine neue Zuordnung. Die Wiederholung liest zuerst und sendet allein, was noch fehlt | 429 vor 503 rot, umgekehrt grün | Erster nicht dauerhafter Fehler gewinnt; letzter Fehler gewinnt |
| K-2 Drei Entzüge | K, `TGT-CT-14` siebter Fall | Deaktivieren, Rolle und Gruppe mit 403, 429 und 503 in allen sechs Reihenfolgen: immer `OUTCOME_UNKNOWN`; `rejectedRevocations` nennt allein die mit 403 | rot, wo 429 vor 503 kommt | Rang hängt von der Stelle der Abweisung ab |
| K-3 Der erste seiner Klasse | K, `SPEC-137` Nr. 11 c) (3) | Zwei Entzüge mit 429, eigener Lauf mit 503, und verschiedenem `Retry-After`: Es gilt das erste, gleich ob es das kleinere oder das größere ist. Zwei Abweisungen: die erste (dritter Fall) | grün; bei 503 rot (K-10) | Letzter der Klasse gewinnt |
| K-4 Lesefehler nach unbekanntem Ausgang | K, `SPEC-137` Nr. 11 c) (3) | Deaktivieren 503, danach scheitert das Lesen der Zuordnungen mit 503: `OUTCOME_UNKNOWN` | grün | Lesefehler geht vor |
| K-5 Lesefehler nach anderem Fehler | K, `TGT-CT-14` fünfter Fall | Deaktivieren 403, eigener Lauf 429, danach scheitert das Lesen vorübergehend: `RETRYABLE`, kein Entzug gesendet. Deaktivieren 429 mit `Retry-After` 60, dann Lesen mit 503 und, eigener Lauf, mit 429 und anderem Wert: `RETRYABLE` mit 60 s | grün | Frühere Abweisung geht dem Lesefehler vor; Lesefehler ersetzt den früheren vorübergehenden Fehler |
| K-6 `STOP` nach unbekanntem Ausgang | K, `TGT-CT-14` vierter Fall | Je eigener Lauf Deaktivieren 503, Deaktivieren 429 und Rolle 503, Deaktivieren 503 und Rolle 429; danach `STOP`: `STOPPED`, `failure` nennt `OUTCOME_UNKNOWN`, kein weiterer schreibender Aufruf | rot | `failure` bleibt leer; `failure` nennt ihn allein als letzten Fehler |
| K-7 `STOP` ohne unbekannten Ausgang | K, `TGT-CT-14` vierter Fall | `STOP` beim ersten Aufruf, nach 429 und nach 403: `STOPPED` ohne `failure` | grün | `STOPPED` nennt jeden früheren Fehler |
| K-8 Dauerhafter Lesefehler | K, `SPEC-137` Nr. 11 c) (3) | Deaktivieren 503, eigener Lauf 429, danach scheitert das Lesen der Zuordnungen mit 403: `OUTCOME_UNKNOWN` bzw. `RETRYABLE`, nie `PERMANENT` | grün | Dauerhafter Lesefehler geht vor |
| K-9 Anmeldung fehlt danach | K, `SPEC-137` Nr. 11 c) (3) und d) | Deaktivieren 503, eigener Lauf 429, danach antwortet das Ziel auf den nächsten Entzug zweimal mit 401: `OUTCOME_UNKNOWN` bzw. `RETRYABLE`, kein weiterer Entzug gesendet. Eigener Lauf mit einer Weiterleitung auf `http` statt 401 (`TRANSPORT_NOT_SECURED`): ebenso | rot | `CREDENTIALS_INVALID` geht vor; `TRANSPORT_NOT_SECURED` geht vor; allein der unbekannte Ausgang geht vor |
| K-10 `Retry-After` bei 5xx | K, `SPEC-166`, `SPEC-137` Nr. 11 c) (3) | 503 mit und ohne `Retry-After` und 429 mit 90 s, beide Reihenfolgen: `OUTCOME_UNKNOWN` allein mit dem Wert des 503. Das Lesen des Istzustands mit 503 nennt sein `Retry-After` | rot | 5xx ohne `Retry-After`; `Retry-After` des 429 am unbekannten Ausgang |
| K-11 Status vor Text | K, `SPEC-135`, `SPEC-137` Nr. 11 c) (3) | Entzug mit Text über 4 MiB und 503, 429, 403 und 200, 200 mit Text, der kein JSON ist: `OUTCOME_UNKNOWN`, `RETRYABLE`, `INSUFFICIENT_RIGHTS`, zweimal angenommen; `rejectedRevocations` nennt allein den mit 403. 401 mit solchem Text erneuert das Token. Anlage mit 201 und solchem Text liefert die Kennung. Lesen und Token mit 503 und solchem Text: `RETRYABLE`; Lesen mit 200 und solchem Text: `OPERATION_REJECTED` | rot, außer Lesen mit 200 | Größe vor Status; Text eines schreibenden Aufrufs wird gelesen; Grenze entfällt beim Lesen |
| W-1 Rang im Auftrag | W, `SPEC-137` Nr. 11 c) (3) | Zwei Entzüge, einer vorübergehend, einer unbekannt, je Reihenfolge ein Lauf: `RECONCILING` mit `outcomeUnknown` | grün, sobald das Double den Rang der Spezifikation meldet | Double meldet den vorübergehenden Fehler: `RETRYABLE` |
| W-2 Verspäteter Entzug | W, `SPEC-225` Nr. 3 b) | Wie W-1; eine neue Sollversion erteilt das Recht wieder, bevor der frühere Entzug wirkt. Der neue Auftrag wartet. Der Entzug wirkt vor dem klärenden Lesen, eigener Lauf im offenen Sichtbarkeitsfenster: Der frühere Auftrag endet `DISCARDED`, der neue ordnet zu, das Recht besteht am Schluss | wie W-1 | Wie W-1: Der frühere Auftrag wird sofort verworfen, der neue endet ohne Schreiben, das Recht fehlt am Schluss |
| W-3 `STOPPED` nach gesendetem Aufruf | W, `SPEC-450` Nr. 6 b) und g) | `STOPPED` mit `OUTCOME_UNKNOWN` und, eigener Lauf, ohne `failure`: `RECONCILING` mit `outcomeUnknown`; der nächste Lauf liest zuerst | grün | `STOPPED` führt immer nach `RETRYABLE` und setzt `outcomeUnknown` zurück |
| W-4 Überholt während des Aufrufs | W, `SPEC-450` Nr. 6 b), `SPEC-225` Nr. 3 b) | Die neue Sollversion entsteht zwischen zwei Entzügen, der erste endete unbekannt; `beforeWrite` liefert deshalb `STOP`: Der Auftrag wird nicht verworfen, bevor das Lesen ihn klärt; Ausgang wie W-2 | grün | wie W-3 |
| W-5 `STOPPED` ohne gesendeten Aufruf | W, `SPEC-450` Nr. 6 g) | `STOP` vor dem ersten schreibenden Aufruf: `RETRYABLE`, kein Versuch gezählt. Eine Ausnehmung, die zwischen zwei Entzügen entsteht, nach unbekanntem erstem: `RECONCILING`, nicht ihr Grund | grün | Jedes `STOPPED` führt nach `RECONCILING`; Grund der Ausnehmung geht vor |
| T-1 Siebter Fall im Testkit | T, `TGT-CT-14` siebter Fall | Zwei Entzüge, `RETRYABLE` und `OUTCOME_UNKNOWN`, beide Reihenfolgen: `OUTCOME_UNKNOWN`, danach sendet die Wiederholung, was fehlt. Keycloak: am echten Ziel grün | Fall fehlt | Defekt `TRANSIENT_HIDES_UNKNOWN` |
| T-2 Vierter Fall im Testkit | T, `TGT-CT-14` vierter Fall | Der erste von zwei Entzügen einer Zuordnung endet mit unbekanntem Ausgang, danach liefert `beforeWrite` `STOP`: `STOPPED`, `failure` nennt `OUTCOME_UNKNOWN`, kein weiterer schreibender Aufruf; die Wiederholung sendet, was fehlt. Eigener Lauf mit vorübergehendem Fehler vor `STOP`: `STOPPED` ohne `failure`. Ein Double, das zuletzt deaktiviert, besteht alle Fälle. Keycloak: am echten Ziel grün | Fall fehlt; das Double liefert `STOPPED` ohne `failure` | Defekte `STOPPED_HIDES_UNKNOWN` und, im eigenen Lauf, `STOPPED_NAMES_ANY_FAILURE`; Fehler auf dem Deaktivieren: das Double, das zuletzt deaktiviert, wird rot; am echten Ziel die Mutation aus K-6 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-137` Nr. 11 c) (2): übrige Entzüge gehen dennoch raus; `STOP` endet mit `STOPPED` | K-1, K-2, K-6; Bestand (erster bis vierter Fall) |
| `SPEC-137` Nr. 11 c) (3) Satz 1: Rang der Ausgänge | K-1, K-2, K-3, T-1; W-1 |
| `SPEC-137` Nr. 11 c) (3): Lesefehler danach, vorübergehend; dauerhaft | K-4, K-5; K-8 |
| `SPEC-137` Nr. 11 c) (3) mit d): fehlende Verbindung oder Anmeldung danach | K-9 |
| `SPEC-137` Nr. 11 c) (3), `SPEC-166`: `reasonCode` und `retryAfter` allein vom bestimmenden Fehler | K-3, K-5, K-10 |
| `SPEC-135`: Klasse je Antwort nach ihrem Status | K-11; Bestand |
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
  **Ausgang:** entfallen. Beide Slices liegen auf `main`, und nach dem letzten Merge sind Matrix und Stempel gültig.
- Eine Wirkung nach dem klärenden Lesen und außerhalb des Sichtbarkeitsfensters bleibt bis slice-660 möglich (§1).
  — **Ausgang:** eingetreten als Grenze des gebauten Stands, übergeben an slice-660 (Schreibsperre mit Frist).
- Die Zeitgrenze eines Aufrufs endet mit den Kopfzeilen der Antwort; bleibt der Text aus, wartet der Connector, bis das
  Ziel die Verbindung schließt (F-5 des Reviews, Bestand).
  Träger: [slice-714](../in-progress/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md).
  — **Ausgang:** eingetreten, übergeben an slice-714; das Review hat es gemessen.
- Nach `STOPPED` mit unbekanntem Ausgang wertet der Worker das `Retry-After` des Ziels nicht aus (F-3 des Reviews).
  Träger: [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-71).
  — **Ausgang:** eingetreten, übergeben an slice-660 (U-71).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Closure, 2026-12-23.** Endet ein Entzug am Keycloak-Ziel mit unbekanntem Ausgang, meldet der Connector das vor jedem
anderen Fehler und auch nach `STOP`. Der Auftrag liest dann zuerst, bevor ein neuerer beginnt.

- **Was hat funktioniert:** Das Startreview nahm die geplante Änderung am Worker heraus, weil er sich schon richtig
  verhielt; W-3 bis W-5 halten das jetzt. Jeder Fehler des Connectors war vor der Korrektur als roter Fall belegt.
- **Was ging anders als geplant:**
  - Zwei Stellen kamen hinzu: das verworfene `Retry-After` bei 5xx (K-10) und die Größe der Antwort vor ihrem Status
    (K-11, F-2 des Reviews).
  - F-1: Der neue vierte Fall von `TGT-CT-14` wies ein Ziel ab, das zuletzt deaktiviert. Er lässt die Reihenfolge der
    Entzüge jetzt frei.
  - V-1: In K-6 fehlte der Lauf, in dem auf den unbekannten Ausgang noch ein anderer Fehler folgt (`f051a9fec`).
- **Berichte:** [Startreview](../../../reviews/2026-12-23-plan-slice-680-review.md): 1 HIGH, 1 LOW, eingearbeitet.
  [Review](../../../reviews/2026-12-23-slice-680-review.md) mit Nachschau: 2 MEDIUM, 1 LOW, 1 INFO, dann 1 MEDIUM aus
  dem Bestand (F-5); F-1, F-2 und F-4 behoben, F-3 und F-5 übergeben.
  [Verifikation](../../../reviews/2026-12-23-slice-680-verifikation.md): bestätigt, 2 LOW, behoben mit `f051a9fec` und
  `c3ce27df5`.
- **Läufe zur Closure:** `make spec-abdeckung` nach dem letzten Merge von `main`, auf `6ddd38629`: Exit 0, 0 Befunde,
  Matrix unverändert, alle 53 Einheiten übernommen. Dort nennt auch `tools/repo/stempel.sh check`, die Prüfung von
  `make stempel-check`, keine Einheit ohne gültigen Stempel. Der Merge brachte allein zwei Pläne unter `docs/`.

  Der Lauf `make gates` auf `main` nach dem Merge endete auf `efe27d895` mit Exit 0, vor dem Push.
- **Lerneintrag, neuer Sensor:** `TGT-CT-14` prüft im Testkit für jeden Connector, dass ein unbekannter Ausgang weder
  hinter einem anderen Fehler noch hinter `STOP` verschwindet. Dazu gehört ein zweites Double mit anderer, ebenfalls
  zulässiger Reihenfolge: Es wird rot, wenn ein Vertragsfall das Verhalten eines einzelnen Ziels voraussetzt.
- **Beobachtungs-Register:** neu
  [Ziel im Vertragsfall](../observations/BEO-ALL/vertragsfall-verlangt-verhalten-eines-ziels/evidence/slice-680.md)
  (F-1). Belege zu
  [Port-Vertrag verletzt](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-680.md)
  (F-2),
  [Frist deckt nur einen Teil](../observations/BEO-ALL/frist-deckt-nur-einen-teil-des-weges/evidence/slice-680.md)
  (F-5),
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-680.md) (V-1) und
  [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-680.md) (V-2).
- **Folge-Slices:** [slice-714](../in-progress/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md)
  (F-5) und
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (F-3 als U-71, Schreibsperre).
- **Risiken aus §6:** eines entfallen, drei eingetreten und übergeben; Begründung dort.

Die drei Paarungen prüft die nächste Wellen-Closure.

### Belege des Baus

**Rot vor Grün:** Commit `7b1fb5e7f` trägt die Fälle des Connectors bei unverändertem Hauptquelltext; dort sind neun
Fälle rot, der Bestand sonst grün:

| Zelle | Ausgabe |
|---|---|
| K-1 | „Rolle 429, Gruppe 503 ==> expected: <OUTCOME_UNKNOWN> but was: <RETRYABLE>“ |
| K-2 | „[403, 429, 503] ==> expected: <OUTCOME_UNKNOWN> but was: <RETRYABLE>“ |
| K-6 | „expected: <(STOPPED, OUTCOME_UNKNOWN)> but was: <(STOPPED, null)>“, ebenso zwei Fälle des Bestands |
| K-9 | „503, Weiterleitung false ==> expected: <OUTCOME_UNKNOWN> but was: <PERMANENT>“ |
| K-10 | „503 mit 40 s, zuerst: true ==> expected: <PT40S> but was: <null>“; ebenso die Teile mit 503 in K-3 und K-4 |

Für die Befunde F-1 und F-2 des Reviews trägt Commit `431327e36` die Fälle bei unverändertem Hauptquelltext; dort sind
fünf Fälle rot, der übrige Connector grün:

| Zelle | Ausgabe |
|---|---|
| K-11 Entzug | „503 ==> expected: <OUTCOME_UNKNOWN> but was: <PERMANENT>“ |
| K-11 Token nach 401 | „expected: <ACCEPTED> but was: <FAILED>“ |
| K-11 Anlage | „expected: <(ACCEPTED, u-neu, null)> but was: <(FAILED, null, …OPERATION_REJECTED…)>“ |
| K-11 Lesen | „expected: <(RETRYABLE, PT45S)> but was: <(PERMANENT, null)>“ |
| T-2 Double, das zuletzt deaktiviert | „TGT-CT-14 (memory): STOP nach OUTCOME_UNKNOWN: FAILED (…), erwartet STOPPED …“ |

**Mutationen:** auf Commit `8e6b452e2` in einer Wegwerfkopie, die mit † auf `c167b0722`, die mit ‡ auf `4837871d1`. Alle
sind rot, je mit diesen Fällen (Testklasse `KeycloakTargetOutcomeTest` für K, `UnknownOutcomeTest` für W). Die Fälle K
standen auf `8e6b452e2` noch in `KeycloakTargetKindsTest`; ihr Text ist seither unverändert, allein die Klasse ist neu:

| Mutation | Rote Fälle, neben weiteren |
|---|---|
| K-1, K-2: erster nicht dauerhafter Fehler gewinnt | „… vorübergehend aus und danach einer unbekannt …“, „… in jeder Reihenfolge der unbekannte Ausgang“ |
| K-1: letzter Fehler gewinnt | „… unbekannt aus und danach einer vorübergehend …“ |
| K-2: Rang hängt von der Stelle der Abweisung ab | „… in jeder Reihenfolge der unbekannte Ausgang“ |
| K-3: letzter der Klasse, letzte Abweisung gewinnt | „von zwei Entzügen derselben Klasse gilt der erste …“; „… ist das Ergebnis die erste Abweisung“ |
| K-4: Lesefehler geht unbekanntem Ausgang vor | „scheitert das Lesen nach einem unbekannten Ausgang …“ |
| K-5: Abweisung geht Lesefehler vor; Lesefehler ersetzt vorübergehenden | „scheitert das Lesen nach einer Abweisung …“; „… nach einem vorübergehenden Fehler …“ |
| K-6: `failure` bleibt leer | „… nach einem unbekannten Ausgang STOP, nennt STOPPED ihn“ |
| K-6: `failure` nennt den unbekannten Ausgang allein als letzten Fehler, auf `f051a9fec` | „… nach einem unbekannten Ausgang STOP, nennt STOPPED ihn“, dritter Lauf |
| K-7: `STOPPED` nennt jeden früheren Fehler | „… STOP ohne unbekannten Ausgang, nennt STOPPED keinen Fehler“ |
| K-8: dauerhafter Lesefehler geht vor | „scheitert das Lesen nach einem unbekannten Ausgang …“, „… nach einem vorübergehenden Fehler …“ |
| K-9: jeder der beiden Gründe geht vor; allein der unbekannte Ausgang geht vor | „fehlt danach die Anmeldung oder die gesicherte Verbindung …“ |
| K-10: 5xx ohne `Retry-After`, eigener Lauf allein beim Lesen †; `Retry-After` des 429 | „das Retry-After des Ergebnisses ist das des unbekannten Ausgangs …“ |
| K-11: Größe vor Status, am Aufruf und am Token ‡ | „die Klasse eines Entzugs folgt dem Status …“, „ein 401 mit zu langem Text …“, „die Anlage liefert die Kennung …“; „beim Lesen gilt die Grenze …“ |
| K-11: Text eines schreibenden Aufrufs, der Anlage wird gelesen ‡ | „die Klasse eines Entzugs folgt dem Status …“; „die Anlage liefert die Kennung …“ |
| K-11: Grenze entfällt beim Lesen ‡ | „beim Lesen gilt die Grenze …“ |
| W-1, W-2: Double meldet den vorübergehenden Fehler | „gehen zwei Entzüge vorübergehend und unbekannt aus …“, „wirkt ein Entzug … erst nach der neuen Sollversion …“ |
| W-3, W-4: `STOPPED` führt immer nach `RETRYABLE` | „STOPPED nach einem Entzug …“, „eine neue Sollversion zwischen zwei Entzügen …“ |
| W-5: jedes `STOPPED` nach `RECONCILING`; Grund der Ausnehmung geht vor | „STOPPED vor dem ersten schreibenden Aufruf …“; „eine Ausnehmung nach einem Entzug …“ |
| T-1, T-2: Defekte des Doubles | `TGT-CT-14` je Defekt rot, gehalten von `TargetCatalog.kt` in `make test` |
| T-2: Fehler auf dem Deaktivieren ‡ | „ein Double, das nach den Entzuegen deaktiviert, besteht alle Faelle“; die Zählung der Wiederholung färbt auch das gewöhnliche Double, allein der Fall ist auf `431327e36` rot |
| T-1, T-2 am echten Ziel: Mutationen aus K-1 † und K-6 ‡ | `TGT-CT-14` in `make integration-test-open-iam-connector-keycloak` |

**Läufe:** `make test`, `make contract-test`, `make integration-test` und `make spec-abdeckung` mit Exit 0 auf
`4e9afcdee`, nach dem Merge von `main` (`8b5bab548`); `make gates` mit Exit 0 auf `ee5ab79a9`
(Umzugsbilanz: kein Fall bilanzpflichtig).

**E2E:** `git diff --name-only 8b5bab548`, zur Closure erneut gegen `main` (`ac7c96fcc`), nennt keine Datei unter
`referenzanwendung/`, `referenzanwendung-typen/`, `tools/repo/` oder im Rahmen;
kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
