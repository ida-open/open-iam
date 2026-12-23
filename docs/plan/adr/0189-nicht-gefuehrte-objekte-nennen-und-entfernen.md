# ADR-0189: Objekte im Ziel, die die Bibliothek nicht führt, nennen und eigene entfernen

**Status:** Accepted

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
und 4, [SPEC-680](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne) Nr. 2,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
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

Getragen wird die neue Lesesicht von
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) und i): Bestandsaufnahme und
Eigentumsnachweis sind Garantien des Connectors, und die Fachdomäne muss sie nutzen können.
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b) hält Verträge und
Signaturen für die Klassifikation des Vorab-Abgleichs fest. Diese ändert sich nicht und braucht das neue Feld nicht; ein
Connector darf es leer lassen. `blf-provisioning-api` hat noch keinen Signaturstand, den die Ergänzung ändern könnte.
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) betrifft allein Rechte von
Identitäten und sagt hierzu nichts.

## Entscheidung

Zwei Teile. B setzt A voraus, A trägt allein.

**A. Nennen.** Eine seitenweise Lesesicht zum Bestandslauf nennt jedes gefundene Objekt, das die Bibliothek nicht
führt, mit Bindung, Klasse und `externalKey`.

- Jeder Eintrag sagt, was über das Eigentum belegt ist: `OWN` (eigenes Merkmal, das zur Adresse des Objekts passt),
  `NOT_OWN` (nachweislich fremd, etwa mit dem Merkmal eines anderen) oder `UNDETERMINED` (Herkunft unbekannt).
  `UNDETERMINED` gilt ohne Merkmal, bei einem Connector, der keine kennt, und bei einem eigenen Merkmal, das nicht zur
  Adresse passt: Das kann eine Kopie sein oder das umbenannte Original. Auch bei unbekannter Herkunft steht das Objekt
  in der Liste, außer bei geteiltem Bereich (unten). `UNDETERMINED` ist nie als eigen dargestellt und wird wie fremd
  behandelt.
- Jede Seite trägt den Lauf mit seinem Zustand. Die Liste eines Laufs in `INCOMPLETE` zeigt, was gefunden wurde, und
  sagt damit, dass Einträge fehlen können. Eine noch nicht fertige und eine abgelaufene Liste sind als solche
  gekennzeichnet, nicht leer.
- Teilt sich die Bindung ihren Bereich nachweislich mit einer anderen (`coordinationRef`), nennt die Liste allein
  Objekte mit `OWN`. Deren Merkmal weist sie dem eigenen Mandanten und der eigenen Fachdomäne zu. Jedes andere kann
  einem anderen Mandanten gehören, auch eines mit unbekannter Herkunft; die Bibliothek darf dessen Bestand nicht lesen
  und kann es nicht ausschließen. Es wird deshalb allein gezählt (`withheld`). Ein genanntes kann hier zu einer anderen
  Bindung derselben Fachdomäne gehören; Teil B ist dort deshalb nicht möglich.
- `externalKey` steht allein in dieser Lesesicht und ihrem Datensatz, nie in Audit, Fehler, Log, Trace oder Metrik.
- Je Bindung bestehen höchstens die Liste des letzten vollständigen und die eines späteren unvollständigen Laufs, jede
  höchstens für `INVENTORY_FINDING_RETENTION`.
- Für die Fachdomäne `iam` entsteht keine Liste; sie hat ihren eigenen Bericht.

**B. Eigene entfernen.** Trägt das Objekt ein eigenes Merkmal, genügt dieser Befund des Laufs, um die Löschfreigabe zu
erteilen. Gelöscht wird erst, wenn der Auftrag das Merkmal unmittelbar vorher selbst gelesen hat.

**Was das Merkmal leisten muss:** Der Connector legt am Objekt einen Wert ab, der Mandant, Fachdomäne und die Adresse
des Objekts im Ziel festhält, und vergleicht ihn beim Lesen mit der Adresse, unter der das Objekt tatsächlich steht. So
fällt eine Kopie auf, die das Merkmal mitgenommen hat. Der Wert hängt nicht von `bindingId`, Klassenname, `externalKey`,
Umsetzung oder Konfiguration ab, damit er Ablösungen überdauert. Er enthält keine Klarnamen.

Schrittfolge der Fachdomäne:

