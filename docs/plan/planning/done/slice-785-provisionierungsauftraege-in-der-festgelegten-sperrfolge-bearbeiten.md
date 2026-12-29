# Slice slice-785: Provisionierungsaufträge in der festgelegten Sperrfolge bearbeiten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 6 · `SPEC-441` Nr. 2 und Nr. 3 · `SPEC-119` Nr. 3 · `SPEC-301` Nr. 6 a)
(Übernahme) · `SPEC-365` Nr. 3 · `SPEC-440` Nr. 5 l) — im Slice nicht geändert; den Satz zu `SPEC-386` Nr. 6 legt der
Architect vorher fest (§4).

**Verantwortlich:** Claude (Implementer), Zweig slice-785.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede ändernde Transaktion von `PROVISIONING_ORDER` sperrt den Rechtezähler zuerst und danach Objektzeilen,
Paar, Auftrag und Nachweis der Anlage in der Reihenfolge nach `SPEC-386` Nr. 6, sodass sie weder mit einem Befehl noch
mit dem Abschluss einer Activity in einen Deadlock gerät.

**Herkunft:** Befund F-1 des [Reviews zu den Sperren im Abschluss einer
Activity](../../../reviews/2026-12-25-spec-462-sperren-review.md).

**Ist, gelesen am 2026-12-25** (kein Deadlock ist nachgestellt):

1. **Rechtezähler fehlt.** Keine Transaktion von `OrderProcessor` sperrt ihn (`SPEC-386` Nr. 6).
2. **Die Zeilen stehen verkehrt.** Der Worker sperrt den Auftrag, dann das Paar, dann `account`. Das Überholen
   (`DesiredStateRecorder` · `record`) sperrt nach den Objektzeilen das Paar, dann den Auftrag. Zwei geteilte Sperren
   schließen einander nicht aus: Bei einem gewöhnlichen einzelnen Befehl bliebe der Deadlock auch mit geteiltem
   Rechtezähler. Behoben ist er erst, wenn alle dieselbe Folge nehmen.
3. **Eine Transaktion braucht womöglich mehr als die geteilte Sperre.** Das Ergebnis `VERIFIED` schreibt `account` und
   `account_of`. Liest das aktive Modell oder eine Regel sie als rechterelevant, verlangt `SPEC-386` Nr. 6 die Erhöhung.

Kein Deadlock liefert heute ein falsches Ergebnis; er kostet eine Wiederholung. Die Übernahme (`claim`) wiederholt nie:
Sie lässt den Auftrag bis zum nächsten Lauf liegen, auch einen Entzug.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-785-plan-review.md), F-1): Die Sperre
des Mandanten während eines laufenden Versuchs (P11 bis P13) trägt
[slice-788](../in-progress/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md). Sie braucht
zusätzlich eine Änderung des Lastenhefts.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `account` über `ObjectWriter` schreiben und den Bedarf der Erhöhung genau bestimmen —
  [slice-190](../open/slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md).
- Umzug auf die Bibliothek — [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) übernimmt
  die Reihenfolge und die Zellen.
- Keine Prüfung des Mandanten während eines laufenden Versuchs —
  [slice-788](../in-progress/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md).
  Hier beginnt
  allein keine Übernahme im gesperrten Mandanten; das verlangt `SPEC-301` Nr. 6 a) schon.
