package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandCauses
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
 * Schreibpfad des Objekts im Kern: Geltungsraum, Befehlswerte, Quellschutz bei pseudonymisierten Attributen,
 * Eindeutigkeit und Herkunft der Version.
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
    private var provenance: ObjectVersionProvenanceStore? = InMemoryObjects(state)

    private fun scopeOf(id: TenantId) = object : Transaction {
        override val scope: TransactionScope = TransactionScope.Tenant(id)
    }

    private fun writer() = EngineObjectWriter(
        objects, StubCatalog(listOf(snapshot)), OutboxEventWriter(InMemoryOutbox(state)), { now },
        { UUID(0, 100L + counter[0]++) }, null, versionProvenance = provenance, pseudonymEquality = equality,
        vault = vault, standCauses = InMemoryStandCauses(state),
    )

    private val stored = ObjectInstance(
        tenant, UUID(0, 5), "identity", "1", 2,
        mapOf("name" to TypedValue.Text("Ada"), "email" to PseudonymizedValue("D1.k1.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")),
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

    /** @spec SPEC-440 Nr. 6 k) · Gleichwertiges Schreiben nennt allein die bearbeitete Position. */
    @Test
    fun equalOrdinaryPropertyUnitesOnlyItsOwnStandWithoutVersion() {
        val uow = InMemoryUnitOfWork(state)
        val old = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val stands = InMemoryStandCauses(state)
        uow.execute(TransactionScope.Tenant(tenant)) { current ->
            val initial = stored.copy(version = 1)
            objects.insert(current, tenant, initial, causes = (initial.properties.keys + "\$id").associateWith { old })
        }
        uow.execute(TransactionScope.Tenant(tenant)) { current ->
            val result = apply(update(mapOf("name" to TypedValue.Text("Ada")), 1), current)
            assertTrue(!result.results.single().changed)
        }
        uow.execute(TransactionScope.Tenant(tenant)) { current ->
            val expected = CauseSet.of(old.origins + causes.origins, old.actors + causes.actors)
            assertEquals(expected, stands.read(current, tenant, StandKey.Position("identity", stored.id, "name"), null))
            assertEquals(old, stands.read(current, tenant, StandKey.Position("identity", stored.id, "email"), null))
            assertEquals(old, stands.read(current, tenant, StandKey.Position("identity", stored.id), null))
            assertEquals(1L, objects.find(current, tenant, "identity", stored.id, false)?.version)
        }
        assertEquals(1, state.history.size)
        assertTrue(state.outbox.isEmpty())
    }

    /** Tresor, dessen Referenzzahlen zur Transaktion gehören (`SPEC-236` Nr. 2). */
    private inner class Vault : PseudonymVault {
        val added = mutableListOf<Pair<String, String>>()
        var failure: RuntimeException? = null
            set(value) {
                field = value
                reachedFailure = false
            }
        var reachedFailure = false
            private set

        override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
            requireOwnTenant(tx, tenantId)
            requireOwnTenant(tx, context.tenantId)
            (failure as? ScopeViolation)?.let { throw it }
            val key = context to token
            state.tokenReferences[key] = state.tokenReferences.getOrDefault(key, 0) + 1
            failure?.let {
                reachedFailure = true
                throw it
            }
            added += context.attributeId to token
        }

        override fun find(tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray) =
            error("nicht gebraucht")
        override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht gebraucht")
        override fun getForUpdate(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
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

    /**
     * Eine Transaktion eines anderen Mandanten wird an jedem Einstieg mit `ScopeViolation` abgewiesen, vor jeder
     * Wirkung.
     *
     * @spec SPEC-441 Nr. 2 g) (1) ScopeViolation bei fremder Transaktion
     */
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

    /**
     * Ein Befehl nennt Klartext: Eine Form als Eingabe gibt es nicht und weist die Änderung mit
     * `SCHEMA_VALIDATION_FAILED` ab.
     *
     * @spec SPEC-235 Nr. 3
     * @spec SPEC-440 Nr. 5 h) Abweisung der unzulässigen Befehlsform vor dem Schreiben
     */
    @Test
    fun `eine Form als Befehlswert ist SCHEMA_VALIDATION_FAILED`() {
        seed()
        for (value in listOf(PseudonymizedValue("D1.k1.eA"), PseudonymizedValue("T1.$tokenA"))) {
            val created = assertThrows<BlfException> { apply(create(mapOf("name" to value))) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, created.code)
            val updated = assertThrows<BlfException> { apply(update(mapOf("name" to value))) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, updated.code)
        }
        assertEquals(emptyList<String>(), state.writes)
    }

    /**
     * Eine Aktualisierung gegen eine andere als die gespeicherte Version meldet beim Schreiben und bei der
     * vorgelagerten Versionsprüfung `OBJECT_VERSION_CONFLICT`.
     *
     * @spec SPEC-440 Nr. 3 Fehlercode bei abweichender erwarteter Version
     */
    @Test
    fun `eine Aktualisierung gegen eine andere Version ist OBJECT_VERSION_CONFLICT`() {
        seed()
        val failure = assertThrows<BlfException> { apply(update(mapOf("name" to TypedValue.Text("Bo")), version = 1)) }
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
        val w = writer()
        val handle = w.open(tx, write, listOf(update(mapOf("name" to TypedValue.Text("Bo")), version = 7)))
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, assertThrows<BlfException> { w.validateVersion(handle) }.code)
    }

    /**
     * R12: Zur Kennung liefert der Speicher die Zeile eines anderen Mandanten bzw. ein Objekt anderer Kennung. Die
     * erste gilt als nicht vorhanden, die zweite ist ein Ausfall; keine wird geschrieben.
     *
     * @spec SPEC-300 Nr. 5
     * @spec SPEC-441 Nr. 1 a) Objekt anderer Kennung am Schreibpfad
     */
    @Test
    fun `der Schreibpfad verwirft die Zeile eines anderen Mandanten und ein Objekt anderer Kennung`() {
        seed()
        for ((answer, expected) in listOf(
            stored.copy(tenantId = TenantId("b")) to ErrorCode.OBJECT_NOT_FOUND,
            stored.copy(id = UUID(0, 6)) to ErrorCode.PERSISTENCE_UNAVAILABLE,
        )) {
            objects = object : ObjectStore by InMemoryObjects(state) {
                override fun find(
                    tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
                ) = answer
            }
            val failure = assertThrows<BlfException> { apply(update(mapOf("name" to TypedValue.Text("Bo")))) }
            assertEquals(expected, failure.code)
        }
        assertEquals(emptyList<String>(), state.writes)
    }

    /**
     * Unveränderte Werte liefern `changed` falsch, ohne Schreibaufruf und ohne Audit-Ereignis im Ergebnis. Die
     * Wiederprüfung des vorbereiteten Schreibvorgangs meldet bei inzwischen anderer Version `OBJECT_VERSION_CONFLICT`.
     *
     * @spec SPEC-440 Nr. 6 a) Unveränderte Werte und Nr. 3 Fehlercode bei Wiederprüfung
     */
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

    /**
     * Ein `false` von `ObjectStore.update` wird als `OBJECT_VERSION_CONFLICT` gemeldet.
     *
     * @spec SPEC-440 Nr. 3 Fehlercode bei einem Objektversionskonflikt
     */
    @Test
    fun `ein verlorenes Compare-and-Set beim Schreiben ist OBJECT_VERSION_CONFLICT`() {
        seed()
        objects = object : ObjectStore by InMemoryObjects(state) {
            override fun update(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>,
                writtenProperties: Map<String, ObjectValue?>,
                causes: StandCauses,
            ) = false
        }
        val failure = assertThrows<BlfException> { apply(update(mapOf("name" to TypedValue.Text("Bo")))) }
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
    }

    /** Das Speicherdouble meldet die vorgegebene Verletzung beim Einfügen. */
    private fun storeFailing(violation: StoreViolation) {
        objects = object : ObjectStore by InMemoryObjects(state) {
            override fun insert(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
                equalityForms: Map<String, List<EqualityForm>>,
                causes: StandCauses,
            ) = throw violation
        }
    }

    /**
     * Eine verletzte Eindeutigkeit des Speichers wird `UNIQUENESS_VIOLATED`; die Meldung nennt das Attribut.
     *
     * @spec SPEC-440 Nr. 3 Fehlercode bei verletzter Eindeutigkeit
     */
    @Test
    fun `eine Verletzung der Eindeutigkeit nennt das deklarierte Attribut`() {
        val command = create(mapOf("name" to TypedValue.Text("Ada")))
        storeFailing(StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, "identity", "name"))
        val named = assertThrows<BlfException> { apply(command) }
        assertEquals(ErrorCode.UNIQUENESS_VIOLATED, named.code)
        assertTrue("name" in named.message.orEmpty())
    }

    /**
     * Jede geschriebene Version zählt jedes Token ihrer Attribute im Tresor (`refCount` zählt die gespeicherten
     * Versionen); eine deterministische Form hat kein Token. Die Reihenfolge der Zählungen legt die Spezifikation nicht
     * fest, der Fall vergleicht sie sortiert.
     *
     * @spec SPEC-236 Nr. 2
     */
    @Test
    fun `eine geschriebene Version zaehlt jedes Token ihrer Attribute`() {
        val tokens = Vault()
        vault = tokens
        val after = stored.copy(
            properties = mapOf(
                "phone" to PseudonymizedValue("T1.$tokenB"), "email" to PseudonymizedValue("T1.$tokenA"),
                "name" to TypedValue.Text("Ada"), "other" to PseudonymizedValue("D1.k1.BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBE"),
            ),
        )
        writer().addTokenReferences(tx, after)
        assertEquals(listOf("email" to tokenA, "phone" to tokenB), tokens.added.sortedBy { it.first })
    }

    /**
     * Ohne Tresor kann eine Version mit einem Token nicht geschrieben werden: `PSEUDONYMIZATION_UNAVAILABLE`.
     *
     * @spec SPEC-235 Nr. 4
     */
    @Test
    fun `ein Token ohne Tresor ist PSEUDONYMIZATION_UNAVAILABLE, eine deterministische Form zaehlt nicht`() {
        val token = stored.copy(properties = mapOf("email" to PseudonymizedValue("T1.$tokenA")))
        assertEquals(
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> { writer().addTokenReferences(tx, token) }.code,
        )
        vault = Vault()
        writer().addTokenReferences(tx, stored)
    }

    /**
     * Scheitert das Zählen des beibehaltenen Tokens, erhält die Transaktion die alte Version, Historie, Referenzzahl
     * und Outbox. Ein Geltungsraumfehler am Tresor erreicht den Aufrufer als `ScopeViolation`.
     *
     * @spec SPEC-236 Nr. 2 und Nr. 5 c) Satz 2
     * @spec SPEC-440 Nr. 5 Rücknahme der Objektänderung nach dem Tresorfehler
     * @spec SPEC-441 Nr. 2 a) und g)
     */
    @Test
    fun `ein gescheitertes Zaehlen im Tresor bricht die Version ab`() {
        val tokens = Vault()
        vault = tokens
        val persisted = stored.copy(properties = stored.properties + ("phone" to PseudonymizedValue("T1.$tokenA")))
        val key = Triple(tenant, persisted.typeId, persisted.id)
        state.objects[key] = persisted
        state.history += tenant to persisted
        state.tokenReferences[AttributeContext(tenant, persisted.typeId, "phone") to tokenA] = 1
        val before = state.snapshot()
        val uow = InMemoryUnitOfWork(state)
        val change = update(mapOf("name" to TypedValue.Text("Berta")))
        val failures = listOf(
            IllegalStateException("x"), TransactionFailed(TransactionFailed.Kind.UNAVAILABLE),
            TransactionFailed(TransactionFailed.Kind.CONFLICT),
        )
        for (failure in failures) {
            tokens.failure = failure
            assertThrows<Exception> { uow.execute(TransactionScope.Tenant(tenant)) { apply(change, it) } }
            assertTrue(tokens.reachedFailure)
            assertEquals(persisted, state.objects[key])
            assertEquals(before.history, state.history)
            assertEquals(before.tokenReferences, state.tokenReferences)
            assertEquals(before.outbox, state.outbox)
        }
        val scope = ScopeViolation()
        tokens.failure = scope
        assertSame(scope, assertThrows<ScopeViolation> {
            uow.execute(TransactionScope.Tenant(tenant)) { apply(change, it) }
        })
    }

    /**
     * Der gleiche geführte Wert behält die gespeicherte Form und schreibt eine neue Version. Ein anderer oder ein
     * vom Wächter nicht geführter Wert braucht die Pseudonymisierung und endet ohne sie mit
     * `PSEUDONYMIZATION_UNAVAILABLE`.
     *
     * @spec SPEC-356 Nr. 7
     * @spec SPEC-366 Nr. 1 a) fehlender Vergleich
     */
    @Test
    fun `der Quellschutz behaelt den gespeicherten Wert bei Gleichheit und weist sonst ab`() {
        seed()
        val asked = mutableListOf<Triple<String, UUID, Pseudonymization>>()
        var verdict: Boolean? = true
        equality = PseudonymValueEquality { tx, attribute, objectId, mode, storedForm, proposed ->
            requireOwnTenant(tx, attribute.tenantId)
            asked += Triple(attribute.attributeId, objectId, mode)
            assertEquals(PseudonymizedValue("D1.k1.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"), storedForm)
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
        assertTrue(applied.results.single().changed)
        assertEquals(PseudonymizedValue("D1.k1.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"), state.objects.getValue(Triple(tenant, "identity", stored.id)).properties["email"])

        seed()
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

    /**
     * Verglichen werden allein im Befehl genannte, pseudonymisierte Attribute mit gespeichertem Pseudonym; eine Anlage
     * und Klartextattribute fragen nichts.
     *
     * @spec SPEC-356 Nr. 7
     */
    @Test
    fun `der Quellschutz vergleicht nur genannte Attribute, die gespeichert pseudonymisiert sind`() {
        seed()
        val asked = mutableListOf<String>()
        equality = PseudonymValueEquality { tx, attribute, _, _, _, _ ->
            requireOwnTenant(tx, attribute.tenantId)
            asked += attribute.attributeId
            true
        }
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

    /**
     * Ein unbekannter Typ und ein berechnetes Attribut im Befehl sind `SCHEMA_VALIDATION_FAILED`, eine andere
     * `schemaVersion` `UNSUPPORTED_CONTRACT_VERSION`, ein fehlendes Objekt `OBJECT_NOT_FOUND`.
     *
     * @spec SPEC-440 Nr. 3
     */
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

    /** @spec SPEC-441 Nr. 4 f) (3) Der fehlende Herkunftsport beendet die Versionsschreibung vor der ersten Wirkung. */
    @Test
    fun `eine neue Version braucht den Herkunftsport vor dem Schreiben`() {
        provenance = null
        val error = assertThrows<BlfException> { apply(create(mapOf("name" to TypedValue.Text("Probe")))) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, error.code)
        assertTrue(state.objects.isEmpty())
        assertTrue(state.history.isEmpty())
        assertTrue(state.outbox.isEmpty())
    }

    /**
     * Eine geschriebene Version trägt ihre Urheber und das Objektereignis (Kennung, Zeitpunkt, Korrelation) als
     * Herkunft.
     *
     * @spec SPEC-440 Nr. 5 l) Objektereignis zur Version
     * @spec SPEC-441 Nr. 4 f)
     */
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
                requireOwnTenant(tx, tenantId)
                recorded += Triple(version, typeId, provenance)
            }
        }
        apply(create(mapOf("name" to TypedValue.Text("Ada"))))
        val (version, type, provenance) = recorded.single()
        assertEquals(1L, version)
        assertEquals(setOf("name"), provenance.changedAttributeIds)
        assertEquals("identity", type)
        assertEquals(causes, provenance.causes)
        assertEquals("corr-1", provenance.objectEvent?.correlationId)
        assertEquals(now, provenance.objectEvent?.occurredAt)
        assertEquals(state.outbox.single().second.eventId, provenance.objectEvent?.eventId)
        apply(create(emptyMap()))
        assertEquals(emptySet<String>(), recorded.last().third.changedAttributeIds)
        seed()
        val storedRows = objects
        val indexChanges = mutableListOf<Map<String, List<EqualityForm>>>()
        objects = object : ObjectStore by storedRows {
            override fun update(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>,
                writtenProperties: Map<String, ObjectValue?>,
                causes: StandCauses,
            ): Boolean {
                indexChanges += equalityForms
                return storedRows.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
            }
        }
        val removed = apply(update(mapOf("email" to null, "name" to TypedValue.Text("Ada"))))
        assertEquals(mapOf("email" to emptyList<EqualityForm>()), indexChanges.single())
        assertTrue(removed.results.single().changed)
        assertEquals(setOf("email"), recorded.last().third.changedAttributeIds)
        val count = recorded.size
        val same = apply(update(mapOf("name" to TypedValue.Text("Ada")), version = 3))
        assertFalse(same.results.single().changed)
        assertEquals(count, recorded.size)
        val repeatedRemoval = apply(update(mapOf("email" to null), version = 3))
        assertTrue(repeatedRemoval.results.single().changed)
        assertEquals(4L, recorded.last().first)
        assertEquals(setOf("email"), recorded.last().third.changedAttributeIds)
        assertFalse("email" in state.objects.getValue(Triple(tenant, "identity", stored.id)).properties)
        assertEquals(emptyMap<String, List<EqualityForm>>(), indexChanges.last())
        val omitted = apply(update(emptyMap(), version = 4))
        assertFalse(omitted.results.single().changed)
        assertEquals(count + 1, recorded.size)
    }
}
