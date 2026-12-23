# ADR-0129: Folgen der Löschung beim Anwenden des Löschprotokolls über den Modulteilnehmer

**Status:** Accepted, teils abgelöst durch
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
(Nr. 7 a)) und durch
[ADR-0158](0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md)
(Nr. 2 b), ein Satz)

**Datum:** 2026-12-19

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
[ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).

**Schärft:**
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) g) (1), (5) bis (9) und j),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 2 (Zeilen `DELETION` und
`OPERATION`) und Nr. 8,
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 c), Nr. 3 c) und Nr. 8,
`SPEC-338` Nr. 5, `SPEC-346` Nr. 7, `SPEC-349` Nr. 3 a), `SPEC-360` Nr. 10, `SPEC-386` Nr. 6,
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 2 h) und Nr. 6 i) (5),
[`SPEC-428`](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 a) und f), Nr. 5 und
Nr. 8,
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 1 c), Nr. 5 und
Nr. 6,
[`SPEC-310`](../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung) Nr. 6 d),
[`SPEC-314`](../../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz)
Nr. 4,
[`SPEC-311`](../../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen) Nr. 4 e),
[`SPEC-412`](../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren) Nr. 7 und Nr. 8,
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis) e1),
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung)
Nr. 1 e), Nr. 6 und Nr. 7,
[`SPEC-425`](../../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte) Nr. 4,
`SPEC-406`,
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
(SPEC-412 Nr. 8), die Datensätze der Identität in `open-iam-identity` nach SPEC-341 Nr. 7. Das Framework kennt die
IAM-Module nicht (SPEC-061); es braucht einen Vertrag in `blf-api`, über den jedes Modul seine Folgen in der
Transaktion ausführt, die die Löschung anwendet.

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

**Urheber.** Seit [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6 d) nehmen die
Zuweisungsschranke, `RelationStore` beim Entfernen und der Port der Ruheeinträge ein `CauseSet` als Pflichtangabe und
vereinigen es in Zuweisungslage bzw. Kantenmenge. Das Anwenden braucht also eine Urhebermenge. Der Eintrag des
Löschprotokolls führt `{ tenantId, objectId, deletedAt }` und keine Urheber (SPEC-125 f)); das Glossar des Lastenhefts
legt seinen Inhalt fest („Mandantenkennung, Kennung des Objekts bzw. des Mandanten und Zeitpunkt, keine
Personendaten“). Was das Anwenden entfernt oder beendet, hat jemand im Verlustfenster vor der Löschung entfernt oder
beendet, sonst hätte es die Löschung gehindert (`OBJECT_REFERENCED`, `ROLE_IN_USE`). Wer das war, steht weder im
wiederhergestellten Stand noch im Löschprotokoll. Die Bedrohung: Eine Person P entfernt im Verlustfenster die Beziehung
ihrer Identität X auf eine Gruppe G, G wird gelöscht, und ein Prozess, der die Kantenmenge von X liest, weist X eine
Rolle zu, die P sich nicht selbst verschaffen darf
([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)). Vor dem Restore weist die Prüfung das
ab, weil die Menge P führt. Nach dem Restore entfernt das Anwenden die Beziehung erneut, und die Menge entscheidet, ob
es wieder abgewiesen wird.

## Entscheidung

1. **Operation:** `MutationParticipant` erhält `replayDeletion(tx, tenantId, typeId, objectId, causes: CauseSet,
   correlationId): RemovalEffect`. Das Framework ruft sie beim Anwenden einer Löschung aus dem Löschprotokoll bei jedem
   gebundenen Teilnehmer, für jeden Typ, in der Transaktion, die diese Löschung anwendet. Ein Teilnehmer ohne Folgen
   für den Typ liefert eine leere Wirkung. `removeIdentity` ruft dabei niemand; `open-iam-identity` führt in
   `replayDeletion` allein seine eigenen Folgen aus, wie jedes andere Modul, sodass keine Folge auf zwei Wegen entsteht.
