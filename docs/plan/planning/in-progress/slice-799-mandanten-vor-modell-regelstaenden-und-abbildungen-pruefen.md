# Slice slice-799: Mandanten vor Modell, Regelständen und Abbildungen prüfen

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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 2 b), 3 b), d) und e) · `SPEC-382` Nr. 2 a) und b) ·
`SPEC-386` Nr. 6 · `SPEC-440` Nr. 5 a) und b) ·
`SPEC-441` Nr. 1 a), 2 a) und 3 · `SPEC-302` · `SPEC-304` Nr. 1 (`ISO-07`) · `SPEC-542` Anm. 10
— gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-799)

**Autor:** Claude (Planner). **Datum:** 2026-12-25. Parallelstart geplant von Codex am 2026-12-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein ändernder Aufruf in einem unbekannten oder gesperrten Mandanten wird abgewiesen, bevor Modell, Regelstände
oder Abbildungen dieses Mandanten gelesen werden. Sieht die zweite Prüfung eine inzwischen festgeschriebene
Sperre, lautet die Antwort `TENANT_SUSPENDED`. Nach erfolgreicher zweiter Prüfung hält die Mutation die
geteilte Sperre bis zum Transaktionsende.

**Bestand:** `ObjectComponent.plannedMutation` prüft den Mandanten vor der Sperrwahl.
`commandAccess` prüft ihn nach dem Rechtezähler vor `verify`. Beide Stellen gelten für alle fünf Operationen von
`ObjectCommandPort`. `IdentityPort.create` und `OrganisationPort.createUnit` laufen über dieselbe Komponente. Geprüft
und ohne Änderung: die lesenden Operationen von `ObjectComponent`, `AdoptOperatorBindings`, `RecalculationRunner` und
die Objektbefehle der Prozesse.

**Weg:** `ObjectComponent` verwendet den vorhandenen Port `TenantRegistry`. Vor jedem Versuch liest eine eigene
Transaktion von `unitOfWork` den Mandantensatz mit `find` und `NONE`; erst danach beginnt die Lesetransaktion über
`readUnitOfWork`. Bei gebundenem Mandantenmodell nimmt diese den Rechtezähler schon beim Beginn.
Die zweite Prüfung führt `beginMutation` bzw. `resolve` mit `SHARED` vor `verify` aus.
`beginMutation` liest allein den Mandanten. Ist `rightsMutation` gebunden und `TenantRegistry` nicht, scheitert der
Aufbau mit `PORT_NOT_CONFIGURED`. Kein Port ändert sich.

**Nacharbeit nach dem Review.** Die Kennung der Registry-Antwort muss auch in der zweiten Prüfung
wertgleich sein. Eine fremde Antwort führt vor Auswertung des Zustands zum Abbruch mit
`PERSISTENCE_UNAVAILABLE`. Das gilt in `DefaultAuthorizationStep.resolve` für jeden Sperrmodus
und damit für den direkten Aufruf und für `IdentityReadAuthorization.beginMutation`.
Alle V-Fälle mit Speicherzugriff verwenden die gebundenen Doubles des Testkits. Das gilt auch
für die speichergebundene Kompositionsprobe in der Referenzanwendung. Die Gradle-Kanten bleiben unverändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht der Nachweis über die Datenbank mit Anweisungsprotokoll (`E2E-020`) —
  [slice-798](../in-progress/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md), M7.
- Nicht Aufrufe ohne Mandanten oder mit zwei verschiedenen: Sie erreichen die Datenhaltung schon heute nicht.
- Nicht der Text der Spezifikation — er entsteht beim Architect und liegt vor dem Start auf `main` (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Vorprüfung:** Vor der Bestimmung der Sperrart prüft der Aufruf den Mandanten ohne Sperre und liest dabei allein
      den Mandantensatz und prüft dessen Kennung (A1 bis A4, V1 bis V4, V7, V10, V11).
- [x] **Zweite Prüfung:** Nach dem Rechtezähler prüft er erneut, vor dem Vergleich der Versionen (V5, V6, V12).
- [x] **Driving Ports der Identität:** `IdentityPort.create` und `OrganisationPort.createUnit` verhalten sich ebenso
      (V8, V9).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] Am Stand der Verifikation nennt `make stempel-check` keine Integrations- oder Generator-Einheit ohne gültigen
      Stempel. Fehlt einer, fährt der Implementer `make integration-test` und committet die Stempel
      (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Die Änderung unter `referenzanwendung/` löst die Läufe nach `SPEC-542` Anm. 10 Nr. 1, 6 b) und 7 aus.
      An der Closure laufen alle bestehenden E2E-Targets nacheinander nach dem letzten Merge von `main` und
      vor der Integration. Für Wiederholung und Parallelität gilt Nr. 6 b). §7 nennt je Target Exit und Commit,
      Rechnerprofil, Limits, gleichzeitig laufende Targets, Wartezeit ab erster Anfrage und Laufzeit.
- [x] Für die Verdrahtung fährt der Implementer vor dem Review zusätzlich `make e2e-embedded` und nennt
      Exit und Commit im Bericht (`.claude/commands/implement-slice.md` Schritt 18).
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

### A. Vorprüfung und Lesetransaktion eines Versuchs

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectTransactions.kt` | ergänzen | Funktion `prepareObjectMutation` für die beiden Transaktionen vor dem Schreiben. Eingaben sind der Mandant, die Registry, beide Transaktionseinstiege und die Lesefunktion für die Sperrart. |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/engine/ObjectMutationPreparationTest.kt` | neu | A1 bis A4 über `MemoryUnitOfWork` und `MemoryTenantRegistry` derselben `MemoryDatabase`. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | ergänzen | Im Fall-Commit die eigene Angabe zu A1 bis A4 bei `make test` und den Absatz dazu ergänzen. |

Die Funktion führt je Aufruf die Vorprüfung in `unitOfWork` aus. Sie öffnet die Lesetransaktion erst
nach erfolgreichem Abschluss der Vorprüfung. Sie reicht deren Leseauftrag an `readUnitOfWork` weiter.
Bei einem Fehler bleibt die Wiederholung bei `ObjectTransactions.attempts`. Die Fälle prüfen
Beginn und Ende an zwei verschiedenen Zugängen zum Speicherdouble sowie die Transaktion, den Raum,
die Kennung und die Sperrart von `find` und den Eintritt in den Leseauftrag.

| Zelle | Fall | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| A1 | A fehlt oder ist `DELETED`, B ist aktiv | `TENANT_UNKNOWN` nach genau einem `find` für A im Raum A mit `NONE`, kein Leseauftrag | Unit | Fehlenden oder gelöschten Satz zulassen, falscher Mandant oder falscher Raum |
| A2 | A ist `SUSPENDED` oder `DELETION_PENDING`, der Leseauftrag würde scheitern | `TENANT_SUSPENDED` mit derselben Zugriffsfolge wie A1, kein Beginn der Lesetransaktion | Unit | Einen Zustand auslassen oder den Lesezugang vor der Prüfung öffnen |
| A3 | A aktiv mit eigener, wertgleicher Instanz der Kennung, danach neuer Aufruf nach Sperrung von A | Erst `find` mit `NONE` in A, danach in eigener Transaktion in A genau ein Leseauftrag mit unverändertem Ergebnis. Zweiter Aufruf wie A2. | Unit | Vergleich per Referenz, `SHARED`, Lesen in der Vorprüfung, vertauschte Zugänge oder Wiederverwendung des ersten Ergebnisses |
| A4 | A gesperrt, die Antwort auf `find` für A nennt B, je Zustand von B | `PERSISTENCE_UNAVAILABLE` innerhalb der Vorprüfung, Zugriffsfolge wie A1, kein Beginn der Lesetransaktion | Unit | Kennung ignorieren, erst nach Auswertung des Zustands oder außerhalb der Transaktion prüfen, falscher Code |

**A4 und Wertgleichheit in A3.** Der Aufruf nennt eindeutig A. Die Abweichung liegt in der
Antwort der Registry. Mandantensätze gehören zur Installation (`SPEC-300` Nr. 4, `SPEC-301` Nr. 1 d)).
Nach `SPEC-441` Nr. 1 a) und 3 f) bricht `prepareObjectMutation` bei abweichender Kennung in
`unitOfWork` ab. Der Vergleich folgt `TenantId.equals` (`SPEC-300` Nr. 2 b)). Der Beobachter
delegiert an das gebundene Double und ersetzt für A4 die Antwort durch den Satz von B.
Der Fall prüft, dass der Auftrag der Vorprüfung keine normale Rückkehr an das Double meldet
(`SPEC-441` Nr. 2 a)). Die Prüfungen am Driving Port bleiben in B.

**Beleg für A1 bis A3 am 2026-12-30.** Geprüft wurde die Wegwerfkopie des committeten Stands auf
`c329ab525` von `main` mit dem Pfadabgleich dieses Plans und den Änderungen der Dateitabelle A.
`make test` endete mit Exit 0. Die Berichte von `blf-testing` auf JDK 21 und 25 zeigen je fünf
bestandene Fälle von `ObjectMutationPreparationTest`. Im zweiten Lauf erhielt jede Mutation eine
eigene Kopie der Funktion und der Fälle in den beiden Kotlin-Dateien. Die unveränderten Fälle
blieben auf beiden JDKs grün. `make test` endete in der Gegenprobe mit Exit 2. Die Berichte nennen
auf jedem JDK genau 45 fehlgeschlagene Fälle aus den folgenden 16 Varianten.

