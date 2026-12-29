package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.iam.access.grant.RecordPlannedAccess
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.EffectiveRoleSourceContract
import io.github.pt9912.openiam.blf.testing.EffectiveRoleSubject
import io.github.pt9912.openiam.blf.testing.PlannedAccess
import io.github.pt9912.openiam.blf.testing.PlannedRelationSourceContract
import io.github.pt9912.openiam.blf.testing.PlannedRelationSubject
import io.github.pt9912.openiam.blf.testing.RoleAssignments
import io.github.pt9912.openiam.blf.testing.Verdict
import io.github.pt9912.openiam.iam.access.AccessMemory.Companion.text
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Die Kataloge der Rollen- und der Vormerkungsquelle laufen gegen [RecordEffectiveRoles] und
 * [RecordPlannedAccess] über die gebundenen Doubles von `RecordStore` und `ObjectStore`. Die lokalen Fälle
 * lesen zusätzlich die Zustandsfilter der Quellen und die Zeitgrenze der Vormerkung.
 */
class AccessSourcesContractTest {
    /** @spec SPEC-304 Nr. 1 Katalog der Mandantentrennung für EffectiveRoleSource */
    @Test
    fun `Rollenquelle hält den ISO-01-Katalog über den Satzspeicher der Schemaressource`() {
        EffectiveRoleSourceContract.run("memory-records") {
            val fixture = AccessContractFixture()
            EffectiveRoleSubject(fixture.roles, fixture, fixture.memory.unitOfWork, fixture.memory.accesses)
        }.assertPassed()
    }

    /** @spec SPEC-304 Nr. 1 Katalog der Mandantentrennung für PlannedRelationSource */
    @Test
    fun `Vormerkungsquelle hält den ISO-01-Katalog über den Satzspeicher der Schemaressource`() {
        PlannedRelationSourceContract.run("memory-records") {
            val fixture = AccessContractFixture()
            PlannedRelationSubject(fixture.planned, fixture, fixture.memory.unitOfWork, fixture.memory.accesses)
        }.assertPassed()
    }

    /**
     * Der Katalogfall `ERS-CT-01` besteht gegen die Rollenquelle: `effective` und `unended` liefern die nicht beendete
     * Zuweisung und keine beendete, auch nicht zu einer Kennung, die unter einem anderen Mandanten beendet ist.
     *
     * @spec SPEC-304 Nr. 1
     * @spec SPEC-388 Nr. 1 e) (1)
     */
    @Test
    fun `Rollenquelle besteht den Zustandsfall des Katalogs für beendete Zuweisungen`() {
        val report = EffectiveRoleSourceContract.run("memory-records") {
            val fixture = AccessContractFixture()
            EffectiveRoleSubject(fixture.roles, fixture, fixture.memory.unitOfWork, fixture.memory.accesses)
        }

        val case = report.cases.single { it.fixtureId == "ERS-CT-01" }
        assertEquals(Verdict.PASS, case.verdict, case.detail)
    }

    /**
     * Der Katalogfall `PRS-CT-01` besteht gegen die Vormerkungsquelle: `planned` liefert den vorgemerkten Zugriff und
     * weder einen bestehenden noch einen beendeten, auch nicht zu einem Zugriff, der unter einem anderen Mandanten
     * bestehend oder beendet ist. Am Prüfzeitpunkt entfällt die dort endende Vormerkung.
     *
     * @spec SPEC-304 Nr. 1
     * @spec SPEC-388 Nr. 1 e) (2)
     */
    @Test
    fun `Vormerkungsquelle besteht den Zustandsfall des Katalogs für bestehende und beendete Zugriffe`() {
        val report = PlannedRelationSourceContract.run("memory-records") {
            val fixture = AccessContractFixture()
            PlannedRelationSubject(fixture.planned, fixture, fixture.memory.unitOfWork, fixture.memory.accesses)
        }

        val case = report.cases.single { it.fixtureId == "PRS-CT-01" }
        assertEquals(Verdict.PASS, case.verdict, case.detail)
    }

    @Test
    fun `Rollenquelle übergeht beendete Zuweisungen`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("zustand-rollen")
        val identity = UUID.randomUUID()
        val role = UUID.randomUUID().toString()
        val from = fixture.time.minusSeconds(60)
        fixture.addIdentity(tenant, identity)
        fixture.defineRole(tenant, role, setOf("read"))
        fixture.assign(tenant, identity, role, "geplant", from, null)
        fixture.assign(tenant, identity, role, "beendet", from, null, "ENDED")

