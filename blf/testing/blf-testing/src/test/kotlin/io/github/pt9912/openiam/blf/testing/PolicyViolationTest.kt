package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.Defect
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import io.github.pt9912.openiam.blf.testing.memory.PolicyDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Jeder Fall der Policy-Ports und der Systemrollen wird rot, wenn das Testdouble die Zusage bricht, die er prüft:
 * je Verletzung der Port, in den sie eingespielt ist, und genau die Fälle, die rot werden müssen.
 * Die Menge ist gleich, nicht Teilmenge: ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall, der die
 * Zusage nicht prüft. Eine Kopplung ist gewollt, wo ein Fall dieselbe Frage nach einer Änderung wiederholt
 * (`POLICY_DECISION_CACHED`) oder dieselbe Hilfe nutzt (`KEY_SHORT`: die Länge prüft jeder Abruf eines Schlüssels).
 */
class PolicyViolationTest {
    private class Violation(
        val portId: String,
        val defect: PolicyDefect,
        val failing: Set<String>,
        val erroring: Set<String> = emptySet(),
        val marker: String? = null,
    )

    private fun v(portId: String, defect: PolicyDefect, vararg failing: String) =
        Violation(portId, defect, failing.toSet())

    /** Die Meldung eines roten Falls nennt [marker]: Zwei Verletzungen gleicher Menge brechen verschiedene Aussagen. */
    private fun m(portId: String, defect: PolicyDefect, marker: String, vararg failing: String) =
        Violation(portId, defect, failing.toSet(), marker = marker)

    /** Verletzung von `valueEqualityForms`, die allein `PDS-CT-07` mit [marker] meldet. */
    private fun f(defect: PolicyDefect, marker: String) = m("policy-data-source", defect, marker, "PDS-CT-07")

    /** Ein `java.lang.Error` des Adapters: der Fall ist `ERROR`, nicht `FAIL`. */
    private fun errors(portId: String, defect: PolicyDefect, vararg erroring: String) =
        Violation(portId, defect, emptySet(), erroring.toSet())

