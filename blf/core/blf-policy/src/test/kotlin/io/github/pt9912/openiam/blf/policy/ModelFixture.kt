package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

/**
 * Testaufbau eines Berechtigungsmodells: Typen, Bausteine für Paket, Regeln, Ausdrücke und Prüffälle und die
 * Modellprüfung über `PolicyModelCompiler.checkCandidate` (SPEC-388 Nr. 1 c)) mit dem Bericht nach SPEC-387 Nr. 9 b).
 * Der übergebene Stand gehört zum Inhalt: `PackageRef` trägt `packageId`, `version` und den Digest der kanonischen Form
 * nach SPEC-463 Nr. 4. Die Standardstrukturen führen jedes Feld, das SPEC-384 Nr. 4 ohne `?` führt, auch leer.
 */
internal object ModelFixture {
    const val ISSUER = "https://idp.example"
    const val PRINCIPAL = "operator"
    const val PERMISSION = "doc.read"
    val IDENTITY: UUID = UUID.fromString("00000000-0000-4000-8000-000000000001")
    val OTHER_IDENTITY: UUID = UUID.fromString("00000000-0000-4000-8000-000000000002")
    val DOCUMENT: UUID = UUID.fromString("00000000-0000-4000-8000-000000000011")
    val UNIT: UUID = UUID.fromString("00000000-0000-4000-8000-000000000021")
    val PARENT: UUID = UUID.fromString("00000000-0000-4000-8000-000000000022")
    val ROLE: UUID = UUID.fromString("00000000-0000-4000-8000-000000000031")
    val MEASURE: UUID = UUID.fromString("00000000-0000-4000-8000-000000000041")
    val TICKET: UUID = UUID.fromString("00000000-0000-4000-8000-000000000051")