- Keine Reihenfolge der Ereignisse und Paare in den Relationswegen von `blf-engine` —
  [slice-568](../open/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (RE-1).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Rechtezähler:** Jede ändernde Transaktion sperrt ihn als erste Anweisung. P1 bis P3, P8 und P14 sind belegt,
      ihre Mutationen rot.
- [x] **Folge der Zeilen:** Worker, Überholen und Löschen sperren in derselben Folge. P4 bis P6 sind belegt.
- [x] **Zielaufruf und Übernahme:** Kein Zielaufruf hält eine Sperre, und im gesperrten Mandanten beginnt keine
      Übernahme. P7 und P10 sind belegt, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [x] Die Messwerte zu P9 stehen in der Closure-Notiz.
- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `OrderProcessor.kt` · `claim`, `releaseUnbound`, `whileLeased`, `recordDelivered`, `writeTransition` | update | ein gemeinsamer Eingang für ändernde Transaktionen, der den Rechtezähler sperrt und danach die Uhr liest; `claim` sperrt nach dem Rechtezähler den Mandantensatz geteilt; Paar vor Auftrag; `claim` und `releaseUnbound` wiederholen bei `CONFLICT` wie die übrigen |
| `OrderWriter.kt`, `Accounts.kt` | update | Objektzeile, Paar, Auftrag, Nachweis in dieser Folge sperren, bevor geschrieben wird; das Schreiben bleibt an der `leaseVersion` |
| `DesiredStateRecorder.kt` | update | Ziele je Identität aufsteigend nach `targetId`; je Paar danach sein Auftrag |
| `ProvisioningMutationParticipant.kt` · `replayDeletion`, Löschen des Quellobjekts | update | Paar vor Auftrag |
| `tools/repo/process-proof/soll.tsv` | update | Sollform des Konstruktors von `Basiskomposition`: Er übergibt `counters` an `OrderProcessor`; Signatur und übrige Formen bleiben |
| `OrderTransactions.kt` | neu | der gemeinsame Eingang: `reading` ohne Sperre, `changing` mit geteiltem Rechtezähler und Wiederholung, `once` mit wählbarer Sperre; die Uhr liest er nach der Sperre |
| `DesiredStateRecorder.kt` · mehrere Identitäten, Kettenkopf | update | Identitäten aufsteigend nach der Bytefolge der Kennung; die Ereignisse aller Paare hängt er am Ende einmal an, sonst läge der Kettenkopf zwischen zwei Paaren |
| `Basiskomposition.kt` | update | `CounterStore` an `OrderProcessor`; `CounterStore` ist Pflicht, ohne Vorgabewert; die Testaufrufe ziehen nach |
| `AuftragsdurchsatzMessung.kt` in `referenzanwendung/src/durchstich/`, `tools/repo/auftragsmessung.sh`, `tools/repo/auftragsmessung.init.gradle.kts` | neu | einmaliger Vergleich zu P9, kein dauerhafter Lauf und kein Target; kein Gate, kein Stempel. Er liegt im Quellsatz `durchstich`, weil er dessen Archiv und das Speicherziel nutzt; die Build-Datei bleibt unverändert |
| `SperrfolgeTest.kt`, `AuftragstransaktionenTest.kt`, `Sperrprotokoll.kt` in `open-iam-provisioning/src/test/` | neu | P1 bis P4, P7, P8, P10 und P14; die übrigen Tests des Moduls reichen `counters` |
| `SperrfolgeAmPortTest.kt` in `referenzanwendung/src/test/` | neu | P4 am Objektport und am Löschprotokoll |
| `AuftragssperrfolgeDurchstichTest.kt`, `Sperrhalt.kt`, `Speicherziel.kt` in `referenzanwendung/src/durchstich/` | neu | P5, P6, P7 und P10 gegen PostgreSQL |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Art der Sperre:** geteilt; erhöhend allein, wenn die Transaktion `account` oder `account_of` ändert. Sie liest
Paar und Konto vorab ohne Sperre, bestimmt daraus, ob sich etwas ändert, und vergleicht nach den Sperren. Zeigt sich
eine Änderung erst dann, beginnt sie mit erhöhender Sperre neu. Ein `VERIFIED` ohne Änderung am Konto bleibt geteilt.

**Warum nicht `ObjectWriter.prepare`** (am Code geprüft): Es nimmt `account` an und beantwortet den Bedarf für dessen
Attribute, genügt aber aus drei Gründen nicht:

- Für Relationen fragt es nichts: `EngineObjectWriter.prepare` übergibt eine leere Menge, `account_of` bleibt offen. Die
  Frage dazu, `prepareRelation`, ist `internal`.
- Es liefert allein die Art der Sperre. Die gelesenen Stände, die nach der Sperre zu vergleichen sind, und der Vergleich
  selbst (`ObjectMutationRights.verify`) bleiben in `blf-engine`.
- `ObjectComponent` bildet den Schreiber privat; die Komposition kann ihn `OrderProcessor` heute nicht reichen.

Die genaue Bestimmung braucht also eine Erweiterung des Vertrags. Sie gehört zu
[slice-190](../open/slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md),
der `account` ohnehin über `ObjectWriter` schreibt; bis dahin erhöht der Worker bei jeder Änderung am Konto. Das ist
sicher und kostet Durchsatz allein bei neuen und geänderten Konten.

Lesende Transaktionen (`superseded`, `refreshEvidence`, die Auswahl fälliger Aufträge) ändern nichts und sperren den
Rechtezähler nicht.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | je ändernde Transaktion ein Lauf: Übernahme; Verwerfen, Quarantäne und Warten in der Übernahme; ungebundenes Ziel; Nachweis vor der Anlage; gelieferte Kennung mit und ohne Lease; `activationPending`; jedes Ergebnis; `VERIFIED`; Folgetransaktion nach gescheitertem `VERIFIED` | erste Speicheroperation ist die Sperre des Rechtezählers im Mandanten des Auftrags | Unit | je Transaktion: Sperre entfällt; Sperre erst nach der ersten Lesung |
| P2 | `VERIFIED` legt `account` und `account_of` an; ändert allein ein Attribut; ersetzt `account_of`; lässt beides gleich; jedes andere Ergebnis | erhöhend in den ersten drei, sonst geteilt | Unit | stets geteilt; stets erhöhend; allein bei der Anlage erhöhend |
| P3 | das Konto ändert sich zwischen der Lesung vorab und den Sperren, sodass erst danach etwas zu schreiben ist | Neubeginn mit erhöhender Sperre, kein Schreiben unter geteilter | Unit | Vergleich nach der Sperre entfällt |
| P4 | Aufzeichnung der Sperren je Transaktion aus P1, beim Überholen, beim Löschen des Quellobjekts über den Port und aus dem Löschprotokoll; je mit wartender Prozessinstanz; Überholen einer Identität mit zwei Zielen in umgekehrter Folge der Konfiguration | Folge Rechtezähler, bei der Übernahme Mandantensatz, Objektzeile, Korrelationskennung, Prozessinstanz, dann je Paar Paar, Auftrag, Nachweis, zuletzt Kettenkopf. Ausnahme: Beim Anwenden des Löschprotokolls folgen die Zeilen der `account` auf die Paare, unter erhöhtem Rechtezähler | Unit | Auftrag vor Paar; Paar vor Objektzeile; Ziele in der Folge der Konfiguration |
| P5 | **nachgestellter Deadlock,** einzelner Befehl: Übernahme eines Auftrags, während `UPDATE_OBJECT` ihn überholt; eine hält nach ihrer ersten Zeilensperre an, in beiden Folgen | beide schreiben fest, kein `CONFLICT`; der überholte Auftrag ist `DISCARDED` oder seine Lease verloren, genau ein offener Auftrag bleibt | E2E, `make e2e-embedded` | Auftrag vor Paar im Worker, Rechtezähler bleibt geteilt |
| P6 | wie P5 mit `VERIFIED` samt Konto gegen das Überholen; mit dem Abschluss einer Activity mit zwei Befehlen, sobald [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) in `done/` liegt, sonst mit einer Transaktion, die den Rechtezähler ausschließlich hält | kein Deadlock; der Worker wartet, bis der andere festschreibt | E2E, `make e2e-embedded` | Objektzeile nach Paar; Rechtezähler fehlt |
| P7 | **langer Zielaufruf,** je in `find`, `apply` und vor der Antwort angehalten: Rolle zuweisen, Regelpaket aktivieren, denselben Auftrag überholen | alles schreibt fest, bevor der Zielaufruf endet; keine offene Transaktion des Workers; danach verwirft der Lauf sein überholtes Ergebnis | Unit, E2E | Zielaufruf in der Transaktion; Sperre über den Aufruf gehalten |
| P8 | `CONFLICT` in Übernahme und ungebundenem Ziel: einmal, bis zur Höchstzahl | wiederholt, der Auftrag ist im selben Lauf übernommen; bei der Höchstzahl unverändert und im nächsten Lauf wieder fällig, der nächste Auftrag läuft | Unit | `claim` gibt nach dem ersten `CONFLICT` auf |
| P10 | **gesperrter Mandant:** Sperre nach der Auswahl, vor der Übernahme, je `SUSPENDED` und `DELETION_PENDING`; danach Aufheben; daneben ein Mandant dahinter | keine Übernahme, kein Zielaufruf, Auftrag samt `leaseVersion` und Zählern unverändert, `processed` 0; nach dem Aufheben läuft er; der Mandant dahinter wird bearbeitet | Unit, E2E, `make e2e-embedded` | Mandant allein bei der Auswahl geprüft; Mandantensatz ohne Sperre gelesen |
| P14 | eine andere Transaktion hält den Rechtezähler ausschließlich, während der Worker (a) übernimmt, (b) einen schreibenden Aufruf freigibt; die Uhr läuft dabei weiter, bei (b) einmal bis der Rest der Lease gerade reicht, einmal darüber hinaus | (a) und (b) Lease ab dem Zeitpunkt nach der Sperre; (b) darüber hinaus `STOP`, kein Aufruf | Unit | Uhr vor der Sperre gelesen |
| P9 | **Durchsatz:** gleicher Bestand an Aufträgen mit einem Zielfake ohne Wartezeit, ein und zwei Replikate, daneben gewöhnliche Änderungen; vor und nach der Änderung; je mit neuen Konten und mit unveränderten | Bericht mit Aufträgen je Sekunde, Haltezeit und Wartezeit am Rechtezähler; gleiche Endstände. Kein Zielwert: Die Spezifikation nennt für Aufträge keinen | Messlauf außerhalb der Gates, je Konfiguration mindestens fünf Läufe, Median und Spannweite | — |

P5 und P6 halten allein die erste Seite an, nach ihrer ersten Zeilensperre. Die zweite startet danach. Sobald sie ihre
zweite Zeilensperre anfordert oder die Datenbank sie als wartend meldet (`pg_blocking_pids`), läuft die erste weiter;
der Fall wartet auf dieses Signal, nicht auf eine Zeit. Jede Folge ist ein eigener Lauf.

Jede Transaktion liest die Uhr, nachdem sie den Rechtezähler hält. `beforeWrite` prüft den Rest der Lease dort, nicht
davor.

Fällt der Durchsatz mit unveränderten Konten in P9 um mehr als ein Zehntel, geht der Befund vor der Closure an den
Architect. Der Plan nennt daneben den Abfall mit neuen Konten.

**Stand am Code zu P4 und P6:**

- **Kettenkopf bei mehreren Identitäten:** Der Fall mit zwei Identitäten in `SperrfolgeTest` überholt auch deren
  Aufträge und verlangt das Audit einmal am Ende. Unter der Mutation „Audit je Identität“ wird genau er rot.
- **Aufruf der Messung:** `bash tools/repo/auftragsmessung.sh <protokoll>`, beide Stände abwechselnd auf demselben
  Rechner, ohne weiteren Lauf daneben; der Stand vor der Änderung bekommt dasselbe Messprogramm. Jeder Lauf führt einen
  eigenen Mandanten mit eigener `SecretRef`: Dieselbe in zwei Mandanten weist `SPEC-357` Nr. 2 a) ab. Beide Replikate
  laufen in einer JVM.