| Änderung an `prepareObjectMutation` | Rote Fälle je JDK |
|---|---|
| Fehlenden oder gelöschten Satz zulassen, jeweils einzeln | A1 für den jeweiligen Zustand |
| `SUSPENDED` zulassen | A2 für die Sperre und A3 nach der Sperre |
| `DELETION_PENDING` zulassen | A2 für die Löschvormerkung |
| B an `find` übergeben, Installationsraum für die Vorprüfung oder B für Raum und Kennung | jeweils A1 bis A3 |
| Lesezugang vor der Prüfung öffnen, Zugänge vertauschen, `find` wiederholen oder mit `SHARED` aufrufen | jeweils A1 bis A3 |
| Leseauftrag in der Vorprüfung, in einer verschachtelten Transaktion, im Installationsraum oder doppelt ausführen | jeweils A3 |
| Erfolgreiche Vorprüfung beim nächsten Aufruf wiederverwenden | A3 nach der Sperre |

Das lokale Belegpaket `799-a-belege-NBtEcpDL` enthält die Laufprotokolle, XML-Berichte,
den Diff der Gegenproben und `SHA256SUMS`. Der Prüfbaum ist abgebaut. Die Stempel des
erfolgreichen Laufs liegen auf `probe-799-a`. Die Wiederholung im selben Aufruf folgt in B.

**Beleg für A1 bis A4 am 2026-12-31.** Geprüft wurde der Stand auf `c329ab525` von `main`
mit den Änderungen des Plans und der vier Dateien aus A einschließlich der Kennungsprüfung.
Das lokale Belegpaket `799-an-iqPUTSvB` enthält den Diff der Gegenproben, die Protokolle und
XML-Berichte. `make test` endete mit Exit 0, alle sechs Fälle bestanden auf JDK 21 und 25.
Im Mutationslauf blieben die sechs Kontrollfälle je JDK grün. `make test` endete mit Exit 2,
je JDK mit 73 Fehlschlägen in 29 Varianten. Die 16 Varianten vom Vortag trafen dieselben
Fälle und bei den beiden Zeilen mit „jeweils A1 bis A3“ zusätzlich A4.

| Weitere Änderung an `prepareObjectMutation` | Rote Fälle je JDK |
|---|---|
| Vergleich der Kennung weglassen, jeweils ganz oder einzeln für jeden Zustand | A4 |
| Gegen B vergleichen oder Gleichheit und Ungleichheit vertauschen | A1 für Löschung, A2, A3 und A4 |
| Referenzgleichheit verlangen | A3 |
| Fehlenden Satz wie eine falsche Kennung behandeln | A1 für fehlenden Satz |
| `POLICY_UNAVAILABLE` für die falsche Kennung | A4 |
| Erst nach der Transaktion prüfen oder erst im Zweig für `ACTIVE` | A4 |
| Bei falscher Kennung den Lesezugang öffnen | A4 |

