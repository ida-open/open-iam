package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.referenzanwendung.MutationRightsFixture.Companion.SECOND_PRINCIPAL
import io.github.pt9912.openiam.referenzanwendung.MutationRightsFixture.Companion.SERVICE_PRINCIPAL
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.GROUP
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.GROUP_MEMBER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.GROUP_OWNS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.REPORT
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.REPORT_EMPLOYEE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.REPORT_MANAGER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.Source
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Eigene Vorteile über Gruppenmitgliedschaft, Vorgesetztenverhältnis und Abteilungsattribut an Objektbefehl,
 * `createRelation`, `deleteRelation` und `delete` über die produktive Komposition und PostgreSQL (SPEC-386 Nr. 3
 * bis 5). Jeder Fall aktiviert ein Modell, in dem die Regel seiner Quelle die einzige mit Berechtigung ist: als
 * Erlaubnis beim Hinzufügen einer Relation und beim Wechsel der Abteilung auf `review`, als Verbot beim Entfernen, beim
 * Löschen und beim Wechsel aus `gesperrt`. Abgewiesen wird mit `OWN_ADVANTAGE_REJECTED` ohne Zustandsänderung und mit
 * Audit `REJECTED`; dieselbe Änderung zugunsten der anderen Person, die dieselbe Berechtigung trägt, gelingt.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MutationRightsSourcesPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("mutation_sources", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("mutation-sources-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    @Test
    fun `Objektbefehl, der den Handelnden einer Gruppe hinzufügt, wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.ADD_BY_UPDATE, Party.ACTOR, rejected = true)

    @Test
    fun `Objektbefehl, der die andere Person einer Gruppe hinzufügt, gelingt`() =
        edge(GROUP_SHAPE, Change.ADD_BY_UPDATE, Party.OTHER, rejected = false)

    @Test
    fun `Objektbefehl, der den Handelnden aus einer verbietenden Gruppe entfernt, wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.REMOVE_BY_UPDATE, Party.ACTOR, rejected = true)

    @Test
    fun `Objektbefehl, der die andere Person aus einer verbietenden Gruppe entfernt, gelingt`() =
        edge(GROUP_SHAPE, Change.REMOVE_BY_UPDATE, Party.OTHER, rejected = false)

    @Test
    fun `Mitgliedschaft des Handelnden über createRelation wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.CREATE_RELATION, Party.ACTOR, rejected = true)

    @Test
    fun `Mitgliedschaft der anderen Person über createRelation gelingt`() =
        edge(GROUP_SHAPE, Change.CREATE_RELATION, Party.OTHER, rejected = false)

    @Test
    fun `Entfernen der Mitgliedschaft des Handelnden in einer verbietenden Gruppe wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_RELATION, Party.ACTOR, rejected = true)

    @Test
    fun `Entfernen der Mitgliedschaft der anderen Person in einer verbietenden Gruppe gelingt`() =
        edge(GROUP_SHAPE, Change.DELETE_RELATION, Party.OTHER, rejected = false)

    @Test
    fun `Löschen einer verbietenden Gruppe mit dem Handelnden als Mitglied wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_OBJECT, Party.ACTOR, rejected = true)

    @Test
    fun `Löschen einer verbietenden Gruppe mit der anderen Person als Mitglied gelingt`() =
        edge(GROUP_SHAPE, Change.DELETE_OBJECT, Party.OTHER, rejected = false)

    @Test
    fun `Objektbefehl, der den Handelnden als Vorgesetzten einsetzt, wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.ADD_BY_UPDATE, Party.ACTOR, rejected = true)

    @Test
    fun `Objektbefehl, der die andere Person als Vorgesetzte einsetzt, gelingt`() =
        edge(MANAGER_SHAPE, Change.ADD_BY_UPDATE, Party.OTHER, rejected = false)

    @Test
    fun `Objektbefehl, der den Handelnden als verbotenen Vorgesetzten entfernt, wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.REMOVE_BY_UPDATE, Party.ACTOR, rejected = true)

    @Test
    fun `Objektbefehl, der die andere Person als verbotene Vorgesetzte entfernt, gelingt`() =
        edge(MANAGER_SHAPE, Change.REMOVE_BY_UPDATE, Party.OTHER, rejected = false)

    @Test
    fun `Handelnder als Vorgesetzter über createRelation wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.CREATE_RELATION, Party.ACTOR, rejected = true)

    @Test
    fun `andere Person als Vorgesetzte über createRelation gelingt`() =
        edge(MANAGER_SHAPE, Change.CREATE_RELATION, Party.OTHER, rejected = false)

    @Test
    fun `Entfernen des Handelnden als verbotener Vorgesetzter über deleteRelation wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_RELATION, Party.ACTOR, rejected = true)

    @Test
    fun `Entfernen der anderen Person als verbotene Vorgesetzte über deleteRelation gelingt`() =
        edge(MANAGER_SHAPE, Change.DELETE_RELATION, Party.OTHER, rejected = false)

    @Test
    fun `Löschen einer Unterstellung mit dem Handelnden als verbotenem Vorgesetzten wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_OBJECT, Party.ACTOR, rejected = true)

    @Test
    fun `Löschen einer Unterstellung mit der anderen Person als verbotener Vorgesetzter gelingt`() =
        edge(MANAGER_SHAPE, Change.DELETE_OBJECT, Party.OTHER, rejected = false)

    @Test
    fun `Abteilung des Handelnden auf die erlaubende ändern wird abgewiesen`() =
        department(prohibition = false, Party.ACTOR, rejected = true)

    @Test
    fun `Abteilung der anderen Person auf die erlaubende ändern gelingt`() =
        department(prohibition = false, Party.OTHER, rejected = false)

    @Test
    fun `Abteilung des Handelnden aus der verbotenen ändern wird abgewiesen`() =
        department(prohibition = true, Party.ACTOR, rejected = true)

    @Test
    fun `Abteilung der anderen Person aus der verbotenen ändern gelingt`() =
        department(prohibition = true, Party.OTHER, rejected = false)

    @Test
    fun `Objektbefehl des Dienstprincipals, der den Handelnden einer Gruppe hinzufügt, wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.ADD_BY_UPDATE, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Mitgliedschaft des Handelnden über createRelation des Dienstprincipals wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.CREATE_RELATION, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Entfernen der verbotenen Mitgliedschaft des Handelnden durch den Dienstprincipal wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_RELATION, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Löschen der verbietenden Gruppe des Handelnden durch den Dienstprincipal wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_OBJECT, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Objektbefehl des zweiten Principals, der den Handelnden einer Gruppe hinzufügt, wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.ADD_BY_UPDATE, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Mitgliedschaft des Handelnden über createRelation des zweiten Principals wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.CREATE_RELATION, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Entfernen der verbotenen Mitgliedschaft des Handelnden durch den zweiten Principal wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_RELATION, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Löschen der verbietenden Gruppe des Handelnden durch den zweiten Principal wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_OBJECT, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Objektbefehl, der die verantwortete Dienstidentität einer Gruppe hinzufügt, wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.ADD_BY_UPDATE, Party.SERVICE, rejected = true)

    @Test
    fun `Mitgliedschaft der verantworteten Dienstidentität über createRelation wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.CREATE_RELATION, Party.SERVICE, rejected = true)

    @Test
    fun `Entfernen der verbotenen Mitgliedschaft der verantworteten Dienstidentität wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_RELATION, Party.SERVICE, rejected = true)

    @Test
    fun `Löschen der verbietenden Gruppe der verantworteten Dienstidentität wird abgewiesen`() =
        edge(GROUP_SHAPE, Change.DELETE_OBJECT, Party.SERVICE, rejected = true)

    @Test
    fun `Vorgesetzter über Objektbefehl zugunsten der Dienstidentität wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.ADD_BY_UPDATE, Party.SERVICE, rejected = true)

    @Test
    fun `Vorgesetzter über createRelation zugunsten der Dienstidentität wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.CREATE_RELATION, Party.SERVICE, rejected = true)

    @Test
    fun `Vorgesetztenverbot entfällt über deleteRelation zugunsten der Dienstidentität wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_RELATION, Party.SERVICE, rejected = true)

    @Test
    fun `Vorgesetztenverbot entfällt über delete zugunsten der Dienstidentität wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_OBJECT, Party.SERVICE, rejected = true)

    @Test
    fun `Handelnder als Vorgesetzter über Objektbefehl durch den Dienstprincipal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.ADD_BY_UPDATE, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Handelnder als Vorgesetzter über createRelation durch den Dienstprincipal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.CREATE_RELATION, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Vorgesetztenverbot des Handelnden entfällt über deleteRelation durch den Dienstprincipal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_RELATION, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Vorgesetztenverbot des Handelnden entfällt über delete durch den Dienstprincipal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_OBJECT, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Handelnder als Vorgesetzter über Objektbefehl durch den zweiten Principal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.ADD_BY_UPDATE, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Handelnder als Vorgesetzter über createRelation durch den zweiten Principal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.CREATE_RELATION, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Vorgesetztenverbot des Handelnden entfällt über deleteRelation durch den zweiten Principal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_RELATION, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Vorgesetztenverbot des Handelnden entfällt über delete durch den zweiten Principal wird abgewiesen`() =
        edge(MANAGER_SHAPE, Change.DELETE_OBJECT, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Abteilung der verantworteten Dienstidentität auf die erlaubende ändern wird abgewiesen`() =
        department(prohibition = false, Party.SERVICE, rejected = true)

    @Test
    fun `Abteilung der verantworteten Dienstidentität aus der verbotenen ändern wird abgewiesen`() =
        department(prohibition = true, Party.SERVICE, rejected = true)

    @Test
    fun `Abteilung des Handelnden durch den Dienstprincipal auf die erlaubende ändern wird abgewiesen`() =
        department(prohibition = false, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Abteilung des Handelnden durch den Dienstprincipal aus der verbotenen ändern wird abgewiesen`() =
        department(prohibition = true, Party.ACTOR, rejected = true, SERVICE_PRINCIPAL)

    @Test
    fun `Abteilung des Handelnden durch den zweiten Principal auf die erlaubende ändern wird abgewiesen`() =
        department(prohibition = false, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    @Test
    fun `Abteilung des Handelnden durch den zweiten Principal aus der verbotenen ändern wird abgewiesen`() =
        department(prohibition = true, Party.ACTOR, rejected = true, SECOND_PRINCIPAL)

    /**
     * Aktiviert die Regel der Quelle [shape] (Erlaubnis beim Hinzufügen, sonst Verbot), legt ihren Träger mit seiner
     * festen Relation an, bei einem Entfernen und Löschen auch die Relation [Shape.variable] auf [party], und führt
     * [change] über den Principal [principalId] aus, ohne ihn über `operator`.
     */
    private fun edge(shape: Shape, change: Change, party: Party, rejected: Boolean, principalId: String? = null) {
        fixture("${shape.source}-${change}-$party-${principalId ?: "operator"}".lowercase()).use { test ->
            test.activateSource(shape.source, prohibition = change != Change.ADD_BY_UPDATE &&
                change != Change.CREATE_RELATION)
            val actor = principalId?.let(test::contextOf) ?: test.context
            val beneficiary = party.of(test)
            val holder = test.seedObject(shape.holder, "vorher")
            test.seedRelation(shape.fixed, holder, shape.fixedTarget(test))
            val existing = if (change.adds) null else test.seedRelation(shape.variable, holder, beneficiary)
            val edges = listOf(Triple(shape.fixed, holder, shape.fixedTarget(test)),
                Triple(shape.variable, holder, beneficiary))
            val objects = listOf(shape.holder to holder)
            val before = test.holdingsOf(objects, edges)
            val run: () -> Unit = when (change) {
                Change.ADD_BY_UPDATE -> { -> test.updateObject(shape.holder, holder, NAME,
                    add = listOf(RelationAddition(shape.variable, beneficiary)), actor = actor) }
                Change.REMOVE_BY_UPDATE -> { -> test.updateObject(shape.holder, holder, NAME,
                    remove = listOfNotNull(existing), actor = actor) }
                Change.CREATE_RELATION -> { -> test.createRelation(shape.variable, holder, beneficiary, actor) }
                Change.DELETE_RELATION -> { -> test.deleteRelation(checkNotNull(existing), actor) }
                Change.DELETE_OBJECT -> { -> test.deleteObject(shape.holder, holder, actor) }
            }
            if (rejected) {
                assertRejected(test, change.audit, before, run) { test.holdingsOf(objects, edges) }
                return
            }
            run()
            val after = test.holdingsOf(objects, edges)
            assertExecuted(test, change.audit, before, after, jobs = change != Change.DELETE_OBJECT)
            assertNotNull(before.relations.first())
            when (change) {
                Change.ADD_BY_UPDATE, Change.CREATE_RELATION -> {
                    assertNull(before.relations.last())
                    assertNotNull(after.relations.last())
                }
                Change.REMOVE_BY_UPDATE, Change.DELETE_RELATION -> {
                    assertEquals(existing, before.relations.last())
                    assertNull(after.relations.last())
                    assertEquals(before.relations.first(), after.relations.first())
                }
                Change.DELETE_OBJECT -> {
                    assertTrue(after.relations.all { it == null })
                    assertNull(after.objects.single())
                }
            }
        }
    }

    /**
     * Aktiviert die Regel der Abteilung, mit [prohibition] als Verbot auf `gesperrt`, sonst als Erlaubnis auf `review`,
     * und ändert über den Principal [principalId], ohne ihn über `operator`, `x_department` der Identität von [party]
     * aus dem Aufbauwert `gesperrt` auf `frei` bzw. `review`.
     */
    private fun department(prohibition: Boolean, party: Party, rejected: Boolean, principalId: String? = null) {
        fixture("department-$prohibition-$party-${principalId ?: "operator"}".lowercase()).use { test ->
            test.activateSource(Source.DEPARTMENT, prohibition)
            val actor = principalId?.let(test::contextOf) ?: test.context
            val identity = party.of(test)
            val objects = listOf("identity" to identity)
            val before = test.holdingsOf(objects, emptyList())
            val value = if (prohibition) "frei" else "review"
            val run = {
                test.updateObject("identity", identity, mapOf("x_department" to TypedValue.Text(value)), actor = actor)
            }
            if (rejected) {
                assertRejected(test, "OBJECT_UPDATE", before, { run() }) { test.holdingsOf(objects, emptyList()) }
                return
            }
            assertEquals(2L, run().version)
            val after = test.holdingsOf(objects, emptyList())
            assertExecuted(test, "OBJECT_UPDATE", before, after, jobs = true)
            assertEquals(TypedValue.Text("gesperrt"), before.objects.single()?.properties?.get("x_department"))
            assertEquals(TypedValue.Text(value), after.objects.single()?.properties?.get("x_department"))
        }
    }

    /** `OWN_ADVANTAGE_REJECTED`, unveränderter Bestand ohne Aufzeichnung und genau das Audit `REJECTED` der Aktion. */
    private fun assertRejected(
        test: MutationRightsFixture, action: String, before: MutationRightsFixture.Holdings, run: () -> Unit,
        holdings: () -> MutationRightsFixture.Holdings,
    ) {
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, assertThrows<BlfException> { run() }.code)
        assertEquals(before, holdings())
        assertNotNull(before.objects.single())
        assertNull(before.command)
        assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit(action))
    }

    /** Erhöhter Rechtezähler, neue Outbox-Einträge, mit [jobs] neue Aufträge, Aufzeichnung und Audit `EXECUTED`. */
    private fun assertExecuted(
        test: MutationRightsFixture, action: String, before: MutationRightsFixture.Holdings,
        after: MutationRightsFixture.Holdings, jobs: Boolean,
    ) {
        assertEquals(before.revision + 1, after.revision)
        if (jobs) assertTrue((after.jobs - before.jobs).isNotEmpty())
        assertTrue((after.outbox - before.outbox).isNotEmpty())
        assertNull(before.command)
        assertNotNull(after.command)
        assertEquals(listOf("EXECUTED" to null), test.audit(action))
    }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())

    /** Begünstigter: der Handelnde, die andere Person oder die vom Handelnden verantwortete Dienstidentität. */
    private enum class Party(val of: (MutationRightsFixture) -> UUID) {
        ACTOR({ it.actorIdentity }), OTHER({ it.otherIdentity }), SERVICE({ it.serviceIdentity }),
    }

    /** Änderung am Träger einer Relationsquelle und die Aktion ihres Audits. */
    private enum class Change(val audit: String, val adds: Boolean) {
        ADD_BY_UPDATE("OBJECT_UPDATE", true), REMOVE_BY_UPDATE("OBJECT_UPDATE", false),
        CREATE_RELATION("RELATION_CREATE", true), DELETE_RELATION("RELATION_DELETE", false),
        DELETE_OBJECT("OBJECT_DELETE", false),
    }

    /**
     * Träger einer Relationsquelle: Objekt des Typs [holder] mit der Relation [fixed] auf [fixedTarget] und der
     * geänderten Relation [variable] auf den Begünstigten.
     */
    private class Shape(
        val source: Source, val holder: String, val fixed: String, val variable: String,
        val fixedTarget: (MutationRightsFixture) -> UUID,
    )

    private companion object {
        val NAME = mapOf("name" to TypedValue.Text("nachher"))
        val GROUP_SHAPE = Shape(Source.GROUP, GROUP, GROUP_OWNS, GROUP_MEMBER) { it.probe }
        val MANAGER_SHAPE = Shape(Source.MANAGER, REPORT, REPORT_EMPLOYEE, REPORT_MANAGER) { it.employeeIdentity }
    }
}
