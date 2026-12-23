# ADR-0170: Zugangsdaten einer Zielbindung außer `iam` ordnet der Betreiber zu

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j), l),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i),
[LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-QA-23](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0062](0062-zugangsdaten-ueber-secretprovider.md) und
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, kein Teil davon abgelöst: Referenzen setzt
allein der Betreiber; offen ist, wie sie zu einer Zielbindung einer anderen Fachdomäne als `iam` gelangen

**Schärft:**
[SPEC-357](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 1, 2, 3 und
5, [SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 4 a),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3, Nr. 5 und Nr. 6,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a) und
Nr. 3, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek), die Datensatzliste des BLF,
[ARC-090](../../../spec/architecture.md#arc-090), [ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`TargetSession.secrets` trägt die Referenz auf Zugangsdaten (`SPEC-678` Nr. 1). Für `iam` nennt sie die Bindung des
Betreibers (`SPEC-357`). Für jede andere Fachdomäne fehlt die Herkunft: `TargetBinding` hat kein Feld dafür, und kein
Vertrag aus `SPEC-674` Nr. 3 liefert sie. Ohne Festlegung kann keine solche Bindung schreiben. Anlass ist ein Anliegen
der externen Fachdomäne Open PAM, Material eines Dritten.

**Technik oder Zusage:** Technik. Wer die Referenz bestimmt, sagt das Lastenheft schon:
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i) „Die Verweise auf die Zugangsdaten eines Ziels …
legt allein der Betreiber fest und bindet sie an den Mandanten und an die Gegenstelle, für die sie gelten; keine
Konfiguration eines Mandanten legt sie fest oder ändert sie“.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt für alle
Fachdomänen, Zugangsdaten „gemäß den bestehenden Sicherheits- und Datenschutzanforderungen“ zu behandeln, und sein
Kriterium zur Mandantengrenze schließt den Zugriff auf Zugangsdaten einer fremden Bindung aus. Offen ist allein der Weg.

**Vorhandener Mechanismus:** `OperatorBindingPort` nimmt je Mandant die vollständige Liste der Bindungen des Betreibers
an, ohne Sicherheitskontext eines Principals. Er prüft über alle Mandanten, dass eine Referenz höchstens einem gehört
(`blf_installation_binding_claim`), auditiert Änderungen ohne Namen von Secrets und lässt nach einem Restore mit Angabe
keinen alten Stand gelten. Das alles braucht die neue Zuordnung auch.

## Entscheidung

Wir wählen **eine weitere Art der Bindung des Betreibers: Sie ordnet einer Zielbindung über Mandant, Fachdomäne und
`bindingId` Zugangsdaten und Gegenstellen zu. Eine Zielbindung ohne sie schreibt und liest nicht; ein Wechsel verlangt
keine neue Freigabe**.

1. **Zuordnung statt Feld.** `TargetBinding` erhält kein Feld für Zugangsdaten. Sonst wählte sie der vorlegende
   Principal der Fachdomäne.
2. **Referenzen und Workload-Identität.** Die Zuordnung nennt wie bei `iam` eine Liste von Referenzen, eine
   Workload-Identität oder beides, mindestens aber eine Angabe. Der Regelfall ist genau eine Referenz; mehrere braucht
   etwa ein Client-Zertifikat neben einem Token. Eine Workload-Identität hat keine Referenz.
3. **Mandant.** Eine Referenz gehört höchstens einem Mandanten, auch gegenüber Bindungen von `iam` und Quellen.
   Innerhalb eines Mandanten dürfen mehrere Bindungen dieselbe verwenden.
4. **Gegenstellen.** Die Zuordnung nennt die Gegenstellen, an die die Zugangsdaten gehen dürfen. Der `endpoint` der
   Zielbindung muss dazugehören; weitere braucht etwa der Abruf eines Tokens.
