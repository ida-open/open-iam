package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.RemovedRelation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ArchiveDeletionReplay
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeletionLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryInstallationManifestStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Wirkung eines Löschprotokolleintrags an der Objektkomponente mit den Speichern im Speicher und neutralen Typen. */
class ArchiveDeletionReplayTest {
    private val fixture = ObjectPortKernelFixture().apply {
        for (type in listOf("tool", "badge", "shelf")) declareType(type, setOf("name"))
        declareRelation(RelationDeclaration("badge_of", "badge", "tool"))
        declareRelation(RelationDeclaration("ahead_of", "tool", "tool"))
        declareRelation(RelationDeclaration("stored_in", "tool", "shelf"))
    }
    private val tenant = TenantId("replay-a")
    private val other = TenantId("replay-b")
    private val state = fixture.state
    private val tenants = MemoryTenantRegistry(null)
    private val archive = MemoryDeletionLog(null)
    private val deletedAt = Instant.parse("2026-02-03T04:05:06Z")
    private val types = setOf("tool", "badge", "shelf")
    private val rights = ObjectRights(readTypes = types, create = types,
        createRelation = setOf("badge_of", "ahead_of", "stored_in"))
    private val module = Module()
    private val tool = UUID.randomUUID()
    private val badge = UUID.randomUUID()
    private val neighbour = UUID.randomUUID()
    private val shelf = UUID.randomUUID()
    private val looseBadge = UUID.randomUUID()