    private val tenant = TenantId("t1")
    private val scope = TransactionScope.Tenant(tenant)
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }

    private fun textAttr(id: String, pseudonymized: Boolean = false) = PropertyDefinition(
        id, DataType.TEXT,
        pseudonymization = if (pseudonymized) Pseudonymization.DETERMINISTIC else Pseudonymization.NONE,
    )

    val snapshots = listOf(
        SchemaSnapshot(
            "identity", "",
            listOf(textAttr("department"), PropertyDefinition("level", DataType.INTEGER), textAttr("alias", true)),
            listOf(
                RelationDefinition("identity_unit", "org_unit", 0, null),
                RelationDefinition("role_assignment", "role", 0, null),
            ),
        ),
        SchemaSnapshot(
            "org_unit", "", listOf(textAttr("name")), listOf(RelationDefinition("org_unit_parent", "org_unit", 0, 1)),
        ),
        SchemaSnapshot(
            "document", "",
            listOf(
                textAttr("name"), textAttr("secret", true), PropertyDefinition("rank", DataType.INTEGER),
                PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(10, 6)),
                PropertyDefinition("total", DataType.DECIMAL, decimal = DecimalDefinition(45, 0)),
                PropertyDefinition("open", DataType.BOOLEAN),
                PropertyDefinition("due", DataType.DATETIME),
                PropertyDefinition("codes", DataType.LIST, DataType.INTEGER),
                PropertyDefinition("rates", DataType.LIST, DataType.DECIMAL, decimal = DecimalDefinition(10, 6)),
            ),
            listOf(
                RelationDefinition("document_unit", "org_unit", 0, null),
                RelationDefinition("document_owner", "identity", 0, 1),
            ),
        ),
        SchemaSnapshot("role", "", listOf(textAttr("name")), emptyList()),
        SchemaSnapshot(
            "measure", "",
            listOf(
                PropertyDefinition("score", DataType.INTEGER, range = RangeDefinition("0", "10")),
                PropertyDefinition(
                    "weight", DataType.DECIMAL, range = RangeDefinition("-1.5", "1.5"), decimal = DecimalDefinition(4, 2),
                ),
                PropertyDefinition("slots", DataType.LIST, DataType.INTEGER, size = SizeDefinition(1, 2)),
                PropertyDefinition(
                    "parts", DataType.LIST, DataType.DECIMAL, size = SizeDefinition(null, 1), decimal = DecimalDefinition(3, 1),
                ),
                PropertyDefinition("title", DataType.TEXT, size = SizeDefinition(null, 3)),
            ),
            emptyList(),
        ),
        SchemaSnapshot(
            "account", "", listOf(textAttr("name")), listOf(RelationDefinition("account_of", "identity", 0, 1)),
        ),
        SchemaSnapshot(
            "ticket", "",
            listOf(
                PropertyDefinition("ref", DataType.UUID), PropertyDefinition("origin", DataType.UUID),
                PropertyDefinition("day", DataType.DATE), PropertyDefinition("due", DataType.DATE),
                PropertyDefinition("state", DataType.ENUM, enumValues = listOf("OPEN", "CLOSED")),
                PropertyDefinition("phase", DataType.ENUM, enumValues = listOf("OPEN", "CLOSED")),
                PropertyDefinition("tags", DataType.LIST, DataType.TEXT, size = SizeDefinition(null, 2)),
                PropertyDefinition("codes", DataType.LIST, DataType.INTEGER),
                PropertyDefinition("rates", DataType.LIST, DataType.DECIMAL, decimal = DecimalDefinition(10, 6)),
                PropertyDefinition("flag", DataType.BOOLEAN), PropertyDefinition("label", DataType.TEXT),
                PropertyDefinition("level", DataType.INTEGER),
                textAttr("secret", true), textAttr("token", true),
            ),
            emptyList(),
        ),
    )

    private val compiler = TenantModelPolicy(
        { error("die Modellprüfung liest den Katalog nicht") },
        { id -> snapshots.firstOrNull { it.typeId == id } },
        { _, _, _ -> error("checkCandidate löst keinen Stand auf") },
        snapshots,
    )

    /**
     * Modellprüfung des Pakets [pkg] in seiner kanonischen Form; fehlt `packageId` oder `version`, trägt der Stand
     * `model` bzw. `1`.
     */
    fun checkPackage(pkg: Map<String, Any>): ModelCheckReport {
        val content = CanonicalJson.write(pkg)
        val ref = PackageRef(
            pkg["packageId"] as? String ?: "model", pkg["version"] as? String ?: "1", "sha256:" + Sha256.hex(content),
        )
        return checkContent(content, ref)
    }

    /** Modellprüfung des Texts [content] mit dem Stand [ref]; der Testaufbau gleicht beide nicht ab. */
    fun checkContent(content: String, ref: PackageRef): ModelCheckReport =
        compiler.checkCandidate(tx, scope, ref, content)

    /** Paket mit `policyModel` [model] und den weiteren Feldern [top]. */
    fun check(model: Map<String, Any>, top: Map<String, Any> = emptyMap()): ModelCheckReport =
        checkPackage(
            mapOf("formatVersion" to "1", "packageId" to "model", "version" to "1", "policyModel" to model) + top,
        )

    fun model(
        rules: List<Map<String, Any>> = listOf(readRule()),
        protected: List<Map<String, Any>> = emptyList(),
        cases: List<Map<String, Any>> = listOf(case()),
    ): Map<String, Any> = mapOf("rules" to rules, "protectedAttributes" to protected, "testCases" to cases)

    fun rule(
        id: String, vararg actions: String, resource: Any = typed("document"), effect: String = "ALLOWANCE",
    ): Map<String, Any> =
        mapOf("ruleId" to id, "effect" to effect, "actions" to actions.toList(), "resource" to resource)

    /** Erlaubt `object.read` an `document` mit [PERMISSION]. */
    fun readRule(): Map<String, Any> = rule("read_doc", "object.read") + ("permission" to PERMISSION)

    fun typed(typeId: String) = mapOf("typeId" to typeId)

    fun step(relation: String, direction: String = "FORWARD", repeat: String = "ONCE") =
        mapOf("relation" to relation, "direction" to direction, "repeat" to repeat)

    fun attr(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

    fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)

    fun integer(value: String) = mapOf("op" to "literal", "type" to "INTEGER", "value" to value)

    fun decimal(value: String) = mapOf("op" to "literal", "type" to "DECIMAL", "value" to value)

    fun bool(value: Boolean) = mapOf("op" to "literal", "type" to "BOOLEAN", "value" to value)

    fun time(value: String) = mapOf("op" to "literal", "type" to "DATETIME", "value" to value)

    fun uuid(value: String) = mapOf("op" to "literal", "type" to "UUID", "value" to value)

    fun op(name: String, vararg args: Map<String, Any>) = mapOf("op" to name, "args" to args.toList())

    fun identity(id: UUID = IDENTITY, active: Boolean = true, attributes: Map<String, Any> = emptyMap()) =
        mapOf("identityId" to id.toString(), "kind" to "PERSON", "active" to active, "attributes" to attributes)

    fun principal(identity: UUID? = IDENTITY, systemRoles: List<String> = emptyList()): Map<String, Any> =
        mapOf("issuer" to ISSUER, "principalId" to PRINCIPAL, "systemRoles" to systemRoles) +
            (identity?.let { mapOf("identityId" to it.toString()) } ?: emptyMap())

    fun obj(typeId: String, id: UUID, attributes: Map<String, Any> = emptyMap(), undetermined: List<String> = emptyList()) =
        mapOf("typeId" to typeId, "objectId" to id.toString(), "attributes" to attributes, "undetermined" to undetermined)

    fun edge(relation: String, source: UUID, target: UUID, dormant: Boolean? = null): Map<String, Any> =
        mapOf("relationTypeId" to relation, "sourceId" to source.toString(), "targetId" to target.toString()) +
            (dormant?.let { mapOf("dormant" to it) } ?: emptyMap())

    fun role(permissions: List<String> = listOf(PERMISSION), assignedTo: List<UUID> = listOf(IDENTITY)) = mapOf(
        "roleId" to ROLE.toString(), "permissions" to permissions, "owners" to emptyList<Any>(),
        "assignedTo" to assignedTo.map(UUID::toString),
    )

    /** Ausgangslage: die Identität mit Principal und Rolle mit [PERMISSION], das Dokument und die Einheit. */
    fun state(
        identities: List<Map<String, Any>> = listOf(identity()),
        principals: List<Map<String, Any>> = listOf(principal()),
        objects: List<Map<String, Any>> = listOf(
            obj("document", DOCUMENT, mapOf("name" to "offen")), obj("org_unit", UNIT),
        ),
        relations: List<Map<String, Any>> = emptyList(),
        roles: List<Map<String, Any>> = listOf(role()),
    ): Map<String, Any> = mapOf(
        "identities" to identities, "principals" to principals, "objects" to objects, "relations" to relations,
        "roles" to roles, "records" to emptyList<Any>(),
    )

    fun objectResource(typeId: String = "document", id: UUID = DOCUMENT) =
        mapOf("kind" to "OBJECT", "typeId" to typeId, "objectId" to id.toString())

    fun request(
        action: String = "object.read", resource: Map<String, Any> = objectResource(),
        subject: Map<String, Any> = mapOf("principal" to mapOf("issuer" to ISSUER, "principalId" to PRINCIPAL)),
    ): Map<String, Any> = subject + mapOf("action" to action, "resource" to resource)

    fun case(
        id: String = "c1", expected: String = "ALLOW", state: Map<String, Any> = state(),
        request: Map<String, Any> = request(),
    ): Map<String, Any> = mapOf("caseId" to id, "state" to state, "request" to request, "expected" to expected)

    /** Feldpfad der zweiten Regel in [model] mit den Regeln `readRule()` und der geprüften (SPEC-387 Nr. 9 b) (1)). */
    const val RULE = "$.policyModel.rules[1]"

    /** Feldpfad des ersten Prüffalls (SPEC-387 Nr. 9 b) (1)). */
    const val CASE = "$.policyModel.testCases[0]"

    /** Feldpfad der Ausgangslage des ersten Prüffalls. */
    const val STATE = "$CASE.state"

    /** Feldpfad der Anfrage des ersten Prüffalls. */
    const val REQUEST = "$CASE.request"

    /**
     * Der Bericht nennt genau einen Verstoß, und dieser ist [code] mit der Regel [ruleId] und dem Feldpfad [path]
     * (SPEC-387 Nr. 9 b) (1), (2) und (4)); ohne [ruleId] nennt er keine Regel.
     */
    fun ModelCheckReport.rejected(
        path: String, ruleId: String? = null, code: ErrorCode = ErrorCode.RULE_PACKAGE_REJECTED,
    ): ModelContentError = rejected(ModelContentError(code, ruleId, path)).single()

    /**
     * Der Bericht nennt genau die Verstöße [errors] in dieser Reihenfolge, jeden ganz mit Code, Regel und Feldpfad
     * (SPEC-387 Nr. 9 b) (4), Ordnung nach Nr. 10 c)); `testResults` ist dann leer (Nr. 10 d)).
     */
    fun ModelCheckReport.rejected(vararg errors: ModelContentError): List<ModelContentError> {
        assertEquals(errors.toList(), contentErrors)
        assertEquals(emptyList<Any>(), testResults)
        return contentErrors
    }

    /** Verstoß `RULE_PACKAGE_REJECTED` am Feldpfad [path] mit der Regel [ruleId]. */
    fun violation(path: String, ruleId: String? = null, code: ErrorCode = ErrorCode.RULE_PACKAGE_REJECTED) =
        ModelContentError(code, ruleId, path)

    /** Kein Verstoß, und jeder Prüffall bestand. */
    fun ModelCheckReport.accepted() {
        assertEquals(emptyList<ModelContentError>(), contentErrors)
        assertTrue(testResults.isNotEmpty() && testResults.all { it.passed }, "$testResults")
    }
}
