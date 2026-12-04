package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import java.time.Instant
import java.util.UUID

/** Typ und Relationsart, die [declarePseudonymModel] anlegt: `email` stabil, `phone` rückführbar, `alias` nicht. */
internal object PseudonymModel {
    const val PERSON = "person"
    const val EMAIL = "email"
    const val PHONE = "phone"
    const val ALIAS = "alias"
    const val LINK = "person_link"

    /** Der Präfix der Form nach SPEC-235 Nr. 3. */
    fun formPrefix(attributeId: String) = if (attributeId == EMAIL) "D1." else "T1."
}

private val personRights = ObjectRights(
    readTypes = setOf(PseudonymModel.PERSON, ObjectModel.ITEM),
    create = setOf(PseudonymModel.PERSON, ObjectModel.ITEM),
    update = setOf(PseudonymModel.PERSON),
    createRelation = setOf(PseudonymModel.LINK),
)

/** Ein Principal von [tenantId] mit allen Rechten an `person`, an `item` und an der Relationsart `person_link`. */
internal fun ObjectPortsSubject.pseudoAdmin(tenantId: TenantId = A): SecurityContext =
    fixture.principal(tenantId, "pseudo-admin", personRights)

/** Das Modell der Objekt-Ports und der Typ `person`; liefert den Principal des Mandanten A mit allen Rechten daran. */
internal fun ObjectPortsSubject.declarePseudonymModel(): SecurityContext {
    declareObjectModel()
    fixture.declareType(
        PseudonymModel.PERSON,
        setOf(PseudonymModel.EMAIL, PseudonymModel.PHONE, PseudonymModel.ALIAS),
        pseudonymized = mapOf(
            PseudonymModel.EMAIL to PseudonymizationMode.DETERMINISTIC,
            PseudonymModel.PHONE to PseudonymizationMode.TOKENIZED,
        ),
    )
    fixture.declareRelation(RelationDeclaration(PseudonymModel.LINK, PseudonymModel.PERSON, PseudonymModel.PERSON))
    return pseudoAdmin()
}

/** Ruft [call] und prüft `PSEUDONYMIZATION_UNAVAILABLE`, dessen Meldung keinen der Klartexte [clear] nennt. */
internal fun expectUnavailable(what: String, clear: List<String>, call: () -> Any?) {
    val failure = runCatching(call).exceptionOrNull()
    oracle(failure is BlfException && failure.code == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) {
        "$what endet mit ${failure ?: "einem Ergebnis"}, erwartet PSEUDONYMIZATION_UNAVAILABLE"
    }
    oracle(clear.none { failure?.message.orEmpty().contains(it) }) { "die Meldung von $what nennt einen Klartext" }
}

/**
 * Der Schlüsselsatz des Mandanten A, wie die Fälle ihn führen: Er beginnt mit `mac-1` und `vault-1` (Zustand eines
 * frischen Aufbaus) und wächst, ein Schlüssel verschwindet allein durch [drop] (SPEC-236 Nr. 3 und Nr. 4).
 */
internal class KeyBook(private val subject: ObjectPortsSubject) {
    private val keys = LinkedHashMap<String, PseudonymKeyState>()
    private val active = LinkedHashMap<KeyPurpose, String>()
    private var introduced = 0

    init {
        listOf(KeyPurpose.MAC to "mac-1", KeyPurpose.VAULT to "vault-1").forEach { (purpose, id) ->
            keys[id] = state(id, purpose, FULL_BITS, 0)
            active[purpose] = id
        }
    }

    /** Der aktive Schlüssel des [purpose]. */
    fun activeId(purpose: KeyPurpose): String = active.getValue(purpose)

    /** Führt einen Schlüssel ein; der später eingeführte hat das spätere `validFrom` (SPEC-236 Nr. 3). */
    fun introduce(purpose: KeyPurpose, bits: Int = FULL_BITS): String {
        introduced++
        val id = "${purpose.name.lowercase()}-${introduced + 1}"
        keys[id] = state(id, purpose, bits, introduced)
        return id
    }

    /** Macht den Schlüssel [id] zum aktiven seines Zwecks. */
    fun activate(id: String) {
        active[keys.getValue(id).purpose] = id
    }

    /** Kein Schlüssel des [purpose] ist mehr aktiv. */
    fun deactivate(purpose: KeyPurpose) {
        active.remove(purpose)
    }

    fun alter(id: String, change: (PseudonymKeyState) -> PseudonymKeyState) {
        keys[id] = change(keys.getValue(id))
    }

