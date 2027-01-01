# Slice slice-833: Ausnahmen an den Ports des Kerns vollständig einordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Prüfung auf Vorteile, Neuberechnung und Prozessschritt
gehören zum gemeinsamen Stand des Kerns, mit dem die Welle schließt.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 a) und d) · `SPEC-238` Nr. 1 f) · `SPEC-004` d) und h) · `SPEC-401`
Nr. 3 e) · `SPEC-382` Nr. 7 · `SPEC-462` Nr. 5 d) · `SPEC-454` Nr. 4 · `SPEC-492` Nr. 3 d) und e) · `SPEC-429` Nr. 6 ·
`SPEC-041` i) · `SPEC-442` Nr. 3 · `SPEC-004` j) · `SPEC-486` Nr. 1 b) und Nr. 5 f) · `SPEC-124` · `SPEC-454`
Nr. 3 c) · `SPEC-998` Nr. 4 · `SPEC-428` Nr. 7. Welche dieser Texte vor dem Start geändert
werden, nennt §3 unter „Sätze der Spezifikation“; der Slice ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Ausnahme, mit der die Umsetzung eines Ports einen Aufruf des Kerns beendet, führt zu dem Ausgang, den die
Spezifikation für diese Stelle nennt, gleich ob sie eine `RuntimeException` ist. Die Prüfung auf Vorteile antwortet
dann `POLICY_UNAVAILABLE`, und ein Auftrag, ein Schritt und ein Ereignis buchen ihren Ausgang im selben Lauf. Eine
Ausnahme in der Prüfung nach dem letzten Versuch beendet allein ihre Einheit. Fällt dabei die Rechteprüfung oder die
Pseudonymisierung aus, wartet die Einheit, und ein Entzug wirkt nach dem Ende der Störung.

**Begriffe:** *Geprüfte Ausnahme* ist eine `Exception`, die keine `RuntimeException` ist, in den Zellen vertreten durch
`IOException`. *Auswertungscode* ist `EVALUATION_ERROR` oder `EVALUATION_BUDGET_EXCEEDED`. *Abbruch* ist eine
`InterruptedException`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Einstufung eines SQL-Fehlers an der Lesung —
  [slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
  baut sie im Adapter.
  `TransactionFailed` erreicht hier jede Stelle wie bisher.
- `lastCode` am Auftrag — [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md).
- Übernahme der Freigeberschlüssel und der Betreiberbindungen, Schleifen der Worker, Start der Komposition —
  [slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md).
- `java.lang.Error` im Worker — `SPEC-486` Nr. 5 ist gebaut.
- Stellen, an denen eine Ausnahme schon jede Wirkung verhindert und den Aufruf beendet: Entscheidung der Policy,
  Freigabe von Tresoreinträgen, Schreiben der Formen. Ihr Ausgang ändert keine Freigabe und keinen Auftrag.
- ADR und Schema — keine Entscheidung zur Architektur, kein neuer Fehlercode und kein neues Feld.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfung auf Vorteile und Vergleich:** Wächter, Vorschau und Gleichheitsvergleich ordnen jede Ausnahme einer
      Lesung als Ausfall ein und halten sie von einem Fehler der Regel getrennt (AE-1 bis AE-6).
- [ ] **Abläufe:** Neuberechnung, Prozessschritt, Ereignisverarbeitung, Aufruf des Prozess-Adapters und Empfang vom
      Broker buchen ihren Ausgang in demselben Lauf und bearbeiten die übrigen Einheiten; ein fälliger Entzug wird nach
      dem Ende der Störung ausgeführt (AE-7 bis AE-14).
- [ ] **Prüfung nach dem letzten Versuch:** Endet sie mit einer Ausnahme, endet allein ihre Einheit wie nach einem
      gescheiterten letzten Versuch, und derselbe Aufruf übernimmt die übrigen fälligen; `advance` nennt den Zustand der
      beendeten Instanz (AE-22, AE-23). Endet sie mit einem Ausfall der Rechteprüfung, am Prozessschritt auch der
      Pseudonymisierung, wartet die Einheit, und die abgelaufene Übernahme zählt nicht als Versuch (AE-25 bis AE-32).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), aufgenommen vor der Änderung am Hauptcode.