5. **Fehlt sie oder passt sie nicht,** ist allein diese Bindung nicht ausführbar. Zustand und Freigabe bleiben, Aufträge
   warten ohne Versuchsverbrauch, Entzüge werden als unerledigt gemeldet. Die Initialisierung scheitert nicht; der
   Betreiber übergibt die Zuordnungen ohnehin erst danach.
6. **Wechsel der Referenz.** Keine neue Vorlage, keine Sperre der Bindung, ein Audit-Ereignis ohne die Referenz. Die
   Freigabe der Fachdomäne galt Ziel, Bereich, Klassen und Umsetzung, nie den Zugangsdaten. Eine Rotation des Werts
   hinter derselben Referenz löst nichts aus.
7. **Zugangskennung.** Die Fachdomäne sieht je Bindung eine zufällige Kennung des Zugangs. Gleicher Zugang im Mandanten
   behält sie, ein anderer erhält eine neue. Sie sagt nichts über die Referenz. Was die Fachdomäne aus einem Wechsel
   folgert, entscheidet sie.
8. **Der neue Zugang beweist wenig.** Ein Konto mit weniger Leserechten sieht ein Objekt vielleicht nicht. „Nicht
   gefunden“ zählt deshalb für ein verwaltetes Objekt nur unter einem Zugang, unter dem es schon einmal gelesen wurde.
   Und ein Nachweis sicherer Fortsetzung nach unbekanntem Ausgang trägt nur, wenn er den Wechsel des Kontos einschließt.
9. **Vor der Freigabe** liest die Bibliothek nichts: Eine Session erhält allein die freigegebene Umsetzung. Liest eine
   Fachdomäne vorher selbst, etwa zur Prüfung der Eignung, tut sie das außerhalb der Bibliothek und braucht hier keine
   Zuordnung.

**Durchdacht:**

- **Unbekannte Ausgänge:** Ein Schlüssel zur Wiederholung gilt im Ziel oft je Konto. Nach einem Wechsel endet die
  Schreibsperre nur mit einem Nachweis, der das frühere und das neue Konto umfasst; sonst bleibt sie, und der blockierte
  Entzug wird gemeldet. Kehrt der Betreiber zum früheren Zugang zurück, gilt dessen Nachweis wieder.
- **Rechte und Fähigkeiten:** Die Vertragsnachweise gelten für eine Konfiguration (`SPEC-678` Nr. 2); die Rechte des
  Kontos gehören dazu. Fehlt ein Schreibrecht, scheitert der Aufruf und wird gemeldet. Ein fehlendes Leserecht muss der
  Connector als nicht lesbar melden, wo das Ziel es erkennen lässt; den Rest fängt Nr. 8 für Objekte ab. Verbirgt ein
  Ziel einzelne Mitglieder still, erkennt es niemand; gleiche Leserechte des neuen Kontos sind Betreiberpflicht.
- **Wert hinter derselben Referenz:** Das Framework sieht nicht, ob dahinter ein anderes Konto steht. Ein anderes Konto
  braucht eine andere Referenz; die Betreiberanleitung nennt das.
- **Mehrere Instanzen:** Die Zuordnung steht in der Datenhaltung, alle Instanzen verwenden denselben Stand. Eine Instanz
  gibt sie erst nach einer eigenen gelungenen Übergabe heraus. Übergeben zwei Instanzen verschiedene Listen, gilt die
  letzte, und jeder Wechsel ist auditiert; gleiche Listen sind Betreiberpflicht wie bei `iam`.
- **Wechsel während eines Auftrags:** Die Zuordnung wird je Aufruf geprüft. Ein laufender Aufruf bleibt; der nächste
  beginnt erst mit einer neuen Session.
- **Ablösung einer Bindung** nach [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md): Die Nachfolgerin hat
  eine eigene `bindingId` und braucht eine eigene Zuordnung, die der Betreiber vor der Freigabe übergeben kann. Mit
  denselben Referenzen bleibt die Zugangskennung gleich.
