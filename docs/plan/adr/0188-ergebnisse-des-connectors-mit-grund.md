# ADR-0188: Ergebnisse des Connectors mit Grund, Wartezeit und Freigabe je Zielaufruf

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), f), i), l),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0187](0187-werte-eines-auftrags-je-versuch.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-137](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 11 c) (3),
[SPEC-450](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)
Nr. 6 b) und Nr. 10,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und Nr. 4,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 9 (neu),
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der Worker der Bibliothek schreibt über `TargetConnector`. Ein Fehler trägt dort allein einen `ErrorCode`. Die
Spezifikation verlangt mehr, und der erste Signaturstand von `blf-provisioning-api` legt die Form fest.

| Gebraucht wird | Wofür | Stelle |
|---|---|---|
| Grund eines Fehlers | Ursache am Auftrag, Audit-Ergebnis, Ausschluss der Wiederaufnahme | `SPEC-139`, `SPEC-123`, `PSEUDO-E2E-018` (f) |
| Wartezeit, die das Ziel nennt | nächster Versuch | `SPEC-166` |
| Prüfung vor jedem schreibenden Zielaufruf | Ein überholter Auftrag schreibt nicht weiter; ein `apply` kann mehrere Aufrufe senden | `SPEC-119` Nr. 3, `SPEC-677` Nr. 2 |
| „Vom Worker angehalten“ und „Objekt besteht schon“ | weder Fehler noch Erfolg | `SPEC-139`, `SPEC-450` Nr. 6 a), b) |
| Offener Ausgang und Ende des Sichtbarkeitsfensters am Auftrag | nächste Übernahme | `SPEC-138` Nr. 5, `SPEC-451` Nr. 3 |

Dazu kommt ein Fehler in `SPEC-137` Nr. 11 c) (3): Gehen zwei Entzüge vorübergehend und mit unbekanntem Ausgang aus,
meldet der Connector den ersten. Ist das der vorübergehende, geht der unbekannte Ausgang verloren, und die Schreibsperre
nach [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) entsteht nicht.

**Was `iam` sonst noch braucht,** ist vollständig durchgesehen und verlangt keine weitere Angabe im Vertrag:

| Angabe | Weg |
|---|---|
| Abbildung und Version, Einstellungen und Adressen, `runDate`, `commandId`, `correlationId`, `externalId`, `stableId`, `creation`, `lastVerified`, `carried`, `allowedChanges`, `matchValue`, `activationPending`, `container`, ganze Menge der Zuordnungen | `prepareRestricting` nach ADR-0187 erhält Auftrag und `attemptId`; `iam` hält sie darunter bis `release`, der Adapter liest sie dort |
| `lockShared`, `recordCreation`, `recordDelivered` | Adapter, über die Speicher von `iam`; Sperre nicht frei: `STOPPED` |
| `rejectedRevocations`, `differences`, `sameGrant` | Adapter: liest nach einer Abweisung und wertet nach `SPEC-137` Nr. 11 c) |
| Treffer mit `foundBy`, `marker`, `connectorIdentity`, `serviceAccount`, `administrativeRights`, `matchValueUndetermined` | Adapter: Eigentum, Ausnehmung und Erstübernahme vor `beforeWrite`; Ergebnis als `FOUND`, `ABSENT`, `UNREADABLE` oder `REJECTED` mit Grund |
| `verification`, Paar, `account`, Audit-Ereignis | `OrderStore` von `iam` in der Transaktion des Übergangs |
| `serviceMatchValues`, `serviceExternalIds`, `pageSize` | Adapter bei `list` |
| `checkMapping`, `matchKey` | ruft `iam` außerhalb der Bibliothek |

## Entscheidung

1. **Grund und Wartezeit** an jedem Fehlerergebnis: `reasonCode` und `retryAfter`. Der Connector deklariert seine Gründe
   im Deskriptor; einen anderen verwirft die Bibliothek. So gelangt kein Wert aus dem Ziel hinein.
2. **`WriteGuard`:** Der Connector fragt vor jedem schreibenden Zielaufruf. Die Bibliothek prüft und zählt dabei.
3. **Zwei Ergebnisse** kommen hinzu: `STOPPED` und `ALREADY_PRESENT`.
4. **Rang mehrerer Zielaufrufe:** unbekannter Ausgang vor vorübergehendem Fehler vor Abweisung.
5. **Zwei Felder** an `ProvisioningOrder`: `outcomeUnknown` und `visibleUntil`.

