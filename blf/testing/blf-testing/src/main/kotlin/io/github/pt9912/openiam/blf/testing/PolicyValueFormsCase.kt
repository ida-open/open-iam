package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * `PDS-CT-07`: `valueEqualityForms` nennt zu jeder Version die Formen ihres Werts (SPEC-388 Nr. 7 b)). [first] trägt
 * V unter K1 (Version 1), W mit Form unter K2 (2 und 3), keinen Wert (4) und V mit Form unter K2 (5); [second] setzt V
 * zweimal mit Form unter K1. B führt [first] mit derselben Form von V und einem dritten Schlüssel, dazu [onlyB].
 * Jede Mutation nennt ihre Formen absteigend nach `keyId`.
 */
internal class PolicyValueFormsCase(private val subject: PolicyDataSourceSubject) {
    private val first = contractId(910)
    private val second = contractId(911)
    private val onlyB = contractId(912)
    private val v1 = contractForm(KEY_ONE, "V")
    private val v2 = contractForm(KEY_TWO, "V")
    private val v3 = contractForm(KEY_THREE, "V")
    private val w1 = contractForm(KEY_ONE, "W")
    private val w2 = contractForm(KEY_TWO, "W")

    fun run() {
        write()
        returnInTheSameTransaction()
        view(A) { view ->
            expectVersions(view)
            expectNothingStored(view)
            expectMissing(view, onlyB, "die Kennung eines anderen Mandanten")
            expectMissing(view, onlyB, "ein anderes Attribut am Objekt eines anderen Mandanten", attribute = "name")
        }
        view(B) { view ->
            expect(view, first, v1, listOf(v1, v3), "in B")
            expect(view, first, v2, emptyList(), "in B unter einer Form allein von A")
            expectMissing(view, second, "die Kennung eines anderen Mandanten")
        }
        removeFirstKey()
        deleteObjects()
        view(B) { view -> expect(view, first, v1, listOf(v1, v3), "in B nach Entfernen und Löschen in A") }
    }

    private fun write() {
        inTenant(A) { tx -> insert(tx, A, first, v1, v1) }
        inTenant(A) { tx -> update(tx, first, 2, w2, w2, w1) }
        inTenant(A) { tx -> update(tx, first, 3, w2, name = "anders") }
        inTenant(A) { tx -> update(tx, first, 4, null) }
        inTenant(A) { tx -> insert(tx, A, second, v1, v1) }
        inTenant(A) { tx -> update(tx, second, 2, v1, v2, v1) }
        inTenant(B) { tx ->
            insert(tx, B, first, v1, v3, v1)
            insert(tx, B, onlyB, v1, v1)
        }
    }

    /** Die Sicht entsteht vor der Rückkehr von V und liest sie danach in derselben Transaktion. */
    private fun returnInTheSameTransaction() = inTenant(A) { tx ->
        val view = subject.dataSource.view(tx, TransactionScope.Tenant(A), null)
        expect(view, first, v2, emptyList(), "vor der Rückkehr des Werts")
        update(tx, first, 5, v2, v2, v1)
        expect(view, first, v2, listOf(v1, v2), "nach der Rückkehr des Werts in derselben Transaktion")
        expectVersions(view)
    }

    /** Jede Version fragt mit der Form aus ihrem eigenen Zustand. */
    private fun expectVersions(view: PolicyReadView) {
        val stored = mapOf(
            first to mapOf(
                1L to listOf(v1), 2L to listOf(w1, w2), 3L to listOf(w1, w2), 4L to null, 5L to listOf(v1, v2),
            ),
            second to mapOf(1L to listOf(v1, v2), 2L to listOf(v1, v2)),
        )
        for ((id, expected) in stored) {
            val versions = subject.objects.versions(view.transaction, A, OBJECT_TYPE, id)
            oracle(versions.map { it.version } == expected.keys.toList()) { "versions nennt nicht ${expected.keys}" }
            for (version in versions) {
                val form = (version.properties[ATTRIBUTE] as? PseudonymizedValue)?.form
                val forms = form?.let { view.valueEqualityForms(OBJECT_TYPE, id, ATTRIBUTE, it) }
                oracle(forms == expected[version.version]) {
                    "valueEqualityForms nennt zu Version ${version.version} von $id $forms, " +
                        "erwartet ${expected[version.version]}"
                }
            }
        }
    }

