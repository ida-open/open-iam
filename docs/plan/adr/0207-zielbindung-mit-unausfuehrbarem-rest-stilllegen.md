# ADR-0207: Eine Zielbindung lässt sich auch mit unausführbarem Rest stilllegen

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Löschumfang),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e),
[ADR-0197](0197-abwesenheit-einer-ressource-bestaetigen.md),
[ADR-0198](0198-zielbindung-ohne-ressourcenklassen.md),
[ADR-0199](0199-zulassung-eines-connectors-durch-die-fachdomaene.md),
[ADR-0201](0201-warten-auf-ein-belegtes-ziel.md),
[ADR-0206](0206-auftraege-einer-uebernahme.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-119](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und Nr. 4 c),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 a) und d), Nr. 5
und Nr. 7,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2 bis
Nr. 4,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und das Bedrohungsregister

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Open PAM fragt: Ein Connector wird auf Dauer nicht mehr zugelassen oder nicht mehr eingebunden. Wie wird der Bereich
seiner Zielbindung wieder frei?

**Heute gar nicht, wenn etwas offen ist.** Geprüft:

| Weg | Warum er nicht trägt |
|---|---|
| Auftrag verwerfen | `DISCARD` verlangt `QUARANTINED` (`SPEC-119` Nr. 3). Ohne Umsetzung oder Zulassung wartet der Auftrag in `RETRYABLE`, „nie nach `QUARANTINED`“ (`SPEC-677` Nr. 2 a)) |
| Fachliche Freigabe entziehen, neue Sollversion | Beides wird erst nach der Bindung geprüft (`SPEC-677` Nr. 2 b) und c)). Was zu entfernen ist, bleibt außerdem offen, auch ohne Auftrag (`SPEC-675` Nr. 7) |
| Bindung manuell sperren | Der Auftrag wartet dann mit `BINDING_NOT_ACTIVE`, ebenfalls nie in Quarantäne |
| `KEEP` | Beendet allein das ausstehende Löschen oder Deaktivieren, nicht den Entzug eines Mitglieds oder Werts |
| Ablösung | Verlangt eine neue Umsetzung und den bestandenen Übergang `PTC-CT-08` von der alten. Beides kann es auf Dauer nicht geben |
| Stilllegung | `BINDING_IN_USE`, solange eine Ressource offen ist |

**Verwerfen allein genügte auch nicht.** Einen Aufruf mit unbekanntem Ausgang klärt `DISCARD` nie (`SPEC-677` Nr. 5).
Klären kann ihn nur ein Lesen, und das verlangt den Connector. Die Ressource bleibt offen und die Bindung belegt.

Dieselbe Lücke besteht für jeden anderen Grund, der einen Auftrag ohne Quarantäne warten lässt, etwa einen fehlenden
Nachweis, und auch mit einem brauchbaren Connector, wenn für einen ungeklärten Aufruf der Nachweis fehlt.

**Maßstab im Lastenheft** ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)):
Manuelle Entscheidungen „sind autorisiert und auditiert und umgehen keine Schutzgrenzen“ (f)). Bei unbekanntem Ausgang
bleibt die Ressource gesperrt, „bis eine sichere Fortsetzung nachgewiesen ist“ (e)). Nicht sicher abgegrenzte Bereiche
werden nicht freigegeben (c)).

**Bedrohung:** Jemand legt eine Bindung still, um einen Entzug nicht ausführen zu müssen, und ein Zugang bleibt
unbemerkt bestehen.

## Entscheidung

Wir wählen: **Die Fachdomäne kann eine gesperrte Zielbindung mit ausgewiesenem Rest stilllegen. Zwei Personen
entscheiden das. Einzelne wartende Aufträge lassen sich weiter nicht verwerfen.**

1. **Erst sperren.** Die Bindung muss manuell gesperrt sein. Danach sendet niemand mehr, und alle Aufträge warten aus
   demselben Grund. Eine Liste erlaubter Wartegründe ist deshalb nicht nötig.