    init {
        for (id in listOf(tenant, other)) {
            fixture.unitOfWork.execute(TransactionScope.Installation) { tx ->
                tenants.insert(tx, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            seed(id)
        }
        fixture.setReady(false)
    }

    /**
     * @spec SPEC-125 g) (4), (7) und (9) · genannte und übrige Relationen, Nebenobjekt, ein Satz Ereignisse, Delta danach
     * @spec SPEC-440 Nr. 6 i) (3) · `ownAudit` ersetzt das Ereignis der Object-Komponente
     * @spec SPEC-440 Nr. 6 b) `actor` beim Anwenden des Löschprotokolls
     */
    @Test
    fun `Ein Eintrag entfernt Objekt Nebenobjekt und Relationen mit einem Satz Folgen allein im Mandanten`() {
        val before = state.snapshot()
        archive.append(DeletionEntry(tenant, tool, deletedAt))

        replay().apply(tenant)

        assertEquals(setOf(neighbour, shelf, looseBadge), state.objects.values.filter { it.tenantId == tenant }.map { it.id }.toSet())
        assertEquals(emptyList<UUID>(), state.relations.values.filter { it.tenantId == tenant }.map { it.relationId })
        assertEquals(before.objects.filterKeys { it.first == other }, state.objects.filterKeys { it.first == other })
        assertEquals(before.relations.filterKeys { it.first == other }, state.relations.filterKeys { it.first == other })
        val audit = state.audit.drop(before.audit.size)
        assertEquals(
            listOf("SHELF_LEFT" to "tool", "RELATION_DELETE" to "badge_of", "RELATION_DELETE" to "ahead_of",
                "OBJECT_DELETE" to "badge", "OBJECT_DELETE" to "tool", "CAUSES_UNKNOWN" to "tool"),
            audit.map { it.action to it.objectRef.typeId },
        )
        assertEquals(setOf(Actor("system", "bootstrap")), audit.map { it.actor }.toSet())
        val correlation = audit.map { it.correlationId }.toSet().single()
        assertEquals(listOf(correlation), module.applied.map { it.correlationId })
        val events = state.outbox.filterNot { it in before.outbox }
        assertEquals(listOf("RelationChanged.v2", "RelationChanged.v2", "ObjectChanged.v2", "RelationChanged.v2", "ObjectChanged.v2"),
            events.map { it.type })
        val causes = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
        assertEquals(setOf(causes), events.map { it.causes }.toSet())
        assertTrue(events.all { "\"$correlation\"" in it.body })
        val applied = module.applied.single()
        assertEquals(causes, applied.causes)
        assertEquals(setOf("badge" to badge, "tool" to tool),
            applied.change.objects.map { checkNotNull(it.before) }.map { it.typeId to it.id }.toSet())
        assertTrue(applied.change.objects.all { it.after == null })
        assertEquals(setOf(badgeOf, storedIn, RelationRef("ahead_of", neighbour, tool)),
            applied.change.removedRelations.toSet())
        assertEquals(emptySet<UUID>(), applied.remaining)
    }

    /** @spec SPEC-125 g) (7) · ein angewandter Eintrag bleibt in jeder folgenden Initialisierung ohne Wirkung. */
    @Test
    fun `Eine Wiederholung schreibt nichts`() {
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        replay().apply(tenant)
        val once = state.snapshot()

        replay().apply(tenant)

        assertEquals(once, state.snapshot())
        assertEquals(1, module.applied.size)
    }

    /** @spec SPEC-125 g) (7) und (9) · Ausnahme, Vertragsrand und Auditfehler rollen den ganzen Eintrag zurück. */
    @Test
    fun `Jeder Fehler nimmt den Eintrag vollständig zurück und der nächste Start wendet ihn einmal an`() {
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        val before = state.snapshot()
        val complete = module.effect
        val broken: Map<String, () -> RemovalEffect> = mapOf(
            "Ausnahme" to { error("Teilnehmer") },
            "fremder Mandant" to { complete().let { it.copy(auditEvents = it.auditEvents.map { a -> a.copy(tenantId = other) }) } },
            "fremde Korrelation" to { complete().let { it.copy(auditEvents = it.auditEvents.map { a -> a.copy(correlationId = "x") }) } },
            "eigener Handelnder" to {
                complete().let { it.copy(auditEvents = it.auditEvents.map { a -> a.copy(actor = Actor("system", "worker")) }) }
            },
            "Objekt fehlt" to { complete().copy(objects = listOf(MutationObjectReference("badge", UUID.randomUUID()))) },
            "unverbundenes Objekt" to {
                complete().let { it.copy(objects = it.objects + MutationObjectReference("badge", looseBadge)) }
            },
            "Objekt ohne genannte Relation" to { complete().copy(relations = emptyList()) },
            "Relation fehlt" to {
                complete().let { it.copy(relations = it.relations + RemovedRelation(RelationRef("ahead_of", tool, shelf), false)) }
            },
        )
        for ((name, effect) in broken) {
            module.effect = effect
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE,
                assertThrows<InitializationFailed>(name) { replay().apply(tenant) }.code, name)
            assertEquals(before, state.snapshot(), name)
        }
        module.effect = complete
        module.failApplied = IllegalStateException("Folge")
        assertThrows<InitializationFailed> { replay().apply(tenant) }
        assertEquals(before, state.snapshot())
        module.failApplied = null
        fixture.audit.failWith = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        assertThrows<InitializationFailed> { replay().apply(tenant) }
        assertEquals(before, state.snapshot())
        fixture.audit.failWith = null

        module.applied.clear()
        replay().apply(tenant)

        assertEquals(1, module.applied.size)
        assertEquals(1, state.audit.count { it.action == "CAUSES_UNKNOWN" })
    }

    /** @spec SPEC-125 g) (7) · `CONFLICT` wiederholt den Eintrag von vorn, die verworfene Fassung hinterlässt nichts. */
    @Test
    fun `Ein Konflikt wiederholt den Eintrag mit genau einem Satz Ereignisse`() {
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        module.conflictsOnApplied = 1

        replay().apply(tenant)

        assertEquals(2, module.applied.size)
        assertEquals(1, state.audit.count { it.action == "CAUSES_UNKNOWN" })
        assertEquals(1, state.audit.count { it.action == "SHELF_LEFT" })
    }

    /** @spec SPEC-441 Nr. 2 e) · einmaliger `CONFLICT` beim Sperren des Modulverzeichnisses in der Wiederanwendung */
    @Test
    fun `Ein einmaliger Konflikt am Modulverzeichnis wiederholt den Eintrag und wendet ihn einmal an`() {
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        val manifest = FailingManifest(1) { TransactionFailed(TransactionFailed.Kind.CONFLICT) }

        replay(manifest = manifest).apply(tenant)

        assertEquals(2, manifest.reads)
        assertEquals(1, module.applied.size)
        assertEquals(1, state.audit.count { it.action == "CAUSES_UNKNOWN" })
    }

    /**
     * Ein Fehler der Transaktion ist `PERSISTENCE_UNAVAILABLE`, bei `CONFLICT` nach allen Läufen; ein nicht lesbarer
     * Bestand bleibt `PORT_NOT_CONFIGURED` mit dem Verzeichnis und dem Mandanten.
     *
     * @spec SPEC-441 Nr. 2 e) Ende bei `UNAVAILABLE` und nach dem letzten Lauf mit `CONFLICT`
     * @spec SPEC-125 g) (8) nicht lesbares Modulverzeichnis in der Transaktion des Eintrags
     */
    @Test
    fun `Ein dauernder Fehler am Modulverzeichnis beendet die Wiederanwendung ohne Wirkung`() {
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        val before = state.snapshot()
        for ((failure, reads, expected) in listOf(
            Triple(TransactionFailed(TransactionFailed.Kind.CONFLICT), ObjectComponent.TRANSACTION_MAX_ATTEMPTS,
                Triple(ErrorCode.PERSISTENCE_UNAVAILABLE, null, null)),
            Triple(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE), 1,
                Triple(ErrorCode.PERSISTENCE_UNAVAILABLE, null, null)),
            Triple(ManifestUnreadable(IllegalStateException("Eintrag doppelt")), 1,
                Triple(ErrorCode.PORT_NOT_CONFIGURED, "blf_installation_module", tenant)),
        )) {
            val manifest = FailingManifest(Int.MAX_VALUE) { failure }
            val ended = assertThrows<InitializationFailed>("$failure") { replay(manifest = manifest).apply(tenant) }
            assertEquals(expected, Triple(ended.code, ended.port, ended.tenantId), "$failure")
            assertEquals(reads, manifest.reads, "$failure")
            assertEquals(before, state.snapshot(), "$failure")
        }
    }

