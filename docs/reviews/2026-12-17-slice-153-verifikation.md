# Verifikation zu Slice 153 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Plan und Spezifikation (Modul 11), kein Code-Review.

**Gegenstand:** `slice-153`, Zweig `slice-153`, Prüfstand `080a8c615`. Der Stand enthält den Merge von `main` in den
Zweig (`774b921d8`, Vorgänger auf `main` `2271acea1`). `gates-passed.head` nennt `080a8c615`. Der Diff gegen `main`
ändert die Dateien aus der Tabelle in §3 und dazu Stempel und die zwei Berichte des Code-Reviews.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-153` §1 bis §6 mit den Listen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und „Fall → Ziel“, dazu der
  [Code-Review](2026-12-17-slice-153-review.md) und die [Nachschau](2026-12-17-slice-153-review-2.md).
- Die Vorgänger `slice-139` (Herkunft) sowie die Träger `slice-463`, `slice-304`, `slice-248`, `slice-078` und
  `slice-289` in `open/`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- [ADR-0058](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `SPEC-429` Nr. 4, 6 und 11 e) bis i), `SPEC-454` Nr. 1 bis 12 e), `SPEC-491` Nr. 1 bis 5, `SPEC-124`, `SPEC-166`,
  `SPEC-542` Anm. 10 Nr. 7, `SPEC-513` Anm. 6 Nr. 3. Dazu die Katalogzeilen `REG-E2E-018`, `SEC-93`, `SEC-95` und
  `E2E-040`.
- Hauptquelltext: `BrokerMessageIntake.receiveAdmitted` und `verify`, `ProcessDispatch.run`, `complete` und
  `restore`.
- Die Ablage der Mutationsproben des Implementers aus seiner Sitzung (M1 bis M8c, Q1 bis Q3).

## Abgleich mit der Definition of Done

| Punkt der DoD | Bestätigt | Beleg |
|---|---|---|
| 1 `MSG-CT-15` im Testkit mit den Mitteln des Aufrufers; grün gegen `blf-engine`, rot bei nicht abgewiesenem `type` oder Byte; ohne Mittel nicht bestanden | ja | `MessagingContract.rejectsAlteredMessages` mit dem Mittel `MessagingSubject.pendingIntake`. Die Fallliste von `make spec-abdeckung` führt `Contract MSG-CT-15 messaging memory PASS`. Die rote Sollmenge mit `INTAKE_IGNORES_TYPE` und `INTAKE_IGNORES_BODY` steht in `EngineContractViolationTest` und ist im Stempel von `make test`. Ohne Mittel steht `ERROR` mit „nicht ausführbar“ im Bericht, belegt durch den umbenannten Fall in `EngineContractsTest`. Eigene Mutation V-M1 rot, siehe unten. |
| 2 `REG-E2E-018` und `SEC-95` gegen `ProcessStepPort`, `E2E-040` und `SEC-93` gegen `ProcessInstanceQueryPort`, je gegen `blf-process`, grün; Fehlendes als Lücke | ja | `ProcessStepScenarioTest` läuft gegen `ProcessKernel`, `ProcessInstanceQueryScenarioTest` gegen `ProcessInstanceQueries`, alle Fälle `PASS`. Was mit dem Speicher des Testkits nicht prüfbar ist, steht nicht als bestanden in der Fallliste. Diese Teile führt §3 unter „Benannt statt gebaut“ mit einem Träger, der die Kennung nennt (siehe unten). Eigene Mutation V-M2 rot. |
| 3 Tags, `make spec-abdeckung` Exit 0 ohne Befund, Matrix nach dem letzten Merge | ja | Ein eigener Lauf von `make spec-abdeckung` auf `080a8c615` endet mit Exit 0 und „0 Befunde“, und die Matrix bleibt bytegleich (`git status` leer). Die Matrix aus `6053e0eff` liegt nach dem Merge `774b921d8`. Die Tags sind unten gegen den Rumpf gelesen. |
| `make gates` grün | ja | `gates-passed.head` nennt `080a8c615`, den Prüfstand. |
| Review | ja | Bericht und Nachschau liegen vor. F-1 bis F-4 und F-6 sind geschlossen, kein Finding ist offen. |
| Doku-Update | ja | `harness/sensors/test.md` nennt den Prüfwert-Fall und die Szenarien. Die Zeile von `make test` in `harness/README.md` bleibt in ihrer Form gültig. |
| Closure-Notiz, Register, Risiken aus §6, Paarungen | offen | Gehören an die Closure. §7 trägt „offen bis zur Closure“. Vier Risiken in §6 tragen den Ausgang „bei Closure“, das fünfte trägt „weiter offen“ mit Trägern. |

**DoD gegen „Ausdrücklich NICHT“ und „Benannt statt gebaut“:** Keine Zeile der DoD sagt zu, was eine der beiden
Listen ausschließt. Die DoD nennt also weder Kafka, NATS oder Temporal noch `MSG-E2E-009`, `MSG-E2E-010` oder
`PRC-E2E-001`. Sie nennt auch keine Angleichung von `Process.kt`, keine gleichzeitigen `advance`, nicht
`ARCH-NEG-20`, keinen Teil von `SEC-93` außerhalb des Ports und keine Komposition. Die Grenze aus `slice-139` (Ersatz
des Testkits ist keine Umsetzung, `SPEC-454` Nr. 12 e)) ist gewahrt: Kein Fall dieses Slice läuft gegen
`ScriptedStepPort`.

## Aufbau der Fälle, nachgerechnet

**`MSG-CT-15`** (`SPEC-429` Nr. 11 f), g), i)) wird so aufgebaut:

1. `MemoryEngineContracts.broker` reicht `MemoryPendingIntake` als Mittel.
2. Der Fall hängt mit `forwardTo` die Umsetzung `BrokerMessageIntake` hinter den Ersatz `RecordingIntake`.
3. `ready` prüft den Broker über die Umsetzung, legt so das Abonnement `blf_Pending_Probe_process` an und gibt den
   Empfang frei.
4. `pending()` schreibt eine Zeile `ObjectChanged.v2` in die Outbox des Speichers. Mit dem Prüfwert dieser Zeile
   steht eine Verarbeitung unter ihrer `eventId` an.

Danach läuft der Fall so:

- Die Variante mit `RelationChanged.v2` kommt über `MemoryBroker` an. Der Typ gehört zur Rolle, damit greift
  Nr. 6 nicht. `verify` findet die Spur, und der Digest weicht ab. Ergebnis: `EVENT_MESSAGE_MISMATCH` im Zähler
  `blf.events.rejected` und `ACKNOWLEDGE`. Der Handler läuft nicht, also gibt es keine Wirkung.
- Die Variante mit dem Byte in `body` läuft gleich.
- Die unveränderte Nachricht wird angenommen. Der Handler zählt die Wirkung unter `effect-<eventId>` genau einmal,
  ein weiterer Mismatch entsteht nicht.

Die Orakel entsprechen Nr. 11 f): „ACKNOWLEDGE“ wartet über das Journal je `messageId`, der Mismatch steigt, die
Wirkung ist 0 bzw. genau 1. Unter `INTAKE_IGNORES_TYPE` bzw. `INTAKE_IGNORES_BODY` setzt der Ersatz vor der
Umsetzung den Stand der Outbox ein. Dann stimmt der Digest, die Wirkung entsteht, und der Fall wird `FAIL`. Ohne
Mittel wirft der Fall `ContractError`, und der Bericht führt ihn als `ERROR` (Nr. 11 i), `SPEC-081`).

**`ProcessStepScenarioTest`** (`SPEC-454` Nr. 3, 4, 8 und 10; `REG-E2E-018`, `SEC-95`):

- *Backoff.* Der erste `advance` scheitert mit `evaluationFails`. Ergebnis `WAIT`, `step_attempts` 1, Schritt
  `check`. Bei `START+1 ms` liefern zwei Aufrufe `WAIT` mit `delay = next_run_at − now`. Instanzsatz, vorgemerkte
  Ereignisse, Befehle und Audit bleiben gleich.
- *Timer.* Der erste `advance` tritt in `warten` (5 s) ein. Bei `START+1 s` folgt zweimal `WAIT` mit 4 s ohne
  Wirkung.
- *Lease.* `claim` nimmt die Lease mit Versuch 1 und 30 s. Bei `START+10 s` liefert ein zweiter Kern zweimal `WAIT`
  mit 20 s, die Versuche bleiben 1.
- *Ereignis.* `anfang` hat die Frist 60 s. Bei `START+59 s` folgt zweimal `WAIT` mit 1 s.
- *Bestand.* Eine unbekannte Instanz, eine fremde Korrelationskennung und ein unbekannter Mandant ergeben `DONE`. Der
  gesperrte Mandant ergibt zweimal `WAIT` im Bereich 1,6 s bis 2,4 s. Das entspricht `SPEC-166`: 2 s mit ±20 % für den
  ersten Versuch. Der gelöschte Mandant ergibt `DONE`. Der Zustand bleibt jedes Mal gleich.
- *`wake`/`cancel`.* Die Anlage merkt `WAKE` vor, der Dispatch ruft einmal und danach nicht mehr. Dann folgen
  `ABORTED` im Satzspeicher und `enqueueCancellation`: einmal `cancel`, danach nichts mehr. Die Aufrufe sind genau
  `[wake ref, cancel ref]`.
- *Restore.* Für `LONG_WAIT` (3600 s, länger als `STEP_TIMEOUT`) ruft der Dispatch einmal. Bei
  `STEP_TIMEOUT + 1 s` ruft er nicht, denn `complete` hat die Vormerkung geleert. Danach merkt `restoreExecutions`
  die laufende Instanz neu vor: einmal `wake`, dann nichts mehr. Das trägt `SPEC-454` Nr. 4 („nach jeder
  Initialisierung“) und Nr. 10 („eine fehlende entsteht mit diesem `wake`“).

**`ProcessInstanceQueryScenarioTest`** (`SPEC-491` Nr. 1 bis 3, `E2E-040`, `SEC-93`):

- *Vier Status.* `COMPLETED` entsteht mit `CONTINUE` und dann `DONE`. `FAILED` entsteht mit `maxAttempts` 1 und
  einer scheiternden Auswertung. `ABORTED` setzt der Fall im Satzspeicher (`slice-289`). `get` und `list` stimmen mit
  dem gespeicherten Satz überein. Ohne `object.read` fehlt `subjectId`.
- *Filter.* Zwei Instanzen stehen in `RUNNING`. Der Fall prüft Status mit Korrelationskennung (ein Treffer und die
  leere Menge), die Definition allein (alle fünf) und die Definition mit Status. Eine fremde Definition ergibt die
  leere Menge. Die Ordnung nach dem Text der UUID entspricht der vorzeichenlosen Ordnung von `instanceId`. `limit` 1
  liefert einen Cursor, die zweite Seite hat keinen Cursor mehr.
- *Abweisung.* Ohne `process.read` liefern `get` und `list` `ACCESS_DENIED`, ebenso die fremde und die unbekannte
  Kennung. `list` zeigt allein den eigenen Mandanten. Kein Satz ändert sich.
- *Sicht.* Die Felder von `ProcessInstanceView` sind genau die nach `SPEC-491`.

**Tags gegen Rumpf:** Jeder Tag der drei Dateien ist gegen den Rumpf gelesen. Abweichungen nennen nur V-1 und V-2
(INFO).

## Mutationen

Die Mutationen liefen auf einer Wegwerfkopie von `080a8c615` (`git worktree` außerhalb des Repos), je mit dem engsten
Gradle-Lauf unter `systemd-run` mit `MemoryMax=6G`. Danach wurde die Kopie entfernt. Vorher lief die Grundprobe ohne
Mutation: `EngineContractsTest` grün.

| Mutation | Änderung | Ergebnis |
|---|---|---|
| V-M1 Digest | `BrokerMessageIntake.verify` ohne den Vergleich `trace.messageDigest != delivery.digest()` | rot: `MSG-CT-15 (memory)` und `(memory-per-target)` mit „die Nachricht mit anderem type RelationChanged.v2 wird nicht als EVENT_MESSAGE_MISMATCH abgewiesen“; fünf Fälle von `EngineContractsTest`, darunter der Fall ohne Mittel, über dessen Zeile `report … PASS` |
| V-M2 Vormerkung | `ProcessDispatch.complete` löscht bei Erfolg `execution_pending` nicht | rot: `ProcessStepScenarioTest` „nach gelungenem wake weckt erst eine neue Initialisierung die Instanz genau einmal“, Zeile 238, `WorkResult(processed=0)` statt `1` |

**Belege des Implementers:** M1 bis M8c und Q1 bis Q3 liegen mit Diff und Log in der Ablage seiner Sitzung, nicht im
Repo. V-M1 deckt sich mit M1 (dieselben fünf roten Fälle), V-M2 mit M8 nach der Nachschau. M8 war vor F-3 grün, ist
jetzt rot und stimmt mit dem Ausgang der Nachschau überein. Zu F-3 sind beide Felder der Bedingung mutiert,
`execution_pending` (M8) und `execution_retry_at` (M8b, M8c). `execution_generation` und `execution_attempts` wirken
ohne `execution_pending` nicht, denn der Index `blf_process_instance_pending` wählt nach ihm, und `restore` setzt
beide neu.

## Träger von „Benannt statt gebaut“ und §6

| Teil | Träger | Wortlaut im Plan des Trägers |
|---|---|---|
| `SEC-95` gleichzeitige `advance` | `slice-463` | §1 Ziel, eigener Liefer-Punkt der DoD („Träger mit Fall, Prüfplatz (PostgreSQL mit Prozesskern) und Gegenprobe“) und Zeile der Tabelle |
| `SEC-95` `ARCH-NEG-20` | `slice-078` | §1 Nr. (3) „kein Import von `ProcessStepPort` außer in den Paketen eines Prozess-Adapters (`ARCH-NEG-20`)“; DoD „mit der Regel ARCH-NEG-20 ganz gehalten“ |
| `SEC-93` mit `schema.read` | `slice-304` | DoD: „trägt aus `SEC-93` den Teil `schema.read`“ |
| `SEC-93` mit `recalculation.resume` | `slice-248` | DoD: „trägt aus `SEC-93` den Teil `recalculation.resume`“ |
| `E2E-040` in Kompositionen, `REG-E2E-018` als E2E | `slice-463` | Zeile „E2E-040, E2E-046, REG-E2E-018“ |
| `ABORTED` über die Abbruchanforderung | `slice-289` | §1: „Der Wirkbeginn und der Abbruch der Instanz samt Audit werden hier produktiv belegt.“ |
| Mittel von `ProcessExecution` | Register | `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation` liegt vor |

## Spezifikation, ADR, E2E

- **Spec-Commit:** `MSG-CT` reicht in der Bereichstabelle von `01–14` auf `01–15`, wie `SPEC-429` Nr. 11 g)
  `MSG-CT-15` definiert. Die Historienzeile nennt weder ADR noch Slice noch Welle, damit ist die Decken-Regel
  gewahrt. Das Lastenheft ist nicht berührt.
- **ADR:** Nach [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) tragen alle
  neuen Fälle Tags. Die geänderten Stempel stammen aus Läufen, und `make stempel-check` endet hier mit Exit 0 und
  „Selbstprobe und Stempel gueltig“
  ([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)). Keine Integrations- oder Generator-Einheit
  steht ohne gültigen Stempel da, 47 von 49 Einheiten wurden übernommen, zwei Stichproben endeten mit `PASS`
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Die Fälle sind Unit-Fälle in
  `make test`. Die E2E-Form der Szenarien trägt `slice-463`. Das entspricht
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- **E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7):** Der Diff gegen `main` berührt nichts unter `referenzanwendung/`, keine
  Datei des Rahmens nach `SPEC-513` Anm. 6 Nr. 3 und kein Skript der E2E-Targets. Es gibt also keinen Auslöser, und
  an der Closure fällt kein E2E-Lauf an. Nicht gefahren nach
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Der Restore-Fall trägt `SPEC-454 Nr. 4 und 10`, hat aber eine einzige Instanz in `RUNNING`. Dass `restore` allein Instanzen in `RUNNING` vormerkt, alle davon über die Seiten von `batchSize` erfasst und gelöschte Mandanten auslässt, hält kein Fall in `make test`. Eine Vormerkung für eine beendete Instanz bliebe ohne Schaden, weil `advance` mit `DONE` endet (Nr. 10). Es ist keine Handlung für diese DoD nötig. Ein Fall mit einer zweiten Instanz in `COMPLETED` wäre billig. | `SPEC-454` Nr. 4 | `ProcessStepScenarioTest.kt` · `@spec SPEC-454 Nr. 4 und 10` | ja (Mutation: Bedingung `status == RUNNING` in `restoreTenant` entfernen) | — |
| V-2 | INFO | Der Tag `SPEC-454 Nr. 8` am Fall zu `wake`/`cancel` belegt „allein die Felder von `ProcessExecutionRef`“ durch den Typ des Ports. Die Gleichheit mit `ProcessExecutionRef(tenant, …)` gilt durch den Aufbau. | `SPEC-454` Nr. 8 | `ProcessStepScenarioTest.kt` · `@spec SPEC-454 Nr. 8` | nein | — |
| V-3 | LOW | Der Kopf „Berührte Spec-Stellen“ nennt nicht alle Stellen, die der Diff berührt oder die die Fälle tragen: `SPEC-454` Nr. 3, 4, 8 und 10 und `SPEC-491` Nr. 1 bis 3. Die geänderte Bereichstabelle steht nur in §3. §3 und die Matrix der Stände nennen alle diese Stellen. | Plan-Kopf | Plan `slice-153` Kopf · `Berührte Spec-Stellen` | nein — Lesung | Kopf nennt zitierte Stelle nicht |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Datei-Tabelle in §3 gegen den Diff | geprüft, ohne Befund: jede geänderte Datei steht in der Tabelle, ausgenommen `stempel/` und die Berichte |
| „Fall → Ziel“ gegen den Diff | geprüft, ohne Befund: die einzige Umbenennung (`EngineContractsTest`) steht dort, `slice-446` Nr. 8 nennt den neuen Namen |
| `MessagingSubject.pendingIntake` als öffentliches Mittel des Testkits | geprüft, ohne Befund: der Parameter steht hinten, hat den Default `null` und ist quellkompatibel. Ein ABI-Vergleich besteht vor 1.0 nicht (`SPEC-200`) |
| Lastenheft-Kriterien im Bezug | geprüft, ohne Befund: [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative (veränderte Nachricht) hält `MSG-CT-15` mit V-M1; [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) Negative hält die rote Sollmenge, Boundary der Einstieg `MessagingContract.run` mit dem Mittel |
| Commit-Nachrichten des Zweigs | geprüft, ohne Befund: jede nennt `slice-153` und [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), keine eine Struktur-ID |
| Matrix auf dem gemergten Stand | geprüft, ohne Befund: ein eigener Lauf erzeugt sie bytegleich |
| `make stempel-check` | Exit 0, alle Stempel gültig, auch die drei Integrationsstempel |
| E2E | nicht gefahren, kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Kopf nennt zitierte Stelle nicht.

## Verdikt

**DoD bestätigt:** ja für die drei Liefer-Punkte, den Haken „Tags“, `make gates`, Review und Doku. Offen sind allein
die Closure-Pflichten. **Merge-blockierend:** nein. V-3 kann die Closure im Kopf nachziehen, V-1 und V-2 brauchen
keine Handlung.

**Übergabe:** an den Planner zur Closure. Bei der Closure sind die Ausgänge der Risiken aus §6, die Closure-Notiz,
das Register und die Paarungen zu setzen. Ein E2E-Lauf fällt nicht an.
