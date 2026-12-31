package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ReidentificationKernelContractTest {
    /**
     * @spec SPEC-239 Nr. 4 b) Versuche der Auflösung je Backend, auch vor einer Abweisung
     * @spec SPEC-299 Nr. 2 c) Zähler der Kernfixture
     */
    @Test
    fun `die Fixture zählt auch Schlüsselzustand Zufall und Mandantenoperationen je Backend`() {
        val fixture = ReidentificationKernelFixture()
        val tenant = ContractTenants.A
        val keys = fixture.pseudo.keys
        val vault = fixture.pseudo.vault
        fun counts() = ResolutionOutage.entries.associateWith(fixture::resolutionCallCount)
        fun checkCall(backend: ResolutionOutage, name: String, call: () -> Unit) {
            val before = counts()
            call()
            assertEquals(before + (backend to before.getValue(backend) + 1), counts(), name)
        }
        checkCall(ResolutionOutage.KEY_PROVIDER, "keyState") { keys.keyState(tenant, "vault-1") }
        checkCall(ResolutionOutage.KEY_PROVIDER, "randomBytes") { keys.randomBytes(32) }
        checkCall(ResolutionOutage.KEY_PROVIDER, "destroyKeys") {
            assertThrows<IllegalStateException> { keys.destroyKeys(tenant) }
        }
        checkCall(ResolutionOutage.VAULT, "eraseTenant") {
            fixture.world.unit.execute(TransactionScope.Tenant(tenant)) { vault.eraseTenant(it, tenant, 1) }
        }
    }

    /**
     * @spec SPEC-300 Nr. 3 b) und d) Code und gespeicherte Freigaben
     * @spec SPEC-239 Nr. 3 f) keine Freigabe bei gesperrtem Mandanten
     */
    @Test
    fun `ein erstes request bei gesperrtem Mandanten hinterlässt keine Freigabe`() {
        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            val fixture = ReidentificationKernelFixture()
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            actors.request()
            val before = fixture.grantCount(actors.tenantId)
            assertEquals(1L, before)
            fixture.setTenantState(actors.tenantId, state)
            val failure = assertThrows<BlfException> { actors.request() }
            assertEquals(ErrorCode.TENANT_SUSPENDED, failure.code, state.name)
            assertEquals(before, fixture.grantCount(actors.tenantId), state.name)
        }
    }

    /** Zugänge der Rückführung mit einer Lesung des Objekts; vor [run] steht der Speicher auf der eigenen Antwort. */
    private val accesses = mapOf<String, (ReidentificationKernelFixture, () -> Unit) -> Any?>(
        "request" to { fixture, deliver ->
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            deliver()
            actors.request(listOf("email")).version()
        },
        "replay" to { fixture, deliver ->
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            val first = actors.request(listOf("email"))
            deliver()
            actors.commands = 0
            actors.request(listOf("email")) == first
        },
        "approve" to { fixture, deliver ->
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            val grant = actors.request(listOf("email"))
            deliver()
            actors.decide(actors.approver, grant)
        },
        "read" to { fixture, deliver ->
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            val grant = actors.request(listOf("email"))
            deliver()
            listOf(actors.requester, actors.approver).map { fixture.subject().port.read(it, grant).status }
        },
        "execute" to { fixture, deliver ->
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            val grant = actors.request(listOf("email"))
            actors.decide(actors.approver, grant)
            deliver()
            actors.execute(actors.requester, grant).values.keys
        },
    )

    /** Ergebnis bzw. Code, Text und Ursache, danach Fragen, Zahl der Freigaben und Zugriffe auf die Auflösung. */
    private fun observed(name: String, row: (ObjectInstance?) -> ObjectInstance?): List<Any?> {
        val fixture = ReidentificationKernelFixture()
        var calls = emptyList<Int>()
        fun resolutions() = ResolutionOutage.entries.map { fixture.resolutionCallCount(it).toInt() }
        val result = try {
            accesses.getValue(name)(fixture) {
                fixture.served = row
                fixture.asked.clear()
                calls = resolutions()
            }
        } catch (failure: BlfException) {
            listOf(failure.code, failure.message, failure.cause)
        }
        return listOf(result, fixture.asked.toList(), fixture.grantCount(ContractTenants.A),
            resolutions().zip(calls) { after, before -> after - before })
    }

    /**
     * S3: Jeder Zugang fragt und wirkt bei einem Objekt eines anderen Mandanten wie bei fehlendem Objekt; am eigenen
     * Objekt gilt die Frage diesem Objekt.
     *
     * @spec SPEC-300 Nr. 5 und 6 Objekt der Rückführung
     */
    @Test
    fun `ein fremdes Objekt gilt der Rückführung als fehlend`() {
        val missing = listOf(ErrorCode.OBJECT_NOT_FOUND, "OBJECT_NOT_FOUND", null)
        val results = mapOf(
            "request" to (4 to missing), "replay" to (true to true), "approve" to (Unit to Unit),
            "read" to (List(2) { GrantStatus.REQUESTED } to List(2) { GrantStatus.REQUESTED }),
            "execute" to (setOf("email") to missing),
        )
        for ((name, expected) in results) {
            val own = observed(name) { it }
            val gone = observed(name) { null }
            assertEquals(expected, own.first() to gone.first(), name)
            for ((seen, kind) in listOf(own to ResourceKind.OBJECT, gone to ResourceKind.ALL_OF_TYPE)) {
                val questions = (seen[1] as List<*>).flatMap { it as List<*> }.map { (it as Question).resource }
                assertEquals(setOf(kind), questions.map { it.kind }.toSet(), name)
                assertEquals(setOf(kind == ResourceKind.OBJECT), questions.map { it.objectId != null }.toSet(), name)
            }
            val reads = if (name in setOf("read", "replay")) 2 else 1
            assertEquals(List(reads) { StoreAnswers.FOREIGN_ROW }, storeMessages {
                assertEquals(gone, observed(name) { it?.copy(tenantId = ContractTenants.B) }, name)
            }, name)
        }
    }

    /**
     * S3a: Ein eigenes Objekt anderer Kennung oder anderen Typs beendet jeden Zugang vor der ersten Frage.
     *
     * @spec SPEC-441 Nr. 1 a) Objekt anderer Kennung oder anderen Typs
     */
    @Test
    fun `ein eigenes Objekt anderer Kennung ist der Rückführung ein Portausfall`() {
        val wrong = listOf<(ObjectInstance?) -> ObjectInstance?>(
            { it?.copy(id = UUID(9, 9)) }, { it?.copy(typeId = "person") },
        )
        for (name in accesses.keys) for (row in wrong) {
            assertEquals(listOf(StoreAnswers.BROKEN), storeMessages {
                val seen = observed(name, row)
                assertEquals(listOf(ErrorCode.PERSISTENCE_UNAVAILABLE, "PERSISTENCE_UNAVAILABLE", null), seen[0], name)
                assertEquals(emptyList<Any>(), seen[1], name)
                assertEquals(if (name == "request") 0L else 1L, seen[2], name)
                assertEquals(listOf(0, 0), seen[3], name)
            }, name)
        }
    }
}