    /**
     * R12: Das Objekt des Eintrags bzw. das Nebenobjekt fehlt beim ersten Lesen unter der Sperre. Der Eintrag beginnt
     * von vorn und wirkt einmal.
     *
     * @spec SPEC-441 Nr. 1 b) Wiederholung bei fehlendem Objekt in der Wiederanwendung
     */
    @Test
    fun `Ein einmal fehlendes Objekt wiederholt den Eintrag`() {
        for ((id, missing) in listOf(tenant to "tool", other to "badge")) {
            archive.append(DeletionEntry(id, tool, deletedAt))
            var lost = 0
            val store = object : ObjectStore by fixture.storage {
                override fun find(
                    tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
                ) = if (lost == 0 && typeId == missing && forUpdate) null.also { lost++ }
                    else fixture.storage.find(tx, tenantId, typeId, objectId, forUpdate)
            }
            module.applied.clear()

            replay(objects = store).apply(id)

            assertEquals(1 to 1, lost to module.applied.size, missing)
            assertEquals(1, state.audit.count { it.tenantId == id && it.action == "CAUSES_UNKNOWN" })
        }
    }

    /**
     * Nennt die Vorablesung einen anderen Typ als die Lesung unter der Sperre oder entfernt das Löschen keine Zeile,
     * beginnt der Eintrag von vorn und wirkt einmal.
     *
     * @spec SPEC-125 g) (7) Wiederholung bei abweichendem Typ und nicht gelöschter Zeile
     */
    @Test
    fun `Ein geänderter Typ und ein erfolgloses Löschen wiederholen den Eintrag`() {
        for ((id, deviation) in listOf(tenant to "typeOf", other to "delete")) {
            archive.append(DeletionEntry(id, tool, deletedAt))
            var deviations = 0
            fun once(place: String) = (place == deviation && deviations == 0).also { if (it) deviations++ }
            val store = object : ObjectStore by fixture.storage {
                override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
                    if (once("typeOf")) "badge" else fixture.storage.typeOf(tx, tenantId, objectId)

                override fun delete(
                    tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
                ) = !once("delete") && fixture.storage.delete(tx, tenantId, typeId, objectId, expectedVersion)
            }
            module.applied.clear()

            replay(objects = store).apply(id)

            assertEquals(1 to 1, deviations to module.applied.size, deviation)
            assertEquals(1, state.audit.count { it.tenantId == id && it.action == "CAUSES_UNKNOWN" }, deviation)
        }
    }