- **Umfang der Messung:** Verglichen sind `09e5533b9` (alt) und `5a8a8b1d6` (neu) in der Folge alt, neu, neu, alt,
  alt, neu. Jeder Programmlauf misst nach einem Aufwärmlauf zweimal alle vier Reihen, je mit 230 Aufträgen; das ergibt
  sechs Werte je Reihe und Stand. Die Zahl ist nach einem Probelauf mit 300 festgelegt, vor der ersten Messung.
- **Stand der Messkopien:** neu ist `5a8a8b1d6`; alt ist `09e5533b9` mit den vier Dateien der Messung
  (`AuftragsdurchsatzMessung.kt`, `Speicherziel.kt`, `auftragsmessung.sh`, `auftragsmessung.init.gradle.kts`). In beiden
  las das Messprogramm Aufträge und Runden aus `MESS_AUFTRAEGE` und `MESS_RUNDEN`; das Messprogramm im Repo tut es
  seither auch, mit den gemessenen Zahlen als Vorgabe.
- **Kopplung der Messung:** `tools/repo/auftragsmessung.sh` startet den Gradle-Wrapper selbst. JDKs, Gradle-Ablage und
  Schalter (ohne Netz, strenge Prüfsummen, kein Daemon) sind die von `tools/repo/gradle.sh`; ändert sich dort einer,
  zieht die Änderung das Messskript nach. `gradle.sh` und `repo.mk` bleiben unverändert, weil sie in den Eingang jedes
  Stempels eines Test-Tasks gehen; die Messung hat deshalb kein Target.
