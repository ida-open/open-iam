# Review-Report: slice-832 und slice-836, Pläne und Spezifikationssätze — 2027-01-01

**Review-Art:** Plan, dazu die Sätze zu `SPEC-440` Nr. 5 i), j) und l) sowie `SPEC-486` Nr. 1 d) mit ihren Nachzügen —
gegen Lastenheft, Spezifikation, ADRs und den Code.

**Gegenstand:** die Pläne slice-832 und slice-836 mit den Entwürfen ihrer Spezifikationssätze, Zellen und Satztabellen;
Code und Spezifikation im Stand `9eba75f14`

**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- Lastenheft: [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (in Auszügen)
- Spezifikation: `SPEC-004`, `SPEC-005` Nr. 4, `SPEC-124`, `SPEC-235`, `SPEC-236`, `SPEC-356` Nr. 7, `SPEC-366` Nr. 1,
  `SPEC-386` Nr. 6, `SPEC-401`, `SPEC-429` Nr. 6, `SPEC-440` Nr. 5, `SPEC-441` Nr. 6, `SPEC-442`, `SPEC-462` Nr. 6,
  `SPEC-486`, `SPEC-492`
- Pläne slice-774, slice-822, slice-833 und slice-837, Roadmap; ADR-Bestand per Suche,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) in Auszügen
- Code: Objektkomponente, Schreiber und Formbildung; Neuberechnung, Prozesskern und Ereignisverarbeitung

Gelesen, kein Test und kein Gate gefahren. Die drei Patches lassen sich auf den Stand anwenden (`git apply --check`).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | slice-836: Der Satz „verloren geht es keiner“ stimmt nicht. Solange eine Instanz der Korrelation nicht lesbar ist, wird das Ereignis auch an den lesbaren nicht vorgemerkt. Deren `timeoutSeconds` läuft weiter; danach endet eine lesbare Instanz `FAILED`, und ein Entzug in ihr bleibt endgültig aus. Die Reparatur der Zeile holt ihn nicht nach. | `SPEC-462` Nr. 6 a) (Entwurf) gegen Nr. 6 b) | `ProcessWaitingEvents.kt` (`markWaiting`) | ja, Zelle wie NZ-9 mit abgelaufener Frist | Zusage weiter als Verhalten |
| F-2 | MEDIUM | slice-836: Mit Messaging-Adapter führt dieselbe Lage zu `RETRY` ohne Höchstzahl, und `SPEC-429` Nr. 6 c) lässt eine dauerhaft scheiternde Nachricht spätere aufhalten. Eine Zeile kann so Ereignisse anderer Korrelationen und anderer Mandanten aufhalten. Mit Broker entstehen auch neue Instanzen erst beim Empfang; auch ihr Beginn bleibt für dieses Ereignis aus. Das widerspricht dem Zweck des Slice. Ohne Broker tritt es nicht auf. Der Entwurf und die Anwenderdoku nennen nur dieselbe Korrelation. | `SPEC-462` Nr. 6 a) (Entwurf), `SPEC-429` Nr. 6 a) und c) | Spezifikation; die Broker-Adapter sind noch nicht gebaut | ja, am Empfang mit Double | Folge außerhalb des Falls nicht betrachtet |
| F-3 | MEDIUM | slice-836: Ausgehungert wird der Mandant nicht, der Aufwand wächst aber quadratisch, nicht wie beschrieben mit der Zahl der Zeilen. `claimDue` liest je Runde von vorn und gewinnt höchstens eine Gruppe (16, `SPEC-510`), `hasDueJobs` je Runde eine Zeile. Bei 10.000 unlesbaren Zeilen liest die Übernahme gut 3 Millionen Zeilen je Aufruf (gerechnet). Viele unlesbare Zeilen auf einmal sind möglich, etwa nach dem Rückbau auf eine ältere Fassung. Der Aufruf hält dabei den Rechtezähler geteilt. | `SPEC-486` Nr. 1 d), „Hingenommen“ | `RecalculationRunner.kt` (`claimDue`, `hasDueJobs`) | ja, Zahl der Lesungen in NZ-3 | Aufwand |
| F-4 | LOW | slice-836: Die Dateitabelle nennt `MemoryBackgroundWork.kt`; das Double von `due` und `unfinished` liegt in `MemoryRecalculationStoreJobs.kt`. Es fehlen die Doubles in den Tests von `blf-engine` (`InMemory.kt`, `RecalculationClaimWindowTest.kt`, `CheckedRecalculationStoreTest.kt`, `RuleGraphCalculationPreviewTest.kt`), die den Port umsetzen. | Plan §3 | genannte Dateien | ja, Übersetzung | Dateiliste |
| F-5 | LOW | slice-836: NZ-3 belegt die Übernahme, nicht ausdrücklich die Restprobe. Nötig ist der Fall: Gruppe voll, dahinter nur unlesbare Zeilen, `more` falsch; und mit einer lesbaren dahinter `more` wahr; je Arbeit. | `SPEC-486` Nr. 1 d) | `hasDueJobs`, `readRemainingDue` | ja | Zelle unvollständig |
| F-6 | LOW | slice-836: Der Plan auf `main` nennt Ausgang und Freigabe noch offen. Mit der Übernahme sind Kopf, §3 und §4 nachzuziehen. Der Sitz in `wave-014-nachtraege-am-kern` ist in Ordnung: `wave-008-release` verlangt den Slice in `done/`. | Plan, Roadmap | `slice-836`, Kopf, §3, §4 | ja | Nachzug |
| F-7 | LOW | slice-832: `SPEC-356` Nr. 7 sagt ohne Ausnahme, dass jeder Command abgewiesen und auditiert wird, der ein geführtes Attribut ändert. Setzt ein Command zugleich einen pseudonymisierten Wert und fällt die Pseudonymisierung aus, endet er künftig ohne diese Abweisung und ohne ihr Audit. Ein Halbsatz dort mit Verweis auf `SPEC-440` Nr. 5 i) genügt. | `SPEC-356` Nr. 7, `SPEC-440` Nr. 5 i) (Entwurf) | Spezifikation | ja, WF-7 b) | Nachbarstelle |
| F-8 | LOW | slice-832: „ohne zu schreiben“ ist richtig, aber `propose` sperrt bei `TOKENIZED` die Zeile des Siegelschlüssels geteilt und einen gebundenen Tresoreintrag ausschließlich. Diese Sperren bestehen künftig auch bei einem Aufruf, den ein Wächter abweist. WF-6 sollte zeigen, dass nach der Abweisung keine Sperre und kein Verweis bleibt. | `SPEC-236` Nr. 7 a), Nr. 8 j) | `PseudonymWriteForms.kt` | ja, WF-6 | Zelle unvollständig |

