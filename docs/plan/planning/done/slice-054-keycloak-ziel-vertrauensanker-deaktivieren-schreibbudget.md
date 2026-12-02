# Slice slice-054: Keycloak-Ziel: Vertrauensanker, Deaktivieren und Schreibbudget nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Scope);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-267` · `SPEC-137` · `SPEC-119` · `SPEC-127`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-054`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Weg der Provisionierung zum Keycloak-Ziel hält drei Zusagen, die er auslässt, zuerst die dringende: Ein
abgewiesener Auftrag sendet allein seine Entzüge, ein verlangtes Deaktivieren eingeschlossen (`SPEC-137` Nr. 8, Nr. 11
a) und e); heute bleibt ein Konto aktiv, gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)).
Dazu führt das Framework den Trust-Manager, und die Zertifikatsprüfung ist außer dem Rückruf nicht einstellbar
(`SPEC-267` Nr. 7 a), Nr. 11 b) und e)); das Schreibbudget folgt den konfigurierbaren Zeitgrenzen (`SPEC-119` Nr. 3,
`SPEC-450` Nr. 6 g), `SPEC-127` Nr. 1).

Löst [CO-006](../../carveouts/done/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) auf. Befunde:
Nachschau von `slice-041` N-2 und N-3, Review von `slice-041` F-10;
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-10, bedingt R-10b.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Cipher-Suites, Gruppen und Signaturverfahren des Profils (`SPEC-267` Nr. 3 bis 6) und die Rückrufprüfung selbst —
  `wave-006-adapter`, die den Connector vollständig baut; hier allein, wer den Trust-Manager stellt.
- Mandantenbindung, Konten von Programmen und Weiterleitungen — `slice-048`.
- Konfiguration weiterer Defaults der Provisionierung über die zwei Zeitgrenzen hinaus — `wave-005-iam`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ist ein Teil vor dem Aufruf abgewiesen, ruft `OrderProcessor` `apply` allein mit den Entzügen: `state` nur
      `DISABLED` oder `DELETED`, ohne `container`, kein Aktivieren; ein verlangtes Deaktivieren ohne Rollenentzug wird
      gesendet (`SPEC-137` Nr. 11 a), e)); je Fall rot unter Mutation.
- [x] Der Connector nimmt keinen `SSLContext` der Komposition, sondern Vertrauensanker; Kette und Servername prüft der
      Trust-Manager des Frameworks (`SPEC-267` Nr. 7, Nr. 11 e)); Fall mit einem Kontext, der alles annimmt, rot.
- [x] `TARGET_CONNECT_TIMEOUT` und `TARGET_REQUEST_TIMEOUT` sind konfigurierbar (`SPEC-127` Nr. 1), und Schreibbudget
      und Connector lesen dieselben Werte; keine feste Kopie in `OrderStateMachine.kt` oder `KeycloakTarget.kt`. Die
      Lease wird während der Bearbeitung verlängert (`SPEC-119` Nr. 3); liegt `SPEC-531` auf `main`, folgt die
      Gruppengröße eines Laufs ihr statt der festen 50.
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
| `open-iam-connector-keycloak` (`KeycloakTarget`) | update | Vertrauensanker statt `SSLContext`; Zeitgrenzen aus der Konfiguration |
| `open-iam-provisioning` (`OrderProcessor`, `OrderStateMachine`) | update | Zielvorgabe allein der Entzüge; Schreibbudget aus der Konfiguration |
| Basiskomposition und Durchstich-Tests der Referenzanwendung | update | Vertrauensanker der Testinstanz statt eigenem `SSLContext` |

