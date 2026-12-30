package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.process.StepOutcome
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.ORDER
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.PROBE
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.TYPE
import io.github.pt9912.openiam.referenzanwendung.PseudonymVergleichSpeicher.Companion.K
import io.github.pt9912.openiam.referenzanwendung.PseudonymVergleichSpeicher.Companion.L
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Der geänderte Wert von O ist unter beiden Schlüsseln gespeichert, der Vergleichspartner M allein unter mac-1. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymProzessvergleichDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("prozess_vergleich", ProzessPseudonymFixture.schema(), work)
        ProzessPseudonymFixture.install(url)
    }

    private fun probe(name: String, relation: Boolean = false, work: Probe.() -> Unit) {
        ProzessPseudonymFixture(url, name, ReferenzStartarchiv.archive, paket(relation)).use { world ->
            Probe(world, relation).work()
            world.scan()
        }
    }

    private class Probe(val world: ProzessPseudonymFixture, val relation: Boolean) {
        val holder = world.identity()
        val peer: UUID
        val id: UUID
        val event: ObjectInstance
        val db = world.db

        init {
            world.own()
            if (!relation) {
                world.grant(holder)
                world.drain()
                assertEquals("ACTIVE", world.assignment(holder))
                assertEquals(listOf("CREATE"), world.transitions())
            }
            peer = create("vergleichspartner", K)
            world.rotate()
            id = create("start", L, peer)
            set("ausloeser", K)
            event = world.stored(PROBE, id)
            assertEquals(2L, event.version)
            assertTrue(form(peer).startsWith("D1.mac-1."))
            assertTrue(form(id).startsWith("D1.mac-2."))
            assertEquals(listOf("mac-1", "mac-2"), db.keys(db.tables(PROBE, FIELD).first(), id))
            db.remember(form(peer), form(id))
        }

        private fun create(name: String, value: String, target: UUID? = null): UUID {
            val fields = mutableMapOf(FIELD to TypedValue.Text(value), "inhaber" to TypedValue.Text(holder.toString()))
            val links = mutableListOf<RelationAddition>()
            if (target != null) {
                fields["ziel"] = TypedValue.Text(target.toString())
                links += RelationAddition("partner", target)
                if (relation) links += RelationAddition("zugang", target)
            }
            return world.app.commands.create(world.caller, ObjectCreation(name, PROBE, fields, relations = links)).objectId
        }

        fun form(item: UUID) = (world.stored(PROBE, item).properties.getValue(FIELD) as PseudonymizedValue).form

        private fun set(name: String, value: String, byHolder: Boolean = false) {
            val user = if (byHolder) world.caller.copy(principalId = "inhaber") else world.caller
            world.app.commands.update(user, ObjectUpdate(name, PROBE, id, world.stored(PROBE, id).version,
                mapOf(FIELD to TypedValue.Text(value))))
        }

        fun later(byHolder: Boolean) = set("spaeter", L, byHolder)

        fun revoked() {
            world.drain()
            val statuses = world.statuses(id)
            assertTrue(statuses.isNotEmpty() && statuses.all { it == "COMPLETED" }, statuses.toString())
            assertEquals("ENDED", world.assignment(holder))
            assertEquals(listOf("CREATE", "END"), world.transitions())
        }

        fun relationRows() = db.query("SELECT target_id FROM rel_zugang WHERE tenant_id = ? AND source_id = '$id'")

        fun remove() {
            val tables = db.tables(PROBE, FIELD)
            db.rememberForms(tables)
            assertTrue(db.keys(tables.last(), id).size > db.keys(tables.first(), id).size)
            world.app.commands.delete(world.caller, ObjectDeletion("loeschen", PROBE, id, event.version))
            for (table in tables + listOf("obj_$PROBE", "obj_${PROBE}_history")) {
                assertTrue(db.query("SELECT id FROM $table WHERE tenant_id = ? AND id = '$id'").isEmpty(), table)
            }
        }
    }

    /**
     * @spec PSEUDO-E2E-023 (a), (b) und Gegenprobe mit Änderung durch den Auslöser
     * @spec SPEC-401 Nr. 1 b), Nr. 4 c)
     * @spec SPEC-238 Nr. 1 d)
     */
    @Test
    fun `die Änderung durch den Inhaber lässt den Entzug aus der Ereignisversion bestehen`() {
        probe("rolle-sofort") { revoked() }
        probe("rolle-spaeter") {
            later(true)
            revoked()
            assertTrue("ADDED_IDENTITY O" in world.selections())
        }
        probe("rolle-gegenprobe") {
            later(false)
            world.drain()
            assertTrue("FOREIGN_CHANGE N" in world.selections())
            assertEquals("ACTIVE", world.assignment(holder))
            assertEquals(listOf("CREATE"), world.transitions())
        }
    }

    /**
     * Der Regelschritt liefert den Code am Auswertungsport. Der Worker bucht einen gescheiterten Versuch.
     *
     * @spec PSEUDO-E2E-023 (c)
     * @spec SPEC-238 Nr. 1 e)
     */
    @Test
    fun `der Ereignisversion fehlt vor und nach der Bereinigung ein gemeinsamer Schlüssel`() {
        for (purged in listOf(false, true)) probe("rolle-entfernt-$purged") {
            later(true)
            world.keys.destroyed = world.time
            if (purged) db.purge(world.app, PROBE, FIELD)
            val pending = world.app.processes.claim(world.tenant)
            val first = pending.single { it.triggerObjectVersion == event.version }
            val failure = assertThrows<BlfException> { world.compare(first, event) }
            db.errorResponse(failure)
            assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
            assertEquals(StepOutcome.RETRY, world.app.processes.step(first))
            assertEquals(listOf("RUNNING 1"), db.query("SELECT status || ' ' || step_attempts FROM blf_process_instance " +
                "WHERE tenant_id = ? AND instance_id = '${first.instanceId}'"))
            assertEquals("ACTIVE", world.assignment(holder))
            assertEquals(listOf("CREATE"), world.transitions())
        }
    }

    /**
     * @spec PSEUDO-E2E-023 (d)
     * @spec SPEC-124
     * @spec SPEC-166
     * @spec SPEC-684
     */
    @Test
    fun `der Ausfall der Schlüsselliste verschiebt den Rollenentzug`() = outage(false)

    /**
     * @spec PSEUDO-E2E-023 (e)
     * @spec SPEC-124
     * @spec SPEC-166
     * @spec SPEC-684
     */
    @Test
    fun `der Ausfall der Schlüsselliste verschiebt das Löschen der Relation`() = outage(true)

    private fun outage(remove: Boolean) = probe("entzug-ausfall-$remove", remove) {
        world.keys.unavailable = true
        world.deferred(id) {
            if (remove) assertEquals(listOf(peer.toString()), relationRows())
            else assertEquals("ACTIVE", world.assignment(holder))
        }
        world.keys.unavailable = false
        if (remove) {
            world.drain()
            assertEquals("COMPLETED" to 0L, world.instance(id))
            assertTrue(relationRows().isEmpty())
            assertEquals(listOf("EXECUTED"), db.query("SELECT outcome FROM blf_audit WHERE tenant_id = ? " +
                "AND action = 'RELATION_DELETE'"))
        } else revoked()
        assertEquals(0L, world.deferrals(id))
    }

    /**
     * @spec PSEUDO-E2E-023 (f) einschließlich Löschen des Objekts
     * @spec SPEC-128
     * @spec SPEC-124
     */
    @Test
    fun `die beschädigte Form wird ohne Wert gemeldet und der Entzug nachgeholt`() = probe("rolle-form") {
        val original = form(peer)
        val damaged = original.dropLast(1) + "!"
        db.remember(damaged)
        world.replaceForm(peer, damaged)
        world.deferred(id) {
            assertEquals("ACTIVE", world.assignment(holder))
            val logs = world.signals.logs.filter { it.fields["object_id"] == peer.toString() &&
                it.fields["attribute_id"] == FIELD && it.fields["code"] == "PSEUDONYMIZATION_UNAVAILABLE" }
            assertEquals(world.deferrals(id), logs.size.toLong())
            assertFalse(logs.any { damaged in it.toString() })
        }
        world.replaceForm(peer, original)
        revoked()
        remove()
    }

    private companion object {
        const val FIELD = "merkmal"
        val self = attr(FIELD)
        val partner = attr(FIELD, "partner")
        val role = """{"op":"literal","type":"UUID","value":"${Basiskomposition.ROLLE_BERICHTE}"}"""

        fun attr(name: String, link: String? = null): String {
            val path = if (link == null) "" else ""","path":["$link"]"""
            return """{"op":"attr","source":"resource","name":"$name"$path}"""
        }

        fun paket(relation: Boolean): String {
            val compare = """{"ruleId":"gleich","typeId":"$PROBE","when":{"op":"eq","args":[$self,$partner]},
                "effect":{"kind":"DECIDE","decision":"JA","explanation":"Gleich"}}"""
            val check = """{"ruleId":"gleich","typeId":"$PROBE","when":{"op":"and","args":[
                {"op":"isNull","args":[${attr("\$id", "zugang")}]},{"op":"coalesce","args":[
                {"op":"ne","args":[$self,$partner]},{"op":"literal","type":"BOOLEAN","value":false}]}]},
                "effect":{"kind":"REJECT","code":"Verschieden"}}"""
            val steps = """{"stepId":"lesen","type":"EVALUATE_RULE","ruleId":"gleich"},
                {"stepId":"wahl","type":"BRANCH","on":"lesen","then":"entziehen","otherwise":"behalten"},
                {"stepId":"entziehen","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT","next":"END",
                 "fields":{"identityId":${attr("inhaber")},"roleId":$role}},
                {"stepId":"behalten","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                 "typeId":{"op":"literal","type":"TEXT","value":"$TYPE"},"objectId":${attr("inhaber")},
                 "properties":{"x_note":{"op":"literal","type":"TEXT","value":"bleibt"}}}}"""
            val delete = """{"stepId":"trennen","type":"APPLY_COMMAND","commandType":"DELETE_RELATION","fields":{
                "relationTypeId":{"op":"literal","type":"TEXT","value":"zugang"},
                "sourceId":${attr("\$id")},"targetId":${attr("ziel")}}}"""
            val grant = """{"id":"geben","trigger":{"eventType":"ObjectChanged.v2","typeId":"$ORDER","change":"CREATED"},
                "steps":[{"stepId":"geben","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                "identityId":${attr("x_target")},"roleId":$role}}]}"""
            return """{"formatVersion":"1","packageId":"vergleich","version":"1","schemaRefs":["$PROBE","$TYPE","$ORDER"],
                "rules":[${if (relation) check else compare}],"processes":[$grant,
                {"id":"entzug","trigger":{"eventType":"ObjectChanged.v2","typeId":"$PROBE","change":"UPDATED"},
                "steps":[${if (relation) delete else steps}]}]}"""
        }
    }
}
