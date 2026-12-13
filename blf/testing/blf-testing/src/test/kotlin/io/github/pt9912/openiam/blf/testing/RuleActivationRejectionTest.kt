package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.assertCode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Aktivierung über `RulePackageCatalog` auf den gebundenen Fakes ([KatalogWelt]) gegen einen vorbestehenden Bestand mit
 * aktivem Stand und Entwurf, deren Prozess die Befehlsdeklarationen nicht mehr tragen.
 */
class RuleActivationRejectionTest {
    private val welt = KatalogWelt()
    private val keys = Freigabe()
    private val commands = ProcessDeclarations(listOf(CommandDeclaration(
        "CREATE_OBJECT", listOf(FieldDeclaration("typeId", AttributeType.TEXT, true)),
    )))
    private val instanz = welt.Instanz(legacyKeys = keys.eintraege, declarations = commands, snapshots = SNAPSHOTS)
    private val scope = welt.tenant().also { instanz.allowlist.apply(it, keys.eintraege) }
    private val tenant = scope.tenantId

    /**
     * Die Aktivierung des gespeicherten Entwurfs ist `PROCESS_DEFINITION_INVALID`: Lifecycle, aktiver Stand und sein
     * Inhalt bleiben, die Kette führt genau diese Abweisung, kein Aktivierungsauftrag entsteht. Ein später empfangener
     * Stand, dessen Regeln mit dem aktiven Paket kollidieren, ist `RULE_PACKAGE_REJECTED` und ändert den aktiven Stand
     * nicht.
     *
     * @spec SPEC-457 Nr. 3
     */
    @Test
    fun `Aktivierung weist gespeicherten Entwurf ab und erhaelt den lesbaren Altstand`() {
        val (active, draft) = storeLegacyProcessStands(legacyCreationPlan("1"), legacyCreationPlan("2"))
        val audits = audits()
        assertCode(ErrorCode.PROCESS_DEFINITION_INVALID) { instanz.activate(scope, draft) }
        assertEquals(listOf("PUBLISHED", "DRAFT"), listOf(persistedStatus(active), persistedStatus(draft)))
        assertEquals(audits + 1, audits())
        assertEquals("PROCESS_DEFINITION_INVALID", lastRejection())
        assertEquals(listOf(active), read { instanz.catalog.activeStands(it, tenant) })
        assertEquals(active, read { instanz.catalog.standContent(it, tenant, active.packageId, active.version) }?.stand)
        assertEquals(emptyList<RecalculationJob>(), read { welt.jobs.list(it, tenant, null, null, null, 100) })
        assertTrue(read { welt.jobs.openActivations(it, tenant) }.isEmpty())

        val conflict = packageFile("1").decodeToString().replace(PACKAGE, "rules.conflict").encodeToByteArray()
        val candidate = instanz.submit(scope, conflict, keys.nachweis(tenant, conflict))
        assertCode(ErrorCode.RULE_PACKAGE_REJECTED) { instanz.activate(scope, candidate) }
        assertEquals(listOf(active), read { instanz.catalog.activeStands(it, tenant) })
    }

    private fun <T> read(work: (Transaction) -> T): T = welt.unit.execute(scope, work)

    private fun audits() = welt.events(scope).count { it.action == RulePackageCatalog.RULE_PACKAGE_CHANGE }

    private fun lastRejection(): String? = welt.events(scope)
        .lastOrNull { it.action == RulePackageCatalog.RULE_PACKAGE_CHANGE && it.outcome == "REJECTED" }?.reasonCode

    private fun persistedStatus(stand: RuleStand): String? = read { tx ->
        val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        val row = welt.welt.records.get(tx, tenant, RulePackageCatalog.LIFECYCLE, key, LockMode.NONE)
        (row?.fields?.get("status") as? TypedValue.Text)?.value
    }

    /** Vorbestehender Katalogbestand mit regulär signierten, kanonischen Belegen und vollständigem Lifecycle. */
    private fun storeLegacyProcessStands(active: ByteArray, draft: ByteArray): Pair<RuleStand, RuleStand> = read { tx ->
        val records = welt.welt.records
        val previous = storeLegacyReceipt(tx, active, 1, "PUBLISHED")
        val candidate = storeLegacyReceipt(tx, draft, 2, "DRAFT")
        records.insert(tx, tenant, RulePackageCatalog.SEQUENCE, Record(mapOf(
            "counter_id" to TypedValue.Text("rule_package"), "last_sequence" to TypedValue.Integer(candidate.sequence),
        )))
        records.insert(tx, tenant, RulePackageCatalog.STATE, Record(mapOf(
            "state_key" to TypedValue.Text("package:${previous.packageId}"),
            "package_id" to TypedValue.Text(previous.packageId),
            "active_version" to TypedValue.Text(previous.version), "active_digest" to TypedValue.Text(previous.digest),
            "active_sequence" to TypedValue.Integer(previous.sequence),
            "highest_sequence" to TypedValue.Integer(previous.sequence), "revision" to TypedValue.Integer(1),
        )))
        previous to candidate
    }