2. **Urheber:** `causes` ist `{ origins: [DELETION], actors: [], unknown }` (SPEC-402 Nr. 2 Zeile `DELETION`, Nr. 8):
   Die Urheber der Folgen lassen sich nicht bestimmen, also sind sie fail-closed `unknown`
   ([ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6). Das Framework bildet die
   Menge einmal je Eintrag und gibt sie an jeden Schreibweg der Transaktion: an `replayDeletion`, das sie an Schranke
   und Ruheeinträge weitergibt, an das Entfernen von Relationen und Objekt, an Outbox und Aufträge. Die Zeile
   `OPERATION` nennt die Wiederanwendung des Löschprotokolls nicht mehr. Je angewandtem Eintrag entsteht genau ein
   Audit-Ereignis `CAUSES_UNKNOWN` mit dem gelöschten Objekt, und `blf.causes.unknown` zählt einmal (SPEC-402 Nr. 8,
   SPEC-406).
   - a) **Ausführbar:** Jede Folge entzieht oder beendet; keine prüft die Menge. Die Schranke beendet ohne
     Berechtigung und ohne die Prüfungen b), d) und g) (SPEC-309 Nr. 5) und vereinigt `unknown` in die Zuweisungslage
     (Nr. 3 k)); `RelationStore.delete` und der Port der Ruheeinträge vereinigen es in die Kantenmenge; ein
     `CauseSet` mit leeren `actors` und `unknown` ist bildbar (SPEC-402 Nr. 5), `CAUSES_MISSING` entsteht nicht. Die
     Einschränkung einer Instanz mit `unknown` (SPEC-402 Nr. 8) trifft das Anwenden nicht, es ist keine Instanz.
     Neuberechnung, Provisionierungsaufträge und Prozesse laufen erst nach `READY` (SPEC-428 Nr. 3 h)); ihre Behandlung
     von `unknown` kann die Initialisierung nicht scheitern lassen.
   - b) **Folge an gelesenen Ständen:** `unknown` bleibt dauerhaft (SPEC-402 Nr. 7 b) und k)) an jedem Stand eines
     verbleibenden Objekts, den das Anwenden schreibt: an der Kantenmenge der Art jeder entfernten Relation an ihrer
     verbleibenden Quelle (g) (4), auch `role_assignment` jeder Identität, deren Rolle gelöscht wird, die Zugriffsart
     jeder Identität mit Zugriff auf ein gelöschtes Zielobjekt, `identity_unit` und `org_unit_parent` nach SPEC-341
     Nr. 8) und an jeder Kantenmenge, deren Ruheeintrag entfällt. Die Zuweisungslagen der beendeten Zuweisungen gehören
     zur gelöschten Identität bzw. zur gelöschten Rolle, die niemand mehr zuweist. Eine Prozessinstanz, die einen
     solchen Stand liest, führt danach allein entziehende Befehle aus; jeder andere Befehl endet `FAILED` mit
     `CAUSES_MISSING` (SPEC-402 Nr. 8). Ein berechneter Wert, dessen Neuberechnung das Anwenden auslöst, wird einmal
     unbestimmt. Der Weg zu einer Rolle für diese Identitäten bleibt die Zugriffsanfrage, die andere genehmigen. An
     Objekten, die bei der Einrichtung der Urhebermengen bestanden, tragen diese Stände `unknown` schon (SPEC-402
     Nr. 7 h)).
     Den Ausweg aus dem dauerhaften `unknown` legt
     [ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) fest: Zwei Personen bestätigen die Stände
     eines Objekts. Bis zu ihrer Annahme gilt b) ohne Ausweg.