**Getrennt von [ADR-0187](0187-werte-eines-auftrags-je-versuch.md),** weil es jeden Connector jeder Fachdomäne betrifft,
ADR-0187 allein Fachdomänen mit pseudonymisierten Werten.

## Frage an den Operator

**Anforderung:** keine. Prüfung vor jedem Schreibaufruf, Sperre nach unbekanntem Ausgang und Quarantäne mit Ursache sagt
das Lastenheft schon zu.

**Technik:** Darf der Vertrag der Connectoren um Grund, Wartezeit, eine Rückfrage vor jedem Schreiben und zwei weitere
Ergebnisse ergänzt werden, bevor er zum ersten Mal festgeschrieben wird?

- **Ja (Empfehlung):** Ein Auftrag nennt, warum er scheiterte, wartet so lange, wie das Ziel verlangt, und hört auch
  mitten in einer Änderung auf, wenn er überholt ist. Open NET und Open PAM bauen ihre Connectoren gleich gegen diese
  Form.
- **Nein:** Der Umzug der IAM-Provisionierung auf die Bibliothek wartet. Kommt die Ergänzung nach der ersten
  Veröffentlichung, müssen vorhandene Connectoren angepasst werden.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Vertrag bleibt, der Adapter von `iam` schreibt Gründe und Wartezeit selbst in den Auftrag | Keine Änderung der Bibliothek | Zwei Schreiber desselben Auftrags; die Bibliothek wartet falsch; andere Fachdomänen erfahren nie einen Grund; die Prüfung vor jedem Zielaufruf fehlt weiter |
| B — Die Gründe von `iam` werden Werte von `ErrorCode` | Ein Feld weniger | Die Bibliothek kennt dann Begriffe von `iam`, und jeder Grund einer fremden Fachdomäne verlangt eine Änderung am Framework |
| C — Ganze Ergebnisform von `ProvisioningTarget` übernehmen | Der Adapter reicht nur durch | Zuordnungen, Konten und Ausnehmungen im Vertrag jeder Fachdomäne |
| **D — Allgemeine Ergänzungen, Fachliches bleibt im Adapter (gewählt)** | Für jeden Connector gleich brauchbar; die Bibliothek kennt nichts von `iam` | Der Adapter liest nach einer Abweisung einmal mehr |

## Konsequenzen

- Positiv: Ein Grund steht an Auftrag und Audit-Ereignis jeder Fachdomäne.
- Negativ, akzeptiert: Weist das Ziel einen Entzug ab, liest der Adapter von `iam` das Ziel, bevor er antwortet, und
  danach liest die Bibliothek. Der Vertrag bräuchte sonst die Liste der abgewiesenen Entzüge.
- Negativ, akzeptiert: Einen nicht deklarierten Grund verwirft die Bibliothek ohne Meldung; `PTC-CT-18` findet ihn.
- Aufwand: eine Schnittstelle mit einer Operation, ein Parameter, zwei Ergebnisformen, zwei Felder am Auftrag, ein
  Feld im Deskriptor. Der Keycloak-Connector wendet den neuen Rang an und nennt bei `STOPPED` einen früheren
  unbekannten Ausgang. Die Signaturen von `open-iam-api` bleiben.

## Fitness Function

| Aussage | Prüfung |
|---|---|
| Zustand, Zähler, Grund und Wartezeit je Ergebnis | `PRV-CT-144`, `PRV-CT-145` in `make test` |
| Übersetzung für `iam` | `PRV-CT-146` in `make test`, `PSEUDO-E2E-018` (f) in `make e2e-embedded` |
| Rückfrage vor jedem Zielaufruf, Gründe ohne Zielwerte, Rang | `PTC-CT-17`, `PTC-CT-18`, `TGT-CT-14` in `make contract-test` |
| Form des Vertrags | `make port-signaturen-check` |

## Entwurf der Spezifikation

Es entsteht weder ein Fehlercode noch ein Audit-Ereignis noch eine Berechtigung. SPEC-677 Nr. 8 belegt ADR-0187.

**SPEC-678 Nr. 1,** im Typblock; die übrigen Typen bleiben:

