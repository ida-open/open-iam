package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.MacText
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetObjectState.ACTIVE
import org.junit.jupiter.api.Assertions.assertEquals
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID

/** Eine Schreibart am verwalteten Konto: der Auftrag und was danach im Ziel gelten soll. */
internal class ExemptionWrite(
    val name: String, val state: TargetObjectState?, val wanted: List<TargetGrant>?, val enabled: Boolean = true,
    val attribute: Boolean = false, val done: ExemptionWorld.() -> Boolean,
)

/** Ein frischer Aufbau je Lauf eines Falls. */
internal class ExemptionWorld(private val window: Duration? = null) : ProvisioningFixture() {
    val keys = FakeLookupKeys("k-1", "k-2")
    private val deleting = binding.copy(mapping = mapping.copy(allowDelete = true), visibilityWindow = window)
    private var guarded = processor(keys)
    private var exempted = 0L

    private fun processor(provider: LookupKeyProvider?) = OrderProcessor(uow, records, objects, relations,
        listOf(deleting), clock, audit, activeTenants(tenant), counters, random = NO_JITTER,
        standCauses = objects.standCauses, lookupKeys = provider)

    fun use(provider: LookupKeyProvider?) {
        guarded = processor(provider)
    }

    fun target() = target

    fun own() = target.users.getValue("u-1")

    fun current() = target.comparisonId(target.comparisonRule)

    fun only() = orders().single()

    fun run() = guarded.runProvisioning(tenant)

    fun pair(externalId: String?, stableId: String? = null) =
        pairOf(externalId, stableId, everManaged = externalId != null, desiredVersion = 1)

    fun proof(marker: String) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        Accounts(objects, relations, records, clock, objects.standCauses)
            .recordCreation(tx, tenant, "kc", identity, CreationProof(marker))
    }

    /** Der Auftrag; mit [sent] ist ein Aufruf mit offenem Ausgang gesendet, und das Sichtbarkeitsfenster läuft. */
    fun order(
        state: TargetObjectState?, wanted: List<TargetGrant>?, value: String = ADA, sent: Boolean = false,
    ) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        val desired = TargetObject(identity, "user", TypedValue.Text(value), state = state, assignments = wanted)
        val pending = pendingOrder(identity, desired)
        val order = if (!sent) pending else pending.copy(state = OrderState.RECONCILING, attempts = 1,
            outcomeUnknown = true, visibleUntil = clock.now().plus(checkNotNull(window)))
        records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
    }

    /** Das verwaltete Konto `u-1` mit der Rolle `viewer` und der Auftrag der Schreibart. */
    fun given(write: ExemptionWrite) {
        target.users["u-1"] = FakeTarget.User("u-1", ADA, write.enabled, mutableSetOf("viewer"))
        pair("u-1")
        if (write.attribute) target.extraDifferences =
            listOf(Difference(DifferenceKind.ATTRIBUTE, "phone", new = listOf(TypedValue.Text("1"))))
        order(write.state, write.wanted)
    }

    /** Der Satz der Anlage des Paars führt die gelieferte Kennung [externalId]. */
    fun delivered(externalId: String) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        records.insert(tx, tenant, ProvisioningRecords.CREATION_TABLE, Record(mapOf(
            "target_id" to TypedValue.Text("kc"), "object_id" to TypedValue.Text(identity.toString()),
            "marker" to null, "delivered_id" to TypedValue.Text(externalId), "created_at" to null)))
    }

    fun creation() {
        pair(null)
        order(ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer")))
    }

    /** Eine Ausnehmung des Kontos [account]; ohne [named] führt sie wie nach einem Restore keine `externalId`. */
    fun exempt(
        account: String, match: String?, comparison: String?, named: Boolean = true, keyId: String = "k-1",
        state: ExemptionState = ExemptionState.ACTIVE, targetId: String = "kc",
    ) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        fun mac(kind: String, value: String) = MacText.of(FakeLookupKeys.hmac(keyId,
            "[\"account-exemption\",\"t-1\",\"$targetId\",\"$kind\",\"$value\"]".toByteArray()))
        records.insert(tx, tenant, RecordAccountExemptions.TABLE, AccountExemption(
            UUID(0, ++exempted), targetId, account.takeIf { named }, keyId, mac("ID", account),
            match?.let { mac("MATCH", it) }, null, null, state, null,
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true), 1, comparison,
        ).record())
    }

    /** Das ausgenommene Konto `u-9` trägt denselben Abgleichswert wie das verwaltete, bei gleicher Vergleichsform. */
    fun sameValue() {
        target.users["u-9"] = FOREIGN
        exempt("u-9", match = ADA, comparison = current())
    }

    /** Fährt den Auftrag bis zu seinem Ende und prüft Zustand, Code und das Ereignis des Ergebnisses. */
    fun settled(state: OrderState, reason: String?, message: String = "") {
        repeat(ROUNDS) {
            if (only().state !in setOf(OrderState.VERIFIED, OrderState.QUARANTINED)) {
                clock.advance(Duration.ofSeconds(301))
                run()
            }
        }
        assertEquals(state to reason, only().state to only().lastReasonCode, message)
        val event = audit.of("PROVISIONING_RESULT").single()
        assertEquals(if (reason == null) "VERIFIED" else "PERMANENT_FAILURE", event.outcome, message)
        assertEquals(reason, event.reasonCode, message)
    }

    fun advance(duration: Duration) = clock.advance(duration)

    fun now(): Instant = clock.now()

    /** Das Anfügen einer Meldung `DRIFT_REPORTED` scheitert, solange [fails] gilt. */
    fun failDrift(fails: Boolean) {
        audit.failOn = { if (fails && it.action == "DRIFT_REPORTED") IllegalStateException("Anfügen") else null }
    }

    fun events() = audit.events.size

    fun drifts() = audit.of("DRIFT_REPORTED").map { it.drift }

    fun missing(accountRef: String?, found: Boolean, foundAccountRef: String? = null) = Drift("kc", "ACCOUNT_MISSING",
        identityId = identity.toString(), accountRef = accountRef, found = found, foundAccountRef = foundAccountRef)

    /** Der Suchwert der Kennung [account] unter dem aktiven Schlüssel. */
    fun ref(account: String): String = Base64.getUrlEncoder().withoutPadding().encodeToString(
        FakeLookupKeys.hmac("k-1", "[\"account-exemption\",\"t-1\",\"kc\",\"ID\",\"$account\"]".toByteArray()))

    fun accountState() = (account()?.properties?.get("state") as TypedValue.Text?)?.value

    fun noWrite() = assertEquals(emptyList<String>(), target.calls.filter { it != "read" })

    companion object {
        const val ADA = "ada@example.org"
        private const val ROUNDS = 12
        val FOREIGN get() = FakeTarget.User("u-9", ADA, true, mutableSetOf("viewer"))
    }
}