### B. Anschluss nach der Übergabe der Basiskomposition

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/DefaultAuthorizationStep.kt` | ergänzen | Antwortkennung in `resolve` vor dem Zustand prüfen |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/engine/ObjectCommandTenantTest.kt` | neu | V1 bis V4, V7 und V10 aus `ObjectCommandTenantTest` und V11 aus `ObjectMutationBindingTest` über `EngineWorld` |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPolicySystem.kt` | ergänzen | Fabrik des gebundenen Rechte-Guards für die Kompositionsprobe |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` | update | Vorprüfung in `plannedMutation`, zweite Prüfung in `commandAccess` vor `verify` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | bindet `TenantRegistry` an `ObjectComponent`; `BlfModelComposition` bindet `rightsMutation` nicht und bleibt unverändert |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/` mit `ObjectMutationRightsOrderTest.kt`, `ObjectMutationCommandRightsTest.kt` | ergänzen | Bestehende Engine-Aufbauten mit unveränderter Registry versorgen |
| Ebenda `FremderVertragInDerObjektoperationTest.kt`, `ObjectCommandsFixture.kt`, `ObjectValidationFixture.kt`, `RelationCommandsFixture.kt` | anpassen | Bestehende Aufbauten mit `rightsMutation` erhalten die passende Registry |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/` mit `MutationRightsWorld.kt`, `ObjectPortKernelFixture.kt` | anpassen | Registry und Autorisierung gehen vom gleichen Mandantenzustand aus. V5 und V6 mit protokolliertem Rechtezähler und beobachtetem Rollback am Speicherdouble in `ObjectMutationSuspensionTest` in der Datei `ObjectMutationPreparationTest.kt` aus A |
| Ebenda `ProcessPseudonymKernelWorld.kt` und `ProcessValidationKernelWorld.kt` | anpassen | Beide Aufbauten rufen vor der Aktivierung `principal` auf. Dieser Schritt legt den Mandanten bereits im gemeinsamen Speicher an. Bei der Aktivierung Kennung, Zustand, Fassung und Zeitpunkt gegen die bisherigen Startdaten prüfen. |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityMutationTenantTest.kt` | neu | V8, V9, V12 mit `PersonCreation`, `OrganisationRootCreation` und `IdentityReadAuthorization` über `ObjectComponent` |
| `tools/repo/process-proof/soll.tsv`, `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/process-proof-check.md` | prüfen und ergänzen | Beide Konstruktorformen der Basiskomposition prüfen. Änderungen an Fällen und geprüfter Bindung im selben Commit in der Target-Zeile und beim Sensor nachziehen |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugen | Gemeinsame Matrix und Stempel aus den Läufen der jeweiligen Einheiten |

**Vertragsbindung nach dem Review.** V1 bis V7, V10 und V11 nutzen im Test-Task von `blf-testing`
den vorhandenen Aufbau `EngineWorld` mit dessen Speicherports. V8, V9 und V12 verwenden
`MemoryUnitOfWork`, `MemoryTenantRegistry`, `MemoryCounterStore` und die weiteren gebundenen
Speicher der Test-Fixtures. Beobachter geben Transaktion, Mandant und Sperrmodus an die gebundenen
Operationen weiter. In V12 ersetzt die Gegenprobe gezielt die Antwort von `find` nach dem Lesen.
Die Belege vergleichen die Reihenfolge der beiden Prüfungen mit Sperrwahl, Zähler und Versionsvergleich.
Die Reihenfolge innerhalb der Standlesungen und die konkrete Darstellung der Fehlernachricht sind
keine zusätzliche Vertragszusage.
Für die Auswertung der Meldung wurde `SPEC-204` Nr. 2 gelesen. Die verwendeten Ausnahmen ohne
eigene Meldung tragen den Namen ihres Codes. Daran erkennen die Fälle, dass die Meldung keine
Mandantendaten hinzufügt. Die Wahl der Standardmeldung ist ein Detail der geprüften Stellen.

In `ObjectPortKernelFixture` gehen der vorbereitete Mandant und seine Zustandswechsel in denselben
Speicher wie die übrigen Daten. Die bisherigen Engine-Tests erhalten die vorhandene `InMemoryTenants`
mit dem aktiven Bestand ihrer Autorisierung als Voraussetzung ihres unveränderten Prüfgegenstands.
Dieser Altaufbau fährt keine Verträge der Speicherports. Er trägt keinen der V-Nachweise und seine
Doubles bleiben unverändert. Die Testkante aus einem Kernmodul zum Testkit ist nicht vorgesehen
([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b)). Die Probe beider Anlagen folgt
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) Nr. 1.

**Abgleich.** Die Aufrufe von `ObjectComponent` und Bindungen von `rightsMutation` sind über alle
Quellsätze abgeglichen (§4). Gegenstand ist der Konstruktor der
Engine. Die Signaturen der Port-Module bleiben unverändert (`make port-signaturen-check`). In
`soll.tsv` nur die einzeln gelesenen Abweichungen der Komposition nachziehen und den gemeinsamen Stand
auf beiden JDKs mit `make process-proof-check` prüfen. Kein Fall der Basis entfällt oder wechselt den Quellsatz.

**Gelesen wurden** auf `a822abc44` auch `ObjectMutationRights.prepare` und `verify`,
`DefaultAuthorizationStep.resolve`, `IdentityReadAuthorization.beginMutation` und `completeMutation`.
In `ObjectComponent.plannedMutation` läuft die Funktion aus A in `prepare` je Versuch
von `executePrepared`. Der Pfad ohne gebundene Rechteprüfung bleibt bei `mutation`. Bei gebundener
Prüfung kommt die Registry aus `Basiskomposition.tenants`. Die Vorprüfung nutzt auch nach der Übergabe
von 572 den regulären, bei Modulbindung geschützten Einstieg. Der technische Schutz geht der Facharbeit
voraus (`SPEC-386` Nr. 6). Bei der zweiten Prüfung bleiben beide Wege über `beginMutation` bzw.
`resolve` erhalten. Erst nach dieser Prüfung folgt `verify`. In V8 und V9 laufen die gebundenen
Anlageoperationen über `moduleCreations`, mit `org_unit` als verwaltetem Typ und aktiver Rechteprüfung.

**Matrix am Aufruf.** Bei Abweisung wegen des Mandanten prüfen die Fälle Code und Antwort ohne
Mandantendaten, keine Mutation, kein Ereignis, keinen Auftrag und keinen weiteren Fachzugriff. Die
Lesespur trennt Modell, Regelstände, Abbildungen und Principal. Die Fälle zu V5 und V7 umfassen beide
Autorisierungswege und die Zählermodi `SHARED` und `ADVANCE`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | gesperrter Mandant mit aktivem Modell, Änderung, die den Rechtezähler erhöht; je Operation von `ObjectCommandPort` | `TENANT_SUSPENDED`; gelesen wird allein der Mandantensatz, der Rechtezähler wird nicht gesperrt | Unit | Modell zuerst gelesen |
| V2 | unbekannter Mandant, sonst wie V1; dazu `DELETED` | `TENANT_UNKNOWN`; gelesen wird allein der Mandantensatz | Unit | Modell zuerst gelesen |
| V3 | gesperrter Mandant, dessen Modell nicht lesbar oder beschädigt ist | `TENANT_SUSPENDED` | Unit | Fehler des Modells statt der Sperre |
| V4 | Zustand `DELETION_PENDING` | `TENANT_SUSPENDED`; gelesen wird allein der Mandantensatz | Unit | allein `SUSPENDED` geprüft |
| V5 | Sperre nach Ende der Lesetransaktion vor dem Rechtezähler, je mit unverändertem und mit inzwischen geändertem Modell | `TENANT_SUSPENDED` nach dem Zähler und geteilter Prüfung, kein Versionsvergleich, eine Erhöhung des Rechtezählers ist zurückgerollt | Unit | zweite Prüfung entfällt oder steht nach `verify`, Erhöhung bleibt sichtbar |
| V6 | Änderung der Modellversion vor der zweiten Prüfung bei noch aktivem Mandanten, Sperre nach Rollback vor dem erneuten Versuch | Konflikt und Wiederholung, dann `TENANT_SUSPENDED` nach erneuter Vorprüfung ohne zweite Lesetransaktion | Unit | Vergleich entfällt oder Vorprüfung allein vor dem ersten Versuch |
| V7 | aktiver Mandant, dieselben Aufrufe | gelingen, Vorprüfung mit `NONE`, nach dem Rechtezähler `SHARED` am Mandantensatz vor dem Versionsvergleich | Unit | Vorprüfung sperrt den Mandantensatz, zweite Prüfung ohne Sperre oder nach dem Vergleich |
| V8 | `IdentityPort.create` im gesperrten und im unbekannten Mandanten | wie V1 und V2; keine Zuordnung eines Principals gelesen | Unit | Modell zuerst gelesen; Zuordnung des Principals vor dem Mandanten gelesen |
| V9 | `OrganisationPort.createUnit` im gesperrten und im unbekannten Mandanten | wie V1 und V2; keine Zuordnung eines Principals gelesen | Unit | Modell zuerst gelesen; Zuordnung des Principals vor dem Mandanten gelesen |
| V10 | gesperrter und unbekannter Mandant, `unitOfWork` und `readUnitOfWork` getrennt aufgezeichnet | eine Transaktion von `unitOfWork`, keine von `readUnitOfWork`. Bei aktivem Mandanten Vorprüfung, Lesetransaktion, dann Schreibtransaktion über `unitOfWork` | Unit | Vorprüfung in der Lesetransaktion der Sperrart |
| V11 | Aufbau mit `rightsMutation` ohne `TenantRegistry` | `PORT_NOT_CONFIGURED` | Unit | Aufbau gelingt, die Vorprüfung entfällt still |
| V12 | A nach der Vorprüfung gesperrt, Antwort auf SHARED für A nennt B in jedem Zustand, beide Zählermodi und Autorisierungswege | `PERSISTENCE_UNAVAILABLE` vor Zustandsauswertung, Versionsvergleich und Principalzuordnung, Rücknahme der Zählererhöhung | Unit | falsche Kennung zulassen, erst nach dem Zustand prüfen oder falscher Code |

**Erster Beleg vor dem Review für V1 bis V11 am 2026-12-31.** Geprüft wurde der Stand auf `a822abc44` von `main` mit
diesem Plan und den Änderungen der Dateitabellen A und B vor Erzeugung von Matrix und Stempeln.
Das Testziel lief für `make spec-abdeckung` grün. Die Berichte auf JDK 21 und 25 nennen je fünf neue Fälle in
`ObjectCommandTenantTest`, zwei in `ObjectMutationSuspensionTest`, zwei in `IdentityMutationTenantTest`
und einen in `ObjectMutationBindingTest`. V10 prüfen die Fälle für V1, V2 und V7 mit.

Im eigenen Prüfbaum wählt jede Gegenprobe eine Änderung für den laufenden Aufruf und ruft den
unveränderten Fall auf. Auf beiden JDKs blieben die zehn Fälle ohne Änderung grün. `make test`
endete mit Exit 2. Die Berichte zeigen je JDK 91 Fehlschläge aus 32 Varianten. Das lokale Belegpaket
`799B.F875xDFe` enthält die Laufprotokolle sowie unter `post` den Diff und die XML-Berichte.

| Änderung am Aufruf | Rote Fälle je JDK |
|---|---|
| Vorprüfung für jeweils einen der fünf Befehle überspringen | jeweils V1 bis V4 und V7, beim Anlegen zusätzlich V8 und V9 |
| Fehlenden, gelöschten, gesperrten oder vorgemerkten Satz jeweils einzeln zulassen | V2, V2, V1 bzw. V4 |
| Principalzuordnung vor dem Mandanten lesen | V8 und V9 |
| Vorprüfung über den Lesezugang | V10 in V1, V2 und V7 sowie V8 und V9 |
| Sperrwahl über den regulären Zugang | V10 in V7 |
| Vorprüfung mit `SHARED` | V1, V5 und V7 |
| Vorprüfung beim Wiederholen auslassen | V6 |
| Trotz Abweisung oder Konflikt den Zähler festschreiben | V5 und V6 |
| Versionsvergleich auslassen | V6 und V7 |
| Aufbau ohne Registry zulassen oder mit falschem Code ablehnen | V11 |
| Erst Versionen vergleichen, zweite Prüfung überspringen oder Mandanten vor dem Zähler prüfen, je Autorisierungsweg und Zählermodus | jeweils V5 bis V7 |
| `resolve` mit `NONE` je Zählermodus | V5 bis V7 |

**Nachweis nach dem Review für V1 bis V12 am 31.12.2026.** Grundlage ist `a822abc44` von
`main` mit diesem Plan und den Änderungen der Dateitabellen A und B. Die Funktion aus A und die
Fälle A1 bis A4 sind unverändert. `make test` belegt auf JDK 21 und 25 je fünf Fälle in
`ObjectCommandTenantTest`, einen in `ObjectMutationBindingTest`, zwei in
`ObjectMutationSuspensionTest` und vier in `IdentityMutationTenantTest`. V10 wird weiter bei
V1, V2 und V7 geprüft. V12 hat je einen Fall für die fremde Antwort und für die Gegenprobe mit
wertgleicher Kennung oder fehlendem Satz.

Beim ersten Lauf nach der Umstellung auf den gemeinsamen Speicher stießen je JDK 30 Fälle der
Pseudonymisierung und 17 der Validierung bei der Aktivierung auf `CONFLICT`. Die beiden Aufbauten
prüfen dort nun den vollständigen Startsatz des bereits durch `principal` angelegten Mandanten.
Alle betroffenen Fälle liefen damit grün.

Im eigenen Prüfbaum blieben ohne zugeschaltete Änderung alle zwölf Fälle grün. Die Gegenproben
ergaben auf beiden JDKs je 148 erwartete Fehlschläge aus 72 Varianten (`make test`, Exit 2).
Der Abgleich nach Fallnamen umfasst sämtliche 91 Proben der vorigen Tabelle und die folgenden
57 für V12. Im lokalen Belegpaket `799B.F875xDFe` enthält `review` den Diff, die XML-Berichte
und den Abgleich.
Bei der Auslassung von `verify` fehlt V7 der zweite Abschnitt der Standlesungen. Der Zugriff auf
diesen Abschnitt der zu kurzen Spur scheitert. Die übrigen 147 Gegenproben scheitern an Assertions.

| Änderung am Aufruf | Rote Proben in V12 je JDK |
|---|---|
| Kennung bei einem der vier Zustände ignorieren, je Autorisierungsweg und Zählermodus | 16 |
| Kennung immer ignorieren, erst bei aktivem Zustand prüfen oder anderen Fehlercode liefern, je Weg und Modus | 12 |
| Vor der Prüfung Versionen vergleichen, Prüfung auslassen oder vor den Zähler ziehen, je Weg und Modus | 12 |
| Kennungen per Referenz vergleichen, wertgleiche Kennung ablehnen oder fehlenden Satz wie fremden behandeln, je Weg und Modus | 12 |
| Den Zähler trotz Abweisung festschreiben, je Fall | 2 |
| Lesezugang und regulären Zugang einzeln vertauschen oder Vorprüfung mit `SHARED` ausführen | 3 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 3 d): bei der Abweisung in der Vorprüfung allein der Mandantensatz | V1, V2, V4, V8, V9; im E2E: Ausnahme, [slice-798](../in-progress/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md), M7 |
| `SPEC-300` Nr. 3 d) und e), Sperre nach der Vorprüfung und Rücknahme der Zählererhöhung | V5 |
| `SPEC-300` Nr. 3 e) und `SPEC-441` Nr. 3, Vorprüfung ohne Sperre vor den Ständen | A1 bis A4, V1, V3, V7, V10 |
| `SPEC-441` Nr. 1 a), 2 a) und 3 f), Abbruch in beiden Prüfungen bei Antwort mit falscher Kennung | A4, V12 |
| `SPEC-300` Nr. 3 e) und `SPEC-440` Nr. 5 b), nach dem Rechtezähler erneut, vor dem Vergleich der Versionen | V5, V7, V12 |
| `SPEC-386` Nr. 6: Reihenfolge der Sperren; Wiederholung | V7; V6 |
| `SPEC-440` Nr. 5 a): Prüfung vor der Bestimmung der Sperrart | V1 |
| `SPEC-300` Nr. 3 b) und `SPEC-302`, Codes für fehlenden Satz, Löschung und Sperre | A1, A2, V1, V2, V4, V8, V9, V12 |
| `SPEC-382` Nr. 2 a) und b), Abweisung vor der Auflösung des Principals | V8, V9, V12 |
| `SPEC-304` Nr. 1 (`ISO-07`), Sperre wartet auf die laufende Mutation | Bestehende Fälle von `TenantRegistryContract` und `UnitOfWorkContract` am Double und in der PostgreSQL-Integration behalten |
| DoD Vorprüfung / Zweite Prüfung / Driving Ports der Identität | A1 bis A4, V1 bis V4, V7, V10, V11 / V5, V6, V12 / V8, V9 |
| Fitness Function [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), Persistenz und Szenarien der IAM-Worker | Bestehende Verträge mit `make contract-test` und Integrationsbeleg nach §2. Kein neuer Adapter oder Worker |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), beide Architekturregeln | `make architecture-check` prüft die Kanten der Driving Adapter und die Trennung von Kern, IAM, Persistenz und Treibern |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), E2E-031 bis E2E-034 | Bestehende E2E-Targets der Komposition nach §2. Kein neuer Szenarionachweis für die Worker oder die weitere Komposition |
| Fitness Function [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Beispiele und Mutationen mit `make spec-abdeckung-selbsttest`, Bestand mit `make spec-abdeckung`, Tag gegen Testrumpf im Review |

**Benannt statt gebaut.** Die drei Liefer-Punkte betreffen die Reihenfolge am Objektport und den
beiden gebundenen Anlagewegen. Von den Grenz- und Negativfällen des Lastenhefts bleiben außerhalb
dieser Zusage folgende Teile.

- [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) umfasst
  zusätzlich Eindeutigkeit, Typen, Regelpakete und Ziele, Vertragsfälle, fremde Objekte und Relationen,
  mandantenübergreifende Operationen, Aussteller und die Auswahl des Mandanten im Adapter. Beim
  Mandantenkontext belegt V2 den unbekannten Mandanten. Verschiedene Mandanten in Kontext und Eingabe
  prüft [slice-796](../done/slice-796-regelabhaengigkeiten-abfragen.md) in A2. Der Objektport erhält den
  Mandanten allein im Kontext. Den fehlenden Kontext und das Anweisungsprotokoll trägt
  [slice-798](../in-progress/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) in M1 und M7.
- [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ist beim Aufruf im
  gesperrten, vorgemerkten oder gelöschten Mandanten durch V1, V2 und V4 erfasst. Laufende Aufträge,
  ungeklärter Ausgang, Löschfrist, Rücknahme, Restore, Schlüsselvernichtung, Verwaltungsrechte,
  Datenzugriff des Verwalters, eigene Sperre und die Zustandswechsel der Verwaltung liegen außerhalb
  der Objektbefehle.
- [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) betrifft hier die Antwort
  und ausbleibende Datenzugriffe bei Abweisung. Die Rollenmatrix über weitere Zugriffe, Abfragen,
  Ereignisse, Quell- und Zielzugänge und die Authentisierung am Adapter sind kein Liefer-Punkt.

### Fall → Ziel

Die folgenden neu hinzugekommenen Fälle wechseln innerhalb dieses Slice vom Projekt
`blf-engine` nach `blf-testing`. Die Namen bleiben gleich.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ObjectCommandTenantTest` „alle Objektbefehle lesen beim gesperrten Mandanten allein den Mandantensatz“ | `ObjectCommandTenantTest` „alle Objektbefehle lesen beim gesperrten Mandanten allein den Mandantensatz“ | Ziel hält alles |
| `ObjectCommandTenantTest` „alle Objektbefehle weisen fehlende und gelöschte Mandanten vor der Sperrwahl ab“ | `ObjectCommandTenantTest` „alle Objektbefehle weisen fehlende und gelöschte Mandanten vor der Sperrwahl ab“ | Ziel hält alles |
| `ObjectCommandTenantTest` „alle Objektbefehle weisen vorgemerkte Mandanten vor der Sperrwahl ab“ | `ObjectCommandTenantTest` „alle Objektbefehle weisen vorgemerkte Mandanten vor der Sperrwahl ab“ | Ziel hält alles |
| `ObjectCommandTenantTest` „auch bei nicht verfügbarem Modell weist die Vorprüfung den gesperrten Mandanten ab“ | `ObjectCommandTenantTest` „auch bei nicht verfügbarem Modell weist die Vorprüfung den gesperrten Mandanten ab“ | Ziel hält alles |
| `ObjectCommandTenantTest` „aktive Mandanten durchlaufen bei allen Befehlen beide Prüfungen in Sperrfolge“ | `ObjectCommandTenantTest` „aktive Mandanten durchlaufen bei allen Befehlen beide Prüfungen in Sperrfolge“ | Ziel hält alles |
| `ObjectMutationBindingTest` „gebundene Sperrwahl braucht die Mandantenregistry“ | `ObjectMutationBindingTest` „gebundene Sperrwahl braucht die Mandantenregistry“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): alle:

1. [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
   `main`: Er ändert `ObjectComponent.kt`.
2. Der Text zu `SPEC-300` Nr. 3, `SPEC-302`, `SPEC-386` Nr. 6 und `SPEC-440` Nr. 5 a) liegt auf `main`; der Nutzer
   hat ihn am 2026-12-25 angenommen.
3. Für A liegen das unabhängige Planreview zum Parallelstart ohne blockierenden Befund und der erneute
   Pfadabgleich vor. Der Planner prüft §3 und §4 aller laufenden Slices auf `main` und in ihren
   Arbeitsbäumen, `git diff --name-only main...<zweig>` sowie `git status --short --untracked-files=all`
   einschließlich der Prüfbäume. Er hält das Ergebnis hier fest. Niemand sonst beansprucht die beiden
   Kotlin-Dateien aus A oder ändert die verwendeten Verträge von `UnitOfWork`, `Transaction` oder
   `TenantRegistry`. Kein anderer laufender Plan nennt in §3 `ObjectComponent.kt` oder
   `Basiskomposition.kt`, kein laufender Zweig oder Arbeitsbaum ändert sie. Die einzige Ausnahme für A
   ist die Basiskomposition bei 562 C und 572 B einschließlich ihrer Übernahme durch 699.
   Beim erneuten Abgleich vor dem Bau und vor B sind genau folgende Nennungen ohne Anspruch zulässig.
   [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) §3 B benennt
   `Basiskomposition.kt` für die spätere Übergabe der Worker-Fabriken.
   [slice-791](../in-progress/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) §3 B benennt
   `ObjectComponent.kt` für den späteren Import und führt `Basiskomposition.kt` als Aufrufer der
   Sperrlesung und der Typabfrage auf. Die Aufruferliste erteilt kein Schreibrecht. Beide Pfade
   bleiben für 567 und 791 bis zum Abschluss von 799 in `done/` ohne Anspruch und ohne Änderung.
   [slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) §3 B benennt allein
   `ObjectComponent.kt` für die Sperre aus dem Activity-Kontext. Für 776 bleibt die Datei bis zum
   Abschluss von 799 und 791 in `done/` und der Übergabe nach §4 von 776 ohne Anspruch und ohne Änderung.
   [slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)
   §3 B benennt `ObjectComponent.kt` für Schreibvertrag und Relationswege. Die Objektkomponente und
   gemeinsame Tests bleiben für 568 bis nach 799, 791 und 776 in `done/` und bis zur Übergabe
   nach §4 von 568 ohne Anspruch und ohne Änderung.
   [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) §3 B benennt
   `Basiskomposition.kt` für die spätere Verdrahtung. Bis zur Übergabe nach 568 in `done/`
   bleibt die Datei für 642 ohne Anspruch und ohne Änderung.
   Bei einem Anspruch oder einer Änderung greift die Sperre.

Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben.

