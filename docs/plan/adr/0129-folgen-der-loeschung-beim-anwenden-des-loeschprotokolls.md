# ADR-0129: Folgen der Löschung beim Anwenden des Löschprotokolls über den Modulteilnehmer

**Status:** Proposed

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md).

**Schärft:**
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) g) (1) bis (6),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 c) und Nr. 8,
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 i),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 f),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 6,
[`SPEC-310`](../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6 a) und d),
[`SPEC-314`](../../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz)
Nr. 4,
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 6 und Nr. 7,
[`SPEC-425`](../../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 4,
[`SPEC-412`](../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 7 und Nr. 8,
[`ARC-002`](../../../spec/architecture.md#arc-002).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Bei jeder Initialisierung wendet das Framework je Mandant jede Löschung seines Löschprotokolls an, deren Objekt noch
vorhanden ist ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Nr. 4,
SPEC-125 g)). Die Löschung gewinnt: Was noch auf das Objekt oder vom Objekt führt, wird entfernt oder beendet, ohne
Berechtigung, `MutationGuard`, `removing`, Validierung und Prüfung auf eigene Vorteile, mit `actor` `bootstrap`
(g) (1)). Das betrifft jeden gelöschten Typ, nicht nur die Identität: auch Rollen (`REVOKED`), Zielobjekte
(`TARGET_DELETED`), Angebote und Organisationseinheiten.

Die Folgen liegen in den Daten der IAM-Module: Zuweisungen und Zugriffsdatensätze enden über die Zuweisungsschranke von
`open-iam-access` (g) (2)), offene Zugriffsanfragen in `open-iam-governance` gehen nach `FAILED` (g) (3)), Konten und
ihre Freigaben in `open-iam-provisioning` entfallen (g) (5)), Vertretungen gelöschter Identitäten entfallen
(SPEC-412 Nr. 8), Organisationseinheiten folgen SPEC-341 Nr. 8. Das Framework kennt die IAM-Module nicht (SPEC-061);
es braucht einen Vertrag in `blf-api`, über den jedes Modul seine Folgen in der Transaktion ausführt, die die Löschung
anwendet.

Keiner der bestehenden Verträge trägt das:

- `MutationParticipant.removing` läuft dort nach
  [ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 8 nicht; es gilt allein für einen
  teilnehmerpflichtigen Typ, nimmt einen `WriteContext` eines Commands und führt in eine Prüfung auf eigene Vorteile.
- `IdentityRemovalParticipant.removeIdentity` gilt allein für Identitäten; Rollen, Zielobjekte und Angebote fehlen.
- `MutationParticipant.apply` läuft nach dem Schreiben. Die Zuweisung muss über die Schranke enden, bevor das
  Framework die übrigen Relationen entfernt (g) (4)); sonst wäre `role_assignment` schon weg, ohne dass der Datensatz
  endet.
- `InitializationParticipant` hat Operationen je Mandant (`applyArchivedMarks`, `applyRestrictionLog`), keine je
  Eintrag; ein Teilnehmer, der das Löschprotokoll selbst liest, wirkte außerhalb der Transaktion der Löschung.

## Entscheidung

1. **Operation:** `MutationParticipant` erhält `replayDeletion(tx, tenantId, typeId, objectId, correlationId):
   RemovalEffect`. Das Framework ruft sie beim Anwenden einer Löschung aus dem Löschprotokoll bei jedem gebundenen
   Teilnehmer, für jeden Typ, in der Transaktion, die diese Löschung anwendet. Ein Teilnehmer ohne Folgen für den Typ
   liefert eine leere Wirkung.