Plan des Laufs (Schritt 4), gemessen gegen den Stand `5be7115`; die Zeilen der Geltungs-Konfiguration von
[CO-006](../../carveouts/done/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) stimmen bis auf die
Zeilennummern.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-api` (`Provisioning.kt`) | update | `TargetTimeouts` mit `TARGET_CONNECT_TIMEOUT` und `TARGET_REQUEST_TIMEOUT` (`SPEC-162`, `SPEC-163`) an einer Stelle; das Schreibbudget ist ihre Summe |
| `open-iam-provisioning` (`Revocations`) | neu | Zielvorgabe allein der Entzüge (`SPEC-137` Nr. 11 a)) und die Frage, ob ein Entzug aussteht |
| `open-iam-provisioning` (`OrderProcessor`) | update | Aufruf mit der Zielvorgabe aus `Revocations`, sobald ein Entzug aussteht, auch allein ein Deaktivieren; `beforeWrite` liest das Budget aus den Zeitgrenzen der Bindung und verlängert die Lease; Gruppengröße nach `SPEC-531` Nr. 1 |
| `open-iam-provisioning` (`ProvisioningTargetBinding` in `DesiredStateRecorder.kt`) | update | Pflichtfeld `timeouts`: die Zeitgrenzen, mit denen der Connector gebaut ist (nach dem Review, F-6) |
| `open-iam-provisioning` (`OrderStateMachine`) | update | `WRITE_BUDGET` entfällt; Übergang, der die Lease verlängert |
| `open-iam-connector-keycloak` (`KeycloakTarget`) | update | Konstruktor mit Vertrauensankern (`KeyStore`, ohne Angabe die der Plattform) und `TargetTimeouts`, diese lesbar; Trust-Manager `PKIX` aus den Ankern, Servername über `HTTPS`; Deaktivieren vor den Entzügen, 403 hält das andere nicht auf (`SPEC-220` Nr. 5, nach dem Review, F-1) |
| Tests: `ProvisioningTest`, `RevocationsTest` (neu), `Doubles.kt`, `KeycloakTargetTest` | update | Fälle unten; das Testdouble des Ziels kennt Aktivieren und Deaktivieren und hält jede Zielvorgabe fest |
| Referenzanwendung: `Basiskomposition`, `KeycloakDurchstichTest`, `GanzerWegTest`, `ProzessTest` | update | Die Bindung `keycloak` nimmt einen `KeycloakTarget` und übernimmt seine Zeitgrenzen; Vertrauensanker statt `SSLContext` |
| Referenzanwendung: `BasiskompositionTest` | neu | Fall 3 f); erste Testquelle des Projekts, damit eine Einheit von `make test` |

Fälle, je rot unter der genannten Mutation:

1. Entzug allein (`ProvisioningTest` und ein Fall der Funktion):
   a) Ein aktives Konto ohne Rolle der Positivliste, Sollzustand `DISABLED` mit einer Zuordnung außerhalb: Ein `apply`
   mit `DISABLED` und ohne Zuordnung, das Konto ist deaktiviert, `PRIVILEGE_EXCEEDED`. Mutation: Bedingung allein
   `REVOKE`.
   b) Ein deaktiviertes Konto mit einer Rolle, Sollzustand `ACTIVE` mit einer erlaubten neuen und einer verbotenen
   Zuordnung: Die Rolle ist entzogen, das Konto bleibt deaktiviert, die erlaubte ist nicht zugeordnet. Mutationen:
   `state` bleibt in der Zielvorgabe; Zuordnungen aus der Positivliste statt der getragenen.
   c) Boundary „Entzug neben gescheitertem Teil“ von
   [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): aktives Konto mit Rolle, Sollzustand
   `DISABLED` mit verbotener Zuordnung: deaktiviert, entzogen, `PRIVILEGE_EXCEEDED`.
   d) Die Funktion: `DELETED` allein bei `allowDelete`, `ACTIVE` fällt weg, ohne `state` bleibt es ohne. Mutation:
   `DELETED` ohne Prüfung.
2. Trust-Manager (`KeycloakTargetTest`):
   a) Anker eines anderen Zertifikats: `TRANSPORT_NOT_SECURED`, kein Token. Mutation: ein Trust-Manager, der alles
   annimmt.
   b) Zertifikat vom Anker, Servername passt nicht: `TRANSPORT_NOT_SECURED`. Mutation: Kette ohne Servername prüfen.
   c) Kein Konstruktor nimmt `SSLContext`, `TrustManager`, `SSLParameters`, `SSLSocketFactory` oder `HostnameVerifier`.
   Mutation: Parameter `SSLContext` zurück.
   d) `apply` mit `DISABLED`: zuerst das Deaktivieren, dann der Entzug, dann die Zuordnung (`SPEC-220` Nr. 5). Mutation:
   Reihenfolge wie vor dem Review (Entzug vor dem Deaktivieren).
   e) Im eigenen Prozess mit `jdk.internal.httpclient.disableHostnameVerification`: anderer Servername bleibt
   `TRANSPORT_NOT_SECURED` (im Lauf ergänzt, Nr. 10 unten).
   f) Entzug der Rollen mit 403: das Deaktivieren ist gesendet, kein neues Recht, `INSUFFICIENT_RIGHTS`. Mutation: wie
   d).
   g) Deaktivieren mit 403: der Entzug geht dennoch, kein neues Recht, `INSUFFICIENT_RIGHTS` (`SPEC-220` Nr. 5 a)).
   Mutationen: 403 bricht sofort ab; nach einer Abweisung geht es weiter.
   h) Nach der Nachschau (N-2): Deaktivieren mit 400: der Entzug geht dennoch, `OPERATION_REJECTED`. Mutation: allein
   403 gilt als Abweisung.
   i) Deaktivieren mit zweimal 401: keine Abweisung, kein Entzug, `CREDENTIALS_INVALID`. Mutation: jeder dauerhafte
   Fehler gilt als Abweisung.
3. Zeitgrenzen und Lease:
   a) `KeycloakTargetTest`: Zeitgrenze je Aufruf 300 ms, jede Antwort nach 10 s: `RETRYABLE` in unter 4 s. Mutation:
   30 s fest beim Token-Aufruf. Dazu, nach dem Review (F-4): Token sofort, Schreibaufruf nach 10 s: `OUTCOME_UNKNOWN`
   in unter 4 s. Mutation: 30 s fest beim Aufruf der Admin-API.
   b) `KeycloakTargetTest`: Zeitgrenze des Verbindungsaufbaus 300 ms, Gegenstelle ohne Handshake: `RETRYABLE` in unter
   4 s. Mutation: 5 s fest. Die Probe vor dem Code zeigt auf JDK 21 und 25: `connectTimeout` umfasst den Handshake.
   c) `ProvisioningTest`: Budget aus 1 s und 2 s; bei 3,5 s Rest schreibt der Versuch, bei 2,5 s nicht. Mutationen:
   35 s fest; allein die Zeitgrenze je Aufruf.
   d) `ProvisioningTest`: Zwei Schreibaufrufe mit mehr als einer Lease Abstand; der zweite geht, die Lease reicht nach
   jedem Schreiben `ORDER_LEASE_DURATION` weit. Mutation: keine Verlängerung.
   e) `ProvisioningTest`: 501 fällige Aufträge, ein `runDue` bearbeitet 500 und meldet `more`, der nächste einen; mit
   Gruppengröße 2 zwei und `more`. Mutationen: 50 fest; Voreinstellung 1000 (F-5).
   f) `BasiskompositionTest`: Die Bindung `keycloak` trägt dieselbe Instanz `TargetTimeouts` wie ihr Connector.
   Mutation: Bindung mit `TargetTimeouts()` (F-6).
4. Nach dem Review: `ProvisioningTest` „kein Entzug steht aus“: deaktiviertes Konto ohne Rolle der Positivliste, eine
   verbotene Zuordnung: kein Aufruf, `PRIVILEGE_EXCEEDED` (F-3). Mutation: die Prüfung `Revocations.pending` entfernt.
   `RevocationsTest`: Die Vorgabe übernimmt die vier übrigen Felder, `TargetObject` hat sechs (F-7). Mutation: ein
   siebtes Feld an `TargetObject`.

Boundary- und Negative-Kriterien im Bezug gegen den Weg: „Entzug neben gescheitertem Teil“ von
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) mit der Variante „Zuordnung außerhalb der
Positivliste“ hält Fall 1 c); „abgewiesener Entzug“ derselben Anforderung steht unten (Nr. 8). Die Negative von
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) „Verbindung ohne
Transportabsicherung wird nicht aufgebaut“ halten Fälle 2 a) und b) neben den Fällen ohne `https` und ohne TLS. Die
übrigen Kriterien beider Anforderungen berührt der Diff nicht; ihr Stand steht in der Liste von `slice-041` (Nr. 1 bis
19) und in `slice-048`.

Benannt statt gebaut, vor dem ersten Code:

1. Rückrufprüfung (`SPEC-267` Nr. 7 a), `SPEC-293`): Der Trust-Manager prüft Pfad bis zum Anker, Gültigkeit,
   Verwendungszweck und Servernamen, keinen Rückrufstatus; die Voreinstellung `REQUIRE` hält der Weg nicht (§1). Ein
   zurückgerufenes Zertifikat nimmt der Connector an. Träger ist R-34 in
   [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) mit dem Folge-Slice
   [`slice-083`](../open/slice-083-rueckrufpruefung-des-keycloak-ziels.md) (Review F-2).
2. Herkunft der Anker: Die Komposition übergibt einen `KeyStore`, ohne ihn gelten die Anker der Plattform. Einstellungen
   je Zielsystem (`transport.tls.*`, `TransportSecurityPolicy`, `SPEC-267` Nr. 11 b) und c)) und der schreibgeschützte
   Trust Store des Betreibers (Nr. 7 d)) fehlen.
3. „Konfigurierbar“ heißt hier Parameter der Komposition, wie `claimSize` und `leaseDuration` der Neuberechnung; einen
   Schlüssel einer Konfiguration und die Abweisung nach `SPEC-127` Nr. 1 gibt es nicht, ein Wert ohne Dauer endet mit
   `IllegalArgumentException`. Das Schreibbudget liest `OrderProcessor` aus der Bindung; die Bindung `keycloak` der
   Basiskomposition übernimmt die Zeitgrenzen ihres Connectors (Fall 3 f)). Eine andere Bindung nennt sie selbst; dass
   sie zu ihrem Connector passen, prüft dort nichts.
4. `ORDER_LEASE_DURATION` (`SPEC-164`) bleibt ein fester Wert des Moduls. Die Gruppengröße folgt
   `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (`SPEC-420`, 500) als Konstante des Moduls neben der gleichnamigen in
   `blf-process`; einstellbar am Konstruktor, nicht über die Komposition (§1, weitere Defaults).
