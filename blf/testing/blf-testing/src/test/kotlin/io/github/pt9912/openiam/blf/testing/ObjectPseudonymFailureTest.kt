package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/** Konflikte und Ausfälle der Pseudonymisierung beim Schreiben über den Objektport des Kerns. */
class ObjectPseudonymFailureTest {
    /** Was einem Durchlauf widerfährt: Konflikt an der Siegelzeile, am Suchschlüssel, gewöhnlicher Konflikt, nichts. */
    private enum class Step { SEAL, LOOKUP, PLAIN, NONE }

    /** Ausgang und Zahl der Durchläufe einer Anlage, deren Durchläufe [steps] folgen; danach geschieht nichts. */
    private class Course(steps: List<Step>, maxAttempts: Int = ObjectComponent.TRANSACTION_MAX_ATTEMPTS) {
        val world = ObjectPseudonymWorld()
        private val script = ArrayDeque(steps)
        private var attempts = 0
        private val work = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                attempts++
                val step = script.removeFirstOrNull() ?: Step.NONE
                if (step == Step.SEAL) world.pseudonyms.rows.hiddenSealReads = 1
                if (step == Step.LOOKUP) world.pseudonyms.vault.conflict(TENANT, 1, winner = false)
                return world.fixture.unitOfWork.execute(scope) { tx ->
                    work(tx).also { if (step == Step.PLAIN) throw TransactionFailed(TransactionFailed.Kind.CONFLICT) }
                }
            }
        }
        val before: List<Any?>
        val code: ErrorCode?

        init {
            world.create("pin" to "vorher")
            before = world.effects()
            world.component = world.fixture.bindComponent(work = work, maxAttempts = maxAttempts)
            code = runCatching { world.create("pin" to "1234") }.exceptionOrNull()
                ?.let { (it as BlfException).code }
        }

        fun outcome() = code to attempts
    }

    /**
     * Ein gekennzeichneter Konflikt wiederholt den ganzen Aufruf einmal, und der zweite Durchlauf verwendet den
     * Eintrag des anderen. Der zweite, gleich ob an derselben Stelle, endet mit `PSEUDONYMIZATION_UNAVAILABLE` nach
     * genau zwei Durchläufen und ohne Wirkung.
     *
     * @spec SPEC-237 Nr. 4 · eine Wiederholung
     * @spec SPEC-236 Nr. 7 b)
     * @spec SPEC-236 Nr. 8 j) · Satz 9
     */
    @Test
    fun `ein Konflikt an Siegelzeile oder Suchschlüssel wiederholt einmal und der zweite endet`() {
        for (first in listOf(Step.SEAL, Step.LOOKUP)) {
            assertEquals(null to 2, Course(listOf(first)).outcome(), "$first")
            for (second in listOf(Step.SEAL, Step.LOOKUP)) {
                val course = Course(listOf(first, second))
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE to 2, course.outcome(), "$first, $second")
                assertEquals(course.before, course.world.effects(), "$first, $second")
            }
        }
        val world = ObjectPseudonymWorld()
        val winner = world.pseudonyms.vault.conflict(TENANT, 1, winner = true)
        val id = world.create("pin" to "1234")
        assertEquals(winner?.form, world.form(id, "pin"))
        assertEquals(2L, world.entry(id, "pin").refCount)
    }

    /**
     * Gewöhnliche Konflikte zählen allein gegen `TRANSACTION_MAX_ATTEMPTS`: Zwischen zwei gekennzeichneten beenden sie
     * nichts, und allein enden sie mit `PERSISTENCE_UNAVAILABLE` nach der Höchstzahl. Der erste gekennzeichnete im
     * letzten erlaubten Durchlauf wird nicht wiederholt und endet ebenso.
     *
     * @spec SPEC-237 Nr. 4 · letzter erlaubter Durchlauf
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `gewöhnliche Konflikte und der letzte erlaubte Durchlauf folgen der Höchstzahl`() {
        val plain = { count: Int -> List(count) { Step.PLAIN } }
        assertEquals(null to 3, Course(listOf(Step.SEAL, Step.PLAIN)).outcome())
        assertEquals(null to 5, Course(plain(4)).outcome())
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE to 5, Course(plain(6)).outcome())
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE to 3,
            Course(listOf(Step.SEAL, Step.PLAIN, Step.LOOKUP)).outcome())
        for (step in listOf(Step.SEAL, Step.LOOKUP)) {
            val last = Course(plain(4) + step)
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE to 5, last.outcome(), "$step")
            assertEquals(last.before, last.world.effects(), "$step")
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE to 1, Course(listOf(step), maxAttempts = 1).outcome(), "$step")
        }
    }

    /**
     * Fällt ein Aufruf der Schlüsselverwaltung oder des Tresors aus, endet die Mutation mit
     * `PSEUDONYMIZATION_UNAVAILABLE` ohne Objekt, Eintrag, Siegelzeile und Ereignis und ohne Wiederholung. Danach
     * gelingt dieselbe Mutation mit derselben `commandId`.
     *
     * @spec SPEC-236 Nr. 5
     * @spec SPEC-235 Nr. 4 · fail-closed
     */
    @Test
    fun `jeder Ausfall endet ohne Wirkung und dieselbe Mutation gelingt danach`() {
        val outages = listOf("activeKeyId-MAC", "keys", "mac", "activeKeyId-VAULT", "seal", "find", "insert")
        for (operation in outages) assertOutage(ObjectPseudonymWorld(), operation, "1234", refCount = 1)
        for (operation in listOf("getForUpdate", "addRef", "reseal")) {
            val world = ObjectPseudonymWorld()
            world.create("pin" to "1234")
            if (operation == "reseal") world.rotate(KeyPurpose.VAULT, "vault-2")
            assertOutage(world, operation, "1234", refCount = 2)
        }
    }

    private fun assertOutage(world: ObjectPseudonymWorld, operation: String, clear: String, refCount: Long) {
        val isKeyCall = operation in listOf("activeKeyId-MAC", "activeKeyId-VAULT", "keys", "mac", "seal")
        val faults = if (isKeyCall) world.pseudonyms.keys.faults else world.pseudonyms.vault.faults
        faults.fail(TENANT, operation) { IllegalStateException("aus: $clear") }
        val creation = world.creation("mail" to "ada@example.org", "pin" to clear)
        val before = world.effects()
        val attempts = world.fixture.unitOfWork.attempts
        val failure = world.failure(operation) { world.component.create(world.admin, creation) }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code, operation)
        assertFalse(clear in failure.message.orEmpty(), operation)
        assertEquals(before, world.effects(), operation)
        assertEquals(1, world.fixture.unitOfWork.attempts - attempts, operation)
        val id = world.component.create(world.admin, creation).objectId
        assertEquals(refCount, world.entry(id, "pin").refCount, operation)
        assertEquals(1, world.forms(id, "mail").size, operation)
    }

    /**
     * Ohne gebundene Formbildung weist der Objektport jeden gesetzten pseudonymisierten Wert ab, ohne ihn als Klartext
     * zu speichern; andere Werte schreibt er.
     *
     * @spec SPEC-235 Nr. 4 · ein Schreibweg, der nicht pseudonymisieren kann, weist ab
     */
    @Test
    fun `ohne Formbildung weist der Objektport einen pseudonymisierten Wert ab`() {
        val world = ObjectPseudonymWorld()
        world.component = world.fixture.bindComponent(forms = null)
        val id = world.create("title" to "eins", "slug" to "eins")
        for (attribute in listOf("mail", "pin")) {
            val before = world.effects()
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, world.code { world.create(attribute to "1234") })
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, world.code { world.update(id, attribute to "1234") })
            assertEquals(before, world.effects(), attribute)
        }
        assertEquals(2, world.update(id, "title" to "zwei", "mail" to null))
    }

    /**
     * `TransactionFailed` aus einem Aufruf des Tresors ist kein Ausfall der Pseudonymisierung: `CONFLICT` wiederholt
     * den Aufruf wie jeder andere, hier zweimal nacheinander, `UNAVAILABLE` und `OUTCOME_UNKNOWN` enden mit
     * `PERSISTENCE_UNAVAILABLE`. Das gilt auch für das Zählen eines fortgeführten Tokens.
     *
     * @spec SPEC-236 Nr. 8 · `TransactionFailed`
     */
    @Test
    fun `TransactionFailed aus dem Tresor folgt den Regeln der Datenhaltung`() {
        val calls = listOf("find", "insert", "getForUpdate", "addRef", "reseal", "addRef fortgeführt")
        for (call in calls) for (kind in TransactionFailed.Kind.entries) {
            val world = ObjectPseudonymWorld()
            val id = world.create("pin" to "1234")
            if (call == "reseal") world.rotate(KeyPurpose.VAULT, "vault-2")
            world.pseudonyms.vault.faults.fail(TENANT, call.substringBefore(' '), 2) { TransactionFailed(kind) }
            val attempts = world.fixture.unitOfWork.attempts
            val result = runCatching {
                when (call) {
                    "insert" -> world.create("pin" to "5678")
                    "addRef fortgeführt" -> world.update(id, "title" to "neu")
                    else -> world.create("pin" to "1234")
                }
            }.exceptionOrNull()
            val used = world.fixture.unitOfWork.attempts - attempts
            if (kind == TransactionFailed.Kind.CONFLICT) {
                assertEquals(null to 3, result to used, "$call, $kind")
            } else {
                val code = (result as? BlfException)?.code
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE to 1, code to used, "$call, $kind")
            }
        }
    }

    /**
     * Die Wiederholung vergleicht zuerst den Inhalt: Ist der Schlüssel des Vergleichs nicht nutzbar, endet sie auch ohne
     * Leserecht mit `PSEUDONYMIZATION_UNAVAILABLE`, danach mit `ACCESS_DENIED`. Ein pseudonymisiertes Attribut setzt der
     * Port ohne Frage nach `pseudonym.query`.
     *
     * @spec SPEC-383 Nr. 4 c) und d) (1)
     */
    @Test
    fun `die Wiederholung braucht den Schlüssel des Vergleichs vor dem Leserecht`() {
        val world = ObjectPseudonymWorld()
        val id = world.create("mail" to "ada@example.org", "pin" to "1234")
        val change = world.change(id, "mail" to "eva@example.org", "pin" to "5678")
        val result = world.component.update(world.admin, change)
        assertEquals(result, world.component.update(world.admin, change))
        val type = setOf(world.typeId)
        world.fixture.principal(TENANT, "operator", ObjectRights(create = type, update = type))
        val before = world.effects()
        world.pseudonyms.keys.faults.fail(TENANT, "mac") { IllegalStateException("aus") }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, world.code { world.component.update(world.admin, change) })
        assertEquals(ErrorCode.ACCESS_DENIED, world.code { world.component.update(world.admin, change) })
        assertEquals(before, world.effects())
        assertFalse(world.fixture.authorizationQuestions.any { it.action == "pseudonym.query" })
    }
}