    private fun expectNothingStored(view: PolicyReadView) {
        expect(view, first, contractForm(KEY_ONE, "nie"), emptyList(), "zu einer nie gesetzten Form")
        expect(view, second, w2, emptyList(), "zur Form eines anderen Objekts")
        expect(view, first, v1, emptyList(), "zu einem anderen Attribut", attribute = "name")
        expectMissing(view, contractId(919), "eine unbekannte Kennung")
        expectMissing(view, first, "einen anderen Typ", type = "contract-node")
    }

    private fun removeFirstKey() {
        var rounds = 0
        while (removeForms(KEY_ONE, REMOVE_LIMIT) > 0) {
            oracle(++rounds <= MAX_ROUNDS) { "removeForms nennt nach $MAX_ROUNDS Aufrufen noch Formen" }
        }
        view(A) { view ->
            val after = "nach dem Entfernen von K1"
            expect(view, first, v1, emptyList(), after)
            expect(view, first, w2, listOf(w2), after)
            expect(view, first, v2, listOf(v2), after)
            expect(view, second, v1, listOf(v2), after)
        }
    }

    private fun deleteObjects() {
        inTenant(A) { tx -> oracle(subject.objects.delete(tx, A, OBJECT_TYPE, first, 5)) { "delete ist false" } }
        view(A) { view ->
            for (form in listOf(v1, w2, v2)) expectMissing(view, first, "das gelöschte Objekt", form)
            expect(view, second, v1, listOf(v2), "am verbliebenen Objekt")
        }
        inTenant(A) { tx -> oracle(subject.objects.delete(tx, A, OBJECT_TYPE, second, 2)) { "delete ist false" } }
        for (key in listOf(KEY_ONE, KEY_TWO)) {
            val left = removeForms(key, LIMIT)
            oracle(left == 0) { "nach dem Löschen stehen $left Formen unter $key" }
        }
    }

    private fun removeForms(keyId: String, limit: Int): Int = subject.unitOfWork.execute(TransactionScope.Tenant(A)) {
        subject.objects.removeForms(it, A, OBJECT_TYPE, ATTRIBUTE, keyId, limit)
    }

    private fun expect(
        view: PolicyReadView, id: UUID, form: EqualityForm, expected: List<EqualityForm>, where: String,
        attribute: String = ATTRIBUTE,
    ) {
        val read = view.valueEqualityForms(OBJECT_TYPE, id, attribute, form.form)
        oracle(read == expected) { "valueEqualityForms nennt $where $read, erwartet $expected" }
    }

    private fun expectMissing(
        view: PolicyReadView, id: UUID, what: String, form: EqualityForm = v1, type: String = OBJECT_TYPE,
        attribute: String = ATTRIBUTE,
    ) {
        val read = view.valueEqualityForms(type, id, attribute, form.form)
        oracle(read == null) { "valueEqualityForms nennt für $what $read, erwartet null" }
    }

    private fun inTenant(tenantId: TenantId, work: (Transaction) -> Unit) = subject.unitOfWork.inTenant(tenantId, work)

    private fun view(tenantId: TenantId, work: (PolicyReadView) -> Unit) = subject.unitOfWork.read(tenantId) { tx ->
        work(subject.dataSource.view(tx, TransactionScope.Tenant(tenantId), null))
    }

    private fun instance(tenantId: TenantId, id: UUID, version: Long, value: EqualityForm?, name: String = "n") =
        ObjectInstance(tenantId, id, OBJECT_TYPE, OBJECT_SCHEMA, version, buildMap {
            put("name", TypedValue.Text(name))
            value?.let { put(ATTRIBUTE, PseudonymizedValue(it.form)) }
        })

    private fun insert(tx: Transaction, tenantId: TenantId, id: UUID, value: EqualityForm, vararg forms: EqualityForm) =
        subject.objects.insertFixture(tx, tenantId, instance(tenantId, id, 1, value), formsOf(ATTRIBUTE, *forms))

    /** Ohne [value] entfernt die Änderung den Wert; ohne [forms] nennt sie das Attribut nicht. */
    private fun update(
        tx: Transaction, id: UUID, version: Long, value: EqualityForm?, vararg forms: EqualityForm, name: String = "n",
    ) {
        val given = if (value != null && forms.isEmpty()) emptyMap() else formsOf(ATTRIBUTE, *forms)
        val removed = if (value == null) setOf(ATTRIBUTE) else emptySet()
        val next = instance(A, id, version, value, name)
        val updated = subject.objects.updateFixture(tx, A, next, version - 1, given, removedProperties = removed)
        oracle(updated) { "update auf Version $version ist false" }
    }

    private companion object {
        const val ATTRIBUTE = "pseudonym"
        const val REMOVE_LIMIT = 4
        const val MAX_ROUNDS = 10
        const val LIMIT = 100
    }
}
