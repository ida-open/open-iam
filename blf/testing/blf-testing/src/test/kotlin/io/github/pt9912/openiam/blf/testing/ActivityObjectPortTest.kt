package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.model.ActivityExecutionContext
import io.github.pt9912.openiam.blf.testing.memory.memoryObjectPorts
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Die Objektports des Kerns und des Testdoubles im Ausführungskontext einer Activity, an einem gefüllten Bestand. */
class ActivityObjectPortTest {
    /** Ein Bestand aus zwei verbundenen Objekten und einem freien, mit berechtigtem Principal. */
    private class Welt(val name: String, val subject: ObjectPortsSubject, val stand: () -> Any) {
        val principal = subject.run {
            declareObjectModel()
            admin()
        }
        val ziel = subject.create(principal, "ziel").objectId
        val quelle = subject.create(
            principal, "quelle", listOf(RelationAddition(ObjectModel.LINK, ziel)),
        )
        val frei = subject.create(principal, "frei").objectId

        /** Jede ändernde Operation mit einer Eingabe, die ohne Kontext gelingt; der Reihe nach ausführbar. */
        val befehle: List<() -> Any> = subject.commands.let { port ->
            val relation = quelle.relations.single().relationId
            listOf(
                { port.create(principal, ObjectCreation("a-1", ObjectModel.ITEM, named("neu"))) },
                { port.update(principal, ObjectUpdate("a-2", ObjectModel.ITEM, ziel, 1, named("anders"))) },
                { port.createRelation(principal, RelationCreation("a-3", ObjectModel.LINK, quelle.objectId, frei)) },
                { port.deleteRelation(principal, RelationDeletion("a-4", ObjectModel.LINK, relation, 1)) },
                { port.delete(principal, ObjectDeletion("a-5", ObjectModel.ITEM, ziel, 2)) },
            )
        }

        fun lesen(): List<Any> = subject.queries.let { port ->
            listOf(
                port.get(principal, ObjectModel.ITEM, ziel),
                port.list(principal, ObjectModel.ITEM, null, null),
                port.getRelation(principal, ObjectModel.LINK, quelle.relations.single().relationId),
                port.listRelations(principal, RelationQuery(ObjectModel.LINK, sourceId = quelle.objectId)),
            )
        }
    }

    private fun welten(): List<Welt> {
        val kern = ObjectPortKernelFixture()
        val double = memoryObjectPorts(null)
        lateinit var amDouble: Welt
        return listOf(
            Welt("Kern", kern.subject()) { kern.state.snapshot() to kern.unitOfWork.attempts },
            Welt("Double", double) { amDouble.lesen() }.also { amDouble = it },
        )
    }

    /**
     * Ein berechtigter Principal ändert aus dem Kontext weder Bestand noch Audit, Befehlsaufzeichnung oder Outbox; der
     * Kern beginnt keine Transaktion. Danach gelingt jeder Befehl mit derselben Kennung.
     *
     * @spec SPEC-401 Nr. 3 d) Abweisung ohne Wirkung und ohne Audit am ObjectCommandPort
     * @spec SEC-57 Abweisung trotz Recht des Principals
     */
    @Test
    fun `kein Befehl aendert aus dem Kontext den Bestand`() {
        for (welt in welten()) {
            val vorher = welt.stand()
            for (befehl in welt.befehle) {
                abgewiesen(runCatching { ActivityExecutionContext.run(befehl) }, ErrorCode.ACCESS_DENIED, welt.name)
            }
            assertEquals(vorher, welt.stand(), welt.name)
            welt.befehle.forEach { it() }
        }
    }

    /**
     * Vor der Bereitschaft endet jeder Befehl auch aus dem Kontext mit deren Code.
     *
     * @spec SPEC-401 Nr. 3 d) Vorrang der Initialisierung
     */
    @Test
    fun `vor der Bereitschaft geht deren Abweisung vor`() {
        for (welt in welten()) {
            welt.subject.fixture.setReady(false)
            for (befehl in welt.befehle) {
                abgewiesen(runCatching { ActivityExecutionContext.run(befehl) }, ErrorCode.NOT_INITIALIZED, welt.name)
            }
        }
    }

    /**
     * Aus dem Kontext lesen alle Operationen des ObjectQueryPort denselben Bestand wie außerhalb. Ein schon laufender
     * Thread ändert zur selben Zeit.
     *
     * @spec SPEC-401 Nr. 3 d) lesende Operationen und unabhängige Aufrufer
     */
    @Test
    fun `Lesen und fremde Aenderungen gelingen waehrend der Activity`() {
        for (welt in welten()) Executors.newSingleThreadExecutor().use { fremd ->
            fremd.auf { }
            val gelesen = welt.lesen()
            ActivityExecutionContext.run {
                assertEquals(gelesen, welt.lesen(), welt.name)
                for (befehl in welt.befehle) {
                    abgewiesen(runCatching(befehl), ErrorCode.ACCESS_DENIED, welt.name)
                    fremd.auf(befehl)
                }
            }
        }
    }

    /**
     * Ein aus dem Kontext gestarteter Thread ist bis zum Ende der Activity gesperrt und danach frei, nach einer
     * Rückkehr und nach einer Ausnahme.
     *
     * @spec SPEC-401 Nr. 3 d) gestartete Threads und Ende des Kontexts
     */
    @Test
    fun `gestartete Threads aendern erst nach dem Ende der Activity`() {
        val fabriken = listOf(Thread.ofPlatform().factory(), Thread.ofVirtual().factory())
        for (ausnahme in listOf(false, true)) for (fabrik in fabriken) for (welt in welten()) {
            Executors.newSingleThreadExecutor(fabrik).use { kind ->
                val ende = runCatching {
                    ActivityExecutionContext.run {
                        for (befehl in welt.befehle) {
                            abgewiesen(runCatching { kind.auf(befehl) }, ErrorCode.ACCESS_DENIED, welt.name)
                        }
                        check(!ausnahme) { ABBRUCH }
                    }
                }
                assertEquals(if (ausnahme) ABBRUCH else null, ende.exceptionOrNull()?.message)
                for (befehl in welt.befehle) kind.auf(befehl)
            }
        }
    }

    private fun <T> ExecutorService.auf(ruf: () -> T): T = try {
        submit(Callable { ruf() }).get()
    } catch (gescheitert: ExecutionException) {
        throw checkNotNull(gescheitert.cause)
    }

    private companion object {
        const val ABBRUCH = "Ende der Activity"
    }
}

/** Code, Text, Ursache und Klasse der Ausnahme; eine Unterklasse trüge eigene Felder. */
internal fun abgewiesen(ergebnis: Result<*>, code: ErrorCode, stelle: String) {
    val ausnahme = ergebnis.exceptionOrNull()
    assertEquals(BlfException::class.java, ausnahme?.javaClass, "$stelle: $ausnahme")
    ausnahme as BlfException
    assertEquals(code, ausnahme.code, stelle)
    assertEquals(BlfException(code).message, ausnahme.message, stelle)
    assertNull(ausnahme.cause, stelle)
}
