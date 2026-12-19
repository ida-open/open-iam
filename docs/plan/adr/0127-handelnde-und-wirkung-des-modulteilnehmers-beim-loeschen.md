# ADR-0127: Handelnde und Wirkung des Modulteilnehmers beim Löschen

**Status:** Accepted

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0126](0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) ganz. Ihre
Entscheidung gilt hier fort. Geändert sind die Signaturen von `removing` und `removeIdentity`, der Rückfluss ihrer
Wirkung in die Prüfung auf eigene Vorteile und das Audit des Commands und der Schreiber der Objekte und Beziehungen, die
beim Löschen mitgehen. Dazu kommen die Abgrenzung zum Löschprotokoll und ein `Schärft:`-Feld, das alle bewegten Stellen
nennt.

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0126](0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md).

**Schärft:**
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 h), Nr. 5 g), h), k), l) und n)
und Nr. 6 b) und i),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 c) und Nr. 10 d),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) b), c), g) (1), h) und i),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 b) und e),
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 6 b) und Nr. 7,
[`SPEC-310`](../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6 d),
[`SPEC-311`](../../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4 e),
[`SPEC-314`](../../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz)
Nr. 4,
[`SPEC-412`](../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 7,
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis) e1),
[`ARC-002`](../../../spec/architecture.md#arc-002).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

ADR-0126 lässt die Object-Komponente beim Löschen eines Objekts eines teilnehmerpflichtigen Typs
`MutationParticipant.removing(tx, tenantId, typeId, objectId, causes)` rufen. `open-iam-identity` führt darin die Folgen
nach SPEC-125 h) und i) aus und ruft `IdentityRemovalParticipant.removeIdentity(tx, tenantId, identityId)`
(SPEC-341 Nr. 10 d)). Vier Dinge trägt das nicht:

- **Handelnde und Audit:** Die Folgen beenden Zuweisungen, lassen Anfragen scheitern, beenden Ausnahmen und Vertretungen
  und entfernen Zugriffe und Konten, je mit Audit-Ereignis. Ein Ereignis trägt `actor` und `correlationId` (SPEC-123).
  `causes` führt Urheber, aber weder den Eintrag, der `actor` stellt (SPEC-440 Nr. 6 b)), noch eine `correlationId`;
  `removeIdentity` erhält keines von beiden. Welcher `actor` richtig ist, legen einige Stellen je Ereignisart fest:
  Systemauslöser beim Scheitern einer Anfrage (SPEC-310 Nr. 6 d), SPEC-314 Nr. 4), beim Ende einer Ausnahme
  (SPEC-311 Nr. 4 e)), beim Ende einer Vertretung aus dem Lebenszyklus oder dem Wechsel der Vorgesetzten (SPEC-412
  Nr. 7) und beim Verwerfen eines Auftrags ohne manuelle Entscheidung (SPEC-123 e1)). Für das Beenden der Zuweisungen,
  das Entfernen der Zugriffe und der Konten nennen sie keinen. Für einen Zugriff legt SPEC-424 Nr. 7 statt
  `RELATION_DELETE` ein `ACCESS_GRANT_CHANGE` fest (SPEC-440 Nr. 2 h)).
- **Prüfung auf eigene Vorteile:** Ausgewertet wird mit den nicht beendeten Zuweisungen, auch künftigen, mit offenen
  Anfragen `ASSIGN` wie mit Zuweisungen und mit vorgemerkten Zugriffen und offenen Anfragen auf Zugriffe wie mit
  Beziehungen (SPEC-386 Nr. 4 c)); die Personen der Handelnden liefert `identitiesOfActors` aus den Zuordnungen der
  Principals (SPEC-348 Nr. 7 a)). Das Löschen beendet oder entfernt all das (SPEC-125 h), SPEC-424 Nr. 6 b), SPEC-346
  Nr. 7). Die Prüfung in Schritt k) bekommt die Änderung als Überlagerung der Lesesicht (SPEC-388 Nr. 1 b)).
  `removing` schreibt vor k) und liefert nichts zurück; die Lesesicht zeigt in k) schon das Nachher. Was `removing`
  entfernt, fehlt der Prüfung vorher wie nachher, und ein Verbot, das daran hing, entfällt ungesehen.
