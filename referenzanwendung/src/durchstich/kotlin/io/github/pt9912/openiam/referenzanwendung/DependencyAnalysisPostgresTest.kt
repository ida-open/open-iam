package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.AttributeWrite
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RuleDependencies
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.OTHER_LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TYPE
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DependencyAnalysisPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("rule_dependencies", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("dependencies-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }
    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive(), schemaRead = true)

    /**
     * REG-E2E-017: Versionen aus dem Katalog, zwei Wege zur selben Eigenschaft, weder Objektwerte noch Ausdrücke.
     * @spec SPEC-456 Nr. 1 und 7 aktive Auswahl, Ordnung, frühere und nie aktive Stände, ohne Änderung
     * @spec SPEC-027 Abhängigkeiten über Relationen
     * @spec REG-E2E-017
     * @spec SPEC-466 REG-E2E-017 Abhängigkeiten in der Basiskomposition
     */
    @Test
    fun `der Graph zeigt Lesewege und Schreibziele je Stand ohne die Objekte zu laden`() {
        fixture("dependency-own").use { test ->
            fixture("dependency-other").use { other ->
                val sql = mutableListOf<String>()
                test.schemaReader(sql).use { app ->
                    val input = request(test.context)
                    val query = app.dependencies
                    assertEquals(emptyList<RuleDependencies>(), query.analyzeDependencies(test.context, input).rules)
                    other.activateBytes(rules("other", "1"))
                    other.activateBytes(rules("z", "1"))
                    test.activateBytes(rules("z", "1"))
                    test.activateBytes(rules("z", "2"))
                    test.activateBytes(rules("a", "1"))
                    test.submitBytes(rules("z", "3"))
                    val before = test.rowsOutsideAudit()
                    val log = test.auditRows()
                    sql.clear()
                    val named = input.copy(packageId = "z")
                    fun graph(q: DependencyRequest) = query.analyzeDependencies(test.context, q).rules
                    assertEquals(expected("a", "1") + expected("z", "2"), graph(input))
                    assertEquals(expected("z", "2"), graph(named))
                    assertEquals(expected("z", "1"), graph(named.copy(rulePackageVersion = "1")))
                    assertEquals(expected("z", "2"), graph(named.copy(rulePackageVersion = "2")))
                    assertEquals(expected("other", "1") + expected("z", "1"),
                        query.analyzeDependencies(other.context, request(other.context)).rules)
                    for (missing in listOf(named.copy(rulePackageVersion = "3"), input.copy(packageId = "other"))) {
                        fails(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) { graph(missing) }
                    }
                    assertTrue(sql.any { "rule_package" in it })
                    assertTrue(sql.none { "obj_" in it }, sql.joinToString())
                    assertEquals(log, test.auditRows())
                    assertEquals(before, test.rowsOutsideAudit())
                }
            }
        }
    }

    /**
     * @spec E2E-020 Abfrage mit zwei Mandanten
     * @spec SEC-93 schema.read
     * @spec SPEC-300 Nr. 3 a) und b) E2E-020 beide Richtungen des Mandantenwechsels
     * @spec SPEC-456 Nr. 7 SEC-93 schema.read vor Existenz, fehlerhafte Eingabe
     * @spec SPEC-042 h) unzulässige Kennung
     */
    @Test
    fun `Kontext und Recht begrenzen die Abfrage vor der Auswahl`() {
        fixture("dependency-check").use { test ->
            val sql = mutableListOf<String>()
            test.schemaReader(sql).use { app ->
                val query = app.dependencies
                val caller = test.context
                val input = request(caller)
                val log = test.auditRows()
                val nobody = caller.copy(permissions = emptySet())
                sql.clear()
                val foreign = TenantId("dependency-missing")
                for (actor in listOf(caller, nobody)) {
                    fails(ErrorCode.TENANT_CONTEXT_AMBIGUOUS) {
                        query.analyzeDependencies(actor, input.copy(tenantId = foreign))
                    }
                    fails(ErrorCode.TENANT_CONTEXT_AMBIGUOUS) {
                        query.analyzeDependencies(actor.copy(tenantId = foreign.value), input)
                    }
                }
                fails(ErrorCode.TENANT_CONTEXT_MISSING) {
                    query.analyzeDependencies(caller.copy(tenantId = null), input)
                }
                val logs = recordOutputs {
                    for (bad in listOf(input.copy(rulePackageVersion = "1"), input.copy(packageId = "!nicht_loggen"),
                        input.copy(correlationId = "!nicht_loggen"))) {
                        fails(ErrorCode.SCHEMA_VALIDATION_FAILED) { query.analyzeDependencies(caller, bad) }
                    }
                }
                assertTrue(logs.none { "!nicht_loggen" in it })
                assertTrue(sql.isEmpty(), sql.joinToString())
                sql.clear()
                fails(ErrorCode.TENANT_UNKNOWN) {
                    query.analyzeDependencies(caller.copy(tenantId = foreign.value), input.copy(tenantId = foreign))
                }
                assertTenantOnly(sql)
                for (q in listOf(input, input.copy(packageId = "absent", rulePackageVersion = "1"))) {
                    fails(ErrorCode.ACCESS_DENIED) { query.analyzeDependencies(nobody, q) }
                }
                // Die Policy lädt den aktiven Modellstand. Die Graphabfrage blättert erst nach der Erlaubnis.
                assertTrue(sql.none { "obj_" in it }, sql.joinToString())
                assertTrue(sql.none { "rule_package_state" in it && "ORDER BY" in it }, sql.joinToString())
                suspendTenant(test, input.tenantId)
                sql.clear()
                fails(ErrorCode.TENANT_SUSPENDED) { query.analyzeDependencies(caller, input) }
                assertTenantOnly(sql)
                assertEquals(log, test.auditRows())
            }
        }
    }

    /**
     * @spec SPEC-041 i) Audit beim Laden mit der Korrelation der Eingabe
     * @spec SPEC-442 Abweisung nach Rollback
     * @spec SPEC-456 Nr. 7 Integritätsfehler statt Teilgraph
     */
    @Test
    fun `auch der bereits betrachtete Stand wird erneut geprueft`() {
        fixture("dependency-integrity").use { test ->
            test.schemaReader().use { app ->
                test.activateBytes(rules("a", "1"))
                val stand = test.activateBytes(rules("z", "1"))
                val input = request(test.context)
                assertEquals(4, app.dependencies.analyzeDependencies(test.context, input).rules.size)
                test.corruptPackage("z")
                val before = test.rowsOutsideAudit()
                val count = test.auditDrafts().size
                fails(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
                    app.dependencies.analyzeDependencies(test.context, input)
                }
                val event = test.auditDrafts().drop(count).single()
                assertEquals("RULE_PACKAGE_CHANGE", event.action)
                assertEquals("REJECTED", event.outcome)
                assertEquals("RULE_PACKAGE_INTEGRITY_FAILED", event.reasonCode)
                assertEquals("system" to "catalog", event.actor.issuer to event.actor.principalId)
                assertEquals(input.correlationId, event.correlationId)
                assertEquals("z", event.objectRef.id)
                val decision = checkNotNull(event.ruleApproval)
                assertEquals("LOADED", decision.transition.name)
                assertEquals(stand.version to stand.digest, decision.version to decision.digest)
                assertEquals(null, decision.author)
                assertEquals(null, decision.approver)
                assertEquals(before, test.rowsOutsideAudit())
            }
        }
    }

    /** Die gesperrte DB-Sitzung liest für unbekannte und gesperrte Mandanten allein den Mandantenstand. */
    private fun assertTenantOnly(sql: List<String>) {
        assertTrue(sql.first().startsWith("SELECT pg_advisory_lock_shared(?)"))
        assertEquals("SELECT pg_advisory_xact_lock_shared(?)", sql[1])
        assertEquals("SELECT pg_advisory_unlock_shared(?)", sql.last())
        val query = sql.drop(2).dropLast(1).single()
        assertTrue(query.startsWith("SELECT "))
        assertEquals("blf_tenant WHERE tenant_id = ? FOR SHARE", query.substringAfter(" FROM "))
    }

    private fun suspendTenant(test: MutationRightsFixture, tenant: TenantId) =
        test.app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            val current = checkNotNull(test.app.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
            val blocked = current.copy(state = TenantState.SUSPENDED, version = current.version + 1)
            assertTrue(test.app.tenants.update(tx, blocked, current.version))
        }

    private fun request(actor: SecurityContext) =
        DependencyRequest(TenantId(checkNotNull(actor.tenantId)), UUID.randomUUID().toString())

    private fun fails(code: ErrorCode, call: () -> Unit) {
        val failure = assertThrows<BlfException> { call() }
        assertEquals(code, failure.code)
        assertTrue("!nicht_loggen" !in failure.message.orEmpty())
    }

    private fun expected(id: String, version: String): List<RuleDependencies> {
        if (id != "z") return listOf(RuleDependencies(id, version, "alias", emptyList()))
        val paths = listOf(LINK, OTHER_LINK).map { AttributeRead("identity", "x_given_name", listOf(it)) }
        return listOf(
            RuleDependencies(id, version, "calculate", paths, AttributeWrite(TYPE, "summary")),
            RuleDependencies(id, version, "decide", paths),
            RuleDependencies(id, version, "reject", listOf(AttributeRead(TYPE, "name", emptyList()))),
        )
    }

    private fun rules(id: String, version: String): ByteArray {
        if (id != "z") {
            return """
                {"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":["$TYPE"],"rules":[
                  {"ruleId":"alias","typeId":"$TYPE","effect":{
                    "kind":"DECIDE","decision":"YES","explanation":"anderes Paket"}}
                ]}
            """.trimIndent().toByteArray()
        }
        val inputs = listOf(LINK, OTHER_LINK).joinToString(",") {
            """{"op":"attr","source":"resource","name":"x_given_name","path":["$it"]}"""
        }
        return """
            {"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":["$TYPE","identity"],"rules":[
              {"ruleId":"reject","typeId":"$TYPE","when":{"op":"eq","args":[
                {"op":"attr","source":"resource","name":"name"},{"op":"literal","type":"TEXT","value":"geheim"}]},
               "effect":{"kind":"REJECT","code":"EQUAL"}},
              {"ruleId":"decide","typeId":"$TYPE","when":{"op":"eq","args":[$inputs]},
               "effect":{"kind":"DECIDE","decision":"EQUAL","explanation":"gleich"}},
              {"ruleId":"calculate","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"summary","value":{"op":"coalesce","args":[$inputs]}}}
            ]}
        """.trimIndent().toByteArray()
    }
}
