package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.StandReadContribution.Causes
import io.github.pt9912.openiam.blf.api.StandReadContribution.KnownEmpty
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Urheber der Lesungen am Prozesskern unter dem Auslöser `RoleAssignmentChanged.v1`, dessen Befehl `execute` ohne
 * Standwahl läuft. Je Lesung steht ein eigener Handelnder, sodass eine Menge ihre Beiträge benennt.
 *
 * @spec SPEC-457 Nr. 6 d)
 */
class ProcessReadCausesTest : ProcessKernelFixture() {
    private val effects = mutableListOf<CauseSet>()
    private val assign = object : ProcessCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = assignmentFields

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>):
            CommandResult {
            effects += context.causes
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    /** `check` entscheidet an `route`; `extra` liest das Resultat von `check` und entscheidet nichts. */
    private val bound = binding(befehlsschritt("apply"))

    private fun binding(command: String): ProcessKernel {
        val envelope = PackageEnvelope.read("""{"formatVersion": "1", "packageId": "p", "version": "1",
            "schemaRefs": ["identity"], "rules": [{"ruleId": "r", "typeId": "identity",
              "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
            "processes": [{"id": "a", "trigger": {"eventType": "RoleAssignmentChanged.v1"}, "steps": [
              {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
              {"stepId": "extra", "type": "EVALUATE_RULE", "ruleId": "r"},
              {"stepId": "route", "type": "BRANCH", "on": "check", "then": "apply", "otherwise": "END"},
              $command]}]}""".toByteArray())
        return kernel(
            loaded = RuleStand("p", "1", envelope.digest, 1), stored = envelope.canonical, ports = null,
            bound = listOf(assign), events = listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)),
        )
    }

    init {
        storedReads = ::complete
    }

    /**
     * Das Resultat trägt die Mengen des auslösenden Objekts, der gelesenen Stände und des gelesenen früheren
     * Resultats.
     *
     * @spec SPEC-124
     */
    @Test
    fun `Regelresultat trägt die Mengen des auslösenden Objekts und seiner Lesungen`() {
        val id = start()

        repeat(2) { assertEquals(StepOutcome.STEPPED, step(id)) }

        assertEquals(
            mapOf(
                "check" to ResultCauses.Known(by("subject", "check-read")),
                "extra" to ResultCauses.Known(by("subject", "extra-read", "check-read")),
            ),
            instance(id).results.associate { it.stepId to it.causes },
        )
    }

    /**
     * Die Wirkung vereinigt die Urheber der Instanz, die Lesungen ihrer Felder und das Resultat, über das der Weg
     * verzweigt; `extra` liegt auf dem Weg und entscheidet nichts, seine Lesung geht nicht ein.
     *
     * @spec SPEC-402 Nr. 7 e)
     */
    @Test
    fun `Wirkung umfasst Instanz, Felder und das Resultat des BRANCH`() {
        val id = start()

        repeat(3) { assertEquals(StepOutcome.STEPPED, step(id)) }

        assertEquals(listOf(union(Events.CAUSES, by("subject", "check-read", "identityId", "roleId"))), effects)
    }

    /**
     * Ein gespeichertes Resultat ohne Menge bringt `unknown` in die Wirkung.
     *
     * @spec SPEC-402 Nr. 7 i)
     */
    @Test
    fun `gespeichertes Resultat ohne Menge ist unknown`() {
        val id = start()
        repeat(2) { step(id) }
        change(id) { results ->
            CanonicalJson.write((JsonReader.read(results) as List<*>).map { (it as Map<*, *>) - "causes" })
        }
        assertEquals(setOf<ResultCauses>(ResultCauses.Missing), instance(id).results.map { it.causes }.toSet())

        assertEquals(StepOutcome.STEPPED, step(id))

        assertEquals(true, effects.single().unknown)
        assertEquals(true, effects.single().actors.containsAll(by("identityId", "roleId").actors))
    }

    /**
     * Die Instanz mit ungültiger Menge endet bei ihrer Fälligkeit ohne neuen Versuch in `FAILED`; der Lauf zählt sie
     * und führt die übrige aus. Vor ihrer Fälligkeit bleibt sie lesbar.
     *
     * @spec SPEC-457 Nr. 6 e)
     */
    @Test
    fun `ungültige gespeicherte Menge beendet allein ihre Instanz`() {
        val broken = start()
        step(broken)
        val other = start()
        change(broken) { it.replace(Regex(""""origins":\[[^]]*]"""), """"origins":[]""") }
        assertEquals(ResultCauses.Invalid, instance(broken).results.single().causes)
        assertEquals("RUNNING", instance(broken).status)
        val attempts = rows.getValue(broken.toString()).fields["step_attempts"]

        val result = bound.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant))

        assertEquals(2, result.processed)
        assertEquals("FAILED", instance(broken).status)
        assertEquals(attempts, rows.getValue(broken.toString()).fields["step_attempts"])
        assertEquals("extra", instance(other).currentStep)
        assertEquals("RUNNING", instance(other).status)
    }

    /**
     * Fehlt der Ausgabe ein Beitrag oder nennt sie ein Resultat, das der Schritt nicht lesen kann, endet der Schritt
     * mit `FAILED` ohne Wiederholung, Resultat und Wirkung.
     *
     * @spec SPEC-457 Nr. 6 e)
     */
    @Test
    fun `unvollständige Urheberausgabe endet ohne Resultat und Wirkung`() {
        val rule = ExpressionReadCauses(KnownEmpty)
        val field = mapOf("identityId" to rule, "roleId" to rule)
        val broken = listOf(
            "check" to StepReadCauses(Causes(by("s"))),
            "check" to StepReadCauses(KnownEmpty, rule),
            "check" to StepReadCauses(Causes(by("s")), rule, field),
            "check" to StepReadCauses(Causes(by("s")), ExpressionReadCauses(KnownEmpty, listOf("extra"))),
            "extra" to StepReadCauses(Causes(by("s")), ExpressionReadCauses(KnownEmpty, listOf("check", "check"))),
            "apply" to StepReadCauses(KnownEmpty, fields = field - "roleId"),
            "apply" to StepReadCauses(KnownEmpty, rule, field),
            "apply" to StepReadCauses(KnownEmpty, fields = field + ("fremd" to rule)),
        )
        for ((index, case) in broken.withIndex()) {
            val (failing, output) = case
            storedReads = { if (it.stepId == failing) output else complete(it) }
            val id = start()
            repeat(listOf("check", "extra", "apply").indexOf(failing)) { step(id) }
            val before = instance(id).results

            assertEquals(StepOutcome.FAILED, step(id), "Fall $index")

            assertEquals("FAILED", instance(id).status, "Fall $index")
            assertEquals(before, instance(id).results, "Fall $index")
            assertEquals(emptyList<CauseSet>(), effects, "Fall $index")
            rows.clear()
        }
    }

    /** @spec SPEC-457 Nr. 6 c) bis e) Auch die frühere Regel im falschen Feld ist ein Formfehler. */
    @Test
    fun `der Befehl ohne Standwahl bindet die Lesungen an den Ausdruck jedes Felds`() {
        val target = """{"op":"literal","type":"UUID","value":"${UUID(0, 1)}"}"""
        val role = """{"op":"literal","type":"UUID","value":"${UUID(0, 2)}"}"""
        val choice = """{"op":"if","args":[{"op":"result","stepId":"extra"},$target,$role]}"""
        val kernel = binding("""{"stepId":"apply","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE",
            "fields":{"identityId":$choice,"roleId":$role}}""")
        fun reads(vararg ids: String) = ExpressionReadCauses(KnownEmpty, ids.toList())
        for ((targetReads, roleReads) in listOf(
            reads() to reads(), reads("check") to reads(), reads() to reads("extra"), reads("extra") to reads(),
        )) {
            val fields = mapOf("identityId" to targetReads, "roleId" to roleReads)
            storedReads = { if (it.stepId == "apply") StepReadCauses(KnownEmpty, fields = fields) else complete(it) }
            val id = start(kernel)
            repeat(2) { assertEquals(StepOutcome.STEPPED, step(id, kernel)) }
            val expected = if (targetReads.resultSteps == listOf("extra")) StepOutcome.STEPPED else StepOutcome.FAILED
            assertEquals(expected, step(id, kernel))
            if (expected == StepOutcome.FAILED) assertEquals(emptyList<CauseSet>(), effects)
            rows.clear()
        }
        assertEquals(listOf(union(Events.CAUSES, by("subject", "check-read", "extra-read"))), effects)
    }

    /** @spec SPEC-457 Nr. 6 a) */
    @Test
    fun `Auswertung ohne Urhebervertrag ist eine fehlende Bindung`() {
        val plain = ProcessCandidateEvaluation { _, _, _, _, _, _ -> error("nicht erwartet") }
        val unbound = StandwahlPorts(standwahl.objects, standwahl.versions, plain)
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException> { kernel(ports = unbound) }.code)
        assertEquals(
            ErrorCode.PORT_NOT_CONFIGURED,
            assertThrows<BlfException> { kernel(evaluation = { _, _, _, _, _, _ -> error("nicht erwartet") }) }.code,
        )
    }

    /**
     * `RelationChanged.v2` startet allein die Definition, deren Relationsart und Änderung übereinstimmen; das
     * auslösende Objekt ist die Quelle.
     *
     * @spec SPEC-462 Nr. 2
     */
    @Test
    fun `RelationChanged startet allein bei Übereinstimmung von Relationsart und Änderung`() {
        fun definition(id: String, filter: String) = """{"id": "$id", "trigger": {"eventType": "RelationChanged.v2"$filter},
            "steps": [${befehlsschritt("apply")}]}"""
        val envelope = PackageEnvelope.read("""{"formatVersion": "1", "packageId": "p", "version": "1",
            "schemaRefs": ["identity"], "rules": [], "processes": [
            ${definition("alle", "")}, ${definition("art", """, "relationTypeId": "member_of"""")},
            ${definition("andere", """, "relationTypeId": "part_of"""")},
            ${definition("ende", """, "relationTypeId": "member_of", "change": "DELETED"""")}]}""".toByteArray())
        val kernel = kernel(
            loaded = RuleStand("p", "1", envelope.digest, 1), stored = envelope.canonical, ports = null,
            bound = listOf(assign),
        )
        fun started(relation: String, change: String): Map<String, UUID?> {
            rows.clear()
            val entry = Events.entry("RelationChanged.v2", UUID.randomUUID(), mapOf(
                "relationTypeId" to relation, "change" to change, "sourceId" to UUID(0, 7).toString(),
                "targetId" to UUID(0, 8).toString(),
            ), "c", now)
            unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
            return rows.values.map { ProcessInstances(records).decode(tenant, it) }
                .associate { it.definitionId to it.subjectId }
        }
        val source = UUID(0, 7)
        assertEquals(mapOf("alle" to source, "art" to source), started("member_of", "CREATED"))
        assertEquals(mapOf("alle" to source, "art" to source, "ende" to source), started("member_of", "DELETED"))
        assertEquals(mapOf("alle" to source, "andere" to source), started("part_of", "CREATED"))
    }

    /** Vollständige Ausgabe je Schritt: je Ausdruck ein eigener Handelnder. */
    private fun complete(ref: StepRef): StepReadCauses = when (ref.stepId) {
        "check" -> StepReadCauses(Causes(by("subject")), ExpressionReadCauses(Causes(by("check-read"))))
        "extra" -> StepReadCauses(
            Causes(by("subject")), ExpressionReadCauses(Causes(by("extra-read")), listOf("check")),
        )
        else -> StepReadCauses(
            KnownEmpty, fields = listOf("identityId", "roleId").associateWith { ExpressionReadCauses(Causes(by(it))) },
        )
    }

    private fun start(kernel: ProcessKernel = bound): UUID {
        val known = rows.keys.toSet()
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to UUID(0, 9).toString()),
            UUID.randomUUID().toString(), now,
        )
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }
        return UUID.fromString((rows.keys - known).single())
    }

    private fun step(id: UUID, kernel: ProcessKernel = bound): StepOutcome =
        kernel.step(kernel.claim(tenant).single { it.instanceId == id })

    private fun instance(id: UUID) = ProcessInstances(records).decode(tenant, rows.getValue(id.toString()))

    /** Schreibt den gespeicherten Text von `results` um. */
    private fun change(id: UUID, edit: (String) -> String) {
        val fields = rows.getValue(id.toString()).fields
        val results = (fields.getValue("results") as RecordValue.Json).value
        val changed = edit(results)
        check(changed != results) { "Text unverändert: $results" }
        rows[id.toString()] = Record(fields + ("results" to RecordValue.Json(changed)))
    }

    private companion object {
        fun by(vararg actors: String): CauseSet =
            CauseSet.of(setOf(CauseOrigin.COMMAND), actors.map { ActorRecord("lesung", it) }.toSet())

        fun union(first: CauseSet, second: CauseSet): CauseSet =
            CauseSet.of(first.origins + second.origins, first.actors + second.actors)
    }
}
