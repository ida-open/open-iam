package io.github.pt9912.openiam.blf.api

/** Ergebnis einer Übergabe: der entgegengenommene Stand mit seiner `sequence` (SPEC-041 g) (1)). */
data class SubmitResult(val stand: RuleStand)

/**
 * Driving Port der Regelpakete eines Mandanten (SPEC-041 g), Umsetzung `blf-catalog`). `submit` nimmt die Bytes der
 * Paketdatei (SPEC-463 Nr. 1); `activate` macht einen entgegengenommenen Stand zum aktiven. Eine Abweisung wirft
 * [BlfException].
 *
 * Grenze: ohne Freigabenachweis (`PackageApproval`, SPEC-463 Nr. 7) und ohne Pakete der Installation.
 */
interface RuleCatalogPort {
    fun submit(context: SecurityContext, packageFile: ByteArray): SubmitResult

    fun activate(context: SecurityContext, packageId: String, version: String, digest: String): RuleStand
}
