# Slice slice-714: Zeitgrenze über den ganzen Aufruf am Keycloak-Connector

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle (Korrektur am Bestand, vor `slice-660`).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

**Berührte Spec-Stellen:** `SPEC-163` · `SPEC-135` (Zeilen zu Timeout, 5xx, Verbindungsabbruch und 401; Text der
Antwort)
· `SPEC-119` Nr. 3 (Fencing) · `SPEC-450` Nr. 6 b) · `SPEC-166` · gelesen: `SPEC-094`, `SPEC-162`, `SPEC-137` Nr. 11 c)
(2) und (3), `SPEC-220` Nr. 9 a) und g), `SPEC-365` Nr. 3, `SPEC-542` Anm. 10 Nr. 6 und Nr. 7

**Verantwortlich:** Claude (Implementer), Zweig slice-714.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Kein Aufruf des Keycloak-Connectors dauert länger als die Zeitgrenze aus `SPEC-163`, auch wenn das Ziel nach
den Kopfzeilen keinen oder nur noch tröpfelnden Text sendet. Der Ablauf vor den Kopfzeilen ergibt schreibend den
unbekannten Ausgang; fehlt beim Lesen oder am Token der Text, ist es der vorübergehende Fehler. Vor jedem schreibenden
Aufruf holt der Connector den Schreibentscheid ein, auch vor dem zweiten Senden nach 401.

**Herkunft:** Nachschau im Review zu
[slice-680](../done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md), F-5 (MEDIUM). Am
Stand der Basis setzt der Connector die Zeitgrenze an der Anfrage; der HTTP-Client der Plattform hält sie bis zu den
Kopfzeilen. Den Text liest der Connector danach ohne Frist. Bei einer Zeitgrenze von 1 s endete der Aufruf erst nach
8 s, als der Server die Verbindung schloss.

**Folge:** Der Worker hängt an diesem Aufruf und bearbeitet solange nichts anderes, auch keinen Entzug. Ein Ziel, das
die Verbindung offen hält, hält ihn unbegrenzt.

Das [Startreview](../../../reviews/2026-12-23-plan-slice-714-review.md) fand eine zweite Stelle (F-4): Nach einem 401
auf einen schreibenden Aufruf holt der Connector ein neues Token und sendet erneut, ohne `beforeWrite` zu rufen. Eine
neue Sollversion oder eine Ausnehmung aus dieser Zeit bleibt unbemerkt. `SPEC-119` Nr. 3 und `SPEC-450` Nr. 6 b)
verlangen den Ruf vor jedem schreibenden Aufruf.

**Andere Aufrufe des Produkts,** geprüft am 2026-12-23: `KeycloakTarget.kt` ist die einzige Stelle im Hauptcode, die
über HTTP aufruft. Der Tresor liegt in PostgreSQL. Persistenz und Archiv sprechen JDBC, das Archiv mit eigener
Zeitgrenze am Socket. Weitere Connectoren, Quellen und der Abruf von Signaturschlüsseln sind noch nicht gebaut.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Vertragsfall im Testkit für jeden Connector — sinnvoll, aber kein Fall der Spezifikation verlangt ihn; der
  Vorschlag dazu liegt beim Operator (§6).
- Fristen der JDBC-Aufrufe — `SPEC-163` gilt für Aufrufe an ein Zielsystem.
- `Retry-After` im Worker nach `STOPPED` —
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-71).
- Änderung an `TargetTimeouts` oder am Schreibbudget — beide nennen die richtigen Werte; allein der Connector hält einen
  davon nicht ein.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Eine Frist je Aufruf:** Sie beginnt mit dem Senden und endet mit dem letzten Byte der Antwort, für die Admin API
      und den Token-Endpunkt. Z-2 bis Z-4, Z-7 und Z-8 sind grün, ihre Mutationen rot.
- [x] **Ausgang nach dem Status:** Nach vollständigen Kopfzeilen bestimmt der Status das Ergebnis, ohne Warten auf den
      Text; allein eine 2xx beim Lesen und am Token braucht ihn, ohne ihn ist das Ergebnis `RETRYABLE`, auch im
      Selbsttest. Z-1 bis Z-6 und Z-9 sind grün, ihre Mutationen rot.