2. **Kein Bedarf lebt mehr,** auch keine Schutzmaßnahme. Die Fachdomäne beendet sie vorher selbst. So gibt die
   Bibliothek nie auf, was fachlich noch verlangt ist.
3. **Was noch ausführbar ist, wird ausgeführt.** Ist der Connector brauchbar, hindert ein Entzug, der noch nicht
   versucht wurde. Ein Ausfall der Zulassungsquelle zählt als vorübergehend und macht ihn nicht unbrauchbar.
4. **Zwei Personen** sehen denselben Rest und bestätigen ihn. Ändert er sich dazwischen, beginnt es neu.
5. **Der Rest ist aufgegeben,** auditiert und gemeldet je Ressource: Im Ziel können Rechte stehen bleiben. Die
   Bibliothek ändert dort nichts.
6. **Der Bereich wird frei, sobald kein alter Aufruf mehr wirken kann.** Ohne ungeklärten Aufruf ist das sofort, sonst
   mit dem Ende der nachgewiesenen Grenze `lateEffectBound`. Dieselbe Regel gilt schon für frühere Bereiche von `iam`.
7. **Ohne nachgewiesene Grenze** bleibt der Bereich belegt. Allein der zweite Teil der Frage an den Operator ändert das.

`iam` bleibt unverändert, ebenso `decide` und `HELD` bei jeder Fachdomäne.

### Was danach gilt

| Gegenstand | Folge |
|---|---|
| Neue Bindung im selben Bereich | Sobald er frei ist, wie jede neue: Vorlage, Freigabe durch eine andere Person, Prüfung auf Überschneidung |
| Zurückgebliebene Objekte | Bezug und Eigentumsnachweis gehen nicht über. Eigen ist ein Objekt der neuen Bindung nur nach deren eigenen Belegen (`SPEC-675` Nr. 4), sonst fremd und allein durch Übernahme zu verwalten |
| Ungeklärter Aufruf | Bleibt aufgezeichnet, wird aber nicht mehr gelesen; er hält allein noch den Bereich |
| Löschen eines Quellobjekts | Ein aufgegebener Entzug steht nicht mehr aus; Angaben bleiben höchstens, bis der Bereich frei ist |
| Restore auf einen Stand davor | Die Bindung besteht wieder, der Rest ebenso. Die Stilllegung ist zu wiederholen, nach der Freigabe der Restore-Sperre |

### Berührte Entscheidungen

| ADR | Ausgang |
|---|---|
| ADR-0196 | Unberührt; der Zweifel an einer Abwesenheit endet mit der Bindung |
| ADR-0197 | Muster für zwei Aufrufe verschiedener Personen |
| ADR-0198 | Eine Bindung ohne Klassen hat keine Ressourcen und nutzt weiter die gewöhnliche Stilllegung |
| ADR-0199 | `CONNECTOR_NOT_ADMITTED` wartet weiter. Ist die Quelle auf Dauer weg, bindet der Betreiber den Connector nicht mehr ein oder antwortet mit `DENIED` |
| ADR-0201 | Die dort angenommene Grenze „Ein wartender Auftrag lässt sich nicht verwerfen“ bleibt |
| ADR-0206 | Eine offene Übernahme endet mit ihren Aufträgen nach den dortigen Regeln, ohne neue Ableitung |

## Fragen an den Operator

### Technik

Ein Connector fällt für immer weg, und einige Entzüge konnten nicht mehr ausgeführt werden. Dürfen zwei berechtigte
Personen die Verbindung zum Ziel trotzdem beenden, damit der Bereich neu vergeben werden kann?

- **Ja (Empfehlung):** Beide sehen, wie viele Ressourcen und Entzüge offen sind, und bestätigen das. Rechte im
  Zielsystem können stehen bleiben; ein Mensch muss sie dort entfernen. Jede betroffene Ressource wird gemeldet und
  auditiert. Könnte der Connector einen noch nicht versuchten Entzug ausführen, ist es nicht möglich.
- **Nein:** Die Verbindung bleibt gesperrt, und der Bereich bleibt auf Dauer belegt. Die Entzüge bleiben als offen
  gemeldet.

