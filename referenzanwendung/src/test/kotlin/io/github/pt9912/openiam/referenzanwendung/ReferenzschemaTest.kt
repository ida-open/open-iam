package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.NoSuchFileException
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

class ReferenzschemaTest {
    @TempDir
    lateinit var directory: Path

    /** @spec SPEC-256 Nr. 1 Die Legacy-Ableitung bindet die vorgesehenen Modulressourcen im neutralen Schema. */
    @Test
    fun `Die Legacy-Ergänzung enthält genau die vorgesehenen Module und Tabellen`() {
        val modules = setOf("blf-catalog", "blf-engine", "blf-process", "blf-security", "open-iam-access", "open-iam-identity",
            "open-iam-provisioning")
        val adapterTables = setOf("blf_installation_module_origin", "blf_installation_replay_catalog", "blf_command",
            "blf_policy_revision",
            "blf_recalculation_job", "blf_recalculation_stand", "blf_package_counter", "blf_stand_cause", "blf_stand_cause_setup",
            "blf_installation_stand_cause_upgrade")
        val catalog = setOf("blf_allowlist", "blf_installation_allowlist", "blf_rule_package_lifecycle", "blf_rule_package_receipt",
            "blf_rule_package_sequence", "blf_rule_package_state")
        val process = setOf("blf_process_instance", "blf_process_correlation", "blf_expected_event",
            "blf_process_effective", "blf_process_abort")
        val security = setOf("blf_installation_binding_claim", "blf_operator_binding", "blf_operator_binding_state",
            "blf_installation_issuer_rejection",
            "blf_pseudonym_key", "blf_pseudonym_seal_state", "blf_pseudonymization_run", "blf_reidentification_grant")
        val access = setOf("iam_role_assignment", "iam_access_grant", "iam_access_target")
        val identity = setOf("iam_identity_lifecycle", "iam_assignment_revision", "iam_org_revision", "iam_principal_link",
            "iam_principal_state", "iam_dormant_link", "iam_tenant_time_zone", "iam_source", "iam_source_configuration",
            "iam_source_link", "iam_source_revision", "iam_closed_mark", "iam_mark_pending",
            "iam_source_block", "iam_source_holdback")
        val provisioning = setOf("iam_account_creation", "iam_account_exemption", "iam_provisioning_order", "iam_target_pair")
        val parser = Load(LoadSettings.builder().setSchema(CoreSchema()).build())

        val schema = parser.loadFromString(Referenzschema.legacy().toByteArray().decodeToString()) as Map<*, *>

        assertEquals(modules.size, Referenzschema.module.size)
        assertEquals(modules, Referenzschema.module.toSet())
        assertEquals("open-iam", schema["name"])
        assertEquals("1.1", schema["schema_format"])
        assertEquals(adapterTables + setOf("blf_installation_module", "blf_installation_module_lock",
            "blf_installation_archive_state") + catalog + process + security + access + identity + provisioning,
            (schema["tables"] as Map<*, *>).keys)
    }

    /** Der Installer für den Berechnungsstand benötigt die erzeugte DDL vor dem Verbindungsbezug. */
    @Test
    fun `Fehlende DDL für den Berechnungsstand lässt den Verbindungslieferanten unberührt`() {
        val missing = directory.resolve("berechnungsstand.sql")

        val failure = assertThrows<NoSuchFileException> {
            Referenzschema.installRecalculationStands(missing) { throw AssertionError("Verbindung ohne DDL angefordert") }
        }

        assertEquals(missing.toString(), failure.file)
    }
}