- [x] **Schreibentscheid vor dem zweiten Senden:** Nach 401 auf einen schreibenden Aufruf ruft der Connector
      `beforeWrite` erneut, nach dem neuen Token und vor dem Senden; bei `STOP` liefert er `STOPPED`. Z-10 bis Z-12 sind
      grün, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [x] Rot vor Grün: Z-1 bis Z-8 ohne die Gegenprobe in Z-7 und die Unterbrechung in Z-8 sowie Z-10 bis Z-12 laufen
      zuerst gegen den unveränderten Hauptquelltext und sind rot; einen hängenden Aufruf bricht der Test nach einer
      eigenen Obergrenze ab. Die Gegenprobe, die Unterbrechung, Z-9 und Z-13 sind dort schon grün. §7 nennt Commit und
      Ausgabe.
- [x] Bestand: Kein Fall entfällt oder zieht um (`make umzugsbilanz`). Die Fälle zu Zeitgrenze, Rang (K-1 bis K-11 aus
      slice-680), Größe des Texts und TLS bleiben grün; angepasst wird allein die Zahl der Rufe von
      `beforeWrite` nach 401.
- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] Tags: Jeder neue Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, die Matrix ist nach dem letzten Merge von `main` neu erzeugt.
- [x] `make port-signaturen-check` zeigt den Signaturstand unverändert.
- [x] Integration (`SPEC-542` Anm. 10 Nr. 6 a)): Die Hauptquelle des Connectors ändert sich, sein Integrationsstempel
      wird ungültig. Der Implementer fährt `make integration-test` am Stand der Verifikation und committet die Stempel;
      `make stempel-check` nennt danach keine Einheit ohne gültigen Stempel.
- [x] E2E (`SPEC-542` Anm. 10 Nr. 7): Der Diff ändert nach §3 keinen Auslöser. §7 belegt es mit `git diff --name-only`
      gegen `main`; kommt doch einer hinzu, laufen alle E2E-Targets.
- [x] `make gates` grün: Exit 0 auf `faf5768a3`; der Lauf auf `main` steht aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Doku: Kein öffentlicher Vertrag ändert sich; das KDoc von `KeycloakTarget` und `Transport` nennt die Frist über
      den ganzen Aufruf.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/Transport.kt` | neu | Ein HTTP-Aufruf mit einer Frist über Senden, Kopfzeilen und Text (eigene Datei, weil die Klasse in `KeycloakTarget.kt` sonst über die Zeilengrenze von `solid-check` wächst). Ein Empfänger sieht den Status mit den Kopfzeilen: Den Text sammelt er allein bei 2xx auf einen lesenden Aufruf und am Token, bis `MAX_BODY`; sonst ist die Antwort sofort da, und ein angekündigter Text wird abgebrochen. Beim Ablauf und bei einer Unterbrechung bricht er den Aufruf in einem eigenen Thread ab: Das Schließen der Verbindung wartet auf eine laufende Prüfung im TLS-Handshake. Die Einordnung der Ausnahmen bleibt |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | Jeder schreibende Aufruf geht über eine Stelle (`Call.write`), die vor jedem Senden den Schreibentscheid einholt, auch vor dem zweiten nach 401; `STOP` endet mit `STOPPED`. Die Rufe an den einzelnen Stellen entfallen |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/Grants.kt` | update | Die Schnittstelle `Admin` liest nur (`get`); schreiben kann allein `Call.write` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetDeadlineTest.kt` | neu | Z-1 bis Z-15 |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TargetTestBase.kt` | update | Der Testserver sendet Kopfzeilen und hält den Text an, sendet ihn tröpfelnd oder verspätet, bricht mitten darin ab und meldet, dass der Client die Verbindung geschlossen hat; das Tempo gibt `ContractClock.wall()` vor, weil der Connector seine Frist auf der Wanduhr misst |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel allein aus den Läufen |

Träger ist der Connector gegen seinen Testserver in `make test`, mit einer kurzen Zeitgrenze aus `TargetTimeouts`. Die
Fälle prüfen eine Obergrenze der Dauer mit Abstand, nie eine genaue Dauer.

