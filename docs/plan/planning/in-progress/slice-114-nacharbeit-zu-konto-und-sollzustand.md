# Slice slice-114: Nacharbeit zu Konto und Sollzustand der Provisionierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).
Herkunft: Review und Verifikation von
[slice-060](../done/slice-060-konto-und-sollzustand-der-provisionierung.md).

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 · `SPEC-365` Nr. 3 · `SPEC-138` Nr. 5 · `SPEC-451` Nr. 6 ·
`SPEC-450` Nr. 2 — alle gelesen, nicht geändert; Grenze der Bedrohung (Punkt 2): `ARC-095` und `ARC-049`.

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-114.

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Befunde aus dem [Review](../../../reviews/2026-12-02-slice-060.md) und der
[Verifikation](../../../reviews/2026-12-02-slice-060-verifikation.md) von `slice-060`, die die Closure als „ohne
Träger“ oder „nur Wellenzeile“ führt, bekommen einen Träger mit Kennung: je ein Fall, der unter einer Mutation rot wird,
oder eine benannte Grenze mit ihrem Verhalten. Es sind drei Gruppen.

1. **Fehlerwege im Schreiben von Konto und Zuweisung** — F-8: Die Bedingung `readable &&` in
   `OrderStateMachine.mismatch` hält kein Fall (Mutation N-10 grün). F-11: Eine andere Ausnahme als `TransactionFailed`
   beim Schreiben des Kontos verlässt `process` und `runDue`; der Auftrag bleibt `IN_PROGRESS` und läuft nach der Lease
   erneut, bei `outcomeUnknown` zählt keine lesende Wiederholung, und ein dauerhafter Fehler endet nie in der
   Quarantäne; `ProvisioningWorker` fängt seit `slice-048` jede `RuntimeException` je Mandant (`lastFailure`); die
   Ausnahme verlässt `runDue` des Mandanten, aber nicht mehr den Worker. F-12: `recordCreation` prüft nur `lost`, nicht
   die Lease; ein überholter Lauf kann ein Kennzeichen speichern, sein `beforeWrite` scheitert danach am
   Compare-and-Set. F-15: `permissions`, das kein JSON-Array aus Texten ist, und mehr als `MAX_ASSIGNMENTS` Zuweisungen
   brechen `changed` mit einer Ausnahme in der Transaktion der Zuweisung — fail-closed, die Form wird beim Schreiben
   der Rolle nicht geprüft. N-4: `Revocations.pending` zählt eine Differenz der Art `ATTRIBUTE` nicht, `outstanding`
   zählt sie; heute wirkt das nicht, weil `TargetObject` keine Attribute führt. Der Slice führt beide Zähler auf ein Maß
   oder benennt die Grenze im KDoc.
2. **Bedrohung F-14 (Ausgang „offen“, hier zum Träger gemacht).** Bedrohung, im Wortlaut: *Ein `account`-Objekt mit
   einer fremden `external_id` — geschrieben von einem Weg, der `account` schreiben darf — würde der Auftrag als
   verwaltet führen (Fund über `EXTERNAL_ID`, ohne Kennzeichen); er läse, deaktivierte oder entzöge dann ein Konto, das
   dem System nicht gehört.* Die Grenze ist die Stelle, an der der Auftrag Objekte der Typen `account` und `account_of`
   als Vertrauensanker liest (`ARC-095` Eigentumsnachweis, `ARC-049` Provisionierungs-Port). Heute ist sie nicht
   erreichbar: Die Referenzanwendung gibt allein `identity` frei (`GRANTS`), und `MANAGED_TYPE_WRITE_REJECTED`
   (`SPEC-253` Nr. 10 d)) ist nirgends gebaut. Eigenschaft, die gelten soll
   ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k), Eigentumsnachweis): Verwaltet ist, was das
   System angelegt hat und nachweist.
3. **Zweite Realm-Instanz und Cursor** — Der Test-Realm deklariert `openiam_owner`; F-2 (Kennzeichen nach der Anlage)
   hält allein ein Fall gegen das Doppel, ein Realm ohne das Attribut ist gegen Keycloak nicht gefahren. Dazu
   `RelationStore.bySource` ohne den Cursor `after?`, den die Signatur der Spezifikation führt (V-6; `byTarget` ist im
   selben Zustand).

