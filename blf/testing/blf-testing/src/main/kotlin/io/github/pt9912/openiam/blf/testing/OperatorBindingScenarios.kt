package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OperatorBindingPort
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Ein erfasstes Ereignis `OPERATOR_BINDING_CHANGE` (SPEC-357 Nr. 3): [outcome] ist `EXECUTED` oder `REJECTED`; die
 * übrigen Felder gelten für `EXECUTED`. [text] ist die Form, in der das Ereignis gespeichert wird.
 */
data class BindingChange(
    val outcome: String,
    val actor: Actor,
    val addedBindingIds: Set<String>,
    val removedBindingIds: Set<String>,
    val changedBindingIds: Set<String>,
    val text: String,
)

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen und zu lesen: der übernommene Stand eines
 * Mandanten, die erfassten Ereignisse, die Ziele, die eine Kennung nennen, die Ziele, die der Vertrag
 * `TargetRemovalParticipant` als entfernt erhielt, und ein Ausfall der Transaktion. Die Mandanten
 * [ContractTenants.A] und [ContractTenants.B] bestehen.
 */
interface OperatorBindingFixture {
    /** Der zuletzt übernommene Stand des Mandanten; vor der ersten Übernahme leer. */
    fun adopted(tenantId: TenantId): List<OperatorBinding>

    /** Die Ereignisse `OPERATOR_BINDING_CHANGE` des Mandanten in der Reihenfolge ihrer Erfassung. */
    fun changes(tenantId: TenantId): List<BindingChange>

    /**
     * Das Ziel [targetId] führt eine wirksame Abbildung, deren Zielkonfiguration [bindingId] nennt, ohne dass ein
     * übernommener Stand diese Bindung führt (`TargetRemovalParticipant.targetsNaming`, SPEC-357 Nr. 2).
     */
    fun nameTarget(tenantId: TenantId, targetId: String, bindingId: String)

    /** Die `targetId`, für die der Vertrag `removed` in der Transaktion einer Übernahme des Mandanten erhielt. */
    fun removedTargets(tenantId: TenantId): List<String>

    /** Die Transaktion der nächsten Übernahme scheitert; die folgende gelingt wieder (SPEC-087). */
    fun failNextAdoption()
}

/** Optionaler Aufbau eigener Quellenprofile für die Prüfung bei der Übernahme (SPEC-357 Nr. 2). */
interface OperatorBindingSourceFixture : OperatorBindingFixture {
    /**
     * Registriert den eigenen Typ [adapterType]. Das lokale Profil lässt `contract-feed:/data` zu.
     * Das Netzwerkprofil nutzt `https://feed.example/data` und benötigt Endpunkt und Secret.
     */
    fun registerSourceType(adapterType: String, usesNetwork: Boolean)
}

/** Aufbau der Szenarien von `OperatorBindingPort`: der Driving Port und die Fixture dahinter. */
class OperatorBindingSubject(val port: OperatorBindingPort, val fixture: OperatorBindingFixture)

/**
 * Szenarien des Driving Ports `OperatorBindingPort` (SPEC-357 Nr. 1 bis Nr. 4, soweit am Port sichtbar); `portId`
 * [PORT_ID]. Die Fixture-Kennung `OBP-SC-nn` zählt die Szenarien des Abschnitts.
 */
object OperatorBindingScenarios {
    const val PORT_ID = "operator-binding"
    private const val MAX_ID = 64
    private const val SEEN = "ohne die Folgen der Entfernung eines Ziels nach SPEC-357 Nr. 4 a) bis i), den Hinweis " +
        "nach SPEC-501 Nr. 10, die Wirkung von singleHolder (Nr. 7), gleichzeitige Übernahmen desselben Werts " +
        "und die Sperre von Quellen- und Zielläufen nach einem Fehler; Träger wave-004-kern beim Anschluss " +
        "der produktiven Übernahme"
    private val unchecked = Actor("any-issuer", "any-person")