| Zelle | Eingang | Erwartung | Rote Mutation |
|---|---|---|---|
| Z-1 Schreiben mit 200, Text bleibt aus | Entzug: Kopfzeilen mit 200 und angekündigter Länge, danach nichts | Ende deutlich vor der Zeitgrenze, angenommen; die neue Zuordnung folgt | Connector wartet auf den Text; Ergebnis ist `OUTCOME_UNKNOWN` |
| Z-2 Text tröpfelt | Lesen mit 200, je ein Byte in kurzen Abständen, ohne Ende | Ende innerhalb der Obergrenze, `RETRYABLE` | Frist beginnt mit jedem Byte neu |
| Z-3 Lesen mit 200, Text bleibt aus | Je ein Lauf: Suche des Benutzers, Zuordnungen, erster Aufruf des Selbsttests | `readState` endet innerhalb der Obergrenze mit `RETRYABLE`, ohne Treffer; kein schreibender Aufruf. Selbsttest ebenso, nicht `INSUFFICIENT_RIGHTS` | Frist endet mit den Kopfzeilen; Ablauf beim Lesen ist `OUTCOME_UNKNOWN` oder `PERMANENT`; Ablauf im Selbsttest ist `INSUFFICIENT_RIGHTS` |
| Z-4 Token mit 200, Text bleibt aus | Beim ersten Token und, eigener Lauf, bei der Erneuerung nach 401 auf einen Entzug | `RETRYABLE`, kein Aufruf der Admin API mit diesem Token | Frist gilt allein für die Admin API; Ablauf am Token ist `CREDENTIALS_INVALID`; Ablauf bei der Erneuerung ist `OUTCOME_UNKNOWN` |
| Z-5 Status ohne Text | Entzug und, eigener Lauf, Lesen mit 401, 403, 429 und 503, die letzten zwei mit `Retry-After`; Text bleibt aus | Ende deutlich vor der Zeitgrenze. 401: neues Token und Wiederholung. 403: `INSUFFICIENT_RIGHTS`, beim Entzug in `rejectedRevocations`. 429: `RETRYABLE`. 503: beim Entzug `OUTCOME_UNKNOWN`, beim Lesen `RETRYABLE`. 429 und 503 mit ihrem `Retry-After` | Fehlender Text macht den Ausgang unbekannt; `Retry-After` geht verloren |
| Z-6 Anlage | 201 mit `Location`, Text bleibt aus | Kennung über `recordDelivered` gemeldet, kein zweites Anlegen | Anlage gilt als unbekannt |
| Z-7 Eine Frist für beide Teile | Lesen mit 200: Kopfzeilen nach gut der halben Frist, vollständiger Text erst nach einer weiteren guten Hälfte. Gegenprobe: beides zusammen innerhalb der Frist | Ablauf, `RETRYABLE`; Gegenprobe gelesen | Text erhält eine eigene, volle Frist |
| Z-8 Nach dem Ende | Derselbe Connector ruft nach dem Ablauf aus Z-3 und, eigener Lauf, nach Z-1 erneut auf. Eigener Lauf: Der Thread wird unterbrochen, während beim Lesen der Text aussteht. Ablauf im TLS-Handshake: Bestand (`KeycloakTargetRevocationTest`, Statusdienst antwortet nach der Zeitgrenze des Aufrufs) | Der Server sieht die Verbindung geschlossen, der nächste Aufruf gelingt. Unterbrechung: sofortiges Ende mit `RETRYABLE`, sie bleibt gesetzt | Verbindung bleibt offen; Unterbrechung geht verloren; der rufende Thread wartet auf das Schließen der Verbindung |
| Z-9 Abbruch im Text | Der Server schließt nach den Kopfzeilen und einem Teil des Texts, je ein Lauf mit 200: Lesen, erster Aufruf des Selbsttests, Token. Eigener Fall: mitten im Text am Token ein ungültiger TLS-Satz, je ein Lauf mit angekündigter Länge, in Stücken und bis zum Ende der Verbindung | `RETRYABLE`, nicht `INSUFFICIENT_RIGHTS` im Selbsttest | Unvollständiger Text gilt als `OPERATION_REJECTED`, im Selbsttest als `INSUFFICIENT_RIGHTS`, am Token als `CREDENTIALS_INVALID`; ein TLS-Fehler gilt an jeder Stelle der Ursachenkette als `TRANSPORT_NOT_SECURED` |
| Z-10 `STOP` vor dem zweiten Senden | Ein schreibender Aufruf erhält 401, der zweite Ruf von `beforeWrite` liefert `STOP`; je ein Lauf: Entzug, Deaktivieren, Aktivieren, Anlage, neue Zuordnung | Reihenfolge 401, neues Token, `beforeWrite`; kein zweites Senden, kein weiterer schreibender Aufruf; `STOPPED` ohne `failure` | Zweites Senden ohne Rückfrage; Rückfrage vor dem Token |
| Z-11 Wie Z-10 nach unbekanntem Ausgang | Deaktivieren 503, danach Entzug mit 401; `beforeWrite` liefert vor dem zweiten Senden `STOP` | `STOPPED`, `failure` nennt `OUTCOME_UNKNOWN` | `failure` bleibt leer |
| Z-12 `PROCEED` vor dem zweiten Senden | Entzug erhält 401, danach 204 | Zwei Rufe von `beforeWrite`, zwei Aufrufe am Ziel, angenommen. Ein lesender Aufruf mit 401 ruft `beforeWrite` nicht | Zweites Senden ohne Rückfrage; Rückfrage auch beim Lesen |
| Z-13 Antwort ohne Text | Deaktivieren und zwei Entzüge nacheinander, je ein Lauf mit 204 und mit 200 der Länge 0 | Alle gehen über dieselbe Verbindung | Der Connector schließt nach jeder Antwort auf einen schreibenden Aufruf |
| Z-14 Text über 4 MiB | Lesen mit 200, der Server sendet ohne Ende große Stücke | `OPERATION_REJECTED`, der Server sieht die Verbindung geschlossen | Der Connector holt den Text weiter |
| Z-15 `STOP` nach einer Anlage | Anlage mit 201, `STOP` vor dem Aktivieren | `STOPPED` mit der Kennung, kein weiterer schreibender Aufruf | Kennung fehlt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-163`: Budget je Aufruf an das Zielsystem, samt Text | Z-2 bis Z-4, Z-7; Ausbleiben der Kopfzeilen im Bestand |
| `SPEC-135`: Timeout und Verbindungsabbruch bei schreibendem Aufruf | Bestand (`KeycloakTargetKindsTest`, ausbleibende Kopfzeilen) |
| `SPEC-135`: Timeout und Verbindungsabbruch bei lesendem Aufruf | Z-2, Z-3, Z-7, Z-9; ohne Kopfzeilen im Bestand |
| `SPEC-135`, Text der Antwort: Klasse nach dem Status, ohne Warten auf den Text | Z-1, Z-5, Z-6 |
| `SPEC-135`, Text der Antwort: 2xx beim Lesen und am Token braucht ihn vollständig | Z-2, Z-3, Z-4, Z-7, Z-9 |
| `SPEC-135`, Text der Antwort: keine nicht lesbare Antwort nach `SPEC-220` Nr. 9 g) | Z-3 und Z-9 im Selbsttest |
| `SPEC-135`, Text der Antwort: am Token immer die Zeile für einen lesenden Aufruf | Z-4, Z-9; ohne Kopfzeilen im Bestand |
| `SPEC-135`: 401, einmalige Erneuerung und Wiederholung | Z-5, Z-12; erneut 401 im Bestand (K-9) |
| `SPEC-162`: Budget für den Verbindungsaufbau | unverändert, Bestand |
| `SPEC-119` Nr. 3: Prüfung vor jedem schreibenden Aufruf | Z-10 bis Z-12; der einzelne Aufruf hält das Budget ein, das die Prüfung voraussetzt (Z-7) |
| `SPEC-450` Nr. 6 b): `beforeWrite` vor jedem schreibenden Aufruf; `STOPPED`, nach unbekanntem Ausgang mit `failure` | Z-10 bis Z-12; Z-11 |
| `SPEC-137` Nr. 11 c) (2) und (3): übrige Entzüge, Rang | Bestand (K-1 bis K-9); Z-11 |
| `SPEC-166`: `Retry-After` jeder Antwort | Z-5 |
| `SPEC-365` Nr. 3: Nachweis vor der Anlage, gelieferte Kennung | Bestand; Z-6 |
| Fitness Function von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) | Vertragsfälle je Connector: Bestand in `make contract-test`, unverändert; ein eigener Fall nach dem Entscheid in §6. Die übrigen Zeilen betreffen Architekturregeln, E2E und Berichte, die der Slice nicht ändert |
| Fitness Function von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | Läufe nach §2; kein eigener Fall |

**Zustandsraum:**

| Achse | Stände |
|---|---|
| Aufruf | schreibend (Deaktivieren, Entzug, Anlage) · lesend · Selbsttest · Token · Token nach 401 |
| Antwort | keine Kopfzeilen (Bestand) · Kopfzeilen ohne Text · tröpfelnder Text · verspätet vollständig · mitten im Text abgebrochen (Z-9) · rechtzeitig vollständig |
| Status bei unvollständigem Text | 2xx schreibend (Z-1, Z-6) · 2xx lesend und am Token (Z-3, Z-4) · 401 · 403 · 429 · 503 (Z-5) |
| Zweiter Schreibentscheid nach 401 | `PROCEED` (Z-12) · `STOP` (Z-10) · `STOP` nach unbekanntem Ausgang (Z-11) |
| Ende | Ablauf · Unterbrechung · Abbruch durch den Server vor den Kopfzeilen (Bestand) und im Text (Z-9) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`):
[slice-680](../done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md) liegt in `done/`. Das
[Startreview](../../../reviews/2026-12-23-plan-slice-714-review.md) hat den Plan gelesen; F-1 bis F-4 sind eingetragen,
und der Absatz „Text der Antwort“ in `SPEC-135` liegt auf `main`.

