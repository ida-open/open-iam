package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.testing.memory.ChangeDefect
import io.github.pt9912.openiam.iam.testing.memory.DrivingDefect
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessWorld
import io.github.pt9912.openiam.iam.testing.memory.AssignmentDefect
import io.github.pt9912.openiam.iam.testing.memory.GrantDefect
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessGrants
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessOffers
import io.github.pt9912.openiam.iam.testing.memory.MemoryRoleAssignments
import io.github.pt9912.openiam.iam.testing.memory.MemoryRoleCatalog
import io.github.pt9912.openiam.iam.testing.memory.OfferRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.RoleRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.MemoryDirectory
import io.github.pt9912.openiam.iam.testing.memory.MemoryDrivingAdapter
import io.github.pt9912.openiam.iam.testing.memory.MemoryIdentitySource
import io.github.pt9912.openiam.iam.testing.memory.MemoryProvisioningTarget
import io.github.pt9912.openiam.iam.testing.memory.MemorySourceFixture
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetFixture
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetReferences
import io.github.pt9912.openiam.iam.testing.memory.ReferenceDefect
import io.github.pt9912.openiam.iam.testing.memory.SameAsDefect
import io.github.pt9912.openiam.iam.testing.memory.SourceDefect
import io.github.pt9912.openiam.iam.testing.memory.TargetDefect

/** Die Aufbauten der Testdoubles im Speicher, je Port mit einer Verletzung einspielbar. */
internal object MemoryContracts {
    const val ADAPTER_ID = "memory"

    private val access = TargetAccess("binding-1", emptyList(), emptyList())

    fun references(defect: ReferenceDefect? = null): ContractReport = TargetReferencesContract.run(ADAPTER_ID) {
        val directory = MemoryDirectory()
        TargetReferencesSubject(MemoryTargetReferences(directory, defect), access, directory)
    }

    fun source(
        defect: SourceDefect? = null,
        sameAs: SameAsDefect = SameAsDefect.CORRECT,
        adapterType: String = "memory",
        supportsAmbiguousValue: Boolean = true,
        detail: String = "",
    ): ContractReport = IdentitySourceContract.run(ADAPTER_ID) {
        val fixture = MemorySourceFixture(supportsAmbiguousValue)
        val binding = OperatorBinding(TenantId("contract-a"), "binding-1", BindingKind.SOURCE, adapterType)
        val source = MemoryIdentitySource(fixture, defect, adapterType, detail)
        IdentitySourceSubject(source, fixture, TenantId("contract-a"), binding, sameAs.compare)
    }

    fun driving(defect: DrivingDefect? = null): ContractReport =
        DrivingAdapterContract.run(ADAPTER_ID) { DrivingAdapterSubject(MemoryDrivingAdapter(defect)) }

    fun target(defect: TargetDefect? = null, reportsRejected: Boolean = true): ContractReport =
        ProvisioningTargetContract.run(ADAPTER_ID) {
            val fixture = MemoryTargetFixture()
            ProvisioningTargetSubject(
                MemoryProvisioningTarget(fixture, defect, reportsRejected),
                fixture,
                targetRef(),
                reportsRejectedRevocations = reportsRejected,
            )
        }

    fun roleCatalog(change: ChangeDefect? = null, rule: RoleRuleDefect? = null): ContractReport =
        RoleCatalogContract.run(ADAPTER_ID) {
            val world = MemoryAccessWorld()
            RoleCatalogSubject(MemoryRoleCatalog(world, change, rule), world)
        }

    fun accessOffer(change: ChangeDefect? = null, rule: OfferRuleDefect? = null): ContractReport =
        AccessOfferContract.run(ADAPTER_ID) {
            val world = MemoryAccessWorld()
            AccessOfferSubject(MemoryAccessOffers(world, change, rule), world)
        }

    fun roleAssignment(defect: AssignmentDefect? = null): ContractReport =
        RoleAssignmentContract.run(ADAPTER_ID) {
            val world = MemoryAccessWorld()
            RoleAssignmentSubject(MemoryRoleAssignments(world, defect), world)
        }

    fun accessGrant(defect: GrantDefect? = null): ContractReport = AccessGrantContract.run(ADAPTER_ID) {
        val world = MemoryAccessWorld()
        AccessGrantSubject(MemoryAccessGrants(world, defect), world)
    }

    private fun targetRef(): TargetRef {
        val grants = listOf("g-a", "g-b", "g-c").map { TargetGrant("group", it) }
        val mapping = TargetMapping(
            scope = emptyMap(),
            objects = listOf(
                ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ALL), Correlation("mail", "email"),
                    "description"),
            ),
            entitlements = emptyList(),
            positiveList = grants,
        )
        return TargetRef(TenantId("contract-a"), "target-1", 1, mapping, access)
    }

    fun runAll(): ContractReport = listOf(
        references(), source(), driving(), target(), roleCatalog(), roleAssignment(), accessOffer(), accessGrant(),
    ).reduce(ContractReport::plus)
}
