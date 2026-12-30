package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import java.util.UUID

/** Aufbau und Anfragen der Szenarien von `BusinessLogicRuntime`. */
internal object RuntimeSupport {
    const val PACKAGE = "contract-package"
    const val CORRELATION = "00000000-0000-0000-0000-000000000304"
    val first: UUID = UUID(0L, 1L)
    val second: UUID = UUID(0L, 2L)

    /** Eine Entscheidung und eine Aktion, die immer zutreffen, eine Entscheidung nach `FLAG`, eine Abweisung und eine Berechnung. */
    val activeRules = listOf(
        RuntimeRuleSeed("d1", EffectKind.DECIDE, decision = "ALLOW", explanation = "because"),
        RuntimeRuleSeed("a1", EffectKind.REQUEST_ACTION, action = "NOTIFY"),
        RuntimeRuleSeed("d2", EffectKind.DECIDE, RuleCondition.FLAG_SET, decision = "REVIEW", explanation = "flagged"),
        RuntimeRuleSeed("j2", EffectKind.REJECT, RuleCondition.FLAG_SET, code = "R_2"),
        RuntimeRuleSeed("c1", EffectKind.SET_CALCULATED_ATTRIBUTE, attributeId = RuntimeWorld.NOTE),
    )

    /** Der frühere Stand: eine Entscheidung und eine Abweisung, die immer zutrifft. */
    val earlierRules = listOf(
        RuntimeRuleSeed("rv1", EffectKind.DECIDE, decision = "OLD", explanation = "earlier"),
        RuntimeRuleSeed("rj0", EffectKind.REJECT, code = "R_0"),
    )

    val standardPackage = RuntimePackageSeed(
        PACKAGE, listOf(RuntimeVersionSeed("1", earlierRules), RuntimeVersionSeed("2", activeRules)), active = "2",
    )

    /** Ein Paket gleicher Kennung in Mandant B: Seine Regeln erscheinen in keinem Ergebnis von Mandant A. */
    val foreignPackage = RuntimePackageSeed(
        PACKAGE,
        listOf(
            RuntimeVersionSeed(
                "9",
                listOf(
                    RuntimeRuleSeed("f1", EffectKind.REJECT, code = "R_F"),
                    RuntimeRuleSeed("f2", EffectKind.DECIDE, decision = "FOREIGN", explanation = "foreign"),
                ),
            ),
        ),
        active = "9",
    )

    fun id(number: Long): UUID = UUID(0L, number)

    fun text(value: String) = TypedValue.Text(value)

    /** Die Welt der meisten Szenarien: ein Objekt in Version 3 ohne gesetztes `FLAG` und das Paket. */
    fun RuntimeSubject.world(tenantId: TenantId = A) {
        fixture.seedObject(
            tenantId, first, 3L,
            mapOf(RuntimeWorld.FLAG to TypedValue.Bool(false), RuntimeWorld.REF to text("r1")),
        )
        fixture.installPackage(tenantId, standardPackage)
        if (tenantId == A) fixture.installPackage(ContractTenants.B, foreignPackage)
    }

    fun RuntimeSubject.full(tenantId: TenantId = A, id: String = "operator"): SecurityContext =
        fixture.principal(tenantId, id, (1L..300L).map(::id).toSet(), mayCreate = true, mayReadSchema = true)

    fun validation(
        objectId: UUID? = null,
        properties: Map<String, TypedValue?> = emptyMap(),
        schemaVersion: String? = null,
        tenantId: TenantId = A,
    ) = ValidationRequest(
        tenantId, CORRELATION, RuntimeWorld.TYPE, objectId, schemaVersion, properties, emptyList(), emptyList(),
    )

    fun evaluation(
        objectId: UUID = first,
        version: String? = null,
        ruleId: String? = null,
        simulate: Boolean = false,
        change: Map<String, TypedValue?>? = null,
        schemaVersion: String? = null,
        tenantId: TenantId = A,
    ) = EvaluationRequest(
        tenantId, CORRELATION, PACKAGE, version, ruleId, schemaVersion, RuntimeWorld.TYPE, objectId, simulate,
        change?.let { ProposedChange(it, emptyList(), emptyList()) },
    )

    fun dependencies(packageId: String? = null, version: String? = null, tenantId: TenantId = A) =
        DependencyRequest(tenantId, CORRELATION, packageId, version)

    fun query(
        value: ObjectValue,
        schemaVersion: String,
        attributeId: String = RuntimeWorld.REF,
        limit: Int? = null,
        cursor: String? = null,
        addressUse: AddressUse = AddressUse.NONE,
        tenantId: TenantId = A,
    ) = AttributeQuery(
        tenantId, RuntimeWorld.TYPE, attributeId, value, addressUse, cursor, limit, schemaVersion, CORRELATION,
    )
}