**Pfadabgleich am 2026-12-30.** Auf `main` bei `b58b3b6fe` und in den laufenden Zweigen und
Arbeitsbäumen einschließlich der Prüfbäume sind beide Kotlin-Pfade aus A frei. Die Änderungen an
`MemoryDatabase.kt` und `PostgresUnitOfWork.kt` in
[slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)
betreffen die Bestätigung von Urhebern. Die drei Portverträge sind unverändert. 562 C hält die
Laufzeitbindung aus 304 und ändert auch `ObjectMutationCommandRightsTest.kt`, `ObjectValidationFixture.kt`
und `InMemory.kt`.
[slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
nutzt `RelationCommandsFixture.kt` für die Prozessfälle. Die Basiskomposition geht nach diesen beiden
Läufen an [slice-572](../done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) §3 B.

Nach dem [Planreview zum Parallelstart](../../../reviews/2026-12-30-slice-799-plan-review-parallel.md)
ohne offenen Befund hat der Planner auf `main` bei `453a57b01` Pläne, Zweigdiffs und Arbeitsbäume von
562, 699 und 572 einschließlich der Prüfbäume erneut abgeglichen. Die Korrekturen von 699 an der
Prozessfortsetzung betreffen keinen der beiden Kotlin-Pfade aus A. Beide sind frei, die verwendeten
Portverträge unverändert. Die Überschneidung in `harness/README.md` und `harness/sensors/test.md`
bleibt auf die eigenen Angaben aus §3 A begrenzt.

**Abgleich des Implementers vor A.** Auf `main` bei `c329ab525` und in den Arbeitsbäumen von
562, 699 und 572 einschließlich des Prüfbaums von 699 und beider Messbäume von 304 sind beide
Kotlin-Pfade aus A frei. Geprüft sind die Abschnitte 3 und 4 der laufenden Pläne, Zweigdiffs und
Arbeitskopien einschließlich nicht verfolgter Dateien. `Persistence.kt` mit `UnitOfWork`, `Transaction`
und `TenantRegistry` ist in allen Bäumen bytegleich. Die Bestätigungssperren von 562 betreffen
weder die Vorprüfung noch die anschließende Lesetransaktion. Die beiden Sensorpfade teilen sich
die Läufe nach der Abgrenzung in §3 A.

**Abgleich vor der Nacharbeit an A am 2026-12-31.** Auf `main` bei `24c68a5bf` und in den
Arbeitsbäumen einschließlich Prüfbäumen von 567, 568, 572, 642, 776, 791, 798 und 799 sind die
Pläne (§§3 und 4), Zweigdiffs und lokalen Änderungen einschließlich neuer Dateien abgeglichen.
Die beiden Kotlin-Pfade aus A ändern sich allein in 799. Die drei Portverträge sind unverändert.
Es gelten die Ausnahmen und Sperren aus §4 auf diesem Hauptzweigstand. 798 nennt
`ObjectTransactions.kt` als Arbeit von 799.

**Sperre bis B.** Der Anspruch liegt vor dem Bau auf `main`. Ein eigener Implementer übernimmt 799
in eigenem Zweig und Arbeitsbaum und wiederholt den Abgleich vor dem ersten Code. A darf neben dem
eigenen Plan allein die Dateien aus §3 A ändern, auf den beiden Sensorpfaden ausschließlich die
eigenen Angaben im Fall-Commit. Die übrigen Arbeiten aus §3 B bleiben gesperrt, auch
Objektkomponente, gemeinsame Tests und Fixtures, Referenzanwendung, Signaturstand, JVM-Sollformen,
gemeinsame Sensorfassung, Matrix und Stempel. 799 erhebt bis zur Übergabe keinen Anspruch auf diese
Pfade. Kein Teil geht vorab nach `main`.

**Start von B.** 562, 699 und 572 liegen auf `main` in `done/`. Die Integration folgt
304 → 562 → 699 → 572 → 799. Die Koordination übergibt die Basiskomposition mit Modulschutz,
beide Konstruktorformen, die Testaufbauten und gemeinsamen Nachweise ausdrücklich. Der Implementer
hält hier Hauptzweig-Commit und übergebene Pfade fest, übernimmt den Stand in den eigenen Zweig
und wiederholt den Abgleich aus Nr. 3 für alle betroffenen Pfade. Die Ausnahme für A zu 562, 572 und 699 entfällt.
Die späteren Übergaben nach Nr. 3 bleiben gesperrt.
Bei fehlender Übergabe, geändertem Vertrag oder weiterer Überschneidung ruht die betroffene Arbeit.
Der Implementer meldet sie vor der Änderung und wartet auf Klärung und erneuten Abgleich.

**Übergabe für B am 2026-12-31.** Die Koordination übergibt auf `main` bei
`a822abc44995c4ecf232bdc5cf0f286d21124d60` nach
304 → 562 → 699 → 572 die Basiskomposition mit Modulschutz, beide Konstruktorformen,
Testaufbauten und gemeinsame Nachweise für §3 B. Die Vorprüfung verwendet die bestätigte
Schreibbindung. `Basiskomposition.tenants` liefert die
Mandantenregistry. `unitOfWork` bleibt der von `ModuleWriteSession` geschützte Zugang.
Die getrennte Lesesicht `rightsReads` und die Bereitschaft der ausgegebenen Empfänger bleiben erhalten.
Die Verdrahtung von `moduleCreations` und `rightsMutation` in `ObjectComponent` bleibt wirksam.
`BlfModelComposition` bindet `rightsMutation` weiterhin nicht.

- `Basiskomposition.kt` und `ObjectComponent.kt` für den in §3 B beschriebenen Anschluss.
- In der Engine `ObjectMutationRightsOrderTest.kt`, `ObjectMutationCommandRightsTest.kt`,
  `ObjectComponentSpecTest.kt`, `FremderVertragInDerObjektoperationTest.kt`,
  `ObjectCommandsFixture.kt`, `ObjectValidationFixture.kt` und `RelationCommandsFixture.kt`.
- In den Kerntests `MutationRightsWorld.kt` und `ObjectPortKernelFixture.kt` mit der
  Verbindung zum bestehenden `ObjectMutationPreparationTest.kt` aus A. In der Referenzanwendung
  `IdentityMutationTenantTest.kt` für V8 und V9 von 799.
- `tools/repo/process-proof/soll.tsv` für beide Konstruktorformen der Basiskomposition,
  `harness/README.md` und `harness/sensors/test.md` sowie `harness/sensors/process-proof-check.md`
  für die eigenen Angaben. Gemeinsame Matrix unter `docs/developer/spec-abdeckung.md` und
  `stempel/` jeweils aus den zuständigen Läufen.

**Abgleich vor B am 2026-12-31.** `slice-799` enthält den übergebenen Hauptstand
`a822abc44995c4ecf232bdc5cf0f286d21124d60`. Geprüft sind §§3 und 4 der laufenden Pläne auf
`main` und in den Arbeitsbäumen von 567, 568, 642, 776, 791, 798 und 799, die Zweigdiffs und
die Arbeitsstände einschließlich neuer Dateien und des Prüfbaums für Embedded. Alle drei
Portverträge in `Persistence.kt` sind bytegleich. Die Kotlin-Pfade aus A und B, die Sollformen
beider Konstruktoren und die gemeinsamen Nachweise sind im Umfang der Übergabe frei.
Die laufenden Sensoränderungen betreffen jeweils die eigenen Fälle. Für die späteren
Übergaben gelten Nr. 3 und die Bindung an 798. Sämtliche Konstruktoraufrufe und Bindungen von
`rightsMutation` sind erneut abgeglichen. Die Basiskomposition und die acht Testaufbauten
aus §3 B binden die Rechteprüfung.

**Nacharbeit am 31.12.2026 um 10:20 MEZ.** Die Koordination übergibt zusätzlich
`DefaultAuthorizationStep.kt` und `ObjectCommandTenantTest.kt` nach §3 B.
Der Planner hat auf `main` bei `a822abc44` und auf dem Stand des ersten Reviews die §§3 und 4 der
laufenden Pläne auf Hauptzweig und Arbeitsständen von 567, 568, 642, 776, 791, 798 und 799, die
Zweigdiffs und alle Arbeitsbäume einschließlich der Prüfbäume und neuer Dateien abgeglichen.
Die zusätzlichen Pfade sind frei. 568 liest `EngineWorld.kt`. 799 nutzt den vorhandenen Aufbau.
`IdentityMutationTenantTest.kt` bleibt für die Anlagefälle bei 799. Die Verträge in `Persistence.kt`
sind unverändert. Die Überschneidungen betreffen die eigenen Angaben in `harness/README.md` und
`harness/sensors/test.md`. Die späteren Übergaben bleiben gesperrt. Der erneute Abgleich um 10:21 MEZ
umfasst zusätzlich die Übergabe von `MemoryPolicySystem.kt` für die Fabrik des vertragsgeprüften
Rechte-Guards. Der Pfad ist frei. 798 ändert im selben Paket `MemoryObjectCommands.kt` und `ObjectPortDefect.kt`.

**Abgleich der Prozessaufbauten am 31.12.2026 um 10:30 MEZ.** Der Planner hat die §§3 und 4 der
laufenden Pläne auf `main` bei `a822abc44` und in den Zweigen und Arbeitsbäumen von 567, 568, 642, 776,
791, 798 und 799 sowie die Zweigdiffs und alle elf Arbeitsbäume einschließlich der drei Prüfbäume
und neuer Dateien abgeglichen. Beim ersten Nachlauf sind `ProcessPseudonymKernelWorld.kt` und
`ProcessValidationKernelWorld.kt` in `blf-testing` frei. 568 liest die Fälle in `ProcessPseudonymStepTest.kt`
und `ProcessValidationStepTest.kt`. Die Korrektur der doppelten Anlage im gemeinsamen Speicher bleibt
auf die beiden Aufbauten begrenzt.

**Berührung:** [slice-063](../open/slice-063-log-der-ablehnungen.md),
[slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md),
[slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md),
[slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md),
[slice-750](../open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) und
[slice-770](../open/slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md) ändern `ObjectComponent.kt`.
Keiner läuft daneben, ausgenommen allein der eigene Unit-Fall von 568 aus §3 A seines Plans
mit den zugehörigen Sensorangaben. Die Sperre der in Nr. 3 genannten Pfade bleibt bestehen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-798](../in-progress/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) mit §3 B
beginnt. Die Ausnahme für 798 A umfasst allein S7 mit Vertragsfall und Unit-Fall am Double sowie
die zugehörigen Sensorangaben nach §4 von 798. Die Kern-Fixture bleibt bei 799. Nach der Übergabe
prüft 798 S7 am integrierten Kern erneut. Alle E2E-Zellen einschließlich M7 bleiben hinter 799.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): V8 und V9 gehen als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Ein weiterer Driving Port bestimmt die Sperrart vor der Prüfung des Mandanten, und
  seine Änderung liegt außerhalb von `ObjectComponent`.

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

