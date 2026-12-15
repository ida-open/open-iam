package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/** Sperrwahl, Prüfung gelesener Stände und Mandantengrenze der vorbereiteten Änderung. */
internal class ObjectMutationRightsTest : RecalculationFixture() {
    private val model = ModelStand("policy", "1", 1)
    private var activeModel: ObjectMutationModel? = null
    private var mappings: Map<String, TargetRecalculationRights> = emptyMap()

    private val rights = ObjectMutationRights(
        stands,
        { tx, tenant -> requireOwnTenant(tx, tenant); activeModel },
        { tx, tenant -> requireOwnTenant(tx, tenant); RecalculationRights(null, mappings) },
        UnusedGuard,
    )

    private fun prepare(change: ObjectWriteChange, relations: Set<String> = emptySet()) =
        unitOfWork.execute(TransactionScope.Tenant(a)) { tx -> rights.prepare(tx, a, change, relations) }

    private fun update(vararg attributes: String) = ObjectWriteChange.Update(
        "identity", UUID(0, 1), 1, null, attributes.associateWith { TypedValue.Text("x") },
    )

    private fun modelOf(attributes: Set<String> = emptySet(), relations: Set<String> = emptySet()) =
        ObjectMutationModel(model, attributes.mapTo(mutableSetOf()) { CalculatedAttributeRef("identity", it) }, relations)

    /**
     * Modell, aktiver Regelstand und Abbildung beeinflussen den vorbereiteten Sperrmodus. Der Fall führt
     * Änderung und Anlage über `prepare`.
     *
     * @spec SPEC-386 Nr. 6 Wahl des Sperrmodus aus aktivem Modell, Regelstand und Abbildung
     */
    @Test
    fun `jede Quelle des aktiven Rechtebilds macht die Änderung zur erhöhenden`() {
        activeModel = modelOf(attributes = setOf("display_name"), relations = setOf("manager"))
        assertEquals(CounterMode.SHARED, prepare(update("given_name")).mode)
        assertEquals(CounterMode.ADVANCE, prepare(update("display_name")).mode)
        assertEquals(CounterMode.ADVANCE, prepare(update("email"), relations = setOf("manager")).mode)
        assertEquals(CounterMode.SHARED, prepare(update("email"), relations = setOf("member")).mode)

        catalog.activate(a, anzeige)
        assertEquals(CounterMode.ADVANCE, prepare(update("given_name")).mode)
        assertEquals(CounterMode.SHARED, prepare(update("email")).mode)

        mappings = mapOf("ziel" to TargetRecalculationRights(1, mapOf("identity" to setOf("email"))))
        assertEquals(CounterMode.ADVANCE, prepare(update("email")).mode)

        activeModel = null
        mappings = emptyMap()
        val create = ObjectWriteChange.Create("identity", null, names("Ada", "Lovelace"))
        assertEquals(CounterMode.SHARED, prepare(create).mode)
        activeModel = modelOf(attributes = setOf("display_name"))
        assertEquals(CounterMode.ADVANCE, prepare(create).mode)
    }

