# ADR-0189: Objekte im Ziel, die die Bibliothek nicht führt, nennen und eigene entfernen

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), h), i), j),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), d), e), h),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md),
[ADR-0185](0185-pruefwert-nach-dem-restore.md),
[ADR-0186](0186-schutz-der-teile-beim-schreiben.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 2 c)
und Nr. 4, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1, 3
und 4, [SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-223](../../../spec/architecture.md#arc-223); dazu die Zeilen zu `OBJECT_QUERY_MAX_LIMIT` (SPEC-288) und
`DOMAIN_INVENTORY_RUN` (SPEC-486) und eine neue Konstante

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Nach einem Restore kann im Ziel ein Objekt stehen, das die Bibliothek erst nach der Sicherung angelegt hat. Die
Datenhaltung kennt es nicht: Es gibt keine `resourceId`, keinen Bedarf und keinen lokalen Eigentumsbeleg. Es kann ein
offener Zugang sein.

**Was der Text heute trägt:**

| Frage | Stand | Stelle |
|---|---|---|
| Ist ein solches Objekt eigen? | Ja, wenn es ein eigenes Eigentumsmerkmal trägt; sonst ist es fremd | SPEC-675 Nr. 4 und 4 a) |
| Wird es gemeldet? | Fremdes und Verwaistes „wird gemeldet“; sichtbar ist allein die Zahl `foreign` | [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d), e); SPEC-679 Nr. 1 |
| Wie bekommt es eine `resourceId`? | Mit einem Bedarf `ABSENT` für seine `ResourceRef` | SPEC-676 Nr. 1 |
| Wie wird es gelöscht? | `releaseRemoval` verlangt beim Aufruf den Eigentumsnachweis, sonst `OWNERSHIP_MISSING` | SPEC-675 Nr. 2 c) |
| Wer liest das Merkmal? | Ein Auftrag. Ohne Löschfreigabe entsteht aber keiner | SPEC-675 Nr. 2 b) |

Daraus folgen zwei Lücken:

1. **Nennen.** Die Fachdomäne erfährt nicht, welches Objekt gemeint ist. Eine Zahl ist keine Meldung des Objekts.
2. **Entfernen.** Für ein eigenes Objekt ist der Weg ein Kreis: Die Freigabe verlangt den Nachweis, den erst der
   Auftrag nach der Freigabe lesen würde. Ob ein Bestandslauf den Nachweis festhält, sagt der Text nicht.

Ein Umweg ist ein Bedarf `PRESENT`, dessen Auftrag das Merkmal liest. Er wäre für einen Entzug falsch: Verschwindet das
Objekt vorher, legt er es an, und unter der Restore-Sperre wartet er. Für ein Objekt ohne Merkmal gibt es heute die
individuelle Erstübernahme (SPEC-675 Nr. 5 c)) mit Vorschau und Freigabe und danach das reguläre Löschen, oder der
Betreiber entfernt es im Ziel.

**Technik oder Zusage?** Beides ist schon zugesagt.
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) und das Kriterium
„Negative (fremd)“ verlangen, dass *das Objekt* gemeldet wird.
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) und
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b) und j) lassen das Entfernen
einer eigenen Ressource ohne Bedarf mit ausdrücklicher Freigabe zu, und
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) erkennt eine Ressource
am eigenen Merkmal. Das Lastenheft ändert sich nicht.
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) betrifft allein Rechte von
Identitäten und sagt hierzu nichts.

## Entscheidung

Zwei Teile. B setzt A voraus, A trägt allein.

**A. Nennen.** Eine seitenweise Lesesicht zum Bestandslauf nennt jedes gefundene Objekt, das die Bibliothek nicht
führt, mit Bindung, Klasse und `externalKey`.

- Jeder Eintrag sagt, was über das Eigentum belegt ist: `OWN` (eigenes Merkmal), `NOT_OWN` (der Connector erkennt
  Merkmale, dieses Objekt trägt kein eigenes) oder `UNDETERMINED` (nicht feststellbar, etwa weil der Connector keine
  Merkmale kennt). `UNDETERMINED` ist nie als eigen dargestellt und wird wie fremd behandelt.
