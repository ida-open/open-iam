package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ALLOWLIST_TABLE
import java.lang.management.ManagementFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Reihenfolge von Übernahme und Aktivierung desselben Mandanten in einer Instanz. */
class TenantAllowlistOrderTest {
    private val fixture = CatalogFixture()
    private val port = fixture.allowlistPort()
    private val catalog = fixture.catalog(port)
    private val scope = TransactionScope.Tenant(fixture.tenant)
    private val all = fixture.allowlist
    private val withoutApprover = all.filter { it.keyId != fixture.approver.keyId }

    /** @spec SPEC-336 Nr. 5 */
    @Test
    fun `eine waehrend der Uebernahme begonnene Aktivierung sieht deren Fehlschlag`() {
        port.apply(scope, all)
        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, activationDuring(withoutApprover, fails = true))
    }

    /** @spec SPEC-336 Nr. 4 */
    @Test
    fun `eine waehrend der Uebernahme begonnene Aktivierung sieht den entfernten Schluessel nicht mehr`() {
        port.apply(scope, all)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, activationDuring(withoutApprover, fails = false))
    }

    /** @spec SPEC-336 Nr. 4 */
    @Test
    fun `eine waehrend der Uebernahme begonnene Aktivierung sieht den wieder aufgenommenen Schluessel`() {
        port.apply(scope, all)
        assertEquals(null, activationDuring(all, fails = false) { port.apply(scope, withoutApprover) })
    }

    /**
     * Hält die Übernahme von [entries] vor dem Schreiben an, beginnt dann die Aktivierung und lässt die Übernahme erst
     * weiterlaufen, wenn der Faden der Aktivierung an einer Sperre des Fadens der Übernahme wartet oder beendet ist. Das
     * Paket ist gegen die zuvor übernommene Liste entgegengenommen; [between] läuft danach. Liefert den Fehlercode der Aktivierung.
     */
    private fun activationDuring(entries: List<AllowlistEntry>, fails: Boolean, between: () -> Unit = {}): ErrorCode? {
        val file = fixture.pkg()
        val stand = catalog.submit(fixture.context(), file, fixture.approval(file)).stand
        between()
        val held = CountDownLatch(1)
        val release = CountDownLatch(1)
        fixture.records.failure = { operation, table ->
            if (operation == "insertIfAbsent" && table == ALLOWLIST_TABLE) {
                held.countDown()
                release.await()
                IllegalStateException("nicht gespeichert").takeIf { fails }
            } else {
                null
            }
        }
        val (adopting, adoption) = started { port.apply(scope, entries) }
        val (activating, activation) = try {
            held.await()
            started { catalog.activate(fixture.context(), stand.packageId, stand.version, stand.digest) }
                .also { (thread, _) -> while (thread.isAlive && lockOwner(thread) != adopting.threadId()) Thread.onSpinWait() }
        } finally {
            release.countDown()
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE.takeIf { fails }, adoption.get())
        return activation.get().also { listOf(adopting, activating).forEach(Thread::join) }
    }

    private fun started(work: () -> Unit): Pair<Thread, CompletableFuture<ErrorCode?>> {
        val result = CompletableFuture<ErrorCode?>()
        val thread = Thread.ofPlatform().daemon().start {
            try {
                work()
                result.complete(null)
            } catch (failure: BlfException) {
                result.complete(failure.code)
            } catch (failure: Throwable) {
                result.completeExceptionally(failure)
            }
        }
        return thread to result
    }

    /** Kennung des Fadens, der die Sperre hält, an der [thread] wartet; -1, wenn er an keiner gehaltenen wartet. */
    private fun lockOwner(thread: Thread): Long =
        ManagementFactory.getThreadMXBean().getThreadInfo(thread.threadId())?.lockOwnerId ?: -1
}