- [ ] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] §3 führt die Zuordnung je Aufrufstelle und Art der Ausnahme nach `implement-slice` Schritt 18.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] `referenzanwendung/` ist Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (AE-23 8)): Die Closure fährt alle E2E-Targets
      nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard.kt`) | update | `open` und `check` |
| `blf/core/blf-engine/src/main/` (`RuleGraphCalculationPreview.kt`, `ProtectedEquality.kt`) | update | Lesesicht der Vorschau hinter einer Hülle, die Ausfälle einordnet; Formen eines Vergleichs |
| `blf/core/blf-engine/src/main/` (`RecalculationRunner.kt`, `RecalculationPreparation.kt`, `EventProcessing.kt`, `BrokerMessageIntake.kt`, `RuleActivationWork.kt`) | update | Ausgang je Auftrag, Ereignis und Nachricht; die zwei Policy-Codes der Prüfung nach dem letzten Versuch nehmen die Erhöhung von `attempts` zurück; Laden des Modells an den drei Lesestellen von `rights.current` (`prepare`, `checkReloads`, `current`); Meldung eines nicht erfassten Ereignisses |
| `blf/core/blf-process/src/main/` (`ProcessKernel.kt`, `ProcessDispatch.kt`, `ProcessClaimBooking.kt`, `ProcessClaimPlanner.kt`, `ProcessTransitions.kt`) | update | Ausgang je Schritt und je Aufruf des Adapters; Meldung wie oben; Ende der Instanz nach der Prüfung in einer weiteren Transaktion; danach übernimmt derselbe Aufruf erneut, die Gruppe um die beendete verkleinert. Eigener Ausgang der Prüfung für die drei wartenden Codes; er setzt `stepAttempts` auf den Wert vor der Übernahme und entfernt die Lease, was `DeferredClaim` nicht tut |
| `blf/domain/blf-model/src/main/` (`ExpiredLeaseSlot.kt`) | update | eigener Weg für Ausnahmen; das Scheitern der weiteren Transaktion erreicht den Aufrufer |
| `spec/specification.md` | read | Constraint; die Sätze liegen vor dem Start auf `main` |
| Testquellen von `blf-policy`, `blf-engine`, `blf-process`, `blf-testing` | create, update | AE-1 bis AE-14, AE-22, AE-23, AE-25 bis AE-32, in eigenen Klassen neben den vorhandenen; Ports über die gebundenen Doubles des Testkits |
| `blf/testing/blf-testing/src/test/` (`RecalculationRunnerClaimTest.kt`, „ein fremder Code der letzten Prüfung …“), `blf/core/blf-engine/src/test/` (`RecalculationLoadAuditTest.kt`, „Ausnahme eines anderen Vertrags in der Pruefung der letzten Lease …“), `blf/core/blf-process/src/test/` (`ProcessKernelGrundlageTest.kt`, „eine Ausnahme eines anderen Vertrags in der Leseprobe …“) | update | Erwartung nach `SPEC-486` Nr. 5 f): Auftrag `QUARANTINED` bzw. Instanz `FAILED`, der Aufruf gelingt; es entsteht weiterhin kein Ereignis der Ladeabweisung |
| `referenzanwendung/src/durchstich/` (eigene Klasse) | create | AE-23 8) gegen PostgreSQL |
| `RecalculationLoadAuditTest.kt` („abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit …“, „Rest hinter zurueckgestellter letzter Lease …“, „Uebernahme liest an zwei zurueckgestellten letzten Leases vorbei“), `RecalculationDeferralSignalsTest.kt` („die Pruefung einer abgelaufenen letzten Lease zaehlt allein mit ihrer Buchung“) | update | Erwartung nach `SPEC-004` j): `PENDING` mit zurückgegebenem Versuch |
| `RecalculationClaimWindowTest.kt` | update | ein anderer Grund für „unverändert“, etwa ein gescheitertes `update`; das Weiterlesen hinter unveränderten Aufträgen bleibt belegt |
| `docs/user/auftraege-und-warteschlangen.md` | update | Abschnitt „Neuberechnung“, Punkt „Ausnahme“: Abbruch im letzten erlaubten Versuch bei ausgefallener und bei verfügbarer Policy; was hilft, wenn sich beides wiederholt |
| `docs/user/komposition.md` | update | Abschalten beim letzten erlaubten Versuch: Fällt dann die Policy oder der Schlüsselspeicher aus, wartet die Instanz |
| `tools/repo/process-proof/soll.tsv` | update | Sollform des Prozesskerns und des Wächters neu abgeleitet |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Gelesen werden:** `spec/specification.md` (Stellen im Kopf), `RelationExpressionReads.kt`, `TenantRun.kt`,
`ProcessClaimGroup.kt`.

**Sätze der Spezifikation.** Sie gehen dem Bau als eigene Änderung voraus:

| Stelle | Inhalt |
|---|---|
| `SPEC-486` Nr. 5 f) | Eine Ausnahme in der Prüfung nach dem letzten Versuch beendet allein die Einheit, in einer weiteren Transaktion und unter den Bedingungen wie nach einem `Error`; derselbe Aufruf übernimmt die übrigen fälligen, die beendete zählt in der Gruppe. Ausgenommen sind Abbruch, Ausfall der Datenhaltung und jeder Fehler, dessen Ausgang der Abschnitt der Arbeit nennt: Abweisung beim Laden, `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED`, bei der Neuberechnung auch bei einer Ausnahme beim Laden des Modells, beim Prozessschritt auch `PSEUDONYMIZATION_UNAVAILABLE` |
| `SPEC-124` | Die Ausnahme beendet allein diese Instanz. Endet die Prüfung mit `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` oder `PSEUDONYMIZATION_UNAVAILABLE`, bleibt die Instanz `RUNNING`: `stepAttempts` auf den Wert vor der abgelaufenen Übernahme, Lease entfernt, `stepDeferrals` um 1 erhöht, `nextRunAt` nach der Wartezeit; `advance` liefert `WAIT` |
| `SPEC-454` Nr. 3 c) | Die abgelaufene Übernahme zählt dann ebenso wenig als Versuch |
| `SPEC-004` b), h) und j), `SPEC-998` Nr. 4 | Entscheidung des Nutzers vom 2027-01-01: Endet die Prüfung des letzten Versuchs mit `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`, auch weil das Berechtigungsmodell nicht lädt, setzt dieselbe Transaktion den Auftrag nach `PENDING`, `attempts` auf den Wert vor der abgelaufenen Übernahme und `nextRunAt` nach dem Backoff zu `leaseVersion`. Der Auftrag zählt in der Gruppe, und die nächste Übernahme rechnet erneut. Die Lesart „gelesen und unverändert“ bleibt; ihr Beispiel ist künftig ein Auftrag, für den der Platz nach `SPEC-486` Nr. 5 e) belegt ist |
| `SPEC-428` Nr. 7, `SPEC-486` Nr. 5 e) | Nachzug: Die Instanz endet nach dem Abschalten nicht `FAILED`, wenn ihre Prüfung ohne Versuch endet; eine ohne Versuch zurückgestellte Einheit zählt beim Einzellauf nicht |

**Texte der Anwenderdoku.** Der Bau trägt sie ein.

`docs/user/auftraege-und-warteschlangen.md`, Abschnitt „Neuberechnung“, statt des Punkts „Ausnahme“:

> - **Nach einem Abbruch im letzten erlaubten Versuch**, etwa durch einen Absturz, prüft der nächste Aufruf nach Ablauf
>   der Lease die Policy. Ist sie ausgefallen oder lädt das Berechtigungsmodell nicht, zählt der abgebrochene Versuch
>   nicht: Der Auftrag geht auf `PENDING`, zählt wie oben und rechnet später von selbst neu. Ist die Policy verfügbar,
>   geht er in `QUARANTINED`; nehmen Sie ihn dann wieder auf.
> - **Wiederholt sich beides:** Nennen die Logeinträge immer wieder dieselbe `job_id`, und bricht dazwischen der Worker
>   ab, beheben Sie zuerst den Ausfall der Policy. Beim nächsten Abbruch geht der Auftrag dann in `QUARANTINED`. Dort
>   können Sie ihn nach der Ursache des Abbruchs wiederaufnehmen oder verwerfen.

`docs/user/komposition.md`, Abschalten, nach „endet die Instanz `FAILED`, und ein Entzug bleibt aus“:

> Fällt dann gerade die Policy oder der Schlüsselspeicher aus, wartet die Instanz stattdessen und führt den Schritt
> später aus.

**Zuordnung je Aufrufstelle und Art der Ausnahme.** An jeder Stelle gehen `TransactionFailed`, `ScopeViolation`, die
vermerkten Ladeabweisungen und `Error` ihren bisherigen Weg; die Spalte „Abbruch“ gilt für `InterruptedException`.
Für `ScopeViolation` heißt das: Am Wächter erreicht sie den Aufrufer, `processJob` bucht sie als Versuch.

| Aufrufstelle | Satz | Geprüfte Ausnahme | Abbruch | Fall |
|---|---|---|---|---|
| `ModelRightsChangeGuard.open`: Sperre der Zuweisungen, Laden des Modells, Bilden der Sicht | `SPEC-388` Nr. 1 a) | `BlfException(POLICY_UNAVAILABLE)` | ebenso, Unterbrechungszeichen gesetzt | AE-1 bis AE-3 |
| `ModelRightsChangeGuard.check` | `SPEC-388` Nr. 1 a) | `Reject(POLICY_UNAVAILABLE)` (Bestand) | ebenso, Unterbrechungszeichen gesetzt | AE-3 |
| `RuleGraphCalculationPreview`: `find`, `relations`, `calculationForms` der Lesesicht | `SPEC-388` Nr. 1 a) und d) | `POLICY_UNAVAILABLE`; ebenso jede `BlfException` der Sicht, auch mit Auswertungscode | wie `check` | AE-4, AE-5 |
| `ProtectedEquality`: Lesen und Bilden der Formen | `SPEC-238` Nr. 1 f) | unverändert weiter an den Ablauf; `BlfException` mit `POLICY_UNAVAILABLE` oder Auswertungscode ist `PSEUDONYMIZATION_UNAVAILABLE` | unverändert | AE-6 |
| `RecalculationRunner.processJob`: Vorbereiten, Schreiben | `SPEC-004` d) und h) | `PENDING` mit Backoff, ein Versuch; aus der Prüfung auf Vorteile ohne Versuch | verlässt den Lauf, nichts gebucht | AE-7, AE-8, AE-14 |
| `ProcessKernel.step`: Definition, Wirkung | `SPEC-462` Nr. 5 d), `SPEC-401` Nr. 3 e), `SPEC-382` Nr. 7 | ein gescheiterter Versuch; aus der Prüfung auf Vorteile ohne Versuch | verlässt den Lauf, nichts gebucht | AE-9, AE-14 |
| `EventProcessing.attempt` | `SPEC-492` Nr. 3 e) | Zeile bleibt ohne `handledAt`, Backoff, Zähler und Logeintrag | verlässt den Lauf, nichts gebucht | AE-10, AE-14 |
| `RecalculationPreparation`: `rights.current` in `prepare`, `checkReloads` und `current` | `SPEC-004` d) und j) | `BlfException(POLICY_UNAVAILABLE)`, ebenso nach jeder `RuntimeException` ohne Einordnung | ebenso, Unterbrechungszeichen gesetzt; der Ablauf prüft es vor dem Buchen | AE-7 d), AE-23 9) |
| `ProcessDispatch.invoke`: `wake`, `cancel` | `SPEC-454` Nr. 4 | Aufruf bleibt offen mit Backoff | verlässt den Lauf, nichts gebucht | AE-11, AE-14 |
| `BrokerMessageIntake`: Empfang im Kern, Verbraucher | `SPEC-429` Nr. 6, `SPEC-492` Nr. 3 d) und e) | `RETRY`; übrige Verbraucher erhalten die Nachricht | `RETRY`, Unterbrechungszeichen gesetzt | AE-12 |
| Prüfung auf Vorteile innerhalb eines Auftrags oder Schritts | `SPEC-486` Nr. 1 b) | siehe `processJob` und `step` | Der Wächter antwortet `POLICY_UNAVAILABLE` mit gesetztem Zeichen; der Ablauf prüft das Zeichen vor dem Buchen und verlässt den Lauf, nichts gebucht | AE-3, AE-14 |
| `RecalculationRunner.expireFailure` mit `finishExpired`, `ProcessClaimPlanner.verifyExpiredLease` mit `finishExpiredLease` | `SPEC-486` Nr. 5 f), `SPEC-004` j), `SPEC-124` | Einheit endet `QUARANTINED` bzw. `FAILED` in einer weiteren Transaktion; ebenso nach `RuntimeException` und jeder `BlfException` ohne eigenen Ausgang; entschieden wird am eingestuften Fehler, nachdem die Ausnahme `unitOfWork.execute` verlassen hat | verlässt den Lauf, Einheit unverändert | AE-22, AE-23 |
| `ProcessClaimPlanner.verifyExpiredLease`: `BlfException` mit `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` oder `PSEUDONYMIZATION_UNAVAILABLE` | `SPEC-124`, `SPEC-454` Nr. 3 c) | entfällt; der Code führt zum Warten ohne gezählten Versuch | siehe vorige Zeile | AE-25 bis AE-30 |
| Buchen eines Ausgangs und Erfassen einer Ladeabweisung (`fail`, `finishStepFailure`, `recordClaimRejection`, `auditRejection` in `EventProcessing` und `RuleActivationWork`, `ProcessClaimBooking.append`) | `SPEC-041` i), `SPEC-442` Nr. 3 | wie der Ausfall der Datenhaltung: nichts geändert, Meldung ohne Inhalt | verlässt den Lauf | AE-13 |

**Zellen:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| AE-1 | `open`; `IOException` je an der Sperre der Zuweisungen, am Laden des Modells und am Bilden der Sicht | `POLICY_UNAVAILABLE`; die Handlung des Aufrufers hat keine Wirkung | je Aufruf: allein `RuntimeException` gefangen; Laden des Modells außerhalb des Fangs | Unit |
| AE-2 | `open`; vermerkte Ladeabweisung, `TransactionFailed` je Art, `ScopeViolation`, `Error` je Aufruf | unverändert beim Aufrufer | je Art: als `POLICY_UNAVAILABLE` eingeordnet | Unit |
| AE-3 | `open` und `check`; Abbruch an einer Lesung | `POLICY_UNAVAILABLE`, und `Thread.isInterrupted` ist wahr | Zeichen nicht gesetzt | Unit |
| AE-4 | Vorschau einer Änderung mit eigenem Vorteil; `BlfException` je Auswertungscode aus `find`, `relations` und `calculationForms`, je am ausgewerteten Objekt und über einen gelesenen Pfad; dazu je `IOException` | `Reject(POLICY_UNAVAILABLE)` | je Lesung und Code: als Fehler der Regel gewertet | Unit |
| AE-5 | dieselbe Regel endet selbst mit einem Auswertungsfehler: Division durch null, Aufwandsgrenze, ungültiger Pfad | das Attribut behält seinen gespeicherten Wert; Antwort wie im Bestand | jeder Auswertungscode als `POLICY_UNAVAILABLE` | Unit |
| AE-6 | Vergleich zweier pseudonymisierter Werte; das Lesen der Formen endet je mit beiden Auswertungscodes; in Validierung, Neuberechnung, Standwahl und `samePseudonym`; Gegenfälle: `TransactionFailed`, Vergleich ohne gemeinsamen Schlüssel | `PSEUDONYMIZATION_UNAVAILABLE`, nichts geschrieben, kein Ergebnis „ungleich“; Gegenfälle: `TransactionFailed` bzw. `EVALUATION_ERROR` | Code läuft unverändert weiter; jeder Auswertungscode umgewandelt | Unit |
| AE-7 | Gruppe aus drei Aufträgen; beim ersten `IOException` a) beim Lesen seiner Eingaben, b) beim Schreiben, c) an der Prüfung auf Vorteile, d) beim Laden des Modells in der Vorbereitung | erster Auftrag im selben Lauf `PENDING` mit Backoff, a) und b) mit einem Versuch, c) und d) ohne; die zwei übrigen `COMPLETED`; der Mandant zählt nicht als gescheitert | allein `RuntimeException` gefangen; c) oder d) zählt einen Versuch | Unit |
| AE-8 | Neuberechnung, deren Ergebnis eine Berechtigung entzieht; die Prüfung auf Vorteile endet `MAX_RECALC_ATTEMPTS` + 1 Mal mit `IOException`, danach nicht mehr | Auftrag nie `QUARANTINED`; der nächste fällige Lauf entzieht genau einmal | Versuch gezählt | Unit |
| AE-9 | Schritt `END_ASSIGNMENT` mit Höchstzahl 1; `IOException` a) an der Prüfung auf Vorteile, danach behoben, b) an einem anderen Port | a) kein Versuch, Backoff, danach endet die Zuweisung genau einmal; b) nach der Höchstzahl `FAILED` nach `SPEC-462` Nr. 5 d), sofort gebucht | allein `RuntimeException` gefangen; a) zählt einen Versuch | Unit |
| AE-10 | drei Ereignisse eines Mandanten; das Verarbeiten des ersten endet mit `IOException` | erstes ohne `handledAt`, mit Backoff, `blf.events.processing.failed` um eins; die übrigen im selben Lauf verarbeitet; nach der Störung auch das erste, genau einmal | allein `RuntimeException` gefangen | Unit |
| AE-11 | drei offene Aufrufe; `wake` bzw. `cancel` des ersten endet mit `IOException` | erster bleibt offen, nächster Versuch nach dem Backoff; die übrigen bestätigt | allein `RuntimeException` gefangen | Unit |
| AE-12 | Empfang mit zwei Verbrauchern; `IOException` a) aus der Verarbeitung im Kern, b) vom ersten Verbraucher; c) Abbruch wie a) | `RETRY`; b) der zweite erhält die Nachricht, `blf.events.delivery.failed` zählt den ersten; c) Zeichen gesetzt | je Fang: allein `RuntimeException` | Unit |
| AE-13 | Buchen des Ausgangs bzw. Erfassen der Ladeabweisung endet mit `IOException`, je Stelle der Zuordnung | nichts geändert, Meldung ohne Inhalt, die übrige Gruppe läuft; nach dem Ablauf der Lease bzw. beim nächsten Lauf gebucht | je Stelle: allein `RuntimeException` gefangen | Unit |
| AE-14 | Abbruch beim ersten von drei Aufträgen, Schritten, Ereignissen und Aufrufen; bei Auftrag und Schritt auch innerhalb der Prüfung auf Vorteile | der Lauf endet, Zeichen gesetzt, nichts gebucht, auch kein `PENDING` und keine Wiederholung ohne Versuch; keine weitere Einheit beginnt | Abbruch wie jede andere Ausnahme gebucht; das Zeichen vor dem Buchen nicht geprüft | Unit |
| AE-22 | drei fällige Einheiten eines Mandanten, die erste mit verbrauchten Versuchen und abgelaufener Lease, daneben ein zweiter Mandant; ihre Prüfung endet bei jedem Aufruf mit 1) `IOException`, 2) `IllegalStateException`, 3) `BlfException(SCHEMA_VALIDATION_FAILED)`; je a) Neuberechnung, b) Prozessschritt, c) `advance` dieser Instanz | die erste im selben Aufruf a) `QUARANTINED`, b) und c) `FAILED`, genau einmal, und sie zählt in der Gruppe; a) und b) die zwei übrigen bearbeitet, kein Mandant gescheitert; c) Antwort `DONE` | je Arbeit und Art: Ausnahme verlässt die Übernahme; die erste bleibt unverändert fällig; die übrigen warten auf den nächsten Aufruf | Unit |
| AE-23 | Gegenfälle derselben Prüfung, je Neuberechnung und Prozessschritt: 1) `TransactionFailed`, 2) `PERSISTENCE_UNAVAILABLE`, 3) Abbruch, 4) vermerkte Ladeabweisung, 5) `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` bei der Neuberechnung, 6) `leaseVersion` vor der weiteren Transaktion geändert, 7) weitere Transaktion scheitert, 8) der Speicher wirft eine `SQLException` a) mit `40P01`, b) bei Verbindungsverlust, 9) `IOException` und `IllegalStateException` beim Laden des Modells der Neuberechnung an zwei solchen Aufträgen, danach behoben | 1), 2) und 7) Mandant gescheitert, Einheit unverändert, der nächste Aufruf prüft erneut; 3) Lauf endet, Einheit unverändert, Zeichen gesetzt; 4) Ausgang wie im Bestand; 5) wie AE-31; 6) nichts geändert, die Einheit zählt in der Gruppe; 8) a) Wiederholung der Übernahme, danach Ausgang wie ohne Störung, b) Mandant gescheitert, Einheit unverändert; 9) beide `PENDING` mit zurückgegebenem Versuch, je eine Zählung mit `POLICY_UNAVAILABLE`, kein `QUARANTINED`, kein Ereignis, spätere fällige bearbeitet; nach der Störung rechnen beide und enden `COMPLETED` | je Art: als gescheiterter letzter Versuch gebucht; 6) ohne Vergleich der `leaseVersion`; 7) Scheitern verschluckt; 8) Entscheidung vor der Einstufung durch die Unit of Work; 9) Ausnahme ohne Code bucht den letzten Versuch, Auftrag bleibt unverändert | Unit; 8) Unit mit einer Unit of Work, die erst nach dem Ende der Arbeit einstuft, und E2E |
| AE-25 | drei fällige Instanzen, die erste mit verbrauchtem Budget und abgelaufener Lease; ihre Prüfung endet je mit `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und `PSEUDONYMIZATION_UNAVAILABLE`; Höchstzahl 1 und 8; a) `PROCESS_STEP`, b) `advance` | erste `RUNNING`, `stepAttempts` um eins kleiner, ohne Lease, `stepDeferrals` um eins größer, `nextRunAt` nach Backoff; eine Zählung in `blf.process.step.deferred` und ein Logeintrag mit dem Code; a) die übrigen im selben Aufruf bearbeitet, Mandant nicht gescheitert, b) `WAIT` mit der Wartezeit | je Code: als Scheitern des Mandanten; als `FAILED` | Unit |
| AE-26 | wie AE-25 mit `END_ASSIGNMENT`; die Störung endet vor der nächsten Übernahme | die Zuweisung endet genau einmal, Instanz `COMPLETED` | `stepAttempts` bleibt: Instanz endet `FAILED`, Zuweisung besteht | Unit |
| AE-27 | die Störung hält über drei Übernahmen an; die Auswertung des Schritts endet mit demselben Code | immer `RUNNING`, kein Versuch gezählt, Wartezeit wächst | `stepDeferrals` beginnt bei jeder Übernahme neu | Unit |
| AE-28 | nach AE-25 wird der Mandant gesperrt und wieder aktiviert; die Sperre beginnt im Zeitraum der alten Lease | die nächste Übernahme geht vom zurückgesetzten Wert aus und zieht nichts weiter ab | Lease bleibt stehen: zweiter Abzug | Unit |
| AE-29 | `INVOKE_ACTIVITY`; die Prüfung der Parameter endet mit `PSEUDONYMIZATION_UNAVAILABLE`, danach behoben | Activity erneut mit derselben `commandId` gerufen, ihre Befehle wirken einmal | Instanz endet `FAILED` | Unit |
| AE-30 | Gegenfall: Die Prüfung gelingt oder endet mit `EVALUATION_ERROR` | `FAILED` wie im Bestand | jeder Code wartet | Unit |
| AE-31 | drei fällige Aufträge, der erste mit verbrauchten Versuchen und abgelaufener Lease; seine Prüfung endet mit a) `POLICY_UNAVAILABLE`, b) `POLICY_LIMIT_EXCEEDED`, c) nicht ladbarem Modell mit geschuldetem Ereignis; Höchstzahl 1 und 8 | erster `PENDING`, `attempts` um eins kleiner, ohne Lease, gleiche `leaseVersion`, `nextRunAt` nach Backoff zu `leaseVersion`; eine Zählung in `blf.recalculation.deferred` und ein Logeintrag; Objekt und Vermerke unverändert; c) genau ein Ereignis; der Aufruf übernimmt die zwei übrigen | Auftrag bleibt unverändert; Wartezeit nach `attempts` | Unit |
| AE-32 | nach AE-31 a) endet die Störung; 1) die Übernahme läuft durch, und der neue Wert nimmt ein Recht weg; 2) die Übernahme läuft erneut ohne Ausgang ab, und die Prüfung gelingt | 1) Wert genau einmal geschrieben, `COMPLETED`, kein `QUARANTINED`; 2) `QUARANTINED` mit `RECALCULATION_ATTEMPTS_EXHAUSTED` | 1) `attempts` bleibt beim Höchstwert: `QUARANTINED` ohne neuen Wert; 2) Versuch auch nach gelungener Prüfung zurückgegeben | Unit |

