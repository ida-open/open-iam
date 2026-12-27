package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.ReceivedSignal
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** SEC-05 an gespeicherten Objekten, Rechenaufträgen und Outbox der Basiskomposition. */
class EngineLimitsDurchstichTest {
    private val freigabe = Freigabe()
    private val tenant = "grenzen"
    private val observer = MemoryObservability(null)
    private val id = TenantId(tenant)
    private val registry = TypeRegistry.register("referenzanwendung", listOf(LimitTypes))
    private lateinit var url: String

    private fun context(tenant: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    private fun open(limits: EngineLimits = EngineLimits()) = Basiskomposition(
        { DriverManager.getConnection(url) }, registry = registry, engineLimits = limits,
        engineObservability = observer,
        grants = Basiskomposition.GRANTS + listOf("object.create", "object.read", "object.update").map {
            Grant("iam-admin", it, "measure")
        },
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )

    private fun prepare(work: Path, rules: String) = prepare(work, listOf(rules))

    private fun prepare(work: Path, packages: List<String>) {
        url = installDerivedSchema(
            "limits_${UUID.randomUUID().toString().replace("-", "")}", Referenzschema.registry(registry), work,
        )
        open().use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(id, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(TransactionScope.Tenant(id), freigabe.eintraege)
            for ((index, item) in packages.withIndex()) {
                val file = content(item, index)
                val stand = app.rules.submit(context(tenant), file, freigabe.nachweis(id, file)).stand
                app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
            }
            val scope = WorkScope.Tenant(id)
            do {
                val result = app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, scope)
                assertEquals(0, result.processed)
            } while (result.more)
        }
    }

    private fun content(rules: String, index: Int = 0) = """
        {"formatVersion":"1","packageId":"limits$index","version":"1","schemaRefs":["measure"],"rules":[$rules]}
    """.trimIndent().toByteArray()