```text
apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard): WriteOutcome
WriteGuard { beforeWrite(): PROCEED | STOP }
ReadResult    = FOUND { … } | ABSENT | UNREADABLE { code: ErrorCode, reasonCode: Text?, retryAfter: Duration? }
InventoryPage = PAGE { … } | UNREADABLE { code: ErrorCode, reasonCode: Text?, retryAfter: Duration? }
WriteOutcome  = APPLIED { versionTag: Text? } | ALREADY_PRESENT | STOPPED
              | REJECTED { code: ErrorCode, reasonCode: Text? }
              | RETRYABLE { code: ErrorCode, reasonCode: Text?, retryAfter: Duration? }
              | UNKNOWN { code: ErrorCode, reasonCode: Text?, retryAfter: Duration? }
```

und als Absatz danach:

> **Ergebnis eines `apply`:** Unmittelbar vor jedem schreibenden Zielaufruf ruft der Connector `beforeWrite`; nach
> `STOP` sendet er keinen mehr. `STOPPED` heißt, dass er deshalb oder wegen einer eigenen Sperre anhielt und der Ausgang
> jedes gesendeten Aufrufs bekannt ist. `ALREADY_PRESENT` heißt, dass eine Anlage auf ein vorhandenes Objekt traf und
> nichts daran änderte. Gingen mehrere Zielaufrufe verschieden aus, gilt der erste mit unbekanntem Ausgang als
> `UNKNOWN`, auch nach `STOP`; sonst der erste vorübergehende Fehler als `RETRYABLE`, sonst die erste Abweisung als
> `REJECTED`. `reasonCode` nennt den Grund aus `reasonCodes` des Deskriptors (Nr. 2) und nie einen Text oder Wert des
> Ziels. `retryAfter` ist die Wartezeit, die das Ziel nennt. `UNREADABLE` trägt `CONNECTOR_RETRYABLE` bei
> vorübergehendem und `CONNECTOR_PERMANENT_FAILURE` bei dauerhaftem Fehler; die besonderen Codes dieser Nummer gehen
> vor.

**SPEC-678 Nr. 1,** statt „Eine neue Ergebnisform, Treffermenge, externe Kennung, Auftragskennung oder eine zusätzliche
Markerfähigkeit wird nicht vorausgesetzt.“:

> Für die Klassifikation wird keine weitere Ergebnisform, Treffermenge, externe Kennung, Auftragskennung oder
> Markerfähigkeit vorausgesetzt.

**SPEC-678 Nr. 2,** `ConnectorDescriptor` erhält `reasonCodes: Set<Text>`, dazu:

> `reasonCodes` nennt jeden Grund, den der Connector meldet, je aus Großbuchstaben, Ziffern und Unterstrich, höchstens
> 64 Zeichen; eine andere Form ist `CONNECTOR_CONFIGURATION_INVALID` wie ein widersprüchlicher Deskriptor. Einen nicht
> genannten Grund verwirft die Bibliothek; das Ergebnis gilt dann ohne Grund.

**SPEC-677,** neu nach Nr. 8:

> 9. **Ausgang eines `apply`** (SPEC-678 Nr. 1):
>    - a) **Freigabe:** `beforeWrite` führt die Prüfungen nach Nr. 2 aus und liefert bei einer Abweisung `STOP`. Das
>      erste `PROCEED` eines `apply` speichert vorher den Eintrag in `calls` (Nr. 3), das erste einer Übernahme zählt
>      den Versuch. Ein `apply` ohne `PROCEED` hat nichts gesendet, außer sein Ergebnis ist `UNKNOWN`.
>    - b) **Folge:**
>
>      | Ergebnis | Ohne `PROCEED` in dieser Übernahme | Mit `PROCEED` |
>      |---|---|---|
>      | `STOPPED` nach `STOP` | nach der Prüfung, die abwies | ebenso, nach einem Lesen (Nr. 1 e)) |
>      | `STOPPED` ohne `STOP` | `RETRYABLE`, kein Zähler steigt | `RECONCILING` |
>      | `ALREADY_PRESENT` | wie rechts | liest: erreicht nach Nr. 4 `VERIFIED`, sonst `RECONCILING` |
>      | `RETRYABLE` | `RETRYABLE`, `readRetries` steigt um eins | `RETRYABLE`, allein `attempts` ist gestiegen |
>      | `REJECTED` | nach Nr. 8 g), sonst nach Nr. 2 e) und Nr. 4 | ebenso |
>      | `UNKNOWN` | wie rechts, zählt als Versuch | `RECONCILING`, Nr. 3 |
>
>      `RETRYABLE` mit `CONNECTOR_CONFIGURATION_INVALID` folgt Nr. 2 a) 4. Nach `ALREADY_PRESENT` klassifiziert die
>      Bibliothek das gelesene Objekt zuerst nach SPEC-675 Nr. 6. `ALREADY_PRESENT` ist kein Eigentumsnachweis
>      und klärt keinen früheren offenen Aufruf; für `iam` gelten SPEC-139 und SPEC-365 Nr. 2. Eine Ausnahme aus
>      `apply` gilt nach einem `PROCEED` als `UNKNOWN`, sonst als `RETRYABLE`, je mit `CONNECTOR_RETRYABLE`; ihr Text
>      steht in keinem Log, Fehler oder Audit-Ereignis.
>    - c) **Wartezeit:** `retryAfter` wirkt nach SPEC-166, auch bei `UNREADABLE`.
>    - d) **Grund:** `code` und `reasonCode` des Ergebnisses stehen am Auftrag (SPEC-674 Nr. 3) und als `code` und
>      `cause` im Audit-Ereignis (SPEC-679 Nr. 2). Scheitern mehrere Operationen einer Übernahme, gilt der Rang nach
>      SPEC-678 Nr. 1.