**Produktcode ändert dieser Slice nur dort, wo ein Fall rot zeigt, dass die Zusage nicht gilt.** Der Regelfall sind
Tests und, wo der Fall eine Grenze beschreibt, ein benannter Satz in §3 mit dem Verhalten. Eine Korrektur ist dann
klein (eine Prüfung, ein Fangen, ein Parameter); wächst sie darüber, geht der Punkt als eigener Slice nach `open/`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **`MANAGED_TYPE_WRITE_REJECTED` bauen und die Schreibrechte auf `account`** — das ist die Mindestmaßnahme der
  Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) (Schreibschutz verwalteter Typen); der Slice zeigt per
  Fall, was heute den Schutz hält, und baut den Schutz nicht vor.
- **F-3, F-4, V-1 bis V-5 von `slice-060`** — behoben oder in CO-008 (R-36 bis R-42, R-6b) geführt; kein Befund dieses
  Slice.
- **`TargetObject.matchValue` nullbar und `subjectPersonIds` ohne Person** — Träger
  [slice-108](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) (R-42); Spezifikation, nicht Code.
- **Festlegung des Architect (2026-12-02):** `after?` führt der Bau, wie die Signatur der Spezifikation es verlangt (der
  Code folgt der Spezifikation, nicht umgekehrt). Ein nicht lesbarer Istzustand im Fenster ist eine lesende Wiederholung
  nach `SPEC-210` (der Auftrag bleibt offen), keine eigene Regel.
- **Lesen aller Entzüge vor dem Ende des Auftrags** (R-41) — Träger
  [slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md);
  **`Retry-After`** — Träger
  [slice-106](../done/slice-106-retryafter-der-zielantwort-wird-gelesen.md).
- **Migration und `lockShared`** — `wave-003-persistenz` bzw. `wave-006-adapter` (F-13, R-6b).

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Fälle und Grenzen zu Fehlerwegen (F-8, F-11, F-12, F-15):** F-8: Ein Fall hält, was ein nicht lesbarer
      Istzustand im Sichtbarkeitsfenster tut (er zählt als lesende Wiederholung; der Fall wird unter N-10 rot). F-11:
      Ein Fall mit einer anderen Ausnahme als `TransactionFailed` beim Schreiben des Kontos hält, was mit dem Auftrag
      geschieht; zeigt er, dass `outcomeUnknown` ohne Zählung dauerhaft läuft, fängt der Lauf die Ausnahme und zählt
      oder quarantänisiert — sonst steht die Grenze mit ihrem Verhalten in der KDoc der Stelle. F-12: Ein
      Fall mit überholtem Lauf zwischen `recordCreation` und Senden hält, dass höchstens ein Nachweis ohne Objekt
      entsteht und kein fremdes Objekt verwaltet wird; prüft `recordCreation` die Lease nicht, gilt der Fall als
      Beleg der Grenze. F-15: Je ein Fall zu einem `permissions`-Text ohne JSON-Array und zu mehr als `MAX_ASSIGNMENTS`
      Zuweisungen hält, dass die Zuweisung scheitert und nichts abgeschnitten wird. Je Fall eine Mutation, rot, mit
      Stand und Commit auf dem Hauptzweig.
- [ ] **(2) Bedrohung F-14:** Ein Fall gegen die Positivliste hält: Ein `account` mit fremder `external_id`, das kein
      Weg des Systems schrieb, wird nicht als verwaltet geführt — oder, wo der Fall rot zeigt, dass es das wird, die
      kleinste Minderung (der Fund über `EXTERNAL_ID` zählt nur mit `account_of` zu einer Identität des Mandanten und
      dem Kennzeichen des Paars). Gilt die Eigenschaft heute nur, weil kein Weg `account` schreibt, steht das als
      benannte Grenze mit dem Auflösungs-Trigger „`MANAGED_TYPE_WRITE_REJECTED` ist gebaut“ in §6 und im Fall.
      Mutation: der Fund über `EXTERNAL_ID` ohne diese Prüfung, rot.