    private val violations = listOf(
        v("policy-data-source", PolicyDefect.VIEW_FIND_IGNORES_TENANT, "PDS-CT-01", "ISO-01"),
        m("policy-data-source", PolicyDefect.VIEW_FIND_OUTAGE_AS_MISSING, "find bei nicht lesbarer Datenhaltung", "PDS-CT-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_IGNORES_TENANT, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_SIGNED_ORDER, "PDS-CT-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_AFTER_INCLUSIVE, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_IGNORES_LIMIT, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_RELATIONS_AFTER_INCLUSIVE, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_RELATIONS_SKIP, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_RELATIONS_IGNORE_TENANT, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_COUNT_OFF_BY_ONE, "PDS-CT-02", "PDS-CT-05", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_IGNORES_END, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_DORMANT_IGNORED, "PDS-CT-03"),
        v("policy-data-source", PolicyDefect.VIEW_DORMANT_WITHOUT_SOURCE, "PDS-CT-03", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_UNDETERMINED_MISSING, "PDS-CT-04"),
        v("policy-data-source", PolicyDefect.VIEW_PSEUDONYM_AS_TEXT, "PDS-CT-04"),
        v("policy-data-source", PolicyDefect.VIEW_STALE_SNAPSHOT, "PDS-CT-05"),
        v("policy-data-source", PolicyDefect.VIEW_INSTALLATION_SEES_TENANTS, "PDS-CT-05"),
        v("policy-data-source", PolicyDefect.VIEW_FORMS_IGNORE_TENANT, "PDS-CT-06"),
        v("policy-data-source", PolicyDefect.VIEW_FORMS_UNSORTED, "PDS-CT-06"),
        f(PolicyDefect.VIEW_VALUE_FORMS_OF_CURRENT, "zu Version 1 von"),
        f(PolicyDefect.VIEW_VALUE_FORMS_UNSORTED, "in derselben Transaktion"),
        f(PolicyDefect.VIEW_VALUE_FORMS_IGNORE_OBJECT, "zu Version 1 von"),
        f(PolicyDefect.VIEW_VALUE_FORMS_IGNORE_ATTRIBUTE, "zu einem anderen Attribut"),
        f(PolicyDefect.VIEW_VALUE_FORMS_IGNORE_TENANT, "contract-key-3"),
        f(PolicyDefect.VIEW_VALUE_FORMS_OBJECT_IGNORES_TENANT, "die Kennung eines anderen Mandanten"),
        f(PolicyDefect.VIEW_VALUE_FORMS_PLAIN_ATTRIBUTE_IGNORES_TENANT, "ein anderes Attribut am Objekt"),
        f(PolicyDefect.VIEW_VALUE_FORMS_IGNORE_TYPE, "für einen anderen Typ"),
        f(PolicyDefect.VIEW_VALUE_FORMS_MISSING_AS_EMPTY, "für eine unbekannte Kennung"),
        f(PolicyDefect.VIEW_VALUE_FORMS_STALE, "nach der Rückkehr des Werts in derselben"),
        v("system-role", PolicyDefect.ROLE_IGNORES_ISSUER, "SRP-CT-01", "ISO-01"),
        v("system-role", PolicyDefect.ROLE_IGNORES_TENANT, "SRP-CT-01", "ISO-01", "ISO-03"),
        v("system-role", PolicyDefect.ROLE_REVOKE_ALL_TENANTS, "ISO-03"),
        v("system-role", PolicyDefect.ROLE_CACHED, "SRP-CT-02", "SRP-CT-03", "ISO-03"),
        v("system-role", PolicyDefect.ROLE_ON_OUTAGE, "SRP-CT-03"),
        v("system-role", PolicyDefect.ROLE_STALE_ON_OUTAGE, "SRP-CT-03"),
        errors("system-role", PolicyDefect.ROLE_ERROR_ON_OUTAGE, "SRP-CT-03"),
        v("cursor-key", PolicyDefect.KEY_CURRENT_STALE, "CKP-CT-01", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_EARLIER_DROPPED, "CKP-CT-01", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_IGNORES_TENANT, "CKP-CT-02", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_CURRENT_IGNORES_TENANT, "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_CURRENT_FOREIGN_WITHOUT_OWN, "ISO-01"),
        m("cursor-key", PolicyDefect.KEY_PROVISIONS_WHEN_MISSING, "Versuch 2", "ISO-01"),
        m("cursor-key", PolicyDefect.KEY_EXPOSES_MATERIAL_WHEN_MISSING, "nennt Schlüsselmaterial", "ISO-01"),
        m("cursor-key", PolicyDefect.KEY_ERROR_WHEN_MISSING, "statt einer gewöhnlichen Ausnahme", "ISO-01"),
        v("cursor-key", PolicyDefect.KEY_PUT_REPLACES_IN_ALL_TENANTS, "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_SHORT, "CKP-CT-01", "CKP-CT-02", "CKP-CT-03", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_STALE_ON_OUTAGE, "CKP-CT-03"),
        v("cursor-key", PolicyDefect.KEY_SUBSTITUTE_ON_OUTAGE, "CKP-CT-03"),
        errors("cursor-key", PolicyDefect.KEY_ERROR_ON_OUTAGE, "CKP-CT-03"),
        v(
            "policy", PolicyDefect.POLICY_ALLOW_BY_DEFAULT,
            "POL-CT-01", "POL-CT-03", "POL-CT-04", "POL-CT-07", "POL-CT-08", "POL-CT-09", "POL-CT-10", "POL-CT-11",
            "POL-CT-13", "POL-CT-15", "POL-CT-17", "POL-CT-18", "POL-CT-19", "POL-CT-26", "ISO-01", "ISO-03",
        ),
        v("policy", PolicyDefect.POLICY_FAIL_OPEN, "POL-CT-02", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_UNAVAILABLE_AS_DENY, "POL-CT-02", "POL-CT-18"),
        v(
            "policy", PolicyDefect.POLICY_DECISION_CACHED,
            "POL-CT-02", "POL-CT-03", "POL-CT-07", "POL-CT-11", "POL-CT-18", "POL-CT-19", "ISO-03",
        ),
        v("policy", PolicyDefect.POLICY_IGNORES_TENANT, "POL-CT-04", "POL-CT-11", "POL-CT-19", "ISO-03"),
        v("policy", PolicyDefect.POLICY_INACTIVE_ALLOWED, "POL-CT-05"),
        v("policy", PolicyDefect.POLICY_EXPLICIT_IGNORED, "POL-CT-07"),
        v("policy", PolicyDefect.POLICY_UNKNOWN_VALUE_ALLOWS, "POL-CT-08", "POL-CT-19", "ISO-01"),
        v("policy", PolicyDefect.POLICY_UNKNOWN_VALUE_NOT_PROHIBITING, "POL-CT-19"),
        v("policy", PolicyDefect.POLICY_PERMISSIONS_ALLOW, "POL-CT-09"),
        v("policy", PolicyDefect.POLICY_BATCH_REVERSED, "POL-CT-10", "ISO-01"),
        v("policy", PolicyDefect.POLICY_HIDE_AS_DENY, "POL-CT-10"),
        v("policy", PolicyDefect.POLICY_ATTRIBUTE_DEFAULT_DENY, "POL-CT-26"),
        v("policy", PolicyDefect.POLICY_EXPLICIT_FROM_OBJECT, "POL-CT-26"),
        v("policy", PolicyDefect.POLICY_DELETE_ALL_TENANTS, "POL-CT-11", "ISO-03"),
        v("policy", PolicyDefect.POLICY_DELETE_NOOP, "POL-CT-11"),
        v("policy", PolicyDefect.POLICY_DELETE_NOT_IDEMPOTENT, "POL-CT-11", "ISO-03"),
        v("policy", PolicyDefect.POLICY_INSTALLATION_FROM_TENANTS, "POL-CT-12"),
        v("policy", PolicyDefect.POLICY_REQUIRES_CALL_IGNORED, "POL-CT-13"),
        v("policy", PolicyDefect.POLICY_ALL_OF_IGNORES_OBJECT_PROHIBITION, "POL-CT-14"),
        v("policy", PolicyDefect.POLICY_ALL_OF_FROM_OBJECT, "POL-CT-15"),
        v("policy", PolicyDefect.POLICY_ANY_OF_NEEDS_TYPEWIDE, "POL-CT-15"),
        v("policy", PolicyDefect.POLICY_PROPOSED_IGNORED, "POL-CT-16", "POL-CT-19"),
        v("policy", PolicyDefect.POLICY_PROCESS_ANY, "POL-CT-17", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_PRINCIPAL_MATCHES_PROCESS, "POL-CT-17"),
        errors("policy", PolicyDefect.POLICY_UNAVAILABLE_AS_ERROR, "POL-CT-02", "POL-CT-18"),
        m("policy", PolicyDefect.POLICY_READ_FAILURE_AS_DENY, "Lesefehler ergibt weder", "POL-CT-02"),
        m("policy", PolicyDefect.POLICY_SWALLOWS_READ_TRANSACTION, "Lesen mit TransactionFailed", "POL-CT-02"),
        m("policy", PolicyDefect.POLICY_SWALLOWS_READ_SCOPE, "Lesen mit ScopeViolation", "POL-CT-02"),
        m("policy", PolicyDefect.POLICY_SWALLOWS_READ_ERROR, "Lesen mit Error", "POL-CT-02"),
        m("policy", PolicyDefect.POLICY_DENY_LEAKS_CODE, "unterscheidet DENY", "ISO-01"),
        m("policy", PolicyDefect.POLICY_DENY_LEAKS_MODEL, "unterscheidet DENY", "ISO-01"),
        m("policy", PolicyDefect.POLICY_DENY_MODEL_FROM_OTHER_TENANT, "Modellstand des Geltungsraums", "ISO-01"),
        v("policy", PolicyDefect.POLICY_TRANSACTION_FAILS_ON_OUTAGE, "POL-CT-02", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_BATCH_TOO_FEW_ON_OUTAGE, "POL-CT-02"),
        v("policy", PolicyDefect.POLICY_BATCH_TOO_MANY_ON_OUTAGE, "POL-CT-02"),
        v("policy", PolicyDefect.POLICY_VIEW_THROWS_ON_OUTAGE),
        v("policy", PolicyDefect.POLICY_THROWS_ON_OUTAGE),
        v("policy", PolicyDefect.POLICY_READS_OBJECT_ACROSS_TENANTS, "ISO-01"),
        v("policy", PolicyDefect.POLICY_UNKNOWN_IDENTITY_ALLOWED, "POL-CT-24"),
        v("policy", PolicyDefect.POLICY_IDENTITY_ACROSS_TENANTS, "POL-CT-24"),
        v("policy", PolicyDefect.POLICY_UNKNOWN_TARGET_ALLOWED, "POL-CT-25"),
        v("policy", PolicyDefect.POLICY_TARGET_ACROSS_TENANTS, "POL-CT-25"),
        v("policy", PolicyDefect.POLICY_REVOKE_ALL_TENANTS, "ISO-03"),
        v("policy", PolicyDefect.VIEW_FIND_IGNORES_TENANT, "POL-CT-24", "POL-CT-25", "ISO-01"),
        m(
            "effective-role-source", PolicyDefect.EFFECTIVE_IGNORES_TENANT,
            "assignmentId=contract-extra-assignment", "ISO-01", "ERS-CT-01",
        ),
        m(
            "effective-role-source", PolicyDefect.EFFECTIVE_PERMISSIONS_FROM_OTHER_TENANT,
            "permissions=[p-b]", "ISO-01", "ERS-CT-01",
        ),
        m(
            "effective-role-source", PolicyDefect.EFFECTIVE_FOREIGN_IDENTITY_REJECTED,
            "Identität gehört einem anderen Mandanten", "ISO-01",
        ),
        m(
            "effective-role-source", PolicyDefect.UNENDED_IGNORES_TENANT,
            "unended unter A liefert", "ISO-01", "ERS-CT-01",
        ),
        m("effective-role-source", PolicyDefect.EFFECTIVE_END_INCLUSIVE, "effective unter A am Ende", "ISO-01"),
        m("effective-role-source", PolicyDefect.UNENDED_SKIPS_APPROVED, "unended unter B", "ISO-01"),
        m(
            "planned-relation-source", PolicyDefect.PLANNED_RESERVATIONS_IGNORE_TENANT,
            "00000000000c", "ISO-01", "PRS-CT-01",
        ),
        m("planned-relation-source", PolicyDefect.PLANNED_REQUESTS_IGNORE_TENANT, "contract-other-access", "ISO-01"),
        m(
            "planned-relation-source", PolicyDefect.PLANNED_FOREIGN_IDENTITY_REJECTED,
            "Identität gehört einem anderen Mandanten", "ISO-01",
        ),
        m(
            "planned-relation-source", PolicyDefect.PLANNED_IGNORES_EXCLUSION,
            "planned ohne die gemeinsame Anfrage unter A", "ISO-01",
        ),
        m(
            "planned-relation-source", PolicyDefect.PLANNED_EXCLUDES_AFTER_UNION,
            "mit unabhängig vorgemerkt bleibendem Tripel", "ISO-01",
        ),
        m(
            "effective-role-source", PolicyDefect.EFFECTIVE_INCLUDES_ENDED,
            "effective unter A bei Beginn ohne beendete Zuweisungen", "ERS-CT-01",
        ),
        m(
            "effective-role-source", PolicyDefect.UNENDED_INCLUDES_ENDED,
            "unended unter A ohne beendete Zuweisungen", "ERS-CT-01",
        ),
        m(
            "effective-role-source", PolicyDefect.ENDED_STATE_FROM_OTHER_TENANT,
            "effective unter B mit der Kennung einer beendeten Zuweisung aus A", "ERS-CT-01",
        ),
        m("planned-relation-source", PolicyDefect.PLANNED_INCLUDES_EXISTING, "000000000016", "PRS-CT-01"),
        m("planned-relation-source", PolicyDefect.PLANNED_INCLUDES_ENDED, "000000000017", "PRS-CT-01"),
        m(
            "planned-relation-source", PolicyDefect.PLANNED_STATE_FROM_OTHER_TENANT,
            "planned unter A ohne bestehende und beendete Zugriffe", "PRS-CT-01",
        ),
        m("responsibility-source", PolicyDefect.OWNERS_IGNORE_TENANT, "ownersOf unter A liefert", "ISO-01"),
        m(
            "responsibility-source", PolicyDefect.OWNERS_COUNT_IGNORES_TENANT,
            "ownersOf unter A nennt die Zahl 3", "ISO-01",
        ),
        m(
            "responsibility-source", PolicyDefect.OWNERS_DORMANT_FROM_OTHER_TENANT,
            "ownersOf unter B liefert", "ISO-01",
        ),
        m(
            "responsibility-source", PolicyDefect.OWNERS_DORMANT_FROM_ANY_PRINCIPAL,
            "000000000001, dormant=true", "ISO-01",
        ),
        m(
            "responsibility-source", PolicyDefect.OWNERS_FOREIGN_ROLE_REJECTED,
            "Rolle gehört einem anderen Mandanten", "ISO-01",
        ),
        m("responsibility-source", PolicyDefect.ROLES_OF_IGNORE_TENANT, "rolesOf unter A liefert", "ISO-01"),
        m(
            "responsibility-source", PolicyDefect.ROLES_OF_COUNT_IGNORES_TENANT,
            "rolesOf unter A nennt die Zahl 2", "ISO-01",
        ),
        m(
            "rights-change-guard", PolicyDefect.GUARD_IGNORES_TENANT,
            "liefert Reject(code=OWN_ADVANTAGE_REJECTED, evaluations=", "ISO-01",
        ),
        m(
            "rights-change-guard", PolicyDefect.GUARD_CACHES_BY_CHANGE,
            "liefert Allow(evaluatedActorIndexes=[1], evaluations=", "ISO-01",
        ),
        m(
            "rights-change-guard", PolicyDefect.GUARD_ACCEPTS_OTHER_INSTANCE,
            "anderer Guard-Instanz: keine Ausnahme", "ISO-01",
        ),
        m(
            "rights-change-guard", PolicyDefect.GUARD_ACCEPTS_OTHER_TRANSACTION,
            "beendeten Transaktion: keine Ausnahme", "ISO-01",
        ),
        m("rights-change-guard", PolicyDefect.GUARD_IGNORES_UNKNOWN,
            "weicht ab: (a) liefert Allow", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_UNKNOWN_KEEPS_TO_ACTORS,
            "weicht ab: (b) liefert Allow", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_EMPTY_ACTORS_UNKNOWN,
            "weicht ab: (c) liefert Reject", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_ONLY_BY_DESPITE_UNKNOWN,
            "weicht ab: (e) liefert Allow", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_UNKNOWN_ALWAYS_REJECTS,
            "weicht ab: (g) liefert Reject", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_UNKNOWN_SEARCHES_FOREIGN,
            "weicht ab: (h) liefert Reject", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_UNKNOWN_SKIPS_PATHLESS,
            "weicht ab: (i) liefert Allow", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_UNKNOWN_ANYWHERE,
            "(j) check mit unknown in COMMAND ohne aktives Modell: keine Ausnahme", "RCG-CT-01"),
        m("rights-change-guard", PolicyDefect.GUARD_REUSES_HANDLE, "verbrauchtem Handle: keine Ausnahme", "ISO-01"),
        m(
            "rights-change-guard", PolicyDefect.GUARD_READS_BEFORE_INSTANCE_REJECTION,
            "anderer Guard-Instanz: Datenzugriff", "ISO-01",
        ),
        m(
            "rights-change-guard", PolicyDefect.GUARD_READS_BEFORE_TRANSACTION_REJECTION,
            "beendeten Transaktion: Datenzugriff", "ISO-01",
        ),
        m(
            "rights-change-guard", PolicyDefect.GUARD_READS_BEFORE_REUSE_REJECTION,
            "verbrauchtem Handle: Datenzugriff", "ISO-01",
        ),
        m("rights-change-guard", PolicyDefect.GUARD_HANDLE_DIAGNOSTIC_HAS_ID, "Ausnahme nennt eine Kennung", "ISO-01"),
        m(
            "rights-change-guard", PolicyDefect.GUARD_ACCEPTS_FOREIGN_REFERENCE,
            "erwartet Reject(code=POLICY_UNAVAILABLE, evaluations=[])", "ISO-01",
        ),
        m("rights-change-guard", PolicyDefect.GUARD_REPORTS_ALL_ACTORS, "evaluatedActorIndexes=[0, 1]", "ISO-01"),
        m(
            "rights-change-guard", PolicyDefect.GUARD_REPORTS_ACTORS_WITHOUT_MODEL,
            "erwartet Allow(evaluatedActorIndexes=[], evaluations=[])", "ISO-01",
        ),
        m(
            "policy-model-compiler", PolicyDefect.COMPILER_IGNORES_SCOPE,
            "mit Stand allein in B liefert ModelCheckReport", "ISO-01",
        ),
        m(
            "policy-model-compiler", PolicyDefect.COMPILER_IGNORES_DIGEST,
            "mit fremdem Digest liefert ModelCheckReport", "ISO-01",
        ),
        m(
            "policy-model-compiler", PolicyDefect.COMPILER_FOREIGN_STAND_REJECTED,
            "Stand gehört einem anderen Mandanten", "ISO-01",
        ),
        m("policy-model-compiler", PolicyDefect.COMPILER_RIGHTS_FROM_OTHER_TENANT, "relation-a, relation-b", "ISO-01"),
        m("policy-model-compiler", PolicyDefect.COMPILER_REQUIRES_RECEIPT, "NoSuchElementException", "ISO-01"),
        m(
            "policy-model-compiler", PolicyDefect.COMPILER_PERSISTS_CANDIDATE,
            "nach Kandidatenprüfung, vor der Entgegennahme", "ISO-01",
        ),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_STAND_FROM_OTHER_TENANT,
            "Integer(value=51)", "ISO-01", "CVP-CT-01",
        ),
        m("calculated-value-preview", PolicyDefect.PREVIEW_AFFECTED_ACROSS_TENANTS, "je einmal", "ISO-01", "CVP-CT-01"),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_PENDING_FROM_ANY_TENANT,
            "pending=true", "ISO-01", "CVP-CT-01",
        ),
        m("calculated-value-preview", PolicyDefect.PREVIEW_PENDING_USES_STORED, "Integer(value=777)", "ISO-01"),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_ACCEPTS_FOREIGN_REFERENCE,
            "fehlender Referenz liefert Values", "ISO-01",
        ),
        m("calculated-value-preview", PolicyDefect.PREVIEW_REUSES_DORMANT_VALUES, "preview unter B liefert", "ISO-01"),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_LIMIT_EXCLUSIVE,
            "preview genau an der Grenze liefert LimitExceeded", "ISO-01",
        ),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_WRITES_IN_OWN_TENANT,
            "Werte oder Versionen in contract-a", "CVP-CT-01",
        ),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_WRITES_IN_ALL_TENANTS,
            "Werte oder Versionen in contract-b", "CVP-CT-01",
        ),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_CHANGES_VERSION,
            "Werte oder Versionen in contract-a", "CVP-CT-01",
        ),
        m("calculated-value-preview", PolicyDefect.PREVIEW_CREATES_JOB, "Aufträge in contract-a", "CVP-CT-01"),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_REMOVES_JOBS_IN_OWN_TENANT,
            "Aufträge in contract-a", "CVP-CT-01",
        ),
        m("calculated-value-preview", PolicyDefect.PREVIEW_CREATES_EVENT, "Ereignisse in contract-a", "CVP-CT-01"),
        m("calculated-value-preview", PolicyDefect.PREVIEW_CREATES_AUDIT, "Audit in contract-a", "CVP-CT-01"),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_LIST_AS_MISSING,
            "vor bestätigtem Commit liefert MissingInput", "CVP-CT-01",
        ),
        m(
            "calculated-value-preview", PolicyDefect.PREVIEW_LIST_AS_SCALAR,
            "attributeId=scores), all=PreviewValues(before=Integer(value=7)", "CVP-CT-01",
        ),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            val report = PolicyMemoryContracts.all.getValue(it.portId)(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(it.erroring, report.errors.map { f -> f.fixtureId }.toSet(), "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
            it.marker?.let { marker ->
                assertTrue(report.failures.any { f -> f.detail.orEmpty().contains(marker) }, "ohne $marker: $detail")
            }
        }
    }

    /**
     * Verletzungen des Objektspeichers, die allein `valueEqualityForms` der Lesesicht zeigt: Jede färbt `PDS-CT-07` mit
     * der Meldung der Aussage rot, die sie bricht, und keinen anderen Fall des Ports.
     *
     * @spec SPEC-388 Nr. 7 f) `PDS-CT-07`
     * @spec SPEC-235 Nr. 7 e) Formen je Wert ergänzen, bei neuem Wert stehen lassen, mit Schlüssel und Objekt entfernen
     */
    @TestFactory
    fun `PDS-CT-07 wird bei einer Verletzung der Ablage je Wert rot`() = mapOf(
        Defect.VALUE_FORMS_EARLIER_REMOVED to "zu Version 1 von",
        Defect.VALUE_FORMS_FIRST_MUTATION_ONLY to "zu Version 1 von 00000000-0000-0000-0000-00000000038f",
        Defect.VALUE_FORMS_UNDER_OWN_FORM to "in derselben Transaktion",
        Defect.REMOVE_FORMS_SKIPS_VALUES to "nach dem Entfernen von K1",
        Defect.REMOVE_FORMS_BY_VALUE_FORM to "nach dem Entfernen von K1",
        Defect.DELETE_KEEPS_VALUE_FORMS to "nach dem Löschen stehen",
    ).map { (defect, marker) ->
        DynamicTest.dynamicTest("$defect") {
            val report = PolicyDataSourceContract.run("memory") {
                MemoryPolicySystem(null, objectDefect = defect).dataSource()
            }
            assertEquals(emptyList<String>(), report.errors.map { it.fixtureId }, "nicht beobachtbar")
            assertEquals(listOf("PDS-CT-07"), report.failures.map { it.fixtureId })
            val detail = report.failures.single().detail.orEmpty()
            assertTrue(marker in detail, "ohne $marker: $detail")
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `ISO-01 besteht ohne Modellsteuerung mit Teil-Vermerk`() {
        val report = PolicyContract.run("memory-without-model-placement") {
            val subject = MemoryPolicySystem(null).policy()
            val plain = object : PolicyDeterminations by subject.determinations {}
            PolicySubject(
                subject.policy, subject.secondInstance, plain, subject.unitOfWork, subject.dataSource, subject.seed,
            )
        }
        report.assertPassed()
        val isolation = report.cases.single { it.fixtureId == "ISO-01" }
        assertTrue(isolation.partial.orEmpty().contains("Herkunft des ausgewerteten Modellstands"))
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jeder Fall jedes Ports ist durch eine Verletzung gedeckt`() = PolicyMemoryContracts.all.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val all = PolicyMemoryContracts.all.getValue(port)(null).cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Fälle ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = PolicyDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }
}