**SPEC-679 Nr. 2,** am Ende des Satzes, der `cause` bestimmt („… oder die Ursache nach SPEC-677 Nr. 6 f)“):

> , bei einem Übergang eines Auftrags dessen `reasonCode`

**SPEC-674 Nr. 3,** `ProvisioningOrder` erhält nach `results` die Felder `outcomeUnknown: Boolean` und
`visibleUntil: Instant?`, dazu:

> `outcomeUnknown` ist wahr, solange ein Aufruf des Auftrags in `calls` steht (SPEC-677 Nr. 3). `visibleUntil` ist das
> Ende des Sichtbarkeitsfensters nach SPEC-138 Nr. 5; der Worker setzt es bei `readAfterWrite = BOUNDED`. Den
> `reasonCode` nennt das Ergebnis des Connectors oder `REFUSED`; der Worker übernimmt ihn unverändert.

**SPEC-674 Nr. 4,** nach dem Absatz zu den Werten nach Nr. 3 f):

> **Ergebnisse für `iam`:** Der Adapter ruft in `ApplySession.beforeWrite` nach seinen Prüfungen zu Ausnehmung und
> Erstübernahme den `WriteGuard`. Er übersetzt `ACCEPTED` in `APPLIED`, `ALREADY_PRESENT` in sich selbst, `STOPPED` in
> `STOPPED`, mit `failure` `OUTCOME_UNKNOWN` in `UNKNOWN`. Von den Fehlerklassen werden `RETRYABLE` und
> `OUTCOME_UNKNOWN` zu `RETRYABLE` und `UNKNOWN` mit `CONNECTOR_RETRYABLE`, `PERMANENT` zu `REJECTED` mit
> `CONNECTOR_PERMANENT_FAILURE`, `AMBIGUOUS` zu `REJECTED` mit `WRITE_LOCKED` und `MATCH_AMBIGUOUS`. Bei `readState`
> ist jeder Fehler `UNREADABLE` mit demselben Code, mehr als ein Treffer `UNREADABLE` mit `WRITE_LOCKED` und
> `MATCH_AMBIGUOUS`. `reasonCodes` ist die Menge nach SPEC-139 ohne `VERIFICATION_MISMATCH` und `RETRIES_EXHAUSTED`.
> Nach einer dauerhaften Abweisung liest der Adapter und wertet nach SPEC-137 Nr. 11 c) (3): Steht noch ein nicht
> abgewiesener Entzug aus, ist das Ergebnis `RETRYABLE` mit `CONNECTOR_RETRYABLE`, sonst `REJECTED` mit dem Grund der
> ersten Abweisung. Der `OrderStore` bildet beim Übergang nach `QUARANTINED`:
>
> | `code` und `reasonCode` des Auftrags | `lastReasonCode` | `lastErrorCode` |
> |---|---|---|
> | `CONNECTOR_PERMANENT_FAILURE` mit Grund | der Grund, ohne ihn `OPERATION_REJECTED` | `CONNECTOR_PERMANENT_FAILURE` |
> | `WRITE_LOCKED` mit `MATCH_AMBIGUOUS` | `MATCH_AMBIGUOUS` | ungesetzt |
> | `VERIFICATION_MISMATCH` | `VERIFICATION_MISMATCH` | ungesetzt |
> | `RETRIES_EXHAUSTED` | `RETRIES_EXHAUSTED` | der `code` des letzten Versuchs aus `reasonCode` |
> | `OWNERSHIP_MISSING`, `FIELD_NOT_MANAGED` | `SCOPE_VIOLATION` | `CONNECTOR_PERMANENT_FAILURE` |
> | `OPERATION_NOT_RELEASED` | `MAPPING_VIOLATION` | `CONNECTOR_PERMANENT_FAILURE` |
> | `CAPABILITY_MISSING` | `OPERATION_UNSUPPORTED` | `CONNECTOR_PERMANENT_FAILURE` |
> | `WRITE_LOCKED` ohne Grund (SPEC-677 Nr. 3) | `RETRIES_EXHAUSTED` | `WRITE_LOCKED` |
>
> In jedem anderen Zustand ist `lastErrorCode` der `code` und `lastReasonCode` der `reasonCode`.

