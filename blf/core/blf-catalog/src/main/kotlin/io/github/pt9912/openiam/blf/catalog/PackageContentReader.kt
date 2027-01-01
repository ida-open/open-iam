package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.ProcessStateFacts
import io.github.pt9912.openiam.blf.model.ReadPackage
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.model.requireDepth

/** Prüft den Inhalt einer Katalogquittung und liest reguläre Regelpakete. */
internal class PackageContentReader(
    private val approvals: PackageApprovals,
    private val maxDepth: Int = RulePackageReader.MAX_EXPRESSION_DEPTH,
    private val declarations: () -> ProcessDeclarations?,
) {
    /** Kanonische Form eines gespeicherten Stands nach der Prüfung beim Laden (SPEC-041 d), SPEC-185 Anm. 2). */
    fun canonical(
        tx: Transaction, tenantId: TenantId, stand: RuleStand, receipt: Record, requireApprover: Boolean = true,
    ): String {
        val content = text(receipt, "content")
        if ("sha256:" + Sha256.hex(content) != stand.digest) {
            throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Digest passt nicht")
        }
        approvals.checkLoad(tx, tenantId, stand, ReceivedApproval.parse(text(receipt, "signatures")), requireApprover)
        return content
    }

    /**
     * Reguläres Regelpaket eines gespeicherten Stands. Beim Laden prüft [PackageLoad] Umschlag, Form und Operationen
     * (SPEC-041 d)); jede andere Abweisung des Inhalts ist `RULE_SNAPSHOT_UNAVAILABLE`. Mit [activating] gilt die
     * Prüfung vor der Aktivierung: jede Abweisung ist `RULE_PACKAGE_INTEGRITY_FAILED`, in einer Prozessdefinition
     * `PROCESS_DEFINITION_INVALID`.
     */
    fun regular(
        tx: Transaction, tenantId: TenantId, stand: RuleStand, receipt: Record, activating: Boolean = false,
        declared: ProcessDeclarations? = declarations(),
    ): ReadPackage {
        val stored = canonical(tx, tenantId, stand, receipt)

        if (!activating) return loaded(stored, stand, declared)
        val read = try {
            RulePackageReader.read(stored.toByteArray(Charsets.UTF_8), declared).also {
                it.content.requireDepth(maxDepth)
            }
        } catch (failure: PackageFormatException) {
            val code = if (failure.processDefinition) ErrorCode.PROCESS_DEFINITION_INVALID
                else ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
            throw BlfException(code, "${stand.packageId}: ${failure.message}")
        }
        if (read.digest != stand.digest || read.content.packageId != stand.packageId ||
            read.content.version != stand.version
        ) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, stand.packageId)
        }
        when (val participation = ProcessStateFacts.participation(read.content.processes.map { it.id },
            read.content.processAborts, declared)) {
            is ProcessStateFacts.Publishable -> Unit
            is ProcessStateFacts.PublicationProblem -> throw BlfException(
                ErrorCode.PROCESS_DEFINITION_INVALID, "${participation.path()}: Aktivierungsteilnehmer fehlt",
            )
        }
        return read
    }

    /** Historische Definitionen werden strukturell aus der geprüften Katalogquittung gelesen (SPEC-005 Nr. 4). */
    fun historical(tx: Transaction, tenantId: TenantId, stand: RuleStand, receipt: Record): ReadPackage =
        loaded(canonical(tx, tenantId, stand, receipt), stand, declarations = null)

    private fun loaded(stored: String, stand: RuleStand, declarations: ProcessDeclarations?): ReadPackage = try {
        PackageLoad.read(stored, RejectedStand(stand.packageId, stand.version, stand.digest), declarations)
    } catch (failure: RejectedRulePackageLoad) {
        throw LoadCheckFailed(failure.code, "${stand.packageId}: Prüfung beim Laden")
    } catch (failure: BlfException) {
        throw ContentNotLoadable(failure.code, failure.message ?: failure.code.name)
    }

    private fun text(record: Record, column: String): String = (record.fields[column] as TypedValue.Text).value
}

/**
 * Abweisung durch die Prüfung beim Laden selbst (SPEC-041 d)): Digest, Bindung, Unterschriften, lesbarer Nachweis,
 * vorhandener Inhalt und [PackageLoad]. Allein sie trägt in `RulePackageCatalog.checkedLoad`, `activeModel` und
 * `modelCandidate` den Stand; eine Ausnahme eines anderen Vertrags im selben Block erreicht den Aufrufer ohne ihn.
 */
internal class LoadCheckFailed(code: ErrorCode, message: String) : BlfException(code, message)

/**
 * Abweisung des Inhalts durch [PackageLoad] nach bestandener Prüfung beim Laden: Der Stand ist nicht ladbar
 * (SPEC-041 d), SPEC-463 Nr. 5). Allein [PackageContentReader] wirft sie, und `PackageApprovals` nimmt einer
 * Ausnahme der Schlüsselquelle diese Art.
 */
internal class ContentNotLoadable(code: ErrorCode, message: String) : BlfException(code, message)
