package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.AuditJson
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
    private val source = UUID(1, 31)
    private val target = UUID(1, 32)
    private val relation = UUID(1, 33)
    private val occurred = Instant.parse("2026-12-01T10:00:00Z")
    private val actor = ActorRecord("https://idp.example", "ada")
    // Die Versionen sind SHA-256 über die kanonische Form der jeweiligen Typdeklaration (SPEC-255 Nr. 2).
    private val person = SchemaSnapshot(
        "person", "sha256:788fc712be366fe6eb46e0dadda6e002c01bc8fc5bfcf6b74f188ada9f6989a4",
        listOf(PropertyDefinition("name", DataType.TEXT, required = true)),
        listOf(RelationDefinition("unit", "organisation", 0, 1)),
    )
    private val organisation = SchemaSnapshot(
        "organisation", "sha256:8d153c96920f05d4fc1e22efa66d1591760fdb15358d87b4cecafaf897cc3c2d", emptyList(), emptyList(),
    )
    private val stands = RuleStands(object : CatalogView {
        override fun snapshot(typeId: String) = when (typeId) {
            person.typeId -> person
            organisation.typeId -> organisation
            else -> null
        }

        override fun relation(relationTypeId: String): RegisteredRelation? = person.relationDefinitions
            .find { it.relationId == relationTypeId }
            ?.let { RegisteredRelation(person.typeId, it) }
    }, ProcessDeclarations(emptyList()))

    private data class Envelope(val verified: VerifiedBrokerEvent, val fields: Map<String, Any>)

    private fun envelope(
        type: String, aggregate: UUID, version: Long, eventNumber: Long,
        payload: Map<String, Any>, origin: CauseOrigin = CauseOrigin.COMMAND,
    ): Envelope {
        val eventId = UUID(2, eventNumber)
        val timestamp = occurred.plusMillis(version)
        val fields = mapOf(
            "eventId" to eventId.toString(), "tenantId" to tenant.value, "type" to type,
            "aggregateId" to aggregate.toString(), "aggregateVersion" to version,
            "occurredAt" to AuditJson.timestamp(timestamp), "correlationId" to UUID(3, eventNumber).toString(),
            "payload" to payload,
        )
        val body = if (type == "ObjectChanged.v2") fields + ("schemaVersion" to person.version) else fields
        val causes = CauseSet.of(setOf(origin), setOf(actor))
        return Envelope(VerifiedBrokerEvent(tenant, eventId, type, CanonicalJson.bytes(body), timestamp, causes), body)
    }

    private fun objectEnvelope(change: String, version: Long) = envelope(
        "ObjectChanged.v2", source, version, 10 + version, mapOf("typeId" to "person", "change" to change),
        if (change == "DELETED") CauseOrigin.DELETION else CauseOrigin.COMMAND,
    )

    private fun relationPayload(change: String, version: Long) = mapOf(
        "relationId" to relation.toString(), "relationTypeId" to "unit", "sourceId" to source.toString(),
        "targetId" to target.toString(), "version" to version, "change" to change,
    )

    private fun relationEnvelope(change: String, version: Long) =
        envelope("RelationChanged.v2", relation, version, 20 + version, relationPayload(change, version))

    private fun read(envelope: Envelope, fields: Map<String, Any> = envelope.fields) =
        CalculationEvent.read(envelope.verified.copy(body = CanonicalJson.bytes(fields)), envelope.verified.causes, stands)

    private fun input(
        envelope: Envelope, causeId: UUID, version: Long, attribute: String? = null,
        relationType: String? = null, relationTarget: UUID? = null,
    ) = OpenInputCause(
        tenant, envelope.verified.eventId, source, attribute, relationType, relationTarget,
        causeId, version, envelope.verified.eventId, envelope.verified.causes, null,
    )

    /**
     * Die Anlage und Änderung eines Objekts führen dessen Kennung, Version und Quelltyp. Ohne Attribut ist ein
     * Objekteintrag nur bei der Anlage betroffen. Die Löschung des Objekts liefert hier keine Berechnungsursache.
     *
     * @spec LH-FA-03.a Nr. 1 Kennung und Version der Ursache
     * @spec SPEC-465 Nr. 4 ObjectChanged.v2
     */
    @Test
    fun `Objektanlage und Aenderung binden die jeweiligen offenen Eingaben`() {
        val creation = objectEnvelope("CREATED", 1)
        val update = objectEnvelope("UPDATED", 2)
        val deletion = objectEnvelope("DELETED", 3)
        val created = checkNotNull(read(creation))
        val updated = checkNotNull(read(update))

        assertEquals(CalculationChange(tenant, source, 1, ReadObject("person", source), creation.verified.causes), created.change)
        assertEquals(CalculationChange(tenant, source, 2, ReadObject("person", source), update.verified.causes), updated.change)
        assertTrue(created.matches(input(creation, source, 1)))
        assertTrue(updated.matches(input(update, source, 2, attribute = "name")))
        assertFalse(updated.matches(input(update, source, 2)))
        assertNull(read(deletion))
    }

    /**
     * Die angelegte und die gelöschte Relation liefern ihre Kennung, ihre Version und beide Endpunkte. Ein offener
     * Eintrag mit einem abweichenden Schlüssel passt nicht zur gelesenen Ursache.
     *
     * @spec LH-FA-03.a Nr. 1 Kennung und Version der Ursache
     * @spec SPEC-291 Nutzlast der Relationsänderung
     * @spec SPEC-386 Nr. 8 e) Abgleich je offener Eingabe
     * @spec SPEC-465 Nr. 4 RelationChanged.v2
     */
    @Test
    fun `Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel`() {
        for ((change, version) in listOf("CREATED" to 1L, "DELETED" to 2L)) {
            val event = relationEnvelope(change, version)
            val parsed = checkNotNull(read(event))
            assertEquals(
                CalculationChange(tenant, relation, version, ReadObject("person", source), event.verified.causes,
                    RelationInput("unit", target)),
                parsed.change,
            )
            val matching = input(event, relation, version, relationType = "unit", relationTarget = target)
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
     * Beim Relationsereignis müssen Kennung und Version aus Umschlag und Nutzlast übereinstimmen. Eine Änderungsart
     * außerhalb des Katalogs ihres Typs ist nicht lesbar, wie am Prozesskern.
     *
     * @spec SPEC-465 Nr. 2 Umschlagabgleich und Nr. 4 Katalog der Änderungen
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab`() {
        val event = relationEnvelope("CREATED", 1)
        val valid = event.fields
        val payload = relationPayload("CREATED", 1)
        val mismatches = mapOf(
            "eventId" to valid + ("eventId" to UUID(2, 50).toString()),
            "tenantId" to valid + ("tenantId" to "andere"),
            "type" to valid + ("type" to "ObjectChanged.v2"),
            "relationId" to valid + ("payload" to (payload + ("relationId" to UUID(1, 50).toString()))),
            "version" to valid + ("payload" to (payload + ("version" to 2L))),
        )
        mismatches.forEach { (field, fields) ->
            val rejected = assertThrows<RejectedDelivery>(field) { read(event, fields) }
            assertEquals(IntakeRejection.EVENT_MESSAGE_MISMATCH, rejected.reason, field)
        }
        val unreadable = mapOf(
            "Relation UPDATED" to { read(event, valid + ("payload" to (payload + ("change" to "UPDATED")))) },
            "Relation ohne change" to { read(event, valid + ("payload" to (payload - "change"))) },
            "Objekt RENAMED" to { read(objectEnvelope("RENAMED", 2)) },
        )
        unreadable.forEach { (cell, reading) ->
            assertEquals(IntakeRejection.UNREADABLE, assertThrows<RejectedDelivery>(cell) { reading() }.reason, cell)
        }
    }

    /**
     * Die Aggregateversion beginnt bei 1. Eine Hülle ohne Objekt als Nutzlast, mit nichtganzzahliger Version oder
     * ohne gültige UUID trägt keine Ursache. Der Nachrichtentext ist UTF-8.
     *
     * @spec SPEC-465 Nr. 1 Feldformen und Nr. 2 UTF-8
     */
    @Test
    fun `Versionsgrenze und Feldformen gelten beim Lesen des Umschlags`() {
        val event = objectEnvelope("CREATED", 1)
        val valid = event.fields
        assertEquals(1L, checkNotNull(read(event)).change.version)
        val malformed = mapOf(
            "Versionsgrenze" to valid + ("aggregateVersion" to 0L),
            "Versionstyp" to valid + ("aggregateVersion" to "1"),
            "Nutzlast" to valid + ("payload" to "person"),
            "UUID fehlt" to valid - "aggregateId",
            "UUID ist kein Text" to valid + ("aggregateId" to 1L),
            "UUID-Form" to valid + ("aggregateId" to "keine-uuid"),
            "UUID-Schreibweise" to valid + ("aggregateId" to source.toString().uppercase()),
            "Objekttyp fehlt" to valid + ("payload" to mapOf("change" to "CREATED")),
        )
        malformed.forEach { (field, fields) ->
            val rejected = assertThrows<RejectedDelivery>(field) { read(event, fields) }
            assertEquals(IntakeRejection.UNREADABLE, rejected.reason, field)
        }

        val body = CanonicalJson.bytes(valid)
        val timestamp = body.decodeToString().indexOf("2026-12-01")
        body[timestamp] = 0x80.toByte()
        assertThrows<RejectedDelivery> {
            CalculationEvent.read(event.verified.copy(body = body), event.verified.causes, stands)
        }
    }
}
