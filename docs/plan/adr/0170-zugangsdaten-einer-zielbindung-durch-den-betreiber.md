# ADR-0170: Zugangsdaten einer Zielbindung außer `iam` ordnet der Betreiber zu

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j), l),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), f),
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
Nr. 4 a) und b),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3, 5, 6 und Nr. 7
b), [SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
3, 4 und 5, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1 und
2, [SPEC-680](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne) Nr. 2,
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
7. **Zugangskennung.** Die Fachdomäne sieht je Bindung eine zufällige Kennung des Zugangs. Gleicher Zugang in Mandant
   und Fachdomäne behält sie, ein anderer erhält eine neue. Sie sagt nichts über die Referenz. Was die Fachdomäne aus
   einem Wechsel folgert, entscheidet sie.
8. **Der neue Zugang beweist wenig.** Ein Konto mit weniger Leserechten sieht ein Objekt oder ein Mitglied vielleicht
   nicht. Kein Entzug gilt deshalb als erfüllt, nur weil das neue Konto etwas nicht sieht:
   - Fehlt das ganze Objekt, zählt „nicht gefunden“ nur unter einem Zugang, unter dem die Bibliothek das Objekt schon
     vorgefunden hat, oder wenn seine Abwesenheit schon vorher verifiziert war. Eine gescheiterte Anlage läuft unter
     demselben Zugang wie bisher weiter.
   - Fehlt ein Mitglied oder Feldwert, den der letzte bestätigte Stand führte, sendet die Bibliothek den Entzug
     trotzdem.
   - Ein Nachweis sicherer Fortsetzung nach unbekanntem Ausgang trägt nur, wenn er den Wechsel des Kontos einschließt.
9. **Ausweg.** Damit eine Ressource nicht für immer gesperrt bleibt, wenn ihr Objekt wirklich weg ist und der frühere
   Zugang nicht mehr gilt, kann eine berechtigte Person die Abwesenheit bestätigen. Das ist eine auditierte Entscheidung
   am Auftrag; eine Sperre wegen unbekannten Ausgangs hebt sie nicht auf. Sie gilt ebenso nach einer Ablösung nach
   [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md).
10. **Start einer Instanz.** Bis zu ihrer ersten Übergabe übernimmt eine Instanz keinen Auftrag. Bleibt die Übergabe
    länger als die Höchstwartezeit aus, meldet sie jeden fälligen Auftrag einmal. Mit der Übergabe laufen wartende
    Aufträge sofort.
11. **Vor der Freigabe** liest die Bibliothek nichts: Eine Session erhält allein die freigegebene Umsetzung. Liest eine
   Fachdomäne vorher selbst, etwa zur Prüfung der Eignung, tut sie das außerhalb der Bibliothek und braucht hier keine
   Zuordnung.

**Durchdacht:**

- **Unbekannte Ausgänge:** Ein Schlüssel zur Wiederholung gilt im Ziel oft je Konto. Nach einem Wechsel endet die
  Schreibsperre nur mit einem Nachweis, der das frühere und das neue Konto umfasst; sonst bleibt sie, und der blockierte
  Entzug wird gemeldet. Kehrt der Betreiber zum früheren Zugang zurück, gilt dessen Nachweis wieder.
- **Rechte und Fähigkeiten:** Die Vertragsnachweise gelten für eine Konfiguration (`SPEC-678` Nr. 2); die Rechte des
  Kontos gehören dazu. Fehlt ein Schreibrecht, scheitert der Aufruf und wird gemeldet. Ein fehlendes Leserecht muss der
  Connector als nicht lesbar melden, wo das Ziel es erkennen lässt; den Rest fängt Nr. 8 ab. Verbirgt ein Ziel einzelne
  Mitglieder still, sendet die Bibliothek einen offenen Entzug trotzdem; gleiche Leserechte bleiben Betreiberpflicht.
- **Wert hinter derselben Referenz:** Das Framework sieht nicht, ob dahinter ein anderes Konto steht. Ein anderes Konto
  braucht eine andere Referenz; die Betreiberanleitung nennt das.
- **Mehrere Instanzen:** Die Zuordnung steht in der Datenhaltung, alle Instanzen verwenden denselben Stand. Eine Instanz
  gibt sie erst nach einer eigenen gelungenen Übergabe heraus. Bleibt sie bei einer aus, hält das die anderen nicht auf:
  Ein von ihr gemeldeter Auftrag bleibt fällig, und sie übernimmt ihn nicht erneut. Übergeben zwei Instanzen
  verschiedene Listen, gilt die letzte, und jeder Wechsel ist auditiert; gleiche Listen sind Betreiberpflicht wie bei
  `iam`.
- **Wechsel während eines Auftrags:** Die Zuordnung wird je Aufruf geprüft. Ein laufender Aufruf bleibt; der nächste
  beginnt erst mit einer neuen Session.
- **Ablösung einer Bindung** nach [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md): Die Nachfolgerin hat
  eine eigene `bindingId` und braucht eine eigene Zuordnung, die der Betreiber vor der Freigabe übergeben kann. Mit
  denselben Referenzen bleibt die Zugangskennung gleich. Hat die Vorgängerin eine passende Zuordnung und die
  Nachfolgerin keine, wird die Freigabe abgewiesen; sonst stünden Entzüge still, die gerade noch liefen.
- **Restore:** Nach jeder Initialisierung übergibt der Betreiber die Zuordnungen, ob mit oder ohne Restore; bis dahin
  schreibt die Instanz nicht, wie bei `iam`. Das ist keine Sperre nach dem Restore, und Entzüge laufen mit der Übergabe
  sofort. Mit Angabe gilt zusätzlich kein Stand der Sicherung, sodass kein widerrufener Zugang auflebt.
- **Verwaltung im Mandanten:** Gesperrte und gelöschte Mandanten behandelt `SPEC-357` schon; die Zuordnung folgt dem.

## Fragen an den Operator

Darf eine berechtigte Person bestätigen, dass ein verwaltetes Objekt im Ziel nicht mehr besteht, wenn die Bibliothek es
nach einem Wechsel von Konto oder Connector nicht selbst belegen kann (Nr. 9)? Das Lastenheft verlangt „nachgewiesene
Zielabwesenheit“ ([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) (3))
und sagt nicht, ob die Erklärung einer Person sie nachweisen kann. Für die unsichere Wiederholung erlaubt es in f) die
Fortsetzung „durch autorisierte, auditierte Freigabe unter den weiterhin geltenden Schutzgrenzen“.

