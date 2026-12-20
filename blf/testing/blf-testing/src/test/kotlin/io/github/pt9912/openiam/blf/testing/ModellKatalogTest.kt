package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT_LINK
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.OBJECT_ID
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.PARENT
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.TYPE
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Modellpakete im Katalog mit der Policy als Compiler und Quelle der Entscheidungen:
 * Prüfung beim Einreichen, Integrität beim Laden und deren Audit `LOADED`, Reihenfolge der Abweisungen bei der
 * Aktivierung. Jeder Fall läuft in einem eigenen Mandanten einer frischen [ModellWelt].
 */
class ModellKatalogTest {
    private val welt = ModellWelt()
    private val keys = Freigabe()
    private val scope = welt.tenant(keys)
    private val context = welt.context(scope)

    /**
     * Nach dem Entfernen bleibt der Modellstand des anderen Mandanten aktiv. Die Löschung ist wiederholbar;
     * der gelöschte Stand ist überholt. Der nächste Stand lässt sich mit der Erstellerunterschrift einreichen und
     * mit der Freigabe aktivieren.
     *
     * @spec SPEC-382 Nr. 1 g) Festlegungen eines Mandanten entfernen
     * @spec SPEC-384 Nr. 6 b) Modellübergabe ohne aktiven Stand
     * @spec SPEC-041 g) (3) Reihenfolge der Modellstände
     */
    @Test
    fun `Modell loeschen wahrt Mandantengrenze und hoechste Aktivierungssequenz`() {
        val other = welt.tenant(keys)
        val active = welt.install(scope, keys, packageBytes("alt", allowSubmit = true))
        val kept = welt.install(other, keys, packageBytes("anderer"))
        welt.policy.deleteTenant(scope.tenantId)
        welt.policy.deleteTenant(scope.tenantId)
        assertNull(welt.active(scope))
        assertEquals(kept, welt.active(other))
        val failure = assertThrows<BlfException> {
            welt.catalog.activate(context, active.packageId, active.version, active.digest)
        }
        assertEquals(ErrorCode.RULE_PACKAGE_SUPERSEDED, failure.code)
        val bytes = packageBytes("neu")
        val draft = welt.catalog.submit(context, bytes, keys.nachweis(scope.tenantId, bytes, freigabe = false)).stand
        rejected(ErrorCode.RULE_PACKAGE_NOT_APPROVED) {
            welt.catalog.activate(context, draft.packageId, draft.version, draft.digest)
        }
        assertNull(welt.active(scope))
        assertEquals(draft, welt.install(scope, keys, bytes))
        assertEquals(draft, welt.active(scope))
    }