**Start** (`next` → `in-progress`): Der Operator hat den Bau freigegeben, und kein Slice in `in-progress/` nennt in §3
den Keycloak-Connector.

**Bindung nach außen:** in `done/`, bevor
[slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) beginnt. Der Connector bleibt beim
Umzug, und
sein Adapter übernimmt den Ausgang unverändert; nichts wird doppelt gebaut.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der HTTP-Client der Plattform lässt sich nach dem Ablauf nicht
  sicher abbrechen (Z-8), und der Connector bräuchte einen anderen; dann trägt ein eigener Slice den Wechsel.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- **Vertragsfall für jeden Connector:** Den Fehler kann jeder Connector mit Netzaufruf haben, und weder `TGT-CT-*` noch
  `PTC-CT-*` prüft ihn. Der Architect schlägt dafür den Fall `PTC-CT-28` vor; der Entscheid liegt beim Operator. Auf den
  Start hier hat er keinen Einfluss. — **Ausgang:** eingetreten als Lücke und geschlossen: `PTC-CT-28` steht auf
  `main` in `SPEC-682` Nr. 2, die Zusage dazu in `SPEC-678` Nr. 1. Ihn bauen
  [slice-716](../open/slice-716-zeitgrenze-und-lease-je-zielaufruf.md) (Testkit) und
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (Lauf am Keycloak-Connector, ZG-8).
- Dass der HTTP-Client der Plattform die Zeitgrenze mit den Kopfzeilen enden lässt, kann sich mit der Laufzeit ändern.
  Die Fälle laufen in `make test` auf jeder Laufzeit der Testeinheit; der Connector hält die Frist selbst. —
  **Ausgang:** entfallen; die Frist hängt nicht mehr an der Plattform, und die Fälle sind auf JDK 21 und 25 grün.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Closure, 2026-12-24.** Kein Aufruf des Keycloak-Connectors dauert länger als die Zeitgrenze, auch wenn das Ziel den
