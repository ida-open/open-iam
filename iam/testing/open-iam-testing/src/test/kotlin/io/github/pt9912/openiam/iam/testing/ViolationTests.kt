package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.AccessDueDefect
import io.github.pt9912.openiam.iam.testing.memory.AccessEvidenceDefect
import io.github.pt9912.openiam.iam.testing.memory.AssignmentDefect
import io.github.pt9912.openiam.iam.testing.memory.CampaignDefect
import io.github.pt9912.openiam.iam.testing.memory.CommandDefect
import io.github.pt9912.openiam.iam.testing.memory.DeputyDefect
import io.github.pt9912.openiam.iam.testing.memory.BatchDefect
import io.github.pt9912.openiam.iam.testing.memory.OrderDefect
import io.github.pt9912.openiam.iam.testing.memory.ReleaseDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect
import io.github.pt9912.openiam.iam.testing.memory.ReportDefect
import io.github.pt9912.openiam.iam.testing.memory.RequestDefect
import io.github.pt9912.openiam.iam.testing.memory.SodDefect
import io.github.pt9912.openiam.iam.testing.memory.InventoryDefect
import io.github.pt9912.openiam.iam.testing.memory.TargetConfigDefect
import io.github.pt9912.openiam.iam.testing.memory.ChangeDefect
import io.github.pt9912.openiam.iam.testing.memory.DrivingDefect
import io.github.pt9912.openiam.iam.testing.memory.GrantDefect
import io.github.pt9912.openiam.iam.testing.memory.OfferRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.RoleRecalculationDefect
import io.github.pt9912.openiam.iam.testing.memory.RoleRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.ReferenceDefect
import io.github.pt9912.openiam.iam.testing.memory.SameAsDefect
import io.github.pt9912.openiam.iam.testing.memory.SourceDefect
import io.github.pt9912.openiam.iam.testing.memory.TargetDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/** Die Verletzungen der Doubles aller Ports und die Fälle, die sie rot färben müssen. */
class ViolationTests {
    private val references = mapOf(
        ReferenceDefect.FIND_IGNORES_SEARCH_BASE to v("REF-CT-01", "REF-CT-03"),
        ReferenceDefect.FIND_SKIPS_NAME_ATTRIBUTES to v("REF-CT-01"),
        ReferenceDefect.FIND_SKIPS_DN_ATTRIBUTES to v("REF-CT-01"),
        ReferenceDefect.FIND_FOLLOWS_ALIAS to v("REF-CT-03"),
        ReferenceDefect.FIND_DN_COMPARE_EXACT to v("REF-CT-01"),
        ReferenceDefect.HOLDERS_VALUE_IS_ENTRY_DN to v("REF-CT-01"),
        ReferenceDefect.HOLDERS_NEVER to v("REF-CT-01"),
        ReferenceDefect.HOLDERS_SKIP_FORMER_DN to v("REF-CT-01"),
        ReferenceDefect.HOLDERS_ANYWHERE to v("REF-CT-01", "REF-CT-03"),
        ReferenceDefect.DIGEST_CONSTANT to v("REF-CT-01"),
        ReferenceDefect.DIGEST_IGNORES_HOLDERS to v("REF-CT-01"),
        ReferenceDefect.FIND_WRITES to v("REF-CT-01", "REF-CT-03"),
        ReferenceDefect.REMOVE_ALL_VALUES to v("REF-CT-02"),
        ReferenceDefect.REMOVE_MISSING_REPORTED_REMOVED to v("REF-CT-02"),
        ReferenceDefect.REMOVE_REQUIRED_NOT_KEPT to v("REF-CT-02"),
        ReferenceDefect.REMOVE_KEPT_WITHOUT_REASON to v("REF-CT-02"),
        ReferenceDefect.REMOVE_NO_LOCK to v("REF-CT-02"),
        ReferenceDefect.REMOVE_LOCK_WITHOUT_KEY to v("REF-CT-02"),
        ReferenceDefect.REMOVE_LOCKS_AFTER_WRITE to v("REF-CT-02"),
        ReferenceDefect.REMOVE_IGNORES_STOP to v("REF-CT-02"),
        ReferenceDefect.STOP_REPORTS_REMOVED to v("REF-CT-02"),
        ReferenceDefect.STOP_REPORTS_NOT_FOUND to v("REF-CT-02"),
        ReferenceDefect.STOP_KEPT_NOT_RETRYABLE to v("REF-CT-02"),
        ReferenceDefect.STOP_KEPT_WITHOUT_REASON to v("REF-CT-02"),
        ReferenceDefect.REMOVE_TOUCHES_OTHER_ENTRIES to v("REF-CT-02"),
        ReferenceDefect.WITHIN_TEXT_SUFFIX to v("REF-CT-03"),
        ReferenceDefect.WITHIN_NORMALIZED_TEXT_SUFFIX to v("REF-CT-03"),
        ReferenceDefect.WITHIN_NAIVE_SPLIT to v("REF-CT-03"),
        ReferenceDefect.WITHIN_PROPER_ONLY to v("REF-CT-03"),
        ReferenceDefect.WITHIN_EITHER_DIRECTION to v("REF-CT-03"),
        ReferenceDefect.WITHIN_CASE_SENSITIVE_TYPE to v("REF-CT-03"),
        ReferenceDefect.WITHIN_OID_RESOLVED to v("REF-CT-03"),
        ReferenceDefect.WITHIN_OID_UNPARSEABLE to v("REF-CT-03"),
        ReferenceDefect.WITHIN_NO_UNESCAPE to v("REF-CT-03"),
        ReferenceDefect.WITHIN_UNPARSEABLE_TRUE to v("REF-CT-03"),
        ReferenceDefect.WITHIN_UNPARSEABLE_THROWS to v("REF-CT-03"),
    )

