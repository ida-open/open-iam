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
  [slice-108](../done/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) (R-42); Spezifikation, nicht Code.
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

- [x] **(1) Fälle und Grenzen zu Fehlerwegen (F-8, F-11, F-12, F-15):** F-8: Ein Fall hält, was ein nicht lesbarer
      Istzustand im Sichtbarkeitsfenster tut (er zählt als lesende Wiederholung; der Fall wird unter N-10 rot). F-11:
      Ein Fall mit einer anderen Ausnahme als `TransactionFailed` beim Schreiben des Kontos hält, was mit dem Auftrag
      geschieht; zeigt er, dass `outcomeUnknown` ohne Zählung dauerhaft läuft, fängt der Lauf die Ausnahme und zählt
      oder quarantänisiert — sonst steht die Grenze mit ihrem Verhalten in der KDoc der Stelle. F-12: Ein
      Fall mit überholtem Lauf zwischen `recordCreation` und Senden hält, dass höchstens ein Nachweis ohne Objekt
      entsteht und kein fremdes Objekt verwaltet wird; prüft `recordCreation` die Lease nicht, gilt der Fall als
      Beleg der Grenze. F-15: Je ein Fall zu einem `permissions`-Text ohne JSON-Array und zu `MAX_ASSIGNMENTS` und mehr
      Zuweisungen hält, dass die Zuweisung scheitert und nichts abgeschnitten wird. Je Fall eine Mutation, rot, mit
      Stand und Commit auf dem Hauptzweig.
- [x] **(2) Bedrohung F-14:** Ein Fall gegen die Positivliste hält: Ein `account` mit fremder `external_id`, das kein
      Weg des Systems schrieb, wird nicht als verwaltet geführt. Der Fund über `EXTERNAL_ID` zählt nur mit
      `everManaged` des Paars (rot vor der Prüfung). Gilt die Eigenschaft für den Rest nur, weil kein Weg `account`
      schreibt, steht das als benannte Grenze mit dem Auflösungs-Trigger „ein Weg kann `account` schreiben“ in §6 und
      im Fall. Mutation: der Fund über `EXTERNAL_ID` ohne die Prüfung des Paars, rot.
      **Benannt statt gebaut:** der Fund über `EXTERNAL_ID` nur mit `account_of` und Kennzeichen des Paars und
      `MANAGED_TYPE_WRITE_REJECTED` — Träger die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) (§3).
- [x] **(3) Zweite Realm-Instanz und `bySource`:** Ein Fall gegen Keycloak mit einem Realm ohne `openiam_owner`
      (Test-Realm als zweite Instanz, `make durchstich-keycloak`): Das Lesen nach der Anlage zeigt das Kennzeichen
      nicht, der Auftrag endet `QUARANTINED` mit `TARGET_DEFINITION_MISSING` (`SPEC-365` Nr. 3 c)); Mutation: die
      Prüfung entfällt, rot. `RelationStore.bySource` führt `after?`; ein Fall hält das Blättern (Port, Doppel,
      PostgreSQL) unter einer Mutation, die den Cursor ignoriert.
- [x] Pro Punkt gilt: Produktcode ändert sich nur, wo ein Fall rot zeigte, dass die Zusage nicht gilt; der Slice-Plan
      nennt in §3 je geänderter Datei den roten Fall.
