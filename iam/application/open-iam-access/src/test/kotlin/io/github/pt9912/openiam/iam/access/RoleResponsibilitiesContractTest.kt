package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.Responsibilities
import io.github.pt9912.openiam.blf.testing.ResponsibilitySourceContract
import io.github.pt9912.openiam.blf.testing.ResponsibilitySubject
import io.github.pt9912.openiam.iam.access.AccessMemory.Companion.text
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * [RoleResponsibilities] über dem gebundenen Double von `ObjectStore` aus [AccessMemory], das jeden Aufruf der Quelle
 * zählt. Die Zuordnung der Owner-Principals zu Identitäten und das Ruhen ihrer Stellung liefert [ResponsibilityFixture]
 * als `RoleOwnerSource`; ein Principal ohne Zuordnung hat keine Identität.
 */
class RoleResponsibilitiesContractTest {
    /**
     * Der ISO-01-Katalog der Verantwortlichkeitsquelle: Paare je Mandant, `dormant` genau dann, wenn alle beitragenden
     * Stellungen ruhen, `count` als Zahl der Paare, leere Antwort für unbekannte und mandantenfremde Kennungen und
     * `ScopeViolation` vor dem ersten Aufruf an den Objektspeicher.
     *
     * @spec SPEC-388 Nr. 1 e) (3)
     * @spec SPEC-388 Nr. 1 e) (4)
     * @spec SPEC-304 Nr. 1
     * @spec LH-FA-36 Baustein der Isolation: Verantwortlichkeiten an Rollen
     */
    @Test
    fun `Verantwortlichkeitsquelle hält den ISO-01-Katalog über den Objektspeicher im Speicher`() {
        ResponsibilitySourceContract.run("memory-objects") {
            val fixture = ResponsibilityFixture()
            ResponsibilitySubject(fixture.source, fixture, fixture.memory.unitOfWork, fixture.memory.accesses)
        }.assertPassed()
    }

    /**
     * `rolesOf` ist vollständig über mehr Rollen, als eine Seite des Objektspeichers fasst.
     *
     * @spec SPEC-388 Nr. 1
     * @spec SPEC-388 Nr. 1 e) (3)
     */
    @Test
    fun `rolesOf nennt jede Rolle der Identität auch über mehrere Seiten`() {
        val fixture = ResponsibilityFixture()
        val identity = UUID.randomUUID()
        val owner = Actor("https://idp.example", "owner")
        val roles = (1..ACCESS_PAGE_SIZE + 1).map { UUID.randomUUID().toString() }
        roles.forEach { fixture.addOwner(TENANT, it, owner, identity, dormant = false) }

        val result = fixture.read(TENANT) { fixture.source.rolesOf(it, TENANT, identity) }

        assertEquals(roles.map { ResponsibleRole(it, false) }.toSet(), result.roles.toSet())
        assertEquals(roles.size.toLong(), result.count)
    }

    /**
     * Ein Owner-Principal, den der Mandant keiner Identität zuordnet, trägt kein Paar bei: `ownersOf` nennt allein die
     * zugeordneten Identitäten, und `count` zählt nur sie.
     *
     * @spec SPEC-388 Nr. 1 e) (3)
     */
    @Test
    fun `ein Owner-Principal ohne zugeordnete Identität trägt kein Paar bei`() {
        val fixture = ResponsibilityFixture()
        val identity = UUID.randomUUID()
        val role = UUID.randomUUID().toString()
        fixture.addOwner(TENANT, role, Actor("https://idp.example", "zugeordnet"), identity, dormant = true)
        fixture.addUnassignedOwner(TENANT, role, Actor("https://idp.example", "ohne-identitaet"))

        val result = fixture.read(TENANT) { fixture.source.ownersOf(it, TENANT, role) }

        assertEquals(OwnersOfRole(1, listOf(Responsible(identity, true))), result)
        assertEquals(
            RolesOfIdentity(1, listOf(ResponsibleRole(role, true))),
            fixture.read(TENANT) { fixture.source.rolesOf(it, TENANT, identity) },
        )
    }

    /**
     * Eine Rollenkennung, die keine Kennung einer Rolle des Mandanten ist, nennt eine unbekannte Rolle: `ownersOf`
     * liefert keinen Eintrag und `count = 0`.
     *
     * @spec SPEC-388 Nr. 1 e) (4)
     */
    @Test
    fun `eine Rollenkennung ohne Form einer Kennung nennt eine unbekannte Rolle`() {
        val fixture = ResponsibilityFixture()

        assertEquals(
            OwnersOfRole(0, emptyList()),
            fixture.read(TENANT) { fixture.source.ownersOf(it, TENANT, "keine-kennung") },
        )
    }

    private companion object {
        val TENANT = TenantId("tenant-verantwortung")
    }
}

/** Rollen mit `owners` im Objektspeicher und die Zuordnung ihrer Principals zu Identitäten. */
private class ResponsibilityFixture : Responsibilities {
    val memory = AccessMemory()
    private val assigned = mutableMapOf<Triple<TenantId, String, Actor>, Responsible>()
    private val owners = mutableMapOf<Pair<TenantId, String>, MutableList<String>>()
    val source = RoleResponsibilities(memory.objects) { _, tenantId, roleId, principal ->
        assigned[Triple(tenantId, roleId, principal)]
    }

    fun <T> read(tenantId: TenantId, work: (Transaction) -> T): T = memory.write(tenantId, work)

    override fun addOwner(tenantId: TenantId, roleId: String, principal: Actor, identityId: UUID, dormant: Boolean) {
        assigned[Triple(tenantId, roleId, principal)] = Responsible(identityId, dormant)
        addUnassignedOwner(tenantId, roleId, principal)
        memory.write(tenantId) { tx ->
            if (!memory.hasObject(tx, tenantId, AssignmentGate.IDENTITY, identityId)) {
                memory.addObject(tx, tenantId, AssignmentGate.IDENTITY, identityId, emptyMap())
            }
        }
    }

    fun addUnassignedOwner(tenantId: TenantId, roleId: String, principal: Actor) = memory.write(tenantId) { tx ->
        val id = UUID.fromString(roleId)
        val pair = CanonicalJson.write(listOf(principal.issuer, principal.principalId))
        val values = role(roleId, owners.getOrPut(tenantId to roleId, ::mutableListOf).apply { add(pair) })
        if (memory.hasObject(tx, tenantId, AssignmentGate.ROLE, id)) {
            memory.replaceObject(tx, tenantId, AssignmentGate.ROLE, id, values)
        } else {
            memory.addObject(tx, tenantId, AssignmentGate.ROLE, id, values)
        }
    }

    private fun role(roleId: String, owners: List<String>) = mapOf(
        "name" to text(roleId), "description" to text("Verantwortungsrolle"),
        "permissions" to ObjectValue.TextList(listOf("read")), "owners" to ObjectValue.TextList(owners.toList()),
        "approvalRequired" to TypedValue.Bool(true),
        "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
        "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
    )
}
