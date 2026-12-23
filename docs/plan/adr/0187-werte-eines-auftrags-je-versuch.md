# ADR-0187: Pseudonymisierte Werte eines Auftrags je Versuch bereitstellen

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) b), p),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), f), i), l),
[ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-239](../../../spec/specification.md#spec-239--rückführung) Nr. 2 Einleitung und Nr. 5,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 2, Nr. 3 und Nr. 4,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 1 und
Nr. 8 (neu), [SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222), [ARC-223](../../../spec/architecture.md#arc-223)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein Auftrag der IAM-Provisionierung darf den Klartext eines rückführbar pseudonymisierten Attributs in ein Ziel
schreiben, wenn die Abbildung es nennt und die Policy es erlaubt. Gespeichert ist allein die Form. Den Worker stellt
die Bibliothek `blf-provisioning`, die `iam` nicht kennt.

**Was schon feststeht:**

| Frage | Stelle |
|---|---|
| `open-iam-provisioning` löst auf und hält den Klartext allein im Speicher des Versuchs | `SPEC-239` Nr. 2 Einleitung |
| Ein Entzug fragt die Policy nicht, der übrige Sollzustand fragt sie | `SPEC-239` Nr. 2 a), b), `SPEC-382` Nr. 5 g) |
| Nie `VERIFIED`, solange eine nötige Auflösung fehlt; Entzüge laufen | `SPEC-239` Nr. 2 c) bis e), `SPEC-119` Nr. 3 |
| Was als Versuch, was als lesende Wiederholung und was gar nicht zählt | `SPEC-239` Nr. 2 c), `SPEC-119` Nr. 3, `SPEC-382` Nr. 7 |

**Was fehlt:** `SPEC-674` Nr. 2 lässt `iam` Tresor und Policy „über die Verträge nach Nr. 3“ einbringen. Keiner davon
trägt das:

- `OrderStore`, `ReleaseCheck`, `RestrictionLedger`, `RestoreHold` und `ProvisioningAuthority` nennen weder Werte noch
  einen Ausfall. Der Worker erfährt also nicht, dass eine Auflösung fehlt, und könnte `VERIFIED` setzen.
- `IamTargetConnector` übersetzt allein zwischen den Connector-Verträgen.
- `ProvisioningOrder` führt `attempts`, aber keinen Zähler der lesenden Wiederholungen. Den verlangen `SPEC-119` Nr. 3
  und `SPEC-677` Nr. 3 f).
- `ProvisioningOrder.code` ist ein `ErrorCode`. `MAPPING_VIOLATION` ist keiner, sondern ein `reasonCode` nach
  `SPEC-139`, und `iam` führt beide nebeneinander.

Die Lücke besteht. Sie betrifft allein das Wie; das Lastenheft entscheidet jeden Fall schon.

## Entscheidung

1. **Neuer Vertrag `AttemptValues`** in `blf-provisioning-api`, den die Fachdomäne umsetzt. Der Worker ruft ihn je
   Versuch zweimal: einmal für die Entzüge, danach für den ganzen Sollzustand.
2. **Die Fachdomäne** löst auf, fragt die Policy, schreibt das Audit und hält den Klartext in ihrem Speicher unter der
   `attemptId`. Ihr Connector liest ihn dort. Der Vertrag gibt der Bibliothek allein eine Antwort ohne Wert.
3. **Die Bibliothek** setzt daraus Zustand und Zähler. Sie allein setzt `VERIFIED`, und nur, wenn in diesem Versuch die
   Antwort zum ganzen Sollzustand `READY` war.
4. **Entzüge zuerst:** Die Policy wird erst gefragt, wenn die Entzüge gesendet und gelesen sind. Musste ein Entzug
   unterbleiben, schreibt derselbe Versuch nichts anderes, auch wenn der Tresor inzwischen wieder da ist.
5. **Zwei Felder** an `ProvisioningOrder`: `readRetries` und `reasonCode`.

**Zeitpunkt:** Vertrag und Felder gehören in den ersten Signaturstand von `blf-provisioning-api`. Das Modul gibt es noch
nicht, deshalb bricht nichts.