- **Schreiber der Objekte:** `open-iam-provisioning` entfernt beim Löschen jedes `account` samt `account_of`
  (SPEC-125 i)), `open-iam-access` die Zugriffe aus Anfragen (SPEC-424 Nr. 6 b)). Das sind Objekte und Beziehungen des
  Objektmodells, `account` ein verwalteter Typ. Über `ObjectWriter` liefen dafür die Schritte g) bis l) noch einmal,
  mit einer zweiten Prüfung auf eigene Vorteile für einen Teil derselben Änderung.
- **Form:** Das `Schärft:`-Feld von ADR-0126 nennt Nr. 5 h), der Schritt steht in Nr. 5 g); weitere bewegte Stellen
  fehlen. Ein Nachzug nach Baseline-Regelwerk `modul-04-adrs.md` §Nachzug deckt allein Adresse und Form, hier ändert
  sich der erklärte Wirkungsbereich.

Das Anwenden einer Löschung aus dem Löschprotokoll (SPEC-125 g)) hat keinen Handelnden, läuft ohne Berechtigung und
Prüfung auf eigene Vorteile und hat Umfang und Folgen in g) (1) bis (6). Über welchen Vertrag die IAM-Module dort
wirken, legt diese ADR nicht fest.

## Entscheidung

1. **Signaturen:** `MutationParticipant.removing(tx, write: WriteContext, typeId, objectId): RemovalEffect` und
   `IdentityRemovalParticipant.removeIdentity(tx, write: WriteContext, identityId): RemovalEffect`. `write` ist der
   `WriteContext` des Commands (SPEC-440 Nr. 6) mit Mandant, `causes`, `actors` und `correlationId`. Die Personen in
   `actors` sind die Handelnden nach SPEC-386 Nr. 7 b).
2. **Wirkung:**

   ```text
   RemovalEffect {
     objects: List<{ typeId, objectId }>, relations: List<RemovedRelation>,
     assignments: List<PlannedAssignmentChange>, records: List<PlannedRecordChange>,
     pending: List<PlannedPendingChange>, identityMembership: IdentityMembershipChange,
     auditEvents: List<AuditEventDraft>
   }
   RemovedRelation { relation: RelationRef, ownAudit: Boolean }
   PlannedPendingChange { pendingId: String, before: PendingState?, after: PendingState? }
   PendingState = RoleRequest(identityId, roleId, validFrom?, validTo?)
                | AccessRequest(relation: RelationRef, validTo?) | ScheduledAccess(relation: RelationRef, validTo?)
   ```

   - `objects` und `relations` nennen die Objekte und Beziehungen des Objektmodells, die eine Folge des Teilnehmers
     entfallen lässt: die Konten samt `account_of`, wenn SPEC-125 i) sie entfallen lässt, und die Zugriffe aus Anfragen
     (SPEC-424 Nr. 6 b)). Der Teilnehmer schreibt sie nicht. `ownAudit` ist wahr, wenn eine Stelle der Spezifikation für
     das Entfernen eine eigene Aktion festlegt; das ist der Zugriff aus einer Anfrage (`ACCESS_GRANT_CHANGE`, SPEC-424
     Nr. 7).
   - `assignments` nennt jede Zuweisung, die der Teilnehmer beendet hat, `records` jeden Datensatz der Arten nach
     SPEC-383 Nr. 2, den er geändert oder entfernt hat, darunter die Zuweisung (`ASSIGNMENT`) und die gescheiterte
     Anfrage (`ACCESS_REQUEST`).
   - `pending` nennt jede offene Anfrage `ASSIGN` auf eine Rolle oder einen Zugriff, die scheitert, und jeden
     vorgemerkten Zugriff (`SCHEDULED`, SPEC-424 Nr. 1), der entfällt; `pendingId` ist `requestId` bzw. `grantId`.
   - `identityMembership` nennt die Identität mit ihrer Person vorher und ohne Person nachher und jeden Principal,
     dessen Zuordnung zu ihr nach SPEC-346 Nr. 7 endet, mit der Identität vorher und ohne nachher.
   - `before` jedes Eintrags ist der Stand, bevor der Teilnehmer schreibt, `after` der Stand danach; ein entfallener
     Eintrag hat kein `after`. `auditEvents` sind die Ereignisse zu allem, was der Teilnehmer schreibt; die Ereignisse
     der Outbox zu seinen eigenen Daten schreibt er selbst. Ein Teilnehmer ohne Folgen liefert leere Listen.
     `open-iam-identity` vereinigt die Wirkungen seiner `removeIdentity`-Aufrufe mit seiner eigenen nach Nr. 5.