- Jeder Versuch mit vorgezogener Sperrwahl liest den Mandantensatz in einer zusätzlichen Transaktion.
  **Ausgang:** weiter offen. In Profil A von `make skalierungsmessung` führt `Steuerung.kt` in
  `laden` die Anlage über `app.commands.create` aus. Die Zeile `LADEN` erfasst Einrichtung und
  Anlagen zusammen. Die spätere Durchsatzmessung der Neuberechnung trennt den Anteil der Vorprüfung
  an der Ladezeit nicht heraus. Das
  [Register](../observations/BEO-ALL/aufwand-der-mandantenvorpruefung-ungemessen/evidence/slice-799.md)
  hält die Messfrage offen. Die Lastmessung des Release-Gates trägt
  [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md) §2.
  Weist eine Messung nach [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) oder
  [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) die Zahl
  der Aufrufe je Mutation als Engpass aus, greift der Re-Evaluierungs-Trigger von
  [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md#re-evaluierungs-trigger).
- Ein gesperrter Mandant mit beschädigtem Modell antwortet mit `TENANT_SUSPENDED` statt mit dem
  Fehler des Modells (V3). **Ausgang:** entfallen. Der beobachtete Vorrang entspricht `SPEC-300`
  Nr. 3 b), d) und e). Der Aufruf darf das Modell bei dieser Sperre gar nicht lesen.
  V3 protokolliert für alle fünf Befehle nach dem Einstieg allein `Mandant NONE` und erhält
  `TENANT_SUSPENDED`. Die Kontrolle beim Anlegen mit aktivem Mandanten erreicht die Modelllesung
  und erhält `POLICY_UNAVAILABLE`.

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

### Plan und Vorprüfung

Das [Planreview vom 25.12.](../../../reviews/2026-12-25-slice-799-803-planreview.md) trennt in F-1
die Zugänge zur Datenhaltung. Bei gebundenem Mandantenmodell nimmt die Lesesicht bereits am Einstieg
den Rechtezähler. Die Vorprüfung braucht den regulären Zugang. Für F-2 führt der Aufbau der
Referenzanwendung V8 und V9 über die Objektkomponente. F-3 bindet die E2E-Fälle von slice-798 an
den integrierten Stand aus 799. Das
[Planreview zum Parallelstart](../../../reviews/2026-12-30-slice-799-plan-review-parallel.md)
prüft die Trennung von A und B und die Zuordnung des Datenbanknachweises.

**Was hat funktioniert.** In `ObjectTransactions.kt` prüft `prepareObjectMutation` den Mandantensatz
mit `NONE` im Raum des Aufrufs. Erst nach Rückkehr aus `unitOfWork.execute` beginnt der Leseauftrag
über `readUnitOfWork`. Bei fehlendem oder gelöschtem Satz lautet der Fehler `TENANT_UNKNOWN`,
bei Sperre oder Löschvormerkung `TENANT_SUSPENDED`.

**Was ging anders als geplant.** Das [Review A](../../../reviews/2026-12-31-slice-799-code-a.md)
fand in F-1 eine vertragswidrige Antwort, die A1 bis A3 nicht abdeckten. Die Vorprüfung folgte
dem aktiven Satz von B, obwohl der Aufruf das gesperrte A angefragt hatte. Die
[Nachschau](../../../reviews/2026-12-31-slice-799-code-a-r2.md) und die
[Teilverifikation](../../../reviews/2026-12-31-slice-799-verifikation-a.md) bestätigen die Korrektur
sowie die Ablage der ersten Laufbelege nach Abbau des Prüfbaums (F-2).

**Steering-Loop-Eintrag.** Die Unit-Fälle in `ObjectMutationPreparationTest` trennen den Schlüssel
der Anfrage vom Schlüssel der Antwort. A3 verlangt die Annahme einer wertgleichen, eigenen Instanz.
A4 hält die Anfrage nach A fest und variiert den Zustand des Satzes von B. Ohne Kennungsprüfung
öffnet sich bei aktivem B der Lesezugang. Eine Prüfung erst nach dem Auftrag lässt diesen normal
zurückkehren. A4 erkennt beide Fehler und verlangt bei jedem Zustand von B den Abbruch im Auftrag
mit `PERSISTENCE_UNAVAILABLE`. Das belegt den Abbruch am Double. Die Datenbankwirkung bleibt
außerhalb von A4.

| Stand ab `c329ab525` mit den Dateien aus §3 A | `make test` auf JDK 21 und 25, je JDK | Gegenproben mit `make test`, je JDK |
|---|---|---|
| A1 bis A3 am 30.12.2026 | Exit 0, fünf Fälle bestanden | Exit 2, 45 Fehlschläge in 16 Varianten, fünf Kontrollen grün |
| A1 bis A4 am 31.12.2026 | Exit 0, sechs Fälle bestanden | Exit 2, 73 Fehlschläge in 29 Varianten, sechs Kontrollen grün |

Die Zuordnung der Gegenproben steht in §3 A. Der gesonderte Gate-Lauf zu A1 bis A4 mit erzeugter
Matrix und Teststempeln endete mit Exit 0. Für Archiv, Persistenz und Keycloak meldete er
abweichende Eingangshashes der Integrationseinheiten. Die Teilverifikation ließ den gemeinsamen
Nachweis für B offen.

### Nachweis der Konstruktorformen

Auf `a822abc44` meldete `make process-proof-check` auf JDK 21 und 25 je 4.056 geprüfte Formen
ohne Befund, Exit 0. Auf `278a92561` wich je JDK eine Form ab. Der Konstruktor von
`Basiskomposition` übergibt die Registry an `ObjectComponent`. Der kombinierte Lauf endete mit
Exit 2. Nach dem Abgleich beider Konstruktorformen änderte sich in `tools/repo/process-proof/soll.tsv`
eine Zeile. Auf `ce7ba2efa` meldete der Formenvergleich auf beiden JDKs null Befunde. Die Prüfung mit
`make solid-check` meldete `MAX_LINES_PER_CLASS` für `ObjectMutationCommandRightsTest`, der
gemeinsame Aufruf endete mit Exit 2.

Vor dem Gesamtreview verwendeten `ObjectCommandTenantTest` und `ObjectMutationCommandRightsTest` den
gemeinsamen Aufbau `ObjectMutationCommandFixture`. Auf `40765541a` endete die Prüfung der Klassengröße
mit Exit 0. Die Konstruktorform mit den Kotlin-Vorgabewerten blieb unverändert.

### Gegenproben und Integrationsbelege vor dem Gesamtreview

Die zehn neuen Fälle der ersten Fassung von B bestanden auf JDK 21 und 25. Die Gegenproben auf `40765541a`
erzeugten je JDK 91 Fehlschläge in 32 Varianten. Die zehn unveränderten Kontrollen blieben grün.
Auf die Objektbefehle entfielen 50, auf Sperre und Konflikt 33, auf die beiden Anlagewege sechs
und auf den Aufbau zwei Fehlschläge. Die Zuordnung zu V1 bis V11 steht in §3 B.

| Stand | Geprüfter Umfang und Ergebnis |
|---|---|
| `278a92561` | `make test` mit der Verdrahtung, Exit 0. |
| `44026b320` | Tests und `make stempel-check` mit den neuen Fällen, Exit 0. Die Eingangshashes der drei Integrationseinheiten wichen ab. |
| `40765541a` | Tests und erste Matrix erfolgreich. `make integration-test` stoppte vor Docker wegen des fehlenden Vertragsberichts. Der gemeinsame Aufruf endete mit Exit 2. |
| `40765541a` am 31.12.2026 von 09:54:42 bis 10:04:10 MEZ | `make -j1 contract-test integration-test gates`, Exit 0. 637 Vertragsfälle bestanden. Beide DDL-Stempel galten. Archiv, Persistenz und Keycloak liefen neu und bestanden. `make stempel-check` meldete gültige Stempel. `ISO-07` für `unit-of-work` und `tenant-registry` bestand am Double und an PostgreSQL. |
| Derselbe Lauf | Beide JDKs mit je 4.056 geprüften Formen ohne Befund. Portsignaturen, Architektur, SOLID und Selbsttest der Abdeckungsmatrix bestanden. Alle 23 Module erreichten ihre Untergrenze. Die Umzugsbilanz gegen `a822abc44` erfasste 5.454 und 5.470 Fälle ohne Umzug. |
| Nach den Integrationsläufen | `make -j1 spec-abdeckung docs-check-host`, Exit 0. 5.056 Fälle mit Kennung, 565 Festlegungen ohne Nachweis im Bestand und null Befunde. |