- [ ] **(3) Zweite Realm-Instanz und `bySource`:** Ein Fall gegen Keycloak mit einem Realm ohne `openiam_owner`
      (Test-Realm als zweite Instanz, `make durchstich-keycloak`): Das Lesen nach der Anlage zeigt das Kennzeichen
      nicht, der Auftrag endet `QUARANTINED` mit `TARGET_DEFINITION_MISSING` (`SPEC-365` Nr. 3 c)); Mutation: die
      Prüfung entfällt, rot. `RelationStore.bySource` führt `after?`; ein Fall hält das Blättern (Port, Doppel,
      PostgreSQL) unter einer Mutation, die den Cursor ignoriert.
- [ ] Pro Punkt gilt: Produktcode ändert sich nur, wo ein Fall rot zeigte, dass die Zusage nicht gilt; der Slice-Plan
      nennt in §3 je geänderter Datei den roten Fall.
- [ ] `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Stand des Plans: vor dem ersten Diff; je Zeile der rote Fall, der die Änderung am Produktcode verlangt. Eine Zeile ohne
roten Fall ändert keinen Produktcode (Test, Kommentar oder Grenze).

| Datei / Komponente | Änderungs-Art | Begründung und roter Fall |
|---|---|---|
| `OrderStateMachine.kt` (`mismatch`) | update | F-8: SPEC-210 nennt den nicht lesbaren Istzustand als lesende Wiederholung; `mismatch(readable = false)` zählt sie nicht. Fall `ein nicht lesbarer Istzustand im Sichtbarkeitsfenster …` (`readRetries` + 1, Frist aus `retryAfter`, Erschöpfung nach `MAX_READ_RETRIES`) |
| `OrderProcessor.kt` (Konstruktor `log`) | update | Das Log ist beobachtbar (Fälle zu `VERIFIED`, R-3 rot) |
| `OrderProcessor.kt` (`store`) | update | F-11: Eine andere Ausnahme als `TransactionFailed` beim Schreiben des Kontos verlässt `runDue`; der Auftrag bleibt `IN_PROGRESS` ohne Zählung. Fall `ein dauerhafter Fehler beim Schreiben des Kontos endet in der Quarantäne`: Fangen, Lesefehler `RETRYABLE` über `readFailed` (zählt, quarantänisiert nach `MAX_READ_RETRIES`) |
| `Accounts.kt` (KDoc), `KontoEigentumTest` | update, Kommentar und Fall | Der Zweig `existing != null` von `verified` bleibt wie er war; der Fall `Grenze bis zum Eigentumsnachweis bei vorhandenem account …` hält ihn (R-4, R-4b rot, sobald der Zweig `everManaged` oder `account_of` setzt) |
| `Accounts.kt` (`externalId`) | update | F-14: Ein `account` ohne verwaltetes Paar (`everManaged`) führt den Auftrag auf ein fremdes Objekt. Fall `ein account ohne verwaltetes Paar …` (rot vor der Prüfung) |
| `Accounts.kt`, `OrderProcessor.kt` (KDoc von `recordCreation`) | update, Kommentar | F-12: benannte Grenze; der Fall hält sie, kein roter Fall |
| `DesiredStateRecorder.kt` (KDoc von `entitlements`, `permissions`) | update, Kommentar | F-15: fail-closed, Grenze benannt; die Fälle halten sie, kein roter Fall |
| `Revocations.kt` (KDoc von `pending`) | update, Kommentar | N-4: `pending` und `outstanding` führen nicht auf ein Maß, weil `pending` das Entfernen eines Werts aus einem Feld nicht zählt und ein Gleichziehen den Auftrag nach `apply` ohne Wirkung in die Wiederholung schickt; Grenze mit Fall |
| `open-iam-provisioning/src/test/…` (`FehlerwegeKontoTest`, `KontoEigentumTest`, `OrderStateMachineTest`, `RevocationsTest`, `KontoTest`, `Doubles`) | neu/update | Fälle F-8, F-11, F-12, F-14, F-15, N-4 |
| `blf/ports/blf-api/…/Persistence.kt`, `PostgresStores.kt`, `RecordIdentityDirectory.kt`, Doppel (`Doubles.kt`, `RecordIdentityDirectoryTest`) | update | Punkt 3: `bySource` führt `after?`; Fälle am Doppel und am PostgreSQL (`ProvisionierungsspeicherTest`); der Port ist eine Deklaration, seinen Vertrag halten die beiden Fälle |
| `referenzanwendung/keycloak/realm-openiam-ohne-kennzeichen.json`, `compose-keycloak.yaml`, `KeycloakDurchstichTest` | neu/update | Punkt 3: zweiter Realm der Instanz ohne `openiam_owner`; Fall gegen Keycloak |
| `harness/README.md` §Sensors | update | Zeile von `make durchstich-keycloak` nennt den neuen Fall (`AGENTS.md` §4) |
| `docs/reviews/<datum>-slice-114-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Test: Der engste Sensor ist je Punkt die Testklasse der Stelle; dann `make gates` und die drei Durchstiche.