5. Die Zielvorgabe der Entzüge trägt `DELETED` bei `allowDelete`; der Keycloak-Connector löscht nicht, und das Lesen
   nach einem Löschen (kein Treffer, `SPEC-450` Nr. 6 e)) wertet der Weg nicht aus. Kein Sollzustand des Wegs verlangt
   `DISABLED` oder `DELETED` (`slice-041` Nr. 1); den Entzug allein belegen deshalb das Testdouble und Fall 2 d), kein
   Durchstich.
6. `attributes` und `container` (`SPEC-137` Nr. 11 a) und f)): `TargetObject` des Wegs führt beide nicht.
7. `lockShared` (`SPEC-450` Nr. 6 g)) mit dem Warten bis `TARGET_REQUEST_TIMEOUT` fehlt (`slice-041` Nr. 8).
8. Boundary „abgewiesener Entzug“ von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): Der
   Connector sendet alle Entzüge von Realm-Rollen in einem Aufruf; weist Keycloak ihn ab, unterbleibt auch der zweite
   Entzug, gegen `SPEC-450` Nr. 6 f). Das Deaktivieren geht davor und unabhängig davon (Fälle 2 d), f) und g)).
9. Die Lease verlängert allein `beforeWrite`; ein Versuch, dessen Lesen länger dauert als die Lease, verliert sie, und
   sein nächster Compare-and-Set scheitert.