- Jede Seite trägt den Lauf mit seinem Zustand. Die Liste eines Laufs in `INCOMPLETE` zeigt, was gefunden wurde, und
  sagt damit, dass Einträge fehlen können. Eine noch nicht fertige und eine abgelaufene Liste sind als solche
  gekennzeichnet, nicht leer.
- Teilt sich die Bindung ihren Bereich nachweislich mit einer anderen (`coordinationRef`), kann ein nicht eigenes Objekt
  einem anderen Mandanten gehören. Solche Einträge nennt die Liste nicht, sondern allein ihre Zahl (`withheld`).
- `externalKey` steht allein in dieser Lesesicht und ihrem Datensatz, nie in Audit, Fehler, Log, Trace oder Metrik.
- Je Bindung besteht höchstens die Liste des jüngsten beendeten Laufs, und höchstens für `INVENTORY_FINDING_RETENTION`.

**B. Eigene entfernen.** Trägt das Objekt ein eigenes Merkmal, genügt dieser Befund des Laufs, um die Löschfreigabe zu
erteilen. Gelöscht wird erst, wenn der Auftrag das Merkmal unmittelbar vorher selbst gelesen hat.

Schrittfolge der Fachdomäne:

1. `run` für die Bindung, bis der Lauf `COMPLETE` ist. Wartet die Bindung nach einem Restore, zuerst das Warten beenden.
2. `findings` lesen. Eine Person entscheidet je Objekt.
3. Einen Bedarf mit `ABSENT` für die `ResourceRef` erfassen. `RecordResult.resources` nennt die `resourceId`.
4. `releaseRemoval` mit dieser `resourceId`, der `demandId` in `demands` und `RELEASE`.
5. Nach `VERIFIED` den Bedarf entfallen lassen.

**Warum so nie ein fremdes Objekt gelöscht wird:** Der Befund ist kein Eigentumsbeleg, sondern öffnet allein die
Freigabe. Der Löschauftrag liest erneut; ohne eigenes Merkmal ist das Objekt fremd, und der Auftrag endet mit
`OWNERSHIP_MISSING`. Ein lokaler Beleg, der ein ausgetauschtes Objekt gleichen Namens decken könnte, entsteht nicht.
Für `NOT_OWN` und `UNDETERMINED` bleibt die Freigabe schon beim Aufruf abgewiesen.

**Empfohlene Stufe:** A und B zusammen. Das Lastenheft verlangt das Nennen; für ein nachweislich eigenes Objekt lässt
erst B den zugesagten Entzug auch zu. B kostet über A hinaus einen Vermerk je Ressource und keine weitere Signatur. Soll
nur eine Stufe entschieden werden, ist es A.

**Akzeptierte Grenzen:**

- Ein Objekt ohne erkennbares Merkmal entfernt die Bibliothek nicht. Die Liste nennt es; danach bleiben Erstübernahme
  oder Entfernen im Ziel.
- „Nicht geführt“ heißt nicht „unnötig“. Auch ein berechtigter Zugang aus der Zeit nach der Sicherung steht
  in der Liste.
- Wird ein Quellobjekt gelöscht, kann die Bibliothek einen Eintrag nicht zuordnen, weil zu ihm nie ein Bedarf geführt
  war. Er endet mit dem nächsten Lauf oder der Frist. Bei verwaisten Konten der IAM-Bestandsaufnahme gilt dasselbe ohne
  Frist.

## Frage an den Operator

Nach einer Wiederherstellung aus der Sicherung können im Zielsystem Zugänge stehen, die das System nicht mehr kennt.

1. **Darf die Bestandsaufnahme solche Objekte einzeln nennen, mit der Angabe, ob sie nachweislich eigene sind?**
   Empfehlung: ja. Die Liste sehen allein Berechtigte der Fachdomäne. Sie kann Namen von Personen enthalten und wird
   deshalb nach 30 Tagen oder mit dem nächsten Lauf gelöscht.
