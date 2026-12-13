package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Schreibpfad des Objekts im Kern (SPEC-440 Nr. 5 und Nr. 6): Geltungsraum, Befehlswerte, Quellschutz bei
 * pseudonymisierten Attributen (SPEC-236 Nr. 2, SPEC-356 Nr. 7), Eindeutigkeit (SPEC-441 Nr. 4) und Herkunft der Version.
 */
class EngineObjectWriterTest {
    private val tenant = TenantId("a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val tx = scopeOf(tenant)
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val snapshot = SchemaSnapshot(
        "identity", "1", listOf(
            PropertyDefinition("name", DataType.TEXT),
            PropertyDefinition("email", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
            PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
            PropertyDefinition("label", DataType.TEXT, calculated = true),
        ), emptyList(),
    )
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "p1")))
    private val write = WriteContext(
        tenant, causes, listOf(ActorRecord("https://idp.example", "p1")), "corr-1", WritePath.OBJECT_COMMAND,
        WriteValidations.APPLY,
    )
    private val counter = intArrayOf(0)
    private val tokenA = "A".repeat(42) + "A"
    private val tokenB = "B".repeat(42) + "E"

    private var equality: PseudonymValueEquality? = null
    private var vault: PseudonymVault? = null
    private var objects: ObjectStore = InMemoryObjects(state)
    private var provenance: ObjectVersionProvenanceStore? = null

    private fun scopeOf(id: TenantId) = object : Transaction {
        override val scope: TransactionScope = TransactionScope.Tenant(id)
    }

    private fun writer() = EngineObjectWriter(
        objects, StubCatalog(listOf(snapshot)), OutboxEventWriter(InMemoryOutbox(state)), { now },
        { UUID(0, 100L + counter[0]++) }, null, versionProvenance = provenance, pseudonymEquality = equality,
        vault = vault,
    )

    private val stored = ObjectInstance(
        tenant, UUID(0, 5), "identity", "1", 2,
        mapOf("name" to TypedValue.Text("Ada"), "email" to PseudonymizedValue("D1.abc")),
    )

    private fun seed() {
        state.objects[Triple(tenant, "identity", stored.id)] = stored
    }

    private fun update(properties: Map<String, ObjectValue?>, version: Long = 2) =
        ObjectWriteChange.Update("identity", stored.id, version, null, properties)

    private fun create(properties: Map<String, ObjectValue>) = ObjectWriteChange.Create("identity", null, properties)

    private fun apply(change: ObjectWriteChange, tx: Transaction = this.tx): io.github.pt9912.openiam.blf.api.AppliedWrite {
        val w = writer()
        return w.apply(w.open(tx, write, listOf(change)))
    }

    private class Vault : PseudonymVault {
        val added = mutableListOf<Pair<String, String>>()
        var failure: RuntimeException? = null

        override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
            failure?.let { throw it }
            added += context.attributeId to token
        }

        override fun find(tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray) =
            error("nicht gebraucht")
        override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht gebraucht")
        override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) = error("nicht gebraucht")
        override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht gebraucht")
        override fun reseal(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String,
            sealKeyId: String, sealed: ByteArray, lookups: List<VaultLookup>,
        ) = error("nicht gebraucht")
        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    /** SPEC-440 Nr. 5 a): Ein anderer Geltungsraum der Transaktion ist eine `ScopeViolation`, vor jeder Wirkung. */
    @Test
    fun `jeder Einstieg weist eine Transaktion eines anderen Mandanten ab`() {
        val foreign = scopeOf(TenantId("b"))
        val w = writer()
        val changes = listOf(create(mapOf("name" to TypedValue.Text("x"))))
        assertThrows<ScopeViolation> { w.prepare(foreign, tenant, changes) }
        assertThrows<ScopeViolation> { w.open(foreign, write, changes) }
        assertThrows<ScopeViolation> { w.prepareDeletion(foreign, tenant, "identity") }
        assertThrows<ScopeViolation> { w.prepareRelation(foreign, tenant, "link") }
        assertThrows<ScopeViolation> { w.addTokenReferences(foreign, stored) }
        assertEquals(emptyList<String>(), state.writes)
    }

    /** SPEC-440 Nr. 5: Der Objektpfad schreibt je Aufruf genau eine Änderung, mit genau einem Handelnden. */
    @Test
    fun `der Objektpfad verlangt genau eine Aenderung, einen Handelnden und angewandte Pruefungen`() {
        val w = writer()
        val one = create(mapOf("name" to TypedValue.Text("x")))
        assertThrows<IllegalArgumentException> { w.prepare(tx, tenant, listOf(one, one)) }
        assertThrows<IllegalArgumentException> { w.prepare(tx, tenant, emptyList()) }
        assertThrows<IllegalArgumentException> { w.open(tx, write.copy(validations = WriteValidations.NONE), listOf(one)) }
        assertThrows<IllegalArgumentException> { w.open(tx, write.copy(actors = emptyList()), listOf(one)) }
        assertThrows<IllegalArgumentException> {
            w.open(tx, write.copy(actors = write.actors + ActorRecord("i", "p2")), listOf(one))
        }
    }

    /** SPEC-440 Nr. 3: Ein Schreibhandle gilt einmal, im öffnenden Writer. */
    @Test
    fun `ein Schreibhandle ist einmal verwendbar und gehoert zu seinem Writer`() {
        val w = writer()
        val handle = w.open(tx, write, listOf(create(mapOf("name" to TypedValue.Text("x")))))
        w.apply(handle)
        assertThrows<IllegalArgumentException> { w.apply(handle) }
        val other = writer()
        val second = w.open(tx, write, listOf(create(mapOf("name" to TypedValue.Text("y")))))
        assertThrows<IllegalArgumentException> { other.apply(second) }
    }

    /** SPEC-440 Nr. 3: Ein Befehl nennt weder `PseudonymizedValue` noch `UndeterminedValue` als Wert. */
    @Test
    fun `ein Befehlswert aus Pseudonym oder Unbestimmt ist SCHEMA_VALIDATION_FAILED`() {
        seed()
        for (value in listOf(PseudonymizedValue("D1.x"), UndeterminedValue)) {
            val created = assertThrows<BlfException> { apply(create(mapOf("name" to value as ObjectValue))) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, created.code)
            val updated = assertThrows<BlfException> { apply(update(mapOf("name" to value))) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, updated.code)
        }
        assertEquals(emptyList<String>(), state.writes)
    }

    /** SPEC-440 Nr. 5 g): Eine Aktualisierung gegen eine andere Version ist `OBJECT_VERSION_CONFLICT`. */
    @Test
    fun `eine Aktualisierung gegen eine andere Version ist OBJECT_VERSION_CONFLICT`() {
        seed()
        val failure = assertThrows<BlfException> { apply(update(mapOf("name" to TypedValue.Text("Bo")), version = 1)) }
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
        val w = writer()
        val handle = w.open(tx, write, listOf(update(mapOf("name" to TypedValue.Text("Bo")), version = 7)))
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, assertThrows<BlfException> { w.validateVersion(handle) }.code)
    }

    /** SPEC-441 Nr. 4: Unveränderte Werte schreiben keine Version; ein inzwischen geänderter Stand ist ein Konflikt. */
    @Test
    fun `ein unveraendertes Objekt schreibt nichts und prueft den gespeicherten Stand`() {
        seed()
        val applied = apply(update(mapOf("name" to TypedValue.Text("Ada"))))
        assertFalse(applied.results.single().changed)
        assertEquals(emptyList<String>(), state.writes)
        assertEquals(emptyList<Any>(), applied.auditEvents)
        val w = writer()
        val handle = w.open(tx, write, listOf(update(mapOf("name" to TypedValue.Text("Ada")))))
        state.objects[Triple(tenant, "identity", stored.id)] = stored.copy(version = 3)
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, assertThrows<BlfException> { w.apply(handle) }.code)
    }

    /** SPEC-441 Nr. 4: `update` mit verlorenem Compare-and-Set ist `OBJECT_VERSION_CONFLICT`. */
    @Test
    fun `ein verlorenes Compare-and-Set beim Schreiben ist OBJECT_VERSION_CONFLICT`() {
        seed()
        objects = object : ObjectStore by InMemoryObjects(state) {
            override fun update(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>,
            ) = false
        }
        val failure = assertThrows<BlfException> { apply(update(mapOf("name" to TypedValue.Text("Bo")))) }
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
    }

    private fun storeFailing(violation: StoreViolation) {
        objects = object : ObjectStore by InMemoryObjects(state) {
            override fun insert(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
                equalityForms: Map<String, List<EqualityForm>>,
            ) = throw violation
        }
    }

    /** SPEC-441 Nr. 4: `UNIQUENESS_VIOLATED` nennt das Attribut des Typs, ein fremdes oder fehlendes nur den Code. */
    @Test
    fun `eine Verletzung der Eindeutigkeit nennt das deklarierte Attribut`() {
        val command = create(mapOf("name" to TypedValue.Text("Ada")))
        storeFailing(StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, "identity", "name"))
        val named = assertThrows<BlfException> { apply(command) }
        assertEquals(ErrorCode.UNIQUENESS_VIOLATED, named.code)
        assertTrue("properties.name" in named.message.orEmpty())
        storeFailing(StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, "identity", "fremd"))
        val unknown = assertThrows<BlfException> { apply(command) }
        assertEquals(ErrorCode.UNIQUENESS_VIOLATED, unknown.code)
        assertFalse("properties" in unknown.message.orEmpty())
        val violation = StoreViolation(StoreViolationCode.RELATION_INVALID, "identity")
        storeFailing(violation)
        assertSame(violation, assertThrows<StoreViolation> { apply(command) })
    }

    /** SPEC-236 Nr. 2: Jede geschriebene Version zählt ein beibehaltenes Token, je Attribut in Reihenfolge der Kennung. */
    @Test
    fun `eine geschriebene Version zaehlt jedes Token ihrer Attribute in Reihenfolge der Kennung`() {
        val tokens = Vault()
        vault = tokens
        val after = stored.copy(
            properties = mapOf(
                "phone" to PseudonymizedValue("T1.$tokenB"), "email" to PseudonymizedValue("T1.$tokenA"),
                "name" to TypedValue.Text("Ada"), "other" to PseudonymizedValue("D1.zz"),
            ),
        )
        writer().addTokenReferences(tx, after)
        assertEquals(listOf("email" to tokenA, "phone" to tokenB), tokens.added)
    }

    /** SPEC-236 Nr. 8: Ohne Tresor oder mit einer Form ohne Verweis ist die Pseudonymisierung nicht verfügbar. */
    @Test
    fun `ein Token ohne Tresor oder in unzulaessiger Form ist PSEUDONYMIZATION_UNAVAILABLE`() {
        val token = stored.copy(properties = mapOf("email" to PseudonymizedValue("T1.$tokenA")))
        assertEquals(
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> { writer().addTokenReferences(tx, token) }.code,
        )
        vault = Vault()
        for (form in listOf("T1.kurz", "X1.$tokenA", "T1.${"A".repeat(42)}B")) {
            val bad = stored.copy(properties = mapOf("email" to PseudonymizedValue(form)))
            assertEquals(
                ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                assertThrows<BlfException> { writer().addTokenReferences(tx, bad) }.code, form,
            )
        }
        writer().addTokenReferences(tx, stored)
    }

    /** SPEC-236 Nr. 8: Ein Fehler des Tresors beim Zählen wird `PSEUDONYMIZATION_UNAVAILABLE`, außer Konflikt und Raum. */
    @Test
    fun `ein Fehler des Tresors beim Zaehlen bricht die Version ab`() {
        val tokens = Vault()
        vault = tokens
        val token = stored.copy(properties = mapOf("email" to PseudonymizedValue("T1.$tokenA")))
        for (failure in listOf(IllegalStateException("x"), TransactionFailed(TransactionFailed.Kind.UNAVAILABLE))) {
            tokens.failure = failure
            assertEquals(
                ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                assertThrows<BlfException> { writer().addTokenReferences(tx, token) }.code,
            )
        }
        val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
        tokens.failure = conflict
        assertSame(conflict, assertThrows<TransactionFailed> { writer().addTokenReferences(tx, token) })
        val scope = ScopeViolation()
        tokens.failure = scope
        assertSame(scope, assertThrows<ScopeViolation> { writer().addTokenReferences(tx, token) })
    }

    /** SPEC-356 Nr. 7: Ein Quellwert gleich dem geführten bleibt als gespeicherte Form; ein anderer braucht den Tresor. */
    @Test
    fun `der Quellschutz behaelt den gespeicherten Wert bei Gleichheit und weist sonst ab`() {
        seed()
        val asked = mutableListOf<Triple<String, UUID, Pseudonymization>>()
        var verdict: Boolean? = true
        equality = PseudonymValueEquality { _, attribute, objectId, mode, storedForm, proposed ->
            asked += Triple(attribute.attributeId, objectId, mode)
            assertEquals(PseudonymizedValue("D1.abc"), storedForm)
            assertEquals(TypedValue.Text("ada@example.org"), proposed)
            verdict
        }
        val command = update(mapOf("email" to TypedValue.Text("ada@example.org")))
        val w = writer()
        val handle = w.open(tx, write, listOf(command))
        w.validate(handle)
        assertEquals(setOf("email"), w.comparedPseudonyms(handle))
        assertEquals(setOf("email"), w.unchangedPseudonyms(handle))
        assertEquals(listOf(Triple("email", stored.id, Pseudonymization.DETERMINISTIC)), asked)
        val applied = w.apply(handle)
        assertFalse(applied.results.single().changed)
        assertEquals(PseudonymizedValue("D1.abc"), state.objects.getValue(Triple(tenant, "identity", stored.id)).properties["email"])

        verdict = false
        val differing = writer().also { it.validate(it.open(tx, write, listOf(command)).also { h -> handleOf = h }) }
        assertEquals(setOf("email"), differing.comparedPseudonyms(handleOf!!))
        assertEquals(emptySet<String>(), differing.unchangedPseudonyms(handleOf!!))
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> { differing.apply(handleOf!!) }.code)

        verdict = null
        val unread = writer()
        val h = unread.open(tx, write, listOf(command))
        assertEquals(emptySet<String>(), unread.comparedPseudonyms(h))
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> { unread.apply(h) }.code)
    }

    private var handleOf: io.github.pt9912.openiam.blf.api.WriteHandle? = null

    /** SPEC-236 Nr. 7: Der Vergleich gilt allein für ein im Befehl genanntes, pseudonymisiertes Attribut mit Pseudonym. */
    @Test
    fun `der Quellschutz vergleicht nur genannte Attribute, die gespeichert pseudonymisiert sind`() {
        seed()
        val asked = mutableListOf<String>()
        equality = PseudonymValueEquality { _, attribute, _, _, _, _ -> asked += attribute.attributeId; true }
        val w = writer()
        val handle = w.open(tx, write, listOf(update(mapOf(
            "name" to TypedValue.Text("Bo"), "phone" to TypedValue.Text("123"),
        ))))
        w.validate(handle)
        assertEquals(emptyList<String>(), asked)
        assertEquals(emptySet<String>(), w.comparedPseudonyms(handle))
        val fresh = writer()
        fresh.validate(fresh.open(tx, write, listOf(create(mapOf("email" to TypedValue.Text("x"))))))
        assertEquals(emptyList<String>(), asked)
    }

    /** SPEC-440 Nr. 5: Ein Typ ohne Snapshot und ein berechnetes Attribut sind `SCHEMA_VALIDATION_FAILED`. */
    @Test
    fun `ein unbekannter Typ und ein berechnetes Attribut sind nicht schreibbar`() {
        val unknown = assertThrows<AuditableObjectWriteRejection> {
            apply(ObjectWriteChange.Create("fremd", null, mapOf("name" to TypedValue.Text("x"))))
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, unknown.code)
        val calculated = assertThrows<AuditableObjectWriteRejection> {
            apply(create(mapOf("label" to TypedValue.Text("x"))))
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, calculated.code)
        val version = assertThrows<AuditableObjectWriteRejection> {
            apply(ObjectWriteChange.Create("identity", "9", mapOf("name" to TypedValue.Text("x"))))
        }
        assertEquals(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, version.code)
        val missing = assertThrows<AuditableObjectWriteRejection> { apply(update(mapOf("name" to TypedValue.Text("x")))) }
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, missing.code)
    }

    /** SPEC-465 Nr. 1: Die Herkunft der Version nennt Urheber und das Objektereignis der Version. */
    @Test
    fun `eine geschriebene Version haelt ihre Herkunft mit Urhebern und Objektereignis fest`() {
        val recorded = mutableListOf<Triple<Long, String, ObjectVersionProvenance>>()
        provenance = object : ObjectVersionProvenanceStore {
            override fun read(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
                throughVersion: Long,
            ): List<ObjectVersionWithProvenance> = error("nicht gebraucht")

            override fun record(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
                provenance: ObjectVersionProvenance,
            ) {
                recorded += Triple(version, typeId, provenance)
            }
        }
        apply(create(mapOf("name" to TypedValue.Text("Ada"))))
        val (version, type, provenance) = recorded.single()
        assertEquals(1L, version)
        assertEquals("identity", type)
        assertEquals(causes, provenance.causes)
        assertEquals("corr-1", provenance.objectEvent?.correlationId)
        assertEquals(now, provenance.objectEvent?.occurredAt)
        assertEquals(state.outbox.single().second.eventId, provenance.objectEvent?.eventId)
    }
}
