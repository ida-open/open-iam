# ADR-0127: Handelnde und Wirkung des Modulteilnehmers beim Löschen

**Status:** Proposed

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0126](0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md) ganz. Ihre
Entscheidung gilt hier fort; geändert sind die Signaturen von `removing` und `removeIdentity` und der Rückfluss ihrer
Wirkung in die Prüfung auf eigene Vorteile und das Audit des Commands. Dazu kommen die Abgrenzung zum Löschprotokoll
und ein `Schärft:`-Feld, das alle bewegten Stellen nennt.

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0126](0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md).

**Schärft:**
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 g), h), k) und n) und Nr. 6 i),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 c) und Nr. 10 d),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) c), g) (1), h)
und i),
[`ARC-002`](../../../spec/architecture.md#arc-002).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

ADR-0126 lässt die Object-Komponente beim Löschen eines Objekts eines teilnehmerpflichtigen Typs
`MutationParticipant.removing(tx, tenantId, typeId, objectId, causes)` rufen; `open-iam-identity` führt darin die Folgen
nach SPEC-125 h) und i) aus und ruft `IdentityRemovalParticipant.removeIdentity(tx, tenantId, identityId)`
(SPEC-341 Nr. 10 d)). Drei Dinge trägt diese Signatur nicht:

- **Handelnde und Audit:** Die Folgen beenden Zuweisungen, lassen Anfragen scheitern und entfernen Zugriffe und Konten,
  je mit Audit-Ereignis (SPEC-309 Nr. 6, SPEC-125 i)). Ein Ereignis trägt `actor` und `correlationId` (SPEC-123); der
  `actor` ist der erste Eintrag von `actors` des `WriteContext` (SPEC-440 Nr. 6 b)). `causes` führt Urheber, nicht diese
  Rolle, und keine `correlationId`. `removeIdentity` erhält weder das eine noch das andere.
- **Prüfung auf eigene Vorteile:** SPEC-386 Nr. 7 b) zählt das Beenden einer Zuweisung durch das Löschen der Identität
  zu den Änderungen, die zu Gunsten wirken können. Die Prüfung in Schritt k) bekommt „die inzwischen bestimmte Änderung“
  (SPEC-440 Nr. 5 k), SPEC-388 Nr. 1 b)). `removing` liefert nichts zurück; was es beendet hat, kennt die
  Object-Komponente nicht. Ein Bau, der das Vorher aus der Sicht nach `removing` liest, sieht das Beenden nicht.
- **Form:** Das `Schärft:`-Feld von ADR-0126 nennt Nr. 5 h), der Schritt steht in Nr. 5 g); `SPEC-125` c) und g) (1)
  sind bewegt und nicht genannt. Ein Nachzug nach Baseline-Regelwerk `modul-04-adrs.md` §Nachzug ist keine
  Überschreibung, wenn sich allein Adresse oder Form ändern. Hier ändert sich der erklärte Wirkungsbereich. Deshalb
  steht die Korrektur hier.

Das Anwenden einer Löschung aus dem Löschprotokoll (SPEC-125 g)) hat keinen Handelnden, läuft ohne
Berechtigung und Prüfung auf eigene Vorteile und hat einen eigenen Umfang in g) (1) bis (6). Über welchen Vertrag die
IAM-Module dort ihre Wirkungen ausführen, legt diese ADR nicht fest.

## Entscheidung

1. Die Signaturen lauten `MutationParticipant.removing(tx, write: WriteContext, typeId, objectId): RemovalEffect` und
   `IdentityRemovalParticipant.removeIdentity(tx, write: WriteContext, identityId): RemovalEffect`. `write` ist der
   `WriteContext` des Commands (SPEC-440 Nr. 6). Sein Mandant ist der der Löschung, sein erster Eintrag von `actors`
   ist der `actor` jedes Audit-Ereignisses der Folgen. Die Personen in `actors` sind die Handelnden nach
   SPEC-386 Nr. 7 b).
2. `RemovalEffect { relations: List<PlannedRelationChange>, assignments: List<PlannedAssignmentChange>,
   records: List<PlannedRecordChange>, auditEvents[] }` nennt, was der Teilnehmer in der Transaktion geschrieben hat,
   in der Form von SPEC-388 Nr. 1 b), und die Audit-Ereignisse dazu. Ein Teilnehmer ohne Folgen liefert vier leere
   Listen. `open-iam-identity` vereinigt die Wirkungen der `removeIdentity`-Aufrufe mit seiner eigenen.
