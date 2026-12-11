package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.Base64
import java.util.HexFormat
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.function.Executable

/** Übernahme, Freigabe und Schlüsselhistorie über die Referenzkomposition mit PostgreSQL (SPEC-336). */
class TenantAllowlistPostgresTest {
    private val url = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
    private val freigabe = Freigabe()
    private val other = Freigabe()

    @Test
    fun `Version null, kanonische Schluessel, Gleichheit und Wertdifferenz in der Kette`() {
        app().use { application ->
            val tenant = tenant(application)
            val port = application.allowlistPort
            val keys = freigabe.eintraege + ecKey()
            val officer = Actor("https://idp.example", "security-officer")
            assertEquals(AllowlistState(0, false), port.apply(tenant, emptyList()))
            assertEquals(AllowlistState(1, true), port.apply(tenant, keys, officer))
            assertEquals(AllowlistState(1, false), port.apply(tenant, keys.reversed()))

            val first = keys.first()
            val bad = listOf(
                keys + first,
                keys + first.copy(keyId = "andere-kennung", principal = null),
                listOf(first.copy(publicKey = first.publicKey.removeSuffix("="))),
                listOf(first.copy(algorithm = KeyAlgorithm.ECDSA_P256)),
                listOf(ecKey("secp384r1")),
            )
            for (list in bad) {
                assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, list) }
            }
            assertEquals(AllowlistState(1, false), port.apply(tenant, keys))
            val renamed = first.copy(principal = officer)
            val added = keys.last().copy(keyId = "neu")
            val replacement = listOf(renamed, keys.last(), added)
            assertEquals(AllowlistState(2, true), port.apply(tenant, replacement))
            assertEquals(AllowlistState(2, false), port.apply(tenant, replacement.reversed()))
            assertEquals(AllowlistState(3, true), port.apply(tenant, emptyList()))
            assertEquals(AllowlistState(3, false), port.apply(tenant, emptyList()))

