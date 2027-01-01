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
`SPEC-041` i) · `SPEC-442` Nr. 3 · `SPEC-486` Nr. 1 b). Der Slice ändert keinen dieser Texte und braucht keinen neuen.

**Verantwortlich:** pt9912, Zweig `slice-833`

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
dann `POLICY_UNAVAILABLE`, und ein Auftrag, ein Schritt und ein Ereignis buchen ihren Ausgang im selben Lauf.

**Begriffe:** *Geprüfte Ausnahme* ist eine `Exception`, die keine `RuntimeException` ist, in den Zellen vertreten durch
`IOException`. *Auswertungscode* ist `EVALUATION_ERROR` oder `EVALUATION_BUDGET_EXCEEDED`. *Abbruch* ist eine
`InterruptedException`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Einstufung eines SQL-Fehlers an der Lesung —
  [slice-825](../done/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
  hat sie im Adapter gebaut. `TransactionFailed` behält hier an jeder Stelle seinen bisherigen Weg (§3).
- Der Ausgang der Prüfung nach dem letzten Versuch —
  [slice-837](../open/slice-837-pruefung-nach-dem-letzten-versuch.md) baut
  ihn nach diesem Slice; er ist allein lieferbar und trägt die neuen Sätze der Spezifikation.
- `lastCode` am Auftrag — [slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md).
- Übernahme der Freigeberschlüssel und der Betreiberbindungen, Schleifen der Worker, Start der Komposition —
  [slice-835](../open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md).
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
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard.kt`) | update | `open` und `check` |
| `blf/core/blf-engine/src/main/` (`RuleGraphCalculationPreview.kt`, `ProtectedEquality.kt`) | update | Lesesicht der Vorschau hinter einer Hülle, die Ausfälle einordnet; Formen eines Vergleichs |
| `blf/core/blf-engine/src/main/` (`RecalculationRunner.kt`, `RecalculationPreparation.kt`, `EventProcessing.kt`, `BrokerMessageIntake.kt`, `RuleActivationWork.kt`) | update | Ausgang je Auftrag, Ereignis und Nachricht; Laden des Modells an den drei Lesestellen von `rights.current` (`prepare`, `checkReloads`, `current`); Meldung eines nicht erfassten Ereignisses |
| `blf/core/blf-process/src/main/` (`ProcessKernel.kt`, `ProcessDispatch.kt`, `ProcessClaimBooking.kt`) | update | Ausgang je Schritt und je Aufruf des Adapters; Meldung wie oben |
| `spec/specification.md` | read | Constraint |
| Testquellen von `blf-policy`, `blf-engine`, `blf-process`, `blf-testing` | create, update | AE-1 bis AE-14, in eigenen Klassen neben den vorhandenen; Ports über die gebundenen Doubles des Testkits |
| `tools/repo/process-proof/soll.tsv` | update | Sollform des Prozesskerns und des Wächters neu abgeleitet |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Gelesen werden:** `spec/specification.md` (Stellen im Kopf), `RelationExpressionReads.kt`, `TenantRun.kt`;
dazu aus slice-825 `GuardReadFailureTest` (`blf-policy`), `UnreadPathFailureTest` und `ProcessCommandReadFailureTest`
(`blf-engine`) sowie `RightsReadFailureTest` (`blf-testing`). Sie belegen den Weg von `TransactionFailed` und bleiben
grün; AE-2 ergänzt beim Wächter, was dort fehlt.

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
| `RecalculationPreparation`: `rights.current` in `prepare`, `checkReloads` und `current` | `SPEC-004` d) und j) | `BlfException(POLICY_UNAVAILABLE)`, ebenso nach jeder `RuntimeException` ohne Einordnung | ebenso, Unterbrechungszeichen gesetzt; der Ablauf prüft es vor dem Buchen | AE-7 d); `checkReloads` in der Prüfung nach dem letzten Versuch: AE-23 9) in [slice-837](../open/slice-837-pruefung-nach-dem-letzten-versuch.md) |
| `ProcessDispatch.invoke`: `wake`, `cancel` | `SPEC-454` Nr. 4 | Aufruf bleibt offen mit Backoff | verlässt den Lauf, nichts gebucht | AE-11, AE-14 |
| `BrokerMessageIntake`: Empfang im Kern, Verbraucher | `SPEC-429` Nr. 6, `SPEC-492` Nr. 3 d) und e) | `RETRY`; übrige Verbraucher erhalten die Nachricht | `RETRY`, Unterbrechungszeichen gesetzt | AE-12 |
| Prüfung auf Vorteile innerhalb eines Auftrags oder Schritts | `SPEC-486` Nr. 1 b) | siehe `processJob` und `step` | Der Wächter antwortet `POLICY_UNAVAILABLE` mit gesetztem Zeichen; der Ablauf prüft das Zeichen vor dem Buchen und verlässt den Lauf, nichts gebucht | AE-3, AE-14 |
| Buchen eines Ausgangs und Erfassen einer Ladeabweisung (`fail`, `finishStepFailure`, `recordClaimRejection`, `auditRejection` in `EventProcessing` und `RuleActivationWork`, `ProcessClaimBooking.append`) | `SPEC-041` i), `SPEC-442` Nr. 3 | wie der Ausfall der Datenhaltung: nichts geändert, Meldung ohne Inhalt | verlässt den Lauf | AE-13 |

**Zwischenstand bis [slice-837](../open/slice-837-pruefung-nach-dem-letzten-versuch.md):** `checkReloads` meldet eine
Ausnahme
beim Laden des Modells als `POLICY_UNAVAILABLE`, und der Auftrag bleibt wie heute bei diesem Code unverändert fällig.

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

**Beleglage vor dem Bau.** Bis zur Aufnahme nach der DoD ist kein Ablauf gefahren.

| Art | Zellen |
|---|---|
| Fangstelle am Code gelesen: gefangene Typen und Reihenfolge der Zweige | AE-1, AE-3, AE-4, AE-6, AE-7 a) und b), AE-9 b), AE-10 bis AE-13 |
| Aus den gelesenen Stellen hergeleitet: Zahl der Versuche, Zeitpunkt des nächsten Laufs, Ausgang nach dem Ende der Störung | AE-7 c) und d), AE-8, AE-9 a), AE-14, die Folgen in AE-10, AE-11 und AE-13 |
| Bestand, voraussichtlich schon grün | AE-2, AE-5, Gegenfälle in AE-6 |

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
| `SPEC-486` Nr. 1 b): Abbruch des Fadens verlässt den Lauf | AE-14; Scheitern eines Mandanten: Bestand in `TenantRun`; Faden und Wartezeit: [slice-835](../open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) |
| DoD Prüfung auf Vorteile / Abläufe | AE-1 bis AE-6 / AE-7 bis AE-14 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) liegt in `done/` (erfüllt); er
  ändert `RecalculationRunner.kt`, `ProcessKernel.kt` und die Auswertung der Engine.
- [slice-825](../done/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)
  liegt in `done/` (erfüllt). Ein Konflikt oder Verbindungsverlust ist damit schon an der Lesung `TransactionFailed`
  und keine Ausnahme des Ports im Sinn der Zuordnung.
- Das unabhängige Planreview ist bestanden ([Nachschau](../../../reviews/2027-01-01-slice-833-834-835-nachschau.md),
  erfüllt).
- Kein anderer laufender Slice ändert eine der genannten Hauptdateien.

**Platz:** der zweite Platz von `wave-004-kern`, sobald er frei ist, neben der Folge
[slice-842](../in-progress/slice-842-eingang-je-testklasse-aufzeichnen.md),
[slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md),
[slice-841](../open/slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md).
Keiner von ihnen ändert eine Hauptdatei aus §3; gemeinsam sind `harness/README.md`, Matrix und Stempel. Wer
später nach `main` geht, übernimmt `main` und fährt, was danach ohne gültigen Stempel ist. Während der Messläufe jener
Slices fährt dieser keinen schweren Lauf.

**Bindung nach außen:** Die Folge ist 825, dieser Slice,
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md), danach
[slice-837](../open/slice-837-pruefung-nach-dem-letzten-versuch.md) und
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md). 774 und 837 ändern
ebenfalls `RecalculationRunner.kt`. Nach diesem Slice folgt auch
[slice-835](../open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md); er setzt ihn
fachlich nicht
voraus und teilt keine Hauptdatei, gemeinsam sind `soll.tsv`, Matrix und Stempel. Dieser Slice liegt vor dem ersten
Release in `done/` ([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Der Bau verlangt Hauptcode außerhalb der in §3 genannten Dateien, oder der Diff ist nicht
  mehr in einem Review lesbar. Geteilt wird nach den beiden Liefer-Punkten.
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
`blf-policy`, `blf-engine` und `blf-process`.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig sind
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` und `BEO-ALL/weitere-einheit-nach-fadenabbruch`. Die übrigen
Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
