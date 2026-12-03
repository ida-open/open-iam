# Slice slice-134: `make contract-test`: Gerüst im Testkit und Fälle der vorhandenen Driven Ports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** `SPEC-078` · `SPEC-299` · `SPEC-081` · `SPEC-441` · `SPEC-500` · `SPEC-121`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-134`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Testkit `blf-testing` bietet je Port einen Einstieg, der die Fälle des Ports gegen einen Adapter ausführt
(`SPEC-299` Nr. 2 d)), und `make contract-test` fährt diese Fälle gegen Testdoubles der Driven Ports, die heute in
`blf-api` stehen: `UnitOfWork`, `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `RecordStore`,
`TenantRegistry`, `AuditLog`, `SecretProvider` und `Clock`. Das Target schreibt den Bericht nach `SPEC-081` (JUnit XML
und JSON, die Fixture-Kennung als `ruleId`), steht in `make gates` und mit seiner Zeile in `harness/README.md` §Sensors.
Alle weiteren Ports bringen ihre Fälle mit ihrem Slice in dieses Gerüst.

Bestand bei der Planung: `blf-testing` hat nur eine Build-Datei, ein Target `contract-test` gibt es nicht, und von den
neunundzwanzig Driven Ports der geschlossenen Liste (`SPEC-279` Nr. 1) stehen heute zwölf als Deklaration in `blf-api`
bzw. `open-iam-api`. Das Gate läuft deshalb allein über die registrierten Ports und ist am Bestand grün; die
Vollständigkeit gegen die geschlossene Liste prüft `slice-147`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Ports, die noch nicht deklariert sind — jede Familie bringt Deklaration und Fälle in einem Slice (`slice-135` bis
  `slice-143`).
- `TGT-CT` für `ProvisioningTarget` und `POL-CT` für `PolicyPort` — ihre Verträge werden mit der Angleichung der Ports
  gelesen, `slice-141` bzw. `slice-137`.
- Prüfung gegen die geschlossene Liste (Exit `2` für einen Port ohne Fall, `SPEC-299` Nr. 1 b)) und Beispiel-Adapter
  `OWN-ADAPTER-01` bis `-05` — `slice-147`; vorher wäre das Target rot, solange ein Port der Liste fehlt.
- Adapter und Testumgebung (PostgreSQL) — `wave-003-persistenz`; hier allein Testdoubles
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): Tests mit Testumgebung laufen
  außerhalb von `make gates`).
- `make api-compatibility-check` und ABI-Vergleich — `wave-008-release`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein Einstieg je Port in `blf-testing` führt die Fälle gegen den übergebenen Adapter samt Mitteln für
      `initialState` und Lesen des Zustands und Fehlerinjektion (`SPEC-299` Nr. 2 d)); `make contract-test` schreibt
      Bericht nach `SPEC-081`, endet mit Exit 0, 1 oder 2 nach `SPEC-121` Nr. 4 und steht in `make gates` samt Zeile in
      `harness/README.md` §Sensors.
- [x] Die Fälle `PERS-CT` (`SPEC-441` Nr. 9) der vorhandenen Persistenz-Ports samt `ISO-01` bis `ISO-07`, `SPV-CT-01`
      bis `-03` und `CLK-CT-01` laufen grün gegen ein vertragskonformes Testdouble und rot gegen eines mit eingespielter
      Verletzung, je Fall unter Mutation; ein Fall, dessen Teil die Signaturen nicht tragen, fehlt im Bericht oder
  trägt den
      Vermerk `teil` (§3, „Benannt statt gebaut“ und §6 nennen den Träger je Fall).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main` | neu | Berichtsform (`SPEC-081`), Fallform, Fehlerinjektion, Parallelläufer; je Port ein Einstieg mit Fällen (öffentliche API des Testkits, `SPEC-299` Nr. 2 d)) |
