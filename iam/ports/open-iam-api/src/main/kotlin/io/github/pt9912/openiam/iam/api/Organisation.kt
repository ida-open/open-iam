package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext
import java.util.UUID

/** Zugehörigkeit und Vorgesetzte einer Identität; `managerEffective` nach SPEC-337 Nr. 5. */
data class OrganisationView(
    val unitId: UUID?,
    val managerId: UUID?,
    val managerEffective: Boolean,
    val organisationVersion: Long,
)

/** Eine Einheit (SPEC-341 Nr. 10 b)). */
data class UnitView(val unitId: UUID, val name: String, val parentId: UUID?, val version: Long)

/** Ergebnis einer Änderung an einer Einheit: ihre Kennung und die Version nach der Änderung (SPEC-337 Nr. 2). */
data class UnitWriteResult(val unitId: UUID, val version: Long)

/** Ergebnis von `setUnit` und `setManager`: die Identität und ihre `organisationVersion` danach (SPEC-337 Nr. 2). */
data class OrganisationWriteResult(val identityId: UUID, val organisationVersion: Long)

/**
 * Driving Port der Organisation (SPEC-337 Nr. 2; Umsetzung `open-iam-identity`). Jeder schreibende Aufruf trägt
 * `commandId`; eine Wiederholung liefert das erste Ergebnis ohne zweite Wirkung. Eine abweichende erwartete Version ist
 * `OBJECT_VERSION_CONFLICT`, eine Abweisung wirft `BlfException`.
 */
interface OrganisationPort {
    fun createUnit(context: SecurityContext, commandId: String, name: String, parentId: UUID?): UnitWriteResult

    fun renameUnit(
        context: SecurityContext,
        commandId: String,
        unitId: UUID,
        name: String,
        expectedVersion: Long,
    ): UnitWriteResult

    fun moveUnit(
        context: SecurityContext,
        commandId: String,
        unitId: UUID,
        parentId: UUID?,
        expectedVersion: Long,
    ): UnitWriteResult

    fun deleteUnit(context: SecurityContext, commandId: String, unitId: UUID, expectedVersion: Long)

    /** Ohne [unitId] entfällt die Zugehörigkeit; [expectedOrganisationVersion] ist die der Identität. */
    fun setUnit(
        context: SecurityContext,
        commandId: String,
        identityId: UUID,
        unitId: UUID?,
        expectedOrganisationVersion: Long,
    ): OrganisationWriteResult

    /** Ohne [managerId] entfällt die Vorgesetzte. */
    fun setManager(
        context: SecurityContext,
        commandId: String,
        identityId: UUID,
        managerId: UUID?,
        expectedOrganisationVersion: Long,
    ): OrganisationWriteResult

    fun get(context: SecurityContext, identityId: UUID): OrganisationView

    /** Die Einheiten des Mandanten, aufsteigend nach `unitId` (`organisation.read`, SPEC-341 Nr. 10 b)). */
    fun units(context: SecurityContext, cursor: String?, limit: Int?): IamPage<UnitView>

    /** Die Identitäten ohne wirksame Vorgesetzte, seitenweise. */
    fun identitiesWithoutManager(context: SecurityContext, cursor: String?, limit: Int?): IamPage<UUID>
}