2. **Wirkung:** Der Teilnehmer führt für das Objekt den Umfang nach SPEC-125 g) aus, soweit er seine Daten betrifft, und
   die Folgen nach g) (2), (3) und (5) samt SPEC-341 Nr. 8 und SPEC-412 Nr. 8: `open-iam-access` beendet Zuweisungen
   und Zugriffsdatensätze über die Zuweisungsschranke, `open-iam-governance` setzt offene Anfragen auf `FAILED` und
   entfernt Vertretungen, `open-iam-provisioning` entfernt die Freigaben und nennt die Konten samt `account_of`,
   `open-iam-identity` die Folgen an Organisationseinheiten und Zuordnungen. Ohne Berechtigung, `MutationGuard`,
   Validierung und Prüfung auf eigene Vorteile; ein Hindernis wie `ROLE_IN_USE` weist nichts ab. Wie bei `removing`
   schreibt der Teilnehmer seine eigenen Daten und deren Outbox-Ereignisse, nicht Objekte und Relationen, und kein
   Audit: Objekte und Relationen nennt er in `objects` und `relations` (mit `ownAudit` für einen Zugriff aus Anfrage),
   seine Ereignisse in `auditEvents`. `assignments`, `records`, `pending` und `identityMembership` füllt er nicht.
3. **Ablauf je Eintrag:** In der Transaktion des Mandanten nimmt das Framework die Sperren nach SPEC-386 Nr. 6
   (`MutationParticipant.lock`), ruft `replayDeletion` bei jedem Teilnehmer, vereinigt die Wirkungen nach
   [ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 5 samt Abbruch, entfernt die
   genannten Objekte und Relationen (je ein `ObjectChanged.v2` bzw. `RelationChanged.v2`, Audit ohne `ownAudit` wie
   dort Nr. 4), danach jede übrige Relation nach g) (4), dann das Objekt im Umfang nach g). Es schreibt das Audit mit
   den Ereignissen der Wirkungen und ruft `MutationParticipant.apply` mit der geschriebenen Änderung (g) (6)), dann
   Commit.
4. **Handelnde und Korrelation:** Jedes Audit-Ereignis der Transaktion trägt
   `actor { issuer = "system", principalId = "bootstrap" }` (g) (1)), auch die Ereignisse der Teilnehmer, deren Stelle
   sonst einen anderen Systemauslöser nennt (`governance-scheduler` nach SPEC-310 Nr. 6 d) und SPEC-314 Nr. 4, der
   Auslöser System nach SPEC-412 Nr. 7); diese Stellen nennen die Ausnahme. `correlationId` bildet das Framework je
   angewandtem Eintrag einmal und übergibt sie; jedes Ereignis der Transaktion trägt sie.
5. **Mandant:** `tenantId` ist der Mandant des Eintrags; die Transaktion gehört ihm. Ein Teilnehmer liest und schreibt
   allein darin; ein anderer Geltungsraum ist `ScopeViolation` (SPEC-441 Nr. 2 g)). Ein Objekt oder eine Relation der
   Wirkung außerhalb des Mandanten bricht nach ADR-0127 Nr. 5 ab.
6. **Fehler und Wiederholung:** Eine Ausnahme aus `replayDeletion`, ein Abbruch nach Nr. 3 und jeder Fehler der
   Transaktion rollen den Eintrag zurück und beenden die Initialisierung mit `InitializationFailed` (SPEC-428 Nr. 4);
   angewandte Einträge bleiben. Die nächste Initialisierung wendet den Eintrag erneut an; ein Eintrag, dessen Objekt
   nicht mehr vorhanden ist, bleibt ohne Wirkung (g)), sodass jede Folge genau einmal wirkt.
