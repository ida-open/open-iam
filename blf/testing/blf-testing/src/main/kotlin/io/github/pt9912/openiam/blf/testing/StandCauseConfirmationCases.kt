package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandMember
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.ID
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.MEMBER
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.TYPE
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.anchor
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.position
import java.time.Instant

/** PERS-CT-29: Die Bestätigung ersetzt allein unknown unter der Sperre des betroffenen Trägers. */
internal class StandCauseConfirmationCases(
    private val fixture: StandCauseConfirmationFixture,
    private val writer: CauseSet,
    private val unknown: CauseSet,
    private val operation: CauseSet,
) {
    private val subject = fixture.subject
    private val store = subject.store
    private val work = subject.unitOfWork
    private val scope = TransactionScope.Tenant(A)
    private val approvers = actors("V", "F")
    private val later = actors("F", "G")
    private val version = ConfirmedFrom.Version(4)
    private val time = ConfirmedFrom.Time(Instant.parse("2026-03-01T10:01:02Z"))
    private val written = CauseSet.of(unknown.origins + writer.origins, writer.actors, unknown = true)
    private val confirmed = CauseSet.of(written.origins + approvers.origins, writer.actors + approvers.actors)
    private val link = StandKey.Link(fixture.assignment.identityId)
    private val identity = CauseSubject.Object(link.identityId)
    private val target = CauseSubject.Object(ID)

    private fun actors(vararg names: String) = CauseSet.of(setOf(CauseOrigin.CAUSES_CONFIRMATION),
        names.map { ActorRecord("https://example.invalid/contract", it) }.toSet())

    fun run() {
        for (tenant in listOf(A, B)) {
            subject.seedLegacy(tenant)
            subject.setup(tenant)
        }
        fixture.setupAssignments()
        val keys = listOf(position, fixture.edge, fixture.assignment, link, fixture.offers, fixture.nameProtection)
        val missing = keys.associateWith {
            if (it is StandKey.Offers || it is StandKey.Protection) operation else unknown
        }
        work.abortAfter(scope) { tx ->
            oracle(store.lockForConfirm(tx, A, keys.reversed()) == missing) { "Ersatzmenge je Art" }
            oracle(store.unknownStands(tx, A, identity, emptySet()).toSet() ==
                setOf(StandKey.Position("identity", link.identityId), link, fixture.assignment)) {
                "fehlende Träger unter der Sperre angelegt"
            }
        }
        search()
        keys.forEach { subject.unite(A, it, written) }
        subject.unite(B, position, written)
        expectStands(identity, emptySet(),
            setOf(StandKey.Position("identity", link.identityId), fixture.assignment, link))
        expectStands(target, members, setOf(anchor, position, fixture.edge, fixture.neighbor))
        conflicts()
        work.abortAfter(scope) { tx -> approve(tx, keys) }
        work.inTenant(A) { tx ->
            oracle(store.confirmers(tx, A, keys).isEmpty()) { "Bestätigende trotz Abbruch" }
            approve(tx, keys)
        }
        verify(keys)
        versions()
        undetermined()
        concurrency()
        erase(keys)
    }

    private val members = setOf(
        StandMember.Attribute(MEMBER), StandMember.Attribute("code"), StandMember.Attribute("later"),
        StandMember.Relation(RELATION_MANY), StandMember.Relation("future"),
    )

    private fun expectStands(subject: CauseSubject, members: Set<StandMember>, expected: Set<StandKey>) {
        work.inTenant(A) { tx ->
            val actual = store.unknownStands(tx, A, subject, members)
            oracle(actual.size == expected.size && actual.toSet() == expected) {
                "Stände $subject: $actual statt $expected"
            }
        }
    }

    private fun search() {
        val missingIdentity = StandKey.Position("identity", link.identityId)
        expectStands(identity, emptySet(), setOf(missingIdentity))
        expectStands(target, members, setOf(anchor, position, fixture.neighbor, fixture.edge))
        val offers = listOf("a", "z")
        val protections = listOf("a" to "z", "z" to "a", "z" to "b")
        offers.forEach { subject.unite(A, StandKey.Offers(it), unknown) }
        protections.forEach { (type, member) -> subject.unite(A, StandKey.Protection(type, member), unknown) }
        subject.unite(A, StandKey.Offers("known"), writer)
        subject.unite(A, StandKey.Protection("known", "member"), writer)
        work.inTenant(A) { tx -> fixture.insertLaterIdentity(tx) }
        val expected = listOf(target, identity, CauseSubject.Object(fixture.assignment.roleId),
            CauseSubject.Object(fixture.otherAssignment.roleId)) + offers.map { CauseSubject.Relation(it) } +
            protections.map { CauseSubject.Member(it.first, it.second) }
        work.inTenant(A) { tx ->
            var last: CauseSubject? = null
            for (next in expected) {
                val page = store.unknownSubjects(tx, A, last, 1)
                oracle(page == listOf(next)) { "Seite nach $last: $page statt $next" }
                last = next
            }
            oracle(store.unknownSubjects(tx, A, last, 1).isEmpty()) { "Seite nach letztem Mitglied" }
            oracle(store.unknownSubjects(tx, A, null, 100) == expected) { "Gesamtliste in Schlüsselordnung" }
        }
        expectStands(CauseSubject.Relation("z"), emptySet(), setOf(StandKey.Offers("z")))
        expectStands(CauseSubject.Member("z", "a"), emptySet(), setOf(StandKey.Protection("z", "a")))
    }

    private fun conflicts() {
        work.inTenant(A) { tx -> store.lockForConfirm(tx, A, listOf(position)) }
        val unlocked = runCatching {
            work.inTenant(A) { tx -> store.confirm(tx, A, position, approvers, version, written) }
        }
        oracle(unlocked.exceptionOrNull() is IllegalStateException) { "Sperre anderer Transaktion genügt" }
        val stale = runCatching {
            work.inTenant(A) { tx ->
                store.lockForConfirm(tx, A, listOf(position))
                store.confirm(tx, A, position, approvers, version, unknown)
            }
        }
        oracle((stale.exceptionOrNull() as? TransactionFailed)?.kind == TransactionFailed.Kind.CONFLICT) {
            "veraltete Menge ohne Konflikt"
        }
    }

    private fun approve(tx: Transaction, keys: List<StandKey>) {
        val locked = store.lockForConfirm(tx, A, keys.reversed())
        oracle(locked == keys.associateWith { written }) { "gesperrte Mengen $locked" }
        keys.forEach {
            store.confirm(tx, A, it, approvers, if (it is StandKey.Position) version else time, locked.getValue(it))
        }
        oracle(store.read(tx, A, anchor, null) == unknown) { "anderer Träger mitbestätigt" }
    }

    private fun verify(keys: List<StandKey>) {
        work.inTenant(A) { tx ->
            for (stand in keys) {
                oracle(store.read(tx, A, stand, null) == confirmed) { "Urheber nach Bestätigung von $stand" }
                oracle(store.confirmers(tx, A, listOf(stand)).toSet() == approvers.actors) { "Bestätigende von $stand" }
            }
            oracle(store.confirmers(tx, A, keys).size == 2) { "mehrfach genannte Bestätigende" }
            oracle(store.read(tx, A, anchor, 1) == unknown) { "unbestätigte Position" }
        }
        work.inTenant(B) { tx ->
            oracle(store.read(tx, B, position, null) == written && store.confirmers(tx, B, keys).isEmpty()) {
                "Bestätigung hat anderen Mandanten verändert"
            }
        }
        expectStands(target, members, setOf(anchor, fixture.neighbor))
        subject.unite(A, position, unknown)
        expectStands(target, members, setOf(anchor, fixture.neighbor, position))
        work.inTenant(A) { tx ->
            val expected = store.lockForConfirm(tx, A, listOf(position)).getValue(position)
            store.confirm(tx, A, position, later, version, expected)
            val all = store.confirmers(tx, A, listOf(position, fixture.edge))
            oracle(all.toSet() == approvers.actors + later.actors && all.size == 3) { "zweite Bestätigung: $all" }
        }
    }

    private fun versions() {
        work.inTenant(A) { tx ->
            store.lockForConfirm(tx, A, listOf(anchor))
            store.confirm(tx, A, anchor, approvers, version, unknown)
        }
        expectStands(target, members, emptySet())
        work.inTenant(A) { tx ->
            oracle(target !in store.unknownSubjects(tx, A, null, 100)) { "Objekt nach Bestätigung" }
            for (stand in listOf(position, anchor, fixture.neighbor)) {
                val now = store.read(tx, A, stand, null)
                val old = CauseSet.of(now.origins, now.actors, unknown = true)
                oracle(!now.unknown && store.read(tx, A, stand, 3) == old && store.read(tx, A, stand, 4) == now &&
                    store.read(tx, A, stand, 5) == now) { "Versionsgrenze an $stand" }
            }
            oracle(store.read(tx, A, fixture.added, 3) == operation) { "Versionsgrenze außerhalb der Einrichtung" }
            val invalid = runCatching { store.read(tx, A, fixture.edge, 3) }
            oracle(invalid.exceptionOrNull() is IllegalArgumentException) { "Versionsangabe an Kantenmenge" }
        }
        subject.unite(A, fixture.neighbor, unknown)
        expectStands(target, members, setOf(fixture.neighbor))
    }

    /** Die Bestätigung einer Menge erhält den unbestimmten Wert und seine Version (ADR-0158 Nr. 6). */
    private fun undetermined() {
        val id = contractId(72)
        val instance = ObjectInstance(A, id, TYPE, "", 1,
            mapOf(MEMBER to TypedValue.Text("Bestand"), "summary" to UndeterminedValue))
        val stand = StandKey.Position(TYPE, id, "summary")
        val item = CauseSubject.Object(id)
        val fields = setOf(StandMember.Attribute(MEMBER), StandMember.Attribute("summary"))
        work.inTenant(A) { tx ->
            subject.objects.insert(tx, A, instance,
                causes = mapOf("\$id" to writer, MEMBER to writer, "summary" to written))
        }
        expectStands(item, fields, setOf(stand))
        work.inTenant(A) { tx ->
            val locked = store.lockForConfirm(tx, A, listOf(stand))
            oracle(locked[stand] == written) { "Urheber der unbestimmten Position" }
            store.confirm(tx, A, stand, approvers, ConfirmedFrom.Version(instance.version), written)
        }
        expectStands(item, fields, emptySet())
        work.inTenant(A) { tx ->
            oracle(store.read(tx, A, stand, instance.version) == confirmed) { "Bestätigung am unbestimmten Wert" }
            oracle(subject.objects.find(tx, A, TYPE, id, false) == instance &&
                subject.objects.versions(tx, A, TYPE, id) == listOf(instance)) { "unbestimmter Wert verändert" }
        }
    }

    private fun <T> blocked(
        name: String, first: (Transaction) -> Unit, second: (Transaction) -> T,
    ): Background<T> {
        lateinit var other: Background<T>
        work.inTenant(A) { tx ->
            first(tx)
            other = Background(subject.timing) { arrival ->
                work.execute(scope) { next ->
                    arrival.reached()
                    second(next)
                }
            }
            oracle(other.stillWaiting()) { "$name wartet nicht" }
        }
        return other
    }

    private fun concurrency() {
        val keys = listOf(fixture.edge, position)
        fun lock(tx: Transaction) = store.lockForConfirm(tx, A, keys)
        val read = blocked("Sperre nach Vereinigung", { store.unite(it, A, fixture.edge, unknown) }, ::lock)
        oracle(read.result().getValue(fixture.edge).unknown) { "Menge vor Sperre gelesen" }
        blocked("zweite Sperre", { lock(it) }, { store.lockForConfirm(it, A, keys.reversed()) }).result()
        blocked("Vereinigung", { lock(it) }, { store.unite(it, A, position, unknown) }).result()
        val missing = listOf(StandKey.Offers("concurrent"))
        val collision = blocked("gleichzeitiges Anlegen", { store.lockForConfirm(it, A, missing) },
            { store.lockForConfirm(it, A, missing) })
        oracle(collision.isConflict()) { "gleichzeitiges Anlegen ohne Konflikt" }
        val instance = ObjectInstance(A, contractId(71), TYPE, "", 1, mapOf(MEMBER to TypedValue.Text("Anlage")))
        val insert = blocked("Anlage", { store.lockForConfirm(it, A, listOf(StandKey.Position(TYPE, instance.id))) },
            { subject.objects.insert(it, A, instance, causes = mapOf("\$id" to writer, MEMBER to writer)) })
        oracle(insert.isConflict()) { "Anlage ohne Konflikt" }
        val value = TypedValue.Text("Änderung")
        val changed = ObjectInstance(A, ID, TYPE, "", 2, mapOf(MEMBER to value))
        val update = blocked("Aktualisierung", { lock(it) }, {
            subject.objects.update(it, A, changed, 1, emptyMap(), mapOf(MEMBER to value), mapOf(MEMBER to writer))
        })
        oracle(update.result()) { "Aktualisierung fehlgeschlagen" }
        val delete = blocked("Löschung", { lock(it) }, { subject.objects.delete(it, A, TYPE, ID, 2) })
        oracle(delete.result()) { "Löschung fehlgeschlagen" }
    }

    private fun erase(keys: List<StandKey>) {
        work.inTenant(A) { tx ->
            oracle(store.confirmers(tx, A, listOf(anchor, position, fixture.edge)).isEmpty()) {
                "Bestätigende nach Löschung"
            }
            oracle(store.confirmers(tx, A, keys).isNotEmpty()) { "fremde Bestätigende entfernt" }
            store.eraseTenant(tx, A, 100)
            oracle(store.confirmers(tx, A, keys).isEmpty() && store.unknownSubjects(tx, A, null, 1).isEmpty()) {
                "Träger nach Tilgung"
            }
        }
    }
}
