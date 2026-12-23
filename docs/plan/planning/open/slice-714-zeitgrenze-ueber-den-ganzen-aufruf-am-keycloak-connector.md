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

**Berührte Spec-Stellen:** `SPEC-163` · `SPEC-135` (Zeilen zu Timeout, 5xx und Verbindungsabbruch) · gelesen:
`SPEC-094`, `SPEC-162`, `SPEC-166`, `SPEC-119` Nr. 3 (Fencing), `SPEC-137` Nr. 11 c) (2) und (3), `SPEC-365` Nr. 3,
`SPEC-542` Anm. 10 Nr. 6 und Nr. 7

**Verantwortlich:** offen.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Kein Aufruf des Keycloak-Connectors dauert länger als die Zeitgrenze aus `SPEC-163`, auch wenn das Ziel nach
den Kopfzeilen keinen oder nur noch tröpfelnden Text sendet. Der Ablauf ergibt bei einem schreibenden Aufruf den
unbekannten Ausgang, beim Lesen und am Token den vorübergehenden Fehler.

**Herkunft:** Nachschau im Review zu
[slice-680](../in-progress/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md), F-5 (MEDIUM). `transmit` in
`KeycloakTarget.kt` setzt die Zeitgrenze an der Anfrage; der HTTP-Client der Plattform hält sie bis zu den Kopfzeilen.
Den Text liest `transmit` danach ohne Frist. Bei einer Zeitgrenze von 1 s endete der Aufruf erst nach 8 s, als der
Server die Verbindung schloss.

**Folge:** Der Worker hängt an diesem Aufruf und bearbeitet solange nichts anderes, auch keinen Entzug. Ein Ziel, das
die Verbindung offen hält, hält ihn unbegrenzt.

**Andere Aufrufe des Produkts,** geprüft am 2026-12-23: `KeycloakTarget.kt` ist die einzige Stelle im Hauptcode, die
über HTTP aufruft. Der Tresor liegt in PostgreSQL. Persistenz und Archiv sprechen JDBC, das Archiv mit eigener
Zeitgrenze am Socket. Weitere Connectoren, Quellen und der Abruf von Signaturschlüsseln sind noch nicht gebaut.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Vertragsfall im Testkit für jeden Connector — sinnvoll, aber kein Fall der Spezifikation verlangt ihn; erst
  entscheidet der Architect (§6).
- Fristen der JDBC-Aufrufe — `SPEC-163` gilt für Aufrufe an ein Zielsystem.
- `Retry-After` im Worker nach `STOPPED` —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-71).
- Änderung an `TargetTimeouts` oder am Schreibbudget — beide nennen die richtigen Werte; allein der Connector hält einen
  davon nicht ein.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Eine Frist je Aufruf:** Sie beginnt mit dem Senden und endet mit dem letzten Byte der Antwort, für die Admin API
      und den Token-Endpunkt. Z-1, Z-2, Z-7 und Z-8 sind grün, ihre Mutationen rot.
- [ ] **Ausgang beim Ablauf:** schreibend `OUTCOME_UNKNOWN`, lesend und am Token `RETRYABLE`, gleich welchen Status die
      Kopfzeilen nannten. Z-1 und Z-3 bis Z-6 sind grün, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Rot vor Grün: Z-1 bis Z-6 laufen zuerst gegen den unveränderten Hauptquelltext; der Test bricht den hängenden
      Aufruf nach einer eigenen Obergrenze ab und ist rot. §7 nennt Commit und Ausgabe.
- [ ] Bestand: Kein Fall entfällt oder zieht um (`make umzugsbilanz`). Die Fälle zu Zeitgrenze, Rang (K-1 bis K-11 aus
      slice-680), Größe des Texts und TLS bleiben unverändert grün.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, die Matrix ist nach dem letzten Merge von `main` neu erzeugt.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert.
- [ ] Integration (`SPEC-542` Anm. 10 Nr. 6 a)): Die Hauptquelle des Connectors ändert sich, sein Integrationsstempel
      wird ungültig. Der Implementer fährt `make integration-test` am Stand der Verifikation und committet die Stempel;
      `make stempel-check` nennt danach keine Einheit ohne gültigen Stempel.