Im Lauf ergänzt (5→4):

10. Fall 2 e): Die Kennung `HTTPS` am Connector bleibt unter Mutation grün, weil der HTTP-Client der JDK sie selbst
    setzt; sie trägt allein gegen die Eigenschaft `jdk.internal.httpclient.disableHostnameVerification`. Die JDK liest
    sie einmal je Prozess, deshalb prüft der Fall sie in einem eigenen Prozess. Mutation: Kennung entfernt.
11. Fall 2 d) entzieht neben dem Deaktivieren eine Rolle der Positivliste. Nach dem Review (F-1) sendet der Connector
    das Deaktivieren vor dem Entzug, wie `SPEC-220` Nr. 5 verlangt; die Fassung davor legte die umgekehrte Folge fest.

Nach dem Review ergänzt:

12. `TargetTimeouts` ist ein Werttyp in `open-iam-api`, keine Port-Deklaration. In den Signaturstand nimmt ihn
    `wave-002-ports` auf oder nicht; wie ein Connector seine Zeitgrenzen erhält, regelt die Spezifikation nicht (F-8,
    an den Architect).
13. Ist das Zertifikat der Gegenstelle selbst der Anker, wie in allen Fällen und Durchstichen, nimmt der Trust-Manager
    es auch abgelaufen oder ohne `serverAuth` an; Gültigkeit und Verwendungszweck greifen erst unter einer CA. Kein
    Fall deckt beides (F-9).