    /** Der Schlüsselsatz nennt [id] nicht mehr; er wird mit seinem Zustand zurückgegeben. */
    fun drop(id: String): PseudonymKeyState = keys.remove(id) ?: error("kein Schlüssel $id")

    fun restore(key: PseudonymKeyState) {
        keys[key.keyId] = key
    }

    /** Stellt den Satz in die Fixture; [record] lässt den Abgleich folgen. */
    fun push(record: Boolean = false) {
        subject.fixture.setKeys(A, keys.values.toList(), active.toMap())
        if (record) subject.fixture.recordKeys(A)
    }

    /** Führt einen neuen Schlüssel des [purpose] ein, aktiviert ihn und lässt den Abgleich laufen. */
    fun replaceActive(purpose: KeyPurpose) {
        activate(introduce(purpose))
        push(record = true)
    }

    private fun state(id: String, purpose: KeyPurpose, bits: Int, order: Int) =
        PseudonymKeyState(id, purpose, bits, Instant.EPOCH.plusSeconds(order * HOUR))

    companion object {
        const val FULL_BITS = 256
        private const val HOUR = 3600L
    }
}

/**
 * Ein Objekt `existing` mit einem Wert im pseudonymisierten Attribut [attribute], ein Ziel `target` und die Aufrufe,
 * die der Schlüsselstand abweisen soll: eine Anlage mit Relation und eine Änderung mit Relation, je mit neuem
 * Klartext. Der Aufbau entsteht beim Anlegen des Probe-Objekts, also vor dem Eingriff in den Schlüsselstand.
 */
