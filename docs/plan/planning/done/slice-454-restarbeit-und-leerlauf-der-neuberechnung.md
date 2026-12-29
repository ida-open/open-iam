# Slice slice-454: Restarbeit und Leerlauf der Neuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md).

**Berührte Spec-Stellen:** `SPEC-004` j) · `SPEC-441` Nr. 6 ·
[SPEC-486](../../../../spec/specification.md#spec-486--driving-port-der-hintergrundarbeit-des-kerns) Nr. 1 und 1 a) ·
`SPEC-510` · `SPEC-512` · [ARC-008](../../../../spec/architecture.md#arc-008).

**Verantwortlich:** Claude · Zweig `slice-454-claude` (übernommen von Codex, Zweig `slice-454`)

**Autor:** Codex (Planner). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Neuberechnung meldet bearbeitbaren Rest im Aufrufbereich korrekt und wartet bei leerer Arbeit das
konfigurierte positive Intervall.

**Befunde aus
[slice-346](../done/wave-011-testabdeckung/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md) §3 und
[Verifikation](../done/wave-011-testabdeckung/archive.zip):** Bei Übernahmegrenze 2
und genau zwei fälligen Aufträgen schließt `runDue` beide ab und meldet `WorkResult(2, true)`. Bei leerer Arbeit
wird ein konfiguriertes Intervall von 999.999 ns über `toMillis()` zu 0 ms.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Aktivierung, Nachholen und andere Hintergrundarbeiten behalten ihre eigene Fälligkeits- und Gruppenlogik. Der
  Fehler in der Restmeldung liegt im Runner für `RECALCULATION`.
- Der Schnitt hält die Semantik der Wartezeit und die Unterbrechbarkeit beim Schließen. Die Wartegenauigkeit des
  Betriebssystems und Durchsatzmessungen gehören zur Betriebs- und Skalierungsmessung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Rest:** Bei Grenze 2 liefert `runDue(RECALCULATION, TENANT)` nach genau zwei fälligen Aufträgen
      `WorkResult(2, false)`, bei drei zunächst `WorkResult(2, true)` und danach `WorkResult(1, false)`.
      Die Fälle halten die Übernahmegrenze und den gespeicherten Zustand. Künftig fällige, gültig geleaste und
      ruhende Arbeit zählt nicht als bearbeitbarer Rest. Bleibt nach übersprungenen Kandidaten fällige und
      bearbeitbare Arbeit übrig, ist `more` auch bei weniger übernommenen Aufträgen wahr. Bei `ALL_TENANTS` zählt
      bearbeitbarer Rest eines aktiven Mandanten für das Gesamtergebnis, ruhende oder fremde Arbeit im direkten
      Mandantenaufruf zählt nicht. Zwei gleichzeitige Aufrufe bearbeiten denselben Auftrag höchstens einmal.
- [x] **Wartezeit:** Bei leerer Aktivierung, leerem Nachholen und leerer Neuberechnung verwendet die Wartestelle
      das konfigurierte Intervall. Eingaben von 1 ns, 999.999 ns und 1 ms sind durch Fälle mit beobachtbarer
      Wartezeit ohne Last- oder Uhrenschwelle belegt. Null und negative Werte werden abgewiesen. Meldet eine der
      Arbeiten Rest, läuft der Faden ohne Leerlaufpause weiter. Schließen unterbricht einen wartenden Faden.
- [x] `make gates` grün. Die Closure hält die Stempelpflicht für Integrations- und Generator-Einheiten nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a). Bei einem Auslöser nach `SPEC-542`
      Anm. 10 Nr. 7 fährt sie die E2E-Targets nacheinander auf dem Stand nach der letzten Zusammenführung mit
      `main` und vor dem Merge nach `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review und Verifikation durch getrennte Kontexte. Die Reports liegen unter `docs/reviews/`.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt wird.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [RecalculationRunner.kt](../../../../blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt) | update | Rest nach Fälligkeit, Lease und Zustand im jeweiligen Aufrufbereich (`SPEC-486` Nr. 1 und 1 a)). Die Übernahme liest an gelesenen, unverändert gelassenen Aufträgen vorbei (`SPEC-004` j), Absatz „Gelesen und unverändert“). |
| [RecalculationWorker.kt](../../../../blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/adapter/driving/RecalculationWorker.kt) | update | Vollständige Dauer bei leerer Arbeit und unterbrechbares Warten (`SPEC-512`, `SPEC-004` j)). |
| [RecalculationRunnerClaimTest.kt](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RecalculationRunnerClaimTest.kt) | update | Grenzfälle der letzten vollen Gruppe, übersprungene Kandidaten und Rest je Mandant mit gespeicherten Aufträgen. |
| [RecalculationWorkerTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationWorkerTest.kt) | update | Auflösung des konfigurierten Intervalls, unmittelbare Fortsetzung bei Rest und Unterbrechung der Pause. |
| [RecalculationLoadAuditTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationLoadAuditTest.kt) | update | V-1 und der Fall mit zwei zurückgestellten Leases belegen die Runden der Übernahme. Je ein Fall belegt den nach der Gruppe ruhenden Mandanten und die Rechtezählersperre der Restprobe. |
| [RecalculationFixture.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationFixture.kt) | update | Einstellbare Übernahmegrenze für den Fall mit genau einem Kandidaten je Übernahme; einstellbarer Auftragsspeicher für die Fälle zum Fenster einer Runde. |
| [RecalculationClaimWindowTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationClaimWindowTest.kt) | neu | Gruppe bei jeder Zusammensetzung des Fensters einer Runde und gescheitertes Schreiben einer erschöpften Lease. |
| [RecalculationStoreContract.kt](../../../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/RecalculationStoreContract.kt) | update | Vertragsfall zu `due` nach eigener Änderung in derselben Transaktion als Teil von `PERS-CT-12` (`SPEC-441` Nr. 6). |
| [ContractGateTest.kt](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ContractGateTest.kt), [PersistenzVertragsfaelleTest.kt](../../../../blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PersistenzVertragsfaelleTest.kt) | update | Tag auf `SPEC-441` Nr. 6 am Lauf des Doubles und am PostgreSQL-Lauf. |
| [Spezifikation](../../../../spec/specification.md) | update | Architect: `SPEC-004` j) „Gelesen und unverändert“ und `SPEC-441` Nr. 6, Absatz zu `due`, mit Historie. |
| [Integrations-Sensor](../../../../harness/sensors/integration-test.md) | update | Den Vertragsfall zu `due` nach eigener Änderung nennen. |
| [MemoryRecalculationStoreJobs.kt](../../../../blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryRecalculationStoreJobs.kt) | update | `due` liefert den Auftrag nach der Sperre und nur, wenn er dann noch fällig ist, wie PostgreSQL nach `FOR UPDATE`. Sonst meldete ein zweiter gleichzeitiger Aufruf einen veralteten Auftrag als Rest. |
| [Test-Sensor](../../../../harness/sensors/test.md) | update | Restmeldung und genaue Leerlaufdauer in der Testbindung benennen. Die Zeile von `make test` im [Sensor-Index](../../../../harness/README.md#sensors-feedback-gates) bleibt wie auf `main`: Sie nennt „Lease/Backoff“ und hält die Zellgrenze von 200 Zeichen. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix mit den Vertragsnachweisen und vom Lauf geschriebene Stempel. |

Nach der Verarbeitung liest `RecalculationStoreJobs.due` unter der Mandantensperre fällige `PENDING`-Aufträge
oder Aufträge mit abgelaufener Lease desselben Mandanten und überspringt fremde Sperren. Die Übernahme meldet für
V-1, welche Aufträge bei der Aufarbeitung der letzten Lease unverändert zurückgestellt wurden. Die Restprobe
liest höchstens deren Anzahl plus eins und sucht eine fällige Zeile außerhalb dieser unveränderten Aufträge.
Sie ändert keinen Auftrag. Der Modell-Ladefehler, das Versuchsbudget und die Lease bleiben im Recovery-Pfad.
Der Worker übergibt die `Duration` an `Thread.sleep`. Der Unit-Test vergleicht den angeforderten Wert im
JDK-Laufzeitereignis mit der Konfiguration.

**Abgleich nach der Zusammenführung mit `main`** (2026-12-17, Übernahme von Codex): Runner, Worker und die geänderten
Testdateien haben auf `main` seit der Basis des Zweigs keine Änderung, die den Diff berührt; die Zusammenführung lief
dort ohne Konflikt. `RecalculationStoreJobs.due` hat auf `main` die PostgreSQL-Umsetzung in `blf-persistence-postgresql`
(`FOR UPDATE SKIP LOCKED`, Reihenfolge nach `next_run_at` und `job_id`); sie hält dieselbe Sicht wie das gebundene
Double, die Restprobe bleibt ohne Schemaänderung. `SPEC-004` j), `SPEC-486` Nr. 1 und 1 a), `SPEC-510` und `SPEC-512`
sind unverändert. Die Rückführung nach `next` tritt damit nicht ein.

**Fall zur Restprobe aus der Übernahme:** Die Bedingung `active(...)` der Restprobe hatte keinen Fall, der unter ihrem
Wegfall rot wird; die bestehenden Fälle mit ruhendem Mandanten enden schon in der Übernahme. Der neue Fall in
`RecalculationLoadAuditTest.kt` setzt den Mandanten nach dem Abschluss des ersten Auftrags auf `SUSPENDED`.

**Benannt statt gebaut:**

- Kein Fall prüft Übernahme und Restprobe gegen die PostgreSQL-Umsetzung von `due`; die Fälle laufen gegen die
  gebundenen Doubles. Was die Probe von `due` braucht, halten die Vertragsfälle `PERS-CT-12` (Fälligkeit, Reihenfolge,
  Grenze, `SKIP LOCKED`), die in `make integration-test-blf-persistence-postgresql` gegen PostgreSQL laufen. Die
  Einheit führt keinen `RecalculationRunner`; einen Runner gegen PostgreSQL fährt erst das E2E-Target.
- Je Aufruf prüft die Übernahme jeden fälligen Auftrag mit abgelaufener letzter Lease erneut, nicht mehr höchstens
  `RECALCULATION_CLAIM_SIZE` davon; bei nicht verfügbarer Policy ist das je solchem Auftrag eine Frage an die
  Rechtequelle. Akzeptiertes Negativ: Ein solcher Auftrag setzt `MAX_RECALC_ATTEMPTS` abgelaufene oder gescheiterte
  Versuche voraus, und er bleibt nur, solange die Policy ausfällt; ohne Rest wartet der Faden `RECALCULATION_IDLE_WAIT`.
- Jede Runde liest die unverändert gelassenen Aufträge erneut. Bei D solchen Aufträgen vor dem Rest liest eine
  Übernahme rund D² / (2 · `RECALCULATION_CLAIM_SIZE`) Zeilen unter Sperre, bei D = 160 und Grenze 16 etwa 800 statt
  176. Akzeptiertes Negativ aus denselben Gründen wie oben; die Skalierungsmessung führt keinen solchen Bestand.

**Nacharbeit nach der Entscheidung zum Leerlauf** (Architect, 2026-12-17; Fassung in `SPEC-004` j), Absatz „Gelesen
und unverändert“, Lesart zu
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Happy Path):

- **Menge der gelesenen, unverändert gelassenen Aufträge in `claimJobs`**, gehalten gegen den Bestand: (1) erschöpfter
  Auftrag in `IN_PROGRESS` mit abgelaufener Lease, dessen `expireFailure` `null` liefert (`POLICY_UNAVAILABLE`,
  `POLICY_LIMIT_EXCEEDED`) — heute `deferred`; (2) ein Auftrag, dessen `jobs.update` der Übernahme `false` liefert —
  unter der Sperre aus `due` nicht erwartet, er gehört dennoch in dieselbe Menge. Übernommene und von
  `recoverExhausted` geschriebene Aufträge sind geändert: Sie zählen zur Gruppe, sind danach nicht mehr fällig und
  gehören nicht in die Menge.
- **Code:** `claimJobs` liest in derselben Transaktion in Runden. Die erste Runde liest `due(limit = claimSize)`; jede
  weitere liest `due(limit = unverändert.size + claimSize - claimed.size - geschrieben)` und bearbeitet allein
  Aufträge, deren `jobId` noch keine Runde gesehen hat. Sie endet bei `claimed.size + geschrieben >= claimSize` oder
  wenn eine Runde keinen neuen Auftrag liefert. `geschrieben` zählt die von `recoverExhausted` geschriebenen Aufträge.
  `ClaimBatch.deferred` führt die ganze Menge; die Restprobe bleibt `due(limit = deferred.size + 1)` ohne diese Menge.
  Kein Schema, kein Port und kein Worker ändert sich. Die Runden setzen voraus, dass `due` einen in derselben
  Transaktion geänderten Auftrag nur liefert, wenn er danach fällig ist (`SPEC-441` Nr. 6, Absatz zu `due`).
- **Fälle** in `RecalculationLoadAuditTest.kt`, Grenze 1, Policy der Rechtequelle nicht verfügbar:
  - Der bestehende Fall `Rest hinter zurueckgestellter letzter Lease haengt vom faelligen Nachfolger ab` erwartet
    ohne Nachfolger weiter `WorkResult(0, false)`. Mit fälligem Nachfolger erwartet er `WorkResult(1, false)`, den
    zurückgestellten Auftrag unverändert und den Nachfolger in `PENDING` mit `attempts` 0, `leaseVersion` 1 und
    `nextRunAt` im Backoff des ersten Versuchs; die Vorbereitung fragt die Rechtequelle, `POLICY_UNAVAILABLE` zählt
    keinen Versuch. Ist die Policy wieder da, schreibt die nächste Übernahme die Lease nach `QUARANTINED` und meldet
    den Nachfolger als Rest; der Aufruf danach schließt ihn ab. Ein sofortiger zweiter Aufruf liefert
    `WorkResult(0, false)`. Unter dem
    alten Verhalten liefert der Aufruf mit Nachfolger `WorkResult(0, true)` und lässt ihn unverändert: rot.
  - Neuer Fall: zwei zurückgestellte letzte Leases vor zwei fälligen Nachfolgern. Erwartet `WorkResult(1, true)`, dann
    `WorkResult(1, false)`, die zurückgestellten unverändert. Unter dem alten Verhalten `WorkResult(0, true)`: rot.
- **Mutationen**, je auf einer Wegwerfkopie, jede rot: (a) eine einzige Runde mit `limit = claimSize` (altes
  Verhalten); (b) höchstens eine weitere Runde; (c) weitere Runden ohne Grenze der Gruppe (übernimmt zwei bei Grenze
  1); (d) unverändert gelassene Aufträge zählen zur Gruppe; (e) die Restprobe ohne Ausschluss der Menge; (f)
  geschriebene Aufträge zählen nicht zur Gruppe — rot im Fall `Uebersprungener Kandidat verkuerzt die Gruppe und der
  dritte Auftrag bleibt faellig` (`WorkResult(2, false)` statt `WorkResult(1, true)`).
- **Vertragsfall von `due`** in `RecalculationStoreContract.kt`, neben `dueSelectsTheDueJobs`, für Testkit-Double und
  PostgreSQL (`dueSkipsOwnChanges`, Teil von `PERS-CT-12`): In einer Transaktion liefert `due(limit = 2)` zwei
  Aufträge; die Transaktion setzt den ersten per `update` auf `IN_PROGRESS` mit Lease nach `now` und den zweiten nach
  `QUARANTINED`. Ein zweites `due` in derselben Transaktion liefert den dritten und vierten fälligen, keinen der
  beiden. Unter dem Double vor seiner Änderung bleibt der Fall grün: Es las die eigenen Schreibvorgänge der
  Transaktion. Rot wird er unter der Mutation, die die Kandidaten aus dem festgeschriebenen Bestand liest und den vor
  der Sperre gelesenen Stand liefert (Probe in einer Wegwerfkopie, `ContractGateTest`).
  Nicht als Fall gebaut: der Commit einer fremden Transaktion zwischen Lesen und Sperre. Er liegt im Fenster zwischen
  Lesen und Sperre in `due` selbst, das der Port nicht anhalten lässt; das Double liest dafür denselben Zustand nach
  der Sperre wie PostgreSQL nach `FOR UPDATE`.

**Sperre der Restprobe** (Implementer, 2026-12-17): Der Fall `Restprobe sperrt den Rechtezaehler vor dem Lesen des
Mandanten` hält die Folge Sperre, Lesen am Ende des Aufrufs.

**Nacharbeit nach Review 2 und Verifikation 2** (Implementer, 2026-12-17; Klasse „Gruppengrenze hängt an der
Lieferform von `due`“):

- **Grenze je Auftrag:** Jede Runde übernimmt oder schreibt höchstens `claimSize - claimed.size - geschrieben` neue
  Aufträge; ist die Gruppe voll, bleibt jeder weitere gelesene Auftrag unberührt fällig. `SPEC-004` j) trägt das:
  Die Übernahme nimmt „bis zu einer Gruppe“ und liest weiter, „bis die Gruppe voll ist“; ein Auftrag jenseits der
  Grenze ist fällig und bearbeitbar, die Restprobe meldet ihn als Rest (`SPEC-486` Nr. 1). Er liegt nicht in der Menge
  der unverändert gelassenen und wird nur einmal gefunden. Die Grenze von `limit` bleibt; sie bestimmt allein, wie
  viele Zeilen eine Runde liest.
- **Fälle** in `RecalculationClaimWindowTest.kt`, je Zusammensetzung des Fensters einer, jeder rot unter dem Stand
  ohne die Grenze je Auftrag: frei gewordene fremde Sperren vor der zurückgestellten Lease bei Grenze 1 (Ablauf der
  Verifikation) und bei Grenze 16 mit 15 und 1 (Ablauf des Reviews); zwischen zwei Runden festgeschriebene Aufträge;
  ein geschriebener erschöpfter Auftrag im Fenster; ein Adapter, der den unverändert gelassenen nicht wieder liefert.
  Das Fenster stellt ein Auftragsspeicher nach, der `due` des gebundenen Doubles je Aufruf filtert: zurückgehaltene
  Zeilen sind fremd gesperrte nach `SKIP LOCKED`, die Ordnung bleibt die von `SPEC-441` Nr. 6. Allein der Fall ohne
  Wiederliefern weicht von `SPEC-441` Nr. 6 ab; er hält die Grenze auch für einen Adapter, der den Vertrag bricht.
- **Gescheitertes Schreiben einer erschöpften Lease:** `recoverExhausted` meldet `false`, wenn `recordFailure`
  `DISCARDED` liefert; der Auftrag gehört dann zur Menge der unverändert gelassenen. Fall `gescheitertes Schreiben einer
  erschoepften Lease zaehlt nicht zur Gruppe`.
- **Vertragsfall** `dueSkipsOwnChanges` prüft auch die dritte Zusage von `SPEC-441` Nr. 6: Die Transaktion lässt den
  dritten gelesenen Auftrag unverändert, das zweite `due` liefert ihn wieder vorn.
- **Mutationen**, je auf einer Wegwerfkopie, jede rot: (a), (d), (f) wie oben, angepasst an die Grenze je Auftrag;
  VB wie oben; VX: `due` des Doubles überspringt Zeilen, die die eigene Transaktion schon sperrt; G: ohne die Grenze je
  Auftrag (Gruppe über `claimSize`); R: `recoverExhausted` meldet nach `recordFailure` stets `true`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-346](../done/wave-011-testabdeckung/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md)
liegt in `done/`. Ein eigener Arbeitsbaum reproduziert die Restmeldung bei Claim-Größe 2 und die auf 0 ms
reduzierte Wartezeit bei 999.999 ns am übernommenen Stand.

Auf dem veröffentlichten Stand `c34ee8924` bestätigen JDK 21 und JDK 25 beide Startbefunde.
`make test` endete nach 328 s mit Exit 2 an den beiden erwarteten Assertions.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Restprüfung erfordert eine neue persistente Abfrage
  mit Änderung des Schemas. Der Planner trennt dann die Arbeit an der Persistenz vom Worker-Fix.
- `in-progress` → `open` (blockiert): Ein laufender Slice ersetzt den von der Restprüfung benötigten
  Fälligkeits- oder Lease-Leser. Die Arbeit wartet auf dessen integrierten Stand.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die beiden Reproduktionsfälle bestehen mit ihren Gegenfällen auf JDK 21 und 25. `make gates` ist auf `main` grün.
Die Closure-Notiz trägt Review, Verifikation und einen Steering-Loop-Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Bestand kann nach dem Lesen sofort wechseln. Der Restnachweis braucht dieselben Regeln für Fälligkeit, Lease
  und Mandantenzustand wie die Übernahme. Die Fälle prüfen feste Ausgangszustände und gleichzeitige Aufrufe getrennt.
- Kurze Intervalle liegen unter der Auflösung der Systemzeitmessung. Die Unit-Probe hält die Dauer am Wartevorgang,
  und der Schließfall prüft die Unterbrechung.
- Leerlauf ohne Pause bei voller Übernahmegrenze aus zurückgestellten Aufträgen: Sind `RECALCULATION_CLAIM_SIZE`
  Aufträge mit abgelaufener letzter Lease wegen eines vorübergehend nicht verfügbaren Modellstands unverändert
  zurückgestellt und ist dahinter ein weiterer Auftrag fällig, meldet die Restprobe nach dem Wortlaut von `SPEC-486`
  Nr. 1 Rest, die nächste Übernahme erreicht ihn aber nicht. Der Worker ruft dann ohne Pause erneut auf, bis der
  Modellstand wieder verfügbar ist. Ob `more` hier allein den von der nächsten Übernahme erreichbaren Rest meint oder
  die Übernahme an zurückgestellten Aufträgen vorbei weitergreift, ist eine Entscheidung über `SPEC-486` Nr. 1 und
  `SPEC-004` j) für den Architect; der Fall `Rest hinter zurueckgestellter letzter Lease haengt vom faelligen
  Nachfolger ab` hält das heutige Verhalten fest.
  **Auflösung (Architect, 2026-12-17):** Lesart b). Die Übernahme liest an gelesenen, unverändert gelassenen Aufträgen
  vorbei; sie zählen weder zur Gruppe noch als Rest (`SPEC-004` j), Absatz „Gelesen und unverändert“). Lesart a) hätte
  den Leerlauf beendet, aber den fälligen Nachfolger für die ganze Dauer des Policy-Ausfalls blockiert und `more` gegen
  den Wortlaut von `SPEC-486` Nr. 1 falsch gemeldet, obwohl er fällig und bearbeitbar ist. Folgen, nachgerechnet am
  Code: CPU — ohne Rest wartet der Faden `RECALCULATION_IDLE_WAIT`, statt ohne Pause zu kreisen; je Aufruf kommen die
  Prüfungen aller zurückgestellten Aufträge des Mandanten hinzu (akzeptiertes Negativ in §3). Fairness —
  `ALL_TENANTS` bleibt bei einer Gruppe je Mandant in aufsteigender Kennung; die zusätzlichen Lesungen bleiben in der
  Transaktion des betroffenen Mandanten. V-1 — die Restprobe schließt die Menge weiter aus; die Fälle in §3 ersetzen
  die Erwartung `WorkResult(0, true)`. Baubar im Slice: Änderung an `claimJobs`, keine an Schema, Port oder Worker.
  Keine ADR: Die Wahl ändert keine Komponente, Schnittstelle oder Abhängigkeit. Ausgang erst bei der Closure, mit den
  Fällen und Mutationen aus §3.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

**Belege.** Code-Review 1: [Report](../../../reviews/2026-12-15-slice-454-review.md) in `d6a975e58` (ohne Befund).
Verifikation 1: [Bericht](../../../reviews/2026-12-15-slice-454-verifikation.md) (Wartezeit verifiziert, Restmeldung
wegen V-1 offen). Beide Berichte von Codex gelten einem früheren Stand; V-1 ist mit den Runden der Übernahme
geschlossen. Code-Review 2: [Report](../../../reviews/2026-12-17-slice-454-review-2.md) in `4b330bab4` (zwei MEDIUM,
merge-blockierend), mit der Prüfung der Spec-Commits `79cd4da8e` (`SPEC-004` j), Absatz „Gelesen und unverändert“) und
`1e3405962` (`SPEC-441` Nr. 6, Absatz zu `due`) gegen
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), ohne
Befund an der Decke. Verifikation 2: [Bericht](../../../reviews/2026-12-17-slice-454-verifikation-2.md) in `8eee71209`
(nicht verifiziert, F-1 und F-2), Nachverifikation in `50e512516` an `f53ee770b`: verifiziert, Mutationen G, (f), R
und VX rot; sie deckt zugleich die Nachschau zum Review 2. Nacharbeit `066a6b30d`, `cc436cdd8`, `f53ee770b`: Review 2
F-1 bis F-5 und Verifikation 2 F-1 bis F-5 geschlossen. Offen ist allein Review 2 F-6, mit Träger (unten).

**DoD.** Die Liefer-Punkte Rest und Wartezeit stützen sich auf die Nachverifikation (Tabelle „Definition of Done“ dort).
Offen bleibt allein die Prüfung der Paarungen durch die Wellen-Closure.

**Gates und Zusammenführung.** `main` (`838ae72bd`) in `1b6f3416c` zusammengeführt: Stempel und Matrix von `main`, die
Historie der Spezifikation trägt beide Zeilen. `make gates` endete darauf mit Exit 0 und schrieb die Stempel der
Test-Tasks neu (geänderter Eingang durch `main`). `make stempel-check` nannte danach die Stempel von
`integration-blf-archive-postgresql`, `integration-blf-persistence-postgresql` und
`integration-open-iam-connector-keycloak` ungültig; `make integration-test` lief mit Exit 0 (fünf Einheiten `PASS`,
drei gelaufen). Die Matrix der Festlegungen ist mit `make spec-abdeckung` neu erzeugt (Exit 0, ohne Befund). Stempel und
Matrix stehen in `d6d805233`; danach endet `make stempel-check` mit Exit 0 und nennt keine Einheit ohne gültigen
Stempel.
`make gates` läuft auf dem Commit dieser Notiz erneut (`.harness/state/gates-passed.head`).

**E2E.** Keine Pflicht. Der Diff gegen `main` ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, keine Datei des Rahmens nach `SPEC-513` Anm. 6 Satz 3 (`build-logic/`, Gradle-Dateien der
Wurzel, `gradle/`, `tools/repo/tool-pins.txt`, `tools/repo/gradle.sh`, `Makefile`, `*.mk`), kein Skript eines
E2E-Targets. Er ändert Haupt- und Testquellen in `blf-engine`, `blf-testing` und `blf-persistence-postgresql`, die
Spezifikation, zwei Sensor-Beschreibungen, Plan, Berichte, Register und `stempel/`.

**Ausgang der Risiken aus §6.**

- Bestand wechselt nach dem Lesen: *eingetreten*, in diesem Slice geschlossen (slice-454). Frei gewordene fremde
  Sperren und zwischen zwei Runden festgeschriebene Aufträge ließen die Gruppe über `RECALCULATION_CLAIM_SIZE` wachsen
  (Review 2 F-1). Die Grenze je Auftrag hält sie für jede Lieferform von `due`; `RecalculationClaimWindowTest` führt
  je Zusammensetzung des Fensters einen Fall, Mutation G rot (Nachverifikation).
- Kurze Intervalle unter der Auflösung der Zeitmessung: *entfallen*. Die Fälle in `RecalculationWorkerTest` lesen die
  angeforderte Dauer aus dem JDK-Laufzeitereignis des Wartevorgangs (1 ns, 999.999 ns, 1 ms) statt einer gemessenen
  Zeit; `close` unterbricht einen wartenden Faden. Bestätigt in Verifikation 1 und 2.
- Leerlauf ohne Pause bei voller Gruppe aus zurückgestellten Aufträgen: *eingetreten*, in diesem Slice geschlossen
  (slice-454). Der Architect wählte Lesart b) in `79cd4da8e`; die Fälle und Mutationen aus §3 belegen sie. Die Fassung
  in `SPEC-004` j) ist als **Lesart** zum Happy Path von
  [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
  gekennzeichnet. Frage an den Operator: Gilt die Zusage „der Zielwert wird aktualisiert“ so, dass ein Auftrag, den
  die Übernahme vorübergehend nicht abschließen kann, keinen später fälligen aufhält? Eine abweichende Antwort ist ein
  Change Request.

**Weitere Befunde.** Review 2 F-6 (die Zeile `PERS-CT-12` des Pflichtfall-Katalogs in `SPEC-441` nennt `due` nicht;
die Fälle zu `due` laufen als „Teil von `PERS-CT-12`“): *weiter offen*, Träger
[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
Nr. 20, Architect; eingetragen in Ziel, DoD, §3 und Closure-Trigger dort. Kein eigener Slice: Der Schnitt hat keine
eigene Zusage, und slice-448 entscheidet schon Zeilen von `SPEC-441` in derselben Welle. Verifikation 2 F-6 und N-1
(Gate-Nachweis an einem Zwischenstand): mit dem Lauf oben geschlossen. Hinweis der Nachverifikation ohne Aktion: Der
Tag `SPEC-004 j) Gruppe auch ohne Wiederliefern` des Falls ohne Wiederliefern zählt in der Matrix zu `SPEC-004` j);
tragend ist `SPEC-510`, die der Fall ebenfalls nennt.

**Validator:** n/a, interne Korrektur der Hintergrundarbeit ohne neuen Nutzerwert.

**Lerneintrag.**

- *Benannte Spec-Lücke, geschlossen:* Ob `more` allein den Rest meint, den die nächste Übernahme erreicht, und ob die
  Übernahme an gelesenen, unverändert gelassenen Aufträgen vorbeiliest, legte die Spezifikation nicht fest (§6,
  Risiko 3). Ebenso wenig, in welchem Zustand `due` einen in derselben Transaktion geänderten Auftrag liefert. Der
  Architect hat beides in `79cd4da8e` und `1e3405962` festgelegt, Review 2 hat beide Commits gelesen.
- *Benannte Spec-Lücke mit Träger:* Der Pflichtfall-Katalog führt die Vertragsfälle zu `due` unter keiner Zeile.
  Träger:
  [slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 20.
- *Wiederkehr, gezählt:* `BEO-ALL/korrektur-erzeugt-neue-luecke`. Die Korrektur von V-1 leitete eine zugesagte
  Höchstzahl aus der Lesegrenze eines Ports ab und setzte damit eine Lieferform voraus, die kein Vertragsfall hielt.
  Gehalten ist sie erst, seit der Aufrufer je angenommenem Auftrag zählt.

**Beobachtungs-Register.** `evidence/slice-454.md` angelegt in `BEO-ALL/tragende-stelle-ohne-fall` (V-1 aus
Verifikation 1; Review 2 F-2 und F-3), `BEO-ALL/korrektur-erzeugt-neue-luecke` (Review 2 F-1),
`BEO-ALL/kopf-des-plans-hinter-diff-und-dod` und `BEO-ALL/plan-tabelle-neben-dem-code` (Verifikation 2 F-3),
`BEO-ALL/target-zeile-hinter-dem-inhalt` (Review 2 F-4) und `BEO-ALL/auslassung-ohne-benennung` (Review 2 F-5). Keine
neue Klasse; keine erreicht mit diesem Slice 3×. Ohne Eintrag: Review 2 F-6 (Spec-Lücke mit Träger, oben) und
Verifikation 2 F-6 (Zwischenstand, erwartet vor der Closure).

**Folge-Slice:** keiner neu; Review 2 F-6 geht an
[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`). Betroffen sind Runner,
Worker und ihre Unit-Sensoren.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 gesichtet. Die bereits verkörperten Einträge
`BEO-ALL/randwert-ohne-fall` und `BEO-ALL/tragende-stelle-ohne-fall` betreffen die volle letzte Gruppe, den
positiven unteren Zeitrand und ihre Gegenproben. `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (offen) betrifft die
Zuordnung jeder neuen Probe zum tatsächlich geprüften Teil der Festlegung.

Alle berührten Sub-Areas GF.
