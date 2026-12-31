package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.PseudonymConflict
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymWorld.Companion.form
import io.github.pt9912.openiam.blf.testing.memory.inPeer
import java.util.Base64
import java.util.UUID
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Neue Werte pseudonymisierter Attribute über `CREATE_OBJECT` und `UPDATE_OBJECT`, am vorbereiteten Befehl. */
class ObjectPseudonymProcessTest {
    private val steps = ProcessPseudonymWorld()
    private val world = steps.world

    private fun command(id: UUID?, vararg values: Pair<String, String>) = steps.Command(id, *values)

    /**
     * Beide Befehle schreiben einen neuen stabilen und einen neuen rückführbaren Wert, `UPDATE_OBJECT` denselben auch
     * erneut mit neuer Version. Die Version zählt auch das Token, das der Befehl nicht nennt.
     *
     * @spec SPEC-401 Nr. 1 e) (2)
     * @spec SPEC-236 Nr. 2 · Verweise der geschriebenen Version
     */
    @Test
    fun `beide Befehle schreiben neue Werte und denselben erneut`() {
        for ((attribute, first, second) in listOf(
            Triple("nick", "Ada", "Eva"), Triple("pin", "1234", "5678"),
        )) {
            val id = steps.run(command(null, attribute to first, "phone" to "tel-$attribute"))
            val created = world.form(id, attribute)
            assertTrue(created.startsWith(if (attribute == "nick") "D1.mac-1." else "T1."), created)
            assertEquals(1L, world.current(id).version)
            assertEquals(1L, world.entry(id, "phone").refCount)

            steps.run(command(id, attribute to second))
            val changed = world.form(id, attribute)
            assertNotEquals(created, changed, attribute)
            steps.run(command(id, attribute to second))
            assertEquals(3L to changed, world.current(id).version to world.form(id, attribute), attribute)
            assertEquals(3L, world.entry(id, "phone").refCount, attribute)
            if (attribute == "pin") {
                assertEquals(2L to second, world.entry(id, "pin").let { it.refCount to world.opened(it) })
            } else assertEquals(listOf(changed), world.forms(id, attribute).map { it.form })
        }
    }

    /**
     * Eine Vorbereitung, deren Transaktion ohne `apply` festgeschrieben wird, hinterlässt nichts: weder Eintrag,
     * Verweis, Siegelzeile noch Neusiegelung. Mit `apply` entsteht, was sie vorsah.
     *
     * @spec SPEC-401 Nr. 3 b) · die Vorbereitung schreibt nichts
     * @spec SPEC-236 Nr. 1
     */
    @Test
    fun `die Vorbereitung allein schreibt nichts`() {
        for (attribute in listOf("pin", "nick")) assertPreparedOnly(attribute, "neu-$attribute", sealed = false)
        val id = world.create("pin" to "1234")
        world.rotate(KeyPurpose.VAULT, "vault-2")
        for (value in listOf("1234", "5678")) assertPreparedOnly("pin", value, sealed = true)
        steps.run(command(null, "pin" to "1234"))
        assertEquals(2L to "vault-2", world.entry(id, "pin").let { it.refCount to it.sealKeyId })
    }

    private fun assertPreparedOnly(attribute: String, value: String, sealed: Boolean) {
        val before = world.effects()
        world.fixture.inTenant(TENANT) { tx -> command(null, attribute to value).prepare(tx) }
        assertEquals(before, world.effects(), "$attribute $value")
        assertEquals(sealed, world.pseudonyms.seal(TENANT) != null, "$attribute $value")
    }