3. **Wirkung:** Der Teilnehmer führt für das Objekt den Umfang nach SPEC-125 g) aus, soweit er seine Daten betrifft:
   - `open-iam-access` beendet Zuweisungen und Zugriffsdatensätze über die Zuweisungsschranke. Die Schranke schreibt
     die Relation nicht: `role_assignment` einer beendeten `ACTIVE`-Zuweisung und die Beziehung eines beendeten Zugriffs
     nennt der Teilnehmer in `relations` mit `ownAudit`, weil SPEC-309 Nr. 3 bzw. SPEC-424 Nr. 7 für ihr Entfernen
     `ROLE_ASSIGNMENT_CHANGE` bzw. `ACCESS_GRANT_CHANGE` festlegen (SPEC-440 Nr. 2 h)). Je beendeter Zuweisung entsteht
     so genau ein `ROLE_ASSIGNMENT_CHANGE` und kein `RELATION_DELETE`, je Zugriff genau ein `ACCESS_GRANT_CHANGE`; je
     entfernter Relation genau ein `RelationChanged.v2`; `RoleAssignmentChanged.v1` bzw. `AccessGrantChanged.v1`
     schreibt der Teilnehmer in die Outbox.
   - `open-iam-governance` setzt jede offene Anfrage, die das Objekt als Begünstigten, Rolle, Angebot oder Zielobjekt
     nennt, auf `FAILED` und entfernt die Vertretungen einer gelöschten Identität (SPEC-412 Nr. 8).
   - `open-iam-provisioning` entfernt die Freigaben und nennt die Konten samt `account_of` in `objects` und
     `relations`, ohne die Bedingungen nach SPEC-125 i) (g) (5)), und verwirft offene Aufträge (SPEC-125 e)).
   - `open-iam-identity` entfernt die Datensätze der Identität nach SPEC-341 Nr. 7 und beendet die Zuordnungen der
     Principals nach SPEC-346 Nr. 7; die Relationen der Organisationseinheiten entfernt das Framework nach g) (4)
     (SPEC-341 Nr. 8).

   Ohne Berechtigung, `MutationGuard`, Validierung und Prüfung auf eigene Vorteile; ein Hindernis wie `ROLE_IN_USE`
   weist nichts ab. Wie bei `removing` schreibt der Teilnehmer seine eigenen Daten und deren Outbox-Ereignisse, nicht
   Objekte und Relationen, und kein Audit: Objekte und Relationen nennt er in `objects` und `relations`, seine
   Ereignisse in `auditEvents`. `assignments`, `records`, `pending` und `identityMembership` füllt er nicht; keine
   Prüfung liest sie.
4. **Ablauf je Eintrag:** In der Transaktion des Mandanten nimmt das Framework die Sperren nach SPEC-386 Nr. 6
   (`MutationParticipant.lock`) und das Objekt exklusiv wie beim Löschen über den Objektport. **Danach** liest es in
   derselben Transaktion, ob das Objekt besteht; fehlt es, endet die Transaktion ohne Aufruf, Schreiben und Ereignis.
   Sonst prüft es die Bindung nach Nr. 7, ruft `replayDeletion` bei jedem Teilnehmer, vereinigt die Wirkungen nach
   [ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 5 samt Abbruch, entfernt die
   genannten Objekte und Relationen (je ein `ObjectChanged.v2` bzw. `RelationChanged.v2`, Audit ohne `ownAudit` wie
   dort Nr. 4), danach jede übrige Relation nach g) (4), dann das Objekt im Umfang nach g). Es schreibt das Audit mit
   den Ereignissen der Wirkungen und `CAUSES_UNKNOWN` und ruft `MutationParticipant.apply` mit der geschriebenen
   Änderung (g) (6)), dann Commit. Endet der Commit mit einem Konflikt (`TransactionFailed` `CONFLICT`, etwa am
   Compare-and-Set der `assignmentRevision` nach SPEC-309 Nr. 3 a)), wiederholt das Framework die Transaktion des
   Eintrags von vorn; die Prüfung des Bestehens sieht dann das Ergebnis des anderen.