2. **Darf die Fachdomäne ein nachweislich eigenes Objekt aus dieser Liste zum Löschen freigeben?** Empfehlung: ja. Das
   setzt ein Ja zu 1 voraus. Vor dem Löschen prüft das System erneut, dass es ein eigenes ist. Fremde Objekte und solche
   ohne erkennbares Merkmal löscht es nie; sie prüft der Betreiber weiter im Zielsystem.

Bei Nein zu beiden bleibt nach jeder Wiederherstellung die Prüfung im Zielsystem.

## Verglichene Alternativen

| Alternative | Vorteil | Nachteil |
|---|---|---|
| Liste je Lauf; Bedarf `ABSENT` mit Befund (gewählt) | nutzt den vorhandenen Lösch- und Freigabeweg; ausdrückliche Entscheidung mit Quellobjekt | eine Lesesicht, ein Datensatz, eine Konstante |
| Bibliothek führt jedes eigene Objekt von selbst als verwaiste Ressource | `resourceId` sofort da, `releaseRemoval` ohne Bedarf möglich | bei `onLastDemand = DISABLE` würden berechtigte Zugänge nach einem Restore ohne Entscheidung deaktiviert; Angaben ohne Quellobjekt blieben unbefristet |
| Befund über einen Aufruf an die Fachdomäne statt gespeicherter Liste | die Bibliothek speichert keinen `externalKey` | jede Fachdomäne baut Speicher, Seiten, Löschen und Vollständigkeit selbst; Doppel nach einem Abbruch |
| `releaseRemoval` nimmt eine `ResourceRef` | ein Schritt weniger | zweiter Löschweg ohne Bedarf und ohne Quellobjekt; der Eigentumsnachweis fehlt weiterhin |
| Allein Anleitung: Prüfung im Ziel | kein Bau | [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) bleibt unerfüllt; ein vergessener Zugang hängt an Handarbeit |

## Konsequenzen

- In den ersten Signaturstand von `blf-provisioning-api` gehören aus A: `DomainInventoryPort.findings`,
  `InventoryFindings`, `InventoryFinding`, `FindingOwnership`, `FindingsState` und `InventoryItem.ownershipMarker`. B
  ändert keine Signatur. Später wäre `InventoryItem.ownershipMarker` eine Änderung für jeden Connector.
- Es entstehen weder Fehlercode noch Audit-Aktion oder Ereignis. Die abschließenden Listen in SPEC-681 und SPEC-123
  bleiben. Ergänzt werden allein die Datensatzliste in SPEC-679 Nr. 3 und die Tabelle der Konstanten.
- Die Arbeit `DOMAIN_INVENTORY_RUN` entfernt auch abgelaufene Listen; eine neue Arbeit entsteht nicht.
- Der Connector gibt das Merkmal je Objekt der Bestandsliste an. Kann er es nicht, lässt er es leer.
- Ist die Bestandsfähigkeit nur teilweise nachgewiesen (`PARTIAL`), endet ein Lauf `INCOMPLETE`.

## Fitness Function

| Aussage | Werkzeug | Make-Target |
|---|---|---|
| Liste, Ablauf und Löschweg nach den Fällen unten | Vertragsfälle in `blf-testing` | `make contract-test` |
| Kein `externalKey` in Audit, Fehler, Log, Trace, Metrik | Payload-Prüfung in `PRV-CT-150` | `make contract-test` |
| Signaturen der Ports | Signaturstand | `make port-signaturen-check` |

## Entwurf der Spezifikation

**SPEC-678 Nr. 1**, Typ und ein Satz nach „nicht das Eigentum eines konkreten Objekts.“ (A):

> `InventoryItem { externalKey: Text, fields: Map<Text, TypedValue>, members: Set<Text>, versionTag: Text?,
> ownershipMarker: Boolean? }`
>
> `ownershipMarker` hat in `InventoryItem` dieselbe Bedeutung wie in `FOUND`: wahr allein bei einem Merkmal, das diese
> Bindung ihres Mandanten und ihrer Fachdomäne als eigen ausweist, auch gegenüber einer anderen Bindung am selben Ziel;
> falsch, wenn das Objekt nachweislich kein solches trägt; sonst leer. Die Angabe gilt allein bei bestandenem Fall
> `PTC-CT-20`; ohne ihn behandelt die Bibliothek sie im Bestandslauf als leer.

