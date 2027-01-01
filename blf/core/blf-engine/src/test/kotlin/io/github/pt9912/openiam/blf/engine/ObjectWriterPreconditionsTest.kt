package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Abgewiesene Aufrufe von [EngineObjectWriter]: Speicher, Herkunft, Katalog und Ereignisse zeichnen jeden Aufruf
 * auf. Der Attributwert und die Kennungen der Aufrufe stehen in keinem Text.
 *
 * Grenze des Baustands sind die Abweisungen mehrerer Änderungen (Träger slice-770) und von `NONE` auf den Wegen, die es
 * zulassen (Träger slice-705).
 *
 * @spec SPEC-440 Nr. 6 b) leere Änderungsmenge, leeres `actors`, fremdes und verwendetes Handle vor jedem Datenzugriff
 */
internal class ObjectWriterPreconditionsTest {
    private val tenant = TenantId("geheimer-mandant")
    private val state = InMemoryState().apply { tenants += tenant }
    private val tx = object : Transaction { override val scope: TransactionScope = TransactionScope.Tenant(tenant) }
    private val accesses = mutableListOf<String>()

    /** [target] mit Aufzeichnung jedes Aufrufs in [accesses]. */
    private inline fun <reified T : Any> recorded(target: T): T = T::class.java.cast(
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, arguments ->
            accesses += "${T::class.java.simpleName}.${method.name}"
            try {
                method.invoke(target, *(arguments ?: emptyArray()))
            } catch (failure: InvocationTargetException) {
                throw failure.targetException
            }
        },
    )

    private val snapshot = SchemaSnapshot("note", "1", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private val catalog = recorded<CatalogView>(StubCatalog(listOf(snapshot)))
    private val memory = InMemoryObjects(state)
    private val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { _, _ -> accesses += "Modell"; null },
        { _, _ -> accesses += "Abbildungen"; RecalculationRights(null, emptyMap()) },
        object : RightsChangeGuard {
            override fun open(tx: Transaction, tenantId: TenantId) = error("nicht gebraucht")
            override fun check(
                tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
            ) = error("nicht gebraucht")
        },
    )

    private fun writer() = EngineObjectWriter(
        recorded<ObjectStore>(memory), catalog, recorded<EventWriter>(OutboxEventWriter(InMemoryOutbox(state))),
        { Instant.EPOCH }, UUID::randomUUID, null, versionProvenance = recorded<ObjectVersionProvenanceStore>(memory),
        rights = rights, standCauses = recorded<StandCauseStore>(InMemoryStandCauses(state)),
    )

    private val writer = writer()
    private val stored = state.seed(
        ObjectInstance(tenant, UUID(0, 7), "note", "1", 1, mapOf("title" to TypedValue.Text("alt"))),
    )
    private val actor = ActorRecord("https://idp.example", "geheimer-principal")
    private val write = WriteContext(
        tenant, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor)), listOf(actor), "geheime-korrelation",
        WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
    )
    private val create = ObjectWriteChange.Create("note", "1", mapOf("title" to TypedValue.Text("geheimer-wert")))
    private val update = ObjectWriteChange.Update("note", stored.id, 1, "1", create.properties)

    /** Allein die Ausnahme des JDK mit dem Text der Bedingung, ohne Ursache, Zugriff und Wirkung. */
    private fun violated(text: String, call: () -> Any?) {
        val before = state.snapshot()
        accesses.clear()
        val failure = assertThrows<IllegalArgumentException>(text) { call() }
        assertEquals(listOf(IllegalArgumentException::class.java, text, null),
            listOf(failure.javaClass, failure.message, failure.cause))
        assertEquals(emptyList<String>(), accesses, text)
        assertEquals(listOf<Any>(before.objects, before.history, before.outbox, before.audit, before.standCauses),
            listOf<Any>(state.objects, state.history, state.outbox, state.audit, state.standCauses), text)
    }

    /**
     * Eine leere Änderungsmenge ist eine verletzte Vorbedingung. Dass [EngineObjectWriter.prepare] und `open` auch
     * mehrere Änderungen abweisen, ist Grenze des Baustands, Träger slice-770.
     */
    @Test
    fun `keine und mehr als eine Aenderung weist der Schreiber ab`() {
        for (changes in listOf(emptyList(), listOf(create, update), listOf(update, update))) {
            violated(ONE_CHANGE) { writer.prepare(tx, tenant, changes) }
            violated(ONE_CHANGE) { writer.open(tx, write, changes) }
        }
    }

    /**
     * Ein leeres `actors` ist auf jedem Weg eine verletzte Vorbedingung. Dass der Schreiber `NONE` auch dort abweist,
     * wo es zulässig ist, ist Grenze des Baustands, Träger slice-705.
     */
    @Test
    fun `leeres actors und NONE weist der Schreiber ab`() {
        for (change in listOf(create, update)) for (path in WritePath.entries) {
            violated("Ein Schreibvorgang nennt mindestens einen Handelnden") {
                writer.open(tx, write.copy(actors = emptyList(), path = path), listOf(change))
            }
            violated("Der Objektpfad wendet die Validierungen an") {
                writer.open(tx, write.copy(validations = WriteValidations.NONE, path = path), listOf(change))
            }
        }
    }

    /** Ein Handle gilt beim Schreiber und im Faden, die es öffneten, und für genau ein `apply`. */
    @Test
    fun `fremdes und verwendetes Handle sind eine verletzte Vorbedingung`() {
        val foreign = writer().open(tx, write, listOf(update))
        violated(FOREIGN) { writer.apply(foreign) }
        violated(FOREIGN) { writer.apply(object : WriteHandle { override val before: ObjectInstance? = null }) }

        val handle = writer.open(tx, write, listOf(update))
        violated("Schreibhandle gehört zum öffnenden Thread") {
            var failure: Throwable? = null
            Thread { failure = runCatching { writer.apply(handle) }.exceptionOrNull() }.apply { start() }.join()
            throw checkNotNull(failure)
        }
        assertEquals(2L, writer.apply(handle).results.single().result.version)
        violated("Schreibhandle wurde bereits verwendet") { writer.apply(handle) }

        val same = writer.open(tx, write, listOf(update.copy(expectedVersion = 2)))
        writer.apply(same)
        violated("Schreibhandle wurde bereits verwendet") { writer.apply(same) }
    }

    private companion object {
        const val ONE_CHANGE = "Der Objektpfad schreibt je Aufruf genau eine Änderung"
        const val FOREIGN = "Schreibhandle gehört zum öffnenden Writer"
    }
}
