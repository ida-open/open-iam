package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.TYPE
import io.github.pt9912.openiam.referenzanwendung.PseudonymVergleichSpeicher.Companion.K
import io.github.pt9912.openiam.referenzanwendung.PseudonymVergleichSpeicher.Companion.L
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymRegelvergleichDurchstichTest {
    private lateinit var url: String
    private val signing = Freigabe()

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("regel_vergleich", Referenzschema.registry(ProtectedValuesFixture.registry), work)
        ProtectedValuesFixture.install(url)
    }

    private inner class Probe(val world: ProtectedValuesFixture) {
        val db = PseudonymVergleichSpeicher(url, world.tenant)

        fun publish(rule: String = VALID, version: String = "1") {
            val bytes = """{"formatVersion":"1","packageId":"vergleich","version":"$version","schemaRefs":["$TYPE"],
                "rules":[{"ruleId":"gleich","typeId":"$TYPE",$rule}]}""".toByteArray()
            val admin = world.caller.copy(permissions = setOf("iam-admin"))
            world.replica(world.keys, policy = GrantPolicy(Basiskomposition.GRANTS)).use { app ->
                val stand = app.rules.submit(admin, bytes, signing.nachweis(world.tenant, bytes)).stand
                app.rules.activate(admin, stand.packageId, stand.version, stand.digest)
            }
        }

        fun link(source: UUID, target: UUID) =
            world.app.commands.createRelation(world.caller, RelationCreation("link-$source", LINK, source, target))

        fun rejected(expected: ErrorCode, work: () -> Any): BlfException {
            fun data() = db.rows().filterKeys { "audit" !in it }
            val before = data()
            val failure = assertThrows<BlfException> { work() }
            db.errorResponse(failure)
            assertEquals(expected, failure.code)
            assertTrue(before == data(), "Teilzustand bei $expected")
            return failure
        }

        fun same(id: UUID) {
            val failure = rejected(ErrorCode.VALIDATION_RULE_REJECTED) { world.update(id, "name" to "versuch") }
            assertEquals(listOf(RuleRejection("vergleich", "1", "gleich", "Equal")),
                (failure as ValidationRulesRejected).rejections)
        }

        fun afterChange(mark: () -> Unit = {}): UUID {
            val first = world.create("nick" to K)
            world.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            mark()
            val third = world.create("nick" to K)
            val different = world.create("nick" to L)
            link(third, first)
            link(different, first)
            assertTrue(world.form(first, "nick").startsWith("D1.mac-1."))
            assertTrue(world.form(third, "nick").startsWith("D1.mac-2."))
            for (table in db.tables(TYPE, "nick")) {
                assertEquals(listOf("mac-1"), db.keys(table, first))
                assertEquals(listOf("mac-1", "mac-2"), db.keys(table, third))
            }
            publish()
            same(third)
            assertEquals(2L, world.update(different, "name" to "zulässig"))
            return third
        }
    }

    private fun probe(name: String, work: Probe.() -> Unit) = ProtectedValuesFixture(url, name).use { world ->
        world.app.allowlistPort.apply(world.scope, signing.eintraege)
        val probe = Probe(world)
        probe.work()
        probe.db.scan(listOf(K, L), world.capturedSignals() + world.signals())
    }

    /**
     * @spec PSEUDO-E2E-005 Übergabe, Aktivierung und Auswertung am Einzelpfad
     * @spec LH-FA-33 Boundary Regeln
     * @spec SPEC-238 Nr. 1
     * @spec SPEC-461 Nr. 3 b)
     */
    @Test
    fun `nur Existenz und Vergleich werden veröffentlicht`() = probe("regel-grenzen") {
        val first = world.create("nick" to K)
        val equal = world.create("nick" to K)
        val different = world.create("nick" to L)
        link(equal, first)
        link(different, first)
        publish()
        same(equal)
        assertEquals(2L, world.update(different, "name" to "erlaubt"))
        val snapshot = db.rows().getValue("public.blf_rule_package_state")
        assertTrue(snapshot.isNotEmpty())
        val literal = """{"op":"literal","type":"TEXT","value":"literal"}"""
        val invalid = listOf(
            calculate(call("concat", SELF, literal)) to ".effect.value.args[0]",
            calculate(call("lower", SELF)) to ".effect.value.args[0]",
            reject(call("eq", SELF, literal)) to ".when.args[0]",
            calculate(SELF) to ".effect.value",
        )
        for ((rule, path) in invalid) {
            val failure = assertThrows<BlfException> { publish(rule, "2") }
            db.errorResponse(failure)
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(path in failure.message.orEmpty(), failure.message)
            assertEquals(snapshot, db.rows().getValue("public.blf_rule_package_state"))
            same(equal)
        }
    }

    /**
     * @spec PSEUDO-E2E-014 Regel vor und nach PURGE_KEY_FORMS
     * @spec PSEUDO-E2E-005 D1 ohne gemeinsamen Schlüssel
     * @spec SPEC-238 Nr. 1 d), e)
     * @spec LH-FA-33 Boundary c) Wechsel des Schlüssels
     */
    @Test
    fun `der vernichtete Schlüssel zählt schon vor dem Löschen der Formen nicht mehr`() = probe("regel-loeschen") {
        val third = afterChange()
        val destroyed = object : PseudonymKeyProvider by world.keys {
            override fun keys(tenantId: TenantId) = world.keys.keys(tenantId).map {
                if (it.keyId == "mac-1") it.copy(destroyedAt = world.now) else it
            }
        }
        world.replica(destroyed).use { replica ->
            val change = world.change(third, "name" to "versuch")
            fun undecidable() = rejected(ErrorCode.EVALUATION_ERROR) { replica.commands.update(world.caller, change) }
            undecidable()
            db.purge(replica, TYPE, "nick")
            undecidable()
        }
    }

    /**
     * @spec PSEUDO-E2E-015 Regel mit je einem widerrufenen oder kompromittierten Schlüssel
     * @spec SPEC-236 Nr. 3 a)
     */
    @Test
    fun `beide Sperrgründe lassen Gleichheit entscheidbar`() {
        probe("regel-widerruf") { afterChange { world.stand.revoke(world.tenant, "mac-1", world.now) } }
        probe("regel-kompromittiert") { afterChange { world.stand.compromise(world.tenant, "mac-1", world.now) } }
    }

    /**
     * @spec PSEUDO-E2E-011 (a) Ausfall und Fristüberschreitung allein bei keys
     * @spec SPEC-238 Nr. 1 f)
     * @spec LH-FA-33 Negative Zusatzwissen nicht verfügbar, Relation
     */
    @Test
    fun `die Relation gelingt erst nach Rückkehr der Schlüsselliste`() {
        for (late in listOf(false, true)) probe("regel-frist-$late") {
            val first = world.create("nick" to K)
            val third = world.create("nick" to L)
            publish()
            val release = CountDownLatch(1)
            val entered = CountDownLatch(1)
            val provider = object : PseudonymKeyProvider by world.keys {
                override fun keys(tenantId: TenantId) = world.keys.run {
                    entered.countDown()
                    release.await(10, TimeUnit.SECONDS)
                    keys(tenantId)
                }
            }
            val command = RelationCreation("anlegen", LINK, third, first)
            world.replica(if (late) provider else world.keys).use { replica ->
                if (!late) world.keys.failing = "keys"
                try {
                    rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) {
                        replica.commands.createRelation(world.caller, command)
                    }
                    if (late) assertEquals(0L, entered.count)
                } finally {
                    release.countDown()
                    world.keys.failing = null
                }
                val edge = replica.commands.createRelation(world.caller, command)
                assertTrue(db.rows().getValue("public.rel_$LINK").single().contains(edge.relationId.toString()))
            }
        }
    }

    private companion object {
        const val SELF = """{"op":"attr","source":"resource","name":"nick"}"""
        const val PEER = """{"op":"attr","source":"resource","name":"nick","path":["$LINK"]}"""
        val VALID = reject(call("and", call("exists", SELF), call("eq", SELF, PEER)))

        fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""
        fun reject(test: String) = """"when":$test,"effect":{"kind":"REJECT","code":"Equal"}"""
        fun calculate(value: String) =
            """"effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"label","value":$value}"""
    }
}
