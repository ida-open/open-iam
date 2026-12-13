package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * [IdentityMutationGuard] über die gebundenen Doubles ([IdentityWelt]). Eine verknüpfte Identität führt eine Quelle in
 * `ACTIVE`, deren wirksame Konfiguration `displayName` und `mail` mit `led` nennt und `costCenter` ohne.
 */
class MutationGuardTest {
    private val welt = IdentityWelt()
    private val guard = IdentityMutationGuard(welt.records)
    private val linked = UUID.randomUUID()
    private val stored = mapOf<String, ObjectValue>(
        "displayName" to TypedValue.Text("Ada"), "mail" to TypedValue.Text("ada@example.org"),
        "costCenter" to TypedValue.Text("4711"),
    )

    init {
        val source = UUID.randomUUID()
        welt.tx {
            welt.records.insert(it, welt.tenant, "iam_source", Record(mapOf(
                "source_id" to RecordValue.Uuid(source), "state" to TypedValue.Text("ACTIVE"),
                "effective_version" to TypedValue.Integer(1), "version" to TypedValue.Integer(1),
            )))
            welt.records.insert(it, welt.tenant, "iam_source_configuration", Record(mapOf(
                "source_id" to RecordValue.Uuid(source), "config_version" to TypedValue.Integer(1),
                "columns" to RecordValue.Json(
                    """[{"column":"c1","attributeId":"displayName","led":true},""" +
                        """{"column":"c2","attributeId":"costCenter","led":false},""" +
                        """{"column":"c3","attributeId":"mail","led":true}]""",
                ),
            )))
            welt.records.insert(it, welt.tenant, "iam_source_link", Record(mapOf(
                "source_id" to RecordValue.Uuid(source), "link_id" to RecordValue.Uuid(UUID.randomUUID()),
                "identity_id" to RecordValue.Uuid(linked), "key_id" to TypedValue.Text("k"),
                "correlation_mac" to TypedValue.Text("m"), "version" to TypedValue.Integer(1),
            )))
        }
    }

