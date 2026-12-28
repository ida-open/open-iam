package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.AttributeWrite
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DependencyGraph
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleDependencies
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class DependencyAnalysisTest : RecalculationFixture() {
    private val reader = context(a).copy(permissions = setOf("schema.read"))
    private val request = DependencyRequest(a, reader.correlationId)
    private val permissions = PermissionAuthorization(state)

    private fun analysis(
        view: RuleStands = stands,
        rights: AuthorizationStep = permissions,
        source: UnitOfWork = unitOfWork,
        ready: Boolean = true,
    ) = DependencyAnalysis(unitOfWork, rights, view, audit, SharedCounter, clock, { ready }, source)

    private fun fails(code: ErrorCode, call: () -> Unit) {
        assertEquals(code, assertThrows<BlfException> { call() }.code)
    }

    /**
     * @spec SPEC-456 Nr. 1 und 7 aktive Auswahl, frühere Version und Ordnung
     * @spec SPEC-027 Graph je Regel
     */
    @Test
    fun `Auswahl liest nur den genannten Stand und ordnet Paket und Regel`() {
        val query = analysis()
        assertEquals(DependencyGraph(emptyList()), query.analyzeDependencies(reader, request))
        val earlier = catalog.activate(a, packageText("z", "1"))
        val old = catalog.active.getValue(a).removeAt(0)
        catalog.activate(a, packageText("z", "2"))
        catalog.activate(a, packageText("a", "1"))
        val view = object : CatalogView by catalog {
            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
                if (packageId == earlier.packageId && version == earlier.version) old
                else catalog.standContent(tx, tenantId, packageId, version)
        }
        val port = analysis(RuleStands(view, ProcessDeclarations(emptyList())))
        val named = request.copy(packageId = "z")
        assertEquals(expected("a", "1") + expected("z", "2"), port.analyzeDependencies(reader, request).rules)
        assertEquals(expected("z", "2"), port.analyzeDependencies(reader, named).rules)
        assertEquals(expected("z", "1"), port.analyzeDependencies(reader, named.copy(rulePackageVersion = "1")).rules)
        assertEquals(expected("z", "2"), port.analyzeDependencies(reader, named.copy(rulePackageVersion = "2")).rules)
        for (missing in listOf(named.copy(rulePackageVersion = "3"), request.copy(packageId = "missing"))) {
            fails(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) { port.analyzeDependencies(reader, missing) }
        }
        assertTrue(state.audit.isEmpty())
    }

    /**
     * @spec SPEC-456 Nr. 7 Zwei Pfade zum selben Feld bleiben je Regel erhalten
     * @spec SPEC-027 berechnendes Ziel und Lesewege
     */
    @Test
    fun `Mehrere Lesewege enden am gleichen Attribut und nur die Berechnung schreibt`() {
        val snapshot = checkNotNull(catalog.snapshot("identity")).copy(
            relationDefinitions = listOf("manager", "deputy").map { RelationDefinition(it, "identity", 0, 1) },
        )
        val withPaths = StubCatalog(listOf(snapshot))
        val values = listOf("manager", "deputy").joinToString(",") {
            """{"op":"attr","source":"resource","name":"given_name","path":["$it"]}"""
        }
        withPaths.activate(a, packageText("paths", "1", values))
        val query = analysis(RuleStands(withPaths, ProcessDeclarations(emptyList())))
        val paths = listOf("manager", "deputy").map { AttributeRead("identity", "given_name", listOf(it)) }
        val graph = query.analyzeDependencies(reader, request)
        assertEquals(expected("paths", "1", paths), graph.rules)
        assertEquals(graph, query.analyzeDependencies(reader, request))
    }

    /**
     * @spec SPEC-300 Nr. 2 a) und Nr. 3 a) fehlender oder mehrdeutiger Kontext
     * @spec SPEC-042 h) Korrelationskennung in Eingang und Kontext
     * @spec SPEC-456 Nr. 7 Version ohne Paket und unzulässige Kennung vor dem ersten Zugriff
     */
    @Test
    fun `Form und Kontext vor der ersten Transaktion`() {
        val query = analysis()
        fails(ErrorCode.NOT_INITIALIZED) { analysis(ready = false).analyzeDependencies(reader, request) }
        fails(ErrorCode.TENANT_CONTEXT_MISSING) { query.analyzeDependencies(reader.copy(tenantId = null), request) }
        for (caller in listOf(reader, context(a))) {
            fails(ErrorCode.TENANT_CONTEXT_AMBIGUOUS) { query.analyzeDependencies(caller, request.copy(tenantId = b)) }
            fails(ErrorCode.TENANT_CONTEXT_AMBIGUOUS) { query.analyzeDependencies(caller.copy(tenantId = b.value), request) }
        }
        fails(ErrorCode.TENANT_UNKNOWN) { query.analyzeDependencies(reader.copy(tenantId = "!"), request) }
        fails(ErrorCode.SCHEMA_VALIDATION_FAILED) { query.analyzeDependencies(reader.copy(correlationId = "!"), request) }
        val invalid = listOf(request.copy(correlationId = "!"), request.copy(rulePackageVersion = "1"),
            request.copy(packageId = "bad!"), request.copy(packageId = "z", rulePackageVersion = "bad!"))
        for (input in invalid) {
            fails(ErrorCode.SCHEMA_VALIDATION_FAILED) { query.analyzeDependencies(reader, input) }
        }
        assertEquals(0, unitOfWork.attempts)
        assertTrue(state.audit.isEmpty())
    }

    /**
     * @spec SPEC-456 Nr. 7 Mandantenrecht vor der Standauswahl
     * @spec SPEC-300 Nr. 3 b) unbekannter Mandant
     */
    @Test
    fun `schema read steht vor jeder Kenntnis der Stände`() {
        val query = analysis()
        val unknown = TenantId("missing")
        fails(ErrorCode.TENANT_UNKNOWN) {
            query.analyzeDependencies(reader.copy(tenantId = unknown.value), request.copy(tenantId = unknown))
        }
        for (lookup in listOf(request, request.copy(packageId = "unknown", rulePackageVersion = "1"))) {
            fails(ErrorCode.ACCESS_DENIED) { query.analyzeDependencies(context(a), lookup) }
        }
        val expected = Question("schema.read", Resource(ResourceKind.TENANT, null))
        assertEquals(listOf(expected, expected), permissions.questions)
        assertTrue(state.audit.isEmpty())
    }

    /**
     * @spec SPEC-456 Nr. 7 Fehler der Policy und der Datenhaltung
     */
    @Test
    fun `Ausfall ist weder ein leerer Graph noch eine Verweigerung`() {
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            val faulty = object : AuthorizationStep by permissions {
                override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): Nothing =
                    throw BlfException(code)
            }
            fails(code) { analysis(rights = faulty).analyzeDependencies(reader, request) }
        }
        val unavailable = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        }
        fails(ErrorCode.PERSISTENCE_UNAVAILABLE) { analysis(source = unavailable).analyzeDependencies(reader, request) }
        assertTrue(state.audit.isEmpty())
    }

    private fun expected(id: String, version: String, reads: List<AttributeRead> = listOf(
        AttributeRead("identity", "given_name", emptyList()), AttributeRead("identity", "family_name", emptyList()),
    )) = listOf(
        RuleDependencies(id, version, "calculate", reads, AttributeWrite("identity", "display_name")),
        RuleDependencies(id, version, "decide", reads),
        RuleDependencies(id, version, "reject", listOf(AttributeRead("identity", "email", emptyList()))),
    )

    private fun packageText(id: String, version: String, inputs: String = DIRECT) = """
        {"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":["identity"],"rules":[
          {"ruleId":"reject","typeId":"identity","when":{"op":"eq","args":[
            {"op":"attr","source":"resource","name":"email"},{"op":"literal","type":"TEXT","value":"probe"}]},
           "effect":{"kind":"REJECT","code":"EQUAL"}},
          {"ruleId":"decide","typeId":"identity","when":{"op":"eq","args":[$inputs]},
           "effect":{"kind":"DECIDE","decision":"EQUAL","explanation":"gleich"}},
          {"ruleId":"calculate","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"display_name","value":{"op":"coalesce","args":[$inputs]}}}
        ]}
    """.trimIndent()

    private companion object {
        const val DIRECT = """{"op":"attr","source":"resource","name":"given_name"},
            {"op":"attr","source":"resource","name":"family_name"}"""
    }
}