Text der Antwort nicht oder nur tröpfelnd sendet. Vor jedem schreibenden Senden holt der Connector den Schreibentscheid
ein, auch vor dem zweiten nach 401.

- **Was hat funktioniert:** Das Startreview fand vor dem Bau die zweite Stelle, das erneute Senden nach 401 ohne
  Schreibentscheid. Rot vor Grün zeigte den hängenden Aufruf an sieben Zellen.
- **Was ging anders als geplant:**
  - Der Abbruch wartete selbst auf den TLS-Handshake. Ein Bestandsfall fand es; der Abbruch läuft jetzt in einem eigenen
    Thread („Im Bau gefunden“ unten).
  - Der Aufruf bekam eine eigene Klasse `Transport`, und schreiben kann nur noch eine Stelle (`Call.write`).
- **Berichte:** [Startreview](../../../reviews/2026-12-23-plan-slice-714-review.md), F-1 bis F-4 eingetragen.
  [Review](../../../reviews/2026-12-24-slice-714-review.md): 2 LOW, 1 INFO, nicht merge-blockierend.
  [Verifikation](../../../reviews/2026-12-24-slice-714-verifikation.md): bestätigt, 1 INFO.
  F-1, F-2 und V-1 sind behoben
  („Nach Review und Verifikation“ unten).
