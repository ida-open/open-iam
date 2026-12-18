package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Die Zähler `assignmentRevision` über [RecordAssignmentRevision] mit dem gebundenen Double von `RecordStore`
 * ([IdentityWelt]) und einer [RecordSicht], die jeden Aufruf festhält.
 */
class AssignmentRevisionTest {
    private val welt = IdentityWelt()
    private val sicht = RecordSicht(welt.records)
    private val revision = RecordAssignmentRevision(sicht)
    private val a = UUID.fromString("00000000-0000-4000-8000-00000000000a")
    private val b = UUID.fromString("00000000-0000-4000-8000-00000000000b")
    private val c = UUID.fromString("00000000-0000-4000-8000-00000000000c")

    private fun advance(vararg identities: UUID) =
        welt.tx { revision.advance(it, welt.tenant, identities.toList()) }

    private fun counter(identity: UUID): Long? = welt.tx {
        val row = welt.records.get(it, welt.tenant, TABLE, listOf(RecordValue.Uuid(identity)), LockMode.NONE)
        (row?.fields?.get("revision") as TypedValue.Integer?)?.value
    }

    /**
     * Ein noch nie erhöhter Zähler steht auf 0; `advance` erhöht ihn je genannter Identität um 1, auch wenn die Liste
     * sie zweimal nennt. Eine nicht genannte Identität bleibt ohne Zähler.
     *
     * @spec SPEC-341 Nr. 11 b)
     */
    @Test
    fun `advance erhöht je genannter Identität um eins, ab null`() {
        advance(b, a)
        advance(a, a)

        assertEquals(2L, counter(a))
        assertEquals(1L, counter(b))
        assertNull(counter(c))
    }

    /**
     * `advance` nimmt je Identität eine ausschließliche Sperre, aufsteigend nach `identityId`.
     *
     * @spec SPEC-341 Nr. 11 b)
     */
    @Test
    fun `advance sperrt die Zähler ausschließlich und aufsteigend nach identityId`() {
        advance(c, a, b)

        val locked = sicht.calls.filter { it.operation == "get" && it.table == TABLE }
        assertEquals(listOf(a, b, c).map { listOf(RecordValue.Uuid(it)) }, locked.map { it.key })
        assertEquals(setOf(LockMode.EXCLUSIVE), locked.map { it.lock }.toSet())
    }

    /**
     * `lock` sperrt je Identität den Schlüssel ihres Zählers ausschließlich, aufsteigend nach `identityId`, auch eine
     * Identität ohne Datensatz. Es erhöht nichts und legt nichts an: Danach steht `a` auf seinem Stand, `b` und `c`
     * haben keinen Datensatz, und kein Aufruf außer `get` erreicht den Satzspeicher.
     *
     * @spec SPEC-341 Nr. 11 c)
     */
    @Test
    fun `lock sperrt die Zaehler ausschliesslich und aufsteigend, ohne Erhoehung und ohne Anlage`() {
        advance(a)
        sicht.calls.clear()

        welt.tx { revision.lock(it, welt.tenant, listOf(c, a, b, a)) }

        assertEquals(listOf(a, b, c).map { listOf(RecordValue.Uuid(it)) }, sicht.calls.map { it.key })
        assertEquals(listOf("get"), sicht.calls.map { it.operation }.distinct())
        assertEquals(setOf(LockMode.EXCLUSIVE), sicht.calls.map { it.lock }.toSet())
        assertEquals(setOf(TABLE), sicht.calls.map { it.table }.toSet())
        assertEquals(1L, counter(a))
        assertNull(counter(b))
        assertNull(counter(c))
    }

    /**
     * Gewährt die Datenhaltung das Compare-and-Set nicht, ist das `TransactionFailed` mit `CONFLICT` — beim Erhöhen
     * eines bestehenden Zählers ebenso wie beim Anlegen des ersten.
     *
     * @spec SPEC-341 Nr. 11 b)
     */
    @Test
    fun `ein verlorenes Compare-and-Set ist CONFLICT`() {
        advance(a)
        sicht.lostUpdate = true
        assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows(TransactionFailed::class.java) { advance(a) }.kind)
        sicht.lostUpdate = false
        sicht.lostInsert = true
        assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows(TransactionFailed::class.java) { advance(b) }.kind)
        assertEquals(1L, counter(a))
        assertNull(counter(b))
    }

    /**
     * Eine Transaktion eines anderen Mandanten wird mit `ScopeViolation` abgewiesen, und kein Zähler ändert sich.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec LH-FA-36 Baustein der Isolation: Zähler je Identität
     */
    @Test
    fun `eine Transaktion eines anderen Mandanten wird mit ScopeViolation abgewiesen`() {
        assertThrows(ScopeViolation::class.java) {
            welt.unitOfWork.execute(TransactionScope.Tenant(TenantId("t-2"))) {
                revision.advance(it, welt.tenant, listOf(a))
            }
        }
        assertNull(counter(a))
    }

    private companion object {
        const val TABLE = "iam_assignment_revision"
    }
}
