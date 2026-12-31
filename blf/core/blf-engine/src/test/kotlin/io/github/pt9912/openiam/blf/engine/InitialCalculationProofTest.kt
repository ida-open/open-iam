package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.rules.AttributeRef
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class InitialCalculationProofTest : RecalculationFixture() {
    private val creator = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada")))
    private val foreign = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "grace")))
    private val stored = ObjectInstance(a, UUID(0, 1), "identity", "", 1, names("Ada", "Lovelace"))
    private val version = RuleVersion("anzeige", "1.0.0")
    private val job = RecalculationJob(
        a, UUID(0, 2), stored.id, stored.typeId, version, stored.id, 1, creator,
        RecalculationStatus.IN_PROGRESS, 1, now, 1, now.plusSeconds(5),
    )
    private val event = UUID(0, 3)
    private val creation = OpenInputCause(
        a, event, stored.id, null, null, null, stored.id, 1, event, creator, listOf(job.jobId),
    )
    private val given = creation.copy(attributeId = "given_name")
    private val family = creation.copy(attributeId = "family_name")
    private var open = listOf(creation, given, family)
    private var trace: OutboxTrace? = OutboxTrace(event, now, creator, null, null)
    private var block: RecalculationBlock? = null
    private val active = catalog.activate(a, anzeige)
    private val provenance = object : RecalculationStore by jobs {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
            requireOwnTenant(tx, tenantId)
            return open.filter { it.tenantId == tenantId && it.objectId in objectIds }
        }
    }
    private val outbox = object : OutboxStore by UnusedOutbox {
        override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? {
            requireOwnTenant(tx, tenantId)
            return trace?.takeIf { it.eventId == eventId }
        }
    }
    private val proof = InitialCalculationProof(object : RecalculationStore by provenance {
        override fun findBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
        ): RecalculationBlock? {
            requireOwnTenant(tx, tenantId)
            return block?.takeIf { it.objectId == objectId && it.attributeId == attributeId }
        }
    }, outbox)

    private fun prepare(before: ObjectInstance) = RecalculationPreparation.Prepared(
        RecalculationPreparation.Inputs(listOf(active), null), before.version,
        before.copy(
            version = before.version + 1,
            properties = before.properties + ("display_name" to TypedValue.Text("Ada Lovelace")),
        ),
        CounterMode.ADVANCE, relevant = setOf("display_name"),
        inputsRead = setOf(AttributeRef(before.typeId, "given_name"), AttributeRef(before.typeId, "family_name")),
    )

    private fun check(
        order: RecalculationJob = job,
        before: ObjectInstance = stored,
        calculation: RecalculationPreparation.Prepared = prepare(before),
    ) = unitOfWork.execute(TransactionScope.Tenant(a)) { tx -> proof.check(tx, order, before, calculation) }

    private fun assertProofUnavailable(verify: () -> Unit) {
        val failure = assertThrows(BlfException::class.java) { verify() }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
    }

    /**
     * Die erste Bestimmung hat einen Auftrag der Anlage und deren vollständige offene Urheber.
     *
     * @spec SPEC-386 Nr. 4 e)
     */
    @Test
    fun `Die Anlage belegt die erste Bestimmung eines fehlenden oder unbestimmten Werts`() {
        check()
        check(before = stored.copy(properties = stored.properties + ("display_name" to UndeterminedValue)))
    }

    /**
     * Der direkte Nachweis setzt einen neuen bestimmten Wert voraus.
     *
     * @spec SPEC-386 Nr. 4 e)
     */
    @Test
    fun `Ein fehlendes oder unbestimmtes Ergebnis ist keine erste Bestimmung`() {
        val unbestimmt = stored.copy(properties = stored.properties + ("display_name" to UndeterminedValue))
        val ohneErgebnis = prepare(unbestimmt).copy(changed = stored.copy(version = 2))
        val unbestimmtesErgebnis = prepare(stored).copy(changed = unbestimmt.copy(version = 2))

        assertProofUnavailable { check(before = unbestimmt, calculation = ohneErgebnis) }
        assertProofUnavailable { check(calculation = unbestimmtesErgebnis) }
    }

    /** @spec SPEC-386 Nr. 4 e) */
    @Test
    fun `Spätere Version und bereits bestimmter Wert sind keine Erstbestimmung`() {
        val later = stored.copy(version = 2)
        assertProofUnavailable {
            check(before = later)
        }
        val alreadySet = stored.copy(properties = stored.properties + ("display_name" to TypedValue.Text("früher")))
        assertProofUnavailable { check(before = alreadySet) }
        assertProofUnavailable { check(order = job.copy(causeId = UUID(0, 4))) }
        assertProofUnavailable { check(order = job.copy(causeVersion = 2)) }
    }

    /** @spec SPEC-386 Nr. 4 e) und Nr. 8 e) */
    @Test
    fun `Alle gelesenen Eingaben und das Ereignis müssen die Urheber der Anlage belegen`() {
        open = listOf(creation, given)
        assertProofUnavailable { check() }
        open = listOf(creation, given, family.copy(causes = foreign))
        assertProofUnavailable { check() }
        open = listOf(creation, given, family.copy(changeId = UUID(0, 4), eventId = UUID(0, 4), causeVersion = 2))
        assertProofUnavailable { check() }
        open = listOf(creation.copy(jobs = listOf(UUID(0, 5))), given, family)
        assertProofUnavailable { check() }
        open = listOf(creation, given, family)
        trace = null
        assertProofUnavailable { check() }
        trace = OutboxTrace(event, now, foreign, null, null)
        assertProofUnavailable { check() }
    }

    /** @spec SPEC-386 Nr. 4 e) und Nr. 9 a) */
    @Test
    fun `Ein Vermerk an Eingabe oder Ergebnis schließt den Nachweis der Anlage aus`() {
        for (attribute in listOf("given_name", "display_name")) {
            block = RecalculationBlock(a, stored.id, attribute, null, emptyList(), foreign, emptyList(), now, 1)
            assertProofUnavailable { check() }
        }
    }

    /**
     * Der Vermerk wird über den portablen Zugang gelesen, sobald der Speicher ihn bietet.
     *
     * @spec SPEC-441 Nr. 6 i)
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `Der portable Zugang liefert den Vermerk zum berechneten Attribut`() {
        val key = RecalculationBlockKey(a, stored.id, "display_name")
        val portable = object : RecalculationStore by provenance, PortableRecalculationBlocks {
            override fun findPortableBlock(
                tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
            ): PortableRecalculationBlock? {
                requireOwnTenant(tx, tenantId)
                if (RecalculationBlockKey(tenantId, objectId, attributeId) != key) return null
                return PortableRecalculationBlock(key, null, emptyList(), foreign, emptyList(), now, 1)
            }

            override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
                throw UnsupportedOperationException()

            override fun putPortableBlock(
                tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
            ) = throw UnsupportedOperationException()

            override fun portableBlocks(
                tx: Transaction, tenantId: TenantId, after: RecalculationBlockKey?, limit: Int,
            ) = throw UnsupportedOperationException()
        }
        val portableProof = InitialCalculationProof(portable, outbox)

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertProofUnavailable { portableProof.check(tx, job, stored, prepare(stored)) }
        }
    }

    /** @spec SPEC-386 Nr. 4 e) und Nr. 8 e) */
    @Test
    fun `Eingabezeilen allein belegen keine Anlage`() {
        open = listOf(given, family)
        assertProofUnavailable { check() }
    }

    /**
     * Q2, Q3 je Art von Speicher: Ein fremder Vermerk und ein fremder Eintrag der Anlage widerlegen den Nachweis nicht.
     *
     * @spec SPEC-300 Nr. 5 fremder Vermerk und fremder offener Urheber beim Nachweis
     */
    @Test
    fun `fremde Vermerke und offene Urheber widerlegen die erste Bestimmung nicht`() {
        val typed = object : RecalculationStore by jobs {
            override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
                listOf(creation.copy(tenantId = b), given.copy(tenantId = b, causes = foreign)) + open

            override fun findBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
                RecalculationBlock(b, objectId, attributeId, null, emptyList(), foreign, emptyList(), now, 1)
        }
        var owner = b
        val portable = object : RecalculationStore by typed, PortableRecalculationBlocks by UnusedPortableBlocks {
            override fun findPortableBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
                PortableRecalculationBlock(RecalculationBlockKey(owner, objectId, attributeId),
                    ObjectValue.IntegerList(listOf(1)), emptyList(), foreign, emptyList(), now, 1)
        }
        fun check(store: RecalculationStore) = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            InitialCalculationProof(store, outbox).check(tx, job, stored, prepare(stored))
        }
        for (store in listOf(typed, portable)) {
            assertEquals(setOf(StoreAnswers.FOREIGN_ROW), storeLog { check(store) }.toSet())
        }
        owner = a
        storeLog { assertProofUnavailable { check(portable) } }
    }
}