1. `run` für die Bindung, bis der Lauf `COMPLETE` ist. Wartet die Bindung nach einem Restore, zuerst das Warten beenden.
2. `findings` lesen. Eine Person entscheidet je Objekt.
3. Einen Bedarf mit `ABSENT` für die `ResourceRef` erfassen. `RecordResult.resources` nennt die `resourceId`.
4. `releaseRemoval` mit dieser `resourceId`, der `demandId` in `demands` und `RELEASE`.
5. Nach `VERIFIED` den Bedarf entfallen lassen. Findet die Umsetzung das Objekt nach einer Ablösung nicht und ist es im
   Ziel nachweislich weg, den Bedarf ebenfalls entfallen lassen und, außer bei `RETAIN`, mit `KEEP` die Behandlung
   beenden.

**Warum das kein fremdes Objekt löscht:** Der Befund ist kein Eigentumsbeleg, sondern öffnet allein die Freigabe. Der
Auftrag liest vor jedem Aufruf erneut, und dafür muss die dann freigegebene Umsetzung `PTC-CT-20` bestanden haben, auch
nach einem Wechsel des Connectors. Ohne eigenes Merkmal, das zur Adresse passt, ist das Objekt nicht eigen, und der
Auftrag sendet nichts. Ein lokaler Beleg, der ein ausgetauschtes Objekt gleichen Namens decken könnte, entsteht nicht.
Für `NOT_OWN` und `UNDETERMINED` bleibt die Freigabe schon beim Aufruf abgewiesen.

**Nach einer Ablösung** bleiben die Objekte eigen: Das Merkmal nennt keine Bindung, und `PTC-CT-08` verlangt, dass die
neue Umsetzung jedes Merkmal als eigen liest, das die frühere als eigen las. Das schließt Merkmale noch früherer
Umsetzungen ein und trägt so über mehrere Ablösungen. Sonst würde ein Entzug trotz lokalem Beleg als mehrdeutig stehen
bleiben.

**Empfohlene Stufe:** A und B zusammen. Das Lastenheft verlangt das Nennen; für ein nachweislich eigenes Objekt lässt
erst B den zugesagten Entzug auch zu. B kostet über A hinaus einen Vermerk je Ressource und keine weitere Signatur. Soll
nur eine Stufe entschieden werden, ist es A.

**Akzeptierte Grenzen:**

- Ein Objekt ohne erkennbares Merkmal entfernt die Bibliothek nicht. Die Liste nennt es; danach bleiben Erstübernahme
  oder Entfernen im Ziel.
- „Nicht geführt“ heißt nicht „unnötig“. Auch ein berechtigter Zugang aus der Zeit nach der Sicherung steht
  in der Liste.
- Die Liste kann Angaben zu einer schon gelöschten Person nennen: wenn das Objekt erst nach der Sicherung entstand, und
  wenn es nach `RETAIN` oder `KEEP` im Ziel stehen blieb. Die Bibliothek kann es keinem Quellobjekt mehr zuordnen. Ein
  einzelner Eintrag endet spätestens mit der Frist. Solange das Objekt im Ziel steht, nennt es aber jeder neue Lauf
  wieder. Bei verwaisten Konten der IAM-Bestandsaufnahme gilt dasselbe ohne Frist.
- Zwei Installationen mit demselben Mandanten im selben Zielbereich, etwa eine aus der Sicherung gestartete Kopie,
  halten die Objekte der anderen für eigene. Die Abgrenzung ist nach
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) Pflicht des Betreibers.
- Legt jemand ein Objekt unter derselben Adresse samt Merkmal neu an, ist es vom eigenen nicht zu unterscheiden.
- Bei geteiltem Bereich erfährt die Fachdomäne von Objekten unbekannter Herkunft allein die Zahl. Dort prüft weiter der
  Betreiber im Ziel.

## Frage an den Operator

Nach einer Wiederherstellung aus der Sicherung können im Zielsystem Zugänge stehen, die das System nicht mehr kennt.

1. **Darf die Bestandsaufnahme solche Objekte einzeln nennen, mit der Angabe, ob sie nachweislich eigene, nachweislich
   fremde oder unbekannter Herkunft sind?** Empfehlung: ja. Die Liste sehen allein Berechtigte der Fachdomäne. Sie kann
   Namen von Personen enthalten, auch von solchen, deren Daten im System schon gelöscht sind, wenn ihr Zugang im
   Zielsystem noch steht. Jede Liste wird nach spätestens 30 Tagen gelöscht; der Betreiber kann bis zu 90 Tage
   einstellen. Solange der Zugang im Zielsystem steht, erscheint der Name mit jeder neuen Bestandsaufnahme wieder.
   Teilen sich mehrere Anbindungen einen Zielbereich, auch die verschiedener Mandanten, nennt die Liste dort nur
   nachweislich eigene Objekte und zählt die übrigen.
