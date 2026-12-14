package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.Catalog
import io.github.pt9912.openiam.blf.policy.DecisionFixture.Failing
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.call
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.objectResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.policy
import io.github.pt9912.openiam.blf.policy.DecisionFixture.ref
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.stand
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.DecisionFixture.tx
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Laden des aktiven Modells je Mandant und Rahmen der Entscheidung von `TenantModelPolicy` als `PolicyPort` und
 * `PolicyModelCompiler`: SPEC-384 Nr. 7 und Nr. 8, SPEC-385 Nr. 6 und Nr. 11, SPEC-382 Nr. 1 a), b), g) und k),
 * SPEC-388 Nr. 1, Nr. 1 c), Nr. 4 und Nr. 7 e), SPEC-041 d) und i); [LH-FA-36], [LH-QA-07].
 *
 * Grenze: Das Bilden der Lesesicht und das Audit eines abgewiesenen Stands gehören dem Aufrufer und sind hier nicht
 * geprüft. Ein Modell der Installation führt das Profil nicht.
 */
class TenantModelPolicyTest {
    private val readAll = rule("read_all", "object.read")
    private val denyAll = rule("deny_all", "object.read", effect = "PROHIBITION")
    private val active = stand(model(readAll))
    private val activeStand = ModelStand("model", "1", 7)

    private fun failed(code: ErrorCode = ErrorCode.POLICY_UNAVAILABLE) = PolicyDecision(Outcome.FAILED, code)

    /**
     * SPEC-384 Nr. 7: Ohne aktives Modell ist jede Entscheidung `DENY`, ohne `model`, weil kein Stand ausgewertet
     * ist (SPEC-382 Nr. 1 k)). Gefragt wird der Katalog mit Geltungsraum und Transaktion der Sicht (SPEC-388 Nr. 7 e)).
     *
     * @spec SPEC-384 Nr. 7
     * @spec SPEC-382 Nr. 1 k)
     * @spec SPEC-388 Nr. 7 e)
     */
    @Test
    fun `ohne aktives Modell ist es DENY ohne Stand`() {
        val catalog = Catalog(emptyMap())
        assertEquals(PolicyDecision(Outcome.DENY), policy(catalog).decide(state().view(), request()))
        val tenant = TransactionScope.Tenant(TENANT)
        assertEquals(listOf(tenant to tenant), catalog.asked)
    }

    /**
     * SPEC-382 Nr. 1 (`PolicyDecision.model` mit `packageId`, `version` und `sequence`), Nr. 1 k) (`model` gehört bei
     * `DENY` zur vollständigen Entscheidung): Die Entscheidung trägt den Stand, den der Katalog als aktiv liefert
     * (SPEC-388 Nr. 7 e)), bei `ALLOW` wie bei `DENY`.
     *
     * @spec SPEC-382 Nr. 1 und Nr. 1 k) Modellreferenz des ausgewerteten Stands
     * @spec SPEC-388 Nr. 7 e)
     */
    @Test
    fun `Entscheidung nennt den ausgewerteten Stand`() {
        val allowing = policy(Catalog(mapOf(TENANT to active)))
        assertEquals(PolicyDecision(Outcome.ALLOW, model = activeStand), allowing.decide(state().view(), request()))
        val denying = policy(Catalog(mapOf(TENANT to stand(model(denyAll), "deny", "3", 9))))
        assertEquals(
            PolicyDecision(Outcome.DENY, model = ModelStand("deny", "3", 9)), denying.decide(state().view(), request()),
        )
    }