**Benannt statt gebaut:** der Schreibschutz verwalteter Typen (`MANAGED_TYPE_WRITE_REJECTED`) und der Fund über
`EXTERNAL_ID` nur mit `account_of` und Kennzeichen — Träger ist die Zeile `wave-005-iam` der
[Roadmap](../in-progress/roadmap.md), Trigger „ein Weg kann `account` schreiben“; die Prüfung der Form von
`permissions` beim Schreiben der Rolle gehört in dieselbe Welle; `RelationStore.byTarget` führt `after?` nicht
(Signatur der Spezifikation; Trigger „ein Aufrufer von `byTarget` braucht mehr als eine Seite“, Träger die Zeile
`wave-003-persistenz` der [Roadmap](../in-progress/roadmap.md)).

### Stand nach dem Bau — Verhalten, das die Fälle halten

Jeder Satz nennt, was der Fall hält; die Mutation dazu steht in der Tabelle darunter.

- **Nicht lesbarer Istzustand (F-8).** `OrderStateMachine.mismatch(readable = false)` zählt eine lesende Wiederholung
  (`readRetries` + 1), im Sichtbarkeitsfenster wie außerhalb; der Auftrag bleibt `RECONCILING` mit unbekanntem
  Ausgang, wartet `wait(attempts, Retry-After)` und endet nach `MAX_READ_RETRIES` mit `RETRIES_EXHAUSTED`. Das Lesen
  im Fenster ohne Fehler (`readable = true`) bleibt `visibilityWait` und zählt nicht.
- **Konto nicht schreibbar (F-11).** Eine andere Ausnahme als `TransactionFailed` beim Schreiben von `VERIFIED` fängt
  `store`, schreibt `readFailed(RETRYABLE)` (zählt, Backoff) und meldet sie im Log; nach `MAX_READ_RETRIES` ist der
  Auftrag `QUARANTINED` mit `RETRIES_EXHAUSTED`, ein einmaliger Fehler heilt beim nächsten Lauf ohne zweites Schreiben
  im Ziel. Ein `TransactionFailed` an dieser Stelle bleibt verlorene Lease: Der Auftrag bleibt `IN_PROGRESS` bzw.
  `RECONCILING`, die abgelaufene Lease holt ihn zurück, und bei unbekanntem Ausgang zählt keine lesende Wiederholung —
  Grenze, vom Fall `Grenze - ein TransactionFailed …` gehalten. Jede `RuntimeException` beim Schreiben von `VERIFIED`
  zählt (Fälle `IllegalArgumentException`, `ClassCastException`), das Log (`ERROR`, Auftrag, Mandant, Ausnahme) hält
  ein Fall. Eine Ausnahme beim Schreiben eines anderen Übergangs verlässt `runDue` (Fall).
- **Überholter Lauf (F-12).** `recordCreation` prüft die Lease nicht (Grenze, KDoc). Der Fall hält: ein überholter
  Lauf speichert höchstens einen Nachweis, sendet nichts (`writes` 0), der nächste Lauf legt das Objekt mit diesem
  Nachweis an (ein Nachweis, ein Objekt), und ein fremdes Objekt mit gleichem Abgleichsmerkmal endet
  `SCOPE_VIOLATION`.