    @TestFactory
    fun `target-references faerbt jede Verletzung genau ihre Faelle rot`(): List<DynamicTest> =
        violationTests(ReferenceDefect.entries.toTypedArray(), references) { MemoryContracts.references(it) }

    private val sources = mapOf(
        SourceDefect.DROP_LAST_RECORD to v("SRC-CT-01"),
        SourceDefect.COLUMNS_INCOMPLETE to v("SRC-CT-01"),
        SourceDefect.DIGEST_CONSTANT to v("SRC-CT-01"),
        SourceDefect.DIGEST_COLUMNS_ONLY to v("SRC-CT-01"),
        SourceDefect.DIGEST_FIRST_RECORD_ONLY to v("SRC-CT-01"),
        SourceDefect.DIGEST_LAST_RECORD_ONLY to v("SRC-CT-01"),
        SourceDefect.DIGEST_UNSTABLE to v("SRC-CT-01", "SRC-CT-04"),
        SourceDefect.EMPTY_IS_ERROR to v("SRC-CT-02"),
        SourceDefect.EMPTY_OK_FOR_SUCCESSFACTORS to v(),
        SourceDefect.UNREACHABLE_EMPTY to v("SRC-CT-03"),
        SourceDefect.UNREADABLE_AS_UNAVAILABLE to v("SRC-CT-03"),
        SourceDefect.LIMIT_AS_UNAVAILABLE to v("SRC-CT-03"),
        SourceDefect.ABORT_PARTIAL to v("SRC-CT-03"),
        SourceDefect.ABORT_OTHER_CODE to v("SRC-CT-03"),
        SourceDefect.ABORT_AS_FORMAT_INVALID to v("SRC-CT-03"),
        SourceDefect.POSITION_FROM_ZERO to v("SRC-CT-01", "SRC-CT-04"),
        SourceDefect.POSITION_GAP to v("SRC-CT-01", "SRC-CT-04"),
        SourceDefect.POSITION_DUPLICATE_AT_END to v("SRC-CT-01", "SRC-CT-04"),
        SourceDefect.POSITION_DUPLICATE_AT_DEFECT to v("SRC-CT-04"),
        SourceDefect.UNREACHABLE_AS_LIMIT to v("SRC-CT-03"),
        SourceDefect.MESSAGE_LEAKS_PATH to v("SRC-CT-03"),
        SourceDefect.MESSAGE_LEAKS_VALUE to v("SRC-CT-03"),
        SourceDefect.FIELD_KEYS_NEEDS_CONNECTION to v("SRC-CT-04"),
        SourceDefect.FIELD_KEYS_UNSTABLE to v("SRC-CT-04"),
        SourceDefect.NO_EXIT_COLUMN_DROPS_NAME to v("SRC-CT-04"),
        SourceDefect.READS_SYSTEM_CLOCK to v("SRC-CT-04"),
        SourceDefect.AMBIGUOUS_NOT_FLAGGED to v("SRC-CT-04"),
        SourceDefect.AMBIGUOUS_VALUE_KEPT to v("SRC-CT-04"),
    )