5. **Handelnde und Korrelation:** Jedes Audit-Ereignis der Transaktion trägt
   `actor { issuer = "system", principalId = "bootstrap" }` (g) (1)), gleich welchen Handelnden oder Systemauslöser
   die Stelle des Ereignisses sonst nennt. Die Regel steht an g) (1). Jede Stelle, die für ein Ereignis aus dem Umfang
   nach g) und h) einen anderen `actor` festlegt, nennt das Anwenden als Ausnahme:
   - `ROLE_ASSIGNMENT_CHANGE`, `ACCESS_GRANT_CHANGE`, `DEPUTYSHIP_CHANGE` und `PROVISIONING_DECISION` (`DISCARDED`,
     `SOURCE_OBJECT_DELETED`): SPEC-440 Nr. 6 i) (5);
   - `ACCESS_REQUEST_CHANGE` (`FAILED`): SPEC-310 Nr. 6 a) und d) (Auslöser System), SPEC-314 Nr. 4
     (`governance-scheduler`);
   - `SOD_EXCEPTION_CHANGE`: SPEC-311 Nr. 4 e); `DEPUTYSHIP_CHANGE` zudem SPEC-412 Nr. 7 (`lifecycle-scheduler`);
   - `PROVISIONING_DECISION`: SPEC-123 e1) (`provisioning-worker`);
   - `ORGANISATION_CHANGE` (entfernte Zugehörigkeit und Vorgesetzte) und `RESPONSIBLE_LOST`: SPEC-341 Nr. 3 c) und
     SPEC-338 Nr. 5 (handelnder Principal bzw. Akteur des verursachenden Übergangs);
   - `PRINCIPAL_LINK_CHANGE` `DETACHED` und `LAPSED`: SPEC-349 Nr. 3 a) (`LAPSED` mit `principal-link-scheduler`),
     SPEC-346 Nr. 5 g) und Nr. 7;
   - `SOURCE_RUN_CHANGE` (`EXPIRED` mit `DATA_DELETED`): SPEC-360 Nr. 10 legt keinen `actor` fest; es gilt die Regel.

   Die Liste ist das Ergebnis einer Suche über die ganze Spezifikation nach `principalId = "`, „Auslöser System“ und
   „weder `issuer`“ an den Stellen des Umfangs. Zu `PRINCIPAL_LINK_CHANGE`: „weder `issuer` noch `principalId`“ meint
   die Felder von `principalLink`, nicht `actor`; beide entfallen auch beim Anwenden. Ereignisse aus Stellen ohne eigene
   Festlegung tragen `bootstrap` nach der Regel. `correlationId` bildet das Framework je angewandtem Eintrag einmal und
   übergibt sie; jedes Ereignis der Transaktion trägt sie.
6. **Mandant:** `tenantId` ist der Mandant des Eintrags; die Transaktion gehört ihm. Ein Teilnehmer liest und schreibt
   allein darin, nach Mandant und Kennung; ein anderer Geltungsraum ist `ScopeViolation` (SPEC-441 Nr. 2 g)). Ein
   Objekt oder eine Relation der Wirkung außerhalb des Mandanten bricht nach ADR-0127 Nr. 5 ab.
7. **Bindung:** Das Anwenden setzt voraus, dass jedes Modul gebunden ist, das Folgen trägt; sonst endet die
   Initialisierung fail-closed, ohne zu schreiben. Ist im Mandanten mindestens ein Eintrag anzuwenden, prüft das
   Framework vor dem ersten:
   - a) Führt die Datenhaltung des Mandanten ein Objekt vom Typ `role` oder `access_offer`, ist `MutationParticipant`
     von `open-iam-access` und von `open-iam-governance` Pflicht: Zuweisungen, Zugriffsdatensätze und offene Anfragen
     gibt es allein zu Rollen und Angeboten. Führt sie eines vom Typ `account`, ist der von `open-iam-provisioning`
     Pflicht. Führt sie eines vom Typ `identity`, sind der von `open-iam-identity` und der von `open-iam-governance`
     Pflicht: Vertretungen (SPEC-412 Nr. 8) legen Vorgesetzte auch ohne Rolle und Angebot fest. Fehlt einer, ist das
     `InitializationFailed` `PORT_NOT_CONFIGURED` mit dem Namen des Vertrags und `tenantId`.
   - b) Je Eintrag, nach der Prüfung des Bestehens und vor `replayDeletion`: Ist der Typ des Objekts oder die Art einer
     Relation mit ihm als Quelle oder Ziel in der Komposition nicht registriert, ist das ebenso `PORT_NOT_CONFIGURED`,
     `parameter` die Kennung des Typs bzw. der Art.

   Ein Prozess, der nach SPEC-428 Nr. 8 weniger Module bindet, wendet so keinen Eintrag an, dessen Folgen ein
   ungebundenes Modul trägt. Er wird erst `READY`, wenn ein Prozess mit diesen Modulen die Einträge angewandt hat; ist
   keiner anzuwenden, gilt SPEC-428 Nr. 8 unverändert. Die Pflichten nach SPEC-341 Nr. 1 und SPEC-424 Nr. 1 e) bleiben.
