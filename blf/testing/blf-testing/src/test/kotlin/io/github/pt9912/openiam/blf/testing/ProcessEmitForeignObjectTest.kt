package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.process.StepOutcome
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Fälliger `EMIT_EVENT`, wenn der Speicher zum Subjekt eine fremde oder vertragswidrige Zeile liefert. */
internal class ProcessEmitForeignObjectTest {
    private val world = ProcessWorld(eventTypes = listOf(EventTypeDeclaration("Gemeldet.v1", declared = true)))
    private val subject = UUID(7, 1)
    private val unit = ObservedUnitOfWork(world.satz.unit)
    private var kernel = world.kernel()

    private fun step(tenant: TenantId) = kernel.step(kernel.claim(tenant).single())

    private fun rows(tenant: TenantId) = world.outboxRows(tenant)

    private fun body(entry: OutboxEntry) = JsonReader.read(entry.body.decodeToString()) as Map<*, *>

    /**
     * V4: Die Lesung des Subjekts liefert ein Objekt eines anderen Mandanten mit eigenem Typ und eigener Version. Das
     * Ereignis gleicht dem ohne bestehendes Objekt, auch wenn erst die Lesung den Typ bestimmt.
     *
     * @spec SPEC-300 Nr. 5 und 6 Objekt nach Kennung
     * @spec SPEC-465 Nr. 4 aggregateVersion und typeId ohne bestehendes Objekt
     */
    @Test
    fun `ein fremdes Objekt gilt dem Ereignis als nicht bestehend`() {
        for (typed in listOf(true, false)) {
            val events = listOf<(ObjectInstance?) -> ObjectInstance?>(
                { null }, { it?.copy(tenantId = TenantId("anderer"), typeId = "fremd", version = 77) },
            ).mapIndexed { index, row ->
                val tenant = reading("fremd-$typed-$index", typed, row)
                assertEquals(List(index) { StoreAnswers.FOREIGN_ROW }, storeMessages {
                    assertEquals(StepOutcome.STEPPED, step(tenant), "$typed $index")
                })
                val entry = rows(tenant).single()
                assertEquals(subject to "$subject", entry.aggregateId to entry.key)
                body(entry)["aggregateVersion"] to (body(entry)["payload"] as Map<*, *>).minus("instanceId")
            }
            val payload = mapOf("definitionId" to "ablauf") + if (typed) mapOf("typeId" to "identity") else emptyMap()
            assertEquals(listOf(1L to payload, 1L to payload), events, "$typed")
        }
    }

    /**
     * V4a: Ein eigenes Objekt anderer Kennung oder anderen Typs beendet den Versuch ohne Ereignis.
     *
     * @spec SPEC-441 Nr. 1 a)
     */
    @Test
    fun `ein eigenes Objekt anderer Kennung oder anderen Typs erzeugt kein Ereignis`() {
        val wrong = listOf<(ObjectInstance?) -> ObjectInstance?>(
            { it?.copy(id = UUID(7, 9)) }, { it?.copy(typeId = "role") },
        )
        wrong.forEachIndexed { index, answer ->
            val tenant = reading("vertragswidrig-$index", true, answer)
            assertEquals(listOf(StoreAnswers.BROKEN), storeMessages {
                assertEquals(StepOutcome.RETRY, step(tenant), "$index")
            })
            assertBareRejection(ErrorCode.PERSISTENCE_UNAVAILABLE, unit.failures.single(), "$index")
            unit.failures.clear()
            assertEquals(emptyList<OutboxEntry>(), rows(tenant), "$index")
            val row = world.instances(tenant).single()
            assertEquals(listOf("RUNNING", "melden"),
                listOf("status", "current_step").map { world.field(row, it) }, "$index")
            assertEquals(TypedValue.Integer(1), row.fields["step_attempts"], "$index")
        }
    }

    /**
     * Ein Mandant mit fälligem Ereignisschritt am gespeicherten Subjekt der Version 3, dessen Lesung [row] verändert.
     * Mit [typed] legt der Auslöser den Typ fest.
     */
    private fun reading(name: String, typed: Boolean, row: (ObjectInstance?) -> ObjectInstance?): TenantId {
        val trigger = if (typed) """{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"}"""
        else """{"eventType":"RelationChanged.v2"}"""
        val tenant = world.tenant(name, """{"formatVersion":"1","packageId":"meldung","version":"1",
            "schemaRefs":["identity"],"rules":[],"processes":[{"id":"ablauf","trigger":$trigger,
            "steps":[{"stepId":"melden","type":"EMIT_EVENT","eventType":"Gemeldet.v1"}]}]}""")
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.objects.insert(tx, tenant, ObjectInstance(tenant, subject, "identity", "1", 3, emptyMap()),
                causes = mapOf("${'$'}id" to ProcessWorld.CAUSES))
        }
        kernel = world.kernel(unitOfWork = unit, objects = object : ObjectStoreReads by world.objects {
            override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
                row(world.objects.find(tx, tenantId, typeId, objectId, forUpdate))
        })
        if (typed) world.start(kernel, tenant, subject, "auftrag-1", "CREATED")
        else world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val body = CanonicalJson.bytes(mapOf(
                "aggregateVersion" to 9L, "correlationId" to "c",
                "payload" to mapOf("sourceId" to "$subject", "relationTypeId" to "kante", "change" to "CREATED"),
            ))
            kernel.start(tx, tenant, OutboxEntry(UUID.randomUUID(), UUID(8, 1), world.clock.now(),
                "RelationChanged.v2", "$subject", emptyMap(), null, body, Sha256.hex(body), ProcessWorld.CAUSES))
        }
        return tenant
    }
}
