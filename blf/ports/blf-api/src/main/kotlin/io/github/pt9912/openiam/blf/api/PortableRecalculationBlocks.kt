package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Schlüssel des Vermerks und Position einer Keyset-Seite nach SPEC-441 Nr. 6 e). */
data class RecalculationBlockKey(val tenantId: TenantId, val objectId: UUID, val attributeId: String)

/** Vermerk mit dem letzten bestimmten Objektwert und den beitragenden Aufträgen nach SPEC-386 Nr. 9 a). */
data class PortableRecalculationBlock(
    val key: RecalculationBlockKey,
    val baseline: ObjectValue?,
    val inputs: List<RecalculationBlockInput>,
    val causes: CauseSet,
    val jobs: List<RecalculationBlockJob>,
    val since: Instant,
    val version: Long,
)

/** Erweiterung für alle bestimmten Objektwerte. Löschen und Bereinigung verwenden den bestehenden Speicher. */
interface PortableRecalculationBlocks {
    fun findPortableBlock(
        tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
    ): PortableRecalculationBlock?

    fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<PortableRecalculationBlock>

    /** Legt ohne erwartete Version an, sonst vergleicht es die gespeicherte Version vor dem Ersetzen. */
    fun putPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: PortableRecalculationBlock,
        expectedVersion: Long?,
    ): Boolean

    /** Höchstens [limit] Vermerke hinter dem Schlüssel [after] nach Objekt- und Attributkennung. */
    fun portableBlocks(
        tx: Transaction,
        tenantId: TenantId,
        after: RecalculationBlockKey?,
        limit: Int,
    ): List<PortableRecalculationBlock>
}