8. **Fehler und Wiederholung:** Eine Ausnahme aus `replayDeletion`, ein Abbruch nach Nr. 4 und jeder Fehler der
   Transaktion rollen den Eintrag zurück und beenden die Initialisierung mit `InitializationFailed` (SPEC-428 Nr. 4);
   angewandte Einträge bleiben. Die nächste Initialisierung wendet den Eintrag erneut an. Nach Nr. 4 wirkt jede Folge
   genau einmal, auch wenn mehrere Instanzen gleichzeitig initialisieren (SPEC-428 Nr. 5): Die zweite wartet an der
   Sperre des Objekts und findet es danach nicht mehr.
9. `removing` bleibt nach ADR-0127 Nr. 8 dem Command vorbehalten; `replayDeletion` ruft kein Command und keinen Guard.

**Lesart „Konten sind Aufzeichnungen der Identität“** zu
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): Der Absatz „Löschung nach
Restore“ sagt „Andere Objekte löscht das nicht“. SPEC-125 g) (5) lässt beim Anwenden die Objekte `account` der
gelöschten Identität entfallen, ohne die Bedingungen nach i). Lesart ist, dass diese Konten keine „anderen Objekte“
sind: Derselbe Abschnitt nennt sie „die Aufzeichnungen dieser Konten“, die „das Löschen … mit der Identität“ entfernt;
sie bestehen allein als Aufzeichnung über die Identität. Die Gegenlesart ließe die Konten ohne Identität und ohne
`account_of` stehen. Der Operator hat die Lesart am 2026-12-19 bestätigt; sie wird Spec-Satz an SPEC-125 g) (5)
mit der Markierung „Lesart der Spezifikation“.

## Verglichene Alternativen

**Vertrag:**

| Option | Pro | Contra |
|---|---|---|
| **A — `MutationParticipant.replayDeletion` je Eintrag, Wirkung zurück, Objekte und Relationen schreibt das Framework (gewählt)** | eine Transaktion je Löschung wie beim Command; jeder Typ; ein Schreiber für das Objektmodell; dieselbe Vereinigung wie bei `removing` | eine Operation mehr am Vertrag; jeder Teilnehmer implementiert sie, auch leer |
| B — `removing` auch beim Anwenden, mit einem `WriteContext` des Systems | keine neue Operation | widerspricht ADR-0127 Nr. 8 und braucht eine Folge-ADR; allein teilnehmerpflichtige Typen; führt in die Prüfung auf eigene Vorteile, die g) (1) ausschließt |
| C — `IdentityRemovalParticipant.removeIdentity` beim Anwenden | Vertrag besteht, Wirkung der Module besteht | allein Identitäten; Rollen, Zielobjekte und Angebote bleiben ohne Weg; `open-iam-identity` müsste das Anwenden vermitteln |
| D — `MutationParticipant.apply` mit der Löschung als geschriebene Änderung | kein neuer Aufruf | läuft nach dem Schreiben: `role_assignment` wäre nach g) (4) entfernt, bevor die Zuweisung endet; jeder Teilnehmer müsste das Anwenden in jedem `apply` erkennen |
| E — `InitializationParticipant.applyDeletionLog(tenantId)`, jedes Modul liest das Protokoll selbst | Muster wie `applyArchivedMarks` | Folgen und Löschung in verschiedenen Transaktionen; ein Abbruch dazwischen lässt Datensätze zu einem gelöschten Objekt stehen; jedes Modul liest das Protokoll erneut |