- [x] `make gates` grün.
- [x] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen, siehe §7.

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
  MANAGED_TYPE_WRITE_REJECTED …`). Gebaut ist die Prüfung auf `everManaged`; `account_of` plus Kennzeichen ist
  „Benannt statt gebaut“, Träger `wave-005-iam`. Kein Weg der Referenzanwendung schreibt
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

Gelesen hat die Commits `f2e3e43`, `489bfc6`, `743a9dd` und `92598f0` die Nachschau (Gegenstand des Berichts), gelesen
und gefahren die Verifikation auf `36c790e5`. Die Commits danach (`f565c1b`, `d6dcc82`, `b0b6d0d`: Fälle zu N-2 und
N-6, ein Assertion-Text, KDoc von `Accounts`, Plan, Stempel) ändern keinen Produktcode; ein zweiter Leser hat sie nicht
gesehen.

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

Jedes Risiko hat genau einen Ausgang; die Bedrohung F-14 hat die Ausgänge nach Baseline-Regelwerk `modul-04-adrs.md`
§Bedrohung, Grenze, Ausgang.

- Ein Fall pinnt Verhalten, das die Spezifikation nicht festlegt (F-8, F-11, F-15) — **Ausgang:** F-8 entschieden: Die
  Festlegung des Architect (§1) nennt den nicht lesbaren Istzustand eine lesende Wiederholung nach `SPEC-210`, der Fall
  folgt ihr. F-11 (Fangen und Zählen beim Schreiben von `VERIFIED`) und F-15 (Entzug bei defektem `permissions`,
  Obergrenze der Zuweisungen) bleiben **weiter offen als benannte Spec-Lücke** (§7): Die Fälle halten das gebaute
  Verhalten; legt der Architect anders fest, folgt der Fall der Festlegung, nicht umgekehrt.
- **Bedrohung F-14** — ein `account` mit fremder `external_id`, geschrieben von einem Weg, der `account` schreiben
  darf; Grenze: [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) k) (Eigentumsnachweis) an
  `ARC-095` und `ARC-049`. Zwei Ausgänge, je für ihren Teil:
  - **gemindert** für den Fund ohne verwaltetes Paar: `Accounts.externalId` liefert eine Kennung nur bei einem Paar mit
    `everManaged`. Belege: Fall `ein account ohne verwaltetes Paar …` (rot vor der Prüfung), Mutation M11 (3 rote Fälle;
    Verifikation selbst gefahren, rot), `KontoEigentumTest`.
  - **offen** für den Rest — (a) ein geänderter `external_id` bei einem Paar mit `everManaged` wird befolgt, der
    Fund über `EXTERNAL_ID` gilt dann als verwaltet, ohne Kennzeichen; (b) nach einer Änderung des Abgleichsmerkmals
    legt der Auftrag bei einem vorhandenen `account` ein zweites Zielobjekt an, das erste bleibt aktiv und verwaist.
    Beides ist heute nicht erreichbar: Kein Weg schreibt `account` (die Referenzanwendung gibt allein `identity`
    frei). **Träger:**
    [slice-125](../in-progress/slice-125-eigentumsnachweis-bei-vorhandenem-account.md) in `open/`;
    **Start-Trigger:** ein Weg
    kann `account` schreiben. Fälle, die den heutigen Zustand pinnen: `Grenze bis zum Eigentumsnachweis bei vorhandenem
    account …` (R-4, R-4b rot) und `Grenze bis MANAGED_TYPE_WRITE_REJECTED …`. Das Bedrohungsregister
    ([MR-004](../../../../harness/conventions/MR-004-bedrohungsregister.md)) führt unter den Zeilen zu Konto,
    Provisionierung und Eigentum keine Kennung für diesen Fall (`THR-007`, `THR-059`, `THR-060` nennen anderes);
    `slice-125` trägt es als Punkt (3).
- Die Rücknahme von F-1: Die erste Fassung des Zweigs des vorhandenen `account` (`f2e3e43`) machte ein fremd
  geschriebenes `account` durch den Auftrag selbst zum verwalteten; der Architect hat sie nicht bestätigt, `743a9dd`
  nimmt sie zurück — **Ausgang:** eingetreten und behoben; das heutige Verhalten pinnen R-4 und R-4b, die Grenzen
  stehen oben.
- Ein Betreiber meldet einen blockierten Entzug (F-3): `permissions` einer anderen zugewiesenen Rolle ist defekt, oder
  die Identität trägt ab `MAX_ASSIGNMENTS` (1000) Zuweisungen, und der Entzug einer Rolle scheitert, fail-closed — die
  Spezifikation legt es nicht fest, die Fälle halten es (`… blockiert auch den Entzug`, `ab MAX_ASSIGNMENTS …`; M13
  bis M16 rot). **Ausgang:** weiter offen als benannte Grenze. **Trigger:** ein Betreiber meldet einen blockierten
  Entzug, dann Festlegung durch den Architect. **Träger:** die Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md) (Prüfung
  der Form von `permissions` beim Schreiben der Rolle, mit dieser Closure ergänzt); KDoc von `entitlements` und
  `permissions`.
- Eine Korrektur am Fangen der Ausnahme (F-11) ändert das Verhalten des Workers über den Konto-Pfad hinaus —
  **Ausgang:** entfallen. `OrderProcessor.store` fängt jede `RuntimeException` außer `TransactionFailed` allein beim
  Schreiben von `VERIFIED`; eine Ausnahme beim Schreiben eines anderen Übergangs verlässt `runDue` wie zuvor (Fall,
  R-1 und R-21 rot, von der Nachschau gegengefahren); den Diff auf Pfade außerhalb des Kontos hat das Review gelesen
  (F-4), die Verifikation fand keine Produktdatei außerhalb der Liste in §3.
- `Revocations.pending` zählt eine Differenz der Art `ATTRIBUTE` nicht (N-4) — **Ausgang:** weiter offen als benannte
  Grenze im KDoc von `pending`, Fall und Mutation M17 (2 rot). Heute wirkt sie nicht, weil `TargetObject` keine
  Attribute führt; **Trigger:** `TargetObject` führt Attribute. Träger war `slice-114` Punkt 1: Er ist mit dieser
  Closure abgeschlossen, ein Folge-Slice entsteht nicht.
- `byTarget` führt `after?` nicht (Signatur der Spezifikation) — **Ausgang:** weiter offen als benannte Grenze im KDoc
  des Ports. **Trigger:** ein Aufrufer von `byTarget` braucht mehr als eine Seite. **Träger:** die Zeile
  `wave-003-persistenz` der [Roadmap](../in-progress/roadmap.md)
  („`byTarget` mit `after?`, sobald ein Aufrufer blättert“).
- `recordCreation` prüft die Lease nicht (F-12) — **Ausgang:** weiter offen als benannte Grenze im KDoc, der Fall hält
  sie (höchstens ein Nachweis ohne Objekt, kein fremdes Objekt verwaltet; M8 bis M10 rot). Träger der gemeinsamen
  Zielobjekte und von `lockShared` ist `wave-006-adapter` (R-6b in CO-008), nicht dieser Slice.
- Späte Commits ohne zweiten Leser (`f565c1b`, `d6dcc82`, `b0b6d0d`, nach dem Stand der Verifikation `36c790e5`) —
  **Ausgang:** entfallen, geprüft: Der Diff seit `36c790e5` ändert in `src/main` allein KDoc von `Accounts`, sonst
  Tests, Assertion-Text, Plan und Stempel; `make gates` war auf `b0b6d0d` grün (Lauf des Bauers), die Durchstiche
  liefen nicht neu, weil kein Produktcode sich änderte.
- Nur durch Mutation oder nur im Test belegt: der zweite Realm ohne `openiam_owner` (M21 von der Verifikation gefahren
  und rot; M22 nur vom Bauer) und die Zeile R-32 (PostgreSQL ordnet absteigend; von keinem Gegenfahrer wiederholt, der
  Fall läuft im Durchstich grün) — **Ausgang:** weiter offen als benannte Grenze: Der Realm eines Kunden und `byTarget`
  über mehr als eine Seite liegen außerhalb von Fällen und Durchstichen (Verifikation, „Nicht eigen gefahren“); kein
  Träger nötig, solange die Instanz der Tests die Zusage hält.
- Die zweite Realm-Instanz braucht Docker und beim ersten Lauf Netz — **Ausgang:** entfallen: `make
  durchstich-keycloak` lief auf `36c790e5` Exit 0 (13 Fälle, 44 s), Verifikation.
- Eine Sicherung hält ohne Fall (`BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** eingetreten (F-4, F-6, F-8, N-2,
  N-6), je mit Fall nachgelegt und unter Mutation rot; im Register belegt (§7).

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Gebaut hat den Slice der Implementer-Subagent von `open-iam-w3`.

