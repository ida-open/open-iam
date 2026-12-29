package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.security.rejection.RejectionLimits
import java.nio.file.Path
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
@Timeout(150)
class IssuerRejectionPostgresTest {
    @TempDir
    lateinit var dir: Path

    private val registry = Basiskomposition.registry()
    private val now = AtomicReference(auditVerifyTime)
    private val installation = TransactionScope.Installation
    private val work = BackgroundWork.ISSUER_REJECTION_SUMMARY
    private val table = "blf_installation_issuer_rejection"

    private fun database(name: String) = AuditVerifierPostgresFixture(
        installDerivedSchema(name, Referenzschema.registry(registry), dir),
    )

    private fun open(
        db: AuditVerifierPostgresFixture, signals: BrokerSignalsProbe? = null,
        source: Clock = Clock { now.get() }, limits: RejectionLimits = RejectionLimits(3, Duration.ofSeconds(2)),
    ) = Basiskomposition(
        db::connect, registry = registry, installationId = AUDIT_VERIFY_INSTALLATION, clock = source,
        identityLookupKeys = ReferenzStartarchiv.keys, identityDeletionArchive = ReferenzStartarchiv.archive,
        identityMarkArchive = ReferenzStartarchiv.archive, engineObservability = signals,
        issuerRejectionLimits = limits,
    )

    private fun Basiskomposition.reject(issuer: String) =
        issuerRejections.record(issuer, "P", null, UUID.randomUUID().toString())

    private fun AuditVerifierPostgresFixture.summaries() =
        chain(installation).map { it.event.draft }.filter { it.action == "ISSUER_REJECTION_SUMMARY" }

    private fun AuditVerifierPostgresFixture.total(issuer: String) = connect().use { connection ->
        connection.prepareStatement("SELECT total, over_count FROM $table WHERE issuer = ?").use { query ->
            query.setString(1, issuer)
            query.executeQuery().use { rows ->
                check(rows.next())
                rows.getLong(1) to rows.getLong(2)
            }
        }
    }

    /**
     * Zwei Instanzen in einem Prozess. Die parallele Arbeit findet bereits einen anderen Aussteller fällig.
     * @spec LH-FA-06 Boundary
     * @spec LH-QA-13 f)
     * @spec SEC-112 (f) Nebenläufigkeit am Port
     * @spec SPEC-352 Nr. 7 e), f), g), j)
     */
    @Test
    fun `zwei Instanzen teilen auch die erste Zählerzeile und schreiben eine gültige Kette`() {
        val db = database("issuer_parallel")
        open(db).use { first ->
            open(db).use { second ->
                repeat(4) { first.reject("J") }
                now.set(now.get().plusSeconds(2))
                val jobs = List<() -> Unit>(10) { i ->
                    { (if (i % 2 == 0) first else second).reject("I") }
                } + listOf<() -> Unit>(
                    { first.issuerRejections.runDue(work, WorkScope.Installation) },
                    { db.append(db.draft(installation, 80, now.get()), now.get(), false) },
                )
                parallel(jobs)
                assertEquals(10L to 7L, db.total("I"))
                assertEquals(3, db.chain(installation).count { it.event.draft.actor.issuer == "I" })
                assertEquals(listOf("J"), db.summaries().map { it.objectRef.id })
                now.set(now.get().plusSeconds(2))
                parallel(listOf(
                    { first.issuerRejections.runDue(work, WorkScope.Installation) },
                    { second.issuerRejections.runDue(work, WorkScope.Installation) },
                    { second.reject("I") },
                ))
                assertEquals(1L to 0L, db.total("I"))
                val summary = checkNotNull(db.summaries().single { it.objectRef.id == "I" }.rejectionSummary)
                assertEquals(7L, summary.count)
                assertTrue(summary.from <= summary.to)
                db.appendCheckpoint(installation, now.get())
                val verified = db.verifier().verifyInstallationChain(null)
                assertEquals(VerificationResult.OK, verified.result, verified.findings.toString())
            }
        }
    }