3. **Vollständigkeit gegen SPEC-125 h) und i):** Jede Folge steht in der Wirkung, oder sie ist aus der Prüfung genommen,
   weil keine Quelle der Prüfung (die Änderung nach SPEC-388 Nr. 1 b), die Quellen nach Nr. 1 e) und
   `identitiesOfActors`) sie liest; eine Folge, die keine Quelle liest, kann das Ergebnis nicht ändern.

   | Folge | Ort in der Wirkung bzw. Grund |
   |---|---|
   | noch nicht begonnene Zuweisungen enden (`LIFECYCLE`) | `assignments`, `records` |
   | Begründungen der Anfragen und Ausnahmen entfernt | aus der Prüfung genommen: SPEC-383 Nr. 2 führt keine Begründung |
   | Vertretungen beendet und entfernt | aus der Prüfung genommen: keine Datensatzart nach SPEC-383 Nr. 2, keine Quelle nach SPEC-388 Nr. 1 e) |
   | Zugriffe aus Anfragen entfernt | `relations` mit `ownAudit`, `records` |
   | vorgemerkte Zugriffe entfallen | `pending` (`ScheduledAccess`) |
   | offene Anfragen mit ihr als Begünstigter `FAILED` | `pending` (`RoleRequest`, `AccessRequest`), `records` |
   | Datensätze der Organisation, der Dienstidentitäten und Ruheeinträge entfernt | Beziehungen der Identität mit Ruhestand im Vorher nach Nr. 4; Verantwortung über `identity_responsible`, das die Object-Komponente entfernt; die übrigen Datensätze liest keine Quelle |
   | Zuordnungen der Principals ohne Aussteller und Kennung | `identityMembership` |
   | offene Anforderungen mit ihr unter `affected` `LAPSED` (SPEC-346 Nr. 7) | aus der Prüfung genommen: keine Quelle liest sie |
   | Ausnahmen der Funktionstrennung, deren `personId` sie ist, enden (SPEC-311 Nr. 4 e)) | aus der Prüfung genommen: keine Datensatzart nach SPEC-383 Nr. 2, keine Quelle nach SPEC-388 Nr. 1 e) |
   | Sperrvermerke, angehaltene Läufe, Bestandsaufnahme, Vermerke der Zurückhaltung, Eigentumsnachweise | aus der Prüfung genommen: keine Quelle liest sie |
   | Konten samt `account_of` und Freigaben entfernt (i)) | `objects`, `relations`; Freigaben liest keine Quelle |
   | Aufträge `DISCARDED` (i) (4)) | aus der Prüfung genommen: keine Quelle liest Aufträge |