    /**
     * Ersetzt die Quittung des aktiven Stands ihren Inhalt, liefert das Lesen eines Objekts `POLICY_UNAVAILABLE` statt
     * einer Entscheidung ohne Modell und schreibt genau ein Audit `LOADED` mit der Korrelation des Aufrufs, dem Akteur
     * `system`/`catalog`, dem Grund `RULE_PACKAGE_INTEGRITY_FAILED` und dem Digest; der aktive Stand bleibt. Scheitert
     * dieses Audit, ist das Lesen `PERSISTENCE_UNAVAILABLE` und kein zweites `LOADED` steht in der Kette.
     *
     * @spec SPEC-041 i)
     */
    @Test
    fun `ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit`() {
        welt.seed(scope)
        val active = welt.install(scope, keys, packageBytes("kaputter-stand"))
        val caller = context.copy(permissions = setOf("read"), correlationId = UUID.randomUUID().toString())
        welt.allowlist.apply(scope, Freigabe().eintraege)
        assertEquals(active, welt.active(scope))
        welt.changeReceipt(scope, active, "content") { "{}" }
        rejected(ErrorCode.POLICY_UNAVAILABLE) { welt.objectPort.get(caller, TYPE, OBJECT_ID) }
        val loaded = welt.events(scope).single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(caller.correlationId, loaded.correlationId)
        assertEquals(Actor("system", "catalog"), loaded.actor)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, loaded.reasonCode)
        assertEquals(active.digest, loaded.ruleApproval?.digest)
        assertEquals(active.digest, welt.storedActiveDigest(scope))
        assertNull(loaded.ruleApproval?.author)
        welt.scheitertAuditBei = { if (it.outcome == "REJECTED") TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) else null }
        rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { welt.objectPort.get(caller, TYPE, OBJECT_ID) }
        welt.scheitertAuditBei = null
        assertEquals(1, welt.events(scope).count { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
    }

    /**
     * Ein Autorenentwurf ohne Freigabe besteht `check` mit allen Prüffällen. Nach dem Austausch der Signatur des
     * Erstellers in seiner Quittung ist `check` `RejectedModelLoad` mit `RULE_PACKAGE_INTEGRITY_FAILED` und dem Digest
     * des Entwurfs, bevor ein Prüffall ausgewertet wird; ein aktives Modell gibt es nicht.
     *
     * @spec SPEC-041 d)
     */
    @Test
    fun `Compiler prueft historische Signaturen eines reinen Autorenentwurfs vor der Auswertung`() {
        val bytes = packageBytes("autorenentwurf")
        val approval = keys.nachweis(scope.tenantId, bytes, freigabe = false)
        val stand = welt.catalog.submit(context, bytes, approval).stand
        val ref = PackageRef(stand.packageId, stand.version, stand.digest)
        assertTrue(welt.unit.execute(scope) { welt.policy.check(it, scope, ref) }!!.testResults.all { it.passed })
        val signature = checkNotNull(approval.author).signature
        welt.changeReceipt(scope, stand, "signatures") { it.replace(signature, "AA==") }
        val denied = assertThrows<RejectedModelLoad> { welt.unit.execute(scope) { welt.policy.check(it, scope, ref) } }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, denied.code)
        assertEquals(ref.digest, denied.stand.digest)
        assertNull(welt.active(scope))
    }

    /**
     * Ersetzt der Geltungsraum der gespeicherten Signaturen den Mandanten, ist `decide` `FAILED` mit
     * `POLICY_UNAVAILABLE` und dem abgewiesenen Stand. Objektlesen und Schemaliste sind je `POLICY_UNAVAILABLE` und
     * schreiben je ein Audit `LOADED` mit dem Grund `RULE_PACKAGE_SCOPE_MISMATCH` und ihrer Korrelation; der aktive
     * Digest bleibt.
     *
     * @spec SPEC-041 e)
     * @spec SPEC-041 i)
     */
    @Test
    fun `ein fremder gespeicherter Nachweis behaelt seinen Ladegrund im Audit`() {
        welt.seed(scope)
        val active = welt.install(scope, keys, packageBytes("fremder-nachweis"))
        welt.changeReceipt(scope, active, "signatures") {
            it.replace(tenantFragment(scope.tenantId.value), tenantFragment("fremder-mandant"))
        }
        val decision = welt.unit.execute(scope) { tx ->
            val view = welt.policyData.view(tx, scope, null)
            welt.policy.decide(view, PolicyRequest(scope.tenantId, "object.read",
                Subject(Principal(context.issuer, context.principalId, context.principalType), emptySet()),
                null, Resource(ResourceKind.OBJECT, TYPE, OBJECT_ID)))
        }
        assertEquals(Outcome.FAILED, decision.outcome)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, decision.code)
        assertEquals(active.digest, decision.rejectedStand?.digest)
        val caller = context.copy(correlationId = UUID.randomUUID().toString())
        rejected(ErrorCode.POLICY_UNAVAILABLE) { welt.objectPort.get(caller, TYPE, OBJECT_ID) }
        val loaded = welt.events(scope).single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH.name, loaded.reasonCode)
        assertEquals(caller.correlationId, loaded.correlationId)
        val schemaCaller = caller.copy(correlationId = UUID.randomUUID().toString())
        rejected(ErrorCode.POLICY_UNAVAILABLE) { welt.schemaQueries.listTypes(schemaCaller) }
        val loadAudits = welt.events(scope).filter { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(listOf(caller.correlationId, schemaCaller.correlationId), loadAudits.map { it.correlationId })
        assertEquals(listOf(loaded.ruleApproval, loaded.ruleApproval), loadAudits.map { it.ruleApproval })
        assertEquals(active.digest, welt.storedActiveDigest(scope))
    }

    /**
     * Die Aktivierung prüft Identität und Erlaubnis vor den Feldern: ohne Recht `ACCESS_DENIED`, mit
     * Identität `IDENTITY_CONTEXT_MISMATCH`, mit Recht und ungültigen Feldern `SCHEMA_VALIDATION_FAILED`, mit
     * unbekannter Version `RULE_PACKAGE_INTEGRITY_FAILED`. Ein Nachweis mit ungültiger Fassung der Freigaberegel ist
     * `SCHEMA_VALIDATION_FAILED` mit einem Audit `RECEIVED` und seinem Digest; das aktive Modell bleibt.
     *
     * @spec SPEC-041 g) (4)
     * @spec SPEC-384 Nr. 6 c)
     */
    @Test
    fun `Aktivierungsform wird erst nach Mandant Identitaet und regulaerer Erlaubnis offengelegt`() {
        val adminModel = welt.install(scope, keys, packageBytes("administration", allowSubmit = true))
        rejected(ErrorCode.ACCESS_DENIED) { welt.catalog.activate(context, "??", "??", "??") }
        val claimed = context.copy(identityId = UUID.randomUUID().toString())
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { welt.catalog.activate(claimed, "??", "??", "??") }
        val permitted = context.copy(permissions = setOf("submit"))
        rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) { welt.catalog.activate(permitted, "??", "??", "??") }
        rejected(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
            welt.catalog.activate(context, adminModel.packageId, "unbekannt", adminModel.digest)
        }
        val invalid = packageBytes("falscher-nachweis")
        val bad = keys.nachweis(scope.tenantId, invalid).copy(approvalPolicyVersion = "kein gültiger Nachweis")
        rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) { welt.catalog.submit(context, invalid, bad) }
        val received = welt.events(scope).single { it.reasonCode == ErrorCode.SCHEMA_VALIDATION_FAILED.name }
        assertEquals(RuleApprovalTransition.RECEIVED, received.ruleApproval?.transition)
        assertEquals(bad.digest, received.ruleApproval?.digest)
        assertEquals(adminModel, welt.active(scope))
    }

    /**
     * Prüffälle mit `10000.00` oder `0.001` in `amount` und in `amounts`, beide registriert mit
     * `@Decimal(precision = 6, scale = 2)`: `checkCandidate` nennt genau einen Inhaltsfehler mit dem Feldpfad des
     * Werts, in der Liste des Elements, und `submit` ist `RULE_PACKAGE_REJECTED`.
     *
     * @spec SPEC-384 Nr. 4 e)
     */
    @Test
    fun `signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein`() {
        welt.install(scope, keys, Beispiele.numericModel())
        val invalid = listOf(
            Beispiele.numericModel(deniedAmount = "10000.00") to "amount",
            Beispiele.numericModel(deniedAmount = "0.001") to "amount",
            Beispiele.numericModel(deniedAmounts = listOf("10000.00")) to "amounts[0]",
            Beispiele.numericModel(deniedAmounts = listOf("0.001")) to "amounts[0]",
        )
        for ((bytes, attribute) in invalid) {
            val path = "$.policyModel.testCases[1].state.objects[0].attributes.$attribute"
            assertEquals(path, checkCandidate(bytes).contentErrors.single().fieldPath)
            rejected(ErrorCode.RULE_PACKAGE_REJECTED) { welt.submit(scope, keys, bytes) }
        }
    }

    /**
     * Eine Relationsregel ohne `target` und mit leerem `target`: `checkCandidate` nennt genau den Inhaltsfehler
     * `POLICY_RELATION_TARGET_MISSING` mit Regel und Feldpfad, und `submit` weist mit demselben Code ab, Regel und Pfad
     * in der Meldung.
     *
     * @spec SPEC-384 Nr. 3
     */
    @Test
    fun `fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad`() {
        for (target in listOf(null, emptyMap<String, Any>())) {
            val bytes = Beispiele.incompleteTarget(target)
            val code = ErrorCode.POLICY_RELATION_TARGET_MISSING
            val path = "$.policyModel.rules[0].target"
            assertEquals(listOf(ModelContentError(code, "incomplete", path)), checkCandidate(bytes).contentErrors)
            val failure = assertThrows<BlfException> { welt.submit(scope, keys, bytes) }
            assertEquals(code, failure.code)
            assertTrue(failure.message.orEmpty().contains("incomplete $path"))
        }
    }

    /**
     * Eine Übergabe mit zwei Inhaltsfehlern, `POLICY_RELATION_TARGET_MISSING` an einer Relationsregel ohne `target`
     * und `RULE_PACKAGE_REJECTED` an einer unbekannten Aktion, weist mit dem Code des ersten Eintrags von
     * `contentErrors` ab, geordnet nach `ruleId`: mit `a_ziel` vor `b_aktion` das fehlende Ziel, mit `a_aktion` vor
     * `b_ziel` die Aktion; die Meldung nennt `ruleId` und Feldpfad dieses Eintrags.
     *
     * @spec SPEC-384 Nr. 5
     */
    @Test
    fun `Uebergabe mit mehreren Inhaltsfehlern weist mit dem Code des ersten ab`() {
        val missing = ErrorCode.POLICY_RELATION_TARGET_MISSING
        val target = "$.policyModel.rules[0].target"
        val action = "$.policyModel.rules[1].actions[0]"
        for ((bytes, first) in listOf(
            Beispiele.zweiVerstoesse("a_ziel", "b_aktion") to ModelContentError(missing, "a_ziel", target),
            Beispiele.zweiVerstoesse("b_ziel", "a_aktion") to
                ModelContentError(ErrorCode.RULE_PACKAGE_REJECTED, "a_aktion", action),
        )) {
            assertEquals(2, checkCandidate(bytes).contentErrors.size)
            assertEquals(first, checkCandidate(bytes).contentErrors.first())
            val failure = assertThrows<BlfException> { welt.submit(scope, keys, bytes) }
            assertEquals(first.code, failure.code)
            assertTrue(failure.message.orEmpty().contains("${first.ruleId} ${first.fieldPath}"), failure.message)
        }
    }

    /**
     * Nennt der Bericht von `check` bei der Aktivierung eines entgegengenommenen Stands zwei Inhaltsfehler, weist die
     * Aktivierung mit dem Code des ersten ab, und der aktive Stand bleibt. Beide Berichte sind geordnet, einmal steht der fehlende Zielweg vorn, einmal
     * die abgewiesene Aktion. Ohne Inhaltsfehler aktiviert derselbe Aufruf den Stand.
     *
     * @spec SPEC-384 Nr. 5
     * @spec SPEC-387 Nr. 10 c)
     */
    @Test
    fun `Aktivierung mit mehreren Inhaltsfehlern weist mit dem Code des ersten ab`() {
        val active = welt.install(scope, keys, packageBytes("vorher"))
        val stand = welt.submit(scope, keys, packageBytes("nachher"))
        val missing = ErrorCode.POLICY_RELATION_TARGET_MISSING
        val rejected = ErrorCode.RULE_PACKAGE_REJECTED
        for (errors in listOf(
            listOf(
                ModelContentError(missing, "a_ziel", "$.policyModel.rules[0].target"),
                ModelContentError(rejected, "b_aktion", "$.policyModel.rules[1].actions[0]"),
            ),
            listOf(
                ModelContentError(rejected, "a_aktion", "$.policyModel.rules[0].actions[0]"),
                ModelContentError(missing, "b_ziel", "$.policyModel.rules[1].target"),
            ),
        )) {
            welt.inhaltsfehlerBeiCheck = errors
            val failure = assertThrows<BlfException> {
                welt.catalog.activate(context, stand.packageId, stand.version, stand.digest)
            }
            assertEquals(errors.first().code, failure.code)
            assertTrue(failure.message.orEmpty().contains("${errors.first().ruleId} ${errors.first().fieldPath}"))
            assertEquals(active, welt.active(scope))
        }
        welt.inhaltsfehlerBeiCheck = null
        welt.catalog.activate(context, stand.packageId, stand.version, stand.digest)
        assertEquals(stand, welt.active(scope))
    }

    /**
     * Scheitert beim Laden des entgegengenommenen Modellstands für den Compiler das Lesen seines Lebenszyklus mit
     * `PERSISTENCE_UNAVAILABLE`, ist das keine Prüfung beim Laden. Die Aktivierung weist mit diesem Code ab, das
     * Ereignis `REJECTED` nennt den Aufrufer und diesen Code, kein Audit `LOADED` entsteht, und das aktive Modell
     * bleibt. Kontrolle: Ein ersetzter Inhalt des Stands ist die Prüfung beim Laden und steht als `LOADED` mit dem
     * Akteur `system`/`catalog` im Audit.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-041 h)
     */
    @Test
    fun `ein Lesefehler beim Laden des Modellstands fuer den Compiler ist kein Ladevorgang`() {
        val active = welt.install(scope, keys, packageBytes("vorher"))
        val stand = welt.submit(scope, keys, packageBytes("nachher"))
        val caller = context.copy(correlationId = UUID.randomUUID().toString())
        welt.scheitertLesenBei = { table ->
            BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE).takeIf { table == ModellWelt.LIFECYCLE }
        }
        rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) {
            welt.catalog.activate(caller, stand.packageId, stand.version, stand.digest)
        }
        welt.scheitertLesenBei = { null }
        assertNull(welt.events(scope).firstOrNull { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
        val event = welt.events(scope).single { it.correlationId == caller.correlationId }
        assertEquals("REJECTED" to ErrorCode.PERSISTENCE_UNAVAILABLE.name, event.outcome to event.reasonCode)
        assertEquals(Actor(caller.issuer, caller.principalId), event.actor)
        assertEquals(active, welt.active(scope))

        welt.changeReceipt(scope, stand, "content") { "{}" }
        val control = context.copy(correlationId = UUID.randomUUID().toString())
        rejected(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
            welt.catalog.activate(control, stand.packageId, stand.version, stand.digest)
        }
        val loaded = welt.events(scope).single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(control.correlationId to Actor("system", "catalog"), loaded.correlationId to loaded.actor)
        assertEquals(stand.digest, loaded.ruleApproval?.digest)
        assertEquals(active, welt.active(scope))
    }

    /**
     * Wirft `checkCandidate` bei der Entgegennahme eines Modellstands eine `RejectedModelLoad`, lädt der Katalog keinen
     * gespeicherten Stand. Die Entgegennahme weist mit deren Code ab, das Ereignis `REJECTED` nennt den Aufrufer und den
     * Übergang `RECEIVED`, kein Audit `LOADED` entsteht.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-041 e) Abweisung mit Ereignis REJECTED
     */
    @Test
    fun `eine Ladeabweisung aus der Pruefung bei der Entgegennahme ist kein Ladevorgang`() {
        val bytes = packageBytes("entgegennahme")
        val foreign = RejectedStand("fremd", "9", "sha256:" + "1".repeat(64))
        welt.scheitertCheckCandidate = RejectedModelLoad(foreign, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)
        val caller = context.copy(correlationId = UUID.randomUUID().toString())
        val thrown = assertThrows<BlfException> { welt.catalog.submit(caller, bytes, keys.nachweis(scope.tenantId, bytes)) }
        welt.scheitertCheckCandidate = null
        assertEquals(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH, thrown.code)
        assertTrue(thrown !is RejectedModelLoad)
        assertNull(welt.events(scope).firstOrNull { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
        val event = welt.events(scope).single { it.correlationId == caller.correlationId }
        assertEquals("REJECTED" to ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH.name, event.outcome to event.reasonCode)
        assertEquals(Actor(caller.issuer, caller.principalId), event.actor)
        assertEquals(RuleApprovalTransition.RECEIVED, event.ruleApproval?.transition)
    }

    private fun checkCandidate(bytes: ByteArray) = welt.unit.execute(scope) {
        val envelope = PackageEnvelope.read(bytes)
        val ref = PackageRef(envelope.packageId, envelope.version, envelope.digest)
        welt.policy.checkCandidate(it, scope, ref, envelope.canonical)
    }

    private fun tenantFragment(id: String) = CanonicalJson.write(mapOf("tenantId" to id)).removeSurrounding("{", "}")

    private fun rejected(code: ErrorCode, operation: () -> Unit) =
        assertEquals(code, assertThrows<BlfException>(operation).code)

    private companion object {
        /** Modell mit Lesen von [TYPE] und, mit [allowSubmit], Einreichen und Aktivieren mit dem Recht `submit`. */
        fun packageBytes(packageId: String, allowSubmit: Boolean = false): ByteArray {
            val allowRead = rule("objektlesen", "object.read", mapOf("typeId" to TYPE), operation("and", permits("read"),
                operation("eq", attr("resource", "x_display_name"), text("Ada Lovelace"))))
            val admin = listOf("rulepackage.submit", "rulepackage.activate").mapIndexed { index, action ->
                rule("katalog_$index", action, "TENANT", permits("submit"))
            }
            val rules = if (allowSubmit) listOf(allowRead) + admin else listOf(allowRead)
            val cases = listOf(
                case("read-ok", "object.read", "ALLOW"),
                case("read-no-call", "object.read", "DENY", call = false),
                case("read-missing", "object.read", "DENY", state = emptyMap()),
                case("read-unknown", "object.read", "DENY", state = emptyMap(), undetermined = listOf("x_display_name")),
                case("hide-mail", "attribute.read", "HIDE", attribute = "x_email"),
            )
            val model = mapOf("rules" to rules, "testCases" to cases, "protectedAttributes" to
                listOf(mapOf("typeId" to TYPE, "attributeId" to "x_email", "onDenied" to "HIDE")))
            return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to packageId, "version" to "1",
                "policyModel" to model)).toByteArray()
        }

        private fun rule(id: String, action: String, resource: Any, condition: Any) = mapOf(
            "ruleId" to id, "effect" to "ALLOWANCE", "actions" to listOf(action), "resource" to resource,
            "condition" to condition,
        )

        private fun permits(permission: String) = operation("containsItem", attr("call", "permissions"), text(permission))

        private fun attr(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

        private fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)

        private fun operation(op: String, vararg args: Any) = mapOf("op" to op, "args" to args.toList())

        private fun case(
            id: String, action: String, expected: String, call: Boolean = true,
            state: Map<String, String> = mapOf("x_display_name" to "Ada Lovelace"),
            undetermined: List<String> = emptyList(),
            attribute: String? = null,
        ): Map<String, Any> {
            val objectId = OBJECT_ID.toString()
            val obj = mapOf("typeId" to TYPE, "objectId" to objectId, "attributes" to state, "undetermined" to undetermined)
            val request = mapOf("action" to action,
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                "resource" to mapOf("kind" to "OBJECT", "typeId" to TYPE, "objectId" to objectId),
            ) + if (attribute == null) emptyMap() else mapOf("attributeId" to attribute)
            val body = mapOf("caseId" to id, "expected" to expected, "state" to caseState(listOf(obj)),
                "request" to request)
            return if (!call) body else body + ("call" to mapOf("time" to "2099-01-01T00:00:00Z",
                "permissions" to listOf("read")))
        }
    }
}