**Empfehlung: ja.** Irrt die Person, bleibt ein Zugriff bestehen, den die Bibliothek für beendet hält; Person und
Zeitpunkt stehen im Audit, und zeigt ein späteres Lesen das Objekt, wird es als Abweichung gemeldet. Bei Nein entfallen
Nr. 9 und der Fall `PRV-CT-88`; eine solche Ressource bleibt gesperrt, bis der frühere Zugang wieder gilt, nach einer
Ablösung auf Dauer. Der übrige Entwurf hängt nicht daran.

Keine Frage ist, dass der Betreiber allein zuordnet und kein Principal einen Wechsel freigibt; das folgt aus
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
  übergeben wird. Lesesicht, Auftrag, Audit und das Log nach jeder Übergabe nennen sie.
- Negativ, akzeptiert: Fehlt ein verwaltetes Objekt nach einem Wechsel im Ziel und hat der neue Zugang es nie
  vorgefunden, bleibt die Ressource mehrdeutig, bis der frühere Zugang wieder gilt oder eine berechtigte Person die
  Abwesenheit bestätigt.
- Negativ, akzeptiert: Nach einem Kontowechsel kann ein Entzug gesendet werden, dessen Wirkung schon besteht. Weist das
  Ziel ihn ab, entscheidet eine Person über den Auftrag.
