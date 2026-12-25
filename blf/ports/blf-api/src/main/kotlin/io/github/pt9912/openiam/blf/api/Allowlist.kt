package io.github.pt9912.openiam.blf.api

/**
 * Stand der Allowlist nach einer Übergabe (SPEC-336 Nr. 1): [version] ist die des übernommenen Stands, [changed] ist
 * wahr, wenn die Übergabe ihn geändert hat.
 */
data class AllowlistState(val version: Long, val changed: Boolean)

/**
 * Driving Port der Allowlist der Freigeber-Schlüssel (SPEC-336; Umsetzung `blf-catalog`): ohne Sicherheitskontext
 * (SPEC-300 Nr. 3 f)). [apply] übergibt die vollständige Liste des Mandanten bzw. der Installation; wer übergeben darf,
 * prüft das Framework nicht, auch nicht, ob [changedBy] zutrifft; eine Angabe, die keinen handelnden Principal nennt,
 * gilt als nicht mitgegeben (SPEC-336 Nr. 1). Eine Abweisung wirft [BlfException].
 */
interface AllowlistPort {
    fun apply(scope: TransactionScope, entries: List<AllowlistEntry>, changedBy: Actor? = null): AllowlistState
}