2. **Darf die Fachdomäne ein nachweislich eigenes Objekt aus dieser Liste zum Löschen freigeben?** Empfehlung: ja. Das
   setzt ein Ja zu 1 voraus. Vor dem Löschen prüft das System erneut, dass es ein eigenes ist. Fremde Objekte und solche
   ohne erkennbares Merkmal löscht es nicht, in geteilten Zielbereichen keines aus der Liste. Zwei Fälle kann es nicht
   erkennen. Erstens: Verwalten zwei Installationen denselben Mandanten im selben Zielbereich, etwa eine aus der
   Sicherung gestartete Kopie, hält jede die Objekte der anderen für eigene. Das muss der Betreiber wie bisher
   ausschließen. Zweitens: Legt jemand im Zielsystem ein Objekt unter demselben Namen am selben Ort samt unserem
   Kennzeichen neu an, gilt es als unseres.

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
- `PTC-CT-08` wird strenger: Eine Nachfolgerin, die Merkmale unterstützt, muss die der früheren Umsetzungen lesen.
- Die Vorlagen [ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) und
  [ADR-0190](0190-form-eines-entziehenden-bedarfs.md) ergänzen dieselben Typen um andere Felder. Die Ergänzungen sind
  voneinander unabhängig; der Weg hier nutzt `ABSENT`, das sie nicht ändern.
- Ist die Bestandsfähigkeit nur teilweise nachgewiesen (`PARTIAL`), endet ein Lauf `INCOMPLETE`.

## Fitness Function

| Aussage | Werkzeug | Make-Target |
|---|---|---|
| Liste, Ablauf und Löschweg nach den Fällen unten | Vertragsfälle in `blf-testing` | `make contract-test` |
| Kein `externalKey` in Audit, Fehler, Log, Trace, Metrik | Payload-Prüfung in `PRV-CT-150` | `make contract-test` |
| Signaturen der Ports | Signaturstand | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Er weicht an diesen Stellen ab:

- `SPEC-486` Nr. 1 nennt als Einheit der Arbeit `DOMAIN_INVENTORY_RUN` auch einen Lauf mit abgelaufener Liste; der
  Entwurf änderte allein die Tabelle.
- `SPEC-288` nennt für die Prüfreihenfolge der neuen Liste `SPEC-679` Nr. 1.
- `SPEC-679` Nr. 2 sagt, welchen Objektbezug die Abweisung zu einer unbekannten `runId` trägt; die Aufzählung dort ist
  abschließend und kannte allein die `resourceId`.
- Die Konstante trägt `SPEC-1002`; die Fälle nennen statt des Teils ihr Kriterium.

**SPEC-678 Nr. 1**, zusätzliches Feld in `InventoryItem` und ein Absatz nach „nicht das Eigentum eines konkreten
Objekts.“ (A); die übrigen Felder des Typs bleiben, wie sie sind:

> `ownershipMarker: Boolean?`
>
> `ownershipMarker` trägt in `InventoryItem` wie in `FOUND` nur die im konkreten Zielvertrag belegte Aussage. Als
> Nachweis für ein Objekt ohne lokalen Eigentumsbeleg (SPEC-675 Nr. 4 d)) und für `OWN` und `NOT_OWN` (SPEC-679 Nr. 1)
> gilt die Angabe allein, wenn `PTC-CT-20` für die freigegebene Umsetzung nach Nr. 2 bestanden ist; sonst gilt sie dort
> als leer. Der Fall verlangt: Wahr ist sie allein bei einem Merkmal, das dieses Objekt unter seiner eigenen Adresse im
> Ziel als von dieser Fachdomäne dieses Mandanten angelegt oder übernommen ausweist. Falsch ist sie, wenn das Objekt
> nachweislich fremd ist, etwa mit dem Merkmal eines anderen. In jedem anderen Fall ist sie leer, auch ohne Merkmal und
> bei einem eigenen, das nicht zur Adresse passt, etwa weil es mit dem Inhalt kopiert wurde; genannt wird das Objekt
> trotzdem. Eine Ablösung der Bindung, auch mit anderem Klassennamen oder Schlüssel, ändert die Angabe nicht. Das
> Merkmal enthält weder Zugangsdaten noch Klartext geschützter Werte.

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
> `ownership` ist `OWN` bei `ownershipMarker` wahr, `NOT_OWN` bei falsch, sonst `UNDETERMINED` (Herkunft unbekannt);
> ebenso `UNDETERMINED`, wenn der Lauf zu einer `ResourceRef` mehrere Objekte zeigt. `OWN` sagt nicht, dass das Objekt
> überflüssig ist, und erteilt keine Berechtigung; `NOT_OWN` und `UNDETERMINED` werden wie fremd behandelt. `foreign`
> zählt `OWN` nicht mit. Nicht genannt, sondern in `withheld` gezählt ist ein Objekt, das einen Teil außerhalb der
> Bindung betrifft oder dessen Teile nicht bestimmbar sind, und bei einer Bindung mit `coordinationRef` jedes, das nicht
> `OWN` ist; dort kann ein genanntes zu einer anderen Bindung der Fachdomäne gehören, und es entsteht kein Befund nach
> SPEC-675 Nr. 4 d). Für die Fachdomäne `iam` entsteht keine Liste, und der Satz zum Nachweis für `inventory` gilt
> nicht; ihren Bericht regelt SPEC-363.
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
> oder unterlegenen entfallen. Endet ein Lauf `COMPLETE`, entfallen alle früheren Listen derselben Bindung; endet er
> `INCOMPLETE`, entfallen alle früheren außer der des letzten Laufs in `COMPLETE`. Jede Liste entfällt spätestens
> `INVENTORY_FINDING_RETENTION` nach `endedAt`, mit `RETIRED` der Bindung und mit `RestoreNotice` in `applyRestore`. Ab
> diesem Zeitpunkt liefert `findings` `EXPIRED`; die Einträge entfernt `DOMAIN_INVENTORY_RUN`. Ein Eintrag entfällt in
> der Transaktion, die zu seiner `ResourceRef` eine Ressource anlegt.

**SPEC-679 Nr. 3** (A), in der Aufzählung nach `blf_prov_inventory_run`:

> `blf_prov_inventory_finding` (nicht geführte Objekte je Lauf: Klasse, `externalKey`, `ownership`)

**SPEC-679 Nr. 4**, an a) (A):

> `externalKey` steht außerdem in der Liste nach Nr. 1, allein für Objekte, zu denen die Bibliothek keine Ressource
> führt. Einem Quellobjekt kann sie diese nicht zuordnen; sie entfallen nach Nr. 1. Das gilt auch für ein Objekt, dessen
> Ressource nach f) entfallen ist und das im Ziel noch steht; ein späterer Lauf nennt es wieder.

**SPEC-486**, Tabelle, Zeile `DOMAIN_INVENTORY_RUN`, fällige Arbeit (A):

> Läufe der Bestandsaufnahme in `RUNNING` und abgelaufene Listen (SPEC-679 Nr. 1)

**Konstante** (A), mit der nächsten freien Kennung nach `BINDING_MAX_PARTS`, und in SPEC-288 „und der Listen der
Bestandsaufnahme (SPEC-679 Nr. 1)“:

> `INVENTORY_FINDING_RETENTION` | 30 Tage (mindestens 1, höchstens 90); konfigurierbar je Installation | Dauer, für die
> die Liste nicht geführter Objekte nach dem Ende eines Bestandslaufs besteht (SPEC-679 Nr. 1)

**SPEC-675 Nr. 4**, neuer Buchstabe d) (B):

> d) **Merkmalsbefund:** Zeigt ein Bestandslauf ein Objekt ohne lokalen Eigentumsbeleg mit `ownershipMarker` wahr und
> gilt die Angabe dafür (SPEC-678 Nr. 1), hält die Bibliothek das an der Ressource fest, wenn sie eine dazu führt, sonst
> mit dem Eintrag `OWN` der Liste (SPEC-679 Nr. 1); entsteht die Ressource, solange die Liste besteht, geht der Befund
> auf sie über. Bei einer Bindung mit `coordinationRef` entsteht keiner. Er ist kein Eigentumsnachweis und steht nicht
> in `Ownership`. Er genügt allein für das Löschen, das ein lebender Bedarf mit `ABSENT` verlangt, bei `releaseRemoval`
> (Nr. 2 c)) und bei der Ableitung (Nr. 2 b)). Der Auftrag sendet jeden Aufruf, auch einen leerenden (SPEC-677 Nr. 1
> g)), erst, wenn sein eigener Vorab-Abgleich das Objekt nach a) an seinem eigenen Merkmal als eigen erkennt und
> `PTC-CT-20` für die dann freigegebene Umsetzung bestanden ist; sonst endet er ohne Aufruf mit `OWNERSHIP_MISSING` in
> `QUARANTINED`, soweit nicht aus einem anderen Grund Rang 1 bis 3 nach Nr. 6 gilt. Beim Leeren gelten alle Felder und
> Mitglieder der Klasse als verwaltet. Wo Nr. 5 b), Nr. 6 und Nr. 7 c) `ABSENT` bei einer Ressource mit
> Eigentumsnachweis als mehrdeutig werten, steht der Befund diesem gleich, und der Lauf zählt als Vorfinden unter seinem
> Zugang. Zeigt ein späteres Lesen das Objekt ohne eigenes Merkmal, entfällt er.

