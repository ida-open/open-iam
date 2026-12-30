package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.VaultEntry
import java.util.UUID
import org.junit.jupiter.api.assertThrows

/**
 * Objektport des Kerns mit dem Typ [typeId] (Vorgabe [ACCOUNT]): `mail` und `nick` stabil, `phone` und `pin` rückführbar,
 * `slug` und `title` ohne Pseudonym; `mail`, `phone` und `slug` sind eindeutig, `nick` hat 2 bis 20 Zeichen.
 */
internal class ObjectPseudonymWorld(val typeId: String = ACCOUNT) {
    val fixture = ObjectPortKernelFixture().apply {
        declareProperties(typeId, listOf(
            property("mail", Pseudonymization.DETERMINISTIC, unique = true),
            property("nick", Pseudonymization.DETERMINISTIC, SizeDefinition(2, 20)),
            property("phone", Pseudonymization.TOKENIZED, unique = true),
            property("pin", Pseudonymization.TOKENIZED), property("slug", unique = true), property("title"),
        ))
    }
    val pseudonyms = fixture.pseudonyms
    val calls get() = pseudonyms.calls
    val admin = admin(TENANT)
    var component = fixture.component
    private var commands = 0

    fun admin(tenantId: TenantId): SecurityContext = setOf(typeId).let {
        fixture.principal(tenantId, "operator", ObjectRights(readTypes = it, create = it, update = it, delete = it))
    }

    fun creation(vararg values: Pair<String, String>) =
        ObjectCreation("anlage-${++commands}", typeId, texts(*values))

    fun change(id: UUID, vararg values: Pair<String, String?>, version: Long = current(id).version) = ObjectUpdate(
        "aenderung-${++commands}", typeId, id, version,
        values.associate { (attribute, value) -> attribute to value?.let(::text) },
    )

    fun create(vararg values: Pair<String, String>, context: SecurityContext = admin): UUID =
        component.create(context, creation(*values)).objectId

    fun update(id: UUID, vararg values: Pair<String, String?>): Long =
        component.update(admin, change(id, *values)).version

    fun current(id: UUID, tenantId: TenantId = TENANT): ObjectInstance =
        fixture.state.objects.getValue(Triple(tenantId, typeId, id))

    fun form(id: UUID, attribute: String): String =
        (current(id).properties.getValue(attribute) as PseudonymizedValue).form

    fun forms(id: UUID, attribute: String): List<EqualityForm> = fixture.state.forms(TENANT, id, attribute)

    /** Der Eintrag, auf den das Token von [attribute] am Objekt [id] verweist. */
    fun entry(id: UUID, attribute: String): VaultEntry =
        pseudonyms.entries(TENANT).single { "T1.${it.token}" == form(id, attribute) && it.context.attributeId == attribute }

    /** Der Klartext, den der Tresor unter dem Siegelschlüssel des Eintrags führt. */
    fun opened(entry: VaultEntry): String = pseudonyms.keys.open(
        TENANT, entry.sealKeyId, entry.sealed, associatedData(entry),
    ).toString(Charsets.UTF_8)

    /** Führt einen neuen Schlüssel ein, der den bisherigen ablöst; der bisherige bleibt lesbar. */
    fun rotate(purpose: KeyPurpose, next: String, reconcile: Boolean = true) {
        val stock = pseudonyms.keys.stock(TENANT)
        val at = stock.keys.maxOf { it.validFrom }.plusSeconds(1)
        val keys = stock.keys.map { if (it.keyId == stock.active[purpose]) it.copy(retiredAt = at) else it }
        pseudonyms.keys.set(TENANT, KernelKeyStock(
            keys + PseudonymKeyState(next, purpose, 256, at), stock.active + (purpose to next),
        ))
        if (reconcile) pseudonyms.reconcile(TENANT)
    }

    /** Was eine Mutation festschreibt, ohne Audit und die Aufzeichnung ihres Befehls. */
    fun effects(): List<Any?> = fixture.state.snapshot().let {
        listOf(it.objects, fixture.state.history, it.outbox, entries(), pseudonyms.seal(TENANT))
    }

    /** Einträge des Tresors in vergleichbarer Form. */
    fun entries(): List<List<Any>> = pseudonyms.entries(TENANT).map { entry ->
        listOf(entry.context, entry.token, entry.sealKeyId, entry.refCount, entry.sealed.toList(),
            entry.lookups.map { it.keyId to it.mac.toList() })
    }

    fun failure(what: String = "", call: () -> Any?): BlfException = assertThrows<BlfException>(what) { call() }

    fun code(what: String = "", call: () -> Any?): ErrorCode = failure(what, call).code

    companion object {
        const val ACCOUNT = "account"
        val TENANT = TenantId("pseudonym-write")
        val OTHER = TenantId("pseudonym-neighbour")

        fun texts(vararg values: Pair<String, String>): Map<String, ObjectValue> =
            values.associate { (attribute, value) -> attribute to text(value) }

        private fun property(
            id: String, mode: Pseudonymization = Pseudonymization.NONE, size: SizeDefinition? = null,
            unique: Boolean = false,
        ) = PropertyDefinition(id, DataType.TEXT, size = size, unique = unique, pseudonymization = mode)

        private fun associatedData(entry: VaultEntry): ByteArray =
            listOf(entry.context.tenantId.value, entry.context.typeId, entry.context.attributeId, entry.token)
                .map { it.toByteArray() }.fold(ByteArray(0)) { bytes, field ->
                    bytes + java.nio.ByteBuffer.allocate(Int.SIZE_BYTES).putInt(field.size).array() + field
                }
    }
}
