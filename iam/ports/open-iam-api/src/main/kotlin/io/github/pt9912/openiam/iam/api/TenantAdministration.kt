package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.PermittedTenants
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantState
import java.time.Instant

/** Die Übergänge, die der Port als Befehl führt (SPEC-301 Nr. 2); `DELETE_DUE` führt allein die Zeitsteuerung. */
object TenantTransitions {
    const val CREATE = "CREATE"
    const val SUSPEND = "SUSPEND"
    const val RESUME = "RESUME"
    const val REQUEST_DELETION = "REQUEST_DELETION"
    const val CANCEL_DELETION = "CANCEL_DELETION"
}

/** Der Mandantensatz, den `tenant.manage` lesen darf (SPEC-301 Nr. 3 c)); `locks` gehört nicht dazu. */
data class TenantView(
    val tenantId: String,
    val state: TenantState,
    val since: Instant,
    val deletionDueAt: Instant?,
    val erasureStartedAt: Instant?,
    val version: Long,
)

/**
 * Driving Port der Mandantenverwaltung (SPEC-301; Umsetzung `open-iam-identity`). Er nimmt einen Kontext ohne
 * `tenantId` (Verwaltungskontext), allein [suspendOwn] verlangt einen mit `tenantId` (SPEC-301 Nr. 3 a) und d)).
 * `tenantId` und `transition` sind Zeichenketten: Ein ungültiger oder nicht genannter Wert ist `TENANT_ID_INVALID` bzw.
 * `TENANT_TRANSITION_INVALID` und wird von der Umsetzung abgewiesen, nicht vom Typ. Eine Abweisung wirft
 * `BlfException`.
 *
 * Grenze: SPEC-301 nennt `list` und `suspendOwn` beim Namen, nicht die Operationen [transition] und [get] und keine
 * Ergebnistypen außer dem Mandantensatz; beide Operationen und [TenantView] als Ergebnis sind Bau-Setzung.
 */
interface TenantAdministrationPort {
    /** Führt einen Befehl aus [TenantTransitions] an [tenantId] aus (SPEC-301 Nr. 2). */
    fun transition(context: SecurityContext, tenantId: String, transition: String): TenantView

    /** Sperrt den Mandanten des Kontexts (`SUSPEND`, `tenant.suspend-own`; SPEC-301 Nr. 3 d)). */
    fun suspendOwn(context: SecurityContext): TenantView

    fun get(context: SecurityContext, tenantId: String): TenantView

    /** Nennt allein die Mandantensätze in [permitted]; Seite und `nextCursor` zählen nur diese (SPEC-301 Nr. 3 c)). */
    fun list(
        context: SecurityContext,
        permitted: PermittedTenants,
        cursor: String?,
        limit: Int?,
    ): IamPage<TenantView>
}