/** Modelle über [DOCUMENT]: Dezimalvergleich mit Prüffällen und eine Relationsregel mit unvollständigem Ziel. */
private object Beispiele {
    private val principal = mapOf("issuer" to "https://idp.example", "principalId" to "operator")
    private val protected = listOf(mapOf("typeId" to DOCUMENT, "attributeId" to "name", "onDenied" to "DENY"))

    fun numericModel(
        deniedAmount: String = "9999.99", deniedAmounts: List<String> = listOf("-9999.99", "9999.99"),
    ): ByteArray {
        val value = mapOf("op" to "attr", "source" to "resource", "name" to "amount")
        val one = mapOf("op" to "literal", "type" to "INTEGER", "value" to "1")
        val equal = mapOf("op" to "literal", "type" to "DECIMAL", "value" to "1.00")
        val sum = mapOf("op" to "add", "args" to listOf(value, one))
        val condition = mapOf("op" to "eq", "args" to listOf(sum, equal))
        return encode("numeric-profile", listOf(rule("amount", "object.read") + ("condition" to condition)), listOf(
            case("numeric-equal", "ALLOW", "object.read", amount = "0.00"),
            case("numeric-distinct", "DENY", "object.read", amount = deniedAmount, amounts = deniedAmounts),
        ))
    }

