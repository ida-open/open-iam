package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RejectedStand

/**
 * Prüfung eines gespeicherten Regelpakets beim Laden (SPEC-041 d)). Zuerst der Umschlag: [PackageEnvelope.read] und der
 * Abgleich von `digest`, `packageId` und `version` mit [stand] und des gespeicherten Texts mit der kanonischen Form
 * (SPEC-463 Nr. 3 und 4). Danach der Inhalt mit [RulePackageReader]. Ein Verstoß im Umschlag ist
 * [RejectedRulePackageLoad] mit dem Stand und `RULE_PACKAGE_INTEGRITY_FAILED` (e), i)), ebenso jede Abweisung des
 * Inhalts, wenn er irgendwo eine nicht zugelassene Operation nennt ([RulePackageReader.containsForeignOperation]),
 * gleich welcher Verstoß zuerst gemeldet ist. Jede andere Abweisung des Inhalts ist `RULE_SNAPSHOT_UNAVAILABLE` ohne
 * Stand (SPEC-463 Nr. 5).
 */
object PackageLoad {
    fun read(stored: String, stand: RejectedStand, declarations: ProcessDeclarations?): ReadPackage {
        val envelope = try {
            PackageEnvelope.read(stored.toByteArray(Charsets.UTF_8))
        } catch (_: PackageFormatException) {
            throw rejected(stand)
        }
        if (envelope.digest != stand.digest || envelope.packageId != stand.packageId ||
            envelope.version != stand.version || stored != envelope.canonical
        ) throw rejected(stand)
        return try {
            RulePackageReader.read(envelope, declarations)
        } catch (failure: PackageFormatException) {
            if (failure.operation || RulePackageReader.containsForeignOperation(envelope.root)) throw rejected(stand)
            throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${stand.packageId}: ${failure.message}")
        }
    }

    private fun rejected(stand: RejectedStand) = RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
}