14. `Revocations` vergleicht Zuordnungen nach Gleichheit von `TargetGrant`, der Connector ohne Groß- und
    Kleinschreibung: Weicht die Schreibweise der getragenen Rolle ab, entzieht der Connector sie, obwohl der Sollzustand
    sie behält (F-11; dieselbe Regel wie `CO-008` R-9 an der Positivliste).
15. Die Verlängerung der Lease hat keine Obergrenze je Auftrag; sie hängt an jeder Schreibzusage, Keycloak stellt
    höchstens vier. Eine Obergrenze nennt die Spezifikation nicht, der Weg erfindet keine (F-12).
16. Die Testserver von `KeycloakTargetTest` lesen jede Anfrage ganz, bevor sie antworten (N-1). Antwortete der
    Handler vor dem Lesen des Rumpfs, schickte der HTTP-Client der JDK den Rumpf danach und die nächste Anfrage
    unmittelbar dahinter; holte der HTTPS-Server der JDK beide TLS-Sätze mit einem Lesen vom Socket, lag die zweite
    in `SSLStreams` (`u_remaining`), die der Dispatcher nicht sieht, und der Fall wartete bis zur Zeitgrenze. Die
    Testserver haben dazu einen eigenen Thread-Pool, den der Fall mit der Antwort nach 10 s braucht.

Nach der Nachschau ergänzt:

17. Als Abweisung eines Entzugs gilt jede dauerhafte Antwort des Ziels nach `SPEC-135` (403, 404 auf eine Definition,
    übrige 4xx), nicht `CREDENTIALS_INVALID` und `TRANSPORT_NOT_SECURED` (`SPEC-137` Nr. 11 d)). Ein temporärer oder
    unbekannter Ausgang des Deaktivierens bricht den Versuch ab; der Entzug geht erst im nächsten Versuch, nach dem
    Lesen über `RECONCILING`. Ob `SPEC-137` Nr. 11 („kein Scheitern eines anderen Teils verhindert einen Entzug“) auch
    das Senden im selben Versuch verlangt, sagt die Spezifikation nicht.
