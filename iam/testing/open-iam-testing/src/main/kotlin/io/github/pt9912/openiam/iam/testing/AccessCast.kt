package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.ContractViolation
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.util.UUID

internal const val ISSUER = "contract-issuer"

internal val TENANT_A: String = ContractTenants.A.value
internal val TENANT_B: String = ContractTenants.B.value

internal fun uuid(number: Long): UUID = UUID(0L, number)

/** Die Ordnung der Kennungen: vorzeichenlose Folge der 16 Bytes, höchstwertiges Byte zuerst (SPEC-441 Nr. 4 e)). */
internal val UNSIGNED_ID_ORDER: Comparator<UUID> = Comparator { a, b ->
    java.lang.Long.compareUnsigned(a.mostSignificantBits, b.mostSignificantBits).takeIf { it != 0 }
        ?: java.lang.Long.compareUnsigned(a.leastSignificantBits, b.leastSignificantBits)
}

/** Eine handelnde Person des Falls: ein Principal im Mandanten A mit einer Identität einer Person. */
internal class Member(val name: String, val identityId: UUID, val person: String, val issuer: String = ISSUER) {
    val actor = Actor(issuer, name)

    /** Der Aufruf mit [permissions]; [identified] falsch lässt die Identität des Principals aus dem Kontext. */
    fun context(vararg permissions: String, tenant: String = TENANT_A, identified: Boolean = true) = SecurityContext(
        principalId = name,
        principalType = "USER",
        issuer = issuer,
        tenantId = tenant,
        identityId = identityId.takeIf { identified }?.toString(),
        permissions = permissions.toSet(),
        authenticatedAt = FIXED_NOW,
        correlationId = "corr-$name",
    )
}

/**
 * Die Beteiligten eines Falls: [proposer] und [approver] sind verschiedene Personen, [sameAsProposer] ein zweiter
 * Principal der Person von [proposer], [sameAsApprover] einer der Person von [approver], [third] eine dritte Person,
 * [other] eine vierte. [stranger] hat keine
 * zugeordnete Identität (SPEC-348 Nr. 6); [elsewhere] trägt die `principalId` von [proposer] bei einem anderen
 * `issuer` und ist ein anderer Principal.
 */
internal class Cast(val fixture: AccessFixture, aliasesShareIdentity: Boolean = false) {
    private var next = 0x100L

    fun member(name: String, person: String, kind: IdentityKind = IdentityKind.PERSON): Member {
        val member = Member(name, uuid(next++), person)
        fixture.identity(IdentitySeed(member.identityId, person, kind))
        fixture.link(member.actor, member.identityId)
        return member
    }

    private fun alias(name: String, person: Member, shared: Boolean) = if (shared) {
        Member(name, person.identityId, person.person).also { fixture.link(it.actor, person.identityId) }
    } else member(name, person.person)

    val proposer = member("proposer", "person-1")
    val approver = member("approver", "person-2")
    val third = member("third", "person-3")
    val other = member("other", "person-4")
    val sameAsProposer = alias("proposer-b", proposer, aliasesShareIdentity)
    val sameAsApprover = alias("approver-b", approver, aliasesShareIdentity)
    val stranger = Member("stranger", uuid(0x1FF), "person-5")
    val elsewhere = Member(proposer.name, uuid(0x1FE), "person-6", "other-$ISSUER")
}

/** Der Aufruf endet mit `BlfException`, gleich mit welchem Code ([what] nennt ihn); liefert die Ausnahme. */
internal fun expectRejected(what: String, call: () -> Any?): BlfException {
    val attempt = runCatching(call)
    val failure = attempt.exceptionOrNull()
        ?: throw ContractViolation("$what liefert ${attempt.getOrNull()}, erwartet eine Abweisung")
    oracle(failure is BlfException) { "$what endet mit $failure, erwartet eine Abweisung (BlfException)" }
    return failure as BlfException
}

/** Teil-Vermerk der Fälle, deren Abweisung die Spezifikation mit einem Code nennt, den `ErrorCode` nicht führt. */
internal const val CODE_NOT_LISTED =
    "ohne den Code der Abweisung, wo die Spezifikation einen nennt, den ErrorCode nicht führt"