internal class PseudonymProbe(
    private val subject: ObjectPortsSubject,
    private val context: SecurityContext,
    private val attribute: String,
    tag: String,
) {
    private val clearOld = "old-$tag"
    private val clearNew = "new-$tag"
    private val clearUpdate = "upd-$tag"
    private val clear = listOf(clearOld, clearNew, clearUpdate)
    private val target = person(mapOf(PseudonymModel.ALIAS to text("t")))
    private val existing = person(mapOf(PseudonymModel.ALIAS to text("e"), attribute to text(clearOld)))
    private val before: ObjectInstance = subject.queries.get(context, PseudonymModel.PERSON, existing)
    private val linked = listOf(RelationAddition(PseudonymModel.LINK, target))
    private val creation = ObjectCreation(
        subject.commandId(), PseudonymModel.PERSON,
        mapOf(PseudonymModel.ALIAS to text("c"), attribute to text(clearNew)), relations = linked,
    )
    private val update = ObjectUpdate(
        subject.commandId(), PseudonymModel.PERSON, existing, before.version,
        mapOf(PseudonymModel.ALIAS to text("u"), attribute to text(clearUpdate)), addRelations = linked,
    )

    private fun person(properties: Map<String, TypedValue>): UUID = subject.commands
        .create(context, ObjectCreation(subject.commandId(), PseudonymModel.PERSON, properties)).objectId

    private fun linksToTarget() = subject.relationsTo(context, target, PseudonymModel.LINK)

    /** `create` und `update` enden mit `PSEUDONYMIZATION_UNAVAILABLE`, ohne Klartext in der Meldung, ohne Wirkung. */
    fun refuses(what: String) {
        val persons = subject.listAll(context, PseudonymModel.PERSON).size
        expectUnavailable("create ($what)", clear) { subject.commands.create(context, creation) }
        oracle(subject.listAll(context, PseudonymModel.PERSON).size == persons && linksToTarget().isEmpty()) {
            "create ($what) legt ein Objekt oder eine Relation an"
        }
        expectUnavailable("update ($what)", clear) { subject.commands.update(context, update) }
        oracle(subject.queries.get(context, PseudonymModel.PERSON, existing) == before && linksToTarget().isEmpty()) {
            "update ($what) ändert das Objekt oder legt eine Relation an"
        }
    }

    /**
     * Die Fehler der Schritte vor der Pseudonymisierung bleiben, was sie sind (SPEC-235 Nr. 4, SPEC-440 Nr. 5). Bei
     * einem `MAC`-Schlüssel, der nicht nutzbar ist, legt die Spezifikation die Reihenfolge nicht eindeutig
     * (SPEC-440 Nr. 5 c) mit SPEC-443 Nr. 3 gegen SPEC-235 Nr. 4): [lenient] lässt dann auch
     * `PSEUDONYMIZATION_UNAVAILABLE` zu.
     */
    fun precedes(what: String, lenient: Boolean = false) {
        val nobody = subject.fixture.principal(A, "nobody", ObjectRights(readTypes = setOf(PseudonymModel.PERSON)))
        val fresh = { subject.commandId() }
        fun expectEarlier(code: ErrorCode, label: String, call: () -> Any?) {
            val failure = runCatching(call).exceptionOrNull()
            val allowed = if (lenient) setOf(code, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) else setOf(code)
            oracle(failure is BlfException && failure.code in allowed) {
                "$label ($what) endet mit ${failure ?: "einem Ergebnis"}, erwartet $allowed"
            }
        }
        expectEarlier(ErrorCode.ACCESS_DENIED, "create ohne Recht") {
            subject.commands.create(nobody, creation.copy(commandId = fresh(), relations = emptyList()))
        }
        expectEarlier(ErrorCode.ACCESS_DENIED, "update ohne Recht") {
            subject.commands.update(nobody, update.copy(commandId = fresh(), addRelations = emptyList()))
        }
        expectEarlier(ErrorCode.OBJECT_VERSION_CONFLICT, "update mit falscher Version") {
            subject.commands.update(context, update.copy(commandId = fresh(), expectedVersion = before.version + 1))
        }
        expectEarlier(ErrorCode.SCHEMA_VALIDATION_FAILED, "create mit unbekanntem Attribut") {
            val unknown = creation.properties + ("bogus" to text("x"))
            subject.commands.create(context, creation.copy(commandId = fresh(), properties = unknown))
        }
        expectEarlier(ErrorCode.RELATION_INVALID, "create mit fehlendem Ziel") {
            val missing = listOf(RelationAddition(PseudonymModel.LINK, lowId(404)))
            subject.commands.create(context, creation.copy(commandId = fresh(), relations = missing))
        }
    }

    /** Eine Mutation ohne pseudonymisierten Wert ist vom Schlüsselstand nicht betroffen (Lesart `L-218-1`). */
    fun plain(what: String) {
        val item = subject.create(context, "plain").objectId
        oracle(subject.queries.get(context, ObjectModel.ITEM, item).version == 1L) {
            "create eines Typs ohne pseudonymisiertes Attribut scheitert ($what)"
        }
        val version = subject.queries.get(context, PseudonymModel.PERSON, target).version
        subject.commands.update(
            context,
            ObjectUpdate(
                subject.commandId(), PseudonymModel.PERSON, target, version,
                mapOf(PseudonymModel.ALIAS to text("t-$version")),
            ),
        )
        oracle(subject.queries.get(context, PseudonymModel.PERSON, target).properties[PseudonymModel.ALIAS] ==
            text("t-$version")) { "update ohne das pseudonymisierte Attribut scheitert ($what)" }
    }

    /** Dieselben Aufrufe mit denselben `commandId` gelingen und tragen eine Form anstelle des Klartexts. */
    fun succeeds(what: String) {
        val persons = subject.listAll(context, PseudonymModel.PERSON).size
        val created = subject.commands.create(context, creation)
        oracle(subject.listAll(context, PseudonymModel.PERSON).size == persons + 1) {
            "dieselbe Anlage legt nicht genau ein Objekt an ($what): $created"
        }
        requireForm("create ($what)", subject.queries.get(context, PseudonymModel.PERSON, created.objectId), clearNew)
        oracle(linksToTarget().map { it.sourceId } == listOf(created.objectId)) {
            "die Relation der Anlage fehlt ($what)"
        }
        subject.commands.update(context, update)
        val read = subject.queries.get(context, PseudonymModel.PERSON, existing)
        requireForm("update ($what)", read, clearUpdate)
        oracle(read.properties[attribute] != before.properties[attribute]) { "update ($what) ändert die Form nicht" }
    }

    private fun requireForm(what: String, read: ObjectInstance, plain: String) {
        val value = read.properties[attribute]
        oracle(value is PseudonymizedValue && value.form.startsWith(PseudonymModel.formPrefix(attribute))) {
            "$what speichert für $attribute keine Form: $value"
        }
        oracle(!(value as PseudonymizedValue).form.contains(plain)) { "die Form nach $what enthält den Klartext" }
    }

    /** Eine Anlage mit einem weiteren Klartext [clearText] im Attribut; gelingt sie, trägt sie eine Form. */
    fun createsWith(what: String, clearText: String): UUID {
        val created = subject.commands.create(
            context,
            ObjectCreation(subject.commandId(), PseudonymModel.PERSON, mapOf(attribute to text(clearText))),
        )
        requireForm("create ($what)", subject.queries.get(context, PseudonymModel.PERSON, created.objectId), clearText)
        return created.objectId
    }
}
