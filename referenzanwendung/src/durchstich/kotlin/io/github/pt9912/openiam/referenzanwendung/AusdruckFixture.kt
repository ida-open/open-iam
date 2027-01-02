package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.policy.Grant
import java.math.BigDecimal
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals

internal const val PROBE_TYPE = "reg_probe"

@ObjectType(PROBE_TYPE)
private data class Probe(
    val amount: Long?,
    val other: Long?,
    @Decimal(38, 0) val wide: BigDecimal?,
    @Decimal(8, 3) val input: BigDecimal?,
    val text: String?,
    val start: LocalDate?,
    @Calculated val first: Long?,
    @Calculated val second: Long?,
    @Calculated val third: Long?,
    @Calculated @Decimal(38, 18) val result: BigDecimal?,
    @Calculated @Decimal(38, 0) val maximum: BigDecimal?,
    @Calculated @Decimal(8, 2) val scaled: BigDecimal?,
    @Calculated val label: String?,
    @Calculated val due: LocalDate?,
)

private object ProbeTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Probe::class.java)
}

internal fun attr(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""
internal fun integer(number: Long) = """{"op":"literal","type":"INTEGER","value":"$number"}"""
internal fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

internal fun calculate(target: String, expression: String) =
    """{"ruleId":"$target","typeId":"$PROBE_TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
        "attributeId":"$target","value":$expression}}"""

internal fun validateInput(condition: String) =
    """{"ruleId":"check","typeId":"$PROBE_TYPE","when":$condition,"effect":{"kind":"REJECT","code":"Denied"}}"""

internal fun probeDatabase(name: String, work: Path) =
    installDerivedSchema(name, Referenzschema.registry(probeRegistry), work)

private val probeRegistry = TypeRegistry.register("referenzanwendung", listOf(ProbeTypes))

internal fun probeApp(url: String, aufbau: Bauart? = null): Aufbau {
    val grants = Basiskomposition.GRANTS + listOf("object.create", "object.read", "object.update").map {
        Grant("iam-admin", it, PROBE_TYPE)
    }
    val basis = Grundlage({ DriverManager.getConnection(url) }, probeRegistry, grants)
    return aufbau.start(basis) {
        Basiskomposition(basis.connections, grants = basis.grants, registry = basis.registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        )
    }
}

internal class AusdruckFixture(val url: String, name: String, aufbau: Bauart? = null) : AutoCloseable {
    val app = probeApp(url, aufbau)
    val tenant = TenantId(name)
    val scope = TransactionScope.Tenant(tenant)
    val context = SecurityContext(
        "admin-1", "USER", "https://idp.example", name, null, setOf("iam-admin"), Instant.now(), UUID.randomUUID().toString(),
    )
    private val approval = Freigabe()

    init {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(scope, approval.eintraege)
    }

    fun submit(id: String, vararg rules: String): RuleStand {
        val file = """{"formatVersion":"1","packageId":"$id","version":"1","schemaRefs":["$PROBE_TYPE"],
            "rules":[${rules.joinToString()}]}""".toByteArray()
        val evidence = try {
            approval.nachweis(tenant, file)
        } catch (_: PackageFormatException) {
            // Die Freigabe liest selbst den Ausdruck. Bei Lesefehlern prüft der Katalog die unsignierte Hülle.
            val header = PackageEnvelope.read(file)
            PackageApproval(
                Basiskomposition.INSTALLATION_ID, scope, header.packageId, header.version, header.digest,
                Freigabe.POLICY, null, null,
            )
        }
        return app.rules.submit(context, file, evidence).stand
    }

    fun activate(stand: RuleStand, instance: Aufbau = app) =
        instance.rules.activate(context, stand.packageId, stand.version, stand.digest)

    fun install(id: String, vararg rules: String) {
        activate(submit(id, *rules))
        assertEquals(WorkResult(0, false), app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant)))
    }

    fun create(properties: Map<String, ObjectValue>) =
        app.commands.create(context, ObjectCreation(UUID.randomUUID().toString(), PROBE_TYPE, properties)).objectId

    fun read(id: UUID) = app.queries.get(context, PROBE_TYPE, id)

    fun claim() = checkNotNull(app.recalculation.claim(tenant))

    override fun close() = app.close()
}

internal fun AusdruckFixture.active() = rows(
    "SELECT package_id FROM blf_rule_package_state WHERE tenant_id = ? AND active_digest IS NOT NULL ORDER BY package_id",
) { it.getString(1) }

internal fun <T> AusdruckFixture.rows(sql: String, read: (ResultSet) -> T): List<T> =
    DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { result ->
                buildList { while (result.next()) add(read(result)) }
            }
        }
    }