- Das Löschen einer Identität über den Objektport endet mit `POLICY_UNAVAILABLE`, bevor ein Teilnehmer läuft. P4 prüft
  am Port das Ändern und das Anwenden des Löschprotokolls; das Löschen je Ziel prüft der Fall im Modul.
- Eine wartende Prozessinstanz sperrt die Transaktion des Objektports nicht: Sie schreibt das Ereignis und legt neue
  Instanzen an, die wartenden setzt die Ereignisverarbeitung nach dem Commit fort.
- Mit neuem Konto hält `VERIFIED` den Rechtezähler erhöhend; das Überholen wartet dort, nicht an einer Zeile. Die Folge
  Objektzeile vor Paar belegt P6 deshalb am unveränderten Konto gegen eine Transaktion, die Konto und Paar sperrt.

**Mutationen an PostgreSQL** (`AuftragssperrfolgeDurchstichTest`, Stand `7b5052b0b`, je Mutation ein Lauf aller 13
Fälle; der Lauf ohne Mutation ist grün):

| Mutation | Rot | Woran |
|---|---|---|
| P5 Übernahme: Auftrag vor Paar | 2 | Deadlock `40P01` in beiden Folgen |
| P6 `VERIFIED`: Paar vor Objektzeile | 2 | Deadlock `40P01`, einmal beim Gegenüber als `CONFLICT` |
| P6 `VERIFIED`: Rechtezähler fehlt | 3 | `VERIFIED` wartet nicht auf den ausschließlichen Halter |
| P7 `readState` in der Transaktion | 13 | die Komposition weist den Zielaufruf ab |
| P7 `apply` unter gehaltener Sperre | 13 | die Komposition weist den Zielaufruf ab |
| P10 Mandant allein bei der Auswahl geprüft | 3 | Übernahme im gesperrten Mandanten |
| P10 Mandantensatz ohne Sperre gelesen | 1 | das Sperren wartet nicht auf die laufende Übernahme |