**SPEC-137 Nr. 11 c) (3),** statt der ersten zwei Sätze:

> **Ergebnis des Aufrufs:** Gingen mehrere Entzüge eines `apply` verschieden aus, ist es der erste mit unbekanntem
> Ausgang, sonst der erste vorübergehende Fehler, sonst die erste Abweisung. Scheitert danach ein lesender Aufruf, der
> die Entzüge bestimmt, vorübergehend, ist es dieser Fehler und nicht eine frühere Abweisung; ein unbekannter Ausgang
> geht auch ihm vor.

**SPEC-450 Nr. 6 b),** nach „Nach `STOP` schreibt er nicht mehr und liefert `STOPPED`“:

> ; ging vorher ein schreibender Aufruf mit unbekanntem Ausgang aus, nennt `failure` ihn als `OUTCOME_UNKNOWN`

**SPEC-450 Nr. 10,** `TGT-CT-14`: Im vierten Fall nennt `failure` nach einem unbekannten Ausgang `OUTCOME_UNKNOWN`. Im
Orakel „der erste Fehler, der nicht dauerhaft war, sonst die erste Abweisung“ steht stattdessen „nach dem Rang in
SPEC-137 Nr. 11 c) (3)“. Neuer siebter Fall: ein Entzug vorübergehend, ein anderer mit unbekanntem Ausgang, in beiden
Reihenfolgen: `OUTCOME_UNKNOWN`.

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-144` | e), f) | Fake-Connector mit zwei Zielaufrufen je `apply`. Jede Zeile der Tabelle in SPEC-677 Nr. 9 b), je ohne und mit `PROCEED`, dazu die Ausnahme: Zustand, `attempts`, `readRetries`, `calls`, `outcomeUnknown`. Neue Sollversion zwischen beiden Aufrufen: zweiter nicht gesendet, `DISCARDED`, kein offener Aufruf; war der erste unbekannt: `calls` behält ihn. Anlage auf ein fremdes Objekt mit `ALREADY_PRESENT`: kein Eigentum, `OWNERSHIP_MISSING`, Objekt unverändert. `BOUNDED`: vor `visibleUntil` kein erneutes Schreiben, kein Zähler steigt |
| `PRV-CT-145` | f), Negative (Redaction) | Deklarierter Grund an `REJECTED`, `RETRYABLE`, `UNKNOWN` und `UNREADABLE`: am Auftrag und als `cause` im Audit-Ereignis. Nicht deklarierter Grund mit einem synthetischen Zielwert: in keiner Tabelle, keinem Audit-Ereignis, Log, Fehler, Trace und Metrikwert; Zustand wie ohne Grund. Grund mit falscher Form im Deskriptor: `CONNECTOR_CONFIGURATION_INVALID` beim Start. `retryAfter` kleiner als das Backoff, größer und über der Höchstwartezeit, auch bei `UNKNOWN` und `UNREADABLE`: Wartezeit nach SPEC-166 |
| `PRV-CT-146` | l) | Allein `iam`: jede Zeile der Tabelle in SPEC-674 Nr. 4 und jede Übersetzung davor. Zwei Entzüge, einer abgewiesen, einer angenommen und noch sichtbar: `RETRYABLE`; danach nicht mehr sichtbar: `QUARANTINED` mit dem Grund der Abweisung |
| `PTC-CT-17` | e) | Jede Operation: Die Zahl der `PROCEED` ist die der schreibenden Zielaufrufe, jedes liegt unmittelbar davor. `STOP` beim ersten und, wo es einen gibt, beim zweiten: kein weiterer schreibender Zielaufruf, `STOPPED`; nach unbekanntem Ausgang des ersten `UNKNOWN`. Anlage auf ein vorhandenes Objekt: `ALREADY_PRESENT`, Objekt unverändert |
| `PTC-CT-18` | f), Negative (Redaction) | Je Fehler, den das Ziel im Test liefern kann, mit einem synthetischen Wert in der Antwort: Grund fehlt oder steht in `reasonCodes`, der Wert steht in keinem Ergebnis. Nennt das Ziel eine Wartezeit, trägt sie `retryAfter`. Zwei Zielaufrufe, einer vorübergehend und einer unbekannt, in beiden Reihenfolgen: `UNKNOWN` |

**Sicht:** `ARC-222` erhält den Satz: „Vor jedem schreibenden Zielaufruf fragt der Connector die Bibliothek; sein
Ergebnis nennt einen Grund aus einer deklarierten Menge, nie einen Wert des Ziels.“

## Rote Mutationen

| Mutation | Fall |
|---|---|
| Zweites `beforeWrite` prüft Nr. 2 nicht | `PRV-CT-144` |
| `REJECTED` oder `STOPPED` ohne `PROCEED` zählt einen Versuch (je eine) | `PRV-CT-144` |
| Eintrag in `calls` erst nach dem Senden | `PRV-CT-144` |
| `ALREADY_PRESENT` setzt Eigentum; klärt einen früheren offenen Aufruf (je eine) | `PRV-CT-144` |
| Ausnahme nach `PROCEED` gilt als `RETRYABLE` | `PRV-CT-144` |
| `visibleUntil` bleibt unbeachtet | `PRV-CT-144` |
| Nicht deklarierter Grund wird übernommen | `PRV-CT-145` |
| Grund fehlt im Audit-Ereignis; `retryAfter` wirkt bei `UNREADABLE` nicht (je eine) | `PRV-CT-145` |
| `retryAfter` über der Höchstwartezeit wird ganz abgewartet | `PRV-CT-145` |
| `lastErrorCode` bei `MATCH_AMBIGUOUS` gesetzt; bei `RETRIES_EXHAUSTED` ungesetzt (je eine) | `PRV-CT-146` |
| Abweisung beendet den Auftrag, obwohl ein Entzug aussteht | `PRV-CT-146` |
| Fake-Connector fragt nur einmal je `apply` | `PTC-CT-17` |
| Fake-Connector übernimmt den Text des Ziels als Grund | `PTC-CT-18` |
| Vorübergehender Fehler verdeckt einen unbekannten Ausgang | `PTC-CT-18`, `TGT-CT-14` |
| `STOPPED` verschweigt einen unbekannten Ausgang | `PTC-CT-17`, `TGT-CT-14` |

## Gesucht nach

`WriteOutcome`, `ReadResult`, `InventoryPage`, `UNREADABLE`, `reasonCode`, `lastReasonCode`, `lastErrorCode`,
`retryAfter`, `Retry-After`, `beforeWrite`, `STOPPED`, `ALREADY_PRESENT`, `outcomeUnknown`, `visibleUntil`,
`rejectedRevocations`, `causeCode`, `OperationResult`, „neue Ergebnisform“ in Lastenheft, Spezifikation, Sicht, ADRs und
Plänen. Gelesen: `SPEC-119` Nr. 3, `SPEC-137` Nr. 11, `SPEC-138` Nr. 5, `SPEC-139`, `SPEC-166`, `SPEC-210`, `SPEC-365`
Nr. 2, `SPEC-450`, `SPEC-451`, `SPEC-674` bis `SPEC-682`.

## Trigger für Re-Evaluierung

- Eine Fachdomäne außer `iam` verlangt an ihrem Auftrag eine Angabe des Ziels, die kein deklarierter Grund ausdrückt.
- Ein Connector kann vor einem Zielaufruf nicht zurückfragen, etwa weil er in einem anderen Prozess läuft.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Anlass sind ein Befund beim Planen der Bibliothek und der Befund zur Quelle des
  `reasonCode` im Review zu ADR-0187. Das Review gemeinsam mit dem Entwurf der Spezifikation steht aus.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
