package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.RuleGraphCalculationPreview
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.ModelRightsChangeGuard
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.io.IOException
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

/**
 * Der ausgelieferte Rechtevergleich über der Vorschau der Engine an einem ausstehenden Wert: `stufe` der Akte ist nach
 * dem Vermerk 1 und rechnet sich aus ihren Teilen zu 2; die Erlaubnis gilt ab 2. Der Handelnde ändert allein den Titel.
 */
class PendingValueRightsTest {
    private val stand = AuditEvaluation("modell", "1", matchedRuleIds = emptyList())
    private val rule = AuditEvaluation("stufe", "1", matchedRuleIds = listOf("stufe"))
    /**
     * A5: Mit heiler Lesesicht nennt die Vorschau den ausstehenden Wert, und der Vergleich weist den eigenen Vorteil
     * ab. Kommt die Seite der Teile umgekehrt oder ein Teil mit anderer Kennung, lässt er die Änderung nicht zu.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Lesesicht bei der Prüfung auf Vorteile
     * @spec SPEC-461 Nr. 6
     */
    @Test
    fun `ein ausstehender Wert an einem gescheiterten Pfad laesst die Aenderung nicht zu`() {
        val unavailable = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(stand))
        val views = mapOf<String, Pair<(PolicyReadView) -> PolicyReadView, RightsCheck>>(
            "heil" to ({ view: PolicyReadView -> view } to RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, listOf(stand, rule))),
            "Seite umgekehrt" to (::reversed to unavailable),
            "Teil mit anderer Kennung" to (::renamed to unavailable),
        )
        assertAll(views.map { (name, case) -> { assertEquals(case.second, World(case.first).retitle(), name) } })
    }

    /**
     * A5: Scheitert der Pfad an der Auswertung selbst, hier an einer zweiten Beziehung bei `max` 1, behält der Wert
     * seinen gespeicherten Stand. Die Ermittlung betroffener Werte erreicht die Regel nicht.
     *
     * @spec SPEC-461 Nr. 6
     */
    @Test
    fun `ein Fehler der Auswertung am Pfad haelt die Aenderung nicht an`() {
        assertEquals(RightsCheck.Allow(setOf(0), listOf(stand)),
            World({ it }, max = 1, value = PART_VALUE).retitle())
    }

    /**
     * Das Vorherbild rechnet ohne Vermerk. Erst beim nächsten Lesen eines Teils fällt die Sicht aus.
     *
     * @spec SPEC-388 Nr. 1 a) und d) Ausgewertete Stände bei einem Lesefehler im Nachherbild
     * @spec SPEC-123 Ausgewertete Regeln c) Abweisung mit der bereits ausgewerteten Regel
     */
    @Test
    fun `der Lesefehler nach dem Vorherbild erhaelt die rechnende Regel`() {
        val rejected = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(stand, rule))
        assertEquals(rejected, afterCalculation { it.copy(id = UUID(0, 99)) })
        assertEquals(rejected, afterCalculation { error("Lesefehler") })
    }

    /** @spec SPEC-388 Nr. 1 a) und d) Eine IOException meldet die bis zum Ausfall ausgewerteten Stände. */
    @Test
    fun `bei einer IOException nennt die Abweisung alle bis dahin ausgewerteten Staende`() {
        val failed = rule.copy(matchedRuleIds = emptyList())
        val early = World({ view -> onPart(view) { throw IOException() } })
        val during = World({ it }, limits = EngineLimits { throw IOException() })
        assertAll(
            { assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(stand)), early.retitle()) },
            { assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(stand, failed)), during.retitle()) },
            { assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(stand, rule)),
                afterCalculation { throw IOException() }) },
        )
    }

    /** @spec SPEC-388 Nr. 1 a) Die drei eigenen Fehlerausgänge erreichen den Aufrufer unverändert. */
    @Test
    fun `die Vorschau reicht Transaktionsfehler ScopeViolation und Error auch nach der ersten Rechnung weiter`() {
        val failures = listOf(TransactionFailed(TransactionFailed.Kind.CONFLICT), ScopeViolation(), AssertionError())
        for (failure in failures) {
            assertSame(failure, runCatching { afterCalculation { throw failure } }.exceptionOrNull())
        }
    }

    /**
     * Konflikt und Verbindungsverlust verlassen Vorschau und Wächter unverändert, gleich ob die Lesung vor oder nach
     * der ersten Rechnung scheitert; eine Abweisung mit den ausgewerteten Ständen entsteht nicht.
     *
     * @spec SPEC-388 Nr. 1 a) TransactionFailed der Vorschau
     */
    @Test
    fun `TransactionFailed der Vorschau erreicht den Aufrufer vor und nach der ersten Rechnung`() {
        for (kind in KINDS) {
            val failure = TransactionFailed(kind)
            val early = World({ view -> onPart(view) { throw failure } })
            assertSame(failure, runCatching { early.retitle() }.exceptionOrNull(), "vorher $kind")
            assertSame(failure, runCatching { afterCalculation { throw failure } }.exceptionOrNull(), "nachher $kind")
        }
    }

    /**
     * Zwei Teile überschreiten `max` 1: Die Rechnung endet am ersten Pfad, bevor sie den zweiten zu den Anlagen liest,
     * und der Wert behält seinen Stand. Solange an der Akte ein Auftrag offen ist, steht der Wert ohne Blick auf die
     * Pfade aus. Die gescheiterte Lesung der Anlagen beendet die Vorschau trotzdem mit ihrer Art.
     *
     * @spec SPEC-461 Nr. 6 TransactionFailed beim Auflösen eines nicht gelesenen Pfads
     */
    @Test
    fun `die gescheiterte Lesung eines nicht gelesenen Pfads beendet die Vorschau`() {
        val value = "{\"op\":\"coalesce\",\"args\":[$PART_VALUE,{\"op\":\"max\",\"args\":[$ATTACHED_VALUE]}]}"
        assertEquals(RightsCheck.Allow(setOf(0), listOf(stand, rule.copy(matchedRuleIds = emptyList()))),
            World({ it }, max = 1, value = value, openJob = true).retitle())
        for (kind in KINDS) {
            val failure = TransactionFailed(kind)
            val world = World({ view -> onAttachments(view, failure) }, max = 1, value = value, openJob = true)
            assertSame(failure, runCatching { world.retitle() }.exceptionOrNull(), "$kind")
        }
    }

    /** @spec SPEC-388 Nr. 1 a) und d) Eine begonnene und gescheiterte Auswertung nennt keine treffende Regel. */
    @Test
    fun `eine Ausnahme im ersten Regelaufruf nennt dessen Stand ohne Treffer`() {
        val limits = EngineLimits { throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) }
        val failed = rule.copy(matchedRuleIds = emptyList())
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, listOf(stand, failed)),
            World({ it }, limits = limits).retitle())
    }

    private fun afterCalculation(read: (ObjectInstance) -> ObjectInstance): RightsCheck {
        var started = false
        val limits = EngineLimits { started = true; 0L }
        return World({ view ->
            object : PolicyReadView by view {
                override fun find(typeId: String, objectId: UUID): ObjectInstance? =
                    view.find(typeId, objectId)?.let { if (started && objectId == SECOND) read(it) else it }
            }
        }, blocked = false, limits = limits).retitle()
    }

    private fun reversed(view: PolicyReadView): PolicyReadView = object : PolicyReadView by view {
        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
            view.relations(relationTypeId, nodeId, end, after, limit).reversed()
    }

    private fun renamed(view: PolicyReadView) = onPart(view) { it.copy(id = UUID(0, 99)) }

    private fun onAttachments(view: PolicyReadView, failure: TransactionFailed) = object : PolicyReadView by view {
        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
            if (relationTypeId == "akte_anlage") throw failure
            else view.relations(relationTypeId, nodeId, end, after, limit)
    }

    private fun onPart(view: PolicyReadView, read: (ObjectInstance) -> ObjectInstance) = object : PolicyReadView by view {
        override fun find(typeId: String, objectId: UUID): ObjectInstance? =
            view.find(typeId, objectId)?.let { if (objectId == SECOND) read(it) else it }
    }

    private class World(
        delivered: (PolicyReadView) -> PolicyReadView, max: Int? = null,
        blocked: Boolean = true, limits: EngineLimits = EngineLimits(),
        value: String = """{"op":"max","args":[$PART_VALUE]}""", openJob: Boolean = false,
    ) {
        private val types = types(max)
        private val world = EngineWorld(TENANT)
        private val catalog = PackageCatalog(types).apply { activate(TENANT, calculation(value)) }
        private val memory = MemoryPolicyData(null, MemoryDeterminations())
        private val data = PolicyDataSource { tx, scope, restricted -> delivered(memory.view(tx, scope, restricted)) }
        private val models = object : CatalogView by catalog {
            override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent = MODEL
        }
        private val policy = TenantModelPolicy({ models }, catalog::snapshot, { _, _, _ -> null }, types)
        private val guard = ModelRightsChangeGuard(
            policy, data, Persons,
            RuleGraphCalculationPreview(RuleStands(catalog, ProcessDeclarations(emptyList()), limits), catalog,
                world.objects,
                world.relations, world.jobs, data, { _, _, refs -> refs.map { false } }),
            Reader, NoPlannedAccess, { _, _, refs -> refs.map { false } },
            lockAssignments = { _, _ -> },
        )
        private val file = ObjectInstance(TENANT, FILE, "akte", "", 1,
            mapOf("titel" to TypedValue.Text("alt"), "stufe" to TypedValue.Integer(1)))

        init {
            val author = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(PERSON))
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                world.objects.insertFixture(tx, TENANT,
                    ObjectInstance(TENANT, PERSON_ID, "identity", "", 1, emptyMap()))
                world.objects.insertFixture(tx, TENANT, file)
                for ((part, value) in listOf(FIRST to 1L, SECOND to 2L)) {
                    world.objects.insertFixture(tx, TENANT,
                        ObjectInstance(TENANT, part, "teil", "", 1, mapOf("wert" to TypedValue.Integer(value))))
                    world.relations.insert(tx, TENANT,
                        RelationInstance(TENANT, UUID(1, value), "akte_teil", FILE, part, 1), author)
                }
                world.jobs.addOpenCause(tx, TENANT,
                    OpenInputCause(TENANT, UUID(2, 1), SECOND, "wert", null, null, SECOND, 1, null, author, null))
                if (openJob) world.jobs.insert(tx, TENANT, RecalculationJob(
                    TENANT, UUID(3, 1), FILE, "akte", RuleVersion("stufe", "1"),
                    RecalculationCause.Change(UUID(3, 2)), 1, author, RecalculationStatus.PENDING, 0, Instant.EPOCH,
                    1, null,
                ))
                if (blocked) check(world.jobs.putPortableBlock(tx, TENANT, PortableRecalculationBlock(
                    RecalculationBlockKey(TENANT, FILE, "stufe"), TypedValue.Integer(1),
                    listOf(RecalculationBlockInput(SECOND, "wert", null, null, false)), author, emptyList(),
                    Instant.EPOCH, 1,
                ), null))
            }
        }

        /** Antwort des Vergleichs auf eine Änderung allein des Titels durch [PERSON]. */
        fun retitle(): RightsCheck {
            val changed = file.copy(version = 2, properties = file.properties + ("titel" to TypedValue.Text("neu")))
            val change = RightsChange(
                Instant.EPOCH, RightsCheckContext.COMMAND, false,
                PlannedChange(listOf(PlannedObjectChange(file, changed, emptyMap())), emptyList()),
                emptyList(), emptyList(), emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null,
            )
            return world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                guard.check(tx, guard.open(tx, TENANT), change, listOf(PERSON))
            }
        }
    }

    /** Jede Identität hält die Berechtigung der Erlaubnis. */
    private object Reader : EffectiveRoleSource {
        override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> =
            error("nicht Teil der Prüfung")

        override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> =
            listOf(RoleAssignmentCandidate.Assignment("zuweisung", "rolle", setOf("akte.lesen"), Instant.EPOCH, null))
    }

    private object NoPlannedAccess : PlannedRelationSource {
        override fun planned(
            tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?, at: Instant,
        ): List<RelationRef> = emptyList()
    }

    private object Persons : PrincipalIdentity {
        override fun identitiesOfActors(
            tx: Transaction, tenantId: TenantId, actors: List<ActorRecord>, change: IdentityMembershipChange,
        ): List<ActorIdentities> {
            val own = mapOf(PERSON_ID to setOf(PERSON_ID))
            return actors.map { ActorIdentities(own, own) }
        }

        override fun resolve(tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?,
            at: Instant): CallerIdentity? = error("nicht Teil der Prüfung")

        override fun actorRecord(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant): ActorRecord =
            error("nicht Teil der Prüfung")

        override fun requireDecisive(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant) =
            error("nicht Teil der Prüfung")

        override fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord) =
            error("nicht Teil der Prüfung")

        override fun belongsTo(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID,
            previousPersonId: UUID?): Boolean = error("nicht Teil der Prüfung")
    }

    private companion object {
        val TENANT = TenantId("akten")
        val FILE = UUID(0, 1)
        val FIRST = UUID(0, 2)
        val SECOND = UUID(0, 3)
        val PERSON_ID = UUID(0, 4)
        val PERSON = ActorRecord("https://idp.example", "person", identityId = PERSON_ID, personId = PERSON_ID)
        const val PART_VALUE = """{"op":"attr","source":"resource","name":"wert","path":["akte_teil"]}"""
        const val ATTACHED_VALUE = """{"op":"attr","source":"resource","name":"wert","path":["akte_anlage"]}"""
        val KINDS = listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)

        fun types(max: Int?) = listOf(
            SchemaSnapshot("akte", "", listOf(
                PropertyDefinition("titel", DataType.TEXT),
                PropertyDefinition("stufe", DataType.INTEGER, calculated = true),
            ), listOf(
                RelationDefinition("akte_teil", "teil", 0, max), RelationDefinition("akte_anlage", "teil", 0, null),
            )),
            SchemaSnapshot("teil", "", listOf(PropertyDefinition("wert", DataType.INTEGER)), emptyList()),
            SchemaSnapshot("identity", "", emptyList(), emptyList()),
        )
        fun calculation(value: String) = """
            {"formatVersion":"1","packageId":"stufe","version":"1","schemaRefs":["akte","teil"],"rules":[
              {"ruleId":"stufe","typeId":"akte","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"stufe",
                "value":$value}}]}
        """.trimIndent()

        /** Erlaubnis `object.read` an der Akte ab Stufe 2 mit der Berechtigung `akte.lesen`. */
        val MODEL: RuleStandContent = CanonicalJson.write(JsonReader.read("""
            {"formatVersion":"1","packageId":"modell","version":"1","policyModel":{"testCases":[],
             "protectedAttributes":[],"rules":[{"ruleId":"lesen","effect":"ALLOWANCE","permission":"akte.lesen",
               "actions":["object.read"],"resource":{"typeId":"akte"},"condition":{"op":"ge","args":[
                 {"op":"attr","source":"resource","name":"stufe"},{"op":"literal","type":"INTEGER","value":"2"}]}}]}}
        """.trimIndent()) as Map<*, *>)
            .let { RuleStandContent(RuleStand("modell", "1", "sha256:" + Sha256.hex(it), 1), it) }
    }
}