    /**
     * Die Relation des Regellesewegs führt nach der Aktivierung des Regelstands zum erhöhenden Modus.
     *
     * @spec SPEC-386 Nr. 6 Sperrwahl für Relation auf Regelleseweg
     */
    @Test
    fun `eine Relation auf dem Leseweg eines Regelstands macht die Änderung zur erhöhenden`() {
        val snapshot = checkNotNull(catalog.snapshot("identity")).copy(
            relationDefinitions = listOf(RelationDefinition("manager", "identity", 0, 1)),
        )
        val withPaths = StubCatalog(listOf(snapshot))
        val pathRights = ObjectMutationRights(
            RuleStands(withPaths, ProcessDeclarations(emptyList())),
            { tx, tenant -> requireOwnTenant(tx, tenant); modelOf(attributes = setOf("display_name")) },
            { tx, tenant -> requireOwnTenant(tx, tenant); RecalculationRights(null, emptyMap()) },
            UnusedGuard,
        )
        fun mode() = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            pathRights.prepare(tx, a, update("email"), setOf("manager")).mode
        }
        assertEquals(CounterMode.SHARED, mode())
        withPaths.activate(a, """
            {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["identity"],"rules":[
              {"ruleId":"managername","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"display_name","value":{"op":"attr","source":"resource","name":"given_name",
                  "path":["manager"]}}}
            ]}
        """.trimIndent())
        assertEquals(CounterMode.ADVANCE, mode())
    }

    /**
     * Ein Wechsel von Modell, Regelstand oder Abbildung ergibt bei `verify` einen Transaktionskonflikt.
     * Ein unveränderter Stand passiert den Vergleich.
     *
     * @spec SPEC-386 Nr. 6 Vergleich der Stände nach der Vorbereitung
     */
    @Test
    fun `eine geänderte Version von Modell, Regelstand oder Abbildung nach der Sperre ist ein Konflikt`() {
        activeModel = modelOf(attributes = setOf("display_name"))
        mappings = mapOf("ziel" to TargetRecalculationRights(1, mapOf("identity" to setOf("email"))))
        catalog.activate(a, anzeige)

        assertConflict(prepare(update("email"))) { activeModel = activeModel?.copy(stand = model.copy(sequence = 2)) }
        assertConflict(prepare(update("email"))) { activeModel = null }
        assertConflict(prepare(update("email"))) { catalog.activate(a, anzeige.replace("1.0.0", "1.0.1")) }
        assertConflict(prepare(update("email"))) {
            mappings = mapOf("ziel" to TargetRecalculationRights(2, mapOf("identity" to setOf("email"))))
        }
        assertConflict(prepare(update("email"))) {
            mappings = mappings + ("zweites" to TargetRecalculationRights(1, emptyMap()))
        }
        val unchanged = prepare(update("email"))
        unitOfWork.execute(TransactionScope.Tenant(a)) { tx -> assertDoesNotThrow { rights.verify(tx, a, unchanged) } }
    }

    private val identity = ObjectInstance(a, UUID(0, 1), "identity", "", 1, emptyMap())
    private val foreignIdentity = identity.copy(tenantId = TenantId("b"))
    private var guardChecks = 0
    private val countingGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            guardChecks++
            return RightsCheck.Allow(emptySet())
        }
    }
    private val checking = ObjectMutationRights(
        stands, { tx, tenant -> requireOwnTenant(tx, tenant); activeModel },
        { tx, tenant -> requireOwnTenant(tx, tenant); RecalculationRights(null, emptyMap()) }, countingGuard,
    )
    private val write = WriteContext(
        a, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), listOf(ActorRecord("https://idp", "p")), "c",
        WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
    )
    private val rejection = ObjectRejectionTarget(
        Caller(a, Principal("https://idp", "p", null), Call(Instant.EPOCH, emptySet(), "c")),
        clock, { UUID(0, 9) }, "OBJECT_UPDATE", "identity", identity.id,
    )

    /**
     * Gibt ein Speicher entgegen seinem Vertrag ein Objekt eines anderen Mandanten, erreicht das Delta den
     * `RightsChangeGuard` nicht. Der Fall lässt die Form der Antwort offen (`ScopeViolation` nach der Festlegung der
     * Verträge, `IllegalStateException` der Engine im Ist) und prüft die Wirkung. Der Vertrag verlangt `ScopeViolation`
     * vom Guard; der Fall hält allein die Abweisung vor dem Guard, deren Form keine Festlegung nennt (Ist).
     *
     * @spec SPEC-388 Nr. 1
     */
    @Test
    fun `ein Objekt eines anderen Mandanten im Delta erreicht den Guard nicht`() {
        val prepared = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            checking.prepare(tx, a, update("email"), emptySet())
        }
        val noRelations = RelationPlan(emptyList(), emptyList())
        val deltas = listOf(
            "Löschen" to PlannedObjectChange(foreignIdentity, null),
            "Ändern" to PlannedObjectChange(identity, foreignIdentity),
            "Anlegen" to PlannedObjectChange(null, foreignIdentity),
        )
        for ((name, change) in deltas) {
            for (single in listOf(false, true)) {
                if (single && change.after == null) continue
                val failure = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
                    assertThrows<RuntimeException>("$name $single") {
                        val handle = countingGuard.open(tx, a)
                        if (single) {
                            checking.check(tx, prepared, handle, Instant.EPOCH, write, change, noRelations, rejection)
                        } else {
                            checking.check(
                                tx, prepared, handle, Instant.EPOCH, write, listOf(change), noRelations, identity.id,
                                rejection,
                            )
                        }
                    }
                }
                assertTrue(failure is ScopeViolation || failure is IllegalStateException, "$name $single: $failure")
                assertEquals(0, guardChecks, "$name $single")
            }
        }
    }

    private fun assertConflict(prepared: ObjectMutationRights.Prepared, change: () -> Unit) {
        change()
        val failure = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertThrows<TransactionFailed> { rights.verify(tx, a, prepared) }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
    }

    private object UnusedGuard : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = error("nicht erwartet")

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck = error("nicht erwartet")
    }
}