**SPEC-675 Nr. 2 c)**, zweiter Punkt der Liste (B):

> bei `RELEASE` `OWNERSHIP_MISSING` ohne Eigentumsnachweis, außer im Fall von Nr. 4 d),

**SPEC-680 Nr. 2**, statt „Ein einschränkender Auftrag auf eine Ressource mit Eigentumsnachweis läuft sofort; das
Entfernen einer Ressource ohne Eigentumsnachweis ist“ (B):

> Ein einschränkender Auftrag auf eine Ressource mit Eigentumsnachweis läuft sofort, ebenso das Löschen und Leeren im
> Fall von SPEC-675 Nr. 4 d); das Entfernen einer Ressource ohne beides ist

**SPEC-682**, Vorspann, nach dem Satz zu `partsGuarded` (A):

> Ebenso ist `inventory = COMPLETE` nachgewiesen.

**SPEC-682**, `PTC-CT-08`, am Ende des Orakels (B):

> ; liest die frühere Umsetzung an einem Objekt `ownershipMarker` wahr, auch bei einem Merkmal einer noch früheren,
> liest die neue es ebenso, außer sie unterstützt keine Merkmale; soll ein früherer Wert nach einem Restore ohne neue
> Freigabe weiter gelten, gilt das auch umgekehrt

**Fälle** (SPEC-682):