- **Finding-Klassen:**
  - Kommentar sagt mehr als der Code (F-1): behoben.
  - Zeitabhängiger Fall (F-2): behoben, die Zeitgrenze der Fälle ist 3 s. Ein roter Lauf ist nicht bekannt.
  - Verhalten beim Beenden (F-3): Bestand, bleibt. Eine Unterbrechung beendet die übrigen Entzüge nicht. Ihr Ausgang ist
    unbekannt, und der nächste Versuch liest zuerst; das entspricht `SPEC-135`.
- **Verbindungsaufbau:** Er zählt in die 30 s. Das Review hält das für `iam` für richtig: Der Aufruf endet nie
  später als
  die Summe von 35 s, mit der der Schreibentscheid rechnet, und der Aufbau hat seine eigene Grenze von 5 s.
- **Lerneintrag, benannte Spec-Lücke:** Die Spezifikation begrenzte den Aufruf am Ziel, sagte aber nicht, dass der Text
  der Antwort dazugehört, und kein Vertragsfall prüfte es. Deshalb hielt der Fehler durch Bau und Vertragstest.
  Geschlossen auf `main`: `SPEC-135` „Text der Antwort“, `SPEC-678` Nr. 1 „Zeitgrenze“ und `PTC-CT-28` für jeden
  Connector.
- **Beobachtungs-Register:** Belege zu
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-714.md) (F-1),
  [Fall unter Last](../observations/BEO-ALL/flackernder-fall-unter-last/evidence/slice-714.md) (F-2) und
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-714.md) (V-1).
  Der Stand zu
  [Frist über einen Teil des Weges](../observations/BEO-ALL/frist-deckt-nur-einen-teil-des-weges/state.md)
  nennt die Behebung. F-3 ohne
  Eintrag, weil das Verhalten der Spezifikation entspricht.
- **Offen mit Träger:** Die Hülle um den TLS-Fehler in `NeededText.onError` (`Transport.kt`) hat über HTTP/1.1 keine
  Wirkung; ohne sie bleibt jeder Fall grün. `slice-717` baut dort das TLS-Profil und entscheidet, ob sie entfällt.
- **Ausstehend:** `make gates` auf `main`, nach dem Merge und vor dem Push.
- **Risiken aus §6:** eines eingetreten und geschlossen, eines entfallen; Begründung dort.

### Belege des Baus

**Rot vor Grün:** Commit `edc4dc93c` trägt die Fälle bei unverändertem Hauptquelltext; dort sind 12 der 15 Fälle von
`KeycloakTargetDeadlineTest` rot. Grün sind wie erwartet die Unterbrechung aus Z-8, Z-9 und Z-13:

| Zelle | Ausgabe |
|---|---|
| Z-1 bis Z-6, Z-8 | „execution timed out after 10000 ms“, je Fall: Der Aufruf hängt am Text |
| Z-7 | „beide Teile zusammen über der Zeitgrenze ==> expected: <…RETRYABLE…> but was: <null>“ |
| Z-10, Z-11 | „401, neues Token, beforeWrite ==> expected: <[DELETE …, TOKEN]> but was: <[TOKEN, DELETE …]>“ |
| Z-12 | „expected: <5> but was: <4>“ |

**Im Bau gefunden:** Der Abbruch im rufenden Thread wartete auf die Abfrage des Statusdienstes im TLS-Handshake; bei
einer Zeitgrenze von 1 s endete der Aufruf nach 30 s. Rot war der Bestandsfall „ein Statusdienst, der nach der
Zeitgrenze des Aufrufs antwortet, endet vorübergehend“; ein Stackabzug zeigte die Stelle. Der Abbruch läuft jetzt in
einem eigenen Thread.

**Mutationen:** in Wegwerfkopien auf dem Code von `e98543390`, die mit † auf `b6213adb8`; dazwischen entfiel in
`Transport.kt` allein eine wirkungslose Bedingung für 204. Alle sind rot, je mit diesen Fällen aus
`KeycloakTargetDeadlineTest`:

