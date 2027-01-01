package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.DecisionFixture.Catalog
import io.github.pt9912.openiam.blf.policy.DecisionFixture.Failing
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.SetNanos
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.call
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.objectResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.policy
import io.github.pt9912.openiam.blf.policy.DecisionFixture.ref
import io.github.pt9912.openiam.blf.policy.DecisionFixture.relationResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.snapshots
import io.github.pt9912.openiam.blf.policy.DecisionFixture.stand
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.DecisionFixture.subject
import io.github.pt9912.openiam.blf.policy.DecisionFixture.tx
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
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

    /**
     * @spec SPEC-385 Nr. 6 Die eingestellte Wertgrenze der Komposition gilt auch für Modellbedingungen.
     * @spec SPEC-043 e) Für ein Modell gilt die Profilgrenze der Tiefe.
     */
    @Test
    fun `ein boolescher Modellvergleich hat die eigene Tiefe und die gebundene Bytegröße`() {
        val text = ModelFixture.text("meins")
        val condition = ModelFixture.op("eq", text, text)
        val content = stand(model(readAll + ("condition" to condition)))
        fun decide(limit: Long): PolicyDecision {
            val catalog = Catalog(mapOf(TENANT to content))
            val policy = TenantModelPolicy(
                { catalog }, DecisionFixture::snapshot, { _, _, _ -> null }, snapshots, limit,
            ) { }
            val tenant = TransactionScope.Tenant(TENANT)
            val report = policy.checkCandidate(tx(TENANT), tenant, content.ref(), content.canonical)
            assertTrue(report.contentErrors.isEmpty())
            return policy.decide(state().view(), request())
        }
        assertEquals(Outcome.ALLOW, decide(5).outcome)
        assertEquals(failed(ErrorCode.POLICY_LIMIT_EXCEEDED), decide(4).copy(model = null))
    }

    private fun failed(code: ErrorCode = ErrorCode.POLICY_UNAVAILABLE) = PolicyDecision(Outcome.FAILED, code)

    /** Stand von [active] mit gespeichertem Inhalt [stored] und dem Digest dieses Inhalts. */
    private fun digested(stored: String) =
        active.copy(canonical = stored, stand = active.stand.copy(digest = "sha256:" + Sha256.hex(stored)))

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

    /**
     * `POL-CT-24` gegen `TenantModelPolicy` (SPEC-382 Nr. 1 c) und Nr. 8): Unter einer Erlaubnis für den Principal
     * ohne Bezug zur Identität ergeben eine unbekannte Identität und eine, die allein der andere Mandant führt, `DENY`
     * mit derselben ganzen Entscheidung; im anderen Mandanten erlaubt dieselbe Anfrage.
     *
     * @spec SPEC-382 Nr. 1 c) Identität, die der Mandant nicht führt
     * @spec SPEC-382 Nr. 8 POL-CT-24
     * @spec LH-QA-07 gleiche Entscheidung für fremde und unbekannte Identität
     */
    @Test
    fun `POL-CT-24 fremde und unbekannte Identitaet ergeben dieselbe Verweigerung`() {
        val foreign = UUID(0x800, 3)
        val policy = policy(Catalog(mapOf(TENANT to active, OTHER_TENANT to active)))
        val asForeign = subject(identity = foreign)
        val inOther = state().put("identity", foreign).view(OTHER_TENANT)
        assertEquals(Outcome.ALLOW, policy.decide(inOther, request(subject = asForeign, tenant = OTHER_TENANT)).outcome)
        assertEquals(Outcome.ALLOW, policy.decide(state().view(), request()).outcome)
        val byForeign = policy.decide(state().view(), request(subject = asForeign))
        val byUnknown = policy.decide(state().view(), request(subject = subject(identity = UUID(0x800, 4))))
        assertEquals(PolicyDecision(Outcome.DENY, model = activeStand), byForeign)
        assertEquals(byForeign, byUnknown)
    }

    /**
     * `POL-CT-25` gegen `TenantModelPolicy` (SPEC-382 Nr. 1 h) und Nr. 8): Unter einer Erlaubnis `relation.create`
     * für jedes Ziel ergeben ein unbekanntes Ziel und eines, das allein der andere Mandant führt, `DENY` mit derselben
     * ganzen Entscheidung; im anderen Mandanten erlaubt dieselbe Anfrage.
     *
     * @spec SPEC-382 Nr. 1 h) Ziel, das der Mandant nicht führt
     * @spec SPEC-382 Nr. 8 POL-CT-25
     * @spec LH-QA-07 gleiche Entscheidung für fremdes und unbekanntes Ziel
     */
    @Test
    fun `POL-CT-25 fremdes und unbekanntes Ziel ergeben dieselbe Verweigerung`() {
        val foreign = UUID(0x800, 5)
        val link = stand(model(rule("link_any", "relation.create") + ("target" to "ANY")))
        val policy = policy(Catalog(mapOf(TENANT to link, OTHER_TENANT to link)))
        val create = { target: UUID, tenant: TenantId ->
            request("relation.create", relationResource(target = target), tenant = tenant)
        }
        val inOther = state().put("org_unit", foreign).view(OTHER_TENANT)
        assertEquals(Outcome.ALLOW, policy.decide(inOther, create(foreign, OTHER_TENANT)).outcome)
        assertEquals(Outcome.ALLOW, policy.decide(state().view(), create(UNIT, TENANT)).outcome)
        val byForeign = policy.decide(state().view(), create(foreign, TENANT))
        val byUnknown = policy.decide(state().view(), create(UUID(0x800, 6), TENANT))
        assertEquals(PolicyDecision(Outcome.DENY, model = activeStand), byForeign)
        assertEquals(byForeign, byUnknown)
    }

    /**
     * `POL-CT-26` gegen `TenantModelPolicy`: Ein Modell, das allein `object.read` erlaubt, verweigert das Lesen eines
     * nicht genannten Attributs nicht; mit `explicit` ist es `HIDE`.
     *
     * @spec SPEC-382 Nr. 8 POL-CT-26
     * @spec SPEC-382 Nr. 9 d)
     */
    @Test
    fun `POL-CT-26 ein Attribut ohne Festlegung ist nicht verweigert`() {
        val policy = policy(Catalog(mapOf(TENANT to active)))
        fun asked(explicit: Boolean) = policy.decide(state().view(),
            request("attribute.read", objectResource().copy(attributeId = "name", explicit = explicit)))
        assertEquals(PolicyDecision(Outcome.ALLOW, model = activeStand), asked(explicit = false))
        assertEquals(PolicyDecision(Outcome.HIDE, model = activeStand), asked(explicit = true))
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
     * SPEC-041 d) und e) (beim Laden passt der `digest` des Stands nicht zum Inhalt: `RULE_PACKAGE_INTEGRITY_FAILED`),
     * SPEC-041 i) und SPEC-382 Nr. 1 b) (`rejectedStand` bei gescheiterter Prüfung beim Laden): Ein Stand, dessen
     * Digest nicht zum gelesenen Inhalt passt, auch der Inhalt eines anderen Stands, wird nicht ausgewertet. `decide` ergibt
     * `FAILED` mit `POLICY_UNAVAILABLE` und dem Stand als `rejectedStand`; `decideForAuthorization` wirft
     * `RejectedModelLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` und demselben Stand. Der passende Stand wird ausgewertet.
     *
     * @spec SPEC-041 d) Prüfung des Digests beim Laden
     * @spec SPEC-041 e) falscher Digest ist RULE_PACKAGE_INTEGRITY_FAILED
     * @spec SPEC-041 i) rejectedStand bei gescheiterter Prüfung des Digests
     * @spec SPEC-382 Nr. 1 b) FAILED mit POLICY_UNAVAILABLE und rejectedStand
     * @spec LH-FA-14 Negative · nach Freigabe manipulierter Stand wird beim Laden abgelehnt
     */
    @Test
    fun `Digest der nicht zum Inhalt passt ergibt FAILED mit rejectedStand`() {
        val zero = "sha256:" + "0".repeat(64)
        val spaced = active.canonical.replace(":", ": ")
        val mismatches = listOf(
            active.copy(stand = active.stand.copy(digest = zero)),
            active.copy(stand = active.stand.copy(digest = "sha256:" + Sha256.hex(spaced))),
            active.copy(canonical = stand(model(denyAll), "other", "2").canonical),
        )
        for (content in mismatches) {
            val rejected = RejectedStand("model", "1", content.stand.digest)
            val policy = policy(Catalog { content })
            assertEquals(
                PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE, rejectedStand = rejected),
                policy.decide(state().view(), request()), "$content",
            )
            val thrown = assertThrows(RejectedModelLoad::class.java) {
                policy.decideForAuthorization(state().view(), request())
            }
            assertEquals(rejected to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, thrown.stand to thrown.code)
        }
        val passing = policy(Catalog { active }).decide(state().view(), request())
        assertEquals(PolicyDecision(Outcome.ALLOW, model = activeStand), passing)
    }

    /**
     * SPEC-041 i): Die Prüfung des Digests beim Laden gilt auch für Mutation und Neuberechnung. `mutationModel` und
     * `activeReadReferences` werfen bei einem Digest, der nicht zum Inhalt passt, `RejectedModelLoad` mit
     * `RULE_PACKAGE_INTEGRITY_FAILED` und dem Stand; zum passenden Stand liefern sie ihn.
     *
     * @spec SPEC-041 i) Laden für eine Mutation und die Neuberechnung
     * @spec SPEC-041 e) falscher Digest ist RULE_PACKAGE_INTEGRITY_FAILED
     */
    @Test
    fun `Mutation und Neuberechnung weisen einen Digest ab der nicht zum Inhalt passt`() {
        val wrong = active.copy(stand = active.stand.copy(digest = "sha256:" + "0".repeat(64)))
        val rejected = RejectedStand("model", "1", wrong.stand.digest)
        val tenant = TransactionScope.Tenant(TENANT)
        val loads = listOf<(TenantModelPolicy) -> ModelStand?>(
            { it.mutationModel(tx(TENANT), TENANT)?.stand },
            { it.activeReadReferences(tx(TENANT), tenant)?.first },
        )
        for (load in loads) {
            val thrown = assertThrows(RejectedModelLoad::class.java) { load(policy(Catalog { wrong })) }
            assertEquals(rejected to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, thrown.stand to thrown.code)
            assertEquals(activeStand, load(policy(Catalog { active })))
        }
    }

    /**
     * SPEC-041 d): Zur Prüfung des Digests beim Laden gehören `packageId` und `version` des Stands, die kanonische Form
     * des gespeicherten Inhalts (SPEC-463 Nr. 3) und seine Lesbarkeit als Objekt mit gültiger `formatVersion`. Jede
     * Abweichung ist ein falscher Digest: `decide` ergibt `FAILED` mit `POLICY_UNAVAILABLE` und dem Stand als
     * `rejectedStand`, `decideForAuthorization` wirft `RejectedModelLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED`, und
     * `mutationModel` weist ebenso ab. Der Digest des Stands passt in jedem Fall zur kanonischen Form des gespeicherten
     * Inhalts; in den Zellen L5 ist er der Digest des geänderten Inhalts, damit allein die Prüfung des Objekts bzw. von
     * `formatVersion` abweist.
     *
     * @spec SPEC-041 d) packageId, version, kanonische Form und Lesbarkeit gehören zur Prüfung beim Laden
     * @spec SPEC-041 e) Abweichung ist RULE_PACKAGE_INTEGRITY_FAILED
     * @spec SPEC-041 i) rejectedStand bei gescheiterter Prüfung beim Laden
     * @spec SPEC-382 Nr. 1 b) FAILED mit POLICY_UNAVAILABLE und rejectedStand
     * @spec LH-FA-14 Negative · nach Freigabe manipulierter Stand wird beim Laden abgelehnt
     */
    @Test
    fun `Paket Version Form und unlesbarer Inhalt werden nicht ausgewertet`() {
        val spaced = active.canonical.replaceFirst(":", ": ")
        val mismatches = mapOf(
            "L2 packageId" to active.copy(stand = active.stand.copy(packageId = "other")),
            "L3 version" to active.copy(stand = active.stand.copy(version = "2")),
            "L4 Form" to active.copy(canonical = spaced),
            "L5 kein Objekt" to digested("[]"),
            "L5 formatVersion" to digested(
                active.canonical.replace("\"formatVersion\":\"1\"", "\"formatVersion\":\"2\""),
            ),
        )
        for ((cell, content) in mismatches) {
            val rejected = RejectedStand(content.stand.packageId, content.stand.version, content.stand.digest)
            val policy = policy(Catalog { content })
            assertEquals(
                PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE, rejectedStand = rejected),
                policy.decide(state().view(), request()), cell,
            )
            val thrown = assertThrows(RejectedModelLoad::class.java) {
                policy.decideForAuthorization(state().view(), request())
            }
            assertEquals(rejected to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, thrown.stand to thrown.code, cell)
            val mutation = assertThrows(RejectedModelLoad::class.java) {
                policy.mutationModel(tx(TENANT), TENANT)
            }
            assertEquals(rejected, mutation.stand, cell)
        }
    }

    /**
     * SPEC-041 d): Die Prüfung der Typen gehört nicht zur Prüfung beim Laden. Ein Stand, dessen Inhalt die Prüfung beim
     * Laden besteht, den das Lesen der Regeln aber wegen eines Typs abweist, der im Snapshot fehlt, ergibt `FAILED` mit
     * `POLICY_UNAVAILABLE` ohne `rejectedStand`, auch über `decideForAuthorization`.
     *
     * @spec SPEC-041 d) Prüfung der Typen gehört nicht zur Prüfung beim Laden
     * @spec SPEC-382 Nr. 1 b) nicht auswertbarer Stand ist FAILED mit POLICY_UNAVAILABLE
     */
    @Test
    fun `Inhalt mit fehlendem Typ besteht die Pruefung beim Laden und wird nicht ausgewertet`() {
        val content = stand(model(readAll, rule("read_invoice", "object.read", resource = typed("invoice"))))
        val policy = policy(Catalog { content })
        assertEquals(failed(), policy.decide(state().view(), request()))
        assertEquals(failed(), policy.decideForAuthorization(state().view(), request()))
    }

    /**
     * SPEC-041 d) (O): Eine Operation einer Bedingung, die an dieser Stelle nicht zugelassen ist (`result` aus der
     * geschlossenen Menge, eine unbekannte), wird beim Laden wie ein falscher Digest abgewiesen, auch wenn der Digest
     * des Stands zum Inhalt passt: `decide` ergibt `FAILED` mit `POLICY_UNAVAILABLE` und `rejectedStand`,
     * `decideForAuthorization` und `mutationModel` werfen `RejectedModelLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED`.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation beim Laden wie falscher digest
     * @spec SPEC-041 i) rejectedStand bei gescheiterter Prüfung beim Laden
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `nicht zugelassene Operation wird beim Laden mit Stand abgewiesen`() {
        for (name in listOf("result", "unbekannt")) {
            val content = stand(model(rule("read_op", "object.read") + ("condition" to op(name, integer("1")))))
            val rejected = RejectedStand("model", "1", content.stand.digest)
            val policy = policy(Catalog { content })
            assertEquals(
                PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE, rejectedStand = rejected),
                policy.decide(state().view(), request()), name,
            )
            val thrown = assertThrows(RejectedModelLoad::class.java) {
                policy.decideForAuthorization(state().view(), request())
            }
            assertEquals(rejected to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, thrown.stand to thrown.code, name)
            val mutation = assertThrows(RejectedModelLoad::class.java) { policy.mutationModel(tx(TENANT), TENANT) }
            assertEquals(rejected, mutation.stand, name)
        }
    }

    /**
     * SPEC-041 d) (N-1): Eine nicht zugelassene Operation entscheidet die Abweisung mit Stand auch neben einem anderen
     * Verstoß, gleich in welcher Reihenfolge der Leser sie trifft. „davor“: Ein Ziel ohne Relationsfrage bricht das
     * Lesen des Ziels ab, bevor seine Bedingung mit `result` gelesen wird. „danach“: Eine Regel mit `result` steht
     * vor einer Regel mit nicht registriertem Typ.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation neben anderem Verstoß
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `nicht zugelassene Operation neben anderem Verstoss wird mit Stand abgewiesen`() {
        val result = op("result", integer("1"))
        val cells = mapOf(
            "davor" to model(rule("read_t", "object.read") +
                ("target" to mapOf("typeId" to "document", "condition" to result))),
            "danach" to model(rule("read_op", "object.read") + ("condition" to result),
                rule("read_invoice", "object.read", resource = typed("invoice"))),
        )
        for ((cell, content) in cells) {
            val stored = stand(content)
            val rejected = RejectedStand("model", "1", stored.stand.digest)
            val policy = policy(Catalog { stored })
            assertEquals(
                PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE, rejectedStand = rejected),
                policy.decide(state().view(), request()), cell,
            )
            val thrown = assertThrows(RejectedModelLoad::class.java) { policy.mutationModel(tx(TENANT), TENANT) }
            assertEquals(rejected to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, thrown.stand to thrown.code, cell)
        }
    }

    /**
     * SPEC-382 Nr. 1 b): Wirft die Sicht oder ihr `withinPolicyBudget` eine `RejectedModelLoad`, ist das ein Ausfall
     * beim Lesen und kein Laden: `FAILED` mit `POLICY_UNAVAILABLE` ohne `rejectedStand`, und `decideForAuthorization`
     * wirft nicht. Eine Abweisung des Katalogs beim Laden behält ihren Stand.
     *
     * @spec SPEC-382 Nr. 1 b) Ausfall beim Lesen oder beim Bilden der Lesesicht ist POLICY_UNAVAILABLE ohne Stand
     */
    @Test
    fun `Ladeabweisung aus Sicht oder Budget ist ein Ausfall ohne Stand`() {
        val foreign = RejectedModelLoad(RejectedStand("fremd", "9", "sha256:" + "1".repeat(64)),
            ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val policy = policy(Catalog(mapOf(TENANT to active)))
        val views = mapOf(
            "Sicht" to Failing(state().view()) { foreign },
            "Budget" to Budgeted(state().view(), foreign),
        )
        for ((kind, view) in views) {
            assertEquals(failed(), policy.decide(view, request()).copy(model = null), kind)
            assertEquals(failed(), policy.decideForAuthorization(view, request()).copy(model = null), kind)
        }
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
     * SPEC-382 Nr. 1 b), SPEC-385 Nr. 6: Ein Ausfall beim Lesen der Sicht ist `FAILED` mit `POLICY_UNAVAILABLE`, gleich
     * welchen Code die `BlfException` der Sicht trägt, auch `POLICY_LIMIT_EXCEEDED`; `TransactionFailed`,
     * `ScopeViolation` und ein `java.lang.Error` erreichen den Aufrufer unverändert.
     *
     * @spec SPEC-382 Nr. 1 b) Ausfall beim Lesen durch die Sicht ist POLICY_UNAVAILABLE
     * @spec SPEC-385 Nr. 6
     */
    @Test
    fun `Ausfall der Sicht ergibt FAILED und Programmfehler erreichen den Aufrufer`() {
        val codes = listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED, ErrorCode.EVALUATION_ERROR)
        for (code in codes) {
            assertEquals(failed(), failingWith(BlfException(code)), "$code")
        }
        assertEquals(failed(), failingWith(IllegalStateException("Datenhaltung")))
        for (failure in listOf(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE), ScopeViolation(),
            StackOverflowError())) {
            val thrown = assertThrows(Throwable::class.java) { failingWith(failure) }
            assertSame(failure, thrown)
        }
    }

    /**
     * SPEC-382 Nr. 1 b), SPEC-385 Nr. 5: Wirft die Sicht beim Zählen oder beim Lesen der Beziehungen eines Wegs eine
     * `BlfException` mit `POLICY_LIMIT_EXCEEDED`, ist die Entscheidung `FAILED` mit `POLICY_UNAVAILABLE`. Ohne Ausfall
     * erlaubt derselbe Weg.
     *
     * @spec SPEC-382 Nr. 1 b) Ausfall beim Lesen durch die Sicht ist POLICY_UNAVAILABLE
     */
    @Test
    fun `Grenzcode der Sicht auf einem Weg ist POLICY_UNAVAILABLE`() {
        val byUnit = rule("by_unit", "object.read") +
            ("path" to listOf(step("document_unit"), step("identity_unit", "REVERSE")))
        val linked = state().link("document_unit", DOCUMENT, UNIT).link("identity_unit", IDENTITY, UNIT).view()
        val exceeded = { BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED) }
        val counting = object : PolicyReadView by linked {
            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long = throw exceeded()
        }
        val paging = object : PolicyReadView by linked {
            override fun relations(
                relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
            ): List<ViewRelation> = throw exceeded()
        }
        val policy = policy(Catalog(mapOf(TENANT to stand(model(byUnit)))))
        assertEquals(Outcome.ALLOW, policy.decide(linked, request()).outcome)
        assertEquals(failed(), policy.decide(counting, request()).copy(model = null))
        assertEquals(failed(), policy.decide(paging, request()).copy(model = null))
    }

    /**
     * Entscheidung, deren Zeit bei [start] beginnt und beim Lesen des Dokuments genau einmal um [nanos] vorgestellt
     * wird.
     */
    private fun decideTaking(nanos: Long, start: Long = 0): PolicyDecision {
        val time = SetNanos(start)
        val decision = policy(Catalog(mapOf(TENANT to active)), time)
            .decide(time.advancing(state().view(), nanos), request())
        assertEquals(1, time.advances, "Zeit einmal vorgestellt")
        return decision
    }

    /**
     * SPEC-385 Nr. 6, SPEC-393: Eine Entscheidung länger als 1000 ms, hier um 1 ns, ist `FAILED` mit
     * `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-393 POLICY_MAX_DURATION
     */
    @Test
    fun `Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE`() {
        assertEquals(failed(), decideTaking(MAX_DURATION_NANOS + 1))
    }

    /**
     * SPEC-385 Nr. 6, SPEC-393: Eine Entscheidung von genau 1000 ms ist nicht länger als das Zeitlimit und erlaubt wie
     * ohne Verzögerung.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-393 POLICY_MAX_DURATION
     */
    @Test
    fun `Entscheidung von genau 1000 ms erlaubt wie ohne Verzoegerung`() {
        val allowed = PolicyDecision(Outcome.ALLOW, model = activeStand)
        assertEquals(allowed, decideTaking(0))
        assertEquals(allowed, decideTaking(MAX_DURATION_NANOS))
    }

    /**
     * SPEC-385 Nr. 6, SPEC-393: Das Zeitlimit gilt der Dauer. Eine Entscheidung von 500 ms, die 600 ms vor dem größten
     * Wert der Zeitquelle beginnt, erlaubt.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-393 POLICY_MAX_DURATION
     */
    @Test
    fun `Zeitlimit misst die Dauer auch nahe am groessten Wert der Zeitquelle`() {
        val start = Long.MAX_VALUE - TimeUnit.MILLISECONDS.toNanos(600)
        assertEquals(
            PolicyDecision(Outcome.ALLOW, model = activeStand),
            decideTaking(TimeUnit.MILLISECONDS.toNanos(500), start),
        )
    }

    /**
     * Das Zeitlimit nach SPEC-385 Nr. 6 läuft bei jedem öffentlichen Konstruktor auf der laufenden Uhr: Ein Wert seiner
     * Zeitquelle liegt zwischen zwei Lesungen von `System.nanoTime` davor und danach.
     *
     * @spec SPEC-385 Nr. 6 Zeitlimit auf der laufenden Uhr
     */
    @Test
    fun `Oeffentliche Konstruktoren messen mit der laufenden Uhr`() {
        val catalog = Catalog(mapOf(TENANT to active))
        val policies = mapOf(
            "ohne Typen" to TenantModelPolicy({ catalog }, DecisionFixture::snapshot, { _, _, _ -> null }),
            "ohne Modelllöschung" to
                TenantModelPolicy({ catalog }, DecisionFixture::snapshot, { _, _, _ -> null }, snapshots),
            "mit Modelllöschung" to
                TenantModelPolicy({ catalog }, DecisionFixture::snapshot, { _, _, _ -> null }, snapshots) { },
        )
        for ((kind, policy) in policies) {
            val before = System.nanoTime()
            val read = policy.nanoTime()
            val after = System.nanoTime()
            assertTrue(read - before >= 0, "$kind: nicht vor der Lesung davor")
            assertTrue(after - read >= 0, "$kind: nicht nach der Lesung danach")
        }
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
     * Aufrufs. Meldet die Lesesicht `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`, entscheidet sie mit `FAILED`
     * und `POLICY_UNAVAILABLE` (SPEC-382 Nr. 1 b), Ausfall beim Bilden der Lesesicht).
     *
     * @spec SPEC-388 Nr. 7 e) Budget-Aufruf mit Kataloglesen und Auswertung des gemeldeten Fehlers
     * @spec SPEC-393 Übergabe des Zeitlimits von 1000 ms an die Lesesicht
     * @spec SPEC-382 Nr. 1 b) Ausfall beim Bilden der Lesesicht ist POLICY_UNAVAILABLE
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
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            assertEquals(failed(), policy.decide(Budgeted(state().view(), BlfException(code)), request()), "$code")
        }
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
     * Ohne Speicherbindung zur Löschung meldet die Policy den fehlenden Port.
     * @spec SPEC-382 Nr. 1 g)
     */
    @Test
    fun `fehlende Speicherbindung weist die Modellloeschung ab`() {
        val policy = policy(Catalog(mapOf(TENANT to active, OTHER_TENANT to active)))
        val failure = assertThrows(BlfException::class.java) { policy.deleteTenant(OTHER_TENANT) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals(Outcome.ALLOW, policy.decide(state().view(), request()).outcome)
    }

    private companion object {
        /** `POLICY_MAX_DURATION` (SPEC-393) in der Einheit der Zeitquelle. */
        val MAX_DURATION_NANOS = TimeUnit.MILLISECONDS.toNanos(1_000)
    }
}