18. Die Kopplung der Zeitgrenzen hält allein `Basiskomposition.keycloak`: `ProvisioningTargetBinding` und `copy`
    nehmen jeden Wert, und ein Connector über `ProvisioningTarget` gibt seine Zeitgrenzen nicht heraus (N-3).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md`
in `done/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): gilt nicht für den Entzug allein. Verlangt der Trust-Manager
  einen eigenen Baustein in `blf-security` oder eine Port-Deklaration, geht allein dieser Punkt in einen eigenen Slice
  (Kennung beim Koordinator); der Slice liefert den Entzug und das Schreibbudget trotzdem.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt die Konfiguration der Zielverbindung anders
  fest, als dieser Slice sie braucht.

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

- Eine zugesagte Grenze bleibt als verstellbarer Default stehen (`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`)
  — **Ausgang: weiter offen**, mit Register-Eintrag `evidence/slice-054.md` der Klasse. Entfallen ist, was der Slice
  baute: Der Connector nimmt keinen `SSLContext` mehr (Verifikation C1 bis C5 rot), Schreibbudget, Zeitgrenzen, Lease
  und Gruppengröße 500 folgen je einer Stelle (D1 bis D12 rot). Geblieben ist die Kopplung der Bindung an die
  Zeitgrenzen ihres Connectors: Das Pflichtfeld `timeouts` von `ProvisioningTargetBinding` hält kein Fall, mit einer
  Voreinstellung bleibt `make test` grün (Verifikation V-1, Mutation D13; §3 Nr. 3 und 18, Nachschau N-3). Das Risiko
  ist dort nicht entfallen. Heute gibt es allein die Bindung `keycloak`, und sie ist durch `BasiskompositionTest`
  gedeckt; die nächste Bindung (ein weiterer Connector) hat keinen Fall. Der Rückruf bleibt bei R-34 und `slice-083`.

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

**Vorbehalt:** Diese Notiz schrieb der Planner; er ist kein Reviewer seiner eigenen Notiz, und kein anderer Kontext hat
sie gelesen. Review (w2: [Report](../../../reviews/2026-12-02-slice-054.md),
[Nachschau](../../../reviews/2026-12-02-slice-054-nachschau.md)) und Verifikation (w1:
[Bericht](../../../reviews/2026-12-02-slice-054-verifikation.md), Stand `cecc254`) liegen vor.

**Ergebnis:** Die drei Liefer-Punkte sind bestätigt. Nach einer Abweisung sendet der Weg allein die Entzüge, ein
verlangtes Deaktivieren eingeschlossen; der Connector nimmt Vertrauensanker statt eines `SSLContext`; Schreibbudget,
Zeitgrenzen, Lease und Gruppengröße (500) folgen je einer Stelle. `make gates` Exit 0, die drei Durchstiche
(`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`) nach
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) auf `cecc254` gefahren, Exit 0.
Das Kästchen des dritten Liefer-Punkts ist gesetzt mit zwei Vorbehalten der Verifikation: V-1 (Kopplung, §6) und V-3
(„konfigurierbar“ heißt ein Parameter von Connector und Bindung, kein Schlüssel einer Konfiguration, §3 Nr. 3).

- **Was hat funktioniert:** Die Mutationsproben der Verifikation (A1 bis D12, je rot) belegen jede Zusage
  mit einem Fall.
  Die Probe vor dem Code zeigte, dass `connectTimeout` den Handshake umfasst. Der Plan nannte die Grenzen vorab
  (§3 „Benannt statt gebaut“); die Rückruf-Lücke bekam ihren Träger (R-34, `slice-083`) noch im Lauf.