**SPEC-679 Nr. 1**, neuer Absatz am Ende, mit den Typen im Codeblock (A):

> ```text
> DomainInventoryPort {
>   findings(context, runId: UUID, cursor: Text?, limit: Int?): InventoryFindings
> }
> InventoryFindings { run: InventoryRun, state: FindingsState, items: List<InventoryFinding>, nextCursor: Text?,
>                     withheld: Int }
> FindingsState = PENDING | AVAILABLE | EXPIRED
> InventoryFinding { resource: ResourceRef, ownership: FindingOwnership }
> FindingOwnership = OWN | NOT_OWN | UNDETERMINED
> ```
>
> **Nicht geführte Objekte:** `findings` nennt jedes Objekt, das der Lauf im Umfang der Bindung gelesen hat und zu
> dessen `ResourceRef` die Bibliothek beim Ende des Laufs keine Ressource führt, geordnet nach Klasse und `externalKey`.
> `ownership` ist `OWN` bei `ownershipMarker` wahr, `NOT_OWN` bei falsch, sonst `UNDETERMINED`; ebenso
> `UNDETERMINED`, wenn der Lauf zu einer `ResourceRef` mehrere Objekte zeigt. `OWN` sagt nicht, dass das Objekt
> überflüssig ist, und erteilt keine Berechtigung; `NOT_OWN` und `UNDETERMINED` gelten als fremd. `foreign` zählt `OWN`
> nicht mit. Nicht genannt, sondern in `withheld` gezählt ist ein Objekt, das einen Teil außerhalb der Bindung betrifft
> oder dessen Teile nicht bestimmbar sind, und bei einer Bindung mit `coordinationRef` jedes, das nicht `OWN` ist.
>
> `state` ist `PENDING`, solange der Lauf `RUNNING` ist, und `EXPIRED`, sobald die Liste entfallen ist; `items` ist dann
> leer und `withheld` 0. Vollständig ist die Liste allein, wenn `run.state` `COMPLETE` und `withheld` 0 ist; bei
> `INCOMPLETE` nennt sie, was der Lauf bis dahin gelesen hat. Weist der Nachweis (SPEC-678 Nr. 2) für `inventory` nicht
> `COMPLETE` aus, endet jeder Lauf `INCOMPLETE` mit `INVENTORY_INCOMPLETE`.
>
> `findings` fragt `ProvisioningAuthority` mit `READ` für die Fachdomäne der Bindung und prüft danach `limit` nach
> SPEC-288. Ein unbekannter Lauf und einer eines anderen Mandanten sind `ACCESS_DENIED`. Die Operation ändert nichts und
> liest das Ziel nicht. Feldwerte, Mitglieder und das Merkmal selbst nennt sie nicht.
>
> **Dauer:** Sichtbar wird allein die Liste der Bearbeitung, die das Ende des Laufs setzt; Einträge einer abgebrochenen
> oder unterlegenen entfallen. Mit dem Ende eines Laufs entfällt die Liste des vorigen Laufs derselben Bindung, außer
> wenn der neue `INCOMPLETE` und der vorige `COMPLETE` ist. Jede Liste entfällt spätestens `INVENTORY_FINDING_RETENTION`
> nach `endedAt`, mit `RETIRED` der Bindung und mit `RestoreNotice` in `applyRestore`. Ab diesem Zeitpunkt liefert
> `findings` `EXPIRED`; die Einträge entfernt `DOMAIN_INVENTORY_RUN`. Ein Eintrag entfällt in der Transaktion, die zu
> seiner `ResourceRef` eine Ressource anlegt.

**SPEC-679 Nr. 3** (A), in der Aufzählung nach `blf_prov_inventory_run`:

> `blf_prov_inventory_finding` (nicht geführte Objekte je Lauf: Klasse, `externalKey`, `ownership`)

**SPEC-679 Nr. 4**, an a) (A):