    /**
     * Setzt der Befehl den Klartext, den die eigene Identität trägt, sieht die Prüfung eigener Vorteile dieselbe Form
     * und weist mit Ereignis ab: bei einem Token die des Eintrags, bei einem stabilen Wert auch dann, wenn die
     * Identität allein die Form unter einem abgelösten Schlüssel trägt.
     *
     * @spec SPEC-401 Nr. 3 b) · Prüfung eigener Vorteile mit der vorgesehenen Form
     * @spec SPEC-388 Nr. 1 b) · Gleichheitsformen
     * @spec SPEC-235 Nr. 4 letzter Absatz
     */
    @Test
    fun `der Klartext der eigenen Identität ist ein eigener Vorteil`() {
        val own = world.create("nick" to "eigene", "pin" to "1111")
        val target = world.create("title" to "ziel")
        val token = world.form(own, "pin")
        val stored = world.form(own, "nick")
        world.rotate(KeyPurpose.MAC, "mac-2")
        steps.advantage = { change ->
            change.form("pin") == token || change.afterEqualityForms["nick"].orEmpty().any { it.form == stored }
        }
        for ((attribute, value) in listOf("pin" to "1111", "nick" to "eigene")) {
            for (id in listOf(null, target)) {
                val rejection = steps.refused(command(id, attribute to value))
                assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode, "$attribute $id")
                assertNotNull(rejection.event, "$attribute $id")
            }
        }
        steps.checked.clear()
        steps.run(command(target, "nick" to "andere", "pin" to "2222"))
        val checked = steps.checked.single()
        assertEquals(checked.afterEqualityForms.getValue("nick"), world.forms(target, "nick"))
        assertEquals(listOf("mac-1", "mac-2"), world.forms(target, "nick").map { it.keyId })
        assertEquals(checked.form("nick"), world.form(target, "nick"))
    }

    /**
     * Ohne Eintrag zum Klartext ist die gespeicherte Form bytegleich mit der in `after` geprüften, und der Tresor führt
     * einen Eintrag mit einem Verweis.
     *
     * @spec SPEC-401 Nr. 3 b) · `apply` schreibt genau die geprüfte Form
     */
    @Test
    fun `gespeichert wird die geprüfte Form`() {
        for (existing in listOf(null, world.create("title" to "ziel"))) {
            val value = "neu-$existing"
            val id = steps.run(command(existing, "pin" to value))
            val checked = steps.checked.removeAt(0)
            assertEquals(checked.form("pin"), world.form(id, "pin"))
            assertEquals(checked.after, world.current(id))
            assertEquals(checked.form("pin"), steps.participated.removeAt(0).form("pin"))
            assertEquals(1L to value, world.entry(id, "pin").let { it.refCount to world.opened(it) })
        }
        assertEquals(2, world.pseudonyms.entries(TENANT).size)
    }

    /**
     * Weist die Prüfung eigener Vorteile wegen eines gewöhnlichen Attributs ab, bleibt trotz festgeschriebener
     * Transaktion weder Tresoreintrag noch Siegelzeile.
     *
     * @spec SPEC-401 Nr. 4 d) · ein verworfener Versuch schreibt nichts
     * @spec SPEC-236 Nr. 1 · die fehlende Zeile legt erst `record` an
     */
    @Test
    fun `ein verworfener Befehl hinterlässt weder Eintrag noch Siegelzeile`() {
        steps.advantage = { it.after?.properties?.get("title") == text("eigener") }
        val rejection = steps.refused(command(null, "pin" to "1234", "title" to "eigener"))
        assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode)
        assertEquals(emptyList<Any>(), world.entries())
        assertNull(world.pseudonyms.seal(TENANT))
    }

    /**
     * Ein Ausfall der Schlüsselverwaltung oder des Tresors in der Vorbereitung endet mit
     * `PSEUDONYMIZATION_UNAVAILABLE` ohne Ereignis und ohne Wirkung; danach gelingt derselbe Befehl.
     *
     * @spec SPEC-401 Nr. 3 b) · Ausfall in der Vorbereitung
     * @spec SPEC-236 Nr. 5
     * @spec SPEC-123 e)
     */
    @Test
    fun `ein Ausfall in der Vorbereitung weist ohne Ereignis und Wirkung ab`() {
        val keys = listOf("activeKeyId-MAC", "keys", "mac", "activeKeyId-VAULT")
        for (operation in keys + listOf("find", "get", "getForUpdate")) {
            val steps = ProcessPseudonymWorld()
            val world = steps.world
            if (operation == "getForUpdate") world.create("pin" to "1234")
            val faults = if (operation in keys) world.pseudonyms.keys.faults else world.pseudonyms.vault.faults
            faults.fail(TENANT, operation) { IllegalStateException("aus: 1234") }
            val command = steps.Command(null, "pin" to "1234")
            val rejection = steps.refused(command)
            assertEquals("PSEUDONYMIZATION_UNAVAILABLE", rejection.reasonCode, operation)
            assertNull(rejection.event, operation)
            assertFalse("1234" in "$rejection", operation)
            assertEquals(1L, world.current(steps.run(command)).version, operation)
        }
    }

    /**
     * Am geführten Attribut scheitert der Vergleich ohne Ereignis; fehlt allein sein Ergebnis, weist der Wächter ab,
     * und die Abweisung trägt ihr Ereignis.
     *
     * @spec SPEC-356 Nr. 7 · fehlendes oder gescheitertes Vergleichsergebnis
     * @spec SPEC-366 Nr. 1 a) · nicht genanntes Attribut
     */
    @Test
    fun `ohne Vergleichsergebnis am geführten Attribut wird nichts geschrieben`() {
        val id = world.create("nick" to "Ada")
        world.rotate(KeyPurpose.MAC, "mac-2")
        steps.led += "nick"
        world.pseudonyms.keys.faults.fail(TENANT, "mac") { IllegalStateException("aus") }
        val failed = steps.refused(command(id, "nick" to "Ada"))
        assertEquals("PSEUDONYMIZATION_UNAVAILABLE" to null, failed.reasonCode to failed.event)
        assertEquals(0, steps.guarded.size)

        steps.compares = false
        val missing = steps.refused(command(id, "nick" to "Ada"))
        assertEquals("PSEUDONYMIZATION_UNAVAILABLE", missing.reasonCode)
        assertEquals("REJECTED", missing.event?.outcome)
        assertTrue(checkNotNull(steps.guarded.single().objects.single().form("nick")).startsWith("D1.mac-2."))
        steps.compares = true
        steps.run(command(id, "nick" to "Ada"))
        assertEquals(2L, world.current(id).version)
    }

    /**
     * Fällt die Schlüsselverwaltung oder der Tresor erst beim Anwenden aus, ist es dieselbe Abweisung ohne Ereignis;
     * die Transaktion des Schritts endet ohne Wirkung, und danach gelingt derselbe Befehl.
     *
     * @spec SPEC-401 Nr. 3 b) · Ausfall in `apply`
     */
    @Test
    fun `ein Ausfall beim Anwenden weist ohne Ereignis und Wirkung ab`() {
        for (operation in listOf("activeKeyId-VAULT", "seal", "insert", "addRef", "reseal")) {
            val steps = ProcessPseudonymWorld()
            val world = steps.world
            if (operation in listOf("addRef", "reseal")) world.create("pin" to "1234")
            if (operation == "reseal") world.rotate(KeyPurpose.VAULT, "vault-2")
            val isKeyCall = operation in listOf("activeKeyId-VAULT", "seal")
            val faults = if (isKeyCall) world.pseudonyms.keys.faults else world.pseudonyms.vault.faults
            val command = steps.Command(null, "pin" to "1234")
            val before = world.effects()
            val rejection = assertThrows<CommandRejected>(operation) {
                steps.run(command) { faults.fail(TENANT, operation) { IllegalStateException("aus: 1234") } }
            }
            assertEquals("PSEUDONYMIZATION_UNAVAILABLE" to null, rejection.reasonCode to rejection.event, operation)
            assertEquals(before, world.effects(), operation)
            assertEquals(1L, world.current(steps.run(command)).version, operation)
        }
    }

    /**
     * Der vorbereitete Befehl gilt in seiner Transaktion und an seiner Komponente; sonst weist `apply` ihn ohne Wirkung
     * ab. Seine Textausgabe nennt den Klartext nicht.
     *
     * @spec SPEC-401 Nr. 3 b) · an die Transaktion gebunden
     * @spec SPEC-236 Nr. 1
     */
    @Test
    fun `der vorbereitete Befehl ist nicht übertragbar und nennt keinen Klartext`() {
        for (attribute in listOf("pin", "nick")) {
            val command = command(null, attribute to "geheim")
            val before = world.effects()
            val left = world.fixture.inTenant(TENANT) { command.prepare(it) }
            assertFalse("geheim" in "$left", "$left")
            assertThrows<IllegalArgumentException> { world.fixture.inTenant(TENANT) { command.apply(it, left) } }
            val stranger = steps.Command(null, attribute to "geheim", component = steps.bind())
            assertThrows<IllegalArgumentException> {
                world.fixture.inTenant(TENANT) { tx -> stranger.apply(tx, command.prepare(tx)) }
            }
            assertEquals(before, world.effects(), attribute)
        }
    }

    /**
     * Der Befehl einer Activity schreibt neue Werte mit denselben Prüfungen: Eigene Vorteile weisen ihn ab, und
     * gespeichert wird die geprüfte Form.
     *
     * @spec SPEC-401 Nr. 3 b) · `execute` außerhalb der Standwahl
     */
    @Test
    fun `eine Activity schreibt neue Werte mit denselben Prüfungen`() {
        for ((attribute, value) in listOf("nick" to "Ada", "pin" to "1234")) {
            val result = world.fixture.inTenant(TENANT) { command(null, attribute to value).execute(it) }
            assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
            val id = checkNotNull(result.resourceId)
            assertEquals(steps.checked.removeAt(0).form(attribute), world.form(id, attribute))
            world.fixture.inTenant(TENANT) { command(id, attribute to value).execute(it) }
            steps.checked.clear()
            assertEquals(2L, world.current(id).version)

            val own = world.form(id, attribute)
            steps.advantage = { it.form(attribute) == own }
            val before = world.effects()
            val rejection = assertThrows<CommandRejected> {
                world.fixture.inTenant(TENANT) { command(null, attribute to value).execute(it) }
            }
            assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode)
            assertEquals(before, world.effects())
            steps.advantage = { false }
            steps.checked.clear()
        }
    }

    /**
     * Den Klartext eines anderen Objekts weist schon die Vorbereitung ab, wenn er keinen eigenen Vorteil ergibt, auch
     * bei einem stabilen Wert unter einem abgelösten Schlüssel, ohne Ereignis und ohne Tresorzustand.
     *
     * @spec SPEC-253 Nr. 6
     * @spec SPEC-235 Nr. 4 · Eindeutigkeit
     */
    @Test
    fun `ein vergebener Wert ist schon in der Vorbereitung UNIQUENESS_VIOLATED`() {
        val owner = world.create("mail" to "ada@example.org", "phone" to "+49 30 1")
        val target = world.create("title" to "ziel")
        world.rotate(KeyPurpose.MAC, "mac-2")
        for ((attribute, value) in listOf("mail" to "ada@example.org", "phone" to "+49 30 1")) {
            for (id in listOf(null, target)) {
                val rejection = steps.refused(command(id, attribute to value, "pin" to "neu"))
                assertEquals("UNIQUENESS_VIOLATED" to null, rejection.reasonCode to rejection.event, attribute)
            }
        }
        steps.run(command(owner, "mail" to "ada@example.org", "phone" to "+49 30 1"))
        assertEquals(2L, world.current(owner).version)
    }

    /**
     * Ein vergebener Wert mit eigenem Vorteil ist in der Vorbereitung `OWN_ADVANTAGE_REJECTED`: mit demselben Ereignis
     * und Protokoll wie ein freier Wert, ohne Hinweis auf den vergebenen und ohne Wirkung.
     *
     * @spec SPEC-401 Nr. 4 d) · Vorrang vor der Eindeutigkeit
     */
    @Test
    fun `der eigene Vorteil geht einem vergebenen Wert vor`() {
        val target = takenValues()
        steps.advantage = { true }
        for ((attribute, value) in TAKEN) for (id in listOf(null, target)) {
            val taken = observed { steps.refused(command(id, attribute to value)) }
            val free = observed { steps.refused(command(id, attribute to "frei")) }
            assertEquals("OWN_ADVANTAGE_REJECTED", taken.first, "$attribute $id")
            assertEquals(free, taken, "$attribute $id")
        }
    }

    /**
     * Auch `execute` weist einen vergebenen Wert mit eigenem Vorteil als `OWN_ADVANTAGE_REJECTED` mit dem Ereignis
     * `REJECTED` ab, ohne Wirkung.
     *
     * @spec SPEC-440 Nr. 5 · Vorrang bei `execute`
     */
    @Test
    fun `der eigene Vorteil geht auch in einer Activity einem vergebenen Wert vor`() {
        val target = takenValues()
        steps.advantage = { true }
        for ((attribute, value) in TAKEN) for (id in listOf(null, target)) {
            val before = world.effects()
            val rejection = assertThrows<CommandRejected> {
                world.fixture.inTenant(TENANT) { command(id, attribute to value).execute(it) }
            }
            assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode, "$attribute $id")
            assertEquals("REJECTED", rejection.event?.outcome, "$attribute $id")
            assertEquals(before, world.effects(), "$attribute $id")
        }
    }

    /**
     * Fällt die Prüfung eigener Vorteile aus, gilt ihr Fehler auch bei einem vergebenen Wert, ebenso ohne gebundene
     * Prüfung bei aktivem Modell. Ohne beides ist der Wert `UNIQUENESS_VIOLATED`.
     *
     * @spec SPEC-401 Nr. 4 d) · Ausfall der Prüfung vor der Eindeutigkeit
     */
    @Test
    fun `der Ausfall der Vorteilsprüfung geht einem vergebenen Wert vor`() {
        val target = takenValues()
        val unchecked = steps.bind(checking = false)
        for ((attribute, value) in TAKEN) for (id in listOf(null, target)) {
            for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
                steps.unavailable = code
                assertEquals(code.name, steps.refused(command(id, attribute to value)).reasonCode, "$attribute $id")
            }
            steps.unavailable = null
            val bare = steps.Command(id, attribute to value, component = unchecked)
            world.fixture.model = RuleStandContent(RuleStand("policy", "1", "sha256:policy", 1), "{}")
            assertEquals("POLICY_UNAVAILABLE", steps.refused(bare).reasonCode, "$attribute $id")
            world.fixture.model = null
            assertEquals("UNIQUENESS_VIOLATED", steps.refused(bare).reasonCode, "$attribute $id")
        }
    }

    /** Ein Objekt trägt [TAKEN], `mail` allein mit der Form unter dem abgelösten Schlüssel; Ergebnis ist ein anderes. */
    private fun takenValues(): UUID {
        world.create(*TAKEN.toTypedArray())
        world.rotate(KeyPurpose.MAC, "mac-2")
        return world.create("title" to "ziel")
    }

    /** Code, Ereignis ohne `auditId`, Ursache, unterdrückte Ausnahmen und Protokoll einer Abweisung. */
    private fun observed(call: () -> CommandRejected): Pair<String, List<Any?>> {
        val lines = mutableListOf<String>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                lines += "${record.loggerName} ${record.message} ${record.thrown}"
            }

            override fun flush() = Unit
            override fun close() = Unit
        }
        val root = Logger.getLogger("")
        root.addHandler(handler)
        try {
            val rejection = call()
            val event = checkNotNull(rejection.event).copy(auditId = UUID(0, 0))
            return rejection.reasonCode to listOf(event, rejection.cause, rejection.suppressed.toList(), lines)
        } finally {
            root.removeHandler(handler)
        }
    }

    /**
     * Den vorbereiteten Befehl ohne Wirkung nimmt allein seine Komponente an; eine fremde schreibt keine Urheber.
     *
     * @spec SPEC-401 Nr. 3 b) · Besitzer des vorbereiteten Befehls
     */
    @Test
    fun `ein fremder Handler nimmt NO_EFFECT nicht an`() {
        val id = world.create("title" to "gleich")
        val own = command(id, "title" to "gleich")
        val stranger = steps.Command(id, "title" to "gleich", component = steps.bind())
        assertThrows<IllegalArgumentException> {
            world.fixture.inTenant(TENANT) { tx ->
                val left = own.prepare(tx)
                assertEquals(CommandResult.Outcome.NO_EFFECT, left.outcome)
                stranger.apply(tx, left)
            }
        }
    }

    /**
     * Ein beim Ziehen vergebenes Token ersetzt die Vorbereitung im selben Durchlauf. Wird es erst danach vergeben,
     * endet `apply` mit dem gekennzeichneten Konflikt ohne Wirkung, und der erneute Schritt zieht ein neues.
     *
     * @spec SPEC-237 Nr. 4 · Kollision in `propose` und in `record`
     */
    @Test
    fun `ein vergebenes Token ersetzt die Vorbereitung, danach ist es ein Konflikt`() {
        val random = world.pseudonyms.keys.random
        random += listOf(bytes(1), bytes(1), bytes(2))
        world.create("pin" to "1111")
        val attempts = world.fixture.unitOfWork.attempts
        assertEquals(encoded(2), world.form(steps.run(command(null, "pin" to "2222")), "pin"))
        assertEquals(1, world.fixture.unitOfWork.attempts - attempts)

        random += listOf(bytes(3), bytes(3), bytes(4))
        val command = command(null, "pin" to "3333")
        var after = emptyList<Any?>()
        val failure = assertThrows<TransactionFailed> {
            steps.run(command) {
                inPeer { world.create("pin" to "4444") }
                after = world.effects()
            }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
        assertTrue(failure.cause is PseudonymConflict)
        assertEquals(after, world.effects())
        assertEquals(encoded(4), world.form(steps.run(command), "pin"))
    }

    /**
     * Ein geführtes stabiles Attribut auf denselben Klartext nach einem Schlüsselwechsel: Der Wächter sieht die
     * gespeicherte Form, die Prüfung eigener Vorteile, der Objektzustand und die Teilnehmer die unter dem aktiven
     * Schlüssel, und die Version steigt. Ein anderer Klartext ist `ATTRIBUTE_SOURCE_MANAGED` ohne Version und Form.
     *
     * @spec SPEC-366 Nr. 1 a)
     * @spec SPEC-356 Nr. 7
     */
    @Test
    fun `derselbe Klartext am geführten Attribut wird unter dem aktiven Schlüssel geschrieben`() {
        val id = world.create("nick" to "Ada")
        val stored = world.form(id, "nick")
        world.rotate(KeyPurpose.MAC, "mac-2")
        steps.led += "nick"
        steps.run(command(id, "nick" to "Ada"))
        val written = world.form(id, "nick")
        assertTrue(written.startsWith("D1.mac-2."))
        assertEquals(stored, steps.guarded.single().objects.single().form("nick"))
        assertEquals(emptyMap<String, Any>(), steps.guarded.single().objects.single().afterEqualityForms)
        for (seen in listOf(steps.checked.single(), steps.participated.single())) {
            assertEquals(written, seen.form("nick"))
            assertEquals(world.forms(id, "nick"), seen.afterEqualityForms["nick"])
        }
        assertEquals(2L, world.current(id).version)

        steps.guarded.clear()
        val rejection = steps.refused(command(id, "nick" to "Eva"))
        assertEquals("ATTRIBUTE_SOURCE_MANAGED", rejection.reasonCode)
        assertNotNull(rejection.event)
        assertTrue(checkNotNull(steps.guarded.single().objects.single().form("nick")).startsWith("D1.mac-2."))
    }

    /**
     * `TransactionFailed` aus einem Aufruf des Tresors erreicht den Aufrufer unverändert, in der Vorbereitung und beim
     * Anwenden: keine Abweisung, kein Ereignis, keine Wirkung; danach gelingt derselbe Befehl. Gestellt ist jede Art.
     *
     * @spec SPEC-236 Nr. 8 · `TransactionFailed`
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `TransactionFailed aus dem Tresor bleibt unverändert`() {
        val prepared = listOf("find", "get", "getForUpdate")
        for (kind in TransactionFailed.Kind.entries) for (operation in prepared + listOf("insert", "addRef", "reseal")) {
            val steps = ProcessPseudonymWorld()
            val world = steps.world
            if (operation in listOf("getForUpdate", "addRef", "reseal")) world.create("pin" to "1234")
            if (operation == "reseal") world.rotate(KeyPurpose.VAULT, "vault-2")
            val command = steps.Command(null, "pin" to "1234")
            val failure = TransactionFailed(kind)
            val fail = { world.pseudonyms.vault.faults.fail(TENANT, operation) { failure } }
            val before = world.effects()
            if (operation in prepared) fail()
            val thrown = assertThrows<TransactionFailed>("$operation $kind") {
                steps.run(command) { if (operation !in prepared) fail() }
            }
            assertSame(failure, thrown, "$operation $kind")
            assertEquals(before, world.effects(), "$operation $kind")
            assertEquals(emptyList<Any>(), world.fixture.state.audit.filter { it.outcome == "REJECTED" })
            assertEquals(1L, world.current(steps.run(command)).version, "$operation $kind")
        }
    }

    private companion object {
        val TAKEN = listOf("slug" to "ada", "mail" to "ada@example.org", "phone" to "+49 30 1")

        fun bytes(seed: Int) = ByteArray(32) { seed.toByte() }
        fun encoded(seed: Int) = "T1." + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes(seed))
    }
}