    /**
     * SPEC-385 Nr. 11, SPEC-388 Nr. 4: Das Modell eines Mandanten wirkt nur in ihm.
     *
     * @spec SPEC-385 Nr. 11
     * @spec SPEC-388 Nr. 4
     * @spec LH-FA-36 Modell je Mandant
     */
    @Test
    fun `Modell eines Mandanten wirkt nur in ihm`() {
        val catalog = Catalog(mapOf(TENANT to active))
        val policy = policy(catalog)
        assertEquals(Outcome.ALLOW, policy.decide(state().view(TENANT), request(tenant = TENANT)).outcome)
        val other = policy.decide(state().view(OTHER_TENANT), request(tenant = OTHER_TENANT))
        assertEquals(PolicyDecision(Outcome.DENY), other)
        val scope = TransactionScope.Tenant(OTHER_TENANT)
        assertEquals(scope to scope, catalog.asked.last())
        val both = policy(Catalog(mapOf(TENANT to active, OTHER_TENANT to stand(model(denyAll), "other"))))
        assertEquals(
            PolicyDecision(Outcome.DENY, model = ModelStand("other", "1", 7)),
            both.decide(state().view(OTHER_TENANT), request(tenant = OTHER_TENANT)),
        )
    }

    /**
     * SPEC-382 Nr. 1 k), SPEC-385 Nr. 11: Eine nur im anderen Mandanten bekannte Kennung und eine unbekannte liefern
     * dieselbe vollständige Entscheidung.
     *
     * @spec SPEC-382 Nr. 1 k)
     * @spec SPEC-385 Nr. 11
     * @spec LH-QA-07 gleiche Entscheidung für fremde und unbekannte Kennung
     */
    @Test
    fun `fremde und unbekannte Kennung liefern dieselbe Entscheidung`() {
        val foreign = UUID(0x800, 1)
        val policy = policy(Catalog(mapOf(TENANT to active, OTHER_TENANT to active)))
        val inOther = state().put("document", foreign)
        assertEquals(
            Outcome.ALLOW,
            policy.decide(inOther.view(OTHER_TENANT), request(resource = objectResource(id = foreign),
                tenant = OTHER_TENANT)).outcome,
        )
        val byForeign = policy.decide(state().view(), request(resource = objectResource(id = foreign)))
        val byUnknown = policy.decide(state().view(), request(resource = objectResource(id = UUID(0x800, 2))))
        assertEquals(PolicyDecision(Outcome.DENY, model = activeStand), byForeign)
        assertEquals(byForeign, byUnknown)
    }

    private fun scoped(view: PolicyReadView, transaction: Transaction) = object : PolicyReadView by view {
        override val transaction = transaction
    }

    /**
     * Passen Sicht oder ihre Transaktion in den geprüften Ständen nicht zum Mandanten der Anfrage, folgt
     * `ScopeViolation` vor dem Lesen des Katalogs und der Sicht.
     *
     * @spec SPEC-388 Nr. 1 und Nr. 7 a)
     * @spec LH-QA-07 Geltungsraum vor Datenzugriff
     */
    @Test
    fun `fremder Geltungsraum ist ScopeViolation vor jedem Lesen`() {
        val catalog = Catalog(mapOf(TENANT to active, OTHER_TENANT to active))
        val policy = policy(catalog)
        val unread = Failing(state().view(OTHER_TENANT)) { AssertionError("die Sicht wird nicht gelesen") }
        assertThrows(ScopeViolation::class.java) { policy.decide(unread, request(tenant = TENANT)) }
        val mixed = Failing(scoped(state().view(TENANT), tx(OTHER_TENANT))) { AssertionError("nicht gelesen") }
        assertThrows(ScopeViolation::class.java) { policy.decide(mixed, request(tenant = TENANT)) }
        assertThrows(ScopeViolation::class.java) { policy.decideBatch(unread, listOf(request(tenant = TENANT))) }
        val inTenant = Failing(state().view(TENANT)) { AssertionError("nicht gelesen") }
        val foreignScope = object : PolicyReadView by inTenant {
            override val scope = TransactionScope.Tenant(OTHER_TENANT)
        }
        assertThrows(ScopeViolation::class.java) { policy.decide(foreignScope, request(tenant = TENANT)) }
        assertEquals(emptyList<Any>(), catalog.asked)
    }

