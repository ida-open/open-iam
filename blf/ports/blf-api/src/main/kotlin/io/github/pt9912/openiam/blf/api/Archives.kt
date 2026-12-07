package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Seite einer Ablage; [nextCursor] steht, solange weitere Einträge folgen (SPEC-411 Nr. 1, Nr. 5). */
data class ArchivePage<E>(val entries: List<E>, val nextCursor: String?)

/** Eintrag des Löschprotokolls; [objectId] fehlt beim Eintrag des Mandanten (SPEC-411 Nr. 1). */
data class DeletionEntry(val tenantId: TenantId, val objectId: UUID?, val deletedAt: Instant)

/** Kategorie eines dauerhaften Vermerks (SPEC-362 Nr. 1). */
enum class MarkCategory { SOURCE_BLOCK, SOURCE_HOLDBACK, ACCOUNT_EXEMPTION }

/** Art des Eintrags: Entstehen oder Ende eines Vermerks (SPEC-362 Nr. 5). */
enum class MarkOp { SET, CLEAR }

/** Dauerhafter Vermerk (SPEC-362 Nr. 1); [payload] ist das kanonische JSON der Nutzlast. */
data class MarkEntry(
    val tenantId: TenantId,
    val category: MarkCategory,
    val markId: String,
    val op: MarkOp,
    val payload: String?,
    val recordedAt: Instant,
)

/**
 * Driven Port des Löschprotokolls außerhalb der Datenhaltung (SPEC-411 Nr. 1). `append` ist erst mit dem Commit in der
 * Ablage erfolgreich und fügt allein ein: Trifft die Einfügung den Schlüssel `(tenantId, objectId)`, ist sie ohne
 * Wirkung erfolgreich, und der zuerst geschriebene Eintrag bleibt. `list` liefert allein Einträge des Mandanten mit
 * `deletedAt` ab [since], nach `(deletedAt, Textform der Kennung)` geordnet; der Eintrag des Mandanten ohne Kennung
 * hat einen leeren Schlüssel. Die Textfolge ist aufsteigend nach vorzeichenlosen UTF-8-Bytes und gilt auch am
 * Seitenübergang (SPEC-411 Nr. 5).
 */
interface DeletionLogArchive {
    fun append(entry: DeletionEntry)

    fun list(tenantId: TenantId, since: Instant, cursor: String?, limit: Int): ArchivePage<DeletionEntry>
}

/**
 * Driven Port der dauerhaften Vermerke außerhalb der Datenhaltung (SPEC-411 Nr. 1). `append` ist idempotent je
 * `(tenantId, category, markId, op, payloadDigest)`; der Digest ist SHA-256 über das kanonische JSON, ohne Nutzlast
 * über die leere Bytefolge. `list` liefert allein den Mandanten und die Kategorie, nach `(markId, op, payloadDigest)`
 * geordnet, je `markId` `CLEAR` vor `SET`. Text folgt aufsteigend der vorzeichenlosen UTF-8-Bytefolge ohne
 * Normalisierung, auch am Seitenübergang (SPEC-411 Nr. 5). `purge` entfernt alle Vermerke des Mandanten idempotent.
 */
interface DurableMarkArchive {
    fun append(entry: MarkEntry)

    fun list(tenantId: TenantId, category: MarkCategory, cursor: String?, limit: Int): ArchivePage<MarkEntry>

    fun purge(tenantId: TenantId)
}
