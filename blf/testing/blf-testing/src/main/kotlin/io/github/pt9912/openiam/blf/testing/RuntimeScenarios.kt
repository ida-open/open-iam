package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AffectedObject
import io.github.pt9912.openiam.blf.api.Effect
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.CORRELATION
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.PACKAGE
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.dependencies
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.evaluation
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.first
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.full
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.id
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.query
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.second
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.text
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.validation
import io.github.pt9912.openiam.blf.testing.RuntimeSupport.world
import java.util.UUID

/**
 * Szenarien des Driving Ports `BusinessLogicRuntime` (SPEC-025, SPEC-456 Nr. 1 bis Nr. 4 und Nr. 7, SPEC-238 Nr. 3),
 * soweit sie am Port sichtbar sind; `portId` [PORT_ID]. Die Fixture-Kennung `BLR-SC-nn` zählt die Szenarien des
 * Abschnitts. Die Szenarien `BLR-SC-09` ff. (Abhängigkeiten, Gleichheitsauswahl) liegen in [RuntimeReadScenarios].
 */
object RuntimeScenarios {
    const val PORT_ID = "business-logic-runtime"
    private const val SEEN = "ohne die Regelsprache (Ausdrücke, Pfade, REG-E2E-017), " +
        "PSEUDONYM_QUERY_UNSUPPORTED (die Welt der Fixture führt kein pseudonymisiertes Attribut), " +
        "TENANT_CONTEXT_AMBIGUOUS bei mehreren Werten des Mandantenclaims (Sache des Adapters), " +
        "die Keine-Aussage-Regel nach SPEC-456 Nr. 6, " +
        "Relationen und Kardinalität in validate (addRelations, removeRelations), das Attributrecht der " +
        "Gleichheitsauswahl außer dem nicht deklarierten Attribut, die Vereinigung der Abweisungen mehrerer Pakete, " +
        "die Regelauswahl je Typ (die Fixture führt einen Typ), " +
        "Pseudonyme, POLICY_UNAVAILABLE, POLICY_LIMIT_EXCEEDED und PERSISTENCE_UNAVAILABLE, Audit-Ereignisse, " +
        "affectedObjects mit berechneten Attributen anderer Objekte und die Eindeutigkeit der decisionId"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RuntimeSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    /** Auswahlfälle für einen Aufbau, der allein `findByAttribute` durchreicht. */
    fun runSelection(adapterId: String, factory: () -> RuntimeSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios.takeLast(2))

    private val scenarios = listOf(
        ContractCase("BLR-SC-01", SEEN, ::refusesBeforeReady),
        ContractCase("BLR-SC-02", SEEN, ::requiresTheTenant),
        ContractCase("BLR-SC-03", SEEN, ::evaluatesTheActiveStand),
        ContractCase("BLR-SC-04", SEEN, ::evaluatesANamedStand),
        ContractCase("BLR-SC-05", SEEN, ::checksTheSchemaVersion),
        ContractCase("BLR-SC-06", SEEN, ::simulates),
        ContractCase("BLR-SC-07", SEEN, ::validates),
        ContractCase("BLR-SC-08", ::lookupCoverage, ::checksPermissionAndExistence),
        ContractCase("BLR-SC-09", SEEN, RuntimeReadScenarios::analyzesDependencies),
        ContractCase("BLR-SC-10", SEEN, RuntimeReadScenarios::writesNothing),
        ContractCase("BLR-SC-11", SEEN, RuntimeReadScenarios::selectsByEquality),
        ContractCase("BLR-SC-12", SEEN, RuntimeReadScenarios::checksTheQuery),
    )

    private fun lookupCoverage(subject: RuntimeSubject): String =
        if (subject.fixture is RuntimeTypeReadFixture) SEEN
        else "$SEEN; ohne Existenzaussagen mit ALL_OF_TYPE und den Vorrang der Schemaversion in diesem Aufbau"

    private val decide = Effect(PACKAGE, "d1", EffectKind.DECIDE, decision = "ALLOW", explanation = "because")
    private val request = Effect(PACKAGE, "a1", EffectKind.REQUEST_ACTION, action = "NOTIFY")
    private val earlierDecision = Effect(PACKAGE, "rv1", EffectKind.DECIDE, decision = "OLD", explanation = "earlier")

