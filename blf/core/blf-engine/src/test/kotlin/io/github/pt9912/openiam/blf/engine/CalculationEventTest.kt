package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class CalculationEventTest {
    private val tenant = TenantId("berechnung")
    private val eventId = UUID(1, 21)
    private val source = UUID(1, 31)
    private val target = UUID(1, 32)
    private val relation = UUID(1, 33)
    private val occurred = Instant.parse("2026-12-01T10:00:00Z")
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada")))
    private val stands = RuleStands(object : CatalogView {
        override fun snapshot(typeId: String) = null

        override fun relation(relationTypeId: String): RegisteredRelation? = when (relationTypeId) {
            "unit" -> RegisteredRelation("person", RelationDefinition("unit", "organisation", 0, 1))
            else -> null
        }
    }, ProcessDeclarations(emptyList()))

    private fun envelope(type: String, aggregate: UUID, version: Long, payload: Map<String, Any>): Map<String, Any> {
        val fields = mapOf(
            "eventId" to eventId.toString(), "tenantId" to tenant.value, "type" to type,
            "aggregateId" to aggregate.toString(), "aggregateVersion" to version,
            "occurredAt" to "2026-12-01T10:00:00.000000Z", "correlationId" to UUID(1, 22).toString(),
            "payload" to payload,
        )
        return when (type) {
            "ObjectChanged.v2" -> fields + ("schemaVersion" to "sha256:${"a".repeat(64)}")
            else -> fields
        }
    }

    private fun objectEnvelope(change: String, version: Long) =
        envelope("ObjectChanged.v2", source, version, mapOf("typeId" to "person", "change" to change))

    private fun relationPayload(change: String, version: Long) = mapOf(
        "relationId" to relation.toString(), "relationTypeId" to "unit", "sourceId" to source.toString(),
        "targetId" to target.toString(), "version" to version, "change" to change,
    )

    private fun relationEnvelope(change: String, version: Long) =
        envelope("RelationChanged.v2", relation, version, relationPayload(change, version))

    private fun read(type: String, fields: Map<String, Any>) =
        CalculationEvent.read(VerifiedBrokerEvent(tenant, eventId, type, CanonicalJson.bytes(fields), occurred, causes),
            causes, stands)

    private fun input(causeId: UUID, version: Long, attribute: String? = null, relationType: String? = null,
                      relationTarget: UUID? = null) =
        OpenInputCause(tenant, eventId, source, attribute, relationType, relationTarget, causeId, version, eventId,
            causes, null)

    /**
     * Die Anlage und Änderung eines Objekts führen dessen Kennung, Version und Quelltyp. Ohne Attribut ist ein
     * Objekteintrag nur bei der Anlage betroffen. Die Löschung wirkt über die entfernten Relationen.
     *
     * @spec LH-FA-03.a Nr. 1 bis 3
     * @spec SPEC-465 Nr. 1 und 4
     */
    @Test
    fun `Objektanlage und Aenderung binden die jeweiligen offenen Eingaben`() {
        val created = checkNotNull(read("ObjectChanged.v2", objectEnvelope("CREATED", 1)))
        val updated = checkNotNull(read("ObjectChanged.v2", objectEnvelope("UPDATED", 2)))

        assertEquals(CalculationChange(tenant, source, 1, ReadObject("person", source), causes), created.change)
        assertEquals(CalculationChange(tenant, source, 2, ReadObject("person", source), causes), updated.change)
        assertTrue(created.matches(input(source, 1)))
        assertTrue(updated.matches(input(source, 2, attribute = "name")))
        assertFalse(updated.matches(input(source, 2)))
        assertNull(read("ObjectChanged.v2", objectEnvelope("DELETED", 3)))
    }

    /**
     * Die angelegte und die gelöschte Relation liefern ihre Kennung, ihre Version und beide Endpunkte. Ein offener
     * Eintrag mit einem abweichenden Schlüssel gehört zu einer anderen Ursache.
     *
     * @spec LH-FA-03.a Nr. 1 bis 3
     * @spec SPEC-291
     * @spec SPEC-386 Nr. 8 e)
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel`() {
        for ((change, version) in listOf("CREATED" to 1L, "DELETED" to 2L)) {
            val parsed = checkNotNull(read("RelationChanged.v2", relationEnvelope(change, version)))
            assertEquals(
                CalculationChange(tenant, relation, version, ReadObject("person", source), causes,
                    RelationInput("unit", target)),
                parsed.change,
            )
            val matching = input(relation, version, relationType = "unit", relationTarget = target)
            assertTrue(parsed.matches(matching))
            val mismatches = mapOf(
                "objectId" to matching.copy(objectId = UUID(1, 41)),
                "causeId" to matching.copy(causeId = UUID(1, 42)),
                "causeVersion" to matching.copy(causeVersion = version + 1),
                "relationTypeId" to matching.copy(relationTypeId = "manager"),
                "targetId" to matching.copy(targetId = UUID(1, 43)),
            )
            mismatches.forEach { (field, entry) -> assertFalse(parsed.matches(entry), field) }
        }
    }

    /**
     * Der Typ, die Mandantenkennung und die Ereigniskennung in der Hülle müssen den bestätigten Angaben entsprechen.
     * Beim Relationsereignis müssen Kennung und Version aus Umschlag und Nutzlast übereinstimmen.
     *
     * @spec SPEC-465 Nr. 2 und 4
     */
    @Test
    fun `Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab`() {
        val type = "RelationChanged.v2"
        val valid = relationEnvelope("CREATED", 1)
        val payload = relationPayload("CREATED", 1)
        val mismatches = mapOf(
            "eventId" to valid + ("eventId" to UUID(1, 50).toString()),
            "tenantId" to valid + ("tenantId" to "andere"),
            "type" to valid + ("type" to "ObjectChanged.v2"),
            "relationId" to valid + ("payload" to (payload + ("relationId" to UUID(1, 50).toString()))),
            "version" to valid + ("payload" to (payload + ("version" to 2L))),
            "change" to valid + ("payload" to (payload + ("change" to "UPDATED"))),
        )
        mismatches.forEach { (field, fields) ->
            assertThrows<RejectedDelivery>(field) { read(type, fields) }
        }
        assertThrows<RejectedDelivery> { read("ObjectChanged.v2", objectEnvelope("RENAMED", 2)) }
    }

    /**
     * Die Aggregateversion beginnt bei 1. Eine Hülle ohne Objekt als Nutzlast, mit nichtganzzahliger Version oder
     * ohne gültige UUID trägt keine Ursache.
     *
     * @spec SPEC-465 Nr. 1 und 2
     */
    @Test
    fun `Versionsgrenze und Feldformen gelten beim Lesen des Umschlags`() {
        val type = "ObjectChanged.v2"
        val valid = objectEnvelope("CREATED", 1)
        assertEquals(1L, checkNotNull(read(type, valid)).change.version)
        val malformed = mapOf(
            "Versionsgrenze" to valid + ("aggregateVersion" to 0L),
            "Versionstyp" to valid + ("aggregateVersion" to "1"),
            "Nutzlast" to valid + ("payload" to "person"),
            "UUID fehlt" to valid - "aggregateId",
            "UUID ist kein Text" to valid + ("aggregateId" to 1L),
            "UUID-Form" to valid + ("aggregateId" to "keine-uuid"),
            "Objekttyp fehlt" to valid + ("payload" to mapOf("change" to "CREATED")),
        )
        malformed.forEach { (field, fields) ->
            assertThrows<RejectedDelivery>(field) { read(type, fields) }
        }

        val body = CanonicalJson.bytes(valid)
        val timestamp = body.decodeToString().indexOf("2026-12-01")
        body[timestamp] = 0x80.toByte()
        val input = VerifiedBrokerEvent(tenant, eventId, type, body, occurred, causes)
        assertThrows<RejectedDelivery> { CalculationEvent.read(input, causes, stands) }
    }
}