### Anforderung

Ein Schreibaufruf ging hinaus, und niemand weiß, ob er gewirkt hat oder noch wirken kann. Der Connector ist weg und hat
nie nachgewiesen, wie lange so etwas dauern kann. Dürfen zwei Personen bestätigen, dass der Aufruf nicht mehr wirken
kann, etwa weil das Zielsystem neu aufgesetzt wurde?

- **Ja (Empfehlung):** Der Bereich wird dann frei. Irren sich beide, kann ein alter Aufruf noch etwas ändern, während
  schon die neue Verbindung dort arbeitet. Das Lastenheft erhält den Satz unten.
- **Nein:** Der Bereich bleibt in diesem Fall belegt, und mit ihm bleiben die Angaben des ungeklärten Aufrufs, auch nach
  dem Löschen des Quellobjekts. Alle anderen Fälle sind mit der ersten Frage gelöst.

**Wortlaut,** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), nach „bis
eine sichere Fortsetzung nachgewiesen ist.“:

> Wird die Zielbindung stillgelegt und ist nicht nachgewiesen, wie lange ein solcher Aufruf noch wirken kann, genügt
> dafür, dass zwei berechtigte Personen unabhängig vom Connector feststellen, dass er im Ziel nicht mehr wirken kann;
> die Feststellung wird auditiert.

Die zweite Frage setzt ein Ja zur ersten voraus. Teile des Entwurfs, die allein sie betreffen, sind mit **[Satz]**
gekennzeichnet und entfallen bei Nein.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern, auf Ablösung verweisen | Nichts zu bauen | Ohne neue Umsetzung mit Übergangsnachweis bleibt der Bereich auf Dauer belegt |
| B — `DISCARD` auch für wartende Aufträge | Vorhandene Operation, wie Open PAM vorschlägt | Löst den ungeklärten Aufruf nicht; verlangt eine Liste der Wartegründe; eine Person und eine Entscheidung je Auftrag; ein Entzug ließe sich bei einer kurzen Störung verwerfen |
| **C — Stilllegung mit ausgewiesenem Rest (gewählt)** | Ein Vorgang für jeden Wartegrund und für ungeklärte Aufrufe; zwei Personen sehen das Ganze | Zwei Operationen, eine Berechtigung, ein Datensatz mehr |
| D — Wartende Aufträge nach einer Frist verwerfen | Kein Eingriff nötig | Zeitablauf gäbe Entzüge auf; niemand hätte es entschieden |
| E — Stilllegen und den Bereich immer sofort freigeben | Einfach | Ein alter Aufruf könnte im neuen Bereich noch wirken; widerspricht dem Lastenheft (c), e)) |
| F — Ablösung ohne Übergangsnachweis | Aufträge und Eigentum gehen über | Die neue Umsetzung findet alte Objekte womöglich nicht und hielte einen Entzug für erledigt |

## Konsequenzen

- Positiv: Eine Zielbindung ist nicht mehr auf Dauer blockiert, nur weil ihr Connector fehlt.
- Negativ, akzeptiert: Im Ziel können Rechte stehen bleiben. Die Meldung nennt Ressourcen, nicht deren Inhalte.
- Negativ, akzeptiert: Ob der Connector brauchbar ist, beurteilt die Instanz, die den Aufruf bearbeitet. Alle Instanzen
  führen nach `SPEC-675` Nr. 3 c) dieselbe Zuordnung; für die Zulassung zählt ihre letzte eigene Antwort.
- Negativ, akzeptiert: Ein einzelner wartender Auftrag einer Bindung, die weiterlaufen soll, bleibt unverwerfbar.
- Aufwand: zwei Operationen und eine Berechtigung im ersten Signaturstand von `blf-provisioning-api`, ein Vermerk an der
  Bindung, zwei Vertragsfälle.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Voraussetzungen, zwei Personen, Wirkung, Meldung | `PRV-CT-202` in `make contract-test` |
| Bereich, Löschumfang, Restore | `PRV-CT-203` in `make contract-test` |
| Signatur vor dem ersten Stand | `make port-signaturen-check` |