| `blf/testing/blf-testing/src/test` | neu | Testdoubles der zehn Ports samt eingespielter Verletzungen (`Defect`); `ContractGateTest` fährt die Fälle gegen die vertragskonformen Doubles (Berichtsquelle von `make contract-test`), `ContractViolationTest` je Verletzung gegen die Fälle, die rot werden müssen, `ContractReportTest` die Berichtsform |
| `tools/repo/contract-test.sh` | neu | Aufrufskript: ruft Gradle, liest den Bericht, bildet Exit 0, 1 oder 2 nach `SPEC-121` Nr. 4 |
| `tools/repo/gradle.sh` | update | Aufruf `contract`: Test-Task des Testkits ohne Netz, Ablage des Berichts |
| `repo.mk`, `harness/README.md` | update | Target `contract-test` in `make gates`; Zeile in §Sensors im selben Commit (`AGENTS.md` §4) |
| `docs/developer/bauen-und-testen.md` | update | Zeile des Targets in der Tabelle der Targets (öffentlicher Vertrag des Repos für Entwickler) |
| `harness/sensors/` | keine Änderung | Eine Sensor-Beschreibung je Target ist keine Pflicht des Doku-Gates; die Zeile in §Sensors trägt den Vertrag |
| `stempel/` | update | Stempel der neuen Prüfeinheiten `test-blf-testing-jdk21` und `-jdk25` schreibt allein der Lauf (`AGENTS.md` §3.8, [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)); `repo.mk`, `gradle.sh` und die Sensor-Zeile sind Eingang des Rahmens, die übrigen Stempel ändern sich mit |
| `blf/testing/blf-testing/build.gradle.kts` | keine Änderung | Die Allowlist nach `SPEC-061` nennt allein Projektkanten; JUnit kommt aus `openiam.library` |

**Stufe nach `SPEC-054`:** `make contract-test` ist ein Gate-Lauf ohne Testumgebung (Testdoubles im Speicher, ohne
Docker und ohne Netz); Closure und Release fahren dasselbe Target, die Fälle gegen PostgreSQL kommen mit
`wave-003-persistenz` und laufen nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
außerhalb von `make gates`.

**Gemessen vor dem Code (Bestand `blf-api`, `SPEC-441` Nr. 9, `SPEC-500`, `SPEC-304` Nr. 1):**

| Port (`portId`) | Fälle laut Spezifikation | Mit dem Bestand der Signatur baubar | Nicht baubar, weil im Port nicht vorhanden |
|---|---|---|---|
| `UnitOfWork` (`unit-of-work`) | `PERS-CT-01`, `-03`, `ISO-07` | Abbruch, Fehlerinjektion beim Commit, Sperre des Mandanten (Zusammenspiel mit `TenantRegistry`) | Zustandswechsel `SUSPEND` von `ISO-07` (`TenantRegistry.update`) |
| `ObjectStore` (`object-store`) | `PERS-CT-01`, `-04`, `ISO-01`, `-03` | Abbruch von `insert` und `update`, veraltete `expectedVersion`, Lesen und Ändern über die Mandantengrenze | Historie, Gleichheitsformen, `@Unique`, `delete`, `UNIQUENESS_VIOLATED`, `OBJECT_REFERENCED` (`PERS-CT-04`, `ISO-02`, `-04`) |
| `RelationStore` (`relation-store`) | `PERS-CT-01`, `-04`, `ISO-01`, `-03` | Abbruch von `insert` und `delete`, veraltete `expectedVersion`, `bySource` und `byTarget` über die Mandantengrenze | `RELATION_INVALID` für fehlendes Ziel, `max` 1 und Ziel in B (`PERS-CT-04`, `ISO-05`), `after` von `byTarget` |
| `OutboxStore` (`outbox-store`) | `PERS-CT-01`, `-05`, `-13`, `ISO-01`, `-06` | Abbruch von `append`, Werte unverändert, gleiche `eventId` in zwei Mandanten | `markSent`, `markHandled`, `unsent`, `unhandled`, `trace` (`PERS-CT-05`, `-13`; `ISO-06`: der Worker von A liest über `unsent`) |
| `RecalculationStore` (`recalculation-store`) | `PERS-CT-01`, `-06`, `-12`, `ISO-01` bis `-03`, `-06` | Abbruch, veraltete `leaseVersion`, `find`, `findByCause`, `due` je Mandant, Auswahl und Ordnung von `due` | Vereinigung der Urheber, `list`, `unattachedCauses`, `countQuarantined`, Aktivierungsaufträge (`PERS-CT-06`, `-12`) |
| `RecordStore` (`record-store`) | `PERS-CT-01`, `-09`, `-10`, `-14`, `ISO-01` bis `-04` | Abbruch, `update` mit abweichendem `expected`, Sperren von `get` (Warten, Vorrang, Wiedereintritt), `find` über Primärschlüssel und Index mit `equals`, `to`, `limit`, Schreibweise von `TEXT`-Werten | `delete`, `insertIfAbsent`, `RecordViolation`, `count`, `from`, `after`, `descending`, Seiten, `eraseTenant`, Typ `uuid` (`PERS-CT-09`, `-10`, `-14`, `ISO-04`) |
| `TenantRegistry` (`tenant-registry`) | `PERS-CT-01`, `-11`, `ISO-07` | Abbruch von `insert`, `find` nach `insert` unverändert, Sperren `SHARED` und `EXCLUSIVE` (Warten, Vorrang), Sperre eines Mandanten betrifft den anderen nicht | `update` samt `version`, Einträge von `locks` (`PERS-CT-11`), Zustandswechsel (`ISO-07`) |
| `AuditLog` (`audit-log`) | `PERS-CT-01`, `-07`, `ISO-06` | Abbruch nach `append`, zwei gleichzeitige `append` ohne Verzweigung, Kopf nach Abbruch unverändert, Kette je Mandant und Installation, Kopf von A sperrt B nicht | `AuditChainStore` (`PERS-CT-07` für `lockHead` und `records`) |
| `SecretProvider` (`secret`) | `SPV-CT-01` bis `-03` | alle drei | — |
| `Clock` (`clock`) | `CLK-CT-01` | der Fall | — |

