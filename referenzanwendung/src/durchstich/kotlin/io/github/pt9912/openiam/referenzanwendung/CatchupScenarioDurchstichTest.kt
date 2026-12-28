package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import java.nio.file.Path
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Das Double hält die bestätigten Nachrichten über die Lebensdauer der gespeicherten Zeilen hinaus. */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CatchupScenarioDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture
    private val scenario = CatchupScenario.load()
    private val setup = scenario.fields("setup")
    private val expected = scenario.fields("expected")
    private val steps = (scenario["steps"] as List<*>).map { it as ScenarioFields }

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("catchup_scenario", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("catchup-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * @spec SPEC-085 E2E-042, Teil am Kern mit Broker-Double; Lauf distributed: slice-512
     * @spec SPEC-083 Schritte und fachliche Erwartungen aus dem Fixture
     */
    @Test
    fun `Wertänderung und entfernte Relation wirken auch nach Ablauf der Aufbewahrung genau einmal`() {
        val commands = steps.filter { "command" in it }.map { it.fields("command") }
        assertEquals(listOf("update", "deleteRelation"), commands.map { it["operation"] })
        for (command in commands) {
            for (purge in listOf(false, true)) runCase(command, purge)
        }
    }

    /** @spec SPEC-085 E2E-042 Gegenprobe am selben Prozess innerhalb der Frist */
    @Test
    fun `rechtzeitiges Ereignis startet den Beobachter genau einmal`() {
        val command = steps.first { "command" in it }.fields("command")
        fixture("catchup_timely").use { test ->
            val change = prepare(test, command)
            val row = change.single()
            assertEquals("ObjectChanged.v2", row.type)
            test.deliver(row, CalculationGraphFixture.PROCESS_SUBSCRIPTION)
            assertEquals(listOf("input_change"), test.instancesFrom(row))
        }
    }

    private fun fixture(name: String): MutationRightsFixture {
        val days = (setup["retentionDays"] as Long).toInt()
        return MutationRightsFixture(
            url, name, archive.archive(), messaging = CalculationMessaging(ProbeBrokerPublisher(), BrokerSignalsProbe(), days),
        )
    }

    private fun read(test: MutationRightsFixture) = with(test) {
        val reader = context.copy(permissions = setOf(setup["permission"] as String))
        app.queries.get(reader, MutationRightsModel.TYPE, probe)
    }

    private fun prepare(test: MutationRightsFixture, command: ScenarioFields): List<OutboxEntry> = with(test) {
        val link = seedRelation(MutationRightsModel.LINK, probe, otherIdentity)
        activate("1", null)
        val rules = activateBytes(rules())
        drainActivations()
        drainCalculations()
        activateBytes(MutationRightsModel.bytes("2", true, catchupPermission = setup["permission"] as String))
        drainActivations()
        drainCalculations()
        assertEquals(expected["snapshotVersion"], rules.version)
        assertEquals(TypedValue.Text(setup["input"] as String) to false, summary(probe))
        read(test)
        val previous = pending().map { it.eventId }.toSet()
        check(command["port"] == "commands")
        val value = command.fields("input")["value"] as String
        when (command["operation"]) {
            "update" -> updateIdentity(otherIdentity, "x_given_name", value, "change", context)
            "deleteRelation" -> {
                check(value == "input")
                app.commands.deleteRelation(context, RelationDeletion("remove", MutationRightsModel.LINK, link.relationId, 1))
            }
            else -> error("Unbekannter Befehl: $command")
        }
        pending().filter { it.eventId !in previous && it.type in setOf("ObjectChanged.v2", "RelationChanged.v2") }
            .also { check(it.isNotEmpty()) }
    }

    private fun runCase(command: ScenarioFields, purge: Boolean) {
        val update = command["operation"] == "update"
        val signals = BrokerSignalsProbe()
        val days = setup["retentionDays"] as Long
        val messaging = CalculationMessaging(ProbeBrokerPublisher(), signals, days.toInt())
        MutationRightsFixture(url, "catchup_${if (update) "value" else "link"}_$purge", archive.archive(), messaging = messaging).use { test ->
            val late = test.prepareLate(command, days, purge)
            val causes = late.map { it.aggregateId }.toSet()
            val jobs = test.jobsFor(test.probe).filter { it.cause is RecalculationCause.Change && it.causeId in causes }
            assertEquals(causes, jobs.map { it.causeId }.toSet())
            assertEquals(expected.fields("outbox")["jobs"], jobs.size.toLong())
            assertEquals(expected["snapshotVersion"], jobs.single().ruleVersion.version)
            read(test)
            val before = test.pending().map { it.eventId }.toSet()
            test.calculateAll()
            val fresh = test.pending().single { it.eventId !in before && it.aggregateId == test.probe &&
                it.type == "ObjectChanged.v2" }
            val (value, blocked) = test.summary(test.probe)
            assertEquals(false, blocked)
            if (update) {
                assertEquals(expected.fields("objectState")["change"], (value as TypedValue.Text).value)
            } else {
                assertEquals(expected.fields("objectState")["unlink"], if (value == null) "ABSENT" else value.toString())
            }
            val rejection = assertThrows<BlfException> {
                read(test)
            }
            assertEquals(expected["decisionTrace"], rejection.code.name)
            val action = if (update) "OBJECT_UPDATE" else "RELATION_DELETE"
            val entry = test.auditDrafts().single { it.action == action && it.objectRef.id == causes.single().toString() }
            assertEquals(expected["audit"], entry.outcome)
            resume(test, late, fresh, signals)
            val after = test.jobsFor(test.probe).filter { it.cause is RecalculationCause.Change && it.causeId in causes }
            assertEquals(jobs.map { it.jobId }, after.map { it.jobId })
            assertEquals(RecalculationStatus.COMPLETED, after.single().status)
        }
    }

    private fun MutationRightsFixture.prepareLate(command: ScenarioFields, days: Long, purge: Boolean): List<OutboxEntry> {
        val faults = steps.filter { "fault" in it }.map { it.fields("fault") }
        assertEquals(CatchupScenario.actions.keys, faults.map { it.keys.single() }.toSet())
        check(faults.first().fields("PAUSE_CONSUMER")["role"] == "recalculation")
        val late = prepare(this, command)
        val outbox = PostgresOutboxStore()
        val sent = now
        app.unitOfWork.execute(scope) { tx -> late.forEach { outbox.markSent(tx, tenant, it.eventId, sent) } }
        advance(Duration.parse(faults[1].fields("ADVANCE_CLOCK")["duration"] as String))
        val cutoff = now.minus(Duration.ofDays(days))
        check(cutoff > sent)
        if (purge) {
            check(faults[2].fields("PURGE_OUTBOX")["sentUntil"] == "beforeRetention")
            app.unitOfWork.execute(scope) { tx -> outbox.purgeSent(tx, tenant, cutoff, 100) }
        }
        late.forEach { assertEquals(!purge, present(it)) }
        val work = BackgroundWork.valueOf(faults[3].fields("RUN_WORK")["work"] as String)
        app.recalculationCatchup.runDue(work, WorkScope.Tenant(tenant))
        check(faults.last().fields("RESUME_CONSUMER")["role"] == "recalculation")
        return late
    }

    private fun resume(test: MutationRightsFixture, late: List<OutboxEntry>, fresh: OutboxEntry, signals: BrokerSignalsProbe) {
        for (row in late) {
            for (subscription in listOf(CalculationGraphFixture.SUBSCRIPTION, CalculationGraphFixture.PROCESS_SUBSCRIPTION)) {
                val before = signals.counts.size
                test.deliver(row, subscription)
                val code = signals.counts.drop(before).mapNotNull { it.attributes["code"] }.single()
                assertEquals(expected.fields("outbox")["late"], code)
            }
            assertEquals(expected.fields("processState")["late"], test.instancesFrom(row).size.toLong())
        }
        test.deliver(fresh, CalculationGraphFixture.PROCESS_SUBSCRIPTION)
        val instances = test.instancesFrom(fresh)
        assertEquals(expected.fields("processState")["fresh"], instances.size.toLong())
        assertEquals(listOf("summary_change"), instances)
    }

    private fun MutationRightsFixture.deliver(row: OutboxEntry, subscription: String) {
        val result = checkNotNull(app.calculationIntake).receive(subscription, InboundMessage(row.type, row.headers, row.body))
        assertEquals(IntakeResult.ACKNOWLEDGE, result)
    }

    private fun MutationRightsFixture.pending() = app.unitOfWork.execute(scope) { tx ->
        PostgresOutboxStore().unsent(tx, tenant, null, 100)
    }

    private fun MutationRightsFixture.present(row: OutboxEntry) = app.unitOfWork.execute(scope) { tx ->
        PostgresOutboxStore().trace(tx, tenant, row.eventId) != null
    }

    private fun MutationRightsFixture.instancesFrom(row: OutboxEntry) = connect().use { connection ->
        val event = row.eventId
        val sql = "SELECT definition_id FROM blf_process_instance WHERE tenant_id = ? AND trigger_event_id = ?"
        connection.prepareStatement(sql).use { query ->
            query.setString(1, tenant.value)
            query.setObject(2, event)
            query.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun rules(): ByteArray {
        val type = MutationRightsModel.TYPE
        val link = MutationRightsModel.LINK
        return """
            {"formatVersion":"1","packageId":"catchup","version":"1","schemaRefs":["$type","identity"],
             "rules":[{"ruleId":"summary","typeId":"$type","effect":{
               "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
               "value":{"op":"attr","source":"resource","name":"x_given_name","path":["$link"]}
             }}],
             "processes":[{"id":"input_change","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
               "steps":[{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"60"}]},
              {"id":"summary_change","trigger":{"eventType":"ObjectChanged.v2","typeId":"$type","change":"UPDATED"},
               "steps":[{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"60"}]}]}
        """.trimIndent().toByteArray()
    }
}
