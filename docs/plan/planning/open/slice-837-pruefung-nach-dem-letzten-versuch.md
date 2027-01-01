# Slice slice-837: Prüfung nach dem letzten Versuch

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Der Slice trägt einen Teil von slice-833, und Neuberechnung und
Prozessschritt gehören zum gemeinsamen Stand des Kerns, mit dem die Welle schließt.

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-486` Nr. 5 e) und f) · `SPEC-124` · `SPEC-454` Nr. 3 c) · `SPEC-004` b), h) und j) ·
`SPEC-998` Nr. 4 · `SPEC-428` Nr. 7. Die Sätze liegen auf `main` (§3, „Sätze der Spezifikation“); der Slice ändert sie
nicht.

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

**Ziel:** Eine Ausnahme in der Prüfung nach dem letzten Versuch beendet allein ihre Einheit. Fällt dabei die
Rechteprüfung oder die Pseudonymisierung aus, wartet die Einheit, und ein Entzug wirkt nach dem Ende der Störung.

**Begriffe:** *Geprüfte Ausnahme* ist eine `Exception`, die keine `RuntimeException` ist, in den Zellen vertreten durch
`IOException`. *Abbruch* ist eine `InterruptedException`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Einordnung der Ausnahmen an den Ports, auch beim Laden des Modells —
  [slice-833](slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) baut sie; dieser Slice setzt darauf
  auf.
- Die Einstufung eines SQL-Fehlers an der Lesung —
  [slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
  baut sie im Adapter.
- `lastCode` am Auftrag — [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) führt das Feld
  ein; hier steht allein sein Wert nach dem neuen Ausgang (AE-31).
- Die nicht lesbare Zeile einer fälligen Einheit —
  [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md).
- `java.lang.Error` in der Prüfung — `SPEC-486` Nr. 5 f) ist dafür gebaut.
- ADR und Schema — keine Entscheidung zur Architektur, kein neuer Fehlercode und kein neues Feld.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ausnahme:** Endet die Prüfung nach dem letzten Versuch mit einer Ausnahme, endet allein ihre Einheit wie nach
      einem gescheiterten letzten Versuch, und derselbe Aufruf übernimmt die übrigen fälligen; `advance` nennt den
      Zustand der beendeten Instanz (AE-22, AE-23).
- [ ] **Ausfall:** Endet sie mit einem Ausfall der Rechteprüfung, am Prozessschritt auch der Pseudonymisierung, wartet
      die Einheit, und die abgelaufene Übernahme zählt nicht als Versuch (AE-25 bis AE-32).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), aufgenommen vor der Änderung am Hauptcode.
- [ ] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] §3 führt die Zuordnung je Aufrufstelle und Art der Ausnahme nach `implement-slice` Schritt 18.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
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
| `blf/core/blf-engine/src/main/` (`RecalculationRunner.kt`) | update | allein Übernahme und Abschlussprüfung: Ausgang der Ausnahme; die zwei Policy-Codes der Prüfung nach dem letzten Versuch nehmen die Erhöhung von `attempts` zurück |
| `blf/core/blf-process/src/main/` (`ProcessKernel.kt`, `ProcessClaimPlanner.kt`, `ProcessTransitions.kt`) | update | `ProcessKernel.kt` allein an Übernahme und Abschlussprüfung. Ende der Instanz nach der Prüfung in einer weiteren Transaktion; danach übernimmt derselbe Aufruf erneut, die Gruppe um die beendete verkleinert. Eigener Ausgang der Prüfung für die drei wartenden Codes; er setzt `stepAttempts` auf den Wert vor der Übernahme und entfernt die Lease, was `DeferredClaim` nicht tut |
| `blf/domain/blf-model/src/main/` (`ExpiredLeaseSlot.kt`) | update | eigener Weg für Ausnahmen; das Scheitern der weiteren Transaktion erreicht den Aufrufer |
| `spec/specification.md` | read | Constraint; die Sätze liegen auf `main` |
| Testquellen von `blf-engine`, `blf-process`, `blf-testing` | create, update | AE-22, AE-23, AE-25 bis AE-32, in eigenen Klassen neben den vorhandenen; Ports über die gebundenen Doubles des Testkits |
| `blf/testing/blf-testing/src/test/` (`RecalculationRunnerClaimTest.kt`, „ein fremder Code der letzten Prüfung …“), `blf/core/blf-engine/src/test/` (`RecalculationLoadAuditTest.kt`, „Ausnahme eines anderen Vertrags in der Pruefung der letzten Lease …“), `blf/core/blf-process/src/test/` (`ProcessKernelGrundlageTest.kt`, „eine Ausnahme eines anderen Vertrags in der Leseprobe …“) | update | Erwartung nach `SPEC-486` Nr. 5 f): Auftrag `QUARANTINED` bzw. Instanz `FAILED`, der Aufruf gelingt; es entsteht weiterhin kein Ereignis der Ladeabweisung |
| `RecalculationLoadAuditTest.kt` („abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit …“, „Rest hinter zurueckgestellter letzter Lease …“, „Uebernahme liest an zwei zurueckgestellten letzten Leases vorbei“), `RecalculationDeferralSignalsTest.kt` („die Pruefung einer abgelaufenen letzten Lease zaehlt allein mit ihrer Buchung“) | update | Erwartung nach `SPEC-004` j): `PENDING` mit zurückgegebenem Versuch |
| `RecalculationClaimWindowTest.kt` | update | ein anderer Grund für „unverändert“, etwa ein gescheitertes `update`; das Weiterlesen hinter unveränderten Aufträgen bleibt belegt |
| `docs/user/auftraege-und-warteschlangen.md` | update | Abschnitt „Neuberechnung“, Punkt „Ausnahme“: Abbruch im letzten erlaubten Versuch bei ausgefallener und bei verfügbarer Policy; was hilft, wenn sich beides wiederholt |
| `docs/user/komposition.md` | update | Abschalten beim letzten erlaubten Versuch: Fällt dann die Policy oder der Schlüsselspeicher aus, wartet die Instanz |
| `tools/repo/process-proof/soll.tsv` | update | Sollform des Prozesskerns neu abgeleitet |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Gelesen werden:** `spec/specification.md` (Stellen im Kopf), `RecalculationPreparation.kt`, `TenantRun.kt`,
`ProcessClaimGroup.kt`.

**Sätze der Spezifikation.** Sie liegen auf `main` und sind Constraint des Baus:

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

| Aufrufstelle | Satz | Geprüfte Ausnahme | Abbruch | Fall |
|---|---|---|---|---|
| `RecalculationRunner.expireFailure` mit `finishExpired`, `ProcessClaimPlanner.verifyExpiredLease` mit `finishExpiredLease` | `SPEC-486` Nr. 5 f), `SPEC-004` j), `SPEC-124` | Einheit endet `QUARANTINED` bzw. `FAILED` in einer weiteren Transaktion; ebenso nach `RuntimeException` und jeder `BlfException` ohne eigenen Ausgang; entschieden wird am eingestuften Fehler, nachdem die Ausnahme `unitOfWork.execute` verlassen hat | verlässt den Lauf, Einheit unverändert | AE-22, AE-23 |
| `ProcessClaimPlanner.verifyExpiredLease`: `BlfException` mit `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` oder `PSEUDONYMIZATION_UNAVAILABLE` | `SPEC-124`, `SPEC-454` Nr. 3 c) | entfällt; der Code führt zum Warten ohne gezählten Versuch | siehe vorige Zeile | AE-25 bis AE-30 |

**Zellen:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| AE-22 | drei fällige Einheiten eines Mandanten, die erste mit verbrauchten Versuchen und abgelaufener Lease, daneben ein zweiter Mandant; ihre Prüfung endet bei jedem Aufruf mit 1) `IOException`, 2) `IllegalStateException`, 3) `BlfException(SCHEMA_VALIDATION_FAILED)`; je a) Neuberechnung, b) Prozessschritt, c) `advance` dieser Instanz | die erste im selben Aufruf a) `QUARANTINED`, b) und c) `FAILED`, genau einmal, und sie zählt in der Gruppe; a) und b) die zwei übrigen bearbeitet, kein Mandant gescheitert; c) Antwort `DONE` | je Arbeit und Art: Ausnahme verlässt die Übernahme; die erste bleibt unverändert fällig; die übrigen warten auf den nächsten Aufruf | Unit |
| AE-23 | Gegenfälle derselben Prüfung, je Neuberechnung und Prozessschritt: 1) `TransactionFailed`, 2) `PERSISTENCE_UNAVAILABLE`, 3) Abbruch, 4) vermerkte Ladeabweisung, 5) `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` bei der Neuberechnung, 6) `leaseVersion` vor der weiteren Transaktion geändert, 7) weitere Transaktion scheitert, 8) der Speicher wirft eine `SQLException` a) mit `40P01`, b) bei Verbindungsverlust, 9) `IOException` und `IllegalStateException` beim Laden des Modells der Neuberechnung an zwei solchen Aufträgen, danach behoben | 1), 2) und 7) Mandant gescheitert, Einheit unverändert, der nächste Aufruf prüft erneut; 3) Lauf endet, Einheit unverändert, Zeichen gesetzt; 4) Ausgang wie im Bestand; 5) wie AE-31; 6) nichts geändert, die Einheit zählt in der Gruppe; 8) a) Wiederholung der Übernahme, danach Ausgang wie ohne Störung, b) Mandant gescheitert, Einheit unverändert; 9) beide `PENDING` mit zurückgegebenem Versuch, je eine Zählung mit `POLICY_UNAVAILABLE`, kein `QUARANTINED`, kein Ereignis, spätere fällige bearbeitet; nach der Störung rechnen beide und enden `COMPLETED` | je Art: als gescheiterter letzter Versuch gebucht; 6) ohne Vergleich der `leaseVersion`; 7) Scheitern verschluckt; 8) Entscheidung vor der Einstufung durch die Unit of Work; 9) Ausnahme ohne Code bucht den letzten Versuch, Auftrag bleibt unverändert | Unit; 8) mit einer Unit of Work, die erst nach dem Ende der Arbeit einstuft |
| AE-25 | drei fällige Instanzen, die erste mit verbrauchtem Budget und abgelaufener Lease; ihre Prüfung endet je mit `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` und `PSEUDONYMIZATION_UNAVAILABLE`; Höchstzahl 1 und 8; a) `PROCESS_STEP`, b) `advance` | erste `RUNNING`, `stepAttempts` um eins kleiner, ohne Lease, `stepDeferrals` um eins größer, `nextRunAt` nach Backoff; eine Zählung in `blf.process.step.deferred` und ein Logeintrag mit dem Code; a) die übrigen im selben Aufruf bearbeitet, Mandant nicht gescheitert, b) `WAIT` mit der Wartezeit | je Code: als Scheitern des Mandanten; als `FAILED` | Unit |
| AE-26 | wie AE-25 mit `END_ASSIGNMENT`; die Störung endet vor der nächsten Übernahme | die Zuweisung endet genau einmal, Instanz `COMPLETED` | `stepAttempts` bleibt: Instanz endet `FAILED`, Zuweisung besteht | Unit |
| AE-27 | die Störung hält über drei Übernahmen an; die Auswertung des Schritts endet mit demselben Code | immer `RUNNING`, kein Versuch gezählt, Wartezeit wächst | `stepDeferrals` beginnt bei jeder Übernahme neu | Unit |
| AE-28 | nach AE-25 wird der Mandant gesperrt und wieder aktiviert; die Sperre beginnt im Zeitraum der alten Lease | die nächste Übernahme geht vom zurückgesetzten Wert aus und zieht nichts weiter ab | Lease bleibt stehen: zweiter Abzug | Unit |
| AE-29 | `INVOKE_ACTIVITY`; die Prüfung der Parameter endet mit `PSEUDONYMIZATION_UNAVAILABLE`, danach behoben | Activity erneut mit derselben `commandId` gerufen, ihre Befehle wirken einmal | Instanz endet `FAILED` | Unit |
| AE-30 | Gegenfall: Die Prüfung gelingt oder endet mit `EVALUATION_ERROR` | `FAILED` wie im Bestand | jeder Code wartet | Unit |
| AE-31 | drei fällige Aufträge, der erste mit verbrauchten Versuchen und abgelaufener Lease; seine Prüfung endet mit a) `POLICY_UNAVAILABLE`, b) `POLICY_LIMIT_EXCEEDED`, c) nicht ladbarem Modell mit geschuldetem Ereignis; Höchstzahl 1 und 8 | erster `PENDING`, `attempts` um eins kleiner, ohne Lease, gleiche `leaseVersion`, `nextRunAt` nach Backoff zu `leaseVersion`; eine Zählung in `blf.recalculation.deferred` und ein Logeintrag; Objekt und Vermerke unverändert; `lastCode` ist der Code der Prüfung; c) genau ein Ereignis; der Aufruf übernimmt die zwei übrigen | Auftrag bleibt unverändert; Wartezeit nach `attempts`; `lastCode` fehlt oder nennt den vorigen Code | Unit |
| AE-32 | nach AE-31 a) endet die Störung; 1) die Übernahme läuft durch, und der neue Wert nimmt ein Recht weg; 2) die Übernahme läuft erneut ohne Ausgang ab, und die Prüfung gelingt | 1) Wert genau einmal geschrieben, `COMPLETED`, kein `QUARANTINED`; 2) `QUARANTINED` mit `RECALCULATION_ATTEMPTS_EXHAUSTED` | 1) `attempts` bleibt beim Höchstwert: `QUARANTINED` ohne neuen Wert; 2) Versuch auch nach gelungener Prüfung zurückgegeben | Unit |

AE-23 8) belegt den Kern: Er entscheidet erst am eingestuften Fehler. Dass der Adapter eine `SQLException` an der Lesung
mit der richtigen Art meldet, belegen RF-1 bis RF-4 aus
[slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
auf der Stufe Integration; die Zuordnung am Ende der Arbeit prüft `PostgresUnitOfWorkTest`. AE-24 gehört zu
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md). Die Policy-Codes in AE-25
stellt das Double der Auswertung her; im heutigen Kern erreicht die Prüfung vor allem `PSEUDONYMIZATION_UNAVAILABLE`.

**Beleglage vor dem Bau.** Bis zur Aufnahme nach der DoD ist kein Ablauf gefahren.

| Art | Zellen |
|---|---|
| Fangstelle am Code gelesen: gefangene Typen und Reihenfolge der Zweige | AE-22, AE-23 5) und 9), AE-25, AE-31 |
| Aus den gelesenen Stellen hergeleitet: Zahl der Versuche, Zeitpunkt des nächsten Laufs, Ausgang nach dem Ende der Störung | AE-23 8), AE-26 bis AE-29, AE-32, die Folgen in AE-22 |
| Bestand, voraussichtlich schon grün | AE-23 1), 2), 4), 6) und 7), AE-30 |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 5 f): Ausnahme beendet die Einheit; übrige im selben Aufruf; Zählung in der Gruppe; `advance` | AE-22 |
| `SPEC-486` Nr. 5 f): ausgenommene Fehler, Bedingungen und Scheitern der weiteren Transaktion | AE-23 |
| `SPEC-124` und `SPEC-454` Nr. 3 c): drei Codes warten, die abgelaufene Übernahme zählt nicht | AE-25 bis AE-29; AE-30 |
| `SPEC-124`: Ausnahme beendet allein diese Instanz; jeder andere Fehler ist ein Scheitern des Mandanten | AE-22 b) und c); AE-23 1) und 2); nicht lesbare Zeile: [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) |
| `SPEC-004` j): kein Auftrag hält einen später fälligen auf | AE-22 a), AE-23 9); nicht lesbare Zeile: [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) |
| `SPEC-004` b), h) und j): Ausfall der Rechteprüfung in der Prüfung des letzten Versuchs | AE-31, AE-32, AE-23 5) und 9) |
| `SPEC-004`: `lastCode` nach diesem Ausgang | AE-31 |
| `SPEC-004` j): gelesen und unverändert | Bestand: `RecalculationClaimWindowTest` mit anderem Grund (§3) |
| `SPEC-998` Nr. 4: offene Tilgung bleibt offen | Ausnahme: [slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) und [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) bauen die Tilgung |
| `SPEC-428` Nr. 7: Instanz nach dem Abschalten | AE-25, AE-26 |
| `SPEC-486` Nr. 5 e): zurückgestellte Einheit beim Einzellauf | AE-25, AE-31 |
| DoD Ausnahme / Ausfall | AE-22, AE-23 / AE-25 bis AE-32 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Bau ist noch nicht freigegeben; der Nutzer gibt ihn frei.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-833](slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) liegt in `done/`. Er
  ordnet die Ausnahmen an den Lesestellen ein, auf die AE-23 9) und AE-31 setzen, und mit ihm liegt auch
  [slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
  dort. Erst damit ist ein Konflikt oder Verbindungsverlust schon an der Lesung als `TransactionFailed` zu erkennen;
  vorher nähme die Prüfung ihn als Ausnahme der Einheit und beendete sie.
- [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) liegt in `done/`; er ändert
  `RecalculationRunner.kt` und führt `lastCode` ein, den AE-31 prüft.
- Die Sätze aus §3 liegen gegengelesen auf `main` (erfüllt).
- Das unabhängige Planreview ist bestanden ([Nachschau](../../../reviews/2027-01-01-slice-833-834-835-nachschau.md),
  erfüllt).
- Kein anderer laufender Slice ändert eine der genannten Hauptdateien.

**Bindung nach außen:** Die Folge ist 825, 833, 774, dieser Slice, dann
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md). Auf ihn wartet auch
[slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md). Er liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Der Bau verlangt Hauptcode außerhalb der in §3 genannten Dateien.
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
`blf-engine`, `blf-process`, `blf-model` und zwei Seiten der Anwenderdoku.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`. Die übrigen Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