4. **Ablauf und Vorher:** Nach Schritt g) liest die Object-Komponente den Stand jeder Beziehung mit dem gelöschten
   Objekt als Quelle oder Ziel in der Lesesicht, mit Ruhestand. Dann ruft sie `removing` bei jedem gebundenen
   Teilnehmer, nur bei einem teilnehmerpflichtigen Typ und in der Transaktion der Löschung. Danach entfernt sie die
   Objekte und Beziehungen aus `objects` und `relations` selbst, ohne die Schritte e), f) und i) für sie, mit je einem
   `ObjectChanged.v2` bzw. `RelationChanged.v2`. Ein Audit-Ereignis `OBJECT_DELETE` bzw. `RELATION_DELETE` schreibt sie
   für jeden Eintrag ohne `ownAudit`; für einen mit `ownAudit` tritt das Ereignis des Teilnehmers an seine Stelle
   (SPEC-440 Nr. 2 h)), sodass ein Zugriff genau ein `ACCESS_GRANT_CHANGE` und genau ein `RelationChanged.v2` ergibt.
   Dann folgt h) und sieht diesen Stand. In k) prüft genau ein `RightsChangeGuard.check` die ganze Änderung:
   - Das gelöschte Objekt und jedes Objekt aus `objects` stehen als `PlannedObjectChange` mit ihrem Stand in der
     Lesesicht als `before`, den `removing` nicht ändert (Nr. 2), jede entfernte Beziehung als `PlannedRelationChange`
     mit dem vor `removing` gelesenen Stand als `before`, beide ohne `after`; dazu `assignments`, `records`, `pending`
     und `identityMembership`.
   - Für jeden Eintrag der Änderung nimmt der Guard das Vorher aus `before` und das Nachher aus `after`. Ein Eintrag aus
     `pending` zählt mit `before` vorher und mit `after` nachher wie ein Ergebnis der Quellen nach SPEC-388 Nr. 1 e)
     (`RoleRequest` wie eine offene Anfrage von `unended`, die übrigen wie ein Tripel von `planned`); die Quellen lesen
     in k) die Lesesicht, die ihn nicht mehr zeigt. Allein für Einträge, die die Änderung nicht führt, liest der Guard
     die Lesesicht; für kein Vorher eines geführten Eintrags ist sie Quelle.
   - In n) hängt die Object-Komponente die Ereignisse der Teilnehmer mit ihren eigenen an. Kein Teilnehmer schreibt ein
     Audit-Ereignis selbst, und kein Teilnehmer ruft `ObjectWriter` oder den Guard.
5. **Vereinigung und Vertragsrand:** Ein Objekt, eine Beziehung, eine Zuweisung, ein Datensatz und ein Eintrag aus
   `pending` stehen in der Änderung genau einmal. Nennen mehrere Quellen dieselbe Beziehung (Teilnehmer oder die
   Object-Komponente selbst nach SPEC-440 Nr. 2 f)), ist `before` der Stand aus Nr. 4, und `ownAudit` gilt, wenn eine
   Quelle es setzt. Ein Objekt oder eine Beziehung in der Wirkung, die es im Mandanten nicht gibt, deren `typeId` nicht
   passt oder die das gelöschte Objekt nicht als Ende bzw. als Ende einer entfernten Beziehung hat, eine Zuweisungs-,
   Datensatz- oder `pendingId`, die zwei Teilnehmer nennen, und eine zweite Änderung derselben Identität oder desselben
   Principals in `identityMembership` brechen die Löschung mit `IllegalStateException` ohne Kennungen, Code und Audit
   ab, wie eine verletzte Vorbedingung nach SPEC-440 Nr. 6 b); alles wird zurückgerollt.