- **Ergebnis:** Alle drei Liefer-Punkte der DoD sind geliefert, ihre Kästchen gesetzt. (1) Fälle zu F-8, F-11, F-12,
  F-15 und N-4; Produktcode änderten F-8 (`OrderStateMachine.mismatch`) und F-11 (`OrderProcessor.store`), die
  Grenzen F-12, F-15, N-4 stehen im KDoc. (2) F-14: `Accounts.externalId` liefert eine Kennung nur bei `everManaged`;
  der Rest ist benannte Grenze (§6). (3) `RelationStore.bySource` führt `after?` (Port, Doppel, PostgreSQL), der zweite
  Realm ohne `openiam_owner` hat einen Fall gegen Keycloak. Review (w2, F-1 bis F-10: 0 HIGH, 4 MEDIUM, 2 LOW,
  4 INFO), Nachschau (w2, N-1 bis N-7: 0 HIGH, 0 MEDIUM, 3 LOW, 4 INFO) und Verifikation (w1 auf `36c790e5`, V-1 bis
  V-3: 0 HIGH, 1 MEDIUM, 2 LOW, 4 INFO; elf von elf Mutationen rot) liegen unter `docs/reviews/`. Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) auf dem Verifikationsstand:
  `make gates`
  61 s, `make durchstich` 21 s (35 Fälle), `make durchstich-keycloak` 44 s (13 Fälle), `make durchstich-ganzer-weg`
  44 s, alle Exit 0. Seit `36c790e5` ändert der Diff keinen Produktcode außer dem KDoc von `Accounts` (§6); `make gates`
  war auf `b0b6d0d` grün (Lauf des Bauers), die Durchstiche liefen nicht neu. Die Befunde V-1 bis V-3 sind
  eingearbeitet:
  Anker der Mutationen auf Commits des Hauptzweigs, Tabelle zusammenhängend, DoD (2) nennt nur das Gebaute.