## Frage an den Operator

**Anforderung:** keine. Wann ein Ziel Klartext erhält, dass Entzüge weiterlaufen und dass ein Auftrag ohne nötige
Auflösung nie als erfolgreich gilt, sagt das Lastenheft schon.

**Technik:** Darf ein eigener Vertrag festlegen, dass das IAM-Modul pseudonymisierte Werte je Versuch auflöst und der
Bibliothek allein meldet, ob es gelungen ist?

- **Ja (Empfehlung):** Der Klartext bleibt im IAM-Modul. Die Bibliothek entscheidet über Erfolg und Wiederholung.
- **Nein:** Der Bau der Auflösung im Auftrag wartet, bis ein anderer Weg feststeht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `IamTargetConnector` löst beim Schreiben selbst auf | Kein neuer Vertrag | Die Bibliothek sieht nur einen gescheiterten Aufruf: Sie kann „Policy nicht auswertbar“ (zählt nicht) nicht von „Tresor fehlt“ (zählt) unterscheiden und hat den Versuch schon gezählt. Fehlt eine Auflösung allein zum Vergleichen, erfährt sie nichts und setzt `VERIFIED` |
| B — Die Bibliothek löst über `Pseudonymizer` und Policy selbst auf | Eine Umsetzung für alle Fachdomänen | Sie müsste Abbildung, Attribut und Objekt kennen; für jede Fachdomäne entstünde eine neue Zusage |
| C — Der Vertrag liefert der Bibliothek die Operationen mit Klartext | Werte stehen in vorhandenen Typen | Klartext liegt neben dem Auftrag, den die Bibliothek speichert und meldet. Die zuletzt bestätigten Werte, die ein Entzug durch Ersetzen braucht, haben in `WriteOperation` keinen Platz |
| **D — Der Vertrag liefert allein die Antwort, der Klartext bleibt in der Fachdomäne (gewählt)** | Die Bibliothek kann Klartext aus dem Auftrag weder speichern noch protokollieren; Zustand und Zähler bleiben an einer Stelle | Connector und Umsetzung des Vertrags teilen einen Speicher je Versuch, laufen also im selben Prozess |

## Konsequenzen

- Positiv: Wird ein Auftrag verweigert, wird allein aufgelöst, was ein Entzug braucht.
- Negativ, akzeptiert: Kommt mit dem zweiten Aufruf ein Wert hinzu, liest der Worker das Ziel einmal mehr. Aufträge
  ohne pseudonymisierte Werte betrifft das nicht.
- Negativ, akzeptiert: Braucht schon ein Entzug eine Auflösung und der übrige Sollzustand eine weitere, trägt der
  Versuch zwei Ereignisse `REIDENTIFICATION` mit verschiedenen Attributen.
- Grenze: Eine Fachdomäne ohne diesen Vertrag bleibt, wie sie ist. Eine Zusage zur Pseudonymisierung für andere
  Fachdomänen entsteht nicht.
- Aufwand: ein Vertrag mit zwei Operationen, zwei Felder, ein Schritt im Worker, zwei Vertragsfälle.

## Fitness Function

| Aussage | Prüfung |
|---|---|
| Reihenfolge, nie `VERIFIED` ohne `READY`, kein Klartext in der Bibliothek | `PRV-CT-142` in `make test` |
| Zustand und Zähler je Antwort | `PRV-CT-143` in `make test` |
| Verhalten von `iam` | `PSEUDO-E2E-007`, `-018`, `-019`, `-022` in `make e2e-embedded` |
| Form des Vertrags; kein IAM-Import in der Bibliothek | `make port-signaturen-check`; `ARCH-NEG-38` in `make architecture-check` |

## Entwurf der Spezifikation

Es entsteht weder ein Fehlercode noch ein Audit-Ereignis noch eine Berechtigung. Den Buchstaben e) in `SPEC-674` Nr. 3
belegt [ADR-0181](0181-zurueckhalten-bei-der-initialisierung.md).

**SPEC-674 Nr. 2,** statt „was die IAM-Provisionierung darüber hinaus verlangt (Tresor, Policy, Drift-Policy,
Abbildung), führt `open-iam-provisioning` über die Verträge nach Nr. 3 ein“:

