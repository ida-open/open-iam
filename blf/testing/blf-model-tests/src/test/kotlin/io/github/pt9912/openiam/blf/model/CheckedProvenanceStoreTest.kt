package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Die geprüfte Versionsherkunft über einem Speicher mit gestellter Antwort. Der Aufruf kommt aus einem anderen Modul
 * als [checked].
 */
class CheckedProvenanceStoreTest {
    private val tenant = TenantId("own-tenant")
    private val other = TenantId("foreign-tenant")
    private val id = UUID(0, 7)
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val asked = mutableListOf<List<Any>>()
    private var answer = emptyList<ObjectVersionWithProvenance>()
    private val store = object : ObjectVersionProvenanceStore {
        override fun read(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
            throughVersion: Long,
        ): List<ObjectVersionWithProvenance> {
            asked += listOf(tenantId, typeId, objectId, fromVersion, throughVersion)
            return answer
        }

        override fun record(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
            provenance: ObjectVersionProvenance,
        ) {
            asked += listOf(tenantId, typeId, objectId, version, provenance)
        }
    }
    private val provenance = ObjectVersionProvenance(
        CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), ObjectVersionEvent(UUID(0, 1), Instant.EPOCH, "c"), null,
    )

    private fun row(version: Long, tenantId: TenantId = tenant, typeId: String = "person", objectId: UUID = id) =
        ObjectVersionWithProvenance(
            ObjectInstance(tenantId, objectId, typeId, "1", version, mapOf("name" to TypedValue.Text("private-value"))),
            provenance,
        )

    private fun read(vararg rows: ObjectVersionWithProvenance): List<ObjectVersionWithProvenance> {
        answer = rows.toList()
        return store.checked().read(tx, tenant, "person", id, 2, 4)
    }

    /**
     * Eine fremde Version allein, vor, zwischen und nach eigenen fehlt, auch mit anderer Kennung, anderem Typ oder
     * außerhalb des Bereichs. Je Antwort steht eine Meldung ohne Wert, Kennung und Mandant im Log.
     *
     * @spec SPEC-300 Nr. 5 verworfen, eigene bleiben, Logeintrag
     */
    @Test
    fun `eine fremde Version fehlt und eigene bleiben`() {
        val foreign = listOf(row(3, other), row(3, other, objectId = UUID(0, 8)), row(3, other, "unit"), row(9, other))
        for (strange in foreign) {
            val cases = listOf(
                listOf(strange) to emptyList(),
                listOf(strange, row(2), row(4)) to listOf(row(2), row(4)),
                listOf(row(2), strange, row(4)) to listOf(row(2), row(4)),
                listOf(row(2), row(4), strange, strange) to listOf(row(2), row(4)),
            )
            for ((delivered, expected) in cases) {
                assertEquals(listOf(StoreAnswers.FOREIGN_ROW), logged {
                    assertEquals(expected, read(*delivered.toTypedArray()))
                })
            }
        }
    }

    /**
     * Beide Grenzen des Bereichs gehören dazu; eine Lücke und eine leere Antwort sind zulässig.
     *
     * @spec SPEC-441 Nr. 4 f) (1) Bereich und Folge
     */
    @Test
    fun `eine vertragsgemäße Antwort geht unverändert durch`() {
        for (rows in listOf(emptyList(), listOf(row(2), row(3), row(4)), listOf(row(2), row(4)))) {
            assertEquals(emptyList<String>(), logged { assertEquals(rows, read(*rows.toTypedArray())) })
        }
        assertEquals(List(3) { listOf(tenant, "person", id, 2L, 4L) }, asked)
    }

    /**
     * Anderes Objekt, anderer Typ, Version vor und hinter dem Bereich, absteigende Folge und doppelte Version.
     *
     * @spec SPEC-441 Nr. 1 a) und Nr. 4 f) (1) vertragswidrige Antwort
     */
    @Test
    fun `eine vertragswidrige eigene Version ist PERSISTENCE_UNAVAILABLE`() {
        val cases = listOf(
            listOf(row(2, objectId = UUID(0, 8))), listOf(row(2, typeId = "unit")), listOf(row(1), row(2)),
            listOf(row(4), row(5)), listOf(row(3), row(2)), listOf(row(2), row(2)),
        )
        for (rows in cases) {
            assertEquals(listOf(StoreAnswers.BROKEN), logged {
                val failure = assertThrows<BlfException> { read(*rows.toTypedArray()) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
                assertEquals("PERSISTENCE_UNAVAILABLE", failure.message)
                assertNull(failure.cause)
                assertEquals(BlfException::class.java, failure.javaClass)
            })
        }
    }

    /** Ein geprüfter Speicher bleibt derselbe; die Aufzeichnung erreicht den Speicher unverändert. */
    @Test
    fun `die Huelle entsteht einmal und reicht record durch`() {
        val checked = store.checked()
        assertSame(checked, checked.checked())

        checked.record(tx, tenant, "person", id, 3, provenance)

        assertEquals(listOf(listOf(tenant, "person", id, 3L, provenance)), asked)
    }

    /** Meldungen während [work]; jede ist eine Warnung ohne Parameter und Ausnahme. */
    private fun logged(work: () -> Unit): List<String> {
        val messages = mutableListOf<String>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                assertEquals(Level.WARNING, record.level)
                assertEquals(emptyList<Any>(), record.parameters.orEmpty().toList())
                assertNull(record.thrown)
                messages += record.message
            }

            override fun flush() = Unit
            override fun close() = Unit
        }
        val logger = Logger.getLogger(StoreAnswers::class.java.name)
        logger.addHandler(handler)
        try {
            work()
        } finally {
            logger.removeHandler(handler)
        }
        return messages
    }
}