Zu P7: In der Komposition endet jeder Zielaufruf in einer Transaktion des Workers als Fehler. `BetreibergebundenesZiel`
liest vor dem Aufruf die Bindung in eigener Transaktion, und `PostgresUnitOfWork` weist eine zweite Transaktion im
selben Faden ab. Deshalb wird unter beiden Mutationen die ganze Klasse rot, bevor ein Fall seinen Haltepunkt erreicht.
Das Speicherdouble des Modultests kennt diese Abweisung nicht; dort wird unter jeder der beiden Mutationen genau der
Fall rot, der das Überholen während des Aufrufs festschreibt.

Zum Vergleich der offenen Transaktionen im E2E-Fall: Der Faden `archive-delivery` der Komposition teilt den Vorrat an
Verbindungen mit dem Worker und führt nach dem Start je Mandant kurze eigene Transaktionen. Der Fall verlangt deshalb,
dass jede bei der ersten Abfrage offene Transaktion, erkannt an Prozess und Beginn, binnen fünf Sekunden endet. Eine
gehaltene bleibt offen und macht ihn rot; die Gegenprobe in derselben Klasse belegt es für diesen Vergleich allein.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-386` Nr. 6: Rechtezähler zuerst | P1 |
| `SPEC-386` Nr. 6: Erhöhung | P2, P3 |
| `SPEC-386` Nr. 6: Reihenfolge der Zeilen | P4 bis P6 |
| `SPEC-301` Nr. 6 a): keine Übernahme im gesperrten Mandanten | P10 |
| `SPEC-301` Nr. 6 a), `SEC-31` (c): laufender Versuch | Ausnahme: [slice-788](../in-progress/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md) |
| `SPEC-119` Nr. 3: Rest der Lease reicht nicht | P14 |
| `SPEC-440` Nr. 5 l): Ereignisse vor dem Teilnehmer | P4 am Port; Relationswege: Ausnahme, [slice-568](../open/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (RE-1) |
| `SPEC-441` Nr. 2 e): Wiederholung bei `CONFLICT` | P8 |
| `SPEC-441` Nr. 2 f): kein Aufruf nach außen in der Transaktion | P7 |
| DoD Rechtezähler / Folge der Zeilen / Zielaufruf und Übernahme | P1 bis P3, P8, P14 / P4 bis P6 / P7, P10 |
| Messwerte | P9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `SPEC-386` Nr. 6 nennt auf `main` Zielpaare, deren Aufträge und Nachweise der Anlage
in der Reihenfolge der Sperren und die Erhöhung, wenn der Bedarf nicht
bestimmbar ist. Erfüllt am 2026-12-25.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `open-iam-provisioning` (Ort: die Pläne in
`in-progress/`).
[slice-777](../done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) ändert
dieselbe Klasse und läuft nicht daneben, nach Möglichkeit danach. Das
[Planreview](../../../reviews/2026-12-25-slice-785-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-788](../in-progress/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md) beginnt.

**Reihenfolge zu [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md):** davor; dessen
Bindung an die übrigen Slices von `open-iam-provisioning` gilt für diesen nicht. Beginnt
[slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) vorher, entfällt dieser Slice, und P1
bis P10 und P14 gehen in dessen Matrix. [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md)
wartet nicht auf ihn.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Folge der Zeilen verlangt einen Umbau von `Accounts` über das Sperren hinaus.
- `in-progress` → `open`: Eine Transaktion kennt ihr Paar erst, nachdem sie den Auftrag gesperrt hat.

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

- Der Rechtezähler kann den Durchsatz senken; P9 misst es. — **Ausgang:** eingetreten, vom Architect angenommen. Mit
  zwei Replikaten sinken Aufträge mit unveränderten Konten um 9,8 % und mit neuen um 23,6 %, gewöhnliche Änderungen
  daneben um 16,6 % und 21,3 %. Kein Zielwert der Spezifikation gilt für diesen Durchsatz. Bei neuen Konten liegt es an
  der Erhöhung des Rechtezählers; sie grenzt
  [slice-190](../open/slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md)
  auf den nötigen Fall ein. Bei unveränderten Konten warten die Worker praktisch nicht am Rechtezähler; die Ursache ist
  sonst offen.
- Ein Zyklus bleibt möglich, sobald neben der Provisionierung ein Teilnehmer eines weiteren Moduls gebunden ist.
  `changed` hängt das Ereignis `DISCARDED` noch im Teilnehmer an und hält damit den Kettenkopf. Danach laufen die
  übrigen Teilnehmer. Szenario: Eine Änderung überholt einen Auftrag und hält den Kettenkopf; der Teilnehmer des Moduls
  will danach eine Zeile des Moduls. Eine eigene Transaktion des Moduls hält diese Zeile und will ihr Audit anhängen.
  PostgreSQL bricht eine Seite ab, sie wiederholt nach `CONFLICT`. Verloren geht nichts. Der Zustand bestand schon vor
  dem Slice. (Review, F-1) — **Ausgang:** weiter offen. Der Architect entscheidet, ob
  `MutationParticipant.applied` seine Ereignisse zurückgibt; das ändert einen Vertrag. Träger bis dahin:
  [wave-004-kern](../wave-004-kern.md) §4.
- Hält eine lange Transaktion den Rechtezähler eines Mandanten ausschließlich, warten in einem Lauf über alle Mandanten
  auch die dahinter, ohne Zeitgrenze der Sperre. (Review, F-6) — **Ausgang:** weiter offen; zeigt der Betrieb solche
  Wartezeiten, gehört eine Zeitgrenze in die Spezifikation. Träger bis dahin:
  [wave-004-kern](../wave-004-kern.md) §4.
- Der Vergleich offener Transaktionen in `AuftragssperrfolgeDurchstichTest` liest nach Ablauf seiner Frist nicht noch
  einmal. Steht der Testprozess zwischen erster Abfrage und Fristprüfung mindestens fünf Sekunden still, wird der Fall
  ohne Fehler im Produkt rot. (Nachschau, N-2) — **Ausgang:** weiter offen, hingenommen. Der Stillstand ist sehr
  unwahrscheinlich, und er macht den Fall höchstens zu Unrecht rot, nie zu Unrecht grün. Der fertige Vorschlag steht in
  der [Nachschau](../../../reviews/2026-12-25-slice-785-nachschau.md) für die nächste Änderung an der Datei.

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

**Closure am 2026-12-25.**
Worker, Überholen und Löschen sperren in derselben Folge; in den nachgestellten Fällen an PostgreSQL tritt
kein Deadlock auf. Das kostet Durchsatz, die Werte stehen unten.

- **E2E und Matrix:** Der Slice ändert die Komposition; beide E2E-Targets sind geschuldet (`SPEC-542` Anm. 10 Nr. 7).
  Vor dem Review lief `make e2e-embedded` mit 328 Fällen und Exit 0 auf `7b5052b0b`.
  Der erste volle Lauf an der Closure, auf `d575d60ee`, war rot (nächster Punkt). Auf `f15ec33d1`,
  dem Stand nach der Behebung, endeten beide Targets mit Exit 0: `make e2e-embedded` mit 332 Fällen,
  `make keycloak-e2e-embedded` mit 15. Bis zum Stand für `main` kommen allein Dateien unter `docs/` hinzu.
  `make spec-abdeckung` auf `bf2c9ce26` meldet 0 Befunde, die Matrix steht in `f15ec33d1` (Nachschau, N-1).
- **Der rote Lauf:** `make e2e-embedded` auf `d575d60ee`, 330 von 331 Fällen grün. Rot war in
  `AuftragssperrfolgeDurchstichTest` der angehaltene Zielaufruf am Haltepunkt `LESEN`: „keine offene Transaktion des
  Workers“, erwartet 0, gezählt 1. Der Fall zählte alle Sitzungen unter dem Anwendungsnamen der Komposition. Unter
  demselben Namen führt ihr Faden `archive-delivery` kurze eigene Transaktionen. Das Produkt hat keinen Fehler.
  - **Erschlossen:** Im roten Lauf selbst ist der Faden nicht beobachtet; das Protokoll nennt allein die Zahl. Der
    Worker scheidet aus, weil die Komposition seinen Zielaufruf sonst vor dem Haltepunkt abgewiesen hätte.
  - **Beobachtet:** In den Wiederholungen liehen neben dem angehaltenen Worker während 36 Aufrufen andere Fäden
    609-mal eine Verbindung aus, jedes Mal `archive-delivery`.
  - **Behoben** in `bf2c9ce26`, ohne Änderung am Produkt (§3, „Vergleich der offenen Transaktionen“): In 45 weiteren
    Halten war 33-mal bei der ersten Abfrage eine Transaktion offen, und alle 45 blieben grün. Mit einer im Fall offen
    gehaltenen Transaktion wurden alle drei Haltepunkte rot. Beides lief in Wegwerfkopien.
- **Was hat funktioniert:** Alle ändernden Transaktionen laufen durch einen Eingang (`OrderTransactions`), der den
  Rechtezähler sperrt und danach die Uhr liest. Die Fälle an PostgreSQL zählen `40P01` und `40001`; so verdeckt die
  Wiederholung keinen Deadlock. Alle sieben Mutationen dort waren auf
  `7b5052b0b` rot, der Lauf ohne Mutation mit 13 von 13 grün.
- **Was ging anders als geplant:**
  - `ObjectWriter.prepare` genügt für den Bedarf der Erhöhung nicht (§3). Der Worker erhöht deshalb bei jeder Änderung
    am Konto; genau bestimmt es slice-190.
  - Die Messung hat kein Target: `gradle.sh` und `repo.mk` gehen in den Eingang jedes Stempels eines Test-Tasks. Sie ist
    als einmaliger Vergleich geführt (F-3).
  - Ein Probelauf der Messung brach mit einer Ausnahme ab, ohne dass das Programm endete. Es endet jetzt nach einer
    Ausnahme und spätestens nach 30 Minuten mit Exit 1.
  - Zwei neue E2E-Fälle erwarteten den Zustand `LEASED`, den es nicht gibt. Ein gezielter Lauf zeigte es vor dem vollen.
- **Review und Verifikation:** [Planreview](../../../reviews/2026-12-25-slice-785-plan-review.md) eingearbeitet,
  [Review](../../../reviews/2026-12-25-slice-785-review.md) und
  [Verifikation](../../../reviews/2026-12-25-slice-785-verifikation.md) frei. F-2 bis F-5, V-1 und V-2 sind umgesetzt;
  F-1 und F-6 stehen in §6. Die [Nachschau](../../../reviews/2026-12-25-slice-785-nachschau.md) zu `bf2c9ce26` ist
  frei; N-1 erledigt der Lauf von `make spec-abdeckung`, N-2 steht in §6.
- **Lerneintrag, benannte Lücke:** Eine Sperrfolge gilt für die ganze Transaktion, nicht für den Baustein. Der Slice
  ordnet die Provisionierung. Hängt ein Teilnehmer sein Audit selbst an, hält er den Kettenkopf vor den Sperren der
  Teilnehmer nach ihm. Der Vertrag von `MutationParticipant.applied` lässt das zu.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Legt ein Slice eine Sperrfolge fest, führt §3 je Transaktion
  jeden Beteiligten mit seinen Sperren, auch Teilnehmer anderer Module und das Audit, und einen Fall mit mehreren
  Einheiten in einer Transaktion.
  [Hintergrundlauf ändert den
  Testaufbau](../observations/BEO-ALL/hintergrundlauf-aendert-den-testaufbau/state.md) hat mit diesem Slice drei Belege,
  alle zum Archivversand der Komposition; die Welle weist einen Ausgang zu.
- **Verkörpert:** nichts.
- **Beobachtungs-Register:**
  - Neu:
    [Messprogramm endet nach einer Ausnahme
    nicht](../observations/BEO-ALL/messprogramm-endet-nach-einer-ausnahme-nicht/evidence/slice-785.md)
    und
    [Fall erwartet einen Zustand, den es nicht
    gibt](../observations/BEO-ALL/fall-erwartet-zustand-den-es-nicht-gibt/evidence/slice-785.md).
  - Beleg zu [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-785.md) (V-1),
    [Werkzeug eines Skripts ohne
    Inventar](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/evidence/slice-785.md)
    (F-2),
    [Target-Zeile hinter dem
    Inhalt](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-785.md) (F-5),
    [Kotlin-Zeile über 120
    Zeichen](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-785.md) (F-4) und
    [Beleg und gelaufener Stand
    getrennt](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/evidence/slice-785.md) (V-2),
    dazu zum roten Lauf [Hintergrundlauf ändert den
    Testaufbau](../observations/BEO-ALL/hintergrundlauf-aendert-den-testaufbau/evidence/slice-785.md).
- **Folge-Slices:** keiner neu.
  - [slice-788](../in-progress/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md)
    trägt die Sperre
    des Mandanten während eines Versuchs und wiederholt P9.
  - [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) übernimmt Sperrfolge und Zellen.
  - Zu F-1 entscheidet der Architect, F-6 wartet auf den Betrieb; beide stehen in
    [wave-004-kern](../wave-004-kern.md) §4.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slices und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** eines eingetreten und angenommen, drei weiter offen; Ausgänge dort.

**Messwerte zu P9**, gemessen am 2026-12-25; Umfang und Kopien in §3. Median und Spannweite aus sechs Werten, der
Unterschied aus den Medianen.

| Konten | Replikate | Größe | alt | neu | Unterschied |
|---|---|---|---|---|---|
| unverändert | 1 | Aufträge je s | 47,0 [39,1–49,2] | 45,8 [44,4–47,6] | −2,7 % |
| unverändert | 2 | Aufträge je s | 67,9 [63,9–69,9] | 61,2 [58,9–61,9] | −9,8 % |
| neu | 1 | Aufträge je s | 17,0 [16,3–18,3] | 16,5 [16,2–16,9] | −2,9 % |
| neu | 2 | Aufträge je s | 28,6 [27,9–29,1] | 21,8 [21,1–22,2] | −23,6 % |
| unverändert | 1 | gewöhnliche Änderungen je s | 107,4 [89,5–115,6] | 108,8 [102,5–116,2] | +1,3 % |
| unverändert | 2 | gewöhnliche Änderungen je s | 95,8 [91,2–102,0] | 80,0 [78,1–83,4] | −16,6 % |
| neu | 1 | gewöhnliche Änderungen je s | 104,9 [99,2–108,4] | 92,1 [89,1–99,9] | −12,2 % |
| neu | 2 | gewöhnliche Änderungen je s | 97,1 [84,3–98,8] | 76,4 [72,2–79,4] | −21,3 % |

Rechtezähler der Worker im neuen Stand, Median je Messung:

| Konten | Replikate | Warten je Sperre | Halten je Sperre | Sperren |
|---|---|---|---|---|
| unverändert | 1 | 0,11 ms | 6,9 ms | 461 |
| unverändert | 2 | 0,12 ms | 7,6 ms | 692 |
| neu | 1 | 0,62 ms | 5,9 ms | 1381 |
| neu | 2 | 2,47 ms | 7,3 ms | 1612 |

Der alte Stand sperrte den Zähler im Worker ein- bis zweimal je Messung; seine Zeiten sind kein Vergleichswert. Die
Endstände sind in allen Messungen gleich: jeder Auftrag `VERIFIED`, ein Konto je Identität.

Grenzen der Messung:

- Beide Replikate laufen in einer JVM, und das Ziel antwortet ohne Wartezeit.
- Wie lange die gewöhnlichen Änderungen am Rechtezähler warten, misst das Programm nicht.
- Der Rechner war nicht leer: Last über eine Minute vor den sechs Läufen 3,4 bis 4,6 bei 20 Kernen, ohne Gradle-Lauf
  daneben.

**Ausgang von P9:** Die Schwelle aus §3 gilt als erreicht: Mit unveränderten Konten und zwei Replikaten fallen die
gewöhnlichen Änderungen um 16,6 %. Der Befund lag deshalb vor der Closure beim Architect. Der Abfall ist angenommen,
weil `SPEC-386` Nr. 6 die Sperren verlangt und die Verklemmung schwerer wiegt; im Slice ändert sich nichts. Die Messung
ist kein Nachweis zu [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)
oder [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung);
diesen führt die Messung nach `SPEC-203`.
[slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) und
[slice-788](../in-progress/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md)
wiederholen P9.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded` vor dem Review, 328 Fälle, sauberer Baum laut Laufnachweis | `7b5052b0b` | 0 |
| `make solid-check`, `make process-proof-check`, `make architecture-check`, `make test`, `make contract-test`, `make spec-abdeckung` | `bd966256d` | 0 |
| `make stempel-check`, `make gates` | `d575d60ee` | 0 |
| `make e2e-embedded`, 330 von 331 Fällen grün | `d575d60ee` | rot |
| `make solid-check`, `make process-proof-check`, `make architecture-check`, `make test`, `make contract-test`, `make spec-abdeckung` | `bf2c9ce26` | 0 |
| `make stempel-check`, `make gates` | `f15ec33d1` | 0 |
| `make e2e-embedded`, 332 Fälle | `f15ec33d1` | 0 |
| `make keycloak-e2e-embedded`, 15 Fälle | `f15ec33d1` | 0 |
| `make gates` auf `main` | `92a37e901` | 0 |

Die Integrationseinheiten liefen auf `bd966256d` nicht neu; `make stempel-check` meldet ihre Stempel dort als gültig.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning` und
die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
