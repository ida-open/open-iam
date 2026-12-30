package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.NOW
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.TYPE
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.WRITE
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.registry
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.texts
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Path
import java.sql.SQLException
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Geschützte Werte am Objektport der Basiskomposition gegen PostgreSQL: Formen, Tresor, Siegelzeile und Objekt in einer
 * Transaktion, dazu Wettbewerb zweier Mutationen und Ausfälle. Je Fall ein eigener Mandant.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class ProtectedValuesDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("protected_values", Referenzschema.registry(registry), work)
        ProtectedValuesFixture.install(url)
    }

    private fun world(name: String, test: (ProtectedValuesFixture) -> Unit) =
        ProtectedValuesFixture(url, name).use(test)

    /**
     * Der Snapshot stammt aus den registrierten Typen und steht am Schemaport; eine ungültige Instanz scheitert an ihm,
     * eine gültige mit Text, Zahl und Referenz trägt seine Version und ist wieder lesbar. Danach sind Snapshot und
     * Typen unverändert.
     *
     * @spec LH-FA-01 Happy
     */
    @Test
    fun `ein Typ mit Text Zahl und Referenz wird gegen den Snapshot geprüft gespeichert und gelesen`() =
        world("protected-type") { world ->
            val snapshot = checkNotNull(world.app.schemaQueries.getType(world.caller, TYPE))
            assertEquals(registry.snapshot(TYPE), snapshot)
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, world.code("Pflichtfeld") {
                world.app.commands.create(world.caller,
                    ObjectCreation("ohne-name", TYPE, mapOf("level" to TypedValue.Integer(1))))
            })
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, world.code("Datentyp") {
                world.app.commands.create(world.caller,
                    ObjectCreation("falsch", TYPE, texts("name" to "a", "level" to "1")))
            })
            val target = world.create()
            val values = texts("name" to "Instanz") + ("level" to TypedValue.Integer(3))
            val created = world.app.commands.create(world.caller,
                ObjectCreation("gueltig", TYPE, values, relations = listOf(RelationAddition(LINK, target))))
            val read = world.current(created.objectId)
            assertEquals(values, read.properties)
            assertEquals(snapshot.version, read.schemaVersion)
            val relation = world.app.queries.getRelation(world.caller, LINK, created.relations.single().relationId)
            assertEquals(created.objectId to target, relation.sourceId to relation.targetId)
            assertEquals(snapshot, world.app.schemaQueries.getType(world.caller, TYPE))
            assertEquals(registry.snapshots.size, world.app.schemaQueries.listTypes(world.caller).size)
        }

    /**
     * Gleiche Klartexte tragen dieselbe Form, verschiedene eine andere. Zum rückführbaren Wert gibt es einen Eintrag
     * mit der Zahl der Versionen; die Wiederholung zählt nicht, ein anderer Klartext unter derselben `commandId` ist
     * ein Konflikt, beides auch nach einem Schlüsselwechsel.
     *
     * @spec PSEUDO-E2E-001
     * @spec PSEUDO-E2E-002
     * @spec SPEC-443 Nr. 4
     */
    @Test
    fun `gleiche Klartexte tragen dieselbe Form und die Wiederholung bildet nichts`() = world("equal") { world ->
        val creation = world.creation("nick" to "ada", "pin" to "1234")
        val first = world.app.commands.create(world.caller, creation)
        val second = world.create("nick" to "ada", "pin" to "1234")
        val third = world.create("nick" to "bob", "pin" to "5678")
        for (attribute in listOf("nick", "pin")) {
            assertEquals(world.form(first.objectId, attribute), world.form(second, attribute))
            assertNotEquals(world.form(first.objectId, attribute), world.form(third, attribute))
        }
        assertEquals(listOf(2L, 1L), listOf(second, third).map { world.entry(it, "pin")?.refCount })
        world.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
        world.rotate(KeyPurpose.VAULT, "vault-1", "vault-2")
        val before = world.rows()
        assertEquals(first, world.app.commands.create(world.caller, creation))
        for (attribute in listOf("nick", "pin")) {
            val other = creation.copy(properties = creation.properties + (attribute to TypedValue.Text("anders")))
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, world.code { world.app.commands.create(world.caller, other) })
        }
        assertEquals(before, world.rows())
    }

    /**
     * Nach dem Wechsel beider Schlüssel trägt ein neuer stabiler Wert die Form des neuen, das vorhandene Objekt behält
     * seine, und die Eindeutigkeit gilt über beide. Der Eintrag eines erneut gesetzten Tokens wird unter dem neuen
     * Siegelschlüssel geführt und behält den Suchschlüssel des früheren.
     *
     * @spec PSEUDO-E2E-009 stabil
     * @spec SPEC-235 Nr. 7 a) und c)
     * @spec SPEC-236 Nr. 7 c)
     * @spec SPEC-253 Nr. 6
     */
    @Test
    fun `nach einem Schlüsselwechsel gelten Gleichheit Eindeutigkeit und Token weiter`() = world("rotate") { world ->
        val random = Random(242)
        world.keys.tokenBytes = { random.nextBytes(it) }
        val scan = ReidentificationScanner(world)
        val previous = mutableSetOf<String>()
        val output = recordOutputs {
            val shared = mapOf("nick" to "Namensprobe-Wechsel", "pin" to "Pinprobe-Wechsel")
            val unique = mapOf("mail" to "Mailprobe-Wechsel@example.invalid", "phone" to "Telefonprobe-Wechsel")
            val first = scan.create(shared + unique)
            val held = world.form(first, "nick")
            assertTrue(held.startsWith("D1.mac-1."))
            previous += scan.rotationForms()
            world.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            world.rotate(KeyPurpose.VAULT, "vault-1", "vault-2")
            val second = scan.create(shared)
            assertTrue(world.form(second, "nick").startsWith("D1.mac-2."))
            assertEquals(held, world.form(first, "nick"))
            assertEquals(setOf(first, second), world.selectByText("nick", shared.getValue("nick")))
            assertEquals(setOf(first, second), world.byForms("nick", listOf(EqualityForm("mac-1", held))).toSet())
            val entry = checkNotNull(world.entry(second, "pin"))
            assertEquals(world.form(first, "pin"), world.form(second, "pin"))
            assertEquals("vault-2" to 2L, entry.sealKeyId to entry.refCount)
            assertEquals(setOf("mac-1", "mac-2"), entry.lookups.map { it.keyId }.toSet())
            for ((attribute, value) in unique) {
                val before = world.rows()
                val failure = assertThrows<BlfException> { world.create(attribute to value) }
                scan.error(failure)
                assertEquals(ErrorCode.UNIQUENESS_VIOLATED to "properties.$attribute", failure.code to failure.message)
                val conflict = assertThrows<BlfException> { world.update(second, attribute to value) }
                scan.error(conflict)
                assertEquals(ErrorCode.UNIQUENESS_VIOLATED, conflict.code)
                assertEquals(before, world.rows())
            }
            assertEquals(2, world.update(first, *unique.toList().toTypedArray()))
        }
        scan.checkRotation(output, previous)
    }

    /**
     * Jede gespeicherte Version mit Token hält einen Verweis, auch wenn sie es fortführt und daneben einen anderen
     * geschützten Wert setzt. Das Löschen gibt die Verweise aller Versionen frei: Der mit einem anderen Objekt geteilte
     * Eintrag bleibt mit dessen Zahl, der allein getragene und die Formen des Objekts entfallen.
     *
     * @spec SPEC-236 Nr. 2 · Zahl der Versionen
     * @spec SPEC-240 Nr. 1
     */
    @Test
    fun `die Zahl der Verweise folgt den Versionen und das Löschen gibt sie frei`() = world("protected-refs") { world ->
        val other = world.create("pin" to "geteilt")
        val id = world.create("pin" to "geteilt", "mail" to "ada@example.org")
        val mail = listOf(EqualityForm("mac-1", world.form(id, "mail")))
        val shared = world.form(id, "pin")
        fun count(form: String) = world.entry("pin", form)?.refCount
        for ((index, change) in listOf("name" to "neu", "pin" to "geteilt", "nick" to "neu").withIndex()) {
            world.update(id, change)
            assertEquals(index + 3L, count(shared))
        }
        world.update(id, "pin" to "allein")
        val alone = world.form(id, "pin")
        world.update(id, "pin" to null)
        assertEquals(5L to 1L, count(shared) to count(alone))
        assertEquals(listOf(id), world.byForms("mail", mail))
        world.app.commands.delete(world.caller, ObjectDeletion("weg", TYPE, id, 6))
        assertEquals(1L to null, count(shared) to count(alone))
        assertEquals(emptyList<UUID>(), world.byForms("mail", mail))
        assertEquals(shared, world.form(other, "pin"))
        world.create("mail" to "ada@example.org")
    }

    /**
     * Scheitert nach irgendeinem Schreiben die nächste Anweisung oder der Commit an der Verbindung, bleiben
     * Objekt, Historie, Formen, Tresor, Siegelzeile, Audit, Outbox und Befehl unverändert; danach gelingt derselbe
     * Befehl.
     *
     * @spec SPEC-235 Nr. 4 · gemeinsamer Commit
     * @spec SPEC-236 Nr. 8 j) · Satz 11
     */
    @Test
    fun `ein Abbruch nach jedem Schreiben hinterlässt nichts und derselbe Befehl gelingt danach`() =
        world("protected-abort") { world ->
            val creation = world.creation("mail" to "ada@example.org", "pin" to "1234")
            val created = lazy { world.app.commands.create(world.caller, creation).objectId }
            abortEverywhere(world, "Anlage") { world.app.commands.create(world.caller, creation) }
            val replace = world.change(created.value, "mail" to "neu@example.org", "pin" to "5678")
            abortEverywhere(world, "Ersetzen") { world.app.commands.update(world.caller, replace) }
            val remove = world.change(created.value, "mail" to null, "pin" to null)
            abortEverywhere(world, "Entfernen") { world.app.commands.update(world.caller, remove) }
            assertEquals(3L, world.current(created.value).version)
        }

    /**
     * Lässt [call] nach dem ersten, dann nach dem zweiten Schreiben scheitern und so fort, bis er gelingt. Scheitert
     * [call] ohne diesen Abbruch, endet der Fall rot.
     */
    private fun abortEverywhere(world: ProtectedValuesFixture, what: String, call: () -> Any?) {
        var allowed = 1
        while (true) {
            val before = world.rows()
            var written = 0
            var failed = false
            val failure = runCatching {
                world.observed({ kind, sql ->
                    if (written == allowed && !failed && kind != "rollback") {
                        failed = true
                        throw SQLException("Abbruch", "08000")
                    }
                    if (kind == "prepare" && WRITE.containsMatchIn(sql)) written++
                }, call)
            }.exceptionOrNull()
            if (failure == null) break
            assertTrue(failed) { "$what nach $allowed Schreiben scheitert ohne den Abbruch: $failure" }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (failure as BlfException).code,
                "$what nach $allowed Schreiben")
            assertEquals(before, world.rows(), "$what nach $allowed Schreiben")
            allowed++
        }
        assertTrue(allowed > 6, "$what: $allowed")
    }

    /**
     * Scheitert ein Aufruf des Tresors oder ein Zugriff auf die Siegelzeile einmal mit einem Fehler der Datenbank,
     * folgt die Mutation den Regeln der Datenhaltung: Nach einem Deadlock läuft sie neu und gelingt, jeder andere SQLSTATE
     * endet mit `PERSISTENCE_UNAVAILABLE` ohne Wiederholung und Wirkung, danach gelingt derselbe Befehl. Grenze: Den
     * Fehler wirft die Verbindung anstelle der Anweisung.
     *
     * @spec LH-FA-33 Negative „Zusatzwissen nicht verfügbar“, Teil Ablage
     * @spec SPEC-236 Nr. 8
     * @spec SPEC-441 Nr. 2 d) und e)
     * @spec PSEUDO-E2E-011
     */
    @Test
    fun `ein Datenbankfehler im Tresor und an der Siegelzeile folgt den Regeln der Datenhaltung`() {
        fun shared(world: ProtectedValuesFixture): () -> Any? {
            world.create("pin" to "1234")
            val creation = world.creation("pin" to "1234")
            return { world.app.commands.create(world.caller, creation) }
        }
        fun first(world: ProtectedValuesFixture): () -> Any? {
            val creation = world.creation("pin" to "1234")
            return { world.app.commands.create(world.caller, creation) }
        }
        fun resealed(world: ProtectedValuesFixture) =
            shared(world).also { world.rotate(KeyPurpose.VAULT, "vault-1", "vault-2") }
        fun carried(world: ProtectedValuesFixture): () -> Any? {
            val change = world.change(world.create("pin" to "1234"), "name" to "neu")
            return { world.app.commands.update(world.caller, change) }
        }
        fun deleted(world: ProtectedValuesFixture): () -> Any? {
            val deletion = ObjectDeletion("weg", TYPE, world.create("pin" to "1234"), 1)
            return { world.app.commands.delete(world.caller, deletion) }
        }
        val calls = listOf("find_entry" to ::shared, "get_entry_for_update" to ::shared, "insert_entry" to ::first,
            "add_ref" to ::shared, "add_ref" to ::carried, "reseal_entry" to ::resealed, "release_ref" to ::deleted,
            "FROM blf_pseudonym_seal_state" to ::shared, "INTO blf_pseudonym_seal_state" to ::first)
        for ((index, case) in calls.withIndex()) for (state in listOf("40P01", "42883")) {
            val (statement, prepare) = case
            world("protected-sql-$index-${state.lowercase()}") { world ->
                val what = "$statement ${prepare.name} $state"
                val mutation = prepare(world)
                val rows = world.rows()
                var failures = 0
                var rollbacks = 0
                val code = world.observed({ kind, sql ->
                    if (kind == "rollback") rollbacks++
                    if (kind == "prepare" && statement in sql && failures++ == 0) throw SQLException("Probe", state)
                }) { runCatching(mutation) }.exceptionOrNull()?.let { (it as BlfException).code }
                assertEquals(1, rollbacks, what)
                if (state == "40P01") {
                    assertNull(code, what)
                } else {
                    assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code, what)
                    assertEquals(rows, world.rows(), what)
                    mutation()
                }
                assertNotEquals(rows, world.rows(), what)
            }
        }
    }

    /**
     * Zwei gleichzeitige Mutationen mit demselben neuen Klartext: Die zweite trifft beim Anlegen auf den Eintrag der
     * ersten, läuft einmal neu und verwendet ihn. Auch die erste Siegelzeile eines Mandanten legt nur eine an. Stößt
     * eine Mutation nacheinander auf beide Konflikte, endet sie mit `PSEUDONYMIZATION_UNAVAILABLE`.
     *
     * @spec SPEC-237 Nr. 4 · eine Wiederholung
     * @spec SPEC-236 Nr. 7 b)
     */
    @Test
    fun `gleichzeitige Mutationen teilen Siegelzeile und Eintrag und der zweite Konflikt endet`() {
        world("protected-race") { world ->
            for (round in 1..2) {
                val (first, waiting) = world.heldAtCommit({ world.create("pin" to "gleich-$round") }) {
                    world.concurrently { world.create("pin" to "gleich-$round") }.also { world.awaitBlocked() }
                }
                val second = waiting.get(30, TimeUnit.SECONDS)
                assertEquals(world.form(first, "pin"), world.form(second, "pin"))
                assertEquals(2L, world.entry(second, "pin")?.refCount)
            }
        }
        world("protected-race-twice") { world ->
            val third = CompletableFuture<UUID>()
            val (_, waiting) = world.heldAtCommit({ world.create("pin" to "eins") }) {
                world.concurrently {
                    var rollbacks = 0
                    world.observed({ kind, _ ->
                        if (kind == "rollback" && ++rollbacks == 1) compete(world, third)
                    }) { world.code { world.create("pin" to "zwei") } }
                }.also { world.awaitBlocked() }
            }
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, waiting.get(30, TimeUnit.SECONDS))
            assertEquals(1L, world.entry(third.get(30, TimeUnit.SECONDS), "pin")?.refCount)
        }
    }

    /** Hält eine dritte Mutation mit demselben Klartext vor dem Commit, bis die nächste Transaktion auf sie wartet. */
    private fun compete(world: ProtectedValuesFixture, result: CompletableFuture<UUID>) {
        val holding = CountDownLatch(1)
        world.concurrently {
            runCatching {
                world.heldAtCommit({ world.create("pin" to "zwei") }) {
                    holding.countDown()
                    world.awaitBlocked()
                }.first
            }.fold(result::complete, result::completeExceptionally)
        }
        check(holding.await(30, TimeUnit.SECONDS)) { "Dritte Mutation hält nicht" }
    }

    /**
     * Gibt eine andere Transaktion den Eintrag während der Wiederverwendung frei, wartet die Mutation, läuft neu und
     * legt einen neuen an. Siegelt die andere ihn neu und zählt, wirkt die Mutation auf deren Stand: Beide Verweise
     * zählen, Siegelung und Suchschlüssel bleiben vollständig.
     *
     * @spec SPEC-236 Nr. 8 j) · Satz 5 bis 7
     */
    @Test
    fun `die Wiederverwendung wartet auf Freigabe und Neusiegelung desselben Eintrags`() {
        world("protected-reuse-release") { world ->
            val only = world.create("pin" to "1234")
            val released = world.form(only, "pin")
            val deletion = ObjectDeletion("weg", TYPE, only, 1)
            val (_, waiting) = world.heldAtCommit({ world.app.commands.delete(world.caller, deletion) }) {
                world.concurrently { world.create("pin" to "1234") }.also { world.awaitBlocked() }
            }
            val id = waiting.get(30, TimeUnit.SECONDS)
            assertNotEquals(released, world.form(id, "pin"))
            assertNull(world.entry("pin", released))
            assertEquals(1L, world.entry(id, "pin")?.refCount)
        }
        world("protected-reuse-reseal") { world ->
            val first = world.create("pin" to "1234")
            world.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
            world.rotate(KeyPurpose.VAULT, "vault-1", "vault-2")
            val (second, waiting) = world.heldAtCommit({ world.create("pin" to "1234") }) {
                world.concurrently { world.create("pin" to "1234") }.also { world.awaitBlocked() }
            }
            val third = waiting.get(30, TimeUnit.SECONDS)
            assertEquals(1, listOf(first, second, third).map { world.form(it, "pin") }.distinct().size)
            val entry = checkNotNull(world.entry(third, "pin"))
            assertEquals("vault-2" to 3L, entry.sealKeyId to entry.refCount)
            assertEquals(listOf("mac-1", "mac-2"), entry.lookups.map { it.keyId }.sorted())
        }
    }

    /**
     * Eine Instanz ohne den neuen Schlüssel, den das Framework als aktiv erfasst hat, legt kein Objekt mit stabilem
     * oder rückführbarem Wert an und hinterlässt nichts. Die andere Instanz bildet zum selben Klartext danach dasselbe
     * Pseudonym wie zuvor. Grenze: Der Migrationsauftrag des Kriteriums ist nicht Gegenstand des Falls.
     *
     * @spec LH-FA-33 Negative „neuer Schlüssel fehlt einer Instanz“, Teil Anlage
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `eine Instanz ohne den erfassten neuen Schlüssel legt nichts an`() = world("protected-behind") { world ->
        val behind = MemoryPseudonymKeys(null, confirmationRequired = false).apply {
            introduce(world.tenant, "mac-1", KeyPurpose.MAC, 256, NOW.minusSeconds(100))
            introduce(world.tenant, "vault-1", KeyPurpose.VAULT, 256, NOW.minusSeconds(100))
        }
        world.create("pin" to "vorher")
        world.rotate(KeyPurpose.MAC, "mac-1", "mac-2")
        world.rotate(KeyPurpose.VAULT, "vault-1", "vault-2")
        val before = world.create("nick" to "ada", "pin" to "1234")
        val rows = world.rows()
        world.replica(behind).use { instance ->
            for (value in listOf("nick" to "ada", "nick" to "neu", "pin" to "1234", "pin" to "neu")) {
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                    world.code("$value") { world.create(value, on = instance) })
                assertEquals(rows, world.rows(), "$value")
            }
        }
        val after = world.create("nick" to "ada", "pin" to "1234")
        for (attribute in listOf("nick", "pin")) {
            assertEquals(world.form(before, attribute), world.form(after, attribute))
        }
    }

    /**
     * Fällt ein Aufruf der Schlüsselverwaltung aus, scheitern Anlage und Änderung ohne Objekt, Eintrag, Siegelzeile,
     * Ereignis und Audit; danach gelingt derselbe Befehl. Ein fehlender aktiver Schlüssel und die Siegelungsgrenze sind
     * am Port Fehler von `activeKeyId` und `seal`. Weder Speicher noch Log, Ausgabe und Fehlermeldung tragen den
     * Klartext, der Tresor hält Chiffrat, Audit, Ereignis und Log tragen auch keine Form. Grenze: Den Ausfall des
     * Tresors prüft der Fall zu Datenbankfehlern, die Relation unter einer Validierung keiner.
     *
     * @spec LH-FA-33 Negative „Zusatzwissen nicht verfügbar“, Teil Schlüssel
     * @spec PSEUDO-E2E-011
     * @spec SPEC-235 Nr. 5
     * @spec SEC-23 (a)
     */
    @Test
    fun `ein Ausfall der Schlüsselverwaltung hinterlässt nichts und kein Klartext wird sichtbar`() =
        world("protected-outage") { world ->
            val messages = mutableListOf<String>()
            val sealed = mutableListOf<ByteArray>()
            val output = recordOutputs {
                val base = world.create()
                for (operation in listOf("keys", "activeKeyId-MAC", "activeKeyId-VAULT", "mac", "seal")) {
                    val creation = world.creation("mail" to "$CANARY-$operation@example.org",
                        "pin" to "$CANARY-$operation")
                    val change = world.change(base, "nick" to "$CANARY-$operation", "phone" to "$CANARY-$operation")
                    val rows = world.rows()
                    world.keys.failing = operation
                    for (call in listOf({ world.app.commands.create(world.caller, creation) },
                        { world.app.commands.update(world.caller, change) })) {
                        val failure = assertThrows<BlfException>(operation) { call() }
                        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code, operation)
                        messages += failure.stackTraceToString()
                        assertEquals(rows, world.rows(), operation)
                    }
                    world.keys.failing = null
                    val created = world.app.commands.create(world.caller, creation).objectId
                    sealed += checkNotNull(world.entry(created, "pin")).sealed
                    world.app.commands.update(world.caller, change)
                }
                messages += assertThrows<BlfException> { world.create("phone" to "$CANARY-seal") }.stackTraceToString()
            }
            val rows = world.rows()
            assertTrue(rows.getValue("blf_vault.blf_vault_entry").size == 10, "Einträge")
            val visible = messages + output
            assertFalse((visible + rows.values.flatten()).any { CANARY in it })
            assertFalse(sealed.any { CANARY in String(it, Charsets.ISO_8859_1) })
            val withoutState = rows.filterKeys { it.substringAfter('.').startsWith("blf_") && "vault" !in it }
                .values.flatten()
            assertTrue(withoutState.isNotEmpty())
            for (text in visible + withoutState) assertFalse(FORM.containsMatchIn(text), text)
        }

    private companion object {
        const val CANARY = "Klartextprobe"
        val FORM = Regex("D1\\.mac-|T1\\.[A-Za-z0-9_-]{43}")
    }
}

