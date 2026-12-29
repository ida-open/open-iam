package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.testing.memory.AccessDueDefect
import io.github.pt9912.openiam.iam.testing.memory.AccessEvidenceDefect
import io.github.pt9912.openiam.iam.testing.memory.AssignmentDefect
import io.github.pt9912.openiam.iam.testing.memory.BatchDefect
import io.github.pt9912.openiam.iam.testing.memory.CampaignDefect
import io.github.pt9912.openiam.iam.testing.memory.ChangeDefect
import io.github.pt9912.openiam.iam.testing.memory.CommandDefect
import io.github.pt9912.openiam.iam.testing.memory.DeputyDefect
import io.github.pt9912.openiam.iam.testing.memory.DrivingDefect
import io.github.pt9912.openiam.iam.testing.memory.GrantDefect
import io.github.pt9912.openiam.iam.testing.memory.InventoryDefect
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessGrants
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessOffers
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessReportFixture
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessReports
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessRequests
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessWork
import io.github.pt9912.openiam.iam.testing.memory.MemoryAccessWorld
import io.github.pt9912.openiam.iam.testing.memory.MemoryDeputies
import io.github.pt9912.openiam.iam.testing.memory.MemoryDirectory
import io.github.pt9912.openiam.iam.testing.memory.MemoryDrivingAdapter
import io.github.pt9912.openiam.iam.testing.memory.MemoryGovernanceTransitions
import io.github.pt9912.openiam.iam.testing.memory.MemoryGovernanceWorld
import io.github.pt9912.openiam.iam.testing.memory.MemoryIdentitySource
import io.github.pt9912.openiam.iam.testing.memory.MemoryInventoryPort
import io.github.pt9912.openiam.iam.testing.memory.MemoryInventoryWorld
import io.github.pt9912.openiam.iam.testing.memory.MemoryMatchRule
import io.github.pt9912.openiam.iam.testing.memory.MemoryOrderWorld
import io.github.pt9912.openiam.iam.testing.memory.MemoryProvisioningOrders
import io.github.pt9912.openiam.iam.testing.memory.MemoryProvisioningTarget
import io.github.pt9912.openiam.iam.testing.memory.MemoryRecertifications
import io.github.pt9912.openiam.iam.testing.memory.MemoryRoleAssignments
import io.github.pt9912.openiam.iam.testing.memory.MemoryRoleCatalog
import io.github.pt9912.openiam.iam.testing.memory.MemorySodExceptions
import io.github.pt9912.openiam.iam.testing.memory.MemorySourceFixture
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetAdoption
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetFixture
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetMapping
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetReferences
import io.github.pt9912.openiam.iam.testing.memory.MemoryTargetWorld
import io.github.pt9912.openiam.iam.testing.memory.OfferRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.OrderDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect
import io.github.pt9912.openiam.iam.testing.memory.ReferenceDefect
import io.github.pt9912.openiam.iam.testing.memory.ReleaseDefect
import io.github.pt9912.openiam.iam.testing.memory.ReportDefect
import io.github.pt9912.openiam.iam.testing.memory.RequestDefect
import io.github.pt9912.openiam.iam.testing.memory.RoleRecalculationDefect
import io.github.pt9912.openiam.iam.testing.memory.RoleRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.SameAsDefect
import io.github.pt9912.openiam.iam.testing.memory.SodDefect
import io.github.pt9912.openiam.iam.testing.memory.SourceDefect
import io.github.pt9912.openiam.iam.testing.memory.TargetChangeEngine
import io.github.pt9912.openiam.iam.testing.memory.TargetConfigDefect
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
        DrivingAdapterContract.run(ADAPTER_ID) {
            val rejections = RecordingIssuerRejections()
            DrivingAdapterSubject(MemoryDrivingAdapter(defect, rejections), rejections)
        }

    /**
     * Fälle von `provisioning-target` gegen das Double; [uniqueMatchKey] und [targetDerivedReasonCode] setzen die
     * Fähigkeitskennzeichen des Aufbaus, mit [deactivatesLast] deaktiviert das Double nach den Entzügen, [wrap] legt
     * eine Hülle um das Double und sieht dessen Ziel. [controls] ersetzt die Mittel für den Fall.
     */
    fun target(
        defect: TargetDefect? = null,
        reportsRejected: Boolean = true,
        uniqueMatchKey: Boolean = false,
        targetDerivedReasonCode: Boolean = false,
        deactivatesLast: Boolean = false,
        controls: (MemoryTargetFixture) -> TargetFixture = { it },
        wrap: (ProvisioningTarget, TargetFixture) -> ProvisioningTarget = { target, _ -> target },
    ): ContractReport =
        ProvisioningTargetContract.run(ADAPTER_ID) {
            val fixture = MemoryTargetFixture()
            ProvisioningTargetSubject(
                wrap(
                    MemoryProvisioningTarget(fixture, defect, reportsRejected, deactivatesLast = deactivatesLast),
                    fixture,
                ),
                controls(fixture),
                targetRef(),
                comparison(fixture, defect),
                reportsRejectedRevocations = reportsRejected,
                uniqueMatchKey = uniqueMatchKey,
                targetDerivedReasonCode = targetDerivedReasonCode,
            )
        }

    fun roleCatalog(
        change: ChangeDefect? = null,
        rule: RoleRuleDefect? = null,
        evidence: AccessEvidenceDefect? = null,
        recalculation: RoleRecalculationDefect? = null,
    ): ContractReport = RoleCatalogContract.run(ADAPTER_ID) {
        val world = accessWorld(evidence)
        world.recalculation.defect = recalculation
        RoleCatalogSubject(MemoryRoleCatalog(world, change, rule), world, MemoryAccessWork(world))
    }

    fun accessOffer(
        change: ChangeDefect? = null,
        rule: OfferRuleDefect? = null,
        evidence: AccessEvidenceDefect? = null,
    ): ContractReport = AccessOfferContract.run(ADAPTER_ID) {
        val world = accessWorld(evidence)
        AccessOfferSubject(MemoryAccessOffers(world, change, rule), world)
    }

    fun roleAssignment(
        defect: AssignmentDefect? = null,
        due: AccessDueDefect? = null,
        evidence: AccessEvidenceDefect? = null,
    ): ContractReport = RoleAssignmentContract.run(ADAPTER_ID) {
        val world = accessWorld(evidence)
        RoleAssignmentSubject(MemoryRoleAssignments(world, defect), world, MemoryAccessWork(world, due))
    }

    fun accessGrant(
        defect: GrantDefect? = null,
        due: AccessDueDefect? = null,
        evidence: AccessEvidenceDefect? = null,
    ): ContractReport = AccessGrantContract.run(ADAPTER_ID) {
        val world = accessWorld(evidence)
        AccessGrantSubject(MemoryAccessGrants(world, defect), world, MemoryAccessWork(world, due))
    }

    private fun accessWorld(evidence: AccessEvidenceDefect?) =
        MemoryAccessWorld().also { it.effects.defect = evidence }

    fun deputy(
        defect: DeputyDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
    ): ContractReport = DeputyContract.run(ADAPTER_ID) {
        val world = MemoryGovernanceWorld()
        val deputies = MemoryDeputies(world, defect, command, paging)
        val transitions = MemoryGovernanceTransitions(world, deputies, MemorySodExceptions(world))
        DeputySubject(deputies, transitions, transitions)
    }

    fun sodException(
        defect: SodDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
    ): ContractReport = SodExceptionContract.run(ADAPTER_ID) {
        val world = MemoryGovernanceWorld()
        val exceptions = MemorySodExceptions(world, defect, command, paging)
        val transitions = MemoryGovernanceTransitions(world, MemoryDeputies(world), exceptions)
        SodExceptionSubject(exceptions, transitions, transitions)
    }

    fun accessReport(defect: ReportDefect? = null, paging: PageDefect? = null): ContractReport =
        AccessReportContract.run(ADAPTER_ID) {
            val world = MemoryGovernanceWorld()
            val fixture = MemoryAccessReportFixture(world)
            AccessReportSubject(MemoryAccessReports(world, defect, paging), fixture)
        }

    fun accessRequest(
        defect: RequestDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
    ): ContractReport = AccessRequestContract.run(ADAPTER_ID) {
        val world = MemoryGovernanceWorld()
        AccessRequestSubject(MemoryAccessRequests(world, defect, command, paging), world)
    }

    fun recertification(
        defect: CampaignDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
    ): ContractReport = RecertificationContract.run(ADAPTER_ID) {
        val world = MemoryGovernanceWorld()
        RecertificationSubject(MemoryRecertifications(world, defect, command, paging), world)
    }

    fun provisioningOrder(
        defect: OrderDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
        batch: BatchDefect? = null,
        release: ReleaseDefect? = null,
    ): ContractReport = ProvisioningOrderContract.run(ADAPTER_ID) {
        val world = MemoryOrderWorld(
            startVersion = if (defect == OrderDefect.ORDER_STARTS_AT_ZERO) 0 else 1,
            typePermissionNeedsOrder = defect == OrderDefect.TYPE_PERMISSION_NEEDS_ORDER,
        )
        ProvisioningOrderSubject(MemoryProvisioningOrders(world, defect, command, paging, batch, release), world)
    }

    private fun targetConfig(
        defect: TargetConfigDefect?,
        command: CommandDefect?,
        paging: PageDefect?,
    ): TargetConfigSubject {
        val world = MemoryTargetWorld()
        val engine = TargetChangeEngine(world, defect, command, paging)
        return TargetConfigSubject(MemoryTargetMapping(engine), MemoryTargetAdoption(engine), world)
    }

    fun targetMapping(
        defect: TargetConfigDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
    ): ContractReport = TargetMappingContract.run(ADAPTER_ID) { targetConfig(defect, command, paging) }

    fun targetAdoption(
        defect: TargetConfigDefect? = null,
        command: CommandDefect? = null,
        paging: PageDefect? = null,
    ): ContractReport = TargetAdoptionContract.run(ADAPTER_ID) { targetConfig(defect, command, paging) }

    /** Das Double vergleicht ohne Groß- und Kleinschreibung; seine zweite Regel vergleicht genau. */
    private fun comparison(fixture: MemoryTargetFixture, defect: TargetDefect?): MatchComparison {
        fun text(value: String) = TypedValue.Text(value)
        val bound = targetRef()
        val field = bound.mapping.objects.map { it.copy(correlation = it.correlation.copy(target = "phone")) }
        return MatchComparison(
            equal = listOf(text("M-1") to text("m-1"), text("e\u0301") to text("\u00c9")),
            different = listOf(text("m-1") to text("m-2"), text("m-1") to text("m-1 ")),
            invalid = TypedValue.Bool(true),
            unproven = bound.copy(mapping = bound.mapping.copy(objects = field)),
            mandatory = false,
            changedRule = MemoryProvisioningTarget(fixture, defect, rule = MemoryMatchRule.EXACT),
        )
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

    fun inventory(defect: InventoryDefect? = null, page: PageDefect? = null): ContractReport =
        InventoryContract.run(ADAPTER_ID) {
            val world = MemoryInventoryWorld()
            InventorySubject(MemoryInventoryPort(world, defect, page), world)
        }

    fun catalogs(): List<GateCatalog> = listOf(
        GateCatalog("driven", TargetReferencesContract.PORT_ID, references()),
        GateCatalog("driven", IdentitySourceContract.PORT_ID, source()),
        GateCatalog("driving", DrivingAdapterContract.PORT_ID, driving()),
        GateCatalog("driven", ProvisioningTargetContract.PORT_ID, target()),
        GateCatalog("driving", RoleCatalogContract.PORT_ID, roleCatalog()),
        GateCatalog("driving", RoleAssignmentContract.PORT_ID, roleAssignment()),
        GateCatalog("driving", AccessOfferContract.PORT_ID, accessOffer()),
        GateCatalog("driving", AccessGrantContract.PORT_ID, accessGrant()),
        GateCatalog("driving", DeputyContract.PORT_ID, deputy()),
        GateCatalog("driving", SodExceptionContract.PORT_ID, sodException()),
        GateCatalog("driving", AccessReportContract.PORT_ID, accessReport()),
        GateCatalog("driving", AccessRequestContract.PORT_ID, accessRequest()),
        GateCatalog("driving", RecertificationContract.PORT_ID, recertification()),
        GateCatalog("driving", TargetMappingContract.PORT_ID, targetMapping()),
        GateCatalog("driving", TargetAdoptionContract.PORT_ID, targetAdoption()),
        GateCatalog("driving", ProvisioningOrderContract.PORT_ID, provisioningOrder()),
        GateCatalog("driving", InventoryContract.PORT_ID, inventory()),
    )
}
