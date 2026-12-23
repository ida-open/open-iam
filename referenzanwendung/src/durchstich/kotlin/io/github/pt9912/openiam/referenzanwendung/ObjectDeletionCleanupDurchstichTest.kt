package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Attribute
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresVaultSetup
import io.github.pt9912.openiam.blf.policy.Grant
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.SQLException
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der gebundene Objektbefehl bereinigt den Kernanteil von E2E-011 in der echten PostgreSQL-Transaktion. */
@ExtendWith(ReferenzStartarchiv::class)
class ObjectDeletionCleanupDurchstichTest {
    private val tenant = TenantId("deletion-probe")
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.now()
    private val caller = SecurityContext(
        "operator", "USER", "https://idp.example", tenant.value, null, setOf("write"),
        now, UUID.randomUUID().toString(),
    )
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(caller.issuer, caller.principalId)))
    private val registry = TypeRegistry.register("referenzanwendung", listOf(DeletionProbeTypes))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val attribute = AttributeContext(tenant, TYPE, "phone")
    private val values = mapOf("name" to TypedValue.Text(NAME))
    private val calculationDate = ObjectValue.Date(LocalDate.parse("2030-07-14"))

    /**
     * @spec SPEC-125 d) Objekt, Historie, Tresorreferenzen und Vermerke
     * @spec SPEC-443 Nr. 7 Digestentzug
     */
    @Test
    fun `Löschen gibt historische Referenzen und wartende Werte atomar frei`(@TempDir work: Path) {
        val url = installDerivedSchema("deletion_cleanup", Referenzschema.registry(registry), work)
        installVaultRoles(url)
        val failNext = AtomicReference<String>()
        val grants = listOf("object.create", "object.delete", "object.read").map { Grant("write", it, TYPE) } +
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("write", it, typeId = null) }
        Basiskomposition(
            { DriverManager.getConnection(url.substringBefore('?'), "deletion_app", "") },
            grants = grants, registry = registry,
                identityLookupKeys = ReferenzStartarchiv.keys,
                identityDeletionArchive = ReferenzStartarchiv.archive,
                identityMarkArchive = ReferenzStartarchiv.archive,
                clock = { now },
            lease = { take -> { failWrite(take(), failNext) } },
        ).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) {
                app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
            }
            val create = ObjectCreation("seed", TYPE, values)
            val removed = app.commands.create(caller, create).objectId
            val retained = app.commands.create(caller, ObjectCreation(
                "retained", TYPE, mapOf("name" to TypedValue.Text("Fortbestehend")),
            )).objectId
            val change = UUID.randomUUID()
            val stand = activateDeletionRule(app, tenant, caller, TYPE)
            val job = waitingJob(removed, change, stand)
            seed(app, removed, retained, change, job)
            val deletion = ObjectDeletion("delete", TYPE, removed, 4)

            val before = snapshot(url)
            assertTrue(before.getValue(STAND_CAUSES).count { removed.toString() in it } >= 2)
            assertTrue(before.getValue(STAND_CAUSES).count { retained.toString() in it } >= 2)
            assertEquals(4, before.getValue(HISTORY).count { removed.toString() in it })
            assertEquals(2, before.getValue(FORMS).size)
            assertEquals(3, before.getValue(VALUE_FORMS).size)
            assertEquals(2, before.getValue(VALUE_FORMS).count { removed.toString() in it })
            assertTrue(before.getValue(BLOCKS).any { CANARY in it })
            assertTrue(before.getValue(BLOCKS).any { "2030-07-14" in it })
            assertTrue(before.getValue(OUTBOX).isNotEmpty())
            assertEquals(listOf(3L, 1L), references(app))

            val auditSizeAfterFailure = assertFailedDeletes(app, deletion, failNext, url, before)

            val result = app.commands.delete(caller, deletion)
            assertEquals(5L, result.version)
            assertEquals(listOf(1L, null), references(app))
            val after = snapshot(url)
            assertDeletionState(before, after, removed, retained, auditSizeAfterFailure)

            assertEquals(result, app.commands.delete(caller, deletion))
            assertEquals(after, snapshot(url))
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
                app.commands.create(caller, create)
            }.code)

            assertWorkerCompletesWithoutRestoringDeletedData(app, url, job.jobId)
            assertWorkerRetainsToken(app, retained, stand)

            assertEquals(4L, app.commands.delete(caller, ObjectDeletion("delete-last", TYPE, retained, 3)).version)
            assertEquals(listOf(null, null), references(app))
            val emptied = snapshot(url)
            assertTrue(emptied.getValue(STAND_CAUSES).none { removed.toString() in it || retained.toString() in it })
            assertTrue(emptied.getValue(FORMS).isEmpty() && emptied.getValue(VALUE_FORMS).isEmpty())
        }
    }

    private fun assertDeletionState(
        before: Map<String, List<String>>,
        after: Map<String, List<String>>,
        removed: UUID,
        retained: UUID,
        auditSizeAfterFailure: Int,
    ) {
        val oldOutbox = before.getValue(OUTBOX)
        assertEquals(before.getValue(OBJECTS).filterNot { removed.toString() in it }, after.getValue(OBJECTS))
        assertEquals(before.getValue(HISTORY).filterNot { removed.toString() in it }, after.getValue(HISTORY))
        for (table in listOf(FORMS, VALUE_FORMS)) {
            assertEquals(listOf(before.getValue(table).single { retained.toString() in it }), after.getValue(table))
        }
        assertTrue(after.getValue(BLOCKS).isEmpty())
        assertEquals(listOf(before.getValue(CAUSES).single { retained.toString() in it }), after.getValue(CAUSES))
        assertEquals(before.getValue(STAND_CAUSES).filterNot { removed.toString() in it }, after.getValue(STAND_CAUSES))
        assertEquals(before.getValue(JOBS), after.getValue(JOBS))
        assertEquals(1, after.getValue(DELETIONS).size)
        assertTrue(removed.toString() in after.getValue(DELETIONS).single())
        assertTrue(after.getValue(OUTBOX).containsAll(oldOutbox))
        assertEquals(oldOutbox.size + 1, after.getValue(OUTBOX).size)
        assertEquals(auditSizeAfterFailure + 1, after.getValue(AUDIT).size)
        after.values.flatten().forEach { assertFalse(NAME in it || CANARY in it || PRIVATE in it) }
        listOf(DELETIONS, OUTBOX, AUDIT, COMMANDS).flatMap(after::getValue).forEach { assertFalse(SHARED in it) }
    }

    private fun installVaultRoles(url: String) {
        DriverManager.getConnection(url).use { admin ->
            admin.createStatement().use { sql ->
                sql.execute("CREATE ROLE deletion_vault_owner NOLOGIN; CREATE ROLE deletion_app LOGIN")
                sql.execute(PostgresVaultSetup.sql("deletion_vault_owner", "deletion_app"))
                sql.execute("GRANT USAGE ON SCHEMA public TO deletion_app")
                sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO deletion_app")
            }
        }
    }

    private fun assertWorkerCompletesWithoutRestoringDeletedData(app: Basiskomposition, url: String, jobId: UUID) {
        val claim = checkNotNull(app.recalculation.claim(tenant)).single()
        assertEquals(jobId, claim.jobId)
        val beforeWork = snapshot(url)
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(claim))
        app.unitOfWork.execute(scope) {
            assertEquals(RecalculationStatus.COMPLETED, jobs.find(it, tenant, jobId, false)?.status)
        }
        assertEquals(beforeWork - JOBS, snapshot(url) - JOBS)
    }

    private fun assertWorkerRetainsToken(app: Basiskomposition, id: UUID, stand: RuleVersion) {
        val job = waitingJob(id, id, stand)
        app.unitOfWork.execute(scope) { jobs.insert(it, tenant, job) }
        val claim = checkNotNull(app.recalculation.claim(tenant)).single()
        assertEquals(job.jobId, claim.jobId)
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(claim))
        app.unitOfWork.execute(scope) { tx ->
            val stored = checkNotNull(objects.find(tx, tenant, TYPE, id, false))
            assertEquals(3L, stored.version)
            assertTrue(stored.properties["summary"] == stored.properties["name"])
            assertTrue(stored.properties["phone"] == PseudonymizedValue("T1.$SHARED"))
        }
        assertEquals(listOf(2L, null), references(app))
    }

    private fun assertFailedDeletes(
        app: Basiskomposition,
        deletion: ObjectDeletion,
        failNext: AtomicReference<String>,
        url: String,
        before: Map<String, List<String>>,
    ): Int {
        failNext.set("SELECT blf_vault.release_ref(")
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> {
            app.commands.delete(caller, deletion)
        }.code)
        assertNull(failNext.get())
        val beforeAuditFailure = snapshot(url)
        assertEquals(before - AUDIT, beforeAuditFailure - AUDIT)
        assertEquals(before.getValue(AUDIT).size + 1, beforeAuditFailure.getValue(AUDIT).size)

        failNext.set("INSERT INTO blf_audit (")
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            app.commands.delete(caller, deletion)
        }.code)
        assertNull(failNext.get())
        assertEquals(beforeAuditFailure, snapshot(url))
        return beforeAuditFailure.getValue(AUDIT).size
    }

    private fun seed(app: Basiskomposition, removed: UUID, retained: UUID, change: UUID, job: RecalculationJob) =
        app.unitOfWork.execute(scope) { tx ->
            app.pseudonymVault.insert(tx, tenant, entry(SHARED, 3, 1))
            app.pseudonymVault.insert(tx, tenant, entry(PRIVATE, 1, 2))
            val first = checkNotNull(objects.find(tx, tenant, TYPE, removed, true))
            val phone = "phone" to PseudonymizedValue("T1.$SHARED")
            val email = "D1.mac.${"A".repeat(43)}"
            assertTrue(objects.updateFixture(tx, tenant, first.copy(version = 2, properties = values + phone), 1, emptyMap()))
            val former = "D1.mac.${"B".repeat(42)}A"
            val determined = values + phone + ("calculation_date" to calculationDate) +
                ("email" to PseudonymizedValue(former))
            assertTrue(objects.updateFixture(tx, tenant, first.copy(version = 3, properties = determined), 2,
                mapOf("email" to listOf(EqualityForm("mac", former)))))
            val current = first.copy(version = 4, properties = values + mapOf(
                "phone" to PseudonymizedValue("T1.$PRIVATE"), "email" to PseudonymizedValue(email),
                "calculation_date" to UndeterminedValue,
            ))
            assertTrue(objects.updateFixture(tx, tenant, current, 3, mapOf("email" to listOf(EqualityForm("mac", email)))))
            val second = checkNotNull(objects.find(tx, tenant, TYPE, retained, true))
            val kept = "D1.mac.${"C".repeat(42)}A"
            val own = second.properties + phone + ("email" to PseudonymizedValue(kept))
            assertTrue(objects.updateFixture(tx, tenant, second.copy(version = 2, properties = own), 1,
                mapOf("email" to listOf(EqualityForm("mac", kept)))))

            jobs.insert(tx, tenant, job)
            jobs.addOpenCause(tx, tenant, openCause(removed, change, listOf(job.jobId)))
            jobs.addOpenCause(tx, tenant, openCause(removed, UUID.randomUUID(), null))
            jobs.addOpenCause(tx, tenant, openCause(retained, change, null))
            assertTrue(jobs.putBlock(tx, tenant, RecalculationBlock(
                tenant, removed, "summary", TypedValue.Text(CANARY), emptyList(), causes, emptyList(), now, 1,
            ), expectedVersion = null))
            assertTrue(jobs.putPortableBlock(tx, tenant, PortableRecalculationBlock(
                RecalculationBlockKey(tenant, removed, "calculation_date"),
                calculationDate, emptyList(), causes, emptyList(), now, 1,
            ), expectedVersion = null))
        }

    private fun openCause(id: UUID, change: UUID, work: List<UUID>?) =
        OpenInputCause(tenant, change, id, "name", null, null, change, 1, change, causes, work)

    private fun waitingJob(id: UUID, change: UUID, version: RuleVersion) = RecalculationJob(
        tenant, UUID.randomUUID(), id, TYPE, version, change, 1, causes,
        RecalculationStatus.PENDING, 0, now, 0, null,
    )

    private fun entry(token: String, refs: Long, marker: Byte) =
        VaultEntry(attribute, token, listOf(VaultLookup("mac", byteArrayOf(marker))), "seal", byteArrayOf(marker), refs)

    private fun references(app: Basiskomposition): List<Long?> =
        app.unitOfWork.execute(scope) { tx ->
            listOf(SHARED, PRIVATE).map { app.pseudonymVault.get(tx, tenant, attribute, it)?.refCount }
        }

    private fun snapshot(url: String): Map<String, List<String>> = DriverManager.getConnection(url).use { connection ->
        TABLES.associateWith { table ->
            connection.prepareStatement("SELECT row_to_json(t)::text FROM $table AS t WHERE tenant_id = ? ORDER BY 1")
                .use { query ->
                    query.setString(1, tenant.value)
                    query.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
                }
        }
    }

    private fun failWrite(connection: Connection, next: AtomicReference<String>): Connection =
        object : Connection by connection {
            override fun prepareStatement(sql: String): PreparedStatement {
                val prefix = next.get()
                if (prefix != null && sql.startsWith(prefix) && next.compareAndSet(prefix, null)) {
                    throw SQLException("Schreibprobe", "08000")
                }
                return connection.prepareStatement(sql)
            }
        }

    private companion object {
        const val TYPE = "deletion_probe"
        const val OBJECTS = "obj_deletion_probe"
        const val HISTORY = "obj_deletion_probe_history"
        // SPEC-256 Nr. 9: erste 16 Hexziffern von SHA-256 über deletion_probe.email.
        const val FORMS = "pfm_c43b2bb18e859677"
        const val VALUE_FORMS = "pfv_c43b2bb18e859677"
        const val CAUSES = "blf_open_input_cause"
        const val BLOCKS = "blf_recalculation_block"
        const val JOBS = "blf_recalculation_job"
        const val OUTBOX = "blf_outbox"
        const val AUDIT = "blf_audit"
        const val COMMANDS = "blf_command"
        const val DELETIONS = "blf_deletion_log"
        const val NAME = "Synthese-Name"
        const val CANARY = "Synthese-Basiswert"
        val SHARED = "A".repeat(43)
        val PRIVATE = "Q".repeat(43)
        const val STAND_CAUSES = "blf_stand_cause"
        val TABLES = listOf(OBJECTS, HISTORY, FORMS, VALUE_FORMS, CAUSES, STAND_CAUSES, BLOCKS, JOBS, OUTBOX, AUDIT, COMMANDS, DELETIONS,
            "blf_vault.blf_vault_entry", "blf_vault.blf_vault_lookup")
    }
}

private object DeletionProbeTypes : TypeModuleProvider {
    override val types = listOf(DeletionProbe::class.java)
}

@ObjectType("deletion_probe")
private data class DeletionProbe(
    val name: String,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val phone: String?,
    @Unique @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val email: String?,
    @Calculated val summary: String?,
    @Calculated @Attribute("calculation_date") val calculationDate: LocalDate?,
)