- **Restore:** Mit Angabe gilt keine Zuordnung der Sicherung, bis der Betreiber neu übergibt; so lebt kein widerrufener
  Zugang auf. Entzüge laufen nach der Übergabe. Ohne Angabe gilt der Stand der Datenhaltung.
- **Verwaltung im Mandanten:** Gesperrte und gelöschte Mandanten behandelt `SPEC-357` schon; die Zuordnung folgt dem.

## Fragen an den Operator

Keine. Dass der Betreiber allein zuordnet und kein Principal einen Wechsel freigibt, folgt aus
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Feld `secretRef` in `TargetBinding` | Kleinste Änderung am Typ | Ein Principal der Fachdomäne wählt die Zugangsdaten; widerspricht dem Lastenheft; ein Wechsel hielte die Bindung bis zur neuen Freigabe samt Entzügen an |
| B — Neuer Driven Port der Fachdomäne, der die Referenz je Bindung liefert | Frei für jede Anwendung | Die Fachdomäne statt des Betreibers bestimmt; Belegung über Mandanten, Audit und Restore müssten neu gebaut werden |
| C — Feste Zuordnung in der Komposition beim Start | Kein Datensatz | Ein Wechsel verlangt einen Neustart; Instanzen können still verschiedene Stände haben; kein Audit, keine Belegung über Mandanten |
| D — Jede Zielbindung als vorhandene Bindung `TARGET` übergeben | Keine neue Art | `TARGET` ist zugleich Freigabe einer Zielbindung der Fachdomäne `iam` und trägt deren Entfernen mit verworfenen Aufträgen |
| **E — Neue Art `DOMAIN_TARGET` am vorhandenen Port (gewählt)** | Belegung, Audit, Restore, Mandantenzustand und Betreiber-Eingang sind da | Eine neue Art, ein Datensatz für die Zugangskennung; der Betreiber pflegt die `bindingId` der Fachdomäne |

## Konsequenzen

- Positiv: Kein Principal kommt an Zugangsdaten; ein Wechsel hält keine Entzüge an.
- Negativ: Zwischen Initialisierung und Übergabe sind die Zielbindungen nicht ausführbar, wie die Ziele von `iam`.
- Negativ, akzeptiert: Der Bericht der Initialisierung nennt eine fehlende Zuordnung nicht, weil sie erst danach
  übergeben wird. Lesesicht, Auftrag, Audit und Log nennen sie.
- Negativ, akzeptiert: Fehlt ein verwaltetes Objekt nach einem Wechsel im Ziel und hat der neue Zugang es nie gelesen,
  bleibt die Ressource mehrdeutig, bis der frühere Zugang wieder gilt oder eine autorisierte Entscheidung den Auftrag
  beendet.