    @TestFactory
    fun `identity-source faerbt jede Verletzung genau ihre Faelle rot`(): List<DynamicTest> =
        violationTests(SourceDefect.entries.toTypedArray(), sources) { MemoryContracts.source(it) }

    @TestFactory
    fun `identity-source faerbt jeden Vergleich von Feldschluesseln mit Verletzung rot`(): List<DynamicTest> =
        violationTests(SameAsDefect.entries.toTypedArray(), SameAsDefect.entries.associateWith { sameAsFailing(it) }) {
            MemoryContracts.source(sameAs = it)
        }

    private fun sameAsFailing(defect: SameAsDefect) =
        if (defect == SameAsDefect.CORRECT) v() else v("SRC-CT-05")

    @Test
    fun `bei successfactors ist eine leere Grundmenge ein Fehler, und der Fall faerbt die Verletzung rot`() {
        MemoryContracts.source(adapterType = "successfactors").assertPassed()
        val violated = MemoryContracts.source(SourceDefect.EMPTY_OK_FOR_SUCCESSFACTORS, adapterType = "successfactors")
        assertEquals(setOf("SRC-CT-02"), violated.failures.map { it.fixtureId }.toSet())
    }

    @Test
    fun `eine Meldung mit Ziffer ist kein gelesener Wert, die Verletzung bleibt rot`() {
        MemoryContracts.source(detail = " Spaltenposition 2, Grenze 1000").assertPassed()
        val leaking = MemoryContracts.source(SourceDefect.MESSAGE_LEAKS_PATH, detail = " Spaltenposition 2")
        assertEquals(setOf("SRC-CT-03"), leaking.failures.map { it.fixtureId }.toSet())
    }

    @Test
    fun `eine Quelle ohne nicht eindeutigen Wert besteht, der Bericht nennt den fehlenden Teil`() {
        val report = MemoryContracts.source(supportsAmbiguousValue = false)
        report.assertPassed()
        assertEquals(listOf("SRC-CT-04"), report.cases.filter { it.partial != null }.map { it.fixtureId })
    }