- Folgepflicht: Signaturstände von `blf-api` und `blf-provisioning-api`, Fälle `PRV-CT-83` bis `PRV-CT-88`, `PTC-CT-09`
  und `PTC-CT-10`, Betreiberanleitung (Zuordnung, gleiche Listen, Leserechte, Kontowechsel, Bestätigung der
  Abwesenheit).

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-83` bis `PRV-CT-88`, `PTC-CT-09`, `PTC-CT-10`; `PRV-CT-14`, `PRV-CT-24` und `PRV-CT-27` bleiben | `make test` |
| Signaturstand | `OperatorBinding.kind`, `domainId`, `OperatorDeclarations.domainTargetAccess` in `blf-api`; `TargetSession`, `BindingView.accessId` und `CONFIRM_ABSENT` in `blf-provisioning-api`; `TargetBinding` ohne Feld für Zugangsdaten | `make port-signaturen-check` |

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
> `OPERATOR_BINDING_INVALID`. Der Vorbehalt für Kennungen ausgelieferter Adapter gilt für `DOMAIN_TARGET` nicht. Die
> Übergabe verlangt nicht, dass die Zielbindung schon besteht. Der Vergleich nach a) gilt über alle Arten. Mehrere
> Bindungen eines Mandanten dürfen dieselbe `SecretRef` nennen. Das Entfernen beendet allein die Zuordnung; Nr. 4 gilt
> nicht, und ein handelnder Principal ist nicht verlangt.

**SPEC-357 Nr. 3,** Zusatz am Ende:

> Zu jeder Bindung mit `DOMAIN_TARGET` führt `blf-security` die **Zugangskennung** `accessId`, eine zufällige UUID je
> Mandant, Fachdomäne und Zugang. Ein Zugang ist die Menge der `secretRefs` mit der `workloadIdentity`. Derselbe Zugang
> behält sie, auch nach Entfernen, Rückkehr und einer Übergabe nach einem Restore; ein anderer erhält eine neue. Sie
> wird nicht aus Referenz oder Wert berechnet. Ein neuer Wert hinter derselben Referenz ändert nichts.

**SPEC-357 Nr. 5,** Zusatz:

> Eine Bindung mit `DOMAIN_TARGET` liest allein `blf-provisioning` über `OperatorDeclarations.domainTargetAccess`; die
> Regeln zum Mandantenzustand und zur gelungenen Übergabe der Instanz gelten auch für sie.

**SPEC-440 Nr. 6,** `OperatorDeclarations` zusätzlich:

```text
domainTargetAccess(tx, tenantId, domainId, bindingId): DomainTargetAccess?            // SPEC-357 Nr. 2 b)
DomainTargetAccess { accessId: UUID, adapterType, endpoints[] { scheme, host, port }, secretRefs[], workloadIdentity? }
```

**Datensätze,** neben `blf_operator_binding`:

> `blf_operator_access` (Zugangskennungen, SPEC-357 Nr. 3), `blf-security`, Schlüssel `tenant_id`, `domain_id` und
> `access_key`, der SHA-256 über das kanonische JSON des Zugangs; er verlässt `blf-security` nicht.

**SPEC-674 Nr. 4 a),** Zusatz: „Eine Bindung mit `DOMAIN_TARGET` ist keine Zielbindung der Fachdomäne `iam`.“ **Nr. 4
b),** nach „ohne dass die Übergabe scheitert“: „; eine Kennung einer anderen Fachdomäne weist sie ab (SPEC-675 Nr. 3)“.

**SPEC-675 Nr. 3,** nach dem Typblock:

> `bindingId` hat die Form nach SPEC-357 Nr. 2 und ist je Mandant über alle Fachdomänen eindeutig; eine Vorlage mit
> anderer Form oder einer Kennung einer anderen Fachdomäne ist `SCHEMA_VALIDATION_FAILED`; eine Übergabe mit `TARGET`,
> deren `bindingId` eine Bindung einer anderen Fachdomäne trägt, ist `OPERATOR_BINDING_INVALID`.

**SPEC-675 Nr. 5,** `BindingView` zusätzlich `accessId: UUID?`, und in den Regeln zum Lesen:

> `accessId` ist die Zugangskennung der Zuordnung (SPEC-357 Nr. 3), leer ohne Zuordnung. `findings` nennt am Ende
> `BINDING_VIOLATION`, wenn die Zuordnung nach SPEC-677 Nr. 2 a) 5. fehlt oder nicht passt, außer in `RETIRED`.

**SPEC-675 Nr. 6,** Zusatz nach der Tabelle:

> **Abwesenheit unter dem aktuellen Zugang:** Bei einer Fachdomäne außer `iam` ist `ABSENT` im Vorab-Abgleich und im
> Bestandslauf für eine Ressource mit Eigentumsnachweis oder mit einer Operation in `APPLIED` oder `UNKNOWN` mehrdeutig
> (Rang 1), wenn die Bibliothek sie unter dem aktuellen Zugang (SPEC-357 Nr. 3) nie vorgefunden hat (`FOUND`); ein
> früheres `ABSENT` zählt nicht. Ausgenommen ist eine Ressource, deren Abwesenheit zuletzt verifiziert wurde und für die
> seither kein Schreibaufruf gesendet wurde, und eine Anlage, deren Ausgang nach SPEC-677 Nr. 3 als nicht gewirkt
> geklärt ist. Verlangt der Sollzustand Anwesenheit, genügt außerdem, dass jeder Schreibaufruf für die Ressource unter
> dem aktuellen Zugang gesendet wurde: Die Anlage wird dann nach SPEC-677 Nr. 3 fortgesetzt. Einen Entzug erfüllt das
> nicht. Die Bibliothek führt je solcher Ressource die Zugangskennungen, unter denen sie sie vorgefunden und beschrieben
> hat.

**SPEC-675 Nr. 7 b),** Zusatz, wenn die Ablösung einer Zielbindung angenommen ist:

> Hat die Vorgängerin eine passende Zuordnung (SPEC-677 Nr. 2 a) 5.) und die Nachfolgerin keine, ist die Freigabe
> `BINDING_VIOLATION`, auditiert und ohne Wirkung.

**SPEC-677 Nr. 2 a),** neue Ziffer nach 4.:

> 5. Bei einer Fachdomäne außer `iam` muss eine Zuordnung des Betreibers bestehen (SPEC-357 Nr. 2 b)), deren
>    `adapterType` der `targetKind` ist und deren `endpoints` Schema, Host und Port des `endpoint` der Bindung nennt.
>    Sonst gilt `BINDING_VIOLATION`. Der Versuch verbraucht keinen Versuch; der Auftrag geht nach `RETRYABLE` und wartet
>    die Höchstwartezeit nach SPEC-166, nie nach `QUARANTINED`. Trägt er diesen Code schon aus seinem letzten Versuch,
>    entstehen weder Audit-Ereignis noch Meldung erneut, auch nicht `PROTECTIVE_MEASURE_BLOCKED`. Wechselt die
>    Zugangskennung zwischen zwei Aufrufen eines Versuchs, beginnt kein weiterer Aufruf mit der bisherigen Session; der
>    Auftrag geht ohne Versuchsverbrauch nach `RETRYABLE` und beginnt mit dem Vorab-Abgleich neu.
>    Vor der ersten gelungenen Übergabe der Instanz im Mandanten (SPEC-357 Nr. 5) übernimmt sie dort keinen Auftrag
>    einer Fachdomäne außer `iam`. Bleibt die Übergabe länger als die Höchstwartezeit nach SPEC-166 seit `READY` aus,
>    übernimmt sie einen fälligen Auftrag allein, um ihn mit `BINDING_VIOLATION` zu melden, und nur, wenn er diesen Code
>    nicht schon trägt; er bleibt dabei sofort fällig.
>    Nach jeder gelungenen Übergabe setzt die Bibliothek die nach dieser Ziffer wartenden Aufträge jeder Bindung mit
>    passender Zuordnung auf sofort fällig. Außerdem schreibt sie je `ACTIVE`-Bindung des Mandanten ohne passende
>    Zuordnung und je Zuordnung ohne Zielbindung einen Logeintrag der Stufe `WARN` mit `tenant_id`, Fachdomäne und
>    `bindingId`.

**SPEC-677 Nr. 3,** nach „und deren für die Fortsetzung maßgebliche Angaben“: „, bei einer Fachdomäne außer `iam` auch
die Zugangskennung“. Nach dem Satz zu „Eine bloß gleich benannte Garantie der neuen Umsetzung reicht nicht.“:

> Weicht die aktuelle Zugangskennung von der des Aufrufs ab, muss der Nachweis auch den Wechsel des Kontos einschließen,
> bei a) die Geltung des Schlüssels über beide Konten. Fehlt das, bleibt die Sperre; mit dem früheren Zugang gilt der
> frühere Nachweis wieder.

**SPEC-677 Nr. 4,** Zusatz:

> Fehlt bei einer Fachdomäne außer `iam` ein Mitglied oder Feldwert, den ein Entzug entfernt, beim Lesen, obwohl der
> letzte bestätigte Stand oder ein seither gesendeter Aufruf ihn führte, und stammt dieser Stand oder Aufruf aus einem
> anderen Zugang als dem aktuellen (SPEC-357 Nr. 3), gilt der Entzug nicht schon deshalb als erfüllt: Er wird gesendet
> und ist erst nach `APPLIED` und erneutem Lesen `VERIFIED`. Das gilt für jeden Versuch, bis der Aufruf unter dem
> aktuellen Zugang `APPLIED` ist. Weist das Ziel ihn ab, geht der Auftrag nach `QUARANTINED` und wird gemeldet.

**SPEC-677 Nr. 5,** `decision` zusätzlich `CONFIRM_ABSENT`, und am Ende:

> `CONFIRM_ABSENT` ist die Erklärung der entscheidenden Person, dass das Objekt der Ressource im Ziel nicht mehr
> besteht. Sie ist allein an einem Auftrag einer Fachdomäne außer `iam` in `QUARANTINED` zulässig, dessen Ressource
> keine Schreibsperre trägt und allein deshalb mehrdeutig ist, weil `ABSENT` nach SPEC-675 Nr. 6 oder nach einer
> Ablösung nicht zählt; sonst ist sie `PROVISIONING_ORDER_STATE_INVALID`. Der Auftrag beginnt wie bei `RESUME` mit
> Lesen. Ist das Ergebnis wieder `ABSENT`, gilt die Abwesenheit als verifiziert; bei `FOUND` und `UNREADABLE` hat die
> Erklärung keine Wirkung. Zeigt ein späteres Lesen das Objekt, ohne dass seither eine Anlage gesendet wurde, gilt sie
> nicht mehr, und der Befund wird als Abweichung gemeldet.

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

**SPEC-679 Nr. 2,** Zusatz: „Eine bestätigte Abwesenheit (SPEC-677 Nr. 5) steht mit `transition` `ABSENCE_CONFIRMED` und
der entscheidenden Person im Audit.“

**SPEC-680 Nr. 2,** nach „etwa eine Schreib- oder Versionssperre (SPEC-677 Nr. 2)“: „, eine nach der Initialisierung
ausstehende Übergabe des Betreibers (SPEC-357 Nr. 5)“.

**SPEC-681,** Einleitung, zu den daneben geltenden Codes:

> `BINDING_VIOLATION` heißt, dass die Zuordnung des Betreibers für Ziel und Zugangsdaten fehlt oder nicht passt
> (SPEC-677 Nr. 2 a) 5.); anders als bei `iam` wartet der Auftrag. `PROVISIONING_ORDER_STATE_INVALID` heißt, dass die
> Entscheidung zum Zustand oder Grund des Auftrags nicht passt (SPEC-677 Nr. 5).

**SPEC-682 Nr. 1,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-83` | i), Negative (Mandantengrenze) | Zwei Bindungen eines Mandanten mit derselben Referenz: beide Aufträge `VERIFIED`, der Connector erhält genau die zugeordneten Referenzen, Gegenstellen und Workload-Identität; ebenso allein mit Workload-Identität und mit zwei Referenzen. Dieselbe Referenz in einem zweiten Mandanten, als `DOMAIN_TARGET`, als `TARGET` und als Quelle: Übergabe `OPERATOR_BINDING_INVALID`, kein Stand geändert, der andere Mandant nicht genannt. `domainId` `iam`, ohne Referenz und Workload-Identität, mit `targetId` bzw. `settings`: abgewiesen. `proposeBinding` mit einem Punkt in `bindingId` oder der Kennung einer anderen Fachdomäne: `SCHEMA_VALIDATION_FAILED`; Übergabe eines `TARGET` mit der Kennung einer Bindung einer anderen Fachdomäne: `OPERATOR_BINDING_INVALID`. `targetKind` gleich der Kennung eines ausgelieferten Adapters: angenommen |
| `PRV-CT-84` | e), i) | Zwei `ACTIVE`-Bindungen, eine ohne Zuordnung, je eigener Lauf auch mit anderem Port, anderem `adapterType` und einer Zuordnung allein unter anderer Fachdomäne: Initialisierung `READY`; die Bindung bleibt `ACTIVE` mit gleicher `version`; kein Aufruf von `SecretProvider` oder Connector, `RETRYABLE` mit `BINDING_VIOLATION`, `attempts` unverändert; über drei Runden mit gestellter Uhr genau eine Abweisung im Audit und bei einer Schutzmaßnahme ein `PROTECTIVE_MEASURE_BLOCKED`; `findings` nennt den Code, ein Bestandslauf beginnt nicht. Die andere Bindung arbeitet. Je ein `WARN`-Eintrag für die Bindung ohne Zuordnung und für eine Zuordnung mit unbekannter `bindingId`, ohne fälligen Auftrag, und keiner für die passende. Nach der Übergabe läuft der Entzug ohne Freigabe und ohne weiteres Warten. Ablösung mit passender Zuordnung allein der Vorgängerin: Freigabe `BINDING_VIOLATION`, beide Bindungen unverändert; mit Zuordnung der Nachfolgerin gelingt sie |
| `PRV-CT-85` | e), i) | Wechsel der Referenz: Bindung `ACTIVE`, gleiche `version`, ein offener Entzug läuft mit der neuen; `accessId` neu, genau ein `OPERATOR_BINDING_CHANGE` mit `bindingId`. Neuer Wert hinter derselben Referenz: `accessId` gleich, kein Ereignis, der nächste Versuch löst neu auf. Rückkehr: frühere `accessId`. Derselbe Zugang in einer zweiten Fachdomäne: andere `accessId`. Wechsel zwischen zwei Aufrufen eines Auftrags: kein weiterer Aufruf mit der alten Session, danach Vorab-Abgleich und `VERIFIED`. Weder Referenz noch Wert noch ein Hash davon in Lesesicht, Audit, Fehler, Log, Trace und Metrik |
| `PRV-CT-86` | e), f) | Schreibsperre aus einem Aufruf unter Zugang A, danach Zugang B: mit `IDEMPOTENCY_KEY` ohne Nachweis über beide Konten kein Schreibaufruf, `PROTECTIVE_MEASURE_BLOCKED` für die Schutzmaßnahme; mit Nachweis oder nach Rückkehr zu A läuft der Entzug. Unter B liefert der Connector für eine verwaltete Ressource `ABSENT`: der Entzug ist nicht `VERIFIED`, keine Anlage, gemeldet; ein zweites `ABSENT` unter B zählt weiter nicht; nach einem `FOUND` unter B zählt ein späteres. Eine Anlage mit Timeout ohne Wirkung wird unter demselben Zugang nach dem Nachweis fortgesetzt; verlangt der Sollzustand nach einer Anlage in `APPLIED`, die nie gelesen wurde, Abwesenheit, ist der Entzug bei `ABSENT` nicht erfüllt. Eine unter A verifiziert gelöschte Ressource lässt sich unter B neu anlegen, und eine neue Schutzmaßnahme ist erfüllt. Unter B fehlt ein zuvor bestätigtes Mitglied bzw. ein Feldwert im Ergebnis, sein Entzug ist offen: genau ein Aufruf wird gesendet, auch wenn ein erster Versuch nach dem Lesen abbrach; bei `REJECTED` `QUARANTINED`, nie `VERIFIED` |
| `PRV-CT-87` | j) | Restore mit Angabe: vor der erneuten Übergabe kein Zugriff auf Ziel oder Zugangsdaten; danach läuft der Entzug, der erweiternde Auftrag bleibt `HELD`. Restore ohne Angabe und gewöhnlicher Neustart: ebenso kein Zugriff vor der Übergabe. Übergabe kurz nach `READY`: keine Meldung, der Entzug läuft ohne Warten auf die Höchstwartezeit; ohne Übergabe wird er nach ihr genau einmal gemeldet und läuft mit der späteren Übergabe sofort. Zwei Instanzen, eine dauerhaft ohne gelungene Übergabe: Die andere führt auch einen von der ersten gemeldeten Auftrag ohne Wartezeit aus. Mandant gesperrt: kein Zugriff |
| `PRV-CT-88` | e), f), Boundary (manuelle Entscheidung) | Entzug und Anlage, je mehrdeutig wegen `ABSENT` unter neuem Zugang bzw. nach einer Ablösung: `CONFIRM_ABSENT` ohne Berechtigung abgewiesen und auditiert; mit ihr ist der Entzug nach erneutem `ABSENT` `VERIFIED` und die Anlage läuft, `ABSENCE_CONFIRMED` mit der Person im Audit. Liefert das Lesen `FOUND`, läuft der Entzug als Schreibaufruf. Mit Schreibsperre, bei mehreren Treffern, an einem Auftrag mit anderem Grund und für `iam`: `PROVISIONING_ORDER_STATE_INVALID`, nichts geändert. Zeigt ein späterer Bestandslauf das Objekt: Abweichung gemeldet |