- **`account` mit fremder `external_id` (F-14).** Ein `account` ohne verwaltetes Paar führte den Auftrag auf das
  fremde Objekt (Fall rot); `Accounts.externalId` liefert eine Kennung nur bei einem Paar mit `everManaged`. Der Zweig
  `existing != null` von `Accounts.verified` überschreibt `external_id` mit der Kennung des eigenen Zielobjekts und
  setzt weder `everManaged` noch `account_of`: Ein vorhandenes `account` macht der Auftrag nicht zum verwalteten.
  **Benannte Grenzen (Auflösungs-Trigger: ein Weg kann `account` schreiben; Träger die Zeile `wave-005-iam` der
  Roadmap, „Eigentumsnachweis bei vorhandenem account“):** (a) Nach einer Änderung des Abgleichsmerkmals legt der
  Auftrag bei einem vorhandenen `account` ein zweites Zielobjekt an, das erste bleibt aktiv und verwaist (Fall `Grenze
  bis zum Eigentumsnachweis bei vorhandenem account …`). (b) Ein geänderter `external_id` eines `account` bei einem
  verwalteten Paar wird befolgt; ein Fund über `EXTERNAL_ID` gilt als verwaltet, ohne Kennzeichen (Fall `Grenze bis
  MANAGED_TYPE_WRITE_REJECTED …`). Gebaut ist die Prüfung auf `everManaged`; `account_of` plus Kennzeichen (die
  kleinste Minderung, die DoD Punkt 2 nennt) bleibt Träger `wave-005-iam`. Kein Weg der Referenzanwendung schreibt
  `account`; die Festlegung des Eigentumsnachweises bei vorhandenem `account` in der Spezifikation kommt mit der
  Welle.
- **`permissions` und `MAX_ASSIGNMENTS` (F-15).** Ein Text ohne JSON-Array aus Texten (`kein json`, `{}`, `null`,
  `[1]`, ein Array mit einem Nicht-Text neben einem Text) bricht die Meldung mit einer Ausnahme; die Zuweisung der
  Meldung bleibt nicht stehen, kein Auftrag entsteht, nichts wird abgeschnitten. **Ab** `MAX_ASSIGNMENTS` (1000)
  Zuweisungen einer Identität scheitert sie (`check(roles.size < MAX_ASSIGNMENTS)`); 999 gelingen. Beides gilt auch
  für den Entzug: Ist `permissions` einer anderen zugewiesenen Rolle defekt, scheitert der Entzug, beide Zuweisungen
  bleiben, kein Auftrag entsteht; mit 1001 Zuweisungen scheitert der Entzug einer einzelnen. Die Spezifikation sagt
  dazu nichts (Lücke für den Architect: Verhalten des Entzugs bei defekter anderer Rolle und eine Obergrenze der
  Zuweisungen); die Fälle halten das heutige Verhalten.
- **N-4.** `Revocations.pending` und `outstanding` bleiben zwei Maße: `pending` zählt das Entfernen eines Werts aus
  einem Feld nicht, weil `apply` mit der Vorgabe der Entzüge, die keine Felder trägt, ihn nicht sendet. Der Fall hält
  die Grenze (`pending` falsch, kein `apply`, `PRIVILEGE_EXCEEDED`); das KDoc von `pending` nennt sie.
- **`bySource`.** `after` ist die letzte `relationId` der vorigen Seite; die Seite liefert allein größere
  `relationId`, aufsteigend, ohne `after` vom Anfang. Die Ordnung der Kennung ist die vorzeichenlose Bytefolge der 16
  Bytes (Spezifikation, Ordnung der Relationsabfragen): Doppel und PostgreSQL halten sie mit gesetztem höchsten Bit.
  Der Port ist eine Deklaration: seinen Vertrag halten die Fälle am Doppel (`RelationStoreBlaetternTest`) und gegen
  PostgreSQL (`ProvisionierungsspeicherTest`). `byTarget` bleibt ohne Cursor (Grenze im KDoc des Ports mit Trigger und
  Träger).
- **Zweiter Realm.** `realm-openiam-ohne-kennzeichen.json` wird von derselben Keycloak-Instanz importiert (andere
  Kennungen `5e1f0002-…`, User Profile ohne `openiam_owner`); der Fall liest nach der Anlage kein Kennzeichen, der
  Auftrag endet `QUARANTINED` mit `TARGET_DEFINITION_MISSING`, kein Konto entsteht, der erste Realm bleibt unberührt.

Die Commits `f2e3e43`, `489bfc6`, `743a9dd` und `92598f0` hatte kein Reviewer; die Verifikation hat sie gelesen und
gefahren, ein Review gab es nicht.

### Mutationen — gesehen in einer Wegwerfkopie des committeten Stands