/**
 * Alles, was [work] in Log, Ausgabe und Fehlerausgabe schreibt; vom JDBC-Treiber ohne sein Protokoll der
 * Anweisungen.
 */
internal fun recordOutputs(work: () -> Unit): List<String> {
    val bytes = ByteArrayOutputStream()
    val records = mutableListOf<String>()
    val handler = object : Handler() {
        override fun publish(record: LogRecord) = synchronized(records) {
            records += listOfNotNull(record.message, record.parameters?.contentToString(),
                record.thrown?.stackTraceToString()).joinToString("\n")
        }.let { }

        override fun flush() = Unit

        override fun close() = Unit
    }
    val root = Logger.getLogger("")
    val level = root.level
    val driver = Logger.getLogger("org.postgresql")
    val driverLevel = driver.level
    val (out, err) = System.out to System.err
    val stream = PrintStream(bytes, true, Charsets.UTF_8)
    root.addHandler(handler)
    root.level = Level.ALL
    driver.level = Level.CONFIG
    System.setOut(stream)
    System.setErr(stream)
    try {
        Logger.getLogger("probe").fine("Aufzeichnung")
        work()
    } finally {
        System.setOut(out)
        System.setErr(err)
        root.level = level
        driver.level = driverLevel
        root.removeHandler(handler)
    }
    assertTrue(records.any { "Aufzeichnung" in it })
    return records + bytes.toString(Charsets.UTF_8)
}