## Entwurf der Spezifikation

**SPEC-119 Nr. 3,** neuer Übergang nach dem beim Entfernen eines Ziels:

> - `PENDING`, `RETRYABLE`, `RECONCILING`, `QUARANTINED` oder `HELD → DISCARDED`: Die Zielbindung einer Fachdomäne außer
>   `iam` wird mit Rest stillgelegt (SPEC-675 Nr. 7 f)).

**SPEC-674 Nr. 3,** `AuthorityOperation` erhält nach `BINDING_RETIRE` den Wert `BINDING_ABANDON`. **Nr. 4 c):** Unter
den Operationen, auf die `ProvisioningAuthority` für `iam` mit `DENY` und `ACCESS_DENIED` antwortet, steht nach
`BINDING_RETIRE` auch `BINDING_ABANDON`.

**SPEC-675 Nr. 3 a),** statt „Ausgenommen sind Bindungen in `RETIRED`, für `iam` nach SPEC-674 Nr. 4 b),“:

> Ausgenommen sind Bindungen in `RETIRED`, für `iam` nach SPEC-674 Nr. 4 b), sonst außer nach Nr. 7 f) (4),

**SPEC-675 Nr. 3 d),** statt „Die Einträge bestehen, bis die Bindung `RETIRED` ist.“:

> Die Einträge bestehen, bis die Bindung `RETIRED` ist, nach einer Stilllegung mit Rest nach Nr. 7 f) (4).

**SPEC-675 Nr. 5,** im Port nach `retireBinding`:

```text
bindingRemainder(context, bindingId: Text): BindingRemainder
abandonBinding(context, commandId, bindingId: Text, expectedVersion: Long, digest: Text,
               lateEffectsExcluded: Boolean, causeCode: Text): Boolean
```

und bei den Typen:

```text
BindingRemainder { bindingId: Text, resources: Int, removals: Int, unknownCalls: Int, unboundedCalls: Int,
                   digest: Text, statedBy: PrincipalRef?, areaHeld: Boolean, areaUntil: Instant? }
```

`lateEffectsExcluded` und `unboundedCalls` gehören zu **[Satz]**. In der Aufzählung zu `ActorRecord` steht nach „je
erster Bestätigung einer Abwesenheit“: „, je erster Bestätigung einer Stilllegung mit Rest“.

**SPEC-675 Nr. 7,** neu nach e):