- [ ] E2E (`SPEC-542` Anm. 10 Nr. 7): Der Diff ändert nach §3 keinen Auslöser. §7 belegt es mit `git diff --name-only`
      gegen `main`; kommt doch einer hinzu, laufen alle E2E-Targets.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku: Kein öffentlicher Vertrag ändert sich; das KDoc von `KeycloakTarget` und `transmit` nennt die Frist über den
      ganzen Aufruf.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | `transmit`: eine Frist über Senden, Kopfzeilen und Text; beim Ablauf bricht er den Aufruf ab und schließt die Verbindung. Grenze `MAX_BODY`, Rang des Status und Einordnung der Ausnahmen bleiben |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetDeadlineTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Z-1 bis Z-8 |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TargetTestBase.kt` | update | Der Testserver sendet Kopfzeilen und hält den Text an, sendet ihn tröpfelnd oder verspätet und meldet, dass der Client die Verbindung geschlossen hat |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel allein aus den Läufen |

Träger ist der Connector gegen seinen Testserver in `make test`, mit einer kurzen Zeitgrenze aus `TargetTimeouts`. Die
Fälle prüfen eine Obergrenze der Dauer mit Abstand, nie eine genaue Dauer.

| Zelle | Eingang | Erwartung | Rote Mutation |
|---|---|---|---|
| Z-1 Schreiben, Text bleibt aus | Deaktivieren: Kopfzeilen mit 200 und angekündigter Länge, danach nichts; ein weiterer Entzug steht an | Ende innerhalb der Obergrenze, `OUTCOME_UNKNOWN`; der weitere Entzug geht noch hinaus, neue Rechte nicht | Frist endet mit den Kopfzeilen; Ablauf beim Schreiben ist `RETRYABLE` |
| Z-2 Text tröpfelt | Wie Z-1, der Server sendet in kurzen Abständen je ein Byte, ohne zu enden | wie Z-1 | Frist beginnt mit jedem Byte neu |
| Z-3 Lesen | Je ein Lauf: Suche des Benutzers, Zuordnungen, erster Aufruf des Selbsttests; Text bleibt aus | `readState` endet mit `RETRYABLE`, ohne Treffer; kein schreibender Aufruf | Ablauf beim Lesen ist `OUTCOME_UNKNOWN` oder `PERMANENT` |
| Z-4 Token | Text bleibt aus beim ersten Token und, eigener Lauf, bei der Erneuerung nach 401 auf einen Entzug | `RETRYABLE`, kein Aufruf der Admin API mit diesem Token | Frist gilt allein für die Admin API; Ablauf am Token ist `CREDENTIALS_INVALID` |
| Z-5 Status ohne vollständigen Text | Entzug mit Kopfzeilen 401, 403, 429 und 503, die letzten zwei mit `Retry-After`; Text bleibt aus | Je `OUTCOME_UNKNOWN` ohne `retryAfter`; `rejectedRevocations` leer, kein neues Token | Status der unvollständigen Antwort zählt |
| Z-6 Anlage | 201 mit `Location`, Text bleibt aus; danach Wiederholung | `OUTCOME_UNKNOWN`, Kennzeichen vorher über `recordCreation` gemeldet; die Wiederholung findet das Objekt, kein zweites entsteht | Anlage gilt als angenommen; Wiederholung legt erneut an |
| Z-7 Eine Frist für beide Teile | Kopfzeilen nach gut der halben Frist, vollständiger Text erst nach einer weiteren guten Hälfte. Gegenprobe: beides zusammen innerhalb der Frist | Ablauf; Gegenprobe angenommen | Text erhält eine eigene, volle Frist |
| Z-8 Nach dem Ablauf | Derselbe Connector ruft nach Z-1 erneut auf. Eigener Lauf: Der Thread wird unterbrochen, während der Text aussteht | Der Server sieht die Verbindung geschlossen, der nächste Aufruf gelingt. Unterbrechung: sofortiges Ende, Klasse wie beim Ablauf, Unterbrechung bleibt gesetzt | Verbindung bleibt offen; Unterbrechung geht verloren |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-163`: Budget je Aufruf an das Zielsystem | Z-1 bis Z-4, Z-7; Ausbleiben der Kopfzeilen im Bestand |
| `SPEC-135`: Timeout bei schreibendem Aufruf | Z-1, Z-2, Z-5, Z-6 |
| `SPEC-135`: Timeout bei lesendem Aufruf | Z-3, Z-4 |
| `SPEC-135`: Klasse je Antwort nach ihrem Status | Z-5 als Abgrenzung; vollständige Antworten im Bestand (K-11) |
| `SPEC-162`: Budget für den Verbindungsaufbau | unverändert, Bestand |
| `SPEC-119` Nr. 3: Lease für Verbindungsaufbau und Aufruf vor jedem Schreiben | unverändert; der Aufruf hält mit Z-1 und Z-7 das Budget ein, das die Prüfung voraussetzt |
| `SPEC-137` Nr. 11 c) (2) und (3): übrige Entzüge, Rang | Z-1; Bestand (K-1 bis K-9) |
| `SPEC-166`: `Retry-After` jeder Antwort | Z-5: Eine unvollständige Antwort zählt nicht als Antwort (§6) |
| `SPEC-365` Nr. 3: Nachweis vor der Anlage | Z-6 |
| Fitness Function von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) | Vertragsfälle je Connector: Bestand in `make contract-test`, unverändert; ein eigener Fall nach der Frage in §6. Die übrigen Zeilen betreffen Architekturregeln, E2E und Berichte, die der Slice nicht ändert |
| Fitness Function von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | Läufe nach §2; kein eigener Fall |