**SPEC-682 Nr. 2,** neue Fälle:

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-09` | Konto ohne Leserecht auf das Objekt bzw. auf Felder oder Mitglieder, soweit das Ziel das erkennen lässt | `UNREADABLE`, nie `ABSENT` oder eine kürzere Menge; das Entfernen eines nicht sichtbaren Mitglieds oder Feldwerts ist `REJECTED`, nie `APPLIED` |
| `PTC-CT-10` | Ziel leitet auf eine Gegenstelle außerhalb von `endpoints`; Token-Abruf an einer Gegenstelle innerhalb | keine Verbindung und keine Zugangsdaten dorthin; Token-Abruf gelingt |

**Sicht:** [ARC-090](../../../spec/architecture.md#arc-090): `OperatorBindingPort` nimmt auch die „Zuordnung von
Zugangsdaten zu Zielbindungen anderer Fachdomänen“ entgegen. [ARC-222](../../../spec/architecture.md#arc-222), ein Satz:
„Zugangsdaten und Gegenstellen einer Zielbindung ordnet allein der Betreiber zu; die Bibliothek liest sie über
`OperatorDeclarations`.“

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Belegung über Mandanten | `DOMAIN_TARGET` nicht in der Belegung; Vergleich je Art | `PRV-CT-83` |
| Eindeutige Kennung | Form oder andere Fachdomäne nicht geprüft, je Richtung Vorlage und Übergabe | `PRV-CT-83` |
| Vorbehalt der Kennungen | gilt auch für `DOMAIN_TARGET` | `PRV-CT-83` |
| Gleiche Referenz im Mandanten | Belegung je Bindung | `PRV-CT-83` |
| Prüfung vor dem Zugriff | `SecretProvider` vor der Prüfung gerufen; `endpoint` nicht verglichen; `domainId` nicht verglichen | `PRV-CT-84` |
| Nur diese Bindung | Initialisierung scheitert, Bindung `BLOCKED` oder Auftrag `QUARANTINED` | `PRV-CT-84` |
| Meldung einmal | Ereignis je Runde | `PRV-CT-84` |
| Log nach der Übergabe | `WARN` fehlt, je für Bindung und Zuordnung; Eintrag auch für die passende Bindung | `PRV-CT-84` |
| Ablösung | Freigabe ohne Zuordnung der Nachfolgerin gelingt | `PRV-CT-84` |
| Stillgelegte Bindung | `findings` nennt `BINDING_VIOLATION` in `RETIRED` | `PRV-CT-78` |
| Wechsel ohne Freigabe | Bindung wird `PROPOSED` oder `BLOCKED` | `PRV-CT-85` |
| Zugangskennung | aus der Referenz berechnet; bei Rückkehr neu; je Aufruf nicht geprüft; über Fachdomänen gleich | `PRV-CT-85` |
| Redaction | Referenz im Audit oder in der Lesesicht | `PRV-CT-85` |
| Unbekannter Ausgang | Zugangskennung nicht im Aufrufkontext | `PRV-CT-86` |
| Abwesenheit | `ABSENT` unter neuem Zugang zählt; ein früheres `ABSENT` gilt als vorgefunden; ein Schreibaufruf genügt auch für einen Entzug | `PRV-CT-86` |
| Kein dauerhafter Stillstand | Schreibaufruf genügt auch für die Anlage nicht; Ausnahme fehlt, je für verifiziert gelöscht und für geklärte Anlage | `PRV-CT-86` |
| Unsichtbarer Inhalt | Entzug ohne Aufruf `VERIFIED`; Regel nur beim ersten Lesen; `REJECTED` als erfüllt | `PRV-CT-86` |
| Bestätigte Abwesenheit | ohne Berechtigung, ohne erneutes Lesen, trotz Schreibsperre oder für `iam` wirksam; Person fehlt im Audit | `PRV-CT-88` |
| Restore | Stand der Sicherung gilt | `PRV-CT-87` |
| Startfenster | Auftrag vor der Übergabe übernommen; gemeldeter Auftrag wartet oder wird erneut übernommen; Meldung bleibt ganz aus; Übergabe setzt ihn nicht fällig | `PRV-CT-87` |
| Leserecht, Gegenstelle | `ABSENT` statt `UNREADABLE`; `APPLIED` für ein unsichtbares Mitglied; Weiterleitung verfolgt | `PTC-CT-09`, `PTC-CT-10` |

**Gesucht nach** `SecretRef`, `secretRefs`, `TargetSession`, `workloadIdentity`, `OperatorDeclarations`,
`OperatorBinding`, `blf_operator_binding`, `blf_installation_binding_claim`, `BINDING_VIOLATION`, `kind = TARGET`,
„Zugangsdaten“ im Lastenheft, `ABSENT`, `RESUME`, „Zielabwesenheit“, „vorbehalten“. Gelesen und mit ihrem Ausgang:
`SPEC-357` Nr. 1, 2, 3, 5, `SPEC-440` Nr. 6, `SPEC-674` Nr. 4 a) und b), `SPEC-675` Nr. 3, 5, 6 und 7 b), `SPEC-677` Nr.
2 a), 3, 4 und 5, `SPEC-678` Nr. 1, `SPEC-679` Nr. 1 und 2, `SPEC-680` Nr. 2, `SPEC-681`, `SPEC-682` — geändert;
`SPEC-483` (`decide` für `iam` mit `RESUME`, `DISCARD`, `RENEW`) — bleibt, eigener Port; `SPEC-357` Nr. 4, 6 und 7,
`SPEC-453` — bleiben, gelten `TARGET` und `iam`; `SPEC-095` f), `SPEC-141` Nr. 1 und `SEC-45` — bleiben, sie gelten
schon für jedes Ziel; `SPEC-139` (`BINDING_VIOLATION` mit Quarantäne) — bleibt, gilt den Aufträgen von `iam`; `SPEC-501`
(`referenceSecretRefs`) — bleibt, allein `TARGET`; `SPEC-678` Nr. 2 (Nachweis je Konfiguration) — bleibt.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet ein Ziel, dessen Zugangsdaten nicht je Bindung, sondern je Ressource verschieden sein
müssen; oder ein Betreiber meldet, dass Ressourcen nach einem Kontowechsel wegen nie gelesener Objekte mehrdeutig
blieben und das Bestätigen je Auftrag nicht reichte, jeweils festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open PAM | unabhängig entscheidbar von [ADR-0168](0168-fehlender-connector-einer-nicht-iam-bindung.md) und [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