> `externalKey` steht außerdem in der Liste nach Nr. 1, allein für Objekte, zu denen die Bibliothek keine Ressource
> führt. Einem Quellobjekt kann sie diese nicht zuordnen; sie entfallen nach Nr. 1.

**SPEC-486**, Tabelle, Zeile `DOMAIN_INVENTORY_RUN`, fällige Arbeit (A):

> Läufe der Bestandsaufnahme in `RUNNING` und abgelaufene Listen (SPEC-679 Nr. 1)

**Konstante** (A), mit der nächsten freien Kennung nach `BINDING_MAX_PARTS`, und in SPEC-288 „und der Listen der
Bestandsaufnahme (SPEC-679 Nr. 1)“:

> `INVENTORY_FINDING_RETENTION` | 30 Tage (mindestens 1, höchstens 90); konfigurierbar je Installation | Dauer, für die
> die Liste nicht geführter Objekte nach dem Ende eines Bestandslaufs besteht (SPEC-679 Nr. 1)

**SPEC-675 Nr. 4**, neuer Buchstabe d) (B):

> d) **Merkmalsbefund:** Zeigt ein Bestandslauf ein Objekt mit `ownershipMarker` wahr, zu dem es keinen lokalen
> Eigentumsbeleg gibt, hält die Bibliothek das an der Ressource fest, wenn sie eine dazu führt, sonst mit dem Eintrag
> `OWN` der Liste (SPEC-679 Nr. 1); entsteht die Ressource, solange die Liste besteht, geht der Befund auf sie über. Er
> ist kein Eigentumsnachweis und steht nicht in `Ownership`. Er genügt allein für das Löschen, das ein lebender Bedarf
> mit `ABSENT` verlangt, bei `releaseRemoval` (Nr. 2 c)) und bei der Ableitung (Nr. 2 b)). Der Auftrag sendet erst, wenn
> sein eigener Vorab-Abgleich das Objekt nach a) an seinem eigenen Merkmal als eigen erkennt; sonst gilt Nr. 6 mit
> `OWNERSHIP_MISSING` bzw. `WRITE_LOCKED`. Für die Regel „Abwesenheit unter dem aktuellen Zugang“ (Nr. 6) steht der
> Befund einem Eigentumsnachweis gleich, und der Lauf zählt als Vorfinden unter seinem Zugang. Zeigt ein späteres Lesen
> das Objekt ohne eigenes Merkmal, entfällt er.

**SPEC-675 Nr. 2 c)**, zweiter Punkt der Liste (B):

> bei `RELEASE` `OWNERSHIP_MISSING` ohne Eigentumsnachweis, außer im Fall von Nr. 4 d),

**Fälle** (SPEC-682):