Alles aus der Spalte „nicht baubar“ trägt `slice-135` (Signaturen nach `SPEC-441` Nr. 3 bis Nr. 6 und `SPEC-446`,
mit den Fällen im Gerüst dieses Slice); die Fälle der noch nicht deklarierten Ports tragen `slice-135` bis
`slice-143`. Ein Fall, dessen Aufbau ein fehlender Teil verlangt, ist nicht abgeschwächt gebaut, sondern fehlt;
sein Orakel steht in dieser Tabelle als nicht gebaut.

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- Die Teile der Fälle in der Spalte „nicht baubar“ — Träger `slice-135`.
- `ISO-08`, `ISO-09` (`slice-142`) und die Contract-Szenarien der Driving Ports (`SPEC-299` Nr. 2 b)) — `slice-140`
  bis `slice-143`.
- `ISO-04` für `ObjectStore` und `RecordStore` (zweiter Wert in A ist `UNIQUENESS_VIOLATED` bzw. `RecordViolation`) und
  `ISO-05` — `slice-135`; der Teil „je Mandant einmal zulässig“ von `ISO-04` ist für `RecordStore` gebaut.
- Prüfung der Vollständigkeit gegen `SPEC-279` Nr. 1 und `OWN-ADAPTER-01` bis `-05` sowie die Anwenderdokumentation
  (`SPEC-299` Nr. 4) — `slice-147`.
- `ISO-06` für Löschprotokoll, Tresor und Schlüsselsatz sowie für den Kettenkopf des `AuditChainStore` — Ports ohne
  Deklaration, `slice-135` und `slice-138`.
- Fälle gegen PostgreSQL — `wave-003-persistenz`; `PersistenceSubject` und die Fabriken des Aufrufers sind dafür der
  Zugang.

**Entscheidungen dieses Laufs (Architect-Frage aus §6, zur Bestätigung im Review):**

- Die Testdoubles stehen in der Test-Quelle von `blf-testing` (`SPEC-299` Nr. 5 nennt den Beispiel-Adapter dort); die
  öffentliche API trägt allein Einstiege, Fallform, Bericht und Fehlerinjektion. Ein Anwender bekommt so keine zweite,
  ungeprüfte Umsetzung der Ports als Vorbild.
- Die Fälle liegen als Code vor: `PortContractFixture` (`SPEC-078`) ist je Fall die Folge Aufbau, Aufruf, Orakel im
  Quelltext, nicht als Datensatz; `portId`, `adapterId` und die Fixture-Kennung stehen im Bericht.
- Jeder Fall legt seine Mittel für `initialState` offen: Den Zustand stellt der Fall über die Operationen des Ports in
  der Transaktion der `UnitOfWork` her; wo der Port nicht liest (`OutboxStore.append`, `AuditLog.append`), übergibt der
  Aufrufer einen Leser (`OutboxReader`, `AuditReader`); für `RecordStore` nennt der Aufrufer die Tabelle, die er
  deklariert hat (Spalten und Index stehen in der KDoc des Einstiegs).