            val events = allowlistEvents(application, tenant)
            val accepted = events.filter { it.outcome == "EXECUTED" }
            assertEquals(listOf(1L, 2L, 3L), accepted.map { it.objectRef.version })
            assertEquals(listOf(officer, SYSTEM, SYSTEM), accepted.map { it.actor })
            assertEquals(keys.map { it.keyId }.sorted(), accepted[0].allowlistChange?.addedKeyIds)
            assertEquals(
                AllowlistChange(listOf("neu"), listOf(Freigabe.FREIGEBER), listOf(Freigabe.ERSTELLER)),
                accepted[1].allowlistChange,
            )
            assertEquals(
                List(bad.size) { ErrorCode.ALLOWLIST_INVALID.name },
                events.filter { it.outcome == "REJECTED" }.map { it.reasonCode },
            )
        }
    }

    /**
     * LH-FA-06, LH-FA-36, SPEC-336 Nr. 1: Die abgewiesene Übergabe steht nach dem Weg durch PostgreSQL in der Kette des
     * Mandanten der Übergabe mit `reasonCode = ALLOWLIST_INVALID`, als `actor` `changedBy`, ohne es `system/allowlist`,
     * mit der `version` des weiter geltenden Stands — vor der ersten Übernahme 0 — und ohne `allowlistChange`; ein
     * anderer Mandant bleibt ohne Ereignis, die Aktivierung gegen den Stand gelingt, und die Prüfung der Kette des
     * Mandanten endet `OK` ohne Befund.
     */
    @Test
    fun `Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands`() {
        app().use { application ->
            val tenant = tenant(application)
            val foreign = tenant(application)
            val port = application.allowlistPort
            val officer = Actor("https://idp.example", "security-officer")
            val invalid = freigabe.eintraege + freigabe.eintraege.first()
            for (by in listOf(officer, null)) {
                assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, invalid, by) }
            }
            assertEquals(AllowlistState(1, true), port.apply(tenant, freigabe.eintraege))
            assertEquals(AllowlistState(2, true), port.apply(tenant, freigabe.eintraege + ecKey()))
            for (by in listOf(officer, null)) {
                assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, invalid, by) }
            }
            val stand = submit(application, tenant, "1.0.0")
            assertEquals(stand, activate(application, tenant, stand))

            val rejected = allowlistEvents(application, tenant).filter { it.outcome == "REJECTED" }
            assertEquals(4, rejected.size)
            val cells = listOf(officer to 0L, SYSTEM to 0L, officer to 2L, SYSTEM to 2L)
            val fields = cells.withIndex().flatMap { (cell, expected) ->
                val event = rejected[cell]
                val objectRef = ObjectRef("ALLOWLIST", null, tenant.tenantId.value, expected.second)
                listOf(
                    Executable { assertEquals(expected.first, event.actor, "actor der Abweisung $cell") },
                    Executable { assertEquals(objectRef, event.objectRef, "objectRef der Abweisung $cell") },
                    Executable { assertEquals(ErrorCode.ALLOWLIST_INVALID.name, event.reasonCode, "reasonCode $cell") },
                    Executable { assertEquals(null, event.allowlistChange, "allowlistChange der Abweisung $cell") },
                    Executable { assertEquals(tenant.tenantId, event.tenantId, "tenantId der Abweisung $cell") },
                )
            }
            val chain = Executable {
                val verification = AuditVerifierPostgresFixture(url).apply { keys.enable(tenant) }.verifier()
                    .verifyChain(tenant.tenantId, null)
                assertEquals(VerificationResult.OK to emptyList<Any>(), verification.result to verification.findings)
            }
            assertAll(fields + Executable { assertTrue(allowlistEvents(application, foreign).isEmpty()) } + chain)
        }
    }

    /**
     * SPEC-336 Nr. 1: Kann PostgreSQL das `changedBy` einer abgewiesenen Liste nicht speichern, meldet die Übergabe
     * `PERSISTENCE_UNAVAILABLE` ohne Ereignis; eine Sperre nach Nr. 5 entsteht nicht, die Aktivierung gegen den Stand
     * gelingt.
     */
    @Test
    fun `nicht erfassbare Abweisung meldet PERSISTENCE_UNAVAILABLE ohne Ereignis und ohne Sperre`() {
        app().use { application ->
            val tenant = tenant(application)
            val port = application.allowlistPort
            port.apply(tenant, freigabe.eintraege)
            val stand = submit(application, tenant, "1.0.0")

            val actorWithInvalidAuditValue = Actor("https://idp.example", 0xD800.toChar().toString())
            assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
                port.apply(tenant, freigabe.eintraege + freigabe.eintraege.first(), actorWithInvalidAuditValue)
            }
            assertEquals(listOf("EXECUTED"), allowlistEvents(application, tenant).map { it.outcome })
            assertEquals(stand, activate(application, tenant, stand))
            assertEquals(AllowlistState(1, false), port.apply(tenant, freigabe.eintraege))
        }
    }

    @TestFactory
    fun `Kanonische Schluesselhuellen mit ungueltigen Punkten aendern den Stand nicht`(): List<DynamicTest> {
        val ec = ecKey()
        val cases = listOf(
            "P-256 neben der Kurve" to replacePoint(ec, ByteArray(64)),
            "Ed25519 y ausserhalb des Felds" to edPoint("edffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff7f"),
            "Ed25519 y ohne x" to edPoint("0200000000000000000000000000000000000000000000000000000000000000"),
            "Ed25519 x=0 mit gesetztem Bit" to edPoint("0100000000000000000000000000000000000000000000000000000000000080"),
            "Ed25519 neutrales Element" to edPoint("0100000000000000000000000000000000000000000000000000000000000000"),
            // Der Basispunkt mit der Addition des Punkts (0, -1) hat einen Torsionsanteil.
            "Ed25519 gemischte Ordnung" to edPoint("9599999999999999999999999999999999999999999999999999999999999999"),
        )
        return cases.map { (name, entry) ->
            DynamicTest.dynamicTest(name) { rejectPoint(freigabe.eintraege + ec, entry) }
        }
    }

    private fun rejectPoint(accepted: List<AllowlistEntry>, rejected: AllowlistEntry) {
        app().use { application ->
            val tenant = tenant(application)
            val port = application.allowlistPort
            port.apply(tenant, accepted)

            assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, listOf(rejected)) }
            assertEquals(AllowlistState(1, false), port.apply(tenant, accepted))
            val stand = submit(application, tenant, "1.0.0")
            assertEquals(stand, activate(application, tenant, stand))
            assertEquals(listOf("EXECUTED", "REJECTED"), allowlistEvents(application, tenant).map { it.outcome })
        }
    }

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
                val file = Basiskomposition.anzeigename()
                application.rules.submit(context(isolated), file, freigabe.nachweis(isolated.tenantId, file))
            }
            application.close()
            assertCode(ErrorCode.NOT_INITIALIZED) { port.apply(good, emptyList()) }
        }
    }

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

    @Test
    fun `Ablehnung, Ersetzung, Ablauf und Widerruf betreffen nur neue Aktivierungen`() {
        app().use { writer ->
            app().use { replica ->
                val tenant = tenant(writer)
                writer.allowlistPort.apply(tenant, freigabe.eintraege)
                val current = submit(replica, tenant, "1.0.0")
                assertCode(ErrorCode.ALLOWLIST_INVALID) {
                    writer.allowlistPort.apply(tenant, freigabe.eintraege + freigabe.eintraege.first())
                }
                activate(writer, tenant, current)
                val candidate = submit(writer, tenant, "1.0.1")
                val approver = freigabe.eintraege.last()
                val unavailable = listOf(
                    freigabe.eintraege.dropLast(1),
                    freigabe.eintraege.dropLast(1) + approver.copy(validUntil = NOW.minusSeconds(1)),
                    freigabe.eintraege.dropLast(1) + approver.copy(revokedAt = NOW),
                    freigabe.eintraege.dropLast(1) + other.eintraege.last(),
                )
                for (entries in unavailable) {
                    replica.allowlistPort.apply(tenant, entries)
                    assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { activate(writer, tenant, candidate) }
                    assertEquals(current, load(writer, tenant, current))
                }
            }
        }
    }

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

    @Test
    fun `ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam`() {
        app().use { application ->
            val tenant = tenant(application)
            val port = application.allowlistPort
            port.apply(tenant, freigabe.eintraege)
            val stand = submit(application, tenant, "1.0.0")
            activate(application, tenant, stand)

            val actorWithInvalidAuditValue = Actor("https://idp.example", 0xD800.toChar().toString())
            assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
                port.apply(tenant, other.eintraege, actorWithInvalidAuditValue)
            }
            assertEquals(listOf(1L), allowlistEvents(application, tenant).map { it.objectRef.version })
            assertEquals(stand, load(application, tenant, stand))
            assertCode(ErrorCode.RULE_PACKAGE_NOT_APPROVED) { activate(application, tenant, stand) }
            assertEquals(AllowlistState(1, false), port.apply(tenant, freigabe.eintraege))
            val next = submit(application, tenant, "1.0.1")
            assertEquals(next, activate(application, tenant, next))
        }
    }

    @Test
    fun `Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln`() {
        app(legacyKeys = freigabe.eintraege).use { application ->
            val tenant = tenant(application)
            application.allowlistPort.apply(tenant, freigabe.eintraege)
            val file = Basiskomposition.anzeigename()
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

    @Test
    fun `warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder Folgeaufruf liest neu`() {
        val history = HistoryReads()
        app(lease = history::wrap).use { application ->
            val tenant = tenant(application)
            application.allowlistPort.apply(tenant, freigabe.eintraege)
            val stand = submit(application, tenant, "1.0.0")
            activate(application, tenant, stand)
            assertEquals(listOf(1L, 1L), receiptVersions(application, tenant, stand))
            assertEquals(stand, load(application, tenant, stand))
            history.count = 0

            application.unitOfWork.execute(tenant) { tx ->
                val catalog = application.rules as CatalogView
                assertEquals(stand, catalog.standContent(tx, tenant.tenantId, stand.packageId, stand.version)?.stand)
                assertEquals(1, history.count, "Historien-SELECTs im warmen Ladeaufruf")
                assertEquals(stand, catalog.standContent(tx, tenant.tenantId, stand.packageId, stand.version)?.stand)
                assertEquals(2, history.count, "Jeder Aufruf liest seine Historie")
            }
            for (index in 0..1) {
                val original = changeReceipt(application, tenant, stand, "signatures") { corruptSignedAt(it, index) }
                history.count = 0
                assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { load(application, tenant, stand) }
                assertEquals(1, history.count)
                changeReceipt(application, tenant, stand, "signatures") { original }
            }
        }
    }

    @Test
    fun `verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen ab`() {
        val history = HistoryReads()
        app(lease = history::wrap).use { application ->
            val tenant = tenant(application)
            val file = Basiskomposition.anzeigename()
            application.allowlistPort.apply(tenant, freigabe.eintraege)
            val author = freigabe.nachweis(tenant.tenantId, file, freigabe = false)
            val stand = application.rules.submit(context(tenant), file, author).stand
            val laterKeys = freigabe.eintraege + ecKey()
            assertEquals(AllowlistState(2, true), application.allowlistPort.apply(tenant, laterKeys))
            val approver = freigabe.nachweis(tenant.tenantId, file).copy(author = null)
            assertEquals(stand, application.rules.submit(context(tenant), file, approver).stand)
            activate(application, tenant, stand)
            assertEquals(listOf(1L, 2L), receiptVersions(application, tenant, stand))

            history.count = 0
            assertEquals(stand, load(application, tenant, stand))
            assertEquals(2, history.count)

            changeReceipt(application, tenant, stand, "signatures") { corruptSignedAt(it, 0) }
            history.count = 0
            history.afterRead = { read -> check(read == 1) { "Spätere historische Liste abgefragt" } }
            assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { load(application, tenant, stand) }
            assertEquals(1, history.count)
        }
    }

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

    @Test
    fun `Digest und falsche Mandantenbindung werden vor der Schluesselhistorie abgewiesen`() {
        val history = HistoryReads()
        app(lease = history::wrap).use { application ->
            val owner = tenant(application)
            val another = tenant(application)
            application.allowlistPort.apply(owner, freigabe.eintraege)
            application.allowlistPort.apply(another, other.eintraege)
            val stand = submit(application, owner, "1.0.0")
            activate(application, owner, stand)
            changeReceipt(application, owner, stand, "signatures") {
                val binding = it.replace(owner.tenantId.value, another.tenantId.value)
                binding.replace(""""allowlistVersion":1""", """"allowlistVersion":99""")
            }
            changeReceipt(application, owner, stand, "content") { "$it " }
            history.count = 0

            assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { load(application, owner, stand) }
            assertEquals(0, history.count)
            changeReceipt(application, owner, stand, "content") { it.dropLast(1) }
            assertCode(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH) { load(application, owner, stand) }
            assertEquals(0, history.count)
        }
    }

    private fun corruptSignedAt(receipt: String, index: Int): String {
        val signatureTime = Regex(""""signedAt":"[^"]+"""").findAll(receipt).elementAt(index)
        return receipt.replaceRange(signatureTime.range, """"signedAt":"2026-12-08T11:00:00.001Z"""")
    }

    private fun changeReceipt(
        application: Basiskomposition,
        tenant: TransactionScope.Tenant,
        stand: RuleStand,
        column: String,
        change: (String) -> String,
    ): String = application.unitOfWork.execute(tenant) { tx ->
        val store = PostgresRecordStore()
        val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        val table = "blf_rule_package_receipt"
        val old = checkNotNull(store.get(tx, tenant.tenantId, table, key, LockMode.EXCLUSIVE))
            .fields.getValue(column) as TypedValue.Text
        val updated = TypedValue.Text(change(old.value))
        check(old != updated)
        check(store.update(tx, tenant.tenantId, table, key, Record(mapOf(column to old)), Record(mapOf(column to updated))))
        old.value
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
    ) = Basiskomposition({ DriverManager.getConnection(url) }, clock = Clock { NOW }, allowlist = { legacyKeys }, lease = lease)

    private fun scope() = TransactionScope.Tenant(TenantId("allowlist-" + UUID.randomUUID().toString().take(12)))

    private fun tenant(application: Basiskomposition, state: TenantState = TenantState.ACTIVE): TransactionScope.Tenant {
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

    private fun edPoint(encodedPoint: String): AllowlistEntry =
        replacePoint(freigabe.eintraege.first(), HexFormat.of().parseHex(encodedPoint))

    private fun replacePoint(entry: AllowlistEntry, point: ByteArray): AllowlistEntry {
        val bytes = Base64.getDecoder().decode(entry.publicKey)
        point.copyInto(bytes, bytes.size - point.size)
        return entry.copy(publicKey = Base64.getEncoder().encodeToString(bytes))
    }

    private fun submit(application: Basiskomposition, scope: TransactionScope.Tenant, version: String): RuleStand {
        val file = Basiskomposition.anzeigename().decodeToString().replace("1.0.0", version).encodeToByteArray()
        return application.rules.submit(context(scope), file, freigabe.nachweis(scope.tenantId, file)).stand
    }

    private fun activate(application: Basiskomposition, scope: TransactionScope.Tenant, stand: RuleStand): RuleStand =
        application.rules.activate(context(scope), stand.packageId, stand.version, stand.digest)

    private fun load(application: Basiskomposition, scope: TransactionScope.Tenant, stand: RuleStand): RuleStand =
        application.unitOfWork.execute(scope) { tx ->
            val catalog = application.rules as CatalogView
            checkNotNull(catalog.standContent(tx, scope.tenantId, stand.packageId, stand.version)).stand
        }

    private fun allowlistEvents(application: Basiskomposition, scope: TransactionScope.Tenant): List<AuditEventDraft> =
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
        application: Basiskomposition,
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
        val SYSTEM = Actor("system", "allowlist")
    }
}