    private fun context(path: WritePath) = WriteContext(
        welt.tenant, CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), emptyList(), "corr", path,
        WriteValidations.APPLY,
    )

    private fun check(change: MutationChange, path: WritePath = WritePath.OBJECT_COMMAND) =
        welt.tx { guard.check(it, context(path), change) }

    private fun instance(
        type: String, id: UUID = UUID.randomUUID(), properties: Map<String, ObjectValue> = emptyMap(),
    ) =
        ObjectInstance(welt.tenant, id, type, "1", 1, properties)

    private fun update(id: UUID, before: Map<String, ObjectValue>, after: Map<String, ObjectValue>) =
        MutationChange(
            objects = listOf(PlannedObjectChange(instance("identity", id, before), instance("identity", id, after))),
        )

    private val rejected = MutationVerdict.Reject(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)

    /**
     * Über die Objekt- und Relationsports weist der Wächter jede Anlage, Änderung und Löschung einer Einheit und jedes
     * Anlegen und Entfernen einer verwalteten Relation der Organisation und der Verantwortlichen mit
     * `MANAGED_TYPE_WRITE_REJECTED` ab; eine nicht verwaltete Relation lässt er zu. Die Use Cases des führenden Moduls
     * schreiben dieselben Änderungen.
     *
     * @spec SPEC-253 Nr. 10 d)
     * @spec LH-FA-47 Baustein der Organisation: kein Schreiben über die Objektports
     */
    @Test
    fun `verwaltete Organisation schreibt allein das führende Modul`() {
        val unit = instance("org_unit")
        val person = UUID.randomUUID()
        val changes = listOf(
            MutationChange(objects = listOf(PlannedObjectChange(null, unit))),
            MutationChange(objects = listOf(PlannedObjectChange(unit, unit.copy(version = 2)))),
            MutationChange(objects = listOf(PlannedObjectChange(unit, null))),
        ) + listOf("org_unit_parent", "identity_unit", "identity_manager", "identity_responsible").flatMap { type ->
            val relation = RelationRef(type, person, UUID.randomUUID())
            listOf(
                MutationChange(addedRelations = listOf(relation)), MutationChange(removedRelations = listOf(relation)),
            )
        }
        for (change in changes) {
            assertEquals(rejected, check(change), "$change")
            assertEquals(MutationVerdict.Allow, check(change, WritePath.LEADING_MODULE), "$change")
        }
        assertEquals(
            MutationVerdict.Allow, check(MutationChange(addedRelations = listOf(RelationRef("probe", person, person)))),
        )
    }

    /**
     * Wird eine Identität über die Objektports gelöscht, entfallen die Relationen, deren Quelle oder Ziel sie ist,
     * mit ihr, auch verwaltete; der Wächter weist das nicht ab.
     *
     * @spec SPEC-253 Nr. 10 d)
     * @spec SPEC-337 Nr. 7
     */
    @Test
    fun `mit einer gelöschten Identität entfallen ihre verwalteten Relationen`() {
        val deleted = instance("identity")
        val change = MutationChange(
            objects = listOf(PlannedObjectChange(deleted, null)),
            removedRelations = listOf(
                RelationRef("identity_unit", deleted.id, UUID.randomUUID()),
                RelationRef("identity_manager", UUID.randomUUID(), deleted.id),
            ),
        )

        assertEquals(MutationVerdict.Allow, check(change))
    }

    /**
     * Solange eine Identität verknüpft ist, weist der Wächter jede Änderung ab, die ein geführtes Attribut auf einen
     * anderen Wert setzt oder entfernt (`ATTRIBUTE_SOURCE_MANAGED`), auch bei einem pseudonymisierten Wert, dessen
     * Gleichheit verglichen wurde. Ein unveränderter geführter Wert, ein nicht geführtes Attribut, eine Identität ohne
     * Verknüpfung, Anlage und Löschen und ein Objekt eines anderen Typs mit derselben Kennung sind zulässig.
     *
     * @spec SPEC-356 Nr. 7
     * @spec SPEC-362 Nr. 4 b)
     * @spec LH-FA-45 Baustein der geführten Attribute: Schutz am Objekt
     */
    @Test
    fun `ein geführtes Attribut einer verknüpften Identität bleibt unverändert`() {
        val managed = MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED)
        val pseudonym = stored + ("mail" to PseudonymizedValue("T1.alt"))

        assertEquals(managed, check(update(linked, stored, stored + ("displayName" to TypedValue.Text("Grace")))))
        assertEquals(managed, check(update(linked, stored, stored - "mail")))
        val compared = update(linked, pseudonym, pseudonym + ("mail" to PseudonymizedValue("T1.neu")))
            .copy(comparedPseudonymAttributes = mapOf(MutationObjectReference("identity", linked) to setOf("mail")))
        assertEquals(managed, check(compared))
        val unled = update(linked, stored, stored + ("costCenter" to TypedValue.Text("1")))
        assertEquals(MutationVerdict.Allow, check(unled))
        val other = UUID.randomUUID()
        assertEquals(MutationVerdict.Allow, check(update(other, stored, emptyMap())))
        val deletion = MutationChange(objects = listOf(PlannedObjectChange(instance("identity", linked, stored), null)))
        assertEquals(MutationVerdict.Allow, check(deletion))
        val creation = MutationChange(objects = listOf(PlannedObjectChange(null, instance("identity", linked, stored))))
        assertEquals(MutationVerdict.Allow, check(creation))
        val account = MutationChange(objects = listOf(PlannedObjectChange(
            instance("account", linked, stored), instance("account", linked, stored - "displayName"),
        )))
        assertEquals(MutationVerdict.Allow, check(account))
    }

    /**
     * Ist ein geführtes Attribut pseudonymisiert gespeichert und konnte die Gleichheit des neuen Werts mit keiner
     * Gleichheitsform bestimmt werden, scheitert die Änderung mit `PSEUDONYMIZATION_UNAVAILABLE` (fail-closed); das
     * Entfernen des Werts bleibt `ATTRIBUTE_SOURCE_MANAGED`.
     *
     * @spec SPEC-356 Nr. 7
     * @spec LH-FA-33 Baustein der Pseudonymisierung: kein Vergleich ohne Gleichheitsform
     */
    @Test
    fun `ein pseudonymisierter geführter Wert ohne Gleichheitsprüfung ist PSEUDONYMIZATION_UNAVAILABLE`() {
        val pseudonym = stored + ("mail" to PseudonymizedValue("T1.alt"))

        assertEquals(
            MutationVerdict.Reject(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE),
            check(update(linked, pseudonym, pseudonym + ("mail" to TypedValue.Text("neu@example.org")))),
        )
        val removed = update(linked, pseudonym, stored - "mail")
        assertEquals(MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED), check(removed))
    }

    /**
     * Ein Attribut ist von der Quelle geführt, wenn es eines der verknüpften Identität mit `led` ist; ein nicht
     * geführtes Attribut und dasselbe Attribut an einem anderen Typ sind es nicht.
     *
     * @spec SPEC-356 Nr. 7
     */
    @Test
    fun `geführt ist allein ein Attribut mit led an einer verknüpften Identität`() {
        fun managed(type: String, attribute: String, id: UUID = linked) =
            welt.tx { guard.isSourceManaged(it, AttributeContext(welt.tenant, type, attribute), id) }

        assertTrue(managed("identity", "mail"))
        assertFalse(managed("identity", "costCenter"))
        assertFalse(managed("account", "mail"))
        assertFalse(managed("identity", "mail", UUID.randomUUID()))
    }
}
