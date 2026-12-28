package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.types.access.Role
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
class PseudonymPolicyDurchstichTest {
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val tenant = TenantId("pseudonym-condition")
    private val scope = TransactionScope.Tenant(tenant)
    private val registry = Basiskomposition.registry(listOf(ConditionTypes), "referenzanwendung")
    private val records = PostgresRecordStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val lookup = PgLookupKeys().apply { register(tenant) }
    private val signing = Freigabe()
    private val operator = Actor("https://idp.example", "operator")
    private val caller = SecurityContext(operator.principalId, "USER", operator.issuer, tenant.value, null,
        setOf("iam-admin"), now, UUID.randomUUID().toString())
    private val keys = MemoryPseudonymKeys(null, confirmationRequired = false)

    /**
     * @spec SPEC-385 Nr. 4 a) Unbekannte Vergleiche bei Anlage, bestimmter gespeicherter Vergleich
     * @spec PSEUDO-E2E-005 Ausgelieferte Policy bei einem gesetzten stabilen Wert und einem Token
     */
    @Test
    fun `die gesetzte Position bleibt unbekannt und die gespeicherte ist vergleichbar`(@TempDir work: Path) {
        for (attribute in listOf(ALIAS, CARD)) {
            for (deny in listOf(true, false)) {
                exercise(work, attribute, deny)
            }
        }
    }

    private fun exercise(work: Path, attribute: String, deny: Boolean) {
        val url = installDerivedSchema("pseudonym_condition_${attribute}_$deny", Referenzschema.registry(registry), work)
        install(url)
        Basiskomposition(
            { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") }, Basiskomposition.GRANTS,
            clock = Clock { now }, registry = registry, identityLookupKeys = lookup,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            tenantPolicyEnabled = true, pseudonymKeys = keys,
        ).use { app ->
            seed(app, attribute, deny)
            val command = ObjectCreation("neu-$attribute", TYPE, mapOf(attribute to TypedValue.Text("probe")))
            val before = counts(url)
            val failure = assertThrows<BlfException> { app.commands.create(caller, command) }
            assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
            assertEquals(before, counts(url))
            val own = insert(app, attribute)
            assertEquals(own, app.queries.get(caller, TYPE, own.id))
        }
    }

    private fun insert(app: Basiskomposition, attribute: String): ObjectInstance = app.unitOfWork.execute(scope) { tx ->
        val snapshot = checkNotNull(registry.snapshot(TYPE))
        val fixture = "A".repeat(43)
        val mode = attribute == ALIAS
        val form = if (mode) "D1.mac-1.$fixture" else "T1.$fixture"
        val instance = ObjectInstance(tenant, UUID.randomUUID(), TYPE, snapshot.version, 1,
            mapOf(attribute to PseudonymizedValue(form)))
        val forms = if (mode) mapOf(attribute to listOf(EqualityForm("mac-1", form))) else emptyMap()
        val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        objects.insert(tx, tenant, instance, forms, mapOf("\$id" to causes, attribute to causes))
        instance
    }

    private fun counts(url: String): Map<String, Long> = DriverManager.getConnection(url).use { admin ->
        val tables = admin.createStatement().use { sql ->
            sql.executeQuery("SELECT table_schema || '.' || table_name FROM information_schema.columns " +
                "WHERE column_name = 'tenant_id' AND table_schema IN ('public', 'blf_vault')").use { rows ->
                buildList { while (rows.next()) add(rows.getString(1)) }
            }
        }
        tables.filter { it.startsWith("blf_vault.") || it.contains("identity") || it.contains("equality") }
            .associateWith { table ->
                admin.prepareStatement("SELECT count(*) FROM $table WHERE tenant_id = ?").use { sql ->
                    sql.setString(1, tenant.value)
                    sql.executeQuery().use { rows -> check(rows.next()); rows.getLong(1) }
                }
            }
    }

    private fun seed(app: Basiskomposition, attribute: String, deny: Boolean) {
        keys.introduce(tenant, "mac-1", KeyPurpose.MAC, 256, now.minusSeconds(100))
        keys.introduce(tenant, "vault-1", KeyPurpose.VAULT, 256, now.minusSeconds(100))
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        app.unitOfWork.execute(scope) { tx ->
            records.insert(tx, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(tx, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text("UTC"))))
        }
        app.allowlistPort.apply(scope, signing.eintraege)
        val model = model(attribute, deny)
        val stand = app.rules.submit(caller, model, signing.nachweis(tenant, model)).stand
        app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
    }

    private fun model(attribute: String, deny: Boolean): ByteArray {
        val identity = mapOf("typeId" to TYPE)
        fun rule(id: String, actions: List<String>, resource: Any) =
            mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource)
        val compare = mapOf("op" to "eq", "args" to listOf("resource", "resource").map { source ->
            mapOf("op" to "attr", "source" to source, "name" to attribute)
        })
        val conditional = rule("compare", listOf("object.create", "object.read"), identity) + mapOf(
            "effect" to if (deny) "PROHIBITION" else "ALLOWANCE",
            "condition" to if (deny) mapOf("op" to "not", "args" to listOf(compare)) else compare,
        )
        val rules = listOf(
            rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
            rule("write", listOf("object.update", "attribute.write"), identity), conditional,
        ) + if (deny) listOf(rule("baseline", listOf("object.create", "object.read"), identity)) else emptyList()
        val objectId = "00000000-0000-0000-0000-000000000301"
        val case = mapOf("caseId" to "write", "expected" to "ALLOW",
            "state" to mapOf(
                "identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
                "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                "objects" to listOf(identity + mapOf("objectId" to objectId, "attributes" to emptyMap<String, Any>(),
                    "undetermined" to emptyList<String>())),
            ),
            "request" to mapOf(
                "principal" to mapOf("issuer" to operator.issuer, "principalId" to "probe"),
                "action" to "object.update", "resource" to identity + mapOf("kind" to "OBJECT", "objectId" to objectId),
            ))
        val policy = mapOf("rules" to rules, "testCases" to listOf(case), "protectedAttributes" to emptyList<String>())
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "pseudonym-advantage", "version" to "1", "policyModel" to policy,
        )).toByteArray()
    }

    private fun install(url: String) = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { sql ->
            for (role in listOf("$VAULT_OWNER NOLOGIN", "$RUNTIME_ROLE LOGIN")) {
                sql.execute("DO \$\$ BEGIN CREATE ROLE $role; EXCEPTION WHEN duplicate_object THEN NULL; END \$\$")
            }
            sql.execute(PostgresVaultSetup.sql(VAULT_OWNER, RUNTIME_ROLE))
            sql.execute("GRANT USAGE ON SCHEMA public TO $RUNTIME_ROLE")
            sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $RUNTIME_ROLE")
        }
    }

    private companion object {
        const val TYPE = "identity"
        const val ALIAS = "x_alias"
        const val CARD = "x_card"
        const val VAULT_OWNER = "condition_vault_owner"
        const val RUNTIME_ROLE = "condition_app"
    }
}

private object ConditionTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, ConditionIdentity::class.java)
}

@ExtendsType("identity")
private data class ConditionIdentity(
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val x_alias: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_card: String?,
)
