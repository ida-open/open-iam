package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ForeignCommandRecordTest {
    private val tenant = TenantId("ledger-own")
    private val other = TenantId("ledger-foreign")
    private val principal = CommandCaller.Principal("issuer-a", "actor-a")
    private val process = CommandCaller.Process(UUID(0, 1))
    private val source = CommandCaller.SourceRun(UUID(0, 1))
    private val requests = listOf(
        CommandKey(tenant, principal, "ObjectCommandPort.create", "command-a"),
        CommandKey(tenant, process, "ProcessCommands.execute", "${process.instanceId}:apply:0"),
        CommandKey(tenant, process, "ProcessCommands.execute", "${process.instanceId}:apply:1"),
        CommandKey(tenant, source, "IdentityPort.create", "${source.runId}:1:APPLY"),
        CommandKey(tenant, source, "OrganisationPort.setManager", "${source.runId}:1:MANAGER"),
    )
    private val reply = CommandReplay(emptyList(), """{"result":"private-reply"}""")
    private val clock = Clock { error("Frist vor der Schlüsselprüfung") }

    /**
     * Für jeden Aufrufer ergibt eine fremde Aufzeichnung auch bei abweichender Kennung wie eine fehlende
     * keinen Replay. Die Prüfung erreicht weder Frist noch Inhaltsvergleich. Im Log steht nur die Warnung.
     *
     * @spec SPEC-300 Nr. 5 und 6
     * @spec SPEC-443 Nr. 2
     */
    @Test
    fun `fremde Aufzeichnung lässt die Kennung frei und meldet den Verstoß ohne Daten`() {
        for (key in requests) {
            assertNull(lookup(key, null))
            for (foreign in listOf(key.copy(tenantId = other), key.copy(tenantId = other, commandId = "other-id"))) {
                assertStoreWarning("Die Datenhaltung lieferte eine fremde Kommandoaufzeichnung") {
                    assertNull(lookup(key, foreign))
                }
            }
        }
    }

    /**
     * @spec SPEC-441 Nr. 1 a) und Nr. 8 Antwort auf lock
     * @spec SPEC-443 Nr. 2 je Aufrufer, Operation und Kennung
     */
    @Test
    fun `eigener Mandant mit falschem Aufrufer falscher Operation oder Kennung ist ein Portausfall`() {
        for (key in requests) {
            val others = when (val caller = key.caller) {
                is CommandCaller.Principal -> listOf(caller.copy(issuer = "issuer-b"), caller.copy(principalId = "b"))
                is CommandCaller.Process -> listOf(caller.copy(instanceId = UUID(0, 2)), source)
                is CommandCaller.SourceRun -> listOf(caller.copy(runId = UUID(0, 2)), process)
            }
            val wrong = others.map { key.copy(caller = it) } +
                listOf(key.copy(operation = "ObjectCommandPort.delete"), key.copy(commandId = "other-id"))
            for (answer in wrong) {
                assertStoreWarning("Die Datenhaltung antwortete vertragswidrig") {
                    val failure = assertThrows<BlfException> { lookup(key, answer) }
                    assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
                }
            }
        }
    }

    /**
     * @spec SPEC-441 Nr. 8 festgeschriebene Aufzeichnung
     * @spec SPEC-443 Nr. 2 wertgleicher Schlüssel
     * @spec SPEC-443 Nr. 6 a) und b) Wiedergabe für Prozess und Quellenlauf ohne Inhaltsvergleich
     */
    @Test
    fun `wertgleiche Schlüssel geben die eigene Aufzeichnung wieder`() {
        for (key in requests) {
            val copy = when (val caller = key.caller) {
                is CommandCaller.Principal -> caller.copy()
                is CommandCaller.Process -> caller.copy()
                is CommandCaller.SourceRun -> caller.copy()
            }
            val answer = key.copy(tenantId = TenantId(tenant.value), caller = copy)
            assertEquals(reply, lookup(key, answer, Clock { pruefZeit }))
        }
    }

    /** Die Lesung ersetzt am gesperrten Satz nur den Schlüssel. Ohne [answer] bleibt der Speicher leer. */
    private fun lookup(request: CommandKey, answer: CommandKey?, time: Clock = clock): CommandReplay? {
        val unit = MemoryUnitOfWork(MemoryDatabase())
        val scope = TransactionScope.Tenant(tenant)
        val store = MemoryCommandStore(null)
        val digest = "a".repeat(64).takeIf { request.caller is CommandCaller.Principal }
        if (answer != null) {
            unit.execute(scope) { tx ->
                store.lock(tx, tenant, request)
                store.put(tx, tenant, CommandRecord(
                    request, pruefZeit, digest, null, reply.questions, reply.result, emptyList(),
                ))
            }
        }
        val access = object : CommandStore by store {
            override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord? {
                assertEquals(request, key)
                return store.lock(tx, tenantId, key)?.copy(key = checkNotNull(answer))
            }
        }
        val ledger = DefaultCommandLedger(access, time)
        return unit.execute(scope) { tx ->
            if (digest == null) return@execute ledger.lookup(tx, request)
            ledger.lookup(tx, request) {
                check(request == answer) { "Digest für abweichenden Schlüssel" }
                digest
            }
        }
    }
}

/** Prüft den festen Meldungstext einschließlich getrennter Parameter und angehängter Ausnahme. */
internal fun assertStoreWarning(message: String, read: () -> Unit) {
    val records = mutableListOf<LogRecord>()
    val handler = object : Handler() {
        override fun publish(record: LogRecord) {
            records += record
        }

        override fun flush() = Unit
        override fun close() = Unit
    }
    val root = Logger.getLogger("")
    root.addHandler(handler)
    try {
        read()
    } finally {
        root.removeHandler(handler)
    }
    val warning = records.single()
    assertEquals(Level.WARNING, warning.level)
    assertEquals(message, warning.message)
    assertEquals(emptyList<Any>(), warning.parameters.orEmpty().toList())
    assertNull(warning.thrown)
}