- **Was hat funktioniert:** Die Mutationstabelle trug in der Gegenprobe: Die Nachschau fuhr neun Zeilen und vier mit dem
  neuen Entzugsfall nach, die Verifikation elf; alle Zahlen stimmten, die Abweichungen waren Fälle, die später
  dazukamen. Das Review fand mit 24 eigenen Mutationen an Stellen ohne Zeile, was die Tabelle des Bauers nicht
  trug (F-4, F-6, F-8), die Nachschau mit 14 weiteren N-2 und N-6. Die Verifikation fuhr die Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  selbst und prüfte die DoD gegen „Benannt statt gebaut“ — so fiel V-2 auf.
- **Was ging anders als geplant:**
  - Der Bau von F-1 änderte den Eigentumsnachweis: Die erste Fassung (`f2e3e43`) setzte im Zweig des vorhandenen
    `account` `everManaged`, damit machte der Auftrag ein fremd geschriebenes `account` selbst zum verwalteten. Der
    Architect hat sie nicht bestätigt, `743a9dd` nimmt sie zurück; die Spezifikation trägt diese Festlegung nicht. Der
    Satz „Produktcode ändert dieser Slice nur dort, wo ein Fall rot zeigt“ (§1) galt für F-8, F-11 und F-14, für F-1
    galt er nicht: Der Bau folgte einem Befund des Reviews, nicht einem roten Fall.
  - F-1 (Review): KDoc von `Accounts` und `KontoEigentumTest` sagten das Gegenteil des Codes (`everManaged` „in
    derselben Transaktion“, „führt auf kein fremdes Objekt“). Die Rücknahme zog die KDoc auf den Indikativ über den
    Zustand und den Fall auf R-4, R-4b.
  - F-4, F-6, F-8 (Review) und N-2, N-6 (Nachschau): Sicherungen ohne Fall — das Fangen allein bei `VERIFIED`, das Log
    von `verifiedNotWritten`, Lease und Version von `unreadable`, die Ordnung der Kennung in `byTarget` und im Doppel
    von `RecordIdentityDirectoryTest`, `stored &&` in `OrderProcessor.store`. Alle haben ihren Fall, unter Mutation rot.
  - V-1 und N-1: §3 nannte als Anker `fd1af9a`, einen Commit, der in keinem Zweig liegt, und Zahlen unter dem Stand
    (34 statt 35 Fälle im Durchstich); V-3: die Tabelle der Mutationen war ab R-4 keine Tabelle. Berichtigt.
  - V-2: DoD (2) nannte in Klammern als kleinste Minderung, was §3 als „Benannt statt gebaut“ führt (`account_of` plus
    Kennzeichen). Die Closure schneidet die Zeile auf das Gebaute (`everManaged`) und führt den Rest unter
    „Benannt statt gebaut“ mit Träger `wave-005-iam`; die übrigen DoD-Zeilen sagen nichts zu, was §3 ausschließt.
  - Die Commits `f2e3e43`, `489bfc6`, `743a9dd`, `92598f0` las die Nachschau, die Verifikation las und fuhr sie
    (die Verifikation, I-3, nennt sie ohne Reviewer, der Bericht der Nachschau nennt sie als Gegenstand; §3 ist
    berichtigt). Die Commits nach `36c790e5` hat kein zweiter Leser gesehen (§6).
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** (1) Eine Korrektur zu einem Befund,
  die den Eigentumsnachweis ändert, braucht zuvor eine Festlegung des Architect; die Spezifikation legt ihn bei einem
  vorhandenen `account` nicht fest (Träger: `slice-125`). Der Bau von F-1 hat sie nicht abgewartet und wurde
  zurückgenommen. Der Sensor ist das Review, kein Gate. (2) Verkörperte Klassen hielten auch hier allein das
  Review: `kommentar-beschreibt-nicht-den-code` (F-1) und `dod-sagt-ungebautes-zu` (V-2) standen im Kontext des
  Laufs; `tragende-stelle-ohne-fall` fanden erst Mutationen an Stellen ohne Zeile. **Benannte Spec-Lücken:** (a)
  Eigentumsnachweis bei vorhandenem `account` (Träger `slice-125`); (b) Verhalten des
  Entzugs bei defektem `permissions` einer anderen Rolle und Obergrenze der Zuweisungen (Trigger: ein Betreiber
  meldet einen blockierten Entzug); (c) Fangen und Zählen beim Schreiben von `VERIFIED` (F-11); (d) keine Kennung des
  Bedrohungsregisters für den `account` mit fremder `external_id`. Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-114.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-4, F-6, F-8 des Reviews; N-2 und N-6 der Nachschau)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-1: KDoc sagt das Gegenteil des Codes; I-4)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (N-1, V-1, V-3: Anker, Zahlen unter dem Stand, Tabelle ohne Kopf)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-1: Mutationen auf `fd1af9a`, in keinem Zweig)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (V-2)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-2, N-3, N-4: Träger löst nicht auf, Grenze nicht in §6, Trigger ohne
    Träger)
  - Keine Klasse trifft: F-5, F-9, F-10, N-5, N-7 (INFO, Wortlaut oder Grenzen); `review-zitiert-stand-vor-dem-rebase`
    nicht, weil der Stand `4f48fd3` des Reviews im Repo auflöst.