| Kennung | Teil | Fall und Orakel |
|---|---|---|
| `PRV-CT-150` | A | Im Ziel stehen eine geführte Ressource und je ein nicht geführtes Objekt mit eigenem, ohne eigenes und mit leerem Merkmal. Lauf `COMPLETE`: `findings` nennt genau die drei mit `OWN`, `NOT_OWN`, `UNDETERMINED`, Bindung, Klasse und `externalKey`, seitenweise mit `limit` 1; `foreign` ist 2. Kein Schreibaufruf, keine neue Ressource; kein `externalKey` in Audit, Fehler, Log, Trace und Metrik. Ohne `READ` und mit dem Lauf eines anderen Mandanten `ACCESS_DENIED` |
| `PRV-CT-151` | A | Laufend: `PENDING`. Zweite Seite nicht lesbar und eigener Lauf mit `inventory = PARTIAL`: `run.state` `INCOMPLETE`, die gelesenen Objekte sind genannt, die Liste des vorigen vollständigen Laufs bleibt lesbar. Bindung mit `coordinationRef`: allein das eigene genannt, die übrigen in `withheld`. Nach der Frist und nach einem neuen vollständigen Lauf ist die alte Liste `EXPIRED` und ihr Datensatz leer; nach einem Restore mit Angabe ebenso. Abbruch und Neubeginn: jedes Objekt einmal |
| `PRV-CT-152` | B | Restore mit Angabe, danach angelegtes eigenes Objekt im Ziel, Sperre besteht: Lauf, `findings` `OWN`, Bedarf `ABSENT`, `releaseRemoval` mit dessen `demandId`: genau ein `DELETE`, `VERIFIED`, Objekt fehlt; der Eintrag steht nicht mehr in der Liste. Ohne Freigabe kein Auftrag. Ebenso, wenn der Bedarf `ABSENT` vor dem Lauf erfasst war |
| `PRV-CT-153` | B | `NOT_OWN` und `UNDETERMINED`: `releaseRemoval` `OWNERSHIP_MISSING`, kein Auftrag. `OWN`, nach der Freigabe ersetzt der Test das Objekt durch eines gleichen Namens ohne Merkmal: kein `DELETE`, `OWNERSHIP_MISSING` in `QUARANTINED`, Objekt unverändert. `OWN`, danach anderer Zugang, der das Objekt nicht sieht: nicht `VERIFIED`. `OWN` mit einem Bedarf `PRESENT`, dessen Auftrag unter der Restore-Sperre `HELD` ist: `releaseRemoval` ist `OWNERSHIP_MISSING` |
| `PTC-CT-20` | A | `list` und `read` für Objekte mit dem Merkmal dieser Bindung, dem einer anderen Bindung, eines anderen Mandanten, einem fremden und ohne Merkmal: wahr allein beim ersten; falsch oder leer bei den übrigen; `list` und `read` widersprechen sich nicht |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| leeres Merkmal als `OWN` oder `NOT_OWN` ausgegeben | `PRV-CT-150` |
| `externalKey` im Audit-Ereignis des Laufs | `PRV-CT-150` |
| `findings` ohne Prüfung von `READ` oder Mandant | `PRV-CT-150` |
| Lauf mit unlesbarer Seite oder `PARTIAL` als `COMPLETE` beendet | `PRV-CT-151` |
| abgelaufene Liste als `AVAILABLE` und leer geliefert | `PRV-CT-151` |
| nicht eigene Einträge bei `coordinationRef` genannt | `PRV-CT-151` |
| `releaseRemoval` ohne Beachtung des Befunds | `PRV-CT-152` |
| Befund als lokaler Eigentumsbeleg (`CREATED`) gespeichert | `PRV-CT-153` |
| `releaseRemoval` ohne Unterscheidung von `OWN` oder ohne Bedarf `ABSENT` zugelassen | `PRV-CT-153` |
| `ABSENT` unter neuem Zugang als erledigt gewertet | `PRV-CT-153` |
| Connector meldet jedes vorhandene Merkmal als eigen | `PTC-CT-20` |

## Sicht

[ARC-223](../../../spec/architecture.md#arc-223): bei `DomainInventoryPort` „auch mit der Lesesicht auf nicht geführte
Objekte“. Eine neue Komponente oder Vertrauensgrenze entsteht nicht.

## Gesucht nach

`InventoryRun`, `InventoryItem`, `DomainInventoryPort`, `DOMAIN_INVENTORY_RUN`, `ownershipMarker`, `foreign`,
`Eigentumsbeleg`, `Eigentumsmerkmal`, `lokalen Eintrag`, `releaseRemoval`, `OWNERSHIP_MISSING`, `Bestandslauf`,
`Bestandsaufnahme`, `PARTIAL`, `externalKey`, `coordinationRef`, `OBJECT_QUERY_MAX_LIMIT`. Gelesen: SPEC-288, 363, 486,
674 bis 680 und 682 sowie [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) und
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie Objekte mit `UNDETERMINED` regelmäßig über die Bibliothek entfernen muss,
  festgehalten im Beobachtungs-Register `docs/plan/planning/observations/`.
- Das Lastenheft ändert [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
  d) oder den Löschumfang nach [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) für
  Bestandsberichte.

## Geschichte

| Datum | Ereignis |
|---|---|
| 2026-12-23 | Vorgelegt als `Proposed`; Review von ADR und Entwurf steht aus |