    /**
     * SPEC-388 Nr. 1 c): `check` löst den Stand allein im angegebenen Geltungsraum auf und liefert ohne Stand dort
     * `null`; eine Transaktion eines anderen Geltungsraums ist `ScopeViolation` (SPEC-388 Nr. 1).
     *
     * @spec SPEC-388 Nr. 1 und 1 c)
     */
    @Test
    fun `check loest den Stand allein im Geltungsraum auf`() {
        val asked = mutableListOf<Pair<TransactionScope, PackageRef>>()
        val compiler = policy(Catalog(emptyMap())) { tx, scope, ref ->
            assertEquals(scope, tx.scope)
            asked += scope to ref
            active.canonical.takeIf { scope == TransactionScope.Tenant(TENANT) && ref == active.ref() }
        }
        val tenant = TransactionScope.Tenant(TENANT)
        val report = compiler.check(tx(TENANT), tenant, active.ref())
        assertEquals(emptyList<Any>(), report?.contentErrors)
        assertEquals(listOf(tenant to active.ref()), asked)
        val other = TransactionScope.Tenant(OTHER_TENANT)
        assertNull(compiler.check(tx(OTHER_TENANT), other, active.ref()))
        assertNull(compiler.check(tx(TENANT), tenant, active.ref().copy(version = "2")))
        assertThrows(ScopeViolation::class.java) { compiler.check(tx(OTHER_TENANT), tenant, active.ref()) }
        assertThrows(ScopeViolation::class.java) {
            compiler.checkCandidate(tx(OTHER_TENANT), tenant, active.ref(), active.canonical)
        }
        assertEquals(3, asked.size)
    }

    /**
     * Das Katalog-Double liefert die Ladeabweisung. `decide` gibt `FAILED` mit `POLICY_UNAVAILABLE` und
     * `rejectedStand` zurück. Der Autorisierungsschritt erhält dieselbe Ausnahme samt Ladegrund.
     *
     * @spec SPEC-382 Nr. 1 b)
     * @spec SPEC-041 i) rejectedStand in der Entscheidung nach vom Katalog gemeldeter Ladeabweisung
     */
    @Test
    fun `abgewiesener Stand ergibt FAILED mit rejectedStand`() {
        val rejected = RejectedStand("model", "1", "sha256:00")
        val failure = RejectedModelLoad(rejected, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val policy = policy(Catalog { throw failure })
        assertEquals(
            PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE, rejectedStand = rejected),
            policy.decide(state().view(), request()),
        )
        val thrown = assertThrows(RejectedModelLoad::class.java) {
            policy.decideForAuthorization(state().view(), request())
        }
        assertSame(failure, thrown)
    }

    /**
     * SPEC-041 d) (Prüfung des Digests beim Laden), SPEC-382 Nr. 1 b) (nicht auswertbar ist `FAILED` mit
     * `POLICY_UNAVAILABLE`): Ein Inhalt, der nicht zu seinem Stand gehört (Paket, Version, Digest) oder nicht in
     * kanonischer Form vorliegt, wird nicht ausgewertet; die Entscheidung ist `FAILED` mit `POLICY_UNAVAILABLE`.
     * Grenze: `rejectedStand` ist hier nicht geprüft (slice-330 §6).
     *
     * @spec SPEC-041 d) Abweisung bei abweichendem Inhalts-Digest
     * @spec SPEC-382 Nr. 1 b)
     */
    @Test
    fun `Inhalt eines anderen Stands wird nicht ausgewertet`() {
        val spaced = active.canonical.replaceFirst(":", ": ")
        val mismatches = listOf(
            active.copy(stand = active.stand.copy(packageId = "other")),
            active.copy(stand = active.stand.copy(version = "2")),
            active.copy(stand = active.stand.copy(digest = "sha256:" + Sha256.hex(spaced))),
            active.copy(canonical = spaced),
        )
        for (content in mismatches) {
            val decision = policy(Catalog { content }).decide(state().view(), request())
            assertEquals(failed(), decision.copy(rejectedStand = null), "$content")
        }
        assertEquals(Outcome.ALLOW, policy(Catalog { active }).decide(state().view(), request()).outcome)
    }

