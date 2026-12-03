package io.github.pt9912.openiam.iam.types.provisioning

import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation

/** Zuletzt durch Lesen verifizierter Zustand eines Kontos (SPEC-253 Nr. 10 b)). */
enum class AccountState { ACTIVE, DISABLED }

/**
 * Verwaltetes Konto einer Identität in einem Ziel (SPEC-253 Nr. 10 b)); erweiterbar, verwaltet. `activationPending` und
 * `stableId` sind nullbar, `account_of` führt zur Identität des Kontos.
 */
@ObjectType(id = "account")
@Extensible
@Managed
@Relation(id = "account_of", target = "identity", min = 1, max = 1, managed = true)
data class Account(
    val targetId: String,
    val externalId: String,
    val state: AccountState,
    val activationPending: Boolean?,
    val serviceAccount: Boolean,
    val stableId: String?,
)