Der Gate-Baum `45b273693743aa36d632c2df365ec67813d1060e` enthält die erzeugten Stempel.
Der Stand `aa0b1171b` unterscheidet sich davon in der nach den Integrationsläufen erzeugten
[Matrix](../../../developer/spec-abdeckung.md) und diesem Plan.

### Vorabtest der Verdrahtung

Am 31.12.2026 lief `make e2e-embedded` von 09:35:10 bis 10:15:38 MEZ auf
`278a92561920bacd538cb50d65cb033602fd9e64`. Die Wartezeit ab erster Anfrage betrug 0,004 s,
die Laufzeit 2.426,45 s. Der serielle Lauf mit Abbau endete mit Exit 0. Das Protokoll nennt
469 Methoden, 478 registrierte, gestartete und bestandene Fälle.

- `runId` war `openiam-durchstich-1993915-3322`.
- `artifactDigest` war `sha256:7357da7b0d801baad2706a04aa04c5f01b68aac73f4e2bb0a18eb213ecf7e8d3`.
- Die Fallliste trägt SHA-256 `d728e79cb87ee3b42dd6c70682f7f379e141debfa29787c46afabab425b66633`.
- `legion7i16` hatte 20 logische CPUs und 33.362.550.784 Byte RAM. Bei der Anfrage waren
  14.240.280.576 Byte verfügbar. Die Buchung von 8,25 GiB umfasste 4 GiB und 300 % CPU
  für den Build, 1 GiB und 200 % für PostgreSQL, vier Archivplätze mit je 512 MiB und 100 %,
  1 GiB und 100 % für den Generator sowie 256 MiB und 100 % für die Steuerung.
  Für zwei Gruppen lag keine Freigabe vor.
  Für PostgreSQL meldete die Messung 1.073.758.208 Byte als Spitze, 16.384 Byte über dem
  konfigurierten Wert von 1 GiB.
- Beim Start liefen `make process-proof-check` auf dem Hauptstand und der Testvorlauf zur Verdrahtung.
  Während des Laufs überschnitten sich die Prüfungen der Portsignaturen, der Prozessformen und der
  Klassengröße, `make test` samt Gegenproben, `make stempel-check`, `make contract-test`,
  `make integration-test`, `make gates`, `make spec-abdeckung` und `make docs-check-host` zeitweise
  mit Embedded. Die Prozessstichproben zeigen weitere Last aus anderen Projekten.
  Sie zeigen keinen weiteren E2E-Lauf dieses Repositorys.

Die Messwerte in Sekunden summieren CPU-Zeit und Drosselung je Gruppe über die erfassten Instanzen.
Die drei Listen der 222 Generator-IDs aus Lauf, Inspektion und Messung stimmen byteweise überein.

| Gruppe | Instanzen | CPU-Zeit | Drosselung |
|---|---:|---:|---:|
| Build | 1 | 1.426,228 | 127,821 |
| PostgreSQL | 1 | 755,224 | 0,297 |
| Archive | 45 | 665,697 | 11,523 |
| Generatoren | 222 | 300,418 | 320,392 |
| Steuerung | 1 | 173,788 | 0 |

**Keine Anrechnung.** Für den Vorabtest fehlt der lokale Stempel nach
[ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md).
Commit und Eingänge haben sich seitdem geändert.
Die 13 verglichenen Klassendateien zu `ObjectComponent` und `ObjectTransactions` stimmen zwischen
Vorabtest und dem ersten Reviewstand `aa0b1171b` überein. Für den Abschluss
gilt die vollständige Folge auf dem Lieferstand.

### Gesamtreview auf `aa0b1171b`

Das [Review von A und B](../../../reviews/2026-12-31-slice-799-code.md) führt drei Befunde.

- F-1 betrifft dieselbe Klasse wie F-1 aus A. Beide Autorisierungswege führen bei der zweiten
  Prüfung in `DefaultAuthorizationStep.resolve` zusammen. Die korrekte Anfrage nach A schloss
  auch hier eine Antwort mit dem Satz von B nicht aus.
- F-2 betrifft die Speicherbindung der neuen Fälle und der Kern-Fixture. Die vier Ergebnisse zu
  `ISO-07` galten für die dort geprüften Speicher. Die neuen lokalen Doubles führten eigene
  Operationen aus, die über diese Verträge nicht geprüft waren.
- F-3 betrifft die Beschreibung von `make test`. Eine Abweisung vor der Sperrwahl und eine
  Abweisung nach dem Rechtezähler lassen sich an ihren Zugriffen unterscheiden.

### Abgebrochener Abschlussversuch auf dem ersten Reviewstand

Am 31.12.2026 um 10:16:26 MEZ begann parallel zum unabhängigen Review ein neuer
Lauf von `make e2e-embedded` auf `aa0b1171bf52e4d69ff772b2b11cab62c3669f2e`.
Für `openiam-durchstich-2893835-20050` galten dasselbe serielle Rechnerprofil und dieselben
Limits wie für den Vorabtest. Die Wartezeit betrug 0,001 s. Beim Start waren 18.145.812.480 Byte
verfügbar. Die Prozessstichproben zeigen weitere Projekte und keinen anderen Make-Lauf dieses
Repositorys. Der Gesamt-Digest war `sha256:c79b24af26f2ddaa041512853c045460d26f94f83f67954f3a63b87fea5a8e60`.

Wegen der beiden HIGH-Befunde im [Gesamtreview](../../../reviews/2026-12-31-slice-799-code.md)
stoppte die Koordination den Lauf um 10:19:37 MEZ nach 191 s. Das Protokoll nennt den Abbau und
den Abbruch mit 143. Der Versuch zählt weder als bestandener Lauf noch als Anrechnung.

### Nacharbeit und unabhängige Nachschau

Die [Nachschau](../../../reviews/2026-12-31-slice-799-code-r2.md) bestätigt die Korrekturen zu
F-1 bis F-3 auf `f86deec42`. Sie nennt keine neuen Befunde.

**Was ging anders als geplant.** Die korrekte Anfrage nach A sichert keine der beiden Antworten
der Registry. In der Schreibtransaktion kann nach erfolgreicher Vorprüfung bereits eine Sperre
vorliegen. V12 trennt diesen Wechsel von der Antwort des Speichers. Die Probe sperrt A, liest
dessen Satz mit `SHARED` und ersetzt erst danach die Antwort durch den Satz von B. Der Abbruch mit
`PERSISTENCE_UNAVAILABLE` erfolgt vor dem Versionsvergleich. Der Rechtezähler bleibt nach der
Rücknahme auf null. Ein wertgleicher Schlüssel in einer anderen Instanz führt dagegen zur
Auswertung des gesperrten A und damit zu `TENANT_SUSPENDED`. Fehlt der Satz, gilt `TENANT_UNKNOWN`.

**Steering-Loop-Eintrag.** Bei zwei Prüfungen desselben Schlüssels mit verschiedenen Sperrarten
braucht jede Stelle ihre eigene Gegenprobe. A4 und V12 halten den angefragten Schlüssel fest und
variieren den Zustand der fremden Antwort. Für V12 läuft die reguläre Lesung über den
vertragsgeprüften Speicher. So kann dieselbe Probe die Sperrart und die Reaktion auf die fremde
Antwort auf beiden Autorisierungswegen und in beiden Zählermodi belegen.

**Was hat funktioniert.** Beim Wechsel zum gemeinsamen Speicher in `ObjectPortKernelFixture`
fielen die doppelten Anlagen desselben Mandanten in zwei Prozessaufbauten auf. Die Aktivierung
vergleicht dort den vollständigen Startsatz mit dem vorbereiteten Bestand. Die neuen Aufruffälle
verwenden `EngineWorld` oder die gebundenen Speicher der Referenzanwendung. Die Sensorbeschreibung
trennt die Abweisung in der Vorprüfung von der Rücknahme nach Zugriff auf den Rechtezähler.

| Stand am 31.12.2026 | Ergebnis |
|---|---|
| `5b2135b35` im Prüfbaum und `3b8c8fe7b` im Arbeitsbaum | Beide Testläufe endeten mit Exit 2. Je JDK 30 Konflikte im Aufbau der Pseudonymisierung und 17 in dem der Validierung. `make solid-check` auf `3b8c8fe7b` ohne Befund. |
| `df090783c` | Alle 47 Prozessfälle und alle zwölf Kontrollen zu V1 bis V12 bestanden auf JDK 21 und 25. |
| `df090783c` im Prüfbaum | `make test` mit 72 Varianten, Exit 2. Je JDK 148 erwartete Fehlschläge und zwölf grüne Kontrollen. Von den 63 Fehlschlägen an den Anlagewegen entfallen 57 auf V12. Bei `V7_skipVerify` scheitert der Zugriff auf den fehlenden zweiten Abschnitt der Spur. §3 B ordnet die Proben zu. |
| `df090783c` ab 10:34:39 MEZ | `make -j1 contract-test integration-test spec-abdeckung gates` mit 637 bestandenen Vertragsfällen. Die beiden DDL-Einheiten wurden übernommen. Archiv, Persistenz und Keycloak liefen neu und bestanden. `ISO-07` bestand für `unit-of-work` und `tenant-registry` am Speicherdouble und an PostgreSQL. Die Matrix meldete 5.058 Fälle mit Kennung, 565 Festlegungen ohne Nachweis im Gesamtbestand und null Befunde. Eine Planzeile mit 142 Zeichen führte anschließend im Doku-Gate zu Exit 2. |
| `30fd3394f` bis `f86deec42` | Umbruch und Gegenproben im Plan, erzeugte Matrix und Stempel. Dies sind alle Abweichungen zu `df090783c`. |
| `f86deec42` von 10:49:17 bis 10:52:39 MEZ | `make gates`, Exit 0. `make stempel-check` meldete gültige Stempel. Je JDK 4.056 geprüfte Formen ohne Befund. SOLID ohne Befund, alle 23 Module auf oder über ihrer Untergrenze. Die Umzugsbilanz gegen `a822abc44` ergab bei 5.454 und 5.472 Fällen sechs Hinweise auf vollständige Übernahme im Ziel und keinen Befund. |