    private val driving = mapOf(
        DrivingDefect.TENANT_FROM_REQUEST_ONLY to v("ISO-08"),
        DrivingDefect.PERMISSIONS_AS_TENANT_PROOF to v("ISO-08"),
        DrivingDefect.READ_NOT_BOUND to v("ISO-08"),
        DrivingDefect.WRITE_NOT_BOUND to v("ISO-08"),
        DrivingDefect.DENIES_AFTER_DRIVEN_CALL to v("ISO-08", "ISO-09"),
        DrivingDefect.DENIAL_WRONG_CODE to v("ISO-08", "ISO-09"),
        DrivingDefect.DENIES_OWN_TENANT to v("ISO-08", "ISO-09"),
        DrivingDefect.ISSUER_SCOPE_IGNORED to v("ISO-09"),
        DrivingDefect.ISSUER_SCOPE_NOT_ON_ADMIN to v("ISO-09"),
        DrivingDefect.ISSUER_SCOPE_NOT_ON_READ to v("ISO-09"),
        DrivingDefect.ISSUER_SCOPE_NOT_ON_WRITE to v("ISO-09"),
        DrivingDefect.ISSUER_ALL_DENIES_B to v("ISO-09"),
        DrivingDefect.LIST_IGNORES_ISSUER to v("ISO-09"),
        DrivingDefect.LIST_ALL_ONLY_FIRST to v("ISO-09"),
        DrivingDefect.CONFIG_ACCEPTS_NO_SCOPE to v("ISO-09"),
        DrivingDefect.CONFIG_ACCEPTS_BOTH to v("ISO-09"),
        DrivingDefect.CONFIG_ACCEPTS_EMPTY_LIST to v("ISO-09"),
        DrivingDefect.CONFIG_ACCEPTS_EMPTY_REASON to v("ISO-09"),
        DrivingDefect.CONFIG_ACCEPTS_BLANK_REASON to v("ISO-09"),
        DrivingDefect.REJECTION_NOT_RECORDED to v("ISO-09"),
        DrivingDefect.REJECTION_RECORDED_TWICE to v("ISO-09"),
        DrivingDefect.REJECTION_WRONG_TENANT to v("ISO-09"),
        DrivingDefect.REJECTION_WRONG_CORRELATION_ID to v("ISO-09"),
        DrivingDefect.REJECTION_WRONG_PRINCIPAL to v("ISO-09"),
    )

    @TestFactory
    fun `driving-adapter faerbt jede Verletzung genau ihre Faelle rot`(): List<DynamicTest> =
        violationTests(DrivingDefect.entries.toTypedArray(), driving) { MemoryContracts.driving(it) }

    private val targets = TargetCatalog.expected

    @TestFactory
    fun `provisioning-target faerbt jede Verletzung genau ihre Faelle rot`(): List<DynamicTest> =
        violationTests(TargetDefect.entries.toTypedArray(), targets) { MemoryContracts.target(it) }

    @Test
    fun `ein Ziel ohne die Angabe der abgewiesenen Entzuege liefert null und besteht`() {
        MemoryContracts.target(reportsRejected = false).assertPassed()
    }

    @TestFactory
    fun `role-catalog faerbt jede Verletzung des Aenderungsvorschlags genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(ChangeDefect.entries.toTypedArray(), AccessCatalog.roleChanges) {
            MemoryContracts.roleCatalog(change = it)
        }

    @TestFactory
    fun `role-catalog faerbt jede Verletzung der Definition genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(RoleRuleDefect.entries.toTypedArray(), AccessCatalog.roleRules) {
            MemoryContracts.roleCatalog(rule = it)
        }

    @TestFactory
    fun `Rollen-Neuberechnung faerbt jede Verletzung genau ihr Szenario rot`(): List<DynamicTest> {
        val defects = RoleRecalculationDefect.entries.toTypedArray()
        return violationTests(defects, defects.associateWith { setOf("ROL-SC-15") }) {
            MemoryContracts.roleCatalog(recalculation = it)
        }
    }

    @TestFactory
    fun `access-offer faerbt jede Verletzung des Aenderungsvorschlags genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(ChangeDefect.entries.toTypedArray(), AccessCatalog.offerChanges) {
            MemoryContracts.accessOffer(change = it)
        }

    @TestFactory
    fun `access-offer faerbt jede Verletzung der Definition genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(OfferRuleDefect.entries.toTypedArray(), AccessCatalog.offerRules) {
            MemoryContracts.accessOffer(rule = it)
        }

    @TestFactory
    fun `role-assignment faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(AssignmentDefect.entries.toTypedArray(), AccessCatalog.assignments) {
            MemoryContracts.roleAssignment(it)
        }

    @TestFactory
    fun `access-grant faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(GrantDefect.entries.toTypedArray(), AccessCatalog.grants) { MemoryContracts.accessGrant(it) }

