package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Relationsbefehle eines Prozesses bei aktiven Regelständen, mit und ohne Validierung für den Typ der Quelle. Vor jedem
 * Fall besteht die Relation von `n` zu `p`. Grenze: Der Prozess wertet die Validierung nicht aus, er endet vor dem
 * Schreiben.
 */
internal class ProcessValidationLockRelationTest : RelationCommandsFixture() {
    private val validations = ObjectValidations(RuleStands(catalog, ProcessDeclarations(emptyList())))
    private val port get() = component(validations = validations)
    private val existing = relation(LINK, n.id, p.id, UUID(0, 20))
    private val commands = listOf(
        CREATE to fields(LINK, n.id, q.id), DELETE to fields(LINK, n.id, p.id),
        REPLACE to fields(LINK, n.id, q.id, previous = p.id),
    )
    private val withoutEffect = listOf(
        CREATE to fields(LINK, n.id, p.id), DELETE to fields(LINK, n.id, q.id),
        REPLACE to fields(LINK, n.id, p.id, previous = p.id),
    )

    /**
     * Die aktive Validierung träfe die Quelle nicht; vor und nach ihrem Stand steht einer ohne Validierung. Jeder
     * der drei Befehle endet dennoch über `prepare` und über `execute` mit `PORT_NOT_CONFIGURED` und ändert nichts, auch
     * das Entfernen. Der Rechtevergleich lief vorher.
     *
     * @spec SPEC-461 Nr. 3 a) kein Schreiben an einer aktiven Validierung vorbei
     * @spec SPEC-461 Nr. 3 d) Entfernen durch einen Prozess ist nicht ausgenommen
     * @spec SPEC-401 Nr. 3 b)
     */
    @Test
    fun `ein wirksamer Relationsbefehl mit aktiver Validierung der Quelle endet mit PORT_NOT_CONFIGURED`() {
        stub.activate(tenant, ValidationPackages.decide("note", packageId = "a"))
        stub.activate(tenant, ValidationPackages.reject("note", "title"))
        stub.activate(tenant, ValidationPackages.decide("note", packageId = "z"))

        for ((type, fields) in commands) {
            locked(type) { run(type, fields, port) }
            locked(type) { prepare(type, fields) }
        }
        assertEquals(6, checked.size)
    }

    /**
     * Eine Entscheidungsregel am Typ der Quelle und eine Validierung für den Typ des Ziels sperren nicht.
     *
     * @spec SPEC-461 Nr. 3 a) Validierung allein für den Typ der Quelle
     */
    @Test
    fun `ohne aktive Validierung fuer den Typ der Quelle schreibt der Relationsbefehl`() {
        stub.activate(tenant, ValidationPackages.decide("note"))
        stub.activate(tenant, ValidationPackages.reject("person", "name"))

        for ((type, fields) in commands) {
            relationRows.clear()
            relationRows[existing.relationId] = existing
            assertEquals(CommandResult.Outcome.APPLIED, run(type, fields, port).outcome, type)
        }
    }

    /**
     * Ein Befehl, der die Kantenmenge nicht ändert, bleibt bei aktiver Validierung der Quelle `NO_EFFECT`.
     *
     * @spec SPEC-401 Nr. 1
     * @spec SPEC-461 Nr. 3 a) eine Änderung ohne Wirkung ist kein Ändern
     */
    @Test
    fun `ein Relationsbefehl ohne Wirkung bleibt bei aktiver Validierung NO_EFFECT`() {
        stub.activate(tenant, ValidationPackages.reject("note", "title"))

        for ((type, fields) in withoutEffect) {
            assertEquals(CommandResult.Outcome.NO_EFFECT, run(type, fields, port).outcome, type)
        }
        assertEquals(mapOf(existing.relationId to existing), relationRows)
    }

    /**
     * Der Befehl von N gibt der auslösenden Person einen Vorteil: `prepare` weist mit `OWN_ADVANTAGE_REJECTED` und
     * Ereignis ab, dem Anlass des Rückgriffs auf O. Der Befehl von O ist ohne Wirkung und wird vorbereitet.
     *
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `der eigene Vorteil geht der Sperre vor und O ohne Wirkung wird vorbereitet`() {
        stub.activate(tenant, ValidationPackages.reject("note", "title"))
        advantage = true

        for ((type, fields) in commands) {
            val rejection = assertThrows<CommandRejected>(type) { prepare(type, fields) }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, rejection.reasonCode)
            val action = if (type == DELETE) "RELATION_DELETE" else "RELATION_CREATE"
            assertProcessEvent(rejection.event, action, "REJECTED", "OWN_ADVANTAGE_REJECTED")
        }
        for ((type, fields) in withoutEffect) {
            assertEquals(CommandResult.Outcome.NO_EFFECT, prepare(type, fields), type)
        }
    }

    /**
     * Ohne gebundene Validierungen sperrt jeder aktive Regelstand; ohne aktiven Stand schreibt der Befehl.
     *
     * @spec SPEC-461 Nr. 3 a) kein Schreiben an einer aktiven Validierung vorbei
     */
    @Test
    fun `ohne gebundene Validierungen sperrt jeder aktive Regelstand den Relationsbefehl`() {
        assertEquals(CommandResult.Outcome.APPLIED, run(CREATE, fields(OWNER, n.id, p.id), component()).outcome)
        stub.activate(tenant, ValidationPackages.decide("person"))

        for ((type, fields) in commands) locked(type) { run(type, fields, component()) }
    }

    private fun prepare(type: String, fields: Map<String, TypedValue>) = unitOfWork.execute(scope) { tx ->
        val handler = port.processCommands.relations.handlers(persons).single { it.commandType == type }
        (handler as ProcessCandidateCommandHandler).prepare(tx, context(), fields, emptyList()).outcome
    }

    private fun locked(type: String, work: () -> Unit) {
        val before = listOf(relationRows.toMap(), state.audit.toList(), state.outbox.toList(), participated.toList())
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException>(type) { work() }.code)
        assertEquals(before,
            listOf(relationRows.toMap(), state.audit.toList(), state.outbox.toList(), participated.toList()), type)
    }
}