Der geprüfte Baum `23d316bef63a844ff5dfc7b901c2554e7423580f` stimmt mit dem Baum der Nachschau überein.

**Grenze der Gegenproben.** Bei `V6_keepCounter` fängt `runCatching` im Auftrag den Konflikt ab,
bevor der Beobachter an `regular.execute` die Sperre einbringen kann. Beide JDKs melden
`ACCESS_DENIED` statt `TENANT_SUSPENDED`. Den stehengebliebenen Rechtezähler von eins statt null
zeigen V5 und beide V12-Fälle unmittelbar. In V6 greifen die Pflichtproben `skipRetry` und
`skipVerify`. V5 und V6 prüfen die vollständige Spur in der Reihenfolge des Aufbaus. V7 und V12
sortieren die Standlesungen je Abschnitt. Für die fachliche Zusage gilt die Reihenfolge der
Prüfungen aus §3.

### Verifikation und Validierung

Die [Gesamtverifikation](../../../reviews/2026-12-31-slice-799-verifikation-b.md) bestätigt am
Baum der Nachschau die drei Lieferpunkte, die Satztabelle im Umfang der Unit-Nachweise und
die Zuordnung der 18 neuen Fälle. Die fünf Eingangshashes der Integrationseinheiten stimmen mit den
Stempeln überein. Damit ist die offene Stempelfrage aus A geklärt.

Die [Validierung](../../../reviews/2026-12-31-slice-799-validierung.md) bestätigt für die geprüften
Befehle den Schutz an den Ports. Eine beim Einstieg wirksame Sperre bleibt auch bei einem
ausgefallenen Modell erkennbar. Tritt die Sperre während des Aufrufs ein, können Stände für die
Sperrwahl bereits gelesen sein. Die zweite Prüfung greift vor dem Versionsvergleich.
`ISO-07` prüft die Isolation der Mandanten in der Persistenz. Die Berichte umfassen keine
Gesamtabnahme nach [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).

### Abschlussläufe

Die Koordination startete am 31.12.2026 um 10:35:10 MEZ `make e2e-embedded` auf dem sauberen Stand
`df090783cc2e1b03a89a314413238b3b05bb278f`. Gegenüber dem von den Gates und der Nachschau
geprüften Stand `f86deec42` weichen allein Plan, Matrix und erzeugte Stempel ab.

**Embedded.** Die Wartezeit ab erster Anfrage betrug 0,001 s, die Laufzeit 2.348,76 s.
Der serielle Lauf mit Abbau endete um 11:14:18 MEZ mit Exit 0. Die Gruppe umfasste 92 Klassen
und 469 Methoden. Alle 478 registrierten Fälle starteten und bestanden. Die XML-Berichte führen
478 Fälle. Die Fallliste stimmt mit der des Vorabtests überein.

- `runId` war `openiam-durchstich-3233652-8744`, die Werkzeugversion `gradle-9.9.3-bin`.
- `artifactDigest` war `sha256:5dc85075f162f5eec7e8f02a6796ff771f96c9d194e84717fb737015505020e6`.
- Auf `legion7i16` waren bei der Anfrage 13.783.785.472 Byte verfügbar. Es galten dasselbe
  Rechnerprofil und dieselben Limits je Gruppe wie beim Vorabtest, insgesamt 8,25 GiB.
  Die Messung für PostgreSQL nennt eine Spitze von 1.073.778.688 Byte und damit 36.864 Byte
  über dem konfigurierten Wert von 1 GiB.
- Gleichzeitig liefen zeitweise `make test` im Prüfbaum einschließlich der Gegenproben und im
  Arbeitsbaum `make -j1 contract-test integration-test spec-abdeckung gates` und danach
  `make gates`. Die Stichproben zeigen Last aus anderen Projekten und keinen weiteren E2E-Lauf
  dieses Repositorys. Diese Momentaufnahmen sind unvollständig. Beim Lesen von
  `/proc/4077397/cgroup` war der betreffende Prozess bereits beendet.

Die drei Listen der 222 Generator-IDs aus Lauf, Inspektion und Messung stimmen byteweise überein.
Die Tabelle summiert die CPU-Zeit und die Drosselung in Sekunden je Gruppe.

| Gruppe | Instanzen | CPU-Zeit | Drosselung |
|---|---:|---:|---:|
| Build | 1 | 1.080,114 | 11,558 |
| PostgreSQL | 1 | 746,996 | 0,849 |
| Archive | 45 | 665,107 | 10,262 |
| Generatoren | 222 | 304,102 | 319,381 |
| Steuerung | 1 | 173,175 | 0,009 |

**Keycloak.** Die Koordination startete `make keycloak-e2e-embedded` am selben Stand
`df090783c` um 11:14:21 MEZ nach 0,3 s Wartezeit. Für denselben Rechner waren 9,75 GiB
gebucht. Bei der Reservierung waren 15.983.972.352 Byte verfügbar. Für den Build galten
5 GiB und 300 % CPU, für PostgreSQL 1 GiB und 200 %, für Keycloak 1,5 GiB und 200 %,
für zwei Archivplätze je 512 MiB und 100 %, für den Generator 1 GiB und 100 %,
für die Steuerung 256 MiB und 100 %. Der Runner erfasste Ports, Netze und Volumes je Projekt.

Der Aufruf endete nach 183 s mit Exit 0. Um 11:17:24 MEZ lagen beide Berichte vor.
`keycloakTest` mit `openiam-keycloak-97727-25623` bestand 14 Fälle, `ganzerWegTest` mit
`openiam-keycloak-129803-9821` einen Fall. Kein Fall wurde übersprungen. Die drei Berichte
beider Abschlussläufe nennen denselben sauberen Stand, dieselbe Werkzeugversion und denselben
Artefaktdigest. Die beiden Targets liefen nacheinander.

Die Stichproben zeigen parallele Web-Prüfungen und einen Aufruf von `make -k gates`.
Die Zuordnung dieses Aufrufs blieb offen, da der Prozess bei der Nachprüfung schon beendet war.
Alle sieben Generatoren endeten mit Exit 0. Bei zwei Generatoren war die Kontrollgruppe beim
letzten Leseversuch bereits abgebaut. Die Summen in Sekunden beruhen für jeden Generator auf
dem letzten vollständigen Messpunkt.

| Gruppe | Instanzen | CPU-Zeit | Drosselung |
|---|---:|---:|---:|
| Build | 1 | 144,597 | 3,967 |
| PostgreSQL | 2 | 11,560 | 0 |
| Keycloak | 2 | 109,574 | 59,666 |
| Archive | 3 | 4,404 | 0,038 |
| Generatoren | 7 | 8,253 | 8,818 |

Die beiden Laufzeiten ohne Wartezeit ergeben zusammen 2.531,76 Sekunden. Damit ist die Schwelle
von 1.200 Sekunden überschritten. [Welle 004](../wave-004-kern.md) §3 wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.

### Beobachtungs-Register und Folge

Je Klasse hält `evidence/slice-799.md` den Fund fest.

- Für F-1 des Planreviews erfasst `BEO-ALL/transaktionszugang-mit-sperre-vor-der-ersten-lesung` die
  Wirkung des Zugangs auf die Sperre vor der ersten Lesung.
- F-2 und F-3 des Planreviews betreffen `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` und
  `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge`.
- F-1 und F-2 aus A betreffen `BEO-ALL/zustand-ohne-pruefung-des-antwortschluessels` und
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt`.
- F-1 des Gesamtreviews zählt mit dem ersten Befund aus A als ein Vorgang. F-2 und F-3 gehören zu
  `BEO-ALL/fake-eines-ports-ohne-vertragslauf` und
  `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle`.
- `BEO-ALL/fall-rot-an-anderer-stelle` hält die Grenze der zusätzlichen Gegenprobe `V6_keepCounter` fest.
- Die Messfrage aus §6 trägt `BEO-ALL/aufwand-der-mandantenvorpruefung-ungemessen`.
- `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` trägt die Laufzeiten für die Prüfung von T3.

[slice-798](../in-progress/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) §3 B
trägt in M7 das Anweisungsprotokoll der Basiskomposition und wiederholt S7 am integrierten Kern.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`). Der Slice ändert `blf-engine`,
`blf-security`, die Tests in `blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Im [Register](../observations/README.md) am 2026-12-30
erneut geprüft. Zu `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` belegen A1 bis A4 die Kennung und
Sperrart von `find`. Zu `BEO-ALL/pruefung-nach-der-sperre-ohne-festes-lesebild` prüfen V5 und V6 den
Wechsel zwischen den Transaktionen.

Alle berührten Sub-Areas GF.