    /** Vor `READY` ist jede Operation `NOT_INITIALIZED`. */
    private fun refusesBeforeReady(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full()
        val callers = listOf(
            Triple("mit passendem Mandanten", context, A),
            Triple("ohne Mandanten im Kontext", context.copy(tenantId = null), A),
            Triple("mit verschiedenem Mandanten", context, B),
        )
        val writes = listOf(fixture.writes(A), fixture.writes(B))
        fixture.setReady(false)
        for ((what, caller, named) in callers) {
            for ((operation, call) in calls(caller, named)) {
                expectCode(ErrorCode.NOT_INITIALIZED, "$operation vor READY $what", call)
            }
        }
        oracle(listOf(fixture.writes(A), fixture.writes(B)) == writes) { "ein Aufruf vor READY schreibt" }
        fixture.setReady(true)
        calls(context, A).forEach { (_, call) -> call() }
        oracle(port.validate(context, validation()).valid) { "validate nach READY ist nicht gültig" }
    }

    /**
     * Ohne `tenantId` im Sicherheitskontext endet jede Operation mit `TENANT_CONTEXT_MISSING`; nennen Kontext und
     * Eingabe verschiedene Mandanten, mit `TENANT_CONTEXT_AMBIGUOUS`, in beiden Richtungen und vor der Berechtigung.
     */
    private fun requiresTheTenant(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full().copy(tenantId = null)
        val schema = fixture.schemaVersion()
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "validate ohne tenantId") { port.validate(context, validation()) }
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "evaluate ohne tenantId") { port.evaluate(context, evaluation()) }
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "analyzeDependencies ohne tenantId") {
            port.analyzeDependencies(context, dependencies())
        }
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "findByAttribute ohne tenantId") {
            port.findByAttribute(context, query(text("r1"), schema))
        }
        for ((held, named) in listOf(A to B, B to A)) {
            for ((operation, call) in calls(full(held), named)) {
                val what = "$operation mit Kontext ${held.value} und Eingabe ${named.value}"
                expectCode(ErrorCode.TENANT_CONTEXT_AMBIGUOUS, what, call)
            }
        }
        val nobody = fixture.principal(A, "nobody", emptySet(), mayReadType = false)
        for ((operation, call) in calls(nobody, B)) {
            expectCode(ErrorCode.TENANT_CONTEXT_AMBIGUOUS, "$operation ohne Recht, anderer Mandant", call)
        }
    }

    /** Die vier Operationen mit dem Mandanten [named] in der Eingabe, je mit ihrem Namen. */
    private fun RuntimeSubject.calls(context: SecurityContext, named: TenantId): List<Pair<String, () -> Any?>> {
        val schema = fixture.schemaVersion()
        return listOf(
            "validate" to { port.validate(context, validation(tenantId = named)) },
            "evaluate" to { port.evaluate(context, evaluation(tenantId = named)) },
            "analyzeDependencies" to { port.analyzeDependencies(context, dependencies(tenantId = named)) },
            "findByAttribute" to { port.findByAttribute(context, query(text("r1"), schema, tenantId = named)) },
        )
    }

    /** Ohne `rulePackageVersion` gilt der aktive Stand; ohne `ruleId` gelten `DECIDE` und `REQUEST_ACTION`. */
    private fun evaluatesTheActiveStand(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full()
        val result = port.evaluate(context, evaluation())
        val trace = result.trace
        oracle(trace.packageId == PACKAGE && trace.rulePackageVersion == "2" && trace.inputObjectVersion == 3L) {
            "der Trace nennt Paket ${trace.packageId}, Stand ${trace.rulePackageVersion}, Objektversion " +
                "${trace.inputObjectVersion} statt $PACKAGE, 2, 3"
        }
        oracle(trace.correlationId == CORRELATION && !trace.persisted) {
            "der Trace nennt correlationId ${trace.correlationId} oder persisted ${trace.persisted}"
        }
        oracle(trace.processBasis == null) { "die Antwort von evaluate nennt processBasis ${trace.processBasis}" }
        oracle(trace.matchedRuleIds == listOf("d1", "a1")) {
            "matchedRuleIds nennt ${trace.matchedRuleIds} statt [d1, a1] in Paketfolge"
        }
        oracle(trace.effects == listOf(decide, request)) {
            "effects nennt ${trace.effects} statt je einer Wirkung zu d1 und a1 in Paketfolge"
        }
        for (id in listOf("missing", "j2", "c1", "rv1")) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "evaluate mit unzulässiger ruleId $id") {
                port.evaluate(context, evaluation(ruleId = id))
            }
        }
        val one = port.evaluate(context, evaluation(ruleId = "a1")).trace
        oracle(one.matchedRuleIds == listOf("a1") && one.effects == listOf(request)) {
            "evaluate mit ruleId nennt ${one.matchedRuleIds} statt allein die genannte Regel"
        }
    }

    /** Eine genannte `rulePackageVersion` ist der aktive oder ein früher aktivierter Stand, sonst nicht verfügbar. */
    private fun evaluatesANamedStand(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full()
        val earlier = port.evaluate(context, evaluation(version = "1")).trace
        oracle(
            earlier.rulePackageVersion == "1" && earlier.matchedRuleIds == listOf("rv1") &&
                earlier.effects == listOf(earlierDecision),
        ) {
            "evaluate mit dem früher aktivierten Stand 1 wertet ${earlier.rulePackageVersion} " +
                "mit ${earlier.matchedRuleIds} aus"
        }
        val active = port.evaluate(context, evaluation(version = "2")).trace
        oracle(
            active.rulePackageVersion == "2" && active.matchedRuleIds == listOf("d1", "a1") &&
                active.effects == listOf(decide, request),
        ) {
            "evaluate mit dem aktiven Stand 2 liefert einen anderen Stand oder eine andere Paketfolge"
        }
        for (version in listOf("3", "never.active_3-", "a".repeat(64))) {
            expectCode(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "evaluate mit dem nie aktiven Stand '$version'") {
                port.evaluate(context, evaluation(version = version))
            }
        }
        for (version in listOf("", "a/b", "a".repeat(65))) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "evaluate mit formungültigem Stand '$version'") {
                port.evaluate(context, evaluation(version = version))
            }
        }
        val absentPackage = evaluation(version = "a/b", schemaVersion = fixture.schemaVersion())
            .copy(packageId = "absent-package")
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "evaluate mit formungültigem Stand eines unbekannten Pakets") {
            port.evaluate(context, absentPackage)
        }
        expectCode(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "evaluate mit gültiger Kennung eines unbekannten Pakets") {
            port.evaluate(context, absentPackage.copy(rulePackageVersion = "1"))
        }
    }

    /** Eine `schemaVersion`, die nicht die des Snapshots ist, ist `UNSUPPORTED_CONTRACT_VERSION`; ohne gilt dieser. */
    private fun checksTheSchemaVersion(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full()
        val current = fixture.schemaVersion()
        port.validate(context, validation(schemaVersion = current))
        port.evaluate(context, evaluation(schemaVersion = current))
        port.validate(context, validation(schemaVersion = null))
        port.evaluate(context, evaluation(schemaVersion = null))
        expectCode(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, "validate mit anderer schemaVersion") {
            port.validate(context, validation(schemaVersion = "$current-other"))
        }
        expectCode(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, "evaluate mit anderer schemaVersion") {
            port.evaluate(context, evaluation(schemaVersion = "$current-other"))
        }
    }

    /** `change` gilt allein mit `simulate`; die Simulation wertet den geänderten Stand aus und ändert nichts. */
    private fun simulates(subject: RuntimeSubject) = with(subject) {
        world()
        val context = full()
        val flagged = mapOf(RuntimeWorld.FLAG to TypedValue.Bool(true))
        val writes = fixture.writes(A)
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "evaluate mit change ohne simulate") {
            port.evaluate(context, evaluation(change = flagged))
        }
        fixture.seedObject(A, id(3), 1L, mapOf(RuntimeWorld.FLAG to TypedValue.Bool(true)))
        val flaggedStored = port.evaluate(context, evaluation(objectId = id(3)))
        oracle(flaggedStored.trace.matchedRuleIds == listOf("d1", "a1", "d2")) {
            "evaluate nennt die zutreffenden Entscheidungsregeln des gespeicherten Stands nicht in Paketfolge"
        }
        oracle(flaggedStored.rejections.isEmpty()) { "evaluate ohne Simulation nennt Abweisungen" }
        val flaggedSimulated = port.evaluate(context, evaluation(objectId = id(3), simulate = true))
        oracle(flaggedSimulated.rejections == listOf(RuleRejection(PACKAGE, "2", "j2", "R_2"))) {
            "evaluate mit Simulation nennt die Abweisung des gespeicherten Stands nicht"
        }
        val stored = port.evaluate(context, evaluation())
        oracle("d2" !in stored.trace.matchedRuleIds && !stored.trace.persisted) {
            "evaluate ohne simulate wertet einen geänderten Stand aus"
        }
        val simulated = port.evaluate(context, evaluation(simulate = true, change = flagged))
        oracle(simulated.trace.matchedRuleIds == listOf("d1", "a1", "d2") && !simulated.trace.persisted) {
            "die Simulation nennt ${simulated.trace.matchedRuleIds} (persisted ${simulated.trace.persisted}) " +
                "statt die Regeln des geänderten Stands"
        }
        oracle(simulated.rejections == listOf(RuleRejection(PACKAGE, "2", "j2", "R_2"))) {
            "die Simulation nennt Abweisungen ${simulated.rejections} statt allein die der aktiven Stände"
        }
        oracle(
            AffectedObject(RuntimeWorld.TYPE, first) in simulated.affectedObjects &&
                !simulated.restrictedToReadable,
        ) {
            "die Simulation nennt das Objekt nicht in affectedObjects oder meldet restrictedToReadable"
        }
        val unchanged = port.evaluate(context, evaluation(simulate = true))
        oracle(unchanged.trace.matchedRuleIds == listOf("d1", "a1") && unchanged.rejections.isEmpty()) {
            "die Simulation ohne change wertet nicht den gespeicherten Stand aus"
        }
        val after = port.evaluate(context, evaluation())
        oracle(after.trace.matchedRuleIds == stored.trace.matchedRuleIds && fixture.writes(A) == writes) {
            "die Simulation ändert den gespeicherten Stand oder schreibt"
        }
    }

    /** `validate` prüft Schema und Regeln der aktiven Stände, nicht die Eindeutigkeit, und schreibt nichts. */
    private fun validates(subject: RuntimeSubject) = with(subject) {
        world()
        fixture.seedObject(A, second, 1L, mapOf(RuntimeWorld.KEY to text("k1")))
        val context = full()
        val writes = fixture.writes(A)
        val flagFalse = mapOf(RuntimeWorld.FLAG to TypedValue.Bool(false), RuntimeWorld.REF to text("x"))
        val valid = port.validate(context, validation(properties = flagFalse))
        oracle(valid.valid && valid.schemaViolations.isEmpty() && valid.rejections.isEmpty()) {
            "validate eines gültigen neuen Objekts ist nicht gültig: $valid"
        }
        val unknown = port.validate(context, validation(properties = mapOf("unknown" to text("x"))))
        val unknownAttribute = SchemaViolation("properties.unknown", "UNKNOWN_ATTRIBUTE")
        oracle(!unknown.valid && unknownAttribute in unknown.schemaViolations) {
            "validate nennt für ein unbekanntes Attribut nicht UNKNOWN_ATTRIBUTE an properties.unknown"
        }
        val wrongType = port.validate(context, validation(properties = mapOf(RuntimeWorld.FLAG to text("yes"))))
        val typeMismatch = SchemaViolation("properties.${RuntimeWorld.FLAG}", "TYPE_MISMATCH")
        oracle(!wrongType.valid && typeMismatch in wrongType.schemaViolations) {
            "validate nennt für den Wert falschen Typs nicht TYPE_MISMATCH an properties.${RuntimeWorld.FLAG}"
        }
        val duplicate = port.validate(context, validation(properties = mapOf(RuntimeWorld.KEY to text("k1"))))
        oracle(duplicate.valid && duplicate.schemaViolations.isEmpty()) {
            "validate prüft die Eindeutigkeit (SPEC-456 Nr. 2: nicht die Eindeutigkeit)"
        }
        val flagged = mapOf(RuntimeWorld.FLAG to TypedValue.Bool(true))
        val rejected = port.validate(context, validation(properties = flagged))
        oracle(!rejected.valid && rejected.rejections == listOf(RuleRejection(PACKAGE, "2", "j2", "R_2"))) {
            "validate nennt Abweisungen ${rejected.rejections} (valid ${rejected.valid}) statt die des aktiven Stands"
        }
        val changed = port.validate(context, validation(objectId = first, properties = flagged))
        oracle(!changed.valid && changed.rejections.map { it.ruleId } == listOf("j2")) {
            "validate einer Änderung nennt Abweisungen ${changed.rejections}"
        }
        val removal = validation(objectId = first, properties = mapOf(RuntimeWorld.REF to null))
        val withoutRef = port.validate(context, removal)
        oracle(withoutRef.valid) { "validate mit entfernendem null ist nicht gültig" }
        val onObject = port.validate(context, validation(objectId = first, properties = mapOf("unknown" to text("x"))))
        oracle(!onObject.valid && fixture.writes(A) == writes) {
            "validate mit objectId prüft das Schema nicht oder schreibt"
        }
        val responses = listOf(valid, unknown, wrongType, duplicate, rejected, changed, withoutRef, onObject)
        oracle(responses.all { it.decisions.isEmpty() }) {
            "validate liefert Entscheidungen"
        }
    }

    /** Berechtigung vor Auswertung; ein nicht vorhandenes Objekt, auch eines anderen Mandanten, ist nicht gefunden. */
    private fun checksPermissionAndExistence(subject: RuntimeSubject) = with(subject) {
        world()
        fixture.seedObject(B, second, 1L, mapOf(RuntimeWorld.FLAG to TypedValue.Bool(false)))
        val nobody = fixture.principal(A, "nobody", emptySet())
        val creator = fixture.principal(A, "creator", emptySet(), mayCreate = true)
        val reader = fixture.principal(A, "reader", setOf(first))
        val schema = fixture.principal(A, "schema", emptySet(), mayReadSchema = true)
        val denied = ErrorCode.ACCESS_DENIED
        expectCode(denied, "evaluate ohne object.read") { port.evaluate(nobody, evaluation()) }
        expectCode(denied, "evaluate mit allein schema.read") { port.evaluate(schema, evaluation()) }
        expectCode(denied, "validate eines Objekts ohne object.read") { port.validate(nobody, validation(first)) }
        expectCode(denied, "validate eines Objekts mit allein object.create") {
            port.validate(creator, validation(first))
        }
        expectCode(denied, "validate eines neuen Objekts ohne object.create") { port.validate(nobody, validation()) }
        expectCode(denied, "validate eines neuen Objekts mit allein object.read") {
            port.validate(reader, validation())
        }
        expectCode(denied, "analyzeDependencies ohne schema.read") { port.analyzeDependencies(reader, dependencies()) }
        oracle(port.evaluate(reader, evaluation()).trace.inputObjectVersion == 3L) {
            "evaluate mit object.read ist abgewiesen"
        }
        oracle(port.validate(reader, validation(first)).valid && port.validate(creator, validation()).valid) {
            "validate mit object.read bzw. object.create ist abgewiesen"
        }
        oracle(port.analyzeDependencies(schema, dependencies()).rules.isNotEmpty()) {
            "analyzeDependencies mit schema.read ist abgewiesen"
        }
        val scoped = fixture.principal(A, "scoped-reader", setOf(first, second, id(9)))
        oracle(port.evaluate(scoped, evaluation()).trace.inputObjectVersion == 3L) {
            "evaluate weist objektbezogene Leseberechtigung am vorhandenen Objekt ab"
        }
        oracle(port.validate(scoped, validation(first)).valid) {
            "validate weist objektbezogene Leseberechtigung am vorhandenen Objekt ab"
        }
        checksLookupOrder(nobody, scoped)
    }

    private fun RuntimeSubject.checksLookupOrder(blind: SecurityContext, scoped: SecurityContext) {
        val missing = id(9)
        val schema = fixture.schemaVersion()
        val wrongVersion = "$schema-other"
        val writes = fixture.writes(A)
        val denied = ErrorCode.ACCESS_DENIED
        val controls = listOf(
            Lookup(blind, first, wrongVersion, denied),
            Lookup(blind, missing, schema, denied),
            Lookup(scoped, missing, schema, denied),
            Lookup(scoped, second, schema, denied),
        )
        controls.forEach { expectLookup(it) }
        val typeReader = (fixture as? RuntimeTypeReadFixture)?.principalReadingAllObjects(A, "type-reader")
        if (typeReader != null) {
            expectLookup(Lookup(typeReader, missing, wrongVersion, ErrorCode.UNSUPPORTED_CONTRACT_VERSION))
            expectLookup(Lookup(typeReader, missing, schema, ErrorCode.OBJECT_NOT_FOUND))
            expectLookup(Lookup(typeReader, second, schema, ErrorCode.OBJECT_NOT_FOUND))
        }
        oracle(fixture.writes(A) == writes) { "eine abgewiesene Anfrage schreibt" }
    }

    private fun RuntimeSubject.expectLookup(control: Lookup) {
        val (caller, id, version, expected) = control
        expectCode(expected, "validate mit ${caller.principalId}, Objekt $id und schemaVersion $version") {
            port.validate(caller, validation(id, schemaVersion = version))
        }
        expectCode(expected, "evaluate mit ${caller.principalId}, Objekt $id und schemaVersion $version") {
            port.evaluate(caller, evaluation(id, schemaVersion = version))
        }
    }

    private data class Lookup(
        val caller: SecurityContext,
        val objectId: UUID,
        val schemaVersion: String,
        val expected: ErrorCode,
    )
}
