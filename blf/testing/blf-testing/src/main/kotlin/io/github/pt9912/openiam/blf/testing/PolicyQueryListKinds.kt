package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.QueryObject
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.IDENTITY_TYPE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.QUERY
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE
import java.util.UUID

/** Eine Seite von `objects` oder `identities` in der gemeinsamen Form (SPEC-387 Nr. 1). */
internal class Page(
    val items: List<String>,
    val nextCursor: String?,
    val restricted: Boolean,
    val complete: Boolean,
    val unconsidered: List<String>,
    val model: PackageRef?,
)

/**
 * Parameter eines Aufrufs der Listen; `self` fragt über den Aufrufer selbst, `own` über seine Identität (beides nur
 * `objects`).
 */
internal class ListCall(
    val self: Boolean = false,
    val own: Boolean = false,
    val action: String = PolicyQueryKind.LISTED,
    val cursor: String? = null,
    val limit: Int? = null,
    val attributeId: String? = null,
    val relationTypeId: String? = null,
    val targetId: UUID? = null,
)

/**
 * Die beiden Listen mit dem Aufbau, den sie gemeinsam haben: Kandidaten `n` (Kennungen ab [BASE], aufsteigend nach
 * `n`), Regeln über Teilmengen der Kandidaten und der Aufruf. Bei `objects` sind die Kandidaten Objekte des Typs
 * [TYPE] und gefragt wird über die Identität [SUBJECT]; bei `identities` sind sie Identitäten und gefragt wird nach
 * der Aktion am Objekt [TARGET].
 */
internal abstract class PolicyQueryKind(val setup: PolicyQuerySetup) {
    abstract fun candidate(number: Long)

    /** Regel der Entscheidung über die Kandidaten [subset] (`null`: alle) für [LISTED]. */
    abstract fun decide(ruleId: String, effect: RuleEffect, subset: Set<Long>? = null): RuleSeed

    /** Erlaubnis `object.read` für die Kandidaten [subset] (`null`: alle). */
    abstract fun readable(subset: Set<Long>? = null, ruleId: String = "r-read"): RuleSeed

    /** Erlaubnis `policy.query`, die die Abfrage über andere erlaubt (SPEC-387 Nr. 4). */
    abstract fun query(): RuleSeed

    abstract fun list(call: ListCall = ListCall()): Page

    fun idOf(number: Long): String = identityOf(BASE + number)

    fun candidates(numbers: Iterable<Long>) = numbers.forEach(::candidate)

    /** Aktiviert ein Modell mit der Erlaubnis zur Abfrage und [rules] (ohne die Erlaubnis `policy.model.simulate`). */
    fun activate(vararg rules: RuleSeed, packageId: String = "active") =
        setup.activate(*rules, query(), granted = false, packageId = packageId)

    companion object {
        const val BASE = 100L
        const val LISTED = "object.update"
        const val READ = "object.read"
        const val SUBJECT = 2L
        const val TARGET = 1L
    }
}

/** `objects` über eine abwesende Identität bzw. über den Aufrufer selbst. */
internal class ObjectsKind(setup: PolicyQuerySetup) : PolicyQueryKind(setup) {
    var subject = SUBJECT
    private var caller = setup.caller
    private var callerIdentity: String? = null

    /** Der Aufrufer ist von nun an die Identität [number], die der Mandant führt. */
    fun callerIs(number: Long) {
        setup.fixture.addIdentity(setup.tenantId, identityOf(number))
        callerIdentity = identityOf(number)
        caller = setup.fixture.principalFor(setup.tenantId, identityOf(number))
    }

    init {
        setup.fixture.addIdentity(setup.tenantId, identityOf(SUBJECT))
    }

    private fun ids(subset: Set<Long>?) = subset?.map { contractId(BASE + it) }?.toSet()

    override fun candidate(number: Long) = setup.fixture.addObject(setup.tenantId, TYPE, contractId(BASE + number))

    override fun decide(ruleId: String, effect: RuleEffect, subset: Set<Long>?) =
        RuleSeed(ruleId, effect, LISTED, TYPE, objects = ids(subset))

    override fun readable(subset: Set<Long>?, ruleId: String) =
        RuleSeed(ruleId, RuleEffect.ALLOWANCE, READ, TYPE, objects = ids(subset))

    override fun query() = setup.queryGrant(SUBJECT, SUBJECT + 1)

    override fun list(call: ListCall): Page {
        val who = when {
            call.self -> QuerySubject.Self
            call.own -> QuerySubject.Identity(callerIdentity.orEmpty())
            else -> QuerySubject.Identity(identityOf(subject))
        }
        val result = setup.port.objects(
            caller, who, call.action, TYPE, call.attributeId, call.relationTypeId, call.targetId, call.cursor,
            call.limit,
        )
        return with(result) {
            Page(items.map(UUID::toString), nextCursor, restrictedToReadable, complete, unconsidered, model)
        }
    }
}

/**
 * `identities` zur Aktion am Objekt [PolicyQueryKind.TARGET]; der Aufrufer hat keine Identität, bis [callerIs] ihm die
 * eines Kandidaten gibt.
 */
internal class IdentitiesKind(setup: PolicyQuerySetup) : PolicyQueryKind(setup) {
    private var caller = setup.caller
    init {
        setup.fixture.addObject(setup.tenantId, TYPE, contractId(TARGET))
    }

    private fun ids(subset: Set<Long>?) = subset?.map { idOf(it) }?.toSet()

    override fun candidate(number: Long) = setup.fixture.addIdentity(setup.tenantId, idOf(number))

    /** Der Aufrufer ist von nun an die Identität des Kandidaten [number]. */
    fun callerIs(number: Long) {
        caller = setup.fixture.principalFor(setup.tenantId, idOf(number))
    }

    fun inactiveCandidate(number: Long) = setup.fixture.addIdentity(setup.tenantId, idOf(number), active = false)

    override fun decide(ruleId: String, effect: RuleEffect, subset: Set<Long>?) =
        RuleSeed(ruleId, effect, LISTED, TYPE, identities = ids(subset))

    override fun readable(subset: Set<Long>?, ruleId: String) = RuleSeed(
        ruleId, RuleEffect.ALLOWANCE, READ, IDENTITY_TYPE, objects = subset?.map { contractId(BASE + it) }?.toSet(),
    )

    override fun query() = RuleSeed("r-query", RuleEffect.ALLOWANCE, QUERY, TYPE, objects = idsOf(TARGET))

    override fun list(call: ListCall): Page {
        val result = setup.port.identities(
            caller, call.action, QueryObject(TYPE, contractId(TARGET)), call.attributeId, call.relationTypeId,
            call.targetId, call.cursor, call.limit,
        )
        return with(result) { Page(items, nextCursor, restrictedToReadable, complete, unconsidered, model) }
    }
}