    /**
     * @spec SPEC-352 Nr. 7 c), d), e), f), g)
     * @spec SPEC-500 CLK-CT-01
     */
    @Test
    fun `zwei Uhren teilen den Zeitbereich und die nachgehende Instanz lässt das alte Fenster geschlossen`() {
        val db = database("issuer_clock")
        val end = auditVerifyTime.plusSeconds(2)
        val earlier = auditVerifyTime.plusMillis(500)
        val later = auditVerifyTime.plusSeconds(1)
        val secondTime = AtomicReference(earlier)
        val newLimits = RejectionLimits(4, Duration.ofSeconds(4))
        open(db).use { first ->
            open(db, source = Clock { secondTime.get() }, limits = newLimits).use { second ->
                repeat(3) { first.reject("I") }
                now.set(later)
                first.reject("I")
                second.reject("I")
                assertEquals(5L to 2L, db.total("I"))
                now.set(end)
                first.issuerRejections.runDue(work, WorkScope.Installation)
                assertEquals(IssuerRejectionSummary(2, earlier, later), db.summaries().single().rejectionSummary)
                secondTime.set(end.minusMillis(1))
                second.reject("I")
                assertEquals(1L to 0L, db.total("I"))
                assertEquals("ISSUER_TENANT_REJECTED", db.chain(installation).last().event.draft.action)
                first.issuerRejections.runDue(work, WorkScope.Installation)
                assertEquals(1, db.summaries().size)
            }
        }
    }

    private fun parallel(jobs: List<() -> Unit>) {
        val ready = CountDownLatch(jobs.size)
        Executors.newFixedThreadPool(jobs.size).use { pool ->
            val futures = jobs.map { job ->
                pool.submit {
                    ready.countDown()
                    check(ready.await(15, TimeUnit.SECONDS))
                    job()
                }
            }
            futures.forEach { it.get(30, TimeUnit.SECONDS) }
        }
    }

    /**
     * Der Worker holt die beim Start fällige Zusammenfassung nach. Im nächsten Abstand folgt die eines anderen
     * Ausstellers. Die Uhr der Erfassung steht bis zur Prüfung des Zählers.
     * @spec LH-FA-06 Boundary
     * @spec SEC-114 (d) Instanzwechsel zwischen zweiter und dritter Abweisung
     * @spec SPEC-352 Nr. 7 d), g), i)
     * @spec SPEC-536
     */
    @Test
    fun `nach dem Upgrade bleiben Zähler beim Neustart und der Worker holt beide Fenster nach`() {
        val db = database("issuer_restart")
        val security = PostgresSchema.deriveExtension(javaClass.classLoader, listOf("blf-security"), emptySet())
            .toByteArray()
        val previous = security.decodeToString().replace(Regex("(?m)^  $table:\\n(?:    [^\\n]*\\n)+"), "")
        val (up, down) = generatePostgresMigration(dir, previous.encodeToByteArray(), security)
        db.execute(down)
        db.execute(up)
        val before = BrokerSignalsProbe()
        open(db, before).use { app -> repeat(2) { app.reject("I") } }
        assertEquals(2, before.rejections())
        val after = BrokerSignalsProbe()
        open(db, after).use { app ->
            repeat(2) { app.reject("I") }
            assertEquals(2, after.rejections())
            assertEquals(4L to 1L, db.total("I"))
            assertEquals(3, db.chain(installation).count { it.event.draft.action == "ISSUER_TENANT_REJECTED" })
            now.set(now.get().plusSeconds(2))
            app.issuerRejectionWorker().start().use { worker ->
                db.awaitSummaries(1, 15)
                assertEquals("I", db.summaries().single().objectRef.id)
                assertEquals(1L, db.summaries().single().rejectionSummary?.count)
                assertEquals(2, after.rejections())
                repeat(4) { app.reject("J") }
                now.set(now.get().plusSeconds(2))
                db.awaitSummaries(2, 85)
                assertEquals(listOf("I", "J"), db.summaries().map { it.objectRef.id })
                assertNull(worker.lastFailure)
            }
        }
    }

    private fun BrokerSignalsProbe.rejections() = counts.count {
        it.name == "blf.issuer.rejections" && it.attributes == mapOf("issuer" to "I", "path" to "ISSUER")
    }

    private fun AuditVerifierPostgresFixture.awaitSummaries(expected: Int, seconds: Long) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds)
        while (summaries().size < expected) {
            check(System.nanoTime() < deadline) { "Sammelereignis $expected fehlt" }
            Thread.sleep(250)
        }
    }
}
