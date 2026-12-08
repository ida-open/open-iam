package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Werte der Ports. Objektattribute folgen den Typen eines Snapshots, [RecordValue] ergänzt Persistenzwertarten. */
sealed interface TypedValue {
    data class Text(val value: String) : TypedValue

    data class Bool(val value: Boolean) : TypedValue

    data class Integer(val value: Long) : TypedValue
}

/**
 * Stand eines Objekts in genau einer Version (SPEC-001, SPEC-440 Nr. 2 a)): [tenantId] ist der Mandant des Objekts,
 * [schemaVersion] die Version des Snapshots seines Typs.
 */
data class ObjectInstance(
    val tenantId: TenantId,
    val id: UUID,
    val typeId: String,
    val schemaVersion: String,
    val version: Long,
    val properties: Map<String, TypedValue>,
)

/**
 * Anlage eines Objekts (SPEC-440 Nr. 1): [relations] legt die Relationen mit dem Objekt als Quelle in derselben
 * Transaktion an; ohne [schemaVersion] gilt die des Snapshots der Installation (Nr. 2 g)).
 */
data class ObjectCreation(
    val commandId: String,
    val typeId: String,
    val properties: Map<String, TypedValue>,
    val schemaVersion: String? = null,
    val relations: List<RelationAddition> = emptyList(),
)

/** Zu entfernende Relation einer [ObjectUpdate] mit der Version, die der Aufrufer erwartet (SPEC-440 Nr. 1). */
data class RelationToRemove(val relationTypeId: String, val relationId: UUID, val expectedVersion: Long)

/**
 * Änderung eines Objekts: ein nicht genanntes Attribut bleibt, `null` entfernt den Wert (SPEC-440 Nr. 2 c)).
 * [addRelations] und [removeRelations] wirken mit den Werten in derselben Transaktion.
 */
data class ObjectUpdate(
    val commandId: String,
    val typeId: String,
    val objectId: UUID,
    val expectedVersion: Long,
    val properties: Map<String, TypedValue?>,
    val schemaVersion: String? = null,
    val addRelations: List<RelationAddition> = emptyList(),
    val removeRelations: List<RelationToRemove> = emptyList(),
)

/** Löschen eines Objekts (SPEC-440 Nr. 1, SPEC-125 b)). */
data class ObjectDeletion(val commandId: String, val typeId: String, val objectId: UUID, val expectedVersion: Long)

/** Anlage einer Relation zwischen Quelle und Ziel (SPEC-440 Nr. 1). */
data class RelationCreation(val commandId: String, val relationTypeId: String, val sourceId: UUID, val targetId: UUID)

/** Entfernen einer Relation mit der Version, die der Aufrufer erwartet (SPEC-440 Nr. 1). */
data class RelationDeletion(
    val commandId: String,
    val relationTypeId: String,
    val relationId: UUID,
    val expectedVersion: Long,
)

/** Eine Relation im Ergebnis einer Objektänderung (SPEC-440 Nr. 1). */
data class WrittenRelation(val relationTypeId: String, val relationId: UUID, val targetId: UUID)

/**
 * Ergebnis einer Änderung an einem Objekt (SPEC-440 Nr. 1): [relations] nennt die angelegten und die bestehenden
 * Relationen, die die Änderung nannte (Nr. 2 e)); [decisions] nennt Entscheidungen mit `decisionId` (Nr. 2 h)).
 */
data class ObjectWriteResult(
    val objectId: UUID,
    val version: Long,
    val schemaVersion: String,
    val relations: List<WrittenRelation>,
    val decisions: List<DecisionRef>,
)

/** Ergebnis einer Änderung an einer Relation (SPEC-440 Nr. 1). */
data class RelationWriteResult(val relationId: UUID, val version: Long)

/** Auswahl der Relationen eines Typs: genau eines von [sourceId] und [targetId] (SPEC-440 Nr. 4 c)). */
data class RelationQuery(
    val relationTypeId: String,
    val sourceId: UUID? = null,
    val targetId: UUID? = null,
    val cursor: String? = null,
    val limit: Int? = null,
)

/** Seite von Relationen; [nextCursor] steht allein, wenn eine weitere lesbare folgt (SPEC-440 Nr. 4 c)). */
data class RelationPage(val items: List<RelationInstance>, val nextCursor: String? = null)

/** Driving Port der Objekt- und Relationsänderungen (SPEC-440 Nr. 1); Umsetzung in `blf-engine`. */
interface ObjectCommandPort {
    fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult

    fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult

    /** Entfernt das Objekt und seine ausgehenden Relationen; im Ergebnis ist `relations` leer (SPEC-440 Nr. 2 f)). */
    fun delete(context: SecurityContext, command: ObjectDeletion): ObjectWriteResult

    fun createRelation(context: SecurityContext, command: RelationCreation): RelationWriteResult

    fun deleteRelation(context: SecurityContext, command: RelationDeletion): RelationWriteResult
}

/**
 * Driving Port des Lesens und Auflistens (SPEC-440 Nr. 1); Umsetzung in `blf-engine`. [list] liefert Kennung und
 * `version` der lesbaren Objekte (Nr. 4 b)); `cursor` ist die Kennung des letzten gelieferten Eintrags.
 */
interface ObjectQueryPort {
    fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance

    /** Prüft die Form von [typeId], dann das Leserecht vor Typdeklaration und Seiteneingaben (SPEC-440 Nr. 4 b)). */
    fun list(context: SecurityContext, typeId: String, cursor: String?, limit: Int?): ObjectPage

    fun getRelation(context: SecurityContext, relationTypeId: String, relationId: UUID): RelationInstance

    /**
     * Prüft die Form der Typkennung und genau ein Relationsende. Das Leserecht an diesem Ende folgt vor der
     * Offenlegung der Deklaration und vor Seiteneingaben. Ein unlesbares anderes Ende begründet keinen Seitenplatz
     * und keinen Folgecursor (SPEC-440 Nr. 4 b) und c)).
     */
    fun listRelations(context: SecurityContext, query: RelationQuery): RelationPage
}
