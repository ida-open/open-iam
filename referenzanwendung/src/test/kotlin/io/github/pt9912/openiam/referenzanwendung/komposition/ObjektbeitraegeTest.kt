package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.identity.RecordDormancy
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.CalculationMessaging
import io.github.pt9912.openiam.referenzanwendung.Freigabe
import io.github.pt9912.openiam.referenzanwendung.ModulstartDatenbank
import io.github.pt9912.openiam.referenzanwendung.ReferenceBrokerReceptionTest
import io.github.pt9912.openiam.referenzanwendung.Referenzschema
import io.github.pt9912.openiam.referenzanwendung.TabellenDatenbank
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Angaben und Beiträge der vollen Anwendung an den Baustein [Objekte]. Jede Angabe weicht von der Vorgabe ab und wirkt
 * an einem Port der Anwendung. Die Bestände liegen im Speicher.
 */
class ObjektbeitraegeTest {
    private val tenant = TenantId("objektbeitraege")
    private val signing = Freigabe()
    private var registry = Referenzwerte.registry(listOf(Types), "referenzanwendung")
    private val database by lazy { TabellenDatenbank(Referenzschema.registry(registry).toByteArray()) }
    private var now = Instant.parse("2026-12-08T12:00:00Z")

    /** @spec SPEC-443 Die Aufzeichnung eines Befehls gilt bis zum Ende ihrer Aufbewahrung an der Uhr der Anwendung. */
    @Test
    fun `eine Befehlskennung gilt bis zum Ende der eingestellten Aufbewahrung`() {
        app(commandRetentionDays = 1).use { app ->
            prepare(app)
            val first = create(app, "anlage")
            assertEquals(first, create(app, "anlage"))

            now += Duration.ofDays(1).plusSeconds(1)

            assertNotEquals(first, create(app, "anlage"))
        }
    }

    @Test
    fun `Gruppe und Lease der Anwendung gelten für Aktivierung und Übernahme`() {
        app(claimSize = 1, leaseDuration = Duration.ofMinutes(7), groupSize = 1).use { app ->
            prepare(app)
            create(app, "erste")
            create(app, "zweite")
            activate(app)

            val work = { app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant)) }
            assertEquals(WorkResult(1, true), work())
            work()