- Folgepflicht: Signaturstände von `blf-api` und `blf-provisioning-api`, Fälle `PRV-CT-83` bis `PRV-CT-87`, `PTC-CT-09`
  und `PTC-CT-10`, Betreiberanleitung (Zuordnung, gleiche Listen, Leserechte, Kontowechsel).

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-83` bis `PRV-CT-87`, `PTC-CT-09`, `PTC-CT-10`; `PRV-CT-14`, `PRV-CT-24` und `PRV-CT-27` bleiben | `make test` |
| Signaturstand | `OperatorBinding.kind`, `domainId`, `OperatorDeclarations.domainTargetAccess` in `blf-api`; `TargetSession`, `BindingView.accessId` in `blf-provisioning-api`; `TargetBinding` ohne Feld für Zugangsdaten | `make port-signaturen-check` |

## Entwurf der Spezifikation

Gilt erst mit der Annahme; bis dahin bleibt `spec/` unverändert. `BindingView` gehört zum Entwurf der Lesesichten auf
Zielbindungen; dieser Entwurf fügt ihm ein Feld an.

**SPEC-357 Nr. 1,** `OperatorBinding`: `kind: SOURCE | TARGET | DOMAIN_TARGET`, zusätzlich `domainId?: String`. Bezug
zusätzlich [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i).

**SPEC-357 Nr. 2,** neuer Buchstabe b):

> b) **Zuordnung für eine andere Fachdomäne:** Eine Bindung mit `DOMAIN_TARGET` ordnet der Zielbindung ihres Mandanten
> mit derselben `domainId` und `bindingId` (SPEC-675 Nr. 3) Zugangsdaten zu. Sie nennt `domainId`, nicht `iam`, als
> `adapterType` den `targetKind` der Zielbindung, mindestens einen Eintrag in `endpoints` und mindestens eine
> `SecretRef` in `secretRefs` oder eine `workloadIdentity`. Jede andere Angabe, auch `targetId`, `location`,
> `referenceSecretRefs`, `singleHolder` und `settings`, und `domainId` an einer anderen Art sind
> `OPERATOR_BINDING_INVALID`. Die Übergabe verlangt nicht, dass die Zielbindung schon besteht. Der Vergleich nach a)
> gilt über alle Arten. Mehrere Bindungen eines Mandanten dürfen dieselbe `SecretRef` nennen. Das Entfernen beendet
> allein die Zuordnung; Nr. 4 gilt nicht, und ein handelnder Principal ist nicht verlangt.

**SPEC-357 Nr. 3,** Zusatz am Ende:

> Zu jeder Bindung mit `DOMAIN_TARGET` führt `blf-security` die **Zugangskennung** `accessId`, eine zufällige UUID je
> Mandant und Zugang. Ein Zugang ist die Menge der `secretRefs` mit der `workloadIdentity`. Derselbe Zugang behält sie,
> auch nach Entfernen, Rückkehr und einer Übergabe nach einem Restore; ein anderer erhält eine neue. Sie wird nicht aus
> Referenz oder Wert berechnet. Ein neuer Wert hinter derselben Referenz ändert nichts.

**SPEC-357 Nr. 5,** Zusatz:

> Eine Bindung mit `DOMAIN_TARGET` liest allein `blf-provisioning` über `OperatorDeclarations.domainTargetAccess`; die
> Regeln zum Mandantenzustand und zur gelungenen Übergabe der Instanz gelten auch für sie.

**SPEC-440 Nr. 6,** `OperatorDeclarations` zusätzlich:

```text
domainTargetAccess(tx, tenantId, domainId, bindingId): DomainTargetAccess?            // SPEC-357 Nr. 2 b)
DomainTargetAccess { accessId: UUID, adapterType, endpoints[] { scheme, host, port }, secretRefs[], workloadIdentity? }
```

**Datensätze,** neben `blf_operator_binding`:

> `blf_operator_access` (Zugangskennungen, SPEC-357 Nr. 3), `blf-security`, Schlüssel `access_key`, der SHA-256 über das
> kanonische JSON des Zugangs; er verlässt `blf-security` nicht.

**SPEC-674 Nr. 4 a),** Zusatz: „Eine Bindung mit `DOMAIN_TARGET` ist keine Zielbindung der Fachdomäne `iam`.“

**SPEC-675 Nr. 3,** nach dem Typblock:

> `bindingId` hat die Form nach SPEC-357 Nr. 2 und ist je Mandant über alle Fachdomänen eindeutig; eine Vorlage mit
> anderer Form oder einer Kennung einer anderen Fachdomäne ist `SCHEMA_VALIDATION_FAILED`.

**SPEC-675 Nr. 5,** `BindingView` zusätzlich `accessId: UUID?`, und in den Regeln zum Lesen:

> `accessId` ist die Zugangskennung der Zuordnung (SPEC-357 Nr. 3), leer ohne Zuordnung. `findings` nennt am Ende
> `BINDING_VIOLATION`, wenn die Zuordnung nach SPEC-677 Nr. 2 a) 5. fehlt oder nicht passt.

**SPEC-675 Nr. 6,** Zusatz nach der Tabelle:

> Bei einer Fachdomäne außer `iam` ist die Abwesenheit einer Ressource mit Eigentumsnachweis oder mit einer Operation in
> `APPLIED` oder `UNKNOWN` allein unter einem Zugang nachgewiesen (SPEC-357 Nr. 3), unter dem die Bibliothek sie schon
> gelesen hat; unter einem anderen ist sie mehrdeutig (Rang 1). Die Bibliothek führt je solcher Ressource die
> Zugangskennungen, unter denen sie gelesen wurde.

**SPEC-677 Nr. 2 a),** neue Ziffer nach 4.:

> 5. Bei einer Fachdomäne außer `iam` muss eine Zuordnung des Betreibers bestehen (SPEC-357 Nr. 2 b)), deren
>    `adapterType` der `targetKind` ist und deren `endpoints` Schema, Host und Port des `endpoint` der Bindung nennt.
>    Sonst gilt `BINDING_VIOLATION`. Der Versuch verbraucht keinen Versuch; der Auftrag geht nach `RETRYABLE` und wartet
>    die Höchstwartezeit nach SPEC-166, nie nach `QUARANTINED`. Trägt er diesen Code schon aus seinem letzten Versuch,
>    entstehen weder Audit-Ereignis noch Meldung erneut, auch nicht `PROTECTIVE_MEASURE_BLOCKED`. Wechselt die
>    Zugangskennung zwischen zwei Aufrufen eines Versuchs, beginnt kein weiterer Aufruf mit der bisherigen Session; der
>    Auftrag geht ohne Versuchsverbrauch nach `RETRYABLE` und beginnt mit dem Vorab-Abgleich neu.

**SPEC-677 Nr. 3,** nach „und deren für die Fortsetzung maßgebliche Angaben“: „, bei einer Fachdomäne außer `iam` auch
die Zugangskennung“. Nach dem Satz zu „Eine bloß gleich benannte Garantie der neuen Umsetzung reicht nicht.“:

> Weicht die aktuelle Zugangskennung von der des Aufrufs ab, muss der Nachweis auch den Wechsel des Kontos einschließen,
> bei a) die Geltung des Schlüssels über beide Konten. Fehlt das, bleibt die Sperre; mit dem früheren Zugang gilt der
> frühere Nachweis wieder.

**SPEC-678 Nr. 1,** `TargetSession`:

```text
TargetSession { tenantId: TenantId, binding: TargetBinding, endpoints: List<TargetEndpoint>, secrets: List<SecretRef>,
                workloadIdentity: Text?, attemptId: UUID }