**Urheber** (Nr. 2):

| Weg | Pro | Contra |
|---|---|---|
| **U1 — `unknown` (gewählt)** | fail-closed nach [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6; jede Folge bleibt ausführbar (Nr. 2 a)); kein Change Request; dieselbe Behandlung wie die Ausnehmungen aus der Ablage (SPEC-364 Nr. 7) | Stände verbleibender Objekte tragen `unknown` dauerhaft (Nr. 2 b)); ein `CAUSES_UNKNOWN` und ein Alarm je angewandtem Eintrag |
| U2 — Urheber im Eintrag des Löschprotokolls: die Löschung schreibt ihr `CauseSet` (`DELETION` mit den Handelnden) in den Eintrag, `replayDeletion` übergibt es; ein Eintrag ohne Menge ergibt `unknown` | Die Transaktion der Löschung schreibt den Eintrag (SPEC-125 f)) und kennt ihre `causes`; weniger `unknown`, wo die löschende Person zugleich die Hindernisse entfernt hat | ändert den Inhalt, den das Glossar des Lastenhefts festlegt („keine Personendaten“), also Change Request; die Ablage ist nur anhängend, die Kennungen der Löschenden blieben dort bis zur Löschung des Mandanten, während die Urheber versandter Ereignisse nach einer Frist entfallen ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)); trotzdem nicht fail-closed: Die entfernten Beziehungen und beendeten Zuweisungen kann im Verlustfenster auch eine andere Person als die löschende entfernt bzw. beendet haben, und deren Urheber führt auch der Eintrag nicht |
| U3 — eigener Ursprung ohne Person (`OPERATION` mit leeren `actors`, wie SPEC-402 Nr. 2 heute für den Restore) | kein `unknown`, keine Einschränkung von Prozessen | fail-open: Im Beispiel des Kontexts fehlt P in der Kantenmenge von X, der Prozess weist X die Rolle zu, und P gewinnt sie durch die eigene Entfernung, entgegen [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) |
| U4 — Urheber aus dem, was den Restore überlebt (Audit, Outbox, Broker, Ablage, Telemetrie) | kein Change Request am Löschprotokoll | nichts davon führt die Urheber des Verlustfensters: Audit-Kette und Outbox liegen in der verlorenen Datenhaltung (SPEC-222 Nr. 5 hält nur Lücke und letzte bekannte Folgenummer), Nachrichten am Broker tragen keine Personen ([LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)), und Urheber aus Nachrichten zu übernehmen verbietet SPEC-402 Nr. 3 a); die Ablage führt keine Personen, die Telemetrie keine Principals. Das Ergebnis wäre wieder `unknown` |

Der Ausweg aus dem dauerhaften `unknown` ist keine Alternative zu U1, sondern folgt ihm: die Bestätigung durch zwei
Personen nach [ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), vom Operator gewählt; sie
verlangt einen Change Request und gilt für jeden Stand mit `unknown`, nicht allein für das Löschprotokoll.

## Konsequenzen

- Positiv: Jede Folge nach SPEC-125 g) gilt beim Anwenden wie beim Command, mit Audit, Outbox, Urhebern und Mandant,
  für jeden gelöschten Typ; ein Abbruch lässt keinen halben Stand, und keine Folge entsteht zweimal.