**Zustandsraum:**

| Achse | Stände |
|---|---|
| Aufruf | schreibend (Deaktivieren, Entzug, Anlage) · lesend · Selbsttest · Token · Token nach 401 |
| Antwort | keine Kopfzeilen (Bestand) · Kopfzeilen ohne Text · tröpfelnder Text · verspätet vollständig · rechtzeitig vollständig |
| Status bei unvollständigem Text | 2xx · 401 · 403 · 429 · 503 |
| Ende | Ablauf · Unterbrechung · Abbruch durch den Server (Bestand) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`):
[slice-680](../in-progress/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md) liegt in `done/`, und ein
Startreview hat §3 gegen seinen Bestand gelesen.

**Start** (`next` → `in-progress`): Der Operator hat den Bau freigegeben, und kein Slice in `in-progress/` nennt in §3
den Keycloak-Connector.

**Bindung nach außen:** in `done/`, bevor
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) beginnt. Der Connector bleibt beim Umzug, und
sein Adapter übernimmt den Ausgang unverändert; nichts wird doppelt gebaut.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der HTTP-Client der Plattform lässt sich nach dem Ablauf nicht
  sicher abbrechen (Z-8), und der Connector bräuchte einen anderen; dann trägt ein eigener Slice den Wechsel.
- `in-progress` → `open` (blockiert): Der Architect verwirft die Lesart zu Z-5, und die Spezifikation legt noch keine
  andere fest.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- **Frage an den Architect, Vertragsfall für jeden Connector:** Den Fehler kann jeder Connector mit Netzaufruf haben,
  und weder `TGT-CT-*` noch `PTC-CT-*` prüft ihn. Vorschlag: ein Fall im Testkit der Bibliothek (`SPEC-682`), mit
  dem das Testziel nach dem Beginn der Antwort verstummt; Erwartung ist ein Ende innerhalb der Zeitgrenze, schreibend
  `UNKNOWN`, lesend `UNREADABLE`. Ein Connector ohne Netzaufruf meldet ihn als `notApplicable`. Die Zeitgrenze eines
  Connectors außerhalb von `iam` nennt die Spezifikation bisher nicht. Träger wäre
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md), der Lauf am Keycloak-Connector slice-660. Keine
  Bedingung für den Start hier. — **Ausgang:** offen.
- **Lesart zu Z-5:** `SPEC-135` nennt den Timeout ohne Rücksicht auf schon empfangene Kopfzeilen. Der Plan liest: Eine
  unvollständige Antwort ist keine, ihr Status und ihr `Retry-After` zählen nicht. Das ist die vorsichtige Richtung, der
  Auftrag liest danach zuerst. Das Startreview bestätigt die Lesart oder legt sie dem Architect vor. — **Ausgang:**
  offen.
- Dass der HTTP-Client der Plattform die Zeitgrenze mit den Kopfzeilen enden lässt, kann sich mit der Laufzeit ändern.
  Die Fälle laufen in `make test` auf jeder Laufzeit der Testeinheit; der Connector hält die Frist selbst. —
  **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
