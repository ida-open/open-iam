package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.referenzanwendung.ReadRights.ONE
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_ANY
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_ITEM
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_MARK
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_ONE
import io.github.pt9912.openiam.referenzanwendung.ReadRights.READ_TARGET
import io.github.pt9912.openiam.referenzanwendung.ReadRights.SETUP
import io.github.pt9912.openiam.referenzanwendung.ReadRights.WRITE
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.BACK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.MARK
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.TARGET
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.command
import io.github.pt9912.openiam.referenzanwendung.ReadRightsFixture.Companion.text
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Rejection
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * `SEC-131` an der Basiskomposition, je mit der eigenen Umsetzung des Policy-Ports und mit dem Mandantenmodell
 * ([ReadRights]). A ist [MARK]. Jede Abweisung vergleicht alle Tabellen außerhalb des Audits: Sie enthält keine
 * Änderung, kein Ereignis und keinen Auftrag.
 *
 * Grenze: Die Fragen an die Policy zeichnet allein die eigene Umsetzung auf; mit dem Modell prüfen die Fälle
 * Antwort und Bestand.
 */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ReadBeforeChangePostgresTest {
    private val worlds = mutableListOf<ReadRightsFixture>()

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        for (own in listOf(true, false)) {
            val target = work.resolve("$own").also { it.toFile().mkdir() }
            worlds += ReadRightsFixture("read_before_change_$own", target, own, VollerAufbau())
        }
        worlds.single { !it.own }.activate(ReadRights.model("1", "HIDE"))
    }

    @AfterAll
    fun close() = worlds.forEach { it.close() }

    /**
     * @spec SEC-131 (a) Ändern, Löschen und Relationen ohne Leserecht am Typ
     * @spec SPEC-383 Nr. 4 a) und b) object.read zuerst, auch für eine nicht vorhandene Kennung
     * @spec LH-FA-06 o) Ändern ohne Leserecht
     */
    @Test
    fun `ohne Leserecht am Typ gleichen sich alle Abweisungen`() = each {
        val o = item()
        val referenced = item().also { back(it) }
        val relation = link(o, target())
        val calls = changes(P, o) + changes(P, o, version = STALE) + changes(P, referenced) +
            changes(P, UUID.randomUUID()) + relations(P, o, relation) +
            relations(P, UUID.randomUUID(), UUID.randomUUID())
        assertEquals(1, calls.map { denied(listOf(READ), it) }.toSet().size)
    }

    /** @spec SEC-131 (b) Leserecht allein an einem anderen Objekt */
    @Test
    fun `das Leserecht an einem Objekt öffnet weder ein anderes noch eine fehlende Kennung`() = each {
        val o = item("code" to ONE)
        val calls = changes(R, item()) + changes(R, UUID.randomUUID())
        assertEquals(1, calls.map { denied(listOf(READ), it) }.toSet().size)
        app.commands.update(caller(R), update(o, "title" to text("von R")))
    }

    /**
     * Derselbe Principal wiederholt seinen Aufruf mit weniger Rechten.
     * @spec SEC-131 (c) Wiederholung nach dem Verlust von object.read, auch mit einer Aufzeichnung ohne diese Frage
     * @spec SPEC-443 Nr. 4 Inhaltsvergleich vor dem Leserecht
     */
    @Test
    fun `die Wiederholung verlangt das Leserecht erneut`() = each {
        val o = item()
        val command = update(o, "title" to text("von Q"))
        val first = app.commands.update(caller(Q), command)
        assertEquals(first, app.commands.update(caller(Q), command))
        val expected = denied(listOf(READ)) { app.commands.update(caller(P), command) }
        forget(command.commandId, "object.read")
        assertEquals(expected, denied(listOf(READ)) { app.commands.update(caller(P), command) })
        val other = command.copy(properties = mapOf("title" to text("anders")))
        assertEquals(Rejection(ErrorCode.COMMAND_ID_CONFLICT), rejected { app.commands.update(caller(P), other) })
    }

    /** @spec SEC-131 (d) mit Leserecht die Codes zu Version, Referenz und fehlender Kennung */
    @Test
    fun `mit Leserecht nennt jede Abweisung ihren Grund`() = each {
        val o = item()
        val relation = link(o, target())
        for (call in changes(Q, o, version = STALE)) assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, rejected(call).code)
        for (call in changes(Q, UUID.randomUUID()) + relations(Q, UUID.randomUUID(), UUID.randomUUID())) {
            assertEquals(ErrorCode.OBJECT_NOT_FOUND, rejected(call).code)
        }
        val referenced = item().also { back(it) }
        assertEquals(ErrorCode.OBJECT_REFERENCED, rejected(changes(Q, referenced).last()).code)
        changes(Q, referenced).first()()
        relations(Q, o, relation).forEach { it() }
        val free = item()
        changes(Q, free).first()()
        app.commands.delete(caller(Q), ObjectDeletion(command(), ITEM, free, stored(ITEM, free).version))
        val created = app.commands.create(caller(P), ObjectCreation(command(), ITEM, mapOf("title" to text("von P"))))
        assertEquals(text("von P"), stored(ITEM, created.objectId).properties["title"])
    }

    /**
     * Die Änderung an der Quelle löst den Prozess aus; der Auslösende darf das geänderte Ziel nicht lesen.
     * @spec SEC-131 (d) ein Prozess ändert ein Objekt, das der Auslösende nicht lesen darf
     * @spec SPEC-383 Nr. 4 Befehle eines Prozesses ohne Leserecht des Auslösenden
     */
    @Test
    fun `ein Prozess ändert ein für den Auslösenden verborgenes Objekt`() = each {
        activate(PROCESS)
        val hidden = target()
        denied(listOf(READ)) { app.queries.get(caller(S), TARGET, hidden) }
        app.commands.update(caller(S), update(item(), "ref" to text(hidden.toString())))
        val asked = policy.during {
            repeat(DRAIN_LIMIT) { app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)) }
        }
        assertEquals(text(PROCESSED), stored(TARGET, hidden).properties["title"])
        assertEquals(emptyList<String>(), asked.map { it.action }.filter { it.endsWith(".read") })
    }

    /**
     * @spec SEC-131 (e) Relation mit nicht lesbarem Ziel und nicht vorhandene Relation
     * @spec SPEC-383 Nr. 4 b) beide Typen einer nicht vorhandenen Relation
     */
    @Test
    fun `ohne Leserecht am Ziel gleicht eine bestehende Relation einer fehlenden`() = each {
        val o = item()
        val relation = link(o, target())
        val missing = UUID.randomUUID()
        for ((known, unknown) in removals(S, o, LINK, relation).zip(removals(S, o, LINK, missing))) {
            assertEquals(denied(null, known), denied(null, unknown))
        }
        val replaced = update(o).copy(removeRelations = listOf(RelationToRemove(LINK, relation, 1)),
            addRelations = listOf(RelationAddition(LINK, UUID.randomUUID())))
        denied(listOf(READ, READ)) { app.commands.update(caller(S), replaced) }
        for (call in removals(Q, o, LINK, missing)) assertEquals(ErrorCode.OBJECT_NOT_FOUND, rejected(call).code)
        assertEquals(relation, app.queries.getRelation(caller(Q), LINK, relation).relationId)
    }

    /**
     * U gibt es allein mit der eigenen Umsetzung: Ein Modell nennt keinen Typ, den niemand registriert.
     * @spec SEC-131 (e) Relationsart ohne Deklaration
     * @spec SPEC-440 Nr. 5 f) Relationsart vor Existenz und Version
     */
    @Test
    fun `eine nicht deklarierte Relationsart endet ohne Typrecht wie eine fehlende Relation`() = each {
        val o = item()
        val missing = UUID.randomUUID()
        for (principal in listOf(P, Q, S)) {
            val undeclared = removals(principal, o, UNDECLARED, missing).map { denied(null, it) }
            assertEquals(1, undeclared.toSet().size)
            if (principal != Q) {
                assertEquals(undeclared, removals(principal, o, LINK, missing).map { denied(null, it) })
            }
            assertEquals(undeclared.first(), denied(null, removals(principal, o, UNDECLARED, missing, STALE).last()))
        }
        if (own) for (call in removals(U, o, UNDECLARED, missing) + removals(U, o, UNDECLARED, missing, STALE).last()) {
            val asked = policy.during { assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, rejected(call).code) }
            assertEquals(1, asked.count { it.resource.typeId == UNDECLARED })
            assertTrue(asked.none { it.action == "relation.delete" })
        }
    }

    /**
     * @spec SEC-131 (f) Attribut ohne Leserecht: gleicher, anderer und fremder eindeutiger Wert, Entfernen, veraltete
     * Version und Relation zu einem fehlenden Ziel
     * @spec SPEC-383 Nr. 4 d) attribute.read vor dem Setzen
     */
    @Test
    fun `ohne Leserecht am Attribut endet jedes Setzen gleich`() {
        for (onDenied in listOf(Outcome.HIDE, Outcome.DENY)) each {
            answering(onDenied)
            val taken = "vergeben-$onDenied"
            val o = item(MARK to "eigen-$onDenied")
            item(MARK to taken)
            val same = update(o, MARK to stored(ITEM, o).properties.getValue(MARK))
            val calls = listOf(
                same, update(o, MARK to text("neu-$onDenied")), update(o, MARK to null), update(o, MARK to text(taken)),
                same.copy(commandId = command(), expectedVersion = STALE),
                same.copy(commandId = command(), addRelations = listOf(RelationAddition(LINK, UUID.randomUUID()))),
            )
            val answers = calls.map { command ->
                denied(listOf(READ, "attribute.read")) { app.commands.update(caller(T), command) }
            }
            assertEquals(setOf(Rejection(ErrorCode.ACCESS_DENIED)), answers.toSet())
            app.commands.update(caller(T), update(o, "title" to text("von T")))
            val created = mapOf("title" to text("von T"), MARK to text("angelegt-$onDenied"))
            app.commands.create(caller(T), ObjectCreation(command(), ITEM, created))
        }
    }

    /** @spec SEC-131 (f) Wiederholung nach dem Verlust von attribute.read, auch mit einer Aufzeichnung ohne diese Frage */
    @Test
    fun `die Wiederholung verlangt das Leserecht am Attribut erneut`() = each {
        val o = item()
        val command = update(o, MARK to text("wert-${command()}"))
        app.commands.update(caller(Q), command)
        val expected = denied(listOf(READ, "attribute.read")) { app.commands.update(caller(T), command) }
        forget(command.commandId, "attribute.read")
        assertEquals(expected, denied(listOf(READ, "attribute.read")) { app.commands.update(caller(T), command) })
    }

    private fun each(case: ReadRightsFixture.() -> Unit) = worlds.forEach { world ->
        try {
            world.case()
        } catch (failure: Throwable) {
            throw AssertionError("eigene Umsetzung: ${world.own}: ${failure.message}", failure)
        } finally {
            world.policy.answer = ReadRights::decide
        }
    }

    private var stands = 1

    /** Legt die Antwort auf `attribute.read` ohne Recht fest. */
    private fun ReadRightsFixture.answering(onDenied: Outcome) {
        if (own) policy.answer = { view, request -> ReadRights.decide(view, request, onDenied) }
        else activate(ReadRights.model("${++stands}", onDenied.name))
    }

    /** `update` und `delete` an [id]. */
    private fun ReadRightsFixture.changes(rights: Set<String>, id: UUID, version: Long = 1): List<() -> Unit> = listOf(
        { app.commands.update(caller(rights), ObjectUpdate(command(), ITEM, id, version, mapOf("title" to text("x")))) },
        { app.commands.delete(caller(rights), ObjectDeletion(command(), ITEM, id, version)) },
    )

    /** `createRelation` an [source] zu einem lesbaren Ziel und `deleteRelation` von [relation]. */
    private fun ReadRightsFixture.relations(rights: Set<String>, source: UUID, relation: UUID): List<() -> Unit> {
        val target = target()
        return listOf(
            { app.commands.createRelation(caller(rights), RelationCreation(command(), LINK, source, target)) },
            { app.commands.deleteRelation(caller(rights), RelationDeletion(command(), LINK, relation, 1)) },
        )
    }

    /** `getRelation`, `deleteRelation` und `update` mit `removeRelations`; [version] erwartet das Objekt [id]. */
    private fun ReadRightsFixture.removals(
        rights: Set<String>, id: UUID, type: String, relation: UUID, version: Long = 1,
    ): List<() -> Unit> = listOf(
        { app.queries.getRelation(caller(rights), type, relation) },
        { app.commands.deleteRelation(caller(rights), RelationDeletion(command(), type, relation, 1)) },
        {
            app.commands.update(caller(rights), ObjectUpdate(command(), ITEM, id, version, emptyMap(),
                removeRelations = listOf(RelationToRemove(type, relation, 1))))
        },
    )

    private fun ReadRightsFixture.item(vararg values: Pair<String, String>) =
        create(ITEM, mapOf("title" to "Titel") + values)

    private fun ReadRightsFixture.target() = create(TARGET, mapOf("title" to "Ziel"))

    private fun ReadRightsFixture.link(source: UUID, target: UUID): UUID = app.commands.createRelation(
        caller(SETUP), RelationCreation(command(), LINK, source, target),
    ).relationId

    /** Ein Ziel zeigt auf [item]. */
    private fun ReadRightsFixture.back(item: UUID) {
        app.commands.createRelation(caller(SETUP), RelationCreation(command(), BACK, target(), item))
    }

    private fun ReadRightsFixture.update(id: UUID, vararg values: Pair<String, ObjectValue?>) =
        ObjectUpdate(command(), ITEM, id, stored(ITEM, id).version, mapOf(*values))

    /** [asked] nennt die Aktionen aller Fragen in ihrer Folge; `null` verlangt allein Leserechtsfragen. */
    private fun ReadRightsFixture.denied(asked: List<String>?, call: () -> Unit): Rejection {
        val rejections = mutableListOf<Rejection>()
        val questions = policy.during { rejections += rejected(call) }.map { it.action }
        val rejection = rejections.single()
        assertEquals(ErrorCode.ACCESS_DENIED, rejection.code)
        if (own && asked != null) assertEquals(asked, questions)
        assertTrue(questions.all { it.endsWith(".read") }, questions.toString())
        return rejection
    }

    private fun ReadRightsFixture.rejected(call: () -> Unit): Rejection {
        val before = rows()
        return TenantIsolationFixture.rejection(call).also { assertEquals(before, rows()) }
    }

    private companion object {
        const val READ = "object.read"
        const val STALE = 7L
        const val UNDECLARED = "leserecht_unbekannt"
        const val PROCESSED = "vom Prozess"
        const val DRAIN_LIMIT = 5

        /** Rechte der Principals aus `SEC-131`. */
        val P = setOf(WRITE, READ_TARGET, READ_MARK)
        val Q = setOf(WRITE, READ_ITEM, READ_TARGET, READ_MARK)
        val R = setOf(WRITE, READ_ONE, READ_TARGET, READ_MARK)
        val S = setOf(WRITE, READ_ITEM, READ_MARK)
        val T = setOf(WRITE, READ_ITEM, READ_TARGET)
        val U = Q + READ_ANY

        val PROCESS = """
            {"formatVersion":"1","packageId":"ablauf","version":"1","schemaRefs":["$ITEM","$TARGET"],"rules":[],
             "processes":[{"id":"ablauf",
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"$ITEM","change":"UPDATED"},
               "steps":[{"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                 "typeId":{"op":"literal","type":"TEXT","value":"$TARGET"},
                 "objectId":{"op":"attr","source":"resource","name":"ref"},
                 "properties":{"title":{"op":"literal","type":"TEXT","value":"$PROCESSED"}}}}]}]}
        """.trimIndent().toByteArray()
    }
}