> was die IAM-Provisionierung darüber hinaus verlangt (Tresor, Policy, Drift-Policy, Abbildung), führt
> `open-iam-provisioning` über die Verträge nach Nr. 3 ein, Tresor und Policy über `AttemptValues`

**SPEC-674 Nr. 3,** `ProvisioningOrder` erhält nach `attempts` das Feld `readRetries: Int` und nach `code` das Feld
`reasonCode: Text?`; in den Typblock:

```text
AttemptValues {
  prepareRestricting(order: ProvisioningOrder, attemptId: UUID): RestrictingValues
  prepareComplete(order: ProvisioningOrder, attemptId: UUID): CompleteValues
  release(attemptId: UUID)
}
RestrictingValues { operations: List<WriteOperation>, withheld: ErrorCode? }
CompleteValues = READY { added: Boolean } | UNAVAILABLE { code: ErrorCode } | UNDECIDED { code: ErrorCode }
               | REFUSED { code: ErrorCode, reasonCode: Text? }
```

und nach e):

> - f) `AttemptValues` setzt eine Fachdomäne um, deren Aufträge Werte allein in einer Form führen, die vor dem
>   Schreiben aufzulösen ist; ohne Umsetzung ruft der Worker nichts davon, und SPEC-677 Nr. 8 gilt nicht. `attemptId`
>   ist die der `TargetSession` und je Übernahme des Auftrags neu. Die Umsetzung hält aufgelöste Werte allein im
>   Speicher unter der `attemptId`, bis `release` sie entfernt, und der Connector der Fachdomäne liest sie dort. Kein
>   Ergebnis, kein Fehler, kein Log und kein Auftrag trägt einen solchen Wert; `operations` nennt die gespeicherte Form.
>   Die Bibliothek ruft die Operationen außerhalb einer Transaktion. Die Umsetzung schreibt das Audit der Auflösung in
>   eigener Transaktion, bevor ein Wert bereitsteht; gelingt das nicht, gilt der Wert als nicht verfügbar.
>   - (1) `prepareRestricting` liefert in `operations` die einschränkenden Operationen des Auftrags, mit Umsetzung von
>     `RestoreHold` die aus `split(order).restricting`, ohne die, denen ein nötiger Wert fehlt. Fehlt eine deshalb,
>     nennt `withheld` den Grund. Kommt für den Auftrag keine in Betracht, ist `operations` leer und `withheld` fehlt.
>   - (2) `prepareComplete` stellt jeden Wert bereit, den der Auftrag zum Schreiben oder Vergleichen braucht. `READY`
>     heißt, dass keiner fehlt, auch wenn keiner nötig war; `added` ist wahr, wenn seit `prepareRestricting` einer
>     hinzukam. `UNAVAILABLE` heißt vorübergehend nicht verfügbar, `UNDECIDED` nicht entschieden, `REFUSED` verweigert
>     oder dauerhaft nicht möglich. Scheitert ein Wert, prüft die Umsetzung die übrigen dennoch; ist einer dauerhaft
>     nicht möglich, ist das Ergebnis `REFUSED`.
>
>   Die Fachdomäne `iam` setzt ihn in `open-iam-provisioning` nach SPEC-239 Nr. 2 um. `prepareRestricting` löst allein
>   für die Zwecke nach SPEC-239 Nr. 2 a) auf und fragt den Policy-Port nicht. `prepareComplete` fragt ihn nach
>   `pseudonym.reidentify.target`, sofern eine Auflösung nach SPEC-239 Nr. 2 d) nötig ist, und löst erst nach der
>   Erlaubnis auf. `UNAVAILABLE` trägt `PSEUDONYMIZATION_UNAVAILABLE` oder `PERSISTENCE_UNAVAILABLE`, `UNDECIDED`
>   `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`, `REFUSED` `CONNECTOR_PERMANENT_FAILURE` mit `MAPPING_VIOLATION`.
>   `REFUSED` gilt auch, wenn die Zielvorgabe den Klartext eines Attributs verlangt, das die Abbildung nicht nennt oder
>   das nicht rückführbar ist. In den Fällen nach SPEC-450 Nr. 2 g) (1) und SPEC-225 Nr. 8 ist keine Auflösung nötig,
>   das Ergebnis also `READY`.
>
> `readRetries` zählt die lesenden Wiederholungen (SPEC-210), `attempts` die Versuche (SPEC-119 Nr. 3); beide setzt der
> Worker. Für `iam` ist `code` der `lastErrorCode` und `reasonCode` der `lastReasonCode` nach SPEC-139; bei jeder
> anderen Fachdomäne gilt für `code` SPEC-681, und `reasonCode` fehlt.

