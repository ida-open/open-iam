package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.referenzanwendung.komposition.KatalogAusschnitt
import io.github.pt9912.openiam.referenzanwendung.komposition.Referenzwerte
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.nio.file.Path
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.Base64
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Übernahme, Freigabe und Schlüsselhistorie über Datenhaltung und Regelkatalog der Basiskomposition mit PostgreSQL
 * (SPEC-336), in einer eigenen Datenbank.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantAllowlistPostgresTest {
    private lateinit var url: String
    private val freigabe = freigabe()
    private val other = freigabe()

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_allowlist", Referenzschema.registry(Referenzwerte.registry()), work)
    }

    /** @spec SPEC-336 Nr. 1 Mandant und Initialisierung */
    @Test
    fun `Mandanten gesperrt, geloescht und getrennt`() {
        app().use { application ->
            val good = tenant(application)
            val blocked = tenant(application, TenantState.SUSPENDED)
            val pending = tenant(application, TenantState.DELETION_PENDING)
            val deleted = tenant(application, TenantState.DELETED)
            val isolated = tenant(application)
            val port = application.allowlistPort
            port.apply(good, freigabe.eintraege)
            for (scope in listOf(blocked, pending)) {
                assertCode(ErrorCode.TENANT_SUSPENDED) { port.apply(scope, freigabe.eintraege) }
                assertTrue(allowlistEvents(application, scope).isEmpty())
            }
            for (scope in listOf(deleted, scope())) {
                assertCode(ErrorCode.TENANT_UNKNOWN) { port.apply(scope, freigabe.eintraege) }
                assertTrue(allowlistEvents(application, scope).isEmpty())
            }
            assertEquals(AllowlistState(0, false), port.apply(isolated, emptyList()))
            assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
                val file = Referenzwerte.anzeigename()
                application.rules.submit(context(isolated), file, freigabe.nachweis(isolated.tenantId, file))
            }
            application.close()
            assertCode(ErrorCode.NOT_INITIALIZED) { port.apply(good, emptyList()) }
        }
    }

    /** @spec SPEC-185 Anm. 2 Signaturprüfung mit gemischter Schlüsselhistorie nach Rotation */
    @Test
    fun `Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln`() {
        app(legacyKeys = freigabe.eintraege).use { application ->
            val tenant = tenant(application)
            application.allowlistPort.apply(tenant, freigabe.eintraege)
            val file = Referenzwerte.anzeigename()
            val firstApproval = freigabe.nachweis(tenant.tenantId, file, freigabe = false)
            val stand = application.rules.submit(context(tenant), file, firstApproval).stand
            val legacy = listOf(null)
            assertEquals(listOf(1L), receiptVersions(application, tenant, stand, stripVersion = true))
            assertEquals(legacy, receiptVersions(application, tenant, stand))

            application.allowlistPort.apply(tenant, listOf(freigabe.eintraege.first(), other.eintraege.last()))
            val approval = other.nachweis(tenant.tenantId, file).copy(author = null)
            assertEquals(stand, application.rules.submit(context(tenant), file, approval).stand)
            assertEquals(listOf(null, 2L), receiptVersions(application, tenant, stand))
            assertEquals(stand, activate(application, tenant, stand))
            application.allowlistPort.apply(tenant, other.eintraege)
            assertEquals(stand, load(application, tenant, stand))
            app(legacyKeys = other.eintraege).use { incorrect ->
                assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { load(incorrect, tenant, stand) }
            }
        }
    }

    /** @spec SPEC-336 Nr. 2 und Nr. 3 Übernahme und No-op */
    @Test
    fun `Zwei Replikate schreiben denselben Stand einmal und weitere Staende lueckenlos`() {
        app().use { first ->
            app().use { second ->
                val tenant = tenant(first)
                val equal = parallel(
                    { first.allowlistPort.apply(tenant, freigabe.eintraege) },
                    { second.allowlistPort.apply(tenant, freigabe.eintraege.reversed()) },
                )
                assertEquals(setOf(AllowlistState(1, true), AllowlistState(1, false)), equal.toSet())
                val distinct = parallel(
                    { first.allowlistPort.apply(tenant, other.eintraege) },
                    { second.allowlistPort.apply(tenant, freigabe.eintraege + ecKey()) },
                )
                assertEquals(setOf(AllowlistState(2, true), AllowlistState(3, true)), distinct.toSet())
                assertEquals(listOf(1L, 2L, 3L), allowlistEvents(first, tenant).map { it.objectRef.version })
            }
        }
    }

    /** @spec SPEC-336 Nr. 5 Instanzsperre nach Auditfehler */
    @Test
    fun `Auditfehler rollt Liste zurueck und sperrt nur die meldende Instanz bis zum No-op`() {
        app().use { failed ->
            app().use { replica ->
                val tenant = tenant(failed)
                val before = freigabe.eintraege
                failed.allowlistPort.apply(tenant, before)
                val current = submit(failed, tenant, "1.0.0")
                val next = submit(replica, tenant, "1.0.1")
                activate(failed, tenant, current)

                failAudit(tenant, true)
                try {
                    assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) { failed.allowlistPort.apply(tenant, other.eintraege) }
                    assertCode(ErrorCode.RULE_PACKAGE_NOT_APPROVED) { activate(failed, tenant, current) }
                    assertCode(ErrorCode.RULE_PACKAGE_NOT_APPROVED) { activate(failed, tenant, next) }
                    assertEquals(current, load(failed, tenant, current))
                    assertEquals(next, activate(replica, tenant, next))
                } finally {
                    failAudit(tenant, false)
                }

                assertEquals(listOf(1L), allowlistEvents(replica, tenant).map { it.objectRef.version })
                assertEquals(AllowlistState(1, false), failed.allowlistPort.apply(tenant, before))
                val later = submit(failed, tenant, "1.0.2")
                assertEquals(later, activate(failed, tenant, later))
                assertEquals(AllowlistState(2, true), failed.allowlistPort.apply(tenant, other.eintraege))
            }
        }
    }

    /**
     * Die nächste Version der Liste überschreitet die höchste Ganzzahl eines Audit-Ereignisses, darum weist das Framework
     * das Ereignis nach dem Schreiben der Liste ab: Die Transaktion rollt zurück, der bisherige Stand lädt weiter, und
     * die Instanz aktiviert erst nach einer gelungenen Übergabe wieder.
     *
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam`() {
        app().use { application ->
            val tenant = tenant(application)
            val port = application.allowlistPort
            port.apply(tenant, freigabe.eintraege)
            setVersion(tenant, AuditJson.MAX_EXACT_INTEGER)
            val stand = submit(application, tenant, "1.0.0")
            activate(application, tenant, stand)

            assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) { port.apply(tenant, other.eintraege) }
            assertEquals(listOf(1L), allowlistEvents(application, tenant).map { it.objectRef.version })
            assertEquals(stand, load(application, tenant, stand))
            assertCode(ErrorCode.RULE_PACKAGE_NOT_APPROVED) { activate(application, tenant, stand) }
            assertEquals(AllowlistState(AuditJson.MAX_EXACT_INTEGER, false), port.apply(tenant, freigabe.eintraege))
            val next = submit(application, tenant, "1.0.1")
            assertEquals(next, activate(application, tenant, next))
        }
    }

    /**
     * Eine Angabe `changedBy` mit einem einzelnen Surrogat oder mit dem Aussteller `system` hält die Übernahme nicht auf:
     * Das gespeicherte Ereignis nennt `system/allowlist`, und eine Aktivierung gegen den neuen Stand gelingt.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 3
     */
    @Test
    fun `changedBy ohne handelnden Principal wird mit dem Systemakteur uebernommen und sperrt keine Aktivierung`() {
        app().use { application ->
            val tenant = tenant(application)
            val port = application.allowlistPort
            port.apply(tenant, freigabe.eintraege)

            val surrogate = Actor("https://idp.example", 0xD800.toChar().toString())
            assertEquals(AllowlistState(2, true), port.apply(tenant, freigabe.eintraege + ecKey(), surrogate))
            val first = submit(application, tenant, "1.0.0")
            assertEquals(first, activate(application, tenant, first))
            val system = Actor("system", "provisioning-worker")
            assertEquals(AllowlistState(3, true), port.apply(tenant, freigabe.eintraege, system))
            val second = submit(application, tenant, "1.0.1")
            assertEquals(second, activate(application, tenant, second))

            val events = allowlistEvents(application, tenant)
            assertEquals(List(3) { "EXECUTED" to Actor("system", "allowlist") }, events.map { it.outcome to it.actor })
            assertEquals(listOf(1L, 2L, 3L), events.map { it.objectRef.version })
        }
    }

    /** @spec SPEC-185 Anm. 2 Schlüsselhistorie zwischen zwei Paketladeaufrufen */
    @Test
    fun `parallele Loeschung nach dem ersten Historienlesen wird beim naechsten Paketladeaufruf sichtbar`() {
        val history = HistoryReads()
        app(lease = history::wrap).use { application ->
            val tenant = tenant(application)
            application.allowlistPort.apply(tenant, freigabe.eintraege)
            val stand = submit(application, tenant, "1.0.0")
            activate(application, tenant, stand)
            assertEquals(listOf(1L, 1L), receiptVersions(application, tenant, stand))
            assertEquals(AllowlistState(2, true), application.allowlistPort.apply(tenant, freigabe.eintraege + ecKey()))
            assertEquals(stand, load(application, tenant, stand))
            history.count = 0

            history.afterRead = {
                history.afterRead = null
                DriverManager.getConnection(url).use { deletion ->
                    deletion.prepareStatement("DELETE FROM blf_allowlist WHERE tenant_id = ? AND version = 1").use {
                        it.setString(1, tenant.tenantId.value)
                        assertEquals(1, it.executeUpdate())
                    }
                }
            }
            application.unitOfWork.execute(tenant) { tx ->
                val catalog = application.rules as CatalogView
                val loaded = { catalog.standContent(tx, tenant.tenantId, stand.packageId, stand.version)?.stand }
                assertEquals(stand, loaded())
                assertEquals(1, history.count)
                assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { loaded() }
                assertEquals(2, history.count)
            }
        }
    }

    private class HistoryReads {
        var count = 0
        var afterRead: ((Int) -> Unit)? = null

        fun wrap(lease: () -> Connection): () -> Connection = {
            val connection = lease()
            Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java)) { _, method, args ->
                val result = invoke(method, connection, args)
                if (method.name == "prepareStatement" &&
                    (args?.firstOrNull() as? String)?.startsWith("SELECT * FROM blf_allowlist WHERE ") == true
                ) {
                    countExecution(result as PreparedStatement)
                } else {
                    result
                }
            } as Connection
        }

        private fun countExecution(statement: PreparedStatement): PreparedStatement =
            Proxy.newProxyInstance(
                PreparedStatement::class.java.classLoader, arrayOf(PreparedStatement::class.java)
            ) { _, method, args ->
                val result = invoke(method, statement, args)
                if (method.name == "executeQuery") {
                    count++
                    afterRead?.invoke(count)
                }
                result
            } as PreparedStatement

        private fun invoke(method: Method, target: Any, args: Array<out Any?>?): Any? = try {
            method.invoke(target, *(args ?: emptyArray()))
        } catch (failure: InvocationTargetException) {
            throw failure.targetException
        }
    }

    private fun app(
        legacyKeys: List<AllowlistEntry> = emptyList(),
        lease: (() -> Connection) -> () -> Connection = { it },
    ) = KatalogAusschnitt(
        { DriverManager.getConnection(url) }, clock = Clock { NOW }, legacyKeys = { legacyKeys }, lease = lease,
    ).start()

    private fun freigabe() = Freigabe(Basiskomposition.INSTALLATION_ID, ProcessDeclarations(emptyList()))

    private fun scope() = TransactionScope.Tenant(TenantId("allowlist-" + UUID.randomUUID().toString().take(12)))

    private fun tenant(application: KatalogAusschnitt, state: TenantState = TenantState.ACTIVE): TransactionScope.Tenant {
        val scope = scope()
        application.unitOfWork.execute(TransactionScope.Installation) { tx ->
            application.tenants.insert(tx, Tenant(scope.tenantId, state, 1, Instant.EPOCH))
        }
        return scope
    }

    private fun context(scope: TransactionScope.Tenant) = SecurityContext(
        principalId = "admin", principalType = "USER", issuer = "https://idp.example",
        tenantId = scope.tenantId.value, identityId = null, permissions = setOf("iam-admin"),
        authenticatedAt = NOW, correlationId = UUID.randomUUID().toString(),
    )

    private fun ecKey(curve: String = "secp256r1"): AllowlistEntry {
        val key = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec(curve)) }.generateKeyPair()
        return freigabe.eintraege.first().copy(
            keyId = "ec", algorithm = KeyAlgorithm.ECDSA_P256,
            publicKey = Base64.getEncoder().encodeToString(key.public.encoded),
        )
    }

    private fun submit(application: KatalogAusschnitt, scope: TransactionScope.Tenant, version: String): RuleStand {
        val file = Referenzwerte.anzeigename().decodeToString().replace("1.0.0", version).encodeToByteArray()
        return application.rules.submit(context(scope), file, freigabe.nachweis(scope.tenantId, file)).stand
    }

    private fun activate(application: KatalogAusschnitt, scope: TransactionScope.Tenant, stand: RuleStand): RuleStand =
        application.rules.activate(context(scope), stand.packageId, stand.version, stand.digest)

    private fun load(application: KatalogAusschnitt, scope: TransactionScope.Tenant, stand: RuleStand): RuleStand =
        application.unitOfWork.execute(scope) { tx ->
            val catalog = application.rules as CatalogView
            checkNotNull(catalog.standContent(tx, scope.tenantId, stand.packageId, stand.version)).stand
        }

    private fun allowlistEvents(application: KatalogAusschnitt, scope: TransactionScope.Tenant): List<AuditEventDraft> =
        application.unitOfWork.execute(scope) { tx ->
            application.auditChain.records(tx, scope, null, 100).map { it.event.draft }
                .filter { it.action == "ALLOWLIST_CHANGE" }
        }

    private fun <T> parallel(first: () -> T, second: () -> T): List<T> {
        val start = CountDownLatch(1)
        return Executors.newVirtualThreadPerTaskExecutor().use { pool ->
            val tasks = listOf(first, second).map { work ->
                pool.submit(Callable {
                    start.await()
                    work()
                })
            }
            start.countDown()
            tasks.map { it.get(10, TimeUnit.SECONDS) }
        }
    }

    /** Hebt die einzige gespeicherte Version der Liste auf [version]. */
    private fun setVersion(scope: TransactionScope.Tenant, version: Long) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement("UPDATE blf_allowlist SET version = ? WHERE tenant_id = ?").use {
            it.setLong(1, version)
            it.setString(2, scope.tenantId.value)
            assertEquals(1, it.executeUpdate())
        }
    }

    private fun failAudit(scope: TransactionScope.Tenant, fail: Boolean) {
        val key = scope.tenantId.value.replace('-', '_')
        val tenantId = scope.tenantId.value
        val check = if (fail) {
            "ADD CONSTRAINT ${key}_audit CHECK (tenant_id <> '$tenantId' OR action <> 'ALLOWLIST_CHANGE') NOT VALID"
        } else "DROP CONSTRAINT ${key}_audit"
        DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { it.execute("ALTER TABLE blf_audit $check") }
        }
    }

    private fun receiptVersions(
        application: KatalogAusschnitt,
        scope: TransactionScope.Tenant,
        stand: RuleStand,
        stripVersion: Boolean = false,
    ): List<Long?> = application.unitOfWork.execute(scope) { tx ->
        val records = PostgresRecordStore()
        val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        val table = "blf_rule_package_receipt"
        val row = checkNotNull(records.get(tx, scope.tenantId, table, key, LockMode.EXCLUSIVE))
        val encoded = row.fields.getValue("signatures") as TypedValue.Text
        val receipt = JsonReader.read(encoded.value) as Map<*, *>
        val signatures = (receipt["signatures"] as List<*>).map { it as Map<*, *> }
        if (stripVersion) {
            val legacy = receipt.mapKeys { it.key as String }.toMutableMap()
            legacy["signatures"] = signatures.map { it.mapKeys { entry -> entry.key as String } - "allowlistVersion" }
            val changed = Record(mapOf("signatures" to TypedValue.Text(CanonicalJson.write(legacy))))
            check(records.update(tx, scope.tenantId, table, key, Record(mapOf("signatures" to encoded)), changed))
        }
        signatures.map { it["allowlistVersion"] as Long? }
    }

    private fun assertCode(code: ErrorCode, work: () -> Any?) {
        assertEquals(code, assertThrows<BlfException> { work() }.code)
    }

    private companion object {
        val NOW: Instant = Instant.parse("2026-12-08T12:00:00Z")
    }
}