6. **`actor` je Ereignisart der Folgen:**

   | Ereignis | `actor` | Grund |
   |---|---|---|
   | `ROLE_ASSIGNMENT_CHANGE` (Ende mit `LIFECYCLE`) | erster Eintrag von `write.actors` | SPEC-309 Nr. 5 rechnet das Beenden durch das Löschen der handelnden Person zu |
   | `ACCESS_GRANT_CHANGE` (Zugriff aus Anfrage entfernt, vorgemerkter Zugriff entfallen) | erster Eintrag von `write.actors` | dieselbe Zurechnung; SPEC-424 nennt keinen Systemauslöser |
   | `OBJECT_DELETE` und `RELATION_DELETE` zu Konto und `account_of` | erster Eintrag von `write.actors` | SPEC-125 i) nennt keinen Systemauslöser; die Object-Komponente schreibt sie |
   | `ACCESS_REQUEST_CHANGE` (`FAIL`) | `{ issuer = "system", principalId = "governance-scheduler" }` | SPEC-310 Nr. 6 d) und SPEC-314 Nr. 4; der Wert ist bei Austritt und Löschen derselbe |
   | `SOD_EXCEPTION_CHANGE` (Ende) | Auslöser System nach SPEC-311 Nr. 4 e) | Folge der weggefallenen Person, keine Handlung an der Ausnahme |
   | `DEPUTYSHIP_CHANGE` (Ende) | Auslöser System nach SPEC-412 Nr. 7 | das Löschen beendet mit `LIFECYCLE` (SPEC-412 Nr. 4 b)) bzw., wenn die gelöschte Identität die festlegende Vorgesetzte war, mit `MANAGER_CHANGED` (Nr. 4 d)); Nr. 7 gibt beiden den Auslöser System |
   | `PROVISIONING_DECISION` (`DISCARDED`, `SOURCE_OBJECT_DELETED`) | `{ issuer = "system", principalId = "provisioning-worker" }` | SPEC-123 e1): Verwerfen ohne manuelle Entscheidung, etwa nach SPEC-125 i) (4) |

   Für ein Ereignis der Folgen nach SPEC-125 h) und i), das die Tabelle nicht nennt, gilt der Systemauslöser seiner
   Stelle, wenn sie einen nennt, sonst der erste Eintrag von `write.actors`. `correlationId` ist für jedes Ereignis, das
   in der Transaktion der Löschung entsteht, die von `write` (SPEC-123 e1) für die Provisionierung).
7. Fort gilt aus ADR-0126: Eine `BlfException` aus `removing` bricht die Löschung ab, eine Abweisung danach rollt alles
   zurück, und die Initialisierung sichert, dass ein Teilnehmer gebunden ist.
8. Beim Anwenden einer Löschung aus dem Löschprotokoll (SPEC-125 g)) läuft `removing` nicht; dort gelten g) (1) bis (6).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — `WriteContext` hinein, vollständige Wirkung zurück, Objekte und Beziehungen schreibt die Object-Komponente** | eine Prüfung über die ganze Änderung; ein Schreiber für das Objektmodell; Audit bleibt letzter Schritt wie bei `ObjectWriter.apply` | zwei Signaturen ändern sich; jeder Teilnehmer bildet seine Wirkung als Delta; `RightsChange` erhält `pending` |
| B — Signatur von ADR-0126 behalten, `actor` aus `causes.actors`, Vorher aus der bei `open` gebundenen Sicht | keine Vertragsänderung | `causes` führt keine `correlationId` und nicht den Eintrag für `actor`; dass `open` ein Vorher festhält, sagt SPEC-388 Nr. 1 a) nicht, und es gälte für jeden Aufrufer des Guards |
| C — die Object-Komponente liest `EffectiveRoleSource.unended` vor und nach `removing` | keine neue Rückgabe | der generische Kern lernt, dass ein teilnehmerpflichtiger Typ eine Identität ist; Zugriffe, Anfragen, Zuordnungen und Konten fehlen; Audit bleibt ungelöst |
| D — der Teilnehmer schreibt Konten und Zugriffe über `ObjectWriter` oder prüft selbst | Teilnehmer kennt seine Wirkung | zweite Prüfung auf eigene Vorteile für einen Teil derselben Änderung; ein Handle gilt für genau eine Prüfung je Transaktion (SPEC-388 Nr. 1 a)) |
| E — der Teilnehmer schreibt Konten und Zugriffe direkt in die Speicher des Objektmodells | keine Rückgabe von Entfernungen | IAM-Module bräuchten die Speicherverträge des Objektmodells; Versionen, `ObjectChanged.v2` und Audit entstünden an zwei Orten |
| F — `removing` bestimmt nur, die Teilnehmer schreiben erst nach k) | die Lesesicht in k) ist das Vorher | das Nachher braucht dieselbe vollständige Wirkung; h) müsste Referenzen gegen einen geplanten Stand zählen; zwei Aufrufe je Teilnehmer |

## Konsequenzen