| Mutation | Rote Fälle, neben weiteren |
|---|---|
| Z-1: wartet auf den Text; 200 ohne Text ist unbekannt | „ein Entzug mit 200 wartet nicht auf den Text“ |
| Z-2: Frist beginnt mit jedem Stück neu | „ein tröpfelnder Text verlängert die Zeitgrenze nicht“ |
| Z-3: Frist endet mit den Kopfzeilen; Ablauf beim Lesen ist unbekannt oder dauerhaft; im Selbsttest `INSUFFICIENT_RIGHTS` | „bleibt der Text beim Lesen aus …“ |
| Z-4: Frist allein für die Admin API; Ablauf ist `CREDENTIALS_INVALID`; bei der Erneuerung unbekannt † | „bleibt der Text am Token aus …“ |
| Z-5: fehlender Text macht den Ausgang unbekannt; Lesen wartet bei jedem Status; `Retry-After` geht verloren † | „ohne Text bestimmt der Status den Ausgang“ |
| Z-6: Anlage ohne Text ist unbekannt | „die Anlage meldet die Kennung ohne Text“ |
| Z-7: Text erhält eine eigene Frist | „Kopfzeilen und Text teilen sich eine Zeitgrenze“ |
| Z-8: kein Abbruch nach dem Ablauf; Text eines Entzugs wird nicht abgebrochen | „nach dem Ablauf ist die Verbindung geschlossen …“; „nach einem Entzug ohne Text ist die Verbindung geschlossen …“ |
| Z-8: Unterbrechung geht verloren | „eine Unterbrechung beim Warten auf den Text …“ |
| Z-8: Abbruch im rufenden Thread | „ein Statusdienst, der nach der Zeitgrenze des Aufrufs antwortet …“ (`KeycloakTargetRevocationTest`) |
| Z-9: unvollständiger Text gilt als vollständig; im Selbsttest `INSUFFICIENT_RIGHTS`; am Token `CREDENTIALS_INVALID` | „reißt der Text ab, ist der Fehler vorübergehend“ |
| Z-10, Z-12: zweites Senden ohne Rückfrage | „STOP vor dem zweiten Senden nach 401 …“; „PROCEED vor dem zweiten Senden …“ |
| Z-10: Rückfrage vor dem Token | „STOP vor dem zweiten Senden nach 401 …“ |
| Z-11: `failure` bleibt leer | „STOP vor dem zweiten Senden nennt einen früheren unbekannten Ausgang“ |
| Z-12: Rückfrage auch beim Lesen | „PROCEED vor dem zweiten Senden …“ |
| Z-13: schließt nach jeder Antwort auf einen schreibenden Aufruf † | „eine Antwort ohne Text behält die Verbindung“; mit 204 allein blieb sie grün, deshalb der Lauf mit 200 der Länge 0 |

**Nach Review und Verifikation:** F-1 ist im KDoc von `Transport` behoben. Nach F-2 hat der Connector der Fälle 3 s
Zeitgrenze, die beiden Teile in Z-7 dauern je 1,8 s; Ausgaben oben stammen aus der Fassung mit 1 s. Zu V-1 kamen drei
Fälle hinzu, je mit roter Mutation (b und c auf `19b044188`, a auf `c7b298bad`):

| Zelle | Mutation | Roter Fall |
|---|---|---|
| Z-9, TLS-Fehler im Text (a) | ein TLS-Fehler gilt an jeder Stelle der Ursachenkette als `TRANSPORT_NOT_SECURED` | „ein TLS-Fehler mitten im Text ist vorübergehend“ |
| Z-14 (b) | der Text über der Grenze wird weiter geholt | „einen zu langen Text holt der Connector nicht weiter“ |
| Z-15 (c) | `STOPPED` ohne Kennung | „STOP nach einer gelungenen Anlage nennt die Kennung“ |

Zu (a): Ohne die Hülle in `NeededText.onError` bleibt der Fall grün. Über HTTP/1.1, das der Connector festlegt, hüllt
die Plattform den TLS-Fehler in jeder Form der Länge selbst in eine `IOException`.

**Läufe:** `make test`, `make contract-test`, `make integration-test` und `make spec-abdeckung` mit Exit 0 auf
`c7b298bad`, nach dem Merge von `main` (`22f765019`). `make gates` lief mit Exit 0 auf
`faf5768a3`, zuvor vor dem Merge auf `44a7ffed5`. Zwischen `c7b298bad` und `faf5768a3` ändern sich allein dieser Plan,
die Matrix und `stempel/`.

**E2E:** `git diff --name-only 22f765019` nennt allein den Connector, diesen Plan, die beiden Berichte, die
Abdeckungsmatrix und `stempel/`;
kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