    /**
     * SPEC-385 Nr. 6: Ein aktiver Stand, der eine nicht registrierte Typ-, Attribut- oder Relationskennung nennt,
     * ergibt `FAILED` mit `POLICY_UNAVAILABLE`, auch neben einer Regel, die erlaubt. Grenze: Ob die Entscheidung
     * `rejectedStand` trägt, legt Nr. 6 nicht fest; es ist hier nicht geprüft.
     *
     * @spec SPEC-385 Nr. 6
     */
    @Test
    fun `Stand mit nicht registrierter Kennung ist POLICY_UNAVAILABLE`() {
        val unregistered = mapOf(
            "Typ" to rule("read_invoice", "object.read", resource = typed("invoice")),
            "Attribut" to rule("hide_unknown", "attribute.read", effect = "PROHIBITION") +
                ("attributes" to listOf("unknown")),
            "Relation" to rule("by_unknown", "object.read") +
                ("path" to listOf(step("unknown_link"), step("identity_unit", "REVERSE"))),
        )
        for ((kind, unknown) in unregistered) {
            val decision = policy(Catalog(mapOf(TENANT to stand(model(readAll, unknown))))).decide(
                state().view(), request(),
            )
            assertEquals(failed(), decision.copy(model = null, rejectedStand = null), kind)
        }
    }

    private fun failingWith(failure: Throwable): PolicyDecision =
        policy(Catalog(mapOf(TENANT to active))).decide(Failing(state().view()) { failure }, request())
            .copy(model = null)