    private fun storeLegacyReceipt(tx: Transaction, file: ByteArray, sequence: Long, status: String): RuleStand {
        val content = PackageEnvelope.read(file)
        val stand = RuleStand(content.packageId, content.version, content.digest, sequence)
        val key = mapOf(
            "package_id" to TypedValue.Text(stand.packageId), "version" to TypedValue.Text(stand.version),
            "digest" to TypedValue.Text(stand.digest),
        )
        val records = welt.welt.records
        records.insert(tx, tenant, RulePackageCatalog.RECEIPT, Record(key + mapOf(
            "sequence" to TypedValue.Integer(sequence), "received_at" to TypedValue.Text(KatalogWelt.NOW.toString()),
            "content" to TypedValue.Text(content.canonical), "signatures" to TypedValue.Text(receivedSignatures(file)),
        )))
        records.insert(tx, tenant, RulePackageCatalog.LIFECYCLE, Record(key + ("status" to TypedValue.Text(status))))
        return stand
    }

    /** Beleg ohne Listenversion, wie ihn der Empfang vor der versionierten Allowlist schrieb. */
    private fun receivedSignatures(file: ByteArray): String {
        val approval = keys.nachweis(tenant, file)
        val signatures = listOf(checkNotNull(approval.author), checkNotNull(approval.approver))
            .zip(ApprovalRole.entries).map { (signature, role) ->
                val principal = checkNotNull(keys.eintraege.single { it.keyId == signature.keyId }.principal)
                mapOf(
                    "role" to role.name, "keyId" to signature.keyId,
                    "approvalPolicyVersion" to approval.approvalPolicyVersion,
                    "signedAt" to signature.signedAt, "signature" to signature.signature,
                    "issuer" to principal.issuer, "principalId" to principal.principalId,
                    "receivedAt" to KatalogWelt.NOW.toString(),
                )
            }
        return CanonicalJson.write(mapOf(
            "installationId" to KatalogWelt.INSTALLATION, "tenantId" to tenant.value, "signatures" to signatures,
        ))
    }

    private fun legacyCreationPlan(version: String): ByteArray = """
        {"formatVersion":"1","packageId":"$PACKAGE","version":"$version","schemaRefs":["$FIRST"],
         "rules":[
           {"ruleId":"label","typeId":"$FIRST","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"label","value":{"op":"literal","type":"TEXT","value":"legacy"}}},
           {"ruleId":"observe","typeId":"$FIRST","effect":{"kind":"DECIDE","decision":"SEEN","explanation":"observed"}}
         ],
         "processes":[{"id":"observe_change","trigger":{"eventType":"ObjectChanged.v2","typeId":"$FIRST"},
           "steps":[
             {"stepId":"observe","type":"EVALUATE_RULE","ruleId":"observe"},
             {"stepId":"route","type":"BRANCH","on":"observe","then":"create","otherwise":"END"},
             {"stepId":"create","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT",
              "fields":{"typeId":{"op":"literal","type":"TEXT","value":"$OTHER"}}}
           ]}]}
    """.trimIndent().encodeToByteArray()

    /** Paket mit berechnetem `label` für beide berechneten Typen und einer Entscheidung, ohne Prozess. */
    private fun packageFile(version: String): ByteArray {
        fun calculation(ruleId: String, type: String, value: String) = """
            {"ruleId":"$ruleId", "typeId":"$type", "effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
             "attributeId":"label", "value":{"op":"literal", "type":"TEXT", "value":"$value"}}}
        """.trimIndent()
        val decision = """
            {"ruleId":"observe", "typeId":"$FIRST", "when":{"op":"literal", "type":"BOOLEAN", "value":true},
             "effect":{"kind":"DECIDE", "decision":"SEEN", "explanation":"observed"}}
        """.trimIndent()
        val rules = listOf(calculation(FIRST, FIRST, "other"), calculation(SECOND, SECOND, "fixed"), decision)
        return """
            {"formatVersion":"1", "packageId":"$PACKAGE", "version":"$version", "schemaRefs":["$FIRST","$SECOND"],
             "rules":[${rules.joinToString()}], "processes":[]}
        """.trimIndent().encodeToByteArray()
    }

    private companion object {
        const val PACKAGE = "rules.activation"
        const val FIRST = "activation_first"
        const val SECOND = "activation_second"
        const val OTHER = "activation_other"

        private fun type(typeId: String, calculated: Boolean) = SchemaSnapshot(
            typeId,
            mapOf("label" to AttributeDeclaration("label", AttributeType.TEXT, required = false, calculated = calculated)),
        )

        val SNAPSHOTS = listOf(type(FIRST, true), type(SECOND, true), type(OTHER, false))
    }
}