**SPEC-674 Nr. 4,** nach dem Satz zu `IamTargetConnector` („… und die Version des IAM-Release-Trains als
`connectorVersion`“):

> Für einen Wert, den der Auftrag als Form führt, setzt der Adapter den unter der `attemptId` bereitstehenden Klartext
> in Zielvorgabe und `lastVerified` ein (Nr. 3 f)). In `ReadResult.fields` nennt er statt des gelesenen Werts die Form,
> wenn der Zielwert dem Klartext nach der Vergleichsregel des Ziels gleicht; sonst fehlt das Feld.

**SPEC-677 Nr. 1,** im ersten Satz nach „`PROVISIONING_BACKOFF` (SPEC-164 bis SPEC-166)“:

> und für lesende Wiederholungen `PROVISIONING_MAX_READ_RETRIES` (SPEC-210)

**SPEC-677,** neu nach Nr. 7:

> 8. **Werte je Versuch,** wenn die Fachdomäne `AttemptValues` umsetzt (SPEC-674 Nr. 3 f)):
>    - a) **Ablauf:** Nach den Prüfungen der Bindung, der Aktualität und der Freigabe (Nr. 2 a) bis c)) und vor dem
>      ersten Zielaufruf ruft der Worker `prepareRestricting`. Ist `operations` leer und fehlt `withheld`, ruft er
>      sofort `prepareComplete`; ist das Ergebnis nicht `READY`, folgt kein Zielaufruf. Sonst liest er das Ziel, sendet
>      aus `operations`, was dort noch zu entziehen ist, und liest nach einem gesendeten Entzug erneut. Danach ruft er
>      `prepareComplete`. Bei `READY` mit `added` liest er noch einmal, bevor er den ganzen Sollzustand vergleicht und
>      den Rest schreibt. Jede Prüfung nach Nr. 2 gilt weiter je Schreibaufruf.
>    - b) **Offener Entzug:** Ist ein gesendeter Entzug nicht durch Lesen bestätigt, folgt der Versuch dessen Ausgang,
>      und `prepareComplete` unterbleibt; für `iam` gilt SPEC-137 Nr. 11 c). Nennt `withheld` einen Grund, schreibt der
>      Versuch nichts außer den Entzügen aus `operations`, auch bei `READY`. Zeigt das Lesen bei `READY` dann nicht den
>      ganzen Sollzustand, endet er wie bei `UNAVAILABLE` mit diesem Grund.
>    - c) **`VERIFIED`** setzt der Worker allein, wenn `prepareComplete` in derselben Übernahme `READY` geliefert hat
>      und ein Lesen den Sollzustand nach Nr. 4 bestätigt. Das gilt auch in `RECONCILING` und wenn der Auftrag
>      allein Entzüge trägt.
>    - d) **Ausgang ohne `READY`,** nach bestätigten Entzügen und ohne weiteren Schreibaufruf:
>
>      | Ergebnis | Zustand | Ohne Schreibaufruf | Mit Schreibaufruf |
>      |---|---|---|---|
>      | `UNAVAILABLE` | `RETRYABLE` | `readRetries` steigt um eins | allein `attempts` ist gestiegen |
>      | `UNDECIDED` | `RETRYABLE` | kein Zähler steigt | allein `attempts` ist gestiegen |
>      | `REFUSED` | `QUARANTINED` | kein Zähler steigt | allein `attempts` ist gestiegen |
>
>      Mit und ohne Schreibaufruf meint diese Übernahme. `code` und `reasonCode` des Auftrags sind die des
>      Ergebnisses. Ist bei `UNAVAILABLE` oder `UNDECIDED` damit die letzte zulässige lesende Wiederholung oder der
>      letzte zulässige Versuch verbraucht, geht der Auftrag stattdessen nach `QUARANTINED` mit `RETRIES_EXHAUSTED`.
>      Eine Übernahme, die keinen Zähler erhöht, führt nie dorthin.
>    - e) **Zurückhalten:** Unter einem Grund nach Nr. 2 f) geht ein Auftrag mit erlaubenden Operationen nach den
>      Entzügen nach `HELD`, ohne `prepareComplete`. Nennt `withheld` einen Grund, gilt stattdessen b).
>    - f) **Ende:** Der Worker ruft `release` am Ende jeder Übernahme, auch nach einem Fehler oder dem Verlust der
>      Lease. Eine Ausnahme aus `prepareRestricting` oder `prepareComplete` zählt wie `UNAVAILABLE`; ihr Text steht in
>      keinem Log, Fehler oder Audit-Ereignis.

