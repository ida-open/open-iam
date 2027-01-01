package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

private val FAILURES =
    listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE).map { TransactionFailed(it) }

/** Die Relationsbefehle eines Prozesses, wenn die Lesung des Rechtevergleichs an der Datenhaltung scheitert. */
internal class RelationCommandReadFailureTest : RelationCommandsFixture() {
    /**
     * Vorbereiten und Ausführen enden mit derselben Ausnahme, ohne Schreiben in der Transaktion des Schritts.
     *
     * @spec SPEC-401 Nr. 3 e) `TransactionFailed` eines Relationsbefehls geht unverändert weiter
     * @spec SPEC-388 Nr. 1 a) `TransactionFailed` der Prüfung auf Vorteile
     */
    @Test
    fun `ein Lesefehler des Rechtevergleichs verlaesst jeden Relationsbefehl unveraendert`() {
        relation(LINK, n.id, p.id, UUID(0, 11))
        val commands = listOf(
            CREATE to fields(LINK, n.id, q.id), DELETE to fields(LINK, n.id, p.id),
            REPLACE to fields(LINK, n.id, q.id, p.id),
        )
        for (expected in FAILURES) for ((commandType, fields) in commands) {
            checkFailure = expected
            val handler = component().processCommands.relations.handlers(persons)
                .single { it.commandType == commandType } as ProcessCandidateCommandHandler
            unitOfWork.execute(scope) { tx ->
                val before = written()
                assertSame(expected, assertThrows<TransactionFailed> {
                    handler.prepare(tx, context(), fields, emptyList())
                })
                assertSame(expected, assertThrows<TransactionFailed> { handler.execute(tx, context(), fields) })
                assertEquals(before, written(), "$commandType ${expected.kind}")
            }
        }
        assertEquals(2 * FAILURES.size * commands.size, checked.size)
    }

    private fun written() = listOf(
        relationRows.toMap(), state.objects.toMap(), state.audit.toList(), state.outbox.toList(),
        state.standCauses.toMap(), participated.toList(),
    )
}

/** Die Objektbefehle eines Prozesses, wenn die Lesung des Rechtevergleichs an der Datenhaltung scheitert. */
internal class ObjectCommandReadFailureTest : ObjectCommandsFixture() {
    /**
     * Vorbereiten und Ausführen enden mit derselben Ausnahme, ohne Schreiben in der Transaktion des Schritts.
     *
     * @spec SPEC-401 Nr. 3 e) `TransactionFailed` eines Objektbefehls geht unverändert weiter
     * @spec SPEC-388 Nr. 1 a) `TransactionFailed` der Prüfung auf Vorteile
     */
    @Test
    fun `ein Lesefehler des Rechtevergleichs verlaesst jeden Objektbefehl unveraendert`() {
        val level = "level" to TypedValue.Integer(7)
        val commands = listOf(CREATE to create(level), UPDATE to update(level))
        for (expected in FAILURES) for ((commandType, fields) in commands) {
            checkFailure = expected
            val handler = handler(component(), commandType)
            unitOfWork.execute(scope) { tx ->
                val before = written()
                assertSame(expected, assertThrows<TransactionFailed> {
                    handler.prepare(tx, context(), fields, emptyList())
                })
                assertSame(expected, assertThrows<TransactionFailed> { handler.execute(tx, context(), fields) })
                assertEquals(before, written(), "$commandType ${expected.kind}")
            }
        }
        assertEquals(2 * FAILURES.size * commands.size, checked.size)
    }

    private fun written() = listOf(
        state.objects.toMap(), state.audit.toList(), state.outbox.toList(), state.standCauses.toMap(),
        participated.toList(),
    )
}