3. Die Object-Komponente vereinigt die Wirkungen aller Teilnehmer mit ihrer eigenen Änderung. Die Prüfung in Schritt k)
   bekommt sie als Teil der bestimmten Änderung, mit dem Vorher vor `removing`. Die Audit-Ereignisse hängt sie in
   Schritt n) mit ihren eigenen an. Ein Teilnehmer schreibt kein Audit-Ereignis selbst.
4. Fort gilt aus ADR-0126: Aufruf nach Schritt g) und vor Schritt h), in der Transaktion der Löschung, bei jedem
   gebundenen Teilnehmer, nur bei einem teilnehmerpflichtigen Typ. Eine `BlfException` aus `removing` bricht die
   Löschung ab, h) sieht den Stand nach `removing`, und eine Abweisung danach rollt alles zurück. Die
   Initialisierung sichert, dass ein Teilnehmer gebunden ist.
5. Beim Anwenden einer Löschung aus dem Löschprotokoll (SPEC-125 g)) läuft `removing` nicht; dort gelten g) (1) bis (6).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — `WriteContext` hinein, `RemovalEffect` zurück** | ein Vertrag trägt Handelnde, `correlationId` und den Rückfluss in k) und n); Audit bleibt letzter Schritt wie bei `ObjectWriter.apply` | zwei Signaturen in `blf-api` und `open-iam-api` ändern sich; jeder Teilnehmer bildet seine Wirkung als Delta |
| B — Signatur von ADR-0126 behalten, `actor` aus `causes.actors`, Vorher aus der bei `open` gebundenen Sicht | keine Vertragsänderung | `causes` führt keine `correlationId` und nicht den Eintrag für `actor`; dass `open` ein Vorher festhält, sagt SPEC-388 Nr. 1 a) nicht und gälte dann für jeden Aufrufer des Guards |
| C — die Object-Komponente liest `EffectiveRoleSource.unended` vor und nach `removing` | keine neue Rückgabe | der generische Kern lernt, dass ein teilnehmerpflichtiger Typ eine Identität ist; Datensätze und Zugriffe fehlen; Audit bleibt ungelöst |
| D — `removing` prüft selbst auf eigene Vorteile | Teilnehmer kennt seine Wirkung | ein Handle gilt für genau eine Prüfung je Transaktion (SPEC-388 Nr. 1 a)); zwei Prüfungen desselben Commands sähen je einen Teil |

## Konsequenzen

- Positiv: Die Löschung einer Identität trägt Handelnde, Audit und Prüfung auf eigene Vorteile wie jede andere
  Änderung des Commands.
- Negativ: `MutationParticipant` und `IdentityRemovalParticipant` ändern ihre Signatur; die Teilnehmer, die beim Löschen
  nichts tun, liefern eine leere Wirkung.
- Die Sicht behält die Kanten `MutationParticipant` und `IdentityRemovalParticipant`; eine neue Kante entsteht nicht.
- Folgepflicht nach Annahme: Signaturen und Rückfluss in SPEC-341 Nr. 1 c) und Nr. 10 d), Schritte g), k) und n) in
  SPEC-440 Nr. 5, Wortlaut in SPEC-125 h) und i); ADR-0126 wird `Superseded`. Bis zur Annahme gilt die Spezifikation
  nach ADR-0126, und für `removing` entsteht kein Code.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Port-Contract-Fall | `removing` nach der Version und vor der Prüfung der Referenzen; ein anderer Typ ruft es nicht; eine Ausnahme lässt den Stand unverändert; der gelieferte `RemovalEffect` nennt genau das Geschriebene | `make contract-test` |
| Fall im Use Case | Eine Person löscht ihre eigene Identität mit einer künftigen Zuweisung, deren Berechtigung ein Verbot nennt: `OWN_ADVANTAGE_REJECTED`, Stand unverändert; jedes Audit-Ereignis der Folgen trägt den `actor` und die `correlationId` des Commands | `make test` |
| Durchstich | Löschen einer Identität mit bestätigtem Konto gelingt; mit einer aktiven Zuweisung `OBJECT_REFERENCED` | `make e2e-embedded` |
| Architekturprüfung | `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |

## Re-Evaluierungs-Trigger

Ein weiterer Typ erhält die Markierung teilnehmerpflichtig (die Liste in SPEC-253 Nr. 10 d) nennt mehr als `identity`),
oder ein Change Request ändert das Löschen nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-558 |