## Korrekturvorschläge

- **F-1:** In `SPEC-462` Nr. 6 a) „und verloren geht es keiner“ streichen. Dafür: „Fristen der übrigen Instanzen laufen
  weiter; dass das Ereignis vor dem Ablauf der Frist eines Warteschritts wirkt, ist nicht zugesagt.“ `SPEC-462` Nr. 6 g)
  sagt dasselbe schon für ruhende Ereignisse. Dazu eine Zelle und ein Satz in der Anwenderdoku: Betroffene Instanzen
  derselben Korrelation prüfen, dringende Rechte von Hand entziehen.
- **F-2:** Den vorhandenen Weg des ruhenden Ereignisses nutzen: Der Empfang hält das Ereignis als `RestingEvent` fest
  und quittiert; `PROCESS_RESTING_EVENT` wiederholt es mit Backoff, ohne die übrigen aufzuhalten. Das braucht den
  zusätzlichen Auslöser in `SPEC-462` Nr. 6 g) und `SPEC-429` Nr. 6 sowie eine Zelle. Soll das nicht in diesen Slice,
  nennt der Entwurf die Grenze, und der Bau des ersten Broker-Adapters bekommt die Bedingung.
- **F-3:** Das Fenster je Runde verdoppeln, wie es `CheckedRecalculationStore.due` bei fremden Zeilen tut. Dann bleibt
  der Aufwand proportional zur Zahl der Zeilen. NZ-3 zählt die Lesungen.

## Negativbefunde

**slice-832**

- Reihenfolge: Berechtigung, Version und Schema stehen in `SPEC-440` Nr. 5 vor i). Den Ausfall erfährt nur, wer die
  Änderung ausführen dürfte. Der Code sagt etwas über den Betrieb, nichts über Werte, andere Objekte oder den Wächter.
- `SPEC-366` Nr. 1 a) verlangt die gespeicherte oder die neue Form im Nachher; ohne Formbildung vor den Wächtern ist das
  nicht erfüllbar. `SPEC-401` Nr. 3 b) und der Prozessbefehl gehen schon heute so vor.
- Audit: Der Ausfall ist ein technischer Fehler, keine Abweisung.
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) und `SPEC-442` gelten für
  Abweisungen; [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) verlangt bei
  fehlendem Zusatzwissen das Scheitern ohne Klartext und Teilzustand. Kein Verstoß.
- `propose` schreibt nichts: Es liest, bindet und merkt vor. Siegelzeile, Tresoreintrag und Zähler ändert erst `record`.
- Sperren: `SPEC-386` Nr. 6 stellt Siegelzeile und Tresoreinträge hinter die Objektzeilen. Der vorhandene Wächter nimmt
  selbst keine Sperre; die Reihenfolge bleibt.