- Negativ: `MutationParticipant` wächst um eine Operation; jeder Teilnehmer, auch `blf-decision`, implementiert sie,
  meist leer. `RemovalEffect` trägt beim Anwenden Felder, die leer bleiben. Nach einem Restore, dessen Verlustfenster
  Löschungen enthält, tragen die Stände nach Nr. 2 b) `unknown`, und Prozesse entziehen an ihnen nur noch; das ist der
  Preis dafür, dass die Urheber des Verlustfensters verloren sind, und gilt für Objekte der Einrichtung schon heute.
  Er wächst mit der Zahl der Betroffenen: Wird im Verlustfenster eine Rolle mit vielen Inhabern gelöscht, trägt die
  Kantenmenge `role_assignment` jeder dieser Identitäten `unknown`, und jeder Prozess, der sie liest, entzieht an ihnen
  nur noch. Bereinigt werden sie nach Annahme von
  [ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) objektweise durch zwei Personen, bis dahin
  nicht.
  Ein Prozess mit weniger Modulen wird nach einem solchen Restore erst `READY`, wenn einer mit allen Modulen die
  Einträge angewandt hat (Nr. 7).
- Grenze: Freigaben zum Löschen eines Paars ohne `account` (SPEC-125 i) (2) und (3)) entfallen in einem Prozess ohne
  `open-iam-provisioning` nicht, wenn der Mandant kein Objekt vom Typ `account` führt (Nr. 7 a)). Akzeptiert: Sie nennen
  allein Kennungen einer gelöschten Identität, die nicht wieder vergeben wird, und geben kein Recht.
- Die Sicht behält die Kante `MutationParticipant`; eine neue Kante entsteht nicht. ARC-002 nennt das Anwenden.
- Folgepflicht nach Annahme: die Stellen im `Schärft:`-Feld. Bis zur Annahme entsteht für das Anwenden in den
  IAM-Modulen kein Code.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Fall im Use Case, Identität | Identität mit Zuweisung in `ACTIVE`, Zugriff aus Anfrage, offener Anfrage als Begünstigte, Vertretung, Ausnahme der Funktionstrennung, offenem Provisionierungsauftrag und Konto mit Freigabe; X mit Beziehung auf eine gelöschte Gruppe; Löschen, Stand der Datenhaltung zurück, Initialisierung: Zuweisung und Zugriff `LIFECYCLE`, Anfrage `FAILED`, Ausnahme beendet, Auftrag `DISCARDED`, Vertretung, Konto, `account_of` und Freigabe entfernt; jedes Ereignis mit `bootstrap` und derselben `correlationId`; genau ein `ROLE_ASSIGNMENT_CHANGE` und genau ein `RelationChanged.v2` zur `role_assignment`, kein `RELATION_DELETE` dazu; genau ein `CAUSES_UNKNOWN`; die Kantenmenge von X und die Zuweisungslage tragen `unknown`. Rot, wenn `replayDeletion` nicht gerufen wird oder nach dem Entfernen der Relationen, wenn ein Ereignis `governance-scheduler`, `lifecycle-scheduler` oder `provisioning-worker` trägt, wenn das Entfernen ohne Vereinigung schreibt oder `OPERATION` ohne `unknown` setzt, wenn `open-iam-identity` `removeIdentity` ruft (Abbruch nach ADR-0127 Nr. 5) | `make test` |