AE-23 8) braucht Kern und PostgreSQL zusammen. Die Integrationseinheit der Persistenz bindet den Kern nicht ein, deshalb
trägt den Lauf gegen PostgreSQL die Stufe E2E. AE-24 gehört zu
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md). Die Policy-Codes in AE-25
stellt das Double der Auswertung her; im heutigen Kern erreicht die Prüfung vor allem `PSEUDONYMIZATION_UNAVAILABLE`.

**Beleglage vor dem Bau.** Bis zur Aufnahme nach der DoD ist kein Ablauf gefahren.

| Art | Zellen |
|---|---|
| Fangstelle am Code gelesen: gefangene Typen und Reihenfolge der Zweige | AE-1, AE-3, AE-4, AE-6, AE-7 a) und b), AE-9 b), AE-10 bis AE-13, AE-22, AE-23 5) und 9), AE-25, AE-31 |
| Aus den gelesenen Stellen hergeleitet: Zahl der Versuche, Zeitpunkt des nächsten Laufs, Ausgang nach dem Ende der Störung | AE-7 c) und d), AE-8, AE-9 a), AE-14, AE-23 8), AE-26 bis AE-29, AE-32, die Folgen in AE-10, AE-11, AE-13 und AE-22 |
| Bestand, voraussichtlich schon grün | AE-2, AE-5, Gegenfälle in AE-6, AE-23 1), 2), 4), 6) und 7), AE-30 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-388` Nr. 1 a): eine Ausnahme beim Lesen ist `POLICY_UNAVAILABLE`; `TransactionFailed` erreicht den Aufrufer | AE-1, AE-3, AE-4; AE-2 |
| `SPEC-388` Nr. 1 d): Fehler der Regel in der Vorschau | AE-5 |
| `SPEC-238` Nr. 1 f): Ausfall beim Lesen der Formen, nie `EVALUATION_ERROR`; Fehler der Datenhaltung bleibt `TransactionFailed` | AE-6 |
| `SPEC-004` d), h): gescheiterter Durchlauf, Versuch, `POLICY_UNAVAILABLE` ohne Versuch | AE-7, AE-8 |
| `SPEC-401` Nr. 3 e), `SPEC-382` Nr. 7, `SPEC-462` Nr. 5 d) | AE-9 |
| `SPEC-492` Nr. 3 e): Verarbeitung einer Zeile, ohne die übrigen aufzuhalten | AE-10 |
| `SPEC-454` Nr. 4: Wiederholung des offenen Aufrufs | AE-11 |
| `SPEC-429` Nr. 6, `SPEC-492` Nr. 3 d): erneute Zustellung, übrige Verbraucher | AE-12 |
| `SPEC-041` i), `SPEC-442` Nr. 3: Ereignis nicht schreibbar | AE-13 |
| `SPEC-486` Nr. 1 b): Abbruch des Fadens verlässt den Lauf | AE-14; Scheitern eines Mandanten: Bestand in `TenantRun`; Faden und Wartezeit: [slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) |
| `SPEC-486` Nr. 5 f), neu: Ausnahme beendet die Einheit; übrige im selben Aufruf; Zählung in der Gruppe; `advance` | AE-22 |
| `SPEC-486` Nr. 5 f), neu: ausgenommene Fehler, Bedingungen und Scheitern der weiteren Transaktion | AE-23 |
| `SPEC-124` und `SPEC-454` Nr. 3 c), neu: drei Codes warten, die abgelaufene Übernahme zählt nicht | AE-25 bis AE-29; AE-30 |
| `SPEC-124`, neu: Ausnahme beendet allein diese Instanz; jeder andere Fehler ist ein Scheitern des Mandanten | AE-22 b) und c); AE-23 1) und 2); nicht lesbare Zeile: [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) |
| `SPEC-004` j): kein Auftrag hält einen später fälligen auf | AE-22 a), AE-23 9); nicht lesbare Zeile: [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) |
| `SPEC-004` b), h) und j), neu: Ausfall der Rechteprüfung in der Prüfung des letzten Versuchs | AE-31, AE-32, AE-23 5) und 9) |
| `SPEC-004` j): gelesen und unverändert | Bestand: `RecalculationClaimWindowTest` mit anderem Grund (§3) |
| `SPEC-998` Nr. 4: offene Tilgung bleibt offen | Ausnahme: [slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) und [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) bauen die Tilgung |
| `SPEC-428` Nr. 7: Instanz nach dem Abschalten | AE-25, AE-26 |
| `SPEC-486` Nr. 5 e): zurückgestellte Einheit beim Einzellauf | AE-25, AE-31 |
| DoD Prüfung auf Vorteile / Abläufe / Prüfung nach dem letzten Versuch | AE-1 bis AE-6 / AE-7 bis AE-14 / AE-22, AE-23, AE-25 bis AE-32 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Bau ist noch nicht freigegeben; der Nutzer gibt ihn frei.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) liegt in `done/` (erfüllt); er
  ändert `RecalculationRunner.kt`, `ProcessKernel.kt` und die Auswertung der Engine.
- [slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
  liegt in `done/`. Erst damit ist
  ein Konflikt oder Verbindungsverlust schon an der Lesung als `TransactionFailed` zu erkennen; vorher nähme die Prüfung
  nach dem letzten Versuch ihn als Ausnahme der Einheit und beendete sie.
- Die Sätze zu `SPEC-486` Nr. 5 f), `SPEC-124`, `SPEC-454` Nr. 3 c), `SPEC-004` b), h) und j), `SPEC-998` Nr. 4
  und `SPEC-428` Nr. 7 (§3, „Sätze der Spezifikation“) liegen gegengelesen auf `main`.
- Ein unabhängiges Review dieses Plans ist eingearbeitet.
- Kein anderer laufender Slice ändert eine der genannten Hauptdateien.

**Bindung nach außen:** Die Folge ist 825, dieser Slice, danach
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) und
[slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md), dann
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md). 774 ändert ebenfalls
`RecalculationRunner.kt`. 835 setzt diesen Slice fachlich nicht voraus und teilt keine Hauptdatei; gemeinsam sind
`soll.tsv`, Matrix und Stempel. Er liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**E2E:** Der Plan ändert mit dem Fall zu AE-23 8) eine Datei unter `referenzanwendung/`; es gilt die Zeile der DoD.

**Rückführungen:**

- `in-progress` → `next`: Der Bau verlangt Hauptcode außerhalb der in §3 genannten Dateien, oder der Diff ist nicht
  mehr in einem Review lesbar. Dann geht der dritte Liefer-Punkt als eigener Slice; die ersten zwei brauchen keinen
  neuen Satz.
- `in-progress` → `open`: Eine Stelle der Zuordnung verlangt einen Ausgang, den kein Satz der Spezifikation nennt; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein weiter Fang verdeckt einen Programmfehler, der bisher den Lauf beendete. Jede Stelle bucht einen Versuch oder
  meldet; AE-7 und AE-10 prüfen Zähler und Meldung. — **Ausgang:** bei der Closure.
- Die Hülle der Lesesicht ordnet einen Fehler der Regel als Ausfall ein, und eine zulässige Änderung wird abgewiesen.
  AE-5 prüft es. — **Ausgang:** bei der Closure.
- Ein Prozessschritt, der etwas entziehen soll, endet auch dann `FAILED`, wenn die Prüfung nach seinem letzten Versuch
  mit einer anderen Ausnahme als einem der drei wartenden Codes endet. Das ist der Ausgang, den der verbrauchte letzte
  Versuch ohnehin hat. — **Ausgang:** bei der Closure.
- **Grenze, nicht lesbare Zeile:** Lässt sich die Zeile einer fälligen Einheit nicht lesen, scheitert der Mandant
  (`SPEC-124`); `SPEC-004` j) verlangt für Aufträge mehr. Das trägt
  [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md). — **Ausgang:** bei der Closure.
- Bei andauernder Ursache wartet eine Instanz ohne Höchstzahl. Das entspricht `SPEC-124`; sichtbar wird es über
  `blf.process.step.deferred`, und ein Abbruch beendet sie. — **Ausgang:** bei der Closure.
- Ein Auftrag kann ohne Höchstzahl kreisen, wenn jede Übernahme abbricht und die Rechteprüfung genau bei der folgenden
  Prüfung ausfällt. Eine einzige gelungene Prüfung beendet ihn in `QUARANTINED` (AE-32). Je Runde steigt
  `blf.recalculation.deferred`, und ein Logeintrag nennt dieselbe `job_id`. — **Ausgang:** bei der Closure.
- **Grenze, `TransactionFailed` dauerhaft an einer Einheit:** Der Mandant scheitert nach `SPEC-486` Nr. 1 b). Dafür
  entsteht kein eigener Slice: Am Port gleicht der Fehler einem allgemeinen Ausfall, und wer danach einzelne Einheiten
  beendet, beendet bei einem Ausfall der Datenhaltung alle. Zähler und Logeintrag des Scheiterns nennen Arbeit und
  Mandant. — **Ausgang:** bei der Closure.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-policy`, `blf-engine`, `blf-process`, `blf-model`, einen Fall der Referenzanwendung und eine Seite der
Anwenderdoku.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig sind
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` und `BEO-ALL/weitere-einheit-nach-fadenabbruch`. Die übrigen
Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