        val effective = fixture.memory.write(tenant) { fixture.roles.effective(it, tenant, identity, fixture.time) }
        val unended = fixture.memory.write(tenant) { fixture.roles.unended(it, tenant, identity) }

        assertEquals(listOf(RoleGrant(role, "geplant", setOf("read"))), effective)
        assertEquals(
            listOf(RoleAssignmentCandidate.Assignment("geplant", role, setOf("read"), from, null)), unended,
        )
    }

    /** @spec SPEC-388 Nr. 1 e) (2) */
    @Test
    fun `Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("zustand-vormerkungen")
        val identity = UUID.randomUUID()
        fun relation() = RelationRef("access", identity, UUID.randomUUID())
        val open = relation()
        val later = relation()
        fixture.reserve(tenant, identity, open)
        fixture.reserve(tenant, identity, later, "SCHEDULED", fixture.time.plusSeconds(1))
        fixture.reserve(tenant, identity, relation(), "SCHEDULED", fixture.time)
        fixture.reserve(tenant, identity, relation(), "SCHEDULED", fixture.time.minusSeconds(1))
        fixture.reserve(tenant, identity, relation(), "ACTIVE")
        fixture.reserve(tenant, identity, relation(), "ENDED")

        val planned = fixture.memory.write(tenant) { fixture.planned.planned(it, tenant, identity, null, fixture.time) }

        assertEquals(setOf(open, later), planned.toSet())
        assertEquals(2, planned.size)
    }

    /**
     * `effective` liefert jede wirksame Zuweisung, auch über mehr als eine Seite des Satzspeichers.
     *
     * @spec SPEC-388 Nr. 1 und e) (1) Vollständigkeit von effective
     */
    @Test
    fun `Rollenquelle liefert wirksame Zuweisungen über mehrere Seiten vollständig`() {
        val (fixture, tenant, identity) = manyAssignments()

        val effective = fixture.memory.write(tenant) { fixture.roles.effective(it, tenant, identity, fixture.time) }

        assertEquals(MANY, effective.size)
        assertEquals((1..MANY).map { "zuweisung-$it" }.toSet(), effective.map { it.assignmentId }.toSet())
    }

    /**
     * `unended` liefert jede nicht beendete Zuweisung, auch über mehr als eine Seite des Satzspeichers.
     *
     * @spec SPEC-388 Nr. 1 und e) (1) Vollständigkeit von unended
     */
    @Test
    fun `Rollenquelle liefert nicht beendete Zuweisungen über mehrere Seiten vollständig`() {
        val (fixture, tenant, identity) = manyAssignments()

        val unended = fixture.memory.write(tenant) { fixture.roles.unended(it, tenant, identity) }

        assertEquals(MANY, unended.size)
        assertEquals(
            (1..MANY).map { "zuweisung-$it" }.toSet(),
            unended.map { (it as RoleAssignmentCandidate.Assignment).assignmentId }.toSet(),
        )
    }

    /**
     * `planned` liefert jede Vormerkung, auch über mehr als eine Seite des Satzspeichers.
     *
     * @spec SPEC-388 Nr. 1 und e) (2) Vollständigkeit von planned
     */
    @Test
    fun `Vormerkungsquelle liefert Vormerkungen über mehrere Seiten vollständig`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("seiten-vormerkungen")
        val identity = UUID.randomUUID()
        val relations = (1..MANY).map { RelationRef("access", identity, UUID.randomUUID()) }
        relations.forEach { fixture.reserve(tenant, identity, it) }

        val planned = fixture.memory.write(tenant) { fixture.planned.planned(it, tenant, identity, null, fixture.time) }

        assertEquals(relations.toSet(), planned.toSet())
        assertEquals(MANY, planned.size)
    }

    /** @spec SPEC-388 Nr. 1 e) (1) */
    @Test
    fun `fehlende oder fremde Rolle einer beizutragenden Zuweisung ergibt keine Teilantwort`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("rollenverweise")
        val valid = UUID.randomUUID().toString()
        val foreign = UUID.randomUUID().toString()
        fixture.defineRole(tenant, valid, setOf("read"))
        fixture.defineRole(TenantId("fremde-rolle"), foreign, setOf("foreign"))
        val from = fixture.time.minusSeconds(1)
        for ((missing, mixed) in listOf(UUID.randomUUID().toString() to false, foreign to true)) {
            val identity = UUID.randomUUID()
            fixture.addIdentity(tenant, identity)
            if (mixed) fixture.assign(tenant, identity, valid, "first", from, null)
            fixture.assign(tenant, identity, missing, "missing-$identity", from, null)

            fixture.memory.write(tenant) { tx ->
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> {
                    fixture.roles.effective(tx, tenant, identity, fixture.time)
                }.code)
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> {
                    fixture.roles.unended(tx, tenant, identity)
                }.code)
            }
        }
        val unknown = UUID.randomUUID()
        fixture.memory.write(tenant) { tx ->
            assertEquals(emptyList<RoleGrant>(), fixture.roles.effective(tx, tenant, unknown, fixture.time))
            assertEquals(emptyList<RoleAssignmentCandidate>(), fixture.roles.unended(tx, tenant, unknown))
        }
    }

    /** @spec SPEC-388 Nr. 1 e) (1) */
    @Test
    fun `offene Anfrage auf unbekannte Rolle verhindert die Teilantwort von unended`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("antragsverweis")
        val identity = UUID.randomUUID()
        val valid = UUID.randomUUID().toString()
        fixture.addIdentity(tenant, identity)
        fixture.defineRole(tenant, valid, setOf("read"))
        fixture.assign(tenant, identity, valid, "stored", fixture.time, null)
        fixture.requestAssign(tenant, identity, UUID.randomUUID().toString(), "missing", null, null, false)

        fixture.memory.write(tenant) { tx ->
            assertEquals(listOf(RoleGrant(valid, "stored", setOf("read"))),
                fixture.roles.effective(tx, tenant, identity, fixture.time))
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> {
                fixture.roles.unended(tx, tenant, identity)
            }.code)
        }
    }

    /** @spec SPEC-388 Nr. 1 e) (4) */
    @Test
    fun `ein Ausfall des Rollenspeichers tritt als Speicherfehler aus`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("rollenspeicher")
        val identity = UUID.randomUUID()
        fixture.addIdentity(tenant, identity)
        fixture.assign(tenant, identity, UUID.randomUUID().toString(), "stored", fixture.time, null)
        val failure = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        val storage = object : ObjectStoreReads by fixture.memory.objects {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ) = if (typeId == AssignmentGate.ROLE) throw failure
                else fixture.memory.objects.find(tx, tenantId, typeId, objectId, forUpdate)
        }
        val roles = RecordEffectiveRoles(fixture.memory.records, storage)
        fixture.memory.write(tenant) { tx ->
            assertSame(failure, assertThrows<TransactionFailed> { roles.effective(tx, tenant, identity, fixture.time) })
            assertSame(failure, assertThrows<TransactionFailed> { roles.unended(tx, tenant, identity) })
        }
    }

    /**
     * Die Zugriffssicht vereint die gespeicherte Zuweisung und die vom Anfrageport gelieferten offenen Beiträge.
     *
     * @spec SPEC-388 Nr. 1 e) (1), Beiträge im Lesestand
     * @spec SPEC-314 Nr. 1, Zugriffssicht ohne gebundene Anfragequelle
     */
    @Test
    fun `unended bewahrt gespeicherte Zuweisung und offene Anfragen derselben Rolle`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("rollen-mit-governance")
        val identity = UUID.randomUUID()
        val role = UUID.randomUUID().toString()
        val permissions = setOf("read")
        fixture.addIdentity(tenant, identity)
        fixture.defineRole(tenant, role, permissions)
        val from = fixture.time.plusSeconds(5)
        fixture.assign(tenant, identity, role, "stored", from, null)
        fixture.requestAssign(tenant, identity, role, "with-date", from, null, false)
        fixture.requestAssign(tenant, identity, role, "without-date", null, null, false)
        val stored = RoleAssignmentCandidate.Assignment("stored", role, permissions, from, null)
        val requests = listOf(
            RoleAssignmentCandidate.OpenAssignRequest("with-date", role, permissions, from, null),
            RoleAssignmentCandidate.OpenAssignRequest("without-date", role, permissions, null, null),
        )
        val rolesWithoutGovernance = RecordEffectiveRoles(fixture.memory.records, fixture.memory.objects)

        fixture.memory.write(tenant) { tx ->
            assertEquals(listOf(stored), rolesWithoutGovernance.unended(tx, tenant, identity))
            val candidates = fixture.roles.unended(tx, tenant, identity)
            val expected = setOf(stored) + requests
            assertEquals(expected, candidates.toSet())
            assertEquals(expected.size, candidates.size)
        }
    }

    /**
     * @spec SPEC-388 Nr. 1 e) (2), Vereinigung nach Ausschluss einer Anfrage
     * @spec SPEC-314 Nr. 1, Zugriffssicht ohne gebundene Anfragequelle
     */
    @Test
    fun `planned vereinigt Vormerkungen und Anfragen nach dem Ausschluss einer Anfrage`() {
        val fixture = AccessContractFixture()
        val tenant = TenantId("vormerkungen-mit-governance")
        val identity = UUID.randomUUID()
        val stored = RelationRef("access", identity, UUID.randomUUID())
        val requested = RelationRef("access", identity, UUID.randomUUID())
        val another = RelationRef("access", identity, UUID.randomUUID())
        fixture.reserve(tenant, identity, stored)
        fixture.request(tenant, identity, "overlap", stored)
        fixture.request(tenant, identity, "requested", requested)
        fixture.request(tenant, identity, "another", another)
        val plannedWithoutGovernance = RecordPlannedAccess(
            fixture.memory.records, fixture.memory.objects,
        )

        fixture.memory.write(tenant) { tx ->
            assertEquals(listOf(stored), plannedWithoutGovernance.planned(tx, tenant, identity, null, fixture.time))
            val union = setOf(stored, requested, another)
            val expected = mapOf(null to union, "overlap" to union, "requested" to setOf(stored, another))
            for ((excludedRequest, relations) in expected) {
                val actual = fixture.planned.planned(tx, tenant, identity, excludedRequest, fixture.time)
                assertEquals(relations, actual.toSet())
                assertEquals(relations.size, actual.size)
            }
        }
    }

    private fun manyAssignments(): Triple<AccessContractFixture, TenantId, UUID> {
        val fixture = AccessContractFixture()
        val tenant = TenantId("seiten-rollen")
        val identity = UUID.randomUUID()
        val role = UUID.randomUUID().toString()
        fixture.addIdentity(tenant, identity)
        fixture.defineRole(tenant, role, setOf("read"))
        (1..MANY).forEach {
            fixture.assign(tenant, identity, role, "zuweisung-$it", fixture.time.minusSeconds(60), null)
        }
        return Triple(fixture, tenant, identity)
    }

    private companion object {
        const val MANY = ACCESS_PAGE_SIZE + 1
    }
}

/** Bestand der Kataloge in den Tabellen von Access; Antragsbeiträge liefert [AccessContractRequests]. */
private class AccessContractFixture : RoleAssignments, PlannedAccess {
    val time: Instant = Instant.parse("2029-01-01T00:00:00Z")
    val memory = AccessMemory()
    private val requests = AccessContractRequests()
    val roles = RecordEffectiveRoles(memory.records, memory.objects, requests)
    val planned = RecordPlannedAccess(memory.records, memory.objects, requests)

    override fun addIdentity(tenantId: TenantId, identityId: UUID) =
        memory.write(tenantId) { tx -> ensureIdentity(tx, tenantId, identityId) }

    override fun defineRole(tenantId: TenantId, roleId: String, permissions: Set<String>) =
        memory.write(tenantId) { tx -> defineRole(tx, tenantId, roleId, permissions) }

    private fun defineRole(tx: Transaction, tenantId: TenantId, roleId: String, permissions: Set<String>) {
        memory.addObject(tx, tenantId, AssignmentGate.ROLE, UUID.fromString(roleId), mapOf(
            "name" to text(roleId), "description" to text("Vertragsrolle"),
            "permissions" to ObjectValue.TextList(permissions.toList()),
            "owners" to ObjectValue.TextList(listOf("""["https://idp.example","owner"]""")),
            "approvalRequired" to TypedValue.Bool(true),
            "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
            "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
        ))
    }

    override fun assign(
        tenantId: TenantId, identityId: UUID, roleId: String, assignmentId: String,
        validFrom: Instant, validTo: Instant?,
    ) = assign(tenantId, identityId, roleId, assignmentId, validFrom, validTo, "SCHEDULED")

    override fun assignEnded(
        tenantId: TenantId, identityId: UUID, roleId: String, assignmentId: String,
        validFrom: Instant, validTo: Instant?,
    ) = assign(tenantId, identityId, roleId, assignmentId, validFrom, validTo, "ENDED")

    fun assign(
        tenantId: TenantId, identityId: UUID, roleId: String, assignmentId: String,
        validFrom: Instant, validTo: Instant?, state: String,
    ) = memory.write(tenantId) { tx ->
        memory.insert(tx, tenantId, AssignmentGate.TABLE, Record(mapOf(
            "assignment_id" to text(assignmentId), "identity_id" to text(identityId), "role_id" to text(roleId),
            "valid_from" to text(validFrom), "valid_to" to validTo?.let { RecordValue.DateTime(it) },
            "state" to text(state), "origin_kind" to text("DIRECT"), "origin_causes" to text("{}"),
            "version" to TypedValue.Integer(1),
        )))
    }

    override fun requestAssign(
        tenantId: TenantId, identityId: UUID, roleId: String, requestId: String, validFrom: Instant?,
        validTo: Instant?, approved: Boolean,
    ) = requests.role(tenantId, identityId, OpenRoleRequest(requestId, roleId, validFrom, validTo))

    override fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef) =
        reserve(tenantId, identityId, relation, "SCHEDULED", when (relation.relationTypeId) {
            "contract-other-access" -> time.plus(Duration.ofDays(1))
            "contract-access" -> time.plus(Duration.ofDays(1)).plusSeconds(1)
            else -> null
        })

    override fun reserveExisting(tenantId: TenantId, identityId: UUID, relation: RelationRef) =
        reserve(tenantId, identityId, relation, "ACTIVE")

    override fun reserveEnded(tenantId: TenantId, identityId: UUID, relation: RelationRef) =
        reserve(tenantId, identityId, relation, "ENDED")

    fun reserve(
        tenantId: TenantId, identityId: UUID, relation: RelationRef, state: String, validTo: Instant? = null,
    ) = memory.write(tenantId) { tx ->
        ensureIdentity(tx, tenantId, identityId)
        memory.insert(tx, tenantId, "iam_access_grant", Record(mapOf(
            "grant_id" to text(UUID.randomUUID()), "offer_id" to text(UUID.randomUUID()),
            "identity_id" to text(identityId), "target_id" to text(relation.targetId),
            "relation_type_id" to text(relation.relationTypeId), "state" to text(state),
            "valid_from" to RecordValue.DateTime(time.minusSeconds(5)),
            "valid_to" to validTo?.let { RecordValue.DateTime(it) }, "origin_kind" to text("DIRECT"),
            "origin_causes" to text("{}"), "version" to TypedValue.Integer(1),
        )))
    }

    override fun request(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef) {
        addIdentity(tenantId, identityId)
        requests.relation(tenantId, identityId, requestId, relation)
    }

    private fun ensureIdentity(tx: Transaction, tenantId: TenantId, id: UUID) {
        if (memory.hasObject(tx, tenantId, AssignmentGate.IDENTITY, id)) return
        memory.addObject(tx, tenantId, AssignmentGate.IDENTITY, id, emptyMap())
    }
}

private class AccessContractRequests : OpenAccessRequests {
    private val roles = mutableMapOf<Pair<TenantId, UUID>, MutableList<OpenRoleRequest>>()
    private val relations = mutableMapOf<Pair<TenantId, UUID>, MutableMap<String, RelationRef>>()

    fun role(tenantId: TenantId, identityId: UUID, request: OpenRoleRequest) {
        roles.getOrPut(tenantId to identityId, ::mutableListOf).add(request)
    }

    fun relation(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef) {
        relations.getOrPut(tenantId to identityId, ::mutableMapOf)[requestId] = relation
    }

    override fun roleAssignments(tx: Transaction, tenantId: TenantId, identityId: UUID) =
        roles[tenantId to identityId].orEmpty()

    override fun plannedAccess(
        tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?,
    ) = relations[tenantId to identityId].orEmpty().filterKeys { it != excludedRequestId }.values.toList()
}
