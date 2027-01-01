package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.ACCOUNT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.memory.inPeer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Wächter am Objektport neben Formbildung, Tresor und Siegelzeile: was eine Abweisung hinterlässt und welcher Fehler
 * vorgeht, je Befehl und Art der Pseudonymisierung. Was der Wächter an Formen sieht, prüfen `OCP-SC-20` und
 * `OCP-SC-21` an Kern und Double.
 */
internal class ObjectPseudonymGuardTest {
    private enum class Command { CREATE, UPDATE }

    /** Objektport mit einem Wächter, der [verdict] antwortet und festhält, was er erhielt. */
    private class Guarded(forms: (ObjectPseudonymWorld) -> PseudonymVersionForms? = { it.pseudonyms.forms }) {
        val world = ObjectPseudonymWorld()
        val seen = mutableListOf<MutationChange>()
        var verdict: MutationVerdict = MutationVerdict.Allow

        /** Läuft vor jeder Transaktion des Ports mit ihrer Nummer im laufenden Befehl. */
        var beforeTransaction: (Int) -> Unit = { }
        private var transactions = 0
        private val guard = object : MutationGuard {
            override fun stands(tenantId: TenantId, change: MutationChange) = emptyList<StandKey>()

            override fun check(tx: Transaction, context: WriteContext, change: MutationChange): MutationVerdict {
                seen += change
                return verdict
            }
        }
        private val work = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                beforeTransaction(++transactions)
                return world.fixture.unitOfWork.execute(scope, work)
            }
        }

        init {
            world.component = world.fixture.bindComponent(guards = listOf(guard), work = work, forms = forms(world))
        }

        /** Führt [command] mit [values] aus; die Änderung trifft [id]. */
        fun run(command: Command, id: UUID, vararg values: Pair<String, String>): Any {
            transactions = 0
            seen.clear()
            world.calls.clear()
            return if (command == Command.CREATE) world.create(*values) else world.update(id, *values)
        }

        fun after(): Map<String, ObjectValue> = checkNotNull(seen.single().objects.single().after).properties

        /** Was der Befehl am Tresor und am Siegelschlüssel schreibend aufrief. */
        fun writes(): List<String> =
            world.calls.filter { it.substringBefore(' ') in setOf("seal", "insert", "addRef", "reseal", "release") }
    }

    /**
     * Weist der Wächter ab, bleiben Objekte, Tresoreinträge samt Verweiszahl und Siegelzeile, auch eine fehlende,
     * unverändert; das Audit nennt weder Klartext noch Form. Schon vor der Audit-Transaktion erhält eine andere
     * Transaktion die Siegelzeile und den Tresoreintrag ausschließlich.
     *
     * @spec SPEC-440 Nr. 5 i) und l) Abweisung des Wächters vor dem Schreiben der Formen
     * @spec SPEC-235 Nr. 4 · kein Teilzustand
     */
    @Test
    fun `eine Abweisung des Waechters hinterlaesst weder Form noch Eintrag noch Sperre`() {
        for (command in Command.entries) for ((attribute, known) in
            listOf("mail" to false, "pin" to false, "pin" to true)) {
            val what = "$command $attribute $known"
            val guarded = Guarded()
            val world = guarded.world
            val id = world.create("title" to "eins")
            if (known) world.create(attribute to CLEAR)
            val before = world.effects()
            assertEquals(known, world.pseudonyms.seal(TENANT) != null, what)
            val locked = mutableListOf<Int>()
            guarded.beforeTransaction = { number ->
                if (number > 1) inPeer { world.lockExclusively() }.also { locked += number }
            }
            guarded.verdict = REJECTED

            val failure = world.failure(what) { guarded.run(command, id, attribute to CLEAR, "title" to "zwei") }

            assertEquals(ErrorCode.ATTRIBUTE_SOURCE_MANAGED, failure.code, what)
            val form = guarded.after().getValue(attribute) as PseudonymizedValue
            if (known) assertEquals(listOf(form.form), world.pseudonyms.entries(TENANT).map { "T1.${it.token}" }, what)
            assertEquals(before, world.effects(), what)
            assertEquals(emptyList<String>(), guarded.writes(), what)
            assertEquals(listOf(2), locked, what)
            val event = world.fixture.state.audit.last()
            assertEquals("REJECTED" to ErrorCode.ATTRIBUTE_SOURCE_MANAGED.name, event.outcome to event.reasonCode, what)
            for (secret in listOf(CLEAR, form.form)) {
                assertFalse(secret in event.toString(), what)
                assertFalse(secret in failure.toString(), what)
            }
        }
    }

    /**
     * Fällt ein Aufruf der Formbildung aus oder ist keine gebunden, endet der Befehl mit
     * `PSEUDONYMIZATION_UNAVAILABLE`, ohne Wirkung und ohne Aufruf des Wächters, gleich ob er zuließe oder abwiese.
     *
     * @spec SPEC-440 Nr. 5 i) Ende vor dem ersten Wächter
     * @spec SPEC-356 Nr. 7
     * @spec SPEC-235 Nr. 4 · fail-closed
     */
    @Test
    fun `ohne Form endet der Befehl vor dem Waechter`() {
        val keyCalls = listOf("activeKeyId-MAC", "keys", "mac")
        val outages = keyCalls.map { "mail" to it } +
            (keyCalls + listOf("activeKeyId-VAULT", "find", "getForUpdate")).map { "pin" to it }
        for (command in Command.entries) for (verdict in listOf(MutationVerdict.Allow, REJECTED)) {
            for ((attribute, operation) in outages) {
                val guarded = Guarded()
                val id = guarded.world.create("title" to "eins")
                guarded.world.create("pin" to CLEAR)
                guarded.world.fail(operation)
                assertUnformed(guarded, command, verdict, id, attribute, operation)
            }
            for (attribute in listOf("mail", "pin")) {
                val guarded = Guarded(forms = { null })
                val id = guarded.world.create("title" to "eins")
                assertUnformed(guarded, command, verdict, id, attribute, "ohne Formbildung")
            }
        }
    }

    private fun assertUnformed(
        guarded: Guarded, command: Command, verdict: MutationVerdict, id: UUID, attribute: String, cause: String,
    ) {
        val what = "$command $verdict $attribute $cause"
        val before = guarded.world.effects()
        guarded.verdict = verdict
        val code = guarded.world.code(what) { guarded.run(command, id, attribute to CLEAR) }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, code, what)
        assertEquals(emptyList<MutationChange>(), guarded.seen, what)
        assertEquals(before, guarded.world.effects(), what)
    }

    /**
     * Verletzt der Wert zugleich Wächter und Eindeutigkeit, antwortet der Befehl mit der Abweisung des Wächters, und
     * die Meldung nennt das Attribut nicht. Lässt der Wächter zu, endet derselbe Wert an der Eindeutigkeit.
     *
     * @spec SPEC-440 Nr. 5 i) und j) Eindeutigkeit nach den Wächtern
     */
    @Test
    fun `die Abweisung des Waechters geht der Eindeutigkeit vor`() {
        for (command in Command.entries) for (attribute in listOf("mail", "phone")) {
            val what = "$command $attribute"
            val guarded = Guarded()
            val id = guarded.world.create("title" to "eins")
            guarded.world.create(attribute to CLEAR)
            guarded.verdict = REJECTED
            val failure = guarded.world.failure(what) { guarded.run(command, id, attribute to CLEAR) }
            assertEquals(ErrorCode.ATTRIBUTE_SOURCE_MANAGED, failure.code, what)
            assertFalse(attribute in failure.toString(), what)
            assertEquals(1, guarded.seen.size, what)
            guarded.verdict = MutationVerdict.Allow
            val code = guarded.world.code(what) { guarded.run(command, id, attribute to CLEAR) }
            assertEquals(ErrorCode.UNIQUENESS_VIOLATED, code, what)
        }
    }

    /**
     * Ein Attribut ohne Pseudonymisierung steht im Nachher mit dem Wert des Befehls, auch neben einem
     * pseudonymisierten.
     *
     * @spec SPEC-366 Nr. 1 a) Vorher und Nachher tragen alle Attribute
     */
    @Test
    fun `ein Attribut ohne Pseudonymisierung erreicht den Waechter mit seinem Wert`() {
        for (command in Command.entries) for (values in listOf(
            arrayOf("title" to "zwei"), arrayOf("title" to "zwei", "pin" to CLEAR, "mail" to CLEAR),
        )) {
            val guarded = Guarded()
            val id = guarded.world.create("title" to "eins")
            guarded.run(command, id, *values)
            val after = guarded.after()
            assertEquals(text("zwei"), after["title"], "$command")
            assertEquals(values.map { it.first }.toSet(), after.keys, "$command")
            assertTrue((after - "title").values.all { it is PseudonymizedValue }, "$command")
        }
    }

    /**
     * Gelingt die Formbildung und scheitert das Schreiben in den Tresor, endet der Befehl nach einem zulassenden
     * Wächter mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung. Ein abweisender antwortet mit seiner Abweisung, und der
     * Tresor wird nicht beschrieben.
     *
     * @spec SPEC-440 Nr. 5 i) und l) Formen nach den Wächtern geschrieben
     * @spec SPEC-235 Nr. 4 · kein Teilzustand
     */
    @Test
    fun `ein Ausfall beim Schreiben der Formen kommt nach dem Waechter`() {
        for (command in Command.entries) for (operation in listOf("seal", "insert", "addRef")) {
            for ((verdict, expected) in listOf(
                MutationVerdict.Allow to ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                REJECTED to ErrorCode.ATTRIBUTE_SOURCE_MANAGED,
            )) {
                val what = "$command $operation $verdict"
                val guarded = Guarded()
                val id = guarded.world.create("title" to "eins")
                if (operation == "addRef") guarded.world.create("pin" to CLEAR)
                val before = guarded.world.effects()
                guarded.world.fail(operation)
                guarded.verdict = verdict
                assertEquals(expected, guarded.world.code(what) { guarded.run(command, id, "pin" to CLEAR) }, what)
                assertEquals(1, guarded.seen.size, what)
                assertEquals(verdict == MutationVerdict.Allow, guarded.writes().isNotEmpty(), what)
                assertEquals(before, guarded.world.effects(), what)
            }
        }
    }

    /**
     * Setzt die Änderung allein ein Attribut ohne Pseudonymisierung, gelingt sie ohne Schlüsselverwaltung, und der
     * Wächter erhält die gespeicherten Formen der übrigen.
     *
     * @spec SPEC-440 Nr. 5 i) Formen allein für die Werte, die der Aufruf setzt
     * @spec SPEC-236 Nr. 5 c)
     */
    @Test
    fun `eine Aenderung ohne pseudonymisierten Wert gelingt ohne Schluesselverwaltung`() {
        val guarded = Guarded()
        val world = guarded.world
        val id = world.create("title" to "eins", "mail" to CLEAR, "pin" to CLEAR)
        val stored = world.current(id).properties
        for (operation in listOf("activeKeyId-MAC", "activeKeyId-VAULT", "keys", "mac", "seal")) {
            world.fail(operation, Int.MAX_VALUE)
        }
        assertEquals(2L, guarded.run(Command.UPDATE, id, "title" to "zwei"))
        assertEquals(stored + ("title" to text("zwei")), guarded.after())
        assertEquals(stored + ("title" to text("zwei")), world.current(id).properties)
    }

    private fun ObjectPseudonymWorld.fail(operation: String, attempts: Int = 1) {
        val isKeyCall = operation in setOf("activeKeyId-MAC", "activeKeyId-VAULT", "keys", "mac", "seal")
        val faults = if (isKeyCall) pseudonyms.keys.faults else pseudonyms.vault.faults
        faults.fail(TENANT, operation, attempts) { IllegalStateException("aus") }
    }

    /** Sperrt Siegelzeile und jeden Eintrag des Mandanten in einer eigenen Transaktion. */
    private fun ObjectPseudonymWorld.lockExclusively() {
        val entries = pseudonyms.entries(TENANT)
        fixture.unitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            pseudonyms.recorded.readSeal(tx, TENANT, LockMode.EXCLUSIVE)
            entries.forEach {
                val context = AttributeContext(TENANT, ACCOUNT, it.context.attributeId)
                checkNotNull(pseudonyms.vault.getForUpdate(tx, TENANT, context, it.token))
            }
        }
    }

    private companion object {
        const val CLEAR = "geheim-4711"
        val REJECTED = MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED)
    }
}
