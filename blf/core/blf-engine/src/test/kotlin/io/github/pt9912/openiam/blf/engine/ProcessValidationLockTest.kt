package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * `CREATE_OBJECT` und `UPDATE_OBJECT` eines Prozesses bei aktiven Regelständen, mit und ohne Validierung für den Typ
 * des Objekts. Grenze: Der Prozess wertet die Validierung nicht aus, er endet vor dem Schreiben.
 */
internal class ProcessValidationLockTest : ObjectCommandsFixture() {
    private val validations = ObjectValidations(RuleStands(catalog, ProcessDeclarations(emptyList())))
    private val port get() = component(validations = validations)
    private val commands = listOf(
        CREATE to create("title" to TypedValue.Text("neu")), UPDATE to update("title" to TypedValue.Text("neu")),
    )

    /**
     * Die aktive Validierung träfe den neuen Stand nicht; vor und nach ihr steht ein Regelstand ohne Validierung. Beide
     * Befehle enden dennoch über `prepare` und über `execute` mit `PORT_NOT_CONFIGURED` und ändern nichts. Der
     * Rechtevergleich lief vorher.
     *
     * @spec SPEC-461 Nr. 3 a) kein Schreiben an einer aktiven Validierung vorbei
     * @spec SPEC-401 Nr. 3 b)
     */
    @Test
    fun `ein wirksamer Objektbefehl auf einen Typ mit aktiver Validierung endet mit PORT_NOT_CONFIGURED`() {
        stub.activate(tenant, ValidationPackages.decide("note", packageId = "a"))
        stub.activate(tenant, ValidationPackages.reject("note", "title"))
        stub.activate(tenant, ValidationPackages.decide("note", packageId = "z"))

        for ((type, fields) in commands) {
            locked(type) { run(type, fields, port) }
            locked(type) { prepare(type, fields) }
        }
        assertEquals(4, checked.size)
    }

    /**
     * Eine Berechnungsregel am Typ und eine Validierung für einen anderen Typ sperren nicht.
     *
     * @spec SPEC-461 Nr. 3 a) Validierung allein für ihren Typ
     */
    @Test
    fun `ohne aktive Validierung fuer den Typ schreibt der Objektbefehl`() {
        stub.activate(tenant, ValidationPackages.calculate("note", "summary", "title"))
        stub.activate(tenant, ValidationPackages.reject("person", "name"))

        for ((type, fields) in commands) {
            assertEquals(CommandResult.Outcome.APPLIED, run(type, fields, port).outcome, type)
        }
        assertEquals(TypedValue.Text("neu"), current().properties["title"])
    }

    /**
     * Ein `UPDATE_OBJECT` mit den gespeicherten Werten bleibt auf dem Typ mit aktiver Validierung `NO_EFFECT`.
     *
     * @spec SPEC-401 Nr. 1 e) (3)
     * @spec SPEC-461 Nr. 3 a) eine Änderung ohne Wirkung ist kein Ändern
     */
    @Test
    fun `ein Objektbefehl ohne Wirkung bleibt bei aktiver Validierung NO_EFFECT`() {
        stub.activate(tenant, ValidationPackages.reject("note", "title"))

        val result = run(UPDATE, update("title" to TypedValue.Text("alt")), port)

        assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT, stored.id), result)
        assertEquals(stored, current())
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
            assertProcessEvent(rejection.event, if (type == CREATE) "OBJECT_CREATE" else "OBJECT_UPDATE", "REJECTED",
                "OWN_ADVANTAGE_REJECTED")
        }
        advantage = false
        assertEquals(CommandResult.Outcome.NO_EFFECT, prepare(UPDATE, update("title" to TypedValue.Text("alt"))))
    }

    /**
     * Ein vergebener Wert ohne Vorteil weist bei beiden Befehlen mit `UNIQUENESS_VIOLATED` ohne Ereignis ab, bevor die
     * Sperre der aktiven Validierung greift.
     *
     * @spec SPEC-461 Nr. 3 b) Eindeutigkeit vor der Validierung
     */
    @Test
    fun `ein vergebener Wert geht der Sperre vor`() {
        stub.activate(tenant, ValidationPackages.reject("note", "title"))
        seed("note", UUID(0, 5), mapOf("code" to TypedValue.Text("B-2")))

        val taken = "code" to TypedValue.Text("B-2")
        for ((type, fields) in listOf(CREATE to create(taken), UPDATE to update(taken))) {
            val rejection = assertThrows<CommandRejected>(type) { prepare(type, fields) }
            assertEquals("UNIQUENESS_VIOLATED" to null, rejection.reasonCode to rejection.event, type)
        }
    }

    /**
     * Ohne gebundene Validierungen sperrt jeder aktive Regelstand; ohne aktiven Stand schreibt der Befehl.
     *
     * @spec SPEC-461 Nr. 3 a) kein Schreiben an einer aktiven Validierung vorbei
     */
    @Test
    fun `ohne gebundene Validierungen sperrt jeder aktive Regelstand den Objektbefehl`() {
        assertEquals(CommandResult.Outcome.APPLIED,
            run(UPDATE, update("title" to TypedValue.Text("vorher")), component()).outcome)
        stub.activate(tenant, ValidationPackages.decide("person"))

        for ((type, fields) in commands) locked(type) { run(type, fields, component()) }
    }

    private fun prepare(type: String, fields: Map<String, ObjectValue>) =
        unitOfWork.execute(scope) { tx -> handler(port, type).prepare(tx, context(), fields, emptyList()).outcome }

    private fun locked(type: String, work: () -> Unit) {
        val before = listOf(state.objects.toMap(), state.audit.toList(), state.outbox.toList(), participated.toList())
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException>(type) { work() }.code)
        assertEquals(before,
            listOf(state.objects.toMap(), state.audit.toList(), state.outbox.toList(), participated.toList()), type)
    }
}