Jede Mutation einzeln, danach `git checkout -- .`. Stand der Kopie: M1 bis M17 auf `c284ac5`, M18 bis M22 auf
`81abc89` (beide auf dem Hauptzweig; dazwischen ändert sich allein `RelationStoreBlaetternTest.kt`), R-1 bis R-32
auf `f2e3e43`, R-4 und R-4b auf `743a9dd`, N9, N10 und N17 auf dem Commit „Fälle zur Ordnung der Kennung in beiden
Doppeln …“; alle liegen auf dem Hauptzweig. Spalte „rot“: Zahl der roten Fälle zum Stand des Laufs; zuletzt zählt
die Provisionierung 191 Fälle, die Identitätsverwaltung 7, der Durchstich 35 und der Lauf gegen Keycloak 13. Die
Zahlen der Zeilen M5, M11, M13, M14, M16 und M18 stehen auf dem Stand nach dem Nachtrag zu den Befunden des Reviews.

| Nr. | Mutation | rot | Fälle |
|---|---|---|---|
| M1 (N-10) | `mismatch` ohne `readable &&` | 2 | die beiden Fälle zu F-8 |
| M2 | Grenze der lesenden Wiederholungen `>` → `>=` | 1 | Grenze `MAX_READ_RETRIES` |
| M3 | der nicht lesbare Istzustand zählt nicht | 3 | beide Fälle zu F-8, Grenze |
| M4 | der nicht lesbare Istzustand ignoriert `Retry-After` | 4 | zwei bestehende, zwei zu F-8 |
| M5 | `store` fängt die Ausnahme nicht | 5 | vier zu F-11 und Log, der geänderte `KontoTest` |
| M6 | die Ausnahme wird gefangen, aber nicht gezählt | 3 | wie M5 |
| M7 | ein `TransactionFailed` zählt wie die andere Ausnahme | 1 | Grenze `TransactionFailed` |
| M8 | `beforeWrite` sendet trotz verlorener Lease | 3 | ein bestehender, zwei zu F-12 |
| M9 | `recordCreation` speichert nichts | 3 | zwei bestehende, einer zu F-12 |
| M10 | `managed`: jeder Nachweis des Paars genügt | 2 | ein bestehender, einer zu F-12 |
| M11 | Fund über `EXTERNAL_ID` ohne die Prüfung des Paars | 3 | die Fälle zu F-14 |
| M12 | die Prüfung des Paars umgekehrt | 82 | verwaltete Konten gehen nicht mehr durch |
| M13 | `check` `<` → `<=` | 2 | ab `MAX_ASSIGNMENTS`, Meldung und Entzug |
| M14 | `check` entfällt | 2 | ab `MAX_ASSIGNMENTS`, Meldung und Entzug |
| M15 | `check` `< MAX - 1` | 1 | unterhalb `MAX_ASSIGNMENTS` |
| M16 | `permissions` tolerant, schneidet ab | 2 | Text ohne JSON-Array, Entzug |
| M17 | `pending` zählt `ATTRIBUTE` | 2 | Grenze in `RevocationsTest` und im Lauf |
| M18 | Doppel ignoriert `after` | 4 | `RelationStoreBlaetternTest` |
| M18b | Doppel nimmt den Cursor mit (`>=`) | 3 | `RelationStoreBlaetternTest` |
| M19 | PostgreSQL ignoriert `after` | 1 | `bySource blättert mit after …` |
| M20 | PostgreSQL nimmt den Cursor mit (`>=`) | 1 | `bySource blättert mit after …` |
| M21 | die Prüfung des fehlenden Kennzeichens entfällt | 1 | Fall zum zweiten Realm |
| M22 | der zweite Realm deklariert `openiam_owner` | 1 | Fall zum zweiten Realm |
| R-4 | der Zweig `existing != null` setzt `everManaged` | 1 | Grenze bei vorhandenem `account` |
| R-4b | der Zweig `existing != null` legt `account_of` an | 1 | Grenze bei vorhandenem `account` |
| R-1 | `store` verschluckt Ausnahmen anderer Übergänge | 1 | Ausnahme eines anderen Übergangs |
| R-21 | `store` fängt nur `IllegalStateException` | 2 | `IllegalArgumentException`, `ClassCastException` |
| R-3 | Log in `verifiedNotWritten` entfällt | 2 | beide Fälle zum Log |
| R-3b | Log ohne die Ausnahme | 2 | beide Fälle zum Log |
| R-25 | `unreadable`: `leaseUntil` bleibt gesetzt | 1 | Fall zur lesenden Wiederholung |
| R-26 | `unreadable`: `version` ohne Zunahme | 1 | Fall zur lesenden Wiederholung |
| R-30 | Doppel ordnet vorzeichenbehaftet (`UUID.compareTo`) | 1 | Fall mit gesetztem höchsten Bit |
| R-32 | PostgreSQL ordnet absteigend | 2 | beide `bySource`-Fälle |
| N9 | Doppel `byTarget` nach `UUID.compareTo` | 1 | `byTarget` mit gesetztem höchsten Bit |
| N10 | Doppel in `RecordIdentityDirectoryTest` vorzeichenbehaftet | 1 | `identity_responsible` mit gesetztem höchsten Bit |
| N17 | `stored &&` in `OrderProcessor.store` entfällt | 1 | Lauf ohne Lease schreibt kein Konto |