    /** @spec SPEC-125 g) (7), SPEC-428 Nr. 5 · das Bestehen entscheidet sich unter der Sperre, nicht an der Vorablesung. */
    @Test
    fun `Eine zweite Initialisierung nach der Vorablesung lässt genau einen Satz Ereignisse`() {
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        var interposed = false
        val overtaken = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                val result = fixture.unitOfWork.execute(scope, work)
                if (!interposed) {
                    interposed = true
                    replay().apply(tenant)
                }
                return result
            }
        }

        replay(overtaken).apply(tenant)

        assertTrue(interposed)
        assertEquals(1, module.applied.size)
        assertEquals(1, state.audit.count { it.action == "CAUSES_UNKNOWN" })
        assertEquals(1, state.audit.count { it.action == "OBJECT_DELETE" && it.objectRef.typeId == "tool" })
    }

    /** @spec SPEC-441 Nr. 4 e), SPEC-411 Nr. 2 · ein im Löschprotokoll bestätigter Eintrag wird nicht erneut ausstehend. */
    @Test
    fun `Ein bereits bestätigter Protokolleintrag bleibt bestätigt und ein neuer steht mit seinem Zeitpunkt aus`() {
        val first = DeletionEntry(tenant, tool, deletedAt.minusSeconds(60))
        fixture.inTenant(tenant) { tx ->
            fixture.storage.recordDeletion(tx, tenant, first)
            fixture.storage.confirmArchived(tx, tenant, first)
        }
        archive.append(DeletionEntry(tenant, tool, deletedAt))
        archive.append(DeletionEntry(other, tool, deletedAt))

        replay().apply(tenant)
        replay().apply(other)

        assertEquals(listOf(DeletionEntry(tenant, badge, deletedAt)), pending(tenant))
        assertEquals(setOf(DeletionEntry(other, badge, deletedAt), DeletionEntry(other, tool, deletedAt)), pending(other).toSet())
    }

    private fun pending(id: TenantId) = fixture.inTenant(id) { tx -> fixture.storage.pendingDeletions(tx, id, 10) }

    private fun replay(
        work: UnitOfWork = fixture.unitOfWork, objects: ObjectStore = fixture.storage,
        manifest: InstallationManifestStore = MemoryInstallationManifestStore(RecordDeclarations.load(), emptyList()),
    ): ArchiveDeletionReplay {
        val registry = ModuleRegistry(fixture.unitOfWork, manifest, emptyList())
        registry.register()
        val snapshots = types.map { checkNotNull(fixture.snapshot(it)) }
        return ArchiveDeletionReplay(archive, fixture.bindComponent(listOf(module), work = work, objects = objects),
            registry, tenants, snapshots, null)
    }

    private fun seed(id: TenantId) {
        val context = fixture.principal(id, "setup", rights)
        val name = mapOf("name" to TypedValue.Text("n"))
        for ((type, objectId) in listOf("tool" to tool, "badge" to badge, "tool" to neighbour, "shelf" to shelf,
            "badge" to looseBadge)) {
            fixture.nextIds(objectId)
            assertEquals(objectId, fixture.component.create(context, ObjectCreation("o-$objectId", type, name)).objectId)
        }
        fixture.component.createRelation(context, RelationCreation("r-badge", "badge_of", badge, tool))
        fixture.component.createRelation(context, RelationCreation("r-ahead", "ahead_of", neighbour, tool))
        fixture.component.createRelation(context, RelationCreation("r-shelf", "stored_in", tool, shelf))
    }

    private val badgeOf get() = RelationRef("badge_of", badge, tool)
    private val storedIn get() = RelationRef("stored_in", tool, shelf)

    private class Applied(
        val change: MutationChange, val causes: CauseSet, val correlationId: String, val remaining: Set<UUID>,
    )

    /** Das Modulverzeichnis scheitert bei den ersten [failures] Lesungen mit [failure]. */
    private class FailingManifest(private val failures: Int, private val failure: () -> RuntimeException) :
        InstallationManifestStore by MemoryInstallationManifestStore(RecordDeclarations.load(), emptyList()) {
        private val readable = MemoryInstallationManifestStore(RecordDeclarations.load(), emptyList())
        var reads = 0
            private set

        override fun read(tx: Transaction): InstallationManifestRead {
            if (reads++ < failures) throw failure()
            return readable.read(tx)
        }
    }

    /** Führt `badge` mit und erfasst das Verlassen des Regals mit eigenem Ereignis. */
    private inner class Module : MutationParticipant {
        val applied = mutableListOf<Applied>()
        var failApplied: RuntimeException? = null
        var conflictsOnApplied = 0
        private var call: Triple<TenantId, UUID, String>? = null
        var effect: () -> RemovalEffect = {
            val (id, objectId, correlationId) = checkNotNull(call)
            RemovalEffect(
                objects = listOf(MutationObjectReference("badge", badge)),
                relations = listOf(RemovedRelation(badgeOf, false), RemovedRelation(storedIn, true)),
                auditEvents = listOf(AuditEventDraft(id, UUID.randomUUID(), Actor("system", "bootstrap"), "SHELF_LEFT",
                    ObjectRef("OBJECT", "tool", objectId.toString(), null), Instant.EPOCH, correlationId, "EXECUTED")),
            )
        }

        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

        override fun replayDeletion(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
            causes: CauseSet, correlationId: String,
        ): RemovalEffect {
            call = Triple(tenantId, objectId, correlationId)
            return effect()
        }

        override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
            val remaining = listOf("tool" to tool, "badge" to badge)
                .mapNotNull { (type, id) -> fixture.storage.find(tx, tenantId, type, id, false)?.id }.toSet()
            applied += Applied(change, causes, correlationId, remaining)
            failApplied?.let { throw it }
            if (conflictsOnApplied-- > 0) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }
}