> - f) **Stilllegung mit Rest,** außer für `iam`: `abandonBinding` legt eine Bindung still, deren offene Ressourcen
>   nicht mehr ausgeführt werden. Es fragt `BINDING_ABANDON`; `causeCode` hat die Form nach SPEC-677 Nr. 6 a). Es
>   greift nicht auf das Ziel zu.
>   - (1) **Rest:** `bindingRemainder` fragt `READ` und liefert die Zahl der offenen Ressourcen, der Ressourcen davon
>     mit einem ausstehenden Entzug nach SPEC-679 Nr. 4 e) (1) oder (2) und der Aufrufe in `calls`. `digest` ist
>     SHA-256 über `resourceId`, `desiredVersion` und offene Aufrufe jeder offenen Ressource, geordnet nach
>     `resourceId`. `bindingResources` mit `openOnly` nennt sie einzeln. `areaHeld` ist wahr, solange der Bereich nach
>     (4) belegt ist, `areaUntil` das Ende, wenn eines feststeht. Eine unbekannte Bindung und eine eines anderen
>     Mandanten sind `ACCESS_DENIED`.
>   - (2) **Abweisung:** Nach der Autorisierung ist `abandonBinding`, auditiert und ohne Wirkung,
>     - `BINDING_NOT_ACTIVE`, wenn die Bindung `RETIRED` ist,
>     - `OBJECT_VERSION_CONFLICT` bei anderem Stand der Bindung oder anderem `digest` als dem aktuellen,
>     - `WRITE_LOCKED`, solange die Restore-Sperre nicht freigegeben ist (SPEC-680) oder ein Auftrag der Bindung in
>       `IN_PROGRESS` steht,
>     - `BINDING_IN_USE`, wenn sie nicht manuell gesperrt ist (Nr. 5 a)), ein Bedarf lebt, auch eine Schutzmaßnahme,
>       eine Nachfolgerin vorgelegt ist oder ein Entzug noch ausführbar ist,
>     - `FOUR_EYES_VIOLATION`, wenn die geltende erste Bestätigung von derselben Person stammt.
>
>     **Noch ausführbar** ist ein Entzug, wenn ein Auftrag ihn trägt, der weder in `QUARANTINED` noch in `RECONCILING`
>     steht, und der Connector brauchbar ist. Brauchbar ist er, wenn SPEC-677 Nr. 2 a) 3. bis 6. ihn ohne die manuelle
>     Sperre nicht abwiese; eine Abweisung allein mit `ADMISSION_UNAVAILABLE` zählt nicht.
>   - (3) **Zwei Personen:** Ohne geltende erste Bestätigung hält der Aufruf sie mit Person und `digest` fest und
>     liefert `false`. Sie entfällt mit einem anderen `digest`, mit dem Ende der manuellen Sperre und mit
>     `RestoreNotice` in `applyRestore`. Der Aufruf einer anderen Person liefert `true` und wirkt in einer Transaktion:
>     Die Bindung ist `RETIRED`, und jeder nicht abgeschlossene Auftrag ist mit seinem letzten `code` `DISCARDED`, ohne
>     neue Ableitung. Kein Entzug und keine Behandlung steht mehr aus. Der Stand je Inhalt (SPEC-677 Nr. 7),
>     Löschfreigaben und eine Übernahmeabsicht enden, diese ohne `ADOPTED`. Eigentumsnachweise und `calls` bleiben
>     aufgezeichnet.
>   - (4) **Bereich:** Ist kein Aufruf ungeklärt, entfallen die Einträge nach Nr. 3 d) sofort. Sonst bleiben sie als
>     frühere (`former`) und zählen gegen jede andere Bindung bis `countsUntil`, dem spätesten Ende der Frist der
>     offenen Aufrufe (SPEC-677 Nr. 3 c)), auch ohne Lesen. Für diese Prüfung hat jeder Aufruf eine Frist, für dessen
>     Konfiguration `lateEffectBound` angegeben ist. Fehlt einem die Frist, bleibt `countsUntil` leer, und die Einträge
>     zählen weiter. Ein Eintrag, der nicht mehr zählt, folgt Nr. 3 d) (1).
>   - (5) **Ende ohne Frist [Satz]:** Mit `lateEffectsExcluded` sagen beide Personen aus, dass sie unabhängig vom
>     Connector festgestellt haben, dass kein offener Aufruf der Bindung im Ziel mehr wirken kann. Dann entfallen die
>     Einträge mit der zweiten Bestätigung. Die zweite Person gibt denselben Wert an wie die erste, sonst ist es
>     `OBJECT_VERSION_CONFLICT`. Abweichend von (2) ist der Aufruf mit `true` auch zu einer so stillgelegten Bindung
>     zulässig, solange ihr Bereich belegt ist; geprüft werden dann allein Stand, `digest` und Personen.

Der `digest` einer schon stillgelegten Bindung umfasst allein ihre Ressourcen mit offenem Aufruf **[Satz]**.

**SPEC-679 Nr. 2,** in der Aufzählung nach der Bestätigung eines Entzugs:

> die erste und die zweite Bestätigung einer Stilllegung mit Rest mit `transition = ABANDONMENT_STATED` und
> `BINDING_ABANDONED` und dem `causeCode` als `cause`, mit der zweiten je Ressource mit ausstehendem Entzug
> `REMOVAL_ABANDONED`,

**[Satz]** dazu „die Feststellung nach SPEC-675 Nr. 7 f) (5) mit `transition = LATE_EFFECTS_EXCLUDED`,“. Am Ende des
Absatzes:

> Jedes `BINDING_ABANDONED` und `REMOVAL_ABANDONED` einer Stilllegung mit Rest wird der Fachdomäne gemeldet: Im Ziel
> können Rechte stehen bleiben.

**SPEC-679 Nr. 3,** bei `blf_prov_binding`:

> Es führt die erste Bestätigung einer Stilllegung mit Rest mit `ActorRecord` und `digest`, bis sie entfällt oder
> wirkt, und danach, dass die Bindung mit Rest stillgelegt ist.

**SPEC-679 Nr. 4 e),** nach der Liste (1) bis (6):

> An einer Ressource einer mit Rest stillgelegten Bindung (SPEC-675 Nr. 7 f)) steht allein (4) aus, und auch das nur,
> solange deren Bereich belegt ist. Lesart zu
> [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): Ein Aufruf, der nicht mehr wirken
> kann und dessen Ziel niemand mehr liest, ist nicht mehr zu klären.

**SPEC-681:** `BINDING_IN_USE` nennt zusätzlich „Stilllegung mit Rest ohne manuelle Sperre, bei lebendem Bedarf oder
noch ausführbarem Entzug (SPEC-675 Nr. 7 f))“, `WRITE_LOCKED` zusätzlich „`abandonBinding` bei laufendem Auftrag oder
Restore-Sperre (SPEC-675 Nr. 7 f))“.

**Bedrohungsregister:** `THR-517` | R/E | „Jemand legt eine Zielbindung mit Rest still, um einen Entzug nicht
auszuführen, oder ein alter Aufruf wirkt noch im neu vergebenen Bereich“ | Minderung: manuelle Sperre, eigene
Berechtigung, zwei Personen am selben Rest, Abweisung bei ausführbarem Entzug, Meldung je Ressource, Bereich bis zum
Ende der Frist belegt
| `SEC-538`: `PRV-CT-202`, `PRV-CT-203`.

### Vertragsfälle

