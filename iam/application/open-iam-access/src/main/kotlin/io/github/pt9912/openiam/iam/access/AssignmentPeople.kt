package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import java.util.UUID

/**
 * Personenvergleich der Zuweisungsschranke (SPEC-348 Nr. 5 und Nr. 7, SPEC-309 Nr. 3 h)). [lock] nimmt den Zähler der
 * Zuordnungen vor `assignmentRevision` (SPEC-386 Nr. 6); [belongs] läuft danach in derselben Transaktion.
 */
interface AssignmentPeople {
    fun lock(tx: Transaction, tenantId: TenantId)

    /** Wahr, wenn [identityId] heute zur Person von [actor] gehört oder [actor] beim Auslösen ihre Person trug. */
    fun belongs(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID): Boolean

    companion object {
        /**
         * Mit der Principal-Zuordnung des Identity-Profils: [lock] sperrt die Zuordnungen, [belongs] ist
         * [PrincipalIdentity.belongsTo] ohne Person der Identität beim Auslösen.
         */
        fun linked(principals: PrincipalIdentity, lock: (Transaction, TenantId) -> Unit): AssignmentPeople =
            object : AssignmentPeople {
                override fun lock(tx: Transaction, tenantId: TenantId) = lock(tx, tenantId)

                override fun belongs(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID) =
                    principals.belongsTo(tx, tenantId, actor, identityId, null)
            }

        /**
         * Ohne Principal-Zuordnung: Die Person des Urhebers ist die im Eintrag festgehaltene `personId` und die
         * Person seiner `identityId` nach [directory]; [lock] sperrt nichts.
         */
        fun recorded(directory: IdentityDirectory): AssignmentPeople = object : AssignmentPeople {
            override fun lock(tx: Transaction, tenantId: TenantId) = Unit

            override fun belongs(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID): Boolean {
                val people = listOfNotNull(actor.personId?.toString()) +
                    actor.identityId?.let { directory.personIds(tx, tenantId, it) }.orEmpty()
                return people.any { it in directory.personIds(tx, tenantId, identityId) }
            }
        }
    }
}
