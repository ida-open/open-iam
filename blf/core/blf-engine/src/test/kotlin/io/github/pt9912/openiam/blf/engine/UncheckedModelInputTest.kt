package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Eine Komposition ohne gebundenen Rechtevergleich, deren Modell das berechnete `summary` liest; `summary` rechnet die
 * aktive Regel aus `title`. Damit ist `title` eine rechterelevante Eingabe, `done` nicht.
 *
 * @spec SPEC-386 Nr. 5 rechterelevante Eingabe eines berechneten Attributs ohne Prüfung nach Nr. 4 f)
 */
internal class UncheckedModelInputTest : ObjectCommandsFixture() {
    private var rightsFailure: BlfException? = null
    private val scheduler = RecalculationScheduler(
        RuleStands(catalog, ProcessDeclarations(emptyList())), InMemoryJobs(state), { Instant.EPOCH },
        commandRights = { tx, tenantId ->
            requireOwnTenant(tx, tenantId)
            rightsFailure?.let { throw it }
            RecalculationRights(
                ModelRecalculationRights(ModelStand("policy", "1", 1), mapOf("note" to setOf("summary"))), emptyMap(),
            )
        },
    )
    private val neutral = component(
        bound = null, counters = PortCounter, recalculation = scheduler,
        validations = ObjectValidations(RuleStands(catalog, ProcessDeclarations(emptyList()))),
    )
    private val caller = portCaller(tenant)
    private val title = "title" to TypedValue.Text("neu")
    private val done = "done" to TypedValue.Bool(true)

    init {
        stub.activate(tenant, """{"formatVersion":"1","packageId":"rechnen","version":"1","schemaRefs":["note"],
            "rules":[{"ruleId":"summary","typeId":"note","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"summary","value":{"op":"attr","source":"resource","name":"title"}}}]}""")
    }

    /** Ohne Wirkung und mit einem Ereignis; dieselben Befehle an `done` wirken. */
    @Test
    fun `ein Principal aendert die Eingabe ohne Pruefung nicht`() {
        fun create(command: String, value: Pair<String, TypedValue>) =
            neutral.create(caller, ObjectCreation(command, "note", mapOf(value)))
        fun update(command: String, value: Pair<String, TypedValue>) =
            neutral.update(caller, ObjectUpdate(command, "note", stored.id, 1, mapOf(value)))
        val calls = mapOf<String, (Pair<String, TypedValue>) -> Any>(
            "OBJECT_CREATE" to { create("anlegen-${it.first}", it) },
            "OBJECT_UPDATE" to { update("aendern-${it.first}", it) },
        )
        for ((action, call) in calls) {
            val before = state.snapshot()
            assertUnavailableAtPort(action) { call(title) }
            assertEquals(before.objects, state.objects, action)
            assertEquals(before.outbox, state.outbox, action)
            assertEquals(before.jobs, state.jobs, action)
            assertEquals(before.commands, state.commands, action)
            val event = state.audit.drop(before.audit.size).single()
            assertEquals(listOf(action, "REJECTED", "POLICY_UNAVAILABLE", Actor("https://idp.example", "principal")),
                listOf(event.action, event.outcome, event.reasonCode, event.actor))
            call(done)
            assertEquals("EXECUTED", state.audit.last().outcome, action)
        }
    }

    /** Wie am Port; die Abweisung trägt das Ereignis des Prozesses. */
    @Test
    fun `ein Prozess aendert die Eingabe ohne Pruefung nicht`() {
        for ((command, action) in listOf(CREATE to "OBJECT_CREATE", UPDATE to "OBJECT_UPDATE")) {
            fun fields(value: Pair<String, TypedValue>) = if (command == CREATE) create(value) else update(value)
            val rejection = rejected(command, fields(title), neutral)
            assertEquals(listOf("POLICY_UNAVAILABLE", "POLICY_UNAVAILABLE", null),
                listOf(rejection.reasonCode, rejection.message, rejection.cause), command)
            assertProcessEvent(rejection.event, action, "REJECTED", "POLICY_UNAVAILABLE")
            assertEquals(CommandResult.Outcome.APPLIED, run(command, fields(done), neutral).outcome, command)
        }
    }

    /**
     * Das Zurückschreiben einer Berechnung schreibt dieselbe Eingabe und einen vom Modell gelesenen Wert, auch wenn das
     * Modell nicht auswertbar ist. Die Wiederholung bei nicht verfügbarem Rechtevergleich prüft
     * `RecalculationUnknownRejectionTest`.
     *
     * @spec SPEC-440 Nr. 6 b) `actor` der Neuberechnung, Urheber allein in `causes`
     */
    @Test
    fun `das Zurueckschreiben einer Berechnung weist die fehlende Pruefung nicht ab`() {
        val writer = EngineObjectWriter(objects, catalog, OutboxEventWriter(InMemoryOutbox(state)), { Instant.EPOCH },
            UUID::randomUUID, scheduler, versionProvenance = memoryObjects, standCauses = InMemoryStandCauses(state))
        val path = ObjectWriteBack(objects, writer, ObjectMutationHooks(listOf(participant), listOf(guard)),
            InMemoryAudit(state), { Instant.EPOCH }, UUID::randomUUID, UUID::randomUUID)
        var before = stored
        for (failure in listOf(null, BlfException(ErrorCode.POLICY_UNAVAILABLE))) {
            rightsFailure = failure
            val job = RecalculationJob(tenant, UUID.randomUUID(), stored.id, "note", RuleVersion("rechnen", "1"),
                RecalculationCause.Change(stored.id), before.version, causes, RecalculationStatus.IN_PROGRESS, 0,
                Instant.EPOCH, 1, null)
            val text = TypedValue.Text("Version ${before.version}")
            val after = before.copy(version = before.version + 1,
                properties = before.properties + mapOf("title" to text, "summary" to text))
            unitOfWork.execute(scope) { tx ->
                path.write(tx, job, before, after, mapOf("title" to causes, "summary" to causes))
            }
            assertEquals(after, current())
            val event = state.audit.last()
            assertEquals(listOf("EXECUTED", null, Actor("system", "recalculation")),
                listOf(event.outcome, event.reasonCode, event.actor))
            assertEquals(causes.actors, state.outbox.last().second.causes.actors)
            before = after
        }
    }
}