| Fall | Kriterium | Ablauf und Erwartung |
|---|---|---|
| `PRV-CT-202` | e), f), i), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) | Bindung mit zwei Ressourcen, je ein Mitglied zu entfernen, letzter Bedarf entfallen. Je eigener Lauf wartet der Auftrag mit `PORT_NOT_CONFIGURED`, mit `CONNECTOR_NOT_ADMITTED` und wegen fehlenden Nachweises: `retireBinding` ist `BINDING_IN_USE`. **Mit Rest:** nach `blockBinding` zeigt `bindingRemainder` zwei Ressourcen und zwei Entzüge; P1 `false`, P2 `true`: `RETIRED`, beide Aufträge `DISCARDED`, kein Aufruf des Connectors, ein `BINDING_ABANDONED`, je Ressource ein `REMOVAL_ABANDONED` in Audit und Outbox; eine neue Bindung im selben Bereich ist sofort freigebbar. **Abgewiesen,** je ohne Wirkung und auditiert: ohne manuelle Sperre, mit lebendem Bedarf, mit lebender Schutzmaßnahme, mit vorgelegter Nachfolgerin `BINDING_IN_USE`; Auftrag in `IN_PROGRESS` und Restore-Sperre `WRITE_LOCKED`; zweimal P1 `FOUR_EYES_VIOLATION`; ohne `BINDING_ABANDON` und für `iam` `ACCESS_DENIED`. **Brauchbarer Connector:** Entzug in `RETRYABLE`: `BINDING_IN_USE`, ebenso wenn die Quelle allein `UNAVAILABLE` liefert; in `QUARANTINED`: zulässig. **Geändert** zwischen P1 und P2: `OBJECT_VERSION_CONFLICT`, danach bestätigt P2 als erste Person. **Offene Übernahme:** Absicht beendet, kein `ADOPTED`, kein neuer Auftrag |
| `PRV-CT-203` | c), e), j), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang, Ressource einer Fachdomäne)“ | Steuerbare Uhr; ein Aufruf mit unbekanntem Ausgang, `lateEffectBound` 1 h, Bindung mit Rest stillgelegt. **Bis zum Ende der Frist:** Freigabe einer anderen Bindung im selben Bereich, auch eines anderen Mandanten, `BINDING_OVERLAP`; `areaHeld` wahr, `areaUntil` nennt das Ende. Danach gelingt sie, ohne Lesen. Neustart dazwischen: gleich. **Ohne Frist:** nach beliebiger Zeit `BINDING_OVERLAP`. **[Satz]** P1 und P2 mit `lateEffectsExcluded`: sofort freigebbar, ein `LATE_EFFECTS_EXCLUDED`; allein P1: weiter belegt; verschiedene Werte: `OBJECT_VERSION_CONFLICT`. **Löschumfang:** Quellobjekt nach der Stilllegung gelöscht: Mit dem Ende des belegten Bereichs entfallen Ressource, `externalKey` und Eigentumsnachweis; ohne ungeklärten Aufruf sofort, auch ohne Vollständigkeitsbeleg. **Restore** mit Angabe auf den Stand vor der Stilllegung: Bindung und Aufträge bestehen, die erste Bestätigung nicht; `abandonBinding` ist `WRITE_LOCKED` und gelingt nach der Freigabe der Restore-Sperre |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Eine Person genügt; die zweite bestätigt einen anderen Rest (je eine) | `PRV-CT-202` |
| Ohne manuelle Sperre zulässig; trotz lebender Schutzmaßnahme zulässig (je eine) | `PRV-CT-202` |
| Ein ausführbarer Entzug hindert nicht; ein Ausfall der Quelle gilt als unbrauchbarer Connector (je eine) | `PRV-CT-202` |
| Der Rest wird nicht je Ressource gemeldet | `PRV-CT-202` |
| Nach der Stilllegung entsteht eine neue Ableitung | `PRV-CT-202` |
| Für `iam` zulässig | `PRV-CT-202` |
| Der Bereich ist trotz ungeklärtem Aufruf sofort frei; er wird ohne Frist durch Zeitablauf frei (je eine) | `PRV-CT-203` |
| Der Bereich bleibt nach dem Ende der Frist belegt | `PRV-CT-203` |
| **[Satz]** Die Aussage einer Person gibt den Bereich frei | `PRV-CT-203` |
| Angaben eines gelöschten Quellobjekts bleiben an der stillgelegten Bindung | `PRV-CT-203` |
| Die erste Bestätigung überdauert den Restore | `PRV-CT-203` |

## Sicht

Die Sicht ändert sich nicht: keine neue Komponente, Schnittstelle oder Vertrauensgrenze.

## Gesucht nach

`retireBinding`, `BINDING_IN_USE`, `DISCARD`, `REMOVAL_ABANDONED`, `RETIRED`, `countsUntil`, `former`, `leftParts`, „nie
nach `QUARANTINED`“, `KEEP`, `confirmAbsence`, `AuthorityOperation`, `ActorRecord`, `transition`, „ungeklärt“ in
Lastenheft, Spezifikation und ADRs. Gelesen: `SPEC-119` Nr. 3, `SPEC-674` Nr. 3 und Nr. 4 b) bis e), `SPEC-675` Nr. 2,
3, 5, 6 und 7, `SPEC-677` Nr. 1 bis 9, `SPEC-679` Nr. 2 bis 4, `SPEC-680`, `SPEC-681`, `PRV-CT-78`.

Ergänzte Listen: Zustandsübergänge (`SPEC-119` Nr. 3), `AuthorityOperation`, abgewiesene Operationen für `iam`,
`ActorRecord`, Vorgänge des Audits, Auslöser in `SPEC-681`, Bedrohungsregister. Ein neuer Fehlercode entsteht nicht.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie einen einzelnen wartenden Auftrag verwerfen muss, während die Bindung weiterläuft.
  Dann ist Alternative B vorzulegen.
- Nach einer Stilllegung mit Rest wirkt ein alter Aufruf im neu vergebenen Bereich.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Anlass ist eine Frage von Open PAM. Review steht aus.

*Nach `Accepted` ist diese ADR immutable; Änderungen entstehen als neue ADR mit `Supersedes ADR-0207`.*