| Fall im Use Case, je gelöschter Typ | Rolle mit Zuweisung und offener Anfrage; Zielobjekt mit Zugriffsdatensatz und offener Anfrage; Angebot mit offener Anfrage; Organisationseinheit mit Mitglied und Untereinheit. Anwenden: `REVOKED` bzw. `TARGET_DELETED`, jede Anfrage `FAILED`, kein `ROLE_IN_USE`, Mitglied ohne `identity_unit`, Untereinheit Wurzel. Rot, wenn der Weg allein Identitäten trägt oder `open-iam-governance` Anfragen allein nach Begünstigtem, Rolle und Zielobjekt sucht | `make test` |
| Fall im Use Case, Handelnde | Identität mit zugeordnetem Principal und offener Anforderung, als Verantwortliche einer Dienstidentität und als Mitglied einer Einheit, in einem angehaltenen Lauf; Anwenden: `PRINCIPAL_LINK_CHANGE` `DETACHED` und `LAPSED`, `RESPONSIBLE_LOST`, `ORGANISATION_CHANGE` und `SOURCE_RUN_CHANGE` `EXPIRED` mit `DATA_DELETED`, jedes mit `bootstrap`. Rot, wenn eines `principal-link-scheduler`, den Akteur eines früheren Übergangs oder einen Principal trägt |
| Fall im Use Case, vorgemerkter Zugriff | Zielobjekt mit einem Zugriff in `SCHEDULED` einer Identität; Anwenden der Löschung des Zielobjekts: der Zugriff endet mit `TARGET_DELETED`, genau ein `ACCESS_GRANT_CHANGE` mit `bootstrap`, kein `RelationChanged.v2`, weil keine Relation besteht; die Kantenmenge der Art an der Identität trägt `unknown`. Rot, wenn der vorgemerkte Zugriff bleibt oder ohne `unknown` endet |
| Fall im Use Case, Mandant | Identität mit derselben `objectId` in A und B, je mit Zuweisung in `ACTIVE`; Eintrag allein in A; das Anwenden gelingt: in A beendet, in B Identität, Zuweisung, Relationen und Audit unverändert. Rot, wenn ein Teilnehmer allein nach `objectId` liest oder schreibt | `make test` |
| Fall im Use Case, Abbruch und Nebenläufigkeit | Ein Teilnehmer wirft beim Eintrag: `InitializationFailed`, nichts geschrieben; die nächste Initialisierung wendet ihn einmal an. Zwei Initialisierungen auf derselben Datenhaltung warten am Eintrag aufeinander: genau ein Satz Ereignisse, beide `READY`. Rot, wenn das Bestehen vor der Sperre geprüft wird | `make test` |
| Initialisierungsfall, Bindung | Mandant mit einer Rolle und einem anzuwendenden Eintrag einer Identität mit Zuweisung, Komposition ohne `MutationParticipant` von `open-iam-access` bzw. `open-iam-governance`: `InitializationFailed` `PORT_NOT_CONFIGURED` ohne Schreiben, die Zuweisung bleibt bis zum Anwenden durch einen vollständigen Prozess; dieselbe Komposition ohne anzuwendenden Eintrag wird `READY`; Eintrag eines Objekts mit Relation einer nicht registrierten Art: `PORT_NOT_CONFIGURED` mit der Art. Rot, wenn eine der Prüfungen fehlt | `make test` |
| Durchstich | E2E-025 mit Zuweisung, Anfrage und Konto der gelöschten Identität | `make e2e-embedded` |
| Architekturprüfung | `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |

## Re-Evaluierungs-Trigger

Das Anwenden des Löschprotokolls läuft außerhalb der Initialisierung, etwa im Betrieb; eine Folge nach SPEC-125 g)
verlangt eine Prüfung oder einen Handelnden außer `bootstrap`; ein Change Request ändert das Löschen nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) oder den Inhalt des Löschprotokolls,
sodass es Urheber führt; oder eine neue Leseform von Ständen nach
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 1 kommt hinzu; oder
[ADR-0131](0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) wird angenommen oder verworfen.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-19 | Proposed | slice-558 |
| 2026-12-19 | Accepted, U1 (`unknown`) ohne Change Request; Lesart zu Konten bestätigt | Operator |
| 2026-12-19 | Teilweise abgelöst durch ADR-0132 (Nr. 7 a): Bindung nach den Modulen der Datenhaltung statt nach Objekttypen); die übrige Entscheidung gilt | [ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) |
| 2026-12-19 | Referenz-Nachzug `Schärft:`: `SPEC-125` g) (7) bis (9) ergänzt; `SPEC-125` g) (2) bis (4), `SPEC-402` Nr. 7, `SPEC-341` Nr. 1 und Nr. 7, `SPEC-346` Nr. 5 g), `SPEC-309` Nr. 3 und `SPEC-310` Nr. 6 a) gestrichen, die der Diff für diese Entscheidung nicht bewegt; Entscheidung unverändert | slice-558 |
| 2026-12-22 | Teilweise abgelöst durch ADR-0158 (Nr. 2 b): der Satz zum einmal unbestimmten berechneten Wert); die übrige Entscheidung gilt | [ADR-0158](0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) |