TargetEndpoint { scheme: Text, host: Text, port: Int }
```

Im Absatz darunter statt „`secrets` ist allein die Referenz, aufgelöst je Versuch.“:

> `endpoints`, `secrets` und `workloadIdentity` stammen aus der Zuordnung des Betreibers (SPEC-357 Nr. 2 b)), für `iam`
> aus dessen Zielbindung; `secrets` enthält allein Referenzen, aufgelöst je Versuch. Vor der Freigabe der Bindung gibt
> es keine Session, auch keine lesende. Der Connector verwendet die Zugangsdaten allein gegenüber `endpoints`, auch beim
> Abruf eines Tokens und bei Weiterleitungen. Erkennt er, dass dem Konto ein Leserecht fehlt, ist das Ergebnis
> `UNREADABLE`, nie `ABSENT` und nie eine kürzere Menge von Feldern oder Mitgliedern.

**SPEC-679 Nr. 1,** Zusatz:

> Ohne passende Zuordnung (SPEC-677 Nr. 2 a) 5.) beginnt kein Lauf (`BINDING_VIOLATION`); wechselt die Zugangskennung
> während eines Laufs, endet er `INCOMPLETE`.

**SPEC-681,** Einleitung, zu den daneben geltenden Codes:

> `BINDING_VIOLATION` heißt, dass die Zuordnung des Betreibers für Ziel und Zugangsdaten fehlt oder nicht passt
> (SPEC-677 Nr. 2 a) 5.); anders als bei `iam` wartet der Auftrag.

**SPEC-682 Nr. 1,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-83` | i), Negative (Mandantengrenze) | Zwei Bindungen eines Mandanten mit derselben Referenz: beide Aufträge `VERIFIED`, der Connector erhält genau die zugeordneten Referenzen, Gegenstellen und Workload-Identität; ebenso allein mit Workload-Identität und mit zwei Referenzen. Dieselbe Referenz in einem zweiten Mandanten, als `DOMAIN_TARGET`, als `TARGET` und als Quelle: Übergabe `OPERATOR_BINDING_INVALID`, kein Stand geändert, der andere Mandant nicht genannt. `domainId` `iam`, ohne Referenz und Workload-Identität, mit `targetId` bzw. `settings`: abgewiesen. `proposeBinding` mit einem Punkt in `bindingId` oder der Kennung einer anderen Fachdomäne: `SCHEMA_VALIDATION_FAILED` |
| `PRV-CT-84` | e), i) | Zwei `ACTIVE`-Bindungen, eine ohne Zuordnung, je eigener Lauf auch mit anderem Port, anderem `adapterType` und einer Zuordnung allein unter anderer Fachdomäne: Initialisierung `READY`; die Bindung bleibt `ACTIVE` mit gleicher `version`; kein Aufruf von `SecretProvider` oder Connector, `RETRYABLE` mit `BINDING_VIOLATION`, `attempts` unverändert; über drei Runden mit gestellter Uhr genau eine Abweisung im Audit und bei einer Schutzmaßnahme ein `PROTECTIVE_MEASURE_BLOCKED`; `findings` nennt den Code, ein Bestandslauf beginnt nicht. Die andere Bindung arbeitet. Nach der Übergabe läuft der Entzug ohne Freigabe |
| `PRV-CT-85` | e), i) | Wechsel der Referenz: Bindung `ACTIVE`, gleiche `version`, ein offener Entzug läuft mit der neuen; `accessId` neu, genau ein `OPERATOR_BINDING_CHANGE` mit `bindingId`. Neuer Wert hinter derselben Referenz: `accessId` gleich, kein Ereignis, der nächste Versuch löst neu auf. Rückkehr: frühere `accessId`. Wechsel zwischen zwei Aufrufen eines Auftrags: kein weiterer Aufruf mit der alten Session, danach Vorab-Abgleich und `VERIFIED`. Weder Referenz noch Wert noch ein Hash davon in Lesesicht, Audit, Fehler, Log, Trace und Metrik |
| `PRV-CT-86` | e), f) | Schreibsperre aus einem Aufruf unter Zugang A, danach Zugang B: mit `IDEMPOTENCY_KEY` ohne Nachweis über beide Konten kein Schreibaufruf, `PROTECTIVE_MEASURE_BLOCKED` für die Schutzmaßnahme; mit Nachweis oder nach Rückkehr zu A läuft der Entzug. Unter B liefert der Connector für eine verwaltete Ressource `ABSENT`: der Entzug ist nicht `VERIFIED`, keine Anlage, gemeldet; nach einem Lesen unter B zählt ein späteres `ABSENT` |
| `PRV-CT-87` | j) | Restore mit Angabe: vor der erneuten Übergabe kein Zugriff auf Ziel oder Zugangsdaten; danach läuft der Entzug, der erweiternde Auftrag bleibt `HELD`. Zwei Instanzen, eine ohne gelungene Übergabe: Die andere führt aus. Mandant gesperrt: kein Zugriff |