    /** Modell mit der Relationsregel [missing] ohne `target` und der Regel [rejected] mit unbekannter Aktion. */
    fun zweiVerstoesse(missing: String, rejected: String): ByteArray = encode(
        "zwei-verstoesse", listOf(rule(missing, "relation.create"), rule(rejected, "object.frobnicate")),
        listOf(case("control", "DENY", "object.read")),
    )

    fun incompleteTarget(target: Map<String, Any>?): ByteArray {
        val descriptor = rule("incomplete", "relation.create")
        val rule = if (target == null) descriptor else descriptor + ("target" to target)
        return encode("incomplete-target", listOf(rule), listOf(case("control", "DENY", "object.read")))
    }

    private fun encode(id: String, rules: List<Map<String, Any>>, cases: List<Map<String, Any>>): ByteArray =
        CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to id, "version" to "1",
            "policyModel" to mapOf("rules" to rules, "protectedAttributes" to protected, "testCases" to cases)))
            .toByteArray()

    private fun rule(id: String, action: String): Map<String, Any> =
        mapOf("ruleId" to id, "actions" to listOf(action), "effect" to "ALLOWANCE", "resource" to mapOf("typeId" to DOCUMENT))

    private fun case(
        id: String, expected: String, action: String, amount: String? = null, amounts: List<String>? = null,
    ): Map<String, Any> {
        val attributes = mutableMapOf<String, Any>("name" to "sichtbar")
        if (amount != null) attributes["amount"] = amount
        if (amounts != null) attributes["amounts"] = amounts
        val obj = mapOf("typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString(), "attributes" to attributes,
            "undetermined" to emptyList<String>())
        val target = mapOf("typeId" to "org_unit", "objectId" to PARENT.toString(), "attributes" to mapOf("name" to "oben"),
            "undetermined" to emptyList<String>())
        val resource = mapOf("kind" to "OBJECT", "typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString())
        val request = mutableMapOf<String, Any>("resource" to resource, "action" to action, "principal" to principal)
        if (action.startsWith("relation.")) {
            request["relationTypeId"] = DOCUMENT_LINK
            request["targetRef"] = PARENT.toString()
        }
        return mapOf("caseId" to id, "expected" to expected, "request" to request,
            "state" to caseState(listOf(obj, target)))
    }
}

/** Ausgangslage eines Prüffalls mit den Objekten [objects] und jeder weiteren Liste leer (SPEC-384 Nr. 4). */
private fun caseState(objects: List<Map<String, Any>>): Map<String, Any> = mapOf(
    "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "objects" to objects,
    "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
)