- Überschneidung: slice-822 ändert dieselben zwei Dateien und ist nicht in Arbeit; die Startbedingung deckt es. Die
  laufenden Pläne slice-824, slice-825, slice-827 und slice-829 nennen sie nicht.

**slice-836**

- Ausgang „bleibt fällig, wird übergangen“: kein Widerspruch zu
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) oder
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung). Ein Beenden könnte einen Entzug
  verlieren; der Entwurf lässt ihn geschuldet und meldet die Zeile.
- Gruppengrenze: Der Prozessschritt und der Abbruch lesen seitenweise weiter. Die Neuberechnung liest hinter der Zeile
  weiter, wenn sie wie ein unveränderter Auftrag geführt wird; genau das sieht der Plan vor.
- Ereignis ohne Broker: Jede Zeile hat ihre eigene Transaktion und ihren Backoff, das Fenster wächst um die
  gescheiterten. Andere Korrelationen laufen weiter; neue Instanzen entstehen schon im Commit der Mutation.
- `PROCESS_WAKE` überführt die Zeile nicht in eine Instanz; `advance` liefert `WAIT`. Kein weiterer Fall.
- ADR: „keine“ trägt. Die Suche im ganzen ADR-Verzeichnis nach dem Port, seinen Operationen und nicht lesbaren Zeilen
  fand keine entgegenstehende Festlegung. [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) legt
  Zuschnitt und Transaktionsführung fest, nicht die Rückgabeform.
- Passung: slice-833, slice-774 und slice-837 gehen voraus; alle ändern `RecalculationRunner.kt`. Die Folge in §4 und in
  der Roadmap stimmt. `SPEC-486` Nr. 1 d) und Nr. 5 f) greifen nicht ineinander: f) setzt eine gelesene Einheit voraus.
- Decken-Regel: Keiner der Entwürfe nennt in der Spezifikation eine ADR oder einen Slice. Prüfformen sind benannt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 5 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zusage weiter als Verhalten · Folge außerhalb des Falls nicht betrachtet · Aufwand ·
Dateiliste · Zelle unvollständig · Nachzug · Nachbarstelle

## Verdikt

**Merge-blockierend:** slice-832 nein; slice-836 ja, bis F-1 bis F-3 eingearbeitet sind (Ausgang im Nachtrag)

- **slice-832: startreif**, sobald der Satz auf `main` liegt. Kein HIGH, kein MEDIUM. F-7 und F-8 im selben Durchgang.
- **slice-836: Festlegung tragfähig, Texte nachzubessern.** Kein HIGH. F-1 bis F-3 vor dem Eintrag auf `main`
  einarbeiten; eine weitere Nachschau ist dafür nicht nötig, außer bei einem neuen Auslöser nach F-2. Der Bau beginnt
  nach slice-837.

## Nachtrag: Nachschau zum Nachholen versäumter Ereignisse (slice-836)

**Gegenstand:** die überarbeiteten Entwürfe zu `SPEC-462` Nr. 6 a) und c), `SPEC-454` Nr. 3, 4 und 7, `SPEC-486`
Nr. 1 d) mit den Zellen NZ-9 und NZ-12 bis NZ-17; Stand `9eba75f14`. Gelesen, kein Test gefahren.

F-1 bis F-5 sind behoben: Das Ereignis wirkt sofort auf die lesbaren Instanzen und wird abgeschlossen bzw. quittiert.
Der Aufwand ist linear begrenzt, Dateiliste und Restprobe sind ergänzt. F-6 steht unter „Am Plan nachzuziehen“.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Das Nachholen liest bei jeder Übernahme eines `WAIT_FOR_EVENT` die Einträge `ExpectedEvent`. `AwaitedEvent.fromRow` überführt dabei auch `causes`. Ist ein solcher Eintrag nicht lesbar, scheitert die Übernahme und damit der Mandant, bei jedem Aufruf, bis der Eintrag entfernt ist. Bisher traf das nur die Anlage einer Instanz. Es ist dieselbe Klasse, die der Slice beseitigt. | `SPEC-462` Nr. 6 c) (Entwurf), `SPEC-486` Nr. 1 d) | `ProcessAwaiting.kt` | ja, Zelle mit beschädigtem Eintrag | nicht lesbare Zeile hält Mandanten auf |
| N-2 | LOW | „War die Zeile durchgehend lesbar, ergibt das Nachholen nichts“ stimmt nach einem Wegwechsel nicht immer. Liegt der Warteschritt auf dem neuen Weg vor dem Schritt, an dem die Instanz beim Ereignis stand, wurde es nicht vorgemerkt und zählt nun. Das ist fachlich richtig, der Satz ist zu weit. | `SPEC-462` Nr. 6 c) (Entwurf), `SPEC-401` Nr. 4 e) | `ProcessWaitingEvents.markOne` | ja | Zusage weiter als Verhalten |
| N-3 | LOW | Kein Beleg für die Gleichzeitigkeit, auf die der Plan das Auslassen der Korrelationssperre stützt. NZ-9 um eine Integrationsprobe ergänzen: Die Verarbeitung hält die nicht lesbare Zeile, Heilung und Übernahme warten, danach wirkt das Ereignis einmal. Dazu Ereignis zwischen Lesen und Schreiben der Übernahme. | Plan §3 | `ProcessClaimBooking.kt`, `ProcessInstances.lockUnchanged` | ja | Zelle fehlt |
| N-4 | LOW | `tools/repo/process-proof/soll.tsv` fehlt in der Dateitabelle; neue Schreib- und Lesewege im Prozesskern ändern die Sollform. Das Fälligsetzen einer nicht lesbaren Instanz braucht einen Übergang ohne `ProcessInstance`. | Plan §3 | `ProcessTransitions.kt` | ja, `make process-proof-check` | Dateiliste |