    private fun attr(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

    private fun calculate(name: String, expression: String) = """
        {"ruleId":"$name","typeId":"measure","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
          "attributeId":"$name","value":$expression}}
    """.trimIndent()

    /** @spec SPEC-057 SEC-05 (f) Zyklische Eingaben und eine gesenkte Grenze am Relationspfad. */
    @Test
    fun `Selbstbezuege scheitern und die Rueckkehr ueber die zweite Kante liest das Ausgangsobjekt`(
        @TempDir work: Path,
    ) {
        val path = """{"op":"attr","source":"resource","name":"name","path":["follows","follows"]}"""
        val rule = calculate("level1", path)
        prepare(work, rule)
        open().use { app ->
            val same = calculate("level1", attr("level1"))
            val loop = calculate("level1", attr("level2")) + "," + calculate("level2", attr("level1"))
            for (draft in listOf(same, loop)) {
                val file = content(draft).decodeToString().replace("\"version\":\"1\"", "\"version\":\"2\"")
                    .toByteArray()
                val code = assertThrows<BlfException> {
                    app.rules.submit(context(tenant), file, freigabe.nachweis(id, content(rule)))
                }.code
                assertEquals(ErrorCode.RULE_CYCLE_DETECTED, code)
            }
            val first = create(app, "A").objectId
            val second = app.commands.create(context(tenant), ObjectCreation(
                "other", "measure", mapOf("name" to TypedValue.Text("B")),
            )).objectId
            app.unitOfWork.execute(TransactionScope.Tenant(id)) { tx ->
                for ((from, to) in listOf(first to second, second to first)) {
                    app.relations.insert(tx, id, RelationInstance(
                        id, UUID.randomUUID(), "follows", from, to, 1,
                    ), fixtureOperationCauses)
                }
            }
            val pending = app.recalculation.claim(id).orEmpty()
            assertEquals(setOf(first, second), pending.map { it.objectId }.toSet())
            pending.forEach { assertEquals(JobOutcome.COMPLETED, app.recalculation.process(it)) }
            val saved = app.queries.get(context(tenant), "measure", first)
            assertEquals(TypedValue.Text("A"), saved.properties["level1"])
            open(EngineLimits(maxDepth = 1)).use { lowered ->
                lowered.commands.update(context(tenant), ObjectUpdate(
                    "rename", "measure", first, 2, mapOf("name" to TypedValue.Text("neu")),
                    checkNotNull(registry.snapshot("measure")).version,
                ))
                val before = lowered.queries.get(context(tenant), "measure", first)
                val count = outbox()
                val job = lowered.recalculation.claim(id).orEmpty().single()
                assertEquals(first, job.objectId)
                assertEquals(JobOutcome.RETRY, lowered.recalculation.process(job))
                assertAbort("maxDepth")
                assertEquals(before, lowered.queries.get(context(tenant), "measure", first))
                assertEquals(count, outbox())
            }
        }
    }

    private fun create(app: Basiskomposition, name: String) =
        app.commands.create(context(tenant), ObjectCreation("seed", "measure", mapOf("name" to TypedValue.Text(name))))

    private fun assertAbort(limit: String) {
        observer.export()
        val entry = observer.received().filterIsInstance<ReceivedSignal.Log>()
            .single { it.fields["code"] == ErrorCode.EVALUATION_BUDGET_EXCEEDED.name }
        assertEquals(limit, entry.fields["limit"])
    }

    private fun outbox() = DriverManager.getConnection(url).use { db ->
        db.createStatement().use { statement ->
            statement.executeQuery("SELECT count(*) FROM blf_outbox WHERE tenant_id = '$tenant'").use {
                check(it.next())
                it.getInt(1)
            }
        }
    }

    /** @spec SPEC-057 SEC-05 (a), (c), (d) Jede abgebrochene Validierung lässt den Schreibstand unangetastet. */
    @Test
    fun `Validierungsabbruch laesst Objekt und Ereignisse gleich`(@TempDir work: Path) {
        prepare(work, """
            {"ruleId":"ban","typeId":"measure","when":{"op":"eq","args":[${attr("name")},
              {"op":"literal","type":"TEXT","value":"verboten"}]},"effect":{"kind":"REJECT","code":"Denied"}}
        """.trimIndent())
        val created = open().use { create(it, "alt") }
        val count = outbox()
        var ticks = 0L
        val cases = listOf(
            EngineLimits(maxSteps = 2) to "maxSteps",
            EngineLimits(maxDepth = 1) to "maxDepth",
            EngineLimits(maxInputBytes = 2) to "maxInputBytes",
            EngineLimits(maxInputBytes = 2) to "maxInputBytes",
            EngineLimits(maxDuration = 1) { ticks.also { ticks += 1_000_001 } } to null,
        )
        for ((limits, limit) in cases) open(limits).use { app ->
            val before = app.queries.get(context(tenant), "measure", created.objectId)
            val failure = assertThrows<BlfException> {
                app.commands.update(context(tenant), ObjectUpdate(
                    "update", "measure", created.objectId, 1, mapOf("name" to TypedValue.Text("neu")),
                    checkNotNull(registry.snapshot("measure")).version,
                ))
            }
            if (limit == null) assertEquals(ErrorCode.EVALUATION_TIMEOUT, failure.code)
            else {
                assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
                assertEquals("limit=$limit", failure.message)
            }
            assertEquals(before, app.queries.get(context(tenant), "measure", created.objectId))
            assertEquals(count, outbox())
        }
    }

    /** @spec SPEC-057 SEC-05 (b) Ebene elf überschreitet die Wertgrenze. */
    @Test
    fun `zehn Verdopplungen bleiben nach Abbruch der elften erhalten`(@TempDir work: Path) {
        val chain = (1..16).map { n ->
            val input = attr(if (n == 1) "name" else "level${n - 1}")
            calculate("level$n", """{"op":"concat","args":[$input,$input]}""")
        }
        prepare(work, chain)
        open(EngineLimits(maxInputBytes = 4_194_304)).use { app ->
            val seed = "a".repeat(1024)
            val created = create(app, seed)
            val initial = outbox()
            var failed = false
            var rounds = 0
            while (!failed) {
                check(++rounds <= 16)
                val claimed = app.recalculation.claim(id).orEmpty()
                check(claimed.isNotEmpty())
                for (job in claimed) {
                    val outcome = app.recalculation.process(job)
                    if (outcome == JobOutcome.RETRY) {
                        assertEquals("limits10", job.ruleVersion.packageId)
                        failed = true
                    } else assertEquals(JobOutcome.COMPLETED, outcome)
                }
            }
            assertAbort("maxValueBytes")
            val stored = app.queries.get(context(tenant), "measure", created.objectId)
            for (n in 1..16) {
                val expected = if (n <= 10) TypedValue.Text(seed.repeat(1 shl n)) else null
                assertEquals(expected, stored.properties["level$n"])
            }
            assertEquals(initial + 10, outbox())
        }
    }

    /** @spec SPEC-057 SEC-05 (e) Genau vier Schritte, zwei Ebenen, drei Eingabe- und vier Wertbytes. */
    @Test
    fun `auf jeder Grenze entsteht der Zielwert`(@TempDir work: Path) {
        val value = """{"op":"concat","args":[${attr("name")},{"op":"literal","type":"TEXT","value":"!"}]}"""
        prepare(work, calculate("level1", value))
        open(EngineLimits(maxSteps = 4, maxDepth = 2, maxInputBytes = 3, maxValueBytes = 4)).use { app ->
            val created = create(app, "Ada")
            val job = app.recalculation.claim(id).orEmpty().single()
            assertEquals(JobOutcome.COMPLETED, app.recalculation.process(job))
            val saved = app.queries.get(context(tenant), "measure", created.objectId)
            assertEquals(TypedValue.Text("Ada!"), saved.properties["level1"])
        }
    }
}

private object LimitTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Measure::class.java)
}

@ObjectType("measure")
@Relation(id = "follows", target = "measure", max = 1)
private data class Measure(
    val name: String,
    @Calculated val level1: String?,
    @Calculated val level2: String?,
    @Calculated val level3: String?,
    @Calculated val level4: String?,
    @Calculated val level5: String?,
    @Calculated val level6: String?,
    @Calculated val level7: String?,
    @Calculated val level8: String?,
    @Calculated val level9: String?,
    @Calculated val level10: String?,
    @Calculated val level11: String?,
    @Calculated val level12: String?,
    @Calculated val level13: String?,
    @Calculated val level14: String?,
    @Calculated val level15: String?,
    @Calculated val level16: String?,
)