- Die Mandanten der Fälle heißen `contract-a` und `contract-b`; der Aufrufer legt sie in seiner Datenhaltung an.
- Der Geltungsraum von `TenantRegistry.find`, `insert`, `update` und `list` steht in `SPEC-441` Nr. 3 f); die Lücke aus
  dem Bericht der Implementierung ist damit geschlossen. Das Ereignis der Kette der Installation trägt
  `installationId` (`SPEC-123`, `slice-055` §3); der Fall setzt für das Ereignis der Installation `tenantId` =
  `contract-installation`, weil `AuditEventDraft` kein Feld
  `installationId` führt (Träger `slice-055` §3).
- Die Fallform als Code ist nach `SPEC-078` zulässig; die Doubles folgen dem Vertrag (`insert` überschreibt nicht,
  Prüfung des Geltungsraums bei `TENANT(t)`, `list` nach den UTF-8-Bytes der Kennung).
- Ein Fall „wartet“, wenn er nach `ContractTiming.waitWindow` nicht fertig ist; das Fenster ist die einzige Wartezeit
  ohne Zustandsabfrage und für die negative Aussage nicht vermeidbar (`SPEC-087`); jede positive Aussage wartet auf
  eine Frist (`deadline`), nie auf eine feste Zeit.
- Exit nach `SPEC-121` Nr. 4: 0 bei Bericht `PASS`; 1 bei Bericht `FAIL` oder einem Test des Testkits, der rot ist,
  obwohl der Bericht `PASS` trägt (ein Fall, der unter seiner Verletzung nicht rot wird); 2, wenn der Bericht fehlt oder
  nicht lesbar ist, Gradle nicht startet oder kein Fall lief.

