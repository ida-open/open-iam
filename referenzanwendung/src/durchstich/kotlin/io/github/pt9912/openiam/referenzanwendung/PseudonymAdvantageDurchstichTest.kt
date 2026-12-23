package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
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
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Die Prüfung auf eigene Vorteile an gesetzten geschützten Werten mit freigegebenem Modell und PostgreSQL: Eine Regel
 * erlaubt das Löschen einer Identität, deren [ALIAS] bzw. [CARD] dem Wert der handelnden Person gleicht.
 */
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymAdvantageDurchstichTest {
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val tenant = TenantId("pseudonym-advantage")
    private val scope = TransactionScope.Tenant(tenant)
    private val registry = Basiskomposition.registry(listOf(AdvantageTypes), "referenzanwendung")
    private val records = PostgresRecordStore()
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val lookup = PgLookupKeys().apply { register(tenant) }
    private val signing = Freigabe()
    private val operator = Actor("https://idp.example", "operator")
    private val caller = SecurityContext(operator.principalId, "USER", operator.issuer, tenant.value, null,
        setOf("iam-admin"), now, UUID.randomUUID().toString())
    private val keys = MemoryPseudonymKeys(null, confirmationRequired = false)

    /**
     * Die gespeicherten Formen liegen unter dem früheren Schlüssel, die neue unter dem aktiven. Der Klartext der
     * handelnden Person an einer anderen Identität ist ein eigener Vorteil und wird ohne Wirkung abgewiesen; der
     * Klartext einer dritten Person gelingt. Beides gilt für einen stabilen und einen rückführbaren Wert.
     *
     * @spec SEC-530 (b)
     * @spec SPEC-388 Nr. 1 b)
     */
    @Test
    fun `der eigene Klartext an einer anderen Identität ist ein Vorteil und der eines Dritten nicht`(@TempDir work: Path) {
        val url = installDerivedSchema("pseudonym_advantage", Referenzschema.registry(registry), work)
        install(url)
        Basiskomposition(
            { DriverManager.getConnection(url.substringBefore('?'), RUNTIME_ROLE, "") }, Basiskomposition.GRANTS,
            clock = Clock { now }, registry = registry, identityLookupKeys = lookup,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            tenantPolicyEnabled = true, pseudonymKeys = keys,
        ).use { app ->
            seed(app)
            val own = create(app, "eigen")
            create(app, "dritte")
            val other = create(app, "andere")
            link(app, own)
            rotate(app)
            for (attribute in listOf(ALIAS, CARD)) {
                val before = stored(app, other)
                assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, assertThrows<BlfException>(attribute) {
                    set(app, "eigen-$attribute", before, attribute, "eigen")
                }.code, attribute)
                assertEquals(before, stored(app, other))
                set(app, "dritte-$attribute", before, attribute, "dritte")
                val form = stored(app, other).properties.getValue(attribute) as PseudonymizedValue
                assertNotEquals(before.properties[attribute], form)
            }
        }
    }

    private fun set(app: Basiskomposition, command: String, current: ObjectInstance, attribute: String, clear: String) =
        app.commands.update(caller, ObjectUpdate(command, TYPE, current.id, current.version,
            mapOf(attribute to TypedValue.Text(clear))))

    private fun stored(app: Basiskomposition, id: UUID): ObjectInstance = app.unitOfWork.execute(scope) { tx ->
        checkNotNull(objects.find(tx, tenant, TYPE, id, forUpdate = false))
    }

    private fun create(app: Basiskomposition, clear: String): UUID = app.commands.create(caller,
        ObjectCreation(clear, TYPE, listOf(ALIAS, CARD).associateWith { TypedValue.Text(clear) })).objectId

    private fun seed(app: Basiskomposition) {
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
        val model = model()
        val stand = app.rules.submit(caller, model, signing.nachweis(tenant, model)).stand
        app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
    }

    private fun link(app: Basiskomposition, own: UUID) = app.unitOfWork.execute(scope) { tx ->
        records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(operator).fields + mapOf(
            "link_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(own),
            "version" to TypedValue.Integer(1), "key_id" to TypedValue.Text("active"),
            "principal_key" to TypedValue.Text(lookup.digest(tenant, operator, "active")),
        )))
    }

    private fun rotate(app: Basiskomposition) {
        val at = now.minusSeconds(50)
        keys.retire(tenant, "mac-1", at)
        keys.introduce(tenant, "mac-2", KeyPurpose.MAC, 256, at)
        val stock = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))
        app.unitOfWork.execute(scope) { tx ->
            check(stock.compareAndSetKey(tx, tenant, null, PseudonymKeyRecord("mac-1", KeyPurpose.MAC,
                activatedAt = now.minusSeconds(100), retiredAt = at, version = 1)))
        }
    }

    private fun install(url: String) = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { sql ->
            sql.execute("CREATE ROLE $VAULT_OWNER NOLOGIN; CREATE ROLE $RUNTIME_ROLE LOGIN")
            sql.execute(PostgresVaultSetup.sql(VAULT_OWNER, RUNTIME_ROLE))
            sql.execute("GRANT USAGE ON SCHEMA public TO $RUNTIME_ROLE")
            sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO $RUNTIME_ROLE")
        }
    }

    private fun model(): ByteArray {
        val identity = mapOf("typeId" to TYPE)
        fun rule(id: String, actions: List<String>, resource: Any) =
            mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource)
        fun same(attribute: String) = rule("same_$attribute", listOf("object.delete"), identity) + mapOf(
            "condition" to mapOf("op" to "eq", "args" to listOf("resource", "subject").map { source ->
                mapOf("op" to "attr", "source" to source, "name" to attribute)
            }),
        )
        val rules = listOf(
            rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
            rule("write", listOf("object.create", "object.update", "attribute.write", "object.read"), identity),
            same(ALIAS), same(CARD),
        )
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

    private companion object {
        const val TYPE = "identity"
        const val ALIAS = "x_alias"
        const val CARD = "x_card"
        const val VAULT_OWNER = "advantage_vault_owner"
        const val RUNTIME_ROLE = "advantage_app"
    }
}

private object AdvantageTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, AdvantageIdentity::class.java)
}

@ExtendsType("identity")
private data class AdvantageIdentity(
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val x_alias: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val x_card: String?,
)