**SPEC-682 Nr. 2,** neue Fälle:

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-09` | Konto ohne Leserecht auf das Objekt bzw. auf Felder oder Mitglieder, soweit das Ziel das erkennen lässt | `UNREADABLE`, nie `ABSENT` oder eine kürzere Menge |
| `PTC-CT-10` | Ziel leitet auf eine Gegenstelle außerhalb von `endpoints`; Token-Abruf an einer Gegenstelle innerhalb | keine Verbindung und keine Zugangsdaten dorthin; Token-Abruf gelingt |

**Sicht:** [ARC-090](../../../spec/architecture.md#arc-090): `OperatorBindingPort` nimmt auch die „Zuordnung von
Zugangsdaten zu Zielbindungen anderer Fachdomänen“ entgegen. [ARC-222](../../../spec/architecture.md#arc-222), ein Satz:
„Zugangsdaten und Gegenstellen einer Zielbindung ordnet allein der Betreiber zu; die Bibliothek liest sie über
`OperatorDeclarations`.“

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Belegung über Mandanten | `DOMAIN_TARGET` nicht in der Belegung; Vergleich je Art | `PRV-CT-83` |
| Eindeutige Kennung | Form oder andere Fachdomäne nicht geprüft | `PRV-CT-83` |
| Gleiche Referenz im Mandanten | Belegung je Bindung | `PRV-CT-83` |
| Prüfung vor dem Zugriff | `SecretProvider` vor der Prüfung gerufen; `endpoint` nicht verglichen; `domainId` nicht verglichen | `PRV-CT-84` |
| Nur diese Bindung | Initialisierung scheitert, Bindung `BLOCKED` oder Auftrag `QUARANTINED` | `PRV-CT-84` |
| Meldung einmal | Ereignis je Runde | `PRV-CT-84` |
| Wechsel ohne Freigabe | Bindung wird `PROPOSED` oder `BLOCKED` | `PRV-CT-85` |
| Zugangskennung | aus der Referenz berechnet; bei Rückkehr neu; je Aufruf nicht geprüft | `PRV-CT-85` |
| Redaction | Referenz im Audit oder in der Lesesicht | `PRV-CT-85` |
| Unbekannter Ausgang | Zugangskennung nicht im Aufrufkontext | `PRV-CT-86` |
| Abwesenheit | `ABSENT` unter neuem Zugang zählt | `PRV-CT-86` |
| Restore | Stand der Sicherung gilt | `PRV-CT-87` |
| Leserecht, Gegenstelle | `ABSENT` statt `UNREADABLE`; Weiterleitung verfolgt | `PTC-CT-09`, `PTC-CT-10` |

**Gesucht nach** `SecretRef`, `secretRefs`, `TargetSession`, `workloadIdentity`, `OperatorDeclarations`,
`OperatorBinding`, `blf_operator_binding`, `blf_installation_binding_claim`, `BINDING_VIOLATION`, `kind = TARGET`,
„Zugangsdaten“ im Lastenheft. Gelesen und mit ihrem Ausgang: `SPEC-357` Nr. 1, 2, 3, 5, `SPEC-440` Nr. 6, `SPEC-674`
Nr. 4 a), `SPEC-675` Nr. 5 und 6, `SPEC-677` Nr. 2 a) und Nr. 3, `SPEC-678` Nr. 1, `SPEC-679` Nr. 1, `SPEC-681`,
`SPEC-682` — geändert; `SPEC-357` Nr. 4, 6 und 7, `SPEC-453` — bleiben, gelten `TARGET` und `iam`; `SPEC-095` f),
`SPEC-141` Nr. 1 und `SEC-45` — bleiben, sie gelten schon für jedes Ziel; `SPEC-139` (`BINDING_VIOLATION` mit
Quarantäne) — bleibt, gilt den Aufträgen von `iam`; `SPEC-501` (`referenceSecretRefs`) — bleibt, allein `TARGET`;
`SPEC-678` Nr. 2 (Nachweis je Konfiguration) — bleibt.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet ein Ziel, dessen Zugangsdaten nicht je Bindung, sondern je Ressource verschieden sein
müssen; oder ein Betreiber meldet, dass Ressourcen nach einem Kontowechsel wegen nie gelesener Objekte mehrdeutig
blieben, jeweils festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open PAM | unabhängig entscheidbar von [ADR-0168](0168-fehlender-connector-einer-nicht-iam-bindung.md) und [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