    /** Ein Systemkontext mit anderer `principalId` als der Urheber, den das Framework einsetzt. */
    private val systemContext = Actor("system", "provisioning-worker")

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> OperatorBindingSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("OBP-SC-01", SEEN, ::adoptsAndRecordsTheChange),
        ContractCase("OBP-SC-02", SEEN, ::comparesEveryField),
        ContractCase("OBP-SC-03", SEEN, ::checksTheFormOfTheBindingId),
        ContractCase("OBP-SC-04", ::sourceCoverage, ::checksWhatEveryKindNeeds),
        ContractCase("OBP-SC-05", SEEN, ::bindsAValueInOneTenantOnly),
        ContractCase("OBP-SC-06", SEEN, ::requiresTheCompleteList),
        ContractCase("OBP-SC-07", SEEN, ::removesATargetOnlyByItsBindingId),
        ContractCase("OBP-SC-08", SEEN, ::treatsAnUnknownRemovedIdByTheTargetsItNames),
        ContractCase("OBP-SC-09", SEEN, ::keepsTenantsApart),
        ContractCase("OBP-SC-10", SEEN, ::keepsTheStateWhenTheTransactionFails),
        ContractCase("OBP-SC-11", SEEN, ::rejectsBindingOfAnotherTenant),
    )

    private fun source(number: Int, id: String = "src-$number", tenantId: TenantId = A) = OperatorBinding(
        tenantId, id, BindingKind.SOURCE, "csv", location = "/data/$id-$number.csv",
    )

    private fun target(
        number: Int,
        id: String = "tgt-$number",
        targetId: String = "target-$number",
        tenantId: TenantId = A,
    ) = OperatorBinding(
        tenantId, id, BindingKind.TARGET, "contract-target", targetId = targetId,
        endpoints = listOf(Endpoint("https", "host-$number.example", 443)),
        secretRefs = listOf(SecretRef("scope-$number", "secret-$number")),
        technicalAccounts = listOf("account-$number"),
    )

    private fun sourceCoverage(subject: OperatorBindingSubject): String {
        val registration = if (subject.fixture is OperatorBindingSourceFixture) ""
        else "; ohne eigene Quellenprofile, bis der Aufbau OperatorBindingSourceFixture anbietet"
        return "$SEEN$registration; die Identität eines unter einer reservierten Kennung registrierten Adapters " +
            "ist über apply nicht sichtbar (SPEC-358 Nr. 1)"
    }

    private fun OperatorBindingSubject.apply(
        tenantId: TenantId,
        bindings: List<OperatorBinding>,
        removed: List<String> = emptyList(),
        by: Actor? = null,
    ) = port.apply(tenantId, bindings, removed, by)

    /** Der Principal, den eine Übergabe nennt, die [binding] entfernt; ohne ein Ziel braucht sie keinen. */
    private fun removerOf(binding: OperatorBinding) = unchecked.takeIf { binding.kind == BindingKind.TARGET }

    private fun OperatorBindingSubject.executed(tenantId: TenantId = A) =
        fixture.changes(tenantId).filter { it.outcome == "EXECUTED" }

    private fun OperatorBindingSubject.rejected(tenantId: TenantId = A) =
        fixture.changes(tenantId).count { it.outcome == "REJECTED" }

    private fun OperatorBindingSubject.expectInvalid(
        what: String,
        tenantId: TenantId = A,
        removed: List<String> = emptyList(),
        bindings: List<OperatorBinding>,
        by: Actor? = null,
    ) = expectRejected(ErrorCode.OPERATOR_BINDING_INVALID, what, tenantId, removed, bindings, by)

    private fun OperatorBindingSubject.expectActorMissing(
        what: String,
        removed: List<String>,
        bindings: List<OperatorBinding>,
    ) {
        val targets = fixture.removedTargets(A)
        expectRejected(ErrorCode.OPERATOR_BINDING_ACTOR_MISSING, what, A, removed, bindings, null)
        oracle(fixture.removedTargets(A) == targets) { "apply mit $what entfernt ein Ziel" }
    }

    /** Die Abweisung mit [code] lässt den Stand und erfasst genau ein `REJECTED`, das den Code nennt. */
    private fun OperatorBindingSubject.expectRejected(
        code: ErrorCode,
        what: String,
        tenantId: TenantId,
        removed: List<String>,
        bindings: List<OperatorBinding>,
        by: Actor?,
    ) {
        val adoptedBefore = fixture.adopted(tenantId).sortedBy { it.bindingId }
        val before = Triple(adoptedBefore, executed(tenantId).size, rejected(tenantId))
        val failure = runCatching { apply(tenantId, bindings, removed, by) }.exceptionOrNull()
        oracle(failure is BlfException && failure.code == code) {
            "apply mit $what endet mit $failure statt $code"
        }
        val adoptedAfter = fixture.adopted(tenantId).sortedBy { it.bindingId }
        oracle(Triple(adoptedAfter, executed(tenantId).size, rejected(tenantId) - 1) == before) {
            "apply mit $what ändert den Stand, erfasst ein EXECUTED oder erfasst nicht genau ein REJECTED"
        }
        oracle(code.name in fixture.changes(tenantId).last().text) { "das Ereignis zu $what nennt nicht $code" }
        val message = failure?.message.orEmpty()
        oracle(listOf(A, B).filter { it != tenantId }.none { it.value in message }) {
            "die Abweisung von $what nennt einen anderen Mandanten"
        }
    }

    /** Die Übernahme schreibt den Stand und ein Ereignis ohne Pfade, Adressen und Namen von Secrets. */
    private fun adoptsAndRecordsTheChange(subject: OperatorBindingSubject) = with(subject) {
        val source = source(1)
        val target = target(1)
        oracle(fixture.adopted(A).isEmpty()) { "vor der ersten Übernahme ist der Stand nicht leer" }
        apply(A, listOf(source, target))
        oracle(fixture.adopted(A).toSet() == setOf(source, target)) { "der übernommene Stand ist nicht die Liste" }
        val first = executed().single()
        oracle(first.actor == Actor("system", "operator-binding")) { "ohne changedBy ist der Urheber ${first.actor}" }
        oracle(first.addedBindingIds == setOf("src-1", "tgt-1") && first.removedBindingIds.isEmpty()) {
            "das erste Ereignis nennt hinzugefügt ${first.addedBindingIds}, entfernt ${first.removedBindingIds}"
        }
        val secret = target.secretRefs.single()
        val hidden = listOf(source.location!!, target.endpoints.single().host, secret.name, secret.scope)
        oracle(hidden.none { it in first.text }) {
            "das Ereignis nennt einen Pfad, eine Adresse oder einen Namen eines Secrets"
        }
        val moved = target.copy(endpoints = listOf(Endpoint("https", "other.example", 8443)))
        apply(A, listOf(source, moved), by = unchecked)
        val second = executed().last()
        oracle(second.actor == unchecked) { "mit changedBy ist der Urheber ${second.actor} statt $unchecked" }
        oracle(second.changedBindingIds == setOf("tgt-1") && second.addedBindingIds.isEmpty()) {
            "das Ereignis der geänderten Bindung nennt geändert ${second.changedBindingIds}"
        }
        apply(A, listOf(moved), listOf("src-1"))
        oracle(executed().last().removedBindingIds == setOf("src-1") && executed().size == 3) {
            "das Ereignis der entfernten Bindung nennt entfernt ${executed().last().removedBindingIds}"
        }
    }

    /** Gleiche Bindungen je Kennung ändern nichts, auch in anderer Reihenfolge. */
    private fun comparesEveryField(subject: OperatorBindingSubject) = with(subject) {
        val source = source(1)
        val base = target(1).copy(adapterType = "kubernetes")
        val stand = listOf(source, base)
        apply(A, stand)
        val audit = fixture.changes(A).toList()
        apply(A, stand)
        apply(A, stand.reversed())
        oracle(audit.size == 1 && fixture.changes(A) == audit && fixture.adopted(A).toSet() == stand.toSet()) {
            "eine gleiche Liste ändert den Stand oder das Audit"
        }
        val variants = mapOf(
            "adapterType" to base.copy(adapterType = "other-target"),
            "targetId" to base.copy(targetId = "target-other"),
            "endpoints" to base.copy(endpoints = listOf(Endpoint("https", "host-1.example", 444))),
            "secretRefs" to base.copy(secretRefs = listOf(SecretRef("scope-1", "secret-other"))),
            "workloadIdentity" to base.copy(workloadIdentity = "workload-1"),
            "technicalAccounts" to base.copy(technicalAccounts = listOf("account-other")),
            "referenceSecretRefs" to base.copy(referenceSecretRefs = listOf(SecretRef("scope-ref", "secret-ref"))),
            "singleHolder" to base.copy(singleHolder = SingleHolder("User", "DEC-2030-01")),
            "settings" to base.copy(settings = mapOf("setting" to listOf("value"))),
        )
        for ((field, variant) in variants) {
            val count = executed().size
            apply(A, listOf(source, variant))
            oracle(executed().size == count + 1 && executed().last().changedBindingIds == setOf("tgt-1")) {
                "die Änderung von $field ist keine Änderung der Bindung"
            }
            oracle(fixture.adopted(A).toSet() == setOf(source, variant)) {
                "der Stand nach der Änderung von $field weicht ab"
            }
            apply(A, listOf(source, base))
        }
        val count = executed().size
        apply(A, listOf(source.copy(location = "/data/other.csv"), base))
        oracle(executed().size == count + 1) { "die Änderung von location ist keine Änderung der Bindung" }
    }

    /** `bindingId` hat 1 bis 64 Zeichen `[A-Za-z0-9_-]` und ist je Mandant eindeutig. */
    private fun checksTheFormOfTheBindingId(subject: OperatorBindingSubject) = with(subject) {
        val kept = source(0)
        apply(A, listOf(kept))
        val invalid = listOf("", "a".repeat(MAX_ID + 1), "a.b", "a b", "ä", "a/b", "a:b")
        for ((index, id) in invalid.withIndex()) {
            expectInvalid("bindingId '${id.take(8)}…'", bindings = listOf(kept, source(index + 1, id)))
        }
        expectInvalid("zweimal derselben bindingId", bindings = listOf(kept, source(1, "same"), source(2, "same")))
        val valid = listOf("a", "a".repeat(MAX_ID), "Az09_-", "9")
        val stand = valid.withIndex().map { (index, id) -> source(index + 10, id) }
        apply(A, listOf(kept) + stand)
        oracle(fixture.adopted(A).map { it.bindingId }.toSet() == setOf("src-0") + valid) {
            "eine bindingId mit 1 oder 64 Zeichen aus allen erlaubten Zeichenarten wird abgewiesen"
        }
    }

    /** Eine Quelle nennt `location`, ein Ziel `targetId` und einen Endpunkt; die Verweise zählen allein beim Ziel. */
    private fun checksWhatEveryKindNeeds(subject: OperatorBindingSubject) = with(subject) {
        val invalid = mapOf(
            "Quelle ohne location" to listOf(source(1).copy(location = null)),
            "CSV-Quelle mit relativem Pfad" to listOf(source(1).copy(location = "data/source.csv")),
            "Ziel ohne targetId" to listOf(target(1).copy(targetId = null)),
            "Ziel ohne Endpunkt" to listOf(target(1).copy(endpoints = emptyList())),
            "zwei Bindungen mit derselben targetId" to listOf(target(1), target(2, targetId = "target-1")),
            "Quelle mit referenceSecretRefs" to
                listOf(source(1).copy(referenceSecretRefs = listOf(SecretRef("s", "n")))),
            "referenceSecretRefs gleich einer secretRef" to
                listOf(target(1).copy(referenceSecretRefs = target(1).secretRefs)),
        )
        for ((what, list) in invalid) expectInvalid(what, bindings = list)
        val bare = target(2).copy(secretRefs = emptyList(), technicalAccounts = emptyList())
        val csv = source(1)
        val successFactors = source(3).copy(
            adapterType = "successfactors",
            location = "https://sf.example/company",
            endpoints = listOf(Endpoint("https", "sf.example", 443)),
            secretRefs = listOf(SecretRef("sf", "source-key")),
            settings = mapOf(
                "companyId" to listOf("company"), "clientId" to listOf("client"),
                "technicalUserId" to listOf("technical-user"),
            ),
        )
        val stand = listOf(csv, bare, successFactors)
        apply(A, stand)
        oracle(fixture.adopted(A).toSet() == stand.toSet()) {
            "CSV, SuccessFactors und das Ziel ohne Secrets werden nicht gemeinsam übernommen"
        }
        val others = listOf(csv, bare)
        checkNetworkSource(successFactors, others)
        checkSuccessFactorsLocation(successFactors, others)
        checkOwnSourceTypes(stand)
    }

    private fun OperatorBindingSubject.checkNetworkSource(
        network: OperatorBinding,
        others: List<OperatorBinding>,
    ) {
        expectInvalid("${network.adapterType} ohne Endpunkt", bindings = others + network.copy(endpoints = emptyList()))
        expectInvalid(
            "${network.adapterType} ohne secretRef",
            bindings = others + network.copy(secretRefs = emptyList()),
        )
    }

    private fun OperatorBindingSubject.checkSuccessFactorsLocation(
        source: OperatorBinding,
        others: List<OperatorBinding>,
    ) {
        val malformed = mapOf(
            "lokalem Pfad" to "/data/source.csv",
            "HTTP" to "http://sf.example/company",
            "großgeschriebenem Host" to "https://SF.example/company",
            "leerem Port" to "https://sf.example:/company",
            "fehlender companyId" to "https://sf.example/",
            "zusätzlichem Pfadsegment" to "https://sf.example/company/extra",
        )
        for ((what, location) in malformed) {
            expectInvalid("SuccessFactors mit $what", bindings = others + source.copy(location = location))
        }
    }

    private fun OperatorBindingSubject.checkOwnSourceTypes(stand: List<OperatorBinding>) {
        val registration = fixture as? OperatorBindingSourceFixture ?: return
        val local = source(4).copy(adapterType = "contract-local", location = "contract-feed:/data")
        val network = source(5).copy(
            adapterType = "contract-network",
            location = "https://feed.example/data",
            endpoints = listOf(Endpoint("https", "feed.example", 443)),
            secretRefs = listOf(SecretRef("feed", "source-key")),
        )
        registration.registerSourceType(local.adapterType, usesNetwork = false)
        registration.registerSourceType(network.adapterType, usesNetwork = true)
        val extended = stand + local + network
        apply(A, extended)
        oracle(fixture.adopted(A).toSet() == extended.toSet()) { "die eigenen Quellenprofile fehlen im Stand" }
        checkNetworkSource(network, stand + local)
    }

    private class Claim(
        val name: String,
        val holder: (TenantId, String, Int) -> OperatorBinding,
        val rival: (TenantId, String, Int) -> OperatorBinding = holder,
    )

    private fun withTarget(tenantId: TenantId, id: String, change: (OperatorBinding) -> OperatorBinding) =
        change(target(1, id, "target-$id", tenantId).copy(secretRefs = emptyList(), technicalAccounts = emptyList()))

    private fun secretTarget(tenantId: TenantId, id: String, value: Int) =
        withTarget(tenantId, id) { it.copy(secretRefs = listOf(SecretRef("shared", "secret-$value"))) }

    private fun referenceTarget(tenantId: TenantId, id: String, value: Int) =
        withTarget(tenantId, id) { it.copy(referenceSecretRefs = listOf(SecretRef("shared", "secret-$value"))) }

    private val claims = listOf(
        Claim("secretRef", ::secretTarget),
        Claim("workloadIdentity", { tenant, id, value ->
            withTarget(tenant, id) { it.copy(workloadIdentity = "workload-$value") }
        }),
        Claim("location", { tenant, id, value -> source(value, id, tenant).copy(location = "/shared/$value.csv") }),
        Claim("referenceSecretRef", ::secretTarget, ::referenceTarget),
        Claim("referenceSecretRef eines anderen Mandanten", ::referenceTarget, ::secretTarget),
    )

    /**
     * Jede `SecretRef`, `workloadIdentity` und `location` ist in höchstens einem Mandanten gebunden, auch als
     * `referenceSecretRefs`; die Abweisung nennt den anderen Mandanten nicht. Eine abgewiesene Übergabe belegt nichts,
     * eine entfernte Bindung gibt ihren Wert frei.
     */
    private fun bindsAValueInOneTenantOnly(subject: OperatorBindingSubject) = with(subject) {
        for (claim in claims) {
            val held = claim.holder(A, "a-1", 1)
            apply(A, listOf(held))
            expectInvalid("${claim.name} eines anderen Mandanten", B, bindings = listOf(claim.rival(B, "b-1", 1)))
            expectInvalid(
                "${claim.name} mit zweimal derselben bindingId", B,
                bindings = listOf(claim.holder(B, "b-2", 2), claim.holder(B, "b-2", 3)),
            )
            apply(A, listOf(held, claim.holder(A, "a-2", 2)))
            oracle(fixture.adopted(A).size == 2) { "${claim.name}: eine abgewiesene Übergabe belegt einen Wert" }
            apply(A, listOf(claim.holder(A, "a-2", 2)), listOf("a-1"), removerOf(held))
            val freed = claim.rival(B, "b-1", 1)
            apply(B, listOf(freed))
            oracle(fixture.adopted(B) == listOf(freed)) {
                "${claim.name}: eine entfernte Bindung gibt ihren Wert nicht frei"
            }
            apply(B, emptyList(), listOf("b-1"), removerOf(freed))
            apply(A, emptyList(), listOf("a-2"), removerOf(held))
        }
    }

    /** Der Stand ist die vollständige Liste: Eine Bindung weder in `bindings` noch in `removedBindingIds` fehlt. */
    private fun requiresTheCompleteList(subject: OperatorBindingSubject) = with(subject) {
        val source = source(1)
        val target = target(1)
        apply(A, listOf(source, target))
        expectInvalid("einer ausgelassenen Bindung", bindings = listOf(source))
        expectInvalid(
            "einer Kennung in bindings und removedBindingIds", removed = listOf("tgt-1"),
            bindings = listOf(source, target),
        )
        apply(A, listOf(source), listOf("tgt-1"), unchecked)
        oracle(fixture.adopted(A) == listOf(source)) { "die ausdrücklich entfernte Bindung bleibt im Stand" }
        apply(A, listOf(target), listOf("src-1"))
        oracle(fixture.adopted(A) == listOf(target)) { "die ausdrücklich entfernte Quelle bleibt im Stand" }
        oracle(fixture.removedTargets(A) == listOf("target-1")) {
            "der Vertrag der Entfernung erhielt ${fixture.removedTargets(A)} statt allein target-1"
        }
    }

    /** Ein Ziel entfällt nur mit der Kennung seiner Bindung in `removedBindingIds`; ein Ersatz entfernt es nicht. */
    private fun removesATargetOnlyByItsBindingId(subject: OperatorBindingSubject) = with(subject) {
        val first = target(1)
        val second = target(2)
        apply(A, listOf(source(1), first, second))
        oracle(fixture.removedTargets(A).isEmpty()) { "die erste Übernahme entfernt ein Ziel" }
        apply(A, listOf(first, second), listOf("src-1"))
        oracle(fixture.removedTargets(A).isEmpty()) { "das Entfernen einer Quelle entfernt ein Ziel" }
        val replacement = target(3, "tgt-1b", "target-1")
        apply(A, listOf(replacement, second), listOf("tgt-1"))
        oracle(fixture.removedTargets(A).isEmpty()) { "ein Ersatz mit derselben targetId entfernt das Ziel" }
        val change = executed().last()
        oracle(change.removedBindingIds == setOf("tgt-1") && change.addedBindingIds == setOf("tgt-1b")) {
            "das Ereignis des Ersatzes nennt entfernt ${change.removedBindingIds}, neu ${change.addedBindingIds}"
        }
        apply(A, listOf(replacement), listOf("tgt-2"), unchecked)
        oracle(fixture.removedTargets(A) == listOf("target-2")) {
            "das Entfernen der Zielbindung nennt ${fixture.removedTargets(A)} statt target-2"
        }
        oracle(fixture.adopted(A) == listOf(replacement)) { "der Stand nach dem Entfernen weicht ab" }
        refusesARemovalWithoutAnActor(replacement)
        namesOnlyAnActingPrincipal()
    }

    /**
     * Entfernt die Übergabe Ziele ohne handelnden Principal, wird auch die übrige Liste nicht übernommen, und ein
     * anderer Mandant kann ihre neue `SecretRef` binden; mit Principal gelingt dieselbe Übergabe danach.
     */
    private fun OperatorBindingSubject.refusesARemovalWithoutAnActor(changing: OperatorBinding) {
        val gone = listOf(target(11), target(12))
        apply(A, gone + changing)
        val added = target(13)
        val list = listOf(changing.copy(technicalAccounts = listOf("account-other")), added)
        val removed = gone.map { it.bindingId }
        expectActorMissing("Entfernen zweier Ziele ohne changedBy", removed, list)

        val inOther = source(14, tenantId = B).copy(secretRefs = added.secretRefs)
        apply(B, listOf(inOther))
        oracle(fixture.adopted(B) == listOf(inOther)) { "die abgewiesene Übergabe belegt eine SecretRef" }
        apply(B, emptyList(), listOf(inOther.bindingId))

        apply(A, list, removed, unchecked)
        oracle(fixture.adopted(A).toSet() == list.toSet()) { "dieselbe Übergabe mit changedBy gelingt nicht" }
        oracle(fixture.removedTargets(A).toSet() == setOf("target-2", "target-11", "target-12")) {
            "das Entfernen mit changedBy nennt ${fixture.removedTargets(A)}"
        }
        oracle(executed().last().actor == unchecked) { "das Entfernen nennt ${executed().last().actor}" }
    }

    /** Ein Aussteller `system` steht weder bei `EXECUTED` noch bei `REJECTED` im Ereignis, ein Principal in beiden. */
    private fun OperatorBindingSubject.namesOnlyAnActingPrincipal() {
        val operator = Actor("system", "operator-binding")
        val stand = fixture.adopted(A)
        apply(A, stand + source(15), by = systemContext)
        val change = executed().last()
        oracle(change.actor == operator && systemContext.principalId !in change.text) {
            "die Übernahme mit changedBy $systemContext nennt ${change.actor}"
        }
        for ((given, expected) in mapOf(systemContext to operator, unchecked to unchecked)) {
            expectInvalid("einer ausgelassenen Bindung und changedBy $given", bindings = stand, by = given)
            val rejection = fixture.changes(A).last()
            oracle(rejection.actor == expected) { "die Abweisung mit changedBy $given nennt ${rejection.actor}" }
        }
    }

    /** Eine Kennung ohne Stand entfernt allein die Ziele, die sie nennen, und ohne Ziel hat sie keine Wirkung. */
    private fun treatsAnUnknownRemovedIdByTheTargetsItNames(subject: OperatorBindingSubject) = with(subject) {
        val source = source(1)
        apply(A, listOf(source))
        val count = executed().size
        apply(A, listOf(source), listOf("gone"))
        oracle(executed().size == count && fixture.removedTargets(A).isEmpty()) {
            "eine Kennung ohne Stand und ohne Ziel, das sie nennt, hat eine Wirkung"
        }
        val targetsWithSameBinding = setOf("target-7", "target-6")
        targetsWithSameBinding.forEach { fixture.nameTarget(A, it, "shared") }
        expectActorMissing("Kennung ohne Stand, die Ziele nennen, ohne changedBy", listOf("shared"), listOf(source))
        apply(A, listOf(source), listOf("shared"), unchecked)
        val removed = fixture.removedTargets(A)
        oracle(removed.size == targetsWithSameBinding.size && removed.toSet() == targetsWithSameBinding) {
            "die wirksame Kennung ohne Stand entfernt nicht alle Ziele, die sie nennen"
        }
        oracle(executed().size == count + 1 && executed().last().removedBindingIds == setOf("shared")) {
            "das Ereignis der gemeinsamen Entfernung führt nicht genau die wirksame Kennung"
        }

        fixture.nameTarget(A, "target-9", "gone")
        fixture.nameTarget(A, "target-8", "gone-2")
        val replacement = target(8)
        apply(A, listOf(source, replacement), listOf("gone", "gone-2"), unchecked)
        val allRemoved = fixture.removedTargets(A)
        val expected = targetsWithSameBinding + "target-9"
        oracle(allRemoved.size == expected.size && allRemoved.toSet() == expected) {
            "die gemischte Übernahme entfernt nicht allein das noch nicht ersetzte Ziel"
        }
        val mixed = executed().last()
        oracle(executed().size == count + 2 && mixed.addedBindingIds == setOf(replacement.bindingId) &&
            mixed.removedBindingIds == setOf("gone") && mixed.changedBindingIds.isEmpty()
        ) { "das Ereignis nennt hinzugefügt ${mixed.addedBindingIds} und entfernt ${mixed.removedBindingIds}" }
    }

    private fun keepsTenantsApart(subject: OperatorBindingSubject) = with(subject) {
        apply(A, listOf(source(1, "shared-id")))
        apply(B, listOf(source(2, "shared-id", B)))
        oracle(fixture.adopted(A).single().location != fixture.adopted(B).single().location) {
            "dieselbe bindingId in zwei Mandanten führt dieselbe Bindung"
        }
        apply(A, emptyList(), listOf("shared-id"))
        oracle(fixture.adopted(A).isEmpty() && fixture.adopted(B).size == 1) {
            "das Entfernen in A berührt den Stand von B"
        }
        oracle(executed(B).size == 1 && executed(A).size == 2) {
            "ein Ereignis steht in der Kette eines anderen Mandanten"
        }
    }

    /** Eine fremde Mandantenkennung weist die gesamte Liste ab und bleibt aus Fehler und Ereignis. */
    private fun rejectsBindingOfAnotherTenant(subject: OperatorBindingSubject) = with(subject) {
        val retained = source(1)
        val removedOnlyOnSuccess = target(4)
        val stand = listOf(retained, removedOnlyOnSuccess)
        val foreignStand = source(2, tenantId = B)
        apply(A, stand)
        apply(B, listOf(foreignStand))
        val priorChanges = fixture.changes(B)
        val priorRemovals = fixture.removedTargets(A) to fixture.removedTargets(B)
        val replacement = retained.copy(location = "/data/replacement.csv")
        val supplied = listOf(replacement, source(3, tenantId = B))
        expectInvalid(
            "eine Bindung mit abweichender tenantId",
            removed = listOf(removedOnlyOnSuccess.bindingId),
            bindings = supplied,
        )
        val actualStand = fixture.adopted(A).sortedBy { it.bindingId }
        oracle(actualStand == stand.sortedBy { it.bindingId } && fixture.adopted(B) == listOf(foreignStand)) {
            "die abgewiesene Übergabe hat einen Bindungsstand geändert"
        }
        val observedRemovals = fixture.removedTargets(A) to fixture.removedTargets(B)
        oracle(fixture.changes(B) == priorChanges && observedRemovals == priorRemovals) {
            "die abgewiesene Übergabe hat die fremde Ereigniskette oder die Zielentfernungen geändert"
        }
        oracle(B.value !in fixture.changes(A).last().text) { "das Abweisungsereignis nennt den anderen Mandanten" }
    }

    /** Die fehlgeschlagene Übernahme lässt Stand, Ereignisse, Zielentfernungen und Belegungen unverändert. */
    private fun keepsTheStateWhenTheTransactionFails(subject: OperatorBindingSubject) = with(subject) {
        fixture.failNextAdoption()
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "erste Übergabe mit scheiternder Transaktion") {
            apply(A, listOf(source(1)))
        }
        oracle(fixture.adopted(A).isEmpty() && fixture.changes(A).isEmpty() && fixture.removedTargets(A).isEmpty()) {
            "die gescheiterte Übernahme hinterlässt Stand, Ereignis oder Zielentfernung"
        }
        val inOther = source(1, tenantId = B)
        apply(B, listOf(inOther))
        oracle(fixture.adopted(B) == listOf(inOther)) {
            "die gescheiterte Übernahme hält einen Wert gegen einen anderen Mandanten"
        }
        keepsExistingStateOnFailure(inOther)
    }

    private fun OperatorBindingSubject.keepsExistingStateOnFailure(inOther: OperatorBinding) {
        val retained = source(2)
        val replacing = retained.copy(location = "/data/replacement.csv")
        val removed = target(3)
        val original = setOf(retained, removed)
        apply(A, original.toList())
        val previousEvents = fixture.changes(A).toList()
        val previousRemovals = fixture.removedTargets(A).toList()
        fixture.failNextAdoption()
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "Änderung und Zielentfernung mit scheiternder Transaktion") {
            apply(A, listOf(replacing), listOf(removed.bindingId), unchecked)
        }
        oracle(
            fixture.adopted(A).toSet() == original && fixture.changes(A) == previousEvents &&
                fixture.removedTargets(A) == previousRemovals,
        ) { "der Fehlschreiber ändert Bindungen, Audit oder Zielentfernungen" }

        val rival = source(4, tenantId = B)
        expectCode(ErrorCode.OPERATOR_BINDING_INVALID, "Belegung des weiterhin in A gebundenen Orts") {
            apply(B, listOf(inOther, rival.copy(location = retained.location)))
        }
        val available = rival.copy(location = replacing.location)
        apply(B, listOf(inOther, available))
        oracle(fixture.adopted(B).toSet() == setOf(inOther, available)) {
            "der Fehlschreiber belegt den neuen Ort"
        }
        apply(B, listOf(inOther), listOf(available.bindingId))

        apply(A, listOf(replacing), listOf(removed.bindingId), unchecked)
        val expectedRemovals = previousRemovals + removed.targetId
        oracle(fixture.adopted(A) == listOf(replacing) && fixture.removedTargets(A) == expectedRemovals) {
            "die Wiederholung übernimmt die Bindung oder Zielentfernung nicht"
        }
        oracle(
            fixture.changes(A).size == previousEvents.size + 1 &&
                executed().last().removedBindingIds == setOf(removed.bindingId),
        ) { "das Ereignis der Wiederholung fehlt oder nennt die entfernte Zielbindung nicht" }
    }
}