**Gelesen wurden (nicht geändert):** `SPEC-078`, `SPEC-081`, `SPEC-087`, `SPEC-121` Nr. 4, `SPEC-299` Nr. 2 und Nr. 5,
`SPEC-304` Nr. 1, `SPEC-441` Nr. 2 bis Nr. 9, `SPEC-446` Nr. 3, `SPEC-500`. Der Diff ändert keine Stelle der
Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-052` und `slice-055` liegen in `done/` (die Fälle bauen auf den Signaturen
von `RecordStore`, `TenantRegistry` und `AuditEventDraft`), und kein Slice, der `blf-testing` oder `repo.mk` ändert,
liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Fehlerinjektion (`SPEC-087`) verlangt Mittel jenseits der
  beiden Liefer-Punkte; sie wandert in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-078`, `SPEC-299` Nr. 2 oder `SPEC-441` Nr. 9 wird geändert, oder
  `slice-052`/`slice-055` ändern die Signaturen erneut.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Double, das den Vertrag nachbaut, liest ihn falsch, und die Fälle belegen dann nur das Double (Eine Sicherung hält
  im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`)) — **Ausgang:** entfallen
  für das Gebaute: Der Katalog der Verletzungen (`Defect`) deckt jeden Fall, die Mutationen am Double sind rot; der
  Vertrag gegen eine Datenbank ist Sache von `wave-003-persistenz`.
- Der Ort der Testdoubles (Test-Quelle von `blf-testing` nach `SPEC-299` Nr. 5 oder öffentliche API) war nicht
  festgelegt — **Ausgang:** entfallen; Test-Quelle, bestätigt im Review (F-18).
- `make contract-test` fährt vorab `make test` und danach Gradle auf `blf-testing`; das Gate wird um etwa eine Minute
  länger (Review F-14). — **Ausgang:** weiter offen; Trigger: das Gate überschreitet die Laufzeit, die ein Slice
  vorgibt, oder der Stempel der Einheit `test-blf-testing` deckt den Bericht.
- Ein Timeout, den der Fall selbst hält (Sperre des Falls, Signal des Adapters), ist `FAIL` mit Exit 1 statt `ERROR`
  mit Exit 2 (`SPEC-087`, `SPEC-121`); die Trennung von Blockade-Verletzung und Ausfall der Infrastruktur ist eine
  Lesart. — **Ausgang:** weiter offen; Trigger: der Architect bestätigt die Lesart oder die Spezifikation legt sie fest.
- Die Doubles prüfen den Geltungsraum bei `TENANT(t)` mit eigenen Fehlertypen (`ScopeMismatch`,
  `MemoryUniquenessViolation`), weil `blf-api` keinen deklarierten Fehlertyp führt. — **Ausgang:** weiter offen;
  Träger: `slice-135`; Trigger: Start des Slice, der den Fehlertyp deklariert.
- Die Teile der Fälle, die die heutigen Signaturen nicht tragen (§3, Spalte „nicht baubar“), fehlen im Bericht. —
  **Ausgang:** weiter offen; Träger: `slice-135` bis `slice-143`, Trigger: Start des jeweiligen Slice.
- Ganze Fälle fehlen im Bericht: `PERS-CT-05` und `-13` des `OutboxStore` (`markSent`, `markHandled`, `unsent`) und
  `ISO-05`, dazu die Teile der Fälle mit Vermerk `teil` (Verifikation V-2). — **Ausgang:** weiter offen; Träger:
  `slice-135` je Fall (Signaturen nach `SPEC-441` Nr. 3 bis Nr. 6 und `SPEC-446`); Trigger: Start von `slice-135`.
- Ein Timeout, den der Fall selbst hält, ist `FAIL` mit Exit 1; `SPEC-087` sagt dazu nichts. Die Doku-Zeilen nennen die
  Ausnahme (Verifikation V-3). — **Ausgang:** weiter offen als Lesart der Spezifikation (Architect bestätigt); Trigger:
  `slice-135` deklariert den Fehlertyp am Port.
- Die Prüfung des Geltungsraums der Doubles hat außer am `ObjectStore` keinen Beobachter: Entfällt sie in
  `RelationStore.insert`, `OutboxStore`, `RecalculationStore` oder `RecordStore`, bleibt jeder Test grün (Verifikation
  V-4). — **Ausgang:** weiter offen als Grenze; folgenlos für die heutigen Fälle; Trigger: ein Adapter-Slice von
  `wave-003-persistenz` fährt die Fälle gegen eine Datenbank, oder `slice-135` ergänzt den Beobachter je Double.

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

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die Verifikation
  auf einer anderen Maschine als der Bauer. `make contract-test` führt 38 Fälle gegen Doubles im Speicher, 13 von 14
  Mutationen der Verifikation sind rot, `make contract-test-probe` fährt zehn Fälle über die drei Exit-Zweige. Der
  Katalog der Verletzungen deckt jeden Fall (je rot). Beleg: Die drei Durchstich-Targets enden auf `main` (a4736e05)
  mit Exit 0, `make gates` auf dem Closure-Stand mit Exit 0; seit a4736e05 ändert keine Nicht-Markdown-Datei.
- **Was ging anders als geplant:** Die DoD sagte `PERS-CT` und `ISO-01` bis `ISO-07` voll zu; gebaut ist, was die
  Signaturen tragen, der Rest steht mit Träger `slice-135` in §3 und §6. Der Review fand 13 MEDIUM (u. a. Bericht ohne
  Teil-Vermerk und ohne `portId`, `ISO-06` mit falschem Mandanten, Wartefenster ab Faden-Start, Timeout als FAIL);
  alles Code-Mögliche ist behoben, die Spec-Lücken (`due`-Ordnung, Geltungsraum von `TenantRegistry`) hat der
  Architect geschlossen. Die Ausnahme „Timeout des Falls selbst ist Exit 1“ steht in der Doku und in §6.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-134-review.md),
  [Verifikation](../../../reviews/2026-12-03-slice-134-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Bericht, der
  Fälle zum Teil führt, trägt den Teil-Vermerk von Anfang an; ein Fall, der nur zum Teil gebaut ist, läuft nie unter der
  vollen Kennung ohne Vermerk. Eine Prüfung der Doubles hat je Eigenschaft einen Beobachter, sonst ist sie ein Satz im
  Code. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (V-2) und
  `BEO-ALL/tragende-stelle-ohne-fall` (V-4) traten wieder auf; die Funde stehen als Datei unter
  `evidence/` des jeweiligen Eintrags.
- **Folge-Slices:** `slice-135` bis `slice-143` (Fälle der übrigen Ports, Teile der Fälle), `slice-147`
  (Vollständigkeit); die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pflichtgate-ohne-stufe` (1×, offen): Stufe nach `SPEC-054` ist
jeder Gate-Lauf ohne Testumgebung, steht in §3 beim Target; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (1×,
offen): Bestand ist grün, weil das Gate allein registrierte Ports führt, Entscheidung in §1;
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (6×, verkörpert): Jeder Fall nennt seine Mittel für `initialState`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