- **Was ging anders als geplant:**
  - Die Reihenfolge Entzug vor Deaktivieren war falsch und fiel erst im Review auf (F-1, HIGH):
    `SPEC-220` Nr. 5 verlangt das Deaktivieren zuerst. Fall und `FakeTarget` hatten die falsche Folge festgelegt,
    §3 Nr. 11 führte sie als gegeben.
  - Die Korrektur öffnete N-2: Als Abweisung galt allein 403. Nach `SPEC-135` gilt jede dauerhafte Antwort (403, 400,
    übrige 4xx) außer `CREDENTIALS_INVALID` und `TRANSPORT_NOT_SECURED`; so steht es jetzt im Connector (§3 Nr. 17).
  - Der Hänger N-1 (ein Fall wartete 30 s unter Last) lag am Test-Handler, nicht am Connector: Er antwortete vor dem
    Lesen des Rumpfs, die nächste Anfrage lag in `SSLStreams` und blieb dem Dispatcher unsichtbar (§3 Nr. 16). Der
    eigene Thread-Pool allein half nicht; nach dem Lesen jeder Anfrage blieben 13 Läufe ohne Stocken, 3 davon unter
    Last (V-2). Das schließt ein seltenes Stocken nicht aus.
  - Die Kopplung der Zeitgrenzen hält allein `Basiskomposition.keycloak` (F-6, N-3); der erste Entwurf hatte einen
    Parameter `targetTimeouts` der Komposition, der entfiel.
- **Steering-Loop-Eintrag:** **Benannte Spec-Lücke:** `SPEC-137` Nr. 11 sagt nichts zum Deaktivieren mit
  vorübergehendem oder unbekanntem Ausgang (5xx, Zeitgrenze): Der Connector bricht den Versuch ab, der Entzug geht im
  nächsten Versuch nach dem Lesen über `RECONCILING`; ob Nr. 11 („kein Scheitern eines anderen Teils verhindert einen
  Entzug“) das Senden im selben Versuch verlangt, ist offen (§3 Nr. 17). Träger:
  [`slice-065`](../in-progress/slice-065-keycloak-ziel-fuehrt-alle-arten-der-zuordnung.md), dritter Liefer-Punkt
  (`SPEC-137` Nr. 11, neben N-M-1). Dazu die Beobachtungen unten: Ein Test, der die Anfrage nicht liest, hängt unter
  Last; ein Pflichtfeld ohne Fall bleibt Absicht, keine Zusage; ein Fall, der die Folge aus dem Plan übernimmt, hält
  einen Verstoß grün. Eine Regel ist mit diesem Slice nicht verkörpert worden, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-054.md`, kein Zähler gesetzt:
  - `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` (Kopplung der Bindung, V-1)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-3 bis F-6, V-1)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (N-1 bis N-3)
  - `BEO-ALL/flackernder-fall-unter-last` (neu; N-1, Ursache im Testserver)
  - `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (neu; F-1)
- **Folge-Slices:** [`slice-065`](../in-progress/slice-065-keycloak-ziel-fuehrt-alle-arten-der-zuordnung.md) (Spec-Lücke
  Deaktivieren, wartet auf `done/` dieses Slice) und
  [`slice-083`](../open/slice-083-rueckrufpruefung-des-keycloak-ziels.md) (Rückruf, R-34). Die Befunde F-8 bis F-12 sind
  in §3 Nr. 12 bis 16 benannt, sie bleiben INFO. Ohne Kennung: Wer die Zeitgrenzen eines weiteren Connectors an die
  Bindung koppelt (N-3, V-1), hat noch keinen Träger; die Aufnahme von `TargetTimeouts` in den Signaturstand (F-8) liegt
  bei `wave-002-ports` und dem Architect.
- **Carveouts:** [CO-006](../../carveouts/done/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) ist
  aufgelöst (alle drei Teile, Belege dort); in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md)
  sind R-10 und R-10b aufgelöst, R-34 bleibt.
- **Risiken aus §6:** weiter offen, im Register (siehe §6).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` als Risiko in §6;
sie ist der Anlass von N-2 und F-10.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