**Korrektur zu N-1:** Zuerst die `eventId` gegen `awaited` abgleichen und nur fehlende, passende Einträge überführen.
Lässt sich ein solcher nicht lesen, wird allein diese Instanz ohne Versuch wiederholt und gemeldet wie nach `SPEC-124`,
„Übernahme nicht möglich“. Dazu eine Zelle mit einer zweiten, gesunden Instanz.

**Geprüft ohne Befund**

- Festhalten: `ProcessWaitingEvents.advance` schreibt den Eintrag für jedes Ereignis, vor der Vormerkung und ohne
  Bedingung, in derselben Transaktion wie `handledAt` bzw. der Empfang. Kein Ereignis wird ohne Eintrag abgeschlossen.
- Genau einmal: Erneute Zustellung findet den Eintrag und wirkt nicht. Das Nachholen vergleicht mit `awaited`, das auch
  verbrauchte führt. Zwei Übernahmen trennt `lockUnchanged`; wer verliert, beginnt neu.
- Heilung neben der Verarbeitung: Diese hält die Zeile gesperrt bis zum Commit. Davor geheilt wird vorgemerkt, danach
  geheilt findet die Übernahme den Eintrag.
- Frist: `occurredAt` vor `waitUntil` erfüllt den Schritt auch nach dessen Ablauf. Für lesbare Instanzen bleibt der
  Zeitpunkt des Vormerkens maßgeblich, ihr Eintrag steht schon in `awaited`.
- Reihenfolge: Die Auswahl nach `occurredAt`, dann `eventId` gilt für vorgemerkte und nachgeholte gemeinsam.
- Aufbewahrung: `EVENT_CAUSES_RETENTION` ab der Verarbeitung, mindestens 1 Tag, Vorgabe 30. Die Grenze ist genannt.
- Belege: NZ-12 a) und b), NZ-13, NZ-14, NZ-15 und NZ-17 prüfen ihre Sätze und haben eine passende rote Mutation.

**Nebenbefund des Architects: bestätigt (MEDIUM, Bestand).** `markOne` lädt die Definition jeder laufenden Instanz der
Korrelation, bevor feststeht, ob sie auf das Ereignis wartet. Lädt ihr Stand nicht, scheitert das ganze Ereignis. Bei
ungeklärter Zuordnung geschieht das nur, wenn sie darauf wartet. Die übrigen Instanzen derselben Korrelation erhalten
es nicht; läuft ihre Frist ab, enden sie `FAILED`, und ein Entzug darin bleibt aus, auch ohne Broker. Andere
Korrelationen laufen ohne Broker weiter, mit Broker können sie aufgehalten werden. Die Folge entspricht F-1 und F-2.

**Empfehlung:** in slice-836 mitbauen. Datei, Mechanismus und Folge sind dieselben: Instanz auslassen, fällig setzen,
nachholen, sobald ihr Stand lädt. Nötig sind ein Satz in `SPEC-462` Nr. 6 a), je eine Zelle für beide Ursachen und die
Angabe, wo das Ereignis der Ladeabweisung nach `SPEC-041` i) entsteht; heute erzeugt es der gescheiterte Versuch. Allein
`RULE_SNAPSHOT_UNAVAILABLE` und `RULE_PACKAGE_INTEGRITY_FAILED` zählen; ein Ausfall der Datenhaltung scheitert weiter.
Der Test „ungeklaerte Timer und Ereignisse setzen die Instanz nicht fort“ (`ProcessActivationTest.kt`) erwartet heute
das Scheitern des Ereignisses und bekommt die neue Erwartung; er gehört in die Dateitabelle.

**Verdikt:** slice-836 ist baubar, sobald N-1 und der Satz zum Nebenbefund eingearbeitet sind und der Text auf `main`
liegt. N-2 bis N-4 im selben Durchgang. Keine weitere Runde.