    /**
     * SPEC-382 Nr. 1 b), SPEC-385 Nr. 6: Ein Ausfall beim Lesen der Sicht ist `FAILED` mit `POLICY_UNAVAILABLE`;
     * `TransactionFailed`, `ScopeViolation` und ein `java.lang.Error` erreichen den Aufrufer unverändert.
     *
     * @spec SPEC-382 Nr. 1 b)
     * @spec SPEC-385 Nr. 6
     */
    @Test
    fun `Ausfall der Sicht ergibt FAILED und Programmfehler erreichen den Aufrufer`() {
        assertEquals(failed(), failingWith(BlfException(ErrorCode.EVALUATION_ERROR)))
        assertEquals(failed(), failingWith(IllegalStateException("Datenhaltung")))
        for (failure in listOf(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE), ScopeViolation(),
            StackOverflowError())) {
            val thrown = assertThrows(Throwable::class.java) { failingWith(failure) }
            assertSame(failure, thrown)
        }
    }

    /**
     * SPEC-385 Nr. 6, SPEC-393: Eine Entscheidung länger als 1000 ms ist `FAILED` mit `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-393 POLICY_MAX_DURATION
     */
    @Test
    fun `Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE`() {
        val slow = object : PolicyReadView by state().view() {
            override fun find(typeId: String, objectId: UUID): ObjectInstance? {
                Thread.sleep(1_100)
                return state().view().find(typeId, objectId)
            }
        }
        assertEquals(failed(), policy(Catalog(mapOf(TENANT to active))).decide(slow, request()))
    }

    private class Budgeted(view: PolicyReadView, private val failure: Throwable? = null) :
        BudgetedPolicyReadView, PolicyReadView by view {
        var timeout: Long? = null
        var inside = false

        override fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T {
            timeout = timeoutMillis
            failure?.let { throw it }
            inside = true
            return try {
                work()
            } finally {
                inside = false
            }
        }
    }

    /**
     * Die Policy ruft die Lesesicht mit einem Budget von 1000 ms auf und liest den Katalog innerhalb des
     * Aufrufs. Meldet die Lesesicht `POLICY_UNAVAILABLE`, entscheidet sie mit `FAILED`.
     *
     * @spec SPEC-388 Nr. 7 e) Budget-Aufruf mit Kataloglesen und Auswertung des gemeldeten Fehlers
     * @spec SPEC-393 Übergabe des Zeitlimits von 1000 ms an die Lesesicht
     */
    @Test
    fun `Sicht mit Frist fuehrt die Entscheidung samt Katalog in der Frist aus`() {
        lateinit var budgeted: Budgeted
        val readInside = mutableListOf<Boolean>()
        val policy = policy(Catalog { scope ->
            readInside += budgeted.inside
            active.takeIf { scope == TransactionScope.Tenant(TENANT) }
        })
        budgeted = Budgeted(state().view())
        assertEquals(PolicyDecision(Outcome.ALLOW, model = activeStand), policy.decide(budgeted, request()))
        assertEquals(1_000L, budgeted.timeout)
        assertEquals(listOf(true), readInside)
        val expired = Budgeted(state().view(), BlfException(ErrorCode.POLICY_UNAVAILABLE))
        assertEquals(failed(), policy.decide(expired, request()))
    }

    /**
     * [LH-FA-51] b), SPEC-382 Nr. 1 a) und b): `decideBatch` liefert je Anfrage in ihrer Reihenfolge die Entscheidung
     * von `decide`; eine, die sich nicht treffen lässt (Division durch null, SPEC-385 Nr. 6), steht als `FAILED` mit
     * `POLICY_UNAVAILABLE` an ihrem Platz und ändert die übrigen nicht.
     *
     * @spec LH-FA-51 b) Stapel und Einzelentscheidung
     * @spec SPEC-382 Nr. 1 a) und b)
     * @spec SPEC-385 Nr. 6
     */
    @Test
    fun `decideBatch gleicht decide je Anfrage in der Reihenfolge`() {
        val failing = rule("delete_if", "object.delete") +
            ("condition" to op("eq", op("div", attr("resource", "rank"), integer("0")), integer("1")))
        val policy = policy(Catalog(mapOf(TENANT to stand(model(readAll, failing)))))
        val requests = listOf(request(), request("object.delete"), request("object.update"))
        val view = state().put("document", DOCUMENT, "rank" to TypedValue.Integer(5)).view()
        val single = requests.map { policy.decide(view, it) }
        assertEquals(single, policy.decideBatch(view, requests))
        assertEquals(listOf(Outcome.ALLOW, Outcome.FAILED, Outcome.DENY), single.map { it.outcome })
        assertEquals(failed(), single[1].copy(model = null))
        assertEquals(emptyList<PolicyDecision>(), policy.decideBatch(view, emptyList()))
    }

    /**
     * SPEC-385 Nr. 11, SPEC-384 Nr. 8: `decideInstallation` wertet allein das Modell der Installation aus; solange
     * keines aktiv ist, wird die Mandantenverwaltung verweigert. Das mandantenbezogene Profil führt keines, das
     * Ergebnis ist `DENY`.
     *
     * @spec SPEC-384 Nr. 8
     * @spec SPEC-385 Nr. 11 Mandantenmodell bleibt bei einer Installationsfrage außer Betracht
     */
    @Test
    fun `decideInstallation verweigert ohne Modell der Installation`() {
        val catalog = Catalog(mapOf(TENANT to active))
        val asked = InstallationPolicyRequest("tenant.manage", Principal(ISSUER, PRINCIPAL, "USER"), call())
        assertEquals(PolicyDecision(Outcome.DENY), policy(catalog).decideInstallation(state().view(), asked))
        assertEquals(emptyList<Any>(), catalog.asked)
    }

    /**
     * Zweimaliger Aufruf von `deleteTenant` für den anderen Mandanten. Die Entscheidung für den anfragenden
     * Mandanten bleibt `ALLOW`. Der Fall beobachtet den Modellstand des zu löschenden Mandanten nicht.
     */
    @Test
    fun `deleteTenant ist idempotent`() {
        val policy = policy(Catalog(mapOf(TENANT to active, OTHER_TENANT to active)))
        policy.deleteTenant(OTHER_TENANT)
        policy.deleteTenant(OTHER_TENANT)
        assertEquals(Outcome.ALLOW, policy.decide(state().view(), request()).outcome)
    }
}