7. `removing` bleibt nach ADR-0127 Nr. 8 dem Command vorbehalten; `replayDeletion` ruft kein Command und keinen Guard.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — `MutationParticipant.replayDeletion` je Eintrag, Wirkung zurück, Objekte und Relationen schreibt das Framework (gewählt)** | eine Transaktion je Löschung wie beim Command; jeder Typ; ein Schreiber für das Objektmodell; dieselbe Vereinigung wie bei `removing` | eine Operation mehr am Vertrag; jeder Teilnehmer implementiert sie, auch leer |
| B — `removing` auch beim Anwenden, mit einem `WriteContext` des Systems | keine neue Operation | widerspricht ADR-0127 Nr. 8 und braucht eine Folge-ADR; allein teilnehmerpflichtige Typen; führt in die Prüfung auf eigene Vorteile, die g) (1) ausschließt |
| C — `IdentityRemovalParticipant.removeIdentity` beim Anwenden | Vertrag besteht, Wirkung der Module besteht | allein Identitäten; Rollen, Zielobjekte und Angebote bleiben ohne Weg; `open-iam-identity` müsste das Anwenden vermitteln |
| D — `MutationParticipant.apply` mit der Löschung als geschriebene Änderung | kein neuer Aufruf | läuft nach dem Schreiben: `role_assignment` wäre nach g) (4) entfernt, bevor die Zuweisung endet; jeder Teilnehmer müsste das Anwenden in jedem `apply` erkennen |
| E — `InitializationParticipant.applyDeletionLog(tenantId)`, jedes Modul liest das Protokoll selbst | Muster wie `applyArchivedMarks` | Folgen und Löschung in verschiedenen Transaktionen; ein Abbruch dazwischen lässt Datensätze zu einem gelöschten Objekt stehen; jedes Modul liest das Protokoll erneut |

## Konsequenzen

- Positiv: Jede Folge nach SPEC-125 g) gilt beim Anwenden wie beim Command, mit Audit, Outbox und Mandant, für jeden
  gelöschten Typ; ein Abbruch lässt keinen halben Stand.
- Negativ: `MutationParticipant` wächst um eine Operation; jeder Teilnehmer, auch `blf-decision`, implementiert sie,
  meist leer. `RemovalEffect` trägt beim Anwenden Felder, die leer bleiben.
- Die Sicht behält die Kante `MutationParticipant`; eine neue Kante entsteht nicht. ARC-002 nennt das Anwenden.
- Folgepflicht nach Annahme: die Stellen im `Schärft:`-Feld. Bis zur Annahme entsteht für das Anwenden in den
  IAM-Modulen kein Code.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fall im Use Case, Identität | Identität mit Zuweisung in `ACTIVE`, Zugriff aus Anfrage, offener Anfrage als Begünstigte, Vertretung und Konto mit Freigabe; Löschen, Stand der Datenhaltung zurück, Initialisierung: Zuweisung und Zugriff `LIFECYCLE`, Anfrage `FAILED`, Vertretung, Konto, `account_of` und Freigabe entfernt; jedes Ereignis mit `bootstrap` und derselben `correlationId`. Rot, wenn `replayDeletion` nicht gerufen wird oder nach dem Entfernen der Relationen | `make test` |
| Fall im Use Case, Rolle und Zielobjekt | Rolle mit Zuweisung und offener Anfrage, Zielobjekt mit Zugriffsdatensatz und offener Anfrage; Anwenden: `REVOKED` bzw. `TARGET_DELETED`, Anfragen `FAILED`, kein `ROLE_IN_USE`. Rot, wenn der Weg allein Identitäten trägt | `make test` |
| Fall im Use Case, Mandant und Abbruch | Einträge in den Mandanten A und B; ein Teilnehmer wirft beim Eintrag in A: `InitializationFailed`, der Eintrag in A zurückgerollt, nichts in B berührt; die nächste Initialisierung wendet ihn an, die Folge wirkt einmal | `make test` |
| Durchstich | E2E-025 mit Zuweisung, Anfrage und Konto der gelöschten Identität | `make e2e-embedded` |
| Architekturprüfung | `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |

## Re-Evaluierungs-Trigger

Das Anwenden des Löschprotokolls läuft außerhalb der Initialisierung, etwa im Betrieb, oder eine Folge nach SPEC-125 g)
verlangt eine Prüfung oder einen Handelnden außer `bootstrap`; oder ein Change Request ändert das Löschen nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed | slice-558 |
