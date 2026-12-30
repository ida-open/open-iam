package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.GuardFixture.added
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.instance
import io.github.pt9912.openiam.blf.policy.GuardFixture.removed
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.EMPLOYEE
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.GROUP
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.GROUP_MEMBER
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.GROUP_OWNS
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.OPERATOR
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.PROBE
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.REPORT
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.REPORT_EMPLOYEE
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.REPORT_MANAGER
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.SECOND_PRINCIPAL
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.SERVICE_PRINCIPAL
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.Source
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Eigene Vorteile über Gruppenmitgliedschaft, Vorgesetztenverhältnis und Abteilungsattribut an Objektbefehl,
 * `createRelation`, `deleteRelation` und `delete` im Wächter (SPEC-386 Nr. 3 bis 5). Jeder Fall prüft gegen ein Modell,
 * in dem die Regel seiner Quelle die einzige mit Berechtigung ist: als Erlaubnis beim Hinzufügen einer Relation und
 * beim Wechsel der Abteilung auf `review`, als Verbot beim Entfernen, beim Löschen und beim Wechsel aus `gesperrt`.
 * Abgewiesen wird mit `OWN_ADVANTAGE_REJECTED`; dieselbe Änderung zugunsten der anderen Person, die dieselbe
 * Berechtigung trägt, besteht.
 *
 * Die geplante Änderung hat die Form, in der die Engine den Befehl an den Wächter gibt: Objektbefehl mit dem
 * geänderten Träger und der eingebetteten Relation, Relationsbefehl mit der Relation, Löschen mit dem Objekt ohne
 * Nachherbild und jeder seiner Relationen. Die Person des Handelnden trägt seine Identität und die von ihm
 * verantwortete Dienstidentität; `operator`, der zweite Principal und der Dienstprincipal gehören ihr.
 *
 * @spec SPEC-386 Nr. 4 und 5 Vorteilsvergleich für die vom Double gelieferten Identitäten
 */
class OwnAdvantageSourcesTest {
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
     * Regel der Quelle [shape] (Erlaubnis beim Hinzufügen, sonst Verbot), Träger mit seiner festen Relation, bei einem
     * Entfernen und Löschen auch der Relation [Shape.variable] auf [party], und [change] über den Principal
     * [principalId], ohne ihn über `operator`.
     */
    private fun edge(shape: Shape, change: Change, party: Party, rejected: Boolean, principalId: String? = null) {
        val prohibition = change != Change.ADD_BY_UPDATE && change != Change.CREATE_RELATION
        val beneficiary = party.identity
        val state = OwnAdvantageModel.state().put(shape.holder, HOLDER, "name" to NAME_BEFORE)
            .link(shape.fixed, HOLDER, shape.fixedTarget)
        if (!change.adds) state.link(shape.variable, HOLDER, beneficiary)
        val before = instance(shape.holder, HOLDER, "name" to NAME_BEFORE)
        val renamed = instance(shape.holder, HOLDER, "name" to NAME_AFTER)
        val planned = when (change) {
            Change.ADD_BY_UPDATE -> change(listOf(updated(before, renamed)),
                listOf(added(shape.variable, HOLDER, beneficiary)))
            Change.REMOVE_BY_UPDATE -> change(listOf(updated(before, renamed)),
                listOf(removed(shape.variable, HOLDER, beneficiary)))
            Change.CREATE_RELATION -> change(relations = listOf(added(shape.variable, HOLDER, beneficiary)))
            Change.DELETE_RELATION -> change(relations = listOf(removed(shape.variable, HOLDER, beneficiary)))
            Change.DELETE_OBJECT -> change(
                listOf(PlannedObjectChange(before, null, emptyMap())),
                listOf<PlannedRelationChange>(
                    removed(shape.fixed, HOLDER, shape.fixedTarget), removed(shape.variable, HOLDER, beneficiary),
                ),
            )
        }
        val world = OwnAdvantageModel.world(OwnAdvantageModel.sourceRules(shape.source, prohibition), state)
        assertEquals(expected(rejected), world.check(planned, actor(principalId)))
    }

    /**
     * Regel der Abteilung, mit [prohibition] als Verbot auf `gesperrt`, sonst als Erlaubnis auf `review`, und die
     * Änderung von `x_department` der Identität von [party] aus dem Aufbauwert `gesperrt` auf `frei` bzw. `review`
     * über den Principal [principalId], ohne ihn über `operator`.
     */
    private fun department(prohibition: Boolean, party: Party, rejected: Boolean, principalId: String? = null) {
        val value = if (prohibition) "frei" else "review"
        val identity = party.identity
        val planned = change(listOf(updated(OwnAdvantageModel.identity(identity),
            OwnAdvantageModel.identity(identity, "x_department" to TypedValue.Text(value)))))
        val world = OwnAdvantageModel.world(OwnAdvantageModel.sourceRules(Source.DEPARTMENT, prohibition),
            OwnAdvantageModel.state())
        assertEquals(expected(rejected), world.check(planned, actor(principalId)))
    }

    private fun expected(rejected: Boolean): RightsCheck =
        if (rejected) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel) else RightsCheck.Allow(setOf(0), guardModel)

    private fun actor(principalId: String?): ActorRecord = when (principalId) {
        null -> OPERATOR
        SECOND_PRINCIPAL -> OwnAdvantageModel.SECOND
        SERVICE_PRINCIPAL -> OwnAdvantageModel.SERVICE_ACTOR
        else -> error("unbekannter Principal $principalId")
    }

    /** Begünstigter: der Handelnde, die andere Person oder die vom Handelnden verantwortete Dienstidentität. */
    private enum class Party(val identity: UUID) { ACTOR(OwnAdvantageModel.ACTOR), OTHER(OwnAdvantageModel.OTHER),
        SERVICE(OwnAdvantageModel.SERVICE) }

    /** Änderung am Träger einer Relationsquelle. */
    private enum class Change(val adds: Boolean) {
        ADD_BY_UPDATE(true), REMOVE_BY_UPDATE(false), CREATE_RELATION(true), DELETE_RELATION(false),
        DELETE_OBJECT(false),
    }

    /**
     * Träger einer Relationsquelle: Objekt des Typs [holder] mit der Relation [fixed] auf [fixedTarget] und der
     * geänderten Relation [variable] auf den Begünstigten.
     */
    private class Shape(
        val source: Source, val holder: String, val fixed: String, val variable: String, val fixedTarget: UUID,
    )

    private companion object {
        val HOLDER: UUID = UUID.fromString("00000000-0000-4000-8000-0000000003a1")
        val NAME_BEFORE: ObjectValue = TypedValue.Text("vorher")
        val NAME_AFTER: ObjectValue = TypedValue.Text("nachher")
        val GROUP_SHAPE = Shape(Source.GROUP, GROUP, GROUP_OWNS, GROUP_MEMBER, PROBE)
        val MANAGER_SHAPE = Shape(Source.MANAGER, REPORT, REPORT_EMPLOYEE, REPORT_MANAGER, EMPLOYEE)
    }
}
