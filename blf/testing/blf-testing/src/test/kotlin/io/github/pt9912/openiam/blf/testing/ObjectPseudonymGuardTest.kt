package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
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
 * `OCP-SC-21` an Kern und Double, hier dazu bei Wiederholung, führendem Modul und Beziehungen.
 */
internal class ObjectPseudonymGuardTest {
    private enum class Command { CREATE, UPDATE }

    /** Objektport mit einem Wächter, der [verdict] antwortet und festhält, was er erhielt. */
    private class Guarded(
        creations: List<ModuleObjectCreation> = emptyList(),
        forms: (ObjectPseudonymWorld) -> PseudonymVersionForms? = { it.pseudonyms.forms },
    ) {
        val world = ObjectPseudonymWorld()
        val seen = mutableListOf<MutationChange>()
        var verdict: MutationVerdict = MutationVerdict.Allow

        /** Läuft vor jeder Transaktion des Ports mit ihrer Nummer im laufenden Befehl. */
        var beforeTransaction: (Int) -> Unit = { }

        /** So viele erste Transaktionen eines Befehls enden nach ihrer Arbeit mit `CONFLICT`. */
        var conflicts = 0

        /** Endet die Lesung des Wächters in seinem Aufruf mit dieser Nummer mit einem Fehler der Datenhaltung. */
        var readFailure: (Int) -> TransactionFailed? = { null }
        private var transactions = 0
        private val guard = object : MutationGuard {
            override fun stands(tenantId: TenantId, change: MutationChange) = emptyList<StandKey>()

            override fun check(tx: Transaction, context: WriteContext, change: MutationChange): MutationVerdict {
                seen += change
                readFailure(seen.size)?.let { throw it }
                return verdict
            }
        }
        private val work = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                val number = ++transactions
                beforeTransaction(number)
                return world.fixture.unitOfWork.execute(scope) { tx ->
                    work(tx).also { if (number <= conflicts) throw TransactionFailed(TransactionFailed.Kind.CONFLICT) }
                }
            }
        }

        init {
            world.component = world.fixture.bindComponent(
                guards = listOf(guard), work = work, forms = forms(world), moduleCreations = creations,
            )
        }

        /** Führt [command] mit [values] aus; die Änderung trifft [id]. */
        fun run(command: Command, id: UUID, vararg values: Pair<String, String>): Any {
            transactions = 0
            seen.clear()
            world.calls.clear()
            return if (command == Command.CREATE) world.create(*values) else world.update(id, *values)
        }

        fun after(): Map<String, ObjectValue> = checkNotNull(seen.single().objects.single().after).properties

        /** Jeder Aufruf des Wächters nennt `mail` und `pin` als Form, der letzte die an [id] gespeicherte. */
        fun assertStoredForms(id: UUID, what: String) {
            val formed = seen.map { change ->
                checkNotNull(change.objects.single().after).properties.filterKeys { it in setOf("mail", "pin") }
            }
            for (values in formed) {
                assertEquals(setOf("mail", "pin"), values.keys, what)
                assertTrue(values.values.all { it is PseudonymizedValue }, what)
            }
            assertEquals(world.current(id).properties.filterKeys { it in formed.last() }, formed.last(), what)
        }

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

    /**
     * Endet die erste Transaktion mit `CONFLICT`, ruft die Wiederholung den Wächter erneut, und er erhält beide Male
     * Formen. Die der Wiederholung sind die gespeicherten.
     *
     * @spec SPEC-366 Nr. 1 a) gespeicherte Form im Nachher
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `auch bei einer Wiederholung nach Konflikt erhaelt der Waechter Formen`() {
        for (command in Command.entries) {
            val guarded = Guarded()
            val target = guarded.world.create("title" to "eins")
            guarded.conflicts = 1
            val result = guarded.run(command, target, "mail" to CLEAR, "pin" to CLEAR)
            assertEquals(2, guarded.seen.size, "$command")
            guarded.assertStoredForms(if (command == Command.CREATE) result as UUID else target, "$command")
        }
    }

    /**
     * Scheitert eine Lesung des Wächters, ist das keine Abweisung: Nach `CONFLICT` läuft der Befehl erneut, der Wächter
     * erhält wieder Formen, und gespeichert sind die der Wiederholung. Nach `UNAVAILABLE` endet der Befehl mit
     * `PERSISTENCE_UNAVAILABLE`, ohne Form, Tresoreintrag oder Audit-Ereignis.
     *
     * @spec SPEC-441 Nr. 2 e) Fehler der Datenhaltung am Wächter nach der Formbildung
     * @spec SPEC-235 Nr. 4 · kein Teilzustand
     */
    @Test
    fun `eine gescheiterte Lesung des Waechters hinterlaesst keine Form`() {
        for (command in Command.entries) {
            val guarded = Guarded()
            val world = guarded.world
            val target = world.create("title" to "eins")
            val before = world.effects()
            val events = world.fixture.state.audit.size
            guarded.readFailure = { TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) }
            val code = world.code("$command") { guarded.run(command, target, "mail" to CLEAR, "pin" to CLEAR) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code, "$command")
            assertEquals(1, guarded.seen.size, "$command")
            assertEquals(emptyList<String>(), guarded.writes(), "$command")
            assertEquals(before, world.effects(), "$command")
            assertEquals(events, world.fixture.state.audit.size, "$command")

            guarded.readFailure = { call -> TransactionFailed(TransactionFailed.Kind.CONFLICT).takeIf { call == 1 } }
            val result = guarded.run(command, target, "mail" to CLEAR, "pin" to CLEAR)
            assertEquals(2, guarded.seen.size, "$command")
            guarded.assertStoredForms(if (command == Command.CREATE) result as UUID else target, "$command")
            assertEquals(1, world.entries().size, "$command")
        }
    }

    /**
     * Legt ein führendes Modul über seinen gebundenen Eingang an, erhält der Wächter die gespeicherten Formen.
     *
     * @spec SPEC-366 Nr. 1 a) gespeicherte Form im Nachher
     */
    @Test
    fun `bei der Anlage durch ein fuehrendes Modul erhaelt der Waechter Formen`() {
        lateinit var module: BoundObjectCreator
        val guarded = Guarded(listOf(ModuleObjectCreation(ACCOUNT, "AccountPort.open") { module = it }))
        val values = ObjectPseudonymWorld.texts("mail" to CLEAR, "pin" to CLEAR)
        val id = module.create(guarded.world.admin, "modul-1", values).objectId
        assertEquals(1, guarded.seen.size)
        guarded.assertStoredForms(id, "Modul")
    }

    /**
     * Schreibt der Befehl mit den Werten Beziehungen, erhält der Wächter in derselben Änderung die Beziehungen und die
     * gespeicherten Formen: bei Anlage und Änderung mit neuer, bei Änderung auch mit entfernter Beziehung.
     *
     * @spec SPEC-366 Nr. 1 a) gespeicherte Form im Nachher
     */
    @Test
    fun `beim Schreiben mit Beziehungen erhaelt der Waechter Formen`() {
        val guarded = Guarded()
        val world = guarded.world
        world.fixture.declareRelation(RelationDeclaration(LINK, ACCOUNT, ACCOUNT))
        val types = setOf(ACCOUNT)
        val operator = world.fixture.principal(TENANT, "operator", ObjectRights(
            readTypes = types, create = types, update = types,
            createRelation = setOf(LINK), deleteRelation = setOf(LINK),
        ))
        val target = world.create("title" to "ziel")
        val added = listOf(RelationAddition(LINK, target))
        fun assertWritten(id: UUID, what: String, counts: Pair<Int, Int>) {
            val change = guarded.seen.single()
            assertEquals(counts, change.addedRelations.size to change.removedRelations.size, what)
            guarded.assertStoredForms(id, what)
            guarded.seen.clear()
        }

        guarded.seen.clear()
        val creation = world.creation("mail" to "a", "pin" to "a").copy(relations = added)
        val id = world.component.create(operator, creation).objectId
        assertWritten(id, "Anlage", 1 to 0)

        val link = world.fixture.state.relations.values.single()
        val removal = listOf(RelationToRemove(LINK, link.relationId, link.version))
        world.component.update(operator, world.change(id, "mail" to "b", "pin" to "b").copy(removeRelations = removal))
        assertWritten(id, "Änderung mit entfernter Beziehung", 0 to 1)

        world.component.update(operator, world.change(id, "mail" to "c", "pin" to "c").copy(addRelations = added))
        assertWritten(id, "Änderung mit neuer Beziehung", 1 to 0)
    }

    /**
     * Der Wächter erhält je gesetztem Wert mit stabiler Form die Gleichheitsformen, die der Befehl speichert, unter
     * zwei Schlüsseln je eine. Für einen rückführbaren Wert und für ein nicht genanntes Attribut erhält er keine.
     *
     * @spec SPEC-388 Nr. 1 b) · Inhalt von `afterEqualityForms`
     */
    @Test
    fun `der Waechter erhaelt die Gleichheitsformen der gesetzten Werte`() {
        for (command in Command.entries) {
            val guarded = Guarded()
            val target = guarded.world.create("nick" to "vorher")
            guarded.world.rotate(KeyPurpose.MAC, "mac-2")
            val result = guarded.run(command, target, "mail" to CLEAR, "pin" to CLEAR)
            val id = if (command == Command.CREATE) result as UUID else target
            val stored = guarded.world.forms(id, "mail")
            assertEquals(2, stored.size, "$command")
            assertEquals(mapOf("mail" to stored), guarded.seen.single().objects.single().afterEqualityForms, "$command")
        }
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
        const val LINK = "link"
        val REJECTED = MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED)
    }
}
