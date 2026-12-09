package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.ReadPackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Sha256

/** Prüft den Inhalt einer Katalogquittung und liest reguläre Regelpakete. */
internal class PackageContentReader(
    private val approvals: PackageApprovals,
    private val declarations: ProcessDeclarations?,
) {
    /** Kanonische Form eines gespeicherten Stands nach der Prüfung beim Laden (SPEC-041 d), SPEC-185 Anm. 2). */
    fun canonical(
        tx: Transaction, tenantId: TenantId, stand: RuleStand, receipt: Record, requireApprover: Boolean = true,
    ): String {
        val content = text(receipt, "content")
        if ("sha256:" + Sha256.hex(content) != stand.digest) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Digest passt nicht")
        }
        approvals.checkLoad(tx, tenantId, stand, ReceivedApproval.parse(text(receipt, "signatures")), requireApprover)
        return content
    }

    fun regular(
        tx: Transaction, tenantId: TenantId, stand: RuleStand, receipt: Record, activating: Boolean = false,
    ): ReadPackage {
        val read = try {
            RulePackageReader.read(canonical(tx, tenantId, stand, receipt).toByteArray(Charsets.UTF_8), declarations)
        } catch (failure: PackageFormatException) {
            val code = if (activating && failure.processDefinition) ErrorCode.PROCESS_DEFINITION_INVALID
                else ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
            throw BlfException(code, "${stand.packageId}: ${failure.message}")
        }
        if (read.digest != stand.digest || read.content.packageId != stand.packageId ||
            read.content.version != stand.version
        ) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, stand.packageId)
        }
        if (activating && declarations == null && read.content.processes.isNotEmpty()) {
            throw BlfException(ErrorCode.PROCESS_DEFINITION_INVALID, "$.processes: Prozesskern ist nicht eingebunden")
        }
        return read
    }

    private fun text(record: Record, column: String): String = (record.fields[column] as TypedValue.Text).value
}