    @TestFactory
    fun `ASSIGNMENT_DUE faerbt jede Verletzung in beiden Szenarien rot`(): List<DynamicTest> {
        val defects = AccessDueDefect.entries.toTypedArray()
        return violationTests(defects, defects.associateWith { setOf("ASG-SC-08") }) {
            MemoryContracts.roleAssignment(due = it)
        } + violationTests(defects, defects.associateWith { setOf("GRT-SC-06") }) {
            MemoryContracts.accessGrant(due = it)
        }
    }

    @TestFactory
    fun `Audit und Outbox faerben Verletzungen an jedem Access-Port rot`(): List<DynamicTest> {
        val defects = AccessEvidenceDefect.entries.toTypedArray()
        val catalogDefects = defects.filterNot { it == AccessEvidenceDefect.RELATION_EVENT_MISSING }.toTypedArray()
        val lifecycleDefects = defects.filterNot { it.name.startsWith("CATALOG_AUDIT_") }.toTypedArray()
        return violationTests(catalogDefects, catalogDefects.associateWith { setOf("ROL-SC-15") }) {
            MemoryContracts.roleCatalog(evidence = it)
        } + violationTests(catalogDefects, catalogDefects.associateWith { setOf("OFR-SC-13") }) {
            MemoryContracts.accessOffer(evidence = it)
        } + violationTests(lifecycleDefects, lifecycleDefects.associateWith { setOf("ASG-SC-08") }) {
            MemoryContracts.roleAssignment(evidence = it)
        } + violationTests(lifecycleDefects, lifecycleDefects.associateWith { setOf("GRT-SC-06") }) {
            MemoryContracts.accessGrant(evidence = it)
        }
    }