**SPEC-239 Nr. 2 Einleitung,** erster Satz, statt „je Versuch unmittelbar vor dem ersten Zielaufruf im Systemkontext
`issuer = "system"`, `principalId = "provisioning-worker"` auf, hält den Klartext“:

> je Versuch im Systemkontext `issuer = "system"`, `principalId = "provisioning-worker"` auf, und zwar, was ein Entzug
> braucht (a)), vor dem ersten Zielaufruf und alles Übrige nach den Entzügen (b)), ohne in Betracht kommenden Entzug
> ebenfalls vor dem ersten Zielaufruf; sie hält den Klartext

**SPEC-239 Nr. 5,** am Ende:

> Beim Pfad des Auftrags ist jeder der beiden Schritte nach Nr. 2 b), der auflöst oder dessen Auflösung abgewiesen wird,
> eine eigene Phase `TARGET_APPLY`. Einen Wert, den der Versuch schon hält, löst der zweite Schritt nicht erneut auf und
> erfasst ihn nicht erneut.

**SPEC-682 Nr. 1,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-142` | f), i), Negative (Redaction) | Beispiel-Fachdomäne mit `RestoreHold` und `AttemptValues`, Connector liest unter der `attemptId`. **Gemischter Auftrag, `READY` mit `added`:** Reihenfolge im Journal `prepareRestricting`, Lesen, Entzug, Lesen, `prepareComplete`, Lesen, Schreiben, Lesen, `release`; `VERIFIED`. **Allein Entzug:** gesendet und gelesen, `prepareComplete` nicht `READY`: nie `VERIFIED`, auch nicht nach Übernahme aus `RECONCILING`. **Anlage** ohne `READY`: kein Zielaufruf, auch kein lesender. **`withheld`**, danach `READY`: übrige Entzüge gesendet, nichts anderes; zeigt das Lesen den ganzen Sollzustand, `VERIFIED`. **Sperre nach Restore:** `HELD` ohne `prepareComplete`; mit `withheld` nicht `HELD`. **`release`** je Übernahme genau einmal, auch nach Ausnahme und Lease-Verlust; zweite Übernahme mit neuer `attemptId`. Ein synthetischer Klartext, auch im Text einer Ausnahme, steht in keiner Tabelle, keinem Audit-Ereignis, Log, Fehler, Trace und Metrikwert |
| `PRV-CT-143` | f), Negative (Fehler und Quarantäne) | Je Ergebnis `UNAVAILABLE`, `UNDECIDED`, `REFUSED` und Ausnahme, je ohne und mit gesendetem Entzug: Zustand, `attempts`, `readRetries`, `code` und `reasonCode` nach SPEC-677 Nr. 8 d). `UNAVAILABLE` dauerhaft: `QUARANTINED` mit `RETRIES_EXHAUSTED` nach der Höchstzahl. `UNDECIDED` öfter als beide Höchstzahlen zusammen: weiter `RETRYABLE`, danach `READY`: `VERIFIED`. Entzug mit unbekanntem Ausgang: `RECONCILING`, kein `prepareComplete`. Fachdomäne ohne `AttemptValues`: Ablauf und Zahl der Zielaufrufe wie ohne diese Nummer |

**Sicht:** `ARC-223` nennt bei den Verträgen zusätzlich `RestoreHold` und `AttemptValues`, die Kante von
`open-iam-provisioning` zu den Ports ebenso. `ARC-222` erhält den Satz: „Führt ein Auftrag Werte allein als Pseudonym,
stellt die Fachdomäne sie je Versuch ihrem Connector bereit; die Bibliothek erfährt allein, ob sie bereitstehen, und
setzt danach Zustand und Zähler.“

## Rote Mutationen

| Mutation | Fall |
|---|---|
| `VERIFIED` ohne `prepareComplete`, bei allein einschränkendem Auftrag; aus `RECONCILING` (je eine) | `PRV-CT-142` |
| `prepareComplete` vor den Entzügen gerufen | `PRV-CT-142` |
| Ziel vor `prepareComplete` gelesen, obwohl kein Entzug in Betracht kommt | `PRV-CT-142` |
| Trotz `withheld` neues Recht geschrieben; `HELD` trotz `withheld` (je eine) | `PRV-CT-142` |
| Trotz `added` ohne erneutes Lesen verglichen | `PRV-CT-142` |
| `release` nach einer Ausnahme ausgelassen; `attemptId` wiederverwendet (je eine) | `PRV-CT-142` |
| Text der Ausnahme protokolliert | `PRV-CT-142` |
| `UNDECIDED` erhöht einen Zähler; `UNAVAILABLE` erhöht keinen (je eine) | `PRV-CT-143` |
| `UNAVAILABLE` nach einem Entzug erhöht auch `readRetries` | `PRV-CT-143` |
| `REFUSED` wird wiederholt; `reasonCode` geht verloren (je eine) | `PRV-CT-143` |
| `iam` fragt die Policy schon für den Entzug | Modultest der Umsetzung von `AttemptValues`, `POL-E2E-034` |
| Nach dem ersten nicht verfügbaren Wert bricht `iam` ab, statt `REFUSED` festzustellen | `PSEUDO-E2E-022` (f) |
| `PERSISTENCE_UNAVAILABLE` des Tresors gilt als `REFUSED` | Modultest der Umsetzung von `AttemptValues` |
| Adapter meldet eine Form trotz abweichendem Zielwert | Modultest von `IamTargetConnector` |

## Gesucht nach

`SPEC-239`, `SPEC-674 Nr. 2`, `SPEC-674 Nr. 3`, `SPEC-677 Nr. 8`, `SPEC-210`, `IamTargetConnector`, `ApplySession`,
`attemptId`, `readRetries`, `reasonCode`, `MAPPING_VIOLATION`, `ErrorCode`, `pseudonym.reidentify.target`,
`provisioning-worker`, „Policy nicht auswertbar“, „Tresor“, „pseudonym“ in Lastenheft, Spezifikation, Sicht, ADRs und
Plänen. Gelesen: `SPEC-119` Nr. 3, `SPEC-137` Nr. 11, `SPEC-139`, `SPEC-236` Nr. 1 bis 5, `SPEC-239`, `SPEC-242`
(`PSEUDO-E2E-007`, `-018`, `-019`, `-022`), `SPEC-382` Nr. 4, 5 und 7, `SPEC-450` Nr. 1 und 2, `SPEC-451`, `SPEC-674`,
`SPEC-677` bis `SPEC-682`, `SPEC-988`, `ARC-005`, `ARC-043`, `ARC-061`, `ARC-222`, `ARC-223`.

## Trigger für Re-Evaluierung

- Ein Connector soll in einem anderen Prozess laufen als der Worker; dann erreicht er den Speicher des Versuchs nicht.
- Eine Fachdomäne außer `iam` verlangt, dass die Bibliothek pseudonymisierte Werte selbst auflöst.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine beim Planen der Auflösung im Auftrag gefundene Lücke. Das
  Review gemeinsam mit dem Entwurf der Spezifikation steht aus.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
