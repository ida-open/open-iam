package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class RecalculationSchedulerTest : RecalculationFixture() {
    private val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val first = ObjectInstance(a, UUID(0, 1), "identity", "", 1, names("Ada", "Lovelace"))
    private val second = first.copy(id = UUID(0, 2))
    private val openInputs = mutableListOf<OpenInputCause>()

    /**
     * Zwei Objektkennungen und zwei Versionen derselben Kennung bleiben unterscheidbar. Die Änderung plant allein
     * den Regelstand, der den geänderten Wert liest.
     *
     * @spec LH-FA-03.a Nr. 1
     * @spec SPEC-004 i)
     */
    @Test
    fun `Auftragsschlüssel unterscheiden Ursache, Version und Regelstand`() {
        catalog.activate(a, anzeige)
        catalog.activate(a, anzeige.replace("anzeige", "suche").replace("display_name", "search_name")
            .replace("given_name", "family_name"))
        val changed = first.copy(version = 2, properties = names("Augusta", "Lovelace"))

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            scheduler.schedule(tx, a, null, first, causes)
            scheduler.schedule(tx, a, null, second, causes)
            scheduler.schedule(tx, a, first, changed, causes)
            assertEquals(emptyList<Any>(), scheduler.schedule(tx, a, first, changed, causes))
        }

        val display = RuleVersion("anzeige", "1.0.0")
        val search = RuleVersion("suche", "1.0.0")
        val expected = setOf(
            Triple(first.id, first.version, display), Triple(first.id, first.version, search),
            Triple(second.id, second.version, display), Triple(second.id, second.version, search),
            Triple(changed.id, changed.version, display),
        )
        val scheduled = jobsOf(a)
        assertEquals(expected.size, scheduled.size)
        assertEquals(expected, scheduled.map { Triple(it.causeId, it.causeVersion, it.ruleVersion) }.toSet())
        assertEquals(scheduled.map { it.causeId }, scheduled.map { it.objectId })
        assertEquals(setOf(RecalculationStatus.PENDING), scheduled.map { it.status }.toSet())
    }

    /**
     * Mit Messaging-Adapter bleibt von der Änderung nur die gelesene Eingabe offen, bis ihr Ereignis verarbeitet wird.
     *
     * @spec LH-FA-03.a Nr. 2 und Nr. 3
     * @spec SPEC-386 Nr. 8 e)
     */
    @Test
    fun `Brokerplanung hält nur geänderte gelesene Eingaben offen`() {
        catalog.activate(a, anzeige)
        val broker = brokerScheduler()
        val changed = first.copy(version = 2, properties =
            names("Augusta", "Lovelace") + ("email" to TypedValue.Text("ada@example.org")))
        val event = UUID(0, 3)

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertEquals(emptyList<Any>(), broker.schedule(tx, a, first, changed, causes, event))
        }

        assertEquals(emptyList<Any>(), jobsOf(a))
        assertEquals(
            listOf(OpenInputCause(
                a, event, first.id, "given_name", null, null, first.id, 2, event, causes, null,
            )),
            openInputs,
        )
    }

    /**
     * Eine Anlage über den Broker hält die gelesenen Attribute und den Eintrag für die Anlage gemeinsam offen.
     *
     * @spec LH-FA-03.a Nr. 2 und Nr. 3
     * @spec SPEC-386 Nr. 8 e)
     */
    @Test
    fun `Anlage hält die gelesenen Eingaben und den Eintrag der Anlage offen`() {
        catalog.activate(a, anzeige)
        val broker = brokerScheduler()
        val event = UUID(0, 4)

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertEquals(emptyList<Any>(), broker.schedule(tx, a, null, first, causes, event))
        }

        val creation = OpenInputCause(a, event, first.id, null, null, null, first.id, 1, event, causes, null)
        assertEquals(3, openInputs.size)
        assertEquals(setOf(creation, creation.copy(attributeId = "given_name"), creation.copy(attributeId = "family_name")),
            openInputs.toSet())
        assertEquals(emptyList<Any>(), jobsOf(a))
    }

    /**
     * Ein Objekt eines anderen Mandanten erzeugt keinen Auftrag im Geltungsraum des Aufrufs.
     *
     * @spec SPEC-300 Nr. 4
     */
    @Test
    fun `Planung weist eine fremde Ursache zurück`() {
        catalog.activate(a, anzeige)
        val foreign = first.copy(tenantId = b)

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertThrows(ScopeViolation::class.java) { scheduler.schedule(tx, a, null, foreign, causes) }
        }
        assertEquals(emptyList<Any>(), jobsOf(a) + jobsOf(b))
    }

    /**
     * Ein gleichnamiges Attribut eines anderen registrierten Typs ist kein Ende des Lesepfads.
     *
     * @spec LH-FA-03.a Nr. 2
     */
    @Test
    fun `Gleichnamiges Attribut eines anderen Typs plant keinen Auftrag`() {
        val identity = checkNotNull(catalog.snapshot("identity"))
        val profile = identity.copy(typeId = "profile")
        val typedCatalog = StubCatalog(listOf(identity, profile)).apply { activate(a, anzeige) }
        val typedScheduler = RecalculationScheduler(RuleStands(typedCatalog, ProcessDeclarations(emptyList())), jobs, clock)
        val before = first.copy(typeId = profile.typeId)
        val after = before.copy(version = 2, properties = names("Augusta", "Lovelace"))

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertEquals(emptyList<Any>(), typedScheduler.schedule(tx, a, before, after, causes))
        }

        assertEquals(emptyList<Any>(), jobsOf(a))
    }

    /**
     * Eine literale Regel benötigt bei der Anlage einen Auftrag oder im Brokerbetrieb den Eintrag der Anlage.
     *
     * @spec LH-FA-03.a Nr. 3
     * @spec SPEC-386 Nr. 8 e)
     */
    @Test
    fun `Berechnetes Attribut aus Literal wird bei der Anlage eingeplant`() {
        catalog.activate(a, """
            {"formatVersion":"1","packageId":"anzeige","version":"1.0.0","schemaRefs":["identity"],"rules":[{
              "ruleId":"display_name","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"display_name","value":{"op":"literal","type":"TEXT","value":"Initialwert"}}}]}
        """.trimIndent())
        val broker = brokerScheduler()
        val event = UUID(0, 6)

        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertEquals(1, scheduler.schedule(tx, a, null, first, causes).size)
            assertEquals(emptyList<Any>(), broker.schedule(tx, a, null, second, causes, event))
        }

        assertEquals(first.id, jobsOf(a).single().objectId)
        assertEquals(
            listOf(OpenInputCause(a, event, second.id, null, null, null, second.id, 1, event, causes, null)),
            openInputs,
        )
    }

    private fun brokerScheduler(): RecalculationScheduler {
        val store = object : RecalculationStore by jobs {
            override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) {
                requireOwnTenant(tx, tenantId)
                openInputs += cause
            }
        }
        return RecalculationScheduler(stands, store, clock, brokerScheduling = true)
    }

    /**
     * Q1: Ein fremder Auftrag zum Ursachentupel gilt nicht als vorhanden; die Änderung legt den eigenen an.
     *
     * @spec SPEC-300 Nr. 5 fremder Auftrag zum Ursachentupel
     */
    @Test
    fun `ein fremder Auftrag zur Ursache verhindert den eigenen nicht`() {
        catalog.activate(a, anzeige)
        val foreign = RecalculationJob(b, UUID(9, 9), first.id, "identity", RuleVersion("anzeige", "1.0.0"),
            RecalculationCause.Change(first.id), first.version, causes, RecalculationStatus.PENDING, 0, now, 0, null)
        val store = object : RecalculationStore by jobs {
            override fun findByCause(
                tx: Transaction, tenantId: TenantId, objectId: UUID, ruleVersion: RuleVersion, causeId: UUID,
                causeVersion: Long, forUpdate: Boolean,
            ) = foreign
        }
        val log = storeLog {
            unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
                RecalculationScheduler(stands, store, clock).schedule(tx, a, null, first, causes)
            }
        }
        assertEquals(first.id, jobsOf(a).single().objectId)
        assertEquals(listOf(StoreAnswers.FOREIGN_ROW), log)
    }

    /**
     * Q2 beim Löschen des Objekts, je Art von Speicher: Der fremde Vermerk ist kein Vermerk des Objekts; entfernt wird
     * allein der eigene in seiner Version, und die Löschung endet ohne Konflikt.
     *
     * @spec SPEC-300 Nr. 5 fremder Vermerk
     */
    @Test
    fun `die Loeschung entfernt neben einem fremden Vermerk allein den eigenen`() {
        val removed = mutableListOf<Pair<String, Long>>()
        val rows = listOf(Triple(b, "display_name", 7L), Triple(a, "search_name", 2L))
        val typed = object : RecalculationStore by jobs {
            override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = rows.map { (tenant, id, version) ->
                RecalculationBlock(tenant, objectId, id, null, emptyList(), causes, emptyList(), now, version)
            }

            override fun removeBlock(
                tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String, expectedVersion: Long,
            ) = removed.add(attributeId to expectedVersion)

            override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) = Unit
        }
        val portable = object : RecalculationStore by typed, PortableRecalculationBlocks by UnusedPortableBlocks {
            override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
                rows.map { (tenant, id, version) ->
                    PortableRecalculationBlock(RecalculationBlockKey(tenant, objectId, id),
                        ObjectValue.IntegerList(listOf(1)), emptyList(), causes, emptyList(), now, version)
                }
        }
        for (store in listOf(typed, portable)) {
            removed.clear()
            val log = storeLog {
                unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
                    RecalculationScheduler(stands, store, clock).removeDeletedObjectData(tx, first)
                }
            }
            assertEquals(listOf("search_name" to 2L), removed)
            assertEquals(listOf(StoreAnswers.FOREIGN_ROW), log)
        }
    }
}