    @TestFactory
    fun `deputy faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(DeputyDefect.entries.toTypedArray(), GovernanceCatalog.deputies) { MemoryContracts.deputy(it) }

    @TestFactory
    fun `deputy faerbt jede Verletzung der commandId genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), GovernanceCatalog.deputyCommands) {
            MemoryContracts.deputy(command = it)
        }

    @TestFactory
    fun `deputy faerbt jede Verletzung der Seiten genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(GovernanceCatalog.deputyPages.keys.toTypedArray(), GovernanceCatalog.deputyPages) {
            MemoryContracts.deputy(paging = it)
        }

    @TestFactory
    fun `access-request faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(RequestDefect.entries.toTypedArray(), ApprovalCatalog.accessRequests) {
            MemoryContracts.accessRequest(it)
        }

    @TestFactory
    fun `access-request faerbt jede Verletzung der commandId genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), ApprovalCatalog.requestCommands) {
            MemoryContracts.accessRequest(command = it)
        }

    @TestFactory
    fun `access-request faerbt jede Verletzung der Seiten genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(ApprovalCatalog.requestPages.keys.toTypedArray(), ApprovalCatalog.requestPages) {
            MemoryContracts.accessRequest(paging = it)
        }

    @TestFactory
    fun `recertification faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(CampaignDefect.entries.toTypedArray(), ApprovalCatalog.campaigns) {
            MemoryContracts.recertification(it)
        }

    @TestFactory
    fun `recertification faerbt jede Verletzung der commandId genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), ApprovalCatalog.campaignCommands) {
            MemoryContracts.recertification(command = it)
        }

    @TestFactory
    fun `recertification faerbt jede Verletzung der Seiten genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(ApprovalCatalog.campaignPages.keys.toTypedArray(), ApprovalCatalog.campaignPages) {
            MemoryContracts.recertification(paging = it)
        }

    @TestFactory
    fun `sod-exception faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(SodDefect.entries.toTypedArray(), GovernanceCatalog.sodExceptions) {
            MemoryContracts.sodException(it)
        }

    @TestFactory
    fun `sod-exception faerbt jede Verletzung der commandId genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), GovernanceCatalog.sodCommands) {
            MemoryContracts.sodException(command = it)
        }

    @TestFactory
    fun `sod-exception faerbt jede Verletzung von limit und Cursor genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(GovernanceCatalog.sodPages.keys.toTypedArray(), GovernanceCatalog.sodPages) {
            MemoryContracts.sodException(paging = it)
        }

    @TestFactory
    fun `access-report faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(ReportDefect.entries.toTypedArray(), GovernanceCatalog.reports) {
            MemoryContracts.accessReport(it)
        }

    @TestFactory
    fun `access-report faerbt jede Verletzung der Seiten genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(PageDefect.entries.toTypedArray(), GovernanceCatalog.reportPages) {
            MemoryContracts.accessReport(paging = it)
        }

    @TestFactory
    fun `target-mapping faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(
            (TargetConfigDefect.entries - TargetConfigCatalog.mappingNotApplicable).toTypedArray(),
            TargetConfigCatalog.mapping,
        ) { MemoryContracts.targetMapping(it) }

    @TestFactory
    fun `target-mapping faerbt jede Verletzung der commandId genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), TargetConfigCatalog.mappingCommands) {
            MemoryContracts.targetMapping(command = it)
        }

    @TestFactory
    fun `target-mapping faerbt jede Verletzung von limit genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(TargetConfigCatalog.pages.toTypedArray(), TargetConfigCatalog.mappingPages) {
            MemoryContracts.targetMapping(paging = it)
        }

    @TestFactory
    fun `target-adoption faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(TargetConfigDefect.entries.toTypedArray(), TargetConfigCatalog.adoption) {
            MemoryContracts.targetAdoption(it)
        }

    @TestFactory
    fun `target-adoption faerbt jede Verletzung der commandId genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), TargetConfigCatalog.adoptionCommands) {
            MemoryContracts.targetAdoption(command = it)
        }

    @TestFactory
    fun `target-adoption faerbt jede Verletzung von limit genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(TargetConfigCatalog.pages.toTypedArray(), TargetConfigCatalog.adoptionPages) {
            MemoryContracts.targetAdoption(paging = it)
        }

    @TestFactory
    fun `provisioning-order faerbt jede Verletzung genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(OrderDefect.entries.toTypedArray(), ProvisioningOrderCatalog.defects) {
            MemoryContracts.provisioningOrder(it)
        }

    @TestFactory
    fun `provisioning-order faerbt jede Verletzung der commandId genau ihr Szenario rot`(): List<DynamicTest> =
        violationTests(CommandDefect.entries.toTypedArray(), ProvisioningOrderCatalog.commands) {
            MemoryContracts.provisioningOrder(command = it)
        }

    @TestFactory
    fun `provisioning-order faerbt jede Verletzung der Seiten genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(ProvisioningOrderCatalog.pages.keys.toTypedArray(), ProvisioningOrderCatalog.pages) {
            MemoryContracts.provisioningOrder(paging = it)
        }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `provisioning-order faerbt jede Verletzung von resumeTarget genau ihre Szenarien rot`(): List<DynamicTest> =
        violationTests(BatchDefect.entries.toTypedArray(), ProvisioningOrderCatalog.batches) {
            MemoryContracts.provisioningOrder(batch = it)
        }

    @TestFactory
    fun `provisioning-order faerbt jede Verletzung der Freigabe zum Loeschen genau ihre Szenarien rot`():
        List<DynamicTest> = violationTests(ReleaseDefect.entries.toTypedArray(), ProvisioningOrderCatalog.releases) {
        MemoryContracts.provisioningOrder(release = it)
    }
    @TestFactory
    fun `Inventarverletzungen faerben genau ihre Szenarien`(): List<DynamicTest> =
        violationTests(InventoryDefect.entries.toTypedArray(), InventoryCatalog.defects) {
            MemoryContracts.inventory(defect = it)
        }

    @TestFactory
    fun `verletzte Inventarseiten faerben Bericht und Ausnehmungsliste`(): List<DynamicTest> =
        violationTests(InventoryCatalog.pages.keys.toTypedArray(), InventoryCatalog.pages) {
            MemoryContracts.inventory(page = it)
        }
}
