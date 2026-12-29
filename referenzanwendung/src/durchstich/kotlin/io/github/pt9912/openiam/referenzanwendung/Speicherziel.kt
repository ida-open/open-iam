package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.WriteDecision
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Ziel im Speicher mit Eigentumsnachweis und Zuordnungen. Die Haken laufen im Aufruf: [onRead] und [onApply] zu Beginn,
 * [afterCreate] nach der wirksamen Anlage und vor ihrer Antwort. Grenze: `state` und Umbenennungen führt es nicht; ein
 * über seine Kennung gefundener Benutzer behält seinen Namen.
 */
internal class Speicherziel : ProvisioningTarget {
    class User(val id: String, val username: String, val marker: String?) {
        val grants: MutableSet<TargetGrant> = ConcurrentHashMap.newKeySet()
    }

    override var targetType = "keycloak"
    var withMarker = true

    /** Falls gesetzt, erhält jeder Entzug seine eigene Freigabe und meldet anschließend die Wirkung. */
    @Volatile
    var afterRevocation: (() -> Unit)? = null
    val users = ConcurrentHashMap<String, User>()
    private val called = AtomicInteger()
    private val written = AtomicInteger()
    private val halted = AtomicInteger()

    val stops get() = halted.get()

    private fun stopped(session: ApplySession): Boolean {
        if (session.beforeWrite() == WriteDecision.PROCEED) return false
        halted.incrementAndGet()
        return true
    }

    /** Zahl der Aufrufe von `readState` und `apply`. */
    val calls get() = called.get()

    /** Zahl der wirksamen schreibenden Aufrufe. */
    val writes get() = written.get()

    @Volatile
    var onRead: () -> Unit = {}

    @Volatile
    var onApply: () -> Unit = {}

    @Volatile
    var afterCreate: () -> Unit = {}

    override fun matchKey(target: TargetRef, objectMapping: ObjectMapping, matchValue: TypedValue?): MatchKeyResult =
        MatchKeyResult.Known(Sha256.hex("speicherziel"), matchValue)

    override fun readState(target: TargetRef, obj: TargetObject): TargetState {
        called.incrementAndGet()
        onRead()
        val byId = obj.externalId?.let(users::get)
        val user = byId ?: named(obj) ?: return TargetState(emptyList())
        val wanted = obj.assignments ?: user.grants.toList()
        val differences = (user.grants - wanted.toSet()).map { Difference(DifferenceKind.REVOKE, it.name, it) } +
            (wanted - user.grants).map { Difference(DifferenceKind.ASSIGN, it.name, it) }
        return TargetState(listOf(ObservedObject(
            user.id, TypedValue.Text(user.username), if (byId != null) FoundBy.EXTERNAL_ID else FoundBy.MATCH_VALUE,
            TargetObjectState.ACTIVE, user.grants.toList(), differences, user.marker,
        )))
    }

    override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
        called.incrementAndGet()
        onApply()
        val obj = command.obj
        val user = obj.externalId?.let(users::get) ?: create(obj, session) ?: return STOPPED
        val wanted = obj.assignments ?: user.grants.toList()
        val revoked = afterRevocation
        if (revoked != null) {
            for (grant in user.grants - wanted.toSet()) {
                if (stopped(session)) return STOPPED
                check(user.grants.remove(grant))
                written.incrementAndGet()
                revoked()
            }
        }
        for (change in listOf({ user.grants.retainAll(wanted.toSet()) }, { user.grants.addAll(wanted) })) {
            if (wanted.toSet() == user.grants) break
            if (stopped(session)) return STOPPED
            if (change()) written.incrementAndGet()
        }
        return ProvisioningResult(ProvisioningResult.Outcome.ACCEPTED, user.id)
    }

    private fun create(obj: TargetObject, session: ApplySession): User? {
        val marker = if (withMarker) obj.creation.firstOrNull()?.marker ?: UUID.randomUUID().toString() else null
        if (marker != null && obj.creation.isEmpty()) session.recordCreation(CreationProof(marker))
        if (stopped(session)) return null
        check(named(obj) == null) { "Der Name ist im Ziel vergeben" }
        val user = User(UUID.randomUUID().toString(), checkNotNull(name(obj)), marker)
        users[user.id] = user
        written.incrementAndGet()
        afterCreate()
        session.recordDelivered(user.id)
        return user
    }

    private fun named(obj: TargetObject) = name(obj)?.let { name -> users.values.singleOrNull { it.username == name } }

    private fun name(obj: TargetObject) = (obj.matchValue as? TypedValue.Text)?.value

    private companion object {
        val STOPPED = ProvisioningResult(ProvisioningResult.Outcome.STOPPED)
    }
}
