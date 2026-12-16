package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresObjectVersionProvenanceTest {
    private val tenant = TenantId("werkstatt")
    private val key = WrittenObjectVersion(tenant, "person", UUID(0, 8), 3L)
    private val instance = ObjectInstance(
        tenant, key.objectId, key.typeId, "", key.version, mapOf("name" to TypedValue.Text("Ada")),
    )
    private val proof = ObjectVersionProvenance(
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "arbeit"))),
    )

    /** @spec SPEC-441 Nr. 4 f) (1) · Bereich, Zeile ohne Beleg und Zeile mit Beleg */
    @Test
    fun `Lesen reicht beide Grenzen und den Historienpfad durch und ordnet gelieferte Belege zu`() {
        val query = ProvenanceQuery("obj_person_history", tenant, key.objectId, 1L, 3L)
        val missing = query.copy(fromVersion = 2L, throughVersion = 2L)
        val older = instance.copy(version = 1L)
        val requests = mutableListOf<ProvenanceQuery>()
        val source = ProvenanceReadAccess { request, collect ->
            requests += request
            if (request == query) {
                collect(null) { older }
                collect(ObjectVersionProvenanceJson.encode(proof)) { instance }
            }
        }

        assertEquals(
            listOf(ObjectVersionWithProvenance(older, null), ObjectVersionWithProvenance(instance, proof)),
            PostgresObjectVersionProvenance.read(query, source),
        )
        assertTrue(PostgresObjectVersionProvenance.read(missing, source).isEmpty())
        assertEquals(listOf(query, missing), requests)
    }

    /** @spec SPEC-441 Nr. 4 f) (2) · einmalige Ergänzung des registrierten Schreibnachweises */
    @Test
    fun `Eine ergänzte Version verbraucht genau ihren Schreibnachweis`() {
        val prior = key.copy(version = 1L)
        val written = mutableSetOf(key, prior)
        val requests = mutableListOf<ProvenanceWrite>()
        val access = ProvenanceWriteAccess {
            requests += it
            1
        }

        PostgresObjectVersionProvenance.record(key, proof, { "obj_person_history" }, written, access)
        assertThrows<Exception> {
            PostgresObjectVersionProvenance.record(key, proof, { "obj_person_history" }, written, access)
        }

        assertEquals(setOf(prior), written)
        assertEquals(1, requests.size)
        assertEquals("obj_person_history", requests.single().history)
        assertEquals(key, requests.single().key)
        assertEquals(proof, ObjectVersionProvenanceJson.decode(requests.single().encoded))
    }

    /** @spec SPEC-441 Nr. 4 f) (2) · jeder Teil des transaktionsgebundenen Schlüssels muss passen */
    @Test
    fun `Ein ungebundener Versionsschlüssel lässt den Schreibauftrag aus`() {
        val neighbors = listOf(
            key.copy(tenantId = TenantId("labor")),
            key.copy(typeId = "rolle"),
            key.copy(objectId = UUID(0, 9)),
            key.copy(version = 2L),
        )
        val written = mutableSetOf(key)
        val access = ProvenanceWriteAccess { throw AssertionError("Schreibauftrag bei fehlendem Nachweis") }

        for (different in neighbors) {
            assertThrows<Exception> {
                PostgresObjectVersionProvenance.record(
                    different, proof, { throw AssertionError("Historienpfad aufgelöst") }, written, access,
                )
            }
        }

        assertEquals(setOf(key), written)
    }

    /** @spec SPEC-441 Nr. 4 f) (2) · eine fehlende oder belegte Historienzeile ist kein erfolgreicher Schreibvorgang */
    @Test
    fun `Schreibwirkung null meldet Fehler und erhält den Transaktionsnachweis`() {
        val written = mutableSetOf(key)
        val requests = mutableListOf<ProvenanceWrite>()

        assertThrows<Exception> {
            PostgresObjectVersionProvenance.record(key, proof, { "obj_person_history" }, written) {
                requests += it
                0
            }
        }

        assertEquals(key, requests.single().key)
        assertEquals(setOf(key), written)
    }
}
