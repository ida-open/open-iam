package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.PseudonymModel.EMAIL
import io.github.pt9912.openiam.blf.testing.PseudonymModel.PERSON
import io.github.pt9912.openiam.blf.testing.PseudonymModel.PHONE
import java.util.UUID

/**
 * Was jeder gebundene `MutationGuard` über das pseudonymisierte Attribut [attribute] und das nicht genannte andere
 * erfährt: stets eine gespeicherte Form, und vor der Formbildung keinen Aufruf (SPEC-366 Nr. 1 a), SPEC-440 Nr. 5 i)).
 */
internal class ObjectPseudonymGuardProbe(
    private val subject: ObjectPortsSubject,
    private val setup: ObjectPseudonymFixture,
    private val context: SecurityContext,
    private val attribute: String,
) {
    private val other = if (attribute == EMAIL) PHONE else EMAIL

    /** Fällt [operation] bei der Formbildung aus, endet die Anlage, bevor ein Wächter die Änderung erhält. */
    fun endsBeforeGuards(operation: PseudonymOperation, adapterMessage: String) {
        val clear = "guard-outage"
        val before = setup.guardedChanges()
        setup.failPseudonymization(A, operation, attempts = 1, message = adapterMessage)
        expectUnavailable("Anlage mit Wächter ($operation)", listOf(clear, adapterMessage)) { create(clear) }
        oracle(setup.guardedChanges() == before) { "ein Wächter erhält die Änderung trotz Ausfall von $operation" }
    }

    /** Anlage, abweichender, gleicher und nicht verglichener Klartext, in dieser Folge an einem Objekt. */
    fun seesForms() {
        val (id, creation) = guarded("Anlage") { create("guard-1") }
        val created = read(id)
        oracle(creation.objects.single().before == null) { "die Anlage trägt ein Vorher" }
        requireChange("Anlage", creation, created, named = emptySet(), created.forms())

        setup.comparePseudonyms(true)
        val (_, different) = guarded("abweichender Klartext") { update(created, "guard-2") }
        val changed = read(id)
        oracle(different.objects.single().before?.forms() == created.forms()) { "das Vorher trägt andere Formen" }
        oracle(changed.forms()[attribute] != created.forms()[attribute]) { "der neue Klartext ergibt dieselbe Form" }
        requireChange("abweichender Klartext", different, changed, setOf(attribute),
            created.forms() + (attribute to changed.forms()[attribute]))

        if (attribute == EMAIL) KeyBook(subject).replaceActive(KeyPurpose.MAC)
        val (_, equal) = guarded("gleicher Klartext") { update(changed, "guard-2") }
        val repeated = read(id)
        oracle((repeated.forms()[attribute] != changed.forms()[attribute]) == (attribute == EMAIL)) {
            "nach dem Schlüsselwechsel schreibt der gleiche Klartext nicht die Form des aktiven Schlüssels"
        }
        requireChange("gleicher Klartext", equal, repeated, setOf(attribute), changed.forms())

        setup.comparePseudonyms(false)
        val (_, uncompared) = guarded("ohne Ergebnis des Vergleichs") { update(repeated, "guard-3") }
        val last = read(id)
        requireChange("ohne Ergebnis des Vergleichs", uncompared, last, emptySet(),
            repeated.forms() + (attribute to last.forms()[attribute]))
    }

    private fun create(clear: String): UUID = subject.commands.create(
        context, ObjectCreation(subject.commandId(), PERSON, mapOf(attribute to text(clear), other to text("guard-o"))),
    ).objectId

    private fun update(stored: ObjectInstance, clear: String) = subject.commands.update(
        context, ObjectUpdate(subject.commandId(), PERSON, stored.id, stored.version, mapOf(attribute to text(clear))),
    )

    private fun read(id: UUID): ObjectInstance = subject.queries.get(context, PERSON, id)

    private fun ObjectInstance.forms(): Map<String, ObjectValue?> =
        listOf(attribute, other).associateWith { properties[it] }

    /** Das Ergebnis von [call] und die eine Änderung, die dabei jeder Wächter erhielt. */
    private fun <T> guarded(what: String, call: () -> T): Pair<T, MutationChange> {
        val before = setup.guardedChanges().map { it.size }
        oracle(before.size >= 2) { "der Aufbau bindet weniger als zwei Wächter" }
        val result = call()
        val seen = setup.guardedChanges().zip(before) { changes, known -> changes.drop(known) }
        oracle(seen.all { it.size == 1 }) { "nicht jeder Wächter erhält genau eine Änderung ($what)" }
        oracle(seen.distinct().size == 1) { "die Wächter erhalten verschiedene Werte ($what)" }
        return result to seen.first().single()
    }

    private fun requireChange(
        what: String, change: MutationChange, stored: ObjectInstance, named: Set<String>,
        forms: Map<String, ObjectValue?>,
    ) {
        val after = change.objects.single().after
        oracle(after?.forms() == forms && forms.values.all { it is PseudonymizedValue }) {
            "das Nachher trägt nicht die erwarteten gespeicherten Formen ($what)"
        }
        val expected = if (named.isEmpty()) emptyMap()
            else mapOf(MutationObjectReference(PERSON, stored.id) to named)
        oracle(change.comparedPseudonymAttributes == expected) {
            "der Wächter erhält als verglichen ${change.comparedPseudonymAttributes}, erwartet $expected ($what)"
        }
    }
}
