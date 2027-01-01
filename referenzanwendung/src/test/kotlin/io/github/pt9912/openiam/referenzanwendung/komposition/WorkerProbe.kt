package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.ModulstartDatenbank
import io.github.pt9912.openiam.referenzanwendung.TabellenDatenbank
import java.security.MessageDigest
import java.sql.Connection
import java.time.Duration
import java.time.Instant
import java.util.HexFormat
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

/**
 * Beobachtet ein Replikat am Verbindungsbezug und an den Signalen seiner Worker. Die Arbeit erkennt sie an der Klasse
 * [target] im laufenden Aufruf. Mit [failure] wirft sie dort diesen Fehler, bevor eine Verbindung geliehen ist.
 */
internal class WorkerProbe(
    private val target: Class<*>, private val failure: Error? = null,
) : ObservabilityPort by MemoryObservability(null) {
    private val readers = ConcurrentHashMap<() -> List<Sample>, String>()
    private val recalculated = AtomicInteger()

    /** Aufrufe der Arbeit [target]. */
    val calls = AtomicInteger()
    val lines = CopyOnWriteArrayList<LogEntry>()

    override fun log(entry: LogEntry) {
        if ("error" in entry.fields) lines += entry
    }

    override fun gauge(name: String, read: () -> List<Sample>): Registration {
        readers[read] = name
        return Registration { readers.remove(read) }
    }

    /** Momentwerte der angehaltenen Arbeiten. */
    fun halted() = readers.filterValues { it.endsWith(".work.halted") }
        .flatMap { (read, name) -> read().map { name to it } }

    /** Drei weitere Aufrufe der Neuberechnung. Zwischen zweien davon liegt ein ganzer Durchlauf des Workers. */
    fun continues(): Boolean {
        val before = recalculated.get()
        return await { recalculated.get() >= before + 3 }
    }

    fun reached(): Boolean = await { calls.get() > 0 }

    fun lease(pool: () -> Connection): () -> Connection = {
        if (running(RecalculationRunner::class.java)) recalculated.incrementAndGet()
        if (running(target)) {
            calls.incrementAndGet()
            failure?.let { throw it }
        }
        pool()
    }

    private fun running(type: Class<*>) = STACK.walk { frames -> frames.anyMatch { it.declaringClass === type } }

    /** Die Basiskomposition mit allen Worker-Fabriken, ohne Mandant. */
    fun base(endJvm: (Int) -> Unit) = Basiskomposition(
        ModulstartDatenbank()::open, registry = ModulstartDatenbank.registry,
        identityLookupKeys = ModulstartDatenbank.lookupKeys, identityDeletionArchive = ModulstartDatenbank.archive(),
        identityMarkArchive = ModulstartDatenbank.archive(), pseudonymKeys = MemoryPseudonymKeys(null),
        persistence = PersistenceSettings(connections = 1), lease = ::lease, engineObservability = this,
        endJvm = endJvm,
    )

    /** Die Modellkomposition mit einem Mandanten. */
    fun model(endJvm: (Int) -> Unit) = ready(
        BlfModelComposition(
            modelDatabase()::open, "worker-modell", lease = ::lease, engineObservability = this, endJvm = endJvm,
        ),
    )

    companion object {
        private val STACK = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)

        /** Wartet höchstens 20 Sekunden. */
        fun await(condition: () -> Boolean) = ContractClock.wall().awaitUntil(Duration.ofSeconds(20), condition)

        fun ready(app: BlfModelComposition) = app.apply {
            initialize(Tenant(TenantId("werkstatt"), TenantState.ACTIVE, 1, Instant.EPOCH))
        }

        /** Tabellenbestand des Modellprofils mit dem Installationsinventar, das der Start prüft. */
        fun modelDatabase(): TabellenDatenbank {
            val schema = BlfModelComposition.schema()
            val manifest = checkNotNull(schema.replayInventory).manifest
            val digest = MessageDigest.getInstance("SHA-256").digest(manifest.toByteArray())
            return TabellenDatenbank(schema.toByteArray()).also { database ->
                database.open().use { connection ->
                    connection.prepareStatement(
                        "INSERT INTO blf_installation_replay_catalog (singleton, manifest, digest) VALUES (TRUE, ?, ?)",
                    ).use {
                        it.setString(1, manifest)
                        it.setString(2, HexFormat.of().formatHex(digest))
                        it.executeUpdate()
                    }
                }
            }
        }
    }
}
