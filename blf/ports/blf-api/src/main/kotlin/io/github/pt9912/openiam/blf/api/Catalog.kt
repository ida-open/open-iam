package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Typen der Attribute und Ausdrücke; ein Wert des Typs `UUID` steht als [TypedValue.Text] in Kleinschreibung. */
enum class AttributeType { TEXT, BOOLEAN, INTEGER, UUID }

/**
 * Attribut eines Snapshots; ein berechnetes (`@Calculated`, SPEC-253 Nr. 3) setzt allein ein Regelpaket und ist
 * nullbar.
 */
data class AttributeDeclaration(
    val attributeId: String,
    val type: AttributeType,
    val required: Boolean,
    val calculated: Boolean = false,
) {
    init {
        require(!(calculated && required)) { "ein berechnetes Attribut ist nullbar (SPEC-253 Nr. 3)" }
    }
}

/** Stand eines Regelpakets im Katalog (SPEC-027, SPEC-041 g) (1)). */
data class RuleStand(val packageId: String, val version: String, val digest: String, val sequence: Long)

/** Relationsdeklaration mit dem Typ, der sie veröffentlicht. */
data class RegisteredRelation(
    val sourceTypeId: String,
    val definition: RelationDefinition,
    val removedWithTarget: Boolean = false,
)

/** Vollständige Löschsicht eines registrierten Typs einschließlich eingehender Relationsdeklarationen. */
data class DeletionDeclarations(
    val participantRequired: Boolean,
    val incomingRelations: List<RegisteredRelation>,
)

/** Kennzeichnungen neben dem Snapshot nach SPEC-253 Nr. 12 d). */
data class RelationPortAccess(
    val managed: Boolean = false,
    val removedWithTarget: Boolean = false,
    val readableViaObjectPorts: Boolean = true,
)

/**
 * Sicht auf den Katalog (SPEC-440 Nr. 6, SPEC-457 Nr. 1; Umsetzung `blf-catalog`): Snapshots der Typen, die aktiven
 * Stände eines Mandanten und die kanonische Form eines entgegengenommenen Stands. Ohne Regelpakete sind beide Listen
 * leer.
 */
fun interface CatalogView {
    fun snapshot(typeId: String): SchemaSnapshot?

    /** Deklarationssicht für die Objektports (SPEC-440 Nr. 6). */
    fun relation(relationTypeId: String): RegisteredRelation? = null

    /** Vollständige Löschsicht oder `null`, wenn der Typ oder die Löschsicht nicht gebunden ist (SPEC-440 Nr. 6). */
    fun deletionDeclarations(typeId: String): DeletionDeclarations? = null

    /** Verifizierter aktiver Modellstand im Lesestand. Eine fehlgeschlagene Prüfung trägt die genaue Referenz. */
    fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? = null

    /** Aktive Stände des Mandanten, aufsteigend nach `packageId`; in der Transaktion des Aufrufers. */
    fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> = emptyList()

    /** Kanonische Form (SPEC-463 Nr. 3) des entgegengenommenen Stands `packageId`/`version`, sonst `null`. */
    fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? = null

    /** Aktivierte Sequenz des exakten regulären Stands; allein Metadaten zur Abbruchentscheidung (SPEC-440 Nr. 6 g)). */
    fun activatedSequence(tx: Transaction, tenantId: TenantId, packageId: String, version: String, digest: String): Long? = null

}

/** Inhalt eines Stands, wie der Katalog ihn gespeichert hat; der Leser prüft den Digest. */
data class RuleStandContent(val stand: RuleStand, val canonical: String)

/** Integritätsabweisung beim Laden eines bestimmten Modellstands (SPEC-041 i)). */
class RejectedModelLoad(val stand: RejectedStand, code: ErrorCode) : BlfException(code)

/** Eine Objektänderung, wie die Object-Komponente sie schreibt. */
data class ObjectChange(val before: ObjectInstance?, val after: ObjectInstance)

/** Sperrt zu Beginn und schreibt vor dem Commit mit (SPEC-341 Nr. 1 c)). Abweisungen treffen die Wächter. */
fun interface MutationParticipant {
    fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) = Unit

    /** Sperrt modulabhängige Zähler zu den aufgelösten Endpunkten vor deren Objektzeilen. */
    fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) = Unit

    /** Anlage und Änderung eines Objekts. */
    fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>)

    /** Ausgeführtes Delta einschließlich Löschung und Relationsänderung mit den Urhebern der Schreibtransaktion. */
    fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
        val writes = change.objects.mapNotNull { item -> item.after?.let { ObjectChange(item.before, it) } }
        if (writes.isNotEmpty()) apply(tx, tenantId, writes)
    }

    /** Fachfolgen eines archivierten Löschprotokolleintrags im transaktionsgebundenen Initialisierungsverfahren. */
    fun replayDeletion(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, causes: CauseSet, correlationId: String,
    ): RemovalEffect = RemovalEffect()

    /** Ersetzt den generischen Audit-Entwurf für den eigenen verwalteten Typ im Abweisungs-Commit. */
    fun rejected(tx: Transaction, tenantId: TenantId, event: AuditEventDraft): AuditEventDraft = event
}