- **Folge-Slices:** [slice-125](../in-progress/slice-125-eigentumsnachweis-bei-vorhandenem-account.md)
  (Eigentumsnachweis bei
  vorhandenem `account`, in `open/`). Träger der übrigen Grenzen: die Zeile `wave-005-iam` (Form von
  `permissions`), `wave-003-persistenz` (`byTarget` mit `after?`) und `wave-006-adapter` (`lockShared`, R-6b) der
  Roadmap; `slice-108` für R-42.
- **Carveouts:** [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) nennt `slice-114` bisher
  nicht. Der Slice löst keine Zeile auf; er berührt R-6 (Eigentumsnachweis bei vorhandenem `account`) und R-36
  (`permissions`, Form beim Schreiben). Beide Zeilen tragen jetzt den Rest als Grenze mit Träger; eine Geschichtszeile
  hält es fest.
- **Risiken aus §6:** alle mit Ausgang (siehe §6): eines entschieden (F-8), die Bedrohung F-14 gemindert für den Fund
  ohne verwaltetes Paar und offen für den Rest (Träger `slice-125`), eines eingetreten und behoben
  (Rücknahme von F-1), drei entfallen (Worker, späte Commits, Docker), eines eingetreten
  mit Fall (Sicherung ohne Fall), sechs weiter offen als benannte Grenze mit Trigger oder Träger (F-11/F-15-Spec-Lücke,
  F-3, N-4, `byTarget`, `recordCreation`, nur durch Mutation oder im Test belegt).
- **Berichtigung (2026-12-03, nach der Closure):** Die Closure nannte den Rest der Bedrohung F-14 „akzeptiert“, mit der
  Roadmap-Zeile `wave-005-iam` als Träger. Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang verlangt
  für „akzeptiert“ eine ADR mit Warum und Trigger, und eine Roadmap-Zeile ist dafür kein Ort; der Architect hat es so
  gelesen. Der Rest ist heute nicht erreichbar und trägt den dritten Ausgang: **offen**, Träger `slice-125` in `open/`.
  §6 und diese Notiz sind danach berichtigt; ein ADR entsteht nicht.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-125` liegt als Datei in
  `open/`; die Zeilen der
  Roadmap sind Träger, keine Slices. Register: die Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` trifft den Gegenstand (F-8, F-12);
der Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