Eine Mutation am Port gibt es nicht: `bySource` ist eine Deklaration, ein Weglassen von `after` bricht die Übersetzung
aller Umsetzungen.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-060` liegt in `done/` (erfüllt) und kein anderer Slice in `in-progress/`
ändert `OrderProcessor.kt`.
[slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md) und
[slice-106](../done/slice-106-retryafter-der-zielantwort-wird-gelesen.md) ändern ihn: Start nach deren Closure
oder nach Ansage des Menschen. Alle Punkte sind festgelegt.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Eine Korrektur zu F-11 oder F-14 wächst über eine Prüfung oder ein Fangen hinaus
  (etwa ein neuer Zustand des Auftrags) — der Punkt geht als eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Ein Fall zeigt, dass die Spezifikation das Verhalten nicht trägt (F-8) oder ein
  Lastenheft-Satz berührt ist — Spec-Lücke zuerst, Change Request beim Menschen.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Fall pinnt Verhalten, das die Spezifikation nicht festlegt (F-8, F-11) — **Ausgang:** bei Closure; legt der
  Architect anders fest, folgt der Fall der Festlegung, nicht umgekehrt.
- Die Bedrohung F-14 bleibt nach den Fällen mit zwei benannten Grenzen stehen: (a) Nach einer Änderung des
  Abgleichsmerkmals legt der Auftrag bei einem vorhandenen `account` ein zweites Zielobjekt an, das erste bleibt
  aktiv und verwaist; (b) ein geänderter `external_id` eines `account` bei einem verwalteten Paar wird befolgt, und
  ein Fund über `EXTERNAL_ID` gilt als verwaltet, ohne Kennzeichen. Beide gelten, weil kein Weg `account` schreibt —
  **Ausgang:** bei Closure; dann weiter offen mit Trigger „ein Weg kann `account` schreiben“ und Träger die Zeile
  `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) („Eigentumsnachweis bei einem vorhandenen `account`“); die
  Spezifikation legt ihn mit der Welle fest. Ob das Bedrohungsregister
  ([MR-004](../../../../harness/conventions/MR-004-bedrohungsregister.md)) sie unter einer vorhandenen Kennung führt
  (Kontoübernahme), liest der Plan bei Start nach.
- Ein Betreiber meldet einen blockierten Entzug: `permissions` einer anderen zugewiesenen Rolle ist defekt oder die
  Identität trägt ab `MAX_ASSIGNMENTS` Zuweisungen, und der Entzug einer Rolle scheitert (fail-closed, die
  Spezifikation legt es nicht fest; zulässig, keine Änderung der Spezifikation) — **Ausgang:** bei Closure; weiter
  offen als benannte Grenze, Trigger „ein Betreiber meldet einen blockierten Entzug“, dann Festlegung durch den
  Architect.
- Eine Korrektur am Fangen der Ausnahme (F-11) ändert das Verhalten des Workers über den Konto-Pfad hinaus —
  **Ausgang:** bei Closure; der Review liest den Diff auf Pfade außerhalb des Kontos.
- Die zweite Realm-Instanz braucht Docker und beim ersten Lauf Netz — **Ausgang:** bei Closure.
- Eine Sicherung hält ohne Fall (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` trifft den Gegenstand (F-8, F-12);
der Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