- Positiv: Die Löschung einer Identität trägt Handelnde, Audit und eine Prüfung auf eigene Vorteile über die ganze
  Änderung wie jeder andere Command; eine Folge fehlt der Prüfung allein, wenn keine ihrer Quellen sie liest.
- Negativ: `MutationParticipant` und `IdentityRemovalParticipant` ändern ihre Signatur; `RightsChange` erhält `pending`;
  Teilnehmer, die beim Löschen nichts tun, liefern eine leere Wirkung. Eine neue Folge in SPEC-125 h) oder i) verlangt
  eine Zeile in der Tabelle unter Nr. 3.
- Die Sicht behält die Kanten `MutationParticipant` und `IdentityRemovalParticipant`; eine neue Kante entsteht nicht.
- Die Prüfung nach SPEC-404 bleibt, wie sie ist: Das Löschen nimmt Sollzustände in Zielen nur weg, und ein Verlust ist
  dort kein Gewinn (SPEC-404 Nr. 3).
- Folgepflicht nach Annahme: die Stellen im `Schärft:`-Feld; ADR-0126 wird `Superseded`. Bis zur Annahme gilt die
  Spezifikation nach ADR-0126, und für `removing` entsteht kein Code.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Port-Contract-Fall | `removing` nach der Version und vor der Prüfung der Referenzen; ein anderer Typ ruft es nicht; eine Ausnahme lässt den Stand unverändert; bei bestätigtem Konto nennt die Wirkung das Konto samt `account_of`, und der Teilnehmer hat sie nicht geschrieben | `make contract-test` |
| Fall im Use Case, eigene Vorteile über eine Zuweisung | Ein Principal der Person X löscht eine Identität von X in `PLANNED` mit einer Zuweisung in `SCHEDULED`, deren Berechtigung ein Verbot nennt: `OWN_ADVANTAGE_REJECTED`, Stand unverändert. Rot, wenn der Guard das Vorher aus der Lesesicht liest | `make test` |
| Fall im Use Case, eigene Vorteile über einen vorgemerkten Zugriff | wie oben, statt der Zuweisung ein vorgemerkter Zugriff in eine Gruppe, deren Mitgliedschaft ein Verbot trägt: `OWN_ADVANTAGE_REJECTED`. Rot, wenn `pending` fehlt | `make test` |
| Fall im Use Case, Zuordnung | der löschende Principal ist allein der gelöschten Identität zugeordnet, und sie hat eine Zuweisung in `SCHEDULED` mit Verbot: `OWN_ADVANTAGE_REJECTED`. Rot, wenn `identityMembership` fehlt | `make test` |
| Fall im Use Case, `actor` und Audit | Löschen einer Identität in `PLANNED` mit Zuweisung in `SCHEDULED`, Zugriff aus Anfrage und offener Anfrage als Begünstigte: `ROLE_ASSIGNMENT_CHANGE` mit dem Principal, `ACCESS_REQUEST_CHANGE` mit `governance-scheduler`, alle mit der `correlationId` des Commands; zur Beziehung des Zugriffs genau ein `ACCESS_GRANT_CHANGE`, kein `RELATION_DELETE` und genau eine Zeile `RelationChanged.v2` | `make test` |
| Fall im Use Case, Vertragsrand | zwei Teilnehmer nennen dieselbe Zuweisungskennung, oder einer nennt ein Objekt eines anderen Mandanten: Abbruch, Stand unverändert; zwei nennen dieselbe Beziehung: ein Eintrag | `make test` |
| Durchstich | Identität mit Lebenszyklus `DELETED` und bestätigtem Konto (SPEC-125 i) (1)): Löschen gelingt, Konto samt `account_of` entfernt | `make e2e-embedded` |
| Architekturprüfung | `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |

## Re-Evaluierungs-Trigger

Ein weiterer Typ erhält die Markierung teilnehmerpflichtig (die Liste in SPEC-253 Nr. 10 d) nennt mehr als `identity`),
oder ein Change Request ändert das Löschen nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-558 |
| 2026-12-19 | Accepted | Annahme durch den Operator |