| Kennung | Teil | Fall und Orakel |
|---|---|---|
| `PRV-CT-150` | A | Im Ziel stehen eine geführte Ressource und je ein nicht geführtes Objekt mit `ownershipMarker` wahr, falsch und leer. Lauf `COMPLETE`: `findings` nennt genau die drei mit `OWN`, `NOT_OWN`, `UNDETERMINED`, Bindung, Klasse und `externalKey`, seitenweise mit `limit` 1; `foreign` ist 2. Kein Schreibaufruf, keine neue Ressource; kein `externalKey` in Audit, Fehler, Log, Trace und Metrik. Ohne `READ` und mit dem Lauf eines anderen Mandanten `ACCESS_DENIED`. Connector ohne `PTC-CT-20`, der wahr meldet: `UNDETERMINED`, `releaseRemoval` ist `OWNERSHIP_MISSING` |
| `PRV-CT-151` | A | Laufend: `PENDING`. Zweite Seite nicht lesbar und eigener Lauf mit `inventory = PARTIAL`: `run.state` `INCOMPLETE`, die gelesenen Objekte sind genannt, die Liste des vorigen vollständigen Laufs bleibt lesbar. Bindung mit `coordinationRef`: allein das mit `OWN` genannt, die mit falsch und leer in `withheld`; nach einem Bedarf `ABSENT` zum genannten ist `releaseRemoval` `OWNERSHIP_MISSING`. Nach der Frist und nach einem neuen vollständigen Lauf ist die alte Liste `EXPIRED` und ihr Datensatz leer; nach einem Restore mit Angabe ebenso. Abbruch und Neubeginn: jedes Objekt einmal. `COMPLETE`, `INCOMPLETE`, `COMPLETE`: allein die letzte Liste ist `AVAILABLE`. `RETAIN`, Quellobjekt gelöscht, Ressource entfallen: vor dem nächsten Lauf keine Angabe, danach der `externalKey` allein in der Liste, nach der Frist entfernt. Lauf für `iam`: kein Eintrag gespeichert |
| `PRV-CT-152` | B | Restore mit Angabe, danach angelegtes eigenes Objekt im Ziel, Sperre besteht: Lauf, `findings` `OWN`, Bedarf `ABSENT`, `releaseRemoval` mit dessen `demandId`: genau ein `DELETE`, `VERIFIED`, Objekt fehlt; der Eintrag steht nicht mehr in der Liste. Ohne Freigabe kein Auftrag. Ebenso, wenn der Bedarf `ABSENT` vor dem Lauf erfasst war. Klasse mit `absenceGrants` unter der Restore-Sperre: sofort geleert, `DELETE` erst nach deren Freigabe |
| `PRV-CT-153` | B | `NOT_OWN` und `UNDETERMINED`: `releaseRemoval` `OWNERSHIP_MISSING`, kein Auftrag. `OWN`, nach der Freigabe ersetzt der Test das Objekt durch eines gleichen Namens, je mit `ownershipMarker` falsch und leer: kein `DELETE`, `OWNERSHIP_MISSING` in `QUARANTINED`, Objekt unverändert. `OWN`, danach anderer Zugang, der das Objekt nicht sieht: nicht `VERIFIED`. `OWN` mit einem Bedarf `PRESENT`, dessen Auftrag unter der Restore-Sperre `HELD` ist: `releaseRemoval` ist `OWNERSHIP_MISSING`. Freigabe erteilt, danach neue Fassung mit einer Umsetzung ohne `PTC-CT-20`: kein Aufruf, `OWNERSHIP_MISSING`. Befund, danach Ablösung, und die Nachfolgerin findet das Objekt nicht: nicht `VERIFIED` |
| `PTC-CT-20` | A | `list` und `read` für ein eigenes Objekt; dasselbe nach zwei Ablösungen der Bindung, auch mit anderem Klassennamen und Schlüssel; eine Kopie des eigenen Objekts samt Merkmal unter anderem Namen und in einem anderen Teil; Objekte mit dem Merkmal eines anderen Mandanten und einer anderen Fachdomäne; eines ohne Merkmal. Wahr allein bei den ersten beiden; bei der Kopie und ohne Merkmal leer; bei den Merkmalen anderer falsch oder leer. `list` nennt jedes davon, das im Umfang der Bindung liegt, und widerspricht `read` nicht |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| leeres Merkmal als `OWN` oder `NOT_OWN` ausgegeben | `PRV-CT-150` |
| `externalKey` im Audit-Ereignis des Laufs | `PRV-CT-150` |
| `findings` ohne Prüfung von `READ` oder Mandant | `PRV-CT-150` |
| Lauf mit unlesbarer Seite oder `PARTIAL` als `COMPLETE` beendet | `PRV-CT-151` |
| abgelaufene Liste als `AVAILABLE` und leer geliefert | `PRV-CT-151` |
| Einträge mit falsch oder leer bei `coordinationRef` genannt; Befund dort zugelassen (je eine) | `PRV-CT-151` |
| allein die Liste des unmittelbar vorigen Laufs entfernt | `PRV-CT-151` |
| Liste auch für `iam` angelegt | `PRV-CT-151` |
| leerender Aufruf verlangt `managedFields` | `PRV-CT-152` |
| `releaseRemoval` ohne Beachtung des Befunds | `PRV-CT-152` |
| Löschen mit Befund unter der Restore-Sperre als `OWNERSHIP_MISSING` abgewiesen | `PRV-CT-152` |
| Befund als lokaler Eigentumsbeleg (`CREATED`) gespeichert | `PRV-CT-153` |
| `releaseRemoval` ohne Unterscheidung von `OWN` oder ohne Bedarf `ABSENT` zugelassen | `PRV-CT-153` |
| `ABSENT` unter neuem Zugang als erledigt gewertet | `PRV-CT-153` |
| Nachweis `PTC-CT-20` allein im Bestandslauf geprüft | `PRV-CT-153` |
| Befund zählt nach einer Ablösung bei `ABSENT` nicht | `PRV-CT-153` |
| Connector meldet jedes vorhandene Merkmal als eigen | `PTC-CT-20` |
| Connector vergleicht das Merkmal nicht mit der Adresse des Objekts | `PTC-CT-20` |
| Connector lässt ein Objekt mit unpassendem Merkmal aus `list` weg oder meldet es als falsch (je eine) | `PTC-CT-20` |
| Merkmal hängt von `bindingId`, Klasse oder `externalKey` ab | `PTC-CT-20` |
| neue Umsetzung liest das Merkmal der früheren oder einer noch früheren nicht | `PTC-CT-08` |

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
| 2026-12-23 | Vorgelegt als `Proposed` |
| 2026-12-23 | Review von ADR und Entwurf: neun Befunde, alle eingearbeitet |
| 2026-12-23 | Nachschau: vier Befunde, alle eingearbeitet |
| 2026-12-23 | `Accepted` durch den Operator |
