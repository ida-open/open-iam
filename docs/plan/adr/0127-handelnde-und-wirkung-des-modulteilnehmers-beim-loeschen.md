# ADR-0127: Handelnde und Wirkung des Modulteilnehmers beim Löschen

**Status:** Proposed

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
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 g), h), k) und n) und Nr. 6 b)
und i),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 c) und Nr. 10 d),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) c), g) (1), h) und i),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 1 b),
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 6 b),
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
  (SPEC-311 Nr. 4 e)), beim Ende einer Vertretung aus dem Lebenszyklus (SPEC-412 Nr. 7) und beim Verwerfen eines
  Auftrags ohne manuelle Entscheidung (SPEC-123 e1)). Für das Beenden der Zuweisungen, das Entfernen der Zugriffe und
  der Konten nennen sie keinen.
- **Prüfung auf eigene Vorteile:** SPEC-386 Nr. 7 b) zählt das Beenden einer Zuweisung durch das Löschen der Identität
  zu den Änderungen, die zu Gunsten wirken können. Die Prüfung in Schritt k) bekommt die bestimmte Änderung als
  Überlagerung der Lesesicht (SPEC-388 Nr. 1 b)). `removing` schreibt vor k) und liefert nichts zurück. Die Lesesicht
  zeigt in k) schon das Nachher; ein Guard, der das Vorher daraus liest, sieht die beendete Zuweisung auf keiner Seite.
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
     removals: { objects: List<{ typeId, objectId }>, relations: List<RelationRef> },
     assignments: List<PlannedAssignmentChange>, records: List<PlannedRecordChange>,
     auditEvents: List<AuditEventDraft>
   }
   ```

   `removals` nennt jedes Objekt und jede Beziehung des Objektmodells, die eine Folge des Teilnehmers nach SPEC-125 h)
   oder i) entfallen lässt; in den IAM-Modulen sind das die Konten samt `account_of`, wenn SPEC-125 i) sie entfallen
   lässt, und die Zugriffe aus Anfragen (SPEC-424 Nr. 6 b)). Der Teilnehmer schreibt sie nicht. `assignments` nennt jede
   Zuweisung, die der Teilnehmer beendet hat, `records` jeden Datensatz einer Art aus SPEC-388 Nr. 1 b), den er geändert
   oder entfernt hat, je mit `before` aus dem Stand vor seinem Schreiben und `after` danach. Was er sonst schreibt
   (Begründungen, Vermerke, Läufe), nennt die Wirkung nicht; es geht nicht in die Prüfung auf eigene Vorteile ein.
   `auditEvents` sind die Ereignisse zu allem, was er geschrieben hat. Ein Teilnehmer ohne Folgen liefert leere Listen.
   `open-iam-identity` vereinigt die Wirkungen seiner `removeIdentity`-Aufrufe mit seiner eigenen nach Nr. 4.
3. **Ablauf:** Nach Schritt g) ruft die Object-Komponente `removing` bei jedem gebundenen Teilnehmer, nur bei einem
   teilnehmerpflichtigen Typ und in der Transaktion der Löschung. Danach liest sie den Stand jedes Objekts und jeder
   Beziehung aus `removals` und entfernt sie selbst, ohne die Schritte e), f) und i) für sie, mit `ObjectChanged.v2`
   bzw. `RelationChanged.v2` und je einem Audit-Ereignis. Dann folgt h) und sieht diesen Stand. In k) prüft genau ein
   `RightsChangeGuard.check` die ganze Änderung. Sie führt das gelöschte Objekt und jedes entfernte Objekt als
   `PlannedObjectChange` und jede entfernte Beziehung als `PlannedRelationChange` mit dem gelesenen Stand als `before`
   und ohne `after`, dazu `assignments` und `records` der Teilnehmer. Für jeden Eintrag der Änderung nimmt der Guard das
   Vorher aus `before` und das Nachher aus `after` (SPEC-388 Nr. 1 b)); allein für Einträge, die die Änderung nicht
   führt, liest er die Lesesicht. Die Lesesicht zeigt in k) das Nachher dessen, was vor k) geschrieben ist, und ist für
   kein Vorher eines geführten Eintrags Quelle. In n) hängt die Object-Komponente die Ereignisse der Teilnehmer mit
   ihren eigenen an. Kein Teilnehmer schreibt ein Audit-Ereignis selbst, und kein Teilnehmer ruft `ObjectWriter` oder
   den Guard.
4. **Vereinigung:** Ein Objekt und eine Beziehung stehen in der Änderung genau einmal, auch wenn zwei Teilnehmer sie
   nennen oder die Object-Komponente sie selbst als ausgehende Beziehung des gelöschten Objekts entfernt (SPEC-440 Nr. 2
   f)); `before` ist ihr Stand vor `removing`. Eine Zuweisungs- oder Datensatzkennung gehört genau einem Teilnehmer.
   Nennen zwei sie, bricht die Löschung mit `IllegalStateException` ab, und alles wird zurückgerollt.
5. **`actor` je Ereignisart der Folgen:**

   | Ereignis | `actor` | Grund |
   |---|---|---|
   | `ROLE_ASSIGNMENT_CHANGE` (Ende mit `LIFECYCLE`) | erster Eintrag von `write.actors` | SPEC-309 Nr. 5 rechnet das Beenden durch das Löschen der handelnden Person zu |
   | `ACCESS_GRANT_CHANGE` (Zugriff aus Anfrage entfernt) | erster Eintrag von `write.actors` | dieselbe Zurechnung; SPEC-424 nennt keinen Systemauslöser |
   | Ereignis zum entfernten Konto und zu `account_of` | erster Eintrag von `write.actors` | SPEC-125 i) nennt keinen Systemauslöser; die Object-Komponente schreibt es |
   | `ACCESS_REQUEST_CHANGE` (`FAIL`) | `{ issuer = "system", principalId = "governance-scheduler" }` | SPEC-310 Nr. 6 d) und SPEC-314 Nr. 4; der Wert ist bei Austritt und Löschen derselbe |
   | `SOD_EXCEPTION_CHANGE` (Ende) | Auslöser System nach SPEC-311 Nr. 4 e) | Folge der weggefallenen Person, keine Handlung an der Ausnahme |
   | `DEPUTYSHIP_CHANGE` (Ende) | Auslöser System nach SPEC-412 Nr. 7 | das Löschen beendet dort mit `LIFECYCLE` (SPEC-412 Nr. 4 b)), und Nr. 7 gibt dem Ende aus dem Lebenszyklus den Auslöser System |
   | `PROVISIONING_DECISION` (`DISCARDED`, `SOURCE_OBJECT_DELETED`) | `{ issuer = "system", principalId = "provisioning-worker" }` | SPEC-123 e1): Verwerfen ohne manuelle Entscheidung, etwa nach SPEC-125 i) (4) |

   Für ein Ereignis der Folgen nach SPEC-125 h) und i), das die Tabelle nicht nennt, gilt der Systemauslöser seiner
   Stelle, wenn sie einen nennt, sonst der erste Eintrag von `write.actors`. `correlationId` ist für
   jedes Ereignis, das in der Transaktion der Löschung entsteht, die von `write` (SPEC-123 e1) für die Provisionierung).
6. Fort gilt aus ADR-0126: Eine `BlfException` aus `removing` bricht die Löschung ab, eine Abweisung danach rollt alles
   zurück, und die Initialisierung sichert, dass ein Teilnehmer gebunden ist.
7. Beim Anwenden einer Löschung aus dem Löschprotokoll (SPEC-125 g)) läuft `removing` nicht; dort gelten g) (1) bis (6).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — `WriteContext` hinein, `RemovalEffect` zurück, Objekte und Beziehungen schreibt die Object-Komponente** | eine Prüfung über die ganze Änderung; ein Schreiber für das Objektmodell; Audit bleibt letzter Schritt wie bei `ObjectWriter.apply` | zwei Signaturen ändern sich; jeder Teilnehmer bildet seine Wirkung als Delta |
| B — Signatur von ADR-0126 behalten, `actor` aus `causes.actors`, Vorher aus der bei `open` gebundenen Sicht | keine Vertragsänderung | `causes` führt keine `correlationId` und nicht den Eintrag für `actor`; dass `open` ein Vorher festhält, sagt SPEC-388 Nr. 1 a) nicht, und es gälte für jeden Aufrufer des Guards |
| C — die Object-Komponente liest `EffectiveRoleSource.unended` vor und nach `removing` | keine neue Rückgabe | der generische Kern lernt, dass ein teilnehmerpflichtiger Typ eine Identität ist; Datensätze, Konten und Zugriffe fehlen; Audit bleibt ungelöst |
| D — der Teilnehmer schreibt Konten und Zugriffe über `ObjectWriter` oder prüft selbst | Teilnehmer kennt seine Wirkung | zweite Prüfung auf eigene Vorteile für einen Teil derselben Änderung; ein Handle gilt für genau eine Prüfung je Transaktion (SPEC-388 Nr. 1 a)) |
| E — der Teilnehmer schreibt Konten und Zugriffe direkt in die Speicher des Objektmodells | keine Rückgabe von Entfernungen | IAM-Module bräuchten die Speicherverträge des Objektmodells; Versionen, `ObjectChanged.v2` und Audit entstünden an zwei Orten |

## Konsequenzen

- Positiv: Die Löschung einer Identität trägt Handelnde, Audit und eine Prüfung auf eigene Vorteile über die ganze
  Änderung wie jeder andere Command.
- Negativ: `MutationParticipant` und `IdentityRemovalParticipant` ändern ihre Signatur; Teilnehmer, die beim Löschen
  nichts tun, liefern eine leere Wirkung.
- Die Sicht behält die Kanten `MutationParticipant` und `IdentityRemovalParticipant`; eine neue Kante entsteht nicht.
- Folgepflicht nach Annahme: die Stellen im `Schärft:`-Feld; ADR-0126 wird `Superseded`. Bis zur Annahme gilt die
  Spezifikation nach ADR-0126, und für `removing` entsteht kein Code.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Port-Contract-Fall | `removing` nach der Version und vor der Prüfung der Referenzen; ein anderer Typ ruft es nicht; eine Ausnahme lässt den Stand unverändert; bei bestätigtem Konto nennt `removals` das Konto samt `account_of`, und der Teilnehmer hat sie nicht geschrieben | `make contract-test` |
| Fall im Use Case, eigene Vorteile | Ein Principal der Person X löscht eine Identität von X in `PLANNED` mit einer Zuweisung in `SCHEDULED`, deren Berechtigung ein Verbot nennt: `OWN_ADVANTAGE_REJECTED`, Stand unverändert. Rot, wenn der Guard das Vorher aus der Lesesicht liest | `make test` |
| Fall im Use Case, `actor` | Löschen einer Identität in `PLANNED` mit Zuweisung in `SCHEDULED` und offener Anfrage als Begünstigte: `ROLE_ASSIGNMENT_CHANGE` mit dem Principal, `ACCESS_REQUEST_CHANGE` mit `governance-scheduler`, beide mit der `correlationId` des Commands | `make test` |
| Fall im Use Case, Vereinigung | Zwei Teilnehmer nennen dieselbe Zuweisungskennung: Abbruch, Stand unverändert; zwei nennen dieselbe Beziehung: ein Eintrag | `make test` |
| Durchstich | Identität mit Lebenszyklus `DELETED` und bestätigtem Konto (SPEC-125 i) (1)): Löschen gelingt, Konto samt `account_of` entfernt; Identität mit einer Zuweisung in `ACTIVE`: `OBJECT_REFERENCED` | `make e2e-embedded` |
| Architekturprüfung | `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |

## Re-Evaluierungs-Trigger

Ein weiterer Typ erhält die Markierung teilnehmerpflichtig (die Liste in SPEC-253 Nr. 10 d) nennt mehr als `identity`),
oder ein Change Request ändert das Löschen nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-558 |