            val job = checkNotNull(app.recalculation.claim(tenant)).single()
            assertEquals(now + Duration.ofMinutes(7), job.leaseUntil)
        }
    }

    /** @spec SPEC-057 SEC-05 (c) Die Grenzen der Anwendung gelten in der Neuberechnung, und der Abbruch ist gemeldet. */
    @Test
    fun `die Grenzen der Anwendung brechen die Neuberechnung mit gemeldeter Grenze ab`() {
        val lines = mutableListOf<LogEntry>()
        val observer = object : ObservabilityPort by MemoryObservability(null) {
            override fun log(entry: LogEntry) {
                lines += entry
            }
        }
        app(limits = EngineLimits(maxInputBytes = 2), observability = observer).use { app ->
            prepare(app)
            activate(app)
            app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant))
            create(app, "anlage")

            val job = checkNotNull(app.recalculation.claim(tenant)).single()

            assertEquals(JobOutcome.RETRY, app.recalculation.process(job))
            assertEquals(listOf("maxInputBytes"), lines.mapNotNull { it.fields["limit"] })
        }
    }

    /**
     * Mit Messaging hält die Änderung allein ihre offene Ursache fest. Die Abfrage des Nachholens führt das
     * Datenbank-Double nicht; der Fall liest deshalb dessen Aufbewahrung.
     */
    @Test
    fun `mit Messaging legt eine Anlage keinen Auftrag an und das Nachholen führt die eingestellte Aufbewahrung`() {
        val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration {}
        }
        val messaging = CalculationMessaging(
            ReferenceBrokerReceptionTest.PublisherProbe(BrokerVerdict.VERIFIED), observer,
            retentionDays = 1,
        )
        app(messaging = messaging).use { app ->
            prepare(app)
            activate(app)
            app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant))
            create(app, "anlage")
            assertEquals(emptyList<Any>(), database.rows("blf_recalculation_job"))
            assertEquals(Duration.ofDays(1), app.recalculationCatchup.held("retention"))
        }
    }

    /** Die Abstände des Workers sind von außen nur über die Wanduhr sichtbar; der Fall liest deshalb seine Angaben. */
    @Test
    fun `der Worker der Anwendung führt ihren Abstand des Nachholens und ihre Ereignisverarbeitung`() {
        app(cleanupInterval = Duration.ofHours(5)).use { app ->
            app.worker().use { worker ->
                assertEquals(Duration.ofHours(5), worker.held("catchupInterval"))
                assertSame(app.eventProcessing, worker.held("events") as BackgroundWorkPort)
            }
        }
    }

    /** Die Teilnehmer der Module laufen vor den weiteren der Installation, und diese in ihrer Reihenfolge. */
    @Test
    fun `weitere Teilnehmer laufen in der Reihenfolge der Anwendung`() {
        val called = mutableListOf<String>()
        val participants = listOf("erster", "zweiter").map { name ->
            MutationParticipant { _, _, _ -> called += name }
        }
        app(participants = participants).use { app ->
            prepare(app)
            create(app, "anlage")
            assertEquals(listOf("erster", "zweiter"), called)
        }
    }

    /** Die Module legen Wurzel und Person an. Dieselbe Wurzel weist der Objektport als verwalteten Typ ab. */
    @Test
    fun `Wurzel und Person entstehen allein über die Modulanlagen der Anwendung`() {
        app().use { app ->
            prepare(app)
            val direct = assertThrows<BlfException> {
                app.commands.create(caller(), ObjectCreation("direkt", "org_unit", emptyMap()))
            }
            assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED, direct.code)
            assertEquals(1L, checkNotNull(app.organisationRootCreation).create(caller(), "wurzel", "Betrieb").version)
            assertEquals(1L, checkNotNull(app.personCreation).create(caller(), "person", emptyMap()).version)
            assertEquals(listOf("\"Betrieb\""), database.rows("obj_org_unit").map { it["a_name"] })
            assertEquals(1, database.rows("iam_identity_lifecycle").size)
        }
    }

    /** Die Quelle führt den Vornamen; der Wächter der Identität liest das in der Transaktion der Änderung. */
    @Test
    fun `der Wächter der Identität hält ein Attribut seiner Quelle am Objektport`() {
        app().use { app ->
            prepare(app)
            val person = checkNotNull(app.personCreation)
                .create(caller(), "person", mapOf("x_given_name" to TypedValue.Text("Ada"))).identityId
            val source = RecordValue.Uuid(UUID(0, 4))
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                val records = PostgresRecordStore()
                records.insert(tx, tenant, "iam_source", Record(mapOf(
                    "source_id" to source, "state" to TypedValue.Text("ACTIVE"),
                    "effective_version" to TypedValue.Integer(1), "version" to TypedValue.Integer(1),
                )))
                records.insert(tx, tenant, "iam_source_configuration", Record(mapOf(
                    "source_id" to source, "config_version" to TypedValue.Integer(1),
                    "columns" to RecordValue.Json("""[{"attributeId":"x_given_name","led":true}]"""),
                )))
                records.insert(tx, tenant, "iam_source_link", Record(mapOf(
                    "source_id" to source, "link_id" to RecordValue.Uuid(UUID(0, 5)),
                    "identity_id" to RecordValue.Uuid(person), "key_id" to TypedValue.Text("k1"),
                    "correlation_mac" to TypedValue.Text("mac"), "version" to TypedValue.Integer(1),
                )))
            }
            val change = ObjectUpdate("vorname", "identity", person, 1, mapOf("x_given_name" to TypedValue.Text("Eva")))

            val rejected = assertThrows<BlfException> { app.commands.update(caller(), change) }

            assertEquals(ErrorCode.ATTRIBUTE_SOURCE_MANAGED, rejected.code)
        }
    }

    /** Ohne Schlüssel hätte der Befehl keinen Inhaltsvergleich, ohne Formen bliebe der Klartext am Schreibweg stehen. */
    @Test
    fun `die Anwendung pseudonymisiert ein angelegtes Attribut mit ihrem Schlüssel`() {
        registry = Referenzwerte.registry(listOf(SecretTypes), "referenzanwendung")
        val keys = MemoryPseudonymKeys(null)
        keys.introduce(tenant, "k1", KeyPurpose.MAC, 256, now.minusSeconds(20))
        app(pseudonymKeys = keys).use { app ->
            prepare(app)
            app.commands.create(
                caller(), ObjectCreation("anlage", TYPE, mapOf("secret" to TypedValue.Text("Ada"))),
            )
            val stored = database.rows("obj_$TYPE").single()["a_secret"].toString()
            assertTrue(stored.startsWith("D1.k1."), stored)
        }
    }

    @Test
    fun `eine Anlage startet den Prozess des aktiven Pakets im selben Commit`() {
        app().use { app ->
            prepare(app)
            activate(app, PROCESS)
            create(app, "anlage")
            assertEquals(listOf("anzeige"), database.rows("blf_process_instance").map { it["definition_id"] })
        }
    }

    /** Die Auswertung liest über eine Beziehung, bis ein Ruheeintrag sie ausnimmt. */
    @Test
    fun `eine ruhende Beziehung trägt keine Auswertung`() {
        app().use { app ->
            prepare(app)
            activate(app, PATH)
            val subject = create(app, "erste")
            val target = create(app, "zweite")
            val cause = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                app.relations.insert(
                    tx, tenant, RelationInstance(tenant, UUID(0, 1), "leitung", subject, target, 1), cause,
                )
            }
            fun matched() = app.runtime.evaluate(caller(), EvaluationRequest(
                tenant, caller().correlationId, "probe", null, null, null, TYPE, subject,
            )).trace.matchedRuleIds
            assertEquals(listOf("leitung"), matched())

            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                PostgresRecordStore().insert(tx, tenant, RecordDormancy.TABLE, Record(mapOf(
                    "entry_id" to RecordValue.Uuid(UUID(0, 2)), "identity_id" to RecordValue.Uuid(UUID(0, 3)),
                    "kind" to TypedValue.Text("RELATION"), "link_key" to TypedValue.Text("leitung"),
                    "relation_type_id" to TypedValue.Text("leitung"), "source_id" to RecordValue.Uuid(subject),
                    "target_id" to RecordValue.Uuid(target), "party_person_ids" to RecordValue.Json("[]"),
                    "since" to RecordValue.DateTime(now), "version" to TypedValue.Integer(1),
                )))
            }

            assertEquals(ErrorCode.EVALUATION_BASIS_DORMANT, assertThrows<BlfException> { matched() }.code)
        }
    }

    private fun Any.held(name: String): Any? =
        javaClass.getDeclaredField(name).also { it.isAccessible = true }.get(this)

    private fun app(
        commandRetentionDays: Int = DefaultCommandLedger.DEFAULT_RETENTION_DAYS,
        claimSize: Int = RecalculationRunner.RECALCULATION_CLAIM_SIZE,
        leaseDuration: Duration = RecalculationRunner.ORDER_LEASE_DURATION,
        groupSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
        cleanupInterval: Duration = RecalculationWorker.EVENT_CAUSES_CLEANUP_INTERVAL,
        messaging: CalculationMessaging? = null,
        limits: EngineLimits = EngineLimits(),
        observability: ObservabilityPort? = null,
        pseudonymKeys: PseudonymKeyProvider? = null,
        participants: List<MutationParticipant> = emptyList(),
    ) = Basiskomposition(
        database::open, GRANTS, Clock { now }, registry = registry, commandRetentionDays = commandRetentionDays,
        claimSize = claimSize, leaseDuration = leaseDuration, eventCausesCleanupBatchSize = groupSize,
        eventCausesCleanupInterval = cleanupInterval, calculationMessaging = messaging,
        furtherParticipants = participants, engineLimits = limits, engineObservability = observability,
        persistence = PersistenceSettings(connections = 1),
        identityLookupKeys = ModulstartDatenbank.lookupKeys, identityDeletionArchive = ModulstartDatenbank.archive(),
        identityMarkArchive = ModulstartDatenbank.archive(), pseudonymKeys = pseudonymKeys,
    )

    private fun prepare(app: Basiskomposition) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), signing.eintraege)
    }

    private fun activate(app: Basiskomposition, content: String = COPY) {
        val file = content.toByteArray()
        val stand = app.rules.submit(caller(), file, signing.nachweis(tenant, file)).stand
        app.rules.activate(caller(), stand.packageId, stand.version, stand.digest)
    }

    private fun create(app: Basiskomposition, commandId: String): UUID = app.commands.create(
        caller(), ObjectCreation(commandId, TYPE, mapOf("name" to TypedValue.Text("Ada"))),
    ).objectId

    private fun caller() = SecurityContext(
        principalId = "admin", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = now,
        correlationId = UUID(0, 1).toString(),
    )

    private object Types : TypeModuleProvider {
        override val types = listOf(Beitragsprobe::class.java)
    }

    private object SecretTypes : TypeModuleProvider {
        override val types = listOf(Geheimnisprobe::class.java)
    }

    private companion object {
        const val TYPE = "beitragsprobe"
        const val COPY = """{"formatVersion":"1","packageId":"probe","version":"1","schemaRefs":["$TYPE"],
            "rules":[{"ruleId":"copy","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"copy","value":{"op":"attr","source":"resource","name":"name"}}}]}"""

        /** Ein Prozess je Anlage mit einer Regel als einzigem Schritt. */
        const val PROCESS = """{"formatVersion":"1","packageId":"probe","version":"1","schemaRefs":["$TYPE"],
            "rules":[{"ruleId":"ja","typeId":"$TYPE","effect":{"kind":"DECIDE","decision":"JA","explanation":"ja"}}],
            "processes":[{"id":"anzeige","retryPolicy":{"maxAttempts":"1"},
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"CREATED"},
            "steps":[{"stepId":"ja","type":"EVALUATE_RULE","ruleId":"ja"}]}]}"""

        /** Die Regel trifft, wenn das Ziel von `leitung` Ada heißt. */
        const val PATH = """{"formatVersion":"1","packageId":"probe","version":"1","schemaRefs":["$TYPE"],
            "rules":[{"ruleId":"leitung","typeId":"$TYPE","when":{"op":"eq","args":[
            {"op":"attr","source":"resource","name":"name","path":["leitung"]},
            {"op":"literal","type":"TEXT","value":"Ada"}]},
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"ja"}}]}"""
        val GRANTS = Referenzwerte.GRANTS + listOf(
            Grant("iam-admin", "object.create", TYPE), Grant("iam-admin", "object.read", TYPE),
           
            Grant("iam-admin", "object.create", "org_unit"),
            Grant("iam-admin", "organisation.manage", "org_unit"),
        )
    }
}

@ObjectType("beitragsprobe")
private data class Geheimnisprobe(@Pseudonymized(PseudonymizationMode.DETERMINISTIC) val secret: String?)

@ObjectType("beitragsprobe")
@Relation(id = "leitung", target = "beitragsprobe", min = 0, max = 1)
private data class Beitragsprobe(val name: String?, @Calculated val copy: String?)
